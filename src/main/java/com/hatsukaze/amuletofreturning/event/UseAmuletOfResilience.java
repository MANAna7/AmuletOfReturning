package com.hatsukaze.amuletofreturning.event;

import com.hatsukaze.amuletofreturning.AmuletOfReturningMain;
import com.hatsukaze.amuletofreturning.data.SnapshotData;
import com.hatsukaze.amuletofreturning.register.ModDataComponentRegister;
import com.hatsukaze.amuletofreturning.resilience.ResilienceRules;
import com.hatsukaze.amuletofreturning.resilience.ResilienceSession;
import com.hatsukaze.amuletofreturning.resilience.ResilienceSlots;
import com.mojang.serialization.DataResult;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Amulet of Resilience の死亡時処理。
 * <pre>
 * 死亡時:
 *   1. 起動中か / keepInventory でないか / 起動中のアミュレットを手元に持っているか
 *   2. 守る対象だけ残した SnapshotData を構築（位置保持）。カーソルとクラフト枠は extras へ
 *   3. SnapshotData を PERSISTED_NBT_TAG 下へ保存（死を越えて残る唯一の領域）
 *   4. 守る対象とアミュレット本体を手元から抜く（＝ドロップしない）
 *   5. Curios 側は DropRulesEvent に任せる。そのために「死亡中の印」を残す
 * リスポーン時:
 *   1. PERSISTED_NBT_TAG から SnapshotData を復元
 *   2. 元スロットが空なら戻す / 埋まっていれば通常追加 / それも無理なら足元にドロップ
 * </pre>
 */
@EventBusSubscriber(modid = AmuletOfReturningMain.MODID)
public class UseAmuletOfResilience {

    private static final String SNAPSHOT_KEY = "resilience_snapshot";
    /** persistentData の直下：死亡したプレイヤーにだけ残り、新しいプレイヤーには引き継がれない */
    private static final String DYING_KEY = "resilience_dying";

    // ── 死亡時：退避 ─────────────────────────────

    /**
     * priority = LOW：UseAmuletOfReturning（NORMAL）より後に走らせる。
     * Returning が死亡をキャンセルした場合、receiveCanceled=false（既定）なので
     * このリスナーは呼ばれない → 生存しているのにアイテムを抜く事故を防ぐ。
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        UUID session = ResilienceSession.get(player);
        if (session == null) return; // 未起動

        // keepInventory 中は何も失わないので、アミュレットも消費しない
        if (player.serverLevel().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) return;

        // 起動中のアミュレットを手元に持っていなければ保護なし（起動自体は続く）
        if (!ResilienceSlots.anyMatch(player, s -> ResilienceRules.isActiveAmulet(s, session))) return;

        Inventory inv = player.getInventory();
        CraftingContainer craft = player.inventoryMenu.getCraftSlots();
        ItemStack carried = player.containerMenu.getCarried();

        SnapshotData snapshot = new SnapshotData(
                snapshotFiltered(inv.items, session),
                snapshotFiltered(inv.armor, session),
                snapshotFiltered(inv.offhand, session),
                collectExtras(carried, craft, session)
        );

        // 一部でも保存に失敗したら何も抜かない（通常ドロップに任せる＝アイテム消失を防ぐ）
        DataResult<Tag> encoded = SnapshotData.CODEC.encodeStart(registryOps(player), snapshot);
        if (encoded.error().isPresent() || encoded.result().isEmpty()) {
            AmuletOfReturningMain.LOGGER.error("Failed to save resilience snapshot: {}",
                    encoded.error().map(DataResult.Error::message).orElse("unknown"));
            return;
        }
        Tag tag = encoded.result().get();
        ResilienceSession.editPersisted(player, t -> t.put(SNAPSHOT_KEY, tag));

        // 手元から抜く
        for (NonNullList<ItemStack> slots : ResilienceSlots.vanillaCompartments(inv)) {
            clearMatched(slots, session);
        }
        if (ResilienceRules.isProtected(carried, session)) {
            player.containerMenu.setCarried(ItemStack.EMPTY);
        }
        for (int i = 0; i < craft.getContainerSize(); i++) {
            if (ResilienceRules.isProtected(craft.getItem(i), session)) {
                craft.removeItemNoUpdate(i);
            }
        }

        player.getPersistentData().putUUID(DYING_KEY, session);
        ResilienceSession.clear(player); // アミュレットは消費済み
    }

    /** Curios の DropRulesEvent から参照する。この死亡で守る起動の UUID */
    @Nullable
    public static UUID dyingSession(Player player) {
        CompoundTag data = player.getPersistentData();
        return data.hasUUID(DYING_KEY) ? data.getUUID(DYING_KEY) : null;
    }

    /**
     * スロット数と同じ長さのリストを返す。守る対象はコピー、それ以外は EMPTY。
     * 戻した時点で起動は終わっているので、コピーからは RESILIENCE_TAG を外しておく。
     */
    private static List<ItemStack> snapshotFiltered(NonNullList<ItemStack> slots, UUID session) {
        List<ItemStack> out = new ArrayList<>(slots.size());
        for (ItemStack s : slots) {
            out.add(ResilienceRules.isProtected(s, session) ? untaggedCopy(s) : ItemStack.EMPTY);
        }
        return out;
    }

    private static List<ItemStack> collectExtras(ItemStack carried, CraftingContainer craft, UUID session) {
        List<ItemStack> out = new ArrayList<>();
        if (ResilienceRules.isProtected(carried, session)) out.add(untaggedCopy(carried));
        for (int i = 0; i < craft.getContainerSize(); i++) {
            ItemStack s = craft.getItem(i);
            if (ResilienceRules.isProtected(s, session)) out.add(untaggedCopy(s));
        }
        return out;
    }

    private static ItemStack untaggedCopy(ItemStack stack) {
        ItemStack copy = stack.copy();
        copy.remove(ModDataComponentRegister.RESILIENCE_TAG.get());
        return copy;
    }

    /** 守る対象とアミュレット本体をスロットから除去する */
    private static void clearMatched(NonNullList<ItemStack> slots, UUID session) {
        for (int i = 0; i < slots.size(); i++) {
            ItemStack s = slots.get(i);
            if (ResilienceRules.isProtected(s, session) || ResilienceRules.isActiveAmulet(s, session)) {
                slots.set(i, ItemStack.EMPTY);
            }
        }
    }

    // ── リスポーン時：復元 ───────────────────────

    /**
     * Clone ではなく Respawn で復元する。
     * Clone はリスポーン地点への移動前に発火するため、足元ドロップの座標が確定していない。
     * PERSISTED_NBT_TAG は Clone より前（restoreFrom 内）で新プレイヤーへコピー済み。
     */
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (!persisted.contains(SNAPSHOT_KEY)) return;

        Tag raw = persisted.get(SNAPSHOT_KEY);
        // 先に消す：途中で失敗しても二重復元は起こさない
        ResilienceSession.editPersisted(player, t -> t.remove(SNAPSHOT_KEY));

        SnapshotData.CODEC.parse(registryOps(player), raw)
                .resultOrPartial(err -> AmuletOfReturningMain.LOGGER.error(
                        "Failed to load resilience snapshot: {}", err))
                .ifPresent(snapshot -> {
                    Inventory inv = player.getInventory();
                    restore(inv.items, snapshot.items(), player);
                    restore(inv.armor, snapshot.armor(), player);
                    restore(inv.offhand, snapshot.offhand(), player);
                    for (ItemStack s : snapshot.extras()) {
                        if (!s.isEmpty()) giveOrDrop(player, s);
                    }
                });
    }

    /** 元スロットが空なら戻す。埋まっている（or スロット外）なら追加→ドロップ */
    private static void restore(NonNullList<ItemStack> slots, List<ItemStack> saved, Player player) {
        for (int i = 0; i < saved.size(); i++) {
            ItemStack s = saved.get(i);
            if (s.isEmpty()) continue;

            if (i < slots.size() && slots.get(i).isEmpty()) {
                slots.set(i, s);
                continue;
            }
            giveOrDrop(player, s);
        }
    }

    /** Inventory.add は渡したスタックの個数を減らす → 残りが入りきらなかった分 */
    private static void giveOrDrop(Player player, ItemStack stack) {
        player.getInventory().add(stack);
        if (stack.isEmpty()) return;

        ItemEntity entity = new ItemEntity(player.level(),
                player.getX(), player.getY(), player.getZ(), stack);
        entity.setPickUpDelay(0);
        player.level().addFreshEntity(entity);
    }

    /** ItemStack の Codec はレジストリ参照を含むので RegistryOps が必要 */
    private static RegistryOps<Tag> registryOps(Player player) {
        return player.registryAccess().createSerializationContext(NbtOps.INSTANCE);
    }
}

package com.hatsukaze.amuletofreturning.compat.curios;

import com.hatsukaze.amuletofreturning.event.UseAmuletOfResilience;
import com.hatsukaze.amuletofreturning.resilience.ResilienceRules;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.event.DropRulesEvent;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * Resilience の Curios 対応。Curios が入っているときだけ読み込まれる。
 * 呼び出し側で CuriosCompat.isLoaded() を確認すること。
 */
public final class CuriosResilience {

    /** Curios が入っているときだけ、メインクラスから呼ぶ */
    public static void registerListeners() {
        NeoForge.EVENT_BUS.addListener(CuriosResilience::onDropRules);
    }

    /** 通常スロットと見た目用スロットの両方に op を適用する */
    public static void transformAll(Player player, UnaryOperator<ItemStack> op) {
        CuriosApi.getCuriosInventory(player).ifPresent(inv -> {
            for (ICurioStacksHandler handler : inv.getCurios().values()) {
                apply(handler.getStacks(), op);
                apply(handler.getCosmeticStacks(), op);
            }
        });
    }

    public static boolean anyMatch(Player player, Predicate<ItemStack> predicate) {
        return CuriosApi.getCuriosInventory(player).map(inv -> {
            for (ICurioStacksHandler handler : inv.getCurios().values()) {
                if (matches(handler.getStacks(), predicate)) return true;
                if (matches(handler.getCosmeticStacks(), predicate)) return true;
            }
            return false;
        }).orElse(false);
    }

    /**
     * Curios スロットのドロップは Curios 自身が処理するので、ここでは規則だけ渡す。
     * 守る対象は ALWAYS_KEEP（死亡時の状態のままスロットに残る）、起動中のアミュレットは DESTROY（消費）。
     * この時点でセッションは消してあるので、死亡処理が残した「死亡中の印」を使う。
     */
    private static void onDropRules(DropRulesEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        UUID session = UseAmuletOfResilience.dyingSession(player);
        if (session == null) return;

        event.addOverride(s -> ResilienceRules.isProtected(s, session), ICurio.DropRule.ALWAYS_KEEP);
        event.addOverride(s -> ResilienceRules.isActiveAmulet(s, session), ICurio.DropRule.DESTROY);
    }

    private static void apply(IDynamicStackHandler stacks, UnaryOperator<ItemStack> op) {
        for (int i = 0; i < stacks.getSlots(); i++) {
            ItemStack before = stacks.getStackInSlot(i);
            ItemStack after = op.apply(before);
            if (after != before) stacks.setStackInSlot(i, after);
        }
    }

    private static boolean matches(IDynamicStackHandler stacks, Predicate<ItemStack> predicate) {
        for (int i = 0; i < stacks.getSlots(); i++) {
            if (predicate.test(stacks.getStackInSlot(i))) return true;
        }
        return false;
    }

    private CuriosResilience() {}
}

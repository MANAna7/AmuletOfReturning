package com.hatsukaze.amuletofreturning.event;

import com.hatsukaze.amuletofreturning.AmuletOfReturningMain;
import com.hatsukaze.amuletofreturning.register.ModDataComponentRegister;
import com.hatsukaze.amuletofreturning.register.ModItemsRegister;
import com.hatsukaze.amuletofreturning.resilience.ResilienceRules;
import com.hatsukaze.amuletofreturning.resilience.ResilienceSession;
import com.hatsukaze.amuletofreturning.resilience.ResilienceSlots;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * 手元に戻ってきた古いものを片付ける。
 * <ul>
 *   <li>今の起動と一致しない RESILIENCE_TAG を外す（2個目の起動後の印、他人から受け取ったアイテムの印）</li>
 *   <li>自分が起動した、今の起動ではないアミュレットを使用済みのアミュレットに変える</li>
 * </ul>
 * スタックできないものにしか印は付かないので、印を外してもスタックがまとまる等の副作用はない。
 */
@EventBusSubscriber(modid = AmuletOfReturningMain.MODID)
public class ResilienceCleanup {

    private static final int INTERVAL_TICKS = 20;

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % INTERVAL_TICKS != 0) return;
        run(player);
    }

    /** 起動直後にも呼ぶ（手元の1個目をその場で使用済みにするため） */
    public static void run(Player player) {
        UUID session = ResilienceSession.get(player);
        ResilienceSlots.transformAll(player, s -> cleanup(s, player, session));
    }

    private static ItemStack cleanup(ItemStack stack, Player player, @Nullable UUID session) {
        if (stack.isEmpty()) return stack;

        UUID tag = stack.get(ModDataComponentRegister.RESILIENCE_TAG.get());
        if (tag != null && !tag.equals(session)) {
            stack.remove(ModDataComponentRegister.RESILIENCE_TAG.get());
        }

        if (ResilienceRules.isSpentAmulet(stack, player, session)) {
            // transmuteCopy は名前などの component を引き継いだまま別アイテムにする
            ItemStack spent = stack.transmuteCopy(ModItemsRegister.SPENT_AMULET_OF_RESILIENCE.get());
            spent.remove(ModDataComponentRegister.ACTIVATED_RESILIENCE.get());
            return spent;
        }
        return stack;
    }
}

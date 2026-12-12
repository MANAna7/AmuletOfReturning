package com.hatsukaze.amuletofreturning.item;

import com.hatsukaze.amuletofreturning.data.ResilienceActivation;
import com.hatsukaze.amuletofreturning.event.ResilienceCleanup;
import com.hatsukaze.amuletofreturning.register.ModDataComponentRegister;
import com.hatsukaze.amuletofreturning.resilience.ResilienceRules;
import com.hatsukaze.amuletofreturning.resilience.ResilienceSession;
import com.hatsukaze.amuletofreturning.resilience.ResilienceSlots;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.UUID;

public class AmuletOfResilience extends Item {

    public AmuletOfResilience() { super(new Item.Properties().stacksTo(1)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // すでに起動済みなら何もしない
        if (stack.has(ModDataComponentRegister.ACTIVATED_RESILIENCE.get())) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide()) {
            // 1. 新しい起動の UUID を発行して、プレイヤーに保存（前の起動は上書きされる）
            UUID session = UUID.randomUUID();
            ResilienceSession.set(player, session);

            // 2. アミュレット自身に「誰が・どの起動で」使ったかを記録
            stack.set(ModDataComponentRegister.ACTIVATED_RESILIENCE.get(),
                    new ResilienceActivation(player.getUUID(), session));

            // 3. 手元の対象アイテムに印を付ける
            ResilienceSlots.transformAll(player, s -> {
                if (ResilienceRules.isEligible(s)) {
                    s.set(ModDataComponentRegister.RESILIENCE_TAG.get(), session);
                }
                return s;
            });

            // 4. 手元にある前の起動のアミュレットを、その場で使用済みにする
            ResilienceCleanup.run(player);

            player.displayClientMessage(
                    Component.translatable("message.amuletofreturning.amulet_of_resilience_activated"), true
            );
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}

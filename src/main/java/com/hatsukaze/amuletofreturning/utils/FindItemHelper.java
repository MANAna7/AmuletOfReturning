package com.hatsukaze.amuletofreturning.utils;

import com.hatsukaze.amuletofreturning.register.ModItemsRegister;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class FindItemHelper {
    public static ItemStack findAmuletOfResilience(Player player) {
        ItemStack main = player.getMainHandItem();
        if(main.getItem() == ModItemsRegister.AMULET_OF_RESILIENCE.get()) return main;

        ItemStack off =  player.getOffhandItem();
        if(off.getItem() == ModItemsRegister.AMULET_OF_RESILIENCE.get()) return off;

        return ItemStack.EMPTY;
    }

    public static ItemStack findAmuletOfReturning(Player player) {
        // 2. mainHand
        ItemStack main =  player.getMainHandItem();
        if(main.getItem() == ModItemsRegister.AMULET_OF_RETURNING) return main;

        // 3. offHand
        ItemStack off = player.getOffhandItem();
        if(off.getItem() == ModItemsRegister.AMULET_OF_RETURNING) return off;

        return ItemStack.EMPTY;
    }

    private FindItemHelper() {}
}

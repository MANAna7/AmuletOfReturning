package com.hatsukaze.amuletofreturning.compat.curios;

import com.hatsukaze.amuletofreturning.item.AmuletOfReturning;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

public class CuriosHelper {
    /**
     * Curios Slotからアミュレットがあるかどうか判定
     * 呼び出し側にisLoaded()必須
     */
    public static ItemStack findAmulet(ServerPlayer player) {
        return CuriosApi.getCuriosInventory(player)
                .map(inv -> inv.findFirstCurio(
                        item -> item.getItem() instanceof AmuletOfReturning))
                .flatMap(r -> r)
                .map(SlotResult::stack)
                //なかったら空で返す
                .orElse(ItemStack.EMPTY);
    }
}

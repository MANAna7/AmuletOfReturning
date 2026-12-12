package com.hatsukaze.amuletofreturning.resilience;

import com.hatsukaze.amuletofreturning.compat.curios.CuriosCompat;
import com.hatsukaze.amuletofreturning.compat.curios.CuriosResilience;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * 「手元」の範囲を一か所で定義する：メイン（ホットバー含む）、防具、オフハンド、カーソル、Curios。
 * バックパックの中は見ない。
 */
public final class ResilienceSlots {

    /**
     * 手元の全スロットに op を適用する。
     * op が受け取ったスタックをそのまま返せば「変更なし、またはその場で書き換え済み」。
     * 別のスタックを返せば、そのスロットを差し替える。
     */
    public static void transformAll(Player player, UnaryOperator<ItemStack> op) {
        for (NonNullList<ItemStack> slots : vanillaCompartments(player.getInventory())) {
            for (int i = 0; i < slots.size(); i++) {
                ItemStack before = slots.get(i);
                ItemStack after = op.apply(before);
                if (after != before) slots.set(i, after);
            }
        }

        ItemStack carried = player.containerMenu.getCarried();
        ItemStack carriedAfter = op.apply(carried);
        if (carriedAfter != carried) player.containerMenu.setCarried(carriedAfter);

        if (CuriosCompat.isLoaded()) CuriosResilience.transformAll(player, op);
    }

    /** 手元のどこかに条件を満たすスタックがあるか */
    public static boolean anyMatch(Player player, Predicate<ItemStack> predicate) {
        for (NonNullList<ItemStack> slots : vanillaCompartments(player.getInventory())) {
            for (ItemStack s : slots) {
                if (predicate.test(s)) return true;
            }
        }
        if (predicate.test(player.containerMenu.getCarried())) return true;
        return CuriosCompat.isLoaded() && CuriosResilience.anyMatch(player, predicate);
    }

    public static List<NonNullList<ItemStack>> vanillaCompartments(Inventory inv) {
        return List.of(inv.items, inv.armor, inv.offhand);
    }

    private ResilienceSlots() {}
}

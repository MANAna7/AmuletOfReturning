package com.hatsukaze.amuletofreturning.register;

import com.hatsukaze.amuletofreturning.AmuletOfReturningMain;
import com.hatsukaze.amuletofreturning.item.AmuletOfResilience;
import com.hatsukaze.amuletofreturning.item.AmuletOfReturning;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;


public class ModItemsRegister {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, AmuletOfReturningMain.MODID);

    public static final Supplier<Item> AMULET_OF_RETURNING = register("amulet_of_returning", AmuletOfReturning::new);
    public static final Supplier<Item> AMULET_OF_RESILIENCE = register("amulet_of_resilience", AmuletOfResilience::new);
    /** 2個目の起動などで役目を終えた Amulet of Resilience。今は何もしない（将来のレシピ素材用） */
    public static final Supplier<Item> SPENT_AMULET_OF_RESILIENCE = register("spent_amulet_of_resilience",
            () -> new Item(new Item.Properties().stacksTo(16)));

    //Supplier　ファクトリークラス
    private static <T extends Item> Supplier<T> register(
            String name, Supplier<T> item) {
        return ITEMS.register(name, item);
    }
}

package com.hatsukaze.amuletofreturning.resilience;

import com.hatsukaze.amuletofreturning.AmuletOfReturningMain;
import com.hatsukaze.amuletofreturning.data.ResilienceActivation;
import com.hatsukaze.amuletofreturning.item.AmuletOfResilience;
import com.hatsukaze.amuletofreturning.register.ModDataComponentRegister;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * 「何を守るか」の判定をここに集める。判定を変えたくなったらこのクラスだけ触ればいい。
 */
public final class ResilienceRules {

    /** データパックで守る対象から外すためのタグ */
    public static final TagKey<Item> EXCLUDED = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(AmuletOfReturningMain.MODID, "resilience_excluded"));

    /**
     * 起動時に印を付けてよいか。
     * スタックできるものは使い捨て扱いで守らない。入れ物は中身ごと残ると戦利品の抜け道になるので、
     * 中身を扱う仕組みができるまで守らない。
     */
    public static boolean isEligible(ItemStack stack) {
        return !stack.isEmpty()
                && stack.getMaxStackSize() == 1
                && !(stack.getItem() instanceof AmuletOfResilience)
                && !stack.is(EXCLUDED)
                && !isContainer(stack);
    }

    /** 死亡時に守るか。印が今の起動と一致し、今も条件を満たし、消滅の呪いが付いていないもの */
    public static boolean isProtected(ItemStack stack, UUID session) {
        return session.equals(stack.get(ModDataComponentRegister.RESILIENCE_TAG.get()))
                && isEligible(stack)
                && !EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP);
    }

    /**
     * 中身を持つアイテムか。
     * バニラのバンドル・シュルカーは component で、mod のバックパックの多くは
     * アイテムハンドラーの capability で見分ける（NeoForge はシュルカーにも capability を登録している）。
     */
    public static boolean isContainer(ItemStack stack) {
        return stack.has(DataComponents.CONTAINER)
                || stack.has(DataComponents.BUNDLE_CONTENTS)
                || stack.getCapability(Capabilities.ItemHandler.ITEM) != null;
    }

    /** 今の起動に対応するアミュレットか */
    public static boolean isActiveAmulet(ItemStack stack, UUID session) {
        ResilienceActivation activation = stack.get(ModDataComponentRegister.ACTIVATED_RESILIENCE.get());
        return activation != null && activation.session().equals(session);
    }

    /** 自分が起動したが、今の起動ではないアミュレット（＝使用済みにすべきもの）か */
    public static boolean isSpentAmulet(ItemStack stack, Player owner, @Nullable UUID session) {
        ResilienceActivation activation = stack.get(ModDataComponentRegister.ACTIVATED_RESILIENCE.get());
        return activation != null
                && activation.owner().equals(owner.getUUID())
                && !activation.session().equals(session);
    }

    private ResilienceRules() {}
}

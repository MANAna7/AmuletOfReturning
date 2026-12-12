package com.hatsukaze.amuletofreturning.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Amulet of Resilience の死亡時スナップショット。
 * items / armor / offhand はインベントリの区画と同じ長さで、インデックス = スロット番号。
 * 保護対象でないスロットは ItemStack.EMPTY で埋めて位置を保持する。
 *
 * @param items   メインインベントリ（ホットバー含む36スロット）
 * @param armor   防具4スロット
 * @param offhand オフハンド1スロット
 * @param extras  スロットを持たない場所（カーソル、2x2クラフト枠）から拾ったもの。空きに追加する
 */
public record SnapshotData(
        List<ItemStack> items,
        List<ItemStack> armor,
        List<ItemStack> offhand,
        List<ItemStack> extras
) {
    // EMPTY を含むので OPTIONAL_CODEC（通常の CODEC は空スタックを拒否する）
    public static final Codec<SnapshotData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("items").forGetter(SnapshotData::items),
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("armor").forGetter(SnapshotData::armor),
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("offhand").forGetter(SnapshotData::offhand),
            ItemStack.OPTIONAL_CODEC.listOf().optionalFieldOf("extras", List.of()).forGetter(SnapshotData::extras)
    ).apply(inst, SnapshotData::new));
}

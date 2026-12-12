package com.hatsukaze.amuletofreturning.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.UUID;

/**
 * 起動済み Amulet of Resilience に付く印。
 *
 * @param owner   起動したプレイヤー。他人の起動済みアミュレットには手を出さないために使う
 * @param session 起動ごとに発行する UUID。装備側の RESILIENCE_TAG と照合する
 */
public record ResilienceActivation(UUID owner, UUID session) {
    public static final Codec<ResilienceActivation> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            UUIDUtil.CODEC.fieldOf("owner").forGetter(ResilienceActivation::owner),
            UUIDUtil.CODEC.fieldOf("session").forGetter(ResilienceActivation::session)
    ).apply(inst, ResilienceActivation::new));
}

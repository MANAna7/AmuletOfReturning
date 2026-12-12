package com.hatsukaze.amuletofreturning.resilience;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.Consumer;

/**
 * プレイヤーごとの「今の起動」の UUID を保持する。
 * PERSISTED_NBT_TAG の下に置くので、死亡やエンドからの帰還でプレイヤーが作り直されても消えない
 * （persistentData の直下は作り直しで失われる）。
 */
public final class ResilienceSession {
    private static final String KEY = "resilience_session";

    @Nullable
    public static UUID get(Player player) {
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        return persisted.hasUUID(KEY) ? persisted.getUUID(KEY) : null;
    }

    public static void set(Player player, UUID session) {
        editPersisted(player, t -> t.putUUID(KEY, session));
    }

    public static void clear(Player player) {
        editPersisted(player, t -> t.remove(KEY));
    }

    /**
     * PERSISTED_NBT_TAG を書き換える。
     * getCompound は未存在時に「切り離された」新規タグを返すので、必ず put し直す。
     */
    public static void editPersisted(Player player, Consumer<CompoundTag> edit) {
        CompoundTag data = player.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        edit.accept(persisted);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
    }

    private ResilienceSession() {}
}

package com.hatsukaze.amuletofreturning.compat.curios;

import net.neoforged.fml.ModList;

/**
 * Curios modの依存を隔離するクラス
 * 入っていなければ全て false / no-op
 */
public final class CuriosCompat {
    private static final String CURIOS_MODID = "curios";

    /**
     * ロードされているか
     */
    public static boolean isLoaded() {
        return ModList.get().isLoaded(CURIOS_MODID);
    }
    private CuriosCompat() {}
}

package com.hatsukaze.amuletofreturning.register;

import com.hatsukaze.amuletofreturning.AmuletOfReturningMain;
import com.hatsukaze.amuletofreturning.compat.waystones.WaystoneBindData;
import com.hatsukaze.amuletofreturning.data.ResilienceActivation;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.UUID;
import java.util.function.Supplier;

public class ModDataComponentRegister {

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, AmuletOfReturningMain.MODID);

    public static final Supplier<DataComponentType<WaystoneBindData>> WAYSTONE_BIND =
            DATA_COMPONENTS.register("waystone_bind", () ->
                DataComponentType.<WaystoneBindData>builder()
                    .persistent(WaystoneBindData.CODEC)
                    .build()
    );
    /** 起動済み Amulet of Resilience の印（持ち主 + 起動ごとの UUID） */
    public static final Supplier<DataComponentType<ResilienceActivation>> ACTIVATED_RESILIENCE =
            DATA_COMPONENTS.register("activated_resilience", () ->
                DataComponentType.<ResilienceActivation>builder()
                    .persistent(ResilienceActivation.CODEC)
                    .build()
    );

    /** 起動時に登録した装備の印（起動ごとの UUID）。スタックできないものにだけ付く */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> RESILIENCE_TAG =
            DATA_COMPONENTS.register("resilience_tag", () ->
                 DataComponentType.<UUID>builder()
                            .persistent(UUIDUtil.CODEC)
                            .build()
            );

}
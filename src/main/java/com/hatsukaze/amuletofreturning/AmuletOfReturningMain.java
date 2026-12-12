package com.hatsukaze.amuletofreturning;

import com.hatsukaze.amuletofreturning.compat.curios.CuriosCompat;
import com.hatsukaze.amuletofreturning.compat.curios.CuriosResilience;
import com.hatsukaze.amuletofreturning.register.*;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;


@SuppressWarnings("SpellCheckingInspection")
@Mod(AmuletOfReturningMain.MODID)
public class AmuletOfReturningMain {
    public static final String MODID = "amuletofreturning";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AmuletOfReturningMain(IEventBus modEventBus, ModContainer modContainer) {
        ModItemsRegister.ITEMS.register(modEventBus);
        ModParticleRegister.PARTICLES.register(modEventBus);
        ModNetworkRegister.register(modEventBus);
        ModCreativeTabRegister.CREATIVE_MODE_TABS.register(modEventBus);
        ModDataComponentRegister.DATA_COMPONENTS.register(modEventBus);

        // Curios が入っているときだけ Curios 側のクラスを読み込む
        if (CuriosCompat.isLoaded()) {
            CuriosResilience.registerListeners();
        }

//        modEventBus.addListener(AmuletOfReturningClientHandler::registerParticles);
    }
}
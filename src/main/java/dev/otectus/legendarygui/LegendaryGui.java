package dev.otectus.legendarygui;

import com.mojang.logging.LogUtils;
import dev.otectus.legendarygui.client.LegendaryGuiClient;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkConstants;
import org.slf4j.Logger;

@Mod(LegendaryGui.MOD_ID)
public final class LegendaryGui {
    public static final String MOD_ID = "legendarygui";
    public static final Logger LOGGER = LogUtils.getLogger();

    public LegendaryGui() {
        ModLoadingContext.get().registerExtensionPoint(
                IExtensionPoint.DisplayTest.class,
                () -> new IExtensionPoint.DisplayTest(
                        () -> NetworkConstants.IGNORESERVERONLY,
                        (remoteVersion, isFromServer) -> true
                )
        );
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.CLIENT,
                LegendaryGuiConfig.CLIENT_SPEC,
                "legendarygui-client.toml"
        );

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> LegendaryGuiClient.init(modBus));
    }
}

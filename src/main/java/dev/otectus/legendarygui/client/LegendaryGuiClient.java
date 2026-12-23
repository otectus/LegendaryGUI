package dev.otectus.legendarygui.client;

import dev.otectus.legendarygui.LegendaryGui;
import dev.otectus.legendarygui.client.advancements.AdvancementsScreenEvents;
import dev.otectus.legendarygui.client.host.IntegrationRegistry;
import dev.otectus.legendarygui.client.host.TabStateMemory;
import dev.otectus.legendarygui.client.host.UnifiedTabCoordinator;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Physical-client bootstrap for Legendary GUI. Referenced strictly through
 * {@code DistExecutor.unsafeRunWhenOn(Dist.CLIENT, ...)} so dedicated servers never load client classes.
 */
public final class LegendaryGuiClient {
    private LegendaryGuiClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(LegendaryGuiClient::onClientSetup);
        modBus.addListener(LegendaryGuiClient::onRegisterReloadListeners);

        MinecraftForge.EVENT_BUS.addListener(LegendaryGuiClient::onClientLogout);
        UnifiedTabCoordinator.registerForgeEvents();
        AdvancementsScreenEvents.register();
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            IntegrationRegistry.registerAllLoaded();
            LegendaryGui.LOGGER.info("Legendary GUI client initialized.");
        });
    }

    private static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) LegendaryGuiClient::onResourcesReloaded);
    }

    private static void onResourcesReloaded(ResourceManager resources) {
        LegendaryGuiTheme.updateFromResources(resources);
    }

    private static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        TabStateMemory.clearAll();
    }
}

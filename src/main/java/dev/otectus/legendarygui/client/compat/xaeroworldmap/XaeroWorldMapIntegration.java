package dev.otectus.legendarygui.client.compat.xaeroworldmap;

import dev.otectus.legendarygui.LegendaryGui;
import dev.otectus.legendarygui.client.host.TabStateMemory;
import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import xaero.map.WorldMapSession;
import xaero.map.gui.GuiMap;

/**
 * Unified Legendary Tabs host for Xaero's World Map ({@code xaero.map.gui.GuiMap}) with a centered
 * {@link LegendaryGuiLayout#wideWindow} viewport, high-Z tab layer above Xaero's Z=973 UI pass,
 * direct screen opening (eliminating {@code M} keybind collisions with Map Atlases), and
 * one-click Windowed / Fullscreen toggle.
 */
public final class XaeroWorldMapIntegration implements UnifiedScreenHost {
    public static final int TAB_Z_BOOST = 1050;
    private static final Set<String> SCREENS = Set.of("xaero.map.gui.GuiMap");

    private static boolean fullscreenExpanded = false;

    public XaeroWorldMapIntegration() {
        TabStateMemory.registerResetHook(() -> fullscreenExpanded = false);
    }

    public static boolean isFullscreenExpanded() {
        return fullscreenExpanded;
    }

    public static void toggleFullscreenExpanded() {
        fullscreenExpanded = !fullscreenExpanded;
    }

    @Override
    public String id() {
        return "xaeros_map";
    }

    @Override
    public String legendaryTabId() {
        return "xaeros_map";
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enableXaeroWorldMap();
    }

    @Override
    public TabHostBounds computeBounds(Screen screen, Player player) {
        if (fullscreenExpanded) {
            return TabHostBounds.HIDDEN;
        }
        return TabHostBounds.fromRect(LegendaryGuiLayout.wideWindow(screen.width, screen.height), TAB_Z_BOOST);
    }

    @Override
    public boolean tryOpenTargetScreen(Player player) {
        if (!LegendaryGuiConfig.enableXaeroWorldMap()) return false;
        try {
            WorldMapSession session = WorldMapSession.getCurrentSession();
            Minecraft mc = Minecraft.getInstance();
            if (session != null && session.isUsable() && mc != null) {
                mc.setScreen(new GuiMap(null, null, session.getMapProcessor(), mc.getCameraEntity()));
                return true;
            }
        } catch (Throwable e) {
            LegendaryGui.LOGGER.warn("Failed to open Xaero's World Map directly: {}", e.getMessage());
        }
        return false;
    }
}

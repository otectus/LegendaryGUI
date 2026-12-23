package dev.otectus.legendarygui.client.compat.journeymap;

import dev.otectus.legendarygui.LegendaryGui;
import dev.otectus.legendarygui.client.host.TabStateMemory;
import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.lang.reflect.Method;
import java.util.Set;
import journeymap.client.ui.UIManager;
import journeymap.client.ui.fullscreen.Fullscreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;

/**
 * Unified Legendary Tabs host for JourneyMap's {@link Fullscreen} map screen:
 * <ul>
 *   <li>Defaults to a centered {@link LegendaryGuiLayout#wideWindow} viewport with persistent tabs.</li>
 *   <li>Supports one-click toggling between Windowed (tabbed) and Fullscreen modes.</li>
 *   <li>Fixes opening JourneyMap 6 on Legendary Tabs 2.1 ({@code getOrOpenFullscreenMap} with
 *       {@code openFullscreenMap} fallback for JourneyMap 5).</li>
 * </ul>
 */
public final class JourneyMapIntegration implements UnifiedScreenHost {
    public static final int TAB_Z_BOOST = 1050;
    private static final Set<String> SCREENS = Set.of(Fullscreen.class.getName());

    private static boolean fullscreenExpanded = false;

    public JourneyMapIntegration() {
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
        return "journey_map";
    }

    @Override
    public String legendaryTabId() {
        return "journey_map";
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enableJourneyMap();
    }

    @Override
    public TabHostBounds computeBounds(Screen screen, Player player) {
        if (fullscreenExpanded) {
            return TabHostBounds.HIDDEN;
        }
        return TabHostBounds.fromRect(LegendaryGuiLayout.wideWindow(screen.width, screen.height), TAB_Z_BOOST);
    }

    @Override
    public boolean isTextInputFocused(Screen screen) {
        if (screen instanceof Fullscreen jm) {
            return jm.isChatOpen() || jm.isSearchFocused();
        }
        return false;
    }

    @Override
    public boolean tryOpenTargetScreen(Player player) {
        if (!LegendaryGuiConfig.enableJourneyMap()) return false;
        try {
            // JourneyMap 6's getOrOpenFullscreenMap() returns null whenever a non-JM screen is open,
            // so clear the current screen first before delegating to UIManager.
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.screen != null && !(mc.screen instanceof Fullscreen)) {
                mc.setScreen(null);
            }
            UIManager ui = UIManager.INSTANCE;
            for (String name : new String[]{"getOrOpenFullscreenMap", "openFullscreenMap"}) {
                try {
                    Method m = ui.getClass().getMethod(name);
                    m.invoke(ui);
                    return true;
                } catch (NoSuchMethodException ignored) {
                }
            }
        } catch (Throwable e) {
            LegendaryGui.LOGGER.warn("Failed to open JourneyMap fullscreen map: {}", e.getMessage());
        }
        return false;
    }
}

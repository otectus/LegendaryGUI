package dev.otectus.legendarygui.client.compat.lso;

import dev.otectus.legendarygui.LegendaryGui;
import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import sfiomn.legendarysurvivaloverhaul.client.ClientHooks;
import sfiomn.legendarysurvivaloverhaul.client.screens.BodyHealthScreen;

/**
 * Unified Legendary Tabs host for Legendary Survival Overhaul's {@link BodyHealthScreen}
 * (176x183), preserving right-side tutorial drawer and healing-item auto-close behavior while
 * opening directly via {@link ClientHooks#openBodyHealthScreen(Player)} from any active tab.
 */
public final class BodyHealthIntegration implements UnifiedScreenHost {
    private static final Set<String> SCREENS = Set.of(BodyHealthScreen.class.getName());

    @Override
    public String id() {
        return "body_damage";
    }

    @Override
    public String legendaryTabId() {
        return "body_damage";
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enableBodyHealth();
    }

    @Override
    public TabHostBounds computeBounds(Screen screen, Player player) {
        int left = (screen.width - BodyHealthScreen.HEALTH_SCREEN_WIDTH) / 2;
        int top = (screen.height - BodyHealthScreen.HEALTH_SCREEN_HEIGHT) / 2;
        return TabHostBounds.of(left, top, BodyHealthScreen.HEALTH_SCREEN_WIDTH, BodyHealthScreen.HEALTH_SCREEN_HEIGHT);
    }

    @Override
    public boolean tryOpenTargetScreen(Player player) {
        if (!LegendaryGuiConfig.enableBodyHealth()) return false;
        try {
            ClientHooks.openBodyHealthScreen(player);
            return true;
        } catch (Throwable e) {
            LegendaryGui.LOGGER.warn("Failed to open LSO BodyHealthScreen directly: {}", e.getMessage());
        }
        return false;
    }
}

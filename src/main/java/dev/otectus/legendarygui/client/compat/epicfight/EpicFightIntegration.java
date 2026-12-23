package dev.otectus.legendarygui.client.compat.epicfight;

import dev.otectus.legendarygui.LegendaryGui;
import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import yesman.epicfight.client.ClientEngine;
import yesman.epicfight.client.gui.screen.SkillEditScreen;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;

/**
 * Unified Legendary Tabs host for Epic Fight's {@link SkillEditScreen} (exact 208x200 bounds)
 * with direct screen opening to eliminate {@code K} keybind collisions with Pufferfish's Skills.
 */
public final class EpicFightIntegration implements UnifiedScreenHost {
    public static final int PANEL_WIDTH = 208;
    public static final int PANEL_HEIGHT = 200;

    private static final Set<String> SCREENS = Set.of(SkillEditScreen.class.getName());

    @Override
    public String id() {
        return "epic_fight";
    }

    @Override
    public String legendaryTabId() {
        return "epic_fight";
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enableEpicFight();
    }

    @Override
    public TabHostBounds computeBounds(Screen screen, Player player) {
        int left = screen.width / 2 - PANEL_WIDTH / 2;
        int top = screen.height / 2 - PANEL_HEIGHT / 2;
        if (top < LegendaryGuiLayout.TAB_HEIGHT && top >= LegendaryGuiLayout.TAB_HEIGHT - 4) {
            // At 1280x720 scale 3 (top = 20), tuck bottom 2px behind the panel's black top border
            // rather than overlapping it.
            return TabHostBounds.topBehind(left, LegendaryGuiLayout.TAB_HEIGHT, PANEL_WIDTH, PANEL_HEIGHT);
        }
        return TabHostBounds.of(left, top, PANEL_WIDTH, PANEL_HEIGHT);
    }

    @Override
    public boolean tryOpenTargetScreen(Player player) {
        if (!LegendaryGuiConfig.enableEpicFight()) return false;
        try {
            LocalPlayerPatch patch = ClientEngine.getInstance().getPlayerPatch();
            Minecraft mc = Minecraft.getInstance();
            if (patch != null && patch.getSkillCapability() != null && mc != null) {
                mc.setScreen(new SkillEditScreen(player, patch.getSkillCapability()));
                return true;
            }
        } catch (Throwable e) {
            LegendaryGui.LOGGER.warn("Failed to open Epic Fight SkillEditScreen directly: {}", e.getMessage());
        }
        return false;
    }
}

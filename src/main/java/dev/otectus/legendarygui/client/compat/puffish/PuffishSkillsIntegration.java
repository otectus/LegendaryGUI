package dev.otectus.legendarygui.client.compat.puffish;

import dev.otectus.legendarygui.LegendaryGui;
import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.puffish.skillsmod.client.SkillsClientMod;
import net.puffish.skillsmod.client.gui.SkillsScreen;

/**
 * Unified Legendary Tabs host for Pufferfish's Skills ({@link SkillsScreen}) with direct screen
 * opening to eliminate {@code K} keybind collisions with Epic Fight.
 */
public final class PuffishSkillsIntegration implements UnifiedScreenHost {
    private static final Set<String> SCREENS = Set.of(SkillsScreen.class.getName());

    @Override
    public String id() {
        return "pufferfish_skills";
    }

    @Override
    public String legendaryTabId() {
        return "pufferfish_skills";
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enablePuffishSkills();
    }

    @Override
    public TabHostBounds computeBounds(Screen screen, Player player) {
        return TabHostBounds.fromRect(LegendaryGuiLayout.wideWindow(screen.width, screen.height));
    }

    @Override
    public boolean tryOpenTargetScreen(Player player) {
        if (!LegendaryGuiConfig.enablePuffishSkills()) return false;
        try {
            SkillsClientMod.getInstance().openScreen(Optional.empty());
            return true;
        } catch (Throwable e) {
            LegendaryGui.LOGGER.warn("Failed to open Pufferfish's Skills directly: {}", e.getMessage());
        }
        return false;
    }
}

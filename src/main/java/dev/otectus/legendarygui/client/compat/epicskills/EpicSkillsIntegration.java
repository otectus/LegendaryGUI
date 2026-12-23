package dev.otectus.legendarygui.client.compat.epicskills;

import com.yesman.epicskills.client.gui.screen.SkillTreeScreen;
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
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;

/**
 * Unified Legendary Tabs host for Epic Fight: Skill Tree ({@link SkillTreeScreen}) with direct
 * screen opening to eliminate {@code N} keybind collisions with JourneyMap Waypoints.
 */
public final class EpicSkillsIntegration implements UnifiedScreenHost {
    private static final Set<String> SCREENS = Set.of(SkillTreeScreen.class.getName());

    @Override
    public String id() {
        return "epic_fight_skill_tree";
    }

    @Override
    public String legendaryTabId() {
        return "epic_fight_skill_tree";
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enableEpicSkills();
    }

    @Override
    public TabHostBounds computeBounds(Screen screen, Player player) {
        if (screen instanceof SkillTreeScreen sts && sts.isBackgroundMode()) {
            return TabHostBounds.HIDDEN;
        }
        return TabHostBounds.fromRect(LegendaryGuiLayout.wideWindow(screen.width, screen.height));
    }

    @Override
    public boolean tryOpenTargetScreen(Player player) {
        if (!LegendaryGuiConfig.enableEpicSkills()) return false;
        try {
            LocalPlayerPatch patch = ClientEngine.getInstance().getPlayerPatch();
            Minecraft mc = Minecraft.getInstance();
            if (patch != null && mc != null) {
                mc.setScreen(new SkillTreeScreen(patch));
                return true;
            }
        } catch (Throwable e) {
            LegendaryGui.LOGGER.warn("Failed to open Epic Fight SkillTreeScreen directly: {}", e.getMessage());
        }
        return false;
    }
}

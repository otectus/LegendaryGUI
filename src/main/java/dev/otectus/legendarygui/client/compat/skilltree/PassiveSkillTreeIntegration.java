package dev.otectus.legendarygui.client.compat.skilltree;

import daripher.skilltree.client.screen.SkillTreeScreen;
import daripher.skilltree.client.screen.SkillTreeSelectionScreen;
import daripher.skilltree.client.widget.SkillTreeWidgets;
import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.lang.reflect.Field;
import java.util.Set;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;

/**
 * Unified Legendary Tabs host for Passive Skill Tree ({@link SkillTreeScreen} and
 * {@link SkillTreeSelectionScreen}).
 */
public final class PassiveSkillTreeIntegration implements UnifiedScreenHost {
    private static final Set<String> SCREENS = Set.of(
            SkillTreeScreen.class.getName(),
            SkillTreeSelectionScreen.class.getName()
    );

    private static Field widgetsField;

    @Override
    public String id() {
        return "passive_skill_tree";
    }

    @Override
    public String legendaryTabId() {
        return "passive_skill_tree";
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enablePassiveSkillTree();
    }

    @Override
    public TabHostBounds computeBounds(Screen screen, Player player) {
        if (screen instanceof SkillTreeSelectionScreen) {
            return TabHostBounds.fromRect(LegendaryGuiLayout.compactWindow(screen.width, screen.height));
        }
        return TabHostBounds.fromRect(LegendaryGuiLayout.wideWindow(screen.width, screen.height));
    }

    @Override
    public boolean isTextInputFocused(Screen screen) {
        if (screen instanceof SkillTreeScreen) {
            try {
                if (widgetsField == null) {
                    widgetsField = SkillTreeScreen.class.getDeclaredField("skillTreeWidgets");
                    widgetsField.setAccessible(true);
                }
                Object obj = widgetsField.get(screen);
                if (obj instanceof SkillTreeWidgets widgets) {
                    for (AbstractWidget w : widgets.getWidgets()) {
                        if (w instanceof EditBox box && box.canConsumeInput()) {
                            return true;
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return false;
    }
}

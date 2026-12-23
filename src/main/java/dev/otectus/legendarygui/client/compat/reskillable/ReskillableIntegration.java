package dev.otectus.legendarygui.client.compat.reskillable;

import dev.otectus.legendarygui.client.host.TabStateMemory;
import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;

/**
 * Unified Legendary Tabs hosts for Reskillable Reimagined ({@code reskillable}) and legacy/ported
 * Rereskillable ({@code rereskillable}), sharing session page state cleanup on disconnect.
 */
public final class ReskillableIntegration {
    private static int savedPage = 0;
    private static int savedSkillSubPage = 0;
    private static int savedPerkSubPage = 0;

    static {
        TabStateMemory.registerResetHook(ReskillableIntegration::resetSessionState);
    }

    private ReskillableIntegration() {}

    public static void resetSessionState() {
        savedPage = 0;
        savedSkillSubPage = 0;
        savedPerkSubPage = 0;
    }

    public static int savedPage() {
        return savedPage;
    }

    public static int savedSkillSubPage() {
        return savedSkillSubPage;
    }

    public static int savedPerkSubPage() {
        return savedPerkSubPage;
    }

    public static void saveState(int page, int skillSubPage, int perkSubPage) {
        savedPage = page;
        savedSkillSubPage = skillSubPage;
        savedPerkSubPage = perkSubPage;
    }

    public static UnifiedScreenHost createReskillableReimaginedHost() {
        return new UnifiedScreenHost() {
            private static final Set<String> SCREENS = Set.of("net.bandit.reskillable.client.screen.SkillScreen");

            @Override
            public String id() {
                return "reskillable_reimagined";
            }

            @Override
            public String legendaryTabId() {
                return "reskillable_reimagined";
            }

            @Override
            public Set<String> screenClassNames() {
                return SCREENS;
            }

            @Override
            public boolean isConfigEnabled() {
                return LegendaryGuiConfig.enableReskillable();
            }

            @Override
            public TabHostBounds computeBounds(Screen screen, Player player) {
                return TabHostBounds.of((screen.width - 176) / 2, (screen.height - 166) / 2, 176, 166);
            }
        };
    }

    public static UnifiedScreenHost createRereskillableHost() {
        return new UnifiedScreenHost() {
            private static final Set<String> SCREENS = Set.of("majik.rereskillable.client.screen.SkillScreen");

            @Override
            public String id() {
                return "rereskillable";
            }

            @Override
            public String legendaryTabId() {
                return "reskillable";
            }

            @Override
            public Set<String> screenClassNames() {
                return SCREENS;
            }

            @Override
            public boolean isConfigEnabled() {
                return LegendaryGuiConfig.enableRereskillable();
            }

            @Override
            public TabHostBounds computeBounds(Screen screen, Player player) {
                return TabHostBounds.of((screen.width - 176) / 2, (screen.height - 166) / 2, 176, 166);
            }
        };
    }
}

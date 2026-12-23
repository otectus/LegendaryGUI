package dev.otectus.legendarygui.client.compat.jobsplus;

import com.daqem.jobsplus.client.gui.jobs.JobsScreen;
import com.daqem.jobsplus.client.gui.jobs.components.JobsComponent;
import com.daqem.uilib.api.component.IComponent;
import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;

/**
 * Unified Legendary Tabs host for Jobs+ (supporting both Jobs+ 2.x {@code gui.jobs.JobsScreen}
 * and legacy Jobs+ 1.x {@code screen.JobsScreen}) with exact 302x206 alignment and top clearance.
 */
public final class JobsPlusIntegration implements UnifiedScreenHost {
    public static final int PANEL_WIDTH = 302;
    public static final int PANEL_HEIGHT = 206;

    private static final Set<String> SCREENS = Set.of(
            "com.daqem.jobsplus.client.gui.jobs.JobsScreen",
            "com.daqem.jobsplus.client.screen.JobsScreen"
    );

    @Override
    public String id() {
        return "jobsplus";
    }

    @Override
    public String legendaryTabId() {
        return "jobsplus";
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enableJobsPlus();
    }

    @Override
    public TabHostBounds computeBounds(Screen screen, Player player) {
        try {
            if (screen instanceof JobsScreen jobsScreen) {
                for (IComponent comp : jobsScreen.getComponents()) {
                    if (comp instanceof JobsComponent jc) {
                        // background.png has 4px of transparent air above the leather cover (2..3px for torn parchment tips).
                        // Tuck tabs +6px down and render BEHIND the open book so they emerge seamlessly from the binding.
                        int insetX = 6;
                        int tuckY = 6;
                        return TabHostBounds.topBehind(
                                jc.getTotalX() + insetX,
                                jc.getTotalY() + tuckY,
                                Math.max(40, jc.getWidth() - insetX * 2),
                                jc.getHeight());
                    }
                }
            }
        } catch (LinkageError ignored) {
            // Fallback for legacy Jobs+ 1.x which does not use uilib JobsComponent
        }
        int left = (screen.width - PANEL_WIDTH) / 2;
        int top = LegendaryGuiLayout.ensureTopClearance((screen.height - PANEL_HEIGHT) / 2, PANEL_HEIGHT, screen.height);
        return TabHostBounds.of(left, top, PANEL_WIDTH, PANEL_HEIGHT);
    }
}

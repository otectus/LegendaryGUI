package dev.otectus.legendarygui.client.compat.backpacks;

import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;

/**
 * Unified Legendary Tabs host for Quark Oddities' tall (176x224) {@code BackpackInventoryScreen},
 * keeping tabs docked/visible across tight GUI scales and smoothly tracking Recipe Book shifts.
 */
public final class QuarkOdditiesIntegration implements UnifiedScreenHost {
    private static final Set<String> SCREENS = Set.of(
            "org.violetmoon.quark.addons.oddities.client.screen.BackpackInventoryScreen"
    );

    @Override
    public String id() {
        return "quark_oddities";
    }

    @Override
    public String legendaryTabId() {
        // Uses Legendary Tabs' built-in InventoryTab (not a DataDrivenTabBase)
        return null;
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enableQuarkOddities();
    }

    @Override
    public boolean supportsInventoryKeySwitch() {
        return false;
    }

    @Override
    public TabHostBounds computeBounds(Screen screen, Player player) {
        if (screen instanceof AbstractContainerScreen<?> container) {
            int left = container.getGuiLeft();
            int top = container.getGuiTop();
            int w = container.getXSize();
            int h = container.getYSize();
            if (top < LegendaryGuiLayout.TAB_HEIGHT && LegendaryGuiConfig.dockTabsOnUltraTallContainers()) {
                // On tight viewports (e.g. 720p scale 3 where top=8), dock vertical tabs flush to
                // the right container wall so they never cover the Helmet slot or player portrait,
                // and track Recipe Book shifts cleanly.
                return TabHostBounds.rightDock(left + w, top + 4, Math.max(80, h - 8));
            }
            return TabHostBounds.of(left, top, w, h);
        }
        return TabHostBounds.of((screen.width - 176) / 2, (screen.height - 224) / 2, 176, 224);
    }
}

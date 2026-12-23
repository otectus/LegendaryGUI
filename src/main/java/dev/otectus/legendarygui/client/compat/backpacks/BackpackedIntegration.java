package dev.otectus.legendarygui.client.compat.backpacks;

import dev.otectus.legendarygui.LegendaryGui;
import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;

/**
 * Unified Legendary Tabs host for MrCrayfish's Backpacked (compatible with both 2.x and 3.x):
 * <ul>
 *   <li>On Backpacked 3.x at normal viewports, anchors tabs cleanly to the narrow centered cream
 *       title header plate so edge tabs never overhang in mid-air above the leather shoulders.</li>
 *   <li>On ultra-tall tight viewports ({@code guiTop < 22}), docks a vertical side tab rail flush
 *       against the right edge of the lower player Inventory box so tabs never cover the Backpack
 *       title or augment/tool sidebars.</li>
 *   <li>Opens directly via Backpacked's server packet to eliminate {@code B} keybind collisions.</li>
 * </ul>
 */
public final class BackpackedIntegration implements UnifiedScreenHost {
    private static final Set<String> SCREENS = Set.of(
            "com.mrcrayfish.backpacked.client.gui.screen.inventory.BackpackScreen"
    );

    private static final int BP3_INVENTORY_WIDTH = 176;
    private static final int BP3_INVENTORY_HEIGHT = 101;
    private static final int BP3_LABEL_PADDING = 5;

    private static boolean layoutsFieldResolved = false;
    private static Field layoutsField = null;

    @Override
    public String id() {
        return "backpacked";
    }

    @Override
    public String legendaryTabId() {
        return "backpacked";
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enableBackpacked();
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

            boolean isBp3 = isBackpacked3(container);
            if (isBp3) {
                if (top < LegendaryGuiLayout.TAB_HEIGHT && LegendaryGuiConfig.dockTabsOnUltraTallContainers()) {
                    // Dock cleanly along the right outer edge of the lower 176x101 Inventory container
                    int invLeft = left + (w - BP3_INVENTORY_WIDTH) / 2;
                    int invTop = top + h - BP3_INVENTORY_HEIGHT;
                    return TabHostBounds.rightDock(invLeft + BP3_INVENTORY_WIDTH, invTop + 1, BP3_INVENTORY_HEIGHT - 2);
                }
                int[] header = resolveBp3TitleHeader(container, left, top, w);
                return TabHostBounds.of(header[0], top, header[1], h);
            }

            if (top < LegendaryGuiLayout.TAB_HEIGHT && LegendaryGuiConfig.dockTabsOnUltraTallContainers()) {
                return TabHostBounds.rightDock(left + w, top + 4, Math.max(80, h - 8));
            }
            return TabHostBounds.of(left, top, w, h);
        }
        return TabHostBounds.of((screen.width - 176) / 2, (screen.height - 166) / 2, 176, 166);
    }

    private static boolean isBackpacked3(Screen screen) {
        if (!layoutsFieldResolved) {
            layoutsFieldResolved = true;
            try {
                Field f = screen.getClass().getDeclaredField("layouts");
                f.setAccessible(true);
                layoutsField = f;
            } catch (Throwable ignored) {
                layoutsField = null;
            }
        }
        return layoutsField != null;
    }

    /**
     * Locates Backpacked 3.x's top title {@link Layout} (the cream header bar sitting above the
     * leather backpack body) so top tabs align strictly across the header plate with zero overhang.
     */
    private static int[] resolveBp3TitleHeader(Screen screen, int guiLeft, int guiTop, int guiWidth) {
        try {
            if (layoutsField != null) {
                Object val = layoutsField.get(screen);
                if (val instanceof List<?> list) {
                    for (Object obj : list) {
                        if (obj instanceof Layout layout) {
                            if (layout.getY() < guiTop + 16 && layout.getWidth() >= 60) {
                                int hx = layout.getX() - BP3_LABEL_PADDING + 2;
                                int hw = layout.getWidth() + BP3_LABEL_PADDING * 2 - 4;
                                return new int[]{hx, Math.max(56, hw)};
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        int fallbackW = Math.min(guiWidth, 134);
        int fallbackX = guiLeft + (guiWidth - fallbackW) / 2;
        return new int[]{fallbackX, fallbackW};
    }

    @Override
    public boolean tryOpenTargetScreen(Player player) {
        if (!LegendaryGuiConfig.enableBackpacked()) return false;
        try {
            Class<?> networkCls = Class.forName("com.mrcrayfish.backpacked.network.Network");
            Object play = networkCls.getMethod("getPlay").invoke(null);
            Class<?> msgCls = Class.forName("com.mrcrayfish.backpacked.network.message.MessageOpenBackpack");
            Object msg = msgCls.getDeclaredConstructor().newInstance();
            for (Method m : play.getClass().getMethods()) {
                if ("sendToServer".equals(m.getName()) && m.getParameterCount() == 1) {
                    m.invoke(play, msg);
                    return true;
                }
            }
        } catch (Throwable e) {
            LegendaryGui.LOGGER.warn("Failed to open Backpacked directly: {}", e.getMessage());
        }
        return false;
    }
}

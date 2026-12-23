package dev.otectus.legendarygui.client.compat.backpacks;

import dev.otectus.legendarygui.LegendaryGui;
import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.network.BackpackOpenMessage;
import net.p3pp3rf1y.sophisticatedbackpacks.network.SBPPacketHandler;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/**
 * Unified Legendary Tabs host for Sophisticated Backpacks:
 * <ul>
 *   <li>Uses live {@link AbstractContainerScreen} bounds for every backpack tier/upgrade size.</li>
 *   <li>Detects Curios-equipped backpacks (via isolated {@link CuriosBridge}) so the Legendary Tab
 *       remains enabled when worn on the back, without requiring Curios to be installed.</li>
 *   <li>Automatically yields if the dedicated {@code sophisticatedtab} addon is installed so tabs
 *       are never duplicated.</li>
 * </ul>
 */
public final class SophisticatedBackpacksIntegration implements UnifiedScreenHost {
    private static final Set<String> SCREENS = Set.of(
            "net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen"
    );

    private final boolean sophisticatedTabLoaded;
    private final boolean curiosLoaded;

    public SophisticatedBackpacksIntegration() {
        this.sophisticatedTabLoaded = ModList.get().isLoaded("sophisticatedtab");
        this.curiosLoaded = ModList.get().isLoaded("curios");
    }

    @Override
    public String id() {
        return "sophisticated_backpacks";
    }

    @Override
    public String legendaryTabId() {
        return "sophisticated_backpacks";
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return !this.sophisticatedTabLoaded && LegendaryGuiConfig.enableSophisticatedBackpacks();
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
                // On ultra-tall backpacks (e.g. Diamond Backpack at 720p where top=0), dock a
                // vertical tab rail cleanly along the right backpack wall below the Settings gear
                // button (y=4..28) and above the lower inventory step-in.
                int dockTop = top + 30;
                int dockHeight = Math.max(76, h - 126);
                return TabHostBounds.rightDock(left + w, dockTop, dockHeight);
            }
            return TabHostBounds.of(left, top, w, h);
        }
        return TabHostBounds.of((screen.width - 176) / 2, (screen.height - 166) / 2, 176, 166);
    }

    @Override
    public Boolean overrideTabEnabled(Player player, boolean defaultEnabled) {
        if (defaultEnabled || !this.curiosLoaded) {
            return null;
        }
        if (CuriosBridge.hasCuriosBackpack(player)) {
            return true;
        }
        return null;
    }

    @Override
    public boolean tryOpenTargetScreen(Player player) {
        if (!isConfigEnabled()) return false;
        try {
            SBPPacketHandler.INSTANCE.sendToServer(new BackpackOpenMessage());
            return true;
        } catch (Throwable e) {
            LegendaryGui.LOGGER.warn("Failed to open Sophisticated Backpacks directly: {}", e.getMessage());
        }
        return false;
    }

    /** Isolated holder so Curios API classes are never resolved when Curios is absent. */
    private static final class CuriosBridge {
        static boolean hasCuriosBackpack(Player player) {
            try {
                return CuriosApi.getCuriosHelper().getCuriosHandler(player).map(handler -> {
                    for (Map.Entry<String, ICurioStacksHandler> entry : handler.getCurios().entrySet()) {
                        IDynamicStackHandler stacks = entry.getValue().getStacks();
                        for (int i = 0; i < stacks.getSlots(); i++) {
                            ItemStack stack = stacks.getStackInSlot(i);
                            if (!stack.isEmpty() && stack.getItem() instanceof BackpackItem) {
                                return true;
                            }
                        }
                    }
                    return false;
                }).orElse(false);
            } catch (Throwable ignored) {
                return false;
            }
        }
    }
}

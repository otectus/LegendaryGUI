package dev.otectus.legendarygui.client.compat.backpacks;

import com.tiviacz.travelersbackpack.capability.CapabilityUtils;
import com.tiviacz.travelersbackpack.client.screens.BackpackScreen;
import com.tiviacz.travelersbackpack.network.ServerboundActionTagPacket;
import dev.otectus.legendarygui.LegendaryGui;
import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;

/**
 * Unified Legendary Tabs host for Traveler's Backpack:
 * <ul>
 *   <li>Uses live {@link AbstractContainerScreen} bounds (handles wide 11-column bags, fluid tanks,
 *       and scrollable clamped heights automatically).</li>
 *   <li>Suppresses tabs when inspecting a placed world block-entity backpack.</li>
 *   <li>Fixes missing {@code target_screen_class} active-tab highlighting.</li>
 *   <li>Supports Traveler's Backpack's native wearable capability when Curios is not installed.</li>
 * </ul>
 */
public final class TravelersBackpackIntegration implements UnifiedScreenHost {
    private static final Set<String> SCREENS = Set.of(BackpackScreen.class.getName());

    @Override
    public String id() {
        return "travelers_backpack";
    }

    @Override
    public String legendaryTabId() {
        return "travelers_backpack";
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enableTravelersBackpack();
    }

    @Override
    public boolean supportsInventoryKeySwitch() {
        return false;
    }

    @Override
    public TabHostBounds computeBounds(Screen screen, Player player) {
        if (screen instanceof BackpackScreen tbScreen) {
            if (tbScreen.getWrapper() != null && tbScreen.getWrapper().getOpenContext().isBlockEntity()) {
                return TabHostBounds.HIDDEN;
            }
            return TabHostBounds.of(tbScreen.getGuiLeft(), tbScreen.getGuiTop(), tbScreen.getXSize(), tbScreen.getYSize());
        }
        if (screen instanceof AbstractContainerScreen<?> container) {
            return TabHostBounds.of(container.getGuiLeft(), container.getGuiTop(), container.getXSize(), container.getYSize());
        }
        return TabHostBounds.of((screen.width - 176) / 2, (screen.height - 166) / 2, 176, 166);
    }

    @Override
    public boolean matchesActiveTab(Screen screen) {
        if (screen instanceof BackpackScreen tbScreen && tbScreen.getWrapper() != null) {
            return !tbScreen.getWrapper().getOpenContext().isBlockEntity();
        }
        return true;
    }

    @Override
    public Boolean overrideTabEnabled(Player player, boolean defaultEnabled) {
        if (defaultEnabled) {
            return null;
        }
        try {
            if (CapabilityUtils.isWearingBackpack(player)) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    @Override
    public boolean tryOpenTargetScreen(Player player) {
        if (!LegendaryGuiConfig.enableTravelersBackpack()) return false;
        try {
            ServerboundActionTagPacket.create(ServerboundActionTagPacket.OPEN_SCREEN);
            return true;
        } catch (Throwable e) {
            LegendaryGui.LOGGER.warn("Failed to open Traveler's Backpack directly: {}", e.getMessage());
        }
        return false;
    }
}

package dev.otectus.legendarygui.client.compat.inventory;

import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;

/**
 * Unified Legendary Tabs host covering the core Inventory screen family: Vanilla
 * {@link InventoryScreen}, Curios API ({@code CuriosScreenV2} / {@code CuriosScreen}), and Cosmetic
 * Armor Reworked ({@code GuiCosArmorInventory}). Tracks live {@code guiLeft/guiTop} shifts when
 * toggling Recipe Book or side drawers.
 */
public final class InventoryFamilyIntegration implements UnifiedScreenHost {
    private final Set<String> screens;

    public InventoryFamilyIntegration() {
        Set<String> set = new LinkedHashSet<>();
        set.add(InventoryScreen.class.getName());
        if (ModList.get().isLoaded("curios")) {
            set.add("top.theillusivec4.curios.client.gui.CuriosScreenV2");
            set.add("top.theillusivec4.curios.client.gui.CuriosScreen");
        }
        if (ModList.get().isLoaded("cosmeticarmorreworked")) {
            set.add("lain.mods.cos.impl.client.gui.GuiCosArmorInventory");
        }
        this.screens = Set.copyOf(set);
    }

    @Override
    public String id() {
        return "inventory_family";
    }

    @Override
    public String legendaryTabId() {
        return null;
    }

    @Override
    public Set<String> screenClassNames() {
        return this.screens;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enableInventoryFamily();
    }

    @Override
    public boolean supportsInventoryKeySwitch() {
        return false;
    }

    @Override
    public TabHostBounds computeBounds(Screen screen, Player player) {
        if (screen instanceof AbstractContainerScreen<?> container) {
            return TabHostBounds.of(container.getGuiLeft(), container.getGuiTop(), container.getXSize(), container.getYSize());
        }
        return TabHostBounds.of((screen.width - 176) / 2, (screen.height - 166) / 2, 176, 166);
    }
}

package dev.otectus.legendarygui.client.compat.mapatlases;

import dev.otectus.legendarygui.LegendaryGui;
import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import pepjebs.mapatlases.client.MapAtlasesClient;
import pepjebs.mapatlases.client.screen.AtlasOverviewScreen;

/**
 * Unified Legendary Tabs host for Map Atlases ({@link AtlasOverviewScreen}) with live
 * {@code bigTexture} + {@code globalScale} dimensions, lectern/pin-only suppression, and text focus
 * detection while naming pins.
 */
public final class MapAtlasesIntegration implements UnifiedScreenHost {
    private static final Set<String> SCREENS = Set.of(AtlasOverviewScreen.class.getName());

    @Override
    public String id() {
        return "map_atlases";
    }

    @Override
    public String legendaryTabId() {
        return "map_atlases";
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enableMapAtlases();
    }

    @Override
    public TabHostBounds computeBounds(Screen screen, Player player) {
        if (screen instanceof AtlasOverviewScreen atlas && screen instanceof AtlasScreenAccess access) {
            if (access.legendarygui$isLectern() || access.legendarygui$isPinOnly()) {
                return TabHostBounds.HIDDEN;
            }
            float scale = atlas.globalScale > 0.0F ? atlas.globalScale : 1.0F;
            int w = Math.round(access.legendarygui$bookWidth() * scale);
            int h = Math.round(access.legendarygui$bookHeight() * scale);
            int left = (screen.width - w) / 2;
            int top = (screen.height - h) / 2;
            // atlas_background.png has 5px (unscaled) of transparent air above the leather cover for the
            // 3 silver binder rings. Tuck tabs behind the leather outline (+6.5*scale) and inset inside
            // the rounded leather corners so the metallic rings pass cleanly in front of the tabbed dividers.
            int insetX = Math.round(7.0F * scale);
            int tuckY = Math.round(6.5F * scale);
            return TabHostBounds.topBehind(left + insetX, top + tuckY, Math.max(40, w - insetX * 2), h);
        }
        return TabHostBounds.topBehind((screen.width - 162) / 2 + 7, (screen.height - 167) / 2 + 7, 148, 167);
    }

    @Override
    public boolean matchesActiveTab(Screen screen) {
        if (screen instanceof AtlasScreenAccess access) {
            return !access.legendarygui$isLectern() && !access.legendarygui$isPinOnly();
        }
        return true;
    }

    @Override
    public boolean isTextInputFocused(Screen screen) {
        if (screen instanceof AtlasOverviewScreen atlas) {
            return atlas.isEditingText();
        }
        return false;
    }

    @Override
    public boolean tryOpenTargetScreen(Player player) {
        if (!LegendaryGuiConfig.enableMapAtlases()) return false;
        try {
            ItemStack atlas = MapAtlasesClient.getCurrentActiveAtlas();
            if (atlas != null && !atlas.isEmpty()) {
                MapAtlasesClient.openScreen(atlas, null, false);
                return true;
            }
        } catch (Throwable e) {
            LegendaryGui.LOGGER.warn("Failed to open Map Atlases directly: {}", e.getMessage());
        }
        return false;
    }
}

package dev.otectus.legendarygui.client.compat.diet;

import com.illusivesoulworks.diet.client.screen.DietScreen;
import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;

/**
 * Unified Legendary Tabs host for Diet ({@link DietScreen}) using live {@code ySize} computed from
 * the active food-group suite instead of a hardcoded 248x160 assumption.
 */
public final class DietIntegration implements UnifiedScreenHost {
    private static final Set<String> SCREENS = Set.of(DietScreen.class.getName());

    @Override
    public String id() {
        return "diet";
    }

    @Override
    public String legendaryTabId() {
        return "diet";
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enableDiet();
    }

    @Override
    public TabHostBounds computeBounds(Screen screen, Player player) {
        int w = 248;
        int h = 160;
        if (screen instanceof DietScreenAccess access) {
            w = access.legendarygui$xSize() > 0 ? access.legendarygui$xSize() : 248;
            h = access.legendarygui$ySize() > 0 ? access.legendarygui$ySize() : 160;
        }
        return TabHostBounds.of((screen.width - w) / 2, (screen.height - h) / 2, w, h);
    }
}

package dev.otectus.legendarygui.client.advancements;

import dev.otectus.legendarygui.client.host.TabStateMemory;
import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.world.entity.player.Player;

/**
 * Unified Legendary Tabs host for vanilla/Forge {@link AdvancementsScreen} and subclasses such as
 * Patchouli's {@code GuiAdvancementsExt}.
 */
public final class AdvancementsIntegration implements UnifiedScreenHost {
    private static final Set<String> SCREENS = Set.of(
            AdvancementsScreen.class.getName(),
            "vazkii.patchouli.client.gui.GuiAdvancementsExt"
    );

    public AdvancementsIntegration() {
        TabStateMemory.registerResetHook(AdvancementsScreenController::resetSessionState);
    }

    @Override
    public String id() {
        return "advancements";
    }

    @Override
    public String legendaryTabId() {
        return "advancements";
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enableAdvancements();
    }

    @Override
    public TabHostBounds computeBounds(Screen screen, Player player) {
        int winW = AdvancementsLayout.windowWidth(screen.width);
        int winH = AdvancementsLayout.windowHeight(screen.height);
        int left = (screen.width - winW) / 2;
        int top = (screen.height - winH) / 2;
        return TabHostBounds.of(left, top, winW, winH);
    }

    @Override
    public boolean isTextInputFocused(Screen screen) {
        if (screen instanceof AdvancementsScreenAccess access) {
            return access.legendarygui$controller().isSearchFocused();
        }
        return false;
    }
}

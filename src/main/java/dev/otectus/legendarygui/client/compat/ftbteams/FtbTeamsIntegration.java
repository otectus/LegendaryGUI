package dev.otectus.legendarygui.client.compat.ftbteams;

import dev.ftb.mods.ftblibrary.ui.BaseScreen;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.ScreenWrapper;
import dev.ftb.mods.ftblibrary.ui.TextBox;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbteams.client.gui.CreatePartyScreen;
import dev.ftb.mods.ftbteams.client.gui.MyTeamScreen;
import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;

/**
 * Unified Legendary Tabs host for FTB Teams ({@link MyTeamScreen} and {@link CreatePartyScreen}).
 * Independent of FTB Quests — only requires {@code ftblibrary} and {@code ftbteams}.
 */
public final class FtbTeamsIntegration implements UnifiedScreenHost {
    private static final Set<String> SCREENS = Set.of(
            MyTeamScreen.class.getName(),
            CreatePartyScreen.class.getName()
    );

    @Override
    public String id() {
        return "ftb_teams";
    }

    @Override
    public String legendaryTabId() {
        return "ftb_teams";
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enableFtbTeams();
    }

    @Override
    public TabHostBounds computeBounds(Screen screen, Player player) {
        if (screen instanceof ScreenWrapper wrapper && wrapper.getGui() != null) {
            BaseScreen gui = wrapper.getGui();
            int w = gui.width > 0 ? gui.width : LegendaryGuiLayout.compactWidth(screen.width);
            int h = gui.height > 0 ? gui.height : LegendaryGuiLayout.compactHeight(screen.height);
            int left = gui.getX();
            int top = gui.getY();
            if (left == 0 && top == 0 && w < screen.width) {
                left = (screen.width - w) / 2;
                top = (screen.height - h) / 2;
            }
            return TabHostBounds.of(left, top, w, h);
        }
        return TabHostBounds.fromRect(LegendaryGuiLayout.compactWindow(screen.width, screen.height));
    }

    @Override
    public boolean isTextInputFocused(Screen screen) {
        if (screen instanceof ScreenWrapper wrapper && wrapper.getGui() != null) {
            return hasFocusedTextBox(wrapper.getGui());
        }
        return false;
    }

    private static boolean hasFocusedTextBox(Panel panel) {
        for (Widget widget : panel.getWidgets()) {
            if (widget instanceof TextBox box && box.isFocused()) {
                return true;
            }
            if (widget instanceof Panel child && hasFocusedTextBox(child)) {
                return true;
            }
        }
        return false;
    }
}

package dev.otectus.legendarygui.client.compat.ftbquests;

import dev.ftb.mods.ftblibrary.ui.BaseScreen;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.ScreenWrapper;
import dev.ftb.mods.ftblibrary.ui.TextBox;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbquests.client.FTBQuestsClient;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.otectus.legendarygui.LegendaryGui;
import dev.otectus.legendarygui.client.host.UnifiedScreenHost;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;

/**
 * Unified Legendary Tabs host for FTB Quests' {@link QuestScreen}.
 */
public final class FtbQuestsIntegration implements UnifiedScreenHost {
    private static final Set<String> SCREENS = Set.of(QuestScreen.class.getName());

    @Override
    public String id() {
        return "ftb_quests";
    }

    @Override
    public String legendaryTabId() {
        return "ftb_quests";
    }

    @Override
    public Set<String> screenClassNames() {
        return SCREENS;
    }

    @Override
    public boolean isConfigEnabled() {
        return LegendaryGuiConfig.enableFtbQuests();
    }

    @Override
    public TabHostBounds computeBounds(Screen screen, Player player) {
        if (screen instanceof ScreenWrapper wrapper && wrapper.getGui() instanceof QuestScreen questScreen) {
            int w = questScreen.width > 0 ? questScreen.width : QuestGuiLayout.windowWidth(screen.width);
            int h = questScreen.height > 0 ? questScreen.height : QuestGuiLayout.windowHeight(screen.height);
            int left = questScreen.getX();
            int top = questScreen.getY();
            if (left == 0 && top == 0 && w < screen.width) {
                left = (screen.width - w) / 2;
                top = (screen.height - h) / 2;
            }
            return TabHostBounds.of(left, top, w, h);
        }
        int w = QuestGuiLayout.windowWidth(screen.width);
        int h = QuestGuiLayout.windowHeight(screen.height);
        return TabHostBounds.of((screen.width - w) / 2, (screen.height - h) / 2, w, h);
    }

    @Override
    public boolean isTextInputFocused(Screen screen) {
        if (screen instanceof ScreenWrapper wrapper) {
            BaseScreen gui = wrapper.getGui();
            if (gui != null && hasFocusedTextBox(gui)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean tryOpenTargetScreen(Player player) {
        if (!LegendaryGuiConfig.enableFtbQuests()) return false;
        try {
            FTBQuestsClient.openGui();
            return true;
        } catch (Throwable e) {
            LegendaryGui.LOGGER.warn("Failed to open FTB Quests directly: {}", e.getMessage());
        }
        return false;
    }

    public static boolean hasFocusedTextBox(Panel panel) {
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

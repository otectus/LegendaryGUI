package dev.otectus.legendarygui.client.advancements;

import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;

/**
 * Forge client screen-event hooks for {@code AdvancementsScreen}, routing mouse scroll, mouse
 * release, character typing, and focused-search keystrokes through {@link AdvancementsScreenController}.
 */
public final class AdvancementsScreenEvents {
    private AdvancementsScreenEvents() {}

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, AdvancementsScreenEvents::onMouseScrolled);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, AdvancementsScreenEvents::onMouseReleased);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, AdvancementsScreenEvents::onCharacterTyped);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, AdvancementsScreenEvents::onKeyPressed);
    }

    private static void onMouseScrolled(ScreenEvent.MouseScrolled.Pre event) {
        if (!LegendaryGuiConfig.enableAdvancements()) return;
        if (!(event.getScreen() instanceof AdvancementsScreenAccess access)) return;
        if (access.legendarygui$controller().mouseScrolled(
                event.getMouseX(), event.getMouseY(), event.getScrollDelta(), access.legendarygui$selectedTab())) {
            event.setCanceled(true);
        }
    }

    private static void onMouseReleased(ScreenEvent.MouseButtonReleased.Pre event) {
        if (!LegendaryGuiConfig.enableAdvancements()) return;
        if (!(event.getScreen() instanceof AdvancementsScreenAccess access)) return;
        if (access.legendarygui$controller().mouseReleased(
                event.getMouseX(), event.getMouseY(), event.getButton(), access.legendarygui$selectedTab())) {
            event.setCanceled(true);
        }
    }

    private static void onCharacterTyped(ScreenEvent.CharacterTyped.Pre event) {
        if (!LegendaryGuiConfig.enableAdvancements()) return;
        if (!(event.getScreen() instanceof AdvancementsScreenAccess access)) return;
        if (access.legendarygui$controller().charTyped(event.getCodePoint(), event.getModifiers())) {
            event.setCanceled(true);
        }
    }

    private static void onKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (!LegendaryGuiConfig.enableAdvancements()) return;
        if (!(event.getScreen() instanceof AdvancementsScreenAccess access)) return;
        if (access.legendarygui$controller().keyPressed(
                event.getKeyCode(), event.getScanCode(), event.getModifiers(), access.legendarygui$selectedTab())) {
            event.setCanceled(true);
        }
    }
}

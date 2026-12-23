package dev.otectus.legendarygui.client.host;

import dev.otectus.legendarygui.client.layout.TabHostBounds;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;

/**
 * Modular descriptor for a screen family unified by Legendary GUI with Legendary Tabs.
 *
 * <p>Each optional mod integration implements one {@link UnifiedScreenHost} and registers it with
 * {@link UnifiedTabCoordinator} only when its mod is loaded.
 */
public interface UnifiedScreenHost {
    /** Unique integration key matching config and logging. */
    String id();

    /** Legendary Tabs {@code TabBase#getId()} value associated with this screen family (or {@code null} if none). */
    String legendaryTabId();

    /** Fully qualified screen identity class names (as returned by {@code TabsMenu.resolveScreenIdentity(screen).getName()}). */
    Set<String> screenClassNames();

    /** Whether this integration is currently enabled in {@code LegendaryGuiConfig}. */
    boolean isConfigEnabled();

    /**
     * Computes live host geometry for the given screen instance.
     * Return {@link TabHostBounds#HIDDEN} when tabs should be suppressed (for example, fullscreen map
     * mode, lectern atlas view, or modal overlay).
     */
    TabHostBounds computeBounds(Screen screen, Player player);

    /**
     * Whether pressing the Inventory key ({@code E}) on this screen may be handled by the unified
     * navigation coordinator (always {@code false} for {@code AbstractContainerScreen}s whose own
     * inventory-key close semantics must remain untouched).
     */
    default boolean supportsInventoryKeySwitch() {
        return true;
    }

    /**
     * Returns {@code true} when a text field, search bar, or chat box inside this screen currently
     * holds keyboard focus and must receive all keystrokes.
     */
    default boolean isTextInputFocused(Screen screen) {
        return false;
    }

    /**
     * Optional override for {@code DataDrivenTabBase#isEnabled(Player)} when stock Legendary Tabs'
     * datapack condition is overly narrow (e.g., non-Curios Traveler's Backpack or Curios-worn
     * Sophisticated Backpacks). Return {@code null} to keep Legendary Tabs' default result.
     */
    default Boolean overrideTabEnabled(Player player, boolean defaultEnabled) {
        return null;
    }

    /**
     * Optional override for opening this tab (e.g., fixing JourneyMap 6 on Legendary Tabs 2.1).
     * Return {@code true} if handled, {@code false} to fall through to Legendary Tabs' default action.
     */
    default boolean tryOpenTargetScreen(Player player) {
        return false;
    }

    /**
     * Optional predicate restricting {@code isCurrentlyUsed(Screen)} when a screen class can be
     * opened in a non-tabbed context (e.g., lectern Map Atlas or ground Traveler's Backpack).
     */
    default boolean matchesActiveTab(Screen screen) {
        return true;
    }
}

package dev.otectus.legendarygui.client.host;

import dev.otectus.legendarygui.LegendaryGui;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import sfiomn.legendarytabs.api.tabs_menu.TabBase;
import sfiomn.legendarytabs.api.tabs_menu.TabsMenu;
import sfiomn.legendarytabs.client.screens.NextTabsButton;
import sfiomn.legendarytabs.client.screens.TabButton;
import sfiomn.legendarytabs.config.Config;

/**
 * Coordinates every registered {@link UnifiedScreenHost} with Legendary Tabs' {@link TabsMenu},
 * ensuring persistent tab bars, dynamic live positioning, behind-book & side-docked seamless
 * attachments, automatic third-party tab fan-out, active-tab resolution, GL state hygiene, and
 * unified keyboard navigation.
 */
public final class UnifiedTabCoordinator {
    private static final Map<String, UnifiedScreenHost> HOSTS_BY_CLASS = new LinkedHashMap<>();
    private static final Map<String, List<UnifiedScreenHost>> HOSTS_BY_TAB_ID = new LinkedHashMap<>();
    private static final List<UnifiedScreenHost> ALL_HOSTS = new ArrayList<>();

    private static boolean renderingBehindPass = false;
    private static boolean behindRenderedThisFrame = false;

    private UnifiedTabCoordinator() {}

    public static void registerHost(UnifiedScreenHost host) {
        if (host == null) return;
        ALL_HOSTS.add(host);
        for (String className : host.screenClassNames()) {
            HOSTS_BY_CLASS.put(className, host);
        }
        if (host.legendaryTabId() != null && !host.legendaryTabId().isEmpty()) {
            HOSTS_BY_TAB_ID.computeIfAbsent(host.legendaryTabId(), k -> new ArrayList<>()).add(host);
        }
    }

    public static void registerForgeEvents() {
        // HIGH priority ensures ScreenInfo exists BEFORE third-party addons (like SophisticatedTab's
        // HIGHEST/Init.Pre or LegendaryTabs' NORMAL Init.Post) inspect or attach tabs.
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, UnifiedTabCoordinator::onScreenInitPre);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, UnifiedTabCoordinator::onScreenRenderPre);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, UnifiedTabCoordinator::onKeyPressedPre);
    }

    public static Optional<UnifiedScreenHost> findHost(Screen screen) {
        if (screen == null) return Optional.empty();
        Class<?> identity = TabsMenu.resolveScreenIdentity(screen);
        UnifiedScreenHost direct = HOSTS_BY_CLASS.get(identity.getName());
        if (direct != null && direct.isConfigEnabled()) {
            return Optional.of(direct);
        }
        // Also check the concrete Screen wrapper/subclass if resolveScreenIdentity returned something else
        if (identity != screen.getClass()) {
            UnifiedScreenHost wrapperHost = HOSTS_BY_CLASS.get(screen.getClass().getName());
            if (wrapperHost != null && wrapperHost.isConfigEnabled()) {
                return Optional.of(wrapperHost);
            }
        }
        // Check superclass chain for modded subclasses (e.g. Patchouli's GuiAdvancementsExt extends AdvancementsScreen)
        Class<?> sup = identity.getSuperclass();
        while (sup != null && sup != Object.class && sup != Screen.class) {
            UnifiedScreenHost inherited = HOSTS_BY_CLASS.get(sup.getName());
            if (inherited != null && inherited.isConfigEnabled()) {
                return Optional.of(inherited);
            }
            sup = sup.getSuperclass();
        }
        return Optional.empty();
    }

    public static Optional<UnifiedScreenHost> findHostByTabId(String tabId) {
        if (tabId == null) return Optional.empty();
        List<UnifiedScreenHost> list = HOSTS_BY_TAB_ID.get(tabId);
        if (list == null) return Optional.empty();
        for (UnifiedScreenHost host : list) {
            if (host.isConfigEnabled()) {
                return Optional.of(host);
            }
        }
        return Optional.empty();
    }

    public static TabHostBounds resolveBounds(Screen screen) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc != null ? mc.player : null;
        if (player == null || screen == null) {
            return TabHostBounds.HIDDEN;
        }
        Optional<UnifiedScreenHost> hostOpt = findHost(screen);
        if (hostOpt.isEmpty()) {
            return null;
        }
        return hostOpt.get().computeBounds(screen, player);
    }

    /**
     * Ensures that every managed screen has a {@link TabsMenu.ScreenInfo} entry and receives all
     * InventoryScreen tabs (including third-party addon tabs and custom datapack tabs) before
     * Legendary Tabs builds its {@link TabButton} widgets in {@code ScreenEvent.Init.Post}.
     */
    private static void onScreenInitPre(ScreenEvent.Init.Pre event) {
        Screen screen = event.getScreen();
        Optional<UnifiedScreenHost> hostOpt = findHost(screen);
        if (hostOpt.isEmpty()) return;

        UnifiedScreenHost host = hostOpt.get();
        Class<?> identity = TabsMenu.resolveScreenIdentity(screen);
        try {
            TabsMenu.ScreenInfo existing = TabsMenu.getScreenInfo(identity);
            if (existing == null) {
                TabsMenu.ensureScreenInfo(
                        identity,
                        player -> liveWidth(host, player),
                        player -> liveHeight(host, player),
                        null,
                        0,
                        0);
            } else {
                existing.width = player -> liveWidth(host, player);
                existing.height = player -> liveHeight(host, player);
            }
            if (LegendaryGuiConfig.fanOutThirdPartyTabs()) {
                mirrorInventoryTabsTo(identity);
            }
        } catch (RuntimeException | LinkageError e) {
            LegendaryGui.LOGGER.debug("Failed to ensure ScreenInfo for {}: {}", identity.getName(), e.getMessage());
        }
    }

    private static int liveWidth(UnifiedScreenHost host, Player player) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.screen != null) {
            TabHostBounds b = host.computeBounds(mc.screen, player);
            if (b != null && b.width() > 0) {
                return b.width();
            }
        }
        return LegendaryGuiLayout.COMPACT_TARGET_W;
    }

    private static int liveHeight(UnifiedScreenHost host, Player player) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.screen != null) {
            TabHostBounds b = host.computeBounds(mc.screen, player);
            if (b != null && b.height() > 0) {
                return b.height();
            }
        }
        return LegendaryGuiLayout.COMPACT_TARGET_H;
    }

    private static void mirrorInventoryTabsTo(Class<?> targetIdentity) {
        TabsMenu.ScreenInfo invInfo = TabsMenu.getScreenInfo(InventoryScreen.class);
        if (invInfo == null || invInfo.tabs == null) return;
        TabsMenu.ScreenInfo targetInfo = TabsMenu.getScreenInfo(targetIdentity);
        if (targetInfo == null) return;

        for (Map.Entry<Integer, List<TabBase>> entry : invInfo.tabs.entrySet()) {
            int priority = entry.getKey();
            for (TabBase tab : new ArrayList<>(entry.getValue())) {
                TabsMenu.addTabToScreen(tab, targetIdentity, targetInfo.width, targetInfo.height, priority);
            }
        }
    }

    /**
     * Continuously keeps Legendary Tabs button positions synchronized with live screen geometry
     * (handles resizes, Recipe Book shifts, dynamic scales, sidebar toggles, and clamped tall containers).
     */
    private static void onScreenRenderPre(ScreenEvent.Render.Pre event) {
        behindRenderedThisFrame = false;
        Screen screen = event.getScreen();
        TabHostBounds bounds = resolveBounds(screen);
        if (bounds == null) return;

        if (bounds.mode() == TabHostBounds.AttachmentMode.RIGHT_DOCK) {
            positionRightDockWidgets(screen, bounds.left(), bounds.top(), bounds.showTabs());
            return;
        }

        boolean allowClamp = LegendaryGuiConfig.dockTabsOnUltraTallContainers();
        int clampedTop = bounds.top();
        if (allowClamp && clampedTop - LegendaryGuiLayout.TAB_HEIGHT + Config.Baked.tabsMenuOffsetY < 0) {
            clampedTop = LegendaryGuiLayout.TAB_HEIGHT - Config.Baked.tabsMenuOffsetY;
        }

        positionTabWidgets(screen, bounds.left(), clampedTop, bounds.showTabs());
    }

    public static boolean isRightDocked(Screen screen) {
        TabHostBounds bounds = resolveBounds(screen);
        return bounds != null && bounds.showTabs() && bounds.mode() == TabHostBounds.AttachmentMode.RIGHT_DOCK;
    }

    public static boolean isRenderingBehindPass() {
        return renderingBehindPass;
    }

    public static boolean wasBehindRenderedThisFrame() {
        return behindRenderedThisFrame;
    }

    /**
     * Renders Legendary Tabs behind a screen's foreground artwork (used for {@link TabHostBounds.AttachmentMode#TOP_BEHIND}
     * screens such as open books, leather atlases with binder rings, and tight top borders).
     * Invoked after the dimmed screen backdrop and before the foreground panel texture draws.
     */
    public static void renderBehindTabs(Screen screen, GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        TabHostBounds bounds = resolveBounds(screen);
        if (bounds == null || !bounds.showTabs() || bounds.mode() != TabHostBounds.AttachmentMode.TOP_BEHIND) {
            return;
        }
        renderingBehindPass = true;
        behindRenderedThisFrame = true;
        try {
            TabsMenu.renderTabButtons(new ScreenEvent.Render.Post(screen, graphics, mouseX, mouseY, partialTick));
        } finally {
            renderingBehindPass = false;
        }
    }

    public static void positionRightDockWidgets(Screen screen, int rightEdgeX, int top, boolean visible) {
        for (GuiEventListener child : screen.children()) {
            if (child instanceof TabButton tabButton) {
                tabButton.visible = visible;
                tabButton.active = visible;
                tabButton.setX(rightEdgeX);
                tabButton.setY(top + tabButton.tabPositionIndex * LegendaryGuiLayout.SIDE_TAB_PITCH);
                tabButton.setWidth(LegendaryGuiLayout.SIDE_TAB_WIDTH);
                tabButton.setHeight(LegendaryGuiLayout.SIDE_TAB_HEIGHT);
            } else if (child instanceof NextTabsButton nextButton) {
                nextButton.visible = visible;
                nextButton.active = visible;
                nextButton.setX(rightEdgeX);
                nextButton.setY(top + nextButton.tabPositionIndex * LegendaryGuiLayout.SIDE_TAB_PITCH);
                nextButton.setWidth(LegendaryGuiLayout.SIDE_TAB_WIDTH);
                nextButton.setHeight(LegendaryGuiLayout.SIDE_NEXT_HEIGHT);
            }
        }
    }

    public static void positionTabWidgets(Screen screen, int left, int top, boolean visible) {
        for (GuiEventListener child : screen.children()) {
            if (child instanceof TabButton tabButton) {
                tabButton.visible = visible;
                tabButton.active = visible;
                tabButton.setWidth(LegendaryGuiLayout.TAB_WIDTH);
                tabButton.setHeight(LegendaryGuiLayout.TAB_HEIGHT);
                tabButton.updatePosition(left, top);
            } else if (child instanceof NextTabsButton nextButton) {
                nextButton.visible = visible;
                nextButton.active = visible;
                nextButton.setWidth(LegendaryGuiLayout.NEXT_BUTTON_WIDTH);
                nextButton.setHeight(21);
                nextButton.updatePosition(left, top);
            }
        }
    }

    /**
     * Unified Inventory key ({@code E}) navigation across all non-container unified screens.
     */
    private static void onKeyPressedPre(ScreenEvent.KeyPressed.Pre event) {
        LegendaryGuiConfig.InventoryKeyBehavior behavior = LegendaryGuiConfig.inventoryKeyBehavior();
        if (behavior == LegendaryGuiConfig.InventoryKeyBehavior.PASS_THROUGH) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.options == null) return;
        if (!mc.options.keyInventory.matches(event.getKeyCode(), event.getScanCode())) return;

        Screen screen = event.getScreen();
        if (screen instanceof AbstractContainerScreen<?>) return;

        Optional<UnifiedScreenHost> hostOpt = findHost(screen);
        if (hostOpt.isEmpty()) return;
        UnifiedScreenHost host = hostOpt.get();
        if (!host.supportsInventoryKeySwitch()) return;
        if (host.isTextInputFocused(screen) || hasVanillaTextFocus(screen)) return;

        if (behavior == LegendaryGuiConfig.InventoryKeyBehavior.RETURN_TO_INVENTORY) {
            mc.setScreen(new InventoryScreen(mc.player));
            event.setCanceled(true);
        } else if (behavior == LegendaryGuiConfig.InventoryKeyBehavior.CLOSE_SCREEN) {
            screen.onClose();
            event.setCanceled(true);
        }
    }

    public static boolean hasVanillaTextFocus(Screen screen) {
        GuiEventListener focused = screen.getFocused();
        if (focused instanceof EditBox editBox && editBox.canConsumeInput()) {
            return true;
        }
        return false;
    }

    /**
     * Resolves active-tab highlighting for {@link TabButton#setTabBase(TabBase)},
     * covering subclasses, companion screens, and datapacks missing {@code target_screen_class}.
     */
    public static Boolean resolveCurrentlyUsed(TabBase tab, Screen screen) {
        if (tab == null || screen == null) return null;
        Optional<UnifiedScreenHost> hostOpt = findHost(screen);
        if (hostOpt.isEmpty()) return null;
        UnifiedScreenHost host = hostOpt.get();
        String hostTabId = host.legendaryTabId();
        if (hostTabId == null) return null;
        if (hostTabId.equals(tab.getId())) {
            return host.matchesActiveTab(screen);
        }
        return null;
    }

    public static Boolean resolveTabEnabled(TabBase tab, Player player, boolean defaultResult) {
        if (tab == null || player == null) return null;
        Optional<UnifiedScreenHost> hostOpt = findHostByTabId(tab.getId());
        if (hostOpt.isEmpty()) return null;
        return hostOpt.get().overrideTabEnabled(player, defaultResult);
    }

    public static boolean tryOpenTab(TabBase tab, Player player) {
        if (tab == null || player == null) return false;
        Optional<UnifiedScreenHost> hostOpt = findHostByTabId(tab.getId());
        if (hostOpt.isEmpty()) return false;
        return hostOpt.get().tryOpenTargetScreen(player);
    }
}

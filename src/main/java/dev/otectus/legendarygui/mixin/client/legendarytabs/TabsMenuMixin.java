package dev.otectus.legendarygui.mixin.client.legendarytabs;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.otectus.legendarygui.client.host.UnifiedTabCoordinator;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.layout.TabHostBounds;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.client.event.ScreenEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sfiomn.legendarytabs.api.tabs_menu.TabBase;
import sfiomn.legendarytabs.api.tabs_menu.TabsMenu;
import sfiomn.legendarytabs.client.screens.NextTabsButton;
import sfiomn.legendarytabs.client.screens.TabButton;
import sfiomn.legendarytabs.config.Config;

/**
 * Integrates {@link UnifiedTabCoordinator} with Legendary Tabs' {@link TabsMenu} so all unified
 * screens receive accurate live positioning, tall-container clearance clamping, clean GL depth
 * state, high-Z layer elevation (for fullscreen maps), and reliable click interception.
 */
@Mixin(value = TabsMenu.class, remap = false)
public abstract class TabsMenuMixin {
    @Shadow @Final private static Map<Class<?>, TabsMenu.ScreenInfo> tabsScreens;
    @Shadow private static int leftScreenPos;
    @Shadow private static int topScreenPos;
    @Shadow private static int startTabIndex;
    @Shadow private static int currentTabsCount;
    @Shadow private static List<TabBase> enabledTabs;
    @Shadow private static boolean drawingTabButtons;

    @Inject(method = "initScreenButtons", at = @At("HEAD"), cancellable = true, remap = false)
    private static void legendarygui$initUnifiedButtons(ScreenEvent.Init.Post event, CallbackInfo ci) {
        Screen screen = event.getScreen();
        TabHostBounds bounds = UnifiedTabCoordinator.resolveBounds(screen);
        if (bounds == null) {
            return; // Not managed by Legendary GUI; preserve stock Legendary Tabs behavior.
        }
        ci.cancel();
        if (!bounds.showTabs()) {
            return;
        }
        if (bounds.mode() == TabHostBounds.AttachmentMode.TOP_BEHIND
                && !UnifiedTabCoordinator.isRenderingBehindPass()
                && UnifiedTabCoordinator.wasBehindRenderedThisFrame()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

        Class<?> screenIdentity = TabsMenu.resolveScreenIdentity(screen);
        TabsMenu.ScreenInfo screenInfo = tabsScreens.get(screenIdentity);
        if (screenInfo == null) {
            return;
        }

        boolean isRightDock = bounds.mode() == TabHostBounds.AttachmentMode.RIGHT_DOCK;
        int resolvedTop = bounds.top();
        if (!isRightDock) {
            boolean allowClamp = LegendaryGuiConfig.dockTabsOnUltraTallContainers();
            if (resolvedTop - LegendaryGuiLayout.TAB_HEIGHT + Config.Baked.tabsMenuOffsetY < 0) {
                if (!allowClamp) {
                    return;
                }
                resolvedTop = LegendaryGuiLayout.TAB_HEIGHT - Config.Baked.tabsMenuOffsetY;
            }
        }

        leftScreenPos = bounds.left();
        topScreenPos = resolvedTop;
        startTabIndex = 0;
        currentTabsCount = 0;
        enabledTabs = new ArrayList<>();

        for (List<TabBase> tabBases : screenInfo.tabs.values()) {
            for (TabBase tabBase : tabBases) {
                boolean defaultEnabled = tabBase.isEnabled(mc.player);
                Boolean override = UnifiedTabCoordinator.resolveTabEnabled(tabBase, mc.player, defaultEnabled);
                if (override != null ? override : defaultEnabled) {
                    enabledTabs.add(tabBase);
                }
            }
        }

        int capacity = isRightDock
                ? LegendaryGuiLayout.verticalTabCapacity(bounds.height(), enabledTabs.size())
                : LegendaryGuiLayout.horizontalTabCapacity(bounds.width(), Config.Baked.tabsMenuOffsetX, enabledTabs.size());

        // Auto-page to include the active tab so players always see which tab is open on narrow screens.
        if (capacity > 0 && enabledTabs.size() > capacity) {
            int activeIdx = -1;
            for (int i = 0; i < enabledTabs.size(); i++) {
                TabBase tab = enabledTabs.get(i);
                Boolean resolved = UnifiedTabCoordinator.resolveCurrentlyUsed(tab, screen);
                if (resolved != null ? resolved : tab.isCurrentlyUsed(screen)) {
                    activeIdx = i;
                    break;
                }
            }
            if (activeIdx >= capacity) {
                int pageStart = (activeIdx / capacity) * capacity;
                startTabIndex = Math.min(pageStart, enabledTabs.size() - capacity);
            }
        }

        for (int i = 0; i < capacity; i++) {
            TabBase tabBase = enabledTabs.get(startTabIndex + i);
            TabButton btn = new TabButton(tabBase, mc.player, screen, currentTabsCount, leftScreenPos, topScreenPos);
            if (isRightDock) {
                btn.setX(leftScreenPos);
                btn.setY(topScreenPos + currentTabsCount * LegendaryGuiLayout.SIDE_TAB_PITCH);
                btn.setWidth(LegendaryGuiLayout.SIDE_TAB_WIDTH);
                btn.setHeight(LegendaryGuiLayout.SIDE_TAB_HEIGHT);
            }
            event.addListener(btn);
            currentTabsCount++;
        }

        if (enabledTabs.size() > currentTabsCount) {
            NextTabsButton nextBtn = new NextTabsButton(
                    currentTabsCount, leftScreenPos, topScreenPos, screen,
                    button -> TabsMenu.nextTabButtons(screen));
            if (isRightDock) {
                nextBtn.setX(leftScreenPos);
                nextBtn.setY(topScreenPos + currentTabsCount * LegendaryGuiLayout.SIDE_TAB_PITCH);
                nextBtn.setWidth(LegendaryGuiLayout.SIDE_TAB_WIDTH);
                nextBtn.setHeight(LegendaryGuiLayout.SIDE_NEXT_HEIGHT);
            }
            event.addListener(nextBtn);
        }
    }

    @Inject(method = "renderTabButtons", at = @At("HEAD"), cancellable = true, remap = false)
    private static void legendarygui$renderUnifiedButtons(ScreenEvent.Render.Post event, CallbackInfo ci) {
        Screen screen = event.getScreen();
        TabHostBounds bounds = UnifiedTabCoordinator.resolveBounds(screen);
        if (bounds == null) {
            return;
        }
        ci.cancel();
        if (!bounds.showTabs()) {
            return;
        }
        if (bounds.mode() == TabHostBounds.AttachmentMode.TOP_BEHIND
                && !UnifiedTabCoordinator.isRenderingBehindPass()
                && UnifiedTabCoordinator.wasBehindRenderedThisFrame()) {
            return;
        }

        GuiGraphics graphics = event.getGuiGraphics();
        graphics.flush();
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        int zBoost = bounds.zBoost();
        if (zBoost != 0) {
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, (float) zBoost);
        }

        drawingTabButtons = true;
        try {
            for (GuiEventListener listener : new ArrayList<>(screen.children())) {
                if (listener instanceof TabButton tabButton && tabButton.visible) {
                    tabButton.render(graphics, event.getMouseX(), event.getMouseY(), event.getPartialTick());
                } else if (listener instanceof NextTabsButton nextButton && nextButton.visible) {
                    nextButton.render(graphics, event.getMouseX(), event.getMouseY(), event.getPartialTick());
                }
            }
        } finally {
            drawingTabButtons = false;
            if (zBoost != 0) {
                graphics.pose().popPose();
            }
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Inject(method = "onMouseClicked", at = @At("HEAD"), cancellable = true, remap = false)
    private static void legendarygui$clickUnifiedButtons(ScreenEvent.MouseButtonPressed.Pre event, CallbackInfo ci) {
        Screen screen = event.getScreen();
        TabHostBounds bounds = UnifiedTabCoordinator.resolveBounds(screen);
        if (bounds == null) {
            return;
        }
        if (!bounds.showTabs()) {
            ci.cancel();
            return;
        }
        for (GuiEventListener listener : new ArrayList<>(screen.children())) {
            if (listener instanceof TabButton tabButton && tabButton.visible && tabButton.mouseClicked(event.getMouseX(), event.getMouseY(), event.getButton())) {
                event.setCanceled(true);
                ci.cancel();
                return;
            }
            if (listener instanceof NextTabsButton nextButton && nextButton.visible && nextButton.mouseClicked(event.getMouseX(), event.getMouseY(), event.getButton())) {
                event.setCanceled(true);
                ci.cancel();
                return;
            }
        }
        ci.cancel();
    }
}

package dev.otectus.legendarygui.client.advancements;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.otectus.legendarygui.client.advancements.AdvancementsLayout.Bounds;
import dev.otectus.legendarygui.client.advancements.AdvancementsLayout.ScrollbarGeometry;
import dev.otectus.legendarygui.client.advancements.AdvancementsLayout.StatusFilter;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiPalette;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import dev.otectus.legendarygui.mixin.client.advancements.AdvancementTabAccessor;
import dev.otectus.legendarygui.mixin.client.advancements.AdvancementWidgetAccessor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

/**
 * Controller owning layout, category sidebar, search/status filtering, smooth cursor-anchored tree
 * zoom, drag-panning, and screen-space inspection cards for {@link AdvancementsScreen}.
 */
public final class AdvancementsScreenController {
    private static final ResourceLocation FALLBACK_BACKGROUND =
            new ResourceLocation("minecraft", "textures/gui/advancements/backgrounds/stone.png");

    private static boolean sessionSidebarCollapsed = false;
    private static StatusFilter sessionFilter = StatusFilter.ALL;
    private static String sessionSearchText = "";
    private static int sessionSidebarScrollPx = 0;
    private static boolean sessionHasOpenedBefore = false;
    private static final Map<ResourceLocation, TabCamera> CAMERA_CACHE = new HashMap<>();

    private final AdvancementsScreen screen;
    private final ClientAdvancements advancements;
    private final Map<Advancement, AdvancementTab> tabs;

    private final List<CategoryEntry> allCategories = new ArrayList<>();
    private final List<CategoryEntry> visibleCategories = new ArrayList<>();

    private boolean categoriesDirty = true;
    private boolean filterDirty = true;
    private boolean initializedSelection;

    private boolean searchFocused = false;
    private boolean draggingCanvas = false;
    private double dragDistance = 0.0D;
    private AdvancementWidget pressedNode = null;

    private boolean draggingScrollbar = false;
    private double scrollbarDragStartY = 0.0D;
    private double scrollbarDragStartThumbY = 0.0D;

    private int searchCycleCursor = -1;
    private char suppressNextChar = '\0';

    private record MatchTarget(CategoryEntry cat, AdvancementWidget widget) {}

    private static final class TabCamera {
        double panX;
        double panY;
        double displayZoom = AdvancementsLayout.DEFAULT_ZOOM;
        double targetZoom = AdvancementsLayout.DEFAULT_ZOOM;
        boolean hasCursorAnchor;
        double anchorLocalX;
        double anchorLocalY;
        int lastCanvasW;
        int lastCanvasH;
        boolean initialized;
        long lastFrameNanos;
    }

    private record NodeBounds(int minX, int minY, int maxX, int maxY) {}

    private record CategoryEntry(
            AdvancementTab tab,
            Advancement root,
            ResourceLocation id,
            String idString,
            String modDisplayName,
            Component title,
            String titleString,
            ItemStack icon,
            List<AdvancementWidget> allWidgets,
            int completedCount,
            int visibleCount,
            int matchCount,
            boolean titleMatchesQuery,
            boolean anyNodeMatchesQuery
    ) {}

    public AdvancementsScreenController(
            AdvancementsScreen screen,
            ClientAdvancements advancements,
            Map<Advancement, AdvancementTab> tabs) {
        this.screen = screen;
        this.advancements = advancements;
        this.tabs = tabs;
    }

    public static void resetSessionState() {
        sessionSidebarCollapsed = false;
        sessionFilter = StatusFilter.ALL;
        sessionSearchText = "";
        sessionSidebarScrollPx = 0;
        sessionHasOpenedBefore = false;
        CAMERA_CACHE.clear();
    }

    public void markCategoriesDirty() {
        this.categoriesDirty = true;
        this.filterDirty = true;
    }

    public void onInit() {
        if (!LegendaryGuiConfig.preserveSessionState()) {
            resetSessionState();
        }
        this.categoriesDirty = true;
        this.filterDirty = true;
        this.draggingCanvas = false;
        this.draggingScrollbar = false;
        this.pressedNode = null;
        this.searchFocused = false;
        this.initializedSelection = false;
    }

    public boolean isSearchFocused() {
        return this.searchFocused && !sessionSidebarCollapsed;
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, AdvancementTab selectedTab) {
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        boolean darkStone = LegendaryGuiTheme.isDarkStone();

        rebuildIfNeeded();
        AdvancementTab activeTab = ensureInitialSelection(selectedTab);

        Bounds b = AdvancementsLayout.computeBounds(this.screen.width, this.screen.height, sessionSidebarCollapsed);
        AdvancementsChrome.drawWindowFrame(graphics, b, darkStone);

        boolean hoverToggle = b.containsToggleBtn(mouseX, mouseY);
        AdvancementsChrome.drawIconButton(
                graphics, b.toggleBtnX(), b.toggleBtnY(), AdvancementsLayout.BUTTON_SIZE,
                hoverToggle, false, darkStone);
        AdvancementsChrome.drawCollapseIcon(
                graphics, b.toggleBtnX(), b.toggleBtnY(), sessionSidebarCollapsed, hoverToggle, darkStone);

        boolean hoverClear = b.containsClearSearch(mouseX, mouseY);
        AdvancementsChrome.drawSearchField(
                graphics, font, b, sessionSearchText, isSearchFocused(), hoverClear,
                darkStone, System.currentTimeMillis());

        CategoryEntry activeEntry = findEntry(activeTab);
        Component headerTitle = activeEntry != null ? activeEntry.title() : Component.translatable("gui.advancements");
        ItemStack headerIcon = activeEntry != null ? activeEntry.icon() : ItemStack.EMPTY;
        int headerDone = activeEntry != null ? activeEntry.completedCount() : 0;
        int headerTotal = activeEntry != null ? activeEntry.visibleCount() : 0;
        AdvancementsChrome.drawHeaderTitle(
                graphics, font, b, headerIcon, headerTitle, headerDone, headerTotal, darkStone);

        boolean hoverFilter = b.containsFilterBtn(mouseX, mouseY);
        AdvancementsChrome.drawIconButton(
                graphics, b.filterBtnX(), b.headerY(), AdvancementsLayout.BUTTON_SIZE,
                hoverFilter, sessionFilter != StatusFilter.ALL, darkStone);
        AdvancementsChrome.drawFilterIcon(
                graphics, b.filterBtnX(), b.headerY(), sessionFilter, hoverFilter, darkStone);

        boolean hoverCenter = b.containsCenterBtn(mouseX, mouseY);
        AdvancementsChrome.drawIconButton(
                graphics, b.centerBtnX(), b.headerY(), AdvancementsLayout.BUTTON_SIZE,
                hoverCenter, false, darkStone);
        AdvancementsChrome.drawCenterIcon(
                graphics, b.centerBtnX(), b.headerY(), hoverCenter, darkStone);

        CategoryEntry hoveredSidebarEntry = null;
        ScrollbarGeometry scrollGeo = AdvancementsLayout.computeSidebarScrollbar(b, this.visibleCategories.size());
        sessionSidebarScrollPx = Mth.clamp(sessionSidebarScrollPx, 0, scrollGeo.maxScroll());

        if (!b.sidebarCollapsed()) {
            hoveredSidebarEntry = renderSidebar(graphics, font, b, scrollGeo, activeTab, mouseX, mouseY, darkStone);
        }

        AdvancementWidget hoveredNode = null;
        TabCamera activeCamera = null;
        boolean hoverZoomPill = false;

        if (activeTab == null || this.allCategories.isEmpty()) {
            renderEmptyCanvas(graphics, font, b, darkStone);
        } else {
            activeCamera = ensureCamera(activeTab, b);
            NodeBounds bounds = computeVisibleBounds(activeTab);
            stepCameraZoom(activeCamera, b, bounds);
            hoverZoomPill = AdvancementsChrome.containsZoomPill(b, font, activeCamera.displayZoom, mouseX, mouseY);
            hoveredNode = renderTreeCanvas(
                    graphics, font, b, activeTab, activeEntry, activeCamera,
                    mouseX, mouseY, hoverZoomPill, darkStone);
        }

        if (hoveredNode != null) {
            AdvancementWidgetAccessor nodeAcc = (AdvancementWidgetAccessor) hoveredNode;
            DisplayInfo display = nodeAcc.legendarygui$display();
            if (display != null && activeCamera != null) {
                int nodeScreenX = b.canvasX() + Mth.floor(
                        activeCamera.panX + (hoveredNode.getX() + AdvancementsLayout.NODE_FRAME_OFFSET_X) * activeCamera.displayZoom);
                int nodeScreenY = b.canvasY() + Mth.floor(
                        activeCamera.panY + hoveredNode.getY() * activeCamera.displayZoom);
                int nodeScreenSize = Math.max(12, Mth.ceil(AdvancementsLayout.NODE_HIT_SIZE * activeCamera.displayZoom));
                AdvancementsChrome.drawAdvancementDetailCard(
                        graphics, font,
                        nodeScreenX, nodeScreenY, nodeScreenSize, nodeScreenSize,
                        this.screen.width, this.screen.height,
                        nodeAcc.legendarygui$advancement(), display, nodeAcc.legendarygui$progress(),
                        darkStone);
            }
        } else if (hoveredSidebarEntry != null) {
            List<Component> tip = new ArrayList<>();
            tip.add(hoveredSidebarEntry.title().copy().withStyle(ChatFormatting.GOLD));
            if (hoveredSidebarEntry.modDisplayName() != null && !hoveredSidebarEntry.modDisplayName().isEmpty()) {
                tip.add(Component.literal(hoveredSidebarEntry.modDisplayName()).withStyle(ChatFormatting.BLUE));
            }
            int pct = hoveredSidebarEntry.visibleCount() > 0
                    ? Math.round(100.0F * hoveredSidebarEntry.completedCount() / hoveredSidebarEntry.visibleCount())
                    : 0;
            tip.add(Component.literal(
                    hoveredSidebarEntry.completedCount() + " / " + hoveredSidebarEntry.visibleCount() + " (" + pct + "%)")
                    .withStyle(hoveredSidebarEntry.visibleCount() > 0
                            && hoveredSidebarEntry.completedCount() >= hoveredSidebarEntry.visibleCount()
                            ? ChatFormatting.GREEN : ChatFormatting.GRAY));
            AdvancementsChrome.drawTooltipAt(graphics, font, tip, mouseX, mouseY);
        } else if (hoverToggle) {
            AdvancementsChrome.drawTooltipAt(
                    graphics, font,
                    List.of(Component.translatable(sessionSidebarCollapsed
                            ? "gui.legendarygui.advancements.show_categories"
                            : "gui.legendarygui.advancements.hide_categories")),
                    mouseX, mouseY);
        } else if (hoverFilter) {
            AdvancementsChrome.drawTooltipAt(
                    graphics, font,
                    List.of(
                            Component.translatable("gui.legendarygui.advancements.filter.title", filterLabel(sessionFilter))
                                    .withStyle(ChatFormatting.GOLD),
                            Component.translatable("gui.legendarygui.advancements.filter.hint")
                                    .withStyle(ChatFormatting.GRAY)),
                    mouseX, mouseY);
        } else if (hoverCenter) {
            AdvancementsChrome.drawTooltipAt(
                    graphics, font,
                    List.of(Component.translatable("gui.legendarygui.advancements.center_view")),
                    mouseX, mouseY);
        } else if (hoverZoomPill) {
            AdvancementsChrome.drawTooltipAt(
                    graphics, font,
                    List.of(Component.translatable("gui.legendarygui.advancements.reset_zoom")),
                    mouseX, mouseY);
        }
    }

    private CategoryEntry renderSidebar(
            GuiGraphics graphics, Font font, Bounds b, ScrollbarGeometry scrollGeo,
            AdvancementTab activeTab, int mouseX, int mouseY, boolean darkStone) {
        if (this.visibleCategories.isEmpty()) {
            graphics.drawCenteredString(
                    font, Component.translatable("gui.legendarygui.advancements.no_matches"),
                    b.sidebarInnerX() + b.sidebarInnerW() / 2,
                    b.sidebarInnerY() + Math.max(8, b.sidebarInnerH() / 2 - 4),
                    0xFF8E846F);
            return null;
        }

        boolean searching = !AdvancementsLayout.normalizeQuery(sessionSearchText).isEmpty();
        int rowW = scrollGeo.maxScroll() > 0
                ? b.sidebarInnerW() - AdvancementsLayout.SCROLLBAR_WIDTH - 2
                : b.sidebarInnerW();
        boolean cursorInRows = b.containsSidebar(mouseX, mouseY)
                && mouseX >= b.sidebarInnerX() && mouseX < b.sidebarInnerX() + rowW
                && mouseY >= b.sidebarInnerY() && mouseY < b.sidebarInnerY() + b.sidebarInnerH();

        CategoryEntry hoveredEntry = null;
        graphics.enableScissor(
                b.sidebarInnerX(), b.sidebarInnerY(),
                b.sidebarInnerX() + rowW, b.sidebarInnerY() + b.sidebarInnerH());

        int startIdx = Math.max(0, sessionSidebarScrollPx / AdvancementsLayout.ROW_HEIGHT);
        int endIdx = Math.min(
                this.visibleCategories.size(),
                (sessionSidebarScrollPx + b.sidebarInnerH()) / AdvancementsLayout.ROW_HEIGHT + 1);

        for (int i = startIdx; i < endIdx; i++) {
            CategoryEntry entry = this.visibleCategories.get(i);
            int rowY = b.sidebarInnerY() + i * AdvancementsLayout.ROW_HEIGHT - sessionSidebarScrollPx;
            boolean isSelected = entry.tab() == activeTab;
            boolean isHovered = cursorInRows && mouseY >= rowY && mouseY < rowY + AdvancementsLayout.ROW_HEIGHT;
            if (isHovered) {
                hoveredEntry = entry;
            }
            AdvancementsChrome.drawSidebarRow(
                    graphics, font, b.sidebarInnerX(), rowY, rowW,
                    entry.icon(), entry.title(),
                    entry.completedCount(), entry.visibleCount(), entry.matchCount(), searching,
                    isSelected, isHovered, darkStone);
        }

        graphics.disableScissor();

        if (scrollGeo.maxScroll() > 0) {
            boolean hoverThumb = this.draggingScrollbar || (mouseX >= scrollGeo.trackX() - 1
                    && mouseX < scrollGeo.trackX() + scrollGeo.trackW() + 1
                    && mouseY >= scrollGeo.trackY()
                    && mouseY < scrollGeo.trackY() + scrollGeo.trackH());
            AdvancementsChrome.drawSidebarScrollbar(graphics, scrollGeo, sessionSidebarScrollPx, hoverThumb, darkStone);
        }

        return hoveredEntry;
    }

    private void renderEmptyCanvas(GuiGraphics graphics, Font font, Bounds b, boolean darkStone) {
        graphics.fill(b.canvasX(), b.canvasY(), b.canvasX() + b.canvasW(), b.canvasY() + b.canvasH(), 0xFF000000);
        int cx = b.canvasX() + b.canvasW() / 2;
        int cy = b.canvasY() + b.canvasH() / 2;
        graphics.drawCenteredString(font, Component.translatable("advancements.empty"), cx, cy - 6, 0xFFFFFFFF);
        graphics.drawCenteredString(
                font, Component.translatable("advancements.sad_label"),
                cx, b.canvasY() + b.canvasH() - 14, darkStone ? 0xFFA89F8D : 0xFFFFFFFF);
    }

    private AdvancementWidget renderTreeCanvas(
            GuiGraphics graphics, Font font, Bounds b,
            AdvancementTab activeTab, CategoryEntry activeEntry, TabCamera cam,
            int mouseX, int mouseY, boolean hoverZoomPill, boolean darkStone) {
        graphics.enableScissor(b.canvasX(), b.canvasY(), b.canvasX() + b.canvasW(), b.canvasY() + b.canvasH());
        graphics.pose().pushPose();
        graphics.pose().translate(b.canvasX() + (float) cam.panX, b.canvasY() + (float) cam.panY, 0.0F);
        graphics.pose().scale((float) cam.displayZoom, (float) cam.displayZoom, 1.0F);

        ResourceLocation bgTex = activeTab.getDisplay().getBackground();
        if (bgTex == null) {
            bgTex = FALLBACK_BACKGROUND;
        }
        drawTiledBackground(graphics, bgTex, b, cam);

        graphics.pose().popPose();

        graphics.fill(b.canvasX(), b.canvasY(), b.canvasX() + b.canvasW(), b.canvasY() + b.canvasH(),
                darkStone ? 0x480E0C0A : 0x30000000);

        graphics.pose().pushPose();
        graphics.pose().translate(b.canvasX() + (float) cam.panX, b.canvasY() + (float) cam.panY, 0.0F);
        graphics.pose().scale((float) cam.displayZoom, (float) cam.displayZoom, 1.0F);

        AdvancementWidget root = ((AdvancementTabAccessor) activeTab).legendarygui$root();
        if (root != null) {
            root.drawConnectivity(graphics, 0, 0, true);
            root.drawConnectivity(graphics, 0, 0, false);
            root.draw(graphics, 0, 0);
        }

        AdvancementWidget hoveredNode = hoverZoomPill ? null : hitTestNode(b, activeTab, cam, mouseX, mouseY);
        String normQuery = AdvancementsLayout.normalizeQuery(sessionSearchText);
        boolean catTitleMatches = !normQuery.isEmpty() && activeEntry != null && activeEntry.titleMatchesQuery();

        if (!normQuery.isEmpty() || sessionFilter != StatusFilter.ALL || hoveredNode != null) {
            graphics.flush();
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 220.0F);
            for (AdvancementWidget widget : ((AdvancementTabAccessor) activeTab).legendarygui$widgets().values()) {
                AdvancementWidgetAccessor acc = (AdvancementWidgetAccessor) widget;
                DisplayInfo display = acc.legendarygui$display();
                AdvancementProgress progress = acc.legendarygui$progress();
                if (!isNodeVisible(display, progress)) continue;

                boolean done = progress != null && progress.isDone();
                boolean statusMatch = sessionFilter.matches(done);
                boolean textMatch = normQuery.isEmpty() || matchesNodeText(normQuery, display);
                boolean shouldDim = !statusMatch || (!normQuery.isEmpty() && !textMatch && !catTitleMatches);
                boolean shouldHighlight = !normQuery.isEmpty() && textMatch && statusMatch;
                boolean isHovered = widget == hoveredNode;

                int nx = widget.getX() + AdvancementsLayout.NODE_FRAME_OFFSET_X;
                int ny = widget.getY();
                int ns = AdvancementsLayout.NODE_HIT_SIZE;

                if (shouldDim) {
                    graphics.fill(nx, ny, nx + ns, ny + ns, 0x990A0908);
                } else if (shouldHighlight) {
                    LegendaryGuiChrome.drawOutline(graphics, nx - 2, ny - 2, ns + 4, ns + 4, LegendaryGuiPalette.DARK_GOLD_HOVER);
                    LegendaryGuiChrome.drawOutline(graphics, nx - 1, ny - 1, ns + 2, ns + 2, LegendaryGuiPalette.DARK_GOLD_BRIGHT);
                }

                if (isHovered) {
                    LegendaryGuiChrome.drawOutline(graphics, nx - 1, ny - 1, ns + 2, ns + 2,
                            darkStone ? LegendaryGuiPalette.DARK_GOLD_HOVER : 0xFFFFFFFF);
                }
            }
            graphics.pose().popPose();
        }

        graphics.pose().popPose();

        if (Math.abs(cam.displayZoom - AdvancementsLayout.DEFAULT_ZOOM) > 0.01D) {
            AdvancementsChrome.drawZoomPill(graphics, font, b, cam.displayZoom, hoverZoomPill, darkStone);
        }

        graphics.disableScissor();
        return hoveredNode;
    }

    private void drawTiledBackground(GuiGraphics graphics, ResourceLocation texture, Bounds b, TabCamera cam) {
        graphics.flush();
        double treeLeft = -cam.panX / cam.displayZoom;
        double treeTop = -cam.panY / cam.displayZoom;
        double treeRight = (b.canvasW() - cam.panX) / cam.displayZoom;
        double treeBottom = (b.canvasH() - cam.panY) / cam.displayZoom;

        int firstTileX = Mth.floor(treeLeft / 16.0D) - 1;
        int lastTileX = Mth.ceil(treeRight / 16.0D) + 1;
        int firstTileY = Mth.floor(treeTop / 16.0D) - 1;
        int lastTileY = Mth.ceil(treeBottom / 16.0D) + 1;

        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        Matrix4f pose = graphics.pose().last().pose();
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        for (int ty = firstTileY; ty <= lastTileY; ty++) {
            float y0 = ty * 16.0F;
            float y1 = y0 + 16.0F;
            for (int tx = firstTileX; tx <= lastTileX; tx++) {
                float x0 = tx * 16.0F;
                float x1 = x0 + 16.0F;
                builder.vertex(pose, x0, y0, 0.0F).uv(0.0F, 0.0F).endVertex();
                builder.vertex(pose, x0, y1, 0.0F).uv(0.0F, 1.0F).endVertex();
                builder.vertex(pose, x1, y1, 0.0F).uv(1.0F, 1.0F).endVertex();
                builder.vertex(pose, x1, y0, 0.0F).uv(1.0F, 0.0F).endVertex();
            }
        }
        BufferUploader.drawWithShader(builder.end());
        RenderSystem.disableBlend();
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button, AdvancementTab selectedTab) {
        if (button != 0) return false;

        rebuildIfNeeded();
        Minecraft mc = Minecraft.getInstance();
        Bounds b = AdvancementsLayout.computeBounds(this.screen.width, this.screen.height, sessionSidebarCollapsed);

        if (b.containsToggleBtn(mouseX, mouseY)) {
            sessionSidebarCollapsed = !sessionSidebarCollapsed;
            if (sessionSidebarCollapsed) {
                this.searchFocused = false;
            }
            return true;
        }

        if (b.containsFilterBtn(mouseX, mouseY)) {
            sessionFilter = sessionFilter.next();
            sessionSidebarScrollPx = 0;
            this.filterDirty = true;
            return true;
        }

        if (b.containsCenterBtn(mouseX, mouseY)) {
            this.searchFocused = false;
            resetCamera(selectedTab, b);
            return true;
        }

        if (b.containsClearSearch(mouseX, mouseY) && !sessionSearchText.isEmpty()) {
            sessionSearchText = "";
            sessionSidebarScrollPx = 0;
            this.filterDirty = true;
            this.searchFocused = true;
            return true;
        }

        if (b.containsSearch(mouseX, mouseY)) {
            this.searchFocused = true;
            return true;
        }

        this.searchFocused = false;

        if (b.containsSidebar(mouseX, mouseY)) {
            ScrollbarGeometry geo = AdvancementsLayout.computeSidebarScrollbar(b, this.visibleCategories.size());
            if (geo.maxScroll() > 0 && mouseX >= geo.trackX() - 1) {
                int thumbY = AdvancementsLayout.computeThumbY(geo, sessionSidebarScrollPx);
                if (mouseY < thumbY || mouseY >= thumbY + geo.thumbH()) {
                    double fraction = (mouseY - geo.trackY() - geo.thumbH() * 0.5D)
                            / Math.max(1.0D, geo.trackH() - geo.thumbH());
                    sessionSidebarScrollPx = Mth.clamp(
                            (int) Math.round(fraction * geo.maxScroll()), 0, geo.maxScroll());
                    thumbY = AdvancementsLayout.computeThumbY(geo, sessionSidebarScrollPx);
                }
                this.draggingScrollbar = true;
                this.scrollbarDragStartY = mouseY;
                this.scrollbarDragStartThumbY = thumbY;
                return true;
            }

            int rowW = geo.maxScroll() > 0
                    ? b.sidebarInnerW() - AdvancementsLayout.SCROLLBAR_WIDTH - 2
                    : b.sidebarInnerW();
            if (mouseX >= b.sidebarInnerX() && mouseX < b.sidebarInnerX() + rowW
                    && mouseY >= b.sidebarInnerY() && mouseY < b.sidebarInnerY() + b.sidebarInnerH()) {
                int idx = (Mth.floor(mouseY - b.sidebarInnerY()) + sessionSidebarScrollPx)
                        / AdvancementsLayout.ROW_HEIGHT;
                if (idx >= 0 && idx < this.visibleCategories.size()) {
                    selectCategory(this.visibleCategories.get(idx), true);
                    return true;
                }
            }
            return true;
        }

        if (b.containsCanvas(mouseX, mouseY)) {
            if (selectedTab != null) {
                TabCamera cam = ensureCamera(selectedTab, b);
                if (AdvancementsChrome.containsZoomPill(b, mc.font, cam.displayZoom, mouseX, mouseY)) {
                    resetCamera(selectedTab, b);
                    return true;
                }
                this.draggingCanvas = true;
                this.dragDistance = 0.0D;
                this.pressedNode = hitTestNode(b, selectedTab, cam, mouseX, mouseY);
            }
            return true;
        }

        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY, AdvancementTab selectedTab) {
        if (button != 0) return false;
        Bounds b = AdvancementsLayout.computeBounds(this.screen.width, this.screen.height, sessionSidebarCollapsed);

        if (this.draggingScrollbar) {
            ScrollbarGeometry geo = AdvancementsLayout.computeSidebarScrollbar(b, this.visibleCategories.size());
            sessionSidebarScrollPx = AdvancementsLayout.scrollForThumbY(
                    geo, this.scrollbarDragStartThumbY, mouseY - this.scrollbarDragStartY);
            return true;
        }

        if (this.draggingCanvas && selectedTab != null) {
            this.dragDistance += Math.hypot(dragX, dragY);
            TabCamera cam = ensureCamera(selectedTab, b);
            NodeBounds nb = computeVisibleBounds(selectedTab);
            cam.panX = AdvancementsLayout.clampPan(
                    cam.panX + dragX, b.canvasW(), nb.minX(), nb.maxX(), cam.displayZoom);
            cam.panY = AdvancementsLayout.clampPan(
                    cam.panY + dragY, b.canvasH(), nb.minY(), nb.maxY(), cam.displayZoom);
            cam.hasCursorAnchor = false;
            return true;
        }

        return false;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button, AdvancementTab selectedTab) {
        if (button != 0) return false;
        boolean handled = this.draggingScrollbar || this.draggingCanvas;
        this.draggingScrollbar = false;

        if (this.draggingCanvas) {
            this.draggingCanvas = false;
            if (this.dragDistance < 4.0D && this.pressedNode != null && selectedTab != null) {
                Bounds b = AdvancementsLayout.computeBounds(
                        this.screen.width, this.screen.height, sessionSidebarCollapsed);
                if (b.containsCanvas(mouseX, mouseY)) {
                    centerOnWidget(selectedTab, this.pressedNode, b, false);
                }
            }
            this.pressedNode = null;
        }
        return handled;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollDelta, AdvancementTab selectedTab) {
        if (scrollDelta == 0.0D) return false;
        rebuildIfNeeded();
        Bounds b = AdvancementsLayout.computeBounds(this.screen.width, this.screen.height, sessionSidebarCollapsed);

        if (b.containsSidebar(mouseX, mouseY)) {
            ScrollbarGeometry geo = AdvancementsLayout.computeSidebarScrollbar(b, this.visibleCategories.size());
            if (geo.maxScroll() > 0) {
                int step = AdvancementsLayout.ROW_HEIGHT;
                int deltaPx = (int) Math.round(-scrollDelta * step);
                sessionSidebarScrollPx = Mth.clamp(sessionSidebarScrollPx + deltaPx, 0, geo.maxScroll());
            }
            return true;
        }

        if (b.containsCanvas(mouseX, mouseY) && selectedTab != null) {
            TabCamera cam = ensureCamera(selectedTab, b);
            cam.anchorLocalX = mouseX - b.canvasX();
            cam.anchorLocalY = mouseY - b.canvasY();
            cam.hasCursorAnchor = true;
            cam.targetZoom = AdvancementsLayout.stepTargetZoom(cam.targetZoom, scrollDelta);
            return true;
        }

        return false;
    }

    public boolean charTyped(char codePoint, int modifiers) {
        if (this.suppressNextChar != '\0') {
            char suppressed = this.suppressNextChar;
            this.suppressNextChar = '\0';
            if (codePoint == suppressed) {
                return true;
            }
        }
        if (isSearchFocused() && SharedConstants.isAllowedChatCharacter(codePoint)) {
            if (sessionSidebarCollapsed) {
                sessionSidebarCollapsed = false;
            }
            sessionSearchText += codePoint;
            sessionSidebarScrollPx = 0;
            this.filterDirty = true;
            this.searchCycleCursor = -1;
            return true;
        }
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers, AdvancementTab selectedTab) {
        Bounds b = AdvancementsLayout.computeBounds(this.screen.width, this.screen.height, sessionSidebarCollapsed);

        if (isSearchFocused()) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                this.searchFocused = false;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                jumpToNextSearchMatch(selectedTab, b);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                if (!sessionSearchText.isEmpty()) {
                    sessionSearchText = Screen.hasControlDown()
                            ? ""
                            : sessionSearchText.substring(0, sessionSearchText.length() - 1);
                    sessionSidebarScrollPx = 0;
                    this.filterDirty = true;
                    this.searchCycleCursor = -1;
                }
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_DELETE) {
                if (!sessionSearchText.isEmpty()) {
                    sessionSearchText = "";
                    sessionSidebarScrollPx = 0;
                    this.filterDirty = true;
                    this.searchCycleCursor = -1;
                }
                return true;
            }
            if (Screen.hasControlDown()) {
                Minecraft mc = Minecraft.getInstance();
                if (keyCode == GLFW.GLFW_KEY_V) {
                    String clip = SharedConstants.filterText(mc.keyboardHandler.getClipboard());
                    if (!clip.isEmpty()) {
                        sessionSearchText += clip;
                        sessionSidebarScrollPx = 0;
                        this.filterDirty = true;
                        this.searchCycleCursor = -1;
                    }
                    return true;
                }
                if (keyCode == GLFW.GLFW_KEY_C || keyCode == GLFW.GLFW_KEY_X) {
                    mc.keyboardHandler.setClipboard(sessionSearchText);
                    if (keyCode == GLFW.GLFW_KEY_X && !sessionSearchText.isEmpty()) {
                        sessionSearchText = "";
                        sessionSidebarScrollPx = 0;
                        this.filterDirty = true;
                        this.searchCycleCursor = -1;
                    }
                    return true;
                }
            }
            if (keyCode == GLFW.GLFW_KEY_TAB) {
                this.searchFocused = false;
                return true;
            }
            return true;
        }

        if ((Screen.hasControlDown() && keyCode == GLFW.GLFW_KEY_F) || keyCode == GLFW.GLFW_KEY_SLASH) {
            if (sessionSidebarCollapsed) {
                sessionSidebarCollapsed = false;
            }
            this.searchFocused = true;
            this.suppressNextChar = keyCode == GLFW.GLFW_KEY_SLASH ? '/' : '\0';
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_SPACE || keyCode == GLFW.GLFW_KEY_0 || keyCode == GLFW.GLFW_KEY_KP_0) {
            resetCamera(selectedTab, b);
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_EQUAL || keyCode == GLFW.GLFW_KEY_KP_ADD) {
            if (selectedTab != null) {
                TabCamera cam = ensureCamera(selectedTab, b);
                cam.anchorLocalX = b.canvasW() * 0.5D;
                cam.anchorLocalY = b.canvasH() * 0.5D;
                cam.hasCursorAnchor = true;
                cam.targetZoom = AdvancementsLayout.stepTargetZoom(cam.targetZoom, 1.0D);
                return true;
            }
        }

        if (keyCode == GLFW.GLFW_KEY_MINUS || keyCode == GLFW.GLFW_KEY_KP_SUBTRACT) {
            if (selectedTab != null) {
                TabCamera cam = ensureCamera(selectedTab, b);
                cam.anchorLocalX = b.canvasW() * 0.5D;
                cam.anchorLocalY = b.canvasH() * 0.5D;
                cam.hasCursorAnchor = true;
                cam.targetZoom = AdvancementsLayout.stepTargetZoom(cam.targetZoom, -1.0D);
                return true;
            }
        }

        if (selectedTab != null) {
            double panStep = 28.0D;
            double dx = keyCode == GLFW.GLFW_KEY_LEFT ? panStep : (keyCode == GLFW.GLFW_KEY_RIGHT ? -panStep : 0.0D);
            double dy = keyCode == GLFW.GLFW_KEY_UP ? panStep : (keyCode == GLFW.GLFW_KEY_DOWN ? -panStep : 0.0D);
            if (dx != 0.0D || dy != 0.0D) {
                TabCamera cam = ensureCamera(selectedTab, b);
                NodeBounds nb = computeVisibleBounds(selectedTab);
                cam.panX = AdvancementsLayout.clampPan(
                        cam.panX + dx, b.canvasW(), nb.minX(), nb.maxX(), cam.displayZoom);
                cam.panY = AdvancementsLayout.clampPan(
                        cam.panY + dy, b.canvasH(), nb.minY(), nb.maxY(), cam.displayZoom);
                cam.hasCursorAnchor = false;
                return true;
            }
        }

        return false;
    }

    private void rebuildIfNeeded() {
        if (!this.categoriesDirty && !this.filterDirty) return;

        String normQuery = AdvancementsLayout.normalizeQuery(sessionSearchText);

        if (this.categoriesDirty) {
            this.allCategories.clear();
            for (AdvancementTab tab : this.tabs.values()) {
                Advancement root = tab.getAdvancement();
                ResourceLocation id = root.getId();
                String idStr = id.toString();
                String modName = ModList.get().getModContainerById(id.getNamespace())
                        .map(ModContainer::getModInfo)
                        .map(info -> info.getDisplayName())
                        .orElse(id.getNamespace());
                Component title = tab.getTitle();
                String titleStr = title.getString();
                ItemStack icon = tab.getDisplay() != null ? tab.getDisplay().getIcon() : ItemStack.EMPTY;

                List<AdvancementWidget> widgets = new ArrayList<>(
                        ((AdvancementTabAccessor) tab).legendarygui$widgets().values());
                int doneCount = 0;
                int visCount = 0;
                for (AdvancementWidget w : widgets) {
                    AdvancementWidgetAccessor wAcc = (AdvancementWidgetAccessor) w;
                    AdvancementProgress prog = wAcc.legendarygui$progress();
                    if (isNodeVisible(wAcc.legendarygui$display(), prog)) {
                        visCount++;
                        if (prog != null && prog.isDone()) {
                            doneCount++;
                        }
                    }
                }
                this.allCategories.add(new CategoryEntry(
                        tab, root, id, idStr, modName, title, titleStr, icon,
                        widgets, doneCount, visCount, 0, false, false));
            }
            this.allCategories.sort((a, b) -> AdvancementsLayout.compareCategories(
                    a.idString(), a.titleString(), b.idString(), b.titleString()));
            this.categoriesDirty = false;
            this.filterDirty = true;
        }

        if (this.filterDirty) {
            this.visibleCategories.clear();
            for (CategoryEntry base : this.allCategories) {
                boolean titleMatch = !normQuery.isEmpty()
                        && (AdvancementsLayout.matchesQuery(normQuery, base.titleString())
                        || AdvancementsLayout.matchesQuery(normQuery, base.modDisplayName()));

                int matches = 0;
                boolean nodeTextMatches = false;
                for (AdvancementWidget w : base.allWidgets()) {
                    AdvancementWidgetAccessor wAcc = (AdvancementWidgetAccessor) w;
                    DisplayInfo display = wAcc.legendarygui$display();
                    AdvancementProgress prog = wAcc.legendarygui$progress();
                    if (!isNodeVisible(display, prog)) continue;

                    boolean done = prog != null && prog.isDone();
                    if (!sessionFilter.matches(done)) continue;

                    if (normQuery.isEmpty()) {
                        matches++;
                    } else if (matchesNodeText(normQuery, display)) {
                        matches++;
                        nodeTextMatches = true;
                    } else if (titleMatch) {
                        matches++;
                    }
                }

                boolean include = normQuery.isEmpty()
                        ? (sessionFilter == StatusFilter.ALL || matches > 0)
                        : (matches > 0 || (sessionFilter == StatusFilter.ALL && titleMatch));
                if (include) {
                    this.visibleCategories.add(new CategoryEntry(
                            base.tab(), base.root(), base.id(), base.idString(), base.modDisplayName(),
                            base.title(), base.titleString(), base.icon(), base.allWidgets(),
                            base.completedCount(), base.visibleCount(), matches,
                            titleMatch, nodeTextMatches));
                }
            }
            this.filterDirty = false;
        }
    }

    private AdvancementTab ensureInitialSelection(AdvancementTab selectedTab) {
        if (!this.initializedSelection) {
            this.initializedSelection = true;
            if (!sessionHasOpenedBefore
                    && !this.allCategories.isEmpty()
                    && !"vazkii.patchouli.client.gui.GuiAdvancementsExt".equals(this.screen.getClass().getName())) {
                CategoryEntry first = this.allCategories.get(0);
                if (selectedTab != first.tab()) {
                    selectCategory(first, false);
                    sessionHasOpenedBefore = true;
                    return first.tab();
                }
            }
            sessionHasOpenedBefore = true;
        }
        return selectedTab;
    }

    private void selectCategory(CategoryEntry entry, boolean scrollIntoView) {
        if (entry == null) return;
        sessionHasOpenedBefore = true;
        this.advancements.setSelectedTab(entry.root(), true);
        if (scrollIntoView && !sessionSidebarCollapsed) {
            Bounds b = AdvancementsLayout.computeBounds(this.screen.width, this.screen.height, sessionSidebarCollapsed);
            int idx = this.visibleCategories.indexOf(entry);
            if (idx >= 0) {
                int rowTop = idx * AdvancementsLayout.ROW_HEIGHT;
                int rowBot = rowTop + AdvancementsLayout.ROW_HEIGHT;
                if (rowTop < sessionSidebarScrollPx) {
                    sessionSidebarScrollPx = rowTop;
                } else if (rowBot > sessionSidebarScrollPx + b.sidebarInnerH()) {
                    sessionSidebarScrollPx = Math.max(0, rowBot - b.sidebarInnerH());
                }
            }
        }
    }

    private void jumpToNextSearchMatch(AdvancementTab currentTab, Bounds b) {
        rebuildIfNeeded();
        String normQuery = AdvancementsLayout.normalizeQuery(sessionSearchText);
        if (normQuery.isEmpty() && sessionFilter == StatusFilter.ALL) return;

        List<MatchTarget> targets = new ArrayList<>();
        CategoryEntry currentEntry = findVisibleEntry(currentTab);
        if (currentEntry != null) {
            collectMatches(currentEntry, normQuery, targets);
        }
        for (CategoryEntry cat : this.visibleCategories) {
            if (cat != currentEntry) {
                collectMatches(cat, normQuery, targets);
            }
        }
        if (targets.isEmpty() && !this.visibleCategories.isEmpty()) {
            selectCategory(this.visibleCategories.get(0), true);
            return;
        }
        if (targets.isEmpty()) return;

        this.searchCycleCursor = (this.searchCycleCursor + 1) % targets.size();
        MatchTarget target = targets.get(this.searchCycleCursor);
        if (target.cat().tab() != currentTab) {
            selectCategory(target.cat(), true);
        }
        centerOnWidget(target.cat().tab(), target.widget(), b, true);
    }

    private void collectMatches(CategoryEntry cat, String normQuery, List<MatchTarget> out) {
        for (AdvancementWidget w : cat.allWidgets()) {
            AdvancementWidgetAccessor wAcc = (AdvancementWidgetAccessor) w;
            DisplayInfo display = wAcc.legendarygui$display();
            AdvancementProgress prog = wAcc.legendarygui$progress();
            if (!isNodeVisible(display, prog)) continue;
            boolean done = prog != null && prog.isDone();
            if (!sessionFilter.matches(done)) continue;
            if (normQuery.isEmpty() || matchesNodeText(normQuery, display)) {
                out.add(new MatchTarget(cat, w));
            }
        }
    }

    private TabCamera ensureCamera(AdvancementTab tab, Bounds b) {
        ResourceLocation id = tab.getAdvancement().getId();
        TabCamera cam = CAMERA_CACHE.computeIfAbsent(id, unused -> new TabCamera());
        NodeBounds nb = computeVisibleBounds(tab);
        if (!cam.initialized) {
            cam.displayZoom = AdvancementsLayout.DEFAULT_ZOOM;
            cam.targetZoom = AdvancementsLayout.DEFAULT_ZOOM;
            cam.panX = AdvancementsLayout.centerPan(b.canvasW(), nb.minX(), nb.maxX(), cam.displayZoom);
            cam.panY = AdvancementsLayout.centerPan(b.canvasH(), nb.minY(), nb.maxY(), cam.displayZoom);
            cam.panX = AdvancementsLayout.clampPan(cam.panX, b.canvasW(), nb.minX(), nb.maxX(), cam.displayZoom);
            cam.panY = AdvancementsLayout.clampPan(cam.panY, b.canvasH(), nb.minY(), nb.maxY(), cam.displayZoom);
            cam.lastCanvasW = b.canvasW();
            cam.lastCanvasH = b.canvasH();
            cam.initialized = true;
            cam.lastFrameNanos = System.nanoTime();
        } else if (cam.lastCanvasW != b.canvasW() || cam.lastCanvasH != b.canvasH()) {
            cam.panX += (b.canvasW() - cam.lastCanvasW) * 0.5D;
            cam.panY += (b.canvasH() - cam.lastCanvasH) * 0.5D;
            cam.panX = AdvancementsLayout.clampPan(cam.panX, b.canvasW(), nb.minX(), nb.maxX(), cam.displayZoom);
            cam.panY = AdvancementsLayout.clampPan(cam.panY, b.canvasH(), nb.minY(), nb.maxY(), cam.displayZoom);
            cam.lastCanvasW = b.canvasW();
            cam.lastCanvasH = b.canvasH();
        }
        return cam;
    }

    private void stepCameraZoom(TabCamera cam, Bounds b, NodeBounds nb) {
        long nowNanos = System.nanoTime();
        double dtSeconds = cam.lastFrameNanos == 0L ? 0.016D : (nowNanos - cam.lastFrameNanos) / 1_000_000_000.0D;
        cam.lastFrameNanos = nowNanos;

        if (Math.abs(cam.displayZoom - cam.targetZoom) > 1.0E-5D) {
            double anchorX = cam.hasCursorAnchor ? cam.anchorLocalX : (b.canvasW() * 0.5D);
            double anchorY = cam.hasCursorAnchor ? cam.anchorLocalY : (b.canvasH() * 0.5D);
            double treeX = AdvancementsLayout.localToTree(anchorX, cam.panX, cam.displayZoom);
            double treeY = AdvancementsLayout.localToTree(anchorY, cam.panY, cam.displayZoom);
            double nextZoom = AdvancementsLayout.smoothZoom(cam.displayZoom, cam.targetZoom, dtSeconds);
            cam.displayZoom = nextZoom;
            cam.panX = AdvancementsLayout.panForAnchoredTree(
                    treeX, anchorX, nextZoom, b.canvasW(), nb.minX(), nb.maxX());
            cam.panY = AdvancementsLayout.panForAnchoredTree(
                    treeY, anchorY, nextZoom, b.canvasH(), nb.minY(), nb.maxY());
        }
    }

    private void resetCamera(AdvancementTab tab, Bounds b) {
        if (tab == null) return;
        TabCamera cam = CAMERA_CACHE.computeIfAbsent(tab.getAdvancement().getId(), unused -> new TabCamera());
        NodeBounds nb = computeVisibleBounds(tab);
        cam.displayZoom = AdvancementsLayout.DEFAULT_ZOOM;
        cam.targetZoom = AdvancementsLayout.DEFAULT_ZOOM;
        cam.hasCursorAnchor = false;
        cam.panX = AdvancementsLayout.centerPan(b.canvasW(), nb.minX(), nb.maxX(), cam.displayZoom);
        cam.panY = AdvancementsLayout.centerPan(b.canvasH(), nb.minY(), nb.maxY(), cam.displayZoom);
        cam.panX = AdvancementsLayout.clampPan(cam.panX, b.canvasW(), nb.minX(), nb.maxX(), cam.displayZoom);
        cam.panY = AdvancementsLayout.clampPan(cam.panY, b.canvasH(), nb.minY(), nb.maxY(), cam.displayZoom);
        cam.lastCanvasW = b.canvasW();
        cam.lastCanvasH = b.canvasH();
        cam.initialized = true;
    }

    private void centerOnWidget(AdvancementTab tab, AdvancementWidget widget, Bounds b, boolean resetZoom) {
        if (tab == null || widget == null) return;
        TabCamera cam = ensureCamera(tab, b);
        NodeBounds nb = computeVisibleBounds(tab);
        if (resetZoom) {
            cam.displayZoom = AdvancementsLayout.DEFAULT_ZOOM;
            cam.targetZoom = AdvancementsLayout.DEFAULT_ZOOM;
            cam.hasCursorAnchor = false;
        }
        double nodeCenterX = widget.getX() + AdvancementsLayout.NODE_WIDTH * 0.5D;
        double nodeCenterY = widget.getY() + AdvancementsLayout.NODE_HEIGHT * 0.5D;
        cam.panX = AdvancementsLayout.clampPan(
                b.canvasW() * 0.5D - nodeCenterX * cam.displayZoom,
                b.canvasW(), nb.minX(), nb.maxX(), cam.displayZoom);
        cam.panY = AdvancementsLayout.clampPan(
                b.canvasH() * 0.5D - nodeCenterY * cam.displayZoom,
                b.canvasH(), nb.minY(), nb.maxY(), cam.displayZoom);
    }

    private AdvancementWidget hitTestNode(Bounds b, AdvancementTab tab, TabCamera cam, double mouseX, double mouseY) {
        if (!b.containsCanvas(mouseX, mouseY)) return null;
        double treeX = AdvancementsLayout.localToTree(mouseX - b.canvasX(), cam.panX, cam.displayZoom);
        double treeY = AdvancementsLayout.localToTree(mouseY - b.canvasY(), cam.panY, cam.displayZoom);

        for (AdvancementWidget widget : ((AdvancementTabAccessor) tab).legendarygui$widgets().values()) {
            AdvancementWidgetAccessor acc = (AdvancementWidgetAccessor) widget;
            if (!isNodeVisible(acc.legendarygui$display(), acc.legendarygui$progress())) continue;
            int wx = widget.getX() + AdvancementsLayout.NODE_FRAME_OFFSET_X;
            int wy = widget.getY();
            if (treeX >= wx && treeX <= wx + AdvancementsLayout.NODE_HIT_SIZE
                    && treeY >= wy && treeY <= wy + AdvancementsLayout.NODE_HIT_SIZE) {
                return widget;
            }
        }
        return null;
    }

    private NodeBounds computeVisibleBounds(AdvancementTab tab) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int fbMinX = Integer.MAX_VALUE;
        int fbMinY = Integer.MAX_VALUE;
        int fbMaxX = Integer.MIN_VALUE;
        int fbMaxY = Integer.MIN_VALUE;

        for (AdvancementWidget widget : ((AdvancementTabAccessor) tab).legendarygui$widgets().values()) {
            AdvancementWidgetAccessor acc = (AdvancementWidgetAccessor) widget;
            int x0 = widget.getX();
            int y0 = widget.getY();
            int x1 = x0 + AdvancementsLayout.NODE_WIDTH;
            int y1 = y0 + AdvancementsLayout.NODE_HEIGHT;
            fbMinX = Math.min(fbMinX, x0);
            fbMinY = Math.min(fbMinY, y0);
            fbMaxX = Math.max(fbMaxX, x1);
            fbMaxY = Math.max(fbMaxY, y1);
            if (isNodeVisible(acc.legendarygui$display(), acc.legendarygui$progress())) {
                minX = Math.min(minX, x0);
                minY = Math.min(minY, y0);
                maxX = Math.max(maxX, x1);
                maxY = Math.max(maxY, y1);
            }
        }
        if (minX != Integer.MAX_VALUE) {
            return new NodeBounds(minX, minY, maxX, maxY);
        }
        if (fbMinX != Integer.MAX_VALUE) {
            return new NodeBounds(fbMinX, fbMinY, fbMaxX, fbMaxY);
        }
        return new NodeBounds(0, 0, AdvancementsLayout.NODE_WIDTH, AdvancementsLayout.NODE_HEIGHT);
    }

    private CategoryEntry findEntry(AdvancementTab tab) {
        if (tab == null) return null;
        for (CategoryEntry entry : this.allCategories) {
            if (entry.tab() == tab) return entry;
        }
        return null;
    }

    private CategoryEntry findVisibleEntry(AdvancementTab tab) {
        if (tab == null) return null;
        for (CategoryEntry entry : this.visibleCategories) {
            if (entry.tab() == tab) return entry;
        }
        return null;
    }

    private static boolean isNodeVisible(DisplayInfo display, AdvancementProgress progress) {
        if (display == null) return false;
        return !display.isHidden() || (progress != null && progress.isDone());
    }

    private static boolean matchesNodeText(String normQuery, DisplayInfo display) {
        if (display == null) return false;
        return AdvancementsLayout.matchesQuery(normQuery, display.getTitle().getString())
                || AdvancementsLayout.matchesQuery(normQuery, display.getDescription().getString());
    }

    private static Component filterLabel(StatusFilter filter) {
        return switch (filter) {
            case ALL -> Component.translatable("gui.legendarygui.advancements.filter.all");
            case INCOMPLETE -> Component.translatable("gui.legendarygui.advancements.filter.incomplete");
            case COMPLETED -> Component.translatable("gui.legendarygui.advancements.filter.completed");
        };
    }
}

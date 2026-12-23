package dev.otectus.legendarygui.mixin.client.compat.puffish_skills;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiPalette;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.puffish.skillsmod.SkillsMod;
import net.puffish.skillsmod.client.SkillsClientMod;
import net.puffish.skillsmod.client.config.ClientCategoryConfig;
import net.puffish.skillsmod.client.config.ClientIconConfig;
import net.puffish.skillsmod.client.config.colors.ClientExchangeColorsConfig;
import net.puffish.skillsmod.client.config.colors.ClientFillStrokeColorsConfig;
import net.puffish.skillsmod.client.data.ClientCategoryData;
import net.puffish.skillsmod.client.data.ClientSkillScreenData;
import net.puffish.skillsmod.client.gui.SkillsScreen;
import net.puffish.skillsmod.client.network.packets.out.BuyPointOutPacket;
import net.puffish.skillsmod.client.rendering.ItemBatchedRenderer;
import net.puffish.skillsmod.client.rendering.TextureBatchedRenderer;
import net.puffish.skillsmod.util.Bounds2i;
import org.joml.Vector2i;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Unifies Pufferfish's Skills ({@link SkillsScreen}) inside a responsive {@link LegendaryGuiLayout#wideWindow}
 * container with compact category buttons, info/XP/exchange bar, recessed skill-tree viewport, and
 * persistent top Legendary Tabs while preserving 100% of Pufferfish's tree, packet, and tooltip logic.
 */
@Mixin(SkillsScreen.class)
public abstract class SkillsScreenMixin extends Screen {
    @Unique private static final ResourceLocation LS$ENCHANTING_TEX = new ResourceLocation("textures/gui/container/enchanting_table.png");
    @Unique private static final ResourceLocation LS$ICONS_TEX = new ResourceLocation("textures/gui/icons.png");
    @Unique private static final ResourceLocation LS$TRIAL_ICON_TEX = new ResourceLocation("realms", "textures/gui/realms/trial_icon.png");

    @Unique private static final int LS$CAT_BTN_SIZE = 20;
    @Unique private static final int LS$CAT_BTN_STEP = 23;
    @Unique private static final int LS$NAV_BTN_W = 12;

    @Shadow(remap = false) @Final private ClientSkillScreenData data;
    @Shadow(remap = false) private Optional<ClientCategoryData> optActiveCategoryData;
    @Shadow(remap = false) private Optional<ResourceLocation> optActiveCategoryId;
    @Shadow(remap = false) private float minScale;
    @Shadow(remap = false) private float maxScale;
    @Shadow(remap = false) private Bounds2i bounds;
    @Shadow(remap = false) private int contentPaddingTop;
    @Shadow(remap = false) private int contentPaddingLeft;
    @Shadow(remap = false) private int contentPaddingRight;
    @Shadow(remap = false) private int contentPaddingBottom;

    @Shadow(remap = false) private void syncCategory() {}
    @Shadow(remap = false) private void applyChangesWithLimits(int x, int y, float scale, ClientCategoryData activeCategoryData) {}
    @Shadow(remap = false) private void drawContentWithCategory(GuiGraphics context, double mouseX, double mouseY, ClientCategoryData activeCategoryData) {}
    @Shadow(remap = false) private void drawContentWithoutCategory(GuiGraphics context) {}
    @Shadow(remap = false) private void drawIcon(GuiGraphics context, TextureBatchedRenderer textureRenderer, ItemBatchedRenderer itemRenderer, ClientIconConfig icon, float sizeScale, int x, int y) {}
    @Shadow(remap = false) private boolean isInsideContent(Vector2i mouse) { return false; }

    protected SkillsScreenMixin(Component title) {
        super(title);
    }

    @Unique
    private LegendaryGuiLayout.WindowRect ls$window() {
        return LegendaryGuiLayout.wideWindow(this.width, this.height);
    }

    @Unique
    private int ls$headerHeight() {
        boolean hasCategories = this.data.getCategoriesCount() > 0;
        return hasCategories ? 39 : 18;
    }

    @Unique
    private int ls$wellY(LegendaryGuiLayout.WindowRect rect) {
        return rect.innerY() + ls$headerHeight();
    }

    @Unique
    private int ls$catStripStartX(LegendaryGuiLayout.WindowRect rect) {
        return rect.innerX() + (this.data.getOffset() > 0 ? LS$NAV_BTN_W + 3 : 0);
    }

    @Unique
    private int ls$catStripMaxRight(LegendaryGuiLayout.WindowRect rect) {
        return rect.innerRight() - LS$NAV_BTN_W - 3;
    }

    @Unique
    private int ls$catButtonX(LegendaryGuiLayout.WindowRect rect, int index) {
        return ls$catStripStartX(rect) + (index - this.data.getOffset()) * LS$CAT_BTN_STEP;
    }

    @Unique
    private boolean ls$hasNextCategory(LegendaryGuiLayout.WindowRect rect) {
        int count = this.data.getCategoriesCount();
        if (count <= 0) return false;
        return ls$catButtonX(rect, count - 1) + LS$CAT_BTN_SIZE > ls$catStripMaxRight(rect);
    }

    @Unique
    private boolean ls$hasPrevCategory() {
        return this.data.getOffset() > 0;
    }

    @Unique
    private int ls$infoBarY(LegendaryGuiLayout.WindowRect rect) {
        return this.data.getCategoriesCount() > 0 ? rect.innerY() + 23 : rect.innerY() + 2;
    }

    @Unique
    private int ls$buyBtnX(LegendaryGuiLayout.WindowRect rect) {
        return rect.innerX() + (rect.innerW() - 108) / 2;
    }

    @Unique
    private int ls$buyBtnY(LegendaryGuiLayout.WindowRect rect) {
        return ls$infoBarY(rect);
    }

    @Inject(method = "resize()V", at = @At("RETURN"), remap = false)
    private void legendarygui$fitContentPadding(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enablePuffishSkills()) return;
        LegendaryGuiLayout.WindowRect rect = ls$window();
        int wellX = rect.innerX();
        int wellY = ls$wellY(rect);
        int wellW = rect.innerW();
        int wellH = Math.max(48, rect.innerBottom() - wellY);

        this.contentPaddingLeft = wellX + 1;
        this.contentPaddingRight = this.width - (wellX + wellW - 1);
        this.contentPaddingTop = wellY + 1;
        this.contentPaddingBottom = this.height - (wellY + wellH - 1);

        int halfWidth = this.width / 2;
        int halfHeight = this.height / 2;
        this.bounds = this.optActiveCategoryData
                .map(activeCategoryData -> activeCategoryData.getConfig().getBounds())
                .orElseGet(Bounds2i::zero);
        this.bounds.grow(32);
        this.bounds.extend(new Vector2i(this.contentPaddingLeft - halfWidth, this.contentPaddingTop - halfHeight));
        this.bounds.extend(new Vector2i(this.width - halfWidth - this.contentPaddingRight, this.height - halfHeight - this.contentPaddingBottom));

        int contentWidth = Math.max(32, this.width - this.contentPaddingLeft - this.contentPaddingRight);
        int contentHeight = Math.max(32, this.height - this.contentPaddingTop - this.contentPaddingBottom);
        if (this.bounds.width() * contentHeight > contentWidth * this.bounds.height()) {
            int halfSize = Mth.positiveCeilDiv(this.bounds.width() * contentHeight, contentWidth * 2);
            this.bounds.extendY(-halfSize);
            this.bounds.extendY(halfSize);
        } else {
            int halfSize = Mth.positiveCeilDiv(this.bounds.height() * contentWidth, contentHeight * 2);
            this.bounds.extendX(-halfSize);
            this.bounds.extendX(halfSize);
        }

        this.minScale = Math.max((float) contentWidth / Math.max(1, this.bounds.width()),
                (float) contentHeight / Math.max(1, this.bounds.height()));
        this.maxScale = 1.0F;
        this.optActiveCategoryData.ifPresent(activeCategoryData -> this.applyChangesWithLimits(
                activeCategoryData.getX(), activeCategoryData.getY(), activeCategoryData.getScale(), activeCategoryData));
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"), cancellable = true)
    private void legendarygui$renderUnified(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enablePuffishSkills()) return;
        ci.cancel();

        this.syncCategory();
        this.renderBackground(context);

        boolean dark = LegendaryGuiTheme.isDarkStone();
        LegendaryGuiLayout.WindowRect rect = ls$window();
        int wellX = rect.innerX();
        int wellY = ls$wellY(rect);
        int wellW = rect.innerW();
        int wellH = Math.max(48, rect.innerBottom() - wellY);

        LegendaryGuiChrome.drawOuterSlab(context, rect.x(), rect.y(), rect.w(), rect.h());
        LegendaryGuiChrome.drawWell(context, wellX, wellY, wellW, wellH, dark);

        // Render Pufferfish's skill tree natively inside our recessed well scissor
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.colorMask(true, true, true, true);
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
        context.enableScissor(wellX + 1, wellY + 1, wellX + wellW - 1, wellY + wellH - 1);
        context.fill(wellX + 1, wellY + 1, wellX + wellW - 1, wellY + wellH - 1, 0xFF0E0D0C);
        this.optActiveCategoryData.ifPresentOrElse(
                active -> this.drawContentWithCategory(context, mouseX, mouseY, active),
                () -> this.drawContentWithoutCategory(context));
        context.disableScissor();
        RenderSystem.disableDepthTest();

        LegendaryGuiChrome.drawWellBorder(context, wellX, wellY, wellW, wellH, dark);

        // Draw unified category tabs & info bar inside the slab header
        ls$drawCategoryStrip(context, rect, mouseX, mouseY, dark);
        ls$drawInfoHeader(context, rect, mouseX, mouseY, dark);

        RenderSystem.disableDepthTest();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Unique
    private void ls$drawCategoryStrip(GuiGraphics context, LegendaryGuiLayout.WindowRect rect, int mouseX, int mouseY, boolean dark) {
        if (this.data.getCategoriesCount() <= 0 || this.minecraft == null) return;
        int catY = rect.innerY();

        if (ls$hasPrevCategory()) {
            int px = rect.innerX();
            boolean hover = mouseX >= px && mouseX < px + LS$NAV_BTN_W && mouseY >= catY && mouseY < catY + LS$CAT_BTN_SIZE;
            LegendaryGuiChrome.drawButtonPlate(context, px, catY + 2, LS$NAV_BTN_W, 16, false, hover);
            context.drawCenteredString(this.font, "<", px + LS$NAV_BTN_W / 2, catY + 6,
                    hover ? (dark ? LegendaryGuiPalette.DARK_GOLD_HOVER : 0xFFFFFFA0) : 0xFFEAE2D0);
        }

        if (ls$hasNextCategory(rect)) {
            int nx = rect.innerRight() - LS$NAV_BTN_W;
            boolean hover = mouseX >= nx && mouseX < nx + LS$NAV_BTN_W && mouseY >= catY && mouseY < catY + LS$CAT_BTN_SIZE;
            LegendaryGuiChrome.drawButtonPlate(context, nx, catY + 2, LS$NAV_BTN_W, 16, false, hover);
            context.drawCenteredString(this.font, ">", nx + LS$NAV_BTN_W / 2, catY + 6,
                    hover ? (dark ? LegendaryGuiPalette.DARK_GOLD_HOVER : 0xFFFFFFA0) : 0xFFEAE2D0);
        }

        TextureBatchedRenderer textureRenderer = new TextureBatchedRenderer();
        ItemBatchedRenderer itemBatch = new ItemBatchedRenderer();
        int idx = 0;
        int maxRight = ls$catStripMaxRight(rect);
        int minLeft = ls$catStripStartX(rect);

        for (ClientCategoryData category : (Iterable<ClientCategoryData>) this.data.streamCategories()::iterator) {
            int x = ls$catButtonX(rect, idx++);
            if (x < minLeft || x + LS$CAT_BTN_SIZE > maxRight) continue;
            boolean active = this.optActiveCategoryData.orElse(null) == category;
            boolean hovered = mouseX >= x && mouseX < x + LS$CAT_BTN_SIZE && mouseY >= catY && mouseY < catY + LS$CAT_BTN_SIZE;

            LegendaryGuiChrome.drawIconButton(context, x, catY, LS$CAT_BTN_SIZE, hovered, active, dark);
            this.drawIcon(context, textureRenderer, itemBatch, category.getConfig().icon(), 0.85F, x + LS$CAT_BTN_SIZE / 2, catY + LS$CAT_BTN_SIZE / 2);

            if (hovered) {
                ClientCategoryConfig cfg = category.getConfig();
                ArrayList<FormattedCharSequence> lines = new ArrayList<>();
                lines.add(cfg.title().getVisualOrderText());
                lines.addAll(Tooltip.splitTooltip(this.minecraft,
                        ComponentUtils.mergeStyles(cfg.description().copy(), Style.EMPTY.withColor(ChatFormatting.GRAY))));
                if (Screen.hasShiftDown()) {
                    lines.addAll(Tooltip.splitTooltip(this.minecraft,
                            ComponentUtils.mergeStyles(cfg.extraDescription().copy(), Style.EMPTY.withColor(ChatFormatting.GRAY))));
                }
                if (this.minecraft.options.advancedItemTooltips) {
                    lines.add(Component.literal(cfg.id().toString()).withStyle(ChatFormatting.DARK_GRAY).getVisualOrderText());
                }
                this.setTooltipForNextRenderPass(lines);
            }
        }
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        textureRenderer.draw();
        itemBatch.draw();

        idx = 0;
        for (ClientCategoryData category : (Iterable<ClientCategoryData>) this.data.streamCategories()::iterator) {
            int x = ls$catButtonX(rect, idx++);
            if (x < minLeft || x + LS$CAT_BTN_SIZE > maxRight) continue;
            if (category.hasUnseenPoints()) {
                context.blit(LS$TRIAL_ICON_TEX, x + LS$CAT_BTN_SIZE - 6, catY - 2,
                        0.0F, (float) (Util.getMillis() / 800L & 1L) * 8.0F, 8, 8, 8, 16);
            }
        }
    }

    @Unique
    private void ls$drawInfoHeader(GuiGraphics context, LegendaryGuiLayout.WindowRect rect, int mouseX, int mouseY, boolean dark) {
        if (this.minecraft == null || this.minecraft.player == null) return;
        int infoY = ls$infoBarY(rect);
        int labelColor = dark ? (0xFF000000 | LegendaryGuiPalette.TEXT_TITLE_RGB) : LegendaryGuiPalette.VANILLA_TEXT_TITLE;

        Component titleText = this.optActiveCategoryData
                .map(cat -> cat.getConfig().title())
                .orElseGet(() -> SkillsMod.createTranslatable("text", "skills"));
        context.drawString(this.font, titleText, rect.innerX() + 2, infoY + 2, labelColor, dark);

        if (this.optActiveCategoryData.isEmpty()) return;
        ClientCategoryData activeCategoryData = this.optActiveCategoryData.get();
        ClientCategoryConfig activeCategory = activeCategoryData.getConfig();

        // Points left on right edge
        MutableComponent pointsNum = Component.literal(
                activeCategoryData.getPointsLeft()
                        + (activeCategory.spentPointsLimit() == Integer.MAX_VALUE ? "" : "/" + activeCategoryData.getSpentPointsLeft()));
        int pointsNumW = this.font.width(pointsNum);
        int pointsX = rect.innerRight() - 2 - pointsNumW;
        ClientFillStrokeColorsConfig pointsColor = activeCategory.colors().points();
        int stroke = pointsColor.stroke().argb();
        int fill = pointsColor.fill().argb();
        context.drawString(this.font, pointsNum, pointsX - 1, infoY + 2, stroke, false);
        context.drawString(this.font, pointsNum, pointsX, infoY + 1, stroke, false);
        context.drawString(this.font, pointsNum, pointsX + 1, infoY + 2, stroke, false);
        context.drawString(this.font, pointsNum, pointsX, infoY + 3, stroke, false);
        context.drawString(this.font, pointsNum, pointsX, infoY + 2, fill, false);

        MutableComponent pointsLabel = SkillsMod.createTranslatable("text", "points_left");
        int labelX = pointsX - 2 - this.font.width(pointsLabel);
        context.drawString(this.font, pointsLabel, labelX, infoY + 2, labelColor, dark);

        if (mouseX >= labelX && mouseX < rect.innerRight() && mouseY >= infoY && mouseY < infoY + 12) {
            ArrayList<FormattedCharSequence> lines = new ArrayList<>();
            lines.add(SkillsMod.createTranslatable("tooltip", "earned_points", activeCategoryData.getEarnedPoints()).getVisualOrderText());
            lines.add(SkillsMod.createTranslatable("tooltip", "spent_points",
                    activeCategoryData.getSpentPoints()
                            + (activeCategory.spentPointsLimit() == Integer.MAX_VALUE ? "" : "/" + activeCategory.spentPointsLimit()))
                    .getVisualOrderText());
            this.setTooltipForNextRenderPass(lines);
        }

        // Center bar: Exchange Buy-Point button or Experience bar
        if (activeCategoryData.hasExchange()) {
            int bx = ls$buyBtnX(rect);
            int by = ls$buyBtnY(rect);
            boolean insideBuy = mouseX >= bx && mouseX < bx + 108 && mouseY >= by && mouseY < by + 12;
            boolean belowLimit = activeCategoryData.getCurrentLevel() < activeCategory.levelLimit();
            boolean canAfford = this.minecraft.player.experienceLevel >= activeCategoryData.getCurrentCost();
            ClientExchangeColorsConfig levelsColors = activeCategory.colors().exchange();
            if (insideBuy) {
                ArrayList<FormattedCharSequence> lines = new ArrayList<>();
                lines.add(SkillsMod.createTranslatable("tooltip", "current_level",
                        activeCategoryData.getCurrentLevel()
                                + (activeCategory.levelLimit() == Integer.MAX_VALUE ? "" : "/" + activeCategory.levelLimit()))
                        .getVisualOrderText());
                if (belowLimit) {
                    lines.add(SkillsMod.createTranslatable("tooltip", "cost",
                            this.minecraft.player.experienceLevel + "/" + activeCategoryData.getCurrentCost()).getVisualOrderText());
                }
                this.setTooltipForNextRenderPass(lines);
            }
            int tmpV = 185;
            int c1 = 0x342F25;
            int c2 = levelsColors.cost().available().argb();
            if (belowLimit && canAfford) {
                if (insideBuy) {
                    tmpV = 204;
                    c1 = 0xFFFF80;
                    c2 = levelsColors.cost().hovered().argb();
                } else {
                    tmpV = 166;
                    c1 = 0x685E4A;
                    c2 = levelsColors.cost().affordable().argb();
                }
            }
            context.blit(LS$ENCHANTING_TEX, bx, by, 0, tmpV, 108, 6);
            context.blit(LS$ENCHANTING_TEX, bx, by + 6, 0, tmpV + 13, 108, 6);
            context.drawString(this.font, SkillsMod.createTranslatable("text", "buy_point"), bx + 3, by + 2, c1, false);
            if (belowLimit) {
                Component cost = Component.literal(String.valueOf(activeCategoryData.getCurrentCost()));
                context.drawString(this.font, cost, bx + 106 - this.font.width(cost), by + 2, c2, true);
            }
        } else if (activeCategoryData.hasExperience()) {
            int barW = Math.min(182, Math.max(80, labelX - (rect.innerX() + this.font.width(titleText) + 16)));
            if (barW >= 80) {
                int ex = rect.innerX() + (rect.innerW() - barW) / 2;
                int ey = infoY + 4;
                context.blit(LS$ICONS_TEX, ex, ey, 0, 64, barW, 5);
                int progW = Math.min(barW, (int) (activeCategoryData.getExperienceProgress() * (barW + 1)));
                if (progW > 0) {
                    context.blit(LS$ICONS_TEX, ex, ey, 0, 69, progW, 5);
                }
                if (mouseX >= ex && mouseX < ex + barW && mouseY >= ey - 2 && mouseY < ey + 8) {
                    ArrayList<FormattedCharSequence> lines = new ArrayList<>();
                    lines.add(SkillsMod.createTranslatable("tooltip", "current_level",
                            activeCategoryData.getCurrentLevel()
                                    + (activeCategory.levelLimit() == Integer.MAX_VALUE ? "" : "/" + activeCategory.levelLimit()))
                            .getVisualOrderText());
                    lines.add(SkillsMod.createTranslatable("tooltip", "experience_progress",
                            activeCategoryData.getCurrentExperience(),
                            activeCategoryData.getRequiredExperience(),
                            Mth.floor(activeCategoryData.getExperienceProgress() * 100.0F)).getVisualOrderText());
                    lines.add(SkillsMod.createTranslatable("tooltip", "to_next_level",
                            activeCategoryData.getExperienceToNextLevel()).getVisualOrderText());
                    this.setTooltipForNextRenderPass(lines);
                }
                if (activeCategoryData.getCurrentLevel() > 0) {
                    Component lvl = Component.literal(String.valueOf(activeCategoryData.getCurrentLevel()));
                    int lx = ex + (barW - this.font.width(lvl)) / 2;
                    int ly = ey - 1;
                    context.drawString(this.font, lvl, lx - 1, ly, stroke, false);
                    context.drawString(this.font, lvl, lx + 1, ly, stroke, false);
                    context.drawString(this.font, lvl, lx, ly - 1, stroke, false);
                    context.drawString(this.font, lvl, lx, ly + 1, stroke, false);
                    context.drawString(this.font, lvl, lx, ly, fill, false);
                }
            }
        }
    }

    @Inject(method = "mouseClicked(DDI)Z", at = @At("HEAD"), cancellable = true)
    private void legendarygui$handleHeaderClicks(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (!LegendaryGuiConfig.enablePuffishSkills() || button != 0) return;
        LegendaryGuiLayout.WindowRect rect = ls$window();
        int catY = rect.innerY();

        if (ls$hasPrevCategory() && mouseX >= rect.innerX() && mouseX < rect.innerX() + LS$NAV_BTN_W
                && mouseY >= catY && mouseY < catY + LS$CAT_BTN_SIZE) {
            this.data.decrementOffset();
            cir.setReturnValue(true);
            return;
        }
        if (ls$hasNextCategory(rect) && mouseX >= rect.innerRight() - LS$NAV_BTN_W && mouseX < rect.innerRight()
                && mouseY >= catY && mouseY < catY + LS$CAT_BTN_SIZE) {
            this.data.incrementOffset();
            cir.setReturnValue(true);
            return;
        }

        int idx = 0;
        int minLeft = ls$catStripStartX(rect);
        int maxRight = ls$catStripMaxRight(rect);
        for (ClientCategoryData category : (Iterable<ClientCategoryData>) this.data.streamCategories()::iterator) {
            int x = ls$catButtonX(rect, idx++);
            if (x < minLeft || x + LS$CAT_BTN_SIZE > maxRight) continue;
            if (mouseX >= x && mouseX < x + LS$CAT_BTN_SIZE && mouseY >= catY && mouseY < catY + LS$CAT_BTN_SIZE) {
                this.optActiveCategoryId = Optional.ofNullable(category.getConfig().id());
                this.syncCategory();
                cir.setReturnValue(true);
                return;
            }
        }

        if (!this.isInsideContent(new Vector2i((int) mouseX, (int) mouseY))) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "mouseReleased(DDI)Z", at = @At("HEAD"), cancellable = true)
    private void legendarygui$handleBuyPointRelease(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (!LegendaryGuiConfig.enablePuffishSkills() || button != 0) return;
        Vector2i mouse = new Vector2i((int) mouseX, (int) mouseY);
        if (this.isInsideContent(mouse)) {
            return; // Let stock skill-node click handler run natively
        }
        LegendaryGuiLayout.WindowRect rect = ls$window();
        if (this.optActiveCategoryData.isPresent() && this.optActiveCategoryData.get().hasExchange()) {
            int bx = ls$buyBtnX(rect);
            int by = ls$buyBtnY(rect);
            if (mouseX >= bx && mouseX < bx + 108 && mouseY >= by && mouseY < by + 12) {
                if (this.minecraft != null && this.minecraft.player != null && !this.minecraft.player.isSpectator()) {
                    SkillsClientMod.getInstance().getPacketSender().send(
                            new BuyPointOutPacket(this.optActiveCategoryData.get().getConfig().id()));
                }
                cir.setReturnValue(true);
                return;
            }
        }
        cir.setReturnValue(false);
    }

    @Inject(method = "mouseScrolled(DDD)Z", at = @At("HEAD"), cancellable = true)
    private void legendarygui$guardScrollInsideWell(double mouseX, double mouseY, double amount, CallbackInfoReturnable<Boolean> cir) {
        if (!LegendaryGuiConfig.enablePuffishSkills()) return;
        if (!this.isInsideContent(new Vector2i((int) mouseX, (int) mouseY))) {
            cir.setReturnValue(false);
        }
    }
}

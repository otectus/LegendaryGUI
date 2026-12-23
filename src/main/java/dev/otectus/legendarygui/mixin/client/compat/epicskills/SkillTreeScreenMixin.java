package dev.otectus.legendarygui.mixin.client.compat.epicskills;

import com.mojang.blaze3d.systems.RenderSystem;
import com.yesman.epicskills.client.gui.screen.SkillTreeScreen;
import com.yesman.epicskills.client.gui.widget.HoverSoundPlayer;
import com.yesman.epicskills.skilltree.SkillTree;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.lang.reflect.Field;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FastColor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Unifies Epic Fight: Skill Tree ({@link SkillTreeScreen}) inside a centered
 * {@link LegendaryGuiLayout#wideWindow} container with recessed well, left tree selector rail,
 * aligned top controls, and persistent top Legendary Tabs.
 */
@Mixin(SkillTreeScreen.class)
public abstract class SkillTreeScreenMixin extends Screen {
    @Shadow(remap = false) @Final private Map<Integer, SkillTreeScreen.TreePage> skillTreePages;
    @Shadow(remap = false) @Final private Map<Integer, SkillTreeScreen.TreeSelectButton> skillTreeButtons;
    @Shadow(remap = false) @Final private SkillTreeScreen.ExpToAbilityPointConverstionButton expConversionButton;
    @Shadow(remap = false) @Final private Button scaleUpButton;
    @Shadow(remap = false) @Final private Button scaleDownButton;
    @Shadow(remap = false) private SkillTreeScreen.TreePage currentPage;
    @Shadow(remap = false) private LayoutElement hoveringWidget;
    @Shadow(remap = false) private boolean backgroundMode;

    @Unique private boolean ls$pagesOffsetApplied = false;
    @Unique private static Field ls$pageLeftField;
    @Unique private static Field ls$pageTopField;
    @Unique private static Field ls$pageSkillTreeField;

    protected SkillTreeScreenMixin(Component title) {
        super(title);
    }

    @Unique
    private LegendaryGuiLayout.WindowRect ls$window() {
        return LegendaryGuiLayout.wideWindow(this.width, this.height);
    }

    @Unique
    private static void ls$ensurePageFields() {
        if (ls$pageLeftField != null) return;
        try {
            ls$pageLeftField = SkillTreeScreen.TreePage.class.getDeclaredField("pageLeft");
            ls$pageLeftField.setAccessible(true);
            ls$pageTopField = SkillTreeScreen.TreePage.class.getDeclaredField("pageTop");
            ls$pageTopField.setAccessible(true);
            ls$pageSkillTreeField = SkillTreeScreen.TreePage.class.getDeclaredField("skillTree");
            ls$pageSkillTreeField.setAccessible(true);
        } catch (Exception ignored) {
        }
    }

    @Inject(method = "init()V", at = @At("TAIL"))
    private void legendarygui$repositionWidgets(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableEpicSkills()) return;
        LegendaryGuiLayout.WindowRect rect = ls$window();
        int ix = rect.innerX() + 1;
        int iy = rect.innerY() + 1;
        int ir = rect.innerRight() - 1;

        int posY = iy + 6;
        for (SkillTreeScreen.TreeSelectButton btn : this.skillTreeButtons.values()) {
            btn.setX(ix + 3);
            btn.setY(posY);
            posY += 36;
        }

        this.expConversionButton.setPosition(ir - 102, iy + 6);

        for (Renderable renderable : this.renderables) {
            if (renderable instanceof SkillTreeScreen.OpenSkillEditorButton editorBtn) {
                editorBtn.setPosition(ir - 24, iy + 5);
            } else if (renderable instanceof SkillTreeScreen.ExperienceMeter xpMeter) {
                xpMeter.setPosition(ir - 82, iy + 10);
            } else if (renderable instanceof SkillTreeScreen.AbilityPointsMeter apMeter) {
                apMeter.setPosition(ir - 150, iy + 7);
            }
        }

        ls$positionScaleButtons(rect);

        if (!this.ls$pagesOffsetApplied) {
            this.ls$pagesOffsetApplied = true;
            ls$ensurePageFields();
            if (ls$pageLeftField != null && ls$pageTopField != null) {
                for (SkillTreeScreen.TreePage page : this.skillTreePages.values()) {
                    try {
                        float left = ls$pageLeftField.getFloat(page);
                        float top = ls$pageTopField.getFloat(page);
                        ls$pageLeftField.setFloat(page, left + ix);
                        ls$pageTopField.setFloat(page, top + iy);
                    } catch (Exception ignored) {
                    }
                }
            }
        }
    }

    @Inject(method = "relocateScaleButtons()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$relocateScaleButtons(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableEpicSkills() || this.width <= 0 || this.currentPage == null) return;
        ls$positionScaleButtons(ls$window());
        ci.cancel();
    }

    @Unique
    private void ls$positionScaleButtons(LegendaryGuiLayout.WindowRect rect) {
        if (this.currentPage == null) return;
        int ix = rect.innerX() + 1;
        int iy = rect.innerY() + 1;
        int titleW = this.font.width(this.currentPage.getTitle());
        int maxScaleX = Math.max(ix + 46, rect.innerRight() - 180);
        int upX = Math.min(ix + 48 + titleW, maxScaleX);
        this.scaleUpButton.setPosition(upX, iy + 8);
        this.scaleDownButton.setPosition(upX + 14, iy + 8);
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"), cancellable = true)
    private void legendarygui$renderUnified(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableEpicSkills() || this.currentPage == null) return;
        ci.cancel();

        this.renderBackground(graphics);
        LegendaryGuiLayout.WindowRect rect = ls$window();
        boolean dark = LegendaryGuiTheme.isDarkStone();
        int ix = rect.innerX() + 1;
        int iy = rect.innerY() + 1;
        int ir = rect.innerRight() - 1;
        int ib = rect.innerBottom() - 1;

        LegendaryGuiChrome.drawOuterSlab(graphics, rect.x(), rect.y(), rect.w(), rect.h());
        LegendaryGuiChrome.drawWell(graphics, rect.innerX(), rect.innerY(), rect.innerW(), rect.innerH(), dark);

        ls$ensurePageFields();
        ResourceLocation bgTex = null;
        Vec3i menuColor = new Vec3i(30, 30, 36);
        try {
            if (ls$pageSkillTreeField != null) {
                @SuppressWarnings("unchecked")
                net.minecraft.core.Holder.Reference<SkillTree> holder =
                        (net.minecraft.core.Holder.Reference<SkillTree>) ls$pageSkillTreeField.get(this.currentPage);
                if (holder != null) {
                    bgTex = SkillTreeScreen.SKILL_TREE_BACKGROUND_TEXTURES.apply(holder);
                    menuColor = holder.value().menuBarColor();
                }
            }
        } catch (Exception ignored) {
        }

        graphics.enableScissor(ix, iy, ir, ib);
        if (bgTex != null) {
            graphics.blit(bgTex, ix, iy, ir - ix, ib - iy, 0.0F, 0.0F, 1, 1, 1, 1);
        }
        int barArgb = FastColor.ARGB32.color(200, menuColor.getX(), menuColor.getY(), menuColor.getZ());
        graphics.fill(ix, iy, ix + 38, ib, barArgb);
        graphics.drawString(this.font, this.currentPage.getTitle(), ix + 44, iy + 11, 0xFFFFFFFF);
        graphics.fill(ix + 42, iy + 28, ir - 6, iy + 30, barArgb);
        graphics.disableScissor();

        // Render child buttons & meters (not Legendary Tabs buttons, which draw in ScreenEvent.Render.Post)
        for (Renderable renderable : this.renderables) {
            if (renderable instanceof AbstractWidget w && w.getClass().getName().startsWith("sfiomn.legendarytabs.")) {
                continue;
            }
            renderable.render(graphics, mouseX, mouseY, partialTicks);
        }

        if (!this.backgroundMode) {
            boolean hasAny = false;
            for (GuiEventListener child : this.children()) {
                if (child instanceof LayoutElement el
                        && el.getX() < mouseX && mouseX < el.getX() + el.getWidth()
                        && el.getY() < mouseY && mouseY < el.getY() + el.getHeight()) {
                    hasAny = true;
                    if (this.hoveringWidget != el) {
                        this.hoveringWidget = el;
                        if (el instanceof HoverSoundPlayer hsp) {
                            SoundEvent sound = hsp.getHoverSound();
                            if (sound != null) {
                                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
                            }
                        }
                        break;
                    }
                }
            }
            if (!hasAny) {
                this.hoveringWidget = null;
            }
        }

        this.currentPage.render(graphics, mouseX, mouseY, partialTicks);
        LegendaryGuiChrome.drawWellBorder(graphics, rect.innerX(), rect.innerY(), rect.innerW(), rect.innerH(), dark);
        RenderSystem.disableDepthTest();
    }

    @Inject(method = "mouseClicked(DDI)Z", at = @At("HEAD"), cancellable = true)
    private void legendarygui$guardClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (!LegendaryGuiConfig.enableEpicSkills()) return;
        if (!ls$window().containsInner(mouseX, mouseY)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "mouseDragged(DDIDD)Z", at = @At("HEAD"), cancellable = true)
    private void legendarygui$guardDrag(double mouseX, double mouseY, int button, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        if (!LegendaryGuiConfig.enableEpicSkills()) return;
        if (!ls$window().containsInner(mouseX, mouseY)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "mouseScrolled(DDD)Z", at = @At("HEAD"), cancellable = true)
    private void legendarygui$guardScroll(double mouseX, double mouseY, double wheel, CallbackInfoReturnable<Boolean> cir) {
        if (!LegendaryGuiConfig.enableEpicSkills()) return;
        if (!ls$window().containsInner(mouseX, mouseY)) {
            cir.setReturnValue(false);
        }
    }
}

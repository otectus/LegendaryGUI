package dev.otectus.legendarygui.mixin.client.compat.skilltree;

import daripher.skilltree.client.screen.ScreenHelper;
import daripher.skilltree.client.widget.group.ScrollableZoomableWidgetGroup;
import daripher.skilltree.client.widget.skill.SkillButton;
import daripher.skilltree.client.widget.skill.SkillButtons;
import daripher.skilltree.skill.PassiveSkill;
import daripher.skilltree.skill.PassiveSkillTree;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Offsets Passive Skill Tree skill buttons by {@link SkillButtons#getX()} / {@link SkillButtons#getY()}
 * and keeps skill tooltips clamped to the full GUI screen while guarded to the viewport well.
 */
@Mixin(SkillButtons.class)
public abstract class SkillButtonsMixin extends ScrollableZoomableWidgetGroup<SkillButton> {
    @Shadow(remap = false) @Final private PassiveSkillTree skillTree;

    protected SkillButtonsMixin(int x, int y, int w, int h) {
        super(x, y, w, h);
    }

    @Inject(method = "addSkillButton(Ldaripher/skilltree/skill/PassiveSkill;Ljava/util/function/Supplier;)Ldaripher/skilltree/client/widget/skill/SkillButton;", at = @At("RETURN"), remap = false)
    private void legendarygui$offsetNodeIntoWindow(PassiveSkill skill, Supplier<Float> animationFunc, CallbackInfoReturnable<SkillButton> cir) {
        if (!LegendaryGuiConfig.enablePassiveSkillTree()) return;
        SkillButton btn = cir.getReturnValue();
        if (btn != null && (this.getX() != 0 || this.getY() != 0)) {
            btn.x += this.getX();
            btn.y += this.getY();
            btn.setX(btn.getX() + this.getX());
            btn.setY(btn.getY() + this.getY());
        }
    }

    @Inject(method = "renderTooltip(Lnet/minecraft/client/gui/GuiGraphics;FF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$renderClippedTooltip(GuiGraphics graphics, float tooltipX, float tooltipY, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enablePassiveSkillTree()) return;
        ci.cancel();
        if (tooltipX < this.getX() || tooltipX >= this.getX() + this.width
                || tooltipY < this.getY() || tooltipY >= this.getY() + this.height) {
            return;
        }
        SkillButton skill = this.getWidgetAt(tooltipX, tooltipY);
        if (skill != null) {
            Minecraft mc = Minecraft.getInstance();
            int sw = mc.getWindow().getGuiScaledWidth();
            int sh = mc.getWindow().getGuiScaledHeight();
            ScreenHelper.renderSkillTooltip(this.skillTree, skill, graphics, tooltipX, tooltipY, sw, sh);
        }
    }
}

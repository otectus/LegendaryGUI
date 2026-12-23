package dev.otectus.legendarygui.mixin.client.compat.diet;

import com.illusivesoulworks.diet.client.screen.DietScreen;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.otectus.legendarygui.client.compat.diet.DietScreenAccess;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiPalette;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Upgrades {@link DietScreen}'s 3-slice background stretch into a crisp 9-sliced
 * {@link LegendaryGuiChrome#drawOuterSlab} with recessed nutrient well and dark-theme-readable text,
 * and exposes live {@code ySize} to {@link dev.otectus.legendarygui.client.compat.diet.DietIntegration}.
 */
@Mixin(DietScreen.class)
public abstract class DietScreenMixin extends Screen implements DietScreenAccess {
    @Shadow(remap = false) @Final private int xSize;
    @Shadow(remap = false) private int ySize;

    protected DietScreenMixin(Component title) {
        super(title);
    }

    @Override
    public int legendarygui$xSize() {
        return this.xSize;
    }

    @Override
    public int legendarygui$ySize() {
        return this.ySize;
    }

    @Inject(method = "renderBackground(Lnet/minecraft/client/gui/GuiGraphics;)V", at = @At("HEAD"), cancellable = true)
    private void legendarygui$drawUnifiedDietSlab(GuiGraphics graphics, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableDiet()) return;
        super.renderBackground(graphics);
        int left = (this.width - this.xSize) / 2;
        int top = (this.height - this.ySize) / 2;
        boolean dark = LegendaryGuiTheme.isDarkStone();
        LegendaryGuiChrome.drawOuterSlab(graphics, left, top, this.xSize, this.ySize);
        if (dark && this.ySize > 60) {
            LegendaryGuiChrome.drawWell(graphics, left + 7, top + 20, this.xSize - 14, this.ySize - 56, true);
        }
        ci.cancel();
    }

    @Inject(method = "getTextColor()I", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$darkThemeTextColor(CallbackInfoReturnable<Integer> cir) {
        if (LegendaryGuiConfig.enableDiet() && LegendaryGuiTheme.isDarkStone()) {
            cir.setReturnValue(LegendaryGuiPalette.TEXT_PRIMARY_RGB);
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("RETURN"))
    private void legendarygui$resetDepth(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (LegendaryGuiConfig.enableDiet()) {
            RenderSystem.disableDepthTest();
        }
    }
}

package dev.otectus.legendarygui.mixin.client.compat.map_atlases;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.otectus.legendarygui.client.compat.mapatlases.AtlasScreenAccess;
import dev.otectus.legendarygui.client.host.UnifiedTabCoordinator;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pepjebs.mapatlases.client.screen.AtlasOverviewScreen;

/**
 * Exposes live book dimensions and context flags on {@link AtlasOverviewScreen}, renders the
 * darkened backdrop and behind-book Legendary Tabs before the atlas leather/binder rings so tabs
 * stay at full brightness underneath the 3 metallic rings, and resets OpenGL depth testing on exit.
 */
@Mixin(AtlasOverviewScreen.class)
public abstract class AtlasOverviewScreenMixin implements AtlasScreenAccess {
    @Shadow(remap = false) @Final private int BOOK_WIDTH;
    @Shadow(remap = false) @Final private int BOOK_HEIGHT;
    @Shadow(remap = false) @Final private LecternBlockEntity lectern;
    @Shadow(remap = false) @Final private boolean isPinOnly;

    @Unique
    private boolean legendarygui$renderedBgEarly = false;

    @Override
    public int legendarygui$bookWidth() {
        return this.BOOK_WIDTH;
    }

    @Override
    public int legendarygui$bookHeight() {
        return this.BOOK_HEIGHT;
    }

    @Override
    public boolean legendarygui$isLectern() {
        return this.lectern != null;
    }

    @Override
    public boolean legendarygui$isPinOnly() {
        return this.isPinOnly;
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"))
    private void legendarygui$renderTabsBehindAtlas(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        this.legendarygui$renderedBgEarly = false;
        if (!LegendaryGuiConfig.enableMapAtlases() || this.isPinOnly || this.lectern != null) {
            return;
        }
        AtlasOverviewScreen atlas = (AtlasOverviewScreen) (Object) this;
        Screen self = (Screen) (Object) this;
        // AtlasOverviewScreen normally draws renderBackground() AFTER the book at z=-20 using depth testing.
        // Because TabButton sprites draw without depth writes, that late backdrop would darken behind-book tabs.
        // When not naming a pin, draw the dimmed backdrop first, render tabs at full brightness on top of it,
        // and clear only the depth buffer so the leather book & silver binder rings cleanly occlude the tab bases.
        if (!atlas.isEditingText()) {
            self.renderBackground(graphics);
            graphics.flush();
            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
            this.legendarygui$renderedBgEarly = true;
        }
        UnifiedTabCoordinator.renderBehindTabs(self, graphics, mouseX, mouseY, delta);
        graphics.flush();
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
    }

    @Redirect(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lpepjebs/mapatlases/client/screen/AtlasOverviewScreen;renderBackground(Lnet/minecraft/client/gui/GuiGraphics;)V"
            )
    )
    private void legendarygui$skipDuplicateBackground(AtlasOverviewScreen instance, GuiGraphics graphics) {
        if (!this.legendarygui$renderedBgEarly) {
            instance.renderBackground(graphics);
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("RETURN"))
    private void legendarygui$resetDepthAfterAtlas(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (LegendaryGuiConfig.enableMapAtlases()) {
            RenderSystem.disableDepthTest();
        }
    }
}

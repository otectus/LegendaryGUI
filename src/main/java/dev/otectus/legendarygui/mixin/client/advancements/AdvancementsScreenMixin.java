package dev.otectus.legendarygui.mixin.client.advancements;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.otectus.legendarygui.client.advancements.AdvancementsScreenAccess;
import dev.otectus.legendarygui.client.advancements.AdvancementsScreenController;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.Map;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Overhauls vanilla/Forge {@link AdvancementsScreen} into a compact, searchable split-pane window
 * sized consistently with FTB Quests so Legendary Tabs render cleanly along the top edge.
 */
@Mixin(AdvancementsScreen.class)
public abstract class AdvancementsScreenMixin extends Screen implements AdvancementsScreenAccess {
    @Shadow @Final private ClientAdvancements advancements;
    @Shadow @Final private Map<Advancement, AdvancementTab> tabs;
    @Shadow private AdvancementTab selectedTab;
    @Shadow(remap = false) private static int tabPage;
    @Shadow(remap = false) private static int maxPages;

    @Unique
    private AdvancementsScreenController legendarygui$controller;

    protected AdvancementsScreenMixin(Component title) {
        super(title);
    }

    @Override
    @Unique
    public AdvancementsScreenController legendarygui$controller() {
        if (this.legendarygui$controller == null) {
            this.legendarygui$controller = new AdvancementsScreenController(
                    (AdvancementsScreen) (Object) this, this.advancements, this.tabs);
        }
        return this.legendarygui$controller;
    }

    @Override
    @Unique
    public AdvancementTab legendarygui$selectedTab() {
        return this.selectedTab;
    }

    @Inject(method = "init()V", at = @At("TAIL"))
    private void legendarygui$onInit(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableAdvancements()) return;
        this.clearWidgets();
        tabPage = 0;
        maxPages = 0;
        this.legendarygui$controller().onInit();
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"), cancellable = true)
    private void legendarygui$onRender(
            GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableAdvancements()) return;
        this.renderBackground(graphics);
        this.legendarygui$controller().render(graphics, mouseX, mouseY, partialTick, this.selectedTab);
        super.render(graphics, mouseX, mouseY, partialTick);
        RenderSystem.disableDepthTest();
        ci.cancel();
    }

    @Inject(method = "mouseClicked(DDI)Z", at = @At("HEAD"), cancellable = true)
    private void legendarygui$onMouseClicked(
            double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (!LegendaryGuiConfig.enableAdvancements()) return;
        if (this.legendarygui$controller().mouseClicked(mouseX, mouseY, button, this.selectedTab)) {
            cir.setReturnValue(true);
            return;
        }
        cir.setReturnValue(super.mouseClicked(mouseX, mouseY, button));
    }

    @Inject(method = "mouseDragged(DDIDD)Z", at = @At("HEAD"), cancellable = true)
    private void legendarygui$onMouseDragged(
            double mouseX, double mouseY, int button, double dragX, double dragY,
            CallbackInfoReturnable<Boolean> cir) {
        if (!LegendaryGuiConfig.enableAdvancements()) return;
        if (this.legendarygui$controller().mouseDragged(mouseX, mouseY, button, dragX, dragY, this.selectedTab)) {
            cir.setReturnValue(true);
            return;
        }
        cir.setReturnValue(super.mouseDragged(mouseX, mouseY, button, dragX, dragY));
    }

    @Inject(method = "onAddAdvancementRoot(Lnet/minecraft/advancements/Advancement;)V", at = @At("TAIL"))
    private void legendarygui$onAddRoot(Advancement advancement, CallbackInfo ci) {
        this.legendarygui$controller().markCategoriesDirty();
    }

    @Inject(method = "onRemoveAdvancementRoot(Lnet/minecraft/advancements/Advancement;)V", at = @At("TAIL"))
    private void legendarygui$onRemoveRoot(Advancement advancement, CallbackInfo ci) {
        this.legendarygui$controller().markCategoriesDirty();
    }

    @Inject(method = "onAddAdvancementTask(Lnet/minecraft/advancements/Advancement;)V", at = @At("TAIL"))
    private void legendarygui$onAddTask(Advancement advancement, CallbackInfo ci) {
        this.legendarygui$controller().markCategoriesDirty();
    }

    @Inject(method = "onRemoveAdvancementTask(Lnet/minecraft/advancements/Advancement;)V", at = @At("TAIL"))
    private void legendarygui$onRemoveTask(Advancement advancement, CallbackInfo ci) {
        this.legendarygui$controller().markCategoriesDirty();
    }

    @Inject(
            method = "onUpdateAdvancementProgress(Lnet/minecraft/advancements/Advancement;Lnet/minecraft/advancements/AdvancementProgress;)V",
            at = @At("TAIL")
    )
    private void legendarygui$onUpdateProgress(Advancement advancement, AdvancementProgress progress, CallbackInfo ci) {
        this.legendarygui$controller().markCategoriesDirty();
    }

    @Inject(method = "onAdvancementsCleared()V", at = @At("TAIL"))
    private void legendarygui$onCleared(CallbackInfo ci) {
        this.legendarygui$controller().markCategoriesDirty();
    }
}

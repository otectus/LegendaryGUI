package dev.otectus.legendarygui.mixin.client.compat.reskillable;

import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.bandit.reskillable.client.screen.InventoryTabs;
import net.minecraftforge.client.event.ScreenEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Suppresses Reskillable Reimagined's duplicate side-tab button on {@code InventoryScreen} when
 * Legendary GUI's unified tab experience is active.
 */
@Mixin(value = InventoryTabs.class, remap = false)
public abstract class InventoryTabsMixin {
    @Inject(method = "onInitGui", at = @At("HEAD"), cancellable = true, remap = false)
    private static void legendarygui$suppressDuplicateSideTab(ScreenEvent.Init.Post event, CallbackInfo ci) {
        if (LegendaryGuiConfig.enableReskillable() && LegendaryGuiConfig.suppressRedundantModButtons()) {
            ci.cancel();
        }
    }
}

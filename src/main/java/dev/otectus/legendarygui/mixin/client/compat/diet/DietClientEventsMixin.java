package dev.otectus.legendarygui.mixin.client.compat.diet;

import com.illusivesoulworks.diet.client.DietClientEvents;
import com.illusivesoulworks.diet.client.screen.DynamicButton;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Optionally suppresses Diet's standalone inventory button when the unified Diet tab is active in
 * Legendary Tabs.
 */
@Mixin(value = DietClientEvents.class, remap = false)
public abstract class DietClientEventsMixin {
    @Inject(method = "getButton", at = @At("HEAD"), cancellable = true, remap = false)
    private static void legendarygui$suppressRedundantDietButton(Screen screen, CallbackInfoReturnable<DynamicButton> cir) {
        if (LegendaryGuiConfig.enableDiet() && LegendaryGuiConfig.suppressRedundantModButtons()) {
            cir.setReturnValue(null);
        }
    }
}

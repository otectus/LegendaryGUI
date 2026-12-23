package dev.otectus.legendarygui.mixin.client.advancements;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes advancement metadata and live progress on vanilla {@link AdvancementWidget}. */
@Mixin(AdvancementWidget.class)
public interface AdvancementWidgetAccessor {
    @Accessor("advancement")
    Advancement legendarygui$advancement();

    @Accessor("display")
    DisplayInfo legendarygui$display();

    @Accessor("progress")
    AdvancementProgress legendarygui$progress();
}

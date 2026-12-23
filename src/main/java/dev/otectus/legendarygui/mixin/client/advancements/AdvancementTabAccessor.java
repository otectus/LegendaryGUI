package dev.otectus.legendarygui.mixin.client.advancements;

import java.util.Map;
import net.minecraft.advancements.Advancement;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes category widgets and root node on vanilla {@link AdvancementTab}. */
@Mixin(AdvancementTab.class)
public interface AdvancementTabAccessor {
    @Accessor("widgets")
    Map<Advancement, AdvancementWidget> legendarygui$widgets();

    @Accessor("root")
    AdvancementWidget legendarygui$root();
}

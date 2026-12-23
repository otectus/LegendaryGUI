package dev.otectus.legendarygui.client.advancements;

import net.minecraft.client.gui.screens.advancements.AdvancementTab;

/** Access interface implemented on {@code AdvancementsScreen} by {@code AdvancementsScreenMixin}. */
public interface AdvancementsScreenAccess {
    AdvancementsScreenController legendarygui$controller();

    AdvancementTab legendarygui$selectedTab();
}

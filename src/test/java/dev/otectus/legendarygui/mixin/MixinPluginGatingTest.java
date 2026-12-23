package dev.otectus.legendarygui.mixin;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class MixinPluginGatingTest {
    @Test
    void compatModIdsParsesSingleMultiAndCoreMixinsAccurately() {
        assertEquals(
                List.of(),
                LegendaryGuiMixinPlugin.compatModIds("dev.otectus.legendarygui.mixin.client.legendarytabs.TabsMenuMixin"));
        assertEquals(
                List.of(),
                LegendaryGuiMixinPlugin.compatModIds("dev.otectus.legendarygui.mixin.client.advancements.AdvancementsScreenMixin"));
        assertEquals(
                List.of("ftblibrary", "ftbquests"),
                LegendaryGuiMixinPlugin.compatModIds("dev.otectus.legendarygui.mixin.client.compat.ftblibrary.ftbquests.QuestScreenMixin"));
        assertEquals(
                List.of("ftblibrary", "ftbteams"),
                LegendaryGuiMixinPlugin.compatModIds("dev.otectus.legendarygui.mixin.client.compat.ftblibrary.ftbteams.MyTeamScreenMixin"));
        assertEquals(
                List.of("puffish_skills"),
                LegendaryGuiMixinPlugin.compatModIds("dev.otectus.legendarygui.mixin.client.compat.puffish_skills.SkillsScreenMixin"));
        assertEquals(
                List.of("xaeroworldmap"),
                LegendaryGuiMixinPlugin.compatModIds("dev.otectus.legendarygui.mixin.client.compat.xaeroworldmap.GuiMapMixin"));
        assertEquals(
                List.of("map_atlases"),
                LegendaryGuiMixinPlugin.compatModIds("dev.otectus.legendarygui.mixin.client.compat.map_atlases.AtlasOverviewScreenMixin"));
    }
}

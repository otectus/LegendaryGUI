package dev.otectus.legendarygui.client.host;

import dev.otectus.legendarygui.LegendaryGui;
import dev.otectus.legendarygui.client.advancements.AdvancementsIntegration;
import dev.otectus.legendarygui.client.compat.inventory.InventoryFamilyIntegration;
import dev.otectus.legendarygui.client.compat.reskillable.ReskillableIntegration;
import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.fml.ModList;

/**
 * Safely registers every optional integration strictly when its owning mod(s) are loaded.
 *
 * <p>Optional integration classes that directly import optional mod types are instantiated via
 * reflection only after {@link ModList#isLoaded(String)} confirms every required mod is present,
 * guaranteeing zero missing-dependency classloading errors in any subset environment.
 */
public final class IntegrationRegistry {
    private static final String BASE = "dev.otectus.legendarygui.client.compat.";

    private IntegrationRegistry() {}

    public static void registerAllLoaded() {
        List<String> registered = new ArrayList<>();

        // Always active (vanilla + Legendary Tabs)
        registerHost(new InventoryFamilyIntegration(), registered);
        registerHost(new AdvancementsIntegration(), registered);

        // Optional Legendary Tabs integrations (strictly conditional, zero eager classloading)
        registerClassIfLoaded(new String[]{"ftblibrary", "ftbquests"}, BASE + "ftbquests.FtbQuestsIntegration", registered);
        registerClassIfLoaded(new String[]{"ftblibrary", "ftbteams"}, BASE + "ftbteams.FtbTeamsIntegration", registered);
        registerClassIfLoaded(new String[]{"puffish_skills"}, BASE + "puffish.PuffishSkillsIntegration", registered);
        registerClassIfLoaded(new String[]{"skilltree"}, BASE + "skilltree.PassiveSkillTreeIntegration", registered);
        registerClassIfLoaded(new String[]{"epicskills"}, BASE + "epicskills.EpicSkillsIntegration", registered);
        registerClassIfLoaded(new String[]{"epicfight"}, BASE + "epicfight.EpicFightIntegration", registered);
        registerClassIfLoaded(new String[]{"journeymap"}, BASE + "journeymap.JourneyMapIntegration", registered);
        registerClassIfLoaded(new String[]{"xaeroworldmap"}, BASE + "xaeroworldmap.XaeroWorldMapIntegration", registered);
        registerClassIfLoaded(new String[]{"map_atlases"}, BASE + "mapatlases.MapAtlasesIntegration", registered);
        registerClassIfLoaded(new String[]{"jobsplus"}, BASE + "jobsplus.JobsPlusIntegration", registered);
        registerClassIfLoaded(new String[]{"diet"}, BASE + "diet.DietIntegration", registered);
        if (ModList.get().isLoaded("reskillable")) {
            registerHost(ReskillableIntegration.createReskillableReimaginedHost(), registered);
        }
        if (ModList.get().isLoaded("rereskillable")) {
            registerHost(ReskillableIntegration.createRereskillableHost(), registered);
        }
        registerClassIfLoaded(new String[]{"legendarysurvivaloverhaul"}, BASE + "lso.BodyHealthIntegration", registered);
        registerClassIfLoaded(new String[]{"backpacked"}, BASE + "backpacks.BackpackedIntegration", registered);
        registerClassIfLoaded(new String[]{"sophisticatedbackpacks"}, BASE + "backpacks.SophisticatedBackpacksIntegration", registered);
        registerClassIfLoaded(new String[]{"travelersbackpack"}, BASE + "backpacks.TravelersBackpackIntegration", registered);
        registerClassIfLoaded(new String[]{"quarkoddities"}, BASE + "backpacks.QuarkOdditiesIntegration", registered);

        LegendaryGui.LOGGER.info(
                "Registered {} Legendary GUI screen integrations: {}",
                registered.size(),
                String.join(", ", registered));
    }

    private static void registerHost(UnifiedScreenHost host, List<String> registered) {
        UnifiedTabCoordinator.registerHost(host);
        registered.add(host.id());
    }

    private static void registerClassIfLoaded(String[] modIds, String className, List<String> registered) {
        for (String modId : modIds) {
            if (!ModList.get().isLoaded(modId)) {
                return;
            }
        }
        try {
            Class<?> clazz = Class.forName(className);
            Object instance = clazz.getDeclaredConstructor().newInstance();
            if (instance instanceof UnifiedScreenHost host) {
                registerHost(host, registered);
            }
        } catch (Throwable t) {
            LegendaryGui.LOGGER.warn("Failed to register optional integration {}: {}", className, t.getMessage());
        }
    }
}

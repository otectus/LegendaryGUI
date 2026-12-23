package dev.otectus.legendarygui.config;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

/**
 * Client-side configuration for Legendary GUI with independent toggles for every supported
 * Legendary Tabs integration, theme preference, and navigation behavior.
 */
public final class LegendaryGuiConfig {
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        Pair<Client, ForgeConfigSpec> specPair = new ForgeConfigSpec.Builder().configure(Client::new);
        CLIENT = specPair.getLeft();
        CLIENT_SPEC = specPair.getRight();
    }

    private LegendaryGuiConfig() {}

    public enum ThemeMode {
        AUTO,
        VANILLA,
        DARK_STONE
    }

    public enum InventoryKeyBehavior {
        RETURN_TO_INVENTORY,
        CLOSE_SCREEN,
        PASS_THROUGH
    }

    public static final class Client {
        // Global appearance & UX
        public final ForgeConfigSpec.EnumValue<ThemeMode> themeMode;
        public final ForgeConfigSpec.EnumValue<InventoryKeyBehavior> inventoryKeyBehavior;
        public final ForgeConfigSpec.BooleanValue enforceTabClearance;
        public final ForgeConfigSpec.BooleanValue dockTabsOnUltraTallContainers;
        public final ForgeConfigSpec.BooleanValue fanOutThirdPartyTabs;
        public final ForgeConfigSpec.BooleanValue suppressRedundantModButtons;
        public final ForgeConfigSpec.BooleanValue preserveSessionState;

        // Per-integration toggles (every mod supported by Legendary Tabs)
        public final ForgeConfigSpec.BooleanValue enableAdvancements;
        public final ForgeConfigSpec.BooleanValue enableFtbQuests;
        public final ForgeConfigSpec.BooleanValue enableFtbTeams;
        public final ForgeConfigSpec.BooleanValue enablePuffishSkills;
        public final ForgeConfigSpec.BooleanValue enablePassiveSkillTree;
        public final ForgeConfigSpec.BooleanValue enableEpicSkills;
        public final ForgeConfigSpec.BooleanValue enableEpicFight;
        public final ForgeConfigSpec.BooleanValue enableJourneyMap;
        public final ForgeConfigSpec.BooleanValue enableXaeroWorldMap;
        public final ForgeConfigSpec.BooleanValue enableMapAtlases;
        public final ForgeConfigSpec.BooleanValue enableJobsPlus;
        public final ForgeConfigSpec.BooleanValue enableDiet;
        public final ForgeConfigSpec.BooleanValue enableReskillable;
        public final ForgeConfigSpec.BooleanValue enableRereskillable;
        public final ForgeConfigSpec.BooleanValue enableBodyHealth;
        public final ForgeConfigSpec.BooleanValue enableBackpacked;
        public final ForgeConfigSpec.BooleanValue enableSophisticatedBackpacks;
        public final ForgeConfigSpec.BooleanValue enableTravelersBackpack;
        public final ForgeConfigSpec.BooleanValue enableQuarkOddities;
        public final ForgeConfigSpec.BooleanValue enableInventoryFamily;

        Client(ForgeConfigSpec.Builder builder) {
            builder.comment("Global appearance and unified inventory navigation settings").push("general");
            this.themeMode = builder
                    .comment(
                            "Visual styling for unified panels and frames.",
                            "AUTO: Samples the active minecraft:textures/gui/demo_background.png luminance so",
                            "      dark/Stoneborn packs automatically get dark chiseled chrome and light/vanilla",
                            "      packs get crisp vanilla container styling.",
                            "VANILLA: Always use clean vanilla container styling.",
                            "DARK_STONE: Always use the dark chiseled slate & brass styling."
                    )
                    .defineEnum("themeMode", ThemeMode.AUTO);

            this.inventoryKeyBehavior = builder
                    .comment(
                            "Behavior when pressing the Inventory key (default E) on unified non-container tab screens",
                            "(Advancements, Quests, Teams, Skill Trees, Maps, Jobs+, Diet, Body Health, Reskillable).",
                            "Ignored while typing in any search box, chat, or text field.",
                            "RETURN_TO_INVENTORY: Switch directly back to the player inventory.",
                            "CLOSE_SCREEN: Close the current screen.",
                            "PASS_THROUGH: Leave the underlying mod's native keybind behavior unchanged."
                    )
                    .defineEnum("inventoryKeyBehavior", InventoryKeyBehavior.RETURN_TO_INVENTORY);

            this.enforceTabClearance = builder
                    .comment("Ensure top Legendary Tabs always have vertical clearance above supported screens.")
                    .define("enforceTabClearance", true);

            this.dockTabsOnUltraTallContainers = builder
                    .comment("If a container screen fills the full vertical viewport (< 22px above it), clamp/dock tabs instead of hiding them.")
                    .define("dockTabsOnUltraTallContainers", true);

            this.fanOutThirdPartyTabs = builder
                    .comment("Mirror all tabs present on InventoryScreen (including custom datapack and addon tabs like Runic Skills / Sophisticated Tab) onto every unified screen.")
                    .define("fanOutThirdPartyTabs", true);

            this.suppressRedundantModButtons = builder
                    .comment("Hide redundant inventory-screen buttons added by mods that already have an active Legendary Tab (e.g. Reskillable Reimagined side tab, Diet button).")
                    .define("suppressRedundantModButtons", true);

            this.preserveSessionState = builder
                    .comment("Preserve lightweight navigation state (category, search, scroll, camera, subpage) across tab switches within the same world session.")
                    .define("preserveSessionState", true);
            builder.pop();

            builder.comment("Independent toggles for every Legendary Tabs integration").push("integrations");
            this.enableAdvancements = builder
                    .comment("Overhaul vanilla/Forge/Patchouli Advancements into a searchable split-pane windowed GUI with smooth zoom and persistent Legendary Tabs.")
                    .define("advancements", true);
            this.enableFtbQuests = builder
                    .comment("Overhaul FTB Quests into a compact windowed container with smooth cursor-anchored zoom, unified chrome, and persistent Legendary Tabs.")
                    .define("ftbQuests", true);
            this.enableFtbTeams = builder
                    .comment("Unify FTB Teams (MyTeamScreen and CreatePartyScreen) with responsive container framing, unified chrome, and persistent Legendary Tabs.")
                    .define("ftbTeams", true);
            this.enablePuffishSkills = builder
                    .comment("Frame Pufferfish's Skills in a unified windowed viewport with persistent Legendary Tabs and clean inner category bar.")
                    .define("puffishSkills", true);
            this.enablePassiveSkillTree = builder
                    .comment("Frame Passive Skill Tree (and SkillTreeSelectionScreen) in a unified windowed viewport with persistent Legendary Tabs.")
                    .define("passiveSkillTree", true);
            this.enableEpicSkills = builder
                    .comment("Frame Epic Fight: Skill Tree in a unified windowed viewport with persistent Legendary Tabs.")
                    .define("epicSkills", true);
            this.enableEpicFight = builder
                    .comment("Align Epic Fight Skill Editor (208x200), prevent scroll-arrow collision with top tabs, and add unified navigation.")
                    .define("epicFight", true);
            this.enableJourneyMap = builder
                    .comment("Frame JourneyMap fullscreen map in a unified windowed map viewport with persistent Legendary Tabs, fullscreen toggle, and LT 2.1/2.2 open compatibility.")
                    .define("journeyMap", true);
            this.enableXaeroWorldMap = builder
                    .comment("Frame Xaero's World Map in a unified windowed map viewport with persistent Legendary Tabs and fullscreen toggle.")
                    .define("xaeroWorldMap", true);
            this.enableMapAtlases = builder
                    .comment("Align Legendary Tabs dynamically with Map Atlases' big-texture and globalScale settings, fix depth layering, and skip lectern/pin-only views.")
                    .define("mapAtlases", true);
            this.enableJobsPlus = builder
                    .comment("Enable persistent Legendary Tabs on Jobs+ (both 2.x and 1.x), fix exact 302x206 sizing, and enforce vertical tab clearance.")
                    .define("jobsPlus", true);
            this.enableDiet = builder
                    .comment("Dynamically size Legendary Tabs to actual Diet food-group count, upgrade background to crisp 9-slice chrome, and apply theme-aware text.")
                    .define("diet", true);
            this.enableReskillable = builder
                    .comment("Unify Reskillable Reimagined SkillScreen, fix TOP subpage-button collision with top tabs, preserve page state, and optionally hide duplicate side tab.")
                    .define("reskillableReimagined", true);
            this.enableRereskillable = builder
                    .comment("Support legacy/ported Rereskillable SkillScreen tab alignment and active-tab detection.")
                    .define("rereskillable", true);
            this.enableBodyHealth = builder
                    .comment("Verify and align Legendary Survival Overhaul BodyHealthScreen with unified tab clearance and navigation.")
                    .define("bodyHealth", true);
            this.enableBackpacked = builder
                    .comment("Support live sizing and active-tab state for both Backpacked 2.x and 3.x without formula mismatches.")
                    .define("backpacked", true);
            this.enableSophisticatedBackpacks = builder
                    .comment("Support live sizing, Curios-worn detection, and clean coexistence with Sophisticated Tab on Sophisticated Backpacks.")
                    .define("sophisticatedBackpacks", true);
            this.enableTravelersBackpack = builder
                    .comment("Support live scrollable/tank sizing, active-tab state, and non-Curios wearable detection for Traveler's Backpack.")
                    .define("travelersBackpack", true);
            this.enableQuarkOddities = builder
                    .comment("Ensure Quark Oddities BackpackInventoryScreen keeps tab clearance and active inventory-tab state across all GUI scales.")
                    .define("quarkOddities", true);
            this.enableInventoryFamily = builder
                    .comment("Maintain unified tab alignment and state across Vanilla Inventory, Curios, and Cosmetic Armor Reworked.")
                    .define("inventoryFamily", true);
            builder.pop();
        }
    }

    public static boolean isSpecLoaded() {
        return CLIENT_SPEC.isLoaded();
    }

    public static ThemeMode themeMode() {
        return isSpecLoaded() ? CLIENT.themeMode.get() : ThemeMode.AUTO;
    }

    public static InventoryKeyBehavior inventoryKeyBehavior() {
        return isSpecLoaded() ? CLIENT.inventoryKeyBehavior.get() : InventoryKeyBehavior.RETURN_TO_INVENTORY;
    }

    public static boolean enforceTabClearance() {
        return !isSpecLoaded() || CLIENT.enforceTabClearance.get();
    }

    public static boolean dockTabsOnUltraTallContainers() {
        return !isSpecLoaded() || CLIENT.dockTabsOnUltraTallContainers.get();
    }

    public static boolean fanOutThirdPartyTabs() {
        return !isSpecLoaded() || CLIENT.fanOutThirdPartyTabs.get();
    }

    public static boolean suppressRedundantModButtons() {
        return !isSpecLoaded() || CLIENT.suppressRedundantModButtons.get();
    }

    public static boolean preserveSessionState() {
        return !isSpecLoaded() || CLIENT.preserveSessionState.get();
    }

    public static boolean enableAdvancements() { return !isSpecLoaded() || CLIENT.enableAdvancements.get(); }
    public static boolean enableFtbQuests() { return !isSpecLoaded() || CLIENT.enableFtbQuests.get(); }
    public static boolean enableFtbTeams() { return !isSpecLoaded() || CLIENT.enableFtbTeams.get(); }
    public static boolean enablePuffishSkills() { return !isSpecLoaded() || CLIENT.enablePuffishSkills.get(); }
    public static boolean enablePassiveSkillTree() { return !isSpecLoaded() || CLIENT.enablePassiveSkillTree.get(); }
    public static boolean enableEpicSkills() { return !isSpecLoaded() || CLIENT.enableEpicSkills.get(); }
    public static boolean enableEpicFight() { return !isSpecLoaded() || CLIENT.enableEpicFight.get(); }
    public static boolean enableJourneyMap() { return !isSpecLoaded() || CLIENT.enableJourneyMap.get(); }
    public static boolean enableXaeroWorldMap() { return !isSpecLoaded() || CLIENT.enableXaeroWorldMap.get(); }
    public static boolean enableMapAtlases() { return !isSpecLoaded() || CLIENT.enableMapAtlases.get(); }
    public static boolean enableJobsPlus() { return !isSpecLoaded() || CLIENT.enableJobsPlus.get(); }
    public static boolean enableDiet() { return !isSpecLoaded() || CLIENT.enableDiet.get(); }
    public static boolean enableReskillable() { return !isSpecLoaded() || CLIENT.enableReskillable.get(); }
    public static boolean enableRereskillable() { return !isSpecLoaded() || CLIENT.enableRereskillable.get(); }
    public static boolean enableBodyHealth() { return !isSpecLoaded() || CLIENT.enableBodyHealth.get(); }
    public static boolean enableBackpacked() { return !isSpecLoaded() || CLIENT.enableBackpacked.get(); }
    public static boolean enableSophisticatedBackpacks() { return !isSpecLoaded() || CLIENT.enableSophisticatedBackpacks.get(); }
    public static boolean enableTravelersBackpack() { return !isSpecLoaded() || CLIENT.enableTravelersBackpack.get(); }
    public static boolean enableQuarkOddities() { return !isSpecLoaded() || CLIENT.enableQuarkOddities.get(); }
    public static boolean enableInventoryFamily() { return !isSpecLoaded() || CLIENT.enableInventoryFamily.get(); }
}

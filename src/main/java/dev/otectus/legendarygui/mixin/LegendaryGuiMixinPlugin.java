package dev.otectus.legendarygui.mixin;

import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.fml.loading.moddiscovery.ModFileInfo;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Safe conditional Mixin plugin for Legendary GUI.
 *
 * <ul>
 *   <li>Never applies any client mixin on a dedicated server.</li>
 *   <li>Applies {@code mixin.client.compat.<mod1>[.<mod2>].*} mixins strictly when every named mod ID
 *       is present in {@link LoadingModList} (zero target classloading during bootstrap).</li>
 *   <li>Verifies target class presence inside the owning mod JAR for version-split screen classes
 *       (e.g., Jobs+ 2.x vs 1.x, Backpacked 3.x vs 2.x).</li>
 *   <li>Guards against duplicate-injection crashes when an un-migrated legacy {@code runecraftcore}
 *       JAR still ships its own Advancements or FTB Quests mixins.</li>
 * </ul>
 */
public final class LegendaryGuiMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LoggerFactory.getLogger("legendarygui");

    private static final String ADVANCEMENTS_PREFIX = "dev.otectus.legendarygui.mixin.client.advancements.";
    private static final String FTB_QUESTS_PREFIX = "dev.otectus.legendarygui.mixin.client.compat.ftblibrary.ftbquests.";

    private static final String LEGACY_RC_ADVANCEMENTS_MIXIN =
            "com/runecraftcore/mixin/client/advancements/AdvancementsScreenMixin.class";
    private static final String LEGACY_RC_FTB_QUESTS_MIXIN =
            "com/runecraftcore/mixin/client/compat/ftblibrary/ftbquests/QuestScreenMixin.class";

    /** Mixins whose target class only exists in specific mod versions; checked by JAR resource without loading. */
    private static final Map<String, String> REQUIRED_TARGET_RESOURCE = Map.of(
            "dev.otectus.legendarygui.mixin.client.compat.jobsplus.JobsScreenMixin",
            "com/daqem/jobsplus/client/gui/jobs/JobsScreen.class",
            "dev.otectus.legendarygui.mixin.client.compat.reskillable.InventoryTabsMixin",
            "net/bandit/reskillable/client/screen/InventoryTabs.class"
    );

    private boolean loggedLegacyAdvancementsWarning = false;
    private boolean loggedLegacyQuestsWarning = false;

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        // Every mixin in Legendary GUI is client-only.
        if (FMLLoader.getDist().isDedicatedServer()) {
            return false;
        }

        // Guard against duplicate mixins if an older un-migrated RunecraftCore is also installed.
        if (mixinClassName.startsWith(ADVANCEMENTS_PREFIX) && hasRunecraftCoreResource(LEGACY_RC_ADVANCEMENTS_MIXIN)) {
            if (!loggedLegacyAdvancementsWarning) {
                loggedLegacyAdvancementsWarning = true;
                LOGGER.warn(
                        "Detected legacy RunecraftCore AdvancementsScreenMixin; yielding Legendary GUI Advancements mixins to prevent duplicate injection. Remove the legacy Advancements mixins from RunecraftCore to hand ownership to Legendary GUI.");
            }
            return false;
        }
        if (mixinClassName.startsWith(FTB_QUESTS_PREFIX) && hasRunecraftCoreResource(LEGACY_RC_FTB_QUESTS_MIXIN)) {
            if (!loggedLegacyQuestsWarning) {
                loggedLegacyQuestsWarning = true;
                LOGGER.warn(
                        "Detected legacy RunecraftCore FTB Quests mixins; yielding Legendary GUI FTB Quests mixins to prevent duplicate injection. Remove the legacy FTB Quests mixins from RunecraftCore to hand ownership to Legendary GUI.");
            }
            return false;
        }

        List<String> requiredMods = compatModIds(mixinClassName);
        for (String modId : requiredMods) {
            if (!isModLoaded(modId)) {
                return false;
            }
        }

        String requiredResource = REQUIRED_TARGET_RESOURCE.get(mixinClassName);
        if (requiredResource != null && !requiredMods.isEmpty()) {
            boolean found = false;
            for (String modId : requiredMods) {
                if (modHasResource(modId, requiredResource)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                LOGGER.debug("Skipping {} because target class resource {} is absent in installed version", mixinClassName, requiredResource);
                return false;
            }
        }

        return true;
    }

    /**
     * Extracts required mod IDs from package segments between {@code .compat.} and the simple class name.
     * Example: {@code ...mixin.client.compat.ftblibrary.ftbquests.QuestScreenMixin} -> {@code ["ftblibrary", "ftbquests"]}.
     */
    public static List<String> compatModIds(String mixinClassName) {
        int at = mixinClassName.indexOf(".compat.");
        if (at < 0) return List.of();
        String rest = mixinClassName.substring(at + ".compat.".length());
        int lastDot = rest.lastIndexOf('.');
        return lastDot < 0 ? List.of() : List.of(rest.substring(0, lastDot).split("\\."));
    }

    private static boolean isModLoaded(String modId) {
        return LoadingModList.get().getModFileById(modId) != null;
    }

    private static boolean hasRunecraftCoreResource(String resourcePath) {
        if ("true".equalsIgnoreCase(System.getProperty("legendarygui.ignoreLegacyRunecraftCore"))) {
            return false;
        }
        return modHasResource("runecraftcore", resourcePath);
    }

    private static boolean modHasResource(String modId, String resourcePath) {
        try {
            ModFileInfo fileInfo = LoadingModList.get().getModFileById(modId);
            if (fileInfo == null) return false;
            return Files.exists(fileInfo.getFile().findResource(resourcePath));
        } catch (Exception ignored) {
            return false;
        }
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}

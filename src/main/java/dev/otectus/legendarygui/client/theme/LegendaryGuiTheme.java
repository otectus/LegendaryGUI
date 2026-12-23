package dev.otectus.legendarygui.client.theme;

import com.mojang.blaze3d.platform.NativeImage;
import dev.otectus.legendarygui.LegendaryGui;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.io.InputStream;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Resolves whether the active GUI presentation uses dark chiseled stone styling or clean vanilla
 * container chrome.
 *
 * <p>In {@link LegendaryGuiConfig.ThemeMode#AUTO}, samples the active
 * {@code minecraft:textures/gui/demo_background.png} interior face luminance on resource reload so
 * Stoneborn, Runecraft Textures, and any dark GUI resource pack automatically receive matching dark
 * chrome with zero dependency on external mods or hardcoded pack filenames.
 */
public final class LegendaryGuiTheme {
    private static final ResourceLocation DEMO_BACKGROUND =
            new ResourceLocation("minecraft", "textures/gui/demo_background.png");
    private static final double DARK_LUMINANCE_THRESHOLD = 0.45D;

    private static volatile boolean autoDetectedDark = false;

    private LegendaryGuiTheme() {}

    public static boolean isDarkStone() {
        return switch (LegendaryGuiConfig.themeMode()) {
            case DARK_STONE -> true;
            case VANILLA -> false;
            case AUTO -> autoDetectedDark;
        };
    }

    /** Pure luminance helper (BT.601 relative luminance in [0, 1]) for unit testing and reload detection. */
    public static double relativeLuminance(int r, int g, int b) {
        return (0.299D * r + 0.587D * g + 0.114D * b) / 255.0D;
    }

    public static boolean isDarkLuminance(double luminance) {
        return luminance < DARK_LUMINANCE_THRESHOLD;
    }

    public static void updateFromResources(ResourceManager resources) {
        boolean dark = detectDarkFromDemoBackground(resources);
        autoDetectedDark = dark;
        LegendaryGui.LOGGER.info(
                "Legendary GUI theme auto-detection: {} (configured mode={})",
                dark ? "DARK_STONE" : "VANILLA",
                LegendaryGuiConfig.themeMode());
    }

    private static boolean detectDarkFromDemoBackground(ResourceManager resources) {
        Optional<Resource> opt = resources.getResource(DEMO_BACKGROUND);
        if (opt.isEmpty()) {
            return false;
        }
        try (InputStream in = opt.get().open(); NativeImage image = NativeImage.read(in)) {
            int w = image.getWidth();
            int h = image.getHeight();
            if (w < 64 || h < 64) {
                return false;
            }
            // Sample a 5x5 grid across the flat interior panel region of demo_background.png (248x166 area).
            double lumSum = 0.0D;
            int samples = 0;
            int minX = Math.min(w - 1, Math.max(16, w / 6));
            int maxX = Math.min(w - 1, Math.max(minX + 1, (w * 2) / 3));
            int minY = Math.min(h - 1, Math.max(16, h / 6));
            int maxY = Math.min(h - 1, Math.max(minY + 1, h / 2));

            for (int sy = 0; sy < 5; sy++) {
                int y = minY + (maxY - minY) * sy / 4;
                for (int sx = 0; sx < 5; sx++) {
                    int x = minX + (maxX - minX) * sx / 4;
                    int abgr = image.getPixelRGBA(x, y);
                    int alpha = (abgr >>> 24) & 0xFF;
                    if (alpha < 128) continue;
                    int r = abgr & 0xFF;
                    int g = (abgr >>> 8) & 0xFF;
                    int b = (abgr >>> 16) & 0xFF;
                    lumSum += relativeLuminance(r, g, b);
                    samples++;
                }
            }
            if (samples == 0) {
                return false;
            }
            double avgLum = lumSum / samples;
            return isDarkLuminance(avgLum);
        } catch (Exception e) {
            LegendaryGui.LOGGER.debug("Could not sample demo_background.png luminance: {}", e.getMessage());
            return false;
        }
    }
}

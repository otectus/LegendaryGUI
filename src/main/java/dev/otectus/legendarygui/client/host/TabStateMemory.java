package dev.otectus.legendarygui.client.host;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Central registry of session-scoped UI state reset callbacks invoked when the player disconnects
 * from a world/server so stale search queries, camera caches, or tab selections never leak across
 * worlds.
 */
public final class TabStateMemory {
    private static final List<Runnable> RESET_HOOKS = new CopyOnWriteArrayList<>();

    private TabStateMemory() {}

    public static void registerResetHook(Runnable hook) {
        if (hook != null) {
            RESET_HOOKS.add(hook);
        }
    }

    public static void clearAll() {
        for (Runnable hook : RESET_HOOKS) {
            try {
                hook.run();
            } catch (Throwable ignored) {
            }
        }
    }
}

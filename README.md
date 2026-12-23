# Legendary GUI

**Version:** `0.1.0`  
**Loader / Platform:** Minecraft `1.20.1` · Forge `47.3.10+` · Java `17`  
**License:** [MIT](LICENSE)  
**Sole Mandatory Mod Dependency:** **Legendary Tabs** (`1.20.1-2.0+`, verified on `1.20.1-2.1` and `1.20.1-2.2`)

Legendary GUI is a standalone client-side companion mod for **Legendary Tabs** that transforms your inventory and every Legendary Tabs integration into a single, seamless, uninterrupted interface — with zero runtime dependency on Runecraft Core or any optional mod.

---

## Key Features

### 1. Unified Inventory & Tab Experience
- **Persistent, Aligned Tab Strip:** Keeps Legendary Tabs anchored cleanly above every supported screen across window resizes, Recipe Book shifts, dynamic GUI scales (`2` / `3` / `4`), and ultra-tall containers.
- **Zero Keybind Collisions:** Opens tabs directly through each mod's native client/packet API instead of fragile simulated keypresses — eliminating default hotkey clashes (`M` Map Atlases vs. Xaero's World Map, `K` Epic Fight vs. Pufferfish's Skills, `N` Epic Fight Skill Tree vs. JourneyMap Waypoints, `B` Backpacked vs. Sophisticated Backpacks vs. Traveler's Backpack, and `H` Legendary Survival Overhaul while another screen is open).
- **Smart Active-Tab Auto-Paging:** Automatically scrolls the paginated tab bar to keep the currently active tab visible and highlighted even when 17+ tabs are installed on a narrow 176px inventory container.
- **Third-Party Tab Fan-Out:** Mirrors custom datapack and addon tabs present on `InventoryScreen` (e.g., Runic Skills, Sophisticated Tab) onto every unified screen.
- **Unified Keyboard Navigation:** Pressing the Inventory key (default `E`) on non-container unified tabs returns directly to the Inventory (configurable to `RETURN_TO_INVENTORY`, `CLOSE_SCREEN`, or `PASS_THROUGH`), automatically ignored whenever a search field, chat box, or text widget is focused.
- **Adaptive Visual Theme (`AUTO` / `VANILLA` / `DARK_STONE`):** Automatically detects dark GUI resource packs (such as Stoneborn or Runecraft Textures) by sampling `minecraft:textures/gui/demo_background.png` luminance on resource reload — delivering crisp Vanilla beveled frames on light packs and chiseled Dark Stone & brass frames on dark packs with zero hardcoded pack checks.

### 2. Enhanced Advancements Rework (Standalone)
- Split-pane windowed Advancements GUI (`324×208` responsive compact frame) with persistent top Legendary Tabs.
- Live search (`/` shortcut, Enter to jump to match, Escape to blur search without closing), category match counters (`+N`), status filtering (`All` / `Incomplete` / `Completed`), collapsible sidebar, smooth cursor-anchored scroll zoom (`Space` to reset/recenter), and detailed hover cards.
- Full vanilla, modded, and Patchouli (`GuiAdvancementsExt`) advancement support with localized strings and session state cleared cleanly on world logout.

### 3. Enhanced FTB Quests Rework (Optional)
- Compact windowed FTB Quests frame matching Advancements and FTB Teams (`324×208` — zero window resize jump when switching between them).
- Smooth cursor-anchored zoom, slide-out chapter drawer, unified dark/vanilla FTB Library theme chrome, centered `ViewQuestPanel` modals, and full support for chapters, dependencies, rewards, editing mode, and `TextBox` focus detection.

### 4. Comprehensive Coverage for Every Legendary Tabs Integration
Supports all **22 integrations** covered by Legendary Tabs (21 verified live at runtime; discontinued 1.16/1.18 `rereskillable` supported via guarded reflection). See [COMPATIBILITY_MATRIX.md](COMPATIBILITY_MATRIX.md) for full details.

---

## Installation

1. Install **Minecraft 1.20.1** with **Forge 47.3.10+** (verified on `47.4.10`, `47.4.23`, and `47.4.29`).
2. Install **Legendary Tabs** (`1.20.1-2.1` or `1.20.1-2.2`).
3. Drop `legendarygui-0.1.0.jar` into your `mods/` folder.
4. Client-only mod: safe to leave installed on dedicated servers (automatically skips all client hooks and client mixins on dedicated servers).

> **Upgrading from Runecraft Core?** See [RUNECRAFTCORE_MIGRATION.md](RUNECRAFTCORE_MIGRATION.md) for the exact legacy Advancements/FTB Quests mixins and files to remove. Even before removing them, Legendary GUI automatically yields colliding Advancements/FTB Quests mixins with a startup warning to prevent crashes.

---

## Configuration

Client configuration is written to `config/legendarygui-client.toml`.

### `[general]`
| Key | Default | Description |
| :--- | :--- | :--- |
| `themeMode` | `AUTO` | `AUTO` (samples `demo_background.png`), `VANILLA`, or `DARK_STONE`. |
| `inventoryKeyBehavior` | `RETURN_TO_INVENTORY` | `RETURN_TO_INVENTORY`, `CLOSE_SCREEN`, or `PASS_THROUGH` when pressing the Inventory key on non-container tabs. |
| `enforceTabClearance` | `true` | Ensures top tabs always have vertical clearance above supported screens. |
| `dockTabsOnUltraTallContainers` | `true` | Clamps/docks tabs cleanly at `y=0` instead of hiding them when a container leaves `< 22px` above it. |
| `fanOutThirdPartyTabs` | `true` | Mirrors all `InventoryScreen` tabs (including datapack/addon tabs) onto every unified screen. |
| `suppressRedundantModButtons` | `true` | Hides duplicate inventory-screen buttons added by mods that already have an active Legendary Tab (e.g. Reskillable Reimagined, Diet). |
| `preserveSessionState` | `true` | Preserves lightweight navigation state (category, search, scroll, camera, subpage) across tab switches within the same world session. |

### `[integrations]`
Every integration has an independent boolean toggle (all default `true`):
`advancements`, `ftbQuests`, `ftbTeams`, `puffishSkills`, `passiveSkillTree`, `epicSkills`, `epicFight`, `journeyMap`, `xaeroWorldMap`, `mapAtlases`, `jobsPlus`, `diet`, `reskillableReimagined`, `rereskillable`, `bodyHealth`, `backpacked`, `sophisticatedBackpacks`, `travelersBackpack`, `quarkOddities`, `inventoryFamily`.

---

## Building from Source

Requires **Java 17** and internet access on first build (to fetch ForgeGradle / CurseMaven / Modrinth Maven compileOnly dependencies).

```bash
./gradlew build
```

The release JAR is emitted at `build/libs/legendarygui-0.1.0.jar`, and JUnit 5 unit tests run automatically during `build`.

---

## Documentation

- [COMPATIBILITY_MATRIX.md](COMPATIBILITY_MATRIX.md) — Complete 22-integration matrix, tested versions, strategies, and verification status.
- [CHANGELOG.md](CHANGELOG.md) — `0.1.0` release notes and resolved defects.
- [RUNECRAFTCORE_MIGRATION.md](RUNECRAFTCORE_MIGRATION.md) — Exact cleanup checklist for migrating `RunecraftCore`.

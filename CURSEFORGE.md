# Legendary GUI

Legendary GUI is a client-side companion mod for **Legendary Tabs** that unifies your inventory, Advancements, FTB Quests, maps, skill trees, backpacks, and character menus into one cohesive, uninterrupted interface.

Instead of jumping between disconnected fullscreen menus, losing your tabs, or fighting overlapping buttons and keybind conflicts, switching tabs feels like flipping between sections of a single well-designed menu.

Only **Legendary Tabs** is required. Every other supported mod is completely optional and activates automatically when installed.

---

## Key Features

### One Seamless Inventory Experience
- **Persistent Tab Navigation:** Keeps your Legendary Tabs bar visible, aligned, and interactive across every supported screen, even when resizing the window, opening the Recipe Book, or changing GUI scale.
- **Smart Tab Placement:** Adapts cleanly to each mod's artwork and size instead of letting tabs float in mid-air or cover your items. Illustrated books and binders tuck tabs cleanly behind their covers and spiral rings, pagination arrows stay neatly inside panel borders, and ultra-tall backpacks dock tabs onto a flush vertical side rail at tighter screen resolutions so titles, armor slots, and item rows are never blocked.
- **No More Keybind Conflicts:** Opens supported screens directly rather than simulating key presses. Default hotkey overlaps (such as M, K, N, B, or H shared across maps, skills, and backpacks) no longer open the wrong menu, and tabs keep working even if you unbind those hotkeys.
- **Smart Active-Tab Paging:** Automatically scrolls paginated tab bars so whichever screen you currently have open stays visible and highlighted, even in large modpacks with 15+ tabs.
- **Custom & Addon Tab Support:** Automatically carries custom datapack tabs and third-party addon tabs (such as Runic Skills or Sophisticated Tab) from your Inventory across every unified screen.
- **Intuitive Keyboard Navigation:** Press your Inventory key (default E) on non-inventory tabs to jump straight back to your Inventory. Automatically disabled while typing in search bars, chat, or text fields.
- **Session Memory:** Remembers lightweight navigation state (such as open category, search filter, scroll position, or subpage) while switching tabs, and resets cleanly when you leave a world.

### Automatic Light & Dark Styling
- **Matches Your Resource Pack:** Automatically detects whether you are using a standard light Vanilla UI or a dark GUI pack (such as Stoneborn or Runecraft Textures) and styles all unified frames, windows, and side tabs to match.
- **Configurable Override:** Leave theme detection on Auto, or lock it to Vanilla or Dark Stone anytime in the config.

### Overhauled Advancements Menu (Works Standalone)
- Replaces the default Advancements screen with a clean, compact split-pane window with persistent top tabs.
- **Built-in Live Search:** Press / to search advancements by title or description, press Enter to jump directly to matches, and press Esc to clear search focus without closing the menu.
- **Filters & Progress Tracking:** Filter between All, Incomplete, and Completed advancements, view completion counts and live search match badges per category, and collapse the sidebar for extra viewing space.
- **Smooth Zoom & Pan:** Scroll to zoom smoothly toward your cursor, drag to pan, and press Space to recenter.
- Works independently of FTB Quests and supports vanilla advancements, modded advancement trees, and Patchouli.

### Overhauled FTB Quests Menu (Optional)
- Reframes FTB Quests into a compact, inventory-matched window with the exact same dimensions as Advancements and FTB Teams, eliminating jarring window jumps when switching between them.
- Features smooth cursor-anchored zoom, a slide-out chapter drawer, centered quest detail modals, and theme-matched framing while keeping full support for chapters, dependencies, tasks, rewards, teams, and quest editing.

---

## Supported Mod Integrations

Every integration below is **optional**, loads safely only when that mod is present, and can be toggled individually in the config.

### Inventory & Equipment
- **Vanilla Inventory** (live alignment with Recipe Book open/close)
- **Curios API** (aligned across Curios slot drawer open/close)
- **Cosmetic Armor Reworked**

### Quests, Teams & Advancements
- **Vanilla, Modded & Patchouli Advancements** (standalone split-pane overhaul)
- **FTB Quests** (compact windowed overhaul with smooth zoom and chapter drawer)
- **FTB Teams** (unified window matching Advancements and FTB Quests, widened sidebar so party buttons never clip, works even without FTB Quests)

### World Maps & Atlases
- **JourneyMap** (framed windowed map with organized toolbars and a one-click Fullscreen toggle)
- **Xaero's World Map** (framed windowed map with neatly arranged side controls, coordinate display, and a one-click Fullscreen toggle)
- **Map Atlases** (tabs tuck cleanly behind the leather atlas cover and metallic binder rings at full brightness; automatically hides tabs on lecterns and pin-only views)

### Skills, Jobs & Progression
- **Pufferfish's Skills** (unified windowed frame with clean inner category spacing)
- **Passive Skill Tree** (unified frame with scissored background and a fix that stops server stat updates from clearing your tabs)
- **Epic Fight: Skill Tree** (unified windowed tree view)
- **Epic Fight Skill Editor** (exact alignment, scroll-arrow clearance, and seamless border tuck at tight resolutions)
- **Jobs+** (tabs tucked cleanly behind the book cover and torn parchment edges with zero air gap)
- **Reskillable Reimagined** (aligned frame, preserves Skills/Perks subpage, prevents top-button overlap, and optionally hides its duplicate side tab)
- **Rereskillable** (guarded compatibility for legacy/ported builds)

### Survival & Nutrition
- **Legendary Survival Overhaul** (aligned Body Health screen with tutorial drawer preserved and direct opening from any active tab)
- **Diet** (dynamically sizes to your active food groups, crisp theme-matched frame, and optionally hides its duplicate inventory button)

### Backpacks
- **Backpacked (2.x & 3.x)** (anchors cleanly to the centered title plate on roomy screens and docks a vertical side tab rail against the lower inventory on tighter resolutions)
- **Sophisticated Backpacks** (works with or without Curios, docks a clean side tab rail below the Settings button on tall backpacks at tight resolutions, and yields automatically when Sophisticated Tab is installed)
- **Traveler's Backpack** (works with or without Curios, tracks wide/scrollable/tank layouts, and automatically hides tabs on placed backpacks)
- **Quark Oddities Backpack** (tracks Recipe Book shifts and switches to a clean right-edge tab rail on tighter screens so your Helmet slot and player model stay clear)

---

## Requirements & Installation

- **Minecraft:** 1.20.1
- **Mod Loader:** Forge 47.3.10 or newer
- **Required Dependency:** Legendary Tabs (1.20.1-2.0 or newer; verified on 2.1 and 2.2)

### How to Install
1. Install Minecraft 1.20.1 with Forge 47.3.10+.
2. Install **Legendary Tabs**.
3. Place the **Legendary GUI** jar file into your `mods` folder.

**Client-side mod:** Legendary GUI only needs to be installed on the client. It is completely safe to leave in a server's `mods` folder and will remain inactive on dedicated servers.

**No Curios required:** Curios is completely optional — Legendary GUI will never crash if Curios is not installed.

---

## Configuration

Settings are generated in `config/legendarygui-client.toml`.

### General Options
- **themeMode** (`AUTO`, `VANILLA`, `DARK_STONE`): Choose automatic resource pack detection or force a specific frame style.
- **inventoryKeyBehavior** (`RETURN_TO_INVENTORY`, `CLOSE_SCREEN`, `PASS_THROUGH`): Controls what pressing your Inventory key does on non-container tabs.
- **dockTabsOnUltraTallContainers** (`true` / `false`): Docks tabs onto a flush side rail when a tall container leaves no room above it instead of hiding tabs.
- **fanOutThirdPartyTabs** (`true` / `false`): Mirrors custom datapack and addon tabs from the Inventory onto every unified screen.
- **suppressRedundantModButtons** (`true` / `false`): Hides duplicate inventory buttons from mods that already have an active Legendary Tab (such as Diet and Reskillable Reimagined).
- **preserveSessionState** (`true` / `false`): Keeps lightweight navigation state across tab switches within the same world session.

### Per-Mod Toggles
Every supported integration has its own `true` / `false` toggle under `[integrations]`, letting players and modpack authors enable or disable individual screens without affecting anything else.

---

## Modpacks & License

Legendary GUI is licensed under the **MIT License**. You are welcome to include it in any modpack!

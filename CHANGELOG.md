# Changelog

All notable player-facing changes to **Legendary GUI** are documented in this file.

## [0.1.0] - 2026-12-22

Initial standalone release of **Legendary GUI** for Minecraft `1.20.1` (Forge `47.3.10+`, Java `17`) with **Legendary Tabs** (`1.20.1-2.0+`) as the sole mandatory mod dependency.

### Highlights
- Extracted, refactored, and enhanced the **Advancements** and **FTB Quests** GUI reworks from Runecraft Core with zero runtime dependency on Runecraft Core.
- Unified **all 22 Legendary Tabs integrations** into a cohesive inventory experience with persistent top tabs, adaptive Vanilla / Dark Stone chrome, and direct conflict-free tab opening.
- Added safe conditional classloading, client-only Mixin gating, dedicated-server safety, and per-integration client config toggles (`config/legendarygui-client.toml`).

### Unified Inventory & Navigation
- **Adaptive Theme Engine (`themeMode = AUTO | VANILLA | DARK_STONE`):** Samples the active `minecraft:textures/gui/demo_background.png` interior luminance on resource reload so both Vanilla and dark GUI packs (e.g. Stoneborn, Runecraft Textures) automatically receive matching beveled container chrome.
- **Seamless 3-Mode Tab Attachment (`TOP_OVERLAY`, `TOP_BEHIND`, `RIGHT_DOCK`):** Continuously synchronizes Legendary Tabs placement with live screen geometry (window resizes, Recipe Book shifts, dynamic scales), tucks tabs behind illustrated book/atlas covers and tight borders where top art protrudes, reserves exact width for the pagination arrow (`NextTabsButton`) so `>` never overhangs past panel borders, and docks ultra-tall containers (`guiTop < 22`) into a flush theme-matched vertical right-edge tab rail (`dockTabsOnUltraTallContainers`) instead of overlapping titles, armor slots, or inventory rows.
- **Smart Active-Tab Auto-Paging:** Automatically pages the tab bar when a screen is too narrow to show all installed tabs simultaneously, ensuring the currently active tab is visible and highlighted upon opening.
- **Third-Party Tab Fan-Out:** Mirrors custom datapack and addon tabs present on `InventoryScreen` (such as Runic Skills and Sophisticated Tab) across every unified screen (`fanOutThirdPartyTabs`).
- **Unified Inventory Key Navigation:** Pressing the Inventory key (default `E`) on non-container unified tabs switches directly back to `InventoryScreen` (`inventoryKeyBehavior`), safely suppressed while any search field, chat box, or text box has focus.
- **Session State Hygiene:** Preserves lightweight navigation state across tab switches within the same world session (`preserveSessionState`) and clears it cleanly on world disconnect.

### Advancements & FTB Quests (Extracted & Enhanced)
- **Advancements Rework (Standalone):** Split-pane `324×208` responsive windowed GUI with live search (`/` shortcut, Enter jump, Escape blur), category progress/match badges, status filters, collapsible sidebar, smooth cursor-anchored zoom, localized UI strings (`assets/legendarygui/lang/en_us.json`), and Patchouli `GuiAdvancementsExt` compatibility. Works independently of FTB Quests.
- **FTB Quests Rework (Optional):** Compact `324×208` windowed quest canvas matching Advancements and FTB Teams, smooth cursor-anchored zoom, slide-out chapter drawer, themed FTB Library chrome, centered `ViewQuestPanel` modals, and recursive FTB Library `TextBox` focus detection.
- **Legacy RunecraftCore Coexistence:** Detects un-migrated legacy `RunecraftCore` Advancements / FTB Quests mixins in `LegendaryGuiMixinPlugin` and yields gracefully with a startup warning instead of crashing with duplicate injections.

### Full Integration Coverage & Resolved Upstream Defects
- **Eliminated Default Keybind Collisions Across Tab Switches:** Implemented direct client/packet tab opening for `JourneyMap`, `Xaero's World Map`, `Map Atlases`, `Epic Fight`, `Epic Fight: Skill Tree`, `Pufferfish's Skills`, `Legendary Survival Overhaul`, `Backpacked 2.x/3.x`, `Sophisticated Backpacks`, `Traveler's Backpack`, and `FTB Quests` — resolving multi-mod conflicts (`M`, `K`, `N`, `B`, `H`) and allowing tabs to work even when mod hotkeys are unbound.
- **Curios-Free Stability:** Avoided mixing into Legendary Tabs' `DataDrivenTabBase` (which references optional Curios classes in bytecode) by hooking `TabButton` and `TabsMenu` cleanly — preventing `ClassNotFoundException` crashes when Curios is absent.
- **JourneyMap 6 (`Fullscreen`):** Framed in a centered `wideWindow` container with GL scissor, toolbar reflow inside the well, one-click Windowed / Fullscreen toggle, high-Z tab elevation (`zBoost=1050`), and cleared `mc.screen` before invoking `UIManager#getOrOpenFullscreenMap()` (fixes opening JourneyMap 6 from other screens and on Legendary Tabs 2.1).
- **Xaero's World Map (`GuiMap`):** Framed in a centered `wideWindow` container with post-FBO physical-pixel GL scissor, automatic edge-button reflow with 2-column overflow wrap and generic sweep for extra buttons (including the map switcher `≡`), coordinate pill, one-click Windowed / Fullscreen toggle, and high-Z tab elevation above Xaero's Z=973 UI pass.
- **Map Atlases (`AtlasOverviewScreen`):** Live `bigTexture` + `globalScale` bounds, behind-atlas tab attachment (`TOP_BEHIND`) tucked underneath the leather cover and 3 silver spiral binder rings with early backdrop + depth clear so tabs stay at full brightness, lectern/pin-only suppression, and pin-naming text focus guard.
- **FTB Teams (`MyTeamScreen` & `CreatePartyScreen`):** Unified `324×208` container frame (matching Advancements and FTB Quests with zero resize jump), widened member/invite sidebar so `"Create a Party"` never clips, and independent operation without FTB Quests.
- **Pufferfish's Skills (`SkillsScreen`):** Unified `wideWindow` frame with recessed well, inner category bar clearance, and theme-matched chrome.
- **Passive Skill Tree (`SkillTreeSelectionScreen` & `SkillTreeScreen`):** Unified framing with scissored parallax starfield; fixed `SkillTreeScreen#onStatsUpdated()` calling raw `init()` / `clearWidgets()` which previously wiped Legendary Tabs one tick after opening.
- **Epic Fight: Skill Tree (`SkillTreeScreen`):** Unified `wideWindow` frame with scissored tree canvas, background-mode tab suppression, and clean zoom controls.
- **Epic Fight Skill Editor (`SkillEditScreen`):** Exact `208×200` tab alignment, automatic `TOP_BEHIND` tuck behind the top black panel border when tight viewport heights leave `18..21px` clearance (e.g. `1280×720` scale `3`), and scroll-arrow offset so top scroll arrows never collide with Legendary Tabs.
- **Jobs+ (`JobsScreen`):** Behind-book tab attachment (`TOP_BEHIND`, inset inside the leather cover and tucked behind the torn parchment page tips) with zero floating air gap, version-gated mixin support, and in-bounds pagination.
- **Diet (`DietScreen`):** Dynamic height matching live food-group count, crisp 9-slice themed chrome, and optional suppression of Diet's duplicate inventory button.
- **Reskillable Reimagined (`SkillScreen`):** Unified tab alignment, Skills/Perks subpage preservation, top-button collision fix, and optional suppression of Reskillable's duplicate inventory side tab.
- **Legendary Survival Overhaul (`BodyHealthScreen`):** Aligned `176×183` bounds, preserved right-side tutorial drawer, and direct `ClientHooks.openBodyHealthScreen` opening from any active tab.
- **Backpacks & Inventory Family:** Live `AbstractContainerScreen` bounds for `InventoryScreen`, `CuriosScreenV2`, `GuiCosArmorInventory`, `Quark Oddities` (`BackpackInventoryScreen`, automatic `RIGHT_DOCK` rail at tight viewports so Helmet slot and player portrait stay unobstructed), `Backpacked` (`2.x` & `3.x`, anchored cleanly to Backpacked 3's centered title plate at spacious heights and `RIGHT_DOCK` flush on the lower Inventory panel at tight heights), `Sophisticated Backpacks` (Curios-worn detection, automatic yield to `sophisticatedtab`, and `RIGHT_DOCK` rail below the Settings gear on ultra-tall backpacks at tight heights), and `Traveler's Backpack` (non-Curios native wearable detection and placed-block suppression).
- **Rereskillable (`rereskillable`):** Guarded reflection integration for legacy/ported `SkillScreen` (static-only verification; no public Minecraft 1.20.1 Forge JAR exists for the discontinued original mod).

# Migrating Runecraft Core to Legendary GUI 0.1.0

Legendary GUI 0.1.0 extracts, generalizes, and supersedes the Advancements and FTB Quests GUI reworks previously embedded in **Runecraft Core**. This guide lists the exact files, mixins, hooks, tests, and datapack overrides to remove or update in `RunecraftCore` so there is zero duplicate functionality or mixin conflict.

> **Coexistence safety:** Even before `RunecraftCore` is migrated, `LegendaryGuiMixinPlugin` detects legacy `com/runecraftcore/mixin/client/advancements/AdvancementsScreenMixin.class` and `com/runecraftcore/mixin/client/compat/ftblibrary/ftbquests/QuestScreenMixin.class` in the `runecraftcore` mod JAR and yields Legendary GUI's corresponding mixins with a startup warning so existing modpacks will not crash with duplicate injections. Removing the legacy files below hands full ownership to Legendary GUI.

---

## 1. Remove Legacy Client Mixin Entries from `runecraftcore.mixins.json`

In `src/main/resources/runecraftcore.mixins.json`, remove these **13 entries** from the `"client"` array:

### Advancements (3 mixins)
- `client.advancements.AdvancementTabAccessor`
- `client.advancements.AdvancementWidgetAccessor`
- `client.advancements.AdvancementsScreenMixin`

### FTB Quests GUI (10 mixins)
- `client.compat.ftblibrary.ftbquests.BaseScreenQuestModalMixin`
- `client.compat.ftblibrary.ftbquests.ChapterPanelMixin`
- `client.compat.ftblibrary.ftbquests.FTBQuestsThemeMixin`
- `client.compat.ftblibrary.ftbquests.OtherButtonsPanelBottomMixin`
- `client.compat.ftblibrary.ftbquests.OtherButtonsPanelMixin`
- `client.compat.ftblibrary.ftbquests.OtherButtonsPanelTopMixin`
- `client.compat.ftblibrary.ftbquests.QuestPanelMixin`
- `client.compat.ftblibrary.ftbquests.QuestScreenMixin`
- `client.compat.ftblibrary.ftbquests.TabButtonSideRailMixin`
- `client.compat.ftblibrary.ftbquests.ViewQuestPanelMixin`

> **Keep server/gameplay FTB Quests mixins in `RunecraftCore`!** Do **not** remove `compat.ftbquests.AdvancementTaskAccessor`, `compat.ftbquests.StageTaskAccessor`, `compat.ftbquests.TeamDataIdentityGuardMixin`, or `compat.numismaticoverhaul.ftbquests.FtbQuestsPurseSummaryMixin` — those are Runecraft gameplay/economy mechanics unrelated to GUI presentation.

---

## 2. Delete Extracted Java Classes

Delete these **18 Java source files** (13 mixin classes + 5 Advancements controller/chrome files + 2 FTB Quests zoom accessor interfaces):

### Advancements Package (5 files)
- `src/main/java/com/runecraftcore/client/advancements/AdvancementsScreenAccess.java`
- `src/main/java/com/runecraftcore/client/advancements/AdvancementsScreenController.java`
- `src/main/java/com/runecraftcore/client/advancements/AdvancementsScreenEvents.java`
- `src/main/java/com/runecraftcore/client/advancements/StonebornAdvancementsChrome.java`
- `src/main/java/com/runecraftcore/client/advancements/StonebornAdvancementsLayout.java`

### Advancements Mixins (3 files)
- `src/main/java/com/runecraftcore/mixin/client/advancements/AdvancementTabAccessor.java`
- `src/main/java/com/runecraftcore/mixin/client/advancements/AdvancementWidgetAccessor.java`
- `src/main/java/com/runecraftcore/mixin/client/advancements/AdvancementsScreenMixin.java`

### FTB Quests GUI Mixins & Zoom Accessors (12 files)
- `src/main/java/com/runecraftcore/client/QuestPanelZoomAccess.java`
- `src/main/java/com/runecraftcore/client/QuestScreenZoomAccess.java`
- `src/main/java/com/runecraftcore/mixin/client/compat/ftblibrary/ftbquests/BaseScreenQuestModalMixin.java`
- `src/main/java/com/runecraftcore/mixin/client/compat/ftblibrary/ftbquests/ChapterPanelMixin.java`
- `src/main/java/com/runecraftcore/mixin/client/compat/ftblibrary/ftbquests/FTBQuestsThemeMixin.java`
- `src/main/java/com/runecraftcore/mixin/client/compat/ftblibrary/ftbquests/OtherButtonsPanelBottomMixin.java`
- `src/main/java/com/runecraftcore/mixin/client/compat/ftblibrary/ftbquests/OtherButtonsPanelMixin.java`
- `src/main/java/com/runecraftcore/mixin/client/compat/ftblibrary/ftbquests/OtherButtonsPanelTopMixin.java`
- `src/main/java/com/runecraftcore/mixin/client/compat/ftblibrary/ftbquests/QuestPanelMixin.java`
- `src/main/java/com/runecraftcore/mixin/client/compat/ftblibrary/ftbquests/QuestScreenMixin.java`
- `src/main/java/com/runecraftcore/mixin/client/compat/ftblibrary/ftbquests/TabButtonSideRailMixin.java`
- `src/main/java/com/runecraftcore/mixin/client/compat/ftblibrary/ftbquests/ViewQuestPanelMixin.java`

---

## 3. Remove Client Event Registration in `RunecraftCoreClient.java`

In `src/main/java/com/runecraftcore/client/RunecraftCoreClient.java`:
- Remove `import com.runecraftcore.client.advancements.AdvancementsScreenEvents;` (line 4).
- Remove `AdvancementsScreenEvents.register();` (line 30).

---

## 4. Handle `StonebornQuestGui.java` Carefully (Shared Non-Quest Callers!)

Do **not** delete `src/main/java/com/runecraftcore/client/StonebornQuestGui.java` blindly without updating three unrelated RunecraftCore screens that reuse its low-level Stoneborn drawing helpers:

| Remaining RunecraftCore Class | Methods Called on `StonebornQuestGui` |
| :--- | :--- |
| `client/compat/morevillagers/ui/AbstractWorkstationScreen.java` | `blitNineSlice256(...)` (lines 505, 508, 527, 537, 544, 812, 813) |
| `client/menu/Stone.java` | `drawOuterSlab(...)` (line 38), `blitNineSlice256(...)` (line 45) |
| `client/dailyrewards/StonebornTrackEditorGui.java` | `drawOuterSlab(...)` (line 92), `drawOutline(...)` (lines 117, 122, 164, 182), `drawBevel(...)` (lines 151, 183, 193), `drawCornerTicks(...)` (line 184) |

**Recommended clean-up:** Rename or trim `StonebornQuestGui.java` into a small `StonebornChromePrimitives.java` retaining only those five drawing methods (`blitNineSlice256`, `drawOuterSlab`, `drawOutline`, `drawBevel`, `drawCornerTicks`), and delete all FTB Quests layout/zoom math, drawer/modal/button chrome helpers, and quest palette constants now owned by Legendary GUI.

---

## 5. Remove Migrated Unit Tests

Once the legacy classes are removed from `RunecraftCore`, remove the superseded unit tests (now covered by Legendary GUI's `AdvancementsLayoutTest` and `QuestGuiLayoutTest`):

- `src/test/java/com/runecraftcore/client/advancements/StonebornAdvancementsLayoutTest.java`
- `src/test/java/com/runecraftcore/client/StonebornQuestGuiTest.java`

> Keep `src/test/java/com/runecraftcore/client/compat/quests/QuestScreenObserverTest.java` — `QuestScreenObserver` tracks Runecraft's quest telemetry/hooks and continues to work with Legendary GUI's `QuestScreen`.

---

## 6. Builtin Pack `lutum` Legendary Tabs Overrides

In `src/main/resources/builtin_packs/lutum/data/legendarytabs/tabs/`:

- **`advancements.json`** and **`ftb_quests.json`**: Both window-size formulas (`max(236, min(324, screen_width - 40))`, `max(156, min(208, screen_height - 56))`) and `GuiAdvancementsExt` sizing are now computed live by Legendary GUI's `UnifiedTabCoordinator`. These two JSON overrides can be safely removed unless you want custom icons or tab priority order.
- **`body_damage.json`**, **`ftb_teams.json`**, **`journey_map.json`**, **`map_atlases.json`**, **`xaeros_map.json`**: Keep these only if Runecraft RPG intentionally disables those tabs (`"enabled": false`) as pack curation; otherwise delete them so players get the unified tabs out of the box.

---

## 7. Runecraft RPG Pack Packaging

1. Add `legendarygui-0.1.0.jar` to `mods/` alongside `legendarytabs-1.20.1-2.1.jar` (or `2.2.jar`).
2. Theme auto-detection (`themeMode = AUTO` in `config/legendarygui-client.toml`) automatically detects `STONEBORN` and `Runecraft_Textures.zip` via `minecraft:textures/gui/demo_background.png` luminance and activates Dark Stone chrome without extra configuration.
3. `sophisticatedtab` coexistence is automatic: Legendary GUI detects `sophisticatedtab` and yields `sophisticated_backpacks` while fanning out custom pack tabs (such as `runicskills`) across all unified screens.

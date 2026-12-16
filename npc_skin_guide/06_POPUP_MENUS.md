# All menus as pop-up windows, as good as the Shinso skill

The owner's order: **every menu of the mod becomes a pop-up window like the Shinso skill's**, instead of parts sitting on the screen. **Only the relic ones stay at the bottom, finely tuned.** Do not use the Forge GUI connector: it costs him credits. Everything here is drawn by code.

Picture: `images/saiyan_system_menu.png`. The font in that picture is a stand-in, so letters look oddly spaced. In the game it is the normal Minecraft font.

## 1. Why the Shinso window is the good one

- It is ONE window, 340 x 262, in the middle, scaled down when the screen is small. Nothing stays on the screen when it is closed.
- It has its own world: dark glass, a breathing cyan edge, a slowly turning rune ring, a faint angel, lines that type themselves when it starts.
- The server decides. A press goes to `SystemService.press`, the server sends `SystemNet.View`, the client only shows it. A click sends `SystemNet.Req(kind, arg)`, and the server checks it again (at most one every 5 ticks).
- If the window is open when a new view arrives, it updates in place.
- Tabs, hover, locked/open/owned states, and a comment line from the System Lady.

## 2. The same thing as a part you can reuse

| File in `menu_system/src/main/java/com/newuniverse/nusmp/` | What it does |
|---|---|
| `client/ui/system/SystemPanel` | The look: ring, glass, edge, boot lines, tabs, lists, bars, buttons, tips, comment line. No Minecraft classes |
| `client/ui/system/SystemWindow` | Puts any panel on the screen. Does not pause the game. Esc or the same key closes it |
| `client/ui/system/UiInk` | The five things a panel can draw with |
| `saiyan/system/SaiyanView`, `SaiyanSystemNet` | Example: the data and the two packets |
| `client/saiyan/SaiyanSystemPanel` | Example: a complete menu in about 60 lines |
| test: `client/ui/system/PanelPreview` | Draws every page into a PNG **without Minecraft**, checks that no text leaves the window and that clicks and keys work |

A new menu:

1. `record XView(...)`: everything it shows. Filled by the server.
2. Two packets, like `SaiyanSystemNet`. Strings and lists have limits. Register both next to the old ones.
3. `class XPanel extends SystemPanel`: `title`, `tabs`, `comment`, `page`.
4. Open: `mc.setScreen(new SystemWindow("X", panel, UiTheme.motion(), key))`. Update: `panel.update(view)` if it is open.
5. Server: `onReq(player, what, id)` checks the id against the player's own list, the cost, the cooldown, the distance and the time since the last click.
6. Put the texts into `en_us.json` and pass translated strings into the panel. The example has plain English to stay short.
7. Add it to `PanelPreview`, look at the picture, then start the game.

Shinso keeps its own `SystemScreen`. It works and it is the model. Do not rewrite it.

**Scale.** The mod has `GuiScale` and `GuiMove`. Shinso's `SystemScreen` is not in `GuiScaleRegistry`: it scales itself. `SystemWindow` does the same, so leave it out of the registry too, or it is scaled twice and clicks land in the wrong place.

**Colours.** One skin for each system; everything else stays the same, so the mod looks like one thing. Suggested: Shinso cyan/gold on navy; Saiyan orange/gold on brown; Devil red on black; Hero blue/white; Greed green/gold; Grimoire gold on dark green; Labyrinth steel/white; Companions pink/violet; Hub teal. Rune ring and art are grey or light pictures in `textures/gui/system/`.

## 3. All 31 screens

The number is the size of the compiled class in KB, a hint at how much work it is. Order = suggested order.

**First: simple windows, rebuild with SystemPanel**

| Screen | KB | Goes to |
|---|---|---|
| Saiyan keys and HUD (no screen today) | - | Saiyan System (example is done) |
| `mega/system/SystemStatsScreen` | 21 | Labyrinth System, tab Stats |
| `mega/system/SystemEditScreen` | 12 | its tab Layout |
| `avatar/AvatarActionScreen` | 10 | Avatar window, tab Actions |
| `attune/MeditationScreen` | 14 | own small window |
| `beastwill/BeastWillConfirmScreen` | 8 | Beast Will window, confirm page |
| `skilltree/shop/ShopScreen` | 25 | Skill Tree window |
| `multiverse/MultiverseStatusScreen` | 28 | Multiverse window, tab Status |
| `multiverse/FourKingdomsScreen` | 19 | Multiverse window, tab Kingdoms |
| `hub/MultiverseHubScreen` | 28 | Multiverse window, start page |
| `heroweapon/WeaponTrackerScreen` | 18 | Hero window, tab Tracker |
| `heroweapon/forms/WeaponBookScreen` | 53 | Hero window, tab Book (largest; move last in this group) |

**Second: books and talks, same frame, own page drawing**

`ui/CodexScreen` 17, `compat/CompatCodexScreen` 20, `engraving/EngravingCodexScreen` 21, `companion/TalkScreen` 11, `companion/gs/GsTalkScreen` 45, `wizard/QuestionnaireScreen` 9, `gacha/GachaScreen` 14, `elite/hub/DungeonMapScreen` 15. They already have a style (`gs/*`, `CodexSkin`). Keep their content and their pictures. Change only frame, opening, tabs and tips.

**Third: windows with item slots. Change the paint, not the container**

`AvatarInventoryScreen` 9, `AvatarBuilderScreen` 33, `SoulForgeScreen` 49, `hub/QuestScreen` 9, `hub/ShopScreen` 13, `GrimoireSlotScreen` 8, `ShishouStomachScreen` 6. They extend `AbstractContainerScreen`. Keep the Menu class, the slot positions and shift-click. Draw the glass in `renderBg`. A mistake here duplicates or eats items, so compare the slots with the old version one by one.

**Relics: they stay.** `relics/forge/ForgeScreen` 16 gets new paint only.

**Tools: leave them.** `GuiSizeScreen`, `GuiMoveScreen`, `gs/GsCrestScreen` are used to set up the screen itself.

## 4. What sits on the screen today

| Layer | What to do |
|---|---|
| `relic_hud` (RelicClient), `djinn_hud` (DjinnClient) | **Stay at the bottom.** Fine tuning: section 5 |
| Boss bars (`CustomBarOverlay`, `ModBossBarOverlay`) | Stay. They belong to the fight |
| `shishou_system_scene`, curse overlay, sky darkening, `mana_zone_ping` | Stay. These are effects, not menus |
| SaiyanClient (form, flight, Ki) | Into the Saiyan window. Short fading Ki line |
| `system_overlay`, `system_floor_card` | Labyrinth window. The floor card shows 4 s on entering a floor |
| `hero_hud` | Hero window. Block and pull feedback stays, next to the crosshair |
| `greed_hud`, DevilClient, BeastWillClient, `lords_hud`, `shishou_hud`, `doubles_stack` | A tab in their window, and a short notice when something changes |
| `hub_quest_tracker` | Hub window. Setting to pin ONE quest |
| LightSceneClient card, `song_meter`, `scale_readout`, `scale_weights` | Only while the ability is in use |
| `gs_notices`, PageUnlockOverlay | Become the one notice system: top right, 3 s, at most 3 at once, never during a boss tell |

If a HUD shows something a player needs in the second he needs it (charge, strain, block, time left), it stays while it happens and then fades. Everything else goes into the window.

## 5. Relic HUD, fine tuning

- Bottom centre above the hotbar, through `HudDock`, so it never covers hearts, food, armour or chat. Same gap (3) and margin (6) as today.
- One row, 18 px slots. Cooldown = dark sweep plus seconds; ready = one short glint. Not in a fight for 5 s: 50% see-through.
- Key name under the slot only for 5 s after joining or changing a relic.
- Grade colour only as a 1 px edge. No glow that never stops.
- Djinn row directly above, same size. Check at GUI scale 1 to 4, with a mount and with a second row of hearts.

## 6. Keys

One key, *Open system*, opens the window the player used last; the left edge of the window lists all the systems he owns. Abilities you need in a fight keep their keys. Old keys stay registered and unbound, so saved settings do not break.

## 7. Rules for every window

- Works with the mouse, and with keys alone: Tab and arrows change tab and row, Enter presses, Esc closes. `SystemPanel` does that already.
- Never colour alone: locked rows also say "locked".
- `UiTheme.motion()` off: no turning, typing, pulse or scan line.
- Never pauses, never hides an incoming attack without a warning: when hit with less than 30% life, the window closes (setting).
- No allocation storm: draw from the last view, ask the server only on opening, on a click, or once a second for running numbers.
- `ui.popupMenus` (on). Off = the old screens and HUDs. Both must work until the owner says the old ones can go.

## 8. Copy this prompt

```
Read 00_START_HERE.md and 06_POPUP_MENUS.md. Look at images/saiyan_system_menu.png.

Turn all menus of my mod into pop-up windows with the quality of my Shinso skill window. Only the relic HUDs stay at the bottom, finely tuned. Do NOT use Forge GUI or any paid picture tool: draw with code.

1. Open the live source first: shishou/system/*, client/shishou/system/SystemScreen, client/ui/** and every class in the tables of section 3 and 4. The list is from 6.34.0: tell me what is new or gone.
2. Add menu_system/ to the mod. Run PanelPreview and show me the picture.
3. Go through section 3 in its order, group by group. After each group: a working build, pictures of every page, and a short list of what moved where.
4. Screens with item slots: keep the Menu class and the slots. Test shift-click, full inventory, closing with an item on the cursor, two players at one block.
5. Then section 4 (screen layers), section 5 (relics), section 6 (keys).
6. ui.popupMenus = false must bring back the old screens. Delete nothing.
7. Tell me honestly what you could not test.
```

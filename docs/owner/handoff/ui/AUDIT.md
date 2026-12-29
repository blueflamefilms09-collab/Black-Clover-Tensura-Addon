# UI audit (stage 1, 7.9.0 code base)

Read from the source; nothing was run in a game. "Use" is an estimate from how a screen is opened (there is no usage data): **A** = always on screen or one key, **B** = opened often during play, **C** = tied to one series, item or NPC, **T** = tool.
Looks: **glass** = the shared `UiPanel`/`UiTheme` blue-black glass with cyan edges (anime theme, `classic` fallback), **own** = its own drawing, **plain** = fills or vanilla widgets, **Forge** = the Forge GUI art.

## Findings that shape the redesign
1. **The skill wheel, the ability windows and the magicule/aura bars are Tensura's, not ours.** The hub's "Skills" node only opens Tensura's `AbilityCategoriesScreen`. A Skills tab in our look is a **new** screen of this mod; Tensura's stays.
2. **The client has no live magicule/aura feed of its own** outside the Djinn case. A HUD with those bars needs either a read of Tensura's synced data (to be checked in CI) or one small self-only packet, and Tensura's own bars would show a second time unless hidden.
3. The F7 hub's ring of eight nodes is described in its own code as "the Ascensions-style hub". The goal says "not like Ascension", so the ring is the first thing to replace.
4. The Forge originals now live in `docs/owner/art/forge_originals/`; the game uses `textures/gui/system/panel/` and `.../hud/` (not `system/forge/`).
5. An earlier redesign study (`docs/gui_redesign/`) proposed a third theme for Codex/Four Kingdoms. This design supersedes its direction for the hub.

## Screens (under `client/` unless noted)
| Screen | Opened by | Use | Look now | Family / order |
|---|---|---|---|---|
| `hub/MultiverseHubScreen` (+ Status, Weapons, Quests, Multiverse, Codex, Settings pages) | F7 | A | glass, ring of nodes | **1** |
| Tensura `AbilityCategoriesScreen` (not ours) | hub Skills node, Tensura key | A | Tensura | **1** (new own tab) |
| `ui/CodexScreen` | hub / books | B | glass book | 1 |
| `ui/codex/WikiBookScreen` | Wiki book | B | vanilla book | 1 |
| `multiverse/MultiverseStatusScreen`, compact panel `MultiverseStatusClient` | key (unbound), Tensura menu | B | glass | 1 |
| `multiverse/FourKingdomsScreen`, `FourKingdomsSlot` | slot in Tensura menu | B | glass + parchment page | 2 Black Clover |
| `grimoire/GrimoireSlotScreen` | grimoire slot | B | glass | 2 |
| `shishou/system/SystemScreen`, `ForgeSystemScreen` | skill | C | Forge | 3 System (already designed, keep) |
| `mega/system/SystemStatsScreen`, `SystemEditScreen` | dungeon System | C | own holographic | 3 |
| `ui/gs/GsCrestScreen`, `companion/gs/GsTalkScreen`, `companion/TalkScreen` | companion | C | glass / own | 3 |
| `pact/PactScreen`, `PactBookScreen`, `PactVaultScreen` | skill | C | own (scroll, vault) | 4 Devil / Silver Tongue |
| `summon/grimoire/GrimoireScreen`, `summoner/SummonerScreen` | skill / command | C | own book / plain | 4 Summoner |
| `avatar/AvatarBuilderScreen`, `SoulForgeScreen`, `AvatarActionScreen`, `avatar/inventory/client/AvatarInventoryScreen` (common package) | ritual, entity | C | glass | 5 Avatars |
| `skilltree/shop/ShopScreen`, `gacha/GachaScreen`, `GachaPoolScreen` | NPC, skill | C | own | 6 shops and luck |
| `elite/hub/QuestScreen`, `ShopScreen`, `DungeonMapScreen` | NPC, item | B | plain | 6 |
| `heroweapon/forms/WeaponBookScreen`, `heroweapon/WeaponTrackerScreen`, `relics/forge/ForgeScreen`, `engraving/EngravingCodexScreen` | item | C | own / glass | 7 weapons and relics |
| `attune/MeditationScreen`, `wizard/QuestionnaireScreen`, `beastwill/BeastWillConfirmScreen`, `nameless/VeldanavaMenuScreen`, `compat/CompatCodexScreen`, `shishou/ShishouStomachScreen` | event | C | glass / own | 8 small windows |
| `ui/GuiSizeScreen`, `ui/move/GuiMoveScreen` | key / command | T | plain | last |

## HUD and overlays
| Element | File | Use | Look now |
|---|---|---|---|
| Page unlocked toast | `ui/theme/PageUnlockOverlay` | A | glass |
| Hero weapon HUD, curse bar | `heroweapon/HeroHud`, `curse/CurseOverlay` | B | own fills |
| Boss bars | `gui/bossbar/*` | B | textured |
| Quest tracker, relic key hints | `elite/hub/QuestOverlay`, `relics/RelicActKeys` | B | plain |
| System window, floor card | `mega/system/SystemOverlay`, `FloorCardClient` | C | holographic |
| System Lady HUD, takeover, sight, scene | `shishou/system/SystemHud`, `SystemTakeover`, `SystemSightOverlay`, `SystemScene`, `ShishouHud` | C | Forge / Akashic |
| Djinn, Saiyan, Devil, Beast Will, Doubles, Lords, Scale, Song, Greed, Gacha reveal, Death Note scene, Mana Zone tint, Dragon Ball client | `relics/djinn`, `saiyan`, `devil`, `beastwill`, `doublesui`, `lords`, `scalecast`, `song`, `greed`, `gacha`, `arc`, `manazone`, `dragonballs` | C | glass / own / fills |
| GS notices crest | `ui/gs/GsNotices` | C | own |
| Tensura windows overlay (off by default) | `ui/theme/TensuraScreenTheme` | - | glass |

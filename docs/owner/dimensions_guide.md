# How to reach every dimension and its boss

Plain-English guide for the owner. Written from the source code on the current branch (checked 2026-12-16).

Code paths are short for `src/main/java/com/newuniverse/nusmp/` (Java) and `src/main/resources/data/anime_multiverse/` (data).
Admin commands need permission 2 unless the table says otherwise.

**Command names:** most admin commands sit under `/multiverse`. Some are their own roots: `/dungeon`, `/hub` (under `/multiverse mega`), `/zogratis_arena`, `/skilltest`. The owner's shorthand `/multiverse labyrinth ...` and `/multiverse elves palace` are correct. `/multiverse mega tp` takes a sector id, not a floor. Floors are `/dungeon tp <floor>`.

## Summary table

| Entry | Kind | Normal way in | Boss / main fight | Admin way in |
|---|---|---|---|---|
| Mega-Dungeon | dimension `mega_dungeon` | Overworld Gateway arch, then the Sanctuary Hub | Labyrinth Guardian per sector; Decennial bosses on floor 10 x level | `/multiverse mega tp <sector>`, `/dungeon tp <floor>` |
| Sanctuary Hub (Floor 0) | dimension `sanctuary` | Through the Overworld Gateway | none (safe hub, Chronicle, merchant) | `/multiverse mega hub tp` |
| Labyrinth (old Spire) | dimension `labyrinth` | none, inert data | none | `/multiverse labyrinth enter` now leads to the Mega road |
| Living Dungeon | dimension `living_dungeon` | none, removed | none | none (anyone found there is carried out) |
| Arc Arena | dimension `arc_arena` | Chronicle Sigil (hold it at the Chronicle in the Hub) | the story boss you pick on the Chronicle lectern | `/multiverse arc arena enter <boss>` |
| Zogratis Arena | dimension `zogratis_arena` | Hourglass of the Final Hour (crafted) | Lucius Zogratis | `/zogratis_arena enter` |
| Shadow Palace | dimension `shadow_palace` | only inside the Elf Reincarnation event | Patolli, Da'at, Zagred | `/multiverse elves palace` |
| Grimoire Library | dimension `grimoire_library` | Grimoire Summons, given by age or level | no boss (the Tower Wizard asks questions) | `/multiverse wizard summon <player>` |
| Dream | dimension `dream` | Dream World spell from the Dream book | no boss (bosses cannot be pulled in) | none |
| Kamui | dimension `kamui` | Kamui Vortex from the Mastered Mangekyo Sharingan | no boss | `/skilltest grant <player> kamui` |
| Linked Worlds | dimension `linked_worlds` | `/multiverse linked enter` (anyone); no portal item source | the Dungeon Master (Lich) on the island | `/multiverse linked enter` |
| Trial | dimension `trial` | Israfil skill (Dimensional Labyrinth) | no boss (bosses are caged, never taken in) | `/skilltest grant <player> israfil` |
| Witches' Forest (realm) | dimension `witches_forest` | Witch Gate Sigil ring, or natural tears in dark forest / swamp | the Witch Queen in her hall | `/multiverse realm enter witches` |
| Hidden Sea Temple (realm) | dimension `sea_temple` | Tide Gate Sigil ring, or natural tears in deep ocean | the Spawn of Charybdis in the lair | `/multiverse realm enter sea` |
| Elysia (zone) | Grand Magic Zone | NOT FOUND in code: admin only for now | none | `/multiverse zone tp elysia` |
| Gravito Rock (zone) | Overworld zone, not a dimension | NOT FOUND in code: admin only for now | NOT built (no dungeon, no boss) | `/multiverse zone tp gravito_rock` |
| Seabed Temple (zone) | Grand Magic Zone | NOT FOUND in code: admin only for now | none | `/multiverse zone tp seabed_temple` |
| Ultime-Volcano Trail (zone) | Grand Magic Zone | NOT FOUND in code: admin only for now | none | `/multiverse zone tp ultime_volcano_trail` |
| Witches' Forest (zone) | Grand Magic Zone, Overworld | NOT FOUND in code: admin only for now | none | `/multiverse zone tp witches_forest` |

Source for the dimension list: `data/anime_multiverse/dimension/*.json` (14 files). Zone list: `data/anime_multiverse/grand_magic_zones/*.json` (5 files).

## Main rule of the Overworld

Almost every dungeon starts at one Overworld Gateway. It is a worldgen structure, one per world.

- Structure set: `data/anime_multiverse/worldgen/structure_set/mega_gateway.json` (`concentric_rings`, count 1).
- Structure: `data/anime_multiverse/worldgen/structure/mega_gateway.json`, tagged `dungeon_gate` (`tags/worldgen/structure/dungeon_gate.json`).
- The arch holds the `labyrinth_gate` block (`labyrinth/gate/GateRegistry.java`, `data/anime_multiverse/worldgen/template_pool/mega_gateway/base.json`).
- Walking into the gate calls `LabyrinthTravel.enter` (`labyrinth/gate/GateBlock.java`, `labyrinth/gate/LabyrinthTravel.java`).
- Find it: `/multiverse labyrinth locate` (searches 64 chunks, `labyrinth/gen/LabyrinthLocate.java`), or `/multiverse labyrinth here` while standing in it.

## Per entry

### 1. Mega-Dungeon (`mega_dungeon`)

- **What it is:** the one real dungeon. It grows in sectors and floors. Floor 0 is the Hub.
- **Normal way in:** walk through the Overworld Gateway. `LabyrinthTravel.enter` sends you to the Hub (`labyrinth/gate/LabyrinthTravel.java`, `labyrinth/mega/hub/HubTravel.java`). With the Hub switched off, you go straight into sector 0 (`labyrinth/mega/travel/MegaTravel.java`).
- **Boss:** each sector has a Labyrinth Guardian in its ARENA room, behind the Gatekeeper door (`labyrinth/mega/RoomKind.java`, `labyrinth/mega/guard/LabyrinthGuardianEntity.java`). Decennial bosses stand on floor 10 x level, levels 1 to 100 Holy and -1 to -100 Evil (`labyrinth/mega/decennial/DecennialRules.java`).
- **Admin:**
  - `/multiverse mega status`, `sector`, `tp <sector id>`, `hub tp [player]` (`labyrinth/mega/MegaCommands.java`, `gen/MegaCommand.java`).
  - `/dungeon tp <floor>` and `/dungeon boss spawn <level>` / `boss kill` (`labyrinth/mega/admin/AdminTree.java`, root `dungeon`, permission 2).

### 2. Sanctuary Hub, Floor 0 (`sanctuary`)

- **What it is:** a safe plains world with three doors and one arrival. It holds the Chronicle (Arc story) and the Hub merchant.
- **Normal way in:** the Overworld Gateway leads here first (`labyrinth/mega/hub/HubTravel.java`, `enterFromOverworld`).
- **Boss:** none.
- **Admin:** `/multiverse mega hub tp [player]`, `status`, `plaza`, `gates` (`labyrinth/mega/hub/HubCommand.java`).
- Hub is not a Labyrinth dimension (`labyrinth/Labyrinth.java`, `inSanctuary`).

### 3. Labyrinth, the old Spire (`labyrinth`)

- **What it is:** the first version of the dungeon (1.35.0). Removed in 1.58.0. The dimension stays registered as inert data so old saves still load (`labyrinth/Labyrinth.java`).
- **Normal way in:** NOT FOUND in code: no route, the dimension is never generated.
- **Boss:** none.
- **Admin:** `/multiverse labyrinth enter` and `leave` still work, but they lead to the Mega road, not the Spire (`labyrinth/gen/LabyrinthCommand.java`, `labyrinth/gate/LabyrinthTravel.java`).

### 4. Living Dungeon (`living_dungeon`)

- **What it is:** the cave dungeon. Removed in 1.58.0; kept as inert data (`labyrinth/Labyrinth.java`, `REMOVED_DUNGEON_DIMENSION`).
- **Normal way in:** NOT FOUND in code: removed.
- **Boss:** none.
- **Admin:** none. A player found there is carried out by `LabyrinthTravel.evacuate`.

### 5. Arc Arena (`arc_arena`)

- **What it is:** the story-arena dimension. Story bosses (Goku, Sinbad, Kakashi and the arc bosses) are fought here, each in its own arena (`arc/realm/BossRealm.java`).
- **Normal way in:** the Chronicle Sigil. Craft it (`data/anime_multiverse/recipe/chronicle_sigil.json`, needs config `arc.arenas`), then hold right-click for three seconds at the Chronicle in the Sanctuary Hub (`arc/arena/ChronicleSigilItem.java`, `arc/world/ArcWorldConfig.java`).
- **Boss:** the boss you choose on the Chronicle lectern. Walking in with a boss spawn egg or `/multiverse arc summon` also sends you here (`arc/realm/BossRealm.java`).
- **Admin:**
  - `/multiverse arc arena enter <boss id>` (permission 2), `arena leave` (anyone), `arena status`, `arena reset`, `arena repair`, `arena edit` (`arc/world/ArcWorldCommand.java`).
  - `/multiverse arc hub status | build | repair | npcs | clear` (`arc/world/ArcWorldCommand.java`).
  - Owner note: there is no `/multiverse arc enter` and no `/multiverse arc hub tp`. The hub is reached through the Chronicle in the Sanctuary.
  - Goku, Sinbad and Kakashi bosses: `/multiverse goku_boss spawn`, `sinbad_boss spawn`, `kakashi_boss spawn` (`multiverse/MultiverseCommands.java`).

### 6. Zogratis Arena (`zogratis_arena`)

- **What it is:** Lucius's courtyard, a dimension of its own (`arena/ZogratisArena.java`).
- **Normal way in:** the Hourglass of the Final Hour. Craft it (`data/anime_multiverse/recipe/zogratis_hourglass.json`). Hold right-click for three seconds to be carried in with players within eight blocks (`arena/ZogratisHourglassItem.java`, `arena/HourglassRules.java`). Refused in the dungeon dimensions and while the boss fights.
- **Boss:** Lucius Zogratis, on the dais in the courtyard (`arena/ZogratisArena.java`). The Dark Triad (Dante, Vanica, Zenon) is a separate spawn (`entity/zogratis/ZogratisCommand.java`).
- **Admin:**
  - `/zogratis_arena enter` (permission 2), `leave`, `reset`, `repair`, `status` (`arena/ArenaCommand.java`).
  - `/multiverse boss lucius` spawns him (`entity/zogratis/ZogratisCommand.java`).

### 7. Shadow Palace (`shadow_palace`)

- **What it is:** a void with ten sphere rooms and lift tubes, built in slices (`elf/palace/PalaceService.java`).
- **Normal way in:** only inside the Elf Reincarnation event. An operator starts it with `/multiverse elves start`. Players then join with `/multiverse elves join` (`elf/ElfCommand.java`, `elf/ElfEvent.java`). The palace is the event's Palace phase (`ElfEvent.java`, `inPalace`).
- **Boss:** Patolli on the climb, Da'at after the rooms are cleared, and Zagred in the finale (`elf/ElfEvent.java`).
- **Admin:** `/multiverse elves palace` (permission 2) teleports you to the palace entrance and builds it if needed (`elf/ElfCommand.java`). `/multiverse elves stop` ends the event.
- Note: the event doc says the Shadow Palace gate and monument trigger are not built (`elf/ElfEvent.java` header). NOT FOUND in code: a way in outside the event.

### 8. Grimoire Library (`grimoire_library`)

- **What it is:** the Tower Wizard's library (`wizard/WizardLibrary.java`).
- **Normal way in:** the Grimoire Summons item. It is handed out by age or level: default 30 minutes of play or level 5 (`multiverse/MultiverseConfig.java`, `SUMMONS_MIN_LEVEL`, `SUMMONS_MIN_MINUTES`; `wizard/WizardSystem.java`, `summon`). Right-click it to be carried in (`wizard/GrimoireSummonsItem.java`).
- **Boss:** none. You answer the wizard's questions (`wizard/WizardSystem.java`, `talk`).
- **Admin:** `/multiverse wizard summon <player>` and `/multiverse wizard spawn` (`multiverse/MultiverseCommands.java`).

### 9. Dream (`dream`)

- **What it is:** a pocket dimension with an arena per dream, 512 blocks apart (`book/DreamWorld.java`).
- **Normal way in:** the Dream World spell, a signature of the Dream element book (`book/ElementBooks.java`, line 203, cooldown 900 ticks). Cast it on a group. Spatial, Time and Anti-Magic also tear a dream open (`book/GrimoireCastListeners.java`).
- **Boss:** none. Bosses cannot be pulled in (`book/DreamWorld.java`).
- **Admin:** NOT FOUND in code: no dedicated command for the dream. The Dream book comes from the grimoire flow, which was not traced in this pass.

### 10. Kamui (`kamui`)

- **What it is:** the Kamui pocket used by Mangekyo Sharingan's Kamui (`skill/KamuiSkill.java`).
- **Normal way in:** the Kamui skill (Ultimate). It is given when both eyes are awake and the Mangekyo is mastered (`skill/KamuiSkill.java` header; `skill/NUSkills.java`, `KAMUI`). Use Kamui Vortex to pull yourself and foes within 4 blocks in. You come back after 60 seconds.
- **Boss:** none.
- **Admin:** `/skilltest grant <player> kamui` (`skill/admin/SkillAdmin.java`).

### 11. Linked Worlds (`linked_worlds`)

- **What it is:** a floating dungeon island with a Dungeon Master, the Lich (`shishou/linked/LinkedWorlds.java`, `LichBossEntity.java`).
- **Normal way in:** the command `/multiverse linked enter`. It has no permission check, so any player can run it (`shishou/linked/LinkedWorlds.java`, `node()`). 30-second cooldown per player. `leave` takes you back.
- **Portal block:** the `linked_portal` block and its item exist (`labyrinth/gate/GateRegistry.java`, `LINKED_PORTAL`, `LINKED_PORTAL_ITEM`). NOT FOUND in code: no recipe, loot table or structure places it. Its own doc calls the command "the stand-in".
- **Boss:** the Dungeon Master (`LichBossEntity`), named "The Dungeon Master" (`shishou/linked/LichBossEntity.java`). It stands up when nobody has fought it for 10 minutes.
- **Admin:** same command as the player route. Also `/multiverse shishou spawn | status | reset | recover` (`shishou/ShishouCommand.java`, permission 2 for the admin ones).

### 12. Trial (`trial`)

- **What it is:** the Dimensional Labyrinth of Israfil, a black-stone maze whose walls move (`entity/veldanava/pocket/PocketLabyrinth.java`).
- **Normal way in:** the Israfil skill, the second Veldanava ultimate (`skill/NUSkills.java`, `ISRAFIL`, id `israfil`). Use it on a target. The target and up to two creatures next to it are taken into the maze.
- **Boss:** none. Bosses are never taken in; they are caged the old way (`PocketLabyrinth.java` header).
- **Admin:** `/skilltest grant <player> israfil` (`skill/admin/SkillAdmin.java`). NOT FOUND in code: how a normal player gets the skill in the first place (the grant path was not traced).

### 13. Witches' Forest, the realm (`witches_forest`)

- **What it is:** a realm dimension, a dark forest with the Witch Queen's hall north of the plaza (`realm/RealmPlan.java`, the Queen's hall at z -37 to -20; `realm/RealmRules.java`).
- **Normal way in:** two ways.
  1. Gate Sigil. Craft it: ender pearl, moss block, fermented spider eye, amethyst shard (`data/anime_multiverse/recipe/witch_gate_sigil.json`). Make a ring of eight dark oak logs with a block in the middle. Touch the middle block with the sigil. The gate stays 10 minutes (`realm/GateSigilItem.java`, `RealmRules.GATE_LIFE`). Two blocks above the middle must be air.
  2. Natural tear. A tear opens near you in dark forest, swamp or mangrove swamp biomes (`realm/RealmService.java`, `WITCH_BIOMES_ONLY`). It lasts 5 minutes (`RealmRules.TEAR_LIFE`). Rolls happen every 30 minutes per player (`RealmConfig`, `TEAR_ROLL_MINUTES`).
  - Entry needs 250,000 EP (`realm/RealmConfig.java`, `WITCHES_EP`). Creative players and operators ignore it.
  - Shop: the Hub merchant sells the sigil for 40,000 coins from floor 25, once a day (`data/anime_multiverse/elite/hub/shop.json`). The Guild delivery quest gives one for 24,000 (`elite/hub/quests/modpack.json`).
- **Boss:** the Witch Queen, in her hall. She is summoned by `RealmService.ensureBoss`, respawns after an hour (`RealmRules.BOSS_RESPAWN`). Fight: `realm/fight/WitchQueenFight.java`.
- **Admin:**
  - `/multiverse realm enter witches` (ignores EP), `home`, `tear witches` (a tear at your feet), `boss witches` (stand the boss again), `status` (anyone) (`realm/RealmCommand.java`).
  - `/multiverse realm enter` takes a realm id or sigil name, e.g. `witches` or `witches_forest` (`realm/RealmRules.java`, `byId`).

### 14. Hidden Sea Temple, the realm (`sea_temple`)

- **What it is:** an underwater temple on the seabed, with a platform, four gates, a dais and the lair of the Spawn of Charybdis to the north (`realm/RealmPlan.java`, line 112).
- **Normal way in:** two ways, as for the Witches.
  1. Tide Gate Sigil. Craft it: ender pearl, prismarine crystals, nautilus shell, amethyst shard (`data/anime_multiverse/recipe/tide_gate_sigil.json`). Ring eight prismarine bricks round a block and touch the middle one (`realm/GateSigilItem.java`). The gate stays 10 minutes.
  2. Natural tear in deep ocean only (`RealmConfig`, `SEA_DEEP_ONLY`). Rolls are the same as for the Witches.
  - Entry needs 1,000,000 EP (`RealmConfig.SEA_EP`). With `SEA_FULL_MOON` on (default), entry needs a full-moon night (`realm/RealmService.java`, `enter`). Creative and operators ignore it.
  - Shop: the Hub merchant sells the tide sigil for 150,000 coins from floor 95 (`elite/hub/shop.json`). The Guild delivery quest gives one for 90,000 (`elite/hub/quests/modpack.json`).
  - Guard rule: the temple gives Water Breathing while you are inside (`RealmRules.BREATH_TICKS`).
- **Boss:** the Spawn of Charybdis, summoned at the plan's boss point on the north side (`realm/RealmService.java`, `spawnCharybdis`).
- **Admin:** `/multiverse realm enter sea`, `tear sea`, `boss sea`, `home`, `status` (`realm/RealmCommand.java`).

### 15. Grand Magic Zones (Overworld places, not dimensions)

The five zones are read from `data/anime_multiverse/grand_magic_zones/*.json` (`mana/zone/GrandZoneRegion.java`). Each one is a sphere (or box) of dense mana in an Overworld dimension. Their centres are placeholders (the JSON says so). None of them has a portal, gate item or structure in the code.

- **Entry for all five:** NOT FOUND in code: admin only for now. A normal player only walks into the sphere at its coordinates.
- **Admin:** `/multiverse zone list`, `info [id]`, `tp <id>`, `bind <key> <id> <from> <to>`, `unbind <key>` (`mana/zone/GrandZoneCommands.java`, permission 2).
- **Dungeon hook:** `GrandZones.bind` lets a dungeon bind a zone to a box (`mana/zone/GrandZones.java`, line 127). Nothing in the code binds one yet.

**Elysia** (`elysia.json`): a hidden village of elves, haven theme, calm effect, recommended 100,000 EP. Position `-4500, 70, -1000`, radius 120. No boss.

**Gravito Rock Zone** (`gravito_rock.json`): NOT a dimension. Overworld zone with chaotic gravity and floating boulders. Position `4600, 140, 2600`, radius 280, recommended 2,000,000 EP. The JSON says a dungeon sits on the largest floating rock, but nothing is built: no dungeon, no boss.

**Seabed Temple zone** (`seabed_temple.json`): underwater, violent currents, recommended high EP. Position `-3600, 20, 2800`, radius 220. Not the same as the Sea Temple realm. No boss.

**Ultime-Volcano Mountain Trail** (`ultime_volcano_trail.json`): magma and pressure, used for mana skin training. Position `-2500, 90, -4200`, radius 240, recommended 1,200,000 EP. No boss.

**Witches' Forest zone** (`witches_forest.json`): witch-glow and pressure. Position `3000, 70, -3400`, radius 200, recommended 800,000 EP. This is a zone in the Overworld, not the Witches' Forest realm (section 13).

**Do not confuse** the zones with the Mana Zone technique. The Mana Zone is a player's own zone, opened by `mana/zone/ManaZoneGate.java` (EP 2,000,000 and rank requirements).

## Notes for the owner

- Every "admin only" entry above is a test route, not a player route. Nothing in the code gives a normal player these routes yet.
- Realm tears and gates use `RealmConfig` values (`realm/RealmConfig.java`), so a server can change the EP, the tear chance and the full-moon rule in its config.
- `NUSkills.java` skill ids (`israfil`, `kamui`) are the admin grant ids for `/skilltest`.

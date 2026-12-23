# Dungeon storage and lag: findings and priced options

Branch `claude/lane-dungeon-storage`. **Nothing was built, changed or deleted.** Pick an option (bottom) and it gets built.

## Short answer

- **No new dimensions are made.** The mod has 13 fixed dimensions (`data/anime_multiverse/dimension/*.json`); the code never creates one at runtime.
- **The dungeon's one dimension (`mega_dungeon`) does keep growing.** Each party (FTB team, or each solo player) gets its own lane of floors 4096 blocks apart (`labyrinth/mega/MegaGrid.java:71,92`). Floors are kept for ever.
- Walking an existing floor again adds nothing. What adds: a **new party** entering, and a party **climbing to a new floor**.
- **About 90 % of the floor data on disk is empty chunks.** The dimension is a void; the game still saves every half-generated air chunk around each floor, at 4 KB each.
- A cleanup already exists and is **switched off**: `party.laneCleanup` (5.2.0).

**Check first that the dungeon is what fills your disk** (not measured on your server). In the server folder:

```
du -sh world/dimensions/anime_multiverse/* world/region world/DIM-1 world/DIM1 logs backups
```

and in game: `/multiverse mega party lanes` (size per party).

## Job 1: the facts

### Measured
One run of `tools/ci/server_smoke.py --floors 10` on a local server, **no real players**, self-tests included (they also build rift pockets and extra lanes). `mega_dungeon` = 162 MB.

| Part (chunk bytes allocated) | Empty, half-generated | Empty, fully generated | Has blocks |
|---|---|---|---|
| Floors | 62.5 MB | 5.0 MB | 6.3 MB |
| Rift pockets / tombs (x ≈ 4,000,000) | 87.6 MB | 4.4 MB | 0.07 MB |

- One floor's own footprint (about 10 x 10 chunks): **0.41 to 0.59 MB** (15 floors).
- A party's first floor with its ring of empty chunks: **about 4 MB**. Each further floor in the chain: **about 1.9 MB**.
- `data/nusmp_mega.dat`: 27 KB for 15 floors, about 1.8 KB per floor.
- Other dimensions in that run: sanctuary 8 MB, trial 3 MB, the rest empty.
- The run ended 716 ok, 83 failed (mostly "skill could not be granted" self-tests), on unchanged code. Not investigated.

### Estimated (players load more chunks than the console did)
At view distance 10: about **11 MB** for a party's first floor, **2.6 MB** for each further one.

| Server | Today | With option A |
|---|---|---|
| 10 parties x 20 floors | 0.6 GB | 0.1 GB |
| 30 parties x 20 floors | 1.8 GB | 0.3 GB |
| 64 parties x 20 floors | 3.9 GB | 0.6 GB |
| Cap: 64 parties x 1000 floors | about 166 GB | about 29 GB |

The cap is `party.maxParties` 64 (up to 256) and `mega.maxSectors` 1000 floors **per party**. A player who changes FTB team can take a new lane.

### Other places that grow
- **Rift pockets:** reuse 64 slots (`rift/RiftRules.java:60`), so bounded; roughly 200 MB at most (estimate). Clearing a pocket sets air (`rift/PocketBuilder.java:92`) but the chunks stay saved.
- **Witches' Forest and Sea Temple:** normal overworld terrain with no border found, so they grow like any explored world. Not measured.
- **Dream, trial, arc arena, palace:** fixed slots, bounded.

### Safe to delete
- **Safe:** let the mod do it (option C). It never touches lane 0 or the rift pockets.
- **Not safe:** deleting the `mega_dungeon` folder or region files by hand. `nusmp_mega.dat` would still say those floors exist, and players would arrive in empty air.

## Job 2: options

| | What | Saves | Cost / risk | Size |
|---|---|---|---|---|
| **A** | Do not save empty chunks in `mega_dungeon`, and remove the disk entry when a chunk becomes empty. Server setting to turn it off. | about 85-90 % of new growth; also empties cleared pockets | A mixin on chunk saving. Must keep chunks with block entities, mod data or pending ticks. Needs a save/restart test. | small, ~60 lines + test |
| **B** | One-time compaction of existing worlds at server start: rewrite region files without empty chunks. `/multiverse mega prune` to report first (dry run). | about 90 % of what is already on disk | Rewrites world files: keep the original until the new file is written, take a backup first. Build with A, or the chunks come back. | medium, ~150 lines + test |
| **C** | **No code:** `laneCleanup = "ARCHIVE"` or `"DELETE"` and `laneIdleHours` in `world/serverconfig/nusmp/nusmp-labyrinth-mega-party-server.toml`. Admin: `/multiverse mega party lanes free <n>`. | all floors of idle parties, at the next start | Their floors, and anything left in them, are gone and rebuilt from the first Landing. ARCHIVE only moves them into `world/dungeon_archive/` (same disk). Not tested by me end to end. | none |
| **D** | **No code:** lower `maxParties` / `maxSectors` / view distance, or `party.mode = "shared"`. | shared: one chain for everyone; view distance 10 to 6: about 30 % (estimate) | Changes how the game plays. | none |
| E | Floor pool, wipe and regenerate, or never-saved instances. | bounded size | Rewrites progression and travel, players lose floors. Not worth it once A is in. | large |

**Recommendation:** A + B. Same floors, same gameplay, about a tenth of the disk. If the disk is nearly full today, back up and do C (`DELETE`) first.

Not checked yet for A: that Minecraft 1.21.1 clears the disk entry through the normal save path as expected, and whether another installed mod needs those empty chunks.

## Job 3: lighter on computers

**Storage format.** Smaller structure templates or stronger compression would not help much: real floor blocks are under 10 % of the floor data, and a nearly empty chunk still takes a whole 4 KB block on disk. Not saving it (A) is the format change that counts.

**Lag risks found by reading the code (not profiled):**

| Finding | Where | Fix | Size |
|---|---|---|---|
| The whole floor list is written out each time it is saved after a change. At 64,000 floors that is about 115 MB compressed (from 1.8 KB per floor); a few thousand floors is a few MB. | `labyrinth/mega/MegaData.java` `save` | one file per party | medium |
| A player standing in no floor (gap, rift pocket) makes `sectorAt` walk every floor, and it is asked often. | `MegaData.java:105` | index floors by region | small |
| Once a second the floor list is copied and walked while anyone is in the dungeon. | `labyrinth/mega/ExpansionTrigger.java:28` | keep a list of pending floors only | small |
| Dream and trial arenas force-load chunks; released on a clean stop, but a crash would leave them loaded for ever. | `book/DreamWorld.java:245`, `entity/veldanava/pocket/PocketLabyrinth.java:306` | clear those dimensions' forced chunks at start | small |

Not looked at: mob spawn caps, entity counts with players, client drawing cost (LOD, culling). That needs a real session with `/perf`-style profiling (the `spark` mod), not code reading.

## Building tools

- **Structure blocks** (built in) and **WorldEdit** (NeoForge 1.21.1): for editing floor pieces in a game on your PC. Nothing installed.
- **In this cloud session:** only the headless server and the repo's own Python generators (`tools/labyrinth/`) run. There is no game screen for hand building.

## Testing commands
None added, since nothing was built. A and B would ship with a server setting and `/multiverse mega prune` (rules 21, 23).

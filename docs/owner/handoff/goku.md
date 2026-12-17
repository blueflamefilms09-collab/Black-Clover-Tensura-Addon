# Lane GOKU: CC Goku (handoff for main)

Branch `claude/lane-goku`. Pack: `docs/owner/goku_pack/`. Everything behind the setting `ccGoku` (false = exactly today's Goku).

## Step 1 (rules, tests, settings)
NEW: `arc/goku/CcGokuRules` (pack file + owner's extra rules), `CcGokuRulesTest` (JUnit, includes the pack's 793 checks as `packChecks`),
settings `ccGoku`, `ccBaseEp`, `ccPlayerMultiplier`, `strongerThanGoku` (empty), `ccNewMoves`, `ccCapMargin` (new, default 0.10), self-test `goku.boss.cc` (covered by prefix `goku.boss` in SMOKE_EXPECT).
CHANGED vs the pack: `CcGokuRules.CEILING` is 1e300 (overflow guard only) instead of 1e15: owner's rule, Goku's EP has no fixed ceiling.
Tensura EP cap: read from bytecode of Tensura 2.0.1.0. `EnergyHelper.setBaseMaxEP` writes half into attribute `tensura:max_magicule` and half into `tensura:max_aura`; both are RangedAttributes with max = Tensura energy config `maxMagicule` / `maxAura` (1e9 each by default), so the cap is 2e9 by default and vanilla attribute code clamps every write. Plan: true EP kept by us (no ceiling, last form at least cap x (1 + ccCapMargin)), attribute gets min(true, cap).
KEPT: everything else.
CAVEATS: nothing seen in a game. Pack numbers for attacks are first values.

## Step 2 (EP), step 3 (curve)
NEW: `GokuEpCap` (reads Tensura's base EP cap), `GokuBoss.ccBase/ccTrueEp/trueEp()`, `GokuBossMath.healthFactorAt/damageFactorAt` (old functions call them with the old curve, same numbers).
With `ccGoku`: Base EP = max(ccBaseEp, ccPlayerMultiplier x strongest player within 64 blocks), held up during a fight, forgotten after; forms multiply it; last form at least Tensura cap x (1 + ccCapMargin); the attribute gets min(true EP, cap); the true EP is saved on the boss (tag GokuTrueEp). Health and damage factors use `CcGokuRules.curve(Base EP)` (never stops growing).
Worst case cost: nothing new per tick; one extra compare per scan (every 100 ticks) and one Tensura write only when the number changed.

## Step 4a (14 forms, no looks yet)
NEW: `GokuLadder.CC_NEW_STEPS` (Kaio-ken, Blue Kaio-ken x20, Blue Universe Tree Power) appended as indices 11, 12, 13; `GokuLadder.CC_ORDER` = order of play; `rankOf/idxAtRank/stepAny/ccNext/ccTarget/ccDamageMul/ccDefense`.
DECISION (differs from the pack text): the old eleven keep their indices (the new three are appended), so old saves need NO number conversion: an old index still means the same form. `CcGokuRules.fromOldIndex` is tested to agree (idxAtRank(fromOldIndex(i)) == i). The mark `GokuCc` is saved on the boss. If `ccGoku` is switched off, a form only CC Goku has falls back to the older form before it (`toOldIndex`).
Move gates in CC mode: Kaio-ken attack up to SS3, Spirit Bomb from SS3, UI dodge from Ultra Instinct Sign (by place of play). Old Goku unchanged.
NOT DONE on purpose: looks of the three new forms (skin/hair/aura mapping in GsLooks, GsHairLayer, GsBodies, GokuFx) wait for the owner's yes on `docs/owner/handoff/goku_previews/cc_forms.png`. Until then the client shows the three new forms with the last look in its list (a wrong look): do not release step 4a alone to players.
Boss bar notches still use the old ladder's health lines.

## Step 5 (the 16 new attacks)
NEW: `CcGokuMoveTable` (the pack's table as pure data: forms each move may be used in, hit, per-move limit, wait; one long move (30 s+) per 12 s), `CcGokuMoves` (the moves), `CcGokuState` (per-boss state, never static).
All 16 are in: Ki Blast Barrage, Explosive Wave, Super Kamehameha (turns at most 7.5 degrees per 3 ticks), Dragon Fist (aim frozen 12 ticks before the punch), God Bind (2 s, 1 s alone; a friend's hit frees; never twice on one target in 60 s), Energy Landmine (6 mines, 15 s, a step or a shot sets one off), God Kamehameha, Instant Kamehameha, Kaio-ken Kamehameha x10 (costs 3 % health, 3 s recovery = exposed), Kaio-ken x20 Rush (9 hits, costs 5 %), Extreme Kamehameha (dodge the first punch and no beam follows), Universe Tree Ball Big Bang (5 s, 24-block ring), Hakai, Ultra Instinct Counter (answers a dodge, area attacks always hit him), Sliding Kamehameha, Universe 7's Spirit Bomb (once a fight, below 10 % health, 12 s, breaks at 4 %, 3 % alone).
Rules in force: gated by form from the table (also the old moves in CC mode), per-move limit = min(table share, share in force 30 %/Omega 50 %), then the balance law cap as before; for multi-hit moves the table's share is for the WHOLE move (a `Budget` spends it hit by hit); cooldown from the table. Old Spirit Bomb break threshold in CC mode: 5 % (3 % alone) as the pack says (was 2 %).
Warnings: every new move has a tell (ring / line / gathering light / announcement line); the Counter is an answer to a dodge and has a spark.
COST (worst case, rule 11): no entity is spawned; Barrage 12 hitscan balls over 24 ticks (1 foe query each, 12 ray clips); Super Kamehameha 10 steps (1 ray + 1 foe query each); Landmine at most 6 mines for 300 ticks (6 foe + 6 projectile queries every 4th tick, bounded by the foes near them); God Bind one entity for at most 40 ticks (one velocity packet per tick to that one player); Big Bang / Final Spirit Bomb one foe query at the end; particles all go through BossFx/GokuFx (the per-tick particle budget); no more than one long move per 12 s.
NOT PERFECT (honest): Sliding Kamehameha does not slide "through your beam" (he blinks in front of you and fires); Hakai sends a summon home but does not stop the owner calling it before 60 s (the owner's skill cooldown applies); God Kamehameha "ignores 30 % armour" is met by it being magic damage (armour does not stop magic); the old moves keep their own cooldowns (only the new ones follow the table). Numbers are the pack's first values.
ADMIN (rule 23): `/multiverse goku_boss cc` (settings, Tensura cap, EP/health/damage of every live Goku), `form <0-13>`, `ep <value|clear>` (read this as the strongest player's EP), `moves` (table, which are allowed now), `cast <id>` (he casts it at you now, no cooldown), `bosses` (every live boss against his EP rule), plus the old `spawn|status|clear|level`. Game rule: none (the settings are server configs).

## Step 6 (all other bosses below him)
NEW: `BossEpScale.limitUnderGoku` (EP of every other boss <= 90 % of Goku's Base EP for the strongest player of its dimension; called at the end of `applyAtSpawn`, from `BossRulesHooks.onJoin` (every spawn path: altar, egg, command, labyrinth, event) and every 100 ticks in the boss sweep; only lowers; skips Goku and ids on `strongerThanGoku`), `GokuBossAudit` (stat line of EVERY boss entity type of the mod read from default attributes: boss registry, the `anime_multiverse:boss` tag, the Floor Warden), `GokuOmega.rivals()` now includes them in CC mode (that closes the hole: Lucius, Dante, Vanica, Zenon, Devil Avatar, Goliath, Charybdis Spawn, Floor Warden), and with Omega off Goku's health/damage factors are lifted by the same floors.
Self-test `goku.boss.ccbosses`: for players of 0, 1 million, 1 billion, 100 billion EP: every other boss EP under 90 %, Goku health and damage above every boss at its largest multiplier (x3 Black Clover = the 10 ceiling, arena party 8, floor depth 2.5), the list of entity types read is in the OK line. Fails if one is above him.
LIMITS: bosses that borrow a vanilla/Tensura body and only carry a tag (some labyrinth guardians) are not entity types of the mod, so their health/damage cannot be read from a registry; they are covered by the live EP rule and shown by `/multiverse goku_boss bosses` when alive. God of Order is a boss type of the mod only if it is in the registry/tag (listed in the OK line when it is). `strongerThanGoku` stays EMPTY; never add one without asking the owner.

## Advancements (rule 24)
Java side done: events `goku.cc.form` (arg = form id) and `goku.cc.bomb_broken` (arg final), fired to the players within 64 blocks (at most 10) when a form takes hold / the final Spirit Bomb is broken. Spec ready in `tools/quests/spec_goku.py` (7 advancements in a `dragonball/` branch, in-character quotes). NOT HOOKED: `tools/quests/spec_adv.py` on the base branch has an unresolved merge conflict (markers at lines 631/681/701, from the ART-2 merge), so the generator cannot run. After main fixes it: add `import spec_goku; spec_goku.build(S)` before `adv_layout.apply(S)`, run `python tools/quests/gen_advancements.py`, check the icon ids (the spawn egg id is a guess) and add the branch to the tab layout.

## What is still open
- Step 4b: looks of the three new forms (waiting for the owner's yes on the preview `docs/owner/handoff/goku_previews/cc_forms.png`).
- Boss bar notches still use the old ladder's health lines; `formBarShare` x 11/14 (pack) is not applied yet (ask: it changes the fight length).
- Step 7: nothing seen in a game.

## Goku NPC look (owner said yes)
NEW: look `gs_goku_npc` (looks_gs.json, appended), skin `textures/entity/playermodel/gs_goku_npc.png`, hair wedges `geo/entity/pmx_goku_npc_hair.geo.json` + `textures/entity/pmx_goku_npc_hair.png`, made with `npc_skin_guide/tools/skin_kit.py` by `tools/goku_npc/make_goku_npc.py` (skin_check passes). Used for the Goku boss in BASE form only (`GsBodies.Goku`); the strand-hair layer is skipped for it. CLIENT setting `saiyan.gokuNpcLook` (default true; false = the old Base look). Other forms unchanged. Looks only, nothing on the server. Not seen in a game; the hair geo has the same pixel size as the skin.

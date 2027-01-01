# Black Cat lane notes (branch claude/lane-blackcat)

## Slice 1: the three races

**NEW:** races `anime_multiverse:black_cat_beastkin`, `black_tiger_beastkin`, `black_celestial_tiger_beastkin` (package `blackcat/`); config `config/anime_multiverse/black_cat_race` (stats, needs, switches);
Black Cat in Tensura's starting race menu; Beastfolk -> Black Cat evolution (mixin); tag `anime_multiverse:wicked_foes`; self-tests `blackcat.*`.
**REPLACED:** nothing. **KEPT:** everything; shared files only appended to (NUGameRules, NUSMP, GrimoireAcceptance guard, mixin list, lang, smoke list).

**Admin:** `/blackcat status|race <player> <1-3|off>|deed <player> wicked|kills|edge <n>|evolve <player>` (permission 2), game rule `animeMultiverseBlackCatFastEvolve` (needs / 10).

**Own choices, not from the design (change in the config):** a wicked foe needs 100+ health to count (a plain zombie would be too easy); Beastfolk -> Black Cat is free; `off` makes the player Human.

**Cost:** nothing per tick; per damage/death event a type check, and a tag write only when a deed counts. No packets of its own.

**Not done:** black lightning, sword bond, advancements. Not seen in a game.

## Slice 2: ears and tail (look approved by the owner)

**NEW:** `assets/anime_multiverse/black_cat/black_cat_1..3.geo.json`, `textures/entity/black_cat_parts.png`, `client/blackcat/BlackCatClient` (layer, twitch, sway, gold eyes at step 3),
`blackcat/BlackCatLook` (step sync packet, client setting `anime_multiverse/black-cat-client.toml` `showCatParts` AUTO/ON/OFF; AUTO hides with TR Nightmares). **REPLACED:** nothing.
**Models:** written by `tools/fran_race/gen_cat_parts.py` (script fallback: no Blender or Blockbench in the session, no .bbmodel).
**Admin:** `/blackcat race` shows each step's look within a second. **Cost:** at most 26 cubes (~160 quads) per Black Cat in view, none past 64 blocks; one race check per player per second;
a small packet only when the step changes or a player comes into view. **Not seen in a game.**

## Slice 3: traits (numbers approved by the owner)

**NEW:** `blackcat/BlackCatTraits`: fall damage halved, quiet steps (no sculk), night vision in the dark, Hunter's Nose (glow for that player only), aura regen +10%, black lightning on melee hits
(1 in 8 for +2 at step 1; 1 in 5 for +4 from step 2), Storm Hide, Pounce, lightning immunity and Death's Edge at step 3. **REPLACED:** nothing. All numbers in `anime_multiverse/black_cat_race` (`traits=false` turns all off).
**Admin:** `/blackcat ready <player>` clears the two waits. **Cost:** per Black Cat one check every 2 s; Hunter's Nose at most 16 mobs, one packet each, at most once per 20 s; lightning a few vanilla particles per proc.
**Own reading:** lightning and pounce bonus work on plain melee attacks only; pounce distance is set by a take-off boost worked out from vanilla drag, **not measured in a game**.

## Slice 4: Black Thunder Awakening (look and numbers approved by the owner)

**NEW:** skill `anime_multiverse:black_thunder_awakening` (intrinsic; modes Awaken, Blackbolt Step, Thunder Fang), `blackcat/BlackCatAwakening`, icon `textures/skill/black_thunder_awakening.png` (script pixel art).
It comes with step 3 and leaves with it. **REPLACED:** while awakened, the every-hit lightning replaces the 1-in-5 proc. **KEPT:** everything else. All numbers in `anime_multiverse/black_cat_race` (`awakening=false` removes the skill).
**Effects** are the mod's own shapes (following black arcs, violet lightning, dark slash), so they differ from the preview drawing. **Admin:** `/skilltest` (from the registry), `/blackcat ready <player>`.
**Cost:** per awakened player one aura write and one effect packet a second; one mob search per melee hit (3 blocks) and per dash. **Not seen in a game.**

## CI note (for the main chat)

A green "Server smoke test" does **not** mean the checks passed: recent runs on this branch and on `claude/new-session-hn036o` all log about 255-260 `SMOKE FAIL` lines and still end as success (compare the log, not the mark).
All `blackcat.*` checks that ran were OK. One run (51552520266) never started the server (stopped at Gradle's `writeMinecraftClasspathServer`, 30 min timeout); this commit runs it again.

## Slice 5: sword bond (numbers approved by the owner)

**NEW:** `blackcat/BlackCatBond`: Twin Cast, Shared Skills, Sword Armour, Black Thunder Blade, Faster Bond Growth; on only for a Black Cat line player holding the Shinso sword as its wielder.
**Shared file:** one line appended in `shishou/ShishouService` (after a successful spell). **REPLACED:** nothing. Each buff and number is in `anime_multiverse/black_cat_race` (`swordBond=false` = off).
**Admin:** `/blackcat ready <player>` clears the waits; `/blackcat status` shows "sword bond on". **Cost:** nothing ticks of its own; a wielder check on hits, deeds and the 2 s upkeep; at most 8 arc packets per awakened sword hit.
**Own reading:** Twin Cast boosts the next ordinary melee hit; the self-test only checks the bond is off without the sword. **Not seen in a game, and the bond was never exercised with the sword in hand.**

## Slice 6: advancements and docs

**NEW:** tab "Reincarnated as a Sword" (`sword/`, 8 advancements, the shared tab background: `AdvancementLayoutTest` requires one for every tab, so rule 24's "own background" is not met), spec `tools/quests/spec_blackcat.py`; write only these with `python tools/fran_race/gen_sword_tab.py`.
**Shared files (appended):** `spec_adv.py`, `adv_layout.py`, `gen_advancements.py` (owned dir), the two advancement tests. **REPLACED:** nothing. **Not done:** quest-book entries; nothing seen in a game.

## The whole lane, for the owner and admins

- Six races (see round 2): Black Cat -> Shadow Cat -> Black Tiger -> Storm Tiger -> Celestial Tiger -> Thunder Sovereign. Cat ears and tail; lightning traits; Black Thunder Awakening from the Celestial Tiger on; five sword bond buffs while wielding the Shinso sword.
- Commands (permission 2): `/blackcat status|race|deed|evolve|ready`. Game rule `animeMultiverseBlackCatFastEvolve`. Settings: `config/anime_multiverse/black_cat_race.toml`; looks: `anime_multiverse/black-cat-client.toml`.

## Owner fixes after 7.37.0

- **Fixed:** Blackbolt Step moved zero blocks when looking down (the dash hit the floor); it now runs level on the ground, climbs one block, and uses no wait if it cannot move. The skill is now learned without a magicule price.
- **REPLACED (looks only):** Black Thunder aura, awaken strike, step trail, jump arc and Thunder Fang are drawn by `vfx/client/layer/BlackThunderLayer` (5 new `VfxShape`s, appended). Old effects back with `awakeningCustomLook = false`. **Cost:** at most 2,000 vertices per effect; aura one packet a second per awakened player. Not seen in a game.

## Owner round 2: six evolutions, new looks, small display (evolutions and numbers approved; looks approved)

- **NEW:** three races `shadow_cat_beastkin`, `storm_tiger_beastkin`, `thunder_sovereign_beastkin` between and after the old three (old ids unchanged, so saved players keep their race). A rank is 1 to 6; traits still go by step
  (1 = ranks 1-2, 2 = ranks 3-4, 3 = ranks 5-6). The last rank needs a True Demon Lord or True Hero; the Celestial Tiger no longer does. Awakening lasts 45 s for a Thunder Sovereign. **Names and numbers of the new ranks are our own, not canon.**
- **NEW:** three advancements (`sword/shadow_cat`, `storm_tiger`, `thunder_sovereign`, event `blackcat.rank`); the three races are in the `tensura:beastfolk` tag.
- **REPLACED:** race names shortened for Tensura's menu (Black Cat, Black Tiger, Celestial Tiger). Ears and tail reshaped, with springs: the tail lags behind turns, jumps and stops, the ears lie back in a run or fall.
- **REPLACED:** black thunder effects v2: solid lit blocks with violet edges and a tiger of lightning (`BlackThunderLayer`, `BlackThunderTiger`, `OrderMesh`); skill icon (`tools/fran_race/gen_icon.py`). `awakeningCustomLook = false` still gives the first effects.
- **REPLACED:** the sword's dagger form is one blade with one point, shown as "Dagger" (id and order unchanged); its item icon follows. The old mesh is in git history only, no setting.
- **NEW:** small Shinso display (`SystemHud.compact`, ring with the sword's level and three thin bars). `compactShinso = false` in `anime_multiverse/multiverse-client.toml` gives the **KEPT** old panel.
- **Cost:** at most 27 cubes and one spring step (10 floats a player) per Black Cat in view, none past 64 blocks; at most 2,000 vertices per thunder effect, 8 full ones a frame, one bolt past 48 blocks; no new packets.
- **Admin:** `/blackcat race <player> 1..6`, `evolve`, `status` (rank and id), `deed`, `ready`. Picture run: commit tokens `[clientshot] [shot-blackcat]`.
- **Seen in a game (screenshot run):** the first run showed the awakening tiger and the step trail covering the caster's own third-person camera; the tiger now forms over her head, turned to the viewer, and every piece thins out near a camera. The preview has the caster's own cameras now (`*_own_*` scenes).
- **Models:** ears, tail and dagger are script-made (fallback: no Blender or Blockbench in the session).

## Owner round 3: six race skills, our ears and tail with TR Nightmares (numbers approved)

- **NEW:** one skill a rank, kept on evolving (`blackcat/BlackCatArts`, `skill/BlackCatArtSkill`, `skill/BlackCatSkills.ARTS`): Cat Reflex (10% dodge, at most every 2 s), Shadow Prowl (press: unseen 8 s, first hit +50%, 30 s wait),
  Predator's Mark (+5% a hit in a row on one foe, up to +25%, lost after 10 s), Storm Charge (a charge per 10 blocks sprinted, up to 3, 6 lightning damage each, 15 s), Celestial Roar (press: Slowness II and Weakness I on foes in 8 blocks, 5 s,
  45 s wait), Sovereign's Domain (while awakened the nearest foe in 10 blocks and in sight takes 8 a second). Our own choices, not in the approved table: 10 blocks a charge, 15 s and 10 s until lost, bosses still see a prowling cat.
- **NEW:** Cat Instinct, Tiger Instinct and Celestial Instinct: three entries in the skill menu that only name the traits the line already had. All nine have an icon (`tools/fran_race/gen_skill_icons.py`) and a description.
- **NEW:** seven effects in `BlackThunderLayer` (`CAT_*` shapes, appended), six advancements in the "Reincarnated as a Sword" tab, slit pupils on the gold eyes of ranks 5 and 6.
- **NEW:** with TR Nightmares installed the line wears our ears and tail (`mixin/NightmareCosmeticsMixin`: its two default beast cosmetics are not offered to our six races, everything else of theirs stays; the races keep the beastfolk tag).
- **KEPT, settings** (`config/anime_multiverse/black_cat_race.toml`): `raceSkills = false` = no race skills; `replaceNightmaresEars = false` = TR Nightmares' ears and tail (ours hide by themselves); every number above has its own line.
- **Cost:** server: a few numbers per player of the line, one distance a tick from rank 4; one effect packet a second while charges are held, one or two a second in the domain, one a marked hit; a roar or prowl searches once and touches at most
  24 foes, the domain at most 8 sight checks a second. Client: at most 400 quads an effect, 8 full ones a frame, one bolt past 48 blocks.
- **Admin:** `/blackcat race <player> 1..6` gives the skills of a rank, `/blackcat ready <player>` ends every wait and fills Storm Charge, `/skilltest` covers all nine, and each of the six has its own game rule (`animeMultiverseUseCatReflex` and so on; off = it does nothing). Self-test `blackcat.skills`. Picture run: `[clientshot] [shot-blackcat]`, with
  TR Nightmares in the client: add `[with-nightmares]`.
- **Made by script:** icons and effects (no Blender or Blockbench in the session).
- **Seen in a game** (client run in the session, TR Nightmares 1.0.6.6 + Nightmare Utils 0.1.0 + AkoTheEvil's Skill Tree 0.4.0.0 + Tensura 2.0.1.5; pictures `docs/previews/ingame/blackcat_*`): our ears, tail and eyes replace theirs,
  all six skills draw, the skill page lists them. **Changed after the pictures:** Shadow Prowl now also hides the charges and the aura, and the domain does not strike while prowling (both gave the player away);
  the roar's pale ring of blocks became sharp crescents. **TR Nightmares 1.0.6.6 crashes at load with Tensura 2.0.1.0** (its own mixin needs 2.0.1.5): `[with-nightmares]` swaps the version for that run only, the project still builds against 2.0.1.0.
- **Not seen:** movement, sound, feel, two real players at once. The dodge picture sends the effect directly; the dodge rule itself is covered by the self-test.
- **REPLACED (names only, owner's request):** Tensura's list cuts a name after 14 letters, so Black Thunder Awakening -> Black Thunder, Predator's Mark -> Predator Mark, Celestial Instinct -> Sky Instinct, Sovereign's Domain -> Thunder Domain.
  Ids, icons, saves and game rule ids are unchanged (`animeMultiverseUseSovereignsDomain` and so on). `BlackCatRulesTest` guards the length.
- **Fixed, the buggy tail:** its springs ran while drawing, and Tensura's portrait on the display (and the inventory) draws the player again, one tick ahead and turned to the viewer: every frame kicked the springs and the next one threw
  them away (measured in the client: 200 resets and 244 snaps over 0.15 rad in 687 frames, also standing still). They now run once per game tick (`client/blackcat/CatSway`) and drawing only reads them: 0 resets, and no part may move more than 0.25 rad a tick (found by the test: a jump turning into a fast fall still jerked the lift).
  Limits per third so the tail cannot curl through the body; seated it lies over the back of the mount instead of passing through it; the ears use the same clock. Test `CatSwayTest`.
  **Cost:** one spring step per Black Cat within 64 blocks per tick (was: per drawing). Picture run: `[clientshot] [shot-cattail]`, pictures `docs/previews/ingame/cattail_*`.
- **Fixed, the tail while swimming, crawling or gliding:** it stood straight up and curled towards the head (into the open elytra); it now trails behind, just above the legs. With a folded elytra it comes out between the two wings.
  Same cost as above. Crawling checked in a one block gap: the tip stays under the roof. Pictures `cattail_12` to `cattail_22`.
- **TR Nightmares is optional:** not in `neoforge.mods.toml`, the mixin is `@Pseudo` with `require = 0`; the server smoke test and the client pictures of the tail ran without it.
- **Fixed, the server check that failed now and then (`hero.weapon.bow`, "does not find the husk eight blocks ahead"):** a new player starts turned by a random 0 to 6.28 degrees and the aim follows the head, but the test only straightened
  the body (`setYRot`). From about 5.35 degrees on the shot passes the husk, so about 15 % of runs failed, on any branch (13 of the recent runs looked at). `SelfTests.player` and `standIn` now always hand out a player that looks exactly
  south, which steadies every self-test that uses them. Test code only: the bow itself was never wrong. Checked by sweeping the head from 0 to 6.3 degrees on a server: hit up to 5.3, miss from 5.4.
- **The other checks that failed now and then (looked at every failed server run since 17 December, and at the first tries of runs that were started again):**
  - **REAL BUG, fixed: `avatarpath.wear`, "Projection did not take everything back".** Some skills hand out another one when they are learned (Seeker: Law Manipulation, Oppressor: Gravity Manipulation, Martial Master: Heavenly Eye, Heat + Cold
    Resistance: Thermal Fluctuation Resistance). Projection and Possession took back only what was on their own list, so the player kept the second skill for good. About one avatar in seventy is born with such a Unique Skill. Now everything the
    lending added goes back (`AvatarGrowth.gained`, also used by the avatars' Power Lending); the test always lends Seeker, so it covers this every time. Checked on two servers with the same test: old code fails, new code passes. Skills a player
    already kept from before the fix are not taken away. Cost: two walks over the skill list per use of the power, nothing per tick.
  - **The server that never starts (`boot`, 6 runs): cause found, it is not the mod.** The game was never launched: Gradle was still downloading libraries and Maven Central answered "429 Too Many Requests". Proven for the last two runs; the four older
    ones look the same. `smoke.yml` now uses Google's public copy of Maven Central (`tools/ci/central_mirror.gradle`) and saves its downloads per branch. `build.yml` (jar and release) and `clientshot.yml` use the same copy (`docs/labyrinth/mega_ci.md`).
  - **Already fixed by the other lanes, none has come back since:** `avatarpath.load`, `tower.choice`, `magic.soul_corpse_cast` (a stand-in is born with a random amount of magicules, sometimes too few to learn the skill), `avatarpath.wear` "never arrived" /
    "landed only 1 block away" (slow land, open water), `enc.roll` (a squad may pass the encounter's budget), `lag-note`.
- **Fixed, a check that always passed without testing (`skill.reset_guard`, the Reset Scroll protection):** the stand-in had too few magicules to learn the grimoire, so no scroll was ever tried; it also had no race, and Tensura's scroll leaves
  somebody without a race alone. Now it learns for free, is a Human, and every reset that runs also has to remove an ordinary Tensura skill (Strength), or the test fails. Result on a server: the grimoire is kept and switched off by all three resets;
  with the protection broken on purpose the test fails. Test code only: the protection itself was right and is unchanged.

## Black Thunder Awakening, the new look (the owner said "Build this Awakening" after the film)
- **NEW:** sound `black_cat.awaken` (5 s, made by `tools/fran_race/gen_awakening_sound.py`, nothing recorded or bought): storm, six strikes, the growl that swells, the roar, the pour. The world goes darker for everybody within 56 blocks
  (full within 32) while the storm gathers, less at night. The cat's arms gather and are thrown open at the roar. Clips in the real client: `[clientshot] [shot-blackcat-film]`.
- **REPLACED (look only):** `BLACK_THUNDER_BURST` and `BLACK_THUNDER_AURA`: `vfx/client/flow/ThunderAwakening` (sigil, strikes, twister, roar, pour, aura), `ThunderTiger` (the sculpted head), `ThunderFlow` (where it stands, room, light, arms, sound), on `MagicMesh`.
  The server sends the burst for 80 ticks instead of 36 and fixes the place; damage, cost, cooldown and the length of the state are unchanged.
- **KEPT:** the older look, with client setting `visual.flowingMagic` off; the server setting `awakeningCustomLook` off = Tensura's effects as before.
- **How it behaves:** the tiger stays where it was called, its lightning runs after a cat that moves on; under a low ceiling all of it shrinks (down to 40%); in first person it plays a few blocks ahead, turned and bowed so that the face shows, nearer when a wall is close. The game's own clouds go dark too (`StormCloudMixin`, client).
- **Cost, worst case:** server: one packet per awakening and one per second for the aura (as before), players within 96 blocks. Client: at most 2,411 faces for the first awakening of a frame, 1,539 each for the next two, 1,467 for each further one,
  less from 32 and 56 blocks away, all inside the perf budget (`planCost`); aura 568 faces for the first four, less for the rest (292), 203 in your own eyes; four block looks once per awakening; one screen-wide quad while it is dark. Checked by `ThunderAwakeningTest`.
- **Admin:** `/blackcat race @s 6` gives the skill, `/blackcat ready @s` ends its wait, `/skilltest` covers it; nothing new was needed.
- Film from before it was built: `docs/owner/fran_race/awakening_film.mp4`; `tools/fran_race/awakening_film/` now runs the mod's own classes.
- `4bc99a09f` (jar build and screenshot run take libraries from Google's copy) is still not merged into main.

## Black Thunder Fang in its new look (owner's yes to the preview film `docs/owner/fran_race/fang_film.mp4`)
- **NEW:** `vfx/client/flow/ThunderFang.java` (four long fangs in a jaw of storm, outlined by lightning, filled from the root; shut at tick 7.5, three beats, torn loose at 21, gone at 31; bite marks on chest and back until the foe can heal again). It follows the foe,
  turns the marks with its body, fits its size (a spider to a giant) and goes out when the foe dies or turns invisible. The claw arm is thrown forward (seen by others and in third person). Sound `black_cat.fang` with subtitle (`tools/fran_race/gen_fang_sound.py`).
  `StormFogMixin`: far clouds now go dark with the sky too (the game set the fog colour anew right before the clouds, so the awakening's first try did nothing). `ThunderFangTest`, recording token `[shot-blackcat-fang]`.
- **REPLACED (look only):** `BLACK_THUNDER_FANG`. Damage 30 at the press, 5 s without healing and 12 s wait are unchanged; the jaws shut 0.35 s after the press on purpose.
- **KEPT:** the older tiger head with `visual.flowingMagic` off; the borrowed slash with `awakeningCustomLook` off.
- **Cost, worst case:** 2,176 faces for the first bite in a frame, 1,232 for the next two, 934 for the rest, 60 for the marks (400 vertices planned); one packet a bite, as before (it carries the foe's and the cat's id). No new server work. The light dims by at most 30 % for
  1.5 s within 16 blocks.
- **Admin:** nothing new needed: `/blackcat race <player> <rank>`, `/skilltest` for the waits.
- **Not done:** the hand in first person does not strike; the sound was measured, not heard; two real players untested.

## Blackbolt Step in its new look (owner's yes to the preview film `docs/owner/fran_race/step_film.mp4`)
- **NEW:** `vfx/client/flow/ThunderStep.java`: a black cat shadow with gold eyes stays behind and falls apart, the bolt runs from paw print to paw print, every foe that was hit is clawed (the marks go with it and fit its size), a slide with three slashes at the end, the prints
  cool until tick 26. The prints lie on the ground that is there (one block up or down); with none in reach it runs on air. In your own eyes lightning tears past and the slashes stand where you look, nearer when a wall is close. The cat has no body for its three ticks as lightning
  (drawing only: it can be hit) and lands low with the right claw thrown. Sound `black_cat.step` with subtitle (`tools/fran_race/gen_step_sound.py`). `ThunderStepTest`, recording token `[shot-blackcat-step]`.
- **REPLACED (look only):** `BLACK_THUNDER_STEP`. 8 blocks, 10 damage, 4 targets, 3 s wait are unchanged; the server still moves the cat and deals the blow at the press.
- **KEPT:** the older bolt with `visual.flowingMagic` off; the borrowed spear with `awakeningCustomLook` off.
- **Cost, worst case:** 2,388 faces for the first step in a frame, 1,485 for the next two, 1,359 for the rest, for 26 ticks; one packet a step, as before (it lasts 26 ticks instead of 12 and carries the cat's id). On each client that sees it: seven block looks and one search for
  entities along the way, once a step. No new server work.
- **Admin:** nothing new needed: `/blackcat race <player> <rank>`, `/skilltest` for the waits.
- **Not done:** the hand in first person does not strike; the sound was measured, not heard; two real players untested.

## The jumping lightning in its new look (owner's yes to the preview film `docs/owner/fran_race/pounce_film.mp4`)
- **NEW:** `vfx/client/flow/ThunderPounce.java`: out of the foe that was hit a small panther of black lightning leaps to the next one, lands on it after 4 ticks and claws it, its trail burns off until tick 14. It goes to where that foe is by then, fits the space between them, and its marks fit the
  foe. Storm Charge lets go with the same shape: a larger panther from the cat to the foe (in your own eyes from the lower right). `ThunderPounceTest`, recording token `[shot-blackcat-pounce]`.
- **REPLACED (look only):** `BLACK_THUNDER_ARC`. The blow still lands at once; 6 damage to one foe within 3 blocks, 12 to three within 4 with the sword bond, and Storm Charge's damage are unchanged.
- **KEPT:** the older bolt with `visual.flowingMagic` off; the borrowed arc with `awakeningCustomLook` off.
- **Cost, worst case:** 434 faces for each of the first three pounces in a frame, 294 for the next five, 244 for the rest, for 14 ticks (planned 1,800 vertices, 900 past 32 blocks); one packet for each foe it jumps to, as before (at most 3, never more than 8). No new server work, no block looks.
- **Admin:** nothing new needed: `/blackcat race <player> <rank>`, `/skilltest` for the waits.
- **Not done:** it has no sound of its own; two real players untested.

### Blackbolt Step, after the first real-game recording
- **FIXED (your own view only):** the preview was drawn with a 44 degree view and the game's is about 90 to 100, so the three slashes came out at about a fifth of the approved size. They now stand nearer (1.5 blocks at most) and fill about a third of the view, as in the film. Gone from your own view: two columns of dark smoke and the ground ring, which only smeared the lower edge. Others still see the ring. Fewer faces than before, nothing else changed.

## Thunder Domain in its new look (owner's yes to the preview film `docs/owner/fran_race/domain_film.mp4`)
- **NEW:** `vfx/client/flow/ThunderDomain.java`: when the tiger has come down a bolt runs from the cat to the edge of its reach and closes a ring of black lightning, low black fire on it, two lightning panthers run along it inside and leave cooling prints. Each strike: a small storm with
  gold eyes above the foe, a bolt out of it, a paw burnt into the ground. The ring lies on the ground that is there (up to 3.6 blocks up, 4.5 down; over an abyss or inside a wall as high as the cat stands), glides after the cat and stays down when it jumps. The storm hangs lower under a
  roof and higher over a giant; a foe in the air gets no paw. `ThunderDomainTest`, recording token `[shot-blackcat-domain]`.
- **REPLACED (look only):** `CAT_SOVEREIGN_DOMAIN`, `CAT_SOVEREIGN_STRIKE`. 8 damage to the nearest foe in sight within 10 blocks once a second is unchanged.
- **KEPT:** the older spikes and bolt with `visual.flowingMagic` off (14 ticks as before).
- **FIXED:** the jumping lightning out of your own body (Storm Charge) no longer shows a white scribble at the lower right.
- **Cost, worst case:** domain 1,190 faces for the first of a frame, 718 for the next two, 590 for the rest; strike 656 for the first two, 341 for the next four, 260 for the rest, for 20 ticks. Packets as before: one a second for the ring, one for a strike (20 ticks instead of 14, carries the
  foe's id). On each client that sees it: 48 places looked at once when it opens, then 6 a tick for the first three domains within 48 blocks and 1 for the others (at most two block looks each); two block looks a strike. No new server work.
- **Admin:** nothing new needed: `/blackcat race <player> <rank>`, `/skilltest` for the waits.
- **Not done:** it has no sound of its own (a strike keeps the thunder sound); two real players untested.

## Cat Reflex in its new look (owner's yes to the preview film `docs/owner/fran_race/reflex_film.mp4`)
- **NEW:** `vfx/client/flow/CatReflex.java`: she sways aside at the hips, the blow cuts the shadow that stayed, the halves pour down like ink and land as a small black cat with gold eyes; it looks at the foe, runs round her and slips into her shadow, wherever she is by then (at most six blocks on). In
  your own eyes the shadow stands aside so that you still see the foe. It takes the side with more room, draws in near a wall, lands on the ground that is there (up to 3 blocks down) and fits her size. `CatReflexTest`, recording token `[shot-blackcat-reflex]`.
- **REPLACED (look only):** `CAT_REFLEX`. 10 % chance, at most every 2 s, no damage from the blow: unchanged. The swish sound is the one it had.
- **KEPT:** the older shadow of blocks with `visual.flowingMagic` off (14 ticks as before).
- **Cost, worst case:** 201 faces for the first three of a frame, 192 for the next five, 189 for the rest, for 25 ticks (planned 1,000 vertices). One packet a dodge, as before (25 ticks instead of 14, carries the cat's id). On each client that sees it: at most five block looks, once. No new server work.
- **Admin (new):** `/blackcat reflex <player>` shows the look at once, without the luck and the wait (it protects from nothing). `/blackcat ready` ends the wait as before.
- **Not done:** it has no sound of its own; two real players untested.

## Shadow Prowl in its new look (owner's yes to the preview film `docs/owner/fran_race/prowl_film.mp4`)
- **NEW:** `vfx/client/flow/ShadowProwl.java`: her shadow spreads and rises round her like black water, she sinks into it, two gold eyes blink and it closes. While she is unseen, dark edges move round her own view (only hers; they end with the first blow or when the invisibility ends in any other way).
  At the first blow the foe's own shadow gets up behind it as a great cat and claws it; it fits the size of the foe, the ceiling and the room behind it. `ShadowProwlTest`, recording token `[shot-blackcat-prowl]`.
- **REPLACED (look only):** `CAT_SHADOW_PROWL`. 8 s unseen, +50 % on the first hit, 30 s wait, the sound: unchanged. The great cat does no damage of its own.
- **KEPT:** the older look with `visual.flowingMagic` off (claws of shadow at the start; no edge, no great cat).
- **To know:** the server makes her invisible at once, as before; with the new look other players still SEE her body for the 13 ticks (0.65 s) in which she sinks. Drawing only, foes lose her at once. The shadow goes with her until she is gone, then it stays behind.
- **Cost, worst case:** going in 602 faces for the first two of a frame, 360 for the next four, 312 for the rest, 24 ticks; the first blow 441 / 368 / 354 for 18 ticks (planned 2,600 vertices). The edge 240 flat faces, only on the player's own client. One packet at the start as before and ONE NEW packet at the first hit (one per prowl, so at most one in 30 s a player); two or three block looks once each. No new server work a tick.
- **Admin:** no new command: `/blackcat ready <player>` ends the wait, `/blackcat race <player> 2` gives the rank, a hit shows the great cat.
- **Not done:** no sound of its own; two real players untested.

## Predator Mark in its new look (film `docs/owner/fran_race/mark_film.mp4`, approved by the owner)
- **NEW:** a paw of black lightning is burnt into the foe, one piece for every hit that counts (the first hit gives none, as before): the pad, then four toes; empty places are thin outlines. The fifth piece makes it whole: gold, the foe cracks, four claws, a cat's eye in the pad that blinks. Every later hit makes it flare. It stays as long as the mark holds and falls to ash when it is lost (another foe, `markSeconds` over, the foe dies).
- **REPLACED:** the look of Predator Mark only (the slashes). Rules, numbers and the skill text are unchanged.
- **KEPT:** the older slashes with `visual.flowingMagic` off, 18 ticks as before.
- **To know:** it always looks at the viewer, stands in front of the foe's arms but never past a wall, and gets smaller close up so your view stays free. Not drawn on an invisible foe, nor in the marked player's own first-person view. Two cats on one foe: you see your own mark, else the newest. With `markMax` under 5 the paw never becomes whole, as the older ring did not.
- **Cost, worst case:** one running effect for each cat (a new hit ends the last one). At most 672 faces in the 12 ticks after a hit, 464 while it stays; the first two of a frame in full, the next four with half the detail, the rest a fifth (planned 2,800, then 2,000 vertices). At most one short block look a frame for each drawn mark. One packet a hit as before; the hit that changes prey now sends one tiny packet (it sent none), so never more than one a hit.
- **Admin:** no new command: `/blackcat race <player> 3` gives the rank, then hit one foe six times.
- **Not done:** no sound of its own; two real players untested.

## Storm Charge in its new look
Approved from `docs/owner/fran_race/storm_film.mp4` ("Build this Storm Charge").

**NEW:** every charge is one more tail of black lightning. Two bolts climb from her feet, the tail shoots out behind her. The tails hang on her body as it is drawn, so they go with a sneak, a swim and a glide; they stream back while she runs and fan out when she stands. In her own view their tips stand at the lower left edge, inside whatever field of view is set. The next hit lets them go: one after the other they lash over her shoulders into the foe.
**REPLACED:** only the look (the blocks of thunder round the hips).
**KEPT:** rules, numbers and texts (a charge every 10 blocks sprinted, up to 3, 6 lightning damage each, gone 15 seconds after she stops); the panther that jumps to other foes; the older look with the client setting `visual.flowingMagic` off.
**To know:** a new tail shows the moment it is earned, not at the next full second. Nobody sees the tails of a cat that is invisible or in Shadow Prowl.
**Cost:** still one small packet a second to players nearby, one more per charge earned and one per hit that lets them go. No entities, no world scans. Per frame at most 121 faces with one tail, 271 with three, 721 with nine (the most the setting allows); the hit 177 / 529 / 1060 for less than a second; far away or in a crowd about 190 / 310 with three.
**Admin:** nothing new: `/blackcat race <player> 4`, `/blackcat ready <player>` fills the charges.
**Not done:** no sound of its own for the lash; two real players at once are untested.

## Celestial Roar in its new look (built in)

**REPLACED (look only):** Celestial Roar. She calls, stars light up one after the other and lightning joins them into the head of a tiger with the night in it; the eyes open, then the jaws (0.55 s after the press). The voice rolls over the ground as far as the skill reaches and follows hills. To every foe that is held a star flies out of the head and closes a chain of five stars round it; one goes out each second, the last when the slow and the weakness are over. Film of the preview: `docs/owner/fran_race/roar_film.mp4`.
**KEPT:** rules, numbers, texts and the sound (8 blocks, 5 seconds, 45 seconds wait, at most 24 foes); the older look with the client setting `visual.flowingMagic` off.
**To know:** the head turns to whoever is watching. In her own eyes it stands in front of her, the way she looked when she pressed; nearer and smaller before a wall or under a low roof. The slow and weakness start on the press, the star arrives about 0.7 s later. No chain on a foe the skill cannot weaken, and none is drawn on somebody invisible. A chain goes out with its foe.
**Cost:** one small packet for the head and one for each foe held (at most 24), once in 45 seconds for each cat, to players nearby; they count in the packet budget of a tick. No entities. When it starts each client looks for the ground at 48 places and for room with a few looks, once. Per frame at most 1307 faces for the first roar for 38 ticks, 986 for the next two, 874 after that and far away; a chain at most 185 (the first six), 91 (the next ten), 81 (the rest).
**Admin:** nothing new: `/blackcat race <player> 5`, `/blackcat ready <player>` clears the wait. Recording: commit token `[shot-blackcat-roar]`.
**Not done:** no sound of its own; two real players at once are untested.

## Own sounds for the other seven skills (built in)
The owner heard them in `skill_sounds_film.mp4` (laid over recordings of the real game) and said "Build these sounds".
- **NEW:** 16 files in `sounds/black_cat/` (about 240 KB), made from nothing by `tools/fran_race/gen_skill_sounds.py` (no recording, no ElevenLabs, nothing taken from anywhere; a re-run writes the same bytes), 14 sound events with subtitles (`BlackCatRules.SOUNDS`, `NUSounds.BLACK_CAT`): `reflex`, `prowl`, `prowl_hit`, `charge_1..3`, `lash_1..3`, `domain`, `roar`, `pounce`, `mark`, `mark_full`. The first blow out of Shadow Prowl, the panther and the mark had no sound before.
- **REPLACED:** the borrowed game sounds of Cat Reflex, Shadow Prowl, Storm Charge (gained, let go), Thunder Domain's strike and Celestial Roar. The roar now comes when the jaws open and is heard 40 blocks away (before: 19).
- **KEPT:** with `visual.flowingMagic` off the older look keeps its older sounds (`BlackCatClient.older`). Rules and numbers unchanged. The Awakening, Fang and Step sounds unchanged.
- **Cost:** the server sends as many sound packets as before, and one more for the first blow out of Shadow Prowl. The panther and the mark are played by the client with their effect, without a packet; the panther at most once a tick and only within 16 blocks.
- **Particles on Minimal:** the pictures are off there, so the panther and the mark are silent; all others are heard.
- **Checks:** `BlackCatSoundsTest`; recording token `[shot-blackcat-sounds]` plays every skill at full speed, new and older look, and writes what the game really plays into `clientshot/heard.ogg`.
- **Admin:** nothing new: `/blackcat race <player> 5`, `/blackcat ready <player>`, `/blackcat reflex <player>`.
- **Not done:** Thunder Domain's ring has no opening sound (the Awakening's sound plays there); two real players at once are untested.

## The sword bond gets its first look (built in)
The owner saw `docs/owner/fran_race/bond_film.mp4` and said "Build this Bond". Draft: `tools/fran_race/bond_draft/`.
- **NEW:** `vfx/client/flow/SwordBond.java` (the pictures) and `BondFlow.java` (where they stand), effect shape `CAT_SWORD_BOND`, `SwordBondTest`, recording token `[shot-blackcat-bond]`.
  - **She takes the sword:** its blue light and her violet lightning meet in her hand and climb the blade together. At most once in 30 seconds.
  - **Twin Cast:** the sword leaves a double of light at her shoulder (for herself: in the free hand). Her next blow is answered by it: two cuts make one cross, and the double goes home into the blade as light. Not used in time, or the sword put away: it is called back.
  - **Sword Armour:** the plates of the sword's own armour fly out of the blade and close round her, without the helmet. A blow lights up a shield in the shape of the blade. At the end the plates fly back.
  - **Black Thunder Blade:** awakened, the black thunder makes the blade longer and each blow leaves a black moon. The jumps stay the panthers.
- **REPLACED:** nothing. The bond had no picture, only one line of text (it stays).
- **KEPT:** all rules, numbers and texts. With the client setting `visual.flowingMagic` off nothing is drawn, as before.
- **To know:** the light sits on the sword as it is really drawn, so it goes with every swing, in either hand and in every form of the sword (the shield uses the usual place). In the sword's own Armour form the plates are not drawn a second time. Nobody sees any of it on somebody invisible.
- **Cost:** the server sends one small packet when something begins, at most one in 8 ticks for blows on the armour, at most one a tick for the moon (a sweep leaves one), one a second while the awakened blade burns; to players nearby, inside the packet budget of a tick. No entities, no world scans, nothing ticks. Per frame at most 400 faces of light for one picture, 836 for the second in which the plates fly; the double adds the mesh of the sword (about 720 faces, the first three of a frame, within 48 blocks), the armour 21 boxes drawn twice (within 48 blocks). There is one such sword in a world.
- **Admin (new):** `/blackcat bond <player> take|twin|cross|armour|blow|moon|blade` shows one picture without its rule. As before `/blackcat race <player> <rank>` and `/blackcat ready <player>` (ends the waits).
- **Not done:** two real players at once are untested (its sounds: next section).

## Own sounds for the sword bond (built in)
The owner heard them in `bond_sounds_film.mp4` (laid over recordings of the real game) and said "Build these sounds".
- **NEW:** 11 files in `sounds/black_cat/` (about 160 KB), made from nothing by the `bond_*` recipes of `tools/fran_race/gen_skill_sounds.py` (no recording, no ElevenLabs; a re-run writes the same bytes), 9 sound events with subtitles (`BlackCatRules.SOUNDS`): `bond_take`, `bond_twin`, `bond_home` (the double goes back), `bond_cross`, `bond_armour`, `bond_guard` (a blow on the armour), `bond_off`, `bond_moon`, `bond_blade`. The sword is one clear note of steel (a D), the cat is what crackles and growls under it.
- **REPLACED:** nothing, the bond was silent. **KEPT:** rules, numbers, texts, looks, all other sounds. With `visual.flowingMagic` off the bond is not seen and not heard.
- **Cost:** no packet more: `BondFlow` plays each sound on the client with its picture, once. Heard within 16 blocks. A blow on the armour at most once in 8 ticks, a moon at most once a tick, the blade once for each awakening. The burning blade itself is silent.
- **Admin:** `/blackcat bond <player> take|twin|cross|armour|blow|moon|blade` shows the picture and now plays its sound (`bond_home` and `bond_off` come at the end of `twin` and `armour`).
- **Checks:** `BlackCatSoundsTest` also reads `BondFlow`; `[shot-blackcat-sounds]` plays the bond after the skills; recorder clip `14_take_blade_awakened`.
- **Not done:** two real players at once are untested; the sounds were measured, not heard, by the one who made them.

## Quest book pages (built in)
The owner saw `quest_page_preview.png` and `quest_page_texts.png` (the real FTB Quests book) with the reward table and said "Yes".
- **NEW:** chapter "The Black Cat" in the quest book, the last one of The Journey: 18 quests (start, six ranks with their needs, six race skills, Black Thunder, Death's Edge, three sword bond quests). Its own painted page (`textures/gui/quests/black_cat.png`, 2 MB) and six rank icons (`black_cat_1..6.png`), painted from nothing by `tools/fran_race/gen_quest_page.py`. The texts are in `tools/quests/spec_q_blackcat.py`; the painter reads the places of the quests from there.
- **NEW in the generator:** icons from the mod's own pictures (`tex:...`), a picture behind a chapter (`c.image`), hidden lines (`c.hide_lines`). Used by this chapter only.
- **REPLACED:** nothing. **KEPT:** all other chapters, ids and progress; no new advancements (the 17 of the `sword/` tab are used).
- **Rewards (approved):** start 25 XP; ranks 1 and 2 20 XP each; ranks 3 to 5, Black Thunder and the bond 50 XP and a Journey Cache each; Thunder Sovereign 100 XP and a boon to choose; the other nine, optional, 15 XP each.
- **Fixed:** `gen_quests.py` stopped with 406 errors since the mod's prefix was renamed (it cut 6 letters off every advancement name).
- **Fixed (found in the game test):** a rank passed within 2 seconds, set by an admin, or left behind before the middle ranks existed never got its advancement, so the quests after it would have stayed locked. Being at a rank now also counts every rank below it, once (`BlackCatTraits.upkeep`; at most 9 small looks per Black Cat every 2 seconds).
- **For servers:** a book that is already installed gets the chapter with `/anime_multiverse quests update`, nothing else (it reloads the quests itself).
- **Cost:** none on the server beyond FTB's own quests; one picture is drawn while the page is open.
- **Admin:** `/anime_multiverse quests install|update|status`, `/blackcat race <player> <rank>`, `/ftbquests change_progress <player> complete|reset <id>` (to finish the start quest use the id of its tick, `4036784C40FDF991`: finishing the quest itself by command does not wake the quests after it, that is how FTB works; a player's click does).
- **Seen in the game** (`quest_page_ingame.jpg`): installed with the mod's own command, set to rank 6, start ticked: all six ranks completed and their rewards were ready.
- **Every ability quest done in the game** (`quest_abilities_ingame.jpg`; new world, survival, real slot keys, real blows, real husks): the start quest by its click, Cat Reflex, Shadow Prowl, Predator Mark, Storm Charge, Celestial Roar, Black Thunder, Thunder Domain, Death's Edge, the bond, Twin Cast and Sword Armour each ticked their quest and paid its XP. Set by command: the rank, the skills in the slots, the deadly blow, the low health, the sword's level and its opened ability.
- **Twin Cast needs a cast the new sword does not have:** the right click of a fresh Shishou throws him, which is no cast. The earliest way is level 10 with Defence bought (5 of the 25 points a wielder starts with): the Multilayer Barrier counts. Black Lightning (level 50, Offence) was tried too. The quest says it now (owner: "Add the hint"); a book that is already installed gets the line with `/anime_multiverse quests update`.
- **Checks:** `QuestPackTest` (new: every picture the pack names exists), `validate_snbt.py`.
- **For the main chat:** `gen_quests.py --check` still names `chapters/magic_mastery.snbt` and `lang/en_us.snbt`: the spec of Magic Mastery was changed and its pack never made again (5 texts, task ids and xp of the Mirror branch). Left as it is; a plain run of the generator would bring it in.
- **Two real players** (`quest_two_players_ingame.jpg`; a dedicated server and two real game clients; teams made with the normal `/ftbteams party` commands, no operator):
  - Apart: a tick, a rank or a blow of one never touches the page of the other, also side by side on the same foe. Rewards of quests that are not done are refused; claiming three times pays once.
  - In a team: joining puts both pages together; what one does ticks for both; each gets the own XP, cache and boon once (each picks the own boon). What one does while the other is away is there, paid once, when the other comes back.
  - Leaving a team: the player keeps what they did themselves and loses what only the others did; taken rewards stay taken, also after joining again. All of it was still there after a server restart.
  - A team mate also gets the rewards of ranks they do not have themselves. That is how FTB Quests treats every chapter of the book.
  - `quests update` with both online: the new text shows, progress and claims stay.
- **Fixed (found in the two player test):** our message after `quests install|update`, the docs and the pack's README told admins to run `/ftbquests reload`. That form also reads the saved progress again: what was done since the last save is lost, ticks again and pays its rewards a second time. They now say `/ftbquests reload quests`, the form our own command already used. If the bare form is needed, run `/save-all` first (tested: nothing is paid twice).
- **Not done:** three or more players, and players far apart in other dimensions, are untested.

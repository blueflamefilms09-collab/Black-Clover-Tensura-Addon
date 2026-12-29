# Lane DRAGONBALL: the Dragon Ball rework (handoff for main)

Branch `claude/lane-dragonball`, from `claude/new-session-hn036o` @ 6e9c6739a. Local only: nothing pushed, no jar, no version line, no CHANGELOG edit.
Brief: `dragon_ball_rework_prompt.txt` (7 slices). This file covers slice 1, "the look".

## Slice 1: what changed
- NEW `client/debug/DragonBallShots.java`: the screenshot scene `dragonball` (CI token `[shot-dragonball]`, local `CLIENTSHOT_SCENE=dragonball ./gradlew.bat runClient -Pclientshot`).
  `CLIENTSHOT_DB` picks parts: `goku,moves,saiyan,skills,dragon`. Debug only, client only.
- FIXED green leaves round Goku and the Saiyans. Cause: their files used the particle theme `world` (nature), whose spark is `leaf_green`. They now use their own theme `skill.ki` (mote, glint, spark, soft mote).
  Changed through the generators (`tools/particles/map.json`, `gen_themes.py`, `codemod.py --gen-only`). Same number of particles, so the cost is the same.
- The generator run also added the missing constant `RELIC_WAVE_106` to `FxThemes` (map.json already had it).

## Found, not changed (needs the owner's yes, because it changes numbers)
- FIXED in slice 11: Goku's Instant Transmission did not follow the owner's table.

## The honest list (seen in a real client, one player, flat world)
**Works**
- All 14 CC Goku looks: right hair, clothes and colours.
- Goku's beams, Zanzoken Cage, Instant Transmission and the two fast rushes run and move him.
- The Saiyan player's 16 forms: hair, eyes and aura all change. The aura is much better than Goku's own.
- The Saiyan Kamehameha, Spirit Bomb, blast and barrier are readable. The Saiyan armour and the Power Pole look good.
- The dragon summons, the sky turns dark, lightning strikes, the dragon leaves again.

**Broken**
- Green leaves round Goku and Saiyans. FIXED, seen gone in a second run.
- Instant Transmission ignores the owner's own table (see above).
- Shenron does not understand the word "help" (he answers "I do not understand that wish").
- The Saiyan panel covers the end of the wish list in the chat.

**Not broken, checked again**
- Gohan's Continuous Energy Bullet, Goten's Energy Blast Volley and Piccolo's Hellzone Grenade: they work. My test player had run out of energy. The scene now refills before every skill.
- Yamcha's Wolf Fang Fist reaches 6 blocks and my target stood 9 blocks away, so it was not seen.
- The Saiyan player's Dragon Fist and God Bind were not seen. The code asks for martial training first (Dragon Fist) and the Goku path (God Bind), and my test player had not earned them.

**Ugly**
- Goku's aura is loose square dust. It covers his face and does not glow at night. The Saiyan player has a better aura than the strongest boss.
- Goku stands with his arms down in almost every attack. No Kamehameha pose.
- Dragon Fist has no dragon. The Destructo Disc is a row of dots. Solar Flare has no flash. Explosive Wave is a faint line. The Spirit Bomb is a flat swirl. Hakai and God Bind are a few dots.
- All 15 characters share the same few effects in other colours: one beam, one floor circle, one dome. Every one has a wizard's magic circle. That does not fit ki.
- Blue Kaio-ken gives a Saiyan player pink hair. It should stay blue, with a red aura.
- Shenron is thin, dark and small, with no light on him and no glowing balls. Super Shenron is the same dragon in gold. He pops in and out.

**Confusing**
- Goku arrives in a yellow magic circle, the same one every arc boss uses.
- The Saiyan panel fills a quarter of the screen and lists seven keys.
- Saiyan Prodigy puts 18 modes in one skill.
- The wish list is coloured chat words.
- Both Goku rule sets (CC and Omega) run at once on one boss.

**Corrected:** "every attack starts with a yellow circle" was wrong. The circle is his arrival; the test scene calls him again for every attack.

**Goku's melee, seen again from 4 blocks:** the Kaio-ken x20 rush moves and hits. Dragon Fist is a line of dots. Kaio-ken Burst shows nothing of its own. Meteor Combo was photographed too early to judge.

## Tests
58 test classes, 412 tests (particles, Saiyans, Goku, Kakashi files, server safety, performance scan): 407 passed at first.
Four of the five failures were files missing from my partial copy of the project (`tools/audio`, `tools/lang`, `tools/visual_upgrade`). Added; result of the rerun: all four now pass.
The fifth, `SaiyanSourceScanTest.theOnlyConfigIsAServerConfig...`, fails only on Windows: it looks for Linux line endings in `SaiyanManager.java`, which this lane did not touch. The committed file has them.
The full test sweep, the server self-tests and the CI were not run.

## What pictures cannot show
Movement, sound, feel, two players, a real fight, a server. Not tested with TR Nightmares.

## Pictures (`docs/previews/ingame/`)
`dragonball_today_vs_new_draft.jpg`, `dragonball_new_drafts.mp4` (test stage, not in the mod), `dragonball_goku_forms.jpg` (after the leaf fix), `dragonball_saiyan_forms.jpg`, `dragonball_character_skills.jpg`,
`dragonball_shenron.jpg`. Race tree sketch: `dragonball_race_tree.md`.

## Slice 2: the new look is in the mod (Goku and the Saiyans)
The owner said "Build the new look". The drafts are now one real layer, `vfx/client/layer/KiSolidLayer.java`: solid 3D shapes. Only the soft light round them and the star-shaped flash of a hit are still flat pictures that face the camera. No damage, cooldown or balance number changed.

**NEW**
- Goku's poses: hands at the hip and then forward (Kamehameha), hands at the brow (Solar Flare), hand up (disc), fist back (Dragon Fist). `PosePatterns` + `GsBodies`.
- One new shape name, `KI3_AURA`, at the end of `VfxShape`. Seven small textures `ki3d_*.png` (about 7 KB together, made by `tools/gen_ki3d_textures.py`).
- `VfxBlend.SOLID`: a solid, not see-through batch for the effect engine.

**REPLACED (the old look is still there, see the settings)**
- Goku: aura, charge, all beams, Ki shots, disc, Solar Flare, mines, Spirit Bomb, Universe Tree ball, shock waves, God Bind, Dragon Fist, landing blast, the yellow discs of a teleport, the loose gold dust.
- Saiyan players: the aura of all 16 forms, blast, barrage, Kamehameha, Spirit Bomb, shock waves, God Bind, Dragon Fist. Blue Kaio-ken: blue hair and a red flame outside the blue one (it was pink).
- The other skills that send the same shapes get the new look too: the Dragon Ball character skills (`DbAnimeFx`), `DogoraSkill` and `KrenaSkill`.

**KEPT as it was:** afterimage, rush lines, barrier, deflect, transfer, Zanzoken Cage marks, warning rings on the ground, all sounds and voice lines.

**FIXED on the way**
- The glow in his hands and the Spirit Bomb flickered: the warning runs every 3 ticks but asked for "every 10" and "every 20", so it was sent every 30 and 60 (`GokuFx.due`).
- `/multiverse goku_boss cast` showed no attack pose and he did not turn to the target. He does both now, so an admin sees what a player sees in a fight.
- Two small hooks in the shared `ZogratisBoss` (`styleDust`, `blinkFx`): every other boss keeps exactly what it had.

**Settings:** client `saiyan.solidKi` (each player, default on) and server `solidKi` in the Goku config (default on, counts only with `kiVfx`). Off = the old look.
**Admin test:** `/multiverse goku_boss form <0-13>` and `/multiverse goku_boss cast <move>`; `/saiyan form <id>` for a player. No new command was needed.

**Worst case cost**
- Most faces one effect drew in the real game: aura 749 (blue Kaio-ken, two flames), beam 584, Spirit Bomb 574, dragon 513, shock wave 356, Ki shots 249, God Bind 193, charge 134.
- Limit 1200 faces per effect. Farther than 24 blocks: half the detail, farther than 48: a third. At most 4 full auras a frame, the rest are light ones.
- Server: Goku's aura is one packet every 20 ticks, a charge one every 12 ticks, a Spirit Bomb one every 18 ticks, a mine one every 20 ticks each. All only to players nearby, through the effect budget. A Saiyan player's aura sends no packet at all.
- No new entities, no world scans.

**Tests:** 1111 tests (Goku, Saiyans, effects, bosses, player models, particles, textures, server safety, performance scan): 1109 passed. The two that fail, `SaiyanSourceScanTest.theOnlyConfigIs...` and `Wave102DefsTest.theGodGearHas...`, look for Linux line endings and this is a Windows checkout; neither file they read was touched here.
**Not run:** the full test sweep, the server self-tests, the CI, a dedicated server, two players, TR Nightmares, a real fight. Pictures can not show movement, sound or feel.
**Seen in a real client:** all 14 Goku looks (two also at night), every Goku attack, all 16 Saiyan forms, all Saiyan attacks above. For the Saiyan Dragon Fist the training rule was set to 0 in the test config only.
**Not seen:** what Hakai looks like when it removes a summon; the other skills that share these shapes; the old look with the settings off.
**Pictures:** `dragonball_new_goku_forms.jpg`, `dragonball_new_goku_attacks.jpg`, `dragonball_new_saiyan.jpg`.

**Still open**
- A Saiyan player has no Kamehameha pose yet: the arms stay down.
- Goku still arrives in the yellow magic circle of every arc boss. It is the big circle in the first picture of some attacks.
- `/skilltest cooldowns` does not clear the waits of the Saiyan techniques. Found because old waits blocked the test player. Belongs to slice 3 (admin commands).

## The plan slice 2 was built from
Solid 3D shapes `KI3_*` (new names at the end of `VfxShape`), drawn by one new layer. Measured faces at most: aura 613, Kamehameha 459, Spirit Bomb 556, Dragon Fist 512, disc 52, blast 211 (limit 1200).
Far away auras get a light version, with a fixed limit on full auras per frame. A client setting brings the old look back. The draft code is in `docs/owner/handoff/dragonball_draft/` (not compiled by the mod).

## Merge with main and the starting menu (cloud)
- Merged `claude/new-session-hn036o`. The dragonball screenshot stage is 1600. `[shot-dragonball]` is in `clientshot.yml`.
- Saiyan is no longer in Tensura's starting-race list; configs that have it are cleaned at server start. Old way: server `phase.race.pickAtStart = true`. Existing Saiyans are not touched.
- All unit tests passed. Server self-tests, screenshots and a real game were not run. Random race, race reset items and reincarnation were not checked.

## Slice 3a: the race tree (approved by the owner; numbers in `SaiyanTree`, config `anime_multiverse/saiyan_races.toml`)
NEW: 12 more Tensura races, deeds (`SaiyanDeeds`), Half-Saiyan from Human, admin `/saiyan tree set <player> <step>` and `/saiyan tree fill <player>`. REPLACED: the Saiyan race now has 60 health / +1.5 attack.
Old behaviour: `tree = false` removes the further evolutions and the Half-Saiyan (the Saiyan's new numbers stay).
Cost: nothing per tick; a few tag writes per kill or hit. No packets, no entities.
The answers agreed: rare item and wish Humans only; branch change later by a wish; race branch unlocks God, Blue, Ultra Instinct; no Great Ape.
TO DO: race skills; forms by branch; rare item and wish; old stages (Primal, Divine, Martial God) carried into the new steps (until then their old buffs still add on top); branch change; advancements (rule 24).

## Slice 3b: the ways in (rare item and wish)
NEW: Saiyan Blood Vial (Goku boss drop, `vialDropChance` 0.25 in `anime_multiverse/saiyan_races.toml`), `SaiyanEntry` (vial, wish and `/saiyan enter <player>` share it), advancement `dragonball/saiyan_blood`.
CHANGED: the Saiyan wish and vial are Humans only; the race wish refuses the higher Saiyan steps. `humansOnly = false` restores any race. `/saiyan race on` stays the admin bypass.
Model: cube-built JSON + 16x16 texture written by script (fallback, not made in Blender or Blockbench). Preview `docs/previews/saiyan_blood_vial.png` is drawn from that file, not a game shot.
Cost: one check per use or wish, one roll per Goku death. Not seen in a game.
Pre-existing: `gen_advancements.py` stops on `bosses/veldanava_great` (unknown icon `minecraft:dragon_head`), so only the new advancement file was written.

## Slice 3c: race skills
NEW: 13 passive race skills (`SaiyanTraitSkills`, numbers in `SaiyanTraits`), kept along the branch; 13 advancements `dragonball/step_*`. Setting `traits` in `saiyan_races.toml`. They only work on a Saiyan (test with `/saiyan tree set`, or `/saiyan race on` plus `/skilltest grant`).
Icons: repainted after the owner rejected the first set: one own look per Saiyan, framed, 12-frame loops (`tools/saiyan/gen_race_skill_icons.py`, strips in `textures/skill/extra`, listed in `IconStrip.EXTRA`). Original warriors; no image model. Preview `docs/previews/saiyan_race_skills.png`.
Cost: 13 skill lookups per hit by or on a Saiyan; no tick work, no packets.
Not checked in a game: that Tensura removes the old branch's skills on a race change.
TO DO: skills you press; forms by branch; old stages; branch change.

## Slice 3d: forms by branch
CHANGED: the tree step opens forms (`SaiyanTree.forms`), at once and kept along the branch; God, Blue, Ultra Instinct no longer need the Son Goku Ultimate there. Other branches stay locked for new unlocks; unlocked forms stay. Son Goku holders can still earn any form the old way. `formsByBranch = false` in `saiyan_races.toml` restores the old rules. Admin: `/saiyan tree set`, `/saiyan forms`.
Cost: one race lookup per 5 s unlock check and per form entry. Not seen in a game.
TO DO: new forms (Legendary, Legendary Full Power, Ultra Ego, Ultimate, Beast) with their looks; skills you press; old stages; branch change.

## Slice 3e: the tree's five forms
NEW: Legendary Super Saiyan, Legendary Full Power, Ultra Ego (god ki), Ultimate, Beast. Each opens at its step only (flag `saiyan_tree`, never granted). Own aura colour, hair colour, numbers in the server config; hair reuses the existing Blender shapes (no new model). Admin: `/saiyan tree set`, `/saiyan forms`.
Cost: inside the existing look budgets. Not seen in a game.

## Paused (2026-12-27)
Done: tree, three ways in, race skills and icons, forms by step, the five new forms. Half done: the five forms' unit run was stopped before it finished (nothing uncommitted). Next: run the full tests and check the smoke run of a7907c90a, then skills you press, old stages, branch change.

## Slice 3f: old stages carried over
CHANGED: at login a base Saiyan with an old stage moves to its step (Primal -> Super Saiyan Blood, Divine -> Divine Saiyan, Autonomous -> Ultra Instinct), once. On the tree the old stages stop rising and add no buffs; the Divine branch keeps god ki. Unlocked forms stay. `carryOldStages = false` restores the old stages. Admin: `/saiyan stage`, then log in again.
Cost: one check per login. Not seen in a game.

## Slice 3g: moves you press
NEW: one intrinsic skill per tree step, each an existing move (`SaiyanMoves`; press and release go through the Ki key entry). Kamehameha, Meteor Rush, Dragon Fist and God Bind no longer need training or Son Goku on their step. Icons `tools/saiyan/gen_move_skill_icons.py`. `moveSkills = false` turns it off. Admin: `/saiyan tree set`, `/skilltest`.
Cost: the moves' own limits (4-tick gap, their cooldowns). Not seen in a game.

## Slice 4a: aura, not magicules (owner)
CHANGED: Ki is Tensura aura (`kiUsesAura`, false = magicule as before). Moves, forms and a Saiyan's Dragon Ball skills pay aura. Tree stats: magicule = a twentieth of the old number, the rest of the share moved into aura. Not seen in a game.

## Slice 4b: status menu (owner)
NEW: Saiyan Prodigy mode "Status" opens `SaiyanStatusScreen` (packet `saiyan_status`, only on the press). REPLACED: the corner panel now shows only while charging or sensing (client `saiyanHud.alwaysShow = true` for the old way). Not seen in a game.

## Slice 4c: signature moves (owner approved the list)
NEW: `SaiyanSignatureSkill`, a Unique skill per step (7 reused Dragon Ball moves, 4 new: Eraser Cannon, Gigantic Meteor, Silver Kamehameha, Hakai), paid in aura; `signatureSkills = false` turns it off. Base and Super Saiyan Blood keep Ki Blast / Kamehameha, now Unique. Admin `/saiyan tree set`, `/skilltest`. Not seen in a game.

## Slice 4d: monkey tails (owner)
NEW: `SaiyanTail` (server) + `SaiyanTailClient` (Black Cat's chain and sway), one look per step from `tools/saiyan/gen_tail_parts.py`. Tail on saiyan, elite, super_saiyan_blood, primal_saiyan, primal_king, half_saiyan; other steps lose it (`tailSteps`). Hidden while a form draws its own tail. Script-written cubes (no Blender/Blockbench). Not seen in a game.

## Slice 4e: the branch wish
NEW: a Saiyan at tier 4 or 5 can wish for another step of the same tier by name ("become a divine saiyan", "ultra ego"); the old branch's moves, signatures and passives are forgotten, forms follow the new branch. `branchWish = false` turns it off. Test with the Dragon Ball admin commands and `/saiyan tree set`. Tested in the game (2026-12-28): see slice 6.

## Slice 5: flaws from the game pictures
- REPLACED: Ultimate hair is black (its white glow is gone), Beast hair is silver-white (the red glow made it pink). A single Ki Blast is bigger and flies 4 to 7 ticks.
- REPLACED: the status menu (painted gi frame `tools/saiyan/gen_status_frame.py`, the player's own model, a dragon ball for the tier). The owner approved the look (this chat, 2026-12-28).
- REPLACED: tail brushes taper instead of ending in one cube.
- FIXED: a thrown blast (Big Bang, Eraser Cannon, Gigantic Meteor, Light Grenade, Finish Buster, ...) lands on the foe under the crosshair; before, it flew on to the end of its range and missed. These moves now show a flying orb; Masenko is a beam.
- Dragon Fist was never broken: the picture script's player had not unlocked it. The script now uses the Primal King step.
- Cost: one more effect packet per thrown blast (still at most two), no entity, no per-tick work. Test: `/saiyan tree set <player> <step>`, scene `[shot-dragonball] [db-saiyan]`.
- Second look: Ki Blast also sends the solid orb (two packets), Masenko is slimmer, the Primal King tail stays above the ground, the menu's long line fits.
- NEW: advancements `dragonball/signature_move`, `tail_lost`, `other_path` (events `saiyan.signature`, `saiyan.tail_lost`, `saiyan.path`), written from `spec_goku.py`; the generator itself still stops on unknown icons.

## Slice 6: the branch wish tested in the game
- TESTED (single player, creative, typed in the chat to Super Shenron): all five last steps, too early, the same step and a lower step. Race, exact skills and tail were right each time; refusals cost no wish. Picture: `docs/previews/ingame/saiyan_branch_wish.jpg`.
- FIXED: a Saiyan can say "make me a primal king" without the word "saiyan"; a refused Saiyan is told which paths can be named (or to reach a branch first), not that only Humans get the blood.
- NEW: scene `[shot-dragonball] [db-wish]` logs PASS or FAIL per wish. By hand: `/multiverse dragonballs unlock super`, `/saiyan tree set <player> primal_king`, summon, then speak (or `/multiverse dragonballs say <player> <words>`).
- Cost: a text check per spoken wish; no packet, entity or tick work.
- Not tested: voice. (Earth's Shenron and survival: slice 7; multiplayer: slice 8.)

## Slice 7: Earth's Shenron, and what his test found
- TESTED (survival, typed in the chat): two refusals and three branch changes with his three wishes; race, exact skills and tail right. Picture: `docs/previews/ingame/saiyan_branch_wish_earth.jpg`.
- FIXED: after a Saiyan race change the screen could show 26 health while the server had 1326 (the new max health arrived after the health). `SaiyanRaceLink.showHealth` sends the max first, for every way of changing a Saiyan step.
- FIXED: `/saiyan tree set` kept the old branch's skills and form; it now cleans up as the wish does (also when an admin moves a player to a lower step).
- FIXED: "the Dragon Balls rise" (was "Ball").
- The scene `[db-wish]` now logs 36 checks: race and skills per wish, and server health against screen health.
- Cost: one attribute packet and one health packet to that player per race change; nothing per tick.
- Seen once, not ours: smoke self-test `avatarpath.base` failed on b52706ad (the avatar's cabin was not finished in time) and passed on a re-run of the same commit.
- TESTED (survival, scene `[shot-dragonball] [db-evolve]`, 37 of 37 checks): the Blood Vial by right-click (used up; a second one is refused and kept), an evolution asked too early (refused), and all 13 steps through the request of Tensura's evolution button. Screen health equals server health, and race and skills are right, after each. Deeds, EP and True Hero were filled in by the script. Picture: `docs/previews/ingame/saiyan_evolutions.jpg`.

## Slice 8: several players on one server
- TESTED: a dedicated server with three real clients, all in survival (`tools/ci/multiplayer.py`, 312 of 312 checks). After each step it compares every player's race, exact skills, screen health against server health, and the tail each player sees on the others. Picture: `docs/previews/ingame/saiyan_multiplayer.jpg`.
- Covered: only the summoner's words count; a second player is told the dragon is out and keeps the balls; Shenron and Super Shenron out together with a wish on each at once; vial, evolution and wishes at the same moment; the summoner leaving mid-ritual (the ritual ends, race and skills stay); all three changing step together six times.
- FIXED: a Saiyan who lost the tail while another player was far away was still drawn with it when that player came back. `SaiyanTail` now also sends "no tail" when a player comes into view.
- Seen, left alone: two dragons called a few blocks apart overlap in the sky.
- Cost: one small packet to a viewer each time a player comes into their view (before: only for players with a tail); nothing per tick.
- Not tested: more than three players, a slow connection, voice wishes. (Fights between Saiyans: slice 9.) The script runs by hand, not in GitHub CI.

## Slice 9: Saiyans fighting each other
- TESTED: a dedicated server with three real clients (`python3 tools/ci/multiplayer.py fight`, 225 of 225 checks). Every damaging move of all 13 steps, in base and in the best form, Saiyan against Saiyan of the same step; team mates; Counter, Ki Barrier, God Bind; and a duel to the death, Primal King against Ultra Ego, with race, skills, health and tail checked after the respawn. Picture: `docs/previews/ingame/saiyan_fight.jpg`.
- FIXED: a Saiyan's Ki moves (Ki Blast, Barrage, Kamehameha, Meteor Rush, Dragon Fist, ...) did nothing to another player. They asked the song rule, where every player without a team is a friend. Now: any player that may be hurt, except creative, spectator, the same scoreboard or FTB team, server PvP off, and protected places. The Saiyan config `hitPlayers` still turns it off.
- FIXED: the Saiyan bonuses came after the balance law and passed the PvP limit per hit (43% where 40% is allowed). The bonus now stops at `animeMultiversePvpHitCapPercent`. Against creatures nothing changed.
- FIXED: Meteor Rush is eight blows, each with its own limit, and killed a healthy player with one press. The whole rush now shares one hit's limit against players (20% measured).
- FIXED: `/skilltest cooldowns` also clears the Saiyan moves' own waits, and `/skilltest refill` also fills stamina.
- Measured, share of the foe's health per use: signature moves 19 to 40%, Ki moves 11 to 27%, bare fists 1 to 3%. The duel lasted 4 to 5 seconds of both sides using their strongest moves with no waits.
- CORRECTED: the "best form" part of this slice had only selected the form, not entered it. Slice 10 measured it with the form really on.
- Cost: no new packet, entity or tick work.
- Unit tests after merging the newest main-chat version: 13,871 pass, 0 failed. The fight itself ran before that merge.
- Not tested: more than two fighting at once, a slow connection, fights in protected land.

## Slice 10: Ki is its own damage, and forms hit harder (owner)
- NEW: damage type `anime_multiverse:saiyan_ki` for every Ki attack and signature move (ignores armour, is not magic, own death message). Blows (Meteor Rush, Dragon Fist, Breaker, Rush) stay the Saiyan's own physical attack. Setting `kiDamageType`.
- FIXED, reasons an ability did nothing: calm creatures (animals, villagers, golems, target dummies) were skipped (`hitCalm`; pets, summons, team mates and creatures inside spawn protection stay safe, and a signature move always picks an enemy before a calm creature); a Saiyan whose Ki had never woken could not use the moves, now the first press wakes it (`moveAwakens`); a signature move could cost more than the whole aura of its own step, now at most 25% (`signatureAuraCap`). Players: slice 9.
- FIXED: Ki moves looked only at Battle Power, so a Beast Saiyan with little of it did 10 damage. Each tier now gives at least a fifth of full strength (`stepStrength`).
- FIXED: Silver Kamehameha, Hakai and Special Beam Cannon got no strength or form bonus.
- NEW: forms count between players. A hit the PvP limit had cut gets the form's factor back after armour, never past the limit (`formsInPvp`). A strike of a rush keeps its share, and a whole held Ki Wave can take at most 40% (it took 80% in two beats in Beast before that). Forms work on creatures as before.
- NEW: admin `/saiyan transform <player> <form|base>` (skips conditions, wait and cost). All settings are in `config/anime_multiverse/saiyan_races.toml`; false (100 for the aura cap) = as before.
- TESTED on a real server: `tools/ci/multiplayer.py fight` (271 of 271 checks) and `mobs` (100 of 100 checks: every damaging move of a fresh Saiyan on a cow, villager, iron golem, zombie and an own wolf).
- MEASURED, part of the other Saiyan's health, base -> form: Kamehameha 22 -> 40%, Breaker 22 -> 40%, Rush 20 -> 40%, Ki Sphere 21 -> 40%, Meteor Rush 18 -> 36%, most signature moves about 32 -> 40%, whole Ki Wave 19 -> 40%, fists 1-3 -> 2-5%. Nothing passes 40% with one press.
- On creatures (fresh Saiyan, base form): Ki Blast 6, Barrage 14, Kamehameha 41, Ki Wave 40, signature moves 128-575.
- Picture: `docs/previews/ingame/saiyan_fight_forms.jpg`.
- Cost: one check per hit on a player; no packet, entity or tick work.
- Not tested: bosses, Tensura monsters with their own resistances, other mods' target dummies.

## Slice 11: Goku's Instant Transmission follows the owner's table (owner said yes)
- FIXED (CC Goku only; `ccGoku = false` keeps the old move): from Super Saiyan on (was Base), waits 10 s (was 7.5), one blow of 1.2 (was 1.3), takes at most 12% of a player's health (was 30%). The table had a wrong id, and its wait and limit were never read for this move.
- CHANGED with it: his teleport after a Solar Flare also needs Super Saiyan now.
- FIXED in the shared blow: on Hard the game multiplies his physical hits by 1.5 after the limit, so a move's own limit could be passed by half (Dragon Fist and Ultra Instinct Counter too). The limit now holds on Hard.
- The self-test now fails when a row of the table has no real move. Admin: `/multiverse goku_boss cast instant_transmission`.
- MEASURED on a server: at most 12.0% on Easy, 12% or less on Hard (17 casts). Cost: none (numbers only).
- Villagers and animals stay hittable by Saiyan attacks (owner, `hitCalm = true`).
- CHANGED in slice 12 (owner: "Use my table"): see below.

## Slice 12: all of Goku's old moves use the table's waits and limits (owner)
- CC Goku only (`ccGoku = false` = as before). Waits now: Combo 3 s, Kamehameha 14, Destructo Disc 14, Afterimage Cage 22, Solar Flare 25, Kaio-ken 16, Spirit Bomb 60, Instant Transmission 10. Hit strength unchanged.
- Limit per hit on a player's health: Combo 10%, Kamehameha 25%, Disc 18% (each way), Cage 14% (each strike), Instant Transmission 12%.
- Spirit Bomb: the table says 45%, but his general limit (`maxHitPercent`, 30%; 50% in Omega) is above every move's own, so it stays at 30% outside Omega. Same rule as his new moves (Dragon Fist 32 -> 30). Raising it needs the owner's yes.
- Kaio-ken Attack only powers him up, so only its wait applies.

## Slice 13 (owner: Ki Blast should belong to the Saiyan Prodigy; improve the flight; "the beam following you is really buggy")
- Ki Blast is only a mode of the Saiyan Prodigy (first mode). The separate Unique skill `saiyan_ki_blast` is no longer given, and an old save loses it on the next login (only if it has the Prodigy).
  Setting `kiBlastOwnSkill=true` restores it. A fresh Saiyan's first press wakes their Ki, as before.
- Flight trail: the old one was separate straight pieces that ended behind the flyer. Now one ribbon that follows the path and reaches the flyer (`smoothFlightTrail=false` = old).
  Cost: same packets (at most 5 a second per flyer); at most about 30 stretches of 2 quads per flyer on screen; 24 remembered positions per flyer.
- Flight: the first three tiers are a little faster (0.018 / 0.035 / 0.060, were 0.010 / 0.025 / 0.050). `quickerEarlyFlight=false` = old.
- Seen in a real game with two players: Ki Blast from the Prodigy hurts, old save drops the extra skill, the trail stays on the flyer. Not seen: turns, the burst dash, a laggy server.
- Still a separate Unique skill that the Prodigy also has: `saiyan_kamehameha`. Not changed; the owner decides.

## Slice 14 (owner: old menu, flat barrier, mastery too fast, no cooldowns, Ki Sense)
- The old corner panel no longer pops up (Ki Sense or anything). A charge shows one small bar under the crosshair. Client setting `saiyanHud.alwaysShow=true` = old panel and radar.
- Ki Barrier is a dome of panels round the body, faint from inside (`saiyanHud.flatBarrier=true` = old picture).
- Prodigy mastery: one point per 30 s of use, was 1 s (`prodigyMasterySeconds`).
- Waits (seconds): barrage 10, Kamehameha 20, Ki Wave 25, burst 10, sense 20, barrier 45, IT 20, meteor 30, dragon 60, bind 60, deflect 40, energy 90, Spirit Bomb 120, strike 8, vanish 12,
  rush 25, counter 20, breaker 40, instinct 60, sphere 30, avatar 120. Ki Blast unchanged. `longCooldowns=false` = old.
- Ki Sense outlines players, villagers and this mod's characters (colour = strength), only on the sensing player's screen, up to 32, no radar (`kiSenseBattleWill=false` = every creature).
  Ping entries now carry the entity id (+1 to 3 bytes each, one ping per 2 s). Added later (owner): Tensura's named humans, dwarves, goblins, lizardmen and orcs count too.

# Lane MHA hand-off (branch claude/lane-mha)

## New Order: the Weapon rule's flag swords
Picture (drawn from the game's own shapes): `docs/owner/mha/flag_swords.png`.

**NEW**
- Weapon rule: 3D layered flag swords (`vfx/client/FlagSword`) circle the owner and fight: 1 at 50%, 2 from 75% (our own step, the owner did not name it), 3 mastered, 5 in Themis. Stands 45 s / 60 s / 90 s. Reach 4 blocks, line of sight, about one blow per sword per second, 20 / 25 / 30% of the named weapon's damage.
- Server setting `newOrder.flagSwords` (anime_multiverse/neworder-server.toml, default true). Client setting `newOrder.swordSize` 0.3-1.5 (anime_multiverse/neworder-client.toml).
- Self-test `neworder.swords` (already under the `neworder` smoke prefix). Admin testing: `/skilltest` as before. No new advancement (same rule).

**REPLACED**
- With `flagSwords=true`: the "second hit" of the Weapon rule, "until dropped", and its light-blade look.

**KEPT**
- The old second hit and its look, behind `flagSwords=false`. Cost and upkeep of the rule unchanged.

**COST (worst case, per owner with the rule up)**
- Server: one small target search per turn (5 a second with 5 swords), at most 5 blows and 5 effect packets a second. No entities.
- Client: at most 375 faces for the standing swords and 237 per strike (a strike lives 12 ticks), inside the layer's 12-effects-a-frame limit.

**TESTS** Run locally: OrderRulesTest 13, NewOrderLayerTest (with stand-in Minecraft classes) and 458 file-scan tests, all passed. Tests that need the game were not run; the full build is for release. Compile and server smoke: CI.

**CAVEATS**
- The owner approved the look from the picture ("Swords look good").
- Not seen in a running game. The picture is an offline render of the same boxes, not an in-game screenshot.
- Damage is read from the named weapon's own attack damage; enchantments and attributes added by other effects do not add to it.
- Themis at 30% x 5 swords can reach 150% of weapon damage a second on one foe; one number in `OrderRules.swordShare` changes it.

## New Order: the Giant as a copy of the player
Mock-up the owner approved ("Build the Giant copy"): `docs/owner/mha/giant_copy.png`.

**NEW** A see-through copy of the owner, three times as tall, stands behind them in their pose with their held item (`client/neworder/GiantCopy`); its arm falls on the struck spot. Client setting `newOrder.giantCopy` (default true).
**REPLACED** (with `giantCopy=true`): the Giant of air's blue figure and block fist.
**KEPT** Both behind `giantCopy=false`; the warning ring, shock rings, sparks and ribbon; every number and all server code.
**COST** One player model and one item more per standing Giant; one arm per blow, at most 16.
**TESTS** NewOrderLayerTest with the setting both ways and 458 file-scan tests run locally; compile: CI. No server change, so no new self-test.
**CAVEATS** Not seen in a game. No armour on the copy; its held item is solid, not see-through; it is not drawn while its owner is off screen.

## New Order: The Orders screen (stars-and-stripes menu)

- NEW: a screen with every rule and form on a waving American flag design. Open the rule wheel (`;`), click "The Orders" in the top left. Click a form to put it on the skill key. Mouse wheel changes rule.
- NEW: client setting `flagWaves` (false = the flag hangs still) in `anime_multiverse/neworder-client.toml`.
- CHANGED: the pick packet now carries the chosen form; the server checks it is open before using it (network version 3).
- FIXED: the wheel and rule card said the Weapon rule lasts until dropped; with flag swords it lasts 45 to 90 s.
- KEPT: the rule wheel, hold/tap on the skill key.
- Cost: client only while open, about 1000 flat quads for the flag; no server tick work. Admin: nothing new to test with (use `/skilltest`).
- Not seen in a game yet.

## New Order: own rings hidden in first person

- CHANGED: in first person you no longer see the rings of your own orders round you. Others and third person are unchanged.
- KEPT: the old look, with client setting `ownRingsFirstPerson = true`. Sanctuary's rings are unchanged (as before, it is never faded).
- Not seen in a game yet.

## Game rules for skills, and a "Multiverse of Anime" heading

- NEW: a game rule `animeMultiverseUse<SkillName>` for every skill except grimoires (books, magic types, pages). Off = cannot be pressed or toggled, a toggled one turns off; the skill is kept. Always-on passive parts of a skill are NOT stopped.
- NEW: the Edit Game Rules screen shows all of the mod's rules under "Multiverse of Anime" (top). Not seen in a game.
- REPLACED: the client setting `ownRingsFirstPerson` (never released) with the game rule `animeMultiverseOwnRingsFirstPerson`.
- CHANGED: New Order now follows only `animeMultiverseNewOrder` (on by default); the server config `newOrder` no longer counts, so New Order is on unless the rule is off.
- KEPT: every other rule and config. No new grimoire rules (owner: theme rules later).

## Next power (owner, 2026-12-24): One For All
The owner's design pack is in `docs/owner/mha/one_for_all/` (read `READ_ME_FIRST.md`). Not started; build after New Order's in-game check. The reference zip mentioned there is study-only and must never be committed.

## New Order, fixes from the owner's v4 pack (2026-12-24)
- CHANGED: the first ability (mode 0) opens the Rule Wheel; the `;` key still works. The 18 rules moved up one mode, so a key that already held a rule holds the one before it: pick it again on the wheel.
- NEW: always-on passive (fall damage and knockback halved; Themis a quarter) and a toggle passive (names over foes in sight within 24 blocks, Themis 32).
- NEW: 18 advancements in a My Hero Academia tab (shared background, as the tab tests require).
- CHANGED: new New Order and Themis icons; the rule markers sit on the right side; swords stay solid and the one in front of your eyes is hidden in first person.
- KEPT: the 3D balls. Matching them to the new rule icons is to be shown as a mock-up first.
- Cost: names are client only (one sight line per named foe per frame, in range only); passives are one skill lookup per fall or knockback of a player.
- Not seen in a game: passives, toggle, advancements.

## One For All, first piece (in progress, NOT for the release the owner asked for first)
NEW: skill `one_for_all` (power 5 to 100%, Full Cowl, Smash chain, Air Force, spinning kick, axe kick), Sore Arm effect, power key (Caps Lock + scroll), rule `nusmpUseOneForAll`, `/oneforall info|power`, 5 advancements, screenshot scene `[shot-ofa]`.
Not built: the six quirks, evolved form, own screen and small display, passing on, Last Embers, Strand of Hair (only admins can grant it: `/skilltest grant <player> one_for_all`).
Worst case: one press = one search, at most 8 hits and 4 effect packets; Full Cowl = 1 packet per half second per holder.

### Blackwhip (NEW, on #21, not released)
Switch part from 10% mastery (`/skilltest` sets mastery). Tap: pull a foe, grapple a block, save a friend. Hold: strike in front. Sneak and press: hold one foe. Five thin whips float round a holder with Blackwhip selected (hidden in their own first person). Advancements "Loose Threads", "Got You".
Not built: swing, Hold Together. Not seen in game: grapple, save, strike.
Worst case: a press is one search and at most 3 foes; a hold is one entity look-up a tick; floating whips are 1 small packet every half second per holder and at most 360 quads each.

### Float (NEW, on #21, not released)
Third part from 25% mastery. Tap: hover on/off (jump up, sneak down; 20 s and half speed until mastered, then no limit; 0.08% max magicule a second). Hold: dash where you look. No fall damage for 10 s after it ends. Advancement "Off the Ground".
Not built: Fa Jin jet, combos, evolved speed. Worst case: 1 small packet every half second per floating holder, 16 cubes.

### Danger Sense (NEW, on #21, not released)
Opens at 40% mastery. On with the skill's toggle, or sneak + press on its part. Yellow bolt (red: boss) when a foe is about to strike; at the screen edge on the side it comes from in first person. Dodges one hit every 12 s (8 mastered). Four foes hitting inside 3 s: silent 10 s, dizzy 2 s. Traps, falls and lava are not felt. Advancement "Bad Feeling".
Not built: Feint, evolved 6 s dodge, theft sleeping a quirk. Worst case: one 16-block search every half second per holder with it on; 1 small packet a second.

### Smokescreen (NEW, on #21, not released)
Opens at 55% mastery. Tap: cloud 6 blocks round, 8 s. Hold: Full Blast, 14 blocks, 12 s. Sneak + press: a small round cloud 7 blocks ahead. Foes inside are blinded, mobs lose the holder. Rain halves it; explosion, Smash, Air Force or Vacuum blows it away. Advancement "Now You See Me".
Not built: cone shape, faint outlines of foes, drag by moving bodies, hang/slow combos. Worst case: 20 clouds on the server, one search a second each (24 foes), 1 packet a second each, 60 cubes a cloud (at most 360 quads).

### Fa Jin and Gearshift (NEW, on #21, not released); smoke and lightning look changed
Fa Jin (70%): every crouch stores 1/8; tap spends a quarter on a jump or dash; hold loads the next Smash. Gearshift (90%): tap up, sneak + tap down, hold to catch shots / slow a foe (strike it: Transmission) / lend a friend a gear / hang your smoke / feint; 60 s then recoil. Advancements "Wound Up", "Shift Up", "Return to Sender".
Smoke is now many small puffs; Full Cowl lightning is thinner while a part other than Smash is selected.
Not built: the gear and charge icons, stop-dead movement, Transmission's world colours, real knee pose. Worst case: Fa Jin 1 packet a second; Gearshift 2 packets a second + 1 per use, catch looks at shots within 5 blocks once per press.

### One For All: Plus Ultra (NEW, on #21, not released)
Evolves from a mastered One For All at the Themis EP gate (icon: the owner's evolved strip). All 7 parts at once, safe power 45/60/80/100%, TOP gear and 120 s clock, Fa Jin to 200% (+150%, then Sore Arm), Overdrive (sneak+hold Gearshift at full Fa Jin), Deku Overlay (sneak+hold Blackwhip; also by itself on recoil from 50%).
While evolved, sneak+tap is the second use on Blackwhip (hold a foe) and Gearshift (gear down). Not built: the named Overdrive combos, the overlay's skin and jaw mask. Worst case: Overdrive 2 packets a second; Overlay 3 a second and one search a second.

### One For All: getting it and passing it on (NEW, on #21, not released)
Strand of Hair (eat it; any boss drops it at 1% while nobody holds the skill; flat 16x16 sprite, not a Blender model). Game rule nusmpOneForAllOneHolder (default true; 14 days without a login frees it). `/ofa pass <friend>` + `/ofa accept` (100% mastery, once a day, within 8 blocks), +2% Smash damage per past holder (8 max), the giver keeps Last Embers (75% of safe power, -0.5 per Smash or minute of Cowl). Hold Together and the Blackwhip brace from 40%. Admin: `/oneforall give <player>`.
Not built: Last Embers' Old Teacher passive and coal-orange lines, theft/copy refusal, the holder screen and small display, Blackwhip swing, sounds. Worst case: one record write every 30 s for the holder; one roll on a boss death.

### One For All: its screen and small display (NEW, on #21, not released)
Key O opens the screen (7 quirk plates, your player, keys, power bar with the safe mark, scroll to change, Pass On). A small movable display shows the part, power, Fa Jin blocks or gear and clock. From the approved mock-ups 10_screen / 10_small_display; left out: holder light-line animation, combo list, toggle tick boxes, live icon animation on the display.
Worst case: client draws only; the server writes 3 small numbers into the holder's skill tag when they change (at most once a second while a gear runs).

### One For All: still not built
Blackwhip swing; the named Overdrive combos; the Deku Overlay skin, jaw mask and claws; Last Embers' Old Teacher passive and coal lines; refusal of theft and copy skills; toggle tick boxes and combo list on the screen; stop-dead movement and Transmission's world colours; sounds; the Strand of Hair as a Blender model.

Danger Sense warning (REPLACED on the owner's word): no 3D bolt in the world; a bolt on the holder's own screen only, toward the side of the danger.

Smokescreen cloud REPLACED to match the approved picture: up to 96 round lumpy puffs, one quad each (was 192 see-through cubes), texture textures/particle/ofa_puff.png.

Gearshift and Overdrive looks rebuilt toward the approved pictures: blue outline on the player model (new client/ofa/OfaGlowLayer, 432 quads for a glowing player), cyan hair spikes, foot flames, three streaks; Overdrive adds a brighter outline, red arm, three turning rings, sparks.

Owner: effects trailed behind a moving player and were too thick. Body effects now sit on the player's live position (the smoke cloud no longer drifts with the holder); bars at half width, outline thinner.

Merged main up to release 7.43.0. The One For All screenshot steps moved from 600 to 700 (main's scenes use the 600s).

Danger Sense (owner's choice): 3 dodge charges, one back every 8 s, at every mastery (was one dodge every 12 s, 8 mastered). The 4-foe overload is unchanged.

To test Danger Sense in game: /skilltest grant @s one_for_all, raise mastery to 40% or more, switch it on, and let a mob hit you four times: three are dodged, the fourth lands.

Looks rebuilt toward the pictures: Smash air now shatters into tumbling pieces; Fa Jin outlines the legs red (white when full) with sparks and arcs; Deku Overlay has 12 long jagged whips and a teal body outline; Blackwhip leaves the upper back. NOT built: Overlay's striped suit and jaw mask, the Blackwhip swing and catching several foes (those are moves, not looks).

IMPORTANT: One For All is not for release until the owner says so. Every commit on this lane, merges included, needs [no-build], [smoke-only] or [skip ci] (git merge -m "... [no-build]" ...), or CI publishes a public pre-release.

Polish (owner: keep polishing): Smash pieces bigger and longer (effect 18 ticks, was 10); Fa Jin legs stay red with white boots at full; Overlay whips curl round to the front, plus black stripes and a jaw mask; Blackwhip back whips start wider and arch high.

Showcase videos: push a commit whose head message has [no-build] [clientshot] [shot-ofafilm]; the mp4s are in the run's client-shots artifact (client/debug/OfaFilm).

Weak moves fixed (owner): Feint leaves three after-images; bigger Float air and dash streaks; Transmission's launch was being cancelled by vanilla knockback (now applied after the blow); caught shots glow; Overlay whips writhe.

Body moves (owner asked): 19 ofa_* clips on the cast-animation system (tools/gen_cast_animations.py --append-ofa); head nod added to CastAnimClient; game rule nusmpOneForAllPoses (false = none). Not included: torso bends, first-person hands.

Owner: effects must be attached to the body, not an aura round it. Cowl, Gearshift, Overlay (incl. its whips) and Fa Jin are now drawn on the player model parts; Blackwhip leaves the drawn hand.
Edge colour and Feint after-images adjusted after the refilm.
Server smoke run for the body moves and game rule nusmpOneForAllPoses.

## Half-Cold Half-Hot, part 1 (design: docs/owner/mha/half_cold_half_hot)
New: Unique `half_cold_half_hot` with body heat (-100..+100, Rebound, zone penalties), Ice Path (+ramp), Ice Wall (+dome, stairs), Frost Grip, Flame Stream (+Wall of Flames), Flame Jet (dash, launch), Warmth; real ice that melts and survives a crash (`HchhIce`); heat bar; 6 body moves; 4 advancements.
Admin: `/skilltest grant <player> half_cold_half_hot`, `/shoto heat|info|melt`; game rules `nusmpUseHalfColdHalfHot`, `nusmpHchhIceBlocks`, `nusmpHchhHeatPenalty`, `nusmpHchhMaxIce`. Self-test `skill.hchh`.
Not built: Split screen, passives, Heaven-Piercing Wall, Jet Kindling, Hell Spider, Heatwave, Phosphor and its moves, burn/frost on the body, obtain paths, theft setting.
Also fixed: `tools/quests/spec_adv.py` crashed on an OFA "challenge" frame. Still broken: running `gen_advancements.py` would delete 12 committed arc advancements, so these four were written by hand.
Changelog text: "Half-Cold Half-Hot, first part: ice on the right, fire on the left, and a body heat bar between them."

### Look redo (owner: "basic", "weird particles", Frost Grip "not ice")
Fire now draws Tensura's animated flame sprites, the mod's flame tongues, glow and smoke. Frost Grip and the frost run draw faceted crystals with the vanilla ice textures. New blocks `frost_path` (1..8 layers: flat path, smooth ramp) and `frost_spikes` (path edges, wall crest); models and 16 px textures written by script, not made in Blockbench/Blender.

### Look redo 2 (owner: fire not real enough; Frost Grip must encase, not kill)
Fire is now an 8-frame billow flipbook and the Frost Grip casing its own 32 px skin, both painted by `tools/gen_hchh_art.py` (script, not an image app). Iron's Spells was studied for technique only; none of its files are in the mod. The effect's 100-quad default cap had been cutting the flames off; it is now 250. Frost Grip no longer damages on grab (design says 4 / 8: changed on the owner's word); a hit on a fully frozen foe still shatters for +6.

### Fine tune (owner: fire lighter; Frost Grip looked weird; bigger body moves)
Lighter fire ramp; the grip is one uneven nine-sided ice shell with shards instead of stacked cubes; new path, wall, jet and launch clips (script-written); the jet fires from hand and feet.

### Limbs only (owner): each clip moves only the limb the move uses; Flame Jet fires from the left hand alone; new hchh_grip_feet stomp.

### Heat bar (owner: looked basic, should be part of Tensura)
Replaced the lower-left side bar with an extra bar under Tensura's status frame (follows its position and scale). Art by tools/gen_hchh_hud.py (script-made).

### Owner round: move icons on Tensura keys; heat bar small, bottom right; Flame Jet falls normally into a crouched landing (slow falling removed).

### Grass under solid ice grows back when the ice goes.

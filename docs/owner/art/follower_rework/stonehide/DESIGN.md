# Stonehide Brute (SR, tank): look and effects, proposal

**Preview only. Nothing here is in the mod.** Every picture is an offline render, not a picture from the game.
Look: `renders/look_before_after.png`, `look_after_unarmed.png`, `look_swing_test.png`. Effects: `renders/avalanche_fall.png`, `monolith_stance.png`, `fault_line.png`.
Rebuild: `sh source/run.sh` (look and sheets, 2 to 3 minutes); `source/build_weapons.py` needs a Python with `bpy`.

## 1. The look

**Today, judged against the standard** (files as they were on 2026-12-24; the armour file is being edited by someone else, so it may have moved on)

| Point | Today | Verdict |
|---|---|---|
| Outline | Box head, two equal shoulder blocks | Could be any guard. Fails |
| Hair | Flat hat layer, no cubes | Fails |
| Face | The eyepatch, green pixels and pink bar run together | Hard to read |
| Stone hide | Only grey-brown plates worn on top; the arms are bare skin | The name is not on him |
| Prop, light | No shield, no club (he gets a plain iron sword), no glow mask | Fails |
| Kept | Brown and tan palette, stone shoulders, amber accent, fur, scar, broken cloth | Good, all carried over |

**New**
- **The hide itself.** Both arms and fists are rock on the base skin, and it climbs up his right jaw. Rock is drawn as cells with a lit edge and a dark joint, no noise.
- **Head.** The fixed `folgen` head, amber eyes, heavy brow, scar over his left eye, shaved sides, a short crest of 8 tufts at different angles.
- **Body.** Fur collar with lapels, laced vest, belt with two rocks and a glowing buckle, stone toe caps.
- **Only on one side.** Big right shoulder with the shield's rune, sash end on his left, one stone plate on his back.
- **Cloth that cannot be cut.** The kilt hangs on the legs, not on the body, so it follows each step (swing test at 45 degrees: no plate goes through a limb; the kilt tops slide up behind the belt).
- **Three stones float round him** (his Pebble Plating).

**Numbers:** skin 38 colours, `skin_check` 0 FAIL on skin and both pieces. 42 cubes (13 parts + 29 armour, limit 45). Glow on 0.5 % of the texels. Both weapons 1,214 quads (limit 2,000). Whole follower: 72 + 252 + 1,214 = about 1,540 quads.

**Idle motion (needs Java, see 4):** the three stones circle at 0.9 degrees a tick and bob 1 pixel; the sash end sways 6 degrees at 0.08 a tick. The kilt moves with the walk by itself.

**Changed on purpose, please check:** the eyepatch and the red headband are gone. The card shows both eyes and no band, and with the patch the small face could not be read. If you want the patch back it is six pixels.

**Which tool made it**

| Piece | Made with |
|---|---|
| Skin, hair, armour | **Script-made (fallback)**: `source/build_look.py` on `skin_kit.py`. Not Blockbench: it is not installed here |
| Stone-knob club (new) | Geometry scripted in **Blender's Python module** (bpy, no window), `.blend` kept; pixels painted by script |
| Monolith Shield | The weapon lane's design (`../weapons/gear_lower_ranks`), same Blender module. Only re-exported: fewer hidden chamfers (930 instead of 1,130 quads), slightly coarser pixels, rune light at 45 % |
| Effects | Shapes in Python that match `OrderMesh`; Java shapes after the port |

The weapon lane also has a Cairnbreaker Maul (a boulder in an iron cage) for him. I used a new club because the card and the kit both say "stone club" and the cage reads as metal. **Your choice: club or maul.**

## 2. The three effects

All of them use his rock ramp, a red clay band like the canyon on his card, and ember in the cracks. No flat pictures, no magic circle.

| | Avalanche Fall | Monolith Stance | Fault Line |
|---|---|---|---|
| Role | strongest active | defensive move (his extra) | line move |
| Main shape | a canyon ledge overhead | a rampart of five standing stones | the ground opening like a jaw |
| Gather | 0-11: blocks fly up and lock together, ember in the joints; 20 cobbles stand on the true 6-block edge | 0-5: ember lines show where the stones will come | 0-8: a thin ember seam runs the true 12 blocks |
| Act | 11-23: keystone lands at tick 16, the others each on their own tick; cracks and rubble run to the edge | 5-20: stones shoot up, the rune lights, rubble rolls out to the true 3.5 blocks; six plates of hide circle him the other way | 8-17: eight pairs of plates tilt open one after another, clods and splinters fly, a tooth marks the end |
| Break | 27-46: every block splits in two and sinks | 27-40: the stones fall into courses, the plates leave one by one | 17-34: plates sink in order, splinters snap off |
| Peak quads (limit) | **282** (300, signature) | **155** (160) | **153** (160) |
| Packets a cast | 1 | 1 | 1 |

- Monolith Stance starts after 5 ticks, not 8: it is a shield and has to be there when the blow comes. After tick 20 the stones are chest high, so nobody's sight stays blocked.
- He has **no ultimate** (SR kit), so none was drawn.
- Worst case, 12 full effects in one frame, all Avalanche: 3,384 quads = 13,536 vertices. That is below "medium" (14,000) but leaves nothing for others, so the nearest-first rule stays needed.

## 3. Every other move

Designs in words only, not drawn or measured. No two share a main shape.

| Move | Kind | Effect family | Quads (planned) |
|---|---|---|---|
| Club Quake | ring round him, 4.5 blocks | **Ripple.** The club head lands; three rings of paving wedges jump one after another, ember under them, and drop back crooked | 150 |
| Boulder Toss | thrown, 14 blocks | **One hewn boulder** with the clay band, tumbling, pebbles trailing; bursts into 12 shards along the flight line. Needs a flight time of about 8 ticks | 130 |
| Shield Bash | dash, 7 blocks | **Ram.** A bow wave of slabs folds back on both sides of the shield; furrow with ember behind him | 140 |
| Stonewall Bellow | roar, 8 blocks | **Cracked shell.** Curved bands of small plates burst off his chest and widen; dust cubes fall where foes are weakened | 150 |
| Rockhide | passive | none in the air; the glow cracks on his arms, a little brighter | 0 |
| Canyon Grit | passive | a small stone climbs back into his arm every few seconds | 12 |
| Pebble Plating | passive | the three floating stones of the look; one more joins when the plating is full | 0-20 |
| Stone Knuckle | passive | ember in the fists' joints | 0 |
| Tremor Presence | aura, 5 blocks | six low cobbles on the edge that hop in turn | 36 |

## 4. Steps to port (after your yes)

**Look**
1. `model/stonehide.png` to `textures/entity/gacha/`; `stonehide_parts` to `gacha_parts/` + texture; `stonehide_armour` to `gacha_armour/` + texture. The old three files stay, a client setting picks old or new. Check first what the armour lane has changed in `gacha_armour/stonehide.geo.json`.
2. `GachaBodyPartsFilesTest` needs `stonehide` in its parts list; 13 and 29 cubes are inside its limits (24 and 40).
3. New Java: glow pass for `stonehide_armour_glow.png` (`stonehide_parts_glow.png` is empty, skip it); a turning group for the three stones and a sway for the sash (**until then both stand still**); levels of detail from `PlayerLod`.
4. Weapons: register the club (item, sprite icon, grip table, engravings `crushing 2, sturdy 2, enervation 1` as on the maul, Better Combat file), or keep the maul. In `FollowerGear` / `holdGachaWeapon` give him club and Monolith Shield instead of the iron sword. Confirm in the game that the shield sits in front of the fist; in the sheet that place is set by hand.

**Effects**
1. Append `gem`, `face` and the unlit switch to `OrderMesh` (shared with the other followers). Append one `VfxShape` at the end.
2. One layer class. Rewrite `source/stonefx.py` and the three files in `effects/` line by line; declare 1,128 / 620 / 612 vertices.
3. **Damage must wait for the picture.** `KitEngine` hurts on tick 0 today. Avalanche Fall needs its damage on tick 16 and Fault Line from tick 8, from a bounded server queue that is cleared on death, logout and dimension change. This changes how the moves play (foes can step out), so it needs its own yes and a setting.
4. Put `.shape("...")` in `KitRowsSr.stonehide()`. Today they are EARTH_RAMPAGE, EARTH_RISE and EARTH_FISSURE; the setting brings those back.
5. The drawings assume flat ground. Fault Line needs the ground height per step (sent once, or read on the client for 8 points). The ledge must sit lower under a ceiling.

**Both:** tests (files, quad count per tick), self-test, `/skilltest` for each move, a picture from the CI game client.

## 5. Not checked
Not seen in the game, no Java written. How the hand really holds club and shield, first person, slopes, caves and shader packs are open. Effects are painter-sorted: at Avalanche's impact, blocks that cut into each other may show the wrong one in front for a tick or two.

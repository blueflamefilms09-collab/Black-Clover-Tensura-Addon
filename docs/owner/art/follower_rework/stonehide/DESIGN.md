# Stonehide Brute (SR, tank): look and effects, proposal

**Preview only. Nothing here is in the mod.** Every picture is an offline render, not a picture from the game.

| Picture in `renders/` | Shows |
|---|---|
| `look_before_after`, `look_after`, `look_before`, `look_after_unarmed` | today and new at one scale, front, both three-quarters, side, back |
| `look_closeups` | face, band and knot, both hands (the shield hand from inside, behind and above), hem |
| `look_swing_test` | 45 degree swings, both ends, two views on the shield side |
| `look_stones_arc` | the three stones at four points of their path, front and back |
| `look_distance_and_outline` | size on screen at 12 blocks, black outlines beside The Last Bulwark |
| `choice_club_or_maul` | **your choice**, both in his hand |
| `avalanche_fall`, `fault_line`, `monolith_stance` | the three effects, each with three extra cameras |

Rebuild: `sh source/run.sh` (about 5 minutes). `source/build_weapons.py` needs a Python with `bpy`.

## Your decisions
1. **Club or maul?** The new stone-knob club (A) or the Cairnbreaker Maul (B). **The maul stays in the mod with its engravings either way**; this only decides what he carries.
2. **57 cubes instead of 45.** Putting your old parts back took him over the 45 proposed for SR in `STANDARD.md`. He is inside the mod's own test limits (20 of 24 parts, 37 of 40 armour). If 45 must hold, tell me which parts may go; none goes by itself.
3. Everything under **Left out or changed** below.

## 1. The look

**Kept from today's version**

| Part | Now |
|---|---|
| Red headband | a real raised band with a knot and two tails |
| Eyepatch and strap, same eye | one dark block with a lit top edge; clear skin between it and the scar |
| Green eye, pink scar | same colours, same side |
| Moss on the left shoulder | on the top slab, running over the edge |
| Front apron, stone frame, gold clasp | kept, split in two halves, one on each leg |
| Wide framed back apron | kept, split the same way |
| Two layered side plates on each hip | kept, laid-stone pattern |
| Gold trim above the boots | kept, over a fur cuff |
| Laid-stone belt with gold | kept, thicker, with a gold buckle |
| Framed bracers with amber stones | kept, 2 x 2 amber on each |
| Fur, stone shoulders, brown and tan cloth | kept |

**New**
- **Tank outline.** Three stepped slabs on each shoulder, the right clearly bigger; thick forearms and fists with fingers.
- **Stone hide.** Rock on arms, fists and the right jaw, in large calm cells: lit edge, middle, dark joint. Short connected ember cracks on the fists.
- **Shoulder rune.** One connected ember diamond with a small white heart, sunk in dark stone.
- **Back.** Two stepped rocks on crossed straps, fur tufts of different lengths.
- **Hem.** Solid overlapping cloth strips of different lengths, no thin cards.
- **Not The Last Bulwark.** He is rough canyon rock, fur and torn cloth; the Bulwark is cut plate with gold and blue.
- **Three stones** on one slanted arc behind his shield shoulder, biggest and lowest first. The two bigger ones have the clay band, the biggest an ember crack.
- **Club and shield** share his pixel size, rock colours and clay band.

**How he holds them.** The club handle goes through the fist. The shield has a grip bar inside the fist and a strap round the forearm; the slab stands along the forearm, turned 25 degrees to the front.

**Clipping, measured** (arms 10 degrees out, swings 0 to 45 degrees, both ways; one pixel = one skin pixel)

| Pair | Deepest cut |
|---|---|
| Shield slab against body and legs | none |
| Shield strap against the vest | 0.44 pixel |
| Club against the right hip plate | 0.51 pixel |
| Arms hanging straight down (0 degrees out) | shield arm into the vest 1.1, club arm 1.0, shield arm against the left leg 0.4, club arm against the hip plate 0.6 |

So it is clean only if he carries his arms about 10 degrees out. That needs a small idle pose in the port. Attack poses beyond these swings were not measured.

**The stones' path.** They rock 14 degrees to each side and do not circle. The smallest gap to head, shoulders, club and shield is 1.8 pixels, with the club raised to 170 degrees and the shield up.

**Numbers:** skin 36 colours, parts 28, armour 35. `skin_check` 0 FAIL on skin and both pieces. Glow on 0.5 % of the texels. Club and shield 962 quads (limit 2,000). Whole follower about 1,380 quads.

**Idle motion:** aprons and cloth strips hang on the legs and follow each step by themselves. The stones, the band's tails, the sash and the glow need Java (section 4). Until then they stand still.

### Left out or changed
- **Bare tan arms and cream cuffs:** now rock and bracers, because his name is Stonehide. Bare skin stays on face and neck.
- **Flat hair layer:** now cropped tufts made of cubes, same brown.
- **Crossed chest straps:** moved to his back, where they hold the two rocks. The front has a laced vest and the fur collar.
- **Bare chest and belly:** mostly covered by that vest.
- **One-piece aprons:** each now has a gap down the middle, so a step cannot push a leg through.
- **Rock colour:** lighter and greyer than today's dark brown-grey, so the slabs show against the cloth.
- **Monolith Shield:** a coarser version of the weapon lane's design. Its fine cut rune, double rim detail and corner moss do not fit at one texel per skin pixel; a simple stepped diamond and moss at the foot stand in.
- **Iron sword:** he carries one in the mod today. The club or the maul takes its place in his hand; the item is not touched.

**Which tool made it**

| Piece | Made with |
|---|---|
| Skin, hair, armour | **Script-made (fallback)**: `source/build_look.py` on `skin_kit.py`. Not made in Blockbench: it is not installed here |
| Stone-knob club, Monolith Shield | Geometry scripted in **Blender's Python module** (bpy, no window), `.blend` kept; pixels painted by script |
| Cairnbreaker Maul (choice B) | The weapon lane's remake, `../weapons/gear_lower_ranks`, unchanged |
| Effects | Shapes in Python that match `OrderMesh`; Java shapes after the port |

## 2. The three effects

All use his rock colours, the red clay layer and ember in the cracks. No flat pictures, no magic circle.

| | Avalanche Fall | Fault Line | Monolith Stance |
|---|---|---|---|
| Role | strongest active | line move | defensive move (his extra) |
| Main shape | a canyon ledge overhead | the ground splitting open | five standing stones |
| Gather | 0-11: blocks fly up and lock round one big keystone; ember joints show from below and in front; 20 uneven cobbles stand on the true 6-block edge | 0-8: a thin seam runs the true 12 blocks, pebbles hop, dark crack lips | 0-4: he lifts the shield and drives its foot in |
| Act | 11-24: the keystone lands at tick 16, the others around it, each on its own tick | 8-17: 16 different plates lean away from an open glowing gap and grow toward the end, where a tooth breaks out | 4-20: torn ground and cracks at the shield's foot; the stones rise with stepped, chipped tops; six plates circle him |
| Break | 27-46: every block splits in two and sinks | 17-34: plates sink in order | 27-40: the stones fall apart in courses |
| Clay | one layer through the whole ledge | a band in the plates | a band through each body |
| Peak quads (limit) | **255** (300, signature) | **157** (160) | **146** (160) |
| Packets a cast | 1 | 1 | 1 |

- Only the middle stone's sunken diamond is lit. After tick 20 the stones are about chest high, so sight stays free.
- Avalanche: seen from the side the keystone covers a landed block; from above they stand apart (`the landing from above`).
- He has **no ultimate** (SR kit), so none was drawn.
- Worst case, 12 Avalanches in one frame: 3,060 quads = 12,240 vertices. That is below "medium" (14,000) but leaves little for others, so the nearest-first rule stays needed.
- Peaks are the most over 24 viewpoints and every whole tick (`source/peak.py`). The smaller numbers printed on the pictures count one viewpoint.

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
1. Copy `model/stonehide.png` to `textures/entity/gacha/`, `stonehide_parts` to `gacha_parts/`, `stonehide_armour` to `gacha_armour/`, each with its texture. The old files stay; a client setting picks old or new. Check first what the armour lane has changed in `gacha_armour/stonehide.geo.json`.
2. Add `stonehide` to the parts list in `GachaBodyPartsFilesTest`.
3. New Java: glow pass for both glow masks; the rocking stones; sway for the band's tails and the sash; the idle pose with the arms about 10 degrees out; levels of detail from `PlayerLod`.
4. Weapons: register the club (item, icon, grip table, engravings `crushing 2, sturdy 2, enervation 1` as on the maul, Better Combat file), or use the maul. `FollowerGear` / `holdGachaWeapon` give him that and the Monolith Shield. Hold values: `source/after.json`. The hand point in the sheets is set by hand, so confirm it in the game.

**Effects**
1. Append `gem`, `face` and the unlit switch to `OrderMesh` (shared with the other followers). Append one `VfxShape` at the end.
2. One layer class. Rewrite `source/stonefx.py` (with `hewn`, the chipped stone) and the three files in `effects/` line by line; declare 1,200 / 640 / 640 vertices (the limits) (Avalanche, Fault Line, Monolith).
3. Monolith Stance needs a body pose: legs apart, hips down 1.9 pixels, shield arm down. Without it the shield does not reach the ground.
4. **Damage must wait for the picture.** `KitEngine` hurts on tick 0 today. Avalanche Fall needs its damage on tick 16 and Fault Line from tick 8, from a bounded server queue that is cleared on death, logout and dimension change. Foes can then step out, so it needs its own yes and a setting.
5. Put `.shape("...")` in `KitRowsSr.stonehide()`. Today they are EARTH_RAMPAGE, EARTH_RISE and EARTH_FISSURE; the setting brings those back.
6. The drawings assume flat ground. Fault Line needs the ground height at 8 points; the ledge must sit lower under a ceiling.

**Both:** tests (files, quad count per tick), self-test, `/skilltest` for each move, a picture from the CI game client.

## 5. Not checked
Not seen in the game, no Java written. Open: the real hand position, first person, attack animations, slopes, caves, shader packs. Effects are sorted by distance, so blocks that touch may show the wrong one in front for a tick or two. Fault Line is three quads under its limit; in-between ticks were not all counted.

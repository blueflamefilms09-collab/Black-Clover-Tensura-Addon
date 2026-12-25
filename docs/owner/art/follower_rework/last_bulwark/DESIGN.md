# The Last Bulwark (`last_bulwark`, SUR tank): look and effects, proposal

**Preview only, waiting for the owner's yes. Nothing here is in the mod.** Every picture is an offline render, not a picture from the game.
Look: `renders/look_before_after.png`, `look_after_block.png` (shield raised), `look_after_unarmed.png`, `look_closeups.png` (face, hair, his left side), `look_swing_test.png` (from behind too, no shield), `look_head_turns.png`, `look_outline.png` (black shapes beside the other two shield tanks). Effects: `renders/the_fortress_stands.png`, `tide_breaker.png`, `gate_of_judgement.png`, `sigil_shockwave.png`.
Rebuild: `sh source/run.sh`; `sh source/run.sh check` runs only the tests. Quad counts: `python3 -B source/measure.py effects/*.py`.

## 1. The look

**Idea:** he is what is left of a fortress. The helm is the top of a wall, the right shoulder is a gate tower that still has a light on, the left shoulder is a tower that has lost its crown, and his cape is the torn banner.

| Point | Today | Verdict |
|---|---|---|
| Outline | Box head with a small bar on it, two equal shoulders | Could be any golem. Fails |
| Colours | Mostly gold: every plate has a thick gold frame | Stone and rune do not show. Fails |
| Card | Silver plate, crimson cape, plume, gate shield | No crimson on him at all. Fails |
| Hair, prop, motion, light | Flat hat layer, no prop, nothing moves, no glow mask | Fails |
| Face, runes, moss, square shoulders, three-slab tassets | Good, his own | Kept |

**Kept from today's version:** stone skin and cyan eyes, slate hair with the cyan fleck (now also on the helm, which covers the hair there), the crest ridge with its cyan back, rune lights and moss on both shoulders, the two stacked slabs on the left one, the chest core in a gold frame, the back slab with its gold frame and two runes, **the long front slab, 6 x 10 with its gold frame and three rune lights**, three tasset slabs a side, knee blocks, heavy gauntlets with a rune, dark belt, the rune vein on his back, the shield, and gold as a real second colour: full frames on gauntlets, chest, front slab, back slab, knee blocks and tower corners.

**New**
- **Battlement helm:** one course of stone round the head, six merlons, cheek guards. The face stays open.
- **Hair in cubes:** a fringe of five strands of different length and angle that starts under the gold sill and leaves the eyes free, side locks, two bunches at the neck. Nine pieces.
- **From the card:** a thick crimson crest along the whole ridge that falls in three overlapping steps; crimson cloth on both sides of the front slab and below it; the banner as a cape.
- **The cape** hangs from a gold bar with two bosses across the shoulders. At arm height it is gathered at the edges of the rune slab and tied in gold, because an arm that swings back passes through everything wider there. Below the hands it opens to its full width, 14 pixels, with one gold fleur-de-lis on each half and real teeth of cloth.
- **Only on one side:** the gate tower with recessed arrow slits and four free merlons (right), and the gold **key of the gate** on a dark chain, in front of his left hip.
- **Chest core** is a real stone that stands out, and the only fully bright spot. All other runes stay, two steps darker with one bright pixel each.

**Left out or changed. Please look at these, they are yours to refuse:**
1. **Gold went down:** from about 51 % of what you see to about 31 % (stone, hair and dark 45, crimson 21, cyan 3; measured on the pictures without shield, front, sides and back). Shoulder slabs, collar and tassets have a gold edge instead of being all gold.
2. **The right shoulder's two gold slabs are gone.** The tower stands there. Its moss and rune light stayed.
3. The front slab is now two leaves, like a gate, one on each leg. Standing still it is one slab. In a step it opens, where today's leg goes through it.
4. The gold frame of the back slab sits one pixel further in on each side, under the edge of the cape.
5. The tassets sit about 3 pixels lower than today, because today's hands go through them. The gauntlets sit half a pixel further out.
6. The fleur-de-lis is on the cape, not in front: the front slab takes that place.
7. The big shield of the card, taller than he is, is not used. He keeps the shield at the size and place it has now.

| Checked | Result |
|---|---|
| `skin_check` for skin and both pieces | 0 FAIL |
| Cubes | 80 of 80 (20 parts, 60 armour). **No room left** |
| Glow | 1.0 % of the pieces' texels |
| Head turned up to 45 degrees each way | Free of the shoulders, except one lock of hair that touches a merlon by 0.24 pixel |
| Arms swung up to 45 degrees | Free of cape, tassets, front slab and key, except a cuff that touches the cape's upper corner by 0.18 pixel |
| Legs swung 45 degrees | Slab, crimson cloth, lower cape and key hang on the legs and move with them. The cape's lower half can touch its own upper half (cloth in cloth) |
| How it was tested | `source/sheet.py check`: every cube against every other in steps of 15 and 9 degrees. It tests the armour and cloth, not the bare skin, and not the raised shield |
| Shield in the hand | Placed by the game's own numbers (arm, hand, the item's display file, `ShieldFrame.fit`), so it sits exactly where today's shield sits, lowered and raised |
| Quads | 72 skin + 480 pieces + 1,007 shield = about 1,560 |

**Shield:** the weapon lane's remade Bastion Aegis (`../weapons/aegis_regalia`), not changed here. Stone, gold, cyan and moss fit him as they are. In my pictures its **rune ring is switched off** (`"ward": false`), because the shield he holds today has none and at this size it hides him. That ring is your choice in the weapon lane.

**Idle motion (needs Java, see 4)**

| Group | Motion |
|---|---|
| Crest, 4 cubes | 5 degrees back and forth, 70-tick wave, tails 8 ticks late |
| Cape, upper half | 2 degrees only: more would bring it to the arms |
| Cape, lower half | 4 degrees, 90-tick wave, right and left a little apart; moves with the leg |
| Key | 6 degrees, 50-tick wave |
| Core, slits, runes | Glow breathes between 80 and 100 %, 60 ticks |

**Which tool made it**

| Piece | Made with |
|---|---|
| Skin, hair, crest, cape, key, armour | **Script-made (fallback)**: `source/build_look.py` on `skin_kit.py`. Not made in Blockbench or Blender |
| Shield | Weapon lane, scripted in Blender's Python module |
| Effects | Shapes in Python that match `OrderMesh`; Java shapes after the port |

The mod also has a Blender-made gate shield as a design piece (`npc_designs/last_bulwark/prop_gate_shield.glb`). It is not used here.

## 2. The four effects

His materials only: cut stone, crimson, gold, and cyan light. No flat pictures, no magic circle.

| | The Fortress Stands | Tide-Breaker | Gate of Judgement | Sigil Shockwave |
|---|---|---|---|---|
| Role | domain of the unique Unbroken Gate (dearest active) | hardest hit of the unique Siege Warden | guard | ultimate |
| Main shape | a ring of towers and walls, his keep in the middle | nine shields shoulder to shoulder, full of weapons | a gatehouse with a portcullis | the sword sign of his gate (only here) |
| Gather | 0-8: the ground plan is drawn in cyan on the true 12 blocks | 0-14: spears, great swords and bolts fly at him and stop dead in the shields, then turn round | 0-8: two towers and a lintel come up, the portcullis hangs in its slot, crimson leaves swing | 0-18: the sign rises behind him to 7 blocks |
| Act | four towers and four walls stand up, front first; the keep rises behind him with his crimson banner on it | 14: the shields burst outwards and carry nine weapons to the true 8 blocks; paving is thrust up in a broken wave | leaves meet flush at 8, portcullis down at 13, oak bar into both towers at 16, then lock and gold key; the key turns until 24 | 22: it drops sword-first; one wave of broken wall rolls out to the true 12 blocks, each length rises, leans over and is swallowed |
| Break | from 48: every course of stone slides off by itself and sinks | from 22 the weapons stand in the ground; from 31 they topple and sink | from 31: lintel and bar crack in two, the portcullis falls forward and snaps, towers come down | from 30: ring in ten bars, sword in three, all of it into the ground |
| Length | 64 ticks | 42 | 46 | 52 |
| Peak quads near / from 30 blocks (limit) | **261 / 288** (300) | **288 / 297** (300) | **152 / 156** (160) | **273 / 294** (300) |
| Mean | 190 | 189 | 126 | 123 |
| Halo quads | 2 | 0 | 2 | 4 |
| Packets a cast | 1 | 1 | 1 | 1 |

- Gather times: Gate of Judgement slams at tick 8, the others act between tick 8 and 22, so a foe can react.
- **His masonry** is the same everywhere and copies his shoulder: flared foot, courses set off sideways in two greys, dark joints cut in between, gold string course, merlons, a lit arrow slit in a dark recess. Every foot stands in torn earth. What rises comes up out of the ground, it is not blown up from nothing.
- **Sight stays free:** the curtain walls sink to chest height after tick 26, the gate's planks after tick 20. The see-through portcullis, the towers, the lintel and the keep stay tall.
- The effect lasts 3 seconds, the domain's status effects 10 to 15. Afterwards nothing marks the area. A quiet reminder (four merlons on the edge, 40 quads) is possible and not drawn.
- Worst case, 12 full effects in one frame, all Tide-Breaker: 12 x 297 = 3,564 quads = 14,256 vertices. That fits "high" and is a little over "medium" (14,000), where the manager drops the farthest. The rest, and all beyond 48 blocks, draw one ring.

## 3. Every other move

Designs in words, **not drawn or measured**. Each has its own main shape. Limit 160 quads, ultimates 300.

| Move | Kind | Effect family | Planned |
|---|---|---|---|
| Gate Slam | cone, 4 | **Ram:** an iron-shod oak beam shoots from behind the shield and pulls back; three splinters | 90 |
| Bannerfall | buff, 8 | **One banner:** a crimson banner on a gold spear falls from above and sticks; cloth in six pieces; gold studs mark each ally's feet | 120 |
| Sigil Wall | guard, 4 | **Folding screen:** three iron panels unfold like a screen, a rune on each lights in turn | 110 |
| Rubble Quake | ring, 6 | **Fist:** a stone copy of his gauntlet punches up and drops; loose round cobbles hop away | 140 |
| Bulwark Bash | dash, 8 | **Plough:** two curved furrows of earth fold up left and right of the shield, cyan in the cut | 130 |
| Bannerstorm | weaken, 12 | **Cloth strips:** twelve torn pennants on no pole circle him at two heights, opposite ways | 150 |
| Siege Breaker | ring, 5 | **Trebuchet stone:** one great round shot on a broken chain comes down and sits in its crater | 150 |
| Rampart | buff, 6 | **Iron dome:** eight curved plates close like a helmet over the group, open again like petals | 155 |
| Retaliation Pulse | ring, 8 | **Dents:** his own armour plates jump off, ring outward as a hoop of bent plates and come back | 150 |
| Barricade Line | hold, 12 | **Stakes:** a row of sharpened logs tied with rope, set at a slant | 140 |
| Guardian's Vow | heal | **The key:** a large gold key turns over the ally, a small gate opens in cyan | 90 |
| Shatter Ground | line, 12 | **Chain:** a gate chain pulls taut under the ground and rips it open link by link | 150 |
| Siege Horn | cone, 10 | **Horn:** a bone and gold horn; four square, thick sound hoops grow out of it | 110 |
| Gate Sigil (ultimate) | buff, 12 | **Keystone arch:** a round arch builds itself over the allies stone by stone, the keystone lights last | 260 |
| Wall's Challenge (ultimate) | weaken, 12 | **Stone face:** a huge visor helm rises behind him, its jaw drops, chunks fly on the roar | 240 |
| Tide Pushback (ultimate) | line, 24 | **Shadow tide:** a black-violet wave of slabs comes in and is rolled back by a cyan edge | 280 |
| Kneel and Hold (ultimate) | guard, 4 | **Buttresses:** he kneels; four stone props lean in from behind and carry the shield | 170 |
| Shadow Breaker (ultimate) | burst, 16 | **Lantern:** a gate lantern drops into a dark ball, the ball cracks and light bars stand out | 230 |

Passives draw nothing by themselves. Three of them borrow the look: Sigil Regeneration (the core breathes faster), Guardian's Aggro (the arrow slits brighten), Last Stand (cracks on his skin turn cyan). 0 extra quads.

## 4. Steps to port (after your yes)

**Look**
1. `model/last_bulwark.png` to `textures/entity/gacha/`; `last_bulwark_parts` to `gacha_parts/` and its texture beside the skin; `last_bulwark_armour` to `gacha_armour/` and texture. The three files of today stay, a client setting picks old or new. The armour file is being edited in another lane: compare first.
2. `GachaBodyPartsFilesTest`: add `last_bulwark` to the parts list (20 cubes, limit 24). The armour has **60 cubes and the test allows 40**: raise it for UR and SUR, or split it into two files (cape, tabard and key hang on the legs, and the parts file cannot hold leg bones). The worn player armour (Bastion Plate) is made from the same shapes; decide whether it changes too.
3. New Java: glow pass for both `_glow.png` files (the one of the parts is empty, skip it), sway for crest, cape and key (they need their own groups; **until then they stand still**), levels of detail from `PlayerLod`.
4. The shield is the weapon lane's port. If it is not approved, today's shield fits this look too.

**Effects**
1. Append `gem` and the unlit switch to `OrderMesh` (shared with the other followers). One `VfxShape` at the very end.
2. One layer class. `effects/bulwark_fx.py` holds the shared shapes; rewrite it and the four files line by line. Declare 1,152 / 1,188 / 624 / 1,176 vertices (Fortress, Tide-Breaker, Gate, Sigil).
3. **Timing:** damage today does not wait for these pictures. Tide-Breaker should hurt from tick 14 to 22 by distance, Sigil Shockwave from tick 22 to 36. That needs a small bounded server queue, cleared on death, logout and dimension change, and it changes play, so it needs its own yes and a setting.
   Also, `KitEngine` shows a ring move for 24 ticks today; these need 64, 42, 46 and 52, so the length must come from the effect.
4. Put the new `.shape("...")` in `KitRowsSur.lastBulwark()`. Today they are BOSS_STONE_RING, BOSS_STONE_FISSURE, BARRIER_FX1 and BOSS_STONE_RING again; the setting brings those back.
5. The drawings assume flat ground. Fortress, Tide-Breaker and Sigil need the ground height per piece (9, 33 and 35 samples, once, on the client).

**Both:** file tests, a quad-count test per tick, a self-test, `/skilltest` for each move, and a picture from the CI game client.

## 5. Not checked
Not seen in a game and no Java written. First person, slopes, low ceilings, shader packs and the look with a player's own armour are open. The effect sheets use this folder's own camera and ground (`source/sheet.py`): higher, with 1-block squares, so you see where things stand. Without shadows flying pieces are hard to place. The outline sheet shows the other two tanks as their own lanes had them on this day. Effects are sorted from far to near, so where stones cut into each other the wrong one can show in front for a tick or two.

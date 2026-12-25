# The Last Bulwark (`last_bulwark`, SUR tank): look and effects, proposal

**Preview only, waiting for the owner's yes. Nothing here is in the mod.** Every picture is an offline render, not a picture from the game.
Look: `renders/look_before_after.png`, `look_after_block.png` (shield raised), `look_after_unarmed.png`, `look_swing_test.png`. Effects: `renders/the_fortress_stands.png`, `tide_breaker.png`, `gate_of_judgement.png`, `sigil_shockwave.png`.
Rebuild: `sh source/run.sh`. Quad counts: `python3 -B source/measure.py effects/*.py`.

## 1. The look

**Idea:** he is what is left of a fortress. The helm is the top of a wall, the right shoulder is a gate tower that still has a light on, the left shoulder is a tower that has lost its crown, and his cape is the torn banner.

| Point | Today | Verdict |
|---|---|---|
| Outline | Box head with a small bar on it, two equal shoulders | Could be any golem. Fails |
| Colours | Mostly gold: every plate has a thick gold frame | Stone and rune do not show. Fails |
| Card | Silver plate, crimson cape, plume, gate shield | No crimson on him at all. Fails |
| Hair, prop, motion, light | Flat hat layer, no prop, nothing moves, no glow mask | Fails |
| Face, runes, moss, square shoulders, three-slab tassets | Good, his own | Kept |

**Kept from today's version, all of it:** stone skin and cyan eyes, slate hair with the cyan fleck (now also on the helm, which covers the hair there), the crest ridge with its cyan back, square stacked shoulders with rune lights, moss on both shoulders, the glowing chest core in a gold frame, the back slab with its two runes, the rune slab at the belt, three tasset slabs a side, knee blocks, heavy gauntlets with a rune, dark belt, gold edges, the rune vein on his back, and the shield.

**New**
- **Battlement helm:** one course of stone round the head, six merlons, cheek guards. The face stays open.
- **Hair in cubes:** fringe, side locks, a long tail at the neck, seven pieces at different angles.
- **From the card:** crimson plume, torn crimson cape in four strips that leaves the rune slab free, crimson tabard with a gold fleur-de-lis.
- **Only on one side:** the gate tower with lit arrow slits (right), and the gold **key of the gate** on a chain (left hip).
- **Chest core** is now a real stone that stands out, not a painted patch.

**Left out: nothing was dropped.** Four things are different and you should know them:
1. Gold is now about a tenth of him instead of most of him.
2. The two shoulders are no longer the same. The left keeps today's two slabs; the right became the tower.
3. The rune slab in front is shorter (3 pixels instead of 10), because the crimson tabard hangs below it. It has two rune lights instead of three.
4. The big shield of the card, taller than he is, is not used. He keeps the shield at the size and place it has now.

| Checked | Result |
|---|---|
| `skin_check` for skin and both pieces | 0 FAIL, skin 28 colours |
| Cubes | 67 of 80 (20 parts, 47 armour) |
| Glow | 1.4 % of the pieces' texels |
| Limbs at 45 degrees | No plate goes through a limb. Tabard and back cloth hang on the legs in halves, so a step does not cut them; the fleur splits while he walks |
| Shield in the hand | Placed by the game's own numbers (arm, hand, the item's display file, `ShieldFrame.fit`), so it sits exactly where today's shield sits, lowered and raised |
| Quads | 72 skin + 402 pieces + 1,784 shield = about 2,260 |

**Shield:** the weapon lane's remade Bastion Aegis (`../weapons/aegis_regalia`), not changed here. Stone, gold, cyan and moss fit him as they are. In my pictures its **rune ring is switched off** (`"ward": false`), because the shield he holds today has none and at this size it hides him. That ring is your choice in the weapon lane.

**Idle motion (needs Java, see 4)**

| Group | Motion |
|---|---|
| Plume, 5 cubes | 5 degrees back and forth, 70-tick wave, tails 8 ticks late |
| Cape, 4 strips | 4 degrees, 90-tick wave, each strip a little later; up to 25 degrees back when he runs |
| Key | 6 degrees, 50-tick wave |
| Core, slits, runes | Glow breathes between 80 and 100 %, 60 ticks |

**Which tool made it**

| Piece | Made with |
|---|---|
| Skin, hair, plume, cape, key, armour | **Script-made (fallback)**: `source/build_look.py` on `skin_kit.py`. Not made in Blockbench or Blender |
| Shield | Weapon lane, scripted in Blender's Python module |
| Effects | Shapes in Python that match `OrderMesh`; Java shapes after the port |

The mod also has a Blender-made gate shield as a design piece (`npc_designs/last_bulwark/prop_gate_shield.glb`). It is not used here.

## 2. The four effects

His materials only: cut stone, crimson, gold, and cyan light. No flat pictures, no magic circle.

| | The Fortress Stands | Tide-Breaker | Gate of Judgement | Sigil Shockwave |
|---|---|---|---|---|
| Role | domain of the unique Unbroken Gate (dearest active) | hardest hit of the unique Siege Warden | guard | ultimate |
| Main shape | eight walls and four towers in a ring | the weapons that were swung at him | a gate | the sword sign of his gate |
| Gather | 0-8: the ground plan is drawn in cyan on the true 12 blocks | 0-12: spears, sword stubs and arrows stop in the air, held by a gold ring | 0-8: two towers come up, crimson leaves swing | 0-18: the sign rises behind him to 7 blocks |
| Act | walls stand up from front to back, banners fly, the sign stands behind him | 9-22: they turn round and fly to the true 8 blocks, paving jumps under them | slam at 8, portcullis down at 12, the sword bolts it by 17 | 22: it drops sword-first; ranks of stone jump outwards; ten crimson gate shields stand at the true 12 blocks |
| Break | from 48: walls topple outwards one by one | from 24: each weapon snaps in two where it lands | from 30: planks fall, towers lean away, portcullis lifts | from 34: ring in twelve bars, sword in three, shields fall |
| Peak quads near / from 30 blocks (limit) | **274 / 299** (300) | **251 / 249** (300) | **158 / 160** (160) | **271 / 291** (300) |
| Mean | 180 | 145 | 103 | 117 |
| Halo quads | 2 | 2 | 2 | 4 |
| Packets a cast | 1 | 1 | 1 | 1 |

- Gather times: Gate of Judgement slams at tick 8, the others act between tick 8 and 22, so a foe can react.
- **Sight stays free:** the curtain walls sink to chest height after tick 26, the gate's planks after tick 19. Only the see-through portcullis and the narrow towers stay tall.
- The effect lasts 3 seconds, the domain's status effects 10 to 15. Afterwards nothing marks the area. A quiet reminder (four merlons on the edge, 40 quads) is possible and not drawn.
- Worst case, 12 full effects in one frame, all the domain: 12 x 299 = 3,588 quads = 14,352 vertices. That fits "high" and is a little over "medium" (14,000), where the manager drops the farthest. The rest, and all beyond 48 blocks, draw one ring.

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
2. `GachaBodyPartsFilesTest`: add `last_bulwark` to the parts list (20 cubes, limit 24). The armour has **47 cubes and the test allows 40**: raise it for UR and SUR, or move the nine cubes of helm rim, merlons and cheek guards into a second file. The worn player armour (Bastion Plate) is made from the same shapes; decide whether it changes too.
3. New Java: glow pass for both `_glow.png` files (the one of the parts is empty, skip it), sway for plume, cape and key (they need their own groups; **until then they stand still**), levels of detail from `PlayerLod`.
4. The shield is the weapon lane's port. If it is not approved, today's shield fits this look too.

**Effects**
1. Append `gem` and the unlit switch to `OrderMesh` (shared with the other followers). One `VfxShape` at the very end.
2. One layer class. `effects/bulwark_fx.py` holds the shared shapes; rewrite it and the four files line by line. Declare 1,200 / 1,008 / 640 / 1,168 vertices.
3. **Timing:** damage today does not wait for these pictures. Tide-Breaker should hurt from tick 13 to 22 by distance, Sigil Shockwave from tick 22 to 34. That needs a small bounded server queue, cleared on death, logout and dimension change, and it changes play, so it needs its own yes and a setting.
   Also, `KitEngine` shows a ring move for 24 ticks today; these need 64, 38, 44 and 56, so the length must come from the effect.
4. Put the new `.shape("...")` in `KitRowsSur.lastBulwark()`. Today they are BOSS_STONE_RING, BOSS_STONE_FISSURE, BARRIER_FX1 and BOSS_STONE_RING again; the setting brings those back.
5. The drawings assume flat ground. The two 12-block rings need the ground height per piece (12 and 10 samples, once, on the client).

**Both:** file tests, a quad-count test per tick, a self-test, `/skilltest` for each move, and a picture from the CI game client.

## 5. Not checked
Not seen in a game and no Java written. First person, slopes, low ceilings, shader packs and the look with a player's own armour are open. The tool draws the walls without shadows, so in the pictures they seem to float a little. Effects are sorted from far to near, so where stones cut into each other the wrong one can show in front for a tick or two.

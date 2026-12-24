# Clockwork Golem (`clockwork`, SSSR tank): rework proposal

**Status: preview, waiting for the owner's yes. Nothing here is in the mod.** All pictures are offline renders from the preview tool, not from the game.

## 1. Look

Start with `renders/look_before_after.png`.

**Today:** a player body in brown with a box head, a clock face on the chest and two short stacks. The card shows a walking clock tower. `skin_check` fails (empty hat layer). It holds a plain sword; the shield on its card exists as an item (Timekeeper's Bulwark), but the golem never gets it.

| Kept from today | Where it is now |
|---|---|
| Visor with two amber eyes | Same place, two pixels wide each |
| Cream clock face with dark hands on the chest | A raised dial with two small hands and four marks. The amber lamp is its hub, a real cog sits behind it |
| Blue-grey steel | Neck ring with brass rivets, elbows, belt buckle, chest rivets, knees, left wrist, the key |
| Brass and steel cog-weave tabard | The left front cloth, with a cream border |
| Framed copper panels on both bracers | Same, on all sides of both |
| Copper boiler hatch, dark frame | Middle of the back, seen through the open wheel |
| Two equal crenellated shoulders | Both alike again, copper band under the teeth |
| Two stacks, copper belt, yellow leg panels, copper soles | Kept. The stacks now stand upright behind the shoulders |

| New | What it is |
|---|---|
| Outline | A stepped, pointed tower roof with an open belfry and a bell in it. Clear air between the head and both stacks |
| Right arm | A piston: dark sleeve, brass rod with air round it, blocky fist with four knuckles and a thumb. The elbow is visible |
| Back | A machine gear with eight wide square teeth, brass spokes and a hub, waist to neck high. A second small cog meshes with it. A steel winding key rests at 35 degrees |
| Cloth | Crimson with a gold hem: right front, left hip, back |
| Steam | One solid puff of two cubes over each stack |

| Checked | Result |
|---|---|
| `skin_check` for the skin and all pieces | 0 FAIL. Skin 27 colours (the guide says 25 to 60) |
| Cubes | 59 of 60: 55 on the body, 4 are the steam |
| Lit pixels | 0.4 % of the skin, under 1 % of the pieces |
| Legs and fist at 45 degrees, **shield on** | `renders/look_limbs_45.png`: nothing cuts through. `sheet.py clear` also tests points on every cloth, the wheel, the key and the shield against all body parts: no hit at rest, in both strides, with the fist raised, or while the wheel and key turn |
| Shield | 753 quads (limit 2000; today's 1110, the weapons group's version 2295) |

The clear result needs three things in the game: each front cloth goes up with its own leg, the back cloth with the leg behind, and the piston arm swings out to 31 degrees when it goes back. The shield arm swings 22 degrees, because vanilla halves the swing of an arm that holds something.

**Moving while idle** (`renders/motion_idle.png`, three phases):

| Bone | Motion |
|---|---|
| `turn_wheel`, `turn_cog` | One click of 11.25 degrees every 10 ticks, against each other |
| `turn_key` | Slowly the other way, 2 degrees a tick; three times as fast during Overclock |
| `sway_sash_front_r`, `_front_l`, `_side`, `_back` | 3 to 5 degrees, 60-tick wave, each a little later |

Close pictures: `renders/closeup_face_chest.png` (face, chest, fist, back).

### The shield: one design

`renders/shield_sheet.png`. **This is the only version to approve.** It replaces the earlier one here and the one in `weapons/gear_lower_ranks/`; it is used in every sheet of this folder.

- From today's shield: plank-like cream face, four copper corner blocks, a dark and a gold hand, bright square hub.
- From the weapons group's version: steel planks on the back, small cogs on the corners.
- New: straight raised marks (4 thick, 8 thin), hands apart at 10:10, twelve square teeth, crimson ribbon with a gold hem like the sash. Pixels are the skin's size (1/16 block) in the skin's colours, no noise.
- **Hold:** `renders/hand_closeup.png`. The crimson bar runs through the closed left fist, on two brass arms from the braces. The dial stands upright and faces forward. The bar sits 1/4 block off the middle, so the chest stays visible.

### Left out

| What | Why |
|---|---|
| **The sword it holds today** | Both hands are taken: shield left, piston fist right. The item itself stays. **Owner's choice:** if the sword must stay, the fist has to become a normal hand |
| The cog-weave pattern on the back plate | The boiler, hatch and wheel cover that spot. The weave lives on in the front cloth |
| The flat box head | The tower roof sits on it |
| The outward tilt of the two stacks | They stand upright, so they do not lean into the head |
| The brass and black striped rim, the stone-like grain and the wooden back of today's shield | They were noise at a distance. The rim is plain brass on bronze teeth, the back is steel planks |
| From my first draft only: the rotated squares on shoulders, knees and buckle, the cheek plates, the bare spire | The cog idea stays: a real cog on the chest, one on the back, and one painted into each shoulder plate |

**Weak spots, honestly:** the key still overlaps the spokes in a straight view from behind; from the side and at an angle it is clear. The small cog and the wheel share teeth space but are 0.7 pixel apart in depth, so they do not cut each other. The golem's body is as tall as a player, the roof makes it about 2.7 blocks; a doorway of 2 blocks will clip the roof (looks only, the hitbox does not change).

## 2. Three signature effects

Same shapes as `OrderMesh`, one ramp: iron, umber, bronze, brass, gold, near-white; amber for light. Three moments each, at dusk and in daylight. Three different outlines: a cone, a ring wall, a tower.

| Move | Picture | What happens | Quads, peak (mean) |
|---|---|---|---|
| **Mainspring Release** (unique, strongest active) | `renders/effect_mainspring_release.png` | The golem's own key winds a watch spring flat round a ratchet. At tick 14 a crimson lever snaps out, the spring leaps up a post into a three-turn cone and whips out to 7 blocks. The amber lamp sits in its cage on the post, the key spins off with its stem, solid steam rolls out. The band breaks into fourteen shards that tumble and drop. | 267 (200) |
| **Clockface Bulwark** (defence) | `renders/effect_clockface_bulwark.png` | Twelve clock segments with real numerals, I to XII, on both faces, lock round it one after another. Two hands sweep above them, inside the ring. Three meshed gears turn at the foot. The hour lights up, amber beads run into the chest lamp. The hands pull in, then the plates topple outwards. | 296 (246) |
| **Grand Chime** (ultimate) | `renders/effect_grand_chime.png` | A belfry rises astride the golem: two posts, a beam, its own pointed roof. A bell closes from ten staves and tolls three times. Each toll drops one lying gear that runs out to 10 blocks; only the outer edge of its teeth is lit, and only the bell's lip. The stacks puff with each toll. Then posts and staves tip and fall. | 264 (136) |

Budget for a signature ability is 300, the hard wall 400. The peak is measured on every tick, near from four sides and far from eight, after dropping faces that look away. Halos: 1 per effect. The bell's lip lights up every 7 ticks, just under 3 times a second. Worst case, 12 effects at 296 quads: about 14,200 vertices a frame; the rest and all beyond 48 blocks draw one ring. No particles are used; steam and splinters are 6 to 20 cubes inside the counts above.

## 3. Every other move

Each has its own main shape. Limit 160 quads, Titan's Descent and Winding Wall 300. **These are designs in words; they are not built or rendered.**

| Move | Family | Main shape and motion |
|---|---|---|
| Piston Punch | piston | A square iron cylinder with a brass rod shoots 4 blocks from the fist in 3 ticks, and pulls back slower; a dented plate falls off |
| Steam Vent Burst | steam | Six short pipes rise round it, caps flip open, fat blocky steam puffs roll outwards and shrink. No smoke pictures |
| Clock-Face Ram | shield | A larger copy of its dial, seen from the front, pushes ahead for 8 blocks; the hour marks are left behind as sparks |
| Gear Barrage | cogs | Up to four cogs, one per foe, roll on edge along the ground, each turning its own way; they split in half on the hit |
| Overclock | wheel | Three nested open wheels round the chest lamp, each on its own axis and faster and faster; allies get one small cog |
| Titan's Descent (ultimate) | tower | A square clock-tower top with four dials comes down on the marked spot; its shadow is four corner stones that close in first. It breaks floor by floor |
| Winding Wall (ultimate) | wall | Six man-high cogs stand upright round it, meshed tooth to tooth, neighbours turn against each other, then stop with a jolt. Upright wheels, so it is not the Bulwark again |
| Scalding Steam (passive) | steam | One small puff of two cubes from each stack every 20 ticks, at most 12 quads each. Its shape is built and shown in the look sheet; the timing is words only |
| Tick-Tock Presence (passive) | wheel | No own effect: the back wheel's click gets a small amber tooth for a moment |
| Brass Plating, Cog-Locked Stance | plate | Four small plates snap on when absorption renews, 24 quads, 10 ticks |
| Boiler Heart, Perpetual Motion, Piston Muscles, Immovable Cogs | none | Shown by the lamp, wheel and key only, so a fight stays readable |

## 4. Steps to put it into the mod (after a yes)

1. **Files under a new id** (`clockwork_v2`), old ones kept. A client setting brings the old look back. The golem has no wearable armour set of its own (`GachaArmourItems` has none for it), so no player item changes.
2. **Pieces:** `clockwork_parts` to `gacha_parts/`, `clockwork_armour` to `gacha_armour/`. The follower renderer already draws both. `clockwork_steam` becomes the passive's effect: each puff rises, swells and shrinks.
3. **Loader:** `GachaBodyParts` skips the seven moving bones without a word. Add names starting with `turn_` and `sway_` as child parts with their own pivot and turn them in the renderer, the cloths with the legs as in `cloths()` in `source/sheet.py`. Add a full-bright pass for the two `_glow.png` files.
4. **Arms:** resting pose right 10 forward and 16 out, left 35 forward and 36 out; the swing limits from section 1.
5. **Distance:** beyond 24 blocks no wheel spokes, key, cloths or steam; beyond 64 no glow.
6. **Shield:** mesh, texture and glow of `timekeepers_bulwark` replace the item's look; old look behind the setting. Give the golem the shield in the **left** hand in `GachaFollowerEntity` and an empty right fist instead of the sword, if the owner agrees. Check that its hit damage does not drop. Set the item's display values so the bar lands in the fist as here. The mod already draws straps and a grip bar on this item (`ShieldStraps`): leave that bar out for the new mesh, or there are two. Engravings already exist.
7. **Effects:** add `face`, the unlit switch and a "sort with this plate" value to `OrderMesh` (without it the numerals can vanish behind their plates), one new entry at the **end** of `VfxShape`, one layer with a budget of 300 quads (1200 vertices), and new `.shape(...)` names in `KitRowsSssr`. The golem's rows stay the same otherwise.
8. **Timing, needs a decision:** `KitEngine.cast` deals the damage at once and lets the effect live 30 ticks (burst), 24 (nova) or 40 (guard). These effects gather first and last 40, 58 and 64. Best: a short wind-up on the server (hit at tick 14 for the spring, at tick 16 for the chime, still one hit). That makes both moves dodgeable, so it changes the balance. Without it, cut the gather to 3 ticks.
9. **Tests and admin:** file tests for skin and pieces, a quad test for the three effects, a self-test, `/skilltest` for each move, a picture from the CI game client. Only that picture may be called in-game.

## 5. How it was made

| What | Label |
|---|---|
| Skin and the cube pieces | **Script-made (fallback)** with `npc_skin_guide/tools/skin_kit.py`. Not Blockbench: it is not installed here |
| Shield | **Made in Blender** through its Python module (5.3.1, no window), `model/timekeepers_bulwark.blend` kept. Shapes by script, pixels painted by script. Built with the weapons group's kit |
| Effects | Code only, for the preview tool; not yet Java |
| Pictures | `source/sheet.py`: the shared tool, unchanged, plus moving bones and a shield placed by its grip bar. In the game the hand position comes from the item's display values, so the hold must be checked there again |

Rebuild from `source/`: `<python with bpy> make_shield.py`, `python3 -B make_look.py`, then `python3 -B sheet.py look` (also `close`, `hand`, `shield`, `swing`, `motion`, `before`, `clear`) and `python3 -B sheet.py effect grand_chime.py`. `source/swing.json` is from the first draft and no longer used.
`renders/shield_before.png` shows today's shield item in the golem's hand, for comparison only.

# Clockwork Golem (`clockwork`, SSSR tank): rework proposal

**Status: preview, waiting for the owner's yes. Nothing here is in the mod.** All pictures are offline renders from the preview tool, not from the game.

## 1. Look

See `renders/look_before_after.png`.

**Today:** a normal player body in brown. A flat box head, a checkered pattern on belly and back, thin shoulders. The card shows a walking clock tower; that is missing. `skin_check` fails (empty hat layer). The golem also holds a plain diamond sword: the shield on its card exists as an item (Timekeeper's Bulwark), but `holdGachaWeapon` does not give it to the golem.

**Kept:** the idea (bronze, visor with two amber eyes, shoulder stacks, shield item and its name). **New:** everything drawn.

| Part | What it is |
|---|---|
| Outline | Dome with a spire, a huge right shoulder with a stack, a toothed wheel behind the head, a winding key in the back |
| Chest | Glowing amber lamp behind a cog-shaped cage |
| Only on one side | The great piston fist (right), shield and crimson side cloth (left) |
| Colours | Bronze, then dark iron and brass. Crimson and cream only in the sash. Amber is the only light |
| Shield | Clock face on a cog, four small wheels in the rim, moving hands, crimson ribbon, grip and iron cross at the back |

| Checked | Result |
|---|---|
| `skin_check` for skin and both pieces | 0 FAIL, skin 23 colours (the guide says 25 to 60; Tensura's own start at 24) |
| Cubes | 60 of 60 (36 on head and body, 24 on arms and legs) |
| Lit pixels | 0.4 % of the skin, 1.1 % of the pieces |
| Arms and legs at 45 degrees | `renders/look_limbs_45.png`: the metal parts stay clear. **The front leg goes through the sash** unless the sash moves with the leg |
| Shield | 1628 quads (limit 2000); today's 1110, the weapons group's version 2295 |

**Moving parts while idle** (bones already separate in the file):

| Bone | Motion |
|---|---|
| `turn_wheel` | One click of 11.25 degrees every 10 ticks, with a tiny overshoot |
| `turn_key` | Slowly the other way, 1 degree a tick; three times as fast during Overclock |
| `sway_sash_front`, `_side`, `_back` | 4 to 6 degrees, 60-tick wave, each a little later; plus half of the leg's swing for the front |

**Weak spots, honestly:** the shield's pixels are finer (1/20 and 1/40 block) than the skin's 1/16. At 1/20 the dial's hour marks turned to mush, so the dial kept 1/40. The upright shield hands in the picture are both at 12: the tool does not turn them. The golem is as tall as a player; a scale of 1.2 would fit "towering", but that is the owner's choice.

## 2. Three signature effects

Same shapes as `OrderMesh`, one ramp: iron, bronze, brass, gold, near-white; amber for light. Three moments each, at dusk and in daylight.

| Move | Picture | What happens | Quads, peak (mean) |
|---|---|---|---|
| **Mainspring Release** (unique, strongest active) | `renders/effect_mainspring_release.png` | The golem's own key winds a watch spring round a ratchet at the target, click by click. At tick 14 a crimson lever is knocked away, the spring leaps up into a cone and whips out to 7 blocks, the key flies up. The band breaks into twelve strips. | 258 (188) |
| **Clockface Bulwark** (defence) | `renders/effect_clockface_bulwark.png` | Twelve hour plates rise one after another, clockwise. Two solid hands close the clock. Cogs turn under it, amber beads run into the chest lamp, one hour after another lights up. At the end the plates topple outwards. | 294 (245) |
| **Grand Chime** (ultimate) | `renders/effect_grand_chime.png` | Ten staves close to a bell over its head, a band locks them. It tolls three times; every toll drops a toothed hoop that runs out to 10 blocks. Then the staves fall apart. | 239 (121) |

Budget for a signature ability is 300, the hard wall 400. The peak is measured on every tick from four sides, after dropping faces that look away. Halos: 1 per effect. The bell's rim lights up every 7 ticks, just under 3 times a second. Worst case, 12 effects at 294 quads: about 14,100 vertices a frame; the rest and all beyond 48 blocks draw one ring.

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
| Scalding Steam (passive) | steam | One small puff from each stack every 20 ticks, 6 quads each |
| Tick-Tock Presence (passive) | wheel | No own effect: the back wheel's click gets a small amber tooth |
| Brass Plating, Cog-Locked Stance | plate | Four small plates snap on when absorption renews, 24 quads, 10 ticks |
| Boiler Heart, Perpetual Motion, Piston Muscles, Immovable Cogs | none | Shown by the lamp, wheel and key only, so a fight stays readable |

## 4. Steps to put it into the mod (after a yes)

1. **Files under a new id** (`clockwork_v2`), old ones kept. A client setting brings the old look back. The golem has no wearable armour set of its own (`GachaArmourItems` has none for it), so no player item changes.
2. **Pieces:** `clockwork_parts` to `gacha_parts/`, `clockwork_armour` to `gacha_armour/`. The follower renderer already draws both; the diamond armour the golem wears for its stats is not drawn today either.
3. **Loader:** `GachaBodyParts` skips the five moving bones without a word. Add names starting with `turn_` and `sway_` as child parts with their own pivot and turn them in the renderer. Add a full-bright pass for the two `_glow.png` files.
4. **Distance:** beyond 24 blocks no wheel spokes, key or sash; beyond 64 no glow.
5. **Shield:** mesh, texture and glow of `timekeepers_bulwark` replace the item's look; old look behind the setting. Pick one version with the weapons group, which has its own in `weapons/gear_lower_ranks/`. Give the golem the shield in the **left** hand in `GachaFollowerEntity` and an empty right fist instead of the sword. Check that its hit damage does not drop without the sword. Redo the grip table; engravings already exist for this item.
6. **Effects:** add `face` and the unlit switch to `OrderMesh`, one new entry at the **end** of `VfxShape`, one layer with a budget of 300 quads (1200 vertices), and new `.shape(...)` names in `KitRowsSssr`. The golem's rows stay the same otherwise.
7. **Timing, needs a decision:** `KitEngine.cast` deals the damage at once and lets the effect live 30 ticks (burst), 24 (nova) or 40 (guard). These effects gather first and last 40, 58 and 64. Best: a short wind-up on the server (hit at tick 14 for the spring, at tick 16 for the chime, still one hit). That makes both moves dodgeable, so it changes the balance. Without it, cut the gather to 3 ticks.
8. **Tests and admin:** file tests for skin and pieces, a quad test for the three effects, a self-test, `/skilltest` for each move, a picture from the CI game client. Only that picture may be called in-game.

## 5. How it was made

| What | Label |
|---|---|
| Skin and both cube pieces | **Script-made (fallback)** with `npc_skin_guide/tools/skin_kit.py`. Not Blockbench: it is not installed here |
| Shield | **Made in Blender** through its Python module (5.3.1, no window), `model/timekeepers_bulwark.blend` kept. Shapes by script, pixels painted by script. Built with the weapons group's kit; design follows their shield |
| Effects | Code only, for the preview tool; not yet Java |
| Pictures | `source/sheet.py`: the shared tool plus a shift so the shield sits in front of the fist, and a wider frame. In the game the hand position comes from the grip table |

Rebuild from `source/`: `python3 -B make_look.py`, `<python with bpy> make_shield.py`, `ZOOM=1.2 python3 -B sheet.py look follower.json <out.png>`, `python3 -B sheet.py effect grand_chime.py <out.png> follower.json`.
`renders/shield_before.png` shows today's shield item in the golem's hand, for comparison only.

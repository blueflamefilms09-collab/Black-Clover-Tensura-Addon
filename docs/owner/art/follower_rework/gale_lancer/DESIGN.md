# Gale Lancer (SSR, warrior): look and effects, proposal

**Preview only. Nothing here is in the mod; the owner decides.** Every picture is an offline render from `_tool/preview.py`, not a picture from the game.

| Sheet | Shows |
|---|---|
| `renders/look_before_after.png` | today above, proposal below |
| `renders/look_swing_45.png` | arms and legs at 45 degrees |
| `renders/effect_tempest_impale.png`, `effect_cavalry_charge.png`, `effect_gale_spiral.png` | three moments each, dusk and daylight |

## 1. Today, against the standard

| Point | Today | Verdict |
|---|---|---|
| Outline | a box head and a coat; the card's ponytail, scarf and feathers are missing | fails |
| Hair | flat hat layer, dark teal; the card is silver-green | fails |
| Colours | gold is almost as large as white and green | fails 60 / 30 / 10 |
| Skin check | 0 FAIL, slim arms | kept: slim arms, green eyes, white, green and gold |
| Weapon | `FollowerGear` gives him a vanilla **iron sword**. His spear, Zephyr's Sigh, is in the mod, but `holdGachaWeapon` never puts it in his hand | fails |
| Moving parts, glow | none | fails |

**Fault found in the mod, not only for him:** `GachaBodyParts.build` turns cubes the wrong way round the x and z axes compared with GeckoLib, the skin guide and the preview tool (checked with matrices; the y axis is right). His skirt plates should flare out and fold inwards instead. The "before" sheet shows them as the loader turns them. `CubeModelLoader` has the same line; I did not check whether its files expect it.

## 2. The new look

He reads as "the wind is always pulling at him":
- **Head:** silver-green hair, a high two-strand ponytail in an arc to his right, fringe and side locks, gold circlet with one green gem, three white feathers.
- **Body:** white shirt and short coat, green lapels, a gold wing on the back, black corset belt, two swallow tails. A sage scarf streams to his left.
- **One side only:** the feather shoulder (right), the small green shoulder and bracer (left), the thigh strap (right).
- **Legs:** black breeches, white boots with gold. The card shows bare thighs; the breeches are my choice.
- **Weapon:** Zephyr's Sigh in the version of the weapon rework (`../weapons/gear_lower_ranks`). `model/zephyrs_sigh*` is only a copy for the renders; port from that folder.

| Number | Value | Limit |
|---|---|---|
| Cubes on the skin | 45 (hair and head 21, scarf and coat 12, shoulders, bracer, hips and boots 12) | 45 (SSR) |
| Weapon | 709 quads | 2000 |
| Whole follower | 72 + 270 + 709 = 1051 quads | |
| Skin colours | 33 | 25 to 60 |
| `skin_check.py --geo` | 0 FAIL, 0 warnings | 0 FAIL |
| Glow mask | 0.6 % of the pieces' texels (forehead gem) | 5 % |

**Movement for the port** (written down only, no clip exists):

| Group | Cubes, in file order | Turns about | Swing |
|---|---|---|---|
| ponytail, long strand | `armorHead` 6 to 11 | 0, 32.8, 3.6 | 5 degrees sideways, 4 up and down, 2.4 s |
| ponytail, short strand | `armorHead` 12 to 15 | 0.4, 32.6, 4.2 | 7 degrees, 1.9 s, half a beat later |
| scarf, two tails | `armorBody` 1 to 4 and 5 to 7 | 2.6, 23, 3.4 and 1.4, 22.2, 3.6 | 8 and 11 degrees, 1.6 s and 2.1 s |
| coat tails | `armorBody` 8 to 9 and 10 to 11 | 2.3 left and right, 15, 2.8 | 4 degrees, plus up to 25 when he runs |

## 3. The three main effects

The family is the **wind blade**: one solid with a four-sided, sharp-edged section (`effects/wind.py`, `sweep`). Leaves, feathers, streams and moons are all made from it, in five steps of his green, one near-white and his gold.

The kit has no separate ultimate. Tempest Impale is the unique's strongest active and stands in for it.

| | Tempest Impale | Cavalry Charge | Gale Spiral |
|---|---|---|---|
| Main shape | his own spear as a 6.5 block storm lance, point down | a horse of wind blocks under him, lance couched | two great moon blades round a gold point |
| Gather | 0 to 11: twelve leaves stand on the real radius (4.5), the eye turns overhead with the lance in it | 0 to 9: the blocks fly together from behind | 0 to 9: the moons close round the spear, leaves are pulled in |
| Act | 11 to 31: it falls, lands at 17, leaves are blown flat, three streams wind round the shaft | 9 to 23: gallop, mane and tail whip, four blades fold back from the lance point | 9 to 25: runs 14 blocks, outer and inner moons turn against each other, leaves are torn up along both edges |
| Break | 31 to 46: shaft in three, blade and wings apart, feathers rise (the foes are lifted too) | 23 to 34: blocks and leaves scatter | 25 to 36: the moons snap into flying shards |
| Peak quads | **294** | **241** | **286** |
| Quads at the three pictures | 168 / 253 / 290 | 101 / 172 / 226 | 132 / 193 / 279 |
| Halos (in the peak) | 2 | 3 | 2 |

All three need the **signature** budget (300). Four of him casting at once: about 1,200 quads, 4,800 vertices.

## 4. Every other move

Not built or rendered yet; quads are targets. No move repeats another one's main shape.

| Move | Effect family and main shape | Quads |
|---|---|---|
| Gust Thrust (line, 9) | one long needle blade out of the spear head, three thin gold-edged collars slide along it and burst one after the other | 110 |
| Leaf Blade Rain (volley, 4 foes) | four big leaves with a gold vein hang in a fan behind his shoulder, then fly one by one; each splits in two on the hit | 130 |
| Cyclone Ring (nova, 5) | a flat wheel of eight curved blades at spear height, like a turbine, widening to the real radius; under it short streams go up, where foes are lifted | 160 |
| Wind's Blessing (buff, 6) | two small feather wings open at the heels of everyone helped, beat twice and shed three feathers | 40 each, 4 allies at most |
| Featherfall Coat (passive) | only while falling: five shoulder feathers spread to a half canopy above him | 40 |
| Slipstream (passive) | only while running: two thin streams from the scarf ends | 16 |
| Leaf-Light Stride (passive) | on each jump one leaf plate under the foot, gone in 6 ticks | 8 |
| Windwrap Grip (passive) | the two wind bands already on the reworked spear | 0 extra |
| Gale Eyes (passive) | the forehead gem brightens; foes keep the vanilla glow outline | 0 extra |
| Cutting Draft (passive) | three small blades circle slowly at knee height, two of them against the third | 24 |

## 5. Port, after the owner's yes

1. **Loader first.** Correct the x and z turn in `GachaBodyParts.build` for the new files only, for example with a marker in the geo file. Changing it for all would change every follower's armour, so that needs its own before and after. Without this step the ponytail and scarf bend the wrong way.
2. **Look.** Add the skin, `gacha_parts/` (geo, texture, glow mask) and `gacha_armour/` under new names; keep the old files behind a client setting. The bones used are ones the loader reads. The id is already in `IDS` and `SLIM`. `GachaBodyPartsFilesTest` allows 24 cubes in a parts file; this one has 33, so raise that limit to the SSR budget.
3. **To write in Java:** glow pass for the parts, sway for the groups in section 2 (they need bones of their own), and levels of detail through `PlayerLod`.
4. **Weapon.** Add `gale_lancer` to `holdsOwnWeapon` and give `ZEPHYRS_SIGH` in `holdGachaWeapon`. Engravings and the Better Combat file exist already. Check the grip in the game: here it was set by hand.
5. **Effect shapes.** Append `face` with the unlit switch, `gem` and `sweep` to `OrderMesh`; append one shape at the end of `VfxShape`, ability in the seed; one layer with `vertexBudget` 1200. Leave out blades shorter than 0.05.
6. **Timing.** `KitEngine` deals the damage in the same tick it sends the effect. To make the gather a real warning, the hits must wait: 17 ticks for Tempest Impale, 9 for the start of the other two. That changes the fight, so it is the owner's decision. Without it the gather must be cut to 2 or 3 ticks.
7. **Length and place.** The engine sends LINE and DASH effects for 14 ticks and BURST for 30; these run 46, 34 and 36. Cavalry Charge must use `fxFollowing`, because it rides with him, and needs the riding pose. Turn by `inst.followYaw`.
8. **Also:** old effects behind a setting, quad-count test, file tests, self-test, an admin way to trigger each effect, a picture from the CI game client.

## 6. Checklist, honestly

- **Look, met:** outline, face, hair in cubes, one-sided parts, colours, glow, weapon, 45 degree swing by eye. The coat tails were raised after the first swing test cut through a leg.
- **Look, open:** movement is only described. From straight in front the spear head covers part of the ponytail.
- **Effects, met:** solids only, at least four layers and three speeds, readable in daylight, all under 300 quads.
- **Effects, open:** the timing in point 6. The warning ring of Tempest Impale is thin in tall grass. Cavalry Charge surrounds him for about 20 ticks, but his head and chest stay free.
- **Not seen in a game**, not tested with shaders, fog, first person or several players.

## 7. What made it (rules 14 and 15)

- Skin, hair, scarf, coat, feathers, armour: **script-made (fallback)** with `skin_kit.py` (`source/build_look.py`). Not Blender, not Blockbench, no `.bbmodel`.
- Spear: from the weapon rework, geometry scripted in Blender's Python module, skin painted by script. I did not change it.
- Effects: Python shapes for the preview, to be rewritten as Java shapes.
- Rebuild: `python3 -B source/build_look.py`, then `python3 -B ../_tool/preview.py look source/after.json <out.png>`.

**New:** hair, scarf, feathers, coat, three effects. **Replaced if approved:** skin and armour piece (old ones stay behind a setting), iron sword, three stock effects. **Kept:** slim arms, colours, kit numbers.

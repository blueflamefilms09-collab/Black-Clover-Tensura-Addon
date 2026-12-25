# Gale Lancer (SSR, warrior): look and effects, proposal

**Preview only. Nothing here is in the mod; the owner decides.** Every picture is an offline render (`source/sheets.py`, which uses the shared `_tool/preview.py`), not a picture from the game. This is the second version, after the review; the first one is in `source/first_try/`.

| Sheet | Shows |
|---|---|
| `renders/look_before_after.png` | today above, proposal below |
| `renders/look_details.png` | the whole spear, the face, the hand from three sides, the hair ring |
| `renders/look_swing_45.png` | arms and legs at 45 degrees, both ways, from four sides |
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
- **Head:** silver-green hair with crown, fringe, side locks and back hair as cubes; a tail of three thin strands (2 wide, tapering to 1) that leave a gold ring together, part, and stream back and to his left, away from the spear. A thin gold band climbs to one green gem. Two white feathers lie back along the head.
- **Face:** two equal dark lashes, white, dark and light green iris, one 2-pixel mouth, free of hair.
- **Body:** short white coat with green lapels and the green chest gem, green sash, black belt, a gold wing on the back. A sage scarf: a long tail to his left and a short one down the back, tapering to gold-edged points.
- **Shoulders and arms:** a white and gold pauldron with a green gem cube on both sides, a gauntlet on both arms (slim right, tall left), black fingerless gloves. Only on the right: a small wing of five quilled feathers in two rows, behind the arm.
- **Legs:** a fan of four green and white skirt plates with gold hems, a long green back panel with gold edges between two white coat tails, black shorts, a two-band leather strap with one gold buckle (right thigh), white boots with one unbroken gold vine and a green foot.
- **Weapon:** the current remake of Zephyr's Sigh. `model/zephyrs_sigh*` is a copy, for the renders, of `../weapons/gear_lower_ranks/meshes/`; port from there. It is held where the original was: the grip point is the mesh's own `gripxyz`, the angle comes from the item's unchanged display values. The white grip is inside the fist; only its ends show.

| Number | Value | Limit |
|---|---|---|
| Cubes on the skin | 45 (hair and head 20, scarf 6, shoulders and feathers 9, gauntlets 2, skirt and coat tails 8) | 45 (SSR) |
| Weapon | 926 quads, 3.1 blocks | 2000 |
| Whole follower | 72 + 270 + 926 = 1268 quads | |
| Skin colours | 39 | 25 to 60 |
| `skin_check.py --geo` | 0 FAIL, 0 warnings | 0 FAIL |
| Glow mask | 0.9 % of the pieces' texels (gems) | 5 % |

### Left out, or changed, compared with today

Every part of today's look is back. These did not come over one to one:

| Today | Now | Why |
|---|---|---|
| Teal hair | silver-green; one strand of the tail keeps today's green | the card and the kit text say green-silver |
| Gold plate on the forehead | a green gem on a thin gold band | the card |
| Broad gold belt | black belt with one gold band and a gold clasp, green sash above it | gold covered about as much as green and white |
| Gold frames round legs and boots, green shin panels | white boots with a green foot and a gold vine | the card |
| Solid gold pauldrons and gold-framed gauntlets | the same pieces in white with gold edges | too much gold for the 60 / 30 / 10 rule |
| Gold-framed plate on each hip | painted on the side of the outer skirt plate | no cubes left; it swung into the coat tails |
| Iron sword | his own spear | the kit is about the spear |

### Questions for the owner

1. **Legs:** the bare thighs, dark shorts and strap now follow the card. The first version had full black breeches. Which one?
2. **He or she:** the card shows a feminine figure, the kit text and this file say "he". The model works for both. Should the text or the art change?

**Movement for the port** (written down only, no clip exists):

| Group | Cubes, in file order from 0 | Turns about | Swing |
|---|---|---|---|
| tail, long strand | `armorHead` 9 to 12 | 0.4, 33, 4.2 | 5 degrees sideways, 4 up and down, 2.4 s |
| tail, middle strand | `armorHead` 13 to 15 | 0.1, 32.6, 3.8 | 7 degrees, 1.9 s, half a beat later |
| tail, short green strand | `armorHead` 16 to 17 | 0, 31.8, 4.6 | 4 degrees, 1.6 s |
| scarf, long and short tail | `armorBody` 1 to 3 and 4 to 5 | 2.6, 22.6, 3 and -0.6, 22, 3.2 | 8 and 11 degrees, 1.6 s and 2.1 s |

The coat tails, back panel and skirt plates sit on the legs and move with them.

## 3. The three main effects

The family is the **wind blade**: one solid with a four-sided, sharp-edged section (`effects/wind.py`, `sweep`), in five steps of his green, one near-white and his gold. New in this version: leaves and feathers with a midrib and a bent, folded shape (`frond`), and his own spear, built from the measures of the reworked mesh (`sigh`).

The kit has no separate ultimate. Tempest Impale is the unique's strongest active and stands in for it.

| | Tempest Impale | Cavalry Charge | Gale Spiral |
|---|---|---|---|
| Main shape | Zephyr's Sigh, seven blocks tall, nailed into the ground | a horse of wind blocks, his spear couched | the spear's leaf blade as a drill head with a double helix wound round it |
| Gather | 0 to 11: he draws back and hurls the spear (his hand is empty from tick 5 to 42); a tilted funnel of cloud opens; twelve leaves stand on the real radius (4.5) | 0 to 9: the blocks fly together from behind and lift him | 0 to 9: he thrusts, the helix winds round the real spear, the edges of the lane show |
| Act | 11 to 31: the giant spear falls out of the eye, lands at 17 with its blade in the ground, turf slabs tilt up, cracks run out, the leaves are pressed flat | 9 to 23: gallop; mane and tail whip; four thin edges leave the spear point | 9 to 25: bores 14 blocks, as wide as the lane (1.6 each side), a gold collar turns the other way, leaves are torn off both edges |
| Its own ending | white quilled feathers rise and rock | the blocks thin out into mane ribbons; four gold hoofs drop and bounce | the helix opens into two long curled shavings |
| Peak quads, every tick, 8 directions | **295** | **261** | **266** |
| Halos (in the peak) | 2 | 3 | 2 |

All three need the **signature** budget (300). Four of him casting at once: about 1,200 quads, 4,800 vertices. Nothing spawns particles.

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
2. **Look.** Add the skin, `gacha_parts/` (geo, texture, glow mask) and `gacha_armour/` under new names; keep the old files behind a client setting. The bones used are ones the loader reads. The id is already in `IDS` and `SLIM`. `GachaBodyPartsFilesTest` allows 24 cubes in a parts file; this one has 26, so raise that limit to the SSR budget.
3. **To write in Java:** glow pass for the parts, sway for the groups in section 2 (they need bones of their own), and levels of detail through `PlayerLod`.
4. **Weapon.** Add `gale_lancer` to `holdsOwnWeapon` and give `ZEPHYRS_SIGH` in `holdGachaWeapon`. Engravings and the Better Combat file exist already. The hold in the pictures is calculated from the item's display values; check it in the game all the same.
5. **Effect shapes.** Append `face` with the unlit switch, `gem`, `sweep` and `frond` to `OrderMesh`; append one shape at the end of `VfxShape`, ability in the seed; one layer with `vertexBudget` 1200. Leave out blades shorter than 0.05.
6. **Timing.** `KitEngine` deals the damage in the same tick it sends the effect. To make the gather a real warning, the hits must wait: 17 ticks for Tempest Impale, 9 for the start of the other two. That changes the fight, so it is the owner's decision. Without it the gather must be cut to 2 or 3 ticks.
7. **Length and place.** The engine sends LINE and DASH effects for 14 ticks and BURST for 30; these run 46, 34 and 36. Cavalry Charge must use `fxFollowing`, because it rides with him, and needs the riding pose. Turn by `inst.followYaw`.
8. **Poses that need client code.** Cavalry Charge draws his body 0.66 blocks higher (only the picture; the hit box stays). Gale Spiral turns the spear in his fist (up to about 50 degrees from the normal hold) so it points down the lane. Tempest Impale hides the spear in his hand for 37 ticks. Without these the effects still work, but the pose does not match the pictures. Turf slabs and cracks are drawn by the effect; no block in the world changes.
9. **Also:** old effects behind a setting, quad-count test, file tests, self-test, an admin way to trigger each effect, a picture from the CI game client.

## 6. Checklist, honestly

- **Look, met by my own eye (the owner decides):** outline, hair in cubes, face, colours, glow, today's parts kept, the hold of the spear.
- **Look, met with a remark:** the 45 degree swing. No hair, scarf or feather goes through the body or the spear shaft. The coat tails belong to the legs, so with one leg back that half lifts with it and the green panel opens in the middle. When the right arm swings back 45 degrees, the spear point dips below the ground, as any weapon of this length held at the game's angle does.
- **Look, open:** movement is only described. From straight ahead the shoulder wing is seen edge-on and looks small. From his right it still overlaps the short scarf tail.
- **Effects, met:** solids, at least four layers and three speeds, readable in daylight, all under 300 quads, three different endings, his own spear in all three.
- **Effects, open:** the timing (section 5, point 6) and the poses (section 5, point 8). For about 8 ticks at the end of Cavalry Charge ribbons cross his body.
- **Not seen in a game**, not tested with shaders, fog, first person or several players.

## 7. What made it (rules 14 and 15)

- Skin, hair, scarf, coat, feathers, armour: **script-made (fallback)** with `skin_kit.py` (`source/build_look.py`). Not Blender, not Blockbench, no `.bbmodel`. Neither app is available in this session.
- Spear: from the weapon rework, geometry scripted in Blender's Python module, skin painted by script. I did not change it.
- Effects: Python shapes for the preview, to be rewritten as Java shapes. The big spear in them is a simpler copy with the same measures, not the mesh itself.
- Pictures: offline renders.
- Rebuild: `python3 -B source/build_look.py`, then `python3 -B source/sheets.py look` (also `details`, `swing`, `before`, `both`, `effect_gale_spiral`, `effect_cavalry_charge`, `effect_tempest_impale`).

**New:** hair, scarf, feathers, coat tails, three effects. **Replaced if approved:** skin and armour piece (old ones stay behind a setting), iron sword, three stock effects. **Kept:** slim arms, green eyes, colours, gem shoulders, skirt fan, back panel, gauntlets, chest gem, sash, kit numbers.

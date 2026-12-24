# Rimefang Dagger and Starless Orrery, remade (PREVIEW, nothing is in the mod)

Look at: `rimefang_before_after.png`, `rimefang_in_hand_before_after.png`, `orrery_before_after.png`, `orrery_in_hand_before_after.png`.
These are offline Blender renders that follow the renderer's rules (cutout, additive glow, vanilla shading formula, vanilla hand transforms and our grip placement). They are **not** in-game screenshots.

## Design
**Rimefang Dagger** (Winterfang, one in each hand). A single-edged ice fang: pure white only on the honed edge, a dark spine, one thin mid-cyan frost vein. Two flared ice barbs at the blade root, five spine crystals that step down in size. The guard is a modelled white wolf head on both faces (ice-blue eyes, brow, snout stepped forward, cheeks) with two slim pointed ears, over a slim steel crossbar. Blue grip with two thin steel rings; a clawed ice pommel.

**Starless Orrery** (Sovereign of Hollow Stars). A thin navy rod with star specks, a gold thread, a violet wrap with its three gold bands, a gold foot spike. The head: a black star that is a real hole with a bright four-point star hanging in it, a slim violet crystal ring with a gold rim round it, four violet thorns at its foot, all in a gold crescent cradle. The cradle stands at 45 degrees like the shipped claws, so no gold crosses the star from the front or the side. Five gold stars circle wide, clear of the crescent.

## Grip: the same place as the shipped weapons
| | shipped | remade |
|---|---|---|
| Orrery, fist above the foot | 0.228 | 0.228 |
| Orrery, dark star above the foot | 1.681 | 1.681 |
| Dagger, fist above the pommel end | 0.096 | 0.096 |
| Dagger, whole length | 0.800 | 0.800 |

(Item units, before the hand scale.) `render.py` prints the fist's place in the world for every held view: shipped and remade are equal to 4 decimals. See the "close: the fist on the grip" views, same camera for both rows. No third-person entry changes.

## Questions for the owner
1. **Staff in first person.** With the shipped entry the head is off the screen. The preview changes only the tilt (25 to 60 degrees); scale, translation and grip stay. The game hangs the hand point on the tilt, so the fist, which is outside the picture in both versions, lands about 0.15 block nearer the eye. OK, or keep the shipped entry with the head off the screen?
2. **Dagger blade shape.** The shipped blade is symmetrical and double-edged; the remake is a curved, single-edged fang. OK, or back to double-edged?

## Left out (for the owner to decide)
| Shipped part | Now | Why |
|---|---|---|
| Dagger: symmetrical double-edged blade | single-edged fang | the fang idea; question 2 |
| Dagger: wide white bar down the blade | thin mid-cyan vein | it competed with the white edge |
| Dagger: square ice block pommel with a white stud | clawed ice heart, same colours | a square block and the claws do not fit together |
| Dagger: thick grip | slim grip, same blue | slimmer in the hand |
| Orrery: thick doughnut ring facing front | slim ring, turned 45 degrees with the cradle | facing front, it is a bar across the star from the side |
| Orrery: four equal claws | two long horns (crescent) and two short ones | long horns on all four would cross the star |
| Orrery: long gold collar under the head; bell and pendant at the foot | shorter flared collar; one foot spike | slimmer rod |

Everything else of the shipped versions is there. Dropped from the first preview only (never shipped): the hairline orbit band with beads, the light disc, the two side barbs on the crescent.

## Glow and aura (data only, no Java change)
| Part | How |
|---|---|
| Edge, vein, eyes, gems, star specks, ring, thorns | additive glow quads on the body, from the `_glow` skin |
| Rim of light (blade, black star, upper shaft) | inside-out shells: 2 thin ones on the blade that run to a point just past the real tip, 2 on the shaft, 3 on the star (violet, not white) |
| Black star | only the far inside of the ball is drawn (the body type culls back faces), so the four-point star in its middle shows from every side |
| Soft air glow | crossed pixel cards: 2 on the dagger, 3 round the staff head, clear in the middle so the star stays black |
| Movement | one `orbit` group each: 5 ice shards round the blade point (1.6 deg/tick); 5 gold stars with short, dim tails (2.2) |
| Pulse | the `glow` line: dagger 0.72 to 1.0, staff 0.75 to 1.0 |

Orbiting shards and stars still pass in front of the blade or the black star for a moment on each turn, as the shipped stars do.
The glow skin is black where it is clear, so the additive pass cannot show a square. With `vfx.safeBlend` on, that render type does not cull: the shells then also tint the weapon itself. That case was not rendered.

## Budget (one weapon, one frame)
| | before, drawn | after: body / glow / orbit | after, drawn |
|---|---|---|---|
| Rimefang Dagger | 412 | 355 / 167 / 40 | 602 (a pair: 1204) |
| Starless Orrery | 1264 | 657 / 488 / 140 | 1425 |

Orbit quads are drawn twice (body and glow). `build.py` stops above 1500. No particles, entities, packets or server work. Like the shipped versions, these meshes have no far-away low-detail copy; on low effect quality the orbit glow is skipped. Skins are 256 x 256, a few KB each.

## What was made how (rules 14, 15)
- Models: built in Blender 5.3.1 **by a script** (`build.py`, through Blender's Python API). Nobody modelled them by hand in the Blender window. Sources: `source/*.blend`, `source/*.glb`.
- Skins and glow maps: painted by the same script (numpy), not in an image editor.
- Blockbench: not used.

## Port steps, after the owner's yes
1. Keep the old look behind a setting: copy the old meshes and skins to a `classic_...` folder, as `WeaponRenderer` already does for the restyled weapons.
2. Copy `export/weapon_meshes/*.txt` and `export/textures/*.png` over the shipped ones (`weapon_meshes/`, `textures/entity/weapon/`).
3. Dagger: the game reads `weapon_meshes_sz/rimefang_dagger.txt` first, so regenerate it with `tools/relics/weapon_sizes.py`, or the old dagger stays visible. Measured with that tool: first-person blade width 0.100 block, and `WeaponSizesTest` asks 0.115, so the tool will widen the blade by about 15 percent. Look at the regenerated copy and show the owner if it reads heavier. Third-person length 0.68 (allowed 0.55 to 0.76).
4. Staff: only if the owner says yes to question 1, take the two `firstperson_*` entries from `export/models/item/starless_orrery.json`.
5. New 16 x 16 inventory icons to match (not made here).
6. Refresh the grip golden file, run the mesh, grip, size and source-scan tests, then look at both in a game: first person, third person, dual wield, Better Combat swings, low effect quality and `vfx.safeBlend`.

Engravings, stats, recipes and Better Combat files stay as they are.

## Rebuild
`python build.py`, then `RENDER_TMP=<scratch dir> python render.py` (Python 3.13 with `bpy==5.3.1`, numpy, pillow).

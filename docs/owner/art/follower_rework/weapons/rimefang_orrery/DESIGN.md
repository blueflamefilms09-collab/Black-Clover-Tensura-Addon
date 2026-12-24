# Rimefang Dagger and Starless Orrery, remade (PREVIEW, nothing is in the mod)

Look at: `rimefang_before_after.png`, `rimefang_in_hand_before_after.png`, `orrery_before_after.png`, `orrery_in_hand_before_after.png`.
These are offline Blender renders that follow the renderer's rules (cutout, additive glow, vanilla shading formula, vanilla hand transforms and our grip placement). They are **not** in-game screenshots.

## Design
**Rimefang Dagger** (Winterfang, one in each hand). A single-edged ice fang with a bellied, honed edge and a dark spine; one frost vein glows beside the ridge. Rime crystals grow from the spine. The guard is a white wolf mask whose ears are the quillons, with lit eyes and a raised muzzle on both sides. Blue wrapped grip; four steel claws hold a heart of ice as the pommel.

**Starless Orrery** (Sovereign of Hollow Stars). A thin navy rod with lit star specks, a gold thread, a violet wrap and a gold foot spike. The head is a gold crescent moon (two long horns, two short ones across) holding a black star with a bright eclipse rim, so the orb is the first thing seen. Round it turn a tipped violet ring with gold beads and a light disc, and five gold stars with comet tails.

## Glow and aura (data only, no Java change)
| Part | How |
|---|---|
| Edges, vein, eyes, gems, star specks | additive glow quads on the body, from the `_glow` skin |
| Rim of light (blade, orb, upper shaft) | inside-out shells, 2 on the blade and shaft, 3 on the orb. Back faces are culled, so the weapon hides the shell and only a stepped rim shows, from every angle |
| Soft air glow | crossed pixel cards: 2 on the dagger, 3 round the staff head |
| Movement | `orbit` groups: 5 ice shards (1.6 deg/tick); ring and disc (-1.2), stars and tails (2.2), each about its own axle |
| Pulse | the `glow` line: dagger 0.72 to 1.0, staff 0.75 to 1.0 |

The glow skin is black where it is clear, so the additive pass cannot show a square. With `vfx.safeBlend` on, that render type does not cull: the shells then also tint the weapon itself. That case was not rendered.

## Budget (one weapon, one frame)
| | before, drawn | after: body / glow / orbit | after, drawn |
|---|---|---|---|
| Rimefang Dagger | 350 | 273 / 149 / 40 | 502 (a pair: 1004) |
| Starless Orrery | 1264 | 465 / 368 / 270 | 1373 |

Orbit quads are drawn twice (body and glow). `build.py` stops above 1500. No particles, entities, packets or server work. Like the shipped versions, these meshes have no far-away low-detail copy; on low effect quality the orbit glow is skipped. Skins are 256 x 256, a few KB each.

## What was made how (rules 14, 15)
- Models: built in Blender 5.3.1 **by a script** (`build.py`, through Blender's Python API). Nobody modelled them by hand in the Blender window. Sources: `source/*.blend`, `source/*.glb`.
- Skins and glow maps: painted by the same script (numpy), not in an image editor.
- Blockbench: not used.

## Port steps, after the owner's yes
1. Keep the old look behind a setting: copy the old meshes and skins to a `classic_...` folder, as `WeaponRenderer` already does for the restyled weapons.
2. Copy `export/weapon_meshes/*.txt` and `export/textures/*.png` over the shipped ones (`weapon_meshes/`, `textures/entity/weapon/`).
3. Dagger: the game reads `weapon_meshes_sz/rimefang_dagger.txt` first, so regenerate it with `tools/relics/weapon_sizes.py`, or the old dagger stays visible. Measured now: first-person blade width 0.113 block (the test asks 0.115), third-person length 0.755 (limit 0.76), so check the regenerated copy by eye and with `WeaponSizesTest`.
4. Staff: take the two `firstperson_*` entries from `export/models/item/starless_orrery.json`. With the shipped entries the head is off the screen. The third-person entries are unchanged; the staff is now held at its wrap (`gripxyz`) instead of near the foot.
5. New 16 x 16 inventory icons to match (not made here).
6. Refresh the grip golden file, run the mesh, grip, size and source-scan tests, then look at both in a game: first person, third person, dual wield, Better Combat swings, low effect quality and `vfx.safeBlend`.

Engravings, stats, recipes and Better Combat files stay as they are.

## Rebuild
`python build.py`, then `RENDER_TMP=<scratch dir> python render.py` (Python 3.13 with `bpy==5.3.1`, numpy, pillow).

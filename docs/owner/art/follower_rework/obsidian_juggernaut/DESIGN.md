# Obsidian Juggernaut (SSSR tank): look and giant fist, proposal

**Preview only. Nothing here is in the mod.** All pictures are offline renders made with `_tool/preview.py`, not pictures from the game.
Pictures: `look_before_after.png`, `look_details.png`, `weapon.png`.

## What comes from the card
A body of black volcanic glass in big flat slabs; the head low between raised shoulders; a V of fire for eyes under a heavy brow; a wall of tall crystals on the back that glow dark red where they grow out of the body; lava in the cracks; a gold band round the body, one round the great arm and one on the other wrist, each with a piece of broken chain; one giant fist of glass blocks with fire between the fingers.
**Left out on purpose: the card's two horns.** At most three of all followers may wear horns; here two shards of broken glass lie back from the temples instead.
My own: the glowing heart between the chest slabs (SSSR), the splinters hanging behind the legs, the crystals bigger on the side of the great fist.

## Theirs alone
Only their right arm is a giant fist, one block wide; the left hand is of normal size. Nobody else is black glass with lava, and the Titan of Ash stays grey without any lava.

## Colours
Black glass 110c14 to 8d7787, lava c23a10 to fff0a6, fire behind glass 2a0a12 to c8421a (does not shine), gold 54280e to ffe394.

## Numbers and tools
| Part | Size | Made with |
|---|---|---|
| Skin 64 x 64 on the guide's "folgen" head, face repainted | 0 FAIL in `skin_check.py` with `--geo` | script (`skin_kit.py`) |
| Skull, temple shards, back, chest, crystals, splinters | 46 cubes | script |
| Gold bands, chains, shoulders, left hand, legs | 28 cubes; **74 together** (75 allowed) | script |
| Glow masks | just under 5 % of the texels of the pieces | script |
| The Kilnfist, 1.4 blocks from elbow to knuckles | 999 quads (1500 allowed) | geometry scripted in Blender's Python module, `.blend` kept; pixels by script |

The script-made parts are the fallback of rule 15: neither the Blender nor the Blockbench window was used.

## In the hand
Nothing is gripped: the fist is the hand. The forearm runs through the gold band into it. `source/after.json` has the form of `hollow_star`; the mod's baker was tried on it with the lines of `source/groups.txt` (output to a temporary folder) and read everything: six moving groups (three sets of crystals, the splinters, two chains) and the fist.

## Honest weak points
- The hunch comes from the raised back and shoulders and the low head. The player body itself cannot bend here; the idle stance has to do the rest.
- The fist is as wide as the body. From the front it covers part of their right leg, and from their right side it hides both legs. The arm must stay at least 18 degrees out.
- At a full 45 degree stride the thigh and knee slabs come very close to the front of the body band.
- The chain on the great fist is part of the mesh and does not swing. The other two do.
- The crystals are stepped blocks with a cube on its corner as the point, so close up the steps can be seen.
- When the left arm is lifted high, its chain hangs about 17 degrees off straight, because it was set to hang straight at rest.
- Not seen moving, and not seen in the game.

## Art director's pass
Horns replaced by temple shards. The tallest crystal stands over the great fist and no longer straight behind the head, and the crystals end in thinner points. Knee panes shortened under the band. The lava cracks on the back run as one branch, because the old ones read as a frowning face.

Rebuild: `python3 -B source/build_look.py`, `<python with bpy> -B weapon/make_fist.py`, `python3 -B source/sheets.py`.

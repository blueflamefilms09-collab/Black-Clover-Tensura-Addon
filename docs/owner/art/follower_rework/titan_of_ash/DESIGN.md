# Titan of Ash (`titan_of_ash`, UR, tank): look and shield

**Preview only, nothing here is in the mod.** Every picture is an offline render, never a picture from the game.

| File | Shows |
|---|---|
| `look_before_after.png` | today's shared UR tank skin above, the proposal below, same camera and scale |
| `look_details.png` | face, crown and smoke, open hand, back, the fist on the grip, skirt, arms and legs at 45 degrees |
| `weapon/weapon.png` | the Ashen Keep from three sides and on the arm |

## From the card
- **Statue of cracked stone:** pale stone face with a heavy brow, straight nose, closed mouth and small lit eyes deep in dark sockets.
- **Ash smoke** that never stops rising out of the head, dark, with pale light between the puffs. It is their outline: nobody else has it.
- **The great open hand** held up to the enemy, light in the cracks of the palm.
- Stone plates with thin bronze edges on chest, shoulders and thighs; two sun wheel brooches; the torn faded red cloth under the right one; the war skirt with bronze tips; a belt across the chest.
- **The bronze drum shield** with riveted bands and the long black crack.

**From the roster, not on the card:** the crown of broken rock slabs, and the drum built as a real tower keep (gate with portcullis, arrow slits, merlons, one of them broken off where the crack begins).
**Corrected or left out:** the first reading named a beard; the card shows none, so there is none. The card's clapper inside the drum is left out: it would hang behind the arm as a bit nobody can name.

**Colours:** ash and stone greys about 65 %, pale bronze about 25 %, faded red and pale gold light the rest. No lava, that belongs to the Obsidian Juggernaut.

## Numbers

| | Value | Limit |
|---|---|---|
| Cubes on the skin | 82 (head 36, body and limbs 46) | 85 |
| Shield | 1077 quads | 1500 |
| Shield size | 23 pixels high (1.45 blocks), 17 wide | |
| `skin_check.py`, skin and both pieces | 0 FAIL | 0 FAIL |
| Glow on the pieces | 0.6 % of the texels | 5 % |

**Moving groups** (12 groups in 5 kinds, ready line in `source/groups.txt`): smoke in three lengths, each later and wider than the one below; stone locks; red sash; middle tongue of the skirt; robe in three folds, the crumbling lower lengths a little later. I ran the mod's baker on this folder in memory, writing to a temporary folder: it reads everything without special code.

## Made with
- **Shield: made in Blender by script** (`bpy` 5.3.1, no hand modelling in the window): `weapon/make_keep.py`, `weapon/ashen_keep.blend`. Its pixels are painted by script with the weapon lane's kit.
- **Skin, face, crown, smoke, armour, robe, hand: script-made (fallback)** with `npc_skin_guide/tools/skin_kit.py`, fixed head `folgen` as the base, its face repainted as stone. Not Blender, not Blockbench.

Rebuild: `<python with bpy> weapon/make_keep.py` (also writes the place in the fist into `source/after.json`), `python3 -B source/build_look.py`, `python3 -B source/sheet.py pair | details | weapon`.

## Honest weak points
1. **The smoke reaches 22 pixels (1.4 blocks) over the head** and goes through low ceilings. It is solid cubes, so close up it reads as blocks of ash, not as thin smoke.
2. **The open hand is built for the lifted arm** (60 degrees forward, 30 out). When a move lowers that arm, the hand lies flat, palm down.
3. **From their front right the hand hides part of the chest**, and from the front the keep hides the left leg. The face stays free from the front and both three-quarter views; with the shield arm swung 45 degrees forward it covers the mouth.
4. **"Towering" is only shape:** broad stone, crown and smoke. The body is the normal player size, because the baker has no scale.
5. The shield texture has 2 texels a mesh unit (about 2.3 a body pixel), finer than the skin, like the other follower weapons.
6. Clipping was judged by eye in still pictures, not measured. No motion was looked at, nothing was tested in the game.

# Titan of Ash (`titan_of_ash`, UR, tank): look and shield

**Preview only, nothing here is in the mod.** Every picture is an offline render, never a picture from the game.

| File | Shows |
|---|---|
| `look_before_after.png` | today's shared UR tank skin above, the proposal below, same camera and scale |
| `look_details.png` | face, beard and crown, open hand, back, the fist on the grip, skirt, arms and legs at 45 degrees |
| `weapon/weapon.png` | the Ashen Keep from three sides and on the arm |

## From the card
- **Statue of cracked stone:** the head of an old temple statue: heavy brow, straight nose, small lit eyes deep in dark sockets, carved locks of hair.
- **Ash:** grey, crumbling hems of the robe and broken tips of beard and hair. The smoke over the head on the card is left out (see below).
- **The great open hand** held up to the enemy, light in the cracks of the palm.
- Stone plates with thin bronze edges on chest, shoulders and thighs; two sun wheel brooches; the torn faded red cloth under the right one; the war skirt with bronze tips; a belt across the chest.
- **The bronze drum shield** with riveted bands and the long black crack.

**From the brief and the roster, not on the card:** the stone beard and moustache (the card's chin is bare rock); the upright crown of broken rock slabs on a bronze-bound hoop, pale light in its cracks; the drum built as a real tower keep (gate with portcullis, arrow slits, merlons, one of them broken off where the crack begins).
**Left out:** the smoke cloud. In cubes it was a tall leaning chimney that hid who this is; the crown and the face carry the outline now. The card's clapper inside the drum is left out too: it would hang behind the arm as a bit nobody can name.
**Not to be mixed up with:** the Granite Warden (broad dwarf, braided beard, round lion shield) and the Last Bulwark (knight in silver and gold, flat tower shield).

**Colours:** ash and stone greys about 65 %, pale bronze about 25 %, faded red and pale gold light the rest. No lava, that belongs to the Obsidian Juggernaut.

## Numbers

| | Value | Limit |
|---|---|---|
| Cubes on the skin | 83 (head 37, body and limbs 46) | 85 |
| Shield | 1077 quads | 1500 |
| Shield size | 23 pixels high (1.45 blocks), 17 wide | |
| `skin_check.py`, skin and both pieces | 0 FAIL | 0 FAIL |
| Glow on the pieces | 0.3 % of the texels | 5 % |

**Moving groups** (9 groups in 4 kinds, ready line in `source/groups.txt`): the three locks on the neck, the red sash, the middle tongue of the skirt, the robe in three folds whose crumbling lower lengths follow a little later. Face, beard and crown are stone and stay still. A try-out with the mod's own baker, written to a temporary folder, went through without special code.

## Made with
- **Shield: made in Blender by script** (`bpy` 5.3.1, no hand modelling in the window): `weapon/make_keep.py`, `weapon/ashen_keep.blend`. Its pixels are painted by script with the weapon lane's kit.
- **Skin, face, beard, crown, armour, robe, hand: script-made (fallback)** with `npc_skin_guide/tools/skin_kit.py`, fixed head `folgen` as the base, its face repainted as stone. Not Blender, not Blockbench.

Rebuild: `<python with bpy> weapon/make_keep.py` (also writes the place in the fist into `source/after.json`), `python3 -B source/build_look.py`, `python3 -B source/sheet.py pair | details | weapon`.

## Honest weak points
1. **Face, beard and chest are all grey stone.** In dim light they run together; the lit eyes, the bronze and the red sash have to carry it.
2. **The open hand is built for the lifted arm** (58 degrees forward, 44 out). When a move lowers that arm, the hand lies flat, palm down.
3. **The keep hides much of them:** from the front their left side, from their front left everything below the moustache. With the shield arm swung 45 degrees forward it covers the lower face.
4. **"Towering" is only shape:** broad stone and a crown that reaches 13 pixels (0.8 blocks) over the head. The body is the normal player size, because the baker has no scale.
5. The shield texture has 2 texels a mesh unit (about 2.3 a body pixel), finer than the skin, like the other follower weapons.
6. Clipping was judged by eye in still pictures, not measured. No motion was looked at, nothing was tested in the game.

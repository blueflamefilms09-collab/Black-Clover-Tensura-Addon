# Thornbow Scout (SR, archer): new look and bow. PREVIEW, not in the mod

All pictures here are offline renders, not pictures from the game.

**From the card:** messy copper ponytail with a dark tie, long elf ears, freckles, red eyes with a dark drawn-out lash; a sprig of red berries and leaves over the right ear; red-brown laced jerkin with two straps and silver buckles, linen sleeves, laced bracers and fingerless gloves; blue-grey cloak with silver leaves; light blue fringed scarf across the chest, held by a silver star brooch; big belt buckle, pouch, quiver low on the back; the bramble branch bow with thorns, rust leaves, white wild roses and an ice-blue string.
**Not on the card, so invented:** back, legs and boots. The card shows roses and leaves on the bow, no hood on the head: the hood lies behind the neck.

**Theirs alone:** elf ears, short three-lock ponytail, cloak that is longer on the left shoulder, a bow that is a living branch.

**Colours:** leather `#552a28 #7a3f36 #985645`, cloak `#29343f #394853 #4c5e69`, hair `#6a2423 #94392c #b8543a #de8256`, scarf `#456aa6 #6190c8 #89b4e0`, silver `#8a98a6`. Light only in the heart of the brooch (2 pixels), the bowstring and the arrow head.

| Part | Count | Made with |
|---|---|---|
| Skin 64x64, slim arms, fixed head "noelle" repainted | - | script-made (skin_kit.py) |
| Hair, ears, berries (`_parts`) | 24 cubes | script-made (fallback, not Blockbench) |
| Cloak, scarf, leather, quiver, boots (`_armour`) | 31 cubes | script-made (fallback, not Blockbench) |
| Bow "Briarheart", 1.65 blocks | 1089 quads strung, 1257 drawn | modelled in real Blender (bpy 5.3.1) by script, colours painted by script |

55 cubes of 55. `skin_check.py --geo`: 0 FAIL, 0 warnings for both pieces. The mod's baker read `after.json` and `groups.txt` in a try-out written to a temporary folder: 19 groups, no error.

**Bow stages:** `briarheart.txt` strung, `_nock` arrow on the string, `_pull1` to `_pull3`; `_full` is the same as `_pull3` and is the name the baker asks for. The grip's middle is the middle of the fist and the line of the arrow.

**Moving groups:** `source/groups.txt` (ponytail in two parts, side locks, three cloak lengths, quiver, scarf in two parts, chest drape, skirt) and the idle stance.

**Honest weak points**
- From the front the fringe cuts the outer ends of the brows, and the jerkin's lacing is mostly behind scarf and brooch.
- The berries are one cube with lit and dark pixels: up close it still looks a little like a red chequer.
- In the rest pose the upper bow tip ends right beside their right cheek; the eyes are free.
- With an arm swung back 45 degrees the bow turns with the fist and lies flat; the poses for the game must keep it upright.
- Motion, sound and the real grip in the game were not seen.

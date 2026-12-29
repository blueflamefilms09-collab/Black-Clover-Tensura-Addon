# Sunpetal Cleric (SSR, healer): new look, preview only

Nothing here is in the mod. All pictures are offline renders of `_tool/preview.py`, not pictures from the game.

**From the card:** deep brown skin and an open laugh, amber eyes; very big, long dark curls; the fan of sunflower petals behind the head with sunflowers in front of it, loose sunflowers in the curls; cream robe with gold sunflower embroidery, plum wrap with a big sunflower and a tassel, plum shawl over the left shoulder, wide sleeves; gold sunflower staff with a glowing heart and a vine; round white jug that pours golden water.
**Changed on purpose:** the bodice is closed up to a high gold collar. The skirt hangs in petals, plum and cream in turn.

**Theirs alone (ROSTER):** big curls under a petal fan, petal skirt / cream, sun yellow, plum / sunflower staff and pouring jug.

| Colours | |
|---|---|
| Cream | `#f0dcc8` `#fff6e2` |
| Plum | `#5a2041` `#742c50` `#8c3a5a` |
| Sun yellow and gold | `#c4661a` `#e88e1e` `#f9b42a` `#ffc93e` `#ffdc74`, gold `#e0a336` |
| Hair | `#40252c` `#543134` `#6b403c` `#925f4c` |
| Light | amber `#ffd25a` to `#fffbe0`: flower hearts, collar stone, staff heart, water |

| Part | Count | Tool |
|---|---|---|
| Skin 64 x 64, slim arms | 31 colours, `skin_check.py` 0 FAIL | script-made (`skin_kit.py`, fixed head "shizu", face painted over it) |
| Hair, wreath | 45 cubes | script-made (fallback), not Blockbench |
| Dress, shawl, sleeves, tassel | 19 cubes, together 64 of 65 | script-made (fallback) |
| Sunflower staff, 2.35 blocks | 1001 quads | modelled in the Blender 5.3 Python module, colours by script |
| Sun jug with water | 494 quads, together 1495 of 1500 | the same |

**Moving:** 11 groups in `source/groups.txt` (side locks, curls, petal fan, tassel, four skirt groups, sleeves). Tried with the mod's baker into a temporary folder: 64 cubes, 1681 solid quads, no error. The movement itself has not been seen.

**Weak points, honestly**
- 64 cubes is over the 45 that STANDARD.md proposes for SSR (the job allowed 65).
- Curls made of boxes read as big wavy locks, not as round ringlets. Dark gaps are visible under the hair from the side.
- The staff's flower and the petal fan overlap from the three-quarter view on their right; both are yellow.
- If the right arm swings back 45 degrees the staff's flower meets the leg. The swing for this follower is set to a fifth because of that.
- The water stream is a fixed shape: it does not flow, and it tilts with the jug when the arm is lifted.
- The sun earrings and forehead chain of the card are left out or only hinted at; the curls would cover them.

Rebuild: `python3 -B source/build_look.py`, `<python with bpy> -B weapon/make_weapons.py`, `python3 -B source/sheets.py`.

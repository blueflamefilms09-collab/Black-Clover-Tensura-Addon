# Dragonbane Templar (UR, warrior): new look, preview only

Nothing here is in the mod. All pictures are offline renders, not pictures from the game.

**From the card:** the weathered, scarred face with silver hair and a short white beard; the helm made of a dragon's skull with torn green wing fins; the head of a green dragon as the right shoulder, fangs over the arm; the round gold clasp; white plate with gold rims and old cracks; the gold star of the order; two brown belts; white tabard with a dark green cross; torn dark green cloak; the scaled greatsword with fangs along both edges and a horned gold guard.
**Added:** the row of back spines on the cloak and the amber dragon eye in the guard. **Changed:** plate greaves and closed gauntlets, since the card hides them. **Left out:** the gold chain and the second clasp (they cluttered the chest at this pixel size).

**Theirs alone:** two torn wing fins on a skull helm with the face free, a beast's head on one shoulder only, a spined back, and a saw-toothed scaled blade.

**Colours:** white-gold plate leads, dark green second, bone, gold and brown leather as accents (by eye, not measured). Light only in the beast's eye, the star, the buckle and the eye of the sword.

| Part | Count | Tool |
|---|---|---|
| Skin 64 x 64, head `folgen` | skin_check 0 FAIL | script-made, `skin_kit.py` |
| Hair, beard, helm, beast, cloak | 53 cubes | script-made (fallback, not Blockbench) |
| Armour, belts, tabard | 32 cubes | script-made (fallback, not Blockbench) |
| Sword "Wyrmspine", 2.6 blocks | 976 quads (limit 1500) | made in Blender 5.3 by script (`bpy`), `.blend` kept; its texture is painted by the same script |

Together 85 cubes (limit 85). Rebuild: `weapon/make_sword.py` (Blender Python), then `source/build_look.py`, `weapon/sheet.py`, `source/sheets.py`.

**Movement** (`source/groups.txt`): cloak in two lengths, the two helm fins, hair, beard, tabard, belt end. The line was tried in the mod's baker in a temporary folder and bakes without an error; the movement itself has not been seen.

**Review round:** the helm fins were cut to about two thirds in each direction, with green skin between the bones, because they read as wings; the cloak has larger overlapping scales; a fifth view shows the sword from its edge.

**Weak points**
- With a leg swung back a full 45 degrees the boot comes through the still cloak. The group lifts the cloak with the stride, but that must be checked in the game.
- The guard and blade cover part of the shoulder beast from exactly the front; it shows best from their right side and from a three-quarter view.
- The beast sits on the arm, so it turns with the arm in big swings.
- The sword is finer in its pixels than the body, like the other finished weapons.
- It sits exactly at the cube limit; anything more must replace something.

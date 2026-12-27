# Emberwing Knight (SSR, warrior): new look, PREVIEW

Nothing here is in the mod. All pictures are offline renders, not pictures from the game.

**From the card:** short white curls that fall to their left, brown skin, orange eyes, one small gold wing over the right ear, black-violet plate with thin gold edges, orange torn scarf held by two gold brooches and a cord, red sash, belt with a square buckle, layered hip plates, wings of flame feathers, a sword of fire with a dark horned guard and an ember stone.
**Changed on purpose:** the thighs that are bare on the card are covered with black cloth and plate. The swirl of fire round the body belongs to the effects and is left out. The ember cracks are one crack under the stone on the chest, because the card shows gold lines, not cracks.
**Theirs alone (ROSTER.md):** the wings are living flame: pale at the root, red below, charred at the end with a glowing burnt edge, and they hang down in a fan. No helm.

**Colours:** black-violet `#2c2238`, fire `#8c1a1e #c9301c #f0601e #ff9428 #ffc648`, scarf `#de561e`, gold `#f0b04c`, hair `#f5f1fa`, skin `#b9754d`.

| Part | Numbers | Made with |
|---|---|---|
| Skin 64 x 64, slim arms | 32 colours, head template "folgen" | script (`skin_kit.py`) |
| Hair, ear wing, eye light, wings (`_parts`) | 41 cubes | script-made (fallback), not Blockbench, not Blender |
| Scarf, plate, belt, sash, hip plates, boots (`_armour`) | 24 cubes | script-made (fallback) |
| Together | 65 cubes (limit 65), glow on 4.7 % of the pieces' texels | |
| Sword "Cinderflow", 2.15 blocks | 1118 quads with its glow copies (limit 1500), no loose particles | real Blender 5.3.1 as a Python module, driven by script; colours painted by script |

`skin_check.py` with `--geo`: 0 FAIL. Moving groups: `source/groups.txt` (both wings, scarf in three parts, sash, hip plates, shoulder cloth).

**Weak points, honestly**
- The feathers' side edges are closed down to the end, so from the side they are solid. From the front or back a few of these edges show as hair-thin lines below the burnt ends, and between the views as small loose flakes of ember.
- The curls are 16 turned cubes; close up they read as soft blocks more than as ringlets.
- The orange scarf end lies between orange wings, so from behind it stands out less than on the card.
- The wings are about 2.8 blocks wide and may touch walls or other followers.
- The grip is hidden inside the fist, as with every held weapon; only the pommel shows behind the hand.
- Movement has not been watched. Only the resting pose and the 45 degree swing were looked at.

Rebuild: `source/build_look.py`, `weapon/make_sword.py` (needs bpy), then `source/view.py`.

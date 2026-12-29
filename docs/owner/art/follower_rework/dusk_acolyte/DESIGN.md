# Dusk Acolyte (SR, healer): new look

**Preview only. Nothing is in the mod.** The pictures are offline renders, not pictures from the game.

A calm healer who carries the last light of the evening: a thin pale hood that falls to the calves, a long stole, and a crook with a lit crescent moon.

## From the card
- Silver, parted hair with loose locks beside the face, blue eyes with soft lashes, a small smile.
- The thin hood, held by a small circlet with one blue crystal; a flower with a crystal chain at each temple. It ends in thin, paler cloth with a stitched crescent on the back.
- The dark standing collar with a pale fold, the pointed shoulder cape, the long embroidered stole with its tassel, the crescent pendant, blue sash, clasp, pouch and wide sleeves.
- The moth of warm light over the open left hand.
- The dark crook with thorn leaves, crystals, a blue cloth, and the crescent lantern hanging in its curl.
- Changed on purpose: the card's two metal crescent points on the head are **left out**. Built in blocks they read as horns, and others already wear those. The card is mirrored, so the staff is in the right hand. Robes are paler than on the card, to stay apart from the Void Fletcher and the Sovereign of Hollow Stars.

## Colours
Pale blue-violet cloth (main), silver-white hair, dark indigo collar, cape and under-robe (second), white-lavender stole, champagne silver trim. Warm light only in the moth and the lantern. The skin uses 34 colours.

## Numbers
| Part | Size |
|---|---|
| Cubes on the skin | 55 (29 hair, hood, veil; 26 clothes and moth); 55 allowed |
| Crook "Vesperlight" | 896 quads (1500 allowed), 128 x 128 picture with glow, 2.4 blocks long |
| Glow on clothes | 66 pixels, 1.3 % |
| Moving groups | 20, in `source/groups.txt` with the idle stance |
| `skin_check.py` with both geo pieces | 0 FAIL |

## Which tool made it
- **Crook: made in Blender**, by script through the real Blender module (`weapon/make_staff.py`, `.blend` kept). Its pixels are painted by the same script. `weapon.png` is a Blender render.
- **Skin, hair, hood, clothes, moth: script-made (fallback)** with `npc_skin_guide/tools/skin_kit.py`. Not Blender, not Blockbench.

## Weak points
- The moth is about 9 pixels wide: clearly two wings from the front, a thin piece of light from the side. It is placed for the raised left arm.
- The pendant is only 3 pixels wide, and a crescent only just.
- The stole covers half of the clasp, and the fine embroidery is only simple leaves and stitches at this size.
- With both arms at 45 degrees the shoulder capes stand up like points, and the crook swings in front of the body.
- A trial run of the mod's baker into a temporary folder read everything (27 groups, 38 KB). Not seen: the motion, and the fist in the running game.

# Ironvine Duelist (`ironvine`, SR, warrior): look and sword

**Preview only. Nothing here is in the mod.** All pictures are offline renders of the shared tool, never pictures from the game.
`look_before_after.png` (today above, proposal below), `look_details.png` (face, braid, chest, fist on the grip, 45 degree steps), `weapon.png` (the sword from three sides and the guard close up).

## From the card
- **Hair:** black crown braid from ear to ear, parted fringe, a few loose strands, silver leaves pinned over both ears, one leaf earring. The long braid falls behind the left shoulder and turns from black to silver.
- **Face:** dark skin, amber eyes, dark sharp lash. Nothing covers the eyes.
- **Clothes:** steel breastplate with a vine across it, plated waist with a point, white neckcloth with a leaf pin, high dark teal collar, belt and hanging strap with buckles, thigh strap, pale trousers, dark boots with knee plates.
- **Coat:** long, dark teal, open in front, silver edges and leaf embroidery. Each side hangs on its own leg, so it does not cut through the legs in a stride.
- **Two arms, not alike:** two shoulder plates on the sword arm; on the free arm one plate and a vine winding round the sleeve. The card shows vines on the plates and the guard only; the vine on the sleeve comes from the first reading of the card.
- **The back** cannot be seen on the card. The leaf spray there is my own.

**Colours:** teal coat about 45 %, steel 30, black hair and boots 20, silver-green leaves as accent. Amber only in the eyes.

## The sword "Briar Oath"
A slender, straight, double-edged duelling sword, 1.7 blocks long. The guard is a ring of two twined iron vines with thorns round the fist, held by four stems, with a knuckle bow down to a bud pommel. Seven leaves of iron (five on guard and blade root, two lying on the blade), one thin vine climbs the lowest quarter of the blade. Dark leather grip. No particles; only the ground edges have a faint gleam.
The grip goes through the middle of the fist (`at` -5.5, 13.2, 0.2; 0.17 of the length from the pommel), ring in front of the hand, knuckle bow under the fingers.

## Numbers
| | |
|---|---|
| Cubes on top of the skin | 30 head + 25 armour and coat = **55** (limit 55; the older table in STANDARD.md says 45 for SR, this order allowed 55) |
| Sword | **855 quads** (limit 1500), 30 of them gleam |
| Glow on the body | 2 texels, the glint in the earring |
| `skin_check.py --geo` | skin and both pieces: 0 FAIL |
| Try-out with a copy of `bake_looks.py` in a temp folder | reads `after.json` and the lines of `source/groups.txt` without special code |

## Made with
| Part | Tool |
|---|---|
| Sword | **Made in Blender** (5.3 as a Python module, by script, no window; `.blend` kept). Its pixels are painted by script |
| Skin, hair, armour, coat | **Script-made (fallback)** with `skin_kit.py`; not Blender, not Blockbench |

Again: `bash source/render.sh <python with bpy> ..`

## Honest weak points
- The sword stands across the forearm, as swords do in this game. For a real thrust the clip has to turn it in the fist (`source/groups.txt` says how). Not animated or tested here.
- With the sword arm swung back its full 45 degrees the blade would touch the coat; the walk line in `groups.txt` lets that arm swing half.
- From far away the thorns and leaves of the guard melt into a rough ring.
- The silver end of the long braid shows its plait less clearly than the dark part.
- Swaying, light and distance in the real game have not been seen.
- At one pixel per unit the white neckcloth can read as a short beard from far away, and the vine on the breastplate is only a few green pixels.

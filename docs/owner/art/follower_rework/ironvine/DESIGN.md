# Ironvine Duelist (`ironvine`, SR, warrior): look and sword

**Preview only. Nothing here is in the mod.** All pictures are offline renders of the shared tool, never pictures from the game.
`look_before_after.png` (today above, proposal below), `look_details.png` (face, braid, chest, fist on the grip, 45 degree steps), `weapon.png` (the sword from three sides and the guard close up).

## From the card
- **Hair:** black crown braid from ear to ear, parted fringe, one loose strand, two silver-green leaves pinned over each ear, one leaf earring. The long braid falls behind the left shoulder and turns from black to silver.
- **Face:** dark skin, amber eyes, dark sharp lash. Nothing covers the eyes.
- **Clothes:** steel breastplate with a vine across it, plated waist with a point, short white frill with a leaf pin, high dark teal collar, belt and hanging strap with buckles, thigh strap, pale trousers, dark boots with knee plates.
- **Coat:** long, dark teal, open in front, silver edges and leaf embroidery. Each side hangs on its own leg, so it does not cut through the legs in a stride.
- **Theirs alone, the vine arm:** the free arm wears no gauntlet. A thick vine of green-bloomed iron, made of its own cubes, winds twice round it from the wrist to under the shoulder plate, with two pale leaves and two thorns. The sword arm has two shoulder plates and a gauntlet. The card shows vines on the plates and the guard only; the vine on the arm comes from the brief and the roster.
- **The back** cannot be seen on the card. The leaf spray there is my own.

**Colours:** teal coat about 45 %, steel 30, black hair and boots 20, the green vine arm and silver-green leaves as accent. Amber only in the eyes.

## The sword "Briar Oath"
A slender, straight, double-edged duelling sword, 2.1 blocks long. The guard is a ring of two twined iron vines with thorns round the fist, held by four stems, with a knuckle bow down to a bud pommel. Seven leaves of iron (five on guard and blade root, two lying on the blade), one thin vine climbs the lowest quarter of the blade. Dark leather grip. No particles; only the ground edges have a faint gleam.
The grip goes through the middle of the fist (`at` -5.5, 13.2, 0.2; 0.143 of the length from the pommel), ring in front of the hand, knuckle bow under the fingers.

## Numbers
| | |
|---|---|
| Cubes on top of the skin | 24 head + 31 armour, vine and coat = **55** (limit 55; the older table in STANDARD.md says 45 for SR, this order allowed 55) |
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
- From far away the thorns and leaves of the guard still melt into a rough ring, although its vines are now thicker.
- The silver end of the long braid shows its plait less clearly than the dark part.
- Swaying, light and distance in the real game have not been seen.
- The vine on the breastplate is only a few green pixels; the vine that counts is the one on the arm.
- The inner side of the vine arm has no vine, because the body hides it; with the arm lifted high the gap could be seen.
- From the front the blade is foreshortened, because the guard points it at the foe.

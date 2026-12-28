# Abyss Harpooner (SSSR archer): look and harpoon, proposal

**Preview only. Nothing here is in the mod.** All pictures are offline renders (`_tool/preview.py`), not pictures from the game.
Pictures: `look_before_after.png`, `look_details.png`, `weapon.png`. Rebuild: `source/build_look.py`, `weapon/make_harpoon.py`, `source/sheets.py`.

## What comes from the card
- Dark, scarred, stern face with pale gold eyes; full black beard with brass-sleeved plaits.
- Torn blue-green hood and coat with pale salt edges and brass eyelets.
- The lure: a glowing bulb on a stalk that grows out of the hood and hangs beside the face.
- Great curved ribs lashed with rope on their left shoulder only.
- Net, glass float and teeth at the right hip; the heavy chain hanging in a bow across the coat.
- The harpoon: brass reel cage with the chain wound inside, dark shaft, barbed sea-green head, loose chain.

**From the roster or my own, not on the card:** the card's hood is plain cloth with a lure. The hood's burning eyes and its row of fangs come from the roster line. The two torn ear fins, the sail fin, the bone spine on the cape and the belt heart (a glowing pearl in a fish jaw) are mine.
**Not as the roster says:** no horns. The card shows none, and the World-Tree Guardian, Primordial Dragon, Verdant Oracle and Obsidian Juggernaut already have horns or antlers (at most three were wished). The ear fins of the beast give the hood its outline instead.
**Changed:** the card shows bare upper arms and chest; here chest, belly and thighs are covered by a leather jerkin and trousers, the shoulders by hide sleeves.

## Colours
Wet green-blue 255554, leather browns 45291f, bone c8b799 to eadfc6, brass b0742a, dark iron, black-brown hair. The light is one sea green (2fa592 to f3fff8): lure, hood eyes, belt pearl, harpoon head.

## Numbers and tools
| Part | Size | Made with |
|---|---|---|
| Skin 64 x 64, on the guide's "folgen" head, face repainted | skin_check 0 FAIL | script (`skin_kit.py`) |
| Hood, fins, lure, beard, plaits | 33 cubes | script |
| Bone shoulder, coat, belt, chains, net, bracers, boots | 40 cubes, **73 together** (limit 75) | script |
| Glow on the pieces | about 150 pixels, 2.4 % | script |
| Harpoon "Fathomtooth" with `_pull1` to `_pull3` | 1,087 quads (limit 1,500), 3.1 blocks long | **geometry made in Blender 5.3 through its Python module**, colours painted by script |

"Script" is the rule 15 fallback. Nothing was made in Blockbench, and nobody modelled by hand in the Blender window.

## In the hand, and the draw
The right fist closes round the leather grip; the brass butt ring comes out behind it and the reel sits in front. `sheets.py` stops with an error if the grip is not in the middle of the fist.
A harpoon has no bowstring. In the three draw stages the shaft slides back through the reel until the head sits just in front of the brass. The flying harpoon and its chain are an effect and not part of this job.

## What moves
Lure stalk and bulb (on its own rhythm), beard, both plaits, three cape layers, front cloth, net, hanging chain. Ready lines for the baker are in `source/groups.txt`; a trial load with `tools/followers/bake_looks.py` read all 73 cubes, the groups and the harpoon without an error (nothing was written).

## Weak points, honestly
- The mouth is hidden in the beard; the face is read by brows, eyes and the scar.
- From high in front on their right the glowing lure can pass before the edge of the face.
- Only seen in offline renders; glow, light and motion in the game can differ.
- The harpoon's loose chain is part of the stiff weapon mesh. It hangs straight down in the idle pose only; in other arm poses it points where the arm turns it.
- With the arms at 45 degrees the rib tips pass in front of the coat, and a leg lifted that far pushes through the hanging chain; the groups lift the chain with the step, but that was not seen moving.
- From straight in front of the harpoon the head is seen end on (three-quarter picture).
- From high above, the hood's fangs cover the forehead; the eyes stay free in the standard views.
- The rib ends are blunt from the side, because a cube cannot taper in depth.
- The baker takes the resting harpoon; the draw stages need the bow route or a small addition there.

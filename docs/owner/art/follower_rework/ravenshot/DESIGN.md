# Ravenshot (SSR archer): look and bow, proposal

**Preview only. Nothing here is in the mod.** All pictures are offline renders (`_tool/preview.py`), not pictures from the game: `look_before_after.png`, `look_details.png`, `weapon.png`.

## What comes from the card
Chin-long black hair, parted on their right and swept across the brow, with wisps blown back; pale skin, violet eyes, a small smile; one gold earring; the cloak of raven feathers in rows, held by a gold star brooch with an amethyst and a chain; black leather bodice with gold edges and a high collar; two belts; the amethyst drop at the belt; the slit plum skirt with gold embroidery; bracers wound with gold on a bare bow arm; the thigh strap (now over black trousers); the raven; the black recurve bow with gold and violet stones; arrows with raven feathers.

**Changed or added on purpose:** the raven sits on their left shoulder with folded wings and tail (on the card it flies). The card's bare side, back and thigh are covered with black leather. The raven heads on the bow and the quiver at the hip come from the roster, not from the card.

**Theirs alone:** the cloak of real feathers and the bird. Nightfall Huntress has wolf ears, a gold ring and a gold moon bow; Void Fletcher a hood and a crystal bow; Moonblade Dancer a ponytail and sabres.

## Colours
Blue-violet black (hair, cloak, leather), dark plum 2a113c to 71398c, old gold d8a648. The raven has its own blue-black so that it stands off the cloak. The one light is amethyst b478ff: brooch, drop, the raven's eye, the stones and eyes on the bow.

## Numbers and tools
| Part | Size | Made with |
|---|---|---|
| Skin 64 x 64, slim, the guide's "shizu" head with the face repainted | base skin | script (`skin_kit.py`) |
| Hair, feather cloak, raven | 47 cubes | script (`source/build_look.py`) |
| Collar, brooch, belts, drop, skirt, quiver, bracers, boots | 17 cubes; **64 together (limit 65)** | script |
| Glow on the clothes and the bird | 16 pixels, 0.3 % | script |
| Bow "Twin Omen" with nock, pull1 to pull3 and full | 1,138 quads at rest, 1,250 drawn (limit 1,500), 1.75 blocks long | **geometry made in Blender 5.3 through its Python module** (`weapon/make_bow.py`, `.blend` kept), colours painted by script |

"Script" is the rule 15 fallback. Nothing was made in Blockbench, and nobody modelled by hand in the Blender window. `skin_check.py --geo` gives 0 FAIL for the skin and both sets of pieces.

## The bow in the hand
The fist closes round the middle of the plum grip, the bow stands upright, string towards the body. Drawn: no lean, the arrow on the middle line, raven beaks to the foe. The drawn pose comes from `_archers/archer.py`, as for the other archers.

## What moves
`source/groups.txt`, 22 groups, tried with the mod's own baker into a temporary folder (no error): hair, locks, wisps, earring, three cloak rows, shoulder feathers, the raven with its own head, wings and tail, chain, drop, skirt panels.

## Weak points, honestly
- Only seen as still offline renders. Movement, glow and light in the game are not seen.
- At night the cloak and the hair can melt into one dark shape; the gold and the plum have to carry the picture there.
- The raven is made of 8 cubes; close up its head is a plain block with a stepped beak, and straight from the front their hair covers part of its body.
- 64 cubes is within the limit of this job but more than the 45 that `STANDARD.md` proposed for SSR.
- For aiming in the game, `_archers/archer.py` needs the line that `source/sheets.py` adds for this follower.

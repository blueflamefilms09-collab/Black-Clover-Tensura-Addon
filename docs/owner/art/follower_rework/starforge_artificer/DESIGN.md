# Starforge Artificer (SSSR mage): look and hammer, proposal

**Preview only. Nothing here is in the mod.** All pictures are offline renders made with `_tool/preview.py`, not pictures from the game.
Pictures: `look_before_after.png`, `look_details.png`, `weapon.png`.

## What comes from the card
Laughing face with narrow golden eyes, a gold sun sign on the brow and a gold star on one cheek; white dreadlocks that leap out from the parting, with orange ends and gold rings; star earrings; dark blue collar and shoulder plates bound in copper; full red star-net sleeves; dark blue vest with a cream shirt and copper lacing; belts with a gear buckle; tool case with tongs at the right hip; ringed star on a chain; the drawn sun on the coat panel; the dark metal hand, built out here to a whole forge arm.
From the roster (not on the card): the star-anvil on the back with a small star turning in a gold ring, and the hammer head as a caged star. On the card the hammer has a closed head with a star in the middle.
On the card the chest is partly bare; here a high cream shirt covers it.

## Colours
Reds 5e1220 to cc4040 (coat, sleeves, tails), dark blues 14162a to 56648f (vest, plates, panels), copper 71351c to efb06a, hot orange only for hair ends and fire. The light spots are the eyes' gold, the chest furnace, the forge arm's window, the anvil's star and the hammer.

## Numbers and tools
| Part | Size | Made with |
|---|---|---|
| Skin 64 x 64, wide arms, the guide's "asta" head, face and hair rows repainted | base skin | script (`skin_kit.py`) |
| Dreadlocks, earrings, star-anvil, star and ring | 42 cubes | script |
| Coat, collar, belts, plates, sleeves, forge arm, tools, pendant | 32 cubes; **74 together** (75 allowed) | script |
| Glow on the pieces | 86 pixels, 1.5 % | script |
| Hammer "Caged Morning", 1.5 blocks, the star turns in its cage | 689 quads (1500 allowed) | **geometry made in Blender 5.3 through its Python module**, pixels painted by script |

"Script" is the rule 15 fallback. Nothing was made in Blockbench, and nobody modelled by hand in the Blender window. `skin_check.py` with `--geo` reports 0 FAIL for the skin and both sets of pieces.

## What moves
16 groups in `source/groups.txt`: five groups of dreadlocks, fringe, earrings, the star and its ring over the anvil (they turn against each other), three front panels, three coat tails, pendant. The star in the hammer is a turning layer of its own mesh. A trial bake into a temporary folder read them without special code.

## This round
Face: chin, two clear rows for the laughing mouth, eyes free. Hair: wide planks became thin ropes. Collar and shoulder plates lowered away from the jaw. Coat body red instead of blue, so the vest can be seen. The locks on the back part, so the star-anvil is free.

## Art director's pass
The mouth is now a laugh with raised corners and a narrower jaw (it read as a clenched block of teeth). The tool handles at the hip are shorter, so the end of the hammer stays clear of them. The hammer is held a little lower and further out, clear of face and hair from the front.

## Weak points, honestly
- Only seen in offline renders; glow, light and motion in the game can differ.
- In exact profile a dreadlock hangs over the cheek, and from their right the hammer still stands in front of part of the face. The face shows from the front and half turned.
- With an arm swung 45 degrees forward the shoulder plate comes close to the jaw and hides part of the hair, never the eyes or mouth.
- The sun sign is only two pixels wide; it reads as a gold mark, not as a sun.
- The hammer swings with one hand; the striking move is not designed here.

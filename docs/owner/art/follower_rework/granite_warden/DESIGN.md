# Granite Warden (SSR tank): look, hammer and shield, proposal

**Preview only. Nothing here is in the mod.** All pictures are offline renders made with `_tool/preview.py`, not pictures from the game.
Pictures: `look_before_after.png`, `look_details.png`, `weapon.png`.

## What comes from the card
Dark weathered face with a broad nose, angry white brows and violet eyes; a plum cloth hood with a gold edge (the card shows cloth, not a stone helm); a huge pale beard with a bright moustache, two thick braids, gold rings and loose ends; white fur on the shoulders; stone tiles over a wide belly; gold belt with a mountain clasp; plum tabard with a gold diamond and a second cloth beside it; skirt of stone shingles; stone gauntlets; a hewn stone hammer with gold bands and a crystal-filled crack; a stone shield with a crystal ring and a roaring gold lion.
My own: the crystals growing out of the shoulder stones (taller on their right; asked for in the roster), the mountain sign on the hood's back, the crystals on top of the hammer, a round shield instead of the card's many-cornered one (roster).

## Colours
Granite 3b3340 to bab0b6, gold 5e3816 to ffe79c, plum 2a1030 to a552ae, beard 83768a to fffcfd, fur 80706a to fbf5ec. The only light: violet crystal 4f1aa3 to f4e2ff.

## Numbers and tools
| Part | Size | Made with |
|---|---|---|
| Skin 64 x 64 on the guide's "folgen" head, face repainted | base skin, 0 FAIL in `skin_check.py` | script (`skin_kit.py`) |
| Hood, face, beard, fur | 34 cubes | script |
| Armour, cloth, shoulder crystals | 30 cubes; **64 together** (65 allowed) | script |
| Glow masks | 0.7 % of the surface | script |
| Stone hammer, 1.9 blocks along the haft | 528 quads | geometry scripted in Blender's Python module, `.blend` kept; pixels by script |
| Lion shield, 1.1 blocks | 970 quads; **1498 in both hands** (1500 allowed) | the same |

The script-made parts are the fallback of rule 15: neither the Blender nor the Blockbench window was used.

## In the hands
The haft goes through the right fist with the pommel below it, the striking face looks forward. The left fist closes round the leather bar on the shield's back. `source/after.json` has the form of `hollow_star`; the mod's baker was tried on it with the lines of `source/groups.txt` (output to a temporary folder) and read everything: 15 groups, 7 of them moving parts.

## Changed in the review
The eyes stand free now: the side locks of the beard were moved down and out, brown skin lies beside the whites, the violet is brighter. The moustache is a shape of its own, and every turn of the braids has a dark groove, so the beard no longer reads as a grey block.

## Honest weak points
- From straight ahead the braids are short plump turns; the twist is clearest close up.
- The model is not shorter than the others: the player body cannot shrink its legs here, so "dwarf" comes from width, beard and hood only.
- The shield covers their left chest and part of one braid from the front. Seen from their right front, the hammer head stands beside the hood and hides its edge.
- The hammer leans 32 degrees outward inside its mesh file, so that it clears the head. As an item for players it needs a straight copy (`LEAN = 0` in `make_weapons.py`).
- At a full 45 degree stride the boot heels push through the cape in the still pictures. The cape is set to move away with the stride (`groups.txt`); that has not been seen moving.
- The lion's mane has many points and gets busy from far away.
- The hood is cloth with a gold edge like the Void Fletcher's; plum instead of violet, and beard, fur and stone keep the two apart.

Rebuild: `python3 -B source/build_look.py`, `<python with bpy> -B weapon/make_weapons.py`, `python3 -B source/sheets.py pair look_before_after.png` (also `details`, `weapon`).

# The four spirit forms (and Saint Zephyr): research, picture, moves, wiring

## Sources
| form | real picture | what it shows |
|---|---|---|
| Zephyr | episodes 115, 118, 119, 120 (addresses in animestills/115 and 119, list.txt) | left half only: flat, luminous fresh green, left arm almost white; half crown of thin upright bars with spear points and drops; ONE smooth sail-like wing of white light with a green edge; a long four-pointed cross hangs at the wing; sword with crescent guard, feather ends, thin ring at the hilt, two broad white ribbons of wind |
| Boreas | second season pictures (hq_wind/ref/boreas.jpg, forms.png). Episode 172 is not in the picture set (it ends at 157) | whole body pale yellow green with deep green shadows, full ring crown, double-breasted coat with fur, open cape, two sail wings, crosses, halberd with ring, fur tuft, barbed fan with clover, crescent blade |
| Euros, Notos | manga only (ch. 305-307, 360): no colour picture found | only the bow and the shield of wind are known; armour, wings and the shade of green are ours |
| Saint Zephyr | text only | second wing, halo and plates on both sides are ours |

## What was made
- Colour: every texel of the armours is put on a green ramp per form (`spirit_sheet.py`): Zephyr fresh, Boreas pale yellow green out of a deep one (the picture wins over "cold"), Euros leaf green, Notos sea green. No orange, violet, teal-grey. All strokes, leaves and the falcon follow (`dye`).
- Material (`SpiritFigure`): same shapes as before; each face is brighter the more it turns away (bright rims), a wave of light climbs through it, Zephyr and Notos have a second additive coat of light; soft light round the body and on the grass; wisps off shoulder, forearm and hem.
- Weapons: the owner's items spirit_of_zephyr / _boreas / _euros themselves (their mesh and texture, body + glow baked together, hoops turn). The bow's limbs bend, the string is drawn. Notos has no item: his own shield kept, green.
- Crowns and crosses: `lights.py`, built, lit and unwrapped in Blender (python module, through the repo's spell_lib). The old crowns on Zephyr's and Boreas' heads are not drawn.
- Wings: a sail of light with two sides, bright rim, folds, streaming edge, instead of dark feathers.

## Moves: damage, ticks and lengths are those of hq_wind; nothing changed.

## Wiring wishes
1. In the game the form should let the existing WeaponRenderer draw the item in the hand; `blade`/`bow` then only add the light and ribbons.
2. World darkening at the cut = the client setting for flashes.
3. Resting state is the costly one because it is worn for minutes: see faces below; far players should lose the second coat, wisps and folds first (`some` already thins wisps).
4. The items spirit_of_* could take the brighter texture of this sheet, only if the owner wants it.

## Faces (most, third person): Zephyr 2076 (rest 1955), Boreas 2304 (rest ~1924), Euros 2120 (rest ~1974), Notos 2043, Saint 2450 for two ticks while the sword is made (rest 2307).

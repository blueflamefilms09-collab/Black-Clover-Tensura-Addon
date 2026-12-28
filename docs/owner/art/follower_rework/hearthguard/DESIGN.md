# Hearthguard Squire (`hearthguard`, SR, tank): new look

**Preview only. Nothing here is in the mod.** All pictures are offline renders of the shared tool, never a picture from the game.

| Picture | Shows |
|---|---|
| `look_before_after.png` | today's shared SR tank skin above, the proposal below, six sides |
| `look_details.png` | face, hair, clothes, back, both fists, the fire, arms and legs at 45 degrees |
| `weapon/weapon.png` | shield and hammer alone, three sides each |

**One strong idea:** they carry the hearth of the house on their arm. The shield is a real little fireplace.

## From the card
- Dark curls with a high bun and shaved sides, warm brown skin, strong brows, chin beard, one-sided smile.
- Thick knitted scarf that falls down the back as a fringed cape, blown to the hammer side.
- Brick-red quilted coat, breastplate with a slanted buckled strap, two-step iron shoulders, white fur at neck and cuffs, leather bracers with an iron splint, wide belt, tabard with an iron flame, hip plates, heavy boots.
- Hammer held upright beside the face (it lay on the right shoulder before), red panel with a copper flame on both sides.
- Shield: riveted iron rim, red face with a spear and flames, below it the brick hearth with grate, coals and fire.

**Corrected against the first reading:** the hair is not simply short, it has a bun and shaved sides; the weapon is a war hammer, not a poker.

**Colours:** iron, brick red, leather brown. The fire is the only strong light. On the roster they are told apart from the Last Bulwark (silver-gold, closed helm, tower shield) and the Granite Warden (grey beard, round lion shield) by the bare curly head, the red cape and the burning shield.

## Numbers
| | |
|---|---|
| Cubes on top of the skin | 21 hair and beard + 34 armour and cloth = **55** (limit 55) |
| Skin | 64 x 64, 36 colours, `skin_check.py --geo`: 0 FAIL for both pieces |
| In the hands | shield 986 + hammer 422 = **1408 quads** (limit 1500) |
| Size in the hand | shield 1.4 blocks tall, hammer 1.9 blocks long |
| Glow | only the fire and the coals; the masks for body and hammer are empty on purpose |
| Baker | a dry run of `tools/followers/bake_looks.py` with the lines from `source/groups.txt` reads everything: 1730 quads, 7 moving groups |

## Which tool made it
| Part | Tool |
|---|---|
| Shield, hammer | Blender 5.3.1 as Python module, by script (`weapon/make_weapons.py`, `.blend` files kept), pixels painted by script |
| Skin | script-made: `skin_kit.py`, fixed head `folgen` as the base, face painted over it (chosen from six versions) |
| Hair, armour, cloth | script-made cubes (fallback of rule 15), not Blender, not Blockbench |

Build again: `weapon/make_weapons.py` (Blender Python), then `source/build_look.py`, then `source/render.py weapon | look | details`.

## Honest weak points
- From straight ahead the shield hides the left half of the body. That is the point of it, but tabard and breastplate are best seen from the hammer side.
- At rest the hammer stands upright in the fist, clear of head and shoulder; effects/hg.py works out the turn in the fist for every move.
- In the picture the arms do not bend, so the hammer arm is held straight forward, not with a bent elbow as on the card.
- At arms 45 degrees forward the shoulder plate dips a little into the scarf.
- The flames in the shield are solid and stand still; flicker would be an extra glow pulse in the game.
- The movement was not seen, only its numbers are proposed.

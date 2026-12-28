# Stormcaller Regent (`stormcaller_regent`, SSSR, mage): look and weapon

**Preview only. Nothing here is in the mod.** All pictures are offline renders of the shared tool, never a picture from the game. Effects are not part of this folder.
`look_before_after.png` today above, proposal below. `look_details.png` face, back, 45 degree limbs, the fist on the grip. `weapon.png` sceptre and cloud.

## From the card
Brown skin, a stern old face with pale brows and amber eyes; white hair standing straight up in the storm; a low headpiece of black clouds with gold rims, three gold spikes and hanging gold pendants; gold and ruby earrings; high red collar; gold plates over a near-black robe; cloud buckle with a big ruby; red cords; a wide red mantle with gold clouds on the hem; a thin gold rod with a forked lightning head in the right hand, a blue-white thundercloud over the left.

**Added or changed:** a pale storm glass held in the lightning fork (the clear centrepiece), wire wound round the rod and an earthing spike (it really is a lightning conductor), two small veins of lightning in the hair, a cloud and bolt crest on the back. The card's chains and filigree are left out: too fine for one-pixel art.

## Theirs alone (ROSTER.md)
Outline: a thunderhead of white hair, wide collar, mantle blown to both sides. Colours: red and gold with blue-white lightning. Weapon: the thin forked rod, and a cloud over the other hand.
Ember Archmage is also red and gold: there it is a tall crown, orb staff and fire; here white hair, a dark-gold front and blue light.

| Colour | Values |
|---|---|
| Red | 6a0f22 to b92a35, lining 5c0e20 |
| Gold | a3681f, d29a34, efc65c, ffeaa0 |
| Near-black | 22141a |
| Hair, lit to grey belly | ffffff, f8f6fb, e6e1ef, cbc4dc, aea6c8, 8e86ad |
| Accent | lightning 8fb8ff / e4f0ff, ruby ff4f48 |

## Numbers and tools
| Part | Count | Made with |
|---|---|---|
| Skin 64 x 64 | 30 colours, fixed head `folgen` as base, face pixels set by hand | script (`skin_kit.py`) |
| Hair, earrings | 30 cubes | script (fallback: not Blender, not Blockbench) |
| Diadem, collar, plates, robe, mantle, sleeves, boots | 44 cubes | script (same fallback) |
| Total on the skin | **74** (75 allowed), glow mask 0.6 % | |
| Sceptre "First Strike" | 603 quads, 2.3 blocks | modelled in the Blender 5.3 Python module, no window; pixel colours painted by script |
| Thundercloud | 434 quads, just under 1 block | the same |

`skin_check.py` with `--geo` for both pieces: 0 FAIL. `after.json` with `source/groups.txt` ran through the unchanged baker (`tools/followers/bake_looks.py`, output to a temporary folder): 74 cubes, 1,496 quads with glow, 25 groups.

**Moves while idle:** three hair masses, side locks, earrings, pendants, cords, robe fronts and sides, mantle and its train, sleeves (`source/groups.txt`). The outer wisps of the cloud drift round it by themselves.

## Honest weak points
- 74 cubes is over the 60 that STANDARD.md suggests for SSSR; this job allowed 75.
- The hair locks end in stepped points and lie in two layers behind, but each is still a straight strip with one or two bends; the card's thin curls are only hinted at. White looks light grey where it faces away from the light.
- From straight behind the diadem is hidden; the back is hair, collar and mantle.
- With a leg swung 45 degrees forward the shin comes out between the front cloths. The cloths follow the legs in the groups, but only still poses were rendered.
- The palm is the plain square Minecraft hand; the cloud hovers over it, it is not gripped.
- The cloud is fixed to the left arm, so it swings with it. The walk swing for this follower should be set to 0 for the right arm and small for the left.
- Not seen in the game: light, glow strength, motion, first person.

Rebuild: `weapon/make_weapon.py` (Blender Python), then `source/build_look.py`, then `source/sheets.py`.

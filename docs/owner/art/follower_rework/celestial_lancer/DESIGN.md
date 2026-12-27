# Celestial Lancer (`celestial_lancer`, UR, warrior): new look

**Preview only. Nothing here is in the mod.** All pictures are offline renders of the shared tool, never a picture from the game.
`look_before_after.png` (today's shared UR warrior skin above, the proposal below), `look_details.png` (face, back, limbs at 45 degrees, fist on the grip), `weapon.png` (the lance from three sides).

**From the card:** short rose bob blown to one side with a curl on top, amber-rose eyes and a smile, gold diadem with a sapphire, small wings of cut crystal at the temples (four short feathers, about 5 pixels over the hair; the first draft had them twice as tall), white armour with gold rims, more plates on the left shoulder than on the lance arm, the sapphire sun brooch, gold star charm on the belt, short white skirt over royal blue panels with gold veins, blue ribbons in the air, crystal lance with gold bands winding round it.
**Changed on purpose:** the bare upper arms and thighs are covered with white cloth and leggings (garter kept, on the right thigh). The faint light wings behind the card figure are left out: big white wings belong to Grace of the First Dawn.
**Theirs alone:** short bob with ear wings; one ribbon falls to the left, one climbs to the right; a cone lance with a hand guard (the Gale Lancer has a leaf spear).

**Colours:** white and gold armour `#f8f5f8` / `#f8d470`, royal blue `#2f42a8`, rose hair `#e67e8c`; only the sapphires glow (`#a9c2ff`).

| Part | Size | Tool |
|---|---|---|
| Skin 64 x 64, slim arms, 36 colours, head template "noelle", face B (`source/faces.py` compares four) | | script-made (`skin_kit.py`) |
| Hair 26, diadem 4, ear wings 10 | 40 cubes | script-made (fallback, not Blockbench) |
| Cuirass, brooch, belt, charm, shoulders, gauntlets, greaves, skirt, ribbons | 45 cubes | script-made (fallback, not Blockbench) |
| Lance "First Light", 3.2 blocks long | 1229 quads | modelled in Blender 5.3.1 (Python module, scripted), colours painted by script |

85 cubes of 85. Glow mask 36 pixels, 0.7 %. `skin_check.py --geo`: 0 FAIL. A trial run of the mod's baker (nothing written) reads `after.json` and `groups.txt` without special code: 1727 quads, 11 moving groups.

**The lance in the hand:** the blue bound grip runs through the middle of the right fist, the bell guard sits right in front of it, the sapphire pommel comes out below. It points up and outward, so it stays clear of the face. It has a point and no cutting edge.

**Moving groups:** both ear wings, back hair, blown locks, curl, two ribbons in two lengths each, skirt, charm. Numbers in `source/groups.txt`; only still poses were rendered.

**Honest weak points**
- The top of the head is still fairly flat seen from above, and from the side the ear wings are a flat fan.
- The ribbons are made of straight pieces; small steps show at the bends from close up.
- On a face of 8 pixels the card's open laugh looked like clown make-up, so it is a smile.
- White and gold are shared with other followers. Hair, blue ribbons and lance have to carry the difference.
- When a leg swings 45 degrees forward, its blue panel comes through between the white skirt panels.
- The lance reaches about 1.4 blocks over the head. Low ceilings will cut it.

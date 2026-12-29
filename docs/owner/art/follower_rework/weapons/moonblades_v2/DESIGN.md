# Waxing and Waning Moonblade, fixed version

**Preview only, not in the mod.** Pictures are offline Blender renders of the mesh files, not game pictures.

| File | Shows |
|---|---|
| `before_after.png` | first draft and fixed version, both swords, front and side; the arrow marks the cutting edge |
| `in_hand.png` | both held by the Moonblade Dancer (front, three-quarter, side; arms down and raised) |
| `files/` | mesh text, skin, glow skin, `.glb`, `.blend` |
| `first_draft_pictures/` | old pictures of the first draft, kept for reference only |

## What was fixed
1. **Edge.** Both swords are single-edged. The bright sharp edge is the outside of the curve, the dark spine is the inside, and they meet in one clean point. The script stops if the edge curve has a kink or lies on the wrong side.
2. **Hilt.** On both swords the solid arc of the crescent is on the cutting-edge side, like a knuckle guard. In the draft the Waxing one was turned the other way. Blade, collar, moon, grip and pommel are on one line. The moon sits on a pin and no longer floats beside it.
3. **Fewer extras.** Two small slow splinters per sword instead of three big fast ones. The glow is a thin rim on the edge and the arc, with a soft light at the moon.
4. **Telling them apart.** Waxing: gold and navy, broad and longer, moon more than half lit from the right, short sun rays. Waning: silver and violet, slim and shorter, moon lit on the left only, two horns.
5. **In the hand.** Same hand point and same display settings as the shipped swords; checked side by side with the shipped pair on the same figure. With arms down the edge points down (and a little forward); with arms raised it points forward and down. It never points at the holder.

## Put back from the shipped swords
- Waxing: sun rays (five, on the arc), brown leather (now the borders of the blue wrap), middle grip ring.
- Waning: the two horns on the collar, middle grip ring.

## Left out or changed (owner decides)
| Shipped part | Now |
|---|---|
| Waxing: full sun disc, eight rays all round | crescent with five rays on the edge side. Rays on the open side would hide which way the guard faces |
| Both: straight cross bar | the crescent is the guard |
| Both: gem in the guard, gem on each face of the pommel | the small moon, and one moonstone at the end of the pommel |
| Both: groove line along the blade | the line where the lit and the night side of the blade meet |
| Waxing: grip all brown, blade all silver | blue wrap with brown borders, silver edge half with a navy night half (the draft look the owner liked) |
| Waning: blade bends the other way | both bend the same way, so both edges face away from the holder |

Left out from the first draft only: the third splinter, the gold horns of the Waxing sword, the glow along the spine, the slow turning of the moon.

## Cost
Quads drawn per sword, glow included: Waxing 850, Waning 854 (shipped 1196 and 1180). Skins 256 x 256. No particles. Length 1.47 and 1.30 blocks (shipped about 1.29 each).

Made with Blender 5.3.1 driven by a script (`moonblades.py`), not modelled by hand; pictures from `render.py`.

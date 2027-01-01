# Runebound Scholar (SSR, mage): new look, PREVIEW

Nothing here is in the mod. All pictures are offline renders, not pictures from the game.

**From the card:** blue-violet hair, parted fringe, long locks before the shoulders, a low bun behind their left ear with an ivory pin; tan skin, gold eyes, crooked smile; long purple coat with gold hems and runes, two big gold epaulettes with cord fringe, white jabot with a violet gem, brown belt, violet sash and tassel, the little star globe on a chain; the gold rune band; the huge open book; the golden quill.

**Changed from the card:** the glasses are one gold half-rim monocle on their left eye (ROSTER: theirs alone); the eye and its lash stay free. The card's paper birds are left out: as small gold shapes they read as stars nobody could name.

**Theirs alone:** the rune band. One thin gold thread with seven gold diamonds, a dark rune in the light of each, leaves the right shoulder, goes round the back, dips under the book and closes in front of the hips.

**Weapons**
- *Codex of Bound Light*: open book, 1.5 blocks wide. Purple covers with gold corners and a star, written pages, three standing leaves, a light in the gutter, ribbon mark. The left hand is pushed through a leather strap under the spine.
- *Last Word*: quill dagger, about 1.6 blocks from nib to feather tip. Cord grip in the right fist, small curled guard, pen nib with slit as the blade, pointing down as a pen is held.

**Colours:** purple `#5c2f78`, gold `#d39b36`, hair blue `#3b419b`, white `#ece7f3`; the light accent is rune light `#fff0b8`. The skin has 33 colours.

| | Count | Made with |
|---|---|---|
| Skin 64 x 64 | base + overlay | script-made, `skin_kit.py`, fixed head `folgen` repainted |
| Hair, monocle, rune band | 36 cubes | script-made (fallback, not Blockbench) |
| Coat, epaulettes, cuffs, belt, globe | 29 cubes (65 together, 65 allowed) | script-made (fallback, not Blockbench) |
| Book | 380 quads | modelled in Blender 5.3 (Python module), colours painted by script |
| Quill | 462 quads (842 together, 1500 allowed) | same |

Glow: 2.2 % of the cube textures, plus the glow of the book and the nib. `skin_check.py --geo`: 0 FAIL, 0 warnings for both pieces. Moving groups and idle stance: `source/groups.txt`; the mod's baker was tried on it with the output in a temporary folder and read everything.

**Weak points**
- The book lies flatter since the review, so belt, coat and gem are seen, but it still covers the waistcoat and part of the jabot from the front.
- Seven bright diamonds are a lot of gold at the hip; from far away they read as ornaments, not as runes.
- 65 cubes is over the 45 that STANDARD.md proposes for SSR; there is no room left for more.
- The rune band hangs free about 4 pixels off the body. A swinging arm or a raised knee passes through it, and its three groups move a little apart, so small gaps can open in the thread.
- From the exact side the crown of the hair still has a fairly straight top line.
- With the book lowered, its lower edge comes close to the thighs.
- How the hands hold both things in the game is not tested; the positions are set by hand in `source/after.json`.

Rebuild: `python3 -B source/build_look.py`, `python -B weapon/make_book_and_quill.py` (needs bpy), `python3 -B source/sheets.py`.

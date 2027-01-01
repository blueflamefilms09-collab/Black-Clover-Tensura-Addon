# Bronze Magic wiring (Bronze Strike, Bronze Gong)

* `BronzeSpells.java` goes next to the other MagicArt classes; `MagicArts.ALL` gets `"bronze" -> BronzeSpells::new`; `spell_arts.txt` gets `@ bronze book_bronze` and the lines of `rows.txt`. It does not replace `BronzeFlow`: only these two pages move to the new drawing.
* Copy `assets/anime_multiverse/paint_figures/bronze_*.txt`; `tex/magic_kit_draft.png` is this folder's kit picture (no own see-through picture). Figures are made by `models.py` (Blender, `build.sh`; none from Blockbench): fist, forearm brace, elbow, shoulder, gong, gong frame, mallet, bell, bell stand, stamp ring, floor tile.
* `ultimate_bronze` is left out (other system). No new packets, no entities, no damage or timing change.
* Worst drawing: gong zone 2165 faces (one per cast), strike flight 1264, strike hit 989.

## needs code
* bronze_strike: the bolt pierces, but nothing is sent for a foe it passes through (only at the end of its way or a wall), so a pierced foe shows no hit.
* bronze_strike: the flying arm is sent with the full 22 blocks and is not cut when the bolt stops early at a wall (the slam is at the wall, the arm runs on through).

## sources
* Both pages are the mod's own (no anime spell of these names): drawn from the mod's description and code. Materials follow the approved BronzeFlow (old green-touched bronze, worn gold edges, turquoise light). Read for the magic's look: repo `.github/wiki/bronze_magic.txt` and `spell_sekke_shooting_star.txt` (English wiki copies). No web search.

## not happy with
* Bronze Strike now flies wider, higher and bigger; from straight behind the arm is still seen end on and the fist shrinks with distance. Its fist passes right of the look line, the slam lands on it.
* The strike's hit is drawn in the air at the end point; nothing marks the ground.
* The gong hangs 4 blocks ahead of the caster; in first person it takes a large part of the upper view for under two seconds (not checked in the game).
* The gong stands where the caster looks even if a wall is nearer than 4 blocks.
* It sinks into the ground at the end; over a ledge the sinking parts would stay visible.

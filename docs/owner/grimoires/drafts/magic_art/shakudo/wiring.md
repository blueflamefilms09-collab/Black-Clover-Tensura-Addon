# Shakudo Magic wiring

* `HqShakudo.java` goes next to the other MagicArt classes; `MagicArts.ALL` gets `"shakudo" -> ShakudoSpells::new`; `spell_arts.txt` gets the line `@ shakudo book_shakudo` and then the lines of `rows.txt`.
* Copy `assets/anime_multiverse/paint_figures/shakudo_*.txt`; `tex/magic_kit_draft.png` is this folder's kit picture (no own see-through picture). Figures are made by `models.py` (Blender, `build.sh`; none from Blockbench).
* Figures (faces): tsuba 228, dragon head 311, dragon body piece 42, jackal 193, crane 164, kiln 278, small furnace 51, fist 113, armour pieces 278, cross spear 122, knife 38, cloud curl 119.
* Worst drawing: attribute_domain 2202 faces, attribute_cut 1655, gilded_kiln 1394, attribute_field 1369; gilded_darts 195 a dart. No entities, no packets beyond what the pages already send.
* For the pages that map SHAKUDO_FX1 to cast, the book's cast circle (same shape, feet to eye) arrives in the same method; it is told apart by its length (under 1.9 blocks) and drawn as a small ring at the feet.
* `ultimate_shakudo` is left out (other system).

## needs code
* shakudo_golem, shakudo_colossus: the strike's SHAKUDO_FX3 is sent by the companion itself, so it keeps the old look.
* shakudo_bulwark: the SHAKUDO_FX3 of a blocked projectile is sent by the slab itself, old look.
* attribute_bolt, gilded_darts: the flying drawing is not cut when the bolt stops early on a body or wall.

## sources
* repo `.github/wiki/copper_magic.txt`, `bronze_magic.txt` (only point to Shakudo Magic, no spell list).
* English wiki through web search summaries only (blackclover.fandom.com, Cesc and the chapter 116 spell index; WebFetch of the fandom was refused): Cesc's alloy magic, canon spell Chase Jackals. The Japanese search gave nothing.
* None of the mod's Shakudo spells is a canon spell by name: all are drawn from the mod's descriptions and code. The hunting jackals of the field are a nod to Chase Jackals.

## not happy with
* Seen from straight behind, patina_step is mostly hidden by the body, and a dart or the bolt is small once far out.
* shakudo_bulwark from the side is a thin wall (it is a flat gate, as the slab is); only the braces give it depth.
* The dragon's head is busy with gold at distance and its antlers and whiskers blur together.
* The golem's ring of ingot slabs is plainer than the rest.
* The wave takes about 10 ticks to reach 8 blocks while the damage is instant.

## This round
The earlier drawings are kept unchanged; class renamed to HqShakudo. New: ultimate_shakudo: great blades drawn out of a black lacquer floor igniting in black and gold fire at about 150. One 8-tick darkening at the strike. Earlier counts in the notes above (pages, 'all but the ultimate') are from before.

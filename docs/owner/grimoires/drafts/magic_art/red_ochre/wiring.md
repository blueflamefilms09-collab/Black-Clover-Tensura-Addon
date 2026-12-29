Class RedOchreSpells (art "red_ochre"), rows in rows.txt.
Figures (Blender, models.py): red_ochre_boar, totem, hand, breast, pauldron, greave, spear, dart, brush, clod, stone, slab, hearth.
Pictures: tex/magic_kit_draft.png (their sheet), tex/magic_own_draft.png (16 cave-art signs and their rims, signs.py).

Needs code
- ochre_totem: the totem's own shots (EarthKit.tickTotem, sent after the cast) keep the shared earth look; send them inside SpellArts.kept to draw them as darts.

Sources (wiki pages via search summaries; the fandom pages refused direct fetching): blackclover.fandom.com/wiki/Red_Ochre_Magic, /Big_Boar_Rampage, /Bright_Armor_Heavy_Artillery, /Broccos.
None of these 15 pages is a canon spell by name (docs/magic/pages15_batch4.md, basic_grimoires.md), so the drawings follow the pages' own descriptions; boars and clay armour are the nod to Broccos.

Not happy with
- shots seen from the side are thin (bolt, spear, dart, handprint); from behind they read by their rings and prints.
- the bolt trails run the full range even when the projectile hits earlier (the server sends the whole line).
- ochre_wall seen along its own length is crowded by the slabs; not seen against real terracotta blocks.
- the film tool drops ground paintings that reach behind its camera, so large circles were judged from the side views.
- Red Ochre Magic. The chant circle of this book is EARTHFAM_BURST too: burst() knows it by its 16 ticks and draws a small painted mark.

## This round
The earlier drawings are kept unchanged; class renamed to HqRedOchre. New: ultimate_red_ochre: painted strokes, handprints, totems and clay slabs over the field, erupting at about 180. One 8-tick darkening at the strike. Earlier counts in the notes above (pages, 'all but the ultimate') are from before.

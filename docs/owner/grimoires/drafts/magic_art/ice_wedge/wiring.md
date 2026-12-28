# Ice Wedge: wiring (the table is rows.txt)

## Figures and pictures
- models.py (Blender): ice_wedge_wedge, _half, _spur, _nail, _maul, _chunk, _martyr, _bay, _spire. Copy assets/anime_multiverse/paint_figures/*.txt.
- tex/magic_kit_draft.png: the pixel-ice sheet (no own see-through picture).

## Needs code
- ice_wedge_strike: the bolt pierces and sends nothing at each foe it goes through; a hit effect there would let the pierced look play on the foe.
- frost_brand: the melee hits of the brand send no effect.
- wedge_aegis: the chill it gives back to an attacker sends nothing.

## Server faults seen
- bug: IceWedgeArts wedge_driver sends FX3 with `to` = c.subtract(p.position()), a direction used as a world point (harmless to this drawing, which only reads the place).
- bug: IceWedgeArts wall builds the V with its point next to the caster; the description says the point is aimed at the enemy. The drawing follows the blocks as built (if the code is turned, the drawing's x = -2.1+0.7|w| turns with it).

## Sources
- .github/wiki/ice_wedge_magic.txt, spell_world_end_church.txt, spell_world_end_martyr.txt; blackclover.fandom.com World End Church, World End Martyr, Edward Avalache (search summaries). The other wedge spells are the mod's own (book descriptions, docs/magic/pages15_batch2.md).

## Not happy with
- From straight behind, the straight shots (strike, volley, driver cast) still go small fast; strike and volley lean on side halves, heaved blocks and flights.
- Church and martyr are far bigger than the preview camera shows well; the inside view of the church has not been seen.
- Wedge field is near the face limit (2222 of 2300).

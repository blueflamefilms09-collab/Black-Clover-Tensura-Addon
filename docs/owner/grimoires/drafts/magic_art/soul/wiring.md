# Soul Magic drawings, wiring

Class: `SoulSpells.java` (package vfx.client.flow, 15 pages of book_soul). Rows: `rows.txt`.

Figures (made in Blender from `models.py`), copy `out/*.txt` to `assets/anime_multiverse/paint_figures/`:
`soul_hand` (cold hands, soul_chill), `soul_holy` (imprint_of_ideals), `soul_scythe` (soul_harvest), `soul_shield` (soul_ward),
`soul_tower` and `soul_book` (grimoire_tower_link).
Picture: `out/magic_kit_draft.png` (the figure sheet of these models; merge it into the kit's figure picture).

Needs code (nothing done, looks only would stay as they are):
- attribute_bolt: the extra "+cast@24:18" flies on after the orb hits a foe (it only stops at walls).
- soul_harvest / soul_ascension: the SOUL_FX3 that the wisp props and the harvested souls send is not tagged, so it keeps the shared look.
- attribute_guard: the cloak keeps the direction you looked at when you cast it.

Sources: blackclover.fandom.com/wiki/Soul_Magic (blocked, search summaries only); comicbook.com "black-clover-soul-magic-new-type-explained";
sportskeeda.com "black-clover-334-spoilers-reveal-lucius-soul-magic". The attribute_* pages and the soul_wisps / bind / harvest / ascension /
chill / spirit_drain / ward pages have no anime source; they follow the mod's code and descriptions.

Not happy with: thin seen from behind at long range: spirit_drain's flight, soul_bind's pulse, the soul_cut blade far down the line.
First-person view and movement were not checked (the film only has cameras behind and beside the caster).

# Soul Magic drawings, wiring

Class: `HqSoul.java` (package vfx.client.flow, all 16 pages of book_soul, the Ultimate included). Rows: `rows.txt`.
It replaces the earlier 15-page `SoulSpells.java` hand-over.

Figures (made in Blender from `models.py`): `assets/anime_multiverse/paint_figures/`. Picture: `tex/magic_kit_draft.png`
(painted by `pictures.py`).

Needs code (nothing done, looks only would stay as they are):
- attribute_bolt: the extra "+cast@24:18" flies on after the orb hits a foe (it only stops at walls).
- soul_harvest / soul_ascension: the SOUL_FX3 that the wisp props and the harvested souls send is not tagged, so it keeps the shared look.
- attribute_guard: the cloak keeps the direction you looked at when you cast it.
- paladin_conversion / paladin_recall only send the book's small circle and are not drawn.

Sources: blackclover.fandom.com/wiki/Soul_Magic (blocked, search summaries only); comicbook.com "black-clover-soul-magic-new-type-explained";
sportskeeda.com "black-clover-334-spoilers-reveal-lucius-soul-magic". The attribute_* pages and the wisps / bind / harvest / ascension /
chill / spirit_drain / ward pages have no anime source; they follow the mod's code and descriptions.

Not happy with: Soul Flame Bolt and Spirit Drain are small from behind near the end of their range; Soul Ascension's columns crowd
the first-person view before the blast. Movement, sound, feel and multiplayer were not checked (stills only).

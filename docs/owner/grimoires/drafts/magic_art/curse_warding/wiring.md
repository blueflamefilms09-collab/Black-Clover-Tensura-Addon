# Curse-Warding Magic drawings, wiring

Class: `HqCurseWarding.java` (package vfx.client.flow, all 17 pages of book_curse_warding, the Ultimate included). Rows: `rows.txt`
(the earlier rows plus the Ultimate). It replaces the earlier `CurseWardingSpells.java` hand-over.

The look: curses are writing. Two painted tapes of invented glyphs (bare light writing, and writing on an ink band) are wound, laid,
snapped shut and unwound. Palette: pale violet, white and ink, which now matches the book's own colour (C08AFF).
Figures (Blender, `models.py`): the veiled singer, rune maw, shears, heart, charge, ward stone, control bar, mirror frame.
The glyphs and tapes are painted by `models.py` into the same sheet.

Needs code (nothing done, looks only):
- unbound_slave: the control bar and collar stay where the foe stood; the zone has to follow the held target.
- curse_transfer, malevolent_femcantation, hex_eater: cords, singer and maw are drawn at the point sent and do not follow a moving target.
- exploding_life: the swelling circles are sent every 10 ticks at the target's place and jump with it.

Sources: as in the earlier hand-over (`.github/wiki/curse_warding_magic.txt`, `spell_exploding_life.txt`, `spell_decaying_world.txt`,
web search summaries for Malevolent Femcantation and Unbound Slave). The other pages are the mod's own. Japanese wiki not used.

Not happy with: quickening_curse, undying_curse and mirror_ward are on the caster and show little in first person (the view stays free);
exploding_life's swell is small next to its blast. Stills only: movement, sound, feel and multiplayer were not checked.

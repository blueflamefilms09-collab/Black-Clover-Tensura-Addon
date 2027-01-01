# Slash Magic wiring

`SlashSpells.java` (extends MagicArt, 17 pages), `rows.txt`. ultimate_slash is not drawn here.

## Figures and pictures
- `assets/anime_multiverse/paint_figures/slash_scythe.txt`: blocky scythe, built in Blender (`models.py`), joints haft and head. Used by death_scythe and reaper_field.
- `tex/magic_kit_draft.png`: its texture (the kit sheet PaintFigure is given; it takes the last KIT slot). No other painted picture.
- Worn forearm blades (SLASH_BLADES, forearm_blades and edge_guard) are left to TimeArms as today.

## Needs code
- Hide the old props for these pages, or they draw beside the new ones: SLASH_1 (slash_wave, lunatic_slash, ripper_dash afterimages) and SLASH_2 (death_scythe).
- The forearm blades' melee hit (SlashBook.onIncomingDamage, SLASH_FX3 14 ticks) is sent outside a cast, so it keeps the old look; it wants a small cut on the target.
- edge_guard: when an attacker is cut back, a short cut on the attacker.
- lunatic_slash: the ten drawn sickles use fixed angles; the server's bolts are random. A cast for each bolt would match them.
- hamstring_cut: the trail is sent for the full 38 blocks and runs on after the bolt has hit; it should end with the bolt.

## Sources
- `.github/wiki/slash_magic.txt`, `.github/wiki/spell_death_scythe_lunatic_slash.txt`.
- WebSearch summaries of the English wiki's Jack the Ripper / Slash Magic pages (the page itself answered HTTP 402).
- The mod's own descriptions and code (SlashBook, SlashWorks, pages15/Batch6). The eleven Batch6 spells are the mod's own, drawn from their descriptions.

## Not happy with
- Shots that fly straight away from the caster still end up small at the far end; the start shapes and the trails carry them (severing_line least changed).
- hamstring_cut from far to the side (38 blocks in the film) is only a row of small teeth.
- Hits seen from behind are mostly covered by the target itself (hamstring_cut, cross_slash, crescent_salvo).
- reaper_field: a scythe can stand large at the edge of the view.
- Checked only in the film tool, not in the game.

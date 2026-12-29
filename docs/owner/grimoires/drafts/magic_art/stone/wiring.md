# Stone Magic: wiring

- Class `HqStone.java` (package `com.newuniverse.nusmp.vfx.client.flow`), art name `stone`, book `book_stone`; rows in `rows.txt` (16 pages; `ultimate_stone` is new this round: marks and hovering blocks 0..160, monoliths strike at about 170, one 8-tick darkening).
- Figures: `assets/anime_multiverse/paint_figures/stone_*.txt` (25, built by `models.py` in Blender; own stone-brick, mossy, chiselled, rune and granite block textures).
- Picture: `tex/magic_kit_draft.png` is the figures' sheet (the kit slot, `NAMES.length - 1`). No own-picture slot used.
- `stone_wall`: the page places real temporary stone bricks, so the drawing only dresses them (courses slamming in, merlons, end towers, rune lines, mason's mark). The preview has no real blocks, hence the open middle.
- A zone is drawn at most 14 wide, so `colossus_stampede` draws its own lane at 1.57 times that (22 blocks, as the server hurts).

## Needs code
- `stone_sentinel`: the construct's tick-sent smash and turned-shot bursts are not tagged and keep their old look; the construct itself stays with its own painter.
- `attribute_guard`: the armour shatters at 180 ticks; the guard effect can last up to 270, the server would have to send the duration.
- `attribute_domain` silence, the slows and the pillar lift: no effect is sent on a struck target, so there is no mark on the foe.

## Sources
- Search summaries of blackclover.fandom.com/wiki/Stone_Magic and /wiki/Stone_Rain (the pages answered HTTP 402). None of the 15 pages is a spell of the series; they are drawn from the mod's description and code.
- `docs/attributes/stone_rebuild.md`, `docs/magic/pages15_batch4.md`, `EarthFamilyBooks`, `EarthKit`, `ElementBook`, `Pages15Kit`. No `.github/wiki` page for Stone Magic.

## Not happy with
- `attribute_cut` and `granite_lance` run along the look line, so from behind much of them sits behind the caster.
- `attribute_field` is small at 8 blocks; the dust of `boulder_drop`'s second impact is faint.
- `stone_skin` is now quiet (scales pass, shoulders, chest, fists and shins stay); being stone on a body it is still the closest to `attribute_guard`.
- The other 15 drawings are the earlier draft unchanged.
- Not seen in a game: movement, night, first person, real wall blocks at a slant, several players.

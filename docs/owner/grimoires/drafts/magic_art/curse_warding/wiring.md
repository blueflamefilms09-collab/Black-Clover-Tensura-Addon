# Curse-Warding Magic drawings (CurseWardingSpells, book_curse_warding)

## Files
- `CurseWardingSpells.java` (16 pages; `ultimate_cursewarding` is left to the other system), `curse_warding.sheet`, `rows.txt`.
- Figures (Blender, `models.py`, all on `tex/magic_kit_draft.png`): curse_warding_chanter, curse_warding_eater, curse_warding_shears, curse_warding_heart, curse_warding_charge,
  curse_warding_stone, curse_warding_bar, curse_warding_frame (`assets/anime_multiverse/paint_figures/`). No own picture; the eight rune signs are drawn by code.
- Palette: ink black, wine, crimson, rose, bone (from the talisman reading of the name; no violet-green of Curse Magic, no gold of Sealing).

## Needs code
- unbound_slave: the control bar, strings and collar stay where the foe stood; the zone has to follow the held target.
- curse_transfer, malevolent_femcantation, hex_eater: cords, singer and maw are drawn at the point sent and do not follow a moving target.
- exploding_life: the swelling circles are sent every 10 ticks at the target's place and jump with it; a followed effect would be smoother.
- book colour: `castCircle` of this book is still pale violet (C08AFF) and does not match the new palette.

## Sources
- `.github/wiki/curse_warding_magic.txt`, `spell_exploding_life.txt`, `spell_decaying_world.txt`.
- Malevolent Femcantation, Unbound Slave: web search summaries (Black Clover Wiki navigation; moegirl page on Megicula; a sportskeeda article). The fandom magic page itself refused the fetch.
- curse_warding_strike, hex_eater, curse_cleanse, rune_step, curse_transfer, mirror_ward, ward_circle, undying_curse: the mod's own, drawn from `CurseWardingArts.java`.
- spell_severing_curse, quickening_curse, detonation_hex, rune_field: the mod's own (`docs/magic/pages15_batch5.md`).

## Not happy with / not seen
- Nothing was seen in the game, and no first-person view was rendered.
- From straight behind, shots to 12 blocks still shrink once they are far off; the side strings, wakes and left-behind marks carry them.
- curse_cleanse burst and the hex_eater bite read smaller from behind than from the side.
- The Exploding Life blast is a heap of cubes with little smoke; it could be more fiery.

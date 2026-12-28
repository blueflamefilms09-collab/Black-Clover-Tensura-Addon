# Flame Magic, second half (class FireTwoSpells). The table of effects is rows.txt.

Files: `FireTwoSpells.java`, `assets/anime_multiverse/paint_figures/fire2_*.txt` (lion, lion head, fist, bat, from `models.py`), `tex/magic_kit_draft.png`.
Bursts sent from the feet are lifted one block by the drawing code. Not drawn: ultimate_fire.

## Needs code
- grand_slam: the burst at each ball's real hit point (the server sends one 18 blocks out, hit or not; the row draws it there).
- soul_chain_deathmatch: the chain keeps its first two ends while caster and foe move; send both entity ids so it follows them.

## Sources
anibase.net (Magna Swing; fr Leopold Vermillion), blackclover.fandom search summaries (Soul Chain Deathmatch, Prison Kill Buckshot), en and ja wiki search summaries,
manga ch. 371 summary (Excelitius Leonum, unconfirmed), docs/magic/pages15_batch1.md (original pages). Purgatory forms and Hellfire Incarnate: names only, shapes are our own.

## Not happy with
- From straight behind, the far halves of the flame rope, the soul chain and the four-way spiral are hidden by the caster.
- Purgatory's burst and Abyss's whirlpool fill the caster's own view for their first second.

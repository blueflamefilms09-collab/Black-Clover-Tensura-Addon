# Anti-Magic (class AntiMagicSpells, sheet antimagic.sheet)

`rows.txt` replaces the old table (14 pages). `black_form` has no row: worn form, the Demon Mode armour is its model.

**Assets.** `assets/anime_multiverse/paint_figures/antimagic_*.txt` (made by `models.py`). The two textures are in draft slots: give `tex/magic_own_draft.png` (made by `paint_own.py`) and
`tex/magic_kit_draft.png` their own names, append both to `MagicMesh.NAMES`, and point `RAG` and `KIT` in the class at them (today `NAMES.length - 2` and `- 1`).

**Figures and pictures used.** `antimagic_*` paint figures (the three swords and others), the two draft textures above.

**Cost.** Faces per drawing at most about 1030 (barrier); barrage parts 258 cast and 144 burst, times 5. Rows add one effect per cast (hurricane, barrier). No damage or timing changes.

## Needs code
Nothing: the hurricane and barrier following effects are done by their rows.

## Sources
Public round-ups found by search: sportskeeda (Asta's attacks; chapter 316 Demon-Slasher), cbr (Demon-Destroyer), comicbook (Bull Thrust). The English and Japanese wiki technique pages
could not be fetched, so the looks of the canon pages rest on these and on general knowledge of the anime. The pages15 pages are original to the mod.

## Not happy with
Long flying cuts (Equinox, Infinite Slash, barrage) get small from behind the caster as they fly 20 to 48 blocks away. The hurricane fills much of the view for the caster himself for its 2 seconds.
Teleport pages (meteorite, bull, flight) move the caster to the end at once, so the flight part is for onlookers. Seen only in the offline film.

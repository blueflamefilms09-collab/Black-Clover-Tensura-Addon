# Corundum Magic: wiring

Class `CorundumSpells` (package `com.newuniverse.nusmp.vfx.client.flow`), 14 pages. Gem colours are fixed in the class (ruby, sapphire, lavender raw corundum); the book colour is not read.

## Files to take
- `CorundumSpells.java`
- `assets/anime_multiverse/paint_figures/corundum_{tower,rampart,closer}.txt` (cube models, built and painted by script in Blender: `models.py`, run with `build.sh`)
- `tex/magic_kit_draft.png` (the firm kit sheet those three models are painted on, read as `NAMES.length - 1`; merge it with the other lanes' kit sheets or rename it)

## Client and data
1. `MagicArts.ALL`: add `entry("corundum", CorundumSpells::new)`.
2. `assets/anime_multiverse/spell_arts.txt`: add the line `@ corundum book_corundum` (check the book's id) and under it the lines of `rows.txt`.

## Not drawn
- `gem_plate_armour`: worn form that already has a model; its forming flash and shard chips keep the old look.
- `ultimate_corundum`: drawn by the ultimate system.
- The Ideal Closer Fist's gauntlet is the game's own prop; only its forming and its blows are drawn.

## Needs code
- Ideal Closer Fist: the prop's impact effects (`CorundumSummons`, sent from the prop's tick) are outside the cast, so they keep the old look. Send them inside the page's `SpellArts` cast, then drop `+frontburst@24:40` from the row. Until then the drawn punch lands on tick 22 where the caster looked at cast, not on the real target.
- Ideal Closer: the armour follows the user but keeps the yaw of the cast; turn it with the body.
- Ideal Closer: the old `CorundumLayer` worn stone, if it still shows with the row, must be skipped while flowing magic is on.
- Gem Wall: the temporary red concrete blocks still stand inside the drawn pillars; make them invisible (barrier-like) while flowing magic is on.
- Cast circles (`MAGIC_CIRCLE`) stay as they are.

## Sources
- `.github/wiki/corundum_magic.txt` and `.github/wiki/spell_ideal_closer.txt` (copies of the English wiki): Ideal Closer is the only canon spell found; armour with a Y-shaped opening for eyes and mouth, larger body with its own limbs.
- Two English and one Japanese web search gave nothing more about Corundum Magic.
- All other pages are the mod's own ("original"): drawn from their description and code.

## Not happy with
- Seen from straight behind at 20 blocks, the flying shots end small; the start blocks, fire and crack trails carry them.
- Hits of Strike and Fracture still read stronger from the side than from behind (teeth of gem and the two crossed blades carry them from behind).
- Sapphire Salve's star and petals fill the lower part of the third-person view for two seconds.
- The Ideal Closer reads as a gem golem in halves around the caster; seen from the side it is narrow.
- Sapphire Lance from behind is one still six-blade star.
- Gem Wall seen edge-on is a single column.
- Not seen in the game: first person, night, motion, several players.

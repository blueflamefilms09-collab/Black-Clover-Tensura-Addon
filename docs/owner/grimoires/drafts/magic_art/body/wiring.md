# Body Magic: wiring

Class `BodySpells` (package `com.newuniverse.nusmp.vfx.client.flow`), 16 pages. Colours are fixed in the class; the book colour is not read.

## Files to take
- `BodySpells.java`
- `assets/anime_multiverse/paint_figures/body_{fist,arms,point,leg,rubble,heart,barrel,plate,ram}.txt` (modelled and painted by script in Blender: `models.py`, run with `build.sh`)
- `tex/magic_kit_draft.png` (the kit sheet those nine models are painted on, read as `NAMES.length - 1`; merge it with the other lanes' kit sheets or rename it)

## Client and data
1. `MagicArts.ALL`: add `entry("body", BodySpells::new)`.
2. `assets/anime_multiverse/spell_arts.txt`: add the line `@ body book_body` and under it the lines of `rows.txt`.

## Needs code
- Hardened Frame lasts 20 s but only one 28-tick effect is sent: a lasting plate form would need the server to send it again (or a worn model).
- Titan Form lasts 20 s: the giant arms show for the first 30 ticks and then only steam; a lasting worn model would need a new worn form.
- Body Compression: the barrel-forming effect is told from the hits only by its power (0.8); changing that number in the server code swaps the two drawings.
- FlowDraw (looks wrong): a burst of one of these drawings that follows an entity standing on the ground is lifted twice (a.y + 1, then translate 1 more).

## Sources
- Repo copy `.github/wiki/body_magic.txt` (names Body Compression among the spell pages); `docs/magic/basic_grimoires.md`, `pages15_batch7.md`, `page_counts.md`.
- Search summaries only: bclover.jp/character/dante.php, ja.wikipedia.org (Black Clover), sportskeeda.com/anime/who-dante-black-clover-explained, comikatu.jp. blackclover.fandom.com/wiki/Body_Magic answered "402 Payment Required".
- Canon says only that Dante reshapes, repairs and enlarges his body and grows limbs. No canon picture of any page was found: every drawing follows the mod's own description and server code.

## Not happy with
- Casts seen from straight behind are partly behind the caster; the rings carry them (Titan Strike's fist is small by the end of its flight).
- Rapid Barrage's fists show their wrists from behind and read as blocks more than fists.
- Tendon Sever: the cut in flight is a single blade and is nearly edge-on from straight beside it.
- Small hits (Rapid Barrage jab, Body Compression round) are still modest seen from 10 blocks.
- Body Compression's cubes (forming and hit) are plain flat-shaded boxes.
- Several pages share the pushed-air ring; they are told apart by what stands in it.
- Not seen in the game: first person, night, motion.

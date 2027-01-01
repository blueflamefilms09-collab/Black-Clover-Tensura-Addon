# Bubble Magic: what to take

## Files
- `BubbleSpells.java` -> `src/main/java/com/newuniverse/nusmp/vfx/client/flow/`
- `assets/anime_multiverse/paint_figures/bubble_shell.txt` (385 faces, scallop), `bubble_duck.txt` (72, bath duck), `bubble_soap.txt` (36, soap bar)
  -> `src/main/resources/assets/anime_multiverse/paint_figures/`
- `tex/magic_kit_draft.png` (512, the sheet of the three figures; read as `NAMES.length - 1`) -> give it its own texture entry
  (for example `magic_kit_bubble`) and change `KIT` to that index.
- `models.py` is the Blender (bpy) source of the three figures: `python models.py <out>`.
- `rows.txt` = the lines for `spell_arts.txt`; `bubble.sheet` = preview only.

## Client and data
- `MagicArts.ALL`: `entry("bubble", BubbleSpells::new)`
- `spell_arts.txt`: `@ bubble book_bubble` followed by the lines of rows.txt
- No server code, damage or timing changed. `castCircle` is left as it is.

## Needs code (server or art layer, none of it done)
- bubble_mines: the 200-tick `BUBBLE_FX2` of a mine is not cancelled when that mine pops, so its drawing stays where the mine was.
- bubble_barrier: the pop for each absorbed blow is sent from the damage hook outside a cast, so it keeps the old look; the client never learns how many layers are left (the four riding bubbles stay four).
- bubble_skin: the melee counter-pop sends no effect.
- bubble_ride: the client does not know the caster's motion, so the ridden bubble only follows him.
- Following bursts on a grounded entity are lifted twice by the art layer, so skin and ride are wired as zones.

## Sources
- `.github/wiki/bubble_magic.txt`, `.github/wiki/spell_bubble_refresher.txt` (copies of the English wiki pages).
- English wiki online (Bubble Magic, Paplo Espuma) refused the fetch (HTTP 402); web search summaries of those pages were used.
- The other spells are the mod's own: `BubbleBook.java`, `BubbleArts.java`, `docs/magic/basic_grimoires.md`, `docs/magic/pages15_batch2.md`. No Japanese page was needed or read.

## Not happy with
- Seen only in the preview film, never in the game: no movement, sound or first-person check.
- bubble_barrage flight, the captive pops and bubble_trap are small from far behind (the body of the caster covers the line of flight).
- foam_blind suds read as clumps of white lumps more than as wet lather.
- The scallop of bubble_refresher is blocky (Minecraft-like by choice); its bowl is flat, not cupped much.
- Several drawings sit close to the 2300 face limit (foam_blind, refresher, bath), so distant ones will be thinned by `some`.

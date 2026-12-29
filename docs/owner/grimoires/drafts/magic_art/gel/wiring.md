# Gel Magic: wiring

Class `GelSpells` (package `com.newuniverse.nusmp.vfx.client.flow`), 15 pages. Colours are fixed in the class (the lilac of the approved `GelFlow`); the book colour is not read.

## Files to take
- `HqGel.java`
- `assets/anime_multiverse/paint_figures/gel_{salamander,fist}.txt` (modelled and painted by script in Blender: `models.py`, run with `build.sh`)
- `tex/magic_kit_draft.png` (the firm kit sheet the two models are painted on, read as `NAMES.length - 1`; merge it with the other lanes' kit sheets or rename it)

## Client and data
1. `MagicArts.ALL`: add `entry("gel", GelSpells::new)`.
2. `assets/anime_multiverse/spell_arts.txt`: add the line `@ gel book_gel` and under it the lines of `rows.txt`.
3. `rows.txt` names no `MAGIC_CIRCLE`: Gel Flood's quiet floor ring keeps its old look, because `MAGIC_CIRCLE=hide` would also hide the cast circle.

## Needs code
- Sticky Salamander (both) should be one figure that follows the server's salamander. Today it is sent again every 4 ticks (drawn to join up, but it can overshoot a near foe and jump back).
- Gel Skin lasts 30 s but sends one 30 tick effect: a worn second skin needs a following effect for the whole buff.
- Gel Strike, Sticky Gel, Gel Mortar: the shot is drawn to full range even when the server's bolt stops sooner; send the real end.

## Sources
- `.github/wiki/gel_magic.txt`, `.github/wiki/spell_sticky_salamander.txt` (copies of the English wiki).
- Search summaries: blackclover.fandom.com/wiki/Sticky_Salamander, blackclover.fandom.com/wiki/Sally, anibase.net.
- The other 13 pages are the mod's own spells (no anime source) and follow the mod's description and code.

## Not happy with
- Seen from straight behind, every shot shrinks fast: Gel Strike, Sticky Gel and Gel Mortar rely on the burst at the hand and the gobs they leave along the way.
- Hits 10 blocks off read much smaller from straight behind than from the side.
- The wide pools (salamander's puddle, Gel Antidote) look greyish where the clear gel lies over grass.
- Gel Burst and Jelly Cocoon's shove pass close by the eye in the behind view.
- The huge salamander is about 5 blocks long, not larger, so it does not swallow the caster's view.
- Not seen in the game: first person, night, motion.

## This round
The earlier drawings are kept unchanged; class renamed to HqGel. New: ultimate_gel: gel gathers into one great slime that drops at about 150 and engulfs the field in a settling dome. Also: the flood's spring, breakers and the strike's fist no longer cover the caster's view. One 8-tick darkening at the strike. Earlier counts in the notes above (pages, 'all but the ultimate') are from before.

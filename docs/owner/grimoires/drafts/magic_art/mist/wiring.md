# Mist Magic drawings: MistSpells.java (15 pages), rows in rows.txt

## Figures and pictures
- `mist_double` (82 faces, 6 bones) and `mist_whale` (193 faces, 4 bones): Blender, `models.py`, files in `assets/anime_multiverse/paint_figures/`.
- `tex/magic_kit_draft.png`: the figures' picture (`take.py` renames it to the art's kit).
- No own glow picture.

## Needs code
- steam_ball: the Tensura projectile sends no VfxShape. The row flies a drawn ball 24 blocks from the eye (stops at a wall, not at a mob). To follow the real projectile and burst where it hits, the projectile needs to send cast/burst (both parts are drawn).
- mist_doubles: the doubles are drawing only; they are not entities and mobs cannot hit them.
- concealing_fog, sea_of_fog: the field's quiet MAGIC_CIRCLE ring is left as it is (hiding the shape would also touch the cast circle).

## Kept in the rows' assumptions
- `+front` on mist_cloak is expected to follow the caster and turn with the look; the cloak streams to -x.

## Sources
- Mist Magic (Foyal Migusteau: hides in mist, mist copies, compressed water bullets): web search summaries of public wiki pages. The fandom page itself answered HTTP 402 and was not read.
- `docs/magic/pages15_batch2.md`: mist_doubles, mist_bullets, concealing_fog canon; dew_needles, rolling_fog, chilling_haze, vapor_lance, morning_mist, mist_ambush, mist_cloak, sea_of_fog original.
- mist_veil, mist_step, mist_prison, steam_ball: the mod's own design (ElementBooks.java).

## Not happy with
- From behind the caster, hits 8 blocks away (prison, bullet, dew, steam) read small and partly behind the player.
- steam_ball and vapor_lance shots are mostly seen as their rings once far; the needles as their dropped dew.
- Fog puffs still show facets up close (concealing_fog most).
- sea_of_fog's whale is blocky and often only half in view from third person.
- concealing_fog (2160) and sea_of_fog (2142) are near the 2300 face limit; both are one per cast.
- Nothing was seen in a game.

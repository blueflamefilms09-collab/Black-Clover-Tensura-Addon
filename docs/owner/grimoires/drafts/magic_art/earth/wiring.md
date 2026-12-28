# Earth Magic

Class `EarthSpells`. Which effect is drawn as what is in `rows.txt`. Files: `EarthSpells.java`, `assets/anime_multiverse/paint_figures/earth_*.txt` (6 figures), `tex/magic_kit_draft.png`
(figure skins and the block tiles; the claw's stone is grey now). Art sources: `models.py` (Blender, `build.sh`).

The lines and the two walls are drawn in the zone part, turned to the look (`front`): the drawing lies on the ground at the caster's feet. The walls stand across the look from the effect's start point.
The Gnome Plate, sinkhole second blow, golem slam and boulder pieces are burst parts.

## Needs code
- earth_golem: the slam (`EarthConstructProps` tick) is sent outside the cast, so it keeps the old look; the two fists drawing (burst, p = power) needs the slam tagged. A recast also draws the birth heap where the old golem is dismissed.
- boulder_shot: the thrown Tensura projectile keeps its own renderer; the drawn flight breaks at 16 blocks or at a wall, not on the entity it hits.
- With a Gnome linked, its fist slam is an EARTHFAM_BURST sent during the cast: on claws it keeps its look, on rampage it is hidden by the row, on golem, armour and sinkhole it is drawn as that spell. The full Gnome's sigil (EARTHFAM_ZONE) likewise on sinkhole and claws if it is called.
- witch_hunter_claws, dirt_clod_seal: the drawing does not follow a target that can still be moved.
- ground_wall does not follow the caster (server sends it unfollowed).

## Sources
Giant King of Wisdom, March of Holy Fools: Black Clover wiki (web summary). Rampaging Mother Earth: Japanese web summaries. The rest: original.

## Not drawn
spirit_channeling, spirit_dive, ultimate_earth.

## Not happy with
Seen from behind at 9 to 11 blocks the sinkhole's mouth is still a low ring (the whirl above it carries it). The guardian's birth is a plain heap of blocks. Nothing was seen in the game.

## Seen in server code, not changed
- bug: `march_of_holy_fools` sends its `EARTH_RAMPAGE` from the eye along the look (only `EARTH_SPIKES` starts at the feet), so the old wave runs at head height.
- Its damage lands all 18 blocks at tick 0 while the picture travels.
- bug: `mud_wall_cliff`'s effect lasts 16 ticks for a wall that stands 160 (the row asks 30).

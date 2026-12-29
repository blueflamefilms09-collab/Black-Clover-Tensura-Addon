# Wiring (nothing here is done; no damage, range, cost, timing or text was changed)
Class HqCorundum, one picture: magic_kit_draft.png (cut facets, table, star stone, host rock). No figures from files, no Blender or Blockbench models: every gem and block is built in code. `tex.py` (delivered as models.py) paints the picture. This folder replaces the earlier draft.

**Canon:** only Ideal Closer (drawn from the research card's words, no picture seen). The other pages are the mod's own.

- ideal_closer: the suit follows the user for the whole 400 ticks with the yaw of the cast; in the caster's own view only the arms show.
- ideal_closer_fist: the drawn punch (row `+burst@22:40`) lands on tick 22 where the caster looked, not on a moving target.
- gem_wall: the real red concrete blocks still stand inside the drawn pillars; the drawn wall fills the caster's view as the blocks do.
- gem_armour / gem_plate_armour: nothing to see in the caster's own view (it is on the body).
- Darkening: fist blow and ultimate (at 130), 8 ticks each. None other. No memory per frame.
## needs code
* Ideal Closer Fist: send the prop's impact effects inside the cast, then drop `+burst@22:40`.
* Gem Wall: make the temporary blocks invisible while flowing magic is on.

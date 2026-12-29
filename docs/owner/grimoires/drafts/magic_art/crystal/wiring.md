# Wiring (nothing here is done; no damage, range, cost, timing or text was changed)
Class HqCrystal, one picture: magic_kit_draft.png (clear facets, growth lines, sparkle, geode rock). No figures from files, no Blender or Blockbench models: every crystal is built in code. `tex.py` (delivered as models.py) paints the picture. This folder replaces the earlier draft.

**Canon:** only the Crystal Scope helm (research card's words, no picture seen). The other pages are the mod's own.

- crystal_scope: the helm sits on the burst point (head); the caster sees only two small glints at the edges. It lasts the 30 ticks the server sends (40 in the row), not the 400 ticks of the buff.
- crystal_tide: drawn as `front` with size 14, the tide's reach.
- crystal_armor: nothing to see in the caster's own view but motes.
- grand_prism: the charging gem hangs high before the caster during the wind-up.
- Darkening: cannon beam and ultimate (at 150), 8 ticks each. None other. No memory per frame.
## needs code
* Crystal Scope: send the helm for the buff's full time if it should stay on the head.

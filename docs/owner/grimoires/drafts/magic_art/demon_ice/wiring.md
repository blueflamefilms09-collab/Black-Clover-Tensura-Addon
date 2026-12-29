# Wiring (nothing here is done; no damage, timing or text was changed)
Class HqDemonIce, all 16 pages. Models paint_figures/demon_ice_{giant,comet,link}.txt + tex/magic_kit_draft.png (Blender, models.py; the same script paints the ice with pic.py). Keep the sheet whole and unfiltered (nearest).

How the ice is made: real crystals with flat sides, no two alike, each side lit for itself; black and deep at the foot, pale at the point, white on every edge. Ice never fades here: it shoots up a little too far in 1.6 ticks, stands still, and breaks or sinks.

- **shards / fangs**: the first bolt of the volley draws all of them (`!`), so the fan does not follow a hit on a single shard.
- **demon_ice_wall**: the slabs stand round the 24 real blocks for their 200 ticks and hide them; if the blocks go earlier, shorten `front:200`.
- **demon_ice_body**: follows the caster, does not turn with the body, so nothing is worn: a skin closes from the feet up (0-6), bursts at 9, afterwards only frost at the feet. The caster sees nothing in the middle of the view.
- **demon_ice_shatter**: cracks run for 4.5 ticks, then the burst (blow 5). The damage is at 0. The second hit of absolute zero (power 1) uses the same picture; power above 1.3 draws only the ring that runs out.
- **demon_ice_comet**: the real meteor (`demon_ice.black_comet`) still falls on top of the drawn one: skip one of the two.
- **ultimate_demonice**: `+front~s:272`: the frozen one rises behind the caster from tick 58, eyes at 92, fists at 181; spires break from 225 on. If the cast breaks off, the usual packet ends it.
- blow(): shatter 5, comet 0 (burst only), zero 58, ultimate 181.

## Sources
Card demon_ice in magic_cards/A.md, repo wiki copy (.github/wiki/demon_ice_magic.txt), docs/design/devil_pack/magic_lilith.json. No named spell is known: names and forms are the mod's own. Colour in the source not found; black ice with white edges is the mod's choice. The giant is an own design, no character.

## Seen in still pictures only
Movement, sound and feel in the game were not seen. Behind the wall the caster looks straight at ice (as with the real blocks).

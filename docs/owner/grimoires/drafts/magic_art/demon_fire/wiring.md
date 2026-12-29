# Wiring (nothing here is done; no damage, timing or text was changed)
Class HqDemonFire, all 16 pages. Models paint_figures/demon_fire_{claw,gate,throne}.txt + tex/magic_kit_draft.png (Blender, models.py; the same script paints the pictures of the fire with pic.py). Keep the sheet whole and unfiltered (nearest).

How the fire is made: a surface of knots is drawn twice with the same picture coordinates, below the glow, over it the black, eaten away a little further. So each tongue has a burning edge, and the fire goes out by being eaten along its licks, not by fading.

- **Demon burn** sends DEMON_FIRE_FX3 with power .35 once a second. Bursts below .5 (bullets: below .38) draw only six small tongues on the body.
- **soul_scorch**: burst turned to the caster's look; the claw rises behind the foe and shuts at tick 6, the soul leaves from tick 6 on.
- **black_flame_pillar**: the column stands up at tick 18 of the zone, like the damage.
- **demon_fire_apocalypse**: every burst is one falling pillar; it needs 2 ticks to reach the ground.
- **ignition_blast**: the fuse is short: 1 tick of drawing in, then the blast.
- **ultimate_demonfire**: `+front~s:262`, the throne stands behind the caster (turned to the look at the start), waves at 170, 180 and 190. If the cast breaks off, the usual packet ends it.
- **cinder_rebirth**: wings only in the burst, behind the back; the caster does not see them in the first person.
- flame_body and black_flame_veil follow the caster and are lower in the caster's own view.
- blow(): pillar 18, rebirth 1, ultimate 171.
- hellfire_wave: the server hits 16 blocks (4 x 4), the page's text says 12. Not mine to change.

## Sources
Repo wiki copy (.github/wiki/demon_fire_magic.txt), docs/design/devil_pack/magic_nahamah.json; search summaries of the English wiki and articles on chapter 290 (black fire that burns anything, a barrage of flame bullets, a twister, a body that turns to flame, an oversized arm, wings of flame). No named spell is known, so names and forms are the mod's own. Japanese pages were not opened.

## Seen in still pictures only
Movement, sound and feel in the game were not seen.

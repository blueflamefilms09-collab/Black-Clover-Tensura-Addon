# Star Magic: wiring (rows in rows.txt, 22 pages)

## Install
`StarSpells.java` to `vfx/client/flow`; `entry("star", StarSpells::new)` in `MagicArts.ALL`; `assets/anime_multiverse/paint_figures/star_*.txt` (9, Blender, `models.py`) to the same path; `tex/magic_kit_draft.png` as `magic_kit_star.png`, add it to `MagicMesh.NAMES` and point `KIT` at it.

## Needs code
- comet: the hit arrives as STAR_MAGIC like the flight (`ElementBook.identity`), so `cast!` hides it and there is no drawn hit. Let comet's MAGIC_CIRCLE_EXPLOSION through unchanged.
- quartile_scutum, quintile_atrum_scutum: the wall is drawn 4 blocks ahead, not at the real pane (the stars' centroid), and stays if the pane breaks early. Send one tagged effect from eye to pane centre (power = width / 6 or / 8).
- star_shot, twinkle_dart, comet: the flight is drawn full length even when it hits early.
- meteor_swarm: the MeteorEntity still draws itself beside the new strike.
- quartile_hasta, quintile_atrum_hasta: the old STAR_LINK lines between the real stars and the old small hit flash are left on purpose (no row).

## Sources
Fandom pages Star_Magic, Quartile_Flagellum, Quartile_Scutum: search summaries only (pages answered HTTP 402). Other canon pages as marked in `docs/magic/pages15_batch1.md`, not checked on the wiki. The rest designed from name and description.

## Seen in the server code
- bug: Black Neverland's text says "8 blocks wide", `StarNeverlandRules.RADIUS` 8.0 makes it 16 wide; `StarFx` caps power at 4, hence `STAR_DOME=zone*2`.

## Not happy with
From behind, twinkle_dart's and comet's flight get small after the launch; supernova's ground star and spikes are flat shapes and large around the caster; zones at the aim point look small at distance. Film tool only: no game, no first person.

# Star Magic drawings: wiring

Class `StarSpells` (19 pages). Rows tested: every part asked for draws, none reaches the mesh limit (most: 1266 faces).
Left (not drawn): star_shot, twinkle_dart, star_chain. Skipped: ultimate_star.

## Install
- `StarSpells.java` to `vfx/client/flow`; in `MagicArts.ALL`: `Map.entry("star", StarSpells::new)`.
- `assets/anime_multiverse/paint_figures/star_*.txt` (9 files) to the same path under `src/main/resources`.
- `tex/magic_kit_draft.png` as `magic_kit_star.png`, add `"magic_kit_star"` to `MagicMesh.NAMES`, and in `StarSpells` set `KIT = MagicMesh.picture("magic_kit_star")`.

## Ready lines for spell_arts.txt (same as rows.txt)
    @ star book_star
    starfall STAR_MAGIC=zone*3
    constellation STAR_MAGIC=cast MAGIC_CIRCLE_EXPLOSION=burst*3
    comet STAR_MAGIC=cast! MAGIC_CIRCLE_EXPLOSION=burst
    star_shield SPIRIT_AURA=hide +burst*2:200
    supernova STAR_MAGIC=zone*3
    star_seed STAR_NODE=cast
    star_beam STAR_MAGIC=cast
    orbit_barrage STAR_MAGIC=cast MAGIC_CIRCLE_EXPLOSION=burst*3
    stardust_field STAR_MAGIC=zone*3
    meteor_swarm STAR_MAGIC=zone*3
    never_never_land STAR_MAGIC=zone*3.1
    quartile_flagellum STAR_WHIP=cast STAR_MAGIC=cast MAGIC_CIRCLE_EXPLOSION=hide
    star_conjunction STAR_CONJ=cast STAR_MAGIC=cast
    quartile_scutum STAR_LINK=hide +cast@4:100
    quartile_hasta STAR_LANCE=cast
    black_neverland STAR_DOME=zone*2
    quintile_atrum_scutum STAR_LINK=hide +cast@4:140
    quintile_atrum_hasta STAR_LANCE=cast
    quintile_atrum_flagellum STAR_WHIP=cast MAGIC_CIRCLE_EXPLOSION=hide

## Figures and pictures
Modelled in Blender (`models.py`): star_gold, star_night, star_anti (the three kinds of constellation star), star_imp (little star creature),
star_rock (comet head), star_ember (meteor), star_tip, star_tipn (spear heads), star_moon. One kit sheet. No own picture.

## Needs code
- comet: the hit reaches the client as STAR_MAGIC, like the flight. In `ElementBook.identity` let comet's MAGIC_CIRCLE_EXPLOSION stay as it is (or send it directly). Until then the line above draws the flight and no hit.
- quartile_scutum, quintile_atrum_scutum: the wall is drawn 4 blocks ahead. The real pane stands at the stars' centroid: send one tagged effect from the eye to the pane centre, power = width / 6 (quartile) or width / 8 (quintile), ticks = pane life. The drawing also stays if the pane breaks early.
- comet: the flight is drawn the whole way even when it hits early.
- never_never_land: the drawing stays where it was cast.

## Sources
- Fandom pages Star_Magic, Quartile_Flagellum, Quartile_Scutum: search summaries only (the pages themselves answered HTTP 402). They give Yuno as the user of Star Magic, not William Vangeance (World Tree Magic).
- quartile_hasta, never_never_land, star_conjunction, black_neverland, the quintile spells: canon as marked in `docs/magic/pages15_batch1.md` and the code; not checked on the wiki page.
- starfall, constellation, comet, star_shield, supernova, star_beam, orbit_barrage, stardust_field, meteor_swarm, star_seed: designed from name and description.

## Not happy with
- Seen only in the film tool: no game, no first person view, no Fast/Fabulous graphics.
- From behind the caster the zones at aim (starfall, meteor_swarm) and star_shield look small.
- constellation's hit is mostly thin lines; comet's flight hides partly behind the caster after the launch.
- supernova's ground rays and spikes are plain flat shapes, and they fill the screen near the caster.
- black_neverland's rods cross the view of the caster inside the dome.

## Seen in the server code
- `StarFx` caps power at 4, so STAR_DOME arrives as 4 although the radius is 8 (hence `*2`).
- Black Neverland's text says "8 blocks wide"; `StarNeverlandRules.RADIUS` 8.0 makes it 16 wide.
- `ElementBook.identity` turns a bolt's trail and burst into the same shape (all star bolts).

## Added: star_shot, twinkle_dart, star_chain
No new models or textures (uses GOLD_STAR and the class's own flat stars). Rows are in `rows.txt`:
```
star_shot STAR_MAGIC=cast MAGIC_CIRCLE_EXPLOSION=burst*3
twinkle_dart STAR_MAGIC=cast MAGIC_CIRCLE_EXPLOSION=burst*2
star_chain STAR_MAGIC=cast
```
Needs code: star_shot and twinkle_dart hits are sent through `b.impact`, not through `ElementBook.identity`, so they arrive as MAGIC_CIRCLE_EXPLOSION (the rows expect that). The flight is drawn to its full length even when it hits early. star_chain sends no hit.
Sources: star_shot: `docs/magic/basic_grimoires.md` (the mod's own page); twinkle_dart, star_chain: original (`docs/magic/pages15_batch1.md`).
Not happy with: twinkle_dart is thin from 10 blocks and small behind the caster after the launch flash; from behind, star_chain's wrap round the foe hides behind the caster's own body.

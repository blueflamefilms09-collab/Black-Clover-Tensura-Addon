# Sandstone: wiring

Class `SandstoneSpells` (15 pages). Rows: `rows.txt` (checked with `test/RowsCheck.java`: 15 rows, 0 bad). Ultimate skipped.

## Files to take
- `HqSandstone.java`
- figures `assets/anime_multiverse/paint_figures/sandstone_*.txt` (from `models.py`, Blender, block pixel textures): block, cube, chunk, stele, dart, drum, capital, pylon, obelisk, wall, cell, lid, tile, tile_sun, tile_temple, quarry, plate, band, tasset, pauldron, shellseg, sphinx
- `tex/magic_kit_draft.png` (the figures' sheet) and `tex/magic_own_draft.png` (grit grain, from `grain.py`)

## Told apart by length (change a number in the server, change it here)
- attribute_bolt, sandstone_hurl: burst 16 = seal at the caster, 20 = hit.
- sandstone_leap: 16 = take-off, 24 = landing, 20 = nothing.
- sandstone_sphinx: 22 = guardian forms (the prop's own first burst, so it stands where the sphinx is), 26 = an earlier sphinx falls (dismiss), 16 = seal, 18 = claws.
- grit_slash: the cast circle comes through as a `cast` from feet to eye (length under 2) and draws nothing.

## Needs code
- sandstone_sphinx rise: the drawn sphinx (about 6 blocks long, shown three quarters on, 22 ticks) is far larger than the standing prop; hide the prop while it plays or make the prop this figure.
- sandstone_sphinx: the claw burst (18 ticks) is sent from the prop's tick, so it is not tagged; tag it to draw my three gashes.
- sandstone_sphinx: the standing prop is the old model; my `sandstone_sphinx` figure could replace it.
- sandstone_prison: the cage prop (old model) grows with big targets (scale 0.9 to 2.4) and can end early if the target dies; my cell is one size (about 2.1 wide) and always lasts 132 ticks. Draw it from the prop, or follow the target and its scale.
- attribute_bolt, sandstone_hurl: the flight is drawn to full range and does not stop at the hit.
- attribute_guard: the drawing lasts 180 ticks; the Resistance can last up to 270.

## Server code noticed (not faults in damage)
- The descriptions of attribute_domain and attribute_guard say the Dune Plate forges on the body; `EarthKit.flash` / `armour` put no armour on.
- l_sandstone.txt points attribute_* at AirBook / VineArts; the real pages are in `EarthFamilyBooks`.

## Sources
- Variable Hardness Prison: English Black Clover wiki, page "Variable Hardness Prison", through search summaries only (the page itself answered HTTP 402). `.github/wiki` has no sandstone page.
- All other spells: the mod's own (EarthFamilyBooks, pages15/Batch4); designed from name and description.

## Not happy with
- From straight behind at 8 to 14 blocks the prison, the flying bolt and the bolt's hit are small: the caster covers the middle.
- sandstone_slabs: the drawn wall is straight; on a diagonal look the real blocks under it stand in steps and may poke through. It hides the real sandstone blocks for the whole 8 seconds.
- attribute_guard reads more as stacked stone plates than as worn armour (it cannot turn with the body).
- Seen only in the preview tool, not in the game.

## This round
The earlier drawings are kept unchanged; class renamed to HqSandstone. New: ultimate_sandstone: a tomb of walls, obelisks and a stepped roof builds round the field and caves in at about 180. Also: tumbling blocks are no longer drawn within 3.4 blocks of the viewer's eye. One 8-tick darkening at the strike. Earlier counts in the notes above (pages, 'all but the ultimate') are from before.

# Glass Magic (GlassSpells)

## Figures and pictures
No models and no new textures. Every pane, splinter, window, tower, flower and the pixel sword is built in GlassSpells from the shared SOFT and MOON textures. Nothing was made in Blender or Blockbench. Rows are in rows.txt.

## Needs code
- verre_epee: the 600-tick sword cannot follow the hand or the yaw (a turned zone is fixed when sent), so it orbits the caster; a held glass sword needs a figure on the hand.
- verre_epee: the cut from the sword's melee hit is sent outside the cast, so it is not tagged and keeps the old look.
- verre_detection: the server search radius can exceed 14, the zone size is clamped to 14.
- glass_wall: the drawing lasts 160 ticks to match the temp blocks; if the server changes the wall's time, change the row.
- le_chateau_de_verre: the drawn wall is a circle, the real glass blocks sit on the block grid.
- ultimate_glass: left out on purpose.

## Sources
- Repo wiki copies: glass_magic.txt, spell_verre_d_tection.txt, spell_verre_fleur.txt, spell_le_ch_teau_de_verre.txt.
- Verre Epee (glass sword): anibase.net Hamon Caseus page, seen as a search result.
- The mod's own pages (code and docs/magic): glass_strike, shard_volley, glass_lance, pane_step, prism_barrier, glass_shatter, shard_rain, crystal_carapace, lens_flare, glass_wall, stained_glass_field.

## Not happy with
- Glass Strike and Shard Volley are still light from the side at long range: small splinters on a long path.
- Hit marks of the repeated small cuts (volley, lance, chateau) are small from 15 blocks.
- glass_wall is seen edge-on in the film from behind, because the server sends it as a line across the view; in the game it stands in front of the caster.
- Only the film tool was used; nothing was seen in the game, so movement, first person and several casters at once are unchecked.

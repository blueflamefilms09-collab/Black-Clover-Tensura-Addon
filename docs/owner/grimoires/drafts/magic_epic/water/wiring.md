# Water Magic, high quality pages (HqWater)
Figures made in Blender (models.py): water_dragon 467 faces, water_fin 22, water_valkyrie 625, water_lance 131. Torn pieces and the running water are painted by cards.py. Pictures: tex/magic_kit_draft.png (figures and pieces), tex/magic_own_draft.png (running water). Rows: rows.txt (not tested by a tool here). WaterFilm.java and WaterStage.java are only for the films: do not copy them into the mod.

## Needs code
- roar: `cast` ends with the flight, the crash comes from the server's own burst at the hit. The dragon's drawing goes straight to the first aim point; the real shot homes, so on a moving target head and hit can lie apart.
- roar: the cast needs about 5 ticks after the hit for the dragon to break up; if the game stops drawing at the flight's end, send the flight time + 5.
- sea_dragons_nest: the server sends nothing when it swallows a shot. HqWater.prey (angle, height angle, tick) shows it in the film; a small packet with the place would do it in the game.
- valkyrie_dress: HqWater.armR / armL / hand are static and only fed by the film. In the game the arm pieces must take the limb's angles of the player who is drawn, best as a worn layer of the player model; the zone must follow the player and turn with the body. Until then only one fixed stance is right.
- valkyrie_dress: the present Valkyrie form layer must be off while this one is drawn, or both show.
- roar: the server still spawns the `WaterProps.dragon` entity; do not spawn it while this drawing is on.
- camera shake and colour change are done by the film, not by these drawings.

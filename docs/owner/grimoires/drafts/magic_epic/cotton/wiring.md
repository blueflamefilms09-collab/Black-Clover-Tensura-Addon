# Needs code / to check in the game
- rows.txt is written after the brief's form, not tried out.
- The old sheep and cloud entities are still shown beside the drawings: hide them for these three pages.
- sleeping_sheep_strike: a cast needs its length: the distance to the foe the server picked (up to 18, 14 without one). Send that, and point the cast at the spot below the foe. The blow is at tick 22, as on the server.
- sleeping_sheep_strike: the drawn sheep is wider than the server's reach. At 13 blocks it lies about 10 long and 7 wide, the hit has radius 2.2: foes under its flanks are not hurt. Damage was not touched; the owner may want to decide.
- The sheep grows with the distance (width about 0.6 of it, at most at 12 blocks), so it never lies on the caster.
- sheep_cook: 110 ticks at radius 1.5, the cooks stand at twice that. The heal is at once on the server, the drawn food comes from tick 17 on.
- sheep_bondage: 100 ticks; tied at tick 22, the server holds for 80. If the foe is freed or dies earlier, stop the drawing. The foe must stand still from tick 8 on, else the thread winds round nothing.
- The thread's end is held at a guessed place in first person until the limbs are handed over (HqCotton.hand).
- Models: nine Blender models, sheet tex/magic_kit_draft.png (1024 x 1024), figures in assets/anime_multiverse/paint_figures/cot_*.txt.

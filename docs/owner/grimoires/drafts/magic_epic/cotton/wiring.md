# Needs code / to check in the game
- rows.txt is written after the brief's form, not tried out.
- The old sheep and cloud entities are still shown beside the drawings: hide them for these three pages.
- sleeping_sheep_strike: a cast needs its length: the distance to the foe the server picked (up to 18, 14 without one). Send that, and point the cast at the spot below the foe. The blow is at tick 22, as on the server.
- sleeping_sheep_strike: the drawn sheep is wider than the server's reach. At 13 blocks it lies about 10 long and 7 wide, the hit has radius 2.2: foes under its flanks are not hurt. Damage was not touched; the owner may want to decide.
- The sheep grows with the distance (width about 0.6 of it, at most at 12 blocks), so it never lies on the caster.
- sheep_cook: 110 ticks at radius 1.5, the cooks stand at twice that. The heal is at once on the server, the drawn food comes from tick 17 on.
- sheep_bondage: 100 ticks; tied at tick 22, the server holds for 80. If the foe is freed or dies earlier, stop the drawing. The foe must stand still from tick 8 on, else the thread winds round nothing.
- The thread's end is held at a guessed place in first person until the limbs are handed over (HqCotton.hand).
- Models: fifteen Blender models, sheet tex/magic_kit_draft.png (1024 x 1024), figures in assets/anime_multiverse/paint_figures/cot_*.txt.

## The fourteen other pages
- cotton_cloud: drawn as a zone that follows the riders, y = 0 is the seat. It needs to hang on the ridden cloud and turn with it, last as long as the cloud (300 ticks; the row says 100) and the old cloud must be hidden. With up to four seats look whether nobody sits inside the head. HqCotton turns nothing itself: the head looks along +x.
- fluffy_sheep_cushion: one drawing at radius 6 round the caster; friends that stand further out than 4 blocks are inside its body, not in the bed. The cushion must not turn with the caster's view.
- cotton_ball_toss: the ball flies 1.6 blocks a tick as the shot does; if it hits something nearer, stop the cast there and start the burst.
- lamb_charge: the drawn dash takes about 4 ticks for 8 blocks, along the caster's way at the start. The cast must stay where it began while the caster moves.
- wool_volley, sleepy_sheep_parade: the server sends one drawing for each of its five shots; one cast draws all five, so only the first may start it. The parade's sheep come down one after the other (ticks 5 to 30), the server's shots all arrive at once: the damage comes before most of the sheep. The hop bursts are hidden for the parade for that reason.
- wool_wall: the drawn wall is put round the real white wool blocks (2.5 ahead, 4 wide, 3 high). Look whether they flicker through each other; the drawing is 160 ticks, like the blocks.
- drowsy_wool_mist: the pillow lands at tick 4, the server hurts at tick 0. The rest of the drawing (to 60) is longer than the 24 ticks sent.
- cotton_meadow: the four percent come every 20 ticks; the husks open at the same beat. If someone breaks the spell off, stop the zone.
- ultimate_cotton: only the long zone (dur over 45) draws the land; the small echo zones draw nothing. The burst belongs to the release and must be sent once, not for each of the three pulses. It pulls foes in: they are drawn standing in the wool, up to their knees or hips.
- None of this was seen in the game.

## Second round: Dreamland, Cushion, Volley; tufts in first person
- All wool is a step whiter and cooler in the shared sheet. The other films still show the older, warmer wool.
- wool_volley: five balls with threads, one hit after the other (still one cast for all five shots). The foe is drawn wrapped to the chin; the wrap is only a drawing, the server's slowness was not changed.
- fluffy_sheep_cushion: a curled sheep, its ear reaches into the caster's own view at the left edge.
- ultimate_cotton: head at the left behind the rim, mobile at the right, hills low and outside. Nothing stands across the middle.
- drowsy_wool_mist, cotton_meadow: tufts and a lamb at the edges of the caster's own view, drawn only while HqCotton.hand is set (first person). In the game nothing of it shows until the limbs are handed over.

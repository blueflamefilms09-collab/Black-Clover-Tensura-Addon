# Notes: shared icon kit

- **The art is scripted.** Every icon is painted by local Python code (Pillow, numpy). No image model, no online tool, no hand painting, not made in Blender or Blockbench.
- Preview only. Nothing in `src/` was changed and nothing here has been seen in the game.
- Our own drawings. The three My Hero Academia sets were studied for method only: big subject, dark outline, small scene, pixel-exact faces. No drawing, character or file of theirs is used.
- Samples: `hollow_dead_star_bolt` (Extra, still), `phase_dancer` (Unique, 16 frames), `hollow_collapse_of_the_hollow_sun` (Ultimate, 16 frames).
- The Moonblade Dancer follows his proposed new look (not approved yet): purple ponytail, red band, gold and violet blades. The Sovereign follows her current skin and card: lavender hair, indigo robe, gold circlet. If a look changes, change its `Look` line and run the script again.
- Wiring, only after the owner's yes: the mod already has a player for moving skill icons (`client/veldanava/AnimatedIcons`, list `IconStrip.EXTRA`). It wants a still picture at `textures/skill/<id>.png` and the strip next to its `.mcmeta` at `textures/skill/extra/<id>_anim.png`. Our strip goes there; pick one good frame as the still.

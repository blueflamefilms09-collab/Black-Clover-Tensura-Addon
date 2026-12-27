# Eclipse Queen icons: what each one shows

PREVIEW ONLY, waits for the owner's yes. Drawn after the new look (`../../eclipse_queen/look_details.png`): white parted hair, deep brown skin, white eyes with a dark lash and a gold lower edge, gold mark on the brow, gold crown with a tall crescent each side, rays and a clear crystal, the black sun with a burning rim behind the head, black gown edged in gold. All eight share one sky: slate above and a burning band along the horizon, as in a real total eclipse. No violet, no black hole.

| Skill id | Kind | Picture | Best still (0-15) |
|---|---|---|---|
| `totality_falling_phase` | Extra, still | A half moon comes down on a foe, its dark side cracks, pale and black chips fly | - |
| `totality_shadow_dial` | Extra, still | A stone and gold sundial from above; the black shadow of its pointer has swept round (grey behind it) and reached a foe | - |
| `totality_sliver_shield` | Extra, still | A gold sickle in five pieces takes a blow in front of them, two bits chip off | - |
| `totality_between_two_lights` | Extra, still | The black disc slides over their face like a lid; one shining eye is left | - |
| `totality_court_of_the_black_sun` | Unique, 16 frames | Gold rays stand up as a court (0-5), the black sun comes down as its roof (4-7), light climbs the rays (7-11), all sinks back (12-15) | 8 |
| `totality_keeper_of_the_phases` | Unique, 16 frames | The moon over their open hand goes from new to full (8) and back | 5 |
| `totality_hidden_sun_reign` | Ultimate, 16 frames | Eyes shut, small sun (0-2); it grows, the eyes open (3-5), the rim bursts into fire (6-8), they reign (9-12), it goes back to sleep | 10 |
| `totality_the_light_returns` | Ultimate, 16 frames | Totality (0), one bead becomes a diamond ring (1-5), the dark slides off (6-8), day comes back to them and two friends (9-13), the dark returns | 7 |

## Notes
- The art is scripted: local Python (`make_icons.py` on the shared `../_kit`). No image model, not painted by hand, not made in Blender or Blockbench. Not seen in the game.
- Left out: the sceptre is on none of the icons; the court shows six rays instead of eleven (each needs 3 pixels and a gap).
- No BEFORE pictures: the mod has no icons with these ids.
- Weak spots: at 16 pixels Sliver Shield and Hidden Sun Reign become mostly gold, and the foe of Shadow Dial is a red dot. In The Light Returns the queen is only 5 pixels wide.
- Rebuild: `python make_icons.py`. `python make_icons.py frames.png` also writes every frame large.

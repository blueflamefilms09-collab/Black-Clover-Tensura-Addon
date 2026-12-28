All 46 sounds are built: the 42 attacks plus bow_rain_draw, bow_rain_loose, bow_briar_draw and bow_briar_loose. **Nobody has listened to any of them.** They were checked by measurement and spectrogram only, so whether they sound right is still open.

**Files**, all in /home/user/Black-Clover-Tensura-Addon/docs/owner/art/follower_rework/v3/sounds/
- `ogg_sr6/<id>.ogg`: 46 files, 1307 KB in total, 28 KB on average, 47 KB the largest. Names are the ids from KitRowsSr2.java.
- `recipes_sr6.py`: all recipes and their tick lengths.
- `make_sounds_sr6.patch`: the change to make_sounds.py. Apply it in that folder with `patch -p1 < make_sounds_sr6.patch`, then run `python3 -B make_sounds.py sr6 [id ...]`.
- `make_sounds_sr6.py`: the already patched copy. Delete it once the patch is applied. `make_sounds.py` itself is unchanged.
- `sounds_fragment_sr6.json` and `lang_fragment_sr6.json`: 46 entries each. The keys are `follower.<id>`.
- `report_sr6.txt`, plus `sheets_sr6/` with `big_6.png` and `sheet_1.png` to `sheet_3.png` (spectrograms with the landing ticks marked).
- `src/`: 42 new short clips. `LICENCES.md` has a new section with a line for each.
- Demo: /tmp/claude-0/s/477939591718/scratchpad/sr6/sounds_demo_sr6.mp3 (34 s). The order is Fireside Stand, Bramble Volley, Lantern of Dusk, Iron Bloom, Overcharged Orb, Fogline Shot.

Nothing was written in `src/main`, and there were no git writes.

**Sources**
- The 42 new recordings are all from BigSoundBank. Each sound's own page says CC0, and I checked every page.
- They include a kettle, match, grate hinge, pruner, scissors, wicker, two single music-box notes, a spring, switches, a mains hum, sparks, rain, splashes and a crow.
- The CC0 clips already in `src/` were used too, plus the script's own synthesis.
- The lullaby tune is original. No ElevenLabs, no paid service, no uploads, nothing from games.
- freesound.org's robots.txt disallows its search pages and disallows ClaudeBot from the whole site, so I took nothing new from there.

**Measured on the finished ogg files: 46 files, 0 problems**

| Check | Result |
|---|---|
| Loudness | -16.0 to -16.2 LUFS (existing files about -16.1) |
| Peak | -1.55 dB at most, no clipping |
| Attack of the blow at the marked landing tick | within 7 ms for all attacks; about 25 ms early for the two bow releases |
| Loudest 150 ms of the attacks | starts within 2.5 ticks of a landing tick |
| Start | no silence longer than 60 ms |
| Sharp band (2.5 to 6 kHz) | highest share 0.30, below the 0.35 of the existing set |

I rebuilt two existing sounds with the patched script and they came out identical to the byte.

**Still weak**
- **Heron:** its call is a slowed crow, because I had no free heron recording. It may still sound like a crow.
- **Crossbow:** it is made from longbow strings, a circuit-breaker click and a rope. There is no real crossbow recording.
- **Moth wings:** they are fluttering satin and bird wings.
- **Ironvine:** this is the brightest family. Garden Shears is the sharpest file, so listen to it first for harshness.
- **Tonal moves:** Fireside Stand, Iron Bloom and the Dusk Acolyte moves hold one long low tone that could feel droning when repeated.
- **Secondary beats:** some of these (coil arcs, trellis panels, basket opening, orb nut, lantern rings) follow the unfinished effect code in the scratchpad. If those times change, the matching recipe lines need changing. The landings follow kits_sr6.md.
- **Variants:** there is one version per attack, so frequent ones such as Thorn Riposte will repeat exactly.

**Found in passing, not fixed:** the first set's own build stops on a check, because `wtree_the_tree_goes_home` is in FollowerFx.java's table but has no recipe in `recipes.py`. The SR6 build is not affected.

Not tested in the game: distance, stereo, several followers at once, or whether the game loads the fragments.

---

IRONVINE (class IronvineMoves, models IronvineModels): all seven attacks are built, filmed and looked at. One is over budget: creeping_runner, about 890 quads against the 800 limit.

FILES
S = /tmp/claude-0/s/477939591718/scratchpad/sr6/ironvine
E = /home/user/Black-Clover-Tensura-Addon/docs/owner/art/follower_rework/ironvine
- S/follower/magic/IronvineMoves.java (MOVES has all 7 ids)
- S/follower/magic/IronvineModels.java (written by the Blender script)
- S/paint/magic_kit_ironvine.png (128x128) and S/paint/magic_sign_ironvine.png (256x256); both are used
- E/effects/: riposte.py, basket_guard.py, trellis_step.py, garden_shears.py, creeping_runner.py (has FOES), wreath_of_blades.py, iron_bloom.py. iron.py is the shared pose helper, not a move; the bake must not treat it as one.
- E/kit/: models.py, models.blend, paint.py
- S/clips/<move id>.mp4 (7 clips, 960x540), S/clips/sheet.png (7 rows x 5 moments), S/times.json
- S/tmp/ holds only my work files (test pictures, a daylight copy of the film tool, the check program) and can be ignored.

PEAK QUADS (checked every quarter tick from 0 to len+1, from three eye positions, with -1 to 3 foe places)
| Move | Peak | At tick | Length / lands |
|---|---|---|---|
| ironvine_iron_bloom | 1012 | 22 | 70 / 22 |
| ironvine_creeping_runner (3 foes) | 881 (888 in the clip) | 19 | 46 / 14 |
| ironvine_basket_guard | 783 | 13.75 | 44 / 12 |
| ironvine_trellis_step | 610 | 13 | 30 / 8 |
| ironvine_wreath_of_blades | 510 | 24.75 | 42 / 9, 24 |
| ironvine_riposte | 340 | 9.25 | 24 / 5, 9, 13 |
| ironvine_garden_shears | 326 | 11.75 | 34 / 12 |

In that same check all positions and texture coordinates were finite, and every move draws nothing at tick 0, at len and at len+1. All seven poses bake without errors, with no python solids.

MADE IN BLENDER (script run headless, saved as models.blend)
Three rose petals, leaf, left and right shear blades, rivet flower, trellis diamond, trellis frame, iron spike, earth clod, thorn.
Not from Blender: the vines, runners, rose stem and wreath ring are iron tubes built in Java from the painted bark, so they can grow. All light is Java ribbons and sigils. Both pictures are painted by paint.py.

LOOKED AT
- Dusk stills from at least two sides for every move, plus stills from close to the caster's own eyes and stills on a bright-day background.
- Riposte, Trellis Step and the Iron Bloom thrust burned out white when seen along the blade. Their light is now dimmed for anyone looking along the lane. I re-checked Riposte and Trellis Step from the eyes afterwards, but not the Iron Bloom thrust.

STILL WEAK
- garden_shears: the shears are flat, so from some low front angles (around yaw 30) they are nearly edge-on and read as a line.
- creeping_runner: the spike is slender, so a foe standing on it hides its lower half. I made it about 1.4 times taller so tip and leaves show above the head.
- basket_guard: from the caster's own eyes the near canes are thick across the view. The game's FOLLOW fade should soften this; the film tool does not show that fade. The small rivet flower on top looks slightly detached.
- trellis_step: from the caster's own eyes there is little to see after the third panel, because the falling diamonds are behind you.
- iron_bloom: the rose is about as wide as a cart and hides a foe standing at its centre.

FOR THE ONE WHO MERGES
- trellis_step slides its panels backwards by an assumed run of 8.6 blocks between ticks 7 and 16 (method `ran`). If the real dash is shorter or blocked by a wall, the panels will appear to drift. Tune that one number.
- RULES.txt says to pass `keep=effect` to pose.py. That ends in endless recursion, so I left it out.

Skipped or not checked: nothing was run in the real game, so the dash match, the FOLLOW fade, sound and multiplayer are unseen; the MP4s were rendered but only stills were looked at, so smoothness of motion is unchecked.
Risk: creeping_runner's quad overrun with three foes, and the assumed dash distance in trellis_step. No git writes, nothing uploaded or bought.
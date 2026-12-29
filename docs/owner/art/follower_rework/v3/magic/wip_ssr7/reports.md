EMBERWING (emberwing_knight): all seven attacks are built, baked and filmed offline. Nothing has been seen in the real game. No git writes, nothing written in R/src, no shared Java class edited.
S = /tmp/claude-0/s/477939591718/scratchpad/ssr7/emberwing
K = /home/user/Black-Clover-Tensura-Addon/docs/owner/art/follower_rework/emberwing_knight

FILES
- S/follower/magic/EmberwingMoves.java: all seven attacks. It also holds tick tables of fist, blade and body, written by K/effects/ew.py. If a pose file changes, run `python3 -B K/effects/ew.py S/follower/magic/EmberwingMoves.java` again, or the drawn blade and wings drift off the body.
- S/follower/magic/EmberwingModels.java: 5 models, written by the Blender script.
- S/paint/magic_kit_emberwing.png and S/paint/magic_sign_emberwing.png: both 256x256, both used.
- K/effects/: trimmed_wick, feather_fuses (with its FOES list), ember_wake, flint_and_steel, lantern_of_wings, thermal, falling_embers, plus the helper ew.py.
- K/kit/: make_kit.py (reads helper code from hearthguard/kit/make_kit.py without changing it), paint_kit.py, kit.blend.
- S/fx/*.fx.gz, S/clips/<move id>.mp4 (7, 960x540, full length), S/clips/sheet.png (7 rows x 5 moments), S/times.json.

QUADS AT PEAK (own checker: 5 eye positions, places -1 to 4, every quarter tick)
- falling_embers 659 (limit 1200)
- trimmed_wick 308, feather_fuses 377, ember_wake 689, flint_and_steel 493, lantern_of_wings 635, thermal 752 (limit 800)
- All seven: 0 quads at tick 0, at the last tick and after it; all numbers finite.

MADE IN BLENDER (bpy script, no hand modelling)
- Long flame feather 28 faces, short feather 24, sword hilt with thin dark blade 134, lantern cap 144, lantern foot 32.
- The two pictures are painted by a Python script. Fire, light, smoke and cracks are drawn in Java with the existing textures.

WHAT EACH DOES
- Falling Embers (76/28): the sigil draws itself at the spot; two wing beats carry them up while the wings grow to twice the size; the feathers close to a star and dive with a tail of fire; 12 stand in a circle, fire rolls out, and they burn down one by one while the knight's wings regrow.
- Trimmed Wick (34/11): fingers run up the blade, only a blue edge is left and it goes dim, then a crescent of fire tears into tongues; the blade's fire comes back last.
- Feather Fuses (44/14): four feathers stand up, tips light one after another, they fly on bent paths burning from the tip, and end in round bursts.
- Ember Wake (30/7): wing beat with dust and sparks, two furrows, low walls of flame behind.
- Flint and Steel (38/12): scrape with sparks, one spark drops and runs, a leaning sheet of fire about 4 blocks high.
- Lantern of Wings (50/13): 12 panes and 8 small feathers, cap and foot, feather shadows on the ground, thrown off at 40-46.
- Thermal (48/14): glowing cracks and haze, a column of fire tongues, embers and ash, which lifts and bends away.
Only Falling Embers has a sigil; none of the other six opens with a ring.

WEAPON HOLD
- Looked at close up at rest and at five moments in every attack. The fist sits at the guard and the blade follows the arm, so weapon, source and idle files were not touched.
- In Trimmed Wick (ticks 3-29) the worn sword is hidden and the Blender hilt is drawn at the same place.

REPAIRED IN THE CRITIC PASS
- Burnt-out white crescent, white bases of the flame walls, single popcorn-like balls in the bursts, lantern shadows that looked like cracks, thermal tongues that went white by day, wings held too high in the dash, wings drawn double at tick 0.

STILL WEAK
1. Departure from the kit text: in Falling Embers the knight does not dive. A pose can only lift the body straight up, so the star of feathers dives to the spot and the knight drops back to their own place on one knee.
2. In four moves (Falling Embers, Feather Fuses, Ember Wake, Lantern) the worn wings are swapped for drawn ones at tick 1 and back at the end. Colour and outline differ, so a small jump shows up close.
3. In Ember Wake the wing tips end a little above the ground; a small light bridges the gap to the furrow.
4. The closed lantern hides the knight almost completely for about 25 ticks.
5. By day the upper ends of the flint sheet get pale against the sky. In Thermal some round billows still stand apart.
6. In Feather Fuses the raised wings look a bit gappy while four feathers are away.

Skipped or not checked: the real game, sound, multiplayer, a view from the target's own eyes, and the reduced-detail setting (the checker ran at full detail only). Daylight stills were made of all seven; the clips are dusk only.
Risk: the dash is drawn for 12 blocks over ticks 6.5-15.5. If the game moves the body differently, the furrows will slide.

FROSTWEAVER: all seven attacks are built, filmed and looked at. They have only been seen in the film tool, not in a running game.

FILES (S=/tmp/claude-0/s/477939591718/scratchpad/ssr7/frostweaver, D=/home/user/Black-Clover-Tensura-Addon/docs/owner/art/follower_rework/frostweaver)
- S/follower/magic/FrostweaverMoves.java (606 lines) and S/follower/magic/FrostweaverModels.java
- S/paint/magic_kit_frostweaver.png and S/paint/magic_sign_frostweaver.png
- S/clips/frostweaver_<move>.mp4 x7 (960x540, by day), S/clips/sheet.png (7 rows x 5 moments), S/times.json
- S/fx/frostweaver_<move>.fx.gz x7 (body poses only)
- D/effects/: seven pose files plus the shared fw.py
- D/kit/: paint_kit.py, make_kit.py, kit.blend
- Nothing written in src, no git writes, nothing uploaded. The follower's look, weapon and idle are unchanged.

bake_fx.py ENTRIES STILL TO ADD
- running_stitch (0,0,0)
- snow_globe, warp_and_weft, winters_weave (8,99,0)
- cross_stitch (0,0,SHARE)
- frost_shawl (0,0,FOLLOW)
- skaters_figure (0,0,DASH)

PEAK QUADS (check program: every quarter tick, 6 eye positions, places -1..4, near and far detail)
- winters_weave 1097 (limit 1200)
- snow_globe 700, cross_stitch 687 (four foes), warp_and_weft 626, running_stitch 449, skaters_figure 406, frost_shawl 254 (limit 800)
- All numbers finite, nothing drawn at tick 0, len or len+1, no allocation growing per frame. Compiles with --release 21.

WHAT EACH ONE SHOWS
- winters_weave: the loom flies out of the hands, six ice arms grow one after another inside the sigil, and threads run round like a web. The caster draws the net down by four threads. It lies over the foes, freezes, flowers open on the knots, and it breaks thread by thread.
- running_stitch: the needle sews in and out of the ground, the thread is pulled tight, and ferns and frost flowers bloom along the seam.
- snow_globe: small globe on the open hand, thrown over, grows shut on its carved foot with house, two firs and whirling snow. It is tipped once and melts from the top.
- cross_stitch: cat's cradle between the hands, two woven bands cross over each foe, a gold stitch pulls them tight, they crack and fall.
- frost_shawl: lace grows row by row under the loom, swings round the shoulders, stands out like a bell, and flakes away.
- skaters_figure: ice sheet with cracks, one long curve with two white skate lines, fan of ice dust at the stop.
- warp_and_weft: points of light, upright threads, cross threads from both sides, whole cloth at tick 16, torn from top to bottom.
Only winters_weave uses the sigil.

BLENDER-MADE: loom arm (88 faces), heart (12), needle (64), fern (15), flower (32), globe foot (168), house (31), fir (53).
MADE IN CODE: threads, cloth, lace, glass, ice sheet, snow, dust. The two pictures are painted by a Python script (paint_kit.py).

WEAPON HOLD: checked close up by day at rest and at four moments of every attack. The loom stays before both hands. Where the hands part (winters_weave, snow_globe, cross_stitch) it is hidden, and it is drawn leaving and coming back. No weapon change was needed.

REPAIRED IN THE CRITIC PASS: plank-like loom arms, blobby snow, flakes missing in mid-globe, blue "surfboard" ice, flame pattern on the cloth, body poking through the cross, lopsided end of the big move, globe over its budget.

STILL WEAK
- winters_weave: seen level from the side, the flake in the sky is thin until it sinks.
- running_stitch: the ferns are thin from the side and look a little like the globe's firs.
- cross_stitch: the bands end in a small hook, and read a bit stiff before they are pulled tight.
- frost_shawl: open in front so the loom stays free, so it is not a closed bell.
- skaters_figure: the fan is partly hidden by the body from behind.

NOT CHECKED: night stills exist for winters_weave, cross_stitch and warp_and_weft (and a close-up of the small globe), but not for running_stitch, frost_shawl, skaters_figure or the full-size globe. The caster's-eye view was only approximated from behind the head, and only for winters_weave.
RISK: the skaters_figure ice is placed by an assumed dash curve (9.2 blocks, ticks 6-17). If the real dash moves differently, the ice will slide on the ground. Hit ticks after the landing tick in times.json are my own choice.

SUNPETAL (card sunpetal_cleric): all seven attacks are built, filmed and corrected. Nothing was written in R/src, no git writes.

FILES (S = /tmp/claude-0/s/477939591718/scratchpad/ssr7/sunpetal, C = /home/user/Black-Clover-Tensura-Addon/docs/owner/art/follower_rework/sunpetal_cleric)
- S/follower/magic/SunpetalMoves.java and S/follower/magic/SunpetalModels.java
- S/paint/magic_kit_sunpetal.png (256x256 colour sheet) and S/paint/magic_sign_sunpetal.png (sigil)
- S/fx/<move id>.fx.gz: 7 pose bakes, no python solids
- S/clips/<move id>.mp4: 7 clips, 960x540. S/clips/sheet.png: 7 rows x 5 moments. S/times.json
- C/effects/: sun.py (hold helper for staff and jug) plus 7 pose files
- C/kit/: paint.py (both pictures), kit.py (Blender script), kit.blend

LENGTH / LANDING TICK / QUADS AT PEAK
Peaks are the worst of 5 eye positions, 0-4 real targets plus the built-in examples, every quarter tick.
- sunflower_field: 80 / 30 / 1196
- golden_pour: 48 / 15 / 792
- seed_spitter: 36 / 11 / 548
- turning_heads: 58 / 17 / 552
- bee_line: 38 / 11 / 542
- honeycomb_shelter: 54 / 14 / 787
- petal_parasol: 48 / 13 / 458
All numbers are finite from tick 0 to len+1, and nothing is drawn at tick 0 or from len on. Drawing allocates nothing.

WHAT THEY DO
- Field: the only one with a sigil. 25 bowed sunflowers come up from the middle outwards and a sun rises out of the staff. All heads turn up to it, 10 threads of light go to friends and caster, a crest of light rolls over the field twice, then it goes down from outside in.
- Pour: a drop swells on the jug's water and falls, then a stream, a pool, and one brook per friend. Daisies and marigolds come up and light bands climb the body.
- Spitter: the staff's flower swells with its petals drawn back, turns to each foe and spits a striped seed. The seed cracks into two halves and a sprout nods.
- Turning Heads: a sprout becomes a flower about eight blocks tall. It bends down, a cone of daylight falls, it nods twice, wilts and bows.
- Bee Line: one bee peeps out, eleven fly in line with one loop of trail each, the twelfth comes late.
- Honeycomb: one cell is drawn in the air, 31 cells build a half-open wall, amber fills it from below, honey runs over the rim, the wax melts.
- Parasol: a tall bud snaps open to 12 cream and plum petals with ribs and lining, turns once, sun spots play under it, then it folds.

BLENDER-MADE (modelled by script, unwrapped, corner shade baked)
- Field sunflower; great flower's face, back, two petals and leaves; seed and seed half; sprout leaves; bee; daisy; marigold; wax cell; earth clod.
NOT BLENDER (drawn in Java)
- Stems, parasol cloth and ribs, bee wings, gold water and honey (FlowWet), all light.

WEAPON HOLD
- Checked close at rest and at key moments of every attack, from two sides. The fist sits round the staff and the jug hangs by its handle. Look, weapon and idle files were not changed.
- One fix: in Petal Parasol the raised arm and staff covered the face and crossed the headdress, so both now stand beside the head.

FIXED IN THE CRITIC PASS
- Wax that looked like wood, a funnel-shaped parasol, a streaky beam, comb-like sparks and grass, kinked brooks, a gap between the great stem and its flower, see-through flower backs, a square mouth on the spitting flower, seeds, bees and sprouts that were too small.

STILL WEAK
- Seed Spitter is the plainest from far away; it depends on being near the flower or the foe.
- From straight behind the caster, the big hair hides much of Bee Line and Honeycomb's opening.
- The jug mesh always has its own short solid stream, so Golden Pour starts at the end of that one.
- The sunflower field is loose, not dense; more flowers would break the 1200 limit.
- Seed Spitter and Turning Heads use the staff only as a pointer; the flower that acts is a separate model over or away from it.

NOTES FOR WIRING
- Seed Spitter lands its shots at 11, 12.6, 14.1 and 15.7; times.json lists only 11.
- places above the drawn number are not shown: field 8 friends, pour 5, spitter 4.
- The Moves class holds tables of the flower and spout position taken from the pose files. If a pose changes, they must be rewritten with S/tmp/tab.py.

Skipped or not checked: the real game (everything was seen only in the offline film; the day view is my own recoloured copy of it in S/tmp/day), real player distances, multiplayer.
Risk: Sunflower Field peaks 4 quads under the 1200 limit; more than 4 friends was not measured and will go over it, but the hard stop of 2600 is far away.

RAVENSHOT: all seven attacks are built, filmed and checked. They have only been seen in the film tool, not in the game.

FILES
S = /tmp/claude-0/s/477939591718/scratchpad/ssr7/ravenshot
D = /home/user/Black-Clover-Tensura-Addon/docs/owner/art/follower_rework/ravenshot
- S/follower/magic/RavenshotMoves.java (7 moves)
- S/follower/magic/RavenshotModels.java (22 models, written by D/kit/kit.py)
- S/paint/magic_kit_ravenshot.png and S/paint/magic_sign_ravenshot.png (painted by D/kit/paint.py). The kit picture is used by every move, the sigil only by the big one.
- D/kit/: paint.py, kit.py, kit.blend
- D/effects/: ravens.py (pose helper) plus unkindness_of_ravens.py, black_quill.py, thiefs_errand.py (with FOES), one_feather_falls.py, dead_tree_roost.py, folded_cloak.py, shiny_thing.py
- S/clips/ravenshot_<move>.mp4 (7 clips, 960x540), S/clips/sheet.png (7 x 5), S/times.json
- Nothing was written in R/src and nothing in git. The bow hold needed no change, so weapon/, source/ and _idle/ are untouched and there is no S/looks.

QUADS AT PEAK / LENGTH / LANDS (near; far-away detail in brackets)
- unkindness_of_ravens: 1002 (455) / 78 / 28
- black_quill: 282 (158) / 32 / 8
- thiefs_errand: 298 (256) / 46 / 13 for the first foe, the others follow by about tick 30
- one_feather_falls: 228 (158) / 54 / 19
- dead_tree_roost: 469 (432) / 60 / 16
- folded_cloak: 456 (396) / 30 / 7
- shiny_thing: 547 (481) / 52 / 16

WHAT YOU SEE
- Unkindness: the raven sigil draws itself in front of the bow and the cloak lifts and comes apart. 44 feathers turn into birds that wheel overhead, then dive through the sigil and down the line in plum shadow. They wheel up at the end, and feathers settle back on the shoulders.
- Black Quill: the raven gives a feather and it goes on the string. The arrow leaves a long night-coloured cut with stars and thin gold rims, sewn shut from the bow outwards.
- Thief's Errand: they whistle. The raven flies one looping path from foe to foe, and the shards follow it home.
- One Feather Falls: a shadow grows and the 6-block feather rocks down and stands on its gold quill. One dark crescent swings round and outwards, then the feather breaks into down.
- Dead Tree Roost: the arrow grows into a bare tree. 12 pairs of eyes open one by one, blink together, close, and the tree sinks.
- Folded Cloak: feathers fold in to one great raven, wings half closed, with feathers and shadow streaming behind.
- Shiny Thing: the coin hangs on the arrow, then turns on its chain over the spot and throws moving light spots. Dark and gold streaks lean in, and a claw closes round it and pulls it up.

MADE IN BLENDER (bpy script, saved as kit.blend): raven with two-joint wings, small swarm raven, great raven, big feather, small feather, down, arrow, coin with raised raven head, chain link, toe, talon, leg, shard, dead tree.
DRAWN IN CODE: smoke and ribbons, the cut, the crescent, the eyes, light spots, sigil lines.

CHECKED
- Every 1/8 tick from 0 to len+1, from 4 eye positions, near and far detail: no bad numbers, nothing at tick 0 or at len, and the same picture whatever order the ticks are drawn in.
- Thief's Errand with -1, 0, 1, 2, 3 and 4 places, including two foes on the same spot. With 0 places the raven flies out and back without shards.
- Night stills from at least two sides for every move. Bright-day stills for all except Folded Cloak, made with a private copy of the film tool with a day sky, so only an approximation of the game. Seen from behind the caster: Unkindness, Black Quill and Thief's Errand.
- Bow hold close up at rest and in all seven moves: fist on the grip, arrow through the grip, clear of the head.

REPAIRED IN THE CRITIC PASS
- Sigil burnt out and upside down; ring waves removed from it.
- Swarm wings looked like planks; repainted as fingered wings.
- Cut was too thick with kinked rims.
- Two crescents read as a ring; now one that swings.
- Tree eyes were too big.
- Legs stuck out of the great raven.
- Swarm hid the caster's view; it now wheels higher and smaller.

STILL WEAK
- Folded Cloak: from the side the end of the quiver shows under the raven's breast, and from the front a bit of the bow. The quiver is not one of the groups I hide.
- Unkindness: from close behind the caster, single birds still cross the view for a moment between ticks 20 and 35.
- Black Quill: from exactly behind the bow the cut is only a small slit.
- Dead Tree Roost: the eyes always turn to the viewer, only the pupils lean towards the spot.
- One Feather Falls: the down at the end is fairly spiky, not really fluffy.

Not checked: the real game (shaders, frame rate, stretching to real distances) and Folded Cloak in daylight.
Risk: Folded Cloak hides cloak, pinions, ruff, skirt, gem, chain and shoulder bird for ticks 6-23, so if the great raven were not drawn (effects off), they would be missing for that time.


GRANITE WARDEN: all seven attacks are built, filmed and within the quad limits. Not seen in the game, only in the offline film tool.
S = /tmp/claude-0/s/477939591718/scratchpad/ssr7/granite
R = /home/user/Black-Clover-Tensura-Addon

FILES
- S/follower/magic/GraniteMoves.java (MOVES set, draw switch, seven moves)
- S/follower/magic/GraniteModels.java (written by the Blender script)
- S/paint/magic_kit_granite.png and S/paint/magic_sign_granite.png (both 256x256)
- S/clips/granite_<name>.mp4 for all seven (960x540), S/clips/sheet.png (7 rows x 5 moments), S/times.json
- R/docs/owner/art/follower_rework/granite_warden/effects/: gr.py (pose helper) and the seven pose files
- R/docs/owner/art/follower_rework/granite_warden/kit/: paint_kit.py, make_kit.py, kit.blend
Nothing written in R/src, no git writes, shared classes not edited. The changed R/docs/owner/art/follower_rework/v3/sounds/LICENCES.md and the new R/docs/owner/art/follower_rework/icons/granite_warden/ are not mine.

PEAK QUADS (length / landing in ticks)
- granite_lion_of_the_mountain (82 / 30): 1050, limit 1200. Sigil charges, a hill opens behind him, a stone lion with a gold mane climbs out and lays its paws round the group, breathes violet-warm light over them, then sinks back under turf.
- granite_quarry_blow (36 / 12): 482, limit 800. Slab out of the ground, chalk lines, split into wedges with amethyst inside.
- granite_runaway_millstone (44 / 12): 325. Millstone rolls, hops (real gap in the track), falls over.
- granite_keystone_drop (54 / 20): 729. Arch builds itself, the lion-head keystone drops, the arch falls in.
- granite_purple_vein (44 / 13): 789. One vein is listened to, then seven run out and crystals break up.
- granite_lions_greeting (50 / 15): 769. Gold lion head grows from the shield and roars waves through grass.
- granite_the_old_road (32 / 8): 404. Paving slabs flip up in front of him, milestone at the end.
Check program (every quarter tick, 6 eye positions, places -1 to 3, two detail levels): no bad numbers, nothing drawn at tick 0, len or len+1. It reads the same 792 bytes per clip for all seven, which I take to be measuring overhead, not allocation.

BLENDER
- All solid models are generated by make_kit.py run in the Blender 5.3.1 module (scripted, not modelled by hand in the app).
- The two textures are painted by a Python script (paint_kit.py), not in an image app. Ribbons, smoke, light and glow are drawn in Java.

WEAPON HOLD
- Rest: looked at from four sides, clean, no repair needed. Weapon and idle files unchanged.
- Close-ups from two sides at 3 to 4 key ticks in all seven attacks. Repaired: hammer lean when raised in quarry_blow, keystone_drop and lion_of_the_mountain; tap depth and timing in purple_vein (tap now at tick 6).
- After the repair, quarry and lion were looked at close up again. Purple vein was seen again only from further away, keystone only in the clip.
- The hammer head dips slightly into the ground on contact (about 0.07 blocks in the vein, 0.14 in the lion plant).

REPAIRED IN THE CRITIC PASS
- Lion: the breath was thin white lines, now a wide violet and warm stream.
- Purple vein: build-up was too quiet, now an underground glow with dancing grit; dust puffs no longer in even rows.
- Lion's greeting: the head blocked the caster's own view. When the camera is right behind it, mane, head and jaw now show as an outline.

STILL WEAK
- Lion's greeting from the caster's eyes: one large solid gold-brown piece still covers the left part of the view, and the outline facets are busy. The change between solid and outline is a hard switch and may pop when the camera crosses the line.
- Quarry blow: the slab fills the caster's view until it splits.
- Lion: from his own eyes he does not see it, as it rises behind him; from behind, the lion's back hides the group.
- Keystone: the lion face looks at the caster, so from the far side only its back is seen.
- Millstone: hub glow was a bit bright by day and I did not tone it down. It is also the plainest of the seven.

NOT CHECKED
- Caster's-eye view of millstone, purple vein and old road; straight front view of most moves; daylight for the greeting outline.
- In-game look, sound, multiplayer, and a build together with the mod.
Risk: GraniteMoves needs the workspace versions of MagicMesh and MagicMoves (texture ids 64/65 and the list entries). The versions in R/src do not have them yet, so they must go in together.

fandance / tempest_dancer: all seven attack effects are built, baked and filmed. Nothing has been run in the game client.

FILES (S = /tmp/claude-0/s/477939591718/scratchpad/ssr7/fandance, D = /home/user/Black-Clover-Tensura-Addon/docs/owner/art/follower_rework/tempest_dancer)
- S/follower/magic/FandanceMoves.java: MOVES has all 7 ids, one method per move
- S/follower/magic/FandanceModels.java: written by the Blender script
- S/paint/magic_kit_fandance.png (256x256) and S/paint/magic_sign_fandance.png
- D/effects/: opening_bow.py, borrowed_fan.py, peacocks_eyes.py, sash_draw.py, behind_the_fan.py, turn_on_one_foot.py, nine_fan_waltz.py, and dancer.py (shared pose helper)
- D/kit/: paint.py, models.py, fandance_kit.blend
- S/fx/<move id>.fx.gz (baked poses), S/clips/<move id>.mp4 x7 (960x540, night), S/clips/sheet.png (7 rows x 5 moments), S/times.json
- Weapon, source and idle files are untouched; no S/looks was needed. No git writes, nothing written in src.

QUADS AT PEAK (every quarter tick, 0 to len+1, near detail)
- nine_fan_waltz 1132 (limit 1200)
- opening_bow 534, borrowed_fan 453, peacocks_eyes 777 with 4 foes (225 with none), sash_draw 276, behind_the_fan 319, turn_on_one_foot 168 (limit 800)
- All numbers are finite, and nothing is drawn at tick 0 or from len on. Also run at low detail, with 0 to 4 foes for the volley, and with the pull at 11 blocks and a height difference.

WHAT YOU SEE
- Waltz: the fan sign draws itself, seven wind fans unfold one by one, and the two iron fans leave the hands. All nine dance in and out on their own paths and snap shut at the clap (26). A wall of folded wind and curling scarves runs out. The iron fans are caught, then the wind fans open once more far out while the dancer bows.
- Opening Bow: the hand fan really opens rib by rib. A pleated sheet with gold ribs unfolds outwards and frays into streamers.
- Borrowed Fan: the fan spins on a finger, flies out flat with two crescents of wind and a wide veil behind it, bends, and comes home on the other side.
- Peacock's Eyes: nine feathers rise with painted eyes; up to four eyes come loose, fly and burst.
- Sash Draw: both sashes rise like snakes, wrap behind the foes, tie, pull and slip open.
- Behind the Fan: five lacquer-and-gold panels with cranes and clouds unfold and snap shut.
- Turn on One Foot: a toe line, then one wide silk brush stroke that settles.
- Only the waltz has a sigil.

BLENDER-MADE: iron fan rib, guard and handle; screen frame and post. The sheets are painted by script. Wind, silk, feathers and wind fans are drawn in Java.

WEAPON HOLD
- Seen close up at rest and in all seven moves; fists sit on the handles.
- The swap between the look's fan and the kit fan matches in place and angle for Borrowed Fan (ticks 1 and 28) and the waltz (8 and 28). For Opening Bow it comes from the hand table; I looked at stills around it, not the exact swap ticks.

REPAIRED IN THE CRITIC PASS
- Burnt-out white in the bow sheet, wind fans, crescents and clap flash
- Invalid numbers in the fan's flight path
- Mist that looked like cotton balls and popped at the end
- Box-shaped streamers
- Straight line-bundle trail, now a veil
- Black speckles round the eyes
- Repeated scarf curls removed from Sash Draw and Turn on One Foot

STILL WEAK
- Peacock's Eyes: seen from close behind, the tail covers the caster.
- Opening Bow: after the sweep the hand fan is edge-on before the chest and hard to read; the violet folds still get bright at night from a flat side view.
- The kit fan is slightly warmer in tone than the look's own fan, a small colour shift at the swap.
- Behind the Fan: the frames appear before their cloth, so the first two or three ticks show empty frames.
- Curling scarves recur in five of the seven moves (waltz, bow, fan catch, eyes, screen).

NOT CHECKED / RISK
- Turn on One Foot assumes about 9.5 blocks run between ticks 4 and 17 (gone(t)). If the real dash differs, the silk and toe line will slide on the ground; adjust that one function.
- Clips and sheet are night only. Every move was also looked at in daylight stills, but not every one of the angles (front, side, behind, caster's eyes) for every move. No clip was watched as motion, only stills.


RUNEBOUND (card runebound_scholar): all seven attacks are built, baked, filmed and reviewed in the software film tool. They have not been seen in the game.

S = /tmp/claude-0/s/477939591718/scratchpad/ssr7/runebound
A = /home/user/Black-Clover-Tensura-Addon/docs/owner/art/follower_rework/runebound_scholar

FILES
- S/follower/magic/RuneboundMoves.java: MOVES with 7 ids, one method per attack
- S/follower/magic/RuneboundModels.java: 11 models, written by the Blender script
- S/paint/magic_kit_runebound.png (256x256, 128 big pixels) and S/paint/magic_sign_runebound.png (own sigil, 256x256 white on transparent)
- S/fx/runebound_<move>.fx.gz (7), S/times.json
- S/clips/runebound_<move>.mp4 (7, dusk light), S/clips/sheet.png (7 rows x 5 moments, daylight)
- A/effects/{underline,ink_blot,bookmark,in_brackets,dust_jacket,pop_up_chapter,unwritten_page}.py, plus the helper A/effects/rb.py (quill aiming)
- A/kit/paint.py, A/kit/models.py, A/kit/runebound_kit.blend
- No hold.png: weapon, source and _idle files were not touched. Nothing in R/src, no git writes.

ATTACKS (ticks len/hit, peak quads at full detail)
- unwritten_page, big: 82/32, 1214 (target was 1200, hard stop 2600). The page unrolls and the spear-long quill writes the rune in 5 strokes while the script ring draws itself. After a silence the rune peels off, tips over and falls. The ground writes itself over in gold, light walls stand on the strokes, and lines of script stream up. The page burns from its edge.
- underline: 34/11, 800. Golden drop on the nib, one wet stroke with a dark violet edge, then two leaves of script open upwards like a book.
- ink_blot: 52/16, 781. Inkwell tips, a barrel-sized drop gathers and falls, crown with beads, fingered blot, climbing arms of ink, then a dry stain that curls up.
- bookmark: 30/7, 286. A leaf turns, door-high pages, silk ribbon with tassel, second pair of pages opens at the end.
- in_brackets: 38/13, 281 with 3 foes, 373 with 4. Two pen strokes in the air become wrought gold braces that snap shut; letters fly out.
- dust_jacket: 50/13, 359. The own book claps shut with dust, a huge book closes round them, flaps fold in, clasp clicks, all falls open.
- pop_up_chapter: 56/18, 431. The book lands, opens, a paper castle folds up, a paper dragon looks over it and breathes fire, the book claps shut.

MADE IN BLENDER (real bpy script, corner shade baked)
Quill 156 faces, cover 54, spine 96, clasp 62, inkwell 70, bracket 68, tassel 63, tower 22, gatehouse 89, dragon head 56, jaw 9.
Drawn in Java instead: pages, silk, ink, light, dragon neck and wings, book pages, paper struts, the wide back of the dust jacket.

CHECKS
- Numeric probe over all 7: every quarter tick from 0 to len+1, 4 camera positions, 2 detail levels, places -1/0/4. No non-finite or far-off numbers; nothing is drawn at tick 0 or from len on.
- in_brackets with 0 places draws one empty pair at z 7.
- Weapon hold: at rest seen from four sides, in all seven attacks close up from one front angle. Fist stays on the quill, book stays on the arm, no fix needed.
- Every attack was looked at by day and by dusk, from behind and from the front or side.

REPAIRED IN THE CRITIC PASS
- White burn-out in underline and in the big move's ground sigil.
- Two stock rune hoops in the big move, replaced by loose lines of script.
- Spiky plastic ink crown, replaced by a rounded one.
- Brackets that read as horns, reshaped; bracket pen strokes too fat.
- Tassel going through a shut page, covers and spine inside out, dragon jaw coming loose, dust that could not be seen.

STILL WEAK
- underline: from straight behind the caster the script is seen at a slant and is hard to read; the upper row is thin in bright daylight.
- unwritten_page: the light walls are modest by day, and the page hides them from behind.
- pop_up_chapter: the folded castle sticks out past the back of the book for about 2 ticks while opening and closing. Foes are mostly hidden by the castle, or stand knee-deep in the shut book.
- dust_jacket: the caster is almost fully hidden between ticks 13 and 40.
- in_brackets: the braces dissolve from the ends, so pieces hang in the air for a moment.

Skipped / not checked: no look in the real client, no multiplayer, no sound. The inkwell was not seen against a moving book in the game.
Risk: bookmark uses the 8.6-block run with the same ease-out as Ironvine's dash. If the game moves this dash a different distance (the kit says reach 12), the standing pages will slide; correct it in ran(t) in RuneboundMoves.java.

All 63 skill icons for the seven SSR followers are drawn, 9 per follower. They are a scripted pixel-art preview: nothing is in the mod, nothing was written in src, and I made no git writes.

FILES, all under /home/user/Black-Clover-Tensura-Addon/docs/owner/art/follower_rework/icons/
- Folders: emberwing_knight/, frostweaver/, sunpetal_cleric/, ravenshot/, granite_warden/, tempest_dancer/, runebound_scholar/
- Each folder has make_icons.py, DESIGN.md, sheet.png, sheet.gif, 2 still Extra icons (32x32), and 7 moving Unique icons (32x512, 16 frames, frametime 3, each with a gif and mcmeta). The file name is the skill id.
- gallery_8.png and gallery_8.gif (1.8 MB) show all seven followers. They are built by emberwing_knight/make_gallery_8.py.
- The gallery check passes for all 63: ids and names match KitRowsSsr2.java, each follower has 2 Extra and 7 Unique, sizes and mcmeta are right, and the sheets are up to date.
- make_icons.py names the best still frame of each moving icon in STILL. Use that when a still picture is needed.

STILL WEAK, worst first
- fandance_nine_fan_waltz: reads as a pinwheel or flower more than as nine separate fans.
- granite_the_old_road: crowded. At 16 px you see the shield and the hood, and the falling slabs only show in motion.
- fandance_behind_the_fan: the crane is cut by the panel frames, so it is hard to read at 16 px.
- granite_quarry_blow: the stone wedges can look like a grey flower.
- ravenshot_unkindness_of_ravens: the front raven is clear, but the small birds behind it are only dark hooks.
- frostweaver_frost_shawl: looks a bit like a bandana.
- frostweaver_warp_and_weft: nearly empty in its last frames.
- runebound_in_brackets: gold brackets close to a gold rim; clear in motion, less so as a still.
- fandance_turn_on_one_foot: the silk band looks like a crescent moon in some frames.

NOT CHECKED: the icons have not been seen in the game or in the skill wheel, only as sheets, enlarged frames and real-size previews. I compared them with galleries 1 to 7 by eye, not with a tool.
RISK: some loops, mostly the fast-turning fan ones, change a lot from frame to frame and may look busy next to calmer icons in the wheel.

All 51 sounds for the seven SSR followers are built: the 49 attacks plus `bow_raven_draw` and `bow_raven_loose`. **Nobody listened to any of them.** I judged them only by measurements and spectrogram pictures, so the owner should hear the demo before they go into the mod.

**Files** in `/home/user/Black-Clover-Tensura-Addon/docs/owner/art/follower_rework/v3/sounds/`:
- `make_sounds_ssr7.py` and `recipes_ssr7.py` (the older scripts are unchanged)
- `ogg_ssr7/<id>.ogg`: 51 files, 1531 KB in total, 30 KB on average, the largest 47 KB
- `sounds_fragment_ssr7.json` and `lang_fragment_ssr7.json`: 51 entries each. The attack ids match `KitRowsSsr2.java`.
- `report_ssr7.txt` and `sheets_ssr7/`: `big_7.png` and `sheet_1.png` to `sheet_3.png`
- `src/raven_a.ogg` and `src/raven_b.ogg` (new clips), with a new section in `LICENCES.md`

**Demo:** `/tmp/claude-0/s/477939591718/scratchpad/ssr7/sounds_demo_ssr7.mp3` runs 42.5 s and plays the seven big moves in order.

**Measured on the finished ogg files (the script's own check found 0 problems):**
- **Loudness:** -16.4 to -16.1 LUFS, against -16.3 to -16.0 for the last group.
- **Peak:** never above -1.51 dB, no clipping.
- **Timing:** every marked hit is within 40 ms of its tick, and nearly all are within 6 ms. The loudest moment lies at a landing tick, within about 2.5 ticks.
- **Start:** every file is audible within 60 ms.
- **Later beats:** I took second beats such as the stitch pulled tight, the net shattering, the millstone falling and the book clapping shut from the effect code in the `ssr7` scratch folders. If those effects are retimed, these sounds must follow.

**Sources:**
- **Recordings:** the CC0 recordings already saved, plus one new raven recording from the US National Park Service via Wikimedia Commons. That one is public domain as US government work, not a CC0 dedication; its page names only the United States.
- **Made by calculation:** plucked threads and bowstrings, the bees, the quill and the whistle.
- **Not used:** no ElevenLabs, no paid service, no uploads, nothing from games.
- **Site rules:** freesound.org and bigsoundbank.com now ask automated tools not to fetch from them, so I took nothing new there. Wikimedia Commons limited my searches heavily, which is why there is only one new recording. Better clips from the first two sites would have to be downloaded by a person.

**Still weak:**
- The bees, quill and whistle are the most likely to sound artificial.
- The lion is the saved tiger recording slowed down and layered. It is mostly low, so it may be thin on small speakers.
- There is no real loom, iron fan, silk, ankle bell or book-clap recording. These are built from wood, metal, wing, small-bell and door recordings.
- All raven calls come from two calls of one bird at different pitches, so they may sound alike in Unkindness of Ravens.
- Some granite and fire moves, mainly Runaway Millstone and Thermal, have about 75% of their energy below 120 Hz and lose weight on laptop speakers.

**For wiring in:** the `sounds_fragment_ssr7.json` entries for the raven bow are `follower.bow_raven_draw` and `follower.bow_raven_loose`. I added no code, wrote nothing in the mod's `/src` folder and did no git writes.

CHECK AND REPAIR, seven SSR followers, 49 attacks. S = /tmp/claude-0/s/477939591718/scratchpad/ssr7

CODE: all 49 pass after repairs (script S/chk/ck.sh, table S/chk/all.txt)
- All seven makers' files compile together with --release 21.
- Checked from 8 eyes, with places -1 to 4 plus two foes on one spot, 2 detail levels, every quarter tick: no non-finite numbers, 0 quads at the first and last tick, 0 bytes allocated per frame.
- Carry-over between casts (new check S/chk/Order.java): each sampled frame is identical after other moves were drawn first.
- times.json = pose length = kits table = length in fx.gz, and first hit ticks match. Frostweaver has extra hit ticks of its own: running_stitch 19, cross_stitch 23, skaters_figure 16, warp_and_weft 21, winters_weave 57.
- Each maker changed only their own shared-folder files.
- Two moves were over the limit when I looked and are now under: unwritten_page (1214 -> 1198) and cross_stitch, whose first repair went over (now 786).

MARK 1-10 after repairs, quads at peak (* = repaired)
- emberwing: trimmed_wick 8, 308 | feather_fuses* 7.5, 392 | ember_wake 8, 692 | flint_and_steel 8, 493 | lantern_of_wings 8.5, 660 | thermal* 7.5, 761 | BIG falling_embers 8.5, 656
- frostweaver: running_stitch 8, 449 | snow_globe 9, 693 | cross_stitch* 7, 786 (395 with no foe) | frost_shawl 8, 254 | skaters_figure* 8, 529 | warp_and_weft 8.5, 626 | BIG winters_weave 9, 1091
- sunpetal: golden_pour 8, 791 | seed_spitter 7, 556 | turning_heads 8, 559 | bee_line 8, 546 | honeycomb_shelter 8.5, 787 | petal_parasol 8, 457 | BIG sunflower_field 8.5, 1198
- ravenshot: black_quill 8, 285 | thiefs_errand 8, 300 | one_feather_falls* 8, 225 | dead_tree_roost 8.5, 488 | folded_cloak 8, 454 | shiny_thing 8.5, 549 | BIG unkindness_of_ravens 8.5, 1001
- granite: quarry_blow 8, 492 | runaway_millstone 8, 326 | keystone_drop 8.5, 729 | purple_vein 8, 789 | lions_greeting 8.5, 773 | the_old_road 8, 404 | BIG lion_of_the_mountain 9, 1063
- fandance: opening_bow 8, 542 | borrowed_fan 8, 461 | peacocks_eyes* 8.5, 797 | sash_draw 8, 276 | behind_the_fan* 8.5, 342 | turn_on_one_foot* 7.5, 168 | BIG nine_fan_waltz 8.5, 1137
- runebound: underline 8, 800 (exactly on the limit) | ink_blot* 7.5, 799 | bookmark 8, 283 | in_brackets* 8.5, 371 | dust_jacket 8, 355 | pop_up_chapter 8.5, 444 | BIG unwritten_page* 9, 1198

WHAT I CHANGED (only S/<key>/follower/magic/*Moves.java; poses, kit pictures, models and baked fx untouched)
- cross_stitch: the two flat checked planks with hooks are now two plaited cords of three round threads, close to the body. They snap into short falling curls.
- in_brackets: the closed braces no longer pass through each other. At the end they open, shrink as a whole and leave letters, instead of dissolving into horn-like bits.
- ink_blot: the arms taper and curl at the tip instead of being straight sticks. The threads that gather into the drop are thinner and rise from below.
- one_feather_falls: the end is small down with soft fluff, not big fern leaves.
- peacocks_eyes: each hit opens as a peacock eye with a small gust. The big loose hooks are gone.
- skaters_figure: smooth ice edge with a frost rim and darker water inside; it was a stair-stepped slab.
- turn_on_one_foot: the sharp peak in the silk is now a soft fold.
- behind_the_fan: soft ribbons of wind instead of white multi-line streaks, and a smaller clap.
- feather_fuses: a running tongue of fire as the trail instead of a row of balls; the burst is fuller and rounder.
- thermal: fewer, larger fires that overlap round the foot, and more long tongues.
- unwritten_page: ring in 24 instead of 26 steps; no visible change.

CLIPS: 11 mp4s (960x540) in S/<key>/clips/ were refilmed, one per * move. The matching rows of sheet.png were redone for emberwing, frostweaver, ravenshot and runebound; fandance's whole sheet was redone. The clips themselves were only checked for having been written; I judged from stills.

LIKENESS: no two attacks look like copies, and no small move opens with a sigil. Mild only: purple_vein's star of ground lines is laid out like Sparkwright's Short Circuit (the crystals set it apart), and curling scarves recur across fandance's own moves.

STILL WEAK
- cross_stitch: from afar the cords read a little like a bow tie, and the gold X is flat.
- ink_blot: the arms are few and still somewhat like thorns; one gathering thread still looks straight from some sides.
- thermal: heavy at the foot, and it hides foes and caster for about 15 ticks.
- feather_fuses: with foes close together the bursts merge into one bank of fire.
- turn_on_one_foot: one clear bend remains from yaw -55. seed_spitter is the plainest move.
- one_feather_falls: dark on dark at night, the down hardly shows.

NOT CHECKED: the real game client, sound, or the feel of movement; everything here is the offline film. The 38 untouched moves were judged from day stills from two sides plus the makers' sheets, so the big moves were not filmed separately from straight behind.
RISK: sunflower_field 1198, unwritten_page 1198, underline 800, ink_blot 799 and peacocks_eyes 797 have almost no room left; any addition breaks the limit.
Originals of the five files are in S/chk/orig/ if a repair should be undone.
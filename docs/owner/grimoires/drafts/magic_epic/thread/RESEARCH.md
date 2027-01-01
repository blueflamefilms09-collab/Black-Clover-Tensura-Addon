# Thread Magic: who shows it, and which page belongs to whom

## Who and how
- **Vanessa Enoteca** of the Black Bulls is the only named user found. Her threads move objects, bind opponents and help friends (dotgg.gg guide, sportskeeda, soapcentral). She slings Asta forward with them in the Witches' Forest (search summary of the wiki page on Fana).
- **Rouge**, chapter 100 and episode 64: a small red cat made of thread magic. Whatever it or its threads touch goes another way: a blow only just misses, a foe trips. Attacks hardly harm it, it guards those she cares about, and only those she has a bond with (criticalhits.com.br; bubbleblabber, episode 64; a recap of the arc read as a search summary). The name is the French word for red, the idea is the East Asian legend of the red thread of fate.
- Pictures in `ref/` (public thumbnails, study only): a slender cat of glowing red, threads all over the picture. Ours is another cat: blocky, knitted from dark red yarn, high ears, amber eyes, no halo.

## The pages (nothing is moved, renamed or removed)
"Mod" = the mod's own data for Vanessa; those names were not confirmed in a source I could read.

| Page | Belongs to | Name |
|---|---|---|
| rouge | **Vanessa** | canon: Red Thread of Fate: Rouge |
| arresting_dark_weave | **Vanessa** (mod) | named in the mod as hers, not confirmed |
| dancing_doll, dancing_doll_recall | **Vanessa** (mod; dancing_doll is also a basic page today) | not confirmed; Recall is the mod's second half of it |
| arachnes_web | **Vanessa** (mod; also a basic page today) | not confirmed |
| thread_trap, reinforcement | **Vanessa** (mod) | not confirmed |
| red_thread | basic, also in her set | binding with threads is canon behaviour, page name ours. Beside Rouge the name misleads: it is not the thread of fate |
| thread_mending | basic, also in her set | mod |
| thread_whip, thread_cocoon | basic | the page texts say: echo of the Black Clover M lists, not the series |
| tripwire_snare, thread_needle, puppet_strings, silk_swing, razor_weave, stitching_threads, thousand_threads, thread_cage, crimson_loom | basic | original |
| ultimate_thread | basic, the last page | original ("Crimson Loom of Fate"). Red and fate are Vanessa's sign, so it is drawn in rose silk, without cat, as long as the owner says nothing else |

Does not belong: none. Close to each other: puppet_strings and dancing_doll, stitching_threads and thread_mending, crimson_loom and ultimate_thread, thread_cage and arachnes_web. The drawings must set them apart; nothing needs to go.

## Not known
- Whether "Arachne's Web", "Dancing Doll", "Arresting Dark Weave", "Thread Trap" and "Reinforcement" are canon names, and their Japanese forms. Fandom and tvtropes refuse automatic reading, ANN episode 64 and prydwen answered 403.
- Whether she plays a foe like a puppet from her fingers in the series: no text says so. The cross over the foe is ours.
- Her exact stance when Rouge first appears.

## How the films match the server
| Page | The server today | In the drawing |
|---|---|---|
| arachnes_web | aim up to 18, radius 4, 120 ticks, roots every 5 ticks, damage every 20 | radius 4; wheel on the ground from tick 6, pulled up at tick 14, a jerk every 20 ticks from there, comes apart from tick 122; 140 ticks in all. Today the damage counts from the cast, so the jerk comes 14 ticks late: set `PULL` to the real beat when it is wired |
| dancing_doll | target up to 16, 60 ticks, walks where she looks, a monster turns on its own side, strings drawn again every 20 ticks | strings reach the foe at tick 6.5, taut at 11, snap at 66; 80 ticks. ONE drawing in place of the redrawing every 20 ticks |
| rouge | a cat that is an entity on the shoulder for a long time (tap 6 ticks, knit again 12, unravel 16), the tap drawn for 24 ticks | the film shows all of it in 118 ticks. The parts are separate: calling, tap (`fated`), coming undone |
| arresting_dark_weave | aim up to 18, holds for `arrestSeconds` (4 s), 20 ticks of strings, the cocoon 6 ticks longer than the hold | strips shut at tick 13, tied until 68, off by 82; 86 ticks in all. Another hold time only makes the still middle (20 to 68) longer |
| dancing_doll_recall | aim up to 24, eight steps of one tick from the cast, foe to 3 blocks before her, friend to her side | the same: strings there within one tick, pull 0 to 8, strings off by 29; 53 ticks |
| thread_trap | up to `trapMax` (8) posts 1.6 apart, across or as a ring, lasts `trapSeconds` (90 s) | no posts: eighteen single lines at all heights and slants over the same width of twelve blocks. Set by tick 16, all but gone from 26, a glint on one of them every 7 ticks, somebody walks in at 58 (example), all snap in 3 ticks, loose from 91; 106 ticks. In the game: setting, waiting and catching are three parts; the ring needs the same lines set round a circle |
| reinforcement | a toggle, drawn again every second | laced on by tick 16, drawn tight at 17, stays; a light runs along the bundles when she tightens again (38 in the film), off in the last 9 ticks. In the game the still part runs as long as the toggle is on |
| red_thread | aim up to 16, 60 ticks held, 3 damage | loops pulled tight at 14, held 60 ticks, loose at 74; 84 in all |
| thread_mending | self and allies within 8, 15 % healed at once, poison and wither taken off, 30 ticks of strings | one friend shown. Wound shut at tick 36, poison thrown at 34; 62 ticks. The healing itself comes at once today |
| thread_whip | line 8 by 1, pull 0.7 | hits at tick 8, hauled in until 14, loose at 18; 34 ticks |
| tripwire_snare | cone 5, slow 60 | fan of nine lines, 5.2 to 5.7 long; trips at tick 5; 46 ticks. The server hits at the cast |
| thread_needle | a bolt, weak 60 | needle at the foe at tick 7.6, back through it at 14.8 and 22, tight at 29; 58 ticks. One hit on the server: the first one |
| thread_cocoon | on herself, 160 ticks, resistance, absorption, thorns | closed at 15, still until 70 (from his own eyes a window stays free all the time); 84 ticks in the film. In the game the still part runs as long as the effect |
| puppet_strings | target up to 16, weak 80 | strings bite at 10.5, picked up at 12, shaken at 30 and 46, dropped at 62; 76 ticks |
| silk_swing | dash 10, no hit; the server sets her down at the far end at once | in the film she is carried over from tick 3.5 to 10.5, 1.7 blocks high. In the game either the player is moved in the same seven ticks, or only the rope and the streamers are seen |
| razor_weave | cone 7, slow 40 | six crossings from 2.3 to 7 blocks; whipped up from tick 2, closed at 8.5 to 11, loose at 17; 34 ticks. The server hits at the cast |
| stitching_threads | self and allies within 6, 15 % healed at once | ring of 5.6 blocks sewn by tick 8, friends stitched 9 to 16, drawn tight at 19, light at 21; 56 ticks. Three friends in the film: `ALLY` holds their places |
| thousand_threads | five homing bolts, pull 0.4 | five sheaves; at the foe at tick 9.5, straight at 12 to 14.5, loose at 45; 64 ticks. All five find one foe in the film |
| thread_cage | nova radius 5 at the aim, slow and weak 60 | radius 5; nailed down at tick 6, wrung 11 to 17, loose at 78; 94 ticks |
| crimson_loom | nova radius 8 at the aim, slow 80, pull 0.8 | cloth of 12.8 by 12.8 blocks (its corners reach 9); woven 3 to 12, comes loose at 13, touches the head at 21, lies at 29, drawn tight 29 to 36, loose at 84; 100 ticks. The server hits at the cast |
| ultimate_thread | wind-up 160, radius 17, three blows at 0, 10 and 20 ticks after it, slow and weak 220, pulls in | the same: loom up by 44, warp over the field by 66, cloth 56 to 155; blows at 160, 170, 180; loose at 192; 216 ticks. `HqThread.woven` holds the time of the weaving: another wind-up only changes that line |

## Wiring, when the owner says yes
- `HqThread.ARM` as with the Slash blades: filled each frame from the posed arms; the ten finger tips are taken from it.
- Dancing Doll is drawn from her to the foe: the frame and the distance are taken anew each frame, and `HqThread.joints` gives the seven places (head, hands, knees, shoulders) on an upright hit box. The moving limbs belong to the film's foe: in the game the foe keeps its own model unless its pose is changed too, so the strings would end at fixed places. Low or four-legged foes need their own places.
- Arachne's Web stays where it was cast. It is drawn for flat ground.
- Rouge: the mod has a cat already (`client/RougeCatModel.java`, with its entity). The new cat is a proposal beside it; the owner chooses. The arrow and its new way belong to the film: in the game the thread should run along what was really turned aside.
- Light rule: `HqThread.shade(t, hit)`, at most 0.24, eight ticks round the hit. The red tint at Rouge's tap comes on top of it for the same short moment.
- The new pages: `HqThread.hang` and `moved` say how the film's foe hangs and is dragged. In the game the foe is where the server puts it, so `at` must come from its real place; the bends of its limbs are the film's only.
- Mending: the wound, the bow of a friend and the ball of poison are drawn on whoever is healed; the ball only when poison or wither was really taken off.
- Reinforcement: the turns lie on the plain player's boxes (4 pixels thick arms). Slim arms and worn armour need their own measure. `HqThread.LEG` is filled from the posed legs in the same way as `ARM`; the breast is drawn upright.
- Red Thread uses a dull rose red, not the red of fate, and no cat.
- Thickness: `cord` draws every lead thread (two plies laid round each other, about twice the old width, never thinner than the same share of the screen), `strand` the fine ones. All widths go through these two.
- Every drawing starts at her hand, 1.5 blocks above the ground, x along her look; `len` is the distance to the foe or to the aimed spot. The cage, both looms and the web lie round that spot, so they stay where they were cast.
- Puppet Strings, Thousand Threads and the last page lift the film's foes off the ground. In the game that is a pose, not a place.
- The last page puts its loom 18 blocks in front of her, 17 wide and 11 high. It is drawn through whatever stands there; on a slope or in a room it needs a free place or must be left out.

# Slash Magic: who shows it, and which page belongs to whom

## Who and how
- **Jack the Ripper**, captain of the Green Mantis, is the only named user found. Blades of cutting mana, usually on the forearms, also formed elsewhere on the body; he swings the arms, there is no sword (search summaries of sportskeeda and myanimelist).
- **They adapt**: the blades learn what they cut, after a while they cut what they could not before (the FandomWire review of the Dante fight, read as a search summary: in the end they go through Body Magic). The mod's own notes say the same (`.github/wiki/slash_magic.txt`).
- **Lunatic Slash** opens the fight against Dante, chapter 278 (animehunch, epicdope). Episode 68 is his duel with Yami (ANN, bubbleblabber). "Final slash": headline for chapter 357 (sportskeeda).
- Pictures (`ref/`, thumbnails of public clips, study only): one broad blade that rises along the forearm, luminous green to yellow green, flames of green mana round him. The mod's own picture study (`docs/owner/grimoires/LANE_NOTES.md`, slices 36 to 39) led to the blades that he wears in the mod now; they are used here as they are (`MagicWear`, `slash_blade.txt`).

## The pages (nothing is moved, renamed or removed)
| Page | Belongs to | Name |
|---|---|---|
| forearm_blades | **Jack** | his way of fighting (canon), page name ours |
| slash_wave | **Jack** | thrown slashes are canon behaviour, page name ours |
| death_scythe | **Jack** | canon name |
| lunatic_slash | **Jack** | canon name (Death Scythe: Lunatic Slash) |
| adaptive_edge | **Jack** | the adapting is canon, page name ours |
| ripper_dash | **Jack** | original, named after him |
| final_slash | **Jack**, to be confirmed | only a headline speaks of a "final slash"; whether it is a spell name is not known |
| rending_cut, cross_slash, razor_flurry, crescent_salvo, severing_line, hamstring_cut, blade_cyclone, reaper_field | basic | original |
| edge_guard, parrying_blades | basic | original (the same forearm blades, used to guard) |
| ultimate_slash | basic, the last page | original |

Does not belong: none. The other way round, `ripper_cut` in the Sword book is Jack's by name and look and belongs here.

## Not known
- The Japanese names of the spells, and whether there are canon spells that the book lacks: the English wiki refuses automatic reading, the Japanese search found only other people of that name.
- What Death Scythe looks like move by move: no text describes it. That it is one full turn follows the mod's page ("reaps everything around you in one sweep").

## How the films match the server
| Page | The server today | In the drawing |
|---|---|---|
| slash_wave | drawn 12 ticks, size 1.1, 2.4 blocks a tick from the start | leaves the arm at tick 3.5, 2.5 blocks a tick, 44 ticks with the tail |
| death_scythe | field of 7, damage at tick 5, a second drawing at tick 12 | the blade passes in front at tick 5; the second drawing is not needed any more; 46 ticks |
| lunatic_slash | ten bolts, one every 2 ticks, random within the cone | ONE drawing with ten fixed cuts at ticks 2 to 20, 54 ticks with the tail; the directions are the drawing's own, not those of the bolts |
| forearm_blades | worn 400 ticks, 20 ticks of flourish, each blow draws a small SLASH_FX3 for 14 ticks | the flourish only (60 ticks with the tail); the worn blades stay the mod's own |
| adaptive_edge | target within 14, three marks, damage at the cast, breaks barriers within 5, drawn 24 ticks | three strokes on the same spot at ticks 5.6, 10.6 and 15.6, 46 ticks. **The damage still falls at the cast**: either wait for the third stroke or let it be, the owner decides |
| ripper_dash | moved 10 blocks at once, hits 1.3 to the side, 10 ticks, own glass afterimages | he runs the way in ticks 3 to 5.6; 42 ticks. In the game he is there at once, so the cut must start with the jump (start the drawing at tick 3); the glass afterimages would stand beside it |
| final_slash | line 20 x 2.5, at the cast | two hooks close along the line: ticks 6 to 14 from him to its far end; 56 ticks |
| rending_cut | cone of 4 | cut at tick 3.4, 26 ticks |
| cross_slash | two bolts, 1.8 blocks a tick | two cuts, the second catches the first on the foe; 1.8 blocks a tick for the first, a hit nearer than 10 blocks comes before they cross |
| razor_flurry | everyone within 3 | nine cuts, ticks 3 to 11, 32 ticks |
| edge_guard | 120 ticks, hits back | the arms go up; one blow that is thrown back at tick 16 as an example. The parry (`BLOW`) should start when he is really hit |
| crescent_salvo | five bolts at 1.8 | five cuts in a fan at 1.8, the fan is the drawing's own |
| severing_line | line 14 x 1.2 | cut at ticks 4 to 6, 34 ticks |
| blade_cyclone | everyone within 5, thrown up a little, at the cast | three turns, the cuts run on round him and climb |
| hamstring_cut | bolt, 1.6 blocks a tick, range 24, slow for 80 ticks | the cut runs a hand over the grass at 1.6 and opens at the shins |
| parrying_blades | 60 ticks, looks every 4 ticks, takes away up to 3 shots within 3.5 blocks | six arrows in the film at ticks 8, 16, 23, 33, 42, 51, only as an example (the server takes 3 at most). In the game the flick must be started by a shot that is really taken away; the two halves of the arrow are props of the film |
| reaper_field | radius 4, 60 ticks, a hit every 10 | one low cut every 10 ticks |
| ultimate_slash | wind-up 140, radius 17, up to 24 foes, three blows at 0, 10 and 20 ticks | cuts stay hanging in the air for 140 ticks, then a hair line runs across the whole sky (ticks 140 to 142) and everything opens in the same instant: sky and hanging cuts. A jolt on the second blow (10), pulled shut on the third (20 to 23). The furrows in the turf stay to the end |

## Wiring, when the owner says yes
- `HqSlash.ARM` must be filled every frame from the posed arms (the mod has this in `TimeArms`, which already gives the frame of the arm for the worn blades): the end of the hand, his left, up the arm, the front of the arm, in the frame of the spell. It is one shared buffer: fill it right before each caster is drawn.
- The body moves are in `poses/*.json`; `*_first.json` are the arms for his own view. Death Scythe also turns the whole body by `HqSlash.whirl(t)`; in his own view only the arm sweeps.
- "Learned" (longer barbs, acid green) runs on the time of the spell. It could follow the real adaptation marks (0 to 10).
- Light rule: `HqSlash.shade(t, hit, ultimate)` says how much the screen may darken (a quarter, eight ticks round the hit; a last page a third while it winds up). The drawings themselves never darken the picture.
- Razor Flurry turns the whole body by `HqSlash.flurry(t)`, Ripper Dash moves it by `HqSlash.dash(t)`.
- Dimension-Cleaving Heaven: the sky's rift is drawn 56 blocks round the caster, so hills or a very short view distance can cover its ends. The foes the long cuts go through come from `m.places`.

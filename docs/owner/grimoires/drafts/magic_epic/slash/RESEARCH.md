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

## Wiring, when the owner says yes
- `HqSlash.ARM` must be filled every frame from the posed arms (the mod has this in `TimeArms`, which already gives the frame of the arm for the worn blades): the end of the hand, his left, up the arm, the front of the arm, in the frame of the spell. It is one shared buffer: fill it right before each caster is drawn.
- The body moves are in `poses/*.json`; `*_first.json` are the arms for his own view. Death Scythe also turns the whole body by `HqSlash.whirl(t)`; in his own view only the arm sweeps.
- "Learned" (longer barbs, acid green) runs on the time of the spell. It could follow the real adaptation marks (0 to 10).

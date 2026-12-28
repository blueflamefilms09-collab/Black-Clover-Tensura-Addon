# Sound Magic

Class `SoundSpells.java` (15 pages), rows in `rows.txt` (keyed by the book `book_sound`: the `attribute_*` ids are shared with other books).

## Figures and pictures
- `assets/anime_multiverse/paint_figures/sound_fork.txt` (bones fork, prong-1, prong1), `sound_mallet.txt`, `sound_mute.txt`. Modelled in Blender by `models.py`.
- `tex/magic_kit_draft.png` (their paint).

## Needs code
- Mach Step: `SoundBook.machStep` sends the shock ring at `p.position()` after the teleport (bug: the page text says it is left where you started). The cast drawing already leaves a ring at the start, so SOUND_FX3 is drawn as the arrival.
- Sonic Bolt: the wake is a separate effect (+cast@24:10) and does not stop when the bolt hits a foe; to stop with it, ride the SOUND_2 prop.
- Speaker pulses and the stacks' end ring are sent from the prop's tick, outside the cast, so they keep the old SOUND_FX1 / SOUND_FX3 look.
- Silence: a small `sound_mute` over each jammed foe (figure following a target).
- Resonance marks: nothing shows how many stacks a foe carries.
- Sound Barrier: the server sends its effect at the cast spot, not following; `+zone` makes the drawing follow the caster like the real ward does.
- The casting circle of this book is SOUND_FX1 too. On the line spells the drawing treats a SOUND_FX1 shorter than 1.9 blocks as that circle, so a line cut off by a wall closer than that shows only the wind-up.

## Sources
No Sound Magic spell page found (not in `.github/wiki`; English fandom page refused the fetch, HTTP 402; English and Japanese searches gave no spell list). All 15 looks are original, from the page names, page texts and server code; materials follow `SoundFlow.java`.

## Not happy with
- Sonic Bolt and Tuning Fork now swell down range but are still small from behind near the end of their 24-38 blocks.
- Subsonic Lance is still a dark disc from behind, now with two rippling rings round it; it is the closest to the face limit (2185 of 2300).
- Silence is a flat grey disc under the speaker; Resonant Shatter and the Sonic Bolt hit are small from behind at range.
- Echolocation's two pings are far off late in its life (14 blocks).
- Not seen: first person, night, the real game, movement.

Rows note: the casting circle of this book is SOUND_FX1 (feet to eye): hidden where the page sends no line; where it does, the drawing itself makes a small wind-up of it

# Kotodama Magic: wiring (nothing here is done; no damage, timing or text was changed)
Class HqKotodama. Figures kotodama_* (7, Blender, models.py, the draft's models), one sheet, tex/magic_kit_draft.png (nearest, whole). rows.txt is ready to use (the draft's rows, plus the Ultimate).
Every word is the page's words effect (3.8 long), which the class draws as blocky letters of our own alphabet; what the word does is the page's zone. shatter, demon_swords and drain also have a thing that flies (cast*0.5).

| page | rows.txt | what the server could do better |
|---|---|---|
| halt, reject, sleep, petrify, cower, fall, reveal | words + zone | nothing is sent per foe, so there is no mark on each foe |
| shatter | words + a flying cast + zone@0 | the broken attacks are not sent one by one |
| heal, reverse | words + zone | Reverse's struck-back hit keeps the old look (sent outside the page) |
| underworld | zone 300 ticks, burst on the wounded | |
| trident | zone at the caster | the Trident item's bolt keeps the old look |
| demon_swords, drain | a flying cast, a zone, bursts | the film tool draws every cast level; a sword that the game sends down will fall point first |
| seal, banish | zone + burst per foe | |
| ultimate_kotodama | one zone, 220 ticks | still from 100, the word drops at 130 (drawn only) |

Words typed in chat do not go through a book page and keep the old look. No page is left out.

## Cost at most
Under 2300 faces for every drawing (checked). No memory taken while drawing, no new entities.

## Sources
The repo's copy of the English wiki "Kotodama Magic" (speech bends the surroundings; no spell list), the mod's KotodamaWords and UnderworldMatter for what each word does. The alphabet and the pictures are our own.

## Not seen
Nothing was seen in the real game: only stills in the film tool (first person, from behind, from the front). Repo tests not run.

# Switching Magic: wiring (nothing here is done; no damage, timing or text was changed)
Class HqSwitching. Figures switching_card, switching_cube, switching_ghost_gold, switching_ghost_blue, switching_block, switching_anger (the draft's Blender models), one sheet, tex/magic_kit_draft.png (nearest, whole). rows.txt is ready to use (the draft's rows, plus the Ultimate).

| page | rows.txt | what the server could do better |
|---|---|---|
| attribute_bolt, attribute_cut, shuffling_barrage | a flying cast and a burst | the drag cards stay where the hit was |
| attribute_field, attribute_domain, up_down_switch, switching_tangle_field | a short cast flourish and a zone | the replacing zone has a fixed size |
| attribute_guard, switching_inversion_pulse | a zone at the caster | |
| switching_place_swap | two bursts, told apart by power (0.1 the caster's end, 2 the foe's) | nothing links the two ends; a from-to effect would show one crossing |
| blink_switch, ailment_swap | a cast | |
| aggro_switch, foe_swap, grand_reversal | a burst on each creature and a zone | the arrows cannot point at the next creature |
| ultimate_switching | one zone, 220 ticks | still from 100, the turn at 130 is drawn only (the server only throws and dizzies) |

No page is left out.

## Cost at most
Under 1500 faces for every drawing (checked). No memory taken while drawing, no new entities.

## Server code faults seen
- likely bug (server, not run in a game): vanilla knockback ignores a strength of 0 or less, so Pages15Kit.knock(-0.9 / -0.4) never pulls. Inversion Pulse, Tangle Field and Shuffling Barrage do not drag foes; the drawings show the drag the pages describe.
- bug (server): WikiBooks.displace is used for PULL as well as PUSH and pushes away, so the generic Switching attribute pages push instead of pulling.

## Sources
- blackclover.fandom.com/wiki/Ronne (page blocked, search summaries only), TV Tropes character page (search summary)
- docs/design/floating_castle_arc/CANON_LOOKS_AND_MAGIC.md, docs/magic/pages15_batch8.md (all pages are the mod's own, no canon spell names), pages15/Batch8.java

## Not seen
Nothing was seen in the real game: only stills in the film tool (first person, from behind, from the front), which draws every zone centred on the caster, so zones laid on a foe or a far point were judged from behind. Repo tests not run.

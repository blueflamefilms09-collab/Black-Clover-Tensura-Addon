# Permeation Magic: wiring (nothing here is done; no damage, timing or text was changed)
Class HqPermeation. Figures permeation_hand, permeation_knight, permeation_echo (Blender, models.py; the first two are the draft's), one sheet, tex/magic_kit_draft.png (nearest, whole). rows.txt is ready to use (the draft's rows, plus the Ultimate).

| page | rows.txt | what the server could do better |
|---|---|---|
| attribute_bolt, attribute_cut | a flying cast (bolt also a burst) | the bolt's send carries no hit distance, so the drawn cube flies its whole range |
| attribute_field, attribute_domain | our zone, the old field hidden | the zone's size is fixed, so grimoire size growth is not shown |
| attribute_guard, ghost_zone, vanish_from_sight | a zone at the caster | |
| phase_step | a zone and a burst (the burst with power under 0.75 is a blocked blow) | |
| phase_through, magic_slip | a burst in front | |
| permeating_strike | cast + burst | |
| seeping_touch, unseen_creation, seepage_trap, permeation_hollow_beam | cast (unseen_creation also bursts) | the trap is drawn at the far end of the aim; it does not follow a foe that is moved |
| ultimate_permeation | one zone, 220 ticks | still from 100, all pass inward at 130 (drawn only) |

This book's castCircle is itself a WIKI_MAGIC_CAST (feet to eye): drop it before the rows apply, or bolt and cut get a second drawing pointing up.
No page is left out.

## Cost at most
Under 2300 faces for every drawing (checked). No memory taken while drawing, no new entities.

## Sources
- Black Clover wiki, search summaries only (page fetch returned HTTP 402): Permeation_Magic, Gueldre_Poizot, Invisible_Scout, Invisible_Soldiers.
- Japanese: bclover.jp and the game's official account, search summaries.
- The 15 spells are the mod's own adaptations: designed from name, description and code.

## Not seen
Nothing was seen in the real game: only stills in the film tool (first person, from behind, from the front). Repo tests not run. See-through sorting of the glass panes is unchecked.

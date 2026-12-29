# Copy Magic: wiring (nothing here is done; no damage, timing or text was changed)
Class HqCopy. Figures copy_double, copy_sword, copy_arrow, copy_fist, copy_hand (the shapes of the draft) and copy_book (new), Blender, models.py; one sheet, tex/magic_kit_draft.png (nearest, whole). rows.txt is ready to use.

| page | rows.txt | what the server could do better |
|---|---|---|
| echo_bolt | an extra cast at 24 | the real arrow entity still shows its own model; a hit event would let the drawn arrows stick |
| copy | the page and its writing | what was copied is not sent, so the copy shows a sword, an arrow and a fist whatever was taken |
| mimic_volley | one cast, arrows at the hit | the drawn curves do not follow each real bolt |
| reflection_double | the double prints and falls apart | it is only a picture; drawing it in the caster's own skin needs a render hook |
| borrowed_strike, echo_step, mimic_fan, imitated_fetters, copycat_pounce | one cast each | the drawing does not follow a foe that moves |
| delayed_echo | cast, then zone for the second blow | |
| touch_and_learn, hall_of_echoes, chorus_of_copies, perfect_reproduction | zone | the stripped buff icon is not sent |
| returned_blow | burst on the caster | the blows that come back are a picture, not tied to real hits |
| ultimate_copy | one zone for the whole spell, 220 ticks | still from 100, the arts go off at 130, rings at 130, 140, 150 (drawn only) |

No page is left out.

## Cost at most
Under 2300 faces for every drawing. No memory taken while drawing, no new entities; one extra visual for the Ultimate.

## Sources
The repo's copy of the English wiki "Imitation Magic" (attribute only). There is no canon Copy Magic, so every page is the mod's own; the paper-blue and ink colours are our own choice.

## Not seen
Nothing was seen in the real game: only stills in the film tool (first person, from behind, from the front).

# Body Magic: wiring (nothing here is done; no damage, timing or text was changed)
Class HqBody. Figures body_fist, body_arms, body_point, body_leg, body_rubble, body_heart, body_barrel, body_plate, body_ram (the draft's Blender models), one sheet, tex/magic_kit_draft.png (nearest, whole). rows.txt is ready to use (the draft's rows, plus the Ultimate).

| page | rows.txt | what the server could do better |
|---|---|---|
| body_strike, bullet_fist, rapid_barrage, body_compression, tendon_sever, pressure_point_jab | a cast and a burst | the small hits are modest from far off |
| shoulder_tackle | a cast | |
| hardened_frame, adrenaline_surge, second_wind, titan_shockwave | one zone | Hardened Frame lasts 20 s, the drawing is one short effect |
| tissue_mend, leg_spring, quake_stomp, titan_form, flesh_regrowth | a zone and a burst | Titan Form's arms show only at the start |
| ultimate_body | one zone, 220 ticks | still from 100, the blow at 130 is drawn only |

No page is left out.

## Cost at most
Under 1600 faces for every drawing (checked). No memory taken while drawing, no new entities.

## Needs code
- Hardened Frame lasts 20 s but only one 28-tick effect is sent: a lasting plate form would need the server to send it again (or a worn model).
- Titan Form lasts 20 s: the giant arms show for the first 30 ticks and then only steam; a lasting worn model would need a new worn form.
- Body Compression: the barrel-forming effect is told from the hits only by its power (0.8); changing that number in the server code swaps the two drawings.
- FlowDraw (looks wrong): a burst of one of these drawings that follows an entity standing on the ground is lifted twice (a.y + 1, then translate 1 more).

## Sources
- Repo copy `.github/wiki/body_magic.txt` (names Body Compression among the spell pages); `docs/magic/basic_grimoires.md`, `pages15_batch7.md`, `page_counts.md`.
- Search summaries only: bclover.jp/character/dante.php, ja.wikipedia.org (Black Clover), sportskeeda.com/anime/who-dante-black-clover-explained, comikatu.jp. blackclover.fandom.com/wiki/Body_Magic answered "402 Payment Required".
- Canon says only that Dante reshapes, repairs and enlarges his body and grows limbs. No canon picture of any page was found: every drawing follows the mod's own description and server code.

## Not seen
Nothing was seen in the real game: only stills in the film tool (first person, from behind, from the front). Repo tests not run.

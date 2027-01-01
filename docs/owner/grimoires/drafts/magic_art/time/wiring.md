# Time Magic wiring (TimeSpells, 17 spells); rows.txt is the wiring

## Figures and pictures
- models.py (Blender): time_watch, time_glass, time_arrow, time_gravel, time_cobble, time_heart, time_hour1..5; sheet magic_kit_draft.
- The dials, numeral ribbons and hands are TimeFlow's own.

## Kept on purpose
- TIME_ACCEL (the ribbons round both arms) is in no row: acceleration, future_sight and borrowed_second keep it and add their drawing with +front. No ribbon is drawn on the body.
- Reversal's passive heal (TIME_REWIND following) and the deceleration bubbles are sent outside a page and keep their look.
- castCircle stays on every page.

## Needs code
- bug: FlowDraw.trio halves the size of a spell's own burst drawn on a body (the branch `worn && id >= LATER && BURST`), so TIME_STASIS carries *2 in the rows. If that branch is changed to leave own art alone, drop the two *2.
- A spell's own burst on a body is put 1 block over the entity's feet: Grigora's bubble round a frozen arrow or a small mob sits too high.
- Future Sight mastered lasts 220 ticks, the extra drawing 160. Chrono Anastasis mastered is 16 blocks, a zone drawing is capped at 14.
- Time floor: compare old and new in game before switching a row on.

## Sources
English Black Clover wiki (Time Magic, search snippets) for Chrono Stasis, Grigora, Chrono Anastasis; all other pages original.

## Not happy with
- Age Breaker at 14 blocks reads small from straight behind.
- Chrono Stasis and Grigora's bubbles themselves are still mostly hidden by the caster from straight behind; the dial above them is what shows.

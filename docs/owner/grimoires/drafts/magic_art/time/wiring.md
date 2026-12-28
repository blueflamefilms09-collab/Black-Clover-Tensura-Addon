# Time Magic wiring (TimeSpells, 17 spells)

## Applies to every row
- The server sends shapes, not spell names. To pick a drawing it has to send the page id (several spells share TIME_STASIS, TIME_REWIND, TIME_CLOCK or TIME_ACCEL).
- Keep the old effects behind a setting; "hide" below means: not drawn while the new drawing is on.
- Zone origin is on the ground, burst origin at body middle (ground about 1 below), cast origin at the sent `from` with +x toward `to`.
- Zones that follow a player (acceleration, future_sight, borrowed_second, pendulum_ward, hourglass_step's far end) assume +x = the caster's facing: rotate by his yaw.
- `castCircle` = MAGIC_CIRCLE following the caster at +1, book colour, 24t, the given power. It stays for every spell.
- Colour of the Time book is gold 0xFFF5D76E; TimeFlow draws Time shapes only for that colour or colour 0.
- Models: models.py (Blender) -> out/*.txt into assets/anime_multiverse/paint_figures/, sheet magic_kit_draft; TimeSpells takes it as the last entry of PaintFigure.NAMES.
- Damage and timing are untouched.
- Time Magic has a quality floor: check old and new side by side in game before switching any row on.

## Spells

| id | looks like today | sent today (shape, from -> to, ticks, power, colour, delay 0 unless said) | new drawing; old effects to hide | extra the server must send | source |
|---|---|---|---|---|---|
| chrono_stasis | pale glass ball round the target with a numeral ribbon, glints, a clang ring | castCircle 0.8; TIME_STASIS target centre (from=to), 60t (20 bosses), power radius/0.6 (player 2.22), follows target | burst at target centre, p = power: ball, big dial behind with two thick hands that whirl and stop. Hide TIME_STASIS | page id | English Black Clover wiki, Time Magic (search snippets; page itself blocked) |
| grigora | the same ball on each frozen target, plus the book's magic circle | MAGIC_CIRCLE c+0.05 -> c+1, 60t, power 3.75; up to 16 x TIME_STASIS as above, 60t; no castCircle | zone at c, r 6: dome, ground dial, numeral ring, stopped stones and arrows. burst per frozen target/projectile: ball with belt and a small stopped dial. Hide both | page id | same wiki, Chrono Stasis Grigora (search snippets) |
| acceleration | numeral ribbon round the chest, or numeral ribbons round both arms (TimeArms) | castCircle 0.8; TIME_ACCEL follows caster +1, 40t, 1.0 | zone at caster feet: climbing numeral spiral, speed streaks round the body. KEEP TimeArms (owner asked for arms with only the ribbon); hide the chest ribbon only | page id | original |
| reversal | small dial at the feet, one numeral belt, sparks flying in | castCircle 0.8; TIME_REWIND at+0.05 -> at+1, 40t, 1.6 (blocks restored at once) | zone at `at`: broken stones fly back up into a 3x3x3 frame over a backwards dial. Hide TIME_REWIND | page id | original |
| stolen_time | gold wind slash 4 blocks ahead | castCircle 0.6; WIND_SLASH eye -> eye+look*4, 12t, 0.8 | cast eye -> +look*4: a leaning cut by a clock hand, numerals in its wake, stolen seconds (stars) flying back. Hide WIND_SLASH | page id | original |
| chrono_anastasis | huge clock overhead turning back, ground ring (TimeFlow.clock) | castCircle 1.2; TIME_CLOCK at -> at+(0, r/2+6, 0), 80t, power r (12, 16 mastered) | zone at `at`, r = power: today's clock kept whole, plus a second numeral ring running the other way and rubble rising. Hide TIME_CLOCK (the drawing calls it) | page id | English Black Clover wiki, Chrono Anastasis (search snippets) |
| hourglass_step | a small rewind dial where he left, nothing at the arrival | castCircle 0.7; TIME_REWIND from+1 -> destination+1, 18t, 0.8 | cast from -> to: a gold hourglass flips at the start, sand runs to the clock doorway 1.7 behind the arrival. Hide TIME_REWIND | page id | original |
| future_sight | numeral ribbon round the chest | castCircle 0.9; TIME_ACCEL follows +1, 160t (220), 1.15 | zone at caster feet, yawed: see-through block copies of himself step ahead on both sides, a dial over the head. Hide TIME_ACCEL | page id | original |
| pendulum_ward | clock overhead and ground ring | castCircle 1.0; TIME_CLOCK follows, from=to=centre+1, 80t (100), 3.5 | zone at feet, r = power (drawn x1.43 = 5): two brass pendulums with clock-face bobs, ground dial, falling streaks. Hide TIME_CLOCK | page id; send the real radius 5 | original |
| age_breaker | rewind dial at the eye end of the line | castCircle 0.9 (only on a hit); TIME_REWIND eye -> end, 24t, 1.1 | cast eye -> end (14): a broken clock and crescent blade tear down the line, what it passed ages and falls. Hide TIME_REWIND | page id | original |
| moment_reprise | rewind dial and belt | castCircle 1.15; TIME_REWIND p+0.1 -> p+2, 50t, 2.2 | zone at feet, r = power (drawn x2.73 = 6): twelve petals open and fold, numeral ring out and back, pixel hearts, mint crosses. Hide TIME_REWIND | page id; send the real radius (mastered heals 8, today's 2.2 does not change) | original |
| hourglass_storm | clock overhead; gold lightning spears for the five strikes | castCircle 1.2; TIME_CLOCK centre+7 -> centre, 70t, power radius 4 (5); at 8+8k t: LIGHTNING_SPEAR impact+8 -> impact, 0xFFFFD66E, 10t, 1.0 | zone at centre, r = power: giant hourglass pouring a sand storm. burst at impact+(0,1,0), 10t, p 1: a gold clock hand stabs down. Hide both | page id | original |
| stopwatch_strike | small rewind dial at the target | circle 0.6; TIME_REWIND target pos+0.05 -> +1, 24t, 0.7 | zone at target feet: blocky stopwatch behind the target facing the viewer, crown clicks, hand runs back. Hide TIME_REWIND | page id | original (docs/magic/pages15_batch6) |
| borrowed_second | numeral ribbon round the chest | circle 0.7; TIME_ACCEL follows +1, 40t, 0.9 | zone at feet, yawed: one gold second hand sweeps round, tomorrow's clock ahead drops a gold bead into the chest, heal crosses. Hide TIME_ACCEL | page id | original (same) |
| frozen_instant | glass stasis ball | circle 0.8; TIME_STASIS bbox centre (from=to, not following), 40t, 1.4 | burst at centre, p = power: photo-frame corners, six-sided glass pane, stopped dial on top, shatter. Hide TIME_STASIS | page id; a follow id if it should track a knocked foe | original (same) |
| dial_back | rewind dial round the caster | castCircle 1.0; TIME_REWIND c -> c+1, 24t, power r/3 = 2 (only if SolidSpells.stands is false) | zone at c, r = power (drawn x3 = 6): huge hand sweeps backwards with a wall of light, chevrons shove outward. Hide TIME_REWIND | page id; send it in both SolidSpells cases | original (same) |
| slow_hour | clock overhead and ground ring | circle 1.0; TIME_CLOCK at -> at+5, 100t, 3.5 | zone at `at`, r = power (drawn x1.43 = 5): five stone numerals light in turn, a sagging dial drips overhead. Hide TIME_CLOCK | page id | original (same) |

## Not on the list, keeps today's look
Reversal's passive heal (TIME_REWIND following, 30t, 0.9) and the deceleration passive (TIME_STASIS 12t on projectiles) must not be switched to any row above.

# Needs code when it goes into the mod
- Damage must wait for the picture: storm 20 to 31 ticks (bolts today hit much sooner), conviction_dark 14 to 25, lumiere_greatsword 19 to 24 along the furrow.
- Two new pages (`conviction_dark`, `lumiere_greatsword`), and a choice of character version per player.
- storm_of_light_imperial_swords: the server's LIGHT_BLADE bolts must not be drawn as well.
- Arms: MOVES.md; for Lumiere both arms follow `HqLight.hold(t)`; `HqLight.eyes` = seen in first person.
- The film's one-tick exposure change (white for 1 and 3, inverted for 2), the dimming and the shake are the film's; the game needs a screen effect with an off switch (bright flashes).
- Models from `models.py` (Blender, headless): light_verdict, light_verdict_s, light_black, light_king, light_clod. The older draft figures in `assets/` no longer fit the texture sheet here; use the ones of work/light.

# Second set (HqPatry, HqLumiere); damage and server timing are unchanged, these are the places where the picture wants something
| page | today (server) | the picture | needs |
|---|---|---|---|
| judgment | cast, dur 24 | six hits, at ticks 7.1, 8.8, 10.5, 12.2, 13.9, 15.6 | hit times if the server hits earlier |
| divine_punishment | zone x3.25, dur 40, follows the foe until 14 | comes down at 14, pulses 14, 20, 26 | nothing |
| arrows_of_judgment | zone x6.67, dur 40, 20 arrows | land at ticks 12.3 to 24; places are the picture's own | hide the bolts the server draws |
| bright_judgment_whip | cast len 13, dur 20 | three lashes, crack at 5.2, 7.8, 10.4, the third in the middle | nothing |
| healing_ray | cast x1.67 and burst dur 46 | only the burst is drawn, round the ally | the cast part keeps today's picture or none |
| heaven_splitting_flash | cast len 30, dur 24 | beam at tick 8, hit about 9 | film shows 26 ticks (longer tail) |
| quintet_sword_of_judgment | cast, dur 30 | sent at 13, hit at 16.2 | film shows 32 ticks (longer tail) |
| lamp_of_avior | zone x14, dur 44 | goes off at 26, weaker pulse at 32 | in first person the lamp stands 7.5 blocks ahead, so that it is seen |
| avior_lamp | cast len 18, dur 15, then burst dur 18 | `cast` with dur over 20 draws both (film); in the game cast and burst come separately | nothing |
| protecting_light | no picture today, friends within 8 blocks, 8 seconds | zone (sword, five runs of light) and `burst` on every friend (the shield, up to 40 ticks) | send both; the five runs go to fixed places, not to the friends, unless their places are sent along |
| lumiere_clover_bow | **new page, not in the mod** | bow 0-16, flight 16-20, hit 20, dur 40 | page, numbers, and moving the player along the arrow (server side, checked against walls) |
- Shared statics (`G`, `hx`..., `PX`) are set at the start of each part; fine on the render thread only.
- Models added: light_shard, light_needle, light_bow, light_bolt, light_rider, light_dweller (all from models.py, Blender headless). The texture sheet is now 512 x 512.
- Not taken from the notes: nothing removed, no page renamed.

# Recolour of 2026-12-28 (white and gold, values of HqSword)
- `Dome.glass` always stands on height 0. In a `burst` the ground is 0.97 lower, so `HqLumiere.shield` moves its points down after the call; the outline is worked out for an eye 0.97 too high (hardly seen). A ground height as one more argument of `Dome.glass` would be clean.
- The film's flash for light is a white overexposure of one tick (no longer black and white); the world is dimmed in neutral grey. conviction_dark keeps the inverted tick.
- The first two whip lashes go out 2.6 ticks after their crack, so that it reads as one whip.
- The version before is in `v2_orange/` (java files as .txt).

# Repairs and Demon Light (the version before them is in `v3_recolour/`)
- **HqDark** = five pages of the existing Demon Light book, under their existing ids: light_sword_of_judgment, light_shaft_of_divine_punishment, demon_arrows_of_judgment, bright_judgment_whip, demon_heaven_splitting_flash. The strokes are HqPatry's with `HqLight.dark` on; `turn()` changes the colours afterwards. HqDark needs HqPatry and HqLight.
- bright_judgment_whip has the same id in the Light and in the Demon Light book: the picture must be chosen by the book.
- Heaven-Splitting Flash draws a cloud deck and a rift 9 blocks up, from 5 to 75 blocks ahead: in a cave or under a roof it must be left out (check the sky over the target), and it must not be culled by the box of the effect.
- Clover Bow in first person now sits on the right; the arrow model (light_bolt) has a slim pointed head.
- Arrows of Judgment: a stuck arrow burns down and splinters 1 to 6 ticks after landing (picture only).
- Ground scars of all light pages are slimmer (`HqLight.scar`), also on pages that were not filmed again.

# The whole Demon Light book (the version before is in `v4_repairs/`)
All 16 pages are in HqDark, drawn to the times in DemonLightArts / ElementBook / UltimateManager. Damage and timing stay as they are. What the effect calls must send:
| page | server | drawn as | to do when wiring |
|---|---|---|---|
| light_sword_of_judgment | 5 to 8 bolts, one every 2 ticks, 1.7 blocks a tick, each with its own effect | one `cast` with six shards that land from (distance / 1.7) on, every 2 ticks; needs dur 30 | send the picture once, not per bolt; the number is always six |
| bright_judgment_whip | hurts at 0 and 7, effect 18 ticks | lashes land at 1.8 and 7 | the FX3 burst per target is not drawn |
| light_shaft_of_divine_punishment | charge 24, hit 24, tremor 36 | one `zone`, dur 56 | send FX2 with 56 instead of 34; hide MANA_CHARGE, FX1 and FX3 |
| demon_arrows_of_judgment | 5 bolts, 1.8 a tick, homing | one `zone` x6.67, dur 40; the arrows in the middle land at 8.7 to 10.6, the rest until 21 | send once, at the target; right for 16 blocks, a nearer foe is hurt before the arrows arrive |
| demon_heaven_splitting_flash | hurts at 0, effect at the aimed point | `cast` from the caster, hit at 3.3, dur 24 | must be sent as a line from caster to point |
| demon_light_strike | 1.6 blocks a tick, 14 ticks | the same; `burst` where it ends | squares every 4 blocks are not where foes stand |
| blinding_flash, purging_light | hurt at 0 | zone round the caster, 24 / 30 ticks | nothing |
| prism_breaker | line, 20 ticks; burst when a barrier broke | the same; the panes fly only in the burst | nothing |
| light_prison | up to 80 ticks, shorter on players and bosses | leash (`cast`, 12) and cage (`zone`, any dur from about 25), Dome.glass inside | nothing |
| light_step | dash up to 14, effect 12 | line from the old to the new place, plus `burst` 20 | film shows 20 ticks for both |
| veil_of_black_light | 160, follows the caster; 10 per shot turned round | both as `burst`, told apart by dur < 40 | nothing |
| eclipse_domain | 120, hurts every 10 from 0 | rays every 10 ticks from tick 10; the first hit (tick 0) has none | nothing |
| demon_dawn | 60 | zone r 12, the sun at the edge in the way +x: must be turned with the look of the caster | a zone has no direction today: send one, or it always rises in the east |
| black_light_ray | line, 18 | the same | nothing |
| ultimate_demonlight | wind-up 180, then three pulses 0, 10, 20 | `zone` dur 180 (once; the charge effect today is sent in pieces of at most 80), `burst` 60 | one effect over the whole wind-up, cut off when the cast breaks; direction as for demon_dawn; hide the echo effects |
- blinding_flash has the same id in the Eye book: choose by the book, as for bright_judgment_whip.
- `mkfilm.py`: new film options when, then, might (time, length, size of the second part), dash (the caster is moved at tick 0).

## Repairs of the Demon Light book, and the basic Light pages (first half: `HqPlain.java`)
| page | server today (unchanged) | effect to call | needs |
|---|---|---|---|
| blinding_flash | hurts at 0 | zone 24 ticks as before, plus for each foe hurt (at most 4) `cast(6)` from the caster to that foe, 24 ticks | the places of the foes, otherwise only the stripes are drawn |
| light_step | as before | `burst` at the arrival draws the rushing land and the outlines only in the caster's own view | nothing |
| light_speed | teleport 14 to 20 blocks, hurts at 0 | `cast(0)` old to new place 8 ticks (LIGHT_BLADE today), `burst(0)` at the arrival 12 ticks (LIGHT_FLARE today) | the server sends the line at 1 block above the feet; the drawing expects eye height (1.62, ground at -1.47): send it from the eyes or set G = -0.97 for this page. Film shows 12 ticks for the line too |
| photon_lance | bolt 1.6 blocks a tick, 24 ticks, hurts where it hits | `cast(1)` once with the whole reach (24 ticks), `burst(1)` at the hit, 20 ticks, p 1.3 | stop the lance at the hit: send `cast` the real length, or end it when the burst starts |
| radiant_flare | nova radius 5 round the caster, hurts and blinds at 0 | `zone(2)` 24 ticks | nothing |
Nothing here is a dome. Damage, cooldowns, reach and ticks stay as they are.

## Basic Light pages, all six (`HqPlain.java`, replaces the table above for light_speed, photon_lance, radiant_flare)
| page | server today (unchanged) | effect to call | needs |
|---|---|---|---|
| light_speed | teleport, hurts at 0 | `cast(0)` 8 ticks from the old to the new place, `burst(0)` 12 ticks at the arrival | line at eye height (or G = -0.97) |
| photon_lance | bolt 1.6 blocks a tick, 24 ticks | `cast(1)` 24 ticks with the REAL distance to the hit (spike, splinters and scar behind the foe are drawn at its end), `burst(1)` 20 ticks at the hit | the bolt meets its target later than the cast: either send a second `cast` when it hits, or look the distance up at the start. If nothing is hit: length = reach |
| radiant_flare | nova 5, hurts and blinds at 0 | `zone(2)` 24 ticks | nothing |
| radiant_ward | ward 120 ticks | `burst(3)` 120 ticks, bound to the caster (moves along); `burst(3)` 14 ticks, p 0.6, where a blow lands, +x to the attacker (under 40 ticks = the struck picture) | the blow effect is new: at most one per 10 ticks. Is the mod's Dome.glass |
| dawn_beam | line 18 blocks, hurts at 0 | `cast(4)` 18 ticks, `burst(4)` 16 ticks, p 0.9, per foe hurt (at most 6) | places of the foes. Six bursts cost about 620 faces each on top: draw the full one for the nearest two, the others with half the detail or not at all |
| ultimate_light | wind-up 180, pulses 0/10/20 | `zone(5)` 180 ticks once, `burst(5)` 60 ticks, p 8 = radius 20 | one effect over the whole wind-up (today sent in pieces of at most 80), cut off when the cast breaks; hide the echo effects |
Veil: in the caster's own view the mirrors are half as big, lower, and go round 3.5 times as fast.

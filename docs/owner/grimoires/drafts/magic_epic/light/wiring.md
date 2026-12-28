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
- The drawn lengths, ticks and sizes of the five are those of the Light pages. The Demon Light server numbers differ (its shaft charges 1.2 s, its whip lashes twice, 5 to 8 shards): fit `dur`, the number of lashes and the hit ticks to that book when wiring; do not change the server for the picture.
- Heaven-Splitting Flash draws a cloud deck and a rift 9 blocks up, from 5 to 75 blocks ahead: in a cave or under a roof it must be left out (check the sky over the target), and it must not be culled by the box of the effect.
- Clover Bow in first person now sits on the right; the arrow model (light_bolt) has a slim pointed head.
- Arrows of Judgment: a stuck arrow burns down and splinters 1 to 6 ticks after landing (picture only).
- Ground scars of all light pages are slimmer (`HqLight.scar`), also on pages that were not filmed again.

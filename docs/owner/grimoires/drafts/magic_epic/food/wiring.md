# Needs code / to check in the game
- Nothing here was seen in the game; rows.txt follows the brief's form and was not tried out.
- glutton_s_banquet: the server's own maw (FOOD_MAW) is hidden, the whole spell is the 60 tick zone 4 blocks ahead. The three stabs (ticks 15, 26, 37) are fixed; a shot really eaten in the game additionally gets the small stab drawing where it was (burst, p 0.5). The bite is at tick 48 as on the server and reaches 4.5 blocks round the middle. The zone must keep the direction it was cast in (wolf at the left) and not turn with the view.
- glutton_s_banquet: burst with p under 0.9 is the stab, from 0.9 on the bite. The server sends the bite with 1.3.
- ultimate_food: the server renews the wind-up picture as pieces of at most 80 ticks; the pot needs ONE zone of 190 ticks at radius 16, sent once. Release: FOOD_MAW once, 60 ticks, power 5 (radius = power * 3.2); the two echo pictures (FOOD_FX3) are hidden because the three bites are inside the one release drawing (0, 10, 20). Look whether the server's pulses fall on the same beats.
- ultimate_food: if the wind-up is broken off, stop the zone. The broth is about knee-high and is drawn over uneven ground as a flat sheet: on slopes it will cut through the ground.
- fork_skewer: 1.8 blocks a tick like the shot; stop the cast at the hit and start the burst there. The planted fork stands 1 block below the hit point (ground y = -1): a hit in the air leaves it floating, then better leave the burst's fork out.
- A small stab for each eaten shot costs about 135 faces; the server's own limit on eaten shots per beat is the only cap.
- Models: ten Blender models (food_*.txt), sheet tex/magic_kit_draft.png 1024 x 1024; loose pictures (cloth, broth, iron, splash, scraps, shreds, steam) painted by pantry.py.
- Cotton's gluttons_banquet and gourmets_bite can use the same wolf once the owner has seen it.

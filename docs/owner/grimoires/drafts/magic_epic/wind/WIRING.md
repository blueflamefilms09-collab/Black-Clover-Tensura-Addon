# Wiring

Class HqWind: pages spirit_storm (cast), spirit_of_zephyr and spirit_of_boreas (worn: zone with -Dat=0, body looks along +x). Models from forge.py (Blender, through bl_lib; source wind_forms.blend): wind_zephyr_armour, wind_boreas_armour, wind_sword_zephyr, wind_poleaxe, wind_turf; all on the shared kit sheet (tex/magic_kit_draft.png holds only these; merge with the other models). wind_man, WindFilm and WindStage are for the film only.

Needs code:
* spirit_storm: today a whirl that follows the player, 100 ticks, damage each 20 ticks around them. The drawing is an aimed stream: cast, about 56 ticks, length = distance to what the cross hits, size 1.7. Damage along the line from tick 13 to 34 (e.g. every 5 ticks, same total), knock-back in the direction of the stream. Origin = shoulder of the left arm at z -0.4, not the right hand.
* spirit_of_zephyr: 600 ticks as today. The one cut at tick 32 has no counterpart on the server: either a cone of about 13 blocks at tick 33, or let every sword blow during the form send the cut (then the method cut() needs its own page).
* spirit_of_boreas: 90 ticks, r = 6 * size as today. Damage falls at tick 0 today; the axe reaches the front at tick 40.6 and the wind reaches distance d about 1 to 8 ticks later. Delay damage, frost and push to tick 40 to 48 by distance.
* The worn armour must hide the player's own arms while the pose is not played by an animation library, or play MOVES.md on the player; without that, hand and sword do not meet.
* HqWind.pose() uses static buffers, client render thread only.

## Second round
* forge.py builds the models and the sheet (rows 332-507 hold the painted feathers, x 0-255; the 64x64 player skin at x 256-447 is for the film only: leave it and wind_man.txt out of the game). wind_forms.blend is the Blender source.
* Wings: arm and elbow are model parts (joints wing, tip); the feathers are drawn by HqWind.feathers from the same sheet and follow column "wings open" of MOVES.md.
* The sword is held low across the body after the cut (MOVES.md rows 48-80). No ticks, reach or damage changed.

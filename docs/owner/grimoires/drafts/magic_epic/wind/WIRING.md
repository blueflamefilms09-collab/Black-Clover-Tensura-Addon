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

## Third round
* New pages: spirit_of_euros (part cast, 64 ticks, size 1.5 filmed, length = the 16 blocks of today) and spirit_of_notos (part zone, worn, 60 ticks, r = 5 = size here; the server sends power 1.6, so scale 3.125 as in the old rows). New models: wind_euros_armour, wind_longbow, wind_notos_armour, wind_bulwark, all from forge.py on the same sheet.
* spirit_of_euros: today the damage falls at tick 0. The arrow leaves at tick 20.4 and is through all 16 blocks at 22.6. Damage, push and weakness should fall at tick 21 to 22. NOT changed here, needs a yes. If the wait is not wanted, start the drawing later, at tick 12, with the bow half drawn.
* spirit_of_euros now lasts 64 ticks as a drawing; the old one was shorter. Origin is the cast height (1.5 over the feet) like spirit_storm; the figure is drawn 1.5 lower.
* spirit_of_notos: the ward closes at ticks 8.6 to 13.6, the server protects from tick 0. It flares at 10, 20, 30, 40, 50, the ticks at which the server clears shots and pushes. The picture must follow the caster (sendFollowing). The caster is not held in place by the drawing.
* The dome is Dome.glass (work/epic_ref/Dome.java) unchanged, only recoloured; it costs about 600 of the faces.
* Feathers for Euros are painted at x 256-383, y 397-510 of the sheet.

## Fourth round: the rest of Yuno
* The kit sheet is now 1024 x 1024 (HqWind divides by 1024). New models from forge.py (Blender): wind_hawk, wind_white_bow, wind_rain_sword, wind_ark, wind_saint_armour (worn over wind_zephyr_armour). sylph.py, wind_sylph.txt and the sheet part x 512-1023, y 332-839 are for the film only: in the game the mod draws its own Sylph; leave them out.
* Cast (origin 1.5 over the feet, along the view): tornado_fang 40 ticks as a drawing, length 16; sylphs_breath 46, length 14; gale_white_bow 36, length 40; swift_white_hawk 36, length = the way of the dash. Zone (ground): spirits_hushed_dance 200, size .8; heavenly_wind_ark 60; wind_blades_shower 52, r 5; saint_spirit_of_zephyr 76, r 6. The drawings linger after the acting part ends, so the drawing time sent must be the numbers here.
* Must follow the caster: spirits_hushed_dance, heavenly_wind_ark, saint_spirit_of_zephyr.
* sylphs_breath starts at the hands of the powered Sylph (+0.95 forward, 3.05 over the feet). If she is not out it starts at the same place in the air.
* swift_white_hawk: HqWind moves the body itself in the film (column forward of MOVES.md, 16 blocks). In the game the player moves; the drawing stays where the dash began, so the bird must take the real place of the player (send the entity, or follow with forward = 0).
* heavenly_wind_ark: the deck is at the height of the feet, the hull hangs 0.7 below it; on flat ground it sits in cloud. It is a picture, nobody can be carried that the server does not carry.
* Server timing, for the owner, nothing changed: fang, breath and saint do their damage at tick 0 and the drawing strikes at tick 2 to 3; white bow bolt flies 3.2 blocks a tick and the drawing uses the same speed, leaving at tick 1.6. Still open from before: Euros' arrow (damage at tick 0, arrow at 21) and Notos (the wall must follow the caster).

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

## Fifth round: four repairs and Fanzell
* New model wind_plain_sword (forge.py, Blender). Pages are appended at the end (13 to 17). Everybody who casts these pages gets the plain sword in the hand for the time of the drawing: hide the real item in the main hand meanwhile, or two swords are seen.
* Sylph's Breath: the drawing now starts at the hands of a SMALL Sylph over his left shoulder: +0.32 forward, 2.36 over the feet, 1.0 to the left. In the film she is at -0.10 forward, 1.68 up, 1.0 left, at 0.43 of her powered size. In the game the powered Sylph floats 1.5 behind and 2.9 up: she has to be moved and scaled for this page, else the breath starts beside her.
* Cast from the eye line (origin 1.5 over the feet, along the view): slicing_wind_emperor 20 ticks, length 28, size 1.8 (the front runs 28 * (1 - (1 - t / 15)^3), 0.6 ticks behind the server); ..._wintry_wind 14 ticks, size .7, length 20 or the way to the target; ..._mountain_retreat 14 ticks, length 8, size 2.
* ..._gale: 12 ticks, origin one block over the ground where he STOOD, end one block over where he stands now (as ElementBook.dash sends it). He himself is drawn at the END of the line.
* ..._whirlwind: send it from the eye to the middle of the target, 60 ticks (bind time). Today bind() sends the place of the target instead when the shape "stands": for this page it needs the cast line. HqWind.held(t) guesses how high the target floats (levitation I for 30 ticks); better follow the real entity.
* wintry_wind: the server's four bolts are drawn as entities too; hide their old look when this drawing plays.

## Sixth round: two repairs, the first five pages of everybody
* Pages appended at the end: kamaitachi 18, towering_tornado 19, gust_lane 20, cutting_breeze 21, thiefs_wind_cloud 22. No new model, no change to the sheet for the game.
* Sylph's Breath: show the SMALL form (geo sylph_small, clip "cast") for this page, at -0.10 forward, 1.68 up, 1.0 left of the feet, scale .027 a unit (0.43 of its size). All six clips of the powered form keep the hair upright, so no pose of hers helps. Hair proposal for the powered form: sylph_hair.png, made by sylph_hair.py (rotations only, for the owner to decide; the mod's files are untouched).
* kamaitachi: today a projectile of the Tensura kind (speed 2 a tick) without a drawing. Send one cast from the eye along the view, length = way to what the cross hits, size 1, 20 ticks, and hide the look of the projectile. The sickle flies 2 blocks a tick and leaves at tick 1.
* towering_tornado: zone at the place the server sends, r = 3.5 * size, 100 ticks, as today. It leans up to about 1.2 r to the side at the top; the server's space (1.6 r wide, 2.8 r high) stays. The film moves the dummies itself; in the game the server lifts the foes.
* gust_lane: cast, 24 ticks, size 1, origin one block over the feet, 10 blocks, as today; for everybody it must start at the player, not at SylphCasting.origin.
* cutting_breeze: the drawing holds all three cuts (fan of 0.12, 1.8 blocks a tick): send it ONCE along the view, 14 ticks, size .6, length 20, not once per bolt; hide the bolts' look.
* thiefs_wind_cloud: as the dash is sent today: from where he stood to where he stands, one block over the ground, 12 ticks, size 1. He is drawn at the END of the line.

## Seventh round: two repairs, the second half (Wind is complete, 28 pages)
* Pages appended at the end: wind_veil 23, piercing_tornado_needle 24, killing_kakara_blade 25, ultimate_wind 26, liable_tempest 27. No new model, no change to the sheet.
* cutting_breeze: length = the way to what the cross hits (at most 20), so that the three hits stand where the bolts end. A bolt that hits something nearer is not known to the drawing. For a mark on each foe hit, whatever its distance, GrimoireBook.impact would have to send a drawing per bolt.
* wind_veil: zone at the FEET, following the caster and his yaw, 200 ticks, size 1 (empower sends it one block higher today). The thorns lash on their own beat; the server does not tell when somebody is cut.
* piercing_tornado_needle: cast from the eye, length 20 * size, size 1.2, 22 ticks (line sends 18). The small tornado at the end is part of this drawing: do not send WIND_TORNADO as well. It stands 1.48 under the end of the line, so it hovers when the line ends in the air. Damage on the line is at tick 0, the needle flies ticks 1 to 4.
* killing_kakara_blade: as the dash is sent, from + 1 to where he stands + 1, 14 ticks, size 1; WIND_SLASH and WIND_RING are part of it. The cuts stand at the middle of the way, not at the real foe. They open at tick 6, the damage is at tick 0.
* ultimate_wind: zone = the wind-up, 140 ticks, sent ONCE and cut off when the cast breaks (today it is sent in pieces of at most 80); burst = the release, 100 ticks; both with size = the radius in blocks (20), both at his feet. The three walls leave at ticks 0, 10, 20 of the release (they start to show one tick later): hide the echo effects. The film joins both with -Dthen=140.
* liable_tempest: zone at the aim, r = 6 * size, 100 ticks; WIND_RING is part of it. The claws close at 20, 40, 60, 80, the ticks of the damage, and clench from 82.
* LIGHT RULE for every page: the screen darkens by a quarter at most and only for up to 8 ticks at the hit; ultimate_wind by a third at most in its wind-up, daylight again with the release. Older numbers for darkening do not count any more.

# Compass Magic: wiring (nothing here is done; no damage, timing or text was changed)
Class HqCompass. Figures compass_*.txt (twelve, Blender, models.py, the shapes of the draft) and one sheet, tex/magic_kit_draft.png (nearest, whole). rows.txt is ready to use.

| page | rows.txt | what the server could do better |
|---|---|---|
| useless_north | sphere at the caster (frontburst), mark at the foe, one long needle per shot | the drawn needle is one per send, not tied to the bolt's real hit |
| willful_compass | guard on the caster, a great dial at every bent shot | guard and bent shot are told apart by their length (over 60 ticks = guard) |
| another_atlas | sky dial as zone over the foe, small compass as burst | nothing ends it early if the foe dies |
| compass_rose | the rose on the ground; needles to the foes | the old compasses (COMPASS_ARRAY) are hidden |
| needle_flick | one extra cast, stops at the first body | |
| bearing_step, declination_wave, dead_reckoning, meridian_lance | one cast each, longer than the old send | |
| magnet_draw | the magnet, its lines and the pull in one cast to the foe | drawn lines do not follow a foe that is moved |
| true_heading | burst following him, the whole 200 ticks | what is turned at the cast stays turned |
| lodestone_snare | one cast to the foe | the cage does not follow a moved foe |
| cardinal_volley | one cast of the four needles, a cross at every hit | the four drawn needles go to one place, the server's four seek their own foes |
| safe_bearing, magnetic_storm, cardinal_burst | zone | nothing |
| ultimate_compass | one zone for the whole spell, 250 ticks | still from 145, struck at 160, rings of force at 160, 171, 182 (drawn only) |

No page is left out.
CompassKit's own 3D props (compass, seals, route, turn disc) are a different system and would still draw over these pages: hide them for tagged casts, or the owner keeps them and sees two compasses.

## Cost at most
Under 2300 faces for every drawing, half detail under 1950. No memory taken while drawing, no new entities; one extra visual for needle_flick and the Ultimate.

## Sources
The repo's copy of the English wiki (Useless North: a dark sphere with a floating needle that turns and launches; Willful Compass: a large compass that redirects attacks; Another Atlas: a small compass and a great dial over an area). The other thirteen pages are the mod's own. No canon colour was found: brass and jade follow the mod.

## Not seen
Nothing was seen in the real game: only stills in the film tool (first person, from behind, from the front).

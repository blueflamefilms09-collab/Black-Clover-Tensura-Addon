# Wiring (nothing here is done; no damage, timing or text was changed)
Class HqBlood. Models paint_figures/blood_{body,upper,fore,hand,scythe,frame}.txt + magic_kit_draft.png (Blender, models.py; the pictures of liquid, glass and thin sheet are painted by the same script). Keep the sheet whole and unfiltered (nearest).

| page | what the server sends today | what draws |
|---|---|---|
| red_beast | castCircle, BLOOD_SIGIL 30 ticks, BLOOD_FX1 and BLOOD_ARCS following, 160 ticks | **one zone following the caster, 160 ticks, r 5, turned with the body** (not the head); hide the other three. Blows fall at 0, 10, 20 ... of its clock, like the damage: start both from the same tick |
| | BLOOD_CRESCENT every 40 ticks, 14 ticks | cast along the look, 14 ticks, p 1 |
| | nothing on the foes | optional: burst at each struck foe, 14 ticks, .6 (glass that shatters) |
| scaffold_of_fresh_blood | BLOOD_FX2 at the point, 24 ticks | zone, r 4, **102 ticks** (the slowness lasts 100) |
| | nothing on the foes | **one visual per held foe** (the server has the list, at most 6): burst at the body middle, 98 ticks, +x = the caster's look, **p .6 for the two nearest (whole frame), p .4 for the rest (cords and thorns)**. It does not follow: a foe who gets away (slowness 5 does not nail down) leaves an empty frame. End it when the foe dies |
| | nothing at the caster | cast from the eye, level, 22 ticks: the shoots at the edges of the view (**one more visual**) |
| lifeblood_scythe | BLOOD_FX2 eye -> 5 ahead, 14 ticks | cast, **22 ticks, level** (turn with the look, no pitch, else the arc cuts the ground). Damage at 0; the blade passes the middle at 1.9 and is on the left at 3.2 |
| curse_breaking_blood_cocoon | BLOOD_FX3 at the caster, about 20 ticks | burst **following, turned with the body**, 45 ticks, .6. The heal stays at tick 0, the heartbeats are at 18 and 22, it opens at 28. **It hides the caster from 12 to 28 and they can walk and fight in it**: if that disturbs, stand it still or shorten it |
| blood_bullet | BLOOD_FX1 eye -> 32 blocks, 20 ticks, .9 | cast, 20 ticks; the bullet is at .4 + 1.6 x t, like the bolt. **Stop it when the bolt lands**, else it flies through the wall |
| | BLOOD_FX3 at the end, 20 ticks, .6 | burst, 18 ticks, turned with the flight |
| crimson_rain | MAGIC_CIRCLE 80 ticks, BLOOD_FX3 | **one zone**, 80 ticks, r 4; hide the circle. Needles land at 20, 40, 60 like the damage; **the first volley lands at 4, its damage is at 0**. The lake hangs 6.4 over the ground: under a lower roof it would stand in the ceiling, hand in the free height |
| | nothing at the caster | cast from the eye, level, 22 ticks (**one more visual**) |
| blood_pact | BLOOD_FX3 at the feet, 24 ticks | zone, 30 ticks, r 5, standing where it was cast, turned with the look (no claw stands in the middle of the caster's view) |
| blood_whip | BLOOD_FX1 eye -> end, 18 ticks, 1.2 | cast, 21 ticks, with the look. Damage at 0, the point is out at 2.6 |

- BLOOD_FX1-3 are shared by all pages of this magic and by castCircle: the drawings above need marks of their own.
- The caster is known by the place of the eye. In the caster's own view: the beast shows only hands and forearms, low left and right; the cocoon only threads round the edge; bullet, whip and scythe two thin streams at the edges.
- Darkening: scaffold and scythe .10 at the hit, over after 8 ticks. All others none.
- No blood leaves a foe: what flies at a struck foe is broken glass of the weapon and dust.

## Cost at most (faces, everything of one cast in view)
Red Beast 1332, Scaffold 1730 (three foes held; 2000 with six), Lifeblood Scythe 602, Cocoon 816, Blood Bullet 394, Crimson Rain 1140, Blood Pact 938, Blood Whip 369. Loose parts are halved by `m.some`; beast, scythe and frames are not thinned with distance. No new entities; new packets: the "one more visual" rows, plus one per held foe (at most 6) and, if wanted, one per foe the beast strikes (at most 6 every 10 ticks: leave it out first if traffic matters).

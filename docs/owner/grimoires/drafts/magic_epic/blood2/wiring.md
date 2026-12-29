# Wiring (nothing here is done; no damage, timing or text was changed)
Class HqBlood. Models paint_figures/blood_{body,upper,fore,hand,hound0,hound1,hound2,reaper,spire}.txt (blood_scythe and blood_frame are no longer used, the files stay) + magic_kit_draft.png (Blender, models.py; the pictures of liquid, glass and thin sheet are painted by the same script). Keep the sheet whole and unfiltered (nearest).

| page | what the server sends today | what draws |
|---|---|---|
| red_beast | castCircle, BLOOD_SIGIL 30 ticks, BLOOD_FX1 and BLOOD_ARCS following, 160 ticks | **one zone following the caster, 160 ticks, r 5, turned with the body** (not the head); hide the other three. Blows fall at 0, 10, 20 ... of its clock, like the damage: start both from the same tick |
| | BLOOD_CRESCENT every 40 ticks, 14 ticks | cast along the look, 14 ticks, p 1 |
| | nothing on the foes | optional: burst at each struck foe, 14 ticks, .6 (glass that shatters) |
| scaffold_of_fresh_blood | BLOOD_FX2 at the point, 24 ticks | zone, r 4, **102 ticks** (the slowness lasts 100) |
| | nothing on the foes | **one visual per held foe** (the server has the list, at most 6): burst at the body middle, 98 ticks, +x = the caster's look, **p .6 for the two nearest (whole frame), p .4 for the rest (cords and thorns)**. It does not follow: a foe who gets away (slowness 5 does not nail down) leaves an empty frame. End it when the foe dies |
| | nothing at the caster | cast from the eye, level, 22 ticks: the shoots at the edges of the view (**one more visual**) |
| lifeblood_scythe | BLOOD_FX2 eye -> 5 ahead, 14 ticks | cast, **24 ticks, level** (turn with the look, no pitch). It stands over the shoulder to 2.8, crosses the middle at 4.4, is on the left at 5.2, stands to 11, melts to 20. **Damage is at 0, so the number comes about 4 ticks before the blade.** Either start the drawing 4 ticks earlier, while the page is still being cast, or accept it |
| | nothing on the foes | optional: burst 16 ticks, .6, at 4.3 to 5 (glass that shatters) |
| curse_breaking_blood_cocoon | BLOOD_FX3 at the caster, about 20 ticks | burst **following, turned with the body**, 45 ticks, .6. The heal stays at tick 0, the heartbeats are at 18 and 22, it opens at 28. **It hides the caster from 12 to 28 and they can walk and fight in it**: if that disturbs, stand it still or shorten it |
| blood_bullet | BLOOD_FX1 eye -> 32 blocks, 20 ticks, .9 | cast, 20 ticks; the bullet is at .4 + 1.6 x t, like the bolt. **Stop it when the bolt lands**, else it flies through the wall |
| | BLOOD_FX3 at the end, 20 ticks, .6 | burst, 18 ticks, turned with the flight: glass star, stands to 2.6, then flies off to the sides and back |
| crimson_rain | MAGIC_CIRCLE 80 ticks, BLOOD_FX3 | **one zone**, 80 ticks, r 4; hide the circle. Needles land at 20, 40, 60 like the damage; **the first volley lands at 4, its damage is at 0**. The lake dents about 4 ticks before each volley. The lake hangs 6.4 over the ground: under a lower roof it would stand in the ceiling, hand in the free height |
| | nothing at the caster | cast from the eye, level, 22 ticks (**one more visual**) |
| blood_pact | BLOOD_FX3 at the feet, 24 ticks | zone, 30 ticks, r 5, standing where it was cast, turned with the look (no claw stands in the middle of the caster's view) |
| blood_whip | BLOOD_FX1 eye -> end, 18 ticks, 1.2 | cast, 21 ticks, with the look. Damage at 0, the point is out at 2.6 |
| herd_of_red_beasts | castCircle, BLOOD_SIGIL and BLOOD_DOWNPOUR 100 ticks, BLOOD_FX1 100 ticks, BLOOD_LANCE every 30 ticks | **one zone, 100 ticks, r as the server has it (7 x size)**; hide the other four, lances too. The beasts run round on their own, they do not follow foes: damage every 10 ticks to all inside, as today. Plus the shoots at the caster (cast, level, 22 ticks) |
| | nothing on the foes | optional: burst 14 ticks, .6, every 20 ticks |
| puppet_bloodflow | castCircle, BLOOD_FX1 eye -> body middle, up to 60 ticks | cast eye -> foe, for exactly the control ticks, **turned to the foe but level; the end must sit at the foe's body middle and be led along if one of the two moves** (today it stands still). Jerks at 9, 25, 41 of its clock |
| | nothing on the foe | burst at the body middle, .6, same ticks, following: the four cuffs (**one more visual**). End both when the foe dies |
| blood_spikes | BLOOD_FX2 from the feet, 18 ticks, 1.2 | cast, **26 ticks, starts at the feet, level**. On a slope the row leaves the ground: hand in the ground height or cut it |
| jets_of_blood | BLOOD_FX1 eye -> end, 18 ticks, 1.2 | cast, 22 ticks, with the look. Damage at 0, the streams arrive at 2 |
| thorn_sigil | MAGIC_CIRCLE and BLOOD_FX2, 80 ticks | one zone, 80 ticks, r 5; hide the circle. The thorns run inwards at each blow (every 10 ticks). Plus the shoots (cast, level, 22 ticks) |
| hemorrhage | BLOOD_FX3, 24 ticks | zone, 36 ticks, r 5. Damage at 0, the sheets are closed at 17: the drawing shows the squeeze after the blow. Plus the shoots |
| blood_surge | BLOOD_FX1 from feet + 1 to goal + 1, 12 ticks | cast, 22 ticks, **same two points**. The caster is at the goal at tick 0; the wave runs up behind them |
| blood_frenzy | BLOOD_FX1 following at + 1, 240 ticks | burst following, 240 ticks, 1, **turned with the body, not the head. The claws have to be bound to the hands** (as drawn they stand where the idle pose has the hands and would hang in the air during a blow) |
| sanguine_eruption | castCircle, BLOOD_FX3, 24 ticks | zone, 40 ticks, r 5. Damage and lift at 0; a low wide crown of splashes, highest at 3, set hard at 6, breaks at 12. Plus the shoots |
| ultimate_blood | BLOOD_SIGIL while charging, then BLOOD_DOWNPOUR and BLOOD_SIGIL | **one zone from the start of the wind-up, 262 ticks, r 17, turned with the caster's look at the start**; hide the others. Wind-up 170, blows at 170, 180, 190. If the wind-up is broken off, jump to tick 222 (the sea sinks) |

- BLOOD_FX1-3 are shared by all pages of this magic and by castCircle: the drawings above need marks of their own.
- The caster is known by the place of the eye. In the caster's own view: the beast shows only hands and forearms, low left and right; the cocoon only threads round the edge; bullet, whip and scythe two thin streams at the edges.
- Darkening: scaffold, scythe and eruption .10 at the hit, the ultimate .15 at 170, each over after 8 ticks. All others none.
- No blood leaves a foe: what flies at a struck foe is broken glass of the weapon and dust.

## Changed in the second version (replaces what the lines above say of these)
- **scaffold**: lake, slim posts (blood_spire, 79 faces) and bound foes instead of thorn frames; same visuals, same ticks. Held foe: burst .6 / .4 as before (bonds only).
- **puppet**: the veins come from the fingertips of **one** hand, right. On the foe: holdfasts and the web of veins behind. If possible draw the foe's eyes white with fine red veins for the control ticks (a drawing only).
- **cocoon**: a dark orb closed by veins; same 45 ticks, same burst.
- **scythe**: new Blender figure blood_reaper (286 faces); the wake of the stroke is part of the cast.
- **frenzy**: nothing is worn and nothing hangs on the hands any more, so nothing has to be bound to them: three streams climb round the caster at a distance. Turned with the body.
- **rain**: each volley is a stream that is still joined to the lake when it strikes; land ticks as before (4, 20, 40, 60).
- The shoots at the edges of the view are two thick streams a side.

## Wishes (nothing changed)
Puppet: the foe walks or turns at 9, 25, 41. Cocoon: also for a friend in front. Jets: push other shots along. Page text of scaffold: "crosses of blood" does not match the picture any more, "posts of blood" would.

## Cost at most (faces, everything of one cast in view)
Measured over the whole films: Scaffold 2063 (three foes held), Puppet Bloodflow 672, Cocoon 1005, Lifeblood Scythe 908, Red Beast 1404, Herd 2225, Crimson Sea Reaping 2269, Crimson Rain 2238, Blood Frenzy 853, Blood Pact 966, Blood Whip 379, Blood Bullet 370; Sanguine Eruption 1778, Thorn Sigil 1351, Hemorrhage 1345, Jets 892, Blood Surge 638, Blood Spikes 640.
Loose parts are halved by `m.some`. No new entities. New packets: the "one more visual" rows, plus one per held foe (at most 6).

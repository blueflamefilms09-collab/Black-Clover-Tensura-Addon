# Wiring notes
rows (cast = HqFire):
leo_rugiens FLAMEFX_CAST=cast:50 FLAMEFX_BURST=hide
calidos_brachium FLAMEFX_CAST=hide FLAMEFX_BURST=hide +cast@8*1.5:34
exploding_fireball +cast@16:36

Needs code (server side, not done here):
- leo_rugiens (redraw): the front of the breath now runs with the server's own curve 1-(1-t/22)^3, so nothing on the server has to move. The lion itself stays at the caster.
- calidos_brachium: hit at tick 6 fits. The two side casts are replaced by one.
- exploding_fireball: the server ball leaves at tick 0 and is at 16 blocks at tick 10; the drawn one leaves the hand at tick 4 and arrives at tick 10. Best is a start delay of 4 ticks with a matching speed. The old ball must be hidden, and on a hit before full range the blast must be put at the real point.
- models: out/fire_leo, fire_fist, fire_pitch, fire_rock and the sheet tex/magic_kit_draft.png (165 rows used).
- the hand position (HqFire.hx, hy, hz) is one static value; set it for each caster just before drawing.

# Groups 1 and 2
Rows (page, server effect = what is drawn; hide = the old effect must not be drawn). Sizes are the server's today.
| page | main drawing | hide | ticks |
|---|---|---|---|
| mereoleona_brachium_barrage | burst at the CENTRE of the target, size 1.4*s | FLAME_TRAIL, FIRE_BURST, FLAMEFX_ZONE | 42 |
| mereoleona_purgatory | burst that follows the caster (feet + 1), size 1.1 | FLAMEFX_ZONE, SPIRIT_AURA, FIRE_PILLAR; the FLAMEFX_BURST every 100 ticks may stay | all 400 |
| mereoleona_purgatory_abyss | burst that follows, size 1.4 | same + FX_FIRE_ERUPTION | all 300 |
| mereoleona_hellfire_incarnate | burst that follows, size 1.8 | same + FX_FIRE_ERUPTION, FIRE_PILLAR | all 240 |
| purgatory_flame_burial | burst that follows, size 1 | SPIRIT_AURA | all 300 |
| spiral_flame | cast 24 ticks size 1.2*s (len = real distance), then FLAMEFX_BURST=burst | - | 24 + 24 |
| leopold_deep_spiral_flame | each FIRE_SPIRAL=cast (4x, 1.4*s), FIRE_BURST=zone (feet, 1.2*s*0.9) | - | 22, 22 |
| leopold_crimson_eruption | zone, size r | FX_FIRE_ERUPTION, FIRE_PILLAR, FLAMEFX_BURST | needs 62, server sends 30 |
| wild_bursting_flame | zone at the feet, size r | the three FLAMEFX_BURST | 40 |

Points for the owner / server (nothing changed here):
- barrage: server hits at ticks 0, 4, 8, 12, 16; drawn fists land at 2, 6, 10, 14, 17. Best: start the hits 2 ticks later, the last one 1 tick. The size of the place burst must be read as 1.4 = size 1.
- barrage: the server picks random directions; the drawing has its own fixed five, so nothing needs to be sent.
- purgatory: first burn would fit at tick 5 (blue ignition), today it burns from tick 0.
- abyss: the push at tick 0 fits the wall that runs out in ticks 0-5. A second small pull at ticks 6-12 would fit the picture, but that is a new effect: owner's decision.
- hellfire: hit at tick 0 out to 9 blocks; the wall reaches 9 blocks at about tick 5.
- spiral_flame: the bolt speed 1.7 is the speed of the drill. On an early hit the cast must end there (send the real distance).
- crimson_eruption: hit at tick 24 = the drawn eruption. Send ONE zone of 62 ticks.
- wild_bursting_flame: hits at 0, 6, 12; the lumps come down 3 to 5 ticks after each stamp. Best: 3 ticks later.
- the mantles (purgatory, abyss, hellfire, burial) end with their last 8 ticks: if the spell is cancelled early, send the remaining time as 8.
- purgatory_cremation: NOT drawn, on purpose. For the owner's list only: no source was found for this name; the page exists and stays as it is until the owner decides.
- new model: out/fire_fist_blue.
- no dome, bubble or closed space in any fire page so far, so Dome.glass is not used yet.

- all pages: a darkening of the world (if the game gets one) ends when the fire ends, not when the effect does: deep_spiral_flame at about tick 9 to 14.
- first person: HqFire draws flames at the lower edge when the eye is the caster's own (eye within 0.8 blocks of feet + 1.6). The effect must be drawn in the caster's yaw every frame while it lasts (follow turn, not only place), or the flames slide out of view when the caster turns.

# Repairs of groups 1 and 2
- leopold_deep_spiral_flame: the picture sends two drills forward (0.30 rad to each side of the look) and two backward (2.36 and 3.93 rad). The server still hits in four directions at 45 degrees + 90k. Only the drawing changed; to make both agree the four server directions would have to change: owner's decision.
- new models: out/fire_fist_red (Barrage, Hellfire); fire_fist_blue is darker. Sheet tex/magic_kit_draft.png now uses 225 rows.

# Group 3, Fuegoleon
| page | main drawing | hide | ticks |
|---|---|---|---|
| sol_linea | cast 24 ticks, len = real distance (about 20) ; burst 16 ticks size .45 on each pierced target | the look of the Tensura fire lance | 24 / 16 |
| leo_parma | ONE zone at the TARGET's feet, size 1.6, turned so that +x points away from the caster | FIRE_LION, FIRE_PILLAR, FIRE_BURST, the zones of the repeat | 60 |
| ignis_columna | zone at the aim, size 2.64*s | the burst | 50 |
| salamanders_breath | ONE zone at the caster's feet, turned by the caster's yaw at the cast, size = reach 14*s | the old cone effects | draws 30, server sends 20 |
| spirit_dive | burst that follows the caster, size 1, contact at tick 14.5 like the existing merge | the ghost of the spirit for fire (suggestion) ; the worn pieces stay | 44 |
| flame_armour | ONE burst that follows, about 42 ticks | its burst 26 and zone 40 ; the worn armour stays | 42 |

Points for the owner / server (nothing changed here):
- sol_linea: today no cast effect is sent for this page; one is needed. The lance flies 2.4 blocks a tick, the drawn ray is there at about the same time; the burst belongs to each real hit.
- leo_parma: server hurts at ticks 0, 20, 40; the paws press at 4, 22, 40. Best: first hurt 4 ticks later, second 2 later.
- ignis_columna: in the story the column whirls round himself; the page throws it at the aim. Kept at the aim. Owner's decision.
- salamanders_breath: the server hurts at tick 0, but the jaw of the mod's own dragon opens at tick 8 and it needs 8 ticks to appear. Either start the dragon's clip earlier or hurt at about tick 8: owner's decision. The drawn river comes from 0.8 ahead and 4.2 above the feet (the dragon's mouth). If only the small shoulder Salamander is there (page cost under 20 %, or cooldown), the start point must be its mouth instead.
- purgatory-style first person rule also holds for spirit_dive and flame_armour: draw in the caster's yaw every frame.
- salamanders_breath, own eyes: the drawing sees that the eye stands over the caster and lets the river come from the upper left edge instead of the mouth. For everybody else nothing changed. In the film the dragon is lit by its fire and burns away piece by piece at the end; the mod's own dragon still rises and fades. To get the same in the game its end clip and fade (and a brighter light value while it breathes) would have to change: suggestion.
- leo_parma, redrawn: two paws instead of four (the story shows several; two read far better). The drawing cannot move the target; "pressed down" is shown by paws, ground and sparks only.
- new model: out/fire_paw. geo/ holds baked copies of the mod's own dragon, armour and dive pieces for the film only: do not install them.
- no closed space in this group, so Dome.glass is not used.

## Group 4: Magna and Theresia
| page | how it is called | replaces | ticks |
|---|---|---|---|
| exploding_buckshot | cast at the eye, len 11*s, size 1.2 | FLAMEFX_CAST, both FLAME_TRAILs, FLAMEFX_BURST | draws 30, server sends 16-18 |
| prison_kill_buckshot | cast at the eye, len = distance to the (first) target, size .6 | the five FLAME_TRAILs | draws 36, server sends 14 |
| grand_slam | cast at the eye, len 18, size 1.2; burst at every real hit, size 1.4 | FLAMEFX_CAST, FLAME_TRAIL, FLAMEFX_BURST | 24 and 26 |
| soul_chain_deathmatch | cast from the caster's eye to the target's middle, size 1.5, start AND end follow both every frame | FLAMEFX_CAST, CHAIN_FX1, FLAMEFX_ZONE, SPIRIT_AURA | 160 (film shows 70) |
| flame_rope_binding_formation | cast from the caster's eye to the target's middle, size 1.5, both ends follow | FLAME_TRAIL | as the server says (up to 60) |
| gamblers_base_run | cast at the START point, 1 block above the feet, along the ground, len = blocks moved (8), size 1.5 | FLAME_TRAIL | draws 24, server sends 12 |
| flame_lightning_explosive_cannon | cast at the eye, len 18*s, size 1.2 | FIRE_SPEAR | draws 34, server sends 18 |
| shining_flame_cross | ONE zone at the aim on the ground, size 3.2*s, turned by the caster's yaw at the cast | FIRE_BURST, both FLAME_TRAILs | draws 44, server sends 18 |

Points for the owner / server (nothing changed here):
- With Magna's bat every page starts after the swing: tick 0 of the drawing is the contact (swing tick 8). The films of buckshot and Grand Slam start with the toss, so they show 8 ticks more. Without the bat the same drawing starts at once.
- exploding_buckshot, prison_kill_buckshot, flame_lightning_explosive_cannon, shining_flame_cross: the server hurts at tick 0, the drawn hits land a little later (buckshot 4-7, prison bolts by distance, cannon 1.6, cross middle .4 to ends 5). Prison: the drawing bends five balls round ONE target; if the server spreads the bolts over several foes, call one short cast per foe or keep the bolts' own trails.
- prison_kill_buckshot: the drawn balls land at 9 to 14.2, the real bolts (speed 1.8) at about distance / 1.8: at 14 blocks 7.8. Owner's decision whether the bolts should wait.
- soul_chain_deathmatch: the pull in the drawing comes at 8, 28, 48 ...; the server tugs every 5 ticks only beyond 7 blocks. Purely a look. The even split of the mana from the story does not exist in the mod.
- gamblers_base_run: the server moves the caster at once, the drawing (and the film) needs 4.2 ticks for the way. A real run of 4 ticks would be better: suggestion.
- flame_lightning_explosive_cannon: in the story Magna and Luck do it together. Lightning is blue here like Luck's.
- Theresia's guiding panther has no page: owner's list only.
- new models: out/fire_shot, out/fire_link (pale, coloured by the drawing). fire_pitch is the ball of Exploding Fireball.
- no closed space in this group, so Dome.glass is not used.

## Light, for ALL fire pages (old and new)
Nothing in HqFire darkens the screen. If the game gets a darkening: at most a quarter darker, only round the hit, 8 ticks in all (1 up, 2 full, 5 down), then daylight. Lasting forms do not darken at all. This replaces every older remark here about darkness.

## Second repairs
- leo_parma: call as before (zone at the target, size 1.6, +x away from the caster). New paw model out/fire_paw (own bones for the four claws). Two legs from the sky behind the target; the caster sees the backs of the paws.
- shining_flame_cross: call as before; it MUST be turned by the caster's yaw, the standing cross faces him. Damage area and time unchanged. The upright cross is 7 blocks high at size 3.2.

## Group 5: basic pages
| page | call | instead of | ticks |
|---|---|---|---|
| basic_fireball | cast at the eye, len = blocks to the hit (max 16 to 30), size 1.5; tick 0 = the shot | FLAME_TRAIL + FLAME_EXPLOSION of exploding_fireball, for everybody who is not on Magna's page; hide the entity's own model | way (len-.9)/1.6 + 14 |
| combo_eruption | ONE cast at the eye, len = blocks to the aim, size 1.5*s | FLAME_TRAIL and the 4 FIRE_BURST | len/1.4 + 9 + 11 |
| calderos | ONE zone at the middle, size 1.5*s, NOT turned (the cross lies along the world's axes) | 5 FLAMEFX_ZONE, 5 FLAMEFX_BURST | 34 |
| phoenix_flare | cast at the eye, len 22 or blocks to the hit, size 1.3*s; the mod's own bird stays | FLAMEFX_CAST and FLAMEFX_BURST | (len-1.5)/1.1 + 24 |
| cinder_jab | cast at the eye, len 4*s, size 1*s | FIRE_BURST | 14 |
| smoulder_veil | burst on the body, follows the caster, size 1 | SPIRIT_AURA | 200 |
| ultimate_fire | zone at the caster's feet, size 16, ONE call for the whole gathering | FLAMEFX_ZONE of the charge | 160 |
| ultimate_fire_release | zone at the caster's feet, size 16, once at the release | FIRE_PILLAR and both FLAMEFX_BURST | 60 |

Points for the owner / server (nothing changed here):
- basic_fireball: the drawing flies at the real speed (1.6). The hit of the entity is not known at the cast; either call with the ray's length, or call the flight and stop it. If the target steps aside, picture and hit differ.
- combo_eruption: the four real bolts end at their own distance, the drawing uses one length for all; each ball swells 1.6 ticks before it bursts, the server hurts at the touch.
- phoenix_flare: the bird model sits about 2 blocks above its own position, so today it flies over the crosshair. The film shows it 2.2 blocks lower, its body on the crosshair. That is only where the model is drawn; the hit is on the crosshair already. Needs a yes.
- ultimate_fire: the packets allow 80 ticks and are sent again every 40. The page needs one start time for all 160 ticks (longer life or a start offset in the packet), otherwise the sun starts small again each time. The three pulses are drawn at 0, 10 and 20 as on the server.
- none of these is a closed space, so Dome.glass is not used.
- phoenix_flare, calderos, cinder_jab, smoulder_veil and ultimate_fire have no source in the story: original.

## Group 6: two lions and the basic pillar
| page | call | instead of | ticks |
|---|---|---|---|
| excelitius_leonum | FOUR casts, one for each lion, size .6, each with its own foe: start beside the caster at eye height (side offset (k - 1.5) * 1.5, .4 ahead), turned to the foe, len = distance to it | the four FIRE_LION volleys and the small hit shapes | len/1.8 + 17 (24 at 13 blocks) |
| crimson_lion_king | ONE cast from the server's own start (2 ahead, 1.6 high), len 24, size 2.2*s | the FLAME_1 lion prop (hide it), FLAMEFX_CAST, _BURST, _ZONE | 52 (26 run, 26 burning print) |
| basic_ignis_columna | ONE zone at the aim, size 2.64*s, 50 ticks. For everybody except Fuegoleon; his page ignis_columna keeps the whirl | FLAMEFX_ZONE, FLAMEFX_BURST | 50 |

- excelitius_leonum: the real shots all start at one point, fly 1.8 a tick and curve to their foe; the drawn lions start up to 2.2 blocks to the side and run straight. The time of the hit is the same (distance / 1.8) within a tick. If two lions have the same foe they stand in each other: give the second one a turn of .3 round the foe. If there is no foe the server sends them 20 blocks ahead: draw them with len 20.
- crimson_lion_king starts 5 blocks behind and 3.3 blocks above the start point and comes down over the caster's right shoulder within 6 ticks; from then on it is where the damage is. New model out/fire_king (302 faces, same joints as fire_stray). It turns broadside between tick 7 and 15 and rears there.
- crimson_lion_king: the drawn lion follows the same slowing as the damage (1 - (1 - t/26)^3).
- New model: out/fire_stray (194 faces, 30 boxes, own sheet rows), made by the same script as the others, not in Blender or Blockbench.

## Fire pages still without a drawing
- purgatory_cremation (Mereoleona): no source for the name, waits for the owner.
- spirit_channeling: not a fire spell.
Everybody on the list (Fuegoleon, Leopold, Mereoleona, Magna, Theresia, basic) has all their other pages.


# Redraw for Fuegoleon (lion King, Leo Rugiens, Sol Linea)
- crimson_lion_king: cast 52 ticks from 2 blocks ahead, len = real run (24), size 2.2*s as the server sends it today; draws lion, run, bite and blast; hide FLAMEFX_BURST and the old lion.
- leo_rugiens: cast 50 ticks from the caster, len = real distance (at most 20), size 1.0*s; hide FLAMEFX_BURST.
- sol_linea: cast 24 ticks, len = real distance (server bolt 2.2 blocks a tick, drawn 2.4; use the bolt's), size 1.0*s at the hand; the one hit gets the burst (24 ticks). Hide FIRE_SPEAR and FIRE_BURST.
- textures: tex/magic_own_draft.png is new (43 KB, own soft sheet of flames.py); magic_kit_draft.png grew by 24 KB (rows 376-511). Together 67 KB for all Fuegoleon pages.
- dusk() darkens sky and ground round the viewer: needs a client setting to switch it off, and must be drawn once even if several players cast.
- limits: at most 2175 faces near, some(many, few) further away.

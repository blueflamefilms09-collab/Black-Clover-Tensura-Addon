# Wiring notes
rows (cast = HqFire):
leo_rugiens FLAMEFX_CAST=cast:50 FLAMEFX_BURST=hide
calidos_brachium FLAMEFX_CAST=hide FLAMEFX_BURST=hide +cast@8*1.5:34
exploding_fireball +cast@16:36

Needs code (server side, not done here):
- leo_rugiens: hits along the way should follow the lion, delay about 8 + 14*f instead of 22*(1-cbrt(1-f)). The end hit at tick 22 fits as it is.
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
- purgatory_cremation was not in the order given and is not drawn yet.
- new model: out/fire_fist_blue.
- no dome, bubble or closed space in any fire page so far, so Dome.glass is not used yet.

- all pages: a darkening of the world (if the game gets one) ends when the fire ends, not when the effect does: deep_spiral_flame at about tick 9 to 14.
- first person: HqFire draws flames at the lower edge when the eye is the caster's own (eye within 0.8 blocks of feet + 1.6). The effect must be drawn in the caster's yaw every frame while it lasts (follow turn, not only place), or the flames slide out of view when the caster turns.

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

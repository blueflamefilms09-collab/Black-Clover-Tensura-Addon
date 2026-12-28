# Ice magic wiring (class IceSpells, sheet ice.sheet)

**How to hook it up.** Today the server only picks a drawing by shape (ICE_FX1 = cast, ICE_FX2 = zone, ICE_FX3 = burst, all `IceFlow`).
Every spell below needs one new per-spell tag on its sends (the `SpellLooks` seed tag, which the client now applies only to `PAINT*` shapes),
with the part given here. "Hide" = tag it `SpellLooks.HIDE`. The `MAGIC_CIRCLE` every cast sends stays as it is. Colour = the book colour (0xFF9FE6FF).
Server power to drawn size is `FlowTrios.size` (cast `min(3, power*1.5)`, zone = radius `clamp(power, .7..14)`, burst `power*2`).

| id | sent today (shape, from -> to, ticks, power, delay) | my part takes; hide | server must send additionally | source |
|---|---|---|---|---|
| frost_lance | Tensura ICE_LANCE projectile (dmg 9, speed 2.0); MAGIC_CIRCLE 0.8; ICE_FX1 eye+look*.8 -> eye+look*14, 10 t, 0.8 | cast = ICE_FX1 | burst (pierced) at the projectile's impact, ~14 t, 0.5: nothing sent today | original |
| ice_prison | MAGIC_CIRCLE 1.2; ICE_FX2 t.pos -> +1, hold ticks, max(.9, width*.9); ICE_FX3 centre -> centre-look, 20 t, .8 at start; ICE_FX3 centre -> centre, 28 t, 1.2 after hold | zone = ICE_FX2; burst (break) = the delayed ICE_FX3; hide the ICE_FX3 at start | nothing | original |
| frost_ball | Tensura FROST_BALL projectile (dmg 8, speed 1.6); ICE_FX3 eye+.8 -> eye+1.6, 14 t, .35 | hide ICE_FX3 once cast is sent | cast eye -> eye+look*~19, ~14 t, .7; burst at impact ~20 t, .6 (projectile keeps its own model and hit) | original |
| frozen_ground | MAGIC_CIRCLE at c+.05 (80 t, r/1.6); ICE_FX2 c -> c+1, 80 t, power 4.5 | zone = ICE_FX2 | nothing | original |
| blizzard_crown | ICE_FX3 feet -> feet+1, 24 t, r/3 = 2 (nova, r 6) | zone = that send, with **power = 6** (today's 2 would draw r=2 to the zone part) | change power to the radius | original |
| heavenly_ice_fang | MAGIC_CIRCLE 1; ICE_FX1 g -> g+(0,4,0), 16 t, 1.3s; ICE_FX3 g -> g, 18 t, .9s | zone = ICE_FX3 (power ~1.2s, radius); hide ICE_FX1 (IceFlow's fang row stays available as the old look) | power 1.2s | Black Clover wiki: Ice Magic (Heavenly Ice Fang) |
| icicle_bridge | ICE_FX1 eye -> eye+dir*16s, 18 t, 1.2; ICE_FX3 at the end, 16 t, .8 | cast = ICE_FX1; burst = ICE_FX3 | nothing | Black Clover wiki: Icicle Bridge |
| dissolve | ICE_FX3 feet -> feet+1, 18 t, 1.2; WATER_RING feet+.2 -> c, 18 t, 1.1 | zone = ICE_FX3 sent with power 6 (the reach); hide WATER_RING | power 6 | Black Clover wiki: Dissolve |
| crystal_ice_shield | ICE_FX2 following caster at +1, 200 t, 1; ICE_FX3 p -> p+1, 16 t, 1.0 | zone = ICE_FX2 (the approved IceFlow armour, unchanged); hide ICE_FX3 | nothing | Black Clover wiki: Crystal Ice Shield |
| ice_funeral | MAGIC_CIRCLE 1.4; ICE_FX3 feet -> feet+1, 40 t, 1.6 (hits r=5s) | zone = ICE_FX3 sent with power 5s; hide nothing else | power = radius | Black Clover wiki: Ice Funeral |
| ice_slicer | ICE_FX1 eye -> eye+dir*38, 24 t, .9s; at the hit ICE_FX3 20 t, .6s | cast = ICE_FX1; burst = ICE_FX3 | nothing (the cast runs the full range even when the bolt hits early, as today) | Black Clover wiki: Ice Slicer |
| ice_needle | 2 bolts: ICE_FX1 eye -> eye+d*20, 14 t, .6 each; impact MAGIC_CIRCLE_EXPLOSION .35 | cast = each ICE_FX1; burst (spikes up through the target) replaces the impact flash | burst at impact ~12 t, .4 | Black Clover wiki: Ice Needle |
| jotunns_ice_floe | MAGIC_CIRCLE .9; ICE_FX2 at -> at+1, 20 t, power 4 (mark); after 12 t ICE_FX3 at -> at+1, 24 t, 1.33 | zone = ICE_FX2 (the floe falls, lands at t=12); burst = ICE_FX3 | nothing | Black Clover wiki: Jotunn's Ice Floe |
| cage_of_infinite_hail | MAGIC_CIRCLE; ICE_FX2 field r 5, 100 t | zone = ICE_FX2 (the approved IceFlow zone, unchanged) | nothing | Black Clover wiki: Ice Magic spell category |
| endless_ice_fangs | ICE_FX3 eye -> eye+dir*10s, 18 t, 1.2 (a burst shape sent along a line) | cast = that send | tag it CAST | Black Clover wiki: Ice Magic spell category |

**Not drawn:** ultimate_ice (other system).

**Cost (measured by the film tool, per drawing):** most 1427 faces (dissolve), others 84 to 1106; volley parts (ice_needle) 279 cast and 164 burst. No new packets
except the four optional impact/cast sends above (frost_lance, frost_ball x2, ice_needle), each one small effect per hit.

**Seen only in the film tool**, not in the game.

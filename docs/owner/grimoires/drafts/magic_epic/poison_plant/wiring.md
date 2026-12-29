# Wiring (nothing here is done; no damage, timing or text was changed)
Class HqPoison. Models paint_figures/poison_{head,fang}.txt + magic_kit_draft.png (Blender, models.py; the living plants are painted by the same script). Keep the sheet whole and unfiltered (nearest).

| page | what the server sends today | what draws |
|---|---|---|
| attribute_cut | POISON_PLANT_FX1 feet (+.3) -> end, 14 ticks, size 1 | cast **from the feet, level, 38 ticks**. Damage stays at tick 0; the furrow has run 12 blocks at 3.2 |
| | POISON_PLANT_FX3 at the feet of each foe, 20 ticks, .6 | burst, 30 ticks, best delayed by distance / 3.3 ticks. The film throws the foe up 2.9 blocks: **the lift today is .5, so in the game he hops, the head goes past him** |
| attribute_field | FX1 eye -> place, 12 ticks, .9 | cast, 26 ticks; the bulb lands at 5 |
| | FX2, 180 ticks, r 4.5 | zone, starting **5 ticks after the cast**. The flower breathes out at 5, 20, 40, ... of its own clock; the server hurts at 0, 20, 40 ... of the prop: start both from the same tick |
| | the prop POISON_PLANT_1 (variant 0) | **would stand inside the new flower: hide it** |
| pitcher_swallow | FX1 eye -> foe, 12 ticks | cast; gone by itself at 8. The tendril follows a foe who is at the maw at 5.4 (`HqPoison.drag`). **Today he is pulled .35 a tick (from 8 blocks 17 ticks)**: hand in the real distance, or the tendril is ahead of him |
| | FX2 at the maw (2.2 ahead), `hold` ticks, 1.6 | zone. The wall climbs from 5.5 to 16.5 whether he is there or not; better start it when he arrives. Belly swallows every 10 ticks, like the damage |
| attribute_bolt | FX (WIKI_MAGIC_CAST) from the eye, 24 ticks, .9, 43 long | cast, 26 ticks; the sting is at .9 + 1.8 x t. **Stop it when the bolt lands**, else it flies through the wall |
| | WIKI_MAGIC_BURST at the end, 20 ticks, .6 | burst, 22 ticks, **turned with the flight (+x)**. Ends in the air: it falls as it fades out, no ground needed |
| | nothing on the foes it pierces | send the burst at each struck body |
| attribute_domain | FX2, 200 ticks, size 8 | zone, **turned by the same yaw as the five props** (0, 72, 144 degrees flowers, 216, 288 traps, at .6 r). Pulse every 20 |
| | FX3, 34 ticks; five props POISON_PLANT_1 | **hide both**: the drawing brings its own five |
| attribute_guard | FX3 follows at the body middle, 26 ticks, .7 | burst, **34 ticks, following, turned with the body, not the head**. Shut from 4 to 13, open by 16. **Delay the pieces of the mod's own armour: from 13 to 20** (today 0-12 + 8 ticks: they would grow inside the closed trap) |
| trap_maw | FX3 at the place, 22 ticks, .7 | hidden; instead a cast eye -> place, 22 ticks (bulb, and the plants at the edges of the own view). **The server sends no such line today: one more visual** |
| | the prop, variant 1, 240 ticks | zone with r = 2.4 in place of the prop, 3 ticks after the cast. It must know the snap: set `HqPoison.SNAP` to the ticks since the snap began (-1 = open) **before drawing each trap** and back to -1 after; the prop already knows its phase. Shut at 6, when the bite counts; opens from 22 to 46, ready at 50 |
| spore_burst | FX1 eye -> 8 ahead, 16 ticks, 1.2 | cast, level, **36 ticks**. The rows pop at 2, 4 and 6.5; damage stays where it is |
| | FX3 at 4.8 ahead, 26 ticks | hidden |
| antivenom_graft | FX2 at the feet, 40 ticks, 3.6 | zone, 46 ticks |
| | nothing on the friends | **one more visual for each cleansed friend but the caster**: cast, level, 46 ticks, from the friend's eye to above the caster's feet (same height). The drops rise from the friend and run to the ring. At most as many as were healed; cap it (say 6) |
| thorn_volley | FX1 five times, eye -> foe or 20 ahead, 14 ticks, .6 | cast with p .6, 18 ticks: **one thorn each**, at .2 + 1.4 x t, like the bolt. A foe who walks: the bolt steers, the drawing flies straight |
| | nothing else | **one more visual**: the same cast along the look with p 1.2, 28 ticks = the bush and the plants at the edges of the own view (p >= .9 means bush) |
| | impact at the end, .35 | burst, 22 ticks, .6, turned with the flight, at each struck body |
| nightshade_dart | FX1 eye -> 38 blocks, 24 ticks, .9 | cast, 26 ticks; the berry is at .5 + 1.6 x t. **Stop it when the bolt lands** |
| | FX3 at the end, 20 ticks, .6 | burst, 22 ticks, turned with the flight |
| stinging_nettle_whip | FX1 eye -> end, 18 ticks, 1.2, 8 long | cast, 20 ticks, with the look. The damage is at 0, the whip lies on the line at 1.5. The side nettles stand on the caster's ground (1.5 under the eye): on a steep look or a slope they float or sink, better send it level |
| venom_pod_burst | FX3 at the aimed point, 24 ticks, r / 3 = 1.17 | burst **with the point on the ground**, 30 ticks. Damage at 0, the pod splits at 1.3 |
| | nothing at the caster | cast eye -> place, 26 ticks: only the plants round the caster (**one more visual**) |
| foxglove_seize | FX2 as a line eye -> foe, `hold` ticks (60, short on bosses), 1 | zone **at the foe's feet**, hold + 2 ticks, r = .9 + his width. Turn it so that +x is the caster's look (the stem stands behind and to the left). The heart beats at 9, 17, 27, 39, 53; a short hold only hears the first |
| | | cast eye -> foe, 28 ticks: the young ones that race to him (**one more visual**) |
| hemlock_haze | MAGIC_CIRCLE at the point, 100 ticks | hide: it would glow under the haze |
| | FX2 again every 20 ticks (26 ticks, r / 3), or once for 100 | **one zone**, 100 ticks, r 6, so that it does not start anew each second. Sheds at 0, 20, 40 ... like the damage |
| | nothing at the caster | cast eye -> place, 30 ticks: only the plants round the caster (**one more visual**) |
| ultimate_poisonplant | charge FX2 again every 40 ticks, release FX3 (and MAGIC_CIRCLE_EXPLOSION), echoes FX2 | **one zone from the start of the cast**, r 16, 262 ticks = 170 wind-up + 92 (`AFTER`). Opens at 170, breathes at 170, 180, 190 like the pulses. **Hide all the others**, else several flowers grow into each other. Broken off early: end the zone (better: jump to its last 36 ticks so that it rots). A gap between two leaves lies on +x: send the caster's yaw, else a leaf may stand before their eyes during the wind-up |

- POISON_PLANT_FX2 is also sent by castCircle and by the armour shimmer (power .4): both need a mark of their own, else a small garden flashes up at every cast. Under r 1.4 the zones of attribute_field, attribute_domain and antivenom_graft should not be drawn at all.
- The caster is known by the place of the eye. In the caster's own view the pitcher stops at the foe's chest and its lid hangs to the side, the trap of the armour stops at the edges, the graft and the flowers of the garden stay low. Other players who stand very near the pitcher get the low one too.
- `edge(..)` (leaves, small pitcher, bladder at the lower corners) hangs on +x: guard needs the body's yaw for it.
- Darkening: Burrowing Venom Vine 0.12 and Venom Bloom 0.15 at the hit (170), over after 8 ticks. All others none; the wind-up of the ultimate is not darkened either.
- Tails longer than today are only drawing.
- The mod's own Venomflora armour is unchanged. It is bright green with glowing plates, brighter than everything else in this magic; hiding or recolouring it is the owner's decision.

## Cost at most (faces, one effect, nearest view)
Venom Vine 987 (line and two foes hit), Miasma Bloom 1155, Pitcher Swallow 826, Venom Thorn 296, Toxic Garden 2055, Venomflora Armor 378, Trap Maw 699, Spore Burst 1120, Antivenom Graft 929 (two friends), Toxic Thorn Volley 578 (five thorns, three foes), Nightshade Dart 623, Stinging Nettle Whip 377, Venom Pod Burst 699, Foxglove Seize 1728, Hemlock Haze 1536, Venom Bloom 2164.
Many casts at once go through the present budgets (`m.some` halves the loose parts); flowers, pitcher, lilies, umbels and the great leaves are not thinned with distance. No new entities; new packets: the "one more visual" rows, one each per cast.

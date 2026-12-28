# WindLightSpells wiring

Class `WindLightSpells` (package `com.newuniverse.nusmp.vfx.client.flow`). Register it with the other MagicArt classes and map each (book, page) below to it.
Assets: `assets/anime_multiverse/paint_figures/rest_*.txt` and the kit sheet `tex/magic_kit_draft.png` (built by `models.py`; in the mod it must be merged with the other books' models).

Frame facts: casts run from `from` along +x to `to`. Zones lie on y 0 = the floor (a packet sent at feet+1 needs -1). Bursts are round the middle of a body, ground about 1 below.
"scale" = what to multiply the sent power by so that the drawing gets p = 1 (casts, bursts) or r = the real radius (zones).
The cast circle (MAGIC_CIRCLE, follow, 22-24 t) stays everywhere; gust_lane sends none.

| id (part) | server sends today (shape, from -> to, ticks, power) | takes its place / hide | server would have to add | source |
|---|---|---|---|---|
| gust_lane (cast) | WIND_GALE feet+1 (or Sylph's hand) -> feet+1 + dir*10s, 24 t, 1 | cast, scale 1. Hide WIND_GALE. Half width 1.5 like the hit; ground drawn 1 below | nothing | original |
| slicing_wind_emperor_gale (cast) | WIND_GALE from+1 -> dest+1, 12 t, 1; WIND_RING from+0.2 -> from+1, 16 t, 1.1 | cast on WIND_GALE, scale 1. Hide both | ticks 16 (at 12 the shock at the end is cut short) | en wiki: Fanzell Kruger |
| slicing_wind_emperor_mountain_retreat (cast) | WIND_GALE eye -> eye+8s, 14 t, 2s; FX_WIND_GUST eye -> eye+8, 18 t, 1.3; WIND_RING at feet, 16 t, 1 | cast on WIND_GALE, scale 0.5. Hide all three. Arc is the cone's (about 62 deg each way) | ticks 22; optional damage delay about 6 t | en wiki: Fanzell Kruger |
| slicing_wind_emperor_whirlwind (cast) | WIND_TORNADO eye -> target middle, control ticks (<=60), 1; WIND_RING at target, 20 t, 1 | cast, scale 1, ticks as sent: the one packet draws swing, flight and the hold (rises 1.26 with the 30 t levitation). Hide both | nothing (a foe that cannot be lifted leaves the cuffs up to 1.3 high; following the target would fix it) | en wiki: Fanzell Kruger |
| killing_kakara_blade (cast) | WIND_SLASH from+1 -> dest+1, 12 t, 1; WIND_GALE same, 12 t, 1; WIND_RING at dest, 14 t, 0.9 | cast on WIND_SLASH, scale 1. Hide all three | ticks 18 (at 12 the third set of blades barely shows) | en wiki: Killing Kakara Blade |
| piercing_tornado_needle (cast) | WIND_GALE eye -> eye+20s, 18 t, 1.2; WIND_TORNADO at end, 20 t, 0.6 | cast on WIND_GALE, scale 0.83. Hide both. The line starts beside the shoulder and ends on the aim | ticks 24 preferred (18 works); optional damage delay about 5 t | name: en wiki Wind Magic list; no description found, look designed |
| cutting_breeze (cast) | 3 x WIND_SLASH eye -> eye+20d, 14 t, 0.6 (bolts 1.8/t) | cast, scale 1.67: ONE drawing shows all three crescents. Hide WIND_SLASH | REQUIRED: send one trail (the middle one, along the look) instead of three, or draw only the middle packet | original |
| thiefs_wind_cloud (cast) | WIND_GALE from+1 -> dest+1, 12 t, 1 | cast, scale 1. Hide WIND_GALE | REQUIRED: ticks 40 (the cloud stays after the ride) | en wiki: Thief's Wind Cloud (ch.10, ep.12) |
| wind_veil (zone) | WIND_ZEPHYR follows, pos+1, 200 t, 1 | zone, scale 1, offset -1 to the floor. Hide WIND_ZEPHYR. Opening is at +x: turn with the body if the zone can | facing, only if the opening should be in front | original |
| photon_lance (cast) | LIGHT_BLADE eye -> eye+38.4, 24 t, 0.9s (bolt 1.6/t) | cast, scale 1.11. Hide LIGHT_BLADE | REQUIRED: end the trail when the bolt hits; today the needle would fly on | original |
| photon_lance (burst) | LIGHT_FLARE at hit, 20 t, 0.6s | burst, scale 1.67. Hide LIGHT_FLARE | nothing | original |
| radiant_flare (zone) | LIGHT_FLARE feet -> feet+1, 24 t, 1.67s | zone, scale 3 (r = 5s). Hide LIGHT_FLARE | nothing | original |
| radiant_ward (zone) | LIGHT_FLARE feet -> feet+1, 60 t, 1.4 (the ward lasts 120 t) | zone, follows the player, r unused. Hide LIGHT_FLARE | REQUIRED: 120 t and follow | original |
| dawn_beam (cast) | DIVINE_RAY eye -> eye+18s, 18 t, 1.2 | cast, scale 0.83. Hide DIVINE_RAY | optional damage delay about 4 t | original |
| protecting_light (zone) | LIGHT_FLARE feet -> feet+2, 40 t, 1.6 | zone, scale 5 (r = 8). Hide LIGHT_FLARE | nothing | en wiki (ch.210, Licht and Lemiel), via search summary |
| protecting_light (burst) | nothing per ally | burst on each blessed player (caster too, at most 6) | NEW packet per ally: at ally+1, follow, 60 t, 1 | same |
| karna_moon_trap (zone) | MAGIC_CIRCLE at -> at+1, 100 t, 1.1 (this one only, not the cast circle) | zone, scale 1.82 (r = 2, the trigger). Hide this circle | cancel it when the trap springs (else the pool stays under the jaws) | en wiki: Moonlight Magic list (name only); look designed |
| karna_moon_trap (burst) | LIGHT_FLARE at -> at+1, 24 t, 1.4 (at ground height) | burst, scale 1, origin raised 1 block. Jaws 3.15 across the hinge, blast 3.5. Hide LIGHT_FLARE | nothing | same |

Skipped on purpose: spirit_channeling, spirit_dive, ultimate_*.

Cost: one drawing per packet. Largest: whirlwind about 2000 faces (60 t, one target), needle and protecting_light about 1400. protecting_light bursts up to 6 x 570. No entities; the only new packets are the protecting_light allies (at most 6 per cast, 25 s cooldown).

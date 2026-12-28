# WindSpells wiring

Class `WindSpells` (package `com.newuniverse.nusmp.vfx.client.flow`). Add it where the other MagicArt classes are registered, and map each (book, page) below to it.
Assets: `assets/anime_multiverse/paint_figures/wind_*.txt` and the kit sheet `tex/magic_kit_draft.png` (built by `models.py`; the real mod needs it under its kit sheet name, merged with the other books' models).

Frame facts the drawings rely on: casts run from `from` along +x to `to`, origin about 1.5 above the ground (eye or hand). Zones sit on the floor, are not turned to the caster's facing, and r = size the server sends.
Book colour 0xFF8CFFC2. Every cast also sends MAGIC_CIRCLE (follow, 24 t): keep it. s = build-up size multiplier.

| id (part) | server sends today (from -> to, ticks, power, delay) | takes its place / hide | server would have to add | source |
|---|---|---|---|---|
| kamaitachi (cast) | WIND_SLASH eye -> eye+24, 16 t, s | cast (row scale 1). Hide WIND_SLASH. Sickle moves 1.6/t like the bolt | nothing | en wiki: Crescent Kamaitachi |
| spirit_storm (zone) | WIND_TORNADO follows caster, 100 t, 5s | zone, scale 1. Hide WIND_TORNADO | nothing | en wiki: Wind Magic / Yuno Grinberryall |
| towering_tornado (zone) | WIND_TORNADO aim c -> c+1, 100 t, 3.5s | zone, scale 1. Hide WIND_TORNADO | nothing | en wiki: Wind Magic |
| slicing_wind_emperor (cast) | WIND_EMPEROR origin -> eye+28, 20 t, 1.8s; hits at delay 15*(1-cbrt(1-f)) | cast, scale 1. Hide WIND_EMPEROR. Head = len*ease(t/15), same as the damage | nothing | en wiki: Fanzell Kruger |
| spirit_of_zephyr (zone) | WIND_ZEPHYR follows, 600 t, 1; armour WIND_SPIRIT_DIVE 600 t | zone, scale 1 (r = 1). Hide WIND_ZEPHYR. Leave the armour to its own system | nothing | en wiki: Wind Magic (spirit list) |
| slicing_wind_emperor_wintry_wind (cast, x4) | 4 x WIND_SLASH eye -> target (or eye+20), 14 t, 0.7s; bolts 1.7/t | cast, scale 1. Hide WIND_SLASH | NEEDED for four visible swords: with one foe all four packets are identical and draw as one sword. Send from = eye + side*(k-1.5)*0.6 (`side` already exists in BasicArts.wintryWind) | en wiki: Fanzell Kruger |
| tornado_fang (cast) | instant hit; WIND_GALE pos+1 -> +16s, 20 t, 1.4s; 3 x WIND_TORNADO at 1/4, 1/2, 3/4, 24 t, 1.5s | cast on WIND_GALE, scale 1. Hide GALE and the 3 TORNADOs | optional: delay the damage about 4 t | en wiki: Wind Magic |
| sylphs_breath (cast) | instant cone 14s; WIND_GALE eye->end 22 t 2s; FX_WIND_GUST 22 t 1.6s; WIND_RING eye->end 20 t 1.5s | cast on WIND_GALE, scale 1. Hide all three | optional: delay the damage about 5 t (the breath needs that long to arrive) | en wiki: Wind Magic |
| spirits_hushed_dance (zone) | WIND_ZEPHYR follows 0.8, 200 t (300 in dive); SPIRIT_AURA follows 0.8; WIND_RING every 40 t | zone on WIND_ZEPHYR, scale 1. Hide ZEPHYR, AURA and the repeated RINGs | nothing | en wiki: Wind Magic |
| liable_tempest (zone) | WIND_TORNADO aim c -> c+1, 100 t, 6s; WIND_RING 40 t, 6s | zone on WIND_TORNADO, scale 1. Hide both | nothing | en wiki: Wind Magic (name only; look designed) |
| gale_white_bow (cast) | WIND_SLASH eye -> eye+40, 18 t, s; WIND_GALE same, 0.9s; bolt 3.2/t | cast on WIND_SLASH, scale 1. Hide both. Arrow reaches 40 at t 12.5, like the bolt | nothing | en wiki: Gale White Bow |
| swift_white_hawk (cast) | instant teleport; WIND_GALE from+1 -> dest+1, 16 t, 1.3; WIND_SLASH 14 t 1.1 | cast on WIND_GALE, scale 1. Hide both | nothing | en wiki: Wind Magic |
| heavenly_wind_ark (cast) | WIND_TORNADO follows 60 t 3.5; WIND_RING pos+0.3 30 t 4; WIND_ZEPHYR pos+1 -> pos+2 60 t 1.6 | cast. Hide all three | REQUIRED: one new packet, e.g. WIND_GALE from eye to eye + flat look*10, 60 t, power 1. Nothing sent today carries the facing, so without it the ship cannot be drawn | en wiki: Wind Magic (name; look designed) |
| wind_blades_shower (zone) | WIND_RING aim c -> c+1, 40 t, 5s; 4 volleys (t 0, 8, 16, 24) of WIND_SLASH from 9 above to the ground, 12 t, 1.2 | zone on WIND_RING, scale 1. Hide the RING and the volley slashes | optional: delay each volley's damage 4 t (swords land at 3-4, 11-12, 19-20, 27-28) | en wiki: Wind Magic |
| spirit_of_boreas (zone) | instant hit 6s; FX_SPIRIT_NOVA 24 t 1.6; WIND_RING c+0.2 24 t 6s; WIND_TORNADO follows 30 t 2.2 | zone on WIND_RING, scale 1 (the fade follows whatever length is sent). Hide all three | optional: delay the damage about 6 t (middle of the swing) | en wiki: Wind Magic (spirit list; halberd) |
| spirit_of_euros (cast) | instant line 16; WIND_GALE eye->end 18 t 1.2 | cast, scale 1. Hide WIND_GALE | optional: delay the damage about 6 t | en wiki: Wind Magic (name only); original look |
| spirit_of_notos (zone) | WIND_RING pos+0.1 -> pos+1, 60 t, 1.6 (ward radius is 5) | zone, row scale 3.125 (1.6 -> 5). Hide WIND_RING. The ward follows the caster in the code, so the zone should follow too | follow flag if this packet does not already follow | en wiki: Wind Magic; Sportskeeda (manga ch.360) |
| saint_spirit_of_zephyr (zone) | instant nova 6s; WIND_TORNADO c -> c+1, 24 t, r/3 = 2s | zone, row scale 3 (2 -> 6). Hide WIND_TORNADO. Draw it for 34 t if the row can stretch ticks, else 24 is fine | nothing | en wiki: Wind Magic (name; look designed) |

Not drawn (keep their old effects): gust_lane, slicing_wind_emperor_gale, slicing_wind_emperor_mountain_retreat, slicing_wind_emperor_whirlwind, killing_kakara_blade, piercing_tornado_needle, cutting_breeze, thiefs_wind_cloud, wind_veil.
Skipped on purpose: spirit_channeling, spirit_dive, ultimate_*.

Cost: at most one drawing per page sent; largest are saint_spirit_of_zephyr about 2150 faces (34 t, very long cooldown), wind_blades_shower about 1840, towering_tornado about 1750. No entities and no new packets, except the one for the ark.

# Water Magic: wiring

Class `WaterSpells` (package `com.newuniverse.nusmp.vfx.client.flow`). Files to take: `WaterSpells.java`, `assets/anime_multiverse/paint_figures/water_*.txt`, `tex/magic_kit_draft.png` (kit sheet), `tex/magic_own_draft.png` (water height map; a see-through MAGIC texture, not a firm one). Sources of the art: `models.py`, `own.py`.

## What the server must add for every row
- A per-spell tag (`VfxSpawn.look` / `SpellLooks.tag`): ten spells share `WATERFX_CAST`, five share `WATERFX_ZONE`, so the client cannot tell them apart today.
- A client setting that keeps the old `WaterBcLayer` / props look (rule: old style stays available). With the new drawing on, `WaterBcLayer` and `WaterSpellLayer` must skip tagged effects, and `WaterProps.dragon` / `WaterProps.javelin` entities must not be spawned or drawn.
- `MAGIC_CIRCLE` (24 ticks, at the feet) is left as it is on every spell.

## Frames the drawing expects
- cast: drawn from `from` along `to`; len = distance. Ground is about 1 to 1.5 blocks below `from`.
- zone: origin on the ground (caster's feet or the aim point), r in blocks.
- burst: origin is the middle of a body, ground one block lower. Where the server sends a feet/ground point, raise it by 1 (noted per row).

| id | effects the server sends today (shape, from -> to, ticks, power, colour, delay) | takes its place | hide | server must also send | source |
|---|---|---|---|---|---|
| waterball | none of ours: a Tensura `WaterBallProjectile` (speed 1.4) with its own renderer | cast, burst | the projectile's renderer for this spell (or leave it, then expect two balls) | cast: eye+look*0.6 -> aim, ticks ceil(len/1.4)+5; burst at the hit, 18 ticks, power 1. A real projectile can stop early: end the cast when it hits | ja.wikipedia (海竜の水鞠, name only) |
| roar | `WATERFX_CAST` eye -> end, flight (10..70), 1.2*s, book colour; `WATERFX_BURST` at -> at on end, 26, 1.4*s; dragon prop | cast, burst | WaterBc ROAR and BURST, dragon prop | tag only | ja.wikipedia (海竜の咆哮); web summaries (Sportskeeda, EpicDope, ComicBook) |
| cradle | `WATERFX_ZONE` following the caster, 160, r = 4*s | zone (r = power) | WaterBc CRADLE | tag only | ja.wikipedia (海竜の揺り籠); web summaries |
| aqua_javelin | `WATERFX_CAST` eye -> eye+dir*26, 12, 0.9*s; `WATERFX_BURST` target middle -> feet per hit, 18, 0.5; javelin prop (variant 0) | cast, burst (origin = from) | WaterBc LANCE and BURST, javelin prop | tag only | basic Water page; no canon look found, drawn from the name |
| sea_dragons_nest | `WATERFX_ZONE` c -> c+1 (not following), 200, r = 6*s | zone (r = power) | WaterBc NEST | tag only | ja.wikipedia (海竜の巣: water sphere with whirlpools on it); web summaries |
| sea_dragons_wrath | 3 x (`WATERFX_CAST` eye -> start+dir*22, 24, 1.0*s, delay 3/0/3; `WATERFX_BURST` at -> at on end, 24, 1.1*s; dragon prop) | cast, burst | WaterBc ROAR and BURST, dragon props | tag only | original (mod page) |
| tide_lance | `WATERFX_CAST` eye -> eye+dir*33, 16, 1.3*s; `WATERFX_BURST` per hit 20, 0.8 and at end 24, 1.3*s; javelin prop (variant 1) | cast, burst | WaterBc LANCE and BURST, javelin prop | tag only | original (mod page, after the Valkyrie lance) |
| scale_mail | `WATERFX_ZONE` feet -> feet+1, 60, 2.4 (not following) | zone (r = power) | WaterBc (today it shows the Nest dome here) | tag; better `sendFollowing` so the mail stays on a walking caster | original (mod page) |
| torrent | 3 x `WATERFX_BURST` at feet+flat*2.5k, delay 3k, 22, 1.0*s; `WATERFX_CAST` eye -> eye+look*9*s, 16, 1.1*s | cast, burst (**raise origin by 1**) | WaterBc BURST and ROAR (today a dragon) | tag only | original (mod page) |
| aqua_curtain | `WATER_CRADLE` following, feet+1, 80, 1.1*s, `colorNow`; `WATER_RING` feet+0.2 -> feet+1, 20, 1.2 | zone, anchored at the **feet** (draws radius 3.2 or power if larger; the ward is 3.5) | WATER_CRADLE, WATER_RING | tag only | English wiki (Water Magic category, via search summary; docs/magic/basic_grimoires.md); no look found |
| cascade_destroyer | `WATER_JAVELIN` eye -> eye+dir*18, 14, 0.6*s; 4 bolts (delay 0/2/4/6) each ending in `WATER_SPLASH` at -> at, 14, 0.6*s | cast, burst | WATER_JAVELIN, WaterBc SPLASH | tag only | English wiki (via search summary), Game Rant |
| holy_water_assassination_bullet | `WATER_JAVELIN` eye -> eye+dir*34, 16, 0.7*s; `WATER_BURST` at end, 16, 0.8*s | cast, burst | WATER_JAVELIN, WATER_BURST | tag only | English wiki (via search summary); ja.wikipedia (聖水の凶弾: a giant bullet of water) |
| point_blank_roar | `WATER_DRAGON` eye -> c+1, 8, 1.2; `FX_WATER_CRASH` c -> c, 22, 1.5; `WATER_BURST` c -> c+1, 22, 1.6 (all at once) | cast (for WATER_DRAGON), burst (for WATER_BURST, **origin = to**) | WATER_DRAGON, FX_WATER_CRASH, WATER_BURST | tag only | web summaries (Roar combined with the lance) |
| sea_dragon_god_vortex | `WATERFX_ZONE` centre -> centre+1, 30, 1.67 (radius/3) | zone, **r = power*3** (= 5) | WaterBc (today the Nest dome) | tag only | ja.wikipedia (海竜神の渦, name only); docs say low-confidence fan article |
| sea_dragon_god_tail | `WATER_BURST` eye -> eye+look*7*size, 14, r/4 | **cast** (len = distance) | WATER_BURST | tag saying "draw as cast" | ja.wikipedia (海竜神の尾, name only); docs say low-confidence fan article |
| riptide_undertow | `WATERFX_CAST` eye -> target centre, about 60 (control ticks), 1 | cast | WaterBc ROAR (today a dragon) | tag; better send feet+1 -> target feet+1 (level) so the whirl lies flat on the ground (drawn at 1 block under the line) | original |
| riptide_dash | `WATERFX_CAST` feet+1 -> destination+1, 12, 1 | cast | WaterBc ROAR (today a dragon) | tag only | original |
| tidal_geyser | `WATERFX_BURST` c -> c+1 (c = ground aim point), 24, r/3 | burst, **origin = to** | WaterBc BURST | tag only | original |

## Seen in server code, not changed
- `WaterBc.kindOf` shows every non-following `WATERFX_ZONE` as the Nest and every slow `WATERFX_CAST` as the Sea Dragon, so Scale Mail, the Vortex, Torrent, Undertow and Dash look like other spells today.
- `Batch2.pull` sends the vortex effect with `radius/3`, without the mastery size that its hit radius uses, so the picture does not grow with mastery.
- Aqua Curtain sends power 1.1*s but wards 3.5 blocks: the old picture is much smaller than the ward.

# Earth Magic: wiring

Class `EarthSpells` (package `com.newuniverse.nusmp.vfx.client.flow`). Files to take: `EarthSpells.java`, `assets/anime_multiverse/paint_figures/earth_*.txt` (6 figures), `tex/magic_kit_draft.png` (kit sheet: the figures' skins on top, eight 64x64 block tiles in the bottom row, y 448..511). Sources of the art: `models.py` (Blender, run by `build.sh`). Page order in `pages()` is the order below.

## What the server must add for every row
- A per-spell tag (`VfxSpawn.look` / `SpellLooks.tag`): most pages share `EARTHFAM_BURST` / `EARTHFAM_ZONE`, so the client cannot tell them apart today. With `visual.flowingMagic` off the tag is ignored and the old look stays.
- Tagged effects must be skipped by `EarthSpellLayer` / `EarthFamilyLayer` / `EarthFlow`. Where a spell sends two effects and one drawing replaces both, tag the second with part `HIDE`.
- `MAGIC_CIRCLE` (cast circle) is left as it is.

## Frames the drawing expects
- cast: drawn along +x from the origin to `len`; **the ground is 1.5 blocks below the origin** and level. Where the server sends FEET points, raise `from` and `to` by 1.5. Keep the line level (use from.y for both ends).
- zone: origin on the ground, r in blocks.
- burst: origin is the middle of a body, ground one block lower. Where the server sends feet -> feet+1, anchor at `to`.
- `earth_armor` and `giant_king_of_wisdom` have a front (they face +x): rotate by the caster's yaw.

| id | effects sent today (shape, from -> to, ticks, power) | drawn as | hide | server must also do | source |
|---|---|---|---|---|---|
| spike_line | `STONE_SPIKES` feet -> feet+flat*n (n = int(8*size)), n*2+24, 1; hit k at tick 2k | cast (raise 1.5), len n | STONE_SPIKES | tag | original |
| wall | `EARTH_RISE` base-side*2 -> base+side*2, 30, 1 (4x3 packed mud, 160 ticks) | cast (raise 1.5), len 4: mud pours up both faces of the real blocks | EARTH_RISE | tag | original |
| mother_earth_split | `EARTH_FISSURE` feet -> feet+flat*12*size, 40, 1; instant damage | cast (raise 1.5) | EARTH_FISSURE | tag | original |
| boulder_shot | none of ours: a Tensura boulder projectile (speed 1.4) | cast, burst | the projectile's renderer (or keep it and expect two rocks) | cast: eye+look*0.6 -> aim, ticks ceil((len-2)/1.4)+5; burst at the hit, 20, 1. End the cast early if the projectile stops | original |
| witch_hunter_claws | `EARTH_CLAWS` target feet -> caster eye, 36, r = 2.2*s; `EARTHFAM_ZONE` c -> c+1, 36, r; hit tick 9 | zone at c, r = power (claws shut on tick 9) | EARTH_CLAWS, the zone | tag one, HIDE the other | original |
| rampaging_mother_earth | `EARTH_RAMPAGE` feet -> feet+flat*18*s, 40, 1.2; `EARTHFAM_BURST` feet -> feet+1, 28, 1.4; damage as the wave arrives (same ease as the drawing) | cast (raise 1.5) | both | tag RAMPAGE, HIDE the burst | ja web summaries (暴れ地母神: an earth giant used to attack and move); look original |
| earth_golem | summon: `EARTHFAM_BURST` pos -> pos+1, 22, 1.0*s; slam: `EARTHFAM_BURST` front -> front+1, 24, 1.3*s (damage at once); end: burst 26, 1.3*s | summon: zone at `from`, r = 1.4*power. slam: burst at `to`, p = power | those two (the golem's body model stays; the end burst stays old) | tag only when the construct type is GOLEM (the props class serves nine constructs) | original |
| earth_armor | `EARTHFAM_BURST` feet -> feet+1, 26, 1.3 | burst at `to`, facing the caster's yaw | the burst (the worn armour stays) | tag; better `sendFollowing` | original |
| sinkhole | `EARTHFAM_ZONE` c+0.05 -> c+1, 44, r = 2.6*s; at tick 24 `EARTHFAM_BURST` c -> c+1, 24, r*0.5 | zone r = power, then burst at `to`, p = power | both | tag both | original |
| rising_ground | `EARTHFAM_BURST` c -> c+1 (ground aim point), 24, r/3 (r = 3.5*s) | **zone** at `from`, r = power*3 | the burst | tag as ZONE | original |
| ground_wall | `EARTHFAM_ZONE` feet -> feet+1, 60, 1.2 (not following) | zone (r unused) | the zone | tag; `sendFollowing` so the ramparts stay round a walking caster | original |
| mud_wall_cliff | `EARTH_SPIKES` base-side*2 -> base+side*2, 16, 0.8 (4x3 packed mud, 160 ticks) | cast (raise 1.5), len 4 | EARTH_SPIKES | tag; 30 ticks reads better than 16 (the drawing times itself to dur) | original |
| dirt_clod_seal | `EARTHFAM_ZONE` t.pos -> t.pos+1, control ticks (<= 60), 0.9+width | zone r = power | the zone | tag; follow the bound target if it can still be moved | original |
| giant_king_of_wisdom | `EARTHFAM_ZONE` following the caster, 80, r = 6*s; damage every 10 ticks | zone r = power, facing the caster's yaw (a foot lands on every 10th tick) | the zone | tag | Black Clover wiki "Giant King of Wisdom" (web summary; page itself answered 402) |
| march_of_holy_fools | `EARTH_RAMPAGE` **eye** -> eye+look*18*s, 18, 1.2; instant damage | cast, from as sent, levelled (no raise) | EARTH_RAMPAGE | tag; 30 ticks reads better than 18 | Black Clover wiki, March of Holy Fools / ch. 371 (web summary: many clay figures raised and puppeteered) |

Not drawn: spirit_channeling, spirit_dive, ultimate_earth.

## Cost
Client only, per effect: at most about 1,600 faces (march 1594, Wisdom King 1351, split 950, rampage 850; all others under 800), one extra texture (the kit sheet), no allocation while drawing, counts fall with `m.some`. Server: no new entity and no new tick work. New packets only for boulder_shot (one cast + one burst per throw, to nearby players, under the effect budget); every other row re-tags a packet that is sent already.

## Seen in server code, not changed
- `march_of_holy_fools` uses `ElementBook.line`, which starts an `EARTH_RAMPAGE` at the eye (only `EARTH_SPIKES` starts at the feet), so today's wave runs at head height and follows the look up or down.
- Its damage lands all 18 blocks at tick 0 while the picture travels.
- `rising_ground` sends `radius/3` (`EARTHFAM_BURST` is not in `SolidSpells.stands`), `ground_wall` sends 1.2 and does not follow, though its Resistance is on the caster.
- `mud_wall_cliff`'s effect lasts 16 ticks for a wall that stands 160.

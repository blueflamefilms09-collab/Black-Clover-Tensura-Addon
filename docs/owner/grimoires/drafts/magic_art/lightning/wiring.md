# Lightning: wiring

Class `LightningSpells`, pages in the same order as below. `cast` = hand at 0 along +x to the target; `zone` = ground, radius r; `burst` = round the body centre.
Vertical casts (from the sky) use the same `cast`, turned so local +x points down. Textures/figures: `tex/magic_kit_draft.png`, `assets/anime_multiverse/paint_figures/lightning_{god,bird,lance,drum,man}.txt`
(rebuilt by `models.py`, Blender; merge them with the other folders' kit ramps the same way).
Colour: `b.vfx` sends the book colour 0xFFFFE14A, the Bulls spells send their gold or white; every drawing uses its own colours and needs no tint. Size passed in = sent power (cast/burst, clamped .25..4) or radius (zone). Damage and timing untouched. `s` = GrimoireBook.size(i,p) where the code multiplies by it.

| id | server sends today (shape, from -> to, ticks, power, colour, delay) | drawing takes its place / hide | server would need to send | source |
|---|---|---|---|---|
| chain | per jump (3), delay jump*2: LIGHTNINGFX_CAST prev -> target centre, 12, .7; LIGHTNINGFX_BURST at target, 14, .5 | cast, burst; hide both old shapes | nothing | original |
| thunder_lance | LightningProps.lance entity (LIGHTNING_2 model), 2.4 b/t; LIGHTNINGFX_CAST eye -> eye+28, 12, .8s; on hit/end LIGHTNINGFX_BURST, 18, .9s | cast, burst; the prop lance must not be spawned (it would double the drawn lance) | nothing | original |
| pulsaranta | 3x at k*4: LIGHTNINGFX_CAST eye -> target centre (or +16), 10, .5; homing bolt 1.3 b/t; end LIGHTNINGFX_BURST, 16, .7 | cast, burst; hide old | cast duration = flight time (len/1.3) would match the bolt better | original |
| rising_salim | LIGHTNINGFX_ZONE c, 40, 4.5s (radius); LIGHTNINGFX_CAST c+22 -> c, 14, 2.0s; at tick 4 damage and LIGHTNINGFX_BURST c, 26, 2.0s | cast (sky pillar), zone (the god rises from tick 4), burst; hide old | nothing | Black Clover wiki (English), Lightning Magic spell list / Salim Hapshass: name only, no look found; design own |
| thunderbird_cavalry | 8x at k*2: LightningProps.bird entity (LIGHTNING_1); LIGHTNINGFX_CAST start -> start+dir*14, 10, .5; bolt 1.5 b/t life 26; end LIGHTNINGFX_BURST, 14, .6 | cast, burst; the prop bird must not be spawned | cast should last as long as the bolt (26, len about 39); today the drawn bird stops at 14 blocks while the bolt flies on | original |
| raging_lightning | on cast LIGHTNINGFX_BURST p+1, 22, 1.2; then every 40 ticks for 600: LIGHTNINGFX_CAST foe+7y -> foe, 10, .8; LIGHTNINGFX_BURST foe, 14, .5 | burst with power > .8 = the eruption round the caster, power <= .8 = claw hit; cast = trident strike; hide old. Worn armour (armour_policy) stays | nothing | original |
| thunder_drum | LIGHTNINGFX_ZONE c, 100, 5s (radius); every 10 ticks up to 3x LIGHTNINGFX_CAST foe+8y -> foe, 8, .7 | zone (drum ring, beats every 10 ticks), cast; hide old | nothing | original |
| lightning_surge | up to 4x, every 2 ticks: LIGHTNINGFX_CAST old caster pos+1y -> foe centre, 8, .7; LIGHTNINGFX_BURST foe, 12, .5 | cast, burst; hide old | nothing | original |
| thunderclap_crumbling_orb | LIGHTNINGFX_CAST eye-.3 -> eye+22, 14, 1.0s; FX_LIGHTNING_ARC eye+.8 -> eye+6, 8, .8s; bolt 2.2 b/t radius .9s; end LIGHTNINGFX_BURST, 18, 1.3s | cast, burst; hide the arc too | nothing | Black Clover wiki (English): Thunder God's Gloves / Thunderclap Crumbling Orb (search summary) |
| keraunos | LIGHTNINGFX_CAST from+1 -> dest+1, 14, 1.6s; LIGHTNING_SPEAR same, 12, 1.2s; LIGHTNINGFX_BURST from, 16, 1.2; LIGHTNINGFX_BURST dest, 18, 1.6s; then teleport | cast; burst with power < 1.4 = five arrays at launch, >= 1.4 = landing; hide the spear | nothing | Black Clover wiki (English): Keraunos (search summary) |
| tenjiolia | LIGHTNING_SPEAR hand -> end 30s, 12, 1.2s; FX_LIGHTNING_ARC gold, 12; LIGHTNINGFX_CAST hand -> hand+dir (white), 14, .9; LIGHTNINGFX_BURST end gold, 18, 1.2 | cast must be drawn on the LIGHTNING_SPEAR (full length), burst on the burst; hide the arc and the 1-block CAST | or: send LIGHTNINGFX_CAST hand -> end instead of hand -> hand+dir | original look (no description found) |
| apocalypra_astrauza | 3x ELF_CIRCLE gold 16 ticks before the eye; at tick 12: LIGHTNING_GOD eye -> eye+40s, 24, 2.0s; FX_LIGHTNING_ARC white, 20, 1.6; LIGHTNINGFX_BURST end, 26, 2.4 | cast (arrays 0-12, beam 12-36), burst; hide ELF_CIRCLE, LIGHTNING_GOD, the arc | the cast at tick 0 with duration 36 (LIGHTNINGFX_CAST eye -> eye+40s, power 2) | Black Clover wiki (English): Gaja / Apocalypra Astrauza (search summary) |
| spark_shot | LIGHTNING_SPEAR eye -> eye+38.4, 24, .9s; projectile 1.6 b/t; no burst (b.impact only) | cast on the spear | LIGHTNINGFX_BURST (16, .8) where it hits, or the burst part is never seen; the drawn comet is not cut at an early hit | original |
| volt_step | FX_LIGHTNING_ARC from+1 -> dest+1, 12, 1 | cast on the arc | nothing | original |
| thunder_arrow | LIGHTNING_SPEAR eye -> eye+22s, 18, 1.2 | cast on the spear | nothing | ja wiki name (神鳴の矢), per docs/magic/pages15_batch1.md; look own |
| lightning_stomp | LIGHTNINGFX_BURST p.pos -> +1y, 24, 1.33 | draw zone(r = 4, 24 ticks) on the caster's feet instead of the burst | LIGHTNINGFX_ZONE, radius 4, 24 ticks (or map the burst: r = power*3) | original |
| static_aegis | LIGHTNING_FIEND following the caster, 200, 1 | burst, following the caster; hide LIGHTNING_FIEND (and the armour must not count it as worn gear) | nothing | original |
| volt_barrage | 5x LIGHTNING_SPEAR eye -> target centre (or +20), 14, .6; projectile 1.8 b/t; no burst | cast on the spear | nothing | original |
| thunderstorm_field | MAGIC_CIRCLE ring at c, 100, r/1.6; LIGHTNINGFX_ZONE c, 100 (stands), radius about 6s; damage every 20 | zone; hide the circle and old zone | zone size must be the real radius (the drawing strikes on ticks 0,20,40.. like the damage) | original |
| judgment_bolt | LIGHTNING_SPEAR eye -> eye+24s, 18, 1.2 | cast on the spear | nothing | original |

Not drawn: thunder_boots, thunder_gods_gloves (worn gear, TimeArms/MagicWear), thunder_fiend, black_lightning_battle_fiend (armour look exists, armour_policy "Lightning Armour"), ultimate_lightning (other system).

Cost, worst case (faces per drawing, from draw.sh): drum zone 1894, apocalypra cast 2035, storm zone 1677, judgment 1170; anything sent several at once is under 600 (chain 490, pulsaranta 430/878, bird 251/228 x8, barrage 137 x5). No packets added.

Server code noticed: `LightningBook.chain` (line 53) is not referenced (the page uses `LightningArts::chain`).

# Veil-Dancer Empress (`veil_empress`, SUR archer): kit design

Conventions: `README.md` in this folder. Status: design only.

## 1. Identity
Barefoot empress in layered translucent silver-and-rose veils, jewelled low crown, long black hair with pearls, a **bow of woven light** with petal arrows, a mirror-still lake and a moonlit palace garden. Element: **moonlight, veil, petal**. Role: mobile archer and support: fans of arrows, mirror dodges, healing petals. Weapon engravings if the bow becomes an item (rule 6): `magic_interference`, `barrier_piercing` (to confirm in the engraving tag). Better Combat: bow draw / release handled by the weapon lane (rule 13).

## 2. Gifts and loved items
| Level | Gift |
| --- | --- |
| 3 Close | `veil_petal_shot` (extra) |
| 4 Bonded | `veil_mirror_lake_court` (unique I) + `veil_pearl_mirror` (extra) |
| 5 Sworn | `veil_empress_of_petals` (unique II) + `veil_ten_thousand_petal_arrows` and `veil_moonlit_empress` (ultimates) + `veil_veil_step`, `veil_rosebloom_heal` (extras) |
Loved: `minecraft:pink_petals`, `minecraft:rose_bush`, `minecraft:glow_berries`, `minecraft:cake`. Hated: `minecraft:fermented_spider_eye`.

## 3. Fight priority
panic -> Veil Step (decoy) then Pearl Mirror · allies below 50% -> Rosebloom Heal, Rain of Blossoms · boss or 3+ foes -> Palace Garden of Veils (domain), then Ten Thousand Petal Arrows · single foe -> Moonbeam Arrow, Rose Thorn Snare · foes grouped -> Light-Woven Volley, Pearl Rain · else Petal Shot. Keeps 10+ blocks from foes; strafes while drawing.

## 4. Skills
### Extras (4)
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `veil_petal_shot` | Petal Shot | BOLT x5 (fan) | 40 | 6 | 28 | 0.8 each | Five petal arrows in a fan, each trailing petals. |
| `veil_pearl_mirror` | Pearl Mirror | WARD | 80 | 18 | self | - | A pearl-framed mirror disc for 3 s: projectiles are reflected and she dodges the next melee hit. |
| `veil_veil_step` | Veil Step | DASH (blink) | 60 | 12 | 8 | - | Blink 8 blocks; a silver veil decoy stays 4 s and draws aggro. |
| `veil_rosebloom_heal` | Rosebloom Heal | ZONE (heal) | 100 | 22 | 10 | - | Petals fall in radius 5 for 6 s, healing allies 6% per pulse (every 20 ticks). |

### Unique I: Mirror-Lake Court (`veil_mirror_lake_court`), ONE toggle for 8 passives
| # | Passive | Effect | Base |
| --- | --- | --- | --- |
| 1 | Gossamer Veil | 12% chance to dodge a projectile or melee hit | new |
| 2 | Mirror Walk | walks on still water and powder snow | new |
| 3 | Moonlit Sight | night vision, +25% bow range, longer lock-on | Magic Sense |
| 4 | Thorned Petals | arrows add a small rose-thorn bleed | new |
| 5 | Silvered Aura | allies within 10 blocks +speed and +3% dodge (aura every 20 ticks) | new (aura) |
| 6 | Lightfoot | no fall damage, higher jump | new |
| 7 | Draw Mastery | bow draw 30% faster, extra accuracy | new |
| 8 | Weave of Light | her arrows are made of light: no ammo, no gravity within 30 blocks | new |
Actives (7):
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `veil_light_woven_volley` | Light-Woven Volley | CHAN + ZONE | 120 | 16 | 26 | 0.6 x12 | 1 s draw, 12 arrows rain onto radius 6. |
| `veil_rose_thorn_snare` | Rose Thorn Snare | BOLT (root) | 80 | 14 | 24 | 1.0 | The arrow roots the target in thorned vines for 2 s; thorns pulse. |
| `veil_silver_veil_dance` | Silver Veil Dance | DASH (circle) | 90 | 12 | 8 | 1.0 | A circling dance: silver ribbons cut across foes she passes. |
| `veil_moonbeam_arrow` | Moonbeam Arrow | BEAM | 110 | 14 | 30 | 2.4 | A piercing moon-white beam arrow. |
| `veil_pearl_rain` | Pearl Rain | BOLT x6 (homing) | 100 | 18 | 24 | 0.8 each | Six pearls fall from the sky and home onto foes. |
| `veil_mirror_lake` | Mirror Lake | ZONE | 130 | 30 | 14 | 0.3/pulse | A mirror surface radius 8, 8 s: allies +speed, foes slowed and reflect 20% of their damage back. |
| `veil_palace_garden` | Palace Garden of Veils (DOMAIN) | ZONE | 400 | 100 | 16 radius | 0.4/pulse | 15 s: a moonlit garden, petals fall, foes slowed and dazed, allies heal 3% per second and +25% dodge; client sky turns to moonlit night (local only). |

### Unique II: Empress of Petals (`veil_empress_of_petals`), ONE toggle for 5 passives
| # | Passive | Effect | Base |
| --- | --- | --- | --- |
| 1 | Petal Trail | while moving she speeds up and leaves a cheap petal trail (visual) | new |
| 2 | Coronet Pearl | magicule regeneration +30% | Magicule Regeneration |
| 3 | Silken Resilience | magic damage -20% | Magic Resistance |
| 4 | Hundred-Veil | every 10 s a free veil absorbs the next hit | new |
| 5 | Rose Scent | foes within 6 blocks have a shorter aggro range | new |
Actives (5):
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `veil_veil_cage` | Veil Cage | WARD on foe | 120 | 22 | 18 | 0.5 | Ribbons wrap one foe for 3 s (bosses: slow only). |
| `veil_rain_of_blossoms` | Rain of Blossoms | ZONE | 130 | 24 | 20 | 0.6/pulse | Petals fall for 8 s: foes damaged, allies healed. |
| `veil_dancing_arrow` | Dancing Arrow | BOLT (bounce 5) | 80 | 12 | 26 | 1.3 each | An arrow that bounces between up to 5 foes. |
| `veil_silver_gale` | Silver Gale | BEAM (cone) | 90 | 16 | 10 | 0.8 | Wind of veils: knockback and extinguish allies. |
| `veil_crown_mirage` | Crown Mirage | CALL (3 clones, 8 s) | 160 | 36 | 6 | 0.5 each | Three mirror clones shoot beside her; hard cap 3. |

### Ultimates (2) and awakened forms
| id | Name | Arch. | MP | CD | Rng | x | Effect | Awakened (trust 6) |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `veil_ten_thousand_petal_arrows` | Ten Thousand Petal Arrows | CHAN (2.5 s) + ZONE | 1100 | 270 | 18 radius | 11 total | The bow turns to a full moon of light, a rain of petal arrows falls for 4 s. | **Hundred-Thousand Petals**: arrows home onto foes, +25% MP. |
| `veil_moonlit_empress` | Veil of the Moonlit Empress | BUFF (allies) | 1000 | 300 | 14 radius | - | Veils wrap allies: 3 s invulnerability, 30% heal, cleanse; foes in radius are stunned 3 s (bosses 1 s). | **Eternal Night**: 5 s invulnerability, adds night to the client sky, +25% MP. |

## 5. VFX identity
Palette: silver `#D4DAE8`, rose `#E8708E`, pearl `#FFF4F0`, moon `#BCD4FF`, black `#101018`. Hero shape: **the veil ribbon and the petal swirl** (rotating ring of petals), pearl orbs as accents. Souls / Elden-Ring feel: Miquella / Haligtree: serene, luminous, slow petal fall, pale gold-white light, never loud. Telegraph: a ring of single petals, then they lift. Impact: soft white bloom + ripple ring (water ring at the mirror lake). Aftermath: petals drifting down. Sound mood: harp, glass chime, water. Caster layer: translucent veil shell; draw pose glows on the bow limbs.

## 6. Icon brief
Unique I: lake mirror with a moon and ripple. Unique II: crown with a rose. Petal Shot: five petals fanning. Pearl Mirror: round mirror with pearls. Veil Step: veil outline fading. Rosebloom Heal: rose with falling petals. Light-Woven Volley: arrows raining. Thorn Snare: thorned vine on an arrow. Veil Dance: ribbons circling. Moonbeam Arrow: white beam arrow. Pearl Rain: pearls falling. Mirror Lake: water disc with ripples. Palace Garden: arch with petals. Veil Cage: ribbons around a figure. Rain of Blossoms: blossoms in rain. Dancing Arrow: zigzag arrow. Silver Gale: curled veil in wind. Crown Mirage: three silhouettes. Ultimates: full moon with arrows; veiled figure in light (ultimate frame).

## 7. Worst-case cost and admin ids
Entities: <= 12 arrows (staggered in 2 batches), 6 pearls, 3 clones, 1 zone, 1 decoy per cast. Packets: 1 per cast. Pulses 20 ticks, <= 8 targets. Water-walk is a per-tick check only while she stands near water. Particles <= 170 per cast (petals dominate; far players skip). Admin: `/skilltest` ids `veil_*` (20 ids: 4 extras, 2 uniques, 12 actives, 2 ultimates).

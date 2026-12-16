# Crimson Sovereign (`crimson_sovereign`, SUR warrior): kit design

Conventions: `README.md` in this folder. Status: design only.

## 1. Identity
Dark-haired warlord in black armour trimmed crimson and gold, fur collar, red eyes, a crown of thin blades, a flowing blood-red cape, a **great crimson greatsword** resting on the shoulder, a throne of swords behind him, calm smile. Element: **blood and steel**. Role: commanding duelist: sword rain, bleed, execute. Weapon engravings for the greatsword if made an item (rule 6): `severance`, `barrier_piercing`, a blood / life-steal one from the `#tensura:engraving` list (to confirm). Better Combat: two-handed greatsword attributes (weapon lane).

## 2. Gifts and loved items
| Level | Gift |
| --- | --- |
| 3 Close | `sovereign_crimson_edge` (extra) |
| 4 Bonded | `sovereign_throne_of_swords` (unique I) + `sovereign_blade_crown` (extra) |
| 5 Sworn | `sovereign_crimson_blood_oath` (unique II) + `sovereign_ten_thousand_swords_crown` and `sovereign_final_decree` (ultimates) + `sovereign_bloody_decree`, `sovereign_sanguine_stride` (extras) |
Loved: `minecraft:wither_rose`, `minecraft:netherite_scrap`, `minecraft:sweet_berries`, `minecraft:cooked_beef`. Hated: `minecraft:bone_meal` (he finds it vulgar).

## 3. Fight priority
panic -> Veil of Crimson Mist (lifesteal cloud), then Sanguine Stride out · boss or 3+ foes -> Court of Blades (domain), then Ten Thousand Swords Crown · target below 30% HP -> Execution Verdict, or Final Decree on a boss · gap -> Sword Stair or Sanguine Stride · adjacent -> Crimson Sky Cleave / Thousand Cut · else Crimson Edge. He fights at the front, never retreats unless panicked.

## 4. Skills
### Extras (4)
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `sovereign_crimson_edge` | Crimson Edge | BEAM x3 (arc) | 60 | 7 | 6 | 1.8 total | Three slow red slashes in an arc; leaves bleed. |
| `sovereign_blade_crown` | Blade Crown | CALL (4 blades) + BOLT | 90 | 12 | 22 | 0.9 each | Four thin blades from the crown orbit, then fire at the target. |
| `sovereign_bloody_decree` | Bloody Decree | BUFF + mark | 80 | 18 | 20 | - | Marks a foe; allies deal +20% damage to it for 8 s. |
| `sovereign_sanguine_stride` | Sanguine Stride | DASH | 60 | 10 | 10 | 1.2 | Dash through enemies in a red afterimage; they bleed. |

### Unique I: Throne of a Thousand Swords (`sovereign_throne_of_swords`), ONE toggle for 8 passives
| # | Passive | Effect | Base |
| --- | --- | --- | --- |
| 1 | Sovereign Presence | foes within 10 blocks deal 10% less damage (check every 20 ticks, <= 8 mobs) | new (aura, Oppression-like) |
| 2 | Bloodlust Edge | a kill heals 8% and gives Haste 5 s | new |
| 3 | Crimson Mist | 10% lifesteal on melee and skill hits | new |
| 4 | Blade Mastery | +20% sword damage, +0.5 reach | new |
| 5 | Black Plate | -15% physical and -15% magic damage | Physical Attack Resistance, Magic Resistance |
| 6 | Crown of Thorns | reflects 20% of melee damage to the attacker | new |
| 7 | Commanding Voice | allied followers within 16 blocks +10% damage | new (aura) |
| 8 | Red-Eyed Sight | foes below 30% HP glow red (client); sees invisible within 16 blocks | Magic Sense |
Actives (7):
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `sovereign_sword_stair` | Sword Stair | ZONE (line) | 100 | 12 | 12 | 1.3 | Blades rise in a rising staircase toward the target in 6 steps (0.1 s apart). |
| `sovereign_crimson_sky_cleave` | Crimson Sky Cleave | DASH + NOVA | 130 | 15 | 8 | 2.5 | Leap and an overhead sweep, radius 7. |
| `sovereign_throne_rift` | Throne Rift | ZONE | 150 | 22 | 20 | 1.0 x8 | A rift opens: 8 swords fall over 3 s into radius 6. |
| `sovereign_execution_verdict` | Execution Verdict | BEAM (single) | 120 | 18 | 6 | 4.0 | Single heavy strike; foes below 20% HP die outright (bosses: x2 instead). |
| `sovereign_veil_of_crimson_mist` | Veil of Crimson Mist | ZONE | 110 | 28 | 10 | - | Radius 6, 6 s: allies gain lifesteal, foes are blinded. |
| `sovereign_blood_tithe` | Blood Tithe | NOVA | 100 | 20 | 8 | 1.0 | A ring of blood: damages foes, heals allies by what it deals (cap 30% max HP per ally). |
| `sovereign_court_of_blades` | Court of Blades (DOMAIN) | ZONE | 400 | 100 | 16 radius | 0.7/pulse | 15 s: a forest of swords rises from the ground (visual), foes bleed and take pulses every 20 ticks, allies +25% attack; the throne of swords appears behind him. |

### Unique II: Crimson Blood Oath (`sovereign_crimson_blood_oath`), ONE toggle for 5 passives
| # | Passive | Effect | Base |
| --- | --- | --- | --- |
| 1 | Oath-Bound | allies within 16 blocks share 10% of his lifesteal | new |
| 2 | Bleed Mastery | bleed effects deal x1.5 | new |
| 3 | Sovereign's Will | immune to fear, charm and mind control | Mental Resistance |
| 4 | Blood Armor | below 50% HP: absorption regenerates | new |
| 5 | Sword Recall | thrown / fired blades return and heal 2% on hit | new |
Actives (5):
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `sovereign_thousand_cut` | Thousand Cut | BEAM (rapid) | 150 | 20 | 5 | 3.5 | 12 slashes in 1.5 s on one target. |
| `sovereign_blood_banner` | Blood Banner | ZONE (buff) | 120 | 30 | 6 | - | A crimson banner for 8 s: allies in radius 8 gain crit and haste. |
| `sovereign_gravewalk` | Gravewalk | DASH | 120 | 18 | 16 | 2.0 | Climbs a sword stair into the air and drops on the target. |
| `sovereign_red_moon_slash` | Red Moon Slash | BEAM | 140 | 16 | 18 | 3.0 | A huge crescent, width 6, pierces. |
| `sovereign_subjugation_order` | Subjugation Order | BUFF (area) | 100 | 30 | 12 | - | Low-tier hostile mobs within 12 blocks flee for 6 s (bosses ignore). |

### Ultimates (2) and awakened forms
| id | Name | Arch. | MP | CD | Rng | x | Effect | Awakened (trust 6) |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `sovereign_ten_thousand_swords_crown` | Ten Thousand Swords Crown | CHAN (3 s) + ZONE | 1200 | 280 | 16 radius | 12 total | The crown of blades expands overhead and rains swords for 5 s. | **Throne Eternal**: the throne of swords stands for the whole rain and fires a second wave, +25% MP. |
| `sovereign_final_decree` | Sovereign's Final Decree | CHAN (2 s) + BEAM | 1000 | 260 | 22 | 7 (14 on foes under 50% HP) | A single giant sword falls on the target line; a throne rises at the impact. | **The Last Decree**: width +50%, execution threshold 50% -> 60%, +25% MP. |

## 5. VFX identity
Palette: crimson `#B01A28`, dark crimson `#6E0C1A`, black `#1E1C24` / `#34303C`, gold `#E2B04C` (trim only), fur `#E2DEE0`. Hero shape: **the vertical blade stack (sword stair) and the throne of swords**; crimson mist as a low-lying layer. Souls feel: Mohg / Morgott regal dread: red-black, slow, heavy, silent before the blow. Telegraph: blade tips pushing up through the ground. Impact: red slash line + brief white frame (hit stop style). Aftermath: red mist and cooling blades. Sound mood: drawn steel, low organ, blade rain. Caster layer: red eyes flare; crown blades orbit.

## 6. Icon brief
Unique I: throne of swords silhouette. Unique II: a blood droplet on a blade. Crimson Edge: three red arcs. Blade Crown: crown with four blades. Bloody Decree: red mark on a figure. Sanguine Stride: afterimage dash. Sword Stair: ascending blades. Crimson Sky Cleave: arc from above. Throne Rift: rift with falling swords. Execution Verdict: single blade vertical with a mark. Veil of Crimson Mist: red cloud. Blood Tithe: ring with droplets. Court of Blades: circle of swords. Thousand Cut: crossing slashes. Blood Banner: banner on a blade. Gravewalk: stair into the sky. Red Moon Slash: huge crescent. Subjugation Order: raised hand with a crown. Ultimates: sword crown; one giant sword (ultimate frame).

## 7. Worst-case cost and admin ids
Entities: <= 8 swords (staggered, <= 4 alive), 4 orbit blades, 1 banner, 1 mist zone. Packets: 1 per cast. Pulses 20 ticks, <= 8 targets. Execution kills only non-boss foes under 20%. Particles <= 170 per cast. Admin: `/skilltest` ids `sovereign_*` (20 ids: 4 extras, 2 uniques, 12 actives, 2 ultimates).

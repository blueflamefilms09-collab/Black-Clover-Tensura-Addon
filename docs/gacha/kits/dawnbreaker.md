# Dawnbreaker Knight (`dawnbreaker`, UR warrior): kit design

Conventions: `README.md` in this folder. Status: design only.

## 1. Identity
White-and-gold plate, sunrise-orange cape, three-tier feather wings, sun-disc halo, the Dawnlight greatsword (white blade, gold edge, winged guard with sun disc). Element: **sun / holy light**. Role: frontline knight who rallies allies and burns evil. Weapon engravings if the Dawnlight sword is ever made an item (rule 6): `holy_weapon`, `severance`, `barrier_piercing`. Personality (FollowerFlavour): earnest, dawn-oath language. Cast posture: sword arm up, open hand reaching (matches the model pose).

## 2. Gifts and loved items
| Level | Gift |
| --- | --- |
| 3 Close | `dawn_daybreak_cleave` (extra) |
| 4 Bonded | `dawn_oath_of_first_light` (unique) + `dawn_aegis_of_morning` (extra) |
| 5 Sworn | `dawn_dawnlight_judgement` (ultimate) + `dawn_wingbeat_charge` (extra) |
Loved: `minecraft:honey_bottle`, `minecraft:golden_carrot`, `minecraft:gold_ingot`, `minecraft:sunflower`. Hated (adds to the global list): `minecraft:soul_sand`.

## 3. Fight priority
panic (<35% HP) -> Aegis of Morning, then Wingbeat Charge away · boss or 3+ foes -> Eternal Daybreak (domain), then Dawnlight Judgement when the domain is up · undead / demon in sight -> Radiant Smite · gap > 6 blocks -> Wingbeat Charge or Sunlance Volley · else melee with Daybreak Cleave. Rally of Dawn whenever 2+ allies are within 12 blocks and it is off cooldown.

## 4. Skills
### Extras (3)
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `dawn_daybreak_cleave` | Daybreak Cleave | BEAM (crescent, pierce) | 60 | 8 | 10 | 1.6 | A wide gold-white crescent of sunlight leaves the sword and travels 10 blocks, hitting everything once; undead take +50%. |
| `dawn_aegis_of_morning` | Aegis of Morning | WARD | 90 | 20 | self | - | Four feather plates orbit and absorb 120 damage (scaled by rank); when broken they flare, blinding foes within 5 blocks for 2 s. |
| `dawn_wingbeat_charge` | Wingbeat Charge | DASH | 50 | 12 | 9 | 1.2 | One wing-beat dash along the look direction, hits foes in the lane, leaves a feather trail; ends with a small shove. |

### Unique: Oath of the First Light (`dawn_oath_of_first_light`), ONE toggle for 8 passives
| # | Passive | Effect | Base |
| --- | --- | --- | --- |
| 1 | Radiant Plate | -15% physical damage taken | Physical Attack Resistance |
| 2 | Sunblood | health regeneration, doubled in daylight, quartered at night | Self-Regeneration |
| 3 | Banner of Dawn | allies within 8 blocks get a small regeneration and +1 resistance level; undead in range are set alight (aura check every 20 ticks, nearest 8 only) | new (aura) |
| 4 | Holy Edge | melee and skill hits add holy damage; double vs undead / demons | Holy Attack |
| 5 | Feathered Fall | no fall damage; holding sneak in the air glides slowly | new |
| 6 | Unbroken Vigil | once per 5 minutes, a killing blow instead leaves 1 HP and grants 20% absorption | new (Endure-like) |
| 7 | Dawn Sense | hostile mobs within 24 blocks are marked with a gold pip (client, nearby only); immune to blindness and darkness | Magic Sense |
| 8 | Sunforged | fire and lava resistance, heat haze never hurts | Flame Attack Resistance |
Actives on the wheel (7):
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `dawn_sunlance_volley` | Sunlance Volley | BOLT x3 (pierce) | 80 | 10 | 24 | 1.0 each | Three light lances fly from the halo in a slight fan. |
| `dawn_radiant_smite` | Radiant Smite | CHAN + ZONE | 120 | 18 | 18 | 2.5 | 1 s overhead charge, then a pillar of light drops on the target spot (radius 3), knockup; undead take +50%. |
| `dawn_solar_flare` | Solar Flare | NOVA | 100 | 25 | 10 | 0.8 | White flash from the halo: blinds hostiles 3 s, pushes them back. |
| `dawn_rally_of_dawn` | Rally of Dawn | BUFF (allies) | 150 | 40 | 12 | - | Allies within 12 get Strength, Haste and Regeneration for 10 s; a gold banner of light stands over the knight. |
| `dawn_lightbringers_verdict` | Lightbringer's Verdict | BUFF + mark | 90 | 15 | 20 | 2.0 x3 | Marks a foe; the next 3 hits on it carry holy damage. |
| `dawn_morning_star_dive` | Morning Star Dive | DASH + NOVA | 140 | 22 | 14 | 2.2 | Takes off on the wings, then crashes down: ring radius 5, shove, sparks. |
| `dawn_eternal_daybreak` | Eternal Daybreak (DOMAIN) | ZONE | 400 | 90 | 16 radius | 0.5/pulse | 15 s: a sunrise bubble. Allies inside +30% damage and regeneration; foes slowed and pulsed every 20 ticks; the client sky tint warms to dawn (local only). |

### Ultimate: Dawnlight Judgement (`dawn_dawnlight_judgement`)
CHAN (LONG 3 s), MP 1000, CD 240, Rng 24, x 8. The knight raises the Dawnlight greatsword, wings spread, halo spins up; a beam of sunrise (width 7) falls along the target line. Burns, then leaves a lingering gold ground scar for 4 s (pulse 0.5x). UR has no awakened form (spec: only SUR).

## 5. VFX identity
Palette: white `#FFFCF6`, gold `#F0BE46`, sunrise orange `#FC7A2E`, cream `#FFF6DE`. Hero shape: **the sun disc with 16 rays** (matches the halo on the model). Souls feel: Sunlight Spear / Lothric order, warm, upward light (never a cold flash). Telegraphs: gold ring with ray ticks. Impact: ring + short shake. Aftermath: slow rising gold motes and loose feathers. Sound mood: low horn, choir swell, bright metallic ring. Caster layer: soft halo shell while a charge runs, wings flare on Wingbeat / Dive.

## 6. Icon brief
Unique: rising sun disc over a sword tip, white+gold, orange sky band. Daybreak Cleave: gold crescent on white. Aegis of Morning: four feathers in a ring. Wingbeat Charge: one wing with motion streaks. Sunlance Volley: three lances fanning. Radiant Smite: pillar of light over a ring. Solar Flare: white starburst. Rally of Dawn: banner with sun. Lightbringer's Verdict: sword over a target mark. Morning Star Dive: falling star with ring. Eternal Daybreak: horizon dome with rays. Dawnlight Judgement: the greatsword vertical, beam above (ultimate frame).

## 7. Worst-case cost and admin ids
Entities: <= 3 lances, 4 feather plates (visual only), 1 zone. Packets: 1 per cast within 64 blocks. Zone pulse every 20 ticks, <= 8 targets. Particles <= 180 per cast, 16 rays as 16 quads. Domain and Judgement are the only effects that tint the sky; tint is client-local and skipped beyond 48 blocks. Admin: `/skilltest` ids `dawn_*` (12 ids: 3 extras, 1 unique, 7 actives, 1 ultimate; passives are covered by the unique toggle).

# Winterfang (`winterfang`, UR warrior): kit design

Conventions: `README.md` in this folder. Status: design only.

## 1. Identity
Humanoid white-wolf warrior: white mane and braid, fluffy tail, frost-blue fur-trimmed armour, **two curved ice-fang blades** (dual wield), glowing ice-blue eyes, breath mist, snow base. Element: **frost and the hunt**. Role: fast melee skirmisher / pack hunter. Weapon engravings if the fang blades become items (rule 6): `severance`, `barrier_piercing`, `frost`-themed from the `#tensura:engraving` list (to confirm). Better Combat: dual-wield attributes for the blades are the weapon lane's job; this kit only names them.

## 2. Gifts and loved items
| Level | Gift |
| --- | --- |
| 3 Close | `winter_fang_rend` (extra) |
| 4 Bonded | `winter_pack_alpha` (unique) + `winter_hoarfrost_leap` (extra) |
| 5 Sworn | `winter_fimbulwinter_maw` (ultimate) + `winter_howl_of_the_white` (extra) |
Loved: `minecraft:cooked_mutton`, `minecraft:bone`, `minecraft:blue_ice`, `minecraft:snowball` (cheap, pat-the-mane flavour). Hated: `minecraft:magma_cream`.

## 3. Fight priority
panic -> Ice Prison on the nearest foe, then Hoarfrost Leap away · boss or 3+ foes -> White Hunt (domain), then Fimbulwinter Maw · lone foe -> Pounce Rend, then Glacier Fang Slash · foes at range -> Frost Barrage · gap > 5 -> Glacier Fang Slash (gap closer) · allies low -> Pack Call. Fights in short dashes: attack, retreat 3 blocks, repeat (wolf behaviour).

## 4. Skills
### Extras (3)
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `winter_fang_rend` | Fang Rend | BEAM x2 (cross) | 50 | 7 | 8 | 1.5 total | Two ice crescents cross in an X in front of her; applies Frostbite (slow). |
| `winter_hoarfrost_leap` | Hoarfrost Leap | DASH + NOVA | 60 | 12 | 8 | 1.1 | Leap arc, landing ring (radius 4) leaves frost that slows for 3 s. |
| `winter_howl_of_the_white` | Howl of the White | BEAM (cone) | 90 | 16 | 9 | 0.8 | Head back, cone of breath: knockback, slows, shatters enemy arrows in the cone. |

### Unique: Pack Alpha of the Eternal Winter (`winter_pack_alpha`), ONE toggle for 8 passives
| # | Passive | Effect | Base |
| --- | --- | --- | --- |
| 1 | Frost Pelt | cold resistance, freezing and powder snow never hurt, -10% physical | Cold Resistance |
| 2 | Hunter's Nose | sees mobs through walls within 32 blocks as faint breath puffs (client, nearby only), smells low-HP foes | Godwolf Sense |
| 3 | Snow Stride | +speed on snow and ice, walks on powder snow | new |
| 4 | Pack Bond | allies within 12 blocks get +speed; +5% damage per allied wolf or follower nearby (cap 3) | new (aura) |
| 5 | Frostbite Fangs | her melee hits add stacking Frostbite (slow + weakness, 3 stacks) | new |
| 6 | Bloodscent | +20% damage to foes under 50% HP | new |
| 7 | Whiteout Veil | in snow or rain, mobs beyond 12 blocks lose track of her | new |
| 8 | Rime Counter | a hit bigger than 25% of max HP freezes the attacker for 1 s (internal cooldown 8 s) | new |
Actives (7):
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `winter_glacier_fang_slash` | Glacier Fang Slash | DASH + BEAM | 80 | 9 | 10 | 1.8 | Darts through the lane in a streak of ice, slashing everything. |
| `winter_frost_barrage` | Frost Barrage | BOLT x6 (homing) | 90 | 10 | 22 | 0.7 each | Six ice shards peel off the mane and home onto the nearest foes. |
| `winter_blizzard_circle` | Blizzard Circle | ZONE | 130 | 20 | 12 | 0.5/pulse | Radius 7, 6 s whiteout, pulses every 20 ticks, strong slow, blocks line of sight (visual). |
| `winter_pounce_rend` | Pounce Rend | DASH + chain hit | 110 | 14 | 10 | 2.4 total | Locks a target, 3 rapid claw / blade hits from three angles. |
| `winter_ice_prison` | Ice Prison | WARD on foe | 120 | 22 | 16 | 1.5 on break | Encases one foe in crystal for 3 s; the shatter damages it. Not usable on bosses (slow only). |
| `winter_pack_call` | Pack Call | CALL (2 wolves, 12 s) | 160 | 35 | 6 | 1.0 | Two ice wolves rise from the snow and fight; hard cap 2 per owner. |
| `winter_white_hunt` | White Hunt (DOMAIN) | ZONE | 400 | 95 | 16 radius | 0.4/pulse | 14 s: snowstorm, foes marked and slowed, Winterfang +40% speed and +crit; allies +10% speed. |

### Ultimate: Fimbulwinter Maw (`winter_fimbulwinter_maw`)
CHAN (LONG 3 s), MP 1000, CD 250, Rng 18, x 9. A giant spectral ice-wolf head rises out of the snow at the target and bites down: radius 12 burst, 4 s freeze (1.5 s on bosses). UR: no awakened form.

## 5. VFX identity
Palette: ice `#6EE0FF`, white `#E8EEFA`, snow `#FFFFFF`, deep blue `#2478E6`, navy `#162454`. Hero shape: **the wolf maw / fang crescent** (jagged teeth edge on every slash). Souls feel: Rennala / Snowfield cold, long blue streaks, ice shards spinning. Telegraph: frost ring with fang points. Impact: shatter-crack ring + shard burst. Aftermath: drifting snow and breath mist. Sound mood: wind howl, ice crack, wolf growl. Caster layer: breath mist from mouth, eyes glow brighter during the domain.

## 6. Icon brief
Unique: wolf head in a snowflake ring, white+blue. Fang Rend: crossed ice crescents. Hoarfrost Leap: paw print and arc. Howl of the White: open jaw with cone lines. Glacier Fang Slash: diagonal streak with fang edge. Frost Barrage: six shards fanning. Blizzard Circle: swirl in a ring. Pounce Rend: three claw marks. Ice Prison: crystal block around a silhouette. Pack Call: two wolf heads. White Hunt: snowstorm disc with a mark. Ultimate: giant ice-wolf maw from below.

## 7. Worst-case cost and admin ids
Entities: <= 6 shards, 2 wolves (hard cap per owner), 1 zone. Packets: 1 per cast. Pulses every 20 ticks, <= 8 targets. Particles <= 160 per cast. Hunter's Nose and Whiteout Veil are client-side (nearby only) or checked every 20 ticks. Admin: `/skilltest` ids `winter_*` (12 ids).

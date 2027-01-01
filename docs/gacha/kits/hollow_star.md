# Sovereign of Hollow Stars (`hollow_star`, SUR mage): kit design

Conventions: `README.md` in this folder. Status: design only.

## 1. Identity
Veiled sovereign in an indigo-violet cosmic robe, silver hair, silver circlet, a halo ring carrying dead stars, a hollow galaxy-swirl chest, one hand raised over a small black hole. Element: **void, gravity, dead stars**. Role: control mage that bends gravity and drops stars. Focus: the black hole in her palm (no weapon item).

## 2. Gifts and loved items
| Level | Gift |
| --- | --- |
| 3 Close | `hollow_dead_star_bolt` (extra) |
| 4 Bonded | `hollow_cosmos` (unique I) + `hollow_constellation_snare` (extra) |
| 5 Sworn | `hollow_sovereign_of_stars` (unique II) + `hollow_collapse_of_the_hollow_sun` and `hollow_the_cracked_galaxy` (ultimates) + `hollow_orbit_ring_ward`, `hollow_void_step` (extras) |
Loved: `minecraft:amethyst_shard`, `minecraft:echo_shard`, `minecraft:ender_eye`, `minecraft:glow_ink_sac`. Hated: `minecraft:glowstone_dust` (too bright).

## 3. Fight priority
panic -> Void Step away, then Orbit Ring Ward · boss -> Hollow Firmament (domain), then Collapse of the Hollow Sun, then Cracked Galaxy when allies are low · 3+ foes -> Black Hole, then Meteor Swarm · lone foe -> Singularity Lance · melee foe -> Star Tether then Void Step · otherwise Dead Star Bolt. Keeps 12+ blocks distance.

## 4. Skills
### Extras (4)
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `hollow_dead_star_bolt` | Dead Star Bolt | BOLT (homing, gravity pull) | 50 | 6 | 28 | 1.5 | A pale-grey dead star with a violet core; slightly drags nearby foes toward its path. |
| `hollow_constellation_snare` | Constellation Snare | ZONE | 100 | 16 | 18 | 0.5 | Five star points linked by thin silver lines; foes inside are rooted 2 s. |
| `hollow_orbit_ring_ward` | Orbit Ring Ward | WARD + CALL | 100 | 20 | self | 1.0 | Four dead stars orbit and absorb 150 damage; on break they are flung outward. |
| `hollow_void_step` | Void Step | DASH (blink) | 70 | 14 | 12 | 0.6 | Blink 12 blocks; a small rift at the start pulls nearby mobs in for 1 s. |

### Unique I: Hollow Cosmos (`hollow_cosmos`), ONE toggle for 8 passives
| # | Passive | Effect | Base |
| --- | --- | --- | --- |
| 1 | Voidlight Veil | -25% projectile damage, 10% chance projectiles pass through | new |
| 2 | Star Sense | entities within 28 blocks shown as star dots through walls (client, nearby only) | Magic Sense |
| 3 | Gravity Wake | slow fall, +jump height, no fall damage | Gravity Manipulation |
| 4 | Hollow Chest | 10% of magic damage taken is turned into magicules; magicule regen x1.5 | Magicule Regeneration |
| 5 | Vacuum Lungs | no drowning, no suffocation, no freezing | new |
| 6 | Starlit Orbits | three orbiting dead stars intercept one projectile every 6 s | new |
| 7 | Cosmic Resistance | magic damage -20% | Magic Resistance |
| 8 | Entropy Touch | her hits add Decay (slow + weakness 4 s) | new |
Actives (7):
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `hollow_black_hole` | Black Hole | ZONE (pull) | 180 | 28 | 22 | 1.2/pulse | Radius 9, 5 s, pulls foes toward the centre, pulses every 10 ticks; lens ring spins. |
| `hollow_meteor_swarm` | Meteor Swarm | ZONE (delayed) | 160 | 24 | 24 | 1.2 x7 | Seven dead stars fall over 3 s into radius 8. |
| `hollow_singularity_lance` | Singularity Lance | CHAN + BEAM | 130 | 14 | 24 | 2.2 | 1 s charge, then a thin violet-white beam that pierces. |
| `hollow_star_tether` | Star Tether | BOLT (pull) | 80 | 12 | 20 | 0.8 | A silver chain of light yanks a foe to her side and stuns 1 s. |
| `hollow_eclipse` | Eclipse | ZONE | 110 | 30 | 16 | - | Radius 12, 6 s: the area goes dark, foes lose target tracking and take 10% more damage. |
| `hollow_nova_collapse` | Nova Collapse | NOVA (delayed) | 170 | 26 | 14 | 3.0 | A star contracts to a point for 1 s, then bursts in a ring (radius 8). |
| `hollow_firmament` | Hollow Firmament (DOMAIN) | ZONE | 400 | 100 | 18 radius | 0.7/pulse | 15 s: the sky becomes a starfield void (client only), enemies slowed and cannot jump, dead stars pulse them every 20 ticks. |

### Unique II: Sovereign of Stars (`hollow_sovereign_of_stars`), ONE toggle for 5 passives
| # | Passive | Effect | Base |
| --- | --- | --- | --- |
| 1 | Crown of Dead Stars | each kill within 30 s adds one star (max 5), +4% damage each | new |
| 2 | Void Tolerance | darkness, wither and void damage nullified | Darkness Attack Nullification |
| 3 | Constellation Memory | with 3+ stars, all cooldowns -10% | new |
| 4 | Starlit Grace | sneak while falling: glide; night vision | new |
| 5 | Gravitic Stability | knockback immunity | new |
Actives (5):
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `hollow_starfall_beam` | Starfall Beam | BEAM x3 | 140 | 16 | 22 | 1.6 each | Three vertical star beams strike in a line, 0.4 s apart. |
| `hollow_rift_gate` | Rift Gate | CALL (2 rifts) | 120 | 40 | 20 | - | Two linked rifts for allies, 10 s, teleport between them. |
| `hollow_lens_ring` | Lens Ring | WARD | 100 | 25 | self | - | 4 s: projectiles are bent back at their shooter. |
| `hollow_gravity_mine` | Gravity Well Mine | CALL (max 3 mines) | 90 | 12 | 14 | 1.5 | Sets a hidden mine that pulls and damages when stepped near. |
| `hollow_constellation_seal` | Constellation Seal | NOVA | 150 | 20 | 12 | 4.0 | Spends all stars: burst x(stars) damage. |

### Ultimates (2) and awakened forms
| id | Name | Arch. | MP | CD | Rng | x | Effect | Awakened (trust 6) |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `hollow_collapse_of_the_hollow_sun` | Collapse of the Hollow Sun | CHAN (3 s) + ZONE | 1100 | 280 | 28 | 12 | A black sun opens (radius 20), pulls foes for 8 s, then collapses into a nova. | **Event Horizon**: radius 28, bosses are pulled slowly, nova x14, +25% MP. |
| `hollow_the_cracked_galaxy` | The Cracked Galaxy | ZONE | 1000 | 300 | 20 | 1.5/pulse | A cracked galaxy appears overhead for 10 s: stars rain on foes (pulses 20 ticks), allies heal 5% per second. | **Galaxy Reborn**: second ring, rift gates open for allies, +25% MP. |

## 5. VFX identity
Palette: indigo `#2A1A5E`, violet `#7A4CE0`, silver `#DDE2F0`, void black `#0A0614`, star white `#FFFFFF`, prism highlights (cyan / pink pixel accents). Hero shape: **the ringed black hole with a lens ring** and the **halo of dead stars**. Souls feel: Rennala / Night Sorcery comet blue-violet, dead-silent, slow. Telegraph: constellation lines drawn on the ground. Impact: inward implosion then ring. Aftermath: pale stars drifting. Sound mood: low drone, glass chime, deep thump. Caster layer: dead stars orbit while a charge runs; the chest galaxy swirls faster.

## 6. Icon brief
Unique I: ringed black hole with galaxy swirl. Unique II: crown of five stars. Dead Star Bolt: grey star with violet core. Snare: five linked stars. Orbit Ring Ward: ring of four stars. Void Step: rift arch. Black Hole: spiral disc. Meteor Swarm: stars falling. Singularity Lance: thin violet beam. Star Tether: chain of light. Eclipse: dark disc with corona. Nova Collapse: shrinking ring and a burst. Firmament: starfield dome. Starfall Beam: three vertical beams. Rift Gate: two doors. Lens Ring: ring with bent ray. Gravity Mine: small orb with rings. Seal: five stars in a circle. Ultimates: black sun with accretion disc; cracked galaxy ring (ultimate frame).

## 7. Worst-case cost and admin ids
Entities: <= 7 stars (staggered, never more than 3 alive), 3 mines (hard cap per owner), 2 rifts, 1 zone. Packets: 1 per cast. Pulses >= 10 ticks (black hole) else 20, <= 8 targets, pull strength capped. Sky tint client-local only. Particles <= 180 per cast, black hole is 4 quads + a 30-cap ring. Admin: `/skilltest` ids `hollow_*` (20 ids: 4 extras, 2 uniques, 12 actives, 2 ultimates; awakened forms are tested with the trust-6 admin switch).

# Fenrir (`fenrir`, SUR beast): kit design

Conventions: `README.md` in this folder. Status: design only.

## 0. How Fenrir is wired today (checked in the code, 2026-12-16)
Card only. It is the 16th card in `gacha/GachaCards.java` (appended last, `GachaSelfTests` asserts that), has flavour lines and a perk (`FollowerFlavour`: "*growl* Unchained me.", snow perk, "lets you pat its frost mane") and card art mapping in `client/gacha/GachaArt.java`. No gift row yet in `FollowerTrustRules.gifts`. The follower body is the generic humanoid `GachaFollowerEntity` (extends Tensura's `TensuraHumanoidEntity`); only the Wavecaller Adept has a custom cube model (`GachaFollowerRenderer.MODEL_FILE`), so Fenrir shows the rarity skin until its quadruped `.bbmodel` (design in `docs/owner/art/npc_designs/fenrir/design.md`) is wired by the model lane. This kit does not need that model: skills are entity-agnostic, VFX anchor on the entity position. **Not to be confused with the Beast Will "Fenrir" form** (`beastwill/BeastWillLook.FENRIR`, `fenrir_will`): different system, left untouched (rule 17); this kit uses the `gleipnir_` id prefix to avoid any clash.

## 1. Identity
Giant icy-white wolf, lunging, snarling, glowing cyan eyes, shaggy mane, plume tail, golden crescent collar, **Gleipnir: long broken golden chains** dragging from the collar, blue aura and lightning. Element: **frost and storm, chain-breaker rage**. Role: raging bruiser that grows stronger the closer to death it is. No weapon item (claws and fangs); engravings only matter if a "Fenrir's Collar" item is ever added (rule 6: `severance`, `magic_interference`).

## 2. Gifts and loved items
| Level | Gift |
| --- | --- |
| 3 Close | `gleipnir_chain_lash` (extra) |
| 4 Bonded | `gleipnir_chain_breakers_rage` (unique I) + `gleipnir_rending_pounce` (extra) |
| 5 Sworn | `gleipnir_wolf_of_final_winter` (unique II) + `gleipnir_gleipnir_breaks` and `gleipnir_ragnarok_howl` (ultimates) + `gleipnir_frost_howl`, `gleipnir_storm_fang` (extras) |
Loved: `minecraft:bone`, `minecraft:cooked_porkchop`, `minecraft:chain`, `minecraft:blue_ice`. Hated: `minecraft:lead` (it reminds him of being bound).

## 3. Fight priority
panic (<35% HP) -> NOT retreat: Fang Storm and Iron-Fang Bite (rage rises as HP falls); heal only through bites · boss or 3+ foes -> Ragnarok Hunt (domain), then Gleipnir Breaks · gap -> Hunt Leap, Skoll's Chase · single foe -> Lightning Maw, Glacial Claw Swipe · crowd -> Gleipnir Snap, Gjallar Howl · allies need haste -> Aurora Howl. Keeps contact with the target (melee brawler).

## 4. Skills
### Extras (4)
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `gleipnir_chain_lash` | Chain Lash | BEAM (whip) | 40 | 6 | 8 | 1.4 | Swings the broken chains in a whip arc; pulls the first foe toward him. |
| `gleipnir_rending_pounce` | Rending Pounce | DASH | 60 | 10 | 10 | 2.0 | Lunge onto a target, claws rend, bleed. |
| `gleipnir_frost_howl` | Frost Howl | NOVA | 80 | 18 | 10 | 0.5 | A howl ring: foes slowed and frightened 3 s, projectiles in range shatter. |
| `gleipnir_storm_fang` | Storm Fang | BEAM (chain, 3 hops) | 70 | 12 | 14 | 1.2 each | A lightning bite arc jumps between up to 3 foes. |

### Unique I: Chain-Breaker's Rage (`gleipnir_chain_breakers_rage`), ONE toggle for 8 passives
| # | Passive | Effect | Base |
| --- | --- | --- | --- |
| 1 | Shackle Fury | +0.5% damage per 1% missing HP (max +40%) | new |
| 2 | Frost Mane | cold, freezing immunity; -10% physical | Cold Resistance |
| 3 | Primal Senses | sees mobs through walls within 40 blocks as scent trails (client, nearby only) | Godwolf Sense |
| 4 | Storm Fur | when hit, sparks 0.3x on the attacker (internal cooldown 1.5 s) | Electricity Resistance (lightning flavour) |
| 5 | Unleashed Gait | +25% speed, higher jump | new |
| 6 | Broken Links | immune to root, bind and slow; binding magic is resisted | new (Gleipnir defiance) |
| 7 | Giant's Hide | +20% max health | new |
| 8 | Pack Authority | tamed wolves and allied followers within 12 blocks get +10% damage | new (aura) |
Actives (7):
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `gleipnir_snap` | Gleipnir Snap | NOVA | 90 | 12 | 8 | 1.5 | The chains burst outward in a golden ring; knockback. |
| `gleipnir_lightning_maw` | Lightning Maw | CHAN + BEAM | 110 | 12 | 14 | 2.2 | Jaw opens, lightning gathers for 0.6 s, then a beam. |
| `gleipnir_glacial_claw` | Glacial Claw Swipe | BEAM (cone) | 70 | 9 | 7 | 1.8 | Three frost slashes in a cone; freezes 1 s. |
| `gleipnir_hunt_leap` | Hunt Leap | DASH | 100 | 16 | 14 | 2.4 | Leaps over foes onto a marked target, stuns 1 s. |
| `gleipnir_aurora_howl` | Aurora Howl | BUFF (allies) | 140 | 40 | 14 | - | Allies in radius 14 get Speed and Strength for 8 s; aurora ribbons in the air. |
| `gleipnir_fang_storm` | Fang Storm | CHAN (spin) | 110 | 20 | 4 | 0.8/pulse | A 4 s whirl of claws, radius 4, pulses every 10 ticks. |
| `gleipnir_ragnarok_hunt` | Ragnarok Hunt (DOMAIN) | ZONE | 400 | 110 | 18 radius | 1.2/strike | 15 s: storm clouds and snow; lightning strikes a foe every 20 ticks (<= 6 per pulse); Fenrir +50% speed. |

### Unique II: Wolf of the Final Winter (`gleipnir_wolf_of_final_winter`), ONE toggle for 5 passives
| # | Passive | Effect | Base |
| --- | --- | --- | --- |
| 1 | Hungry Maw | 12% lifesteal on bites and claws | new |
| 2 | Winter's Hunter | +25% damage vs foes slowed or frozen | new |
| 3 | Beast Instinct | 8% chance to dodge any hit | new |
| 4 | Hide of the Ancient | a single hit cannot deal more than 35% of max health | new |
| 5 | Roar Aura | foes within 8 blocks deal 10% less damage (check every 20 ticks, <= 8 mobs) | new (aura) |
Actives (5):
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `gleipnir_gjallar_howl` | Gjallar Howl | NOVA (waves) | 120 | 30 | 12 | 0.6 | Two shock rings 0.5 s apart; stun 1.5 s (bosses: slow). |
| `gleipnir_iron_fang_bite` | Iron-Fang Bite | BEAM (single) | 90 | 14 | 4 | 3.0 | One huge bite: bleed, he heals 10% of damage. |
| `gleipnir_skolls_chase` | Skoll's Chase | DASH (run) | 110 | 22 | 20 | 0.5/pulse | A 5 s sprint trailing an ice-and-lightning line that pulses behind him. |
| `gleipnir_ice_spear_rain` | Ice Spear Rain | BOLT x6 | 100 | 16 | 20 | 1.2 each | Six frozen spears rise from the ground and fly at the target. |
| `gleipnir_chain_web` | Chain Web | BEAM x3 | 120 | 24 | 18 | 0.6 | Chains lash out to up to 3 foes and hold them for 2 s (bosses: 0.8 s). |

### Ultimates (2) and awakened forms
| id | Name | Arch. | MP | CD | Rng | x | Effect | Awakened (trust 6) |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `gleipnir_gleipnir_breaks` | Gleipnir Breaks | CHAN (2 s) + BEAM | 1100 | 270 | 24 line | 10 | The chains snap, a giant spectral Fenrir lunges across a 24-block line and bites shut; freezes and rends everything in the lane. | **Unchained Fenrir**: the spectral wolf stays 6 s and bites again, +25% MP. |
| `gleipnir_ragnarok_howl` | Ragnarok Howl | ZONE (CHAN 2 s) | 1200 | 300 | 24 radius | 1.5/pulse | A world-ending howl: 8 s lightning-and-blizzard storm, pulses every 20 ticks, <= 10 targets. | **Twilight of the Gods**: sky turns to storm dusk (client only), +25% MP. |

## 5. VFX identity
Palette: ice white `#E8F0FF`, cyan `#58E0FF`, deep blue `#2060C0`, storm violet `#5A4AA0`, gold `#E8B84C` (chains only). Hero shape: **the broken golden chain** (links as hollow quads flying outward, trailing glowing ends) and the **wolf head silhouette** in the ultimates. Souls feel: Elden Ring storm-giant / Hoarah Loux gravity: heavy beats, ground cracks under each leap, lightning with a held pause. Telegraph: chain links tensing in a ring on the ground. Impact: gold ring + blue lightning fork + ground crack decal (client only). Aftermath: ice crystals and static sparks. Sound mood: chain clank, wolf snarl, thunder. Caster layer: eyes glow cyan, mane crackles with sparks at low HP.

## 6. Icon brief
Unique I: a golden chain broken over a wolf head. Unique II: wolf head in a snowflake. Chain Lash: whip of links. Rending Pounce: claw marks over a leap arc. Frost Howl: open jaw with rings. Storm Fang: fanged bolt. Gleipnir Snap: gold ring with links. Lightning Maw: open jaw with beam. Glacial Claw: three blue slashes. Hunt Leap: wolf leaping, target mark. Aurora Howl: howl with ribbons. Fang Storm: spinning claws. Ragnarok Hunt: storm cloud with strike. Gjallar Howl: two rings. Iron-Fang Bite: fang with a drop. Skoll's Chase: ice line with bolt. Ice Spear Rain: spears. Chain Web: links across a net. Ultimates: giant spectral wolf with snapped chain; wolf under a storm sky (ultimate frame).

## 7. Worst-case cost and admin ids
Entities: <= 6 spears, 1 spectral wolf, 1 zone; strikes in the domain are instant hits, no entities. Packets: 1 per cast. Pulses >= 10 ticks (Fang Storm), else 20, <= 8 targets (domain <= 6). Ground-crack decal client-local, capped 8 live. Particles <= 180 per cast. Admin: `/skilltest` ids `gleipnir_*` (20 ids: 4 extras, 2 uniques, 12 actives, 2 ultimates). Fenrir is the only card of the eight whose model is not a player-sized humanoid; skill hit shapes use the entity bounding box, so they stay correct when the quadruped model is wired.

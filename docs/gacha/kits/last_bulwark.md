# The Last Bulwark (`last_bulwark`, SUR tank): kit design

Conventions: `README.md` in this folder. Status: design only.

## 1. Identity
Colossal knight in battered silver-and-crimson plate, kneeling lunge, a **fortress-gate tower shield** with a glowing sigil, crimson cape in ragged strips, crimson plume, open gauntlet raised. Element: **iron, sigil, oath**. Role: the party's wall: taunt, absorb, shield allies, then release. Weapon item engravings if ever made (rule 6, the shield counts as a held item): `barrier`-themed from the `#tensura:engraving` list. Shield uses the vanilla shield block path (rule 13).

## 2. Gifts and loved items
| Level | Gift |
| --- | --- |
| 3 Close | `bulwark_gate_slam` (extra) |
| 4 Bonded | `bulwark_unbroken_gate` (unique I) + `bulwark_bannerfall` (extra) |
| 5 Sworn | `bulwark_siege_warden` (unique II) + `bulwark_wall_that_does_not_fall` and `bulwark_holding_the_tide` (ultimates) + `bulwark_sigil_wall`, `bulwark_rubble_quake` (extras) |
Loved: `minecraft:iron_ingot`, `minecraft:shield`, `minecraft:cooked_beef`, `minecraft:bread`. Hated: `minecraft:cobweb` (it is stuck in his armour).

## 3. Fight priority
He is bait: (a) 2+ foes within 10 -> Bannerstorm (taunt), then Gate of Judgement when projectiles are around · boss -> The Fortress Stands (domain), Wall That Does Not Fall when allies drop under 50% · ally below 20% -> Guardian's Vow · foes adjacent -> Siege Breaker or Gate Slam · gap -> Bulwark Bash · he never leaves allies: stays within 8 blocks of the owner.

## 4. Skills
### Extras (4)
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `bulwark_gate_slam` | Gate Slam | BEAM (short cone) | 50 | 8 | 4 | 1.3 | Shield bash cone, knockback + 1 s stun, taunts. |
| `bulwark_bannerfall` | Bannerfall | ZONE (buff) | 100 | 25 | 6 | - | Plants a torn banner for 10 s: allies in radius 8 gain armour +4 and knockback resistance. |
| `bulwark_sigil_wall` | Sigil Wall | WARD (panels) | 90 | 20 | 4 | - | Three sigil panels stand 3 blocks ahead for 8 s, absorb 200 damage total, stop projectiles. |
| `bulwark_rubble_quake` | Rubble Quake | NOVA | 70 | 12 | 6 | 1.0 | Stomp ring, radius 6, slows and rattles debris. |

### Unique I: Unbroken Gate (`bulwark_unbroken_gate`), ONE toggle for 8 passives
| # | Passive | Effect | Base |
| --- | --- | --- | --- |
| 1 | Fortress Plate | -30% physical damage | Physical Attack Resistance |
| 2 | Immovable | knockback and push immunity | new |
| 3 | Guardian's Aggro | hostiles within 10 blocks prefer him as target (checked every 20 ticks, at most 8 mobs) | new |
| 4 | Intercept | 30% of damage dealt to allies within 6 blocks is taken by him instead | new |
| 5 | Sigil Regeneration | regeneration out of combat x4, in combat small | Self-Regeneration |
| 6 | Shield Mastery | blocks fully with the shield, shield never disabled by axes, blocks arrows without damage | new |
| 7 | Last Stand | below 30% HP: +40% resistance | Pain Resistance |
| 8 | Scars of Siege | 50% less duration of slow, weakness, fear | new |
Actives (7):
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `bulwark_bulwark_bash` | Bulwark Bash | DASH | 90 | 14 | 8 | 1.5 | Shield forward charge, pushes everything in the lane. |
| `bulwark_gate_of_judgement` | Gate of Judgement | WARD | 110 | 22 | 5 | - | A vertical gate sigil stands for 5 s and reflects 60% of projectile damage. |
| `bulwark_bannerstorm` | Bannerstorm | BUFF + taunt | 120 | 30 | 14 | - | Taunts everything within 14 blocks for 5 s, he takes 40% less damage. |
| `bulwark_siege_breaker` | Siege Breaker | NOVA | 130 | 16 | 5 | 2.4 | Overhead slam, shockwave radius 5, cracked ground. |
| `bulwark_rampart` | Rampart | WARD (allies) | 160 | 40 | 6 | - | Dome over allies in radius 6: absorbs 300 damage total, 8 s. |
| `bulwark_retaliation_pulse` | Retaliation Pulse | BUFF + NOVA | 100 | 25 | 8 | stored | For 6 s he stores damage taken, then releases it as a ring. |
| `bulwark_fortress_stands` | The Fortress Stands (DOMAIN) | ZONE | 400 | 110 | 14 radius | - | 16 s: a ring of wall segments rises around the zone (visual only); allies -50% damage and no knockback; foes are softly pushed back at the edge. |

### Unique II: Siege Warden (`bulwark_siege_warden`), ONE toggle for 5 passives
| # | Passive | Effect | Base |
| --- | --- | --- | --- |
| 1 | Warden's Toll | each blocked hit gives a Toll (max 10), +1% damage each, decays after 20 s | new |
| 2 | Stoneward | explosion damage immunity | new |
| 3 | Bastion Reach | allies within 4 blocks take -10% damage | new (aura) |
| 4 | Dusk Vigil | at night: regeneration and +10% damage | new |
| 5 | Rubble Step | ignores cobweb, powder snow, soul sand slow | new |
Actives (5):
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `bulwark_barricade_line` | Barricade Line | ZONE (line) | 110 | 24 | 12 | - | Five sigil pillars in a line, 8 s, block movement softly (push) and projectiles. |
| `bulwark_guardians_vow` | Guardian's Vow | BUFF + DASH | 150 | 60 | 24 | - | Pulls the weakest ally (under 20% HP) behind him, heals 40%, and shields them 5 s. |
| `bulwark_shatter_ground` | Shatter Ground | BEAM (line) | 90 | 14 | 12 | 1.4 | A crack runs forward, foes in it are launched. |
| `bulwark_siege_horn` | Siege Horn | NOVA (cone) | 100 | 28 | 10 | 0.6 | Horn blast: knockback, 2 s stun on non-bosses. |
| `bulwark_tide_breaker` | Tide-Breaker | NOVA | 140 | 20 | 8 | 4.0 | Spends all Toll: shockwave x(Toll). |

### Ultimates (2) and awakened forms
| id | Name | Arch. | MP | CD | Rng | x | Effect | Awakened (trust 6) |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `bulwark_wall_that_does_not_fall` | The Wall That Does Not Fall | WARD (CHAN 2 s) | 1100 | 300 | 20 radius | 6 release | A colossal gate sigil: for 10 s all allies in 20 blocks take -80% damage and he taunts all; the stored damage is released as a shockwave. | **The Gate Eternal**: 15 s, allies who would die survive once at 1 HP, +25% MP. |
| `bulwark_holding_the_tide` | Holding the Tide of Shadow | ZONE (rolling) | 1000 | 300 | 24 | 12 over time | He plants his knee: a tide of shadow rolls toward him, shield hand glowing; foes are damaged and pushed back for 8 s. | **Dawn Behind the Wall**: the tide turns to light, allies are healed 5% per second, +25% MP. |

## 5. VFX identity
Palette: warm steel `#8E8A92`, dark steel `#58545F`, light steel `#C8C2C4`, crimson `#801622`, dark crimson `#500E18`, gold `#E2B03E`. Hero shape: **the gate sigil** (a ring with a vertical cross bar and 8 rays, as on the model). Souls feel: Artorias / Havel, heavy, slow, sparks of grinding metal, stone dust. Telegraph: sigil ring on the ground. Impact: dust ring, sharp spark burst, camera shake (the heavy one). Aftermath: dust and falling pebbles. Sound mood: iron bell, deep stone thud, chain rattle. Caster layer: sigil glows through the shield while a ward is up.

## 6. Icon brief
Unique I: gate shield with glowing sigil. Unique II: banner over a crossed shield. Gate Slam: shield with impact lines. Bannerfall: torn crimson banner. Sigil Wall: three panels. Rubble Quake: ring with rocks. Bulwark Bash: shield with motion bars. Gate of Judgement: standing gate. Bannerstorm: horn + banner. Siege Breaker: shield overhead, ring below. Rampart: dome with plates. Retaliation Pulse: shield with outward arrows. Fortress Stands: castle wall ring. Barricade Line: five pillars. Guardian's Vow: hand reaching a figure. Shatter Ground: crack line. Siege Horn: horn with cone. Tide-Breaker: shock ring from a fist. Ultimates: giant gate sigil; knight kneeling against a dark wave (ultimate frame).

## 7. Worst-case cost and admin ids
Entities: <= 5 pillars, 3 panels, 1 dome, 1 banner (hard cap 1 per kind per owner). Taunt checks every 20 ticks, <= 8 mobs. Intercept and Bastion Reach check allies only within 6 blocks, every 20 ticks. Packets: 1 per cast. Particles <= 160 per cast. Admin: `/skilltest` ids `bulwark_*` (20 ids: 4 extras, 2 uniques, 12 actives, 2 ultimates).

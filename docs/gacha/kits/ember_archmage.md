# Archmage of Embers (`ember_archmage`, UR mage): kit design

Conventions: `README.md` in this folder. Status: design only.

## 1. Identity
Bronze-skinned sorceress, crimson-and-black robe, high collar, crown of floating flame, upward-flowing flame hair, gold eyes, a great phoenix beside her; both arms raised in bell sleeves. Element: **fire and rebirth**. Role: ranged glass cannon with a self-revive and a zone-control domain. No held weapon: the phoenix is her focus (rule 6 engravings if ever a staff: `magic_interference`, `fire`-themed ones from the `#tensura:engraving` list).

## 2. Gifts and loved items
| Level | Gift |
| --- | --- |
| 3 Close | `ember_phoenix_dart` (extra) |
| 4 Bonded | `ember_phoenix_covenant` (unique) + `ember_cinder_ward` (extra) |
| 5 Sworn | `ember_rise_of_the_great_phoenix` (ultimate) + `ember_crown_flare` (extra) |
Loved: `minecraft:blaze_powder`, `minecraft:magma_cream`, `minecraft:fire_charge`, `minecraft:cooked_porkchop`. Hated: `minecraft:water_bucket`.

## 3. Fight priority
panic -> Cinder Ward, then Phoenix Tears to heal allies, Ashen Rebirth is passive · boss or 3+ foes -> Caldera Throne (domain), then Rise of the Great Phoenix · foes grouped -> Meteor Rain or Flame Wall · single tough foe -> Pyre Lance · foe adjacent -> Crown Flare · else Phoenix Dart. She keeps 8+ blocks from melee foes (stays ranged).

## 4. Skills
### Extras (3)
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `ember_phoenix_dart` | Phoenix Dart | BOLT (homing, pierce 2) | 50 | 6 | 28 | 1.4 | A small flame-bird with a long tail streak, homes gently, ignites. |
| `ember_cinder_ward` | Cinder Ward | WARD | 90 | 18 | self | 0.4 thorns | Ring of embers orbits her, absorbs 100 damage; anyone who hits her in melee while it is up is burned. |
| `ember_crown_flare` | Crown Flare | NOVA | 70 | 14 | 6 | 1.2 | The flame crown bursts outward in a ring, ignites and shoves back. |

### Unique: Phoenix Covenant (`ember_phoenix_covenant`), ONE toggle for 8 passives
| # | Passive | Effect | Base |
| --- | --- | --- | --- |
| 1 | Ashen Rebirth | once per 8 minutes a killing blow is cancelled: she keeps 30% HP and a fire nova blasts nearby foes (x2.0) | new (Totem-like) |
| 2 | Flame Immunity | fire, lava and explosion-fire damage nullified | Flame Attack Nullification |
| 3 | Ember Aura | foes within 4 blocks burn lightly (checked every 20 ticks, at most 6 targets) | new (aura) |
| 4 | Fire Feeds | fire damage that would hurt her heals her instead (half value) | new |
| 5 | Molten Mind | magicule regeneration x1.5, x2 near fire / lava / daylight | Magicule Regeneration |
| 6 | Cinder Trail | while moving fast she leaves 3 short-lived ember flames (visual + tiny burn) | Flame Manipulation |
| 7 | Heat Haze | 20% chance to deflect an incoming arrow or bolt (ignites it) | new |
| 8 | Searing Gaze | sees burning mobs and heat sources through walls within 20 blocks (client, nearby only) | Magic Sense |
Actives (7):
| id | Name | Arch. | MP | CD | Rng | x | Effect |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `ember_pyre_lance` | Pyre Lance | CHAN + BEAM | 110 | 10 | 20 | 2.0 | 1 s charge, then a straight white-gold fire beam; ignites. |
| `ember_meteor_rain` | Meteor Rain | ZONE (delayed) | 160 | 25 | 22 | 1.5 x5 | Target ring on the ground, then 5 meteors fall over 3 s inside radius 8 (capped entity list). |
| `ember_phoenix_dive` | Phoenix Dive | CALL (1 bird, 6 s) | 180 | 20 | 24 | 3.0 | The phoenix flies a looping path to the target and detonates (radius 5). |
| `ember_flame_wall` | Flame Wall | ZONE (line) | 120 | 18 | 14 | 0.6/pulse | A wall of fire 12 long, 6 s, pulse every 20 ticks; blocks projectiles of foes. |
| `ember_phoenix_tears` | Phoenix Tears | BUFF (heal) | 150 | 35 | 8 radius | - | Allies within 8 get 30% of max HP over 4 s; foes in range ignite. |
| `ember_inferno_chain` | Inferno Chain | BEAM (chain, 4 hops) | 100 | 12 | 16 | 1.3 each | A curling fire arc jumps between up to 4 foes. |
| `ember_caldera_throne` | Caldera Throne (DOMAIN) | ZONE | 400 | 100 | 14 radius | 0.8/pulse | 14 s: a lava-lit crater floor (visual only, no block change); foes burn every 20 ticks; allies are fire-immune and regenerate; the phoenix circles overhead. |

### Ultimate: Rise of the Great Phoenix (`ember_rise_of_the_great_phoenix`)
CHAN (LONG 2.5 s), MP 1100, CD 260, Rng 30 line then radius 14, x 10. The phoenix grows to building size over the caster, dives along a 30-block path and detonates in a fire dome; burning ground lingers 4 s. Camera shake. UR: no awakened form.

## 5. VFX identity
Palette: crimson `#B01C24`, dark crimson `#6E101C`, black, gold `#E8B84C`, flame ramp yellow `#FFD84A` -> orange `#FF8A2A` -> red `#E0301E`. Hero shape: **the phoenix with long streamer tail** (curved feather chains, like the model). Souls feel: Fire Giant / Crucible heat, slow vertical embers, ash. Telegraph: ring of rune-dots. Impact: expanding ring + upward flame column. Aftermath: ash flakes falling, glowing cracks. Sound mood: crackle, deep roar, bird cry on dive. Caster layer: flame crown intensifies while charging; golden eyes flare.

## 6. Icon brief
Unique: phoenix head in a flame ring, crimson+gold. Phoenix Dart: tiny bird comet. Cinder Ward: ring of embers. Crown Flare: crown burst. Pyre Lance: white-hot diagonal beam. Meteor Rain: 3 meteors over a ring. Phoenix Dive: bird diving, wings back. Flame Wall: row of flames. Phoenix Tears: gold tear drop in fire. Inferno Chain: zigzag arc linking 3 dots. Caldera Throne: crater rim, glowing lava. Ultimate: full phoenix silhouette, wings spread, sun behind.

## 7. Worst-case cost and admin ids
Entities: <= 5 meteors (spawned over 3 s, never more than 2 alive), 1 bird, 1 zone, 1 wall. Packets: 1 per cast within 64 blocks. Pulses every 20 ticks, <= 8 targets. Particles <= 180 per cast. Ashen Rebirth is one state flag per entity + a timestamp. Admin: `/skilltest` ids `ember_*` (12 ids).

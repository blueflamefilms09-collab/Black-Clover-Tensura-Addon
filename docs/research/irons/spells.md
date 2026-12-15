# Iron's Spells 'n Spellbooks - how its spells and effects are built

Source: the 1.21.1 NeoForge jar, read with `javap` (class layout, field/method names, constants, which classes call which) and the jar's particle JSON / texture lists. The mod is "All Rights Reserved" and its source repo was not reachable from the session, so **nothing was copied**: this is architecture and numbers to design our own versions from. Method bodies were skimmed through bytecode, not fully read. Not seen in a running game.

## 1. One spell = one small class + data
* `AbstractSpell` holds id, school, rarity, base mana, mana per level, power per level, cast time, cooldown. Everything else is a method to override: `getCastType`, `getCastStartAnimation`, `getCastStartSound`, `getCastFinishSound`, `onCast` (server), `onClientCast`, `onServerCastTick`, `getUniqueInfo` (tooltip lines).
* `CastType`: `NONE`, `INSTANT`, `LONG` (charge, then fire), `CONTINUOUS` (held, ticks). `CastSource`: spellbook, scroll, sword, mob, command.
* Numbers (damage, radius, duration) are computed from spell level through `getSpellPower`; tuning lives in a config/data layer, the class only has the formula. Spell level is clamped (`getLevelFor`) and events (`SpellPreCastEvent`, `SpellOnCastEvent`, `SpellDamageEvent`, `ModifySpellLevelEvent`) let other mods hook in.
* Per-player state is `MagicData`: mana, casting spell id/level/duration remaining, cast source, extra cast data, recasts, cooldowns. Mana and cooldowns are synced by small packets (`SyncManaPacket`, `SyncCooldown(s)Packet`).
* **Our mapping:** our skills already have mana (ManasCore/Tensura), toggles and cooldowns. Keep the three cast shapes (instant / charged / held) as a tiny enum on our skill actives, with the same hooks (start sound, start animation, on cast, per tick), and keep every number as `base + perLevel * level` from the follower's rank.

## 2. The three entity templates behind almost every spell
1. **Projectile** (`AbstractMagicProjectile`): abstract `trailParticles()`, `impactParticles(x,y,z)`, `getSpeed()`, `getImpactSound()`. Built-in: homing (entity / cursor), ricochet count, pierce level, explosion radius, 300-tick expiry, swept hit detection along the path (so fast bolts do not tunnel), anti-magic hook. Fireball, firebolt, magic missile, icicle, acid orb, wisp, fire arrow are all this with different renderers and particles.
2. **Area entity** (`AoeEntity`): synced radius, circular flag, start delay; `duration`, `reapplicationDelay` (damage/effect pulse every N ticks, not every tick), optional radius growth per tick / per use; `applyEffect(entity)` is the only thing a subclass must write; `ambientParticles()` draws the zone. Blizzard, earthquake, healing circle, fire eruption, stomp, cloud of regeneration are all this. It also has a flat "target area" ring entity shown while charging so the player sees where it will land.
3. **Beam / cone / instant-hit entity** (`AbstractConeProjectile`, `ChainLightning`, `SunbeamEntity`, `RayOfFrost` visual, `LightningStrike`): a short-lived entity that does its hit test once or per pulse and exists mostly to be drawn. Targeting uses a `RaycastBuilder` (range, bounding-box inflation, check blocks) and `Utils.preCastTargetHelper` (pick the entity under the crosshair and show a targeting marker) and `moveToRelativeGroundLevel` (snap ground effects to the floor).
* Special cases: `BlackHole` (pulls entities, damage pulses, big radius), `ArrowVolley`, `FangSwirl`, `Scapegoat`, summon spells (owner link, timed despawn).
* **Our mapping:** write the same three bases once (`NuProjectile`, `NuZone`, `NuBeam`) with: server-only logic, owner UUID (never a static player), hard duration, hard radius cap, pulse delay >= 10 ticks, and a per-owner cap on live entities.

## 3. How the effects are drawn (this is where the look comes from)
* **No shaders.** There are no `.fsh/.vsh` or post-effect files in the jar. The look comes from (a) custom `Particle` subclasses that draw textured quads, (b) entity renderers that build their own vertex quads, (c) `RenderType.energySwirl` / additive-style render types with full-bright light (`15728880` = 0xF000F0), (d) GeckoLib models for bodies.
* **Particles (about 30 types)**, each a class + a JSON listing sprite frames: fire, dragon fire, blastwave (8 frames), shockwave (1), spark, zap, electricity (4), ender slash (5), flame strike (4), soul fire (8), trace (4), wisp (4), fog, snowflake, snow dust, blood, acid, firefly, ring smoke, siphon, cleanse, portal frame, unstable ender, tinted splash / bubble pop. Textures are small; the quality comes from how they move.
* **Ground rings** (`BlastwaveParticle`, `ShockwaveParticle`): the quad is rotated 90 degrees to lie flat on the ground, size is lerped from small to `targetSize` with an ease (lerp factors 0.85 / 0.94 appear in the constants), alpha fades, full-bright; shockwave is capped at **30 live particles** (`MAX_PARTICLES`). One expanding flat ring + a few debris particles reads as a huge impact.
* **Moving trails** (`TraceParticle`): a quad stretched along `forward` toward a `destination` at `speed`, used for streaks and sparks flying outward.
* **Swirl** (`SwirlingParticle`): one particle that orbits a centre (angle in degrees, radius lerp, 1.75 constant) - used for charge-up spirals around the caster and around zones.
* **Spark** (`SparkParticle`): a small additive spark that shrinks and slows with drag 0.985; coloured through its options (`SparkParticleOptions` carries RGB), so one class serves fire / soul / electric / ender sparks (`FIERY_SPARKS`, `SOULFIRE_SPARKS`, `ELECTRIC_SPARKS`, `ENDER_SPARKS`).
* **Options carry the style:** most particle types take an options object (colour, size, flags) so a spell picks tint and scale without a new particle type. A `ParticleHelper` class holds ready-made option constants per theme.
* **Beams** are textures stretched on camera-facing quads: `solid`, `beacon_beam`, `ribbon_glow`, `twisting_glow` (entity/ray). `SpellRenderingHelper.drawHull/drawQuad` draws a beam as 2-4 crossed quads with UV scrolling; the ray of frost adds a `core` + `overlay` texture pair; the black hole is a few big textured quads (`black_hole.png`, `beam.png`) spun with `energySwirl`. Light is always max, colour is vertex colour, so one grey-white texture can be tinted per spell.
* **Caster layers** (`ChargeSpellLayer`, `EnergySwirlLayer`, `EchoingStrikesHologramLayer`, `GlowingEyesLayer`, `SpellTargetingLayer`): extra render layers on the caster show a glowing shell / swirl while charging, a targeting marker on the victim, glowing eyes. Wings (`AngelWingsLayer`) and capes are the same mechanism.
* **Cast animations**: a library of named player-animation clips (`SpellAnimations`: instant cast, long cast, continuous cast, charged cast, overhead, slash, touch ground, stomp, kneeling prayer, T-pose, cross arms, raised hand, one-handed horizontal swing / upswing, throw, ray charge / shoot, ...) played through the player-animator mod, synced by `SyncAnimationPacket`. Each spell just names which clip to play at start and at finish. Without that mod we could use vanilla arm poses.
* **Camera shake** is its own synced manager (`CameraShakeManager`, `SyncCameraShakePacket`): used by earthquake, sonic boom, raise hell. Cheap and a big part of "heavy" feel.
* **Sound**: ~170 sound files; each spell has a start sound, a finish/impact sound, and loops for held spells (cone of cold, earthquake, cloud of regeneration).

## 4. Network and cost model (what we must match, rule 9 and 11)
* Casting is a few small packets (cast request, cast started/finished, cooldown sync). **Effects are not streamed**: the server sends one tiny "spawn effect X at pos" packet (`ShockwaveParticlesPacket`, `HealParticlesPacket`, `FieryExplosionParticlesPacket`, `TeleportParticlesPacket`, `FlamethrowerParticlesPacket`, ...) and the client expands it into many particles. Entities carry only synced radius / flags.
* **Our budget for any effect:** one packet per cast (not per tick), sent to players within 64 blocks; expansion happens on the client; ring effects capped at 30 live; trails capped per frame by `perf` budgets; zones tick damage every >= 10 ticks and at most N targets; a per-player cap of live spell entities; everything cleaned up on logout / death / dimension change.

## 5. Spell families to learn from for the Wavecaller Adept
| Need | Iron's pattern | Our version |
| --- | --- | --- |
| Wave Lash (line hit) | cone / ray entity, hit once, textured ribbon beam | water ribbon beam texture + flat ring at the end |
| Tidal Barrier | shield entity parts around the caster | 3-4 curved water panels orbiting, absorb damage, timed |
| Riptide Dash | burning dash / thunderstep: move the caster, particles at both ends | server-side move along a clamped ray + trailing swirl + splash ring at start and end |
| Maelstrom | black-hole style pull + damage pulses | spinning water zone, pull toward centre, pulse every 10 ticks |
| Tsunami Call | big AoE with delay, target-area ring while charging | flat target ring, then a rising wave wall (quad strip) sweeping forward, camera shake |
| Pearl Salvo | magic-missile style volley of homing projectiles | N small homing pearls, per-cast cap |
| Passives toggle | none (Iron's has no toggle auras) | our one-toggle pattern (`canBeToggled`), see the skill spec |

## 6. Not done / limits
* Method bodies of the spell `onCast` implementations and the exact particle counts per tick were not read in full (bytecode only), so the numbers above are the constants that show up, not a measured count.
* Spell lang strings, balance configs and the GeckoLib spell models were not studied.
* Source repo not reachable; nothing was verified against source.
* Next step before building any skill: pick which of these templates each of the Adept's actives uses, draw the ring / swirl / ribbon textures as our own pixel art, and prototype one (Wave Lash) end to end behind a config switch.

## 7. More references (owner, 6.14.0 era)
* The owner asked to also use the water-magic compatibility add-on for Iron's Spells as a reference: **T.O Magic 'n Extras Reimagined** (Modrinth `t.o-magic-n-extras-reimagined`, 1.20.1 only) and **T.O Magic Reimagined** (`t.o-magic-reimagined`, 1.20.1). They add water magic and more magic attributes; read them for how water and lightning should look and behave (lightning must look like lightning, water like water). Status: to be downloaded into the scratchpad and read like the Iron's jar; not yet done.

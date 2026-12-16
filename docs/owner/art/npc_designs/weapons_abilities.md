# Gacha NPC weapons: 3 abilities + VFX each (ART-1)

Status: design text only. Nothing here is wired into the mod and no VFX code exists yet.
Current models: see `<id>/weapon_inhand.png` (held by the NPC) and `<id>/weapon_mc.png`.
This file replaces the ability/VFX text in the older `design.md` files for the weapons that were redesigned
(Cinder Sage, War-Doll, Dawnbreaker); the old text stays in `design.md` (kept, not deleted).

VFX style: Souls-like. Slow wind-up, one hard readable "hit frame", a short hold, then a heavy fade. Few big shapes, not
many small particles. Every VFX uses custom textures/meshes (no vanilla ParticleTypes), in the Time Magic VFX quality
bar, and is never touched by the Time Magic files.

Budget for every VFX below (rules 9 and 11), if wired later:
- Server: one cooldown-gated ability per NPC at a time, max 1 spawned helper entity per cast (none for most), no world scans.
  Hit tests use one AABB sweep, capped at 8 targets. Cleanup on death, logout and dimension change.
- Network: one small "cast" packet per ability, sent to players within 48 blocks only. Max about 2 packets/s per NPC.
- Client: each VFX capped at about 400 quads per frame, distance LOD (full under 24 blocks, simple ring/flash 24-48, nothing past 48),
  no per-frame allocation, far players' VFX skipped.

---

## 1. Stonehide: Cairnbreaker maul and Monolith shield
Source art: approved, unchanged. Heavy tank.

1. **Landslide Slam** (overhead smash)
   - Effect: 3.5 block radius hit, knockback, short stun; shockwave leaves a rubble ring.
   - VFX: 0.6 s slow lift with dust falling off the maul. Hit frame: white flash, one thick ground ring that rolls outward,
     four stone slabs heave up and drop back (re-using block-texture quads), a dust plume and a low screen shake for players within 8 blocks.
2. **Monolith Guard** (raise shield, 3 s)
   - Effect: front arc blocks projectiles, 60% melee reduction, Stonehide cannot move faster than a walk.
   - VFX: the shield's rune lines light amber one by one from the rim to the centre; a faint standing-stone silhouette (flat translucent slab) hangs in front;
     a blocked hit throws grey sparks and a brief crack decal on the slab that heals over a second.
3. **Fault Line** (ground crack line)
   - Effect: a 10-block straight crack travels forward, damaging and slowing anything on it.
   - VFX: the maul drags along the ground, a glowing amber seam splits the floor and races ahead; jagged stone teeth pop up along it and sink after 1 s; dust trails behind.

## 2. Cinder Sage: Cantor's Cinderstaff
Gnarled root staff, three-branch ring with a living flame, burning pages, chained red book.

1. **Burning Page** (ranged projectile)
   - Effect: a page tears free and flies as a fire projectile, ignites, small area burn on impact.
   - VFX: one of the three pages in the ring flares and peels away; it trails ember script (glyph quads), spins once, and bursts into
     a paper-ash ring on impact. The ring's flame dips to a pilot light and re-grows over the cooldown.
2. **Cinder Veil** (defensive cloak)
   - Effect: 4 s of fire-aura: attackers in melee take burn damage, the Sage takes less fire damage.
   - VFX: ash and embers drift slowly upward from the staff and the Sage's shoulders; the three ring branches glow like coals; a soft heat shimmer
     (screen-space distortion capped at 1 layer) wraps the body; ends with a puff of grey ash.
3. **The Last Library** (ultimate zone)
   - Effect: a 6 block circle for 6 s: allies are warded, enemies burn and are silenced.
   - VFX: the red book opens on its chain and hangs in the air; a ring of floating burning pages rotates around the circle edge (max 12 page quads);
     an ember glyph circle is drawn on the floor line by line; on expiry the pages all ignite at once and fall as ash.

## 3. Gale Lancer: Tempest Spear "Zephyr's Sigh"
Leaf-blade spear with vine spiral and gold fins.

1. **Gale Thrust** (dash thrust)
   - Effect: dash 6 blocks and pierce everything in line.
   - VFX: the leaf blade glows green-white; a thin spiral of wind wraps the shaft; during the dash a long stretched lens-shaped streak and a few
     leaf cutouts trail behind; hit frame has a green slash cross and a leaf burst.
2. **Skyleap** (vertical leap)
   - Effect: jump 5 blocks, brief slow-fall, next hit lands harder.
   - VFX: wind ring at the feet and a downdraft dust cone; at the apex the tassel and feather flare out, a faint circular wind disc under the feet;
     the landing leaves a small leaf-swirl.
3. **Cyclone Ring** (spin sweep)
   - Effect: 360 degree spin, 4 block radius, pulls enemies slightly in then knocks them out.
   - VFX: spear spins horizontally while a flat translucent wind ring expands (2 layered rings, counter-rotating); leaves spiral inward on the pull
     and outward on the knock; one clear white arc at the hit frame.

## 4. Aurora Maid: Aurora Lamp and Tonic Tray
Tray with tonic flask and cake slice in the right hand, six-sided gold lantern in the left.

1. **Lantern Ward** (barrier)
   - Effect: a small barrier dome around allies in 3 blocks absorbs damage until broken.
   - VFX: the candle brightens, a soft teal/rose aurora ribbon rises from the lantern and bends into a half-dome of three flowing bands; hits ripple
     the bands; breaking scatters light flakes.
2. **Tonic Toss** (thrown flask, heal or poison)
   - Effect: throws the tonic: heals allies or poisons enemies in a 2 block splash.
   - VFX: the flask spins out of the tray leaving a short teal vapour trail; on landing it bursts into a translucent bubble that pops into a ring and
     drifts up as sparkles (ally) or sinks as a green puddle fog (enemy).
3. **Ribbon Serenade** (area buff)
   - Effect: 5 s regeneration and speed for allies within 6 blocks.
   - VFX: the tray is lifted and the lantern swung once; long aurora ribbons wave out from the lantern and gently orbit allies, each ribbon ending in a soft star;
     fades as slow-falling colour dust.

## 5. Void Fletcher: Eclipse Recurve "Nightfall's Reach"
Curved violet-and-gold bow with a glowing nock; fires a magic-effect arrow (arrow is energy, not an item).

1. **Void Star Shot** (charged shot)
   - Effect: a piercing arrow, up to 3 targets, extra damage when fully drawn.
   - VFX: during the draw the nock glows and a violet-white star forms between the fingers, growing; release leaves a thin black tube with a bright
     core and a tiny eclipse ring at the tip; impact is a small inward-collapsing star flash.
2. **Rune Volley** (3-arrow fan)
   - Effect: three arrows in a fan, each marks the target.
   - VFX: three small rune discs appear in a row in front of the bow, each fires one arrow through its disc; arrows leave faint violet glyph trails;
     marks are small floating rune stamps above targets for 4 s.
3. **Singularity Arrow** (ultimate)
   - Effect: slow arrow that stops at its target and pulls enemies in for 2 s, then collapses.
   - VFX: a black sphere with a bright accretion ring, thin lensing ring around it; dust and sparks bend inward along curved lines; on collapse a hard
     white flash, a slow shockring and the sphere leaves a violet afterimage for a moment. Cost kept to about 200 quads.

## 6. War-Doll: Seraph Wing-Halberd
Pearl shaft with gold joints, pearl point, two feather-blade fans, small halo ring.

1. **Halo Sweep** (wide arc)
   - Effect: a wide 180 degree sweep, 4.5 blocks, light knockback.
   - VFX: the halo above the point brightens and the feather fans flare; the sweep leaves a thin crescent of white-gold light and a few drifting
     feather quads; hit frame is a clean white arc flash.
2. **Wings of Judgement** (wing burst)
   - Effect: sprouts a pair of light wings that slash in a cross, hitting twice.
   - VFX: two large translucent feather wings (max 24 feather quads each) unfold behind the Doll for 0.4 s, fold forward into an X slash;
     feathers scatter as golden light and fade; weapon fans spread at the same time.
3. **Descent** (leap and slam)
   - Effect: jumps up, drops on a target, area damage and stun.
   - VFX: gold vertical beam line at the landing spot telegraphs 0.5 s before the fall; she falls trailing feather streaks; on landing a halo ring
     expands on the floor, a small column of light and falling feathers.

## 7. Clockwork: Timekeeper's Bulwark clock shield
Round clock shield, hour blocks, minute ticks, moving hands, cog rim. Held like a Minecraft shield.
The face shows the time of the ability; animation frames are in `clockwork/clock_frames.png` (3 hand positions).

1. **Stop the Hour** (freeze)
   - Effect: enemies in 5 blocks are frozen for 1.5 s (bosses 0.5 s).
   - VFX: the clock hands spin fast then lock at 12:00 with a loud tick; a pale gold ring pulses out; frozen targets get a thin gold cracked-glass look
     and their particles pause. (Keeps the Time Magic file untouched: this is a separate gold-clock motif.)
2. **Chime Slam** (shield bash)
   - Effect: bash with a stun and short knockback; harder if the clock is wound.
   - VFX: the minute hand jumps forward 15 minutes; hit frame is a bell-like shockring with curved radial tick marks and gold sparks; a ghost clock face
     stamps on the target for 1 s.
3. **Overwind** (empower)
   - Effect: 6 s of attack speed and move speed; ends with a short slowdown.
   - VFX: the hands whirl clockwise, cog rim turns, small cog and spring quads orbit the shield; steam puffs from the rim; at the end the hands snap back
     and the shield dims for a beat.

## 8. Dawnbreaker: Sunbrand "Dawn-Edge"
Leaf-swelling blade with an amber groove, sun-disc guard with 12 rays, sun-gem pommel. Held flat-side-out.

1. **Sunrise Cleave** (rising slash)
   - Effect: upward cleave, 4 block arc, bonus damage to the undead.
   - VFX: the groove flares amber, the 12 rays spin once; the blade leaves a rising crescent that opens like a dawn sun on the horizon (gold lower, white upper);
     a flash and warm light motes at the hit frame.
2. **Radiant Aegis** (guard)
   - Effect: 3 s frontal guard that reflects projectiles.
   - VFX: the sun-disc guard projects a larger translucent sun-disc in front of the knight with 12 short rays; hits ripple it and shed gold sparks;
     reflected projectiles flash white.
3. **Daybreak Judgement** (ultimate)
   - Effect: after a 1 s charge, a line of light in front deals heavy holy damage, 12 blocks.
   - VFX: the Sunbrand is raised, the sun-gem and groove burn white, a sun halo forms behind the blade; release is a wide beam with a bright core and gold
     edge; the floor line scorches with fading glow; the beam is 1 long stretched quad plus 2 side layers.

---

Engravings (rule 6) and Better Combat files (rule 13) are NOT yet written for these weapons; they come with the item-model step.
Not seen in a game: everything above is a paper design.

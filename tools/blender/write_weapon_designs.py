"""Writes docs/owner/art/weapons/<id>/design.md for the base-NPC weapons (names, engravings, 3 abilities, AAA VFX text, particles, Better Combat, cost). Run from the repo root: python3 tools/blender/write_weapon_designs.py"""
W = "docs/owner/art/weapons/"
D = {
"ember_archmage": ("Emberwake, the Phoenix Scepter", "staff (two-handed caster staff); back to the ORIGINAL v3 design (four gold prongs holding the orange orb, gold orbit ring with runes, ember motes) with better materials and glow; the orbit ring and the ember motes SPIN in opposite directions (spin.gif, keyframed in weapon.glb)", "magic_interference, severance",
 [("Rebirth Pyre", "Once per long cooldown, lethal damage instead spends a phoenix charge: revive at 30% HP inside a ring of flame that burns and pushes enemies away."),
  ("Phoenix Dive", "Sends a flame phoenix in a line; it burns everything it passes and leaves a short fire trail that heals allies standing in it."),
  ("Cinder Cataclysm", "Channel 3 s with arms raised; molten meteors fall in a ring, each leaving a lava pool for a few seconds.")],
 "The orb swells and flares white as sparks stream up the shaft. Rebirth Pyre bursts as a huge phoenix silhouette of layered additive feathers with a ground shockwave that kicks ash and embers, a 4-frame hit-stop and a low choir swell. Phoenix Dive leaves drifting golden feather particles that fade to soot. Meteors have long glowing tails, white impact flashes and pulsing lava cracks.",
 "ember_mote, ember_glint (enchant shimmer), heat_veil, phoenix_feather, cinder_lick (details in ../../npc_designs/ember_archmage/v3/design.md)", "Not melee (caster staff): no weapon_attributes file needed; if swung, two-handed staff, reach 2.5."),
"winterfang": ("Rimefang Pair", "dual-wield icy daggers (one per hand): two identical short faceted ice blades, simple guard, blue wrapped grip, ice pommel; two small frost crystals at the guard", "severance, barrier_piercing",
 [("Glacier Stride", "He summons short ice platforms under and ahead of his feet (about 6 over 2 s) so he can cross air gaps, water and lava; each platform melts after 3 s."),
  ("Fang Flurry", "Six-hit alternating blade flurry; every hit frosts the target, the sixth shatters the frost for bonus damage."),
  ("Winter Howl", "A forward cone of frost shockwave that slows, freezes the ground and knocks small enemies back.")],
 "Glacier Stride: each step crystallises a hexagonal ice slab from the foot outward with a bright rim and a soft blue ground haze; slabs crack and fall as glittering shards when they expire. Fang Flurry: every slash leaves a long cyan afterimage arc and a frost glyph that blooms on the target; the sixth hit freezes time for 3 frames (hit-stop), then the frost explodes outward as spinning crystal shards with a bell-like chime. Winter Howl: a wolf-head-shaped shockwave of white mist races outward, the ground ices in a spreading star pattern, and snow motes hang in the air.",
 "rime_shard (crystal chips), frost_breath (cold mist puffs on casts), ice_mote (slow drifting glints), frost_glyph (ground sigil)", "Dual wield (right plus left hand), swing animations from Better Combat's own sword list, reach 2.4, one-handed each."),
"hollow_star": ("Starless Orrery", "staff (two-handed caster staff); built like Emberwake (same four gold prongs rooted in the collar) with its own head: thick faceted violet ring, dark void sphere, five 3D gold stars that SPIN around it (spin.gif, keyframed in weapon.glb)", "magic_interference, barrier_piercing",
 [("Void Eclipse", "Opens the hollow ring in front of her for 3 s; it swallows projectiles and spells that enter and fires them back at the caster at double speed."),
  ("Constellation Chain", "The five orbiting stars lock onto up to five enemies and link them with threads of light; damage dealt to one is shared with the linked others."),
  ("Starfall Requiem", "Channelled rain of star shards in a wide circle that leaves lingering star-dust pools which slow enemies.")],
 "The ring is a perfect black disc with a thin violet corona. When Void Eclipse opens, the sky around her dims and a slow lens distortion pulls nearby dust into it; projectiles stretch into streaks as they are swallowed and the return shot leaves a golden thread behind. Constellation Chain draws shining lines between targets that pulse in a heartbeat rhythm with a star chime. Starfall Requiem drops shards with long white tails, each impact blooming a small gold star that fades into drifting dust.",
 "star_mote, void_ring_shimmer, thread_light (line particles between linked targets), star_dust", "Not melee (caster staff)."),
"last_bulwark": ("Bastion Aegis", "tower shield (vanilla shield path, blocks like a shield)", "magic_interference, severance",
 [("Stone Stance", "Planting the shield (hold block) removes knockback and cuts incoming damage by 60% while slowing him; the glowing seams brighten with each blocked hit."),
  ("Ruin Slam", "Shield bash that sends a line of rising stone slabs forward, damaging and launching enemies."),
  ("Last Stand", "Below 25% HP, raises a dome of stone and light over nearby allies for 5 s; the seams flare and the dome cracks away as it ends.")],
 "Blocked hits spark with cyan light that runs along the stone seams like veins. Stone Stance plants with a dull thud, dust rings and a faint low hum. Ruin Slam sends slabs erupting one after another with falling rock chips and a screen shake. Last Stand raises a translucent hexagonal dome etched with the seam pattern, each blow rippling light outward and cracking a hairline that spreads until the dome bursts into glittering gravel.",
 "seam_spark (light running along seams), stone_chip, dust_ring, dome_ripple", "Shield compatibility through the vanilla shield path (blocking only; no swing attributes)."),
"crimson_sovereign": ("Sanguine Regalia", "long blade (two-handed); blade now exactly centred on the hilt axis and closed at the tip", "severance, barrier_piercing",
 [("Blood Tithe", "Hits charge the crimson vein in the blade; at full charge the next slash is empowered and heals him for a fraction of the damage dealt."),
  ("Sovereign Decree", "Drives the blade into the ground and draws a crimson sigil ring that roots enemies inside for 2 s."),
  ("Crimson Eclipse", "Leaping overhead slash that detonates a red crescent shockwave on landing and briefly turns the area dark red.")],
 "The vein glows brighter with every hit and pulses like a heartbeat. The empowered slash leaves a thick crimson ribbon trail and a razor-thin white edge flash. Sovereign Decree burns a spinning rune circle into the ground with rising red motes and a deep bell toll. Crimson Eclipse darkens the screen edges, a red moon-shaped shockwave rolls outward with embers, a 4-frame hit-stop and a low brass chord.",
 "blood_mote, crimson_ribbon (blade trail), rune_ring, ember_red", "Two-handed long blade, reach 3.2, slow heavy slash animations from Better Combat's own list. Shape: an original long, slender, straight single-edged blade with a clean pointed tip (owner asked for a Shinso-like but lesser blade; no Shinso sword exists in the repo, so this is original, not a copy)."),
"fenrir": ("Brokenbond", "chain weapon: grip with a broken shackle cuff, a swinging gold-and-iron chain and a frost crescent fang on the end (chain scythe style)", "severance, barrier_piercing",
 [("Snap the Bond", "Whips the chain out to hook an enemy and yank them in; hitting a bound target breaks one chain link and releases a burst of frost."),
  ("Wolf's Leap", "He lunges forward with the fang swinging in a wide crescent arc; every enemy hit is frosted and knocked back."),
  ("Gleipnir Howl", "Slams the fang into the ground; the chain unravels outward as a ring of frozen golden links that roots nearby enemies, with a pack of ice wolves bursting from the ground.")],
 "The crescent fang trails a pale-blue frost arc as it swings; the chain rattles with a deep metallic hum and throws golden sparks. Snap the Bond: a gold line streaks to the target with a loud snap, a ring of frost cracks across the ground and one link flies off, glowing. Wolf's Leap: a long crescent shockwave in the air, white fur-like mist in the wake, a low growl. Gleipnir Howl: the chain explodes outward in a spiralling ring of golden links frozen in ice, each one flaring cyan before shattering into snowflakes, and ghostly ice-wolf silhouettes rush outward with a howl and a rising choir.",
 "frost_arc (blade trail), chain_spark (gold sparks), link_shard (flying link pieces), howl_ring (ground ring)", "Chain scythe style: two-handed, reach 3.0 with the chain; use Better Combat's own scythe/long swing animations."),
"veil_empress": ("Veilbow", "bow (draw and release)", "magic_interference, barrier_piercing",
 [("Petal Volley", "Draws five homing petal arrows that curve to different targets."),
  ("Veil of Mirage", "Releases a veil that leaves a decoy afterimage while she blinks 8 blocks away; enemies target the decoy for 3 s."),
  ("Rose Tempest", "Charged shot that bursts on impact into a whirling storm of petals that cuts and blinds enemies inside.")],
 "The string is a line of light that hums as it is drawn, petals gathering at the nock. Petal Volley arrows leave soft pink-silver trails that bend in graceful arcs. Veil of Mirage pulls a translucent silk sheet around her that dissolves into drifting petals while the decoy remains shimmering. Rose Tempest explodes into a tall spiral of petals with a rose-gold glow and a chiming chord.",
 "petal_drift, silk_ribbon, light_string_glow, rose_glint", "Bow draw and release through the vanilla/Better Combat bow path. The weapon is ONLY the bow: the arrows are magic (petal-light projectiles spawned by the string as VFX), so no physical arrow is modelled."),
}
for k, (nm, kind, eng, abil, vfx, part, bc) in D.items():
    src = "tools/blender/gacha_ember_archmage_staff_v3.py" if k == "ember_archmage" else "tools/blender/gacha_weapons_v4.py"
    t = ("# %s - weapon of %s (design, Blender model, NOT wired)\n\n" % (nm, k)
         + "Model: `weapon.png`, `weapon_side.png`, `weapon.glb`" + (", plus `weapon_v4.png` / `weapon_v4.glb` (improved staff try, see below)" if k == "ember_archmage" else "") + ". Blender (bpy 5.3), Minecraft style: low-poly flat-shaded facets, 16x16 nearest-neighbour pixel textures, emissive glow parts (script `%s`). Original design.\n" % src
         + "Kind: %s. Tensura engravings (rule 6, to list in `item/WeaponEngravings.java` when wired): %s.\n\n## Three abilities\n" % (kind, eng)
         + "\n".join("%d. **%s** - %s" % (i + 1, a, b) for i, (a, b) in enumerate(abil))
         + "\n\n## AAA (Souls-like, Elden-Ring-grade) VFX description - no VFX code yet\n%s\n\n" % vfx
         + "## Custom particles (like the Shinso sword; to be built through the Fx facade and the perf budgets)\n%s\n\n## Better Combat\n%s\n\n" % (part, bc)
         + "## Cost and caveats\n- New asset size if wired: one low-poly mesh (tens of KB) plus a 16x16 texture, under 0.3 MB; it must be baked to the mod's item-model format before use.\n"
         + "- Worst-case runtime cost when implemented: particle emitters capped per player (a few per tick), far players skipped, no per-tick world scans; abilities use cooldowns and server-side damage and status effects.\n"
         + "- Honest limits: previews are Blender renders; the glow is emissive colour (no true bloom); nothing was seen in a game; no armour in this step (the owner is making the armour prompt).\n")
    open(W + k + "/design.md", "w").write(t)
print("written", len(D))

package com.newuniverse.nusmp.vfx;

/**
 * Every effect the server can ask clients to draw. The ordinal is sent over the network,
 * so ONLY ADD NEW SHAPES AT THE END.
 */
public enum VfxShape {
    MAGIC_CIRCLE,            // spinning grimoire circle at 'from', facing toward 'to'
    MAGIC_CIRCLE_EXPLOSION,  // circle charges up, then bursts
    FLAME_TRAIL,             // flame stream from 'from' to 'to'
    FLAME_EXPLOSION,         // fireball burst at 'to'
    WIND_SLASH,              // crescent blade flying from 'from' to 'to'
    WIND_RING,               // expanding gust rings around 'from'
    ANTI_MAGIC_SLASH,        // negative-blend slash + shatter (anti-magic, devil pages)
    WATER_SPLASH,            // splash burst at 'to'
    WATER_RING,              // expanding rings at 'from' (water, ice, Time stasis)
    ELF_CIRCLE,              // green rune circle (plant, light)
    DEVIL_CIRCLE,            // red-black explosive circle (five-leaf, triple spade, Devil Union)
    LIGHTNING_SPEAR,         // jagged bolt from -> to
    EARTH_SPIKES,            // spikes rising along from -> to
    SPATIAL_RIFT,            // spinning rift disc at 'from'
    MIRROR_PANE,             // glowing pane at 'from' facing 'to'
    THREAD_LINE,             // thin glowing line from -> to
    SPIRIT_AURA,             // a rising flame-tongue aura round the caster in its colour (Spirit Dive, devil, reinforcement); 3.77.0: was orbiting spirals
    MANA_CHARGE,             // mana motes converging into the caster while chanting
    SPELL_CARD,              // floating spell card with the grimoire's icon (seed = magic ordinal)
    WEAPON_CONSTRUCTS,       // spectral swords / axes / shields orbiting the caster
    // Spec-driven effects (vfx.fx): built once, animated, rule-checked headlessly
    FX_LIGHTNING_ARC,        // Chain Lightning jump: from -> to
    FX_FIRE_ERUPTION,        // Calderos pillar: at 'from'
    FX_WATER_CRASH,          // Sea Dragon's Roar impact: at 'from'
    FX_WIND_GUST,            // Gust Lane: from -> to
    FX_EARTH_SPIKES,         // Earth Spikes: from -> to
    FX_SPIRIT_AURA,          // Spirit Channeling hold (follows caster); payload colour = element 0-3
    FX_SPIRIT_OVERDRIVE,     // 25% release: dash from -> to
    FX_SPIRIT_NOVA,          // 50% release: burst at 'from'
    FX_SPIRIT_CATACLYSM,     // 100% release: 6 s around the caster (follows)
    // Time Magic (TimeMagicLayer), drawn after the anime
    TIME_STASIS,             // Chrono Stasis: glass sphere + orbiting Roman-numeral ribbon at 'from' (follows); power = radius
    TIME_CLOCK,              // Chrono Anastasis: clock face at 'to' over ground centre 'from', gold rain; power = radius
    TIME_REWIND,             // Time Reversal / passive rewind: dial at 'from', hands and ribbon run backwards
    TIME_ACCEL,              // Time Acceleration: dial + two ribbons whirling forwards around the caster (follows)
    // Elements drawn after the anime / wiki (FireSpellLayer, WaterSpellLayer, WindSpellLayer, EarthSpellLayer)
    FIRE_LION,               // Leo Rugiens: a lion of flame charges from -> to, mane blazing; power = size
    FIRE_SPEAR,              // Sol Linea: spiralling flame spear from -> to
    FIRE_PILLAR,             // Ignis Columna / Calderos: flame column erupting at 'from'; power = radius
    FIRE_BURST,              // flame explosion at 'from'
    WATER_DRAGON,            // Sea Dragon's Roar: water dragon from -> to (duration = flight time)
    WATER_CRADLE,            // Sea Dragon's Cradle: whirling water sphere ringed by globs at 'from' (follows); power = radius
    WATER_BURST,             // splash crown, droplets and ripples at 'from'
    WIND_TORNADO,            // Spirit Storm / Tornado Fang: green-white tornado at 'from' (follows); power = radius
    WIND_GALE,               // Swallow's Gale / Gust Lane: wind swallows and streaks from -> to
    STONE_SPIKES,            // stone spikes rising one after another from -> to (one per block, 2 ticks apart)
    EARTH_RISE,              // Ground Wall: crack, dust and debris along the wall base from -> to
    EARTH_FISSURE,           // Mother Earth Split: crack runs from -> to, stone slabs push up along it
    // 0.31: the wiki spells of the four elements (appended so the ids above never move)
    FIRE_SPIRAL,             // Spiral Flame: a widening corkscrew vortex of flame drilling from -> to
    FIRE_WILD,               // Wild Bursting Flame: flame bursting out in every direction from 'from' in waves; power = radius
    WATER_JAVELIN,           // Aqua Javelin: a high-pressure lance of water from -> to, spray cone at the head
    WATER_NEST,              // Sea Dragon's Nest: a dome of whirling water over 'from', spouts and currents; power = radius
    WATER_DRESS,             // Valkyrie Dress: flowing water armour on the caster (follows); power = size
    WIND_EMPEROR,            // Slicing Wind Emperor: a huge crescent made of many wind blades flying from -> to
    WIND_ZEPHYR,             // Spirit of Zephyr: gale wings and a wind mantle round the caster (follows); power = size
    EARTH_CLAWS,             // Witch Hunter Claws: stone claws burst up round 'from' and clamp shut; power = radius
    EARTH_RAMPAGE,           // Rampaging Mother Earth: a heaving wave of stone slabs rolling from -> to
    // 0.34: the other magics, rebuilt after the wiki (ArcaneSpellLayer / ArcaneSpellLayer2); appended
    THREAD_WEB,              // Arachne's Web: a web of thread spreading over the ground at 'from'; power = radius
    THREAD_STRINGS,          // Dancing Doll / Red Thread: puppet threads from the caster's hand 'from' to the target 'to'
    SEAL_CHAINS,             // Seal chains: rune-inscribed chains closing round 'from' (the target); power = size
    SEAL_TRINITY,            // Trinity Seal: three seal circles converge on 'from' and crystallise; power = size
    LIGHTNING_FIEND,         // Thunder Fiend: crackling arcs round the caster (follows); power = size (> 1.5 = black lightning)
    LIGHTNING_GOD,           // Rising Salim: a pillar of lightning crashing down on 'from' with branching bolts; power = radius
    ALCHEMY_CIRCLE,          // Magic Convert / transmutation: a transmutation circle at 'from' facing 'to', motes converging
    POISON_CURTAIN,          // Violett Schirm: a hanging curtain of purple poison along from -> to; power = height
    POISON_BREATH,           // Basilisk's Breath: a cone of toxic mist rolling from -> to
    SPACE_PORTAL,            // Fallen Angel Gate / Door of Fate: a dimensional gate at 'from' facing 'to'; power = radius
    SPACE_CUBE,              // Unopening Red Room: a box of warped space round 'from'; power = half size
    ASH_FORMATION,           // Ash Absorbing Formation: a ring of swirling ash at 'from' drawing everything in; power = radius
    MIRROR_RAY,              // Reflect Ray: a mirror at 'from' fires a beam of light to 'to'
    MIRROR_DOUBLE,           // Real Double: mirror-glass doubles circling the caster (follows); power = number of doubles
    COTTON_SHEEP,            // Sleeping Sheep Strike (from -> to) / Sheep Cook (from == to: sheep round the caster)
    FOOD_MAW,                // Glutton's Banquet: a giant maw at 'from' facing 'to' opens and devours; power = size
    SHADOW_POOL,             // Dark Garden Invitation / Kids' Playground: an inky pool at 'from', shadow hands rising; power = radius
    SHADOW_UNITE,            // Unite Mode: devil-dark aura round the caster (follows); power = size
    RECOMBINE_CONSTRUCT,     // The Raging Black Bull: planks of a magic house fly in and assemble round 'from'; power = size
    ROUGE_CAT,               // Red Thread of Fate: Rouge, a cat woven of red thread, on the caster's head (follows); power >= 2 = unravelling
    // 0.40: Dream Magic (the pocket dimension) and Painting Magic
    DREAM_TRANSITION,        // Glamour World opening / closing: pastel mist and starlight swirl out from 'from' and close in; power = radius
    DREAM_DOME,              // the dream's sky: an iridescent dome over 'from', bubbles and drifting stars; power = radius
    DREAM_MANIFEST,          // Imagination Manifestation: smoke swirls in at 'from' and solidifies (a flash, a pop of stars); power = size
    DREAM_SHATTER,           // the dream breaks from inside: the dome cracks into shards that burst outward; power = radius
    PAINT_STROKE,            // a wet brush stroke painted through the air from 'from' to 'to', splashing ink where it lands; power = width
    PAINT_SPLAT,             // a sticky ink splatter on the ground at 'from' that dries to lacquer; power = radius
    PAINT_BEAST,             // a painting comes to life at 'from': flat brushstrokes lift off and wrap into a glowing outline; power = size
    PAINT_CAMO,              // Camouflage: a refraction shimmer and paint flecks round the caster (follows); power = size
    // 0.42: Mirror Magic overhaul
    MIRROR_FRAME,            // a real ornate mirror at 'from' facing 'to' (shape from the seed); power = half-height
    MIRROR_ARRAY,            // mirrors of mixed shapes turning round the caster (follows); power = number of mirrors
    MIRROR_SHATTER,          // a mirror bursts into shards at 'from'; power = size
    MIRROR_STEP,             // a Real Double steps out of the glass at 'from': prismatic streaks round a forming figure; power = height
    // 0.44 Painting Magic remake (palette & brush)
    PAINT_PALETTE,           // the palette manifests at 'from', board facing 'to': blobs of paint land in rippling pools; power = size
    PAINT_TRAIL,             // a glossy wet brush sweep 'from' -> 'to' with a specular streak, drips and a splash; power = width
    PAINT_EMERGE,            // a living illustration painted on the ground at 'from' stands up facing 'to'; seed & 3 = kind; power = height
    PAINT_SHIFT,             // the paint changes element at 'from': the palette's colours swirl into the new one; power = size
    // 0.45 extended attributes
    LIGHT_BLADE,             // a geometric light sword 'from' -> 'to' at light speed: blinding core, streak, lens flare at the head; power = size
    LIGHT_FLARE,             // a lens flare / light burst at 'from' (star rays, ghosts, bloom); power = size
    TREE_ROOTS,              // ancient roots erupt round 'from' out to radius power, emerald leaves and motes; seed & 15 = root count
    TREE_CANOPY,             // a great world tree grows at 'from' (height power), emerald canopy, mana drawn up its trunk
    TREE_DRAIN,              // a stream of emerald mana flows 'from' (drained) -> 'to' (receiver); power = width
    DICE_D6,                 // two elemental d6 tumble from 'from' and land at 'to'; seed & 7 = die A (1..6), (seed >> 3) & 7 = die B
    DICE_D20,                // a resin d20 with a galaxy core tumbles 'from' -> 'to'; seed & 31 = face (1..20); power = size
    SLASH_BLADES,            // jagged green mana blades along both forearms of the followed caster; power = length
    SLASH_WAVE,              // a projected jagged crescent cut 'from' -> 'to'; power = width
    SLASH_SCYTHE,            // Death Scythe: a giant reaping arc round 'from' facing 'to'; power = radius
    COMPASS_ARRAY,           // brass compasses hovering in an arc behind the followed caster, needles turned toward 'to'; power = count
    COMPASS_NEEDLE,          // a golden compass needle homing 'from' -> 'to' with a gilt trail; power = size
    COMPASS_LOCK,            // a compass-rose lock sigil on 'from' (the target's magicule signature); power = size
    MERCURY_DOME,            // a flowing liquid-silver dome round 'from'; power = radius
    MERCURY_SPEAR,           // a hyper-dense chrome spear 'from' -> 'to' with a liquid tail; power = size
    MERCURY_EAGLE,           // a giant liquid-silver eagle swoops 'from' -> 'to'; power = wingspan
    // 0.47 Kotodama (Word Soul) Magic, Zagred
    KOTO_WORDS,              // a spoken command: demonic glyphs flash in a line before 'from' facing 'to', then burst; seed & 7 = word; power = size
    KOTO_AURA,               // billowing purple-black smoke round the followed caster (or 'from'); power = size
    KOTO_SHATTER,            // a spell stripped back to magicules at 'from': it cracks and dissolves into motes drawn to 'to'; power = size
    KOTO_SWORDS,             // a storm of demon swords falls out of a void rift over 'from'; power = radius
    KOTO_TRIDENT,            // the otherworldly trident drawn out of a void rift at 'from' (pointing 'to'); power = size
    KOTO_SLUDGE,             // underworld matter boiling up at 'from': black bubbles, violet tendrils, drain motes; power = size
    // 0.48 Genesis Demon-Slayer
    DEMON_METEOR,            // Black Meteorite: an anti-magic meteor 'from' -> 'to' (black core, crimson rim, torn void streaks, shed shards); power = size
    NIHILITY_ZONE,           // a Nihility zone round 'from': a black dome edge with crimson cracks, magic motes snuffed out; power = radius
    // 0.49 Game Magic
    GAME_BOARD,              // a glowing game board of squares on the ground round 'from' (gold, pulsing); power = radius
    // 0.53 the Black Clover Magic and VFX expansion: three effects per attribute (their meaning is in <Name>Layer's javadoc)
    BEAST_FX1, BEAST_FX2, BEAST_FX3,
    DEMON_BEAST_FX1, DEMON_BEAST_FX2, DEMON_BEAST_FX3,
    BODY_FX1, BODY_FX2, BODY_FX3,
    BLOOD_FX1, BLOOD_FX2, BLOOD_FX3,
    BONE_FX1, BONE_FX2, BONE_FX3,
    EYE_FX1, EYE_FX2, EYE_FX3,
    EYEBALL_FX1, EYEBALL_FX2, EYEBALL_FX3,
    CURSE_FX1, CURSE_FX2, CURSE_FX3,
    CURSE_WARDING_FX1, CURSE_WARDING_FX2, CURSE_WARDING_FX3,
    DEMON_FIRE_FX1, DEMON_FIRE_FX2, DEMON_FIRE_FX3,
    DEMON_ICE_FX1, DEMON_ICE_FX2, DEMON_ICE_FX3,
    DEMON_LIGHT_FX1, DEMON_LIGHT_FX2, DEMON_LIGHT_FX3,
    DEMON_WATER_FX1, DEMON_WATER_FX2, DEMON_WATER_FX3,
    GRAVITY_FX1, GRAVITY_FX2, GRAVITY_FX3,
    SEALING_FX1, SEALING_FX2, SEALING_FX3,
    BARRIER_FX1, BARRIER_FX2, BARRIER_FX3,
    IMITATION_FX1, IMITATION_FX2, IMITATION_FX3,
    KEY_FX1, KEY_FX2, KEY_FX3,
    CHAIN_FX1, CHAIN_FX2, CHAIN_FX3,
    BUTOH_FX1, BUTOH_FX2, BUTOH_FX3,
    BRIAR_FX1, BRIAR_FX2, BRIAR_FX3,
    CHERRY_BLOSSOM_FX1, CHERRY_BLOSSOM_FX2, CHERRY_BLOSSOM_FX3,
    FUNGUS_FX1, FUNGUS_FX2, FUNGUS_FX3,
    FOOD_FX1, FOOD_FX2, FOOD_FX3,
    CRYSTAL_FX1, CRYSTAL_FX2, CRYSTAL_FX3,
    CORUNDUM_FX1, CORUNDUM_FX2, CORUNDUM_FX3,
    BRONZE_FX1, BRONZE_FX2, BRONZE_FX3,
    COPPER_FX1, COPPER_FX2, COPPER_FX3,
    IRON_FX1, IRON_FX2, IRON_FX3,
    BLACK_OIL_FX1, BLACK_OIL_FX2, BLACK_OIL_FX3,
    GEL_FX1, GEL_FX2, GEL_FX3,
    GLASS_FX1, GLASS_FX2, GLASS_FX3,
    BUBBLE_FX1, BUBBLE_FX2, BUBBLE_FX3,
    ICE_FX1, ICE_FX2, ICE_FX3,
    ICE_WEDGE_FX1, ICE_WEDGE_FX2, ICE_WEDGE_FX3,
    LEGION_FX1, LEGION_FX2, LEGION_FX3,
    LIGHT_FX1, LIGHT_FX2, LIGHT_FX3,
    // 0.53: the seven core magics audited against the master framework
    PAINTING_FX1, PAINTING_FX2, PAINTING_FX3,
    KOTODAMA_FX1, KOTODAMA_FX2, KOTODAMA_FX3,
    WORLD_TREE_FX1, WORLD_TREE_FX2, WORLD_TREE_FX3,
    DICE_FX1, DICE_FX2, DICE_FX3,
    SLASH_FX1, SLASH_FX2, SLASH_FX3,
    COMPASS_FX1, COMPASS_FX2, COMPASS_FX3,
    MERCURY_FX1, MERCURY_FX2, MERCURY_FX3,
    // 0.56: Yami's dark slashes (DarkSlashLayer) and Secre's sealing magic (SealSecreLayer), appended
    DARK_SLASH_DIMENSION,    // Dark Cloaked Dimension Slash: a spatial fracture cut from 'from' to 'to' (pitch-black core, purple aura, shader); power = width
    DARK_SLASH_BLADE,        // Dark Cloaked Black Blade: darkness coats the blade and grows a long black blade; 'from' = hand, 'to' = tip; power = size
    DARK_SLASH_AVIDYA,       // Dark Cloaked Avidya Slash: a wide crescent of darkness thrown from 'from' towards 'to'; power = size
    DARK_SLASH_WILD,         // Yami slashing wildly: a flurry of crossed dark cuts round 'from'; power = size
    SEAL_BASIC,              // Basic seal: a magic circle (power = radius) with orbiting orbs; colour = elemental tint; duration = seal time
    SEAL_BRANCH,             // Secre's Branching Array: cyan square-edged lines branching in a 3D web from 'from'; power = reach
    SEAL_CUBE,               // Secre's Eternal Prison: a translucent glowing cube round 'from' with speed lines on its edges; power = edge length
    SEAL_WOUND,              // Secre's Wound Sealing: a gentle blue stream from 'from' (grimoire) to 'to' (the ally) that closes wounds
    SEAL_ORBIT,              // Secre's Orbital Bind: fast blue rings orbiting a sphere round 'from'; power = radius
    // 0.57: the rest of Yami's Dark Magic (DarkMagicLayer)
    DARK_BLACK_HOLE,         // Black Hole: a black sphere with a violet accretion ring at 'from'; power = radius; pulls motes inward
    DARK_BLACK_MOON,         // Black Moon: a black moon overhead at 'from' with a violet corona and falling dark motes; power = radius
    DARK_THRUST,             // Death Thrust: a spear of darkness from 'from' to 'to' with a shock cone at the tip; power = size
    DARK_IAI,                // Iai Slash: one bright cut line from 'from' to 'to' with black afterimage and a sheath flash; power = size
    // 0.62: distinct visual identities for Star, Sand, and Mist Magic (append-only network ids)
    STAR_MAGIC,              // starlight projectiles and constellations from 'from' to 'to'
    SAND_MAGIC,              // rolling grains, dust veils and cutting grit from 'from' to 'to'
    MIST_MAGIC,              // layered drifting vapor and soft water-light from 'from' to 'to'
    LEGION_BOARD,             // toggleable upright checkerboard and chess sprites following the summoned grimoire's owner
    // 0.89: shared layered spell families for the newly covered wiki attributes; each book supplies its own palette.
    WIKI_MAGIC_CAST, WIKI_MAGIC_FIELD, WIKI_MAGIC_BURST,
    // 1.16.0: a wizard's own spells (BornMagicLayer): the payload's colour is the first parent's, the seed's high 32 bits the second parent's, its low byte a style
    BORN_BEAM,               // a lance / orb / corkscrew from 'from' to 'to' (style bit 3 = orb, bit 4 = corkscrew); power = size
    BORN_NOVA,               // a two-colour circle, a shock ring and thrown motes at 'from'; power = radius
    BORN_WAVE,               // rings alternating the two colours racing out from 'from' towards 'to'
    BORN_RAIN,               // a bolt falling from 'from' to 'to' with a ring, motes and a flash where it lands; power = size
    // 1.27.0: the held cast key (CastHoldLayer): ONE circle follows the caster for the whole hold instead of a new circle every few ticks (anim.CastHold)
    MAGIC_CIRCLE_HOLD,       // start / charge step / keep-alive of the hold circle (follows the caster); duration = how long it lives without news; power = size
    MAGIC_CIRCLE_HOLD_END,   // the key was released: the hold circle stays for the wind-up and fades; duration = wind-up + fade
    // 1.27.0 merged-magic shapes: RETIRED in 1.93.0 (the merge generator was removed); the constants stay so the ordinals of the shapes after them never move
    // magic's key (core.magic.merge.MergedKeys), which the client resolves to the synced definition (parents, palette, weights).
    MERGED_CAST,             // a bolt / trail from 'from' to 'to': one strand of motes per parent in the parent's colour, a blended core; power = size
    MERGED_FIELD,            // a zone at 'from' (power = radius / 3): counter-turning rune rings, one per parent, joined by a blended ring
    MERGED_BURST,            // an impact at 'from': a shock ring that changes colour from parent to parent, sparks alternating the palette
    MERGED_AURA,             // the caster's casting stance (follows): all parents' circles stacked under the feet, motes rising in the palette; power = size
    // 1.35.0: the Zogratis bosses' own effects (ZogratisGravityLayer / ZogratisBloodLayer / ZogratisSpaceLayer / ZogratisDivineLayer). seed bit 0 = the
    // telegraph form (thin, dim, no flash) of a shape that also has a strike form; the meaning of from / to / power is in each layer's javadoc.
    GRAVITY_WELL,            // Dante: a well of warped space on the ground at 'from': rings crowd inward, motes fall in; power = radius
    GRAVITY_IMPACT,          // Dante: a crushing blow at 'from': a warped-space shock ring, ground cracks, a dust ring; power = radius
    GRAVITY_LANES,           // Dante: a lane of compressing chevrons from 'from' to 'to' (rock swords, spikes, pull lines); power = width
    GRAVITY_SINGULARITY,     // Dante: a black sphere with a lensing halo over 'from' that swells and collapses; power = radius
    GRAVITY_AURA,            // Dante: the heat and weight round the followed body (Body Surge, a charged fist); power = size
    BLOOD_CRESCENT,          // Vanica: a scythe crescent of blood round 'from' facing 'to'; power = radius
    BLOOD_LANCE,             // Vanica: a lance of blood from 'from' to 'to' (telegraph: a thin dashed aim line and a sigil at the tail); power = width
    BLOOD_SIGIL,             // Vanica: a thorny crimson sigil on the ground at 'from', thorns rising at the end; power = radius
    BLOOD_ARCS,              // Vanica: crimson arcs of blood leaping from 'from' to 'to' (whip, dash trail, bonds); power = size
    BLOOD_DOWNPOUR,          // Vanica: a column of blood falling on 'from' and splashing; power = radius
    SPACE_CRACK,             // Zenon: a pane of cracked space at 'from' facing 'to' (seed bit 1 = lying on the ground); power = size
    SPACE_TEAR,              // Zenon: a slit torn in space from 'from' to 'to', its rim glowing, shards at the ends; power = width
    SPACE_RINGGATE,          // Zenon: a spinning portal ring at 'from' facing 'to'; power = radius
    SPACE_SHATTER,           // Zenon: space shatters at 'from': glass shards burst out and a ring runs; power = radius
    DIVINE_PILLAR,           // Lucius: a pillar of light with halo rings at 'from'; colour gold, or purple for the soul form; power = radius
    DIVINE_HALO,             // Lucius: a halo and feather blades behind the followed body; power = size
    SOUL_VORTEX,             // Lucius: soul wisps spiralling in to 'from'; power = radius
    DIVINE_RAY,              // Lucius: a beam of light from 'from' to 'to' (telegraph: thin; strike: wide with a flash at the end); power = width
    DIVINE_SIGIL,            // Lucius: a holy sigil on the ground at 'from', turning; power = radius
    // 1.35.0 boss VFX (agent b2): ChronoLayers of the floor, relic and Avatar bosses (DevilBossLayer / StoneBossLayer / TideBossLayer / OrderBossLayer)
    BOSS_DEVIL_SIGIL, BOSS_DEVIL_CHAINS, BOSS_DEVIL_CRACKS, BOSS_DEVIL_BRAND,
    BOSS_STONE_RING, BOSS_STONE_COLUMN, BOSS_STONE_TRAIL, BOSS_STONE_FISSURE,
    BOSS_TIDE_VORTEX, BOSS_TIDE_SPOUT, BOSS_TIDE_SWEEP, BOSS_TIDE_RING,
    BOSS_ORDER_SIGIL, BOSS_ORDER_GRID, BOSS_ORDER_BEAM, BOSS_ORDER_LEDGER,
    // 1.35.0 boss VFX (agent b3): Zagred, the Blood-Red Commander and the Juggernaut (ZagredBossLayer / CommanderBossLayer / JuggernautBossLayer)
    ZAGRED_INK_BARS, ZAGRED_GLYPH_RING, ZAGRED_RULE_STONE, ZAGRED_TEXT_CORRUPT, ZAGRED_REWRITE_STRIKE,
    CMD_BANNERS, CMD_CHAINS, CMD_VAULT_LIGHT, CMD_CRIMSON_STRIKE,
    JUG_ASH_PULSE, JUG_ANTIBODY_RING,
    // 1.42.0: Lucius's final arc (LuciusCoreGemLayer)
    LUCIUS_CORE_GEM,
    // 1.44.0: the exclusive casters (Vanessa, Kahono, Rades, Kiato)
    ROUGE_FATE_TAP,       // Rouge's tap: red thread burst round the saved ally
    THREAD_COCOON,        // Arresting Dark Weave: a thread cocoon round the bound target
    THREAD_TRAP_LINE,     // a faint tripwire thread between trap nodes
    THREAD_SKIN,          // Mana Skin: a thread skin on the caster
    SONG_NOTES,           // Kahono: notes rising from the followed singer; power = size
    SONG_RING,            // Kahono: a sound ring on the ground running out to radius = power
    CORPSE_RAISE,         // a soul ripped up out of the ground at 'from' (a body rising); power = size
    CORPSE_PACT,          // the pact sigil round the followed caster (seed bit 0 = the short flash form); power = size
    BUTOH_DANCE_RIPPLE,   // Kiato: ripples under the dancer's feet
    BUTOH_AFTERIMAGE,     // Kiato: an ink after-image of the dancer
    // 1.93.0: the earth family (Sandstone, Rock, Red Ochre, Stone, Earth, Mineral): one layer (EarthFamilyLayer), the magic is read from the colour (vfx.EarthFxStyle)
    EARTHFAM_CAST,        // a charge at 'from' and a thrown body (chunks, grains, shards, pigment) flying to 'to'; power = size
    EARTHFAM_ZONE,        // a ground sigil with a rising rim and the magic's debris, radius = power
    EARTHFAM_BURST,       // an impact: flash, ring, the magic's debris flying out, a lingering afterglow; power = scale
    //     // the gem on the chest of the followed body while the core is exposed: a pulsing diamond, a halo and rising motes; power = size
    // 1.93.0: the rebuilt wiki magics, three effects each (the meaning of from / to / power is in each <Name>Layer's javadoc): FX1 cast, FX2 zone, FX3 impact
    SHAKUDO_FX1, SHAKUDO_FX2, SHAKUDO_FX3,
    SCALE_FX1, SCALE_FX2, SCALE_FX3,
    SPIKE_FX1, SPIKE_FX2, SPIKE_FX3,
    NAIL_FX1, NAIL_FX2, NAIL_FX3,
    HAIR_FX1, HAIR_FX2, HAIR_FX3,      // the gem on the chest of the followed body while the core is exposed: a pulsing diamond, a halo and rising motes; power = size
    // 1.93.0 magic rebuild (Song, Sound, Soul, Soul Corpse, Memory): FX1 = cast / projectile, FX2 = zone / field, FX3 = impact / signature (the shape protocol of docs/attribute_authoring_guide.md section 4)
    SONG_FX1, SONG_FX2, SONG_FX3,
    SOUND_FX1, SOUND_FX2, SOUND_FX3,
    SOUL_FX1, SOUL_FX2, SOUL_FX3,
    SOUL_CORPSE_FX1, SOUL_CORPSE_FX2, SOUL_CORPSE_FX3,
    MEMORY_FX1, MEMORY_FX2, MEMORY_FX3,      // the gem on the chest of the followed body while the core is exposed: a pulsing diamond, a halo and rising motes; power = size
    // 1.93.0 rebuild: Smoke, Snow, Wing, Vortex, Air and Ash Magic (<NAME>_FX1 cast / projectile, _FX2 zone (power = radius, drawn 1.5x), _FX3 impact; layers vfx/client/layer/<Name>Layer)
    SMOKE_FX1, SMOKE_FX2, SMOKE_FX3,
    SNOW_FX1, SNOW_FX2, SNOW_FX3,
    WING_FX1, WING_FX2, WING_FX3,
    VORTEX_FX1, VORTEX_FX2, VORTEX_FX3,
    AIR_FX1, AIR_FX2, AIR_FX3,
    ASH_FX1, ASH_FX2, ASH_FX3,
    // 1.93.0 magic rebuild: the own effects of Spatial, Mirror and Permeation Magic (Gravity and Slash already had their FX1..3 slots); cast / field / burst by the shape protocol of the authoring guide
    SPATIAL_FX1, SPATIAL_FX2, SPATIAL_FX3,
    MIRROR_FX1, MIRROR_FX2, MIRROR_FX3,
    PERMEATION_FX1, PERMEATION_FX2, PERMEATION_FX3,
    // 1.93.0 magic rebuild (appended): the own effect triples of Transmutation, Recombination and Modification (Mercury's MERCURY_FX1..3 exist above)
    TRANSMUTATION_FX1, TRANSMUTATION_FX2, TRANSMUTATION_FX3,
    RECOMBINATION_FX1, RECOMBINATION_FX2, RECOMBINATION_FX3,
    MODIFICATION_FX1, MODIFICATION_FX2, MODIFICATION_FX3,     // Kiato: an ink after-image of the dancer      // the gem on the chest of the followed body while the core is exposed: a pulsing diamond, a halo and rising motes; power = size
    // 1.93.0 (Water / Dark / Lightning / Flame rebuild): CAST = a travelling effect from 'from' to 'to', ZONE = a field at 'from' (power = radius), BURST = an impact at 'from' (client.layer.WaterFxLayer ...)
    WATERFX_CAST,
    WATERFX_ZONE,
    WATERFX_BURST,
    DARKFX_CAST,
    DARKFX_ZONE,
    DARKFX_BURST,
    LIGHTNINGFX_CAST,
    LIGHTNINGFX_ZONE,
    LIGHTNINGFX_BURST,
    FLAMEFX_CAST,
    FLAMEFX_ZONE,
    FLAMEFX_BURST,     // Kiato: an ink after-image of the dancer      // the gem on the chest of the followed body while the core is exposed: a pulsing diamond, a halo and rising motes; power = size
    // 1.93.0 nature-magic rebuild (vfx.client.layer.TreeLayer, VineLayer, PlantLayer, PoisonPlantLayer, MudLayer, MucusLayer): the shape protocol of the attribute guide for each magic.
    // FX1 = cast / projectile (from = origin, to = target, power = size), FX2 = zone (from = centre on the ground, power = RADIUS), FX3 = impact / signature (from = centre, to = direction hint, power = scale)
    TREE_FX1,
    TREE_FX2,
    TREE_FX3,
    VINE_FX1,
    VINE_FX2,
    VINE_FX3,
    PLANT_FX1,
    PLANT_FX2,
    PLANT_FX3,
    POISON_PLANT_FX1,
    POISON_PLANT_FX2,
    POISON_PLANT_FX3,
    MUD_FX1,
    MUD_FX2,
    MUD_FX3,
    MUCUS_FX1,
    MUCUS_FX2,
    MUCUS_FX3,
    // 1.99.0 Mana Zone (vfx.client.layer.ManaZoneLayer). Protocol: to.x = ticks already elapsed since the start tick (the radius is computed from it, so a refresh does not restart the growth),
    // to.y = style (ManaZoneGeometry.STYLE_*), to.z = growth ticks, power = the radius cap, seed = the zone's serial; SHELL = the sphere of ambient mana + its glow, GROUND = rings, footholds, motes, flow lines;
    // BURST: to.x = 0 opening pulse, 1 collapse finisher; BUBBLE = a pressurised protective space (from = centre, power = radius); GRAND_ZONE_ENV = the weather and scenery of a Grand Magic Zone round the viewer
    // (to.y = theme, to.z = effect mask, power = 0..1 intensity, colour = the zone's tint)
    MANA_ZONE_SHELL,
    MANA_ZONE_GROUND,
    MANA_ZONE_BURST,
    MANA_ZONE_BUBBLE,
    GRAND_ZONE_ENV,
    // 1.102.0 visual upgrade (vfx.client.layer.UpgradeSignatureLayer): the signature effect of an act of an upgraded weapon. The packet's seed carries the signature id of (item, act) in its upper 32 bits
    // (relics.upgrade.UpgradeItems); from = the caster (the effect follows him), to = the point he looks at; the recipe is read from assets/anime_multiverse/visual_upgrade/<item>.json
    UPGRADE_SIGNATURE,
    // 1.110.0 (vfx.client.layer.DeckSummonLayer): the card summon of the Deck of Many Things from the worn duel disk; the seed carries the card, the zone and the alignment (vfx.deck.DeckSummonGeometry.pack); follows the player
    DECK_SUMMON,
    // Storm Magic of the Stormcaller Staff (vfx.client.layer.StormLayer). The seed carries the weather parts and the spell (fairytail.storm.StormMath.packSeed); every position in time is a function of (seed, age).
    // STORM_CLOUD: from = ground centre at the start, to = at the end of the drift, power = radius: the dark cloud deck, the funnel, the eye. STORM_FALL: the same arguments: rain curtains, hail, gust rings.
    // STORM_BOLT: from = the cloud, to = the mark: one forked bolt. STORM_FRONT: from = start of the line, to = its far end, power = half width: a gale front or a storm surge. STORM_CANCEL: ends the storm of that seed early.
    STORM_CLOUD,
    STORM_FALL,
    STORM_BOLT,
    STORM_FRONT,
    STORM_CANCEL,
    // The Mana Method rune (vfx.client.layer.RuneWritingLayer): rune symbols WRITTEN in the air by a pen, rings of them, circle lines, lightning (mana.method.RuneGlyphLayout). Sent locally by the client holder
    // when the one rune packet arrives, never over the network: from = the rune's centre, to = centre + the caster's look, color = the element's tint, seed = the packed RuneSpec, duration = charge + 10 ticks
    RUNE_WRITING,
    // Star Magic nodes (vfx.client.layer.StarMagicLayer, docs/vfx_remake/star_ingame.md); the seed carries a flag the layer reads. STAR_NODE: from = the hand, to = the star, seed 0 = a star forming (comet + ground sigil);
    // STAR_LINK: one constellation line from -> to (seed = the line's index in the loop); STAR_CONJ: Conjunction, from = where the mage left, to = where they arrive; STAR_PANE: a pane hit (seed 0) or its breaking (seed 1) at
    // from, the pane centred on to; STAR_LANCE: the spear of light of Quartile Hasta from -> to (power = width); STAR_WHIP: one leg of the whip (seed = its index 0..4, so the ribbon tapers along the legs);
    // STAR_DOME: Black Neverland round from, power = radius. STAR_MAGIC stays the old shape of every other page.
    STAR_NODE,
    STAR_LINK,
    STAR_CONJ,
    STAR_PANE,
    STAR_LANCE,
    STAR_WHIP,
    STAR_DOME,
    // Sandalphon, Lord of Judgment (Veldanava, vfx.client.layer.JudgmentLayer): cold white-gold light, pale steel, thin black cracks, ticking clock / stutter motifs, a cross of light. All six are appended in this order
    // (ordinals go over the network). JUDGMENT_BULLET: from -> to, one needle shot (power = width, ~12 ticks). JUDGMENT_SIGIL: at from (the marked creature's feet), a rotating seal with a hovering blade glyph (power = size, up to 600 ticks).
    // JUDGMENT_EDICT: at from, a flat wave that sweeps out to radius power (~30) in ~20 ticks (~24 ticks). JUDGMENT_CLEAVE: from = the caster (at the height of the sweep), to = a point ~5 ahead, power = reach (~10 ticks).
    // JUDGMENT_FIELD: at from, a ground field of radius power (~8), up to 240 ticks. JUDGMENT_CROSS: Final Judgment, at from (the target): the cross of light, charge then detonation (60-70 ticks, power = size ~2).
    JUDGMENT_BULLET,
    JUDGMENT_SIGIL,
    JUDGMENT_EDICT,
    JUDGMENT_CLEAVE,
    JUDGMENT_FIELD,
    JUDGMENT_CROSS,
    // Israfil, Lord of Trials (Veldanava, vfx.client.layer.TrialLayer): deep indigo and midnight teal, cyan-white edges, brass accents; maze lines, coordinate ticks, folded-space shards, a trumpet and its sound rings, ghostly
    // afterimages. All six are appended in this order (ordinals go over the network); the colour of the packet is ignored (the palette is the layer's own).
    // TRIAL_LABYRINTH: Dimensional Labyrinth, sent FOLLOWING the trapped creature: from = its centre (the floor is drawn 0.9 below), power = cage radius (~4.5), 160 ticks. A ring of maze-patterned panes that re-shuffles every 20 ticks.
    // TRIAL_GRAVITY: Weight of Sins, sent FOLLOWING the target: from = its feet, power = size (~1.5), 40 ticks (the crush): a coordinate plate comes down on a dark disc, light streaks and chains sink, the ground cracks, a thud ring ends it.
    // TRIAL_COLLAPSE: Spatial Collapse, sent at a point: from = the ground point, to = from + (0,1,0), power = implosion radius (~6.5), 120 ticks: shards and rings are pulled in, a pinch flash and shock ring, then a lingering Nihility Collapse field.
    // TRIAL_SHIFT: Coordinate Shift: from = where the caster was, to = where they arrive (1-48 blocks apart), power = 1, 14 ticks: a flipping coordinate ring at both ends, a dashed folded line and swapped afterimages.
    // TRIAL_TRUMPET: The Grand Trumpet, sent at the caster: from = its centre, power = radius (100 in game), 50 ticks: a horn of light rays, sound rings reaching the radius in ~30 ticks, shattering glass shards, a screen shake.
    // TRIAL_RIFT: Rift Walk, sent FOLLOWING the player while it is held (re-sent by the server): from = its centre, power = 1, 100 ticks: a ghostly intangible look of rift lines, feet rings and afterimages.
    TRIAL_LABYRINTH,
    TRIAL_GRAVITY,
    TRIAL_COLLAPSE,
    TRIAL_SHIFT,
    TRIAL_TRUMPET,
    TRIAL_RIFT,
    // Jibril, Lord of Rigor (Veldanava, vfx.client.layer.JibrilLayer): white and warm gold light, pale sky-blue shadow, small rose-white accents; halos, law glyphs, chains of light, feathers, wings, a pillar from the sky.
    // All eight are appended in this order (ordinals go over the network); the colour of the packet is ignored (the palette is the layer's own).
    // JIBRIL_COMMAND: Absolute Command, sent FOLLOWING the target: from = its centre, power = size (~1.5 = the target's width x 1.6), 100 ticks: a halt glyph (an open palm in a halo) over its head, chains of light lock the limbs, a lock ring on the floor.
    // JIBRIL_JUDGMENT: Judgment of Heaven, sent at a point: from = the ground point under the target, to = from + (0,1,0), power = pillar radius (~2.5), 40 ticks: a column of divine light from the sky (64+ blocks high) pierces the ground, halos slide down it, a ground burst ring, flash and camera shake.
    // JIBRIL_PURGE: Heavenly Purge, sent at the caster: from = its centre, power = radius (50 in game), 36 ticks: holy wave rings sweep out to the radius on the ground and as a dome, feathers and motes rise, a cleansing sparkle.
    // JIBRIL_SHACKLES: Holy Shackles, sent FOLLOWING the target: from = its centre, to = the caster's chest (where the stolen buffs flow), power = size (~1.5), 60 ticks: rings of chain wrap the target and lock shut, then streams of gold sparks flow from the target to `to`.
    // JIBRIL_WORD: Word of Law, sent FOLLOWING the caster: from = its centre, power = reach (~1.8), 12-16 ticks (the parry window): a law glyph disc stands in front of the caster (in its facing), runes ring it, a thin bright edge flashes at the start.
    // JIBRIL_REFLECT: the parry lands, sent at the caster: from = the caster's centre, to = the attacker's centre (1-48 blocks), power = 1, 14 ticks: a flash and parry ring at `from`, then three bright beams of reflected light run to `to`, a burst at `to`.
    // JIBRIL_KINGDOM: Kingdom of God, sent FOLLOWING the caster and re-sent by the server every 80 ticks while held: from = its centre, power = radius (50 in game), 100 ticks (fades in over 12 ticks and out over 12): a sanctuary dome edge on the ground, a ring of tall light curtains, a floor seal of concentric rings, drifting feathers, a halo over the caster.
    // JIBRIL_WINGS: Wings of Revelation, sent FOLLOWING the player and re-sent every 80 ticks while the toggle is on and the player is in the air: from = its centre, power = span scale (1.0 = about 3 blocks per wing), 100 ticks: two pairs of feathered wings of light behind the body (behind the facing of the followed entity), a halo over the head, loose feathers.
    JIBRIL_COMMAND,
    JIBRIL_JUDGMENT,
    JIBRIL_PURGE,
    JIBRIL_SHACKLES,
    JIBRIL_WORD,
    JIBRIL_REFLECT,
    JIBRIL_KINGDOM,
    JIBRIL_WINGS,
    // Solomon, Lord of Sorcery (Veldanava, vfx.client.layer.SolomonLayer): deep indigo and violet night, antique gold, parchment white, and a small prismatic accent for the six elements (flame orange, tide blue, wind green, earth amber, storm yellow, frost cyan);
    // grimoires with turning pages, hexagrams and Solomon's seals, magic circles of nested runic rings, chains of linked circles, tall pillars of elemental light. It shares nothing with the white-gold Jibril set or the steel Sandalphon set; the colour of the packet is ignored (the palette is the layer's own).
    // All nine are appended in this order (ordinals go over the network).
    // SOLOMON_COPY: Grand Spell Copy, sent at the caster: from = the caster's centre, to = the centre of whoever cast the copied spell (1-40 blocks; the same as from when the spell is cast from the Grimoire), power = 1, 30 ticks: a scanning ring and glyph lines read the spell at `to`, streams of runes run to the caster and write themselves onto a floating page that closes into the Grimoire.
    // SOLOMON_CONVERGENCE: Arcane Convergence, sent at the caster: from = its centre, power = radius (30 in game), 30 ticks: a wide ring on the floor closes in while motes, runes and light streams of every element run in from the whole radius and sink into the caster; a final flash and a mana ring.
    // SOLOMON_REALM: Realm of Magic, sent FOLLOWING the caster and re-sent every 80 ticks while held: from = its centre, power = radius (40 in game), 100 ticks (fades in over 12 and out over 12): a dome edge of runes on the ground, a floor seal of nested rings and a hexagram, floating pages and rune lines, a crown of circles over the caster.
    // SOLOMON_CHAIN: Spell Chain, sent at the caster: from = its centre, to = a point 6-12 blocks ahead along its look direction, power = 1, 24 ticks: three magic circles of three different elements open one behind the other along the line from `from` to `to`, linked by a light chain, and fire in rapid order with a flash each.
    // SOLOMON_ERASURE: Mana Zone Erasure, sent at the caster: from = its centre, power = radius (40 in game), 30 ticks: a hexagram seal on the floor, then a wave sweeps out to the radius and everything it passes un-writes itself (glyph fragments and rune dust dissolve), a dome of three rings, a void-white flash.
    // SOLOMON_MARK: the mark of the 72 Pillars, sent FOLLOWING the marked target: from = its centre, power = size (~1.5), 40 ticks: a hexagram seal closes on the ground under it and a ring of six small circles (one per element) spins round it.
    // SOLOMON_PILLAR: The 72 Pillars on one marked target, sent at the ground point under the target: from = that point, power = the spread radius (~6), 120 ticks, seed = SolomonRules.packSeed (the low 16 bits name how many of the 72 pillars this target gets, 1-72, usually 9-24; the client works out when, where and in which element each one falls with pillarSpawnTick / pillarOffset / pillarElement, the same functions the server lands its impacts with): tall pillars of elemental light (flame, tide, wind, earth, storm, frost, light, dark) fall one after another at scattered points inside the radius, each with a ground ring, a burst, and a crater scar that fades; camera shake on the early ones.
    // SOLOMON_SKIN: Mana Skin saved a life, sent at the wearer: from = its centre, power = size (~1.5), 16 ticks: a violet-gold shell snaps on over the body, cracks with light and drinks the blow as motes, then fades.
    // SOLOMON_ABSORB: Elemental Sovereignty took an elemental projectile, sent at the projectile: from = the projectile's position, to = the wearer's chest, power = 1, 14 ticks: a small colour-tinted spark is pulled through a thin curved line into the wearer and a ring closes on the wearer's chest.
    SOLOMON_COPY,
    SOLOMON_CONVERGENCE,
    SOLOMON_REALM,
    SOLOMON_CHAIN,
    SOLOMON_ERASURE,
    SOLOMON_MARK,
    SOLOMON_PILLAR,
    SOLOMON_SKIN,
    // HERCULES_LEAP: Earth-Shattering Tremor take-off, sent at the caster's feet: from = its feet, to = the point the leap is aimed at (up to 24 blocks ahead; the same as from for a straight jump), power = 1, 16 ticks: a ring of dust and bronze shards blown out of the ground, a short upward shock column, speed lines that trail the rising body.
    // HERCULES_TREMOR: Earth-Shattering Tremor landing, sent at the ground point of the landing: from = that point, power = radius (14 in game), 44 ticks: a crater press, three shock rings that run out over the ground to the radius, cracks that radiate and glow gold, slabs of rock lifted and falling back, a column of dust; camera shake.
    // HERCULES_INVICTUS: Invictus, sent FOLLOWING the caster and re-sent every 80 ticks for the ten seconds it lasts: from = its centre, power = size (~1.6), 100 ticks (fades in over 10 and out over 10): a laurel crown of gold over the head, a flame-like aura of bronze and gold along the body, motes of embers.
    // HERCULES_GRIP: Titan's Grip, sent at the caster: from = its centre, to = the centre of the creature that is pulled (1-40 blocks), power = 1, 24 ticks: a huge bronze hand of light opens round the target, closes on it, and heavy force chains of gold run from it to the caster with a pull of speed lines along the line.
    // HERCULES_THROW: Devastating Throw, sent at the thrown creature or the lifted block: from = where it is hurled from, to = the point it lands (up to 40 blocks away), power = 1, 30 ticks: a hurled streak with a cone of shock and torn-up dust along the flight, and a heavy burst of rock and light where it lands.
    // HERCULES_ROAR: Battle Roar, sent at the caster: from = its centre, power = radius (30 in game), 36 ticks: a lion's roar drawn as three thick rings that run out to the radius with a bronze dome behind them, laurel leaves torn from the caster and blown outward, the ground ringing; camera shake.
    // HERCULES_STRIKE: World-Breaking Strike, sent at the caster: from = its centre, to = the point of the punch, 4-8 blocks ahead along its look direction, power = 1, 44 ticks: the whole body winds up into one giant fist of gold and bronze, the punch lands and the air itself cracks like glass (a web of bright cracks in a disc facing the caster), shards of space fly out, a white-gold flash and a shock ring; camera shake.
    // HERCULES_SHOCKWAVE: God of Strength, sent at the point a heavy blow lands: from = that point, power = radius (3 in game), 12 ticks: a flat ring of dust and light with a few stones thrown up. Cheap; the server sends at most one per player every 6 ticks.
    // HERCULES_BODY: Adamantine Body turned a blow aside, sent at the wearer: from = its centre, power = size (~1.5), 12 ticks: bronze plates flash on the body for an instant and ring out, with sparks. At most one every 10 ticks per wearer.
    // HERCULES_MOMENTUM: Unstoppable Momentum has grown to the next stage, sent FOLLOWING the runner: from = its centre, power = stage (1, 2 or 3), 40 ticks: speed lines and a trail of afterimages behind the body, a wind ring at the feet; the higher the stage, the more lines.
    SOLOMON_ABSORB,
    HERCULES_LEAP,
    HERCULES_TREMOR,
    HERCULES_INVICTUS,
    HERCULES_GRIP,
    HERCULES_THROW,
    HERCULES_ROAR,
    HERCULES_STRIKE,
    HERCULES_SHOCKWAVE,
    HERCULES_BODY,
    HERCULES_MOMENTUM,
    // 3.29.0 unique Ultimate effects (one per 3.28.0 skill book Ultimate), sent at the caster by the debt_burst art: from = to = the caster's feet, power = the burst radius (12-13), ~20 ticks.
    ULT_IRON_DRAGON,
    ULT_SATAN_CORE,
    ULT_ALL_CRUSH,
    ULT_GREAT_FLOOD,
    ULT_MONARCH_SHADOWS,
    ULT_CHAIRMAN_STAND,
    ULT_DEVOURING_SHADOW,
    ULT_FINAL_DOSE,
    ULT_DISASTER_FLOODS,
    ULT_THOUSAND_ELF,
    // 3.48.5 Nen (Hunter x Hunter): the aura of Ten/Zetsu/Ren/Ken/Ko/Vow (power = kind), the En sphere, Gyo, the hatsu impact and the emission bolt.
    NEN_AURA,
    NEN_EN,
    NEN_GYO,
    NEN_IMPACT,
    NEN_BEAM,
    // 3.57.0 Nen rework (NenArtLayer, docs/nen_rework.md), appended after the 3.48.5 shapes, which stay (nenVfxV2 = false draws those):
    // NEN_FLOW the aura of a window, follows the caster (power = kind 0 Ten, 1 Zetsu, 2 Ren, 3 Ken, 4 Ko, 5 Vow, 6 Shu, 7 Ryu, + a charge fraction for Ko); NEN_BURST the Ren burst and generic hit (power = size);
    // NEN_SENSE the En sphere (power = radius, + 0.5 on a refresh); NEN_EYES Gyo (follows); NEN_FIST the Enhancement fist from -> to (power = 1 + charge); NEN_BULLET an aura bullet / stolen buff from -> to;
    // NEN_SURGE Transmutation (power = 1 + nature 0 electric 1 gum 2 rubber, + radius / 10 for rubber); NEN_LINK a conjured chain from -> to; NEN_NEEDLE the Manipulation needle and strings from -> to; NEN_DOMAIN the Specialization field (follows, power = radius).
    NEN_FLOW,
    NEN_BURST,
    NEN_SENSE,
    NEN_EYES,
    NEN_FIST,
    NEN_BULLET,
    NEN_SURGE,
    NEN_LINK,
    NEN_NEEDLE,
    NEN_DOMAIN,
    // Dragon Ball Ki look (KiLayer, docs/vfx_remake/ki_dragonball.md), appended after NEN_DOMAIN: the Saiyan techniques (saiyan/) send these; the client setting saiyan.classicVfx draws nothing for them.
    // KI_BLAST orbs from -> to (power = how many, 1 = Ki Blast, 2-8 = a Rapid Barrage volley); KI_BEAM the Kamehameha from -> to (power = half-width); KI_CHARGE the sphere at the hands (power = charge 0-1, re-sent);
    // KI_SPHERE the Spirit Bomb (from = to: gathering over the head, power = radius; from != to: flying, lands at the end); KI_SHOCKWAVE flash + ground ring + dust (power = radius); KI_AFTERIMAGE Instant Transmission at from (to = the other end);
    // KI_RUSH the Meteor Combination round a foe (power = hits); KI_STRIKE Rock / Scissors / Paper from -> to (power = 1, 2, 3); KI_BARRIER the dome (power = radius, + 5 on a refresh); KI_DEFLECT the spin (power = radius);
    // KI_BIND God Bind rings (power = body height); KI_DRAGON the Dragon Fist dragon (power = body height); KI_TRANSFER the Energy Transfer stream from -> to.
    KI_BLAST,
    KI_BEAM,
    KI_CHARGE,
    KI_SPHERE,
    KI_SHOCKWAVE,
    KI_AFTERIMAGE,
    KI_RUSH,
    KI_STRIKE,
    KI_BARRIER,
    KI_DEFLECT,
    KI_BIND,
    KI_DRAGON,
    KI_TRANSFER,
    // Black Sword Greed (Berserk of Gluttony) and the devil hits (GreedLayer + GreedDevilHits, docs/vfx_remake/greed_devils.md), appended after KI_TRANSFER: sent by greed/GreedFx and devil/DevilHitFx;
    // the client settings greed.classicVfx / devil.classicVfx (anime_multiverse/greed-devil-vfx-client.toml) draw nothing for them.
    // GREED_SLASH ink crescents with a crimson edge (power = cuts; from = to: a storm of cuts round from; from -> to more than 4 apart: the cuts fly to `to`); GREED_LANCE the black-red streak from -> to
    // (power = half-width; 0.6 and up: black lightning coils round it); GREED_FLAME black flames in a cone from -> to (from = to: a ring of flames round from, power = radius); GREED_THREADS taut crimson threads
    // from -> to (power = how many); GREED_REAP the scythe's reaping arc round from (power = radius); GREED_DOME the dome of black scales round from (power = radius; 10 + radius: Reflection Fortress bursts);
    // GREED_MAW the hungry void at from devouring, souls streaming to `to` (power = victim height); GREED_LIGHTNING black lightning from -> to (from = to: crackling round from, power = radius);
    // GREED_AWAKEN black lightning over the wielder's body and two red eye glints (from = the feet, follows; power = form + 1, 9 = a new tier);
    // DEVIL_HIT a devil's combat hit in its world's anime style (from = the target's chest, to = the attacker's chest, power = DevilWorld ordinal + 1).
    GREED_SLASH,
    GREED_LANCE,
    GREED_FLAME,
    GREED_THREADS,
    GREED_REAP,
    GREED_DOME,
    GREED_MAW,
    GREED_LIGHTNING,
    GREED_AWAKEN,
    DEVIL_HIT,
    // VFX wave 3: the Tensura-style Unique / Ultimate skills in their anime look (SkillAnimeLayer, docs/vfx_remake/skill_anime.md), appended after DEVIL_HIT: sent by skill/SkillAnimeFx only;
    // the client setting skills.classicVfx (anime_multiverse/skill-anime-vfx-client.toml) draws nothing for them. The power of GATE / ARGONAUT / HOLY_FIRE carries a mode in steps of 20 (SkillAnimeVfx.mode).
    // SKILL_GATE Gate of Babylon: golden ripple gates (mode 0: count gates behind from fire weapons at `to`; 1: 20 + radius, gates over from rain weapons down on `to`; 2: Enkidu's chains bind `to`;
    // 3: Ea's crimson spiral from -> to); SKILL_FIREBOLT the instant zigzag fire-lightning bolt from -> to (power = width); SKILL_ARGONAUT the bell light (mode 0: the chime of charge = power,
    // follows; 1: 20 + charge, the white sweep from -> to; 2: 40 + charge, the hero's beam from -> to); SKILL_FROST Wynn Fimbulvetr's frost circle, ice spikes and blizzard round from (power = radius);
    // SKILL_HOLY_FIRE sacred fire (mode 0: Hestia's hearth pillar at from, power = radius; 1: 20 + radius, Rea Laevateinn's flame pillars erupting round from); SKILL_ALLURE Freya's silver allure
    // round from (power = radius); SKILL_SCREW All Fiction's giant screws (from -> to: one screw driven into `to`; from = to: power screws slam down round from); SKILL_WINGS (unused since the Black Wings skill was removed; the entry stays so the
    // ordinals after it do not move) was Black Wings on the back of the followed player (from = the feet, power = span); SKILL_SIGIL a smaller skill's signature at from (power = style + 1, SkillAnimeVfx.SIGIL_STYLES; the from -> to distance = radius).
    SKILL_GATE,
    SKILL_FIREBOLT,
    SKILL_ARGONAUT,
    SKILL_FROST,
    SKILL_HOLY_FIRE,
    SKILL_ALLURE,
    SKILL_SCREW,
    SKILL_WINGS,
    SKILL_SIGIL,
    // ===== VFX wave 4 block (SkillAnimeLayer2, docs/vfx_remake/skill_anime_wave4.md): appended after SKILL_SIGIL, sent by skill/SkillAnimeFx2 only; the client setting skills.classicVfx2
    // (anime_multiverse/skill-anime-vfx-client.toml) draws nothing for them. Other families may be appended after ANIME2_GRIMOIRE, keep this block together and do not reorder it.
    // ANIME2_SKILL a skill's signature at from (power = style + 1, SkillAnimeVfx2.SKILL_STYLES; the from -> to distance = radius or direction, see the style): Liaris Freese, Hati, Hawk Eye, Spirit Card,
    // summon cards, Shishou, the Gate's Armour / Vimana / King / Elixir, the Devil's Kick, The Almighty, The Visionary.
    // ANIME2_BEAST a Beast Will move (power = family * 20 + element + 0.5 for a finisher; family = SkillAnimeVfx2.BEAST_FAMILIES, element = SkillAnimeVfx2.ELEMENTS; from -> to = the move's line or area).
    // ANIME2_HERO a hero weapon technique (power = motif * 20 + 1 for an ultimate; motif = SkillAnimeVfx2.HERO_MOTIFS; from = the wielder's chest, to = the aim; the colour is the weapon's).
    // ANIME2_GRIMOIRE a grimoire attribute spell (power = attribute * 20 + phase * 8 + scale; attribute = SkillAnimeVfx2.GRIMOIRE_STYLES; phase 0 = the cast, from = the caster's feet, 1 = the impact at from).
    ANIME2_SKILL,
    ANIME2_BEAST,
    ANIME2_HERO,
    ANIME2_GRIMOIRE,
    // ---- Dragon Ball rework (Giant Ki Avatar), appended after SKILL_SIGIL: a translucent silver Ki giant that follows the player (from = the feet, power = its height in blocks, duration = how long it stands).
    // Drawn by vfx.client.layer.GiantAvatarLayer; sent by saiyan.SaiyanTechniques4. Other workers append their shapes after this block.
    GIANT_AVATAR,
    // ---- Berserk of Gluttony weapons (docs/sin_weapons_abilities.md), appended after GIANT_AVATAR: ONE shape for the Black Axe of Sloth, Gunblade of Envy, Spear of Vanity, Chakrams and the Seifort Holy Sword, sent by
    // sinweapons.SinFx, drawn by vfx.client.layer.SinWeaponLayer. power = weapon * 8 + style + 1 (sinweapons.SinVfx: weapon = SinRules.Kind ordinal, style 0 technique, 1 and 2 the extra techniques, 3 a plain hit,
    // 4 the passive, 5 Covet's thread); from = the wielder's chest (areas: centre, lines: the hand), to = the aim (areas: = from). The client setting sinweapons.classicVfx draws nothing for it.
    SIN_WEAPON,
    // ---- Hero weapon projectiles (docs/heroweapon/flat_parts.md), appended after GIANT_AVATAR; drawn by vfx.client.layer.HeroProjectileLayer, sent by the Legendary Bow and Spear (heroweapon/weapon/bow, spear) in place of
    // STAR_MAGIC (one packet each, as before). HERO_ARROW a solid 3D arrow flying from -> to on a glow trail (power = size); HERO_SPEAR a solid 3D spear tip flying from -> to (power = size).
    // The client setting visual.heroSolidParts = false draws the old STAR_MAGIC streak instead. Other workers append their shapes after this block.
    HERO_ARROW,
    HERO_SPEAR,
    // ---- Lords of the Mortal Sins (docs/berserk_weapons_remake.md), appended after HERO_SPEAR: ONE shape per weapon, drawn by vfx.client.layer.LordLayer, sent by lords.LordFx only. power = sin * 16 + style + 1 + radius / 40
    // (lords.LordVfxCodes: style 0..2 the three arts, 3 the Lord's decree, 4 the strained state that follows the wielder, 5 a mastery level-up, 6 a hit flash, 7 Greed's Half-Starved awakening); from = the wielder's hand or feet,
    // to = the aim (areas: = from). The client setting lords.classicVfx draws nothing for them. Other workers append their shapes after this block.
    LORD_SLOTH,
    LORD_ENVY,
    LORD_VANITY,
    LORD_HOLY,
    LORD_GREED,
    // ---- Magi (docs/boss_sinbad_phases.md), appended after LORD_GREED: drawn by vfx.client.layer.MagoiLayer, sent by the Sinbad boss and by the player's Djinn (relics.djinn.DjinnFx). MAGI_EQUIP the Djinn Equip forging
    // (from = the feet, follows, power = body height scale); MAGI_AURA the Magoi aura (follows); MAGI_RUKH a flock of Rukh from -> to (power = size); MAGI_EXTREME the Extreme Magic (from = to = the centre on the ground,
    // power = radius); MAGI_PHASE the break of a phase (from = the body centre). The colour is the Djinn's. The server settings sinbad_boss.magiVfx and djinn.magiVfx = false send none of them. Other workers append after this block.
    MAGI_EQUIP,
    MAGI_AURA,
    MAGI_RUKH,
    MAGI_EXTREME,
    MAGI_PHASE,
    // ---- Saiyan Flight Trail (5.12.0, docs/saiyan_ki_blast_trail.md), appended after MAGI_PHASE, drawn by KiLayer (KiBlastFx): one piece of the ki ribbon from -> to (the flyer's last and present place), power 1, or 2 on a burst dash.
    // The server sends one piece every 4 ticks while a Saiyan flies and has moved (server setting saiyan flight.trail); the client setting saiyan.kiBlast2 = false draws nothing for it.
    KI_TRAIL,
    // ---- Naruto line (6.4.0, docs/naruto_vfx.md), appended after KI_TRAIL, drawn by vfx.client.layer.NarutoLayer: NARUTO_CHIDORI (a hand of lightning, optional bolt to 'to'), NARUTO_RIPPLE (space rippling shut round 'from', power = radius),
    // NARUTO_CLONE (the smoke puff of a Shadow Clone at 'from'). Looks only; the Ki look switch (saiyan.classicVfx) draws nothing for them.
    NARUTO_CHIDORI,
    NARUTO_RIPPLE,
    NARUTO_CLONE,
    // ---- Wavecaller Adept skills (docs/gacha/follower_skills_spec.md), appended after NARUTO_CLONE, drawn by vfx.client.layer.WaveLashLayer: WAVE_LASH a water whip from = the hand to = the impact (power = width scale); looks only.
    WAVE_LASH,
    // ---- rest of the Wavecaller Adept set (6.15.0), appended after WAVE_LASH, drawn by WaveLashLayer: WAVE_BARRIER (follows the caster, power = radius), WAVE_DASH (from -> to), WAVE_MAELSTROM (from = to = the centre on the ground, power = radius),
    // WAVE_TSUNAMI (from -> to, power = width), WAVE_PEARL (one pearl from -> to), WAVE_WARD (follows the caster, orbiting pearls), WAVE_AURA (follows the caster, the Dominion switching on). Looks only.
    WAVE_BARRIER,
    WAVE_DASH,
    WAVE_MAELSTROM,
    WAVE_TSUNAMI,
    WAVE_PEARL,
    WAVE_WARD,
    WAVE_AURA,
    // ---- New Order / Themis (docs/new_order.md), appended after WAVE_AURA, drawn by vfx.client.layer.NewOrderLayer: ONE shape for every rule. The rule, the phase (start / end / hit / speak) and a key that lets an
    // end packet find its effect ride in the seed (skill.neworder.OrderRules.fxSeed); power = the radius in blocks. Looks only.
    NEW_ORDER,
    // ---- Black Cat (Black Thunder), drawn by vfx.client.layer.BlackThunderLayer as real geometry: aura on the caster, the awaken strike, the step's trail, the fang bite, the jump between foes.
    BLACK_THUNDER_AURA,
    BLACK_THUNDER_BURST,
    BLACK_THUNDER_STEP,
    BLACK_THUNDER_FANG,
    BLACK_THUNDER_ARC,
    // ---- Black Cat race skills, same layer: CAT_REFLEX the after-image of a dodge (to = the attacker), CAT_SHADOW_PROWL the shadow closing over her (follows her; power = the seconds unseen; power 0 = her first blow out of it: from = the foe's feet, follows the foe, seed = her id), CAT_PREDATOR_MARK (follows the foe; power = pieces of the paw + its height / 10, seed = the cat's id; it lasts as long as the mark; power 0 = the last prey is free),
    // CAT_STORM_CHARGE (follows, power = charges; below 0 = so many are let go: to = the middle of the foe, seed = its id), CAT_CELESTIAL_ROAR (power = range / 8, seed = the cat's id; below 0 = the chain on one foe: from = its feet, to = the cat, follows the foe), CAT_SOVEREIGN_DOMAIN (follows, power = range / 10), CAT_SOVEREIGN_STRIKE (from = the foe's feet, to = the caster).
    CAT_REFLEX,
    CAT_SHADOW_PROWL,
    CAT_PREDATOR_MARK,
    CAT_STORM_CHARGE,
    CAT_CELESTIAL_ROAR,
    CAT_SOVEREIGN_DOMAIN,
    CAT_SOVEREIGN_STRIKE,
    // ---- Gacha follower skills (docs/owner/handoff/gacha-skills.md), appended last, drawn by vfx.client.layer.FollowerFxLayer: ONE shape for the 52 approved kit effects. The move and the marked entities ride in
    // the seed and the colour (skill.kit.FollowerFx); from = the caster's feet, to = the ground aimed at, followEntity = the caster. Looks only; the client setting followers.newEffects = false draws the old shapes.
    FOLLOWER_FX,
    // ---- Briar as real 3D models (docs/owner/grimoires/LANE_NOTES.md), appended after FOLLOWER_FX, drawn by vfx.client.layer.BriarBloomLayer: one shape per spell. from = the hand or the middle on the ground, to = the target,
    // power = blocks or scale. visual.solidSpells = false plays the flat pieces of before (SolidSpells.old). The layer owns the whole range BLUE_ROSE_PARADISE .. BLOOM_LAND: nothing may stand between them.
    BLUE_ROSE_PARADISE,
    BLOOM_STRIKE, BLOOM_LASH, BLOOM_SPIKES, BLOOM_JAVELIN, BLOOM_VINES, BLOOM_CAGE, BLOOM_WALL, BLOOM_COAT, BLOOM_LEAP, BLOOM_GARDEN,
    BLOOM_THICKET, BLOOM_SCENT, BLOOM_WHIRL, BLOOM_HEAL, BLOOM_SPEAR, BLOOM_TREE, BLOOM_ROSES, BLOOM_QUEEN, BLOOM_SEED, BLOOM_GRAB, BLOOM_STAR_THORN, BLOOM_LAND,
    // ---- a wizard's own spells and mixed magics as 3D bodies, appended after BLOOM_LAND, drawn by vfx.client.layer.BornMagicLayer: like BORN_BEAM .. BORN_RAIN, and the seed also carries both magics (MixParts). Looks only.
    MIX_BEAM, MIX_NOVA, MIX_WAVE, MIX_RAIN,
    // ---- 7.56.0: the grimoire that comes from the tower's shelf, made of light, appended after MIX_RAIN, drawn by vfx.client.layer.GrimoireArrivalLayer. followEntity = the player, to = the shelf, power = 1 + the cover's place.
    GRIMOIRE_ARRIVAL,

    // ---- One For All (docs/owner/mha/one_for_all), appended after NEW_ORDER, drawn by vfx.client.layer.OfaLayer: the seed is the phase (skill.ofa.OfaRules.FX_*). Looks only.
    ONE_FOR_ALL,

    // ---- Half-Cold Half-Hot (docs/owner/mha/half_cold_half_hot), drawn by vfx.client.layer.HchhLayer: the seed is the phase (skill.hchh.HeatRules.FX_*). Looks only.
    HALF_COLD_HALF_HOT,

    // ---- Thunder God's Gloves and Boots worn on the followed body (docs/owner/grimoires/LANE_NOTES.md), appended after HALF_COLD_HALF_HOT, drawn by vfx.client.layer.LightningFxLayer. visual.flowingMagic = false plays LIGHTNINGFX_ZONE for the gloves and nothing for the boots, as before.
    THUNDER_GLOVES, THUNDER_BOOTS,
    // ---- Sealing Magic that closes something in, appended after THUNDER_BOOTS, drawn by vfx.client.layer.ArcaneSpellLayer: Trinity Seal as three boxes crushed to a point (the blow at tick 24), the Sealing Barrier as a chained orb
    // (worn), Seal as an orb, Grand Seal as a box. from = the middle of the target, to = the ground under it; power 1 = as tall as a player; the colour is one of seal.SealTint. visual.flowingMagic = false plays SEAL_TRINITY / SEAL_CHAINS as before.
    SEAL_STAR, SEAL_WARD, SEAL_ORB, SEAL_BOX,
    // ---- Sand, Mist, Magma, Explosion and Storm Magic, appended after SEAL_BOX, drawn by vfx.client.layer.ElementFlowLayer: attack (from -> to), area (power = radius), impact, for each. ElementFlow picks them for the
    // shapes these books borrowed and keeps the borrowed one in the seed for visual.flowingMagic = false. SAND_MAGIC and MIST_MAGIC stay for bosses, weapons and other skills.
    SAND_FX1, SAND_FX2, SAND_FX3, MIST_FX1, MIST_FX2, MIST_FX3, MAGMA_FX1, MAGMA_FX2, MAGMA_FX3, EXPLOSION_FX1, EXPLOSION_FX2, EXPLOSION_FX3, STORM_FX1, STORM_FX2, STORM_FX3,
    // ---- The seven effects of Creator of Avatars / God of Avatars (docs/owner/handoff/avatars.md), drawn by vfx.client.layer.AvatarFxLayer; sent with their bodies in AvatarPathNet.Show. Looks only.
    AVATAR_FX,
    // ---- party effects in the follower effects' format (skill.PartyFx, tools/party/gen_fx.py), drawn by FollowerFxLayer: the seed is the move. Looks only; server setting partyMagic.
    PARTY_FX,
    // ---- Steel Magic, appended after PARTY_FX: like Sand to Storm, in ElementFlowLayer.
    STEEL_FX1, STEEL_FX2, STEEL_FX3,
    // ---- Sword Magic, appended after STEEL_FX3: the same.
    SWORD_FX1, SWORD_FX2, SWORD_FX3,

    // ---- Dragon Ball rework (docs/owner/handoff/dragonball.md): the 3D ki aura of Goku and the Saiyans, drawn by vfx.client.layer.KiSolidLayer. from = the feet (follows), power = 1 + flags (1 lightning, 2 calm and
    // tall like Ultra Instinct, 4 the red flames of Kaio-ken outside). Re-sent every 20 ticks, 26 ticks long; the newest one of a creature replaces the one before.
    KI3_AURA,
    // ---- the Black Cat's sword bond, appended after KI3_AURA, drawn by vfx.client.layer.BlackThunderLayer: follows her, power = which picture (blackcat.BlackCatBond: MEET .. BLADE; MOON below 0 = from the other side), seed = the foe's id
    // for a blow (to = its middle). visual.flowingMagic = false draws nothing: the bond had no look before.
    CAT_SWORD_BOND,

    // ---- the staff moves (docs/owner/handoff/staff_abilities_table.md), drawn by vfx.client.layer.StaffLayer: the seed is staffs.StaffFx.Kind, power its size. Looks only.
    STAFF_MOVE;

    public static VfxShape byId(int id) {
        VfxShape[] v = values();
        return id >= 0 && id < v.length ? v[id] : MAGIC_CIRCLE;
    }
}

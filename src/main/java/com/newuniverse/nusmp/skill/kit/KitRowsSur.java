package com.newuniverse.nusmp.skill.kit;

import com.newuniverse.nusmp.skill.kit.KitSpec.Kit;
import com.newuniverse.nusmp.skill.kit.KitSpec.Rank;
import com.newuniverse.nusmp.skill.kit.KitSpec.Row;

import java.util.List;

import static com.newuniverse.nusmp.skill.kit.KitCatalog.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.Arch.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.Eff.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.PKind.*;

/**
 * The super-ultra-rare (SUR) kits (lane KIT-B): 4 extras + 2 uniques + 2 ultimates each. The full design (names, VFX identity, icon brief, the passives the framework cannot express yet) is in
 * docs/gacha/kits/<card>.md; the card art and lore come from docs/owner/art/npc_designs/<id>/design.md and docs/owner/card_prompts.md (original characters: no wiki source, rule 10 had nothing to look up).
 * The framework has a fixed list of passive kinds, so the design's special passives are carried by the nearest kind (docs/owner/handoff/kit-b.md lists them), the domains are CONTROL auras capped at radius 12
 * and the awakened forms are not built. Every shape is a stock VfxShape recoloured to the card; the Time Magic VFX are not used (rule 3).
 */
final class KitRowsSur {
    private KitRowsSur() {}

    /** Sovereign of Hollow Stars (mage): indigo cosmic robe, silver hair and circlet, a halo of dead stars, a hollow galaxy chest, a black hole above one palm. Void, gravity and dead stars. */
    static Kit hollowStar() {
        Row bolt = extra("hollow_dead_star_bolt", "Dead Star Bolt",
                "A pale dead star with a violet heart leaves her palm, homes onto two foes and drags them off balance as it passes.",
                a("hollow_dead_star_bolt", "Dead Star Bolt", "A homing dead star that hits two foes and slows them.", VOLLEY, 100, 120)
                        .reach(24, 0).hurt(1.5, 2).foe(SLOW, 40, 0).shape("STAR_MAGIC"));
        Row snare = extra("hollow_constellation_snare", "Constellation Snare",
                "Five stars drop in a ring and join in silver lines; every foe inside is held still for a moment.",
                a("hollow_constellation_snare", "Constellation Snare", "Linked stars hold the foes inside the ring.", CONTROL, 150, 320)
                        .reach(18, 5).hurt(0.5, 6).foe(SLOW, 60, 4).shape("STAR_LINK"));
        Row ward = extra("hollow_orbit_ring_ward", "Orbit Ring Ward",
                "Four dead stars orbit her and soak up blows; foes that press in are flung off.",
                a("hollow_orbit_ring_ward", "Orbit Ring Ward", "Orbiting dead stars: absorption hearts, foes beside her are flung off.", GUARD, 160, 400)
                        .reach(4, 4).hurt(0, 1).shove(0.6).shape("STAR_NODE"));
        Row step = extra("hollow_void_step", "Void Step",
                "She steps through a tear in space; the rift she leaves behind tugs at foes near the exit.",
                a("hollow_void_step", "Void Step", "A blink through a rift that slows the foes at the exit.", DASH, 110, 280)
                        .reach(12, 2.5).hurt(0.6, 5).foe(SLOW, 20, 0).shape("SPACE_TEAR"));
        Row cosmos = unique("hollow_cosmos", "Hollow Cosmos",
                "The cosmos in her hollow chest. One toggle wakes eight passives together: Voidlight Veil, Star Sense, Gravity Wake, Hollow Chest, Vacuum Lungs, Starlit Orbits, Cosmic Resistance and Entropy Touch. "
                        + "Seven actives wait on the wheel: Black Hole, Meteor Swarm, Singularity Lance, Star Tether, Eclipse, Nova Collapse and the domain Hollow Firmament.",
                List.of(p("hollow_voidlight_veil", "Voidlight Veil", "A veil of void light turns blows aside: absorption hearts that grow back.", PLATING, 1, 0),
                        p("hollow_star_sense", "Star Sense", "Foes within sixteen blocks show up as star dots.", AURA_GLOW, 0, 16),
                        p("hollow_gravity_wake", "Gravity Wake", "Gravity lets go of her: slow falling.", FEATHER, 0, 0),
                        p("hollow_hollow_chest", "Hollow Chest", "The hollow drinks magic and gives it back: Haste.", QUICKHANDS, 0, 0),
                        p("hollow_vacuum_lungs", "Vacuum Lungs", "She needs no air: water breathing.", GILLS, 0, 0),
                        p("hollow_starlit_orbits", "Starlit Orbits", "Dead stars carry her lightly: Speed.", SWIFTNESS, 0, 0),
                        p("hollow_cosmic_resistance", "Cosmic Resistance", "Magic breaks against the void: Resistance II.", RESISTANCE, 1, 0),
                        p("hollow_entropy_touch", "Entropy Touch", "Foes within four blocks of her grow weak.", AURA_WEAK, 0, 4)),
                List.of(a("hollow_black_hole", "Black Hole", "A black hole opens where she aims and drags foes into its centre.", PULL, 260, 560)
                                .reach(22, 9).hurt(1.2, 8).shove(1.0).shape("DARK_BLACK_HOLE"),
                        a("hollow_meteor_swarm", "Meteor Swarm", "Dead stars fall over the spot she aims at.", BURST, 330, 480)
                                .reach(24, 8).hurt(1.2, 8).shove(0.4).shape("DEMON_METEOR"),
                        a("hollow_singularity_lance", "Singularity Lance", "A thin violet-white beam that pierces a long line.", LINE, 210, 280)
                                .reach(24, 0.7).hurt(2.2, 6).shape("STAR_LANCE"),
                        a("hollow_star_tether", "Star Tether", "A silver chain of light yanks one foe to her side.", PULL, 120, 240)
                                .reach(20, 1.5).hurt(0.8, 1).foe(SLOW, 20, 4).shape("STAR_WHIP"),
                        a("hollow_eclipse", "Eclipse", "The light goes out over a wide area: foes inside cannot see.", CONTROL, 190, 600)
                                .reach(16, 12).hurt(1.0, 8).foe(BLIND, 120, 0).shape("DARK_BLACK_MOON"),
                        a("hollow_nova_collapse", "Nova Collapse", "A star contracts to a point and bursts in a ring.", NOVA, 260, 520)
                                .reach(0, 8).hurt(3.0, 8).shove(1.2).shape("STAR_DOME"),
                        a("hollow_firmament", "Hollow Firmament", "The domain: the sky turns to a starfield void. Foes inside are slowed hard and pulsed by dead stars.", CONTROL, 400, 2000)
                                .reach(0, 12).hurt(0.7, 8).foe(SLOW, 300, 2).shape("GRAVITY_AURA")));
        Row stars = unique("hollow_sovereign_of_stars", "Sovereign of Stars",
                "The crown of dead stars. One toggle wakes five passives together: Crown of Dead Stars, Void Tolerance, Constellation Memory, Starlit Grace and Gravitic Stability. "
                        + "Five actives wait on the wheel: Starfall Beam, Rift Gate, Lens Ring, Gravity Well Mine and Constellation Seal.",
                List.of(p("hollow_crown_of_dead_stars", "Crown of Dead Stars", "Every fallen foe lends her a star: Strength II.", MIGHT, 1, 0),
                        p("hollow_void_tolerance", "Void Tolerance", "Darkness and void cannot hurt her: Resistance.", RESISTANCE, 0, 0),
                        p("hollow_constellation_memory", "Constellation Memory", "The stars remember her moves: Haste II.", QUICKHANDS, 1, 0),
                        p("hollow_starlit_grace", "Starlit Grace", "She sees by starlight: night vision.", NIGHT_SIGHT, 0, 0),
                        p("hollow_gravitic_stability", "Gravitic Stability", "Gravity holds her steady: absorption hearts that grow back.", PLATING, 0, 0)),
                List.of(a("hollow_starfall_beam", "Starfall Beam", "Three vertical star beams strike down a line one after another.", LINE, 240, 320)
                                .reach(22, 1.2).hurt(2.6, 3).shape("STAR_CONJ"),
                        a("hollow_rift_gate", "Rift Gate", "Two rifts open: she and her allies near her gain Speed to cross the field.", BUFF, 200, 800)
                                .reach(0, 10).own(SPEED, 200, 1).shape("SPACE_RINGGATE"),
                        a("hollow_lens_ring", "Lens Ring", "A ring of lensed light around her bends blows away: absorption hearts and a shove for anyone close.", GUARD, 180, 500)
                                .reach(3, 3).hurt(0, 1).shove(0.5).shape("MIRROR_PANE"),
                        a("hollow_gravity_mine", "Gravity Well Mine", "A hidden gravity mine waits where she aims and bursts when foes are near.", BURST, 140, 240)
                                .reach(14, 4).hurt(1.5, 4).foe(SLOW, 60, 0).shape("GRAVITY_WELL"),
                        a("hollow_constellation_seal", "Constellation Seal", "All her stars flare at once in a burst around her.", NOVA, 280, 400)
                                .reach(0, 7).hurt(4.0, 8).shape("STAR_PANE")));
        Row sun = ultimate("hollow_collapse_of_the_hollow_sun", "Collapse of the Hollow Sun",
                "A black sun opens over the field and falls in on itself. One toggle wakes two passives: Black Sun Heart and Event Horizon Aura. Three actives wait on the wheel: Hollow Sun Pull, Sun Nova and Dark Corona.",
                List.of(p("hollow_black_sun_heart", "Black Sun Heart", "The black sun beats in her chest: Regeneration III.", REGENERATE, 2, 0),
                        p("hollow_event_horizon_aura", "Event Horizon Aura", "Foes within six blocks of her are slowed by her pull.", AURA_SLOW, 0, 6)),
                List.of(a("hollow_hollow_sun_pull", "Hollow Sun Pull", "The black sun drags every foe in reach towards its centre and crushes them.", PULL, 1100, 5600)
                                .reach(24, 12).hurt(4.5, 8).shove(1.4).shape("GRAVITY_SINGULARITY"),
                        a("hollow_sun_nova", "Sun Nova", "The black sun collapses into a ring of void light.", NOVA, 900, 4200)
                                .reach(0, 12).hurt(5.0, 8).shove(1.6).shape("DARK_BLACK_HOLE"),
                        a("hollow_dark_corona", "Dark Corona", "A corona of black fire spreads round her and withers everything in it.", CONTROL, 700, 3600)
                                .reach(0, 12).hurt(1.5, 8).foe(WITHER, 160, 1).shape("DARK_BLACK_MOON")));
        Row galaxy = ultimate("hollow_the_cracked_galaxy", "The Cracked Galaxy",
                "A cracked galaxy opens over the field and rains stars. One toggle wakes two passives: Galaxy Heart and Starlight Veil. Three actives wait on the wheel: Galaxy Rain, Galactic Mending and Crack of Stars.",
                List.of(p("hollow_galaxy_heart", "Galaxy Heart", "A galaxy turns in her chest: Regeneration II.", REGENERATE, 1, 0),
                        p("hollow_starlight_veil", "Starlight Veil", "Allies within ten blocks of her heal in the starlight.", AURA_ALLY_REGEN, 0, 10)),
                List.of(a("hollow_galaxy_rain", "Galaxy Rain", "Stars from the cracked galaxy rain down over a huge area.", BURST, 1000, 5200)
                                .reach(22, 12).hurt(4.0, 8).shove(0.8).shape("STAR_LINK"),
                        a("hollow_galactic_mending", "Galactic Mending", "Starlight closes the wounds of everyone around her.", HEAL, 800, 4400)
                                .reach(0, 12).heal(35).shape("STAR_NODE"),
                        a("hollow_crack_of_stars", "Crack of Stars", "A crack of white-gold light splits the field along a long lane.", LINE, 750, 3800)
                                .reach(24, 3).hurt(4.2, 8).shape("STAR_WHIP")));
        return kit("hollow_star", Rank.SUR, 0x7A4CE0, "black hole and dead stars", "void", List.of(bolt, snare, ward, step, cosmos, stars, sun, galaxy),
                "minecraft:amethyst_shard", "minecraft:echo_shard", "minecraft:ender_eye", "minecraft:glow_ink_sac");
    }

    /** The Last Bulwark (tank): battered silver-and-crimson plate, a fortress-gate tower shield with a glowing sigil, a torn banner cape, braced in a lunge. Iron, sigil and oath. */
    static Kit lastBulwark() {
        Row slam = extra("bulwark_gate_slam", "Gate Slam",
                "He drives the gate shield forward: foes in front are shoved back and held for a heartbeat.",
                a("bulwark_gate_slam", "Gate Slam", "A shield bash that shoves and stuns foes in front of him.", CONE, 100, 160)
                        .reach(4, 3).hurt(1.3, 6).foe(SLOW, 40, 4).shove(1.1).shape("IRON_FX1"));
        Row banner = extra("bulwark_bannerfall", "Bannerfall",
                "He plants a torn banner: he and the allies near him stand firm (Resistance).",
                a("bulwark_bannerfall", "Bannerfall", "A planted banner: Resistance for him and nearby allies.", BUFF, 170, 500)
                        .reach(0, 8).own(RESIST, 200, 1).shape("CMD_BANNERS"));
        Row wall = extra("bulwark_sigil_wall", "Sigil Wall",
                "Three panels of sigil-lit iron rise in front of him: absorption hearts and a shove for anyone close.",
                a("bulwark_sigil_wall", "Sigil Wall", "Sigil-lit iron panels: absorption hearts, foes beside him are pushed off.", GUARD, 200, 400)
                        .reach(4, 4).hurt(0, 1).own(RESIST, 160, 0).shove(0.8).shape("BARRIER_FX2"));
        Row quake = extra("bulwark_rubble_quake", "Rubble Quake",
                "A gauntlet slammed into the ground: a ring of cracked stone that slows and rattles every foe.",
                a("bulwark_rubble_quake", "Rubble Quake", "A stomp ring of cracked stone that slows foes.", NOVA, 120, 240)
                        .reach(0, 6).hurt(1.0, 8).foe(SLOW, 60, 0).shove(0.5).shape("BOSS_STONE_RING"));
        Row gate = unique("bulwark_unbroken_gate", "Unbroken Gate",
                "The gate that does not break. One toggle wakes eight passives together: Fortress Plate, Immovable, Guardian's Aggro, Intercept, Sigil Regeneration, Shield Mastery, Last Stand and Scars of Siege. "
                        + "Seven actives wait on the wheel: Bulwark Bash, Gate of Judgement, Bannerstorm, Siege Breaker, Rampart, Retaliation Pulse and the domain The Fortress Stands.",
                List.of(p("bulwark_fortress_plate", "Fortress Plate", "Battered plate that shrugs blows off: many absorption hearts that grow back.", PLATING, 2, 0),
                        p("bulwark_immovable", "Immovable", "Nothing moves him: Resistance.", RESISTANCE, 1, 0),
                        p("bulwark_guardians_aggro", "Guardian's Aggro", "Foes within ten blocks of him hit with less force.", AURA_WEAK, 0, 10),
                        p("bulwark_intercept", "Intercept", "Allies within six blocks of him recover as he takes the blows.", AURA_ALLY_REGEN, 0, 6),
                        p("bulwark_sigil_regeneration", "Sigil Regeneration", "The sigil mends him: Regeneration.", REGENERATE, 1, 0),
                        p("bulwark_shield_mastery", "Shield Mastery", "Every shield strike lands harder: Strength.", MIGHT, 0, 0),
                        p("bulwark_last_stand", "Last Stand", "He stands firmer the closer he is to falling: Resistance III.", RESISTANCE, 2, 0),
                        p("bulwark_scars_of_siege", "Scars of Siege", "Old siege scars have taught him fire: fire resistance.", FIREPROOF, 0, 0)),
                List.of(a("bulwark_bash", "Bulwark Bash", "A charge behind the shield that shoves everything in the lane.", DASH, 150, 280)
                                .reach(8, 1.8).hurt(1.5, 6).shove(1.0).shape("IRON_FX2"),
                        a("bulwark_gate_of_judgement", "Gate of Judgement", "A gate of light stands in front of him: absorption hearts, foes close to it are shoved back.", GUARD, 220, 440)
                                .reach(3, 3).hurt(0, 1).shove(0.5).shape("BARRIER_FX1"),
                        a("bulwark_bannerstorm", "Bannerstorm", "Banners whip up round him: foes nearby weaken and he stands firm.", CONTROL, 240, 600)
                                .reach(0, 12).hurt(1.0, 8).foe(WEAK, 100, 1).own(RESIST, 100, 2).shape("CMD_BANNERS"),
                        a("bulwark_siege_breaker", "Siege Breaker", "An overhead slam that cracks the ground in a ring.", NOVA, 260, 320)
                                .reach(0, 5).hurt(2.4, 8).shove(1.0).shape("BOSS_STONE_COLUMN"),
                        a("bulwark_rampart", "Rampart", "A dome of iron over him and his allies near him: absorption hearts.", BUFF, 300, 800)
                                .reach(0, 6).own(ABSORB, 160, 2).shape("BARRIER_FX3"),
                        a("bulwark_retaliation_pulse", "Retaliation Pulse", "Every blow he took is thrown back in a ring.", NOVA, 200, 500)
                                .reach(0, 8).hurt(3.2, 8).shove(1.3).shape("BOSS_STONE_TRAIL"),
                        a("bulwark_fortress_stands", "The Fortress Stands", "The domain: a ring of walls rises. Allies stand firm, foes inside are slowed and pushed to the edge.", CONTROL, 400, 2200)
                                .reach(0, 12).hurt(0.3, 8).foe(SLOW, 200, 0).own(RESIST, 300, 2).shape("BOSS_STONE_RING")));
        Row warden = unique("bulwark_siege_warden", "Siege Warden",
                "The warden of the wall. One toggle wakes five passives together: Warden's Toll, Stoneward, Bastion Reach, Dusk Vigil and Rubble Step. "
                        + "Five actives wait on the wheel: Barricade Line, Guardian's Vow, Shatter Ground, Siege Horn and Tide-Breaker.",
                List.of(p("bulwark_wardens_toll", "Warden's Toll", "Every blow he turns away sharpens the next: Strength II.", MIGHT, 1, 0),
                        p("bulwark_stoneward", "Stoneward", "Stone-hard skin: absorption hearts that grow back.", PLATING, 1, 0),
                        p("bulwark_bastion_reach", "Bastion Reach", "Allies within four blocks of him are shielded and recover.", AURA_ALLY_REGEN, 0, 4),
                        p("bulwark_dusk_vigil", "Dusk Vigil", "A watch kept in the dark: night vision.", NIGHT_SIGHT, 0, 0),
                        p("bulwark_rubble_step", "Rubble Step", "Rubble and webs do not hold him: Speed.", SWIFTNESS, 0, 0)),
                List.of(a("bulwark_barricade_line", "Barricade Line", "A line of sigil pillars rises where he aims and holds the foes behind it.", CONTROL, 190, 480)
                                .reach(12, 4).hurt(0.4, 8).foe(SLOW, 100, 3).shape("BOSS_STONE_COLUMN"),
                        a("bulwark_guardians_vow", "Guardian's Vow", "A vow to the weakest ally: warmth that closes wounds.", HEAL, 260, 1200)
                                .reach(0, 8).heal(40).shape("BARRIER_FX1"),
                        a("bulwark_shatter_ground", "Shatter Ground", "A crack runs forward along the ground and throws foes up.", LINE, 160, 280)
                                .reach(12, 1.5).hurt(1.4, 8).shove(0.8).shape("EARTH_FISSURE"),
                        a("bulwark_siege_horn", "Siege Horn", "A war horn: foes in front are shoved back and stunned for a moment.", CONE, 180, 560)
                                .reach(10, 5).hurt(0.6, 8).foe(SLOW, 40, 4).shove(1.2).shape("SOUND_FX1"),
                        a("bulwark_tide_breaker", "Tide-Breaker", "All the blows he held back are thrown in one shockwave.", NOVA, 240, 400)
                                .reach(0, 8).hurt(4.0, 8).shove(0.9).shape("BOSS_STONE_FISSURE")));
        Row wallU = ultimate("bulwark_wall_that_does_not_fall", "The Wall That Does Not Fall",
                "A colossal gate sigil rises behind him. One toggle wakes two passives: Eternal Plate and Gate Heart. Three actives wait on the wheel: Gate Sigil, Sigil Shockwave and Wall's Challenge.",
                List.of(p("bulwark_eternal_plate", "Eternal Plate", "Plate that has never broken: many absorption hearts that grow back.", PLATING, 2, 0),
                        p("bulwark_gate_heart", "Gate Heart", "The gate keeps him standing: Regeneration III.", REGENERATE, 2, 0)),
                List.of(a("bulwark_gate_sigil", "Gate Sigil", "A giant gate sigil: he and every ally near him take almost no damage.", BUFF, 1100, 6000)
                                .reach(0, 12).own(RESIST, 300, 3).shape("JUDGMENT_FIELD"),
                        a("bulwark_sigil_shockwave", "Sigil Shockwave", "The stored blows burst out in a huge ring.", NOVA, 950, 4300)
                                .reach(0, 12).hurt(5.0, 8).shove(1.6).shape("BOSS_STONE_RING"),
                        a("bulwark_walls_challenge", "Wall's Challenge", "A roar that no foe can ignore: they weaken and cannot look away.", CONTROL, 700, 3600)
                                .reach(0, 12).hurt(1.0, 8).foe(WEAK, 200, 2).shape("CMD_BANNERS")));
        Row tide = ultimate("bulwark_holding_the_tide", "Holding the Tide of Shadow",
                "He plants a knee and holds back a tide of shadow. One toggle wakes two passives: Tide Resolve and Shadow Ward. Three actives wait on the wheel: Tide Pushback, Kneel and Hold and Shadow Breaker.",
                List.of(p("bulwark_tide_resolve", "Tide Resolve", "He will not give an inch: Resistance III.", RESISTANCE, 2, 0),
                        p("bulwark_shadow_ward", "Shadow Ward", "Foes within eight blocks lose strength against his ward.", AURA_WEAK, 0, 8)),
                List.of(a("bulwark_tide_pushback", "Tide Pushback", "The shadow tide rolls back along a wide lane and throws foes before it.", LINE, 1000, 5400)
                                .reach(24, 6).hurt(4.5, 8).shove(1.5).shape("DARK_THRUST"),
                        a("bulwark_kneel_and_hold", "Kneel and Hold", "On one knee behind the shield: heavy absorption hearts and a shove for anyone close.", GUARD, 800, 4000)
                                .reach(4, 4).hurt(0, 1).own(RESIST, 300, 3).shove(1.0).shape("BARRIER_FX3"),
                        a("bulwark_shadow_breaker", "Shadow Breaker", "A burst of light through the shadow wherever he aims.", BURST, 750, 3600)
                                .reach(16, 10).hurt(4.0, 8).foe(WITHER, 120, 0).shape("DARK_BLACK_HOLE")));
        return kit("last_bulwark", Rank.SUR, 0x8E8A92, "fortress-gate tower shield", "iron", List.of(slam, banner, wall, quake, gate, warden, wallU, tide),
                "minecraft:iron_ingot", "minecraft:shield", "minecraft:cooked_beef", "minecraft:bread");
    }

    /** Crimson Sovereign (warrior): black-and-crimson armour, red eyes, a crown of thin blades, a blood-red cape, a great crimson greatsword, a throne of swords. Blood and steel. */
    static Kit crimsonSovereign() {
        Row edge = extra("sovereign_crimson_edge", "Crimson Edge",
                "The greatsword draws three slow red slashes in front of him; foes cut by them bleed.",
                a("sovereign_crimson_edge", "Crimson Edge", "Three red slashes that leave foes bleeding.", LINE, 110, 140)
                        .reach(6, 2.2).hurt(1.8, 6).foe(WITHER, 60, 0).shape("BLOOD_CRESCENT"));
        Row crown = extra("sovereign_blade_crown", "Blade Crown",
                "Four thin blades leave his crown and each flies at a foe in sight.",
                a("sovereign_blade_crown", "Blade Crown", "Four crown blades fly at foes in sight.", VOLLEY, 140, 240)
                        .reach(22, 0).hurt(0.9, 4).shape("BLOOD_LANCE"));
        Row decree = extra("sovereign_bloody_decree", "Bloody Decree",
                "A decree in blood: the foe he names glows red and is easy to find and hit.",
                a("sovereign_bloody_decree", "Bloody Decree", "Marks one foe: it glows and is hit harder by his allies.", CONTROL, 120, 360)
                        .reach(20, 2).hurt(0.5, 2).foe(GLOW, 160, 0).shape("CMD_CRIMSON_STRIKE"));
        Row stride = extra("sovereign_sanguine_stride", "Sanguine Stride",
                "A dash through the ranks in a red afterimage; foes he passes bleed.",
                a("sovereign_sanguine_stride", "Sanguine Stride", "A red dash that cuts foes on the path.", DASH, 130, 200)
                        .reach(10, 1.5).hurt(1.2, 6).foe(WITHER, 60, 0).shape("BLOOD_ARCS"));
        Row throne = unique("sovereign_throne_of_swords", "Throne of a Thousand Swords",
                "The throne of swords behind him. One toggle wakes eight passives together: Sovereign Presence, Bloodlust Edge, Crimson Mist, Blade Mastery, Black Plate, Crown of Thorns, Commanding Voice and Red-Eyed Sight. "
                        + "Seven actives wait on the wheel: Sword Stair, Crimson Sky Cleave, Throne Rift, Execution Verdict, Veil of Crimson Mist, Blood Tithe and the domain Court of Blades.",
                List.of(p("sovereign_presence", "Sovereign Presence", "Foes within ten blocks of him lose heart and hit weaker.", AURA_WEAK, 0, 10),
                        p("sovereign_bloodlust_edge", "Bloodlust Edge", "Every kill quickens his hands: Haste II.", QUICKHANDS, 1, 0),
                        p("sovereign_crimson_mist", "Crimson Mist", "The mist closes his wounds: Regeneration.", REGENERATE, 0, 0),
                        p("sovereign_blade_mastery", "Blade Mastery", "A master of the greatsword: Strength II.", MIGHT, 1, 0),
                        p("sovereign_black_plate", "Black Plate", "Black plate and crimson trim: absorption hearts that grow back.", PLATING, 1, 0),
                        p("sovereign_crown_of_thorns", "Crown of Thorns", "The crown bites back: Resistance.", RESISTANCE, 0, 0),
                        p("sovereign_commanding_voice", "Commanding Voice", "Allies within twelve blocks of him fight on and recover.", AURA_ALLY_REGEN, 0, 12),
                        p("sovereign_red_eyed_sight", "Red-Eyed Sight", "His red eyes mark every foe within sixteen blocks.", AURA_GLOW, 0, 16)),
                List.of(a("sovereign_sword_stair", "Sword Stair", "Blades rise from the ground in a stair towards the foe.", LINE, 140, 240)
                                .reach(12, 1.4).hurt(1.7, 6).shape("BLOOD_SIGIL"),
                        a("sovereign_crimson_sky_cleave", "Crimson Sky Cleave", "A leap and an overhead sweep that cleaves a wide ring.", DASH, 190, 300)
                                .reach(8, 3.5).hurt(2.5, 8).shove(0.7).shape("SLASH_SCYTHE"),
                        a("sovereign_throne_rift", "Throne Rift", "A rift opens and swords of the throne fall on the spot he aims at.", BURST, 250, 440)
                                .reach(20, 6).hurt(2.0, 8).shape("DARK_SLASH_DIMENSION"),
                        a("sovereign_execution_verdict", "Execution Verdict", "One heavy strike on one foe: the verdict is death.", LINE, 180, 360)
                                .reach(6, 0.8).hurt(4.0, 1).shape("DARK_SLASH_BLADE"),
                        a("sovereign_veil_of_crimson_mist", "Veil of Crimson Mist", "A red mist blinds foes and heals him and his allies.", CONTROL, 170, 560)
                                .reach(10, 6).hurt(0.3, 8).foe(BLIND, 100, 0).own(REGEN, 120, 1).shape("BLOOD_DOWNPOUR"),
                        a("sovereign_blood_tithe", "Blood Tithe", "A ring of blood: it hurts foes and mends allies.", NOVA, 150, 400)
                                .reach(0, 8).hurt(1.5, 8).own(REGEN, 80, 1).shape("BLOOD_FX2"),
                        a("sovereign_court_of_blades", "Court of Blades", "The domain: a forest of swords. Foes inside bleed with every pulse, his allies hit harder.", CONTROL, 400, 2000)
                                .reach(0, 12).hurt(0.7, 8).foe(WITHER, 300, 0).own(STRENGTH, 300, 1).shape("SLASH_BLADES")));
        Row oath = unique("sovereign_crimson_blood_oath", "Crimson Blood Oath",
                "The oath written in blood. One toggle wakes five passives together: Oath-Bound, Bleed Mastery, Sovereign's Will, Blood Armor and Sword Recall. "
                        + "Five actives wait on the wheel: Thousand Cut, Blood Banner, Gravewalk, Red Moon Slash and Subjugation Order.",
                List.of(p("sovereign_oath_bound", "Oath-Bound", "Allies within sixteen blocks of him share his strength to recover.", AURA_ALLY_REGEN, 0, 16),
                        p("sovereign_bleed_mastery", "Bleed Mastery", "Wounds he opens run deeper: Strength.", MIGHT, 0, 0),
                        p("sovereign_sovereigns_will", "Sovereign's Will", "No fear, no charm, no command can bend him: Resistance III.", RESISTANCE, 2, 0),
                        p("sovereign_blood_armor", "Blood Armor", "Blood hardens into armour: many absorption hearts that grow back.", PLATING, 2, 0),
                        p("sovereign_sword_recall", "Sword Recall", "His swords come home quickly: Haste.", QUICKHANDS, 0, 0)),
                List.of(a("sovereign_thousand_cut", "Thousand Cut", "Twelve slashes in a heartbeat on one foe.", LINE, 220, 400)
                                .reach(5, 1.0).hurt(3.5, 1).shape("SLASH_FX3"),
                        a("sovereign_blood_banner", "Blood Banner", "A crimson banner rises: he and the allies near him gain Haste.", BUFF, 160, 600)
                                .reach(0, 8).own(HASTE, 160, 1).shape("CMD_BANNERS"),
                        a("sovereign_gravewalk", "Gravewalk", "He climbs a stair of swords and drops on the foe.", DASH, 170, 360)
                                .reach(16, 3).hurt(2.0, 6).shape("SLASH_WAVE"),
                        a("sovereign_red_moon_slash", "Red Moon Slash", "A giant crescent of red light cuts a wide lane.", LINE, 230, 320)
                                .reach(18, 3).hurt(3.0, 8).shape("BLOOD_CRESCENT"),
                        a("sovereign_subjugation_order", "Subjugation Order", "A single word: lesser foes nearby lose their nerve.", CONTROL, 140, 600)
                                .reach(0, 12).hurt(0.3, 8).foe(WEAK, 120, 2).shape("CMD_CHAINS")));
        Row swords = ultimate("sovereign_ten_thousand_swords_crown", "Ten Thousand Swords Crown",
                "The crown of blades grows over the whole field. One toggle wakes two passives: Crown of Ten Thousand and Rain Sovereign. Three actives wait on the wheel: Sword Rain, Crown Storm and Blade Throne.",
                List.of(p("sovereign_crown_of_ten_thousand", "Crown of Ten Thousand", "Ten thousand blades guard him: many absorption hearts that grow back.", PLATING, 2, 0),
                        p("sovereign_rain_sovereign", "Rain Sovereign", "He swings like the rain falls: Strength III.", MIGHT, 2, 0)),
                List.of(a("sovereign_sword_rain", "Sword Rain", "Swords fall over a huge area for several heartbeats.", BURST, 1200, 5600)
                                .reach(20, 12).hurt(4.6, 8).shape("DARK_SLASH_WILD"),
                        a("sovereign_crown_storm", "Crown Storm", "The blades of the crown spin out in a deadly ring.", NOVA, 900, 4200)
                                .reach(0, 12).hurt(4.0, 8).shove(1.4).shape("SLASH_BLADES"),
                        a("sovereign_blade_throne", "Blade Throne", "The throne of swords stands: foes round it bleed and wither.", CONTROL, 700, 3600)
                                .reach(0, 12).hurt(1.2, 8).foe(WITHER, 200, 1).shape("DARK_SLASH_AVIDYA")));
        Row decreeU = ultimate("sovereign_final_decree", "Sovereign's Final Decree",
                "One last decree, written in a single sword. One toggle wakes two passives: Decree's Weight and Executioner's Calm. Three actives wait on the wheel: Falling Decree, Throne Impact and Last Command.",
                List.of(p("sovereign_decrees_weight", "Decree's Weight", "His word weighs a mountain: Resistance III.", RESISTANCE, 2, 0),
                        p("sovereign_executioners_calm", "Executioner's Calm", "Perfect calm before the stroke: Haste III.", QUICKHANDS, 2, 0)),
                List.of(a("sovereign_falling_decree", "Falling Decree", "A single giant sword falls on the lane he names.", LINE, 1000, 4800)
                                .reach(22, 2.5).hurt(6.0, 8).shape("DARK_SLASH_DIMENSION"),
                        a("sovereign_throne_impact", "Throne Impact", "A throne of swords rises at the point of impact.", BURST, 800, 4000)
                                .reach(18, 8).hurt(4.5, 8).shove(0.9).shape("BLOOD_SIGIL"),
                        a("sovereign_last_command", "Last Command", "The final command: every foe nearby weakens and falters.", CONTROL, 650, 3400)
                                .reach(0, 12).hurt(1.5, 8).foe(WEAK, 240, 2).shape("CMD_CRIMSON_STRIKE")));
        return kit("crimson_sovereign", Rank.SUR, 0xB01A28, "crimson greatsword", "blood", List.of(edge, crown, decree, stride, throne, oath, swords, decreeU),
                "minecraft:wither_rose", "minecraft:netherite_scrap", "minecraft:sweet_berries", "minecraft:cooked_beef");
    }

    /** Veil-Dancer Empress (archer): layered silver-and-rose veils, a jewelled crown, long black hair with pearls, barefoot, a bow of woven light with petal arrows. Moonlight, veil and petal. */
    static Kit veilEmpress() {
        Row petal = extra("veil_petal_shot", "Petal Shot",
                "Five petal arrows leave the bow of light in a fan, each with a trail of rose petals.",
                a("veil_petal_shot", "Petal Shot", "A fan of five petal arrows.", VOLLEY, 90, 120)
                        .reach(24, 0).hurt(0.8, 5).shape("CHERRY_BLOSSOM_FX1"));
        Row mirror = extra("veil_pearl_mirror", "Pearl Mirror",
                "A mirror framed in pearls: absorption hearts, and anyone close is pushed away by its glare.",
                a("veil_pearl_mirror", "Pearl Mirror", "A pearl-framed mirror: absorption hearts, foes beside her are pushed off.", GUARD, 150, 360)
                        .reach(3, 3).hurt(0, 1).shove(0.4).shape("MIRROR_PANE"));
        Row vstep = extra("veil_veil_step", "Veil Step",
                "She steps away in a swirl of veils; foes at the exit are slowed by the ribbons.",
                a("veil_veil_step", "Veil Step", "A blink in a swirl of veils that slows the foes at the exit.", DASH, 100, 240)
                        .reach(8, 1.5).hurt(0.4, 3).foe(SLOW, 30, 0).shape("MIRROR_STEP"));
        Row bloom = extra("veil_rosebloom_heal", "Rosebloom Heal",
                "Rose petals fall over her allies and close their wounds.",
                a("veil_rosebloom_heal", "Rosebloom Heal", "Petals that heal her and her allies.", HEAL, 160, 440)
                        .reach(0, 5).heal(25).shape("CHERRY_BLOSSOM_FX2"));
        Row lake = unique("veil_mirror_lake_court", "Mirror-Lake Court",
                "The court on the mirror-still lake. One toggle wakes eight passives together: Gossamer Veil, Mirror Walk, Moonlight Eyes, Thorned Petals, Silvered Aura, Lightfoot, Draw Mastery and Weave of Light. "
                        + "Seven actives wait on the wheel: Light-Woven Volley, Rose Thorn Snare, Silver Veil Dance, Moonbeam Arrow, Pearl Rain, Mirror Lake and the domain Palace Garden of Veils.",
                List.of(p("veil_gossamer_veil", "Gossamer Veil", "Layers of veil turn blows aside: absorption hearts that grow back.", PLATING, 0, 0),
                        p("veil_mirror_walk", "Mirror Walk", "She walks lightly over water: slow falling.", FEATHER, 0, 0),
                        p("veil_moonlit_sight", "Moonlight Eyes", "She sees clearly by moonlight: night vision.", NIGHT_SIGHT, 0, 0),
                        p("veil_thorned_petals", "Thorned Petals", "Her arrows carry rose thorns: Strength.", MIGHT, 0, 0),
                        p("veil_silvered_aura", "Silvered Aura", "Allies within ten blocks of her recover in the silver light.", AURA_ALLY_REGEN, 0, 10),
                        p("veil_lightfoot", "Lightfoot", "Barefoot and weightless: Jump Boost II.", LEAPING, 1, 0),
                        p("veil_draw_mastery", "Draw Mastery", "A fast, sure draw: Haste II.", QUICKHANDS, 1, 0),
                        p("veil_weave_of_light", "Weave of Light", "Arrows of light cost her nothing and mend her: Regeneration.", REGENERATE, 0, 0)),
                List.of(a("veil_light_woven_volley", "Light-Woven Volley", "She draws once and a rain of light arrows falls on the spot she aims at.", VOLLEY, 160, 320)
                                .reach(24, 0).hurt(0.6, 8).shape("CHERRY_BLOSSOM_FX3"),
                        a("veil_rose_thorn_snare", "Rose Thorn Snare", "An arrow that roots one foe in thorned vines.", LINE, 130, 280)
                                .reach(22, 0.6).hurt(1.0, 1).foe(SLOW, 60, 4).shape("BRIAR_FX1"),
                        a("veil_silver_veil_dance", "Silver Veil Dance", "A circling dance: silver ribbons cut the foes she passes.", DASH, 120, 240)
                                .reach(8, 2).hurt(1.0, 6).shape("MIRROR_FX1"),
                        a("veil_moonbeam_arrow", "Moonbeam Arrow", "A piercing arrow of moonlight.", LINE, 190, 280)
                                .reach(24, 0.8).hurt(2.4, 5).shape("MIRROR_RAY"),
                        a("veil_pearl_rain", "Pearl Rain", "Pearls fall from the sky and home onto foes.", VOLLEY, 150, 360)
                                .reach(22, 0).hurt(0.8, 6).foe(SLOW, 30, 0).shape("BUBBLE_FX1"),
                        a("veil_mirror_lake", "Mirror Lake", "A mirror-still lake spreads round her: allies gain Speed, foes on it are slowed.", CONTROL, 220, 600)
                                .reach(14, 8).hurt(0.3, 8).foe(SLOW, 100, 1).own(SPEED, 160, 1).shape("WATER_RING"),
                        a("veil_palace_garden", "Palace Garden of Veils", "The domain: a moonlit palace garden. Foes inside are slowed, she and her allies recover.", CONTROL, 400, 2000)
                                .reach(0, 12).hurt(0.4, 8).foe(SLOW, 300, 1).own(REGEN, 300, 1).shape("ELF_CIRCLE")));
        Row petals = unique("veil_empress_of_petals", "Empress of Petals",
                "The empress among the petals. One toggle wakes five passives together: Petal Trail, Coronet Pearl, Silken Resilience, Hundred-Veil and Rose Scent. "
                        + "Five actives wait on the wheel: Veil Cage, Rain of Blossoms, Dancing Arrow, Silver Gale and Crown Mirage.",
                List.of(p("veil_petal_trail", "Petal Trail", "A trail of petals under her feet: Speed.", SWIFTNESS, 0, 0),
                        p("veil_coronet_pearl", "Coronet Pearl", "The crown pearl keeps her mind quick: Haste.", QUICKHANDS, 0, 0),
                        p("veil_silken_resilience", "Silken Resilience", "Silk that magic cannot tear: Resistance II.", RESISTANCE, 1, 0),
                        p("veil_hundred_veil", "Hundred-Veil", "A hundred veils take the blows: absorption hearts that grow back.", PLATING, 1, 0),
                        p("veil_rose_scent", "Rose Scent", "Foes within six blocks of her grow dreamy and weak.", AURA_WEAK, 0, 6)),
                List.of(a("veil_veil_cage", "Veil Cage", "Ribbons wrap one foe and hold it.", CONTROL, 170, 440)
                                .reach(18, 1.5).hurt(0.5, 1).foe(SLOW, 60, 4).shape("THREAD_COCOON"),
                        a("veil_rain_of_blossoms", "Rain of Blossoms", "Blossoms fall over a wide area and cut the foes below.", BURST, 180, 480)
                                .reach(20, 8).hurt(0.6, 8).shape("CHERRY_BLOSSOM_FX1"),
                        a("veil_dancing_arrow", "Dancing Arrow", "An arrow that dances from foe to foe.", VOLLEY, 100, 240)
                                .reach(24, 0).hurt(1.3, 5).shape("MIRROR_ARRAY"),
                        a("veil_silver_gale", "Silver Gale", "A gale of silver veils shoves foes back.", CONE, 110, 320)
                                .reach(10, 5).hurt(0.8, 8).shove(1.1).shape("AIR_FX1"),
                        a("veil_crown_mirage", "Crown Mirage", "Three mirror copies of her run beside her: Speed for her and her allies.", BUFF, 220, 720)
                                .reach(0, 6).own(SPEED, 160, 1).shape("MIRROR_DOUBLE")));
        Row arrows = ultimate("veil_ten_thousand_petal_arrows", "Ten Thousand Petal Arrows",
                "The bow turns into a full moon of light. One toggle wakes two passives: Moon of Petals and Arrow Light. Three actives wait on the wheel: Petal Arrow Rain, Full Moon Draw and Petal Storm.",
                List.of(p("veil_moon_of_petals", "Moon of Petals", "The petal moon mends her: Regeneration II.", REGENERATE, 1, 0),
                        p("veil_arrow_light", "Arrow Light", "Her hands move at the speed of light: Haste III.", QUICKHANDS, 2, 0)),
                List.of(a("veil_petal_arrow_rain", "Petal Arrow Rain", "Ten thousand petal arrows fall over a huge area.", BURST, 1100, 5400)
                                .reach(22, 12).hurt(4.2, 8).shape("CHERRY_BLOSSOM_FX3"),
                        a("veil_full_moon_draw", "Full Moon Draw", "One huge arrow of the full moon along a wide lane.", LINE, 850, 4000)
                                .reach(24, 2.5).hurt(5.0, 8).shape("MIRROR_RAY"),
                        a("veil_petal_storm", "Petal Storm", "A storm of petals bursts out of her and throws foes back.", NOVA, 700, 3400)
                                .reach(0, 10).hurt(3.5, 8).shove(1.2).shape("CHERRY_BLOSSOM_FX1")));
        Row moon = ultimate("veil_moonlit_empress", "Veil of the Moonlit Empress",
                "Veils of moonlight wrap everyone near her. One toggle wakes two passives: Empress Veil and Moon Grace. Three actives wait on the wheel: Veil of Light, Moonlit Mending and Empress Stun.",
                List.of(p("veil_empress_veil", "Empress Veil", "The empress's veils turn everything aside: many absorption hearts that grow back.", PLATING, 2, 0),
                        p("veil_moon_grace", "Moon Grace", "The grace of the moon: Regeneration III.", REGENERATE, 2, 0)),
                List.of(a("veil_veil_of_light", "Veil of Light", "Veils of light wrap her and her allies: they take almost no damage.", BUFF, 1000, 5600)
                                .reach(0, 12).own(RESIST, 120, 3).shape("MIRROR_FX2"),
                        a("veil_moonlit_mending", "Moonlit Mending", "Moonlight closes the wounds of everyone near her.", HEAL, 900, 4800)
                                .reach(0, 12).heal(45).shape("ELF_CIRCLE"),
                        a("veil_empress_stun", "Empress Stun", "Foes round her are dazed and held for a moment.", CONTROL, 750, 4000)
                                .reach(0, 12).hurt(1.0, 8).foe(SLOW, 60, 4).shape("DREAM_DOME")));
        return kit("veil_empress", Rank.SUR, 0xE8708E, "bow of woven light", "moonlight", List.of(petal, mirror, vstep, bloom, lake, petals, arrows, moon),
                "minecraft:pink_petals", "minecraft:rose_bush", "minecraft:glow_berries", "minecraft:cake");
    }

    /** Fenrir (beast): a giant icy-white wolf, glowing blue eyes, a golden crescent collar and the long broken chains of Gleipnir, blue aura and lightning. Frost, storm and chain-breaker's rage. */
    static Kit fenrir() {
        Row lash = extra("gleipnir_chain_lash", "Chain Lash",
                "He swings the broken chains of Gleipnir in a whip; foes caught in it stumble.",
                a("gleipnir_chain_lash", "Chain Lash", "A whip of broken chain that slows what it hits.", LINE, 90, 120)
                        .reach(8, 1.0).hurt(1.4, 3).foe(SLOW, 30, 0).shape("CHAIN_FX1"));
        Row pounce = extra("gleipnir_rending_pounce", "Rending Pounce",
                "A lunge onto the foe: claws rend and leave it bleeding.",
                a("gleipnir_rending_pounce", "Rending Pounce", "A claw lunge that leaves foes bleeding.", DASH, 120, 200)
                        .reach(10, 1.6).hurt(2.0, 3).foe(WITHER, 60, 0).shape("SLASH_FX1"));
        Row frost = extra("gleipnir_frost_howl", "Frost Howl",
                "A howl of killing cold: a ring that numbs and shoves every foe around him.",
                a("gleipnir_frost_howl", "Frost Howl", "A frost howl ring that numbs and shoves foes.", NOVA, 130, 360)
                        .reach(0, 10).hurt(0.5, 8).foe(SLOW, 80, 1).shove(0.6).shape("SOUND_FX2"));
        Row fang = extra("gleipnir_storm_fang", "Storm Fang",
                "His jaws close on lightning: a storm bite that arcs to three foes.",
                a("gleipnir_storm_fang", "Storm Fang", "A lightning bite that arcs to three foes.", VOLLEY, 130, 240)
                        .reach(14, 0).hurt(1.2, 3).shape("LIGHTNING_FIEND"));
        Row rage = unique("gleipnir_chain_breakers_rage", "Chain-Breaker's Rage",
                "The rage of the chain that broke. One toggle wakes eight passives together: Shackle Fury, Frost Mane, Primal Senses, Storm Fur, Unleashed Gait, Broken Links, Giant's Hide and Pack Authority. "
                        + "Seven actives wait on the wheel: Gleipnir Snap, Lightning Maw, Glacial Claw Swipe, Hunt Leap, Aurora Howl, Fang Storm and the domain Ragnarok Hunt.",
                List.of(p("gleipnir_shackle_fury", "Shackle Fury", "He hits harder the more he is hurt: Strength II.", MIGHT, 1, 0),
                        p("gleipnir_frost_mane", "Frost Mane", "A mane of frost: Resistance.", RESISTANCE, 0, 0),
                        p("gleipnir_primal_senses", "Primal Senses", "He smells every foe within sixteen blocks.", AURA_GLOW, 0, 16),
                        p("gleipnir_storm_fur", "Storm Fur", "Sparks in his fur turn blows aside: absorption hearts that grow back.", PLATING, 0, 0),
                        p("gleipnir_unleashed_gait", "Unleashed Gait", "Unchained, he runs like a storm: Speed II.", SWIFTNESS, 1, 0),
                        p("gleipnir_broken_links", "Broken Links", "No chain can hold him: Jump Boost II.", LEAPING, 1, 0),
                        p("gleipnir_giants_hide", "Giant's Hide", "The hide of a giant wolf: Resistance II.", RESISTANCE, 1, 0),
                        p("gleipnir_pack_authority", "Pack Authority", "Allies within twelve blocks of him fight on and recover.", AURA_ALLY_REGEN, 0, 12)),
                List.of(a("gleipnir_snap", "Gleipnir Snap", "The chains burst outward in a golden ring.", NOVA, 150, 240)
                                .reach(0, 8).hurt(1.5, 8).shove(1.1).shape("CHAIN_FX2"),
                        a("gleipnir_lightning_maw", "Lightning Maw", "His jaw opens and a beam of lightning crosses the field.", LINE, 200, 240)
                                .reach(14, 1.0).hurt(2.2, 3).shape("LIGHTNING_GOD"),
                        a("gleipnir_glacial_claw", "Glacial Claw Swipe", "Three frost slashes in a cone that freeze foes for a moment.", CONE, 110, 180)
                                .reach(7, 4).hurt(1.8, 6).foe(SLOW, 20, 4).shape("ICE_FX1"),
                        a("gleipnir_hunt_leap", "Hunt Leap", "A great leap over the field onto the marked foe.", DASH, 170, 320)
                                .reach(14, 2.2).hurt(2.4, 3).foe(SLOW, 20, 4).shape("SLASH_FX2"),
                        a("gleipnir_aurora_howl", "Aurora Howl", "An aurora howl: he and his allies near him gain Strength.", BUFF, 220, 800)
                                .reach(0, 12).own(STRENGTH, 160, 1).shape("SNOW_FX1"),
                        a("gleipnir_fang_storm", "Fang Storm", "A whirl of claws in a tight ring around him.", NOVA, 190, 400)
                                .reach(0, 4).hurt(2.6, 8).shape("VORTEX_FX1"),
                        a("gleipnir_ragnarok_hunt", "Ragnarok Hunt", "The domain: storm clouds and snow. Foes inside are struck and slowed, he runs like the wind.", CONTROL, 400, 2200)
                                .reach(0, 12).hurt(1.2, 6).foe(SLOW, 300, 1).own(SPEED, 300, 2).shape("STORM_CLOUD")));
        Row winter = unique("gleipnir_wolf_of_final_winter", "Wolf of the Final Winter",
                "The wolf that ends the world in ice. One toggle wakes five passives together: Hungry Maw, Winter's Hunter, Beast Instinct, Hide of the Ancient and Roar Aura. "
                        + "Five actives wait on the wheel: Gjallar Howl, Iron-Fang Bite, Skoll's Chase, Ice Spear Rain and Chain Web.",
                List.of(p("gleipnir_hungry_maw", "Hungry Maw", "Every bite feeds him: Regeneration.", REGENERATE, 0, 0),
                        p("gleipnir_winters_hunter", "Winter's Hunter", "Prey slowed by frost falls fast: Strength.", MIGHT, 0, 0),
                        p("gleipnir_beast_instinct", "Beast Instinct", "He feels every blow before it lands: Speed.", SWIFTNESS, 0, 0),
                        p("gleipnir_hide_of_the_ancient", "Hide of the Ancient", "An ancient hide that no single blow breaks: many absorption hearts that grow back.", PLATING, 2, 0),
                        p("gleipnir_roar_aura", "Roar Aura", "Foes within eight blocks cower and hit weaker.", AURA_WEAK, 0, 8)),
                List.of(a("gleipnir_gjallar_howl", "Gjallar Howl", "Two waves of howl that daze every foe around him.", NOVA, 180, 600)
                                .reach(0, 12).hurt(0.6, 8).foe(SLOW, 30, 4).shape("SOUND_FX1"),
                        a("gleipnir_iron_fang_bite", "Iron-Fang Bite", "One huge bite on one foe: it bleeds and he heals.", LINE, 140, 280)
                                .reach(4, 0.8).hurt(3.0, 1).foe(WITHER, 80, 0).shape("SPIKE_FX1"),
                        a("gleipnir_skolls_chase", "Skoll's Chase", "A sprint that leaves a streak of ice and lightning cutting every foe on the path.", DASH, 190, 440)
                                .reach(20, 1.4).hurt(1.0, 8).shape("ICE_WEDGE_FX3"),
                        a("gleipnir_ice_spear_rain", "Ice Spear Rain", "Six frozen spears rise and fly at foes in sight.", VOLLEY, 150, 320)
                                .reach(20, 0).hurt(1.2, 6).shape("ICE_WEDGE_FX2"),
                        a("gleipnir_chain_web", "Chain Web", "Chains lash out and hold up to three foes.", CONTROL, 170, 480)
                                .reach(18, 4).hurt(0.6, 3).foe(SLOW, 40, 4).shape("CHAIN_FX3")));
        Row breaks = ultimate("gleipnir_gleipnir_breaks", "Gleipnir Breaks",
                "The chain snaps and the wolf is free. One toggle wakes two passives: Unchained Hide and Fang of Fimbul. Three actives wait on the wheel: Spectral Fenrir Lunge, Chain Snap Nova and Fenrir Unleashed.",
                List.of(p("gleipnir_unchained_hide", "Unchained Hide", "Free of the chain, nothing hurts him: many absorption hearts that grow back.", PLATING, 2, 0),
                        p("gleipnir_fang_of_fimbul", "Fang of Fimbul", "Fangs of the winter without end: Strength III.", MIGHT, 2, 0)),
                List.of(a("gleipnir_spectral_lunge", "Spectral Fenrir Lunge", "A giant spectral Fenrir lunges along a wide lane and bites shut.", LINE, 1100, 5400)
                                .reach(24, 4).hurt(5.0, 8).foe(SLOW, 100, 4).shape("ICE_FX3"),
                        a("gleipnir_chain_snap_nova", "Chain Snap Nova", "The last link snaps and the chains burst outward in a huge ring.", NOVA, 800, 4000)
                                .reach(0, 12).hurt(3.6, 8).shove(1.5).shape("CHAIN_FX3"),
                        a("gleipnir_fenrir_unleashed", "Fenrir Unleashed", "He runs free: he and his allies near him gain great Speed.", BUFF, 700, 3800)
                                .reach(0, 8).own(SPEED, 200, 2).shape("WING_FX3")));
        Row howl = ultimate("gleipnir_ragnarok_howl", "Ragnarok Howl",
                "A howl that ends the world. One toggle wakes two passives: Twilight Pelt and Storm Heart. Three actives wait on the wheel: Storm and Blizzard, Ragnarok Bolts and World-Ending Howl.",
                List.of(p("gleipnir_twilight_pelt", "Twilight Pelt", "A pelt of storm and twilight: Resistance III.", RESISTANCE, 2, 0),
                        p("gleipnir_storm_heart", "Storm Heart", "The storm beats in him: Regeneration II.", REGENERATE, 1, 0)),
                List.of(a("gleipnir_storm_and_blizzard", "Storm and Blizzard", "A storm and a blizzard fall on the whole field.", CONTROL, 1200, 6000)
                                .reach(0, 12).hurt(2.0, 8).foe(SLOW, 200, 2).shape("STORM_FRONT"),
                        a("gleipnir_ragnarok_bolts", "Ragnarok Bolts", "Lightning strikes every foe in sight, one after another.", VOLLEY, 900, 4400)
                                .reach(24, 0).hurt(3.0, 8).shape("LIGHTNING_GOD"),
                        a("gleipnir_world_ending_howl", "World-Ending Howl", "The howl that ends everything: a huge ring that throws foes back.", NOVA, 850, 4800)
                                .reach(0, 12).hurt(4.0, 8).shove(1.8).shape("SOUND_FX3")));
        return kit("fenrir", Rank.SUR, 0x58E0FF, "claws, fangs and the broken chain Gleipnir", "frost and storm", List.of(lash, pounce, frost, fang, rage, winter, breaks, howl),
                "minecraft:bone", "minecraft:cooked_porkchop", "minecraft:chain", "minecraft:blue_ice");
    }
}

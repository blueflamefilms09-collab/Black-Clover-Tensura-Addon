package com.newuniverse.nusmp.skill.kit;

import com.newuniverse.nusmp.skill.kit.KitSpec.Kit;
import com.newuniverse.nusmp.skill.kit.KitSpec.Rank;
import com.newuniverse.nusmp.skill.kit.KitSpec.Row;

import java.util.List;

import static com.newuniverse.nusmp.skill.kit.KitCatalog.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.Arch.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.Eff.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.Kind.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.PKind.*;

/**
 * The triple-S (SSSR) kits: 2 extras + 1 unique + 1 ultimate each. Based on docs/owner/art/npc_designs/<id>/design.md, the card art and docs/owner/card_prompts.md (original characters: no wiki source, rule 10 has nothing to look up).
 * The Time Magic VFX are not used by any of these (rule 3).
 */
final class KitRowsSssr {
    private KitRowsSssr() {}

    /** Void Fletcher (archer): a hooded archer in a black-violet cloak with a star-speckled lining, one visible glowing violet eye, a tall black-gold longbow strung with a thread of light, a dark-star arrow, a portal torn in the air behind her. */
    static Kit voidFletcher() {
        Row arrow = extra("dark_star_arrow", "Dark Star Arrow",
                "She draws the string of light to her cheek and looses an arrow made of a dark star: a long lance of black light that pierces a line of foes and leaves them withering.",
                a("dark_star_arrow", "Dark Star Arrow", "A dark-star lance down a long line: hurts everything in it and leaves it withering.", LINE, 160, 100)
                        .reach(24, 0.8).hurt(2.0, 3).foe(WITHER, 60, 0).shape("STAR_LANCE"));
        Row eye = extra("far_seeing_eye", "Far-Seeing Eye",
                "The one glowing violet eye sees past the dark: foes within sixteen blocks are marked and glow while this is on.",
                p("far_seeing_eye", "Far-Seeing Eye", "Foes within sixteen blocks glow, even through walls.", AURA_GLOW, 0, 16));
        Row quiver = unique("starlit_quiver", "Starlit Quiver",
                "A quiver of stars and a hood lined with night. One toggle wakes five passives together: Void Cloak (resistance), Marksman's Calm (strength), Starlight Steps (speed), Night's Cover (night vision) and Rift Drag (foes close to her are slowed). "
                        + "Six actives wait on the wheel: Star Shot, Triple Constellation, Rift Step, Void Net, Singularity Arrow and Cosmic Barrage.",
                List.of(p("void_cloak", "Void Cloak", "The black-violet cloak swallows blows: Resistance.", RESISTANCE, 0, 0),
                        p("marksmans_calm", "Marksman's Calm", "A held breath before every shot: Strength II.", MIGHT, 1, 0),
                        p("starlight_steps", "Starlight Steps", "She walks on starlight: Speed.", SWIFTNESS, 0, 0),
                        p("nights_cover", "Night's Cover", "The dark is her home: night vision.", NIGHT_SIGHT, 0, 0),
                        p("rift_drag", "Rift Drag", "Space frays near the portal behind her: foes within six blocks are slowed.", AURA_SLOW, 0, 6)),
                List.of(a("star_shot", "Star Shot", "A quick arrow of starlight along a line.", LINE, 90, 30)
                                .reach(24, 0.7).hurt(1.6, 3).shape("STAR_MAGIC"),
                        a("triple_constellation", "Triple Constellation", "Three star-arrows leave the bow and each homes onto a foe in sight, joined by lines of light.", VOLLEY, 160, 160)
                                .reach(20, 0).hurt(1.2, 3).shape("COMPASS_NEEDLE"),
                        a("rift_step", "Rift Step", "She steps through a tear in space along her look, dazzling foes at the exit.", DASH, 100, 140)
                                .reach(8, 1.5).foe(SLOW, 20, 0).hurt(0, 3).shape("SPACE_PORTAL"),
                        a("void_net", "Void Net", "A net of void-thread settles over the spot she aims at and snares every foe in it.", CONTROL, 170, 280)
                                .reach(18, 6).hurt(0.8, 8).foe(SLOW, 80, 2).shape("THREAD_WEB"),
                        a("singularity_arrow", "Singularity Arrow", "An arrow that opens a tiny singularity where it lands, dragging foes in towards it.", PULL, 240, 420)
                                .reach(20, 5).hurt(2.0, 8).shove(0.8).shape("SEAL_TRINITY"),
                        a("cosmic_barrage", "Cosmic Barrage", "A hail of star-arrows on up to four foes in sight, each leaving a withering mark.", VOLLEY, 280, 500)
                                .reach(22, 0).hurt(1.5, 4).foe(WITHER, 40, 0).shape("MERCURY_SPEAR")));
        Row constellation = ultimate("eternal_constellation", "Eternal Constellation",
                "The whole night sky is her quiver. One toggle wakes two passives: Starlit Dominion (regeneration) and Cosmic Sight (foes within sixteen blocks glow). Three actives wait on the wheel: Event Horizon, Star-Eater Arrow and Meteor Constellation.",
                List.of(p("starlit_dominion", "Starlit Dominion", "The stars mend her: Regeneration II.", REGENERATE, 1, 0),
                        p("cosmic_sight", "Cosmic Sight", "Every foe within sixteen blocks stands out against the dark.", AURA_GLOW, 0, 16)),
                List.of(a("event_horizon", "Event Horizon", "A black sphere opens where she aims and drags everything towards it, crushing it as it falls in.", PULL, 500, 900)
                                .reach(20, 8).hurt(3.2, 8).shove(1.2).shape("STAR_DOME"),
                        a("star_eater_arrow", "Star-Eater Arrow", "An arrow that devours a star: a huge black lance of light through a wide lane, leaving foes withering badly.", LINE, 450, 700)
                                .reach(24, 1.4).hurt(4.5, 5).foe(WITHER, 100, 1).shape("STAR_LANCE"),
                        a("meteor_constellation", "Meteor Constellation", "The constellation falls: a rain of dark meteors on the spot she aims at.", BURST, 600, 1100)
                                .reach(22, 8).hurt(3.8, 8).shove(0.6).shape("DEMON_METEOR")));
        return kit("void_fletcher", Rank.SSSR, 0xFF9B5CFF, "black-gold longbow with a light-thread string", "void and stars", List.of(arrow, eye, quiver, constellation),
                "minecraft:ender_pearl", "minecraft:amethyst_shard", "minecraft:spectral_arrow", "minecraft:glow_ink_sac");
    }

    /** War-Doll Seraph (warrior): a porcelain combat doll with ball joints, white-and-gold armour, short silver hair, six mechanical feathered wings, a gold halo-ring of blades, a long glaive, a blank face with faint cracks of light, a ruined cathedral. */
    static Kit warDoll() {
        Row orbit = extra("halo_blade_orbit", "Halo Blade Orbit",
                "The gold halo behind her breaks into blades that orbit her once and fly outward: a ring of cuts that hurts and flings every foe close to her.",
                a("halo_blade_orbit", "Halo Blade Orbit", "The halo breaks into spinning blades round her: a ring of cuts that flings foes off.", NOVA, 120, 100)
                        .reach(4, 4).hurt(1.2, 8).shove(0.7).shape("WEAPON_CONSTRUCTS"));
        Row wings = extra("wing_lattice", "Wing Lattice",
                "Six mechanical wings unfold to catch the air: while this is on she glides down gently from any height.",
                p("wing_lattice", "Wing Lattice", "Six mechanical wings catch the air: Slow Falling.", FEATHER, 0, 0));
        Row arsenal = unique("seraphic_arsenal", "Seraphic Arsenal",
                "A weapon that was built for war and keeps the beauty of a prayer. One toggle wakes five passives together: Porcelain Shell (resistance), Core Reactor (regeneration), Gilded Joints (strength), Halo Sensors (foes within twelve blocks glow) and Cracked-Light Ward (absorption plates that re-form). "
                        + "Six actives wait on the wheel: Glaive Sweep, Wing Dive, Halo Ring Throw, Judgement Lance, Cathedral Light and Six-Wing Tempest.",
                List.of(p("porcelain_shell", "Porcelain Shell", "White armour over a hard shell: Resistance II.", RESISTANCE, 1, 0),
                        p("core_reactor", "Core Reactor", "The blue core under her cuirass keeps repairing her: Regeneration.", REGENERATE, 0, 0),
                        p("gilded_joints", "Gilded Joints", "Gold ball joints turn every swing into a piston: Strength II.", MIGHT, 1, 0),
                        p("halo_sensors", "Halo Sensors", "The halo reads the room: foes within twelve blocks glow.", AURA_GLOW, 0, 12),
                        p("cracked_light_ward", "Cracked-Light Ward", "The cracks in her face leak a ward of light that re-forms as absorption hearts.", PLATING, 1, 0)),
                List.of(a("glaive_sweep", "Glaive Sweep", "A wide sweep of the long glaive across everything in front of her.", CONE, 90, 50)
                                .reach(6, 2).hurt(1.6, 8).shove(0.6).shape("SLASH_WAVE"),
                        a("wing_dive", "Wing Dive", "Six wings snap open and she dives along her look, cutting every foe on the way.", DASH, 120, 140)
                                .reach(12, 1.5).hurt(1.5, 6).shove(1.0).shape("FX_SPIRIT_OVERDRIVE"),
                        a("halo_ring_throw", "Halo Ring Throw", "Gold rings of the halo fly at up to four foes in sight and bind them in slowness.", VOLLEY, 150, 180)
                                .reach(18, 0).hurt(1.2, 4).foe(SLOW, 30, 1).shape("LIGHT_BLADE"),
                        a("judgement_lance", "Judgement Lance", "A lance of white-gold light thrown along a line.", LINE, 180, 220)
                                .reach(16, 1.4).hurt(2.2, 6).shape("FIRE_SPEAR"),
                        a("cathedral_light", "Cathedral Light", "A shaft of golden light, like one through a ruined cathedral window, falls on the spot she aims at and saps foes.", BURST, 220, 300)
                                .reach(14, 5).hurt(2.0, 8).foe(WEAK, 80, 1).shape("LIGHT_FLARE"),
                        a("six_wing_tempest", "Six-Wing Tempest", "All six wings beat at once: a storm of feathers cuts everything close and throws it out.", NOVA, 260, 400)
                                .reach(6.5, 6.5).hurt(1.8, 8).shove(1.0).shape("WIND_RING")));
        Row protocol = ultimate("seraph_protocol", "Seraph Protocol",
                "The last order of the war-doll. One toggle wakes two passives: Sanctified Chassis (resistance) and Perfect Calibration (strength). Three actives wait on the wheel: Halo Convergence, Annihilation Glaive and Resurrection Core.",
                List.of(p("sanctified_chassis", "Sanctified Chassis", "The chassis is blessed against harm: Resistance III.", RESISTANCE, 2, 0),
                        p("perfect_calibration", "Perfect Calibration", "Every joint is tuned for the kill: Strength III.", MIGHT, 2, 0)),
                List.of(a("halo_convergence", "Halo Convergence", "Every blade of the halo converges on her: a vast ring of light cuts everything within nine blocks.", NOVA, 550, 900)
                                .reach(9, 9).hurt(3.0, 8).shove(1.4).shape("FX_SPIRIT_CATACLYSM"),
                        a("annihilation_glaive", "Annihilation Glaive", "One stroke of the glaive sends a wall of white-gold light down a long lane.", LINE, 520, 800)
                                .reach(22, 2.0).hurt(4.2, 8).shape("WIND_EMPEROR"),
                        a("resurrection_core", "Resurrection Core", "The core blazes: a huge share of health returns to her and every ally near her, and a long Resistance settles over her.", HEAL, 480, 1000)
                                .reach(0, 8).heal(35).own(RESIST, 160, 1).shape("FIRE_PILLAR")));
        return kit("war_doll", Rank.SSSR, 0xFFFFD26A, "gold halo-blades and a long glaive", "light and mechanism", List.of(orbit, wings, arsenal, protocol),
                "minecraft:gold_ingot", "minecraft:amethyst_shard", "minecraft:quartz", "minecraft:glowstone_dust");
    }

    /** Clockwork Golem (tank): a towering brass-and-bronze golem of visible gears and pistons, a glowing amber core in a gold cage, a giant tower shield shaped like a clock face, steam venting from its shoulders, a crimson sash. Calm, heavy, powerful. */
    static Kit clockwork() {
        Row bulwark = extra("clockface_bulwark", "Clockface Bulwark",
                "It plants the clock-face shield and the gears lock: a thick shell of absorption, a long Resistance and a shove that clears anything leaning on it.",
                a("clockface_bulwark", "Clockface Bulwark", "Plants the clock-face shield: big absorption shell, long Resistance, foes beside it are shoved off.", GUARD, 200, 500)
                        .reach(4, 4).hurt(0, 1).own(RESIST, 140, 1).shove(0.8).shape("MERCURY_DOME"));
        Row steam = extra("scalding_steam", "Scalding Steam",
                "The boiler on its back vents through the shoulder stacks: foes within three blocks are scalded and catch fire while this is on.",
                p("scalding_steam", "Scalding Steam", "Foes within three blocks are scalded and burn.", AURA_BURN, 0, 3));
        Row fortress = unique("gearwork_fortress", "Gearwork Fortress",
                "A walking fortress of brass. One toggle wakes five passives together: Brass Plating (resistance), Boiler Heart (regeneration), Piston Muscles (strength), Cog-Locked Stance (absorption plates that re-form) and Tick-Tock Presence (foes near it slow down). "
                        + "Six actives wait on the wheel: Piston Punch, Steam Vent Burst, Clock-Face Ram, Gear Barrage, Overclock and Mainspring Release.",
                List.of(p("brass_plating", "Brass Plating", "Thick brass plates over the gears: Resistance III.", RESISTANCE, 2, 0),
                        p("boiler_heart", "Boiler Heart", "The boiler keeps the amber core fed and the plates mended: Regeneration.", REGENERATE, 0, 0),
                        p("piston_muscles", "Piston Muscles", "Pistons behind every limb: Strength II.", MIGHT, 1, 0),
                        p("cog_locked_stance", "Cog-Locked Stance", "Cogs lock into place and re-form as absorption plates every few seconds.", PLATING, 2, 0),
                        p("tick_tock_presence", "Tick-Tock Presence", "The slow ticking of the great gears drags at foes within six blocks: Slowness II.", AURA_SLOW, 1, 6)),
                List.of(a("piston_punch", "Piston Punch", "A piston-driven fist into everything in front of it.", CONE, 90, 60)
                                .reach(4, 2).hurt(1.7, 5).shove(1.2).shape("EARTH_RISE"),
                        a("steam_vent_burst", "Steam Vent Burst", "Every vent opens at once: a ring of scalding steam blinds and throws foes back.", NOVA, 130, 150)
                                .reach(5, 5).hurt(1.1, 8).foe(BLIND, 40, 0).shove(0.9).shape("WATER_BURST"),
                        a("clock_face_ram", "Clock-Face Ram", "It drives the clock-face shield forward like a ram, flattening every foe in the path.", DASH, 150, 200)
                                .reach(8, 1.8).hurt(1.4, 5).shove(1.4).shape("EARTH_RISE"),
                        a("gear_barrage", "Gear Barrage", "Loose gears fire from its joints at up to four foes in sight.", VOLLEY, 170, 220)
                                .reach(14, 0).hurt(1.1, 4).shape("MERCURY_SPEAR"),
                        a("overclock", "Overclock", "It spins every gear past its limit: Strength II for it and the allies beside it.", BUFF, 180, 500)
                                .reach(0, 6).own(STRENGTH, 200, 1).shape("SPIRIT_AURA"),
                        a("mainspring_release", "Mainspring Release", "The mainspring lets go: a shock of stored force bursts on the spot it points at, hurting and slowing foes.", BURST, 300, 600)
                                .reach(8, 7).hurt(2.4, 8).foe(SLOW, 60, 1).shove(1.5).shape("FX_SPIRIT_NOVA")));
        Row sovereign = ultimate("clocktower_sovereign", "Clocktower Sovereign",
                "The great tower itself, standing up. One toggle wakes two passives: Immovable Cogs (resistance) and Perpetual Motion (regeneration). Three actives wait on the wheel: Grand Chime, Titan's Descent and Winding Wall.",
                List.of(p("immovable_cogs", "Immovable Cogs", "Nothing moves it that it does not allow: Resistance III.", RESISTANCE, 2, 0),
                        p("perpetual_motion", "Perpetual Motion", "The gears never stop and neither does the mending: Regeneration II.", REGENERATE, 1, 0)),
                List.of(a("grand_chime", "Grand Chime", "The great bell of the tower tolls: a shock of sound cuts everything within ten blocks and leaves it weak.", NOVA, 520, 900)
                                .reach(10, 10).hurt(3.0, 8).foe(WEAK, 100, 1).shove(1.4).shape("SPIRIT_AURA"),
                        a("titans_descent", "Titan's Descent", "It leaps and lands: the whole tower comes down on the spot it points at.", BURST, 560, 1000)
                                .reach(14, 8).hurt(4.2, 8).foe(SLOW, 100, 2).shove(1.6).shape("EARTH_RAMPAGE"),
                        a("winding_wall", "Winding Wall", "A wall of locked gears closes round it: the thickest ward of all and a long, deep Resistance.", GUARD, 480, 1000)
                                .reach(6, 6).hurt(0, 1).own(RESIST, 200, 2).shove(1.0).shape("MERCURY_DOME")));
        return kit("clockwork", Rank.SSSR, 0xFFE0A030, "clock-face tower shield and piston fists", "brass, steam and gears", List.of(bulwark, steam, fortress, sovereign),
                "minecraft:copper_ingot", "minecraft:gold_ingot", "minecraft:clock", "minecraft:redstone");
    }
}

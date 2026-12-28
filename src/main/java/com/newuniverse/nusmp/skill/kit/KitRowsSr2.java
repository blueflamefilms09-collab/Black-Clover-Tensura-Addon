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
 * The six newer SR kits, 1 extra + 1 unique each, with the big moves and ranges the owner approved (docs/owner/art/follower_rework/numbers_25.md). Original characters; every attack has a main shape no other follower has.
 */
final class KitRowsSr2 {
    private KitRowsSr2() {}

    /** Hearthguard Squire (tank): a real little fireplace as a shield, and a hammer. The warmth of a house, carried into a fight. */
    static Kit hearthguard() {
        Row grate = extra("hearthguard_open_grate", "Open the Grate",
                "The grate of the shield swings open and the hearth breathes out: a rolling wave of house fire burns every foe in front of them.",
                a("hearthguard_open_grate", "Open the Grate", "The hearth in the shield breathes out: foes in front of them burn.", CONE, 110, 140)
                        .reach(5, 2).hurt(0.9, 6).foe(BURN, 60, 0).shape("FX_FIRE_ERUPTION"));
        Row keeper = unique("hearthguard_keeper_of_the_hearth", "Keeper of the Hearth",
                "Nobody freezes while this fire burns. One toggle wakes five passives together: Banked Coals (resistance), Warm Bread (regeneration), Sooty Coat (fire resistance), Firebrick Skin (absorption hearts that re-form) and Circle of Warmth (friends close by regenerate). "
                        + "Six actives wait on the wheel: Brick by Brick, Coal Scuttle, Mind the Door, Chimney Smoke, Red Poker and Fireside Stand.",
                List.of(p("hearthguard_banked_coals", "Banked Coals", "The coals never go out, and neither do they: Resistance.", RESISTANCE, 0, 0),
                        p("hearthguard_warm_bread", "Warm Bread", "There is always a loaf by the fire: slow regeneration.", REGENERATE, 0, 0),
                        p("hearthguard_sooty_coat", "Sooty Coat", "A coat that has stood by the fire for years: Fire Resistance.", FIREPROOF, 0, 0),
                        p("hearthguard_firebrick_skin", "Firebrick Skin", "Bricks of the hearth guard them: absorption hearts that re-form every few seconds.", PLATING, 1, 0),
                        p("hearthguard_circle_of_warmth", "Circle of Warmth", "Friends within five blocks slowly regenerate.", AURA_ALLY_REGEN, 0, 5)),
                List.of(a("hearthguard_brick_by_brick", "Brick by Brick", "The hammer falls and a ring of glowing bricks jumps out of the ground round them, hurting foes and pushing them off.", NOVA, 100, 90)
                                .reach(4, 4).hurt(0.9, 6).shove(0.6).shape("EARTHFAM_BURST"),
                        a("hearthguard_coal_scuttle", "Coal Scuttle", "A shovel of glowing coals flies to the spot they aim at, bounces and bursts into flame.", BURST, 130, 150)
                                .reach(12, 3).hurt(1.1, 6).foe(BURN, 80, 0).shape("FLAMEFX_BURST"),
                        a("hearthguard_mind_the_door", "Mind the Door", "They run at the foe behind a burning house door: whoever stands in the way is thrown aside.", DASH, 90, 170)
                                .reach(6, 1.6).hurt(0.9, 4).shove(1.0).shape("FIRE_BURST"),
                        a("hearthguard_chimney_smoke", "Chimney Smoke", "A chimney rises where they aim, and its thick smoke blinds every foe round it.", CONTROL, 140, 320)
                                .reach(10, 5).hurt(0.5, 8).foe(BLIND, 50, 0).shape("SMOKE_FX1"),
                        a("hearthguard_red_poker", "Red Poker", "A long red-hot poker stabs out along a line and leaves a burning stripe.", LINE, 120, 130)
                                .reach(9, 1.2).hurt(1.2, 5).foe(BURN, 60, 0).shape("FIRE_SPEAR"),
                        a("hearthguard_fireside_stand", "Fireside Stand", "The big one: they plant the hearth and a whole fireside grows round them. Friends within five blocks get absorption hearts and Resistance II for a good while.", GUARD, 300, 600)
                                .reach(5, 4).own(RESIST, 200, 1).shove(0.8).shape("EARTH_RISE")));
        return kit("hearthguard", Rank.SR, 0xFFE8793A, "hearth shield and hammer", "hearth fire", List.of(grate, keeper),
                "minecraft:bread", "minecraft:brick", "minecraft:charcoal", "minecraft:baked_potato");
    }

    /** Thornbow Scout (archer): a living bramble branch for a bow. Hedges, thorns, wild roses, berries. */
    static Kit thornbow() {
        Row briar = extra("thornbow_briar_shot", "Briar Shot",
                "An arrow that is still growing: behind it a briar races along its path and tears at every foe it passes.",
                a("thornbow_briar_shot", "Briar Shot", "An arrow with a briar growing behind it hurts every foe in a line.", LINE, 100, 65)
                        .reach(16, 0.9).hurt(1.4, 4).shape("BRIAR_FX1"));
        Row hedge = unique("thornbow_walker_of_the_hedge", "Walker of the Hedge",
                "They know every gap in every hedge. One toggle wakes five passives together: Burr Sense (foes close by glow), Fox Trot (speed), Fern Step (high leaps), Owl's Errand (night vision) and Sap in the Veins (regeneration). "
                        + "Six actives wait on the wheel: Three Wild Roses, Snare Root, Hedge Gap, Thistledown, Berry Poultice and Bramble Volley.",
                List.of(p("thornbow_burr_sense", "Burr Sense", "Burrs cling to whoever sneaks past: foes within ten blocks glow.", AURA_GLOW, 0, 10),
                        p("thornbow_fox_trot", "Fox Trot", "They run the way a fox does: Speed.", SWIFTNESS, 0, 0),
                        p("thornbow_fern_step", "Fern Step", "The ferns push back under their boots: high leaps.", LEAPING, 0, 0),
                        p("thornbow_owl_hours", "Owl's Errand", "The owls taught them the night: night vision.", NIGHT_SIGHT, 0, 0),
                        p("thornbow_sap_in_the_veins", "Sap in the Veins", "Small cuts close like bark: slow regeneration.", REGENERATE, 0, 0)),
                List.of(a("thornbow_three_wild_roses", "Three Wild Roses", "Three arrows look for up to three foes, and a white wild rose opens where each one lands.", VOLLEY, 140, 160)
                                .reach(14, 0).hurt(0.8, 3).shape("BLOOM_STRIKE"),
                        a("thornbow_snare_root", "Snare Root", "Loops of root close round the feet of every foe near the spot they aim at.", CONTROL, 130, 260)
                                .reach(14, 4).hurt(0.5, 8).foe(SLOW, 70, 2).shape("TREE_ROOTS"),
                        a("thornbow_hedge_gap", "Hedge Gap", "A hedge opens in front of them, they slip through, and the leaves cut whoever stands in the way.", DASH, 90, 150)
                                .reach(7, 1.4).hurt(0.8, 4).own(SPEED, 40, 0).shape("VINE_FX1"),
                        a("thornbow_thistledown", "Thistledown", "A thistle swells where the arrow lands and bursts: its down drifts through the foes and weakens them.", BURST, 150, 220)
                                .reach(14, 3.5).hurt(1.1, 6).foe(WEAK, 70, 0).shape("PLANT_FX2"),
                        a("thornbow_berry_poultice", "Berry Poultice", "Red berries burst in the hand and their juice closes wounds, their own and those of friends beside them.", HEAL, 160, 500)
                                .reach(0, 5).heal(15).shape("PLANT_FX1"),
                        a("thornbow_bramble_volley", "Bramble Volley", "The big one: a rain of thorns falls on the spot they aim at and arches of bramble close over it. Foes are hurt and held fast.", BURST, 300, 600)
                                .reach(14, 5).hurt(2.2, 8).foe(SLOW, 80, 2).shape("BLOOM_THICKET")));
        return kit("thornbow", Rank.SR, 0xFF7FB4E8, "bramble branch bow", "hedge and thorn", List.of(briar, hedge),
                "minecraft:sweet_berries", "minecraft:rabbit_stew", "minecraft:arrow", "minecraft:rose_bush");
    }

    /** Dusk Acolyte (healer): a crook with a crescent lantern and a moth of warm light. The last light of the evening. */
    static Kit duskAcolyte() {
        Row moth = extra("dusk_moth_light", "Moth Light",
                "Moths of warm light leave their hand, settle on every friend close by and carry a little of the hurt away with them.",
                a("dusk_moth_light", "Moth Light", "Moths of light settle on friends close by and heal them.", HEAL, 150, 420)
                        .reach(0, 6).heal(12).shape("LIGHT_FLARE"));
        Row last = unique("dusk_last_light_of_evening", "Last Light of Evening",
                "They light the lamps when the day gives up. One toggle wakes five passives together: Evening Calm (regeneration), Lamplit Way (friends close by regenerate), Soft Footfall (slow falling), Half-Light Eyes (night vision) and Drowsy Hour (foes close by are slowed). "
                        + "Six actives wait on the wheel: Shepherd's Hook, Nine Candles, Long Shadow, Lamplighter's Lullaby, Stole of Mercy and Lantern of Dusk.",
                List.of(p("dusk_evening_calm", "Evening Calm", "The day is over and nothing is urgent: slow regeneration.", REGENERATE, 0, 0),
                        p("dusk_lamplit_way", "Lamplit Way", "Friends within six blocks slowly regenerate in the lantern's light.", AURA_ALLY_REGEN, 0, 6),
                        p("dusk_soft_footfall", "Soft Footfall", "They come down as quietly as the dark: slow falling.", FEATHER, 0, 0),
                        p("dusk_half_light_eyes", "Half-Light Eyes", "Their eyes have never needed noon: night vision.", NIGHT_SIGHT, 0, 0),
                        p("dusk_drowsy_hour", "Drowsy Hour", "Foes within five blocks feel how late it is and slow down.", AURA_SLOW, 0, 5)),
                List.of(a("dusk_shepherds_hook", "Shepherd's Hook", "A great crook of light reaches round the foes at the spot they aim at and draws them together.", PULL, 130, 200)
                                .reach(10, 3).hurt(0.8, 6).shove(0.7).shape("DIVINE_SIGIL"),
                        a("dusk_nine_candles", "Nine Candles", "Nine candles light up one after another round them and flare together, hurting foes in the ring.", NOVA, 110, 150)
                                .reach(4.5, 4.5).hurt(0.9, 6).shape("DIVINE_HALO"),
                        a("dusk_long_shadow", "Long Shadow", "The evening shadow of their crook runs far along the ground, and foes it touches lose their strength.", LINE, 120, 125)
                                .reach(11, 1.2).hurt(1.1, 5).foe(WEAK, 80, 0).shape("SHADOW_POOL"),
                        a("dusk_lullaby", "Lamplighter's Lullaby", "Lines of music wind round the foes at the spot they aim at. Their steps grow heavy.", CONTROL, 150, 300)
                                .reach(10, 5).hurt(0.5, 8).foe(SLOW, 80, 1).shape("SONG_RING"),
                        a("dusk_stole_of_mercy", "Stole of Mercy", "The bands of their stole unroll and wrap round them: absorption hearts and quick regeneration, and foes beside them are pushed off.", GUARD, 140, 400)
                                .reach(3, 3).own(REGEN, 60, 1).shove(0.6).shape("BARRIER_FX1"),
                        a("dusk_lantern_of_dusk", "Lantern of Dusk", "The big one: a great lantern is lit above them, and its warm light heals them and every friend within eight blocks.", HEAL, 280, 600)
                                .reach(0, 8).heal(25).own(REGEN, 80, 0).shape("DIVINE_PILLAR")));
        return kit("dusk_acolyte", Rank.SR, 0xFFF2B56A, "crook staff with a crescent lantern", "evening light", List.of(moth, last),
                "minecraft:lantern", "minecraft:candle", "minecraft:honey_bottle", "minecraft:lilac");
    }

    /** Ironvine Duelist (warrior): a rapier with a guard of vines and an arm wound with living iron. */
    static Kit ironvine() {
        Row riposte = extra("ironvine_riposte", "Thorn Riposte",
                "Three thrusts so quick that they look like one: three needles of steel light hit the same foe line high, low and in the middle.",
                a("ironvine_riposte", "Thorn Riposte", "Three quick thrusts along a short line.", LINE, 90, 75)
                        .reach(6, 1.1).hurt(1.3, 3).shape("DARK_THRUST"));
        Row garden = unique("ironvine_the_iron_garden", "The Iron Garden",
                "Iron can be grown if you are patient. One toggle wakes five passives together: Duelist's Distance (speed), Tempered Stem (strength), Rustless Leaf (resistance), Quick Wrist (haste) and Barbed Manners (foes close by weaken). "
                        + "Six actives wait on the wheel: Basket Guard, Trellis Step, Garden Shears, Creeping Runner, Wreath of Blades and Iron Bloom.",
                List.of(p("ironvine_duelists_distance", "Duelist's Distance", "Always one step nearer or farther than you think: Speed.", SWIFTNESS, 0, 0),
                        p("ironvine_tempered_stem", "Tempered Stem", "The vine on the arm pulls every thrust tighter: Strength.", MIGHT, 0, 0),
                        p("ironvine_rustless_leaf", "Rustless Leaf", "Leaves of iron lie over the coat: Resistance.", RESISTANCE, 0, 0),
                        p("ironvine_quick_wrist", "Quick Wrist", "The blade is back before you saw it go: Haste.", QUICKHANDS, 0, 0),
                        p("ironvine_barbed_manners", "Barbed Manners", "Polite, and sharp: foes within four blocks grow weak.", AURA_WEAK, 0, 4)),
                List.of(a("ironvine_basket_guard", "Basket Guard", "Vines of iron weave a basket round them: absorption hearts and Resistance, and foes beside them are pushed off.", GUARD, 120, 300)
                                .reach(2.5, 2.5).own(RESIST, 60, 0).shove(0.7).shape("IRON_FX1"),
                        a("ironvine_trellis_step", "Trellis Step", "They dash through a trellis of iron that springs up on their path and cuts everyone it catches.", DASH, 100, 155)
                                .reach(8, 1.5).hurt(1.1, 4).shape("SLASH_FX1"),
                        a("ironvine_garden_shears", "Garden Shears", "Two leaves of iron as long as a man snap shut in front of them.", CONE, 110, 90)
                                .reach(5, 2).hurt(1.3, 6).shape("SLASH_SCYTHE"),
                        a("ironvine_creeping_runner", "Creeping Runner", "Runners creep off under the ground and come up as a spike below up to three foes.", VOLLEY, 150, 180)
                                .reach(9, 0).hurt(0.9, 3).foe(SLOW, 40, 1).shape("SPIKE_FX1"),
                        a("ironvine_wreath_of_blades", "Wreath of Blades", "A wreath of iron leaves spins out from them and back, cutting everyone close by twice as it passes.", NOVA, 140, 200)
                                .reach(4, 4).hurt(1.2, 6).shape("SLASH_BLADES"),
                        a("ironvine_iron_bloom", "Iron Bloom", "The big one: the thrust goes in, and at its point a rose of iron as big as a cart bursts open.", BURST, 310, 600)
                                .reach(8, 4).hurt(2.4, 8).shove(0.6).shape("BLUE_ROSE_PARADISE")));
        return kit("ironvine", Rank.SR, 0xFF8FC4B4, "rapier with a vine guard", "living iron", List.of(riposte, garden),
                "minecraft:iron_ingot", "minecraft:vine", "minecraft:apple", "minecraft:glow_lichen");
    }

    /** Sparkwright Apprentice (mage): two giant gauntlets with a ball of sparks between them, coils on the back. A workshop with legs. */
    static Kit sparkwright() {
        Row test = extra("sparkwright_test_discharge", "Test Discharge",
                "Both gauntlets are held out and the switch is thrown: a bolt jumps along a line and through everyone who did not read the warning sign.",
                a("sparkwright_test_discharge", "Test Discharge", "A bolt jumps from the gauntlets along a line.", LINE, 100, 70)
                        .reach(12, 1.0).hurt(1.2, 5).shape("FX_LIGHTNING_ARC"));
        Row genius = unique("sparkwright_unlicensed_genius", "Unlicensed Genius",
                "It worked on paper. One toggle wakes five passives together: Rubber Soles (speed), Fourth Coffee (haste), Goggles Down (night vision), Grounding Wire (resistance) and Static Cling (foes close by are slowed). "
                        + "Six actives wait on the wheel: Twin Coils, Magnet Trick, Loose Screws, Short Circuit, Spring Boots and Overcharged Orb.",
                List.of(p("sparkwright_rubber_soles", "Rubber Soles", "Safety first, and they bounce: Speed.", SWIFTNESS, 0, 0),
                        p("sparkwright_fourth_coffee", "Fourth Coffee", "Their hands are faster than the plan: Haste.", QUICKHANDS, 0, 0),
                        p("sparkwright_goggles_down", "Goggles Down", "The blue glass sees in the dark: night vision.", NIGHT_SIGHT, 0, 0),
                        p("sparkwright_grounding_wire", "Grounding Wire", "Half of every blow runs into the floor: Resistance.", RESISTANCE, 0, 0),
                        p("sparkwright_static_cling", "Static Cling", "Everything sticks to everything: foes within four blocks are slowed.", AURA_SLOW, 0, 4)),
                List.of(a("sparkwright_twin_coils", "Twin Coils", "Two coil towers shoot up beside the spot they aim at, and lightning dances between them.", BURST, 150, 180)
                                .reach(12, 4).hurt(1.3, 6).shape("LIGHTNINGFX_ZONE"),
                        a("sparkwright_magnet_trick", "Magnet Trick", "A magnet as big as a door hums over the spot they aim at, and foes slide together under it.", PULL, 160, 260)
                                .reach(10, 4).hurt(0.8, 8).shove(0.8).shape("GRAVITY_WELL"),
                        a("sparkwright_loose_screws", "Loose Screws", "A handful of charged screws whirls off and finds up to four foes.", VOLLEY, 140, 155)
                                .reach(13, 0).hurt(0.8, 4).shape("SKILL_SCREW"),
                        a("sparkwright_short_circuit", "Short Circuit", "Glowing wires run out over the ground round them, meet, and the whole circuit blows its fuse.", NOVA, 130, 170)
                                .reach(4, 4).hurt(1.1, 6).foe(SLOW, 30, 0).shape("LIGHTNINGFX_BURST"),
                        a("sparkwright_spring_boots", "Spring Boots", "A coil spring lets go under their boots and throws them forward, straight through the foe.", DASH, 90, 140)
                                .reach(7, 1.3).hurt(0.8, 4).shove(0.5).shape("LIGHTNING_SPEAR"),
                        a("sparkwright_overcharged_orb", "Overcharged Orb", "The big one: the ball between the gauntlets is fed far too long, thrown, and takes the whole spot with it.", BURST, 320, 600)
                                .reach(12, 5).hurt(2.3, 8).shove(0.7).shape("LIGHTNING_GOD")));
        return kit("sparkwright", Rank.SR, 0xFFFF9A3C, "spark gauntlets", "workshop lightning", List.of(test, genius),
                "minecraft:redstone", "minecraft:copper_ingot", "minecraft:cookie", "minecraft:lightning_rod");
    }

    /** Mistwalker Ranger (archer): a wide straw hat, a cloak of rain and a crossbow. Fog, rain, reeds and a grey heron. */
    static Kit mistwalker() {
        Row bolt = extra("mistwalker_rain_bolt", "Rain-Soaked Bolt",
                "A bolt that has waited all day in the rain: it drags a long skin of water behind it and goes through everyone in its line.",
                a("mistwalker_rain_bolt", "Rain-Soaked Bolt", "A bolt in a skin of water hurts foes along a long line.", LINE, 110, 75)
                        .reach(18, 0.8).hurt(1.5, 3).shape("WATER_JAVELIN"));
        Row fog = unique("mistwalker_where_the_fog_goes", "Where the Fog Goes",
                "Nobody sees them arrive. One toggle wakes five passives together: Off the Brim (resistance), Quiet Sandals (speed), Fog Eyes (night vision), Damp Chill (foes close by are slowed) and Long Patience (strength). "
                        + "Six actives wait on the wheel: Fog Bank, Curtain of Rain, Reed Step, Three Drops, Heron Strike and Fogline Shot.",
                List.of(p("mistwalker_off_the_brim", "Off the Brim", "Rain and blows run off the wide hat: Resistance.", RESISTANCE, 0, 0),
                        p("mistwalker_quiet_sandals", "Quiet Sandals", "Wet grass keeps their secret: Speed.", SWIFTNESS, 0, 0),
                        p("mistwalker_fog_eyes", "Fog Eyes", "Grey is a colour like any other to them: night vision.", NIGHT_SIGHT, 0, 0),
                        p("mistwalker_damp_chill", "Damp Chill", "Foes within six blocks are cold to the bone and slow.", AURA_SLOW, 0, 6),
                        p("mistwalker_long_patience", "Long Patience", "One shot, well waited for: Strength.", MIGHT, 0, 0)),
                List.of(a("mistwalker_fog_bank", "Fog Bank", "A bank of fog rolls over the spot they aim at, and the foes in it see nothing.", CONTROL, 140, 310)
                                .reach(12, 5.5).hurt(0.5, 8).foe(BLIND, 60, 0).shape("MIST_MAGIC"),
                        a("mistwalker_curtain_of_rain", "Curtain of Rain", "Rain falls round them alone. Behind the curtain they are quick and hard to follow: Speed II.", BUFF, 130, 400)
                                .reach(0, 0).own(SPEED, 120, 1).shape("WATER_DRESS"),
                        a("mistwalker_reed_step", "Reed Step", "They run over water that is not there: rings spread under each step and reeds shoot up to cut the foe.", DASH, 90, 165)
                                .reach(8, 1.4).hurt(0.8, 4).shape("WATERFX_CAST"),
                        a("mistwalker_three_drops", "Three Drops", "Three heavy drops hang in the air, stretch into bolts and fly at up to three foes.", VOLLEY, 150, 170)
                                .reach(16, 0).hurt(1.0, 3).shape("WAVE_PEARL"),
                        a("mistwalker_heron_strike", "Heron Strike", "A grey heron of mist stands over the spot they aim at, waits, and stabs down once.", BURST, 160, 210)
                                .reach(13, 3).hurt(1.4, 5).shape("WATERFX_BURST"),
                        a("mistwalker_fogline_shot", "Fogline Shot", "The big one: the fog lies down in one long line, and the bolt goes through all of it at once.", LINE, 300, 560)
                                .reach(24, 1.6).hurt(2.4, 8).shape("MERCURY_SPEAR")));
        return kit("mistwalker", Rank.SR, 0xFF9FB9CF, "flat crossbow", "fog and rain", List.of(bolt, fog),
                "minecraft:cooked_cod", "minecraft:sugar_cane", "minecraft:lily_pad", "minecraft:mushroom_stew");
    }
}

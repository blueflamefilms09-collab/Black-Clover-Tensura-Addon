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
 * The double-S (SSR) kits: 2 extras + 1 unique each. Based on docs/owner/art/npc_designs/<id>/design.md, the card art and docs/owner/card_prompts.md (original characters: no wiki source, rule 10 has nothing to look up).
 */
final class KitRowsSsr {
    private KitRowsSsr() {}

    /** Cinder Sage (mage): an old sage in charcoal robes with glowing ember hems, a gnarled black staff topped with a floating ember, ash drifting off the sleeves, a burnt ruined library. Fire and ash, patient and tired. */
    static Kit cinderSage() {
        Row ward = extra("smoulder_ward", "Smoulder Ward",
                "He draws a circle of embers round his feet: a cushion of absorption hearts and fire resistance for him and whoever stands beside him, and foes pressed against the ring are singed and shoved back.",
                a("smoulder_ward", "Smoulder Ward", "A ring of embers: absorption hearts and fire resistance, foes beside him are pushed off.", GUARD, 140, 450)
                        .reach(3.5, 3.5).hurt(0, 1).own(FIRE_RES, 200, 0).shove(0.6).shape("FIRE_BURST"));
        Row hearth = extra("hearth_keeper", "Hearth Keeper",
                "A sage tends a fire for everyone near it: allies within six blocks of him slowly regenerate while this is on.",
                p("hearth_keeper", "Hearth Keeper", "Allies within six blocks of him slowly regenerate.", AURA_ALLY_REGEN, 0, 6));
        Row wisdom = unique("kindled_wisdom", "Kindled Wisdom",
                "Centuries of fire, remembered. One toggle wakes five passives together: Everburning Hearth (regeneration), Cloak of Cinders (fire resistance), Scorching Presence (foes close to him burn), Ember Sight (night vision) and Withering Ash (foes near him weaken). "
                        + "Six actives wait on the wheel: Ember Bolt, Falling Sparks, Ash Storm, Burning Pages, Rekindle and Pyre of the Last Library.",
                List.of(p("everburning_hearth", "Everburning Hearth", "A fire in his chest that never quite goes out: slow regeneration.", REGENERATE, 0, 0),
                        p("cloak_of_cinders", "Cloak of Cinders", "The glowing hems of his robes drink flame: Fire Resistance.", FIREPROOF, 0, 0),
                        p("scorching_presence", "Scorching Presence", "Heat rolls off him: foes within four blocks catch fire.", AURA_BURN, 0, 4),
                        p("ember_sight", "Ember Sight", "He reads the dark by the glow of his staff: night vision.", NIGHT_SIGHT, 0, 0),
                        p("withering_ash", "Withering Ash", "Ash drifts off his sleeves and saps the strength of foes within six blocks.", AURA_WEAK, 0, 6)),
                List.of(a("ember_bolt", "Ember Bolt", "The ember on his staff flies in a line, burning everything it crosses.", LINE, 90, 40)
                                .reach(16, 1.0).hurt(1.2, 3).foe(BURN, 80, 0).shape("FLAME_TRAIL"),
                        a("falling_sparks", "Falling Sparks", "Sparks rain on the spot he points at, burning foes in a small circle.", BURST, 150, 120)
                                .reach(14, 4).hurt(1.5, 8).foe(BURN, 100, 0).shove(0.2).shape("FX_FIRE_ERUPTION"),
                        a("ash_storm", "Ash Storm", "A whirl of ash blinds the foes round the spot he points at and scours them.", CONTROL, 180, 300)
                                .reach(12, 6).hurt(0.5, 8).foe(BLIND, 60, 0).shape("ASH_FORMATION"),
                        a("burning_pages", "Burning Pages", "Pages of the ruined library fly at up to four foes in sight, each setting its mark alight.", VOLLEY, 170, 200)
                                .reach(18, 0).hurt(0.9, 4).foe(BURN, 60, 0).shape("FLAME_TRAIL"),
                        a("rekindle", "Rekindle", "He fans the embers of his allies: a share of their health returns and a little warmth lingers.", HEAL, 220, 500)
                                .reach(0, 6).heal(15).own(REGEN, 80, 0).shape("FIRE_PILLAR"),
                        a("pyre_of_the_last_library", "Pyre of the Last Library", "The great fire: the whole library burns down on the spot he points at, searing every foe in a wide circle.", BURST, 360, 700)
                                .reach(12, 7).hurt(2.6, 8).foe(BURN, 160, 0).shove(0.5).shape("FIRE_WILD")));
        return kit("cinder_sage", Rank.SSR, 0xFFFF7A2A, "gnarled black staff topped with a floating ember", "fire and ash", List.of(ward, hearth, wisdom),
                "minecraft:blaze_powder", "minecraft:coal", "minecraft:honey_bottle", "minecraft:written_book");
    }

    /** Gale Lancer (warrior): a lean, fast spear-fighter with windswept green-silver hair, a light cavalry coat with a flowing scarf, wind-feather pauldrons, a long spear wrapped in swirling air, leaf-shaped wind blades. Jade green, white, pale gold. */
    static Kit galeLancer() {
        Row thrust = extra("gust_thrust", "Gust Thrust",
                "A single perfect lunge of the air-wrapped spear: a narrow gale punches along a line, hurting everything in it and throwing it back.",
                a("gust_thrust", "Gust Thrust", "A lunge that sends a narrow gale down a line, hurting and throwing foes back.", LINE, 100, 60)
                        .reach(9, 1.2).hurt(1.4, 4).shove(0.9).shape("WIND_GALE"));
        Row coat = extra("featherfall_coat", "Featherfall Coat",
                "The wind-feather pauldrons and the scarf catch the air: while this is on he floats down gently from any height.",
                p("featherfall_coat", "Featherfall Coat", "Wind feathers catch the air: Slow Falling.", FEATHER, 0, 0));
        Row lance = unique("zephyr_lance", "Zephyr Lance",
                "The wind rides with him. One toggle wakes five passives together: Slipstream (speed), Leaf-Light Stride (higher jumps), Windwrap Grip (strength), Gale Eyes (foes within sixteen blocks glow) and Cutting Draft (foes close to him are slowed). "
                        + "Six actives wait on the wheel: Cavalry Charge, Leaf Blade Rain, Gale Spiral, Cyclone Ring, Wind's Blessing and Tempest Impale.",
                List.of(p("slipstream", "Slipstream", "He rides the current ahead of him: Speed II.", SWIFTNESS, 1, 0),
                        p("leaf_light_stride", "Leaf-Light Stride", "Every step is a hop: Jump Boost.", LEAPING, 2, 0),
                        p("windwrap_grip", "Windwrap Grip", "The air coiled round the spear adds weight to every blow: Strength.", MIGHT, 0, 0),
                        p("gale_eyes", "Gale Eyes", "He reads the wind for prey: foes within sixteen blocks glow.", AURA_GLOW, 0, 16),
                        p("cutting_draft", "Cutting Draft", "A bitter draft follows him and slows foes within five blocks.", AURA_SLOW, 0, 5)),
                List.of(a("cavalry_charge", "Cavalry Charge", "A leaping charge along his look that tramples every foe in the path and sends it flying.", DASH, 110, 120)
                                .reach(12, 1.6).hurt(1.3, 6).shove(1.0).own(SLOW_FALL, 80, 0).shape("FX_WIND_GUST"),
                        a("leaf_blade_rain", "Leaf Blade Rain", "Leaf-shaped wind blades fly at up to four foes in sight and slow them.", VOLLEY, 150, 160)
                                .reach(16, 0).hurt(0.9, 4).foe(SLOW, 30, 0).shape("WIND_SLASH"),
                        a("gale_spiral", "Gale Spiral", "The spear spins a huge crescent of wind that carves a wide lane ahead of him.", LINE, 170, 200)
                                .reach(14, 1.6).hurt(1.7, 6).shove(0.5).shape("WIND_EMPEROR"),
                        a("cyclone_ring", "Cyclone Ring", "He spins the spear overhead: a ring of wind lifts foes off the ground and flings them outward.", NOVA, 160, 220)
                                .reach(5, 5).hurt(1.2, 8).foe(LEVITATE, 20, 0).shove(1.2).shape("WIND_TORNADO"),
                        a("winds_blessing", "Wind's Blessing", "He calls the tailwind for himself and the allies near him: Speed II for ten seconds.", BUFF, 140, 500)
                                .reach(0, 6).own(SPEED, 200, 1).shape("WIND_ZEPHYR"),
                        a("tempest_impale", "Tempest Impale", "The big one: he hurls the spear into the sky and a storm comes down on the spot he points at, lifting and crushing foes.", BURST, 340, 650)
                                .reach(13, 4.5).hurt(2.5, 8).foe(LEVITATE, 40, 0).shove(0.8).shape("WIND_GALE")));
        return kit("gale_lancer", Rank.SSR, 0xFF4FD08A, "air-wrapped spear", "wind", List.of(thrust, coat, lance),
                "minecraft:feather", "minecraft:sweet_berries", "minecraft:honeycomb", "minecraft:phantom_membrane");
    }

    /** Aurora Maid (healer): a gentle maid in a white-and-teal dress, a flowing aurora ribbon from her hands, long hair shifting blue to pink, a small glowing lantern and a silver tray with a healing draught, a night sky of aurora curtains over a manor garden. */
    static Kit auroraMaid() {
        Row tray = extra("silver_tray_draught", "Silver Tray Draught",
                "She offers the draught on her silver tray: a large share of health returns to her and the allies near her, with a long gentle Regeneration after it.",
                a("silver_tray_draught", "Silver Tray Draught", "A big heal for her and nearby allies, with Regeneration II after it.", HEAL, 200, 420)
                        .reach(0, 6).heal(30).own(REGEN, 100, 1).shape("LIGHT_FLARE"));
        Row lantern = extra("lanterns_glow", "Lantern's Glow",
                "Her little lantern shows what hides in the dark: foes within twelve blocks glow, so no ambush ever surprises the manor.",
                p("lanterns_glow", "Lantern's Glow", "Foes within twelve blocks glow, even through walls.", AURA_GLOW, 0, 12));
        Row service = unique("aurora_hospitality", "Aurora Hospitality",
                "A maid's service, with the aurora's gift. One toggle wakes five passives together: Pastel Grace (strong regeneration), Silken Ribbon Ward (absorption plates), Manor Hospitality (allies within ten blocks regenerate), Nightlight Calm (night vision) and Lullaby Drift (foes close to her slow down). "
                        + "Six actives wait on the wheel: Healing Draught, Ribbon Lash, Aurora Curtain, Lantern Flash, Cleansing Tea and Aurora Borealis Blessing.",
                List.of(p("pastel_grace", "Pastel Grace", "Her colours soften every wound: Regeneration II.", REGENERATE, 1, 0),
                        p("silken_ribbon_ward", "Silken Ribbon Ward", "Aurora ribbons wrap her and re-form as absorption hearts every few seconds.", PLATING, 1, 0),
                        p("manor_hospitality", "Manor Hospitality", "Everyone under her roof is looked after: allies within ten blocks regenerate.", AURA_ALLY_REGEN, 0, 10),
                        p("nightlight_calm", "Nightlight Calm", "She walks the manor garden at night without a stumble: night vision.", NIGHT_SIGHT, 0, 0),
                        p("lullaby_drift", "Lullaby Drift", "A soft hum drifts from her: foes within six blocks grow sleepy and slow.", AURA_SLOW, 0, 6)),
                List.of(a("healing_draught", "Healing Draught", "A quick draught for her and the allies near her: a share of their health returns.", HEAL, 140, 200)
                                .reach(0, 6).heal(18).own(REGEN, 40, 0).shape("WATER_RING"),
                        a("ribbon_lash", "Ribbon Lash", "An aurora ribbon whips out along a line and ties foes up in slowness.", LINE, 90, 60)
                                .reach(12, 1.0).hurt(0.9, 4).foe(SLOW, 40, 1).shape("THREAD_STRINGS"),
                        a("aurora_curtain", "Aurora Curtain", "A curtain of aurora falls round her: a thick shell of absorption and Resistance for her and her owner.", GUARD, 180, 450)
                                .reach(4, 4).own(RESIST, 100, 0).shove(0.5).shape("DREAM_DOME"),
                        a("lantern_flash", "Lantern Flash", "The lantern flares: every foe round her is dazzled and singed by the light.", CONTROL, 130, 240)
                                .reach(0, 7).hurt(0.4, 8).foe(BLIND, 50, 0).own(REGEN, 40, 0).shape("LIGHT_FLARE"),
                        a("cleansing_tea", "Cleansing Tea", "A cup of tea for everyone near her: Regeneration II for eight seconds.", BUFF, 150, 400)
                                .reach(0, 8).own(REGEN, 160, 1).shape("ELF_CIRCLE"),
                        a("aurora_borealis_blessing", "Aurora Borealis Blessing", "The whole sky answers: a vast share of health returns to everyone within ten blocks and a long Resistance settles on her.", HEAL, 380, 800)
                                .reach(0, 10).heal(40).own(RESIST, 200, 0).shape("DREAM_TRANSITION")));
        return kit("aurora_maid", Rank.SSR, 0xFF4FD6C8, "silver tray, lantern and aurora ribbon", "aurora light and healing", List.of(tray, lantern, service),
                "minecraft:honey_bottle", "minecraft:sweet_berries", "minecraft:cake", "minecraft:glow_berries");
    }
}

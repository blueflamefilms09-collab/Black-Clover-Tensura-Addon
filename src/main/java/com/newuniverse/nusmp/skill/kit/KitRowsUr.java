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
 * The ultra-rare (UR) kits (lane KIT-B): 3 extras + 1 unique + 1 ultimate each. The full design (names, VFX identity, icon brief, the passives the framework cannot express yet) is in
 * docs/gacha/kits/<card>.md; the card art and lore come from docs/owner/art/npc_designs/<id>/design.md and docs/owner/card_prompts.md (original characters: no wiki source, rule 10 had nothing to look up).
 * The framework has a fixed list of passive kinds, so the design's special passives (Ashen Rebirth, Unbroken Vigil, Rime Counter ...) are carried by the nearest kind and named in docs/owner/handoff/kit-b.md.
 * The Time Magic VFX are not used (rule 3); every shape is a stock VfxShape recoloured to the card.
 */
final class KitRowsUr {
    private KitRowsUr() {}

    /** Dawnbreaker Knight (warrior): white-and-gold plate, sunrise cape, three-tier wings, sun-disc halo, the Dawnlight greatsword. Sun and holy light. */
    static Kit dawnbreaker() {
        Row cleave = extra("dawn_daybreak_cleave", "Daybreak Cleave",
                "The Dawnlight greatsword swings and a wide crescent of white-gold sunlight leaves the blade, cutting down a long line of foes.",
                a("dawn_daybreak_cleave", "Daybreak Cleave", "A crescent of sunlight cuts a long line of foes.", LINE, 120, 160)
                        .reach(10, 2.2).hurt(1.6, 6).shape("LIGHT_BLADE"));
        Row aegis = extra("dawn_aegis_of_morning", "Aegis of Morning",
                "Four feather plates of light orbit the knight and soak up blows; foes pressed against them are dazzled and shoved back.",
                a("dawn_aegis_of_morning", "Aegis of Morning", "Orbiting feather plates: absorption hearts, foes beside him are dazzled and pushed off.", GUARD, 180, 400)
                        .reach(5, 5).hurt(0, 1).foe(BLIND, 40, 0).shove(0.7).shape("DIVINE_HALO"));
        Row wing = extra("dawn_wingbeat_charge", "Wingbeat Charge",
                "One beat of the wings and the knight is across the field, shoulder first, leaving a trail of loose feathers.",
                a("dawn_wingbeat_charge", "Wingbeat Charge", "A dash on the wings that hits every foe on the path.", DASH, 100, 240)
                        .reach(9, 1.6).hurt(1.2, 5).shove(0.5).shape("WING_FX1"));
        Row oath = unique("dawn_oath_of_first_light", "Oath of the First Light",
                "A knight's oath sworn at sunrise. One toggle wakes eight passives together: Radiant Plate, Sunblood, Banner of Dawn, Holy Edge, Feathered Fall, Unbroken Vigil, Dawn Sense and Sunforged. "
                        + "Seven actives wait on the wheel: Sunlance Volley, Radiant Smite, Solar Flare, Rally of Dawn, Lightbringer's Verdict, Morning Star Dive and the domain Eternal Daybreak.",
                List.of(p("dawn_radiant_plate", "Radiant Plate", "White-gold plate that turns blows aside: absorption hearts that grow back.", PLATING, 1, 0),
                        p("dawn_sunblood", "Sunblood", "The sun mends him: Regeneration.", REGENERATE, 0, 0),
                        p("dawn_banner_of_dawn", "Banner of Dawn", "Allies within eight blocks of him slowly regenerate.", AURA_ALLY_REGEN, 0, 8),
                        p("dawn_holy_edge", "Holy Edge", "His strikes carry the weight of the sun: Strength.", MIGHT, 0, 0),
                        p("dawn_feathered_fall", "Feathered Fall", "The wings catch him: slow falling.", FEATHER, 0, 0),
                        p("dawn_unbroken_vigil", "Unbroken Vigil", "He does not fall easily: Resistance.", RESISTANCE, 1, 0),
                        p("dawn_dawn_sense", "Dawn Sense", "Foes within sixteen blocks stand out in the golden light.", AURA_GLOW, 0, 16),
                        p("dawn_sunforged", "Sunforged", "Sun-forged plate laughs at fire: fire resistance.", FIREPROOF, 0, 0)),
                List.of(a("dawn_sunlance_volley", "Sunlance Volley", "Three lances of light leave the halo and each finds a foe in sight.", VOLLEY, 130, 200)
                                .reach(24, 0).hurt(1.0, 3).shape("HERO_SPEAR"),
                        a("dawn_radiant_smite", "Radiant Smite", "A pillar of sunlight falls on the spot he aims at and throws foes into the air.", BURST, 200, 360)
                                .reach(18, 3.5).hurt(2.5, 8).shove(0.6).shape("DIVINE_PILLAR"),
                        a("dawn_solar_flare", "Solar Flare", "The halo flashes white: foes around him are blinded and driven back.", NOVA, 160, 500)
                                .reach(0, 10).hurt(0.8, 8).foe(BLIND, 60, 0).shove(0.9).shape("LIGHT_FLARE"),
                        a("dawn_rally_of_dawn", "Rally of Dawn", "A golden banner of light: he and every ally near him gain Strength.", BUFF, 240, 800)
                                .reach(0, 12).own(STRENGTH, 200, 0).shape("DIVINE_SIGIL"),
                        a("dawn_lightbringers_verdict", "Lightbringer's Verdict", "A single heavy strike of light that marks its target: it glows and is easy to find.", LINE, 110, 300)
                                .reach(20, 0.6).hurt(2.0, 1).foe(GLOW, 160, 0).shape("DIVINE_RAY"),
                        a("dawn_morning_star_dive", "Morning Star Dive", "He takes off on the wings and crashes down like a falling star.", DASH, 230, 440)
                                .reach(14, 2.6).hurt(2.2, 8).shove(0.8).shape("FX_SPIRIT_NOVA"),
                        a("dawn_eternal_daybreak", "Eternal Daybreak", "The domain: a sunrise bubble round him. Allies gain Strength, foes inside are slowed and scorched by every pulse.", CONTROL, 400, 1800)
                                .reach(0, 12).hurt(0.5, 8).foe(SLOW, 300, 1).own(STRENGTH, 300, 1).shape("DIVINE_PILLAR")));
        Row judgement = ultimate("dawn_dawnlight_judgement", "Dawnlight Judgement",
                "The sun itself answers the knight. One toggle wakes two passives: Dawnlight Armour and Sunborne Heart. Three actives wait on the wheel: Judgement Beam, Sunrise Reckoning and Solar Crown.",
                List.of(p("dawn_dawnlight_armour", "Dawnlight Armour", "The light hardens into a second skin: many absorption hearts that grow back.", PLATING, 2, 0),
                        p("dawn_sunborne_heart", "Sunborne Heart", "A heart that burns like dawn: Regeneration II.", REGENERATE, 1, 0)),
                List.of(a("dawn_judgement_beam", "Judgement Beam", "The greatsword raised, a beam of sunrise falls along a wide lane and burns everything in it.", LINE, 900, 4800)
                                .reach(24, 3.5).hurt(4.5, 8).shove(0.8).foe(BLIND, 60, 0).shape("DIVINE_RAY"),
                        a("dawn_sunrise_reckoning", "Sunrise Reckoning", "A ring of rising sun bursts out from him and throws every foe back.", NOVA, 700, 3600)
                                .reach(0, 11).hurt(3.4, 8).shove(1.4).shape("FX_SPIRIT_CATACLYSM"),
                        a("dawn_solar_crown", "Solar Crown", "A crown of sunlight settles on him and his allies: Strength and Resistance for a long moment.", BUFF, 600, 3000)
                                .reach(0, 12).own(RESIST, 300, 1).shape("DIVINE_HALO")));
        return kit("dawnbreaker", Rank.UR, 0xF0BE46, "Dawnlight greatsword", "sun", List.of(cleave, aegis, wing, oath, judgement),
                "minecraft:honey_bottle", "minecraft:golden_carrot", "minecraft:gold_ingot", "minecraft:sunflower");
    }

    /** Archmage of Embers (mage): crimson-and-black robe, crown of flame, hair that flows upward, a phoenix of fire. Fire and rebirth. */
    static Kit emberArchmage() {
        Row dart = extra("ember_phoenix_dart", "Phoenix Dart",
                "A small firebird leaves her hand with a long tail of sparks, homes onto two foes and sets them alight.",
                a("ember_phoenix_dart", "Phoenix Dart", "A homing firebird that hits two foes and ignites them.", VOLLEY, 100, 120)
                        .reach(24, 0).hurt(1.4, 2).foe(BURN, 80, 0).shape("FIRE_SPEAR"));
        Row ward = extra("ember_cinder_ward", "Cinder Ward",
                "A ring of embers orbits her: absorption hearts and fire resistance, and anything that closes in is singed and shoved off.",
                a("ember_cinder_ward", "Cinder Ward", "A ring of embers: absorption hearts and fire resistance, foes beside her are pushed off.", GUARD, 170, 360)
                        .reach(3, 3).hurt(0, 1).own(FIRE_RES, 240, 0).shove(0.5).shape("FIRE_BURST"));
        Row crown = extra("ember_crown_flare", "Crown Flare",
                "Her crown of floating flame bursts outward in a ring that ignites and shoves back everything around her.",
                a("ember_crown_flare", "Crown Flare", "The flame crown bursts: foes around her are ignited and driven back.", NOVA, 140, 280)
                        .reach(0, 6).hurt(1.2, 8).foe(BURN, 80, 0).shove(0.8).shape("FLAME_EXPLOSION"));
        Row covenant = unique("ember_phoenix_covenant", "Phoenix Covenant",
                "A pact with the phoenix. One toggle wakes eight passives together: Ashen Rebirth, Flame Immunity, Ember Aura, Fire Feeds, Molten Mind, Cinder Trail, Heat Haze and Searing Gaze. "
                        + "Seven actives wait on the wheel: Pyre Lance, Meteor Rain, Phoenix Dive, Flame Wall, Phoenix Tears, Inferno Chain and the domain Caldera Throne.",
                List.of(p("ember_ashen_rebirth", "Ashen Rebirth", "She rises from her own ashes: Regeneration.", REGENERATE, 1, 0),
                        p("ember_flame_immunity", "Flame Immunity", "Fire and lava cannot hurt her: fire resistance.", FIREPROOF, 0, 0),
                        p("ember_ember_aura", "Ember Aura", "Foes within four blocks of her smoulder and burn.", AURA_BURN, 0, 4),
                        p("ember_fire_feeds", "Fire Feeds", "Flame strengthens her: Resistance.", RESISTANCE, 0, 0),
                        p("ember_molten_mind", "Molten Mind", "A mind like a forge: she works faster (Haste).", QUICKHANDS, 0, 0),
                        p("ember_cinder_trail", "Cinder Trail", "She moves like a spark in the wind: Speed.", SWIFTNESS, 0, 0),
                        p("ember_heat_haze", "Heat Haze", "The shimmering air turns blows aside: absorption hearts that grow back.", PLATING, 0, 0),
                        p("ember_searing_gaze", "Searing Gaze", "Her gold eyes mark every foe within sixteen blocks.", AURA_GLOW, 0, 16)),
                List.of(a("ember_pyre_lance", "Pyre Lance", "A beam of white-hot fire along a long line that ignites what it touches.", LINE, 220, 200)
                                .reach(20, 0.9).hurt(2.0, 4).foe(BURN, 100, 0).shape("FIRE_SPIRAL"),
                        a("ember_meteor_rain", "Meteor Rain", "Meteors fall over the spot she aims at.", BURST, 320, 500)
                                .reach(22, 8).hurt(1.5, 8).shove(0.4).shape("DEMON_METEOR"),
                        a("ember_phoenix_dive", "Phoenix Dive", "The phoenix streaks to the target and detonates.", DASH, 360, 400)
                                .reach(20, 4).hurt(3.0, 8).foe(BURN, 100, 0).shape("FIRE_LION"),
                        a("ember_flame_wall", "Flame Wall", "A wall of fire rises on the spot she aims at and burns whoever stands in it.", CONTROL, 240, 360)
                                .reach(14, 5).hurt(0.6, 8).foe(BURN, 120, 0).shape("FIRE_PILLAR"),
                        a("ember_phoenix_tears", "Phoenix Tears", "Golden tears fall on her allies and close their wounds.", HEAL, 300, 700)
                                .reach(0, 8).heal(30).shape("FX_SPIRIT_AURA"),
                        a("ember_inferno_chain", "Inferno Chain", "A curling arc of fire jumps from foe to foe.", VOLLEY, 200, 240)
                                .reach(16, 0).hurt(1.3, 4).shape("FLAME_TRAIL"),
                        a("ember_caldera_throne", "Caldera Throne", "The domain: a lava-lit crater floor round her. Allies are fire-proof, foes inside burn with every pulse.", CONTROL, 400, 2000)
                                .reach(0, 12).hurt(0.8, 8).foe(BURN, 300, 0).own(FIRE_RES, 300, 0).shape("FX_FIRE_ERUPTION")));
        Row rise = ultimate("ember_rise_of_the_great_phoenix", "Rise of the Great Phoenix",
                "The phoenix grows to the size of a house. One toggle wakes two passives: Great Phoenix Heart and Plume of Embers. Three actives wait on the wheel: Great Phoenix Dive, Phoenix Nova and Rebirth Flame.",
                List.of(p("ember_great_phoenix_heart", "Great Phoenix Heart", "The bird's heart beats in her: Regeneration II.", REGENERATE, 2, 0),
                        p("ember_plume_of_embers", "Plume of Embers", "Burning plumes drift off her: foes within six blocks burn.", AURA_BURN, 0, 6)),
                List.of(a("ember_great_phoenix_dive", "Great Phoenix Dive", "The great phoenix dives along a wide lane and bursts into a fire dome at the end.", LINE, 1000, 5200)
                                .reach(24, 4).hurt(5.0, 8).foe(BURN, 160, 1).shove(0.9).shape("FIRE_WILD"),
                        a("ember_phoenix_nova", "Phoenix Nova", "A ring of white-gold fire bursts out of her and scorches everything around.", NOVA, 800, 3800)
                                .reach(0, 12).hurt(3.5, 8).foe(BURN, 140, 0).shove(1.2).shape("FX_SPIRIT_CATACLYSM"),
                        a("ember_rebirth_flame", "Rebirth Flame", "A warm phoenix flame heals her and every ally near her by a great share of their health.", HEAL, 650, 3400)
                                .reach(0, 10).heal(45).shape("FIRE_BURST")));
        return kit("ember_archmage", Rank.UR, 0xE0301E, "phoenix and crown of flame", "fire", List.of(dart, ward, crown, covenant, rise),
                "minecraft:blaze_powder", "minecraft:magma_cream", "minecraft:fire_charge", "minecraft:cooked_porkchop");
    }

    /** Winterfang (warrior): a humanoid white wolf with a long mane, a fluffy tail and two curved ice-fang blades. Frost and the hunt. */
    static Kit winterfang() {
        Row rend = extra("winter_fang_rend", "Fang Rend",
                "Both fang blades cross in an X in front of her: foes in the cone are cut and slowed by frostbite.",
                a("winter_fang_rend", "Fang Rend", "Two ice crescents cross in a cone and chill what they cut.", CONE, 90, 140)
                        .reach(8, 3).hurt(1.5, 6).foe(SLOW, 80, 0).shape("SLASH_BLADES"));
        Row leap = extra("winter_hoarfrost_leap", "Hoarfrost Leap",
                "A great leap over the field; where she lands the ground freezes and foes around her are slowed.",
                a("winter_hoarfrost_leap", "Hoarfrost Leap", "A leap that lands in a frozen ring.", DASH, 110, 240)
                        .reach(8, 4).hurt(1.1, 6).foe(SLOW, 60, 1).shape("ICE_FX1"));
        Row howl = extra("winter_howl_of_the_white", "Howl of the White",
                "Head back, she howls a cone of freezing breath that throws foes back and numbs them.",
                a("winter_howl_of_the_white", "Howl of the White", "A howl cone: foes are shoved back and numbed.", CONE, 150, 320)
                        .reach(9, 4).hurt(0.8, 8).foe(SLOW, 80, 0).shove(1.2).shape("SNOW_FX1"));
        Row alpha = unique("winter_pack_alpha", "Pack Alpha of the Eternal Winter",
                "The alpha of a winter pack. One toggle wakes eight passives together: Frost Pelt, Hunter's Nose, Snow Stride, Pack Bond, Frostbite Fangs, Bloodscent, Whiteout Veil and Rime Counter. "
                        + "Seven actives wait on the wheel: Glacier Fang Slash, Frost Barrage, Blizzard Circle, Pounce Rend, Ice Prison, Pack Call and the domain White Hunt.",
                List.of(p("winter_frost_pelt", "Frost Pelt", "A thick white pelt: Resistance, and the cold never bites.", RESISTANCE, 0, 0),
                        p("winter_hunters_nose", "Hunter's Nose", "She smells every foe within sixteen blocks: they stand out.", AURA_GLOW, 0, 16),
                        p("winter_snow_stride", "Snow Stride", "Light feet on snow and ice: Speed II.", SWIFTNESS, 1, 0),
                        p("winter_pack_bond", "Pack Bond", "Allies within twelve blocks of her heal slowly.", AURA_ALLY_REGEN, 0, 12),
                        p("winter_frostbite_fangs", "Frostbite Fangs", "Fangs that bite deeper: Strength.", MIGHT, 0, 0),
                        p("winter_bloodscent", "Bloodscent", "She strikes faster once the prey is hurt: Haste.", QUICKHANDS, 0, 0),
                        p("winter_whiteout_veil", "Whiteout Veil", "She vanishes into the blizzard: night vision in the snow and dark.", NIGHT_SIGHT, 0, 0),
                        p("winter_rime_counter", "Rime Counter", "A rim of frost round her: foes within five blocks are slowed.", AURA_SLOW, 0, 5)),
                List.of(a("winter_glacier_fang_slash", "Glacier Fang Slash", "A dash-slash in a streak of ice that cuts every foe on the path.", DASH, 130, 180)
                                .reach(10, 1.6).hurt(1.8, 5).foe(SLOW, 40, 0).shape("SLASH_WAVE"),
                        a("winter_frost_barrage", "Frost Barrage", "Six ice shards peel off her mane and each homes onto a foe in sight.", VOLLEY, 170, 200)
                                .reach(22, 0).hurt(0.7, 6).foe(SLOW, 40, 0).shape("ICE_WEDGE_FX1"),
                        a("winter_blizzard_circle", "Blizzard Circle", "A whiteout circle: foes inside are slowed hard and battered by the snow.", CONTROL, 230, 400)
                                .reach(12, 7).hurt(0.5, 8).foe(SLOW, 120, 2).shape("SNOW_FX2"),
                        a("winter_pounce_rend", "Pounce Rend", "A pounce on one foe: three hits of claws and blades from three sides.", LINE, 190, 280)
                                .reach(10, 1.2).hurt(2.4, 1).shape("DEMON_ICE_FX1"),
                        a("winter_ice_prison", "Ice Prison", "A crystal closes round one foe and freezes it in place; it cracks when she breaks it.", CONTROL, 220, 440)
                                .reach(16, 1.5).hurt(1.5, 1).foe(SLOW, 60, 4).shape("ICE_FX2"),
                        a("winter_pack_call", "Pack Call", "A call to the pack: she and her allies near her run faster.", BUFF, 280, 700)
                                .reach(0, 8).own(SPEED, 240, 1).shape("SNOW_FX3"),
                        a("winter_white_hunt", "White Hunt", "The domain: a snowstorm round her. Foes inside are slowed and marked, she runs like the wind.", CONTROL, 400, 1900)
                                .reach(0, 12).hurt(0.4, 8).foe(SLOW, 300, 1).own(SPEED, 300, 2).shape("ICE_FX3")));
        Row maw = ultimate("winter_fimbulwinter_maw", "Fimbulwinter Maw",
                "The winter that ends the world, in the shape of a wolf. One toggle wakes two passives: Fimbul Pelt and Maw's Hunger. Three actives wait on the wheel: Maw Bite, Eternal Frost and Winter's Judgement.",
                List.of(p("winter_fimbul_pelt", "Fimbul Pelt", "A pelt of eternal frost: many absorption hearts that grow back.", PLATING, 2, 0),
                        p("winter_maws_hunger", "Maw's Hunger", "The great wolf feeds her strength back: Regeneration II.", REGENERATE, 1, 0)),
                List.of(a("winter_maw_bite", "Maw Bite", "A giant spectral wolf head rises out of the snow at the target and bites down, freezing everything in it.", BURST, 950, 5000)
                                .reach(18, 8).hurt(4.5, 8).foe(SLOW, 100, 4).shove(0.5).shape("ICE_FX3"),
                        a("winter_eternal_frost", "Eternal Frost", "A ring of killing cold bursts out of her and numbs every foe around.", NOVA, 750, 3600)
                                .reach(0, 12).hurt(3.0, 8).foe(WEAK, 160, 1).shove(1.0).shape("SNOW_FX3"),
                        a("winter_winters_judgement", "Winter's Judgement", "A wide lane of blue-white ice breaks across the field in front of her.", LINE, 800, 4200)
                                .reach(24, 3).hurt(4.0, 8).foe(SLOW, 80, 2).shape("ICE_WEDGE_FX2")));
        return kit("winterfang", Rank.UR, 0x6EE0FF, "twin ice-fang blades", "frost", List.of(rend, leap, howl, alpha, maw),
                "minecraft:cooked_mutton", "minecraft:bone", "minecraft:blue_ice", "minecraft:snowball");
    }
}

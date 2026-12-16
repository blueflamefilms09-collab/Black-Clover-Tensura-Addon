package com.newuniverse.nusmp.skill.kit;

import com.newuniverse.nusmp.skill.kit.KitSpec.Kit;
import com.newuniverse.nusmp.skill.kit.KitSpec.Rank;
import com.newuniverse.nusmp.skill.kit.KitSpec.Row;

import java.util.List;

import static com.newuniverse.nusmp.skill.kit.KitCatalog.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.Arch.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.Eff.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.Kind.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.PKind.AURA_SLOW;
import static com.newuniverse.nusmp.skill.kit.KitSpec.PKind.REGENERATE;
import static com.newuniverse.nusmp.skill.kit.KitSpec.PKind.RESISTANCE;
import static com.newuniverse.nusmp.skill.kit.KitSpec.PKind.PLATING;
import static com.newuniverse.nusmp.skill.kit.KitSpec.PKind.MIGHT;

/**
 * The single-S (SR) kits: 1 extra + 1 unique each. The Wavecaller Adept keeps its hand-written set (TidecallerDominionSkill); these are the other SR cards. Based on docs/owner/art/npc_designs/<id>/design.md,
 * the card art and docs/owner/card_prompts.md (the characters are original, so there is no wiki source: rule 10 has nothing to look up).
 */
final class KitRowsSr {
    private KitRowsSr() {}

    /** Stonehide Brute (tank): canyon rock-plate arms, a carved monolith shield, a stone-knob club, rust-orange runes. Earth and stone, all about holding the line. */
    static Kit stonehide() {
        Row stance = extra("monolith_stance", "Monolith Stance",
                "He plants the carved monolith shield in the ground and braces behind it: a thick shell of absorption and a wave of Resistance, and anything pressed against him is shoved off. Mastery thickens the wall.",
                a("monolith_stance", "Monolith Stance", "Plants the monolith shield: absorption hearts, Resistance, and foes beside him are shoved back.", GUARD, 160, 500)
                        .reach(3.5, 3.5).own(RESIST, 120, 1).shove(0.8).shape("EARTH_RISE"));
        Row heart = unique("canyon_heart", "Canyon Heart",
                "The canyon's patience in one man. One toggle wakes five passives together: Rockhide (resistance), Canyon Grit (regeneration), Pebble Plating (absorption plates that re-form), Stone Knuckle (strength) and Tremor Presence (foes close to him are slowed). "
                        + "Six actives wait on the wheel: Club Quake, Boulder Toss, Shield Bash, Stonewall Bellow, Fault Line and Avalanche Fall.",
                List.of(p("rockhide", "Rockhide", "The rock plates on his arms and shoulders turn blows: Resistance while the toggle is on.", RESISTANCE, 1, 0),
                        p("canyon_grit", "Canyon Grit", "Slow, stubborn healing, like a canyon wall mending itself.", REGENERATE, 0, 0),
                        p("pebble_plating", "Pebble Plating", "Loose pebbles cling to him and re-form as absorption hearts every few seconds.", PLATING, 1, 0),
                        p("stone_knuckle", "Stone Knuckle", "A fist and a club that hit like falling stone: Strength.", MIGHT, 0, 0),
                        p("tremor_presence", "Tremor Presence", "The ground shudders round him: foes within five blocks are slowed.", AURA_SLOW, 0, 5)),
                List.of(a("club_quake", "Club Quake", "Brings the stone-knob club down: the ground bursts in a ring round him, hurting and slowing foes.", NOVA, 110, 80)
                                .reach(4, 4.5).hurt(1.0, 6).foe(SLOW, 50, 1).shove(0.5).shape("EARTH_CLAWS"),
                        a("boulder_toss", "Boulder Toss", "Heaves a boulder where he looks: it bursts into stone shards and knocks foes aside.", BURST, 140, 140)
                                .reach(14, 3.0).hurt(1.2, 6).shove(0.45).shape("STONE_SPIKES"),
                        a("shield_bash", "Shield Bash", "Charges behind the monolith: foes on the path are hurled and dazed.", DASH, 90, 160)
                                .reach(7, 1.6).hurt(1.0, 4).foe(SLOW, 30, 1).shove(1.0).shape("EARTH_RISE"),
                        a("stonewall_bellow", "Stonewall Bellow", "A roar that rattles every foe close by: they weaken and he stiffens like stone.", CONTROL, 150, 300)
                                .reach(0, 8).foe(WEAK, 100, 1).own(RESIST, 80, 0).shape("FX_SPIRIT_NOVA"),
                        a("fault_line", "Fault Line", "A crack races along the ground ahead of him and heaves up under foes in its path.", LINE, 130, 180)
                                .reach(12, 1.8).hurt(1.5, 6).shove(0.6).shape("EARTH_FISSURE"),
                        a("avalanche_fall", "Avalanche Fall", "The big one: a landslide of stone drops on the spot he points at, crushing and burying foes in slowness.", BURST, 320, 600)
                                .reach(12, 6.0).hurt(2.4, 8).foe(SLOW, 80, 2).shove(0.9).shape("EARTH_RAMPAGE")));
        return kit("stonehide", Rank.SR, 0xFFD9803A, "tower shield and stone club", "earth and stone", List.of(stance, heart),
                "minecraft:cooked_porkchop", "minecraft:iron_ingot", "minecraft:bread", "minecraft:honey_bottle");
    }
}

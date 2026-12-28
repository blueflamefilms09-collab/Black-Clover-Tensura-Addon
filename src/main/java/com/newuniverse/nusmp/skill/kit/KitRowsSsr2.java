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
 * The seven newer SSR kits, 2 extras + 1 unique each, with the big moves and ranges the owner approved (docs/owner/art/follower_rework/numbers_25.md). Original characters; every attack has a main shape no other follower has
 * (docs/owner/art/follower_rework/kits_ssr7.md).
 */
final class KitRowsSsr2 {
    private KitRowsSsr2() {}

    /** Emberwing Knight (warrior): wings of living flame feathers that burn down at the tips, a long thin blade of flowing fire. */
    static Kit emberwing() {
        Row wick = extra("emberwing_trimmed_wick", "Trimmed Wick",
                "They pinch the flame of the blade down to a thin blue edge, wait one breath, and let it all flare in a single wide cut.",
                a("emberwing_trimmed_wick", "Trimmed Wick", "The blade's flame shrinks to a blue edge, then flares in one wide cut that burns foes in front of them.", CONE, 130, 110)
                        .reach(6, 2.5).hurt(1.3, 6).foe(BURN, 80, 0).shape("SLASH_WAVE"));
        Row soft = extra("emberwing_soft_landing", "Soft Landing",
                "Burning wings still catch the air: while this is on they come down gently from any height.",
                p("emberwing_soft_landing", "Soft Landing", "Wings of flame feathers catch the air: Slow Falling.", FEATHER, 0, 0));
        Row wings = unique("emberwing_wings_that_burn_down", "Wings That Burn Down",
                "Every feather is a candle, and none of them is for saving. One toggle wakes five passives together: Short Fuse (strength), Updraft Boots (speed), Scorched Plate (fire resistance), Kindling Stare (foes close to them burn) and Pilot Light (regeneration). "
                        + "Six actives wait on the wheel: Feather Fuses, Ember Wake, Flint and Steel, Lantern of Wings, Thermal and Falling Embers.",
                List.of(p("emberwing_short_fuse", "Short Fuse", "It never takes much to set them off: Strength.", MIGHT, 0, 0),
                        p("emberwing_updraft_boots", "Updraft Boots", "Warm air lifts every step: Speed.", SWIFTNESS, 0, 0),
                        p("emberwing_scorched_plate", "Scorched Plate", "This armour has burned before and will again: Fire Resistance.", FIREPROOF, 0, 0),
                        p("emberwing_kindling_stare", "Kindling Stare", "Foes within four blocks catch fire.", AURA_BURN, 0, 4),
                        p("emberwing_pilot_light", "Pilot Light", "One small flame always stays lit: slow regeneration.", REGENERATE, 0, 0)),
                List.of(a("emberwing_feather_fuses", "Feather Fuses", "Four feathers leave the wings with their tips alight, find up to four foes and go off.", VOLLEY, 170, 190)
                                .reach(16, 0).hurt(0.95, 4).foe(BURN, 60, 0).shape("FLAME_TRAIL"),
                        a("emberwing_ember_wake", "Ember Wake", "They skim low over the ground, and the wing tips burn two furrows through whoever stands in the way.", DASH, 120, 150)
                                .reach(12, 1.8).hurt(1.2, 6).foe(BURN, 60, 0).shape("FIRE_BURST"),
                        a("emberwing_flint_and_steel", "Flint and Steel", "The blade is struck on the plate of the arm: one spark runs along the ground and the whole line goes up behind it.", LINE, 140, 130)
                                .reach(14, 1.3).hurt(1.4, 6).foe(BURN, 80, 0).shape("FIRE_SPEAR"),
                        a("emberwing_lantern_of_wings", "Lantern of Wings", "The wings close in front of them like the panes of a lantern: absorption hearts and Resistance, and foes beside them are thrown off.", GUARD, 180, 460)
                                .reach(3.5, 3.5).own(RESIST, 160, 0).shove(0.7).shape("WING_FX1"),
                        a("emberwing_thermal", "Thermal", "The air round them gets so hot that it stands up: a column of heat lifts every foe near them off the ground.", NOVA, 190, 280)
                                .reach(5.5, 5.5).hurt(0.9, 8).foe(LEVITATE, 30, 0).shape("FIRE_PILLAR"),
                        a("emberwing_falling_embers", "Falling Embers", "The big one: they rise on burning wings and dive. The wings break on the ground and burn down over everyone near the spot.", BURST, 370, 760)
                                .reach(12, 6).hurt(2.6, 8).foe(BURN, 140, 0).shove(0.6).shape("FIRE_WILD")));
        return kit("emberwing_knight", Rank.SSR, 0xFFF0701E, "long thin blade of flowing fire", "living flame", List.of(wick, soft, wings),
                "minecraft:feather", "minecraft:blaze_powder", "minecraft:flint", "minecraft:torch");
    }

    /** Frostweaver (mage): a big snowflake loom between both hands and threads of ice from the fingers. */
    static Kit frostweaver() {
        Row needle = extra("frostweaver_running_stitch", "Running Stitch",
                "One long needle of ice with a thread through its eye. It goes in and out of the air along a line and sews together what stands on it.",
                a("frostweaver_running_stitch", "Running Stitch", "A needle of ice sews along a line, hurting foes and slowing them.", LINE, 120, 100)
                        .reach(15, 1.1).hurt(1.2, 5).foe(SLOW, 60, 1).shape("ICE_WEDGE_FX1"));
        Row fur = extra("frostweaver_first_snow_fur", "First-Snow Fur",
                "The white mantle is as thick as the first snow of the year: while this is on every blow lands softer.",
                p("frostweaver_first_snow_fur", "First-Snow Fur", "A thick white mantle: Resistance.", RESISTANCE, 0, 0));
        Row loom = unique("frostweaver_the_patient_loom", "The Patient Loom",
                "Winter is only cloth, if you have the time. One toggle wakes five passives together: Cold Fingers (foes close to them are slowed), Frozen Dew (regeneration), Ice Lace (absorption hearts), Snow-Bright Eyes (night vision) and Quiet Snowfall (foes near them weaken). "
                        + "Six actives wait on the wheel: Snow Globe, Cross-Stitch, Frost Shawl, Skater's Figure, Warp and Weft and Winter's Weave.",
                List.of(p("frostweaver_cold_fingers", "Cold Fingers", "Foes within five blocks are slowed.", AURA_SLOW, 0, 5),
                        p("frostweaver_frozen_dew", "Frozen Dew", "Every morning a little of it thaws: slow regeneration.", REGENERATE, 0, 0),
                        p("frostweaver_ice_lace", "Ice Lace", "Lace of ice re-knits itself: absorption hearts that re-form every few seconds.", PLATING, 1, 0),
                        p("frostweaver_snow_bright_eyes", "Snow-Bright Eyes", "Snow is never quite dark: night vision.", NIGHT_SIGHT, 0, 0),
                        p("frostweaver_quiet_snowfall", "Quiet Snowfall", "The hush of snow takes the strength of foes within six blocks.", AURA_WEAK, 0, 6)),
                List.of(a("frostweaver_snow_globe", "Snow Globe", "A glass globe with a little winter inside closes over the spot they aim at. Nobody in it can see a hand before their eyes.", CONTROL, 180, 360)
                                .reach(13, 5).hurt(0.4, 8).foe(BLIND, 60, 0).shape("SNOW_FX1"),
                        a("frostweaver_cross_stitch", "Cross-Stitch", "Two threads of ice cross over each of up to four foes and are pulled tight.", VOLLEY, 170, 180)
                                .reach(17, 0).hurt(0.9, 4).foe(SLOW, 50, 1).shape("THREAD_STRINGS"),
                        a("frostweaver_frost_shawl", "Frost Shawl", "They weave a long shawl out of the air and throw it round themselves: absorption hearts and quick regeneration, and foes beside them are pushed off.", GUARD, 170, 440)
                                .reach(3.5, 3.5).own(REGEN, 120, 0).shove(0.5).shape("ICE_FX2"),
                        a("frostweaver_skaters_figure", "Skater's Figure", "Ice runs out under their feet, and they glide along it with one long, sharp stroke.", DASH, 110, 160)
                                .reach(11, 1.6).hurt(1.0, 5).foe(SLOW, 40, 1).shape("SNOW_FX2"),
                        a("frostweaver_warp_and_weft", "Warp and Weft", "Threads shoot up out of the ground, threads run across, the cloth of ice is whole for a moment, and tears.", BURST, 200, 220)
                                .reach(14, 4).hurt(1.6, 8).foe(SLOW, 60, 1).shape("THREAD_WEB"),
                        a("frostweaver_winters_weave", "Winter's Weave", "The big one: the loom grows as wide as a house over the spot they aim at, and the net it weaves sinks down on every foe and freezes there.", BURST, 360, 720)
                                .reach(14, 7).hurt(2.4, 8).foe(SLOW, 160, 2).shape("SNOW_FX3")));
        return kit("frostweaver", Rank.SSR, 0xFFB9AEF0, "snowflake loom", "woven frost", List.of(needle, fur, loom),
                "minecraft:string", "minecraft:snowball", "minecraft:white_wool", "minecraft:amethyst_shard");
    }

    /** Sunpetal Cleric (healer): a sunflower staff, a round jug of golden water, and a very loud laugh. */
    static Kit sunpetal() {
        Row pour = extra("sunpetal_golden_pour", "Golden Pour",
                "The round white jug is never empty. A long golden stream goes into the ground, and small flowers come up under the feet of every friend.",
                a("sunpetal_golden_pour", "Golden Pour", "Golden water runs to friends close by and heals them.", HEAL, 180, 320)
                        .reach(0, 6).heal(16).shape("BLOOM_HEAL"));
        Row sunny = extra("sunpetal_sunny_side", "Sunny Side",
                "It is always a little warmer beside them: friends within six blocks slowly regenerate while this is on.",
                p("sunpetal_sunny_side", "Sunny Side", "Friends within six blocks slowly regenerate.", AURA_ALLY_REGEN, 0, 6));
        Row lean = unique("sunpetal_where_the_sun_leans", "Where the Sun Leans",
                "Flowers turn to the sun. The sun, sometimes, turns back. One toggle wakes five passives together: Sunbathing (regeneration), Pollen Dust (foes near them glow), Petal Skirts (slow falling), Seed Husk (absorption hearts) and Bright Laugh (resistance). "
                        + "Six actives wait on the wheel: Seed Spitter, Turning Heads, Bee Line, Honeycomb Shelter, Petal Parasol and Sunflower Field.",
                List.of(p("sunpetal_sunbathing", "Sunbathing", "A little light is enough: slow regeneration.", REGENERATE, 0, 0),
                        p("sunpetal_pollen_dust", "Pollen Dust", "It sticks to everyone: foes within ten blocks glow.", AURA_GLOW, 0, 10),
                        p("sunpetal_petal_skirts", "Petal Skirts", "The petals open when they fall: Slow Falling.", FEATHER, 0, 0),
                        p("sunpetal_seed_husk", "Seed Husk", "A hard shell round a soft heart: absorption hearts that re-form every few seconds.", PLATING, 1, 0),
                        p("sunpetal_bright_laugh", "Bright Laugh", "It is hard to hurt someone who laughs like that: Resistance.", RESISTANCE, 0, 0)),
                List.of(a("sunpetal_seed_spitter", "Seed Spitter", "The head of the staff turns to up to four foes, one after another, and spits a striped seed at each.", VOLLEY, 130, 130)
                                .reach(15, 0).hurt(0.8, 4).shape("PLANT_FX2"),
                        a("sunpetal_turning_heads", "Turning Heads", "A sunflower taller than a house grows at the spot they aim at and turns its face down. Foes under it are blinded by its light.", CONTROL, 160, 340)
                                .reach(12, 5).hurt(0.6, 8).foe(BLIND, 60, 0).shape("LIGHT_FLARE"),
                        a("sunpetal_bee_line", "Bee Line", "Bees of light leave the flower in one straight, very angry line.", LINE, 120, 110)
                                .reach(13, 1.3).hurt(1.0, 5).foe(GLOW, 80, 0).shape("LIGHT_BLADE"),
                        a("sunpetal_honeycomb_shelter", "Honeycomb Shelter", "Cells of wax build up round them one by one and fill with honey light: absorption hearts and Resistance for them and friends beside them.", GUARD, 200, 480)
                                .reach(4, 4).own(RESIST, 160, 0).shove(0.4).shape("BARRIER_FX2"),
                        a("sunpetal_petal_parasol", "Petal Parasol", "A great parasol of petals opens over them and their friends, and its shade makes every step light: Speed II.", BUFF, 140, 420)
                                .reach(0, 5).own(SPEED, 200, 1).shape("BLOOM_COAT"),
                        a("sunpetal_sunflower_field", "Sunflower Field", "The big one: a whole field of sunflowers comes up round them, turns to the light and gives it to every friend within eight blocks.", HEAL, 350, 800)
                                .reach(0, 8).heal(35).own(REGEN, 160, 1).shape("BLOOM_GARDEN")));
        return kit("sunpetal_cleric", Rank.SSR, 0xFFF9B42A, "sunflower staff and pouring jug", "sunlight", List.of(pour, sunny, lean),
                "minecraft:sunflower", "minecraft:honey_bottle", "minecraft:honeycomb", "minecraft:water_bucket");
    }

    /** Ravenshot (archer): a cloak of real raven feathers, a raven on the shoulder, a black recurve bow. */
    static Kit ravenshot() {
        Row quill = extra("ravenshot_black_quill", "Black Quill",
                "One arrow fletched with a black feather. Behind it the daylight has a long, clean cut, and it takes a moment to close.",
                a("ravenshot_black_quill", "Black Quill", "An arrow that cuts a dark line through the daylight and hurts every foe on it.", LINE, 110, 80)
                        .reach(20, 1.0).hurt(1.4, 4).shape("DARK_THRUST"));
        Row cloak = extra("ravenshot_night_plumage", "Night Plumage",
                "The cloak remembers every night it flew through: while this is on they see in the dark.",
                p("ravenshot_night_plumage", "Night Plumage", "Feathers full of old nights: night vision.", NIGHT_SIGHT, 0, 0));
        Row omens = unique("ravenshot_two_omens", "Two Omens",
                "One raven is bad luck. Two are a promise. One toggle wakes five passives together: Bird on the Shoulder (foes near them glow), Hollow Bones (speed), Patient Beak (strength), Ill Omen (foes near them weaken) and Preened Feathers (regeneration). "
                        + "Six actives wait on the wheel: Thief's Errand, One Feather Falls, Dead Tree Roost, Folded Cloak, Shiny Thing and Unkindness of Ravens.",
                List.of(p("ravenshot_bird_on_the_shoulder", "Bird on the Shoulder", "It tells them everything: foes within sixteen blocks glow.", AURA_GLOW, 0, 16),
                        p("ravenshot_hollow_bones", "Hollow Bones", "Light as a bird: Speed.", SWIFTNESS, 0, 0),
                        p("ravenshot_patient_beak", "Patient Beak", "Wait, wait, now: Strength.", MIGHT, 0, 0),
                        p("ravenshot_ill_omen", "Ill Omen", "Nobody fights well with a raven looking: foes within six blocks weaken.", AURA_WEAK, 0, 6),
                        p("ravenshot_preened_feathers", "Preened Feathers", "Every feather back in its place: slow regeneration.", REGENERATE, 0, 0)),
                List.of(a("ravenshot_thiefs_errand", "Thief's Errand", "The raven leaves the shoulder, robs up to four foes of a little light and brings it home.", VOLLEY, 150, 170)
                                .reach(18, 0).hurt(0.85, 4).foe(WEAK, 80, 0).shape("DARK_SLASH_BLADE"),
                        a("ravenshot_one_feather_falls", "One Feather Falls", "One black feather as long as a boat sinks out of the sky without a sound. Where its quill touches the ground, everything is cut.", BURST, 190, 210)
                                .reach(16, 4).hurt(1.7, 8).shove(0.3).shape("DARK_SLASH_WILD"),
                        a("ravenshot_dead_tree_roost", "Dead Tree Roost", "A bare black tree stands up at the spot they aim at, and violet eyes open on every branch. Foes under it lose their strength.", CONTROL, 170, 330)
                                .reach(15, 5).hurt(0.4, 8).foe(WEAK, 120, 1).shape("TREE_FX2"),
                        a("ravenshot_folded_cloak", "Folded Cloak", "The cloak folds up with them inside, a great raven shoots through the foes, and at the other end it is a cloak again.", DASH, 110, 140)
                                .reach(12, 1.5).hurt(1.1, 5).shape("DARK_SLASH_DIMENSION"),
                        a("ravenshot_shiny_thing", "Shiny Thing", "An arrow with a gold trinket on a chain hangs in the air and turns. Nobody can leave it alone, and that is the trick.", PULL, 180, 260)
                                .reach(14, 5.5).hurt(0.9, 8).foe(GLOW, 80, 0).shape("GREED_REAP"),
                        a("ravenshot_unkindness_of_ravens", "Unkindness of Ravens", "The big one: the arrow leaves the bow, and the whole cloak goes with it. A stream of ravens flies down the line and through everyone on it.", LINE, 360, 720)
                                .reach(22, 2.5).hurt(2.6, 8).foe(BLIND, 60, 0).shape("DARK_SLASH_AVIDYA")));
        return kit("ravenshot", Rank.SSR, 0xFF71398C, "black recurve bow with raven heads", "raven dark", List.of(quill, cloak, omens),
                "minecraft:gold_nugget", "minecraft:feather", "minecraft:sweet_berries", "minecraft:amethyst_shard");
    }

    /** Granite Warden (tank): a huge braided beard, a stone hammer, a round shield with a gold lion. */
    static Kit graniteWarden() {
        Row slab = extra("granite_quarry_blow", "Quarry Blow",
                "They stand a slab of rock in front of them, look at it for a moment, and hit it exactly where it wants to break.",
                a("granite_quarry_blow", "Quarry Blow", "A slab breaks under the hammer and its wedges fly at every foe in front of them.", CONE, 130, 120)
                        .reach(7, 2.5).hurt(1.1, 6).shove(0.8).shape("EARTHFAM_BURST"));
        Row weight = extra("granite_mountains_weight", "Mountain's Weight",
                "Nobody has ever pushed a mountain over: while this is on every blow lands softer.",
                p("granite_mountains_weight", "Mountain's Weight", "Heavy as a hillside: Resistance.", RESISTANCE, 0, 0));
        Row old = unique("granite_old_as_the_mountain", "Old as the Mountain",
                "They were here first. One toggle wakes five passives together: Braided Beard (regeneration), Geode Heart (absorption hearts), Ear to the Stone (foes near them glow), Slow Landslide (foes close to them are slowed) and Mason's Grip (strength). "
                        + "Six actives wait on the wheel: Runaway Millstone, Keystone Drop, Purple Vein, Lion's Greeting, The Old Road and Lion of the Mountain.",
                List.of(p("granite_braided_beard", "Braided Beard", "Every ring in it is a fight they walked away from: slow regeneration.", REGENERATE, 0, 0),
                        p("granite_geode_heart", "Geode Heart", "Rough outside, crystal inside: absorption hearts that re-form every few seconds.", PLATING, 2, 0),
                        p("granite_ear_to_the_stone", "Ear to the Stone", "The ground tells them who walks on it: foes within twelve blocks glow.", AURA_GLOW, 0, 12),
                        p("granite_slow_landslide", "Slow Landslide", "The ground leans on foes within five blocks and slows them.", AURA_SLOW, 0, 5),
                        p("granite_masons_grip", "Mason's Grip", "A lifetime of lifting stones: Strength.", MIGHT, 0, 0)),
                List.of(a("granite_runaway_millstone", "Runaway Millstone", "A millstone comes up out of the ground on its edge, gets a kick, and rolls over everyone in its way.", LINE, 140, 150)
                                .reach(14, 1.6).hurt(1.2, 6).shove(0.7).shape("BOSS_STONE_TRAIL"),
                        a("granite_keystone_drop", "Keystone Drop", "A stone arch builds itself over the spot they aim at. Then the one stone that holds it up falls out.", BURST, 210, 260)
                                .reach(12, 4).hurt(1.6, 8).shove(0.3).shape("BOSS_STONE_COLUMN"),
                        a("granite_purple_vein", "Purple Vein", "The hammer finds the vein. Violet light runs through the ground round them, and crystals break out along it.", NOVA, 180, 200)
                                .reach(5, 5).hurt(1.0, 8).foe(SLOW, 40, 0).shape("CRYSTAL_FX1"),
                        a("granite_lions_greeting", "Lion's Greeting", "The gold lion on the shield opens its mouth and says good morning. Foes round the spot lose their strength.", CONTROL, 150, 320)
                                .reach(9, 5).hurt(0.6, 8).foe(WEAK, 140, 1).shape("HERCULES_ROAR"),
                        a("granite_the_old_road", "The Old Road", "An old paved road lays itself down stone by stone, and they come along it, shield first.", DASH, 120, 200)
                                .reach(10, 1.8).hurt(1.0, 6).shove(1.1).shape("EARTH_RAMPAGE"),
                        a("granite_lion_of_the_mountain", "Lion of the Mountain", "The big one: a lion of living rock sits up behind them and lays its paws round everyone. Friends within six blocks get absorption hearts and Resistance II for twelve seconds.", GUARD, 360, 800)
                                .reach(6, 6).own(RESIST, 240, 1).shove(0.9).shape("EARTH_RISE")));
        return kit("granite_warden", Rank.SSR, 0xFFB08BD8, "stone hammer and round lion shield", "granite and crystal", List.of(slab, weight, old),
                "minecraft:bread", "minecraft:amethyst_cluster", "minecraft:gold_ingot", "minecraft:mushroom_stew");
    }

    /** Tempest Dancer (warrior): two large iron war fans, wind rings in the hair. Ids start with fandance_ (tempest_ belongs to the Archon). */
    static Kit tempestDancer() {
        Row open = extra("fandance_opening_bow", "Opening Bow",
                "A polite bow, a fan that opens rib by rib, and then a whole sheet of wind that is not polite at all.",
                a("fandance_opening_bow", "Opening Bow", "One fan opens and a folded sheet of wind sweeps foes in front of them away.", CONE, 110, 90)
                        .reach(7, 3).hurt(1.1, 6).shove(0.9).shape("WIND_SLASH"));
        Row hem = extra("fandance_hem_in_the_wind", "Hem in the Wind",
                "The wind has always liked their trousers: while this is on every jump goes higher.",
                p("fandance_hem_in_the_wind", "Hem in the Wind", "The wind takes the hem: higher jumps.", LEAPING, 1, 0));
        Row dance = unique("fandance_dance_of_nine_winds", "Dance of Nine Winds",
                "Eight winds have names. The ninth only comes when someone dances. One toggle wakes five passives together: Light Slippers (speed), Quick Rhythm (haste), Peacock's Pride (strength), Unruffled (regeneration) and Swirling Hem (foes close to them are slowed). "
                        + "Six actives wait on the wheel: Borrowed Fan, Peacock's Eyes, Sash Draw, Behind the Fan, Turn on One Foot and Nine-Fan Waltz.",
                List.of(p("fandance_light_slippers", "Light Slippers", "They hardly touch the floor: Speed.", SWIFTNESS, 1, 0),
                        p("fandance_quick_rhythm", "Quick Rhythm", "One beat ahead of everyone: Haste.", QUICKHANDS, 0, 0),
                        p("fandance_peacocks_pride", "Peacock's Pride", "Somebody is watching, so do it well: Strength.", MIGHT, 0, 0),
                        p("fandance_unruffled", "Unruffled", "Not a hair out of place: slow regeneration.", REGENERATE, 0, 0),
                        p("fandance_swirling_hem", "Swirling Hem", "The air round them turns, and foes within four blocks are slowed.", AURA_SLOW, 0, 4)),
                List.of(a("fandance_borrowed_fan", "Borrowed Fan", "They lend the foe a fan, edge first. It flies out flat, cuts the whole line and comes back to the hand.", LINE, 130, 100)
                                .reach(14, 1.4).hurt(1.4, 6).shape("SLASH_BLADES"),
                        a("fandance_peacocks_eyes", "Peacock's Eyes", "A peacock's tail of wind opens behind them, and the eyes of up to four feathers fly at up to four foes.", VOLLEY, 170, 190)
                                .reach(15, 0).hurt(1.0, 4).shove(0.3).shape("WING_FX3"),
                        a("fandance_sash_draw", "Sash Draw", "Two long sashes snap out like tongues, take hold of the foes at the spot and pull.", PULL, 160, 240)
                                .reach(11, 5).hurt(0.8, 8).shape("WIND_ZEPHYR"),
                        a("fandance_behind_the_fan", "Behind the Fan", "Both fans close in front of them like a folding screen of wind: absorption hearts and Haste, and foes beside them are blown off.", GUARD, 160, 430)
                                .reach(3.5, 3.5).own(HASTE, 160, 0).shove(1.0).shape("WIND_RING"),
                        a("fandance_turn_on_one_foot", "Turn on One Foot", "One long gliding turn, on one foot, with silk behind it, straight through whoever is in the way.", DASH, 100, 110)
                                .reach(11, 1.7).hurt(1.2, 6).shape("WIND_GALE"),
                        a("fandance_nine_fan_waltz", "Nine-Fan Waltz", "The big one: seven fans of wind join the two of iron. All nine waltz round them, wider with every turn, and close with one clap.", NOVA, 350, 700)
                                .reach(7, 7).hurt(2.5, 8).shove(0.8).shape("WIND_EMPEROR")));
        return kit("tempest_dancer", Rank.SSR, 0xFF2FB6B0, "two iron war fans", "dancing wind", List.of(open, hem, dance),
                "minecraft:paper", "minecraft:gold_nugget", "minecraft:purple_dye", "minecraft:honey_bottle");
    }

    /** Runebound Scholar (mage): one huge open book on the arm, a golden quill for a dagger, bands of runes round the coat. */
    static Kit runebound() {
        Row line = extra("runebound_underline", "Underline",
                "Important passages must be marked. The quill draws one golden line under the foes, and the line takes that seriously.",
                a("runebound_underline", "Underline", "A golden pen stroke runs along the ground and bursts up under every foe on it.", LINE, 130, 90)
                        .reach(16, 1.2).hurt(1.3, 5).shape("LIGHT_BLADE"));
        Row glass = extra("runebound_reading_glass", "Reading Glass",
                "The gold monocle reads by any light and by none: while this is on they see in the dark.",
                p("runebound_reading_glass", "Reading Glass", "A monocle that reads by no light at all: night vision.", NIGHT_SIGHT, 0, 0));
        Row book = unique("runebound_book_that_reads_back", "The Book That Reads Back",
                "Mind what you think near it. It takes notes. One toggle wakes five passives together: Margin Notes (foes near them glow), Rune Band (absorption hearts), Ink Never Dries (regeneration), Silence, Please (foes near them are slowed) and Quick Reader (haste). "
                        + "Six actives wait on the wheel: Ink Blot, Bookmark, In Brackets, Dust Jacket, Pop-Up Chapter and The Unwritten Page.",
                List.of(p("runebound_margin_notes", "Margin Notes", "Everyone gets a footnote: foes within fourteen blocks glow.", AURA_GLOW, 0, 14),
                        p("runebound_rune_band", "Rune Band", "The band of runes tightens before a blow: absorption hearts that re-form every few seconds.", PLATING, 1, 0),
                        p("runebound_ink_never_dries", "Ink Never Dries", "What is written can be corrected: slow regeneration.", REGENERATE, 0, 0),
                        p("runebound_silence_please", "Silence, Please", "Foes within five blocks walk on tiptoe and are slowed.", AURA_SLOW, 0, 5),
                        p("runebound_quick_reader", "Quick Reader", "Three pages at a time: Haste.", QUICKHANDS, 0, 0)),
                List.of(a("runebound_ink_blot", "Ink Blot", "A drop of ink as big as a barrel falls on the spot they aim at and runs up the foes until they see nothing but black.", CONTROL, 160, 310)
                                .reach(13, 5).hurt(0.5, 8).foe(BLIND, 60, 0).shape("SHADOW_POOL"),
                        a("runebound_bookmark", "Bookmark", "Two tall pages open, a silk bookmark is pulled through between them, and so are they.", DASH, 110, 170)
                                .reach(12, 1.5).hurt(0.9, 5).shape("SPACE_TEAR"),
                        a("runebound_in_brackets", "In Brackets", "Up to four foes are put in brackets, two big golden ones each, and the brackets close.", VOLLEY, 180, 180)
                                .reach(17, 0).hurt(1.0, 4).foe(SLOW, 40, 1).shape("SEAL_TRINITY"),
                        a("runebound_dust_jacket", "Dust Jacket", "The covers of a very large book fold shut round them: absorption hearts and Resistance, and foes beside them are pushed off.", GUARD, 170, 450)
                                .reach(3.5, 3.5).own(RESIST, 150, 0).shove(0.6).shape("BARRIER_FX3"),
                        a("runebound_pop_up_chapter", "Pop-Up Chapter", "A book falls open at the spot they aim at, and the paper castle on that page jumps up under the foes.", BURST, 200, 230)
                                .reach(14, 4).hurt(1.6, 8).shove(0.4).shape("WEAPON_CONSTRUCTS"),
                        a("runebound_unwritten_page", "The Unwritten Page", "The big one: an empty page as high as a tower stands up over the spot. The quill writes one rune on it, slowly, and then the rune is true.", BURST, 370, 760)
                                .reach(15, 6.5).hurt(2.5, 8).foe(GLOW, 120, 0).shove(0.5).shape("DIVINE_SIGIL")));
        return kit("runebound_scholar", Rank.SSR, 0xFFD39B36, "huge open book and golden quill", "written runes", List.of(line, glass, book),
                "minecraft:book", "minecraft:ink_sac", "minecraft:paper", "minecraft:glow_ink_sac");
    }
}

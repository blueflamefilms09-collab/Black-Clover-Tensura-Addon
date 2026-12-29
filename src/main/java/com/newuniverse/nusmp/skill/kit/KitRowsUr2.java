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
 * The six newer UR kits, 3 extras (passives only, the owner's wish: attacks belong to Uniques and Ultimates) + 1 unique + 1 ultimate each, with the big moves and ranges the owner approved
 * (docs/owner/art/follower_rework/numbers_25.md). Original characters; every attack has a main shape no other follower has (docs/owner/art/follower_rework/kits_ur6.md).
 */
final class KitRowsUr2 {
    private KitRowsUr2() {}

    /** Dragonbane Templar (warrior: an old knight in white and gold plate, a dragon's skull for a helm, a green dragon's head on the right shoulder). */
    static Kit dragonbaneTemplar() {
        Row first = extra("templar_thicker_skin_than_theirs", "Thicker Skin Than Theirs", "Sixty years of being bitten leave their mark, and the mark is hard: while this is on, blows land softer on them.",
                p("templar_thicker_skin_than_theirs", "Thicker Skin Than Theirs", "Some of it is plate, some of it is habit: Resistance.", RESISTANCE, 0, 0));
        Row second = extra("templar_smells_a_lair", "Smells a Lair", "Damp stone, old bones, something breathing: while this is on, nobody near them stays hidden.",
                p("templar_smells_a_lair", "Smells a Lair", "Old hunters know where to look: foes within sixteen blocks stand out.", AURA_GLOW, 0, 16));
        Row third = extra("templar_bathed_in_the_blood", "Bathed in the Blood", "They washed once in the blood of a dragon and have never been burned since.",
                p("templar_bathed_in_the_blood", "Bathed in the Blood", "It was not a pleasant bath: Fire Resistance.", FIREPROOF, 0, 0));
        Row unique = unique("templar_every_dragon_but_one", "Every Dragon but One",
                "They kept a list. There is one name left on it, and it is sleeping. One toggle wakes six passives together: Two Hands on the Hilt (strength ii), Knight's Breakfast (slow regeneration), Gold on the Rims (absorption hearts that re-form every few seconds), Dragon Fear, Returned (foes within eight blocks are weakened), Mountain Boots (slow falling) and Watch by the Cave (night vision). "
                        + "Seven actives wait on the wheel: The Shoulder Bites First, The Breath in the Box, Trap for Something Bigger, Roll Call of the Order, Along the Backbone, One Barrel of Dragon Oil and The String Breaks.",
                List.of(p("templar_two_hands_on_the_hilt", "Two Hands on the Hilt", "Nothing is done by halves: Strength II.", MIGHT, 1, 0),
                        p("templar_knights_breakfast", "Knight's Breakfast", "Bread, onions, stubbornness: slow regeneration.", REGENERATE, 0, 0),
                        p("templar_gold_on_the_rims", "Gold on the Rims", "The order paid for good plate: absorption hearts that re-form every few seconds.", PLATING, 1, 0),
                        p("templar_dragon_fear_returned", "Dragon Fear, Returned", "Now it is the others who tremble: foes within eight blocks are weakened.", AURA_WEAK, 0, 8),
                        p("templar_mountain_boots", "Mountain Boots", "Lairs are always high up: Slow Falling.", FEATHER, 0, 0),
                        p("templar_watch_by_the_cave", "Watch by the Cave", "Eleven nights without a fire: night vision.", NIGHT_SIGHT, 0, 0)),
                List.of(a("templar_the_shoulder_bites_first", "The Shoulder Bites First", "The green head on the shoulder is not as dead as it looks. It stretches its neck and takes one good bite.", CONE, 220, 140)
                                .reach(8, 4).hurt(2.6, 8).foe(BURN, 100, 0).shape("FLAMEFX_CAST"),
                        a("templar_the_breath_in_the_box", "The Breath in the Box", "An iron-bound chest. In it they kept the last breath of something large. They turn the key.", LINE, 300, 300)
                                .reach(20, 2.0).hurt(2.6, 8).foe(BURN, 120, 0).shape("FIRE_SPIRAL"),
                        a("templar_trap_for_something_bigger", "Trap for Something Bigger", "An iron jaw trap, made for the left foot of a dragon. The foes fit into it several times.", CONTROL, 240, 400)
                                .reach(18, 5).hurt(1.6, 8).foe(SLOW, 120, 3).shape("COPPER_FX3"),
                        a("templar_roll_call_of_the_order", "Roll Call of the Order", "They call out four names. The dead of the order answer, step up beside them and close their shields.", GUARD, 260, 640)
                                .reach(5, 5).own(RESIST, 240, 1).shove(1.0).shape("CMD_CHAINS"),
                        a("templar_along_the_backbone", "Along the Backbone", "There is a very old dragon under this field. They run along its back while it turns over.", DASH, 200, 220)
                                .reach(16, 2.0).hurt(2.2, 8).shove(0.8).shape("BONE_FX2"),
                        a("templar_one_barrel_of_dragon_oil", "One Barrel of Dragon Oil", "One barrel is enough for a lair. They have never tried it standing next to it, until today.", NOVA, 260, 360)
                                .reach(0, 7).hurt(2.1, 8).foe(BURN, 140, 0).shove(0.6).shape("FLAMEFX_ZONE"),
                        a("templar_the_string_breaks", "The String Breaks", "One tooth from every dragon, all on one string. The string was old.", VOLLEY, 220, 220)
                                .reach(22, 0).hurt(1.8, 5).foe(WITHER, 80, 0).shape("NAIL_FX2")));
        Row ultimate = ultimate("templar_the_last_name_on_the_list", "The Last Name on the List",
                "They sharpen the sword, put on the helm and go up the mountain again. One toggle wakes two passives: No Retreat from Here (resistance ii) and It Has Seen the Sword (foes within eight blocks are slowed badly). Three actives wait on the wheel: Last Dragon's Fall, Bolt for a Dragon and Every Scale They Ever Took.",
                List.of(p("templar_no_retreat_from_here", "No Retreat from Here", "The path down is too long anyway: Resistance II.", RESISTANCE, 1, 0),
                        p("templar_it_has_seen_the_sword", "It Has Seen the Sword", "Things with good memories hesitate: foes within eight blocks are slowed badly.", AURA_SLOW, 1, 8)),
                List.of(a("templar_last_dragons_fall", "Last Dragon's Fall", "The big one: high above them something enormous folds its wings for the last time.", BURST, 1000, 5000)
                                .reach(20, 9).hurt(5.0, 8).foe(BURN, 200, 1).shove(1.0).shape("DREAM_SHATTER"),
                        a("templar_bolt_for_a_dragon", "Bolt for a Dragon", "They had it built once and used it twice. The crew is dead, but the winch still turns.", LINE, 800, 3800)
                                .reach(24, 2.6).hurt(4.2, 8).shove(1.4).shape("SKILL_SCREW"),
                        a("templar_every_scale_they_ever_took", "Every Scale They Ever Took", "The cloak is made of them. There are more than one would think.", NOVA, 720, 3300)
                                .reach(0, 10).hurt(3.5, 8).foe(WITHER, 120, 1).shape("SLASH_FX3")));
        return kit("dragonbane_templar", Rank.UR, 0xFF3E8E5A, "greatsword Wyrmspine, scaled and fanged", "dragonfire and the oath of a hunters' order", List.of(first, second, third, unique, ultimate),
                "minecraft:dragon_breath", "minecraft:bone", "minecraft:golden_carrot", "minecraft:iron_sword");
    }

    /** Tempest Archon (mage: dark skin, white hair torn by the wind, a broken marble crown, three storm drums behind the head, blue and gold toga). */
    static Kit tempestArchon() {
        Row first = extra("archon_the_air_makes_room", "The Air Makes Room", "Doors open, dust steps aside: while this is on they walk as fast as a storm front.",
                p("archon_the_air_makes_room", "The Air Makes Room", "Nobody stands in the way of the weather: Speed II.", SWIFTNESS, 1, 0));
        Row second = extra("archon_older_than_the_roof", "Older Than the Roof", "They have fallen out of the sky before and found it restful: while this is on, falls do not count.",
                p("archon_older_than_the_roof", "Older Than the Roof", "The sky was their first floor: Slow Falling.", FEATHER, 0, 0));
        Row third = extra("archon_pressure_drops", "Pressure Drops", "The birds leave first. While this is on, everyone near them feels in their bones that something is coming.",
                p("archon_pressure_drops", "Pressure Drops", "Ears pop, knees go soft: foes within nine blocks are weakened.", AURA_WEAK, 0, 9));
        Row unique = unique("archon_rule_of_the_four_winds", "Rule of the Four Winds",
                "Four winds, four opinions. It takes somebody with a very loud voice. One toggle wakes six passives together: Thinner Air (haste), Cloud to Sit On (slow regeneration), Gold in the Braids (absorption hearts that re-form every few seconds), Sees Weather Coming (foes within sixteen blocks stand out), Leap From the Pediment (jump boost ii) and Breath to Spare (water breathing). "
                        + "Seven actives wait on the wheel: One Column, Then the Next, It Rains Upwards, Storm Kept in Jars, Rainbow Out of Turn, Wool of the Golden Ram, A Windmill, No Hill and The Lyre Plays Itself.",
                List.of(p("archon_thinner_air", "Thinner Air", "Up there you learn to be quick: Haste.", QUICKHANDS, 0, 0),
                        p("archon_cloud_to_sit_on", "Cloud to Sit On", "Best chair in the world: slow regeneration.", REGENERATE, 0, 0),
                        p("archon_gold_in_the_braids", "Gold in the Braids", "Each cuff was a king's apology: absorption hearts that re-form every few seconds.", PLATING, 1, 0),
                        p("archon_sees_weather_coming", "Sees Weather Coming", "And everybody who comes with it: foes within sixteen blocks stand out.", AURA_GLOW, 0, 16),
                        p("archon_leap_from_the_pediment", "Leap From the Pediment", "The temple had no stairs: Jump Boost II.", LEAPING, 1, 0),
                        p("archon_breath_to_spare", "Breath to Spare", "Lungs like a harbour storm: water breathing.", GILLS, 0, 0)),
                List.of(a("archon_one_column_then_the_next", "One Column, Then the Next", "Seven marble columns of the old sky temple stand in a row. They tap the first with one finger.", LINE, 260, 200)
                                .reach(20, 2.2).hurt(2.4, 8).shove(0.6).shape("BOSS_STONE_COLUMN"),
                        a("archon_it_rains_upwards", "It Rains Upwards", "The puddles remember where they came from. Whoever stands in them goes along.", CONTROL, 240, 420)
                                .reach(20, 6).hurt(1.2, 8).foe(LEVITATE, 50, 0).shape("BUBBLE_FX1"),
                        a("archon_storm_kept_in_jars", "Storm Kept in Jars", "Black and red clay jars, sealed with wax, each with a year on it. Some were very good years for storms.", VOLLEY, 240, 240)
                                .reach(22, 0).hurt(1.9, 5).foe(SLOW, 60, 1).shape("COPPER_FX2"),
                        a("archon_rainbow_out_of_turn", "Rainbow Out of Turn", "First the rainbow, then the rain, for once. They slide down it standing up.", DASH, 200, 220)
                                .reach(18, 2.0).hurt(2.0, 8).foe(BLIND, 40, 0).shape("SPACE_RINGGATE"),
                        a("archon_wool_of_the_golden_ram", "Wool of the Golden Ram", "A golden ram once owed them a favour. It paid in wool.", GUARD, 260, 600)
                                .reach(4, 4).own(REGEN, 240, 1).shove(1.0).shape("GREED_DOME"),
                        a("archon_a_windmill_no_hill", "A Windmill, No Hill", "A white windmill stands there, as if it always had. Today it works the other way round.", PULL, 280, 440)
                                .reach(18, 7).hurt(1.8, 8).foe(SLOW, 80, 1).shape("VORTEX_FX1"),
                        a("archon_the_lyre_plays_itself", "The Lyre Plays Itself", "Nobody touches it. The wind has been practising for a few thousand years.", NOVA, 260, 380)
                                .reach(0, 8).hurt(2.0, 8).shove(1.2).shape("SOUND_FX3")));
        Row ultimate = ultimate("archon_the_first_storm", "The First Storm",
                "Before there was land, there was weather. They were there and did not like it either. One toggle wakes two passives: Untouched in the Middle (resistance ii) and Charged Air (foes within ten blocks are slowed). Three actives wait on the wheel: Eye of the Tempest, Serpent Made of Weather and Old North Wind.",
                List.of(p("archon_untouched_in_the_middle", "Untouched in the Middle", "It is always calm where they stand: Resistance II.", RESISTANCE, 1, 0),
                        p("archon_charged_air", "Charged Air", "Every step costs something: foes within ten blocks are slowed.", AURA_SLOW, 0, 10)),
                List.of(a("archon_eye_of_the_tempest", "Eye of the Tempest", "The big one: a storm as wide as a town turns round them, and where they stand not one hair moves.", NOVA, 950, 4800)
                                .reach(0, 12).hurt(4.6, 8).foe(SLOW, 160, 2).shove(1.4).shape("STORM_FRONT"),
                        a("archon_serpent_made_of_weather", "Serpent Made of Weather", "The front has a head, the front has teeth, and it is coming this way.", LINE, 820, 3900)
                                .reach(24, 3.0).hurt(4.0, 8).foe(LEVITATE, 30, 0).shape("WAVE_MAELSTROM"),
                        a("archon_old_north_wind", "Old North Wind", "He is on every old map, in the corner, with fat cheeks. Now they see why.", CONE, 700, 3200)
                                .reach(14, 8).hurt(3.4, 8).foe(SLOW, 160, 2).shove(1.8).shape("AIR_FX1")));
        return kit("tempest_archon", Rank.UR, 0xFF4F86E8, "staff Eye of the First Storm", "the winds and the weather of the high sky", List.of(first, second, third, unique, ultimate),
                "minecraft:lapis_lazuli", "minecraft:feather", "minecraft:gold_ingot", "minecraft:honey_bottle");
    }

    /** Verdant Oracle (healer: long elf ears, small antlers, leaf-green hair down to the ground, white flowers, a glowing seed on both palms). */
    static Kit verdantOracle() {
        Row first = extra("oracle_moss_remembers_feet", "Moss Remembers Feet", "Where they walk barefoot, the ground gives a little back: while this is on, their wounds close by themselves.",
                p("oracle_moss_remembers_feet", "Moss Remembers Feet", "Every step does them good: Regeneration II.", REGENERATE, 1, 0));
        Row second = extra("oracle_everyone_within_the_shade", "Everyone Within the Shade", "A forest does not ask who is sitting under it: while this is on, friends close by mend slowly.",
                p("oracle_everyone_within_the_shade", "Everyone Within the Shade", "Friends within twelve blocks slowly heal.", AURA_ALLY_REGEN, 0, 12));
        Row third = extra("oracle_deer_know_the_way", "Deer Know the Way", "Small antlers, quick ankles: while this is on they walk the way deer do, already somewhere else.",
                p("oracle_deer_know_the_way", "Deer Know the Way", "And it is never the straight one: Speed.", SWIFTNESS, 0, 0));
        Row unique = unique("oracle_what_the_roots_said", "What the Roots Said",
                "They only listen. The forest does the talking, and it has been waiting for company. One toggle wakes six passives together: Bark Under the Sleeves (resistance), Second Spring (absorption hearts that re-form every few seconds), Sleeps in Treetops (slow falling), Pollen Season (foes within eight blocks are weakened), Cat's Eyes on Branches (night vision) and Brook in the Ears (water breathing). "
                        + "Seven actives wait on the wheel: Two Leaves Open, An Apple Each, Maple Keys, Fairy Ring After Rain, Beanstalk in a Hurry, One Leaf Carries and Under the Willow.",
                List.of(p("oracle_bark_under_the_sleeves", "Bark Under the Sleeves", "Soft voice, hard shell: Resistance.", RESISTANCE, 0, 0),
                        p("oracle_second_spring", "Second Spring", "New leaves over the old ones: absorption hearts that re-form every few seconds.", PLATING, 1, 0),
                        p("oracle_sleeps_in_treetops", "Sleeps in Treetops", "And moves a lot while sleeping: Slow Falling.", FEATHER, 0, 0),
                        p("oracle_pollen_season", "Pollen Season", "Watery eyes, no strength: foes within eight blocks are weakened.", AURA_WEAK, 0, 8),
                        p("oracle_cats_eyes_on_branches", "Cat's Eyes on Branches", "Somebody up there always keeps watch: night vision.", NIGHT_SIGHT, 0, 0),
                        p("oracle_brook_in_the_ears", "Brook in the Ears", "It has told them how: water breathing.", GILLS, 0, 0)),
                List.of(a("oracle_two_leaves_open", "Two Leaves Open", "The seed opens over all friends close by, and what runs off the leaves is better than rain.", HEAL, 260, 360)
                                .reach(0, 9).heal(24).own(REGEN, 160, 0).shape("PLANT_FX1"),
                        a("oracle_an_apple_each", "An Apple Each", "A branch reaches down out of nowhere and has counted exactly right.", HEAL, 220, 320)
                                .reach(0, 9).heal(16).own(ABSORB, 240, 1).shape("BLOOM_HEAL"),
                        a("oracle_maple_keys", "Maple Keys", "Winged seeds, spinning down as they do every autumn. These are as long as an oar.", VOLLEY, 220, 220)
                                .reach(22, 0).hurt(1.6, 5).foe(SLOW, 60, 1).shape("WIND_SLASH"),
                        a("oracle_fairy_ring_after_rain", "Fairy Ring After Rain", "Never step into one of those. The foes did not step in; it came up round them.", CONTROL, 240, 420)
                                .reach(18, 6).hurt(0.9, 8).foe(NAUSEA, 160, 0).shape("POISON_PLANT_FX2"),
                        a("oracle_beanstalk_in_a_hurry", "Beanstalk in a Hurry", "It had one day to reach the clouds, once. Going sideways is easier.", LINE, 260, 220)
                                .reach(20, 1.8).hurt(2.0, 8).foe(LEVITATE, 20, 0).shape("BLOOM_JAVELIN"),
                        a("oracle_one_leaf_carries", "One Leaf Carries", "An autumn leaf as large as a boat picks them up. It has the right of way.", DASH, 180, 220)
                                .reach(16, 2.0).hurt(1.4, 8).shove(0.8).shape("WIND_ZEPHYR"),
                        a("oracle_under_the_willow", "Under the Willow", "Their hair touches the ground and takes root. Under a willow nobody has ever been found.", GUARD, 240, 560)
                                .reach(6, 6).own(RESIST, 240, 1).shove(0.6).shape("TREE_CANOPY")));
        Row ultimate = ultimate("oracle_no_autumn_here", "No Autumn Here",
                "The forest foretold everybody's day. This was never going to be yours. One toggle wakes two passives: Heartwood (resistance ii) and Birdsong at Four (friends within twelve blocks heal quicker). Three actives wait on the wheel: Garden Without Winter, Something Hungry Grows Here and The Owl Already Knows.",
                List.of(p("oracle_heartwood", "Heartwood", "The innermost ring is the hardest: Resistance II.", RESISTANCE, 1, 0),
                        p("oracle_birdsong_at_four", "Birdsong at Four", "It wakes even the wounds: friends within twelve blocks heal quicker.", AURA_ALLY_REGEN, 1, 12)),
                List.of(a("oracle_garden_without_winter", "Garden Without Winter", "The big one: snow falls on the whole field, and stops at the garden gate.", HEAL, 900, 4800)
                                .reach(0, 12).heal(45).own(REGEN, 300, 1).shape("BLOOM_GARDEN"),
                        a("oracle_something_hungry_grows_here", "Something Hungry Grows Here", "It does not walk, it does not see, and it has never once been late for a meal.", PULL, 760, 3600)
                                .reach(18, 8).hurt(3.4, 8).foe(SLOW, 160, 2).shape("FOOD_MAW"),
                        a("oracle_the_owl_already_knows", "The Owl Already Knows", "She is older than the forest, she is sitting behind them, and she has just opened her eyes.", CONTROL, 700, 3400)
                                .reach(0, 11).hurt(3.0, 8).foe(GLOW, 300, 0).shape("JIBRIL_KINGDOM")));
        return kit("verdant_oracle", Rank.UR, 0xFF6FBF4A, "Firstleaf, a seed of light", "the growing forest", List.of(first, second, third, unique, ultimate),
                "minecraft:apple", "minecraft:oak_sapling", "minecraft:honeycomb", "minecraft:glow_berries");
    }

    /** Nightfall Huntress (archer: a wolf-eared violet hood, one golden eye and a patch, a thin eclipse behind them, a golden crescent bow). */
    static Kit nightfallHuntress() {
        Row first = extra("huntress_one_eye_is_enough", "One Eye Is Enough", "They gave the second eye to the dark, and it keeps its side of the deal: while this is on, night is only another colour.",
                p("huntress_one_eye_is_enough", "One Eye Is Enough", "The other one is saved for best: night vision.", NIGHT_SIGHT, 0, 0));
        Row second = extra("huntress_nobody_heard_the_gate", "Nobody Heard the Gate", "The dogs went on sleeping. While this is on they are through a place before it creaks.",
                p("huntress_nobody_heard_the_gate", "Nobody Heard the Gate", "Nor the stairs: Speed II.", SWIFTNESS, 1, 0));
        Row third = extra("huntress_tracks_in_wet_grass", "Tracks in Wet Grass", "A broken stalk, a warm stone, a held breath: while this is on, nobody near them can hide.",
                p("huntress_tracks_in_wet_grass", "Tracks in Wet Grass", "Bent the wrong way: foes within sixteen blocks stand out.", AURA_GLOW, 0, 16));
        Row unique = unique("huntress_the_dark_hunts_with_me", "The Dark Hunts With Me",
                "They do not own the night. They have an agreement, and it is renewed every evening. One toggle wakes six passives together: Steady at Full Draw (strength ii), Wax on the String (haste ii), Soft Landing, No Witness (slow falling), Moon in the Pocket (slow regeneration), Cold Behind the Neck (foes within eight blocks are slowed) and Over the Hedge (jump boost ii). "
                        + "Seven actives wait on the wheel: Put Out the Lanterns, A Bat for Every Hat, Snare With Silver Bells, A Black Cat Crosses, Hunter's Blind, Moon in the Well and Twelve Arrows at Midnight.",
                List.of(p("huntress_steady_at_full_draw", "Steady at Full Draw", "One breath, held: Strength II.", MIGHT, 1, 0),
                        p("huntress_wax_on_the_string", "Wax on the String", "The next arrow is already there: Haste II.", QUICKHANDS, 1, 0),
                        p("huntress_soft_landing_no_witness", "Soft Landing, No Witness", "Roofs, walls, windowsills: Slow Falling.", FEATHER, 0, 0),
                        p("huntress_moon_in_the_pocket", "Moon in the Pocket", "It is cool against a wound: slow regeneration.", REGENERATE, 0, 0),
                        p("huntress_cold_behind_the_neck", "Cold Behind the Neck", "Everybody turns round, nobody runs: foes within eight blocks are slowed.", AURA_SLOW, 0, 8),
                        p("huntress_over_the_hedge", "Over the Hedge", "And over the house behind it: Jump Boost II.", LEAPING, 1, 0)),
                List.of(a("huntress_put_out_the_lanterns", "Put Out the Lanterns", "A street of lanterns lights up along the line. The arrow goes through and puts out every single one.", LINE, 240, 130)
                                .reach(24, 1.4).hurt(2.6, 8).foe(BLIND, 60, 0).shape("DARK_THRUST"),
                        a("huntress_a_bat_for_every_hat", "A Bat for Every Hat", "They whistle too high for people. Up to six foes find out who it was meant for.", VOLLEY, 220, 190)
                                .reach(24, 0).hurt(1.8, 6).foe(BLIND, 60, 0).shape("SHADOW_POOL"),
                        a("huntress_snare_with_silver_bells", "Snare With Silver Bells", "Four young trees, bent down and tied. The bell is only there so that they do not have to look.", CONTROL, 240, 360)
                                .reach(20, 5).hurt(1.6, 8).foe(LEVITATE, 40, 0).shape("CHAIN_FX2"),
                        a("huntress_a_black_cat_crosses", "A Black Cat Crosses", "It is bad luck if one crosses your path. It is much worse if it is this large.", DASH, 200, 190)
                                .reach(18, 1.8).hurt(2.3, 8).foe(WEAK, 100, 0).shape("GREED_SLASH"),
                        a("huntress_hunters_blind", "Hunter's Blind", "A few branches, some leaves, and a slit to look through. Nobody has ever seen one from outside.", GUARD, 240, 520)
                                .reach(4, 4).own(SPEED, 240, 2).shove(0.8).shape("BRIAR_FX1"),
                        a("huntress_moon_in_the_well", "Moon in the Well", "There is a moon at the bottom of the well. Everybody bends over to look. Everybody.", PULL, 260, 420)
                                .reach(20, 7).hurt(1.9, 8).foe(SLOW, 80, 1).shape("WATERFX_ZONE"),
                        a("huntress_twelve_arrows_at_midnight", "Twelve Arrows at Midnight", "They stand in the air like the hours. Then it strikes.", NOVA, 260, 320)
                                .reach(0, 9).hurt(2.2, 8).foe(WITHER, 80, 1).shape("THREAD_WEB")));
        Row ultimate = ultimate("huntress_before_the_moon_is_up", "Before the Moon Is Up",
                "There is an hour that belongs to nobody. They have looked after it for a long time. One toggle wakes two passives: Part of the Furniture of Night (many absorption hearts that re-form every few seconds) and Dread at Dusk (foes within nine blocks are weakened badly). Three actives wait on the wheel: Night Without Moon, Pull Down the Sky and The Moon Swings Low.",
                List.of(p("huntress_part_of_the_furniture_of_night", "Part of the Furniture of Night", "It takes a while to tell them from it: many absorption hearts that re-form every few seconds.", PLATING, 2, 0),
                        p("huntress_dread_at_dusk", "Dread at Dusk", "Something is behind you: foes within nine blocks are weakened badly.", AURA_WEAK, 1, 9)),
                List.of(a("huntress_night_without_moon", "Night Without Moon", "The big one: they take the moon out of the sky and put it on an arrow.", LINE, 900, 4600)
                                .reach(24, 3.0).hurt(4.8, 8).foe(BLIND, 160, 0).shape("DARK_SLASH_AVIDYA"),
                        a("huntress_pull_down_the_sky", "Pull Down the Sky", "An arrow with a rope goes up and catches on something. They pull, and it comes.", BURST, 780, 3500)
                                .reach(22, 8).hurt(3.9, 8).foe(SLOW, 160, 2).shape("DREAM_DOME"),
                        a("huntress_the_moon_swings_low", "The Moon Swings Low", "A golden crescent hangs on a very long chain. It swings once this way and once back.", VOLLEY, 700, 3200)
                                .reach(24, 0).hurt(3.3, 6).foe(WITHER, 120, 1).shape("GREED_REAP")));
        return kit("nightfall_huntress", Rank.UR, 0xFF6B4FC0, "bow Umbral Crescent", "the night before moonrise", List.of(first, second, third, unique, ultimate),
                "minecraft:rabbit_hide", "minecraft:amethyst_shard", "minecraft:lantern", "minecraft:sweet_berries");
    }

    /** Titan of Ash (tank: a living temple statue with a stone beard, a crown of broken rock, a shield like a bronze keep, one great open hand). */
    static Kit titanOfAsh() {
        Row first = extra("titan_stone_does_not_mind", "Stone Does Not Mind", "Somebody carved them to stand, and they have not found a reason to stop: while this is on, blows count for little.",
                p("titan_stone_does_not_mind", "Stone Does Not Mind", "They were hit by an entire mountain once: Resistance II.", RESISTANCE, 1, 0));
        Row second = extra("titan_warm_under_the_ash", "Warm Under the Ash", "Put a hand on the chest and it is warm: while this is on, cracks close by themselves.",
                p("titan_warm_under_the_ash", "Warm Under the Ash", "The last fire is still in there: slow regeneration.", REGENERATE, 0, 0));
        Row third = extra("titan_two_thousand_winters", "Two Thousand Winters", "They stood in the fire until it had burned down, because nobody had told them to go.",
                p("titan_two_thousand_winters", "Two Thousand Winters", "And one very hot summer: Fire Resistance.", FIREPROOF, 0, 0));
        Row unique = unique("titan_last_watch_of_the_city", "Last Watch of the City",
                "Everyone else has gone. Somebody has to be there when they come back. One toggle wakes six passives together: Drum of Bronze (many absorption hearts that re-form every few seconds), Grey Snowfall (foes within seven blocks are slowed badly), Carved From One Piece (strength), The Look of Statues (foes within nine blocks are weakened), Eyes Without Lids (night vision) and Ground Floor (slow falling). "
                        + "Seven actives wait on the wheel: The Hand Says No, Ram for the Gate, One Foot of the Colossus, Hourglass of Ash, Drawbridge Up, A Statue Falls Over and Masks of the Old Theatre.",
                List.of(p("titan_drum_of_bronze", "Drum of Bronze", "It was a tower before it was a shield: many absorption hearts that re-form every few seconds.", PLATING, 2, 0),
                        p("titan_grey_snowfall", "Grey Snowfall", "It lies on every shoulder: foes within seven blocks are slowed badly.", AURA_SLOW, 1, 7),
                        p("titan_carved_from_one_piece", "Carved From One Piece", "No seams, no weak arm: Strength.", MIGHT, 0, 0),
                        p("titan_the_look_of_statues", "The Look of Statues", "Did it just move: foes within nine blocks are weakened.", AURA_WEAK, 0, 9),
                        p("titan_eyes_without_lids", "Eyes Without Lids", "They have not blinked since: night vision.", NIGHT_SIGHT, 0, 0),
                        p("titan_ground_floor", "Ground Floor", "The earth comes to meet them: Slow Falling.", FEATHER, 0, 0)),
                List.of(a("titan_the_hand_says_no", "The Hand Says No", "A stone hand as tall as a house, held up, palm forward. It has not been argued with yet.", CONE, 220, 180)
                                .reach(8, 5).hurt(1.6, 8).shove(1.6).shape("EARTH_CLAWS"),
                        a("titan_ram_for_the_gate", "Ram for the Gate", "The enemy left it here after the siege. Nobody asked for it back.", LINE, 260, 260)
                                .reach(18, 2.2).hurt(1.9, 8).shove(1.2).shape("HERCULES_TREMOR"),
                        a("titan_one_foot_of_the_colossus", "One Foot of the Colossus", "Of the great statue only one foot is left. It knows its work.", BURST, 260, 300)
                                .reach(18, 5).hurt(2.0, 8).foe(SLOW, 80, 1).shape("HERCULES_ROAR"),
                        a("titan_hourglass_of_ash", "Hourglass of Ash", "What is in it was a city. It takes its time, and takes everybody else's too.", CONTROL, 240, 440)
                                .reach(18, 6).hurt(0.8, 8).foe(SLOW, 160, 3).shape("NIHILITY_ZONE"),
                        a("titan_drawbridge_up", "Drawbridge Up", "Visiting hours are over.", GUARD, 260, 560)
                                .reach(5, 5).own(RESIST, 240, 1).shove(1.4).shape("GLASS_FX2"),
                        a("titan_a_statue_falls_over", "A Statue Falls Over", "They lean forward. It takes a while. Then it is no longer to be stopped.", DASH, 220, 300)
                                .reach(12, 2.6).hurt(2.1, 8).foe(WEAK, 80, 0).shape("BOSS_STONE_FISSURE"),
                        a("titan_masks_of_the_old_theatre", "Masks of the Old Theatre", "One laughs, one weeps, one rages, one sleeps. Every foe gets the one that suits it.", VOLLEY, 220, 260)
                                .reach(20, 0).hurt(1.3, 4).foe(WEAK, 160, 1).shape("SEAL_TRINITY")));
        Row ultimate = ultimate("titan_city_under_the_ash", "City Under the Ash",
                "It is all still there. One only has to dig, or to ask politely. One toggle wakes two passives: Foundation Stone (resistance iii) and The Bells Still Hang (friends within twelve blocks slowly heal). Three actives wait on the wheel: The Walls Remember, The Aqueduct Comes Down and The Buried Head Speaks.",
                List.of(p("titan_foundation_stone", "Foundation Stone", "Everything else was built on it: Resistance III.", RESISTANCE, 2, 0),
                        p("titan_the_bells_still_hang", "The Bells Still Hang", "Friends within twelve blocks slowly heal.", AURA_ALLY_REGEN, 0, 12)),
                List.of(a("titan_the_walls_remember", "The Walls Remember", "The big one: the walls of a lost city rise round all friends, and the people carved into them lift their shields.", BUFF, 950, 5200)
                                .reach(0, 12).own(RESIST, 240, 2).shape("JIBRIL_JUDGMENT"),
                        a("titan_the_aqueduct_comes_down", "The Aqueduct Comes Down", "Two rows of arches, one on top of the other, built for eternity. Eternity is over.", LINE, 760, 3700)
                                .reach(24, 3.0).hurt(3.4, 8).foe(SLOW, 160, 2).shape("WAVE_TSUNAMI"),
                        a("titan_the_buried_head_speaks", "The Buried Head Speaks", "Behind them lies the head of a giant, up to the nose in the ground. It has something to say.", NOVA, 700, 3500)
                                .reach(0, 10).hurt(3.0, 8).foe(WEAK, 240, 1).shove(1.2).shape("JIBRIL_WORD")));
        return kit("titan_of_ash", Rank.UR, 0xFFB49A78, "drum shield Ashen Keep", "stone, bronze and the ash of an old city", List.of(first, second, third, unique, ultimate),
                "minecraft:clay_ball", "minecraft:copper_ingot", "minecraft:cobblestone", "minecraft:campfire");
    }

    /** Celestial Lancer (warrior: a short rose bob, small crystal wings at the temples, white and gold armour, blue ribbons in the air, a long crystal lance). */
    static Kit celestialLancer() {
        Row first = extra("lancer_lucky_ribbon", "Lucky Ribbon", "It always points to where they are going next: while this is on they are quicker than their own ribbons.",
                p("lancer_lucky_ribbon", "Lucky Ribbon", "It was tied by somebody who believed in them: Speed II.", SWIFTNESS, 1, 0));
        Row second = extra("lancer_star_in_the_buckle", "Star in the Buckle", "It was the first one they caught. While this is on it never gets quite dark round them.",
                p("lancer_star_in_the_buckle", "Star in the Buckle", "A small one, but well looked after: night vision.", NIGHT_SIGHT, 0, 0));
        Row third = extra("lancer_up_on_the_toes", "Up on the Toes", "A short run, one hop, and a whole tournament holds its breath: while this is on they jump like a skipping song.",
                p("lancer_up_on_the_toes", "Up on the Toes", "The clouds are not that high: Jump Boost II.", LEAPING, 1, 0));
        Row unique = unique("lancer_champion_of_the_sky_fair", "Champion of the Sky Fair",
                "Nobody knows who gives out the prizes up there. They have won most of them. One toggle wakes six passives together: Morning Practice (strength ii), Bright Side Up (slow regeneration), Polished Twice (absorption hearts that re-form every few seconds), Applause From Nowhere (haste), Wings at the Temples (slow falling) and Catches the Light (foes within sixteen blocks stand out). "
                        + "Seven actives wait on the wheel: Twelve Paces of Crystal, Swan in a Paper Crown, Handful of Sugar Stars, The Music Box Opens, Kaleidoscope, Firework With a Heart and First Prize for Everyone.",
                List.of(p("lancer_morning_practice", "Morning Practice", "Every day, also Sundays: Strength II.", MIGHT, 1, 0),
                        p("lancer_bright_side_up", "Bright Side Up", "Falls down, gets up, laughs: slow regeneration.", REGENERATE, 0, 0),
                        p("lancer_polished_twice", "Polished Twice", "Blows slide off in confusion: absorption hearts that re-form every few seconds.", PLATING, 1, 0),
                        p("lancer_applause_from_nowhere", "Applause From Nowhere", "It helps more than one would think: Haste.", QUICKHANDS, 0, 0),
                        p("lancer_wings_at_the_temples", "Wings at the Temples", "Small, but they mean it: Slow Falling.", FEATHER, 0, 0),
                        p("lancer_catches_the_light", "Catches the Light", "And throws it at people: foes within sixteen blocks stand out.", AURA_GLOW, 0, 16)),
                List.of(a("lancer_twelve_paces_of_crystal", "Twelve Paces of Crystal", "The lance is three blocks long. That is the part that can be seen.", LINE, 240, 130)
                                .reach(20, 1.6).hurt(2.7, 6).shape("GLASS_FX1"),
                        a("lancer_swan_in_a_paper_crown", "Swan in a Paper Crown", "A crystal swan, much too large for any pond, with a golden paper crown. It hates being looked at.", DASH, 200, 190)
                                .reach(18, 2.0).hurt(2.3, 8).foe(SLOW, 40, 1).shape("WATER_RING"),
                        a("lancer_handful_of_sugar_stars", "Handful of Sugar Stars", "Pink, blue, white, yellow, and as large as pumpkins. One for each, no arguing.", VOLLEY, 220, 190)
                                .reach(24, 0).hurt(1.9, 6).foe(GLOW, 100, 0).shape("STAR_NODE"),
                        a("lancer_the_music_box_opens", "The Music Box Opens", "Somebody winds it up. As long as it plays, the dancer in the middle cannot be touched.", GUARD, 250, 520)
                                .reach(4, 4).own(RESIST, 240, 1).shove(0.9).shape("MIRROR_PANE"),
                        a("lancer_kaleidoscope", "Kaleidoscope", "Everything is there six times, and all of it is turning. Most people sit down.", CONTROL, 240, 380)
                                .reach(20, 6).hurt(1.3, 8).foe(NAUSEA, 140, 0).shape("MIRROR_ARRAY"),
                        a("lancer_firework_with_a_heart", "Firework With a Heart", "The rocket is home-made. The heart was not planned, but it is staying.", BURST, 260, 240)
                                .reach(22, 5).hurt(2.6, 8).shove(0.8).shape("EARTHFAM_BURST"),
                        a("lancer_first_prize_for_everyone", "First Prize for Everyone", "There is only one first prize. They have brought several.", BUFF, 280, 700)
                                .reach(0, 11).own(STRENGTH, 300, 1).shape("CMD_BANNERS")));
        Row ultimate = ultimate("lancer_grand_finale", "Grand Finale",
                "The last evening of the fair. All lights on, and nobody goes home early. One toggle wakes two passives: Heart of a Champion (strength iii) and Front Row Shine (many absorption hearts that re-form every few seconds). Three actives wait on the wheel: Comet Charge, The Chandelier Comes Down and Last Ride of the Carousel.",
                List.of(p("lancer_heart_of_a_champion", "Heart of a Champion", "It beats like hooves: Strength III.", MIGHT, 2, 0),
                        p("lancer_front_row_shine", "Front Row Shine", "It dazzles even swords: many absorption hearts that re-form every few seconds.", PLATING, 2, 0)),
                List.of(a("lancer_comet_charge", "Comet Charge", "The big one: visor down, lance level, and then the brightest thing in the sky is coming along the ground.", DASH, 900, 4400)
                                .reach(24, 3.0).hurt(4.8, 8).foe(GLOW, 200, 0).shove(1.4).shape("STAR_MAGIC"),
                        a("lancer_the_chandelier_comes_down", "The Chandelier Comes Down", "It has hung in the hall of the sky for a thousand years. They cut the rope.", BURST, 780, 3500)
                                .reach(22, 8).hurt(4.0, 8).foe(BLIND, 100, 0).shape("CRYSTAL_FX1"),
                        a("lancer_last_ride_of_the_carousel", "Last Ride of the Carousel", "Six painted horses, one organ, no brakes.", NOVA, 720, 3200)
                                .reach(0, 10).hurt(3.6, 8).foe(NAUSEA, 120, 0).shove(1.0).shape("FX_SPIRIT_AURA")));
        return kit("celestial_lancer", Rank.UR, 0xFFF08AB4, "crystal lance First Light", "starlight, ribbons and a tournament in the sky", List.of(first, second, third, unique, ultimate),
                "minecraft:pink_tulip", "minecraft:sugar", "minecraft:amethyst_shard", "minecraft:cake");
    }
}

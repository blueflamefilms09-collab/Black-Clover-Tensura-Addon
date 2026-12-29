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
 * The six newer SSSR kits, 2 extras (passives only, the owner's wish: attacks belong to Uniques and Ultimates) + 1 unique + 1 ultimate each, with the big moves and ranges the owner approved (docs/owner/art/follower_rework/numbers_25.md). Original characters; every attack has a main shape no
 * other follower has (docs/owner/art/follower_rework/kits_sssr6.md).
 */
final class KitRowsSssr2 {
    private KitRowsSssr2() {}

    /** Abyss Harpooner (archer: a fish-hood with a glowing lure, a shoulder of ribs, a barbed harpoon on a chain). */
    static Kit abyssHarpooner() {
        Row first = extra("harpooner_eyes_for_the_dark_water", "Eyes for the Dark Water", "They stopped waiting for daylight at the first hundred fathoms: while this is on, the dark has nothing to hide.",
                p("harpooner_eyes_for_the_dark_water", "Eyes for the Dark Water", "Nobody lights a lamp down there: night vision.", NIGHT_SIGHT, 0, 0));
        Row second = extra("harpooner_old_salt", "Old Salt", "They have been under more often than up: while this is on, water is as good as air.",
                p("harpooner_old_salt", "Old Salt", "Breathes water like air.", GILLS, 0, 0));
        Row unique = unique("harpooner_what_the_deep_keeps", "What the Deep Keeps",
                "The sea gives back nothing, except to those who ask with a hook. One toggle wakes five passives together: Barnacled Hide (resistance), Sea Legs (speed), Reel Arms (strength ii), Cold Current (foes within six blocks wade as if through deep water) and Lure-Light (foes within twelve blocks glow). "
                        + "Seven actives wait on the wheel: Fathomtooth, Angler's Lamp, Drift Net, Diving Bell, Manta Ride, Reef in Bloom and Hook and Line.",
                List.of(p("harpooner_barnacled_hide", "Barnacled Hide", "Years of salt and shell: Resistance.", RESISTANCE, 0, 0),
                        p("harpooner_sea_legs", "Sea Legs", "Any ground stands stiller than a deck: Speed.", SWIFTNESS, 0, 0),
                        p("harpooner_reel_arms", "Reel Arms", "Arms that have pulled up worse than you: Strength II.", MIGHT, 1, 0),
                        p("harpooner_cold_current", "Cold Current", "Foes within six blocks wade as if through deep water.", AURA_SLOW, 0, 6),
                        p("harpooner_lure_light", "Lure-Light", "Nobody can look away from the little green light: foes within twelve blocks glow.", AURA_GLOW, 0, 12)),
                List.of(a("harpooner_fathomtooth", "Fathomtooth", "The harpoon flies out on its whole chain, through everything in a line, and the reel brings it home.", LINE, 150, 90)
                                .reach(22, 1.0).hurt(2.0, 4).foe(SLOW, 40, 1).shape("WATER_JAVELIN"),
                        a("harpooner_anglers_lamp", "Angler's Lamp", "The little light swims off on its own, foes look at it, and then they see what it is hanging from.", CONTROL, 170, 320)
                                .reach(16, 5).hurt(1.1, 8).foe(BLIND, 80, 0).shape("SHADOW_POOL"),
                        a("harpooner_drift_net", "Drift Net", "A great net with cork floats comes down over the spot, the line is pulled, and everyone in it slides together.", PULL, 190, 300)
                                .reach(18, 5.5).hurt(1.3, 8).foe(SLOW, 60, 2).shove(0.8).shape("THREAD_WEB"),
                        a("harpooner_diving_bell", "Diving Bell", "An old brass diving bell is let down over them: absorption hearts and Resistance II, and foes beside it are pushed off.", GUARD, 200, 460)
                                .reach(4, 4).own(RESIST, 180, 1).shove(0.6).shape("BUBBLE_FX1"),
                        a("harpooner_manta_ride", "Manta Ride", "A manta ray of dark water rises out of the ground under them and carries them through the foes.", DASH, 130, 150)
                                .reach(14, 2.0).hurt(1.4, 6).foe(SLOW, 40, 0).shape("WAVE_TSUNAMI"),
                        a("harpooner_reef_in_bloom", "Reef in Bloom", "The butt of the harpoon knocks on the sea floor, and a whole coral reef breaks out of the ground round them.", NOVA, 180, 240)
                                .reach(6, 6).hurt(1.6, 8).foe(FATIGUE, 80, 1).shape("CRYSTAL_FX1"),
                        a("harpooner_hook_and_line", "Hook and Line", "Somewhere far above someone is fishing. Up to four foes find out for what.", VOLLEY, 210, 220)
                                .reach(20, 0).hurt(1.5, 4).foe(LEVITATE, 30, 1).shape("CHAIN_FX2")));
        Row ultimate = ultimate("harpooner_the_sea_stands_up", "The Sea Stands Up",
                "Four fathoms of water over every field, for as long as they are angry. One toggle wakes two passives: Crushing Depth (weakness ii) and Second Breath (regeneration ii). Three actives wait on the wheel: Kraken's Anchor, Whalefall and The Wreck Sails Again.",
                List.of(p("harpooner_crushing_depth", "Crushing Depth", "The weight of the water lies on foes within eight blocks: Weakness II.", AURA_WEAK, 1, 8),
                        p("harpooner_second_breath", "Second Breath", "They have drowned once and did not care for it: Regeneration II.", REGENERATE, 1, 0)),
                List.of(a("harpooner_krakens_anchor", "Kraken's Anchor", "The big one: a ship's anchor falls on the spot, and what has been holding on to it since it sank drags everyone in.", PULL, 580, 1000)
                                .reach(20, 8).hurt(4.0, 8).foe(SLOW, 100, 2).shove(1.2).shape("WAVE_MAELSTROM"),
                        a("harpooner_whalefall", "Whalefall", "A whale as large as a church comes up out of the ground, hangs in the air for a breath, and falls on its side.", BURST, 520, 900)
                                .reach(18, 8).hurt(3.6, 8).foe(NAUSEA, 100, 0).shove(0.8).shape("WAVE_PEARL"),
                        a("harpooner_the_wreck_sails_again", "The Wreck Sails Again", "The front half of a drowned ship breaks out of the ground beside them and ploughs down the whole line under torn sails.", LINE, 480, 820)
                                .reach(24, 2.6).hurt(3.2, 8).shove(0.7).shape("STORM_FRONT")));
        return kit("abyss_harpooner", Rank.SSSR, 0xFF2FA592, "chained harpoon with a brass reel", "the deep sea", List.of(first, second, unique, ultimate),
                "minecraft:cod", "minecraft:heart_of_the_sea", "minecraft:glow_ink_sac", "minecraft:lead");
    }

    /** Stormcaller Regent (mage: an old ruler in red and gold, white hair that stands up in the storm, a thundercloud over the open hand). */
    static Kit stormcallerRegent() {
        Row first = extra("stormcaller_the_wind_holds_the_hem", "The Wind Holds the Hem", "A ruler does not fall. A ruler descends: while this is on, the wind sets them down softly.",
                p("stormcaller_the_wind_holds_the_hem", "The Wind Holds the Hem", "They come down when it suits them: Slow Falling.", FEATHER, 0, 0));
        Row second = extra("stormcaller_static_in_the_air", "Static in the Air", "The air itself holds on to your sleeves: while this is on, foes near them move slowly.",
                p("stormcaller_static_in_the_air", "Static in the Air", "Every hair stands up and every step sticks: foes within six blocks are slowed.", AURA_SLOW, 0, 6));
        Row unique = unique("stormcaller_thunder_on_loan", "Thunder on Loan",
                "The sky borrowed it. The Regent keeps the books. One toggle wakes five passives together: Earthed (resistance), Tailwind (speed), Charged Blood (strength ii), Weather Eye (night vision) and Cold Drizzle (foes within six blocks are weakened). "
                        + "Seven actives wait on the wheel: First Strike, A Cloud Each, Kettledrum March, Gilded Cage, Cloud Carriage, The Weathercock Turns and Kite and Key.",
                List.of(p("stormcaller_earthed", "Earthed", "Whatever hits them goes into the ground: Resistance.", RESISTANCE, 0, 0),
                        p("stormcaller_tailwind", "Tailwind", "The wind knows who to push: Speed.", SWIFTNESS, 0, 0),
                        p("stormcaller_charged_blood", "Charged Blood", "A small storm in every vein: Strength II.", MIGHT, 1, 0),
                        p("stormcaller_weather_eye", "Weather Eye", "They have seen darker clouds: night vision.", NIGHT_SIGHT, 0, 0),
                        p("stormcaller_cold_drizzle", "Cold Drizzle", "Wet to the bone: foes within six blocks are weakened.", AURA_WEAK, 0, 6)),
                List.of(a("stormcaller_first_strike", "First Strike", "The sceptre asks, the sky answers: one stroke on one spot, and a tree of glass stands where it hit.", BURST, 160, 100)
                                .reach(20, 3).hurt(2.1, 6).shape("LIGHTNING_SPEAR"),
                        a("stormcaller_a_cloud_each", "A Cloud Each", "The cloud over the hand comes apart into small ones. Everybody gets one of their own.", VOLLEY, 200, 200)
                                .reach(20, 0).hurt(1.5, 4).foe(SLOW, 40, 1).shape("STORM_CLOUD"),
                        a("stormcaller_kettledrum_march", "Kettledrum March", "Six drums of the sky hang in the air round them. One roll, one beat, and the ground jumps.", NOVA, 190, 230)
                                .reach(6.5, 6.5).hurt(1.6, 8).shove(0.7).shape("SOUND_FX2"),
                        a("stormcaller_gilded_cage", "Gilded Cage", "A tall golden bird cage closes round them. Lightning may sit on it as long as it likes: absorption hearts and Resistance II.", GUARD, 200, 470)
                                .reach(4, 4).own(RESIST, 180, 1).shove(0.6).shape("LIGHTNINGFX_ZONE"),
                        a("stormcaller_cloud_carriage", "Cloud Carriage", "Two horses of thundercloud, one red and gold carriage, and nobody asks them to stop.", DASH, 130, 160)
                                .reach(15, 2.0).hurt(1.4, 6).shove(0.5).shape("WIND_EMPEROR"),
                        a("stormcaller_the_weathercock_turns", "The Weathercock Turns", "A golden weathercock grows out of the spot and cannot make up its mind. Foes under it no longer know which way is forward.", CONTROL, 170, 330)
                                .reach(16, 5.5).hurt(1.1, 8).foe(NAUSEA, 100, 0).shape("WIND_GALE"),
                        a("stormcaller_kite_and_key", "Kite and Key", "A red kite, a wet string, a small key. The lightning only has to follow the string.", LINE, 190, 170)
                                .reach(22, 1.4).hurt(1.8, 6).foe(GLOW, 60, 0).shape("LIGHTNINGFX_BURST")));
        Row ultimate = ultimate("stormcaller_the_sky_kneels", "The Sky Kneels",
                "It was a long discussion. The sky gave in first. One toggle wakes two passives: Crown of Static (absorption hearts that re-form every few seconds) and Red Sky at Morning (foes within sixteen blocks glow). Three actives wait on the wheel: Coronation Storm, Thrown by Hand and Throne of Weather.",
                List.of(p("stormcaller_crown_of_static", "Crown of Static", "Small lightning walks round their head: absorption hearts that re-form every few seconds.", PLATING, 1, 0),
                        p("stormcaller_red_sky_at_morning", "Red Sky at Morning", "You were warned: foes within sixteen blocks glow.", AURA_GLOW, 0, 16)),
                List.of(a("stormcaller_coronation_storm", "Coronation Storm", "The big one: a crown of lightning as wide as a town square is set down on the spot they aim at.", BURST, 600, 1100)
                                .reach(20, 8).hurt(4.2, 8).foe(SLOW, 80, 2).shove(0.6).shape("LIGHTNING_GOD"),
                        a("stormcaller_thrown_by_hand", "Thrown by Hand", "A hand of thundercloud reaches out of the sky, picks up a bolt, and throws it down the line like a spear.", LINE, 500, 850)
                                .reach(24, 1.8).hurt(3.6, 6).foe(BLIND, 40, 0).shape("LIGHTNING_FIEND"),
                        a("stormcaller_throne_of_weather", "Throne of Weather", "Steps of cloud, a throne on top, and a carpet of sheet lightning that rolls down over everyone below.", NOVA, 470, 780)
                                .reach(8, 8).hurt(3.1, 8).foe(FATIGUE, 100, 1).shove(1.0).shape("STORM_FRONT")));
        return kit("stormcaller_regent", Rank.SSSR, 0xFF8FB8FF, "forked lightning sceptre", "weather and lightning", List.of(first, second, unique, ultimate),
                "minecraft:lightning_rod", "minecraft:copper_ingot", "minecraft:feather", "minecraft:gold_ingot");
    }

    /** Phoenix Vestal (healer: a red and white silk gown, a golden bowl in both hands, a small phoenix of golden fire in it). */
    static Kit phoenixVestal() {
        Row first = extra("vestal_quick_little_wings", "Quick Little Wings", "It is hard to be late with a phoenix pulling at the sleeve: while this is on their steps are light and quick.",
                p("vestal_quick_little_wings", "Quick Little Wings", "The bird is always one roof ahead: Speed.", SWIFTNESS, 0, 0));
        Row second = extra("vestal_never_quite_cold", "Never Quite Cold", "Sit down, it is still warm: while this is on, friends close by slowly regenerate.",
                p("vestal_never_quite_cold", "Never Quite Cold", "Friends within eight blocks slowly regenerate.", AURA_ALLY_REGEN, 0, 8));
        Row unique = unique("vestal_the_fire_that_keeps_house", "The Fire That Keeps House",
                "A fire that is looked after every day never has to burn anything down. It can, though. One toggle wakes five passives together: Embers Under Ash (regeneration ii), Silk That Will Not Burn (fire resistance), Temple Calm (resistance), Feather Hem (slow falling) and Heavy Incense (foes within seven blocks are weakened). "
                        + "Seven actives wait on the wheel: House Call, Burnt Offerings, Temple Censer, Burning Sleeves, Lifted by the Shoulders, Eggshell and Sky Lanterns.",
                List.of(p("vestal_embers_under_ash", "Embers Under Ash", "Under the ash it is always glowing: Regeneration II.", REGENERATE, 1, 0),
                        p("vestal_silk_that_will_not_burn", "Silk That Will Not Burn", "Washed in flames since the first day: Fire Resistance.", FIREPROOF, 0, 0),
                        p("vestal_temple_calm", "Temple Calm", "It is hard to hit someone so quiet: Resistance.", RESISTANCE, 0, 0),
                        p("vestal_feather_hem", "Feather Hem", "The gown remembers it was wings: Slow Falling.", FEATHER, 0, 0),
                        p("vestal_heavy_incense", "Heavy Incense", "Sweet smoke and tired arms: foes within seven blocks are weakened.", AURA_WEAK, 0, 7)),
                List.of(a("vestal_house_call", "House Call", "The phoenix leaves its bowl, visits every friend close by, and leaves one warm feather with each.", HEAL, 200, 300)
                                .reach(0, 8).heal(18).own(REGEN, 80, 0).shape("BLOOM_HEAL"),
                        a("vestal_burnt_offerings", "Burnt Offerings", "Long red paper strips with golden writing fly out, lay themselves on up to four foes, and burn from the bottom up.", VOLLEY, 180, 190)
                                .reach(18, 0).hurt(1.2, 4).foe(BURN, 80, 0).shape("SKILL_HOLY_FIRE"),
                        a("vestal_temple_censer", "Temple Censer", "A bronze censer on three legs stands down at the spot, and the smoke that rolls out makes every arm heavy.", CONTROL, 170, 330)
                                .reach(15, 5.5).hurt(1.1, 8).foe(WEAK, 120, 1).shape("SMOKE_FX1"),
                        a("vestal_burning_sleeves", "Burning Sleeves", "The white sleeves swing out wide, one after the other, and what leaves their hems is not silk any more.", CONE, 170, 150)
                                .reach(7, 3).hurt(1.4, 6).foe(BURN, 80, 0).shape("FLAMEFX_CAST"),
                        a("vestal_lifted_by_the_shoulders", "Lifted by the Shoulders", "The phoenix grows, takes them carefully by the shoulders, and sets them down somewhere better.", DASH, 130, 170)
                                .reach(13, 1.8).hurt(1.2, 6).foe(BURN, 60, 0).shape("WING_FX2"),
                        a("vestal_eggshell", "Eggshell", "A golden egg with painted patterns closes round them: absorption hearts and Resistance II, and foes are pushed off when it hatches.", GUARD, 200, 480)
                                .reach(4.5, 4.5).own(RESIST, 180, 1).shove(0.5).shape("DIVINE_HALO"),
                        a("vestal_sky_lanterns", "Sky Lanterns", "One paper lantern goes up for every friend, and whoever has a light to walk under hits harder: Strength II.", BUFF, 160, 440)
                                .reach(0, 7).own(STRENGTH, 200, 1).shape("LIGHT_FLARE")));
        Row ultimate = ultimate("vestal_ash_is_only_a_pause", "Ash Is Only a Pause",
                "They have been to the end of the song. There is a second verse. One toggle wakes two passives: Second Sunrise (absorption hearts that re-form every few seconds) and Open House (friends within ten blocks regenerate faster). Three actives wait on the wheel: Ashes Sing Again, Nest of a Thousand Years and Seven Tail Feathers.",
                List.of(p("vestal_second_sunrise", "Second Sunrise", "It gets light again: absorption hearts that re-form every few seconds.", PLATING, 1, 0),
                        p("vestal_open_house", "Open House", "There is room at the fire: friends within ten blocks regenerate faster.", AURA_ALLY_REGEN, 1, 10)),
                List.of(a("vestal_ashes_sing_again", "Ashes Sing Again", "The big one: the phoenix burns down to ash in the bowl. Then the ash begins to hum.", HEAL, 550, 1000)
                                .reach(0, 10).heal(35).own(REGEN, 200, 1).shape("FX_SPIRIT_OVERDRIVE"),
                        a("vestal_nest_of_a_thousand_years", "Nest of a Thousand Years", "Golden branches weave a nest as wide as a house round the foes. It has burned every thousand years, and today is the day.", BURST, 500, 900)
                                .reach(17, 7).hurt(3.1, 8).foe(BURN, 140, 1).shape("FX_FIRE_ERUPTION"),
                        a("vestal_seven_tail_feathers", "Seven Tail Feathers", "The great bird passes low over the line, and its seven tail feathers are laid down over everyone like brush strokes.", LINE, 470, 800)
                                .reach(22, 2.2).hurt(3.0, 8).foe(BURN, 100, 0).shape("FIRE_WILD")));
        return kit("phoenix_vestal", Rank.SSSR, 0xFFF2A23A, "golden bowl with a living phoenix", "temple fire", List.of(first, second, unique, ultimate),
                "minecraft:golden_apple", "minecraft:candle", "minecraft:red_dye", "minecraft:blaze_rod");
    }

    /** Obsidian Juggernaut (tank: a body of black volcanic glass with lava in the cracks, one fist as wide as the body). */
    static Kit obsidianJuggernaut() {
        Row first = extra("juggernaut_kiln_haze", "Kiln Haze", "Stand close and your arms go heavy, then your thoughts: while this is on, the heat wears down everyone near them.",
                p("juggernaut_kiln_haze", "Kiln Haze", "The air shakes with heat: foes within five blocks are weakened.", AURA_WEAK, 0, 5));
        Row second = extra("juggernaut_still_warm_inside", "Still Warm Inside", "They were poured, not born: while this is on, fire and lava cannot hurt them.",
                p("juggernaut_still_warm_inside", "Still Warm Inside", "Fire and lava are home: Fire Resistance.", FIREPROOF, 0, 0));
        Row unique = unique("juggernaut_glass_remembers_the_fire", "Glass Remembers the Fire",
                "Everything black and hard about them was once bright and soft, and it has not forgotten. One toggle wakes five passives together: Thick Panes (resistance ii), Hairline Cracks (absorption hearts that re-form every few seconds), Slow to Cool (foes within four blocks catch fire), Heavy Tread (foes within five blocks are slowed) and Open Shackle (strength). "
                        + "Seven actives wait on the wheel: Kilnfist, Aim at Me, Broken Shackles, Blown Glass, Red River Road, Thin Crust and Lava Bomb.",
                List.of(p("juggernaut_thick_panes", "Thick Panes", "A hand of glass on every side: Resistance II.", RESISTANCE, 1, 0),
                        p("juggernaut_hairline_cracks", "Hairline Cracks", "They close by themselves: absorption hearts that re-form every few seconds.", PLATING, 1, 0),
                        p("juggernaut_slow_to_cool", "Slow to Cool", "Foes within four blocks catch fire.", AURA_BURN, 0, 4),
                        p("juggernaut_heavy_tread", "Heavy Tread", "The ground gives way first: foes within five blocks are slowed.", AURA_SLOW, 0, 5),
                        p("juggernaut_open_shackle", "Open Shackle", "The chain broke, the arm did not: Strength.", MIGHT, 0, 0)),
                List.of(a("juggernaut_kilnfist", "Kilnfist", "The fist is heated until it runs, then thrown forward: molten glass flies out and freezes in the air.", CONE, 150, 110)
                                .reach(6, 3).hurt(1.6, 6).foe(BURN, 80, 0).shove(0.6).shape("FIRE_BURST"),
                        a("juggernaut_aim_at_me", "Aim at Me", "The chest opens like the door of a kiln. Nobody within seven blocks can look at anything else.", CONTROL, 160, 300)
                                .reach(0, 7).hurt(1.1, 8).foe(WEAK, 120, 1).shape("HERCULES_ROAR"),
                        a("juggernaut_broken_shackles", "Broken Shackles", "The gold shackles they broke long ago still do as they are told: they snap shut round the foes, and he pulls.", PULL, 190, 290)
                                .reach(15, 5.5).hurt(1.3, 8).foe(SLOW, 60, 2).shove(1.0).shape("CHAIN_FX3"),
                        a("juggernaut_blown_glass", "Blown Glass", "A glowing bubble of glass is blown round them and their friends. It cools to a smoky black shell, and it does not break before it should.", GUARD, 210, 470)
                                .reach(4.5, 4.5).own(RESIST, 200, 1).shove(0.8).shape("GLASS_FX1"),
                        a("juggernaut_red_river_road", "Red River Road", "Shoulder first, no hurry, no stopping: behind them the ground is a river of lava.", DASH, 120, 170)
                                .reach(11, 2.2).hurt(1.2, 6).foe(BURN, 80, 0).shove(0.7).shape("EARTH_RAMPAGE"),
                        a("juggernaut_thin_crust", "Thin Crust", "One stamp. The ground round them turns out to be a very thin sheet of black glass over a very deep fire.", NOVA, 180, 240)
                                .reach(6.5, 6.5).hurt(1.3, 8).foe(SLOW, 80, 1).shape("HERCULES_TREMOR"),
                        a("juggernaut_lava_bomb", "Lava Bomb", "A crystal is broken off the back, kneaded round, and thrown in a high arc. It bakes on the way.", BURST, 200, 230)
                                .reach(18, 4.5).hurt(1.7, 8).foe(BURN, 100, 0).shape("EARTHFAM_BURST")));
        Row ultimate = ultimate("juggernaut_the_mountain_under_the_skin", "The Mountain Under the Skin",
                "Take away the glass and there is a mountain in there, and it is not asleep. One toggle wakes two passives: Walking Volcano (foes within seven blocks burn) and Heart of the Kiln (regeneration ii). Three actives wait on the wheel: Glass Mountain Fist, Curtain of Fire Fountains and Seven Black Pillars.",
                List.of(p("juggernaut_walking_volcano", "Walking Volcano", "Foes within seven blocks burn.", AURA_BURN, 1, 7),
                        p("juggernaut_heart_of_the_kiln", "Heart of the Kiln", "It never goes out: Regeneration II.", REGENERATE, 1, 0)),
                List.of(a("juggernaut_glass_mountain_fist", "Glass Mountain Fist", "The big one: the fist goes up as a fist and comes down as a mountain. Everyone at its foot is thrown away.", BURST, 550, 1000)
                                .reach(12, 8).hurt(3.0, 8).foe(SLOW, 100, 2).shove(1.6).shape("FX_SPIRIT_CATACLYSM"),
                        a("juggernaut_curtain_of_fire_fountains", "Curtain of Fire Fountains", "A crack opens along the whole line, and out of it stands a curtain of lava fountains, one higher than the other.", LINE, 500, 860)
                                .reach(22, 2.2).hurt(3.2, 8).foe(BURN, 140, 1).shape("EARTH_FISSURE"),
                        a("juggernaut_seven_black_pillars", "Seven Black Pillars", "Seven pillars of black glass come up round them and all friends close by. Nobody behind them falls today: absorption hearts and Resistance II.", GUARD, 470, 900)
                                .reach(8, 8).own(RESIST, 240, 1).shove(1.2).shape("BOSS_STONE_COLUMN")));
        return kit("obsidian_juggernaut", Rank.SSSR, 0xFFFF7A1E, "one giant fist of volcanic glass", "lava and glass", List.of(first, second, unique, ultimate),
                "minecraft:obsidian", "minecraft:magma_block", "minecraft:glass", "minecraft:flint");
    }

    /** Shadow Ronin (warrior: black kimono, a broken demon mask at the side of the head, one shoulder guard, one plain good sword). */
    static Kit shadowRonin() {
        Row first = extra("ronin_roof_to_roof", "Roof to Roof", "The gate was locked, the wall was not: while this is on they jump like someone who owes rent.",
                p("ronin_roof_to_roof", "Roof to Roof", "Tiles, moonlight, no sound: Jump Boost II.", LEAPING, 1, 0));
        Row second = extra("ronin_masterless", "Masterless", "No house, no banner, no one to be late for: while this is on they are quicker than their shadow.",
                p("ronin_masterless", "Masterless", "Nobody to walk behind: Speed II.", SWIFTNESS, 1, 0));
        Row unique = unique("ronin_no_master_no_shadow", "No Master, No Shadow",
                "The shadow had a master once. They split the work since then. One toggle wakes five passives together: Wind in the Grass (strength ii), Straw Sandals (slow falling), Half a Smile (foes within six blocks are weakened), Old Scars (slow regeneration) and Lantern Eyes (night vision). "
                        + "Seven actives wait on the wheel: Half a Moon, Tall Grass, The Shadow Leaves First, The Mask Mends, Five Cuts, One Sound, Bamboo Waits and Lilies at the Roadside.",
                List.of(p("ronin_wind_in_the_grass", "Wind in the Grass", "It bends, it does not break: Strength II.", MIGHT, 1, 0),
                        p("ronin_straw_sandals", "Straw Sandals", "You hear nothing when they land: Slow Falling.", FEATHER, 0, 0),
                        p("ronin_half_a_smile", "Half a Smile", "It makes people unsure: foes within six blocks are weakened.", AURA_WEAK, 0, 6),
                        p("ronin_old_scars", "Old Scars", "They close quicker every time: slow regeneration.", REGENERATE, 0, 0),
                        p("ronin_lantern_eyes", "Lantern Eyes", "Pale gold, and awake: night vision.", NIGHT_SIGHT, 0, 0)),
                List.of(a("ronin_half_a_moon", "Half a Moon", "A red moon rises behind them. It is drawn, it is put away again, and the moon is in two halves.", CONE, 160, 90)
                                .reach(6.5, 3).hurt(2.2, 6).foe(GLOW, 60, 0).shape("BLOOD_CRESCENT"),
                        a("ronin_tall_grass", "Tall Grass", "A field of black pampas grass stands at the spot, higher than a man. Something is walking in it.", CONTROL, 150, 300)
                                .reach(15, 6).hurt(1.1, 8).foe(BLIND, 80, 0).shape("SHADOW_POOL"),
                        a("ronin_the_shadow_leaves_first", "The Shadow Leaves First", "Their shadow walks off without them, through the foes. They arrive where it stands.", DASH, 120, 110)
                                .reach(14, 1.8).hurt(1.6, 6).foe(SLOW, 30, 1).shape("SHADOW_POOL"),
                        a("ronin_the_mask_mends", "The Mask Mends", "The broken demon mask grows whole and large before them, and whoever stands near takes a step back.", GUARD, 180, 440)
                                .reach(4, 4).own(RESIST, 160, 0).shove(0.8).shape("GREED_AWAKEN"),
                        a("ronin_five_cuts_one_sound", "Five Cuts, One Sound", "They are gone for one blink. Then every foe has one stroke of ink on them, and all of them hurt at the same time.", VOLLEY, 200, 180)
                                .reach(18, 0).hurt(1.8, 5).foe(WITHER, 60, 0).shape("DARK_SLASH_BLADE"),
                        a("ronin_bamboo_waits", "Bamboo Waits", "A row of bamboo shoots up along the line. It stands just long enough to be cut.", LINE, 170, 130)
                                .reach(18, 1.6).hurt(1.9, 6).shape("DARK_THRUST"),
                        a("ronin_lilies_at_the_roadside", "Lilies at the Roadside", "The sword is drawn once through the ground round them, and red spider lilies come up where it passed.", NOVA, 180, 220)
                                .reach(6, 6).hurt(1.5, 8).foe(WITHER, 80, 0).shape("BLOOD_ARCS")));
        Row ultimate = ultimate("ronin_the_road_ends_here", "The Road Ends Here",
                "For somebody, it does. One toggle wakes two passives: Nothing to Lose (absorption hearts that re-form every few seconds) and Grave Wind (foes within seven blocks are slowed badly). Three actives wait on the wheel: One Breath, One Cut, The Shadow Draws Too and Thousand Gates.",
                List.of(p("ronin_nothing_to_lose", "Nothing to Lose", "It makes them hard to hurt: absorption hearts that re-form every few seconds.", PLATING, 1, 0),
                        p("ronin_grave_wind", "Grave Wind", "A cold wind at knee height: foes within seven blocks are slowed badly.", AURA_SLOW, 1, 7)),
                List.of(a("ronin_one_breath_one_cut", "One Breath, One Cut", "The big one: one breath in. One cut, along one line, to the horizon. One breath out.", LINE, 560, 960)
                                .reach(24, 2.0).hurt(4.5, 8).shape("DARK_SLASH_DIMENSION"),
                        a("ronin_the_shadow_draws_too", "The Shadow Draws Too", "At the spot the ground becomes black water, and out of it stands their shadow, tall as a tower, and draws when they draw.", BURST, 520, 880)
                                .reach(16, 7).hurt(3.8, 8).foe(BLIND, 60, 0).shape("DARK_BLACK_MOON"),
                        a("ronin_thousand_gates", "Thousand Gates", "Gate behind gate stands along the way. They walk through all of them, and at every gate there is one cut.", DASH, 470, 760)
                                .reach(20, 2.4).hurt(3.3, 8).foe(WITHER, 80, 1).shape("DARK_SLASH_AVIDYA")));
        return kit("shadow_ronin", Rank.SSSR, 0xFFB23030, "katana Moonset", "shadow and red moonlight", List.of(first, second, unique, ultimate),
                "minecraft:ink_sac", "minecraft:bamboo", "minecraft:paper", "minecraft:iron_sword");
    }

    /** Starforge Artificer (mage: a laughing smith with white and orange dreadlocks, one forge arm, a hammer with a star turning in it, a star-anvil on the back). */
    static Kit starforgeArtificer() {
        Row first = extra("artificer_burned_once_already", "Burned Once Already", "They know what hot feels like and were not impressed: while this is on, fire leaves them alone.",
                p("artificer_burned_once_already", "Burned Once Already", "Fire had its turn: Fire Resistance.", FIREPROOF, 0, 0));
        Row second = extra("artificer_forge_arm", "Forge Arm", "It was a bad accident and a very good idea: while this is on the forge arm does everything faster.",
                p("artificer_forge_arm", "Forge Arm", "Copper, night steel and a small furnace: Haste II.", QUICKHANDS, 1, 0));
        Row unique = unique("artificer_caged_morning", "Caged Morning",
                "There is a star in the hammer. It is not locked in. It likes the work. One toggle wakes five passives together: Star in the Chest (slow regeneration), Copper Bindings (resistance), Bright Idea (night vision), Hammer Song (strength ii) and Glow of the Forge (foes within twelve blocks glow). "
                        + "Seven actives wait on the wheel: Struck While Hot, Lucky Iron, The Quenching Trough, Drawn Wire, Pocket Observatory, Bellows Jump and Big Tongs.",
                List.of(p("artificer_star_in_the_chest", "Star in the Chest", "It keeps ticking over: slow regeneration.", REGENERATE, 0, 0),
                        p("artificer_copper_bindings", "Copper Bindings", "Riveted by someone who knows how: Resistance.", RESISTANCE, 0, 0),
                        p("artificer_bright_idea", "Bright Idea", "They usually come at three in the morning: night vision.", NIGHT_SIGHT, 0, 0),
                        p("artificer_hammer_song", "Hammer Song", "Everything is easier in time: Strength II.", MIGHT, 1, 0),
                        p("artificer_glow_of_the_forge", "Glow of the Forge", "Nothing hides in good working light: foes within twelve blocks glow.", AURA_GLOW, 0, 12)),
                List.of(a("artificer_struck_while_hot", "Struck While Hot", "One blow on the anvil nobody sees, and the sparks that fly off are very small stars.", CONE, 160, 100)
                                .reach(7, 3).hurt(1.9, 6).foe(BURN, 60, 0).shape("STAR_NODE"),
                        a("artificer_lucky_iron", "Lucky Iron", "Four horseshoes, still glowing, thrown for luck. Not theirs.", VOLLEY, 180, 170)
                                .reach(18, 0).hurt(1.5, 4).foe(FATIGUE, 60, 1).shape("WEAPON_CONSTRUCTS"),
                        a("artificer_the_quenching_trough", "The Quenching Trough", "A wooden trough full of night water, one piece of white-hot star, and a great deal of steam.", CONTROL, 170, 320)
                                .reach(15, 5.5).hurt(1.2, 8).foe(SLOW, 100, 2).shape("SMOKE_FX1"),
                        a("artificer_drawn_wire", "Drawn Wire", "A lump of star, a plate with a hole in it, and a good pull: the wire that comes out goes through everything.", LINE, 190, 150)
                                .reach(21, 1.2).hurt(1.8, 6).foe(BURN, 60, 0).shape("STAR_LANCE"),
                        a("artificer_pocket_observatory", "Pocket Observatory", "A copper dome closes over them. There is a small night sky inside, and it is very hard to get in: absorption hearts and Resistance II.", GUARD, 200, 470)
                                .reach(4.5, 4.5).own(RESIST, 180, 1).shove(0.6).shape("MERCURY_DOME"),
                        a("artificer_bellows_jump", "Bellows Jump", "A very large pair of bellows, one good jump on it, and off they go.", DASH, 120, 150)
                                .reach(14, 1.8).hurt(1.4, 6).foe(BURN, 60, 0).shape("FLAMEFX_BURST"),
                        a("artificer_big_tongs", "Big Tongs", "Tongs as long as a tree come down from above, take hold of the spot, and hold it still.", BURST, 200, 210)
                                .reach(17, 4).hurt(1.9, 8).foe(SLOW, 60, 2).shape("IRON_FX2")));
        Row ultimate = ultimate("artificer_i_forged_this_star", "I Forged This Star",
                "And that one. And the one over there, but that was practice. One toggle wakes two passives: Endless Heat (absorption hearts that re-form) and Second Dawn (foes within six blocks burn). Three actives wait on the wheel: A Star on the Anvil, The Bull Steps Down and Pour the Night.",
                List.of(p("artificer_endless_heat", "Endless Heat", "Freshly plated every few seconds: absorption hearts that re-form.", PLATING, 1, 0),
                        p("artificer_second_dawn", "Second Dawn", "It gets rather warm next to them: foes within six blocks burn.", AURA_BURN, 0, 6)),
                List.of(a("artificer_a_star_on_the_anvil", "A Star on the Anvil", "The big one: a star is taken out of the sky, laid on the anvil, and hit three times. The third time it answers.", BURST, 600, 1100)
                                .reach(18, 8).hurt(4.3, 8).foe(BURN, 140, 1).shove(0.8).shape("STAR_DOME"),
                        a("artificer_the_bull_steps_down", "The Bull Steps Down", "Nine rivets go into the sky, lines run from one to the other, and the bull they make lowers its head and comes down.", LINE, 500, 850)
                                .reach(24, 2.4).hurt(3.7, 8).foe(NAUSEA, 60, 0).shove(1.2).shape("STAR_CONJ"),
                        a("artificer_pour_the_night", "Pour the Night", "A crucible as big as a room tips over, and what runs out of it was a night sky a moment ago.", BURST, 470, 800)
                                .reach(17, 7).hurt(3.4, 8).foe(BURN, 120, 0).shape("STAR_WHIP")));
        return kit("starforge_artificer", Rank.SSSR, 0xFFFFB347, "hammer with a caged star", "star fire and metal", List.of(first, second, unique, ultimate),
                "minecraft:anvil", "minecraft:nether_star", "minecraft:copper_ingot", "minecraft:firework_star");
    }
}

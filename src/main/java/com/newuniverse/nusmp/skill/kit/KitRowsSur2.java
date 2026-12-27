package com.newuniverse.nusmp.skill.kit;

import com.newuniverse.nusmp.skill.kit.KitSpec.Kit;
import com.newuniverse.nusmp.skill.kit.KitSpec.Rank;
import com.newuniverse.nusmp.skill.kit.KitSpec.Row;

import java.util.List;

import static com.newuniverse.nusmp.skill.kit.KitCatalog.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.Arch.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.Eff.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.PKind.*;

/** The five newer SUR cards: 4 extras, 2 uniques and 2 ultimates each. Designs in KIT.md of each card, numbers the owner approved in group1_numbers.md (docs/owner/art/follower_rework). */
final class KitRowsSur2 {
    private KitRowsSur2() {}

    /** World-Tree Guardian (tank): bark body, a small forest and waterfalls on the shoulders, a slice of the World-Tree as shield. Roots hold, year rings protect, the river heals. */
    static Kit worldTreeGuardian() {
        Row fist = extra("wtree_elderroot_fist", "Elderroot Fist",
                "The root hand opens, shoots forward and shoves the foes in front away.",
                a("wtree_elderroot_fist", "Elderroot Fist", "A burst of roots that hits and shoves the foes in front.", CONE, 100, 170)
                        .reach(6, 3).hurt(1.0, 6).shove(1.0).shape("BLOOM_STRIKE"));
        Row hold = extra("wtree_rootbound_hold", "Rootbound Hold",
                "Roots climb out of the ground at one spot and pull at the legs of the foes there.",
                a("wtree_rootbound_hold", "Rootbound Hold", "A cage of roots: the foes at one spot can hardly move.", CONTROL, 150, 340)
                        .reach(16, 2.5).hurt(0.4, 6).foe(SLOW, 60, 4).shape("BLOOM_CAGE"));
        Row mantle = extra("wtree_moss_mantle", "Moss Mantle",
                "A thick coat of moss and bark takes the next blows and pushes close foes away.",
                a("wtree_moss_mantle", "Moss Mantle", "Moss and bark: absorption hearts, and close foes are pushed off.", GUARD, 170, 420)
                        .reach(2.5, 2.5).hurt(0, 1).shove(0.6).shape("BLOOM_COAT"));
        Row gift = extra("wtree_saplings_gift", "Sapling's Gift",
                "A sapling opens between friends, and what it bears closes their wounds.",
                a("wtree_saplings_gift", "Sapling's Gift", "A blooming sapling heals them and allies close by.", HEAL, 170, 440)
                        .reach(0, 6).heal(25).shape("BLOOM_HEAL"));
        Row rings = unique("wtree_thousandfold_rings", "Thousandfold Rings",
                "Every year they stood is a ring, and every ring is a wall. One toggle wakes eight passives together: Heartwood Plate, Deep Roots, Slow Sap, Forest on the Shoulder, Bramble Ground, Ringed Strength, Drinks the Rain and Wet Bark. "
                        + "Seven actives wait on the wheel: Year-Ring Wall, River Cleave, Skipping Slice, Felling Blow, Root Drag, Canopy Rest and the domain Grove Without Axes.",
                List.of(p("wtree_heartwood_plate", "Heartwood Plate", "Old heartwood catches the first blows: absorption hearts.", PLATING, 2, 0),
                        p("wtree_deep_roots", "Deep Roots", "Rooted deep, every hit lands softer: Resistance II.", RESISTANCE, 1, 0),
                        p("wtree_slow_sap", "Slow Sap", "Sap closes the cracks, slowly and always: Regeneration.", REGENERATE, 0, 0),
                        p("wtree_forest_on_the_shoulder", "Forest on the Shoulder", "Allies within eight blocks of the little forest recover.", AURA_ALLY_REGEN, 0, 8),
                        p("wtree_bramble_ground", "Bramble Ground", "Brambles catch the feet of foes within five blocks.", AURA_SLOW, 0, 5),
                        p("wtree_ringed_strength", "Ringed Strength", "A thousand years of growth stand behind every strike: Strength.", MIGHT, 0, 0),
                        p("wtree_drinks_the_rain", "Drinks the Rain", "Breathes under water as a root does: water breathing.", GILLS, 0, 0),
                        p("wtree_wet_bark", "Wet Bark", "The waterfalls keep the bark too wet to burn: fire resistance.", FIREPROOF, 0, 0)),
                List.of(a("wtree_year_ring_wall", "Year-Ring Wall", "The rings of the World-Tree lock into a wall: absorption hearts, Resistance II, and close foes are shoved back.", GUARD, 230, 460)
                                .reach(4, 4).hurt(0, 1).shove(0.8).own(RESIST, 100, 1).shape("TREE_FX2"),
                        a("wtree_river_cleave", "River Cleave", "The river leaves the shield and cuts a straight line through the foes.", LINE, 170, 300)
                                .reach(22, 1.4).hurt(1.6, 6).shape("WATERFX_CAST"),
                        a("wtree_skipping_slice", "Skipping Slice", "Thin slices of wood fly out and hit up to four foes.", VOLLEY, 120, 220)
                                .reach(20, 0).hurt(0.9, 4).shape("TREE_FX1"),
                        a("wtree_felling_blow", "Felling Blow", "The shield comes down like a falling trunk and knocks back the foes around.", NOVA, 220, 420)
                                .reach(0, 6).hurt(1.8, 8).shove(1.3).shape("HERCULES_TREMOR"),
                        a("wtree_root_drag", "Root Drag", "Roots grab the foes round one spot, pull them together and slow them.", PULL, 200, 460)
                                .reach(18, 7).hurt(0.6, 8).foe(SLOW, 40, 1).shove(0.9).shape("BLOOM_GARDEN"),
                        a("wtree_canopy_rest", "Canopy Rest", "Under these branches allies within ten blocks are harder to hurt: Resistance II.", BUFF, 210, 800)
                                .reach(0, 10).own(RESIST, 160, 1).shape("VINE_FX2"),
                        a("wtree_grove_without_axes", "Grove Without Axes", "The domain: old growth closes round the field. Foes inside are struck once and slowed hard.", CONTROL, 400, 2180)
                                .reach(0, 12).hurt(0.4, 8).foe(SLOW, 260, 2).shape("BLOOM_THICKET")));
        Row canopy = unique("wtree_keeper_of_the_canopy", "Keeper of the Canopy",
                "The crown sees far and drops what it no longer needs. One toggle wakes five passives together: Leaf Sense, Walking Grove, Sunlit Crown, Owl Hours and Pollen Haze. "
                        + "Five actives wait on the wheel: Antler Charge, Falling Bough, Thornwood Volley, Shoulder Falls and Grudge Seed.",
                List.of(p("wtree_leaf_sense", "Leaf Sense", "The leaves feel every step: foes within fourteen blocks show through walls.", AURA_GLOW, 0, 14),
                        p("wtree_walking_grove", "Walking Grove", "The root feet stride faster than anyone expects: Speed.", SWIFTNESS, 0, 0),
                        p("wtree_sunlit_crown", "Sunlit Crown", "Light in the crown makes the hands quick: Haste.", QUICKHANDS, 0, 0),
                        p("wtree_owl_hours", "Owl Hours", "The owls in the boughs lend their eyes at night: night vision.", NIGHT_SIGHT, 0, 0),
                        p("wtree_pollen_haze", "Pollen Haze", "Heavy pollen tires foes within five blocks: they grow weak.", AURA_WEAK, 0, 5)),
                List.of(a("wtree_antler_charge", "Antler Charge", "Head down through the ranks: the crown of boughs hits and shoves every foe on the way.", DASH, 140, 300)
                                .reach(12, 2.5).hurt(1.1, 6).shove(1.0).shape("EARTH_RAMPAGE"),
                        a("wtree_falling_bough", "Falling Bough", "A heavy branch crashes down on the spot in sight.", BURST, 210, 380)
                                .reach(22, 4.5).hurt(1.9, 6).shape("TREE_FX3"),
                        a("wtree_thornwood_volley", "Thornwood Volley", "Long thorns leave the shield's bark and seek up to four foes.", VOLLEY, 130, 260)
                                .reach(22, 0).hurt(1.0, 4).shape("BLOOM_JAVELIN"),
                        a("wtree_shoulder_falls", "Shoulder Falls", "The waterfalls swell and wash the wounds of allies within eight blocks and close them.", HEAL, 240, 640)
                                .reach(0, 8).heal(30).shape("WATERFX_ZONE"),
                        a("wtree_grudge_seed", "Grudge Seed", "A seed bursts open at one spot; the foes standing there grow weak.", CONTROL, 170, 440)
                                .reach(16, 4).hurt(0.3, 6).foe(WEAK, 140, 1).shape("POISON_PLANT_FX2")));
        Row oath = ultimate("wtree_oath_of_the_world_tree", "Oath of the World-Tree",
                "Roots run deep. So does the oath. One toggle wakes two passives: Oath of Roots and Everstanding. Three actives wait on the wheel: The Tree Still Stands, Taproot Eruption and Crownfall.",
                List.of(p("wtree_oath_of_roots", "Oath of Roots", "While the oath holds, little can hurt them: Resistance II.", RESISTANCE, 1, 0),
                        p("wtree_everstanding", "Everstanding", "What is cut today has grown back tomorrow: Regeneration III.", REGENERATE, 2, 0)),
                List.of(a("wtree_the_tree_still_stands", "The Tree Still Stands", "The World-Tree grows over allies within twelve blocks: Resistance IV for fifteen seconds.", BUFF, 1100, 6000)
                                .reach(0, 12).own(RESIST, 300, 3).shape("TREE_FX3"),
                        a("wtree_taproot_eruption", "Taproot Eruption", "Giant roots drive up from below and throw the foes around into the air.", NOVA, 850, 4300)
                                .reach(0, 10).hurt(3.0, 8).foe(LEVITATE, 20, 1).shape("TREE_ROOTS"),
                        a("wtree_crownfall", "Crownfall", "A whole giant tree comes down on a wide area; the foes under it are slowed.", BURST, 950, 4900)
                                .reach(22, 11).hurt(3.2, 8).foe(SLOW, 60, 2).shape("TREE_CANOPY")));
        Row river = ultimate("wtree_the_river_through_all_years", "The River Through All Years",
                "The rings count the years. The river remembers them. One toggle wakes two passives: Nine Springs and Water Remembers. Three actives wait on the wheel: Flood of Ages, First Rain and Ring of Winter.",
                List.of(p("wtree_nine_springs", "Nine Springs", "Nine springs feed allies within twelve blocks: Regeneration II.", AURA_ALLY_REGEN, 1, 12),
                        p("wtree_water_remembers", "Water Remembers", "The water carries them down softly from any height: slow falling.", FEATHER, 0, 0)),
                List.of(a("wtree_flood_of_ages", "Flood of Ages", "The river breaks out in a wide wave and sweeps the foes ahead away.", LINE, 800, 4100)
                                .reach(24, 6).hurt(3.0, 8).shove(1.4).shape("WAVE_TSUNAMI"),
                        a("wtree_first_rain", "First Rain", "The first rain of the world falls again: it heals them and allies within twelve blocks.", HEAL, 850, 4500)
                                .reach(0, 12).heal(40).shape("WATER_NEST"),
                        a("wtree_ring_of_winter", "Ring of Winter", "The ring of the hardest winter wakes: foes within ten blocks are so cold that they can hardly move.", CONTROL, 700, 3600)
                                .reach(0, 10).hurt(1.0, 8).foe(SLOW, 100, 4).shape("ICE_FX2")));
        return kit("world_tree_guardian", Rank.SUR, 0xF0C75C, "year-ring shield, a slice of the World-Tree", "nature", List.of(fist, hold, mantle, gift, rings, canopy, oath, river),
                "minecraft:oak_sapling", "minecraft:moss_block", "minecraft:bone_meal", "minecraft:honeycomb");
    }

    /** Eclipse Queen (mage): black and old gold gown, a burning black sun behind the head, a small moon over one hand. A royal eclipse: moon phases, corona and heavy gold. */
    static Kit eclipseQueen() {
        Row phase = extra("totality_falling_phase", "Falling Phase",
                "A small moon goes dark over the spot they aim at and bursts.",
                a("totality_falling_phase", "Falling Phase", "A small moon bursts on the foes at one spot.", BURST, 130, 200)
                        .reach(22, 3.5).hurt(1.4, 6).shape("DARKFX_BURST"));
        Row dial = extra("totality_shadow_dial", "Shadow Dial",
                "The shadow of a sundial sweeps the ground and grips the feet it crosses.",
                a("totality_shadow_dial", "Shadow Dial", "The shadow of a sundial: the foes in its circle can hardly move.", CONTROL, 150, 330)
                        .reach(18, 4.5).hurt(0.5, 6).foe(SLOW, 60, 4).shape("COMPASS_LOCK"));
        Row sliver = extra("totality_sliver_shield", "Sliver Shield",
                "A thin gold moon curves round them and takes the blows.",
                a("totality_sliver_shield", "Sliver Shield", "A thin gold moon: absorption hearts, and close foes are pushed off.", GUARD, 160, 410)
                        .reach(3, 3).hurt(0, 1).shove(0.7).shape("GREED_REAP"));
        Row lights = extra("totality_between_two_lights", "Between Two Lights",
                "They step out of the light and back in somewhere else.",
                a("totality_between_two_lights", "Between Two Lights", "A step ahead through two gates that hits and slows the foes on the way.", DASH, 120, 300)
                        .reach(12, 2.5).hurt(0.7, 5).foe(SLOW, 30, 1).shape("TRIAL_SHIFT"));
        Row court = unique("totality_court_of_the_black_sun", "Court of the Black Sun",
                "Their court gathers under the black sun. One toggle wakes eight passives together: Umbral Poise, Eyes Without Noon, Dimmed Daylight, Patient Orbit, Moon-Pulled Step, Cold Corona, Halo Reading and Royal Tempo. "
                        + "Seven actives wait on the wheel: Corona Lash, Black Noon, Shard Rosary, Tide Tug, Bracelet of Dusk, Sunspot Bloom and the domain Noon Without Sun.",
                List.of(p("totality_umbral_poise", "Umbral Poise", "The shadow takes the edge off every blow: absorption hearts.", PLATING, 1, 0),
                        p("totality_eyes_without_noon", "Eyes Without Noon", "They see without the sun: night vision.", NIGHT_SIGHT, 0, 0),
                        p("totality_dimmed_daylight", "Dimmed Daylight", "The light round them dims: foes within four blocks go blind.", AURA_BLIND, 0, 4),
                        p("totality_patient_orbit", "Patient Orbit", "They move as smoothly as a moon: Speed.", SWIFTNESS, 0, 0),
                        p("totality_moon_pulled_step", "Moon-Pulled Step", "The moon pulls at their steps: Jump Boost.", LEAPING, 0, 0),
                        p("totality_cold_corona", "Cold Corona", "The corona round them burns cold: fire resistance.", FIREPROOF, 0, 0),
                        p("totality_halo_reading", "Halo Reading", "The rays of the crown point at the foes within sixteen blocks: they are outlined.", AURA_GLOW, 0, 16),
                        p("totality_royal_tempo", "Royal Tempo", "Spells follow each other in court time: Haste II.", QUICKHANDS, 1, 0)),
                List.of(a("totality_corona_lash", "Corona Lash", "A lash of fire from the sceptre burns the foes in front.", CONE, 160, 280)
                                .reach(10, 4).hurt(1.8, 6).foe(BURN, 80, 0).shape("FIRE_SPIRAL"),
                        a("totality_black_noon", "Black Noon", "The sun goes black and a ring of dark rolls outward: foes it hits go blind for a moment.", NOVA, 250, 500)
                                .reach(0, 8).hurt(2.6, 8).foe(BLIND, 60, 0).shape("NIHILITY_ZONE"),
                        a("totality_shard_rosary", "Shard Rosary", "The hanging crystals fly out and find up to four foes.", VOLLEY, 140, 260)
                                .reach(24, 0).hurt(1.4, 4).shape("CRYSTAL_FX1"),
                        a("totality_tide_tug", "Tide Tug", "An ebb tide drags the foes round one spot together.", PULL, 230, 520)
                                .reach(22, 7).hurt(1.0, 8).shove(1.0).shape("WAVE_MAELSTROM"),
                        a("totality_bracelet_of_dusk", "Bracelet of Dusk", "Heavy gold closes round the foes at one spot: for four seconds they can hardly move.", CONTROL, 180, 480)
                                .reach(18, 4).hurt(0.6, 6).foe(SLOW, 80, 4).shape("SEAL_TRINITY"),
                        a("totality_sunspot_bloom", "Sunspot Bloom", "A dark spot opens on the ground and bursts into flame.", BURST, 270, 440)
                                .reach(22, 6).hurt(2.2, 8).foe(BURN, 100, 0).shape("FIRE_PILLAR"),
                        a("totality_noon_without_sun", "Noon Without Sun", "The domain: noon turns to dusk. Foes inside are struck once by the falling light and slowed for a long time.", CONTROL, 400, 2140)
                                .reach(0, 12).hurt(0.8, 8).foe(SLOW, 280, 1).shape("JUDGMENT_FIELD")));
        Row phases = unique("totality_keeper_of_the_phases", "Keeper of the Phases",
                "They keep the five faces of the moon and lend them out. One toggle wakes five passives together: New Moon Hush, Half-Light Balance, Gibbous Patience, Full Crownlight and Tidal Breath. "
                        + "Five actives wait on the wheel: Halfway Mirror, Moonrise Steps, Pale Tide Mending, Gilded Orrery and The Moon Comes Down.",
                List.of(p("totality_new_moon_hush", "New Moon Hush", "Foes within five blocks grow weak in the hush.", AURA_WEAK, 0, 5),
                        p("totality_half_light_balance", "Half-Light Balance", "Half light and half dark: Resistance.", RESISTANCE, 0, 0),
                        p("totality_gibbous_patience", "Gibbous Patience", "They come down slowly, like a setting moon: slow falling.", FEATHER, 0, 0),
                        p("totality_full_crownlight", "Full Crownlight", "The crown shines fully: Strength II.", MIGHT, 1, 0),
                        p("totality_tidal_breath", "Tidal Breath", "The tides are theirs: water breathing.", GILLS, 0, 0)),
                List.of(a("totality_halfway_mirror", "Halfway Mirror", "Half a moon stands before them: absorption hearts, and close foes are shoved away.", GUARD, 190, 480)
                                .reach(3, 3).hurt(0, 1).shove(0.9).shape("MIRROR_ARRAY"),
                        a("totality_moonrise_steps", "Moonrise Steps", "Moonlight under the feet of allies within nine blocks: Speed II.", BUFF, 200, 760)
                                .reach(0, 9).own(SPEED, 200, 1).shape("SPIRIT_AURA"),
                        a("totality_pale_tide_mending", "Pale Tide Mending", "A pale tide rises and heals them and allies within eight blocks.", HEAL, 250, 660)
                                .reach(0, 8).heal(30).shape("WATERFX_ZONE"),
                        a("totality_gilded_orrery", "Gilded Orrery", "A small model of the sky turns and flings its moons at up to four foes.", VOLLEY, 170, 340)
                                .reach(24, 0).hurt(1.7, 4).shape("STAR_MAGIC"),
                        a("totality_the_moon_comes_down", "The Moon Comes Down", "The small moon from their hand grows and comes down on the spot they aim at.", BURST, 320, 580)
                                .reach(24, 7).hurt(3.2, 8).shove(0.8).shape("KI_SPHERE")));
        Row reign = ultimate("totality_hidden_sun_reign", "Hidden Sun Reign",
                "The sun hides and they reign. One toggle wakes two passives: Eleven-Ray Crown and Reigning Dark. Three actives wait on the wheel: Path of Totality, Crownlight Sentence and Coronal Throne.",
                List.of(p("totality_eleven_ray_crown", "Eleven-Ray Crown", "Eleven rays feed them: Regeneration III.", REGENERATE, 2, 0),
                        p("totality_reigning_dark", "Reigning Dark", "Foes within five blocks wither in their dark.", AURA_WITHER, 0, 5)),
                List.of(a("totality_path_of_totality", "Path of Totality", "Five moons line up and the last light of the sun shoots through them down a long lane.", LINE, 1100, 5400)
                                .reach(24, 3).hurt(5.0, 8).shape("STAR_LANCE"),
                        a("totality_crownlight_sentence", "Crownlight Sentence", "The rays of the crown strike the ground round them and the foes standing on it.", NOVA, 950, 4600)
                                .reach(0, 11).hurt(4.2, 8).shape("JUDGMENT_EDICT"),
                        a("totality_coronal_throne", "Coronal Throne", "A throne of burning light shelters them: heavy absorption hearts, Resistance III, and close foes are thrown back.", GUARD, 800, 4200)
                                .reach(4, 4).hurt(0, 1).shove(1.4).own(RESIST, 200, 2).shape("FLAMEFX_ZONE")));
        Row returns = ultimate("totality_the_light_returns", "The Light Returns",
                "The dark ends with a single bead of light, and the day is given back. One toggle wakes two passives: First Bead and Shared Daybreak. Three actives wait on the wheel: Diamond Ring, Day Given Back and Two Skies Collide.",
                List.of(p("totality_first_bead", "First Bead", "The first bead of light lends them its strength: Strength III.", MIGHT, 2, 0),
                        p("totality_shared_daybreak", "Shared Daybreak", "Allies within ten blocks heal in the returning light: Regeneration II.", AURA_ALLY_REGEN, 1, 10)),
                List.of(a("totality_diamond_ring", "Diamond Ring", "A ring with one blinding stone bursts over the spot they aim at: foes there go blind.", BURST, 1000, 4800)
                                .reach(24, 9).hurt(4.4, 8).foe(BLIND, 80, 0).shape("GLASS_FX2"),
                        a("totality_day_given_back", "Day Given Back", "The dark opens and daylight heals them and allies within twelve blocks.", HEAL, 820, 4600)
                                .reach(0, 12).heal(38).shape("JIBRIL_PURGE"),
                        a("totality_two_skies_collide", "Two Skies Collide", "Day and night slam together and drag every foe between them to one spot.", PULL, 1050, 5200)
                                .reach(24, 11).hurt(3.8, 8).shove(1.3).shape("SOLOMON_CONVERGENCE")));
        return kit("eclipse_queen", Rank.SUR, 0xF0C052, "Last Light of Totality, a sceptre with a small moon", "eclipse", List.of(phase, dial, sliver, lights, court, phases, reign, returns),
                "minecraft:clock", "minecraft:gold_ingot", "minecraft:quartz", "minecraft:blaze_powder");
    }

    /** Heavenpiercer (archer): long wild red ponytail, a mantle of gold feathers, a glowing gold crack in the chest, the winged bow First Feather. Feathers, eagles and white arrows. */
    static Kit heavenpiercer() {
        Row shaft = extra("heavenpiercer_white_shaft", "White Shaft",
                "One arrow of white light goes straight through every foe in a thin line.",
                a("heavenpiercer_white_shaft", "White Shaft", "A piercing arrow of white light.", LINE, 110, 160)
                        .reach(24, 0.7).hurt(2.0, 6).shape("STAR_LANCE"));
        Row covey = extra("heavenpiercer_covey_of_quills", "Covey of Quills",
                "A covey of feather arrows leaves the string, and each looks for its own foe.",
                a("heavenpiercer_covey_of_quills", "Covey of Quills", "Feather arrows that seek up to four foes.", VOLLEY, 130, 180)
                        .reach(24, 0).hurt(1.6, 4).shape("WING_FX1"));
        Row vault = extra("heavenpiercer_updraft_vault", "Updraft Vault",
                "They leap ahead on a gust and come down softly, ready to shoot.",
                a("heavenpiercer_updraft_vault", "Updraft Vault", "A leap on a gust that hits the foes on the way and blows them ahead.", DASH, 100, 240)
                        .reach(11, 2.5).hurt(0.8, 5).shove(0.8).shape("WIND_GALE"));
        Row screen = extra("heavenpiercer_pinion_screen", "Pinion Screen",
                "Two great wings close in front of them and take the next blows.",
                a("heavenpiercer_pinion_screen", "Pinion Screen", "A screen of feathers and light: absorption hearts, and close foes are pushed off.", GUARD, 160, 390)
                        .reach(3.5, 3.5).hurt(0, 1).shove(0.8).shape("JIBRIL_WORD"));
        Row air = unique("heavenpiercer_high_air", "Lord of the High Air",
                "The eagle's side: sight, wind and wings. One toggle wakes eight passives together: Eagle's Notice, Thermal Rider, Tailwind Stride, Unhurried Hand, Roost Leap, Noon Eyes, Gilt Down and Pressing Sky. "
                        + "Seven actives wait on the wheel: Stooping Talon, Moulting Gale, Jesses of Light, Circling Hunt, Pinned Shadow, Preening Calm and the domain The Highest Perch.",
                List.of(p("heavenpiercer_eagles_notice", "Eagle's Notice", "Foes within sixteen blocks are outlined, also behind walls.", AURA_GLOW, 0, 16),
                        p("heavenpiercer_thermal_rider", "Thermal Rider", "Warm air carries them: slow falling.", FEATHER, 0, 0),
                        p("heavenpiercer_tailwind_stride", "Tailwind Stride", "The wind runs with them: Speed II.", SWIFTNESS, 1, 0),
                        p("heavenpiercer_unhurried_hand", "Unhurried Hand", "Their hands never shake: Haste.", QUICKHANDS, 0, 0),
                        p("heavenpiercer_roost_leap", "Roost Leap", "They jump as if to a high nest: Jump Boost.", LEAPING, 0, 0),
                        p("heavenpiercer_noon_eyes", "Noon Eyes", "To them every night is noon: night vision.", NIGHT_SIGHT, 0, 0),
                        p("heavenpiercer_gilt_down", "Gilt Down", "The feather mantle softens blows: absorption hearts.", PLATING, 0, 0),
                        p("heavenpiercer_pressing_sky", "Pressing Sky", "The air grows heavy: foes within five blocks are slowed.", AURA_SLOW, 0, 5)),
                List.of(a("heavenpiercer_stooping_talon", "Stooping Talon", "A great talon grabs the spot they aim at and slows the foes in it.", BURST, 260, 420)
                                .reach(24, 4).hurt(3.4, 6).foe(SLOW, 30, 2).shape("EARTH_CLAWS"),
                        a("heavenpiercer_moulting_gale", "Moulting Gale", "A gust full of sharp feathers cuts the foes in front and blows them back.", CONE, 190, 320)
                                .reach(12, 5).hurt(2.4, 8).shove(1.0).shape("WIND_EMPEROR"),
                        a("heavenpiercer_jesses_of_light", "Jesses of Light", "Straps of light bind one foe: for a moment it can hardly move.", PULL, 130, 250)
                                .reach(22, 1.5).hurt(1.2, 1).foe(SLOW, 30, 4).shape("JIBRIL_SHACKLES"),
                        a("heavenpiercer_circling_hunt", "Circling Hunt", "Wings of light race once round them and strike the foes close by.", NOVA, 270, 480)
                                .reach(0, 8).hurt(3.2, 8).shape("WING_FX2"),
                        a("heavenpiercer_pinned_shadow", "Pinned Shadow", "Arrows nail the shadows of the foes in a circle to the ground: they can hardly walk.", CONTROL, 180, 440)
                                .reach(20, 6).hurt(0.8, 8).foe(SLOW, 70, 4).shape("NAIL_FX2"),
                        a("heavenpiercer_preening_calm", "Preening Calm", "A quiet breath heals them and allies within seven blocks.", HEAL, 240, 700)
                                .reach(0, 7).heal(28).shape("WING_FX2"),
                        a("heavenpiercer_highest_perch", "The Highest Perch", "The domain: the field becomes a peak above the clouds. Foes inside are hit once and slowed hard.", CONTROL, 400, 2060)
                                .reach(0, 12).hurt(1.0, 8).foe(SLOW, 240, 2).shape("JIBRIL_KINGDOM")));
        Row string = unique("heavenpiercer_unbroken_string", "The Unbroken String",
                "The bow's side: one bow, one string, no second try. One toggle wakes five passives together: Full Draw, Cracked Heart, Mended Gold, Sun-Warmed Leather and Archer's Pressure. "
                        + "Five actives wait on the wheel: Plucked Note, Two-Headed Shot, Ground the Sky, Red Banner and Threaded Needle.",
                List.of(p("heavenpiercer_full_draw", "Full Draw", "Every pull is a whole pull: Strength II.", MIGHT, 1, 0),
                        p("heavenpiercer_cracked_heart", "Cracked Heart", "The gold crack in the chest takes the pain: Resistance.", RESISTANCE, 0, 0),
                        p("heavenpiercer_mended_gold", "Mended Gold", "The crack closes itself again: Regeneration.", REGENERATE, 0, 0),
                        p("heavenpiercer_sunwarmed_leather", "Sun-Warmed Leather", "Straps and bracers know the sun: fire resistance.", FIREPROOF, 0, 0),
                        p("heavenpiercer_archers_pressure", "Archer's Pressure", "Who feels aimed at loses heart: foes within six blocks grow weak.", AURA_WEAK, 0, 6)),
                List.of(a("heavenpiercer_plucked_note", "Plucked Note", "They pluck the empty string and the sound throws foes back.", NOVA, 150, 260)
                                .reach(0, 6).hurt(1.4, 8).shove(1.6).shape("SOUND_FX2"),
                        a("heavenpiercer_two_headed_shot", "Two-Headed Shot", "Both eagle heads of the bow shoot at once, at up to two foes.", VOLLEY, 180, 280)
                                .reach(24, 0).hurt(3.0, 2).shape("MAGI_RUKH"),
                        a("heavenpiercer_ground_the_sky", "Ground the Sky", "An arrow shot upwards brings the light of the sky down on one spot.", BURST, 320, 560)
                                .reach(24, 7).hurt(3.8, 8).shape("JIBRIL_JUDGMENT"),
                        a("heavenpiercer_red_banner", "Red Banner", "A red and white banner makes them and allies within ten blocks strong: Strength II.", BUFF, 220, 820)
                                .reach(0, 10).own(STRENGTH, 200, 1).shape("CMD_BANNERS"),
                        a("heavenpiercer_threaded_needle", "Threaded Needle", "A second arrow flies through the wound of the first: a thin, very hard shot.", LINE, 230, 360)
                                .reach(24, 0.6).hurt(4.0, 3).shape("GLASS_FX1")));
        Row breach = ultimate("heavenpiercer_breach", "Heaven's Open Wound",
                "They drew once and heaven broke. One toggle wakes two passives: Light Through the Crack and Glare of the Wound. Three actives wait on the wheel: Breach of Heaven, Hail of Panes and Hole in the Blue.",
                List.of(p("heavenpiercer_light_through_the_crack", "Light Through the Crack", "Light runs from the crack in the chest: Regeneration III.", REGENERATE, 2, 0),
                        p("heavenpiercer_glare_of_the_wound", "Glare of the Wound", "Foes who come within five blocks are blinded.", AURA_BLIND, 0, 5)),
                List.of(a("heavenpiercer_breach_of_heaven", "Breach of Heaven", "The arrow becomes an eagle of light and breaks through everything in a long lane.", LINE, 1050, 5100)
                                .reach(24, 2.5).hurt(5.5, 8).shape("MERCURY_EAGLE"),
                        a("heavenpiercer_hail_of_panes", "Hail of Panes", "The broken sky comes down over a wide place.", BURST, 1000, 5000)
                                .reach(24, 11).hurt(4.8, 8).shape("DREAM_SHATTER"),
                        a("heavenpiercer_hole_in_the_blue", "Hole in the Blue", "The hole they shot in the sky drags foes to it and lifts them off the ground.", PULL, 1000, 4900)
                                .reach(24, 10).hurt(4.0, 8).foe(LEVITATE, 40, 1).shove(1.2).shape("SPACE_PORTAL")));
        Row eagle = ultimate("heavenpiercer_sun_eagle", "The Eagle That Carried the Sun",
                "The old eagle of the bow wakes. One toggle wakes two passives: Brood Warmth and Scorching Plumage. Three actives wait on the wheel: Mantling Wings, Sun in the Claws and Thousand Quill Dawn.",
                List.of(p("heavenpiercer_brood_warmth", "Brood Warmth", "Allies within ten blocks heal as under a wing: Regeneration II.", AURA_ALLY_REGEN, 1, 10),
                        p("heavenpiercer_scorching_plumage", "Scorching Plumage", "Foes within five blocks catch fire.", AURA_BURN, 0, 5)),
                List.of(a("heavenpiercer_mantling_wings", "Mantling Wings", "Giant wings bend over them: heavy absorption hearts, Resistance III, and close foes are pushed off. A follower covers its owner too.", GUARD, 850, 4400)
                                .reach(4, 4).hurt(0, 1).shove(1.0).own(RESIST, 160, 2).shape("JIBRIL_WINGS"),
                        a("heavenpiercer_sun_in_the_claws", "Sun in the Claws", "The eagle drops the sun it carries at their feet: the foes all round are hit and set on fire.", NOVA, 950, 4500)
                                .reach(0, 12).hurt(5.2, 8).foe(BURN, 120, 0).shape("FIRE_WILD"),
                        a("heavenpiercer_thousand_quill_dawn", "Thousand Quill Dawn", "One wingbeat sends a wave of burning quills over the foes in front.", CONE, 900, 4400)
                                .reach(18, 8).hurt(5.0, 8).foe(BURN, 100, 0).shape("FIRE_SPIRAL")));
        return kit("heavenpiercer", Rank.SUR, 0xFFDF86, "First Feather, a bow with golden wings for limbs", "sky and light", List.of(shaft, covey, vault, screen, air, string, breach, eagle),
                "minecraft:feather", "minecraft:arrow", "minecraft:spectral_arrow", "minecraft:gold_nugget");
    }

    /** Primordial Dragon (warrior): near-black scales edged in molten gold, a broken gold horn crown, torn pearl wings, the greatsword Firstfang. The first fire, the broken gold moon and the bite. */
    static Kit primordialDragon() {
        Row cleave = extra("primordial_hoard_cleave", "Hoard Cleave",
                "Firstfang swings wide, black and gold, and cuts everything in front of them.",
                a("primordial_hoard_cleave", "Hoard Cleave", "A wide cut that hits every foe in front of them.", CONE, 130, 140)
                        .reach(6, 4).hurt(1.9, 8).shape("GREED_SLASH"));
        Row clap = extra("primordial_wingclap", "Wingclap",
                "Both wings slam shut like doors, and the clap throws close foes back.",
                a("primordial_wingclap", "Wingclap", "A clap of the wings that hits foes all round and throws them back.", NOVA, 140, 260)
                        .reach(0, 6).hurt(1.1, 8).shove(1.2).shape("WING_FX3"));
        Row flight = extra("primordial_low_flight", "Low Flight",
                "They shoot forward just above the ground and burn whatever they brush.",
                a("primordial_low_flight", "Low Flight", "A dash that hits foes on the path and sets them on fire.", DASH, 130, 220)
                        .reach(14, 1.8).hurt(1.4, 6).foe(BURN, 80, 0).shape("FLAME_TRAIL"));
        Row shed = extra("primordial_shed_hide", "Shed Hide",
                "An old layer of hide takes the next blows for them, then falls away.",
                a("primordial_shed_hide", "Shed Hide", "Old scales: absorption hearts and Resistance II, foes close by are pushed off.", GUARD, 180, 420)
                        .reach(3, 3).hurt(0, 1).own(RESIST, 100, 1).shove(0.5).shape("GREED_DOME"));
        Row hide = unique("primordial_elder_hide", "Elder Hide",
                "The body that was here before armour had a name. One toggle wakes eight passives together: Black Scale, Furnace Blood, Pearl Wings, Slit Pupils, Slow Heart, Tail Balance, Hot Breath and Scent of Gold. "
                        + "Seven actives wait on the wheel: Tail Reaper, Crossed Claws, Coal Spit, Jaw Snare, King Silencer, Hoard Warmth and the domain Nest of Dusk.",
                List.of(p("primordial_black_scale", "Black Scale", "Blows lose force on the scales: absorption hearts that grow back.", PLATING, 2, 0),
                        p("primordial_furnace_blood", "Furnace Blood", "Fire and lava cannot burn them: fire resistance.", FIREPROOF, 0, 0),
                        p("primordial_pearl_wings", "Pearl Wings", "The wings catch every fall: slow falling.", FEATHER, 0, 0),
                        p("primordial_slit_pupils", "Slit Pupils", "They see in the dark: night vision.", NIGHT_SIGHT, 0, 0),
                        p("primordial_slow_heart", "Slow Heart", "A slow old heart closes their wounds: Regeneration.", REGENERATE, 0, 0),
                        p("primordial_tail_balance", "Tail Balance", "The tail steadies every step: Speed.", SWIFTNESS, 0, 0),
                        p("primordial_hot_breath", "Hot Breath", "Foes within four blocks of them catch fire.", AURA_BURN, 0, 4),
                        p("primordial_scent_of_gold", "Scent of Gold", "Foes within sixteen blocks are outlined; nothing hides from their nose.", AURA_GLOW, 0, 16)),
                List.of(a("primordial_tail_reaper", "Tail Reaper", "The tail comes down where they aim, cracks the ground and slows the foes it hits.", BURST, 280, 420)
                                .reach(10, 6).hurt(3.2, 8).foe(SLOW, 40, 1).shove(0.6).shape("HERCULES_TREMOR"),
                        a("primordial_crossed_claws", "Crossed Claws", "Both clawed hands rake across the foes in front and leave them burning.", CONE, 200, 240)
                                .reach(6, 4).hurt(3.0, 6).foe(BURN, 60, 0).shape("SLASH_FX1"),
                        a("primordial_coal_spit", "Coal Spit", "Three lumps of fire seek the nearest foes in sight and set them on fire.", VOLLEY, 160, 260)
                                .reach(20, 0).hurt(1.6, 3).foe(BURN, 100, 0).shape("FLAMEFX_CAST"),
                        a("primordial_jaw_snare", "Jaw Snare", "Jaws of light close on one foe, pull it into the bite and slow it to a crawl.", PULL, 150, 300)
                                .reach(16, 1.5).hurt(1.5, 1).foe(SLOW, 60, 3).shape("FOOD_MAW"),
                        a("primordial_king_silencer", "King Silencer", "A roar so loud that the foes around them can hardly move.", CONTROL, 220, 640)
                                .reach(0, 10).hurt(0.8, 8).foe(SLOW, 60, 3).shape("HERCULES_ROAR"),
                        a("primordial_hoard_warmth", "Hoard Warmth", "A resting fire on a nest of gold heals them and their friends.", HEAL, 240, 1200)
                                .reach(0, 8).heal(30).shape("SKILL_HOLY_FIRE"),
                        a("primordial_nest_of_dusk", "Nest of Dusk", "The domain: the ribs of a dragon's nest close in. Foes inside are scorched and slowed.", CONTROL, 400, 2100)
                                .reach(0, 12).hurt(1.2, 8).foe(SLOW, 300, 1).shape("BONE_FX2")));
        Row moon = unique("primordial_moonbreaker", "Moonbreaker",
                "They bit the gold moon once, and it still follows them. One toggle wakes five passives together: Moon Debt, Shard Orbit, Quick Talons, Moon Leap and Old Fear. "
                        + "Five actives wait on the wheel: Moonfall Bite, Shard Flock, Tidal Grip, Crescent Guard and Pearl Fang.",
                List.of(p("primordial_moon_debt", "Moon Debt", "The moon owes them strength: Strength II.", MIGHT, 1, 0),
                        p("primordial_shard_orbit", "Shard Orbit", "Moon shards turn aside part of every hit: Resistance.", RESISTANCE, 0, 0),
                        p("primordial_quick_talons", "Quick Talons", "Claws and sword strike faster: Haste II.", QUICKHANDS, 1, 0),
                        p("primordial_moon_leap", "Moon Leap", "The moon pulls them up: Jump Boost II.", LEAPING, 1, 0),
                        p("primordial_old_fear", "Old Fear", "Foes within eight blocks lose their nerve and hit softer.", AURA_WEAK, 0, 8)),
                List.of(a("primordial_moonfall_bite", "Moonfall Bite", "A bitten piece of the moon falls where they look and bursts.", BURST, 330, 480)
                                .reach(22, 6).hurt(3.6, 8).shove(0.5).shape("COPPER_FX3"),
                        a("primordial_shard_flock", "Shard Flock", "Moon shards fly out like birds, each at one of up to four foes in sight.", VOLLEY, 210, 320)
                                .reach(24, 0).hurt(1.8, 4).shape("MAGI_RUKH"),
                        a("primordial_tidal_grip", "Tidal Grip", "The moon's pull drags foes into one place and slows them.", PULL, 260, 500)
                                .reach(18, 9).hurt(1.4, 8).foe(SLOW, 60, 1).shove(1.1).shape("GRAVITY_WELL"),
                        a("primordial_crescent_guard", "Crescent Guard", "Crescents of the moon circle them: absorption hearts, foes close by are pushed off.", GUARD, 200, 440)
                                .reach(3, 3).hurt(0, 1).shove(0.8).shape("GREED_REAP"),
                        a("primordial_pearl_fang", "Pearl Fang", "A thrust of Firstfang that reaches far past its tip and through every foe in line.", LINE, 240, 320)
                                .reach(14, 1.0).hurt(4.0, 5).shape("CRYSTAL_FX1")));
        Row fire = ultimate("primordial_first_fire", "The First Fire",
                "The fire that burned before any other, and dies last. One toggle wakes two passives: Undying Spark and Ash Memory. Three actives wait on the wheel: Breath Before Dawn, Kindle the Age and Last Ember.",
                List.of(p("primordial_undying_spark", "Undying Spark", "A spark in the throat keeps healing them: Regeneration II.", REGENERATE, 1, 0),
                        p("primordial_ash_memory", "Ash Memory", "All that ever burned lends them strength: Strength III.", MIGHT, 2, 0)),
                List.of(a("primordial_first_fire_breath", "Breath Before Dawn", "The light of the broken moon goes through the throat and out in one long burning line.", LINE, 1200, 5600)
                                .reach(24, 4).hurt(5.5, 8).shape("FIRE_SPIRAL"),
                        a("primordial_kindle_the_age", "Kindle the Age", "They light a flame over themselves and friends nearby: Strength II.", BUFF, 750, 3800)
                                .reach(0, 12).own(STRENGTH, 300, 1).shape("HERCULES_INVICTUS"),
                        a("primordial_last_ember", "Last Ember", "All their fire bursts out at once: foes all round are thrown back and burn.", NOVA, 1000, 4600)
                                .reach(0, 12).hurt(5.0, 8).foe(BURN, 120, 0).shove(1.2).shape("FIRE_WILD")));
        Row crowns = ultimate("primordial_before_all_crowns", "Before All Crowns",
                "For a moment they are as great as they used to be. One toggle wakes two passives: Unbent Neck and Elder Stride. Three actives wait on the wheel: True Shape, Rain of Dead Crowns and Coil of Ages.",
                List.of(p("primordial_unbent_neck", "Unbent Neck", "They bow to nobody: Resistance III.", RESISTANCE, 2, 0),
                        p("primordial_elder_stride", "Elder Stride", "Each step covers more ground: Speed II.", SWIFTNESS, 1, 0)),
                List.of(a("primordial_true_shape", "True Shape", "For fifteen seconds they have the strength of their old shape: Strength IV.", BUFF, 900, 4800)
                                .reach(0, 0).own(STRENGTH, 300, 3).shape("GREED_AWAKEN"),
                        a("primordial_dead_crowns", "Rain of Dead Crowns", "The crowns of dead kings rain on the place they aim at.", BURST, 1050, 5000)
                                .reach(22, 10).hurt(4.8, 8).shape("COPPER_FX2"),
                        a("primordial_age_coil", "Coil of Ages", "A giant tail coils round the foes near them, crushes them and leaves them hardly able to move.", CONTROL, 800, 4200)
                                .reach(0, 12).hurt(2.0, 8).foe(SLOW, 160, 3).shape("ULT_IRON_DRAGON")));
        return kit("primordial_dragon", Rank.SUR, 0xFCC244, "greatsword Firstfang", "first fire", List.of(cleave, clap, flight, shed, hide, moon, fire, crowns),
                "minecraft:gold_ingot", "minecraft:dragon_breath", "minecraft:magma_cream", "minecraft:cooked_beef");
    }

    /** Grace of the First Dawn (healer): rose hair, white feathered wings, a crown of crystal petals, a white dress with gold, a lotus with a small rising sun in both hands. First light, petals and feathers. */
    static Kit graceOfTheFirstDawn() {
        Row dew = extra("firstdawn_dewdrop_mending", "Dewdrop Mending",
                "A drop of light falls on the hurt and closes their wounds.",
                a("firstdawn_dewdrop_mending", "Dewdrop Mending", "Drops of light that heal them and the allies near them.", HEAL, 170, 460)
                        .reach(0, 6).heal(25).shape("WAVE_WARD"));
        Row sepal = extra("firstdawn_sepal_shelter", "Sepal Shelter",
                "Gold sepals fold round them like a bud and take the blows for them.",
                a("firstdawn_sepal_shelter", "Sepal Shelter", "Gold sepals: absorption hearts, foes close by are pushed off.", GUARD, 160, 380)
                        .reach(3, 3).hurt(0, 1).shove(0.4).shape("PLANT_FX2"));
        Row glide = extra("firstdawn_ribbon_glide", "Ribbon Glide",
                "They let the wind take their ribbons and slide away from danger.",
                a("firstdawn_ribbon_glide", "Ribbon Glide", "A glide on the wind; the ribbons brush foes on the path and slow them.", DASH, 90, 200)
                        .reach(12, 1.5).hurt(0.4, 4).foe(SLOW, 30, 0).shape("JIBRIL_REFLECT"));
        Row fan = extra("firstdawn_glass_petal_fan", "Glass Petal Fan",
                "A fan of crystal petals opens from their palms and sweeps the foes in front of them.",
                a("firstdawn_glass_petal_fan", "Glass Petal Fan", "A fan of crystal petals that cuts the foes in front.", CONE, 100, 180)
                        .reach(8, 4).hurt(0.8, 7).shape("GLASS_FX1"));
        Row garden = unique("firstdawn_garden_before_sunrise", "Garden Before Sunrise",
                "The garden that waits in the dark for morning. One toggle wakes eight passives together: Closing Wounds, Downy Mantle, Warmth of the Wings, Light as Down, Eyes Before Sunrise, Trailing Ribbons, "
                        + "Friend of the Small Sun and Warm Updraft. Seven actives wait on the wheel: Six Slow Feathers, Lily Pad Path, Rosy Horizon, Undertow of Roots, Morning Bell, Quiet Pond and the domain The Hour Before Sunrise.",
                List.of(p("firstdawn_closing_wounds", "Closing Wounds", "Their wounds close before the first light: Regeneration II.", REGENERATE, 1, 0),
                        p("firstdawn_downy_mantle", "Downy Mantle", "Layered down softens every blow: absorption hearts that grow back.", PLATING, 1, 0),
                        p("firstdawn_warmth_of_the_wings", "Warmth of the Wings", "Allies within eight blocks of their wings slowly recover.", AURA_ALLY_REGEN, 0, 8),
                        p("firstdawn_light_as_down", "Light as Down", "They come down as slowly as a feather: slow falling.", FEATHER, 0, 0),
                        p("firstdawn_eyes_before_sunrise", "Eyes Before Sunrise", "They see in the dark as if morning had come: night vision.", NIGHT_SIGHT, 0, 0),
                        p("firstdawn_trailing_ribbons", "Trailing Ribbons", "The ribbons pull them along: Speed.", SWIFTNESS, 0, 0),
                        p("firstdawn_friend_of_the_small_sun", "Friend of the Small Sun", "Fire knows them and does not burn: fire resistance.", FIREPROOF, 0, 0),
                        p("firstdawn_warm_updraft", "Warm Updraft", "A warm wind lifts every jump: Jump Boost.", LEAPING, 0, 0)),
                List.of(a("firstdawn_six_slow_feathers", "Six Slow Feathers", "Feathers sink onto up to four foes in sight and burst into light.", VOLLEY, 120, 300)
                                .reach(20, 0).hurt(0.7, 4).shape("WING_FX1"),
                        a("firstdawn_lily_pad_path", "Lily Pad Path", "Light pads lie down under their feet and those of their allies: Speed II.", BUFF, 180, 640)
                                .reach(0, 10).own(SPEED, 200, 1).shape("WING_FX2"),
                        a("firstdawn_rosy_horizon", "Rosy Horizon", "A line of rose light that runs through every foe on it.", LINE, 160, 300)
                                .reach(18, 1.6).hurt(1.3, 8).shape("KI_BEAM"),
                        a("firstdawn_undertow_of_roots", "Undertow of Roots", "Lotus roots under the ground draw foes together and slow them.", PULL, 180, 440)
                                .reach(16, 7).hurt(0.6, 8).foe(SLOW, 60, 1).shove(0.9).shape("TREE_ROOTS"),
                        a("firstdawn_morning_bell", "Morning Bell", "A flower bell rings once over a place, and its light strikes the foes under it.", BURST, 200, 420)
                                .reach(18, 5).hurt(1.4, 8).shape("JIBRIL_COMMAND"),
                        a("firstdawn_quiet_pond", "Quiet Pond", "A still pond spreads out: they and the allies in it heal and keep recovering.", HEAL, 260, 1100)
                                .reach(0, 8).own(REGEN, 100, 0).heal(35).shape("WATERFX_ZONE"),
                        a("firstdawn_the_hour_before_sunrise", "The Hour Before Sunrise", "The domain: the world holds its breath at the edge of night. Foes inside are struck once and grow slow; the one who opens it gets Regeneration II.", CONTROL, 400, 2000)
                                .reach(0, 12).hurt(0.3, 8).foe(SLOW, 300, 2).own(REGEN, 300, 1).shape("JIBRIL_KINGDOM")));
        Row hands = unique("firstdawn_hands_that_carry_the_morning", "Hands That Carry the Morning",
                "What they hold is never dropped. One toggle wakes five passives together: Second Heartbeat, Steady Palms, Gentle Glare, Gem of Calm and Nothing Left in Shadow. "
                        + "Five actives wait on the wheel: One Petal Each, Crown of Cut Glass, Wings Drawn Close, Slow Sunrise and Lantern for the Lost.",
                List.of(p("firstdawn_second_heartbeat", "Second Heartbeat", "The small sun beats beside their heart and mends them: Regeneration.", REGENERATE, 0, 0),
                        p("firstdawn_steady_palms", "Steady Palms", "Their hands never shake: Haste.", QUICKHANDS, 0, 0),
                        p("firstdawn_gentle_glare", "Gentle Glare", "Foes within six blocks of the light hit less hard.", AURA_WEAK, 0, 6),
                        p("firstdawn_gem_of_calm", "Gem of Calm", "The gem on their brow keeps harm at a distance: Resistance II.", RESISTANCE, 1, 0),
                        p("firstdawn_nothing_left_in_shadow", "Nothing Left in Shadow", "Foes within twelve blocks are shown by the light.", AURA_GLOW, 0, 12)),
                List.of(a("firstdawn_one_petal_each", "One Petal Each", "Petals leave the lotus one at a time and mend them and everyone near them.", HEAL, 220, 900)
                                .reach(0, 12).heal(30).shape("CHERRY_BLOSSOM_FX2"),
                        a("firstdawn_crown_of_cut_glass", "Crown of Cut Glass", "Crystal petals leave their crown and drive into up to four foes in sight.", VOLLEY, 170, 360)
                                .reach(22, 0).hurt(1.1, 4).shape("CRYSTAL_FX1"),
                        a("firstdawn_wings_drawn_close", "Wings Drawn Close", "They fold their wings: absorption hearts and Regeneration II, foes close by are pushed off. A follower covers its owner too.", GUARD, 240, 520)
                                .reach(2, 2).hurt(0, 1).own(REGEN, 100, 1).shove(0.5).shape("JIBRIL_WINGS"),
                        a("firstdawn_slow_sunrise", "Slow Sunrise", "Light rises round them, strikes the foes near them and pushes them back.", NOVA, 190, 380)
                                .reach(0, 8).hurt(1.2, 8).shove(1.0).shape("JIBRIL_PURGE"),
                        a("firstdawn_lantern_for_the_lost", "Lantern for the Lost", "A small sun for them and each ally near them: Strength.", BUFF, 220, 760)
                                .reach(0, 12).own(STRENGTH, 200, 0).shape("LIGHT_FLARE")));
        Row wounds = ultimate("firstdawn_every_wound_before_sunrise", "Every Wound Before Sunrise",
                "Nobody they care for is hurt when morning comes. One toggle wakes two passives: Rooted in Light and Open Flower. "
                        + "Three actives wait on the wheel: Lotus of First Light, Season of Falling Petals and Stillness of the Pond.",
                List.of(p("firstdawn_rooted_in_light", "Rooted in Light", "Light runs up through them like water through a stem: Regeneration III.", REGENERATE, 2, 0),
                        p("firstdawn_open_flower", "Open Flower", "Allies within twelve blocks of them recover: Regeneration II.", AURA_ALLY_REGEN, 1, 12)),
                List.of(a("firstdawn_lotus_of_first_light", "Lotus of First Light", "A giant lotus opens round them, and the small sun in it closes the wounds of everyone near them.", HEAL, 900, 4800)
                                .reach(0, 12).heal(45).shape("PLANT_FX2"),
                        a("firstdawn_season_of_falling_petals", "Season of Falling Petals", "Heavy petals of light come down on up to four foes in sight.", VOLLEY, 700, 3600)
                                .reach(24, 0).hurt(1.8, 4).shape("CHERRY_BLOSSOM_FX1"),
                        a("firstdawn_stillness_of_the_pond", "Stillness of the Pond", "Everything round them stops, as on still water: foes can hardly move.", CONTROL, 650, 3500)
                                .reach(0, 12).hurt(1.0, 8).foe(SLOW, 160, 3).shape("GLASS_FX2")));
        Row night = ultimate("firstdawn_no_night_without_morning", "No Night Without Morning",
                "The night may be long, it is never the end. One toggle wakes two passives: Unfading Halo and Wings of the Whole Sky. "
                        + "Three actives wait on the wheel: The Dawn Waits for You, Nightfall Undone and Arms of the Morning.",
                List.of(p("firstdawn_unfading_halo", "Unfading Halo", "While the crown shines, blows spend themselves on its light: absorption hearts that grow back.", PLATING, 2, 0),
                        p("firstdawn_wings_of_the_whole_sky", "Wings of the Whole Sky", "One beat of the wings carries them far: Speed II.", SWIFTNESS, 1, 0)),
                List.of(a("firstdawn_the_dawn_waits_for_you", "The Dawn Waits for You", "They and the allies near them get Resistance IV for seven seconds.", BUFF, 1000, 5400)
                                .reach(0, 12).own(RESIST, 140, 3).shape("DIVINE_HALO"),
                        a("firstdawn_nightfall_undone", "Nightfall Undone", "The night round them cracks: light strikes the foes near them and leaves them glowing.", NOVA, 800, 4000)
                                .reach(0, 12).hurt(2.2, 8).foe(GLOW, 160, 0).shape("DREAM_SHATTER"),
                        a("firstdawn_arms_of_the_morning", "Arms of the Morning", "Two arms of light gather the foes in one place.", PULL, 750, 3900)
                                .reach(20, 10).hurt(1.6, 8).shove(1.3).shape("JIBRIL_SHACKLES")));
        return kit("grace_of_the_first_dawn", Rank.SUR, 0xFFB981, "Dawn Lotus", "first light", List.of(dew, sepal, glide, fan, garden, hands, wounds, night),
                "minecraft:pink_petals", "minecraft:lily_pad", "minecraft:honey_bottle", "minecraft:glow_berries");
    }
}

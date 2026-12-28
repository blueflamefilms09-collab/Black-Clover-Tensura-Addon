#!/usr/bin/env python3
"""Generates the party skills of Allen's party (pack file 6) from one table: PartyTable.java, the NUSkills registration block, lang keys, 32px icons, shop rules, evolution paths.
Run from the repo root: python tools/party/gen_party.py   (idempotent; the generated blocks are marked)."""
import json, os, re
from PIL import Image, ImageDraw

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
J = os.path.join(ROOT, "src/main/java/com/newuniverse/nusmp/skill")
RES = os.path.join(ROOT, "src/main/resources")

# move: id, name, kind, power, range, hits, cooldown s, fx
def M(i, n, k, p=0, r=0, h=1, cd=20, fx=""): return (i, n, k, p, r, h, cd, fx)
H = []  # hero: key, name, colour, glyph, [(skillid, display, tier 0 extra/1 unique/2 ultimate, class, desc, [moves])]
def hero(key, name, col, glyph, skills): H.append((key, name, col, glyph, skills))

hero("krena", "Krena", (90, 170, 255), "sword", [
 ("limit_break", "Limit Break", 0, None, "Krena's extra skill. Ten seconds of +25% damage and speed, then five seconds of weakness.", [M("limit", "Limit Break", "BUFF", 1.25, 0, 1, 60, "dur=10,weak=5,speed")]),
 ("sword_saint", "Sword Saint", 1, None, "Krena's Unique. A saint of the sword: Limit Break, a slash, a flying sword, a fiery dive and a blade that heals.", [
   M("limit", "Limit Break", "BUFF", 1.25, 0, 1, 60, "dur=10,weak=5,speed"), M("slash", "Slash", "STRIKE", 14, 4, 1, 3), M("flying_sword", "Flying Sword", "LINE", 12, 24, 1, 6),
   M("phoenix_break", "Phoenix Break", "DASH", 20, 12, 1, 12, "ignite=6"), M("healing_sword", "Healing Sword", "STRIKE", 8, 4, 1, 8, "selfheal=0.1")]),
 ("heavenly_rider_emperor", "Heavenly Rider Emperor", 2, "KING", "Krena's Ultimate. The dragon rider: Dragon Aura, Super Charge, Dimension Cut and Karma Flight. Limit Break no longer weakens.", [
   M("limit", "Limit Break", "BUFF", 1.25, 0, 1, 40, "dur=10,speed,free"), M("dragon_aura", "Dragon Aura", "BUFF", 1.4, 0, 1, 60, "dur=20,speed"), M("super_charge", "Super Charge", "DASH", 35, 20, 1, 16),
   M("dimension_cut", "Dimension Cut", "STRIKE", 28, 6, 1, 14, "pierce"), M("karma_flight", "Karma Flight", "STRIKE", 25, 8, 1, 20, "karma"), M("slash", "Slash", "STRIKE", 14, 4, 1, 2)]),
])
hero("dogora", "Dogora", (255, 120, 50), "axe", [
 ("full_might", "Full Might", 0, None, "Dogora's extra skill. The next hit lands three times as hard; it costs a fifth of your health and can never kill you.", [M("might", "Full Might", "MIGHT", 3, 0, 1, 30, "cost=0.2")]),
 ("berserk_axe", "Berserk Axe", 1, None, "Dogora's Unique. Full Might, a heavy blow, a blast that breaks the ground and a five-hit slaughter.", [
   M("might", "Full Might", "MIGHT", 3, 0, 1, 30, "cost=0.2"), M("heavy_blow", "Heavy Blow", "STRIKE", 16, 4, 1, 5), M("blast_break", "Blast Break", "AREA", 14, 5, 1, 9, "lift"), M("slaughter", "Slaughter", "STRIKE", 6, 4, 5, 10)]),
 ("annihilation_emperor", "Annihilation Emperor", 2, "KING", "Dogora's Ultimate. Exploding Flame Strike, Formation Breaker and the Asura Double Hit; fire heals him.", [
   M("might", "Full Might", "MIGHT", 3, 0, 1, 25, "cost=0.1"), M("exploding_flame", "Exploding Flame Strike", "AREA", 50, 6, 1, 25, "ignite=8"), M("formation_breaker", "Formation Breaker", "AREA", 10, 8, 1, 20, "breakshield"),
   M("asura_double_hit", "Asura Double Hit", "STRIKE", 22, 5, 2, 12), M("heavy_blow", "Heavy Blow", "STRIKE", 16, 4, 1, 3)]),
])
hero("cecile", "Cecile", (180, 120, 255), "star", [
 ("small_meteor", "Small Meteor", 0, None, "Cecile's extra skill. A small meteor falls where you look (24 damage, a 5-block blast).", [M("meteor", "Small Meteor", "AREA", 24, 5, 1, 60, "target=30,ignite=4")]),
 ("great_mage", "Great Mage", 1, None, "Cecile's Unique. Small Meteor and bolts of fire, ice, lightning and light.", [
   M("meteor", "Small Meteor", "AREA", 24, 5, 1, 60, "target=30,ignite=4"), M("fire_bolt", "Fire Bolt", "STRIKE", 10, 30, 1, 2, "ignite=5"), M("ice_bolt", "Ice Bolt", "STRIKE", 10, 30, 1, 2, "slow"),
   M("lightning_bolt", "Lightning Bolt", "STRIKE", 10, 30, 1, 2, "lift"), M("light_bolt", "Light Bolt", "STRIKE", 10, 30, 1, 2, "undeadx2")]),
 ("magic_emperor", "Magic Emperor", 2, "LORD", "Cecile's Ultimate. Stored Magic, a Sharpened Mind, the Abyss and the Great Meteor.", [
   M("store_magic", "Store Magic", "MIGHT", 3, 0, 1, 25, "cost=0"), M("sharpened_mind", "Sharpened Mind", "BUFF", 1.3, 0, 1, 40, "dur=20,free"), M("abyss", "Abyss", "AREA", 4, 10, 4, 25, "pull"),
   M("great_meteor", "Great Meteor", "AREA", 60, 7, 1, 60, "target=40,ignite=6"), M("fire_bolt", "Fire Bolt", "STRIKE", 10, 30, 1, 2, "ignite=5")]),
])
hero("keel", "Keel", (255, 235, 140), "cross", [
 ("drops_of_god", "Drops of God", 0, None, "Keel's extra skill. One full heal for a friend (or yourself). Five minutes to recover.", [M("drops", "Drops of God", "HEAL", 1.0, 12, 1, 300, "one")]),
 ("saint", "Saint", 1, None, "Keel's Unique. Drops of God, Heal, Cleanse, a Holy Wall and an Undead Break.", [
   M("drops", "Drops of God", "HEAL", 1.0, 12, 1, 300, "one"), M("heal", "Heal", "HEAL", 0.4, 12, 1, 8, "one"), M("cleanse", "Cleanse", "CLEANSE", 0, 12, 1, 12, "team"),
   M("holy_wall", "Holy Wall", "SHIELD", 30, 0, 1, 25, "dur=10"), M("undead_break", "Undead Break", "AREA", 18, 6, 1, 10, "undead")]),
 ("holy_emperor", "Holy Emperor", 2, "LORD", "Keel's Ultimate. The Divine Herb Garden, Cure-All and a Holy Wall; he takes 30% less damage.", [
   M("herb_garden", "Divine Herb Garden", "HEAL", 0.05, 12, 1, 40, "team,regen,dur=20"), M("cure_all", "Cure-All", "CLEANSE", 1.0, 12, 1, 60, "team,heal"), M("drops", "Drops of God", "HEAL", 1.0, 12, 1, 120, "one"),
   M("holy_wall", "Holy Wall", "SHIELD", 60, 0, 1, 20, "dur=10,resist"), M("undead_break", "Undead Break", "AREA", 18, 6, 1, 8, "undead")]),
])
hero("sophie", "Sophie", (90, 220, 150), "leaf", [
 ("great_spirit_manifestation", "Great Spirit Manifestation", 0, None, "Sophie's extra skill. A great spirit rises around you for a moment and strikes the foes close by.", [M("spirit", "Great Spirit", "AREA", 14, 6, 1, 40, "lift")]),
 ("spirit_caller", "Spirit Caller", 1, None, "Sophie's Unique. Two small spirits of fire and water: one burns, one heals.", [
   M("spirit", "Great Spirit", "AREA", 14, 6, 1, 40, "lift"), M("flame_spirit", "Flame Spirit", "AREA", 10, 5, 1, 6, "ignite=5"), M("tide_spirit", "Tide Spirit", "HEAL", 0.2, 12, 1, 12, "team"),
   M("wind_spirit", "Wind Spirit", "BUFF", 1.0, 0, 1, 30, "dur=15,speed,team"), M("earth_spirit", "Earth Spirit", "SHIELD", 20, 0, 1, 25, "dur=10,resist")]),
 ("spirit_master", "Spirit Master", 2, "KING", "Sophie's Ultimate. Four great spirits, the Blessing of the Spirit God, the Spring of Life and the Prayer Dance.", [
   M("four_spirits", "Four Great Spirits", "AREA", 20, 8, 1, 30, "lift,ignite=4,slow"), M("blessing", "Blessing of the Spirit God", "BUFF", 1.3, 0, 1, 60, "dur=20,team,speed,free"),
   M("spring_of_life", "Spring of Life", "HEAL", 1.0, 12, 1, 90, "team"), M("prayer_dance", "Prayer Dance", "HEAL", 0.05, 12, 1, 40, "team,regen,resist,dur=15"), M("spirit", "Great Spirit", "AREA", 14, 6, 1, 8, "lift")]),
])
hero("formar", "Formar", (255, 200, 80), "bow", [
 ("arrow_of_light", "Arrow of Light", 0, None, "Formar's extra skill. A shaft of light that passes through up to five foes (18 damage).", [M("arrow", "Arrow of Light", "LINE", 18, 40, 1, 12, "pierce5")]),
 ("eagle_bow", "Eagle Bow", 1, None, "Formar's Unique. Arrow of Light, Far Sight, a Fire Dragon Shot and a Hard Shot.", [
   M("arrow", "Arrow of Light", "LINE", 18, 40, 1, 12, "pierce5"), M("far_sight", "Far Sight", "MARK", 0, 40, 1, 25, "glow=10"), M("fire_dragon_shot", "Fire Dragon Shot", "LINE", 16, 30, 1, 10, "ignite=6"), M("hard_shot", "Hard Shot", "STRIKE", 14, 40, 1, 6, "pierce")]),
 ("bow_emperor", "Bow Emperor", 2, "LORD", "Formar's Ultimate. The Endless Quiver, Gale and Lightning, a Clear Mirror, a Barrage and the Falling Star Arrow.", [
   M("gale_lightning", "Gale and Lightning", "BUFF", 1.2, 0, 1, 40, "dur=10,speed"), M("clear_mirror", "Clear Mirror", "BUFF", 1.25, 0, 1, 40, "dur=15,free"), M("barrage", "Barrage", "LINE", 10, 40, 3, 14, "pierce5"),
   M("falling_star", "Falling Star Arrow", "LINE", 55, 50, 1, 40, "pierce5"), M("arrow", "Arrow of Light", "LINE", 18, 40, 1, 3, "pierce5")]),
])
hero("merle", "Merle", (180, 150, 110), "fist", [
 ("combine", "Combine", 0, None, "Merle's extra skill. The golem arm grabs and pulls foes in, then punches.", [M("grab", "Golem Arm", "AREA", 6, 8, 1, 20, "pull")]),
 ("golem_pilot", "Golem Pilot", 1, None, "Merle's Unique. The golem arm, a rocket arm, a vibration fist and a cold shell.", [
   M("grab", "Golem Arm", "AREA", 6, 8, 1, 20, "pull"), M("rocket_arm", "Rocket Arm", "LINE", 14, 12, 1, 8), M("vibration_fist", "Vibration Fist", "AREA", 12, 4, 1, 8, "lift"), M("cold_shell", "Cold Shell", "SHIELD", 25, 0, 1, 25, "dur=10,resist")]),
 ("magic_rock_emperor", "Magic Rock Emperor", 2, "KING", "Merle's Ultimate. The Descent of the Dungeon Master, a Super Combine, Eye Beams and the Rail Cannon.", [
   M("dungeon_master", "Descent of the Dungeon Master", "BUFF", 1.5, 0, 1, 90, "dur=30,resist,speed"), M("super_combine", "Super Combine", "SHIELD", 60, 0, 1, 30, "dur=15,resist"),
   M("eye_beams", "Eye Beams", "AREA", 6, 8, 3, 10), M("rail_cannon", "Rail Cannon", "LINE", 65, 40, 1, 30, "pierce5"), M("rocket_arm", "Rocket Arm", "LINE", 14, 12, 1, 4)]),
])
hero("luke", "Luke", (130, 60, 170), "skull", [
 ("hell_of_hunger", "Hell of Hunger", 0, None, "Luke's extra skill. Foes within eight blocks grow weak and slow for ten seconds.", [M("hunger", "Hell of Hunger", "AREA", 0, 8, 1, 30, "weak,slow,dur=10")]),
 ("curse_spirit_user", "Curse Spirit User", 1, None, "Luke's Unique. Hell of Hunger, acid, poison and darkness.", [
   M("hunger", "Hell of Hunger", "AREA", 0, 8, 1, 30, "weak,slow,dur=10"), M("acid", "Acid", "STRIKE", 8, 16, 1, 4, "poison"), M("poison_cloud", "Poison Cloud", "AREA", 5, 6, 1, 10, "poison"), M("darkness", "Darkness", "AREA", 3, 8, 1, 14, "blind")]),
 ("onmyoji", "Onmyoji", 2, "LORD", "Luke's Ultimate. Yin and Yang, a wall of the spirit god, the Poison Swamp Wave and the Killing Seal.", [
   M("yin_yang", "Yin and Yang", "AREA", 0, 10, 1, 40, "weak,slow,dur=20,teamboost"), M("spirit_wall", "Wall of the Spirit God", "SHIELD", 40, 0, 1, 25, "dur=10,resist"),
   M("swamp_wave", "Poison Swamp Wave", "AREA", 8, 9, 1, 20, "poison"), M("killing_seal", "Killing Seal", "STRIKE", 15, 16, 2, 20, "noboss")]),
])
hero("rosalina", "Rosalina", (90, 210, 230), "note", [
 ("mermaid_songstress", "Mermaid Songstress", 0, None, "Rosalina's extra skill. A song that stops the foes around you for two seconds.", [M("song", "Stopping Song", "AREA", 0, 10, 1, 40, "freeze")]),
 ("song_princess", "Song Princess", 1, None, "Rosalina's Unique. Cheer, March and Hymn: one song at a time.", [
   M("song", "Stopping Song", "AREA", 0, 10, 1, 40, "freeze"), M("cheer", "Cheer", "BUFF", 1.1, 0, 1, 30, "dur=20,team,free"), M("march", "March", "BUFF", 1.0, 0, 1, 30, "dur=20,team,speed"), M("hymn", "Hymn", "HEAL", 0.02, 12, 1, 30, "team,regen,dur=20")]),
 ("song_emperor", "Song Emperor", 2, "LORD", "Rosalina's Ultimate. The High Song, a Dance in the Sky and a Requiem for the dead.", [
   M("high_song", "High Song", "BUFF", 1.4, 0, 1, 45, "dur=15,team,speed,free"), M("sky_dance", "Dance in the Sky", "BUFF", 1.0, 0, 1, 40, "dur=15,team,speed,resist"), M("requiem", "Requiem", "AREA", 8, 10, 3, 12, "undead"), M("song", "Stopping Song", "AREA", 0, 10, 1, 10, "freeze")]),
])
hero("igunomas", "Igunomas", (60, 140, 200), "wave", [
 ("overlords_fierce_slash", "Overlord's Fierce Slash", 0, None, "Igunomas' extra skill. A wide slash of twenty damage.", [M("slash", "Fierce Slash", "AREA", 20, 5, 1, 15, "arc")]),
 ("fish_world_king", "Fish World King", 1, None, "Igunomas' Unique, the only one without an Ultimate. A slash, a three-step thrust, a leg sweep and the Water Dragon Break; stronger in water.", [
   M("slash", "Fierce Slash", "AREA", 20, 5, 1, 15, "arc"), M("thrust", "Three-Step Thrust", "STRIKE", 7, 5, 3, 6), M("leg_sweep", "Leg Sweep", "AREA", 8, 4, 1, 8, "lift"), M("water_dragon", "Water Dragon Break", "LINE", 18, 16, 1, 12, "slow")]),
])
hero("shia", "Shia", (255, 140, 90), "paw", [
 ("beast_god_fist", "Beast God Fist", 2, "KING", "Shia's Ultimate, the only one without earlier forms. Six beasts as a combo, and the Beast God Form.", [
   M("wind_claws", "Wind Claws", "STRIKE", 8, 5, 5, 4), M("panther", "Panther", "DASH", 30, 14, 1, 10), M("tiger", "Tiger", "STRIKE", 25, 5, 1, 8, "pierce"), M("bear", "Bear", "AREA", 20, 4, 1, 12, "weak"),
   M("wind_god", "Wind God", "AREA", 24, 6, 1, 14, "lift"), M("exploding_fists", "Endless Exploding Fists", "STRIKE", 12, 5, 6, 20), M("beast_form", "Beast God Form", "BUFF", 1.5, 0, 1, 90, "dur=30,speed,free")]),
])

def jstr(s): return json.dumps(s)

# ---- the passives (the toggle of the skill in the Tensura menu turns them all on or off, like the Veldanava skills): id, name, ATTR/EFFECT, key, amount, condition
# ATTR amount: a fraction of the base value (attack_damage, movement_speed, max_health, attack_speed) or a flat number (armor, knockback_resistance, luck); EFFECT amount: the level.
# An Extra holds the first two, a Unique the first three, an Ultimate all four; the numbers grow with the tier (x1, x1.5, x2).
def P(i, n, t, k, a, c="ALWAYS"): return (i, n, t, k, a, c)
PASS = {
 "krena": [P("keen_edge", "Keen Edge", "ATTR", "attack_damage", 0.08), P("fleet_footed", "Fleet-Footed", "ATTR", "movement_speed", 0.06), P("phoenix_blood", "Phoenix Blood", "EFFECT", "regeneration", 0, "LOW_HP"), P("dragon_heart", "Dragon Heart", "ATTR", "max_health", 0.10)],
 "dogora": [P("heavy_hands", "Heavy Hands", "ATTR", "attack_damage", 0.10), P("thick_hide", "Thick Hide", "ATTR", "armor", 2.0), P("berserker_blood", "Berserker's Blood", "ATTR", "attack_damage", 0.15, "LOW_HP"), P("fire_eater", "Fire Eater", "EFFECT", "fire_resistance", 0)],
 "cecile": [P("spell_power", "Spell Power", "ATTR", "attack_damage", 0.08), P("star_sight", "Star Sight", "EFFECT", "night_vision", 0), P("feather_fall", "Feather Fall", "EFFECT", "slow_falling", 0), P("arcane_ward", "Arcane Ward", "EFFECT", "resistance", 0, "LOW_HP")],
 "keel": [P("healing_hands", "Healing Hands", "EFFECT", "regeneration", 0), P("divine_skin", "Divine Skin", "ATTR", "max_health", 0.10), P("blessed_steps", "Blessed Steps", "ATTR", "movement_speed", 0.04), P("holy_ward", "Holy Ward", "EFFECT", "resistance", 0, "LOW_HP")],
 "sophie": [P("spirit_friend", "Spirit Friend", "ATTR", "movement_speed", 0.05), P("natures_breath", "Nature's Breath", "EFFECT", "water_breathing", 0), P("forest_step", "Forest Step", "EFFECT", "jump_boost", 0), P("spring_blood", "Spring Blood", "EFFECT", "regeneration", 0)],
 "formar": [P("eagle_eye", "Eagle Eye", "EFFECT", "night_vision", 0), P("steady_hand", "Steady Hand", "ATTR", "attack_speed", 0.08), P("light_feet", "Light Feet", "ATTR", "movement_speed", 0.06), P("hawks_focus", "Hawk's Focus", "ATTR", "luck", 1.0)],
 "merle": [P("rock_skin", "Rock Skin", "ATTR", "armor", 3.0), P("golem_strength", "Golem Strength", "ATTR", "attack_damage", 0.08), P("steady_stance", "Steady Stance", "ATTR", "knockback_resistance", 0.4), P("mountain_heart", "Mountain Heart", "ATTR", "max_health", 0.10)],
 "luke": [P("hungers_edge", "Hunger's Edge", "ATTR", "attack_damage", 0.10, "LOW_HP"), P("curse_skin", "Curse Skin", "ATTR", "armor", 2.0), P("dark_sight", "Dark Sight", "EFFECT", "night_vision", 0), P("shadow_step", "Shadow Step", "ATTR", "movement_speed", 0.05)],
 "rosalina": [P("water_dancer", "Water Dancer", "EFFECT", "water_breathing", 0), P("swift_current", "Swift Current", "ATTR", "movement_speed", 0.08, "WATER"), P("lilting_voice", "Lilting Voice", "EFFECT", "regeneration", 0), P("sea_grace", "Sea Grace", "EFFECT", "jump_boost", 0)],
 "igunomas": [P("water_born", "Water Born", "EFFECT", "water_breathing", 0), P("sea_strength", "Sea Strength", "ATTR", "attack_damage", 0.15, "WATER"), P("tide_speed", "Tide Speed", "ATTR", "movement_speed", 0.10, "WATER"), P("scaled_hide", "Scaled Hide", "ATTR", "armor", 2.0)],
 "shia": [P("beast_claws", "Beast Claws", "ATTR", "attack_damage", 0.08), P("wild_legs", "Wild Legs", "ATTR", "movement_speed", 0.08), P("thick_fur", "Thick Fur", "ATTR", "armor", 2.0), P("beast_regen", "Beast Regen", "EFFECT", "regeneration", 0, "LOW_HP")],
}
# ---- the rework (owner-approved proposal docs/owner/handoff/party_rework_proposal.md): new display names (lang only) and new move lists; the old lists stay as OLD behind the setting partyRework
NEWNAME = {"limit_break": "Blade Frenzy", "sword_saint": "Heaven-Cleaver", "heavenly_rider_emperor": "Skyfall Dragon Emperor", "full_might": "Titan's Wrath", "berserk_axe": "Blood-Forged Reaver", "annihilation_emperor": "Cataclysm Emperor",
 "small_meteor": "Falling Star", "great_mage": "Archmage of the Four Rings", "magic_emperor": "Astral Sovereign", "drops_of_god": "Tears of the Saint", "saint": "Sanctuary Warden", "holy_emperor": "Seraph of the Garden",
 "great_spirit_manifestation": "Spirit Awakening", "spirit_caller": "Elemental Conductor", "spirit_master": "Spirit Sovereign", "arrow_of_light": "Lightfall Arrow", "eagle_bow": "Hawk-Eyed Marksman", "bow_emperor": "Celestial Archer-King",
 "combine": "Stone Embrace", "golem_pilot": "Colossus Engineer", "magic_rock_emperor": "Mountain-King's Dominion", "hell_of_hunger": "Famine Curse", "curse_spirit_user": "Hexbinder", "onmyoji": "Grand Seer of Yin and Yang",
 "mermaid_songstress": "Siren's Hush", "song_princess": "Tidesong Maiden", "song_emperor": "Abyssal Choir Sovereign", "overlords_fierce_slash": "Sea-Lord's Slash", "fish_world_king": "Leviathan Lord", "beast_god_fist": "Primal Beast-God Fist"}
FRENZY = M("frenzy", "Frenzy", "BUFF", 1.25, 0, 1, 60, "dur=10,weak=5,speed")
NEWMOVES = {
 "limit_break": [FRENZY, M("riposte", "Riposte", "PARRY", 2, 0, 1, 12, "dur=1.5"), M("wind_step", "Wind Step", "DASH", 8, 6, 1, 6)],
 "sword_saint": [FRENZY, M("crescent_wave", "Crescent Wave", "LINE", 12, 24, 1, 6), M("phoenix_dive", "Phoenix Dive", "DASH", 20, 12, 1, 12, "ignite=6"), M("mending_edge", "Mending Edge", "STRIKE", 8, 4, 1, 8, "selfheal=0.1"), M("guard_break", "Guard Break", "STRIKE", 14, 4, 1, 10, "breakshield")],
 "heavenly_rider_emperor": [M("frenzy", "Frenzy", "BUFF", 1.25, 0, 1, 40, "dur=10,speed,free"), M("dragon_aura", "Dragon Aura", "BUFF", 1.4, 0, 1, 60, "dur=20,speed"), M("super_charge", "Super Charge", "DASH", 35, 20, 1, 16), M("dimension_cut", "Dimension Cut", "STRIKE", 28, 6, 1, 14, "pierce"), M("karma_flight", "Karma Flight", "STRIKE", 25, 8, 1, 20, "karma"), M("wyrm_call", "Wyrm Call", "AREA", 30, 8, 1, 30, "target=30,lift")],
 "full_might": [M("wrath_hit", "Wrath Hit", "MIGHT", 3, 0, 1, 30, "cost=0.2"), M("ground_cleave", "Ground Cleave", "LINE", 10, 10, 1, 8), M("war_roar", "War Roar", "AREA", 0, 6, 1, 20, "slow,dur=4")],
 "berserk_axe": [M("wrath_hit", "Wrath Hit", "MIGHT", 3, 0, 1, 30, "cost=0.2"), M("quake_break", "Quake Break", "AREA", 14, 5, 1, 9, "lift"), M("reavers_frenzy", "Reaver's Frenzy", "STRIKE", 6, 4, 5, 10), M("chain_hook", "Chain Hook", "AREA", 4, 10, 1, 12, "pull"), M("bleeding_edge", "Bleeding Edge", "STRIKE", 10, 4, 1, 8, "poison,dur=4")],
 "annihilation_emperor": [M("wrath_hit", "Wrath Hit", "MIGHT", 3, 0, 1, 25, "cost=0.1"), M("exploding_flame", "Exploding Flame Strike", "AREA", 50, 6, 1, 25, "ignite=8"), M("formation_breaker", "Formation Breaker", "AREA", 10, 8, 1, 20, "breakshield"), M("asura_double_hit", "Asura Double Hit", "STRIKE", 22, 5, 2, 12), M("molten_hide", "Molten Hide", "SHIELD", 40, 0, 1, 30, "dur=12,resist")],
 "small_meteor": [M("star_drop", "Star Drop", "AREA", 24, 5, 1, 60, "target=30,ignite=4"), M("star_spark", "Star Spark", "STRIKE", 8, 30, 1, 3), M("star_veil", "Star Veil", "BUFF", 1.0, 0, 1, 20, "dur=3,speed")],
 "great_mage": [M("star_drop", "Star Drop", "AREA", 24, 5, 1, 60, "target=30,ignite=4"), M("arcane_chain", "Arcane Chain", "STRIKE", 10, 30, 1, 5, "chain=3"), M("mana_ring", "Mana Ring", "SHIELD", 20, 0, 1, 20, "dur=8"), M("gravity_well", "Gravity Well", "AREA", 3, 8, 1, 18, "pull,slow,dur=4"), M("prism_bolt", "Prism Bolt", "STRIKE", 12, 30, 1, 3, "ignite=3,slow")],
 "magic_emperor": [M("great_meteor", "Great Meteor", "AREA", 60, 7, 1, 60, "target=40,ignite=6"), M("abyss", "Abyss", "AREA", 4, 10, 4, 25, "pull"), M("store_magic", "Store Magic", "MIGHT", 3, 0, 1, 25, "cost=0"), M("sharpened_mind", "Sharpened Mind", "BUFF", 1.3, 0, 1, 40, "dur=20,free"), M("arcane_chain", "Arcane Chain", "STRIKE", 10, 30, 1, 4, "chain=3"), M("mana_ring", "Mana Ring", "SHIELD", 30, 0, 1, 15, "dur=8")],
 "drops_of_god": [M("tear", "Tear of the Saint", "HEAL", 1.0, 12, 1, 300, "one"), M("dawn_touch", "Dawn Touch", "HEAL", 0.25, 12, 1, 15, "one"), M("purify", "Purify", "CLEANSE", 0, 12, 1, 12, "one")],
 "saint": [M("tear", "Tear of the Saint", "HEAL", 1.0, 12, 1, 300, "one"), M("sanctuary", "Sanctuary", "SHIELD", 30, 0, 1, 25, "dur=10"), M("radiant_smite", "Radiant Smite", "AREA", 18, 6, 1, 10, "undead"), M("blessing", "Blessing", "HEAL", 0.05, 12, 1, 30, "team,regen,dur=15"), M("dawn_touch", "Dawn Touch", "HEAL", 0.25, 12, 1, 12, "one")],
 "holy_emperor": [M("herb_garden", "Divine Herb Garden", "HEAL", 0.05, 12, 1, 40, "team,regen,dur=20"), M("cure_all", "Cure-All", "CLEANSE", 1.0, 12, 1, 60, "team,heal"), M("last_prayer", "Last Prayer", "PRAYER", 0.5, 12, 1, 120, "dur=60"), M("sanctuary", "Sanctuary", "SHIELD", 60, 0, 1, 20, "dur=10,resist"), M("radiant_smite", "Radiant Smite", "AREA", 18, 6, 1, 8, "undead")],
 "great_spirit_manifestation": [M("spirit_burst", "Spirit Burst", "AREA", 14, 6, 1, 40, "lift"), M("wisp", "Wisp", "HEAL", 0.2, 12, 1, 15, "one"), M("gale_lift", "Gale Lift", "AREA", 4, 6, 1, 12, "lift")],
 "spirit_caller": [M("flame_spirit", "Flame Spirit", "AREA", 10, 5, 1, 6, "ignite=5"), M("tide_spirit", "Tide Spirit", "HEAL", 0.2, 12, 1, 12, "team"), M("wind_spirit", "Wind Spirit", "BUFF", 1.0, 0, 1, 30, "dur=15,speed,team"), M("earth_spirit", "Earth Spirit", "SHIELD", 20, 0, 1, 25, "dur=10,resist"), M("spirit_burst", "Spirit Burst", "AREA", 14, 6, 1, 20, "lift")],
 "spirit_master": [M("four_spirits", "Four Great Spirits", "AREA", 20, 8, 1, 30, "lift,ignite=4,slow"), M("blessing", "Blessing of the Spirit God", "BUFF", 1.3, 0, 1, 60, "dur=20,team,speed,free"), M("spring_of_life", "Spring of Life", "HEAL", 1.0, 12, 1, 90, "team"), M("prayer_dance", "Prayer Dance", "HEAL", 0.05, 12, 1, 40, "team,regen,resist,dur=15"), M("wisp", "Wisp", "HEAL", 0.2, 12, 1, 10, "one")],
 "arrow_of_light": [M("piercing_light", "Piercing Light", "LINE", 18, 40, 1, 12, "pierce5"), M("far_sight", "Far Sight", "MARK", 0, 40, 1, 25, "glow=8"), M("lightstep", "Lightstep", "DASH", 0, 6, 1, 8, "back")],
 "eagle_bow": [M("piercing_light", "Piercing Light", "LINE", 18, 40, 1, 12, "pierce5"), M("fire_dragon_shot", "Fire Dragon Shot", "LINE", 16, 30, 1, 10, "ignite=6"), M("hard_shot", "Hard Shot", "STRIKE", 14, 40, 1, 6, "pierce"), M("falcon_mark", "Falcon Mark", "MARK", 0, 40, 1, 20, "glow=10,weak"), M("evasive_roll", "Evasive Roll", "DASH", 0, 5, 1, 6, "back")],
 "bow_emperor": [M("gale_barrage", "Gale Barrage", "LINE", 10, 40, 3, 14, "pierce5"), M("clear_mirror", "Clear Mirror", "BUFF", 1.25, 0, 1, 40, "dur=15,free"), M("falling_star", "Falling Star Arrow", "LINE", 55, 50, 1, 40, "pierce5"), M("skyline", "Skyline", "BUFF", 1.0, 0, 1, 30, "dur=15,speed"), M("piercing_light", "Piercing Light", "LINE", 18, 40, 1, 3, "pierce5")],
 "combine": [M("golem_arm", "Golem Arm", "AREA", 6, 8, 1, 20, "pull"), M("rock_shell", "Rock Shell", "SHIELD", 15, 0, 1, 20, "dur=8"), M("rubble_throw", "Rubble Throw", "LINE", 10, 12, 1, 8)],
 "golem_pilot": [M("golem_arm", "Golem Arm", "AREA", 6, 8, 1, 20, "pull"), M("rocket_arm", "Rocket Arm", "LINE", 14, 12, 1, 8), M("vibration_fist", "Vibration Fist", "AREA", 12, 4, 1, 8, "lift"), M("shell_shield", "Shell Shield", "SHIELD", 25, 0, 1, 25, "dur=10,resist"), M("repair_kit", "Repair Kit", "HEAL", 0.2, 0, 1, 40, "")],
 "magic_rock_emperor": [M("dungeon_master", "Descent of the Dungeon Master", "BUFF", 1.5, 0, 1, 90, "dur=30,resist,speed"), M("super_combine", "Super Combine", "SHIELD", 60, 0, 1, 30, "dur=15,resist"), M("eye_beams", "Eye Beams", "AREA", 6, 8, 3, 10), M("rail_cannon", "Rail Cannon", "LINE", 65, 40, 1, 30, "pierce5"), M("golem_arm", "Golem Arm", "AREA", 6, 8, 1, 6, "pull")],
 "hell_of_hunger": [M("hunger_aura", "Hunger Aura", "AREA", 0, 8, 1, 30, "weak,slow,dur=10"), M("ravenous_bite", "Ravenous Bite", "STRIKE", 8, 4, 1, 10, "selfheal=0.15"), M("fading_light", "Fading Light", "AREA", 2, 8, 1, 20, "blind")],
 "curse_spirit_user": [M("hunger_aura", "Hunger Aura", "AREA", 0, 8, 1, 30, "weak,slow,dur=10"), M("acid_spit", "Acid Spit", "STRIKE", 8, 16, 1, 4, "poison"), M("poison_cloud", "Poison Cloud", "AREA", 5, 6, 1, 10, "poison"), M("hex_mark", "Hex Mark", "STRIKE", 15, 16, 3, 14, "noboss"), M("spirit_ward", "Spirit Ward", "SHIELD", 15, 0, 1, 20, "dur=8")],
 "onmyoji": [M("yin_yang", "Yin and Yang", "AREA", 0, 10, 1, 40, "weak,slow,dur=20,teamboost"), M("spirit_wall", "Wall of the Spirit God", "SHIELD", 40, 0, 1, 25, "dur=10,resist"), M("swamp_wave", "Poison Swamp Wave", "AREA", 8, 9, 1, 20, "poison"), M("killing_seal", "Killing Seal", "STRIKE", 15, 16, 2, 20, "noboss"), M("hex_mark", "Hex Mark", "STRIKE", 15, 16, 3, 10, "noboss")],
 "mermaid_songstress": [M("hush", "Hush", "AREA", 0, 10, 1, 40, "freeze"), M("lullaby", "Lullaby", "AREA", 0, 10, 1, 25, "slow,dur=6"), M("tide_chant", "Tide Chant", "BUFF", 1.0, 0, 1, 30, "dur=15,team,speed")],
 "song_princess": [M("aria_courage", "Aria of Courage", "BUFF", 1.1, 0, 1, 30, "dur=20,team,free"), M("hymn_tides", "Hymn of the Tides", "HEAL", 0.02, 12, 1, 30, "team,regen,dur=20"), M("marching_song", "Marching Song", "BUFF", 1.0, 0, 1, 30, "dur=20,team,speed"), M("dirge", "Dirge", "AREA", 0, 10, 1, 25, "weak,dur=10")],
 "song_emperor": [M("high_song", "High Song", "BUFF", 1.4, 0, 1, 45, "dur=15,team,speed,free"), M("sky_dance", "Dance in the Sky", "BUFF", 1.0, 0, 1, 40, "dur=15,team,speed,resist"), M("requiem", "Requiem", "AREA", 8, 10, 3, 12, "undead"), M("siren_chorus", "Siren Chorus", "AREA", 0, 14, 1, 45, "freeze"), M("hymn_tides", "Hymn of the Tides", "HEAL", 0.02, 12, 1, 15, "team,regen,dur=20")],
 "overlords_fierce_slash": [M("fierce_slash", "Fierce Slash", "AREA", 20, 5, 1, 15, "arc"), M("tide_step", "Tide Step", "DASH", 0, 8, 1, 8), M("thrust", "Three-Step Thrust", "STRIKE", 7, 5, 3, 8)],
 "fish_world_king": [M("fierce_slash", "Fierce Slash", "AREA", 20, 5, 1, 15, "arc"), M("whirlpool", "Whirlpool", "AREA", 3, 6, 1, 14, "pull,slow,dur=4"), M("water_dragon", "Water Dragon Break", "LINE", 18, 16, 1, 12, "slow"), M("riptide", "Riptide", "DASH", 8, 12, 1, 9), M("leg_sweep", "Leg Sweep", "AREA", 8, 4, 1, 8, "lift")],
}
OLD = {sid: list(mv) for key, name, col, glyph, sk in H for sid, disp, tier, cls, desc, mv in sk}

# a second small move for each Extra (the Extras were a single press): from the hero's own kit
EXTRA_MOVE = {
 "limit_break": M("slash", "Slash", "STRIKE", 10, 4, 1, 4), "full_might": M("heavy_blow", "Heavy Blow", "STRIKE", 12, 4, 1, 6), "small_meteor": M("fire_bolt", "Fire Bolt", "STRIKE", 8, 30, 1, 3, "ignite=4"),
 "drops_of_god": M("heal", "Heal", "HEAL", 0.25, 12, 1, 15, "one"), "great_spirit_manifestation": M("flame_spirit", "Flame Spirit", "AREA", 8, 5, 1, 10, "ignite=4"),
 "arrow_of_light": M("far_sight", "Far Sight", "MARK", 0, 40, 1, 30, "glow=8"), "combine": M("rocket_arm", "Rocket Arm", "LINE", 10, 12, 1, 8), "hell_of_hunger": M("acid", "Acid", "STRIKE", 6, 16, 1, 6, "poison"),
 "mermaid_songstress": M("cheer", "Cheer", "BUFF", 1.1, 0, 1, 40, "dur=15,team,free"), "overlords_fierce_slash": M("thrust", "Three-Step Thrust", "STRIKE", 6, 5, 3, 8),
}
TIER_SCALE = (1.0, 1.5, 2.0)
_H2 = []
for key, name, col, glyph, sk in H:
    sk2 = []
    for sid, disp, tier, cls, desc, moves in sk:
        if sid in EXTRA_MOVE: moves = list(moves) + [EXTRA_MOVE[sid]]
        OLD[sid] = list(moves)                       # the old list, kept behind partyRework = false
        moves = NEWMOVES.get(sid, moves); disp = NEWNAME.get(sid, disp)
        ps = PASS[key][:2 + tier]
        desc = desc + " Toggle it in the skill menu to switch on its passives: " + ", ".join(x[1] for x in ps) + "."
        sk2.append((sid, disp, tier, cls, desc, moves))
    _H2.append((key, name, col, glyph, sk2))
H[:] = _H2
# ---------------------------------------------------------------- PartyTable.java
lines = []
for key, name, col, glyph, sk in H:
    for sid, disp, tier, cls, desc, moves in sk:
        mv = ",\n            ".join("new Move(%s, %s, Kind.%s, %s, %s, %d, %d, %s)" % (jstr(m[0]), jstr(m[1]), m[2], float(m[3]), float(m[4]), m[5], m[6], jstr(m[7])) for m in moves)
        omv = ",\n            ".join("new Move(%s, %s, Kind.%s, %s, %s, %d, %d, %s)" % (jstr(m[0]), jstr(m[1]), m[2], float(m[3]), float(m[4]), m[5], m[6], jstr(m[7])) for m in OLD[sid])
        ps = ", ".join("new Passive(%s, %s, %s, %s, %s, %s)" % (jstr(x[0]), jstr(x[1]), jstr(x[2]), jstr(x[3]), float(x[4]) * (TIER_SCALE[tier] if x[3] not in ("luck",) else 1.0 + 0.5 * tier), jstr(x[5])) for x in PASS[key][:2 + tier])
        lines.append('        new Def(%s, %s, %s, %d, %s, %s, %s,\n            new Move[]{\n            %s},\n            new Move[]{\n            %s},\n            new Passive[]{%s})' % (jstr(sid), jstr(disp), jstr(key), tier, jstr(cls) if cls else "null", jstr(desc), jstr(name), mv, omv, ps))
java = '''package com.newuniverse.nusmp.skill;

import java.util.ArrayList;
import java.util.List;

/**
 * Allen's party (pack file 6): every hero's skills as data. GENERATED by tools/party/gen_party.py, do not edit by hand.
 * Pure Java (no Minecraft classes) so it is tested by PartyTableTest. A move is a bounded action: a cooldown of at least 2 s, at most {@link #MAX_HITS} hits, at most 16 foes (SkillTargets.MAX_FOES).
 */
public final class PartyTable {
    private PartyTable() {}
    public static final int MAX_HITS = 6, MIN_COOLDOWN = 2;
    public enum Kind { STRIKE, AREA, LINE, DASH, BUFF, MIGHT, HEAL, SHIELD, CLEANSE, MARK, PARRY, PRAYER }
    /** id, shown name, kind of action, power (raw damage / multiplier / heal share), range or radius (blocks), hits, cooldown (seconds), fx flags ("a,b=3"). */
    public record Move(String id, String name, Kind kind, double power, double range, int hits, int cooldown, String fx) {
        public boolean has(String flag) { for (String s : fx.split(",")) if (s.equals(flag) || s.startsWith(flag + "=")) return true; return false; }
        public double num(String flag, double dflt) { for (String s : fx.split(",")) if (s.startsWith(flag + "=")) { try { return Double.parseDouble(s.substring(flag.length() + 1)); } catch (NumberFormatException e) { return dflt; } } return dflt; }
    }
    /** tier 0 extra, 1 unique, 2 ultimate; cls = ultimate class name (KING, LORD) or null. */
    /** A passive under the skill's toggle: kind ATTR (an attribute: key, amount = a fraction of the base value, or a flat number for armor, knockback_resistance and luck) or EFFECT (a potion effect: key, amount = the level), when cond is ALWAYS, LOW_HP (health under 35 %) or WATER (in water). */
    public record Passive(String id, String name, String kind, String key, double amount, String cond) {}
    public record Def(String id, String name, String hero, int tier, String cls, String desc, String heroName, Move[] moves, Move[] oldMoves, Passive[] passives) {}
    public static final List<Def> ALL = List.of(
''' + ",\n".join(lines) + ''');
    public static Def byId(String id) { for (Def d : ALL) if (d.id().equals(id)) return d; return null; }
    public static boolean isParty(String id) { return byId(id) != null; }
    /** The ids of every party skill, in table order. */
    public static List<String> ids() { List<String> l = new ArrayList<>(); for (Def d : ALL) l.add(d.id()); return l; }
}
'''
open(os.path.join(J, "PartyTable.java"), "w").write(java)

# ---------------------------------------------------------------- NUSkills registration block
reg = ["    // >>> party skills (generated by tools/party/gen_party.py)"]
for key, name, col, glyph, sk in H:
    for sid, *_ in sk:
        cls = {"krena": "KrenaSkill", "dogora": "DogoraSkill", "cecile": "CecileSkill", "keel": "KeelSkill"}.get(key, "PartyHeroSkill")   # a hero with its own kit class (docs/owner/summoner_pack/party/)
        reg.append('    public static final DeferredHolder<ManasSkill, PartyHeroSkill> %s = SKILLS.register("%s", () -> new %s(PartyTable.byId("%s")));' % (sid.upper(), sid, cls, sid))
reg.append("    // <<< party skills")
p = os.path.join(J, "NUSkills.java"); s = open(p).read()
block = "\n".join(reg) + "\n"
if "// >>> party skills" in s:
    s = re.sub(r"    // >>> party skills.*?    // <<< party skills\n", lambda m: block, s, flags=re.S)
else:
    s = re.sub(r"    // Allen's party \(pack file 6\), first slice.*?\n.*?LIMIT_BREAK.*?\n.*?FULL_MIGHT.*?\n", lambda m: block, s, flags=re.S)
open(p, "w").write(s)

# ---------------------------------------------------------------- lang
lp = os.path.join(RES, "assets/anime_multiverse/lang/en_us.json"); raw = open(lp).read(); cur = json.loads(raw)
add = {}
for key, name, col, glyph, sk in H:
    for sid, disp, tier, cls, desc, moves in sk:
        add["anime_multiverse.skill." + sid] = disp; add["anime_multiverse.skill." + sid + ".description"] = desc + " Party skills work with Hell Mode on."
for k, v in add.items(): cur[k] = v if k not in cur or k.endswith(".description") or True else cur[k]
body = raw.rstrip()[:-1].rstrip()
extra = [(k, v) for k, v in add.items() if json.dumps(k) + ":" not in raw.replace(" ", "")]
changed = {k: v for k, v in add.items() if k in json.loads(raw) and json.loads(raw)[k] != v}
if changed:
    d = json.loads(raw)
    for k, v in changed.items(): d[k] = v
    raw = json.dumps(d, indent=2, ensure_ascii=False) + "\n"
    body = raw.rstrip()[:-1].rstrip()
if extra:
    raw = body + ",\n" + ",\n".join("  %s: %s" % (json.dumps(k), json.dumps(v)) for k, v in extra) + "\n}\n"
json.loads(raw); open(lp, "w").write(raw)

# ---------------------------------------------------------------- icons (tools/party/icons.py: one drawn emblem per hero, tier frame)
import sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import icons
icons.make(H, os.path.join(RES, "assets/anime_multiverse/textures/skill"))

# ---------------------------------------------------------------- shop rules: only extras are sold (the later forms are grown into), a skill with no earlier form is sold on its own
rp = os.path.join(RES, "data/anime_multiverse/skill_shop/rules.json"); r = json.load(open(rp))
for key, name, col, glyph, sk in H:
    first = sk[0][0]
    for sid, *_ in sk[1:]:
        if sk[0][2] == 0: r["first_form"][sid] = first
json.dump(r, open(rp, "w"), indent=1, ensure_ascii=False)

# ---------------------------------------------------------------- evolution paths in SkillEvolution
paths = ["        // >>> party evolution (generated by tools/party/gen_party.py): extra -> unique -> ultimate"]
for key, name, col, glyph, sk in H:
    for a, b in zip(sk, sk[1:]): paths.append("        m.put(NUSkills.%s, NUSkills.%s);" % (a[0].upper(), b[0].upper()))
paths.append("        // <<< party evolution")
ep = os.path.join(J, "SkillEvolution.java"); s = open(ep).read(); blk = "\n".join(paths) + "\n"
if "// >>> party evolution" in s: s = re.sub(r"        // >>> party evolution.*?        // <<< party evolution\n", lambda m: blk, s, flags=re.S)
else: s = s.replace("        if (NUConfig.shinraRework()) m.put(", blk + "        if (NUConfig.shinraRework()) m.put(", 1)
open(ep, "w").write(s)
print("party skills:", sum(len(h[4]) for h in H))

"""The Black Cat chapter of the quest book: her six ranks on one bolt of black lightning, the race skills at the ends of its forks, the sword bond on the sword below.
Its picture and the rank icons: tools/fran_race/gen_quest_page.py, which reads the places from here."""
from spec_qlib import T

# places in cells of the book; the painter uses the same ones
AT = {"intro": (0, 5.8), "rank_1": (1.6, 5.2), "rank_2": (3.4, 4.35), "rank_3": (4.4, 3.05), "rank_4": (6.3, 2.75), "rank_5": (7.3, 1.35), "rank_6": (9.3, .55),
      "reflex": (2.15, 3.8), "prowl": (4.95, 4.65), "mark": (4.95, 1.75), "charge": (7.5, 4.0), "roar": (6.0, .35), "awaken": (8.9, 2.5), "edge": (7.8, -.05), "domain": (10.7, 1.9),
      "bond": (5.0, 5.88), "twin": (7.0, 5.64), "armour": (9.0, 5.39),
      "moon": (.35, 3.35), "cat": (.3, 4.05), "tiger": (2.55, 1.15, 1.22), "hilt": (3.0, 6.12), "tip": (10.6, 5.2)}
FORKS = {"reflex": "rank_1", "prowl": "rank_2", "mark": "rank_3", "charge": "rank_4", "roar": "rank_5", "awaken": "rank_5", "edge": "rank_5", "domain": "rank_6", "hilt": "rank_1"}
IMAGE_CELLS = (-1.5, -1.35, 11.6, 7.15)
SIZE = {"rank_1": 1.4, "rank_2": 1.5, "rank_3": 1.75, "rank_4": 1.85, "rank_5": 1.95, "rank_6": 2.2}      # she grows on the way up
SKILL = "tex:anime_multiverse:textures/skill/%s.png"
RANK = "tex:anime_multiverse:textures/gui/quests/black_cat_%d.png"
PAGE = "anime_multiverse:textures/gui/quests/black_cat.png"


def build(reg):
    c = reg.chapter("black_cat", "journey", "The Black Cat", RANK % 1, "\"They say Black Cats never evolve. Nn. Watch me.\"")
    c.hide_lines = True                                      # the painted lightning is the line
    x0, y0, x1, y1 = IMAGE_CELLS
    c.image(PAGE, (x0 + x1) / 2, (y0 + y1) / 2, x1 - x0, y1 - y0)

    def q(key, title, icon, kind, sub, desc, adv, deps):
        c.q(key, title, AT[key], icon, kind, sub, desc, deps, [T.adv("sword/" + adv)], size=SIZE.get(key), shape="square" if kind == "mile" and key not in SIZE else None)

    c.q("intro", "The Weakest Tribe", AT["intro"], SKILL % "cat_instinct", "intro", "\"No Black Cat has evolved in five hundred years.\"",
        "Everyone laughs at the Black Cats. This page is the way from the bottom of that joke to the top of the sky.\n"
        "How to become one: pick Black Cat when you choose your race, or evolve into it from Beastfolk.\n"
        "Follow the black lightning. The big heads are your ranks, the forks are the skills each rank gives you, and the sword below is your teacher.\n"
        "The numbers here are the normal ones. A server can change them, and your race screen always shows the real count.", (), [T.check("I am ready to climb")])

    q("rank_1", "Nn. A Black Cat", RANK % 1, "step", "\"Small. Quick. Not weak.\"",
      "Become a Black Cat.\n"
      "Your body already helps you: you see in the dark, fall damage is halved, your steps make no sound and your aura comes back 10% faster. 1 hit in 8 sparks black lightning.\n"
      "Hunter's Nose: sneak for 2 seconds and foes within 12 blocks glow for you.", "black_cat", ["intro"])
    q("rank_2", "Out of the Shadow", RANK % 2, "step", "\"They laughed at us. Not tonight.\"",
      "Evolve into a Shadow Cat.\n"
      "You need: 30,000 EP and 5 worthy foes beaten. A worthy foe is a hostile monster with at least 10 health.", "shadow_cat", ["rank_1"])
    q("rank_3", "The Curse Is Broken", RANK % 3, "mile", "\"No Black Cat is weak. Not any more.\"",
      "Evolve into a Black Tiger.\n"
      "You need: 100,000 EP, 10 worthy foes beaten, and 1 wicked foe beaten alone. Wicked foes are undead, daemons and their like with at least 100 health. If someone else hurts it, it does not count.\n"
      "From now on lightning does half damage to you, sprint jumps carry you 30% further, and 1 hit in 5 strikes with black lightning.", "black_tiger", ["rank_2"])
    q("rank_4", "Walk Through the Storm", RANK % 4, "mile", "\"It hurts. Good. I am getting stronger.\"",
      "Evolve into a Storm Tiger.\n"
      "You need: 220,000 EP and 2 edge-of-death survivals. One counts when a hit leaves you alive with a fifth of your health or less, at most once every 10 minutes.", "storm_tiger", ["rank_3"])
    q("rank_5", "Black Celestial Tiger", RANK % 5, "mile", "\"You did it yourself. I am so proud of you.\"",
      "Evolve into a Black Celestial Tiger.\n"
      "You need: 400,000 EP and 5 edge-of-death survivals as a Storm Tiger.\n"
      "Lightning cannot hurt you any more, and the black thunder answers when you call.", "celestial", ["rank_4"])
    q("rank_6", "The Thunder Kneels", RANK % 6, "final", "\"You went further than any Black Cat ever did.\"",
      "Evolve into a Thunder Sovereign, the last step of the line.\n"
      "You need: 1,000,000 EP, and you must be a True Demon Lord or a True Hero.", "thunder_sovereign", ["rank_5"])

    q("reflex", "Too Slow", SKILL % "cat_reflex", "side", "\"You missed.\"",
      "Slip out of a hit with Cat Reflex.\nIt works by itself: 10% of the hits find only your shadow, at most one every 2 seconds.", "cat_reflex", ["rank_1"])
    q("prowl", "Behind You", SKILL % "shadow_prowl", "side", "\"Nn. Over here.\"",
      "Strike a foe out of Shadow Prowl.\nPress the skill: for 8 seconds foes lose sight of you, but bosses do not. Your first hit does 50% more damage and ends it. 30 second wait.", "shadow_prowl", ["rank_2"])
    q("mark", "Prey", SKILL % "predators_mark", "side", "\"I will not lose sight of you.\"",
      "Fill Predator Mark on one foe.\nIt works by itself: every hit in a row on the same foe adds 5% damage, up to 25%. Hit another foe or wait 10 seconds and it is gone.", "predators_mark", ["rank_3"])
    q("charge", "Running With the Storm", SKILL % "storm_charge", "side", "\"Save it up. Then let it all go at once!\"",
      "Let go of a full Storm Charge.\nSprint: every 10 blocks store a charge, up to 3. Your next hit lets them all go, 6 lightning damage each. They fade 15 seconds after you stop.", "storm_charge", ["rank_4"])
    q("roar", "Hear Me", SKILL % "celestial_roar", "side", "\"They stopped laughing.\"",
      "Use Celestial Roar.\nPress the skill: every foe within 8 blocks is slowed and weakened for 5 seconds. 45 second wait.", "celestial_roar", ["rank_5"])
    q("awaken", "Black Thunder", SKILL % "black_thunder_awakening", "mile", "\"Awaken. Black Thunder Advent.\"",
      "Use Black Thunder.\nFor 30 seconds you are faster and stronger, and lightning jumps from every hit. A Thunder Sovereign holds it for 45. 2 minute wait.\n"
      "While it burns you also have Blackbolt Step, a dash through your foe, and Thunder Fang, the bite of the storm.", "black_thunder", ["rank_5"])
    q("edge", "Not Yet", SKILL % "celestial_instinct", "side", "\"Nn. Still standing.\"",
      "Let Death's Edge keep you alive.\nA killing blow leaves you at 1 health instead, once every 10 minutes. Do not count on it twice.", "deaths_edge", ["rank_5"])
    q("domain", "Nobody Moves", SKILL % "sovereigns_domain", "side", "\"Inside this ring, the sky listens to you.\"",
      "Strike a foe with Thunder Domain.\nIt works by itself while Black Thunder is on: every second lightning strikes the nearest foe within 10 blocks for 8 damage.", "sovereigns_domain", ["rank_6"])

    q("bond", "Teacher and Student", SKILL % "shishou", "mile", "\"Teacher is my sword. I am Teacher's wielder.\"",
      "Hold Shishou, the Shinso sword, as its wielder while you are a Black Cat.\nThere is only one of him in the world, so somebody else may hold him already. You do not need him to reach any rank.", "bond", ["rank_1"])
    q("twin", "Two as One", "anime_multiverse:shishou", "side", "\"Now, together!\"",
      "Strike with Twin Cast.\nWhen the sword casts a spell, hit a foe within 5 seconds: that hit does 50% more damage.\nA new sword cannot cast yet. Raise him to level 10 and buy Defence in his System screen.", "twin_cast", ["bond"])
    q("armour", "I Will Not Let You Fall", "minecraft:iron_chestplate", "side", "\"Stay behind me. Or rather, inside me.\"",
      "Let the sword wrap you in its armour.\nIt happens by itself when you fall under 30% health: you take 30% less damage for 10 seconds. 3 minute wait.", "sword_armour", ["bond"])

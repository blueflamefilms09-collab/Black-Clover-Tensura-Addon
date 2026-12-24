"""Black Cat lane (rule 24): the "Reincarnated as a Sword" tab. Events are fired by the blackcat package (NusmpEvents: blackcat.step 1..3, blackcat.awaken,
blackcat.deaths_edge, blackcat.bond, blackcat.twin_cast, blackcat.armour). Titles and texts are written in the voices of Fran and her teacher.
"""
from spec_lib import ev

SW = "sword/"


def build(S):
    add = S.add
    add(SW + "black_cat", "root", "Nn. A Black Cat", "\"Black Cats never evolve? Nn. Watch me.\" - Fran. Become a Black Cat Beastkin.",
        "minecraft:ink_sac", ev("blackcat.step", 1, "1"), xp=15)
    add(SW + "black_tiger", SW + "black_cat", "The Curse Is Broken", "\"No Black Cat is weak. Not any more.\" - Fran. Grow into a Black Tiger Beastkin.",
        "minecraft:tripwire_hook", ev("blackcat.step", 1, "2"), frame="goal", xp=60)
    add(SW + "celestial", SW + "black_tiger", "Black Celestial Tiger", "\"You did it yourself. I am so proud of you, Fran.\" - Teacher. Evolve into a Black Celestial Tiger Beastkin.",
        "minecraft:nether_star", ev("blackcat.step", 1, "3"), frame="challenge", xp=200)
    add(SW + "black_thunder", SW + "celestial", "Black Thunder", "\"Awaken. Black Thunder Advent.\" - Fran. Use Black Thunder Awakening.",
        "minecraft:glowstone_dust", ev("blackcat.awaken"), frame="goal", xp=80)
    add(SW + "deaths_edge", SW + "black_cat", "Not Yet", "\"Nn. Still standing.\" - Fran. Let Death's Edge keep you alive.",
        "minecraft:totem_of_undying", ev("blackcat.deaths_edge"), xp=40)
    add(SW + "bond", SW + "black_cat", "Teacher and Student", "\"Teacher is my sword. I am Teacher's wielder.\" - Fran. Hold the Shinso sword as its wielder while you are a Black Cat.",
        "minecraft:iron_sword", ev("blackcat.bond"), frame="goal", xp=50)
    add(SW + "twin_cast", SW + "bond", "Two as One", "\"Now, together!\" - Teacher. Strike with Twin Cast after the sword casts a spell.",
        "minecraft:blaze_powder", ev("blackcat.twin_cast"), xp=40)
    add(SW + "sword_armour", SW + "bond", "I Will Not Let You Fall", "\"Stay behind me. Or rather, inside me.\" - Teacher. Let the sword wrap you in its armour.",
        "minecraft:iron_chestplate", ev("blackcat.armour"), xp=40)

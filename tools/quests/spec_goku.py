"""CC Goku advancements (docs/owner/handoff/goku.md, rule 24): the Dragon Ball branch of the tree, fed by the Java events the boss fires to the players near him.

Hook: at the end of spec_adv.py, before ``adv_layout.apply(S)``, add the two lines
    import spec_goku  # noqa: E402
    spec_goku.build(S)
(spec_adv.py currently carries an unresolved merge conflict from the ART-2 merge; fix that first, then add the hook.)

Events (Java side, CcGokuMoves.fire / GokuBoss): ``goku.cc.form`` with the form id as the argument when Goku finishes powering up near the player, ``goku.cc.bomb_broken`` (arg ``final``) when the
players break Universe 7's Spirit Bomb. Titles and texts are in-character quotes of the series (the enemy, the rival, Goku himself).
"""
from spec_lib import ev, boss_kill

DB = "dragonball/"


def build(S):
    add = S.add
    add(DB + "cc_goku", "bosses/first", "Capsule Corp's Goku", "\"Wow, you're strong! This is going to be fun!\" - Goku. Face the Goku of the Super Dragon Ball Heroes arc, the boss that grows with the strongest of you.",
        "anime_multiverse:dragon_ball_earth_1", ev("goku.cc.form", 1, "base"), xp=20)
    add(DB + "kaioken", DB + "cc_goku", "Kaio-ken!", "\"Kaio-ken!\" - Goku. See him go red: his power climbs, and so does the strain on his body. That is his weak spot.",
        "minecraft:redstone", ev("goku.cc.form", 1, "kaioken"), xp=30)
    add(DB + "kaioken_20", DB + "kaioken", "Twenty Times, On Top of Blue", "\"Kaio-ken times twenty!\" - Goku. Meet the Blue Kaio-ken at its limit and live.",
        "minecraft:blaze_powder", ev("goku.cc.form", 1, "super_saiyan_blue_kaioken_20"), frame="goal", xp=60)
    add(DB + "universe_tree", DB + "kaioken_20", "The Power of the Universe Tree", "\"The power of the Universe Tree is flowing into me!\" - Goku. See Blue gather golden lightning from the Tree itself.",
        "minecraft:glowstone_dust", ev("goku.cc.form", 1, "super_saiyan_blue_universe_tree"), frame="goal", xp=80)
    add(DB + "mastered", DB + "universe_tree", "My Body Knows", "\"My body... is moving by itself.\" - Goku. Fight him while he is in Mastered Ultra Instinct.",
        "minecraft:nether_star", ev("goku.cc.form", 1, "mastered_ultra_instinct"), frame="challenge", xp=150)
    add(DB + "break_bomb", DB + "mastered", "Break the Universe's Spirit Bomb", "\"Everyone, lend me your energy!\" - Goku. Break Universe 7's Spirit Bomb before it falls: hit him, all together.",
        "minecraft:heart_of_the_sea", ev("goku.cc.bomb_broken", 1, "final"), frame="challenge", xp=200)
    add(DB + "beat_cc_goku", DB + "mastered", "I'll See You Next Time, When I'm Stronger", "\"Heh... that was a great fight. Thanks.\" - Goku. Beat Goku.",
        "minecraft:totem_of_undying", boss_kill("goku_boss"), frame="challenge", xp=300)


    add(DB + "saiyan_blood", DB + "cc_goku", "Blood of a Warrior Race", "\"I am a Saiyan who was raised on Earth!\" - Goku. Take on Saiyan blood with the vial or a wish.",
        "anime_multiverse:saiyan_blood_vial", ev("saiyan.blood", 1), frame="goal", xp=100)

    # the Saiyan race tree
    add(DB + "step_saiyan", DB + "cc_goku", "A Warrior Is Born", "\"I have been waiting for a good fight.\" - Goku. Reach this step of the Saiyan tree.",
        "anime_multiverse:saiyan_blood_vial", ev("saiyan.step", 1, "saiyan"), frame="goal", xp=100)
    add(DB + "step_elite_saiyan", DB + "step_saiyan", "Elite", "\"I am the elite, and do not forget it.\" - Vegeta. Reach this step of the Saiyan tree.",
        "anime_multiverse:saiyan_blood_vial", ev("saiyan.step", 1, "elite_saiyan"), frame="goal", xp=100)
    add(DB + "step_super_saiyan_blood", DB + "step_elite_saiyan", "Golden Blood", "\"You will pay for what you did!\" - Goku. Reach this step of the Saiyan tree.",
        "anime_multiverse:saiyan_blood_vial", ev("saiyan.step", 1, "super_saiyan_blood"), frame="goal", xp=100)
    add(DB + "step_primal_saiyan", DB + "step_super_saiyan_blood", "The Old Strength", "\"The tail is back, and so is the power.\" - Vegeta. Reach this step of the Saiyan tree.",
        "anime_multiverse:saiyan_blood_vial", ev("saiyan.step", 1, "primal_saiyan"), frame="goal", xp=100)
    add(DB + "step_primal_king", DB + "step_primal_saiyan", "King of All Saiyans", "\"Bow. A king stands before you.\" - King Vegeta. Reach this step of the Saiyan tree.",
        "anime_multiverse:saiyan_blood_vial", ev("saiyan.step", 1, "primal_king"), frame="challenge", xp=300)
    add(DB + "step_legendary_saiyan", DB + "step_super_saiyan_blood", "The Legend", "\"My power keeps rising!\" - Broly. Reach this step of the Saiyan tree.",
        "anime_multiverse:saiyan_blood_vial", ev("saiyan.step", 1, "legendary_saiyan"), frame="goal", xp=100)
    add(DB + "step_true_legendary", DB + "step_legendary_saiyan", "Without a Ceiling", "\"There is no top to this.\" - Broly. Reach this step of the Saiyan tree.",
        "anime_multiverse:saiyan_blood_vial", ev("saiyan.step", 1, "true_legendary"), frame="challenge", xp=300)
    add(DB + "step_divine_saiyan", DB + "step_super_saiyan_blood", "The Calm of a God", "\"So this is the world of the gods.\" - Goku. Reach this step of the Saiyan tree.",
        "anime_multiverse:saiyan_blood_vial", ev("saiyan.step", 1, "divine_saiyan"), frame="goal", xp=100)
    add(DB + "step_ultra_instinct_saiyan", DB + "step_divine_saiyan", "Without Thinking", "\"My body is moving on its own.\" - Goku. Reach this step of the Saiyan tree.",
        "anime_multiverse:saiyan_blood_vial", ev("saiyan.step", 1, "ultra_instinct_saiyan"), frame="challenge", xp=300)
    add(DB + "step_ultra_ego_saiyan", DB + "step_divine_saiyan", "Pride of a Destroyer", "\"Hit me harder. It only makes me stronger.\" - Vegeta. Reach this step of the Saiyan tree.",
        "anime_multiverse:saiyan_blood_vial", ev("saiyan.step", 1, "ultra_ego_saiyan"), frame="challenge", xp=300)
    add(DB + "step_half_saiyan", DB + "cc_goku", "Child of Two Worlds", "\"I will protect everyone!\" - Gohan. Reach this step of the Saiyan tree.",
        "anime_multiverse:saiyan_blood_vial", ev("saiyan.step", 1, "half_saiyan"), frame="goal", xp=100)
    add(DB + "step_hidden_potential_saiyan", DB + "step_half_saiyan", "Unlocked", "\"I did not know I had this in me.\" - Gohan. Reach this step of the Saiyan tree.",
        "anime_multiverse:saiyan_blood_vial", ev("saiyan.step", 1, "hidden_potential_saiyan"), frame="goal", xp=100)
    add(DB + "step_beast_saiyan", DB + "step_hidden_potential_saiyan", "The Beast Wakes", "\"You have made me very angry.\" - Gohan. Reach this step of the Saiyan tree.",
        "anime_multiverse:saiyan_blood_vial", ev("saiyan.step", 1, "beast_saiyan"), frame="challenge", xp=300)

    add(DB + "signature_move", DB + "step_elite_saiyan", "My Own Technique", "\"Try to stop this one!\" - Vegeta. Use a signature move of the Saiyan tree.",
        "minecraft:fire_charge", ev("saiyan.signature", 1), frame="goal", xp=60)
    add(DB + "tail_lost", DB + "step_super_saiyan_blood", "Lighter Without It", "\"My tail is gone? Huh. I feel fine!\" - Goku. Outgrow your monkey tail by evolving.",
        "minecraft:string", ev("saiyan.tail_lost", 1), frame="goal", xp=60)
    add(DB + "other_path", DB + "step_super_saiyan_blood", "Another Kind of Strong", "\"There is more than one way past your limits.\" - Whis. Change your Saiyan branch with a Dragon Ball wish.",
        "anime_multiverse:dragon_ball_earth_1", ev("saiyan.path", 1), frame="challenge", xp=150)

    # chunk 2: the 15 character skills taught by the fight (db.skill event, arg = the skill id)
    add(DB + "taught", DB + "beat_cc_goku", "A Student of the Z-Fighters", "\"Not bad. Here, let me show you something.\" - Goku. Learn any Dragon Ball character skill from the fight with Goku.",
        "minecraft:enchanted_book", ev("db.skill", 1), frame="goal", xp=100)
    add(DB + "taught_5", DB + "taught", "A Fighter of Many Schools", "\"Everyone has something to teach you, kid.\" - Master Roshi. Learn five different character skills.",
        "minecraft:book", ev("db.skill", 5), frame="goal", xp=150)
    add(DB + "taught_15", DB + "taught_5", "The Whole Z-Fighter Team", "\"We fight together, as one team!\" - Krillin. Learn all fifteen Dragon Ball character skills.",
        "minecraft:nether_star", ev("db.skill", 15), frame="challenge", xp=400)

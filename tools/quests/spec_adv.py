"""The advancement tree "Multiverse of Anime" (single source of truth; gen_advancements.py writes the JSON and the lang fragment).

Why: the tree is large (hundreds of nodes, 105 of them one per magic family), so it is built from short tables and loops instead of
hand written JSON; the quest pack (spec_quests*.py) points its advancement tasks at these paths, which keeps the two in sync.

Branches (folders): start, magic, spells, arcs, bosses, relics, weapons, dungeon, spirits, squads, world, challenges, future.
"""
from spec_lib import _crit
from spec_lib import (Spec, ev, ev_any, ev_all, tick, impossible, have, killed, boss_kill, dimension, talk, effect, consume, slug,
                      _crit)
from spec_magic import MAGICS, RESTRICTED, WITHDRAWN, BRANCHES

S = Spec()
add = S.add

# 3.44.0: the tab has its own seamless background (tools/quests/gen_tab_background.py); the old altar tile was "anime_multiverse:textures/block/grimoire_altar_top.png"
ROOT_BG = "anime_multiverse:textures/gui/advancements/multiverse_weave.png"


def AND(*crits):
    """All of several criteria specs (each keeps its own all / any meaning)."""
    lst, req = [], []
    for i, c in enumerate(crits):
        names = []
        for n, t, cond in c["list"]:
            nn = "%s%d_%s" % ("abcdefghijklmnop"[i], len(lst), n)
            lst.append((nn, t, cond))
            names.append(nn)
        if c["mode"] == "any":
            req.append(names)
        else:
            req.extend([n] for n in names)
    return {"mode": "req", "list": lst, "req": req}


def anyof(*crits):
    """Any one of several criteria specs: the union of their criteria, satisfied by whichever happens first."""
    lst = []
    for i, c in enumerate(crits):
        for n, t, cond in c["list"]:
            lst.append(("%s%d_%s" % ("abcdefghijklmnop"[i], len(lst), n), t, cond))
    return {"mode": "any", "list": lst}


# ================================================================================================================= root
add("root", None, "Multiverse of Anime",
    "Grimoires, relics and dungeons of many worlds. Every spell you cast and every foe you fell is written down here.",
    "anime_multiverse:grimoire", tick(), frame="task", toast=False, chat=False, background=ROOT_BG)

# ================================================================================================================ start
st = "start/"
add(st + "first_grimoire", "root", "A Grimoire of Your Own", "\"A grimoire chooses its master, not the other way round.\" - the Wizard King. Receive your grimoire, the book that will carry your magic.",
    "anime_multiverse:grimoire", ev("grimoire.received"), xp=10)
add(st + "open_book", st + "first_grimoire", "Open the Cover", "\"Come on, open it! I want to see what is written in there!\" - Asta. Open your grimoire and read its first pages.",
    "anime_multiverse:grimoire_summons", ev("grimoire.opened"), xp=5)
add(st + "own_sign", st + "open_book", "A Sign of Its Own", "\"Two magics in one book? Then its page must draw a sign nobody has ever seen.\" - the Tower Wizard. Receive a grimoire in which two magics have fused, and look at its page.",
    "anime_multiverse:grimoire", ev("grimoire.fused"), xp=20)
add(st + "spell_page", st + "open_book", "Every Spell Has a Page", "\"The pages turn by themselves to the spell I need. It is as if the book were listening.\" - Yuno. Change your spell while your grimoire is open and watch it turn to that page.",
    "anime_multiverse:grimoire", ev("grimoire.turned"), xp=10)
add(st + "ceremony", st + "first_grimoire", "The Acceptance Ceremony",
    "\"At fifteen, the grimoire chooses you.\" - the Tower priest. Take part in the Grimoire Acceptance Ceremony and let a grimoire choose you.",
    "anime_multiverse:grimoire_altar", ev("ceremony.completed"), frame="goal", xp=30)
add(st + "wiki_book", st + "first_grimoire", "Ask the Archive", "\"Everything is written down somewhere.\" - the Archivist. Hold the Multiverse Wiki and search it.",
    "anime_multiverse:multiverse_wiki", have("anime_multiverse:multiverse_wiki"), xp=5)
add(st + "questionnaire", st + "first_grimoire", "The Wizard's Questions",
    "\"Answer honestly, child. The soul cannot be lied to.\" - the Tower Wizard. Answer every question of the Tower Wizard and learn which magic is born in you.",
    "minecraft:enchanted_book", ev("wizard.questionnaire"), xp=15)
add(st + "despair_leaf", st + "first_grimoire", "Never Give Up?",
    "\"Despair... and the fifth leaf opens. A devil likes a broken heart.\" - a voice in your grimoire. Die with a four-leaf or double-spade grimoire and come back with it darkened.",
    "anime_multiverse:grimoire_altar", ev("grimoire.despair"), frame="goal", xp=30)
add(st + "spell_pick", st + "first_grimoire", "Straight to the Page",
    "\"I already know which page I want.\" - a Magic Knight. Pick a spell from your spell book or spell wheel.",
    "minecraft:book", ev("grimoire.pick"), xp=10)
add(st + "meet_wizard", st + "first_grimoire", "A Word with the Wizard", "\"Ah, a new face. Sit down, sit down, I have questions for you.\" - the Tower Wizard. Speak with the wizard of a Grimoire Tower.",
    "minecraft:book", talk("anime_multiverse:tower_wizard"), xp=5)
add(st + "tower_letter", "root", "A Letter with a Clover Seal", "\"A tower knows your name. Do not keep it waiting.\" - the letter. Read your Grimoire Summons: it tells you the way to the great Grimoire Tower.",
    "anime_multiverse:grimoire_summons", ev("tower.letter"), xp=5)
add(st + "tower_found", st + "tower_letter", "Wipe Your Boots", "\"OH! You are here for your grimoire ceremony! Come, come!\" - the Tower Wizard. Walk into the great Grimoire Tower.",
    "minecraft:bookshelf", ev("tower.found"), frame="goal", xp=15)
add(st + "tower_secret", st + "tower_found", "The Ninth Pillar", "\"Eight pillars hold the stars. Whoever counts nine should look behind it.\" - a note in the margin. Find what is hidden at the very top of the great Grimoire Tower.",
    "minecraft:chest", ev("tower.secret"), frame="challenge", hidden=True, xp=50)
add(st + "tower_choice", st + "first_grimoire", "It Has Found You",
    "\"The shelf answers. It always answers somebody.\" - the Tower Wizard. Take one of the three roads of the Grimoire Tower and let a grimoire find you.",
    "anime_multiverse:grimoire", ev("tower.choice"), frame="goal", xp=20)
add(st + "path_chosen", st + "tower_choice", "I Know What I Want", "\"Then say its name out loud.\" - the Tower Wizard. Take the Chosen Path and pick your own magic.",
    "minecraft:writable_book", ev("tower.choice", arg="chosen"), xp=5)
add(st + "path_fate", st + "tower_choice", "Close Your Eyes", "\"Brave. Or lazy. Both have worked.\" - the Tower Wizard. Take the road of Fate and leave everything to luck.",
    "minecraft:rabbit_foot", ev("tower.choice", arg="fate"), xp=5)
add(st + "fate_big", st + "path_fate", "Luck Has a Favourite", "\"Do not look so surprised. Well. Look a little surprised.\" - the Tower Wizard. Draw the rarest gift of Fate: more EP, for good.",
    "minecraft:nether_star", ev("tower.fate", arg="big"), frame="challenge", hidden=True, xp=50)
add(st + "first_spell", st + "open_book", "First Spell", "\"Magic is not in the book. It is in your will.\" - Yuno. Cast a spell from your grimoire.",
    "minecraft:blaze_powder", ev("spell.cast"), xp=10)
add(st + "mana_use", st + "first_spell", "Spending Mana", "\"Mana is a river. Spend it wisely, and it will rise again.\" - Mereoleona. Cast twenty-five spells. Every spell costs mana, and mana refills slowly.",
    "minecraft:lapis_lazuli", ev("spell.cast", 25), xp=10)
add(st + "casts_50", st + "first_spell", "Practice Makes Perfect", "\"One more! One more! I am not done yet!\" - Asta. Cast fifty spells. Mastery comes from successful casts.",
    "minecraft:experience_bottle", ev("spell.cast", 50), xp=20)
add(st + "casts_500", st + "casts_50", "Tireless Caster", "\"Talent is a seed. Five hundred casts is the rain.\" - Captain Yami. Cast five hundred spells.", "minecraft:nether_star",
    ev("spell.cast", 500), frame="goal", xp=75)
add(st + "first_page", st + "first_spell", "A New Page", "\"The book has grown with you. Look, a new page.\" - the Wizard King. Unlock a new page of your grimoire through mastery.",
    "minecraft:writable_book", ev("page.unlocked"), xp=10)
add(st + "pages_5", st + "first_page", "Five Pages Deep", "\"Five pages, and you still think you are weak?\" - Noelle. Unlock five pages.", "minecraft:written_book",
    ev("page.unlocked", 5), xp=25)
add(st + "pages_10", st + "pages_5", "A Full Grimoire", "\"A grimoire this thick has seen many battles, and so have you.\" - Julius. Unlock ten pages: a grimoire that has grown with its master.",
    "minecraft:enchanted_book", ev("page.unlocked", 10), frame="goal", xp=60)
add(st + "mastery", st + "pages_10", "Mastery", "\"I surpass my limits right here, right now!\" - Asta. Fill the mastery bar of a grimoire completely.", "minecraft:nether_star",
    ev("mastery.max"), frame="challenge", xp=200)
add(st + "magic_stone", st + "first_grimoire", "Crystallised Mana", "\"Mana crystals do not lie. Where there are stones, there is a dungeon.\" - a Magic Knight. Pick up a magic stone, the dungeon's currency.",
    "anime_multiverse:magic_stone", have("anime_multiverse:magic_stone"), xp=5)
add(st + "five_grimoires", st + "first_grimoire", "Collector of Covers", "\"So many covers, and each one hungry for a new master.\" - the Archivist. Receive five grimoires over your journeys.",
    "minecraft:lectern", ev("grimoire.received", 5), frame="goal", xp=40)

# ================================================================================================================ magic
GROUPS = [
    # id, name, hub icon, blurb
    ("flame", "Flame Soul", "minecraft:blaze_powder", "fire, blast and molten stone"),
    ("water", "Water Soul", "minecraft:water_bucket", "tides, frost, mist and silver"),
    ("wind", "Wind Soul", "minecraft:feather", "gales, stars, storms and wings"),
    ("earth", "Earth Soul", "minecraft:oak_sapling", "stone, plants, metal and crystal"),
    ("light", "Light Soul", "minecraft:glowstone_dust", "light, lightning and the sword"),
    ("darkness", "Darkness Soul", "minecraft:ink_sac", "shadow, curses, venom and demons"),
    ("space", "Space Soul", "minecraft:ender_pearl", "rifts, mirrors, gravity and barriers"),
    ("time", "Time Soul", "minecraft:clock", "the hour, seals and wards"),
    ("battle", "Battle Soul", "minecraft:iron_sword", "bodies, bones, blood and steel"),
    ("fantasy", "Fantasy Soul", "minecraft:enchanted_book", "dreams, threads, songs and tricks"),
    ("empty", "Empty Soul", "minecraft:barrier", "the magics no soul is born with"),
]
G_ICON = {g[0]: g[2] for g in GROUPS}
FAM = {}
for mid, name, grp in MAGICS:
    FAM.setdefault(grp, []).append((mid, name))

add("magic/awakening", "root", "The Awakening of Magic", "Cast three spells and let the world learn your name.",
    "anime_multiverse:grimoire", ev("spell.cast", 3), frame="goal", xp=15)
for gid, gname, gicon, blurb in GROUPS:
    fams = FAM[gid]
    add("magic/soul_" + gid, "magic/awakening", gname,
        "Cast any magic of the %s (%s)." % (gname, blurb), gicon, ev_any(*[("spell.cast", m) for m, _ in fams]), frame="goal", xp=20)
    for mid, name in fams:
        restricted = mid in RESTRICTED
        add("magic/cast_" + mid, "magic/soul_" + gid, name + " Magic",
            ("Cast a spell of %s Magic. This magic is never rolled for a soul: it comes from a devil, a command or an admin." % name)
            if restricted else "Cast a spell of %s Magic." % name,
            gicon, ev("spell.cast", 1, mid), frame="challenge" if restricted else "task", xp=60 if restricted else 8)
    add("magic/signature_" + gid, "magic/soul_" + gid, gname + ": Signature",
        "Cast a signature page of any magic of the %s." % gname, gicon,
        ev_any(*[("spell.cast.signature", m) for m, _ in fams]), frame="goal", xp=40)
    add("magic/master_" + gid, "magic/signature_" + gid, gname + ": All Magics",
        "Cast every magic of the %s at least once (%d in all)." % (gname, len([m for m, _ in fams if m not in WITHDRAWN])), gicon,
        ev_all(*[("spell.cast", m) for m, _ in fams if m not in WITHDRAWN]), frame="challenge", xp=150 + 10 * len(fams))
for n, ttl, desc, fr, xp in [(5, "Five Kinds of Magic", "Cast five different magics.", "task", 20),
                             (10, "Ten Kinds of Magic", "Cast ten different magics.", "goal", 40),
                             (25, "Two-and-Twenty-Five", "Cast twenty-five different magics.", "goal", 80),
                             (50, "Half a Hundred", "Cast fifty different magics.", "challenge", 200),
                             (105, "Every Magic There Is", "Cast a hundred different magics.", "challenge", 1000)]:
    add("magic/distinct_%d" % n, "magic/awakening", ttl, desc, "minecraft:nether_star" if n >= 50 else "minecraft:enchanted_book",
        ev("spell.distinct", min(n, 100)), frame=fr, xp=xp)                       # distinct_105 keeps its id; since the owner had magics removed it asks for 100
# the crafted Reinforcement spells (book.CraftedSpells): "spell.crafted" <metal> when a page is written into the grimoire
add("magic/crafted_iron", "magic/awakening", "Muscle Magic", "\"I trained my body because I had no magic. You get both!\" - Asta. Craft an Iron Reinforcement Page and write it into your grimoire.",
    "anime_multiverse:reinforcement_page_iron", ev("spell.crafted", 1, "iron"), xp=20)
add("magic/crafted_hihiirokane", "magic/crafted_iron", "Surpass Your Limits", "\"Surpass your limits. Right here, right now!\" - Yami. Write Hihi'irokane Reinforcement into your grimoire.",
    "anime_multiverse:reinforcement_page_hihiirokane", ev("spell.crafted", 1, "hihiirokane"), frame="challenge", xp=150)

# the nine mastery branches used by the quest chapter "Magic Mastery": one signature and one all-casts advancement each
NAME = {m: n for m, n, _ in MAGICS}
for bid, btitle, bicon, bblurb, bfams in BRANCHES:
    add("magic/branch_%s_signature" % bid, "magic/awakening", btitle + ": Signature",
        "Cast a signature page of any magic in this branch (%s)." % bblurb, bicon,
        ev_any(*[("spell.cast.signature", m) for m in bfams]), frame="goal", xp=40)
    add("magic/branch_%s_all" % bid, "magic/branch_%s_signature" % bid, btitle + ": Every Magic",
        "Cast each of the %d magics of this branch at least once (%s)." % (len([m for m in bfams if m not in WITHDRAWN]), ", ".join(NAME[m] for m in [m for m in bfams if m not in WITHDRAWN][:4]) + ", ..."),
        bicon, ev_all(*[("spell.cast", m) for m in bfams if m not in WITHDRAWN]), frame="challenge", xp=100 + 8 * len(bfams))

# =============================================================================================================== spells
sp = "spells/"
add(sp + "signature", "root", "A Signature Spell", "Cast the signature page of a grimoire: the spell a mage is known by.",
    "minecraft:nether_star", ev("spell.cast.signature"), frame="goal", xp=30)
add(sp + "signature_10", sp + "signature", "Known by Name", "Cast signature pages ten times.", "minecraft:beacon",
    ev("spell.cast.signature", 10), xp=40)
add(sp + "signature_50", sp + "signature_10", "A Legend in the Making", "Cast signature pages fifty times.", "minecraft:beacon",
    ev("spell.cast.signature", 50), frame="goal", xp=100)
add(sp + "merged", sp + "signature", "Two Magics, One Spell", "Merge two magics into a single spell.", "minecraft:smithing_table",
    ev("magic.merged"), frame="goal", xp=60)
add(sp + "merged_5", sp + "merged", "Alchemist of Magic", "Merge magics five times.", "minecraft:smithing_table",
    ev("magic.merged", 5), frame="challenge", xp=150)
add(sp + "engraved", sp + "signature", "Engraved", "Engrave a weapon at the Relic Forge with a Tensura engraving.", "minecraft:grindstone",
    ev("weapon.engraved"), xp=25)
CHAR = [
    ("dimension_slash_equinox", "Yami: Dimension Slash", "Unlock Yami Sukehiro's dimension-cutting page."),
    ("unite_canis", "Nacht: Unite, Canis", "Unlock Nacht Faust's shadow-beast page."),
    ("thunder_fiend", "Luck: Thunder Fiend", "Unlock Luck Voltia's thunder page."),
    ("curse_workers_neighbor", "Gordon: Curse Workers", "Unlock Gordon Agrippa's page."),
    ("raging_black_bull", "Henry: Raging Black Bull", "Unlock Henry Legolant's page."),
    ("revelation_of_the_cowardly", "Zora: Revelation", "Unlock Zora Ideale's page."),
    ("leo_rugiens", "Fuegoleon: Leo Rugiens", "Unlock the Vermillion lion page."),
    ("spirit_of_zephyr", "Yuno: Spirit of Zephyr", "Unlock Yuno's wind-spirit page."),
    ("yggdrasil", "William: Yggdrasil", "Unlock William Vangeance's World Tree page."),
    ("ripper_cut", "Jack: Ripper Cut", "Unlock Jack the Ripper's page."),
    ("painted_menagerie", "Rill: Painted Menagerie", "Unlock Rill Boismortier's painting page."),
    ("glamour_world", "Dorothy: Glamour World", "Unlock Dorothy Unsworth's dream page."),
    ("vortex_shield", "Kaiser: Vortex Shield", "Unlock Kaiser Granvorka's storm page."),
    ("mercury_rain", "Nozel: Mercury Rain", "Unlock Nozel Silva's mercury page."),
    ("branching_array", "Secre: Branching Array", "Unlock Secre Swallowtail's sealing page."),
    ("thread_trap", "Vanessa: Thread Trap", "Unlock Vanessa Enoteca's thread page."),
    ("paladin_conversion", "Lucius: Paladin Conversion", "Unlock Lucius Zogratis' soul page."),
    ("true_soul_corpse", "Rades: True Soul Corpse", "Unlock Rades Spirito's soul-corpse page."),
    ("song_crescendo", "Kahono: Song Crescendo", "Unlock Kahono's song page."),
    ("butoh_dance", "Kiato: Butoh Dance", "Unlock Kiato's dance page."),
]
add(sp + "characters", sp + "signature", "Walk in Their Shoes", "Unlock a page that belongs to one of the canon mages.",
    "minecraft:player_head", ev_any(*[("page.unlocked", pid) for pid, _, _ in CHAR]), frame="goal", xp=40)
for pid, ttl, desc in CHAR:
    add(sp + "page_" + pid, sp + "characters", ttl, desc, "minecraft:writable_book", ev("page.unlocked", 1, pid), xp=15)
add(sp + "characters_all", sp + "characters", "The Whole Roster", "Unlock the canon page of every mage listed under Walk in Their Shoes.",
    "minecraft:totem_of_undying", ev_all(*[("page.unlocked", pid) for pid, _, _ in CHAR]), frame="challenge", xp=500)
SPECIAL = [
    # id, title, desc, icon, event key, event arg
    ("butoh", "The Dance Begins", "Start a Butoh dance.", "minecraft:note_block", "butoh.dance", None),
    ("song", "A Song Takes Hold", "Sing a Song Magic song and let it pulse.", "minecraft:jukebox", "song.sung", None),
    ("corpse", "The Dead Rise", "Raise a soul corpse.", "minecraft:wither_skeleton_skull", "corpse.raised", None),
    ("paladin", "Paladin Conversion", "Turn a soul into a paladin.", "minecraft:totem_of_undying", "paladin.converted", None),
    ("rouge", "Rouge Is Safe", "Save Rouge, the cat of the thread witch.", "minecraft:string", "rouge.saved", None),
    ("thread_trap", "Caught in the Web", "Spring a thread trap.", "minecraft:string", "thread.trap", None),
    ("shadow_travel", "Through the Shadows", "Travel through the shadows.", "minecraft:ender_eye", "shadow.travel", None),
    ("time_stop", "Stop the Clock", "Stop time.", "minecraft:clock", "time.stop", None),
    ("unite_canis", "Unite: Canis", "Take the Canis form.", "minecraft:bone", "unite.mode", "canis"),
    ("unite_equus", "Unite: Equus", "Take the Equus form.", "minecraft:saddle", "unite.mode", "equus"),
    ("unite_felis", "Unite: Felis", "Take the Felis form.", "minecraft:string", "unite.mode", "felis"),
    ("unite_gallus", "Unite: Gallus", "Take the Gallus form.", "minecraft:feather", "unite.mode", "gallus"),
]
add(sp + "special", sp + "signature", "Strange Arts", "Use one of the mod's special arts.", "minecraft:amethyst_shard",
    ev_any(*[(k, a) for _, _, _, _, k, a in SPECIAL]), frame="goal", xp=20)
for key, ttl, desc, icon, k, a in SPECIAL:
    add(sp + "art_" + key, sp + "special", ttl, desc, icon, ev(k, 1, a), xp=10)
add(sp + "unite_all", sp + "special", "Four Forms of the Shadow", "Take all four Unite forms: Canis, Equus, Felis and Gallus.",
    "minecraft:ender_eye",
    ev_all(("unite.mode", "canis"), ("unite.mode", "equus"), ("unite.mode", "felis"), ("unite.mode", "gallus")),
    frame="challenge", xp=200)

# =============================================================================================================== bosses
bo = "bosses/"
BOSSES = [
    # entity path, title, desc, icon, frame, xp, kind ('event' = boss_kill, 'kill' = vanilla kill only is not used)
    ("dante_zogratis", "Dante, Gravity Incarnate", "\"Kneel. Gravity answers to me.\" - Dante Zogratis. Defeat Dante Zogratis, the gravity of the Dark Triad.", "anime_multiverse:dante_gravity_crown", "goal", 150),
    ("vanica_zogratis", "Vanica, Mistress of Curses", "\"Every curse I weave finds its owner, darling.\" - Vanica Zogratis. Defeat Vanica Zogratis, the curse-weaver.", "minecraft:ender_eye", "goal", 150),
    ("zenon_zogratis", "Zenon, the Spatial Hunter", "\"There is no wall I cannot walk through.\" - Zenon Zogratis. Defeat Zenon Zogratis, who walks between the gates.", "anime_multiverse:zenon_spatial_ring", "goal", 150),
    ("lucius_zogratis", "Lucius, the Final Hour", "\"Is this all the world sends against me?\" - Lucius Zogratis. Defeat Lucius Zogratis in his arena.", "anime_multiverse:zogratis_hourglass", "challenge", 600),
    ("zagred", "Zagred, the Devil of the Word", "\"Sign here, little one, and your wish is mine.\" - Zagred. Defeat Zagred.", "anime_multiverse:last_word", "challenge", 500),
    ("devil_avatar", "The Devil's Avatar", "\"A shadow of a devil is still a devil.\" - a fallen Magic Knight. Defeat the Devil Avatar.", "anime_multiverse:devil_horn", "challenge", 400),
    ("goliath", "Goliath", "\"The floor shakes... it is waking up.\" - a dungeon explorer. Defeat Goliath, the stone giant that guards a floor of the dungeon.", "minecraft:heavy_core", "goal", 200),
    ("charybdis_spawn", "Spawn of Charybdis", "\"The water is pulling us down! Hold on!\" - a drowning sailor. Defeat the Spawn of Charybdis in its basin.", "minecraft:nautilus_shell", "goal", 200),
    ("floor_warden", "The Floor Warden", "\"None leave this floor unless I allow it.\" - the Warden. Defeat a Warden of the Labyrinth.", "minecraft:iron_bars", "goal", 120),
    ("god_of_order", "The God of Order", "\"Every relic is entered in my ledger. Every debt will be collected.\" - the God of Order. Defeat the God of Order, judge of the relic ledger.", "anime_multiverse:notice_of_order", "challenge", 600),
    ("wind_spirit_lord", "Lord of the Gale", "\"The wind remembers every name, and it does not forgive.\" - the Wind Spirit Lord. Defeat the Wind Spirit Lord.", "minecraft:feather", "goal", 120),
    ("grimoire_daemon", "Daemon of the Grimoire", "\"I am the hunger the book was written to hold.\" - a Grimoire Daemon. Defeat a Grimoire Daemon.", "minecraft:wither_skeleton_skull", "goal", 80),
]
add(bo + "first", "root", "First Blood", "\"Every legend starts with one fallen giant.\" - a veteran hunter. Defeat any boss of the Multiverse.", "minecraft:iron_sword", ev("boss.defeated"), xp=40)
for path, ttl, desc, icon, fr, xp in BOSSES:
    add(bo + path, bo + "first", ttl, desc, icon, boss_kill(path), frame=fr, xp=xp)
add(bo + "nameless_lich", bo + "first", "King of the Dead", "\"Kneel before the crown. All of you will serve me in the end.\" - Nameless, the Lich. Defeat Nameless on his Floating Island, the king of the dead Jean du Vix warned you about.",
    "anime_multiverse:nameless_sceptre", ev("boss.defeated", 1, "nameless_lich"), frame="challenge", xp=500)
add(bo + "nameless_ascend", bo + "first", "The Necromancer's Favour", "\"Take me to the island, and I will show you what is wrong with the dead.\" - Jean du Vix. Let Jean du Vix carry you up to Nameless's Floating Island.",
    "anime_multiverse:dark_master_staff", ev("nameless.ascend"), xp=80)
add(bo + "legendary_skeleton", bo + "nameless_ascend", "The Knight Who Would Not Lie Down", "\"He still guards the ninth floor, though nothing is left to guard.\" - Jean du Vix. Defeat the Legendary Skeleton.",
    "anime_multiverse:death_gaze", boss_kill("legendary_skeleton"), frame="goal", xp=200)
add(bo + "elder_zombie_spearer", bo + "nameless_ascend", "The Elder's Chains", "\"Her spear is faster than her chains, and her chains are faster than you.\" - Jean du Vix. Defeat the Elder Zombie Greater Spearer.",
    "anime_multiverse:elders_spear", boss_kill("elder_zombie_spearer"), frame="goal", xp=200)
add(bo + "ogre_zombie", bo + "nameless_ascend", "Horn and Hunger", "\"Do not let him hit you twice. Do not let him hit you once, if you can help it.\" - Jean du Vix. Defeat the Ogre Zombie.",
    "minecraft:bone", boss_kill("ogre_zombie"), frame="goal", xp=200)
add(bo + "veldanava_great", bo + "nameless_lich", "He Stayed to Watch", "\"You did not fall, and you did not hide. Come closer. This one I do not show to everyone.\" - Veldanava. Beat Nameless in a great fight, so that Veldanava holds out one more skill.",
    "minecraft:dragon_head", ev("nameless.great"), frame="challenge", xp=300)
add(bo + "nameless_sceptre", bo + "nameless_lich", "The Hollow Sovereign's Sceptre", "\"A sceptre of bone and violet fire... it hums with every soul it ever took.\" - Jean du Vix. Take the Hollow Sovereign's Sceptre from the fallen lich.",
    "anime_multiverse:nameless_sceptre", have("anime_multiverse:nameless_sceptre"), frame="challenge", xp=400)
add(bo + "soul_thrown", bo + "nameless_sceptre", "One More Errand", "\"Every soul I keep owes me one more errand.\" - Nameless. Throw a harvested soul from the Hollow Sovereign's Sceptre.",
    "anime_multiverse:nameless_sceptre", ev("staff.soul"), xp=60)
add(bo + "grave_call", bo + "nameless_ascend", "Better Listeners", "\"The dead are better listeners than the living.\" - Jean du Vix. Call the spectres with the Staff of the Dark Master.",
    "anime_multiverse:dark_master_staff", ev("staff.spectre"), xp=60)
add(bo + "triad", bo + "dante_zogratis", "The Dark Triad Falls", "\"Three heads, one fall. The Dark Triad is no more.\" - the Wizard King. Defeat Dante, Vanica and Zenon.", "anime_multiverse:charter_grimoire_dante",
    AND(boss_kill("dante_zogratis"), boss_kill("vanica_zogratis"), boss_kill("zenon_zogratis")), frame="challenge", xp=400)
add(bo + "count_3", bo + "first", "Bounty Hunter", "\"Three down. The guild has a name for you now.\" - the guildmaster. Defeat three bosses.", "minecraft:crossbow", ev("boss.defeated", 3), xp=60)
add(bo + "count_10", bo + "count_3", "Slayer of Legends", "\"Ten legends laid low... bards will sing of this.\" - a tavern bard. Defeat ten bosses.", "minecraft:netherite_sword", ev("boss.defeated", 10),
    frame="goal", xp=150)
add(bo + "count_25", bo + "count_10", "Calamity", "\"Twenty-five calamities, and still you stand.\" - Captain Yami. Defeat twenty-five bosses.", "minecraft:wither_skeleton_skull", ev("boss.defeated", 25),
    frame="challenge", xp=400)
add(bo + "lucius_stage2", bo + "lucius_zogratis", "The Second Stage", "\"You make me serious. A pity for you.\" - Lucius Zogratis. Push Lucius into his second stage.", "anime_multiverse:zogratis_hourglass",
    ev("boss.phase", 1, "lucius:2"), xp=100)
add(bo + "lucius_stage3", bo + "lucius_stage2", "The Third Stage", "\"Witness the end of all things!\" - Lucius Zogratis. Push Lucius into his third and final stage.",
    "anime_multiverse:zogratis_hourglass", ev("boss.phase", 1, "lucius:3"), frame="goal", xp=200)
add(bo + "zagred_phase2", bo + "zagred", "Zagred Unbound", "\"Now the contract is void, and so is your mercy!\" - Zagred. Push Zagred into his second phase.", "anime_multiverse:last_word",
    ev("boss.phase", 1, "zagred:2"), xp=80)
add(bo + "all", bo + "count_25", "No Boss Left Standing", "\"There is no one left to fear. Go, and be fearless.\" - the Wizard King. Defeat every boss the Multiverse has: all twelve of them.",
    "minecraft:dragon_egg",
    AND(*[boss_kill(p) for p, *_ in BOSSES]), frame="challenge", xp=1500)

# =============================================================================================================== relics
re_ = "relics/"
add(re_ + "first", "root", "Relic of Many Worlds", "Obtain a relic. They are rare: each one exists only once in the whole world.",
    "anime_multiverse:bag_of_holding", ev("relic.obtained"), frame="goal", xp=50)
add(re_ + "equipped", re_ + "first", "Attuned", "Wear or wield a relic and let it answer you.", "anime_multiverse:ring_of_power",
    ev("relic.equipped"), xp=20)
GR = [("normal", "Normal Grade"), ("special", "Special Grade"), ("rare", "Rare Grade"), ("unique", "Unique Grade"),
      ("legend", "Legend Grade"), ("god", "God Grade"), ("genesis", "Genesis Grade")]
prev = re_ + "first"
for i, (g, ttl) in enumerate(GR):
    add(re_ + "grade_" + g, prev, ttl, "Hold a relic of %s." % ttl, "anime_multiverse:ring_of_power" if i < 3 else "minecraft:nether_star",
        ev("relic.grade", 1, g), frame="task" if i < 4 else ("goal" if i < 6 else "challenge"), xp=10 + 30 * i * i // 2)
    prev = re_ + "grade_" + g
add(re_ + "count_10", re_ + "first", "A Small Hoard", "Obtain ten relics over time.", "anime_multiverse:bag_of_holding", ev("relic.obtained", 10), xp=60)
add(re_ + "count_30", re_ + "count_10", "A Museum of Many Worlds", "Obtain thirty relics over time.", "anime_multiverse:bag_of_holding",
    ev("relic.obtained", 30), frame="goal", xp=150)
add(re_ + "forge_block", re_ + "first", "The Relic Forge", "Carry a Relic Forge.", "anime_multiverse:relic_forge", have("anime_multiverse:relic_forge"), xp=15)
add(re_ + "forged", re_ + "forge_block", "Reforged", "Use the forge to engrave or reforge a relic.", "minecraft:anvil",
    ev("relic.forged"), frame="goal", xp=40)
add(re_ + "socketed", re_ + "forged", "Socketed", "Set a socket core into a relic.", "minecraft:amethyst_shard",
    ev("relic.socketed"), xp=40)
add(re_ + "tier", re_ + "socketed", "Tier Ritual", "Raise a relic through a tier ritual.", "minecraft:beacon", ev("relic.tier"),
    frame="goal", xp=80)
add(re_ + "djinn", re_ + "grade_legend", "A Djinn Answers", "Bind a Djinn to a metal vessel.", "anime_multiverse:djinn_seal_baal",
    ev("relic.djinn_bound"), frame="goal", xp=100)
SEALS = ["amon", "baal", "bifron", "focalor", "furfur", "marchosias", "paimon", "sitri", "vassago", "vinea", "zagan", "zepar"]
add(re_ + "djinn_seals", re_ + "djinn", "The First Twelve Seals", "Carry the first twelve Djinn seals.", "anime_multiverse:djinn_seal_paimon",
    have(*["anime_multiverse:djinn_seal_" + x for x in SEALS], mode="all"), frame="challenge", xp=400)
SEALS_LATER = ["agares", "alloces", "amdusias", "andrealphus", "andromalius", "bael", "balam", "barbatos", "belial", "buer", "camio", "crocell",
               "dantalion", "decarabia", "furcas", "glasya_labolas", "gusion", "haagenti", "kimaris", "murmur", "seere", "shax", "valefor", "vepar"]
add(re_ + "djinn_seals_all", re_ + "djinn_seals", "Every Voice Answers", "Hold every one of the thirty-six Djinn seals. They need not be together.", "anime_multiverse:djinn_seal_agares",
    have(*["anime_multiverse:djinn_seal_" + x for x in sorted(SEALS + SEALS_LATER)], mode="all"), frame="challenge")
add(re_ + "magi_staff", re_ + "djinn", "The Rukh Are With Me", "\"Rukh, lend me your strength!\" - Aladdin. Cast a spell with the Staff of the Magi.",
    "anime_multiverse:staff_of_the_magi", ev("staff.magi"), frame="goal", xp=120)
add(re_ + "pedestal", re_ + "first", "On a Pedestal", "Carry a Relic Pedestal.", "anime_multiverse:relic_pedestal", have("anime_multiverse:relic_pedestal"), xp=15)
add(re_ + "ledger", re_ + "first", "In the Ledger", "Be entered in the Unique Ledger of the God of Order.", "anime_multiverse:notice_of_order",
    ev("relic.unique_ledger"), xp=40)
add(re_ + "pair", re_ + "equipped", "A Matched Pair", "Carry both halves of a relic pair: the Twin Hook Swords, right and left.",
    "anime_multiverse:twin_hook_swords", have("anime_multiverse:twin_hook_swords", "anime_multiverse:twin_hook_swords_left", mode="all"), frame="goal", xp=60)
add(re_ + "pairs_all", re_ + "pair", "Three Pairs", "Carry both halves of the Twin Hook Swords, the Whirling Blades and the Twin Swords of Deflection.",
    "anime_multiverse:whirling_blades",
    have("anime_multiverse:twin_hook_swords", "anime_multiverse:twin_hook_swords_left", "anime_multiverse:whirling_blades", "anime_multiverse:whirling_blades_left",
         "anime_multiverse:twin_swords_of_deflection", "anime_multiverse:twin_swords_of_deflection_left", mode="all"), frame="challenge", xp=200)
add(re_ + "vecna", re_ + "equipped", "The Pair of Vecna", "Carry both the Hand and the Eye of Vecna, a bonded pair with a set bonus.", "anime_multiverse:hand_of_vecna",
    have("anime_multiverse:hand_of_vecna", "anime_multiverse:eye_of_vecna", mode="all"), frame="challenge", xp=300)
STONES = ["the_mind_stone", "the_power_stone", "the_reality_stone", "the_soul_stone", "the_space_stone_or_the_tesseract",
          "the_time_stone_or_the_eye_of_agamotto"]
add(re_ + "stone_any", re_ + "grade_genesis", "A Stone of Infinity", "Carry any Infinity Stone.", "anime_multiverse:the_power_stone",
    have(*["anime_multiverse:" + s for s in STONES], mode="any"), frame="goal", xp=200)
add(re_ + "gauntlet", re_ + "stone_any", "The Infinity Gauntlet", "Carry the Infinity Gauntlet.", "anime_multiverse:the_infinity_gauntlet",
    have("anime_multiverse:the_infinity_gauntlet"), frame="goal", xp=300)
add(re_ + "stones_all", re_ + "gauntlet", "All Six Stones", "Carry all six Infinity Stones and the Gauntlet at once.",
    "anime_multiverse:the_infinity_gauntlet", have(*["anime_multiverse:" + s for s in STONES], "anime_multiverse:the_infinity_gauntlet", mode="all"),
    frame="challenge", xp=2000)

# ============================================================================================================== weapons
we = "weapons/"
add(we + "first", "root", "Arms of Many Worlds", "Pick up one of the mod's named weapons.", "anime_multiverse:magic_tool_sword",
    have("anime_multiverse:magic_tool_sword", "anime_multiverse:magic_tool_spear", "anime_multiverse:magic_tool_bow", "anime_multiverse:demon_slayer_sword", "anime_multiverse:demon_slasher_katana",
         "anime_multiverse:elsdocia", "anime_multiverse:rimeheart_runeblade", "anime_multiverse:otherworld_trident", "anime_multiverse:last_word", mode="any"), xp=15)
add(we + "mana_tools", we + "first", "Forged of Mana", "Carry the mana-forged sword, spear and bow.", "anime_multiverse:magic_tool_bow",
    have("anime_multiverse:magic_tool_sword", "anime_multiverse:magic_tool_spear", "anime_multiverse:magic_tool_bow", mode="all"), xp=20)
add(we + "demon_slayer", we + "first", "The Demon-Slayer", "Carry the Demon-Slayer Sword, the Genesis anti-magic blade.",
    "anime_multiverse:demon_slayer_sword", have("anime_multiverse:demon_slayer_sword"), frame="goal", xp=80)
add(we + "genesis", we + "demon_slayer", "Genesis Edge", "Strike with the Genesis Demon-Slayer and feel its edge.", "anime_multiverse:demon_slayer_sword",
    ev("weapon.genesis"), frame="challenge", xp=300)
add(we + "anti_magic_trio", we + "demon_slayer", "Three Anti-Magic Blades", "Carry the Demon-Slayer, the Demon-Dweller and the Demon-Destroyer.",
    "anime_multiverse:demon_dweller_sword", have("anime_multiverse:demon_slayer_sword", "anime_multiverse:demon_dweller_sword", "anime_multiverse:demon_destroyer_sword", mode="all"),
    frame="goal", xp=120)
add(we + "licht", we + "anti_magic_trio", "Blades of Light", "Carry the Licht Dweller and the Licht Destroyer.", "anime_multiverse:licht_dweller_sword",
    have("anime_multiverse:licht_dweller_sword", "anime_multiverse:licht_destroyer_sword", mode="all"), xp=60)
add(we + "katana", we + "first", "A Cut Through Magic", "Carry the Demon Slasher Katana.", "anime_multiverse:demon_slasher_katana",
    have("anime_multiverse:demon_slasher_katana"), xp=30)
add(we + "miasma", we + "katana", "Miasma Katana", "Carry the Miasma-Infused Katana.", "anime_multiverse:miasma_infused_katana",
    have("anime_multiverse:miasma_infused_katana"), xp=30)
add(we + "elsdocia", we + "first", "Elsdocia", "Carry Elsdocia, the blade of the wizard kings.", "anime_multiverse:elsdocia", have("anime_multiverse:elsdocia"),
    frame="goal", xp=100)
add(we + "runeblade", we + "first", "Rimeheart Runeblade", "Carry the Rimeheart Runeblade.", "anime_multiverse:rimeheart_runeblade",
    have("anime_multiverse:rimeheart_runeblade"), xp=40)
add(we + "trident", we + "first", "Otherworld Trident", "Carry the Otherworld Trident of Zagred.", "anime_multiverse:otherworld_trident",
    have("anime_multiverse:otherworld_trident"), xp=60)
add(we + "last_word", we + "trident", "The Last Word", "Carry the quill-blade Last Word.", "anime_multiverse:last_word", have("anime_multiverse:last_word"), xp=60)
add(we + "rapier", we + "first", "Spell-Forged Rapier", "Carry the Spell-Forged Rapier.", "anime_multiverse:spell_forged_rapier",
    have("anime_multiverse:spell_forged_rapier"), xp=30)
add(we + "greatsword", we + "first", "Sword Rain", "Carry the Severing Greatsword.", "anime_multiverse:severing_greatsword",
    have("anime_multiverse:severing_greatsword"), xp=30)
add(we + "null_blade", we + "first", "Null Blade", "Carry the Null Blade.", "anime_multiverse:null_blade", have("anime_multiverse:null_blade"), xp=30)
add(we + "armory", we + "elsdocia", "Ten Engravings", "Engrave ten weapons at the Relic Forge.",
    "minecraft:netherite_sword", ev("weapon.engraved", 10), frame="challenge", xp=250)

# ============================================================================================================== dungeon
du = "dungeon/"
# 1.58.0: the Living Dungeon, its Maws and its Descent Gates were removed (docs/labyrinth/mega_v2_prune.md): the advancements "Into the Living
# Dungeon", "The Maw", "Dungeon Maw" and "Descent Gate" went with them, and so did the Spire's "The Labyrinth" (its children hang off the
# Mega-Dungeon now). The criteria of "Dungeon Delver" below keep their old doors (names a0_..d3_) so saved progress still counts.
# the Mega-Dungeon alternatives are appended LAST so the criterion names of the older doors (a0_..d3_) never change for saved progress
DUNGEON_ENTER = anyof(ev("dungeon.entered"), ev("labyrinth.entered"), dimension("anime_multiverse:living_dungeon"), dimension("anime_multiverse:labyrinth"),
                      ev("mega.entered"), dimension("anime_multiverse:mega_dungeon"))
add(du + "entered", "root", "Dungeon Delver", "Enter the dungeon of the Multiverse: step through the Gateway into the Mega-Dungeon.",
    "minecraft:lantern", DUNGEON_ENTER, xp=10)
add(du + "goliath", du + "entered", "Pit Guardian", "Defeat Goliath, the stone giant that guards a floor.", "minecraft:heavy_core",
    ev("dungeon.floor_boss", 1, "goliath"), frame="goal", xp=150)
add(du + "charybdis", du + "entered", "The Whirlpool", "Defeat the Spawn of Charybdis.", "minecraft:nautilus_shell",
    ev("dungeon.floor_boss", 1, "charybdis"), frame="goal", xp=150)
add(du + "both_floors", du + "goliath", "Both Floors Clear", "Defeat both floor bosses, Goliath and Charybdis.", "minecraft:beacon",
    AND(ev("dungeon.floor_boss", 1, "goliath"), ev("dungeon.floor_boss", 1, "charybdis")), frame="challenge", xp=300)
add(du + "meat", du + "entered", "Delicious in Dungeon", "Eat cooked monster meat. The dungeon feeds those who cook it.",
    "anime_multiverse:purified_monster_meat", consume("anime_multiverse:purified_monster_meat"), xp=20)
add(du + "basilisk", du + "meat", "Basilisk Fillet", "Eat a roast basilisk fillet.", "anime_multiverse:roast_basilisk_fillet",
    consume("anime_multiverse:roast_basilisk_fillet"), xp=20)
add(du + "direwolf", du + "meat", "Direwolf Haunch", "Eat a roast direwolf haunch.", "anime_multiverse:roast_direwolf_haunch",
    consume("anime_multiverse:roast_direwolf_haunch"), xp=20)
add(du + "labyrinth_event", du + "mega", "Gate of the Labyrinth", "Pass the Gate of the Labyrinth.", "anime_multiverse:labyrinth_gate",
    ev("labyrinth.entered"), xp=10)
add(du + "archway", du + "mega", "Sealed Archway", "Carry a Sealed Archway.", "anime_multiverse:sealed_archway", have("anime_multiverse:sealed_archway"), xp=10)
add(du + "warden", du + "mega", "Warden Down", "Defeat the Warden of a floor.", "minecraft:iron_bars",
    ev("labyrinth.warden_defeated"), frame="goal", xp=100)
add(du + "shadow_key", du + "warden", "The Shadow Key", "Carry a Shadow Key.", "anime_multiverse:shadow_key", have("anime_multiverse:shadow_key"), xp=30)
add(du + "seal", du + "shadow_key", "A Seal Opens", "Open a seal of the Labyrinth with the key.", "minecraft:tripwire_hook",
    ev("labyrinth.seal_opened"), frame="goal", xp=80)
add(du + "peak_altar", du + "seal", "Peak Altar", "Carry a Peak Altar.", "anime_multiverse:peak_altar", have("anime_multiverse:peak_altar"), xp=20)
add(du + "vault", du + "seal", "The Vault", "Open the vault at the top of the Labyrinth.", "anime_multiverse:relic_pedestal",
    ev("labyrinth.vault_opened"), frame="challenge", xp=300)
add(du + "traps", du + "mega", "Tabletop Traps", "Carry a pitfall tile, a snuffer glyph or a riddle stone.", "anime_multiverse:pitfall_tile",
    have("anime_multiverse:pitfall_tile", "anime_multiverse:snuffer_glyph", "anime_multiverse:riddle_stone", mode="any"), xp=15)

# The Mega-Dungeon (1.54.0): one dimension that grows a sector at a time. Its branch hangs off the root like the Labyrinth's, so the older
# dungeons keep their own branches.
add(du + "mega", "root", "The Mega-Dungeon", "Enter the Mega-Dungeon, one endless dungeon that grows every time a sector guardian falls.",
    "anime_multiverse:labyrinth_gate", dimension("anime_multiverse:mega_dungeon"), frame="goal", xp=60)
add(du + "mega_gateway", du + "mega", "Through the Gateway", "Step through a Gateway into the Mega-Dungeon.", "minecraft:lantern",
    ev("mega.entered"), xp=10)
add(du + "mega_rest", du + "mega", "A Safe Seat", "Rest at a seat, a hearth or a bed in a safe zone. Nothing else heals you down here.",
    "minecraft:campfire", ev("mega.rested"), xp=20)
add(du + "mega_wanderer", du + "mega", "Hide and Seek", "Get away from a wandering boss without dying.", "minecraft:sculk_shrieker",
    ev("mega.wanderer_survived"), frame="goal", xp=80)
add(du + "mega_sector", du + "mega", "Sector Cleared", "Defeat the Labyrinth Guardian of a sector.", "minecraft:heavy_core",
    ev("mega.sector_cleared"), frame="goal", xp=120)
add(du + "mega_sector_3", du + "mega_sector", "Three Sectors Deep", "Clear three sectors of the Mega-Dungeon.", "minecraft:beacon",
    ev("mega.sector_cleared", 3), frame="challenge", xp=300)
add(du + "mega_crucible", du + "mega_sector", "The Crucible of Choice", "Take a relic from a Crucible. Only one can be taken, and the dungeon answers.",
    "anime_multiverse:relic_pedestal", ev("mega.crucible_choice"), frame="challenge", xp=300)
add(du + "hall_relic", du + "mega_crucible", "They Kept a Stand for You", "\"Not giving up is my magic! So take the one you will never let go of!\" - Asta. Choose a relic of the dungeon in the hall.",
    "anime_multiverse:relic_pedestal", ev("hall.relic"), frame="goal", xp=100)
# 1.55.0: the bidirectional Mega-Dungeon (Floor 0, the two roads, the System, standard gear); appended after the older ones so nothing existing changes
add(du + "mega_hub", du + "mega", "Floor 0", "Arrive in the Sanctuary Hub: a safe place to build, and the start of the dungeon.",
    "minecraft:grass_block", ev("mega.hub"), xp=15)
add(du + "mega_holy", du + "mega_hub", "Into the Light", "Clear a holy floor of the Mega-Dungeon.",
    "minecraft:bell", ev("mega.aligned", arg="holy"), xp=40)
add(du + "mega_abyssal", du + "mega_hub", "Into the Dark", "Clear an abyssal floor of the Mega-Dungeon.",
    "minecraft:echo_shard", ev("mega.aligned", arg="abyssal"), xp=40)
add(du + "mega_one_road", du + "mega_abyssal", "Two Roads, One Stair", "\"Holy, unholy, who cares? It is all just the next floor, and I am not stopping!\" - Asta. Clear a holy floor and an abyssal floor.",
    "minecraft:compass", _crit("all", ev("mega.aligned", 1, "holy", name="holy")["list"] + ev("mega.aligned", 1, "abyssal", name="abyssal")["list"]), frame="goal", xp=150)
add(du + "mega_decennial", du + "mega_hub", "Ten Floors", "Reach floor +10 or floor -10 of the Mega-Dungeon.",
    "minecraft:nether_star", _crit("any", ev("mega.floor", 1, "+10", name="floor_up_10")["list"] + ev("mega.floor", 1, "-10", name="floor_down_10")["list"]), frame="goal", xp=100)
add(du + "mega_shadow", du + "mega_holy", "Arise", "Extract the shadow of a defeated Holy enemy with a Shadow Core.",
    "minecraft:wither_skeleton_skull", ev("mega.shadow"), frame="goal", xp=80)
add(du + "mega_gear", du + "mega", "Standard Issue", "Find a graded piece of standard gear in the Mega-Dungeon.",
    "minecraft:iron_sword", ev("mega.gear"), xp=20)
add(du + "mega_gear_rare", du + "mega_gear", "Rare Grade", "Find a Rare-grade piece of standard gear, made to turn magic aside.",
    "minecraft:diamond_sword", ev("mega.gear", arg="rare"), frame="goal", xp=60)

# 7.34.0: no skipping (labyrinth.mega.goal): earned stairs, elites from floor 1
add(du + "mega_stairs_earned", du + "mega", "Paid in Full", "\"No free floors down here. The stairs know who fought for them.\" - an old dungeon explorer. Finish a floor's goal and open its sealed stairs.",
    "minecraft:trial_key", ev("mega.stairs_earned"), xp=30)
add(du + "mega_stairs_earned_10", du + "mega_stairs_earned", "Ten Honest Floors", "\"One floor is luck. Ten is a habit.\" - an old dungeon explorer. Earn the stairs of ten floors.",
    "minecraft:ominous_trial_key", ev("mega.stairs_earned", 10), frame="goal", xp=100)
add(du + "mega_elite", du + "mega", "Bigger Than the Rest", "\"That one is not like the others... good. I was getting bored.\" - a dungeon explorer. Defeat an elite of the Mega-Dungeon.",
    "minecraft:golden_sword", ev("mega.elite"), xp=30)
# 7.67.0: safe, hard and cursed paths (labyrinth.mega.path)
add(du + "mega_path_hard", du + "mega", "The Long Way Down", "\"Left is safe. Right is worth telling people about.\" - an old dungeon explorer. Take a hard path in the Mega-Dungeon.",
    "minecraft:iron_boots", ev("mega.path", arg="hard"), xp=30)
add(du + "mega_path_cursed", du + "mega_path_hard", "Signed in Blood", "\"The dungeon always pays. It also always collects.\" - an old dungeon explorer. Take a cursed path in the Mega-Dungeon.",
    "minecraft:crying_obsidian", ev("mega.path", arg="cursed"), frame="goal", xp=80)
# 7.68.0: carved clues and five new puzzle kinds (labyrinth.mega.puzzle)
add(du + "mega_clue", du + "mega", "Read the Room, Then the Next", "\"The one who built this wanted you to look around first.\" - an old dungeon explorer. Read a carving that belongs to a puzzle in another room of the Mega-Dungeon.",
    "minecraft:chiseled_stone_bricks", ev("mega.clue"), xp=20)
add(du + "mega_ice_path", du + "mega_clue", "Cold Feet", "\"Do not fight the ice. Ask it where it is going.\" - an old dungeon explorer. Solve an Ice Path in the Mega-Dungeon.",
    "minecraft:packed_ice", ev("mega.puzzle", arg="ice_path"), xp=30)
add(du + "mega_boulder_room", du + "mega_clue", "Push Your Luck", "\"Think first. The boulder will not say sorry.\" - an old dungeon explorer. Solve a Boulder Room in the Mega-Dungeon.",
    "minecraft:mossy_cobblestone", ev("mega.puzzle", arg="boulder_room"), xp=30)
add(du + "mega_portal_maze", du + "mega_clue", "Been Here Before", "\"I walked through nine doors and met myself twice.\" - an old dungeon explorer. Solve a Portal Maze in the Mega-Dungeon.",
    "minecraft:obsidian", ev("mega.puzzle", arg="portal_maze"), xp=30)
add(du + "mega_water_board", du + "mega_clue", "Down the Drain", "\"Water never lies about where it wants to go.\" - an old dungeon explorer. Solve a Water Board in the Mega-Dungeon.",
    "minecraft:water_bucket", ev("mega.puzzle", arg="water_board"), xp=30)
add(du + "mega_three_spirits", du + "mega_clue", "Two of Them Lied", "\"One of us is honest. It is not me.\" - a spirit of the dungeon. Solve the riddle of the Three Spirits in the Mega-Dungeon.",
    "minecraft:soul_lantern", ev("mega.puzzle", arg="three_spirits"), xp=30)
# 7.69.0: the goals of locked rooms and the rule of every ten floors (labyrinth.mega.lockdown, labyrinth.mega.twist)
add(du + "mega_twist", du + "mega", "House Rules", "\"Read the sign first. The last party did not.\" - an old dungeon explorer. Come into ten floors of the Mega-Dungeon that have their own rule.",
    "minecraft:warped_sign", ev("mega.twist"), xp=20)
add(du + "mega_new_faces", du + "mega", "New Faces Downstairs", "\"The goblins got shields. The wolves got masks. I got a new route.\" - an old dungeon explorer. Defeat one of the monsters that moved into floors 1 to 50.",
    "minecraft:bone", ev("mega.new_monster"), xp=20)
add(du + "mega_hollow_knight", du + "mega_new_faces", "Nobody Home", "\"I knocked on the helmet. Something in there knocked back.\" - a dungeon explorer. Defeat a Hollow Knight.",
    "minecraft:iron_helmet", ev("mega.new_monster", arg="hollow_knight"), xp=30)
add(du + "mega_oathless_knight", du + "mega_new_faces", "An Oath Outlived", "\"He is still guarding something. I did not stay to ask what.\" - a dungeon explorer. Defeat an Oathless Knight.",
    "minecraft:netherite_sword", ev("mega.new_monster", arg="oathless_knight"), xp=30)
add(du + "mega_runestone_golem", du + "mega_new_faces", "The Wall Stood Up", "\"I rested my back on it. It had opinions.\" - a dungeon explorer. Defeat a Runestone Golem.",
    "minecraft:mossy_stone_bricks", ev("mega.new_monster", arg="runestone_golem"), xp=30)
add(du + "mega_goal_hold", du + "mega", "Stand Your Ground", "\"Everyone runs from the light. Try standing in it.\" - an old dungeon explorer. Open a locked room by holding its circle.",
    "minecraft:glowstone", ev("mega.room_goal", arg="hold"), xp=30)
add(du + "mega_goal_crystals", du + "mega", "Bad for Business", "\"The crystals pay for the lock. So break the bank.\" - an old dungeon explorer. Open a locked room by breaking its crystals.",
    "minecraft:amethyst_cluster", ev("mega.room_goal", arg="crystals"), xp=30)
add(du + "mega_goal_survive", du + "mega", "Forty-Five Seconds", "\"You do not have to win. You only have to still be here.\" - an old dungeon explorer. Open a locked room by staying alive.",
    "minecraft:clock", ev("mega.room_goal", arg="survive"), xp=30)
add(du + "mega_goal_hunt", du + "mega", "The One That Glows", "\"Forget the others. That one has the seal.\" - an old dungeon explorer. Open a locked room by killing the marked one.",
    "minecraft:spectral_arrow", ev("mega.room_goal", arg="hunt"), xp=30)
# 7.36.0: the Overstay Boss (labyrinth.mega.overstay)
add(du + "mega_overstay_escape", du + "mega", "Run, Adventurer", "\"Do not look back. If you can hear its claws, you are still alive.\" - Ryu Lion. Take the stairs while the Juggernaut hunts your floor.",
    "minecraft:leather_boots", ev("mega.overstay_escape"), frame="goal", xp=80, chat=True)
add(du + "mega_overstay_slain", du + "mega_overstay_escape", "Wound of the Dungeon", "\"A wall bleeds. The Dungeon learned to fear you today.\" - Ryu Lion. Kill the Juggernaut that hunts your floor.",
    "anime_multiverse:juggernaut_heart", ev("mega.overstay_slain"), frame="challenge", xp=300, chat=True)

# ============================================================================================================== spirits
spi = "spirits/"
add(spi + "charm", "root", "Spirit Charm", "Carry a Spirit Charm, the key to the spirits.", "anime_multiverse:spirit_charm", have("anime_multiverse:spirit_charm"),
    xp=15)
add(spi + "lord_skill", spi + "charm", "Spirit Lord", "Carry the Spirit Lord skill.", "anime_multiverse:spirit_lord_skill", have("anime_multiverse:spirit_lord_skill"),
    frame="goal", xp=60)
add(spi + "contract", spi + "charm", "A Spirit Answers", "Sign a contract with a spirit.", "minecraft:soul_lantern",
    ev("spirit.contract", 1, "spirit"), frame="goal", xp=80)
add(spi + "meet_elemental", spi + "charm", "True Body of an Element", "Meet one of the four elemental Spirit Lords.",
    "anime_multiverse:spirit_core_fire", talk("anime_multiverse:elemental_spirit_lord"), xp=30)
add(spi + "cores", spi + "meet_elemental", "Four Spirit Cores", "Carry the fire, water, wind and earth spirit cores.",
    "anime_multiverse:spirit_core_earth", have("anime_multiverse:spirit_core_fire", "anime_multiverse:spirit_core_water", "anime_multiverse:spirit_core_wind", "anime_multiverse:spirit_core_earth",
                                    mode="all"), frame="goal", xp=100)
add(spi + "devil_contract", "root", "A Devil's Contract", "Carry a devil contract. The price is always read last.", "anime_multiverse:devil_contract",
    have("anime_multiverse:devil_contract"), xp=30)
add(spi + "devil_union", spi + "devil_contract", "Devil Union", "Unite with a devil.", "anime_multiverse:devil_horn", ev("devil.union"), frame="challenge",
    xp=300)
add(spi + "asta_half", spi + "devil_contract", "One Arm for the Devil", "\"My arm went black? So what! It can still hold a sword!\" - Asta. Reach 50% Anti-Magic mastery: the half Devil Union answers you, and your right hand stays black and red.",
    "anime_multiverse:demon_slayer_sword", ev("asta.union.half"), frame="goal", xp=60)
add(spi + "asta_full", spi + "asta_half", "Two as One", "\"You two are one now. Do not lose, both of you.\" - Nacht Faust. Beat Liebe, stand a minute against Nacht's Unite Mode and learn the full Devil Union.",
    "anime_multiverse:devil_core_liebe", ev("asta.union.full"), frame="challenge", xp=300)
add(spi + "devil_core", spi + "devil_contract", "A Devil's Core", "Carry a devil core.", "anime_multiverse:devils_core",
    have("anime_multiverse:devil_core_zagred", "anime_multiverse:devil_core_megicula", "anime_multiverse:devil_core_lucifero", "anime_multiverse:devil_core_astaroth",
         "anime_multiverse:devil_core_liebe", "anime_multiverse:devil_core_lilith", "anime_multiverse:devil_core_nahamah", "anime_multiverse:devil_core_walgner",
         "anime_multiverse:devil_core_beelzebub", mode="any"), frame="goal", xp=100)
add(spi + "devil_cores_all", spi + "devil_core", "Nine Devil Cores", "Carry all nine devil cores.", "anime_multiverse:devil_core_beelzebub",
    have("anime_multiverse:devil_core_zagred", "anime_multiverse:devil_core_megicula", "anime_multiverse:devil_core_lucifero", "anime_multiverse:devil_core_astaroth",
         "anime_multiverse:devil_core_liebe", "anime_multiverse:devil_core_lilith", "anime_multiverse:devil_core_nahamah", "anime_multiverse:devil_core_walgner",
         "anime_multiverse:devil_core_beelzebub", mode="all"), frame="challenge", xp=1000)
add(spi + "soul_corruption", spi + "devil_union", "Soul Corruption", "Feel your soul corrode.", "minecraft:wither_skeleton_skull",
    effect("anime_multiverse:soul_corruption"), xp=40)
add(spi + "paladin", spi + "devil_contract", "Soul Paladin", "Be marked a paladin.", "minecraft:totem_of_undying",
    effect("anime_multiverse:paladin"), xp=40)

# ============================================================================================================== squads
sq = "squads/"
add(sq + "created", "root", "A Squad of Your Own", "Found a Magic Knight squad. Squads run on FTB Teams: the captain is the team owner.",
    "minecraft:white_banner", ev("squad.created"), frame="goal", xp=60)
add(sq + "joined", sq + "created", "Join the Ranks", "Join a Magic Knight squad.", "minecraft:red_banner", ev("squad.joined"), xp=30)
add(sq + "captain", sq + "created", "Captain", "Be named the captain of a squad.", "minecraft:black_banner", ev("squad.captain"), frame="goal",
    xp=60)
add(sq + "vice", sq + "captain", "Vice-Captain", "Name or become a vice-captain.", "minecraft:shield", ev("squad.vice"), xp=40)
add(sq + "charter", sq + "created", "A Written Canon", "Carry a canon grimoire for a boss.", "anime_multiverse:charter_grimoire_goliath",
    have("anime_multiverse:charter_grimoire_dante", "anime_multiverse:charter_grimoire_vanica", "anime_multiverse:charter_grimoire_zenon", "anime_multiverse:charter_grimoire_lucius",
         "anime_multiverse:charter_grimoire_devil_avatar", "anime_multiverse:charter_grimoire_goliath", "anime_multiverse:charter_grimoire_charybdis_spawn", mode="any"),
    xp=30)
add(sq + "charter_all", sq + "charter", "The Complete Canon", "Carry all seven boss canon grimoires.", "anime_multiverse:charter_grimoire_lucius",
    have("anime_multiverse:charter_grimoire_dante", "anime_multiverse:charter_grimoire_vanica", "anime_multiverse:charter_grimoire_zenon", "anime_multiverse:charter_grimoire_lucius",
         "anime_multiverse:charter_grimoire_devil_avatar", "anime_multiverse:charter_grimoire_goliath", "anime_multiverse:charter_grimoire_charybdis_spawn", mode="all"),
    frame="challenge", xp=300)

# =============================================================================================================== world
wo = "world/"
KINGS = [("clover", "Clover Kingdom", "minecraft:oak_sapling"), ("spade", "Spade Kingdom", "minecraft:black_banner"),
         ("heart", "Heart Kingdom", "minecraft:red_banner"), ("diamond", "Diamond Kingdom", "minecraft:diamond")]
add(wo + "kingdoms", "root", "Four Kingdoms", "Be accepted by one of the four kingdoms.", "minecraft:white_banner",
    ev("grimoire.received"), frame="goal", xp=20)
for k, ttl, icon in KINGS:
    add(wo + "kingdom_" + k, wo + "kingdoms", ttl, "Receive a grimoire from the %s." % ttl, icon, ev("grimoire.kingdom", 1, k), xp=15)
add(wo + "all_kingdoms", wo + "kingdoms", "Citizen of All Four", "Receive a grimoire from each of the four kingdoms.", "minecraft:beacon",
    ev_all(*[("grimoire.kingdom", k) for k, _, _ in KINGS]), frame="challenge", xp=300)
add(wo + "library", wo + "kingdoms", "Grimoire Library", "Enter the Grimoire Library dimension.", "minecraft:lectern",
    dimension("anime_multiverse:grimoire_library"), xp=20)
add(wo + "dream", wo + "kingdoms", "The Dream World", "Enter the Dream dimension.", "minecraft:glow_ink_sac",
    dimension("anime_multiverse:dream"), xp=20)
add(wo + "arena", "root", "The Final Hour", "Enter the arena of Lucius Zogratis.", "anime_multiverse:zogratis_hourglass", ev("arena.entered"),
    frame="goal", xp=100)
add(wo + "arena_dim", wo + "arena", "The Arena Dimension", "Arrive in the Zogratis Arena dimension.", "anime_multiverse:arena_return_sigil",
    dimension("anime_multiverse:zogratis_arena"), xp=20)
add(wo + "hourglass_item", wo + "arena", "Hourglass of the Final Hour", "Carry the Hourglass of the Final Hour.", "anime_multiverse:zogratis_hourglass",
    have("anime_multiverse:zogratis_hourglass"), xp=30)
add(wo + "hourglass_used", wo + "hourglass_item", "Turn the Glass", "Use the Hourglass and let the final hour begin.",
    "anime_multiverse:zogratis_hourglass", ev("arena.hourglass_used"), xp=40)
add(wo + "sigil", wo + "arena", "Return Sigil", "Carry an Arena Return Sigil.", "anime_multiverse:arena_return_sigil", have("anime_multiverse:arena_return_sigil"), xp=15)
add(wo + "arena_victory", wo + "hourglass_used", "Hour's End", "Win in the arena.", "minecraft:totem_of_undying", ev("arena.victory"),
    frame="challenge", xp=500)
add(wo + "codex", wo + "kingdoms", "Compat Codex", "Carry the Compat Codex, the book of cross-mod arts.", "anime_multiverse:compat_codex",
    have("anime_multiverse:compat_codex"), xp=15)

# ========================================================================================================= challenges
ch = "challenges/"
add(ch + "root", "root", "Trials of the Multiverse", "Harder deeds, for those who have done the rest.", "minecraft:netherite_ingot",
    ev("boss.defeated", 1), frame="goal", xp=20)
add(ch + "norelic", ch + "root", "With Bare Hands", "Win in the arena of Lucius carrying no relic at all.", "minecraft:iron_sword",
    ev("arena.victory", 1, "norelic"), frame="challenge", xp=1500)
add(ch + "time_decay", ch + "root", "Time Decay", "Feel the passing hour ravage you.", "minecraft:clock", effect("anime_multiverse:time_decay"),
    frame="goal", xp=50)
add(ch + "severed", ch + "root", "Severed", "Be struck by a severing blow.", "minecraft:iron_sword", effect("anime_multiverse:severed"), xp=40)
add(ch + "nullified", ch + "root", "Nullified", "Have your relics nullified.", "minecraft:barrier", effect("anime_multiverse:relic_nullified"), xp=40)
add(ch + "paladins_5", ch + "root", "An Army of Souls", "Convert five souls into paladins.", "minecraft:totem_of_undying",
    ev("paladin.converted", 5), frame="goal", xp=100)
add(ch + "corpses_10", ch + "root", "Necromancer", "Raise ten soul corpses.", "minecraft:wither_skeleton_skull", ev("corpse.raised", 10),
    frame="goal", xp=100)
add(ch + "all_magic", ch + "root", "Master of Every Magic", "Cast a hundred different magics.", "minecraft:nether_star", ev("spell.distinct", 100),
    frame="challenge", xp=1000)
add(ch + "genesis_relic", ch + "root", "Genesis in Hand", "Hold a relic of Genesis grade.", "minecraft:nether_star", ev("relic.grade", 1, "genesis"),
    frame="challenge", xp=500)
add(ch + "ten_pages_boss", ch + "root", "Armed and Ready", "Unlock ten pages and defeat three bosses.", "minecraft:enchanted_golden_apple",
    AND(ev("page.unlocked", 10), ev("boss.defeated", 3)), frame="goal", xp=150)
add(ch + "lucius_all_stages", ch + "root", "Three Stages, One Life", "Push Lucius through all three stages.", "anime_multiverse:zogratis_hourglass",
    AND(ev("boss.phase", 1, "lucius:2"), ev("boss.phase", 1, "lucius:3")), frame="challenge", xp=400)
# 7.10.0: the mode ladder (modeladder.ModeLadder fires mode.entered with the step's name once per player)
add(ch + "mode_trial", ch + "root", "The First Trial", "\"Pain is the price of every step up.\" - the Gatekeeper. Climb from Normal to the Trial step of the mode ladder.",
    "minecraft:iron_sword", ev("mode.entered", 1, "trial"), frame="goal", hidden=True, xp=50)
add(ch + "mode_purgatory", ch + "mode_trial", "Purgatory", "\"Here the weak burn away and the strong are tempered.\" - the Gatekeeper. Climb to Purgatory.",
    "minecraft:blaze_powder", ev("mode.entered", 1, "purgatory"), frame="goal", hidden=True, xp=100)
add(ch + "mode_abyss", ch + "mode_purgatory", "Into the Abyss", "\"Look down long enough and it looks back.\" - the Gatekeeper. Climb to the Abyss.",
    "minecraft:sculk_catalyst", ev("mode.entered", 1, "abyss"), frame="goal", hidden=True, xp=200)
add(ch + "mode_hell", ch + "mode_extra", "Welcome to Hell", "\"Slow at the start, no last level, strongest in the end.\" - the Gatekeeper. Climb to Hell, the top of the mode ladder.",
    "minecraft:wither_skeleton_skull", ev("mode.entered", 1, "hell"), frame="challenge", xp=500)
add(ch + "mode_extra", ch + "root", "More Than Ordinary", "\"Normal was only the waiting room.\" - the Gatekeeper. Reach the Extra difficulty.",
    "minecraft:iron_sword", ev("mode.entered", 1, "extra"), frame="goal", xp=50)
add(ch + "mode_heaven", ch + "mode_extra", "The Narrow Gate", "\"Heaven forgives a wound. It does not forgive a fall.\" - the Gatekeeper. Reach the Heaven difficulty.",
    "minecraft:feather", ev("mode.entered", 1, "heaven"), frame="challenge", xp=500)
add(ch + "mode_hell_100", ch + "mode_hell", "Strongest in the End", "\"So you are still standing. Then Hell has nothing left to teach you.\" - the Gatekeeper. Reach level 100 on the Hell step.",
    "minecraft:nether_star", ev("mode.hell_level", 1, "100"), frame="challenge", hidden=True, xp=1000)

# ================================================================================================= arcs and future
ar = "arcs/"
# (key, title, milestone desc, icon, milestone crit)
ARCS = [
    ("hage_village", "Hage Village", "Be chosen by a grimoire, as Asta and Yuno were at the edge of the world.", "anime_multiverse:grimoire",
     ev("ceremony.completed")),
    ("entrance_exam", "Magic Knights Entrance Exam", "Take the tower's exam and learn what magic is born in you.", "minecraft:enchanted_book",
     ev("wizard.questionnaire")),
    ("dungeon_arc", "The Dungeon Arc", "Enter a dungeon of the Multiverse.", "anime_multiverse:labyrinth_gate", DUNGEON_ENTER),
    ("dark_triad", "Dark Triad: Royal Capital", "Call on a signature spell and stand with the Royal Capital.", "minecraft:nether_star",
     ev("spell.cast.signature")),
    ("eye_midnight", "Eye of the Midnight Sun", "Wear a relic of a lost age.", "anime_multiverse:ring_of_power", ev("relic.equipped")),
    ("witches_forest", "The Witches' Forest", "Save Rouge, the witch's cat.", "minecraft:string", ev("rouge.saved")),
    ("underwater_temple", "The Underwater Temple", "Cast the magic of water.", "minecraft:water_bucket", ev("spell.cast", 1, "water")),
    ("royal_knights", "Royal Knights Selection Exam", "Pass the gate of the Labyrinth.", "anime_multiverse:labyrinth_gate", ev("labyrinth.entered")),
    ("spade_raid", "Spade Kingdom Raid", "Defeat any boss of the Multiverse.", "minecraft:black_banner", ev("boss.defeated")),
    ("heart_elf", "Heart Kingdom: Elf Reincarnation", "Sign a contract with a spirit.", "minecraft:red_banner", ev("spirit.contract", 1, "spirit")),
    ("diamond_kingdom", "The Diamond Kingdom", "Merge two magics into one.", "minecraft:diamond", ev("magic.merged")),
    ("spade_final", "Spade Kingdom: the Final Arc", "Enter the arena of the Final Hour.", "anime_multiverse:zogratis_hourglass", ev("arena.entered")),
    ("devil_arc", "The Devil Arc", "Unite with a devil.", "anime_multiverse:devil_horn", ev("devil.union")),
]
prev = "root"
for key, ttl, desc, icon, crit in ARCS:
    add(ar + key, "root" if key == "hage_village" else ar + prev, ttl, desc, icon, crit, frame="goal", xp=75)
    prev = key

FUTURE = [
    # arc, boss slot, title, what is missing
    ("dungeon_arc", "vetto", "Vetto", "the Dungeon Arc's boss"),
    ("dark_triad", "boss", "The Capital Raid's Champion", "the Royal Capital arc's boss"),
    ("eye_midnight", "boss", "The Eye of the Midnight Sun", "the Eye of the Midnight Sun arc's boss"),
    ("witches_forest", "boss", "The Witch Queen", "the Witches' Forest boss"),
    ("underwater_temple", "boss", "Guardian of the Temple", "the Underwater Temple boss"),
    ("royal_knights", "boss", "The Examiner", "the Royal Knights Selection Exam boss"),
    ("heart_elf", "boss", "The Reincarnated Elf", "the Elf Reincarnation boss"),
    ("diamond_kingdom", "boss", "The Diamond Kingdom's Champion", "the Diamond Kingdom boss"),
    ("devil_arc", "megicula", "Megicula", "the devil Megicula"),
    ("devil_arc", "lucifero", "Lucifero", "the devil Lucifero"),
    ("devil_arc", "astaroth", "Astaroth", "the devil Astaroth"),
]
for arc, slot, ttl, what in FUTURE:
    a = add("future/%s_%s" % (arc, slot), ar + arc, ttl,
            "Coming soon: %s is not in the Multiverse yet. This advancement is granted by its death once it is made." % what,
            "minecraft:barrier", impossible(), frame="goal", xp=150, hidden=True, chat=True)
    a.future = True

# ================================================================================================================ followers (6.50.0, rule 24)
# The Unlimited Gacha followers (tidecaller + the kit cards). Events: gacha.summon <card> when a follower is called, gacha.trust <card>:<level> when its trust reaches a level (5 = Sworn).
FOLLOWERS = [   # card id, name, in-character line (the follower's), icon
    ("stonehide", "Stonehide Brute", "\"Hit me. Go on. I will tell you when it hurts.\"", "minecraft:shield"),
    ("moonblade", "Moonblade Dancer", "\"Two blades, one moon. Keep up.\"", "minecraft:iron_sword"),
    ("tidecaller", "Wavecaller Adept", "\"The tide answers to those who ask it kindly.\"", "minecraft:heart_of_the_sea"),
    ("cinder_sage", "Cinder Sage", "\"Ash remembers every fire.\"", "minecraft:blaze_powder"),
    ("gale_lancer", "Gale Lancer", "\"Faster than the wind, and twice as rude.\"", "minecraft:trident"),
    ("aurora_maid", "Aurora Maid", "\"Your wounds are my business, master.\"", "minecraft:golden_apple"),
    ("void_fletcher", "Void Fletcher", "\"Stars are watching. Name the target.\"", "minecraft:bow"),
    ("war_doll", "War-Doll Seraph", "\"Orders received. Mercy not installed.\"", "minecraft:netherite_sword"),
    ("clockwork", "Clockwork Golem", "\"Tick. Tock. Nothing passes.\"", "minecraft:clock"),
    ("dawnbreaker", "Dawnbreaker Knight", "\"The dawn is not given. It is taken.\"", "minecraft:diamond_sword"),
    ("ember_archmage", "Archmage of Embers", "\"I have burned worlds. Do not ask me twice.\"", "minecraft:fire_charge"),
    ("winterfang", "Winterfang", "\"The cold has teeth.\"", "minecraft:snowball"),
    ("hollow_star", "Sovereign of Hollow Stars", "\"Even a dead star keeps its orbit.\"", "minecraft:nether_star"),
    ("last_bulwark", "The Last Bulwark", "\"Behind me. Always behind me.\"", "minecraft:netherite_chestplate"),
    ("crimson_sovereign", "Crimson Sovereign", "\"Kneel, or be remembered.\"", "minecraft:redstone"),
    ("veil_empress", "Veil-Dancer Empress", "\"Every petal is a verdict.\"", "minecraft:cherry_sapling"),
    ("fenrir", "Fenrir", "\"I was chained once. Never again.\"", "minecraft:bone"),
    # 6.51.0: the thirty newer cards (appended)
    ("hearthguard", "Hearthguard Squire", "\"Keep close; the hearth's warm behind me.\"", "minecraft:shield"),
    ("thornbow", "Thornbow Scout", "\"Eyes up. I'll mark the first one.\"", "minecraft:bow"),
    ("dusk_acolyte", "Dusk Acolyte", "\"Rest easy. The dusk mends what the day broke.\"", "minecraft:golden_apple"),
    ("ironvine", "Ironvine Duelist", "\"Vines or steel, I cut either.\"", "minecraft:diamond_sword"),
    ("sparkwright", "Sparkwright Apprentice", "\"Hold still, I'm calibrating a spark!\"", "minecraft:blaze_powder"),
    ("mistwalker", "Mistwalker Ranger", "\"The mist knows the way. Follow.\"", "minecraft:bow"),
    ("emberwing_knight", "Emberwing Knight", "\"My wings are lit. Where do we burn?\"", "minecraft:diamond_sword"),
    ("frostweaver", "Frostweaver", "\"A thread of winter, stitched to your will.\"", "minecraft:blaze_powder"),
    ("sunpetal_cleric", "Sunpetal Cleric", "\"Sun on your shoulders, petals at your feet.\"", "minecraft:golden_apple"),
    ("ravenshot", "Ravenshot", "\"One raven, one arrow. Pick a target.\"", "minecraft:bow"),
    ("granite_warden", "Granite Warden", "\"Mountains don't move. Neither do I.\"", "minecraft:shield"),
    ("tempest_dancer", "Tempest Dancer", "\"A storm in step! Keep up!\"", "minecraft:diamond_sword"),
    ("runebound_scholar", "Runebound Scholar", "\"Sit, observe, and let the runes work.\"", "minecraft:blaze_powder"),
    ("abyss_harpooner", "Abyss Harpooner", "\"From the deep, a harpoon. For you.\"", "minecraft:bow"),
    ("stormcaller_regent", "Stormcaller Regent", "\"The sky owes me thunder. I collect.\"", "minecraft:blaze_powder"),
    ("phoenix_vestal", "Phoenix Vestal", "\"Rise again. I'll light the way.\"", "minecraft:golden_apple"),
    ("obsidian_juggernaut", "Obsidian Juggernaut", "\"Aim at me. Everything else lives.\"", "minecraft:shield"),
    ("shadow_ronin", "Shadow Ronin", "\"A masterless blade serves you. Choose well.\"", "minecraft:diamond_sword"),
    ("starforge_artificer", "Starforge Artificer", "\"I forged this star. Let me show you.\"", "minecraft:blaze_powder"),
    ("dragonbane_templar", "Dragonbane Templar", "\"I have felled dragons. Name the next.\"", "minecraft:diamond_sword"),
    ("tempest_archon", "Tempest Archon", "\"Hear the sky? It speaks through me.\"", "minecraft:blaze_powder"),
    ("verdant_oracle", "Verdant Oracle", "\"The forest foretold you. Be well.\"", "minecraft:golden_apple"),
    ("nightfall_huntress", "Nightfall Huntress", "\"The night is my quiver. Aim.\"", "minecraft:bow"),
    ("titan_of_ash", "Titan of Ash", "\"I carry the mountain's last fire. Stand behind.\"", "minecraft:shield"),
    ("celestial_lancer", "Celestial Lancer", "\"A spear of stars. Choose the one to fall.\"", "minecraft:diamond_sword"),
    ("world_tree_guardian", "World-Tree Guardian", "\"Roots run deep. So does my oath.\"", "minecraft:nether_star"),
    ("eclipse_queen", "Eclipse Queen", "\"When the sun hides, I reign.\"", "minecraft:nether_star"),
    ("heavenpiercer", "Heavenpiercer", "\"My arrow has pierced heaven. Choose a foe.\"", "minecraft:nether_star"),
    ("primordial_dragon", "Primordial Dragon", "\"*roar* Before kings, before gods, I was.\"", "minecraft:nether_star"),
    ("grace_of_the_first_dawn", "Grace of the First Dawn", "\"All wounds close before the first light.\"", "minecraft:nether_star"),
]
fo = "followers/"
NEW_FROM = 17   # 6.51.1: the thirty newer cards live in a second tab so no tab grows past the layout limit (AdvancementLayoutTest)
add(fo + "first", None, "Unlimited Gacha", "\"Nothing is promised, and everything is possible.\" - the Unlimited Gacha. Call your first follower.",
    "minecraft:amethyst_shard", ev_any(*[("gacha.summon", c[0]) for c in FOLLOWERS[:NEW_FROM]]), xp=20)
add(fo + "first_new", None, "New Arrivals", "\"More came through the gate than anyone counted.\" - the Unlimited Gacha. Call one of the thirty newer followers.",
    "minecraft:nether_star", ev_any(*[("gacha.summon", c[0]) for c in FOLLOWERS[NEW_FROM:]]), xp=20)
NEW_GIFTS = {   # the newer followers that have a kit: the first gift stands between the call and the oath, so the tab gets no new row
    "world_tree_guardian": "\"A ring for every year I kept my word. This one is yours.\"",
    "eclipse_queen": "\"Stand in my shadow long enough, and it learns your name.\"",
    "heavenpiercer": "\"I gave the sky an arrow. I can spare you a feather.\"",
    "primordial_dragon": "\"I do not share my hoard. Take it before I think again.\"",
    "grace_of_the_first_dawn": "\"Hold out your hands. The morning is not heavy.\"",
    "hearthguard": "\"Hands out. It is hot, so do not say I did not warn you.\"",
    "thornbow": "\"Mind the thorns. The good part is behind them.\"",
    "dusk_acolyte": "\"Take a little of the evening with you. It keeps.\"",
    "ironvine": "\"I pruned this one for you. It still bites.\"",
    "sparkwright": "\"It probably will not explode. Probably!\"",
    "mistwalker": "\"Rain does not ask who it falls on. Here, hold some.\"",
    "emberwing_knight": "\"Every flame I own was somebody\u2019s last candle. Take one. Keep it lit.\"",
    "frostweaver": "\"I wove you in. One thread, near the edge, where it holds.\"",
    "sunpetal_cleric": "\"Turn your face to it, dear. That is all the flowers ever do.\"",
    "ravenshot": "\"The raven picked it for you. I would not ask where from.\"",
    "granite_warden": "\"Took me a hundred years to learn. You have the afternoon.\"",
    "tempest_dancer": "\"One step of mine for you. Do not count, listen.\"",
    "runebound_scholar": "\"I have copied it out for you. Please, no fingerprints.\"",
    "abyss_harpooner": "\"Took this off something down there. It will not want it back.\"",
    "stormcaller_regent": "\"A little thunder, on loan. Do not drop it indoors.\"",
    "phoenix_vestal": "\"Cup your hands. It is only hot if you are afraid of it.\"",
    "obsidian_juggernaut": "\"Hold out your hand. No, the other way. It is still glowing.\"",
    "shadow_ronin": "\"I owe no lord. This I give because I wish to.\"",
    "starforge_artificer": "\"Fresh off the anvil! Mind the star, it is still settling.\"",
    "dragonbane_templar": "\"The order had many heirs once. Kneel. No, that is a joke. Take it.\"",
    "tempest_archon": "\"Open your window tonight. What blows in is yours.\"",
    "verdant_oracle": "\"I planted this the day before you asked.\"",
    "nightfall_huntress": "\"Take it, and do not light a lamp to look at it.\"",
    "titan_of_ash": "\"The city left this in my care. Now it is in yours.\"",
    "celestial_lancer": "\"First prize! You did not even have to throw a ring!\"",
}
for n_, (cid, nm, line, ic) in enumerate(FOLLOWERS):
    add(fo + cid, fo + ("first" if n_ < NEW_FROM else "first_new"), "Called: " + nm, line + " Call " + nm + " to your side.", ic, ev("gacha.summon", 1, cid), xp=15)
    if cid in NEW_GIFTS: add(fo + "gift_" + cid, fo + cid, nm + "'s Gift", NEW_GIFTS[cid] + " - %s. Be given a skill by %s." % (("the " + nm,) * 2), "minecraft:amethyst_shard", ev("follower.gift", 1, cid), xp=20)
    add(fo + cid + "_sworn", fo + ("gift_" if cid in NEW_GIFTS else "") + cid, "Sworn: " + nm, line + " Earn " + nm + "'s full trust (Sworn) and receive every skill it can gift.", ic,
        ev("gacha.trust", 1, cid + ":5"), frame="goal", xp=60)


# Summoner / Summoner of Beginnings (lane SUMMONER, rule 24): filed in the Unlimited Gacha tab (the followers tab), no new tab.
# Events (fired on the server): summoner.grimoire, summoner.fuse <card>, summoner.awaken <card>, summoner.art <art id>, summoner.verdict, shop.skill_scroll.
SU = "followers/summoner_"
# Owner: acquiring the skill must be impossible to miss: a toast and a chat line, at the head of the Summoner's line (the Skills tab keeps its quiet one).
add(SU + "acquired", fo + "first", "Summoner", "\"You have no book yet, only the pull of one. Answer it.\" - the Grimoire of Beginnings. Acquire the Summoner skill.",
    "minecraft:writable_book", ev("skill.acquired", 1, "summoner"), frame="goal", xp=40)
add(SU + "grimoire", SU + "acquired", "The Grimoire", "\"Every name in this book once answered a call.\" - the Grimoire of Beginnings. Open the Summoner's grimoire.",
    "minecraft:enchanted_book", ev("summoner.grimoire"), xp=20)
add(SU + "fuse", SU + "grimoire", "Two Become One", "\"Two pages, one verdict.\" - the Grimoire of Beginnings. Fuse two cards into a new one.",
    "minecraft:smithing_table", ev("summoner.fuse"), xp=40)
add(SU + "awaken", SU + "grimoire", "Awaken", "\"Wake. The world forgets, but you do not.\" - the Summoner of Beginnings. Wake a card's big move.",
    "minecraft:beacon", ev("summoner.awaken"), frame="goal", xp=60)
add(SU + "art", SU + "awaken", "A God's Art", "\"A king's word is a law that walks.\" - the Summoner of Beginnings. Cast one of the God arts.",
    "minecraft:nether_star", ev("summoner.art"), frame="challenge", xp=150)
add(SU + "verdict", SU + "art", "Divine Verdict", "\"It was decided before you drew breath.\" - the Summoner of Beginnings. Let your army end a beaten foe with the Divine Verdict.",
    "minecraft:wither_skeleton_skull", ev("summoner.verdict"), frame="challenge", xp=150)
add(SU + "lord_acquired", SU + "fuse", "Summoner of Beginnings", "\"The first page was yours all along.\" - the Grimoire of Beginnings. Acquire Summoner of Beginnings.",
    "minecraft:nether_star", ev("skill.acquired", 1, "lord_of_summons"), frame="challenge", xp=200)
add(SU + "echo", SU + "grimoire", "An Echo Caught", "\"Nothing that is beaten is ever fully gone.\" - the Blank Card. Catch the echo of a fallen boss with a Blank Card.",
    "minecraft:white_banner", ev("summoner.echo"), xp=40)
add(SU + "astrel", SU + "echo", "Whom Do You Fight For?", "\"Whom do you fight for?\" - Astrel, the Star Between. Find Astrel by sleeping under the open sky with a Rank A card of every type and echoes from five worlds.",
    "minecraft:amethyst_shard", ev("summoner.astrel"), frame="challenge", xp=200)
import os as _o1, re as _r1
_PARTY = _r1.findall(r'new Def\("([a-z0-9_]+)", "[^"]*", "[a-z]+", (\d)', open(_o1.path.join(_o1.path.dirname(_o1.path.abspath(__file__)), "..", "..", "src/main/java/com/newuniverse/nusmp/skill/PartyTable.java"), encoding="utf-8").read())
add(SU + "party", SU + "grimoire", "The Party", "\"Allen's friends each carried one gift. Learn it, and it becomes the first move of something greater.\" - Allen's party. Learn any skill of Allen's party (Hell Mode).",
    "minecraft:iron_sword", ev_any(*[("skill.acquired", i) for i, _t in _PARTY]), xp=40)
add(SU + "party_unique", SU + "party", "A Hero's Own", "\"Mine now. Only mine.\" - Allen's party. Grow a party skill into its Unique.",
    "minecraft:diamond_sword", ev_any(*[("skill.acquired", i) for i, t in _PARTY if t == "1"]), frame="goal", xp=100)
add(SU + "party_emperor", SU + "party_unique", "Emperor", "\"An emperor is a hero that nobody dared to stop.\" - Allen's party. Reach the Ultimate of a party hero.",
    "minecraft:netherite_sword", ev_any(*[("skill.acquired", i) for i, t in _PARTY if t == "2"]), frame="challenge", xp=250)
# Krena's own kit (docs/owner/summoner_pack/party/krena.md). Event (server): party.krena.move <move id>, fired by KrenaSkill when a move lands.
add(SU + "krena_overlord", SU + "party_unique", "The Overlord's Blade", "\"One cut, and the guard is gone.\" - Krena. Land the Overlord Sword (Sword Saint, 25 % mastery).",
    "minecraft:diamond_sword", ev("party.krena.move", 1, "overlord_sword"), frame="goal", xp=80)
add(SU + "krena_rider", SU + "party_emperor", "Dragon Rider", "\"Hold on. We're going up.\" - Krena. Ride a friendly dragon follower with Mount Dragon.",
    "minecraft:nether_star", ev("party.krena.move", 1, "mount_dragon"), frame="challenge", xp=150)
# Dogora's own kit (docs/owner/summoner_pack/party/dogora.md). Event (server): party.dogora.move <move id>, fired by DogoraSkill when a move lands. Hung under Krena's two, so the tab gets no new row.
add(SU + "dogora_peerless", SU + "krena_overlord", "No One Beside It", "\"One swing. Stand back.\" - Dogora. Land Peerless Slash (Berserk Axe, 25 % mastery).",
    "minecraft:blaze_powder", ev("party.dogora.move", 1, "peerless_slash"), frame="goal", xp=80)
add(SU + "dogora_kagutsuchi", SU + "krena_rider", "The Fire God's Axe", "\"It burns. Good.\" - Dogora. Wake Kagutsuchi.",
    "minecraft:fire_charge", ev("party.dogora.move", 1, "kagutsuchi"), frame="challenge", xp=150)
# Cecile's own kit (docs/owner/summoner_pack/party/cecile.md). Event (server): party.cecile.move <move id>, fired by CecileSkill. Hung under Dogora's two, so the tab gets no new row.
add(SU + "cecile_twin", SU + "dogora_peerless", "Two Stars Falling", "\"One was a warning.\" - Cecile. Call the Twin Meteor.",
    "minecraft:fire_charge", ev("party.cecile.move", 1, "twin_meteor"), frame="goal", xp=80)
add(SU + "cecile_abyss", SU + "dogora_kagutsuchi", "Into the Abyss", "\"Do not look down. I mean it, Allen.\" - Cecile. Open the Abyss.",
    "minecraft:ender_eye", ev("party.cecile.move", 1, "abyss"), frame="challenge", xp=150)
# Keel's own kit. Event (server): party.keel.move <move id>, fired by KeelSkill.
add(SU + "keel_prayer", SU + "cecile_twin", "A Saint Kneels", "\"Stand still. All of you. I only want to say this once.\" - Keel. Call Holy Prayer.",
    "minecraft:golden_apple", ev("party.keel.move", 1, "holy_prayer"), frame="goal", xp=80)
add(SU + "keel_revive", SU + "cecile_abyss", "Not Today", "\"I did not give you permission to die.\" - Keel. Call Last Prayer.",
    "minecraft:totem_of_undying", ev("party.keel.move", 1, "last_prayer"), frame="challenge", xp=150)
# Miren, the Cardless (lane MIREN, rule 24): same tab, hung under the last leaf so the tab stays within the 32-row limit (AdvancementLayoutTest). Events (server): miren.meet, miren.trial <1|2|3>, miren.duel, miren.skin.
MI = "followers/miren_"
add(MI + "meet", SU + "astrel", "Miren, the Cardless", "\"I lost my book, so I paint my cards in the air.\" - Miren. Speak to the rival summoner who paints her cards in the air.",
    "minecraft:book", ev("miren.meet"), xp=20)
add(MI + "trial1", MI + "meet", "Five Against Five", "\"Five of mine, five of yours. Do not count on the sixth.\" - Miren. Win her first trial and choose your free Rank B card.",
    "minecraft:iron_sword", ev("miren.trial", 1, "1"), frame="goal", xp=60)
add(MI + "trial2", MI + "trial1", "The Generals Bow", "\"My Generals have never bowed before.\" - Miren. Win her second trial and open Chain of Command early.",
    "minecraft:golden_helmet", ev("miren.trial", 1, "2"), frame="goal", xp=100)
add(MI + "trial3", MI + "trial2", "The Book Returns", "\"Nine types, one book. Now I can be fair.\" - Miren. Win her third trial and learn the Blank Card recipe.",
    "minecraft:enchanted_book", ev("miren.trial", 1, "3"), frame="challenge", xp=200)
add(MI + "duel", MI + "trial1", "One Hand a Day", "\"A card game is only worth playing every day.\" - Miren. Win a daily card duel against her.",
    "minecraft:clock", ev("miren.duel"), xp=40)
add(MI + "skin", MI + "duel", "Dressed in Ink", "\"A card should look like it means it.\" - Miren. Buy a card skin from her.",
    "minecraft:painting", ev("miren.skin"), xp=40)
add(fo + "skill_scroll", fo + "first", "A Witch's Bargain", "\"Gold buys what the world forgot to hide.\" - the Black Market witch. Learn a skill from a scroll she sold you.",
    "minecraft:book", ev("shop.skill_scroll"), xp=40)


# lane KIT-B (merged 6.51.0): the gifts the UR / SUR followers hand over as trust grows. Events (gacha/FollowerTrust.settle): follower.gift <card> for every skill copy handed over, follower.sworn <card> once at Sworn.
add(fo + "first_gift", fo + "first", "A Follower's Gift", "\"Take it. I have no use for it that you cannot give it a better one.\" - a follower of the Gacha. Be given a skill by a follower who trusts you.",
    "minecraft:golden_apple", ev("follower.gift"), xp=25)
add(fo + "sworn", fo + "first_gift", "Sworn", "\"My word is yours until the last page.\" - a follower of the Gacha. Raise any follower's trust to Sworn and receive its last gifts.",
    "minecraft:lead", ev("follower.sworn"), frame="goal", xp=100)
KIT_GIFTS = [
    ("dawnbreaker", "Dawnbreaker Knight", "minecraft:honey_bottle", "\"The sun does not ask who deserves its light.\" - the Dawnbreaker Knight.", "\"Swear it by the dawn, and I will stand in front of you at every dusk.\" - the Dawnbreaker Knight."),
    ("ember_archmage", "Archmage of Embers", "minecraft:blaze_powder", "\"A spark shared is a spark that never dies.\" - the Archmage of Embers.", "\"Burn beside me, and even the ashes will remember your name.\" - the Archmage of Embers."),
    ("winterfang", "Winterfang", "minecraft:powder_snow_bucket", "\"The pack shares its kill. Eat.\" - Winterfang.", "\"You run with the pack now. The winter will not touch you.\" - Winterfang."),
    ("hollow_star", "Sovereign of Hollow Stars", "minecraft:amethyst_shard", "\"Even a dead star gives light, if you are willing to be near it.\" - the Sovereign of Hollow Stars.", "\"The sky is empty, and I have chosen you to fill it.\" - the Sovereign of Hollow Stars."),
    ("last_bulwark", "The Last Bulwark", "minecraft:shield", "\"A wall is only as good as the one it stands for.\" - the Last Bulwark.", "\"As long as I stand, you do not fall. This is my oath.\" - the Last Bulwark."),
    ("crimson_sovereign", "Crimson Sovereign", "minecraft:netherite_scrap", "\"A king rewards loyalty. Do not mistake it for kindness.\" - the Crimson Sovereign.", "\"Kneel, and I will give you a place on my throne.\" - the Crimson Sovereign."),
    ("veil_empress", "Veil-Dancer Empress", "minecraft:cherry_sapling", "\"A petal for a kindness. I never forget either.\" - the Veil-Dancer Empress.", "\"Dance with me beneath the moon, and the veils will keep you.\" - the Veil-Dancer Empress."),
    ("fenrir", "Fenrir", "minecraft:chain", "*growl* \"Unchain me.\" - Fenrir. Free a chain-bound beast with your trust.", "\"The chain... breaks. At last.\" - Fenrir."),
]
for card, nm, icon, gift_line, sworn_line in KIT_GIFTS:
    add(fo + "gift_" + card, fo + "first_gift", nm + "'s Gift", gift_line + " Be given a skill by %s." % nm, icon, ev("follower.gift", 1, card), xp=20)
    add(fo + "sworn_" + card, fo + "gift_" + card, "Sworn to " + nm, sworn_line + " Raise %s's trust to Sworn." % nm, icon, ev("follower.sworn", 1, card), frame="challenge", xp=150)


# 6.58.0: "Skills and Awakenings": one advancement for every skill the mod registers (fires from skill.SkillAcquire the first time a player really holds it), louder ones for the OP skills
# (those also get a server-wide chat line, skill.OpSkills), and the Sharingan line of the Naruto world. Names come from the lang file, so a new skill is covered by re-running this generator.
import json as _json, os as _os, re as _re
_ROOT = _os.path.join(_os.path.dirname(_os.path.abspath(__file__)), "..", "..")
_LANG = _json.load(open(_os.path.join(_ROOT, "src/main/resources/assets/anime_multiverse/lang/en_us.json"), encoding="utf-8"))
_SRC = open(_os.path.join(_ROOT, "src/main/java/com/newuniverse/nusmp/skill/NUSkills.java"), encoding="utf-8").read()
sk = "skills/"
add(sk + "first", "root", "Awakened", "\"A skill is a promise the world keeps for you.\" - the Great Sage. Acquire your first skill.", "minecraft:enchanted_book", ev("skill.acquired"), xp=10)
SK_OP = {"shishou": "\"I am your sword, your teacher and your conscience. Do not waste any of them.\" - Shishou.",
         "shinso_system": "\"Self-evolution is not a gift. It is a debt you repay with every fight.\" - the Shinso System.",
         "system_lady": "\"Status window open. Welcome, wielder.\" - the System Lady.",
         "unlimited_gacha": "\"One more pull. Just one more.\" - the Unlimited Gacha.",
         "unlimited_gacha_ultimate": "\"There is no limit left to pull against.\" - the Unlimited Gacha, Ultimate.",
         "mangekyo_sharingan": "\"Only those who have lost what they loved may see this.\" - Itachi."}
SK_PARENT = {"mangekyo_sharingan": "learn_sharingan", "kamui": "learn_mangekyo_sharingan"}
_ids = _re.findall(r'SKILLS\.register\("([a-z0-9_]+)"', _SRC)
_skip = {"sharingan", "mangekyo_sharingan", "kamui", "mana_sense_gacha"} | {i for i, _t in _PARTY}   # the party skills get their own three advancements (followers tab) so the Skills tab stays short
_plain = []
for _id in _ids:
    if _id in _skip:
        continue
    nm = _LANG.get("anime_multiverse.skill." + _id) or _id.replace("_", " ").title()
    if _id in SK_OP:
        add(sk + "learn_" + _id, sk + "first", "Awakened: " + nm, SK_OP[_id] + " Acquire the skill " + nm + ".", "minecraft:nether_star", ev("skill.acquired", 1, _id), frame="challenge", xp=150)
    else:
        _plain.append((_id, nm))
# Lane shinso-ui (rule 24): the System window, casts, Library and the sword AI (events fired by shishou.system.SystemCast / SystemLibrary / SystemService / ShishouAiGoal). In Announce-san's and Shishou's own voices.
add(sk + "shinso_evolve", sk + "learn_shinso_system", "First Form", "\"A new form is only a skill that stopped being afraid of the next.\" - Announce-san. Awaken or evolve a skill in the System window.", "minecraft:experience_bottle", ev("shinso.evolve"), xp=30)
add(sk + "shinso_cast", sk + "learn_shinso_system", "Say It Out Loud", "\"A skill unused is only a rumour.\" - Announce-san. Use any cast of the System.", "minecraft:blaze_powder", ev("shinso.cast"), xp=30)
add(sk + "shinso_casts_10", sk + "shinso_cast", "Ten Voices", "\"Ten casts. I have started to recognise your breathing.\" - Announce-san. Use System casts ten times.", "minecraft:fire_charge", ev("shinso.cast", 10), frame="goal", xp=80)
add(sk + "shinso_library", sk + "learn_shinso_system", "Reading Hour", "\"Open the book. It will not bite. Probably.\" - Announce-san. Study a book of the System Library.", "minecraft:book", ev("shinso.library"), xp=30)
add(sk + "shinso_library_8", sk + "shinso_library", "The Whole Shelf", "\"Eight books, and not one dog-eared page. Admirable.\" - Announce-san. Study the Library eight times.", "minecraft:enchanted_book", ev("shinso.library", 8), frame="goal", xp=100)
add(sk + "shinso_sword_ai", sk + "learn_shishou", "He Hunts Alone", "\"Throw me and watch. I choose my own.\" - Shishou. Let Shishou pick his own target after you throw him.", "minecraft:iron_sword", ev("shinso.ai"), xp=30)
# the other skills fill extra tabs of at most 20 (the tab layout keeps every tab short): Skills II, III, ... each headed by a "Skill Shelf" advancement
SK_CHUNK = 20
for _n in range(0, len(_plain), SK_CHUNK):
    _k = _n // SK_CHUNK
    _head = sk + "shelf_%d" % (_k + 2)
    add(_head, "root", "Skill Shelf " + ("I" * (_k + 2) if _k < 2 else str(_k + 2)), "\"Every skill is a page in the book of the world.\" - the Great Sage. Acquire any skill.", "minecraft:book", ev("skill.acquired"), xp=5)
    for _id, nm in _plain[_n:_n + SK_CHUNK]:
        add(sk + "learn_" + _id, _head, "Learned: " + nm, "Acquire the skill " + nm + ".", "minecraft:book", ev("skill.acquired", 1, _id), xp=10)
SK_SHELVES = (len(_plain) + SK_CHUNK - 1) // SK_CHUNK
# the Sharingan line (events: skill.SharinganSkill, MangekyoSkill, KamuiSkill, Amaterasu)
add(sk + "learn_sharingan", sk + "first", "Learned: Sharingan", "\"This eye sees through everything.\" - Kakashi. Acquire the Sharingan.", "minecraft:ender_eye", ev("skill.acquired", 1, "sharingan"), frame="goal", xp=40)
add(sk + "sharingan_eyes", sk + "learn_sharingan", "Open Your Eyes", "\"Sharingan!\" - Kakashi. Open your Sharingan eyes.", "minecraft:spider_eye", ev("sharingan.eyes"), xp=15)
add(sk + "sharingan_tomoe_2", sk + "sharingan_eyes", "Two Tomoe", "\"The second tomoe turns, and your enemy's moves slow.\" - Kakashi. Grow the Sharingan to two tomoe.", "minecraft:redstone", ev("sharingan.tomoe", 1, "2"), xp=25)
add(sk + "sharingan_tomoe_3", sk + "sharingan_tomoe_2", "Three Tomoe", "\"Now it is complete.\" - Kakashi. Master the Sharingan to three tomoe.", "minecraft:amethyst_shard", ev("sharingan.tomoe", 1, "3"), frame="goal", xp=60)
add(sk + "sharingan_eye_taken", sk + "sharingan_tomoe_3", "Take Their Eyes", "\"An eye for an eye is only the beginning.\" - a Sharingan user. Kill a Kakashi or another Sharingan user with Take Their Eyes armed.", "minecraft:spider_eye", ev("sharingan.eye_taken"), frame="goal", xp=80)
add(sk + "learn_mangekyo_sharingan", sk + "sharingan_tomoe_3", "Awakened: Mangekyo Sharingan", SK_OP["mangekyo_sharingan"] + " Evolve the Sharingan into the Mangekyo.", "minecraft:nether_star", ev("skill.acquired", 1, "mangekyo_sharingan"), frame="challenge", xp=150)
add(sk + "mangekyo_phase", sk + "learn_mangekyo_sharingan", "Kamui: Phase", "\"Nothing can touch me now.\" - Obito. Phase out with the right eye.", "minecraft:ender_pearl", ev("mangekyo.phase"), xp=40)
add(sk + "mangekyo_snipe", sk + "learn_mangekyo_sharingan", "Kamui: Snipe", "\"Across any distance, the eye reaches.\" - Kakashi. Strike a target with the left eye.", "minecraft:compass", ev("mangekyo.snipe"), xp=40)
add(sk + "mangekyo_awaken", sk + "mangekyo_snipe", "Both Eyes Awake", "\"Two eyes, one will.\" - Madara. Awaken the second eye with a Phase 2 eye.", "minecraft:ender_eye", ev("mangekyo.awaken"), frame="goal", xp=100)
add(sk + "learn_kamui", sk + "mangekyo_awaken", "Awakened: Kamui", "\"Welcome to my world.\" - Obito. Master the Mangekyo and become Kamui.", "minecraft:end_crystal", ev("skill.acquired", 1, "kamui"), frame="challenge", xp=200)
add(sk + "susanoo", sk + "learn_kamui", "Susano'o", "\"A god of storms, made of chakra.\" - Itachi. Raise the Susano'o.", "minecraft:iron_chestplate", ev("kamui.susanoo"), frame="challenge", xp=200)
add(sk + "amaterasu", sk + "learn_mangekyo_sharingan", "Amaterasu", "\"A black flame that burns until the target is ash.\" - Itachi. Light a target with Amaterasu.", "minecraft:campfire", ev("sharingan.amaterasu"), frame="goal", xp=80)
# ART-2 (wiring phases 4 and 5, rule 24): the Blender weapons and the armour sets of the seven UR / SUR followers, one pair per card under the card's gift node. Criteria: carry the item (the weapon),
# carry the four pieces of the set (the armour); the arsenal goal needs all seven weapons. Titles are in the follower's own voice.
GACHA_GEAR = [
    ("ember_archmage", "Archmage of Embers", "emberwake_staff", "Emberwake Staff", "cinder_regalia", "Cinder Regalia", "\"Hold the flame by its handle, child. It bites the hand that fears it.\" - the Archmage of Embers."),
    ("winterfang", "Winterfang", "rimefang_dagger", "Rimefang Dagger", "frost_hunter", "Frost Hunter Gear", "\"Cold steel for a cold trail. The pack hunts in pairs.\" - Winterfang."),
    ("hollow_star", "Sovereign of Hollow Stars", "starless_orrery", "Starless Orrery", "starweaver_vestments", "Starweaver Vestments", "\"Every star in it is dead. Watch how beautifully they turn.\" - the Sovereign of Hollow Stars."),
    ("last_bulwark", "The Last Bulwark", "bastion_aegis", "Bastion Aegis", "bastion_plate", "Bastion Plate", "\"Strike the wall. The wall remembers every blow and forgives none.\" - the Last Bulwark."),
    ("crimson_sovereign", "Crimson Sovereign", "sanguine_regalia", "Sanguine Regalia", "crimson_king", "Crimson King Regalia", "\"A king's blade is long enough to reach the one who lied to him.\" - the Crimson Sovereign."),
    ("veil_empress", "Veil-Dancer Empress", "veilbow", "Veilbow", "imperial_veil", "Imperial Veil Robes", "\"No arrow in the quiver. The veil provides.\" - the Veil-Dancer Empress."),
    ("fenrir", "Fenrir", "brokenbond", "Brokenbond", "fenrir_bindings", "Fenrir Bindings", "*growl* \"The chain broke. Keep the pieces. They remind me.\" - Fenrir."),
]
add(fo + "gear", None, "Arms of the Gacha", "\"Every master of the Gacha carries something that was forged for no one else.\" Hold the weapon of any UR or SUR follower.",
    "anime_multiverse:emberwake_staff", have(*["anime_multiverse:" + g[2] for g in GACHA_GEAR], mode="any"), xp=20)
for card, nm, wid, wnm, sid, snm, line in GACHA_GEAR:
    add(fo + "weapon_" + card, fo + "gear", "Armed: " + wnm, line + " Hold the " + wnm + ", the weapon of " + nm + ".", "anime_multiverse:" + wid, have("anime_multiverse:" + wid), xp=30)
    pieces = ["anime_multiverse:" + sid + sfx for sfx in ("_hood", "", "_leggings", "_boots")]
    add(fo + "armour_" + card, fo + "weapon_" + card, "Dressed: " + snm, "Gather all four pieces of the " + snm + ", the armour of " + nm + ".", "anime_multiverse:" + sid, have(*pieces), frame="goal", xp=60)
# 7.90.0: armour with wings (wings.WingFlight)
add(fo + "wings_fly", fo + "armour_emberwing_knight", "Borrowed Wings", "\"They are not yours. So hold them as if someone will ask for them back.\" - Emberwing Knight. Fly with armour that has wings.",
    "anime_multiverse:follower_emberwing_knight", ev("wings.fly"), xp=30)
add(fo + "wings_top", fo + "wings_fly", "Older Than the Sky", "\"NOW THEY REMEMBER HOW.\" - Primordial Dragon. Fly with wings of the third level.",
    "minecraft:elytra", ev("wings.fly", arg="3"), frame="goal", xp=80)
add(fo + "arsenal", fo + "gear", "Arsenal of the Gacha", "\"Seven masters, seven weapons, and not one of them would lend you theirs.\" Hold the weapon of every UR and SUR follower.",
    "anime_multiverse:emberwake_staff", have(*["anime_multiverse:" + g[2] for g in GACHA_GEAR]), frame="challenge", xp=200)

# The eighteen class armours (classarmour), beside the avatars that can wear them.
CLASS_ARMOUR = [
    ('dawnward', 'Dawnward Plate', 'Dawnward', '"Stand behind me. The night ends here."'),
    ('nightfang', 'Nightfang Garb', 'Nightfang', '"You heard nothing. That was the last thing you heard."'),
    ('bloodtusk', 'Bloodtusk Hides', 'Bloodtusk', '"Cut me again! I was only getting warm!"'),
    ('tidewarden', 'Tidewarden Robes', 'Tidewarden', '"The tide goes out. It always comes back."'),
    ('oni_guard', 'Oni Guard Armour', 'Oni Guard', '"One breath. One cut. Then bow."'),
    ('heartwood', 'Heartwood Bark', 'Heartwood', '"Sit down. Let the roots do the work."'),
    ('skyfletch', 'Skyfletch Leathers', 'Skyfletch', '"Look up. No, higher."'),
    ('wildstalker', 'Wildstalker Gear', 'Wildstalker', '"It passed here an hour ago. It is limping."'),
    ('ironbreaker', 'Ironbreaker Plate', 'Ironbreaker', '"Push. Go on. Push harder."'),
    ('voidrune', 'Voidrune Vestments', 'Voidrune', '"Do not read it aloud. It reads back."'),
    ('lotus_shade', 'Lotus Shade Garb', 'Lotus Shade', '"You struck a flower. I am over here."'),
    ('coinveil', 'Coinveil Coat', 'Coinveil', '"Finders keepers. I am very good at finding."'),
    ('sunvow', 'Sunvow Vestments', 'Sunvow', '"Kneel if you must. I will do the standing."'),
    ('stillpeak', 'Stillpeak Stone', 'Stillpeak', '"I have hit nothing for forty years. Come here."'),
    ('larksong', 'Larksong Tailcoat', 'Larksong', '"You die on the chorus. Do try to keep time."'),
    ('gravebloom', 'Gravebloom Shroud', 'Gravebloom', '"Do not weep for them. They start work tonight."'),
    ('hexbound', 'Hexbound Iron', 'Hexbound', '"Hit me. The one I owe is watching you now."'),
    ('cogwright', 'Cogwright Brass', 'Cogwright', '"If it rattles, it runs. If it stops rattling, run."'),
]
add(sk + "class_armour", sk + "learn_creator_of_avatars", "Dress for the Part", "\"Clothes make the avatar. Or the one who made it.\" Make a chestplate of any class armour.",
    "anime_multiverse:dawnward", have(*["anime_multiverse:" + c[0] for c in CLASS_ARMOUR], mode="any"), xp=15)
for sid, full, nm, line in CLASS_ARMOUR:
    add(sk + "class_" + sid, sk + "class_armour", "Dressed: " + full, line + " Gather all four pieces of the " + nm + " set.", "anime_multiverse:" + sid,
        have(*["anime_multiverse:" + sid + sfx for sfx in ("_hood", "", "_leggings", "_boots")]), frame="goal", xp=40)
# The thirty outfits of the avatar creator as armour; texts and files come from tools/armour/build_outfits.py.
_outfit = _json.load(open(_os.path.join(_os.path.dirname(_os.path.abspath(__file__)), "..", "lang", "outfit_armour.json"), encoding="utf8"))
_outfits = [k.split(".")[2] for k in _outfit if k.startswith("item.") and k.endswith("_hood")]; _outfits = [k[:-5] for k in _outfits]
_word = lambda name, end: _outfit["advancement.anime_multiverse.skills." + name + "." + end]
add(sk + "outfit_armour", sk + "class_armour", _word("outfit_armour", "title"), _word("outfit_armour", "desc"), "anime_multiverse:outfit_wizard", have(*["anime_multiverse:" + c for c in _outfits], mode="any"), xp=15)
for _n, sid in enumerate(_outfits):                                            # six chains of five: one column of thirty is too tall for the tab
    add(sk + "class_" + sid, sk + ("outfit_armour" if _n < 6 else "class_" + _outfits[_n - 6]), _word("class_" + sid, "title"), _word("class_" + sid, "desc"), "anime_multiverse:" + sid,
        have(*["anime_multiverse:" + sid + sfx for sfx in ("_hood", "", "_leggings", "_boots")]), frame="goal", xp=40)

import spec_arc  # noqa: E402,F401  1.61.0: the characters of the arcs (tools/quests/arc_roster.txt)
spec_arc.build(S)

import spec_goku  # noqa: E402  CC Goku: the Dragon Ball branch
spec_goku.build(S)

# New Order (lane MHA, owner pack 2026-12-24): its own tab. Events: quests.NusmpEvents "neworder.set|<rule>" and "neworder.deed|<what>" (skill.NewOrderRuntime).
mh = "mha/"
add(mh + "say_the_word", "root", "Say the Word", "\"Name it, then tell it what is true.\" Get New Order.", "minecraft:bell", ev("skill.acquired", 1, "new_order"), xp=25)
for _p, _from, _title, _desc, _icon, _crit_, _frame in [
    ("two", "say_the_word", "Two at Once", "\"One hand, two laws.\" Have two rules standing.", "minecraft:paper", ev("neworder.deed", 1, "two"), "task"),
    ("m25", "say_the_word", "The Sky Stands Up", "\"Stand up, big friend.\" Reach 25% mastery and open Giant.", "minecraft:feather", ev("neworder.deed", 1, "m25"), "task"),
    ("m75", "m25", "Hands Off", "\"This one stays with me.\" Reach 75% mastery and open Rebel.", "minecraft:shield", ev("neworder.deed", 1, "m75"), "task"),
    ("m100", "m75", "Every Word Counts", "\"I know exactly what to say.\" Reach 100% mastery.", "minecraft:writable_book", ev("neworder.deed", 1, "m100"), "goal"),
    ("themis", "m100", "The Law Is Mine", "\"Here, I am the law.\" Evolve into Themis.", "minecraft:nether_star", ev("skill.acquired", 1, "themis"), "challenge"),
    ("world", "themis", "One Rule for Everyone", "\"In this place, nobody does that.\" Set your first World of Order.", "minecraft:ender_eye", ev("neworder.set", 1, "world"), "goal"),
    ("hold_breath", "say_the_word", "Hold Your Breath", "\"The air here is mine.\" Beat a foe inside your Vacuum.", "minecraft:glass_bottle", ev("neworder.deed", 1, "hold_breath"), "task"),
    ("big_friend", "m25", "Big Friend", "\"Together now!\" Hit 3 foes with one punch of the air giant.", "minecraft:mace", ev("neworder.deed", 1, "big_friend"), "goal"),
    ("return_to_sender", "say_the_word", "Return to Sender", "\"I believe this is yours.\" Beat a foe with its own shot, sent back by Catch.", "minecraft:arrow", ev("neworder.deed", 1, "return_to_sender"), "goal"),
    ("bind", "say_the_word", "I Said Stay", "\"Stay right there.\" Hold a foe with Bind.", "minecraft:chain", ev("neworder.set", 1, "bind"), "task"),
    ("warm_bath", "say_the_word", "Warm Bath", "\"Lovely temperature.\" Stand in lava for 10 seconds under Hazard.", "minecraft:lava_bucket", ev("neworder.deed", 1, "warm_bath"), "goal"),
    ("air_walk", "say_the_word", "Mind the Gap", "\"The air is solid if I say so.\" Take 100 steps on air with Footing.", "minecraft:white_wool", ev("neworder.deed", 1, "air_walk"), "task"),
    ("banana", "say_the_word", "Banana Peel", "\"Careful, the floor is slippery.\" Have 5 foes on Slick at once.", "minecraft:slime_ball", ev("neworder.deed", 1, "banana"), "goal"),
    ("not_yours", "m75", "Not Yours", "\"You picked the wrong power to steal.\" Have Rebel throw back a thief.", "minecraft:iron_sword", ev("neworder.deed", 1, "not_yours"), "goal"),
    ("refused", "themis", "No Means No", "\"No. No. And no.\" Turn away 10 bad effects with Refuse.", "minecraft:milk_bucket", ev("neworder.deed", 10, "refused"), "goal"),
    ("grounded", "themis", "Everyone Stays Down", "\"Feet on the ground, all of you.\" Make a flying foe fall with Gravity.", "minecraft:anvil", ev("neworder.deed", 1, "grounded"), "goal"),
    ("eight", "themis", "Room for Eight", "\"Behind me. All of you.\" Keep 8 friends safe with Sanctuary.", "minecraft:golden_apple", ev("neworder.deed", 1, "eight"), "challenge"),
]:
    add(mh + _p, mh + _from, _title, _desc, _icon, _crit_, frame=_frame, xp={"task": 20, "goal": 60, "challenge": 150}[_frame])

# One For All (first piece). Events: "ofa.deed|<what>" (skill.OneForAllSkill).
for _p, _from, _title, _desc, _icon, _crit_, _frame in [
    ("ofa", "say_the_word", "Handed the Torch", "\"This power is for saving people.\" Get One For All.", "minecraft:blaze_powder", ev("skill.acquired", 1, "one_for_all"), "goal"),
    ("ofa_cowl", "ofa", "Lines of Light", "\"All over the body, all the time.\" Turn on Full Cowl.", "minecraft:glowstone_dust", ev("ofa.deed", 1, "cowl"), "task"),
    ("ofa_sore", "ofa", "That Hurt", "\"Too much. Far too much.\" Get your first Sore Arm.", "minecraft:bone", ev("ofa.deed", 1, "sore"), "task"),
    ("ofa_head", "ofa", "Head First", "\"No arms? Use your head.\" Beat a foe with the headbutt.", "minecraft:iron_helmet", ev("ofa.deed", 1, "head"), "task"),
    ("ofa_wall", "ofa", "Through the Wall", "\"SMASH!\" Punch a foe into a wall.", "minecraft:cobblestone", ev("ofa.deed", 1, "wall"), "task"),
    ("ofa_whip", "ofa", "Loose Threads", "\"It just burst out of me!\" Use Blackwhip.", "minecraft:lead", ev("ofa.deed", 1, "whip"), "task"),
    ("ofa_save", "ofa_whip", "Got You", "\"I have got you. You are safe now.\" Catch a falling friend with Blackwhip.", "minecraft:feather", ev("ofa.deed", 1, "save"), "goal"),
    ("ofa_float", "ofa", "Off the Ground", "\"Her power. It is holding me up.\" Use Float.", "minecraft:phantom_membrane", ev("ofa.deed", 1, "float"), "task"),
    ("ofa_sense", "ofa", "Bad Feeling", "\"Something is coming. I can feel it.\" Dodge with Danger Sense.", "minecraft:bell", ev("ofa.deed", 1, "sense"), "goal"),
    ("ofa_smoke", "ofa", "Now You See Me", "\"You will not see me coming.\" Use Smokescreen.", "minecraft:purple_dye", ev("ofa.deed", 1, "smoke"), "task"),
    ("ofa_fajin", "ofa", "Wound Up", "\"Store it, then let it all out.\" Use Fa Jin.", "minecraft:blaze_powder", ev("ofa.deed", 1, "fajin"), "task"),
    ("ofa_gear", "ofa", "Shift Up", "\"Second gear. Keep up if you can.\" Use Gearshift.", "minecraft:clock", ev("ofa.deed", 1, "gear"), "task"),
    ("ofa_return", "ofa", "Return to Sender", "\"You dropped these.\" Send caught shots back with Gearshift.", "minecraft:arrow", ev("ofa.deed", 1, "return"), "goal"),
    ("ofa_evolve", "ofa_gear", "Past the Limit", "\"Plus... ULTRA!\" Evolve One For All.", "minecraft:nether_star", ev("skill.acquired", 1, "one_for_all_plus_ultra"), "challenge"),
    ("ofa_hair", "ofa", "An Odd Snack", "\"Eat this.\" Eat the Strand of Hair.", "anime_multiverse:strand_of_hair", ev("ofa.deed", 1, "hair"), "task"),
    ("ofa_passed", "ofa_gear", "Your Turn", "\"You're next.\" Pass One For All on.", "minecraft:totem_of_undying", ev("ofa.deed", 1, "passed"), "goal"),
    ("ofa_handed", "ofa_passed", "Handed Down", "\"I'll carry it.\" Receive One For All from another player.", "minecraft:book", ev("ofa.deed", 1, "handed"), "goal"),
    ("ofa_embers", "ofa_passed", "Last Spark", "\"Burn out bright.\" Use up Last Embers.", "minecraft:coal", ev("ofa.deed", 1, "embers"), "challenge"),
    ("ofa_overdrive", "ofa", "Overdrive", "\"One hundred and twenty percent.\" Use Overdrive.", "minecraft:fire_charge", ev("ofa.deed", 1, "overdrive"), "goal"),
    ("ofa_overlay", "ofa", "Still Moving", "\"My body may stop. It won't.\" Use Deku Overlay.", "minecraft:vine", ev("ofa.deed", 1, "overlay"), "goal"),
]:
    add(mh + _p, mh + _from, _title, _desc, _icon, _crit_, frame=_frame, xp={"task": 20, "goal": 60, "challenge": 150}[_frame])

# Half-Cold Half-Hot (first part). Events: "hchh.deed|<move or rebound>" (skill.HalfColdHalfHotSkill).
for _p, _from, _title, _desc, _icon, _crit_, _frame in [
    ("hchh", "say_the_word", "Two Halves", "\"It's my power, not his.\" Get Half-Cold Half-Hot.", "minecraft:blue_ice", ev("skill.acquired", 1, "half_cold_half_hot"), "goal"),
    ("hchh_path", "hchh", "Ice Rink", "\"Keep up.\" Skate out on an Ice Path.", "minecraft:ice", ev("hchh.deed", 1, "ice_path"), "task"),
    ("hchh_grip", "hchh", "Cold Feet", "\"You're not going anywhere.\" Hold a foe with Frost Grip.", "minecraft:powder_snow_bucket", ev("hchh.deed", 1, "frost_grip"), "task"),
    ("hchh_rebound", "hchh", "The Other Side Too", "\"It's your power, isn't it?\" Land a Rebound.", "minecraft:fire_charge", ev("hchh.deed", 1, "rebound"), "goal"),
]:
    add(mh + _p, mh + _from, _title, _desc, _icon, _crit_, frame=_frame, xp={"task": 20, "goal": 60}[_frame])

# The Magic Knights Entrance Exam (package exam): "exam.started", "exam.passed", "exam.hands|<how many>", "exam.last", "exam.empty_road", "exam.gift".
for _p, _from, _title, _desc, _icon, _crit_, _frame, _xp in [
    ("exam_entered", "entrance_exam", "The Birds Do Not Like Me", "\"If they peck you, just get louder!\" - Asta. Enter the exam ground.", "minecraft:feather", ev("exam.started"), "task", 10),
    ("exam_passed", "exam_entered", "A Hand Goes Up", "\"One hand is enough. I had one.\" - Asta. Pass the exam.", "minecraft:white_banner", ev("exam.passed"), "goal", 75),
    ("exam_nine", "exam_last", "Nine Hands", "\"I will choose the road that leads to the top.\" - Yuno. Make all nine captains raise a hand.", "minecraft:nether_star", ev("exam.hands", 1, "9"), "challenge", 150),
    ("squad_gift", "exam_passed", "The Robe Fits", "\"Wear it out. That is what it is for.\" - Yami. Use the gift of your squad for the first time.", "minecraft:iron_chestplate", ev("exam.gift"), "task", 15),
    ("exam_last", "squad_gift", "Still Standing", "\"Good. Now surpass that.\" - Yami. Pass by the last question.", "minecraft:black_banner", ev("exam.last"), "challenge", 100),
    ("exam_empty_road", "exam_nine", "Not Even a Sprout", "\"No mana? Great! Then nobody sees you coming!\" - Asta. Take the empty road.", "minecraft:clay_ball", ev("exam.empty_road"), "challenge", 50),
]:
    add(ar + _p, ar + _from, _title, _desc, _icon, _crit_, frame=_frame, xp=_xp, hidden=_p == "exam_empty_road")

import adv_layout  # noqa: E402  4.101.0: split the one tall tree over themed tabs (ADV_LAYOUT=classic keeps the old single tree)
import spec_blackcat  # noqa: E402  Black Cat lane: the Reincarnated as a Sword tab
spec_blackcat.build(S)

adv_layout.apply(S)

# 7.91.0: one contract per story character (npcquest.NpcContracts); the files are written by contracts.py
import contracts as _contracts
for _cid, _title, _quote, _task in _contracts.table():
    add("arc/contract_" + _cid, "arc/met_" + _cid, _title, "\"%s\"" % _quote, "minecraft:writable_book", ev("npcquest.done", 1, _cid), frame="goal", xp=30)

#!/usr/bin/env python3
"""7.11.0: writes the landmark advancements (idempotent; touches ONLY its own files under advancement/bcsync and advancement/landmarks, plus its own lang keys).
Never run gen_advancements.py in full: it deletes hand-made files. Run from the repo root: python3 tools/quests/add_landmarks.py"""
import json, os
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
ADV = os.path.join(ROOT, "src/main/resources/data/anime_multiverse/advancement")
LANG = os.path.join(ROOT, "src/main/resources/assets/anime_multiverse/lang/en_us.json")

# Black Clover: a grimoire of this magic is received -> "Synchronized: <character>" (the character who is known for the magic; quotes are original lines in their spirit)
BC = [
 ("wind", "Yuno", "Wind", "\"The wind remembers every promise.\""),
 ("star", "Yuno", "Star", "\"Stars do not ask permission to shine.\""),
 ("anti_magic", "Asta", "Anti-Magic", "\"No magic? Then I will use everything else!\""),
 ("water", "Noelle", "Water", "\"I will not hide behind my name any more.\""),
 ("mirror", "Gauche", "Mirror", "\"Everything I show you is for my sister.\""),
 ("time", "Julius", "Time", "\"Time is only a very long afternoon.\""),
 ("dark", "Yami", "Dark", "\"Do not die before you have said what you came to say.\""),
 ("shadow", "Nacht", "Shadow", "\"The shadow sees all, so you do not have to.\""),
 ("lightning", "Luck", "Lightning", "\"Fight like you are enjoying it!\""),
 ("briar", "Charlotte", "Briar", "\"Thorns guard what is worth guarding.\""),
 ("plant", "Mimosa", "Plant", "\"I will heal you. Please keep standing.\""),
]
# DanMachi: the four gods are Unique skills -> a Falna advancement each
GODS = [
 ("hestia", "Hestia", "\"Come home safe. That is the only rule.\""),
 ("freya", "Freya", "\"Beauty is also a kind of power.\""),
 ("hephaestus", "Hephaestus", "\"Bring me something worth forging.\""),
 ("loki", "Loki", "\"Tell the truth, or at least make it funny.\""),
]
UNIQUE = ["summoner","argonaut","hell_walker","unbreakable_will","book_maker","shinso_system","unlimited_gacha","adaptability","sharingan","silver_tongue","creator_of_avatars",
          "hestia","freya","hephaestus","loki","sword_saint","berserk_axe","great_mage","saint","spirit_caller","eagle_bow","golem_pilot","curse_spirit_user","song_princess","fish_world_king"]
ULTIMATE = ["lord_of_summons","heros_argonaut","hell_conqueror","immortal_will","adolla_burst","all_fiction","unlimited_gacha_ultimate","the_almighty","the_visionary","nen","gate_of_babylon","ki","system_lady",
            "lord_of_gluttonous_greed","lord_of_slothful_weight","lord_of_green_eyed_envy","lord_of_empty_vanity","lord_of_the_twin_rings","seifort_holy_judgement","forge_lord","kamui","mephisto",
            "sandalphon","israfil","jibril","solomon","hercules","heavenly_rider_emperor","annihilation_emperor","magic_emperor","holy_emperor","spirit_master","bow_emperor","magic_rock_emperor","onmyoji","song_emperor","beast_god_fist"]

def adv(parent, icon, frame, tkey, dkey, criteria, xp):
    return {"parent": "anime_multiverse:" + parent,
            "display": {"icon": {"id": icon}, "title": {"translate": tkey}, "description": {"translate": dkey}, "frame": frame, "show_toast": True, "announce_to_chat": frame != "task", "hidden": False},
            "criteria": {n: {"trigger": "anime_multiverse:event", "conditions": {"key": "skill.acquired", "arg": a}} for n, a in criteria},
            "requirements": [[n for n, _ in criteria]], "rewards": {"experience": xp}}

def write(rel, d):
    p = os.path.join(ADV, rel + ".json"); os.makedirs(os.path.dirname(p), exist_ok=True)
    open(p, "w", encoding="utf-8").write(json.dumps(d, indent=2, ensure_ascii=False) + "\n")

lang = {}
def text(rel, title, desc):
    base = "advancement.anime_multiverse." + rel.replace("/", ".")
    lang[base + ".title"] = title; lang[base + ".desc"] = desc
    return base + ".title", base + ".desc"

for magic, who, nm, quote in BC:
    rel = "bcsync/" + magic
    t, d = text(rel, f"Synchronized: {who}", quote)
    write(rel, adv("tab/story", "minecraft:enchanted_book", "goal", t, d, [("grimoire_" + magic, "grimoire_" + magic)], 25))
for sid, nm, quote in GODS:
    rel = "landmarks/falna_" + sid
    t, d = text(rel, f"Falna of {nm}", quote)
    write(rel, adv("tab/sagas_more", "minecraft:lapis_lazuli", "goal", t, d, [(sid, sid)], 25))
t, d = text("landmarks/first_unique", "Unique", "\"There is only one of this in the whole world, and it is yours.\"")
write("landmarks/first_unique", adv("tab/skills", "minecraft:amethyst_shard", "goal", t, d, [(s, s) for s in UNIQUE], 50))
t, d = text("landmarks/first_ultimate", "Ultimate", "\"Beyond Unique there is one more door, and you just walked through it.\"")
write("landmarks/first_ultimate", adv("tab/skills", "minecraft:nether_star", "challenge", t, d, [(s, s) for s in ULTIMATE], 100))

# lang: append only the keys that are missing, at the end of the file
s = open(LANG, encoding="utf-8").read(); cur = json.loads(s)
new = {k: v for k, v in lang.items() if k not in cur}
if new:
    body = s.rstrip(); assert body.endswith("}"); body = body[:-1].rstrip()
    body += "".join(",\n  " + json.dumps(k, ensure_ascii=False) + ": " + json.dumps(v, ensure_ascii=False) for k, v in new.items())
    open(LANG, "w", encoding="utf-8").write(body + "\n}\n"); json.loads(open(LANG, encoding="utf-8").read())
print(len(BC) + len(GODS) + 2, "advancements,", len(new), "new lang keys")

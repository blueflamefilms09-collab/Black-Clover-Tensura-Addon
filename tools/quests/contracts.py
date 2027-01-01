"""One advancement per contract (arc/contract_<character>) and its words, from the table in NpcContracts.java. python3 -B tools/quests/contracts.py"""
import json, os, re
R = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
ADV = R + "/src/main/resources/data/anime_multiverse/advancement/arc/"

def table():
    src = open(R + "/src/main/java/com/newuniverse/nusmp/npcquest/NpcContracts.java").read()
    return re.findall(r'\n        c\("(\w+)", "([^"]*)", "([^"]*)", "([^"]*)"', src)

if __name__ == "__main__":
    lang = {}
    for cid, title, quote, task in table():
        key = "advancement.anime_multiverse.arc.contract_%s." % cid
        lang[key + "title"] = title
        lang[key + "desc"] = '"%s"' % quote
        a = {"parent": "anime_multiverse:arc/met_" + cid,
             "display": {"icon": {"id": "minecraft:writable_book"}, "title": {"translate": key + "title"}, "description": {"translate": key + "desc"},
                         "frame": "goal", "show_toast": True, "announce_to_chat": False, "hidden": False},
             "criteria": {"e": {"trigger": "anime_multiverse:event", "conditions": {"key": "npcquest.done", "arg": cid}}},
             "requirements": [["e"]], "rewards": {"experience": 30}}
        json.dump(a, open(ADV + "contract_%s.json" % cid, "w"), indent=2)
    json.dump(lang, open(R + "/tools/lang/npc_contracts.json", "w"), indent=2)
    print(len(lang) // 2, "contracts")

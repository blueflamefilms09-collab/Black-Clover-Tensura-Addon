import json, sys, os
sys.path.insert(0, os.path.dirname(__file__))
from skill_quotes import Q
P = os.path.join(os.path.dirname(__file__), "..", "..", "src/main/resources/assets/anime_multiverse/lang/en_us.json")
L = json.load(open(P, encoding="utf-8"))
n = 0
for i, (title, quote, who) in Q.items():
    kt, kd = "advancement.anime_multiverse.skills.learn_%s.title" % i, "advancement.anime_multiverse.skills.learn_%s.desc" % i
    if kt not in L:
        print("missing", i); continue
    nm = L.get("anime_multiverse.skill." + i) or i.replace("_", " ").title()
    L[kt] = title
    L[kd] = '"%s"%s Acquire %s.' % (quote, " - " + who + "." if who else "", nm)
    n += 1
json.dump(L, open(P, "w", encoding="utf-8"), ensure_ascii=False, indent=2); open(P, "a").write("\n")
print("updated", n)

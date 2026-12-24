"""Writes only the Black Cat lane's advancement files, lang keys (gen_advancements.py is never run in full from this lane)."""
import json, os, sys

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..")
sys.path.insert(0, os.path.join(ROOT, "tools", "quests"))
import gen_advancements as G  # noqa: E402

mine = [a for a in G.spec_adv.S.advs if a.path.startswith("sword/") or a.path == "tab/sword"]
assert not [e for e in G.validate(G.spec_adv.S) if e.startswith(("sword/", "tab/sword"))]
for a in mine:
    p = os.path.join(G.OUT, *a.path.split("/")) + ".json"
    os.makedirs(os.path.dirname(p), exist_ok=True)
    open(p, "w", newline="\n").write(G.render(a))
keys = {}
for a in mine:
    keys[a.lang_base + ".title"], keys[a.lang_base + ".desc"] = a.title, a.desc
for p in (G.LANG_OUT, os.path.join(G.L.RES, "assets", "anime_multiverse", "lang", "en_us.json")):
    old = json.load(open(p, encoding="utf-8"))
    new = {k: v for k, v in keys.items() if k not in old}
    if new:     # appended, so the rest of the shared file is untouched
        s = open(p, encoding="utf-8").read().rstrip()[:-1].rstrip()
        add = json.dumps(new, indent=2, ensure_ascii=p == G.LANG_OUT)[1:-2]
        open(p, "w", encoding="utf-8", newline="\n").write(s + "," + add + "\n}\n")
print(len(mine), "advancements")

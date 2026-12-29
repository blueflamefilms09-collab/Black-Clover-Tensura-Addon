"""Do REPORT.md, all_weapons.csv, audit.json and the contact sheets say the same? Run with render.py's python: python -B check.py"""
import csv, os, re
import sheets as S
D, OUT = S.D, os.path.join(S.R.HERE, ".."); F = {r["mesh"]: r["flags"] for r in csv.DictReader(open(os.path.join(OUT, "all_weapons.csv")))}; T = open(os.path.join(OUT, "REPORT.md")).read()
assert set(F) == set(D), set(F) ^ set(D)
for g, title, n, body in re.findall(r"### ([A-O])\. ([^\n]*): (\d+)\n(.*?)(?=\n### |\n\*\*|\n## )", T, re.S):
    ids = []
    for i, steps in re.findall(r"^\| ([a-z]\w+)( \(3 draw steps\))? \|", body, re.M): ids += [i + "_pull%d" % k for k in (1, 2, 3)] if steps else [i]
    assert sorted(ids) == sorted(i for i in F if g in F[i]) and len(ids) == int(n), (g, n, len(ids), set(ids) ^ {i for i in F if g in F[i]})
light = sum(f != "ok" and set(f) <= set("KL") for f in F.values()); ok = sum(f == "ok" for f in F.values())
for t in ("- %d weapon models" % len(F), "- %d of them have" % (len(F) - ok - light), "%d more are only" % light, "The other %d look" % ok): assert t in T, t
shown = {i for v in S.S.values() for i, _ in v}
missing = [i for i, f in F.items() if f != "ok" and i not in shown and not (f == "E" and any(i[:-1] + k in shown for k in "123"))]
assert not missing, missing
assert all(os.path.exists(os.path.join(S.OUT, n + ".png")) for n in S.S); print("ok:", len(F), "models,", len(S.S), "sheets")

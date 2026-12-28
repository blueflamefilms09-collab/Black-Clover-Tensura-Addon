"""Puts finished weapons of weapons_all.py into the mod: python port_weapons.py <weapon dir> <id> [id ...]
The mesh and skins a weapon had before move to classic_relic of the Classic Looks add-on (src/classic, shown under vassalForms.classicKatanas); a copy that is already there is the original and stays."""
import os, shutil, sys
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), *[".."] * 3, "src", "main", "resources", "assets", "anime_multiverse")
C = A.replace(os.path.join("src", "main"), os.path.join("src", "classic"))
src, ids = sys.argv[1], sys.argv[2:]
for i in ids:
    n = "djinn_weapon_" + i; files = [("weapon_meshes", n + ".txt"), ("textures/entity/weapon", n + ".png"), ("textures/entity/weapon", n + "_glow.png")]
    assert all(os.path.exists(os.path.join(src, f)) for _, f in files), i
    keep = os.path.exists(os.path.join(C, "weapon_meshes", "classic_relic", n + ".txt"))
    for d, f in files:
        now, old = os.path.join(A, d, f), os.path.join(C, d, "classic_relic", f)
        if keep: assert os.path.exists(old), old
        else: shutil.move(now, old)
        shutil.copyfile(os.path.join(src, f), now)
    print(i, "its original was kept before" if keep else "old look moved to classic_relic")
if "marchosias" in ids:                                                          # the gauntlet is worn: it follows the forearm instead of standing out of the fist
    p = os.path.join(A, "models", "item", "djinn_weapon_marchosias.json"); t = open(p).read(); d = __import__("json").loads(t)["display"]
    if d["thirdperson_righthand"]["rotation"][2] == 55:
        assert t.count("-55") == 1 and __import__("re").sub("-55", "", t).count("55") == 1
        open(p, "w").write(t.replace("-55", "@").replace("55", "135").replace("@", "-135"))
from weapon_eyes import CUSTOM, fit                                              # the custom Djinns' hold in the own view (needs bpy: run with Blender's python); the anime ones keep theirs
import json
for i in ids:
    if i not in CUSTOM: continue
    p, w = os.path.join(A, "models", "item", f"djinn_weapon_{i}.json"), os.path.join(A, "weapon_meshes", f"djinn_weapon_{i}.txt"); m = json.load(open(p)); head, (rx, ry, rz), k, y, _, _ = fit(w, i)
    for side, r in (("right", (rx, ry, rz)), ("left", (rx, ry + 180, -rz))):       # the left hand mirrors it: the blade is alike on both flat sides
        m["display"][f"firstperson_{side}hand"] = {"rotation": list(r), "translation": [1.13, 3.2, 1.13], "scale": [round(k, 3)] * 3}
    m["nusmp_djinn_weapon"]["first_person_scale"] = round(k, 3); json.dump(m, open(p, "w"), indent=2); open(p, "a").write("\n")
    t = open(w).read().split("\n"); n = next(j for j, ln in enumerate(t) if ln.startswith("gripxyz")); t.insert(n + 1, "fpgrip %g %g %g" % (head["gripxyz"][0], round(y, 2), head["gripxyz"][2])); open(w, "w").write("\n".join(t))

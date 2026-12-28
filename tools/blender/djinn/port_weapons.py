"""Puts finished weapons of weapons_all.py into the mod: python port_weapons.py <weapon dir> <id> [id ...]
The mesh and skins a weapon had before move to classic_relic of the Classic Looks add-on (src/classic, shown under vassalForms.classicKatanas); a copy that is already there is the original and stays.
--hold <id> ... only writes the hold in the own view, from the models in the mod. Needs bpy: run with Blender's python."""
import os, shutil, sys
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), *[".."] * 3, "src", "main", "resources", "assets", "anime_multiverse")
C = A.replace(os.path.join("src", "main"), os.path.join("src", "classic"))
sys.path.insert(1, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "weapon_grip"))


def fpgrip(path, x, y, z):
    t = open(path).read().split("\n"); t = [ln for ln in t if not ln.startswith("fpgrip")]; n = max(j for j, ln in enumerate(t[:12]) if ln.startswith(("place", "gripxyz")))
    t.insert(n + 1, "fpgrip %g %g %g" % (x, round(y, 2), z)); open(path, "w").write("\n".join(t))


def hold(i):
    """The hold in the own view: the whole weapon on the screen, the fist round the grip (weapon_eyes.py). Light, dark and the old looks of both, which share the item json."""
    import json
    import grip_lib as gl, grip_table
    from weapon_eyes import LIFT, OLD_TOP, fit, top
    n = "djinn_weapon_" + i; head, (rx, ry, rz), k, y, _, _ = fit(os.path.join(A, "weapon_meshes", n + ".txt"), i); cls = grip_table.djinn_classes()[n]
    for m in (n, n + "_dark"):
        p = os.path.join(A, "models", "item", m + ".json"); js = json.load(open(p))
        for side, r in (("right", (rx, ry, rz)), ("left", (rx, ry + 180, -rz))):   # the left hand mirrors it: the blade is alike on both flat sides
            js["display"][f"firstperson_{side}hand"] = {"rotation": list(r), "translation": [1.13, 3.2, 1.13], "scale": [round(k, 3)] * 3}
        js["nusmp_djinn_weapon"]["first_person_scale"] = round(k, 3)
        with open(p, "w") as o: json.dump(js, o, indent=2); o.write("\n")
        fpgrip(os.path.join(A, "weapon_meshes", m + ".txt"), head["gripxyz"][0], y, head["gripxyz"][2])
    for old in ("classic_relic/" + n, f"classic_relic/{n}_dark", f"up/{n}_dark"):  # the old look: the same fist's height above its own grip, or lower in the hand where its head would leave the screen
        p = os.path.join(C, "weapon_meshes", old + ".txt")
        if not os.path.exists(p): continue
        place, directive, xyz, quads = gl.load_mesh(p); g = gl.grip_point(quads, cls, gl.classes()["classes"][cls]["grip"], directive=directive, explicit=xyz); y = g[1] - LIFT / (k * place[3])
        while top(p, (rx, ry, rz), k, (g[0], y, g[2])) > OLD_TOP: y += .5
        fpgrip(p, round(g[0], 3), y, round(g[2], 3))


if sys.argv[1] == "--hold":
    for i in sys.argv[2:]: hold(i)
    sys.exit()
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
for i in ids: hold(i)

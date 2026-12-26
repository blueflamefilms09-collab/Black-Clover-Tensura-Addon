"""Puts the seven Blender relics (tools/blender/relic_redo.py) and the two Elsdocias with the right clover (clover_fix.py) into the mod.
python -B port_blender.py <dir with the made models>      the looks of before are in weapon_meshes/classic_relic (vassalForms.classicKatanas)"""
import json, os, shutil, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../blender")); sys.dont_write_bytecode = True
import ast
from PIL import Image
from arms import V
MESH, SKIN = os.path.join(V.A, "weapon_meshes"), os.path.join(V.A, "textures/entity/weapon")
SRC = open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "../blender/relic_redo.py")).read(); SIZE = ast.literal_eval(SRC[SRC.index("SIZE = {") + 7:SRC.index("\n\n\ndef place")])
FP = {"wisp_lantern": (0, 6, 0), "viola_of_moonlit_spirits": (0, 6, 0), "zogratis_hourglass": (0, -14, 0)}      # held here in first person: they would hang below the screen
FAN = .52                                                          # first person: the open fan is wide, at .8 it ran off the screen
RUN = "sand 10 0.6 1.24 240 24"                                          # 12 seconds of sand, then 1.2 seconds to turn over


def layers(lines):
    """The hourglass: every slice of sand and the stream become a layer of their own (3 and up); their light is drawn by the same pass, so the light copies go."""
    q = [l for l in lines if l[:2] == "qn"]; name = [""] * len(q)
    for l in lines:
        if l.startswith("# part "): _, _, n, f, c = l.split(); name[int(f):int(f) + int(c)] = [n] * int(c)
    out = []
    for n, l in zip(name, q):
        if n.startswith("sand") or n == "stream":
            if l[3] == "2": continue
            l = "qn %d %s" % (3 + (20 if n == "stream" else int(n[5:]) + 10 * (n[4] == "B")), l[5:])
        out.append(l)
    head = [l for l in lines if l and l[:2] != "qn" and not l.startswith("#")]; return [lines[0]] + head + [RUN] + out + [""]


def keep(i):
    for a, b in ((os.path.join(MESH, i + ".txt"), os.path.join(MESH, "classic_relic", i + ".txt")), *((os.path.join(SKIN, i + s + ".png"), os.path.join(SKIN, "classic_relic", i + s + ".png")) for s in ("", "_glow"))):
        if not os.path.exists(b): shutil.copy(a, b)


def main(src):
    for i, (L, _, rot) in SIZE.items():
        keep(i); t = open(os.path.join(src, i + ".txt")).read().split("\n"); t = layers(t) if i == "zogratis_hourglass" else [l for l in t if not l.startswith("# part")]
        n = next(k for k, l in enumerate(t) if l.startswith("place")); v = t[n].split(); v[2] = "%.5f" % (.5 - (L or .62) / 2); v[4] = "%.6f" % (float(v[4]) / (.72 if i == "vassal_book" else 1)); t[n] = " ".join(v)
        if i in FP: t.insert(n + 1, "fpgrip %g %g %g" % FP[i])
        open(os.path.join(MESH, i + ".txt"), "w", newline="\n").write("\n".join(t))
        for s in ("", "_glow"): Image.open(os.path.join(src, i + s + ".png")).save(os.path.join(SKIN, i + s + ".png"), optimize=True)
        p = os.path.join(V.A, "models/item", i + ".json"); raw = open(p).read(); d = json.loads(raw); D = d["display"]
        if i == "vassal_book": D["thirdperson_righthand"]["rotation"] = [60, 0, 0]; open(p, "w", newline="\n").write(json.dumps(d, indent=2) + "\n"); continue      # its other forms share this pose and keep their size (hold_audit.py)
        if L:
            for side in ("righthand", "lefthand"):                               # vanilla mirrors the left entry itself
                D["thirdperson_" + side] = dict(rotation=list(rot), translation=[0, 0, 0], scale=[1, 1, 1]); D["firstperson_" + side] = dict(rotation=[0, -20, 0], translation=[1.13, 3.2, 1.13], scale=[FAN if i == "vassal_fan" else .8] * 3)
        else: D["firstperson_righthand"] = dict(rotation=[0, -90, 75], translation=[0, 3, 0], scale=[.9, .9, .9]); D["firstperson_lefthand"] = dict(rotation=[0, -90, 75], translation=[0, 3, 0], scale=[.9, .9, .9])
        D["ground"] = dict(rotation=[0, 0, 0], translation=[0, 3, 0], scale=[.6, .6, .6]); D["fixed"] = dict(rotation=[0, 180, 0], translation=[0, 0, 0], scale=[1, 1, 1])
        open(p, "w", newline="\n").write(json.dumps(d, indent=2 if "\n  " in raw else None) + "\n" * raw.endswith("\n")); print(i, sum(l[:2] == "qn" for l in t), "quads")
    import clover_fix
    for i in ("elsdocia", "elsdocia_legacy"): keep(i)
    clover_fix.main(MESH, SKIN)


if __name__ == "__main__": main(sys.argv[1])

"""The Starsplitter of maces.py (owner's yes, 2026-12-27) on its animated Genesis mesh: the plain mesh port_all.py wrote replaces the body, the meteors, star map, gravity ring, sparks and
chain stay and grow with the head. Run after port_all.py; safe to run again. Repo root: python -B tools/weaponkit/motion_star.py"""
from motion import *
import numpy as np

I = "starsplitter_hammer"; OH = 512                                      # the kept pieces' own texture is the top 512 rows of the skin
if __name__ == "__main__":
    vu, d = os.path.join(R, "weapon_meshes_vu", I), json.load(open(os.path.join(R, "visual_upgrade", I + ".json")))
    lines, plain = open(vu + ".txt").read().splitlines(), open(os.path.join(R, "weapon_meshes", I + ".txt")).read().splitlines()
    new, old = quads(plain), quads(lines); skin = os.path.join(R, "textures/entity/weapon_vu", I); tex = os.path.join(R, "textures/entity/weapon", I)
    img, glow = (Image.open(tex + e + ".png").convert("RGBA") for e in ("", "_glow")); W = Image.open(skin + ".png").width; H = OH + img.height
    assert Image.open(skin + ".png").height == H
    head = lambda qs: np.array([v[:3] for q in qs for v in q[3] if abs(v[0]) > 25 and q[1] in (0, 2) and q[2] == "-"])
    a, b = head(old), head(new); mid = lambda p: (p[:, 1].min() + p[:, 1].max()) / 2; cy0, cy1 = d["groups"]["meteors"]["pivot"][1], mid(b); s = b[:, 0].max() / a[:, 0].max()
    foot = min(v[1] for q in new for v in q[3])
    foot0 = max(v[1] for q in old if q[2] == "chain" for v in q[3])
    def move(q):
        if q[2] == "chain": return [[v[0], v[1] - foot0 + foot + 6] + v[2:] for v in q[3]]
        return [[v[0] * s, cy1 + (v[1] - cy0) * s, v[2] * s] + v[3:] for v in q[3]]
    groups = {}
    for q in old:
        if q[2] != "-" or q[1] == 1: groups.setdefault(q[2], []).append(line(q[1], move(q), q[4], q[5]))
    hd = []
    for l in lines:
        t = l.split()
        if l.startswith(("q", "g ", "fpgrip")): continue
        if t[0] == "fl": t[1] = "%.3f" % (float(t[1]) * s); t[2] = "%.3f" % cy1; l = " ".join(t)
        hd.append(l)
    hd += [l for l in plain if l.startswith("fpgrip")]
    out = hd + ["g -"] + body_of(new, img, (W, H)) + groups.pop("-", []) + [x for g, v in groups.items() for x in ["g " + g] + v]
    open(vu + ".txt", "w").write("\n".join(out) + "\n")
    size = lambda q: float(np.linalg.norm(np.cross(np.subtract(q[3][2][:3], q[3][0][:3]), np.subtract(q[3][3][:3], q[3][1][:3]))))
    body = [q for q in new if q[1] == 0]; n = int(.14 * sum(x.startswith("qn 0 ") for x in out))
    welds = lambda qs: len({tuple(np.round(v[:3], 3)) for q in qs for v in q})
    cap = .145 * welds([[[float(x) for x in l.split()[2 + k * 8:5 + k * 8]] for k in range(4)] for l in out if l.startswith("qn 0 ")])
    big = sorted(body, key=size)[-n:]
    while welds([q[3] for q in big]) > cap: big.pop(0)
    far = sorted(big + [q for q in new if q[1] == 2], key=lambda q: q[0])                                # far away: the biggest faces and the shining stars (VuAssetsTest: at most 15% of the quads and corners)
    open(vu + "_lod.txt", "w").write("\n".join([l for l in hd if not l.startswith("lod ")] + ["g -"] + body_of(far, img, (W, H))) + "\n")
    for e, im in (("", img), ("_glow", glow), ("_veins", Image.new("RGBA", img.size))):
        o = Image.open(skin + e + ".png").convert("RGBA"); c = Image.new("RGBA", (W, H)); c.paste(o.crop((0, 0, W, OH)), (0, 0)); c.paste(im, (0, OH)); c.save(skin + e + ".png", optimize=True)
    for k, g in d["groups"].items():
        g["pivot"][1] = round(foot + 6, 3) if k == "chain" else round(cy1, 3)
    open(os.path.join(R, "visual_upgrade", I + ".json"), "w").write(json.dumps(d, indent=1) + "\n")
    print("scale %.3f" % s, "head", round(cy1, 1), "foot", round(foot, 1), "body", len(new), "lod", len(far), "of", n)

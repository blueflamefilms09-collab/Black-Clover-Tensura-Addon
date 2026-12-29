"""Elsdocia (new and legacy) keeps its model; only the clover on the gold collar is made again after the film: three round leaves toward the blade, a wide foot toward the guard.
python -B clover_fix.py <mesh dir> <skin dir>     reads the mod's files, writes the corrected ones there (a second run changes nothing: a fixed file is marked)"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.dont_write_bytecode = True
import numpy as np
from PIL import Image
from arms import V
MARK = "# clover_fix"


def shape(cy, r, g=0.0):
    """Convex pieces (lists of points, counter-clockwise): the three leaves and the foot; g grows them for the rim."""
    q = [[(a + (.47 * r + g) * math.cos(k * math.pi / 8), cy + b + (.47 * r + g) * math.sin(k * math.pi / 8)) for k in range(16)] for a, b in ((-.55 * r, 0), (.55 * r, 0), (0, .66 * r))]
    k = .36 * r; q.append([(-k, cy - .2 * r), (k, cy - .2 * r), (k, cy + .4 * r), (-k, cy + .4 * r)])
    return q + [[(-.46 * r - g, cy - 1.25 * r - g), (.46 * r + g, cy - 1.25 * r - g), (.13 * r + g, cy), (-.13 * r - g, cy)]]


def quads(cy, r, z, uv_in, uv_rim, rim=.6, deep=.3):
    out = []
    def put(P, n, uv): out.append("qn 0 " + " ".join("%.3f %.3f %.3f %.3f %.3f %.4f %.4f %.4f" % (*p, *uv, *n) for p in P))
    for s in (1, -1):
        for j, (g, h, uv) in enumerate(((rim, .22, uv_rim), (0, .4, uv_in))):
            for i, pc in enumerate(shape(cy, r, g)):
                hz = z + h + i * .012; pc = pc if s > 0 else pc[::-1]; n = len(pc); at = lambda k, zz: (*pc[k % n], s * zz)
                for k in range(1, n - 1, 2): put([at(0, hz), at(k, hz), at(k + 1, hz), at(min(k + 2, n - 1), hz)], (0, 0, s), uv)
                for k in range(n):
                    a, b = pc[k], pc[(k + 1) % n]; m = np.array(((b[1] - a[1]) * s, -(b[0] - a[0]) * s, 0)); m /= max(1e-6, np.linalg.norm(m)); put([at(k, z - deep), at(k + 1, z - deep), at(k + 1, hz), at(k, hz)], m, uv)
    return out


def main(mesh, skin):
    for i in ("elsdocia", "elsdocia_legacy"):
        src = open(os.path.join(V.A, "weapon_meshes", i + ".txt")).read().split("\n"); im = Image.open(os.path.join(V.A, "textures/entity/weapon", i + ".png")).convert("RGBA"); W = im.width; px = im.load()
        if any(l.startswith(MARK) for l in src): print(i, "already fixed"); continue
        P = {n: np.array([[float(v) for v in (l.split()[2 + k * (8 if l[1] == "n" else 5):][:5])] for k in range(4)]) for n, l in enumerate(src) if l[:2] in ("q ", "qn")}
        col = lambda uv: px[min(W - 1, int(uv[0] / 128 * W)), min(W - 1, int(uv[1] / 128 * W))]
        if i == "elsdocia":
            box = lambda Q: (abs(Q[:, 0]) < 6.4).all() and (Q[:, 1] > 36.2).all() and (Q[:, 1] < 48.2).all()
            face = np.median([abs(Q[:, 2]).max() for Q in P.values() if Q[:, 1].min() < 38 and Q[:, 1].max() > 46 and np.ptp(Q[:, 0]) > 1]); drop = {n for n, Q in P.items() if box(Q)}
            print(i, "old clover quads", len(drop), "collar face", face); cy, r, z, deep = 45.5, 6.4, float(face), .3
            uvs = [Q[:, 3:].mean(0) for n, Q in P.items() if n in drop]; dark = min(uvs, key=lambda u: sum(col(u)[:3])); rim = max(uvs, key=lambda u: sum(col(u)[:3]) - 3 * col(u)[2])
        else:
            drop = set(); front = [Q for Q in P.values() if Q[:, 1].max() > 8 and Q[:, 1].min() < 26 and np.ptp(Q[:, 0]) > 2 and np.ptp(Q[:, 1]) > 2]
            z = max(abs(Q[:, 2]).max() for Q in front)
            for Q in front:                                                      # the dark blob is painted over with the gold beside and below it
                u0, v0 = Q[:, 3:].min(0) / 128 * W; u1, v1 = Q[:, 3:].max(0) / 128 * W; box_ = [(x, y) for y in range(int(v0), int(math.ceil(v1))) for x in range(int(u0), int(math.ceil(u1)))]
                ok = [px[p] for p in box_ if px[p][0] > 90 and px[p][0] > px[p][2] * 1.8]; ok = sorted(ok, key=lambda c: sum(c[:3]))[len(ok) * 2 // 5:len(ok) * 3 // 5 + 1]
                for n, p in enumerate(box_):
                    if ok and px[p][0] < 85 and px[p][2] < 100 and px[p][3]: px[p] = ok[(p[0] * 7 + p[1] * 131) % len(ok)]
            px[0, 0], px[1, 0] = (14, 10, 30, 255), (236, 186, 84, 255); dark, rim = (.5 / W * 128, .5 / W * 128), (1.5 / W * 128, .5 / W * 128); cy, r, deep = 14.5, 6, 2
            print(i, "face", z)
        new = quads(cy, r, z, dark, rim, deep=deep); out = [l for n, l in enumerate(src) if n not in drop and not l.startswith("# part")]; while_ = [n for n, l in enumerate(out) if l[:1] == "q"][-1]
        out[while_ + 1:while_ + 1] = new; out.insert(1, MARK + ": three-leaf clover on the collar")
        open(os.path.join(mesh, i + ".txt"), "w", newline="\n").write("\n".join(out)); im.save(os.path.join(skin, i + ".png"), optimize=True); print(i, "+", len(new), "quads")


if __name__ == "__main__": main(*sys.argv[1:3])

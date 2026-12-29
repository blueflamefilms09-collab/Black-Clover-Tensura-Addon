"""Hunt Leap: the moon Fenrir leaps through, in eleven pieces that fit together: pale crust with craters, bluer rock where they break. Modelled in Blender: unwraps onto the sheet of the kit, bakes the shade of the
joints, saves fenrirb_kit_fix4.blend beside this file and writes FenrirBModels4.java.
  <python with bpy> fenrirb_fix4.py <FenrirBModels4.java to write> <magic_kit_fenrirb.png, only read>
The moon has radius 1 and its middle at the origin; every piece MOON0..10 has its own origin at AT[i] (written into the file), so that it can turn about itself."""
import itertools, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, HERE)
FIX2 = open(os.path.join(HERE, "fenrirb_fix2.py"), encoding="utf8").read().replace("paint(sys.argv[2])\n", "\n"); exec(FIX2[FIX2.index("import fenrirb_paint_kit"):FIX2.index("# ------------------------------------------------------------------ the head in one skin")])
R = np.random.RandomState(44); N = 11; P = np.array([unit(R.normal(size=3)) for _ in range(N)])
for _ in range(9):                                                                   # spread them out, but not evenly: broken things are not alike
    P = np.array([unit(p + .10 * sum((p - q) / (1e-3 + ((p - q) @ (p - q)) ** 1.5) for q in P if q is not p)) for p in P])
corners = [[] for _ in P]
for a, b, c in itertools.combinations(range(N), 3):
    n = unit(np.cross(P[b] - P[a], P[c] - P[a]))
    for v in (n, -n):
        if (P @ v).max() <= P[a] @ v + 1e-6: [corners[i].append(v) for i in (a, b, c)]
CENTRE = []
for i, p in enumerate(P):
    u = unit(np.cross(p, (.3, .8, .5))); w = np.cross(p, u); C = sorted(corners[i], key=lambda v: math.atan2(v @ w, v @ u)); n = len(C); o = p * .66; CENTRE.append(o)
    mids = [unit(C[j] + C[(j + 1) % n]) for j in range(n)]; shrink = lambda v, k: p * (v @ p) + (v - p * (v @ p)) * k            # a crack between the pieces
    out = [shrink(v, .965) for v in C] + [shrink(v, .965) for v in mids]; inn = [v * (.46 + .12 * R.rand()) for v in C]
    before = len(Q); hull([x - o for x in out + inn + [p * 1.0]], "stone", W * 1.0, k=20)
    for q in range(before, len(Q)):                                                  # crust outside, broken light inside
        f, uv, col, pt, kind = Q[q]; nn = np.cross(f[2] - f[0], f[3] - f[1]); nn = unit(nn); crust = nn @ p > .72 and (sum(f) / 4 + o) @ p > .75
        t = skin(f, nn, "snow", 16); shade = (1.05 - .30 * (R.rand() < .28) - .10 * R.rand()) if crust else 1.15; Q[q] = (f, [tuple(map(float, x)) for x in t], [V(.93, .96, 1.04) * shade] * 4 if crust else [V(.50, .62, .92) * shade] * 4, pt, kind)
    for z_ in range((1, 2, 0, 3)[i % 4]):                                                # craters: a dark bowl in a pale rim
        d = unit(p + .42 * (R.rand() - .5) * 2 * u + .42 * (R.rand() - .5) * 2 * w); r = (.20, .10, .06)[z_] * (.8 + .5 * R.rand()); a = unit(np.cross(d, (.2, .9, .4))); b = np.cross(d, a); h = 1.012; wob = [.78 + .4 * R.rand() for _ in range(6)]
        for rr, hh, cell, col in ((r * 1.25, h, "snow", V(1.06, 1.08, 1.10)), (r, h + .012, "snow", V(.62, .70, .90))):
            ring = [d * hh + (a * math.cos(T * k / 6) + b * math.sin(T * k / 6)) * rr * wob[k] - o for k in range(6)]; [plate([ring[z] for z in ix], cell, col, -o) for ix in ((0, 1, 2, 3), (3, 4, 5, 0))]
    done(f"moon{i}", .5, .7)
tail = SRC[SRC.index(CUTS[1]):].replace("fenrirb_kit.blend", "fenrirb_kit_fix4.blend").replace("The solid things of Fenrir's second ten attacks, modelled", "The moon of Hunt Leap in eleven pieces, modelled").replace("fenrirb_make_kit.py writes", "fenrirb_fix4.py writes").replace("Props#thing} and FenrirBMoves.spirit", "Props#thing} in HuntLeap").replace("FenrirBModels", "FenrirBModels4")
exec(tail); s = open(sys.argv[1], encoding="utf8").read(); k = s.rindex("}")
open(sys.argv[1], "w", encoding="utf8").write(s[:k] + "    static final Props.Model[] MOON = {" + ", ".join(f"MOON{i}" for i in range(N)) + "};\n    /** Where the pieces sit in a moon of radius 1. */\n    static final float[] AT = {" + ", ".join(f"{x:.3f}f" for c in CENTRE for x in c) + "};\n}\n")

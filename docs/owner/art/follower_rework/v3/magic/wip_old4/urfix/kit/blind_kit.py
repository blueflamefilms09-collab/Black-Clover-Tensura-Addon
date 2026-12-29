"""The hunter's hide of huntress_hunters_blind, modelled in Blender: a hut of bent dark poles with a wattle wall, chest high, a slit on three sides, a roof of leaf bundles with crossed poles on its ridge. Replaces HIDE and FOLIAGE and adds THATCH in HuntressModels.java; every other model
in that file stays byte for byte. Helpers: granite_warden/kit/make_kit.py and nightfall_huntress/kit/make_kit.py (read, not changed). The sheet magic_kit_huntress.png is not changed.
  <python with bpy> blind_kit.py <HuntressModels.java to read> <HuntressModels.java to write> <magic_kit_huntress.png> <folder of the two kits> <kit.blend to save>"""
import math, os, re, sys
SRC, DST, PNG_, KITS, BLEND = sys.argv[1:6]; HERE = os.path.join(KITS, "nightfall_huntress/kit"); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
g = open(os.path.join(KITS, "granite_warden/kit/make_kit.py"), encoding="utf8").read(); a, b = g.index("# ================================================================== the lion"), g.index("# ------------------------------------------------------------------ into Blender"); TAIL = g[b:]
exec(g[:a].replace("HERE = os.path.dirname(os.path.abspath(__file__)); ", ""))
h = open(os.path.join(HERE, "make_kit.py"), encoding="utf8").read(); a, b = h.index("from mathutils import Matrix"), h.index("# ================================================================== the moon, radius 1"); exec(h[a:b])
# ------------------------------------------------------------------ the frame. Front = +z. Ridge along x at z -.35, 3.95 high; the front eave at z 2.05, 2.35 high; the back slope runs down to z -2.3, .45 high
RZ, RY, FZ, FY, BZ, BY, HX = -.35, 3.95, 2.10, 2.35, -2.30, .45, 1.72
part = 0; POLE = W * 2.3
for s in (1, -1):
    tub([((s * HX, 0, 1.78), .13), ((s * (HX + .07), 1.2, 1.80), .11), ((s * HX, 2.55, 1.72), .10)], "bark", 5, col=POLE); tub([((s * HX, 0, -1.05), .13), ((s * (HX + .06), 1.6, -1.0), .11), ((s * HX, 3.0, -.95), .09)], "bark", 5, col=POLE)
    tub([((s * 1.86, FY - .10, FZ + .18), .105), ((s * 1.90, 3.3, .72), .10), ((s * 1.84, RY + .75, RZ - .72), .045)], "bark", 5, col=POLE); tub([((s * 1.92, BY - .15, BZ - .10), .12), ((s * 1.96, 2.4, -1.25), .10), ((s * 1.90, RY + .80, RZ + .50), .045)], "bark", 5, col=POLE)      # the crossed poles of the gable, sticking out over the ridge
    tub([((s * 1.88, RY - .06, RZ - .02), .17), ((s * 1.88, RY + .16, RZ - .02), .17)], "rope", 6, col=W * 1.15); tub([((s * HX, 1.02, 1.79), .16), ((s * HX, 1.20, 1.79), .16)], "rope", 6, col=W * 1.15)
tub([((-2.25, RY + .02, RZ), .10), ((2.25, RY + .02, RZ), .10)], "bark", 5, col=POLE); tub([((-2.0, 1.10, 1.82), .085), ((0, 1.06, 1.88), .085), ((2.0, 1.10, 1.82), .085)], "bark", 5, col=POLE); [tub([((s * 1.76, 1.10, 1.98), .085), ((s * 1.82, 1.06, .4), .085), ((s * 1.76, 1.12, -1.25), .085)], "bark", 5, col=POLE) for s in (1, -1)]
# the wattle: thick rods woven in and out of short stakes, dark cloth behind them
def rod(p0, p1, n, out, y, ph, col):
    p0, p1 = V(p0), V(p1); out = V(out); tub([(p0 + (p1 - p0) * i / n + V(0, y + .02 * math.sin(i * 2 + y * 9), 0) + out * (.075 * (1 if (i + ph) % 2 else -1)), .088) for i in range(n + 1)], "wood", 4, col=col)
for i, y in enumerate((.12, .31, .50, .69, .88)):
    rod((-1.70, 0, 1.80), (1.70, 0, 1.80), 5, (0, 0, 1), y, i, V(1.05, .82, 1.35) * (1.0 + .22 * (i % 2))); [rod((s * 1.74, 0, 1.72), (s * 1.74, 0, -1.05), 4, (s, 0, 0), y, i, V(1.05, .82, 1.35) * (1.0 + .22 * (i % 2))) for s in (1, -1)]
for f, w_ in (([V(-1.7, 0, 1.70), V(1.7, 0, 1.70), V(1.7, 1.0, 1.70), V(-1.7, 1.0, 1.70)], (0, 0, 1)), *(([V(s * 1.64, 0, 1.7), V(s * 1.64, 0, -1.9), V(s * 1.64, 1.0, -1.9), V(s * 1.64, 1.0, 1.7)], (s, 0, 0)) for s in (1, -1))): face(f, [spot("coat", *q) for q in ((0, 1), (1, 1), (1, .4), (0, .4))], w_, W * .8, LEAF)
done("hide", .5, .66)
# ------------------------------------------------------------------ the roof: rows of leaf bundles, thick at their lower end, every row lies over the one below; dark cloth in the gables with the gold moons on its hem
part = 0; X_ = np.linspace(-1.98, 1.98, 6)
def slope(p0, p1, n, out):
    """p0, p1 = (y, z) at the eave and at the ridge"""
    p0, p1 = V(0, *p0), V(0, *p1); d = p1 - p0; L = np.linalg.norm(d); d /= L; out = unit(V(0, *out)); step = L / n
    for j in range(n):
        for i in range(5):
            x0, x1 = X_[i] + .02, X_[i + 1] - .02; drop = .10 + .22 * R.rand(); lo, up = p0 + d * (step * j - drop), p0 + d * min(L + .02, step * (j + 1) + .06); T0, T1 = .30, .05; c = W * (.92 + .42 * R.rand()) * (1.0 + .10 * j); m_ = .5 * (x0 + x1); u0 = .12 * R.randint(0, 5)
            A, B, C, D = [V(x, 0, 0) + q for x, q in ((x0, lo + out * T0 * .8), (x1, lo + out * T0 * .8), (x1, up + out * T1), (x0, up + out * T1))]; M0, M1 = V(m_, 0, 0) + lo - d * .13 + out * (T0 + .07), V(m_, 0, 0) + up + out * (T1 + .05)      # a bundle: a rib along its middle, a pointed lower end
            uv = lambda *q: [spot("wing", (u0 + .5 * s) % 1.01, t) for s, t in q]; face([A, M0, M1, D], uv((0, 1), (.5, 1), (.5, 0), (0, 0)), out, c); face([M0, B, C, M1], uv((.5, 1), (1, 1), (1, 0), (.5, 0)), out, c * .86)
            a_, b_ = V(x0, 0, 0) + lo, V(x1, 0, 0) + lo; face([a_, b_, B, A], uv((0, .3), (1, .3), (1, 0), (0, 0)), -d, c * .55); face([A, B, M0, M0], uv((0, .2), (1, .2), (.5, 0), (.5, 0)), -d + out * .2, c * .62)
            for s, x, q in ((-1, x0, i == 0), (1, x1, i == 4)):
                if q: face([V(x, 0, 0) + lo, V(x, 0, 0) + up, V(x, 0, 0) + up + out * T1, V(x, 0, 0) + lo + out * T0 * .8], uv((0, 1), (1, 1), (1, 0), (0, 0)), (s, 0, 0), c * .8)
slope((FY, FZ), (RY, RZ), 3, (2.45, 1.6)); slope((BY, BZ), (RY, RZ), 4, (1.95, -3.5))
for (y0, z0), (y1, z1) in (((FY, FZ), (RY, RZ)), ((BY, BZ), (RY, RZ))): face([V(-1.95, y0, z0), V(1.95, y0, z0), V(1.95, y1, z1), V(-1.95, y1, z1)], [spot("coat", *q) for q in ((0, 1), (1, 1), (1, 0), (0, 0))], (0, -1, 0), W * .55); face([V(-1.93, y0, z0), V(1.93, y0, z0), V(1.93, y1, z1), V(-1.93, y1, z1)], [spot("coat", *q) for q in ((0, 1), (1, 1), (1, 0), (0, 0))], (0, 1, 0), W * .5)      # from inside, and from outside so that no light falls through the joints
hx, hy, hw, hh = AT["hem"]; back = lambda y: RZ + (y - RY) / (BY - RY) * (BZ - RZ)
for s in (1, -1):
    x = s * 1.70; y0 = 2.20
    for o_, k_ in ((s, 1.), (-s, .5)): face([V(x, y0, 1.98), V(x, y0, back(y0)), V(x, RY - .05, RZ), V(x, RY - .05, RZ)], [spot("coat", *q) for q in ((0, 1), (1, 1), (.4, 0), (.4, 0))], (o_, 0, 0), W * 1.5 * k_); face([V(x, .95, -1.00), V(x, .95, back(.95)), V(x, y0, back(y0)), V(x, y0, -1.00)], [spot("coat", *q) for q in ((0, 1), (1, 1), (.6, 0), (0, 0))], (o_, 0, 0), W * 1.4 * k_)
    for i in range(2): z0, z1 = 1.98 - 1.68 * i, 1.98 - 1.68 * (i + 1); face([V(x + s * .05, y0 - .24, z0), V(x + s * .05, y0 - .24, z1), V(x + s * .05, y0 + .16, z1), V(x + s * .05, y0 + .16, z0)], [(hx + 2 + 64 * u, hy + .3 + 15.4 * v) for u, v in ((0, 1), (1, 1), (1, 0), (0, 0))], (s, 0, 0), W * 1.2, LEAF)
for i in range(2): x0, x1 = -1.8 + 1.8 * i, 1.8 * i; face([V(x0, FY - .42, 1.98), V(x1, FY - .42, 1.98), V(x1, FY + .02, 1.98), V(x0, FY + .02, 1.98)], [(hx + 2 + 64 * u, hy + .3 + 15.4 * v) for u, v in ((0, 1), (1, 1), (1, 0), (0, 0))], (0, 0, 1), W * 1.2, LEAF)
done("thatch", .5, .7)
# ------------------------------------------------------------------ a few whole bunches of leaves, only where a builder would put them: along the eave, down the gables, at the feet of the front posts
def bunch(c, o, s_, turn): o = unit(V(o)); s = unit(np.cross(V(0, 1, 0), o)); u = np.cross(o, s); c = V(c); A_ = (s * math.cos(turn) + u * math.sin(turn)) * s_; B_ = (u * math.cos(turn) - s * math.sin(turn)) * s_ * .84; sheet([c - A_ - B_ + o * .06, c + A_ - B_ + o * .06, c + A_ + B_ - o * .04, c - A_ + B_ - o * .04], "leaf", col=W * (.95 + .4 * R.rand()))
part = 0
for s in (1, -1):
    for f_ in (.12, .45, .78): bunch((s * 2.08, FY + (RY - FY) * f_ - .05, FZ + (RZ - FZ) * f_), (s, .25, .1), .44, R.rand() * T)
    for f_ in (.1, .36, .62, .86): bunch((s * 2.08, BY + (RY - BY) * f_ - .05, BZ + (RZ - BZ) * f_), (s, .2, -.1), .46, R.rand() * T)
    bunch((s * 1.92, .32, 1.95), (s * .6, .2, 1), .52, R.rand() * T); bunch((s * 1.95, .28, -.9), (s, .2, 0), .46, R.rand() * T)
for x in (-1.5, -.5, .5, 1.5): bunch((x, FY - .02, FZ + .34), (0, .15, 1), .40, R.rand() * T)
done("foliage", .2, .85)
TAIL = TAIL[:TAIL.index("bpy.context.preferences.filepaths")].replace("sys.argv[2]", "PNG_"); exec(TAIL)
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.abspath(BLEND))
out = open(SRC, encoding="utf8").read(); grab = lambda n: re.compile(r"    static final Props\.Model " + n + r" = Props\.read\(.*?\);\n", re.S)
new = {re.search(r"Model (\w+)", l)[1]: l + "\n" for l in lines}; out, n1 = grab("HIDE").subn(lambda _: new["HIDE"] + new["THATCH"], out); out, n2 = grab("FOLIAGE").subn(lambda _: new["FOLIAGE"], out); assert (n1, n2) == (1, 1); open(DST, "w", encoding="utf8").write(out)

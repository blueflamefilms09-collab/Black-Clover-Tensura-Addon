"""Models the solid things of the Aurora Maid's attacks in Blender: the silver dome and the gloved hand that lifts it, the crystal decanter, the medicine bottle and its cork, the egg of light, the lighthouse lantern with its shutters and key, the table cloth, the tea pot on its feet, cup, jug, sugar bowl, the tray.
Unwraps them onto magic_kit_maid.png, bakes the soft shade of joints into the corners' colours, saves kit.blend beside this file and writes MaidModels.java (drawn by MaidMoves.show).
  <python with bpy> make_kit.py <MaidModels.java to write> <magic_kit_maid.png>
Blocks, y up. The modelling helpers (hull, loft, path, stone) and the export are those of granite_warden/kit/make_kit.py (read, not changed)."""
import os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
src = open(os.path.join(HERE, "../../granite_warden/kit/make_kit.py"), encoding="utf8").read(); a, b = src.index("import base64"), src.index("# ================================================================== the lion"); exec(src[a:b])
END = src[src.index("# ------------------------------------------------------------------ into Blender"):].replace("GraniteModels", "MaidModels").replace("Granite Warden", "Aurora Maid").replace("granite_warden", "aurora_maid").replace("Props#thing", "MaidMoves")
cs = lambda a: (math.cos(a), math.sin(a)); C_ = {k: v for k, v in AT.items()}
def out(p, uv, ref, col=W, kind=MATTE):
    """one face that looks away from ref"""
    p = [V(x) for x in p]; n = np.cross(p[2] - p[0], p[3] - p[1]); f = n @ (sum(p) / 4 - V(ref)) >= 0; quad(p if f else [p[i] for i in (1, 0, 3, 2)], uv if f else [uv[i] for i in (1, 0, 3, 2)], col, kind)
def at(cell, u, v): x, y, a, b = AT[cell]; return (x + .3 + (a - .6) * u, y + .3 + (b - .6) * v)
def box(cell, u0, v0, u1, v1): return [at(cell, u0, v1), at(cell, u1, v1), at(cell, u1, v0), at(cell, u0, v0)]
def lathe(rows, cell, n=8, axis="y", caps=(True, True), at=(0, 0, 0), **q):
    f = {"y": lambda c, s, r, h: V(s * r, h, c * r), "z": lambda c, s, r, h: V(c * r, s * r, h), "x": lambda c, s, r, h: V(h, s * r, c * r)}[axis]; loft([[V(at) + f(*cs(T * (j + .5) / n), r, h) for j in range(n)] for r, h in rows], cell, caps=caps, **q)
def wrap(rows, cell, n, turns=1., kind=MATTE, at_=(0, 0, 0), axis="y"):
    """a turned skin with the picture `turns` times round it, rows of (radius, along, how far down the picture)"""
    f = (lambda c, s, r, h: V(s * r, h, c * r)) if axis == "y" else (lambda c, s, r, h: V(c * r, s * r, h))
    for (r0, h0, v0), (r1, h1, v1) in zip(rows, rows[1:]):
        for j in range(n): g0, g1 = T * (j + .5) / n, T * (j + 1.5) / n; u0 = (turns * j / n) % 1; u1 = min(1, u0 + turns / n); out([V(at_) + f(*cs(g), r, h) for g, r, h in ((g0, r0, h0), (g1, r0, h0), (g1, r1, h1), (g0, r1, h1))], box(None or cell, u0, v0, u1, v1) if False else [at(cell, u0, v0), at(cell, u1, v0), at(cell, u1, v1), at(cell, u0, v1)], V(at_) + f(0, 0, 0, (h0 + h1) / 2), W, kind)
def slab(x0, x1, y0, y1, z0, z1, cell, c=.04, **q): stone(x0, x1, y0, y1, z0, z1, cell, c, **q)
def spin(rows, cell, n, turns=1., kind=MATTE, inner=False, squash=1., at_=(0, 0, 0)):
    """like wrap, faces turned inward for a hollow, squashed along z for a flat bottle"""
    f = lambda g, r, h: V(at_) + V(math.sin(g) * r, h, math.cos(g) * r * squash)
    for (r0, h0, v0), (r1, h1, v1) in zip(rows, rows[1:]):
        for j in range(n):
            g0, g1 = T * (j + .5) / n, T * (j + 1.5) / n; u0 = (turns * j / n) % 1; u1 = min(1, u0 + turns / n); p = [f(g0, r0, h0), f(g1, r0, h0), f(g1, r1, h1), f(g0, r1, h1)]; mid = V(at_) + V(0, (h0 + h1) / 2 - ((r0 - r1) * .01), 0); ref = sum(p) / 2 - mid if inner else mid; out(p, [at(cell, u0, v0), at(cell, u1, v0), at(cell, u1, v1), at(cell, u0, v1)], ref, W, kind)
def disc(r, y, cell, n, up=1, kind=MATTE, span_=1., squash=1.):
    """a flat round: a fan of n / 2 quads, the picture laid over it"""
    q = lambda j: V(math.sin(T * (j + .5) / n) * r, y, math.cos(T * (j + .5) / n) * r * squash); uv = lambda p: at(cell, .5 + p[0] / r * .5 * span_, .5 + p[2] / r * .5 * span_)
    for j in range(0, n, 2): p = [V(0, y, 0), q(j), q(j + 1), q(j + 2)]; out(p, [uv(v) for v in p], V(0, y - up, 0), W, kind)

# ================================================================== Silver Tray Draught: the dome, radius 1, .95 high, its knob at y 1.2; hollow
D_ = [(1.06, .0, 1), (1.0, .10, .90), (.985, .30, .72), (.90, .55, .50), (.70, .78, .28), (.40, .92, .12), (.12, .96, .0)]
wrap([(1.13, -.02, 1), (1.12, .07, 0)], "rim", 16, 2, METAL); wrap([(1.12, .07, .2), (.99, .12, .6)], "gold", 16, 2, METAL); wrap(D_[1:], "silver", 16, 2, METAL); spin([(1.10, -.02, 0), (.92, .30, .35), (.80, .55, .6), (.55, .78, .85), (.08, .90, 1)], "inside", 16, 2, METAL, inner=True)
lathe([(.16, .94), (.10, 1.02), (.08, 1.10)], "gold", 8, kind=METAL, caps=(False, False)); lathe([(.08, 1.08), (.19, 1.17), (.19, 1.27), (.09, 1.35)], "gold", 8, kind=METAL); done("dome", .3, .6)
# the hand of light that holds a knob at 0: fingers bent down round it, palm above, a wide cuff going up to 3
def limb(rows, sides=6, v=(1, 0), **q):
    """a finger or arm along places (point, half width, half thickness); its colour runs from v[0] at the start to v[1] at the end"""
    r = path(rows, sides); n = len(r)
    for i, (a, b) in enumerate(zip(r, r[1:])):
        v0, v1 = v[0] + (v[1] - v[0]) * i / (n - 1), v[0] + (v[1] - v[0]) * (i + 1) / (n - 1)
        for j in range(sides): k = (j + 1) % sides; out([a[j], a[k], b[k], b[j]], [at("glove", j / sides, v0), at("glove", (j + 1) / sides, v0), at("glove", (j + 1) / sides, v1), at("glove", j / sides, v1)], (sum(a) + sum(b)) / (2 * sides), W, GEM)
    e = r[-1]; c = sum(e) / sides
    for j in range(0, sides, 2): out([c, e[j], e[(j + 1) % sides], e[(j + 2) % sides]], [at("glove", .5, v[1])] * 4, sum(r[-2]) / sides, W, GEM)
for x, l in ((-.42, .90), (-.14, 1.0), (.14, .97), (.42, .84)): limb([((x * .9, .72, .22), .15, .16), ((x, .52, .52), .155, .16), ((x * .9, .10, .62), .14, .14), ((x * .72, -.36 * l, .40), .10, .10)], 6, (.42, .02))
limb([((-.42, .70, -.05), .17, .17), ((-.40, .30, -.42), .16, .16), ((-.16, -.18, -.44), .11, .11)], 6, (.45, .05))
limb([((0, .66, .12), .60, .26), ((0, .98, .02), .62, .32), ((0, 1.42, -.06), .42, .30), ((0, 1.72, -.08), .34, .28)], 8, (.42, .70)); wrap([(.36, 1.62, .92), (.54, 1.74, .80), (.50, 1.90, .74), (.40, 1.96, .72)], "glove", 8, 1, GEM, (0, 0, -.06)); wrap([(.36, 1.92, .70), (.50, 2.5, .85), (.78, 3.2, 1)], "glove", 8, 1, GEM, (0, 0, -.06)); done("hand", .2, .9)
# the decanter, 3 high: part 0 crystal and gold, 1 the draught inside its belly, 2 the stopper (its foot at y 2.62)
lathe([(.62, 0), (.66, .06), (.44, .14), (.22, .24)], "crystal", 10, kind=GEM, caps=(True, False)); wrap([(.22, .24, .0), (.27, .30, 1)], "rim", 10, 1, METAL); wrap([(.30, 1.68, 1), (.19, 1.98, .7), (.17, 2.38, .3), (.32, 2.62, .0)], "crystal", 10, 1, GEM); wrap([(.33, 1.60, 1), (.32, 1.72, 0)], "band", 10, 1, METAL); wrap([(.33, 2.60, 1), (.35, 2.68, 0)], "gold", 10, 1, METAL)
loft(path([((.30, 1.70, 0), .06, .06), ((.72, 1.86, 0), .07, .07), ((.80, 2.22, 0), .07, .07), ((.56, 2.44, 0), .06, .06), ((.24, 2.42, 0), .05, .05)], 5), "gold", kind=METAL)
part = 1; wrap([(.24, .28, 1), (.62, .50, .84), (.78, .86, .60), (.74, 1.20, .36), (.52, 1.50, .14), (.31, 1.66, 0)], "draught", 10, 1, GEM)
part = 2; lathe([(.13, 2.5), (.15, 2.68), (.30, 2.86), (.30, 3.02), (.10, 3.28)], "crystal", 8, kind=GEM); done("decanter", .25, .8)

# ================================================================== Healing Draught: a flat eight-sided medicine bottle 1.9 high with a paper label; part 1 the cork (its foot at y 1.72)
sq = .62; spin([(.52, .0, 1), (.66, .10, .95), (.68, .95, .45), (.62, 1.16, .30), (.28, 1.40, .1)], "draught", 8, 1, GEM, squash=sq); spin([(.28, 1.40, 1), (.22, 1.48, .7), (.22, 1.66, .3)], "crystal", 8, 1, GEM, squash=.9); spin([(.29, 1.64, 1), (.31, 1.70, .5), (.29, 1.78, 0)], "gold", 8, 1, METAL, squash=.9); spin([(.27, 1.38, 1), (.27, 1.50, 0)], "band", 8, 1, METAL, squash=.95)
for s in (1, -1):                                                    # the label, front and back, stands a little off the glass
    z = .405 * s; p = [V(-.33 * s, .20, z), V(.33 * s, .20, z), V(.33 * s, .92, z * 1.02), V(-.33 * s, .92, z * 1.02)]; out(p, box("label", 0, 0, 1, 1), V(0, .5, 0))
disc(.52, .0, "teal", 8, -1, GEM, squash=sq); part = 1; lathe([(.19, 1.62), (.21, 1.80), (.25, 2.02), (.20, 2.07)], "cork", 8); done("bottle", .25, .8)
# a drop like a soap ball, radius 1; it breaks along a jagged line: part 0 below, part 1 above
N_ = 12; J = [.16 if i % 2 else -.12 for i in range(N_)]
for up in (0, 1):
    part = up; hs = ((-1, .0), (-.80, .60), (-.40, .92)) if not up else ((1, .0), (.80, .60), (.42, .91))
    for (h0, r0), (h1, r1) in zip(hs, hs[1:]):
        for j in range(N_): g0, g1 = T * j / N_, T * (j + 1) / N_; out([V(math.sin(g) * r, h, math.cos(g) * r) for g, r, h in ((g0, r0, h0), (g1, r0, h0), (g1, r1, h1), (g0, r1, h1))], [at("orb", j / N_, .5 - .5 * h0), at("orb", (j + 1) / N_, .5 - .5 * h0), at("orb", (j + 1) / N_, .5 - .5 * h1), at("orb", j / N_, .5 - .5 * h1)], V(0, 0, 0), W, GEM)
    h1, r1 = hs[-1]
    for j in range(N_):
        g0, g1 = T * j / N_, T * (j + 1) / N_; k0, k1 = J[j], J[(j + 1) % N_]; p = [V(math.sin(g) * r, h, math.cos(g) * r) for g, r, h in ((g0, r1, h1), (g1, r1, h1), (g1, .99, k1), (g0, .99, k0))]; out(p, [at("orb", (j + (i in (1, 2))) / N_, .5 - .5 * v[1]) for i, v in enumerate(p)], V(0, 0, 0), W, GEM)
done("orb", .1, .9)

# ================================================================== Lantern Flash: the lantern room of a lighthouse, about 3.2 high, 2.3 wide, standing on y 0. Part 0 brass and roof, 1 the eight lenses, 2 the eight shutters (shut), 3 the weather point
lathe([(.62, -.30), (.95, -.16), (1.0, .0)], "roof", 8, kind=METAL, caps=(True, False)); wrap([(1.16, .0, 1), (1.16, .16, 0)], "band", 8, 2, METAL); disc(1.16, .16, "brass", 8, 1, METAL); disc(1.16, .0, "brass", 8, -1, METAL)
ang = lambda j: T * (j + .5) / 8
for j in range(8):
    a = ang(j); s, c = math.sin(a), math.cos(a); loft(path([((s * .90, .16, c * .90), .07, .07), ((s * .92, 1.72, c * .92), .06, .06)], 4), "brass", kind=METAL)
    loft(path([((s * 1.13, .14, c * 1.13), .03, .03), ((s * 1.13, .50, c * 1.13), .03, .03)], 4), "gold", kind=METAL, caps=(False, False))
wrap([(1.16, .46, 1), (1.16, .53, 0)], "gold", 8, 2, METAL); spin([(1.12, .46, 1), (1.12, .53, 0)], "gold", 8, 2, METAL, inner=True)
wrap([(1.02, 1.68, 1), (1.04, 1.86, 0)], "rim", 8, 2, METAL); wrap([(1.24, 1.84, 1), (.98, 2.08, .72), (.62, 2.36, .36), (.26, 2.52, .05)], "roof", 8, 8, METAL); disc(1.24, 1.84, "brass", 8, -1, METAL); wrap([(.26, 2.50, 1), (.22, 2.66, 0)], "gold", 8, 1, METAL); lathe([(.30, 2.64), (.30, 2.70), (.12, 2.84), (.05, 2.92)], "gold", 8, kind=METAL)
part = 1
for j in range(8):                                                   # a bulging lens in every window
    a0, a1 = ang(j), ang(j + 1); am = (a0 + a1) / 2; P0 = lambda a, r, y: V(math.sin(a) * r, y, math.cos(a) * r); cell = "lens" if j % 2 == 0 else "lensp"; m = P0(am, 1.02, .92)
    for (p, q_), (u0, v0, u1, v1) in zip([((a0, .18), (a1, .18)), ((a1, .18), (a1, 1.68)), ((a1, 1.68), (a0, 1.68)), ((a0, 1.68), (a0, .18))], ((0, 1, 1, 1), (1, 1, 1, 0), (1, 0, 0, 0), (0, 0, 0, 1))): out([P0(p[0], .88, p[1]), P0(q_[0], .88, q_[1]), m, m], [at(cell, u0, v0), at(cell, u1, v1), at(cell, .5, .5), at(cell, .5, .5)], V(0, .9, 0), W, GLOW)
part = 2
for j in range(8): a0, a1 = ang(j) + .03, ang(j + 1) - .03; P0 = lambda a, r, y: V(math.sin(a) * r, y, math.cos(a) * r); p = [P0(a0, 1.12, .20), P0(a1, 1.12, .20), P0(a1, 1.12, 1.68), P0(a0, 1.12, 1.68)]; out(p, box("slats", 0, 0, 1, 1), V(0, .9, 0), W, METAL)
part = 3; loft(path([((0, 2.88, 0), .03, .03), ((0, 3.42, 0), .025, .025)], 4), "gold", kind=METAL); hull([(.0, 3.20, .42), (.0, 3.32, .20), (.0, 3.08, .20), (.03, 3.2, .22), (-.03, 3.2, .22)], "gold", kind=METAL); hull([(0, 3.36, -.46), (0, 3.06, -.46), (0, 3.20, -.18), (.03, 3.2, -.40), (-.03, 3.2, -.40)], "gold", kind=METAL); hull([V(0, 3.48, 0) + V(*v) * .10 for v in ((1, 0, 0), (-1, 0, 0), (0, 1.2, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))], "teal", kind=GEM); done("lantern", .25, .7)
# its key, a music box's: along +z from 0 (in the lock) to the two round wings at .62
lathe([(.05, 0), (.05, .42), (.09, .46)], "gold", 6, axis="z", kind=METAL)
for s in (1, -1): r = [(V(s * (.20 + .15 * math.cos(a)), .15 * math.sin(a), .60 + 0 * a), .05, .05) for a in np.linspace(0, T, 9)]; loft(path(r, 4), "gold", kind=METAL, caps=(False, False))
hull([V(0, 0, .56) + V(*v) for v in ((.10, 0, 0), (-.10, 0, 0), (0, .09, 0), (0, -.09, 0), (0, 0, .12), (0, 0, -.12))], "pink", kind=GEM); done("key", .1, .9)

# ================================================================== Cleansing Tea: a round cloth lying in the air as a table, radius 1, its hem falls in folds to -.42, lace below
n = 24; wave = lambda j: 1 + .055 * (1 if j % 2 else -1)
for j in range(0, n, 2): q = lambda i, r=1.0, y=0: V(math.sin(T * i / n) * r, y, math.cos(T * i / n) * r); p = [V(0, .015, 0), q(j), q(j + 1), q(j + 2)]; out(p, [at("cloth", .5 + v[0] * .5, .5 + v[2] * .5) for v in p], V(0, -1, 0))
for j in range(n):
    q = lambda i, r, y: V(math.sin(T * i / n) * r, y, math.cos(T * i / n) * r); u = (j % 4) / 4; a, b = wave(j), wave(j + 1); p = [q(j, 1, 0), q(j + 1, 1, 0), q(j + 1, 1.05 * b, -.26), q(j, 1.05 * a, -.26)]; uv = [at("cloth", u, 0), at("cloth", u + .25, 0), at("cloth", u + .25, .5), at("cloth", u, .5)]; out(p, uv, V(0, -.13, 0)); out(p, uv, sum(p) / 2 - V(0, -.13, 0), W * .80)
    p = [q(j, 1.05 * a, -.26), q(j + 1, 1.05 * b, -.26), q(j + 1, 1.09 * b, -.50), q(j, 1.09 * a, -.50)]; quad(p, [at("lace", u, 0), at("lace", u + .25, 0), at("lace", u + .25, 1), at("lace", u, 1)], W, LEAF)
done("cloth", .2, .8)
# the fat tea pot, 1.9 high with its lid, spout along +x (its mouth at 1.28 1.42 0), handle at -x. Part 0 the pot, 1 the lid (lifts), 2 and 3 its little feet, two and two
wrap([(.42, .26, 1), (.78, .42, .84), (.93, .74, .60), (.86, 1.08, .34), (.60, 1.32, .10), (.44, 1.38, 0)], "aurora", 14, 1, GEM); lathe([(.44, .20), (.44, .28)], "gold", 10, kind=METAL); wrap([(.46, 1.34, 1), (.47, 1.43, 0)], "gold", 12, 1, METAL)
loft(path([((.74, .60, 0), .20, .17), ((1.02, .74, 0), .15, .13), ((1.12, 1.08, 0), .11, .10), ((1.24, 1.38, 0), .10, .10), ((1.30, 1.44, 0), .12, .11)], 7), "porc", kind=GEM); loft(path([((1.235, 1.36, 0), .125, .12), ((1.27, 1.42, 0), .13, .12)], 7), "gold", kind=METAL)
loft(path([((-.72, 1.18, 0), .08, .08), ((-1.14, 1.26, 0), .09, .09), ((-1.36, .96, 0), .09, .09), ((-1.18, .60, 0), .08, .08), ((-.82, .52, 0), .07, .07)], 6), "gold", kind=METAL)
part = 1; wrap([(.47, 1.40, 1), (.40, 1.52, .5), (.16, 1.64, 0)], "band", 12, 2, GEM); lathe([(.08, 1.62), (.06, 1.70), (.15, 1.80), (.14, 1.90), (.05, 1.96)], "gold", 7, kind=METAL); done_part = 0
for i, (x, z) in enumerate(((.40, .40), (-.40, -.40), (.40, -.40), (-.40, .40))): part = 2 + i // 2; loft(path([((x * .8, .34, z * .8), .10, .10), ((x * 1.15, .16, z * 1.15), .07, .07), ((x * 1.2, .07, z * 1.2), .08, .08)], 5), "gold", kind=METAL); hull([V(x * 1.2 + .05, .06, z * 1.2) + V(*v) for v in ((.17, -.05, 0), (.05, .05, 0), (-.10, -.05, .09), (-.10, -.05, -.09), (.10, -.06, .09), (.10, -.06, -.09), (-.08, .05, 0))], "gold", kind=METAL)
done("pot", .25, .75)
# a cup on its saucer, 1.5 wide: part 0 both, 1 the tea
wrap([(.40, .06, 1), (.74, .12, .4), (.78, .17, 0)], "band", 12, 2, GEM); disc(.40, .07, "porc", 12, 1); lathe([(.22, .06), (.20, .16)], "gold", 8, kind=METAL, caps=(False, False)); wrap([(.20, .16, 1), (.42, .28, .75), (.52, .56, .22), (.56, .70, 0)], "aurora", 12, 1, GEM); spin([(.55, .70, 0), (.49, .56, 1)], "porc", 12, 1, GEM, inner=True); wrap([(.565, .67, 1), (.575, .71, 0)], "gold", 12, 1, METAL); loft(path([((.50, .60, 0), .045, .045), ((.76, .60, 0), .05, .05), ((.78, .40, 0), .05, .05), ((.42, .32, 0), .04, .04)], 5), "gold", kind=METAL)
part = 1; disc(.50, .60, "tea", 12, 1, GLOW); done("cup", .2, .85)
# a milk jug and a sugar bowl
wrap([(.24, .0, 1), (.42, .20, .75), (.40, .48, .35), (.27, .72, .1), (.36, .92, 0)], "aurora", 9, 1, GEM); disc(.30, .84, "porc", 8, 1); wrap([(.365, .89, 1), (.375, .94, 0)], "gold", 9, 1, METAL); loft(path([((-.30, .80, 0), .04, .04), ((-.60, .76, 0), .05, .05), ((-.62, .42, 0), .05, .05), ((-.38, .28, 0), .04, .04)], 5), "gold", kind=METAL); hull([(.30, .80, .12), (.30, .80, -.12), (.54, .98, 0), (.30, .94, .12), (.30, .94, -.12)], "porc", kind=GEM); done("jug", .2, .85)
wrap([(.24, .0, 1), (.46, .18, .7), (.46, .40, .2), (.40, .48, 0)], "aurora", 9, 1, GEM); wrap([(.44, .46, 1), (.34, .62, .3), (.10, .70, 0)], "band", 9, 1, GEM); lathe([(.06, .68), (.12, .78), (.05, .88)], "gold", 6, kind=METAL); done("sugar", .2, .85)
# her tray, radius 1, a beaded rim
disc(.90, .02, "silver", 16, 1, METAL); disc(.86, -.05, "inside", 16, -1, METAL); wrap([(.86, -.05, 1), (1.04, .10, 0)], "rim", 16, 3, METAL); spin([(.90, .02, 1), (1.04, .10, 0)], "gold", 16, 2, METAL, inner=True); done("tray", .2, .85)

# the grip under the lantern: a bar through her fist (y 0, along x), two arms that bow out round the hand and meet in a collar under the lantern's foot at y 1
for q_ in (1, -1): loft(path([((q_ * .30, 0, 0), .05, .05), ((q_ * .46, .16, 0), .065, .065), ((q_ * .44, .50, 0), .065, .065), ((q_ * .20, .82, 0), .06, .06), ((0, .94, 0), .05, .05)], 4), "gold", kind=METAL)
lathe([(.075, -.34), (.095, -.30), (.095, .30), (.075, .34)], "teal", 6, axis="x", kind=METAL); lathe([(.16, .86), (.24, .92), (.24, 1.02), (.34, 1.10)], "gold", 8, kind=METAL); hull([V(0, .80, 0) + V(*v) * .10 for v in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1.6, 0), (0, 0, 1), (0, 0, -1))], "pink", kind=GEM); done("grip", .2, .85)

exec(END)

"""Models the solid things of the first nine newer attacks of the Veil-Dancer Empress in Blender: the rolled petal arrow and its thick petal; the tall mirror between two silver cranes and the glass figure that steps out of it; the palace pot with its rose bush, the full rose, the watering can;
the loom, its shuttle and the woven arrow; the laced canes, the wine-red rose and the cane arrow; bell and cuff of the silk sleeves; sake cup, pagoda needle and moth; the oyster (two valves, tongue) and the pearl; the pavilion, the black swan boat and the stones of the lake.
Unwraps them onto magic_kit_veila.png, bakes the soft shade of joints into the corners' colours, saves veila_kit.blend beside this file and writes VeilAModels.java (drawn by Props.thing).
  <python with bpy> veila_kit.py <VeilAModels.java to write> <magic_kit_veila.png>
The small modelling helpers (hull, loft, skin) and the export are the shared ones of granite_warden/kit/make_kit.py (read, not changed). Blocks, y up, the front looks along +z; arrows: y along the shaft, the point is up."""
import math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
src = open(os.path.join(HERE, "../../granite_warden/kit/make_kit.py"), encoding="utf8").read(); a, b = src.index("# ================================================================== the lion"), src.index("# ------------------------------------------------------------------ into Blender")
TAIL = src[b:]; exec(src[:a].replace("HERE = os.path.dirname(os.path.abspath(__file__)); ", "").replace("from paint_kit import AT", "from veila_paint import AT"))
S, C, pi = math.sin, math.cos, math.pi
def tub(rows, cell, sides=5, **q): loft(path([(c, r, r) for c, r in rows], sides), cell, **q)
def face(f, uv, want, col=W, kind=MATTE):
    f = [V(p) for p in f]; n = np.cross(f[2] - f[0], f[3] - f[1])
    if n @ V(want) < 0: f, uv, col = [f[i] for i in (1, 0, 3, 2)], [uv[i] for i in (1, 0, 3, 2)], (col if np.ndim(col[0]) == 0 else [col[i] for i in (1, 0, 3, 2)])
    quad(f, uv, col, kind)
def spot(cell, u, v): x, y, w, h = AT[cell]; return x + .3 + (w - .6) * min(1, max(0, u)), y + .3 + (h - .6) * min(1, max(0, v))
def lathe(n, rows, cell, rep=1, col=W, kind=MATTE, out=1, v=None, turn=0., at=(0, 0, 0)):
    """a turned piece of n sides round y through (radius, height) rows; the picture goes round it, folded back so that no seam shows"""
    for i, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        v0, v1 = v[i] if v else (0, 1); fold = lambda k: 1 - abs(((k * 2 * rep / n) % 2) - 1)
        for k in range(n):
            a0, a1 = T * (k + turn) / n, T * (k + 1 + turn) / n; q = lambda a, r, y: V(at) + V(S(a) * r, y, C(a) * r); m = (a0 + a1) / 2; u0, u1 = fold(k), fold(k + 1)
            face([q(a0, r0, y0), q(a1, r0, y0), q(a1, r1, y1), q(a0, r1, y1)], [spot(cell, u, 1 - z) for u, z in ((u0, v0), (u1, v0), (u1, v1), (u0, v1))], V(S(m) * (y1 - y0), -(r1 - r0), C(m) * (y1 - y0)) * out, col, kind)
def spike(c, d, l, w, cell, col=W, kind=METAL, n=4, turn=.5, flat=1., ref=(.3, .2, .93)):
    d = unit(V(d)); x = unit(np.cross(d, V(ref))); y = np.cross(d, x) * flat; c = V(c); q = [c + (x * C(T * (j + turn) / n) + y * S(T * (j + turn) / n)) * w for j in range(n)]; t = c + d * l
    for j in range(n): k = (j + 1) % n; face([q[j], q[k], t, t], [spot(cell, *z) for z in ((.08, 1), (.92, 1), (.5, 0), (.5, 0))], (q[j] + q[k]) / 2 - c + d * .01, V(col) * (.84, 1.1, .96, 1.04, .88)[j % 5], kind)
def ball(c, r, cell="pearl", col=W, kind=GEM, n=8, m=4, s=(1, 1, 1)):
    """round, the cell seen on it from the front and from behind"""
    c = V(c); q = lambda i, j: V(S(pi * i / m) * S(T * j / n), -C(pi * i / m), S(pi * i / m) * C(T * j / n))
    for i in range(m):
        for j in range(n): p = [q(i, j), q(i, j + 1), q(i + 1, j + 1), q(i + 1, j)]; mid = sum(p); face([c + x * r * V(s) for x in p], [spot(cell, .5 + .47 * x[0] * (1 if mid[2] >= 0 else -1), .5 - .47 * x[1]) for x in p], mid, col, kind)
def leafy(f, uv, col=W): quad([V(p) for p in f], uv, col, LEAF)
def frond(foot, d, l, w, cell="leaf", up=(0, 1, 0), bend=.25, col=W, n=2):
    """a leaf seen from both sides, bent along its rib"""
    d = unit(V(d)); s = unit(np.cross(d, V(up)) if np.linalg.norm(np.cross(d, V(up))) > .1 else V(1, 0, 0)); u = np.cross(s, d); foot = V(foot); g = lambda k: foot + d * l * k - u * bend * l * k * k; wd = lambda k: w * S(pi * min(1, k * .92 + .08)) ** .8 if k < 1 else 0
    for i in range(n): a, b = i / n, (i + 1) / n; leafy([g(a) - s * wd(a), g(a) + s * wd(a), g(b) + s * wd(b), g(b) - s * wd(b)], [spot(cell, .5 + e * wd(k) / w * .5, 1 - k) for k, e in ((a, -1), (a, 1), (b, 1), (b, -1))], col)
def petal(w, h, lean, curl, cup, cell, cols=2, rows=3, base=(0, 0, 0), yaw=0., out=0., thick=0., tint=W, back=.72, notch=.0):
    """one petal: its foot on `base`, `out` from the axis, leaning `lean` degrees outward at the foot and `lean + curl` at the rim, hollow by `cup` towards the axis. thick 0 = one skin seen from both sides, else a closed body"""
    N = 12; way = [V(0, 0, 0)]; ang = lambda v: math.radians(lean + curl * v ** 1.6)
    for i in range(N): a_ = ang((i + .5) / N); way.append(way[-1] + V(0, C(a_), S(a_)) * h / N)
    def at(u, v, off=0.):
        k = v * N; i = min(N - 1, int(k)); p = way[i] + (way[i + 1] - way[i]) * (k - i); a_ = ang(v); inn = V(0, S(a_), -C(a_)); wd = w * (S(pi * (.13 + .70 * v)) ** .85) * (1 if v < .99 else .74); p = p + V(1, 0, 0) * u * wd + inn * (cup * wd * u * u + off) - V(0, C(a_), S(a_)) * h * (.10 * u * u * v + notch * v ** 6 * (1 - min(1, abs(u) * 2)))
        p = p + V(0, 0, out); c, s = C(yaw), S(yaw); return V(base) + V(p[0] * c + p[2] * s, p[1], -p[0] * s + p[2] * c)
    for i in range(rows):
        for j in range(cols):
            u0, u1, v0, v1 = -1 + 2 * j / cols, -1 + 2 * (j + 1) / cols, i / rows, (i + 1) / rows; uv = [spot(cell, .5 + .5 * u, 1 - v) for u, v in ((u0, v0), (u1, v0), (u1, v1), (u0, v1))]; k = V(tint) * (.80 + .24 * (v0 + v1) / 2 + .05 * (j % 2))
            if not thick: leafy([at(u0, v0), at(u1, v0), at(u1, v1), at(u0, v1)], uv, k); continue
            m = at((u0 + u1) / 2, (v0 + v1) / 2); e = lambda u, v: thick * (1 - abs(u) ** 3) * (1 - .8 * v ** 6); face([at(u0, v0, e(u0, v0)), at(u1, v0, e(u1, v0)), at(u1, v1, e(u1, v1)), at(u0, v1, e(u0, v1))], uv, at((u0 + u1) / 2, (v0 + v1) / 2, .1) - m, np.minimum(k * 1.12, 1.2)); face([at(u0, v0), at(u1, v0), at(u1, v1), at(u0, v1)], uv, m - at((u0 + u1) / 2, (v0 + v1) / 2, .1), k * back)

# ================================================================== Petal Shot: a rose petal rolled into an arrow (y along it), its lip runs round it once; a gold thorn for a head; and the thick petal it becomes
loft(path([((0, 2.0 * i / 4, 0), .060 + .012 * i / 4, .060 + .012 * i / 4) for i in range(5)], 5), "petal", axis=((0, 0, 0), (0, 1, 0), 2.0), col=W * .95)
q = lambda a, y, r: V(S(a) * r, y, C(a) * r); N_ = 9
for i in range(N_):                                                            # the free edge of the petal, wound once and a half round the shaft
    y0, y1, a0, a1 = .45 + 1.35 * i / N_, .45 + 1.35 * (i + 1) / N_, 8.6 * i / N_, 8.6 * (i + 1) / N_; leafy([q(a0, y0, .06), q(a0 + .7, y0 - .05, .135), q(a1 + .7, y1 - .05, .135), q(a1, y1, .06)], [spot("petal", *z) for z in ((i / N_, .45), (i / N_, 0), ((i + 1) / N_, 0), ((i + 1) / N_, .45))], W * 1.1)
for i in range(6):                                                             # its foot opens like the mouth of a calla: that is the feathering of the arrow
    a0, a1 = 5.6 * i / 6, 5.6 * (i + 1) / 6; e = lambda a: -.16 - .30 * S(a / 5.6 * pi) ** 2
    for (r0, y0, v0), (r1, y1, v1) in ((( .06, .55, .9), (.15, .16, .45)), ((.15, .16, .45), (.235, None, 0))): leafy([q(a0, y0, r0), q(a1, y0, r0), q(a1, e(a1) if y1 is None else y1, r1), q(a0, e(a0) if y1 is None else y1, r1)], [spot("petal", *z) for z in ((i / 6, v0), ((i + 1) / 6, v0), ((i + 1) / 6, v1), (i / 6, v1))], W * 1.05)
spike((0, 1.92, 0), (0, 1, 0), .80, .17, "gold", W * 1.1); spike((0, 1.94, 0), (0, -1, 0), .16, .17, "gold"); [spike((0, 1.90, 0), (S(T * k / 3), -.55, C(T * k / 3)), .34, .055, "gold", n=3) for k in range(3)]
done("rolled", .2, .8)
petal(1.16, 2.70, 30, -48, .62, "petal", 3, 4, thick=.11, notch=.07); done("petal", .5, .8)

# ================================================================== Pearl Mirror: 3.7 high. An arch of silver with pearls, a scallop at its head; two cranes carry it, their necks bent outward; front glass, back a gold garden on black lacquer
CY, HX, HY = 2.02, .98, 1.42; rim = lambda a, k=1.: V(C(a) * HX * k * (1 + .05 * C(2 * a) ** 2), CY + S(a) * HY * k, 0)
for i in range(22):                                                            # the frame: outside, front bevel, inside edge, back
    a0, a1 = T * i / 22, T * (i + 1) / 22; m = (a0 + a1) / 2; o = V(C(m), S(m), 0); Z = V(0, 0, 1); g = [(1.17, 0), (1.10, .15), (.99, .11), (.97, .02), (.99, -.10), (1.10, -.14), (1.17, 0)]
    for j, (cell, want) in enumerate(((("silver"), o + Z * .6), ("silver", Z - o * .2), ("gold", Z - o), ("gold", -Z - o), ("silver", -Z - o * .2), ("silver", o - Z * .6))):
        (k0, z0), (k1, z1) = g[j], g[j + 1]
        if j == 3 and i % 2: pass
        f = [rim(a0, k0) + Z * z0, rim(a1, k0) + Z * z0, rim(a1, k1) + Z * z1, rim(a0, k1) + Z * z1]; face(f, [spot(cell, u, v) for u, v in ((i % 5 / 5, .1), (i % 5 / 5 + .2, .1), (i % 5 / 5 + .2, .9), (i % 5 / 5, .9))], want, W * (1, 1.06, 1.1, .9, .95, 1)[j], METAL)
NG = 9
for side in (1, -1):                                                           # glass in front, garden behind
    for i in range(NG):
        y0, y1 = [CY - HY * .985 + 2 * HY * .985 * k / NG for k in (i, i + 1)]; w = lambda y: HX * .985 * math.sqrt(max(0, 1 - ((y - CY) / HY / .99) ** 2)) * 1.02 + .015; f = [V(-w(y0), y0, .04 * side), V(w(y0), y0, .04 * side), V(w(y1), y1, .04 * side), V(-w(y1), y1, .04 * side)]
        face(f, [spot("glass" if side > 0 else "garden", .5 + p[0] / 2.02 * side, 1 - (p[1] - CY + HY) / 2 / HY) for p in f], (0, 0, side), W * 1.05, GEM if side > 0 else MATTE)
for i in range(12): a = T * (i + .5) / 12; ball(rim(a, 1.135) + V(0, 0, .06), .125 if i % 3 else .165, n=6, m=3, s=(1, 1, 1.25))
for s, y, big in ((1, CY + HY * 1.10, .62), (-1, CY - HY * 1.13, .42)):        # shells: a scallop of five ribs, front and back
    for k in range(6):
        a0, a1 = [math.radians(14 + 152 * j / 6) for j in (k, k + 1)]; tip = lambda a, z: V(C(a) * big, y + s * S(a) * big * 1.05, z); f0 = V(0, y - s * .05, .13)
        for z in (1, -1): zz = .10 * (1 if k % 2 else .55); face([V(0, y - s * .06, .16 * z), V(0, y - s * .06, .16 * z), tip(a1, z * (.05 + .07 * (k % 2 == 0))), tip(a0, z * (.05 + .07 * (k % 2)))], [spot("nacre", u, v) for u, v in ((.5, 1), (.5, 1), ((k + 1) / 6, 0), (k / 6, 0))], (0, 0, z), W * (1.05 if k % 2 else .86), GEM)
    ball((0, y - s * .05, .10), .13 if s > 0 else .10, n=6, m=3, s=(1, 1, 1.4))
for s in (1, -1):                                                              # a crane: body, tail, raised wing along the frame, neck, crown and beak, legs with one foot forward
    X = 1.30 * s; loft(path([((X - s * .02, 1.02, -.42), .05, .05), ((X, 1.10, -.22), .17, .17), ((X, 1.16, .04), .21, .20), ((X + s * .02, 1.30, .26), .13, .13), ((X + s * .05, 1.46, .34), .07, .07)], 6), "silver", col=W * 1.12, kind=METAL)
    tub([((X + s * .05, 1.42, .33), .075), ((X + s * .22, 1.72, .30), .06), ((X + s * .34, 2.05, .16), .052), ((X + s * .30, 2.36, .06), .05), ((X + s * .36, 2.56, .10), .075), ((X + s * .46, 2.60, .16), .06)], "silver", 5, col=W * 1.15, kind=METAL); spike((X + s * .46, 2.60, .16), (s * .8, -.25, .30), .40, .05, "gold", n=4); ball((X + s * .37, 2.655, .10), .062, "red", n=5, m=2, kind=MATTE)
    for k in range(5): frond((X + s * .06, 1.20 + .05 * k, -.02 - .05 * k), (s * (.55 - .17 * k), .5 + .25 * k, -.30), .75 + .10 * k, .15, "nacre", (0, 0, 1), .10)
    for k in range(3): frond((X, 1.08, -.36), (s * (.25 * (k - 1)), -.55, -.65), .62, .12, "lacquer", (1, 0, 0), .1)
    tub([((X, 1.02, .0), .05), ((X + s * .02, .55, .06), .034), ((X, .06, -.02), .04)], "gold", 4, kind=METAL); tub([((X, 1.0, -.10), .05), ((X - s * .04, .58, -.18), .034), ((X - s * .02, .06, -.10), .04)], "gold", 4, kind=METAL)
    lathe(8, [(.36, 0), (.32, .09), (.14, .14)], "lacquer", at=(X, 0, 0)); tub([((X - s * .10, 1.18, 0), .06), ((s * 1.02, 1.30, 0), .05)], "gold", 4, kind=METAL)
done("mirror", .4, .74)
bx = lambda x0, x1, y0, y1, z0, z1, **q: stone(x0, x1, y0, y1, z0, z1, "glass", c=.035, col=V(.80, .74, .92), **q)
bx(-.23, .23, .74, 1.42, -.10, .16); bx(-.22, .22, 1.44, 1.86, -.02, .40)      # a figure like any fighter, out of mirror glass: it leans forward and pushes with both hands
hull([(x, y, z) for x in (-.23, -.02) for y, z in ((.78, -.10), (.78, .12), (.02, .42), (.02, .62))], "glass", col=V(.7, .64, .84)); hull([(x, y, z) for x in (.02, .23) for y, z in ((.78, -.10), (.78, .10), (.05, -.66), (.05, -.46))], "glass", col=V(.7, .64, .84))
for s in (1, -1): hull([(s * x, y, z) for x in (.22, .40) for y, z in ((1.38, -.02), (1.20, -.02), (1.36, .66), (1.20, .66))], "glass", col=V(.86, .80, .96)); hull([(s * x, y, z) for x in (.18, .42) for y in (1.14, 1.52) for z in (.66, .76)], "white", col=V(.95, .72, .82))
done("figure", .25, .8)

# ================================================================== Rosebloom Heal: a deep blue palace pot, a rose bush with five places for roses (ROSES below stands in the Java too), one full rose, a small silver watering can
lathe(8, [(.34, 0), (.42, .06), (.36, .12), (.56, .42), (.62, .70), (.55, .82)], "pot", 1, v=((0, .06), (.06, .1), (.1, .5), (.5, .86), (.86, .94)), col=W * 1.15); lathe(8, [(.55, .82), (.66, .84), (.68, .93), (.58, .95), (.52, .86)], "gold", 2, kind=METAL); face([(-.42, .87, -.42), (.42, .87, -.42), (.42, .87, .42), (-.42, .87, .42)], [spot("wood", *z) for z in ((0, 0), (1, 0), (1, 1), (0, 1))], (0, 1, 0), W * .8)
for s in (1, -1): tub([((s * .60, .66, 0), .05), ((s * .80, .70, 0), .055), ((s * .80, .46, 0), .055), ((s * .54, .40, 0), .05)], "gold", 4, kind=METAL)
ROSES = [(0, 3.30, .05), (.92, 2.72, .34), (-.95, 2.62, -.10), (.44, 2.22, -.86), (-.42, 2.02, .88)]
for i, (x, y, z) in enumerate(ROSES):
    p = V(x, y - .12, z); q = V(x * .22, .80, z * .22); m1 = q + (p - q) * .35 + V(-z, 0, x) * .22 + V(0, .25, 0); m2 = q + (p - q) * .70 + V(z, 0, -x) * .16 + V(0, .12, 0); tub([(q, .085), (m1, .068), (m2, .055), (p, .045)], "cane", 5, col=W * 1.15)
    for k, (c, w) in enumerate(((m1, 1), (m2, -1), ((m1 + m2) / 2, 1), (p - V(0, .15, 0), -1))): d = V(z * w, .35, -x * w) + V(x, 0, z) * .5; frond(c, unit(d + V(1e-3, 0, .1 * w)), .66, .25, col=W * (1.1 if k % 2 else .92)); k < 3 and frond(c, unit(V(-d[0], .15, -d[2])), .58, .23)
done("bush", .4, .72)
def rose(cell, r, rings, core, col=W):
    lathe(6, [(core * .55, 0), (core, r * .32), (core * .72, r * .62), (0.01, r * .66)], cell, col=V(col) * .8, v=((0, .4), (.4, .7), (.7, 1)))
    for i, (n, w, h, lean, curl, out, tone, c_, rw) in enumerate(rings): [petal(w * r, h * r, lean + 6 * (k % 2), curl, .40, cell, c_, rw, yaw=T * (k + .37 * i) / n, out=out * r, tint=V(col) * tone) for k in range(n)]
rose("petal", .62, ((3, .42, .80, 4, 14, .16, .92, 2, 2), (5, .52, .95, 20, 38, .16, 1.0, 2, 2), (6, .62, 1.05, 48, 52, .14, 1.1, 2, 2)), .20, V(1.08, .92, .80)); [frond((0, -.02, 0), (S(T * k / 5), -.12, C(T * k / 5)), .52, .12) for k in range(5)]; done("bloom", .35, .76)
lathe(8, [(.17, 0), (.21, .05), (.19, .30), (.12, .36), (.13, .40)], "silver", 1, kind=METAL, col=W * 1.1); lathe(8, [(.205, .10), (.215, .14), (.203, .18)], "gold", kind=METAL); face([(-.09, .37, -.09), (.09, .37, -.09), (.09, .37, .09), (-.09, .37, .09)], [spot("ink", .5, .5)] * 4, (0, 1, 0))
tub([((0, .10, .17), .05), ((0, .20, .36), .035), ((0, .42, .50), .028), ((0, .47, .56), .03)], "silver", 5, kind=METAL); tub([((0, .47, .55), .03), ((0, .53, .64), .085)], "gold", 6, kind=METAL); tub([((0, .06, -.18), .022), ((0, .16, -.36), .026), ((0, .40, -.30), .026), ((0, .39, -.12), .022)], "gold", 4, kind=METAL); done("can", .15, .8)

# ================================================================== Light-Woven Volley: a loom that hangs in the sky, 6.4 wide, 5 high, under a small curved palace roof; its shuttle; the arrow of woven light
for s in (1, -1):
    tub([((s * 2.72, -2.15, 0), .16), ((s * 2.72, -.7, 0), .13), ((s * 2.72, .8, 0), .13), ((s * 2.72, 2.25, 0), .15)], "red", 6, col=W * 1.1); lathe(6, [(.02, -2.62), (.17, -2.42), (.10, -2.26), (.23, -2.15), (.23, -2.0), (.15, -1.9)], "gold", kind=METAL, at=(s * 2.72, 0, 0)); lathe(6, [(.15, 1.55), (.22, 1.66), (.22, 1.82), (.15, 1.92)], "gold", kind=METAL, at=(s * 2.72, 0, 0))
    for y in (-1.78, 1.62): tub([((s * 2.45, y, 0), .20), ((s * 3.14, y, 0), .20)], "gold", 6, kind=METAL); lathe(6, [(.0, 0), (.0, 0)], "gold") if 0 else None; ball((s * 3.22, y, 0), .16, "pearl", n=6, m=3)
    tub([((s * 2.66, 1.95, .02), .07), ((s * 2.2, 2.2, .04), .06), ((s * 1.75, 2.02, .04), .05), ((s * 1.9, 1.8, .04), .03)], "gold", 4, kind=METAL)
for y, r in ((1.62, .17), (-1.78, .20)): tub([((-2.6, y, 0), r), ((2.6, y, 0), r)], "gold", 7, kind=METAL, caps=(False, False), axis=((-2.6, y, 0), (1, 0, 0), 5.2))
tub([((-2.7, 2.25, 0), .11), ((2.7, 2.25, 0), .11)], "lacquer", 4, axis=((-2.7, 0, 0), (1, 0, 0), 5.4), col=W * 1.4)
NR = 10
for i in range(NR):                                                            # the little roof: tiles fall away in front and behind, the ends turn up
    x0, x1 = -3.5 + 7 * i / NR, -3.5 + 7 * (i + 1) / NR; h = lambda x: 2.42 + .55 * abs(x / 3.5) ** 3; top = lambda x: 3.02 + .30 * abs(x / 3.5) ** 3
    for z in (1, -1): face([V(x0, h(x0), .72 * z), V(x1, h(x1), .72 * z), V(x1, top(x1), .06 * z), V(x0, top(x0), .06 * z)], [spot("roof", u, v) for u, v in ((i % 3 / 3, 1), (i % 3 / 3 + .33, 1), (i % 3 / 3 + .33, 0), (i % 3 / 3, 0))], (0, 1, z), W * 1.15); face([V(x0, h(x0) - .10, .72 * z), V(x1, h(x1) - .10, .72 * z), V(x1, h(x1) + .02, .74 * z), V(x0, h(x0) + .02, .74 * z)], [spot("gold", *q) for q in ((0, 1), (.3, 1), (.3, .6), (0, .6))], (0, 0, z), W, METAL)
    face([V(x0, h(x0) - .10, -.72), V(x1, h(x1) - .10, -.72), V(x1, h(x1) - .10, .72), V(x0, h(x0) - .10, .72)], [spot("red", *q) for q in ((0, .2), (1, .2), (1, .8), (0, .8))], (0, -1, 0), W * .7)
tub([((-3.62, 3.45, 0), .05), ((-3.3, 3.28, 0), .10), ((-1.7, 3.07, 0), .10), ((0, 3.04, 0), .10), ((1.7, 3.07, 0), .10), ((3.3, 3.28, 0), .10), ((3.62, 3.45, 0), .05)], "gold", 5, kind=METAL); ball((0, 3.28, 0), .22, n=6, m=4); [spike((s * 3.5, 2.95, 0), (s, .9, 0), .55, .10, "gold") for s in (1, -1)]
done("loom", .5, .72)
hull([(x, y, z) for x, w in ((-.42, .13), (.42, .13)) for y in (-w, w) for z in (-.12, .12)] + [(-.85, .03, 0), (.85, .03, 0)], "rosegold", kind=METAL); tub([((-.3, 0, 0), .15), ((.3, 0, 0), .15)], "thread", 6, col=W * 1.1); done("shuttle", .2, .8)
tub([((0, 0, 0), .055), ((0, 1.45, 0), .055)], "honey", 5, col=W * 1.1, axis=((0, 0, 0), (0, 1, 0), 1.45)); spike((0, 1.32, 0), (0, 1, 0), .66, .20, "white", V(1, .97, .84)); spike((0, 1.36, 0), (0, -1, 0), .16, .20, "gold")
for k in range(4): a = T * k / 4 + .4; d = V(S(a), 0, C(a)); leafy([d * .04 + V(0, .02, 0), d * .30 - V(0, .18, 0), d * .30 + V(0, .22, 0), d * .04 + V(0, .52, 0)], [spot("petal", *z) for z in ((0, .3), (0, 0), (1, 0), (1, .3))], W * 1.1)
done("light", .2, .85)
tub([((0, 0, 0), .055), ((0, 1.45, 0), .055)], "honey", 3, col=W * 1.1)       # the same arrow once it stands in the ground: only what is still seen of it
for k in range(3): a = T * k / 3 + .4; d = V(S(a), 0, C(a)); leafy([d * .04 + V(0, .02, 0), d * .30 - V(0, .18, 0), d * .30 + V(0, .22, 0), d * .04 + V(0, .52, 0)], [spot("petal", *z) for z in ((0, .3), (0, 0), (1, 0), (1, .3))], W * 1.1)
done("stuck", .2, .85)

# ================================================================== Rose Thorn Snare: four thick canes that cross each other in front, behind and on both sides like the lace of a corset; a rose of dark wine, wide as a chest; the cane arrow with its closed bud
def cane(a0, way, r0, r1, H, seed):
    g = np.random.RandomState(seed); K = 13; rad = lambda k: .92 - .34 * S(pi * min(1, k * 1.05)) ** 1.2 - .10 * k; ang = lambda k: a0 + way * .86 * S(k * pi * 2.5); P_ = [V(S(ang(k)) * rad(k), H * k - .05, C(ang(k)) * rad(k)) for k in [i / K for i in range(K + 1)]]; rr = lambda k: r0 + (r1 - r0) * k
    tub([(p, rr(i / K)) for i, p in enumerate(P_)], "cane", 5, col=W * 1.05)
    for i in range(1, K):
        p, d = P_[i], unit(P_[i + 1] - P_[i - 1]); o = unit(V(p[0], 0, p[2])); o = unit(o - d * (o @ d)); s = np.cross(d, o) * (1 if i % 2 else -1); spike(p + o * rr(i / K) * .6, unit(o * .9 + s * .75 + V(0, .35, 0)), .42 * (1 - .3 * i / K), .075, "dark", V(1.5, 1.2, 1.1), MATTE, 3)
        if i % 4 == 2: frond(p + o * .1, unit(o + V(0, .3, 0) - s * .5), .44, .15)
for q in range(2): cane(q * pi, 1, .200, .085, 3.05, 31 + q); cane(q * pi, -1, .185, .08, 2.9, 41 + q)
done("canes", .4, .7)
rose("dark", 1.0, ((3, .38, .74, 2, 10, .14, .62, 2, 2), (5, .46, .92, 14, 30, .15, .72, 2, 2), (6, .56, 1.04, 36, 46, .16, .82, 2, 3), (7, .60, 1.12, 62, 60, .14, .92, 2, 3)), .20, V(1.1, 1, 1)); [frond((0, -.03, 0), (S(T * k / 5 + .3), -.10, C(T * k / 5 + .3)), 1.25, .20) for k in range(5)]; done("wine", .45, .72)
tub([((0, 0, 0), .05), ((.02, .5, 0), .062), ((-.015, 1.0, 0), .055), ((0, 1.35, 0), .05)], "cane", 5, col=W * 1.2); lathe(6, [(.05, 1.30), (.16, 1.46), (.15, 1.66), (.05, 1.92), (.005, 2.02)], "dark", col=W * 1.7, v=((0, .3), (.3, .55), (.55, .85), (.85, 1))); [petal(.10, .42, 10, 14, .4, "leaf", 1, 2, base=(0, 1.32, 0), yaw=T * k / 4, out=.09, tint=W * 1.1) for k in range(4)]
for i, (y, a) in enumerate(((.42, 0), (.66, 2.2), (.90, 4.2), (1.12, 1.1))): spike((S(a) * .04, y, C(a) * .04), (S(a), .35, C(a)), .17, .04, "dark", V(1.5, 1.2, 1.1), MATTE, 3)
for k in range(3): a = T * k / 3; frond((0, .02, 0), (S(a) * .6, .55, C(a) * .6), .40, .12)
done("caneshot", .2, .8)

# ================================================================== Silver Veil Dance: a silver bell with a clapper for the ends of her sleeves, and the wide cuff the silk runs out of
lathe(7, [(.04, .30), (.14, .24), (.17, .10), (.20, -.10), (.30, -.24)], "silver", kind=METAL, col=W * 1.1, out=1, v=((.8, 1), (.6, .8), (.3, .6), (.05, .3))); lathe(7, [(.30, -.24), (.17, .10)], "ink", out=-1); lathe(7, [(.292, -.20), (.315, -.24), (.29, -.27)], "gold", kind=METAL); ball((0, -.26, 0), .085, "gold", n=5, m=3); tub([((0, .28, 0), .03), ((0, .40, 0), .055), ((0, .48, 0), .02)], "rosegold", 4); done("bell", .2, .8)
n = 10
for j, (r0, y0, r1, y1, v0, v1) in enumerate(((.10, -.05, .16, .28, .5, .3), (.16, .28, .30, .62, .3, .12), (.30, .62, .40, .74, .12, 0))):
    for k in range(n): a0, a1 = T * k / n, T * (k + 1) / n; w = lambda a, r: r * (1 + (.10 * S(a * 5) if j else 0)); q = lambda a, r, y: V(S(a) * w(a, r), y, C(a) * w(a, r) * 1.0); leafy([q(a0, r0, y0), q(a1, r0, y0), q(a1, r1, y1), q(a0, r1, y1)], [(256 * u / n * .5, .4 + 39 * v) for u, v in ((k, v0), (k + 1, v0), (k + 1, v1), (k, v1))], W * (1, .9)[k % 2])
done("cuff", .2, .85)

# ================================================================== Moonbeam Arrow: the cup; a pagoda as slender as a needle with five eaves (y forward); a moth, one half (the other is the same turned over)
lathe(9, [(.09, 0), (.10, .04), (.07, .06), (.16, .11), (.23, .20)], "lacquer", 1, col=V(1.9, 1.5, 1.7)); lathe(9, [(.23, .20), (.245, .215), (.215, .205)], "gold", kind=METAL); lathe(9, [(.215, .205), (.14, .11), (.0, .09)], "red", out=-1, col=W * 1.1); done("cup", .1, .85)
tub([((0, -.35, 0), .02), ((0, -.1, 0), .07), ((0, .25, 0), .075), ((0, 2.75, 0), .055)], "silver", 5, kind=METAL, col=W * 1.1); spike((0, 2.70, 0), (0, 1, 0), 1.15, .115, "white", V(.94, .95, 1), GEM); spike((0, 2.74, 0), (0, -1, 0), .16, .115, "silver")
for i in range(5):                                                             # an eave: four dark blue slopes hollow like a palace roof, silver underneath, corners that turn up; a storey with lit windows under it
    y, r, k = .30 + .47 * i, .40 - .052 * i, 1; hh = .24; q = lambda a, rr, yy: V(S(a) * rr, yy, C(a) * rr)
    for j in range(4):
        a0, a1 = T * j / 4, T * (j + 1) / 4; am = (a0 + a1) / 2; o = V(S(am), .8, C(am)); lo = [q(a0, r, y + .08), q(am, r * .72, y), q(a1, r, y + .08)]; hi = [q(a0, r * .30, y + hh), q(am, r * .22, y + hh), q(a1, r * .30, y + hh)]
        for z in range(2): face([lo[z], lo[z + 1], hi[z + 1], hi[z]], [spot("roof", *w) for w in ((z / 2, 1), (z / 2 + .5, 1), (z / 2 + .4, .4), (z / 2 + .1, .4))], o, V(.86, .95, 1.5)); face([lo[z], lo[z + 1], q(am, r * .16, y + .05), q(am, r * .16, y + .05)], [spot("silver", *w) for w in ((z / 2, 1), (z / 2 + .5, 1), (.5, 0), (.5, 0))], (S(am), -1.5, C(am)), W * .95, METAL)
        spike(q(a0, r * .97, y + .08), (S(a0), .55, C(a0)), .10, .022, "gold", n=3)
    lathe(4, [(r * .36, y - .18), (r * .36, y + .05)], "honey", col=W * 1.05)
done("needle", .25, .78)
leafy([(0, -.03, 0), (.40, .08, 0), (.46, .40, 0), (.03, .10, 0)], [spot("moth", *z) for z in ((0, .9), (.8, .9), (.8, .05), (.05, .1))]); leafy([(0, -.03, 0), (.02, -.14, 0), (.26, -.30, 0), (.36, .04, 0)], [spot("moth", *z) for z in ((0, .2), (0, .5), (.6, .85), (.8, .3))], V(.94, .84, .95)); hull([(x, y, z) for x in (0, .035) for y in (-.13, .10) for z in (-.035, .035)] + [(0, .17, .0)], "pearl"); done("moth", .1, .9)

# ================================================================== Pearl Rain: an oyster 6 wide. The hinge is the origin, it opens along +z. Upper valve high and frilled, lower one a bowl with a soft tongue; and a pearl
def valve(up, H, frill, name):
    g = 1 if up else -1; F, K = 22, 3
    def at(i, r, inn=0.):
        a = pi * (.05 + .90 * i / F); rib = 1 if i % 2 else -1; L = 4.3 * S(a) ** .42 * (1 + .045 * rib * r); x = C(a) * L * r * .80; z = S(a) * L * r + .05; dome = H * S(pi * min(1, r) ** .9); y = dome + (.10 * rib * r + frill * r ** 5 * C(a * 6)) * (.7 if inn else 1); return V(x, g * (y * (.84 if inn else 1) + (.02 if inn else .10)), z - inn * .10 * r)
    for i in range(F):
        for j in range(K):
            r0, r1 = (.02, .36, .74, 1)[j:j + 2]; m = at(i + .5, (r0 + r1) / 2); fan = lambda i, r, cell: (lambda c, a: (c[0] + 32 - C(a) * r * 31.4, c[1] + 47.5 - S(a) * r * 47))(AT[cell], pi * (.05 + .90 * i / F))
            for inn, cell in ((0, "shell"), (1, "nacre")): face([at(i, r0, inn), at(i + 1, r0, inn), at(i + 1, r1, inn), at(i, r1, inn)], [fan(i, r0, cell), fan(i + 1, r0, cell), fan(i + 1, r1, cell), fan(i, r1, cell)], (0, (-g if inn else g), 0) if j else V(0, (-g if inn else g), .6 if inn else -.6), W * ((.86 + .25 * r1 + .14 * (i % 2)) if not inn else (.80 + .24 * r1 + .08 * (i % 2))), GEM if inn else MATTE)
        face([at(i, 1, 0), at(i + 1, 1, 0), at(i + 1, 1, 1), at(i, 1, 1)], [spot("nacre", *z) for z in ((i / F, .1), ((i + 1) / F, .1), ((i + 1) / F, 0), (i / F, 0))], at(i + .5, 1) * V(1, 0, 1), W * 1.15, GEM)
    if up: tub([((-.5, .0, .10), .10), ((-.2, .0, -.02), .20), ((.2, .0, -.02), .20), ((.5, .0, .10), .10)], "shell", 6)
    if not up: hull([(S(T * k / 9) * (1.9 - .3 * h), -.36 + .34 * h + .06 * (k % 2), 1.75 + C(T * k / 9) * (1.35 - .3 * h)) for k in range(9) for h in (0, 1)], "nacre", col=V(1.05, .78, .86), k=10.)
    done(name, .9, .74)
valve(True, 1.35, .26, "oyster"); valve(False, .95, .20, "oysterlow"); ball((0, 0, 0), .5, n=9, m=6); done("pearl", .1, 1.)
def pl(i, r):                                                                  # one half of the plate of mother-of-pearl a pearl beats out of the ground: seven shallow round scallops, a thin pale gold rim; hinge at its foot
    if r <= .5 and i % 3: return pl(i - i % 3, r) * (1 - i % 3 / 3) + pl(i - i % 3 + 3, r) * (i % 3 / 3)
    a, b = pi * i / 21, S(pi * (i % 3) / 3); return V(C(a) * r * (.955 + .05 * b * r), S(a) * r * (.955 + .05 * b * r), -.20 * r * r + .03 * r * b)
nac = lambda i, r: spot("nacre", .5 + .5 * C(pi * i / 21) * r, 1 - r * S(pi * i / 21) * .97)
for i in range(0, 21, 3): leafy([pl(i, .04), pl(i + 3, .04), pl(i + 3, .5), pl(i, .5)], [nac(i, .04), nac(i + 3, .04), nac(i + 3, .5), nac(i, .5)], W * (1.1 if i % 2 else .98))
for i in range(21):
    leafy([pl(i, .5), pl(i + 1, .5), pl(i + 1, .97), pl(i, .97)], [nac(i, .5), nac(i + 1, .5), nac(i + 1, .97), nac(i, .97)], W * (1.1 if i // 3 % 2 else .98))
    leafy([pl(i, .97), pl(i + 1, .97), pl(i + 1, 1.005), pl(i, 1.005)], [spot("pearl", .45, .4)] * 4, V(1.08, .93, .76))
done("plate", 0, 1.)

# ================================================================== Mirror Lake: a small open pavilion, 5.4 high (its plinth is the origin), a black swan boat 3.6 long (it looks along +z), stones for the bank
stone(-1.75, 1.75, 0, .22, -1.75, 1.75, "stone", c=.05, col=W * 1.1); stone(-1.5, 1.5, .22, .42, -1.5, 1.5, "stone", c=.04, col=W * 1.35)
for x in (-1.18, 1.18):
    for z in (-1.18, 1.18): tub([((x, .42, z), .15), ((x, .58, z), .12), ((x, 2.5, z), .115)], "red", 6, col=W * 1.15, caps=(False, False)); lathe(6, [(.18, .42), (.18, .56), (.12, .60)], "gold", kind=METAL, at=(x, 0, z))
for s in (1, -1):                                                              # beams under the roof and low rails, open towards the front
    for ax in (0, 1):
        sw = lambda p: p if ax == 0 else (p[2], p[1], p[0]); hull([sw((x, y, s * z)) for x in (-1.32, 1.32) for y in (2.36, 2.60) for z in (1.10, 1.26)], "gold", kind=METAL)
        if ax == 1 or s < 0: hull([sw((x, y, s * z)) for x in (-1.1, 1.1) for y in (.98, 1.08) for z in (1.14, 1.22)], "red"); [hull([sw((x + d, y, s * z)) for d in (-.04, .04) for y in (.42, 1.0) for z in (1.15, 1.21)], "red") for x in (-.6, 0, .6)]
def roof(R0, y0, R1, y1, lift, cols=4, rows=3):
    f = lambda u, v: V(u * (R0 + (R1 - R0) * v), y0 + (y1 - y0) * v ** 1.75 + lift * abs(u) ** 3 * (1 - v) ** 2, R0 + (R1 - R0) * v + .12 * lift * abs(u) ** 3 * (1 - v))
    for q in range(4):
        r = lambda p: V(p[0] * C(q * pi / 2) + p[2] * S(q * pi / 2), p[1], -p[0] * S(q * pi / 2) + p[2] * C(q * pi / 2)); o = r(V(0, 1, 1))
        for i in range(cols):
            u0, u1 = -1 + 2 * i / cols, -1 + 2 * (i + 1) / cols
            for j in range(rows): v0, v1 = j / rows, (j + 1) / rows; face([r(f(u0, v0)), r(f(u1, v0)), r(f(u1, v1)), r(f(u0, v1))], [spot("roof", .5 + .5 * u * (1 - .6 * v), 1 - v) for u, v in ((u0, v0), (u1, v0), (u1, v1), (u0, v1))], o, W * 1.18)
            face([r(f(u0, 0) - V(0, .12, .03)), r(f(u1, 0) - V(0, .12, .03)), r(f(u1, 0) + V(0, .02, .02)), r(f(u0, 0) + V(0, .02, .02))], [spot("gold", *z) for z in ((0, 1), (.3, 1), (.3, .6), (0, .6))], r(V(0, 0, 1)), W, METAL); face([r(f(u0, 0) - V(0, .12, .03)), r(f(u1, 0) - V(0, .12, .03)), r(V(0, y0 + .08, 0)), r(V(0, y0 + .08, 0))], [spot("red", *z) for z in ((0, .8), (1, .8), (.5, .2), (.5, .2))], (0, -1, 0), W * .7)
        c = [r(f(1, v)) + V(0, .04, 0) for v in (0, .33, .66, 1)]; tub([(p, .07) for p in c], "gold", 4, kind=METAL); spike(c[0], unit(c[0] - c[1] + V(0, .28, 0)), .42, .07, "gold", n=4); ball(c[0] - V(0, .30, 0) + unit(c[0] * V(1, 0, 1)) * -.1, .09, "red", n=5, m=2, kind=MATTE)
roof(2.35, 2.62, .85, 3.55, .50); lathe(4, [(1.02, 3.50), (1.02, 3.92)], "red", 2, turn=.5); roof(1.45, 3.88, .10, 4.75, .42, 2, 3); lathe(6, [(.16, 4.70), (.20, 4.82), (.09, 4.92), (.15, 5.05), (.10, 5.18), (.0, 5.42)], "gold", kind=METAL)
done("pavilion", .8, .68)
loft(path([((0, .42, -1.75), .10, .06), ((0, .30, -1.45), .42, .26), ((0, .24, -.7), .66, .34), ((0, .24, .3), .68, .36), ((0, .30, 1.05), .46, .34), ((0, .52, 1.45), .20, .28)], 8), "feather", col=W * 1.3)
tub([((0, .52, 1.25), .30), ((0, .92, 1.66), .21), ((0, 1.42, 1.60), .155), ((0, 1.92, 1.32), .135), ((0, 2.32, 1.30), .13), ((0, 2.52, 1.52), .165), ((0, 2.47, 1.74), .14), ((0, 2.40, 1.86), .09)], "feather", 7, col=W * 1.45); lathe(6, [(.17, 0), (.18, .05), (.15, .09)], "gold", kind=METAL, at=(0, 1.88, 1.33))
hull([(x, y, z) for x, y, z in ((-.10, 2.52, 1.80), (.10, 2.52, 1.80), (-.09, 2.34, 1.82), (.09, 2.34, 1.82), (-.045, 2.30, 2.18), (.045, 2.30, 2.18), (0, 2.38, 2.16))], "red", col=W * 1.4)
for s in (1, -1): ball((s * .135, 2.53, 1.62), .042, "gold", n=5, m=2); spike((s * .05, 2.66, 1.45), (s * .3, .8, -.5), .28, .05, "gold", n=3)
for s in (1, -1):                                                              # raised wings are the sides of the boat: three rows of long feathers with gold tips
    for row, (y, l, z0, n) in enumerate(((.42, 1.25, .78, 6), (.60, 1.0, .72, 5), (.74, .72, .60, 4))):
        for k in range(n): p = V(s * (.66 + .05 * row), y, z0 - .30 * k); d = V(s * .24, .30 + .13 * k, -1); frond(p, d, l * (.8 + .10 * k), .20, "feather", (s, 0, 0), -.16, W * (1.3 + .35 * row))
    tub([((s * .55, .50, .95), .05), ((s * .78, .72, .5), .06), ((s * .80, .74, -.5), .05)], "gold", 4, kind=METAL)
for k in range(5): frond((0, .46, -1.45), (.32 * (k - 2), .75, -.9), .85, .18, "feather", (1, 0, 0), -.2, W * 1.5)
stone(-.44, .44, .46, .60, -.75, .25, "dark", c=.05, col=W * 1.6); done("swan", .6, .74)
for k in range(2): R.seed(50 + k); lump((0, .12, 0), (.62, .42 + .2 * k, .5), "stone", 11, col=W * 1.25); lump((.52 - k, .02, .2), (.34, .25, .3), "stone", 9, col=W * 1.05); done(f"rock{k}", .3, .7)

exec(TAIL.replace('"kit.blend"', '"veila_kit.blend"').replace("granite_warden/kit/make_kit.py", "veil_empress/kit/veila_kit.py").replace("GraniteModels", "VeilAModels").replace("The Granite Warden's solid things", "The solid things of the first nine newer attacks of the Veil-Dancer Empress"))

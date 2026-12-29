"""Models the solid things of the Void Fletcher's attacks in Blender: the eye (two heavy lids with gold lashes, hood, inside, needle and stitch), the dragonfish out of the deep sky (skull, jaw, lure, spine, rib, fin), the obelisk arrow with its blunt star, the eight-pointed star and the ray of its flower,
the hare, the archer fish and the fox, the spider with her jointed legs, the spool, the bottle and its stopper, a clod of turf. Unwraps them onto magic_kit_fletcher.png, bakes the soft shade of joints into the corners' colours, saves kit.blend beside this file and writes FletcherModels.java (drawn by Props.thing).
  <python with bpy> make_kit.py <FletcherModels.java to write> <magic_kit_fletcher.png>
The small modelling helpers (hull, loft, skin) and the export are the shared ones of granite_warden/kit/make_kit.py (read, not changed). Blocks. Creatures: y up, they look along +z. Things that fly on a string (arrows, fish): y along the shaft, the point is up, their back looks along +z."""
import math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
src = open(os.path.join(HERE, "../../granite_warden/kit/make_kit.py"), encoding="utf8").read(); a, b = src.index("# ================================================================== the lion"), src.index("# ------------------------------------------------------------------ into Blender")
TAIL = src[b:]; exec(src[:a].replace("HERE = os.path.dirname(os.path.abspath(__file__)); ", ""))
def tub(rows, cell, sides=5, **q): loft(path([(c, r, r) for c, r in rows], sides), cell, **q)
def face(f, uv, want, col=W, kind=MATTE):
    """one face whose outside looks along `want`"""
    f = [V(p) for p in f]; n = np.cross(f[2] - f[0], f[3] - f[1])
    if n @ V(want) < 0: f, uv, col = [f[i] for i in (1, 0, 3, 2)], [uv[i] for i in (1, 0, 3, 2)], (col if np.ndim(col[0]) == 0 else [col[i] for i in (1, 0, 3, 2)])
    quad(f, uv, col, kind)
def spot(cell, u, v): x, y, w, h = AT[cell]; return x + .25 + (w - .5) * min(1, max(0, u)), y + .25 + (h - .5) * min(1, max(0, v))
def lathe(n, rows, cell, rep=1, col=W, kind=MATTE, out=1, v=None, turn=0.):
    """a turned piece of n sides round y through (radius, height) rows; the picture goes `rep` times round it, folded back so that no seam shows"""
    for i, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        v0, v1 = v[i] if v else (0, 1); fold = lambda k: 1 - abs(((k * 2 * rep / n) % 2) - 1)
        for k in range(n):
            a0, a1 = T * (k + turn) / n, T * (k + 1 + turn) / n; q = lambda a, r, y: V(math.sin(a) * r, y, math.cos(a) * r); m = (a0 + a1) / 2; u0, u1 = fold(k), fold(k + 1)
            face([q(a0, r0, y0), q(a1, r0, y0), q(a1, r1, y1), q(a0, r1, y1)], [spot(cell, u, 1 - z) for u, z in ((u0, v0), (u1, v0), (u1, v1), (u0, v1))], V(math.sin(m) * (y1 - y0), -(r1 - r0), math.cos(m) * (y1 - y0)) * out, col, kind)
def octa(c, r, cell, col=W, kind=GEM, s=(1, 1, 1)): hull([V(c) + V(d) * r * V(s) for d in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))], cell, col, kind)
def spike(c, d, l, w, cell, col=W, kind=GEM, n=4, turn=.5, flat=1., ref=(.3, .2, .93)):
    """a long pointed facet stone that stands on c along d; every side is one face with the picture from foot to point"""
    d = unit(V(d)); x = unit(np.cross(d, V(ref))); y = np.cross(d, x) * flat; c = V(c); q = [c + (x * math.cos(T * (j + turn) / n) + y * math.sin(T * (j + turn) / n)) * w for j in range(n)]; t = c + d * l
    for j in range(n): k = (j + 1) % n; face([q[j], q[k], t, t], [spot(cell, *z) for z in ((.08, 1), (.92, 1), (.5, 0), (.5, 0))], (q[j] + q[k]) / 2 - c + d * .01, V(col) * (.84, 1.1, .96, 1.04, .88)[j % 5], kind)

# ================================================================== the eye, 10.8 wide, 6 high. Each lid is the slice of a ball drawn out sideways, thick, with a hem and lashes; it turns round the line from corner to corner. It looks along +z
A_, B_ = 5.4, 3.0; NS = 14
def on(s, th, r=1.): c = math.cos(s * math.pi / 2); return V(math.sin(s * math.pi / 2) * A_, math.sin(th) * B_ * c * r, math.cos(th) * B_ * c * r)
seam = lambda s: -math.radians(29) * math.cos(s * math.pi / 2)                                  # the line where they meet hangs a little, as on a sleeper
def lid(up, far, rows, thick, lashes, long_):
    g = 1 if up else -1; S = [-1 + 2 * i / NS for i in range(NS + 1)]; TH = lambda s, f: seam(s) + (math.radians(far) * g - seam(s)) * f
    fold = lambda f: 1 + thick * (1 if f < .02 else .55) + (.045 * math.sin(f * 15) if 0 < f < 1 else 0)          # soft folds of heavy cloth that run along it
    for s0, s1, i in zip(S, S[1:], range(NS)):
        for j in range(rows):
            f0, f1 = (j / rows) ** 1.3, ((j + 1) / rows) ** 1.3; p = [on(s0, TH(s0, f0), fold(f0)), on(s1, TH(s1, f0), fold(f0)), on(s1, TH(s1, f1), fold(f1)), on(s0, TH(s0, f1), fold(f1))]; m = on((s0 + s1) / 2, TH((s0 + s1) / 2, (f0 + f1) / 2)); face(p, [spot("cloth", (s + 1) / 2, 1 - .98 * f) for s, f in ((s0, f0), (s1, f0), (s1, f1), (s0, f1))], m, W * (1.05 if up else .88))
        p = [on(s0, seam(s0), 1 + thick), on(s1, seam(s1), 1 + thick), on(s1, seam(s1), .93), on(s0, seam(s0), .93)]; face(p, [spot("gold", u, v) for u, v in ((i % 4 / 4, 0), (i % 4 / 4 + .25, 0), (i % 4 / 4 + .25, .25), (i % 4 / 4, .25))], (0, -g, 0), W * 1.05, METAL)
        p = [on(s0, seam(s0), .93), on(s1, seam(s1), .93), on(s1, TH(s1, .5), .93), on(s0, TH(s0, .5), .93)]; face(p, [spot("lining", (s + 1) / 2, f) for s, f in ((s0, 0), (s1, 0), (s1, .6), (s0, .6))], -on((s0 + s1) / 2, seam(0)), W * .7)
    tub([(on(s, seam(s) + g * .012, 1 + thick * .8), .10 * math.cos(s * math.pi / 2) ** .5 + .02) for s in [-1 + 2 * i / 10 for i in range(11)]], "gold", 4, kind=METAL, col=W * 1.05)
    for i in range(lashes):                                                                     # lashes: they start on the hem and sweep out, down and to the sides
        s = -.80 + 1.60 * i / (lashes - 1); c = on(s, seam(s), 1.06); l = long_ * (.72 + .28 * math.cos(s * 1.5)) * (1.0 if i % 2 == 0 else .84); o = unit(V(s * 1.15, -.42, .95)); d = V(s * .62, -1.0, .10) if up else V(s * .5, -1., -.1); tub([(c, .135), (c + o * l * .34, .11), (c + o * l * .56 + d * l * .30, .072), (c + o * l * .66 + d * l * .72 + V(s * .2, 0, .14), .006)], "gold", 3, kind=METAL, caps=(False, False), col=W * 1.08)
lid(True, 96, 6, .075, 11, 2.35); done("lidup", .5, .72)
lid(False, 96, 3, .055, 8, .9); done("liddown", .5, .72)
for i in range(10):                                                                             # the hood behind: cloth outside
    for j in range(5): s0, s1 = -1 + .2 * i, -.8 + .2 * i; h0, h1 = [math.radians(92 + 176 * k / 5) for k in (j, j + 1)]; face([on(s0, h0, 1.04), on(s1, h0, 1.04), on(s1, h1, 1.04), on(s0, h1, 1.04)], [spot("cloth", (s + 1) / 2, .88 * k / 5) for s, k in ((s0, j), (s1, j), (s1, j + 1), (s0, j + 1))], on((s0 + s1) / 2, (h0 + h1) / 2), W * .8)
for s in (1, -1):                                                                               # both corners run out in a long gold thorn with a star in it
    spike((s * 5.1, 0, 0), (s, .10, 0), 1.75, .26, "gold", W, METAL); octa((s * 5.25, .02, .1), .36, "star", W, GEM, (1.2, 1, .8))
    for q in (1, -1): tub([((s * 5.0, 0, 0), .13), ((s * 5.7, q * .62, .1), .085), ((s * 6.5, q * .80, .1), .01)], "gold", 4, kind=METAL)
done("hood", .5, .72)
n = 24                                                                                          # what is inside: no white, only the fibres of the iris, from the pupil out to the corners
for i in range(n):
    a0, a1 = T * i / n, T * (i + 1) / n; R0 = (1.55, 2.05, 2.75, 5.2)
    def q(a, r): x, y = math.cos(a) * r, math.sin(a) * min(r, 2.62); w = max(0, 1 - (x / 5.4) ** 2 - (y / 2.72) ** 2); return V(x, y, math.sqrt(w) * 2.70)
    for j in range(3): fu = lambda k: 1 - abs(k / 6 % 2 - 1); face([q(a0, R0[j]), q(a1, R0[j]), q(a1, R0[j + 1]), q(a0, R0[j + 1])], [spot("iris", fu(k), v) for k, v in ((i, (0, .22, .62)[j]), (i + 1, (0, .22, .62)[j]), (i + 1, (.22, .62, 1)[j]), (i, (.22, .62, 1)[j]))], (0, 0, 1), W * (1.2, 1.1, .8)[j], MATTE)
done("iris", .1, 1.)
tub([((0, 0, 0), .006), ((0, .5, 0), .06), ((0, 1.7, 0), .085), ((0, 1.95, 0), .10), ((0, 2.2, 0), .10), ((0, 2.32, 0), .03)], "gold", 5, kind=METAL); octa((0, 2.02, 0), .17, "star", s=(1, .9, 1)); done("needle", .2, .85)
tub([((-.05, -.44, 0), .02), ((-.05, -.36, .16), .06), ((0, 0, .24), .075), ((.05, .36, .16), .06), ((.05, .44, 0), .02)], "thread", 4, col=W * 1.1); done("stitch", .2, .85)
for k in range(2):                                                                              # a clod torn out of the meadow
    g = np.random.RandomState(20 + k); top = [V(math.cos(T * j / 7) * g.uniform(.62, .95), .22 + g.uniform(-.03, .05), math.sin(T * j / 7) * g.uniform(.5, .8)) for j in range(7)]; low = [p * V(.62, 0, .62) + V(0, -.18 - .3 * g.rand(), 0) for p in top]; c = sum(top) / 7 + V(0, .06, 0); foot = V(.1, -.68, 0)
    for j in range(7): i = (j + 1) % 7; face([top[j], top[i], c, c], [spot("turf", .5 + .5 * p[0], .5 + .5 * p[2]) for p in (top[j], top[i], c, c)], (0, 1, 0), W * 1.25); face([low[j], low[i], top[i], top[j]], [spot("dirt", *z) for z in ((j % 2 * .5, 1), (j % 2 * .5 + .5, 1), (j % 2 * .5 + .5, 0), (j % 2 * .5, 0))], top[j] + top[i], W * 1.1); face([foot, foot, low[i], low[j]], [spot("dirt", *z) for z in ((.5, 1), (.5, 1), (1, .4), (0, .4))], low[j] + low[i] - V(0, .6, 0), W * .8)
    done(f"clod{k}", .2, .8)

# ================================================================== the dragonfish out of the deep sky (y forward, z its back). The skull: its hinge is the origin
rows = [((0, y, z), rx, rz) for y, rx, rz, z in ((-.30, .30, .26, .30), (-.05, .52, .46, .32), (.45, .70, .56, .34), (1.0, .60, .47, .32), (1.6, .42, .33, .27), (2.25, .30, .24, .25), (2.80, .22, .17, .30), (3.08, .07, .07, .38))]
loft(path(rows, 8, square=.35), "bone", k=14.)
for s in (1, -1):
    tub([((s * .34, -.35, .72), .02), ((s * .56, .15, .86), .12), ((s * .66, .62, .84), .13), ((s * .50, 1.20, .66), .10), ((s * .30, 1.75, .50), .03)], "bone", 5, col=W * 1.35)          # brow
    tub([((s * .60, -.05, .02), .10), ((s * .76, .55, -.10), .10), ((s * .62, 1.15, -.04), .09), ((s * .36, 1.9, .06), .03)], "bone", 5, col=W * 1.3)                                                                 # cheek bone
    c = V(s * .70, .60, .42); q = lambda t, r, o=0.: c + V(s * (.04 + o), math.cos(t) * r, math.sin(t) * r * .92); tub([(q(T * i / 8, .30), .055) for i in range(9)], "gold", 4, kind=METAL)                                                   # the eye: a gold ring, a black hole, a light deep in it
    for i in range(3): f = [q(T * j / 8 + .39, .29, .01) for j in (i, i + 1, 6 - i, 7 - i)]; face(f, [spot("ink", .5, .5)] * 4, (s, 0, 0))
    octa(c + V(s * .10, .04, 0), .125, "eye", W * 1.2, GEM, (.5, 1, 1))
    for y0, l, r in ((.95, .34, .055), (1.28, .66, .075), (1.62, .40, .055), (1.98, .86, .080), (2.34, .46, .055), (2.72, .74, .070)): x_ = float(np.interp(y0, [r[0][1] for r in rows], [r[1] for r in rows])) * .86; tub([((s * x_, y0, .10), r), ((s * (x_ + .07), y0 + .05, .10 - l * .5), r * .72), ((s * (x_ + .02), y0 - .06, .10 - l), .004)], "gold", 4, kind=METAL, caps=(False, False), col=W * 1.1)
    tub([((s * .36, -.20, .55), .12), ((s * .62, -.75, .82), .08), ((s * .80, -1.35, .98), .006)], "bone", 4, col=W * 1.4)
tub([((0, .1, .78), .13), ((0, -.55, 1.18), .09), ((0, -1.30, 1.45), .006)], "bone", 4, col=W * 1.4)
for i in range(5): octa((0, .25 + .42 * i, .93 - .13 * i), .07, "star", s=(.8, 1.2, .7))        # a row of small lights over its back
done("skull", .45, .62)
for s in (1, -1):
    tub([((s * .58, -.15, .06), .12), ((s * .60, .55, -.16), .15), ((s * .48, 1.40, -.24), .13), ((s * .30, 2.40, -.14), .115), ((s * .10, 3.20, .12), .10), ((0, 3.42, .26), .05)], "bone", 5, col=W * 1.15)
    for y0, l, r in ((.70, .36, .055), (1.12, .72, .078), (1.55, .44, .055), (2.02, .98, .085), (2.46, .52, .060), (2.86, 1.12, .085), (3.20, .5, .055)): x_ = float(np.interp(y0, (-.15, .55, 1.4, 2.4, 3.2, 3.42), (.58, .60, .48, .30, .10, 0))); z_ = float(np.interp(y0, (-.15, .55, 1.4, 2.4, 3.2, 3.42), (.06, -.16, -.24, -.14, .12, .26))); tub([((s * x_, y0, z_), r), ((s * (x_ + .08), y0 + .06, z_ + l * .5), r * .72), ((s * (x_ + .03), y0 - .08, z_ + l), .004)], "gold", 4, kind=METAL, caps=(False, False), col=W * 1.1)
    for i in range(4): y0 = [.2, .9, 1.7, 2.6]; f = [V(0, y0[min(3, i + 1)] if i < 3 else 3.2, -.34 if i < 3 else 0), V(0, y0[i], -.40)] ; g_ = [V(s * np.interp(y, (0, .55, 1.4, 2.4, 3.2), (.58, .60, .48, .30, .10)), y, np.interp(y, (0, .55, 1.4, 2.4, 3.2), (.0, -.16, -.24, -.14, .10))) for y in (f[1][1], f[0][1])]; quad([f[1], g_[0], g_[1], f[0]], [spot("lining", *z) for z in ((0, .2 * i), (1, .2 * i), (1, .2 * i + .2), (0, .2 * i + .2))], W * .75, LEAF)
done("jaw", .45, .62)
tub([((0, 0, 0), .095), ((0, .45, .75), .08), ((0, 1.35, 1.32), .065), ((0, 2.40, 1.36), .055), ((0, 3.10, .92), .05), ((0, 3.32, .52), .04)], "bone", 5, col=W * 1.4); [octa((0, y, z), .085, "gold", W, METAL) for y, z in ((.45, .75), (1.35, 1.32), (2.40, 1.36), (3.10, .92))]
for k in range(3): a = T * k / 3 + .5; tub([((math.cos(a) * r, 3.36 + .3 * math.sin(a) * r, .50 - z), h) for r, z, h in ((.05, 0, .045), (.34, .14, .04), (.40, .46, .03), (.24, .72, .004))], "gold", 4, kind=METAL)
done("lure", .2, .8)                                                                             # the sun hangs in its claw at (0, 3.36, .06)
tub([((0, -.05, 0), .075), ((0, 1.2, 0), .075), ((0, 3.2, .04), .12), ((0, 5.3, .10), .17)], "bone", 5, col=W * 1.1); tub([((0, -.08, 0), .10), ((0, .02, 0), .10)], "gold", 5, kind=METAL)
for i in range(9): y = 1.15 + .49 * i; r = .13 + .020 * i; h = .30 + .055 * i * (1 if i < 7 else .8); hull([(x * r, y + dy, z * r) for x, z in ((1, .4), (-1, .4), (.7, -1), (-.7, -1)) for dy in (-.10, .10)] + [(0, y - .16 - .03 * i, h + .10)], "bone", W * 1.3)
for i in range(3): y = 1.6 + 1.25 * i; octa((0, y, .20 + .05 * i), .075, "star")
done("spine", .3, .7)
tub([((.04, 0, .02), .080), ((.56, 0, .12), .115), ((.92, 0, -.38), .10), ((.84, 0, -.98), .075), ((.40, 0, -1.34), .014)], "bone", 4, caps=(False, False), col=W * 1.25); done("rib", .2, .85)
for k in range(2):                                                                              # a fin of its tail: a skin between two spines
    s = 1 if k == 0 else -1; P0, P1, P2, P3 = V(0, .95, .06), V(0, .25, 1.05), V(0, -.62, 1.25), V(0, .12, .06); c = V(.0, .0, .0); quad([P3, P2, P1, P0], [spot("vane", *z) for z in ((0, 0), (0, 1), (.9, 1), (1, 0))], W, LEAF); tub([(P0, .05), (P1, .035), (P1 + V(0, -.2, .1), .004)], "bone", 3, col=W * 1.5); tub([(P3, .05), (P2, .03), (P2 + V(0, -.2, .1), .004)], "bone", 3, col=W * 1.5); break
done("fin", .1, .9)

# ================================================================== the dark star arrow: a splinter broken out of a black obelisk, cracked, five long; for a head a star with blunt arms
g = np.random.RandomState(5); ring = lambda y, r, n=5: [V(math.cos(T * j / n + .3) * r * (1.18 if j % 2 else .86), y + (g.rand() - .5) * .10, math.sin(T * j / n + .3) * r * (1.1 if j % 3 else .8)) for j in range(n)]
loft([ring(-.02, .055), ring(.55, .11), ring(1.35, .21), ring(2.3, .32), ring(3.3, .41), ring(4.1, .46), ring(4.72, .30)], "obel", W * 1.25, GEM, axis=None, k=18.)
for y, r in ((.62, .16), (4.22, .50)): lathe(6, [(r * .92, y - .08), (r * 1.08, y), (r * .92, y + .08)], "gold", 2, W, METAL)
for a, y, l, r in ((.4, 1.6, .85, .10), (2.3, 2.3, .7, .11), (4.1, 2.9, .95, .13), (5.4, 1.9, .6, .09), (1.3, 3.2, .7, .12)): d = V(math.cos(a), 0, math.sin(a)); spike(d * (.05 + .06 * y), d * .55 + V(0, -1, 0), l, r, "obel", W * 1.35, GEM)          # long chips that stand off it, pointing back
c = V(0, 4.92, 0); hull([c + unit(V(x, y, z)) * .46 for x in (-1, 1) for y in (-1, 1) for z in (-1, 1)] + [c + V(d) * .50 for d in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))], "obel", W * 1.3, GEM)
for i in range(9):                                                                              # nine blunt arms, as thick as a fist, the one in front the longest
    d = V(0, 1, 0) if i == 0 else unit(V(math.cos(T * i / 4), (.75 if i % 2 else -.32) if i < 5 else (.25), math.sin(T * i / 4))) if i < 5 else unit(V(math.cos(T * (i + .5) / 4), .22 if i % 2 else .02, math.sin(T * (i + .5) / 4))); l = .98 if i == 0 else .86 if i > 4 else .80; x = unit(np.cross(d, V(.3, .2, .93))); y_ = np.cross(d, x); q = lambda h, r: [c + d * h + (x * u + y_ * v) * r for u, v in ((1, 0), (0, 1), (-1, 0), (0, -1))]; hull(q(.28, .27) + q(l, .135), "obel", W * 1.45, GEM); hull(q(l * .97, .15) + q(l + .10, .10), "gold", W * 1.05, METAL)
done("obelisk", .3, .72)
for k in range(1): quad([V(0, -.05, .06), V(0, -.55, .62), V(0, .25, .55), V(0, .85, .08)], [spot("vane", *z) for z in ((0, 0), (0, 1), (.8, 1), (1, 0))], W, LEAF)
done("vane", .1, 1.)

# ================================================================== the star: a small heart, eight long facet points of different length, the longest looks forward (y)
c = V(0, 0, 0); pts = [((0, 1, 0), 1.75, .30), ((0, -1, 0), .95, .26), ((1, .10, 0), 1.10, .27), ((-1, .22, 0), .86, .25), ((0, .16, 1), 1.22, .27), ((0, .02, -1), .92, .25), ((.75, .55, .72), .66, .21), ((-.72, -.45, -.74), .60, .21), ((-.72, .5, .70), .52, .2), ((.72, -.5, -.70), .56, .2)]
for d, l, w in pts: spike(V(d) * .06, d, l, w, "star", W, GEM, ref=(.21, .4, .89))
for d, l, w in pts[:6]: octa(unit(V(d)) * l * .30 , .001 + .0, "gold") if False else None
hull([unit(V(x, y, z)) * .31 for x in (-1, 1) for y in (-1, 1) for z in (-1, 1)], "sun", W, GEM); done("star8", .25, .8)
q = [V(math.cos(T * j / 4) * .30, .62, math.sin(T * j / 4) * .17) for j in range(4)]; tip, foot = V(0, 2.3, 0), V(0, 0, 0)       # a thick ray: narrow foot, a waist, a long point
for j in range(4): k = (j + 1) % 4; m = q[j] + q[k] - V(0, 1.24, 0); face([foot, foot, q[k], q[j]], [spot("ray", *z) for z in ((.5, 1), (.5, 1), (1, .7), (0, .7))], m, W * (1, .86, .95, .9)[j], GEM); face([q[j], q[k], tip, tip], [spot("ray", *z) for z in ((0, .7), (1, .7), (.5, 0), (.5, 0))], m, W * (1.05, .86, .98, .9)[j], GEM)
done("ray", .2, .9)

# ================================================================== three animals of the sky out of dark night glass. y up, they look along +z; gold stars sit in their joints
def joint(*at, r=.085): [octa(p, r, "eye", W * 1.1, GEM) for p in at]
GL = W * 1.25
loft(path([((0, .08, -.86), .06, .07), ((0, .10, -.70), .24, .26), ((0, .13, -.40), .31, .36), ((0, .10, -.02), .27, .29), ((0, .10, .30), .22, .25), ((0, .22, .52), .15, .17)], 8, square=.2), "glass", GL, GEM)          # the hare: a round rump, a slim chest
loft(path([((0, .26, .44), .10, .13), ((0, .38, .60), .19, .19), ((0, .37, .80), .17, .17), ((0, .31, .99), .10, .10), ((0, .29, 1.07), .04, .04)], 8), "glass", GL * 1.1, GEM); octa((0, .33, 1.08), .045, "gold", W, METAL)
lump((0, .30, -.88), .15, "star", 12); joint((.31, .12, -.42), (-.31, .12, -.42), (.22, .06, .28), (-.22, .06, .28), r=.095); joint((.165, .42, .80), (-.165, .42, .80), r=.05); joint((0, .47, -.35), (0, .38, .05), r=.06); done("hare", .3, .75)
hull([(x, y, z) for x, y, z in ((-.05, 0, .04), (.05, 0, .04), (0, 0, -.06), (-.11, .42, -.05), (.11, .42, -.05), (0, .42, -.12), (-.08, .75, -.13), (.08, .75, -.13), (0, .98, -.20), (0, .5, .02))], "glass", GL * 1.15, GEM); face([V(-.035, .10, .055), V(.035, .10, .055), V(.05, .66, -.045), V(-.05, .66, -.045)], [spot("lining", *z) for z in ((0, 1), (1, 1), (1, 0), (0, 0))], (0, .2, 1), W * 1.2); done("ear", .1, .9)
loft(path([((0, .06, -.02), .13, .16), ((0, -.16, .10), .13, .15), ((0, -.34, .02), .075, .085), ((0, -.44, -.20), .055, .055), ((0, -.52, -.16), .06, .045), ((0, -.55, .10), .05, .035)], 4), "glass", GL, GEM); joint((0, -.40, -.18), r=.06); done("hind", .15, .85)
loft(path([((0, .06, 0), .085, .10), ((0, -.24, .03), .062, .066), ((0, -.50, -.02), .05, .05), ((0, -.58, .06), .055, .045)], 4), "glass", GL, GEM); joint((0, -.24, .03), r=.055); done("fore", .15, .85)
# the archer fish: high, thin, a straight back up to a pointed mouth; dark bars, a fin like a sail far behind
loft(path([((0, 0, -.72), .05, .13), ((0, .0, -.45), .11, .30), ((0, -.02, -.10), .17, .46), ((0, .0, .25), .17, .42), ((0, .06, .58), .12, .26), ((0, .12, .84), .06, .10), ((0, .14, .96), .03, .04)], 8), "glass", GL, GEM)
hull([(0, y, z) for y, z in ((.36, .05), (.72, -.38), (.55, -.62), (.22, -.62))] + [(s * .03, .32, z) for s in (1, -1) for z in (.0, -.5)], "lining", W * 1.1, GEM); hull([(0, y, z) for y, z in ((-.40, .0), (-.70, -.40), (-.20, -.60))] + [(s * .03, -.36, z) for s in (1, -1) for z in (.0, -.45)], "lining", W * 1.1, GEM)
for z, h in ((.28, .40), (-.02, .42), (-.32, .32)): hull([(s * x, y, z + d) for s in (1, -1) for x, y in ((.182, .04), (.10, h * .95), (.13, -h * .3)) for d in (-.05, .05)], "ink", W, GEM)
joint((.135, .13, .60), (-.135, .13, .60), r=.085); joint((0, .74, -.40), (0, -.72, -.42), (0, .0, -.74), r=.06); done("fish", .3, .75)
hull([(0, 0, .06), (.03, .06, 0), (-.03, .06, 0), (.03, -.06, 0), (-.03, -.06, 0), (0, .46, -.42), (0, .30, -.50), (0, -.42, -.42), (0, -.28, -.50), (0, 0, -.26)], "lining", W * 1.2, GEM); joint((0, .44, -.42), (0, -.40, -.42), r=.05); done("tailfin", .1, .9)
# the fox: long and low, a sharp face with a ruff, big ears, thin legs, a tail as long as itself
loft(path([((0, .10, -.80), .07, .08), ((0, .12, -.62), .20, .21), ((0, .12, -.25), .20, .22), ((0, .10, .15), .23, .27), ((0, .16, .42), .20, .24), ((0, .28, .58), .13, .15)], 8, square=.2), "glass", GL, GEM)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.12, .58, .62), (.26, .40, .66), (.15, .22, .66), (.10, .50, .88), (.13, .34, .90), (.05, .39, 1.14), (.05, .32, 1.16), (.06, .26, .92))], "glass", GL * 1.15, GEM); octa((0, .37, 1.19), .05, "gold", W, METAL)
for s in (1, -1): hull([(s * x, y, z) for x, y, z in ((.05, .54, .64), (.21, .50, .62), (.12, .50, .74), (.19, .88, .58), (.17, .60, .56))], "glass", GL * 1.2, GEM); face([V(s * .09, .56, .725), V(s * .17, .54, .70), V(s * .185, .80, .62), V(s * .17, .80, .62)], [spot("star", *z) for z in ((.2, 1), (.8, 1), (.6, .2), (.4, .2))], (0, .3, 1)); hull([(s * x, y, z) for x, y, z in ((.24, .42, .68), (.30, .30, .58), (.17, .16, .62), (.16, .30, .80))], "star", W, GEM)
joint((.115, .46, .90), (-.115, .46, .90), r=.05); joint((.20, .10, -.58), (-.20, .10, -.58), (.23, .08, .22), (-.23, .08, .22), r=.09); joint((0, .36, -.45), (0, .38, .05), r=.06); done("fox", .3, .75)
loft(path([((0, .05, 0), .08, .11), ((0, -.26, .05), .06, .075), ((0, -.44, -.06), .045, .05), ((0, -.68, -.02), .042, .042), ((0, -.75, .07), .055, .035)], 4), "glass", GL, GEM); joint((0, -.44, -.06), r=.055); done("leg", .15, .85)
loft(path([((0, 0, 0), .07, .07), ((0, .03, -.22), .15, .15), ((0, .05, -.52), .21, .21), ((0, .10, -.80), .17, .17)], 7), "glass", GL * 1.1, GEM); loft(path([((0, .10, -.79), .175, .175), ((0, .16, -.98), .10, .10), ((0, .22, -1.16), .01, .01)], 7), "star", W, GEM); done("brush", .2, .85)

# ================================================================== the weaver: a broad body of night glass with a gold rim, eight gold eyes, fangs; a thigh and a shin for each leg (y along them)
n = 10; rows = [(0, .72), (.55, .66), (1.02, .38), (1.22, .04), (1.05, -.24), (.55, -.42), (0, -.48)]
for (r0, y0), (r1, y1) in zip(rows, rows[1:]):
    for k in range(n): a0, a1 = T * k / n, T * (k + 1) / n; q = lambda a, r, y: V(math.sin(a) * r, y, math.cos(a) * r - .55); f = [q(a0, r1, y1), q(a1, r1, y1), q(a1, r0, y0), q(a0, r0, y0)]; face(f, [spot("spider", .5 + p[0] / 2.5, .5 + (p[2] + .55) / 2.5) for p in f], (f[0] + f[2]) / 2 - V(0, .1, -.55), W * (1.3 if y1 > 0 else .9), GEM)
tub([(V(math.sin(T * i / 10) * 1.24, .03, math.cos(T * i / 10) * 1.24 - .55), .085) for i in range(11)], "gold", 4, kind=METAL)
loft(path([((0, .05, .50), .42, .30), ((0, .08, .82), .56, .38), ((0, .06, 1.20), .46, .32), ((0, .02, 1.48), .22, .18)], 8), "glass", W * 1.35, GEM)
for s in (1, -1):
    for x, y, z, r in ((.16, .30, 1.34, .13), (.36, .24, 1.22, .095), (.10, .12, 1.52, .065), (.44, .10, 1.10, .06)): octa((s * x, y, z), r, "eye", W * 1.2)
    tub([((s * .13, -.05, 1.42), .10), ((s * .20, -.26, 1.60), .085), ((s * .12, -.62, 1.52), .005)], "gold", 5, kind=METAL)
octa((0, .10, -1.80), .16, "gold", W, METAL, (1, 1, 1.6)); done("weaver", .4, .7)
tub([((0, 0, 0), .14), ((0, .9, 0), .20), ((0, 2.5, 0), .15), ((0, 2.9, 0), .12)], "glass", 5, col=W * 1.5, kind=GEM); lathe(5, [(.12, 2.76), (.23, 2.94), (.05, 3.14)], "gold", 2, W, METAL); done("thigh", .2, .85)
tub([((0, 0, 0), .13), ((0, 1.0, 0), .17), ((0, 2.7, 0), .11), ((0, 4.6, 0), .008)], "glass", 5, col=W * 1.5, kind=GEM, caps=(True, False)); done("shin", .2, .9)
# ================================================================== small arrow with nothing at its point; the spool of void silk; the bottle of blown glass and its stopper (their y = the way the arrow flies)
tub([((0, 0, 0), .032), ((0, 1.25, 0), .036)], "glass", 5, col=W * 1.5); tub([((0, -.03, 0), .045), ((0, .05, 0), .045)], "gold", 5, kind=METAL)
for k in range(3): a = T * k / 3; o = V(math.sin(a), 0, math.cos(a)); quad([o * .03 + V(0, .06, 0), o * .17 + V(0, -.02, 0), o * .16 + V(0, .30, 0), o * .03 + V(0, .46, 0)], [spot("vane", *z) for z in ((0, 0), (0, 1), (.8, 1), (1, 0))], W, LEAF)
done("shaft", .1, .9)
lathe(8, [(.0, -.30), (.24, -.30), (.24, -.23), (.12, -.21)], "gold", 2, W, METAL); lathe(8, [(.12, .21), (.24, .23), (.24, .30), (.0, .30)], "gold", 2, W, METAL); lathe(8, [(.14, -.22), (.21, -.10), (.21, .10), (.14, .22)], "spool", 2, W); spike((0, .30, 0), (0, 1, 0), .34, .09, "gold", W, METAL); done("spool", .15, .85)
R_ = [(0, 0), (.44, .0), (.62, .10), (.70, .42), (.64, .82), (.40, 1.10), (.19, 1.28), (.17, 1.62), (.25, 1.66), (.25, 1.78), (.16, 1.80)]; lathe(12, R_, "bottle", 1, W * 1.1, GEM, v=[(0, .05), (.05, .12), (.12, .35), (.35, .6), (.6, .75), (.75, .85), (.85, .95), (.95, .97), (.97, 1), (.9, 1)])
lathe(12, [(.16, 1.80), (.13, 1.55), (.13, 1.2)], "ink", 1, W, MATTE, -1); [face([V(math.sin(T * j / 8) * .13, 1.42, math.cos(T * j / 8) * .13) for j in (i, i + 1, 6 - i, 7 - i)], [spot("ink", .5, .5)] * 4, (0, 1, 0)) for i in range(3)]; lathe(8, [(.20, 1.24), (.235, 1.30), (.20, 1.37)], "gold", 2, W, METAL)
for s in (1, -1):                                                                               # a gold star blown into its belly, on both sides
    for i in range(6): a = T * i / 6; c = V(0, .46, s * .69); d = V(math.sin(a), math.cos(a) * .95, 0); x = V(d[1], -d[0], 0) * .055; face([c - x + V(0, 0, s * .02), c + x + V(0, 0, s * .02), c + d * .27 - V(0, 0, s * .05), c + d * .27 - V(0, 0, s * .05)], [spot("gold", *z) for z in ((0, .3), (.2, .3), (.1, 0), (.1, 0))], (0, 0, s), W * 1.15, METAL)
done("bottle", .3, .8)
lathe(8, [(0, -.24), (.105, -.24), (.13, 0), (.27, .03), (.27, .12), (.12, .15)], "gold", 2, W, METAL); hull([unit(V(math.cos(T * j / 6) * math.cos(b), math.sin(b), math.sin(T * j / 6) * math.cos(b))) * .23 + V(0, .33, 0) for j in range(6) for b in (-.5, .5)] + [V(0, .58, 0)], "gold", W * 1.1, METAL); done("stopper", .15, .85)
g = np.random.RandomState(3); lump((0, 0, 0), 1., "sun", 26, k=5.); done("sun", .1, 1.)
TAIL = TAIL.replace("The Granite Warden's solid things", "The Void Fletcher's solid things").replace("granite_warden/kit", "void_fletcher/kit").replace("GraniteModels", "FletcherModels")
exec(TAIL)

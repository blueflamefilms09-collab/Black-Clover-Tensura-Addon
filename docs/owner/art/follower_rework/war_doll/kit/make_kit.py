"""Models the solid things of the War-Doll Seraph's attacks in Blender: the crown wheel of the halo and its blades, the glass heart in its cage, the shell plates, the pocket-knife blades on their arms, the organ, the locking rings, the ruined window, the six great wings.
Unwraps them onto magic_kit_doll.png, bakes the soft shade of joints into the corners' colours, saves kit.blend beside this file and writes DollModels.java (drawn by DollMoves.show).
  <python with bpy> make_kit.py <DollModels.java to write> <magic_kit_doll.png>
Blocks, y up. The modelling helpers (hull, loft, path, stone) and the export are those of granite_warden/kit/make_kit.py (read, not changed)."""
import os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
src = open(os.path.join(HERE, "../../granite_warden/kit/make_kit.py"), encoding="utf8").read(); a, b = src.index("import base64"), src.index("# ================================================================== the lion"); exec(src[a:b])
END = src[src.index("# ------------------------------------------------------------------ into Blender"):].replace("GraniteModels", "DollModels").replace("Granite Warden", "War-Doll Seraph").replace("granite_warden", "war_doll").replace("Props#thing", "DollMoves")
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
def edge(rows, cell, h, kind=METAL, back=None, tip=0.):
    """a ground blade along +z: rows of (z, left x, right x), thickest in the middle; the picture's top is the point"""
    L = rows[-1][0] - rows[0][0]; X = max(abs(v) for r in rows for v in r[1:]); st = []
    for i, (z, a, b) in enumerate(rows): m = a + (b - a) * .30; k = h * (1 if i < len(rows) - 1 else .0) * (.75 if i == 0 else 1 - .45 * i / len(rows)); st.append((V(a, 0, z), V(m, k, z), V(b, 0, z), V(m, -k, z), 1 - (z - rows[0][0]) / L))
    for p, q in zip(st, st[1:]):
        mid = sum(p[:4]) / 8 + sum(q[:4]) / 8
        for i, j, u0, u1, c in ((0, 1, .0, .235, cell), (1, 2, .235, 1, cell), (0, 3, 0, .235, back or cell), (3, 2, .235, 1, back or cell)): out([p[i], p[j], q[j], q[i]], [at(c, u0, p[4]), at(c, u1, p[4]), at(c, u1, q[4]), at(c, u0, q[4])], mid, W, kind)
    p = st[0]; out([p[0], p[1], p[2], p[3]], box("gold", 0, .2, .3, .8), V(0, 0, rows[0][0] + 1), W, METAL)
def slab(x0, x1, y0, y1, z0, z1, cell, c=.04, **q): stone(x0, x1, y0, y1, z0, z1, cell, c, **q)
def arcbox(r0, r1, y0, y1, a0, a1, n, cells, kinds=(METAL, METAL, METAL, METAL), rep=1., ends=False):
    """a piece of a ring: cells for its outside, inside, top and foot, the picture `rep` times along it"""
    P = lambda r, y, a: V(math.sin(a) * r, y, math.cos(a) * r)
    for i in range(n):
        a, b = a0 + (a1 - a0) * i / n, a0 + (a1 - a0) * (i + 1) / n; u0 = rep * i / n % 1; u1 = min(1, u0 + rep / n); mid = P((r0 + r1) / 2, (y0 + y1) / 2, (a + b) / 2)
        for f, c, k in (([P(r1, y0, a), P(r1, y0, b), P(r1, y1, b), P(r1, y1, a)], cells[0], kinds[0]), ([P(r0, y0, a), P(r0, y0, b), P(r0, y1, b), P(r0, y1, a)], cells[1], kinds[1]), ([P(r0, y1, a), P(r0, y1, b), P(r1, y1, b), P(r1, y1, a)], cells[2], kinds[2]), ([P(r0, y0, a), P(r0, y0, b), P(r1, y0, b), P(r1, y0, a)], cells[3], kinds[3])):
            if c: out(f, [at(c, u0, 1), at(c, u1, 1), at(c, u1, 0), at(c, u0, 0)], mid, W, k)
    if ends:
        for a, s in ((a0, -1), (a1, 1)): out([P(r0, y0, a), P(r1, y0, a), P(r1, y1, a), P(r0, y1, a)], box("gold", 0, 0, .3, 1), P((r0 + r1) / 2, (y0 + y1) / 2, a - s * .2), W, METAL)

# ================================================================== the halo as a crown wheel: one eighth of it (radius 5, its middle at 0, this piece round +z)
E8 = T / 16
arcbox(4.62, 5.0, -.32, .32, -E8, E8, 4, ("prayer", "plate", None, None), rep=1.0)
arcbox(4.55, 5.10, .32, .50, -E8, E8, 4, ("rim", "gold", "gold", "gold"), rep=1.0); arcbox(4.55, 5.10, -.50, -.32, -E8, E8, 4, ("rim", "gold", "gold", "gold"), rep=1.0)
for a, h, w in ((0, 1.25, .34), (-E8 * .62, .62, .2), (E8 * .62, .62, .2)):          # its crown: a tall blade between two small ones
    s, c = math.sin(a), math.cos(a); P = lambda x, y, d: V(s * (4.83 + d) + c * x, y, c * (4.83 + d) - s * x); y0 = .48; pts = [(0, y0, 0), (w, y0 + h * .32, 0), (0, y0 + h, 0), (-w, y0 + h * .32, 0)]
    for d in (.13, -.13):
        for i in range(4): out([P(*pts[i]), P(*pts[(i + 1) % 4]), P(0, y0 + h * .34, d), P(0, y0 + h * .34, d)], [at("blade", .3, .5), at("blade", .95, .45), at("blade", .6, .1), at("blade", .6, .1)] if h > 1 else box("gold", 0, 0, .3, .5), P(0, y0 + h * .34, -d), W, METAL)
hull([V(0, -.42 - .22, 4.83) + V(*v) * .22 for v in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1.6, 0), (0, 0, 1), (0, 0, -1))], "ice", kind=GEM)
done("wheel", .3, .7)
# a blade of the halo, 3.6 long, hung on a gold ring at its butt; point at z 3.6
edge([(0, -.16, .18), (.42, -.34, .40), (1.7, -.30, .50), (2.75, -.12, .46), (3.6, .30, .32)], "blade", .17); lathe([(.15, -.34), (.25, -.24), (.25, -.02), (.14, .10)], "gold", 6, axis="z", kind=METAL); hull([V(0, 0, .52) + V(*v) for v in ((.17, .10, 0), (-.13, .10, 0), (0, .10, .26), (0, .10, -.18), (.03, .22, .02), (.17, -.10, 0), (-.13, -.10, 0), (0, -.10, .26), (0, -.10, -.18), (.03, -.22, .02))], "ice", kind=GEM)
done("sword", .25, .75)

# ================================================================== the core: a heart of ice glass, about 2 wide, in a cage of gold with four valves
OUTL = ((.0, .50), (.20, .88), (.52, 1.08), (.88, .96), (1.12, .58), (1.06, .10), (.74, -.46), (.36, -.90), (0, -1.26))
def half(s): return [V(s * x * .97, y * .97, z) for x, y, z in [(x, y, z * (.16 + .30 * (0 < i < 7))) for i, (x, y) in enumerate(OUTL) for z in (1, -1)] + [(.50, .56, .60), (.50, .56, -.60), (.44, .02, .58), (.44, .02, -.58), (.0, .10, .50), (0, .10, -.50), (0, -.55, .36), (0, -.55, -.36)]]
for s in (1, -1): hull(half(s), "heart", k=30, kind=GEM, tint=.12)
done("heart", .3, .85)
# the cage follows its outline, so a heart stays a heart: a thick gold rim, a rib over its front and back, a belt; a foot with a drop of ice, four valves with wheels
for s in (1, -1): loft(path([(V(s * x * 1.03, y * 1.03, 0), .085, .13) for x, y in OUTL], 4), "gold", kind=METAL)
for s in (1, -1): loft(path([(V(0, y, s * z), .06, .06) for y, z in ((.52, .12), (.40, .46), (.10, .60), (-.52, .46), (-1.0, .22), (-1.26, .05))], 4), "gold", kind=METAL); loft(path([(V(x, .10 + .02 * abs(x), s * z), .05, .06) for x, z in ((-1.12, .0), (-.86, .48), (-.44, .66), (0, .60), (.44, .66), (.86, .48), (1.12, 0))], 4), "gold", kind=METAL)
lathe([(.10, -1.62), (.24, -1.42), (.20, -1.26), (.08, -1.18)], "gold", 6, kind=METAL); hull([V(0, -1.84, 0) + V(*v) * .2 for v in ((1, 0, 0), (-1, 0, 0), (0, 1.3, 0), (0, -1.7, 0), (0, 0, 1), (0, 0, -1))], "ice", kind=GEM)
for a, b, c, d in ((V(.52, 1.0, 0), V(.56, 1.42, 0), V(.78, 1.66, 0), V(1.10, 1.62, 0)), (V(-.52, 1.0, 0), V(-.56, 1.42, 0), V(-.78, 1.66, 0), V(-1.10, 1.62, 0)), (V(0, .5, .10), V(0, 1.30, .14), V(0, 1.62, .42), V(0, 1.60, .80)), (V(0, .5, -.10), V(0, 1.30, -.14), V(0, 1.62, -.42), V(0, 1.60, -.80))):
    loft(path([(a, .15, .15), (b, .14, .14), (c, .13, .13), (d, .13, .13)], 6), "steel", kind=METAL); u = unit(d - c); loft(path([(d - u * .08, .19, .19), (d + u * .06, .19, .19)], 6), "gold", kind=METAL); lathe([(.04, 0), (.04, .22)], "gold", 4, at=c + V(0, .08, 0), kind=METAL, caps=(False, False)); lathe([(.18, .20), (.18, .27)], "gold", 6, at=c + V(0, .08, 0), kind=METAL)
done("cage", .3, .65)
# the mouth of a glass pipe over an ally: a gold bell flower that opens down (its throat at 0, y down to -.55)
lathe([(.13, .28), (.18, .05), (.24, -.10)], "gold", 8, kind=METAL, caps=(True, False)); wrap([(.24, -.10, 0), (.34, -.24, 1)], "prayer", 8, 1, METAL); lathe([(.34, -.24), (.62, -.50), (.70, -.52)], "porc", 8, kind=METAL, caps=(False, False)); wrap([(.70, -.52, 0), (.66, -.60, 1)], "gold", 8, 1, METAL); lathe([(.60, -.55), (.18, -.2)], "ice", 8, kind=GEM, caps=(False, True)); done("mouth", .3, .7)
# a plate of the shell: a sixth of an egg, 1.7 high at radius 1.25, bent both ways, with a hem
def plate_(r, y0, y1, half_, n=3, m=3, thick=.09):
    f = lambda i, j, d: (lambda a, y, b: V(math.sin(a) * (r * b + d), y, math.cos(a) * (r * b + d)))(-half_ + 2 * half_ * i / n, y0 + (y1 - y0) * j / m, (.84, 1.0, .96, .62)[j]); mid = V(0, (y0 + y1) / 2, r * .5)
    for i in range(n):
        for j in range(m):
            out([f(i, j, thick), f(i + 1, j, thick), f(i + 1, j + 1, thick), f(i, j + 1, thick)], [at("shell", (i + a) / n, 1 - (j + b) / m) for a, b in ((0, 0), (1, 0), (1, 1), (0, 1))], mid * 0 + V(0, (y0 + y1) / 2, 0), W, METAL); g = [f(i, j, 0), f(i + 1, j, 0), f(i + 1, j + 1, 0), f(i, j + 1, 0)]; n_ = np.cross(g[2] - g[0], g[3] - g[1]); g = g if n_ @ (V(0, (y0 + y1) / 2, 0) - g[0]) > 0 else [g[k] for k in (1, 0, 3, 2)]; quad(g, box("enamel", i / n, j / m, (i + 1) / n, (j + 1) / m), W * .8)
    for i in range(n):
        for j, s in ((0, 1), (m, -1)): out([f(i, j, 0), f(i + 1, j, 0), f(i + 1, j, thick), f(i, j, thick)], box("gold", 0, .1, .3, .4), f(i, j, .05) + V(0, s, 0), W, METAL)
    for j in range(m):
        for i in (0, n): out([f(i, j, 0), f(i, j + 1, 0), f(i, j + 1, thick), f(i, j, thick)], box("gold", 0, .1, .3, .4), f(1.5, j, 0), W, METAL)
plate_(1.25, .1, 1.95, T / 13.2); done("shell", .3, .8)

# ================================================================== Halo Blade Orbit: a navy arm with two joints (along +z, 1.5 long), a pocket knife: its handle is a piece of the halo (part 0), the blade folds out of it (part 1, joint at z .95)
loft(path([((0, 0, 0), .10, .10), ((0, .10, .7), .085, .085)], 4), "navy", k=20); lathe([(.15, -.12), (.15, .12)], "gold", 6, axis="x", at=(0, .10, .75), kind=METAL); loft(path([((0, .10, .8), .085, .085), ((0, 0, 1.5), .07, .07)], 4), "navy", k=20); lathe([(.13, -.10), (.13, .10)], "gold", 6, axis="x", at=(0, 0, 0), kind=METAL); lathe([(.12, -.09), (.12, .09)], "gold", 6, axis="x", at=(0, 0, 1.5), kind=METAL); done("arm", .2, .75)
hull([V(x, y, z) for x, z in ((-.20, 0), (.20, .04), (.24, .9), (-.16, .98), (-.24, .5)) for y in (.10, -.10)], "plate", k=48, kind=METAL); hull([V(x, y, z) for x, z in ((.18, -.02), (.31, .06), (.33, .92), (.22, .96)) for y in (.13, -.13)], "gold", kind=METAL); lathe([(.14, -.17), (.14, .17)], "ice", 6, at=(0, 0, .93), kind=GEM)
part = 1; edge([(.95, -.16, .16), (1.3, -.30, .28), (2.1, -.24, .34), (2.95, .18, .20)], "blade", .12); done("knife", .2, .75)

# ================================================================== Glaive Sweep: an organ pipe (3.2 high, its mouth to +z), white and gold; a piece of the case under it; one blade of the opened halberd
for nme, cell in (("pipew", "pipew"), ("pipeg", "pipeg")):
    lathe([(.07, 0), (.23, .62)], "gold" if cell == "pipew" else "navy", 8, kind=METAL, caps=(False, False)); wrap([(.23, .62, .97), (.23, 3.10, .04), (.265, 3.2, 0)], cell, 8, 1, METAL); lathe([(.20, 3.19), (.17, 2.9)], "hole", 8, caps=(False, True)); hull([V(x, y, z) for x, y, z in ((-.15, .72, .20), (.15, .72, .20), (0, 1.12, .20), (-.15, .72, .30), (.15, .72, .30), (0, 1.12, .24))], "hole"); hull([V(x, y, z) for x in (-.19, .19) for y, z in ((.62, .19), (.70, .19), (.66, .37))], "gold", kind=METAL); done(nme, .25, .7)
slab(-.42, .42, 0, .16, -.34, .40, "gold", .03, kind=METAL); slab(-.40, .40, .16, .62, -.30, .34, "enamel", .02, k=39); slab(-.44, .44, .62, .78, -.36, .42, "gold", .03, kind=METAL); done("chest", .25, .7)
edge([(0, -.05, .07), (.35, -.10, .16), (1.1, -.07, .22), (1.75, .10, .12)], "blade", .06); done("fin", .15, .8)

# ================================================================== Halo Ring Throw: half of a locking ring (inside radius .78, closes at x 0; its hinge at +x), its lock, the key
arcbox(.80, 1.0, -.17, .17, 0, math.pi, 6, ("prayer", "navy", "gold", "gold"), (METAL, MATTE, METAL, METAL), rep=1.5, ends=True)
for i in range(6):                                             # teeth like a gear
    a = math.pi * (i + .5) / 6; s, c = math.sin(a), math.cos(a); hull([V(s * r + c * x, y, c * r - s * x) for r, w, h in ((.98, .13, .15), (1.17, .075, .10)) for x in (w, -w) for y in (h, -h)], "gold", kind=METAL)
done("collar", .2, .7)
hull([V(x, y, z) for x, y in ((-.24, -.28), (.24, -.28), (.27, .10), (.14, .30), (-.14, .30), (-.27, .10)) for z in (0, .12)], "gold", kind=METAL); quad([V(-.22, -.26, .125), V(.22, -.26, .125), V(.22, .22, .125), V(-.22, .22, .125)], box("lock", 0, 0, 1, 1), W, METAL); done("lock", .2, .8)
lathe([(.035, .0), (.035, .55)], "gold", 5, axis="z", kind=METAL); arcs = [(V(math.cos(a) * .15, math.sin(a) * .15, .68), .035, .035) for a in np.linspace(0, T, 7)]; loft(path(arcs[:-1] + [arcs[-1]], 4), "gold", kind=METAL, caps=(False, False)); slab(-.03, .03, -.16, 0, .04, .10, "gold", .01, kind=METAL); slab(-.03, .03, -.12, 0, .14, .19, "gold", .01, kind=METAL); done("key", .15, .8)

# ================================================================== Cathedral Light: the ruined window, 4.8 wide and 7.4 high, faces +z. Parts: 0 stone, 1 glass
def masonry(x0, x1, y0, y1, z0, z1, cell="stone", **q): slab(x0, x1, y0, y1, z0, z1, cell, .05, k=14, **q)
masonry(-2.75, -1.65, 0, .5, -.62, .62); masonry(1.65, 2.75, 0, .5, -.62, .62); masonry(-1.7, 1.7, 0, .95, -.42, .42); masonry(-1.8, 1.8, .95, 1.15, -.52, .52, "dstone")
for s, tops in ((-1, (.5, 2.3, 4.1)), (1, (.5, 2.1, 3.7))):
    for y0, y1 in zip(tops, tops[1:]): masonry(*sorted((s * 1.72, s * 2.55)), y0, y1, -.42, .42)
    hull([V(s * x, y, z) for x in (1.62, 2.66) for y in (tops[-1], tops[-1] + .26) for z in (-.52, .52)], "dstone"); lathe([(.17, 1.15), (.17, tops[-1])], "stone", 6, at=(s * 1.62, 0, .36), k=14)
arc = lambda s, k, r: V(-s * 1.70 + s * math.cos(k) * r, 4.15 + math.sin(k) * r * 1.02, 0)      # each side of the pointed arch is a piece of a circle round the other side's foot
def rib(s, k0, k1, r0, r1, z, cell="stone", kk=14):
    a, b, c, d = arc(s, k0, r0), arc(s, k0, r1), arc(s, k1, r1), arc(s, k1, r0); hull([p + V(0, 0, q) for p in (a, b, c, d) for q in (z, -z)], cell, k=kk)
K = math.acos(1.70 / 3.40)
for i in range(5): rib(-1, K * i / 5, K * (i + 1) / 5 - .012, 3.42, 4.25, .42); rib(-1, K * i / 5, K * (i + 1) / 5 - .012, 3.30, 3.46, .24, "dstone")
for i in range(2): rib(1, K * i / 5 - .08 * (1 - i), K * (i + 1) / 5 - .012, 3.42, 4.25, .42); rib(1, K * i / 5 - .08 * (1 - i), K * (i + 1) / 5 - .012, 3.30, 3.46, .24, "dstone")          # its right shoulder has broken away
hull([V(x, y, z) for x, y in ((-.20, 7.02), (.42, 7.16), (.30, 7.5), (0, 7.72), (-.32, 7.55)) for z in (.42, -.36)], "stone", k=14)
for x in (-.57, .57): masonry(x - .07, x + .07, 1.1, 4.7, -.16, .16, "dstone")
masonry(-1.68, 1.68, 4.18, 4.34, -.16, .16, "dstone")
part = 1
def pane(pts, cell, uv):
    p = [V(x, y, .03) for x, y in pts]; quad(p, uv, W, GLOW); p = [V(x, y, -.03) for x, y in pts]; quad([p[i] for i in (1, 0, 3, 2)], [uv[i] for i in (1, 0, 3, 2)], W, GLOW)
for i, (x0, x1, c) in enumerate(((-1.66, -.64, "lancb"), (-.50, .50, "lancg"), (.64, 1.66, "lancb"))): pane([(x0, 1.15), (x1, 1.15), (x1, 2.7), (x0, 2.7)], c, [at(c, *q) for q in ((0, 1), (1, 1), (1, .5), (0, .5))]); pane([(x0, 2.7), (x1, 2.7), (x1, 4.2), (x0, 4.2)], c, [at(c, *q) for q in ((0, .5), (1, .5), (1, 0), (0, 0))])
ctr, R_ = V(0, 5.32), 1.06                                      # the rose in the arch, with stone round it and small panes in the corners
for i in range(8):
    a0, a1 = T * (i + .5) / 8, T * (i + 1.5) / 8; q = lambda a, r: (ctr[0] + math.cos(a) * r, ctr[1] + math.sin(a) * r); w = lambda a, r: at("rose", .5 + .49 * r * math.cos(a), .5 - .49 * r * math.sin(a)); pane([q(a0, R_ * .0), q(a0, R_), q(a1, R_), q(a1, R_ * .0)], "rose", [w(a0, 0), w(a0, 1), w(a1, 1), w(a1, 0)])
pane([(-1.55, 4.34), (-.75, 4.34), (-.95, 4.95), (-1.42, 5.1)], "panes", [at("panes", *q) for q in ((0, .5), (.4, .5), (.35, .2), (.05, .15))]); pane([(.75, 4.34), (1.55, 4.34), (1.42, 5.1), (.95, 4.95)], "panes", [at("panes", *q) for q in ((.5, .5), (.95, .5), (.9, .15), (.6, .2))])
part = 0
for i in range(10): a0, a1 = T * i / 10, T * (i + 1) / 10; hull([V(ctr[0] + math.cos(a) * r, ctr[1] + math.sin(a) * r, z) for a in (a0, a1) for r in (1.04, 1.22) for z in (.15, -.15)], "dstone", k=14)
done("window", .5, .6)
hull([V(x, y, z) for x, y, z in ((-.32, -.22, -.26), (.30, -.24, -.24), (.34, -.20, .24), (-.28, -.25, .26), (-.30, .20, -.22), (.18, .25, -.26), (.32, .12, .20), (-.24, .24, .24))], "stone", k=14); done("block", .2, .8)

# ================================================================== Six-Wing Tempest: the arm of a great wing along +z (upper 1.2, elbow, fore 1.5), and one of its sword feathers (3 long, along +z)
loft(path([((0, 0, 0), .20, .20), ((0, .05, .55), .26, .24), ((0, 0, 1.15), .19, .19)], 6), "porc", kind=METAL, k=24); lathe([(.24, -.26), (.29, -.18), (.29, .18), (.24, .26)], "gold", 8, axis="y", at=(0, 0, 1.25), kind=METAL); lathe([(.14, .26), (.14, .33)], "ice", 6, at=(0, 0, 1.25), kind=GEM); lathe([(.14, -.33), (.14, -.26)], "ice", 6, at=(0, 0, 1.25), kind=GEM)
loft(path([((0, 0, 1.4), .17, .19), ((0, .04, 1.9), .20, .21), ((0, 0, 2.7), .08, .10)], 6), "plate", kind=METAL, k=40); lathe([(.23, 0), (.23, .14)], "gold", 6, axis="z", kind=METAL); done("limb", .3, .7)
def feather(L, w, cell, back, h):
    st = [(z * L, w * k, h * j) for z, k, j in ((0, .30, 1), (.12, .85, 1), (.55, 1.0, .9), (.84, .72, .6), (1, .02, 0))]
    for (z0, w0, h0), (z1, w1, h1) in zip(st, st[1:]):
        for s in (1, -1):
            for y, c in ((1, cell), (-1, back)): out([V(0, y * h0, z0), V(s * w0, 0, z0), V(s * w1, 0, z1), V(0, y * h1, z1)], [at(c, .5, 1 - z0 / L), at(c, .5 + .5 * s * w0 / w, 1 - z0 / L), at(c, .5 + .5 * s * w1 / w, 1 - z1 / L), at(c, .5, 1 - z1 / L)], V(0, 0, (z0 + z1) / 2), W, METAL)
feather(3.0, .30, "quill", "back", .075); done("plume", .1, .8)
exec(END)

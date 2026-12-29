"""Models the solid things of the Runebound Scholar's attacks in Blender: the great quill, a cover, spine and clasp of a book, the inkwell, the wrought bracket, the tassel, the paper castle (tower, gate house, flag) and the paper dragon.
Bakes the soft shade of corners into the corners' colours, saves runebound_kit.blend beside this file and writes the meshes as RuneboundModels.java.
  <python with bpy> models.py <RuneboundModels.java to write> <magic_kit_runebound.png>       (the way of sparkwright/kit/models.py)
Blocks, y up. The corners of a face: the lower edge first (0, 1), then the upper one (2, 3), so Props.java can cut it at any height."""
import base64, gzip, math, os, struct, sys
import bpy, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); tau = 2 * math.pi
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v))
MATTE, METAL, GEM, GLOW = range(4); FINE = 8
AT = dict(leather=(0, 0, 48, 64), inner=(48, 0, 48, 64), gold=(96, 0, 32, 16), chased=(96, 16, 32, 16), silk=(96, 32, 16, 32), pages=(112, 32, 16, 16), glass=(112, 48, 16, 16), vane=(0, 64, 16, 32), written=(16, 64, 48, 48), blank=(64, 64, 48, 48), brick=(112, 64, 16, 32), roof=(112, 96, 16, 16), window=(0, 96, 16, 16), gate=(0, 112, 16, 16), paper=(16, 112, 16, 16), scale=(32, 112, 32, 16), wing=(64, 112, 16, 16), eye=(80, 112, 8, 8), white=(88, 112, 8, 8), lilac=(80, 120, 16, 8), ink=(96, 112, 16, 16), nib=(112, 112, 16, 16))
Q, MODELS = [], {}
def cell(n, u0=0, v0=0, u1=1, v1=1):
    x, y, w, h = AT[n]; s = .3; X = lambda u: x + s + (w - 2 * s) * u; Y = lambda v: y + s + (h - 2 * s) * v; return [(X(u0), Y(v1)), (X(u1), Y(v1)), (X(u1), Y(v0)), (X(u0), Y(v0))]
def face(p, uv, out, kind=METAL, col=1.):
    """the corners in any winding: turned so that the outside is outside, the lower edge stays the first"""
    p = [V(x) for x in p]; uv = cell(uv) if isinstance(uv, str) else list(uv); c = [V(1, 1, 1) * col] * 4 if np.ndim(col) == 0 else [V(x) for x in col]
    if np.cross(p[2] - p[0], p[3] - p[1]) @ V(out) < 0: p, uv, c = ([x[i] for i in (1, 0, 3, 2)] for x in (p, uv, c))
    Q.append((p, uv, c, 0, kind))
def hoop(n, rows, tex, kind=METAL, turn=.5, inner=False, c=(0, 0), reach=None, fine=0):
    """turned piece of n sides through (radius, height) rows"""
    for i, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        for k in range(n):
            a, b = tau * (k + turn) / n, tau * (k + 1 + turn) / n; q = lambda g, r, y: V(c[0] + math.cos(g) * r, y, c[1] + math.sin(g) * r); m = (a + b) / 2; o = V(math.cos(m) * (y1 - y0), r0 - r1, math.sin(m) * (y1 - y0)) if y1 != y0 else V(0, 1 if r1 < r0 else -1, 0)
            t = tex[i] if isinstance(tex, (list, tuple)) else tex; u = (k % 2) * .5; h = reach or 1; face([q(a, r0, y0), q(b, r0, y0), q(b, r1, y1), q(a, r1, y1)], cell(t, u, 0, u + .5, h), -o if inner else o, kind + fine)
def lid(n, r, y, tex, up=1, turn=.5, whole=False, kind=METAL):
    """an even plate of n (even) corners, in strips"""
    p = [V(math.cos(tau * (k + turn) / n) * r, y, math.sin(tau * (k + turn) / n) * r) for k in range(n)]; x, z, w, h = AT[tex]; uv = lambda v: (x + w * (.5 + .49 * v[0] / r), z + h * (.5 + .49 * v[2] / r))
    for i in range(n // 2 - 1): f = [p[i], p[i + 1], p[n - 2 - i], p[n - 1 - i]]; face(f, [uv(v) for v in f], (0, up, 0), kind)
def done(name): MODELS[name] = list(Q); Q.clear()

def slab(lo, hi, tex, side=None, kind=MATTE, bevel=0., skip="", fine=0, uv=None):
    """a box; bevel draws its +z and -z sides in. tex for z sides, side for the other four"""
    x0, y0, z0 = lo; x1, y1, z1 = hi; b = bevel; zm0, zm1 = z0 + b, z1 - b
    P = lambda x, y, z: V(x, y, z)
    f = {"Z": ([P(x0 + b, y0 + b, z1), P(x1 - b, y0 + b, z1), P(x1 - b, y1 - b, z1), P(x0 + b, y1 - b, z1)], (0, 0, 1)), "z": ([P(x1 - b, y0 + b, z0), P(x0 + b, y0 + b, z0), P(x0 + b, y1 - b, z0), P(x1 - b, y1 - b, z0)], (0, 0, -1)),
         "X": ([P(x1, y0, zm0), P(x1, y0, zm1), P(x1, y1, zm1), P(x1, y1, zm0)], (1, 0, 0)), "x": ([P(x0, y0, zm0), P(x0, y0, zm1), P(x0, y1, zm1), P(x0, y1, zm0)], (-1, 0, 0)), "Y": ([P(x0, y1, zm0), P(x1, y1, zm0), P(x1, y1, zm1), P(x0, y1, zm1)], (0, 1, 0)), "y": ([P(x0, y0, zm0), P(x1, y0, zm0), P(x1, y0, zm1), P(x0, y0, zm1)], (0, -1, 0))}
    for k, (p, o) in f.items():
        if k not in skip: face(p, uv if uv and k in "zZ" else tex if k in "zZ" else (side or tex), o, kind + fine)
    if b:
        for z, zm, s in ((z1, zm1, 1), (z0, zm0, -1)):
            if ("Z" if s > 0 else "z") in skip: continue
            for p, o in (([P(x0, y0, zm), P(x1, y0, zm), P(x1 - b, y0 + b, z), P(x0 + b, y0 + b, z)], (0, -1, s)), ([P(x0 + b, y1 - b, z), P(x1 - b, y1 - b, z), P(x1, y1, zm), P(x0, y1, zm)], (0, 1, s)), ([P(x0, y0, zm), P(x0 + b, y0 + b, z), P(x0 + b, y1 - b, z), P(x0, y1, zm)], (-1, 0, s)), ([P(x1 - b, y0 + b, z), P(x1, y0, zm), P(x1, y1, zm), P(x1 - b, y1 - b, z)], (1, 0, s))): face(p, side or tex, o, kind + fine)
def sweep(path, half, thick, tex, sides=8, kind=METAL, plane=V(0, 0, 1)):
    """a forged bar along the path: its width half[i] lies in the plane, thick[i] across it"""
    n = len(path); path = [V(p) for p in path]; T = [unit(path[min(i + 1, n - 1)] - path[max(i - 1, 0)]) for i in range(n)]; O = [unit(np.cross(t, plane)) for t in T]
    at = lambda i, k: path[i] + O[i] * math.cos(tau * (k + .5) / sides) * half[i] * 1.08 + plane * math.sin(tau * (k + .5) / sides) * thick[i] * 1.08
    for i in range(n - 1):
        for k in range(sides):
            m = tau * (k + 1) / sides; o = (O[i] + O[i + 1]) / 2 * math.cos(m) * thick[i] + plane * math.sin(m) * max(half[i], half[i + 1]); f = [at(i, k), at(i, k + 1), at(i + 1, k + 1), at(i + 1, k)]; f = f if f[0][1] + f[1][1] <= f[2][1] + f[3][1] else [f[3], f[2], f[1], f[0]]
            v = .08 + .84 * (.5 - .5 * math.sin(m)); face(f, cell(tex, (i % 4) / 4, max(0, v - .1), (i % 4) / 4 + .25, min(1, v + .1)), o, kind)

# ---- the great quill, 5.2 long, its nib at y = 0. The feather bends towards +x
bow = lambda y: .46 * max(0, (y - 1.75) / 3.45) ** 2.0
hoop(6, ((.001, 0), (.055, .22), (.125, .58), (.10, .86), (.075, .98)), "nib")
for s in (-1, 1): face([V(-.012, .04, s * .034), V(.012, .04, s * .034), V(.020, .60, s * .118), V(-.020, .60, s * .118)], "ink", (0, 0, s), MATTE); face([V(-.034, .60, s * .118), V(.034, .60, s * .118), V(.030, .68, s * .112), V(-.030, .68, s * .112)], "ink", (0, 0, s), MATTE)
hoop(8, ((.07, .94), (.15, .98), (.15, 1.06), (.085, 1.10)), "chased"); hoop(6, ((.085, 1.08), (.10, 1.38), (.085, 1.68)), "silk", MATTE); hoop(8, ((.08, 1.64), (.135, 1.68), (.135, 1.75), (.05, 1.80)), "gold")
R = [(V(bow(y), y, 0), .052 * (1 - .8 * (y - 1.78) / 3.3)) for y in np.linspace(1.78, 5.12, 8)]; sweep([p for p, _ in R], [w for _, w in R], [w for _, w in R], "paper", 4)
wide = lambda f: (.10 + .60 * math.sin(math.pi * min(1, f * 1.02) ** .62) ** .8) * (1 - .55 * f ** 6); n = 9
for s in (-1, 1):                                              # each side: nine locks of barbs that lie over each other like roof tiles, thick at the shaft, a sharp edge outside
    for i in range(n):
        f0, f1 = i / n, (i + 1) / n; y0, y1 = 1.95 + 3.0 * f0, 1.95 + 3.0 * f1 + .05; w0, w1 = wide(f0 + .02) * (.62 if s < 0 else .80), wide(f1) * (.86 if s < 0 else 1.0); lift = .30
        a, b = V(bow(y0), y0, 0), V(bow(y1), y1, 0); c, d = V(bow(y1) + s * w1, y1 + lift, -.05), V(bow(y0) + s * w0 * .92, y0 + lift * .86, -.05); u0, u1 = .02, .98; X, Y, W, HH = AT["vane"]; uv = [(X + .4, Y + HH * (1 - f0) - .4), (X + W * .97, Y + HH * (1 - f0) - .4), (X + W * .97, Y + HH * (1 - f1) + .4), (X + .4, Y + HH * (1 - f1) + .4)]
        for z, o in ((.038, 1), (-.038, -1)): q = V(0, 0, z); face([a + q, d, c, b + q], uv, (0, 0, o), MATTE)
        face([a + V(0, 0, -.038), d, d, a + V(0, 0, .038)], "vane", (0, -1, 0), MATTE, .8) if i == 0 else None
face([V(bow(4.9), 4.95, .02), V(bow(4.9) + .22, 5.2, 0), V(bow(5.2) + .20, 5.62, 0), V(bow(5.2) - .06, 5.22, 0)], "vane", (0, 0, 1), MATTE); face([V(bow(4.9), 4.95, -.02), V(bow(4.9) + .22, 5.2, 0), V(bow(5.2) + .20, 5.62, 0), V(bow(5.2) - .06, 5.22, 0)], "vane", (0, 0, -1), MATTE); done("quill")

# ---- a cover, 3 wide and 4 high: hinge at x = 0, leather towards +z, endpaper towards -z
W, H, T = 3., 4., .085
slab((0, 0, -T), (W, H, T), "leather", "gold", MATTE, .03, "zZ"); face([V(.03, .03, T), V(W - .03, .03, T), V(W - .03, H - .03, T), V(.03, H - .03, T)], "leather", (0, 0, 1), MATTE); face([V(.03, .03, -T), V(W - .03, .03, -T), V(W - .03, H - .03, -T), V(.03, H - .03, -T)], "inner", (0, 0, -1), MATTE)
for y, s in ((0, 1), (H, -1)):                                 # gold caps over the two outer corners, with a slanted inner edge
    p = [(W + .05, y - .05 * s), (W + .05, y + .92 * s), (W - .26, y + .92 * s), (W - .80, y + .34 * s), (W - .80, y - .05 * s)]
    for z in (1, -1):
        q = lambda i, d=.055: V(p[i][0], p[i][1], z * (T + d)); g = lambda i: (AT["gold"][0] + 1 + (W + .05 - p[i][0]) * 14, AT["gold"][1] + 2 + abs(p[i][1] - y) * 9)
        for c in ((0, 1, 2, 3), (0, 3, 4, 4)): f = [q(i) for i in c]; k = sorted(range(4), key=lambda i: f[i][1]); face(f if f[0][1] + f[1][1] <= f[2][1] + f[3][1] else f[2:] + f[:2], [g(i) for i in (c if f[0][1] + f[1][1] <= f[2][1] + f[3][1] else c[2:] + c[:2])], (0, 0, z), METAL)
        for i in (1, 2, 3): a, b = q(i), q((i + 1) % 5); e = lambda v: V(v[0], v[1], z * T); m = (a + b) / 2 - V(W - .3, y + .3 * s, 0); face([e(a), e(b), b, a], "chased", V(m[0], m[1], 0), METAL, .85)
    for i in (0, 4): a, b = p[i], p[(i + 1) % 5]; o = (1, 0, 0) if i == 0 else (0, -s, 0); face([V(*a, -T - .055), V(*b, -T - .055), V(*b, T + .055), V(*a, T + .055)] if i == 0 else [V(*a, -T - .055), V(*b, -T - .055), V(*b, T + .055), V(*a, T + .055)], "gold", o, METAL)
for r0, r1, z0, z1, t in ((.50, .42, T, T + .09, "chased"), (.42, .30, T + .09, T + .13, "gold"), (.24, .001, T + .10, T + .26, "lilac")):      # the boss in the middle: a gold ring and a cut stone
    for k in range(8):
        a, b = tau * (k + .5) / 8, tau * (k + 1.5) / 8; q = lambda g, r, z: V(W / 2 + math.cos(g) * r, H / 2 + math.sin(g) * r * 1.15, z); f = [q(a, r0, z0), q(b, r0, z0), q(b, r1, z1), q(a, r1, z1)]; m = (a + b) / 2; face(f, cell(t, (k % 4) / 4, .1, (k % 4) / 4 + .25, .8), (math.cos(m) * .5, math.sin(m) * .5, 1), GEM if t == "lilac" else METAL, (.62, .85, 1, .8)[k % 4] if t == "lilac" else 1.)
done("cover")
# ---- the spine, 4 high, round towards +z, with five raised bands; it spans x -.34 .. .34
def arch(r, d, y0, y1, tex, kind, n=6, caps=False):
    for k in range(n):
        a, b = math.pi * k / n, math.pi * (k + 1) / n; q = lambda g, y: V(-math.cos(g) * r, y, math.sin(g) * d); m = (a + b) / 2; face([q(a, y0), q(b, y0), q(b, y1), q(a, y1)], cell(tex, k / n, 0, (k + 1) / n, 1), (-math.cos(m), 0, math.sin(m)), kind)
        if caps:
            for y, s in ((y0, -1), (y1, 1)): p = lambda g, z: V(-math.cos(g) * r * z, y, math.sin(g) * d * z); face([p(a, .82), p(b, .82), p(b, 1), p(a, 1)], "gold", (0, s, 0), kind)
arch(.34, .30, 0, 4, "leather", MATTE)
for y in (.10, .95, 2.0, 3.05, 3.90): arch(.40, .37, y - .10, y + .10, "chased", METAL, 6, True)
done("spine")
# ---- the clasp: a strap of silk and leather over the gap, a lock plate with a stone. Middle at 0 1 0, it looks to +z
slab((-.62, .78, -.03), (.62, 1.22, .03), "chased", "gold", METAL, .015); slab((-.30, .62, .02), (.30, 1.38, .13), "gold", "chased", METAL, .05); [slab((x - .09, .70, -.05), (x + .09, 1.30, .08), "gold", "chased", METAL, .03) for x in (-.60, .60)]
for k in range(6): a, b = tau * k / 6, tau * (k + 1) / 6; face([V(math.cos(a) * .17, 1 + math.sin(a) * .22, .13), V(math.cos(b) * .17, 1 + math.sin(b) * .22, .13), V(0, 1, .26), V(0, 1, .26)], "lilac", (math.cos((a + b) / 2), math.sin((a + b) / 2), 1), GEM, (.65, .85, 1)[k % 3])
done("clasp")
# ---- the inkwell, .62 high: eight-sided glass in gold, dark ink at its mouth
hoop(8, ((.27, 0), (.34, .05), (.34, .10)), "chased"); hoop(8, ((.32, .10), (.36, .22), (.30, .38), (.17, .45)), "glass", GEM); hoop(8, ((.16, .43), (.23, .47), (.23, .54), (.17, .60)), "gold"); lid(8, .17, .575, "ink"); lid(8, .27, 0, "gold", -1); done("inkwell")

# ---- the bracket, 3 high: a wrought curly brace whose point looks to -x (the left one of a pair). Four hammered sides, swells like a pen stroke, its ends rolled in
P = [(.80, .13), (.62, .05), (.36, .10), (.17, .34), (.12, .78), (.09, 1.16), (-.08, 1.38), (-.42, 1.5)]; Wd = [.03, .085, .11, .15, .19, .185, .14, .015]
sweep([V(x, y, 0) for x, y in P + [(x, 3 - y) for x, y in P[-2::-1]]], Wd + Wd[-2::-1], [.8 * v + .05 for v in Wd + Wd[-2::-1]], "gold", 4)
for y in (.62, 2.38): slab((-.12, y - .08, -.25), (.38, y + .08, .25), "chased", "gold", METAL, 0)
done("brace")
# ---- the tassel, 1 long, hangs from y = 1
hoop(6, ((.03, .92), (.10, .97), (.03, 1.02)), "chased"); hoop(8, ((.05, .70), (.13, .78), (.12, .88), (.04, .95)), "gold"); hoop(8, ((.21, 0), (.17, .35), (.10, .66), (.12, .74)), "nib"); lid(8, .21, 0, "chased", -1); done("tassel")

# ---- the paper castle. Everything is folded card: cream, inked masonry, violet roofs, a white cut edge
def walls(x0, x1, z0, z1, y0, y1, tex="brick", rep=1., skip=""):
    X, Y, w_, h_ = AT[tex]
    for k, (a, b, o) in {"Z": (V(x0, 0, z1), V(x1, 0, z1), (0, 0, 1)), "X": (V(x1, 0, z1), V(x1, 0, z0), (1, 0, 0)), "z": (V(x1, 0, z0), V(x0, 0, z0), (0, 0, -1)), "x": (V(x0, 0, z0), V(x0, 0, z1), (-1, 0, 0))}.items():
        if k in skip: continue
        l = np.linalg.norm(b - a); u = min(1, l * rep); v = min(1, (y1 - y0) * rep / 2); face([a + V(0, y0, 0), b + V(0, y0, 0), b + V(0, y1, 0), a + V(0, y1, 0)], cell(tex, 0, 1 - v, u, 1), o, MATTE, .94 if k in "xX" else 1.)
def merlons(x0, x1, z, y, n, h=.20, d=.07):
    s = (x1 - x0) / (2 * n - 1)
    for i in range(n): a = x0 + 2 * i * s; slab((a, y, z - d), (a + s, y + h, z + d), "paper", "paper", MATTE, 0, "y")
def roofing(x0, x1, z0, z1, y0, y1, over=.12, tex="roof"):
    c = V((x0 + x1) / 2, y1, (z0 + z1) / 2); p = [V(x0 - over, y0, z0 - over), V(x1 + over, y0, z0 - over), V(x1 + over, y0, z1 + over), V(x0 - over, y0, z1 + over)]
    for i in range(4): a, b = p[i], p[(i + 1) % 4]; m = (a + b) / 2 - c; face([a, b, c, c], cell(tex, 0, 0, 1, 1)[:2] + [(AT[tex][0] + 8, AT[tex][1] + .3)] * 2, (m[0], .5, m[2]), MATTE, .9 if i % 2 else 1.)
    face(p, "paper", (0, -1, 0), MATTE, .7)
def stuck(tex, x, y, w_, h_, z, s=1): face([V(x - w_ * s, y, z), V(x + w_ * s, y, z), V(x + w_ * s, y + h_, z), V(x - w_ * s, y + h_, z)], tex, (0, 0, s), MATTE)
walls(-.5, .5, -.5, .5, 0, 2.3, skip=""); walls(-.60, .60, -.60, .60, 2.22, 2.62, "paper"); face([V(-.6, 2.22, -.6), V(.6, 2.22, -.6), V(.6, 2.22, .6), V(-.6, 2.22, .6)], "paper", (0, -1, 0), MATTE, .7); roofing(-.6, .6, -.6, .6, 2.62, 3.75)
for s in (-1, 1): stuck("window", 0, 1.35, .22, .52, s * .508, s)
for s in (-1, 1): X, Y, w_, h_ = AT["window"]; face([V(s * .508, 1.35, .22 * s), V(s * .508, 1.35, -.22 * s), V(s * .508, 1.87, -.22 * s), V(s * .508, 1.87, .22 * s)], "window", (s, 0, 0), MATTE)
for x, z, o in ((0, .5, (0, .5, 1)), (0, -.5, (0, .5, -1)), (.5, 0, (1, .5, 0)), (-.5, 0, (-1, .5, 0))): t = V(o) * V(1, 0, 1) * .16; e = V(.42, 0, 0) if x == 0 else V(0, 0, .42); c = V(x, 0, z); face([c + t - e * .8 + V(0, .015, 0), c + t + e * .8 + V(0, .015, 0), c + e + V(0, .03, 0), c - e + V(0, .03, 0)], "white", (0, 1, 0), MATTE)      # the glued tabs at its foot
done("tower")
walls(-1.5, 1.5, -.32, .32, 0, 1.55, rep=.62); face([V(-1.5, 1.55, .32), V(1.5, 1.55, .32), V(1.5, 1.55, -.32), V(-1.5, 1.55, -.32)], "paper", (0, 1, 0), MATTE); [merlons(-1.5, 1.5, z, 1.55, 6) for z in (-.27, .27)]
slab((-.62, 0, -.44), (.62, 1.98, .44), "paper", "paper", MATTE, 0, "y"); [stuck("gate", 0, .02, .46, 1.18, s * .448, s) for s in (-1, 1)]; [stuck("window", 0, 1.32, .16, .36, s * .448, s) for s in (-1, 1)]; merlons(-.62, .62, 0, 1.98, 3, .18, .44); done("gatehouse")
# ---- the dragon's head, folded from violet paper: it looks along -z, its neck joins at 0 0 0 (y 0 = under the jaw). Creases, no curves
def loft(rows, texs, kind=MATTE, close=True):
    for a, b in zip(rows, rows[1:]):
        n = len(a); mid = (sum(V(p) for p in a) + sum(V(p) for p in b)) / (2 * n)
        for k in range(n if close else n - 1):
            f = [V(a[k]), V(a[(k + 1) % n]), V(b[(k + 1) % n]), V(b[k])]; o = sum(f) / 4 - mid; t = texs[k % len(texs)]; g = [0, 1, 2, 3]; y = [p[1] for p in f]
            if y[0] + y[1] > y[2] + y[3] + 1e-6: f = f[2:] + f[:2]
            face(f, t, o, kind, (1, .86, .94)[k % 3])
sec = lambda z, w_, y0, y1, r: [(-w_, y0, z), (w_, y0, z), (w_ * 1.12, (y0 + y1) / 2, z), (w_ * r, y1, z), (-w_ * r, y1, z), (-w_ * 1.12, (y0 + y1) / 2, z)]
loft([sec(.10, .30, .30, .95, .55), sec(-.35, .42, .28, 1.12, .50), sec(-.80, .34, .30, .92, .45), sec(-1.45, .22, .34, .72, .55), sec(-1.75, .15, .38, .60, .5)], ["ink", "scale", "scale", "wing", "scale", "scale"]); f = sec(-1.75, .15, .38, .60, .5); face([f[0], f[1], f[2], f[5]], "scale", (0, 0, -1)); face([f[5], f[2], f[3], f[4]], "scale", (0, .2, -1))
for s in (-1, 1):
    face([V(s * .455, .74, -.42), V(s * .40, .74, -.74), V(s * .335, .92, -.72), V(s * .37, .98, -.45)], "eye", (s, .4, 0), MATTE); face([V(s * .47, 1.0, -.30), V(s * .37, .90, -.88), V(s * .22, .98, -.86), V(s * .24, 1.18, -.34)], "gold", (s * .6, 1, 0), MATTE)      # eye and golden brow
    for a, b, c, t in ((V(s * .24, 1.05, -.18), V(s * .50, 1.62, .45), .12, "gold"), (V(s * .40, .62, .02), V(s * .92, .86, .52), .11, "wing"), (V(s * .36, .42, .02), V(s * .70, .34, .46), .09, "wing")):      # horns and folded ears
        d = unit(b - a); x = unit(np.cross(d, V(0, 1, 0))); y = np.cross(x, d); q = [a + (x * math.cos(g) + y * math.sin(g)) * c for g in (0, tau / 3, 2 * tau / 3)]
        for i in range(3): f = [q[i], q[(i + 1) % 3], b, b]; f = f if f[0][1] + f[1][1] < 2 * b[1] else [b, b, q[(i + 1) % 3], q[i]]; face(f, t, sum(q[k] for k in (i, (i + 1) % 3)) / 2 - a, MATTE)
    face([V(s * .10, .60, -1.72), V(s * .15, .58, -1.55), V(s * .10, .78, -1.52), V(s * .10, .78, -1.52)], "gold", (s, .5, -.5), MATTE)
    for z in (-1.62, -1.35, -1.08): face([V(s * .17, .20, z), V(s * .17, .20, z), V(s * .19, .36, z + .08), V(s * .19, .36, z - .08)], "white", (s, 0, 0), MATTE)
done("dragon")
loft([[(-.27, -.02, 0), (.27, -.02, 0), (.25, .14, 0), (-.25, .14, 0)], [(-.22, -.10, -.7), (.22, -.10, -.7), (.22, .08, -.7), (-.22, .08, -.7)], [(-.10, -.02, -1.5), (.10, -.02, -1.5), (.10, .10, -1.5), (-.10, .10, -1.5)]], ["scale", "scale", "silk", "scale"]); face([V(-.10, -.02, -1.5), V(.10, -.02, -1.5), V(.10, .10, -1.5), V(-.10, .10, -1.5)], "scale", (0, 0, -1), MATTE); done("jaw")

# ------------------------------------------------------------------ into Blender: an object each with its unwrapping and picture, the shade of joints baked by casting rays, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True); mat = bpy.data.materials.new("kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(sys.argv[2])); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), (i + .5) / 48)) for i in range(48)]
for m_, (name, faces) in enumerate(MODELS.items()):
    tree = BVHTree.FromPolygons([Vector(p) for f in faces for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(faces))]); size = max(p[1] for f in faces for p in f[0]); far = min(.5, .16 * size); done_ = []
    for p, uv, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); hit = 0; a_ = x + (mid - x) * .15 + n * .008
            for g in golden: h = tree.ray_cast(Vector(a_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * (1 - .5 * min(1, 1.5 * hit / 48)))
        done_.append((p, uv, shade, prt, kind))
    MODELS[name] = done_; me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in done_ for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(done_))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(done_):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / 128, 1 - f[1][k][1] / 128); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = 5 * m_; print(name, len(done_), "faces", flush=True)
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "runebound_kit.blend"))
def text(faces):
    a = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v * 32)) for x in f[1] for v in x)) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in faces); return base64.b64encode(gzip.compress(a, 9, mtime=0)).decode()
L = ["package com.newuniverse.nusmp.vfx.client.follower.magic;", "", "/** The solid things of the Runebound Scholar's attacks. Written by docs/owner/art/follower_rework/runebound_scholar/kit/models.py (Blender), do not change by hand. {@link Props#thing} draws them. */", "final class RuneboundModels {", "    private RuneboundModels() {}", ""]
for name, faces in MODELS.items(): s = text(faces); L.append(f"    static final Props.Model {name.upper()} = Props.read({len(faces)}, 1,\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
open(sys.argv[1], "w", encoding="utf8").write("\n".join(L) + "\n}\n")

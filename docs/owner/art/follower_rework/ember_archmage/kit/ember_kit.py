"""Models the solid things of ten attacks of the Ember Archmage in Blender: two phoenixes (a small dart bird, the big one in parts), the weeping phoenix head and its lids, a golden drop and its splash crown, the flame crown, the lance with the winged guard, seven meteors, crater and rubble,
temple columns, a fire basket, chain link and serpent head, the great nova feather, the black egg in pieces, its ash and the chick. Unwraps them onto magic_kit_ember.png, bakes the soft shade of joints and corners into the corners' colours, saves ember_kit.blend beside this file
and writes EmberAModels.java (drawn by Props.thing).
  <python with bpy> ember_kit.py <EmberAModels.java to write> <magic_kit_ember.png>
Blocks. Things that stand: y up. Birds: x left, y up, z ahead. Wings: y along the wing from the shoulder, x ahead, the same from above and below, so one model serves both sides. Only the small helpers (quad, tex, box, hoop, lid, tube, lower, done and the baking at the end) are read from ../../hearthguard/kit/make_kit.py."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
import bpy
from ember_paint import AT
SRC = os.path.join(HERE, "..", "..", "hearthguard", "kit", "make_kit.py"); code = open(SRC, encoding="utf8").read(); a = code.index("import base64"); b = code.index("# ----", a); exec(compile(code[a:b].replace("HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True\n", "").replace("from paint_kit import AT", ""), SRC, "exec"))
BODY = {}
def fin(name, far=.2, low=.6): BODY[name] = len(Q); done(name, far, low)
def cell(n, u, v): x, y, a, b = AT[n]; return x + .2 + (a - .4) * u, y + b - .2 - (b - .4) * v
def turned(v, axis, g):
    v, k = V(v), unit(V(axis)); return v * math.cos(g) + np.cross(k, v) * math.sin(g) + k * (k @ v) * (1 - math.cos(g))
def feather(root, way, side, length, half, name, segs=2, bow=0., col=W, sweep=0., two=False, v0=0.):
    """one feather: a bent strip with the picture of a whole feather on it, seen from both sides. two = a roof of two vanes, for the big ones"""
    root, d, s = V(root), unit(V(way)), V(side); s = unit(s - d * (s @ d)); n = np.cross(s, d); q = np.linspace(v0, 1, segs + 1); at = lambda u, v: root + d * length * v + n * bow * length * math.sin(v * math.pi * .9) - s * sweep * length * v * v + s * half * u - n * (abs(u) * half * .30 if two else 0)
    for a, b in zip(q, q[1:]):
        for u0, u1 in (((-1, 0), (0, 1)) if two else ((-1, 1),)): quad([at(u0, a), at(u1, a), at(u1, b), at(u0, b)], [cell(name, .5 + u0 / 2, a), cell(name, .5 + u1 / 2, a), cell(name, .5 + u1 / 2, b), cell(name, .5 + u0 / 2, b)], col, LEAF)
def loft(rings, n, name, col=W, kind=MATTE, k=32, cap=(1, 1), rot=0.):
    """a body through rings (middle, way x, way y: half axes)"""
    P = [[V(c) + V(ax) * math.cos(T * (i + rot) / n) + V(ay) * math.sin(T * (i + rot) / n) for i in range(n)] for c, ax, ay in rings]; along = 0
    for j in range(len(P) - 1):
        l = np.linalg.norm(V(rings[j + 1][0]) - V(rings[j][0])); mid = (V(rings[j][0]) + V(rings[j + 1][0])) / 2; c = col[j] if isinstance(col, list) else col; nm = name[j] if isinstance(name, list) else name
        for i in range(n):
            f = [P[j][i], P[j][(i + 1) % n], P[j + 1][(i + 1) % n], P[j + 1][i]]; w = max(np.linalg.norm(f[1] - f[0]), np.linalg.norm(f[2] - f[3])); uv = tex(nm, w, max(l, .02), i * w * k, along * k, k)
            if np.cross(f[2] - f[0], f[3] - f[1]) @ (sum(f) / 4 - mid) < 0: f = [f[z] for z in (1, 0, 3, 2)]; uv = [uv[z] for z in (1, 0, 3, 2)]
            quad(f, uv, c, kind)
        along += l
    for e, on, d in ((0, cap[0], V(rings[0][0]) - V(rings[1][0])), (-1, cap[1], V(rings[-1][0]) - V(rings[-2][0]))):
        if on:
            r = P[e]; nm = name[e] if isinstance(name, list) else name
            for a in range(n // 2 - 1): f = [r[a], r[a + 1], r[n - 2 - a], r[n - 1 - a]]; f = f if np.cross(f[2] - f[0], f[3] - f[1]) @ d > 0 else [f[z] for z in (1, 0, 3, 2)]; w = np.linalg.norm(f[1] - f[0]); quad(f, tex(nm, max(w, .05), .1, 0, 0, k), col[e] if isinstance(col, list) else col, kind)
def head(o, f, u, s, k, eye=.16, hook=1., crest=3, detail=True):
    """a phoenix head at o that looks along f: a round skull, a brow, a hooked beak of gold, eyes with a dark rim, a crest that streams back"""
    o, f, u = V(o), unit(V(f)), unit(V(u)); x = np.cross(u, f); P = lambda a, b, c: o + (x * a + u * b + f * c) * s
    loft([(P(0, .05, -.42), x * s * .22, u * s * .24), (P(0, .10, -.12), x * s * .34, u * s * .36), (P(0, .08, .18), x * s * .30, u * s * .32), (P(0, .02, .40), x * s * .20, u * s * .22)], 6, "scale", W * 1.08, MATTE, k, (1, 0), .5)
    loft([(P(0, .02, .38), x * s * .205, u * s * .225), (P(0, .0, .62), x * s * .13, u * s * .16), (P(0, -.08, .80 + .04 * hook), x * s * .07, u * s * .10), (P(0, -.24 * hook, .84), x * s * .02, u * s * .03)], 6, "beak", [W * 1.05, W, W * .8], METAL, k, (0, 1), .5)
    for z in (1, -1):
        c = P(z * .315, .13, .13); a, b = f * s * eye, u * s * eye * .85; q = [c - a - b, c + a * 1.1 - b * .8 - x * z * s * .045, c + a * 1.1 + b * .55 - x * z * s * .05, c - a + b]; q = q if z < 0 else [q[i] for i in (1, 0, 3, 2)]; uv = [cell("eye", *e) for e in ((0, 0), (1, 0), (1, 1), (0, 1))]; quad(q, uv if z < 0 else [uv[i] for i in (1, 0, 3, 2)], W, GEM)
        if detail: tube([P(z * .20, .36, -.18), P(z * .265, .305, .10), P(z * .17, .20, .42)], [.03 * s, .05 * s, .015 * s], "gold", W * .95, METAL, 4, k)
    for i in range(crest): v = (i - (crest - 1) / 2); feather(P(.07 * v, .36, -.10 - .05 * abs(v)), u * (.95 - .12 * abs(v)) - f * (.75 + .1 * abs(v)) + x * .42 * v, x + f * .25 * v, s * (1.05 - .16 * abs(v)), s * .16, "crest", 2, -.22)

# ------------------------------------------------------------------ the dart bird: slim as a swift
loft([((0, .0, -.42), (.05, 0, 0), (0, .05, 0)), ((0, .0, -.18), (.12, 0, 0), (0, .11, 0)), ((0, .02, .08), (.15, 0, 0), (0, .15, 0)), ((0, .08, .28), (.09, 0, 0), (0, .10, 0))], 6, "scale", W, MATTE, 40, (0, 0), .5); head((0, .14, .42), (0, -.05, 1), (0, 1, .05), .34, 40, .17, 1, 3, False); fin("dart", .1, .8)
for i in range(6): h = i / 5; feather((.02 - .05 * h, .10 + .62 * h, 0), (-1 + .62 * h, .22 + 1.15 * h, .0), (.5, 1, 0), .52 + .34 * math.sin(h * 2.2), .115, "wing", 2, .03 * (-1) ** i, W * (1 + .05 * (i % 2)))
for i in range(3): feather((.06 - .02 * i, .04 + .24 * i, .02), (-.85, .35, 0), (.3, 1, 0), .30, .11, "covert", 1)
loft([((.05, 0, 0), (.05, 0, 0), (0, 0, .045)), ((.10, .36, 0), (.045, 0, 0), (0, 0, .04)), ((.0, .80, 0), (.015, 0, 0), (0, 0, .015))], 4, "gold", W, METAL, 40, (0, 0), .5); fin("dartwing", .1, .8)

# ------------------------------------------------------------------ the great one: deep breast, a neck like a swan's, wings of two joints with three layers of feathers
loft([((0, .02, -1.0), (.10, 0, 0), (0, .10, 0)), ((0, .0, -.62), (.28, 0, 0), (0, .24, 0)), ((0, -.04, -.10), (.44, 0, 0), (0, .40, 0)), ((0, .0, .36), (.40, 0, 0), (0, .39, -.08)), ((0, .08, .62), (.24, 0, 0), (0, .24, -.04))], 6, "scale", [W * .82, W * .92, W, W * 1.05, W * 1.1], MATTE, 30, (1, 1), .5)
for i in range(5): g = (i - 2) * .42; feather((.30 * math.sin(g), -.02 - .36 * math.cos(g), .40), (.22 * math.sin(g), -.10 * math.cos(g), -1), (math.cos(g), math.sin(g) * .8, 0), .66, .15, "covert", 1, .05)
fin("bird", .3, .62)
o = V(0, .10, .42); loft([(V(0, .08, .40) - o, (.34, 0, 0), (0, .30, -.10)), (V(0, .26, .70) - o, (.262, 0, 0), (0, .22, -.17)), (V(0, .56, .92) - o, (.175, 0, 0), (0, .11, -.16)), (V(0, .90, 1.05) - o, (.150, 0, 0), (0, .07, -.13)), (V(0, 1.10, 1.12) - o, (.165, 0, 0), (0, .09, -.14))], 6, "scale", [W * 1.05, W * 1.1, W * 1.12, W * 1.15, W * 1.15], MATTE, 30, (1, 0), .5)      # its neck and head, hinge in the breast: stretched out in the stoop
head(V(0, 1.06, 1.26) - o, (0, -.12, 1), (0, 1, .12), .62, 40); fin("neck", .3, .7)
def wing(n0, n1, bones, long, spread, layer):
    for i in range(n1): h = i / max(1, n1 - 1); p = bones(h); feather(p, *spread(h), long(h), .235, "wing", 3, .045 * (-1) ** i, W * (.96 + .08 * (i % 2)), .08)
    for i in range(n0):
        h = (i + .3) / n0; p = bones(h); d, s = spread(h)
        for z in (1, -1): feather(p + V(.02, 0, .045 * z), V(d) + V(.15, 0, .10 * z), s, long(h) * .46, .19, "covert", 1, .06 * z)
inner = lambda h: V(.02 + .22 * h, .05 + 1.15 * h, 0); wing(4, 5, inner, lambda h: 1.35 + .25 * h, lambda h: ((-1, .10 + .22 * h, 0), (.15, 1, .12)), 0)
loft([((0, -.05, 0), (.13, 0, 0), (0, 0, .10)), ((.14, .6, 0), (.11, 0, 0), (0, 0, .09)), ((.26, 1.2, 0), (.09, 0, 0), (0, 0, .07))], 4, "scale", W * 1.1, MATTE, 34, (0, 1), .5); fin("wingin", .15, .75)
outer = lambda h: V(.02 - .10 * h * h, .02 + 1.15 * h, 0); wing(4, 7, outer, lambda h: 1.62 + .55 * math.sin(h * 2.0), lambda h: ((-1 + .74 * h, .30 + 1.05 * h, 0), (.4 + .6 * h, 1, .14)), 1)
loft([((0, -.05, 0), (.10, 0, 0), (0, 0, .08)), ((.02, .6, 0), (.075, 0, 0), (0, 0, .06)), ((-.10, 1.3, 0), (.02, 0, 0), (0, 0, .02))], 4, "gold", W, METAL, 34, (0, 0), .5); fin("wingout", .15, .75)

# ------------------------------------------------------------------ the weeping head: neck from above, bowed; its root is in the origin, it bends down and looks at the ground before it. The lids lie over the eyes (from above, y counts for Props' cut)
N = [((0, .35, -.75), .52, .50), ((0, .42, -.25), .46, .46), ((0, .34, .28), .38, .40), ((0, .08, .74), .32, .34), ((0, -.30, 1.02), .29, .31)]
rings = []
for i, (p, rx, ry) in enumerate(N): d = unit(V(N[min(i + 1, 4)][0]) - V(N[max(i - 1, 0)][0])); rings.append((p, V(rx, 0, 0), np.cross(V(1, 0, 0), d) * -ry))
loft(rings, 8, "scale", [W * .85, W * .92, W, W * 1.05], MATTE, 22, (0, 0), .5)
for j, (p, rx, ry) in enumerate(N[:4]):
    d = unit(V(N[j + 1][0]) - V(p)); up_ = np.cross(d, V(1, 0, 0)); up_ = up_ if up_[1] > 0 or up_[2] > 0 else -up_
    for i in range(3): g = (i - 1) * .75; o = V(p) + (up_ * math.cos(g) * ry + V(1, 0, 0) * math.sin(g) * rx) * .96; feather(o, d * 1 + (up_ * math.cos(g) + V(1, 0, 0) * math.sin(g)) * .32, V(math.cos(g), 0, 0) - up_ * math.sin(g), .62, .20, "covert", 1, .05)
HO, HF, HU, HS = V(0, -.58, 1.30), unit(V(0, -.72, .70)), unit(V(0, .70, .72)), 1.18; head(HO, HF, HU, HS, 26, .17); fin("weeper", .35, .62)
hx = np.cross(HU, HF)
for z in (1, -1):
    P = lambda a, b, c: HO + (hx * a * z + HU * b + HF * c) * HS; q = [P(.355, -.03, -.06), P(.335, -.02, .34), P(.300, .27, .34), P(.345, .31, -.06)]; m0 = P(.40, .10, .13); rows_ = [(q[0], q[1]), ((q[0] + q[3]) / 2 + (m0 - P(.34, .13, .13)) * .8, (q[1] + q[2]) / 2 + (m0 - P(.34, .13, .13)) * .6), (q[3], q[2])]
    for r0, r1, v0, v1 in ((rows_[0], rows_[1], 0, .5), (rows_[1], rows_[2], .5, 1)): f = [r0[0], r0[1], r1[1], r1[0]]; uv = [cell("lid", *e) for e in ((0, v0), (1, v0), (1, v1), (0, v1))]; o = (z > 0) == (np.cross(f[2] - f[0], f[3] - f[1])[0] > 0); quad(f if o else [f[i] for i in (1, 0, 3, 2)], uv if o else [uv[i] for i in (1, 0, 3, 2)], W * 1.0, MATTE)
fin("lids", .02, 1)
# a drop of liquid gold, its round belly in the origin; and the crown it splashes into
hoop(8, ((.02, -.30), (.20, -.23), (.30, -.04), (.24, .16), (.11, .38), (.035, .60), (.004, .74)), "liquid", [V(1, .82, .62), W * .92, W, W * 1.05, W * 1.1, W * 1.1], GEM, k=26); fin("drop", .05, 1)
n = 16; ring = lambda r, y, i, e=0.: V(math.cos(T * i / n) * (r + e), y, math.sin(T * i / n) * (r + e)); top = [(.46, .30, .60, .22)[i % 4] * (1 + .12 * math.sin(i * 2.7)) for i in range(n + 1)]; top[n] = top[0]
for sg in (1, -1):
    for i in range(n):
        a0, a1, b0, b1 = ring(.34, 0, i), ring(.34, 0, i + 1), ring(.43, .16, i), ring(.43, .16, i + 1); c0, c1 = ring(.44 + .32 * top[i], top[i] + .05, i), ring(.44 + .32 * top[i + 1], top[i + 1] + .05, i + 1)
        for f, v in (([a0, a1, b1, b0], 0), ([b0, b1, c1, c0], .4)): f = [p - unit(V(p[0], 0, p[2])) * (.05 if sg < 0 else 0) for p in f]; o = (np.cross(f[2] - f[0], f[3] - f[1]) @ V(f[0][0], 0, f[0][2]) > 0) == (sg > 0); f = f if o else [f[z] for z in (1, 0, 3, 2)]; quad(f, tex("liquid", .17, .3, i * 5, 0, 28), W * (1.0 if sg > 0 else .8), GEM)
for i in range(n):
    if i % 4 in (0, 2): c = ring(.44 + .34 * top[i], top[i] + .13, i); loft([(c - V(0, .09, 0), (.05, 0, 0), (0, 0, .05)), (c, (.075, 0, 0), (0, 0, .075)), (c + V(0, .09, 0), (.03, 0, 0), (0, 0, .03))], 4, "liquid", W * 1.05, GEM, 28, (0, 1))
fin("splash", .1, .85)

# ------------------------------------------------------------------ the crown of flame: a gold band with a coal between every two spikes; one spike, its foot in the origin, bent outward (+z) like a tongue of fire
hoop(14, ((.52, -.05), (.57, .02), (.55, .10), (.50, .14)), "gold", kind=METAL, k=40); hoop(14, ((.46, -.05), (.46, .14)), "gold", W * .7, METAL, out=-1, k=40)
for i in range(14): a0, a1 = T * (i + .5) / 14, T * (i + 1.5) / 14; e = lambda a, r, y: V(math.cos(a) * r, y, -math.sin(a) * r); quad([e(a0, .50, .14), e(a1, .50, .14), e(a1, .46, .14), e(a0, .46, .14)], tex("gold", .22, .05, 0, 4, 40), W, METAL)
for i in range(7): a = T * (i + .5) / 7 + math.pi / 2; c = V(math.cos(a) * .56, .10, -math.sin(a) * .56); loft([(c - V(0, .10, 0), (.05, 0, 0), (0, 0, .05)), (c, (.095, 0, 0), (0, 0, .095)), (c + V(0, .10, 0), (.045, 0, 0), (0, 0, .045))], 5, "coal", W * 1.4, MATTE, 40, (0, 1)); hoop(5, ((.105, -.02), (.108, .06)), "seam", V(1, .55, .14), GLOW, c=c, k=40)
fin("crown", .15, .7)
pts = [(0, 0), (.10, .20), (.06, .42), (.13, .64), (.05, .84), (.16, 1.0)]; hw = [.085, .125, .115, .080, .045, .004]
loft([(V(0, y, z), (w, 0, 0), (0, 0, w * .62)) for (z, y), w in zip(pts, hw)], 4, "flame", W, MATTE, 34, (1, 0))
Q[:] = [(p, [((x - AT["flame"][0]) % 32 + AT["flame"][0], AT["flame"][1] + 95.5 - 95 * min(1, max(0, q[1]))) for (x, _), q in zip(uv, p)], c, prt, kd) for p, uv, c, prt, kd in Q]
for z in (1, -1): loft([(V(z * .07, .12, .05), (.055, 0, 0), (0, 0, .045)), (V(z * .17, .30, .10), (.055, 0, 0), (0, 0, .04)), (V(z * .19, .46, .07), (.03, 0, 0), (0, 0, .02)), (V(z * .25, .58, .14), (.003, 0, 0), (0, 0, .003))], 4, "ember", [W * 1.15, W * 1.05, W * .9], MATTE, 34, (0, 0))
loft([(V(0, -.03, 0), (.10, 0, 0), (0, 0, .08)), (V(0, .07, .02), (.13, 0, 0), (0, 0, .10))], 6, "gold", W, METAL, 40, (1, 1)); fin("spike", .1, .8)

# ------------------------------------------------------------------ the lance: its butt in the origin, its point at 4.6. A leaf blade of white-hot metal with a red-hot ridge, a guard of two open phoenix wings, a dark shaft with gold rings
hoop(6, ((.02, -.10), (.075, 0), (.06, .10), (.045, .16)), "gold", kind=METAL, k=36); hoop(6, ((.045, .16), (.05, .9), (.055, 1.5)), "iron", W * 1.5, METAL, k=36)
for y in (.55, 1.05, 1.5): hoop(6, ((.05, y - .05), (.075, y), (.05, y + .05)), "gold", kind=METAL, k=36)
loft([(V(0, 1.5, 0), (.06, 0, 0), (0, 0, .06)), (V(0, 1.68, 0), (.15, 0, 0), (0, 0, .12)), (V(0, 1.90, 0), (.17, 0, 0), (0, 0, .13)), (V(0, 2.12, 0), (.09, 0, 0), (0, 0, .08))], 6, "gold", W * 1.05, METAL, 30, (1, 1))
for z in (1, -1): quad([V(0, 1.66, z * .125), V(z * .085, 1.80, z * .15), V(0, 1.95, z * .135), V(-z * .085, 1.80, z * .15)], tex("ember", .1, .1), W * 1.3, GEM)
for z in (1, -1):
    tube([(z * .12, 1.78, 0), (z * .40, 1.98, 0), (z * .62, 1.86, 0)], [.06, .055, .03], "gold", W, METAL, 4, k=36)
    for i in range(5):                                                                             # solid blades for feathers: long ones outside, they sweep back to the butt
        h = i / 4; r = V(z * (.16 + .46 * h), 1.80 + .20 * math.sin(h * 2.6), 0); d = unit(V(z * (.35 + .75 * h), -1 + .55 * h, 0)); L = .50 + .55 * h; s = V(d[1], -d[0], 0) * z; loft([(r, s * .075, V(0, 0, .035)), (r + d * L * .55, s * .085, V(0, 0, .03)), (r + d * L, s * .004, V(0, 0, .003))], 4, "gold" if i % 2 else "beak", W * (1.05 - .06 * i), METAL, 30, (0, 0))
    for i in range(3): h = (i + .5) / 3; r = V(z * (.14 + .40 * h), 1.82 + .16 * math.sin(h * 2.6), 0); feather(r + V(0, 0, .05), (z * .45, -.8, .1), (1, .3 * z, 0), .34, .09, "covert", 1); feather(r - V(0, 0, .05), (z * .45, -.8, -.1), (1, .3 * z, 0), .34, .09, "covert", 1)
B = [(2.06, .07), (2.30, .19), (2.75, .215), (3.4, .16), (4.1, .09), (4.6, .003)]
for (y0, w0), (y1, w1) in zip(B, B[1:]):
    for z in (1, -1):
        for x in (1, -1):
            f = [V(0, y0, z * w0 * .42), V(x * w0, y0, 0), V(x * w1, y1, 0), V(0, y1, z * w1 * .42)]; e = lambda u, y: cell("hot", .5 + .5 * u, (y - 2) / 2.65); uv = [e(0, y0), e(x, y0), e(x, y1), e(0, y1)]; f, uv = (f, uv) if x * z > 0 else ([f[i] for i in (1, 0, 3, 2)], [uv[i] for i in (1, 0, 3, 2)]); quad(f, uv, [W * 1.1] * 4, GEM)
fin("lance", .15, .65)

# ------------------------------------------------------------------ seven meteors, none like the other: each is cut out of a ball by planes of its own, some with a horn or a second lump, and cracked; light in the cracks
def meteor(name, seed, axes, cuts, lumps=(), div=3, glow=.62):
    g = np.random.RandomState(seed); planes = [(unit(g.normal(size=3)), g.uniform(.62, .9)) for _ in range(cuts)]; J = {}
    def shape(p):
        d = unit(p); r = 1.
        for n_, k in planes: c = d @ n_; r = min(r, k / c) if c > .05 else r
        for l, s, w in lumps: r += s * max(0, 1 - np.linalg.norm(d - unit(V(l))) / w) ** 1.3
        key = tuple(np.round(d, 3)); r *= J.setdefault(key, g.uniform(.93, 1.07)); return d * r * V(axes)
    e = np.linspace(-1, 1, div + 1); faces = []
    for ax in range(3):
        for s in (1, -1):
            for i in range(div):
                for j in range(div):
                    c = lambda a, b: shape(np.roll(V(s, math.tan(a * .785), math.tan(b * .785)), ax)); f = [c(e[i], e[j]), c(e[i + 1], e[j]), c(e[i + 1], e[j + 1]), c(e[i], e[j + 1])]; faces.append(f if np.cross(f[2] - f[0], f[3] - f[1]) @ sum(f) > 0 else [f[z] for z in (1, 0, 3, 2)])
    for f in faces:
        w, h = np.linalg.norm(f[1] - f[0]), np.linalg.norm(f[2] - f[1]); uv = tex("rock", w, h, g.randint(0, 40), g.randint(0, 24), 26); up_ = (sum(f) / 4)[1]; quad(f, uv, W * g.uniform(.85, 1.15), MATTE)
        if g.rand() < glow: n_ = unit(np.cross(f[2] - f[0], f[3] - f[1])) * .012; quad([p + n_ for p in f], tex("seam", w, h, g.randint(0, 40), g.randint(0, 24), 26), V(1, .55, .16), GLOW)
    fin(name, .3, .6)
meteor("meteor1", 1, (.62, .55, .60), 9); meteor("meteor2", 2, (.50, .86, .48), 8, (((.2, 1, .1), .35, .8),)); meteor("meteor3", 5, (.72, .48, .56), 7, (((1, .3, 0), .55, .9), ((-1, -.2, .4), .3, .7)))
meteor("meteor4", 7, (.80, .42, .74), 10); meteor("meteor5", 11, (.55, .62, .50), 6, (((.3, 1, .4), .7, .55), ((-.6, .9, -.4), .55, .5))); meteor("meteor6", 13, (.46, .48, .80), 9, (((0, .4, 1), .4, .8),)); meteor("meteor7", 17, (.98, .90, .94), 14, (((.8, .8, .2), .22, .6), ((-.7, .5, -.6), .25, .6), ((.1, .4, 1), .2, .5)), 4, .55)
g = np.random.RandomState(4)                                                                        # the crater: slabs of ground pushed up and outward round a hollow
for i in range(9):
    a = T * (i + .25 * g.uniform(-1, 1)) / 9; d, s = V(math.cos(a), 0, math.sin(a)), V(-math.sin(a), 0, math.cos(a)); r, h, w = .92 + .10 * g.rand(), .34 + .26 * g.rand(), .36 + .10 * g.rand(); p = [d * (r - .34) - s * w * .8 + V(0, -.05, 0), d * (r - .34) + s * w * .8 + V(0, -.05, 0), d * (r + .20) + s * w * .7 + V(0, h, 0), d * (r + .20) - s * w * (.5 + .3 * g.rand()) + V(0, h * (.6 + .4 * g.rand()), 0)]; o = [d * (r + .26) - s * w + V(0, -.05, 0), d * (r + .26) + s * w + V(0, -.05, 0)]; t = lambda w_, h_: tex("rock", w_, h_, g.randint(0, 40), g.randint(0, 24), 24)
    for f, c in ((p, 1.1), ([o[1], o[0], p[3], p[2]], .75), ([p[1], o[1], p[2], p[2]], .9), ([o[0], p[0], p[3], p[3]], .9)): f = f if np.cross(V(f[2]) - f[0], V(f[3]) - f[1]) @ (sum(f) / 4 - d * r - V(0, -.4, 0)) > 0 else [f[z] for z in (1, 0, 3, 2)]; quad(f, t(w * 2, h), W * c, MATTE)
    n_ = unit(np.cross(p[2] - p[0], p[3] - p[1])); n_ = n_ if n_[1] > 0 else -n_; quad([q + n_ * .015 for q in (p if np.cross(p[2] - p[0], p[3] - p[1])[1] > 0 else [p[z] for z in (1, 0, 3, 2)])], tex("seam", w * 2, .5, i * 7, 0, 24), V(1, .42, .10), GLOW)
fin("crater", .2, .7)
meteor("rubble1", 21, (.20, .15, .17), 6, div=2, glow=.3); meteor("rubble2", 23, (.14, .20, .12), 5, div=2, glow=.3)

# ------------------------------------------------------------------ the burning temple: a fluted column (whole, with its capital; the other one broken off at a slant) and an iron fire basket on three legs
def column(name, high, broken):
    box(-.46, .46, 0, .20, -.46, .46, "zZxXY", "marble", W * .9, k=24); hoop(8, ((.44, .20), (.45, .28), (.36, .36)), "marble", W * .95, k=24); n = 12
    for i in range(n):
        for (y0, y1) in ((.36, .36 + (high - .36) / 2), (.36 + (high - .36) / 2, high)):
            a0, a1 = T * i / n, T * (i + 1) / n; r = lambda y, j: (.33 if j % 2 else .285) * (1 - .10 * y / high); top_ = lambda y, a: y if not broken or y < high else y + .34 * math.sin(a + .6) + .10 * math.sin(a * 3 + 1); f = [V(math.cos(a0) * r(y0, i), y0, -math.sin(a0) * r(y0, i)), V(math.cos(a1) * r(y0, i + 1), y0, -math.sin(a1) * r(y0, i + 1)), V(math.cos(a1) * r(y1, i + 1), top_(y1, a1), -math.sin(a1) * r(y1, i + 1)), V(math.cos(a0) * r(y1, i), top_(y1, a0), -math.sin(a0) * r(y1, i))]; quad(f, tex("marble", .17, y1 - y0, i * 4, 0, 24), W * (1.05 if i % 2 else .82), MATTE)
    if broken:
        for i in range(0, n, 2): a = [T * (i + j) / n for j in range(3)]; p = [V(math.cos(b) * .28, high + .34 * math.sin(b + .6) + .10 * math.sin(b * 3 + 1), -math.sin(b) * .28) for b in a]; quad([V(0, high - .05, 0), *p], tex("ember", .2, .2, i * 3, 0, 40), W * 1.1, MATTE)
    else: hoop(8, ((.31, high), (.36, high + .06), (.34, high + .10), (.46, high + .24)), "gold", kind=METAL, k=24); box(-.50, .50, high + .24, high + .42, -.50, .50, "zZxXYy", "marble", W, k=24)
    hoop(12, ((.315, .5), (.30, high * .62)), "vein", V(1, .45, .12), GLOW, k=20); fin(name, .3, .62)
column("column", 3.0, False); column("broken", 2.2, True)
for i in range(3): a = T * i / 3 + .5; c, s = math.cos(a), math.sin(a); tube([(c * .52, 0, s * .52), (c * .16, .55, s * .16), (c * .14, 1.0, s * .14), (c * .34, 1.32, s * .34)], [.045, .04, .04, .035], "iron", W * 1.4, METAL, 4, k=30)
hoop(8, ((.12, 1.10), (.30, 1.22), (.44, 1.42)), "iron", W * 1.2, METAL, k=30); hoop(8, ((.45, 1.40), (.48, 1.46), (.45, 1.52)), "gold", kind=METAL, k=30)
for i in range(6): a = T * i / 6; c, s = math.cos(a), math.sin(a); tube([(c * .44, 1.46, s * .44), (c * .52, 1.72, s * .52), (c * .44, 1.92, s * .44)], [.03, .03, .012], "iron", W * 1.5, METAL, 4, k=30, ends=False)
for i in range(7): a = T * i / 6; r = .24 if i < 6 else 0; c = V(math.cos(a) * r, 1.46 + .08 * (i == 6), math.sin(a) * r); loft([(c - V(0, .1, 0), (.10, 0, 0), (0, 0, .10)), (c + V(0, .03, 0), (.14, 0, .02), (-.02, 0, .13)), (c + V(0, .14, 0), (.06, 0, 0), (0, 0, .06))], 4, "ember" if i % 2 else "coal", W * 1.3, MATTE, 34, (0, 1))
fin("basket", .2, .62)

# ------------------------------------------------------------------ the chain serpent: one link (long way = y, flat to z) and the head with its lower jaw, hinge in the origin, it looks along +z
n = 10; path_ = [V(math.sin(T * i / n) * .155, math.copysign(abs(math.cos(T * i / n)) ** .8, math.cos(T * i / n)) * .30, 0) for i in range(n)]
for i in range(n):
    A, B_ = path_[i], path_[(i + 1) % n]; dA, dB = unit(path_[(i + 1) % n] - path_[i - 1]), unit(path_[(i + 2) % n] - path_[i]); rA, rB = [[p + V(d[1], -d[0], 0) * x * .055 + V(0, 0, z * .06) for x, z in ((-1, -1), (1, -1), (1, 1), (-1, 1))] for p, d in ((A, dA), (B_, dB))]
    for j in range(4): f = [rA[j], rA[(j + 1) % 4], rB[(j + 1) % 4], rB[j]]; f = f if np.cross(f[2] - f[0], f[3] - f[1]) @ (sum(f) / 4 - (A + B_) / 2) > 0 else [f[z] for z in (1, 0, 3, 2)]; hot_ = V(1.0, .42, .16) * 1.9 if i in (0, 5, 4, 9) else V(1.35, 1.1, 1.0); quad(f, tex("iron", .11, .19, 4 * i, 3 * j, 30), hot_, METAL)
fin("link", .05, .7)
loft([((0, .05, -.36), (.12, 0, 0), (0, .10, 0)), ((0, .09, -.14), (.31, 0, 0), (0, .17, 0)), ((0, .09, .12), (.26, 0, 0), (0, .15, 0)), ((0, .06, .40), (.16, 0, 0), (0, .095, 0)), ((0, .04, .60), (.13, 0, 0), (0, .07, 0)), ((0, .02, .71), (.06, 0, 0), (0, .03, 0))], 6, "iron", [W * 1.4, W * 1.7, W * 1.5, W * 1.4, W * 1.5], METAL, 30, (1, 1))
for z in (1, -1):
    tube([(z * .15, .16, .34), (z * .25, .25, .06), (z * .31, .24, -.24), (z * .25, .27, -.62), (z * .20, .38, -.86)], [.03, .05, .05, .032, .004], "gold", W, METAL, 4, k=30, ends=False); e = [V(z * .275, .08, -.04), V(z * .200, .09, .27), V(z * .160, .185, .24), V(z * .225, .225, -.02)]; e = e if np.cross(e[2] - e[0], e[3] - e[1])[0] * z > 0 else [e[i] for i in (1, 0, 3, 2)]; quad([p + V(z * .035, .012, .01) for p in e], tex("liquid", .1, .1), W * 1.3, GEM)
    tube([(z * .095, .02, .58), (z * .095, -.20, .53)], [.032, .002], "marble", W * 1.3, MATTE, 4, k=30, ends=False); tube([(z * .14, .02, .36), (z * .14, -.10, .34)], [.022, .002], "marble", W * 1.3, MATTE, 4, k=30, ends=False)
for i in range(3): tube([(0, .19 - .01 * i, .02 - .18 * i), (0, .32 + .02 * i, -.20 - .22 * i)], [.045, .003], "gold", W * .95, METAL, 4, k=30, ends=False)
fin("serpent", .15, .65)
loft([((0, -.03, -.08), (.23, 0, 0), (0, .06, 0)), ((0, -.04, .20), (.20, 0, 0), (0, .06, 0)), ((0, -.03, .48), (.12, 0, 0), (0, .045, 0)), ((0, -.02, .65), (.06, 0, 0), (0, .02, 0))], 6, "iron", W * 1.4, METAL, 30, (1, 1))
for z in (1, -1): tube([(z * .08, 0, .48), (z * .08, .14, .50)], [.024, .002], "marble", W * 1.3, MATTE, 4, k=30, ends=False)
fin("jaw", .1, .7)

# ------------------------------------------------------------------ the great feather of the nova, five blocks: quill in the origin, y to the tip, its good side to +z; a roof of two broad vanes, bent, with a gold shaft of its own
def great(L, half, segs):
    q = np.linspace(0, 1, segs + 1); z = lambda v: L * (.10 * math.sin(v * math.pi * .9) - .05 * v * v)
    for a, b in zip(q, q[1:]):
        for s in (1, -1):
            for o, dark in ((.02, 1.), (-.02, .74)):
                P = lambda u, v: V(u * half, v * L, z(v) - .20 * half * abs(u) * min(1, 3 * v) + o * (1 - .7 * abs(u))); f = [P(0, a), P(s, a), P(s, b), P(0, b)]; uv = [cell("nova", .5, a), cell("nova", .5 + s / 2, a), cell("nova", .5 + s / 2, b), cell("nova", .5, b)]
                if (s > 0) != (o > 0): f, uv = [f[i] for i in (1, 0, 3, 2)], [uv[i] for i in (1, 0, 3, 2)]
                quad(f, uv, W * dark, LEAF + FRONT)
    tube([(0, -.35, z(0)), (0, .3, z(.06) + .01), (0, L * .4, z(.4) + .01), (0, L * .72, z(.72) + .01)], [.03, .075, .055, .012], "gold", [W, W * 1.1, W * 1.1, W * 1.2], METAL, 4, k=16, ends=False)
great(5., .80, 5); fin("plume", .3, .85)

# ------------------------------------------------------------------ rebirth: a nest of ash, the black egg (a cup with a broken rim and five shards of its upper half, every one with gold inside) and the chick
g = np.random.RandomState(12); n = 10
for (r0, y0), (r1, y1) in zip(((1.55, -.02), (1.18, .20), (.86, .36)), ((1.18, .20), (.86, .36), (.50, .22))):
    for i in range(n): k0, k1 = [1 + .13 * math.sin(i_ * 2.3) + .05 * math.sin(i_ * 5.1) for i_ in (i % n, (i + 1) % n)]; a0, a1 = T * i / n, T * (i + 1) / n; f = [V(math.cos(a) * r * k, y, -math.sin(a) * r * k) for a, r, k, y in ((a0, r0, k0, y0), (a1, r0, k1, y0), (a1, r1, k1, y1), (a0, r1, k0, y1))]; quad(f, tex("ash", .9, .45, i * 7, 0, 20), W * (.9 + .2 * g.rand()), MATTE)
fin("nest", .4, .7)
EY, ER = .62, lambda y: .50 * math.sqrt(max(0, 1 - (y / (.70 if y > 0 else .58)) ** 2)) * (1 - .10 * y)                          # egg: radius at a height over its middle
n = 10; J_ = [.06 + .13 * (-1) ** i + .05 * math.sin(i * 1.9) for i in range(n)]
def shell(cols, lowy, highy, rows_):
    """a piece of the shell over the columns given, from the heights lowy(i) up to highy(i): black outside, gold inside, light in its cracks"""
    for i in cols:
        a0, a1 = T * i / n, T * (i + 1) / n
        for r in range(rows_):
            y = lambda j, r_: mix(lowy(j), highy(j), r_ / rows_); q = [(a0, y(i, r)), (a1, y(i + 1, r)), (a1, y(i + 1, r + 1)), (a0, y(i, r + 1))]
            for k, nm, sg in ((1., "shell", 1), (.90, "inside", -1), (1.012, "vein", 1)):
                f = [V(math.cos(a) * ER(y_) * k, y_ * (k if k < 1 else 1) + EY, -math.sin(a) * ER(y_) * k) for a, y_ in q]; f = f if sg > 0 else [f[z] for z in (1, 0, 3, 2)]; w, h = np.linalg.norm(f[1] - f[0]) + .02, np.linalg.norm(f[2] - f[1]) + .02
                quad(f, tex(nm, w, h, i * 9, 7 * r, 30), V(1, .62, .16) if nm == "vein" else W * (1.3 if nm == "shell" else 1.), GLOW if nm == "vein" else GEM if nm == "inside" else METAL)
shell(range(n), lambda i: -.575, lambda i: J_[i % n], 3); fin("cup", .3, .7)
shell(range(n), lambda i: J_[i % n], lambda i: .69, 3); parts_ = list(Q); Q.clear()                                                          # the upper half, cut into five shards of two columns each: each gets its own middle as its origin
for s_ in range(5):
    f = parts_[s_ * 18:(s_ + 1) * 18]; a = T * (2 * s_ + 1) / n; c = V(math.cos(a) * .36, EY + .30, -math.sin(a) * .36); ca, sa = math.cos(a), math.sin(a)
    Q.extend([([V(-(p - c)[0] * sa - (p - c)[2] * ca, (p - c)[1], (p - c)[0] * ca - (p - c)[2] * sa) for p in q[0]], *q[1:]) for q in f]); fin(f"shard{s_ + 1}", .15, .8)      # z = outward
loft([((0, .13, -.32), (.07, 0, 0), (0, .06, 0)), ((0, .14, -.20), (.21, 0, 0), (0, .19, 0)), ((0, .14, .0), (.29, 0, 0), (0, .25, 0)), ((0, .17, .17), (.22, 0, 0), (0, .20, 0)), ((0, .20, .28), (.09, 0, 0), (0, .09, 0))], 8, "down", [W * .9, W * 1.0, W * 1.12, W * 1.2], MATTE, 34, (1, 1), .5)
o = V(0, .49, .15)                                                                                                                       # a big round head on it, a short beak, big eyes, three tufts
loft([(o + V(0, -.23, .01), (.13, 0, 0), (0, 0, .13)), (o + V(0, -.11, 0), (.25, 0, 0), (0, 0, .23)), (o + V(0, .03, 0), (.27, 0, 0), (0, 0, .25)), (o + V(0, .16, -.01), (.19, 0, 0), (0, 0, .18)), (o + V(0, .235, -.01), (.07, 0, 0), (0, 0, .07))], 8, "down", W * 1.22, MATTE, 34, (0, 1), .5)
loft([(o + V(0, -.05, .22), (.085, 0, 0), (0, .06, 0)), (o + V(0, -.07, .40), (.008, 0, 0), (0, .010, 0))], 4, "beak", W * 1.25, METAL, 34, (0, 0), .5)
for z in (1, -1):
    d = unit(V(z * .62, 0, .78)); c = o + d * .262 + V(0, .025, 0); a, b = V(d[2], 0, -d[0]) * .052, V(0, .068, 0); f = [c - a - b, c + a - b, c + a + b, c - a + b]; f = f if np.cross(f[2] - f[0], f[3] - f[1]) @ d > 0 else [f[i] for i in (1, 0, 3, 2)]; quad(f, [cell("eye", *e) for e in ((.2, .15), (.8, .15), (.8, .9), (.2, .9))], W * 1.1, GEM)
for i in range(3): feather(o + V(.06 * (i - 1), .19, -.02), (.35 * (i - 1), 1, -.45), (1, 0, .2 * (i - 1)), .34 - .06 * abs(i - 1), .075, "crest", 2, -.2)
for i in range(3): feather((.07 * (i - 1), .14, -.26), (.3 * (i - 1), .35, -1), (1, 0, 0), .36, .08, "tail", 1)
for z in (1, -1): tube([(z * .11, .0, .05), (z * .12, -.14, .06), (z * .12, -.15, .18)], [.025, .022, .015], "gold", W, METAL, 4, k=30)
fin("chick", .15, .75)
for i in range(4): h = i / 3; feather((.05, .02 + .16 * h, 0), (-1 + .55 * h, .3 + .9 * h, 0), (.5, 1, 0), .30 + .10 * h, .085, "covert", 1, .05)
loft([((.03, 0, 0), (.06, 0, 0), (0, 0, .05)), ((.03, .22, 0), (.03, 0, 0), (0, 0, .03))], 4, "down", W * 1.1, MATTE, 34, (0, 1), .5); fin("stub", .1, .85)

print("all faces", sum(BODY.values()))
tail = code[code.index("# ------------------------------------------------------------------ into Blender"):].replace("SW, SH = 256, 128", "SW, SH = 256, 256").replace("The Hearthguard's solid things", "The solid things of ten attacks of the Ember Archmage").replace("hearthguard/kit/make_kit.py", "ember_archmage/kit/ember_kit.py").replace("HearthguardModels", "EmberAModels").replace('"kit.blend"', '"ember_kit.blend"'); exec(compile(tail, SRC, "exec"))

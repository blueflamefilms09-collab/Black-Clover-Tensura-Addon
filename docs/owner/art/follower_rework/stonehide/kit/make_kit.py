"""Models the solid things of the Stonehide Brute's four newer attacks in Blender (bpy), saves kit.blend beside this file and writes StoneModels.java.
  <python with bpy> make_kit.py <StoneModels.java to write> <magic_kit_stone.png>"""
from kitlib import *
def rough(pts, k): return [V(p) + (R.rand(3) - .5) * 2 * k for p in pts]
def slab(w, h, d, k=.12, bev=.18):
    """a block with all its corners knocked off: 24 points"""
    o = []
    for x in (-1, 1):
        for y in (-1, 1):
            for z in (-1, 1): b = bev * R.uniform(.6, 1.5); o += [(x * (w - b), y * h, z * d), (x * w, y * (h - b), z * d), (x * w, y * h, z * (d - b))]
    return rough(o, k * .3)
# ================================================================== Club Quake
# the great knob that the pebbles build round the club: its axis is +y, the handle comes in from below; a fat rock with eight studs, a red cloth band under it, ember light in the joints
lump((0, 0, 0), (.80, .86, .80), "ember", 16, wild=.08, k=15)
for i in range(5): a = T * i / 5 + .3; hull([V(math.cos(a), .12 * (-1) ** i, math.sin(a)) * .62 + V(p) * 1. for p in slab(.36, .34, .36, .1, .12)], "rock", W * 1.05, k=16)
for i in range(3): a = T * i / 3; hull([V(math.cos(a) * .36, .66, math.sin(a) * .36) + V(p) for p in slab(.30, .28, .30, .1, .10)], "rock", W * 1.08, k=16)
loft(rings([(-1.10, .30, .30), (-.86, .40, .40), (-.66, .46, .46)], 8), "cloth", k=16, caps=(True, False)); hull([(.30, -.95, .28), (.52, -1.05, .34), (.40, -1.75, .46), (.22, -1.62, .42), (.34, -1.2, .20)], "cloth"); done("knob", .6, .5)
# one knuckle of the fist that is buried under him: it looks outward (+z). The first bone comes up from the ground, the joint is the highest place, the second bone goes down and out
def bone(rows, cell, n=8, sq=.55, **q):
    """rings across a way: (y, z, half width, half depth, how far it leans forward)"""
    g = []
    for y, z, a, b, lean in rows:
        c, s = math.cos(lean), math.sin(lean); r = []
        for j in range(n): t = T * (j + .5) / n; u, v = math.cos(t), math.sin(t); f = mix(1, min(1.4, 1 / max(abs(u), abs(v))), sq) * R.uniform(.96, 1.05); r.append((u * a * f, y - v * b * f * s, z + v * b * f * c))
        g.append(r)
    loft(g, cell, **q)
bone([(-1.6, -.80, .78, .66, 0), (.70, -.70, .82, .70, .05), (1.62, -.52, .86, .76, .30), (2.12, -.10, .84, .78, .95), (1.98, .42, .82, .72, 1.6)], "rock", caps=(False, True), k=12)
bone([(1.92, .30, .80, .70, 1.75), (1.20, .86, .80, .62, 2.35), (.20, 1.16, .74, .56, 2.8), (-.60, 1.22, .66, .50, 3.1)], "rock", col=W * .96, caps=(False, True), k=12)
for x in (-.40, 0, .40): hull([(x - .06, 2.10, .42), (x + .06, 2.10, .42), (x - .05, 2.62, -.34), (x + .05, 2.62, -.34), (x, 2.0, -.2)], "dark")        # the wrinkles over the joint
lump((.40, 2.34, -.80), (.36, .20, .30), "turf", 9, wild=.2); lump((-.62, 1.5, -.9), (.24, .16, .26), "turf", 8, wild=.2); done("knuckle", 1.2, .42)
# two torn pieces of the ground: grass above, soil below, tipped up by what pushes from beneath; the lower edge at y 0, its outer side +z
for nr, (w, h) in enumerate(((1.05, .95), (.80, .72))):
    top = [(-w, h * .72, -.16), (-w * .45, h, -.24), (w * .30, h * .86, -.20), (w, h * 1.02, -.14)]; bot = [(-w * .92, -.3, .05), (w * .92, -.3, .05)]
    f = [V(p) for p in top]; b = [V(p) + V(0, -.06, .52) for p in top]; lo, lb = [V(p) for p in bot], [V(p) + V(0, 0, .62) for p in bot]
    hull([*rough(f, .04), *rough([x + V(0, -.02, .34) for x in f], .04), *lo, *[x + V(0, 0, .36) for x in lo]], "earth"); hull([*[x + V(0, .03, .30) for x in f], *b, *[x + V(0, 0, .32) for x in lo], *lb], "turf", top=("side", .5)); done(f"clod{nr}", .6, .55)
# ================================================================== Boulder Toss: one round boulder in four quarters (each cut face is hot stone), its middle at 0; turf and a mole hill sit on it
u = [V(math.cos(i * 2.39996) * math.sqrt(1 - q * q), q, math.sin(i * 2.39996) * math.sqrt(1 - q * q)) for i in range(26) for q in [1 - 2 * (i + .5) / 26]]; ball = [v * V(1.32, 1.18, 1.28) * R.uniform(.93, 1.05) for v in u]
def quarter(sx, sz):
    bm = bmesh.new(); [bm.verts.new(tuple(p)) for p in ball]; r = bmesh.ops.convex_hull(bm, input=bm.verts[:]); bmesh.ops.delete(bm, geom=list({g for g in r["geom_interior"] + r["geom_unused"] if isinstance(g, bmesh.types.BMVert)}), context="VERTS"); bmesh.ops.dissolve_limit(bm, angle_limit=.12, verts=bm.verts[:], edges=bm.edges[:])
    cuts = []
    for no in ((-sx, 0, 0), (0, 0, -sz)):
        o = bmesh.ops.bisect_plane(bm, geom=bm.verts[:] + bm.edges[:] + bm.faces[:], dist=1e-4, plane_co=(0, 0, 0), plane_no=no, clear_outer=True); cuts.append([[V(*v.co) for v in e.verts] for e in o["geom_cut"] if isinstance(e, bmesh.types.BMEdge)])
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:])
    for f in bm.faces[:]:
        if V(*f.normal) @ f.calc_center_median() < 0: f.normal_flip()
    mesh(bm, "rock", k=13, top=("pale", .82))
    for ax, keep in ((0, 2), (2, 0)):                                      # the two cut faces: fans of hot stone from the middle
        pts = [V(p) for p in {tuple(np.round(q, 4)) for f in Q for q in f[0]} if abs(p[ax]) < .012]; s = (sx, sz)[ax // 2]; pts = [p for p in pts if p[keep] * (sz if keep == 2 else sx) > -.01]; c = V(0, 0, 0); pts.sort(key=lambda p: math.atan2(p[1], p[keep] * (sz if keep == 2 else sx)))
        for a, b in zip(pts, pts[1:]): face([c, a, b], "magma", k=17, tint=0, out=V(*((-sx, 0, 0) if ax == 0 else (0, 0, -sz))))
for nr, (sx, sz) in enumerate(((1, 1), (1, -1), (-1, 1), (-1, -1))): quarter(sx, sz); done(f"quarter{nr}", .4, .75)
# the lawn it tore out with it, the roots that hang over its sides, the mole hill
cap = [(math.cos(T * j / 9) * (1.06 + .10 * (-1) ** j), .62 + .10 * (j % 3), math.sin(T * j / 9) * (1.04 + .1 * (-1) ** j)) for j in range(9)]; hull([*cap, *[(x * .72, 1.27, z * .72) for x, _, z in cap], *[(x * .92, y - .2, z * .92) for x, y, z in cap]], "side", top=("turf", .45), k=15)
for a, l in ((.4, 1.2), (1.5, .8), (2.7, 1.35), (4.0, 1.0), (5.2, 1.25)): c, s = math.cos(a), math.sin(a); tube([(V(c * 1.12, .62, s * 1.12), .07), (V(c * 1.44, .62 - .35 * l, s * 1.40), .06), (V(c * 1.36 - s * .16, .62 - .75 * l, s * 1.36 + c * .16), .045), (V(c * 1.46 - s * .30, .62 - l, s * 1.46 + c * .30), .015)], "root", n=3, caps=(False, False))
for a in (.9, 2.2, 3.4, 4.6, 5.9): c, s = math.cos(a) * .88, math.sin(a) * .88; [hull([(c - .05, 1.18, s), (c + .05, 1.18, s + .03), (c, 1.18, s - .05), (c + d, 1.18 + h, s + e)], "turf") for d, e, h in ((.10, .06, .36), (-.09, .05, .30))]
done("lawn", .5, .6)
hull([(math.cos(T * j / 8) * .56, 0, math.sin(T * j / 8) * .56) for j in range(8)] + [(math.cos(T * j / 7) * .30, .36 + .05 * (j % 2), math.sin(T * j / 7) * .30) for j in range(7)], "earth", W * 1.1); done("hill", .3, .6)
loft(rings([(-.30, .20, .20), (.10, .23, .21), (.30, .20, .19), (.42, .09, .09)], 7), "fur", W * 1.35, k=20); hull([(-.10, .20, .17), (.10, .20, .17), (-.08, .32, .15), (.08, .32, .15), (0, .24, .40), (0, .30, .38)], "fur", W * 1.5, k=20); hull([(-.055, .22, .37), (.055, .22, .37), (-.04, .31, .37), (.04, .31, .37), (0, .26, .46)], "pink")
for s in (1, -1): hull([(s * x, y, z) for x, y, z in ((.16, .02, .12), (.30, .0, .16), (.18, .14, .20), (.32, .16, .20), (.24, .20, .34), (.18, .04, .32), (.32, .06, .32))], "pink"); face([(s * .11 - .025, .315, .185), (s * .11 + .025, .315, .185), (s * .11 + .025, .36, .165), (s * .11 - .025, .36, .165)], "dark", out=(0, .3, 1))
done("mole", .3, .6)
# his own club, put into the ground beside him while both hands are busy: a small likeness, its foot at y 0, the knob up
loft(rings([(-.1, .055, .055), (.55, .07, .07), (.86, .08, .08)], 6), "bark", k=20); loft(rings([(.18, .085, .085), (.40, .09, .09)], 6), "cloth", k=20); lump((0, 1.05, 0), (.24, .25, .24), "ember", 12, k=20); [hull([V(math.cos(T * i / 4) * .20, 1.06, math.sin(T * i / 4) * .20) + V(p) for p in slab(.10, .11, .10, .03, .03)], "rock", k=20) for i in range(4)]; done("club", .2, .6)
# and the shield, leaning beside it: a small likeness of the monolith, its foot at y 0, its face +z
f = [(-.36, 0), (.36, 0), (.38, .95), (.22, 1.24), (-.22, 1.24), (-.38, .95)]; hull([(x, y, z) for x, y in f for z in (-.06,)] + [(x * .9, .04 + y * .95, .08) for x, y in f], "rock", W * 1.1, k=20); hull([(0, .30, .06), (.17, .62, .06), (0, .94, .06), (-.17, .62, .06), (0, .62, .15)], "hot", kind=GEM, k=20); done("shield", .2, .6)
# ================================================================== Shield Bash: a whole piece of canyon wall, 3.4 wide and 3.6 high, its worn face towards +z, flat behind; ledges in and out like the layers, a small bent tree on top
LEV = [(-.5, 1.72, 1.02), (.45, 1.78, 1.06), (.50, 1.52, .82), (1.15, 1.58, .86), (1.20, 1.78, 1.04), (1.62, 1.74, 1.00), (1.67, 1.44, .74), (2.50, 1.50, .80), (2.55, 1.70, .98), (3.10, 1.62, .92), (3.45, 1.40, .72)]
ed = [R.uniform(.86, 1.10, 9) for _ in range(6)]
def rim(y, a, b, i): xs = [-1, -.92, -.45, .05, .50, .95, 1]; f = ed[i // 2 % 6]; return [(a * xs[j] * (1 if 0 < j < 6 else .98), y, (.0 if j in (0, 6) else b * f[j])) for j in range(7)] + [(a * .96, y, -.62), (-a * .96, y, -.62)]
g = [rim(y, a, b, i) for i, (y, a, b) in enumerate(LEV)]
loft(g, "strata", k=20, tint=.03, caps=(False, False), along=(0, 1, 0)); hull([V(p) + V(0, d, 0) for p in g[-1] for d in (-.06, .14)], "side", top=("turf", .5)); lump((-.95, 3.62, .1), (.36, .22, .30), "rock", 10)
done("wall", 1.0, .45)
tube([((.55, 3.35, 0), .17), ((.62, 4.0, .05), .12), ((.42, 4.5, .02), .10), ((.60, 5.0, .0), .06)], "bark", n=5, caps=(False, False)); tube([((.48, 4.35, .02), .07), ((-.05, 4.75, .12), .04)], "bark", n=4, caps=(False, False)); [hull([V(p) + V(R.rand(3) - .5) * V(s) * .35 for p in [(x + a * s[0], y + b * s[1], z + c * s[2]) for a, b, c in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -.75, 0), (0, 0, 1), (0, 0, -1), (.7, .6, .6), (-.7, .6, -.6), (.7, .55, -.7), (-.7, .55, .7), (.75, -.35, .7), (-.75, -.35, -.7))]], "leaf", W * q) for x, y, z, s, q in ((.68, 5.20, 0, (.86, .48, .74), 1.06), (-.22, 4.92, .14, (.60, .36, .54), .94), (1.18, 4.80, -.12, (.48, .30, .44), .90))]; done("tree", .8, .5)
# ================================================================== Stonewall Bellow: a natural arch, the wind hole of a canyon, 6.6 wide and 6.0 high, thick, no two sides alike; it stands on the ground, the hole looks along z
C = [(-2.62, -.6, 1.02, .86), (-2.62, .6, .92, .80), (-2.50, 1.7, .84, .72), (-2.34, 2.8, .84, .70), (-1.80, 3.90, .90, .70), (-.80, 4.72, .84, .66), (.38, 4.92, .74, .62), (1.52, 4.56, .80, .66), (2.26, 3.62, .84, .72), (2.60, 2.45, .76, .74), (2.76, 1.2, .92, .84), (2.86, .2, 1.12, .98), (2.86, -.6, 1.18, 1.02)]
g = []
for i, (x, y, r, d) in enumerate(C):
    p, q = C[max(0, i - 1)], C[min(len(C) - 1, i + 1)]; t = unit(V(q[0] - p[0], q[1] - p[1], 0)); o = V(-t[1], t[0], 0)
    if i in (0, 12): o = V(-1 if i == 0 else 1, 0, 0)
    f = [1.12, .92, 1.08, .95, 1.10, .90, 1.05, .94][i % 8]; g.append([V(x, y, 0) + o * math.cos(T * (j + .5) / 8) * r * f * 1.08 * R.uniform(.92, 1.08) + V(0, 0, 1) * math.sin(T * (j + .5) / 8) * d * 1.08 * R.uniform(.92, 1.08) for j in range(8)])
loft(g, "strata", k=18, tint=.04, caps=(False, False), along=(0, 1, 0)); lump((-1.45, 5.20, .05), (.66, .36, .54), "strata", 11, k=18); lump((-1.30, 5.60, .0), (.46, .24, .40), "rock", 10); hull([(x, y, z) for x, y, z in ((.0, 5.52, -.4), (.0, 5.52, .4), (1.2, 5.34, -.4), (1.2, 5.34, .4), (.2, 5.76, -.25), (.9, 5.68, .25), (.5, 5.80, 0), (-.2, 5.3, 0), (1.4, 5.10, 0))], "turf")
for x, z, s in ((-3.3, .5, .6), (3.75, -.5, .55), (3.2, 1.15, .5), (-2.5, -1.25, .5)): lump((x, .15, z), (s, s * .8, s), "rock", 10)
done("arch", 1.6, .42)
# the crust that grows over him, in pieces that lie round a shoulder (middle at 0, his outer side +x), an arm (down from 0, +z in front) and the breast
def plates(rows, n, a0, a1, cell="crust", th=.05, k=24):
    for y0, y1, r0, r1 in rows:
        for i in range(n):
            p, q = mix(a0, a1, (i + .04) / n), mix(a0, a1, (i + .96) / n); f = lambda a, y, r: V(math.sin(a) * r, y, math.cos(a) * r); j = R.uniform(0, th); m = V(math.sin((p + q) / 2), .1, math.cos((p + q) / 2)); hull([f(p, y0, r0 + j), f(q, y0, r0 + j), f(q, y1, r1 + j), f(p, y1, r1 + j), f(p, y0, r0 - .05), f(q, y0, r0 - .05), f(q, y1, r1 - .05), f(p, y1, r1 - .05), f((p + q) / 2, (y0 + y1) / 2, max(r0, r1) + j + .07)], cell, k=k, skip=-m)
for a, b, s in ((0, .12, 1.), (1.6, .02, .85), (3.1, .10, .95), (4.7, .0, .9)): hull([V(math.sin(a) * .20 + .10, b + .10, math.cos(a) * .22) + V(p) * s for p in slab(.22, .18, .22, .08, .08)], "crust", k=22)
hull([V(.20, .36, 0) + V(p) for p in slab(.18, .15, .20, .08, .07)], "crust", k=22); hull([(.30, .1, .1), (.30, .1, -.1), (.62, .34, 0), (.34, .30, .06), (.34, .30, -.06)], "rock", k=20); done("shoulder", .4, .6)
plates([(-.36, -.02, .27, .29), (-.72, -.40, .29, .27)], 4, 0, T); done("cuff", .3, .6)
plates([(-.62, -.26, .40, .42), (-.24, .06, .44, .40)], 4, -1.35, 1.35); done("breast", .3, .6)
# ------------------------------------------------------------------ broken stones for all four: about one block
lump((0, 0, 0), (.50, .40, .46), "rock", 11, wild=.2); done("stone0", .3, .8)
hull(slab(.46, .26, .38, .3, .16), "strata", k=20, tint=.08); done("stone1", .3, .8)
hull([(-.5, -.2, -.2), (-.45, .22, -.2), (-.5, -.1, .26), (-.3, .28, .2), (.42, -.24, -.16), (.6, .1, -.06), (.3, .24, .16), (.5, -.12, .2)], "pale", tint=.08); done("stone2", .3, .8)
# ================================================================== Club Quake again: ONE fist that breaks out of the ground in front of him (the five loose knuckles above are not written any more; they stay in the list so that the dice for everything after them fall the same)
del MODELS["knuckle"]
# a finger, folded: the big knuckle over the origin, the first bone goes out (+z) to the second joint, the second bone goes down into the ground
FINGER = [(.95, -.75, .56, .50, .55), (1.62, -.42, .66, .62, .85), (2.02, .06, .70, .66, 1.45), (1.92, .52, .60, .54, 1.80), (1.74, .98, .56, .50, 1.85), (1.55, 1.42, .65, .56, 2.25), (1.08, 1.62, .60, .48, 2.95), (.40, 1.52, .55, .42, 3.25), (-.60, 1.36, .50, .40, 3.25)]
bone(FINGER, "rock", col=W * 1.12, caps=(True, False), k=12, sq=.45)
for z, y, w in ((-.16, 2.50, .40), (.16, 2.56, .44), (.42, 2.44, .36)): hull([(-w, y, z - .05), (w, y, z - .05), (-w * .8, y + .10, z), (w * .8, y + .10, z), (-w, y - .06, z + .06), (w, y - .06, z + .06)], "dark")        # wrinkles over the knuckle
for d in (-.13, .13): hull([(-.36, 1.86 + d * -.6, 1.56 + d), (.36, 1.86 + d * -.6, 1.56 + d), (-.36, 1.96 + d * -.6, 1.72 + d), (.36, 1.96 + d * -.6, 1.72 + d), (0, 1.80 - d * .6, 1.70 + d)], "dark")
done("finger", 1.0, .42)
# the back of the hand: it comes out of the ground behind the knuckles, with four cords that run to them; the knuckles stand at z 0, x +-.68 and +-2.04
g = []
for z, y, w, h in ((-2.0, -.55, 2.1, .5), (-1.35, .40, 2.45, .75), (-.70, 1.02, 2.66, .85), (.10, 1.25, 2.66, .80)): g.append([(w * u * R.uniform(.97, 1.03), y + h * v * R.uniform(.94, 1.06), z) for u, v in ((-1, -1), (-1.04, 0), (-.86, .62), (-.35, .82), (.35, .86), (.88, .66), (1.05, 0), (1, -1))])
loft(g, "rock", col=W * 1.0, k=12, caps=(False, True))
for x in (-2.04, -.68, .68, 2.04): hull([(x * .82 + d, y + e, z) for d, y, z in ((-.13, .92, -1.5), (.13, .92, -1.5), (-.20, 1.84, -.55), (.20, 1.84, -.55)) for e in (0, -.3)] + [(x * .82, 1.12, -1.45), (x * .9, 2.02, -.6)], "rock", W * 1.18, k=12)
lump((-1.35, 1.30, -1.15), (.42, .20, .34), "turf", 9, wild=.2); lump((1.7, .85, -1.45), (.34, .20, .28), "turf", 8, wild=.2); done("hand", 1.4, .42)
# the thumb on his left (+x): out of the ground beside the hand, one joint, and its last bone lies across the first two fingers, with a pale nail
P = [((2.75, -.9, -1.3), .54), ((3.02, -.05, -.75), .58), ((3.18, .42, .10), .52), ((3.12, .60, 1.05), .50), ((2.95, .72, 1.80), .62), ((2.30, .80, 2.36), .54), ((1.40, .80, 2.62), .47), ((.86, .78, 2.66), .28)]
tube(P, "rock", W * 1.15, n=8, k=12)
hull([(x, y - .16, z - .08) for x, y, z in ((1.70, 1.28, 3.10), (1.70, .72, 3.12), (.98, .74, 3.06), (.98, 1.14, 3.04), (1.62, 1.18, 3.22), (1.62, .82, 3.22), (1.04, .84, 3.16), (1.04, 1.06, 3.16))], "pale", W * 1.1, k=16)
for d in (0, .26): hull([(2.95 - d, 1.29, 1.62 + d * .6), (2.62 - d, 1.21, 2.02 + d * .6), (3.02 - d, 1.29, 1.70 + d * .6), (2.70 - d, 1.21, 2.10 + d * .6), (2.84 - d, 1.40, 1.84 + d * .6)], "dark")
done("thumb", 1.0, .42)
write(*sys.argv[1:3], "The Stonehide Brute's solid things")

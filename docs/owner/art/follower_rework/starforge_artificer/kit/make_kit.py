"""Models the solid things of the Starforge Artificer's attacks in Blender: the star-anvil, the great hammer, half a pair of tongs, half a horseshoe, the quenching trough, the horn of star metal, the drawplate, the plates of the observatory with telescope and stand, board, nozzle and valve of the bellows,
crucible, bail and chain link, rivet, and the bull (trunk, head, horns, legs, tail). Unwraps them onto magic_kit_artificer.png, bakes the soft shade of joints into the corners' colours, saves kit.blend beside this file and writes ArtificerModels.java (drawn by Props.thing and ArtificerMoves).
  <python with bpy> make_kit.py <ArtificerModels.java to write> <magic_kit_artificer.png>
Blocks, y up, fronts look along +z. The modelling helpers and the export are those of granite_warden/kit/make_kit.py (read, not changed)."""
import os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
src = open(os.path.join(HERE, "../../granite_warden/kit/make_kit.py"), encoding="utf8").read(); a, b = src.index("import base64"), src.index("# ================================================================== the lion"); exec(src[a:b])
END = src[src.index("# ------------------------------------------------------------------ into Blender"):].replace("GraniteModels", "ArtificerModels").replace("Granite Warden", "Starforge Artificer").replace("granite_warden", "starforge_artificer")
def slab(x0, x1, y0, y1, z0, z1, cell, c=.05, **q): stone(x0, x1, y0, y1, z0, z1, cell, c, **q)
def turned(rows, cell, n=8, axis="y", caps=(True, True), **q):
    """a turned piece through (radius, along) rows; axis y or z"""
    f = (lambda c, s, r, h: V(s * r, h, c * r)) if axis == "y" else (lambda c, s, r, h: V(c * r, s * r, h)); loft([[f(math.cos(T * (j + .5) / n), math.sin(T * (j + .5) / n), r, h) for j in range(n)] for r, h in rows], cell, caps=caps, **q)
def picture(pts, cell, col=W, kind=MATTE): x, y, a, b = AT[cell]; quad(pts, [(x + .3, y + b - .3), (x + a - .3, y + b - .3), (x + a - .3, y + .3), (x + .3, y + .3)], col, kind)

# ================================================================== the star-anvil, 3 high, 5 long: horn along +x, heel along -x
def ring4(y, x0, x1, z, c=.14): return [V(*p) for p in ((x0 + c, y, z), (x1 - c, y, z), (x1, y, z - c), (x1, y, -z + c), (x1 - c, y, -z), (x0 + c, y, -z), (x0, y, -z + c), (x0, y, z - c))]
loft([ring4(0, -1.35, 1.35, .92), ring4(.34, -1.35, 1.35, .92)], "steel"); loft([ring4(.34, -1.42, 1.42, .98), ring4(.50, -1.42, 1.42, .98)], "copper", kind=METAL)
loft([ring4(.50, -1.2, 1.2, .80), ring4(.82, -.80, .80, .56), ring4(1.25, -.66, .66, .50), ring4(1.62, -.80, .80, .56), ring4(1.90, -1.25, 1.15, .70)], "steel", W * .95, caps=(False, False))
loft([ring4(1.90, -1.55, 1.30, .76), ring4(2.72, -1.55, 1.30, .76)], "steel", W * 1.05); loft([ring4(2.72, -1.62, 1.36, .82), ring4(2.88, -1.62, 1.36, .82)], "copper", kind=METAL)
loft([ring4(2.88, -1.56, 1.30, .76), ring4(3.0, -1.52, 1.26, .72)], "steel", W * 1.5, caps=(False, True))
hull([(x, y, z * s) for s in (1, -1) for x, y, z in ((-1.5, 2.88, .72), (-1.5, 2.25, .66), (-2.35, 2.88, .66), (-2.35, 2.62, .6))], "steel", W * 1.02); hull([(x, y, z * s) for s in (1, -1) for x, y, z in ((-2.30, 2.94, .70), (-2.44, 2.94, .70), (-2.30, 2.56, .64), (-2.44, 2.60, .64))], "copper", kind=METAL)
n = 8; loft([[V(x, 2.86 + cy + min(0, math.sin(T * (j + .5) / n) * r) * 1.35 + max(0, math.sin(T * (j + .5) / n) * r) * .15, math.cos(T * (j + .5) / n) * r) for j in range(n)] for x, r, cy in ((1.28, .74, -.02), (1.75, .62, .0), (2.25, .42, .04), (2.7, .20, .09), (2.95, .04, .13))], "steel", W * 1.18)

for s in (1, -1): picture([V(-.52 * s, 1.93, .775 * s), V(.52 * s, 1.93, .775 * s), V(.52 * s, 2.69, .775 * s), V(-.52 * s, 2.69, .775 * s)], "badge", W * 1.1); [slab(x - .09, x + .09, .10, .26, .90 * s - .05, .90 * s + .05, "brass", .03, kind=METAL) for x in (-1.0, -.33, .33, 1.0)]
done("anvil", .5, .55)

# ================================================================== the great hammer: the follower's own, as big as a tree. y 0 = where the head's middle hangs, the haft goes down along -y (5.4), it strikes along +x
for s in (1, -1):
    o = lambda x, h, w, c=.10: [V(s * x, a, b) for a, b in ((-h + c, -w), (h - c, -w), (h, -w + c), (h, w - c), (h - c, w), (-h + c, w), (-h, w - c), (-h, -w + c))]
    loft([o(.52, .66, .62), o(.68, .66, .62)], "copper", kind=METAL); loft([o(.68, .60, .56), o(1.42, .60, .56)], "steel", caps=(False, False)); loft([o(1.42, .67, .63), o(1.60, .67, .63)], "copper", kind=METAL); loft([o(1.60, .56, .52), o(1.78, .50, .46)], "face", W * 1.1)
    for z in (.57, -.57): slab(.80 * s - .0 if s > 0 else -1.30, 1.30 if s > 0 else -.80, -.10, .10, z - .02, z + .02, "eye", .01, kind=GEM)
for y in (1, -1):
    for z in (1, -1): loft(path([((-.56, y * .46, z * .42), .08, .08), ((-.28, y * .60, z * .54), .08, .08), ((.28, y * .60, z * .54), .08, .08), ((.56, y * .46, z * .42), .08, .08)], 4), "brass", kind=METAL)
turned([(.17, -5.0), (.17, -.95), (.30, -.80), (.40, -.62)], "steel", 6, caps=(False, True))
for y in (-1.5, -2.9, -4.3): turned([(.17, y - .12), (.25, y - .08), (.25, y + .08), (.17, y + .12)], "copper", 6, caps=(False, False), kind=METAL)
turned([(.10, -5.5), (.28, -5.38), (.28, -5.1), (.16, -4.98)], "copper", 6, kind=METAL); turned([(.20, .60), (.10, .72), (.02, .95)], "copper", 6, kind=METAL); done("hammer", .35, .6)

# ================================================================== half a pair of tongs: the pivot at 0, its jaw goes down (-y) on the side of -x, its rein up on the side of +x. Turned half round it is the other half
def strap(rows, cell, col=W, **q):
    """a flat forged bar: rows of (x, y, half width in x-y, z middle, half thickness)"""
    P = [V(r[0], r[1], r[3]) for r in rows]; R_ = []
    for i, r in enumerate(rows): d = unit(P[min(i + 1, len(P) - 1)] - P[max(0, i - 1)]); o = unit(V(d[1], -d[0], 0)); w, t = r[2], r[4]; c = .35 * t; R_.append([P[i] + o * a + V(0, 0, b) for a, b in ((-w, -t + c), (-w, t - c), (-w + c, t), (w - c, t), (w, t - c), (w, -t + c), (w - c, -t), (-w + c, -t))])
    loft(R_, cell, col, **q)
strap([(.86, 3.30, .06, 0, .07), (.80, 2.4, .075, .0, .08), (.52, 1.2, .095, .02, .09), (.16, .36, .13, .08, .08), (0, .04, .20, .09, .075), (-.22, -.22, .17, .06, .09), (-.62, -.62, .14, 0, .15), (-.74, -1.02, .13, 0, .20), (-.60, -1.42, .14, 0, .25), (-.26, -1.66, .15, 0, .30), (-.03, -1.72, .08, 0, .30)], "steel", W * 1.05)
turned([(.17, .10), (.17, .22), (.09, .27)], "brass", 8, "z", kind=METAL)
strap([(.875, 3.48, .09, 0, .10), (.86, 3.30, .10, 0, .11), (.845, 3.10, .09, 0, .10)], "copper", kind=METAL); strap([(-.70, -.98, .155, 0, .215), (-.725, -1.10, .155, 0, .23)], "copper", kind=METAL, caps=(True, True)); done("tong", .25, .6)

# ================================================================== half a horseshoe (the side of +x), flat in x-y, the toe up at y 1, the open end down; the hinge at the toe
A = [(0, 1.0), (.33, .93), (.60, .72), (.76, .40), (.78, .02), (.70, -.38), (.54, -.74)]; rows = []
for i, (x, y) in enumerate(A): rows.append((x, y, .17 - .012 * i, 0, .075))
strap(rows, "ingot", W, k=20); hull([V(.52 + a, -.78 + b, c) for a in (-.14, .14) for b in (-.09, .08) for c in (-.12, .08)], "ingot", W * .92)
for i in (1, 2, 3, 4): x, y = [(A[i][q] + A[i + 1][q]) / 2 for q in (0, 1)]; [quad([V(x - .045, y - .06, s * .079), V(x + .045, y - .06, s * .079), V(x + .045, y + .06, s * .079), V(x - .045, y + .06, s * .079)][::s], [(241, 49), (254, 49), (254, 62), (241, 62)]) for s in (1, -1)]
done("shoe", .15, .7)

# ================================================================== the quenching trough: oak, 4.6 long (x), iron-bound, open at the top. y 0 = the ground
for s in (1, -1): hull([(x * a, y, s * z) for a in (1, -1) for x, y, z in ((2.2, .16, .52), (2.3, 1.18, .80), (2.2, .16, .64), (2.3, 1.18, .94))], "oak", W * (1.02 if s > 0 else .94)); hull([(s * x, y, z * a) for a in (1, -1) for x, y, z in ((2.08, .10, .60), (2.24, .10, .60), (2.18, 1.26, .90), (2.36, 1.26, .90))], "oak", W * .9)
slab(-2.2, 2.2, .10, .24, -.62, .62, "oak", .02, col=W * .6)
for x in (-1.45, 0, 1.45):
    for s in (1, -1): hull([(x + a, y, s * z) for a in (-.13, .13) for y, z in ((.08, .60), (.08, .70), (1.22, .92), (1.22, 1.0))], "band", kind=METAL)
    slab(x - .13, x + .13, .04, .10, -.68, .68, "copper", .01)
for s in (1, -1): slab(-2.42, 2.42, 1.16, 1.28, s * .90 - .13, s * .90 + .13, "band", .03, kind=METAL); slab(s * 1.75 - .16, s * 1.75 + .16, 0, .14, -.78, .78, "oakend", .03, col=W * .8); slab(s * 2.28 - .10, s * 2.28 + .10, 1.16, 1.28, -.84, .84, "band", .03, kind=METAL); loft(path([((s * 2.32, .62, -.24), .05, .05), ((s * 2.56, .52, -.17), .05, .05), ((s * 2.56, .52, .17), .05, .05), ((s * 2.32, .62, .24), .05, .05)], 5), "steel", W * 1.3)
done("trough", .4, .5)

# ================================================================== the horn of star metal, 2.5 long: root at y 0, it bends towards +x; twisted ridges
H_ = []; nn = 8
for i, f in enumerate(np.linspace(0, 1, 10)): r = .44 * (1 - f) ** .75 * (1 + .07 * (i % 2)) + .015; c = V(1.05 * f ** 2.1, 2.45 * f - .25 * f * f, 0); d = unit(V(2.2 * f ** 1.1, 2.45 - .5 * f, 0)); o = V(d[1], -d[0], 0); H_.append([c + (o * math.cos(T * (j + .28 * i) / nn) + V(0, 0, 1) * math.sin(T * (j + .28 * i) / nn)) * r * (1 + .12 * (j % 2)) for j in range(nn)])
loft(H_, "night", W * 1.35, kind=METAL, k=20); done("horn", .3, .7)

# ================================================================== the drawplate, 1.5 wide: it hangs from two rings; the bright hole is the middle one
slab(-.75, .75, -.75, .75, -.09, .09, "copper", .04, kind=METAL)
for s in (1, -1): picture([V(-.72 * s, -.72, .095 * s), V(.72 * s, -.72, .095 * s), V(.72 * s, .72, .095 * s), V(-.72 * s, .72, .095 * s)], "draw", W * 1.15)
for x in (-.48, .48): loft([[V(x + math.cos(a) * r, .92 + math.sin(a) * r, z) for r, z in ((.13, -.04), (.21, -.04), (.21, .04), (.13, .04))] for a in [T * i / 8 for i in range(9)]], "brass", kind=METAL, caps=(False, False))
done("plate", .15, .7)

# ================================================================== the observatory: radius 2.6. A gore is an eighth of the dome, hinged at its foot (y 0, z = 2.6 looks outward); it closes at 78 degrees. SLIT = half as wide, the two shutters before the telescope
def gore(half, name, rows=5):
    Rr, th, top = 2.6, .10, math.radians(80); half *= .995; at_ = lambda a, e, r: V(math.sin(a) * math.cos(e) * r, math.sin(e) * r * 1.06, math.cos(a) * math.cos(e) * r); cols = 2 if half > .3 else 1
    for i in range(rows):
        e0, e1 = top * i / rows, top * (i + 1) / rows
        for j in range(cols):
            a0, a1 = -half + 2 * half * j / cols, -half + 2 * half * (j + 1) / cols; f = [at_(a0, e0, Rr), at_(a1, e0, Rr), at_(a1, e1, Rr), at_(a0, e1, Rr)]; x, y, w_, h_ = AT["plate"]; u = lambda a, e: (x + 32 + a / .3927 * 15.6 * (1 if cols == 2 else 1), y + h_ - .5 - (h_ - 1) * e / top); quad(f, [u(a0, e0), u(a1, e0), u(a1, e1), u(a0, e1)], W, METAL)
            q = [at_(a, e, Rr - th) for a, e in ((a1, e0), (a0, e0), (a0, e1), (a1, e1))]; X, Y, *_ = AT["night"]; v = lambda a, e: (X + 64 + a * 78, Y + 122 - 116 * e / top); quad(q, [v(a1, e0), v(a0, e0), v(a0, e1), v(a1, e1)], W * 1.15)
        for s in (1, -1):                                       # a raised rib along both edges
            b0, b1 = s * half, s * (half - .055 / max(.3, math.cos((e0 + e1) / 2))); p = lambda a, e, r: at_(a, e, r); g = [p(b0, e0, Rr + .07), p(b1, e0, Rr + .07), p(b1, e1, Rr + .07), p(b0, e1, Rr + .07)]; g = g if s < 0 else [g[1], g[0], g[3], g[2]]; quad(g, skin(g, unit(g[0]), "brass", 16), W, METAL)
            z = [p(b1, e0, Rr), p(b1, e0, Rr + .07), p(b1, e1, Rr + .07), p(b1, e1, Rr)]; z = z if s > 0 else [z[1], z[0], z[3], z[2]]; quad(z, skin(z, V(1, 0, 0), "copper"), W * .7, METAL)
            z = [p(b0, e0, Rr - th), p(b0, e0, Rr + .07), p(b0, e1, Rr + .07), p(b0, e1, Rr - th)]; z = z if s < 0 else [z[1], z[0], z[3], z[2]]; quad(z, skin(z, V(1, 0, 0), "copper"), W * .8, METAL)
    f = [at_(half, top, Rr + .07), at_(-half, top, Rr + .07), at_(-half, top, Rr - th), at_(half, top, Rr - th)]; quad(f, skin(f, V(0, 1, 0), "copper"), W); done(name, .3, .75)
gore(math.pi / 8, "gore"); gore(math.pi / 16, "slit")
turned([(.62, -.16), (.62, .0), (.50, .10), (.20, .22), (.12, .34)], "copper", 8, caps=(True, False), kind=METAL); turned([(.09, .32), (.17, .42), (.09, .54), (.02, .82)], "brass", 6, kind=METAL); done("cap", .2, .7)
turned([(2.72, 0), (2.84, .05), (2.84, .20), (2.72, .26), (2.52, .26)], "band", 16, caps=(False, False), kind=METAL); done("sill", .3, .7)
# the telescope: it looks along +z, turns round 0
turned([(.30, -1.0), (.34, -.95), (.34, -.80), (.24, -.76), (.24, -.2), (.31, -.16), (.31, .02), (.27, .06), (.30, .9), (.40, .94), (.40, 1.10), (.36, 1.10)], "brass", 8, "z", caps=(True, False), kind=METAL); turned([(.12, -1.35), (.16, -1.28), (.16, -1.0)], "copper", 8, "z", caps=(True, False), kind=METAL)
oc = [V(math.cos(T * (j + .5) / 8) * .37, math.sin(T * (j + .5) / 8) * .37, 1.08) for j in range(8)]; x, y, *_ = AT["lens"]; uv = lambda p: (x + 8 + p[0] / .37 * 7.6, y + 8 - p[1] / .37 * 7.6); [quad([oc[i] for i in f], [uv(oc[i]) for i in f], W * 1.2, GEM) for f in ((7, 0, 1, 2), (7, 2, 3, 6), (6, 3, 4, 5))]; done("scope", .2, .7)
# a leg of the observatory, 1.6 high: foot, slender shaft with a collar, a fork that carries the sill
slab(-.24, .24, 0, .12, -.24, .24, "steel", .03, col=W * 1.2); turned([(.17, .12), (.09, .24), (.075, .75), (.13, .80), (.13, .90), (.075, .95), (.09, 1.32), (.18, 1.42), (.18, 1.62)], "copper", 6, kind=METAL); done("pillar", .3, .7)

# ================================================================== the bellows: a board like a drop, 3 long (z 0 = the hinge at the nozzle, it goes back along -z), 2 wide; and the nozzle that looks along +z
O = [(0, 0), (.30, -.05), (.62, -.60), (.98, -1.35), (1.02, -1.95), (.80, -2.55), (.40, -2.88), (0, -2.98)]; O = O + [(-x, z) for x, z in O[-2:0:-1]]
top = [V(x, .07, z) for x, z in O]; bot = [V(x, -.07, z) for x, z in O]; m_ = len(O); X, Y, *_ = AT["board"]; uv = lambda p: (X + 24 + p[0] * 22, Y + 24 + (p[2] + 1.75) * 16)
for i in range(m_ // 2 - 1):
    f = [i + 0, i + 1, m_ - 2 - i, m_ - 1 - i] if i else None
    for L_, up in ((top, 1), (bot, -1)): f = [L_[(i) % m_], L_[(i + 1) % m_], L_[(m_ - i - 1) % m_], L_[(m_ - i) % m_]]; n_ = np.cross(f[2] - f[0], f[3] - f[1]); f = f if n_[1] * up > 0 else [f[j] for j in (1, 0, 3, 2)]; quad(f, [uv(p) for p in f], W * (1.05 if up > 0 else .8))
for i in range(m_): a_, b_ = i, (i + 1) % m_; w_ = 1.05; f = [bot[a_] * V(w_, 1.3, 1), bot[b_] * V(w_, 1.3, 1), top[b_] * V(w_, 1.3, 1), top[a_] * V(w_, 1.3, 1)]; n_ = np.cross(f[2] - f[0], f[3] - f[1]); c_ = sum(f) / 4 - V(0, 0, -1.6); f = f if n_ @ c_ > 0 else [f[j] for j in (1, 0, 3, 2)]; quad(f, skin(f, unit(c_), "copper"), W, METAL)
loft(path([((-.55, .06, -2.55), .07, .07), ((-.5, .34, -2.75), .07, .07), ((.5, .34, -2.75), .07, .07), ((.55, .06, -2.55), .07, .07)], 5), "grip"); done("board", .2, .75)
turned([(.42, -.55), (.46, -.45), (.46, -.25), (.36, -.18), (.24, .55), (.30, .62), (.30, .78), (.22, .80)], "brass", 8, "z", caps=(True, False), kind=METAL); turned([(.20, .79), (.10, .3)], "hole", 8, "z", caps=(False, True)); done("nozzle", .2, .7)

# ================================================================== the crucible: 2.4 high, 2.6 wide, black, copper-bound, its lip looks along +z; it hangs by two pins at y 1.45 (the middle of its turn is y 1.45)
cup = [(.72, 0), (1.02, .12), (1.24, .75), (1.28, 1.45), (1.20, 2.05), (1.26, 2.12), (1.26, 2.36), (1.08, 2.38), (1.04, 2.0), (1.06, 1.3), (.8, .4)]; n = 12; R_ = []
for i, (r, y) in enumerate(cup):
    lip = .34 if 5 <= i <= 8 else 0; R_.append([V(math.sin(T * j / n) * r, y - (.12 if lip and j == 0 else 0), math.cos(T * j / n) * r + (lip if j == 0 else 0)) for j in range(n)])
loft(R_[:6], "black", W * 1.25, caps=(True, False), k=12); loft(R_[5:9], "copper", caps=(False, False), kind=METAL); loft(R_[8:], "black", W * .8, caps=(False, True), k=12)
turned([(1.27, .72), (1.36, .78), (1.38, .96), (1.29, 1.02)], "band", 12, caps=(False, False), kind=METAL)
for s in (1, -1): hull([V(s * x, 1.45 + a * .20, b * .20) for x in (1.2, 1.62) for a, b in ((1, .5), (1, -.5), (.5, 1), (.5, -1), (-1, .5), (-1, -.5), (-.5, 1), (-.5, -1))], "copper", kind=METAL)
for i in range(8): a = T * (i + .5) / 8; c = V(math.sin(a) * 1.385, .87, math.cos(a) * 1.385); lump(c, (.07, .07, .07), "brass", 6, kind=METAL)
done("crucible", .6, .5)
loft(path([((1.52, -.20, 0), .10, .16), ((1.55, .4, 0), .09, .14), ((1.45, 1.25, 0), .09, .14), ((.9, 1.75, 0), .09, .14), ((0, 1.95, 0), .11, .17), ((-.9, 1.75, 0), .09, .14), ((-1.45, 1.25, 0), .09, .14), ((-1.55, .4, 0), .09, .14), ((-1.52, -.20, 0), .10, .16)], 6), "steel", W * 1.25); turned([(.20, 1.82), (.28, 1.90), (.28, 2.10), (.16, 2.18)], "copper", 6, kind=METAL); done("bail", .2, .7)
# a chain link, .62 high, in the plane x-y
L_ = [(.0, .31), (.15, .24), (.18, .10), (.18, -.10), (.15, -.24), (0, -.31), (-.15, -.24), (-.18, -.10), (-.18, .10), (-.15, .24), (0, .31)]; loft(path([((x, y, 0), .055, .055) for x, y in L_], 4), "steel", W * 1.6, caps=(False, False)); done("link", .1, .7)
turned([(.10, -.42), (.10, .0), (.26, .0), (.25, .10), (.14, .20)], "copper", 6, kind=METAL); done("rivet", .1, .8)

# ================================================================== the bull; it looks along +z, 2.6 high at the hump, its feet at y 0, the middle between them at z 0
hide = "night"
def body(rows, cell=hide, sides=10, col=W * 1.25, square=.25, **q): loft(path(rows, sides, 0, .5, square), cell, col, k=22, **q)
def oval(z, y, w, h, sides=10, sag=0.): return [V(math.cos(T * (j + .5) / sides) * w, y + math.sin(T * (j + .5) / sides) * h * (1 if math.sin(T * (j + .5) / sides) > 0 else 1 + sag), z) for j in range(sides)]
loft([oval(-1.72, 1.92, .20, .22), oval(-1.60, 1.80, .50, .55), oval(-1.15, 1.72, .66, .64), oval(-.55, 1.62, .66, .66), oval(.05, 1.68, .72, .78), oval(.55, 1.86, .74, .88), oval(.95, 1.98, .62, .78), oval(1.32, 2.02, .46, .56), oval(1.58, 2.06, .36, .42)], hide, W * 1.25, k=22)
hull([V(x, y, z) for x, y, z in ((0, 2.76, .50), (.22, 2.62, .15), (-.22, 2.62, .15), (.30, 2.55, .85), (-.30, 2.55, .85), (0, 2.60, 1.25), (0, 2.45, -.35), (.36, 2.3, .5), (-.36, 2.3, .5))], hide, W * 1.4, k=22)      # the hump
hull([V(x, y, z) for x, y, z in ((.10, 1.40, 1.45), (-.10, 1.40, 1.45), (.10, .92, .98), (-.10, .92, .98), (.10, 1.0, .55), (-.10, 1.0, .55), (.16, 1.7, 1.3), (-.16, 1.7, 1.3), (.16, 1.4, .5), (-.16, 1.4, .5))], hide, W * 1.0, k=22)                      # the dewlap
done("bull_trunk", .5, .6)
# the head; the joint with the neck at 0, the muzzle forward and down
loft([[V(x * w, y * h + c, z) for x, y in ((1, -.5), (1, .5), (.55, 1), (-.55, 1), (-1, .5), (-1, -.5), (-.6, -1), (.6, -1))] for z, w, h, c in ((-.10, .26, .32, 0), (.12, .38, .38, .02), (.42, .34, .33, -.04), (.72, .23, .25, -.12), (.92, .22, .22, -.17), (1.06, .20, .16, -.19))], hide, W * 1.3, k=22)
hull([V(s * x, y, z) for s in (1, -1) for x, y, z in ((.24, -.33, .84), (.26, -.05, .86), (.18, -.35, 1.10), (.19, -.06, 1.12), (.10, .02, .98))], "steel", W * 1.35)
for s in (1, -1): hull([V(s * x, y, z) for x, y, z in ((.30, .22, .02), (.34, .10, .04), (.62, .24, -.06), (.60, .10, -.02), (.80, .14, -.10), (.44, .14, -.10))], hide, W * 1.5, k=22); lump((s * .12, -.14, 1.115), (.055, .045, .03), "hole", 6)
lump((0, .40, .14), (.26, .14, .22), "steel", 9, col=W * 1.1); done("bull_head", .25, .65)
for s in (1, -1): loft(path([((s * .22, .30, .06), .15, .15), ((s * .52, .34, .08), .135, .135), ((s * .88, .40, .16), .115, .115), ((s * 1.10, .62, .30), .09, .09), ((s * 1.14, .92, .42), .055, .055), ((s * 1.06, 1.16, .50), .008, .008)], 7), "copper", W * 1.15, METAL, k=20)
done("bull_horns", .1, .8)
# legs: from the joint (0) down along -y. front and hind upper, one lower for all (its hoof at -.95)
loft(path([((0, .30, 0), .25, .38), ((0, -.1, 0), .27, .36), ((0, -.50, .02), .18, .22), ((0, -.72, 0), .15, .17)], 8, 0, .5, .3), hide, W * 1.2, k=22); done("bull_fore", .25, .7)
loft(path([((0, .35, .0), .27, .48), ((0, -.05, .02), .29, .46), ((0, -.45, -.04), .20, .27), ((0, -.76, -.10), .14, .16)], 8, 0, .5, .3), hide, W * 1.2, k=22); done("bull_hind", .25, .7)
loft(path([((0, .06, 0), .135, .15), ((0, -.25, 0), .095, .11), ((0, -.55, 0), .09, .10), ((0, -.66, .02), .13, .14)], 7, 0, .5, .3), hide, W * 1.3, k=22, caps=(True, False)); hull([V(x, y, z) for s in (1, -1) for x, y, z in ((.12 * s, -.64, .13), (.12 * s, -.64, -.12), (.16 * s, -.90, .22), (.16 * s, -.90, -.13))], "hoof", kind=METAL); done("bull_shin", .15, .75)
loft(path([((0, 0, 0), .06, .06), ((0, -.35, -.16), .05, .05), ((0, -.85, -.18), .04, .04), ((0, -1.0, -.17), .11, .11), ((0, -1.22, -.15), .09, .09), ((0, -1.42, -.12), .01, .01)], 6), hide, W * 1.5, k=22); done("bull_tail", .1, .8)

# ================================================================== the second helping: what glows is modelled in the cell "ingot" (nearly white), its colour comes from the drawing
def star5(cell, name, belly=.40, inner=.45, col=W, k=20):
    """a thick five-pointed star standing in x-y, a point up; both faces rise from the sharp rim to the middle"""
    P = [V(math.sin(T * j / 10) * (1 if j % 2 == 0 else inner), math.cos(T * j / 10) * (1 if j % 2 == 0 else inner), 0) for j in range(10)]
    for s in (1, -1):
        for j in range(10): a, b = P[j], P[(j + 1) % 10]; m = V(0, 0, s * belly); f = [b, m, m, a] if s > 0 else [a, m, m, b]; f = f if np.cross(f[2] - f[0], f[3] - f[1])[2] * s > 0 else f[::-1]; quad(f, skin(f, V(0, 0, s), cell, k), V(col) * (1.0 if (j % 2 == 0) == (s > 0) else .74))
    done(name, .2, .9)
star5("gold", "spark"); star5("ingot", "cast", .34); star5("night", "castnight", .34, col=W * 1.4, k=30)
# the bar: one link of it, a block long along +y, its corners broken
strap([(0, -.03, .5, 0, .5), (0, .5, .5, 0, .5), (0, 1.03, .5, 0, .5)], "ingot", k=14, caps=(True, True)); done("bar", .1, .9)
# the horn once more, white-hot
H2 = [[V(*p) for p in g] for g in H_]; loft(H2, "ingot", W, k=20); done("hornhot", .3, .7)
# the great hammer of light: two heads and a haft in glowing metal, brass where it is held together
for s in (1, -1):
    o = lambda x, h, w, c=.12: [V(s * x, a, b) for a, b in ((-h + c, -w), (h - c, -w), (h, -w + c), (h, w - c), (h - c, w), (-h + c, w), (-h, w - c), (-h, -w + c))]
    loft([o(.50, .70, .66), o(.70, .70, .66)], "brass", kind=METAL); loft([o(.70, .62, .58), o(1.42, .62, .58)], "ingot", caps=(False, False)); loft([o(1.42, .72, .68), o(1.64, .72, .68)], "brass", kind=METAL); loft([o(1.64, .60, .56), o(1.82, .52, .48)], "ingot")
for y in (1, -1):
    for z in (1, -1): loft(path([((-.56, y * .48, z * .44), .09, .09), ((-.28, y * .64, z * .58), .09, .09), ((.28, y * .64, z * .58), .09, .09), ((.56, y * .48, z * .44), .09, .09)], 4), "brass", kind=METAL)
turned([(.19, -5.0), (.19, -.95), (.32, -.80), (.42, -.62)], "ingot", 6, caps=(False, True))
for y in (-1.6, -3.0, -4.4): turned([(.19, y - .14), (.29, y - .08), (.29, y + .08), (.19, y + .14)], "brass", 6, caps=(False, False), kind=METAL)
turned([(.10, -5.5), (.30, -5.38), (.30, -5.1), (.18, -4.98)], "brass", 6, kind=METAL); done("lighthammer", .35, .6)
# the moulding box of the great star: a low five-cornered wall of brick with a copper rim, 1 = its points; open at the top
wall = lambda k, y: [V(math.sin(T * j / 10) * (1 if j % 2 == 0 else .52) * k, y, math.cos(T * j / 10) * (1 if j % 2 == 0 else .52) * k) for j in range(10)]
A_, B_, C_, D_ = wall(1.24, 0), wall(1.16, .22), wall(1.02, .22), wall(.98, .03)
for lo_, hi_, cell_, c_ in ((A_, B_, "sand", 1.25), (B_, C_, "copper", 1.1), (C_, D_, "sand", .7)):
    for j in range(10): i = (j + 1) % 10; f = [lo_[j], lo_[i], hi_[i], hi_[j]]; quad(f, skin(f, unit(np.cross(f[2] - f[0], f[3] - f[1])), cell_, 40), W * c_, METAL if cell_ == "copper" else MATTE)
for j in range(0, 10, 2): p = (B_[j] + C_[j]) / 2; lump((p[0] * .97, .235, p[2] * .97), (.035, .03, .035), "brass", 6, kind=METAL)
done("mould", .2, .7)
# the draw bench: two sills, two posts with braces that hold the plate, a tray for the lump behind it. It looks along +z, the hole is at y 1.15, z 0
for s in (1, -1):
    slab(s * .98 - .13, s * .98 + .13, 0, .20, -1.35, .75, "oak", .03); slab(s * .92 - .10, s * .92 + .10, .20, 2.12, -.14, .14, "oak", .03, col=W * 1.05); slab(s * .92 - .13, s * .92 + .13, 1.98, 2.20, -.17, .17, "copper", .03, kind=METAL); slab(s * .92 - .12, s * .92 + .12, .20, .36, -.18, .18, "copper", .03, kind=METAL)
    hull([(s * .92 + a, y, z + b) for a in (-.07, .07) for y, z in ((.20, -1.05), (1.35, -.12)) for b in (-.10, .06)], "oak", W * .9)
slab(-.98, .98, .18, .32, -1.25, -1.0, "oak", .03, col=W * .85); slab(-.98, .98, 2.02, 2.16, -.09, .09, "band", .02, kind=METAL)
hull([(x * a, y, z) for a in (1, -1) for x, y, z in ((.30, .62, -.85), (.42, .84, -.95), (.30, .62, -.38), (.42, .84, -.28))], "black", W * 1.5); slab(-.10, .10, .20, .64, -.72, -.52, "steel", .02)
done("bench", .4, .6)
# what the big tongs press together: a lump of star metal, 1 = its half height, a waist where the jaws bite
rng_ = np.random.default_rng(5); L_ = []
for y, r in ((-1, .45), (-.75, .85), (-.3, .80), (0, .66), (.35, .80), (.8, .72), (1.05, .30)): L_.append([V(math.cos(T * j / 8) * r * rng_.uniform(.86, 1.14), y + rng_.uniform(-.07, .07), math.sin(T * j / 8) * r * rng_.uniform(.86, 1.14)) for j in range(8)])
loft(L_, "ingot", W, k=20); done("lump", .2, .8)
# the glowing jaw of one half of the tongs: sits over the dark one
strap([(-.735, -.90, .15, 0, .225), (-.74, -1.02, .155, 0, .23), (-.60, -1.42, .165, 0, .275), (-.26, -1.66, .175, 0, .325), (-.02, -1.745, .10, 0, .325)], "ingot", W); done("jaw", .1, .9)
exec(END)

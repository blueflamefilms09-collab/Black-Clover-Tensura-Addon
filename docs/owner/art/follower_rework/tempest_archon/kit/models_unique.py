# part of make_kit.py: what the seven of the Unique (and the old wind's hail) need
lump((0, 0, 0), (1, .92, .86), "ice", 12, kind=GEM); done("hail", .2, .9)
def box(c, r, cell, col=W, kind=MATTE, skip=()):
    """a plain block; each side takes its piece of the picture in its own proportion"""
    x, y, w, h = AT[cell]; c, r = V(c), V(r)
    for a in range(3):
        b, d = [(2, 1), (0, 2), (0, 1)][a]
        for s in (1, -1):
            if (a, s) in skip: continue
            n = V(0, 0, 0); n[a] = s; e = lambda u, v: (lambda p: (p.__setitem__(a, s * r[a]), p.__setitem__(b, u * r[b]), p.__setitem__(d, v * r[d]), c + p)[-1])(V(0., 0., 0.)); fx_, fy_ = min(1, r[b] / max(r[b], r[d]) * max(1, h / w)), min(1, r[d] / max(r[b], r[d])); q = [(-1, -1), (1, -1), (1, 1), (-1, 1)]
            face([e(*p) for p in q], [(x + w / 2 + p[0] * (w / 2 - .4) * fx_, y + h / 2 - p[1] * (h / 2 - .4) * fy_) for p in q], n, col, kind)
def slab(outline, z0, z1, cell, col=W, kind=MATTE):
    """a flat thing cut out of a board: outline round in x, y"""
    x, y, w, h = AT[cell]; P_ = [V(*p) for p in outline]; lo, hi = np.min(P_, 0), np.max(P_, 0); uv = lambda p: (x + .4 + (w - .8) * (p[0] - lo[0]) / (hi[0] - lo[0]), y + h - .4 - (h - .8) * (p[1] - lo[1]) / (hi[1] - lo[1])); n = len(P_); m = sum(P_) / n
    for z, s in ((z1, 1), (z0, -1)):
        for i in range(0, n, 2): t = [m, P_[i], P_[(i + 1) % n], P_[(i + 2) % n]]; face([V(*p, z) for p in t], [uv(p) for p in t], (0, 0, s), col, kind)
    for i in range(n): a, b = P_[i], P_[(i + 1) % n]; face([V(*a, z0), V(*b, z0), V(*b, z1), V(*a, z1)], [uv(a), uv(b), uv(b), uv(a)], V(*((a + b) / 2 - m), 0), col * .85, kind)
# ================================================================== the columns: a foot, a drum (1 high, one of them chipped), a head with gold leaves. The axis is y
box((0, .10, 0), (.86, .10, .86), "marble", W * .93, skip=((1, -1),)); turned(9, [(.80, .20), (.84, .30), (.70, .40), (.64, .46)], "marble", 2); done("col_foot", .3, .75)
turned(9, [(.60, -.5), (.585, .5)], "flute", 2); disc(8, .585, .5, "marble"); disc(8, .60, -.5, "marble", -1); done("col_drum", .3, .85)
turned(9, [(.60, -.5), (.59, .18)], "flute", 2, wob=lambda a, yy: 1 - .16 * (yy > 0) * max(0, math.sin(a * 2 + 1))); hull([(math.sin(T * k / 7) * (.57 - .1 * (k % 2)), .16, math.cos(T * k / 7) * (.57 - .1 * (k % 2))) for k in range(7)] + [(.36, .5, .22), (-.05, .5, .42), (-.42, .34, -.2), (.1, .5, -.44), (.46, .5, -.15), (-.36, .5, .24)], "marble"); disc(8, .60, -.5, "marble", -1); done("col_chip", .3, .85)
turned(9, [(.56, 0), (.60, .10), (.58, .16), (.66, .50), (.90, .78)], "leaf", 2, kind=METAL, v=[(0, .1), (.1, .15), (.1, .6), (.6, 1)])
for k in range(5): a = T * (k + .5) / 5; s, c = math.sin(a), math.cos(a); lock([(s * .60, .16, c * .60), (s * .82, .50, c * .82), (s * 1.02, .62, c * 1.02), (s * 1.06, .44, c * 1.06)], .24, "leaf", 3, 3, .35, up=(s, 0, c))
box((0, .87, 0), (.92, .09, .92), "marble"); done("col_head", .25, .75)
# ================================================================== rain that rises: the full cloud with its flat dark side down, a heavy drop (round above, its tail hangs), the crown of a splash
melt([((0, .7, 0), (2.5, 1.0, 2.2)), ((-2.3, .5, .3), (1.6, .8, 1.5)), ((2.4, .5, -.2), (1.7, .8, 1.5)), ((-1.0, 1.5, -.3), (1.3, 1.0, 1.2)), ((1.1, 1.6, .2), (1.35, 1.0, 1.25)), ((.1, 2.2, 0), (.9, .7, .9)), ((.4, .5, 1.9), (1.8, .7, 1.1)), ((-.4, .5, -1.9), (1.8, .7, 1.1)), ((-3.5, .35, -.2), (.8, .5, .8)), ((3.7, .35, .2), (.8, .5, .8))], 115, .24, 2, .06, lambda n, p: sky(n, p, (.55, .75, .4), .20) * mix(V(.66, .72, .86), W, min(1, max(0, p[1]) / 2.4))); done("rain_cloud", .8, .85)
turned(8, [(.02, -1.25), (.12, -.75), (.34, -.25), (.46, .12), (.40, .42), (.18, .60), (.02, .64)], "water", 1); done("bead", .1, 1)
R_ = lambda i, j: (lambda a, pk: V(math.sin(a), 0, math.cos(a)) * [.78, .95, 1.30 + .12 * pk, 1.62 + .15 * pk][j] + V(0, [0, .34, .74 + .16 * pk, .86 + .62 * pk][j], 0))(T * i / 12, (1, .1, .7, 0)[i % 4]); x, y, w, h = AT["water"]
for i in range(12):
    for j in range(3):
        f = [R_(i, j), R_(i + 1, j), R_(i + 1, j + 1), R_(i, j + 1)]; m = sum(f) / 4; o = V(m[0], -.8, m[2]); u = (i % 4) / 4; uv = [(x + .4 + (w - .8) * a, y + h - .4 - (h - .8) * b) for a, b in ((u, j / 3), (u + .25, j / 3), (u + .25, (j + 1) / 3), (u, (j + 1) / 3))]; t0, t1 = .66 + .12 * j, .78 + .12 * j; face(f, uv, o, [W * t0, W * t0, W * t1, W * t1], GEM); face(f, uv, -o, [W * t0 * .8, W * t0 * .8, W * t1 * .8, W * t1 * .8], GEM)
for i in range(0, 12, 2): p = R_(i, 3) * V(1.12, 1.10, 1.12) + V(0, .12, 0); lump(p, (.11, .14, .11), "water", 6, col=W * 1.15, kind=GEM)
done("splash", .1, 1)
# ================================================================== the jars: painted clay, two handles, a wax lid; a shard; the small storm that lived in it
turned(10, [(.16, -.62), (.20, -.54), (.13, -.48)], "clay", 2, W * .8); disc(10, .16, -.62, "clay", -1, W * .6); turned(10, [(.13, -.48), (.34, -.22)], "clay", 2); turned(10, [(.34, -.22), (.46, .02), (.42, .22)], "jar", 1); turned(10, [(.42, .22), (.24, .36), (.17, .46), (.17, .56), (.24, .62)], "clay", 2, W * .95); disc(10, .22, .60, "clay", 1, W * .3)
for s in (1, -1): tub([((s * .16, .54, 0), .045), ((s * .38, .60, 0), .05), ((s * .52, .42, 0), .05), ((s * .43, .16, 0), .045)], "clay", 4, col=W * .85)
done("jar", .15, .75)
turned(8, [(.25, 0), (.26, .06), (.16, .12), (.07, .16), (.09, .24)], "wax", 1); disc(8, .09, .24, "wax"); done("lid", .1, .9)
x, y, w, h = AT["jar"]; f = [V(-.26, -.16, 0), V(.22, -.20, .02), V(.30, .10, .0), V(-.12, .24, -.02)]; uv = [(x + 8, y + 34), (x + 26, y + 34), (x + 28, y + 14), (x + 8, y + 12)]; face(f, uv, (0, 0, 1)); face([p - V(0, 0, .05) for p in f], [(228, 70), (240, 70), (240, 82), (228, 82)], (0, 0, -1), W * .7)
for i in range(4): a, b = f[i], f[(i + 1) % 4]; face([a, b, b - V(0, 0, .05), a - V(0, 0, .05)], [(228, 66), (244, 66), (244, 68), (228, 68)], (a + b) / 2, W * .85)
done("shard", .1, 1)
sp = [((math.cos(a) * r + .05, .62 + math.sin(a) * r, 0), q) for a, r, q in ((4.2 + .55 * i, .12 + .068 * i, .13 + .017 * i) for i in range(11))]
melt([(c, (q, q, q * 1.15)) for c, q in sp] + [((-.42, -.25, .02), .25), ((-.28, -.55, 0), .19), ((-.10, -.80, .02), .14), ((.06, -1.0, 0), .09)], 150, .055, 1, None, lambda n, p: sky(n, p, (.55, .75, .4), .24), "cloud", 26.); done("curl", .15, .85)
# ================================================================== the rainbow: one step of it, 1 long along y; x across (its half width is 1), z = its top (0 to 1). It is laid along the arch and dyed seven times
x, y, w, h = AT["white"]
for i in range(14):
    a, b = i / 14, (i + 1) / 14
    for s in (1, -1): face([V(s, a, 0), V(s, b, 0), V(s, b, 1), V(s, a, 1)], [(x + 1, y + 14), (x + 8, y + 14), (x + 8, y + 8), (x + 1, y + 8)], (s, 0, 0), [W * .80, W * .80, W, W]); face([V(s, a, 1), V(s, b, 1), V(0, b, 1), V(0, a, 1)], [(x + 1, y + 8), (x + 8, y + 8), (x + 8, y + 1), (x + 1, y + 1)], (0, 0, 1), [W, W, W * .86, W * .86])
done("bow", .01, 1)
# ================================================================== the golden fleece: rolled up; laid round the shoulders like a tent, open in front, with a collar; the horns; a tuft of wool
FX, FY, FW, FH = AT["fleece"]
def curl(q, out, row, i, col, lift):
    """one thick lock: a cushion over four corners (upper two, lower two) with a whole painted curl on it"""
    q = [V(p) for p in q]; m = sum(q) / 4 + unit(V(out)) * lift; ox, oy = FX + (i % 3) * 16 + (8 if row % 2 else 0) , FY + (row % 4) * 16; uv = [(ox + .3, oy + .3), (ox + 15.7, oy + .3), (ox + 15.7, oy + 15.7), (ox + .3, oy + 15.7)]; c = (ox + 8, oy + 8)
    for k in range(4): n = (k + 1) % 4; face([q[k], q[n], m, m], [uv[k], uv[n], c, c], out, [W * col * .80, W * col * .80, W * col * 1.2, W * col * 1.2])
for k in range(8):
    for y0 in (-.5, 0.): P_ = lambda a, yy: V(math.sin(T * a / 8) * .5, yy, math.cos(T * a / 8) * .5); curl([P_(k, y0 + .5), P_(k + 1, y0 + .5), P_(k + 1, y0), P_(k, y0)], P_(k + .5, 0), int(y0 * 2) + 1, k, 1.05, .12)
for y0 in (.5, -.5): c8 = [V(math.sin(T * k / 8) * .5, y0, math.cos(T * k / 8) * .5) for k in range(8)]; e8 = [(FX + 8 + math.sin(T * k / 8) * 7.6, FY + 8 + math.cos(T * k / 8) * 7.6) for k in range(8)]; [face([c8[k] for k in j], [e8[k] for k in j], (0, y0, 0), W * 1.1) for j in ((0, 1, 6, 7), (1, 2, 5, 6), (2, 3, 4, 5))]
done("roll", .1, .95)
A_, B_ = 13, 6; prof = ((.52, 2.02), (.50, 1.74), (.98, 1.50), (1.56, 1.12), (2.02, .66), (2.34, .22), (2.44, .02))
def tent(i, j, inn=0.): a = math.radians(38) + (T - math.radians(76)) * (i + (.5 if j % 2 and 0 < i < A_ else 0)) / A_; r, yy = prof[j]; r = r * (1 + .05 * math.sin(i * 2.3 + j * 1.9) * min(1, j / 3)) - inn; return V(math.sin(a) * r, yy + (.08 * math.sin(i * 1.7) if 1 < j < 6 else 0) + (.38 * (1 - abs(i / A_ - .5) * 2) if j == 0 else 0) - inn * .4, math.cos(a) * r * .95)
for i in range(A_):
    for j in range(B_):
        f = [tent(i, j), tent(i + 1, j), tent(i + 1, j + 1), tent(i, j + 1)]; m = sum(f) / 4; o = V(m[0], [.0, .9, 1.2, .9, .5, .25][j], m[2]); curl(f, o, j, i, 1.12 - .035 * j, [.14, .22, .27, .30, .28, .18][j])
        if j < 5: g = [tent(i, j, .07), tent(i + 1, j, .07), tent(i + 1, j + 1, .07), tent(i, j + 1, .07)]; face(g, [(FX + 1, FY + 1), (FX + 40, FY + 1), (FX + 40, FY + 30), (FX + 1, FY + 30)], -o, W * V(.66, .55, .52))
def tuft(c, d, r, l, n=4): c, d = V(c), unit(V(d)); lock([c, c + d * l * .45 + V(0, .03, 0), c + d * l * .8 - V(0, .10 * l, 0), c + d * l * .72 - V(0, .38 * l, 0)], r, "fleece", n, 4, .8, (.95, 1.1))
for s in (1, -1): tuft((s * .30, 2.22, -.44), (s * .6, .7, .2), .28, .6, 3)
tuft((0, 2.42, -.50), (0, .8, .6), .32, .7); done("fleece", .35, .9)
for s, n_ in ((1, "horn_l"), (-1, "horn_r")): p = [V(s * (.10 * a + .06 * math.sin(a * .5)), math.sin(.9 + a) * r - .36, math.cos(.9 + a) * r * 1.05 - .28) for a in np.linspace(0, 7.9, 17) for r in [.46 * (1 - a / 12.5)]]; tub([(c, .20 * (1 - i / 17.5) ** .75) for i, c in enumerate(p)], "horn", 6); done(n_, .2, .9)      # from the brow back over the ear, down, and forward to the point, one turn and a third
# ================================================================== the windmill: the round tower (door side +z), the door, the cap with its axle, one arm with its three-cornered sail
turned(14, [(1.95, 0), (1.80, 1.2), (1.62, 2.7), (1.42, 4.3)], "wash", 2); turned(14, [(1.42, 4.3), (1.56, 4.36), (1.56, 4.52)], "pole", 7, W * .9)
for a, yy, r_ in ((2.0, 2.6, 1.66), (-1.6, 1.9, 1.74), (.05, 3.3, 1.55)): d = V(math.sin(a), 0, math.cos(a)); e = V(math.cos(a), 0, -math.sin(a)); c = d * r_ + V(0, yy, 0); q = [c - e * .24 - V(0, .30, 0), c + e * .24 - V(0, .30, 0), c + e * .24 + V(0, .30, 0) - d * .06, c - e * .24 + V(0, .30, 0) - d * .06]; x, y, w, h = AT["maw"]; face([p + d * .02 for p in q], [(x + 1, y + 15), (x + 15, y + 15), (x + 15, y + 1), (x + 1, y + 1)], d); [tub([(q[i] + d * .03, .045), (q[(i + 1) % 4] + d * .03, .045)], "blue", 4) for i in range(4)]
x, y, w, h = AT["maw"]; face([V(-.46, 0, 1.96), V(.46, 0, 1.96), V(.46, 1.55, 1.79), V(-.46, 1.55, 1.79)], [(x + 1, y + 15), (x + 15, y + 15), (x + 15, y + 1), (x + 1, y + 1)], (0, 0, 1)); [box((s * .54, .82, 1.90), (.09, .82, .12), "marble", W * .95) for s in (1, -1)]; box((0, 1.68, 1.84), (.66, .10, .16), "marble"); box((0, .07, 2.15), (.75, .07, .28), "marble", W * .9); done("mill", .6, .75)
x, y, w, h = AT["door"]; [face([V(0, 0, z), V(.90, 0, z), V(.90, 1.52, z - .02), V(0, 1.52, z - .02)], [(x + .4, y + h - .4), (x + w - .4, y + h - .4), (x + w - .4, y + .4), (x + .4, y + .4)], (0, 0, s), W * (1 if s > 0 else .7)) for z, s in ((.05, 1), (-.03, -1))]; box((.45, .02, .01), (.45, .02, .04), "blue"); done("mill_door", .1, 1)
turned(14, [(1.78, -.10), (1.70, .05), (1.30, .72), (.72, 1.35), (.10, 1.86)], "thatch", 4, v=[(0, .1), (0, .45), (.45, .8), (.8, 1)]); turned(14, [(1.40, .02), (1.78, -.10)], "thatch", 4, W * .55, v=[(0, .3)]); lump((0, 1.95, 0), (.16, .20, .16), "gold", 10, kind=METAL); tub([((0, .42, 1.0), .20), ((0, .42, 2.15), .17)], "pole", 6); lump((0, .42, 2.22), (.30, .30, .22), "gold", 10, kind=METAL); done("mill_cap", .4, .75)
box((0, 1.72, 0), (.055, 1.72, .05), "pole", skip=((1, -1),)); x, y, w, h = AT["sail"]; C_ = lambda u, v: V(.05 + 1.45 * u * (1 - v), .62 + 2.55 * v - .30 * u * (1 - v), .24 * math.sin(math.pi * min(1, u * 1.1)) * (1 - v) ** .5 + .03)
for i in range(3):
    for j in range(3): c = [(i / 3, j / 3), ((i + 1) / 3, j / 3), ((i + 1) / 3, (j + 1) / 3), (i / 3, (j + 1) / 3)]; [face([C_(*q) for q in c], [(x + .4 + (w - .8) * (1 - u), y + h - .4 - (h - .8) * v) for u, v in c], (0, 0, s), W * (1.02 if s > 0 else .86), LEAF) for s in (1, -1)]
done("mill_arm", .1, 1)
# ================================================================== the lyre: it looks along +z, its foot at 0
hull([(s * a, b, z) for s in (1, -1) for z, k in ((.30, 1.), (-.24, .9)) for a, b in ((.34 * k, 0), (.78 * k, .30), (.92 * k, .85), (.66 * k, 1.35), (.30 * k, 1.42))], "gold", kind=METAL)
x, y, w, h = AT["door"]; o_ = [(.28, .14), (.64, .38), (.76, .84), (.55, 1.24), (.24, 1.30), (-.24, 1.30), (-.55, 1.24), (-.76, .84), (-.64, .38), (-.28, .14)]; slab(o_, .28, .335, "blue"); lump((0, .74, .34), (.24, .24, .05), "gold", 10, kind=METAL); box((0, 1.02, .38), (.52, .05, .06), "gold", kind=METAL)
for s in (1, -1):
    w_ = bend([(s * .72, 1.0, 0), (s * 1.18, 1.75, 0), (s * 1.12, 2.55, 0), (s * .74, 3.20, 0), (s * .78, 3.85, 0), (s * 1.12, 4.22, 0), (s * 1.42, 4.02, 0)], 12); tub([(c, .19 - .085 * min(1, i / 9) + (.06 if i == 11 else 0)) for i, c in enumerate(w_)], "gold", 6, kind=METAL)
    lump((s * 1.38, 4.08, 0), (.20, .16, .14), "gold", 10, col=W * 1.1, kind=METAL); hull([(s * 1.50, 4.12, .06), (s * 1.50, 4.12, -.06), (s * 1.48, 3.98, .06), (s * 1.48, 3.98, -.06), (s * 1.82, 3.86, 0)], "red", W * 1.05); lump((s * 1.40, 4.13, .13), (.04, .04, .02), "maw", 6); lump((s * 1.40, 4.13, -.13), (.04, .04, .02), "maw", 6)
    for k in range(3): lock([(s * (.86 + .10 * k), 1.25 + .28 * k, 0), (s * (1.28 + .10 * k), 1.55 + .30 * k, 0), (s * (1.62 - .02 * k), 2.05 + .30 * k, .04)], .16, "leaf", 3, 4, .4)      # wing feathers at the shoulder
tub([((-1.05, 3.32, 0), .10), ((1.05, 3.32, 0), .10)], "gold", 6, kind=METAL); [lump((s * 1.08, 3.32, 0), (.15, .15, .15), "blue", 9, kind=GEM) for s in (1, -1)]
x, y, w, h = AT["sun"]; c = V(0, 3.86, 0); g_ = [(math.cos(T * k / 12) * .56, math.sin(T * k / 12) * .56) for k in range(12)]
for z, s in ((.10, 1), (-.10, -1)):
    for i in range(5): j = (i, i + 1, 10 - i, 11 - i); face([c + V(*g_[k], z) for k in j], [(x + w / 2 + s * g_[k][0] / .56 * w * .47, y + h / 2 - g_[k][1] / .56 * h * .47) for k in j], (0, 0, s), W * 1.05, GEM)
for k in range(12): a, b = g_[k], g_[(k + 1) % 12]; face([c + V(*a, -.10), c + V(*b, -.10), c + V(*b, .10), c + V(*a, .10)], [(230, 110), (240, 110), (240, 114), (230, 114)], V(a[0] + b[0], a[1] + b[1], 0), W, METAL)
for k in range(8): a = T * (k + .5) / 8; d = V(math.cos(a), math.sin(a), 0); e = V(-d[1], d[0], 0); hull([c + d * .52 + e * .12 + V(0, 0, .06), c + d * .52 - e * .12 + V(0, 0, .06), c + d * .52 + e * .12 - V(0, 0, .06), c + d * .52 - e * .12 - V(0, 0, .06), c + d * (.86 if k % 2 else .98)], "gold", W * 1.1, METAL)
done("lyre", .35, .8)
# ================================================================== the ram's head of the fleece: it looks along +z, its neck hangs back and down into the collar; the horns are put on by the drawing
CREAM = W * V(1, .86, .52); loft(path([((0, -.72, -.62), .52, .46), ((0, -.30, -.42), .47, .44), ((0, .10, -.18), .44, .42), ((0, .34, .06), .40, .36)], 7), "fleece", W * 1.0)
lump((0, .44, .10), (.42, .34, .40), "fleece", 16, col=W * 1.06); loft(path([((0, .34, .24), .34, .33), ((0, .24, .56), .29, .27), ((0, .08, .90), .22, .20), ((0, -.02, 1.10), .17, .15)], 7), "marble", CREAM)
lump((0, .04, 1.17), (.13, .09, .07), "maw", 8, col=W * V(2.2, 1.1, .7)); box((0, -.13, 1.02), (.12, .055, .12), "marble", CREAM * .82); hull([(s * .10, y, z) for s in (1, -1) for y, z in ((.70, .30), (.62, .48), (.42, .42))], "fleece", W * 1.12)
for s in (1, -1):
    lump((s * .285, .34, .50), (.075, .11, .12), "light", 9, col=W * 1.1, kind=GEM); box((s * .350, .34, .50), (.02, .035, .085), "maw")
    lock([(s * .36, .22, .12), (s * .72, .20, .10), (s * .98, .02, .16), (s * 1.02, -.18, .22)], .20, "fleece", 4, 4, .45)
    tuft((s * .12, .70, .22), (s * .4, .15, .9), .20, .40, 3); tuft((s * .40, -.12, .10), (s * .8, -.6, .3), .22, .48, 3)
done("ram", .3, .9)

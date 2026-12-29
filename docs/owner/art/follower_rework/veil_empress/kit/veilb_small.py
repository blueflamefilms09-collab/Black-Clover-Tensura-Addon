# part of veilb_kit.py: the things of the five smaller attacks
# ------------------------------------------------------------------ Veil Cage: the gold top of a birdcage, its rim at y 0 with radius 1, a hook 2.1 above; the silk bow that ties it below
prof = [(0, 1.04), (.10, 1.10), (.20, 1.0), (.62, .66), (.95, .34), (1.12, .16)]
loft(rings([(y, r, r) for y, r in prof[:3]], 12), "gold", W, METAL, k=16, caps=(False, False)); loft(rings([(y, r, r) for y, r in prof[2:]], 12), "rosed", W, METAL, k=14, caps=(False, False), along=(0, 1, 0))
for i in range(6): a = T * i / 6; tube([((cos(a) * r * 1.03, y + .02, sin(a) * r * 1.03), .055) for y, r in ((.12, 1.08), (.62, .70), (1.12, .18))], "gold", W, METAL, n=4, k=14)
for i in range(12): a = T * i / 12; leaf((cos(a) * 1.06, .06, sin(a) * 1.06), (cos(a) * .25, -1, sin(a) * .25), (cos(a), .3, sin(a)), .42, .52, "petal1" if i % 2 else "petal2")
loft(rings([(1.10, .24, .24), (1.24, .28, .28), (1.38, .12, .12)], 8), "gold", W, METAL, k=16); tube([((0, 1.36, 0), .07), ((0, 1.62, 0), .07), ((.22, 1.80, 0), .07), ((.20, 2.04, 0), .07), ((-.02, 2.12, 0), .06), ((-.20, 1.98, 0), .03)], "gold", W, METAL, n=5, k=16); done("cagetop", .8, .6)
for s in (1, -1):                                                                   # a real bow: two loops of wide ribbon standing on edge, two smaller ones behind, two tails with cut ends
    for g, big, cell in ((0, 1., "rosep"), (.75, .74, "brocade")):
        way = [(.05, .02), (.55, .40), (1.10, .50), (1.42, .22), (1.15, -.06), (.55, -.08), (.05, .0)]; wide = [.12, .30, .36, .36, .36, .30, .12]; P = lambda x, y, z: V(s * (x * cos(g) * big) - z * sin(g) * s, .10 + y * big, z * cos(g) + x * sin(g) * big)
        strip([(P(x, y, -w), P(x, y, w)) for (x, y), w in zip(way, wide)], cell, W * (1 if g == 0 else .85))
    strip([((s * .02, .08, -.10), (s * .10, .08, .22)), ((s * .55, -.10, .15), (s * .45, -.08, .60)), ((s * 1.05, -.05, .30), (s * .90, -.10, .85)), ((s * 1.65, -.16, .35), (s * 1.35, -.16, 1.05))], "rosed")
lump((0, .10, .02), (.27, .25, .30), "gold", 14, W, wild=.05); done("silkbow", .6, .6)
# ------------------------------------------------------------------ Rain of Blossoms: gong in a lacquer stand (feet at 0), its disc by itself (it swings), the mallet, the old plum bough, one blossom, a cloud
for s in (1, -1): tube([((s * 1.05, 0, 0), .10), ((s * 1.05, 2.35, 0), .08)], "lacquer", V(1.4, 1.2, 1.2), METAL, n=6, k=12); box(*sorted((s * .80, s * 1.30)), 0, .16, -.45, .45, "lacquer", V(1.3, 1.1, 1.1), METAL, k=12); lump((s * 1.05, 2.45, 0), (.14, .16, .14), "gold", 10, W, METAL, wild=0)
tube([((-1.45, 2.30, 0), .05), ((-1.0, 2.18, 0), .09), ((0, 2.12, 0), .10), ((1.0, 2.18, 0), .09), ((1.45, 2.30, 0), .05)], "lacquer", V(1.4, 1.2, 1.2), METAL, n=6, k=12); done("gongstand", .8, .6)
G_n = 14; x0, y0, a_, b_ = AT["gong"]
for s in (1, -1):
    for r0, z0, r1, z1 in ((.80, .08, .66, .03), (.66, .03, .28, .06), (.28, .06, 0, .20)):
        for i in range(G_n): g, h = T * i / G_n, T * (i + 1) / G_n; P = [(cos(q) * r, sin(q) * r, z * s) for q, r, z in ((g, r0, z0), (h, r0, z0), (h, r1, z1), (g, r1, z1))]; P = P if s > 0 else P[::-1]; quad(P, [(x0 + a_ * (.5 + .485 * p[0] / .8), y0 + b_ * (.5 - .485 * p[1] / .8)) for p in P], W, METAL)
loft(rings([(-.08, .80, .80), (-.03, .84, .84), (.03, .84, .84), (.08, .80, .80)], G_n, turn=0, axis="z"), "copper", W * .8, METAL, k=14, caps=(False, False))
for s in (1, -1): tube([((s * .34, .74, 0), .03), ((s * .34, 1.12, 0), .03)], "rosep", W, n=4)
done("gongdisc", .6, .8)
tube([((0, 0, 0), .03), ((0, .85, 0), .035)], "lacquer", W * 1.3, METAL, n=5); tube([((0, .80, -.20), .10), ((0, .80, -.14), .15), ((0, .80, .14), .15), ((0, .80, .20), .10)], "brocade", W, n=8, k=18); done("mallet", .3, .8)
# the bough: black, crooked, 7.5 long along -x from its root at 0 (the root stays in the cloud), blossoms and buds along it
way_ = [((.6, .1, 0), .42), ((-.5, .30, .10), .36), ((-1.3, .02, .25), .31), ((-2.2, .38, .05), .27), ((-3.1, .16, -.25), .22), ((-4.0, .55, -.10), .17), ((-4.9, .34, .20), .13), ((-5.8, .72, .15), .09), ((-6.7, .56, -.05), .05), ((-7.4, .85, -.05), .02)]; tube(way_, "bark", V(.95, .80, .90), n=7, k=10)
for a, b, c, r in (((-1.3, .02, .25), (-1.9, -.70, .95), (-2.9, -.80, 1.4), .15), ((-2.2, .38, .05), (-2.6, 1.15, -.35), (-3.5, 1.55, -.45), .14), ((-3.1, .16, -.25), (-3.7, -.45, -.95), (-4.7, -.40, -1.3), .11), ((-4.0, .55, -.10), (-4.6, 1.15, .45), (-5.5, 1.35, .75), .09), ((-4.9, .34, .20), (-5.5, -.25, .55), (-6.4, -.30, .75), .07)): tube([(a, r), (b, r * .8), (c, r * .25)], "bark", V(.95, .80, .90), n=5, k=10)
R2 = np.random.RandomState(5)
for i, (p, r) in enumerate((((-1.0, .45, .35), .50), ((-1.9, -.62, 1.05), .55), ((-2.9, -.78, 1.45), .46), ((-2.2, .70, .2), .50), ((-2.7, 1.25, -.2), .56), ((-3.5, 1.58, -.40), .48), ((-3.1, -.05, .1), .44), ((-3.8, -.50, -.90), .50), ((-4.7, -.40, -1.25), .44), ((-4.1, .80, .1), .52), ((-4.7, 1.20, .55), .50), ((-5.5, 1.38, .80), .42), ((-5.0, .18, .4), .44), ((-5.6, -.28, .65), .46), ((-6.4, -.30, .78), .38), ((-6.0, .82, .25), .44), ((-7.0, .70, .05), .36))): n_ = V(R2.uniform(-.5, .5), R2.uniform(-.5, .6), 1 if i % 3 else -1); flower(p, n_, r * 1.12, cells=("petal2" if i % 2 else "petal0", "petal1"), rows=((5, 1., .3),), turn=i)
done("bough", 1.2, .6)
# one blossom as big as a plate, lies flat, looks up: five thick petals with gold edges over five darker ones; its heart
for i in range(5): a = T * i / 5; d = V(cos(a), 0, sin(a)); cup(d * .05 + V(0, .05, 0), d + V(0, .18, 0), (0, 1, 0), .62, .66, "petal2", W, bend=.22, n=1); a += T / 10; d = V(cos(a), 0, sin(a)); leaf(d * .05, d - V(0, .05, 0), (0, 1, 0), .56, .56, "petal1", W * .8)
pic(((-.2, .16, .2), (.2, .16, .2), (.2, .16, -.2), (-.2, .16, -.2)), "peony"); done("blossom", .3, .7)
# a thick cloud: a few big lumps, rose shadow below
for c, r in (((0, 0, 0), (1.5, 1.05, 1.2)), ((1.4, .25, .2), (1.3, 1.2, 1.1)), ((-1.1, -.15, .35), (1.0, .75, .85)), ((.5, .85, -.1), (1.1, .85, .9)), ((2.5, -.05, -.1), (1.0, .8, .9))): lump(c, r, "cloud", 24, W, GEM, wild=.0, k=2, tint=0)
x0, y0, a_, b_ = AT["pearl"]                                                         # its colour is a smooth light of its own: cream above, rose to plum below, no facets
for i in range(count()): p, uv, c, a, k = L_.Q[i]; L_.Q[i] = (p, [(x0 + 12 + j % 2, y0 + 12 + j // 2) for j in range(4)], [mix(V(.62, .34, .52), V(1.0, .93, .92), min(1, max(0, (x[1] + .95 + .10 * sin(x[0] * 5)) / 1.7)) ** .8) for x in p], a, k)
done("cloudbank", 1.2, .6)
# ------------------------------------------------------------------ Dancing Arrow: the court dancer of wood. Hips at y 0, head up to 1.35; arm and leg hang along -y from 0; the foot is an arrow head
loft(rings([(-.10, .13, .11), (.05, .17, .13), (.22, .10, .085), (.42, .155, .115), (.56, .17, .105), (.63, .06, .06), (.74, .05, .05)], 8), "wood", W, k=20); loft(rings([(.18, .125, .11), (.28, .125, .11)], 8), "gold", W, METAL, k=20, caps=(False, False)); loft(rings([(.40, .165, .125), (.57, .18, .115)], 8), "rosed", W, k=20, caps=(False, False))
lump((0, .92, 0), (.165, .20, .17), "pale", 16, W, wild=0, k=20); pic(((-.135, .78, .172), (.135, .78, .172), (.135, 1.06, .172), (-.135, 1.06, .172)), "face"); hull([(x * .19, .93 + y * .20, -.05 + z * .17) for x, y, z in ((1, 0, .3), (-1, 0, .3), (0, 1, .2), (.7, .7, .4), (-.7, .7, .4), (0, 0, -1), (.7, -.4, -.5), (-.7, -.4, -.5), (0, .6, -.8))], "hair", W, k=20); lump((0, 1.20, -.07), (.12, .12, .12), "hair", 12, W * 1.1, wild=0, k=20)
tube([((-.26, 1.16, -.07), .018), ((.26, 1.26, -.07), .018)], "gold", W, METAL, n=4)
tube([((0, 1.24, -.07), .03), ((0, 2.02, -.07), .022)], "lacquer", W * 1.4, METAL, n=5, k=20); tube([((0, 1.98, -.07), .035), ((0, 2.06, -.07), .035)], "gold", W, METAL, n=5, k=20)
for i in range(4): a = T * i / 4 + .4; d = V(cos(a), 0, sin(a)); pic([V(0, 1.42, -.07) + d * .02, V(0, 1.50, -.07) + d * .24, V(0, 1.94, -.07) + d * .24, V(0, 1.90, -.07) + d * .02], "feather", (0, 0, .5, 1), W * (1 if i % 2 else .8), LEAF)          # the feathers of the arrow are her headdress
done("dancer", .3, .8)
loft(rings([(0, .055, .055), (-.24, .045, .045), (-.27, .055, .055)], 6), "wood", W, k=20); done("dancerarm", .1, .9)
loft(rings([(0, .05, .05), (-.20, .035, .035), (-.24, .06, .02), (-.36, .02, .012)], 6), "wood", W, k=20); cup((0, .02, -.02), (.0, -1, -.35), (0, 0, -1), .52, .34, "wing", W, bend=.15, n=1); done("dancerhand", .1, .9)
loft(rings([(0, .085, .085), (-.40, .055, .055), (-.43, .065, .065)], 6), "wood", W, k=20); done("dancerthigh", .1, .9)
loft(rings([(0, .06, .06), (-.34, .035, .035), (-.40, .05, .05)], 6), "wood", W, k=20); hull([(.09, -.42, 0), (-.09, -.42, 0), (0, -.42, .035), (0, -.42, -.035), (0, -.80, 0)], "steel", W, METAL, k=20); loft(rings([(-.36, .06, .06), (-.43, .07, .07)], 6), "gold", W, METAL, k=20); done("dancershin", .1, .9)
tube([((0, .06, 0), .03), ((0, 0, 0), .05), ((0, -.09, 0), .09), ((0, -.12, 0), .10)], "gold", W, METAL, n=8, k=24); lump((0, -.14, 0), (.03, .03, .03), "lacquer", 8, W); done("bell", .1, .9)
# ------------------------------------------------------------------ Silver Gale: the carved rail with its brackets, 8 wide, y 0; one ring; the window behind (foot at 0, 5.6 high, 4.6 wide, round lattice top)
tube([((x, 0, 0), .13) for x in (-3.9, 3.9)], "lacquer", V(1.4, 1.2, 1.2), METAL, n=8, k=10)
for s in (1, -1):
    tube([((s * 3.75, 0, 0), .17), ((s * 3.95, 0, 0), .30), ((s * 4.15, 0, 0), .32), ((s * 4.40, 0, 0), .14), ((s * 4.62, 0, 0), .02)], "gold", W, METAL, n=8, k=14)
    for x in (1.3, 2.6): tube([((s * x - .12, 0, 0), .17), ((s * x + .12, 0, 0), .17)], "gold", W, METAL, n=8, k=14)
    for i in range(3): a = .5 + i * .55; cup((s * 3.95, .2, 0), (s * cos(a), sin(a) + .4, 0), (0, 0, 1), .85, .42, "ray", V(1, .82, .55), bend=.1, n=1)
flower((0, .16, .18), (0, .1, 1), .55, rows=((6, 1., .15), (5, .66, .55))); done("rail", .8, .7)
tube([(V(cos(T * k / 8) * .20, sin(T * k / 8) * .22, 0), .035) for k in range(9)], "gold", W, METAL, n=3, k=16); done("ring", .2, .8)
for s in (1, -1): box(*sorted((s * 2.3, s * 2.72)), 0, 4.4, -.22, .22, "lacquer", V(1.3, 1.1, 1.1), METAL, k=8); box(*sorted((s * 2.22, s * 2.80)), 4.2, 4.5, -.28, .28, "gold", W, METAL, k=10); box(*sorted((s * 2.22, s * 2.80)), 0, .3, -.28, .28, "gold", W, METAL, k=10)
for i in range(8): a, b = pi * i / 8, pi * (i + 1) / 8; hull([(cos(g) * r, 4.4 + sin(g) * r * .75, z) for g in (a, b) for r in (2.3, 2.74) for z in (-.22, .22)], "lacquer", V(1.3, 1.1, 1.1), METAL, k=8)
box(-2.8, 2.8, -.05, .35, -.35, .45, "lacquer", V(1.3, 1.1, 1.1), METAL, k=8); done("window", .8, .6)
# ------------------------------------------------------------------ Crown Mirage: one leaf of the screen (hinge at x 0, 1.5 wide to +x, 3.5 high): lacquer frame, gold ground, hinges; the painted lady is a picture of its own; and the ladies themselves
for a, b, c, d in ((0, .13, 0, 3.5), (1.37, 1.5, 0, 3.5), (.13, 1.37, .0, .42), (.13, 1.37, 3.18, 3.5)): box(a, b, c, d, -.06, .06, "lacquer", V(1.4, 1.2, 1.2), METAL, k=12)
face([(.13, .42, .02), (1.37, .42, .02), (1.37, 3.18, .02), (.13, 3.18, .02)], "gold", V(.92, .86, .90), METAL, k=11, out=(0, 0, 1)); face([(.13, .42, -.02), (1.37, .42, -.02), (1.37, 3.18, -.02), (.13, 3.18, -.02)], "brocade", W * .9, k=11, out=(0, 0, -1))
for y in (.6, 2.9): tube([((0, y - .14, 0), .09), ((0, y + .14, 0), .09)], "gold", W, METAL, n=6, k=16)
for x in (.10, 1.40): hull([(x - .09, 3.5, -.08), (x + .09, 3.5, -.08), (x - .09, 3.5, .08), (x + .09, 3.5, .08), (x, 3.78, 0)], "gold", W, METAL, k=16)
flower((.75, .21, .07), (0, 0, 1), .19, rows=((5, 1., .1),), heart=None); done("screenleaf", .8, .6)
for i in range(3): pic(((.17, .45, .035), (1.33, .45, .035), (1.33, 3.15, .035), (.17, 3.15, .035)), "panel%d" % i, kind=GEM); done("painted%d" % i, .1, 1.)
def lady(name, robe, sash, arms, lean, sway):
    n = 10; g = lambda y, a, b, x=0., z=0.: [(x + cos(T * j / n) * a * (1 + .07 * (j % 2)), y, z + sin(T * j / n) * b * (1 + .07 * (j % 2))) for j in range(n)]
    loft([g(.02, .62, .66, -sway, -.10), g(.30, .46, .48, -sway * .8, -.06), g(.75, .29, .28, -sway * .3), g(1.05, .19, .16)], robe, W, k=12, caps=(False, False), along=(0, 1, 0)); loft([g(1.0, .205, .175), g(1.20, .195, .165)], sash, W, k=14, caps=(False, False)); loft([g(1.18, .185, .155), g(1.42, .22, .15), g(1.52, .16, .11), g(1.58, .06, .06), g(1.68, .055, .055)], robe, W, k=12, caps=(False, False))
    i1 = count(); lump((0, 1.82, 0), (.150, .175, .155), "pale", 14, W, wild=0, k=20); pic(((-.125, 1.69, .160), (.125, 1.69, .160), (.125, 1.96, .160), (-.125, 1.96, .160)), "face"); hull([(x * .18, 1.85 + y * .18, -.05 + z * .16) for x, y, z in ((1, 0, .3), (-1, 0, .3), (0, 1, .2), (.7, .7, .4), (-.7, .7, .4), (0, 0, -1), (.7, -.6, -.5), (-.7, -.6, -.5))], "hair", W, k=20)
    lump((.13, 2.05, -.06), (.12, .12, .11), "hair", 9, W, wild=0, k=20); lump((-.13, 2.05, -.06), (.12, .12, .11), "hair", 9, W, wild=0, k=20); hull([(-.10, 1.99, .10), (.10, 1.99, .10), (0, 2.26, .05), (0, 2.0, .0), (-.14, 2.12, .05), (.14, 2.12, .05)], "gold", W, METAL, k=20); shift(i1, (lean * .35, 0, 0), rot("z", -lean * 12))
    for s, (e, h) in zip((1, -1), arms):
        p = V(s * .19, 1.44, 0); e, h = V(e), V(h); tube([(p, .075), (e, .085), (h, .10)], robe, W, n=6, k=14, caps=(False, False)); d = unit(h - e); tube([(h - d * .02, .04), (h + d * .16, .035)], "pale", W, n=5, k=20)
        cup(h - d * .28, V(0, -1, 0) + d * .15, np.cross(d, V(0, 1, 0)) + V(0, 0, .01), .85, .52, "wing", W, bend=.10 * s, n=2)       # the hanging bag of the sleeve
    done(name, .5, .7)
lady("lady0", "rosep", "gold", (((.50, 1.55, .05), (.72, 1.95, .10)), ((-.48, 1.28, .10), (-.90, 1.22, .15))), .5, .16); lady("lady1", "steel", "rosed", (((.45, 1.40, .15), (.80, 1.55, .35)), ((-.42, 1.62, .0), (-.52, 2.10, .05))), -.4, -.12); lady("lady2", "pearl", "rosep", (((.46, 1.62, .05), (.30, 2.12, .10)), ((-.46, 1.62, .05), (-.30, 2.12, .10))), .2, .10)

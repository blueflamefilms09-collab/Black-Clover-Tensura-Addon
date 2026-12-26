"""Amon, fire: he drives the greatsword into the ground, the ground cracks open red, flames climb him from the feet and each plate comes out of them forged red and cools. He flies on jets of fire, no wings. Dismissed, all of it burns off into the sword."""
STRIKE, HEAT, COOL = FULL + 8, (1, .42, .06), 1.
ON = {"greave_r": STRIKE + 3, "greave_l": STRIKE + 5, "belt": STRIKE + 9, "chest": STRIKE + 13, "gauntlet_l": STRIKE + 13, "gauntlet_r": STRIKE + 14, "vambrace_l": STRIKE + 16, "vambrace_r": STRIKE + 17, "pauldron_l": STRIKE + 19, "pauldron_r": STRIKE + 20,
      "helm": STRIKE + 22, "crest": STRIKE + 25, "ears": 999, "horn_l": STRIKE + 26, "horn_r": STRIKE + 26}
SUN, CLOAK, PULL = STRIKE + 28, STRIKE + 18, STRIKE + 34
GO = {p: 4 + (max(ON[q] for q in ON if ON[q] < 900) - v) * .55 if v < 900 else 0 for p, v in ON.items()}


def down(t): return smooth((t - STRIKE + 5) / 5) * (1 - smooth((t - PULL) / 9)) + window(t, OFF + 1, OFF + 26, 6, 7) + window(t, BLAST - 4, BLAST + 28, 4, 10)
def high(t): return window(t, FULL - 6, STRIKE - 4, 7, 5) + window(t, OFF - 7, OFF - 1, 6, 5) + window(t, CHARGE, BLAST - 5, 12, 4)
def pose(limb, t):
    e = flying(t)
    return limb_pose(limb, t, arm_r=72 * down(t) + 160 * high(t) - 18 * e, arm_l=66 * down(t) - 18 * e, out_r=16 * e - 14 * down(t), out_l=20 * e - 30 * down(t), nod=12 * high(t) - 14 * down(t))
def weapon(t):
    d, e = down(t), flying(t)
    return s.Matrix.Translation(hand(t)) @ s.R("Z", 18 * e) @ s.R("X", 4 + 176 * d - 122 * e) @ s.R("Z", 180)
def blade(t, y): return (weapon(t) @ s.T(0, y, 0)).translation


def new(t, f):
    gl = .85 + .15 * math.sin(t * .22)
    x, y = (t - HALF) / 9, (t - OFF - 31) / 7
    k = 0 if x <= 0 or y >= 1 else ease(clamp(x)) * (1 - clamp(y) ** 2)
    draw("weapon", weapon(t) @ s.S(max(k, 1e-4)), f, k > .01, 1, max(clamp(1.5 - x), clamp(1 - abs(t - STRIKE) / 10) * .8, clamp((t - OFF - 10) / 14)) * .8, gl)
    def arrive(p, limb, base, x): return base, 1.25 - .25 * ease(x), 1.1, clamp(x * 3)
    def leave(p, limb, base, y):
        e = y * y; hub = blade(t, 16)
        return s.Matrix.Translation(base.translation.lerp(hub, e)) @ base.to_3x3().to_4x4() @ s.R("Y", 160 * e), 1 - e, 1.1, 1
    wear(t, f, 5, 9, arrive, leave, gl)
    e, n = flying(t), clamp((t - OFF - 3) / 10)
    k = back(clamp((t - SUN) / 9)) * (1 - n) if t > SUN else 0
    draw("backdrop", air(t) @ s.T(0, -5, 6.4) @ s.R("Z", t * .8) @ s.S(max(k, 1e-4)), f, k > .01, 1, clamp(1 - (t - SUN) / 14) + n, gl)
    k = clamp((t - CLOAK) / 8) * (1 - clamp((t - OFF - 8) / 8))                      # the cloth is let down out of the fire; it streams behind him in flight
    a = 7 + 3 * math.sin(t * .13) + 34 * e + 5 * e * math.sin(t * .5); b = 5 + 5 * math.sin(t * .13 - 1) + 14 * e + 12 * e * math.sin(t * .5 - 1.3)
    top = air(t) @ s.T(0, .6, 2.9) @ s.R("X", a) @ s.Matrix.Diagonal((1, max(k, 1e-3), 1, 1))
    heat = clamp(1.4 - (t - CLOAK) / 9) + clamp((t - OFF - 4) / 8)
    draw("cloak_a", top, f, k > .01, 1, heat, gl); draw("cloak_b", top @ s.T(0, 11, 0) @ s.R("X", b), f, k > .01, 1, heat, gl)


red, orange, gold = s.material("red", rgb=(1, .1, .01), additive=True, strength=.9), s.material("orange", rgb=(1, .36, .03), additive=True, strength=.9), s.material("gold", rgb=(1, .74, .26), additive=True, strength=1.)
def tongues():
    """A flame in three coloured shells, each a stack of narrowing steps leaning both ways; its root at 0, its tip at -10."""
    out = []
    for mt, w, h in ((red, 1.9, 10), (orange, 1.35, 7.6), (gold, .75, 5)):
        lean = rnd.uniform(-1, 1); items = []
        for i, r in enumerate((.72, 1, .86, .58, .3)):
            dx, dz = math.sin(i * 1.7 + lean) * .5 * i / 2, math.cos(i * 1.3 + lean) * .4 * i / 2
            items.append((s.T(dx, -h * i / 5, dz) @ s.R("Y", 20 * i), (-w * r, -h / 5 - .1, -w * r, w * r, .1, w * r)))
        out.append(solid(items, mt))
    return out
def flame(fn):
    """fn(t) -> (matrix, size, alpha); it flickers by itself."""
    ph = rnd.uniform(0, 6)
    for i, o in enumerate(tongues()):
        def g(t, i=i, ph=ph):
            m, k, a = fn(t)
            fl = 1 + .22 * math.sin(t * 1.5 + ph + i) + .1 * math.sin(t * 2.7 + ph)
            return m @ s.R("Y", t * 9 + i * 40) @ s.Matrix.Diagonal((max(k, 1e-3), max(k * fl, 1e-3), max(k, 1e-3), 1)), 1, a
        FX.append((o, g))


def crown_of_the_sun():
    """Amon Salos: a sun with a crown of flames grows over the raised sword; he drives it into the ground and it breaks into walls of fire."""
    top = lambda t: Vector((0, -58, 0)).lerp(Vector((blade(BLAST, 0).x, 20, 0)), smooth((t - BLAST + 5) / 5))
    size = lambda t: ease(clamp((t - CHARGE - 4) / 30)) * (1 - smooth((t - BLAST) / 4)) * (1 + .04 * math.sin(t * 1.3))
    for j, (mt, r) in enumerate(((gold, 6.5), (orange, 9), (red, 11.5))):              # a ball in three shells of steps
        o = solid([(s.R("Y", 45 * q), (-r * w, y * r - r * .16, -r * w, r * w, y * r + r * .16, r * w)) for y, w in ((-.84, .38), (-.5, .66), (-.17, .76), (.17, .76), (.5, .66), (.84, .38)) for q in (0, 1)], mt)
        FX.append((o, lambda t, j=j: (s.Matrix.Translation(top(t)) @ s.R("Z", 12) @ s.R("Y", t * (5 - 3 * j)), size(t), (.9, .55, .35)[j] * (t > CHARGE + 4))))
    for i in range(14): flame(lambda t, i=i: (s.Matrix.Translation(top(t)) @ s.R("Z", i * 360 / 14 + t * 1.5) @ s.T(0, -10.5 * size(t), 0), 1.35 * size(t), (t > CHARGE + 4) * (size(t) > .02)))
    for i in range(24):                                                          # embers of the whole field are drawn up into it
        th, r0, b = i * 2.4, rnd.uniform(26, 52), CHARGE + 4 + i * 1.1
        def fn(t, th=th, r0=r0, b=b):
            q = (t - b) / 13
            if not 0 < q < 1 or t > BLAST - 4: return NONE
            p = Vector((math.cos(th + q * 2) * r0, 22, math.sin(th + q * 2) * r0)).lerp(top(t), q * q); return s.Matrix.Translation(p) @ s.R("Y", t * 20), 1, 1
        FX.append((boxes("ember", [(-.6, -.6, -.6, .6, .6, .6)], (gold, orange)[i % 2]), fn))
    for h, (n, reach, big, late) in enumerate(((22, 74, 2.6, 0), (16, 48, 2.1, 4), (11, 26, 1.7, 8))):
        for i in range(n):
            th = (i + h * .5) * 2 * math.pi / n
            flame(lambda t, th=th, reach=reach, big=big, late=late: (s.T(math.cos(th) * (6 + reach * ease(clamp((t - BLAST - late) / 26))), 24, math.sin(th) * (6 + reach * ease(clamp((t - BLAST - late) / 26)))), big * smooth((t - BLAST - late) / 4) * (1 - smooth((t - BLAST - late - 14) / 18)), 1. * (BLAST + late < t < BLAST + late + 32)))
    for i in range(3): FX.append((solid(ring(40, 10, .5, .4), (gold, orange, red)[i]), lambda t, i=i: (s.T(0, 23, 0), .5 + 8.5 * ease(clamp((t - BLAST - i * 3) / 22)), (1 - clamp((t - BLAST - i * 3) / 22)) * (t > BLAST + i * 3))))
    sparks(46, (gold, orange), BLAST, BLAST + 3, lambda b: (0, 20, 0), lambda: (rnd.uniform(-3.4, 3.4), rnd.uniform(-4.5, -1.2), rnd.uniform(-3.4, 3.4)), 30, .13, (.4, 1.1))


def effects():
    summon(gold, orange); crown_of_the_sun()
    c = blade(STRIKE + 4, 0); cx, cz = c.x, c.z
    for i in range(9):                                                           # the ground cracks open round the blade
        a = i * .7 + rnd.uniform(-.2, .2); pts, x, z = [], 0., 0.
        for k in range(5): pts.append((x, z)); q = a + rnd.uniform(-.55, .55); x += math.cos(q) * 5.4; z += math.sin(q) * 5.4
        for mt, w in ((orange, .5), (gold, .2)):
            o = solid([(s.T(p[0], 0, p[1]) @ s.R("Y", -math.degrees(math.atan2(q[1] - p[1], q[0] - p[0]))), (0, -.12, -w * (1 - k * .18), math.dist(p, q), .12, w * (1 - k * .18))) for k, (p, q) in enumerate(zip(pts, pts[1:]))], mt)
            FX.append((o, lambda t: (s.T(cx, 23.8, cz), .15 + .85 * ease(clamp((t - STRIKE) / 7)) if t < OFF else .15 + .85 * ease(clamp((t - OFF - 5) / 7)), window(t, STRIKE, PULL + 6, 1, 14) + window(t, OFF + 5, OFF + 26, 2, 8))))
    for h in range(2):                                                           # flames climb him from the feet, in two turns
        for i in range(9):
            def fn(t, h=h, i=i):
                a = (t - STRIKE - 1 - i * 1.3) / 22
                if not 0 < a < 1: return NONE
                th = a * 7.5 + h * math.pi; r = 7.4 - 2 * a
                return s.T(math.cos(th) * r, 24 - 33 * a, math.sin(th) * r * .8), .95 * min(1, a * 5) * (1 - .45 * a), min(1, (1 - a) * 4) * .85
            flame(fn)
    for i in range(12):                                                          # a low wall of fire runs outward from the strike
        th = i * math.pi / 6
        flame(lambda t, th=th: (s.T(cx + math.cos(th) * (4 + 26 * ease(clamp((t - STRIKE) / 14))), 24, cz + math.sin(th) * (4 + 26 * ease(clamp((t - STRIKE) / 14)))), 1.1 * (1 - clamp((t - STRIKE) / 15)), 1. * (STRIKE < t < STRIKE + 15)))
    for side in ("legR", "legL"):                                                # flight: a jet from each sole, a small one from the free palm
        for j in range(3):
            flame(lambda t, side=side, j=j: (s.T(*foot(t, side)) @ s.R("X", 180 + 16 - 9 * j) @ s.T(0, -1 - j * 4.2, 0), (1.25 - .25 * j) * flying(t), flying(t) * (1 - .18 * j)))
    flame(lambda t: (s.T(*hand(t, "armL")) @ s.R("X", 170), .7 * flying(t), flying(t)))
    for i in range(5):
        o = solid(ring(14, 5, .3, .22), orange if i % 2 else red)
        def puff(t, i=i):
            if flying(t) < .3: return NONE
            a = ((t + i * 4) % 20) / 20; p = (foot(t, "legR") + foot(t, "legL")) / 2
            return s.T(p.x, p.y + 6 + 26 * a, p.z + 6 * a), .35 + 1.1 * a, (1 - a) * .9 * flying(t)
        FX.append((o, puff))
    sparks(26, (gold, orange), STRIKE, STRIKE + 2, lambda b: (cx, 22, cz), lambda: (rnd.uniform(-1.6, 1.6), rnd.uniform(-2.8, -1), rnd.uniform(-1.6, 1.6)), 20, .11)
    sparks(46, (gold, orange, red), STRIKE + 4, STRIKE + 40, lambda b: (rnd.uniform(-8, 8), rnd.uniform(-4, 22), rnd.uniform(-7, 7)), lambda: (rnd.uniform(-.2, .2), rnd.uniform(-1, -.5), rnd.uniform(-.2, .2)), 18, -.005, (.18, .45))
    sparks(30, (gold, orange), FLY[0] + 8, FLY[1] - 12, lambda b: foot(b, "legR" if rnd.random() < .5 else "legL"), lambda: (rnd.uniform(-.4, .4), rnd.uniform(.8, 1.8), rnd.uniform(0, .8)), 14, .02, (.18, .45))
    sparks(34, (gold, orange, red), OFF + 6, OFF + 34, lambda b: (rnd.uniform(-7, 7), rnd.uniform(-8, 20), rnd.uniform(-6, 6)), lambda: (rnd.uniform(-.2, .2), rnd.uniform(-1.2, -.5), rnd.uniform(-.2, .2)), 16, -.01, (.18, .5))

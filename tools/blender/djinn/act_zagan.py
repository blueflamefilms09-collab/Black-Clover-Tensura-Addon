"""Zagan, life: he taps the staff once, roots break the ground and climb him, a bud swells where each piece will be and opens into it. He flies standing on a great open flower, no wings. Dismissed, the armour withers into petals that blow back into the staff."""
STRIKE = 1e9
TAP, HEAT, COOL = FULL + 4, (.55, 1, .22), .75
order = ("greave_r", "greave_l", "belt", "chest", "gauntlet_r", "vambrace_r", "pauldron_r", "gauntlet_l", "vambrace_l", "pauldron_l", "helm", "crest", "horn_l", "horn_r")
ON = {p: TAP + 9 + i * 1.9 for i, p in enumerate(order)}; ON["horn_r"], ON["ears"] = ON["horn_l"], 999
ARCH, BLOOM = TAP + 30, FLY[0] - 6
GO = {p: 3 + (len(order) - i) * 1.3 for i, p in enumerate(order)}; GO["ears"] = 0
tap = lambda t: window(t, CHARGE, BLAST - 3, 14, 3) + window(t, TAP - 26, TAP - 3, 10, 3) + window(t, OFF - 9, OFF - 2, 7, 3)              # the staff is lifted, then set down
LEAN = 3
def pose(limb, t):
    e, o = flying(t), window(t, TAP + 4, TAP + 34, 10, 10)
    if limb in ("legR", "legL"): return air(t) @ s.T(*s.PIVOT[limb]) @ s.R("Z", 0)                       # he stands, he does not trail
    return limb_pose(limb, t, arm_r=26 * tap(t) + 14 * o + 10 * e, arm_l=20 * o + 34 * e, out_l=26 * o + 22 * e, nod=9 * o)
def weapon(t): return s.Matrix.Translation(hand(t)) @ s.R("X", 4 + 8 * flying(t)) @ s.R("Z", 180) @ s.T(0, 3.5, 0)
def head_of(t): return (weapon(t) @ s.T(0, 32, 0)).translation


def new(t, f):
    gl = .85 + .15 * math.sin(t * .1)
    x, y = (t - HALF) / 10, (t - OFF - 34) / 6
    k = 0 if x <= 0 or y >= 1 else ease(clamp(x)) * (1 - clamp(y) ** 2)
    draw("weapon", weapon(t) @ s.S(max(k, 1e-4)), f, k > .01, 1, max(clamp(1.4 - x) ** 2, clamp(1 - abs(t - TAP) / 8), clamp(y + .8)) * .6, gl)
    def arrive(p, limb, base, x): return base @ s.R("Y", 50 * (1 - x)), back(clamp((x - .35) / .65)) if x > .35 else 0, 1 - x * .5, 1
    def leave(p, limb, base, y): return base, 1 - ease(y), .8, 1
    wear(t, f, 11, 8, arrive, leave, gl)
    k = ease(clamp((t - ARCH) / 14)) * (1 - ease(clamp((t - OFF - 4) / 9)))
    draw("backdrop", air(t) @ s.T(0, 13 - 12 * k, 5) @ s.R("Z", 2 * math.sin(t * .06)) @ s.S(max(k, 1e-4)), f, k > .01, 1, .6 * clamp(1 - (t - ARCH) / 16), gl)
    k, o = ease(clamp((t - BLOOM) / 9)) * (1 - ease(clamp((t - FLY[1] + 2) / 8))), smooth((t - BLOOM - 2) / 14) * (1 - smooth((t - FLY[1] + 8) / 9))      # the flower comes up closed, opens, carries him, closes and sinks
    base = air(t) @ s.T(0, 25.4 + 3 * (1 - k), 0) @ s.R("Y", t * 1.6)
    draw("heart", base @ s.S(max(k, 1e-4)), f, k > .01, 1, .2, 1)
    for i in range(14):
        r, n = i // 7, i % 7
        lift_ = (72 if r else 64) * (1 - o) + (10 if r else -6) * o + 3 * math.sin(t * .2 + i)
        draw("petal" + str(i), base @ s.T(0, r * .8 - .4, 0) @ s.R("Y", n * 360 / 7 + r * 26) @ s.R("X", -lift_) @ s.T(0, 0, -2) @ s.S(max(k * (.95 if r else 1.12), 1e-4)), f, k > .01, 1, .25 * (1 - o) * k, gl)


lime, leafy, pink, blush = s.material("lime", rgb=(.62, 1, .3), additive=True, strength=.8), s.material("leafy", rgb=(.05, .26, .045)), s.material("pink", rgb=(.72, .16, .36)), s.material("blush", rgb=(.95, .56, .72))
wood, glowp = s.material("wood", rgb=(.17, .095, .045)), s.material("glowp", rgb=(1, .45, .7), additive=True, strength=.8)
def plain(o, fn):
    """Solid, not glowing: hidden by its size, never see-through."""
    def g(t):
        m, k, a = fn(t); return m, k if a > .01 else 0, a
    o["plain"] = 1; FX.append((o, g))


def bloom_of_life():
    """Zagan Genesis: he sets the staff down and one flower as wide as the field opens round him; seeds of light rise from it over everyone who stands in it."""
    op = lambda t, r: smooth((t - BLAST + 4 - r * 4) / 18) * (1 - smooth((t - BLAST - 36) / 12))
    up_ = lambda t: ease(clamp((t - BLAST + 14) / 13)) * (1 - smooth((t - BLAST - 38) / 11))
    for i in range(27):
        r, n = i // 9, i % 9
        for o in s.load_piece(pre + did, "petal", body, glow, root):
            add = o.name.split(".")[0].endswith("_2"); k = (3.5, 2.7, 1.9)[r]
            if not add: o["plain"] = 1
            FX.append((o, lambda t, r=r, n=n, k=k, add=add: (s.T(0, 23.4 - r, 0) @ s.R("Y", n * 40 + r * 20) @ s.R("X", -(80 - (79, 68, 54)[r] * op(t, r) + 2 * math.sin(t * .15 + n))) @ s.T(0, 0, -11 + 2 * r) @ s.S(max(k * up_(t), 1e-4)), 1 if up_(t) > .01 else 0, (.8 if add else 1) if up_(t) > .01 else 0)))
    for i in range(5): FX.append((solid(ring(40, 10, .6, .25, .15), (lime, glowp)[i % 2]), lambda t, i=i: (s.T(0, 23, 0), .5 + 7.5 * ease(clamp((t - BLAST - i * 6) / 26)), (1 - clamp((t - BLAST - i * 6) / 26)) * .9 * (t > BLAST + i * 6))))
    for i in range(4): FX.append((solid(ring(40, 10, .5, .25, .15), (lime, glowp)[i % 2]), lambda t, i=i: (s.T(0, 23, 0) @ s.R("Y", t * 3), 5.6 - 4.6 * smooth((t - CHARGE - 2 - i * 6) / 15), window(t, CHARGE + 2 + i * 6, CHARGE + 15 + i * 6, 5, 4))))      # the life of the field runs to him first
    for h in range(3):                                                           # three stems of light wind up over him and open into a crown
        for k in range(30):
            u = k / 29; th = h * 2.094 + u * 5; r = 15 * math.sin(math.pi * (.15 + .7 * u)) + 12 * max(0, u - .75) * 4
            FX.append((boxes("stem", [(-1.5, -.45, -.45, 1.5, .45, .45)] + ([(-.3, -2.6, -1, .3, 0, 1)] if k % 4 == 0 else []), (lime, lime, glowp)[k % 3]), lambda t, u=u, th=th, r=r: (s.T(math.cos(th) * r, 22 - 74 * u, math.sin(th) * r) @ s.R("Y", 90 - math.degrees(th)) @ s.R("Z", 42), back(clamp((t - BLAST - u * 16) / 6)) if t > BLAST + u * 16 else 0, window(t, BLAST + u * 16, BLAST + 32, 3, 12))))
    for i in range(60):
        th, r, b = rnd.uniform(0, 6.28), rnd.uniform(8, 58), BLAST + 2 + i * .5; z = rnd.uniform(.35, .8)
        FX.append((boxes("seedling", [(-z, -z, -z, z, z, z)], (lime, glowp)[i % 3 == 0]), lambda t, th=th, r=r, b=b: (s.T(math.cos(th + (t - b) * .02) * r, 20 - 1.3 * (t - b), math.sin(th + (t - b) * .02) * r) @ s.R("Y", t * 6), 1, window(t, b, b + 14, 4, 9))))


def effects():
    summon(lime, glowp); bloom_of_life()
    tip0 = Vector((weapon(TAP) @ s.T(0, -14, 0)).translation); cx, cz = tip0.x, tip0.z
    grow = lambda t, a: ease(clamp((t - a) / 5)) * (1 - ease(clamp((t - OFF - 14 - (TAP + 40 - a) * .15) / 8)))
    gone = lambda t, a: 1 - ease(clamp((t - (TAP + 34)) / 10))                      # the vines sink into the armour once it is whole
    for h in range(4):                                                           # four roots: along the ground from the staff to his feet, then up round him
        pts = []
        for k in range(10): u = k / 9; q = h * 1.57 + .5 * math.sin(u * 5 + h); pts.append(Vector((cx * (1 - u) + math.cos(q) * 6.4 * u + math.sin(u * 7 + h) * 1.6 * (1 - u), 23.6, cz * (1 - u) + math.sin(q) * 5.4 * u)))
        th0 = math.atan2(pts[-1].z / 5.4, pts[-1].x / 6.4)
        for k in range(1, 22): u = k / 21; th = th0 + u * 5.2 * (1 if h % 2 else -1); r = 1 - .16 * u; pts.append(Vector((math.cos(th) * 6.6 * r, 23.6 - 27 * u, math.sin(th) * 5.2 * r)))
        for k, (p, q) in enumerate(zip(pts, pts[1:])):
            d = q - p; rot = Vector((1, 0, 0)).rotation_difference(d).to_matrix().to_4x4(); a0 = TAP + k * .85 + h; w = .78 * (1 - .6 * k / len(pts))
            plain(boxes("root", [(-.1, -w, -w, d.length + .15, w, w)], wood if (k // 3) % 3 else leafy), lambda t, p=p, rot=rot, a0=a0: (s.T(*p) @ rot, grow(t, a0) * gone(t, a0), 1 if a0 < t < OFF else 0))
            if k % 3 == 1:
                plain(boxes("shoot", [(-.5, -2.4, -.12, .5, -.4, .12), (-.85, -1.9, -.1, .85, -.9, .1)], leafy), lambda t, p=p, a0=a0, k=k: (s.T(*p) @ s.R("Y", k * 77) @ s.R("X", 40), back(clamp((t - a0 - 2) / 6)) * gone(t, a0), 1 if a0 + 2 < t < OFF else 0))
    for p in order:                                                              # the buds: they swell, open, and their petals fall
        limb = s.PLACE[p][0]; c = {"greave": (0, 7, -3), "belt": (0, 10, -3.6), "chest": (0, 4, -4), "gauntlet": (1, 10, -2), "vambrace": (1, 6, -3), "pauldron": (1, -2, -2), "helm": (0, -8, -2), "crest": (0, -7, -5), "horn": (3, -9, 0)}[p.split("_")[0]]
        c = Vector(c); c.x *= -1 if p.endswith("_r") else 1
        for i in range(5):
            def fn(t, p=p, limb=limb, c=c, i=i):
                a = (t - ON[p]) / 11
                if not 0 < a < 1.5: return NONE
                m = pose(limb, t) @ s.T(*c) @ s.R("Z", i * 72 + 40 * a) @ s.R("X", 80 * smooth((a - .3) / .5)) @ s.T(0, 6 * max(0, a - .9) ** 2 * 10, 0)
                return m, back(clamp(a / .35)) * (1 - clamp((a - .95) / .55)), 1
            plain(boxes("bud", [(-1.1, -3.6, -.9, 1.1, -.2, -.3), (-.6, -4.6, -.75, .6, -3.4, -.35)], blush if i % 2 else pink), fn)
        FX.append((boxes("seed", [(-1, -1, -1, 1, 1, 1)], lime), lambda t, p=p, limb=limb, c=c: (pose(limb, t) @ s.T(*c) @ s.R("Z", 45), .5 + 1.2 * clamp((t - ON[p]) / 6), window(t, ON[p], ON[p] + 7, 3, 5))))
    for i in range(4):                                                           # light runs out over the ground from the tap; a small circle of grass stays while he changes
        FX.append((solid(ring(26, 8, .35, .2, .12), lime), lambda t, i=i: (s.T(cx if i < 3 else 0, 23.6, cz if i < 3 else 0), .3 + 3 * ease(clamp((t - TAP - i * 5) / 18)), (1 - clamp((t - TAP - i * 5) / 18)) * .8 * (t > TAP + i * 5))))
    for i in range(44):
        q, r = rnd.uniform(0, 6.28), rnd.uniform(7, 22); a0 = TAP + 2 + r * .6; hgt = rnd.uniform(1.6, 4.4)
        plain(boxes("grass", [(-.22, -hgt, -.22, .22, 0, .22)] + ([(-.8, -hgt - .8, -.8, .8, -hgt + .1, .8)] if i % 5 == 0 else []), leafy if i % 5 else blush), lambda t, q=q, r=r, a0=a0: (s.T(math.cos(q) * r, 24, math.sin(q) * r) @ s.R("Z", 7 * math.sin(t * .15 + q)), back(clamp((t - a0) / 7)) * (1 - ease(clamp((t - FLY[0] + 2) / 8))), 1 if t > a0 else 0))
    def drift(b, src, dst, life, i):
        """A loose petal carried from src(b) to dst(t), or just falling when there is no dst."""
        p0, sw = Vector(src(b)), rnd.uniform(0, 6)
        def fn(t):
            a = (t - b) / life
            if not 0 <= a < 1: return NONE
            p = p0 + Vector((math.sin(t * .23 + sw) * 3 * a, 14 * a, math.cos(t * .2 + sw) * 3 * a)) if dst is None else p0.lerp(dst(t), smooth(a)) + Vector((math.sin(a * 6.28 + sw) * 5, -5 * math.sin(math.pi * a), math.cos(a * 6.28 + sw) * 5)) * (1 - a)
            return s.T(p.x, min(p.y, 23.5) if dst else p.y, p.z) @ s.R("X", t * 13 + i * 40) @ s.R("Z", t * 9), min(1, a * 8, (1 - a) * 5), 1
        plain(boxes("loose", [(-.6, -.9, -.1, .6, .9, .1)], (pink, blush, leafy)[i % 3]), fn)
    body = lambda b: (rnd.uniform(-7, 7), rnd.uniform(-10, 21), rnd.uniform(-5, 5))
    for i in range(64): drift(OFF + 3 + i * .42, body, head_of, 13, i)
    for i in range(22): drift(FLY[0] + 10 + i * 2, lambda b: Vector((rnd.uniform(-13, 13), 24 - lift(b), rnd.uniform(-13, 13))), None, 20, i)
    sparks(30, (lime,), TAP + 4, FLY[1], lambda b: (rnd.uniform(-14, 14), 20 - lift(b) * .8, rnd.uniform(-12, 12)), lambda: (rnd.uniform(-.1, .1), rnd.uniform(-.6, -.25), rnd.uniform(-.1, .1)), 34, 0, (.16, .34))
for i in range(14): get("petal", str(i))

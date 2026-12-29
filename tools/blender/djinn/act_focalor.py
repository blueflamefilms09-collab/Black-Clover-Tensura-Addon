"""Focalor, wind: the glaive is spun overhead, a whirlwind takes the player off the ground, the pieces circle in it and lock on one after another; fourteen loose feathers come last and hang behind him. He flies on the feathers with the whirlwind
under his feet. Dismissed, the wind takes the pieces off again and winds itself up into the glaive."""
HEAT, COOL = (.45, 1, .72), .7
SPIN = (FULL - 24, FULL + 40)
order = ("greave_r", "greave_l", "belt", "chest", "vambrace_l", "gauntlet_l", "pauldron_l", "pauldron_r", "vambrace_r", "gauntlet_r", "helm", "ears", "crest")
ON = {p: FULL - 6 + i * 2.4 for i, p in enumerate(order)}; ON.update(horn_l=999, horn_r=999)
WINGS = FULL + 26
GO = {p: 5 + (len(order) - i) * 1.1 for i, p in enumerate(order)}; GO.update(horn_l=0, horn_r=0)
whirl = lambda t: window(t, SPIN[0], SPIN[1], 8, 9) + window(t, OFF - 2, OFF + 26, 7, 8) + window(t, CHARGE, BLAST + 26, 10, 12)
_lift = lift
def lift(t): return _lift(t) + 7 * window(t, FULL - 6, SPIN[1] - 2, 12, 9) + 5 * window(t, OFF, OFF + 24, 8, 8) + 16 * window(t, CHARGE + 4, BLAST + 28, 24, 14)
def pose(limb, t):
    w, e = whirl(t), flying(t)
    return limb_pose(limb, t, arm_r=172 * w + 20 * e, arm_l=-14 * w - 24 * e, out_r=10 * e, out_l=34 * w + 30 * e, nod=10 * w)
def weapon(t):
    w, e = whirl(t), flying(t)
    q = (t - SPIN[0]) * 34 if t < OFF - 10 else (t - OFF) * 34
    return s.Matrix.Translation(hand(t)) @ s.R("Y", q * (w > .02) * 1.) @ s.R("Z", 34 * e * (1 - w)) @ s.R("X", 4 + 84 * w + 22 * e * (1 - w)) @ s.R("Z", 180)


def new(t, f):
    gl = .85 + .15 * math.sin(t * .15)
    x, y = (t - HALF) / 9, (t - OFF - 34) / 6
    k = 0 if x <= 0 or y >= 1 else ease(clamp(x)) * (1 - clamp(y) ** 2)
    draw("weapon", weapon(t) @ s.S(max(k, 1e-4)), f, k > .01, 1, max(clamp(1.4 - x) ** 2, clamp(y + .8)) * .8, gl)
    def orbit(p, base, e, turn):
        """e = 0 far out in the whirl, 1 in place."""
        h = sum(map(ord, p)); th = math.radians(h * 47 % 360 + turn); r = 17 * (1 - e)
        c = air(t).translation + Vector((math.cos(th) * r, (h % 13 - 4) * (1 - e), math.sin(th) * r))
        return s.T(c.x - air(t).translation.x, c.y - air(t).translation.y, c.z - air(t).translation.z) @ base @ s.R("Y", 260 * (1 - e)) @ s.R("Z", 90 * (1 - e))
    def arrive(p, limb, base, x):
        e = smooth((x - .45) / .55); return orbit(p, base, e, t * 17), min(1, x * 4) * (.75 + .25 * e), (1 - e) * .45 + .3 * (x > .9), 1
    def leave(p, limb, base, y):
        e = 1 - smooth(y / .5); return orbit(p, base, e, t * 17) if y < .999 else base, 1 - smooth((y - .55) / .45), (1 - e) * .6, 1
    wear(t, f, 26, 18, arrive, leave, gl)
    e = flying(t)
    x, y = clamp((t - WINGS) / 16), clamp((t - OFF - 2) / 14)
    k = back(clamp((t - WINGS + 6) / 10)) * (1 - y) if t > WINGS - 6 else 0
    draw("backdrop", air(t) @ s.T(0, 4, 4.6) @ s.R("Z", -t * (3 + 5 * e)) @ s.S(max(k, 1e-4)), f, k > .01, 1, .6 * clamp(1 - (t - WINGS) / 12), gl)
    beat = math.sin(t * .30) * e + math.sin(t * .1) * .3                           # the feathers never touch him: the wind opens and closes them like a wing
    for i in range(14):
        side, n = (1, -1)[i % 2], i // 2
        x, y = (t - WINGS - n * 1.2) / 14, (t - OFF - (6 - n) * 1.1) / 13
        if x <= 0 or y >= 1: draw("feather" + str(i), s.T(0, 0, 0), f, 0); continue
        a = 28 + n * 17 - beat * (9 + n * 2.6) + 2 * math.sin(t * .13 + n)
        home = air(t) @ s.T(side * (3.5 + n * 1.1), 2 - n * .3, 5 + n * .5) @ s.R("Y", -side * (14 + 10 * e * beat)) @ s.R("Z", side * a) @ s.T(0, -3 - .5 * math.sin(t * .2 + n * 1.3), 0)
        g = smooth(x) * (1 - smooth(y)); th = t * .3 + i * .45
        loose = s.T(math.cos(th) * 20, 14 - lift(t) - i * 1.6, math.sin(th) * 20) @ s.R("Y", -math.degrees(th)) @ s.R("X", 70)
        (l0, r0, _), (l1, r1, _) = loose.decompose(), home.decompose()
        draw("feather" + str(i), s.Matrix.Translation(l0.lerp(l1, g)) @ r0.slerp(r1, g).to_matrix().to_4x4() @ s.S(max((1 - .05 * abs(n - 2)) * min(1, x * 5) * (1 - clamp(y) ** 3), 1e-4)), f, 1, 1, (1 - g) * .4, gl)


pale, green, deepg = s.material("pale", rgb=(.62, 1, .84), additive=True, strength=.75), s.material("green", rgb=(.16, .72, .48), additive=True, strength=.6), s.material("deepg", rgb=(.05, .4, .3), additive=True, strength=.7)
def funnel(n, turns, on, base, r0, r1, height, speed, w):
    """Streams of wind: ribbons of blocks on a widening spiral that turns; thin at both ends."""
    for h in range(3):
        for k in range(n):
            u = k / (n - 1)
            def fn(t, h=h, u=u):
                a = on(t)
                if a < .02: return NONE
                th = h * 2.094 + u * turns * 2 * math.pi + t * speed; r = (r0 + (r1 - r0) * u) * (1 + .06 * math.sin(t * .5 + u * 9)) * (.6 + .4 * a)
                b = base(t)
                L = r * turns * 2 * math.pi / n * .62 + .1; thick = w * math.sin(math.pi * (.08 + .84 * u)) * (.75 + .25 * math.sin(u * 12 + t * .6))
                return s.T(b.x + math.cos(th) * r, b.y - height * u * a, b.z + math.sin(th) * r) @ s.R("Y", 90 - math.degrees(th)) @ s.R("Z", math.degrees(math.atan2(height, (r0 + r1) * turns * math.pi))) @ s.Matrix.Diagonal((L, max(thick, .02), max(thick * .5, .02), 1)), 1, a * (.35 + .65 * math.sin(math.pi * (.1 + .8 * u)))
            FX.append((boxes("wind", [(-1, -1, -1, 1, 1, 1)], (pale, green, green)[h]), fn))


def spiral(r0, r1, height, turns, n, w, mt):
    """One stream of a cyclone as a single mesh: steps on a widening spiral."""
    out = []
    for k in range(n):
        u = k / (n - 1); th = u * turns * 2 * math.pi; r = r0 + (r1 - r0) * u; L = r * turns * math.pi / n * 1.25; q = w * math.sin(math.pi * (.08 + .84 * u))
        out.append((s.T(math.cos(th) * r, -height * u, math.sin(th) * r) @ s.R("Y", 90 - math.degrees(th)) @ s.R("Z", math.degrees(math.atan2(height, (r0 + r1) * turns * math.pi))), (-L, -q, -q * .4, L, q, q * .4)))
    return solid(out, mt)
def seven_winds():
    """Focalor Zaleph: seven small cyclones rise round him, run together and become one that reaches the sky."""
    join = lambda t: smooth((t - BLAST + 10) / 10)
    for i in range(7):
        for j in range(2):
            def fn(t, i=i, j=j):
                a = window(t, CHARGE + 2 + i * 3, BLAST - 3, 8, 5); th = i * 2 * math.pi / 7 + (t - CHARGE) * .07; r = 40 * (1 - join(t)) + 6
                return s.T(math.cos(th) * r, 24, math.sin(th) * r) @ s.R("Y", -t * 27 + j * 180) @ s.R("Z", 4 * math.sin(t * .3 + i)) @ s.S(max(ease(clamp((t - CHARGE - 2 - i * 3) / 10)), 1e-3)), 1, a
            FX.append((spiral(1.5, 8, 34, 2.4, 30, .9, (pale, green)[j]), fn))
    grown = lambda t: ease(clamp((t - BLAST + 3) / 9))
    for i in range(7):
        FX.append((spiral(9 + i % 3 * 2, 46 - i % 3 * 7, 104, 1.5 + .2 * (i % 3), 46, 1.7 - .3 * (i % 3), (pale, green, deepg)[i % 3]), lambda t, i=i: (s.T(0, 24, 0) @ s.R("Y", -t * (15 + 3 * (i % 3)) + i * 360 / 7) @ s.Matrix.Diagonal((.5 + .5 * grown(t), max(grown(t), 1e-3), .5 + .5 * grown(t), 1)), 1, window(t, BLAST - 3, BLAST + 26, 5, 14))))
    for i in range(4): FX.append((solid(ring(36, 10, .7, .3, .3), (pale, green)[i % 2]), lambda t, i=i: (s.T(0, 23.4, 0) @ s.R("Y", -t * 6), .6 + 8 * ease(clamp((t - BLAST - i * 5) / 24)), (1 - clamp((t - BLAST - i * 5) / 24)) * (t > BLAST + i * 5))))
    for i in range(40):                                                          # leaves of light torn round and up
        u, r, sp = rnd.random(), rnd.uniform(.75, 1.15), rnd.uniform(.35, .55)
        def fn(t, u=u, r=r, sp=sp):
            a = window(t, BLAST - 2, BLAST + 28, 5, 12); q = (u + t * .022) % 1
            if a < .02: return NONE
            th = u * 40 + t * sp; R = (12 + 36 * q) * r; return s.T(math.cos(th) * R, 23 - 100 * q, math.sin(th) * R) @ s.R("Y", -math.degrees(th)) @ s.R("X", 50 + 30 * math.sin(t * .4 + u * 9)), 1.7, a * math.sin(math.pi * q)
        FX.append((boxes("torn", [(-.3, -1.6, -.08, .3, 1.6, .08)], pale), fn))


def effects():
    summon(pale, green); seven_winds()
    ground = lambda t: Vector((0, 23.5, 0))
    funnel(44, 1.6, whirl, ground, 6, 17, 40, .55, .6)
    funnel(30, 1.6, flying, lambda t: Vector((air(t) @ Vector((0, 24, 3))).to_tuple()) + Vector((0, 20, 0)), 2.5, 10, 20, .8, .6)
    for i in range(6):                                                           # dust rings pushed along the ground
        t0 = (SPIN[0] + 4, FULL, FULL + 12, FULL + 24, OFF + 2, OFF + 14)[i]
        FX.append((solid(ring(20, 9, .35, .2, .3), deepg if i % 2 else green), lambda t, t0=t0: (s.T(0, 23.5, 0) @ s.R("Y", t * 5), .6 + 2.3 * ease(clamp((t - t0) / 16)), (1 - clamp((t - t0) / 16)) * (t >= t0))))
    disc = solid(ring(24, 26, .7, .12, .8) + ring(24, 21, .4, .12, .9), pale)          # the circle the spinning blade cuts in the air
    FX.append((disc, lambda t: (s.T(*hand(t)) @ s.R("Y", t * 31), .9, whirl(t) * .55)))
    for i in range(22):                                                          # small feathers and leaves of light carried round
        u, r, sp = rnd.random(), rnd.uniform(11, 19), rnd.uniform(.3, .5)
        def fn(t, u=u, r=r, sp=sp):
            a = max(whirl(t), flying(t) * .8)
            if a < .05: return NONE
            q = (u + t * .013) % 1; th = u * 40 + t * sp
            return s.T(math.cos(th) * r, 22 - lift(t) * (flying(t) > .1) - 40 * q, math.sin(th) * r) @ s.R("Y", -math.degrees(th)) @ s.R("X", 50 + 30 * math.sin(t * .4 + u * 9)), 1, a * math.sin(math.pi * q)
        FX.append((boxes("fluff", [(-.28, -1.5, -.08, .28, 1.5, .08), (-.55, -.9, -.06, .55, .6, .06)], pale), fn))
for i in range(14): get("feather", str(i))

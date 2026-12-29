"""Vinea, water: the trident sweeps in slow circles and the player water-bends the armour on. A stream winds down the arm, two streams climb the body from the ground, every limb is wrapped in rings of water
that harden into plate, and a crescent moon rises behind and pulls the tide with it. Dismissing melts it all back into the trident. Run by film.py in its own names."""
STRIKE = 1e9                                                                     # nothing strikes: the camera never shakes
BEND = FULL + 4                                                                  # the two big streams start to climb
ON = {"pauldron_r": HALF + 12, "vambrace_r": HALF + 16, "gauntlet_r": HALF + 20, "crest": HALF + 25, "greave_r": BEND + 6, "greave_l": BEND + 8, "belt": BEND + 12, "chest": BEND + 16,
      "pauldron_l": BEND + 19, "vambrace_l": BEND + 22, "gauntlet_l": BEND + 25, "helm": BEND + 23, "ears": BEND + 26, "horn_l": BEND + 28, "horn_r": BEND + 28}
MOON, WINGS = BEND + 14, BEND + 28
GO = {"horn_l": 5, "horn_r": 5, "ears": 5, "helm": 7, "crest": 9, "pauldron_l": 8, "vambrace_l": 9, "gauntlet_l": 10, "chest": 11, "belt": 13, "greave_l": 14, "greave_r": 14, "pauldron_r": 16, "vambrace_r": 18, "gauntlet_r": 20}
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
window = lambda t, a, b, i, o: smooth((t - a) / i) * (1 - smooth((t - b) / o))


def pose(limb, t):
    """Both arms draw slow circles in front of the body, half a turn apart; the body sways with them."""
    m = s.pose(limb, t, 0)
    w = max(window(t, HALF - 4, FULL + 34, 9, 12), window(t, OFF - 1, OFF + 25, 7, 8))
    q = (t - HALF) * .17
    if limb == "armR": m = m @ s.R("Z", w * (42 + 24 * math.sin(q))) @ s.R("X", w * (-52 + 30 * math.cos(q)))
    if limb == "armL": m = m @ s.R("Z", -w * (38 - 26 * math.sin(q))) @ s.R("X", w * (-58 - 30 * math.cos(q)))
    if limb == "head": m = m @ s.R("Y", w * 9 * math.sin(q)) @ s.R("X", w * -4)
    return m


def weapon(t):
    w = max(window(t, HALF - 4, FULL + 34, 9, 12), window(t, OFF - 1, OFF + 25, 7, 8))
    q = (t - HALF) * .17
    return s.Matrix.Translation((pose("armR", t) @ s.T(-1, 10.5, -1)).translation) @ s.R("X", 4 + w * 16 * math.cos(q)) @ s.R("Z", 180 - w * (4 + 17 * math.sin(q)))


def tip(t): return (weapon(t) @ s.T(0, 44, 0)).translation


def new(t, f):
    gl = .85 + .15 * math.sin(t * .12)
    x, y = (t - HALF + 2) / 9, (t - OFF - 34) / 6                                  # the trident pours itself out of the hand, and runs back at the end
    k = 0 if x <= 0 or y >= 1 else ease(clamp(x)) * (1 - clamp(y) ** 2)
    draw("weapon", weapon(t) @ s.S(max(k, 1e-4)), f, k > .01, 1, max(clamp(1.4 - x) ** 2, clamp(y + .8)) * .8, gl)
    for p, (limb, *_r) in s.PLACE.items():
        x, y = (t - ON[p]) / 7, (t - OFF - GO[p]) / 9
        k, heat, m = 0., 0., pose(limb, t)
        if x > 0:
            k = .8 + .2 * back(clamp(x)); heat = clamp(1.1 - x * .55) * .75                  # water first, then plate
        if y > -.6: heat = max(heat, clamp(y + .6) * .8)
        if y > 0:                                                                # melts: slides down the limb and drips off
            e = clamp(y); k *= 1 - e ** 2
            m = s.T(0, 7 * e * e, 0) @ m
        draw(p, m @ s.S(max(k, 1e-4)), f, k > .02, clamp(x * 1.6) * (1 - clamp(y) ** 3), heat, gl)
    o, c = ease(clamp((t - WINGS) / 16)), smooth((t - OFF) / 10)                     # the fins open slowly, like under water, and never stop drifting
    op, on = o * (1 - c), t > WINGS and t < OFF + 14
    heat = (clamp(1 - (t - WINGS) / 16) + c) * .8
    beat = math.sin(t * .09) * 9 * clamp((t - WINGS - 10) / 14)
    for side, ch in ((1, "l"), (-1, "r")):
        m1, m2 = wing(side, -50 + 92 * op + beat * .6, 74 - 56 * op, 140 - 112 * op - beat * .9, .72)
        k = min(1, (t - WINGS) / 5) * (1 - clamp((t - OFF - 9) / 5)) if on else 0
        draw("wing_in_" + ch, m1 @ s.S(max(k, 1e-4)), f, on, 1, heat, gl); draw("wing_out_" + ch, m2 @ s.S(max(k, 1e-4)), f, on, 1, heat, gl)
    x, y = clamp((t - MOON) / 20), clamp((t - OFF - 8) / 14)                       # the moon rises out of the water, and sets again
    on = t > MOON and y < 1
    draw("backdrop", s.T(0, 3 + 30 * (1 - ease(x)) + 30 * y * y, 5) @ s.R("Z", 5 * math.sin(t * .05)) @ s.S(max(.55 + .45 * ease(x) - .4 * y, 1e-4)), f, on, clamp(x * 3) * (1 - y ** 2), (1 - x) ** 2 * .7 + y * .7, gl)


# ---------------------------------------------------------------- the water, all solid 3D
deep, foam = s.material("deep", rgb=(.02, .24, .78), additive=True, strength=.95), s.material("foam", rgb=(.30, .72, 1), additive=True, strength=.85)
rnd = random.Random(7)


def stream(n, gap, life, path, w):
    """n blocks following each other along path(age, t); the front ones are thick, the tail runs thin. Every third carries a crest of foam."""
    for k in range(n):
        for z, mt in ((1., deep), (.42, foam)):
            if mt is foam and k % 3: continue
            def fn(t, k=k, z=z):
                a = t - k * gap
                if not 0 <= a - path.t0 < life: return s.T(0, 0, 0), 0, 0
                p, q = path(a - path.t0, t), path(a - path.t0 + .5, t)
                d = q - p
                thick = w * z * (1 - .72 * k / n) * (1 + .18 * math.sin(k * 1.1 + t * .7)) * smooth((a - path.t0) / 3) * (1 - smooth((a - path.t0 - life + 5) / 5))
                rot = Vector((1, 0, 0)).rotation_difference(d if d.length > 1e-4 else Vector((1, 0, 0))).to_matrix().to_4x4()
                return s.T(*p) @ rot @ s.Matrix.Diagonal((max(d.length * gap * 1.3, .05), max(thick, .001), max(thick, .001), 1)), 1, .9
            FX.append((boxes("water", [(-1, -1, -1, 1, 1, 1)], mt), fn))


class Path:
    def __init__(self, t0, fn): self.t0, self.fn = t0, fn
    def __call__(self, a, t): return Vector(self.fn(a, t))


def hoop(rx, rz, w): return [(-rx - w, -w, -rz - w, rx + w, w, -rz + w), (-rx - w, -w, rz - w, rx + w, w, rz + w), (-rx - w, -w, -rz, -rx + w, w, rz), (rx - w, -w, -rz, rx + w, w, rz)]


def effects():
    def down_arm(a, t):                                                          # from the trident's tip, round the arm to the shoulder
        e = smooth(a / 26); th = a * .62
        on_arm = pose("armR", t) @ Vector((-1 + 4.6 * math.cos(th), 11 - 13 * clamp((a - 10) / 18), 4.6 * math.sin(th)))
        return tip(t).lerp(on_arm, smooth(a / 11))
    stream(26, .55, 30, Path(HALF + 4, down_arm), 1.05)
    for h in (0, 1):                                                             # two streams climb the body in opposite turns, then close over the head
        def climb(a, t, h=h):
            th = (a * .27 + h * math.pi) * (1 if h else 1)
            r = 12.5 - 3.5 * smooth(a / 30) + 1.2 * math.sin(a * .5 + h)
            return math.cos(th) * r, 23 - 36 * smooth(a / 36), math.sin(th) * r
        stream(44, .5, 40, Path(BEND + h * 1.5, climb), 1.55)
        def drain(a, t, h=h):                                                    # and when it is dismissed they run down, round, and up into the trident
            th = -(a * .3 + h * math.pi); e = smooth((a - 12) / 14)
            p = Vector((math.cos(th) * 10, -8 + 28 * smooth(a / 16), math.sin(th) * 10))
            return p.lerp(tip(t) + Vector((0, 6, 0)), e)
        stream(30, .3, 26, Path(OFF + 1 + h * 2, drain), 1.2)
    for p, (limb, *_r) in s.PLACE.items():                                       # each piece: two hoops of water slide over the limb where it hardens
        if p in ("horn_l", "horn_r", "ears", "crest"): continue
        x0, y0, z0, x1, y1, z1 = s.LIMBS[limb]
        c, rx, rz = (x0 + x1) / 2, (x1 - x0) / 2 + 1.1, (z1 - z0) / 2 + 1.1
        lo, hi = {"pauldron": (-3, 3), "vambrace": (3, 8.5), "gauntlet": (7.5, 11), "greave": (4, 12), "belt": (8, 14), "chest": (0, 9), "helm": (-9, 0)}[p.split("_")[0]]
        for j in range(2):
            o = boxes("hoop", hoop(rx, rz, .5 if j else .36), deep if j else foam)
            def fn(t, p=p, limb=limb, c=c, lo=lo, hi=hi, j=j):
                a = (t - ON[p] + 5 - j * 1.5) / 11
                if not 0 < a < 1: return s.T(0, 0, 0), 0, 0
                return pose(limb, t) @ s.T(c, hi + (lo - hi) * smooth(a), 0) @ s.R("Y", 8 * math.sin(t)), 1.25 - .2 * smooth(a), min(1, a * 5, (1 - a) * 4)
            FX.append((o, fn))
    def ring(n, r, w, h): return [(s.R("Y", k * 360 / n) @ s.T(0, 0, r), (-r * math.tan(math.pi / n) - .05, -h, -w, r * math.tan(math.pi / n) + .05, h, w)) for k in range(n)]
    def solid(items, mat):
        import bmesh
        bm = bmesh.new()
        for m, b in items:
            q = boxes("part", [b], mat); q.data.transform(m); bm.from_mesh(q.data); bpy.data.objects.remove(q)
        o = boxes("solid", [(0, 0, 0, 1, 1, 1)], mat); bm.to_mesh(o.data); bm.free()
        return o
    for i in range(9):                                                           # ripples spreading on the ground
        t0 = (HALF + 2, HALF + 12, BEND - 2, BEND + 6, BEND + 14, BEND + 22, OFF + 12, OFF + 20, OFF + 32)[i]
        FX.append((solid(ring(28, 10, .32, .22), foam if i % 2 else deep), lambda t, t0=t0: (s.T(0, 23.5, 0), .3 + 2.1 * ease(clamp((t - t0) / 22)), (1 - clamp((t - t0) / 22)) * (t >= t0))))
    crown = []                                                                   # when the armour is whole the tide falls outward: a low blocky wave, a ring of leaning crests
    for k in range(22): crown += [(s.R("Y", k * 360 / 22) @ s.T(0, 0, 10) @ s.R("X", 24), (-1.3, -4 - 1.6 * (k % 3), -.45, 1.3, 0, .45))]
    wave = lambda t: (t - BEND - 36) / 18
    for mt, z in ((deep, 1.), (foam, .97)):
        items = crown if mt is deep else [(m @ s.T(0, -4 - 1.6 * (i % 3), 0), (-1.3, -.5, -.6, 1.3, .3, .6)) for i, (m, _b) in enumerate(crown)]
        FX.append((solid(items, mt), lambda t: (s.T(0, 24, 0) @ s.Matrix.Diagonal((1, max(1e-3, .75 * math.sin(math.pi * clamp(wave(t)))), 1, 1)), 1.3 + 2.2 * ease(clamp(wave(t))), min(.7, (1 - clamp(wave(t))) * 1.1) * (wave(t) >= 0))))
    for i in range(70):                                                          # drops: thrown off the streams, falling back with weight
        a0 = rnd.uniform(BEND, BEND + 40) if i < 46 else rnd.uniform(OFF + 6, OFF + 30)
        th, z = rnd.uniform(0, 6.28), rnd.uniform(.22, .6)
        o0 = Vector((math.cos(th) * 10, rnd.uniform(-8, 16), math.sin(th) * 10)); v = Vector((math.cos(th + .9) * .7, rnd.uniform(-1.1, -.2), math.sin(th + .9) * .7))
        def drop(t, a0=a0, o0=o0, v=v):
            a = t - a0; q = o0 + v * a + Vector((0, .07 * a * a, 0))
            return s.T(q.x, min(q.y, 23.4), q.z) @ s.R("Y", a * 14), 1 - clamp((a - 8) / 10), 1. if 0 <= a < 18 else 0.
        FX.append((boxes("drop", [(-z, -z, -z, z, z, z)], foam if i % 3 else deep), drop))

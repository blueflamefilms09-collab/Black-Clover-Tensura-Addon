"""Baal, lightning: the lance is lifted, a bolt strikes its tip and runs down the shaft, the plates clamp on white-hot, eight drums are struck round the wheel. Run by film.py in its own names."""
# ---------------------------------------------------------------- the new one
STRIKE = FULL + 7                                                                # the bolt lands on the raised fist
ON = {"pauldron_r": HALF + 3, "vambrace_r": HALF + 6, "gauntlet_r": HALF + 9, "crest": HALF + 12, "chest": STRIKE + 2, "pauldron_l": STRIKE + 4, "vambrace_l": STRIKE + 6, "gauntlet_l": STRIKE + 8, "belt": STRIKE + 5,
      "greave_r": STRIKE + 8, "greave_l": STRIKE + 10, "helm": STRIKE + 11, "ears": STRIKE + 13, "horn_l": STRIKE + 15, "horn_r": STRIKE + 15}
WINGS, WHEEL, DRUMS = STRIKE + 13, STRIKE + 11, STRIKE + 16
# off: from the edge of the body to the fist, the arm that holds the vessel last
GO = {"horn_l": 7, "horn_r": 7, "ears": 8, "greave_l": 8, "greave_r": 10, "helm": 11, "gauntlet_l": 10, "vambrace_l": 12, "pauldron_l": 14, "belt": 14, "chest": 17, "crest": 18, "pauldron_r": 20, "vambrace_r": 22, "gauntlet_r": 24}


def fist(t): return pose("armR", t) @ s.T(-1, 11, 0)
def tip(t): return weapon(t) @ s.T(0, 49, 0)


def new(t, f):
    gl = .85 + .15 * math.sin(t * .12)
    x, y = (t - HALF) / 7, (t - OFF - 27) / 5                                      # the lance is drawn out of a spark; at the end it goes last
    k = 0 if x <= 0 or y >= 1 else ease(clamp(x)) * (1 - clamp(y) ** 2)
    draw("weapon", weapon(t) @ s.S(max(k, 1e-4)), f, k > .01, 1, max(clamp(1.3 - x) ** 2, clamp(1 - abs(t - STRIKE - 2) / 9), clamp(y + .8)), gl)
    hand = fist(t).translation
    for p, (limb, *_r) in s.PLACE.items():
        base = pose(limb, t)
        k, heat, m = 1., 0., base
        x = (t - ON[p]) / 6
        if x <= 0: k = 0.
        elif x < 2.2:
            heat = clamp(1.25 - x * .6) ** 2                                             # it arrives white-hot and cools into metal
            if x < 1: k = 1.45 - .45 * back(x)                                       # clamps on from outside, bounces once
        y = (t - OFF - GO[p]) / 6
        if y > -.7: heat = max(heat, clamp(y + .7) * 1.2)
        if y > 0:
            e = clamp(y) ** 2                                                    # it turns to light and is pulled into the fist
            k = (1 - e) if y < 1 else 0.
            loc = base.translation.lerp(hand, e) + Vector((0, -7 * math.sin(math.pi * e), 0))
            m = s.Matrix.Translation(loc) @ base.to_3x3().to_4x4() @ s.R("Y", 200 * e)
        draw(p, m @ s.S(max(k, 1e-4)), f, 1 if k > .01 else 0, 1, heat, gl)
    o, c = back(clamp((t - WINGS) / 14)), clamp((t - OFF) / 9) ** 2                 # wings: furled behind the back, thrown open; furl again
    op, on = o * (1 - c), t > WINGS and t < OFF + 11
    heat = clamp(1 - (t - WINGS) / 14) ** 2 + c
    beat = math.sin(t * .12) * 7 * clamp((t - WINGS - 14) / 10)
    for side, ch in ((1, "l"), (-1, "r")):
        m1, m2 = wing(side, -62 + 98 * op + beat, 74 - 54 * op, 150 - 88 * op - beat * .6, .62)      # hinged on the wheel's hub, behind it
        k = min(1, (t - WINGS) / 4) * (1 - clamp((t - OFF - 7) / 4)) if on else 0
        draw("wing_in_" + ch, m1 @ s.S(max(k, 1e-4)), f, on, 1, heat, gl); draw("wing_out_" + ch, m2 @ s.S(max(k, 1e-4)), f, on, 1, heat, gl)
    x, y = clamp((t - WHEEL) / 9), clamp((t - OFF - 10) / 8)
    turn = 22.5 + 300 * (1 - ease(x)) + max(0, t - WHEEL) * .6 - 260 * y * y
    k = back(x) * (1 - y * y) if t > WHEEL and y < 1 else 0
    wheel = s.T(0, 3, 5) @ s.R("Z", turn) @ s.S(max(k, 1e-4))
    draw("backdrop", wheel, f, k > .01, 1, clamp(1 - (t - WHEEL) / 12) ** 2 + y, gl)
    for i in range(8):
        x, y = (t - DRUMS - i * 1.6) / 5, (t - OFF - (7 - i) * 1.1) / 4              # the drums are struck round the wheel, and go out the other way round
        k = 0 if x <= 0 or y >= 1 else (1.7 - .7 * back(clamp(x))) * (1 - clamp(y))
        hit = clamp(1 - ((t - DRUMS - i * 1.6) % 48) / 7) if x > 0 else 0          # afterwards a beat walks round them
        draw("drum" + str(i), wheel @ s.R("Z", i * 45) @ s.T(0, -14.6, 0) @ s.S(max(k, 1e-4)) @ s.T(0, 14.6, 0), f, k > .01, 1, hit ** 2 + clamp(y), .35 + .75 * hit)


# ---------------------------------------------------------------- the lightning, all solid 3D
hot, blue = s.material("hot", rgb=(.8, .92, 1), additive=True, strength=1.5), s.material("blue", rgb=(.12, .38, 1), additive=True, strength=.9)
rnd = random.Random(4)


def zig(name, a, b, n, amp, w, mat):
    a, b = Vector(a), Vector(b)
    pts = [a.lerp(b, i / n) + (Vector((rnd.uniform(-amp, amp), rnd.uniform(-amp, amp) * .3, rnd.uniform(-amp, amp))) if 0 < i < n else Vector()) for i in range(n + 1)]
    qs = []
    for p, q in zip(pts, pts[1:]):
        d = (q - p).normalized()
        u = d.cross(Vector((0, 0, 1)) if abs(d.z) < .9 else Vector((1, 0, 0))).normalized() * w
        v = d.cross(u).normalized() * w
        r = [(p + x * u + y * v, q + x * u + y * v) for x, y in ((-1, -1), (1, -1), (1, 1), (-1, 1))]
        qs += [[(*r[i][0], 0, 0), (*r[(i + 1) % 4][0], 0, 0), (*r[(i + 1) % 4][1], 0, 0), (*r[i][1], 0, 0)] for i in range(4)]
    return s.quad_object(name, qs, mat)


def flash(o, spans, m=lambda t: s.T(0, 0, 0)): FX.append((o, lambda t: (m(t), 1, next((1 - .55 * (t - a) / (b - a) for a, b in spans if a <= t < b), 0))))


def effects():
    top = tip(STRIKE).translation
    for i, (t0, t1) in enumerate(((0, 1.4), (1.4, 2.6), (3.2, 4.6), (4.6, 6))):         # four bolts in a row: the same strike flickering
        sky = (top.x + rnd.uniform(-16, 16), -130, top.z + rnd.uniform(-10, 10))
        for w, mt in ((.55, hot), (1.5, blue)):
            st = rnd.getstate(); o = zig("sky", sky, top, 16, 4.5, w * (1 if i < 2 else .7), mt)
            if mt is hot: rnd.setstate(st)
            flash(o, [(STRIKE + t0, STRIKE + t1)])
        mid = Vector(sky).lerp(top, .45)
        flash(zig("branch", mid, mid + Vector((rnd.choice((-1, 1)) * 26, 24, 8)), 5, 4, .4, hot), [(STRIKE + t0, STRIKE + t1)])
    for i in range(6): flash(zig("shaft", tip(STRIKE + i).translation, fist(STRIKE + i).translation, 7, 2.2, .3, hot), [(STRIKE + i, STRIKE + i + 1)])
    for t0, t1, n in ((HALF + 1, HALF + 14, 9), (STRIKE + 1, STRIKE + 32, 30), (OFF + 2, OFF + 28, 20)):     # short arcs crawling over the body
        for i in range(n):
            a = t0 + (t1 - t0) * i / n
            if t0 == HALF + 1: A = pose("armR", a) @ Vector((-3.6, rnd.uniform(-3, 9), -3)); B = A + Vector((rnd.uniform(-2, 3), 6, rnd.uniform(-1, 4)))
            else:
                th, y = rnd.uniform(0, 6.28), rnd.uniform(-9, 20)
                A = Vector((math.cos(th) * 7, y, math.sin(th) * 5)); B = Vector((math.cos(th + .8) * 7.5, y + rnd.uniform(-7, 7), math.sin(th + .8) * 5.5))
            flash(zig("arc", A, B, 4, 1.4, .22, hot), [(a, a + 1.7)])
    star = []                                                                    # the sigil: an eight-point star and two rings of bars on the ground
    for k in range(8): star.append((s.R("Y", k * 45 + 22.5) @ s.T(9.2, 0, 0) @ s.R("Y", 34), (-7.5, -.25, -.35, 7.5, .25, .35))); star.append((s.R("Y", k * 45 + 22.5) @ s.T(9.2, 0, 0) @ s.R("Y", -34), (-7.5, -.25, -.35, 7.5, .25, .35)))
    for r in (17, 20):
        for k in range(24): star.append((s.R("Y", k * 15) @ s.T(0, 0, r), (-r * .125, -.25, -.3, r * .125, .25, .3)))
    def bars(name, items, mat):
        o = None; objs = []
        for m, b in items:
            q = boxes(name, [b], mat); q.data.transform(m); objs.append(q)
        me = objs[0].data
        import bmesh
        bm = bmesh.new()
        for q in objs: bm.from_mesh(q.data)
        for q in objs[1:]: bpy.data.objects.remove(q)
        bm.to_mesh(me); bm.free()
        return objs[0]
    sig = bars("sigil", star, blue)
    def sigil(t):
        a = max(clamp((t - FULL) / 5) * (1 - clamp((t - STRIKE - 24) / 10)), clamp((t - OFF) / 4) * (1 - clamp((t - OFF - 28) / 5)) * .8)
        return s.T(0, 23.4, 0) @ s.R("Y", t * 3), .4 + .6 * back(clamp((t - FULL) / 6)) if t < OFF else 1 - .85 * clamp((t - OFF - 22) / 8), a * 1.6
    FX.append((sig, sigil))
    shock = bars("shock", [(s.R("Y", k * 15) @ s.T(0, 0, 10), (-1.32, -.3, -.3, 1.32, .3, .3)) for k in range(24)], hot)
    FX.append((shock, lambda t: (s.T(0, 22.8, 0), .4 + 4.2 * ease(clamp((t - STRIKE) / 12)), (1 - clamp((t - STRIKE) / 12)) * (t >= STRIKE))))
    for i in range(46):                                                          # square sparks thrown by the strike; and by the last one in the fist
        late = i >= 34
        t0, o0 = (OFF + 30, None) if late else (STRIKE, (top.x * .4, 2, 0))
        v = Vector((rnd.uniform(-1, 1), rnd.uniform(-1.5, -.2), rnd.uniform(-1, 1))) * (1.3 if late else 2.4)
        z = rnd.uniform(.25, .7)
        o = boxes("spark", [(-z, -z, -z, z, z, z)], hot if i % 2 else blue)
        def spark(t, v=v, t0=t0, o0=o0):
            a = t - t0; p = Vector(o0 if o0 else fist(t0).translation) + v * a + Vector((0, .09 * a * a, 0))
            p.y = min(p.y, 23.6)
            return s.T(*p) @ s.R("Y", a * 25), 1 - clamp(a / 16), 1. if 0 <= a < 16 else 0.
        FX.append((o, spark))
    ball = boxes("ball", [(-1.6, -1.6, -1.6, 1.6, 1.6, 1.6)], hot)
    FX.append((ball, lambda t: (fist(t) @ s.R("Z", t * 23) @ s.R("X", t * 17), clamp((t - OFF - 6) / 14) * 1.5 * (1 - clamp((t - OFF - 28) / 3)) + .8 * clamp((t - FULL - 1) / 5) * (t < STRIKE), 1.)))



"""Path of Totality (Ultimate, a line): a black sun rises behind them, five moons leave its crown and line up, and the last light of the sun shoots through all five"""
from math import sin, cos, pi, tau, sqrt
DURATION, MOMENTS, SIZE, CENTER, YAW = 66, (19, 41, 52), 15.2, (0, 3.1, 3.2), -52
NIGHT, COAL, GOLD, DEEP, FIRE, HOT, WHITE, PALE, SHADE, CLEAR, ROSE = 0xFF0B080D, 0xFF3B303A, 0xFFF0C052, 0xFFB07622, 0xFFE8701A, 0xFFFFB845, 0xFFFFF8E6, 0xFFF6ECE6, 0xFFB9A59E, 0xFFB6EEF6, 0xFFFFD2E8
clamp = lambda x: min(1., max(0., x)); smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x)); ease = lambda x: 1 - (1 - clamp(x)) ** 3
add = lambda a, b, k=1.: tuple(p + q * k for p, q in zip(a, b)); mul = lambda v, k: tuple(i * k for i in v); mix = lambda a, b, k: tuple(p + (q - p) * k for p, q in zip(a, b)); rnd = lambda i, s=0: (sin(i * 127.1 + s * 311.7) * 43758.5453) % 1
SUN, R, LANE, LENS = (0, 3.7, -2.3), 2.7, 1.95, [2.4 + 1.8 * i for i in range(5)]
LX, FROM, SHOT = -.36, .45, 36; HIT = lambda z: SHOT + 1 + z * .45                      # the light leaves the sceptre at tick 36 and passes each moon in turn
ROWS = ((0, .40, 1.), (.57, .17, .82), (-.57, .17, .82), (.87, .13, .5), (-.87, .13, .5))     # a round disc in five blocks: height, half height, half width

def pose(t): k = ease(t / 10); c = ease((t - 32) / 4) * (1 - smooth((t - 54) / 10)); return {"arm_r": [34 + 106 * k * (1 - c) + 40 * c, 34 - 22 * k, -15 * (1 - k)], "arm_l": [58 + 32 * k, 30 + 24 * k, 0]}
def frame(yaw, roll):
    """x, y, n of a disc that looks along n; yaw turns it about the up axis, roll in its own plane"""
    a, b = (cos(yaw), 0, -sin(yaw)), (0, 1, 0); return add(mul(a, cos(roll)), b, sin(roll)), add(mul(b, cos(roll)), a, -sin(roll)), (sin(yaw), 0, cos(yaw))
def slab(m, c, x, y, n, face, edge):
    """a block whose two broad faces glow in one colour and whose sides are the darker edge"""
    for a, u, v, col in ((n, x, y, face), (x, y, n, edge), (y, n, x, edge)):
        for k in (1, -1): o = add(c, a, k); m.face([add(add(o, u, p), v, q) for p, q in ((-1, -1), (1, -1), (1, 1), (-1, 1))], col, mul(a, k), False)
def blocks(m, c, A, r, thick, share, light, face, edge, rows=ROWS):
    """the lit (light) or the dark part of a disc; share = how much of it is lit, from the right"""
    x, y, n = A
    for h, hh, w in rows:
        a, b = (w - 2 * w * share, w) if light else (-w, w - 2 * w * share)
        if b - a > .04: slab(m, add(add(c, y, h * r), x, (a + b) / 2 * r), mul(x, (b - a) / 2 * r), mul(y, hh * r), mul(n, thick), face, edge)
def black_sun(m, t):
    up, die = ease(t / 15), clamp((t - 50) / 14); c = add(SUN, (0, 1, 0), -6.4 * (1 - up)); beat = 1 + .05 * sin(t * .5)
    if die >= 1: return
    A = frame(0, 0)
    if die <= 0:
        blocks(m, c, A, R * .92, .16, .11, False, NIGHT, COAL); blocks(m, c, A, R * .92, .20, .11, True, DEEP, GOLD)      # the moon over the sun, with one thin crescent still dim gold
    else:                                                            # it breaks in blocks from the middle, and they fall
        for k in range(13): u = k * 2.4; q = sqrt((k + .4) / 13) * R * .85; d = (cos(u), sin(u), .35 * (rnd(k) - .5)); e = ease(die); p = add(c, d, q + (1.0 + 1.3 * rnd(k, 3)) * e); g = (.62 - .2 * rnd(k, 4)) * (1 - die ** 1.5); v = e * (1.5 + 2 * rnd(k, 6)); B = frame(v, v * .8); m.box((p[0], p[1] - 3.0 * die * die, p[2]), mul(B[0], g), mul(B[1], g * .8), mul(B[2], .17 * (1 - die)), DEEP if k % 5 == 2 else NIGHT)
    for k in range(12):                                              # the burning rim, link by link; it turns and is thrown wide at the end
        a = tau * k / 12 + t * .02; o, s = (cos(a), sin(a), 0), (-sin(a), cos(a), 0); r = R * (1 + .75 * ease(die)); q = add(c, o, r); w = .26 * (1 - die); q = (q[0], q[1] - 1.6 * die * die, q[2] - .02)
        if up > k / 14: slab(m, q, mul(s, R * .275 * (1 - .6 * die)), mul(o, w), (0, 0, .24 * (1 - die)), WHITE if k % 6 == 1 else HOT if k % 2 else GOLD, HOT if k % 6 == 1 else FIRE)
        if k % 2 == 0 and die < .7: l = (.75 + .8 * rnd(k, 2) * (.6 + .4 * sin(t * .35 + k * 2)) + (.7 if k == 4 else 0)) * smooth((t - 9) / 8) * beat * (1 - die); a2 = tau * k / 12 - t * .012; o2 = (cos(a2), sin(a2), 0); m.gem(add(c, o2, R + .12 + l * .36), o2, .36 * (1 - die), l * 1.7 + .05, FIRE if k % 4 else HOT, 0, False)      # tongues of the corona, the other way round
    return c
def moons(m, t):
    for i, z in enumerate(LENS):
        born = ease((t - 7 - 1.6 * i) / 6)
        if born <= 0: continue
        go = smooth((t - 20 - i * .9) / 9); a = pi * (.5 + (2 - i) * .19); arch = (cos(a) * (R + 1.25), SUN[1] + sin(a) * (R + 1.25), SUN[2] + .5); c = mix(arch, (LX, LANE, z), go); c = add(c, (0, 1, 0), 1.5 * sin(pi * go)); r = (.62 + .24 * go) * born * (1 + .06 * i)
        A = frame(pi * 2 * go, .12 * sin(t * .1 + i) * (1 - go)); share = (0, .22, .5, .76, 1.)[i]; cut = clamp((t - HIT(z)) / 15)
        if cut >= 1: continue
        if cut <= 0:
            blocks(m, c, A, r, .11, share, False, COAL, NIGHT); blocks(m, c, A, r, .19, share, True, PALE, SHADE)
            m.box(add(c, A[1], r * 1.12), mul(A[0], r * .3), mul(A[1], r * .09), mul(A[2], .17), GOLD, False)      # the gold clasp it hangs from
        else:                                                         # the light has gone through: the lit part and the dark part fall away from each other
            e = ease(cut)
            for light in (False, True): s = 1 if light else -1; B = frame(s * 1.6 * e, s * 1.9 * e); blocks(m, add(add(c, (s, 0, 0), .35 + 1.5 * e), (0, 1, 0), .5 * e - 2.0 * e * e), B, r * (1 - .7 * cut), .12, share, light, PALE if light else COAL, SHADE if light else NIGHT, ROWS[:3])
def lance(m, t):
    if t < 27: return
    charge, end = smooth((t - 27) / 8), LENS[4] + 1.9; bead = add(SUN, (cos(2.2) * R, sin(2.2) * R, .3)); tip = (LX, LANE, FROM); fade = clamp((t - 48) / 7)
    if t < SHOT + .5: q = mix(bead, tip, smooth((t - 31) / 5)); m.gem(q, (0, 1, 0), .06 + .16 * charge, 1.9 * charge + .1, WHITE, 0, False); m.gem(q, (cos(t * .2), 0, sin(t * .2)), .06 + .16 * charge, 1.3 * charge + .1, WHITE, 0, False); m.glow(q, .6 * charge + .05, HOT, .8)      # the last bead of sunlight slides from the rim to the sceptre
    reach = clamp((t - SHOT) / 6)
    if reach <= 0 or fade >= 1: return
    z1 = FROM + (end - FROM) * reach; z0 = FROM + (end - FROM) * smooth((t - 46) / 7); w = (1 - fade) * (1 + .12 * sin(t * 1.4)); a = t * .22
    m.box((LX, LANE, (z0 + z1) / 2), (.17 * w, 0, 0), (0, .17 * w, 0), (0, 0, (z1 - z0) / 2 + .01), WHITE, False)
    N = 4
    for k in range(2):                                               # two ropes of fire wind round the white core, in short straight pieces
        for q in range(N): f0, f1 = (z0 + (z1 - z0) * v / N for v in (q, q + 1)); w0, w1 = (a + k * pi + v * .62 for v in (f0, f1)); m.bar((LX + cos(w0) * .36 * w, LANE + sin(w0) * .36 * w, f0), (LX + cos(w1) * .36 * w, LANE + sin(w1) * .36 * w, f1), .085 * w, HOT if k else FIRE, False)
    m.glow_line((LX, LANE, z0), (LX, LANE, z1), 1.7 * w, HOT, .7)
    for k in range(3):                                               # crescents of gold run down the line in front of the light's edge
        u = ((t - SHOT) * .13 + k / 3) % 1; zc = FROM + (end - FROM) * u; r = .62 + .5 * u
        if zc < z1 and zc > z0:
            for j in range(3): b = -a * .7 + k * 2.1 + (j - 1) * .62; o, s = (cos(b), sin(b), 0), (-sin(b), cos(b), 0); g = .11 if j == 1 else .06; m.box(add((LX, LANE, zc), o, r), mul(o, g), mul(s, r * .32), (0, 0, .09), GOLD, False)
def lane(m, t):
    """where it strikes: black crystal stands up on both sides of the line, clear at the edge; it topples outward when the light is gone"""
    for k in range(7):
        s = -1 if k % 2 else 1; i = k // 2; z = 2.0 + i * 2.6 + .5 * rnd(k, 1); g = ease((t - 24 - i * 1.6) / 7); f = smooth((t - 52 - i) / 9)
        if g <= 0 or f >= 1: continue
        h = (.55 + .5 * rnd(k, 5)) * g * (1 - f * .6); lean = s * (.28 + 1.1 * f); u = (sin(lean), cos(lean), 0); m.gem(add((LX + s * 1.5, 0, z), u, h * .42), u, .34 * (1 - f * .5), h * 2.5, (CLEAR, COAL, ROSE, CLEAR, COAL)[(k * 3) % 5], .4 + k)      # its widest part stands on the ground
def burst(m, t):
    e = (t - SHOT - 6) / 15
    if not 0 < e < 1: return
    c = (LX, LANE, LENS[4] + 1.9); o = ease(e)
    for k in range(6): a = tau * k / 6 + .3; d = (cos(a) * .85, sin(a) * .85, .25 + .5 * rnd(k, 8)); m.gem(add(add(c, d, .3 + 2.3 * o), (0, 1, 0), -1.3 * e * e), add(d, (0, -1, 0), e), .17 * (1 - e), 1.25 * (1 - e) + .05, (HOT, WHITE, CLEAR)[k % 3], t * .1 + k, False)
    m.glow(c, 1.6 * (1 - e), HOT, .8 * (1 - e))
def effect(m, t): black_sun(m, t); lane(m, t); moons(m, t); lance(m, t); burst(m, t)

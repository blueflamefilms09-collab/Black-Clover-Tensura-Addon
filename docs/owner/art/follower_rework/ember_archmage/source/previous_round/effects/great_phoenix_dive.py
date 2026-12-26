"""Great Phoenix Dive, ultimate: the phoenix unfolds above her, dives down the lane and bursts into a dome of feathers"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from plumage import *
DURATION, MOMENTS = 60, (15, 27, 42)
VIEWS = {15: (22, 6, 13, (0, 4.4, 0)), 27: (48, 13, 19, (0, 3.0, 7.5)), 42: (52, 15, 27, (0, 2.6, 12.5))}      # yaw, pitch, blocks across, centre: one camera for each moment
YAW, SIZE, CENTER = 50, 30, (0, 3.5, 11)
LANE, HALF, GO, HIT = 24., 4., 18, 34

def pose(t): k, b = ease(t / 9), ease((t - GO) / 4); return {"arm_r": [18 + 107 * k - 45 * b, 14 * k * (1 - b), 0], "arm_l": [150 * k - 70 * b, 24 * k * (1 - b), 0]}
def path(t):
    if t <= GO: return V(0, 3.2 + 2.6 * ease(t / 14) + .12 * sin(t * .3), -.9)
    k = ((t - GO) / (HIT - GO)) ** 1.35; return V(0, 5.8 - 4.3 * smooth(k * 1.25) + .5 * max(0, k - .8), -.9 + (LANE - 3.1) * k)

def bird(m, t):
    k = ease((t - 2) / 12); g = clamp((t - GO) / 5); c = path(t); f = unit(path(t + .6) - path(t)) if t > GO else V(0, 0, 1); f = unit(f * g + V(0, .45, .9) * (1 - g)); s = V(1, 0, 0); u = np.cross(f, s); u = u if u[1] > 0 else -u; at = lambda x, y, z: c + (s * x + u * y + f * z) * k
    # body, breast, neck, head, beak, eyes, crest
    m.gem(at(0, 0, -.1), -f, .72 * k, 3.4 * k, RED, pi / 4); m.gem(at(0, -.2, .35), -f, .5 * k, 1.9 * k, GOLD, pi / 4, lit=False); m.bar(at(0, .1, .8), at(0, .62, 1.75), .3 * k, FIRE); m.box(at(0, .82, 2.0), s * .33 * k, u * .3 * k, f * .4 * k, AMBER); m.gem(at(0, .74, 2.6), f, .18 * k, .85 * k, TRIM, pi / 4)
    for x in (-1, 1): m.box(at(.34 * x, .92, 2.15), s * .04 * k, u * .09 * k, f * .1 * k, WHITE, lit=False)
    for x in (-1, 0, 1): feather(m, at(.12 * x, 1.05, 1.85), u * .8 - f * (.7 + .1 * sin(t * .5 + x)) + s * .28 * x, s, (1.2 - .25 * abs(x)) * k, .3, AMBER, WHITE, .04)
    # wings: a jointed arm, long flight feathers behind it, gold covers over them. They open while it rises, beat once, and are swept back in the dive
    beat = .55 + .25 * sin(t * .35) if g <= 0 else .55 * (1 - g) + .22 * sin(t * .5) * g; o = ease((t - 5) / 9); sweep = .75 * g
    for x in (-1, 1):
        a1, a2 = beat * o + 1.1 * (1 - o), beat * .35 * o + 1.3 * (1 - o) - .2 * g; d1 = unit(s * x * cos(a1) + u * sin(a1) - f * sweep * .35); d2 = unit(s * x * cos(a2) + u * sin(a2) - f * sweep); p0 = at(.45 * x, .3, .55); p1 = p0 + d1 * 1.7 * k; p2 = p1 + d2 * 1.6 * k; n = unit(np.cross(d1, f)); n = n if n @ u > 0 else -n
        m.bar(p0, p1, .17 * k, FIRE); m.bar(p1, p2, .13 * k, FIRE)
        for i in range(9):
            h = i / 8; p = p0 + (p1 - p0) * min(1, h * 2) + (p2 - p1) * max(0, h * 2 - 1); d = unit(-f * (1.25 - h * (.95 - .7 * g)) + (d1 if h < .5 else d2) * (.12 + 1.15 * h ** 2) * (1 - .3 * g)); L = (1.7 + 1.3 * h + .12 * sin(t * .4 + i)) * k; feather(m, p - n * .03 * i, d, n, L, .62 * k, (RED, FIRE)[i & 1], AMBER, .04, .66)
        for i in range(4): h = (i + .4) / 4; p = p0 + (p1 - p0) * min(1, h * 2) + (p2 - p1) * max(0, h * 2 - 1); feather(m, p + n * .14, unit(-f + (d1 + d2) * .35 * h), n, 1.05 * k, .55 * k, GOLD, None, .05)
    # three streamers of tail feathers, each length later than the one before it
    for x in (-1, 0, 1):
        p = at(.25 * x, .05, -1.5); d = -f
        for i in range(4):
            w = .22 * sin(t * .35 - i * .9 + x) + .2 * x; d = unit(-f + s * w + u * (.3 * sin(t * .3 - i * .8) - .1 * i * (1 - g))); L = 1.15 * k; feather(m, p, d, u, L * 1.25, (.5 if i < 3 else .75) * k, (FIRE, AMBER)[i == 3], WHITE if i == 3 else None, .05); p = p + d * L
    m.glow(at(0, .1, .3), 2.0 * k, 0xFFFF8A2A, .5); return c

def effect(m, t):
    live = 1 - clamp((t - 48) / 12)
    if t < HIT: bird(m, t)
    # the lane catches fire on both edges as the bird goes over it: this is the real width of the hit
    front = path(min(t, HIT))[2] if t > GO else -9
    for i in range(5):
        z = 2.4 + i * 3.2
        if front < z or live < .05: continue
        age = min(1, (front - z) / 3) if t < HIT else 1
        for x in (-1, 1): h = (1.7 + .35 * sin(t * .6 + i * 2 + x)) * age * live; feather(m, (x * (HALF - .2), -.1, z), (.14 * sin(t * .5 + i), 1, -.25), (x, 0, -.7), h, .75 * live, (FIRE, RED)[i & 1], (GOLD, AMBER)[i & 1], .06, .4)
    # gather: feathers of light are drawn up out of the staff and her crown into the bird
    if t < 14:
        for i in range(8): g = clamp((t - i * .8) / 7); a = i * 2.4 + t * .3; r = 1.1 * sin(g * pi) + .15; m.gem((cos(a) * r, 2.2 + 2.6 * g, sin(a) * r - .5 * g), (cos(a), 1.5, sin(a)), .1, .5 * (1 - g) + .1, (GOLD, AMBER)[i & 1], a, lit=False)
    # the burst: a white heart, a dome of three storeys of flame feathers that opens like a flower, a thick wave on the ground, plumes that rain down
    if t >= HIT:
        q = t - HIT; c = V(0, .2, LANE - 4); o = back(q / 9); r = HALF * o * (1 + .12 * ease((q - 9) / 12)); burn = 1 - clamp(q / 13)
        if burn > .05: [m.gem(c + V(0, 2.0, 0), (sin(z), 2.2, cos(z) * .5), 1.5 * ease(q / 4) * (.3 + .7 * burn), 6 * ease(q / 4) * (.3 + .7 * burn), (WHITE, GOLD)[z & 1], z + t * .15, lit=False) for z in (0, 1)]; m.glow(c + V(0, 1, 0), 3.4, 0xFFFFA23C, .7 * burn)
        if live > .05:
            opened = ease((q - 11) / 14)
            for j, (nn, e, L, col) in enumerate(((12, 0., 3.0, RED), (10, .55, 2.7, FIRE), (6, 1.05, 2.3, AMBER))):
                for i in range(nn):
                    a = (i + .5 * j) * tau / nn + (.03, -.04, .05)[j] * q; D = lambda e: V(cos(a) * cos(e), sin(e), sin(a) * cos(e)); d, up, n = D(e), D(e + pi / 2), D(e + .35); root = c + d * r + V(0, .4 * opened * j, 0)
                    feather(m, root, up * (1 - .8 * opened) + n * 1.1 * opened, n * (1 - .6 * opened) - up * opened, L * (.35 + .65 * o) * live, 1.7 * live ** .5, col, (AMBER, GOLD, WHITE)[j], .08, .5)
            for i in range(12): a = i * tau / 12 + .2; d = V(cos(a), 0, sin(a)); w = r + .25 + .6 * ease(q / 20); m.box(c + d * w - V(0, .02, 0), V(-sin(a), 0, cos(a)) * w * .2, (0, .2 * live, 0), d * .16, (TRIM, FIRE)[i & 1])
        for i in range(12):
            a = i * 2.4; f = clamp(q / 24); r2 = 1.5 + 4.2 * ease(f) * (.6 + .4 * sin(i * 3)); y = 1 + (3 + sin(i * 5)) * 4 * f * (1 - f) + 1.6 * (1 - f); z = 1 - clamp((f - .75) / .25)
            if q > 1 and z > .05: d = V(cos(a + t * .12), .35 * sin(t * .3 + i), sin(a + t * .12)); feather(m, c + V(cos(a) * r2, y, sin(a) * r2), d, (0, 1, .3), .8 * z, .3 * z, (GOLD, FIRE)[i & 1], None, .03)

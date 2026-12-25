"""War-Doll Seraph - Annihilation Glaive (ultimate): a glaive as long as a nave falls, and a wall of cathedral windows runs down the lane"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from seraph import *
DURATION, MOMENTS = 58, (13, 31, 47)
VIEWS = ((-50, 8, 13, (0, 4.2, .2)), (-56, 14, 21, (0, 2.6, 10.5)), (-56, 14, 21, (0, 2.6, 10.5))); BACK = (-160, 24, 17, (0, 2.0, 8))
N, STEP = 7, 2.9                                             # seven windows on 22 blocks
def swing(t): return np.radians(mix(118, 4, heavy((t - 14) / 6)) if t > 14 else 118 - 8 * sin(t * .3) * (1 - t / 14))
def arm(t): return 101 - 90 + float(np.degrees(swing(t)))     # the halberd stands 101 degrees off a hanging arm (its item display), so her own halberd lies inside the great one
def pose(t): return {"arm_r": [arm(t), 0, 0], "arm_l": [arm(t) - 6, -16, 0]}

def window(m, z, h, crack, k):
    """a lancet window that stands along the lane: gold frame, six lights of coloured glass, a white star; the pillar is shared with the next one. Broken: the glass flies, the frame comes apart and sinks"""
    w = STEP / 2; sink = 1.5 * heavy(crack); q = h / 4.2; eave = h - 1.35 * q; thin = 1 - .6 * crack
    m.box((0, .08, z), (1., 0, 0), (0, .08 * (1 - crack), 0), (0, 0, .26), BRASS)      # the sill is as wide as the blow: 2 blocks
    if h < .15: return
    x = .5 * crack * (1 - 2 * (k & 1)); m.bar((x, 0, z + w), (0, max(.1, eave + .15 - sink), z + w), .13 * thin, GOLD); m.gem((x, eave + .55 * q - sink, z + w), (0, 1, 0), .14 * thin, .9 * q, HOT, pi / 4, lit=False)
    for s in (-1, 1):                                          # the two sides of the point; broken, they turn level and drop to either side of the wall
        lo, hi = V(0, eave, z + s * w), V(0, h, z); e = V(s * 1.1 * ease(crack), -2.6 * heavy(crack), -s * .25 * crack); m.bar(lo + e, hi + e * (.3, 1, 1) - V(0, 1.9 * ease(crack) * q, 0), .1 * thin, GOLD)
    if crack <= 0:
        glass = (NAVY, CORE, IVORY, SKY)
        for sx in (-1, 1):
            X = sx * .05; n = (sx, 0, 0)
            for s in (-1, 1):
                a, b = z + s * .07, z + s * (w - .12)
                for r in range(3): y0, y1 = .18 + (eave - .1) * r / 3, .1 + (eave - .1) * (r + 1) / 3; m.face([(X, y0, a), (X, y0, b), (X, y1, b), (X, y1, a)], glass[(k + r + (s > 0) * 2) % 4], n)
                m.face([(X, eave + .08, a), (X, eave + .08, b), (X, h - .16 * q, a), (X, h - .16 * q, a)], PORC, n)
        m.gem((0, eave + .4 * q, z), (0, 1, 0), .2 * q, 1.0 * q, HOT, lit=False)
    else:
        for j in range(5): a = j * 2.4 + k; e = ease(crack); m.gem((sin(a) * 1.8 * e, .6 + .75 * j * q + (.7 * e - 2.4 * heavy(crack)) * (.6 + .2 * j), z + cos(a) * (.6 + .8 * e)), (sin(a), 1.2 - e, cos(a)), .34 * (1 - .75 * crack), 1.25 * (1 - .6 * crack), (NAVY, SKY, HOT, CORE, PORC)[j], a + crack * 5, lit=j != 2)

def effect(m, t):
    build, gone = ease(t / 12), ease((t - 21) / 6); a = swing(t); th = np.radians(arm(t)); hand = V(-.31, 1.375 - .55 * cos(th), .55 * sin(th)); d = V(0, sin(a), cos(a)); e = V(0, -cos(a), sin(a)); x = V(1., 0, 0)     # d = along the glaive, e = its cutting side
    at = lambda along, side=0.: hand + d * along + e * side
    # 1 the great glaive: shaft, collars, rose window with the core, a blade of five porcelain plates with a white edge. It comes together from its pieces
    if gone < 1:
        f = 1 - build; m.bar(at(-1.2), at(3.0 * build), .07 * (1 - gone), PORC)
        for k in range(3): m.box(at(.6 + k * 1.05 * build), d * .09, e * .14 * (1 - gone), x * .14 * (1 - gone), GOLD)
        m.ring(at(3.35 * build + .1), x, .42 * build * (1 + gone), .08 * (1 - gone), GOLD, 10); m.gem(at(3.35 * build + .1), d, .2 * build * (1 - gone), .62 * build, CORE, t * .2, lit=False)
        for k in range(5):
            u = k / 4; c = at(4.1 + k * .62, -.12 + .5 * u * u - .12 * k) + V((k & 1) * 2 - 1., .4, 0) * (f * 2.2 + gone * 1.6) * (.6 + .2 * k); wide = (.42, .5, .46, .36, .2)[k] * (1 - gone); q = .34 * (1 - .5 * f)
            lean = unit(d + e * (-.12 + .16 * k * .4)); s = unit(np.cross(x, lean)); s = s if s @ e > 0 else -s
            m.box(c, lean * q, s * wide, x * .09, PORC); m.box(c + s * wide, lean * q, s * .06, x * .05, HOT, lit=False); m.box(c - s * wide * .55, lean * q, s * .05, x * .12, GOLD)
            if k == 4: m.gem(c + lean * (q + .2) + s * .06, lean, .19 * (1 - gone), 1.0 * build, HOT, lit=False)      # the point
        for k in range(3): feather(m, at(3.5 + k * .28, -.35), -e + d * (.2 + .45 * k), x, 1.15 * build * (1 - gone), .26)             # the wing on its back
    # 2 halo blades wind down the shaft while it gathers, against the glaive's own turn
    if t < 17:
        for k in range(6): blade(m, at(5.2 * ((k / 6 + t * .03) % 1)), d, tau * k / 3 - t * .3, .6 * build, .42 * build)
    # 3 the wall: window after window rises behind a running front, stands, breaks in the same order
    front = (t - 19) * 1.55
    for k in range(N):
        z = 2.6 + k * STEP; rise = ease((front - z + 1.2) / 4.6)
        if rise > 0:
            crack = clamp((t - 39 - k * .8) / 13)
            if crack < 1: window(m, z, (3.5 + .2 * k) * rise, crack, k)
    # 4 the front itself: a white crescent with a gold back, two feathers as its bow wave
    if 0 < front < 23:
        q = min(1, front / 3, (23 - front) / 2); c = V(0, 1.7, front + 1)
        for k in range(5): h = (k - 2) * .72; bend = -.16 * (k - 2) ** 2; n = unit(V(0, 1, .32 * (2 - k))); m.box(c + V(0, h * q, bend), n * .43 * q, x * .06, np.cross(x, n) * .16, HOT, lit=False)
        for s in (-1, 1): feather(m, c + V(s * .15, -1.4, -.1), V(s * .8, .35, -1.1), V(0, 1, 0), 1.5 * q, .3)
        m.glow(c, .8 * q, 0xFFFFDE90, .9)
    if t < 20: m.glow(at(3.4 * build), .5 * build, 0xFF7CC8FF, build)

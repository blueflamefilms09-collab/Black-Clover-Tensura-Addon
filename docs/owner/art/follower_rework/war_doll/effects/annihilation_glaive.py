"""War-Doll Seraph - Annihilation Glaive (ultimate): a glaive as long as a nave falls, and a wall of cathedral windows runs down the lane"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from seraph import *
DURATION, MOMENTS = 58, (13, 33, 47)
VIEWS = ((-50, 8, 13, (0, 4.2, .2)), (-56, 14, 22.5, (0, 2.6, 11.6)), (-56, 14, 22.5, (0, 2.6, 11.6))); BACK = (-150, 22, 18, (0, 2.7, 8.5))
N, STEP = 5, 4.1                                             # five windows on 22 blocks, each one taller than the last
def HIDE(t): return ("halo",) if 1 < t < 17 else ()          # her halo blades wind round the shaft while it gathers
def swing(t): return np.radians(mix(118, 4, heavy((t - 14) / 6)) if t > 14 else 118 - 8 * sin(t * .3) * (1 - t / 14))
def arm(t): return 101 - 90 + float(np.degrees(swing(t)))     # the halberd stands 101 degrees off a hanging arm (its item display), so her own halberd lies inside the great one
def pose(t): return {"arm_r": [arm(t), 0, 0], "arm_l": [arm(t) - 6, -16, 0]}

def lancet(w, h, spring):
    """the outline of a pointed window as (z, y), from the left foot over the point to the right foot: two jambs and an arch of six pieces"""
    side = [(w - 2 * w * cos(q), spring + (h - spring) * sin(q) / sin(pi / 3)) for q in (pi / 9, pi / 4.5)]      # each side is an arc round the other side's springing point: a true lancet
    return [(-w, 0), (-w, spring)] + side + [(0, h)] + [(-z, y) for z, y in side[::-1]] + [(w, spring), (w, 0)]

def frame(m, z, outer, inner, x, colour, inside):
    """a stone-thick arch between two outlines: face, reveal and back of every piece, only what shows"""
    P, Q = ([V(0, y, z + a) for a, y in o] for o in (outer, inner)); X = V(x, 0, 0)
    for i in range(len(P) - 1):
        a, b, c, d = P[i], P[i + 1], Q[i + 1], Q[i]; n = np.cross(b - a, (1, 0, 0)); n = n if n @ ((a + b) / 2 - (c + d) / 2) > 0 else -n
        for k in (1, -1): m.face([a + X * k, b + X * k, c + X * k, d + X * k], colour, (k, 0, 0))
        m.face([a + X, b + X, b - X, a - X], colour, n); m.face([d + X, c + X, c - X, d - X], inside, -n)

def window(m, z, h, crack, k):
    """one cathedral window that stands along the lane: thick gold arch, a white inner frame set back in it, and glass in the middle of the wall that shows her six wings round the core. Broken: the glass flies, the arch falls into its pieces"""
    w = STEP / 2 - .06; s = h * .5
    if h < .3: return
    if crack <= 0:
        A, B, C = lancet(w, h, s), lancet(w - .24, h - .34, s), lancet(w - .4, h - .58, s); frame(m, z, A, B, .3, GOLD, BRASS); frame(m, z, B, C, .13, PORC, SHADE)
        m.gem((0, h + .16, z), (0, 1, 0), .1, .7, HOT, pi / 4, lit=False)
        c = V(0, s * .92, z); W, H = w - .42, h - .62
        for q in (1, -1):                                        # six wings of glass, darker below: sky, ivory, navy; each has a pale tip band
            for (z0, y0, z1, y1, z2, y2, z3, y3), dark, pale in (((.12, .28, .3, .16, .74, .62, .1, .92), SKY, IVORY), ((.34, .1, .34, -.12, .97, -.1, .97, .42), IVORY, GOLD), ((.12, -.28, .3, -.18, .97, -.32, .97, -.94), NAVY, CORE)):
                up = H - c[1]; Y = lambda y: y * (up if y > 0 else c[1] - .06); p = [V(0, c[1] + Y(y), z + q * a * W) for a, y in ((z0, y0), (z1, y1), (z2, y2), (z3, y3))]; e, f = mix(p[1], p[2], .68), mix(p[0], p[3], .68)
                m.face([p[0], p[1], e, f], dark, lit=False); m.face([f, e, p[2], p[3]], pale, lit=False)
        m.gem(c, (0, 1, 0), .24, .62 * h / 4, CORE, lit=False)
    else:
        e, g, thin = ease(crack), heavy(crack), 1 - .6 * crack
        A = lancet(w - .12, h - .17, s); n = len(A) - 1
        for i in range(n):                                      # jambs sink, arch pieces turn and drop to either side
            a, b = V(0, A[i][1], z + A[i][0]), V(0, A[i + 1][1], z + A[i + 1][0]); jamb = i in (0, n - 1); side = 1 - 2 * (i & 1); d = (b - a) / 2 * (1 - .25 * crack)
            go = V(0, -s * .85 * g, 0) if jamb else V(side * 1.3 * e, max(-(a + b)[1] / 2 + .12, -1.0 * e - 3.4 * g), .3 * e * side); m.bar((a + b) / 2 + go - (d if jamb else d + V(side * .5 * e, 0, 0)), (a + b) / 2 + go + (d if jamb else d + V(side * .5 * e, 0, 0)), .15 * thin, (GOLD, PORC)[not jamb and i & 1])
        for j in range(6): a = j * 1.05 + k; m.gem((sin(a) * 1.5 * e, max(.15, .8 + .5 * j * h / 4 + .5 * e - 2.6 * g), z + cos(a) * (.5 + .7 * e)), (sin(a), 1.2 - e, cos(a)), .3 * (1 - .7 * crack), 1.1 * (1 - .6 * crack), (NAVY, SKY, IVORY, CORE, IVORY, SKY)[j], a + crack * 5, lit=False)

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
        for k in range(8): blade(m, at(5.2 * ((k / 8 + t * .03) % 1)), d, tau * k / 3 - t * .3, .5 * build, .5 * build)
    # 3 the wall: window after window rises behind a running front, stands, breaks in the same order
    front = (t - 19) * 1.55
    for k in range(N):
        z = 3.1 + k * STEP; rise = ease((front - z + 1.6) / 4.6)
        if rise > 0:
            crack = clamp((t - 39 - k * 1.2) / 13)
            if crack < 1: window(m, z, (2.9 + .8 * k) * rise, crack, k)
    # two unbroken gold edges on the ground: the blow is 2 blocks wide
    run = min(22.6, front + 1); off = clamp((t - 42) / 13)
    if run > 1.4 and off < 1:
        for s in (-1, 1): m.bar((s, .06, 1.1 + 21 * off), (s, .06, max(run, 1.2 + 21 * off)), .06, GOLD, lit=False)
    # 4 the front itself: a white crescent with a gold back, two feathers as its bow wave
    if 0 < front < 23:
        q = min(1, front / 3, (23 - front) / 2); c = V(0, 1.7, front + 1)
        for k in range(5): h = (k - 2) * .72; bend = -.16 * (k - 2) ** 2; n = unit(V(0, 1, .32 * (2 - k))); m.box(c + V(0, h * q, bend), n * .43 * q, x * .06, np.cross(x, n) * .16, HOT, lit=False)
        for s in (-1, 1): feather(m, c + V(s * .15, -1.4, -.1), V(s * .8, .35, -1.1), V(0, 1, 0), 1.5 * q, .3)
        m.glow(c, .8 * q, 0xFFFFDE90, .9)
    if t < 20: m.glow(at(3.4 * build), .5 * build, 0xFF7CC8FF, build)

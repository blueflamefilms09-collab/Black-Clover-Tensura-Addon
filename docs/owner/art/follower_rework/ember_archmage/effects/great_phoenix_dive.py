"""Great Phoenix Dive, ultimate: the phoenix unfolds above her, dives down the lane and bursts into a flower of feathers"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from plumage import *
DURATION, MOMENTS = 60, (15, 27, 45)
VIEWS = {15: (30, 12, 14, (.0, 4.1, 0)), 27: (48, 14, 19, (0, 2.6, 7.5)), 45: (36, 17, 19, (0, 2.6, 15))}      # yaw, pitch, blocks across, centre: one camera for each moment
CLOSE = {15: (44, 14, 5.2, (0, 6.5, .6))}
YAW, SIZE, CENTER = 50, 30, (0, 3.5, 11)
LANE, HALF, GO, HIT = 24., 4., 18, 34

def pose(t):
    """the staff is lifted to the bird and dips after it when it dives (wrist = shaft angle off the arm), then stands up again; the arm keeps out to her side, clear of her face"""
    k, b, up = ease(t / 9), ease((t - GO) / 4), ease((t - 42) / 10); a = 18 + 107 * k - 45 * b; return {"arm_r": [a, 14 * k * (1 - b), -18], "arm_l": [150 * k - 70 * b, 24 * k * (1 - b), 0], "wrist": a + 90 - (94 - 60 * b * (1 - up))}
def path(t):
    if t <= GO: return V(0, 3.2 + 2.6 * ease(t / 14) + .12 * sin(t * .3), -.9)
    k = ((t - GO) / (HIT - GO)) ** 1.35; return V(0, 5.8 - 4.3 * smooth(k * 1.25) + .5 * max(0, k - .8), -.9 + (LANE - 3.1) * k)

def taper(m, a, b, wa, wb, col, s, lit=True):
    """a four-sided piece that gets thinner from a to b, open at the ends (they sit inside the next piece). At most 2 or 3 sides are seen."""
    a, b = V(a), V(b); u = unit(np.cross(b - a, s)); A = [a + (s * i + u * j) * wa for i, j in ((-1, -1), (1, -1), (1, 1), (-1, 1))]; B = [b + (s * i + u * j) * wb for i, j in ((-1, -1), (1, -1), (1, 1), (-1, 1))]
    for i in range(4): j = (i + 1) % 4; q = [A[i], A[j], B[j], B[i]]; k = np.cross(A[j] - A[i], B[i] - A[i]); k = k if k @ (sum(q) / 4 - (a + b) / 2) > 0 else -k; m.face(q, col, k, lit)

def bird(m, t):
    k = ease((t - 2) / 12); g = clamp((t - GO) / 5); c = path(t); f = unit(path(t + .6) - path(t)) if t > GO else V(0, 0, 1); f = unit(f * g + V(0, .12, .99) * (1 - g)); s = V(1, 0, 0); u = np.cross(f, s); u = u if u[1] > 0 else -u; at = lambda x, y, z: c + (s * x + u * y + f * z) * k
    # body and breast; a neck of two pieces that gets thinner and bends forward like a swan's; it stretches in the dive
    m.gem(at(0, 0, -.1), -f, .66 * k, 3.3 * k, RED, pi / 4); m.gem(at(0, -.16, .45), -f, .46 * k, 1.7 * k, AMBER, pi / 4, lit=False)
    n0, n1, n2 = at(0, .02, .55), at(0, .62 - .32 * g, 1.35 + .25 * g), at(0, 1.45 - .9 * g, 1.55 + .85 * g); j = unit(n2 - n1) * .12 * k; taper(m, n0, n1 + unit(n1 - n0) * .1 * k, .36 * k, .23 * k, RED, s); taper(m, n1 - j, n2 + j, .22 * k, .15 * k, FIRE, s)
    # head: a wedge that narrows to the beak; the beak goes on from it, gold, and its end hooks down; a dark line under it is the mouth; dark brow and lit eye
    h = unit(f * (1 - .15 * (1 - g)) - u * .16 * (1 - g)); w = np.cross(h, s); w = w if w @ u > 0 else -w; H = lambda x, y, z: n2 + (s * x + w * y + h * z) * k
    m.gem(H(0, .08, -.05), -h, .3 * k, .9 * k, FIRE, pi / 4); taper(m, H(0, .1, -.12), H(0, .03, .5), .3 * k, .17 * k, AMBER, s); taper(m, H(0, .06, .48), H(0, .02, .86), .17 * k, .1 * k, GOLD, s); m.gem(H(0, -.1, .9), w * -1 + h * .12, .1 * k, .46 * k, TRIM, pi / 4); taper(m, H(0, -.13, .45), H(0, -.14, .74), .1 * k, .05 * k, COAL, s)
    for x in (-1, 1): two(m, [H(x * z, y, q) for z, y, q in ((.275, .17, .06), (.235, .13, .3), (.245, .03, .24), (.28, .04, .08))], s * x + h * .2, WHITE, False); two(m, [H(x * z, y, q) for z, y, q in ((.3, .27, -.04), (.23, .15, .36), (.24, .1, .34), (.3, .17, -.04))], s * x + h * .2, COAL)
    # crest: three quills that stream back from the brow, the middle one longest
    for x in (-1, 0, 1): quill(m, H(.1 * x, .22, -.1), w * (.95 - .5 * g) - h * (.75 + .1 * sin(t * .5 + x)) + s * .36 * x, s * (1 if x >= 0 else -1) + h * .3, (1.25 - .35 * abs(x)) * k, .34 * k, FIRE, GOLD, .12)
    # wings: jointed arm, one storey of nine long flight feathers, and over the arm coverts that lie like roof tiles; the coverts hide the bones
    beat = .55 + .25 * sin(t * .35) if g <= 0 else .55 * (1 - g) + .22 * sin(t * .5) * g; o = ease((t - 5) / 9); sweep = .75 * g
    for x in (-1, 1):
        a1, a2 = beat * o + 1.1 * (1 - o), beat * .35 * o + 1.3 * (1 - o) - .2 * g; d1 = unit(s * x * cos(a1) + u * sin(a1) - f * sweep * .35); d2 = unit(s * x * cos(a2) + u * sin(a2) - f * sweep); p0 = at(.4 * x, .3, .55); p1 = p0 + d1 * 1.7 * k; p2 = p1 + d2 * 1.6 * k; fd = unit(-f * (.3 + .7 * g) - u * .95 * (1 - g)); n = unit(np.cross(d1, fd)); n = n if n @ (u + f * (1 - g)) > 0 else -n       # hovering, the feathers hang down like an open cloak; in the dive they stream back
        on = lambda h: p0 + (p1 - p0) * min(1, h * 2) + (p2 - p1) * max(0, h * 2 - 1); taper(m, p0, p1, .2 * k, .14 * k, FIRE, unit(np.cross(d1, n))); taper(m, p1, p2, .14 * k, .06 * k, FIRE, unit(np.cross(d2, n)))
        for i in range(9):
            h = i / 8; p = on(h); d = unit(fd * (1.25 - h * (.95 - .7 * g)) + (d1 if h < .5 else d2) * (.12 + 1.15 * h ** 2) * (1 - .3 * g)); L = (1.7 + 1.3 * h + .12 * sin(t * .4 + i)) * k; q = unit(np.cross(d, n)); r = p - n * .03 * i; w0 = .33 * k
            two(m, [r, r + d * L * .55 + q * w0, r + d * L * .62, r + d * L * .5 - q * w0], n, (RED, WINE)[i & 1]); two(m, [r + d * L * .4, r + d * L * .52 + q * w0 * 1.1, r + d * L, r + d * L * .47 - q * w0 * 1.1], n, (FIRE, AMBER)[i & 1], False)
        for i in range(6):
            h = (i + .3) / 5.6; p = on(h) + n * .2 * k - fd * .16 * k; d = unit(fd + (d1 + d2) * .3 * h - n * .12); q = unit(np.cross(d, n)); L = (1.15 - .4 * h) * k; w0 = .3 * k; two(m, [p, p + d * L * .5 + q * w0, p + d * L, p + d * L * .5 - q * w0], n - fd * .4, (GOLD, AMBER)[i & 1]); two(m, [p - n * .3 * k, p - n * .3 * k + d * L * .5 + q * w0, p + d * L - n * .1, p - n * .3 * k + d * L * .5 - q * w0], -n - fd * .5, FIRE)
    # tail: three long streamers of two bending lengths, each widening into one eye feather
    for x in (-1, 0, 1):
        p = at(.2 * x, .05, -1.4)
        for i in range(2):
            w1 = .2 * sin(t * .35 - i * .9 + x) + (.28 + .1 * i) * x; d = unit(-f + s * w1 + u * (.28 * sin(t * .3 - i * .8) - (.1 + .35 * i) * (1 - g))); L = (1.35 + .3 * (x == 0)) * k; z = unit(np.cross(d, u)); taper(m, p, p + d * L, (.1 + .02 * i) * k, (.12 + .03 * i) * k, (RED, FIRE)[i], z); p = p + d * L * .96
        quill(m, p - d * .1, d, u, (1.9 + .3 * (x == 0)) * k, 1.15 * k, FIRE, AMBER, .18, GOLD, WHITE)
    m.glow(at(0, .1, .3), 1.8 * k, 0xFFFF8A2A, .45); return c

def effect(m, t):
    live = 1 - clamp((t - 48) / 12)
    if t < HIT: bird(m, t)
    # the lane catches fire on both edges as the bird goes over it: broad feathers, the flat side to the lane, one every 3 blocks, the root exactly on the edge of the hit
    front = path(min(t, HIT))[2] if t > GO else -9
    for i in range(6):
        z = 1.5 + i * 3.
        if front < z or live < .05: continue
        age = min(1, (front - z) / 3) if t < HIT else 1
        for x in (-1, 1): h = (2.3 + .2 * sin(t * .5 + i * 2 + x)) * age * live; feather(m, (x * HALF, -.15, z), (.1 * x * sin(t * .4 + i), 1, -.18), (x, 0, 0), h, 1.25 * live, (FIRE, RED)[i & 1], (GOLD, AMBER)[i & 1], .07, .42)
    # gather: feathers of light are drawn up out of the staff and her crown into the bird
    if t < 14:
        for i in range(8): g = clamp((t - i * .8) / 7); a = i * 2.4 + t * .3; r = 1.1 * sin(g * pi) + .15; m.gem((cos(a) * r, 2.2 + 2.6 * g, sin(a) * r - .5 * g), (cos(a), 1.5, sin(a)), .1, .5 * (1 - g) + .1, (GOLD, AMBER)[i & 1], a, lit=False)
    # the burst: a white heart in a flower of three different storeys: wide low petals that fall outward to the true radius, a ring of upright quills, and on top two open wings
    if t >= HIT:
        q = t - HIT; c = V(0, .2, LANE - 4); o = back(q / 9); burn = 1 - clamp(q / 13); op = ease((q - 3) / 9); z = live ** .5
        if burn > .05: [m.gem(c + V(0, 1.7, 0), (sin(j), 2.2, cos(j) * .5), 1.0 * ease(q / 4) * (.3 + .7 * burn), 4.4 * ease(q / 4) * (.3 + .7 * burn), (WHITE, GOLD)[j & 1], j + t * .15, lit=False) for j in (0, 1)]; m.glow(c + V(0, 1, 0), 3.2, 0xFFFFA23C, .65 * burn)
        if live > .05:
            D = lambda a: V(cos(a), 0, sin(a))
            for i in range(7):                                    # petals: broad, dark, lying almost flat, each its own angle
                a = i * tau / 7 + .3; lean = .5 + .62 * op + .1 * sin(i * 2.3); quill(m, c + D(a) * .9 * o, D(a) * sin(lean) + V(0, cos(lean), 0), D(a) * cos(lean) - V(0, sin(lean), 0), (3.3 + .25 * sin(i * 4)) * o * z, 2.5 * o * z, RED, FIRE, .16, WINE)
            for i in range(9):                                    # quills: slim, tall, uneven, leaning a little with the wind of the dive
                a = (i + .5) * tau / 9 + .05 * q * .3; lean = .16 + .3 * op; quill(m, c + D(a) * 1.15 * o + V(0, .2, 0), D(a) * sin(lean) + V(0, cos(lean), .16), D(a), (2.2, 3.0, 2.5)[i % 3] * o * z, .85 * z, FIRE, (AMBER, GOLD)[i & 1], .16 + .1 * op)
            for x in (-1, 1):                                     # the wings on top, opening to both sides of the lane
                for i in range(5): a = 1.35 - .3 * i * op - .08 * i; L = (4.8 - .5 * abs(i - 1.5)) * ease((q - 1) / 8) * z; quill(m, c + V(.25 * x, 1.9 + .6 * op, 0), (x * cos(a), sin(a), -.12 * i), (0, .1, -1), L, 1.05 * z, (FIRE, RED)[i & 1], (GOLD, AMBER)[i & 1], .12 * op, TRIM)
            for i in range(10): a = i * tau / 10 + .2; w = HALF - .3 + .3 * ease(q / 20); m.box(c + D(a) * w * min(1, o) - V(0, .1, 0), V(-sin(a), 0, cos(a)) * w * (.2 + .06 * sin(i * 3)), (0, (.14 + .08 * sin(i * 5)) * live, 0), D(a) * .16, (ROCK, ROCK2)[i & 1])
        for i in range(7):
            a = i * 2.4; fl = clamp(q / 24); r2 = 1.5 + 4.2 * ease(fl) * (.6 + .4 * sin(i * 3)); y = 1 + (3 + sin(i * 5)) * 4 * fl * (1 - fl) + 1.6 * (1 - fl); zz = 1 - clamp((fl - .75) / .25)
            if q > 1 and zz > .05: d = V(cos(a + t * .12), .35 * sin(t * .3 + i), sin(a + t * .12)); feather(m, c + V(cos(a) * r2, y, sin(a) * r2), d, (0, 1, .3), .8 * zz, .3 * zz, (GOLD, FIRE)[i & 1], None, .03)

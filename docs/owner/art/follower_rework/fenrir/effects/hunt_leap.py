"""Hunt Leap: he tears loose from a gold shackle, the broken chain flies after him and whips down where his claws rip three furrows"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fn import *
ABOVE = 27                                      # one more picture from above: the three cuts
DURATION, MOMENTS, SIZE, CENTER, YAW = 40, (6, 14, 18, 22, 32), 15, (0, 2.3, 8.6), -48
L, W = 14., 2.2                                 # length of the leap and half width of the landing (kit: 14 and 2.2)
FOES = ((.62, 14.7),)
EARTH, EARTHL, EARTHD = 0xFF6B4A34, 0xFF8E6848, 0xFF3A261C
LAND = L - 2.2                                  # he comes down at the near edge of the area; claws and chain cut through it
fly = lambda t: clamp((t - 8) / 10)
def at(t): f = fly(t); return (0, 4.2 * 4 * f * (1 - f) * (.75 + .25 * f), LAND * f)
def pose(t):
    c, f, l = ease(t / 7) * (t < 8), fly(t), clamp((t - 18) / 4)
    if t < 8: return {"arm_r": [-55 * c, 14, 0], "arm_l": [-55 * c, 14, 0], "leg_r": [30 * c, 4, 0], "leg_l": [-32 * c, 4, 0], "head": [-14 * c, 0, 0]}
    if f < 1: return {"arm_r": [165 - 60 * f, 14, 0], "arm_l": [165 - 60 * f, 14, 0], "leg_r": [-50 + 70 * f, 6, 0], "leg_l": [-20 + 50 * f, 6, 0]}
    return {"arm_r": [105 - 80 * l, 20, 0], "arm_l": [105 - 90 * l, 20, 0], "leg_r": [-26 + 14 * l, 6, 0], "leg_l": [32 - 18 * l, 6, 0]}
near = lambda t: (8.6, (0, 1.25, 13.6)) if t >= 18 else (SIZE, CENTER)          # preview only: the landing is shown closer
curve = lambda c, u: V(c * 1.45 + .5 * (2 * u - 1) ** 2 - .25, 0, L - 2.0 + 4.3 * u)          # the three cuts are the same curve, side by side

def effect(m, t):
    f, land, brk = fly(t), t - 18, ease((t - 29) / 11)
    # 1 the shackle round his feet: two half rings of gold. They hold, tremble, and burst when he jumps
    b = ease((t - 7) / 7)
    if t < 15:
        for s in (-1, 1):
            for k in range(4):
                a = s * (.4 + .76 * k); d = V(sin(a), 0, cos(a)); g = ease((t - k * .7) / 4) * (1 - b); p = d * (1.15 + 1.8 * b) + V(0, .22 + 1.5 * sin(pi * b) * (.6 + .2 * k), .02 * sin(t * 3)); u = V(d[2], 0, -d[0])
                if g > .05: m.box(p, u * .4 * g, V(0, .17 * g, 0), d * .1 * g, (GOLD, GOLDL)[k % 2])
    # 2 the mark on the prey: a gold collar with teeth turns over its head and shuts when he comes down
    g = ease((t - 1) / 5) * (1 - ease((t - 16) / 3)); fx, fz = FOES[0]
    if g > .05:
        for k in range(6): a = tau * k / 6 - t * .09; d = V(cos(a), 0, sin(a)); e = V(cos(a + tau / 6), 0, sin(a + tau / 6)); r = .8 - .25 * ease((t - 12) / 5); m.bar(V(fx, 2.7, fz) + d * r * g, V(fx, 2.7, fz) + e * r * g, .07, (GOLD, GOLDL)[k % 2]); fang(m, V(fx, 2.65, fz) + d * r, V(0, -1, 0) - d * .1, -d * .3, .6 * g, .12, (WHITE, CYAN, DEEP), 1) if k % 2 else None
    # 3 the chain: big links, each in the hole of the next, fixed to the broken shackle at his left hip. It trails, swings over him and strikes along the middle cut, then slides off beside it
    if t > 8:
        n = 5; hip = V(at(t)) + V(.42, .95 - .1 * (land > 0), -.05); whip = clamp((t - 15.5) / 3); grow = ease((t - 8) / 4) * (1 - ease((t - 34) / 6)); nodes = [hip]
        for k in range(n):
            lag = clamp(whip * 1.5 - .5 * k / n); sky = (200 - 14 * k + 9 * sin(t * .9 - k)) * (1 - lag) + 0 * lag; h = math.radians(sky); p = nodes[-1] + V(-.06 * (k - 1) * whip, sin(h) * 1., cos(h) * 1.) * .9 * grow
            if whip >= 1: p[1] = max(.16, hip[1] - .75 * (k + 1)) + .5 * abs(sin((t - 18.5) * 1.1 - k)) * (1 - clamp((t - 18.5) / 5)); q = curve(0, clamp((p[2] - L + 2) / 4.3)); p[0] = hip[0] + (q[0] - hip[0]) * min(1, .45 * (k + 1)) - .72 * ease((t - 23) / 3) * min(1, .5 * (k + 1))
            nodes.append(p)
        if grow > .08: chain(m, nodes, 35, corners=8); link(m, hip + (0, .02, 0), (0, .2, 1), 90, .62 * min(1, grow * 1.3), (GOLD, GOLDD))
    # 4 the hit: three gold claws come down in front of his hands and draw the cuts
    cut = clamp((t - 17.4) / 3.6)
    if 15.5 < t < 23:
        g = ease((t - 15.5) / 2) * (1 - ease((t - 20.8) / 2.2)); down = clamp((t - 15.5) / 2.2)
        for c in (-1, 0, 1): p = curve(c, cut) + V(0, .0 + 2.2 * (1 - down), 0); u, w = unit((0, -.62, .78)), V(0, -.5, -.45); fang(m, p - (u + w) * 1.7 * g, u, w, 1.7 * g, .24 * g, (GOLDL, GOLDL, GOLD), 3)
    # 5 the furrows: three parallel, curved cuts. Light deep in the cut, low lips of torn earth that lean away on both sides, gold in the broken edge
    if cut > 0:
        n = 5; fade = ease((t - 31) / 9)
        for c in (-1, 0, 1):
            for k in range(n):
                u0, u1 = k / n, (k + 1) / n; g = back((cut - u0) * 3.2) if cut > u0 else 0; g *= 1 - ease((t - 30 - .7 * k - abs(c)) / 6)
                if g < .05: continue
                a, e = curve(c, u0), curve(c, u1); d = e - a; s = unit((d[2], 0, -d[0])); full = lambda u: .35 + .65 * sin(pi * min(1, .1 + u * .95)); wa, we = .13 * full(u0), .13 * full(u1)
                up = V(0, 1, 0); m.face([a - s * wa * 1.9 + up * .02, a + s * wa * 1.9 + up * .02, e + s * we * 1.9 + up * .02, e - s * we * 1.9 + up * .02], EARTHD, up); hot = clamp(g) * (1 - fade); m.face([a - s * wa * hot + up * .04, a + s * wa * hot + up * .04, e + s * we * hot + up * .04, e - s * we * hot + up * .04], 0xFFFFE9B0 if c else 0xFFFFD98A, up, lit=False)
                for q in (-1, 1):                 # a wedge: steep towards the cut, a long slope away from it; the ends of neighbours differ, so the edge is torn
                    j = .5 + .5 * sin(k * 5.1 + c * 2.3 + q * 1.7); h = (.28 + .18 * j) * full((u0 + u1) / 2) * g; out = q * (.27 + .1 * j) * clamp(g); slip = s * q * .5 * brk * (1 + j) + up * .5 * sin(pi * brk) * j
                    A, E = a + s * q * wa * 1.7 + slip, e + s * q * we * 1.7 + slip; ta, te = A + s * out * .45 + up * h * (.75 + .25 * j), E + s * out * .45 + up * h - d * .12; oa, oe = A + s * out * 1.3 + d * .06, E + s * out * 1.25 - d * .1
                    m.face([A, E, te, ta], GOLD if (k * 2 + c + q) % 4 == 0 else EARTHL, s * -q * h + up * out * q * .1); m.face([oa, oe, te, ta], EARTH if (k + c) % 2 else 0xFF5C4030, s * q * h + up * .6 * abs(out)); m.face([E, oe, te, te], EARTHD, d)
        for k in range(8):                        # clods of earth, thrown to both sides of the cuts, away from him
            s = (-1) ** k; y = (.3 + .04 * (k % 3)) * land - .032 * land * land
            if land > 0 and y > 0: m.cube(curve(s, .3 + .09 * k) + V(s * (.35 + .13 * land * (1 + .3 * (k % 3))), y, 0), .06 + .025 * (k % 3), (EARTHL, EARTH, GOLD)[k % 3])
    if t < 8: m.glow((0, .4, 0), 1.0, 0xFFFFC860, .5 * ease(t / 6))
    elif 18 <= t < 26: m.glow(curve(0, .5) + V(0, .3, 0), 1.7, 0xFFFFC860, 1 - land / 8)

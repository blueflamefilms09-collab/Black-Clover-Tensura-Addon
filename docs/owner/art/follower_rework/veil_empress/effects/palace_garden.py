"""Palace Garden of Veils (domain, reach 12): silk-wrapped columns with crowns rise on the true edge, veils swing between them, a thick crescent moon hangs over the court"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from silk_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 100, (13, 52, 89), 27, (0, 4.4, 0), -45                                      # in the game the middle part is held 300 ticks
INSET = 52, 3.0, (0, 1.35, 0), 25                              # her, standing in the court
FOES = ((4.5, 7), (-4.5, 6.5), (7.5, -2)); R, N, H, HB = 11.6, 6, 6.4, 2.6                                           # HB = where a column breaks
def pose(t): k = ease(t / 10) * (1 - ease((t - 24) / 10)); return {"arm_r": [24 + 60 * k, 6 + 60 * k, 0], "arm_l": [6 + 75 * k, 8 + 60 * k, 0]}
def shaft(m, O, u, out, w, y0, y1, r=.36):
    """a square column whose silk wrap is part of the wall: each side is cut in slanted strips, pearl and rose by turns, that go on round the corner."""
    side = ((out, w), (w, mul(out, -1)), (mul(out, -1), mul(w, -1)), (mul(w, -1), out)); pitch = 3.4; P = lambda n, v, x, y: add(add(add(O, n, r), v, x * r), u, min(y1, max(y0, y)))
    for i, (n, v) in enumerate(side):
        for j in range(-1, 4):
            for a, b, c in ((0, 1.9, 0xFFDCDCEA), (1.9, 3.4, 0xFFF0B6C6)):
                lo, hi = pitch * j + a + .85 * i, pitch * j + b + .85 * i
                if hi + .85 > y0 + .02 and lo < y1 - .02: m.face([P(n, v, -1, lo), P(n, v, 1, lo + .85), P(n, v, 1, hi + .85), P(n, v, -1, hi)], c, n)
def crown(m, O, u, out, w, t, s=1.):
    """the capital: a pearl collar and her crown, a gold band with four leaning spikes round a rose jewel."""
    A = lambda x, y, z: add(add(add(O, out, x * s), u, y * s), w, z * s); [m.face([A(x * r - z * r * d, y, z * r + x * r * d) for d, y in ((-1, lo), (1, lo), (1, hi), (-1, hi))], c, add(mul(out, x), w, z)) for lo, hi, r, c in ((0, .22, .5, WHITE), (.22, .66, .62, GOLD)) for x, z in ((1, 0), (0, 1), (-1, 0), (0, -1))]
    for x, z in ((1, 1), (1, -1), (-1, -1), (-1, 1)): leaf(m, A(.5 * x, .6, .5 * z), A(.72 * x, 1.75, .72 * z), mul(norm(add(mul(out, -z), w, x)), .26 * s), norm(add(mul(out, x), w, z)), (GOLD, OLD), .12 * s, .25)
    leaf(m, A(0, .6, 0), A(0, 2.1, 0), mul(norm(add(out, w)), .34 * s), norm(add(out, w, -1)), (PINK, ROSE), .34 * s, .4, False)
def effect(m, t):
    end = clamp((t - 78) / 22); top = lambda k: H * ease((t - 4 - k * 1.3) / 13); UP = (0, 1, 0)
    for k in range(N):
        a = tau * (k + .5) / N; h = top(k); foot = polar((0, 0, 0), a, R); out = (cos(a), 0, sin(a)); w = (-sin(a), 0, cos(a)); q = clamp((t - 79 - .8 * (k % 3)) / 13); gone = clamp((t - 91 - (k % 3)) / 7); s = 1 - fall(gone)
        if h < .1 or s < .04: continue
        m.box(add(foot, (0, .16, 0)), mul(out, .66 * s), (0, .16, 0), mul(w, .66 * s), GOLD); O = add(foot, (0, h - H, 0))
        if q <= 0: shaft(m, O, UP, out, w, max(0, H - h), H); crown(m, add(O, (0, H, 0)), UP, out, w, t)
        else:                                                   # it breaks: the upper part tips outwards, faster and faster, and lies on the ground; then both parts go up in petals from the broken end
            g = q * q; th = 1.55 * g; u = (out[0] * sin(th), cos(th), out[2] * sin(th)); o2 = (out[0] * cos(th), -sin(th), out[2] * cos(th)); B = add(add(foot, out, .9 * g), (0, HB * (1 - g) + .36 * g, 0))
            HB * s > .4 and shaft(m, foot, UP, out, w, 0, HB * s); shaft(m, add(B, u, -HB), u, o2, w, HB + (H - HB) * (1 - s), H); crown(m, add(B, u, H - HB), u, o2, w, t, s)
        # the curtain to the next column: it hangs, swings with its own beat, and at the end lets go on one side and flies up: only the cloth flies
        b = a + tau / N; o = ease((t - 16 - k) / 12); h2 = min(h, top((k + 1) % N)); s2 = 1 - fall((end - .5) / .5)
        if o > .05 and s2 > .03:
            go = ease(end * 1.3); P, W = [], []; seg = 4
            for j in range(seg + 1): x = j / seg; P.append(polar((0, 0, 0), a + (b - a) * x * o * (1 - .35 * go), R + .25 * sin(t * .09 + k + x * 5) + go * (1 + 2 * x), h2 - 1.0 - (1.25 * sin(pi * x) * (1 - .5 * go) + .2 * sin(t * .11 + k * 1.7 + x * 5)) + go * (1.4 + 3.4 * x))); W.append((0, (.85 + .3 * sin(pi * x)) * s2, 0))
            hang = [add(p, w_, -1) for p, w_ in zip(P, W)]; panel(m, [add(p, w_) for p, w_ in zip(P, W)], hang, [sheer((SILVER, BLUSH)[k & 1], .72 * s2)]); end <= 0 and rim(m, hang, (ROSE, GOLD)[k & 1], .07)
    # the moon: a thick crescent that faces the court, pearl outside and grey seas along its inner edge; the full moon belongs to the ultimate
    up = ease((t - 8) / 22); r = 3.1 * up * (1 - fall(end * 1.1)); c = (-2.6, 4.4 + 5.6 * up, -9.0)
    if r > .08:
        n = norm(sub((0, 2, 0), c)); x = norm(cross((0, 1, 0), n)); y = cross(n, x); tilt = -.45 + .05 * sin(t * .06); at = lambda f, p, z: add(add(add(c, x, r * (f[0] * cos(tilt) - f[1] * sin(tilt)) * p[0]), y, r * (f[0] * sin(tilt) + f[1] * cos(tilt))), n, z * r); seg = 8; E = []
        for j in range(seg + 1): f = -1 + 2 * j / seg; g = 2.05 * f; O_, I = (-cos(g), sin(g)), (-cos(g) * (1 - .55 * max(0, cos(pi / 2 * f)) ** .8), sin(g) * (1 - .55 * max(0, cos(pi / 2 * f)) ** .8)); E.append((O_, mix(O_, I, .58), I))
        for j in range(seg):
            A, B = E[j], E[j + 1]; q = lambda p, z: at(p, (1, 1), z)
            for i, col in ((0, 0xFFF4E9F0), (1, (0xFFC9C6D8, 0xFFB4B2CC)[j % 3 == 1])): m.face([q(A[i], .16), q(B[i], .16), q(B[i + 1], .16), q(A[i + 1], .16)], col, n, i == 1); m.face([q(A[i], -.16), q(B[i], -.16), q(B[i + 1], -.16), q(A[i + 1], -.16)], SHADE, mul(n, -1))
            for i, sg in ((0, 1), (2, -1)): e = sub(q(B[i], 0), q(A[i], 0)); nn = cross(n, e); nn = nn if dot(nn, sub(add(q(A[i], 0), q(B[i], 0)), add(q(A[2 - i], 0), q(B[2 - i], 0)))) >= 0 else mul(nn, -1); dot(nn, nn) > 1e-6 and m.face([q(A[i], .16), q(B[i], .16), q(B[i], -.16), q(A[i], -.16)], (BLUSH, 0, SILVER)[i], nn)
        m.glow(at((-.75, 0), (1, 1), .2), r * .55, 0xFFD8DCFF, .3 * (1 - end))
    # three great roses in the court, and petals on the wind; at the end more petals rise from the broken columns
    for k in range(3): bloom(m, polar((0, .05, 0), tau * (2 * k + 1.0) / N, R - 3.4), 2.1 * ease((t - 12 - 2 * k) / 10) * (1 - fall(end)), .6 + .08 * sin(t * .1 + k), k, (ROSE, WINE), 5)
    for k in range(2 if t < 84 else 0): q = (t * (.012 + .006 * rnd(k)) + rnd(k, 2)) % 1; a = tau * rnd(k, 1) + t * .012 + q * 2; petal(m, polar((0, 0, 0), a, 2.2 + 8 * rnd(k, 3) + 3 * end, 7.5 * (1 - q) + .1), .6 * ease((t - 10) / 10) * (1 - fall(end)) * min(1, q * 8, (1 - q) * 8), t * .09 + k, t * .07 * (1 + rnd(k)) + k, (PINK, BLUSH, ROSE)[k % 3], False)
    for k in range(6): q = clamp((t - 86 - .3 * k) / 11); 0 < q < 1 and petal(m, polar(polar((0, 0, 0), tau * (k % N + .5) / N, R + .8), k * 2.4 + 2 * q, .3 + 1.2 * q, .9 + 3 * q), .5 * min(1, 5 * q, 3 * (1 - q)), t * .15 + k, t * .1 + k, (PINK, BLUSH, ROSE)[k % 3], False)

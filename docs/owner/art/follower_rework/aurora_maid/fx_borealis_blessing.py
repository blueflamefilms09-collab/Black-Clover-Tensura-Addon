"""Aurora Borealis Blessing: her lantern becomes the lamp of the sky, and a fold of the aurora comes down to everyone it heals (10 blocks)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from aurora_fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW, PITCH = 52, (9, 28, 45), 22, (0, 3.5, 0), -28, 14
ALLIES = (V(-5.2, 0, 3.4), V(5.6, 0, 1.2), V(1.2, 0, -5.5)); DUMMIES = tuple((p, (196, 176, 150)) for p in ALLIES)
SENT = lambda t: t >= 2                                                     # from here the lantern is no longer in her hand

def pose(t): k = ease(t / 8) * (1 - ease((t - 42) / 10)); return {"arm_r": [34 + 116 * k, 38 - 20 * k, 0]}

def lantern(m, C, s, t, left, gone):
    """her own lantern, large: six gold posts round clear glass, gold foot and collar, a faceted dome, the three white hoops and the hanging ring. gone = how far it has come apart."""
    o = lambda k, r: V(cos(t * .03 + tau * k / 6), 0, sin(t * .03 + tau * k / 6)) * r * s; y = lambda h: V(0, h * s, 0); f = 1 + 1.3 * gone; g = left * (1 - gone)
    m.ball(C, s * .34 * g + .01, 0xFFFFF0C0, 1, 1, 2, 8)
    for k in range(6):
        a, b = o(k, .62 * f), o(k + 1, .62 * f); n = a + b; m.bar(C + a + y(-.75), C + a + y(.62), .055 * s * left * (1 - .7 * gone) + .002, GOLD)
        if gone < .15: blend(m, [C + a + y(-.7), C + b + y(-.7), C + b + y(.6), C + a + y(.6)], (0x7096E8DC, 0x7096E8DC, 0x50F4FBFF, 0x50F4FBFF), n)
        up = y(.62 + .9 * gone); a, b, c, d = o(k, .82 * left), o(k + 1, .82 * left), o(k + 1, .3 * left), o(k, .3 * left); m.face((C + a + up, C + b + up, C + c + up + y(.42 * left), C + d + up + y(.42 * left)), GOLD if k % 2 else 0xFFC99A48, n + V(0, 2, 0) * s)
        a, b = o(k, .74 * left), o(k + 1, .74 * left); m.face((C + a + y(-.9 - gone), C + b + y(-.9 - gone), C + b + y(-.7 - gone), C + a + y(-.7 - gone)), GOLD, n)
    for k in range(2): m.ring(C + y(-.35 + .55 * k), (sin(t * .1 + k), 6, cos(t * .1 + k)), .78 * s * f, .03 * s * left, LACE, 6)
    m.ring(C + y(1.33 + 1.2 * gone), (cos(t * .03), 0, sin(t * .03)), .26 * s * left, .055 * s * left, GOLD, 6)

def effect(m, t):
    rise, spread, gone = ease(t / 12), ease((t - 8) / 14), ease((t - 38) / 14); left = min(1, max(0, (DURATION - t) / 8)); C = V(-.55 * (1 - rise), 1.9 + 3.3 * rise + .12 * sin(t * .15), .5 * (1 - rise))
    if left > 0: lantern(m, C, .28 + 1.0 * rise, t, left, gone)
    # the aurora: three folded curtains, each with its own drift. Folds differ in width, depth and height; the colours run into each other (aqua hem, teal, violet, pink that thins out). The hem sinks where an ally stands.
    if spread > 0 and left > 0:
        for b in range(3):
            n, E = 9, ([], [], [], [], [])
            for i in range(n + 1):
                u = i / n; a = tau * b / 3 + 1.08 + (.25 + 1.45 * spread) * (u + .035 * sin(i * 2.7 + b)) + t * (.006, -.005, .008)[b]; deep = (.95, .35, .7)[(i * 2 + b) % 3] * (1 if i % 2 else -1)
                r = .9 + spread * (6.4 + .9 * b + deep * (1 + .3 * sin(t * .2 + i))); o = V(cos(a), 0, sin(a)); near = min(np.linalg.norm(o * r - p) for p in ALLIES); fall = 2.3 * spread * max(0, 1 - near / 3.4) ** .8
                y = 5.2 - .5 * spread + .7 * b * spread + .5 * sin(i * .8 + b - t * .17) - fall; k = (.3 + .7 * spread) * left; end = .3 + .7 * sin(pi * u) ** .7; h1 = 1.0 + .45 * sin(i * 1.7 + b + t * .19) + .55 * fall; h2 = h1 + 1.1 * end + .35 * sin(i * 2.6 + t * .11); h3 = h2 + (1.5 + .8 * sin(i * 2.1 + 2 * b + t * .13)) * end
                for e, q in zip(E, (-.07, 0, h1, h2, h3)): e.append(o * (r + .14 * q * k) + V(0, y + q * k, 0))
            def move(i, j):                                             # torn cloth: every piece takes its own way, at its own time
                s = b * 97 + i * 31 + j * 53; g = min(1, max(0, gone * 1.9 - .9 * ((s * 7) % 17) / 17)); return g, V(sin(s * 1.3) * 1.5, sin(s * 2.1) * 1.7 - .5, cos(s * 1.7) * 1.5) * g
            band = ((0xFFB8FFF0, 0xFF4FD2BE), (0xFF45C8B6, 0xE89C86EC), (0xE89C86EC, 0x30F2A2DC))
            for j in range(3):
                for i in range(n):
                    p = [E[j + 1][i], E[j + 1][i + 1], E[j + 2][i + 1], E[j + 2][i]]; nn = unit(np.cross(p[1] - p[0], p[3] - p[0])); g, d = move(i, j); c = sum(p) / 4; a = g * 2.5 * sin(i + j * 2); turn = lambda v: V(v[0] * cos(a) - v[1] * sin(a), v[0] * sin(a) + v[1] * cos(a), v[2])
                    if g > 0: p = [c + d + turn(q - c) * (1 - .72 * g) * left for q in p]; nn = turn(nn)
                    dark = tint(band[j][0], 0xFF14605E if j < 1 else 0xFF6A58B8, .28) if i % 2 else band[j][0]
                    for f in (1, -1): blend(m, p, (dark, dark, band[j][1], band[j][1]), nn * f)
            if gone <= 0: sheet(m, E[0], E[1], .06, lambda i: HOT, False, (False, False))
    # who is healed: from the lamp one thin thread of light winds down to each ally and ends in an open lily at its feet
    z = ease((t - 13) / 8) * (1 - gone)
    if z > .04:
        for k, p in enumerate(ALLIES):
            n = 5; side = unit(V(-p[2], 0, p[0])); g = p + V(0, .12, 0); way = unit(p) * .55
            pts = [C + V(0, -1.1, 0) + (g + way - C + V(0, 1.1, 0)) * (u * z) + side * sin(u * 5 + t * .15 + k) * .5 * u * (1 - u) * 2 + V(0, 1.7 * u * (1 - u), 0) for u in (i / n for i in range(n + 1))]; strip(m, pts, side, .085, .03, lambda i, k=k: (AQUA, PINK, VIOLET)[(i + k) % 3], False)
            lily(m, g - way * .0, V(0, 1, 0), 1.25 * z, .85, 5, k + t * .02, caps=False, heart=False)
        for i in range(5): a = tau * i / 5 + .35; lily(m, V(cos(a) * 10, .05, sin(a) * 10), V(0, 1, 0), 1.1 * z, .5 + .2 * sin(t * .1 + i), 4, i, caps=False, heart=False)      # the edge of the ten blocks: her lilies
        for i in range(2): q = (t * .05 + i * .5) % 1; q < .95 and m.gem(ALLIES[i] + V(.5, 3.4 - 3.1 * q, -.4), (0, 1, 0), .13 * z, .55 * z, (AQUA, PINK)[i], i, lit=False)      # drops of the draught
    m.glow(C, 1.5 * rise * (1 - gone) + .2, 0xFFFFD890, .8 * rise * (1 - gone))

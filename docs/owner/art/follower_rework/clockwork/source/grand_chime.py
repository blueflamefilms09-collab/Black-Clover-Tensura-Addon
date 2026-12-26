"""Grand Chime (ultimate): a belfry rises astride it, a bell closes from ten staves and tolls three times (gather, toll, break)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 58, (10, 27, 47), 15, (0, 3.6, 0), -30
TOLL, BREAK, TOP = (16, 23, 30), 41, 6.3
SHAPE = ((0, .62), (-.45, 1.0), (-1.35, 1.18), (-2.0, 1.62), (-2.22, 1.88), (-2.34, 1.96))        # (below the crown, radius): a bell's line; the last thin band is the lip
def pose(t): k = ease(t / 10); d = max([0] + [1 - (t - x) / 5 for x in TOLL if 0 <= t - x < 5]); return {"arm_r": [30 + 120 * k - 25 * d, 16, 0]}

def effect(m, t):
    gone = clamp((t - BREAK) / 14); ring = [t - x for x in TOLL if t >= x]; hit = max([0] + [1 - q / 6 for q in ring if q < 6]); sway = .16 * sin((t - TOLL[0]) * tau / 14) * clamp(1 - (t - 38) / 6) if t > TOLL[0] else 0; O = (0, 0, 0)
    tilt = lambda x, y, z: V(x * cos(sway) - y * sin(sway), TOP + x * sin(sway) + y * cos(sway), z); S = 10
    for k in range(S):                                         # ten staves fly in from all round and close; at the end each tips over its own way and falls to the ground
        j = ease((t - k * .55) / 8); a0, a1 = tau * k / S, tau * (k + 1) / S; am = (a0 + a1) / 2; o = V(sin(am), 0, cos(am)); side = V(cos(am), 0, -sin(am)); w = .8 + .35 * sin(k * 2.3); s = j * (1 - .25 * gone)
        if j <= .02 or gone >= 1: continue
        mid = tilt(0, -1.2, 0) + o * 1.25; T = spin(side + o * .5 * sin(k * 1.7), 2.6 * gone * w); go = o * (3.2 * (1 - j) + 3.4 * gone * w) + V(0, 1.6 * (1 - j) + 1.0 * gone - 15 * gone * gone * w, 0); go[1] = max(go[1], .35 - mid[1])
        pt = lambda a, i: (tilt(sin(a) * SHAPE[i][1], SHAPE[i][0], cos(a) * SHAPE[i][1]) - mid) * s @ T + mid + go
        for i in range(5):
            (y, r), (y2, r2) = SHAPE[i], SHAPE[i + 1]; n = V(sin(am) * (y - y2), r2 - r, cos(am) * (y - y2)) @ T; q = [pt(a0, i), pt(a1, i), pt(a1, i + 1), pt(a0, i + 1)]; body = (BRASS, TAN)[k % 2]; hot = i == 4 and hit > .3
            m.face(q, HOT if hot else (GOLD, body, TAN if k % 2 else BRONZE, body, GOLD)[i], n, lit=not hot); i > 1 and m.face(q[::-1], UMBER if i < 4 else INK, -n)
    keep, up = 1 - rise(gone * 1.6), ease(t / 9)
    # the belfry: two iron-shod bronze posts from the ground, a beam on them that carries the bell, and the golem's own pointed roof on top. It folds outwards at the end
    if gone < 1:
        for s in (-1, 1):
            a = 1.5 * rise(gone * 1.25); d, x = V(s * sin(a), cos(a), 0), V(cos(a), -s * sin(a), 0); f = V(s * 2.75, 0, 0); h = 6.95 * up; z = V(0, 0, .24)
            block(m, f + d * .3, x * .42, d * .3, z * 1.75, INK); block(m, f + d * (.6 + h * .27), x * .24, d * h * .27, z, BRONZE); block(m, f + d * h * .79, x * .24, d * h * .21, z, TAN); block(m, f + d * h * .57, x * .30, d * .12, z * 1.25, COPPER)
        if up > .6 and gone < .75:
            k = (up - .6) / .4; y = TOP + .62 - 9 * gone * gone; g = 1 - gone
            block(m, (0, y, 0), (3.1 * k * g, 0, 0), (0, .17, 0), (0, 0, .24), IRON); [m.box((x * k * g, y, 0), (.16, 0, 0), (0, .25, 0), (0, 0, .32), CRIM) for x in (-2.0, 2.0)]
            b = V(0, y + .2, 0); e = [b + V(x * 3.3 * k * g, 0, z * .95 * g) for x, z in ((-1, 1), (1, 1), (1, -1), (-1, -1))]; r = b + V(0, 1.7 * k, 0)
            for i in range(4):
                p, q = e[i], e[(i + 1) % 4]; c = (p + q) / 2 - b; p2, q2 = p * .5 + r * .5, q * .5 + r * .5; n = V(c[0] / (c @ c), 1 / (1.7 * k), c[2] / (c @ c)); m.face([p, q, q2, p2], BRONZE, n); m.face([p2, q2, r, r], TAN, n)
            m.gem(r + V(0, .1, 0), (0, 1, 0), .16, .9 * k, GOLD)
            if gone <= .1: m.bar(tilt(0, -.05, 0), (0, y - .1, 0), .16, GOLD)
    if keep > .04 and t > 5:                                   # the clapper: its head is the amber lamp
        cl = -2.6 * sway; b = tilt(sin(cl) * 2.45, -cos(cl) * 2.45, 0) - V(0, 12 * gone * gone, 0); gone < .1 and m.bar(tilt(0, -.4, 0), b, .07, BRONZE)
        if b[1] > .3: m.gem(b, (0, 1, 0), .32 * keep, .8 * keep, AMBER, t * .1, lit=False); m.glow(b, (.8 + .5 * hit) * keep, 0xFFFFA030, .5 + .3 * hit)
    # each toll drops one lying gear from the bell's mouth; it runs out to ten blocks, low enough to jump, and only the outer edge of its teeth is lit
    for i, q in enumerate(ring):
        p = q / 14
        if p < 1: r, y, th = 1.7 + 7.9 * (1 - (1 - p) ** 1.7), .3 + 3.4 * (1 - p) ** 5, 1 - .75 * p ** 3; gear(m, (0, y, 0), r, .17 * th, 16, (.02, -.02, .02)[i] * t, (BRASS, TAN), GOLD, None, 1 - .42 * th / r, .42 * th, AMBER)
    if t > TOLL[0]:                                            # its two stacks blow off with every toll
        for x in (-.6, .6): steam(m, (x, 2.0, -.42), min(ring) if ring else 0, 2, .3, .16, 7)
    if t > BREAK: bits(m, (0, 4.6, 0), t - BREAK, 8, .34, (GOLD, INK, CREAM), .12, .12)

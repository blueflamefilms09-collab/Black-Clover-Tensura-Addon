"""Grand Chime (ultimate): the tower's bell is built over its head from ten staves and struck three times (gather, toll, break)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 58, (9, 27, 47), 14, (0, 2.9, 0), -30
TOLL, BREAK, TOP = (16, 23, 30), 41, 6.3
SHAPE = ((0, .62), (-.45, 1.0), (-1.35, 1.18), (-2.0, 1.62), (-2.3, 1.95))                      # (below the crown, radius): a bell's line
def pose(t): k = ease(t / 10); d = max([0] + [1 - (t - x) / 5 for x in TOLL if 0 <= t - x < 5]); return {"arm_r": [30 + 135 * k - 25 * d, 14, 0], "arm_l": [44 + 20 * k, 22, 0]}

def effect(m, t):
    gone = clamp((t - BREAK) / 14); ring = [t - x for x in TOLL if t >= x]; hit = max([0] + [1 - q / 6 for q in ring if q < 6]); sway = .16 * sin((t - TOLL[0]) * tau / 14) * clamp(1 - (t - 38) / 6) if t > TOLL[0] else 0
    tilt = lambda x, y, z: (x * cos(sway) - y * sin(sway), TOP + x * sin(sway) + y * cos(sway), z); S = 10
    for k in range(S):                                         # ten staves fly in from all round and close; at the end each falls outward as one piece
        j = ease((t - k * .55) / 8); a0, a1 = tau * k / S, tau * (k + 1) / S; am = (a0 + a1) / 2; out = 3.2 * (1 - j) + 5.0 * gone * (.8 + .3 * sin(k * 2.3)); dy = 1.6 * (1 - j) + 1.2 * gone - 6.4 * gone * gone; s = j * (1 - .45 * gone); roll = 1.5 * gone
        if j <= .02 or gone >= 1: continue
        def pt(a, i, o=0.):
            y, r = SHAPE[i]; y, r = (y + 1.2) * cos(roll) - (r - 1.2) * sin(roll) - 1.2, (y + 1.2) * sin(roll) + (r - 1.2) * cos(roll) + 1.2; r = r * s + o
            return tilt(sin(a) * r + sin(am) * out, y * s + dy, cos(a) * r + cos(am) * out)
        for i in range(4):
            y, r = SHAPE[i]; y2, r2 = SHAPE[i + 1]; n = (sin(am) * (y - y2), (r2 - r), cos(am) * (y - y2)); q = [pt(a0, i), pt(a1, i), pt(a1, i + 1), pt(a0, i + 1)]; col = (GOLD, BRASS if k & 1 else 0xFFBE8740, BRASS if k & 1 else 0xFFBE8740, GOLD)[i]
            m.face(q, HOT if i == 3 and hit > .3 else col, n, lit=not (i == 3 and hit > .3)); i in (1, 2, 3) and m.face(q[::-1], EMBER if hit > .3 else INK, [-v for v in n], lit=hit <= .3)
    keep = ease(t / 8) * (1 - rise(gone * 1.8))
    if keep > .04:
        # yoke and crown: an iron beam with crimson-bound ends, which does not swing with the bell
        m.box((0, TOP + .42, 0), (1.55 * keep, 0, 0), (0, .16, 0), (0, 0, .2), INK); [m.box((x * keep, TOP + .42, 0), (.16, 0, 0), (0, .24, 0), (0, 0, .28), CRIM) for x in (-1.45, 1.45)]; m.bar(tilt(0, -.05, 0), (0, TOP + .3, 0), .2 * keep, GOLD)
        # the clapper: swings against the bell, and its head is the hot heart
        cl = -2.6 * sway + .5 * sin(t * .3) * clamp(1 - (t - 8) / 8); b = tilt(sin(cl) * 2.45, -cos(cl) * 2.45, 0); m.bar(tilt(0, -.4, 0), b, .07, BRONZE); m.gem(b, (0, 1, 0), .34 * keep, .9 * keep, HOT, t * .1, lit=False); m.glow(b, (.9 + .9 * hit) * keep, 0xFFFFA030, .6 + .4 * hit)
    if BREAK > t > 11: m.ring(tilt(0, -1.30, 0), (-sin(sway), cos(sway), 0), 1.24, .10, GOLD, 10)      # the band that holds the staves together
    # each toll is one thick toothed hoop: it drops from the bell's mouth to the ground and runs out to ten blocks, low enough to jump
    for i, q in enumerate(ring):
        p = q / 14
        if p >= 1: continue
        r, y, th = 1.7 + 8.3 * (1 - (1 - p) ** 1.7), .28 + 3.4 * (1 - p) ** 5, .20 * (1 - p * p) ** .5; turn = (.03, -.03, .03)[i] * t; col = (GOLD, BRASS, GOLD)[i]
        m.ring((0, y, 0), (0, 1, 0), r, th, col, 24)
        for k in range(12): a = turn + tau * k / 12; b = 1.9 if k % 3 == 0 else 1.15; m.box(polar((0, 0, 0), a, r, y + th * .9), (cos(a) * th * 1.5, 0, -sin(a) * th * 1.5), (0, th * b, 0), (sin(a) * th * .8, 0, cos(a) * th * .8), HOT if k % 3 == 0 else AMBER, lit=False)
    if t > BREAK: bits(m, (0, 4.6, 0), t - BREAK, 12, .34, (GOLD, INK, CREAM), .12, .12)

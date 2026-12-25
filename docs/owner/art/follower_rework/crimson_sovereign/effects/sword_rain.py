"""Sword Rain (ultimate): his crown opens in the sky, its prongs fall in three beats, then the crown itself comes down"""
from regalia import *
DURATION, MOMENTS, SIZE, CENTER, YAW, LIMIT = 90, (20, 43, 73), 30, (0, 5.4, -1), -34, 300; STAND = (0, 0, -13)           # drawn round its own centre; he casts it from outside, up to 20 blocks away
CLOSE = (43, 18, (0, 6.6, 0)); TOP, R, CR, N = 9.6, 12., 5., 12
def pose(t): k = out3(t / 12) * (1 - out3((t - 66) / 12)); return {"arm_r": [18, 4, 0], "arm_l": [-6 + 160 * k, 6 + 10 * k, 0]}
ANG = (0, .38, -.38, .74, -.74, 1.25, -1.25, 1.72, -1.72, 2.25, -2.25, 2.85)                                          # his five gold prongs in front, the tall one in the middle; seven steel blades close the crown behind
TALL = (5.0, 4.0, 4.0, 3.2, 3.2) + (3.4,) * 7

def prong(m, a, d, side, h, gold, w=.52, u=0.):
    """one prong, base at a, point towards d. No hilt: it is a piece of the crown. u > 0 = the part below u is gone (sunk)"""
    d = unit(d); s = unit(side); q = a + d * h * .62; c = GOLD if gold else STEEL; prism(m, a, q, w, w * .84, s, w * .5, c, None if gold else PALE, cap=c); prism(m, q, a + d * h, w * .84, 0, s, w * .5, c if gold else PALE, None if gold else PALE)
    if not gold: inlay(m, a + d * h * .06, q, s, w * .84, w * .5, -w * .22, w * .22, VEIN)

def effect(m, t):
    g = out3(t / 14); front = pi / 2 - .5 + .012 * (t - 20); drop = in2((t - 60) / 8); end = clamp((t - 68) / 20); y = TOP - (TOP - .75) * drop; r = CR * g
    # the band, with a dark red lining that is lower than the gold. It lands on the field and breaks into its twelve plates
    if end <= 0:
        band(m, (0, y, 0), r, .75 * g, .22, GOLD, 12)
        if t < 60: band(m, (0, y + .1, 0), r * .9, .5 * g, .1, DARK, 9)
    else:
        for k in range(12):
            u = clamp(end * 1.5 - (k * 5 % 12) * .035); a = tau * (k + .5) / 12; o = V(cos(a), 0, sin(a)); tip = min(1.45, 2.2 * u); up = V(0, cos(tip), 0) + o * sin(tip)
            if u < 1: m.box(o * (CR + 1.0 * u) + (0, .75 * cos(tip) + .15 - 1.4 * in2((u - .55) / .45), 0), V(-sin(a), 0, cos(a)) * 1.25, up * .75, np.cross(V(-sin(a), 0, cos(a)), up) * .22, GOLD)
    # the big ruby in front, held by the band; the halo sits on it and nowhere else
    o = V(cos(front), 0, sin(front)); jump = V(o * 2.2 * end + (0, 5 * end * (1 - 1.35 * end), 0)); p = o * (r + .3) + (0, y, 0) + jump
    if end < .8: shard(m, p, V(o * sin(4 * end)) + (0, 1, 0), 2.1 * g, VEIN, front, False)
    if t > 6 and end < .3: m.glow(p + o * .4, 1.1 * g, 0xFFE8303C, .7)
    # the prongs stand in the band. In three beats they lift out, turn over and go into the ground almost to the base
    for k in range(N):
        a = front + ANG[k]; gold = k < 5; h = TALL[k]; beat = k % 3; t0 = 27 + beat * 9 + (k // 3) * .9; grow = back((t - 5 - k * .5) / 8)
        if grow <= .02: continue
        a1 = a + .012 * (t0 - t) if t > t0 else a; rad = V(cos(a1), 0, sin(a1)); side = V(-sin(a1), 0, cos(a1)); seat = rad * r + (0, TOP + .35, 0); out = k % 2; rr = (6.6 + (k * 5 % 12) * .24) if out else (1.5 + (k * 5 % 12) * .2); hang = 6.8 if out else 3.0; a2 = front + ANG[k] + .012 * (t0 - t); land = V(cos(a2) * rr, 0, sin(a2) * rr)     # they fall inside or outside the band, never through it
        lean = V(.14 * sin(k * 2.2), -1, .14 * cos(k * 3.1))
        flip = out3((t - t0 + 7) / 7); f = in2((t - t0) / 9); u = clamp((t - 70 - (k % 4)) / 14)
        if t < t0:
            d = V(0, cos(flip * pi), 0) + rad * (.16 * cos(flip * pi) + sin(flip * pi)); prong(m, seat + rad * (hang - r) * flip + (0, 2.6 * flip, 0), d, side, h * grow, gold)
            if t > t0 - 9: shard(m, land + (0, .5, 0), (0, 1, 0), .8 * out3((t - t0 + 9) / 5), VEIN, k, False)          # a red thorn shows where it will fall
        elif f < 1:
            q0 = V(cos(a2), 0, sin(a2)) * hang + (0, TOP + .35, 0) + (0, 2.6, 0); q = q0 + (land + (0, 1.0, 0) - q0) * f; prong(m, q, lean, side, h, gold); m.bar(q + (0, .2, 0), q + (0, .3 + 2.4 * f, 0) + (q0 - land) * .06, .07, VEIN, False)
        elif u < 1:                                             # only the last block of it still stands out of the ground; at the end it splits along the middle and sinks
            up = unit(-lean); q = land + (0, -.05 - 1.6 * in2(u), 0); w = .52
            if u <= 0: prism(m, q, q + up * 1.15, w * .9, w, side, w * .5, GOLD if gold else STEEL, None if gold else PALE, cap=GOLD if gold else STEEL)
            else: [prism(m, q + side * x * .3, q + side * x * (.3 + .8 * u) + up * 1.1, w * .45, w * .5, side, w * .4, GOLD if gold else STEEL, cap=PALE) for x in (1, -1)]
            j = (t - t0 - 9) / 9
            if 0 <= j < 1:                                      # the blow: three slabs of paving are thrown up round it
                for i in range(3): b = i * tau / 3 + k; o2 = V(cos(b), 0, sin(b)); m.box(land + o2 * (.6 + .9 * j) + (0, 2.6 * j * (1 - j) + .05, 0), o2 * .32, V(-sin(b), .5 * j, cos(b)) * .28, (0, .09, 0), 0xFF5A5262)
    # the reach, 12 blocks: eight thorns that walk slowly round the edge
    for k in range(8):
        a = tau * k / 8 - t * .012; s = out3((t - k) / 10) * (1 - end)
        if s > .05: p = V(cos(a) * R, 0, sin(a) * R); prism(m, p, p + V(-cos(a) * .5, 1.5, -sin(a) * .5) * s, .3 * s, 0, V(-sin(a), 0, cos(a)), .2, BLOOD)
    drops(m, 5, lambda k: V(cos(k * 2.4 - t * .06) * 3.2, TOP - .8 - (t * .22 + k * 1.5) % 8, sin(k * 2.4 - t * .06) * 3.2) if 14 < t < 62 else None, .1)

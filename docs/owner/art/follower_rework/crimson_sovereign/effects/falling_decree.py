"""Falling Decree (ultimate): one sword as long as the lane stands up before him and falls on it like a verdict"""
from regalia import *
DURATION, MOMENTS, SIZE, CENTER, YAW, LIMIT = 74, (18, 38, 55), 32, (0, 8.6, 9.0), 48, 300
Z0, L, HALF, SPINE = 2.2, 20., 1.35, 0xFF4B4357                                    # pale edge and dark spine, as on the Sanguine Regalia. Lane: 22 blocks reach, 2.5 to each side
def pose(t):
    up = out3(t / 10); cut = in2((t - 24) / 9); rest = out3((t - 56) / 12); a = 18 + 147 * up - 113 * cut - 34 * rest; return {"arm_r": [a, 4 * (1 - up), 0], "arm_l": [a - 24 * (1 - up) - 6 - 18 * rest, 6 * (1 - up), 0]}

def effect(m, t):
    fall = in2((t - 24) / 9) * (pi / 2) if t > 24 else 0; hit = t - 33; end = clamp((t - 48) / 22); jolt = .5 * sin(min(pi, max(0, hit) * .9)) * .12 if hit > 0 else 0; ang = fall - jolt
    d = V(0, cos(ang), sin(ang)); s = V(1, 0, 0); f = np.cross(d, s); base = V(0, .55, Z0)
    # the blade is built from five lengths that slide in from both sides and close; at the end the same five come apart
    for k in range(5):
        c = out3((t - 2 - 3 * k) / 8); u = clamp(end * 1.6 - .12 * (4 - k))
        if c <= .02 or u >= 1: continue
        a, b = 3.4 + k * 3.32, 3.4 + (k + 1) * 3.32 - .05; w, w2 = HALF * (1 - .05 * k), HALF * (1 - .05 * (k + 1)) if k < 4 else 0
        off = s * (1 - c) * 5 * (-1) ** k + V((-1) ** k * 1.4 * u, 1.3 * u - 2.6 * u * u, .5 * (k - 2) * u); q = 1 - .75 * u; mid = base + d * (a + b) / 2 + off; e = d * (b - a) / 2 * q; r = u * (1.1 + .3 * k) * (-1) ** k; s2 = s * cos(r) + f * sin(r)
        prism(m, mid - e, mid + e, w * q, w2 * q, s2, .42 * q, PALE, SPINE); f2 = np.cross(d, s2)
        if k < 4: inlay(m, mid - e, mid + e, s2, w * q, .42 * q, -.24 * q, .24 * q, VEIN)                               # the vein, on both flats
        if k < 4 and c >= 1: [inlay(m, mid - d * n * q, mid + d * n * q, s2, w * q, .42 * q, *sorted((x * u0 * w * q, x * u1 * w * q)), DARK if x > 0 else VEIN) for x in ((1, -1)[k & 1],) for n, u0, u1 in ((1.15, .45, .57), (.16, .26 - .04 * k, .76))]     # the words of the decree, one to a length. Centred on their flat, so the sorting keeps them on top
    # hilt of the Sanguine Regalia, grown huge: swept gold horns, crown of points, ruby, wrapped grip into the ground
    g = back((t - 1) / 9) * (1 - in2(end * 1.4))
    if g > .03:
        o = base + d * 3.0
        for x in (1, -1): m.bar(o, o + s * x * 2.0 * g + d * .25, .26 * g, GOLD); prism(m, o + s * x * 1.85 * g + d * .15, o + s * x * 3.0 * g + d * 1.7 * g, .30 * g, 0, d - s * x, .2 * g, GOLD); prism(m, o + s * x * .62, o + s * x * .85 + d * 1.5 * g, .26 * g, 0, s, .5 * g, GOLD)
        m.gem(o + f * -.12, f, .62 * g, 1.7 * g, VEIN, pi / 4, lit=False); m.box(base + d * 1.5, d * 1.35 * g, s * .24, f * .24, LEATHER)
        for y in (.5, 1.5, 2.5): m.box(base + d * y, d * .11, s * .33 * g, f * .33 * g, GOLD)
    # the lane is named first: thorns along both edges point inwards. When the sword lands they are thrown out
    for k in range(12):
        x = 1 if k % 2 else -1; z = Z0 + 3.4 + (k // 2) * 3.0; sh = out3((t - 4 - k) / 7); fly = clamp(hit / 16)
        if sh <= .02 or fly >= 1: continue
        shard(m, V(x * (2.5 + 2.6 * fly), .3 * sh + 7 * fly * (1 - fly) * (.7 + .1 * (k % 4)), z), V(-x * (.5 - 2 * fly), 1, .6 * sin(k + fly * 5)), 1.15 * sh * (1 - .5 * fly), (BLOOD, VEIN)[k % 4 > 1], k)
    # the blow: two walls of broken steel run along the lane from hilt to tip, and one hoop leaves the point
    if hit > 0:
        for k in range(12):
            x = 1 if k % 2 else -1; z = Z0 + 4 + (k // 2) * 2.9; w = clamp((hit - (k // 2) * .8) / 14)
            if 0 < w < 1: h = 2.5 * out3(w * 3) * (1 - in2(w)); c = V(x * (1.75 + .5 * w), 0, z); prism(m, c, c + V(x * .9, 1.5, .5) * h * .6, .34, 0, V(0, 0, 1), .22, (STEEL, DARK)[(k // 2) % 2], PALE if (k // 2) % 2 == 0 else BLOOD)
        if hit < 14: m.ring((0, .3, Z0 + L - .6), (0, 1, 0), .6 + 2.4 * out3(hit / 10), .2 * (1 - hit / 14), VEIN, 16, lit=False)
    if t < 60: drops(m, 8, lambda k: base + d * (4 + (k * 2.3 + t * .16) % 15) + s * 1.9 * sin(t * .13 + k * 2) + f * 1.2 * cos(t * .13 + k * 2) if t > 12 else None, .13)
    if 10 < t < 52: m.glow(base + d * 3.0 - f * .6, 1.5 * g, 0xFFE8303C, .8); m.glow_line(base + d * 4, base + d * (L - 1), 1.2, 0xFFE8303C, .3 * out3((t - 14) / 8))

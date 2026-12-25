"""Falling Decree (ultimate): one sword as long as the lane stands up before him and falls on it like a verdict"""
from regalia import *
DURATION, MOMENTS, SIZE, CENTER, YAW, LIMIT = 74, (18, 38, 57), 32, (0, 9.4, 9.0), 48, 300
Z0, L, HALF, SPINE = 2.2, 20., 1.35, 0xFF4B4357                                    # pale edge and dark spine, as on the Sanguine Regalia. Lane: 22 blocks reach, 2.5 to each side
CLOSE = (57, 19, (0, 1.4, 11.5))
def pose(t):
    up = out3(t / 10); cut = in2((t - 24) / 9); rest = out3((t - 56) / 12); a = 18 + 147 * up - 113 * cut - 34 * rest; return {"arm_r": [a, 4 * (1 - up), 0], "arm_l": [a - 24 * (1 - up) - 6 - 18 * rest, 6 * (1 - up), 0]}

def effect(m, t):
    fall = in2((t - 24) / 9) * (pi / 2) if t > 24 else 0; hit = t - 33; end = clamp((t - 48) / 24); jolt = .5 * sin(min(pi, max(0, hit) * .9)) * .12 if hit > 0 else 0; ang = fall - jolt
    # it falls EDGE first, like a real cut: pale edge down, dark spine up, so in the lane it stands more than two blocks high
    d = V(0, cos(ang), sin(ang)); s = V(0, -sin(ang), cos(ang)); f = V(1, 0, 0); base = V(0, .55 + .5 * sin(ang), Z0)
    # five lengths slide in from both sides and close; at the end the same five come apart one after the other from the tip to the hilt, keep their full thickness, lean over a little and sink
    for k in range(5):
        c = out3((t - 2 - 3 * k) / 8); u = clamp(end * 1.7 - .09 * (4 - k))
        if c <= .02 or u >= 1: continue
        a, b = 3.4 + k * 3.32, 3.4 + (k + 1) * 3.32 - (.05 if u <= 0 else 0); w, w2 = HALF * (1 - .05 * k), HALF * (1 - .05 * (k + 1)) if k < 4 else 0; way = (-1) ** k; o3 = out3(u * 1.6)
        r = way * .5 * o3; s2 = s * cos(r) + f * sin(r); e = unit(d + f * way * .10 * o3); s2 = unit(s2 - e * (s2 @ e)); f2 = np.cross(e, s2)
        mid = base + d * ((a + b) / 2 + .42 * (k - .5) * o3) + f * (way * (1 - c) * 5 + way * .5 * o3) + V(0, .12 * o3 - 3.2 * in2((u - .4) / .6), 0); h = (b - a) / 2
        prism(m, mid - e * h, mid + e * h, w, w2, s2, .5, PALE, SPINE, cap=STEEL if u > 0 else None)
        if k < 4: inlay(m, mid - e * h * .96, mid + e * h * .96, s2, w, .5, -.13, .13, VEIN)
        else: inlay(m, mid - e * h * .96, mid - e * h * .2, s2, w * .6, .3, -.11, .11, VEIN)
    # the hilt of the Sanguine Regalia, grown huge: swept gold horns, crown of points, ruby, wrapped grip. It breaks last: the two horns fall apart, the grip drops back, the ruby goes with it
    g = back((t - 1) / 9); u = clamp(end * 1.7 - .42)
    if g > .03 and u < 1:
        down = V(0, -3.4 * in2((u - .3) / .7), 0); o3 = out3(u * 1.6); o = base + d * 3.0 + down
        for x in (1, -1):
            q = o + f * x * .9 * o3 + s * x * .35 * o3; s3 = unit(s * x + f * x * .5 * o3); m.bar(q + s3 * .02, q + s3 * 2.0 * g + d * .25, .26 * g, GOLD); prism(m, q + s3 * 1.85 * g + d * .15, q + s3 * 3.0 * g + d * 1.7 * g, .30 * g, 0, unit(d - s3), .2 * g, GOLD); prism(m, q + s3 * .62, q + s3 * .85 + d * 1.5 * g, .26 * g, 0, f, .3 * g, GOLD)
        m.gem(o + f * -.12, unit(d + f * .5 * o3), .62 * g, 1.7 * g, VEIN, pi / 4, lit=False); back_ = down - d * .9 * o3; tilt = unit(d + f * .3 * o3); m.box(base + d * 1.5 + back_, tilt * 1.35 * g, s * .24, f * .24, LEATHER)
        for y in (.5, 1.5, 2.5): m.box(base + d * 1.5 + tilt * (y - 1.5) + back_, tilt * .11, s * .33 * g, f * .33 * g, GOLD)
    # the lane is named first: thorns along both edges point inwards. When the sword lands they are thrown out
    for k in range(12):
        x = 1 if k % 2 else -1; z = Z0 + 3.4 + (k // 2) * 3.0; sh = out3((t - 4 - k) / 7); fly = clamp(hit / 16)
        if sh <= .02 or fly >= 1: continue
        shard(m, V(x * (2.5 + 2.6 * fly), .3 * sh + 7 * fly * (1 - fly) * (.7 + .1 * (k % 4)), z), V(-x * (.5 - 2 * fly), 1, .6 * sin(k + fly * 5)), 1.15 * sh * (1 - .5 * fly), (BLOOD, VEIN)[k % 4 > 1], k)
    # the blow: two walls of broken steel run along the lane from hilt to tip
    if hit > 0:
        for k in range(12):
            x = 1 if k % 2 else -1; z = Z0 + 4 + (k // 2) * 2.9; w = clamp((hit - (k // 2) * .8) / 14)
            if 0 < w < 1: h = 2.5 * out3(w * 3) * (1 - in2(w)); c = V(x * (1.5 + .75 * w), 0, z); prism(m, c, c + V(x * .9, 1.5, .5) * h * .6, .34, 0, V(0, 0, 1), .22, (STEEL, DARK)[(k // 2) % 2], PALE if (k // 2) % 2 == 0 else BLOOD)
    if t < 60: drops(m, 8, lambda k: base + d * (4 + (k * 2.3 + t * .16) % 15) + f * 1.9 * sin(t * .13 + k * 2) + s * 1.2 * cos(t * .13 + k * 2) if t > 12 else None, .13)
    if 10 < t < 52: m.glow(base + d * 3.0 - f * .5, 1.5 * g, 0xFFE8303C, .8); m.glow_line(base + d * 4, base + d * (L - 1), 1.2, 0xFFE8303C, .3 * out3((t - 14) / 8))

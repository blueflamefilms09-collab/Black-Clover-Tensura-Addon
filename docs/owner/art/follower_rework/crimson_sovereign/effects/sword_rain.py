"""Sword Rain (ultimate): his crown opens in the sky over the field, and its blades fall in three beats"""
from regalia import *
DURATION, MOMENTS, SIZE, CENTER, YAW, LIMIT = 90, (20, 43, 74), 30, (0, 5.4, -1), -34, 300; STAND = (0, 0, -13)           # drawn round its own centre; he casts it from outside, up to 20 blocks away
TOP, R = 10.5, 12.
def pose(t): k = out3(t / 12) * (1 - out3((t - 66) / 12)); return {"arm_r": [18, 4, 0], "arm_l": [-6 + 160 * k, 6 + 10 * k, 0]}

def effect(m, t):
    g = out3(t / 16); end = clamp((t - 70) / 18); spin = t * .035
    # the crown: a gold band with a dark one inside that turns the other way, ruby in front; it breaks into eight arcs
    c = V(0, TOP, 0); r = 5.2 * g
    if end <= 0: m.ring(c, (0, 1, 0), r, .32, GOLD, 16); a = -.6 + spin; m.gem(c + V(cos(a), 0, sin(a)) * (r + .3), (0, 1, 0), .55 * g, 1.7 * g, VEIN, a, lit=False)
    else:
        for k in range(8): a = tau * k / 8 + spin; p = V(cos(a) * (r + 2 * end), TOP - 8 * in2(end), sin(a) * (r + 2 * end)); end < .95 and m.box(p, V(-sin(a), .8 * end, cos(a)) * 1.5 * (1 - end), V(0, .3, 0) * (1 - end), V(cos(a), 0, sin(a)) * .24 * (1 - end), GOLD)
    if end < .6: q = 1 - end / .6; m.ring(c - (0, .7, 0), (.12 * sin(-spin * 2), 1, .12 * cos(-spin * 2)), r * .62, .17 * q, VEIN, 12, lit=False)
    # ten blades. They stand on the band like the prongs of his crown, turn over, wait, and fall in three beats
    for k in range(10):
        a = tau * k / 10 + spin; beat = (k * 3 % 10) // 4; t0 = 28 + beat * 11 + (k % 4) * 1.1; grow = back((t - 6 - k * .5) / 8); tall = 4.2
        if grow <= .02: continue
        flip = out3((t - t0 + 9) / 8) * pi; f = in2((t - t0) / 6); a1 = tau * k / 10 + t0 * .035; rr = 2.6 + (k * 7 % 10) * .88; land = V(cos(a1 + k) * rr, -.7, sin(a1 + k) * rr); u = clamp((t - t0 - 24 - k * .4) / 9)
        if t < t0:
            o = V(cos(a) * r, TOP, sin(a) * r); rad = V(cos(a), 0, sin(a)); d = V(0, cos(flip), 0) + rad * sin(flip) + rad * .22 * cos(flip); sword(m, o + unit(d) * tall * grow, -d, V(-sin(a), 0, cos(a)), tall * grow, hilt=flip > .4, vein=grow, pommel=False, wide=.07)
            if t > t0 - 9: shard(m, land + (0, .75, 0), (0, 1, 0), .8 * out3((t - t0 + 9) / 5), VEIN, k, False)          # a red thorn shows where it will fall
        elif f < 1: o = V(cos(a1) * r, TOP - tall, sin(a1) * r); tip = o + (land - o) * f; sword(m, tip, V(0, 1, 0) + (o - land) * .05, V(-sin(a1), 0, cos(a1)), tall, pommel=False, wide=.07); m.bar(tip + (0, tall, 0), tip + (0, tall + 2.2 * f, 0) + (o - land) * .1, .07, VEIN, False)
        elif u < 1:
            lean = V(.18 * sin(k * 2.2), 1, .18 * cos(k * 3.1))
            if u <= 0: sword(m, land, lean, V(cos(k), 0, sin(k)), tall, pommel=False, wide=.07)
            else: [shard(m, land + unit(lean) * tall * (.35 + .3 * j) + V(cos(k + j * 2) * u, -tall * (.3 + .3 * j) * in2(u), sin(k + j * 2) * u), V(cos(j + k + 4 * u), 1.2 - u, sin(j * 2 + k)), 1.7 * (1 - .6 * u), (STEEL, VEIN, GOLD)[j], k) for j in range(3)]
            h = (t - t0 - 6) / 7
            if 0 <= h < 1:                                      # the blow: three splinters of ground leap up round the blade
                for j in range(3): b = j * tau / 3 + k; shard(m, V(land[0], .1, land[2]) + V(cos(b) * 1.3 * h, 2.4 * h * (1 - h), sin(b) * 1.3 * h), V(cos(b), 1.4, sin(b)), .6 * (1 - .5 * h), (DARK, VEIN)[j & 1], k)
    # the reach, 12 blocks: eight thorns that walk slowly round the edge
    for k in range(8):
        a = tau * k / 8 - t * .012; s = out3((t - k) / 10) * (1 - end)
        if s > .05: shard(m, V(cos(a) * R, .35 * s, sin(a) * R), V(-cos(a) * .6, 1, -sin(a) * .6), 1.5 * s, BLOOD, k)
    drops(m, 5, lambda k: V(cos(k * 2.4 - t * .06) * 3.2, TOP - .8 - (t * .22 + k * 1.5) % 8, sin(k * 2.4 - t * .06) * 3.2) if 14 < t < 74 else None, .1)
    if t > 8 and end < .5: m.glow(c, 1.8 * g, 0xFFE8303C, .6 * (1 - 2 * end))

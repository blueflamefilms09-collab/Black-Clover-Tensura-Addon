"""War-Doll Seraph - Judgement Lance (strongest active of her unique): the halo opens as a gun ring at her weapon side, six wing feathers lock round the blue core"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from seraph import *
DURATION, MOMENTS = 44, (10, 22, 34)
VIEWS = ((-36, 14, 5.4, (-.5, 1.45, 1.5)), (-56, 14, 17, (0, 1.6, 8.0)), (-50, 12, 7, (0, 1.2, 13.8))); BACK = (-155, 22, 12, (0, 1.4, 6.5))
Y, REACH, HALF, SIDE = 1.5, 16., .7, -1.15                  # the skill: 16 long, 1.4 wide; SIDE = where the lance gathers, clear of her face and chest
def HIDE(t): return ("halo",) if 1 < t < 31 else ()          # the worn halo is the ring in front of her; it is back on her head in the break
def pose(t):
    """the halberd stands upright while the lance gathers and dips after it, level with its way (wrist = shaft angle off the arm), then stands up again"""
    k = ease(t / 8); aim = ease((t - 10) / 4) * (1 - ease((t - 26) / 9)); a = 26 + 40 * k; return {"arm_l": [40 * k, 10, 0], "arm_r": [a, 10 * k, -8 + 14 * aim], "wrist": a + 4 + 64 * aim}

def effect(m, t):
    lock, fire, end = ease(t / 10), ease((t - 12) / 14), ease((t - 30) / 13); x = SIDE * (1 - ease((t - 12) / 5))
    # 1 the halo leaves her head, stands at her weapon side as the ring the lance is fired through, turns against it, and flies home at the end
    home = ease((t - 23) / 7); up = lock * (1 - home); c = (SIDE * up, mix(2.17, Y, up), mix(-.45, .95, up)); hr = mix(.42, .72, up) + .3 * ease((t - 12) / 3) * (1 - clamp((t - 15) / 8))
    if 1 < t < 31:
        for k in range(8): blade(m, c, (0, 0, 1), tau * k / 8 - t * .16, hr, mix(.4, .5, up))
    # 2 the lance: a blue core, six separate feathers wound a little round it with dark gaps, two gold collars, a four-sided head with gold ridges. It leaves at tick 12
    z = 1.75 + fire * (REACH - 4.4); spin = t * .22; far = (1 - lock) * 1.3
    if end <= 0:
        P = V(x, Y, z); m.bar(P - (0, 0, 1.05), P + (0, 0, 1.0), .1 * lock, CORE, lit=False)
        for k in range(6): a = tau * k / 6 + spin; o = V(cos(a), sin(a), 0); s = V(-sin(a), cos(a), 0); feather(m, P - (0, 0, .95) + o * (.25 + far), V(0, 0, 1) + s * .16 + o * (.05 + .8 * (1 - lock)), o, 1.95 * lock, .2)
        for k, dz in enumerate((-.75, .3)): m.ring(P + (0, 0, dz), (0, 0, 1), .34 * lock, .035, GOLD, 6)
        tip, base = P + (0, 0, 2.55 * lock), P + (0, 0, 1.0 * lock); R = [base + V(cos(q), sin(q), 0) * .3 * lock for q in [spin * .5 + pi / 2 * k for k in range(4)]]
        for k in range(4):
            p, q = R[k], R[(k + 1) % 4]; m.face([p, q, tip, tip], (HOT, IVORY)[k & 1], (p + q) / 2 - base + V(0, 0, .05), lit=False); m.face([p, q, base - (0, 0, .32), base - (0, 0, .32)], SHADE, (p + q) / 2 - base - V(0, 0, .2)); m.bar(p, tip, .022, GOLD)
    elif end < 1:                                               # 5 it breaks where it hit: the core snaps with light in the cracks, the feathers open round it like a flower, the head splinters, then all of it falls
        P = V(0, Y - .9 * heavy(end), z + .9); q = 1 - .75 * end ** 3
        for k in range(4): b = P + V(.16 * sin(k * 2.2) * end, .16 * cos(k * 2.9) * end, (k - 1.5) * (.36 + .2 * end)); m.gem(b, (.5 * sin(k * 2.2) * end, .5 * cos(k * 1.7) * end, 1), .17 * q, .52 * q, CORE, k, lit=False); m.gem(b + V(0, 0, .26), (1, k - 1.5, .3), .06 * q, .5 * q, HOT, lit=False)
        for k in range(6): a = tau * k / 6 + spin; o = V(cos(a), sin(a), 0); feather(m, P - (0, 0, .55) + o * (.25 + .3 * end) - V(0, .7 * heavy(end) * (k % 3) / 2, 0), V(0, 0, 1 - .75 * end) + o * 1.3 * end, o - V(0, 0, end), 1.5 * q, .24)
        for k in range(8): a = k * tau / 8 + .3; d = V(cos(a), sin(a), .25 + .5 * (k & 1)); m.gem(P + (0, 0, .75) + d * (.2 + .75 * end), d + V(0, 0, .4), .13 * q, .62 * q, (HOT, IVORY, GOLD, PORC)[k & 3], k, lit=k % 4 == 3)
        for k in range(6): a = tau * k / 6 - spin; o = V(cos(a), sin(a), 0); m.box(P + o * (.45 + .45 * end) - (0, 0, .2 * (k & 1)), unit(np.cross(o, (0, 0, 1)) + o * end * .6) * .17 * q, o * .035, V(0, 0, .035), GOLD)
        m.glow(P, .7 * (1 - end), 0xFF9CD6FF, 1 - end)
    # 3 gates on the way: each opens when the point goes through, and shows how wide the lane is
    for k in range(3):
        g = 4.2 + k * 4.2; o = ease((z + 2.2 - g) / 2.2) * (1 - ease((t - 24 - 1.5 * k) / 6))
        if o > .03:
            m.ring((0, Y, g), (0, 0, 1), .95 * o, .055, (GOLD, PORC, GOLD)[k], 8)
            for q in range(3): a = tau * q / 3 + t * (.1, -.13, .16)[k]; m.gem((cos(a) * 1.12 * o, Y + sin(a) * 1.12 * o, g), (cos(a), sin(a), 0), .09, .5 * o, HOT, lit=False)
    # 4 short feather marks light up on both edges of the lane as the lance passes, and go out from her side on
    for k in range(9):
        g = 1.6 + k * 1.65; o = ease((z + 1.5 - g) / 1.6) * (1 - ease((t - 27 - k * .8) / 5))
        if t > 12 and o > .05:
            for s in (-1, 1): m.box((s * HALF, .05, g), unit(V(s * .28, 0, 1)) * .42 * o, V(.045, 0, -.013 * s), V(0, .03, 0), GOLD, lit=False)
    if t < 30: m.glow((x, Y, z + 1.2), .4 * lock, 0xFFFFD98A, lock)

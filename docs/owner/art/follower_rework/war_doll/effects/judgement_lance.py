"""War-Doll Seraph - Judgement Lance (strongest active of her unique): the halo opens as a gun ring, six wing feathers lock into one lance"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from seraph import *
DURATION, MOMENTS = 44, (10, 22, 34)
VIEWS = ((-38, 12, 5.0, (0, 1.5, 1.2)), (-56, 14, 17, (0, 1.6, 8.0)), (-50, 12, 8.5, (0, 1.4, 13.4))); BACK = (-155, 22, 12, (0, 1.4, 6.5))
Y, REACH, HALF = 1.45, 16., .7                               # the skill: 16 long, 1.4 wide
def pose(t): k = ease(t / 8); return {"arm_l": [88 * k, 4, 0], "arm_r": [42 + 40 * ease((t - 11) / 3), 0, -40 + 30 * k]}

def effect(m, t):
    lock, fire, end = ease(t / 10), ease((t - 12) / 14), ease((t - 30) / 13)
    # 1 the halo comes over her head and stands before her as a ring of eight blades; it turns against the lance
    hz, hr = mix(-.4, 1.25, lock), mix(.5, .92, lock) + .35 * ease((t - 12) / 3) * (1 - clamp((t - 15) / 8)); gone = ease((t - 24) / 9)
    for k in range(8 if gone < 1 else 0): blade(m, (0, mix(2.0, Y, lock), hz), (0, 0, 1), tau * k / 8 - t * .16, hr + gone * 1.1, .52 * (1 - gone))
    # 2 the lance: tail, six feathers as a barrel, gold collars, a white head. It leaves at tick 12
    z = 1.5 + fire * (REACH - 4.4); spin = t * .22
    if end < 1:
        for k in range(6):
            a = tau * k / 6 + spin; o = V(cos(a), sin(a), 0); far = (1 - lock) * 1.5 + end * (1.5 + .5 * (k & 1)); p = V(0, Y - 1.1 * heavy(end), z - .9 - end * .5 * k / 3) + o * (.17 + far)
            feather(m, p, V(0, 0, 1) + o * (.9 * (1 - lock) + 1.3 * end * (1 - 2 * (k & 1))), o, 2.0 * lock * (1 - .55 * end), .3)
        for k, dz in enumerate((-.7, .75)):
            if end < .5: m.ring((0, Y, z + dz), (0, 0, 1), (.32 + .06 * k) * lock + end, .05, GOLD, 8)
        head = V(0, Y, z + 1.9)
        if end <= 0: m.gem(head, (0, 0, 1), .27 * lock, 1.9 * lock, HOT, spin, lit=False); m.gem(V(0, Y, z - .95), (0, 0, -1), .13 * lock, .7 * lock, CORE, -spin, lit=False)
        else:                                                # 5 the head cracks like glaze: eight pieces, porcelain outside and light inside
            for k in range(8): a, h = k * 2.4, sin(k * 1.9); d = V(cos(a) * .8, h * .7, .5 + .4 * sin(k)); m.gem(head + d * end * 2.1 - V(0, 1.2 * heavy(end), 0), d + V(0, .3, 0), .24 * (1 - .8 * end), 1.05 * (1 - .6 * end), (HOT, PORC, GOLD, SKY)[k & 3], k, lit=bool(k & 1))
    # 3 gates on the way: each opens when the point goes through, and shows how wide the lane is
    for k in range(3):
        g = 4. + k * 4.3; o = ease((z + 2.2 - g) / 2.2) * (1 - ease((t - 27 - 2 * k) / 7))
        if o > .03:
            m.ring((0, Y, g), (0, 0, 1), .95 * o, .06, (GOLD, PORC, GOLD)[k], 10)
            for q in range(4): a = tau * q / 4 + t * (.1, -.13, .16)[k]; m.gem((cos(a) * 1.12 * o, Y + sin(a) * 1.12 * o, g), (cos(a), sin(a), 0), .09, .5 * o, HOT, lit=False)
    # 4 two rails along the edges of the lane
    if t > 12 and end < .8:
        for s in (-1, 1): m.bar((s * HALF, .06, 1.2 + end * 12), (s * HALF, .06, z + 1.5), .045 * (1 - end), BRASS)
    if t < 30: m.glow((0, Y, z + 1.4 * fire + .3), .55 * lock, 0xFFFFD98A, lock)

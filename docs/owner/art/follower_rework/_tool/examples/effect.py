"""Tool test effect: ember star (gather, burn, break)"""
from math import sin, cos, pi, tau
DURATION, MOMENTS, SIZE, CENTER, YAW = 40, (4, 20, 33), 5.2, (0, 2.0, 0), -28
ease = lambda x: 1 - (1 - min(1, max(0, x))) ** 3
HOT, GOLD, FIRE, DEEP = 0xFFFFF3C4, 0xFFFFC23C, 0xFFFF7A1E, 0xFFC22A14
C = (0, 3.0, .3)

def pose(t): k = ease(t / 6); return {"arm_r": [48 + 32 * k, 6, 0], "arm_l": [-6 + 40 * k, 12, 0]}

def shard(m, a, h, r, size, col, out=0.):
    d = (cos(a) * cos(h), sin(h), sin(a) * cos(h)); p = [C[i] + d[i] * r for i in range(3)]; m.gem(p, d, size * .28, size, col, a, lit=col != HOT)

def effect(m, t):
    grow, burst = ease(t / 10), ease((t - 27) / 11); r = .42 * grow * (1 - .55 * burst); beat = 1 + .06 * sin(t * .9)
    # heart: a lit ball, inside a turning shell of eight plates that opens at the end
    m.ball(C, r * beat, HOT, 1, 1, 3, 12)
    for k in range(8):
        a, h = tau * k / 4 + t * .11 + (k // 4) * pi / 4, .62 if k < 4 else -.62; shard(m, a, h, r * 1.25 + burst * .75, .42 * grow * (1 + .35 * burst), (GOLD, FIRE)[k & 1])
    # flames: tongues that lick outwards at their own beat, a pale one inside each dark one
    for k in range(10):
        a, h = k * 2.4 + t * .05, (k / 9 - .5) * 2.2; lick = (.5 + .5 * sin(t * .8 + k * 1.9)); s = (.35 + .3 * lick) * grow * (1 - burst)
        if s > .05: shard(m, a, h, r * 1.1 + s * .35, s, DEEP); shard(m, a, h, r * 1.05 + s * .3, s * .62, GOLD)
    # two thick rings on crossed axes; they widen and thin out when the star breaks
    for k in (0, 1):
        q = t * (.09, -.07)[k]; m.ring(C, (sin(q) * .8, 1, cos(q) * (.8, -.8)[k]), (.86 + .22 * k) * grow + burst * (.55 + .2 * k), .045 * (1 - .4 * burst), (GOLD, FIRE)[k], 16)
    # sparks: small cubes drawn in, then thrown out
    for k in range(12):
        a, h = k * 2.4 - t * .06, sin(k * 1.7); d = (1.7 - 1.0 * grow + (.25 * sin(t * .3 + k)) + burst * (.6 + .4 * sin(k * 5))); half = .035 * (1 - .3 * burst)
        m.cube((C[0] + cos(a) * cos(h) * d, C[1] + sin(h) * d, C[2] + sin(a) * cos(h) * d), half, HOT if k & 1 else GOLD, lit=False)
    m.glow(C, .8 * grow + burst * .5, 0xFFFF9A3C, (1 - .6 * burst) * grow)

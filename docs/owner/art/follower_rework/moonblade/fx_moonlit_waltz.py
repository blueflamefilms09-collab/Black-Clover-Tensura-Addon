"""Moonlit Waltz (nova round him): a moon lotus opens under his feet while both blades circle"""
from moon_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 40, (7, 17, 31), 9.6, (0, 1.35, 0), -30
R = 4.                                              # the row's radius: where the tips of the open flower are

def pose(t):
    k, e = ease(t / 8), ease((t - 24) / 8); spin = 720 * smooth((t - 6) / 20); return {"arm_r": [70 * k - 40 * e, 60 * k - 40 * e, 0], "arm_l": [-20 * k, 75 * k - 45 * e, 0], "leg_r": [28 * k * (1 - e), 0, 0], "leg_l": [-6, 4, 0], "at": ((0, .12 * sin(pi * clamp((t - 8) / 14)), 0), spin)}

def effect(m, t):
    bud, open_, brk = ease(t / 8), smooth((t - 8) / 7), ease((t - 24) / 16); turn = t * .02
    # 1 the flower: a bud no higher than his belt, then flat out to the edge of the hit area. Inner and outer petals turn against each other
    if brk < .97:
        for k in range(8): petal(m, (cos(tau * k / 8 + turn) * .75, .1, sin(tau * k / 8 + turn) * .75), tau * k / 8 + turn, 1.35 - 1.2 * open_, .75 * (1 - open_) + .22, bud * (1.15 + 1.85 * open_), .55 + 1.0 * open_, .06, INDIGO if k & 1 else VIOLET, SILVER, INDIGO, brk=brk, k0=k)
        for k in range(8): a = tau * (k + .5) / 8 - turn * 2; petal(m, (cos(a) * .7, .2, sin(a) * .7), a, 1.45 - .75 * open_, .5 * (1 - open_) + .45, bud * (.8 + .9 * open_), .4 + .45 * open_, .055, SILVER, 0xFFFFF0C8, VIOLET, segs=2, brk=brk, k0=k + 20)
    # 2 the two blades' paths: gold low and one way, violet high and the other way
    go = ease((t - 7) / 5); cut = ease((t - 23) / 9)
    if go and cut < .96:
        for s, y, r, col, hot in ((1, 1.0, 2.35, GOLD, WHITE), (-1, 1.75, 1.95, VIOLET, 0xFFF0E8FF)):
            a = s * t * .42 + (0 if s > 0 else 2); crescent(m, (0, y, 0), (1, .1 * s, 0), (0, .12, 1), r, .5, .1, a, a + s * 2.3 * go, col, hot, 9, brk=cut)
    # 3 loose petals ride up, round, and are pushed out with the foes
    for k in range(14):
        w = ease((t - 5 - k * .4) / 8); b = k * 2.4 + t * .13; out = 1.1 + 1.5 * rnd(k) * w + 2.6 * brk * (.5 + rnd(k + 4)); sz = .34 * w * (1 - smooth((t - 32) / 8))
        if sz > .03: m.gem((cos(b) * out, .5 + 1.9 * rnd(k + 8) * w - .5 * brk, sin(b) * out), (cos(b * 1.9), .7, sin(b * 1.3)), .08, sz, (SILVER, VIOLET, 0xFFFFE9A8)[k % 3], b)
    # 4 the full moon he dances for: small, over his head, turning
    g = ease((t - 4) / 7) * (1 - smooth((t - 30) / 9)); top = (0, 2.55 + .25 * g, 0)
    if g > .03: moon(m, top, .3 * g, (0, 1, 0), lit=WHITE, dark=0xFFE4DCFF, turn=t * .09); m.glow(top, .75 * g, 0xFFB49AFF, g)

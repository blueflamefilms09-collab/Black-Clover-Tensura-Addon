"""Eclipse Step (dash): he slips through the gap between moon and sun and leaves crossed crescents on the path"""
from moon_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 30, (6, 13, 20), 11.2, (0, 1.4, 4.9), -56
GO, LAND, REACH = 8, 12, 9.                         # ticks; REACH = the row's 9 blocks, along +z

def run(t): return REACH * smooth((t - GO) / (LAND - GO))
def pose(t):
    c, f = ease(t / 6), ease((t - LAND - 1) / 5); lean = smooth((t - GO) / 1.5) * (1 - smooth((t - LAND - 1) / 3))      # he leans into the dash, both arms back, and rises after it
    return {"arm_r": [60 * c - 115 * lean + 10 * f, 30, 0], "arm_l": [60 * c - 115 * lean - 20 * f, 30, 0], "leg_r": [35 * c + 30 * lean - 25 * f, 0, 0], "leg_l": [-30 * c - 15 * lean + 20 * f, 0, 0], "head": [22 * lean, 0, 0], "at": ((0, 0, run(t)), 0, 38 * lean)}

def after_image(m, z, col, hot, k):
    """him in one colour, in the pose of the dash: leaning, legs apart, the tail behind the head, one crescent blade. k = 1 whole .. 0 gone: it gets thinner, it does not turn to glass."""
    L = lambda y, d, x=0.: V(x, .75 + (y - .75) * cos(.66) - d * sin(.66), z + (y - .75) * sin(.66) + d * cos(.66))      # up along his leaning back, d = in front of it
    def limb(a, b, w, d): a, b = V(*a), V(*b); e = (b - a) / 2; s = unit(np.cross(e, (1, 0, 0))); m.box((a + b) / 2, e, V(w * k, 0, 0), s * d * k, col)
    limb(L(.72, 0), L(1.42, 0), .25, .13); limb(L(1.46, .02), L(1.92, .02), .23, .23); limb(V(-.13, .8, z), V(-.13, .1, z + .5), .11, .12); limb(V(.13, .8, z), V(.13, .25, z - .62), .11, .12); limb(L(1.36, 0, .34), L(.95, -.5, .42), .1, .1)
    limb(L(1.86, -.2), L(1.98, -.62), .11, .1); limb(L(1.98, -.6), L(1.55, -1.0), .06, .07)
    crescent(m, L(.95, -.5, .45) + V(0, .55, -.55), (0, -1, -.25), (0, -.25, 1), .8, .3 * k, .07 * k, -1.0, 1.0, col, hot, 3)

def effect(m, t):
    X, Y, Z = (1, 0, 0), (0, 1, 0), (0, 0, 1); shut = ease(t / 7); part = ease((t - GO) / 4); gone = ease((t - 14) / 9)
    # 1 the gate: moon and sun crescents close into one ring in front of him and are thrown open as he goes through
    if gone < .95:
        for s, col, hot in ((1, INDIGO, 0xFFD9C8FF), (-1, AMBER, 0xFFFFF0B8)):
            a = (0 if s > 0 else pi) + (1 - shut) * 1.2 + part * s * .35; crescent(m, (s * ((1 - shut) * 1.1 + part * .55), 1.15, 1.), X, Y, 1.25 * (.4 + .6 * shut), .5, .13, a - pi * .47, a + pi * .47, col, hot, 7, brk=gone)
        for k in range(8): b = tau * k / 8 - t * .25; m.gem((cos(b) * 1.55 * shut * (1 + part * .5), 1.15 + sin(b) * 1.55 * shut * (1 + part * .5), 1 + part * .3), (cos(b), sin(b), 0), .06 * (1 - gone), .32, (GOLD, VIOLET)[k & 1], b)
    # 2 after-images of him, one per moon phase: night, violet, silver. Gone in six ticks
    for k, (col, hot) in enumerate(((0xFF3A2F78, VIOLET), (VIOLET, SILVER), (SILVER, WHITE))):
        age = t - (GO + 1.0 + k * .8)
        if 0 <= age < 6: after_image(m, 2.6 + 2.1 * k, col, hot, 1 - .75 * smooth((age - 2) / 4))
    # 3 the cuts: gold and violet crescents crossed over the path, 1.5 blocks wide as the hit is. They hang, then come apart
    for k in range(4):
        z = 1.5 + 2.1 * k; age = t - (GO + 1.4 + k * .7)
        if age < 0: continue
        g, brk = ease(age / 3), ease((age - 5 - k * .5) / 11)
        if brk > .96: continue
        for s, col, hot in ((1, VIOLET, 0xFFF0E8FF), (-1, GOLD, WHITE)):
            tilt = s * (.75 + .06 * k); x, y = V(cos(tilt), sin(tilt), .25 * s), V(-sin(tilt), cos(tilt), 0); crescent(m, V(0, 1.1, z + .12 * s) - unit(y) * 1.25, x, y, 1.45, .42, .11, pi / 2 - 1.15 * g, pi / 2 + 1.15 * g, col, hot, 5, brk=brk)
    # 4 petals pulled along behind him, slower than he is; they settle
    if t > GO:
        for k in range(7):
            z = min(run(t) - .3, .8 + 8.2 * rnd(k)); w = t - GO; b = k * 2.4 + w * .22; q = .35 + .5 * rnd(k + 5); sz = .3 * ease(w / 3) * (1 - smooth((t - 22) / 8))
            if sz > .03: m.gem((cos(b) * q, 1.5 + .5 * sin(b) - .045 * w * rnd(k + 2), z + .05 * w), (cos(b * 1.3), .5, sin(b * 1.7)), .07, sz, (SILVER, VIOLET, SILVER)[k % 3], b)
    m.glow((0, 1.15, 1), .6 * shut * (1 - gone), 0xFFB49AFF, (1 - gone) * shut)
    if LAND - 1 <= t < LAND + 8: m.glow((0, 1.1, REACH - .6), .9, 0xFFFFD98A, 1 - (t - LAND + 1) / 9)

"""Pearl Ward: six pearls rise out of a ring of seawater and each grows a scallop shell; the shells circle as a wall, two rows against each other"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from water import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 200, (7, 90, 193), 5.6, (0, 1.3, 0), -28
R, ROWS = 1.85, (.18, 1.38)                                                                                  # 1.85 blocks clears the staff's head, 1.7 blocks in front of her; hinge heights of the two rows
def pose(t): k = ease(t / 8) * (1 - ease((t - 22) / 10)); return {"arm_r": [30 + 55 * k, 8, 0], "arm_l": [10 + 60 * k, 22 * k + 6, 0]}

def shell(m, a, r, y, size, open_, colour):
    """a closed scallop fan bent round the ward's own circle, so it is a piece of the wall from every side: five ribs without a gap, a darker rim with thickness, a hinge below."""
    fan = 1.12 * open_; f = [fan * (2 * i / 5 - 1) for i in range(6)]
    def P(q, s, d=0.): b = a + sin(q) * s * size * 1.12 / r; k = r + .2 * size * sin(pi * clamp(s) * .85) + d; return V(cos(b) * k, y + cos(q) * s * size, sin(b) * k)
    for i in range(5):
        p, q = f[i], f[i + 1]; mid = (p + q) / 2; o = V(cos(a + sin(mid) * size / r), 0, sin(a + sin(mid) * size / r)); tone = mix(colour, FOAM if i & 1 else DEEP, .42 if i & 1 else .0); rim = mix(tone, 0xFF7A3550, .38); g = .13 * (q - p)
        for side, d in ((1, 0), (-1, -.07)):                                                                   # outside, and the paler inside one hand's breadth behind it
            c0, c1 = (tone, rim) if side > 0 else (mix(ROSE, FOAM, .35 * (i & 1)), mix(rim, ROSE, .4))
            m.face([P(p, .05, d), P(q, .05, d), P(q, .8, d), P(p, .8, d)], mix(c0, 0xFF7A3550, .10 * abs(i - 2)), o * side, lit=False); m.face([P(p, .8, d), P(q, .8, d), P(q - g, 1.0, d), P(p + g, 1.0, d)], c1, o * side, lit=False)
        m.face([P(p + g, 1.0), P(q - g, 1.0), P(q - g, 1.0, -.07), P(p + g, 1.0, -.07)], mix(rim, FOAM, .45), (0, 1, 0), lit=False)
    o = V(cos(a), 0, sin(a)); s = np.cross((0, 1, 0), o); h = P(0, 0) + o * .02; m.face([h - s * .2 * size - (0, .09 * size, 0), h + s * .2 * size - (0, .09 * size, 0), h + s * .13 * size + (0, .1 * size, 0), h - s * .13 * size + (0, .1 * size, 0)], mix(colour, 0xFF7A3550, .5), o, lit=False)

def effect(m, t):
    rise, grow, end = ease(t / 12), ease((t - 10) / 9), clamp((t - 188) / 12); r = R + .5 * ease(end)
    # the ring of seawater at the feet: swells, stays low, falls away at the end
    h = (.2 * (1 - rise) + .07) * ease(t / 3) * (1 - end)
    if h > .01: foamline(m, .02, R * (.45 + .55 * rise), h, (BODY, LIGHT), 14, t * .02, .35)
    for k in range(6):
        way, row = (1, -1)[k & 1], k & 1; a = tau * k / 6 + t * .035 * way; o = V(cos(a), 0, sin(a)); y = ROWS[row] * rise + .05 * sin(t * .2 + k); c = o * R * rise + o * .6 * (1 - rise) + V(0, y, 0)
        if t < 10.5: m.gem(V(c[0], y * .5, c[2]), (0, 1, 0), .13 * (1 - rise * .7), y + .15, (LIGHT, PALE)[row], a)     # a stalk of water lifts each pearl
        if end < .3: pearl(m, c + o * .17 + V(0, .1, 0), .15 * ease((t - 1) / 6) * (1 + .5 * end), 4)
        if grow > .02 and end < 1: shell(m, a, r, y + .1 - .9 * end * end, 1.12 * grow * (1 - .7 * end), .25 + .75 * grow, (CORAL, ROSE)[row])
        if grow > .5 and end < .25:                                                                             # a thin film of water with a foam edge joins each shell to the next one of its row
            for i in range(2):
                u, v = (a + tau / 3 * (.27 + .23 * (i + j)) for j in (0, 1)); z = lambda q: .12 * sin(q * 6 - t * .25); al = int(105 * (grow - .5) * 2 * (1 - end * 4)) << 24; P = lambda q, e: V(cos(q) * R, y + e + z(q), sin(q) * R)
                m.face([P(u, .12), P(v, .12), P(v, .78), P(u, .78)], al | LIGHT & 0xFFFFFF, lit=False); m.face([P(u, .78), P(v, .78), P(v, .84), P(u, .84)], FOAMS[i], lit=False)
        if end > .3: drops(m, c + V(0, .3, 0), 2, (end - .3) * 12, .09, .12, .06, k)
    m.glow((0, 1.1, 0), 1.0 * ease((t - 9) / 3) * (1 - ease((t - 12) / 12)), 0xFFFFE6E0, .6)                     # one soft flash when the shells harden

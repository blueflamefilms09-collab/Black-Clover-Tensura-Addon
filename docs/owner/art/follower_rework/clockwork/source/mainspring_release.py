"""Mainspring Release: a watch spring is wound tight round a ratchet, then lets go (gather, strike, break)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 40, (9, 19, 28), 14.5, (0, 1.6, 4.6), -62
C, SNAP = (0, .55, 7.2), 14
def pose(t): k = ease(t / 10); s = ease((t - SNAP) / 2); return {"arm_r": [40 + 90 * k - 75 * s, 8, 0], "arm_l": [44, 22, 0]}

def effect(m, t):
    wind, let = ease(t / SNAP), back((t - SNAP) / 7) if t > SNAP else 0; gone = clamp((t - 23) / 13); up = back(t / 7) if t < 7 else 1
    # the spring: one thin band standing on its edge, wound tighter and tighter. Released, it jumps up into a cone and its outer end whips out to the full 7 blocks
    N, turns = 60, 2.4 + 1.6 * wind - 1.5 * let; inner, outer = .60 + .5 * let, (2.6 - .9 * wind) * up + 5.2 * let; spin = t * .16 if t < SNAP else SNAP * .16 - 4.2 * let
    at = lambda s: (spin + tau * turns * s, inner + (outer - inner) * s, (1 - s) ** 1.6 * 2.6 * let * (1 - .5 * gone) + .10 * sin(t * 1.3 + s * 18) * min(1, let) * (1 - gone))
    for k in range(N):
        if gone > 0 and k % 5 == 4: continue                                                  # it breaks into twelve curved strips
        piece = k // 5; fly = gone * (1.1 + .6 * sin(piece * 2.1)); h = (.40 + .10 * wind - .20 * min(1, let)) * up * (1 - gone) ** .7; hop = 5 * fly * max(0, .55 - fly) if fly < .55 else -.5 * (fly - .55)
        if h < .03: continue
        (a0, r0, y0), (a1, r1, y1) = at(k / N), at((k + 1) / N); p, q = polar(C, a0, r0 + fly, y0 + hop), polar(C, a1, r1 + fly, y1 + hop); mid = (a0 + a1) / 2; out = (sin(mid), 0, cos(mid)); th = .055
        P = lambda v, y, o: (v[0] + out[0] * o, v[1] + y, v[2] + out[2] * o); tip = k > N - 8
        m.face([P(p, -h, th), P(q, -h, th), P(q, h, th), P(p, h, th)], GOLD if tip or k % 10 == 0 else BRASS, out); m.face([P(p, -h, -th), P(q, -h, -th), P(q, h, -th), P(p, h, -th)], BRONZE, (-out[0], 0, -out[2]))
        m.face([P(p, h, -th), P(q, h, -th), P(q, h, th), P(p, h, th)], HOT if tip or 0 < let and t < SNAP + 5 else AMBER, (0, 1, 0), lit=False)
    # the ratchet wheel it is wound on turns the other way, click by click
    click = int(t / 2) + ease((t % 2) / .8); size = up * (1 - rise((t - 28) / 8)); y = 3.4 * sin(pi * clamp((t - SNAP) / 20)); turn = -click * tau / 27 if t < SNAP else -t * .7
    if size > .05:
        cog(m, (C[0], C[1] - .30, C[2]), .55 * size, .1, 9, turn, BRONZE, GOLD, INK, 9); m.ball((C[0], C[1] + .15, C[2]), .30 * size * (.6 + .5 * wind) * (1 + .8 * (1 - gone) * (t > SNAP)), HOT, 1, 1, 2, 8); m.glow((C[0], C[1] + .2, C[2]), 1.1 * size * (.5 + .7 * wind), 0xFFFFA030, .4 + .5 * wind)
        # the winding key, the same as the one in the golem's back: it does the winding, and is thrown up by the release
        w = -turn * 1.0; b = (C[0], C[1] + 1.05 * size + y, C[2]); m.bar((C[0], C[1] + .35 + y, C[2]), b, .09 * size, INK); x, n = (cos(w), 0, -sin(w)), (sin(w), 0, cos(w))
        for s in (1, -1): m.ring((b[0] + x[0] * .43 * s * size, b[1] + .30 * size, b[2] + x[2] * .43 * s * size), n, .30 * size, .12 * size, GOLD, 8)
    # the pawl that holds it: a crimson lever, knocked away at the snap
    if t < SNAP + 9: f = clamp((t - SNAP) / 9); p = (C[0] - 2.1 - 2.5 * f, .30 + 3 * f * (1 - f), C[2] - .9 - f); m.box(p, (.55 * up, .10 * sin(click * tau), .35 * up), (0, .14, 0), (-.08, 0, .12), CRIM)
    if t > SNAP: bits(m, C, t - SNAP, 12, .34, (GOLD, INK, AMBER), .36, .1)

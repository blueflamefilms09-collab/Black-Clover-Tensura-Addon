"""Cinder Ward: her crown comes down, grows into a ring round her with feathers of flame standing on it, then throws them outward"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from plumage import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 52, (7, 24, 43), 7.6, (0, 1.35, 0), -28
N, REACH = 10, 3.0

def pose(t): k, b = ease(t / 7), ease((t - 37) / 5); return {"arm_r": [18 + 50 * k - 40 * b, 6 + 26 * b, 0], "arm_l": [20 + 50 * k - 40 * b, 10 + 40 * b, 0]}

def effect(m, t):
    fall, grow, b = smooth(t / 9), ease((t - 3) / 9), ease((t - 38) / 12); q = max(0, t - 38); live = 1 - clamp((t - 44) / 8); r = .32 + 1.45 * grow + (REACH - 1.77) * b; y = 2.25 - 1.75 * fall + .05 * sin(t * .2) * (1 - b); turn = t * .045
    # the circlet itself, gold, with its red gems: a real ring while it stands, ten curved pieces when it breaks
    if t < 38:
        m.ring((0, y, 0), (.05 * sin(t * .13), 1, .05 * cos(t * .13)), r, .05 + .06 * grow, TRIM, 16)
        for i in range(5): a = i * tau / 5 - turn; d = V(cos(a), 0, sin(a)); m.gem(d * (r + .1) + V(0, y, 0), (0, 1, 0), .06 + .07 * grow, .2 + .3 * grow, GEM, a, lit=i % 2 == 0)
    elif live > .05:
        for i in range(N): a = i * tau / N - turn; d, x = V(cos(a), 0, sin(a)), V(-sin(a), 0, cos(a)); tip = q * .16 + i; m.box(d * r + V(0, max(.1, y + .16 * q - .02 * q * q), 0), (x * cos(tip) + V(0, sin(tip), 0)) * .22 * live, d * .08 * live, (V(0, cos(tip), 0) - x * sin(tip)) * .08 * live, TRIM)
    # tall feathers of flame stand on the ring and breathe; short gold ones inside them turn the other way
    for i in range(N):
        k = back((t - 5 - i * .5) / 8)
        if t < 5 + i * .5 or live < .05: continue
        a = i * tau / N + turn; d, x = V(cos(a), 0, sin(a)), V(-sin(a), 0, cos(a)); lean = .16 + .1 * sin(t * .22 + i * 1.3) * (1 - b) + 1.05 * b; up = d * sin(lean) + V(0, cos(lean), 0) + x * .18; fly = V(0, .5 * b - .02 * q * b, 0)
        feather(m, d * (r + .02) + V(0, y + .04, 0) + fly, up, d, (1.55 if i & 1 else 1.25) * k * live, .62 * k * (.5 + .5 * live), (FIRE, RED)[i & 1], (GOLD, AMBER)[i & 1], .045, .46)
        a = (i + .5) * tau / N - t * .07; d = V(cos(a), 0, sin(a)); lean = -.2 + 1.1 * b; feather(m, d * (r - .28) + V(0, y - .02, 0) + fly, d * sin(lean) + V(0, cos(lean), 0), d, .62 * k * live, .3 * k, AMBER, WHITE, .035)
    # cinders: pulled in from the reach while she gathers, then riding under the ring; the break blows them out to the reach
    for i in range(7):
        a = i * 2.4 - t * .1; R = REACH * (1 - .45 * ease(t / 12)) + 1.5 * b * (.6 + .4 * sin(i * 5)); h = .25 + .5 * (.5 + .5 * sin(t * .17 + i * 1.7)) + .5 * b; z = .05 * live * (.8 + .4 * sin(i * 3.1))
        if z > .01: m.cube((cos(a) * R, h, sin(a) * R), z, WHITE if i % 3 == 0 else AMBER, lit=False)
    m.glow((0, y + .3, 0), 1.0 * grow + 1.2 * b, 0xFFFF8A2A, .45 * (1 - b))

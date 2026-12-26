"""Monolith Stance (his extra, the defensive move): he drives the foot of his shield into the ground and a rampart of standing stones answers"""
import os, sys; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "source"))
from stonefx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 40, (1, 6, 15, 31), 6.2, (.15, 1.0, .6), -38
EXTRA = [("the bite: shield foot in the ground, tick 6", 6, -75, 9, 3.0, (.8, .6, .4)), ("from behind him, tick 15", 15, 155, 14, 6.0, (0, 1.0, .8)), ("the stones from the front, tick 15", 15, -8, 8, 5.0, (0, .9, 1.5))]
# five standing stones in an arc before him: angle from straight ahead, half width, full height
WALL = [(0, .56, 1.75), (-.62, .40, 1.25), (.62, .44, 1.45), (-1.2, .30, .85), (1.2, .36, 1.05)]
FOOT = np.array((1.0, 0, .42))                                                   # where the shield's gold foot rail stands

def pose(t): k = fall((t - 1) / 3); return {"arm_l": [62 - 54 * k, 10, 0], "arm_r": [-14 * k, 16, 0], "leg_r": [-26 * k, 6, 0], "leg_l": [26 * k, 6, 0], "sink": 1.9 * k}      # shield up, then down: legs spread, hips drop, the rail goes in

def effect(m, t):
    hit = out((t - 4) / 3); fade = 1 - clamp((t - 6.5) / 4)
    if 0 < hit and fade > 0:                                                      # the bite: a torn lip of ground round the foot of the shield, and cracks that run from it to the places where the stones will stand
        for k in range(6): a = k * tau / 6 + .4; s = (.07 + .07 * rnd(k, 40)) * fade; hewn(m, FOOT + (cos(a) * .34 * (1 + .2 * hit), s * .8, sin(a) * .40 * (1 + .2 * hit)), (s, s * 1.5 * hit, s * 1.4), STONES[k % 4], (-a, 0, -.5), k)
        for a in (0, .62, -.62): q = np.array((sin(a) * 1.75, .02, cos(a) * 1.75)); s = FOOT + (0, .02, .3); mid = (s + q) / 2 + np.array((.12, 0, -.08)); m.bar(s, s + (mid - s) * hit, .045 * fade, HOT, lit=False); hit > .5 and m.bar(mid, mid + (q - mid) * (hit * 2 - 1), .035 * fade, EMBER, lit=False)
    if 4 <= t < 9:                                                               # clods jump off the blow
        for k in range(5): a = k * tau / 5; x = (t - 4) / 5; block(m, FOOT + (cos(a) * (.3 + .5 * x), max(.05, 2.6 * x * (.7 + .5 * rnd(k)) - 2.8 * x * x), sin(a) * (.3 + .5 * x)), (.05 + .03 * rnd(k, 1),) * 3, DUST, a + t * .4, t * .3)
    for k, (a, w, tall) in enumerate(WALL):
        go = 5 + abs(a) * 2.6; up = out((t - go) / 4); low = .66 + .34 * (1 - clamp((t - 14) / 6)); br = clamp((t - 27 - abs(a) * 2) / 10); H = tall * up * low; x, z = sin(a), cos(a); rot = (a, .13, (rnd(k, 50) - .5) * .16); f = axes(*rot); n, u, s = f[2], f[1], f[0]      # it leans out, away from him; it settles to chest height so nobody's sight is blocked
        base = np.array((x * 1.9, 0, z * 1.9))
        if up <= 0: continue
        if br <= 0:
            tint = (ROCK, SHADE, PALE, PALE, ROCK)[k]; hewn(m, base + u * H * .42, (w, H * .46, .20), tint, rot, k + 60, (.20, .34), .88, .10)                              # the body, the clay layer runs through it
            hewn(m, base + u * (H * .86 + .02) + s * w * (.22, -.25, -.2, .2, .25)[k], (w * .56, H * .13, .15), tint, rot, k + 70, None, .7, .2)                            # broken top: a step
            if k < 3: hewn(m, base + u * H * 1.02 + s * w * (.40, -.42, -.05)[k], (w * .22, H * .11, .11), (PALE, ROCK, SHADE)[k], rot, k + 80, None, .5, .2)               # and a splinter
            hewn(m, base + s * w * (.9, -.9)[k & 1] + n * .22 + (0, .09, 0), (w * .45, .10 * up, .16), SHADE, (a + .4, .2, .1), k + 90)                                  # crust it pushed up
            if k < 3:                                                             # the shield's diamond, sunk in the face; only the middle stone's is alight. It lies wholly inside the upper rock field, so the painter's order keeps it on top
                g = out((t - 9) / 5) if k == 0 else 1; d, c = w * .44, base + u * H * .576 + n * .23; ring = lambda e, o: [c + n * o + u * d * 1.05 * e, c + n * o + s * d * e, c + n * o - u * d * 1.05 * e, c + n * o - s * d * e]
                m.face(ring(1, .02), DARK, n)
                if k == 0:
                    m.face(ring(.84, .035), (RUST, EMBER, HOT)[min(2, int(g * 2.9))], n, False); m.face(ring(.56, .05), DARK, n)      # whole diamonds one on the other: they share one middle, so none can hide another
                    if g > .3: m.face(ring(.28 * g, .065), WHITE, n, False)
                else: m.face(ring(.55, .035), SHADE, n)
        else:                                                                     # it breaks into its courses, which topple outward one after another
            for i in range(4): e = clamp(br * 1.5 - .12 * i); hewn(m, base + u * H * (.12 + .24 * i) * (1 - e * .9) + n * e * (.25 + .4 * i) + s * e * (.3, -.25, .2, -.35)[i], (w * (1 - br) * (.95 - .12 * i), H * .115 * (1 - br), .19 * (1 - br * .5)), (CLAY if i == 1 else STONES[(k + i) % 3]), (a + e * i * .7, .13 + e * i * .5, 0), k * 4 + i)
    # the shove: a low roll of rubble leaves the wall and dies at the true 3.5 blocks
    g = out((t - 7) / 9)
    if g > 0 and t < 24:
        for k in range(6): a = (k + .5) * tau / 6; r = 1.2 + 2.3 * g; h = .13 * (1 - clamp((t - 14) / 9)) * (.45 + .9 * rnd(k)); hewn(m, (sin(a) * r, h, cos(a) * r), (h * 1.3, h, h), STONES[k % 4], (a, t * .5 + k, 0), k)
    # the absorption: plates of hide circle him the other way, slowly; they leave him one by one
    for k in range(6):
        s = out((t - 9 - k) / 4) * (1 - clamp((t - 30 - k) / 5)); a = k * tau / 6 - t * .055; r = 1.12 + .25 * (1 - s); y = 1.05 + .28 * sin(k * 2.1) + .05 * sin(t * .2 + k)
        if s > .05: hewn(m, (sin(a) * r, y, cos(a) * r), (.17 * s, .22 * s, .05), (PALE, ROCK)[k & 1], (a, 0, .3 * (-1) ** k), k + 20); o = axes(a, 0, .3 * (-1) ** k); c = np.array((sin(a) * (r + .06), y, cos(a) * (r + .06))); m.face([c - o[1] * .10 * s, c + o[0] * .05 * s, c + o[1] * .10 * s, c - o[0] * .05 * s], EMBER, o[2], False)
    if 9 < t < 27: m.glow((0, .85, 2.15), .5 * out((t - 9) / 5), EMBER, .5)

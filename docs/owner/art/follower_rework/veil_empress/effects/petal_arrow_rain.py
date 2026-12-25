"""Ten Thousand Petal Arrows: Petal Arrow Rain (radius 12): one arrow opens the moon like a flower, three dense volleys fall from it and bloom where they strike"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from silk_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 84, (13, 44, 71), 29, (0, 5.4, 11), -62
INSET = 13, 3.4, (0, 1.4, .3), 50                              # her draw, close
T = (0, 0, 15.); M = (0, 11.5, 15.); FOES = ((0, 15), (5, 19), (-6, 12), (3, 8.5)); R = 11.6
WAVES = ((35, (-4.5, 0, 12.5)), (46, (4.0, 0, 18.5)), (57, (.5, 0, 12.5)))                                            # (tick of the strike, middle of the volley)
stage = lambda t: ("", "_pull1", "_pull2", "_pull3")[int(min(3, max(0, t / 3)))] if t < 14 else ""
def pose(t): k = ease(t / 6) * (1 - ease((t - 24) / 10)); return {"arm_r": [24 + 104 * k, 6 * (1 - k), 5 * k], "arm_l": [6 + 116 * k, 8 * (1 - k), 30 * k]}
def effect(m, t):
    end = clamp((t - 70) / 13); hand = (-.2, 1.95, .75)
    if t < 14:                                                  # she draws: petals of light run to the nock
        for k in range(8): q = clamp(t / 13 - k * .04); petal(m, polar(hand, k * 2.4 + t * .12, 1.9 * (1 - ease(q)) + .12, .9 * sin(k * 1.9) * (1 - q)), .24 * min(1, t / 4), t * .2 + k, k, (PINK, BLUSH)[k & 1], False)
        m.glow(hand, .45 * ease(t / 12), 0xFFFFA8C4, .5)
    elif t < 21: q = (t - 14) / 7; d = sub(M, hand); arrow(m, mix(hand, M, q), d, 2.4, 1.1); m.glow_line(mix(hand, M, max(0, q - .35)), mix(hand, M, q), .5, 0xFFFFB4CC)
    # the edge of the field: six large buds stand on the true circle and open; they show where not to be, from the first draw
    for k in range(6): bloom(m, polar(T, tau * (k + .5) / 6, R, .05), 1.8 * ease((t - 2 - k * .4) / 10) * (1 - fall(end)), .08 + .42 * ease((t - 16) / 12), k, (ROSE, WINE), 4, False)
    # the moon opens: a pearl heart, eight long petals and an inner cup of five that turns the other way. The petals grow out of the ball and at the end peel off one after another
    o = ease((t - 20) / 9)
    if o > .02:
        s = 1 - fall(end); r = 1.45 * o * s; r > .06 and m.ball(M, r, 0xFFF6E4EC, 1, 1, 2, 10); m.glow(M, 2.4 * o * s, 0xFFFFC0D4, .45)
        for k in range(8):
            q = clamp((t - 58 - 1.8 * k) / 13); a = tau * (k * 3 % 8) / 8 + min(t, 58 + 1.8 * k) * .03 + 1.4 * q; h = .30 + .15 * sin(t * .12 + k) + 1.1 * q * cos(q * 7 + k); out = (cos(a) * cos(h), -sin(h), sin(a) * cos(h)); up = (cos(a) * sin(h), cos(h), sin(a) * sin(h)); z = o * (1 - fall(clamp(q * 1.6 - .6)))
            b = add(add(M, out, 1.2 * o), (cos(a) * 2.6 * q, -10.5 * q ** 1.7, sin(a) * 2.6 * q)); z > .03 and leaf(m, b, add(b, out, 4.0 * z), mul((-sin(a), 0, cos(a)), .95 * z), up, ((PINK, ROSE), (BLUSH, PINK))[k & 1], .42 * z, .5)
        for k in range(5 if s > .05 else 0): a = tau * k / 5 - t * .05; h = 1.0 - .5 * end; out = (cos(a) * cos(h), -sin(h), sin(a) * cos(h)); leaf(m, add(M, out, 1.15 * o * s), add(M, out, 3.0 * o * s), mul((-sin(a), 0, cos(a)), .6 * o * s), (cos(a) * sin(h), cos(h), sin(a) * sin(h)), (WHITE, BLUSH), .28 * o * s)
    # the rain: three volleys out of the open moon, each a dense flock on one part of the field; the first four of each open where they land
    for w, (hit, C) in enumerate(WAVES):
        for k in range(8):
            land = hit + 2.6 * rnd(k, w); q = (t - land + 9) / 9; to = polar(C, k * 2.4 + w, 4.2 * sqrt((k + .5) / 8)); start = add(add(M, sub(to, C), .6), (0, -1.2, 0))
            if 0 < q < 1: arrow(m, mix(start, to, q ** 1.5), sub(to, start), 3.0, 1.15 * min(1, q * 6), ((ROSE, PINK), (PINK, BLUSH))[k & 1])
            elif q >= 1 and k < 4: g = t - land; bloom(m, add(to, (0, .03, 0)), 1.75 * ease(g / 5) * (1 - fall((g - 6) / 6)), .25 + .55 * ease(g / 8), k, ((PINK, ROSE), (BLUSH, PINK))[k & 1], 5)

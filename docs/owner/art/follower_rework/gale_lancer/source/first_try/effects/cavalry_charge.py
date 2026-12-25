"""CAVALRY CHARGE: the wind becomes a steed under him, lance couched (gather, gallop, the steed breaks into leaves). Drawn in his moving frame"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wind import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 34, (7, 16, 28), 6.0, (0, 1.15, .45), 58
GO, END = 9, 23

def pose(t):
    k, out = ease(t / 8), ease((t - END) / 7); s = k * (1 - out); return {"arm_r": [30 - 58 * s, 10 * s, 0], "arm_l": [52 * s, 0, 0], "leg_r": [48 * s, 24 * s, 0], "leg_l": [48 * s, 24 * s, 0]}

def effect(m, t):
    k, run, out = ease(t / 9), span(t, GO, GO + 3), ease((t - END) / 11); live = 1 - out; g = t * .85 * (.35 + .65 * run); bob = .05 * sin(g * 2) * run
    # every block of the steed flies in from behind on its own path and, at the end, off to its own side
    def part(i, c, ax, ay, az, col, lit=True):
        far = 1 - ease((t - i * .35) / 7); d = V(sin(i * 2.1) * 1.3, .5 + .5 * sin(i * 3.7), -1.6); h = V(sin(i * 2.7) * 1.5, .5 + .7 * ((i * 5) % 4) / 3, cos(i * 1.9) * .9)
        s = (1 - far) * (1 - rush((t - END) / 11))
        if s > .04: m.box(V(c) + V(0, bob, 0) + d * far + h * out, V(ax) * s, V(ay) * s, V(az) * s, col, lit)
    lean = V(0, .8, .6); up = V(0, .6, -.8)
    part(0, (0, .53, .1), (.22, 0, 0), (0, .18, 0), (0, 0, .55), MINT); part(1, (0, .6, .72), (.2, 0, 0), (0, .22, 0), (0, 0, .15), PALE)                      # barrel, chest
    part(2, (0, 1.0, .98), (.12, 0, 0), lean * .36, up * .16, MINT); part(3, (0, 1.36, 1.34), (.125, 0, 0), (0, .14, .05), (0, -.09, .24), PALE)                  # neck, head
    part(4, (0, 1.25, 1.62), (.095, 0, 0), (0, .09, .03), (0, -.04, .1), JADE); part(5, (0, 1.38, 1.36), (.14, 0, 0), (0, .15, .05), (0, -.015, .04), GOLD)       # muzzle, gold brow band
    for s in (1, -1):
        part(6, (s * .13, 1.41, 1.44), (.012, 0, 0), (0, .035, 0), (0, 0, .045), HOT, False)                                                                 # eye
        for j, (z, ph) in enumerate(((.66, 0), (-.36, pi))):                                                                                                  # four galloping legs in two pieces
            q = ph + (s > 0) * .7; a = .75 * sin(g + q) * run + .1; b = a - .55 * (1 + cos(g + q)) * run; hip = V(s * .13, .42, z); A = V(0, -cos(a), sin(a)); B = V(0, -cos(b), sin(b)); kn = hip + A * .24; F = lambda D: V(0, D[2], -D[1])
            part(7 + j, hip + A * .12, (.06, 0, 0), A * .14, F(A) * .065, MINT); part(9 + j, kn + B * .1, (.045, 0, 0), B * .12, F(B) * .05, JADE); part(11 + j, kn + B * .22, (.055, 0, 0), B * .03, F(B) * .06, GOLD)
    # mane and tail: leaf blades that whip, each a beat behind the one before
    for i in range(6):
        w = sin(t * .8 - i * .8); p = V(0, 1.5 - i * .11, 1.2 - i * .075); L = .68 * k * live
        if L > .05: leaf(m, p + V(0, bob, 0) + V(w * .5, .6, -.6) * out, V(.28 * w + (.12, -.12)[i & 1], .35, -1), L, V(1, 0, .2), (PALE, HOT)[i & 1], .17, lit=not i & 1)
    for i in range(4):
        w = sin(t * .7 - i * 1.1); L = (1.15 - .15 * i) * k * live
        if L > .05: leaf(m, V((i - 1.5) * .07, .68 + bob, -.4) - V(0, 0, .8) * out, V((i - 1.5) * .22 + .15 * w, .25 - .12 * i + .1 * w, -1), L, V(1, .3, 0), (MINT, PALE)[i & 1], .14)
    # the wedge of air the lance pushes: four long blades folded back round a point 2.4 blocks ahead, turning slowly. They mark the width of the trample (1.6)
    nose = V(-.3, 1.05, 2.7); f = run * live
    if f > .03:
        for i in range(4):
            a = tau * i / 4 + t * .16; o = V(cos(a), sin(a) * .75, 0); sweep(m, [nose, nose + o * .45 * f - V(0, 0, .5 * f), nose + o * .85 * f - V(0, 0, 1.2 * f), nose + o * 1.1 * f - V(0, 0, 2.0 * f)], o, [0, .1 * f, .09 * f, 0], [0, .05 * f, .05 * f, 0], (HOT, JADE)[i & 1], lit=bool(i & 1))
    # slipstream: long streams at both sides run backwards, and the puffs his hooves kick up fall behind
    for i in range(4):
        s = (-1, 1)[i & 1]; q = ((t * .16 + i * .27) % 1); L = 1.7 * f
        if L > .1: stream(m, lambda u: V(s * (.72 + .12 * i + .1 * sin(u * 5 + t * .5)), .35 + .42 * i + .1 * sin(u * 4 - t * .4), 1.0 - 3.2 * q - L * u), 0, 1, 4, .09, .045, (PALE, MINT)[i // 2], lambda u: V(1, 0, 0))
    for i in range(6):
        q = (t * .11 + i / 6) % 1; h = .11 * (1 - q) * f
        if h > .01: m.box(V((-.3, .3)[i & 1] * (1 + q), .08 + .35 * q, -.5 - 2.4 * q), (h, h * .3, 0), (-h * .3, h, 0), (0, 0, h), (PALE, JADE)[i % 2])
    # break: the leaves it was made of
    if out > 0:
        for i in range(16):
            a = i * 2.4; sp = t * .35 + i; L = .72 * (1 - rush((t - END) / 12)); leaf(m, V(cos(a) * (.35 + 1.5 * out), .5 + .9 * out * ((i * 3) % 5) / 3, .3 + sin(a) * (.5 + 1.3 * out) + .5 * out), V(cos(sp), .5, sin(sp)), L, V(-sin(sp), .4, cos(sp)), (HOT, MINT, JADE)[i % 3], .22, lit=i % 3 > 0)
    m.glow(nose, .3 * f, 0xFF8CF5B4, f); m.glow_line(nose - V(0, 0, 1.6), nose, .34 * f, 0xFF7CF0AA, .8 * f)

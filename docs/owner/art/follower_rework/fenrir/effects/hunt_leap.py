"""Hunt Leap: he tears loose from a gold shackle, drags his chain through the sky and rips three furrows where he lands"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fn import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 40, (6, 14, 21, 32), 18.5, (0, 2.6, 7.6), -44
L, W = 14., 2.2                                 # length of the leap and half width of the landing (kit: 14 and 2.2)
FOES = ((0, 14.6),)
fly = lambda t: clamp((t - 8) / 10)
def at(t): f = fly(t); return (0, 4.2 * 4 * f * (1 - f) * (.75 + .25 * f), (L - 1.2) * f)
def pose(t):
    c, f, l = ease(t / 7) * (t < 8), fly(t), clamp((t - 18) / 5)
    if t < 8: return {"arm_r": [-55 * c, 14, 0], "arm_l": [-55 * c, 14, 0], "leg_r": [30 * c, 4, 0], "leg_l": [-32 * c, 4, 0], "head": [-14 * c, 0, 0]}
    if f < 1: return {"arm_r": [165 - 100 * f, 14, 0], "arm_l": [165 - 100 * f, 14, 0], "leg_r": [-50 + 70 * f, 6, 0], "leg_l": [-20 + 50 * f, 6, 0]}
    return {"arm_r": [64 - 40 * l, 20, 0], "arm_l": [64 - 50 * l, 20, 0], "leg_r": [-26 + 14 * l, 6, 0], "leg_l": [32 - 18 * l, 6, 0]}

def effect(m, t):
    f, land, brk = fly(t), t - 18, ease((t - 28) / 12)
    # 1 the shackle round his feet: two half rings of gold. They hold, tremble, and burst when he jumps
    b = ease((t - 7) / 7)
    if t < 15:
        for s in (-1, 1):
            for k in range(4):
                a = s * (.4 + .76 * k); d = V(sin(a), 0, cos(a)); g = ease((t - k * .7) / 4) * (1 - b); p = d * (1.15 + 1.8 * b) + V(0, .22 + 1.5 * sin(pi * b) * (.6 + .2 * k), .02 * sin(t * 3)); u = V(d[2], 0, -d[0])
                if g > .05: m.box(p, u * .4 * g, V(0, .17 * g, 0), d * .1 * g, (GOLD, GOLDL)[k % 2]); 
    # 2 the mark on the prey: a gold ring turns over its head and shuts like a collar when he comes down
    g = ease((t - 1) / 5) * (1 - ease((t - 17) / 3)); fx, fz = FOES[0]
    if g > .05:
        for k in range(4): a = tau * k / 4 - t * .09; d = V(cos(a), 0, sin(a)); fang(m, V(fx, 2.75, fz) + d * (.95 - .35 * ease((t - 12) / 6)), V(0, -1, 0) - d * .2, -d * .3, .75 * g, .14, (WHITE, CYAN, DEEP), 1); m.bar(V(fx, 2.8, fz) + d * .8 * g, V(fx, 2.8, fz) + V(cos(a + pi / 2), 0, sin(a + pi / 2)) * .8 * g, .07, GOLD)
    # 3 the leap: the torn chain follows him along the arc, link by link, and falls when he has landed
    if t > 8:
        for k in range(7):
            q = 10 * clamp((t - 8.6 - .95 * k) / 10); p = V(at(8 + q)) + V(.5 * sin(k * .9 + t * .25), 1.1 + .25 * cos(k * 1.3), -.45); d = V(at(8.4 + min(q, 9.6))) - V(at(7.9 + min(q, 9.6))); v = t - 22 - .8 * k; l = .85 * ease((t - 9 - .8 * k) / 2)
            if v > 0: p = V(p[0] + .07 * v * (-1) ** k, max(.16, p[1] + .08 * v - .03 * v * v), p[2]); d = d + V(.1 * v * (-1) ** k, 0, 0); l *= 1 - ease((v - 4) / 6)
            if q > .1 or t > 18: link(m, p, d, 90 * (k % 2) + 25 + 6 * (v if v > 0 else 0), l, snapped=k == 6)
        if t < 19: o = V(at(t)) + V(0, 1.1, -.4); bolt(m, o, V(at(max(8, t - 5))) + V(.3, .9, 0), .08, t // 3, 3, .45)
    # 4 the furrows: three claws tear the ground open towards the prey; slabs tilt up on both sides, cold light runs in the cuts
    if land > -1:
        for c in (-1, 0, 1):
            for k in range(4):
                g = back((land - .6 * k - .4 * abs(c)) / 4) * (1 - ease((t - 29 - k - abs(c)) / 7)); zz = L - 2.4 + 1.35 * k; x = c * 1.35 * (1 + .1 * k)
                if g < .05 or land < .6 * k: continue
                m.box((x, .07, zz), (.12 * clamp(g), 0, 0), (0, .05, 0), (0, 0, .62 * clamp(g)), WHITE if (k + int(t) // 3) % 3 == 0 else CYAN, lit=False)
                for s in ((-1, 1) if c == 0 else (c,)): j = sin(k * 5 + c * 3 + s); a = 1.0 + .22 * j; n = V(s * cos(a), sin(a), .25 * j); w = (.42 + .24 * abs(j)) * g; z1 = V(-.25 * j * s, 0, 1); m.box(V(x + s * (.36 + .4 * brk), .8 * w + .8 * sin(pi * brk), zz + .25 * j), n * w, np.cross(z1, n) * .13 * clamp(g), z1 * (.42 + .12 * j) * clamp(g), (FURM, FURL, FURD)[(k + c + (s > 0)) % 3])
        for k in range(9):
            a = k * 2.4; y = .36 * land * (1 + .3 * sin(k * 3)) - .026 * land * land; r = .8 + .17 * land * (1 + .4 * sin(k * 5))
            if land > 0 and y > 0: m.cube(V(cos(a) * r * .8, y, L - .4 + sin(a) * r), .09 + .05 * (k % 3), (FURL, FURD, CYAN)[k % 3], lit=k % 3 < 2)
    if t < 8: m.glow((0, .4, 0), 1.0, 0xFF58E0FF, .5 * ease(t / 6))
    elif 18 <= t < 26: m.glow((0, .7, L - .6), 1.7, 0xFF58E0FF, 1 - land / 8)

"""Ragnarok Hunt (domain of Chain-Breaker's Rage): a ring of broken Gleipnir, and his own head coming out of a storm that is his mane"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fn import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 80, (9, 27, 48, 70), 27, (0, 4.0, 0), -24
R, SKY_Y = 12., 8.0                             # the real radius (kit: 12), the height of the storm
FOES = ((4.4, 4.2), (-5.2, 5.4), (2.2, -6.0))
N, GAP = 10, 1.3                               # links in the ring and the open part, where Gleipnir broke (radians)
def pose(t): h = ease(t / 6) * (1 - ease((t - 16) / 6)); return {"arm_r": [24 - 40 * h, 10 + 40 * h, 0], "arm_l": [14 - 30 * h, 10 + 40 * h, 0], "head": [24 * h, 0, 0], "leg_r": [-10, 5, 0], "leg_l": [12, 5, 0]}

def effect(m, t):
    grow, brk = ease((t - 4) / 12), ease((t - 64) / 16)
    # 1 Gleipnir on the real edge: one chain, every link through the next, half sunk in the snow. It creeps round; one clear gap with two hot ends, where it broke. At the end link after link springs off
    a0 = -.55 + t * .004; span = (tau - GAP) / N; node = lambda k: V(cos(a0 + GAP / 2 + span * k) * R, .62 + .22 * sin(k * 2.1), sin(a0 + GAP / 2 + span * k) * R)
    for k in range(N):
        g = back((t - .8 * k) / 6) * (1 - ease((t - 67 - (k * 5) % 8) / 7)); b = ease((t - 64 - (k * 5) % 8) / 9); p, q = node(k), node(k + 1); d = unit((p + q) * (1, 0, 1)); u = q - p; ends = k in (0, N - 1)
        if t > .8 * k and g > .05: link(m, (p + q) / 2 + d * 2.4 * b + V(0, 1.7 * sin(pi * b) - (1 - clamp(g)) * 1.4, 0), (u if k else -u) + V(0, 5 * b, 0), 45 + 90 * (k % 2) + 150 * b, np.linalg.norm(u) / .82 * clamp(g), (GOLDL, GOLD) if k % 2 else (GOLD, GOLDD), snapped=ends, thick=.045, wide=.19)
    # 2 the storm is his mane: locks of cloud in two belts, each of stepped blocks that trail back and down. The outer locks sway back from his cheeks, the inner ones turn; violet at the root, pale at the end. In the end the blocks of each lock part and tumble
    for k in range(9):
        o = k < 6; w = (-1) ** k; a = pi / 2 + w * (.62 + .86 * (k // 2) + .07 * sin(t * .07 - k // 2)) if o else (tau * k / 3 + t * .024); g = ease((t - 3 - .7 * k) / 9) * (1 - ease((t - 69 - k * .4) / 9)); d = V(cos(a), 0, sin(a)); u = V(-d[2], 0, d[0]) * (w if o else -1)
        if g < .05: continue
        c = d * (6.4 if o else 3.0) + V(0, SKY_Y + (.2 * (k % 2) if o else 1.35) + .18 * sin(t * .08 + k), 0)
        for j, (along, out, y, h, col) in enumerate(((0, 0, 0, (1.75, .72, 1.25), 0xFF4C5A98 if o else FURD), (1.75, .5, -.22, (1.25, .5, .9), 0xFF8492C6 if o else FURM), (3.0, 1.0, -.5, (.75, .3, .55), FURL))[:3 if k < 4 else 2]):
            b = ease((t - 64 - j) / 14); p = c + u * (along * (1 + .5 * b)) + d * (out + 2.6 * b * (.4 + j * .5)) + V(0, y + 1.1 * sin(pi * b) * (1 - j * .6) - 1.8 * b * b * j, 0); q = 1.3 * b * (-1) ** (j + k); x, up = u * cos(q) + V(0, sin(q), 0), V(0, cos(q), 0) - u * sin(q); g2 = g * (1 - .35 * b)
            if b < .12 or j: m.box(p, x * h[0] * g2, up * h[1] * g2, d * h[2] * g2, col)
            else:
                for f in (-1, 1): m.box(p + x * f * h[0] * (.5 + .55 * b) + d * f * .7 * b, x * h[0] * .44 * g2, up * h[1] * .8 * g2, d * h[2] * .8 * g2, col)                # torn in two
    # 3 the heart: the storm wolf's own head (the one of Spectral Lunge) pushes out of the mane on the side he looks to, and turns after the prey. It opens its jaw for every bolt
    g = back((t - 10) / 7); burst = ease((t - 57) / 10); strike = min([(t - 20 - 7 * k) % 21 if 20 + 7 * k <= t < 57 else 99 for k in range(3)])
    if t > 10 and burst < .95:
        r = Rig(m, (0, 0, 0), 14 * sin(t * .06) * (1 - burst), -16, 3.3 * clamp(g), burst); r.at = V(0, SKY_Y - .1 - 1.5 * (1 - clamp(g)) + .15 * sin(t * .08), 6.4 + 1.2 * g) - r.dir((0, 2.85, 1.7)) * r.k
        head(r, 30 if strike < 7 else 16); r.box((0, 2.6, .95), (.62, .6, .5), FURM)                                  # the thick neck, sunk into the mane
        for q in (-1, 1): m.glow(r.p((q * .37, 3.01, 2.25)), .6, 0xFF58E0FF, .5 * (1 - burst)) if burst < .3 else None
    # 4 the hunt: a bolt falls on each foe in turn, for 6 ticks, and leaves three shards of ice at its feet
    for k, (x, z) in enumerate(FOES):
        h = (t - 20 - 7 * k) % 21 if 20 + 7 * k <= t < 57 else 99
        if h < 6: bolt(m, V(x * .8, SKY_Y - .7, z * .8), V(x, .1, z), .16 * (1 - h / 9), k + int(h) // 3 + t // 21, 4, .7)
        g = ease((t - 21 - 7 * k) / 3) * (1 - ease((t - 64 - k) / 7))
        if g > .05:
            for q in range(3): a = tau * q / 3 + k; d = V(cos(a), 0, sin(a)); fang(m, V(x, 0, z) + d * .75, d * .5 + V(0, 1, 0), -d * .3, (.8 + .3 * (q % 2)) * g, .17, (WHITE, CYAN, DEEP), 1)
    # 5 snow: a few solid flakes, blown round at three heights and three speeds, never nearer to him than 6 blocks
    for k in range(6):
        a = k * 2.4 + t * (.045, .07, .03)[k % 3]; r = 6 + 5 * ((k * 5) % 7) / 7; s = (.09 + .04 * (k % 3)) * grow * (1 - brk); y = .6 + ((k * 1.7 - t * .05) % 5)
        if s > .02: d = unit((-sin(a), -.25, cos(a))); x, z = across(d); m.box(V(cos(a) * r, y, sin(a) * r), d * s * 2.4, x * s, z * s, (WHITE, FURL)[k & 1])

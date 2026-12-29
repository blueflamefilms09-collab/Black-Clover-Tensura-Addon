"""Mainspring Release: a watch spring is wound round a ratchet, then leaps up into a cone and whips out (gather, strike, break)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 40, (10, 19, 30), 17, (0, 1.7, 5.4), -62
C, SNAP, GONE = (0, 0, 7.2), 14, 24
def pose(t): k = ease(t / 10); s = ease((t - SNAP) / 2); return {"arm_r": [40 + 90 * k - 75 * s, 14, 0]}

def effect(m, t):
    wind, let = ease(t / SNAP), back((t - SNAP) / 6) if t > SNAP else 0; L = clamp(let); gone = clamp((t - GONE) / 14); up = back(t / 7) if t < 7 else 1
    # the spring: one band, tall and thick at the heart, thin at the free end. Wound it lies flat in five tight turns; released it still has more than three, as a cone from the ratchet's post out to 7 blocks
    N, turns = 56, 3.6 + 1.4 * wind - 1.35 * let; r0, r1 = .55 + .35 * let, (2.5 - .7 * wind) * up + 5.3 * let; turn = t * .16 if t < SNAP else SNAP * .16 - 3.4 * let; top = 3.5 * let
    def at(s): return turn + tau * turns * s, r0 + (r1 - r0) * s ** 1.15, .62 + top * (1 - s) ** 1.5 - .28 * s * L + .07 * sin(t * 1.3 + s * 18) * L * (1 - gone), ((.42 - .24 * s) * (.8 + .2 * wind) + .05 * L) * up
    for i in range(0, N, 4):                                   # fourteen strips of four pieces; at the end every strip is one stiff curved shard that tumbles its own way and drops
        a, r, y, h = at((i + 2) / N); mid = V(*polar(C, a, r, y)); q = i // 4; g = gone * (1.0 + .25 * sin(q * 2.1)); T = spin((sin(q * 1.9), .35, cos(q * 2.7)), g * (3.2 + 1.2 * sin(q * 3.1)))
        move = V(sin(a), 0, cos(a)) * 2.6 * g + V(0, 2.2 * g - (mid[1] + 3.4) * g * g, 0); move[1] = max(move[1], .22 - mid[1]); size = 1 - .55 * rise(gone)
        put = lambda p: (np.array(p) - mid) * size @ T + mid + move
        if gone >= 1: break
        for k in range(i, i + 4):
            if gone and k == i + 3: continue
            (a0, q0, y0, h0), (a1, q1, y1, h1) = at(k / N), at((k + 1) / N); out = V(sin((a0 + a1) / 2), 0, cos((a0 + a1) / 2)); th = .10 - .05 * k / N; tip = k > N - 7; n = out @ T
            P = lambda b, y, o: put(polar(C, *(((a0, q0 + o, y0 + y * h0)) if b == 0 else (a1, q1 + o, y1 + y * h1)))); col = (BRASS, TAN)[k // 2 % 2]
            m.face([P(0, -1, th), P(1, -1, th), P(1, 1, th), P(0, 1, th)], GOLD if tip else col, n); m.face([P(0, -1, -th), P(1, -1, -th), P(1, 1, -th), P(0, 1, -th)], UMBER if k % 6 else INK, -n)
            m.face([P(0, 1, -th), P(1, 1, -th), P(1, 1, th), P(0, 1, th)], HOT if tip and not gone else GOLD, V(0, 1, 0) @ T, lit=not (tip and not gone))
    # the ratchet, the post that carries the spring's heart, and the amber lamp in its cog cage on top of the post
    click = int(t / 2) + ease((t % 2) / .8); size = up * (1 - rise((t - 30) / 8)); w = click * tau / 27 if t < SNAP else SNAP / 2 * tau / 27 + (t - SNAP) * .5
    if size > .05:
        gear(m, polar(C, 0, 0, .16), .95 * size, .14, 9, -w, (TAN, BRONZE), BRASS, INK, .5, .3 * size)
        y = .95 + top * .95 * size; m.bar(polar(C, 0, 0, .2), polar(C, 0, 0, y), .11, IRON); z = .30 * size; x, n = V(cos(w), 0, -sin(w)), V(sin(w), 0, cos(w)); lamp = V(*polar(C, 0, 0, y + z)); u = V(0, 1, 0)
        m.box(lamp, x * z * .72, u * z * .8, n * z * .72, AMBER if t < SNAP else HOT, lit=False); m.glow(lamp, 1.1 * size * (.5 + .5 * wind), 0xFFFFA030, .3 + .3 * wind)
        for s in (-1, 1): m.box(lamp + u * z * s, x * z * 1.15, u * .05, n * z * 1.15, GOLD); [m.box(lamp + x * z * s + n * z * e, x * .05, u * z, n * .05, IRON) for e in (-1, 1)]
        # the winding key, the same as the one in its back: stem in the lamp's cage while it winds; the release throws it off, stem and all, turning over
        f = clamp((t - SNAP) / 22); K = spin(u, -min(w, SNAP / 2 * tau / 27)) @ spin((.5, 0, 1), 5 * f); b = lamp + u * z + V(-1.6 * f, 9.5 * f * (1 - f) - 2.4 * f * f, -1.2 * f); q = lambda *p: b + V(*p) * size @ K
        if f < 1:
            m.bar(q(0, 0, 0), q(0, .8, 0), .08 * size, STEEL)
            for s in (1, -1):
                E = [(s * .06, .95), (s * .06, 1.35), (s * .42, 1.62), (s * .74, 1.40), (s * .74, .90), (s * .42, .68)]
                for g in range(6): m.bar(q(*E[g], 0), q(*E[(g + 1) % 6], 0), .09 * size, STEEL)
    # the pawl: a crimson lever on its own iron block, it snaps out of the teeth and stays there until the break
    if size > .05: f = ease((t - SNAP) / 3); p = V(*polar(C, -2.2, 1.75, .2)); d, s = V(sin(-2.2 + .9 * f), 0, cos(-2.2 + .9 * f)), V(cos(-2.2 + .9 * f), 0, -sin(-2.2 + .9 * f)); m.box(p, (.2 * size, 0, 0), (0, .2, 0), (0, 0, .2 * size), INK); m.box(p - d * .4 * size + V(0, .12 + .03 * abs(sin(click * pi)), 0), d * .46 * size, V(0, .09, 0), s * .11, CRIM)
    if t > SNAP: bits(m, (C[0], .6, C[2]), t - SNAP, 6, .34, (GOLD, INK, AMBER), .36, .1); steam(m, (C[0], .3, C[2]), t - SNAP, 5, 2.6, .34)

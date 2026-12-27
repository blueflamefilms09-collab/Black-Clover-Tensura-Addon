"""Cecile's effects, baked with the follower baker (tools/followers/bake_fx.py) into assets/anime_multiverse/party_fx/<id>.fx.gz; played by the follower effect player under VfxShape.PARTY_FX.
Units: blocks, the caster at 0,0,0 looking along +z; thrown moves are drawn to z = 12 and stretched / moved to the real target in game.
  python -B tools/party/gen_fx.py            bake all + preview sheet docs/previews/party_fx_cecile.png
"""
import math, os, sys, types
import numpy as np
from PIL import Image, ImageDraw
sys.dont_write_bytecode = True
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
sys.path.insert(0, os.path.join(ROOT, "tools", "followers"))
import bake_fx as B                                                     # noqa: E402
P = B.P
V, sin, cos, pi, tau = P.V, math.sin, math.cos, math.pi, math.tau
clamp = lambda x: min(1.0, max(0.0, x))
out = lambda x: 1 - (1 - clamp(x)) ** 3
rnd = lambda k, s=0: (sin(k * 12.9898 + s * 78.233) * 43758.5453) % 1
UP, FWD = (0, 1, 0), (0, 0, 1)

WHITE, VIO, LIL, DEEP, VOID = 0xFFFFF6FF, 0xFFA060F0, 0xFFD8B0FF, 0xFF5A20A8, 0xFF14041E
ROCK, DARK, EMBER, HOT, FIRE, RED = 0xFF7A5040, 0xFF4A2C28, 0xFFFF8A28, 0xFFFFD860, 0xFFFF5418, 0xFFD02808
ICE, ICE2, BOLT, BOLT2, SUN, GOLD, MINT, LEAF, BLUE, SKY = 0xFFC8F2FF, 0xFF78C8F8, 0xFFFFF480, 0xFFFFC820, 0xFFFFFBE0, 0xFFFFD860, 0xFFC8FFD8, 0xFF5CD890, 0xFF5890FF, 0xFFA8D0FF


def basis(n):
    n = P.unit(n); x, y = P.Fx.across(n); return V(x), V(y), n


def band(m, c, n, r0, r1, col, segs=16, turn=0.0, part=1.0):
    """a flat ring (or part of one), one face a piece"""
    if r1 <= 0.03: return
    x, y, n = basis(n); c = V(c)
    for i in range(segs):
        a, b = turn + tau * part * i / segs, turn + tau * part * (i + 1) / segs
        u, v = x * cos(a) + y * sin(a), x * cos(b) + y * sin(b)
        m.face([c + u * r0, c + u * r1, c + v * r1, c + v * r0], col, None, False)


def sigil(m, c, n, r, col, t, hot=WHITE, points=6):
    """a magic circle: two bands, a star polygon turning one way and small runes the other"""
    if r <= 0.05: return
    x, y, n = basis(n); c = V(c)
    band(m, c, n, r * .93, r, col, 20); band(m, c, n, r * .55, r * .60, col, 14)
    at = lambda a, k: c + (x * cos(a) + y * sin(a)) * r * k
    for i in range(points):
        a, b = t * .07 + tau * i / points, t * .07 + tau * (i + (2 if points > 4 else 1)) / points
        p, q = at(a, .92), at(b, .92); d = P.unit(q - p); w = V(np.cross(n, d)) * r * .022
        m.face([p - w, q - w, q + w, p + w], hot, None, False)
    for i in range(points * 2):
        a = -t * .11 + tau * i / (points * 2); p = at(a, .76); u = (at(a, 1) - c) / r; v = V(np.cross(n, u)); s = r * .045
        m.face([p + u * s * 1.6, p + v * s, p - u * s * 1.6, p - v * s], col, None, False)


def star(m, c, r, col, t=0.0, core=WHITE):
    for k, d in enumerate(((1, 0, 0), (0, 1, 0), (0, 0, 1))):
        m.gem(c, d, r * .22, r * 2.0, col, t, False)
    m.gem(c, UP, r * .34, r * .8, core, t * 2, False)


def burst(m, c, age, size, cols, n=14, up=.4):
    """shards thrown from a point, age 0..1"""
    if not 0 < age < 1: return
    for i in range(n):
        a = tau * i / n + rnd(i, 1); el = -.1 + 1.2 * rnd(i, 2) * up; d = V(cos(a) * cos(el), abs(sin(el)) + .05, sin(a) * cos(el))
        p = V(c) + d * size * out(age) * (.6 + .7 * rnd(i, 3)); s = (1 - age) * (.5 + rnd(i, 4))
        m.gem(p, d, .16 * s * size / 3, 1.1 * s * size / 3, cols[i % len(cols)], i, False)


def rock(m, c, r, t):
    c = V(c)
    for i in range(6):
        d = V(rnd(i, 7) - .5, rnd(i, 8) - .5, rnd(i, 9) - .5) * r * 1.1
        ax = V(cos(t * .3 + i), sin(t * .3 + i), .3); x, y, n = basis(ax); h = r * (.42 + .3 * rnd(i, 10))
        m.box(c + d, n * h, x * h * .8, y * h * .9, (ROCK, DARK)[i % 2])
    for i in range(5):
        x, y, n = basis(V(rnd(i, 11) - .5, rnd(i, 12) - .5, rnd(i, 13) - .5)); m.gem(c + n * r * .7, n, r * .16, r * .9, HOT if i % 2 else EMBER, t, False)


def meteor(m, t, spot, start, r, hit, seed=0):
    spot, start = V(spot), V(start); d = P.unit(spot - start)
    open_ = out(t / 5) * (1 - clamp((t - hit + 2) / 4))
    sigil(m, start, d, r * 2.4 * open_, VIO, t + seed, LIL)
    if 3 < t < hit:
        k = ((t - 3) / (hit - 3)) ** 1.6; c = start + (spot - start) * k
        rock(m, c, r * .8, t + seed)
        for i in range(14):                                             # the burning tail
            f = (i + 1) / 14; j = V(rnd(i, t // 2 + seed) - .5, rnd(i, t // 2 + 2) - .5, rnd(i, t // 2 + 3) - .5)
            p = c - d * r * (.8 + 6.0 * f * clamp(k * 2)) + j * r * (.4 + f)
            m.gem(p, -d, r * .34 * (1 - f * .8), r * 2.0 * (1 - f * .5), (HOT, EMBER, FIRE, RED)[min(3, int(f * 4))], i, False)
        m.glow(c, r * 1.6, EMBER, 1.0)
        band(m, spot + (0, .05, 0), UP, r * 2.2 * k, r * 2.4 * k, FIRE, 18)        # where it will land
    a = (t - hit) / 12.0
    if 0 <= a < 1:
        for i, (col, lag) in enumerate(((HOT, 0), (FIRE, .12))):
            g = out(a - lag) * r * (4.6 - i); band(m, spot + (0, .08 + i * .05, 0), UP, g * (.55 + .45 * a), g, col, 22)
        burst(m, spot + (0, .2, 0), a, r * 4.0, (HOT, EMBER, FIRE), 18, 1.0)
        burst(m, spot + (0, .4, 0), a * 1.15, r * 2.6, (ROCK, DARK), 8, 1.0)
        for i in range(7):                                              # pillar of flame
            an = tau * i / 7 + i; h = r * (4.4 - 3.4 * a) * (.6 + .5 * rnd(i, 4)); b = spot + V(cos(an), 0, sin(an)) * r * (.3 + a)
            m.gem(b + (0, h * .5, 0), UP, r * .42 * (1 - a), h, (HOT, EMBER, FIRE)[i % 3], i + t * .2, False)
        m.glow(spot + (0, r, 0), r * 3.4 * (1 - a), HOT, 1.0)


def cast_circle(m, t, col, hot):
    a = out(t / 3) * (1 - clamp((t - 9) / 5)); sigil(m, (0, 1.35, 1.0), FWD, .85 * a, col, t, hot)


def head(t, start=2, end=10): return .9 + 11.1 * clamp((t - start) / (end - start))


def fx_meteor(m, t): meteor(m, t, (0, 0, 12), (-5, 13, 6), 1.0, 17)
def fx_great_meteor(m, t): meteor(m, t, (0, 0, 12), (-3, 17, 4), 2.1, 24, 3)
def fx_twin_meteor(m, t):
    meteor(m, t, (-1.6, 0, 11), (-8, 13, 5), .95, 17); meteor(m, t - 3, (1.6, 0, 13), (8, 14, 7), .95, 17, 9)


def fx_fire(m, t):
    cast_circle(m, t, FIRE, HOT); z = head(t); c = V(0, 1.35, z)
    if 2 <= t < 10:
        m.ball(c, .34, HOT, 1, .8, 3, 10); m.glow(c, .8, EMBER, 1)
        for i in range(12):
            f = (i + 1) / 12; a = t * 1.1 + i * 2.1; p = c + V(cos(a) * .25 * f, sin(a) * .25 * f, -min(z - .9, 3.6) * f)
            m.gem(p, FWD, .2 * (1 - f * .7), .9 * (1 - f * .4), (HOT, EMBER, FIRE, RED)[min(3, int(f * 4))], a, False)
    a = (t - 10) / 8.0
    if 0 <= a < 1:
        burst(m, (0, 1.3, 12), a, 2.8, (HOT, EMBER, FIRE), 16, 1.0); band(m, (0, 1.3, 12), FWD, 1.7 * out(a) * a, 1.7 * out(a), FIRE); m.glow((0, 1.3, 12), 2.2 * (1 - a), EMBER, 1)


def fx_ice(m, t):
    cast_circle(m, t, ICE2, WHITE); z = head(t); c = V(0, 1.35, z)
    if 2 <= t < 10:
        for i in range(5):
            a = t * .7 + tau * i / 5; p = c + V(cos(a) * .45, sin(a) * .45, -.5 * (i % 2)); m.gem(p, FWD, .13, 1.0, ICE2, a, True)
        m.gem(c, FWD, .3, 1.9, ICE, t, False); m.glow(c, .7, ICE2, .9)
        for i in range(8): p = V(rnd(i, 1) - .5, rnd(i, 2) - .5, 0) * .5 + c + (0, 0, -min(z - .9, 3.0) * (i + 1) / 8); m.gem(p, UP, .05, .2, WHITE, i, False)
    g, f = out((t - 10) / 3), clamp((t - 19) / 5)
    if t >= 10 and f < 1:
        for i in range(11):                                             # crystals grow out of the ground round the target
            a = tau * i / 11 + rnd(i, 3); r = .35 + 1.3 * rnd(i, 4); h = (.8 + 2.0 * rnd(i, 5) * (1.4 - r)) * g * (1 - f)
            foot = V(cos(a) * r, 0, 12 + sin(a) * r); lean = P.unit((cos(a) * .45, 1, sin(a) * .45))
            m.gem(foot + lean * h * .45, lean, .18 + .12 * rnd(i, 6), h * 1.25, (ICE, ICE2)[i % 2], i, True)
        band(m, (0, .05, 12), UP, 1.9 * g, 2.1 * g, WHITE, 18); m.glow((0, 1.1, 12), 1.6 * (1 - f), ICE, .8)


def jag(m, a, b, w, col, seed, n=9, sway=.55):
    a, b = V(a), V(b); last = a
    for i in range(1, n + 1):
        p = a + (b - a) * i / n
        if i < n: p = p + V(rnd(i, seed) - .5, rnd(i, seed + 1) - .5, rnd(i, seed + 2) - .5) * sway * 2
        m.bar(last, p, w, col, False); last = p
        if i in (3, 6): m.bar(p, p + V(rnd(i, seed + 3) - .5, rnd(i, seed + 4) - .5, .5) * 1.6, w * .45, col, False)


def fx_lightning(m, t):
    cast_circle(m, t, BOLT2, WHITE); s = int(t // 2) * 7
    if 2 <= t < 11:
        jag(m, (0, 1.35, 1.0), (0, 1.3, 12), .09, BOLT, s); jag(m, (0, 1.35, 1.0), (0, 1.3, 12), .03, WHITE, s + 20, 7, .9)
        m.glow((0, 1.35, 1.2), .7, BOLT2, .9)
    a = (t - 7) / 10.0
    if 0 <= a < 1:
        if a < .6: jag(m, (0, 11, 12.5), (0, 0, 12), .2 * (1 - a), BOLT, s + 40, 8, .9); jag(m, (0, 11, 12.5), (0, 0, 12), .07 * (1 - a), WHITE, s + 40, 8, .9)
        band(m, (0, .06, 12), UP, 2.4 * out(a) * (.6 + .4 * a), 2.4 * out(a), BOLT2, 20); burst(m, (0, .3, 12), a, 2.6, (BOLT, WHITE, BOLT2), 12, .8); m.glow((0, 1.2, 12), 2.6 * (1 - a), BOLT, 1)


def fx_light(m, t):
    w = out((t - 3) / 3) * (1 - clamp((t - 11) / 5)); sigil(m, (0, 1.35, 1.0), FWD, 1.25 * out(t / 3) * (1 - clamp((t - 12) / 4)), GOLD, t, WHITE, 8)
    if w > 0:
        a, b = V(0, 1.35, 1.0), V(0, 1.35, 12.4)
        m.bar(a, b, .14 * w, WHITE, False)
        for k in range(4):                                              # the gold sheath turns round the white core
            an = t * .5 + tau * k / 4; o = V(cos(an), sin(an), 0) * .36 * w; m.bar(a + o, b + o, .045 * w, GOLD, False)
        for k in range(4): band(m, (0, 1.35, 2 + ((t * 1.4 + k * 2.7) % 10)), FWD, .55 * w, .68 * w, SUN, 14)
        m.glow(b, 1.8 * w, SUN, 1); m.glow((0, 1.35, 6.5), 1.0 * w, GOLD, .6); star(m, b, 1.2 * w, GOLD, t * .2)


def fx_wind(m, t):
    cast_circle(m, t, LEAF, MINT); z = head(t, 2, 12)
    fade = 1 - clamp((t - 14) / 5)
    if t < 2 or fade <= 0: return
    for k in range(3):                                                  # three ribbons twisting round the path
        for i in range(12):
            q, p = i / 12, (i + 1) / 12
            def at(f): zz = z - f * min(z - .9, 5.0); an = zz * 1.3 + tau * k / 3 - t * .6; r = .25 + .5 * (1 - f); return V(cos(an) * r, 1.35 + sin(an) * r, zz)
            a, b = at(q), at(p); w = V(0, .16 * (1 - q) * fade, 0); m.face([a - w, b - w * .8, b + w * .8, a + w], (MINT, LEAF, MINT)[k], None, False)
    c = V(0, 1.35, z)
    for i in range(3):
        an = t * 1.3 + tau * i / 3; band(m, c + V(0, 0, -.3 * i), FWD, .55 - .1 * i, (.8 - .1 * i) * fade, WHITE if i == 0 else LEAF, 7, an, .45)
    for i in range(7):
        an = t * .8 + i; p = c + V(cos(an) * .9, sin(an * 1.3) * .7, -rnd(i, 2) * 2); m.gem(p, (cos(an), sin(an), .5), .09, .3, LEAF, an, False)


def fx_spark(m, t):
    cast_circle(m, t, BLUE, SKY)
    for i in range(5):                                                  # five small stars corkscrew to the target
        q = clamp((t - 2 - i * .7) / 8); z = 1 + 11 * q
        if t < 2 + i * .7: continue
        r = .9 * sin(pi * q); an = q * 7 + tau * i / 5; c = V(cos(an) * r, 1.35 + sin(an) * r, z)
        if q < 1:
            star(m, c, .34, (BLUE, SKY, LIL)[i % 3], t * .3 + i); m.glow(c, .35, BLUE, .8)
            for k in range(1, 5): p = q - k * .045; an2 = p * 7 + tau * i / 5; r2 = .9 * sin(pi * max(0, p)); p > 0 and m.gem((cos(an2) * r2, 1.35 + sin(an2) * r2, 1 + 11 * p), FWD, .06 * (1 - k / 5), .4, SKY, k, False)
    a = (t - 13) / 7.0
    if 0 <= a < 1: burst(m, (0, 1.3, 12), a, 2.2, (BLUE, SKY, WHITE), 14, 1.0); star(m, (0, 1.3, 12), 1.4 * (1 - a), SKY, t * .2); m.glow((0, 1.3, 12), 1.6 * (1 - a), BLUE, 1)


def life(t, n, fade=6): return out(t / 4) * (1 - clamp((t - (n - fade)) / fade))


def fx_veil(m, t):
    a = life(t, 40)
    sigil(m, (0, .06, 0), UP, 1.7 * a, VIO, t, LIL)
    for i in range(14):                                                 # stars on three tilted orbits make a dome
        k = i % 3; an = t * (.16 + .03 * k) + tau * i / 14 * 3; r = 1.5 - .2 * k
        c = V(cos(an) * r, 1.0 + k * .45 + sin(an + k * 2) * .35, sin(an) * r)
        star(m, c, (.2 + .08 * (i % 2)) * a, (LIL, SKY, VIO)[k], t * .2 + i)
        for j in (1, 2, 3): an2 = an - j * .16; m.gem((cos(an2) * r, 1.0 + k * .45 + sin(an2 + k * 2) * .35, sin(an2) * r), (-sin(an2), 0, cos(an2)), .05 * a * (1 - j / 4), .35, (LIL, SKY, VIO)[k], j, False)
    m.glow((0, 1.2, 0), 1.3 * a, VIO, .35)


def fx_mana_ring(m, t):
    a = life(t, 48)
    sigil(m, (0, .06, 0), UP, 2.3 * a, BLUE, t, SKY, 8)
    for k in range(3):
        h = ((t * .06 + k / 3) % 1); band(m, (0, .1 + 2.2 * h, 0), UP, (1.25 - .5 * h) * a, (1.38 - .5 * h) * a, SKY if k else WHITE, 20)
    for i in range(14):
        an = tau * i / 14 + t * .05; h = (t * .05 + rnd(i, 2)) % 1; p = V(cos(an) * 1.9, 2.6 * h, sin(an) * 1.9)
        m.gem(p, UP, .07 * a * (1 - h), .55 * a, (BLUE, SKY, WHITE)[i % 3], i, False)
    m.glow((0, .5, 0), 1.6 * a, BLUE, .5)


def fx_store(m, t):
    a = life(t, 44)
    for i in range(12):                                                 # motes of mana drawn in from all round
        q = ((t * .065 + i / 12) % 1); an = tau * i / 12 * 5 + q * 3; r = 3.0 * (1 - q) ** 1.3 + .25
        c = V(cos(an) * r, 1.15 + (rnd(i, 3) - .5) * 2.2 * (1 - q), sin(an) * r)
        m.ball(c, .11 * a, (LIL, VIO, SKY)[i % 3], 1, .9, 2, 6); m.bar(c, c + P.unit((c[0], c[1] - 1.15, c[2])) * .7 * (1 - q), .025 * a, VIO, False)
    g = out(t / 30)
    for k, ax in enumerate(((0, 1, .25), (1, .3, 0), (.2, .4, 1))):
        band(m, (0, 1.15, 0), ax, (.7 + .1 * k) * a, (.79 + .1 * k) * a, (LIL, VIO, DEEP)[k], 18, t * (.2 + .05 * k))
    m.glow((0, 1.15, 0), (.5 + .9 * g) * a, VIO, .8); sigil(m, (0, .06, 0), UP, 1.4 * a, DEEP, -t, LIL, 5)


def fx_mind(m, t):
    a = life(t, 36)
    sigil(m, (0, 2.55, 0), UP, 1.0 * a, VIO, t * 2, WHITE, 5)
    c = V(0, 2.55, 0)
    m.gem(c, UP, .17 * a, .8 * a, WHITE, t * .2, False); band(m, c, FWD, .3 * a, .37 * a, LIL, 14)
    for i in range(8):
        an = tau * i / 8 + t * .1; d = V(cos(an), 0, sin(an)); h = 2.6 - ((t * .12 + i / 8) % 1) * 2.4
        m.gem(d * .75 + (0, h, 0), UP, .045 * a, .9 * a, (LIL, VIO)[i % 2], i, False)
    for k in (0, 1): band(m, (0, 1.9 - 1.5 * ((t * .07 + k / 2) % 1), 0), UP, .66 * a, .72 * a, LIL, 16)
    m.glow(c, .9 * a, VIO, .7)


def fx_abyss(m, t):
    a = life(t, 40, 7); c = V(0, 1.6, 5)
    if a <= 0: return
    r = 1.25 * a
    m.ball(c, r, VOID, 1, 1, 4, 14)
    for k, (col, ax) in enumerate(((LIL, (.35, 1, -.45)), (VIO, (-.25, 1, -.3)), (DEEP, (.1, 1, -.6)))):
        for i in range(3): band(m, c, ax, r * (1.25 + .32 * k), r * (1.42 + .32 * k), col, 7, t * (.35 - .08 * k) + tau * i / 3, .24)
    for i in range(16):                                                 # what it swallows
        q = (t * .07 + rnd(i, 1)) % 1; an = tau * rnd(i, 2) + q * 6; rr = r * 3.2 * (1 - q) + r * .8
        p = c + V(cos(an) * rr, (rnd(i, 3) - .5) * 2.4 * (1 - q), sin(an) * rr * .7); d = P.unit(c - p)
        m.gem(p, d, .09 * a * (1 - q * .5), .8 * a, (LIL, VIO, DEEP, ROCK)[i % 4], i, False)
    sigil(m, (0, .06, 5), UP, 2.6 * a, DEEP, -t * 1.5, VIO, 7); m.glow(c, r * 1.5, DEEP, .8)
    end = (t - 31) / 9
    if 0 <= end < 1: burst(m, c, end, 3.6, (LIL, VIO, WHITE), 16, 1.2)


def fx_chain(m, t):
    cast_circle(m, t, VIO, LIL); z = head(t, 2, 9); fade = 1 - clamp((t - 16) / 5)
    if t < 2 or fade <= 0: return
    n = int((z - 1) / .55)
    for i in range(n):
        zz = 1 + i * .55; c = V(sin(zz * .9 + t * .5) * .16, 1.35 + cos(zz * .7 - t * .4) * .14, zz)
        ax = (0, 1, 0) if i % 2 else (1, 0, 0); x, y, nn = basis(ax); w, h = V(0, 0, .34 * fade), (V(.2, 0, 0) if i % 2 else V(0, .2, 0)) * fade
        m.bar(c - w + h, c + w + h, .045 * fade, LIL, False); m.bar(c - w - h, c + w - h, .045 * fade, VIO, False); m.bar(c - w - h, c - w + h, .045 * fade, VIO, False); m.bar(c + w - h, c + w + h, .045 * fade, LIL, False)
    m.gem((0, 1.35, z + .4), FWD, .26 * fade, 1.1 * fade, WHITE, t, False); m.glow((0, 1.35, z), .8 * fade, VIO, .9)
    b = out((t - 9) / 4)
    if t >= 9:
        for k, ax in enumerate(((0, 1, .2), (1, .35, 0))): band(m, (0, 1.2, 12), ax, 1.05 * b * fade, 1.2 * b * fade, (LIL, VIO)[k], 18, t * .3)
        sigil(m, (0, .06, 12), UP, 1.8 * b * fade, VIO, t, LIL)


# ---------------------------------------------------------------- Dogora: axes, broken ground, red and orange fighting spirit, the Fire God's white flame
STEEL, STEEL2, WOOD, BLOOD, BLOOD2, ORANGE, ASH = 0xFFD8DCE8, 0xFF8890A8, 0xFF6A4028, 0xFFD81820, 0xFF780810, 0xFFFF7A18, 0xFF8A807A


def slash(m, c, u, v, r, width, a0, a1, col, edge=WHITE, segs=12):
    """a crescent from angle a0 to a1 in the plane (u, v): thick in the middle, sharp at both ends"""
    if a1 - a0 < .05 or width <= .01: return
    c, u, v = V(c), V(P.unit(u)), V(P.unit(v))
    at = lambda a, k: c + (u * cos(a) + v * sin(a)) * k
    for i in range(segs):
        p, q = i / segs, (i + 1) / segs; a, b = a0 + (a1 - a0) * p, a0 + (a1 - a0) * q; wa, wb = width * sin(pi * (.06 + .88 * p)), width * sin(pi * (.06 + .88 * q))
        m.face([at(a, r - wa), at(a, r), at(b, r), at(b, r - wb)], col, None, False)
        m.face([at(a, r), at(a, r + wa * .18), at(b, r + wb * .18), at(b, r)], edge, None, False)


def axe(m, grip, up, side, size, head=STEEL, haft=WOOD):
    """a two-bladed battle axe: grip = the low end of the haft"""
    if size <= .05: return
    g, up, side = V(grip), V(P.unit(up)), V(P.unit(side)); top = g + up * 2.0 * size; out_ = V(np.cross(up, side))
    m.bar(g, top + up * .25 * size, .07 * size, haft)
    for sg in (1, -1):
        s = side * sg
        pts = [top + up * .12 * size, top + s * .75 * size + up * .55 * size, top + s * .98 * size - up * .1 * size, top + s * .6 * size - up * .65 * size]
        for o in (.07, -.07): m.face([p + out_ * o * size for p in pts], head, out_ * o, True)
        m.face([pts[1], pts[1] + s * .12 * size, pts[2] + s * .14 * size, pts[2]], WHITE, None, False); m.face([pts[2], pts[2] + s * .14 * size, pts[3] + s * .08 * size, pts[3]], WHITE, None, False)
    m.gem(top + up * .5 * size, up, .12 * size, .6 * size, head, 0, True)


def cracks(m, c, r, col, n=8, seed=0, w=.09):
    if r <= .2: return
    c = V(c)
    for i in range(n):
        a = tau * i / n + rnd(i, seed); last = c
        for k in (1, 2, 3):
            an = a + (rnd(i, seed + k) - .5) * .6; p = c + V(cos(an), 0, sin(an)) * r * k / 3; d = V(P.unit(p - last)); side = V(-d[2], 0, d[0]) * w * (1.35 - k / 3)
            m.face([last - side, p - side * .5, p + side * .5, last + side], col, None, False); last = p


def debris(m, c, age, r, n=10, seed=0, size=.22):
    if not 0 < age < 1: return
    for i in range(n):
        a = tau * i / n + rnd(i, seed); rr = r * out(age) * (.35 + .65 * rnd(i, seed + 1)); h = (1.2 + 1.8 * rnd(i, seed + 2)) * 4 * age * (1 - age)
        p = V(c) + V(cos(a) * rr, h, sin(a) * rr); x, y, nn = basis(V(cos(age * 7 + i), sin(age * 9 + i), .4)); k = size * (.5 + rnd(i, seed + 3)) * (1 - age * .5)
        m.box(p, nn * k, x * k * .8, y * k, (ROCK, DARK, ASH)[i % 3])


def flames(m, c, r, h, t, n, cols, w=.3):
    if h <= .05: return
    for i in range(n):
        a = tau * i / n + rnd(i, 1) * .5; f = (t * .09 + rnd(i, 2)) % 1; rr = r * (.85 + .3 * rnd(i, 3)) * (1 - f * .25); tall = h * (.45 + .75 * rnd(i, 4)) * (1 - f * .6)
        p = V(c) + V(cos(a) * rr, f * h * .7 + tall * .4, sin(a) * rr)
        m.gem(p, (-cos(a) * .15, 1, -sin(a) * .15), w * (1 - f * .6), tall, cols[i % len(cols)], a + t * .1, False)


def dg_might(m, t):
    a = life(t, 30)
    flames(m, (0, 0, 0), .8, 3.0 * a, t, 18, (ORANGE, HOT, FIRE), .26 * a)
    sigil(m, (0, .06, 0), UP, 1.5 * a, ORANGE, t, HOT, 4)
    for k in (0, 1):
        h = (t * .09 + k / 2) % 1; band(m, (0, .2 + 2.2 * h, 0), UP, (1.1 - .4 * h) * a, (1.24 - .4 * h) * a, HOT, 16)
    m.glow((0, 1.2, 0), 1.5 * a, ORANGE, .6)


def dg_heavy(m, t):
    swing = clamp((t - 2) / 6) ** 1.7; spot = V(0, 0, 3.5)
    if t < 11:
        an = -.5 + 2.2 * swing; up = V(0, cos(an), sin(an))                        # overhead, then down into the ground ahead
        axe(m, V(0, 1.7, 1.0), up, (0, -sin(an), cos(an)), 1.5 * out(t / 3) * (1 - clamp((t - 9) / 2)), STEEL, WOOD)
        if t > 3: slash(m, (0, 1.7, 1.0), (0, 1, 0), (0, 0, 1), 3.3, .7 * (1 - clamp((t - 8) / 3)), -.5 + 2.2 * max(0, swing - .45), -.5 + 2.2 * swing, ORANGE, HOT)
    a = (t - 8) / 9
    if 0 <= a < 1:
        band(m, spot + (0, .07, 0), UP, 2.6 * out(a) * (.55 + .45 * a), 2.6 * out(a), HOT, 20); cracks(m, spot + (0, .05, 0), 2.8 * out(a * 2), ORANGE, 9, 3, .12 * (1 - a))
        debris(m, spot, a, 2.6, 12, 5); burst(m, spot + (0, .2, 0), a, 2.6, (HOT, ORANGE), 10, .9); m.glow(spot + (0, .6, 0), 2.0 * (1 - a), ORANGE, 1)


def dg_cleave(m, t):
    front = 1 + 11 * out((t - 2) / 9); fade = 1 - clamp((t - 16) / 7)
    if t < 2 or fade <= 0: return
    for i in range(14):                                                            # the ground splits and slabs stand up along it
        z = 1 + i * .8
        if z > front: break
        age = clamp((front - z) / 3); x = (rnd(i, 4) - .5) * .5
        for sg in (1, -1):
            h = (.35 + 1.1 * rnd(i, 5 + sg)) * out(age * 2) * fade * (.5 + i / 20)
            lean = V(P.unit((sg * .55, 1, .1))); m.gem(V(x + sg * (.35 + .15 * rnd(i, 7)), 0, z) + lean * h * .45, lean, .24 * fade, h * 1.3, (ROCK, DARK)[(i + sg) % 2], i, True)
        m.face([(x - .2 * fade, .06, z), (x + .2 * fade, .06, z), ((rnd(i + 1, 4) - .5) * .5 + .2 * fade, .06, z + .8), ((rnd(i + 1, 4) - .5) * .5 - .2 * fade, .06, z + .8)], HOT if i % 2 else ORANGE, None, False)
    if t < 13:
        slash(m, (0, 1.0, front - 1.2), (0, 1, 0), (0, 0, 1), 1.6, .65, -.5, 2.0, ORANGE, HOT)
        m.glow((0, .5, front), 1.3, ORANGE, .9)
    debris(m, (0, 0, front), clamp((t - 9) / 12) if t < 21 else 0, 2.2, 8, 11, .18)


def dg_roar(m, t):
    for k in range(3):
        a = (t - 1 - k * 3) / 10
        if 0 <= a < 1:
            r = 1 + 5.5 * out(a)
            band(m, (0, .1 + .12 * k, 0), UP, r - .45 * (1 - a), r, (BLOOD, ORANGE, BLOOD2)[k], 24)
            band(m, (0, 1.5, 0), UP, r * .75 - .12 * (1 - a), r * .75, BLOOD, 20)
    a = life(t, 24)
    for i in range(12):
        an = tau * i / 12; d = V(cos(an), .35, sin(an)); k = 1 + 2.2 * out(t / 7)
        m.gem(V(0, 1.4, 0) + d * k, d, .14 * a, 1.5 * a, (BLOOD, HOT)[i % 2], i, False)
    m.glow((0, 1.6, 0), 1.6 * a, BLOOD, .8)


def dg_blast(m, t):
    a = (t - 3) / 14
    axe(m, (0, 2.9 - 2.4 * clamp(t / 3), 1.2 * clamp(t / 3)), (0, 1 - 1.6 * clamp(t / 3), .6 * clamp(t / 3) + .2), (1, 0, 0), 1.1 * (1 - clamp((t - 5) / 3)))
    if 0 <= a < 1:
        r = 5 * out(a); band(m, (0, .08, 0), UP, r * .8, r, ASH, 26); band(m, (0, .12, 0), UP, r * .45, r * .55, HOT, 20)
        cracks(m, (0, .05, 0), 5 * out(a * 2), ORANGE, 10, 7, .16 * (1 - a))
        for i in range(12):                                                        # the ground thrown up: what was hit goes up with it
            an = tau * i / 12 + .2; h = 3.2 * sin(pi * clamp(a * 1.1)) * (.6 + .5 * rnd(i, 2)); p = V(cos(an), 0, sin(an)) * r * .8
            m.gem(p + (0, h * .5, 0), UP, .3 * (1 - a), h, (ROCK, ASH, DARK)[i % 3], i, True)
        debris(m, (0, 0, 0), a, 5, 14, 3, .3); m.glow((0, .5, 0), 3.2 * (1 - a), HOT, .9)


def dg_slaughter(m, t):
    spot = V(0, 1.2, 3.2)
    for k in range(5):
        a = (t - 1 - k * 2.2) / 5
        if not 0 <= a < 1: continue
        roll = (-.9, .9, -.3, .4, 1.5)[k]; u = V(cos(roll), sin(roll), 0); v = V(-sin(roll) * .6, cos(roll) * .6, .8)
        slash(m, spot, u, v, 1.9 + .12 * k, .62 * (1 - a * a), -.3 + 2.0 * max(0, a - .4), .4 + 2.9 * out(a * 1.5), BLOOD if k < 4 else BLOOD2, HOT if k == 4 else WHITE)
        burst(m, spot + (0, 0, .2), a, 1.5, (BLOOD, BLOOD2), 7, .8)
    if 10 <= t < 18: m.glow(spot, 1.6 * (1 - (t - 10) / 8), BLOOD, 1)


def peerless(m, t, col, edge, fire):
    a = clamp((t - 2) / 8); fade = 1 - clamp((t - 11) / 5)
    if t < 12: axe(m, (1.4 * cos(a * tau - .6), 1.0, 1.4 * sin(a * tau - .6)), (cos(a * tau - .6), .15, sin(a * tau - .6)), UP, 1.2 * out(t / 2) * fade)
    if a > 0:
        for k, (r, w, h) in enumerate(((4.2, 1.3, 1.15), (3.3, .5, 1.45), (4.8, .25, .9))):
            slash(m, (0, h, 0), (1, 0, 0), (0, 0, 1), r * (.8 + .2 * a), w * fade, -.6 + max(0, a * 1.3 - .75) * tau, -.6 + tau * min(1, a * 1.25 + .02), col, edge, 22)
    b = (t - 8) / 9
    if 0 <= b < 1:
        band(m, (0, 1.15, 0), UP, 4.4 + 2 * out(b) - .3 * (1 - b), 4.4 + 2 * out(b), edge, 28); m.glow((0, 1.2, 0), 2.6 * (1 - b), col, .7)
    if fire: flames(m, (0, 0, 0), 3.8, 2.2 * a * fade, t, 26, (ORANGE, HOT, FIRE), .3)


def dg_peerless(m, t): peerless(m, t, SKY, WHITE, False)
def dg_peerless_fire(m, t): peerless(m, t, ORANGE, HOT, True)


def dg_spirit(m, t):
    a = life(t, 44)
    sigil(m, (0, .06, 0), UP, 1.8 * a, BLOOD, t, HOT, 3)
    flames(m, (0, 0, 0), .75, 2.6 * a, t, 16, (BLOOD, BLOOD2, ORANGE), .22 * a)
    for i in range(8):
        an = tau * i / 8 + t * .09; y = 1.1 + .35 * sin(t * .2 + i * 1.7); d = V(cos(an), 0, sin(an))
        m.gem(d * 1.45 + (0, y, 0), UP, .15 * a, .85 * a, (BLOOD, HOT)[i % 2], an, True)
    m.glow((0, 1.3, 0), 1.2 * a, BLOOD, .55)


def dg_bash(m, t):
    z = 1.0 + 2.2 * out(t / 5); a = 1 - clamp((t - 9) / 4)
    if a > 0:
        c = V(0, 1.3, z); r = 1.0 * a
        hexa = [c + V(cos(tau * i / 6 + pi / 6) * r, sin(tau * i / 6 + pi / 6) * r, 0) for i in range(6)]
        for i in range(6):
            p, q = hexa[i], hexa[(i + 1) % 6]; inner = c + V(0, 0, .28)
            m.face([p, q, inner, inner], (STEEL2, STEEL)[i % 2], None, True); m.bar(p, q, .07 * a, GOLD, False)
        m.gem(c + (0, 0, .35), FWD, .2 * a, .5 * a, GOLD, t, False)
        for i in range(6): p = V(rnd(i, 1) - .5, rnd(i, 2) - .5, 0) * 1.6 + c; m.bar(p + (0, 0, -.5), p + (0, 0, -1.7), .025 * a, SKY, False)
    b = (t - 5) / 8
    if 0 <= b < 1:
        band(m, (0, 1.3, 3.5), FWD, 2.0 * out(b) * (.5 + .5 * b), 2.0 * out(b), WHITE, 18); burst(m, (0, 1.3, 3.5), b, 2.4, (GOLD, WHITE, STEEL), 14, 1.0)
        for i in range(3): star(m, (cos(t * .5 + tau * i / 3) * .6, 2.5, 3.6 + sin(t * .5 + tau * i / 3) * .6), .22 * (1 - b), GOLD, t * .3)
        m.glow((0, 1.3, 3.5), 1.8 * (1 - b), SKY, 1)


def dg_flame(m, t):
    fall_ = clamp(t / 8) ** 2
    if t < 11:
        axe(m, (0, 8 - 8 * fall_, -.5 + 1.0 * fall_), (0, -.55, .25), (1, 0, 0), 2.6 * out(t / 3) * (1 - clamp((t - 9) / 2)), HOT, FIRE)
        flames(m, (0, 7.5 - 7.5 * fall_, .3), .9, 2.6, t, 12, (ORANGE, FIRE, HOT), .3)
        band(m, (0, .07, 0), UP, 5.8 * fall_, 6 * fall_, FIRE, 24)
    a = (t - 8) / 15
    if 0 <= a < 1:
        for k, (col, k2) in enumerate(((HOT, 0), (ORANGE, .1), (RED, .2))):
            r = 6.5 * out(a - k2); band(m, (0, .08 + .06 * k, 0), UP, r * (.55 + .45 * a), r, col, 26)
        for ring_r, n, h in ((1.3, 8, 6.0), (3.0, 12, 3.8), (5.0, 16, 2.4)):
            flames(m, (0, 0, 0), ring_r * (.5 + out(a)), h * sin(pi * clamp(a * .9 + .1)), t, n, (HOT, ORANGE, FIRE, RED), .45 * (1 - a))
        debris(m, (0, 0, 0), a, 6, 12, 9, .28); m.glow((0, 1.8, 0), 4.5 * (1 - a), HOT, 1)


def dg_breaker(m, t):
    a = clamp((t - 2) / 16)
    if t < 6: axe(m, (0, 3 - 2.6 * clamp(t / 4), .9), (0, -.4 - .5 * clamp(t / 4), .5), (1, 0, 0), 1.4)
    if not 0 < a < 1: return
    cracks(m, (0, .06, 0), 8 * out(a * 1.8), HOT, 12, 2, .18 * (1 - a))
    for k in range(3):
        r = 8 * out(a - k * .12); band(m, (0, .1 + .25 * k, 0), UP, r - .5 * (1 - a), r, (ORANGE, HOT, ASH)[k], 30)
    for i in range(12):                                                            # spikes break upward in a ring that runs outward
        an = tau * i / 12; r = 1 + 6.5 * out(a); h = 2.2 * sin(pi * a) * (.6 + .6 * rnd(i, 4)); d = V(cos(an), 0, sin(an))
        m.gem(d * r + (0, h * .4, 0), V(P.unit(d * .5 + V(0, 1, 0))), .32 * (1 - a), h, (ROCK, DARK)[i % 2], i, True)
    debris(m, (0, 0, 0), a, 7, 10, 13, .22); m.glow((0, .6, 0), 3.0 * (1 - a), ORANGE, .9)


def dg_asura(m, t):
    spot = V(0, 1.4, 4.0)
    for k, (roll, start) in enumerate(((-.75, 2), (.75 + pi, 7))):
        a = (t - start) / 9
        if t >= start - 2 and a < .25: axe(m, V((-1.6, 1.6)[k], .9, 2.6), V(((.5, -.5)[k], 1, .5)), (1, 0, .3), 1.3 * clamp((t - start + 2) / 2), HOT, BLOOD2)
        if not 0 <= a < 1: continue
        u = V(cos(roll), sin(roll), 0); v = V(-sin(roll), cos(roll), .35)
        for r, w, col in ((3.0, 1.0, (ORANGE, BLOOD)[k]), (2.3, .35, HOT), (3.6, .2, BLOOD2)):
            slash(m, spot + (0, -.6, 0), u, v, r, w * (1 - a * a), .1 + 1.8 * max(0, a - .5), .3 + 2.8 * out(a * 1.8), col, WHITE, 14)
        burst(m, spot, a, 2.8, (HOT, ORANGE, BLOOD), 12, 1.0); m.glow(spot, 1.8 * (1 - a), ORANGE, 1)
    if 14 <= t < 22: cracks(m, (0, .05, 4), 3.2 * out((t - 14) / 4), HOT, 8, 6, .1 * (1 - (t - 14) / 8))


def dg_hide(m, t):
    a = life(t, 44)
    for row, (y, r, n) in enumerate(((.45, .95, 7), (1.15, 1.05, 8), (1.85, .85, 6))):
        for i in range(n):                                                          # plates of cooling rock with fire between them
            an = tau * i / n + t * (.05 if row % 2 else -.05); d = V(cos(an), 0, sin(an)); side = V(-d[2], 0, d[0]); c = d * r * (1 + 1.4 * (1 - out(t / 7))) + (0, y, 0)
            m.box(c, d * .09 * a, side * .28 * a, V(0, .3, 0) * a, (DARK, ROCK)[i % 2]); m.bar(c + d * .1 - side * .2 * a, c + d * .1 + (0, .18 * a, 0) + side * .15 * a, .028 * a, ORANGE, False)
    for k in range(3): band(m, (0, .1 + k * .95, 0), UP, .85 * a, .95 * a, ORANGE if k != 1 else HOT, 16, t * .1)
    m.glow((0, 1.1, 0), 1.2 * a, FIRE, .6); sigil(m, (0, .06, 0), UP, 1.5 * a, FIRE, t, HOT, 5)


def dg_kagutsuchi(m, t):
    a = life(t, 40)
    flames(m, (0, 0, 0), .7, 4.6 * a, t * 1.3, 22, (SUN, WHITE, GOLD), .28 * a); flames(m, (0, 0, 0), 1.25, 2.4 * a, t, 16, (ORANGE, HOT), .22 * a)
    sigil(m, (0, .06, 0), UP, 2.4 * a, GOLD, t, WHITE, 8)
    for i in range(3): band(m, (0, 2.7, 0), (cos(tau * i / 3) * .35, 1, sin(tau * i / 3) * .35), (.85 + .14 * i) * a, (.93 + .14 * i) * a, (WHITE, GOLD, ORANGE)[i], 18, t * .2)
    m.glow((0, 1.6, 0), 2.2 * a, SUN, .8)


def dg_dual(m, t):
    a = life(t, 30)
    for i in (0, 1):
        an = pi * i + t * .28 * (1 - .5 * out(t / 16)); d = V(cos(an), 0, sin(an)); side = V(-d[2], 0, d[0])
        axe(m, d * 1.5 + (0, .35, 0), V(d * .25 + V(0, 1, 0)), side, 1.0 * a, (HOT, STEEL)[i], (BLOOD2, WOOD)[i])
        slash(m, (0, 1.9, 0), (1, 0, 0), (0, 0, 1), 1.6, .28 * a, an - 2.2, an, (ORANGE, SKY)[i], WHITE, 10)
    sigil(m, (0, .06, 0), UP, 1.6 * a, ORANGE, t, HOT, 4); m.glow((0, 1.4, 0), 1.0 * a, ORANGE, .5)


# ---------------------------------------------------------------- Krena: the Sword Saint. White steel, gold, rose; blades and clean cuts
ROSE, ROSE2, GILT, CREAM, CRIMSON = 0xFFFF7A90, 0xFFD83860, 0xFFFFC840, 0xFFFFF4D0, 0xFFE83030


def sword(m, tip, direction, size, blade=CREAM, trim=GILT, spin=0.0):
    """a long sword whose point is at tip and looks along direction"""
    if size <= .05: return
    t, d = V(tip), V(P.unit(direction)); x, y, _ = basis(d); side = x * cos(spin) + y * sin(spin); flat = V(np.cross(d, side)); g = t - d * 2.0 * size
    for o in (.05, -.05):
        m.face([t, g + side * .2 * size + flat * o * size, g + flat * o * 1.8 * size, g - side * .2 * size + flat * o * size], blade, flat * o, False)
    m.bar(g - side * .5 * size, g + side * .5 * size, .07 * size, trim); m.bar(g, g - d * .55 * size, .055 * size, WOOD); m.gem(g - d * .68 * size, d, .11 * size, .26 * size, ROSE, 0, False)


def kr_limit_(m, t, col, col2):
    a = life(t, 30)
    flames(m, (0, 0, 0), .7, 3.2 * a, t * 1.5, 20, (col, col2, WHITE), .2 * a)
    for k in range(3):                                                             # shackles of light that burst apart
        b = (t - 4 - k * 3) / 9
        if 0 <= b < 1:
            for i in range(3): band(m, (0, .6 + .55 * k, 0), UP, .7 + 2.0 * out(b) - .16 * (1 - b), .7 + 2.0 * out(b), col2, 6, tau * i / 3 + k, .2)
        elif t < 4 + k * 3: band(m, (0, .6 + .55 * k, 0), UP, .62, .76, STEEL, 18, t * .2)
    sigil(m, (0, .06, 0), UP, 1.5 * a, col, t, WHITE, 4); m.glow((0, 1.2, 0), 1.6 * a, col, .65)


def kr_limit(m, t): kr_limit_(m, t, CRIMSON, ROSE)
def kr_limit_gold(m, t): kr_limit_(m, t, GILT, CREAM)


def kr_slash(m, t):
    a = (t - 1) / 7
    if 0 <= a < 1:
        slash(m, (0, 1.1, 1.0), (.85, .5, 0), (0, -.25, 1), 2.4, .55 * (1 - a * a), -.2 + 1.9 * max(0, a - .45), .3 + 2.7 * out(a * 1.6), WHITE, SKY)
        sword(m, V(0, 1.1, 1.0) + V(P.unit((cos(2.7 * out(a) + .2) * .85, cos(2.7 * out(a) + .2) * .5, sin(2.7 * out(a) + .2)))) * 2.4, (cos(2.7 * out(a)) * .85, cos(2.7 * out(a)) * .5, sin(2.7 * out(a))), .8 * (1 - clamp((a - .6) / .4)))
    b = (t - 4) / 7
    if 0 <= b < 1: burst(m, (0, 1.2, 3.6), b, 1.6, (WHITE, SKY), 9, 1.0); m.glow((0, 1.2, 3.6), 1.0 * (1 - b), SKY, .9)


def kr_riposte(m, t):
    a = life(t, 30, 5); c = V(0, 1.25, 1.25)
    for i in range(6):                                                             # a mirror guard of light with the sword held across it
        an, bn = tau * i / 6 + pi / 6, tau * (i + 1) / 6 + pi / 6; p, q = c + V(cos(an), sin(an), 0) * 1.05 * a, c + V(cos(bn), sin(bn), 0) * 1.05 * a
        m.bar(p, q, .045 * a, SKY, False); m.bar(c + (p - c) * .62, c + (q - c) * .62, .025 * a, WHITE, False); m.bar(c + (p - c) * .62, p, .02 * a, SKY, False)
    sword(m, c + V(-1.0, .55, .15) * a, (-1, .55, 0), .95 * a)
    k = (t * .06) % 1; x = -1 + 2 * k; m.face([c + (x - .12, .8, .05), c + (x + .08, .8, .05), c + (x - .12, -.8, .05), c + (x - .32, -.8, .05)], WHITE, None, False) if a > .9 else None
    m.glow(c, 1.1 * a, SKY, .35)


def kr_step(m, t):
    fade = 1 - clamp((t - 8) / 5)
    if fade <= 0: return
    front = out(t / 7)
    for i in range(14):                                                            # wind left behind her, the way she came
        x, y = (rnd(i, 1) - .5) * 1.8, .25 + 1.6 * rnd(i, 2); z = -.5 - 6.5 * rnd(i, 3) * front; ln = (.6 + 1.6 * rnd(i, 4)) * fade
        m.gem((x, y, z), FWD, .05 * fade, ln, (MINT, WHITE, LEAF)[i % 3], i, False)
    for k in range(3):
        z = -1.2 - k * 1.9; band(m, (0, 1.0, z), FWD, (.55 + .25 * k + .06 * t) - .12 * fade, .55 + .25 * k + .06 * t, MINT, 12, t * .4 + k, .7) if front * 6.5 > -z - 1 else None


def kr_true(m, t):
    a = (t - 1) / 9
    if 0 <= a < 1:
        for r, w, col, lift in ((3.0, .95, CREAM, 0), (2.3, .3, GILT, .12), (3.55, .16, WHITE, -.1)):
            slash(m, (0, 1.15 + lift, 0), (1, 0, 0), (0, 0, 1), r * (.75 + .25 * out(a)), w * (1 - a * a), .1 + 2.4 * max(0, a - .5), .35 + 2.6 * out(a * 1.8), col, WHITE, 18)
        burst(m, (0, 1.15, 3.0), a, 2.0, (CREAM, GILT), 10, .8); m.glow((0, 1.15, 2.4), 1.6 * (1 - a), GILT, .7)


def kr_flying(m, t):
    z = 1.5 + 11 * clamp((t - 2) / 9); fade = 1 - clamp((t - 13) / 5)
    if t < 2 or fade <= 0: return
    sword(m, (0, 1.3, z + 1.2), FWD, 1.25 * fade, CREAM, GILT, t * .9)
    for k in (-1, 1):
        for i in range(10):
            q = i / 10; p = V(k * (.3 + .35 * sin(q * 6 + t)), 1.3 + .3 * cos(q * 6 + t) * k, z - q * min(z - 1, 5)); m.gem(p, FWD, .06 * (1 - q) * fade, .8, (GILT, WHITE)[i % 2], i, False)
    band(m, (0, 1.3, z - .8), FWD, .55 * fade, .68 * fade, GILT, 14); m.glow((0, 1.3, z), .9 * fade, GILT, .9)
    b = (t - 11) / 7
    if 0 <= b < 1: burst(m, (0, 1.3, 12.5), b, 2.4, (CREAM, GILT, WHITE), 14, 1.0); star(m, (0, 1.3, 12.5), 1.1 * (1 - b), GILT, t * .3)


def kr_phoenix(m, t):
    front = -11 + 11 * out((t - 1) / 10); fade = 1 - clamp((t - 15) / 7)
    if t < 1 or fade <= 0: return
    body = V(0, 1.35, front)
    sword(m, body + (0, 0, 1.3), FWD, 1.0 * fade, HOT, ORANGE)
    for sg in (1, -1):                                                             # wings of fire from the charge, feather by feather
        for i in range(7):
            flap = sin(t * .7 - i * .25) * .35; span = .55 + i * .42
            root = body + V(sg * span * .55, .15 + flap * i * .12, -.25 * i); d = V(P.unit((sg * 1, flap, -.75)))
            m.gem(root + d * .5, d, .17 * fade * (1 - i * .06), (1.7 - i * .08) * fade, (HOT, ORANGE, FIRE, RED)[min(3, i // 2)], i, False)
    for i in range(14):
        q = (i + 1) / 14; p = V((rnd(i, t // 2) - .5) * .8, 1.2 + (rnd(i, t // 2 + 1) - .5) * .7, front - q * min(front + 12, 7)); m.gem(p, FWD, .2 * (1 - q) * fade, 1.1, (HOT, ORANGE, RED)[i % 3], i, False)
    m.glow(body, 1.5 * fade, ORANGE, 1); cracks(m, (0, .05, front - 2), 1.6 * fade, ORANGE, 6, 2, .07)


def kr_healing(m, t):
    a = life(t, 26)
    sword(m, (0, 2.2 + .25 * sin(t * .3), 0), (0, 1, 0), .9 * a, MINT, GILT, t * .15)
    sigil(m, (0, .06, 0), UP, 1.5 * a, LEAF, t, MINT, 6)
    for i in range(10):
        an = tau * i / 10 + t * .12; h = (t * .05 + rnd(i, 2)) % 1; p = V(cos(an) * .9, 2.4 * h, sin(an) * .9); k = .13 * a * (1 - h)
        m.bar(p - (k, 0, 0), p + (k, 0, 0), k * .3, MINT, False); m.bar(p - (0, k, 0), p + (0, k, 0), k * .3, WHITE, False)
    band(m, (0, 2.75, 0), UP, .5 * a, .62 * a, MINT, 18); m.glow((0, 1.3, 0), 1.3 * a, LEAF, .5)


def kr_overlord(m, t):
    q = clamp((t - 3) / 6) ** 1.8; fade = 1 - clamp((t - 17) / 5)
    if fade <= 0: return
    if t < 11:
        an = -.55 + 2.15 * q; d = V(0, cos(an), sin(an)); sword(m, V(0, 1.6, .7) + d * 4.6 * out(t / 3), d, 2.3 * out(t / 3) * (1 - clamp((t - 9) / 2)), CREAM, GILT, pi / 2)
    if 4 <= t < 13: slash(m, (0, 1.6, .7), (0, 1, 0), (0, 0, 1), 4.0, 1.2 * (1 - clamp((t - 9) / 4)), -.55 + 2.15 * max(0, q - .5), -.45 + 2.15 * q, GILT, WHITE, 16)
    b = (t - 9) / 12
    if 0 <= b < 1:
        for i in range(9):                                                         # the ground splits in a fan of light
            z = .8 + i * .42
            for sg in (-1, 0, 1):
                x = sg * z * .55; h = (1.8 - i * .1) * sin(pi * clamp(b * 1.3)) * (.5 + .5 * rnd(i, sg + 3))
                h > .05 and m.gem((x, h * .4, z), UP, .14 * (1 - b), h, (GILT, CREAM, WHITE)[(i + sg) % 3], i, False)
        band(m, (0, .08, 3.0), UP, 2.8 * out(b) * (.6 + .4 * b), 2.8 * out(b), GILT, 22); debris(m, (0, 0, 3), b, 2.8, 10, 4, .2); m.glow((0, .8, 3), 2.4 * (1 - b), GILT, 1)


def kr_guard(m, t):
    a = (t - 1) / 5
    if t < 7: sword(m, (0, 1.3, 1.4 + 2.2 * out(a)), FWD, 1.0, STEEL, GILT)
    c = V(0, 1.3, 3.6); b = (t - 4) / 11
    if t < 5:
        for i in range(6):
            an, bn = tau * i / 6, tau * (i + 1) / 6; m.bar(c + (cos(an), sin(an), 0), c + (cos(bn), sin(bn), 0), .05, SKY, False)
    elif 0 <= b < 1:                                                               # their guard shatters into shards
        for i in range(18):
            an = tau * i / 18 + rnd(i, 1); r = .25 + 2.3 * out(b) * (.4 + .6 * rnd(i, 2)); p = c + V(cos(an) * r, sin(an) * r - 1.6 * b * b, (rnd(i, 3) - .5) * 1.4 * b)
            x, y, _ = basis(V(rnd(i, 4) - .5, rnd(i, 5) - .5, .6)); k = .34 * (1 - b)
            m.face([p + x * k, p + y * k * .7, p - x * k * .4, p - x * k * .4], (SKY, WHITE, STEEL)[i % 3], None, False)
        band(m, c, FWD, 1.7 * out(b) * (.6 + .4 * b), 1.7 * out(b), WHITE, 18); m.glow(c, 1.4 * (1 - b), SKY, 1)


def kr_aura(m, t):
    a = life(t, 44)
    for k in range(2):                                                             # two dragon-shaped coils of spirit wind up round her
        last = None
        for i in range(18):
            q = i / 18; an = q * 7 - t * .25 + pi * k; r = 1.15 - .45 * q; p = V(cos(an) * r, .15 + q * 3.0, sin(an) * r)
            if last is not None and q < t / 12: m.gem((p + last) / 2, p - last, (.07 + .12 * q) * a, V(p - last).dot(V(p - last)) ** .5 * 1.7, (CRIMSON, ORANGE)[i % 2], i, True)
            last = p
        head = last
        for sg in (-1, 1): m.gem(head + (sg * .16 * a, .2, 0), (sg * .4, 1, -.2), .06 * a, .65 * a, GILT, 0, False)
        m.gem(head, (-sin(7 - t * .25 + pi * k), .2, cos(7 - t * .25 + pi * k)), .2 * a, .75 * a, CRIMSON, 0, True); m.glow(head, .5 * a, ORANGE, .9)
    sigil(m, (0, .06, 0), UP, 1.9 * a, CRIMSON, t, GILT, 7); m.glow((0, 1.3, 0), 1.3 * a, CRIMSON, .4)


def kr_mount(m, t):
    a = life(t, 20, 5)
    for k in range(3):
        q = (t * .07 + k / 3) % 1; band(m, (0, .1 + 2.0 * q, 0), UP, (1.5 - .6 * q) * a - .1, (1.5 - .6 * q) * a, (CREAM, GILT, WHITE)[k], 18, t * .3 + k, .8)
    for i in range(10):
        an = tau * i / 10 + t * .2; m.gem((cos(an) * 1.1, .2 + (t * .08 + rnd(i, 1)) % 1 * 2.0, sin(an) * 1.1), UP, .05 * a, .5 * a, CREAM, i, False)
    sigil(m, (0, .06, 0), UP, 1.7 * a, GILT, t, CREAM, 3)


def kr_charge(m, t):
    front = -11 + 11 * out((t - 1) / 8); fade = 1 - clamp((t - 11) / 5)
    if t < 1 or fade <= 0: return
    c = V(0, 1.3, front)
    sword(m, c + (0, 0, 1.8), FWD, 1.7 * fade, CREAM, GILT)
    for k in range(4):                                                             # a spear point of force, cones of light behind it
        z = front - k * 1.2; r = .35 + .33 * k
        if z > -11: band(m, (0, 1.3, z), FWD, r - .12 * fade, r, (WHITE, CREAM, GILT, ORANGE)[k], 14, t * .5 * (1 if k % 2 else -1), .85)
    for i in range(14):
        an = tau * rnd(i, 1); r = .5 + 1.2 * rnd(i, 2); z = front - 1 - rnd(i, 3) * min(front + 12, 7); m.gem((cos(an) * r, 1.3 + sin(an) * r, z), FWD, .045 * fade, 1.8 * fade, (CREAM, GILT)[i % 2], i, False)
    m.glow(c, 1.6 * fade, GILT, 1)


def kr_dive(m, t):
    q = clamp((t - 2) / 8) ** 1.7; spot = V(0, 0, 12)
    if t < 12:
        tip = spot + V(0, 1, 0) * (14 * (1 - q) + .2) - V(0, 0, 3) * (1 - q); sword(m, tip, (0, -1, .2), 2.2 * out(t / 3), HOT, ORANGE)
        flames(m, tip + (0, 1.5, -.3), .8, 3.0, t, 14, (ORANGE, FIRE, HOT), .28); m.glow(tip + (0, 1, 0), 1.8, ORANGE, .9)
    band(m, spot + (0, .06, 0), UP, 4.7 * q, 5 * q, FIRE, 24) if t < 10 else None
    a = (t - 10) / 13
    if 0 <= a < 1:
        for k, col in enumerate((HOT, ORANGE, RED)):
            r = 5.5 * out(a - k * .1); band(m, spot + (0, .08 + .06 * k, 0), UP, r * (.55 + .45 * a), r, col, 24)
        flames(m, spot, 1.0 + 2.5 * out(a), 4.5 * sin(pi * clamp(a * .9 + .1)), t, 18, (HOT, ORANGE, FIRE, RED), .45 * (1 - a))
        debris(m, spot, a, 5, 12, 3, .26); burst(m, spot + (0, .5, 0), a, 4, (HOT, ORANGE), 14, 1.0); m.glow(spot + (0, 1.5, 0), 3.5 * (1 - a), HOT, 1)


def kr_dimension(m, t):
    c = V(0, 1.4, 4.5); a = clamp((t - 2) / 4); fade = 1 - clamp((t - 13) / 8)
    if t < 2 or fade <= 0: return
    d = V(P.unit((1, .75, 0))); side = V(-d[1], d[0], 0); ln = 3.6 * out(a); w = .5 * fade * (.4 + .6 * out(clamp((t - 6) / 3)))
    m.face([c - d * ln, c + side * w, c + d * ln, c - side * w], VOID, None, False)                 # space itself opens along the cut
    for sg in (1, -1):
        m.face([c - d * ln, c + side * sg * w, c + side * sg * (w + .09), c - d * ln], LIL, None, False); m.face([c + d * ln, c + side * sg * w, c + side * sg * (w + .09), c + d * ln], LIL, None, False)
    for i in range(12):
        q = rnd(i, 1) * 2 - 1; p = c + d * q * ln + side * (rnd(i, 2) - .5) * 2.4 * (1 - clamp((t - 6) / 9)); m.gem(p, side, .07 * fade, .5 * fade, (LIL, VIO, WHITE)[i % 3], i, False)
    if t < 6: sword(m, c + d * (ln + .3), d, .9)
    for i in range(5): jag(m, c + d * (i - 2) * ln * .4, c + d * (i - 2) * ln * .4 + side * (1.2 if i % 2 else -1.2), .03 * fade, VIO, int(t // 2) + i * 3, 3, .3)
    m.glow(c, 1.8 * fade, VIO, .7)


def kr_karma(m, t):
    a = life(t, 24, 5)
    for k in range(3):                                                             # red after-images of her rushing in
        z = 1.0 + k * 2.2 + 1.5 * out((t - k * 2) / 8); f = clamp((t - k * 2) / 2) * (1 - clamp((t - 8 - k * 3) / 6))
        if f > 0:
            for y, hx, hy in ((1.75, .24, .24), (1.1, .34, .42), (.35, .24, .36)): m.box((0, y, z), (hx * f, 0, 0), (0, hy * f, 0), (0, 0, .2 * f), (ROSE2, CRIMSON, BLOOD2)[2 - k], False)
    b = (t - 9) / 10
    for i in range(4):
        s0 = (t - 8 - i * 1.5) / 6
        if 0 <= s0 < 1:
            roll = (.7, -.8, 1.9, -2.0)[i]; slash(m, (0, 1.2, 7.5), (cos(roll), sin(roll), 0), (-sin(roll) * .5, cos(roll) * .5, .85), 2.3, .5 * (1 - s0 * s0), .1, .4 + 2.8 * out(s0 * 1.6), (ROSE, CRIMSON)[i % 2], WHITE)
    if 0 <= b < 1: burst(m, (0, 1.2, 8), b, 2.6, (ROSE, CRIMSON, WHITE), 14, 1.0); m.glow((0, 1.2, 8), 2.0 * (1 - b), ROSE2, 1)


def kr_wyrm(m, t):
    spot = V(0, 0, 12); a = life(t, 36, 8)
    sigil(m, spot + (0, .07, 0), UP, 4.0 * a, ORANGE, t, HOT, 6)
    rise = out((t - 6) / 12)
    if rise > 0 and a > 0:                                                         # a serpent of fire spirals up out of the circle
        last = None
        for i in range(26):
            q = i / 26 * rise; an = q * 10 + t * .3; r = 1.9 - 1.0 * q; p = spot + V(cos(an) * r, q * 7.0, sin(an) * r)
            if last is not None: m.gem((p + last) / 2, p - last, (.18 + .3 * q) * a, V(p - last).dot(V(p - last)) ** .5 * 1.8, (RED, FIRE, ORANGE)[i % 3], i, True)
            last = p
        for sg in (-1, 1): m.gem(last + (sg * .45, .5, 0), (sg * .5, 1, 0), .13 * a, 1.5 * a, CREAM, 0, False)
        m.gem(last, (0, 1, 0), .6 * a, 1.6 * a, ORANGE, t * .3, True); m.glow(last, 1.8 * a, HOT, 1)
    flames(m, spot, 1.6, 3.0 * a * rise, t, 16, (ORANGE, HOT, FIRE), .34 * a); debris(m, spot, clamp((t - 6) / 18) if 6 < t < 24 else 0, 4, 12, 5, .24)


# ---------------------------------------------------------------- Keel: the Saint. Warm gold, white, herb green; drops, haloes, walls of light
HERB, HERB2, PETAL = 0xFF50C868, 0xFF2E8A48, 0xFFFFB8D0


def drop(m, c, k, col=GOLD):
    if k <= .03: return
    c = V(c); m.gem(c + (0, .28 * k, 0), UP, .17 * k, .8 * k, col, 0, False); m.ball(c, .17 * k, col, 1, .9, 3, 8); m.glow(c, .55 * k, col, .8)


def cross(m, c, k, col=WHITE, th=.2):
    c = V(c)
    m.gem(c, UP, th * k, 2.2 * k, col, 0, False); m.gem(c + (0, .3 * k, 0), (1, 0, 0), th * k, 1.4 * k, col, 0, False)


def halo(m, c, r, a, col=GILT):
    band(m, c, UP, r * .82 * a, r * a, col, 20); band(m, c, UP, r * 1.12 * a, r * 1.18 * a, CREAM, 20)


def motes(m, t, n, r, h, cols, a, size=.09, speed=.045):
    for i in range(n):
        an = tau * rnd(i, 1) + t * .03; rr = r * (.25 + .75 * rnd(i, 2)); y = ((t * speed + rnd(i, 3)) % 1)
        m.gem((cos(an) * rr, h * y, sin(an) * rr), UP, size * a * (1 - y), size * 5 * a * (1 - y * .5), cols[i % len(cols)], an, False)


def wings(m, c, k, t, col=CREAM, col2=GILT):
    c = V(c)
    for sg in (1, -1):
        for i in range(7):
            lift = .75 - i * .22 + .08 * sin(t * .2); d = V(P.unit((sg, lift, -.15))); root = c + V(sg * .25, .35 - i * .12, -.35)
            m.gem(root + d * (1.0 - i * .06) * k, d, .15 * k, (2.0 - i * .14) * k, (col, col2)[i % 2], i, False)


def ke_tear(m, t):
    a = life(t, 30); y = 3.6 - 2.4 * clamp(t / 10) ** 2
    if t < 11: drop(m, (0, y, 0), 1.2)
    b = (t - 10) / 14
    if 0 <= b < 1:
        for k in range(3):
            q = clamp(b - k * .15); band(m, (0, .08, 0), UP, 2.2 * out(q) - .2 * (1 - q), 2.2 * out(q), (GILT, CREAM, GILT)[k], 22) if q > 0 else None
        burst(m, (0, 1.2, 0), b, 1.6, (GILT, CREAM), 10, 1.0); m.glow((0, 1.2, 0), 1.8 * (1 - b), GILT, .9)
    motes(m, t, 12, 1.1, 2.4, (GILT, CREAM), a)


def ke_drops(m, t):
    a = life(t, 44)
    for i in range(5):
        an = tau * i / 5 + t * .08; fall_ = clamp((t - i * 1.5) / 14)
        if fall_ < 1: drop(m, (cos(an) * 1.3 * (1 - fall_ * .7), 4.2 - 3.0 * fall_ ** 2, sin(an) * 1.3 * (1 - fall_ * .7)), a)
    g = life(t - 12, 32)
    if g > 0:
        halo(m, (0, 2.8, 0), .8, g); wings(m, (0, 1.2, 0), g, t); flames(m, (0, 0, 0), .8, 2.6 * g, t, 12, (CREAM, GILT, SUN), .18 * g); m.glow((0, 1.3, 0), 2.0 * g, SUN, .7)
    sigil(m, (0, .06, 0), UP, 2.0 * a, GILT, t, CREAM, 6)


def ke_dawn(m, t):
    a = life(t, 26); c = V(0, 2.4 + .5 * out(t / 12), -.6)
    band(m, c, FWD, .45 * a, .62 * a, ORANGE, 12, 0, .5); band(m, c, FWD, 0.0, .42 * a, GILT, 10, 0, .5) if a > .1 else None
    for i in range(7):
        an = pi * (i + .5) / 7; d = V(cos(an), sin(an), 0); m.gem(c + d * (1.0 + .12 * sin(t * .5 + i)) * a, d, .07 * a, .7 * a, (GILT, CREAM)[i % 2], 0, False)
    motes(m, t, 14, .9, 2.0, (CREAM, GILT, PETAL), a); m.glow(c, 1.2 * a, GILT, .7); band(m, (0, .06, 0), UP, .9 * a, 1.0 * a, GILT, 20)


def ke_heal(m, t):
    a = life(t, 26)
    for i in range(7):
        an = tau * i / 7 + t * .09; y = (t * .055 + rnd(i, 2)) % 1; cross(m, (cos(an) * .95, .3 + 2.2 * y, sin(an) * .95), .24 * a * (1 - y * .6), (MINT, GILT, WHITE)[i % 3], .22)
    sigil(m, (0, .06, 0), UP, 1.4 * a, HERB, t, MINT, 4); m.glow((0, 1.2, 0), 1.4 * a, LEAF, .55)


def ke_purify(m, t):
    a = life(t, 24, 5)
    for k in range(3):
        y = (t * .08 + k / 3) % 1; band(m, (0, .1 + 2.4 * y, 0), UP, (1.05 - .15 * y) * a - .09, (1.05 - .15 * y) * a, (WHITE, SKY, CREAM)[k], 22)
    for i in range(10):                                                            # what clings to them is pushed off and fades
        q = clamp((t - rnd(i, 1) * 8) / 14); an = tau * i / 10
        if 0 < q < 1: m.gem((cos(an) * (.4 + 2.0 * q), .4 + 1.6 * rnd(i, 2) + q * .5, sin(an) * (.4 + 2.0 * q)), (cos(an), .4, sin(an)), .12 * (1 - q), .4, (VOID, DEEP)[i % 2], i, False)
    motes(m, t, 12, .8, 2.6, (WHITE, SKY), a, .06, .07); m.glow((0, 1.2, 0), 1.2 * a, SKY, .45)


def ke_cleanse(m, t):
    a = (t - 2) / 20
    if 0 <= a < 1:
        r = 12 * out(a); band(m, (0, .1, 0), UP, r - .9 * (1 - a), r, WHITE, 36); band(m, (0, .5, 0), UP, r * .9 - .3 * (1 - a), r * .9, SKY, 32)
        for i in range(24):
            an = tau * i / 24; m.gem((cos(an) * r * .96, .3 + 1.6 * sin(pi * a), sin(an) * r * .96), UP, .14 * (1 - a), 1.1 * (1 - a), (WHITE, CREAM)[i % 2], an, False)
    k = life(t, 24, 6); cross(m, (0, 3.0, 0), .75 * k, WHITE); m.glow((0, 3.0, 0), 1.8 * k, SKY, .8); motes(m, t, 14, 2.5, 2.6, (WHITE, SKY), k)


def dome(m, r, a, t, col, col2, ribs=10):
    if a <= .03: return
    for i in range(ribs):
        an = tau * i / ribs + t * .02; last = V(cos(an) * r * a, .05, sin(an) * r * a)
        for k in (1, 2, 3, 4):
            el = pi / 2 * k / 4; p = V(cos(an) * cos(el) * r * a, sin(el) * r * a * 1.05 + .05, sin(an) * cos(el) * r * a); m.bar(last, p, .035, col, False); last = p
    for el in (.0, .5, 1.0): band(m, (0, sin(el) * r * a * 1.05 + .06, 0), UP, cos(el) * r * a - .07, cos(el) * r * a, col2, 20)


def ke_sanctuary(m, t):
    a = life(t, 48, 8); dome(m, 2.2, out(t / 9) * (1 - clamp((t - 40) / 8)), t, GILT, CREAM)
    sigil(m, (0, .06, 0), UP, 2.3 * a, GILT, t, CREAM, 8); halo(m, (0, 2.75, 0), .5, a); motes(m, t, 14, 1.8, 2.2, (CREAM, GILT), a); m.glow((0, 1.2, 0), 2.0 * a, GILT, .35)


def ke_wall(m, t):
    a = life(t, 48, 8); up = out(t / 8)
    for i in range(8):                                                             # eight panes of light stand up round her
        an = tau * i / 8 + t * .015; d = V(cos(an), 0, sin(an)); side = V(-d[2], 0, d[0]); c = d * 2.0; h = 2.3 * up * (1 - clamp((t - 40) / 8)); w = .62
        if h < .1: continue
        pts = [c - side * w, c + side * w, c + side * w + V(0, h * .82, 0), c + V(0, h, 0), c - side * w + V(0, h * .82, 0)]
        for p, q in zip(pts, pts[1:] + pts[:1]): m.bar(p, q, .045, GILT, False)
        cross(m, c + (0, h * .5, 0), .3 * a, CREAM, .2)
    band(m, (0, .08, 0), UP, 1.9 * a, 2.15 * a, GILT, 32); m.glow((0, 1.1, 0), 2.2 * a, GILT, .3)


def pillar(m, c, t, start, r, h, col, col2):
    q = (t - start) / 11
    if not 0 <= q < 1: return
    c = V(c); w = r * (1 - q) * (1 if q > .1 else q * 10); top = h * (1 - out(q * 3))
    m.bar(c + (0, top, 0), c + (0, h, 0), w * .55, WHITE, False)
    for i in range(4):
        an = tau * i / 4 + t * .4; o = V(cos(an), 0, sin(an)) * w; m.bar(c + o + (0, top, 0), c + o + (0, h, 0), w * .12, col, False)
    if q > .3: band(m, c + (0, .08, 0), UP, r * 3.2 * out(q), r * 3.8 * out(q), col2, 16); m.glow(c + (0, .8, 0), r * 3 * (1 - q), col, .9)


def ke_smite(m, t):
    pillar(m, (0, 0, 0), t, 6, .8, 9, SUN, GILT)
    for i in range(6):
        an = tau * i / 6; pillar(m, (cos(an) * 4.6, 0, sin(an) * 4.6), t, 1 + i * 1.1, .42, 7, GILT, CREAM)
    a = (t - 8) / 12
    if 0 <= a < 1: band(m, (0, .1, 0), UP, 6 * out(a) - .6 * (1 - a), 6 * out(a), GILT, 30); burst(m, (0, .5, 0), a, 4.0, (SUN, GILT), 14, .9)


def ke_break(m, t):
    a = (t - 2) / 16
    k = life(t, 22, 6); sigil(m, (0, .07, 0), UP, 3.0 * k, CREAM, t * 2, GILT, 4)
    if 0 <= a < 1:
        for arm in range(4):                                                       # a cross of light breaks out of the ground
            d = V(cos(tau * arm / 4), 0, sin(tau * arm / 4))
            for i in range(8):
                z = .8 + i * .7; age = a * 1.8 - i * .09
                if 0 < age < 1: m.gem(d * z + (0, .9 * sin(pi * age), 0), UP, .22 * (1 - age), 2.4 * sin(pi * age), (SUN, GILT, WHITE)[i % 3], i, False)
        r = 6 * out(a); band(m, (0, .1, 0), UP, r - .7 * (1 - a), r, WHITE, 30); burst(m, (0, .8, 0), a, 3.6, (WHITE, GILT, SKY), 14, 1.0)
    cross(m, (0, 3.0, 0), .8 * k, SUN); m.glow((0, 3.0, 0), 1.6 * k, GILT, .9)


def petals(m, t, n, r, h, a, cols=(PETAL, CREAM, MINT)):
    for i in range(n):
        an = tau * rnd(i, 1) + t * .025; rr = r * math.sqrt(rnd(i, 2)); y = h * (1 - ((t * .025 + rnd(i, 3)) % 1))
        x, z = cos(an) * rr, sin(an) * rr; spin = t * .2 + i; u, v = V(cos(spin), .3, sin(spin)) * .13 * a, V(-sin(spin), -.2, cos(spin)) * .07 * a
        p = V(x, y, z); m.face([p + u, p + v, p - u, p - v], cols[i % len(cols)], None, False)


def ke_blessing(m, t):
    a = life(t, 44)
    for k in range(3):
        q = (t - k * 6) / 22
        if 0 <= q < 1: r = 12 * out(q); band(m, (0, .1, 0), UP, r - .6 * (1 - q), r, (HERB, GILT, MINT)[k], 34)
    halo(m, (0, 3.0, 0), .9, a, GILT); petals(m, t, 36, 7, 4.5, a); sigil(m, (0, .06, 0), UP, 2.2 * a, HERB, t, GILT, 6); m.glow((0, 1.5, 0), 1.6 * a, LEAF, .5)


def plant(m, p, k, i, t):
    if k <= .05: return
    p = V(p); h = (.55 + .5 * rnd(i, 4)) * k; m.bar(p, p + (0, h, 0), .025, HERB2, False)
    for j in range(2):
        an = tau * j / 2 + i; d = V(P.unit((cos(an), .45 + .1 * sin(t * .2 + i), sin(an)))); m.gem(p + V(0, h * (.35 + .2 * j), 0) + d * .2 * k, d, .08 * k, .44 * k, (HERB, LEAF)[j % 2], an, True)
    if i % 2: m.gem(p + V(0, h + .12, 0), UP, .15 * k, .3 * k, (PETAL, CREAM, GILT)[i % 3], i, False)


def ke_garden(m, t):
    a = life(t, 48, 8)
    band(m, (0, .07, 0), UP, 7.6 * out(t / 12) * a, 8 * out(t / 12) * a, HERB, 40); sigil(m, (0, .05, 0), UP, 3.0 * a, HERB2, t, MINT, 6)
    for i in range(12):                                                            # the herbs come up from the middle outwards
        an = i * 2.39996; r = .9 + 6.4 * math.sqrt((i + .5) / 12); plant(m, (cos(an) * r, 0, sin(an) * r), out((t - r * 1.3) / 8) * a, i, t)
    petals(m, t, 14, 6, 3.2, a, (MINT, CREAM, GILT)); m.glow((0, 1.0, 0), 2.4 * a, LEAF, .4)


def ke_cure(m, t):
    a = life(t, 36, 8); c = V(0, 5.0, 0)
    cross(m, c, 1.5 * out(t / 7) * a, WHITE, .17); halo(m, c + (0, -.2, 0), 1.6, out(t / 7) * a); m.glow(c, 3.0 * a, SUN, .8)
    for i in range(44):                                                            # healing rain
        an = tau * rnd(i, 1); r = 9 * math.sqrt(rnd(i, 2)); y = 4.6 * (1 - ((t * .07 + rnd(i, 3)) % 1))
        if t > 6: m.gem((cos(an) * r, y, sin(an) * r), UP, .05 * a, .65 * a, (WHITE, CREAM, MINT)[i % 3], 0, False)
    q = (t - 8) / 20
    if 0 <= q < 1: band(m, (0, .1, 0), UP, 11 * out(q) - .8 * (1 - q), 11 * out(q), CREAM, 34)


def ke_prayer(m, t):
    a = life(t, 48, 10)
    pillar(m, (0, 0, -.2), t * .5, 0, .55, 10, SUN, GILT)
    wings(m, (0, 1.5, 0), 1.6 * out(t / 14) * a, t, WHITE, CREAM); halo(m, (0, 3.1, 0), .8, a)
    sigil(m, (0, .06, 0), UP, 3.2 * a, GILT, t * .6, WHITE, 8); motes(m, t, 26, 3.4, 4.5, (WHITE, GILT), a, .09, .02); m.glow((0, 1.6, 0), 2.6 * a, SUN, .55)


# id: (function, ticks, target z (0 = round the caster), rigid radius round the target, flags)
F = B.FOLLOW
FX = {
    "party_cecile_meteor": (fx_meteor, 30, 12, 99, 0), "party_cecile_great_meteor": (fx_great_meteor, 38, 12, 99, 0), "party_cecile_twin_meteor": (fx_twin_meteor, 33, 12, 99, 0),
    "party_cecile_fire": (fx_fire, 19, 12, 2, 0), "party_cecile_ice": (fx_ice, 25, 12, 2.5, 0), "party_cecile_lightning": (fx_lightning, 18, 12, 3, 0),
    "party_cecile_light": (fx_light, 17, 12, 1.5, 0), "party_cecile_wind": (fx_wind, 20, 12, 1.5, 0), "party_cecile_star_spark": (fx_spark, 21, 12, 2.5, 0),
    "party_cecile_star_veil": (fx_veil, 40, 0, 0, F), "party_cecile_mana_ring": (fx_mana_ring, 48, 0, 0, F), "party_cecile_store": (fx_store, 44, 0, 0, F),
    "party_cecile_mind": (fx_mind, 36, 0, 0, F), "party_cecile_abyss": (fx_abyss, 40, 0, 0, 0), "party_cecile_chain": (fx_chain, 22, 12, 2.5, 0),
    "party_dogora_might": (dg_might, 30, 0, 0, F), "party_dogora_heavy_blow": (dg_heavy, 18, 3.5, 99, 0), "party_dogora_ground_cleave": (dg_cleave, 24, 12, 2, 0),
    "party_dogora_war_roar": (dg_roar, 24, 0, 0, F), "party_dogora_blast_break": (dg_blast, 18, 0, 0, 0), "party_dogora_slaughter": (dg_slaughter, 19, 3.5, 99, 0),
    "party_dogora_peerless_slash": (dg_peerless, 18, 0, 0, F), "party_dogora_peerless_fire": (dg_peerless_fire, 18, 0, 0, F), "party_dogora_fighting_spirit": (dg_spirit, 44, 0, 0, F),
    "party_dogora_shield_bash": (dg_bash, 15, 3.5, 99, 0), "party_dogora_exploding_flame": (dg_flame, 24, 0, 0, 0), "party_dogora_formation_breaker": (dg_breaker, 20, 0, 0, 0),
    "party_dogora_asura_double_hit": (dg_asura, 23, 4, 99, 0), "party_dogora_molten_hide": (dg_hide, 44, 0, 0, F), "party_dogora_kagutsuchi": (dg_kagutsuchi, 40, 0, 0, F),
    "party_dogora_dual_axes": (dg_dual, 30, 0, 0, F),
    "party_krena_limit": (kr_limit, 30, 0, 0, F),
    "party_krena_limit_gold": (kr_limit_gold, 30, 0, 0, F),
    "party_krena_slash": (kr_slash, 12, 0, 0, 0),
    "party_krena_riposte": (kr_riposte, 30, 0, 0, F),
    "party_krena_wind_step": (kr_step, 13, 0, 0, 0),
    "party_krena_true_slash": (kr_true, 11, 0, 0, 0),
    "party_krena_flying_sword": (kr_flying, 19, 12, 2, 0),
    "party_krena_phoenix_break": (kr_phoenix, 22, 0, 0, 0),
    "party_krena_healing_sword": (kr_healing, 26, 0, 0, F),
    "party_krena_overlord_sword": (kr_overlord, 22, 0, 0, 0),
    "party_krena_guard_break": (kr_guard, 15, 0, 0, 0),
    "party_krena_dragon_aura": (kr_aura, 44, 0, 0, F),
    "party_krena_mount_dragon": (kr_mount, 20, 0, 0, F),
    "party_krena_super_charge": (kr_charge, 16, 0, 0, 0),
    "party_krena_rider_dive": (kr_dive, 23, 12, 99, 0),
    "party_krena_dimension_cut": (kr_dimension, 21, 0, 0, 0),
    "party_krena_karma_flight": (kr_karma, 24, 0, 0, 0),
    "party_krena_wyrm_call": (kr_wyrm, 36, 12, 99, 0),
    "party_keel_tear": (ke_tear, 30, 0, 0, F),
    "party_keel_dawn_touch": (ke_dawn, 26, 0, 0, F),
    "party_keel_purify": (ke_purify, 24, 0, 0, F),
    "party_keel_drops": (ke_drops, 44, 0, 0, F),
    "party_keel_heal": (ke_heal, 26, 0, 0, F),
    "party_keel_sanctuary": (ke_sanctuary, 48, 0, 0, F),
    "party_keel_radiant_smite": (ke_smite, 22, 0, 0, 0),
    "party_keel_blessing": (ke_blessing, 44, 0, 0, 0),
    "party_keel_cleanse": (ke_cleanse, 24, 0, 0, 0),
    "party_keel_holy_wall": (ke_wall, 48, 0, 0, F),
    "party_keel_undead_break": (ke_break, 22, 0, 0, 0),
    "party_keel_herb_garden": (ke_garden, 48, 0, 0, 0),
    "party_keel_cure_all": (ke_cure, 36, 0, 0, 0),
    "party_keel_last_prayer": (ke_prayer, 48, 0, 0, F),
}

B.OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse", "party_fx")
B.E = {k: (k, z, rigid, flags) for k, (_, _, z, rigid, flags) in FX.items()}
B.load = lambda path: (lambda k: types.SimpleNamespace(DURATION=FX[k][1], effect=FX[k][0]))(os.path.basename(path))


def preview(hero):
    """the same shapes the file holds, seen from the side and behind, at dusk"""
    rows, peak = [], {}
    for name, (fn, n, z, _, _) in ((k, v) for k, v in FX.items() if hero in k):
        row = Image.new("RGB", (4 * 300, 220))
        for i, q in enumerate((.25, .45, .65, .82)):
            t = int(n * q); far = z or (5 if "abyss" in name else 0)
            tall = "meteor" in name or "exploding" in name
            wide = 17 if any(w in name for w in ("war_roar", "blast_break", "peerless", "exploding", "breaker", "rider_dive", "wyrm", "dimension", "karma", "guard", "overlord", "smite", "blessing", "cleanse", "garden", "cure", "undead", "prayer")) else 0
            view = P.View(300, 220, -62, 12, wide or ((19 if tall else 14) if far else 6.5), (0, 4.5 if tall else 1.4, far * .55 if far != 5 else 4), P.DUSK)
            m = P.Fx(view.eye); fn(m, t); peak[name] = max(peak.get(name, 0), len(m.quads) + len(m.halos))
            view.quad(np.array([(-.3, 0, -.3), (.3, 0, -.3), (.3, 1.8, -.3), (-.3, 1.8, -.3)], float), None, None, 1, "solid", np.tile(V(210, 190, 230, 255), (4, 1)))
            m.draw(view) if hasattr(m, "draw") else None
            row.paste(view.image(), (i * 300, 0))
        d = ImageDraw.Draw(row); d.text((5, 4), name[6:], fill=(255, 255, 255)); rows.append(row)
    sheet = Image.new("RGB", (1200, 220 * len(rows)))
    for i, r in enumerate(rows): sheet.paste(r, (0, 220 * i))
    sheet.save(os.path.join(ROOT, "docs", "previews", "party_fx_" + hero + ".png"))
    print("peak faces:", {k: v for k, v in peak.items()})


if __name__ == "__main__":
    for k in FX: B.bake(k)
    preview("cecile"); preview("dogora"); preview("krena"); preview("keel")

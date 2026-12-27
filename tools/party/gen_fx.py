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


# id: (function, ticks, target z (0 = round the caster), rigid radius round the target, flags)
F = B.FOLLOW
FX = {
    "party_cecile_meteor": (fx_meteor, 30, 12, 99, 0), "party_cecile_great_meteor": (fx_great_meteor, 38, 12, 99, 0), "party_cecile_twin_meteor": (fx_twin_meteor, 33, 12, 99, 0),
    "party_cecile_fire": (fx_fire, 19, 12, 2, 0), "party_cecile_ice": (fx_ice, 25, 12, 2.5, 0), "party_cecile_lightning": (fx_lightning, 18, 12, 3, 0),
    "party_cecile_light": (fx_light, 17, 12, 1.5, 0), "party_cecile_wind": (fx_wind, 20, 12, 1.5, 0), "party_cecile_star_spark": (fx_spark, 21, 12, 2.5, 0),
    "party_cecile_star_veil": (fx_veil, 40, 0, 0, F), "party_cecile_mana_ring": (fx_mana_ring, 48, 0, 0, F), "party_cecile_store": (fx_store, 44, 0, 0, F),
    "party_cecile_mind": (fx_mind, 36, 0, 0, F), "party_cecile_abyss": (fx_abyss, 40, 0, 0, 0), "party_cecile_chain": (fx_chain, 22, 12, 2.5, 0),
}

B.OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse", "party_fx")
B.E = {k: (k, z, rigid, flags) for k, (_, _, z, rigid, flags) in FX.items()}
B.load = lambda path: (lambda k: types.SimpleNamespace(DURATION=FX[k][1], effect=FX[k][0]))(os.path.basename(path))


def preview():
    """the same shapes the file holds, seen from the side and behind, at dusk"""
    rows, peak = [], {}
    for name, (fn, n, z, _, _) in FX.items():
        row = Image.new("RGB", (4 * 300, 220))
        for i, q in enumerate((.25, .45, .65, .82)):
            t = int(n * q); far = z or (5 if "abyss" in name else 0)
            tall = "meteor" in name
            view = P.View(300, 220, -62, 12, (19 if tall else 14) if far else 6.5, (0, 4.5 if tall else 1.4, far * .55 if far != 5 else 4), P.DUSK)
            m = P.Fx(view.eye); fn(m, t); peak[name] = max(peak.get(name, 0), len(m.quads) + len(m.halos))
            view.quad(np.array([(-.3, 0, -.3), (.3, 0, -.3), (.3, 1.8, -.3), (-.3, 1.8, -.3)], float), None, None, 1, "solid", np.tile(V(210, 190, 230, 255), (4, 1)))
            m.draw(view) if hasattr(m, "draw") else None
            row.paste(view.image(), (i * 300, 0))
        d = ImageDraw.Draw(row); d.text((5, 4), name[6:], fill=(255, 255, 255)); rows.append(row)
    sheet = Image.new("RGB", (1200, 220 * len(rows)))
    for i, r in enumerate(rows): sheet.paste(r, (0, 220 * i))
    sheet.save(os.path.join(ROOT, "docs", "previews", "party_fx_cecile.png"))
    print("peak faces:", {k[13:]: v for k, v in peak.items()})


if __name__ == "__main__":
    for k in FX: B.bake(k)
    preview()

"""Parts for the big relic redesign (all_*.py): blades, guards, heads, wings, emblems, sparks. A recipe is a function returning (weapon, length).
y runs from the butt to the tip, -x is the cutting side. PREVIEW ONLY until the owner says yes."""
import contextlib, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.dont_write_bytecode = True
from samples import *
from hammers import face, line, head
from kit import mix

BLACK, WHITE = (0, 0, 0), (255, 255, 255)
hx = lambda v: "%02X%02X%02X" % tuple(int(max(0, min(255, round(x)))) for x in v)
dk = lambda c, t=.6: hx(mix(rgb(c), BLACK, t))
lt = lambda c, t=.5: hx(mix(rgb(c), WHITE, t))
C = lambda c, e=None: pal(dk(c, .68), c, lt(c, .5), e or lt(c, .88))         # a blade palette from one colour
Cn = lambda c, k: c if isinstance(c, dict) else pal(dk(c, .25), lt(c, .1), lt(c, .55), lt(c, .85)) if k < 2.2 else C(c)     # thin strips: no black outline
M = lambda c: (c, lt(c, .6), dk(c, .5))                                      # a metal (body, light, dark)
STEEL, GOLDC, BONE, WOOD, IRONC, SILV = "8E99AE", "D9A93F", "CBBB92", "6B4526", "4A5060", "B4C0D6"

ICON = {
 "star": ["...c...", "...c...", "..cWc..", "ccWWWcc", "..cWc..", "...c...", "...c..."],
 "spark": ["..c..", ".cWc.", "cWWWc", ".cWc.", "..c.."],
 "dot": [".c.", "cWc", ".c."],
 "flame": ["..c..", ".cc..", ".cWc.", "cWWc.", "cWWWc", ".cWc."],
 "snow": ["c..c..c", ".c.c.c.", "..cWc..", "ccWWWcc", "..cWc..", ".c.c.c.", "c..c..c"],
 "bolt": ["...cW", "..cW.", ".cWWc", "..cW.", ".cW..", "cW..."],
 "leaf": ["....c", "..cWc", ".cWc.", "cWc..", "cc..."],
 "drop": ["..c..", "..c..", ".cWc.", "cWccc", "cccccc"[:5], ".ccc."],
 "skull": [".ccccc.", "ccccccc", "cWWcWWc", "cWWcWWc", ".ccWcc.", ".c.c.c."],
 "eye": ["..ccccc..", ".cWWWWWc.", "cWW...WWc", "cWW.c.WWc", "cWW...WWc", ".cWWWWWc.", "..ccccc.."],
 "sun": ["c..c..c", ".c.c.c.", "..WWW..", "ccWWWcc", "..WWW..", ".c.c.c.", "c..c..c"],
 "moon": ["..ccc", ".cWc.", "cWc..", "cWc..", "cWc..", ".cWc.", "..ccc"],
 "cross": ["..c..", "..W..", "cWWWc", "..W..", "..W..", "..c.."],
 "clover": [".cc.cc.", "cWWcWWc", "cWWcWWc", ".cc.cc.", "cWWcWWc", ".cccWc.", "...c.cc"],
 "heart": [".cc.cc.", "cWWcccc", "cWccccc", ".ccccc.", "..ccc..", "...c..."],
 "gear": [".c.c.c.", "ccccccc", ".cW.Wc.", "cc...cc", ".cW.Wc.", "ccccccc", ".c.c.c."],
 "crown": ["c..c..c", "cc.c.cc", "ccccccc", "cWcWcWc", "ccccccc"],
 "note": ["..cccc", "..c..c", "..c..c", ".cc.cc", "cWccWc", "cc.cc."],
 "paw": [".c.c.c.", ".c.c.c.", ".......", "..ccc..", ".cWWWc.", ".ccccc."],
 "feather": ["....c", "...cW", "..cWc", ".cWc.", ".cc..", "c...."],
 "rune": ["c..c", "cW.c", "c.Wc", "c..c", "c..c"],
 "triad": ["...c...", "..cWc..", ".cWWWc.", "...c...", ".c...c.", "cWc.cWc"],
 "wave": ["..cc....", ".cWWc...", "cWc.c..c", "cWWc..cW", "cWWWccWW"],
 "web": ["c..c..c", ".cWWWc.", ".W.c.W.", "cWcccWc", ".W.c.W.", ".cWWWc.", "c..c..c"],
 "petal": [".cc.", "cWWc", "cWWc", ".cc."], "bubble": [".ccc.", "cW..c", "c...c", "c...c", ".ccc."],
 "shard": ["..W..", ".cWc.", ".cWc.", ".ccc.", "..c.."], "x": ["c...c", ".cWc.", "..W..", ".cWc.", "c...c"],
}


def ico(name, c, hi=None): return sprite([r.ljust(max(map(len, ICON[name])), ".") for r in ICON[name]], {"c": c, "W": hi or lt(c, .8)})


# ---------------------------------------------------------------- painting on blades and plates
def both(*fs): return lambda a, g, R: [f(a, g, R) for f in fs if f]


def runes(col, hi=None, step=11):
    def f(a, g, R):
        h, n = a.shape[:2]; m = h // 2
        for c in range(8, int(n * .8), step):
            for dr, dc in (((-1, 0), (0, 0), (1, 0), (-1, 2)), ((-1, 0), (0, 1), (1, 2), (1, 0)), ((-1, 1), (0, 0), (0, 2), (1, 1)))[(c // step) % 3]:
                if 0 <= m + dr < h and c + dc < n: a[m + dr, c + dc, :3] = rgb(hi or lt(col, .6)); g[m + dr, c + dc] = [*rgb(col), 230]
    return f


def veins(col, hi=None, n_=2, amp=.3):
    def f(a, g, R):
        h, n = a.shape[:2]
        for k in range(n_):
            r = h * (.35 + .3 * k / max(1, n_ - 1)) if n_ > 1 else h / 2
            for c in range(4, int(n * .9)):
                r = min(h - 2, max(1, r + (R.random() - .5) * h * amp)); q = int(r)
                a[q, c, :3] = rgb(hi or lt(col, .5)); g[q, c] = [*rgb(col), 220]
                if c % 13 == 0:
                    for e in range(1, max(2, h // 4)):
                        s = q + e * (1 if c % 2 else -1)
                        if 0 <= s < h and c + e < n: a[s, c + e, :3] = rgb(col); g[s, c + e] = [*rgb(col), 170]
    return f


def mid(col, hi=None, a0=.05, a1=.8, th=1):
    def f(a, g, R):
        h, n = a.shape[:2]
        for c in range(int(n * a0), int(n * a1)):
            for r in range(h // 2 - th, h // 2 + 1): a[r, c, :3] = rgb(hi or lt(col, .6)); g[r, c] = [*rgb(col), 235]
    return f


def spots(col, dens=.12, size=2):
    def f(a, g, R):
        h, n = a.shape[:2]; cells = np.random.default_rng(h * 977 + n).random((h // size + 1, n // size + 1)) < dens
        m = cells.repeat(size, 0).repeat(size, 1)[:h, :n]; a[m, :3] = rgb(col); g[m] = [*rgb(col), 120]
    return f


def bars(col, step=12, wid=3, glow=True):
    def f(a, g, R):
        h, n = a.shape[:2]
        for c in range(step // 2, n - 4, step):
            a[1:h - 1, c:c + wid, :3] = rgb(col)
            if glow: g[1:h - 1, c:c + wid] = [*rgb(col), 190]
    return f


def scales(col):
    def f(a, g, R):
        h, n = a.shape[:2]
        for r in range(1, h - 1):
            for c in range(n):
                if (c + (r // 3 % 2) * 3) % 6 == 0 or (r % 3 == 0 and (c + (r // 3 % 2) * 3) % 6 in (1, 5)): a[r, c, :3] = rgb(col)
    return f


def rainbow(sat=.75):
    import colorsys
    def f(a, g, R):
        h, n = a.shape[:2]
        for c in range(n):
            for r in range(h):
                v = colorsys.hsv_to_rgb((c / n * .9 + r * .012) % 1, sat, 1); a[r, c, :3] = [x * 255 * (.8 + .2 * ((c + r) % 5 > 0)) for x in v]; g[r, c] = [*(x * 255 for x in v), 70]
    return f


def fade(c1, start=.5):
    def f(a, g, R):
        h, n = a.shape[:2]
        for c in range(int(n * start), n):
            t = (c / n - start) / (1 - start)
            for r in range(h):
                if (r + c) % 3 / 3 < t + .1: a[r, c, :3] = mix(tuple(a[r, c, :3]), rgb(c1), min(1, t + .2))
    return f


def emblem(name, col, hi=None, x=.5, y=.5, k=3, glow=200):
    """An icon painted flat, k pixels a cell. x along the blade, y across; the icon stands upright (its top toward the tip)."""
    def f(a, g, R):
        im = np.rot90(ico(name, col, hi), -1).repeat(k, 0).repeat(k, 1); h, n = a.shape[:2]; ih, iw = im.shape[:2]
        for r in range(ih):
            for c in range(iw):
                rr, cc = int(h * y - ih / 2 + r), int(n * x - iw / 2 + c)
                if im[r, c, 3] > 0 and 0 <= rr < h and 0 <= cc < n: a[rr, cc, :3] = im[r, c, :3]; g[rr, cc] = [*im[r, c, :3], glow]
    return f


def draw(pts_, col, glow=None, th=2): return lambda a, g, R: line(a, g, pts_, col, glow or col, th)


def frame(col, t=3):
    def f(a, g, R):
        h, n = a.shape[:2]; m = np.zeros((h, n), bool); m[:t] = m[-t:] = True; m[:, :t] = m[:, -t:] = True
        a[m, :3] = rgb(col); a[0, :, :3] = rgb(lt(col, .6)); a[-1, :, :3] = rgb(dk(col, .4))
    return f


# ---------------------------------------------------------------- shapes
PROF = {
 "straight": ((0, 1), (.86, .92), (1, 0)), "taper": ((0, 1), (.7, .66), (1, 0)), "broad": ((0, 1), (.8, 1), (1, 0)), "leaf": ((0, .55), (.2, .6), (.62, 1), (1, 0)),
 "diamond": ((0, .4), (.25, 1), (1, 0)), "falchion": ((0, .5), (.7, 1), (.88, .8), (1, 0)), "petal": ((0, .25), (.45, 1), (1, 0)), "even": ((0, 1), (1, 1)),
 "cut": ((0, 1), (.97, 1), (1, .1)), "horn": ((0, 1), (1, 0)), "spindle": ((0, 0), (.5, 1), (1, 0)), "round": tuple((i / 12, math.sin(math.pi * i / 12) ** .5 if 0 < i < 12 else 0) for i in range(13)),
 "kite": ((0, 0), (.45, .8), (.72, 1), (.93, 1), (1, .8)), "heater": ((0, 0), (.2, .5), (.5, .9), (.75, 1), (1, 1)), "spade": ((0, .3), (.12, 1), (.6, .95), (1, 0)), "tooth": ((0, .8), (.4, 1), (1, 0)),
}


def W(kind, k):
    if callable(kind): return lambda u: k * kind(u)
    if kind == "flame": return lambda u: k * (1 - .55 * u) * (1 + .22 * math.sin(u * 26)) * min(1, (1 - u) * 6)
    if kind == "saw": return lambda u: k * (1 - .38 * ((u * 11) % 1)) * min(1, (1 - u) * 6)
    if kind == "chip": return lambda u: k * (1 - (.4 if int(u * 10) % 4 == 2 else 0)) * min(1, (1 - u) * 5)
    if kind == "steps": return lambda u: k * (1 - .22 * int(u * 4)) * min(1, (1 - u) * 9)
    return pts(*((a, b * k) for a, b in PROF[kind]))


def way(y0, y1, bend=0, wave=0, waves=2, x=0, p=2, n=10):
    return [(x + bend * (i / n) ** p + wave * math.sin(i / n * waves * 2 * math.pi) * min(1, i / n * 3), y0 + (y1 - y0) * i / n) for i in range(n + 1)]


def blade(w, y0, y1, k, c, kind="straight", back=None, bend=0, wave=0, waves=2, glow=None, aura=None, lore=None, mote=None, n=6, edge="ab", th=1.9, hamon=1.6, seg=16, x=0, z=0, part="blade", p=2, kb=None):
    """k = half width. back = another profile for the back edge. mote = (icon, colour)."""
    pa = c if isinstance(c, dict) else C(c)
    if mote: w.mote_scale = 1.1
    hamon = min(hamon, k * .24)                                           # thin blades keep their own colour
    w.blade(way(y0, y1, bend, wave, waves, x, p), W(kind, k), W(back or kind, kb if kb is not None else k), edge=edge, th=th, seg=seg if kind not in ("saw", "chip", "flame") else 34, pal=pa, hamon=hamon,
            glow=glow, aura=aura, lore=lore, motes=n if mote else 0, mote=ico(*mote) if mote else None, z=z, part=part)


def curve(w, pts_, k, c, kind="horn", glow=None, th=1.8, seg=9, hamon=0, edge="", z=0, part="curve", kb=None, lore=None):
    w.blade(pts_, W(kind, k), W(kind, k if kb is None else kb), edge=edge, th=th, seg=seg, pal=Cn(c, k), hamon=hamon, glow=glow, z=z, part=part, lore=lore)


def ring(w, x, y, r, c, t=1.2, glow=None, th=1.4, a0=0, a1=360, z=0, seg=20, part="ring"):
    w.blade([(x + r * math.cos(math.radians(a)), y + r * math.sin(math.radians(a))) for a in np.linspace(a0, a1, 19)], con(t), edge="", th=th, seg=seg, pal=Cn(c, t), hamon=0, glow=glow, z=z, part=part)


def spr(w, x, y, name, c, k=1.0, glow=130, z=0, hi=None):
    im = ico(name, c, hi); at = w.alloc(im, glow_of(im, lambda a: a[..., 3] > 0, c, glow)); h, n = im.shape[:2]
    for s in (1, -1): w.quad("sprite", [np.array((x + n / 2 * k * i, y + h / 2 * k * j, z + .3 * s)) for i, j in ((-1, 1), (1, 1), (1, -1), (-1, -1))], w.rect(at, n, h), np.array((0, 0, s)), 0)


def cross(w, x, y, name, c, k=1.0):
    """A sprite seen from every side: two crossed pictures."""
    im = ico(name, c); at = w.alloc(im, glow_of(im, lambda a: a[..., 3] > 0, c, 130)); h, n = im.shape[:2]; R = w.rect(at, n, h)
    for ax, nn in ((np.array((1, 0, 0)), np.array((0, 0, 1))), (np.array((0, 0, 1)), np.array((1, 0, 0)))):
        for s in (1, -1): w.quad("sprite", [np.array((x, y + h / 2 * k * j, 0)) + ax * (n / 2 * k * i) + nn * .3 * s for i, j in ((-1, 1), (1, 1), (1, -1), (-1, -1))], R, nn * s, 0)


@contextlib.contextmanager
def turning(w, axis=(0, 1, 0), speed=1.4, at=(0, 0, 0)):
    """Everything drawn inside turns about `axis` through `at` in the game (an `orbit` group, `speed` degrees a tick)."""
    a = len(w.q); yield; w.__dict__.setdefault("spins", []).append((a, len(w.q), at, axis, speed))


def about(w, y, rx, ry, name, c, n=5, k=1.0, turn=0):
    with turning(w, at=(0, y, 0)):
        for i in range(n):
            a = 2 * math.pi * i / n + turn; cross(w, rx * math.cos(a), y + ry * math.sin(a), name, c, k)


def shards(w, y, r, c, n=5, size=6, glow=None, a0=0, a1=360, out=1.5):
    for i in range(n):
        a = math.radians(a0 + (a1 - a0) * (i + .5) / n); d = np.array((math.cos(a), math.sin(a)))
        p, q = d * r, d * (r + size * out); curve(w, [(p[0], y + p[1]), (q[0], y + q[1])], size * .32, c, "spindle", glow or c, 1.6, 3, part="shard")


def coil(w, y0, y1, r, c, turns=3, k=2, t=1.3, glow=None, taper=0.0, part="coil"):
    for s in range(k):
        ys = np.linspace(y0, y1, int(turns * 8) + 1); seg = max(4, min(int(turns * 6), 40 // k))
        for z in (1, -1):                                                 # front half and back half, so it really winds round
            w.blade([(r * (1 - taper * (y - y0) / (y1 - y0)) * math.sin((y - y0) / (y1 - y0) * turns * 2 * math.pi + s * 2 * math.pi / k + (0 if z > 0 else math.pi)), y) for y in ys], con(t), edge="", th=.7,
                    seg=seg, pal=Cn(c, t), hamon=0, glow=glow, z=z * r * .62, part=part)


def chain(w, pts_, c, link=5):
    p = np.array(pts_, float); d = np.r_[0, np.cumsum(np.linalg.norm(np.diff(p, axis=0), axis=1))]; n = max(2, int(d[-1] / link))
    for i in range(n):
        t = (i + .5) / n * d[-1]; x, y = np.interp(t, d, p[:, 0]), np.interp(t, d, p[:, 1])
        ring(w, x, y, link * .55, c, .8, th=.9 if i % 2 else 2.2, seg=6, part="chain")


def feathers(w, x, y, s, c, n=5, size=22, a0=10, a1=80, glow=None, t=None, z=0, tip=None):
    """A wing: n feathers fanning from (x, y) to side s, the outer ones longest."""
    for i in range(n):
        a = math.radians(a0 + (a1 - a0) * i / max(1, n - 1)); L = size * (1 - .13 * abs(i - n * .4))
        q = (x + s * L * math.cos(a), y + L * math.sin(a)); m = (x + s * L * .55 * math.cos(a - .12), y + L * .55 * math.sin(a - .12))
        curve(w, [(x, y), m, q], t or max(3.4, size * .17), pal(dk(c, .3), lt(c, .12), lt(c, .7), "FFFFFF"), "petal", glow, 1.3, 6, z=z + (i % 2) * .6, part="wing", lore=fade(tip, .5) if tip else None)


def teeth(w, y0, y1, x, n, size, c, s=-1, up=.4, glow=None, slope=0):
    for i in range(n):
        y = y0 + (y1 - y0) * (i + .5) / n; xx = x * s + slope * s * (i + .5) / n
        curve(w, [(xx, y), (xx + s * size, y + size * up)], size * .34, c, "horn", glow, 1.4, 3, part="tooth")


# ---------------------------------------------------------------- hilts and guards
def hilt(w, wrap, fit=GOLDC, y0=8, y1=40, gem=None, pom="cap", wd=8, skin=None):
    m = M(fit); w.grip(y0, y1, wd, (skin or lt(wrap, .6), wrap if skin is None else dk(skin, .2)), (dk(wrap, .55), wrap, lt(wrap, .35)))
    w.band(y1 - 1, 4, wd + 2, m, d=wd); w.band(y0 - 3, 4, wd + 1.5, m, d=wd)
    y = y0 - 3
    if pom == "gem": w.gem(y - 2.5, wd * .9, gem or fit, lt(gem or fit, .8))
    elif pom == "ball": w.gem(y - 3, wd * 1.1, fit, lt(fit, .7), glow=False)
    elif pom == "ring": ring(w, 0, y - 5, 5, fit, 1.4, th=2)
    elif pom == "spike": curve(w, [(0, y + 1), (0, y - 11)], 3.4, fit, "horn", th=3)
    elif pom == "skull": spr(w, 0, y - 4, "skull", BONE, 1.5, 0)
    elif pom == "claw":
        for s in (1, -1): curve(w, [(s, y), (s * 6, y - 5), (s * 2, y - 11)], 2.2, fit)
        w.gem(y - 5, 5, gem or fit, lt(gem or fit, .8))
    elif pom == "wing": 
        for s in (1, -1): curve(w, [(0, y), (s * 8, y - 9)], 3, fit, "petal")


def guard(w, y, kind, k, c, gem=None, c2=None, glow=None):
    c2 = c2 or c
    if kind == "cross": curve(w, [(-k, y), (0, y), (k, y)], 2.6, c, "even", glow, 3.2, 6, part="guard"); [w.gem(y, 5.5, c2, lt(c2, .6), x=s * k, glow=False) for s in (1, -1)]
    elif kind == "bar": w.band(y - 3, 6, 2 * k, M(c), d=8)
    elif kind == "crescent": curve(w, [(-k, y + k * .55), (-k * .5, y + k * .06), (0, y - 1), (k * .5, y + k * .06), (k, y + k * .55)], 3.4, c, "spindle", glow, 3, 14, part="guard")
    elif kind == "down": curve(w, [(-k, y - k * .5), (-k * .5, y), (0, y + 1), (k * .5, y), (k, y - k * .5)], 3.4, c, "spindle", glow, 3, 14, part="guard")
    elif kind == "horns":
        for s in (1, -1): curve(w, [(s * 2, y), (s * k * .8, y + 1), (s * k, y + k * .55), (s * k * .72, y + k)], 3.6, c, "horn", glow, 2.8, 12, part="guard")
    elif kind == "wings":
        for s in (1, -1): feathers(w, s * 2, y - 1, s, c, 4, k * 1.25, 4, 62, glow, tip=c2 if c2 != c else None)
    elif kind == "curl":
        for s in (1, -1): curve(w, [(s * 2, y)] + [(s * (k * .55 + k * .42 * math.cos(a)), y + k * .3 + k * .42 * math.sin(a)) for a in np.linspace(-1.6, 2.9, 11)], 1.8, c, ((0, 1), (1, .5)) and (lambda u: 1 - .5 * u), glow, 2.4, 18, part="guard")
    elif kind == "star":
        for i in range(8):
            a = math.pi * i / 4; L = k * (1 if i % 2 == 0 else .62); curve(w, [(0, y), (L * math.cos(a), y + L * math.sin(a))], 2.8, c if i % 2 == 0 else c2, "horn", glow, 2.6, 4, part="guard")
    elif kind == "flower":
        for i in range(6):
            a = math.pi * i / 3 + .52; curve(w, [(0, y), (k * math.cos(a), y + k * math.sin(a))], k * .36, c if i % 2 else c2, "round", glow, 5.4, 6, part="guard", z=(i % 2) * .5)
    elif kind == "fan":
        for i in range(7):
            a = math.radians(-20 + 220 * i / 6); curve(w, [(0, y - 2), (k * math.cos(a), y - 2 + k * math.sin(a))], 2.6, c if i % 2 == 0 else c2, "petal", glow, 1.6, 5, part="guard", z=(i % 2) * .5)
    elif kind == "claws":
        for s in (1, -1):
            for d, u in ((1, 1), (.7, -1)): curve(w, [(s * 2, y), (s * k * d, y + u * 3), (s * k * d * .9, y + u * k * .6)], 3, c, "horn", glow, 2.4, 9, part="guard")
    elif kind == "disc": w.band(y - 1.5, 4, 2 * k, M(c), d=2 * k * .8); w.band(y + 2.5, 2, 2 * k * .7, M(c2), d=2 * k * .55)
    elif kind == "ring": ring(w, 0, y, k, c, 1.7, glow, 2.2); w.band(y - 2, 5, 12, M(c2), d=9)
    elif kind == "vine":
        for s in (1, -1):
            curve(w, [(0, y - 2), (s * k * .5, y + 3), (s * k, y - 2), (s * k * 1.1, y + 7)], 1.6, c, "horn", glow, 1.8, 12, part="guard"); curve(w, [(s * k * .5, y + 2), (s * k * .75, y + 11)], 3, c2, "petal", glow, 1.2, 5, part="guard")
    elif kind == "basket":
        curve(w, [(0, y), (-k * .9, y - 4), (-k, y - 18), (-3, y - 36)], 1.6, c, "even", glow, 2, 14, part="guard"); curve(w, [(0, y), (-k * .55, y - 6), (-k * .6, y - 16), (-3, y - 27)], 1.2, c2, "even", glow, 1.6, 10, part="guard"); curve(w, [(-k * .5, y), (k, y)], 2.2, c, "even", glow, 2.6, 5, part="guard")
    elif kind == "skull":
        spr(w, 0, y + 1, "skull", c, 2.4, 0, z=3.4); spr(w, 0, y + 1, "skull", c, 2.4, 0, z=-3.4); w.band(y - 4, 9, 14, M(dk(c, .3)), d=6)
        for s in (1, -1): curve(w, [(s * 6, y), (s * k, y + 3), (s * k * 1.05, y + 13)], 3, c, "horn", glow, 2.4, 9, part="guard")
    elif kind == "gearg":
        ring(w, 0, y, k * .8, c, 2.4, glow, 2.6)
        for i in range(10):
            a = 2 * math.pi * i / 10; curve(w, [(k * .8 * math.cos(a), y + k * .8 * math.sin(a)), (k * 1.12 * math.cos(a), y + k * 1.12 * math.sin(a))], 1.9, c, "even", glow, 2.6, 2, part="guard")
        w.band(y - 3, 6, 12, M(c2), d=9)
    elif kind == "bone": curve(w, [(-k, y + 2), (0, y), (k, y + 2)], 2.4, c, "even", glow, 3, 6, part="guard"); [w.gem(y + 2 + d, 5, c, lt(c, .6), x=s * k, glow=False) for s in (1, -1) for d in (-2, 3)]
    if gem: w.gem(y, 7.5, gem, lt(gem, .85))


def sword(b, c, L=170, k=6.5, g=("cross", 15, GOLDC), h=("5A3A22", GOLDC), gem=None, pom="cap", y=44, extra=None, **kw):
    """b = blade profile, c = blade colour, g = (guard, half width, colour[, second colour]), h = (wrap, fittings)."""
    w = Weapon(abs(hash_(b + str(c) + str(L))) % 9999)
    if b: blade(w, y + 1, L, k, c, b, **kw)
    if g: guard(w, y, g[0], g[1] * {"fan": 1.5, "star": 1.45, "claws": 1.5, "flower": 1.35, "wings": 1.2, "horns": 1.35, "crescent": 1.2}.get(g[0], 1), g[2], gem, *(g[3:]))
    hilt(w, h[0], h[1], 8, y - 4, gem, pom, wd=h[2] if len(h) > 2 else 8)
    if extra: extra(w)
    return w, L


def hash_(s):                                                              # the same number on every run
    n = 7
    for ch in s: n = (n * 131 + ord(ch)) % 1000003
    return n


def haft(w, y1, c=WOOD, fit=GOLDC, wd=6, wrap=None, y0=4, grips=((.28, .5),), bands=(.15, .72), end="cap"):
    w.pole(y0, y1, wd, c, lt(c, .3), dk(c, .5), part="haft")
    if wrap:
        for a, b in grips: w.grip(y1 * a, y1 * b, wd + 1.6, (lt(wrap, .6), wrap), (dk(wrap, .55), wrap, lt(wrap, .35)))
    for b in bands: w.band(y1 * b, 4, wd + 2.6, M(fit))
    if end == "cap": w.band(0, 6, wd + 3, M(fit))
    elif end == "spike": curve(w, [(0, y0 + 2), (0, -8)], wd * .55, fit, "horn", th=3); w.band(y0, 4, wd + 3, M(fit))
    elif end == "gem": w.gem(1, wd + 2, fit, lt(fit, .8)); w.band(y0, 4, wd + 3, M(fit))


def pole(seed, L, tip, c=WOOD, fit=GOLDC, wd=5.5, wrap=None, **kw):
    """A long haft to y = tip; the recipe puts the head on."""
    w = Weapon(seed); haft(w, tip, c, fit, wd, wrap, **kw); return w


def axe(w, y, k, h, c, s=-1, kind="fan", glow=None, aura=None, lore=None, mote=None, n=5, th=2.4, x=3):
    """An axe head at height y: reach k, blade height h, on side s."""
    if kind == "moon":                                                    # a full half-moon: flat at the haft, one round edge
        H = h / 2; pa = C(c); wf = lambda u: H * math.sqrt(max(.02, 1 - (.97 * u) ** 2))
        w.blade([(s * x, y), (s * (x + k / 2), y), (s * (x + k), y)], wf, wf, edge="", th=th, seg=16, pal=pa, hamon=0, glow=glow, lore=lore, part="axe", motes=n if mote else 0, mote=ico(*mote) if mote else None)
        w.blade([(s * (x + k * math.sin(a)), y - H * math.cos(a)) for a in np.linspace(0, math.pi, 17)], con(1.6), con(3.6), edge="a" if s < 0 else "b", th=th * .7, seg=20, pal=pal(pa["body"], pa["light"], pa["edge"], "FFFFFF"), hamon=1.2, glow=glow, aura=aura, part="edge"); return
    KIND = {                                                              # body width from the haft out, how far the edge runs past it, how round it is, how far it hangs down
     "fan": (lambda u: .42 + .58 * u ** 1.6, 1.0, .16, 1.0), "crescent": (lambda u: .34 + .1 * math.sin(math.pi * u) + .3 * u ** 3, 1.45, .42, 1.0), "beard": (lambda u: .5 + .22 * u ** 2, 1.0, .06, 2.3),
     "square": (lambda u: .62 + .38 * min(1, u * 5), 1.0, .02, 1.0), "saw": (lambda u: (.45 + .6 * u) * (1 - .14 * (int(u * 9) % 2)), 1.06, .24, 1.15), "leaf": (lambda u: .3 + .75 * math.sin(math.pi * min(1, u * .75)), .8, .3, 1.0)}
    wf, over, arc, drop = KIND[kind] if isinstance(kind, str) else (kind, 1.0, .1, 1.2)
    dr = lambda u: 1 + (drop - 1) * u ** 1.3
    pa = c if isinstance(c, dict) else C(c)
    lo, hi = (lambda u: h / 2 * wf(u) * dr(u) * (1 if u < .985 else .9)), (lambda u: h / 2 * wf(u))
    kk = k + (arc * h * .62 if over > 1.2 or kind == "leaf" else 0)       # the body reaches into a round edge
    w.blade([(s * x, y), (s * (x + kk * .5), y), (s * (x + kk), y)], lo if s < 0 else hi, hi if s < 0 else lo, edge="", th=th, seg=14, pal=pa, hamon=0, glow=glow, lore=lore, part="axe", motes=n if mote else 0, mote=ico(*mote) if mote else None)
    H = h / 2 * wf(1.0) * over; low = H * drop; back = k * (.42 if over > 1.2 else 0)
    lip = [(s * (x + k + arc * h * (1 - t * t) * .8 - back * t * t), y + t * (H if t > 0 else low)) for t in np.linspace(-1, 1, 13)]
    taper = (lambda u: math.sin(math.pi * min(1, max(0, u))) ** .45) if over > 1.2 else (lambda u: 1)
    w.blade(lip, lambda u: (.06 * h + 1.2) * taper(u), lambda u: ((.17 if over > 1.2 else .1) * h + 1.4) * taper(u), edge="a" if s < 0 else "b", th=th * .7, seg=18, pal=pal(pa["body"], pa["light"], pa["edge"], "FFFFFF"), hamon=1.2, glow=glow, aura=aura, part="edge")


VOX = {}
def vox(w, rows, key, y0, px=3, d=5, x=0, z=0, glow="", part="vox"):
    """Pixel art as real blocks: every run of one colour is a box. key = letter -> colour; letters in glow light up; a letter may map to (colour, depth factor)."""
    W_ = max(map(len, rows)); H = len(rows); up = lambda r, c: 0 <= r < H and c < len(rows[r]) and rows[r][c] not in ". "
    for r, row in enumerate(rows):
        c = 0
        while c < len(row):
            ch = row[c]; e = c
            while e < len(row) and row[e] == ch: e += 1
            if ch not in ". ":
                col = key[ch]; f = 1
                if isinstance(col, tuple): col, f = col
                n = e - c; t = np.zeros((3, n * 3, 4)); t[..., 3] = 255
                for i in range(n * 3):
                    for j in range(3): t[j, i, :3] = mix(rgb(col), WHITE if (i * 5 + j * 3 + r) % 7 == 0 else BLACK, .16 if (i * 5 + j * 3 + r) % 7 == 0 else .1 * ((i + j + r) % 3 == 0))
                    if not up(r - 1, c + i // 3): t[0, i, :3] = mix(rgb(col), WHITE, .4)
                    if not up(r + 1, c + i // 3): t[2, i, :3] = mix(rgb(col), BLACK, .35)
                g = glow_of(t, lambda a: a[..., 3] > 0, col, 210) if ch in glow else None
                at = w.alloc(t, g); a, b = x + (c - W_ / 2) * px, x + (e - W_ / 2) * px; lo, hi = y0 + (H - 1 - r) * px, y0 + (H - r) * px; dz = d * f / 2; R = w.rect(at, n * 3, 3)
                fs = [([(a, hi), (b, hi), (b, lo), (a, lo)], s) for s in (1, -1)]
                for p, s in fs:
                    q = [np.array((*v, z + s * dz)) for v in p]; w.quad(part, q, R, np.array((0, 0, s)), 0)
                    if g is not None: w.quad(part + "_glow", [v + (0, 0, s * .06) for v in q], R, np.array((0, 0, s)), 2)
                for yy, s in ((hi, 1), (lo, -1)):
                    if not all(up(r - s, i) for i in range(c, e)): w.quad(part, [np.array(v) for v in ((a, yy, z - dz), (b, yy, z - dz), (b, yy, z + dz), (a, yy, z + dz))], R, np.array((0, s, 0)), 0)
                for xx, s, nb in ((b, 1, e), (a, -1, c - 1)):
                    w.quad(part, [np.array(v) for v in ((xx, hi, z - dz), (xx, hi, z + dz), (xx, lo, z + dz), (xx, lo, z - dz))], R, np.array((s, 0, 0)), 0)
            c = e


def plate(w, y0, y1, k, c, kind="kite", lore=None, th=3.5, glow=None, rim=None, seg=18, mote=None, n=5):
    """A shield or slab: a wide flat shape with the picture painted on it, and a rim in another metal behind it."""
    if rim: w.blade([(0, y0 - 2.5), (0, (y0 + y1) / 2), (0, y1 + 2.5)], W(kind, k + 3), edge="ab", th=th * .72, seg=seg, pal=C(rim), hamon=2.4, part="rim")
    w.blade([(0, y0), (0, (y0 + y1) / 2), (0, y1)], W(kind, k), edge="", th=th, seg=seg, pal=c if isinstance(c, dict) else C(c), hamon=0, glow=glow, lore=lore, part="plate", motes=n if mote else 0, mote=ico(*mote) if mote else None)


def box(w, y0, y1, wx, d, c, lore=None, seed=3, cx=0, ch=2, glow=False):
    H, Wd = max(4, min(60, int(y1 - y0))), max(6, min(90, int(wx))); a = face(c, lt(c, .5), dk(c, .55), seed, H, Wd); g = np.zeros_like(a)
    if lore:
        aa, gg = np.rot90(a, -1).copy(), np.zeros((Wd, H, 4)); lore(aa, gg, np.random.default_rng(seed)); a, g = np.rot90(aa), np.rot90(gg)
    head(w, y0, y1, wx, d, ch, a.copy(), g.copy() if lore else None, cx=cx)


def bow(seed, limb, c, k=3.6, glow=None, string="E8F0FF", grip="5A3A22", fit=GOLDC, gem=None, lore=None, mote=None, th=2.6, extra=None, prof="taper", edge="", n=4):
    """limb = points (forward, up) of the upper limb from the grip; tips and string sit behind (-x), as on the old bows."""
    w = Weapon(seed); T = 100
    limb = [(1, 8)] + list(limb[1:]) if limb[0][1] < 9 else limb         # the limbs grow out of the grip
    for u in (1, -1): w.blade([(x, T + u * y) for x, y in limb], W(prof, k), edge=edge, th=th, seg=14, pal=C(c), hamon=1.2 if edge else 0, glow=glow, lore=lore, part="limb", motes=n if mote else 0, mote=ico(*mote) if mote else None)
    x, y = limb[-1]; w.blade([(x - 3, T - y), (x - 3, T), (x - 3, T + y)], con(.6), edge="", th=.5, seg=2, pal=C(string), hamon=0, glow=string, part="string")
    w.grip(T - 11, T + 11, 8.5, (lt(grip, .5), grip), (dk(grip, .5), grip, lt(grip, .35)))
    for q in (T - 15, T + 11): w.band(q, 4, 10.5, M(fit))
    if gem: w.gem(T, 8, gem, lt(gem, .85), x=5)
    if extra: extra(w, T)
    w.arrow = (string, glow or string); return w, 200


def xbow(seed, c, limb, fit=IRONC, span=46, glow=None, bolt="E8F0FF", kind="taper", mote=None, lore=None, extra=None, L=120, sweep=14, bk=4):
    w = Weapon(seed); w.pole(20, 96, 9, c, lt(c, .3), dk(c, .5), part="stock"); w.grip(24, 46, 10, (lt(c, .5), c), (dk(c, .6), dk(c, .2), lt(c, .3)))
    curve(w, [(0, 30), (-3, 14), (-9, 2)], 7, c, "even", th=4, seg=7); w.band(92, 9, 13, M(fit)); w.band(50, 5, 12, M(fit)); w.band(74, 4, 11.5, M(fit))
    for s in (1, -1):
        w.blade([(s * 3, 98), (s * span * .55, 100), (s * span, 98 - sweep)], W(kind, bk), edge="a", th=2.4, seg=12, pal=C(limb), hamon=1.2, glow=glow, lore=lore, part="limb", motes=4 if mote else 0, mote=ico(*mote) if mote else None)
        curve(w, [(s * span, 98 - sweep), (0, 62)], .5, "D8E0F0", "even", None, .5, 2, part="string")
    curve(w, [(0, 62), (0, 108)], 1.1, WOOD, "even", None, 1.2, 3, z=5, part="bolt"); blade(w, 106, 120, 3.4, bolt, "horn", glow=glow or bolt, z=5, seg=4, part="bolt")
    if extra: extra(w)
    return w, L


def orb(w, y, r, c, x=0, hi=None): w.orb(y, r, c, hi or lt(c, .75), dk(c, .45), x=x)


def whip(w, pts_, c, k=2.4, glow=None, tip=None, lore=None, mote=None):
    w.blade(pts_, pts((0, k), (1, k * .35)), edge="", th=2, seg=44, pal=C(c), hamon=0, glow=glow, lore=lore, part="whip", motes=6 if mote else 0, mote=ico(*mote) if mote else None)


def loops(y0, y1, amp, turns=2.5, n=26, grow=1.0): return [(amp * math.sin(i / n * turns * 2 * math.pi) * (.35 + .65 * i / n * grow), y0 + (y1 - y0) * i / n) for i in range(n + 1)]


def star4(w, x, y, r, c, glow=None, z=0):
    """A real eight-pointed star: four long points, four short ones."""
    for i in range(8):
        a = i * math.pi / 4 + math.pi / 2; L = r * (.5 if i % 2 else 1); curve(w, [(x, y), (x + L * math.cos(a), y + L * math.sin(a))], r * .17, pal(c, lt(c, .3), lt(c, .7), "FFFFFF"), ((0, 1), (1, 0)) and "horn", glow or c, 2.4 if i % 2 == 0 else 1.6, 3, z=z, part="star")


def magma(w, y, r, cols, seed=1, glow=0, n=12, q=1.0):
    """A ball with a painted, pixelled surface (lava, water, stone): cols = dark to bright, the brightest runs in veins."""
    R = np.random.default_rng(seed); c = [rgb(v) for v in cols]; s1 = R.random((40, 14)); f = lambda a: (a + np.roll(a, 1, 0) + np.roll(a, 1, 1) + np.roll(a, (1, 1), (0, 1))) / 4
    big = np.kron(s1, np.ones((5, 5)))[:60, :30]; big = f(f(f(f(f(big))))); v = np.abs(big - np.median(big)); v = np.clip(1 - v / (np.quantile(v, .92) + 1e-6), 0, .999)
    for k in range(n):
        a, b = (-math.pi / 2 + math.pi * i / n for i in (k, k + 1)); wa, wb = (max(1.2, 2 * r * math.cos(i)) for i in (a, b)); sides = []
        for o in (0, 14):
            t = np.zeros((4, 12, 4)); t[..., 3] = 255; g = t.copy()
            for i in range(4):
                for j in range(12):
                    u = v[k * 4 + i, o + j]; m = min(len(c) - 1, int(u ** 1.1 * len(c))); t[3 - i, j, :3] = mix(c[m], BLACK, .3 * (1 - k / n)); g[3 - i, j, :3] = c[m]; g[3 - i, j, 3] = glow if m >= len(c) - 2 else 0
            sides.append((t, g))
        first, orig, gs = len(w.q), w.alloc, [sides[0][1], sides[1][1]]
        if glow: w.alloc = lambda im, g=None: orig(im, gs.pop(0) if gs else g)      # the bright veins light up
        w.prism("orb", y + r * math.sin(a), y + r * math.sin(b), wa, wa, wa * .29, sides[0][0], sides[1][0], w1=wb, d1=wb); w.alloc = orig
        if glow: w.q += [("orb_glow", 2, None, q[3], q[4]) for q in w.q[first:]]

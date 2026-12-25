"""Draws the alphabets into textures: <el>_glyphs (atlas), <el>_band (ribbon), <el>_plate (dial), each with a _glow map.

    python art.py        # writes textures/*.png
Atlas: 5 x 3 cells of 24 px. Cells 0-9 = the glyphs, 10 = thread (line), 11 = mote, 12-14 empty.
Body maps are hard cut-outs (alpha 0 or 255), glow maps are alpha-weighted for the additive pass."""
import math
import os
import re

import numpy as np
from PIL import Image

from alphabets import ELEMENTS, glyphs

HERE = os.path.dirname(os.path.abspath(__file__))
CELL, COLS, BAND_H, PLATE = 24, 5, 32, 96
THREAD, MOTE = 10, 11


def rgb(h): return np.array([int(h[i:i + 2], 16) for i in (1, 3, 5)], float)


def line(a, b):
    n = int(max(abs(b[0] - a[0]), abs(b[1] - a[1]), 1))
    return [(int(math.floor(a[0] + (b[0] - a[0]) * i / n + .5)), int(math.floor(a[1] + (b[1] - a[1]) * i / n + .5))) for i in range(n + 1)]


def curve(a, c, b):
    n = 40
    return [tuple(int(math.floor((1 - t) ** 2 * a[k] + 2 * t * (1 - t) * c[k] + t * t * b[k] + .5)) for k in (0, 1)) for t in (i / n for i in range(n + 1))]


def inside(poly, x, y):
    hit = False
    for (x0, y0), (x1, y1) in zip(poly, poly[1:] + poly[:1]):
        if (y0 > y) != (y1 > y) and x < (x1 - x0) * (y - y0) / (y1 - y0) + x0: hit = not hit
    return hit


def mask(spec):
    """16x16 bool drawing of a stroke spec."""
    m = np.zeros((16, 16), bool)

    def put(x, y, pen=1, v=True):
        for i in range(pen):
            for j in range(pen):
                if 0 <= x + i < 16 and 0 <= y + j < 16: m[y + j, x + i] = v
    for tok in spec.split():
        c, body = tok[0], tok[1:]
        if c in "COU":
            cx, cy, r = map(float, body.split(","))
            for y in range(16):
                for x in range(16):
                    d = math.hypot(x - cx - .5, y - cy - .5)
                    if c == "C" and r - .75 <= d < r + 1.25: put(x, y)
                    if c == "O" and d <= r + .45: put(x, y)
                    if c == "U" and d <= r + .1: put(x, y, v=False)
            continue
        pts = [tuple(int(v) for v in p) for p in re.findall(r"(-?\d+),(-?\d+)(?:-|$)", body)]
        both = c in "MWZG"
        for flip in ((0, 1) if both else (0,)):
            pen = 2 if c in "LMQWD" else 1
            q = [((16 - pen) - x if flip else x, y) for x, y in pts]
            if c == "D": put(*q[0], 2)
            elif c in "QW":
                for p in curve(*q): put(*p, 2)
            elif c in "LMSZ":
                for a, b in zip(q, q[1:]):
                    for p in line(a, b): put(*p, pen)
            elif c == "K":
                for a, b in zip(q, q[1:]):
                    for p in line(a, b): put(*p)
                for p in q: put(*p, 2)
            elif c == "N":
                x, y = q[0]
                for k in range(-2, 4): put(x + k, y); put(x + k, y + 1); put(x, y + k); put(x + 1, y + k)
                for i, j in ((-1, -1), (2, -1), (-1, 2), (2, 2)): put(x + i, y + j)
            elif c in "FG":
                for y in range(16):
                    for x in range(16):
                        if inside(q, x + .01, y + .01) or (x, y) in q: put(x, y)
                for a, b in zip(q, q[1:] + q[:1]):
                    for p in line(a, b): put(*p)
            else: raise ValueError(tok)
    return m


def shift(m, dx, dy):
    o = np.zeros_like(m); h, w = m.shape
    o[max(dy, 0):h + min(dy, 0), max(dx, 0):w + min(dx, 0)] = m[max(-dy, 0):h + min(-dy, 0), max(-dx, 0):w + min(-dx, 0)]
    return o


def paint(m, el, ink=True, faint=0.0, tone_h=None):
    """bool drawing -> (body RGBA, glow RGBA): lit from above, inked outline, and a three-step halo in the glow map."""
    pal, glow, _ = ELEMENTS[el]
    p = [rgb(c) for c in pal]
    h, w = m.shape
    body, gl = np.zeros((h, w, 4)), np.zeros((h, w, 4))
    ys = np.where(m.any(1))[0]
    y0, y1 = (ys[0], ys[-1]) if len(ys) else (0, 1)
    if tone_h: y0, y1 = tone_h
    yy = np.repeat(np.clip((np.arange(h) - y0) / max(1, y1 - y0), 0, 1)[:, None], w, 1)
    tone = np.where(yy < .30, 1, np.where(yy < .78, 2, 3))
    tone = np.where(m & ~shift(m, 0, 1), np.maximum(tone - 1, 0), tone)          # upper edges catch the light
    grid = np.array(p)[tone]
    body[m] = np.dstack([grid, np.full((h, w), 255.)])[m]
    near = [m]
    for r in range(4):
        d = near[-1]
        near.append(d | shift(d, 1, 0) | shift(d, -1, 0) | shift(d, 0, 1) | shift(d, 0, -1))
    if ink: body[near[1] & ~m] = [*p[4], 255]
    g = rgb(glow)
    if faint: gl[:] = [*g, 255 * faint]
    for k, a in ((3, .10), (2, .20), (1, .34)):
        gl[near[k]] = [*g, 255 * max(a, faint)]
    core = grid * .75 + g * .25
    gl[m] = np.dstack([core, np.full((h, w), 85.)])[m]
    return body, gl


def atlas(el):
    B, G = np.zeros((CELL * 3, CELL * COLS, 4)), np.zeros((CELL * 3, CELL * COLS, 4))
    cells = [mask(s) for _, _, s in glyphs(el)]
    for k, m16 in enumerate(cells + [None, None]):
        m = np.zeros((CELL, CELL), bool)
        if k == THREAD: m[11:13, :] = True
        elif k == MOTE:
            for y in range(CELL):
                for x in range(CELL): m[y, x] = abs(x - 11.5) + abs(y - 11.5) <= 4
            m[11:13, 11:13] = False
        else: m[4:20, 4:20] = m16
        b, g = paint(m, el)
        x, y = k % COLS * CELL, k // COLS * CELL
        B[y:y + CELL, x:x + CELL], G[y:y + CELL, x:x + CELL] = b, g
    return B, G


def edge(el, w):
    """The border of an element's ribbon: a 6-row bool strip, row 0 = the outermost."""
    e = np.zeros((6, w), bool)
    X = np.arange(w)
    def row(x, y):
        if 0 <= y < 6: e[int(y), int(x) % w] = True
    for x in X:
        if el == "fire":                                   # licking teeth of three heights
            h = [0, 1, 2, 3, 2, 4, 3, 1, 0, 1, 2, 1][x % 12]
            for k in range(h + 1): row(x, 5 - k)
        elif el == "water": y = round(2.5 + 2 * math.sin(x * math.pi / 8)); row(x, y); row(x, y + 1)
        elif el == "ice":
            row(x, 0); row(x, 1); [row(x, 1 + k) for k in range([4, 3, 1, 0, 2, 1, 0, 0][x % 8] + 1)]
        elif el == "storm": y = abs(x % 10 - 5); row(x, y); row(x, min(5, y + 1))
        elif el == "wind":
            if x % 30 < 22: row(x, 2)
            if 8 <= x % 30 < 20: row(x, 4)
            if x % 30 in (22, 23): row(x, 1)
            if x % 30 == 24: row(x, 0)
        elif el == "earth":
            row(x, 0); row(x, 5)
            if x % 15 < 12: row(x, 2); row(x, 3)
        elif el == "light":
            row(x, 4); row(x, 5)
            if x % 12 in (5, 6): [row(x, k) for k in (0, 1, 2, 3)]
            if x % 12 in (4, 7): row(x, 2); row(x, 3)
        elif el == "dark":
            row(x, 5)
            if x % 16 < 5: row(x, 5 - x % 16); row(x, 4)
        elif el == "blood":
            row(x, 0); row(x, 1); [row(x, 1 + k) for k in range([0, 4, 4, 0, 0, 0, 2, 2, 0, 0, 0, 3, 3, 0, 0][x % 15] + 1)]
        elif el == "moon":
            if x % 24 < 16 : row(x, 3)
            else: k = x % 24 - 16; [row(x, y) for y in range(6) if 2 < math.hypot(k - 3.5, y - 2.5) < 3.8 or (k < 3 and math.hypot(k - 3.5, y - 2.5) < 3)]
        elif el == "star":
            if x % 3 == 0: row(x, 3)
            k = x % 24 - 12
            if abs(k) <= 2: row(x, 3)
            if k == 0: [row(x, y) for y in range(1, 6)]
        elif el == "soul":
            if x % 10 < 7: row(x, 5 - (x % 10) // 3)
            if x % 10 < 4: row(x, 1)
        elif el == "nature":
            row(x, 4)
            k = x % 16
            if 3 <= k <= 6: row(x, 3 - (k - 3) // 2); row(x, 2 - (k - 3) // 2)
            if 10 <= k <= 12: row(x, 5)
        elif el == "mind":                                 # a running key
            k = x % 10
            row(x, 5)
            if k in (0, 8): [row(x, y) for y in range(0, 6)] if k == 0 else [row(x, y) for y in range(2, 6) if y != 4]
            if k <= 5: row(x, 0)
            if k == 5: [row(x, y) for y in (0, 1, 2, 3)]
            if k in (3, 4): row(x, 3)
        elif el == "venom":
            k = x % 8; y = [0, 2, 3, 4, 4, 3, 2, 0][k]; row(x, y); row(x, y + 1); row(x, 0)
    return e


def band(el):
    """The ribbon: 10 runes, the element's own border above and below; 240 x 32, tiles sideways."""
    cells = [mask(s) for _, _, s in glyphs(el)]
    w = CELL * len(cells)
    m = np.zeros((BAND_H, w), bool)
    e = edge(el, w)
    m[0:6] = e
    m[-6:] = e if el in ("ice", "blood", "fire") else e[::-1]      # these three hang down / rise instead of mirroring
    for k, c in enumerate(cells): m[8:24, k * CELL + 4:k * CELL + 20] = c
    return paint(m, el, faint=.13, tone_h=(4, 28))


def plate(el, sides):
    """A dial seen flat: double rim, ticks, inner figure; `sides` 0 = round."""
    s, c = PLATE, (PLATE - 1) / 2
    m, f = np.zeros((s, s), bool), np.zeros((s, s), bool)
    for y in range(s):
        for x in range(s):
            dx, dy = x - c, y - c
            r, a = math.hypot(dx, dy), math.atan2(dx, -dy)
            if sides:
                seg = 2 * math.pi / sides
                r *= math.cos((a % seg) - seg / 2) / math.cos(seg / 2)
            r /= c
            f[y, x] = r < 1
            if .965 <= r < 1 or .60 <= r < .625: m[y, x] = True
            n = 60 if not sides else sides * 6
            k = (math.degrees(a) % 360) / (360 / n)
            near = abs(k - round(k)) * (360 / n) * math.pi / 180 * r * c
            big = round(k) % (n // (sides or 12)) == 0
            if near < (1.0 if big else .55) and (.625 <= r < (.70 if big else .665)): m[y, x] = True
            if sides and near < .8 and big and r < .60 and r > .14: m[y, x] = True        # spokes of the crystal
            if not sides and .54 <= r < .555: m[y, x] = True
    b, g = paint(m, el, ink=False)
    g[f & (g[..., 3] < 26)] = [*rgb(ELEMENTS[el][1]), 26]
    g[~f] = 0
    return b, g


PLATES = {"ice": 6, "light": 0}


def save(name, pair):
    for suffix, a in zip(("", "_glow"), pair):
        Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(HERE, "textures", name + suffix + ".png"), optimize=True)


if __name__ == "__main__":
    os.makedirs(os.path.join(HERE, "textures"), exist_ok=True)
    seen = {}
    for el in ELEMENTS:
        g = glyphs(el)
        assert 8 <= len(g) <= 12, el
        for name, _, spec in g:
            key = mask(spec).tobytes()
            assert key not in seen or el + name == seen[key], f"{el} {name} is the same drawing as {seen[key]}"
            seen[key] = el + " " + name
        save(el + "_glyphs", atlas(el))
        save(el + "_band", band(el))
        if el in PLATES: save(el + "_plate", plate(el, PLATES[el]))
    print(len(seen), "glyphs,", len(ELEMENTS), "elements")

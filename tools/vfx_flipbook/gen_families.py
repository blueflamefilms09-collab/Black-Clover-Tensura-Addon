"""Layered flipbook families, drawn in code (no image generator): water, wind, earth, ice, dark, light, nature, space, seal.

Each family is 4 white layers (glow, rim, mid, core), a 4x4 sheet of 16 frames, 1024 px (standard tier: 256 px cells, nothing within 4 px of a cell edge),
tinted in game. Same method and checks as gen_lightning.py / gen_fire.py. Deterministic. Writes docs/vfx_flipbook/<family>_{glow,rim,mid,core}.png and
<family>_preview_strip.png (8 frames tinted over a dark sky); family_overview.png puts every family on one sheet.

    python tools/vfx_flipbook/gen_families.py            # every family
    python tools/vfx_flipbook/gen_families.py water ice  # some
"""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

OUT = os.path.join(os.path.dirname(__file__), "..", "..", "docs", "vfx_flipbook")
CELL, GRID, FRAMES, EDGE = 256, 4, 16, 4
SS = 2
LAYERS = ("glow", "rim", "mid", "core")
TINT = {   # preview tints per family: glow, rim, mid, core
    "water": ((0.10, 0.40, 1.00), (0.25, 0.65, 1.00), (0.65, 0.90, 1.00), (1.00, 1.00, 1.00)),
    "wind": ((0.30, 0.85, 0.55), (0.55, 1.00, 0.75), (0.85, 1.00, 0.92), (1.00, 1.00, 1.00)),
    "earth": ((0.55, 0.35, 0.15), (0.78, 0.55, 0.28), (0.95, 0.80, 0.55), (1.00, 0.95, 0.80)),
    "ice": ((0.20, 0.60, 1.00), (0.50, 0.85, 1.00), (0.85, 0.97, 1.00), (1.00, 1.00, 1.00)),
    "dark": ((0.35, 0.05, 0.60), (0.60, 0.20, 0.90), (0.80, 0.45, 1.00), (1.00, 0.85, 1.00)),
    "light": ((1.00, 0.75, 0.20), (1.00, 0.88, 0.45), (1.00, 0.96, 0.75), (1.00, 1.00, 1.00)),
    "nature": ((0.15, 0.65, 0.20), (0.40, 0.90, 0.35), (0.75, 1.00, 0.60), (0.95, 1.00, 0.90)),
    "space": ((0.25, 0.15, 0.85), (0.45, 0.40, 1.00), (0.75, 0.70, 1.00), (1.00, 0.95, 1.00)),
    "seal": ((0.60, 0.30, 0.95), (0.80, 0.55, 1.00), (0.95, 0.85, 1.00), (1.00, 1.00, 1.00)),
}

YY, XX = np.mgrid[0:CELL, 0:CELL].astype(np.float32)
CX = CY = CELL / 2
DX, DY = XX - CX, YY - CY
RAD = np.hypot(DX, DY)
THETA = np.arctan2(DX, -DY)


def smooth(a):
    a = np.clip(a, 0, 1)
    return a * a * (3 - 2 * a)


def ease_out(t):
    return 1 - (1 - t) ** 3


def blur(a, sigma):
    img = Image.fromarray(np.clip(a * 255, 0, 255).astype(np.uint8))
    return np.asarray(img.filter(ImageFilter.GaussianBlur(sigma)), np.float32) / 255.0


def window():
    ax = np.arange(CELL, dtype=np.float32)
    d = np.minimum(ax, CELL - 1 - ax)
    w = smooth((d - (EDGE + 2)) / (28 - (EDGE + 2)))
    return np.outer(w, w)


def envelope(f, hold=0.55):
    t = f / (FRAMES - 1)
    if f == 0:
        return 0.0, 0.0
    return t, min(1.0, f / 2.0) * (1 - max(0.0, (t - hold) / (1 - hold))) ** 1.2


def disc(radius, soft=3.0):
    return np.clip((radius - RAD) / soft + 0.5, 0, 1)


def ring(radius, width, soft=2.0):
    return np.clip(1 - np.abs(RAD - radius) / width, 0, 1) ** 1.0 * np.clip((width - np.abs(RAD - radius)) / soft + 0.5, 0, 1)


def lumpy(radius, f, amp, counts, phase=0.0, soft=3.0, top=0.0):
    """A disc whose edge has peaks: counts = [(n, phase, speed)], top = extra reach upward."""
    s = np.zeros_like(THETA)
    for n, ph, sp in counts:
        s += ((0.5 + 0.5 * np.sin(n * THETA + ph + phase + sp * f * 0.5)) ** 3 - 0.18) / n ** 0.4
    s = amp * 2.4 * s / sum(1 / n ** 0.4 for n, _, _ in counts)
    shape = 1 + top * np.maximum(np.cos(THETA), 0)
    return np.clip((radius * shape * (1 + s) - RAD) / soft + 0.5, 0, 1)


def poly_layer(polys, fill=255, outline=None, width=0):
    img = Image.new("L", (CELL * SS, CELL * SS), 0)
    d = ImageDraw.Draw(img)
    for pts in polys:
        p = [(x * SS, y * SS) for x, y in pts]
        d.polygon(p, fill=fill, outline=outline, width=width * SS)
    return np.asarray(img.resize((CELL, CELL), Image.LANCZOS), np.float32) / 255.0


def dots(items):
    """items: [(x, y, radius, strength)] soft round dots."""
    out = np.zeros((CELL, CELL), np.float32)
    for x, y, r, s in items:
        x0, x1, y0, y1 = int(x - 3 * r), int(x + 3 * r) + 1, int(y - 3 * r), int(y + 3 * r) + 1
        if x0 < 0 or y0 < 0 or x1 > CELL or y1 > CELL or r <= 0.3:
            continue
        gx, gy = np.meshgrid(np.arange(x0, x1) - x, np.arange(y0, y1) - y)
        out[y0:y1, x0:x1] = np.maximum(out[y0:y1, x0:x1], np.exp(-(gx * gx + gy * gy) / (2 * r * r * 0.5)) * s)
    return out


def rng_for(name):
    return np.random.RandomState(sum(ord(c) for c in name) * 7 + 3)


# ---------------------------------------------------------------------------------------------------------------- families
def water(f):
    """A splash crown: a rounded dome with a ring of upward curling water fingers and big drops that arc out and fall."""
    t, bright = envelope(f, 0.5)
    if bright <= 0:
        return None
    R = 18 + 50 * ease_out(min(1, t / 0.5))
    crown = [(7, 0.5, 0.35), (12, 2.2, -0.5)]
    outer = lumpy(R, f, 0.30, crown, top=0.45, soft=3.0) * (np.cos(THETA) > -0.45)
    inner = lumpy(R * 0.7, f + 2, 0.14, crown, top=0.25, soft=3.0) * (np.cos(THETA) > -0.45)
    rng = rng_for("water")
    drops = []
    for _ in range(26):
        a, sp, st, sz = rng.uniform(-1.8, 1.8), rng.uniform(0.8, 1.7), rng.uniform(0.05, 0.35), rng.uniform(3.6, 7.0)
        life = (t - st) / 0.6
        if 0 < life < 1:
            d = R * (0.9 + sp * 0.9 * life)
            drops.append((CX + math.sin(a) * d, CY - math.cos(a) * d * 1.1 + 46 * life * life - 10, sz * (1 - 0.35 * life), (1 - life) ** 1.1))
    d_mask = dots(drops)
    rim = np.maximum(np.clip(outer - lumpy(R * 0.8, f + 1, 0.22, crown, top=0.3), 0, 1), d_mask)
    shine = np.clip(0.55 + 0.45 * np.sin(DX * 0.05 - DY * 0.09 + f * 0.4), 0, 1)
    return {"glow": blur(disc(R * 1.15, 8), 9) * 0.55, "rim": blur(rim, 1.0), "mid": blur(inner * shine, 1.0),
            "core": blur(disc(R * 0.26 * (1 - 0.4 * t) + 2, 3), 2)}, bright


def wind(f):
    t, bright = envelope(f, 0.5)
    if bright <= 0:
        return None
    R = 24 + 82 * ease_out(min(1, t / 0.55))
    phase = THETA * 3 - np.log(RAD + 4) * 3.4 + f * 0.55
    arms = (0.5 + 0.5 * np.cos(phase)) ** 3
    radial = smooth((RAD - 0.12 * R) / (0.2 * R)) * (1 - smooth((RAD - R * 0.85) / (R * 0.15 + 1)))
    thin = (0.5 + 0.5 * np.cos(phase + 0.5)) ** 12
    return {"glow": blur(arms * radial, 9) * 0.6, "rim": blur(thin * radial, 1.0), "mid": blur(arms * radial * 0.9, 1.2) * (arms > 0.35),
            "core": blur(ring(R * 0.18, 4), 1.5) + blur(disc(5, 2), 1) * 0.6}, bright


def earth(f):
    t, bright = envelope(f, 0.6)
    if bright <= 0:
        return None
    rng = rng_for("earth")
    shards, fills = [], []
    for k in range(13):
        a = rng.uniform(0, math.tau)
        sp = rng.uniform(0.7, 1.5)
        sz = rng.uniform(15, 27)
        rot = rng.uniform(0, math.tau) + t * rng.uniform(-3, 3)
        d = 12 + sp * 62 * ease_out(min(1, t / 0.6))
        x, y = CX + math.sin(a) * d, CY - math.cos(a) * d * 0.9 + 26 * max(0, t - 0.3) ** 2 * 3
        pts = [(x + math.cos(rot + q * 2.1) * sz * (0.6 + 0.5 * ((q * 7 + k) % 3) / 2), y + math.sin(rot + q * 2.1) * sz * (0.6 + 0.4 * ((q * 5 + k) % 3) / 2)) for q in range(3)]
        shards.append(pts)
    fill = poly_layer(shards)
    edge = np.clip(fill - np.asarray(Image.fromarray((fill * 255).astype(np.uint8)).filter(ImageFilter.MinFilter(5)), np.float32) / 255.0, 0, 1)
    dust = lumpy(22 + 56 * ease_out(min(1, t / 0.7)), f, 0.3, [(7, 1.0, 0.3), (12, 2.0, -0.5)], soft=8)
    return {"glow": blur(dust, 12) * 0.5, "rim": blur(np.maximum(edge * 1.4, 0), 0.8), "mid": blur(fill * 0.9, 0.8),
            "core": blur(disc(10 + 10 * (1 - t), 3), 2) * (1 - t) ** 0.8}, bright


def ice(f):
    t, bright = envelope(f, 0.6)
    if bright <= 0:
        return None
    R = 20 + 78 * ease_out(min(1, t / 0.45))
    spikes, small = [], []
    rng = rng_for("ice")
    for k in range(8):
        a = k * math.tau / 8 + 0.2
        ln = R * (0.8 + 0.35 * ((k * 5) % 3) / 2)
        w = 0.17 + 0.05 * (k % 2)
        spikes.append([(CX + math.sin(a - w) * 7, CY - math.cos(a - w) * 7), (CX + math.sin(a) * ln, CY - math.cos(a) * ln), (CX + math.sin(a + w) * 7, CY - math.cos(a + w) * 7)])
    for k in range(8):
        a = k * math.tau / 8 + 0.2 + math.pi / 8
        ln = R * 0.5
        small.append([(CX + math.sin(a - 0.2) * 6, CY - math.cos(a - 0.2) * 6), (CX + math.sin(a) * ln, CY - math.cos(a) * ln), (CX + math.sin(a + 0.2) * 6, CY - math.cos(a + 0.2) * 6)])
    big, sm = poly_layer(spikes), poly_layer(small)
    both = np.maximum(big, sm)
    edge = np.clip(both - np.asarray(Image.fromarray((both * 255).astype(np.uint8)).filter(ImageFilter.MinFilter(5)), np.float32) / 255.0, 0, 1)
    shards = dots([(CX + math.sin(a) * R * (1.0 + 0.4 * ((i * 3) % 4) / 3), CY - math.cos(a) * R * (1.0 + 0.4 * ((i * 3) % 4) / 3), 2.2, 0.9) for i, a in enumerate(np.linspace(0, math.tau, 14, endpoint=False) + 0.4)] if t > 0.3 else [])
    return {"glow": blur(both, 10) * 0.55, "rim": blur(np.maximum(edge * 1.5, shards), 0.8), "mid": blur(both * 0.9, 0.8),
            "core": blur(disc(7 + 8 * (1 - t), 2.5) + ring(10 + 12 * t, 3) * 0.7, 1.4)}, bright


def dark(f):
    t, bright = envelope(f, 0.55)
    if bright <= 0:
        return None
    R = 18 + 60 * ease_out(min(1, t / 0.55))
    ten = [(7, 0.7, 0.9), (11, 2.4, -1.2), (19, 1.1, 1.6)]
    body = lumpy(R, f, 0.55, ten, soft=3.0)
    swirl = 0.5 + 0.5 * np.sin(THETA * 2 - np.log(RAD + 3) * 3.0 + f * 0.7)
    inner = lumpy(R * 0.62, f + 3, 0.3, ten) * (0.55 + 0.45 * swirl)
    rim = np.clip(body - lumpy(R * 0.8, f + 1, 0.4, ten), 0, 1)
    return {"glow": blur(disc(R * 1.3, 12), 11) * 0.5 + blur(body, 6) * 0.3, "rim": blur(rim, 1.1), "mid": blur(inner, 1.2),
            "core": blur(disc(R * 0.22 * (1 - 0.3 * t) + 2, 3), 2.0)}, bright


def light(f):
    t, bright = envelope(f, 0.55)
    if bright <= 0:
        return None
    R = 26 + 88 * ease_out(min(1, t / 0.5))
    rays = np.zeros_like(THETA)
    for n, ph, sp, w in [(12, 0.0, 0.25, 1.0), (7, 1.0, -0.2, 0.7)]:
        rays = np.maximum(rays, (0.5 + 0.5 * np.cos(n * THETA + ph + sp * f)) ** 14 * w)
    radial = np.clip(1 - RAD / R, 0, 1) ** 0.7
    thin = np.zeros_like(THETA)
    for n, ph, sp, w in [(12, 0.0, 0.25, 1.0), (7, 1.0, -0.2, 0.7)]:
        thin = np.maximum(thin, (0.5 + 0.5 * np.cos(n * THETA + ph + sp * f)) ** 60 * w)
    return {"glow": blur(disc(R * 0.55, 12), 14) * 0.7 + blur(rays * radial, 8) * 0.35, "rim": blur(ring(R * 0.55, 3.5) + thin * radial, 0.9),
            "mid": blur(rays * radial, 1.2), "core": blur(disc(R * 0.2 * (1 - 0.25 * t) + 3, 3), 2.2)}, bright


def nature(f):
    t, bright = envelope(f, 0.6)
    if bright <= 0:
        return None
    rng = rng_for("nature")
    leaves, spores = [], []
    for k in range(14):
        a = rng.uniform(0, math.tau)
        sp = rng.uniform(0.6, 1.5)
        rot = rng.uniform(0, math.tau) + t * rng.uniform(-4, 4)
        sz = rng.uniform(10, 18)
        d = 10 + sp * 68 * ease_out(min(1, t / 0.6))
        x, y = CX + math.sin(a) * d, CY - math.cos(a) * d * 0.95 - 10 * t
        pts = []
        for q in range(12):                           # a leaf: a pointed ellipse
            u = q / 12 * math.tau
            lx, ly = math.cos(u) * sz, math.sin(u) * sz * 0.38 * (1 - abs(math.cos(u)) * 0.2)
            pts.append((x + lx * math.cos(rot) - ly * math.sin(rot), y + lx * math.sin(rot) + ly * math.cos(rot)))
        leaves.append(pts)
    for _ in range(26):
        a, sp, st = rng.uniform(0, math.tau), rng.uniform(0.7, 1.8), rng.uniform(0.0, 0.4)
        life = (t - st) / 0.6
        if 0 < life < 1:
            d = 16 + sp * 70 * life
            spores.append((CX + math.sin(a) * d, CY - math.cos(a) * d * 0.9 - 24 * life, 2.0, (1 - life)))
    fill = poly_layer(leaves)
    edge = np.clip(fill - np.asarray(Image.fromarray((fill * 255).astype(np.uint8)).filter(ImageFilter.MinFilter(5)), np.float32) / 255.0, 0, 1)
    veins = fill * (0.6 + 0.4 * np.sin(DX * 0.5 + DY * 0.3))
    return {"glow": blur(disc(20 + 54 * ease_out(min(1, t / 0.6)), 12), 12) * 0.45, "rim": blur(np.maximum(edge * 1.5, dots(spores)), 0.8), "mid": blur(veins, 0.8),
            "core": blur(disc(9 * (1 - 0.4 * t) + 2, 3), 2)}, bright


def space(f):
    t, bright = envelope(f, 0.55)
    if bright <= 0:
        return None
    R = 22 + 80 * ease_out(min(1, t / 0.6))
    wob = 1 + 0.07 * np.sin(THETA * 6 + f * 0.9)
    rings = np.zeros_like(RAD)
    for k, w in enumerate([1.0, 0.72, 0.46]):
        rings = np.maximum(rings, ring(R * w * wob.mean() * (1 + 0.03 * math.sin(f + k)), 4.5 - k) * (0.6 + 0.4 * (0.5 + 0.5 * np.sin(THETA * (3 + k) + f * (0.5 + 0.2 * k)))))
    spiral = (0.5 + 0.5 * np.cos(THETA * 2 + np.log(RAD + 3) * 4.0 - f * 0.8)) ** 4 * np.clip(1 - RAD / R, 0, 1)
    return {"glow": blur(rings + spiral * 0.5, 10) * 0.8, "rim": blur(rings, 1.0), "mid": blur(spiral * 0.9, 1.2) + blur(rings * 0.5, 1.5) * 0.4,
            "core": blur(disc(7 * (1 - 0.3 * t) + 2, 2.5), 2.0)}, bright


def seal(f):
    t, bright = envelope(f, 0.6)
    if bright <= 0:
        return None
    R = 30 + 78 * ease_out(min(1, t / 0.4))
    rot = f * 0.18
    base = ring(R, 4) + ring(R * 0.84, 2.2)
    ticks = ring(R * 0.92, 6) * (0.5 + 0.5 * np.cos(36 * (THETA + rot))) ** 5
    star = []
    for k in range(5):
        a1, a2 = rot + k * math.tau / 5, rot + (k + 2) * math.tau / 5
        star.append(((CX + math.sin(a1) * R * 0.8, CY - math.cos(a1) * R * 0.8), (CX + math.sin(a2) * R * 0.8, CY - math.cos(a2) * R * 0.8)))
    img = Image.new("L", (CELL * SS, CELL * SS), 0)
    d = ImageDraw.Draw(img)
    for p, q in star:
        d.line([(p[0] * SS, p[1] * SS), (q[0] * SS, q[1] * SS)], fill=255, width=3 * SS)
    lines = np.asarray(img.resize((CELL, CELL), Image.LANCZOS), np.float32) / 255.0
    runes = (0.5 + 0.5 * np.cos(9 * (THETA - rot * 0.6))) ** 8 * ring(R * 0.62, 7)
    return {"glow": blur(np.clip(base * 2.5 + lines * 1.5 + runes * 1.2, 0, 1), 6) * 0.8, "rim": blur(base + ticks, 0.9), "mid": blur(np.maximum(lines, runes), 1.0),
            "core": blur(disc(R * 0.1 + 2, 3) + ring(R * 0.3, 2.5) * 0.7, 1.4)}, bright


FAMILIES = {"water": water, "wind": wind, "earth": earth, "ice": ice, "dark": dark, "light": light, "nature": nature, "space": space, "seal": seal}


def build(name, win):
    fn = FAMILIES[name]
    sheets = {l: np.zeros((CELL * GRID, CELL * GRID), np.float32) for l in LAYERS}
    gain = {"glow": 1.0, "rim": 0.95, "mid": 1.0, "core": 1.0}
    for f in range(FRAMES):
        res = fn(f)
        if res is None:
            continue
        layers, bright = res
        r, c = divmod(f, GRID)
        for l in LAYERS:
            sheets[l][r * CELL:(r + 1) * CELL, c * CELL:(c + 1) * CELL] = np.clip(layers[l] * bright * gain[l], 0, 1) * win
    for l in LAYERS:
        sheet = sheets[l]
        k = CELL * GRID // 16                          # SquareBugAssetsTest: the four corners of a sheet stay clear (a cell's glow may not reach the sheet corner)
        sheet[:k, :k] = 0; sheet[:k, -k:] = 0; sheet[-k:, :k] = 0; sheet[-k:, -k:] = 0
        rgba = np.zeros((CELL * GRID, CELL * GRID, 4), np.uint8)
        rgba[..., :3] = 255
        rgba[..., 3] = np.round(sheet * 255).astype(np.uint8)
        Image.fromarray(rgba, "RGBA").save(os.path.join(OUT, f"{name}_{l}.png"), optimize=True)
        for f in range(FRAMES):                       # the edge rule, checked on the pixels just written
            r, c = divmod(f, GRID)
            cell = sheet[r * CELL:(r + 1) * CELL, c * CELL:(c + 1) * CELL]
            edge = np.concatenate([cell[:EDGE].ravel(), cell[-EDGE:].ravel(), cell[:, :EDGE].ravel(), cell[:, -EDGE:].ravel()])
            assert edge.max() == 0, f"{name} {l} frame {f} draws within {EDGE}px of its cell edge"
        assert sheet.max() > 0.2, f"{name} {l} is empty"
    bg = np.array([9, 11, 22], np.float32)
    prev = np.tile(bg, (CELL * GRID, CELL * GRID, 1))
    for l, tint in zip(LAYERS, TINT[name]):
        prev += sheets[l][..., None] * np.array(tint, np.float32) * 255 * 0.9
    prev = np.clip(prev, 0, 255).astype(np.uint8)
    strip = [1, 3, 5, 7, 9, 11, 13, 15]
    cells = [prev[(f // GRID) * CELL:(f // GRID + 1) * CELL, (f % GRID) * CELL:(f % GRID + 1) * CELL] for f in strip]
    img = Image.fromarray(np.concatenate(cells, axis=1))
    img.save(os.path.join(OUT, f"{name}_preview_strip.png"), optimize=True)
    return img


def main():
    os.makedirs(OUT, exist_ok=True)
    names = sys.argv[1:] or list(FAMILIES)
    win = window()
    strips = []
    for n in names:
        strips.append(build(n, win))
        print("wrote", n)
    if len(strips) > 1:
        w, h = strips[0].size
        sheet = Image.new("RGB", (w, h * len(strips)))
        for i, s in enumerate(strips):
            sheet.paste(s, (0, i * h))
        sheet.save(os.path.join(OUT, "family_overview.png"), optimize=True)


if __name__ == "__main__":
    main()

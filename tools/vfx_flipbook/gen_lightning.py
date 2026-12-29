"""Anime lightning flipbook, drawn in code (no image generator): 4 white layers (glow, rim, mid, core), each a 4x4 sheet of 16 frames, 1024 px.

Layers are white with an alpha mask, to be tinted in game (the way the Roblox VFX method does it); nothing is drawn within 4 px of a cell edge so
frames never bleed into each other. Deterministic (fixed seeds). Writes the four layer sheets and a tinted preview to docs/vfx_flipbook/.

    python tools/vfx_flipbook/gen_lightning.py
"""
import math
import os
import random

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

OUT = os.path.join(os.path.dirname(__file__), "..", "..", "docs", "vfx_flipbook")
CELL, GRID, FRAMES, EDGE = 256, 4, 16, 4
SS = 2
TINT = {"glow": (0.25, 0.50, 1.00), "rim": (0.45, 0.72, 1.00), "mid": (0.80, 0.90, 1.00), "core": (1.00, 1.00, 1.00)}
WIDTH = {"glow": 26, "rim": 9, "mid": 4, "core": 1.6}      # stroke width in px at CELL scale
BLUR = {"glow": 12, "rim": 3.5, "mid": 1.2, "core": 0.5}


def bolt(rng, p0, p1, depth, spread):
    """Midpoint displacement polyline from p0 to p1."""
    pts = [p0, p1]
    for _ in range(depth):
        nxt = [pts[0]]
        for a, b in zip(pts, pts[1:]):
            mx, my = (a[0] + b[0]) / 2, (a[1] + b[1]) / 2
            dx, dy = b[0] - a[0], b[1] - a[1]
            n = math.hypot(dx, dy) or 1
            off = rng.uniform(-1, 1) * spread * n * 0.5
            nxt += [(mx - dy / n * off, my + dx / n * off), b]
        pts = nxt
        spread *= 0.9
    return pts


def skeleton(seed):
    """The main bolt and its branches: (polyline, strength, start fraction); the main has strength 1, a branch 0.55 and grows only after the main reached it."""
    rng = random.Random(seed)
    main = bolt(rng, (128, 16), (128 + rng.uniform(-30, 30), 238), 5, 0.55)
    parts = [(main, 1.0, 0.0)]
    for _ in range(3):
        i = rng.randrange(len(main) // 5, len(main) * 4 // 5)
        a = main[i]
        ang = math.pi / 2 + rng.choice([-1, 1]) * rng.uniform(0.35, 0.9)
        ln = rng.uniform(40, 80)
        b = (a[0] + math.cos(ang) * ln, a[1] + math.sin(ang) * ln * 0.8)
        parts.append((bolt(rng, a, b, 4, 0.6), 0.55, i / (len(main) - 1)))      # third: where on the main bolt it starts (0..1)
    return parts


def envelope(f):
    """(reveal fraction 0..1, brightness 0..1) of frame f: strikes down fast, flashes, flickers and fades."""
    t = f / (FRAMES - 1)
    reveal = min(1.0, t / 0.22)
    if f == 0:
        return 0.0, 0.0                                     # the first frame is the dark before the strike
    if t < 0.22:
        bright = 0.55 + 0.45 * (t / 0.22)
    else:
        bright = max(0.0, 1.0 - (t - 0.22) / 0.78) ** 1.6
        bright *= 0.75 + 0.25 * math.cos(f * 2.7)          # flicker
    return reveal, bright


def window():
    """0 within EDGE+2 px of the cell edge, easing to 1 by 28 px in."""
    ax = np.arange(CELL, dtype=np.float32)
    d = np.minimum(ax, CELL - 1 - ax)
    w = np.clip((d - (EDGE + 2)) / (28 - (EDGE + 2)), 0, 1)
    w = w * w * (3 - 2 * w)
    return np.outer(w, w)


def draw_frame(layer, f, parts, win):
    reveal, bright = envelope(f)
    if bright <= 0.001:
        return np.zeros((CELL, CELL), np.float32)
    big = CELL * SS
    img = Image.new("L", (big, big), 0)
    d = ImageDraw.Draw(img)
    jit = random.Random(1000 + f)
    for pts, strength, start in parts:
        r = reveal if start == 0.0 else (reveal - start) / (1 - start)
        if r <= 0.0:
            continue
        n = max(2, int(len(pts) * r))
        line = [(x * SS + jit.uniform(-1, 1) * 2 * SS, y * SS + jit.uniform(-1, 1) * 1.2 * SS) for x, y in pts[:n]]
        w = max(1, int(WIDTH[layer] * SS * (0.55 + 0.45 * strength) * (0.7 + 0.3 * bright)))
        d.line(line, fill=int(255 * strength), width=w, joint="curve")
    img = img.resize((CELL, CELL), Image.LANCZOS).filter(ImageFilter.GaussianBlur(BLUR[layer]))
    a = np.asarray(img, np.float32) / 255.0
    gain = {"glow": 0.55, "rim": 0.8, "mid": 1.0, "core": 1.0}[layer]
    return np.clip(a * bright * gain, 0, 1) * win


def main():
    os.makedirs(OUT, exist_ok=True)
    parts = skeleton(7)
    win = window()
    sheets = {}
    for layer in WIDTH:
        sheet = np.zeros((CELL * GRID, CELL * GRID), np.float32)
        for f in range(FRAMES):
            r, c = divmod(f, GRID)
            sheet[r * CELL:(r + 1) * CELL, c * CELL:(c + 1) * CELL] = draw_frame(layer, f, parts, win)
        sheets[layer] = sheet
        rgba = np.zeros((CELL * GRID, CELL * GRID, 4), np.uint8)
        rgba[..., :3] = 255
        rgba[..., 3] = np.round(sheet * 255).astype(np.uint8)
        Image.fromarray(rgba, "RGBA").save(os.path.join(OUT, f"lightning_{layer}.png"), optimize=True)
        # the edge rule, checked on the pixels just written
        for f in range(FRAMES):
            r, c = divmod(f, GRID)
            cell = sheet[r * CELL:(r + 1) * CELL, c * CELL:(c + 1) * CELL]
            edge = np.concatenate([cell[:EDGE].ravel(), cell[-EDGE:].ravel(), cell[:, :EDGE].ravel(), cell[:, -EDGE:].ravel()])
            assert edge.max() == 0, f"{layer} frame {f} draws within {EDGE}px of its cell edge"
    # tinted preview: each layer tinted, added over a dark sky (what the game does with the white layers)
    bg = np.array([9, 11, 22], np.float32)
    prev = np.tile(bg, (CELL * GRID, CELL * GRID, 1))
    for layer, sheet in sheets.items():
        prev += sheet[..., None] * np.array(TINT[layer], np.float32) * 255 * 0.9
    Image.fromarray(np.clip(prev, 0, 255).astype(np.uint8)).save(os.path.join(OUT, "lightning_preview_sheet.png"), optimize=True)
    strip = [0, 2, 3, 4, 6, 9, 12, 15]
    cells = [np.clip(prev[(f // GRID) * CELL:(f // GRID + 1) * CELL, (f % GRID) * CELL:(f % GRID + 1) * CELL], 0, 255).astype(np.uint8) for f in strip]
    Image.fromarray(np.concatenate(cells, axis=1)).save(os.path.join(OUT, "lightning_preview_strip.png"), optimize=True)
    print("wrote 4 layer sheets + 2 previews to", os.path.abspath(OUT))


if __name__ == "__main__":
    main()

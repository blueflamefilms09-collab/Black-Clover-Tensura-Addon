"""Anime fireball burst flipbook, drawn in code (no image generator): 4 white layers (glow, rim, mid, core), each a 4x4 sheet of 16 frames, 2048 px (hero tier, 512 px cells).

Same method and checks as gen_lightning.py: white layers with an alpha mask, tinted in game; nothing within 4 px of a cell edge; deterministic.
Writes docs/vfx_flipbook/fire_{glow,rim,mid,core}.png and a tinted preview (fire_preview_strip.png, fire_preview_sheet.png).

    python tools/vfx_flipbook/gen_fire.py
"""
import math
import os

import numpy as np
from PIL import Image, ImageFilter

OUT = os.path.join(os.path.dirname(__file__), "..", "..", "docs", "vfx_flipbook")
CELL, GRID, FRAMES, EDGE = 512, 4, 16, 8           # 2048 px sheets (hero tier); the margin is the same 1/64 of a cell as the 1024 px sheets
TINT = {"glow": (1.00, 0.30, 0.04), "rim": (1.00, 0.52, 0.10), "mid": (1.00, 0.82, 0.36), "core": (1.00, 0.97, 0.86)}
LAYERS = ("glow", "rim", "mid", "core")

YY, XX = np.mgrid[0:CELL, 0:CELL].astype(np.float32)
CX, CY = CELL / 2, CELL * 0.56                      # the fire sits a little low in the cell: flames rise
DX, DY = XX - CX, YY - CY
RAD = np.hypot(DX, DY)
THETA = np.arctan2(DX, -DY)                         # 0 = straight up
UPNESS = np.cos(THETA)

# three sine waves make the flame tongues; each tongue count turns at its own speed, so the outline licks upward
WAVES = [(5, 0.9, 0.55), (8, 2.1, -0.8), (13, 4.0, 1.3), (21, 0.4, -1.7), (34, 3.3, 2.2)]     # (tongues, phase, turn speed per frame): 2048 px tier has two finer octaves


def ease_out(t):
    return 1 - (1 - t) ** 3


def smooth(a):
    a = np.clip(a, 0, 1)
    return a * a * (3 - 2 * a)


def tongues(f, amp):
    """Flame tips: narrow peaks with broad valleys (0.5+0.5 sin)^3, strong on top, weak underneath so the bottom stays round."""
    s = np.zeros_like(THETA)
    wsum = 0.0
    for n, ph, sp in WAVES:
        w = 1.0 / n ** 0.55
        s += w * ((0.5 + 0.5 * np.sin(n * THETA + ph + sp * f * 0.5)) ** 3 - 0.18)
        wsum += w
    top = 0.35 + 0.65 * np.maximum(UPNESS, 0) ** 0.7
    return amp * 2.6 * top * s / wsum


def body(radius, f, amp, soft=5.0):
    """A flame silhouette: a disc whose edge is licked into tongues, taller upward than down."""
    shape = 1 + 0.38 * np.maximum(UPNESS, 0) - 0.18 * np.maximum(-UPNESS, 0)
    rb = radius * shape * (1 + tongues(f, amp))
    return np.clip((rb - RAD) / soft + 0.5, 0, 1)


def envelope(f):
    t = f / (FRAMES - 1)
    if f == 0:
        return 0.0, 0.0
    radius = 28 + 76 * ease_out(min(1.0, t / 0.55))
    if t > 0.55:
        radius *= 1 - 0.30 * ((t - 0.55) / 0.45)        # the fireball sinks back as it burns out
    bright = min(1.0, f / 2.0) * (1 - max(0.0, (t - 0.5) / 0.5)) ** 1.25
    return radius, bright


def window():
    ax = np.arange(CELL, dtype=np.float32)
    d = np.minimum(ax, CELL - 1 - ax)
    w = smooth((d - (EDGE + 4)) / (56 - (EDGE + 4)))
    return np.outer(w, w)


def streaks(f):
    """Flame streaks inside the body: vertical, stretched, rising frame by frame."""
    n = 0.5 + 0.5 * np.sin(DX * 0.085 + 1.7 * np.sin(DY * 0.021 - f * 0.55) + np.sin(DX * 0.031 + 2.0))
    r = 0.5 + 0.5 * np.sin(DX * 0.19 + np.sin(DY * 0.05 - f * 0.9) * 2.2)
    return 0.62 + 0.38 * (0.6 * n + 0.4 * r)


def embers(f, radius):
    """Small bright dots thrown out of the fireball (deterministic)."""
    out = np.zeros((CELL, CELL), np.float32)
    rng = np.random.RandomState(11)
    t = f / (FRAMES - 1)
    for _ in range(60):
        ang = rng.uniform(-2.3, 2.3)                    # mostly upward
        speed = rng.uniform(0.7, 1.9)
        start = rng.uniform(0.06, 0.4)
        size = rng.uniform(4.0, 9.0)
        life = (t - start) / 0.5
        if life <= 0 or life >= 1:
            continue
        d = radius * (0.85 + speed * 1.2 * life)
        x, y = CX + math.sin(ang) * d, CY - math.cos(ang) * d * 1.15 - 28 * life * life
        fade = (1 - life) ** 1.3
        r2 = size * (1 - 0.5 * life)
        x0, x1, y0, y1 = int(x - 3 * r2), int(x + 3 * r2) + 1, int(y - 3 * r2), int(y + 3 * r2) + 1
        if x0 < 0 or y0 < 0 or x1 > CELL or y1 > CELL:
            continue
        gx, gy = np.meshgrid(np.arange(x0, x1) - x, np.arange(y0, y1) - y)
        out[y0:y1, x0:x1] = np.maximum(out[y0:y1, x0:x1], np.exp(-(gx * gx + gy * gy) / (2 * r2 * r2 * 0.5)) * fade)
    return out


def draw_frame(layer, f, win):
    radius, bright = envelope(f)
    if bright <= 0.001:
        return np.zeros((CELL, CELL), np.float32)
    t = f / (FRAMES - 1)
    if layer == "glow":
        a = body(radius * 1.25, f, 0.10, 16.0)
        a = np.asarray(Image.fromarray(np.clip(a * 255, 0, 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(22)), np.float32) / 255.0 * 0.62
    elif layer == "rim":
        a = np.clip(body(radius, f, 0.30) - body(radius * 0.74, f + 3, 0.22), 0, 1)
        a = np.maximum(a, embers(f, radius))
        a = np.asarray(Image.fromarray(np.clip(a * 255, 0, 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(2.2)), np.float32) / 255.0 * 0.9
    elif layer == "mid":
        a = body(radius * 0.74, f + 3, 0.22) * streaks(f)
        a = np.asarray(Image.fromarray(np.clip(a * 255, 0, 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(1.6)), np.float32) / 255.0
    else:
        a = body(radius * 0.38 * (1 - 0.45 * t), f + 6, 0.12)
        a = np.asarray(Image.fromarray(np.clip(a * 255, 0, 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(4.4)), np.float32) / 255.0
    return np.clip(a * bright, 0, 1) * win


def main():
    os.makedirs(OUT, exist_ok=True)
    win = window()
    sheets = {}
    for layer in LAYERS:
        sheet = np.zeros((CELL * GRID, CELL * GRID), np.float32)
        for f in range(FRAMES):
            r, c = divmod(f, GRID)
            sheet[r * CELL:(r + 1) * CELL, c * CELL:(c + 1) * CELL] = draw_frame(layer, f, win)
        sheets[layer] = sheet
        rgba = np.zeros((CELL * GRID, CELL * GRID, 4), np.uint8)
        rgba[..., :3] = 255
        rgba[..., 3] = np.round(sheet * 255).astype(np.uint8)
        Image.fromarray(rgba, "RGBA").save(os.path.join(OUT, f"fire_{layer}.png"), optimize=True)
        for f in range(FRAMES):                       # the edge rule, checked on the pixels just written
            r, c = divmod(f, GRID)
            cell = sheet[r * CELL:(r + 1) * CELL, c * CELL:(c + 1) * CELL]
            edge = np.concatenate([cell[:EDGE].ravel(), cell[-EDGE:].ravel(), cell[:, :EDGE].ravel(), cell[:, -EDGE:].ravel()])
            assert edge.max() == 0, f"{layer} frame {f} draws within {EDGE}px of its cell edge"
    bg = np.array([9, 11, 22], np.float32)
    prev = np.tile(bg, (CELL * GRID, CELL * GRID, 1))
    for layer, sheet in sheets.items():
        prev += sheet[..., None] * np.array(TINT[layer], np.float32) * 255 * 0.9
    Image.fromarray(np.clip(prev, 0, 255).astype(np.uint8)).save(os.path.join(OUT, "fire_preview_sheet.png"), optimize=True)
    strip = [1, 2, 3, 4, 6, 9, 12, 15]
    cells = [np.clip(prev[(f // GRID) * CELL:(f // GRID + 1) * CELL, (f % GRID) * CELL:(f % GRID + 1) * CELL], 0, 255).astype(np.uint8) for f in strip]
    Image.fromarray(np.concatenate(cells, axis=1)).save(os.path.join(OUT, "fire_preview_strip.png"), optimize=True)
    print("wrote 4 fire layer sheets + 2 previews to", os.path.abspath(OUT))


if __name__ == "__main__":
    main()

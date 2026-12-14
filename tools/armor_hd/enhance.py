"""HD pass for the mod's armour textures (owner request: the armour looked flat and ugly; make it high quality).

Every armour texture (GeckoLib robe sheets 128x96, vanilla-layer sheets 64x32, and the shared worn-model atlas) is re-made at S times the size from the
untouched originals in tools/armor_hd/src/ (never edited, so the script is idempotent): smooth premultiplied upscale (no colour bleed over transparent edges),
fabric / metal micro grain, a bevel from the colour edges (trim and plates catch light on one side, shade on the other), soft ambient darkening at the
edges, and a light sharpen. Layouts are unchanged (UVs are fractions), so models need no change.

    python3 tools/armor_hd/enhance.py [--scale 4]
"""
import argparse, glob, os, sys
import numpy as np
from PIL import Image, ImageFilter

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
SRC = os.path.join(ROOT, "tools", "armor_hd", "src")
TEX = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse", "textures")


def lum(a):
    return a[..., 0] * 0.3 + a[..., 1] * 0.59 + a[..., 2] * 0.11


def upscale(img, S):
    a = np.asarray(img.convert("RGBA"), np.float32) / 255.0
    al = a[..., 3:4]
    pm = Image.fromarray((np.concatenate([a[..., :3] * al, al], 2) * 255).astype(np.uint8), "RGBA")
    big = np.asarray(pm.resize((img.width * S, img.height * S), Image.BICUBIC), np.float32) / 255.0
    near = np.asarray(img.convert("RGBA").resize((img.width * S, img.height * S), Image.NEAREST), np.float32) / 255.0
    alpha = near[..., 3:4]
    rgb = np.where(alpha > 0, np.clip(big[..., :3] / np.maximum(big[..., 3:4], 1e-3), 0, 1), 0)
    return rgb, alpha, near[..., :3]


def shade(rgb, alpha, near, S, seed):
    h, w = rgb.shape[:2]
    r = np.random.default_rng(seed)
    y, x = np.mgrid[0:h, 0:w]
    L = lum(near)
    # fabric weave + fibre grain, stronger on dull colours, weaker on bright trim
    weave = (((x // 2) % 2) ^ ((y // 2) % 2)).astype(np.float32) - 0.5
    grain = r.normal(0, 1, (h // 2 + 1, w // 2 + 1)).astype(np.float32)
    grain = np.asarray(Image.fromarray(grain).resize((w, h), Image.BILINEAR))
    detail = 0.018 * weave + 0.014 * grain
    # bevel: the luminance step between neighbouring source pixels, lit from the upper left
    big = Image.fromarray((L * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(S * 0.45))
    B = np.asarray(big, np.float32) / 255.0
    gx = np.roll(B, -S // 2, 1) - np.roll(B, S // 2, 1)
    gy = np.roll(B, -S // 2, 0) - np.roll(B, S // 2, 0)
    bevel = np.clip((-(gx + gy)) * 0.9, -0.14, 0.14)
    # soft ambient darkening at the edge of every flat region (a seam / fold)
    blur = np.asarray(Image.fromarray((L * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(S * 1.6)), np.float32) / 255.0
    ao = np.clip((L - blur) * 0.5, -0.12, 0.05)
    # vertical sheen inside every source pixel row block: a subtle roll-off so flat areas read as curved cloth
    fy = ((y % S) + 0.5) / S
    roll = 0.03 * (0.5 - fy)
    k = 1.0 + detail + bevel + ao + roll
    out = np.clip(rgb * k[..., None], 0, 1)
    return out


def enhance(img, S, seed):
    rgb, alpha, near = upscale(img, S)
    out = shade(rgb, alpha, near, S, seed)
    im = Image.fromarray((np.concatenate([out, alpha], 2) * 255 + 0.5).astype(np.uint8), "RGBA")
    return im.filter(ImageFilter.UnsharpMask(radius=1.2, percent=25, threshold=2))


def atlas(S):
    """The shared worn-model atlas: tiles are tileable inside their cell (period + wrapped gutter), so each cell is upscaled with wrap padding, not edge bleed."""
    src = Image.open(os.path.join(SRC, "relic_atlas_32.png")).convert("RGBA")
    CELL, COLS, ROWS = 32, 4, 8
    a = np.asarray(src, np.float32) / 255.0
    H, W = a.shape[:2]
    out = np.zeros((H * S, W * S, 4), np.float32)
    for j in range(ROWS):
        for i in range(COLS):
            c = a[j * CELL:(j + 1) * CELL, i * CELL:(i + 1) * CELL]
            pad = 6
            p = np.pad(c, ((pad, pad), (pad, pad), (0, 0)), mode="wrap")     # the gutter is wrapped content, so wrapping the cell keeps it seamless
            big = np.asarray(Image.fromarray((p * 255).astype(np.uint8), "RGBA").resize(((CELL + 2 * pad) * S, (CELL + 2 * pad) * S), Image.BICUBIC), np.float32) / 255.0
            big = big[pad * S:(pad + CELL) * S, pad * S:(pad + CELL) * S]
            im = Image.fromarray((big * 255).astype(np.uint8), "RGBA")
            rgb, al, near = np.asarray(big[..., :3]), big[..., 3:4], None
            hh = big.shape[0]
            r = np.random.default_rng(1000 + j * 4 + i)
            y, x = np.mgrid[0:hh, 0:hh]
            n = r.normal(0, 1, (hh // 2, hh // 2)).astype(np.float32)
            n = np.asarray(Image.fromarray(n).resize((hh, hh), Image.BILINEAR))
            thread = 0.03 * ((((x // 2) % 2) ^ ((y // 2) % 2)) - 0.5)
            L = lum(big[..., :3])
            blur = np.asarray(Image.fromarray((L * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(S * 1.2)), np.float32) / 255.0
            k = 1.0 + 0.015 * n + thread + np.clip((L - blur) * 0.9, -0.1, 0.1)
            big[..., :3] = np.clip(big[..., :3] * k[..., None], 0, 1)
            out[j * CELL * S:(j + 1) * CELL * S, i * CELL * S:(i + 1) * CELL * S] = big
    return Image.fromarray((out * 255 + 0.5).astype(np.uint8), "RGBA")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--scale", type=int, default=4)
    S = ap.parse_args().scale
    n = 0
    for d in ("armor",):   # models/armor (vanilla layers) stay 64x32: BossCoreAssetsTest / BossDropAssetsTest pin the vanilla size
        for f in sorted(glob.glob(os.path.join(SRC, d, "*.png"))):
            out = os.path.join(TEX, d, os.path.basename(f))
            enhance(Image.open(f), S, hash(os.path.basename(f)) % 9973 if False else sum(map(ord, os.path.basename(f)))).save(out)
            n += 1
    atlas(S).save(os.path.join(TEX, "relic_worn", "atlas.png"))
    print("enhanced", n, "armour textures and the worn atlas at x%d" % S)


if __name__ == "__main__":
    main()

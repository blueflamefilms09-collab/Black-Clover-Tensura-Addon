"""Follower-kit skill icons (lane KIT-A, docs/gacha/follower_kits.md). Offline, deterministic, Pillow + numpy only; no uploads, no paid tools (skill-icon rules).

Why a small painter of its own: the follower kits add ~25 new skills that need icons in the repo's v3 style (native 32 px pixel art, hard masks, flat 4-tone shading
lit from the top left, 1 px selective outline, banded background, class frame: cyan = Unique, gold = Extra / Ultimate, rank pips on Ultimates). Each skill is a list
of primitives (a motif) in 32 px coordinates plus a 4-colour palette taken from its character's card; shapes are drawn at 8x, cut to a hard mask, then shaded.

  python tools/kit_icons/forge.py                 write textures/skill/<id>.png (32 px) + docs/owner/handoff/kit-a_icons/{16,64}/<id>.png + the contact sheet
  python tools/kit_icons/forge.py --only a,b      only those ids
Animated strips (Ultimates only, 12 frames, frametime 4, same rule as the repo's icon index) come from --anim and are written to textures/skill/anim/<id>_anim.png.
"""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
TEX = os.path.join(ROOT, "src/main/resources/assets/anime_multiverse/textures/skill")
HAND = os.path.join(ROOT, "docs/owner/handoff/kit-a_icons")
sys.path.insert(0, HERE)
from motifs import ICONS  # noqa: E402

SS = 8
N = 32


def hexrgb(h):
    return ((h >> 16) & 255, (h >> 8) & 255, h & 255)


def shade(c, f):
    return tuple(max(0, min(255, int(round(v * f)))) for v in c)


def mix(a, b, t):
    return tuple(int(round(a[i] * (1 - t) + b[i] * t)) for i in range(3))


def shape_mask(prim):
    im = Image.new("L", (N * SS, N * SS), 0)
    d = ImageDraw.Draw(im)
    k = prim[0]
    if k == "poly":
        d.polygon([(x * SS, y * SS) for x, y in prim[1]], fill=255)
    elif k == "circle":
        _, cx, cy, r = prim[:4]
        d.ellipse([(cx - r) * SS, (cy - r) * SS, (cx + r) * SS, (cy + r) * SS], fill=255)
    elif k == "ellipse":
        _, cx, cy, rx, ry = prim[:5]
        d.ellipse([(cx - rx) * SS, (cy - ry) * SS, (cx + rx) * SS, (cy + ry) * SS], fill=255)
    elif k == "rect":
        _, x0, y0, x1, y1 = prim[:5]
        d.rectangle([x0 * SS, y0 * SS, x1 * SS, y1 * SS], fill=255)
    elif k == "line":
        _, x0, y0, x1, y1, w = prim[:6]
        d.line([x0 * SS, y0 * SS, x1 * SS, y1 * SS], fill=255, width=max(1, int(w * SS)))
    elif k == "arc":
        _, cx, cy, r, a0, a1, w = prim[:7]
        d.arc([(cx - r) * SS, (cy - r) * SS, (cx + r) * SS, (cy + r) * SS], a0, a1, fill=255, width=max(1, int(w * SS)))
    a = np.asarray(im.resize((N, N), Image.BOX), dtype=np.float32) / 255.0
    return a >= 0.45


def shifted(m, dx, dy):
    out = np.zeros_like(m)
    ys, xs = slice(max(0, dy), N + min(0, dy)), slice(max(0, dx), N + min(0, dx))
    yd, xd = slice(max(0, -dy), N + min(0, -dy)), slice(max(0, -dx), N + min(0, -dx))
    out[ys, xs] = m[yd, xd]
    return out


def dilate(m):
    o = m.copy()
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        o |= shifted(m, dx, dy)
    return o


def paint(spec, frame_t=None):
    """One 32x32 RGBA array for an icon spec."""
    pal = [hexrgb(c) for c in spec["pal"]]            # 0 main, 1 second, 2 accent/glow, 3 dark background
    bgc = pal[3]
    img = np.zeros((N, N, 4), dtype=np.uint8)
    # banded background with a lit centre (no gradients)
    yy, xx = np.mgrid[0:N, 0:N]
    d = np.sqrt((xx - 15.5) ** 2 + (yy - 15.5) ** 2)
    band = np.where(d < 7, 1.45, np.where(d < 11, 1.2, np.where(d < 15, 1.0, 0.8)))
    for y in range(N):
        for x in range(N):
            img[y, x, :3] = shade(bgc, band[y, x])
    img[:, :, 3] = 255
    prims = spec["motif"](frame_t) if callable(spec["motif"]) else spec["motif"]
    union = np.zeros((N, N), dtype=bool)
    layers = []
    for pr in prims:
        m = shape_mask(pr)
        col = pal[pr[-1]] if isinstance(pr[-1], int) else pr[-1]
        layers.append((m, col))
        union |= m
    # outline of the whole motif in a dark version of the background
    outl = dilate(union) & ~union
    for y, x in zip(*np.nonzero(outl)):
        img[y, x, :3] = shade(bgc, 0.35)
    for m, col in layers:
        hi = m & ~shifted(m, 1, 1)                      # lit edge (top left)
        lo = m & ~shifted(m, -1, -1)                    # shadow edge (bottom right)
        for y, x in zip(*np.nonzero(m)):
            img[y, x, :3] = col
        for y, x in zip(*np.nonzero(lo)):
            img[y, x, :3] = shade(col, 0.62)
        for y, x in zip(*np.nonzero(hi)):
            img[y, x, :3] = mix(col, (255, 255, 255), 0.35)
        core = m & ~dilate(~m)
        for y, x in zip(*np.nonzero(core & ~hi & ~lo)):
            img[y, x, :3] = shade(col, 1.06)
    # frame: 1 px ring in the class colour, 1 px dark outside, rounded corners
    cls = spec["kind"]
    ring = (80, 220, 235) if cls == "unique" else (255, 190, 60)
    edge = np.zeros((N, N), dtype=bool)
    edge[0, :] = edge[-1, :] = edge[:, 0] = edge[:, -1] = True
    inner = np.zeros((N, N), dtype=bool)
    inner[1, 1:-1] = inner[-2, 1:-1] = inner[1:-1, 1] = inner[1:-1, -2] = True
    for y, x in zip(*np.nonzero(edge)):
        img[y, x, :3] = shade(ring, 0.35)
    for y, x in zip(*np.nonzero(inner)):
        img[y, x, :3] = ring
    for y, x in zip(*np.nonzero(shifted(inner, 1, 1) & ~inner & ~edge & shifted(~edge, 0, 0))):
        pass
    for (cx, cy) in ((0, 0), (31, 0), (0, 31), (31, 31)):
        img[cy, cx, 3] = 0
    for (cx, cy) in ((1, 0), (0, 1), (30, 0), (31, 1), (0, 30), (1, 31), (31, 30), (30, 31)):
        img[cy, cx, :3] = shade(ring, 0.35)
    if cls == "ultimate":                                # rank pips (five) along the bottom inside the ring
        for i in range(5):
            img[29, 9 + i * 3, :3] = (255, 255, 255)
            img[29, 10 + i * 3, :3] = (255, 230, 150)
    return img


def to_img(a):
    return Image.fromarray(a, "RGBA")


def main(argv):
    only = None
    if "--only" in argv:
        only = set(argv[argv.index("--only") + 1].split(","))
    anim = "--anim" in argv
    os.makedirs(os.path.join(HAND, "16"), exist_ok=True)
    os.makedirs(os.path.join(HAND, "64"), exist_ok=True)
    done = []
    for iid, spec in ICONS.items():
        if only and iid not in only:
            continue
        im = to_img(paint(spec))
        im.save(os.path.join(TEX, iid + ".png"))
        im.resize((16, 16), Image.BOX).save(os.path.join(HAND, "16", iid + ".png"))
        im.resize((64, 64), Image.NEAREST).save(os.path.join(HAND, "64", iid + ".png"))
        if anim and spec["kind"] == "ultimate":
            frames = [to_img(paint(spec, t / 12.0)) for t in range(12)]
            strip = Image.new("RGBA", (N, N * 12))
            for i, f in enumerate(frames):
                strip.paste(f, (0, i * N))
            os.makedirs(os.path.join(TEX, "anim"), exist_ok=True)
            strip.save(os.path.join(TEX, "anim", iid + "_anim.png"))
            with open(os.path.join(TEX, "anim", iid + "_anim.png.mcmeta"), "w") as f:
                f.write('{"animation":{"frametime":4}}\n')
        done.append(iid)
    # contact sheet: native, x4 and x1 rows on dark and light
    if done:
        cols = 8
        rows = (len(done) + cols - 1) // cols
        sheet = Image.new("RGBA", (cols * 136, rows * 150 + 8), (24, 24, 30, 255))
        for i, iid in enumerate(done):
            im = Image.open(os.path.join(TEX, iid + ".png")).convert("RGBA")
            cx, cy = (i % cols) * 136 + 4, (i // cols) * 150 + 4
            sheet.alpha_composite(im.resize((128, 128), Image.NEAREST), (cx, cy))
            sheet.alpha_composite(im, (cx + 2, cy + 130))
            sheet.alpha_composite(im.resize((16, 16), Image.BOX), (cx + 40, cy + 134))
        sheet.save(os.path.join(HAND + "_sheet.png")) if False else sheet.save(os.path.join(ROOT, "docs/owner/handoff/kit-a_icons.png"))
    print("wrote", len(done), "icons")


if __name__ == "__main__":
    main(sys.argv[1:])

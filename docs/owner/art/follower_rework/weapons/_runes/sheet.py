"""Draws rune_sheet.png (offline software render, not the game). The passes copy the mod's: a cut-out body pass with back faces
culled, then an additive full-bright glow pass that does not write depth. No bloom or blur is added.

    python sheet.py [element ...]     # with names: only those panels, to sheet_part.png in the temp folder"""
import math
import os
import sys
import tempfile

import numpy as np
from PIL import Image, ImageDraw, ImageFont

import runes as R
from alphabets import ELEMENTS, glyphs
from art import CELL, HERE, mask, rgb

SW, SH, SS = 330, 430, 2
BG = (17, 19, 31)
FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf"
font = lambda s, b=False: ImageFont.truetype(FONT % ("-Bold" if b else ""), s)
TEX = {}


def tex(name):
    if name not in TEX: TEX[name] = np.asarray(Image.open(os.path.join(HERE, "textures", name + ".png")).convert("RGBA"), float)
    return TEX[name]


def camera(p, yaw=-22, pitch=14, dist=46, zoom=880, mid=-3.2):
    y, t = math.radians(yaw), math.radians(pitch)
    x0, y0, z0 = p[0], p[1] - mid, p[2]
    x, z = x0 * math.cos(y) + z0 * math.sin(y), -x0 * math.sin(y) + z0 * math.cos(y)
    yy, z = y0 * math.cos(t) - z * math.sin(t), y0 * math.sin(t) + z * math.cos(t)
    d = dist - z
    return SW * SS / 2 + x * zoom / d * SS, SH * SS / 2 - yy * zoom / d * SS, d


def draw(img, zb, pts, uv, body, glow=None, tint=(1, 1, 1), passes="bg"):
    s = [camera(p) for p in pts]
    if (s[1][0] - s[0][0]) * (s[3][1] - s[0][1]) - (s[1][1] - s[0][1]) * (s[3][0] - s[0][0]) >= 0: return      # back face
    UV = [(uv[0], uv[3]), (uv[2], uv[3]), (uv[2], uv[1]), (uv[0], uv[1])]
    for tri in ((0, 1, 2), (0, 2, 3)):
        (x0, y0, d0), (x1, y1, d1), (x2, y2, d2) = [s[i] for i in tri]
        ar = (x1 - x0) * (y2 - y0) - (x2 - x0) * (y1 - y0)
        if abs(ar) < 1e-6: continue
        xa, xb = max(0, int(min(x0, x1, x2))), min(SW * SS - 1, int(max(x0, x1, x2)) + 1)
        ya, yb = max(0, int(min(y0, y1, y2))), min(SH * SS - 1, int(max(y0, y1, y2)) + 1)
        if xa > xb or ya > yb: continue
        X, Y = np.meshgrid(np.arange(xa, xb + 1) + .5, np.arange(ya, yb + 1) + .5)
        w1 = ((X - x0) * (y2 - y0) - (x2 - x0) * (Y - y0)) / ar
        w2 = ((x1 - x0) * (Y - y0) - (X - x0) * (y1 - y0)) / ar
        w0 = 1 - w1 - w2
        inn = (w0 >= 0) & (w1 >= 0) & (w2 >= 0)
        if tri == (0, 2, 3): inn &= w1 > 0                      # the shared diagonal belongs to one triangle
        iz = w0 / d0 + w1 / d1 + w2 / d2
        U = (w0 * UV[tri[0]][0] / d0 + w1 * UV[tri[1]][0] / d1 + w2 * UV[tri[2]][0] / d2) / iz
        W = (w0 * UV[tri[0]][1] / d0 + w1 * UV[tri[1]][1] / d1 + w2 * UV[tri[2]][1] / d2) / iz
        view, z = img[ya:yb + 1, xa:xb + 1], zb[ya:yb + 1, xa:xb + 1]
        def sample(t):
            h, w = t.shape[:2]
            return t[np.clip((W * h).astype(int), 0, h - 1), np.clip((U * w).astype(int), 0, w - 1)]
        if "b" in passes:
            c = sample(body)
            on = inn & (c[..., 3] > 25) & (1 / iz < z)
            view[on] = (c[..., :3] * np.array(tint))[on]
            z[on] = (1 / iz)[on]
        if "g" in passes and glow is not None:
            c = sample(glow)
            on = inn & (1 / iz <= z + .02)
            view[on] += (c[..., :3] * c[..., 3:] / 255)[on]


def box(img, zb, x0, y0, z0, x1, y1, z1, col):
    t = np.array([[[*col, 255.]]])
    P = lambda *a: tuple(map(float, a))
    for pts, k in (([P(x0, y0, z1), P(x1, y0, z1), P(x1, y1, z1), P(x0, y1, z1)], .85), ([P(x1, y0, z1), P(x1, y0, z0), P(x1, y1, z0), P(x1, y1, z1)], .6),
                   ([P(x0, y0, z0), P(x0, y0, z1), P(x0, y1, z1), P(x0, y1, z0)], .7), ([P(x0, y1, z1), P(x1, y1, z1), P(x1, y1, z0), P(x0, y1, z0)], 1.15)):
        draw(img, zb, pts, (0, 0, 1, 1), t, tint=(k, k, k), passes="b")


def sample(el):
    img, zb = np.zeros((SH * SS, SW * SS, 3)), np.full((SH * SS, SW * SS), 1e9)
    img[:] = BG
    w = .95 if el == "earth" else .6
    for y in range(-19, -4): box(img, zb, -w, y, -w, w, y + 1, w, (92, 96, 112) if y % 2 else (84, 88, 104))
    box(img, zb, -w - .45, -4, -w - .45, w + .45, -3.2, w + .45, (128, 132, 150))
    m, k = mask(glyphs(el)[0][2]), 6.0 / 16                        # stand-in head: the element's first rune as a small block model
    pal = [rgb(c) for c in ELEMENTS[el][0]]
    for y in range(15, -1, -1):
        for x in range(16):
            if m[y, x]: box(img, zb, (x - 8) * k, 3 - (y + 1) * k, -.45, (x - 7) * k, 3 - y * k, .45, pal[1 if y < 5 else 2 if y < 12 else 3] * .8)
    parts = R.SAMPLES[el][1]()
    for ps in "bg":
        for p in parts:
            for t, pts, uv in p.quads: draw(img, zb, pts, uv, tex(t), tex(t + "_glow"), passes=ps)
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8)).resize((SW, SH), Image.LANCZOS), R.count(parts)


def panel(el):
    W, H, Z = 830, 452, 4
    pal = ELEMENTS[el][0]
    o = Image.new("RGB", (W, H), BG)
    d = ImageDraw.Draw(o)
    im, n = sample(el)
    o.paste(im, (6, 14))
    d.rectangle((0, 0, W - 1, H - 1), outline=pal[3])
    d.text((350, 10), el.upper(), font=font(24, True), fill=pal[1])
    d.text((350, 41), f"layout: {R.SAMPLES[el][0]}  ({n} quads)", font=font(14), fill=(190, 194, 208))
    b, g = Image.open(os.path.join(HERE, "textures", el + "_glyphs.png")), tex(el + "_glyphs_glow")
    for k, (name, _, _) in enumerate(glyphs(el)):
        x, y = 350 + k % 5 * 95, 64 + k // 5 * 120
        c = (k % 5 * CELL, k // 5 * CELL)
        base = Image.new("RGBA", (CELL, CELL), BG + (255,))
        base.alpha_composite(b.crop((*c, c[0] + CELL, c[1] + CELL)))
        a = np.asarray(base.convert("RGB"), float) + g[c[1]:c[1] + CELL, c[0]:c[0] + CELL, :3] * g[c[1]:c[1] + CELL, c[0]:c[0] + CELL, 3:] / 255 * .45
        o.paste(Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)).resize((CELL * Z, CELL * Z), 0), (x, y))
        d.text((x + CELL * Z / 2, y + CELL * Z + 6), name, font=font(12), fill=(214, 217, 228), anchor="mm")
    y = 312
    band = Image.open(os.path.join(HERE, "textures", el + "_band.png"))
    a = np.array(BG) + tex(el + "_band_glow")[..., :3] * tex(el + "_band_glow")[..., 3:] / 255 * .5
    s = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)).convert("RGBA")
    s.alpha_composite(band)
    o.paste(s.convert("RGB").resize((464, 62), 0), (352, y))
    for x0, bg in ((352, (126, 171, 255)), (588, (96, 140, 66))):    # the real size of a rune's pixels, on daylight sky and on grass
        t = Image.new("RGBA", (228, 52), bg + (255,))
        for k in range(10):
            c = (k % 5 * CELL, k // 5 * CELL)
            t.alpha_composite(b.crop((*c, c[0] + CELL, c[1] + CELL)), (k % 5 * 44 + 14, k // 5 * 26 + 1))
        o.paste(t.convert("RGB"), (x0, y + 72))
    return o


if __name__ == "__main__":
    els = sys.argv[1:] or list(ELEMENTS)
    cols = 3 if len(els) > 4 else 2
    ps = [panel(e) for e in els]
    w, h = ps[0].size
    top = 74
    o = Image.new("RGB", (cols * (w + 8) + 8, (len(ps) + cols - 1) // cols * (h + 8) + top), (9, 10, 17))
    d = ImageDraw.Draw(o)
    d.text((14, 8), "Rune alphabets for the staffs", font=font(26, True), fill=(240, 240, 248))
    d.text((14, 44), "Offline render, not the game. The grey pole and the block rune on top are stand-ins: every staff gets its own centrepiece. "
           "Small strips: the runes at 1 pixel per texel on sky and on grass, without glow.", font=font(15), fill=(176, 180, 196))
    for k, p in enumerate(ps): o.paste(p, (8 + k % cols * (w + 8), top + k // cols * (h + 8)))
    out = os.path.join(HERE, "rune_sheet.png") if not sys.argv[1:] else os.path.join(tempfile.gettempdir(), "sheet_part.png")
    o.save(out, optimize=True)
    print(out, o.size)

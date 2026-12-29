"""Paints all pictures of the grimoire screen. python make_art.py <out: .../textures/gui/summoner> [assets folder with geo/ and textures/ ...]
Every follower model in the given assets folders gets a portrait. Later folders win. Needs pillow and numpy; nothing of this goes into the jar except the PNG files."""
import glob, math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "creature_designer"))
from skin_render import draw, geo_quads

OUT = sys.argv[1]; K = 3                       # 3 picture pixels for 1 screen pixel
rng = np.random.default_rng(7)
HALF, TALL = 190, 238                          # one half of the open book
PAGE = (6, 10, 178, 202)                       # x, y, w, h of the paper inside the LEFT half (mirrored for the right one)


def noise(w, h, cell):
    a = rng.random((h // cell + 2, w // cell + 2)).astype("float32"); return np.asarray(Image.fromarray(a).resize((w + cell, h + cell), Image.BICUBIC))[:h, :w]

def rgb(h): return np.array([int(h[i:i + 2], 16) for i in (1, 3, 5)], float)

def half(left, leather, trim, paper, ink, rich):
    """One half of the open book: leather, metal edge, a stack of pages, the paper with a faint circle."""
    w, h = HALF * K, TALL * K; n = .55 * noise(w, h, 40) + .3 * noise(w, h, 12) + .15 * rng.random((h, w))
    a = np.zeros((h, w, 4)); a[..., :3] = rgb(leather) * (.72 + .5 * n[..., None]); a[..., 3] = 255
    yy, xx = np.mgrid[0:h, 0:w]; d = np.minimum(np.minimum(yy, h - 1 - yy), xx)            # distance to the outer edge (left half)
    for lo, hi, f in ((0, 3, .45), (3, 6, 1.25), (6, 9, .9), (9, 11, .5)):                  # metal line round the cover
        m = (d >= lo) & (d < hi); a[m, :3] = (rgb(trim) if lo else rgb(leather)) * f
    x0, y0, pw, ph = (v * K for v in PAGE); x0 += 6 * K // 2
    for i in range(5, 0, -1):                                                              # page edges
        a[y0 + i * 2:y0 + ph + i * 2, x0 - i * 2:w, :3] = rgb(paper) * (.62 + .07 * (i % 2)); a[y0 + ph + i * 2 - 1, x0 - i * 2:w, :3] = rgb(paper) * .42
    P = a[y0:y0 + ph, x0:w]; H, W = P.shape[:2]; q = .5 * noise(W, H, 70) + .3 * noise(W, H, 18) + .2 * rng.random((H, W))
    y, x = np.mgrid[0:H, 0:W]; e = np.minimum(np.minimum(y, H - y), x) / (26 * K); P[..., :3] = rgb(paper) * (.9 + .16 * q[..., None]) * (.8 + .2 * np.clip(e, 0, 1) ** .5)[..., None]
    s = (W - x) / (16 * K); P[..., :3] *= (.62 + .38 * np.clip(s, 0, 1) ** .6)[..., None]   # shadow in the fold
    im = Image.fromarray(a.clip(0, 255).astype("uint8")); o = Image.new("RGBA", im.size); g = ImageDraw.Draw(o); cx, cy, r = x0 + (w - x0) // 2, y0 + ph // 2, 70 * K; c = tuple(int(v) for v in rgb(ink))
    for f, t in ((1, 3), (.93, 1), (.62, 2)): g.ellipse((cx - r * f, cy - r * f, cx + r * f, cy + r * f), outline=(*c, 30), width=t)
    for k in (0, 1): g.polygon([(cx + r * .93 * math.cos(math.radians(90 * i + 45 * k)), cy + r * .93 * math.sin(math.radians(90 * i + 45 * k))) for i in range(4)], outline=(*c, 26))
    for i in range(36): t = math.radians(i * 10); g.line((cx + r * .94 * math.cos(t), cy + r * .94 * math.sin(t), cx + r * (.99 if i % 3 else 1.05) * math.cos(t), cy + r * (.99 if i % 3 else 1.05) * math.sin(t)), fill=(*c, 34), width=2)
    T = tuple(int(v) for v in rgb(trim)); D = tuple(int(v * .5) for v in rgb(trim)); L = tuple(min(255, int(v * 1.35)) for v in rgb(trim))
    for sy in (0, 1):                                                                      # corner plates
        f = lambda px, py: (px * K, py * K if not sy else h - 1 - py * K)
        g.polygon([f(0, 0), f(30, 0), f(24, 5), f(11, 8), f(8, 11), f(5, 24), f(0, 30)], fill=(*T, 255), outline=(*D, 255)); g.line([f(1, 1), f(27, 1)], fill=(*L, 255), width=2); g.line([f(1, 1), f(1, 27)], fill=(*L, 255), width=2)
        a0, b0 = f(6, 6); g.ellipse((a0 - 9, b0 - 9, a0 + 9, b0 + 9), fill=(*rgb(rich).astype(int), 255), outline=(*D, 255), width=2); g.ellipse((a0 - 5, b0 - 6, a0, b0 - 1), fill=(255, 255, 255, 170))
    im.alpha_composite(o); return im if left else im.transpose(Image.FLIP_LEFT_RIGHT)

def cover(leather, trim, rich, god):
    """The closed front, seen for half a second when the book opens."""
    w, h = HALF * K, TALL * K; n = .6 * noise(w, h, 36) + .25 * noise(w, h, 10) + .15 * rng.random((h, w)); a = np.zeros((h, w, 4), "uint8"); a[..., :3] = (rgb(leather) * (.75 + .55 * n[..., None])).clip(0, 255); a[..., 3] = 255
    im = Image.fromarray(a); g = ImageDraw.Draw(im); T = tuple(int(v) for v in rgb(trim)); D = tuple(int(v * .45) for v in rgb(trim)); cx, cy, r = w // 2, h // 2, 62 * K
    for i, c in ((0, D), (2, T), (6, D), (24, T), (27, D)): g.rectangle((i, i, w - 1 - i, h - 1 - i), outline=c, width=3 if c == T else 2)
    for f, t in ((1, 5), (.9, 2), (.56, 4)): g.ellipse((cx - r * f, cy - r * f, cx + r * f, cy + r * f), outline=T, width=t)
    for k in range(2): g.polygon([(cx + r * .9 * math.cos(math.radians(120 * i + 60 * k - 90)), cy + r * .9 * math.sin(math.radians(120 * i + 60 * k - 90))) for i in range(3)], outline=T, width=3)
    if god:
        for i in range(12): t = math.radians(30 * i); g.polygon([(cx + r * 1.06 * math.cos(t - .06), cy + r * 1.06 * math.sin(t - .06)), (cx + r * (1.34 if i % 2 else 1.22) * math.cos(t), cy + r * (1.34 if i % 2 else 1.22) * math.sin(t)), (cx + r * 1.06 * math.cos(t + .06), cy + r * 1.06 * math.sin(t + .06))], fill=T)
    g.ellipse((cx - 46, cy - 46, cx + 46, cy + 46), fill=tuple(int(v * .45) for v in rgb(rich)), outline=T, width=5); g.ellipse((cx - 36, cy - 36, cx + 36, cy + 36), fill=tuple(rgb(rich).astype(int))); g.ellipse((cx - 22, cy - 28, cx + 2, cy - 8), fill=(255, 255, 255))
    return im

# ---- emblems: drawn 8 times too large, then made small
def emblem(name, col):
    S = 512; im = Image.new("L", (S, S)); g = ImageDraw.Draw(im); c = S / 2; u = S * .42
    P = lambda *q: [(c + x * u, c - y * u) for x, y in q]
    E = lambda x, y, rx, ry, f=255: g.ellipse((c + (x - rx) * u, c - (y + ry) * u, c + (x + rx) * u, c - (y - ry) * u), fill=f)
    L = lambda w, *q, f=255: g.line(P(*q), fill=f, width=int(w * u), joint="curve")
    if name == "insect": E(0, -.35, .3, .5); E(0, .25, .24, .24); E(0, .6, .18, .17); [L(.09, (s * .15, y), (s * .65, y + .22), (s * .85, y - .25 + k * .05)) for s in (-1, 1) for k, y in enumerate((.3, 0, -.35))]; [L(.07, (s * .08, .7), (s * .4, 1)) for s in (-1, 1)]; L(.05, (-.25, -.25), (.25, -.25), f=0); L(.05, (-.25, -.5), (.25, -.5), f=0)
    if name == "beast": E(0, -.35, .5, .42); [E(x, y, .19, .26) for x, y in ((-.68, .12), (-.27, .55), (.27, .55), (.68, .12))]
    if name == "bird": g.polygon(P((-.85, -.9), (-.5, -.1), (-.2, .45), (.35, .85), (.95, .95), (.85, .35), (.55, -.15), (.1, -.5), (-.4, -.7)), fill=255); L(.06, (-.85, -.9), (.75, .75), f=0); [L(.05, (t, t - .05), (t + .42, t - .2), f=0) for t in (-.3, 0, .3)]
    if name == "grass": L(.1, (0, -.95), (.02, .1)); g.polygon(P((0, .05), (-.25, .55), (-.9, .75), (-.85, .25), (-.5, 0)), fill=255); g.polygon(P((.02, -.1), (.2, .55), (.75, .95), (.9, .4), (.6, 0)), fill=255); L(.05, (0, .05), (-.7, .6), f=0); L(.05, (.05, -.05), (.7, .75), f=0)
    if name == "stone": g.polygon(P((-.35, .95), (.45, .85), (.9, .1), (.6, -.8), (-.45, -.9), (-.9, -.05)), fill=255); L(.06, (-.35, .95), (-.15, .25), (-.9, -.05), f=0); L(.06, (-.15, .25), (.9, .1), f=0); L(.06, (-.15, .25), (.05, -.45), (-.45, -.9), f=0); L(.06, (.05, -.45), (.6, -.8), f=0)
    if name == "fish": E(-.15, 0, .68, .42); g.polygon(P((.4, 0), (.98, .5), (.8, 0), (.98, -.5)), fill=255); g.polygon(P((-.25, .35), (.2, .75), (.2, .3)), fill=255); E(-.52, .1, .08, .08, 0); L(.05, (-.28, .28), (-.2, 0), (-.28, -.28), f=0)
    if name == "spirit": g.polygon(P((0, 1), (.3, .5), (.62, .25), (.7, -.2), (.5, -.65), (0, -.95), (-.5, -.65), (-.7, -.2), (-.55, .3), (-.3, .1), (-.15, .5)), fill=255); g.polygon(P((.02, .25), (.28, -.15), (.22, -.55), (0, -.7), (-.22, -.55), (-.26, -.15)), fill=0); E(0, -.45, .1, .13)
    if name == "dragon": g.polygon(P((-1, 0), (-.5, .45), (0, .58), (.5, .45), (1, 0), (.5, -.42), (0, -.55), (-.5, -.42)), fill=255); E(0, 0, .42, .42, 0); E(0, 0, .34, .34); g.polygon(P((0, .34), (.09, 0), (0, -.34), (-.09, 0)), fill=0); [g.polygon(P((s * .35, .62), (s * .95, 1), (s * .72, .42)), fill=255) for s in (-1, 1)]
    if name == "angel": g.ellipse((c - .4 * u, c - 1 * u, c + .4 * u, c - .68 * u), outline=255, width=int(.1 * u)); [g.polygon(P((s * .08, .3), (s * .5, .62), (s * 1, .55), (s * .92, .15), (s * .78, -.2), (s * .58, -.5), (s * .32, -.8), (s * .1, -.35)), fill=255) for s in (-1, 1)]; [L(.05, (s * .2, y), (s * (.9 - k * .14), y - .1), f=0) for s in (-1, 1) for k, y in enumerate((.22, -.06, -.34))]
    if name == "god":
        for i in range(8): t = math.radians(45 * i + 90); r = 1 if i % 2 == 0 else .72; g.polygon(P((.42 * math.cos(t - .3), .42 * math.sin(t - .3)), (r * math.cos(t), r * math.sin(t)), (.42 * math.cos(t + .3), .42 * math.sin(t + .3))), fill=255)
        E(0, 0, .46, .46, 0); E(0, 0, .38, .38); E(0, 0, .2, .2, 0); E(0, 0, .1, .1)
    m = im.resize((64, 64), Image.LANCZOS); M = np.asarray(m, float) / 255; y = np.linspace(1.25, .8, 64)[:, None, None]; dark = np.asarray(m.filter(ImageFilter.MaxFilter(5)), float) / 255
    a = np.zeros((64, 64, 4)); a[..., :3] = rgb(col) * .28 * (1 - M[..., None]) + (rgb(col) * y).clip(0, 255) * M[..., None]; a[..., 3] = np.maximum(M, dark * .9) * 255; return Image.fromarray(a.clip(0, 255).astype("uint8"))

TYPES = dict(insect="#a8a03a", beast="#c07a3c", bird="#5aa6c8", grass="#5fa84a", stone="#9a9488", fish="#3f78c8", spirit="#9a6cd0", dragon="#cc4436", angel="#e2c25a", god="#f2e6b0")

def portrait(geo, tex):
    """The creature from the front left, whole body, on nothing."""
    q = geo_quads(geo, Image.open(tex)); P = np.array([p + i * u + j * v for p, u, v, *_ in q for i in (0, 1) for j in (0, 1)]); lo, hi = P.min(0), P.max(0)
    S, big = 384, max(hi - lo) * 1.5; bg = (255, 0, 255); im = np.asarray(draw(q, 35, 12, S / big, (big, big), (lo + hi) / 2, bg=bg)).copy(); on = ~(im == np.array(bg)).all(-1); ys, xs = np.where(on)
    a = np.dstack([im, on * 255]).astype("uint8"); a[~on] = 0; s = Image.fromarray(a).crop((xs.min(), ys.min(), xs.max() + 1, ys.max() + 1)); f = 120 / max(s.size)
    s = s.resize((max(1, round(s.width * f)), max(1, round(s.height * f))), Image.BOX); o = Image.new("RGBA", (128, 128)); edge = Image.new("RGBA", (128, 128)); at = ((128 - s.width) // 2, (124 - s.height) // 2 + 2)
    o.paste(s, at); m = o.split()[3].filter(ImageFilter.MaxFilter(3)); edge.paste((20, 12, 18, 230), mask=m); edge.alpha_composite(o); return edge

if __name__ == "__main__":
    for d in ("type", "portrait"): os.makedirs(os.path.join(OUT, d), exist_ok=True)
    save = lambda im, n: im.save(os.path.join(OUT, n + ".png"), optimize=True)
    for n, a in dict(unique=("#5a3420", "#b9bec6", "#e8d7ae", "#6a4a2a", "#4a90c0"), ultimate=("#231a4a", "#e0b350", "#efe2bd", "#7a5a1c", "#c23a5c")).items():
        save(half(True, *a).quantize(128), n + "_left"); save(half(False, *a).quantize(128), n + "_right"); save(cover(a[0], a[1], a[4], n == "ultimate").quantize(128), n + "_cover")
    for n, c in TYPES.items(): save(emblem(n, c), "type/" + n)
    done = {}
    for root in sys.argv[2:]:
        for g in glob.glob(os.path.join(root, "geo", "entity", "summon_*.geo.json")):
            n = os.path.basename(g)[7:-9]; t = os.path.join(root, "textures", "entity", f"summon_{n}.png")
            if os.path.exists(t): done[n] = (g, t)
    for n, (g, t) in done.items(): save(portrait(g, t), "portrait/" + n)
    print(len(done), "portraits")

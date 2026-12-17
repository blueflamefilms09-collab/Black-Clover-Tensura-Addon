"""All 14 forms of CC Goku as NPC-quality player models (same recipe as make_goku_npc.py: npc_skin_guide skin_kit, one pixel size, hat layer + 3D hair wedges from SaiyanSpikes).
Run from the repo root: python tools/goku_npc/make_goku_forms.py -> docs/owner/handoff/goku_npc/forms/<n>_<id>.png (+ skins and hair geo) and goku_forms_sheet.png"""
import math, os, sys
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head; from skin_render import skin_quads, geo_quads, draw
from PIL import Image, ImageDraw, ImageFilter, ImageFont, ImageChops
OUT = os.path.join(ROOT, "docs", "owner", "handoff", "goku_npc", "forms"); os.makedirs(OUT, exist_ok=True)
SKIN = ["#b9806f", "#d9a78c", "#f1cbab", "#fbe0c6", "#fff0dc"]
# SaiyanSpikes lists: (yaw, lean, len, width, segs, curl)
BASE = [(-66, 44, 13, 7, 5), (62, 34, 13.5, 7, 5), (96, 66, 13, 6.4, 5), (-100, 74, 12.5, 6.4, 5), (172, 26, 11.5, 7, 5), (138, 60, 11, 6.2, 5), (-140, 54, 11.5, 6.2, 5), (-18, 32, 9.5, 6.4, 5), (-82, 102, 8, 5, 4), (84, 98, 8, 5, 4), (176, 84, 8.5, 6.2, 4), (140, 104, 6.5, 4.8, 4), (-142, 106, 6.5, 4.8, 4), (36, 140, 4.6, 3.2, 3), (5, 144, 3.6, 3.2, 3), (-28, 138, 4.6, 3.2, 3)]
SUPER = [(150, 10, 15, 7.4, 5), (48, 24, 13.5, 6.8, 5), (-42, 27, 12.5, 6.8, 5), (94, 42, 13, 6.6, 5), (-92, 46, 12.5, 6.6, 5), (178, 40, 13, 7, 5), (132, 58, 11.5, 6, 5), (-134, 56, 11.5, 6, 5), (4, 34, 10, 6.4, 5), (84, 80, 8.5, 5.2, 4), (-84, 83, 8.5, 5.2, 4), (168, 82, 8, 6, 4), (-152, 90, 7, 5, 4), (140, 94, 7, 5, 4), (30, 154, 3.2, 2, 2), (-16, 154, 3.6, 2.2, 2)]
MANE = [(180, 152, 27, 7, 5), (156, 148, 25.5, 6.4, 5), (-155, 149, 26, 6.4, 5), (130, 144, 21, 5.8, 5), (-131, 143, 21.5, 5.8, 5), (170, 108, 22, 7, 5), (-160, 110, 21, 6.6, 5), (12, 18, 10, 6.4, 5), (58, 38, 10, 6, 5), (-52, 40, 10.5, 6, 5), (176, 48, 13, 7, 5), (104, 62, 11, 6, 5), (-104, 64, 11, 6, 5), (100, 100, 10, 5.2, 4), (-100, 101, 10, 5.2, 4)]
BLACK, GOLD, RED, BLUE, SIL = "#1c1b22", "#f2c93a", "#c8283a", "#38b4f0", "#c9cfe0"
ORANGE = dict(gi="#e9741b", sash="#2a4fa6", band="#2a4fa6", boot="#2a3f86")
NAVY = dict(gi="#2b3d7e", sash="#5f86d8", band="#5f86d8", boot="#222c62")
# id, name, hair, hair shape (list, len mul, lean mul), eyes (dark, light, lash), gi, aura rgb list (outer first), flame, bolts
FORMS = [
 ("base", "0 Base", BLACK, (BASE, 1, 1), ("#15151b", "#4b4b5c", "#101016"), ORANGE, [], None),
 ("kaioken", "1 Kaio-ken (new)", BLACK, (BASE, 1, 1), ("#15151b", "#4b4b5c", "#101016"), ORANGE, [(255, 48, 40)], "red"),
 ("super_saiyan", "2 Super Saiyan", GOLD, (SUPER, 1, 1), ("#1d6f6e", "#58c4b8", "#6b5a1c"), ORANGE, [(255, 214, 80)], None),
 ("super_saiyan_2", "3 Super Saiyan 2", GOLD, (SUPER, 1.22, .84), ("#1d6f6e", "#58c4b8", "#6b5a1c"), ORANGE, [(255, 230, 90)], "bolt"),
 ("super_saiyan_3", "4 Super Saiyan 3", "#e0b02c", (MANE, 1, 1), ("#1d6f6e", "#58c4b8", "#6b5a1c"), ORANGE, [(255, 200, 60)], "bolt"),
 ("super_saiyan_god", "5 Super Saiyan God", RED, (BASE, .94, .95), ("#7a1424", "#e8505e", "#4a0c16"), ORANGE, [(255, 80, 90)], None),
 ("super_saiyan_blue", "6 Super Saiyan Blue", BLUE, (SUPER, 1, 1), ("#1c5aa0", "#6cc4f4", "#12406e"), ORANGE, [(64, 176, 255)], None),
 ("super_saiyan_blue_kaioken", "7 Blue Kaio-ken x10", BLUE, (SUPER, 1, 1), ("#1c5aa0", "#6cc4f4", "#12406e"), ORANGE, [(255, 64, 96), (64, 176, 255)], "red"),
 ("super_saiyan_blue_kaioken_20", "8 Blue Kaio-ken x20 (new)", BLUE, (SUPER, 1.08, 1), ("#1c5aa0", "#6cc4f4", "#12406e"), ORANGE, [(255, 64, 96), (64, 176, 255)], "red2"),
 ("super_saiyan_blue_universe_tree", "9 Blue, Universe Tree (new)", BLUE, (SUPER, 1.08, 1), ("#1c5aa0", "#6cc4f4", "#12406e"), ORANGE, [(255, 214, 80), (64, 176, 255)], "gold"),
 ("ultra_instinct_sign", "10 Ultra Instinct Sign", "#23242c", (BASE, 1.08, .8), ("#6a7088", "#d4dcf0", "#1a1c24"), NAVY, [(176, 200, 255)], None),
 ("perfected_ultra_instinct", "11 Perfected UI", SIL, (BASE, 1.08, .8), ("#8890a8", "#e8ecf8", "#6a7088"), NAVY, [(220, 232, 255)], None),
 ("true_ultra_instinct", "12 True UI", "#e2e6f2", (BASE, 1.08, .8), ("#8890a8", "#f2f4fc", "#6a7088"), NAVY, [(235, 240, 255)], None),
 ("mastered_ultra_instinct", "13 Mastered UI", "#f6f8ff", (BASE, 1.1, .75), ("#a0a8c0", "#ffffff", "#7a8098"), NAVY, [(244, 248, 255)], "halo"),
]

def face(s, eyes, fid):
    """A clean, symmetric Goku face over the template's front: brow, then a 2 x 2 eye (white on the outside, dark iris inside, a light catch-light under it). The template's own eye had one grey and one white pixel on the wrong sides and the fringe wedges ran over it."""
    dark, light, lash = eyes
    for y in range(3, 7):                                             # the hat layer must not cover the eyes
        for x in range(8): s.px("head", "front", x, y, None, over=True)
    for x in (1, 2, 5, 6):
        if fid != "super_saiyan_3": s.px("head", "front", x, 3, lash)    # brows (Super Saiyan 3 has none)
    for xw, xi in ((1, 2), (6, 5)):
        s.px("head", "front", xw, 4, "#f2f2f8"); s.px("head", "front", xi, 4, dark)
        s.px("head", "front", xw, 5, "#d4d2e2"); s.px("head", "front", xi, 5, light)

def build(n, fid, hair, shape, eyes, gi, name):
    s = Skin({"s": SKIN, "h": ramp(hair, 1.25), "k": ramp(hair, 1.25), "o": ramp(gi["gi"], 1.05), "b": ramp(gi["sash"], 1.1), "y": ramp("#f0c53a"), "u": ramp(gi["boot"], 1.1), "w": ramp("#eeeef4", .8)})
    paint_head(s, "asta", *eyes)
    face(s, eyes, fid)
    R = lambda *a: list(a)
    s.strip("body", ["oooo|oobbbboo|oooo|oooooooo", "oooo|ooobbooo|oooo|oooooooo"] + ["oooo|oooooooo|oooo|oooooooo"] * 6 + ["bbbb|bbbbbbbb|bbbb|bbbbbbbb"] * 2 + ["oooo|oooooooo|oooo|oooooooo"] * 2, seed=3)
    s.cap("body", "top", ["oooooooo"] * 4); s.cap("body", "bottom", ["oooooooo"] * 4)
    s.strip("body", ["oooo|ooo..ooo|oooo|oooooooo", "oooo|oo....oo|oooo|oooooooo", "oooo|ooo..ooo|oooo|oooooooo"] + ["....|........|....|........"] * 5 + ["bbbb|bbbbbbbb|bbbb|bbbbbbbb"] * 2 + ["....|......bb|....|........"] * 2, over=True, seed=8)
    s.cap("body", "top", ["oooooooo", "oooooooo", "oooooooo", "ooo..ooo"], over=True)
    s.strip("arm_r", ["bbbb|bbbb|bbbb|bbbb"] * 3 + ["ssss|ssss|ssss|ssss"] * 6 + ["bbbb|bbbb|bbbb|bbbb"] * 2 + ["ssss|ssss|ssss|ssss"], seed=5, folds=.12)
    s.cap("arm_r", "top", ["bbbb"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    s.strip("arm_r", ["bbbb|bbbb|bbbb|bbbb"] + ["....|....|....|...."] * 8 + ["bbbb|bbbb|bbbb|bbbb"] + ["....|....|....|...."] * 2, over=True, seed=7, lift=1)
    s.strip("leg_r", ["oooo|oooo|oooo|oooo"] * 8 + ["yyyy|yyyy|yyyy|yyyy"] + ["uuuu|uuuu|uuuu|uuuu"] * 3, seed=6)
    s.cap("leg_r", "top", ["oooo"] * 4); s.cap("leg_r", "bottom", ["uuuu"] * 4)
    s.strip("leg_r", ["oooo|oooo|oooo|oooo"] * 3 + ["....|....|....|...."] * 5 + ["yyyy|yyyy|yyyy|yyyy", "....|....|....|....", "....|....|....|....", "....|....|....|...."], over=True, seed=2, lift=1)
    s.save(os.path.join(OUT, "%02d_%s.png" % (n, fid)))
    spikes, lm, km = shape
    e = Armour({"h": s.mats["h"]}, 128)
    def spike(k0, yaw, lean, ln, wd, segs):
        hang = lean > 100; tl = lean if hang else lean * km; ln *= 1 if hang else lm
        if hang and wd < 3.5 and ln < 7: ln = min(ln, 2.4); tl = min(tl, 118)              # fringe: ends above the brow, never over the eyes
        a = math.radians(yaw); r = min(2.4 / max(abs(math.sin(a)), abs(math.cos(a)), .01), 2.9) * min(1, tl / 45)
        x, y, z = round(-math.sin(a) * r, 2), round(30.9 - max(0, tl - 30) * .035, 2), round(-math.cos(a) * r, 2); top = y - 1
        if hang and ln >= 9:                                          # a long lock (Super Saiyan 3): it grows from the back and sides of the skull and FALLS down, never out like a wing
            b = max(abs(math.sin(a)), abs(math.cos(a)), .01); rr = min(3.7 / b, 4.6)
            x, y, z = round(-math.sin(a) * rr, 2), 28.4, round(-math.cos(a) * rr, 2); top = y - 1; tl = min(179, 170 + 8 * abs(math.sin(a)))
        wts = [.78 ** k for k in range(segs)]; sw = sum(wts)
        for k in range(segs):
            wide = max(1, round(wd * .58 * (1 - .78 * k / max(1, segs - 1)))); tall = max(1, round(ln * .85 * wts[k] / sw))
            e.box("armorHead", [x - wide / 2, top, z - wide / 2], [wide, tall, wide], "h", 0, [tl, yaw, 0], [x, y, z], seed=k0 + k, mirror=False, lift=k - 1); top += tall - .25
    for i, sp in enumerate(spikes): spike(i * 5, *sp)
    stem = os.path.join(OUT, "%02d_%s_hair" % (n, fid)); e.save(stem, kit=True)
    return skin_quads(s.img, False) + geo_quads(stem + ".geo.json", e.img)

def aura(im, auras, extra):
    bg = (58, 62, 72); rgba = im.convert("RGBA"); diff = ImageChops.difference(im, Image.new("RGB", im.size, bg)).convert("L").point(lambda v: 255 if v > 10 else 0)
    base = Image.new("RGBA", im.size, (*bg, 255))
    for j, c in enumerate(auras):
        r = 8 + 9 * (len(auras) - j) + (6 if extra in ("red2", "gold", "halo") else 0)
        g = Image.new("RGBA", im.size, (*c, 0)); g.putalpha(diff.filter(ImageFilter.MaxFilter(5)).filter(ImageFilter.GaussianBlur(r)).point(lambda v: min(255, int(v * 2.2))))
        base.alpha_composite(g)
    if extra in ("red", "red2"):                                     # the Kaio-ken's red over the body
        tint = Image.new("RGBA", im.size, (255, 50, 50, 34 if extra == "red" else 44)); rgba = Image.alpha_composite(rgba, Image.composite(tint, Image.new("RGBA", im.size, (0, 0, 0, 0)), diff))
    fig = rgba.copy(); fig.putalpha(diff)
    import random
    rnd = random.Random(7); W, H = im.size
    fx = Image.new("RGBA", im.size, (0, 0, 0, 0)); d = ImageDraw.Draw(fx); back = Image.new("RGBA", im.size, (0, 0, 0, 0)); db = ImageDraw.Draw(back)
    edge = [(x, y) for y in range(0, H, 3) for x in range(0, W, 3) if diff.getpixel((x, y)) > 0]
    def bolt(x, y, ang, length, width, col, depth=0):
        """a jagged stroke that forks: the main arc and one or two thinner branches, each segment bends a little"""
        pts = [(x, y)]
        for _ in range(int(length // 9)):
            ang += rnd.uniform(-.7, .7); x += math.cos(ang) * 9; y += math.sin(ang) * 9; pts.append((x, y))
            if depth < 2 and rnd.random() < .22: bolt(x, y, ang + rnd.choice((-1, 1)) * rnd.uniform(.5, 1.0), length * .45, max(1, width - 1), col, depth + 1)
        d.line(pts, fill=col + (255,), width=width, joint="curve")
    def flames(col, n, tall):
        """curved flame tongues rising off the body edge"""
        for _ in range(n):
            x, y = rnd.choice(edge); h = rnd.uniform(tall * .5, tall); sway = rnd.uniform(-10, 10); w0 = rnd.uniform(5, 9)
            db.polygon([(x - w0 * 1.6, y), (x + sway * .5, y - h * .6), (x + sway, y - h), (x + sway * .4 + w0 * .5, y - h * .55), (x + w0 * 1.6, y)], fill=(255, 150, 60, 200))
            db.polygon([(x - w0, y), (x + sway * .5, y - h * .5), (x + sway * .8, y - h * .8), (x + w0, y)], fill=col + (230,))
    def motes(col, n):
        """soft glowing motes: bright centre, halo, bigger near the body, smaller higher up"""
        for _ in range(n):
            x, y = rnd.choice(edge); x += rnd.uniform(-14, 14); y -= rnd.uniform(0, H * .22); r = rnd.uniform(1.5, 3.2) * (1 - .4 * (1 - y / H))
            d.ellipse((x - r * 2.4, y - r * 2.4, x + r * 2.4, y + r * 2.4), fill=col + (50,)); d.ellipse((x - r, y - r, x + r, y + r), fill=(255, 255, 255, 255))
    if extra in ("red", "red2"): flames(auras[0], 30 if extra == "red2" else 22, 80)
    if extra in ("bolt", "gold", "red2"):
        col = (255, 244, 150) if extra != "red2" else (255, 120, 140)
        for _ in range(4 if extra != "gold" else 6):
            x, y = rnd.choice(edge); bolt(x, y, rnd.uniform(-2.6, -.5), rnd.uniform(40, 80), 2, col)
    if extra == "gold": motes((255, 214, 80), 34)
    if extra == "halo": motes((235, 240, 255), 22)
    base.alpha_composite(back.filter(ImageFilter.GaussianBlur(2.5))); base.alpha_composite(fig)
    glow2 = fx.filter(ImageFilter.GaussianBlur(3)); base.alpha_composite(glow2); base.alpha_composite(fx)
    return base.convert("RGB")

def main():
    rows = []
    for n, (fid, name, hair, shape, eyes, gi, auras, extra) in enumerate(FORMS):
        q = build(n, fid, hair, shape, eyes, gi, name)
        views = [draw(q, y, 12 if y == 35 else 4, 6, size=(30, 46), center=(0, 19, 0)) for y in (0, 35, 180)]
        w = Image.new("RGB", (sum(v.width for v in views), views[0].height)); x = 0
        for v in views: w.paste(v, (x, 0)); x += v.width
        w = aura(w, auras, extra) if auras else w
        d = ImageDraw.Draw(w); f = ImageFont.truetype("DejaVuSans-Bold.ttf", 15)
        d.text((8, 6), name, fill=(255, 255, 255), font=f); rows.append(w)
    cw, ch = rows[0].size; sheet = Image.new("RGB", (cw * 2, ch * 7), (8, 9, 14))
    for i, r in enumerate(rows): sheet.paste(r, ((i % 2) * cw, (i // 2) * ch))
    p = os.path.join(OUT, "..", "goku_forms_sheet.png"); sheet.save(p); print(os.path.abspath(p), sheet.size)

if __name__ == "__main__":
    main()

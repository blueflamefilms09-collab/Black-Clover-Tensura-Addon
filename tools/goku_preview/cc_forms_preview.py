"""Preview mock-up of the three CC Goku forms that exist only for the boss (docs/owner/handoff/goku.md).
Flat front view of the existing playermodel skins (gs_goku_base / gs_goku_blue) with the aura each form is meant to get; a picture for the owner,
not a render of the game. Run: python tools/goku_preview/cc_forms_preview.py"""
import math, random, sys
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parents[2]
SK = ROOT / "src/main/resources/assets/anime_multiverse/textures/entity/playermodel"
OUT = ROOT / "docs/owner/handoff/goku_previews/cc_forms.png"
S = 4  # skin is 256 px = 64 x 4 (set per skin in figure())


def part(img, x, y, w, h):
    k = img.width // 64
    return img.crop((x * k, y * k, (x + w) * k, (y + h) * k)).convert("RGBA")


def figure(skin):
    """Front view of a 64x64-layout skin: head, body, arms, legs (inner layer + outer layer), scaled to 8 px per skin pixel."""
    im = Image.open(skin).convert("RGBA")
    k = 8 // S * S // S if False else 2  # 4 px source -> 8 px dest: x2
    def put(canvas, p, x, y, w, h):
        p = p.resize((w * 8, h * 8), Image.NEAREST)
        canvas.alpha_composite(p, (x * 8, y * 8))
    c = Image.new("RGBA", (16 * 8, 32 * 8), (0, 0, 0, 0))
    put(c, part(im, 8, 8, 8, 8), 4, 0, 8, 8); put(c, part(im, 40, 8, 8, 8), 4, 0, 8, 8)       # head + hat layer
    put(c, part(im, 20, 20, 8, 12), 4, 8, 8, 12); put(c, part(im, 20, 36, 8, 12), 4, 8, 8, 12)  # body
    put(c, part(im, 44, 20, 4, 12), 0, 8, 4, 12); put(c, part(im, 44, 36, 4, 12), 0, 8, 4, 12)  # right arm
    put(c, part(im, 36, 52, 4, 12), 12, 8, 4, 12); put(c, part(im, 52, 52, 4, 12), 12, 8, 4, 12)  # left arm
    put(c, part(im, 4, 20, 4, 12), 4, 20, 4, 12); put(c, part(im, 4, 36, 4, 12), 4, 20, 4, 12)   # right leg
    put(c, part(im, 20, 52, 4, 12), 8, 20, 4, 12); put(c, part(im, 4, 52, 4, 12), 8, 20, 4, 12)  # left leg
    return c


def glow(size, shape, rgb, radius, alpha):
    g = Image.new("RGBA", size, (0, 0, 0, 0))
    ImageDraw.Draw(g).bitmap((0, 0), shape.split()[3].point(lambda v: 255 if v > 8 else 0), fill=rgb + (alpha,))
    return g.filter(ImageFilter.GaussianBlur(radius))


def flame(size, shape, rgb, n, seed, spread):
    rnd = random.Random(seed)
    f = Image.new("RGBA", size, (0, 0, 0, 0)); d = ImageDraw.Draw(f)
    w, h = size
    for _ in range(n):
        x = rnd.uniform(w * 0.2, w * 0.8); y = rnd.uniform(h * 0.2, h * 0.95)
        L = rnd.uniform(h * 0.10, h * 0.30); wd = rnd.uniform(8, 18)
        d.polygon([(x - wd, y), (x + rnd.uniform(-spread, spread), y - L), (x + wd, y)], fill=rgb + (rnd.randint(90, 170),))
    return f.filter(ImageFilter.GaussianBlur(4))


def sparks(size, rgb, n, seed):
    rnd = random.Random(seed)
    f = Image.new("RGBA", size, (0, 0, 0, 0)); d = ImageDraw.Draw(f)
    w, h = size
    for _ in range(n):
        x = rnd.uniform(w * 0.15, w * 0.85); y = rnd.uniform(h * 0.05, h * 0.95); r = rnd.uniform(2, 5)
        d.ellipse((x - r, y - r, x + r, y + r), fill=rgb + (230,))
    return f


def bolts(size, rgb, n, seed):
    rnd = random.Random(seed)
    f = Image.new("RGBA", size, (0, 0, 0, 0)); d = ImageDraw.Draw(f)
    w, h = size
    for _ in range(n):
        x = rnd.uniform(w * 0.1, w * 0.9); y = rnd.uniform(h * 0.1, h * 0.9); pts = [(x, y)]
        for _ in range(5):
            x += rnd.uniform(-22, 22); y += rnd.uniform(14, 36); pts.append((x, y))
        d.line(pts, fill=rgb + (255,), width=3)
    return f.filter(ImageFilter.GaussianBlur(0.7))


def panel(title, sub, skin, layers):
    W, H = 360, 560
    bg = Image.new("RGBA", (W, H), (14, 16, 26, 255))
    fig = figure(SK / skin)
    fx, fy = (W - fig.width) // 2, 130
    sh = Image.new("RGBA", (W, H), (0, 0, 0, 0)); sh.alpha_composite(fig, (fx, fy))
    for kind, rgb, a, r in layers.get("behind", []):
        bg.alpha_composite(glow((W, H), sh, rgb, r, a))
    for fl in layers.get("flames", []):
        bg.alpha_composite(flame((W, H), sh, *fl))
    bg.alpha_composite(sh)
    tint = layers.get("tint")
    if tint:
        t = Image.new("RGBA", (W, H), tint[0] + (tint[1],)); m = sh.split()[3]
        t.putalpha(m.point(lambda v: tint[1] if v > 8 else 0)); bg.alpha_composite(t)
    for sp in layers.get("sparks", []):
        bg.alpha_composite(sparks((W, H), *sp))
    for bo in layers.get("bolts", []):
        bg.alpha_composite(bolts((W, H), *bo))
    d = ImageDraw.Draw(bg)
    try:
        f1 = ImageFont.truetype("DejaVuSans-Bold.ttf", 20); f2 = ImageFont.truetype("DejaVuSans.ttf", 13)
    except OSError:
        f1 = f2 = ImageFont.load_default()
    d.text((16, 14), title, fill=(255, 255, 255, 255), font=f1)
    for i, line in enumerate(sub):
        d.text((16, 44 + 18 * i), line, fill=(200, 210, 230, 255), font=f2)
    return bg


def main():
    RED = (255, 48, 40); BLUE = (70, 170, 255); GOLD = (255, 214, 80)
    p1 = panel("1  Kaio-ken", ["Base skin, red flame aura,", "light red over the body", "EP x1.2 | damage x1.4"], "gs_goku_base.png",
               {"behind": [("g", RED, 190, 26)], "flames": [(RED, 28, 1, 14)], "tint": ((255, 60, 50), 60)})
    p2 = panel("8  Blue Kaio-ken x20", ["Blue skin, red flame outside a blue one,", "stronger shaking than x10", "EP x4.8 | damage x4.3"], "gs_goku_blue.png",
               {"behind": [("g", RED, 200, 34), ("g", BLUE, 200, 16)], "flames": [(RED, 34, 2, 18), (BLUE, 22, 3, 12)], "tint": ((255, 70, 110), 45)})
    p3 = panel("9  Blue, Universe Tree Power", ["Blue skin, golden lightning and", "bits of golden light rising", "EP x5.8 | damage x4.6"], "gs_goku_blue.png",
               {"behind": [("g", GOLD, 150, 24), ("g", BLUE, 150, 10)], "sparks": [(GOLD, 70, 4)], "bolts": [(GOLD, 9, 5)]})
    sheet = Image.new("RGBA", (360 * 3 + 40, 600), (8, 9, 14, 255))
    for i, p in enumerate((p1, p2, p3)):
        sheet.alpha_composite(p, (10 + i * 370, 10))
    ImageDraw.Draw(sheet).text((14, 575), "Mock-up: flat front view of the existing playermodel skins with the planned aura. Not a render of the game.", fill=(170, 180, 200, 255))
    OUT.parent.mkdir(parents=True, exist_ok=True)
    sheet.convert("RGB").save(OUT)
    print(OUT)


if __name__ == "__main__":
    sys.exit(main())


def all_forms():
    """Every one of the 14 forms of CC Goku in his order of play: skin + the aura colour (mock-up, not a game render)."""
    NPC = ROOT / "src/main/resources/assets/anime_multiverse/textures/entity/playermodel/gs_goku_npc.png"
    forms = [("0 Base", NPC, [], None), ("1 Kaio-ken (new)", NPC, [(255, 48, 40)], (255, 60, 50)), ("2 Super Saiyan", "gs_goku_ssj.png", [(255, 214, 80)], None),
             ("3 Super Saiyan 2", "gs_goku_ssj2.png", [(255, 230, 90)], None), ("4 Super Saiyan 3", "gs_goku_ssj3.png", [(255, 200, 60)], None),
             ("5 Super Saiyan God", "gs_goku_god.png", [(255, 80, 90)], None), ("6 Super Saiyan Blue", "gs_goku_blue.png", [(64, 176, 255)], None),
             ("7 Blue Kaio-ken x10", "gs_goku_blue.png", [(255, 64, 96), (64, 176, 255)], (255, 70, 110)), ("8 Blue Kaio-ken x20 (new)", "gs_goku_blue.png", [(255, 64, 96), (64, 176, 255)], (255, 70, 110)),
             ("9 Blue, Universe Tree (new)", "gs_goku_blue.png", [(255, 214, 80), (64, 176, 255)], None), ("10 Ultra Instinct Sign", "gs_goku_ui_sign.png", [(176, 200, 255)], None),
             ("11 Perfected UI", "gs_goku_mui.png", [(220, 232, 255)], None), ("12 True UI", "gs_goku_mui.png", [(235, 240, 255)], None), ("13 Mastered UI", "gs_goku_mui.png", [(234, 240, 255)], None)]
    W, H = 250, 400; cols = 5; rows = 3
    sheet = Image.new("RGBA", (cols * W, rows * H + 30), (8, 9, 14, 255)); d = ImageDraw.Draw(sheet)
    try:
        f1 = ImageFont.truetype("DejaVuSans-Bold.ttf", 15)
    except OSError:
        f1 = ImageFont.load_default()
    for i, (name, skin, auras, tint) in enumerate(forms):
        sp = skin if isinstance(skin, Path) else SK / skin
        fig = figure(sp).resize((128 * 3 // 2, 256 * 3 // 2), Image.NEAREST)
        pn = Image.new("RGBA", (W, H), (14, 16, 26, 255)); sh = Image.new("RGBA", (W, H), (0, 0, 0, 0)); sh.alpha_composite(fig, ((W - fig.width) // 2, 70))
        for j, c in enumerate(auras):
            pn.alpha_composite(glow((W, H), sh, c, 18 + 10 * (len(auras) - j), 170))
        if len(auras) and i in (1, 7, 8):
            pn.alpha_composite(flame((W, H), sh, auras[0], 16, i, 10))
        pn.alpha_composite(sh)
        if tint:
            t = Image.new("RGBA", (W, H), tint + (50,)); t.putalpha(sh.split()[3].point(lambda v: 50 if v > 8 else 0)); pn.alpha_composite(t)
        if i == 9:
            pn.alpha_composite(bolts((W, H), (255, 214, 80), 6, 5)); pn.alpha_composite(sparks((W, H), (255, 214, 80), 40, 4))
        ImageDraw.Draw(pn).text((10, 10), name, fill=(255, 255, 255, 255), font=f1)
        sheet.alpha_composite(pn, ((i % cols) * W, (i // cols) * H))
    d.text((10, rows * H + 6), "Mock-up: flat front view of each form's skin with its aura colour. Hair (3D wedges) not drawn here. Not a render of the game.", fill=(170, 180, 200, 255))
    o = ROOT / "docs/owner/handoff/goku_previews/cc_forms_all14.png"; sheet.convert("RGB").save(o); print(o)


if __name__ == "__main__":
    all_forms()

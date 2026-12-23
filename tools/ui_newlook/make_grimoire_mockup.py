#!/usr/bin/env python3
"""Black Clover grimoire skin over the F7 menu as built (Skills tab). Mock-up only; run from the repo root."""
import random
from PIL import Image, ImageDraw, ImageFont, ImageFilter
import make_mockups as m

K = m.CLOVER
FONT = "src/main/resources/assets/anime_multiverse/font/carlito.ttf"


def text(img, x, y, s, color, k=2, center=False, right=False, shadow=False):   # smooth, the in-game TTF
    d = ImageDraw.Draw(img)
    d.text((x, y), s, font=ImageFont.truetype(FONT, 11 * k), fill=tuple(color) + (255,), anchor=("m" if center else "r" if right else "l") + "a")


m.text = text
img = m.world()
img.alpha_composite(Image.new("RGBA", (m.W, m.H), (4, 6, 14, 165)))
x, y, w, h = 70, 56, 1140, 610
m.plate(img, x - 14, y - 14, w + 28, h + 28, K["leather"], K["line"], c=44, lw=4)
m.plate(img, x, y, w, h, K["plate"], K["line"], c=34, lw=3)
r = random.Random(9); d = ImageDraw.Draw(img)
for _ in range(3000): d.point((r.randint(x + 40, x + w - 40), r.randint(y + 20, y + h - 20)), fill=(186, 164, 118, 255))
fold = x + 208 + (w - 208) // 2                                                # the gutter between the two pages
shade = Image.new("RGBA", img.size, (0, 0, 0, 0))
ImageDraw.Draw(shade).rectangle((fold - 14, y + 70, fold + 14, y + h - 40), fill=(110, 80, 40, 90))
img.alpha_composite(shade.filter(ImageFilter.GaussianBlur(9)))
d = ImageDraw.Draw(img)
d.line((fold, y + 78, fold, y + h - 44), fill=(150, 118, 70, 255), width=2)
for py in range(y + 60, y + h - 30, 26): d.line((x + 196, py, x + 196, py + 12), fill=K["line"] + (255,), width=3)
m.seal(img, x + 34, y + 30, 54, K)
text(img, x + 108, y + 20, "MULTIVERSE HUB", K["text"])
text(img, x + 312, y + 20, "Skills", K["accent2"], k=3)
d.line((x + 208, y + 68, x + w - 28, y + 68), fill=K["line"] + (255,), width=2)
for i, name in enumerate(["Status", "Weapons", "Skills", "Quests", "Attunement", "Multiverse", "Codex", "Settings"]):
    m.ribbon(img, x + 16, y + 100 + i * 56, 176 if name == "Skills" else 158, 42, name, K, name == "Skills")


def group(cx, cy, title, color, rows, icon=None, count=None):
    cw, ch = 418, 50 + 28 * len(rows)
    m.plate(img, cx, cy, cw, ch, K["plate2"], K["line"], c=18, lw=2)
    m.gem(img, cx + 22, cy + 23, 6, color, K["line"])
    text(img, cx + 38, cy + 11, title, color)
    if count: text(img, cx + cw - 18, cy + 11, count, K["dim"], right=True)
    for i, n in enumerate(rows): text(img, cx + 24, cy + 40 + i * 28, n, K["text"])
    if icon:
        ic = Image.open(m.A + "skill/grimoire/" + icon + ".png").convert("RGBA").resize((52, 52), Image.NEAREST)
        img.alpha_composite(ic, (cx + cw - 70, cy + ch - 62))
    return cy + ch + 14


a = x + 222
cy = group(a, y + 88, "Black Clover", (30, 108, 62), ["Time Magic"], icon="time")
cy = group(a, cy, "DM", (140, 96, 20), ["Firebolt"])
cy = group(a, cy, "DB", (164, 74, 22), ["Ki"])
group(a, cy, "Hell Mode", (98, 56, 150), ["Summoner"])
b = fold + 24
cy = group(b, y + 88, "Tensura", (26, 92, 130), ["Abnormal Condition Resistance", "Cold Resistance", "Corrosion Resistance", "Darkness Attack Resistance",
                                                 "Earth Attack Resistance", "Electricity Resistance", "Flame Attack Resistance", "Gravity Attack Resistance",
                                                 "Heat Resistance", "and 12 more, scroll down"], count="21")
m.plate(img, b, cy, 418, 40, K["ribbon"], K["line"], c=12, inner=False)
text(img, b + 209, cy + 8, "Open Tensura's skill screen", (255, 248, 230), center=True)
text(img, x + 222, y + h - 34, "Click a tab. Esc closes. Backspace goes to Status.", K["dim"])
m.jewel(img, x + w - 4, y + 4, 40, K); m.jewel(img, x + 4, y + h - 4, 40, K)
img.convert("RGB").save(m.OUT + "skin_black_clover_v2.png")

#!/usr/bin/env python3
"""
Paints textures/gui/tower/choice.png, the one sheet of the Tower Wizard's choice screen (client/wizard/TowerChoiceScreen), out of the mod's own parchment (textures/gui/gs/b/page.png).

    python tools/gui/gen_tower_choice.py

The places on the sheet are the constants of client/wizard/TowerCanvas.Part.
"""
import math
import random

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

GUI = "src/main/resources/assets/anime_multiverse/textures/gui/"
LINE = (176, 134, 58)
PAGE = Image.open(GUI + "gs/b/page.png").convert("RGB")


def paper(w, h): return np.asarray(PAGE.resize((w, h), Image.LANCZOS), float)


def leaf(w=477, h=580, bend=20, stack=9):
    """The right page of an open book: it rises out of the fold and catches the light, with the stack of the pages below at its edge. The left page is the same one, mirrored."""
    img = Image.new("RGBA", (w + stack + 1, h + bend + stack + 1))
    u = (np.arange(w) + .5) / w
    dy = bend - np.round(bend * np.sin(np.pi * u ** .55)).astype(int)
    light = 1 - .55 * np.exp(-u * 13) + .07 * np.sin(np.pi * np.clip(u * 1.7, 0, 1)) - .10 * u ** 6
    d = ImageDraw.Draw(img)
    for k in range(stack, 0, -1):
        top = [(x + k, int(dy[x]) + k) for x in range(w)]
        d.polygon(top + [(x, y + h - 1) for x, y in reversed(top)], fill=(214, 196, 156, 255) if k % 2 else (150, 126, 88, 255))
    out, t = np.array(img), paper(w, h)
    for x in range(w):
        out[dy[x]:dy[x] + h, x, :3] = np.clip(t[:, x] * light[x], 0, 255)
        out[dy[x]:dy[x] + h, x, 3] = 255
        rows = range(14, h - 14) if x in (16, 17, w - 18, w - 17) else (14, 15, h - 16, h - 15) if 16 <= x < w - 16 else ()
        for y in rows: out[dy[x] + y, x, :3] = (out[dy[x] + y, x, :3] * .3 + np.array(LINE) * .7).astype(np.uint8)
    return Image.fromarray(out, "RGBA")


def scroll(w=352, h=226, pad=14):
    """A parchment, torn at the bottom, with its shadow."""
    r, tear = random.Random(4), [0]
    for _ in range(w // 9 + 1): tear.append(max(0, min(12, tear[-1] + r.randint(-4, 4))))
    cut = Image.new("L", (w, h), 0)
    ImageDraw.Draw(cut).polygon([(3, 0), (w - 4, 0), (w - 1, h // 3), (w - 5, h * 2 // 3), (w - 2, h - 14)] + [(w - i * 9, h - 13 + tear[i]) for i in range(w // 9)] + [(1, h - 14), (5, h // 2), (0, h // 5)], fill=255)
    img = Image.new("RGBA", (w + 2 * pad, h + 2 * pad))
    img.paste((0, 0, 0, 170), (pad + 4, pad + 5), cut)
    img = img.filter(ImageFilter.GaussianBlur(5))
    sheet = Image.fromarray(paper(w, h).astype(np.uint8)).convert("RGBA")
    sheet.putalpha(cut)
    img.alpha_composite(sheet, (pad, pad))
    return img


def smooth(w, h, draw):
    """White shapes drawn at four times the size: the screen tints them."""
    big = Image.new("RGBA", (w * 4, h * 4), (255, 255, 255, 0))
    draw(ImageDraw.Draw(big))
    a = big.getchannel("A").resize((w, h), Image.LANCZOS)
    out = Image.new("RGBA", (w, h), (255, 255, 255, 255))
    out.putalpha(a)
    return out


BOOKMARK = [(4 * x, 4 * y) for x, y in ((146, 2), (14, 2), (2, 32), (14, 62), (146, 62))]
WHITE = (255, 255, 255, 255)


def radial(n=128):
    y, x = np.mgrid[0:n, 0:n] + .5
    a = np.clip(1 - np.hypot(x - n / 2, y - n / 2) / (n / 2), 0, 1) ** 1.6
    return Image.fromarray(np.dstack([np.full((n, n, 3), 255), a * 255]).astype(np.uint8), "RGBA")


def beam(w=240, h=280):
    """Light that falls from above and fades at both ends."""
    y, x = np.mgrid[0:h, 0:w] + .5
    half = 40 + 80 * y / h
    a = np.clip((half - abs(x - w / 2)) / 14, 0, 1) * np.sin(np.pi * np.clip(y / h, 0, 1)) ** .6
    return Image.fromarray(np.dstack([np.full((h, w, 3), 255), a * 255]).astype(np.uint8), "RGBA")


if __name__ == "__main__":
    out = Image.new("RGBA", (1024, 1024))
    out.paste(leaf(), (0, 0))
    out.paste(scroll(), (496, 0))
    out.paste(smooth(148, 64, lambda d: d.polygon(BOOKMARK, fill=WHITE)), (496, 264))
    out.paste(smooth(148, 64, lambda d: d.line(BOOKMARK, fill=WHITE, width=9, joint="curve")), (656, 264))
    out.paste(radial(), (496, 340))
    out.paste(beam(), (640, 340))
    out.paste(smooth(300, 64, lambda d: d.ellipse((8, 8, 1192, 248), outline=WHITE, width=9)), (0, 640))
    import os
    os.makedirs(GUI + "tower", exist_ok=True)
    out.save(GUI + "tower/choice.png", optimize=True)
    open(GUI + "tower/choice.png.mcmeta", "w", newline="\n").write('{"texture": {"blur": true, "clamp": true}}\n')
    print(os.path.getsize(GUI + "tower/choice.png") // 1024, "KB")

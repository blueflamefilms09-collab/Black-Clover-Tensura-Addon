#!/usr/bin/env python3
"""Side-by-side mock-up (no game): vanilla bar, the OLD animated bar (client/gui/bossbar/BossBarPainter.paintMod, one still frame) and the NEW custom bar (tools/boss_bar_preview.py),
for the same boss at the same health. Writes docs/previews/boss_bars/compare.png. Animation, the game font and the portrait are not shown."""
import os, sys
import numpy as np
from PIL import Image, ImageDraw
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import boss_bar_preview as P

OLD = os.path.join(P.ASSETS, "textures", "gui", "bossbar")
S = 3


def tex(n): return np.array(Image.open(os.path.join(OLD, n + ".png")).convert("RGBA")).astype(np.float32)


def old_bar(prim, sec, hp, phase, name, pct, t=7.3):
    """One still frame of BossBarPainter.paintBody: tinted bg, tinted fill, flames/shine/edge (additive), tinted frame, glow lanes, pips."""
    W, H = 210, 26
    c = np.zeros((H, W, 4), np.float32)
    x, top = 14, 12
    fw = int(max(0, min(1, hp)) * 181) + (1 if hp > 0 else 0)
    P.comp(c, P.tinted(tex("bg"), [v * 0.30 for v in prim], 1.0), x, top + 3)
    fill = tex("fill")
    for sx in range(0, fw, 23):
        k = 0.35 * (sx + 11) / 182
        col = [prim[i] + (sec[i] - prim[i]) * k for i in range(3)]
        w = min(23, fw - sx)
        P.comp(c, P.tinted(fill[:, sx:sx + w], col), x + sx, top + 3)
    if fw:
        fl = tex("flame"); off = int(-t * 0.9) % 64
        row = np.concatenate([fl, fl, fl], axis=1)[:, off:off + fw]
        P.comp(c, P.tinted(row, sec, 0.55), x, top + 3, add=True)
        pos = int(-28 + ((t % 80) / 80) * (fw + 56))
        sh = tex("shine")
        if 0 <= pos and pos + 28 <= fw: P.comp(c, P.tinted(sh, (255, 255, 255), 0.7), x + pos, top + 3, add=True)
        P.comp(c, P.tinted(tex("edge")[:, 4 - min(4, fw):], sec, 0.8), x + fw - min(4, fw), top + 3, add=True)
    fr = [255 + (prim[i] - 255) * 0.5 for i in range(3)]
    P.comp(c, P.tinted(tex("frame"), fr), 0, top - 1)
    g = tex("glow"); row = np.concatenate([g, g, g], axis=1)
    P.comp(c, P.tinted(row[:, 5:5 + 182], sec, 0.85), x, top, add=True)
    P.comp(c, P.tinted(row[:, 30:30 + 182], sec, 0.85), x, top + 10, add=True)
    pips = tex("pips"); px = x + 91 - 24
    for i in range(5):
        cell = pips[:, 8:16] if i <= phase else pips[:, 0:8]
        P.comp(c, P.tinted(cell, sec if i <= phase else (255, 255, 255)), px + i * 10, top + 10)
    img = Image.fromarray(np.clip(c, 0, 255).astype(np.uint8)).resize((W * S, H * S), Image.NEAREST)
    d = ImageDraw.Draw(img)
    f = P.ImageFont.truetype(P.FONT.path, 9 * S // 2) if hasattr(P.FONT, "path") else P.FONT
    d.text(((x + 91) * S, 2 * S), name, font=f, fill=(255, 255, 255, 255), anchor="ma")
    d.text(((x + 182) * S, 2 * S), pct, font=f, fill=(255, 255, 255, 255), anchor="ra")
    return img


def vanilla_bar(hp, name):
    img = Image.new("RGBA", (182 * S, 20 * S), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle((0, 10 * S, 182 * S, 15 * S), fill=(60, 30, 60, 255))
    d.rectangle((0, 10 * S, int(182 * hp) * S, 15 * S), fill=(214, 59, 214, 255))
    f = P.ImageFont.truetype(P.FONT.path, 9 * S // 2) if hasattr(P.FONT, "path") else P.FONT
    d.text((91 * S, 0), name, font=f, fill=(255, 255, 255, 255), anchor="ma")
    return img


CASES = [("holy", "Seraphiel the Dawnbringer", (232, 185, 35), (255, 240, 160), 0.82, 1, "82%"),
         ("fire", "Ignareth, Forge-Saint", (192, 85, 58), (255, 210, 127), 0.45, 2, "45%"),
         ("storm", "Zephyron Stormcall", (30, 127, 192), (127, 240, 255), 0.17, 3, "17%")]


def main():
    cw = 256 * S + 40
    rowh = 56 * S + 20
    img = P.backdrop(cw * 3 + 20, rowh * len(CASES) + 40)
    d = ImageDraw.Draw(img)
    for r, (sid, name, prim, sec, hp, ph, pct) in enumerate(CASES):
        y = 30 + r * rowh
        cols = [("Vanilla", vanilla_bar(hp, name)), ("OLD: animated bar", old_bar(prim, sec, hp, ph, name, pct)),
                ("NEW: custom bar", P.render(sid, S=S, hp=hp, phase=ph, phases=3, thresholds=(0.66, 0.33)))]
        for k, (lab, im) in enumerate(cols):
            x = 10 + k * cw
            if r == 0: d.text((x, 8), lab, fill=(255, 255, 255, 255))
            img.alpha_composite(im, (x, y))
    out = os.path.join(P.OUT, "compare.png")
    os.makedirs(P.OUT, exist_ok=True)
    img.convert("RGB").save(out)
    print(out)


main()

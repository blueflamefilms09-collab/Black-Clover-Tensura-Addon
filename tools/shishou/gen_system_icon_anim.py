#!/usr/bin/env python3
"""Animated icons for the Shinso System (the gem 'eye' of the winged sword blinks, the wings pulse, a star twinkles) and The System Lady (a soft light sweep over her, the halo glints). Reads the still icons
(textures/skill/<id>.png, never changed) and writes 32-frame strips textures/skill/extra/<id>_anim.png (+ .mcmeta, 3 ticks a frame) like the Sharingan and Kamui. Pure PIL. Run from the repo root."""
import math, json, os, shutil
from PIL import Image
A = "src/main/resources/assets/anime_multiverse/textures/skill/"
N = 32

def clamp(v): return max(0, min(255, int(v)))

def shinso(base, f):
    im = base.copy(); px = im.load(); W, H = im.size
    phase = 0.5 + 0.5 * math.sin(2 * math.pi * f / N)
    blink = f in (25, 26, 27)
    for y in range(H):
        for x in range(W):
            r, g, b, a = px[x, y]
            if a < 40: continue
            if g > r + 35 and g > b + 35: px[x, y] = (clamp(r * (1 + .3 * phase)), clamp(g * (1 + .3 * phase)), clamp(b * (1 + .3 * phase)), a)          # green wing
            elif r > g + 60 and b > g + 20: px[x, y] = (clamp(r * (1 + .25 * (1 - phase))), clamp(g * (1 + .25 * (1 - phase))), clamp(b * (1 + .25 * (1 - phase))), a)   # pink wing
            if blink and 10 <= y <= 17 and 12 <= x <= 19 and r > 200 and 90 < g < 200 and b < 110:                                                  # the gem eye closes
                px[x, y] = (70, 74, 104, a) if y != 14 else (r, g, b, a)
    for k, (sx, sy, f0) in enumerate(((22, 5, 6), (8, 8, 16))):                                                                                       # a twinkle
        d = f - f0
        if 0 <= d < 4:
            for ox, oy in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)) if d in (1, 2) else ((0, 0),):
                if 0 <= sx + ox < W and 0 <= sy + oy < H: px[sx + ox, sy + oy] = (255, 255, 235, 255)
    return im

def lady(base, f):
    im = base.copy(); px = im.load(); W, H = im.size
    sweep = (f - 4) * 2.2                                                                                                                              # a diagonal band of light moving across
    for y in range(H):
        for x in range(W):
            r, g, b, a = px[x, y]
            if a < 40: continue
            if r > 170 and g > 170 and b > 120:                                                                                                       # the pale figure: slow breathing
                k = 1 + 0.06 * math.sin(2 * math.pi * f / N)
                r, g, b = r * k, g * k, b * k
            dist = abs((x + y) - sweep)
            if dist < 3 and 0 <= sweep <= 70: add = 55 * (1 - dist / 3); r, g, b = r + add, g + add, b + add * .8
            px[x, y] = (clamp(r), clamp(g), clamp(b), a)
    if 18 <= f < 22:                                                                                                                                    # the halo glint at the top
        gx, gy = 15, 2
        for ox, oy in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)) if f in (19, 20) else ((0, 0),):
            px[gx + ox, gy + oy] = (255, 255, 240, 255)
    return im

BACK = "docs/owner/art/teacher_icons/replaced/shinso_system_nobg.png"     # the icon before it got a background (kept, rule 2)

def with_background(icon):
    """Owner (7.x): every skill icon has a background, so none looks cut out. A deep blue radial glow with a thin lighter frame."""
    bg = Image.new("RGBA", icon.size); bp = bg.load(); W, H = icon.size
    for y in range(H):
        for x in range(W):
            d = math.hypot(x - 15.5, y - 15.5) / 22.0
            k = max(0.0, 1.0 - d)
            c = (int(12 + 40 * k), int(18 + 56 * k), int(46 + 90 * k), 255)
            if x in (0, W - 1) or y in (0, H - 1): c = (70, 112, 190, 255)
            bp[x, y] = c
    for cx, cy in ((0, 0), (W - 1, 0), (0, H - 1), (W - 1, H - 1)): bp[cx, cy] = (0, 0, 0, 0)          # rounded corners
    bg.alpha_composite(icon)
    return bg

for name, fn in (("shinso_system", shinso), ("system_lady", lady)):
    if name == "shinso_system":
        if not os.path.exists(BACK): shutil.copy(A + name + ".png", BACK)
        base = with_background(Image.open(BACK).convert("RGBA"))
        base.save(A + name + ".png", optimize=True)
    else:
        base = Image.open(A + name + ".png").convert("RGBA")
    strip = Image.new("RGBA", (32, 32 * N))
    for f in range(N): strip.paste(fn(base, f), (0, 32 * f))
    strip.save(A + "extra/" + name + "_anim.png", optimize=True)
    json.dump({"animation": {"frametime": 3}}, open(A + "extra/" + name + "_anim.png.mcmeta", "w"), indent=2)
    print(name, strip.size)

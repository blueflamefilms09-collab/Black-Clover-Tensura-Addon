#!/usr/bin/env python3
"""Owner (7.x): the System Lady portrait had a black outline (the glow was blurred from a transparent-black canvas, which bleeds black into the halo) and looked flat; the wolf sigil too. This redraws both:
angel.png (160 x 200, shaded robe and wings, a gold halo, a soft blue glow with the RIGHT colour, the hem fades out) and wolf.png (32 x 32 from a 128 px drawing, bevelled head, glowing eyes). The first versions are kept
in textures/gui/system/old_v1/ (rule 2). Pure PIL. Run from the repo root: python3 tools/shishou/gen_system_gui_art2.py"""
import math, os, shutil, sys
from PIL import Image, ImageDraw, ImageFilter, ImageChops
sys.path.insert(0, os.path.dirname(__file__))
import gen_system_art as old

ROOT = old.ROOT
G = os.path.join(ROOT, 'gui', 'system')
OLD = os.path.join(G, 'old_v1')
os.makedirs(OLD, exist_ok=True)
for n in ('angel.png', 'wolf.png'):
    if not os.path.exists(os.path.join(OLD, n)): shutil.copy(os.path.join(G, n), os.path.join(OLD, n))
SS = 4

def glow_under(img, radius, colour, strength=0.75):
    """A soft glow BEHIND the picture, coloured (never black): the blurred alpha, filled with one colour."""
    a = img.getchannel('A').filter(ImageFilter.GaussianBlur(radius)).point(lambda v: int(v * strength))
    g = Image.new('RGBA', img.size, colour + (0,)); g.putalpha(a)
    return Image.alpha_composite(g, img)

def vgrad(size, top, bottom):
    w, h = size
    im = Image.new('RGBA', size)
    px = im.load()
    for y in range(h):
        t = y / max(1, h - 1)
        c = tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3)) + (255,)
        for x in range(w): px[x, y] = c
    return im

def angel():
    W, H = 160 * SS, 200 * SS
    cx = W // 2
    # wings on their own layer, shaded top to bottom
    wl = Image.new('RGBA', (W, H), (0, 0, 0, 0)); wd = ImageDraw.Draw(wl)
    old.wing(wd, cx + 8 * SS, 86 * SS, 1, SS); old.wing(wd, cx - 8 * SS, 86 * SS, -1, SS)
    wmask = wl.getchannel('A')
    shade = vgrad((W, H), (255, 255, 255), (150, 190, 245)); shade.putalpha(wmask)
    img = Image.alpha_composite(Image.new('RGBA', (W, H), (0, 0, 0, 0)), shade)
    # robe: a bell, lit from the middle, blue in the folds
    rm = Image.new('L', (W, H), 0); rd = ImageDraw.Draw(rm)
    rd.polygon([(cx - 14 * SS, 70 * SS), (cx + 14 * SS, 70 * SS), (cx + 30 * SS, 192 * SS), (cx - 30 * SS, 192 * SS)], fill=255)
    robe = vgrad((W, H), (255, 255, 255), (205, 228, 253)); robe.putalpha(rm)
    img = Image.alpha_composite(img, robe)
    fold = Image.new('RGBA', (W, H), (0, 0, 0, 0)); fd = ImageDraw.Draw(fold)
    for dx in (-18, -9, 0, 9, 18):                                          # soft folds
        fd.line([(cx + dx * SS * 0.3, 84 * SS), (cx + dx * SS, 192 * SS)], fill=(140, 180, 235, 110), width=3 * SS)
    fold.putalpha(ImageChops.multiply(fold.getchannel('A'), rm))
    img = Image.alpha_composite(img, fold.filter(ImageFilter.GaussianBlur(2 * SS)))
    d = ImageDraw.Draw(img)
    d.ellipse([cx - 16 * SS, 90 * SS, cx + 16 * SS, 112 * SS], fill=(246, 250, 255, 255))      # folded arms
    d.ellipse([cx - 11 * SS, 48 * SS, cx + 11 * SS, 76 * SS], fill=(255, 255, 255, 255))      # the faceless head
    d.ellipse([cx - 8 * SS, 54 * SS, cx + 4 * SS, 66 * SS], fill=(255, 255, 255, 255))
    halo = Image.new('RGBA', (W, H), (0, 0, 0, 0)); hd = ImageDraw.Draw(halo)
    hd.ellipse([cx - 22 * SS, 28 * SS, cx + 22 * SS, 40 * SS], outline=(255, 232, 150, 255), width=3 * SS)
    img = Image.alpha_composite(img, glow_under(halo, 3 * SS, (255, 226, 140), 0.9))
    # the hem melts into the page instead of ending in a hard edge
    a = img.getchannel('A')
    fade = Image.new('L', (W, H), 255); fp = fade.load()
    for y in range(H):
        t = (y - 150 * SS) / (50 * SS)
        v = 255 if t <= 0 else int(255 * max(0.0, 1 - t * t))
        for x in range(W): fp[x, y] = v
    img.putalpha(ImageChops.multiply(a, fade))
    img = img.resize((160, 200), Image.LANCZOS)
    return glow_under(img, 6, (170, 215, 255), 0.55)

def wolf():
    S = 128
    img = Image.new('RGBA', (S, S), (0, 0, 0, 0)); d = ImageDraw.Draw(img); u = S / 32
    head = [(6, 3), (12, 11), (20, 11), (26, 3), (29, 16), (23, 28), (16, 31), (9, 28), (3, 16)]
    m = Image.new('L', (S, S), 0); ImageDraw.Draw(m).polygon([(x * u, y * u) for x, y in head], fill=255)
    body = vgrad((S, S), (170, 240, 255), (50, 150, 215)); body.putalpha(m)
    img = Image.alpha_composite(img, body)
    d = ImageDraw.Draw(img)
    d.polygon([(x * u, y * u) for x, y in [(9, 8), (13, 13), (19, 13), (23, 8), (24.5, 16), (20.5, 25), (16, 27.5), (11.5, 25), (7.5, 16)]], fill=(16, 34, 78, 255))   # the dark face
    d.polygon([(x * u, y * u) for x, y in [(13, 21), (16, 27.5), (19, 21), (16, 23)]], fill=(110, 200, 240, 255))                                                         # the muzzle
    for ex in (12.5, 19.5):                                                                                                                                              # glowing eyes
        e = Image.new('RGBA', (S, S), (0, 0, 0, 0)); ed = ImageDraw.Draw(e)
        ed.polygon([((ex - 2.2) * u, 16.8 * u), ((ex + 2.2) * u, 15.2 * u), ((ex + 1.5) * u, 18.2 * u), ((ex - 1.5) * u, 18.2 * u)], fill=(255, 255, 255, 255))
        img = Image.alpha_composite(img, glow_under(e, 5, (150, 235, 255), 1.0))
    img = ImageChops.composite(img, img, img.getchannel('A'))
    img = img.resize((32, 32), Image.LANCZOS)
    return glow_under(img, 1.4, (90, 200, 240), 0.8)

if __name__ == '__main__':
    angel().save(os.path.join(G, 'angel.png'), optimize=True)
    wolf().save(os.path.join(G, 'wolf.png'), optimize=True)
    print('ok')

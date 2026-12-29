"""Wave Lash textures (own pixel art, white + alpha so the vertex colour tints them). Writes to textures/particle:
 wave_lash_ribbon.png 32x128: beam texture, U across the width (bright core, soft edges), V along the length (repeating chevron wave crests with foam dashes)
 wave_lash_ring.png  128x32: ring band, U wraps round the ring, V across the band (a bright crest line, scalloped foam teeth on the outer edge)
 wave_lash_drop.png   16x16: a teardrop for flung droplets
Run: python tools/vfx/gen_wave_lash_textures.py"""
import math, os
from PIL import Image
OUT = os.path.join(os.path.dirname(__file__), '..', '..', 'src/main/resources/assets/anime_multiverse/textures/particle')

def px(im, x, y, a, v=255):
    if 0 <= x < im.width and 0 <= y < im.height:
        old = im.getpixel((x, y))[3]
        if a > old: im.putpixel((x, y), (v, v, v, a))

def ribbon():
    W, H = 32, 128
    im = Image.new('RGBA', (W, H), (255, 255, 255, 0))
    for y in range(H):
        for x in range(W):
            u = (x + 0.5) / W * 2 - 1                              # -1..1 across
            wave = 0.18 * math.sin(y / H * math.pi * 8)            # the ribbon edge undulates
            e = abs(u - wave)
            body = max(0.0, 1 - e ** 1.6)                          # soft body
            core = max(0.0, 1 - (e / 0.28) ** 2)                   # hot core
            a = int(255 * min(1.0, body * 0.55 + core * 0.7))
            # chevron crest bands: bright V shapes every 16 rows
            band = (y + int(abs(u) * 7)) % 16
            if band < 2: a = min(255, a + 90)
            if a > 6: px(im, x, y, a, 255 if (core > 0.35 or band < 2) else 232)
    return im

def ring():
    W, H = 128, 32
    im = Image.new('RGBA', (W, H), (255, 255, 255, 0))
    for x in range(W):
        tooth = 3 * (0.5 + 0.5 * math.sin(x / W * math.pi * 2 * 16))     # 16 scalloped teeth round the ring
        for y in range(H):
            v = (y + 0.5) / H                                            # 0 inner .. 1 outer
            line = max(0.0, 1 - abs(v - 0.55) / 0.14)                    # crest line
            glow = max(0.0, 1 - abs(v - 0.5) / 0.5) * 0.35
            edge = 1.0 if v < 0.9 - tooth / H else 0.0                   # scalloped outer edge
            a = int(255 * min(1.0, (line + glow) * edge))
            if a > 6: px(im, x, y, a, 255 if line > 0.4 else 226)
    return im

def drop():
    im = Image.new('RGBA', (16, 16), (255, 255, 255, 0))
    for y in range(16):
        for x in range(16):
            dx, dy = (x - 7.5) / 5.0, (y - 9.0) / 6.0
            body = dx * dx + dy * dy
            tip = (y < 9) and abs(dx) < (y / 9.0) * 0.8 and y > 1        # pointed top
            if body < 1 or tip:
                a = 255 if body < 0.45 else 190
                px(im, x, y, a, 255 if (x < 8 and y < 11 and body < 0.5) else 220)
    return im

if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    for n, im in (('wave_lash_ribbon', ribbon()), ('wave_lash_ring', ring()), ('wave_lash_drop', drop())):
        im.save(os.path.join(OUT, n + '.png')); print(n, im.size)

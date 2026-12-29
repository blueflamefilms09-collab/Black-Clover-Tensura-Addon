"""Icons of the Wavecaller Adept's other two skills (own pixel art, 32x32): pearl_ward and tidecallers_dominion. python tools/vfx/gen_adept_icons.py"""
import math, os
from PIL import Image
OUT = os.path.join(os.path.dirname(__file__), '..', '..', 'src/main/resources/assets/anime_multiverse/textures/skill')
NAVY=(14,24,60); NAVY2=(22,40,86); TEAL=(30,120,150); TEAL2=(60,176,200); FOAM=(226,248,255); GOLD=(244,200,90); GOLD2=(190,130,40); CORAL=(244,99,53); PEARL=(245,238,250)

def tile():
    im = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    for y in range(32):
        for x in range(32):
            if x in (0, 31) and y in (0, 31): continue
            t = y / 31
            c = tuple(int(NAVY[i] * (1 - t) + NAVY2[i] * t) for i in range(3))
            edge = x in (0, 31) or y in (0, 31)
            im.putpixel((x, y), (*(GOLD if edge else c), 255))
    return im

def put(im, x, y, c):
    if 1 <= x <= 30 and 1 <= y <= 30: im.putpixel((x, y), (*c, 255))

def disc(im, cx, cy, r, c):
    for y in range(int(cy - r - 1), int(cy + r + 2)):
        for x in range(int(cx - r - 1), int(cx + r + 2)):
            if math.hypot(x - cx, y - cy) <= r: put(im, x, y, c)

def pearl_ward():
    im = tile()
    for a in range(0, 360, 6):                                  # a ring of teal water round the pearl
        for r in (11.0, 10.0):
            put(im, int(16 + math.cos(math.radians(a)) * r), int(16 + math.sin(math.radians(a)) * r), TEAL2 if r > 10.5 else TEAL)
    for k in range(6):                                          # six small orbiting pearls
        a = math.radians(k * 60 + 15)
        disc(im, 16 + math.cos(a) * 11, 16 + math.sin(a) * 11, 1.6, FOAM)
    disc(im, 16, 16, 6.2, (200, 190, 220)); disc(im, 16, 16, 5.4, PEARL); disc(im, 14.5, 14.3, 1.8, (255, 255, 255))
    for dx, dy in ((7, -7), (-8, 6)): put(im, 16 + dx, 16 + dy, FOAM)
    return im

def dominion():
    im = tile()
    for x in range(1, 31):                                      # two teal wave bands at the bottom
        for k, (base, col) in enumerate(((23, TEAL), (27, TEAL2))):
            y = int(base + 2 * math.sin(x * 0.55 + k * 1.5))
            for yy in range(y, 31): put(im, x, yy, col if k == 0 else TEAL2)
        put(im, x, int(23 + 2 * math.sin(x * 0.55)) - 1, FOAM)
    for y in range(7, 26): put(im, 16, y, GOLD); put(im, 15, y, GOLD2)   # shaft
    for y in range(5, 12):                                      # trident head: three prongs
        put(im, 11, y, GOLD); put(im, 21, y, GOLD)
    for y in range(3, 9): put(im, 16, y, GOLD)
    for x in range(11, 22): put(im, x, 12, GOLD); put(im, x, 13, GOLD2)
    for (px_, py_) in ((11, 4), (16, 2), (21, 4)): put(im, px_, py_, (255, 240, 170))
    disc(im, 16, 17, 2.2, CORAL); put(im, 15, 16, (255, 190, 150))      # a coral gem in the shaft
    return im

if __name__ == '__main__':
    pearl_ward().save(os.path.join(OUT, 'pearl_ward.png')); dominion().save(os.path.join(OUT, 'tidecallers_dominion.png')); print('ok')

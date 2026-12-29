"""The Saiyan status menu art: a battle-armour frame round a scouter lens (320x190 gui pixels, painted at 2x), and the five dragon-ball tier emblems. Ours, painted here."""
import math, random
from PIL import Image, ImageDraw, ImageFilter
OUT = 'src/main/resources/assets/anime_multiverse/textures/gui/saiyan/'
import os; os.makedirs(OUT, exist_ok=True)
W, H = 640, 380
rnd = random.Random(4)

def grad(size, top, bottom):
    g = Image.new('RGBA', (1, size[1]))
    for y in range(size[1]):
        k = y / max(1, size[1] - 1)
        g.putpixel((0, y), tuple(int(a + (b - a) * k) for a, b in zip(top, bottom)) + (255,))
    return g.resize(size)

def plate(img, poly, top, bottom, edge=(30, 12, 6, 255)):
    mask = Image.new('L', img.size, 0); ImageDraw.Draw(mask).polygon(poly, fill=255)
    img.paste(grad(img.size, top, bottom), (0, 0), mask)
    d = ImageDraw.Draw(img); d.line(poly + [poly[0]], fill=edge, width=4)

img = Image.new('RGBA', (W, H), (0, 0, 0, 0))
cut = lambda x0, y0, x1, y1, c: [(x0 + c, y0), (x1 - c, y0), (x1, y0 + c), (x1, y1 - c), (x1 - c, y1), (x0 + c, y1), (x0, y1 - c), (x0, y0 + c)]
plate(img, cut(2, 8, W - 3, H - 3, 34), (255, 166, 58), (190, 70, 14))          # gi orange
plate(img, cut(12, 18, W - 13, H - 13, 28), (38, 62, 150), (18, 26, 74))        # blue undershirt trim
plate(img, cut(20, 26, W - 21, H - 21, 24), (12, 34, 24), (4, 12, 9))           # the lens
lens = Image.new('RGBA', (W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(lens)
for row, y in enumerate(range(34, H - 26, 21)):                                  # faint hex grid
    for x in range(30 + (row % 2) * 12, W - 30, 24):
        d.polygon([(x + 12 * math.cos(a * math.pi / 3 + math.pi / 6), y + 12 * math.sin(a * math.pi / 3 + math.pi / 6)) for a in range(6)], outline=(90, 255, 150, 22))
for r, al in ((86, 26), (68, 40), (46, 30)):                                   # the reticle behind the portrait
    d.ellipse([112 - r, 214 - r, 112 + r, 214 + r], outline=(110, 255, 160, al), width=2)
d.line([(112, 70), (112, 356)], fill=(110, 255, 160, 24), width=2)
for i in range(60):                                                              # tick marks down the divider
    y = 76 + i * 4.6; d.line([(212, y), (212 + (10 if i % 5 == 0 else 5), y)], fill=(120, 255, 170, 90), width=2)
glow = lens.filter(ImageFilter.GaussianBlur(3))
img.alpha_composite(glow); img.alpha_composite(lens)
d = ImageDraw.Draw(img)
plate(img, [(96, 30), (W - 60, 30), (W - 84, 64), (96, 64)], (40, 92, 60), (14, 40, 26), (120, 255, 170, 255))   # title bar
for x, y, sx, sy in ((26, 32, 1, 1), (W - 27, 32, -1, 1), (26, H - 27, 1, -1), (W - 27, H - 27, -1, -1)):        # corner brackets and rivets
    d.line([(x, y + 34 * sy), (x, y + 10 * sy), (x + 10 * sx, y), (x + 34 * sx, y)], fill=(160, 255, 195, 230), width=4)
for x in (60, W // 2, W - 60):
    for y in (13, H - 8):
        d.ellipse([x - 5, y - 5, x + 5, y + 5], fill=(255, 224, 130, 255), outline=(90, 40, 8, 255), width=2)
for i in range(1400):                                                            # cloth grain on the orange
    x, y = rnd.randrange(W), rnd.randrange(H)
    p = img.getpixel((x, y))
    if p[3] and p[0] > 150 and p[1] > 60: img.putpixel((x, y), tuple(max(0, c - 22) for c in p[:3]) + (p[3],))
img.save(OUT + 'status_frame.png')

def star(d, cx, cy, r, fill):
    d.polygon([(cx + (r if i % 2 == 0 else r * .45) * math.sin(i * math.pi / 5), cy - (r if i % 2 == 0 else r * .45) * math.cos(i * math.pi / 5)) for i in range(10)], fill=fill)

sheet = Image.new('RGBA', (320, 64), (0, 0, 0, 0))
spots = {1: [(0, 0)], 2: [(-9, 3), (9, -3)], 3: [(0, -10), (-9, 7), (9, 7)], 4: [(-9, -9), (9, -9), (-9, 9), (9, 9)], 5: [(0, -12), (-12, -2), (12, -2), (-7, 11), (7, 11)]}
for n in range(1, 6):
    b = Image.new('RGBA', (256, 256), (0, 0, 0, 0)); d = ImageDraw.Draw(b)
    for i in range(60):                                                          # a shaded glass ball
        k = i / 59; r = 120 * (1 - k * .8)
        d.ellipse([128 - r - 26 * k, 128 - r - 30 * k, 128 + r - 26 * k, 128 + r - 30 * k], fill=(int(214 + 41 * k), int(96 + 150 * k), int(10 + 90 * k), 255))
    d.ellipse([8, 8, 248, 248], outline=(96, 36, 4, 255), width=10)
    for x, y in spots[n]: star(d, 128 + x * 5, 134 + y * 5, 30, (200, 22, 16, 255))
    d.ellipse([54, 36, 112, 76], fill=(255, 255, 255, 190))
    sheet.alpha_composite(b.resize((64, 64), Image.LANCZOS), ((n - 1) * 64, 0))
sheet.save(OUT + 'status_balls.png')

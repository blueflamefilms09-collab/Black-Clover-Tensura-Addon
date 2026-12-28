"""One page of the light books that fly in the Grimoire Tower: a bright rim and rows of written sparks, white on clear (the game tints it). python3 tools/gen_tower_light_page.py"""
import random
from PIL import Image, ImageFilter, ImageChops
W, H = 64, 80
r = random.Random(7)
line, soft = Image.new("L", (W, H)), Image.new("L", (W, H))
def dot(x, y, s, v):
    for dx in range(-s, s + 1):
        for dy in range(-s, s + 1):
            if 0 <= x + dx < W and 0 <= y + dy < H and dx * dx + dy * dy <= s * s + .5:
                line.putpixel((x + dx, y + dy), max(line.getpixel((x + dx, y + dy)), int(v * (1 - .5 * (dx * dx + dy * dy) / (s * s + 1)))))
for x in range(5, W - 4, 4): dot(x, 5, 1, 255); dot(x, H - 6, 1, 255)
for y in range(5, H - 4, 4): dot(W - 6, y, 1, 255); dot(4, y, 1, 200)
for row in range(14, H - 12, 8):
    x = 10
    while x < W - 14:
        if r.random() > .18: dot(x, row + r.randint(-1, 1), 1, r.randint(150, 235))
        x += 4
for x in range(W):
    for y in range(H): soft.putpixel((x, y), int(46 * min(1, x / 6, (W - 1 - x) / 6, y / 6, (H - 1 - y) / 6)))
a = ImageChops.lighter(ImageChops.lighter(line, line.filter(ImageFilter.GaussianBlur(2))), soft)
img = Image.new("RGBA", (W, H), (255, 255, 255, 0)); img.putalpha(a)
img.save("src/main/resources/assets/anime_multiverse/textures/entity/tower_light_page.png", optimize=True)

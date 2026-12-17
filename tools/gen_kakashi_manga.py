"""5.85.0: the three covers of Kakashi's manga (textures/item/manga/kakashi_N.png, 16x16): a plain Minecraft-style book (dark outline, spine, paper edge, a ribbon) with its own cover colour and badge:
1 orange with a leaf, 2 green with a hot-spring steam swirl, 3 red-brown with a maple leaf. Hand-coded with Pillow (not an art app). Run: python3 -B tools/gen_kakashi_manga.py"""
import os
from PIL import Image

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "anime_multiverse", "textures", "item", "manga")
K = (30, 18, 12, 255)
PAPER = (240, 228, 196, 255)
PAPER_D = (206, 190, 150, 255)
BADGES = {
    1: ((255, 140, 30), (200, 84, 8), (110, 40, 4), [(7, 4), (8, 4), (6, 5), (7, 5), (8, 5), (9, 5), (5, 6), (6, 6), (7, 6), (8, 6), (9, 6), (10, 6), (7, 7), (8, 7), (7, 8), (8, 8), (7, 9)]),      # a leaf
    2: ((90, 190, 110), (44, 130, 70), (20, 70, 36), [(6, 4), (7, 5), (8, 6), (7, 7), (6, 8), (7, 9), (9, 4), (10, 5), (9, 6), (10, 7), (9, 8)]),                                              # steam curls
    3: ((200, 70, 50), (150, 40, 30), (80, 20, 16), [(7, 4), (6, 5), (7, 5), (8, 5), (5, 6), (6, 6), (7, 6), (8, 6), (9, 6), (6, 7), (7, 7), (8, 7), (7, 8), (7, 9), (7, 10)]),                # a maple leaf
}


def cover(v):
    light, mid, dark, badge = BADGES[v]
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    for y in range(2, 15):
        for x in range(3, 14):
            px[x, y] = K
    for y in range(3, 14):
        for x in range(4, 13):
            px[x, y] = mid + (255,)
    for y in range(3, 14):                                   # spine, darker, left
        px[4, y] = dark + (255,)
        px[5, y] = dark + (255,)
    for x in range(6, 13):                                   # lit top edge and shaded bottom edge
        px[x, 3] = light + (255,)
        px[x, 13] = dark + (255,)
    for y in range(4, 13):                                   # paper edge, right side
        px[12, y] = PAPER if y % 2 else PAPER_D
    for (x, y) in badge:
        px[x + 1, y] = PAPER
    for y in range(11, 15):                                  # ribbon
        px[10, y] = (230, 200, 60, 255)
    return im


os.makedirs(OUT, exist_ok=True)
for v in (1, 2, 3):
    cover(v).save(os.path.join(OUT, "kakashi_%d.png" % v))
    print("wrote kakashi_%d.png" % v)

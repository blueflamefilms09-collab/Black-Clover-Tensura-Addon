"""Hero emblems drawn pixel by pixel on a native 32 x 32 grid (crisp shapes, lit from the upper left, a dark outline), not shrunk from a big drawing. Used by icons.py."""
from PIL import Image, ImageDraw

O = (16, 12, 24, 255)
def c(h, a=255): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,)

def outline(im, col=O):
    px = im.load(); out = im.copy(); op = out.load(); w, h = im.size
    for y in range(h):
        for x in range(w):
            if px[x, y][3] == 0 and any(0 <= x + dx < w and 0 <= y + dy < h and px[x + dx, y + dy][3] > 200 for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))): op[x, y] = col
    return out

def L(d, p, q, w, col): d.line([p, q], fill=col, width=w)

def draw(key):
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    if key == "krena":                                   # a long arming sword, light on the edge, a gold guard
        L(d, (7, 24), (24, 7), 5, c("3b4660")); L(d, (7, 24), (24, 7), 3, c("9fb0cc")); L(d, (8, 23), (23, 8), 1, c("f4f8ff"))
        for i in range(0, 15, 2): d.point((9 + i, 20 - i), fill=c("46e0ff"))
        d.polygon([(24, 7), (28, 3), (27, 8), (25, 10)], fill=c("dfe8f5")); d.point((27, 4), fill=(255, 255, 255, 255))
        L(d, (5, 17), (14, 26), 3, c("8a5a12")); L(d, (5, 17), (14, 26), 1, c("ffd25a")); d.rectangle([4, 16, 5, 17], fill=c("ffd25a")); d.rectangle([14, 26, 15, 27], fill=c("ffd25a"))
        L(d, (7, 24), (3, 28), 3, c("4a2c18")); L(d, (7, 24), (3, 28), 1, c("8a5a34")); d.ellipse([1, 27, 4, 30], fill=c("ffd25a"), outline=c("8a5a12"))
    elif key == "dogora":                                # a great axe: dark haft, a heavy head, a spike behind it
        L(d, (7, 29), (20, 7), 4, c("4a2c18")); L(d, (7, 29), (20, 7), 2, c("8a5a34")); L(d, (6, 28), (19, 7), 1, c("c2905a"))
        d.polygon([(15, 6), (24, 2), (30, 9), (28, 17), (21, 15), (23, 10)], fill=c("424a5a")); d.polygon([(16, 7), (24, 4), (28, 9), (26, 14), (22, 12), (24, 9)], fill=c("8e9ab0"))
        d.line([(24, 4), (28, 9), (26, 14)], fill=c("eef3ff"), width=1); d.point((25, 6), fill=(255, 255, 255, 255))
        d.polygon([(14, 9), (6, 10), (8, 15), (14, 14)], fill=c("424a5a")); d.polygon([(13, 10), (8, 11), (9, 13), (13, 13)], fill=c("8e9ab0"))
        d.rectangle([15, 11, 19, 14], fill=c("201a28"))
        for p in ((27, 20), (29, 18), (25, 22), (30, 23)): d.point(p, fill=c("ff9a2a"))
    elif key == "cecile":                                # a meteor: white core, fire shell and a long burning tail
        d.polygon([(2, 30), (8, 22), (13, 17), (18, 22), (10, 26)], fill=c("7a2a9a")); d.polygon([(4, 28), (10, 21), (14, 18), (16, 21), (9, 25)], fill=c("d65a2a"))
        d.polygon([(7, 25), (12, 20), (15, 19), (15, 21), (10, 24)], fill=c("ffb02e"))
        d.ellipse([13, 5, 28, 20], fill=c("c2431a")); d.ellipse([14, 6, 27, 19], fill=c("f08a1e")); d.ellipse([16, 8, 25, 17], fill=c("ffd23a")); d.ellipse([18, 10, 23, 15], fill=c("fff4c0"))
        d.arc([13, 5, 28, 20], 200, 290, fill=c("fff4c0")); d.point((19, 11), fill=(255, 255, 255, 255))
        for p in ((6, 6), (3, 12), (27, 26), (24, 2)): d.line([(p[0] - 1, p[1]), (p[0] + 1, p[1])], fill=c("e8d8ff")); d.line([(p[0], p[1] - 1), (p[0], p[1] + 1)], fill=c("e8d8ff"))
    elif key == "keel":                                  # a drop of light with a cross
        d.polygon([(16, 2), (24, 14), (26, 20), (22, 27), (16, 30), (10, 27), (6, 20), (8, 14)], fill=c("a8741a"))
        d.polygon([(16, 4), (23, 15), (24, 20), (21, 26), (16, 28), (11, 26), (8, 20), (9, 15)], fill=c("f0b82e"))
        d.polygon([(16, 6), (21, 15), (14, 24), (10, 20), (11, 15)], fill=c("ffe58a")); d.polygon([(16, 8), (19, 15), (14, 19), (12, 16)], fill=c("fff6c8"))
        d.rectangle([15, 12, 17, 25], fill=(255, 255, 255, 255)); d.rectangle([11, 16, 21, 18], fill=(255, 255, 255, 255)); d.point((13, 9), fill=(255, 255, 255, 255))
        d.rectangle([15, 25, 17, 25], fill=c("fff6c8"))
    elif key == "sophie":                                # a spirit orb crowned by leaves
        d.ellipse([7, 8, 25, 26], fill=c("1d6a38")); d.ellipse([8, 9, 24, 25], fill=c("3fae5a")); d.ellipse([10, 11, 21, 22], fill=c("9af0a8")); d.ellipse([12, 13, 17, 18], fill=c("f0fff2")); d.point((11, 12), fill=(255, 255, 255, 255))
        for (x, y, dx, dy) in ((16, 3, 0, 1), (4, 12, 1, 0), (28, 12, -1, 0), (6, 25, 1, -1), (26, 25, -1, -1)):
            d.polygon([(x, y), (x + 3 + dx * 2, y + 3 + dy * 2), (x, y + 6), (x - 3 + dx * 2, y + 3 + dy * 2)] if dx == 0 else [(x, y - 3), (x + 4, y), (x, y + 3), (x - 4, y)], fill=c("2f9a4e"), outline=c("145c2c"))
        L(d, (16, 8), (16, 5), 1, c("145c2c"))
    elif key == "formar":                                # a long bow and a glowing arrow
        d.arc([3, 2, 27, 30], 285, 75, fill=c("4a2c18"), width=3); d.arc([4, 3, 26, 29], 290, 70, fill=c("b8814c"), width=1)
        d.line([(21, 4), (21, 28)], fill=c("e8e8f0"), width=1); d.line([(4, 16), (29, 16)], fill=c("8a5a34"), width=2); d.line([(4, 15), (29, 15)], fill=c("f0d9a0"), width=1)
        d.polygon([(29, 13), (31, 16), (29, 19)], fill=c("fff4a0")); d.rectangle([28, 15, 29, 16], fill=(255, 255, 255, 255))
        d.polygon([(4, 13), (1, 11), (4, 15)], fill=c("46e0ff")); d.polygon([(4, 19), (1, 21), (4, 17)], fill=c("46e0ff")); d.point((6, 16), fill=c("fff4a0"))
    elif key == "merle":                                 # a rock fist with a glowing core
        d.rounded_rectangle([7, 12, 25, 27], 3, fill=c("5a4a3a")); d.rounded_rectangle([8, 13, 24, 26], 3, fill=c("a08a6a"))
        for x in (8, 12, 16, 20): d.rounded_rectangle([x, 7, x + 4, 15], 2, fill=c("b8a07a"), outline=c("5a4a3a"))
        d.rounded_rectangle([5, 17, 10, 24], 2, fill=c("a08a6a"), outline=c("5a4a3a")); d.rectangle([9, 27, 24, 30], fill=c("3e3226"))
        d.line([(10, 18), (13, 22)], fill=c("5a4a3a")); d.line([(19, 19), (22, 24)], fill=c("5a4a3a")); d.line([(9, 8), (10, 8)], fill=c("e8d8b0")); d.line([(13, 8), (14, 8)], fill=c("e8d8b0"))
        d.ellipse([14, 20, 19, 25], fill=c("46e0ff"), outline=c("1f7fb0")); d.point((15, 21), fill=(255, 255, 255, 255))
    elif key == "luke":                                  # a cursed skull
        d.ellipse([5, 3, 27, 21], fill=c("6a6252")); d.ellipse([6, 4, 26, 20], fill=c("e8e0d0")); d.ellipse([8, 5, 20, 12], fill=c("f8f4ea"))
        d.rectangle([10, 18, 22, 28], fill=c("6a6252")); d.rectangle([11, 18, 21, 27], fill=c("d8d0bc"))
        d.ellipse([8, 10, 14, 17], fill=O); d.ellipse([18, 10, 24, 17], fill=O); d.rectangle([10, 12, 12, 14], fill=c("c68cff")); d.rectangle([20, 12, 22, 14], fill=c("c68cff")); d.point((11, 12), fill=(255, 255, 255, 255)); d.point((21, 12), fill=(255, 255, 255, 255))
        d.polygon([(15, 17), (17, 17), (18, 20), (14, 20)], fill=O)
        for x in (12, 15, 18): d.line([(x, 22), (x, 27)], fill=c("6a6252"))
        d.line([(9, 6), (12, 9)], fill=c("a89f88"))
    elif key == "rosalina":                              # a song: two joined notes over waves
        d.ellipse([4, 17, 12, 24], fill=c("1f7fb0")); d.ellipse([5, 17, 11, 22], fill=c("7fe0ff")); d.ellipse([17, 19, 25, 26], fill=c("1f7fb0")); d.ellipse([18, 19, 24, 24], fill=c("7fe0ff"))
        d.rectangle([11, 5, 12, 21], fill=c("e8fbff")); d.rectangle([24, 7, 25, 23], fill=c("e8fbff")); d.polygon([(11, 4), (26, 6), (26, 11), (11, 9)], fill=c("46e0ff"), outline=c("1f7fb0")); d.polygon([(12, 5), (25, 7), (25, 8), (12, 6)], fill=(255, 255, 255, 255))
        for k in range(2): d.arc([-6, 26 + k * 2, 38, 36 + k * 2], 200, 340, fill=c("9fe8ff"), width=1)
    elif key == "igunomas":                              # a trident rising from the sea
        d.line([(16, 10), (16, 29)], fill=c("4a5a70"), width=3); d.line([(16, 10), (16, 29)], fill=c("9fb0cc"), width=1)
        d.line([(8, 12), (24, 12)], fill=c("4a5a70"), width=3); d.line([(8, 11), (24, 11)], fill=c("cfd8e6"), width=1)
        d.line([(8, 4), (8, 12)], fill=c("4a5a70"), width=3); d.line([(24, 4), (24, 12)], fill=c("4a5a70"), width=3)
        for x in (8, 16, 24): d.polygon([(x - 3, 6), (x, 0), (x + 3, 6)], fill=c("dfe8f5"), outline=c("4a5a70")); d.point((x, 3), fill=(255, 255, 255, 255))
        d.polygon([(5, 8), (8, 11), (6, 12)], fill=c("9fb0cc")); d.polygon([(27, 8), (24, 11), (26, 12)], fill=c("9fb0cc"))
        for k in range(2): d.arc([-6, 24 + k * 3, 38, 34 + k * 3], 200, 340, fill=c("46c8ff"), width=2)
    elif key == "shia":                                  # a beast paw with claw marks behind it
        for i, x in enumerate((4, 12, 20)): d.polygon([(x, 0), (x + 2, 0), (x + 9, 31), (x + 7, 31)], fill=(255, 235, 210, 110))
        d.ellipse([8, 15, 24, 29], fill=c("6a3a1a")); d.ellipse([9, 16, 23, 28], fill=c("d8742a")); d.ellipse([11, 17, 19, 24], fill=c("f0a050")); d.point((12, 18), fill=c("fff0d0"))
        for x, y in ((4, 12), (10, 7), (19, 7), (26, 12)): d.ellipse([x - 3, y - 3, x + 3, y + 4], fill=c("6a3a1a")); d.ellipse([x - 2, y - 2, x + 2, y + 3], fill=c("d8742a")); d.point((x - 1, y - 1), fill=c("f0a050"))
    elif key == "ghost":                                 # a spirit: a rounded hood, glowing eyes, a ragged tail
        d.polygon([(6, 28), (5, 14), (9, 6), (16, 3), (23, 6), (27, 14), (26, 28), (22, 25), (19, 29), (16, 25), (13, 29), (10, 25)], fill=c("3f8f9a"))
        d.polygon([(7, 26), (7, 14), (10, 7), (16, 5), (22, 7), (25, 14), (24, 26), (21, 23), (19, 27), (16, 23), (13, 27), (10, 23)], fill=c("9fe8d0"))
        d.polygon([(9, 12), (10, 8), (15, 6), (13, 10)], fill=c("e8fff6")); d.polygon([(8, 22), (8, 14), (12, 14), (11, 21)], fill=c("c8f6e4"))
        d.polygon([(9, 11), (14, 12), (13, 16), (9, 15)], fill=O); d.polygon([(23, 11), (18, 12), (19, 16), (23, 15)], fill=O)
        d.rectangle([11, 12, 12, 14], fill=c("46e0ff")); d.rectangle([20, 12, 21, 14], fill=c("46e0ff")); d.ellipse([14, 18, 18, 22], fill=O)
    elif key == "slash":                                 # a crescent of light across the sky
        d.arc([-6, 4, 38, 52], 215, 325, fill=c("46a8e0"), width=9); d.arc([-4, 6, 36, 50], 218, 322, fill=c("cfeeff"), width=6); d.arc([-2, 8, 34, 48], 222, 318, fill=(255, 255, 255, 255), width=2)
        d.polygon([(2, 14), (6, 8), (8, 14)], fill=c("cfeeff")); d.polygon([(30, 14), (26, 8), (24, 14)], fill=c("cfeeff"))
        for p in ((8, 24), (24, 26), (16, 29)): d.point(p, fill=c("9fe8ff"))
    return outline(im)

NATIVE = {"krena", "dogora", "cecile", "keel", "sophie", "formar", "merle", "luke", "rosalina", "igunomas", "shia"}

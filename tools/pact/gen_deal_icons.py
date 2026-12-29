"""Refined Silver Tongue / Mephisto icons: the owner's original composition (scales over a sealed contract in a gold frame), redrawn crisp (no blur), with outlines,
highlights and dithering, 32 x 32, plus 12 frame strips with a glint on the gold. The old files are in textures/skill/classic/pact_old/.
python tools/pact/gen_deal_icons.py"""
import os, shutil
from PIL import Image
R = "src/main/resources/assets/anime_multiverse/textures/skill/"
GOLD = [(96, 58, 16), (160, 106, 30), (214, 160, 48), (246, 206, 88), (255, 240, 160)]
PAPER = [(150, 128, 96), (196, 172, 128), (230, 212, 168), (250, 240, 204)]
INK = (124, 100, 72)
SEAL = [(120, 12, 24), (196, 24, 40), (240, 70, 72), (255, 160, 150)]
BG = {"unique": [(30, 16, 14), (44, 24, 20), (58, 32, 26)], "mephisto": [(14, 10, 32), (28, 18, 52), (44, 30, 72)]}

def icon(kind, t):
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); px = im.load()
    def put(x, y, c):
        if 0 <= x < 32 and 0 <= y < 32: px[x, y] = c + (255,)
    bg = BG[kind]
    for y in range(32):
        for x in range(32):
            if (x in (0, 31) and y in (0, 1, 30, 31)) or (y in (0, 31) and x in (0, 1, 30, 31)): continue
            e = min(x, y, 31 - x, 31 - y)
            c = GOLD[2] if e == 0 else GOLD[1] if e == 1 else GOLD[0] if e == 2 else bg[0 if y < 10 else 1 if y < 22 else 2]
            px[x, y] = c + (255,)
    def line(x0, y0, x1, y1, c):
        n = max(abs(x1 - x0), abs(y1 - y0), 1)
        for i in range(n + 1): put(round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n), c)
    # the post and beam, outlined, lit from the left
    for y in range(7, 21): put(14, y, GOLD[3]); put(15, y, GOLD[2]); put(16, y, GOLD[1]); put(13, y, GOLD[0]); put(17, y, GOLD[0])
    for x in range(6, 26): put(x, 8, GOLD[4] if x < 16 else GOLD[3]); put(x, 9, GOLD[2]); put(x, 10, GOLD[1]); put(x, 7, GOLD[0]); put(x, 11, GOLD[0]) if 5 < x < 26 and not 13 <= x <= 17 else None
    if kind == "unique":
        for dx, dy, c in ((0, 0, GOLD[4]), (1, 0, GOLD[3]), (0, 1, GOLD[3]), (1, 1, GOLD[2])): put(14 + dx, 4 + dy, c)
        put(14, 3, GOLD[0]); put(15, 3, GOLD[0]); put(13, 4, GOLD[0]); put(16, 4, GOLD[0]); put(13, 5, GOLD[0]); put(16, 5, GOLD[0]); put(14, 6, GOLD[0]); put(15, 6, GOLD[0])
    else:
        for x in range(11, 20): put(x, 5, GOLD[3]); put(x, 6, GOLD[2])
        for x in (11, 13, 15, 17, 19): put(x, 4, GOLD[4]); put(x, 3, GOLD[3])
        put(15, 5, SEAL[2]); put(15, 6, SEAL[1])
    # chains and pans
    for cx in (7, 24):
        line(cx, 11, cx - 3, 16, (84, 60, 52)); line(cx, 11, cx + 3, 16, (84, 60, 52))
        for i, w in enumerate((3, 3, 2)):
            for x in range(cx - w - 1 + (0 if i < 2 else 1), cx + w + 2 - (0 if i < 2 else 1)):
                put(x, 16 + i, GOLD[4 if (i == 0 and x < cx) else 3 if i == 0 else 2 if i == 1 else 1])
        for x in range(cx - 3, cx + 4): put(x, 19, GOLD[0])
    # the contract with its seal
    for y in range(20, 30):
        for x in range(8, 24):
            e = min(x - 8, 23 - x, y - 20, 29 - y)
            put(x, y, PAPER[0] if e == 0 else PAPER[1] if (x - 8) < 2 or y == 28 else PAPER[3] if y < 22 else PAPER[2])
    for y, w in ((22, 9), (25, 6)): line(10, y, 10 + w, y, INK); line(10, y + 1, 10 + w, y + 1, PAPER[1])
    for dx, dy in ((0, 0), (1, 0), (2, 0), (-1, 1), (0, 1), (1, 1), (2, 1), (3, 1), (-1, 2), (0, 2), (1, 2), (2, 2), (3, 2), (0, 3), (1, 3), (2, 3)):
        put(20 + dx, 24 + dy, SEAL[1])
    for dx, dy in ((0, 0), (1, 0), (-1, 1), (0, 1)): put(20 + dx, 24 + dy, SEAL[2])
    put(20, 24, SEAL[3]); put(20, 27, SEAL[0]); put(21, 27, SEAL[0]); put(22, 26, SEAL[0])
    # a glint that slides along the beam
    gx = 7 + int(round(17 * t))
    put(gx, 8, (255, 255, 255)); put(gx - 1, 8, GOLD[4]); put(gx + 1, 8, GOLD[4]); put(gx, 9, GOLD[4])
    return im

def main():
    old = R + "classic/pact_old/"
    for n, k in (("silver_tongue", "unique"), ("mephisto", "mephisto")):
        icon(k, 0.0).save(R + n + ".png", optimize=True)
        strip = Image.new("RGBA", (32, 32 * 12))
        for f in range(12): strip.paste(icon(k, f / 11.0), (0, 32 * f))
        strip.save(R + "extra/" + n + "_anim.png", optimize=True); strip.save(R + "anim/" + n + "_anim.png", optimize=True)
    shutil.copy(old + "client_under_contract.png", R + "client_under_contract.png")     # the Client keeps its sealed hand
if __name__ == "__main__": main()

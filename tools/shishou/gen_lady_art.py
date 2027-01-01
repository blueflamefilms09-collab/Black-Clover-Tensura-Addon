"""6.7.2 art of the System Lady NPC: a 64x64 slim player-model skin, a wing sprite and a halo ring.
Made with PIL (a script, not a painting app; reported as such in the hand-over). Custom design inspired by the anime's "faceless white angel": silver-white long hair,
white robe with blue trim and gold edge, calm closed blue eyes. Run: python3 tools/shishou/gen_lady_art.py"""
import math, os, random
from PIL import Image, ImageDraw, ImageFilter

ROOT = os.path.join(os.path.dirname(__file__), '..', '..', 'src', 'main', 'resources', 'assets', 'anime_multiverse', 'textures', 'entity', 'system_lady')
os.makedirs(ROOT, exist_ok=True)
rnd = random.Random(7)

SKIN, SKIN_D = (246, 228, 216, 255), (228, 204, 192, 255)
HAIR, HAIR_D, HAIR_L = (226, 232, 246, 255), (170, 184, 216, 255), (250, 252, 255, 255)
ROBE, ROBE_D, ROBE_L = (244, 247, 255, 255), (206, 216, 236, 255), (255, 255, 255, 255)
TRIM, GOLD = (86, 150, 230, 255), (236, 196, 96, 255)
EYE = (96, 170, 255, 255)


def px(im, x, y, c):
    if 0 <= x < 64 and 0 <= y < 64:
        im.putpixel((x, y), c)


def fill(im, x, y, w, h, c, noise=0):
    for j in range(h):
        for i in range(w):
            k = rnd.randint(-noise, noise) if noise else 0
            px(im, x + i, y + j, (max(0, min(255, c[0] + k)), max(0, min(255, c[1] + k)), max(0, min(255, c[2] + k)), c[3]))


def skin():
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    # head (hair cap + face): top, bottom, right, front, left, back
    fill(im, 8, 0, 8, 8, HAIR, 6); fill(im, 16, 0, 8, 8, HAIR_D, 4)
    fill(im, 0, 8, 8, 8, HAIR, 6); fill(im, 16, 8, 8, 8, HAIR, 6); fill(im, 24, 8, 8, 8, HAIR_D, 6)
    fill(im, 8, 8, 8, 8, SKIN)                                   # face
    fill(im, 8, 8, 8, 2, HAIR, 5)                                # fringe
    for x in (8, 9, 14, 15): fill(im, x, 10, 1, 3, HAIR, 5)      # side locks framing the face
    fill(im, 10, 12, 1, 1, EYE); fill(im, 13, 12, 1, 1, EYE)     # calm eyes
    fill(im, 10, 11, 1, 1, HAIR_D); fill(im, 13, 11, 1, 1, HAIR_D)
    px(im, 11, 14, SKIN_D); px(im, 12, 14, SKIN_D)
    # body (robe): top, bottom, right, front, left, back
    fill(im, 20, 16, 8, 4, ROBE_D); fill(im, 28, 16, 8, 4, ROBE_D)
    fill(im, 16, 20, 4, 12, ROBE, 3); fill(im, 28, 20, 4, 12, ROBE, 3); fill(im, 32, 20, 8, 12, ROBE_D, 3)
    fill(im, 20, 20, 8, 12, ROBE_L, 2)
    fill(im, 20, 20, 8, 2, SKIN)                                 # neckline
    fill(im, 22, 22, 4, 1, GOLD)                                 # collar clasp
    fill(im, 23, 23, 2, 9, TRIM)                                 # centre sash
    fill(im, 20, 30, 8, 1, GOLD); fill(im, 20, 31, 8, 1, TRIM)  # hem
    fill(im, 32, 20, 8, 7, HAIR_D, 5)                            # hair falling over the back
    # right arm (slim 3 wide): top, bottom, right, front, left, back
    fill(im, 44, 16, 3, 4, ROBE); fill(im, 47, 16, 3, 4, ROBE_D)
    fill(im, 40, 20, 4, 12, ROBE, 3); fill(im, 44, 20, 3, 12, ROBE_L, 2); fill(im, 47, 20, 4, 12, ROBE, 3); fill(im, 51, 20, 3, 12, ROBE_D, 3)
    for x0, w in ((40, 4), (44, 3), (47, 4), (51, 3)): fill(im, x0, 29, w, 1, GOLD); fill(im, x0, 30, w, 2, SKIN)   # gold cuff, bare hand
    # left arm: top, bottom, right, front, left, back
    fill(im, 36, 48, 3, 4, ROBE); fill(im, 39, 48, 3, 4, ROBE_D)
    fill(im, 32, 52, 4, 12, ROBE, 3); fill(im, 36, 52, 3, 12, ROBE_L, 2); fill(im, 39, 52, 4, 12, ROBE, 3); fill(im, 43, 52, 3, 12, ROBE_D, 3)
    for x0, w in ((32, 4), (36, 3), (39, 4), (43, 3)): fill(im, x0, 61, w, 1, GOLD); fill(im, x0, 62, w, 2, SKIN)
    # legs (white boots with blue band): right leg top, bottom, right, front, left, back / left leg likewise
    for (ox, oy) in ((0, 16), (16, 48)):
        fill(im, ox + 4, oy, 4, 4, ROBE_D); fill(im, ox + 8, oy, 4, 4, ROBE_D)
        for x0 in (ox, ox + 4, ox + 8, ox + 12):
            fill(im, x0, oy + 4, 4, 12, ROBE, 3)
            fill(im, x0, oy + 4, 4, 1, GOLD)
            fill(im, x0, oy + 5, 4, 5, ROBE_L, 2)
            fill(im, x0, oy + 10, 4, 1, TRIM)
            fill(im, x0, oy + 11, 4, 5, ROBE_D, 3)
    im.save(os.path.join(ROOT, 'skin.png'))


def feather(d, cx, cy, ang, ln, wd, col):
    pts = []
    for i in range(13):
        t = i / 12; w = math.sin(t * math.pi) * wd
        pts.append((cx + math.cos(ang) * ln * t - math.sin(ang) * w, cy + math.sin(ang) * ln * t + math.cos(ang) * w))
    for i in range(12, -1, -1):
        t = i / 12; w = math.sin(t * math.pi) * wd
        pts.append((cx + math.cos(ang) * ln * t + math.sin(ang) * w, cy + math.sin(ang) * ln * t - math.cos(ang) * w))
    d.polygon(pts, fill=col)


def wings():
    """One wing (the right one), root at the left edge middle; the renderer mirrors it. 128x128, three feather tiers, soft gold edge."""
    S = 4
    im = Image.new('RGBA', (128 * S, 128 * S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    root = (6 * S, 70 * S)
    tiers = [(1.0, (255, 255, 255, 235)), (0.78, (236, 244, 255, 235)), (0.56, (214, 230, 255, 235))]
    for k, (sc, col) in enumerate(tiers):
        n = 9 - k
        for i in range(n):
            a = -1.05 + (i / (n - 1)) * 1.7                         # fan from upward to slightly down
            ln = (108 - abs(a + 0.1) * 22) * sc * S
            feather(d, root[0], root[1] - k * 2 * S, a - 0.0, ln, (7.5 - k) * S * sc, col)
    im = im.resize((128, 128), Image.LANCZOS)
    edge = im.filter(ImageFilter.GaussianBlur(2.2))
    tint = Image.new('RGBA', im.size, (255, 232, 160, 0))
    tint.putalpha(edge.split()[3].point(lambda v: int(v * 0.5)))
    out = Image.alpha_composite(tint, im)
    out.save(os.path.join(ROOT, 'wings.png'))


def halo():
    S = 4
    n = 64
    im = Image.new('RGBA', (n * S, n * S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    c = n * S / 2
    d.ellipse((c - 26 * S, c - 26 * S, c + 26 * S, c + 26 * S), outline=(255, 238, 170, 255), width=3 * S)
    d.ellipse((c - 21 * S, c - 21 * S, c + 21 * S, c + 21 * S), outline=(255, 252, 230, 200), width=1 * S)
    for i in range(24):                                              # little rune ticks on the ring
        a = i / 24 * math.tau
        d.line((c + math.cos(a) * 28 * S, c + math.sin(a) * 28 * S, c + math.cos(a) * 31 * S, c + math.sin(a) * 31 * S), fill=(255, 226, 140, 230), width=S)
    im = im.resize((n, n), Image.LANCZOS)
    bloom = im.filter(ImageFilter.GaussianBlur(3))
    Image.alpha_composite(bloom, im).save(os.path.join(ROOT, 'halo.png'))


if __name__ == '__main__':
    skin(); wings(); halo()
    print('wrote', os.listdir(ROOT))

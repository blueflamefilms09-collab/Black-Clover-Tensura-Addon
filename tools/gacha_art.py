"""6.11.0 art of the Unlimited Gacha: 25 follower skins (5 rarity palettes SR..SUR x 5 roles; 64x64 slim player layout) and the skill icon. PIL script, not a painting app (reported so). Run: python3 tools/gacha_art.py"""
import os, random
from PIL import Image, ImageDraw
BASE = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources', 'assets', 'anime_multiverse', 'textures')
os.makedirs(BASE + '/entity/gacha', exist_ok=True)
RAR = {  # name: (robe, robe_dark, trim, hair, eye)
    'sr':  ((70, 120, 170), (40, 80, 120), (200, 210, 225), (60, 50, 70), (120, 200, 255)),
    'ssr': ((60, 150, 110), (30, 100, 70), (230, 220, 150), (230, 230, 240), (140, 255, 190)),
    'sssr': ((130, 70, 180), (80, 40, 120), (240, 200, 90), (30, 20, 50), (230, 150, 255)),
    'ur':  ((200, 110, 40), (140, 70, 20), (255, 230, 140), (250, 240, 200), (255, 190, 80)),
    'sur': ((170, 30, 60), (100, 15, 35), (255, 215, 90), (20, 10, 20), (255, 90, 120)),
}
ROLE_ACCENT = [(220, 70, 70), (90, 140, 255), (110, 210, 110), (190, 190, 200), (255, 150, 220)]  # warrior mage archer tank healer
SKIN, SKIN_D = (240, 214, 196), (216, 188, 170)
rnd = random.Random(11)
def f(im, x, y, w, h, c, n=0):
    for j in range(h):
        for i in range(w):
            k = rnd.randint(-n, n) if n else 0
            if 0 <= x + i < 64 and 0 <= y + j < 64: im.putpixel((x + i, y + j), tuple(max(0, min(255, c[t] + k)) for t in range(3)) + (255,))
def skin(p, role):
    robe, dark, trim, hair, eye = RAR[p]; acc = ROLE_ACCENT[role]
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    f(im, 8, 0, 8, 8, hair, 5); f(im, 16, 0, 8, 8, hair, 5); f(im, 0, 8, 8, 8, hair, 5); f(im, 16, 8, 8, 8, hair, 5); f(im, 24, 8, 8, 8, hair, 5)
    f(im, 8, 8, 8, 8, SKIN); f(im, 8, 8, 8, 2, hair, 4)
    f(im, 9, 12, 2, 1, (255, 255, 255)); f(im, 13, 12, 2, 1, (255, 255, 255)); f(im, 10, 12, 1, 1, eye); f(im, 14, 12, 1, 1, eye)   # eyes with whites
    f(im, 9, 11, 2, 1, hair); f(im, 13, 11, 2, 1, hair); f(im, 11, 14, 2, 1, SKIN_D)
    f(im, 20, 16, 16, 4, dark); f(im, 16, 20, 4, 12, robe, 4); f(im, 20, 20, 8, 12, robe, 4); f(im, 28, 20, 4, 12, dark, 4); f(im, 32, 20, 8, 12, dark, 4)
    f(im, 20, 20, 8, 2, SKIN); f(im, 23, 22, 2, 10, acc); f(im, 20, 30, 8, 1, trim); f(im, 20, 22, 8, 1, trim)
    for ox, oy in ((40, 16), (32, 48)):
        f(im, ox + 4, oy, 6, 4, robe); f(im, ox, oy + 4, 14, 8, robe, 4); f(im, ox, oy + 11, 14, 1, trim); f(im, ox, oy + 12, 14, 4, SKIN)
    for ox, oy in ((0, 16), (16, 48)):
        f(im, ox + 4, oy, 8, 4, dark); f(im, ox, oy + 4, 16, 12, dark, 4); f(im, ox + 4, oy + 4, 4, 12, robe, 3); f(im, ox, oy + 13, 16, 3, acc)
    im.save(BASE + '/entity/gacha/%s_%d.png' % (p, role))
for p in RAR:
    for r in range(5): skin(p, r)
# icon: a gold gacha capsule with a violet swirl
ic = Image.new('RGBA', (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(ic)
d.ellipse((4, 4, 27, 27), fill=(40, 20, 80, 255), outline=(240, 200, 90, 255), width=2)
d.pieslice((7, 7, 24, 24), 180, 360, fill=(200, 90, 255, 255)); d.pieslice((7, 7, 24, 24), 0, 180, fill=(250, 245, 255, 255)); d.line((7, 15, 24, 15), fill=(240, 200, 90, 255), width=2)
d.ellipse((13, 12, 18, 17), fill=(240, 200, 90, 255), outline=(40, 20, 80, 255))
ic.save(BASE + '/skill/unlimited_gacha.png'); print('done')

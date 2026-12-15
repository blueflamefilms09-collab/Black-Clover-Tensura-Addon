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
BOX = {  # name: (u, v, w, h, d) base uv; overlay uv in OVER
    'head': (0, 0, 8, 8, 8), 'body': (16, 16, 8, 12, 4), 'rarm': (40, 16, 3, 12, 4), 'larm': (32, 48, 3, 12, 4), 'rleg': (0, 16, 4, 12, 4), 'lleg': (16, 48, 4, 12, 4)}
OVER = {'head': (32, 0), 'body': (16, 32), 'rarm': (40, 32), 'larm': (48, 48), 'rleg': (0, 32), 'lleg': (0, 48)}
def rect(name, face, over=False):
    u, v, w, h, d = BOX[name]
    if over: u, v = OVER[name]
    return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}[face]
def sh(c, k): return tuple(max(0, min(255, int(x * k))) for x in c[:3])
def paint(im, name, face, x, y, w, h, c, n=0, over=False, grad=0.0):
    rx, ry, rw, rh = rect(name, face, over)
    for j in range(h):
        for i in range(w):
            if x + i < 0 or y + j < 0 or x + i >= rw or y + j >= rh: continue
            k = 1.0 + rnd.uniform(-n, n) / 255.0 * 4 + grad * (j / max(1, h - 1) - 0.5)
            im.putpixel((rx + x + i, ry + y + j), sh(c, k) + (255,))
def skin(p, role):
    robe, dark, trim, hair, eye = RAR[p]; acc = ROLE_ACCENT[role]
    steel, steel_d = (170, 178, 192), (112, 120, 138)
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    # ---- head base: skin all round, then hair on top/sides/back
    for f in ('top', 'bottom', 'right', 'front', 'left', 'back'): paint(im, 'head', f, 0, 0, 8, 8, SKIN, 2)
    paint(im, 'head', 'top', 0, 0, 8, 8, hair, 6); paint(im, 'head', 'back', 0, 0, 8, 8, hair, 6)
    for f in ('right', 'left'): paint(im, 'head', f, 0, 0, 8, 3, hair, 6); paint(im, 'head', f, 4, 3, 4, 5, hair, 6)
    paint(im, 'head', 'front', 0, 0, 8, 2, hair, 6)
    for x, ln in ((0, 5), (1, 3), (6, 3), (7, 5), (3, 3), (4, 2)): paint(im, 'head', 'front', x, 2, 1, ln - 2 if ln > 2 else 1, hair, 6)
    paint(im, 'head', 'front', 1, 3, 2, 1, sh(hair, 0.7)); paint(im, 'head', 'front', 5, 3, 2, 1, sh(hair, 0.7))            # brows
    paint(im, 'head', 'front', 1, 4, 2, 1, (250, 250, 255)); paint(im, 'head', 'front', 5, 4, 2, 1, (250, 250, 255))       # eye whites
    paint(im, 'head', 'front', 2, 4, 1, 1, eye); paint(im, 'head', 'front', 5, 4, 1, 1, eye)                              # irises
    paint(im, 'head', 'front', 1, 4, 1, 1, sh(eye, 0.45)) if False else None
    paint(im, 'head', 'front', 1, 5, 2, 1, sh(SKIN, 0.9)); paint(im, 'head', 'front', 5, 5, 2, 1, sh(SKIN, 0.9))          # lower lids
    paint(im, 'head', 'front', 3, 5, 2, 1, sh(SKIN, 0.86)); paint(im, 'head', 'front', 3, 6, 2, 1, (200, 110, 120))        # nose shade, mouth
    paint(im, 'head', 'front', 1, 6, 1, 1, (240, 170, 170)); paint(im, 'head', 'front', 6, 6, 1, 1, (240, 170, 170))        # blush
    # ---- head outer layer by role
    if role == 0:   # warrior: spiky hair + headband
        paint(im, 'head', 'top', 0, 0, 8, 8, hair, 8, True); paint(im, 'head', 'back', 0, 0, 8, 3, hair, 8, True); paint(im, 'head', 'front', 0, 0, 8, 1, hair, 8, True)
        for f in ('right', 'left', 'back', 'front'): paint(im, 'head', f, 0, 2, 8, 1, acc, 3, True)
    elif role == 1:  # mage: hood and a brimmed look
        for f in ('top', 'right', 'left', 'back'): paint(im, 'head', f, 0, 0, 8, 8, robe, 5, True)
        paint(im, 'head', 'front', 0, 0, 8, 2, robe, 5, True); paint(im, 'head', 'front', 0, 2, 1, 5, robe, 5, True); paint(im, 'head', 'front', 7, 2, 1, 5, robe, 5, True); paint(im, 'head', 'front', 0, 1, 8, 1, trim, 0, True)
    elif role == 2:  # archer: low hood, scarf
        for f in ('top', 'right', 'left', 'back'): paint(im, 'head', f, 0, 0, 8, 6, dark, 5, True)
        paint(im, 'head', 'front', 0, 0, 8, 2, dark, 5, True); paint(im, 'head', 'front', 0, 6, 8, 2, trim, 0, True) if False else None
    elif role == 3:  # tank: helmet with cheek guards and a visor gap
        for f in ('top', 'right', 'left', 'back'): paint(im, 'head', f, 0, 0, 8, 8, steel, 6, True)
        paint(im, 'head', 'front', 0, 0, 8, 3, steel, 6, True); paint(im, 'head', 'front', 0, 3, 1, 5, steel_d, 4, True); paint(im, 'head', 'front', 7, 3, 1, 5, steel_d, 4, True); paint(im, 'head', 'front', 3, 0, 2, 3, acc, 0, True)
    else:            # healer: long hair + veil band
        paint(im, 'head', 'back', 0, 0, 8, 8, hair, 8, True); paint(im, 'head', 'right', 4, 0, 4, 8, hair, 8, True); paint(im, 'head', 'left', 0, 0, 4, 8, hair, 8, True); paint(im, 'head', 'front', 0, 1, 8, 1, acc, 0, True)
    # ---- body
    paint(im, 'body', 'front', 0, 0, 8, 12, robe, 3, grad=-0.25); paint(im, 'body', 'back', 0, 0, 8, 12, dark, 3); paint(im, 'body', 'right', 0, 0, 4, 12, dark, 3); paint(im, 'body', 'left', 0, 0, 4, 12, dark, 3)
    paint(im, 'body', 'top', 0, 0, 8, 4, dark); paint(im, 'body', 'bottom', 0, 0, 8, 4, dark)
    paint(im, 'body', 'front', 3, 0, 2, 2, SKIN); paint(im, 'body', 'front', 2, 0, 1, 1, trim); paint(im, 'body', 'front', 5, 0, 1, 1, trim)   # neck and collar
    paint(im, 'body', 'front', 0, 0, 1, 12, trim); paint(im, 'body', 'front', 7, 0, 1, 12, trim); paint(im, 'body', 'front', 3, 2, 2, 10, acc, 2)   # edging, sash
    paint(im, 'body', 'front', 0, 8, 8, 2, dark, 2); paint(im, 'body', 'front', 3, 8, 2, 2, trim)                                               # belt and buckle
    paint(im, 'body', 'front', 0, 11, 8, 1, trim)
    if role == 0 or role == 3:  # chest plate
        paint(im, 'body', 'front', 0, 1, 8, 6, steel, 5, True, grad=-0.3); paint(im, 'body', 'front', 3, 1, 2, 6, acc, 0, True); paint(im, 'body', 'front', 0, 7, 8, 1, trim, 0, True)
        if role == 3: paint(im, 'body', 'front', 0, 7, 8, 5, steel_d, 5, True); paint(im, 'body', 'back', 0, 0, 8, 12, steel_d, 5, True); paint(im, 'body', 'right', 0, 0, 4, 12, steel_d, 4, True); paint(im, 'body', 'left', 0, 0, 4, 12, steel_d, 4, True)
    elif role == 1: paint(im, 'body', 'front', 0, 8, 8, 4, robe, 4, True); paint(im, 'body', 'front', 0, 11, 8, 1, trim, 0, True); paint(im, 'body', 'back', 0, 8, 8, 4, robe, 4, True)
    elif role == 2: [paint(im, 'body', 'front', i, 1 + i, 1, 2, (120, 84, 50), 3, True) for i in range(7)]
    else: paint(im, 'body', 'front', 2, 1, 4, 8, (250, 250, 255), 2, True); paint(im, 'body', 'front', 3, 3, 2, 3, acc, 0, True)
    if p in ('ur', 'sur'):  # cape
        paint(im, 'body', 'back', 0, 0, 8, 12, dark, 4, True); paint(im, 'body', 'back', 0, 0, 8, 1, trim, 0, True); paint(im, 'body', 'back', 0, 11, 8, 1, trim, 0, True); paint(im, 'body', 'back', 3, 4, 2, 3, acc, 0, True)
    # ---- arms (slim, 3 wide)
    for nm in ('rarm', 'larm'):
        for f in ('front', 'back', 'left', 'right'): paint(im, nm, f, 0, 0, 4 if f in ('left', 'right') else 3, 12, robe, 3)
        for f in ('top', 'bottom'): paint(im, nm, f, 0, 0, 3, 4, dark)
        for f in ('front', 'back', 'left', 'right'): paint(im, nm, f, 0, 8, 4 if f in ('left', 'right') else 3, 4, SKIN, 2)       # hands
        for f in ('front', 'back', 'left', 'right'): paint(im, nm, f, 0, 5, 4 if f in ('left', 'right') else 3, 3, steel if role in (0, 3) else trim, 4)  # bracer
        paint(im, nm, 'front', 0, 0, 3, 2, trim, 0, True)
        if role in (0, 3): [paint(im, nm, f, 0, 0, 4 if f in ('left', 'right') else 3, 3, steel, 5, True) for f in ('front', 'back', 'left', 'right')]  # pauldron
    # ---- legs
    for nm in ('rleg', 'lleg'):
        for f in ('front', 'back', 'left', 'right'): paint(im, nm, f, 0, 0, 4, 12, dark, 3, grad=-0.2)
        for f in ('front', 'back', 'left', 'right'): paint(im, nm, f, 0, 8, 4, 4, sh(dark, 0.6), 3)
        for f in ('front', 'back', 'left', 'right'): paint(im, nm, f, 0, 7, 4, 1, acc)
        for f in ('top', 'bottom'): paint(im, nm, f, 0, 0, 4, 4, dark)
        if role == 3: [paint(im, nm, f, 0, 0, 4, 7, steel_d, 4, True) for f in ('front', 'back', 'left', 'right')]
    im.save(BASE + '/entity/gacha/%s_%d.png' % (p, role))
for p in RAR:
    for r in range(5): skin(p, r)
# icon: a gold gacha capsule with a violet swirl
ic = Image.new('RGBA', (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(ic)
d.ellipse((4, 4, 27, 27), fill=(40, 20, 80, 255), outline=(240, 200, 90, 255), width=2)
d.pieslice((7, 7, 24, 24), 180, 360, fill=(200, 90, 255, 255)); d.pieslice((7, 7, 24, 24), 0, 180, fill=(250, 245, 255, 255)); d.line((7, 15, 24, 15), fill=(240, 200, 90, 255), width=2)
d.ellipse((13, 12, 18, 17), fill=(240, 200, 90, 255), outline=(40, 20, 80, 255))
ic.save(BASE + '/skill/unlimited_gacha.png'); print('done')

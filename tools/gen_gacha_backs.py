"""Makes one card back per Unlimited Gacha rarity from the owner's blue/gold back (card_back.png, the SR back, kept as is).
Blue field pixels are hue-shifted to the tier colour; gold trims are kept (R, SSR, UR), pushed to white-gold (SSSR) or silver (SUR, EX).
Usage: python tools/gen_gacha_backs.py"""
import colorsys, os
from PIL import Image

D = os.path.join(os.path.dirname(__file__), '..', 'src/main/resources/assets/anime_multiverse/textures/gui/gacha')
# name: (target hue degrees for the blue field, sat mult, val mult, trim mode)
TIERS = {
    'card_back_r':    (130, 0.95, 0.95, 'keep'),
    'card_back_ssr':  (275, 1.0, 1.0, 'keep'),
    'card_back_sssr': (28, 1.0, 1.05, 'white'),
    'card_back_ur':   (352, 1.05, 0.95, 'keep'),
    'card_back_sur':  (322, 0.9, 1.0, 'silver'),
    'card_back_ex':   (0, 0.0, 1.15, 'rainbow'),
}

def build(name, spec):
    hue, sm, vm, trim = spec
    src = Image.open(os.path.join(D, 'card_back.png')).convert('RGBA')
    w, h = src.size
    px = src.load()
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            hh, ss, vv = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            deg = hh * 360
            if 170 <= deg <= 265 and ss > 0.2:                                   # the blue field and the crystal
                if trim == 'rainbow':
                    nh = (y / h) % 1.0
                    ns = 0.35 * ss
                else:
                    nh = hue / 360 + (deg - 215) / 360 * 0.4
                    ns = min(1.0, ss * sm)
                nv = min(1.0, vv * vm)
                r2, g2, b2 = colorsys.hsv_to_rgb(nh % 1.0, ns, nv)
            elif 25 <= deg <= 70 and ss > 0.25 and trim in ('white', 'silver'):  # the gold trims
                ns = ss * (0.25 if trim == 'white' else 0.08)
                r2, g2, b2 = colorsys.hsv_to_rgb(deg / 360 if trim == 'white' else 0.6, ns, min(1.0, vv * 1.05))
            else:
                continue
            px[x, y] = (int(r2 * 255), int(g2 * 255), int(b2 * 255), a)
    src.save(os.path.join(D, name + '.png'), optimize=True)

for n, s in TIERS.items():
    build(n, s)

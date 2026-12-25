"""6.51.0 card faces of the 30 new Gacha followers: the rarity's own card back (the gold frame) with a dark inner panel, a role emblem (warrior sword, mage staff, archer bow, tank shield, healer cross) glowing in the card's colour and a
name plate. PIL script, a placeholder look until real painted art exists (reported so). No rarity label and no stars are baked in: the game draws them (animated). Run: python3 tools/gacha_card_faces.py"""
import json, math, os
from PIL import Image, ImageDraw, ImageFilter, ImageFont
G = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources', 'assets', 'anime_multiverse', 'textures', 'gui', 'gacha')
BACK = {'SR': 'card_back', 'SSR': 'card_back_ssr', 'SSSR': 'card_back_sssr', 'UR': 'card_back_ur', 'SUR': 'card_back_sur'}
COL = {'SR': (90, 170, 255), 'SSR': (190, 110, 255), 'SSSR': (255, 160, 60), 'UR': (255, 70, 70), 'SUR': (255, 110, 200)}
CARDS = json.load(open(os.path.join(os.path.dirname(__file__), 'gacha_cards_new.json')))
W, H = 640, 896
def font(sz):
    for p in ('/usr/share/fonts/truetype/dejavu/DejaVuSerif-Bold.ttf',):
        if os.path.exists(p): return ImageFont.truetype(p, sz)
    return ImageFont.load_default(sz)
def emblem(d, role, cx, cy, s, c):
    w = max(6, s // 14)
    if role == 0:   # sword
        d.polygon([(cx, cy - s), (cx + w * 2, cy - s * .2), (cx - w * 2, cy - s * .2)], fill=c)
        d.rectangle([cx - w, cy - s * .2, cx + w, cy + s * .55], fill=c)
        d.rectangle([cx - s * .32, cy + s * .35, cx + s * .32, cy + s * .35 + w * 1.6], fill=c); d.ellipse([cx - w * 1.6, cy + s * .55, cx + w * 1.6, cy + s * .55 + w * 3.2], fill=c)
    elif role == 1:  # staff with orb
        d.line([cx - s * .3, cy + s, cx + s * .3, cy - s * .5], fill=c, width=w * 2)
        d.ellipse([cx + s * .3 - s * .3, cy - s * .5 - s * .6, cx + s * .3 + s * .3, cy - s * .5], outline=c, width=w * 2); d.ellipse([cx + s * .3 - s * .12, cy - s * .5 - s * .36, cx + s * .3 + s * .12, cy - s * .5 - s * .12], fill=c)
    elif role == 2:  # bow and arrow
        d.arc([cx - s * .7, cy - s, cx + s * .7, cy + s], 100, 260, fill=c, width=w * 2); d.line([cx - s * .12, cy - s * .98, cx - s * .12, cy + s * .98], fill=c, width=max(2, w // 2))
        d.line([cx - s * .5, cy, cx + s * .95, cy], fill=c, width=w); d.polygon([(cx + s * 1.05, cy), (cx + s * .8, cy - w * 1.6), (cx + s * .8, cy + w * 1.6)], fill=c)
    elif role == 3:  # shield
        pts = [(cx - s * .7, cy - s * .8), (cx + s * .7, cy - s * .8), (cx + s * .7, cy), (cx, cy + s), (cx - s * .7, cy)]
        d.polygon(pts, outline=c, fill=None, width=w * 2); d.polygon([(cx - s * .4, cy - s * .5), (cx + s * .4, cy - s * .5), (cx + s * .4, cy - s * .05), (cx, cy + s * .55), (cx - s * .4, cy - s * .05)], fill=c)
    else:  # healer cross
        d.rectangle([cx - w * 1.7, cy - s * .8, cx + w * 1.7, cy + s * .8], fill=c); d.rectangle([cx - s * .8, cy - w * 1.7, cx + s * .8, cy + w * 1.7], fill=c)
        d.ellipse([cx - s * .98, cy - s * .98, cx + s * .98, cy + s * .98], outline=c, width=w)
def make(cid, name, rar, role):
    im = Image.open(os.path.join(G, BACK[rar] + '.png')).convert('RGBA')
    face = im.crop((0, 0, W, H)); col = COL[rar]
    ov = Image.new('RGBA', (W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(ov)
    d.rounded_rectangle([60, 60, W - 60, H - 60], 26, fill=(8, 8, 18, 215))
    cx, cy = W // 2, 400
    glow = Image.new('RGBA', (W, H), (0, 0, 0, 0)); gd = ImageDraw.Draw(glow)
    for r in range(260, 0, -8): a = int(150 * (1 - r / 260) ** 2); gd.ellipse([cx - r, cy - r, cx + r, cy + r], fill=col + (a,))
    ov.alpha_composite(glow)
    e = Image.new('RGBA', (W, H), (0, 0, 0, 0)); emblem(ImageDraw.Draw(e), role, cx, cy, 190, tuple(min(255, c + 60) for c in col) + (255,))
    ov.alpha_composite(e.filter(ImageFilter.GaussianBlur(14))); ov.alpha_composite(e)
    d = ImageDraw.Draw(ov); d.rounded_rectangle([90, 740, W - 90, 830], 18, fill=(6, 6, 12, 235), outline=col + (255,), width=4)
    sz = 46
    f = font(sz)
    while d.textlength(name, font=f) > 440 and sz > 20: sz -= 2; f = font(sz)
    tw = d.textlength(name, font=f); d.text(((W - tw) / 2, 760), name, font=f, fill=(255, 255, 255, 255))
    face.alpha_composite(ov)
    out = Image.new('RGBA', (1024, 1024), (0, 0, 0, 0)); out.paste(face, (0, 0))
    out = out.quantize(colors=256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.NONE)   # own placeholder art: a 256-colour palette keeps each face near 250 KB (rule 16, size cap)
    out.save(os.path.join(G, cid + '.png'), optimize=True)
for cid, name, rar, role in CARDS: make(cid, name, rar, role)
print(len(CARDS), 'faces')

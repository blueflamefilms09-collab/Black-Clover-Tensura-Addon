"""6.11.2: follower characters with extra 3D cubes (hat, cape, pauldrons, pouches) on top of the player cubes, as Blockbench projects. The skin and the extra cubes share one 128x128 sheet (skin in the top-left 64x64,
extra cubes box-UV-packed in the rest). Written as .bbmodel by this script (rule 15 fallback); judged by opening it in Blockbench (gacha_shot.js). Run: python3 tools/blockbench/gacha_characters.py tidecaller"""
import base64, io, json, os, random, sys, uuid
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
rnd = random.Random(5)
SK = os.path.join(HERE, '..', '..', 'src', 'main', 'resources', 'assets', 'anime_multiverse', 'textures', 'entity', 'gacha')
PLAYER = [('head', (-4, 24, -4), (4, 32, 4), (0, 0), 0), ('body', (-4, 12, -2), (4, 24, 2), (16, 16), 0), ('jacket', (-4, 12, -2), (4, 24, 2), (16, 32), 0.25),
          ('right_arm', (-8, 12, -2), (-4, 24, 2), (40, 16), 0), ('right_sleeve', (-8, 12, -2), (-4, 24, 2), (40, 32), 0.25), ('left_arm', (4, 12, -2), (8, 24, 2), (32, 48), 0), ('left_sleeve', (4, 12, -2), (8, 24, 2), (48, 48), 0.25),
          ('right_leg', (-4, 0, -2), (0, 12, 2), (0, 16), 0), ('right_pants', (-4, 0, -2), (0, 12, 2), (0, 32), 0.25), ('left_leg', (0, 0, -2), (4, 12, 2), (16, 48), 0), ('left_pants', (0, 0, -2), (4, 12, 2), (0, 48), 0.25)]

def tone(c, k): return tuple(max(0, min(255, int(v * k))) for v in c[:3])

def paint_cube(im, u, v, w, h, d, base, pattern=None, trim=None, hang=0):
    """Paint a box-UV cube at (u, v): noise, a darker rim, lighter top, optional pattern(face, x, y) -> colour or None, optional trim colour on the bottom row, `hang` ragged bottom rows made transparent."""
    faces = {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}
    for f, (x0, y0, fw, fh) in faces.items():
        for j in range(fh):
            for i in range(fw):
                c = base; k = 1.0 + rnd.uniform(-0.07, 0.07)
                if f == 'top': k *= 1.18
                elif f == 'bottom': k *= 0.6
                elif f in ('right', 'left'): k *= 0.82
                if f in ('front', 'back', 'left', 'right') and j > 0 and (i == 0 or i == fw - 1): k *= 0.9
                if j == fh - 1 and f not in ('top', 'bottom'): k *= 0.88
                if pattern:
                    pc = pattern(f, i, j, fw, fh)
                    if pc: c = pc
                if trim and j == fh - 1 and f not in ('top', 'bottom'): c = trim
                a = 255
                if hang and f in ('front', 'back', 'left', 'right') and j >= fh - hang and rnd.random() < 0.55 * (j - (fh - hang) + 1) / hang: a = 0
                im.putpixel((x0 + i, y0 + j), tone(c, k) + (a,))

class Sheet:
    """128x128: skin top-left; extra cubes shelf-packed into the free area."""
    def __init__(self, skin):
        self.im = Image.new('RGBA', (128, 128), (0, 0, 0, 0)); self.im.paste(skin, (0, 0)); self.x, self.y, self.row = 64, 0, 0
    def alloc(self, w, h, d):
        sw, sh = 2 * (w + d), d + h
        if self.x + sw > 128: self.x, self.y, self.row = 64 if self.y < 64 else 0, self.y + self.row, 0
        if self.y < 64 and self.x < 64: self.x = 64
        u, v = self.x, self.y; self.x += sw; self.row = max(self.row, sh); return u, v

def element(n, f, t, uv, inf=0, rot=None, origin=None):
    e = {'name': n, 'box_uv': True, 'rescale': False, 'locked': False, 'from': list(f), 'to': list(t), 'autouv': 0, 'color': 0, 'origin': list(origin or (0, 0, 0)), 'uv_offset': list(uv), 'inflate': inf,
         'type': 'cube', 'uuid': str(uuid.uuid4()), 'faces': {k: {'uv': [0, 0, 0, 0], 'texture': 0} for k in ('north', 'east', 'south', 'west', 'up', 'down')}}
    if rot: e['rotation'] = list(rot)
    return e

def build(name, skin_im, extras):
    """extras: list of (name, from, to, base colour, pattern, trim, hang, inflate, rotation, origin)"""
    sh = Sheet(skin_im); els = [element(*p) for p in PLAYER]
    for n, f, t, col, pat, trim, hang, inf, rot, org in extras:
        w, h, d = (int(round(t[i] - f[i])) for i in (0, 1, 2))
        u, v = sh.alloc(w, h, d); paint_cube(sh.im, u, v, w, h, d, col, pat, trim, hang)
        els.append(element(n, f, t, (u, v), inf, rot, org))
    buf = io.BytesIO(); sh.im.save(buf, 'PNG')
    return {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': name, 'resolution': {'width': 128, 'height': 128}, 'elements': els, 'outliner': [e['uuid'] for e in els],
            'textures': [{'path': '', 'name': name + '.png', 'id': '0', 'width': 128, 'height': 128, 'uv_width': 128, 'uv_height': 128, 'render_mode': 'default', 'visible': True, 'internal': True, 'saved': False,
                          'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}]}, sh.im

# ------------------------------------------------------------------ Tidecaller Adept (SR, water mage)
def tidecaller():
    import gacha_art as A
    pal = ((36, 118, 150), (22, 74, 104), (170, 230, 240), (170, 224, 240), (80, 230, 255))     # robe teal, dark, trim foam, hair pale aqua, eyes cyan
    skin = A.skin('sr', 1, out='tidecaller', pal=pal, hood=False, acc=(255, 214, 120))
    NAVY, NAVY_D, FOAM, GOLD, LEATHER = (30, 56, 112), (18, 30, 64), (170, 230, 240), (236, 196, 90), (110, 76, 48)
    def band(f, i, j, fw, fh): return GOLD if (f in ('front', 'right', 'left', 'back') and i in (fw // 2, fw // 2 - 1) and j == 0) else None
    def wave(f, i, j, fw, fh): return (60, 160, 190) if f in ('front', 'back') and ((i + j * 2) % 5 == 0) else None
    def scale(f, i, j, fw, fh): return (190, 235, 250) if (i + j) % 2 == 0 else (130, 196, 226)
    extras = [  # name, from, to, colour, pattern, trim, hang, inflate, rotation, origin
        ('hat_brim', (-7, 32.5, -7), (7, 33.5, 7), NAVY, None, FOAM, 0, 0, None, None),
        ('hat_band', (-4, 33.5, -4), (4, 34.5, 4), NAVY_D, band, None, 0, 0.35, None, None),
        ('hat_crown1', (-4, 34.5, -4), (4, 38.5, 4), NAVY, wave, None, 0, 0, None, None),
        ('hat_crown2', (-3, 38.5, -2), (3, 42.5, 4), NAVY, wave, None, 0, 0, None, None),
        ('hat_crown3', (-2, 42.5, 0), (2, 45.5, 4), NAVY, None, None, 0, 0, None, None),
        ('hat_tip', (-1, 45.5, 1), (1, 47.5, 6), NAVY_D, None, GOLD, 0, 0, None, None),
        ('cape', (-5, 3, 2), (5, 24, 3), (34, 104, 138), wave, FOAM, 3, 0, None, None),
        ('pauldron_r', (-9, 23, -3), (-3, 26, 3), (150, 210, 235), scale, FOAM, 0, 0, None, None),
        ('pauldron_l', (3, 23, -3), (9, 26, 3), (150, 210, 235), scale, FOAM, 0, 0, None, None),
        ('mantle', (-5, 21, -3), (5, 24, 3), (210, 240, 250), None, FOAM, 1, 0, None, None),
        ('pouch', (2, 11, -4), (5, 14, -2), LEATHER, None, GOLD, 0, 0, None, None),
        ('vial', (-5, 11, -4), (-3, 15, -2), (90, 220, 255), None, None, 0, 0, None, None)]
    return build('tidecaller', skin, extras)

CHARS = {'tidecaller': tidecaller}
if __name__ == '__main__':
    out = os.path.join(HERE, 'gacha'); os.makedirs(out, exist_ok=True)
    for n in sys.argv[1:]:
        model, sheet = CHARS[n]()
        json.dump(model, open(os.path.join(out, n + '.bbmodel'), 'w')); sheet.save(os.path.join(out, n + '_sheet.png')); print('wrote', n, len(model['elements']), 'cubes')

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
                    if pc and pc != 'CUT': c = pc
                if trim and j == fh - 1 and f not in ('top', 'bottom'): c = trim
                a = 255
                if pattern and pattern(f, i, j, fw, fh) == 'CUT': a = 0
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

def tidecaller2():
    """Sea-priest: hooded coat built the layered way (long coat shell, two sleeve shells, boot shell with cut rows, cape, big shell pauldrons, coral spikes). Original design; construction technique studied from how armour sets are layered."""
    import gacha_art as A
    pal = ((30, 120, 150), (22, 40, 82), (232, 240, 246), (170, 224, 240), (80, 230, 255))
    skin = A.skin('sr', 1, out='tidecaller', pal=pal, hood=False, acc=(255, 214, 120))
    NAVY, NAVY_D, TEAL, PEARL, CORAL, GOLD, ROPE = (22, 40, 82), (14, 26, 56), (30, 120, 150), (232, 240, 246), (240, 120, 110), (236, 196, 90), (150, 120, 80)
    CUT = 'CUT'
    def hood(f, i, j, fw, fh):
        if f == 'front':
            if 1 <= i <= fw - 2 and 2 <= j <= fh - 2: return CUT                     # face window
            if j == 1 and 1 <= i <= fw - 2: return PEARL                              # pearl brow band
        if f in ('right', 'left') and j >= 3 and i >= fw - 3: return CUT              # open cheeks
        if j == fh - 1 and f != 'top': return PEARL
        return None
    def coat(f, i, j, fw, fh):
        if f == 'front' and i in (fw // 2 - 1, fw // 2) and j >= 7: return CUT        # open front slit
        if f == 'front' and i in (fw // 2 - 2, fw // 2 + 1) and j >= 7: return PEARL   # slit trim
        if j >= fh - 3 and (i * 7 + j * 3) % 5 < 2 and j >= fh - 2: return CUT          # ragged hem
        if j == fh - 3: return PEARL
        if (i + j) % 6 == 0 and f in ('front', 'back'): return TEAL
        return None
    def coat2(f, i, j, fw, fh):
        if j == 0: return PEARL
        if f == 'front' and (i == 0 or i == fw - 1): return PEARL
        return None
    def sleeve(f, i, j, fw, fh):
        if j == fh - 1 or j == fh - 6: return PEARL
        if j > fh - 6 and j < fh - 1: return TEAL if (i + j) % 3 else None
        return None
    def cuff(f, i, j, fw, fh): return PEARL if j == fh - 1 else (TEAL if (i + j) % 4 == 0 else None)
    def boot(f, i, j, fw, fh):
        if j < fh - 5: return CUT
        if j == fh - 5: return PEARL
        if j == fh - 1: return (20, 24, 40)
        return None
    def scale(f, i, j, fw, fh): return (200, 236, 250) if (i + j) % 2 == 0 else (120, 190, 220)
    def cape(f, i, j, fw, fh):
        if j >= fh - 4 and (i * 5 + j) % 3 == 0: return CUT                           # fin-cut hem
        if f in ('front', 'back') and i % 3 == 1: return TEAL
        if j == 0: return PEARL
        return None
    def spike(f, i, j, fw, fh): return CORAL if j < fh - 1 else (255, 200, 190)
    def shell(f, i, j, fw, fh): return PEARL if (i + j) % 3 else (255, 206, 196)
    def rope(f, i, j, fw, fh): return PEARL if (i % 4 == 2 and f == 'front') else None
    E = lambda n, f, t, c, pat, trim=None, hang=0, inf=0, rot=None, org=None: (n, f, t, c, pat, trim, hang, inf, rot, org)
    extras = [
        E('hood', (-4, 24, -4), (4, 32, 4), NAVY, hood, None, 0, 0.35),
        E('hood_flap', (-3.5, 17, 3.6), (3.5, 29, 5.6), NAVY, coat2, PEARL, 0, 0, (7, 0, 0), (0, 29, 4)),
        E('hood_peak', (-2.5, 32.5, 0), (2.5, 37.5, 5), NAVY_D, None, PEARL, 0, 0, (-24, 0, 0), (0, 33, 1)),
        E('spike_c', (-0.5, 33, -2), (0.5, 38, -1), CORAL, spike, None, 0, 0, (-14, 0, 0), (0, 33, -2)),
        E('spike_l', (3, 31.5, -1), (4, 36.5, 0), CORAL, spike, None, 0, 0, (0, 0, -28), (3.5, 32, -0.5)),
        E('spike_r', (-4, 31.5, -1), (-3, 36.5, 0), CORAL, spike, None, 0, 0, (0, 0, 28), (-3.5, 32, -0.5)),
        E('coat_long', (-4, 6, -2), (4, 24, 2), NAVY, coat, None, 0, 1.0),
        E('coat_chest', (-4, 12, -2), (4, 24, 2), TEAL, coat2, None, 0, 0.75),
        E('rope_belt', (-4, 14, -2), (4, 15, 2), ROPE, rope, None, 0, 1.15),
        E('conch', (3, 11, -4), (6, 15, -2), PEARL, shell, None, 0, 0, (0, 0, 10), (4.5, 13, -3)),
        E('sleeve_r', (-8, 12, -2), (-4, 24, 2), NAVY, sleeve, None, 0, 0.9),
        E('sleeve_r2', (-8, 12, -2), (-4, 24, 2), TEAL, sleeve, None, 0, 0.5),
        E('cuff_r', (-9, 12, -3), (-3, 16, 3), NAVY_D, cuff, None, 0, 0),
        E('sleeve_l', (4, 12, -2), (8, 24, 2), NAVY, sleeve, None, 0, 0.9),
        E('sleeve_l2', (4, 12, -2), (8, 24, 2), TEAL, sleeve, None, 0, 0.5),
        E('cuff_l', (3, 12, -3), (9, 16, 3), NAVY_D, cuff, None, 0, 0),
        E('pauldron_r', (-10, 22, -3), (-4, 26, 3), (150, 210, 235), scale, PEARL, 0, 0, (0, 0, 12), (-7, 24, 0)),
        E('pauldron_l', (4, 22, -3), (10, 26, 3), (150, 210, 235), scale, PEARL, 0, 0, (0, 0, -12), (7, 24, 0)),
        E('shoulder_spike_r', (-8.5, 26, -1), (-6.5, 29.5, 1), CORAL, spike, None, 0, 0, (0, 0, 12), (-7, 26, 0)),
        E('shoulder_spike_l', (6.5, 26, -1), (8.5, 29.5, 1), CORAL, spike, None, 0, 0, (0, 0, -12), (7, 26, 0)),
        E('leg_r', (-4, 0, -2), (0, 12, 2), NAVY, None, None, 0, 0.3),
        E('boot_r', (-4, 0, -2), (0, 12, 2), NAVY_D, boot, None, 0, 0.8),
        E('leg_l', (0, 0, -2), (4, 12, 2), NAVY, None, None, 0, 0.3),
        E('boot_l', (0, 0, -2), (4, 12, 2), NAVY_D, boot, None, 0, 0.8),
        E('cape', (-5, 3, 3), (5, 24, 4), NAVY, cape, PEARL, 0, 0, (-6, 0, 0), (0, 24, 3))]
    return build('tidecaller', skin, extras)

CHARS = {'tidecaller': tidecaller, 'tidecaller2': tidecaller2}
if __name__ == '__main__':
    out = os.path.join(HERE, 'gacha'); os.makedirs(out, exist_ok=True)
    for n in sys.argv[1:]:
        model, sheet = CHARS[n]()
        json.dump(model, open(os.path.join(out, n + '.bbmodel'), 'w')); sheet.save(os.path.join(out, n + '_sheet.png')); print('wrote', n, len(model['elements']), 'cubes')

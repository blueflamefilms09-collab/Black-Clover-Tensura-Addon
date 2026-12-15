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

import math

def hsh(a, b, c=0):
    n = (a * 374761393 + b * 668265263 + c * 2147483647) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0

def mixc(a, b, t): return tuple(int(a[i] * (1 - t) + b[i] * t) for i in range(3))

def painted(c, k):
    """Painterly lighting: shadows slide toward cool violet, highlights toward warm cream, in 8 posterised steps so it reads as hand-painted pixels."""
    k = round(k * 8) / 8.0
    base = tuple(max(0, min(255, int(v * k))) for v in c[:3])
    if k < 1.0: return mixc(base, (24, 22, 70), min(0.6, (1.0 - k) * 1.1))
    return mixc(base, (255, 240, 205), min(0.5, (k - 1.0) * 1.2))

def paint_cube(im, u, v, w, h, d, base, pattern=None, trim=None, hang=0, seed=0):
    """Paint a box-UV cube: face lighting, cloth folds, top-to-bottom gradient, darkened rims, a lit top-left edge, posterised painterly colour, then pattern(face, i, j, fw, fh) -> colour | 'CUT' | None on top."""
    faces = {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}
    light = {'top': 1.22, 'front': 1.0, 'left': 0.84, 'right': 0.86, 'back': 0.9, 'bottom': 0.55}
    for f, (x0, y0, fw, fh) in faces.items():
        for j in range(fh):
            for i in range(fw):
                c = base
                k = light[f] * (1.1 - 0.28 * j / max(1, fh - 1))                         # gradient, darker toward the bottom
                k *= 1.0 + 0.07 * math.sin(i * 1.7 + seed) + (hsh(i, j, seed + 11) - 0.5) * 0.09   # cloth folds and grain
                if f not in ('top', 'bottom'):
                    if i == 0 or i == fw - 1: k *= 0.82                                  # rim shadow
                    if j == fh - 1: k *= 0.8
                    if i == 1 and j > 0 and j < fh - 1: k *= 1.07                         # lit edge
                    if j == 0: k *= 1.1
                pc = pattern(f, i, j, fw, fh) if pattern else None
                a = 255
                if pc == 'CUT': a = 0
                elif pc: c = pc
                if trim and j == fh - 1 and f not in ('top', 'bottom') and pc != 'CUT': c = trim
                if hang and f in ('front', 'back', 'left', 'right') and j >= fh - hang and hsh(i, j, seed + 5) < 0.6 * (j - (fh - hang) + 1) / hang: a = 0
                im.putpixel((x0 + i, y0 + j), painted(c, k) + (a,))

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
    """Sea-priest: hooded coat built the layered way (long coat shell, two sleeve shells, boot shell with cut rows, cape, big shell pauldrons, coral). Original design; construction technique studied from how armour sets are layered."""
    import gacha_art as A
    pal = ((30, 120, 150), (22, 40, 82), (232, 240, 246), (170, 224, 240), (80, 230, 255))
    skin = A.skin('sr', 1, out='tidecaller', pal=pal, hood=False, acc=(255, 214, 120))
    NAVY, NAVY_D, TEAL, TEAL_L, PEARL, CORAL, GOLD, ROPE = (24, 44, 92), (14, 26, 58), (30, 128, 156), (90, 205, 224), (236, 242, 248), (236, 112, 100), (240, 198, 92), (160, 126, 84)
    CUT = 'CUT'
    def wave(i, j, period, amp, y0): return j == y0 + int(round(math.sin(i * 6.283 / period) * amp))
    def bead(i, j, y): return j == y and i % 3 != 2
    def hood(f, i, j, fw, fh):
        if f == 'front':
            if 1 <= i <= fw - 2 and 3 <= j <= fh - 2: return CUT
            if j == 2 and 1 <= i <= fw - 2: return GOLD if i % 2 == 0 else PEARL        # embroidered brow line
            if j == 1: return TEAL if i % 2 else NAVY_D
            if (i in (1, fw - 2)) and 3 <= j <= fh - 2: return TEAL_L                    # lining along the window
        if f in ('right', 'left'):
            if j >= 3 and i >= fw - 3: return CUT
            if j == 2: return GOLD if i % 2 == 0 else PEARL
            if i == fw - 3 and j >= 3: return TEAL_L
        if f == 'top' and (i == fw // 2 or i == fw // 2 - 1): return TEAL                # seam ridge
        if j == fh - 1 and f != 'top': return PEARL if bead(i, j, fh - 1) else NAVY_D
        return None
    def hood_flap(f, i, j, fw, fh):
        if j > fh - 4 and hsh(i, j, 3) < 0.5: return CUT
        if wave(i, j, 4, 1, fh - 5): return TEAL_L
        if i == fw // 2: return NAVY_D
        return None
    def coat(f, i, j, fw, fh):
        if f == 'front':
            if i in (fw // 2 - 1, fw // 2) and j >= 6: return CUT                         # open slit
            if i in (fw // 2 - 2, fw // 2 + 1) and j >= 5: return GOLD if j % 2 else PEARL   # slit trim
        if j >= fh - 3:
            if hsh(i, j, 9) < 0.35 + 0.2 * (j - (fh - 3)): return CUT                    # frayed hem
        if j == fh - 4: return PEARL if bead(i, j, fh - 4) else TEAL
        if wave(i, j, 4, 1, fh - 7) and f != 'top': return TEAL_L                         # embroidered wave band
        if wave(i, j, 4, 1, fh - 9) and f != 'top': return mixc(TEAL, NAVY, 0.4)
        if f in ('front', 'back') and hsh(i, j, 21) < 0.05 and j < fh - 10: return PEARL  # sparse pearl bubbles
        if f == 'back' and i == fw // 2: return NAVY_D                                   # back seam
        return None
    def chest(f, i, j, fw, fh):
        if j == 0: return PEARL if i % 2 else GOLD
        if f in ('front', 'back'):
            if (i + j) % 4 == 0 or (i - j) % 4 == 0: return mixc(TEAL, NAVY, 0.3)       # diamond lattice
            if (i % 4 == 2 and j % 4 == 2): return GOLD                                     # studs at the crossings
        if f == 'front' and i in (0, fw - 1): return PEARL
        return None
    def sleeve(f, i, j, fw, fh):
        if j >= fh - 2: return PEARL if bead(i, j, fh - 1) else TEAL
        if j == fh - 7: return GOLD
        if j == fh - 6: return PEARL
        if j > fh - 6 and i % 2 == 0: return mixc(TEAL, NAVY, 0.3)                         # ribbing
        if j < 3 and i % 3 == 0: return TEAL                                                # shoulder seams
        return None
    def sleeve2(f, i, j, fw, fh):
        if j > 2 and j < fh - 8 and (i + j // 2) % 4 == 0: return TEAL_L
        if j == fh - 1: return PEARL
        return None
    def cuff(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return None
        if j == fh - 1: return CUT if (i % 2 == 1 and hsh(i, j, 4) < 0.6) else PEARL             # fin-cut lower edge
        if j == 0: return GOLD
        row = j / max(1, fh - 1)
        return mixc(NAVY_D, TEAL_L, row * 0.8) if (i % 2 == j % 2) else mixc(NAVY, TEAL, row * 0.7)  # fin gradient
    def boot(f, i, j, fw, fh):
        if j < fh - 5: return CUT
        if j == fh - 5: return GOLD
        if j == fh - 4: return PEARL if bead(i, j, fh - 4) else NAVY_D
        if j == fh - 1: return (16, 18, 30)
        if f == 'front' and j == fh - 2 and 1 <= i <= fw - 2: return mixc(NAVY, PEARL, 0.35)   # toe cap
        return None
    def leg(f, i, j, fw, fh):
        if j == 6 and f in ('front', 'back'): return mixc(NAVY, TEAL, 0.5)                    # knee seam
        if f == 'front' and 5 <= j <= 7 and i in (1, 2): return mixc(NAVY, TEAL, 0.25)          # knee patch
        return None
    def scale(f, i, j, fw, fh):
        if f == 'bottom': return None
        row = j // 2
        off = 1 if row % 2 else 0
        ci = (i + off) % 3; rj = j % 2
        if f == 'top': return PEARL if (i in (0, fw - 1) or j in (0, fh - 1)) else mixc(TEAL_L, PEARL, 0.3)
        edge = (ci == 2) or (rj == 1)
        col = mixc(TEAL_L, PEARL, 0.5) if not edge else mixc(TEAL, NAVY, 0.45)
        if ci == 0 and rj == 0: col = PEARL                                                      # highlight pixel
        if j == 0: col = PEARL
        if f in ('front', 'back') and (i, j) in ((1, 1), (fw - 2, 1)): col = GOLD                  # rivets
        return col
    def cape(f, i, j, fw, fh):
        if f == 'front':                                                                          # inner lining
            return mixc(TEAL, PEARL, 0.35)
        if j >= fh - 5 and (i * 3 + j) % 4 < 2 + (j - (fh - 5)) // 2: return CUT                # fin-cut hem
        if j == 0: return GOLD if i % 2 else PEARL
        if wave(i, j, 5, 1, fh - 7): return TEAL_L
        if wave(i, j, 5, 1, fh - 10): return TEAL
        if i % 3 == 1 and j > 2 and j < fh - 12: return mixc(NAVY, TEAL, 0.25)                    # folds
        return mixc(NAVY, TEAL, max(0.0, (j - fh * 0.55) / fh * 1.2))
    def coral(f, i, j, fw, fh):
        if f == 'top': return (255, 214, 200)
        if j % 3 == 2: return mixc(CORAL, NAVY, 0.3)                                              # growth rings
        return mixc(CORAL, (255, 214, 200), j / max(1, fh))
    def shell(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return PEARL
        r = (i + j * 1.0) % 4
        return (255, 214, 196) if r < 1.5 else (238, 196, 206) if r < 3 else PEARL            # spiral bands
    def rope(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return ROPE
        if (i + j) % 3 == 0: return mixc(ROPE, (60, 44, 28), 0.5)                                  # diagonal twist
        if f == 'front' and i in (2, 5): return PEARL                                            # shell beads
        return mixc(ROPE, (220, 196, 150), 0.3)
    E = lambda n, f, t, c, pat, trim=None, hang=0, inf=0, rot=None, org=None: (n, f, t, c, pat, trim, hang, inf, rot, org)
    extras = [
        E('hood', (-4, 24, -4), (4, 32, 4), NAVY, hood, None, 0, 0.35),
        E('hood_flap', (-3.5, 17, 3.6), (3.5, 29, 5.6), NAVY, hood_flap, None, 0, 0, (7, 0, 0), (0, 29, 4)),
        E('hood_peak', (-2.5, 32.5, 0), (2.5, 37.5, 5), NAVY_D, lambda f, i, j, a, b: PEARL if j == b - 1 else (GOLD if (j == 1 and i % 2 == 0) else None), None, 0, 0, (-24, 0, 0), (0, 33, 1)),
        E('coral_c', (-0.5, 33, -2), (0.5, 38, -1), CORAL, coral, None, 0, 0, (-14, 0, 0), (0, 33, -2)),
        E('coral_c2', (-0.5, 35, -3.5), (0.5, 37, -2.5), CORAL, coral, None, 0, 0, (-52, 0, 0), (0, 36, -2)),
        E('coral_l', (3, 31.5, -1), (4, 36.5, 0), CORAL, coral, None, 0, 0, (0, 0, -28), (3.5, 32, -0.5)),
        E('coral_l2', (4.4, 34, -1), (5.4, 36, 0), CORAL, coral, None, 0, 0, (0, 0, -60), (4.2, 34, -0.5)),
        E('coral_r', (-4, 31.5, -1), (-3, 36.5, 0), CORAL, coral, None, 0, 0, (0, 0, 28), (-3.5, 32, -0.5)),
        E('coral_r2', (-5.4, 34, -1), (-4.4, 36, 0), CORAL, coral, None, 0, 0, (0, 0, 60), (-4.2, 34, -0.5)),
        E('coat_long', (-4, 6, -2), (4, 24, 2), NAVY, coat, None, 0, 1.0),
        E('coat_chest', (-4, 12, -2), (4, 24, 2), TEAL, chest, None, 0, 0.75),
        E('rope_belt', (-4, 14, -2), (4, 15, 2), ROPE, rope, None, 0, 1.15),
        E('conch', (3, 11, -4), (6, 15, -2), PEARL, shell, None, 0, 0, (0, 0, 10), (4.5, 13, -3)),
        E('sleeve_r', (-8, 12, -2), (-4, 24, 2), NAVY, sleeve, None, 0, 0.9),
        E('sleeve_r2', (-8, 12, -2), (-4, 24, 2), TEAL, sleeve2, None, 0, 0.5),
        E('cuff_r', (-9, 12, -3), (-3, 16, 3), NAVY_D, cuff, None, 0, 0),
        E('sleeve_l', (4, 12, -2), (8, 24, 2), NAVY, sleeve, None, 0, 0.9),
        E('sleeve_l2', (4, 12, -2), (8, 24, 2), TEAL, sleeve2, None, 0, 0.5),
        E('cuff_l', (3, 12, -3), (9, 16, 3), NAVY_D, cuff, None, 0, 0),
        E('pauldron_r', (-10, 22, -3), (-4, 26, 3), TEAL_L, scale, None, 0, 0, (0, 0, 12), (-7, 24, 0)),
        E('pauldron_l', (4, 22, -3), (10, 26, 3), TEAL_L, scale, None, 0, 0, (0, 0, -12), (7, 24, 0)),
        E('shoulder_coral_r', (-8.5, 26, -1), (-6.5, 29.5, 1), CORAL, coral, None, 0, 0, (0, 0, 12), (-7, 26, 0)),
        E('shoulder_coral_l', (6.5, 26, -1), (8.5, 29.5, 1), CORAL, coral, None, 0, 0, (0, 0, -12), (7, 26, 0)),
        E('leg_r', (-4, 0, -2), (0, 12, 2), NAVY, leg, None, 0, 0.3),
        E('boot_r', (-4, 0, -2), (0, 12, 2), NAVY_D, boot, None, 0, 0.8),
        E('leg_l', (0, 0, -2), (4, 12, 2), NAVY, leg, None, 0, 0.3),
        E('boot_l', (0, 0, -2), (4, 12, 2), NAVY_D, boot, None, 0, 0.8),
        E('cape', (-5, 3, 3), (5, 24, 4), NAVY, cape, None, 0, 0, (-6, 0, 0), (0, 24, 3))]
    return build('tidecaller', skin, extras)

CHARS = {'tidecaller': tidecaller, 'tidecaller2': tidecaller2}
if __name__ == '__main__':
    out = os.path.join(HERE, 'gacha'); os.makedirs(out, exist_ok=True)
    for n in sys.argv[1:]:
        model, sheet = CHARS[n]()
        json.dump(model, open(os.path.join(out, n + '.bbmodel'), 'w')); sheet.save(os.path.join(out, n + '_sheet.png')); print('wrote', n, len(model['elements']), 'cubes')

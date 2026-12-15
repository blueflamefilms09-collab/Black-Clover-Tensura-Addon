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
    """Armour-set painting rules (learned from real Blockbench renders of layered armour sets): flat panels, 3 discrete value steps per face, a 1px dark rim, no grain; detail comes from a few bold pattern features and ragged transparent hems."""
    faces = {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}
    step = {'top': 1.2, 'front': 1.0, 'back': 0.9, 'left': 0.8, 'right': 0.8, 'bottom': 0.55}
    for f, (x0, y0, fw, fh) in faces.items():
        for j in range(fh):
            for i in range(fw):
                c = base
                k = step[f]
                pc = pattern(f, i, j, fw, fh) if pattern else None
                a = 255
                if pc == 'CUT': a = 0
                elif pc: c = pc
                if a and pc is None and f not in ('top', 'bottom'):
                    if j == fh - 1 or i == fw - 1: k *= 0.82          # shadow edge (bottom/right)
                    elif i == 0 or j == 0: k *= 1.12                 # lit edge (top/left)
                if trim and j == fh - 1 and f not in ('top', 'bottom') and pc != 'CUT': c = trim
                if hang and f in ('front', 'back', 'left', 'right') and j >= fh - hang and hsh(i, j, seed + 5) < 0.6 * (j - (fh - hang) + 1) / hang: a = 0
                col = tuple(max(0, min(255, int(x * k))) for x in c[:3])
                im.putpixel((x0 + i, y0 + j), col + (a,))

HAND = {}      # cube name -> {face: [row strings]}   hand-drawn pixels, set by gacha_hand_*.py
LEGEND = {}    # letter -> colour; '.' = transparent, ' ' = keep what the base painter made

def hand_overlay(im, u, v, w, h, d, name):
    faces = {'top': (u + d, v), 'bottom': (u + d + w, v), 'right': (u, v + d), 'front': (u + d, v + d), 'left': (u + d + w, v + d), 'back': (u + 2 * d + w, v + d)}
    for f, rows in HAND.get(name, {}).items():
        x0, y0 = faces[f]
        for j, row in enumerate(rows):
            for i, ch in enumerate(row):
                if ch == ' ': continue
                if ch == '.': im.putpixel((x0 + i, y0 + j), (0, 0, 0, 0)); continue
                col = LEGEND[ch]
                if name[:1] == 't' and name[1:2].isdigit() and ch in 'Nm':      # cloth: ONE shading rule (light from the left, soft pleats), never scattered tones
                    col = LEGEND['N']; col = tuple(max(0, min(255, int(c * [1.05, 1.0, 0.93][i % 3] * (1.06 - 0.12 * i / max(1, len(row) - 1))))) for c in col)
                if name[:1] == 't' and name[1:2].isdigit():      # one consistent light: face factor x soft top-to-bottom darkening
                    k = {'top': 1.16, 'front': 1.0, 'back': 0.9, 'left': 0.84, 'right': 0.84, 'bottom': 0.55}[f] * (1.07 - 0.2 * j / max(1, len(rows) - 1))
                    col = tuple(max(0, min(255, int(c * k))) for c in col)
                im.putpixel((x0 + i, y0 + j), col + (255,))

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
        hand_overlay(sh.im, u, v, w, h, d, n)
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
    """Sea-priest (original design). Layered the way real armour sets are: hood shell, long coat shell, chest shell, sleeve shells, shell pauldrons, boot shell, cape. Flat 3-step palette, bold features."""
    import gacha_art as A
    pal = ((30, 120, 150), (22, 40, 82), (232, 240, 246), (170, 224, 240), (80, 230, 255))
    skin = A.skin('sr', 1, out='tidecaller', pal=pal, hood=False, acc=(255, 214, 120))
    NAVY, NAVY_D, TEAL, TEAL_L, PEARL, CORAL, GOLD, ROPE = (30, 52, 108), (16, 28, 64), (36, 140, 168), (110, 214, 228), (238, 244, 250), (238, 116, 100), (244, 200, 90), (168, 132, 88)
    CUT = 'CUT'
    def hood(f, i, j, fw, fh):
        if f == 'front':
            if 1 <= i <= fw - 2 and 3 <= j <= fh - 3: return CUT          # face window
            if j == 2 and 1 <= i <= fw - 2: return GOLD                     # brow trim
            if i in (0, fw - 1): return TEAL_L                              # lit edge strip
        if f in ('right', 'left'):
            if j >= 3 and i >= fw - 3: return CUT
            if j == 2: return GOLD
        if j == fh - 1 and f != 'top': return TEAL
        return None
    def flap(f, i, j, fw, fh):
        if j >= fh - 3 and (i + j) % 3 == 0: return CUT
        if j == fh - 4: return TEAL
        return None
    def peak(f, i, j, fw, fh):
        return PEARL if j >= fh - 1 else (GOLD if j == 1 else None)
    def coat(f, i, j, fw, fh):
        if f == 'front':
            if i in (fw // 2 - 1, fw // 2) and j >= 7: return CUT           # open slit
            if i in (fw // 2 - 2, fw // 2 + 1) and j >= 6: return TEAL      # slit trim, a clean 1px line
        if j >= fh - 2 and (i + j) % 2 == 0: return CUT                      # scalloped ragged hem
        if j == fh - 3: return PEARL
        if j == fh - 4 or j == fh - 5: return TEAL                           # hem band
        if f == 'back' and i in (fw // 2 - 1, fw // 2) and j < fh - 6: return NAVY_D   # back seam
        return None
    def chest(f, i, j, fw, fh):
        if j == 0: return GOLD
        if f == 'front':
            if i in (fw // 2 - 1, fw // 2) and 1 <= j <= 3: return GOLD
            if i in (0, fw - 1): return PEARL
        return None
    def sleeve(f, i, j, fw, fh):
        if j >= fh - 2: return TEAL
        if j == fh - 3: return GOLD
        return None
    def sleeve2(f, i, j, fw, fh):
        return TEAL if j < 3 else CUT
    def cuff(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return TEAL_L
        if j == fh - 1: return CUT if i % 2 else TEAL_L
        if j == 0: return GOLD
        return TEAL_L if j < 2 else TEAL
    def boot(f, i, j, fw, fh):
        if j < fh - 5: return CUT
        if j == fh - 5: return GOLD
        if j == fh - 4: return TEAL
        if j == fh - 1: return NAVY_D
        return None
    def leg(f, i, j, fw, fh):
        return None
    def scale(f, i, j, fw, fh):
        if f == 'bottom': return None
        if f == 'top': return TEAL_L
        if j == 0: return PEARL
        return TEAL_L if (j // 2) % 2 == 0 else TEAL
    def cape(f, i, j, fw, fh):
        if f == 'front': return mixc(TEAL, NAVY, 0.4)
        if j >= fh - 4 and (i + j) % 3 == 0: return CUT                    # ragged hem
        if j == 0: return GOLD
        if j == fh - 5 or j == fh - 6: return TEAL
        return None
    def coral(f, i, j, fw, fh):
        if i == 0 or i == fw - 1 or j == fh - 1: return PEARL
        return TEAL_L if j > fh // 2 else TEAL
    def shell(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return PEARL
        return (255, 218, 200) if (i + j) % 3 == 0 else PEARL
    def rope(f, i, j, fw, fh):
        if f == 'front' and i in (3, 4): return GOLD
        return ROPE
    E = lambda n, f, t, c, pat, trim=None, hang=0, inf=0, rot=None, org=None: (n, f, t, c, pat, trim, hang, inf, rot, org)
    extras = [
        E('hood', (-4, 24, -4), (4, 32, 4), NAVY, hood, None, 0, 0.35),
        E('hood_flap', (-3.5, 17, 3.6), (3.5, 29, 5.6), NAVY, flap, None, 0, 0, (7, 0, 0), (0, 29, 4)),
        E('fin_c', (-2, 32, -1), (2, 42, 2), TEAL, coral, None, 0, 0, (-8, 0, 0), (0, 32, 0)),
        E('fin_l', (2.5, 31.5, -1), (6.5, 40, 2), TEAL, coral, None, 0, 0, (0, 0, -30), (3, 32, 0)),
        E('fin_r', (-6.5, 31.5, -1), (-2.5, 40, 2), TEAL, coral, None, 0, 0, (0, 0, 30), (-3, 32, 0)),
        E('coat_long', (-4, 6, -2), (4, 24, 2), NAVY, coat, None, 0, 1.0),
        E('coat_chest', (-4, 12, -2), (4, 24, 2), TEAL, chest, None, 0, 0.75),
        E('rope_belt', (-4, 13, -2), (4, 15, 2), ROPE, rope, None, 0, 1.15),
        E('sleeve_r', (-8, 12, -2), (-4, 24, 2), NAVY, sleeve, None, 0, 0.9),
        E('sleeve_r2', (-8, 12, -2), (-4, 24, 2), TEAL, sleeve2, None, 0, 0.5),
        E('cuff_r', (-9, 12, -3), (-3, 16, 3), NAVY_D, cuff, None, 0, 0),
        E('sleeve_l', (4, 12, -2), (8, 24, 2), NAVY, sleeve, None, 0, 0.9),
        E('sleeve_l2', (4, 12, -2), (8, 24, 2), TEAL, sleeve2, None, 0, 0.5),
        E('cuff_l', (3, 12, -3), (9, 16, 3), NAVY_D, cuff, None, 0, 0),
        E('pauldron_r', (-10.5, 22, -3.5), (-3.5, 27, 3.5), TEAL_L, scale, None, 0, 0, (0, 0, 14), (-7, 24, 0)),
        E('pauldron_l', (3.5, 22, -3.5), (10.5, 27, 3.5), TEAL_L, scale, None, 0, 0, (0, 0, -14), (7, 24, 0)),
        E('leg_r', (-4, 0, -2), (0, 12, 2), NAVY, leg, None, 0, 0.3),
        E('boot_r', (-4, 0, -2), (0, 12, 2), NAVY_D, boot, None, 0, 0.8),
        E('leg_l', (0, 0, -2), (4, 12, 2), NAVY, leg, None, 0, 0.3),
        E('boot_l', (0, 0, -2), (4, 12, 2), NAVY_D, boot, None, 0, 0.8),
        E('cape', (-5, 3, 3), (5, 24, 4), NAVY, cape, None, 0, 0, (-6, 0, 0), (0, 24, 3))]
    return build('tidecaller', skin, extras)

def tidecaller3():
    """Sea-priest rebuilt with the stand-off plate construction studied in real armour models: crown band + rotated gems + swept fins, chest plate over cloth, hanging tabard, flared shoulder plates, hip flares, two-layer boots. Original shapes and colours."""
    import gacha_art as A
    pal = ((30, 120, 150), (22, 40, 82), (232, 240, 246), (170, 224, 240), (80, 230, 255))
    skin = A.skin('sr', 1, out='tidecaller', pal=pal, hood=False, acc=(255, 214, 120))
    NAVY, NAVYD, TEAL, TEALL, PEARL, GOLD, LEATHER = (30, 52, 108), (16, 28, 64), (36, 140, 168), (110, 214, 228), (238, 244, 250), (244, 200, 90), (104, 66, 38)
    N = None
    E = lambda n, f, t, c, inf=0, rot=None, org=None: (n, f, t, c, N, None, 0, inf, rot, org)
    extras = [
        E('crown_band', (-4.5, 29.5, -4.5), (4.5, 31.5, 4.5), GOLD, 0.25),
        E('gem_c', (-1.5, 29, -5.75), (1.5, 32, -4.75), TEALL, 0, (0, 0, 45), (0, 30.5, -5.25)),
        E('gem_l', (2.54, 29.5, -5.75), (4.54, 31.5, -4.75), TEALL, 0, (0, 0, 45), (3.54, 30.5, -5.25)),
        E('gem_r', (-4.54, 29.5, -5.75), (-2.54, 31.5, -4.75), TEALL, 0, (0, 0, 45), (-3.54, 30.5, -5.25)),
        E('fin_l1', (3.5, 29, -1), (9.5, 32, 1), TEAL, 0, (0, 0, -25), (4, 31.5, 0)),
        E('fin_l2', (8, 31, -1), (11, 38, 1), TEAL, 0, (0, 0, -25), (4, 31.5, 0)),
        E('fin_r1', (-9.5, 29, -1), (-3.5, 32, 1), TEAL, 0, (0, 0, 25), (-4, 31.5, 0)),
        E('fin_r2', (-11, 31, -1), (-8, 38, 1), TEAL, 0, (0, 0, 25), (-4, 31.5, 0)),
        E('cloth', (-4, 12, -2), (4, 24, 2), NAVY, 0.5),
        E('chest_p', (-4, 17, -2), (4, 23, 2), NAVY, 0.76),
        E('rope_belt', (-4, 13, -2), (4, 15, 2), LEATHER, 1.0),
        E('tabard', (-2.5, 5, -3), (2.5, 12, -2), TEAL, 0.25),
        E('sleeve_r', (-8, 12, -2), (-4, 24, 2), NAVY, 0.26),
        E('sleeve_l', (4, 12, -2), (8, 24, 2), NAVY, 0.26),
        E('shp_r', (-9.75, 22, -2.5), (-3.75, 25, 2.5), TEALL, 0.75, (0, 0, 10), (-3.25, 24.75, -0.5)),
        E('shb_r', (-8.5, 19, -2), (-4.5, 24, 2), TEAL, 0.75),
        E('shc_r', (-9.3, 21.5, -2.5), (-4.3, 22.5, 2.5), GOLD, 0.5),
        E('shp_l', (3.75, 22, -2.5), (9.75, 25, 2.5), TEALL, 0.75, (0, 0, -10), (3.25, 24.75, -0.5)),
        E('shb_l', (4.5, 19, -2), (8.5, 24, 2), TEAL, 0.75),
        E('shc_l', (4.3, 21.5, -2.5), (9.3, 22.5, 2.5), GOLD, 0.5),
        E('hip_r', (-4.75, 6, -2), (-1.75, 12, 2), NAVY, 0.51, (0, 0, 22.5), (-5.35, 11.3, 0)),
        E('hip_l', (1.75, 6, -2), (4.75, 12, 2), NAVY, 0.51, (0, 0, -22.5), (5.35, 11.3, 0)),
        E('boot_r1', (-4, 0, -2), (0, 4, 2), NAVYD, 0.5),
        E('boot_r2', (-4, 0, -2), (0, 6, 2), NAVYD, 0.75),
        E('boot_l1', (0, 0, -2), (4, 4, 2), NAVYD, 0.5),
        E('boot_l2', (0, 0, -2), (4, 6, 2), NAVYD, 0.75)]
    return build('tidecaller', skin, extras)

def tidecaller4():
    """Sea-priest v6: the shared hat/coat/shoulder/boot template of the studied armour models (tilted 16-wide brim, bent cone, low long coat over an inner layer, tilted shoulder caps, half-transparent boots) merged with thin ribbon fins beside the arms. Original shapes, colours and pixels."""
    import gacha_art as A
    pal = ((30, 120, 150), (22, 40, 82), (232, 240, 246), (170, 224, 240), (80, 230, 255))
    skin = A.skin('sr', 1, out='tidecaller', pal=pal, hood=False, acc=(255, 214, 120))
    NAVY, NAVYD, TEAL, PEARL, GOLD, LEATHER = (30, 52, 108), (16, 28, 64), (36, 140, 168), (238, 244, 250), (244, 200, 90), (104, 66, 38)
    E = lambda n, f, t, c, inf=0, rot=None, org=None: (n, f, t, c, None, None, 0, inf, rot, org)
    extras = [
        E('t4_brim', (-8, 29, -8), (8, 30, 8), NAVY, 0, (5, 0, 0), (0, 29.6, 0)),
        E('t4_crown', (-4.5, 29.5, -4.5), (4.5, 34.5, 4.5), NAVY, 0.25),
        E('t4_cone', (-2.5, 34.5, -2.5), (2.5, 42.5, 2.5), NAVY, 0.25, (-17.5, 0, 0), (0, 34.5, -2)),
        E('t4_inner', (-4, 12, -2), (4, 24, 2), TEAL, 0.55),
        E('t4_coat', (-4, 9, -2), (4, 24, 2), NAVY, 0.85),
        E('t4_belt', (-4, 12, -2), (4, 14, 2), LEATHER, 0.95),
        E('t4_sleeve_r', (-8, 12, -2), (-4, 24, 2), NAVY, 0.4),
        E('t4_sleeve_l', (4, 12, -2), (8, 24, 2), NAVY, 0.4),
        E('t4_shoulder_r', (-9, 22, -2), (-5, 25, 2), PEARL, 0.95, (0, 0, 12.5), (-6, 23.5, 0)),
        E('t4_shoulder_l', (5, 22, -2), (9, 25, 2), PEARL, 0.95, (0, 0, -12.5), (6, 23.5, 0)),
        E('t4_ribbon_r', (-12.6, 12, 0), (-7.6, 24, 0), TEAL, 0, (0, 27.5, 0), (-10.1, 18, 0)),
        E('t4_ribbon_l', (7.6, 12, 0), (12.6, 24, 0), TEAL, 0, (0, -27.5, 0), (10.1, 18, 0)),
        E('t4_leg_r', (-4, 0, -2), (0, 12, 2), NAVY, 0.35),
        E('t4_leg_l', (0, 0, -2), (4, 12, 2), NAVY, 0.35),
        E('t4_boot_r', (-4, 0, -2), (0, 12, 2), NAVYD, 0.8),
        E('t4_boot_l', (0, 0, -2), (4, 12, 2), NAVYD, 0.8)]
    return build('tidecaller', skin, extras)

def tidecaller5():
    """Sea-priest v7: the Aquamancer-template hat (kept) + a wide chest block, long hanging tabard, layered fin-wing shoulders and split skirt halves, the construction studied in a winged-mantle robe set. Original shapes, colours and pixels."""
    import gacha_art as A
    pal = ((30, 120, 150), (22, 40, 82), (232, 240, 246), (170, 224, 240), (80, 230, 255))
    skin = A.skin('sr', 1, out='tidecaller', pal=pal, hood=False, acc=(255, 214, 120))
    NAVY, NAVYD, TEAL, TEALL, GOLD = (30, 52, 108), (16, 28, 64), (36, 140, 168), (110, 214, 228), (244, 200, 90)
    E = lambda n, f, t, c, inf=0, rot=None, org=None: (n, f, t, c, None, None, 0, inf, rot, org)
    extras = [
        E('t4_brim', (-8, 29, -8), (8, 30, 8), NAVY, 0, (5, 0, 0), (0, 29.6, 0)),
        E('t4_crown', (-4.5, 29.5, -4.5), (4.5, 34.5, 4.5), NAVY, 0.25),
        E('t4_cone', (-2.5, 34.5, -2.5), (2.5, 42.5, 2.5), NAVY, 0.25, (-17.5, 0, 0), (0, 34.5, -2)),
        E('t5_chest', (-5, 13, -3), (5, 25, 3), NAVY, 0),
        E('t5_tabard', (-2.5, 2, -3.2), (2.5, 23, -3.2), TEAL, 0),
        E('t4_sleeve_r', (-8, 12, -2), (-4, 24, 2), NAVY, 0.4),
        E('t4_sleeve_l', (4, 12, -2), (8, 24, 2), NAVY, 0.4),
        E('t5_wing_r1', (-11.75, 20.5, -2.5), (-4.75, 25.5, 2.5), TEAL, 0.4, (0, 0, -7.5), (-4.75, 23.5, 0.5)),
        E('t5_wing_r2', (-11.75, 20, -2.5), (-4.75, 25, 2.5), TEALL, 0, (0, 0, -27.5), (-4.75, 23, 0.5)),
        E('t5_wing_l1', (4.75, 20.5, -2.5), (11.75, 25.5, 2.5), TEAL, 0.4, (0, 0, 7.5), (4.75, 23.5, 0.5)),
        E('t5_wing_l2', (4.75, 20, -2.5), (11.75, 25, 2.5), TEALL, 0, (0, 0, 27.5), (4.75, 23, 0.5)),
        E('t5_skirt_r', (-4.5, 2, -2.5), (0.5, 14, 2.5), NAVY, 0.05, (0, 0, 5), (-0.5, 14, 0.5)),
        E('t5_skirt_l', (-0.5, 2, -2.5), (4.5, 14, 2.5), NAVY, 0.05, (0, 0, -5), (0.5, 14, 0.5)),
        E('t4_boot_r', (-4, 0, -2), (0, 12, 2), NAVYD, 0.8),
        E('t4_boot_l', (0, 0, -2), (4, 12, 2), NAVYD, 0.8)]
    return build('tidecaller', skin, extras)

def tidecaller6():
    """Sea-priest v8: the Aquamancer-template hat (kept) + a wide chest block, long hanging tabard, layered fin-wing shoulders and split skirt halves, the construction studied in a winged-mantle robe set. Original shapes, colours and pixels."""
    import gacha_art as A
    pal = ((30, 120, 150), (22, 40, 82), (232, 240, 246), (46, 74, 112), (80, 230, 255))
    skin = A.skin('sr', 1, out='tidecaller', pal=pal, hood=False, acc=(255, 214, 120))
    NAVY, NAVYD, TEAL, TEALL, GOLD = (30, 52, 108), (16, 28, 64), (36, 140, 168), (110, 214, 228), (244, 200, 90)
    E = lambda n, f, t, c, inf=0, rot=None, org=None: (n, f, t, c, None, None, 0, inf, rot, org)
    extras = [
        E('t4_brim', (-8, 29, -8), (8, 30, 8), NAVY, 0, (5, 0, 0), (0, 29.6, 0)),
        E('t4_crown', (-4.5, 29.5, -4.5), (4.5, 34.5, 4.5), NAVY, 0.25),
        E('t4_cone', (-2.5, 34.5, -2.5), (2.5, 42.5, 2.5), NAVY, 0.25, (-17.5, 0, 0), (0, 34.5, -2)),
        E('t5_chest', (-5, 13, -3), (5, 25, 3), NAVY, 0),
        E('t5_tabard', (-2.5, 2, -3.2), (2.5, 23, -3.2), TEAL, 0),
        E('t4_sleeve_r', (-8, 12, -2), (-4, 24, 2), NAVY, 0.4),
        E('t4_sleeve_l', (4, 12, -2), (8, 24, 2), NAVY, 0.4),
        E('t5_wing_r1', (-12.75, 20.5, -2.5), (-4.75, 25.5, 2.5), TEAL, 0.4, (0, 0, -7.5), (-4.75, 23.5, 0.5)),
        E('t5_wing_r2', (-12.75, 20, -2.5), (-4.75, 25, 2.5), TEALL, 0, (0, 0, -27.5), (-4.75, 23, 0.5)),
        E('t5_wing_l1', (4.75, 20.5, -2.5), (12.75, 25.5, 2.5), TEAL, 0.4, (0, 0, 7.5), (4.75, 23.5, 0.5)),
        E('t5_wing_l2', (4.75, 20, -2.5), (12.75, 25, 2.5), TEALL, 0, (0, 0, 27.5), (4.75, 23, 0.5)),
        E('t6_skirt_r', (-4.5, 2, -2.5), (0.5, 14, 2.5), NAVY, 0.05, (0, 0, 8), (-0.5, 14, 0.5)),
        E('t6_skirt_l', (-0.5, 2, -2.5), (4.5, 14, 2.5), NAVY, 0.05, (0, 0, -8), (0.5, 14, 0.5)),
        E('t4_boot_r', (-4, 0, -2), (0, 12, 2), NAVYD, 0.8),
        E('t4_boot_l', (0, 0, -2), (4, 12, 2), NAVYD, 0.8)]
    return build('tidecaller', skin, extras)

def tidecaller7():
    """Sea-priest v9: robe base = winged-mantle layout redrawn in 3 materials (navy / gold / teal), coral shoulder pads, teal leggings, black boots, Aquamancer-template hat with a Poseidon trident. Own pixels."""
    import gacha_art as A
    pal = ((30, 120, 150), (22, 40, 82), (232, 240, 246), (46, 74, 112), (80, 230, 255))
    skin = A.skin('sr', 1, out='tidecaller', pal=pal, hood=False, acc=(255, 214, 120))
    NAVY, TEAL, CORAL, BLACK = (30, 52, 108), (36, 140, 168), (244, 134, 106), (30, 30, 38)
    E = lambda n, f, t, c, inf=0, rot=None, org=None: (n, f, t, c, None, None, 0, inf, rot, org)
    extras = [
        E('t4_brim', (-8, 29, -8), (8, 30, 8), NAVY, 0, (5, 0, 0), (0, 29.6, 0)),
        E('t4_crown', (-4.5, 29.5, -4.5), (4.5, 34.5, 4.5), NAVY, 0.25),
        E('t4_cone', (-2.5, 34.5, -2.5), (2.5, 42.5, 2.5), NAVY, 0.25, (-17.5, 0, 0), (0, 34.5, -2)),
        E('t7_inner', (-4, 12, -2), (4, 24, 2), NAVY, 0.51),
        E('t5_chest', (-5, 13, -3), (5, 25, 3), NAVY, 0),
        E('t5_tabard', (-2.5, 2, -3.2), (2.5, 23, -3.2), TEAL, 0),
        E('t4_sleeve_r', (-8, 12, -2), (-4, 24, 2), NAVY, 0.4),
        E('t4_sleeve_l', (4, 12, -2), (8, 24, 2), NAVY, 0.4),
        E('t5_wing_r1', (-12.75, 20.5, -2.5), (-4.75, 25.5, 2.5), CORAL, 0.4, (0, 0, -7.5), (-4.75, 23.5, 0.5)),
        E('t5_wing_r2', (-12.75, 20, -2.5), (-4.75, 25, 2.5), CORAL, 0, (0, 0, -27.5), (-4.75, 23, 0.5)),
        E('t5_wing_l1', (4.75, 20.5, -2.5), (12.75, 25.5, 2.5), CORAL, 0.4, (0, 0, 7.5), (4.75, 23.5, 0.5)),
        E('t5_wing_l2', (4.75, 20, -2.5), (12.75, 25, 2.5), CORAL, 0, (0, 0, 27.5), (4.75, 23, 0.5)),
        E('t7_leg_r', (-4, 0, -2), (0, 12, 2), TEAL, 0.25),
        E('t7_leg_l', (0, 0, -2), (4, 12, 2), TEAL, 0.25),
        E('t6_skirt_r', (-4.5, 2, -2.5), (0.5, 14, 2.5), NAVY, 0.05, (0, 0, 8), (-0.5, 14, 0.5)),
        E('t6_skirt_l', (-0.5, 2, -2.5), (4.5, 14, 2.5), NAVY, 0.05, (0, 0, -8), (0.5, 14, 0.5)),
        E('t4_boot_r', (-4, 0, -2), (0, 7, 2), BLACK, 0.6),
        E('t4_boot_l', (0, 0, -2), (4, 7, 2), BLACK, 0.6)]
    return build('tidecaller', skin, extras)

def tidecaller8():
    """Sea-priest v11: robe base = winged-mantle layout redrawn in 3 materials (navy / gold / teal), coral shoulder pads, teal leggings, black boots, Aquamancer-template hat with a Poseidon trident. Own pixels."""
    import gacha_art as A
    pal = ((30, 120, 150), (22, 40, 82), (232, 240, 246), (46, 74, 112), (80, 230, 255))
    skin = A.skin('sr', 1, out='tidecaller', pal=pal, hood=False, acc=(255, 214, 120))
    NAVY, TEAL, CORAL, BLACK = (30, 52, 108), (36, 140, 168), (244, 134, 106), (30, 30, 38)
    E = lambda n, f, t, c, inf=0, rot=None, org=None: (n, f, t, c, None, None, 0, inf, rot, org)
    extras = [
        E('t4_brim', (-8, 29, -8), (8, 30, 8), NAVY, 0, (5, 0, 0), (0, 29.6, 0)),
        E('t4_crown', (-4.5, 29.5, -4.5), (4.5, 34.5, 4.5), NAVY, 0.25),
        E('t4_cone', (-2.5, 34.5, -2.5), (2.5, 42.5, 2.5), NAVY, 0.25, (-17.5, 0, 0), (0, 34.5, -2)),
        E('t7_inner', (-4, 12, -2), (4, 24, 2), NAVY, 0.51),
        E('t5_chest', (-5, 13, -3), (5, 25, 3), NAVY, 0),
        E('t5_tabard', (-2.5, 2, -3.2), (2.5, 23, -3.2), TEAL, 0),
        E('t4_sleeve_r', (-8, 12, -2), (-4, 24, 2), NAVY, 0.4),
        E('t4_sleeve_l', (4, 12, -2), (8, 24, 2), NAVY, 0.4),
        E('t5_wing_r1', (-11.75, 20.5, -2.5), (-4.75, 25.5, 2.5), CORAL, 0.4, (0, 0, -7.5), (-4.75, 23.5, 0.5)),
        E('t5_wing_r2', (-11.75, 20, -2.5), (-4.75, 25, 2.5), CORAL, 0, (0, 0, -27.5), (-4.75, 23, 0.5)),
        E('t5_wing_l1', (4.75, 20.5, -2.5), (11.75, 25.5, 2.5), CORAL, 0.4, (0, 0, 7.5), (4.75, 23.5, 0.5)),
        E('t5_wing_l2', (4.75, 20, -2.5), (11.75, 25, 2.5), CORAL, 0, (0, 0, 27.5), (4.75, 23, 0.5)),
        E('t7_leg_r', (-4, 0, -2), (0, 12, 2), TEAL, 0.25),
        E('t7_leg_l', (0, 0, -2), (4, 12, 2), TEAL, 0.25),
        E('t6_skirt_r', (-4.5, 2, -2.5), (0.5, 14, 2.5), NAVY, 0.05, (0, 0, 5), (-0.5, 14, 0.5)),
        E('t6_skirt_l', (-0.5, 2, -2.5), (4.5, 14, 2.5), NAVY, 0.05, (0, 0, -5), (0.5, 14, 0.5)),
        E('t4_boot_r', (-4, 0, -2), (0, 7, 2), BLACK, 0.6),
        E('t4_boot_l', (0, 0, -2), (4, 7, 2), BLACK, 0.6)]
    return build('tidecaller', skin, extras)

def tidecaller9():
    """Sea-priest v12: robe base = winged-mantle layout redrawn in 3 materials (navy / gold / teal), coral shoulder pads, teal leggings, black boots, Aquamancer-template hat with a Poseidon trident. Own pixels."""
    import gacha_art as A
    pal = ((30, 120, 150), (22, 40, 82), (232, 240, 246), (46, 74, 112), (80, 230, 255))
    skin = A.skin('sr', 1, out='tidecaller', pal=pal, hood=False, acc=(255, 214, 120))
    NAVY, TEAL, CORAL, BLACK = (22, 40, 86), (30, 120, 150), (244, 99, 53), (26, 26, 34)
    E = lambda n, f, t, c, inf=0, rot=None, org=None: (n, f, t, c, None, None, 0, inf, rot, org)
    extras = [
        E('x9_brim', (-8, 29, -8), (8, 30, 8), NAVY, 0, (5, 0, 0), (0, 29.6, 0)),
        E('x9_crown', (-4.5, 29.5, -4.5), (4.5, 34.5, 4.5), NAVY, 0.25),
        E('x9_cone', (-2.5, 34.5, -2.5), (2.5, 42.5, 2.5), NAVY, 0.25, (-17.5, 0, 0), (0, 34.5, -2)),
        E('x9_inner', (-4, 12, -2), (4, 24, 2), NAVY, 0.51),
        E('x9_chest', (-5, 13, -3), (5, 25, 3), NAVY, 0),
        E('x9_tabard', (-2.5, 2, -3.2), (2.5, 23, -3.2), TEAL, 0),
        E('x9_sleeve_r', (-8, 12, -2), (-4, 24, 2), NAVY, 0.4),
        E('x9_sleeve_l', (4, 12, -2), (8, 24, 2), NAVY, 0.4),
        E('x9_wing_r1', (-11.75, 20.5, -2.5), (-4.75, 25.5, 2.5), CORAL, 0.4, (0, 0, -7.5), (-4.75, 23.5, 0.5)),
        E('x9_wing_r2', (-11.75, 20, -2.5), (-4.75, 25, 2.5), CORAL, 0, (0, 0, -27.5), (-4.75, 23, 0.5)),
        E('x9_wing_l1', (4.75, 20.5, -2.5), (11.75, 25.5, 2.5), CORAL, 0.4, (0, 0, 7.5), (4.75, 23.5, 0.5)),
        E('x9_wing_l2', (4.75, 20, -2.5), (11.75, 25, 2.5), CORAL, 0, (0, 0, 27.5), (4.75, 23, 0.5)),
        E('x9_leg_r', (-4, 0, -2), (0, 12, 2), TEAL, 0.25),
        E('x9_leg_l', (0, 0, -2), (4, 12, 2), TEAL, 0.25),
        E('x9_skirt_r', (-4.5, 2, -2.5), (0.5, 14, 2.5), NAVY, 0.05, (0, 0, 5), (-0.5, 14, 0.5)),
        E('x9_skirt_l', (-0.5, 2, -2.5), (4.5, 14, 2.5), NAVY, 0.05, (0, 0, -5), (0.5, 14, 0.5)),
        E('x9_boot_r', (-4, 0, -2), (0, 7, 2), BLACK, 0.6),
        E('x9_boot_l', (0, 0, -2), (4, 7, 2), BLACK, 0.6)]
    return build('tidecaller', skin, extras)

def tidecaller10():
    """Sea-priest v15: robe base = winged-mantle layout redrawn in 3 materials (navy / gold / teal), coral shoulder pads, teal leggings, black boots, Aquamancer-template hat with a Poseidon trident. Own pixels."""
    import gacha_art as A
    pal = ((30, 120, 150), (22, 40, 82), (232, 240, 246), (46, 74, 112), (80, 230, 255))
    skin = A.skin('sr', 1, out='tidecaller', pal=pal, hood=False, acc=(255, 214, 120))
    NAVY, TEAL, CORAL, BLACK = (22, 40, 86), (30, 120, 150), (244, 99, 53), (26, 26, 34)
    E = lambda n, f, t, c, inf=0, rot=None, org=None: (n, f, t, c, None, None, 0, inf, rot, org)
    extras = [
        E('x9_brim', (-8, 29, -8), (8, 30, 8), NAVY, 0, (5, 0, 0), (0, 29.6, 0)),
        E('x9_crown', (-4.5, 29.5, -4.5), (4.5, 34.5, 4.5), NAVY, 0.25),
        E('x9_cone', (-2.5, 34.5, -2.5), (2.5, 42.5, 2.5), NAVY, 0.25, (-17.5, 0, 0), (0, 34.5, -2)),
        E('x9_inner', (-4, 12, -2), (4, 24, 2), NAVY, 0.51),
        E('x9_chest', (-5, 13, -3), (5, 25, 3), NAVY, 0),
        E('x9_tabard', (-2.5, 2, -3.2), (2.5, 23, -3.2), TEAL, 0),
        E('x9_sleeve_r', (-8, 12, -2), (-4, 24, 2), NAVY, 0.4),
        E('x9_sleeve_l', (4, 12, -2), (8, 24, 2), NAVY, 0.4),
        E('x9_wing_r2', (-11.75, 21, -2.5), (-4.75, 24, 2.5), CORAL, 0, (0, 0, -27.5), (-4.75, 23, 0.5)),
        E('x9_wing_l2', (4.75, 21, -2.5), (11.75, 24, 2.5), CORAL, 0, (0, 0, 27.5), (4.75, 23, 0.5)),
        E('x9_leg_r', (-4, 0, -2), (0, 12, 2), TEAL, 0.25),
        E('x9_leg_l', (0, 0, -2), (4, 12, 2), TEAL, 0.25),
        E('x9_skirt_r', (-4.5, 2, -2.5), (0.5, 14, 2.5), NAVY, 0.05, (0, 0, -9), (-0.5, 14, 0.5)),
        E('x9_skirt_l', (-0.5, 2, -2.5), (4.5, 14, 2.5), NAVY, 0.05, (0, 0, 9), (0.5, 14, 0.5)),
        E('x9_boot_r', (-4, 0, -2), (0, 7, 2), BLACK, 0.6),
        E('x9_boot_l', (0, 0, -2), (4, 7, 2), BLACK, 0.6)]
    return build('tidecaller', skin, extras)

def _hand():
    import gacha_hand_tidecaller, gacha_hand_tide4, gacha_hand_tide5, gacha_hand_tide6, gacha_hand_tide7, gacha_hand_tide8, gacha_hand_tide9  # noqa: registers the hand-drawn grids
_hand()
CHARS = {'tidecaller': tidecaller, 'tidecaller2': tidecaller2, 'tidecaller3': tidecaller3, 'tidecaller4': tidecaller4, 'tidecaller5': tidecaller5, 'tidecaller6': tidecaller6, 'tidecaller7': tidecaller7, 'tidecaller8': tidecaller8, 'tidecaller9': tidecaller9, 'tidecaller10': tidecaller10}
if __name__ == '__main__':
    out = os.path.join(HERE, 'gacha'); os.makedirs(out, exist_ok=True)
    for n in sys.argv[1:]:
        model, sheet = CHARS[n]()
        json.dump(model, open(os.path.join(out, n + '.bbmodel'), 'w')); sheet.save(os.path.join(out, n + '_sheet.png')); print('wrote', n, len(model['elements']), 'cubes')

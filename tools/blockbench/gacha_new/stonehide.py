"""Stonehide Brute (SR tank): a towering canyon brute: warm rust-tan rock-plate arms/shoulders, laced leather vest, fur trims, pouch belt, torn kilt and cape, monolith carved shield with studded straps, wooden club with a stone-knob head, glowing rust runes.
Own element list (non-player proportions, ~1.5x a player), one 256x256 box-UV sheet. Written as .bbmodel by this script (rule 15 fallback).
Run: python3 tools/blockbench/gacha_new/stonehide.py"""
import zlib, base64, io, json, os, sys, uuid
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
import gacha_characters as G
from gacha_characters import paint_cube, hsh, element

S = 256
STONE, STONE_D, STONE_L = (160, 140, 118), (96, 80, 68), (206, 184, 154)
RUST, GLOW, GLOW_D = (182, 112, 68), (255, 156, 64), (214, 100, 44)
LEATH, LEATH_D = (112, 70, 44), (64, 40, 28)
FUR, FUR_D = (214, 186, 146), (150, 118, 86)
PANTS, KILT, SKIN, HAIR = (88, 64, 50), (184, 132, 86), (196, 142, 106), (52, 36, 30)
BRASS, LACE, WOOD, CLOTH = (206, 164, 74), (228, 208, 170), (134, 92, 54), (150, 58, 38)

def mix(a, b, t): return tuple(int(a[k] * (1 - t) + b[k] * t) for k in range(3))

def stone(seed, base=STONE, glow=False):
    """Warm mottled canyon rock: irregular blocks, partial cracks, rust-tinted cells, lit top-left corners."""
    def p(f, i, j, fw, fh):
        b = j // 4; off = int(hsh(b, seed, 1) * 7); w = 4 + int(hsh(b, seed, 2) * 3)
        c = (i + off) // w; cell = hsh(c, b, seed)
        if (i + off) % w == 0 and hsh(c, b, seed + 9) > .3: return STONE_D
        if j % 4 == 0 and hsh(c, b, seed + 5) > .25: return STONE_D
        if glow and (i * 3 + j * 2 + seed) % 23 == 0 and cell > .35: return GLOW
        if (i * 5 - j * 3 + seed * 7) % 19 == 0 and hsh(i, j, seed) > .6: return mix(STONE_D, (60, 48, 42), .5)
        col = mix(base, RUST, .42) if cell > .7 else (mix(base, (120, 112, 104), .35) if cell < .22 else base)
        k = .84 + .3 * hsh(c, b, seed + 3)
        if (i + off) % w == 1 and j % 4 == 1: col, k = STONE_L, 1.0
        return tuple(min(255, int(v * k)) for v in col)
    return p

def fur(seed=0):
    def p(f, i, j, fw, fh):
        r = hsh(i // 1, j // 2, seed); return FUR_D if r < .22 else ((240, 222, 184) if r > .84 else FUR)
    return p

def leather(seed=0, stitch=True, base=LEATH):
    def p(f, i, j, fw, fh):
        if stitch and j == 1 and i % 2 == 0: return (176, 126, 84)
        k = .9 + .18 * hsh(i // 2, j // 2, seed + 3)          # low-frequency wear, not per-pixel noise
        if (i + j * 2 + seed) % 13 == 0 and hsh(i, j, seed) > .5: k *= .7
        return tuple(int(c * k) for c in base)
    return p

def vest(f, i, j, fw, fh):
    if f == 'front':
        mid = (fw - 1) / 2; d = abs(i - mid); hw = 5.5 - j * .45
        if j < 10 and d < hw:
            if d < 3.2 and j > 0:                      # lace-up chest: criss-cross cord over a dark gap
                return LACE if j % 2 == 0 else ((196, 150, 80) if d > 2.4 else (40, 26, 20))
            return SKIN
        if j < 10 and d < hw + 1.2: return LEATH_D
        if j == 12: return LEATH_D
        if d in (7, 8) and j > 1: return mix(LEATH, LEATH_D, .5)       # panel seams
        if j > 6 and d > 8 and (i + j) % 9 == 0: return (150, 108, 70)  # wear
    if f == 'back' and (j == 12 or abs(i - (fw - 1) / 2) < .7): return LEATH_D
    return leather(5, False)(f, i, j, fw, fh)

def waist(f, i, j, fw, fh):
    if f == 'front':
        if j in (3, 6) and hsh(i, j, 3) > .1: return LEATH_D
        if j in (3, 6) and i % 5 == 2: return BRASS
    return leather(8, False)(f, i, j, fw, fh)

def skin(seed):
    def p(f, i, j, fw, fh):
        k = .93 + .12 * hsh(i // 3, j // 3, seed); return tuple(int(c * k) for c in SKIN)
    return p

def hair(f, i, j, fw, fh):
    """Short dark hair on a slightly inflated cube; headband (rows 3-4) wraps all sides; ragged lower edge."""
    if f == 'bottom': return 'CUT'
    if f == 'top': return HAIR if hsh(i, j, 2) > .25 else (84, 58, 44)
    lim = 3 if f == 'front' else (8 if f == 'back' else 3 + int(hsh(i, 1, 6) * 5))
    if f in ('left', 'right') and j > 4 and not (i >= fw - 5 or hsh(i, j, 12) < .1): return 'CUT'
    if j == 3 or j == 4: return CLOTH if (j == 3 or i % 3) else (110, 40, 28)
    if j > lim and f != 'back': return 'CUT'
    if f == 'back' and j > lim - (hsh(i, 0, 14) > .5) * 2: return 'CUT'
    return HAIR if hsh(i, j, 9) > .22 else (86, 60, 46)

def head(f, i, j, fw, fh):
    if f == 'top': return HAIR
    if f == 'bottom': return (140, 98, 76)
    if f == 'back': return skin(2)(f, i, j, fw, fh)
    if f in ('left', 'right'):
        if j in (7, 8) and i in (fw - 3, fw - 4): return (150, 106, 82)            # ear
        return skin(3)(f, i, j, fw, fh)
    # front 14x14
    if j == 5 and (2 <= i <= 5 or 8 <= i <= 11): return (44, 28, 22)               # heavy brow
    if j == 6 and 8 <= i <= 11: return (236, 232, 220) if i in (8, 11) else (36, 26, 24)
    if 5 <= j <= 8 and 1 <= i <= 6:                                                # eyepatch (his right eye)
        if (i, j) in ((1, 5), (6, 8)): return skin(2)(f, i, j, fw, fh)
        return (34, 28, 28) if (i + j) % 7 else (58, 50, 46)
    if (j, i) in ((4, 11), (5, 12), (6, 12), (7, 12), (8, 11), (9, 11)) or (j == 7 and i == 11): return (226, 140, 128)   # scar across the left eye
    if j in (7, 8, 9) and i in (6, 7): return (170, 116, 90) if j < 9 else (140, 90, 72)      # nose
    if j >= 10 and hsh(i, j, 6) > .55: return (146, 102, 80)
    return skin(1)(f, i, j, fw, fh)

def jaw(f, i, j, fw, fh):
    if f == 'front':
        if j == 1 and 3 <= i <= 8: return (96, 50, 46) if j == 1 else None         # grim mouth
        if j == 0 and (i < 2 or i > 9): return skin(4)(f, i, j, fw, fh)
    if hsh(i, j, 7) > .55: return (146, 102, 80)
    return skin(5)(f, i, j, fw, fh)

def tabard(f, i, j, fw, fh):
    """Torn kilt/tabard: ragged hem of uneven strips, a few vertical rips, stains and a worn seam."""
    if f not in ('front', 'back'): return None if hsh(i, j, 1) > .5 else (170, 120, 80)
    strip = i // 2; depth = int(2 + hsh(strip, 3, 8) * 9)
    if j > fh - depth - 1: return 'CUT'
    if j > 4 and (i + strip) % 11 == 0 and hsh(strip, j // 6, 4) > .45: return 'CUT'   # vertical rip
    if j == 0: return LEATH_D
    if hsh(i // 2, j // 2, 5) > .78: return (140, 94, 60)                               # stain
    return (150, 104, 70) if j % 6 == 5 else ((200, 150, 100) if (i + j * 3) % 13 == 0 else None)

def cape(f, i, j, fw, fh):
    if f not in ('front', 'back'): return None
    strip = i // 3; depth = int(3 + hsh(strip, 7, 8) * 10)
    if j > fh - depth - 1: return 'CUT'
    if j > 6 and (i + strip * 2) % 13 == 0 and hsh(strip, j // 5, 4) > .5: return 'CUT'
    if hsh(i // 2, j // 3, 5) > .74: return (126, 82, 54)
    return (170, 122, 82) if (i % 6 == 0) else None

def rivets(f, i, j, fw, fh):
    if f in ('front', 'back') and j == 1 and i % 4 == 2: return STONE_L
    if f == 'front' and j == 2 and i % 4 == 2: return BRASS
    return leather(11, False, LEATH_D)(f, i, j, fw, fh)

def pouch(f, i, j, fw, fh):
    if f == 'front' and j < 3: return LEATH_D
    if f == 'front' and j == 3 and i in (fw // 2, fw // 2 - 1): return BRASS
    return leather(13, False)(f, i, j, fw, fh)

def forearm(f, i, j, fw, fh):
    if j < 2 or (i + j) % 7 == 0: return stone(3)(f, i, j, fw, fh)
    if 5 <= j <= 8: return LEATH if j in (5, 8) or f in ('left', 'right') else LEATH_D       # leather wrap
    return stone(6, base=(168, 146, 124))(f, i, j, fw, fh)

def glowrock(f, i, j, fw, fh):
    return GLOW if (i + j) % 2 == 0 else GLOW_D

def boot(f, i, j, fw, fh):
    if f in ('front', 'back') and j == 2: return LEATH_D
    if f in ('front', 'back') and j in (4, 5) and i % 3 == 1: return (92, 58, 38)           # lace/strap
    return leather(7, False)(f, i, j, fw, fh)

def wrap(f, i, j, fw, fh):
    return (150, 108, 70) if (j == 0 or (i + j) % 6 == 0) else leather(15, False, (98, 64, 44))(f, i, j, fw, fh)

def strap(f, i, j, fw, fh):
    if f in ('front', 'back') and i % 4 == 2 and j == fh // 2: return BRASS
    return leather(16, False, LEATH_D)(f, i, j, fw, fh)

def band(f, i, j, fw, fh):
    if f == 'front' and j == fh // 2 and i % 5 == 2: return STONE_L
    return LEATH_D

def wood(f, i, j, fw, fh):
    return mix(WOOD, (84, 56, 34), .5) if (i * 3 + j // 5) % 4 == 0 else tuple(int(c * (.92 + .16 * hsh(i, j // 4, 3))) for c in WOOD)

def shield_face(f, i, j, fw, fh):
    """Monolith slab: tan rock, dark chiselled border, recessed panel with a glowing carved rune, crumbled corners."""
    if f == 'front':
        if (i < 2 and j < 2 + int(hsh(i, 1, 8) * 2)) or (i > fw - 3 and j < 2) or (i < 2 and j > fh - 3): return 'CUT'
        if i in (0, fw - 1) or j in (0, fh - 1): return STONE_D
        if i in (2, fw - 3) or j in (2, fh - 3): return mix(STONE_D, STONE, .4)
        mid = (fw - 1) / 2; cy = fh * .42; dy = abs(j - cy)
        if abs(i - mid) + dy * .7 in (4, 5) and dy < 7 or (abs(i - mid) < .6 and 6 < j < fh - 6): return GLOW if (i + j) % 3 else GLOW_D
        if abs(i - mid) + dy * .7 in (3, 6) and dy < 8: return STONE_D
    return stone(31, glow=False)(f, i, j, fw, fh)

def chunk(seed): return stone(seed, base=(170, 150, 126))

# name, from, to, base colour, pattern, trim, hang, inflate, rotation, origin
E = lambda n, f, t, c, pat=None, trim=None, hang=0, inf=0, rot=None, org=None: (n, f, t, c, pat, trim, hang, inf, rot, org)
parts = []
for side in (1, -1):
    s = 'r' if side == 1 else 'l'
    X = lambda a, b: (min(-a * side, -b * side), max(-a * side, -b * side))
    def box(n, x0, x1, y0, y1, z0, z1, *a, **k):
        lo, hi = X(x0, x1); parts.append(E(n + '_' + s, (lo, y0, z0), (hi, y1, z1), *a, **k))
    box('boot', 0.5, 11, 0, 8, -7, 6, LEATH_D, boot)
    box('cuff', 0.3, 11.2, 7.5, 11.5, -6.5, 6, FUR, fur(2 + side), None, 2)
    box('pant', 0.5, 10.5, 11, 22, -5, 5, PANTS)
    box('wrap1', 0.2, 10.8, 12, 14, -5.4, 5.4, (98, 64, 44), wrap)          # shin wraps
    box('wrap2', 0.2, 10.8, 16, 18, -5.4, 5.4, (98, 64, 44), wrap)
    box('lstrap', 0, 11, 19, 22, -5.6, 5.6, LEATH_D, strap)
    # arms: stone-plated upper arm + pauldrons (stacked, uneven) + fur, wrapped stone forearm, stone fist
    box('arm_up', 13, 22, 32, 42, -5, 5, STONE, stone(side + 1))
    box('arm_fore', 13.5, 21.5, 21, 32, -4.5, 4.5, (168, 146, 124), forearm)
    box('bracer', 13, 22, 25, 29, -5.4, 5.4, LEATH, band)
    box('fist', 13.5, 21.5, 14.5, 21, -4.5, 4.5, STONE, stone(7 + side))
    box('pauldron', 11.5, 24, 43, 49, -8, 8, STONE, stone(3 - side, glow=True))
    box('pauld2', 13, 23.5, 40, 43.5, -7, 7, STONE, chunk(5 + side))
    box('furshoulder', 11.5, 22.5, 38.5, 41, -6.3, 6.3, FUR, fur(4 + side), None, 2)
    box('sidestone', 11.5, 15.5, 21, 28, -3.5, 3.5, STONE, chunk(9))
    box('pouch', 8, 14, 17, 24, -7.6, -5.6, LEATH, pouch)
parts += [
    E('tabard', (-8, 10, -7.4), (8, 25, -6.4), KILT, tabard),
    E('tabard_side', (-14.5, 11, -4), (-10, 25, 4), (150, 108, 76), tabard, None, 0, 0, (0, 0, 10), (-12, 25, 0)),
    E('cape', (-10, 13, 6.4), (10, 40, 7.4), (170, 122, 82), cape),
    E('waist', (-10, 26, -5.5), (10, 35, 5.5), LEATH, waist),
    E('chest', (-13, 35, -6.5), (13, 48, 6.5), LEATH, vest),
    E('belt', (-11.5, 22, -6), (11.5, 26, 6), LEATH_D, rivets),
    E('buckle', (-3, 22.3, -7), (3, 25.7, -6), BRASS, glowrock if False else None),
    E('beltgem', (-1, 23, -7.6), (1, 25, -6.8), GLOW, glowrock),
    E('stud1', (-9, 22.5, -7), (-5, 25.5, -6), STONE, chunk(1)), E('stud2', (5, 22.5, -7), (9, 25.5, -6), STONE, chunk(2)),
    E('plate_l', (2, 38, 6.5), (11, 46, 8.5), STONE, chunk(14), None, 0, 0, (0, 0, -6), (6, 42, 7)),    # shoulder-blade stone plates
    E('plate_r', (-11, 38, 6.5), (-2, 46, 8.5), STONE, chunk(15), None, 0, 0, (0, 0, 6), (-6, 42, 7)),
    E('bstrap_a', (-9, 37, 6.9), (-8, 48, 7.7), LEATH_D, strap, None, 0, 0, (0, 0, -34), (0, 42, 7)),   # crossed back straps
    E('bstrap_b', (8, 37, 6.9), (9, 48, 7.7), LEATH_D, strap, None, 0, 0, (0, 0, 34), (0, 42, 7)),
    E('collar', (-15, 46, -8), (15, 50.5, 8), FUR, fur(1), None, 2),
    E('neck', (-5.5, 49, -5), (5.5, 53, 5), SKIN, skin(7)),
    E('head', (-7, 52, -7), (7, 66, 7), SKIN, head),
    E('hair', (-7, 52, -7), (7, 66, 7), HAIR, hair, None, 0, 0.6),
    E('jaw', (-6, 52, -8.4), (6, 55, -5), SKIN, jaw)]
# monolith tower shield on his right (viewer's left): one carved slab in front of the arm, studded straps, crumbling top, grip bar to the fist
SO = (31, 24, -11); SR = (0, 14, 0)
parts += [E('shield', (21, 4, -14), (41, 44, -6), STONE, shield_face, None, 0, 0, SR, SO),
          E('shield_cap', (22, 44, -13.5), (33, 47, -7.5), STONE, chunk(41), None, 0, 0, SR, SO),
          E('shield_cap2', (35, 44, -12.5), (39.5, 46.5, -8.5), STONE_L, chunk(42), None, 0, 0, SR, SO),
          E('shield_chip', (19.5, 28, -13), (22.5, 37, -9), STONE, chunk(43), None, 0, 0, SR, SO)]
for n, (y0, y1) in enumerate([(10, 13), (22, 25), (34, 37)]):
    parts += [E('shield_strap%d' % n, (20.5, y0, -14.8), (41.5, y1, -5.3), LEATH_D, strap, None, 0, 0, SR, SO)]
parts += [E('shield_boss', (28, 17, -16), (34, 24, -14.6), STONE_D, stone(6, glow=True), None, 0, 0, SR, SO),
          E('grip_bar', (14, 16, -8.5), (30, 19.5, -5.5), LEATH_D, strap, None, 0, 0, SR, SO)]
# wooden club with a clustered stone-knob head, in his left hand (viewer's right), tilted forward
CO, CR = (-17.5, 18, 0), (-26, 0, 0)
parts += [E('club_handle', (-19.5, 2, -2.5), (-15.5, 38, 1.5), WOOD, wood, None, 0, 0, CR, CO),
          E('club_wrap', (-19.6, 15, -2.6), (-15.4, 21, 1.6), LEATH_D, wrap, None, 0, 0, CR, CO),
          E('club_pommel', (-19.8, 2.5, -2.8), (-15.2, 5, 1.8), LEATH_D, boot, None, 0, 0, CR, CO),
          E('club_core', (-24, 37, -6.5), (-11, 50, 6.5), STONE, stone(5), None, 0, 0, CR, CO),
          E('knob_a', (-29, 38, -3.5), (-23, 44, 2.5), STONE_L, chunk(21), None, 0, 0, CR, CO),
          E('knob_b', (-12, 40, -3.5), (-6, 46, 2.5), STONE, chunk(22), None, 0, 0, CR, CO),
          E('knob_c', (-22, 49, -3.5), (-14, 55, 3.5), STONE_L, chunk(23), None, 0, 0, CR, CO),
          E('knob_d', (-23, 35, -10.5), (-15, 42, -5.5), STONE, chunk(24), None, 0, 0, CR, CO),
          E('knob_e', (-20, 42, 5.5), (-12, 49, 10.5), STONE, chunk(25), None, 0, 0, CR, CO),
          E('club_gem', (-20, 43, -8.5), (-16, 47, -6), GLOW, glowrock, None, 0, 0, CR, CO)]
# crumbling debris floating around him
for n, (x, y, z, r) in enumerate([(-24, 10, -14, 18), (24, 6, 10, 34), (-26, 28, 9, 50), (16, 52, -13, 25), (-14, 56, 12, 60), (6, 3, -16, 40)]):
    parts.append(E('debris%d' % n, (x, y, z), (x + 3, y + 3, z + 3), STONE, chunk(50 + n), None, 0, 0, (r, r * 2, 20), (x + 1.5, y + 1.5, z + 1.5)))

def build(name='stonehide'):
    im = Image.new('RGBA', (S, S), (0, 0, 0, 0)); x = y = row = 0; els = []
    for n, f, t, col, pat, trim, hang, inf, rot, org in sorted(parts, key=lambda p: -(round(p[2][1] - p[1][1]) + round(p[2][2] - p[1][2]))):
        w, h, d = (max(1, int(round(t[i] - f[i]))) for i in (0, 1, 2))
        sw, sh = 2 * (w + d), d + h
        if x + sw > S: x, y, row = 0, y + row, 0
        assert y + sh <= S, 'sheet full at ' + n
        paint_cube(im, x, y, w, h, d, col, pat, trim, hang, zlib.crc32(n.encode()) % 97)
        els.append(element(n, f, t, (x, y), inf, rot, org)); x += sw; row = max(row, sh)
    buf = io.BytesIO(); im.save(buf, 'PNG')
    return {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': name, 'resolution': {'width': S, 'height': S}, 'elements': els, 'outliner': [e['uuid'] for e in els],
            'textures': [{'path': '', 'name': name + '.png', 'id': '0', 'width': S, 'height': S, 'uv_width': S, 'uv_height': S, 'render_mode': 'default', 'visible': True, 'internal': True, 'saved': False,
                          'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}]}, im

if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha'); os.makedirs(out, exist_ok=True)
    model, sheet = build()
    json.dump(model, open(os.path.join(out, 'stonehide.bbmodel'), 'w')); sheet.save(os.path.join(out, 'stonehide_sheet.png'))
    print('wrote stonehide', len(model['elements']), 'cubes')

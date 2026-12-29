"""Archmage of Embers v2 (UR mage): HUMAN player-model body (Minecraft proportions, player-style face) in the card's signature pose (both arms thrown wide and up, palms open),
built as .bbmodel in two states: BARE (skin + small wrap, no armour) and ARMOUR (Iron's-Spells-style layered mage set: long crimson coat shell, black pauldrons, high collar, bell sleeves, flame crown).
Does NOT replace tools/blockbench/gacha_new/ember_archmage.py (kept, rule 2). Rule 15 fallback: script-written .bbmodel, previews rendered in real web Blockbench.
Run: python3 tools/blockbench/gacha_new/ember_archmage_v2.py"""
import base64, io, json, os, sys, uuid, zlib
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, '..'))
from gacha_characters import paint_cube, hsh, element
S = 256
SKIN, SKIN_D, SKIN_L = (176, 116, 74), (140, 88, 54), (200, 140, 92)
HAIR, HAIR_D, HAIR_L = (214, 64, 22), (150, 28, 18), (255, 150, 40)
CRIM, CRIM_D, CRIM_L = (170, 26, 34), (104, 14, 26), (214, 52, 44)
BLK, BLK_L = (24, 16, 22), (52, 36, 44)
GOLD, GOLD_L, GOLD_D = (232, 184, 76), (255, 228, 140), (150, 108, 36)
FL_Y, FL_O, FL_R = (255, 232, 110), (255, 140, 30), (230, 60, 20)
EYE = (255, 206, 70)
def solid(c): return lambda f, i, j, fw, fh: c
def skin(f, i, j, fw, fh): return SKIN_L if hsh(i, j, 5) > .9 else (SKIN_D if j == fh - 1 else SKIN)
def face(f, i, j, fw, fh):
    if f == 'front':
        k = min(i, fw - 1 - i)
        if j == 2 and k <= 2: return BLK if k != 3 else HAIR_D     # brows (angled)
        if j == 3 and k in (1, 2): return (255, 255, 255) if k == 2 else EYE   # golden eyes with a bright corner
        if j == 4 and k in (1, 2): return (80, 40, 20) if k == 1 else EYE
        if j == 5 and k == 0: return SKIN_D
        if j == 6 and 1 <= i <= fw - 2 and 2 <= i <= fw - 3: return (150, 52, 52)   # lips
        if j == 1: return HAIR_D if k < 3 else HAIR                 # fringe
        if j == 0: return HAIR
    if f in ('top',): return HAIR
    if f in ('back',): return HAIR if j < 7 else HAIR_D
    if f in ('left', 'right') and j < 2: return HAIR
    return skin(f, i, j, fw, fh)
def hair(seed=0, strand=True):
    def p(f, i, j, fw, fh):
        r = hsh(i, 0, seed)
        c = (HAIR_L, HAIR, HAIR_D, HAIR)[(i + seed) % 4]
        if r > .9: c = HAIR_L
        if j > fh - 4 and f not in ('top', 'bottom') and hsh(i, j, seed + 2) < .3 * (j - fh + 5): return 'CUT'
        return c
    return p
def coat(f, i, j, fw, fh):
    if j > fh - 4 and f not in ('top', 'bottom') and hsh(i, j, 8) < .3 * (j - fh + 5): return 'CUT'
    if f == 'front' and i in (fw // 2 - 1, fw // 2) and fw > 6: return BLK
    if i % 4 == 0 and f not in ('top', 'bottom'): return CRIM_D
    return CRIM_L if (i * 3 + j) % 11 == 0 else (CRIM if i % 4 != 2 else CRIM_D)
def skirt(f, i, j, fw, fh):
    if j > fh - 5 and f not in ('top', 'bottom') and hsh(i, j, 3) < .3 * (j - fh + 6): return 'CUT'
    if j == fh - 6 and f not in ('top', 'bottom'): return GOLD
    return CRIM_L if (i + j * 2) % 9 == 0 else (CRIM_D if i % 5 == 0 else CRIM)
def trim(f, i, j, fw, fh): return GOLD_L if (i + j) % 3 == 0 else GOLD
def blk(f, i, j, fw, fh): return BLK_L if (i == 0 or j == 0) else BLK
def blkgold(f, i, j, fw, fh):
    if i == 0 or j == 0 or i == fw - 1 or j == fh - 1: return GOLD
    return BLK_L if (i + j) % 5 == 0 else BLK
def flame(f, i, j, fw, fh):
    r = hsh(i, j, 7); return FL_Y if r > .8 else (FL_O if r > .35 else FL_R)
def gemr(f, i, j, fw, fh): return (255, 255, 255) if (i + j) % 4 == 0 else (230, 40, 50)
def wrap(f, i, j, fw, fh): return GOLD if j == 0 else (CRIM if (i + j) % 4 else CRIM_D)
def bell(f, i, j, fw, fh):
    if j > fh - 4 and f not in ('top', 'bottom') and hsh(i, j, 9) < .35 * (j - fh + 5): return 'CUT'
    if j == fh - 5 or j == fh - 6 and f not in ('top','bottom'): return GOLD
    return CRIM_L if (i * 2 + j) % 8 == 0 else (CRIM if i % 3 else CRIM_D)

P = []
def add(n, f, t, c, pat=None, rot=None, org=None, hang=0, inf=0): P.append((n, f, t, c, pat, rot, org, hang, inf))
def mir(n, x0, x1, y0, y1, z0, z1, c, pat=None, rot=None, org=None, inf=0):
    add(n + '_l', (x0, y0, z0), (x1, y1, z1), c, pat, rot, org, 0, inf)
    add(n + '_r', (-x1, y0, z0), (-x0, y1, z1), c, pat, None if rot is None else (rot[0], -rot[1], -rot[2]), None if org is None else (-org[0], org[1], org[2]), 0, inf)

def rot_pt(p, org, rz):
    import math
    a = math.radians(rz); x, y = p[0] - org[0], p[1] - org[1]
    return (org[0] + x * math.cos(a) - y * math.sin(a), org[1] + x * math.sin(a) + y * math.cos(a), p[2])

def build_model(armour):
    P.clear()
    # ---- player body (Minecraft proportions). left = +x
    add('head', (-4, 24, -4), (4, 32, 4), SKIN, face)
    add('body', (-4, 12, -2), (4, 24, 2), SKIN, skin)
    mir('leg', 0, 3.9, 0, 12, -2, 2, SKIN, skin)
    # arms thrown wide and up (signature pose): shoulder pivot at (+-5.5, 22), rotated about z so the arm points up-and-out ~ 130 deg from hanging
    for sgn, nm in ((1, 'l'), (-1, 'r')):
        ang = 135 * sgn   # sgn>0 (left, +x): rotate clockwise seen from front => arm swings outward-up
        add('arm_' + nm, (sgn * 4 if sgn > 0 else -7, 12, -2), (7 if sgn > 0 else -4, 24, 2), SKIN, skin, rot=(0, 0, ang), org=(sgn * 5.5, 22, 0))
    # ---- hair (always): long flame-red mass, fringe, flame-tipped strands
    add('hair_top', (-4.5, 31, -4.5), (4.5, 33, 4.5), HAIR, hair(1))
    add('fringe', (-4.5, 29.5, -4.7), (4.5, 31.4, -3.9), HAIR, hair(2))
    add('hair_side_l', (4, 22, -3.6), (5, 32, 3.6), HAIR, hair(3))
    add('hair_side_r', (-5, 22, -3.6), (-4, 32, 3.6), HAIR, hair(4))
    add('hair_back', (-4.8, 8, 3.2), (4.8, 32, 5.2), HAIR, hair(5))
    add('hair_back2', (-3.8, 2, 5.0), (3.8, 20, 6.6), HAIR_D, hair(6))
    for k, (x, y0, h, rz) in enumerate(((-4, 33, 6, 20), (-1.6, 33, 8, 8), (1.6, 33, 8, -8), (4, 33, 6, -20), (0, 33, 11, 0))):
        add('flame_hair%d' % k, (x - 1, y0, 0), (x + 1, y0 + h, 2), FL_O if k % 2 else FL_Y, flame, rot=(0, 0, rz), org=(x, y0, 0))
    if not armour:
        # BARE: small crimson bandeau + loin wrap, gold anklets, plain flame wisps from the open hands
        add('bandeau', (-4.2, 17.5, -2.3), (4.2, 23, 2.3), CRIM, wrap)
        add('bandeau_gem', (-1, 19.5, -2.6), (1, 21.5, -2.3), (230, 40, 50), gemr)
        add('loin', (-4.2, 11, -2.4), (4.2, 14.4, 2.4), CRIM_D, wrap)
        add('loin_drop', (-3, 5.5, -2.6), (0.4, 12, -2.2), CRIM, skirt)
        mir('anklet', 0, 4, 0.6, 2, -2.2, 2.2, GOLD, trim)
    else:
        # ---- ARMOUR (Iron's-Spells-style: layered shells, ONE loud silhouette feature = huge pauldrons + flame crown, tiny palette, ragged hems)
        add('coat_body', (-4.9, 11, -2.9), (4.9, 24.9, 2.9), CRIM, coat)
        add('bodice', (-4.4, 17, -3.2), (4.4, 23.4, -2.4), BLK, blk)
        add('bodice_gem', (-1, 19.2, -3.6), (1, 21.8, -3.1), (230, 40, 50), gemr)
        add('sash', (-5, 14, -3.2), (5, 16.2, 3.2), GOLD, trim)
        add('sash_tail', (-1.2, 3, -3.6), (1.2, 15, -3.1), GOLD_D, trim)
        add('collar_back', (-5.2, 24, 3.0), (5.2, 31, 3.8), BLK, blkgold, rot=(8, 0, 0), org=(0, 24, 3))
        mir('collar_side', 4.2, 5.0, 24, 30, 0, 3.4, BLK, blkgold, rot=(0, 0, -12), org=(3.7, 24, 0))
        # long skirt: back train + front-split panels (slit on the left leg shows the gold chains)
        add('skirt_back', (-6.5, 0, 2), (6.5, 12.5, 5.8), CRIM, skirt)
        add('skirt_train', (-5, 0, 5.6), (5, 9, 8), CRIM_D, skirt)
        add('skirt_r', (-6.5, 0, -4.4), (-0.4, 13, -2.4), CRIM, skirt)
        add('skirt_l_back', (0.4, 6, -4.4), (6.5, 13, -2.4), CRIM_L, skirt)
        add('skirt_side_l', (4.2, 0, -4), (7, 12, 3), CRIM_D, skirt)
        add('skirt_side_r', (-7, 0, -4), (-4.2, 12, 3), CRIM_D, skirt)
        for k in range(5):
            add('chain%d' % k, (1.2, 6.5 - k * 1.3, -2.45 - 0.01 * k), (4, 7.5 - k * 1.3, -2.25), GOLD, trim, rot=(0, 0, 35 if k % 2 else -35), org=(2.6, 7 - k * 1.3, -2.3))
        mir('boot', 0, 4, 0, 5, -2.4, 2.4, BLK, blkgold)
        mir('boot_cuff', 0, 4.4, 4.6, 6.2, -2.8, 2.8, GOLD, trim)
        # pauldrons: huge, black, gold-edged, three spikes (the loud silhouette feature)
        mir('pauldron', 3.8, 8.6, 21.8, 25.4, -3.4, 3.4, BLK, blkgold)
        mir('pauldron_cap', 4.2, 8.2, 25.4, 26.8, -2.8, 2.8, BLK_L, blkgold)
        for k, (x, h, rz) in enumerate(((5.4, 5, 8), (7.4, 6.4, 18), (9.2, 4.6, 32))):
            add('p_spike_l%d' % k, (x - .9, 26.8, -.9), (x + .9, 26.8 + h, .9), GOLD_L, trim, rot=(0, 0, -rz), org=(x, 26.8, 0))
            add('p_spike_r%d' % k, (-x - .9, 26.8, -.9), (-x + .9, 26.8 + h, .9), GOLD_L, trim, rot=(0, 0, rz), org=(-x, 26.8, 0))
        # bell sleeves on the raised arms: shell + wide flared cuff + flame hem (follow the arm rotation)
        for sgn, nm in ((1, 'l'), (-1, 'r')):
            ang = 135 * sgn; org = (sgn * 5.5, 22, 0)
            x0, x1 = (4, 7.6) if sgn > 0 else (-7.6, -4)
            add('sleeve_' + nm, (x0 - .4, 14, -2.7), (x1 + .4, 24, 2.7), CRIM, coat, rot=(0, 0, ang), org=org)
            c0, c1 = (3.2, 9.2) if sgn > 0 else (-9.2, -3.2)
            add('cuff_' + nm, (c0, 11, -4.4), (c1, 16, 4.4), CRIM_L, bell, rot=(0, 0, ang), org=org)
            add('cuff_trim_' + nm, (c0 - .2, 15.6, -4.6), (c1 + .2, 16.8, 4.6), GOLD, trim, rot=(0, 0, ang), org=org)
        # flame crown: floating gold band with flame petals + halo spikes behind the head
        add('crown_band', (-4.8, 32.4, -4.8), (4.8, 33.8, 4.8), GOLD, trim)
        add('crown_gem', (-1, 32.6, -5.2), (1, 34.6, -4.6), (230, 40, 50), gemr)
        for k, (x, z, h, rz, rx) in enumerate(((0, -4.6, 5, 0, -8), (-3.2, -4, 4, 10, -6), (3.2, -4, 4, -10, -6), (-4.6, -1, 4.4, 16, 0), (4.6, -1, 4.4, -16, 0), (-4.6, 2.6, 3.8, 14, 6), (4.6, 2.6, 3.8, -14, 6), (0, 4.8, 4.2, 0, 8))):
            add('petal%d' % k, (x - .8, 33.8, z - .7), (x + .8, 33.8 + h, z + .7), FL_Y if k % 2 else GOLD_L, flame, rot=(rx, 0, rz), org=(x, 33.8, z))
        for k in range(9):
            import math
            a = (k - 4) * 19; h = 9 + (4 - abs(k - 4)) * 1.2
            x0 = 0; add('halo%d' % k, (-.8, 36, 5.6), (.8, 36 + h, 6.4), FL_O if k % 2 else FL_Y, flame, rot=(0, 0, a), org=(0, 31, 6))
    # flame wisps off both open palms (always)
    for sgn, nm in ((1, 'l'), (-1, 'r')):
        org = (sgn * 5.5, 22, 0); tip = rot_pt((sgn * 5.5, 22 - 14, 0), org, 135 * sgn)
        for k in range(4):
            add('wisp_%s%d' % (nm, k), (tip[0] - .9 + (k - 1.5) * 1.1, tip[1] + 1 + k * 1.6, -1), (tip[0] + .9 + (k - 1.5) * 1.1, tip[1] + 3.4 + k * 1.8, 1), FL_Y if k % 2 == 0 else FL_O, flame, rot=(0, 0, -135 * sgn * 0.0 + (k - 1.5) * 9), org=(tip[0] + (k - 1.5) * 1.1, tip[1] + 1, 0))
    # embers
    for k, (x, y, z) in enumerate(((-12, 36, 3), (13, 40, -3), (-15, 28, -5), (16, 30, 4), (-6, 44, 2), (7, 46, -2), (-18, 40, 0), (19, 44, 2), (-9, 20, 8), (11, 22, 9))):
        add('ember%d' % k, (x - .6, y, z - .6), (x + .6, y + 1.2, z + .6), FL_Y if k % 2 else FL_O, flame, rot=(20 * k, 30, 0), org=(x, y, z))
    return P

def build(name, armour):
    parts = build_model(armour)
    im = Image.new('RGBA', (S, S), (0, 0, 0, 0)); x = y = row = 0; els = []
    for n, f, t, c, pat, rot, org, hang, inf in parts:
        w, h, d = (max(1, int(round(t[i] - f[i]))) for i in (0, 1, 2))
        sw, sh = 2 * (w + d), d + h
        if x + sw > S: x, y, row = 0, y + row, 0
        assert y + sh <= S, 'sheet full at ' + n
        paint_cube(im, x, y, w, h, d, c, pat, None, hang, zlib.crc32(n.encode()) % 97)
        els.append(element(n, f, t, (x, y), inf, rot, org)); x += sw; row = max(row, sh)
    buf = io.BytesIO(); im.save(buf, 'PNG')
    return {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': name, 'resolution': {'width': S, 'height': S}, 'elements': els, 'outliner': [e['uuid'] for e in els],
            'textures': [{'path': '', 'name': name + '.png', 'id': '0', 'width': S, 'height': S, 'uv_width': S, 'uv_height': S, 'render_mode': 'default', 'visible': True, 'internal': True, 'saved': False,
                          'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}]}, im
if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha')
    for nm, arm in (('ember_v2_bare', False), ('ember_v2_armour', True)):
        m, sheet = build(nm, arm); json.dump(m, open(os.path.join(out, nm + '.bbmodel'), 'w')); sheet.save(os.path.join(out, nm + '_sheet.png')); print(nm, len(m['elements']), 'cubes')

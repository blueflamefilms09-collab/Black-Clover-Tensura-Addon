"""Cinder Sage (SSR mage): old sage, white beard, tied-back white hair, layered charcoal robes with glowing ember hems, hooded half-cloak, gnarled black staff with a floating ember.
Same format as tools/blockbench/gacha_characters.py tidecaller10 (player cubes + extra cubes on one 128x128 sheet). Written as .bbmodel by this script (rule-15 fallback).
Run: python3 tools/blockbench/gacha_new/cinder_sage.py"""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..')); sys.path.insert(0, os.path.join(HERE, '..', '..'))
import types
import gacha_characters as G
from gacha_characters import hsh
# load tools/gacha_art.py WITHOUT its import-time side effects (it re-saves the unlimited_gacha skill icon and writes skin pngs into src/)
_src = open(os.path.join(HERE, '..', '..', 'gacha_art.py')).read().split('# icon:')[0].replace("os.makedirs(BASE + '/entity/gacha', exist_ok=True)", "").replace("    im.save(BASE + '/entity/gacha/%s.png' % (out or '%s_%d' % (p, role)))\n", "")
A = types.ModuleType('gacha_art_nosave'); A.__file__ = os.path.join(HERE, '..', '..', 'gacha_art.py'); exec(_src, A.__dict__)

CHAR, CHAR_D, RED, REDD, GOLD, WHITE, BLACK, PAPER = (52, 48, 58), (34, 30, 40), (150, 38, 34), (96, 24, 28), (214, 170, 84), (236, 236, 244), (24, 20, 26), (214, 190, 140)
def ember(i, k):  # k 0 (hot tip) .. 1 (cool)
    return [(255, 226, 120), (255, 160, 50), (232, 84, 30), (150, 40, 24)][min(3, int(k * 4))]
def hem(n, cut=0.35, seed=1):
    """bottom n rows glow like burning cloth: yellow tip, orange, red, then charcoal; ragged burnt-away edge."""
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom') or j < fh - n: return None
        r = fh - 1 - j                      # 0 = last row
        if hsh(i, j, seed) < cut * (r + 1) / n * (0.5 if r else 1.0) and r < n - 1 and r < 2: return 'CUT'
        return ember(i, 1.0 - r / n)
    return p
def trimstrip(col, w=1):
    def p(f, i, j, fw, fh):
        if f in ('front', 'back') and abs(i - (fw - 1) / 2) < w: return col
        return None
    return p
def combo(*ps):
    def p(f, i, j, fw, fh):
        for q in ps:
            r = q(f, i, j, fw, fh)
            if r: return r
        return None
    return p
def runes(col):
    def p(f, i, j, fw, fh):
        if f in ('front', 'back') and 2 < j < fh - 4 and hsh(i, j, 9) < 0.07: return col
        return None
    return p

def build256(name, skin_im, extras, S=256):
    """G.build on a 256 sheet (the 128 sheet is too small for this many cubes); skin stays top-left 64x64, extra cubes are shelf-packed beside and below it."""
    import base64, io, uuid
    from PIL import Image
    im = Image.new('RGBA', (S, S), (0, 0, 0, 0)); im.paste(skin_im, (0, 0))
    x, y, row = 64, 0, 0
    els = [G.element(*p) for p in G.PLAYER]
    for n, f, t, col, pat, trim, hang, inf, rot, org in extras:
        w, h, d = (int(round(t[i] - f[i])) for i in (0, 1, 2)); sw, sh_ = 2 * (w + d), d + h
        if x + sw > S: x, y, row = (64 if y < 64 and False else 0), y + row, 0
        if y < 64 and x < 64: x = 64
        u, v = x, y; x += sw; row = max(row, sh_)
        G.paint_cube(im, u, v, w, h, d, col, pat, trim, hang); els.append(G.element(n, f, t, (u, v), inf, rot, org))
    buf = io.BytesIO(); im.save(buf, 'PNG')
    return {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': name, 'resolution': {'width': S, 'height': S}, 'elements': els, 'outliner': [e['uuid'] for e in els],
            'textures': [{'path': '', 'name': name + '.png', 'id': '0', 'width': S, 'height': S, 'uv_width': S, 'uv_height': S, 'render_mode': 'default', 'visible': True, 'internal': True, 'saved': False,
                          'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}]}, im

PURP, PURP_D, SKIN, BEAD = (112, 98, 128), (78, 66, 92), (226, 186, 152), (190, 30, 36)
def cracks(col, seed=1):
    """staggered glowing crack dashes on dark cloth"""
    def p(f, i, j, fw, fh):
        if f in ('front', 'back') and 1 < j < fh - 3 and (i + 2 * (j // 3)) % 5 == 0 and hsh(i, j, seed) < 0.75: return col
        return None
    return p
def band(col, rows_from_bottom):
    def p(f, i, j, fw, fh):
        if f in ('front', 'back', 'left', 'right') and fh - 1 - j == rows_from_bottom: return col
        return None
    return p
def cage(col):
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return col
        return None if (i % 2 and j % 2) else col
    return p
def glow(c1):
    return lambda f, i, j, fw, fh: c1 if 0 < i < fw - 1 and 0 < j < fh - 1 else None

def cinder_sage():
    U = 4   # torso lifted 4 so the figure is taller; robe/flares/legs stay on the ground
    pal = (CHAR, CHAR_D, GOLD, WHITE, (255, 170, 70))
    skin = A.skin('ssr', 2, out='cinder_sage_tmp', pal=pal, hood=False, acc=(150, 150, 165))
    def E(n, f, t, c, inf=0, rot=None, org=None, pat=None, trim=None, hang=0, up=True):
        d = U if up else 0
        f = (f[0], f[1] + d, f[2]); t = (t[0], t[1] + d, t[2])
        if org: org = (org[0], org[1] + d, org[2])
        return (n, f, t, c, pat, trim, hang, inf, rot, org)
    ex = [
        # --- hair: tied back, big ponytail, wind-blown loose strands, beard
        E('hair_tie', (-1.5, 27, 3.8), (1.5, 29, 5), RED),
        E('ponytail', (-2, 17, 4.5), (2, 28, 7), WHITE, 0, (16, 0, 0), (0, 28, 4.5), trim=(190, 190, 205), hang=2),
        E('ponytail_2', (-1.5, 11, 6), (1.5, 20, 8.6), (200, 200, 214), 0, (24, 0, 6), (0, 20, 6.5), trim=(170, 170, 188), hang=3),
        E('strand_1', (4.0, 30, -1), (5.0, 34, 1), WHITE, 0, (0, 0, -35), (4, 30, 0)),
        E('strand_2', (-5.0, 30, -2), (-4.0, 34, 0), (200, 200, 214), 0, (0, 0, 38), (-4, 30, -1)),
        E('strand_3', (-1, 32, 2), (1, 36.5, 3), WHITE, 0, (-45, 0, 10), (0, 32, 2)),
        E('strand_4', (2, 31.5, 3.5), (4, 33, 8.5), (190, 190, 205), 0, (0, 20, 0), (2, 32, 4)),
        E('strand_5', (-4.5, 31, -3.5), (-3.3, 35, -2.5), WHITE, 0, (20, 0, 50), (-3.2, 31, -3)),
        E('strand_6', (4.2, 26, 2), (5.2, 31, 4), (200, 200, 214), 0, (0, 0, -20), (4.7, 26, 3)),
        E('beard', (-2.5, 23.6, -4.8), (2.5, 27, -3.9), WHITE, 0.1, trim=(180, 180, 196)),
        E('beard_tip', (-1.5, 21, -4.9), (1.5, 24, -4.1), WHITE),
        # --- hood + collar
        E('hood_back', (-5.2, 25, 3.0), (5.2, 36.5, 6.2), CHAR_D, 0, (8, 0, 0), (0, 25, 3), trim=RED, pat=cracks((230, 110, 40), 11)),
        E('hood_side_l', (4.2, 24, -1), (6, 35, 4.4), CHAR_D, trim=RED), E('hood_side_r', (-6, 24, -1), (-4.2, 35, 4.4), CHAR_D, trim=RED),
        E('hood_top', (-4.6, 35.4, -0.5), (4.6, 37.2, 5.4), REDD, trim=GOLD),
        E('collar', (-5.6, 23, -3.4), (5.6, 26.5, 3.6), REDD, 0, None, None, trim=GOLD, pat=band(GOLD, 2)),
        # --- chest: layered inner robe, sash, red beads, belt
        E('torso_ext', (-4, 12, -2), (4, 16, 2), CHAR, 0.3, up=False, pat=cracks((255, 130, 50), 5)),
        E('inner', (-4.2, 12, -2.3), (4.2, 24, 2.3), PURP_D, 0.3, pat=combo(band(GOLD, 6), cracks((255, 130, 50), 12))),
        E('sash', (-4.8, 12.5, -2.9), (4.8, 24, 2.9), CHAR_D, 0, (0, 0, 0), None, pat=combo(lambda f, i, j, fw, fh: GOLD if f == 'front' and abs(i - fw * 0.3) < 0.8 else None, lambda f, i, j, fw, fh: (255, 150, 50) if f == 'front' and abs(i - fw * 0.7) < 0.4 and hsh(i, j, 2) < 0.4 else None)),
        E('belt', (-5, 11.2, -3), (5, 13.6, 3), BLACK, 0, trim=GOLD, pat=lambda f, i, j, fw, fh: GOLD if f == 'front' and 3 < i < 6 else None),
        E('belt_buckle', (-1.2, 11.5, -3.4), (1.2, 13.3, -2.9), GOLD),
    ] + [E('bead_%d' % k, (x - 0.5, y, -3.5), (x + 0.5, y + 1, -2.7), BEAD) for k, (x, y) in enumerate([(-3, 22.6), (-2.4, 21), (-1.6, 19.6), (-0.6, 18.5), (0.6, 18.2), (1.6, 18.8), (2.4, 19.8), (3, 21.2)])] + [
        # --- robe: wide staggered flares (ground-based), uneven torn edges
        E('robe_r', (-7.4, 0.3, -3.6), (0.2, 14, 3.6), CHAR, 0.05, (0, 0, -9), (-0.5, 14, 0), pat=combo(hem(4, 0.3, 2), band(GOLD, 5), cracks((255, 130, 50), 21)), up=False),
        E('robe_l', (-0.2, 0.3, -3.6), (7.4, 12, 3.6), PURP_D, 0.05, (0, 0, 11), (0.5, 12, 0), pat=combo(hem(4, 0.35, 3), band(GOLD, 5), cracks((255, 130, 50), 22)), up=False),
        E('wing_r', (-10, 0, -3), (-4.4, 9, 3), CHAR_D, 0, (0, 0, -16), (-4.4, 9, 0), pat=combo(hem(4, 0.55, 12), cracks((255, 120, 40), 23)), up=False),
        E('wing_l', (4.4, 0, -2.6), (11.5, 7, 3.4), CHAR, 0, (0, 0, 20), (4.4, 7, 0), pat=combo(hem(4, 0.6, 13), band(GOLD, 5)), up=False),
        E('overskirt', (-4.6, 0, -4.4), (4.6, 16, -3.4), PURP, 0, (-4, 0, 3), (0, 16, -3.6), pat=combo(hem(5, 0.45, 4), band(GOLD, 6), trimstrip(GOLD, 1), cracks((255, 130, 50), 24)), up=False),
        E('overskirt_2', (0.4, 0, -5.4), (7, 10, -4.4), CHAR_D, 0, (-8, 0, 9), (3.5, 10, -4.6), pat=combo(hem(4, 0.6, 14), band(GOLD, 5), cracks((255, 110, 40), 25)), up=False),
        E('train', (-6, 0, 3.4), (6, 25, 4.6), CHAR_D, 0.0, (-6, 0, 0), (0, 25, 3.8), pat=combo(hem(6, 0.5, 5), band(GOLD, 7), trimstrip((150, 40, 34), 1.4), cracks((255, 130, 50), 26)), up=False),
        E('back_layer', (-5.2, 4, 3.8), (5.2, 18, 5.2), PURP_D, 0, (-8, 0, 4), (0, 18, 4), pat=combo(hem(4, 0.55, 15), band(GOLD, 5), cracks((255, 120, 40), 27)), up=False),
        E('back_layer_2', (-6.4, 1, 4.4), (2.2, 11, 5.6), PURP, 0, (-10, 0, -8), (-2, 11, 5), pat=combo(hem(4, 0.6, 16), band(GOLD, 4)), up=False),
        E('back_belt_tail_l', (1, 4, 3.1), (2.6, 14, 4.0), RED, 0, (-6, 0, 5), (1.8, 14, 3.4), up=False), E('back_belt_tail_r', (-3, 3, 3.1), (-1.4, 13, 4.0), REDD, 0, (-6, 0, -5), (-2.2, 13, 3.4), up=False),
        E('back_tassel_l', (1.2, 1.6, 3.4), (2.4, 4.2, 4.4), GOLD, up=False), E('back_tassel_r', (-2.6, 0.8, 3.4), (-1.6, 3.6, 4.4), (150, 40, 34), up=False),
        # --- red-black half cloak draped on the right shoulder, long side cloak
        E('drape_r', (-10.4, 8, -3.8), (-4.2, 29.5, 4), REDD, 0, (0, 0, -7), (-4.5, 29.5, 0), pat=combo(hem(5, 0.5, 6), trimstrip(CHAR_D, 0.8), band(GOLD, 6)), up=False),
        E('drape_r2', (-11, 3, -2.8), (-8.4, 16, 3), CHAR_D, 0, (0, 0, -14), (-8.4, 16, 0), pat=combo(hem(5, 0.55, 17), cracks((255, 120, 40), 28)), up=False),
        E('shoulder_r', (-9, 27, -2.8), (-3.2, 30.2, 2.8), REDD, 0, (0, 0, -12), (-3.5, 28, 0), trim=GOLD),
        E('shoulder_l', (4, 27, -2.8), (9.4, 30.2, 2.8), CHAR_D, 0, (0, 0, 12), (4, 28, 0), trim=GOLD, pat=band(GOLD, 1)),
        # --- sleeves (rotated with the arms below)
        E('sleeve_r', (-8, 12, -2), (-4, 24, 2), CHAR, 0.6, pat=combo(hem(3, 0.3, 7), band(GOLD, 3))),
        E('sleeve_l', (4, 12, -2), (8, 24, 2), CHAR, 0.6, pat=combo(hem(3, 0.3, 8), band(GOLD, 3))),
        E('cuff_l', (4.2, 11.4, -2.6), (7.8, 14, 2.6), CHAR_D, 0.2, trim=(255, 150, 50), pat=band(GOLD, 2)),
        E('cuff_r', (-7.8, 11.4, -2.6), (-4.2, 14, 2.6), CHAR_D, 0.2, trim=(255, 150, 50), pat=band(GOLD, 2)),
        # --- boots
        E('leg_r', (-4, 0, -2), (0, 12, 2), CHAR_D, 0.25, up=False), E('leg_l', (0, 0, -2), (4, 12, 2), CHAR_D, 0.25, up=False),
        E('boot_r', (-4, 0, -2.6), (0, 7, 2), BLACK, 0.6, trim=(70, 50, 40), up=False), E('boot_l', (0, 0, -2.6), (4, 7, 2), BLACK, 0.6, trim=(70, 50, 40), up=False),
        # --- book (dark cover, gold edge) and lantern (cage, bright core, chain)
        E('book', (3.2, 8, -4.4), (7.4, 16, -2.4), (62, 30, 34), 0, (0, 0, -8), (5, 16, -3), trim=GOLD, pat=lambda f, i, j, fw, fh: GOLD if (i in (0, fw - 1) or j in (0, fh - 1)) and f in ('front', 'back') else None),
        E('book_page', (3.6, 8.6, -4.6), (6.9, 15.4, -4.1), PAPER),
        E('lantern_chain', (-0.4, 9.2, -3.4), (0.4, 12.6, -2.8), GOLD),
        E('lantern_cap', (-1.6, 8.2, -4.6), (1.6, 9.4, -1.6), GOLD),
        E('lantern', (-1.5, 4.4, -4.4), (1.5, 8.2, -1.8), (190, 120, 40), 0, pat=cage(GOLD)),
        E('lantern_core', (-0.8, 5.2, -3.7), (0.8, 7.4, -2.5), (255, 238, 150), 0.1, pat=glow((255, 250, 200))),
        E('lantern_base', (-1.2, 3.6, -4.2), (1.2, 4.6, -2.2), GOLD),
        E('tassel', (-0.6, 1.2, -4), (0.6, 3.6, -3.4), (150, 32, 32)),
        # --- gnarled staff in the right hand: thick 2x2 knotted shaft, forked claw crown with a big ember
        E('staff_1', (-7, 0, -10.5), (-5, 14, -8.5), BLACK, 0, (0, 0, 1.2), (-6, 0, -9.5), trim=(70, 56, 66), up=False),
        E('staff_2', (-7.3, 13.5, -10.8), (-5.1, 27, -8.6), (30, 24, 32), 0, (0, 0, -1.6), (-6.2, 13.5, -9.7), trim=(70, 56, 66), up=False),
        E('staff_3', (-6.9, 26.5, -10.6), (-4.9, 39, -8.6), BLACK, 0, (0, 0, 1.8), (-5.9, 26.5, -9.6), trim=(70, 56, 66), up=False),
        E('knot_1', (-7.9, 8, -11.4), (-4.6, 11, -7.8), (40, 32, 42), 0, up=False), E('knot_2', (-8, 21, -11.6), (-4.4, 24.2, -7.8), (40, 32, 42), 0, up=False),
        E('knot_3', (-7.6, 31, -11.2), (-4.4, 33.8, -8), (40, 32, 42), 0, up=False),
        E('branch_a', (-9.6, 28, -10.6), (-7.4, 30, -9), (40, 32, 42), 0, (0, 0, 40), (-7.6, 28, -9.8), up=False),
        E('branch_b', (-4.6, 18, -10.5), (-2.6, 20, -9), (40, 32, 42), 0, (0, 0, -40), (-4.6, 18, -9.8), up=False),
        E('hand_r', (-7.8, 16.6, -11.4), (-4.2, 20.2, -7.6), SKIN, 0.1, up=False, trim=(190, 150, 120)),
        E('glove_r', (-7.6, 15.6, -11.2), (-4.4, 16.8, -7.8), RED, 0.1, up=False),
        E('crown_ring', (-8, 38.6, -12), (-4, 41, -8), (50, 40, 52), 0.2, up=False, trim=(255, 150, 50)),
        E('prong_a', (-9.2, 40, -11.6), (-7.6, 47.5, -10), BLACK, 0, (0, 0, 14), (-7.8, 40, -10.8), up=False, trim=(255, 150, 50)),
        E('prong_b', (-4.4, 40, -11.6), (-2.8, 47.5, -10), BLACK, 0, (0, 0, -14), (-4.2, 40, -10.8), up=False, trim=(255, 150, 50)),
        E('prong_c', (-7.8, 40, -13.4), (-6.2, 47, -11.8), BLACK, 0, (-14, 0, 0), (-7, 40, -12.2), up=False, trim=(255, 150, 50)),
        E('prong_d', (-6, 40, -8.2), (-4.4, 46.5, -6.6), BLACK, 0, (14, 0, 0), (-5.2, 40, -7.6), up=False, trim=(255, 150, 50)),
        E('prong_e', (-8.6, 45, -11.4), (-7.4, 49, -10.2), (60, 40, 40), 0, (0, 0, -22), (-8, 45, -10.8), up=False, trim=(255, 200, 80)),
        E('prong_f', (-4.8, 45, -11.4), (-3.6, 49, -10.2), (60, 40, 40), 0, (0, 0, 22), (-4.2, 45, -10.8), up=False, trim=(255, 200, 80)),
        E('ember_core', (-8.2, 41.5, -12), (-4.2, 45.5, -8), (255, 200, 80), 0, up=False, pat=glow((255, 245, 170))),
        E('ember_halo', (-9, 40.8, -12.8), (-3.4, 46.4, -7.2), (255, 110, 30), 0.0, (0, 45, 0), (-6.2, 43.6, -10), up=False, pat=lambda f, i, j, fw, fh: None if (i + j) % 2 else 'CUT'),
        E('ember_halo2', (-9.6, 40, -13.4), (-2.8, 47, -6.6), (255, 170, 60), 0.0, (30, 0, 30), (-6.2, 43.6, -10), up=False, pat=lambda f, i, j, fw, fh: None if (i * 2 + j) % 3 else 'CUT'),
        # --- outstretched open left hand (arm rotated below) with ember sparks
        E('palm_l', (4.2, 22.8, -16), (7.8, 24.4, -12), SKIN, 0.1, up=False, trim=(196, 156, 124)),
        E('finger_1', (4.2, 22.9, -19.4), (5.2, 24.1, -16), SKIN, 0, up=False), E('finger_2', (5.4, 22.9, -20), (6.4, 24.1, -16), SKIN, 0, up=False), E('finger_3', (6.6, 22.9, -19.4), (7.6, 24.1, -16), SKIN, 0, up=False),
        E('thumb', (7.6, 22.9, -17.4), (9.8, 24.1, -15), SKIN, 0, (0, 30, 0), (7.6, 23.5, -15.5), up=False),
        E('hand_spark_a', (4, 26, -19), (5, 27, -18), (255, 200, 70), up=False), E('hand_spark_b', (8, 25, -21), (9, 26, -20), (255, 140, 50), up=False), E('hand_spark_c', (6, 28.4, -16.6), (7, 29.4, -15.6), (255, 230, 120), up=False),
        E('hand_spark_d', (2.4, 22, -21.5), (3.4, 23, -20.5), (255, 110, 40), up=False), E('hand_spark_e', (9.6, 28, -17.4), (10.4, 28.8, -16.6), (255, 190, 70), up=False),
        # --- ember motes, hem flames and burning pages around the figure
    ]
    motes = [(-13, 20, -4, 1.2), (12, 17, 3, 1), (-12, 33, 4, 1), (11, 31, -1, 1.2), (-3, 50, -6, 1), (-12, 45, -9, 1), (-1, 44, -13, 1.2), (13, 9, -5, 1), (-14, 6, -1, 1.2), (9, 38, 5, 1),
             (14, 24, -9, 1), (-6, 22, 10, 1), (7, 15, 9, 1.2), (-12, 12, 7, 1), (2, 34, -12, 1)]
    for k, (x, y, z, sz) in enumerate(motes):
        ex.append(E('mote_%d' % k, (x, y, z), (x + sz, y + sz, z + sz), [(255, 210, 90), (255, 150, 50), (255, 230, 140)][k % 3], up=False))
    for k, (x, z, h, rz, rx) in enumerate([(-7, -5, 4, -8, 6), (-2, -6, 3, 4, 8), (4, -6, 4, 6, 4), (9, -2, 3, 18, 0), (10, 3, 3.5, 14, -4), (5, 8, 4, 8, -8), (-4, 8, 3.5, -6, -8), (-10, 4, 3, -18, 0), (-10, -2, 4, -16, 4)]):
        ex.append(E('flame_%d' % k, (x - 1.1, 0.5, z - 1.1), (x + 1.1, 0.5 + h, z + 1.1), (255, 150, 50), 0, (rx, 0, rz), (x, 0.5, z), up=False, pat=lambda f, i, j, fw, fh: ((255, 236, 140) if j > fh * 0.55 else (255, 120, 40)) if hsh(i, j, 31) > 0.12 else 'CUT'))
    for k, (x, y, z, ry, rz) in enumerate([(-13, 26, -6, 30, 20), (12, 13, -5, -20, -35), (-11, 38, 4, 50, 10), (13, 34, 1, -30, 25), (-5, 54, -3, 15, -15), (3, 40, -14, 20, 30)]):
        ex.append(E('page_%d' % k, (x, y, z), (x + 3.2, y + 0.5, z + 2.6), PAPER, 0, (0, ry, rz), (x + 1.6, y, z + 1.3), up=False, pat=combo(lambda f, i, j, fw, fh: (255, 140, 40) if (i in (0, fw - 1) or j in (0, fh - 1)) and f != 'front' else None, lambda f, i, j, fw, fh: (120, 90, 70) if f in ('top', 'bottom') and j % 2 == 0 and 0 < i < fw - 1 else None)))
    m, im = build256('cinder_sage', skin, ex)
    # lift head/torso, pose the arms: right arm forward gripping the staff, left arm out with an open palm
    for e in m['elements']:
        n = e['name']
        if n in ('head', 'body', 'jacket', 'right_arm', 'right_sleeve', 'left_arm', 'left_sleeve'):
            for k in ('from', 'to'): e[k][1] += U
        if n in ('right_arm', 'right_sleeve', 'sleeve_r', 'cuff_r'): e['rotation'] = [58, 0, 0]; e['origin'] = [-6, 22 + U, 0]
        if n in ('left_arm', 'left_sleeve', 'sleeve_l', 'cuff_l'): e['rotation'] = [84, 0, 0]; e['origin'] = [6, 22 + U, 0]
    return m, im

if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha'); os.makedirs(out, exist_ok=True)
    model, sheet = cinder_sage()
    json.dump(model, open(os.path.join(out, 'cinder_sage.bbmodel'), 'w')); sheet.save(os.path.join(out, 'cinder_sage_sheet.png'))
    print('wrote cinder_sage', len(model['elements']), 'cubes')

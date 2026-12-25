"""Wavecaller Adept v11 (SR, water mage): fine-tune of the existing tidecaller10 look. KEEPS the face/skin, hat, navy robe, teal tabard and coral wing pads (same x9_* pieces and hand-drawn pixels);
ADDS what the card has and v10 lacked: long pale-blue hair and side locks, coral branches on hat and shoulders, pearl strings and a shell clasp, red tassels, wide white trousers,
the open-hand pose (right hand reaching out, palm open) and a cube-built coral-gold trident held in the left hand. Own cubes and pixels. tidecaller10 stays untouched (rule 2).
Rule 15 fallback: script-written .bbmodel, previews rendered in real web Blockbench. Run: python3 tools/blockbench/gacha_new/wavecaller_v11.py"""
import base64, io, json, os, sys, uuid
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [os.path.join(HERE, '..'), os.path.join(HERE, '..', '..')]
import gacha_characters as C
import gacha_art as A
from gacha_characters import hsh
NAVY, TEAL, CORAL, BLACK = (22, 40, 86), (30, 120, 150), (244, 99, 53), (26, 26, 34)
WHITE, WHITE_D, HAIR, HAIR_D, HAIR_L = (236, 242, 248), (176, 192, 214), (170, 206, 234), (112, 156, 204), (226, 244, 255)
GOLD, GOLD_L, GOLD_D, RED, PEARL, SHELL = (232, 184, 76), (255, 232, 150), (150, 104, 36), (200, 40, 40), (250, 250, 255), (250, 214, 214)
CORAL_D, CORAL_L = (191, 44, 11), (255, 150, 110)
def E(n, f, t, c, pat=None, inf=0, rot=None, org=None, hang=0): return (n, f, t, c, pat, None, hang, inf, rot, org)
def hair(seed):
    def p(f, i, j, fw, fh):
        c = (HAIR_L, HAIR, HAIR_D, HAIR)[(i + seed) % 4]
        if f not in ('top', 'bottom') and j > fh - 4 and hsh(i, j, seed) < .3 * (j - fh + 5): return 'CUT'
        return c
    return p
def coral(f, i, j, fw, fh): return CORAL_L if (i + j) % 4 == 0 else (CORAL_D if (i + j) % 4 == 2 else CORAL)
def gold(f, i, j, fw, fh): return GOLD_L if (i + j) % 3 == 0 else (GOLD_D if j == fh - 1 else GOLD)
def pants(f, i, j, fw, fh):
    if f not in ('top', 'bottom') and j > fh - 3 and hsh(i, j, 4) < .25: return 'CUT'
    return WHITE_D if (i % 4 == 0 and f not in ('top', 'bottom')) else WHITE
def solid(c): return lambda f, i, j, fw, fh: c
def wave(f, i, j, fw, fh): return (255, 255, 255) if (i + j) % 5 == 0 else (80, 230, 255) if (i * 2 + j) % 3 == 0 else TEAL

def tide11():
    pal = ((30, 120, 150), (22, 40, 82), (232, 240, 246), (46, 74, 112), (80, 230, 255))
    skin = A.skin('sr', 1, out='tidecaller', pal=pal, hood=False, acc=(255, 214, 120))
    X = []
    ex = lambda *a, **k: X.append(E(*a, **k))
    # ---- kept from v10 (same names so the hand-drawn pixels still apply)
    for n, f, t, c, inf, rot, org in (
        ('x9_brim', (-8, 29, -8), (8, 30, 8), NAVY, 0, (5, 0, 0), (0, 29.6, 0)), ('x9_crown', (-4.5, 29.5, -4.5), (4.5, 34.5, 4.5), NAVY, 0.25, None, None),
        ('x9_cone', (-2.5, 34.5, -2.5), (2.5, 42.5, 2.5), NAVY, 0.25, (-17.5, 0, 0), (0, 34.5, -2)), ('x9_inner', (-4, 12, -2), (4, 24, 2), NAVY, 0.51, None, None),
        ('x9_chest', (-5, 13, -3), (5, 25, 3), NAVY, 0, None, None), ('x9_tabard', (-2.5, 2, -3.2), (2.5, 23, -3.2), TEAL, 0, None, None),
        ('x9_sleeve_r', (-8, 12, -2), (-4, 24, 2), NAVY, 0.4, (0, 0, -100), (-6, 22, 0)), ('x9_sleeve_l', (4, 12, -2), (8, 24, 2), NAVY, 0.4, (0, 0, 25), (6, 22, 0)),
        ('x9_wing_r2', (-11.75, 21, -2.5), (-4.75, 24, 2.5), CORAL, 0, (0, 0, -27.5), (-4.75, 23, 0.5)), ('x9_wing_l2', (4.75, 21, -2.5), (11.75, 24, 2.5), CORAL, 0, (0, 0, 27.5), (4.75, 23, 0.5)),
        ('x9_skirt_r', (-4.5, 2, -2.5), (0.5, 14, 2.5), NAVY, 0.05, (0, 0, -9), (-0.5, 14, 0.5)), ('x9_skirt_l', (-0.5, 2, -2.5), (4.5, 14, 2.5), NAVY, 0.05, (0, 0, 9), (0.5, 14, 0.5)),
        ('x9_boot_r', (-4, 0, -2), (0, 7, 2), BLACK, 0.6, None, None), ('x9_boot_l', (0, 0, -2), (4, 7, 2), BLACK, 0.6, None, None)):
        ex(n, f, t, c, None, inf, rot, org)
    # ---- NEW: wide white trousers (replace v10's teal leg cubes visually; the base player legs stay underneath)
    ex('v_pants_r', (-4.2, 5, -2.2), (0.1, 13, 2.2), WHITE, pants, 0.85); ex('v_pants_l', (-0.1, 5, -2.2), (4.2, 13, 2.2), WHITE, pants, 0.85)
    ex('v_cuff_r', (-4, 5.4, -2.4), (0, 7, 2.4), TEAL, wave, 0.7); ex('v_cuff_l', (0, 5.4, -2.4), (4, 7, 2.4), TEAL, wave, 0.7)
    # ---- NEW: long pale-blue hair (back mass + two front locks), under the hat
    ex('v_hair_back', (-4.6, 13, 2.4), (4.6, 29.4, 4.6), HAIR, hair(1)); ex('v_hair_back2', (-3.6, 6, 4.4), (3.6, 20, 5.6), HAIR_D, hair(2))
    ex('v_lock_l', (4.1, 19, -3.4), (5.3, 30, 3), HAIR, hair(3)); ex('v_lock_r', (-5.3, 19, -3.4), (-4.1, 30, 3), HAIR, hair(4))
    ex('v_fringe_l', (0.4, 28.6, -4.6), (4.4, 30.6, -3.9), HAIR_L, hair(5)); ex('v_fringe_r', (-4.4, 28.6, -4.6), (-0.4, 30.6, -3.9), HAIR_L, hair(6))
    # ---- NEW: coral branches on the hat and both shoulder pads (3 tapered rotated cubes each), pearls and a shell on the hat
    def branch(tag, x, y, z, base_rot, s=1.0):
        for k, (dx, h, rz, rx) in enumerate(((0, 4.6, 0, 0), (-1.4, 3.6, -28, 0), (1.5, 3.2, 30, 8))):
            ex('v_coral_%s%d' % (tag, k), (x + dx * s - .55, y, z - .55), (x + dx * s + .55, y + h * s, z + .55), CORAL, coral, 0, (base_rot[0] + rx, 0, base_rot[2] + rz), (x + dx * s, y, z))
    branch('hat', -5.5, 30, -3, (0, 0, 20)); branch('shl_r', -8, 24, -.5, (0, 0, -10), 0.9); branch('shl_l', 8, 24, -.5, (0, 0, 10), 0.9)
    ex('v_hat_shell', (1, 29.8, -8.4), (4, 31.6, -7.6), SHELL, solid(SHELL)); ex('v_hat_pearl', (4.4, 30, -8), (5.6, 31.2, -6.8), PEARL, solid(PEARL))
    # ---- NEW: pearl strings across the chest (two diagonal rows of 1-cube pearls), shell clasp belt, tassels
    for k in range(6):
        ex('v_pearlL%d' % k, (-3.4 + k * .35 - .6, 23 - k * 1.5, -3.5), (-3.4 + k * .35 + .6, 24.2 - k * 1.5, -2.9), PEARL, solid(PEARL))
        ex('v_pearlR%d' % k, (3.4 - k * .35 - .6, 23 - k * 1.5, -3.5), (3.4 - k * .35 + .6, 24.2 - k * 1.5, -2.9), PEARL, solid(PEARL))
    ex('v_belt', (-5.1, 13.2, -3.1), (5.1, 15.4, 3.1), CORAL_D, gold if False else coral)
    ex('v_belt_band', (-5.2, 14.9, -3.2), (5.2, 15.6, 3.2), GOLD, gold)
    ex('v_shell', (-1.6, 13.2, -3.7), (1.6, 16, -3.1), SHELL, solid(SHELL)); ex('v_shell_gem', (-.6, 14, -3.9), (.6, 15.2, -3.6), (80, 230, 255), solid((80, 230, 255)))
    for k, (x, y, h) in enumerate(((-3.5, 6, 6.5), (3.5, 6, 6.5), (-6, 22, 3), (6.5, 6.5, 5))):
        if k < 2: ex('v_tassel%d' % k, (x - .5, y + 2, -3.4), (x + .5, y + h, -2.8), RED, solid(RED))
        if k < 2: ex('v_tassel_knot%d' % k, (x - .8, y + h, -3.5), (x + .8, y + h + 1, -2.6), GOLD, gold)
    # ---- NEW: cube trident in the left hand (grip at the hand, gold head with two barbed outer tines, wave gems, coral wrap)
    SX, SZ = 11.6, -0.5
    ex('v_shaft', (SX - .7, -4, SZ - .7), (SX + .7, 30, SZ + .7), (24, 46, 112), solid((24, 46, 112)))
    ex('v_grip', (SX - .95, 11, SZ - .95), (SX + .95, 17, SZ + .95), CORAL, coral)
    for k, y in enumerate((10.6, 17, 29)): ex('v_ring%d' % k, (SX - 1.2, y, SZ - 1.2), (SX + 1.2, y + .8, SZ + 1.2), GOLD, gold)
    ex('v_cross', (SX - 3.6, 30, SZ - .8), (SX + 3.6, 31.4, SZ + .8), GOLD, gold)
    ex('v_tine_m', (SX - .7, 31.4, SZ - .7), (SX + .7, 39, SZ + .7), GOLD_L, gold); ex('v_tip_m', (SX - .4, 39, SZ - .4), (SX + .4, 41, SZ + .4), GOLD_L, gold)
    for sgn in (1, -1):
        ex('v_tine_%d' % sgn, (SX + sgn * 3.6 - .65, 31.4, SZ - .65), (SX + sgn * 3.6 + .65, 37, SZ + .65), GOLD, gold)
        ex('v_barb_%d' % sgn, (SX + sgn * 3.6 - .5 + sgn * .6, 36, SZ - .5), (SX + sgn * 3.6 + .5 + sgn * .6, 38.4, SZ + .5), GOLD_L, gold, 0, (0, 0, sgn * -20), (SX + sgn * 3.6, 36, SZ))
    ex('v_gem', (SX - 1, 32, SZ - 1.1), (SX + 1, 34.4, SZ + 1.1), (80, 230, 255), wave)
    ex('v_pommel', (SX - 1, -5.6, SZ - 1), (SX + 1, -4, SZ + 1), GOLD, gold)
    # base player model with the pose applied (right arm out/up with open palm; left arm bent forward holding the trident); 256x256 sheet so the extra cubes fit
    pose = {'right_arm': ((0, 0, -100), (-6, 22, 0)), 'right_sleeve': ((0, 0, -100), (-6, 22, 0)), 'left_arm': ((0, 0, 25), (6, 22, 0)), 'left_sleeve': ((0, 0, 25), (6, 22, 0))}
    return build256('wavecaller_v11', skin, X, pose)

def build256(name, skin_im, extras, pose):
    S = 256
    im = Image.new('RGBA', (S, S), (0, 0, 0, 0)); im.paste(skin_im, (0, 0)); x, y, row = 64, 0, 0
    els = []
    for n, f, t, uv, inf in C.PLAYER:
        rot, org = pose.get(n, (None, None)); els.append(C.element(n, f, t, uv, inf, rot, org))
    for n, f, t, col, pat, trim, hang, inf, rot, org in extras:
        w, h, d = (max(1, int(round(t[i] - f[i]))) for i in (0, 1, 2))
        sw, sh = 2 * (w + d), d + h
        if x + sw > S: x, y, row = (64 if y < 64 else 0), y + row, 0
        if y < 64 and x < 64: x = 64
        assert y + sh <= S, 'sheet full at ' + n
        C.paint_cube(im, x, y, w, h, d, col, pat, trim, hang); C.hand_overlay(im, x, y, w, h, d, n)
        els.append(C.element(n, f, t, (x, y), inf, rot, org)); x += sw; row = max(row, sh)
    buf = io.BytesIO(); im.save(buf, 'PNG')
    return {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': name, 'resolution': {'width': S, 'height': S}, 'elements': els, 'outliner': [e['uuid'] for e in els],
            'textures': [{'path': '', 'name': name + '.png', 'id': '0', 'width': S, 'height': S, 'uv_width': S, 'uv_height': S, 'render_mode': 'default', 'visible': True, 'internal': True, 'saved': False,
                          'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}]}, im
if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha'); m, sh = tide11()
    json.dump(m, open(os.path.join(out, 'wavecaller_v11.bbmodel'), 'w')); sh.save(os.path.join(out, 'wavecaller_v11_sheet.png')); print(len(m['elements']), 'cubes')

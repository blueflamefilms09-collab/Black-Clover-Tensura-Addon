"""Crimson Sovereign (SUR warrior): regal dark-haired warlord, black armour trimmed crimson + gold, long blood-red cape, great crimson-edged sword on the shoulder,
crown of thin blades, glowing red eyes, long black gloves. Player cubes + extra cubes on one 256x256 sheet (skin top-left 64x64).
The .bbmodel is written by this script (rule-15 fallback), not hand-modelled in the app. The signature sword is also modelled in Blender: tools/blender/gacha_crimson_sovereign_prop.py.
Run: python3 tools/blockbench/gacha_new/crimson_sovereign.py"""
import json, math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); BB = os.path.join(HERE, '..')
sys.path.insert(0, BB); sys.path.insert(0, os.path.join(BB, '..')); sys.path.insert(0, HERE)
import gacha_characters as G
import gacha_art as A
from cinder_sage import build256
def dirrot(d):   # euler that sends a cube's +y axis onto direction d
    n = math.sqrt(sum(v * v for v in d)) or 1; d = [v / n for v in d]
    return (math.degrees(math.asin(max(-1, min(1, d[2])))), 0, math.degrees(math.atan2(-d[0], d[1])))

BLACK, BLACK_L, BLACK_D = (30, 28, 36), (52, 48, 60), (18, 16, 22)
GOLD, GOLD_D, GOLD_L = (226, 176, 76), (160, 112, 38), (255, 228, 140)
RED, RED_D, RED_L = (176, 26, 40), (110, 12, 26), (226, 56, 60)
FUR, HAIR = (58, 50, 54), (22, 14, 20)
HAIR_M, HAIR_R, HAIR_HI = (46, 26, 34), (98, 36, 46), (96, 60, 62)
FUR_L, FUR_M, FUR_D = (226, 222, 224), (176, 170, 176), (140, 134, 142)
E = lambda n, f, t, c, inf=0, rot=None, org=None, pat=None, trim=None, hang=0: (n, f, t, c, pat, trim, hang, inf, rot, org)

def edge(c):
    return lambda f, i, j, fw, fh: c if f in ('front', 'back') and (i == 0 or i == fw - 1) else None
def gold_cross(f, i, j, fw, fh):          # gold sword-cross ornament on a red tabard front, plus a gold side border
    if f != 'front': return None
    cx = fw // 2 - (1 if fw % 2 == 0 else 0)
    if i in (cx, cx + (1 if fw % 2 == 0 else 0)) and 2 <= j <= fh - 4: return GOLD
    if i == 0 or i == fw - 1: return GOLD_D
    if j == fh - 2: return GOLD
    return None
def cape_pat(f, i, j, fw, fh):            # gold filigree on BOTH faces of the cape: edge line, spine, down-pointing chevron scrolls, hem line
    if f not in ('front', 'back'): return None
    cx = fw // 2
    if i == 0 or i == fw - 1: return GOLD_D
    if j == fh - 2 and fh > 4: return GOLD
    if i == cx or i == cx - 1 and fw % 2 == 0: return GOLD
    if abs(i - cx) <= 6 and (abs(i - cx) + j) % 6 == 0: return GOLD_D if (i + j) % 2 else GOLD
    if (i * 2 + j) % 11 == 0 and j > 2: return GOLD_D
    return None
def cuirass(f, i, j, fw, fh):             # black plate: thin gold rim, a V swag of chain (the diagonal chain line), a few gold studs
    if f == 'front':
        c = fw // 2
        if i == 0 or i == fw - 1: return BLACK_L
        k = min(i, fw - 1 - i)                                   # distance from the nearest side
        if j == k + 1: return GOLD                              # the chain, shoulder -> centre (the only big gold on the torso)
        if i in (c, c - 1) and j > k + 1: return BLACK_L
        if (i + j) % 4 == 0 and j > k + 2: return BLACK_L
    return None
def spikes(f, i, j, fw, fh): return GOLD_D if f in ('front', 'back') and (i + j) % 4 == 0 else None
def blade_pat(f, i, j, fw, fh):           # blood-red blade, near-black edges, bright fuller line
    if f in ('front', 'back'):
        if j == 0 or j == fh - 1: return BLACK_D
        if j == fh // 2 or (fh > 3 and j == fh // 2 - 1): return RED_L if i % 9 else RED
    if f in ('top', 'bottom'): return BLACK_D
    return None
def hair_pat(f, i, j, fw, fh):            # strands + windswept highlights + dark-red tips
    if f not in ('front', 'back', 'left', 'right'): return None
    if fh > 8 and j >= fh - 4 and i % 2 == 0: return HAIR_R
    if i % 3 == 1 and j % 5 in (1, 2): return HAIR_M
    if i % 4 == 0 and j % 7 == 3: return HAIR_HI
    return None
def fur_pat(f, i, j, fw, fh): return FUR_M if (i * 3 + j * 5) % 5 < 2 else (FUR_D if (i + j) % 7 == 0 else None)

def limb(name, a, b, w, d, col, pat=None, trim=None, ov=0.5):
    """cube of w x |ab| x d whose long axis runs from point a to point b (rotated about its own centre)"""
    dv = [b[k] - a[k] for k in range(3)]; ln = math.sqrt(sum(v * v for v in dv)) + ov; c = [(a[k] + b[k]) / 2 for k in range(3)]
    return E(name, (c[0] - w / 2, c[1] - ln / 2, c[2] - d / 2), (c[0] + w / 2, c[1] + ln / 2, c[2] + d / 2), col, 0, dirrot(dv), tuple(c), pat, trim)

def paint_face(skin):
    """face on the skin sheet (front of the head = 8,8 8x8): fringe, brow line, calm red eyes with a lid line, nose shadow, dark smirking mouth, jaw shadow"""
    P = lambda x, y, c: skin.putpixel((8 + x, 8 + y), c + (255,))
    SK, SK_D, SK_DD = (216, 178, 156), (182, 140, 126), (146, 104, 100)
    for j in range(3, 8):
        for i in range(8): P(i, j, SK)
    for i in (0, 7):                                           # side locks framing the face
        for j in range(3, 7): P(i, j, HAIR)
    for i in (1, 2, 5, 6): P(i, 3, (30, 18, 26))               # brow line (hair-dark)
    P(1, 3, (22, 12, 18)); P(6, 3, (22, 12, 18)); P(2, 3, SK_D); P(5, 3, SK_D)   # brows tilt: outer dark, inner lighter
    for i in (1, 2, 5, 6): P(i, 4, (34, 18, 26))               # upper lid / lashes
    P(2, 5, (255, 40, 52)); P(1, 5, (60, 30, 40)); P(5, 5, (255, 40, 52)); P(6, 5, (60, 30, 40))   # red eyes
    P(1, 6, SK_D); P(2, 6, SK_D); P(5, 6, SK_D); P(6, 6, SK_D)   # face-shadow row under the eyes
    P(3, 6, SK_DD); P(4, 6, SK_D)                              # nose shadow
    P(3, 7, (110, 34, 48)); P(4, 7, (110, 34, 48)); P(5, 7, (92, 26, 40)); P(2, 7, SK_D)   # dark mouth, smirk hooks up on the right
    P(6, 6, (120, 54, 60)) if False else None
    for i in (0, 7): P(i, 7, SK_D)

def crimson():
    pal = (BLACK, BLACK_D, GOLD, HAIR, (255, 40, 50))
    skin = A.skin('sur', 0, out='crimson_sovereign', pal=pal, hood=False, acc=GOLD)
    paint_face(skin)
    x = [
        # --- hair: long, windswept, layered tufts with strands, highlights and a dark-red gradient
        E('hair_back', (-4.6, 10, 3.9), (4.6, 31.5, 5.4), HAIR, 0, None, None, hair_pat),
        E('hair_back2', (-3.8, 6, 5.3), (3.8, 28, 6.4), HAIR_M, 0, None, None, hair_pat, None, 3),
        E('hair_r', (-5.3, 18, -2), (-4.2, 31.4, 4.5), HAIR, 0, None, None, hair_pat), E('hair_l', (4.2, 18, -2), (5.3, 31.4, 4.5), HAIR, 0, None, None, hair_pat),
        E('lock_r', (-4.4, 17, -4.3), (-3, 27, -3.5), HAIR, 0, None, None, hair_pat, None, 4), E('lock_l', (3, 17, -4.3), (4.4, 27, -3.5), HAIR, 0, None, None, hair_pat, None, 4),
        E('fringe', (-4.3, 28.4, -4.6), (4.3, 31.5, -4.1), HAIR, 0, None, None, hair_pat, None, 2),
        E('tuft_l1', (4.4, 12, 3.6), (7.4, 26, 5.0), HAIR_M, 0, (0, 0, 14), (5, 27, 4.3), hair_pat, None, 4),
        E('tuft_l2', (5.0, 8, 4.8), (8.2, 21, 6.0), HAIR, 0, (0, 0, 22), (5, 26, 5.4), hair_pat, None, 5),
        E('tuft_r1', (-7.0, 14, 3.6), (-4.4, 26, 5.0), HAIR_M, 0, (0, 0, -10), (-5, 27, 4.3), hair_pat, None, 4),
        # --- crown: a thin thorn circlet lying flat on the brow, 9 slim spikes
        E('crown_band', (-4.55, 32, -4.55), (4.55, 32.8, 4.55), BLACK, 0, None, None, None, GOLD),
    ]
    for k, h in enumerate([3.4, 2.4, 2.0, 2.6, 2.0, 2.4, 2.0, 2.2, 2.4]):
        a = math.radians(-90 + k * (360 / 9)); px, pz = 4.3 * math.cos(a), 4.3 * math.sin(a)
        x.append(E('crown_%d' % k, (px - 0.35, 32.8, pz - 0.35), (px + 0.35, 32.8 + h, pz + 0.35), GOLD if k % 2 else GOLD_D, 0, (math.sin(a) * 14, 0, math.cos(a) * -14), (px, 32.8, pz), None, GOLD))
    x += [
        # --- fur collar (light grey ring, clearly visible) and gorget
        E('collar', (-7.2, 21.6, -4.4), (7.2, 24.0, 4.4), FUR_L, 0.0, None, None, fur_pat),
        E('collar_r', (-10.8, 25.0, -4.0), (-5.6, 27.0, 4.0), FUR_L, 0.0, (0, 0, -8), (-6, 25, 0), fur_pat), E('collar_l', (5.6, 25.0, -4.0), (10.8, 27.0, 4.0), FUR_L, 0.0, (0, 0, 8), (6, 25, 0), fur_pat),
        E('gorget', (-3.2, 23.8, -3.2), (3.2, 25.2, 3.2), BLACK, 0, None, None, None, GOLD),
        # --- cuirass (black), belt, tabard, tassets
        E('cuirass', (-5, 13.4, -3), (5, 23.8, 3), BLACK, 0, None, None, cuirass, None),
        E('belly', (-4.4, 12.4, -3.3), (4.4, 14, 3.3), BLACK_L, 0, None, None, None, None),
        E('belt', (-5.1, 10.6, -3.2), (5.1, 12.8, 3.2), BLACK_D, 0, None, None, None, None),
        E('buckle', (-1.4, 10.8, -3.9), (1.4, 12.6, -3.2), GOLD, 0, None, None, lambda f, i, j, fw, fh: RED if f == 'front' and 1 <= i <= fw - 2 and 1 <= j <= fh - 2 else None),
        E('tabard', (-2.8, 3.4, -3.9), (2.8, 10.8, -3.1), RED, 0, None, None, gold_cross, GOLD, 2),
        E('tabard_b', (-3.4, 3.4, 3.1), (3.4, 12, 3.8), RED_D, 0, None, None, edge(GOLD_D), GOLD, 2),
        E('tasset_r', (-6.6, 5, -2.8), (-3.6, 11.2, 2.8), BLACK, 0, (0, 0, 8), (-4, 11, 0), None, GOLD_D),
        E('tasset_l', (3.6, 5, -2.8), (6.6, 11.2, 2.8), BLACK, 0, (0, 0, -8), (4, 11, 0), None, GOLD_D),
        # --- gold chains swagged across the chest
        E('chain_a', (-4.6, 19.2, -3.5), (0.2, 19.8, -3.2), GOLD, 0, (0, 0, -22), (-4.6, 21, -3.4)),
        E('chain_b', (-0.2, 19.2, -3.5), (4.6, 19.8, -3.2), GOLD, 0, (0, 0, 22), (4.6, 21, -3.4)),
        E('chain_c', (-3.6, 16, -3.5), (3.6, 16.6, -3.2), GOLD_D),
        # --- big spiked pauldrons: stacked black plates, gold rims, tall spikes
        E('pauld_r', (-11.8, 22, -4.6), (-3.4, 26.4, 4.6), BLACK, 0, (0, 0, -8), (-5, 24, 0), edge(GOLD_D), GOLD),
        E('pauld_r2', (-12.4, 19.4, -4.2), (-5.4, 22.4, 4.2), BLACK_L, 0, (0, 0, -8), (-5, 24, 0), None, GOLD_D),
        E('pauld_l', (3.4, 22, -4.6), (11.8, 26.4, 4.6), BLACK, 0, (0, 0, 8), (5, 24, 0), edge(GOLD_D), GOLD),
        E('pauld_l2', (5.4, 19.4, -4.2), (12.4, 22.4, 4.2), BLACK_L, 0, (0, 0, 8), (5, 24, 0), None, GOLD_D),
        E('spike_r1', (-12.0, 26.2, -0.8), (-10.6, 31.0, 0.8), GOLD_D, 0, (0, 0, -16), (-11, 26.2, 0), spikes), E('spike_r2', (-8.4, 26.2, -0.8), (-7.0, 30.0, 0.8), GOLD_D, 0, (0, 0, -8), (-7.6, 26.2, 0), spikes),
        E('spike_r3', (-9.0, 22.4, -5.6), (-7.8, 24.0, -3.6), GOLD_D, 0, (-35, 0, 0), (-8.4, 23, -4), spikes),
        E('spike_l1', (10.6, 26.2, -0.8), (12.0, 31.0, 0.8), GOLD_D, 0, (0, 0, 16), (11, 26.2, 0), spikes), E('spike_l2', (7.0, 26.2, -0.8), (8.4, 30.0, 0.8), GOLD_D, 0, (0, 0, 8), (7.6, 26.2, 0), spikes),
        E('spike_l3', (7.8, 22.4, -5.6), (9.0, 24.0, -3.6), GOLD_D, 0, (-35, 0, 0), (8.4, 23, -4), spikes),
    ]
    # --- open arm (character right, -x, viewer's right): upper arm down and out, forearm reaching forward, open palm with spread fingers
    S_r, El_r, Ha_r = (-6.6, 21.4, 0.0), (-10.0, 15.2, -2.0), (-8.4, 16.4, -10.2)
    x += [limb('uarm_r', S_r, El_r, 4.6, 4.6, BLACK, None, GOLD),
          limb('farm_r', El_r, Ha_r, 4.2, 4.2, BLACK_D, None, GOLD_D),
          E('hand_r', (-10.0, 15.6, -12.2), (-6.8, 17.2, -9.6), BLACK_L),
          E('finger_r1', (-10.2, 15.8, -15.0), (-9.4, 16.8, -12.0), BLACK_L, 0, (0, 12, 0), (-9.8, 16.3, -12.2)),
          E('finger_r2', (-8.8, 15.8, -15.4), (-8.0, 16.8, -12.0), BLACK_L), E('finger_r3', (-7.4, 15.8, -15.0), (-6.6, 16.8, -12.0), BLACK_L, 0, (0, -12, 0), (-7.0, 16.3, -12.2)),
          E('thumb_r', (-6.8, 16.2, -12.2), (-5.4, 17.0, -10.6), BLACK_L, 0, (0, -35, 0), (-6.6, 16.6, -11))]
    # --- sword arm (character left, +x, viewer's left): upper arm down and out, forearm hooked up so the hand grips the hilt at the shoulder
    S_l, El_l, Ha_l = (6.6, 21.4, 0.4), (10.8, 16.4, 0.4), (13.0, 25.0, 2.0)
    x += [limb('uarm_l', S_l, El_l, 4.6, 4.6, BLACK, None, GOLD),
          limb('farm_l', El_l, Ha_l, 4.2, 4.2, BLACK_D, None, GOLD_D),
          E('hand_l', (11.0, 24.4, 0.2), (15.2, 28.6, 4.4), BLACK_L)]
    x += [
        # --- legs: black greaves, gold only as edge pixels and small spikes, black knee cops, tall black boots
        E('greave_r', (-4.4, 0, -2.4), (-0.1, 10.5, 2.4), BLACK, 0, None, None, None, None),
        E('greave_l', (0.1, 0, -2.4), (4.4, 10.5, 2.4), BLACK, 0, None, None, None, None),
        E('knee_r', (-4.6, 7.6, -3.2), (-0.3, 11.4, -2.3), BLACK_L, 0, (-8, 0, 0), (-2.4, 9.5, -2.4), edge(GOLD_D)), E('knee_l', (0.3, 7.6, -3.2), (4.6, 11.4, -2.3), BLACK_L, 0, (-8, 0, 0), (2.4, 9.5, -2.4), edge(GOLD_D)),
        E('kspike_r', (-3.0, 8.6, -4.6), (-1.8, 10.6, -3.0), GOLD, 0, (-30, 0, 0), (-2.4, 9, -3.2)), E('kspike_l', (1.8, 8.6, -4.6), (3.0, 10.6, -3.0), GOLD, 0, (-30, 0, 0), (2.4, 9, -3.2)),
        E('shin_r', (-4.2, 1, -2.9), (-0.4, 7, -2.3), BLACK_L, 0, None, None, edge(GOLD_D)), E('shin_l', (0.4, 1, -2.9), (4.2, 7, -2.3), BLACK_L, 0, None, None, edge(GOLD_D)),
        E('gsp_r1', (-4.6, 4.2, -3.6), (-3.6, 7.0, -2.6), GOLD, 0, (0, 0, 14), (-4.1, 4.2, -3)), E('gsp_l1', (3.6, 4.2, -3.6), (4.6, 7.0, -2.6), GOLD, 0, (0, 0, -14), (4.1, 4.2, -3)),
        E('gsp_r2', (-1.2, 2.4, -3.6), (-0.2, 5.0, -2.6), GOLD_D), E('gsp_l2', (0.2, 2.4, -3.6), (1.2, 5.0, -2.6), GOLD_D),
        E('boot_r', (-4.3, 0, -3.8), (-0.2, 3.2, 2.5), BLACK_D, 0, None, None, lambda f, i, j, fw, fh: GOLD_D if f == 'front' and j == 0 and 0 < i < fw - 1 else None, None), E('boot_l', (0.2, 0, -3.8), (4.3, 3.2, 2.5), BLACK_D, 0, None, None, lambda f, i, j, fw, fh: GOLD_D if f == 'front' and j == 0 and 0 < i < fw - 1 else None, None),
        # --- big flowing crimson cape: shoulders, stepped flared hem (4 tiers), billowing flares, gold filigree on both faces
        E('cape_top', (-6.4, 15, 3.2), (6.4, 24.8, 4.4), RED, 0, None, None, cape_pat, GOLD),
        E('cape_mid', (-7.6, 8, 3.8), (7.6, 15.4, 4.9), RED_D, 0, None, None, cape_pat),
        E('cape_low', (-9, 2.8, 4.2), (9, 8.4, 5.4), RED, 0, None, None, cape_pat, None, 2),
        E('cape_hem', (-10.4, 0.4, 4.6), (10.4, 3.0, 5.9), RED_D, 0, None, None, cape_pat, GOLD, 3),
        E('cape_fl_l', (7, 3, 3.0), (14, 24.8, 4.2), RED, 0, (0, 0, 13), (7, 24.6, 3.6), cape_pat, GOLD, 7),
        E('cape_fl_l2', (10, 1, 4.0), (16.5, 15, 5.2), RED_D, 0, (0, 0, 16), (10, 15, 4.6), cape_pat, GOLD, 8),
        E('cape_fl_r', (-12.4, 2, 3.0), (-6.4, 24.8, 4.2), RED_D, 0, (0, 0, -7), (-6.4, 24.6, 3.6), cape_pat, GOLD, 6),
        E('cape_sh_r', (-6.6, 24, -3), (-3, 26, 4.4), RED), E('cape_sh_l', (3, 24, -3), (6.6, 26, 4.4), RED),
        # --- SUR grandeur accents (static cubes, no animation): embers and three floating blades behind the cape
        E('ember1', (14, 18, -6), (15, 19, -5), RED_L), E('ember2', (-15, 9, -4), (-14, 10, -3), GOLD_L), E('ember3', (17, 6, -2), (18, 7, -1), GOLD_L),
        E('ember4', (-13, 28, -5), (-12, 29, -4), RED_L), E('ember5', (8, 36, -7), (9, 37, -6), GOLD_L), E('ember6', (-9, 2, -8), (-8, 3, -7), RED_L),
        E('fblade1', (13, 10, 8), (14.6, 22, 9.4), RED, 0, (0, 0, 20), (13.8, 16, 8.7), blade_pat), E('fblade2', (17, 18, 7), (18.6, 31, 8.4), RED, 0, (0, 0, 32), (17.8, 24, 7.7), blade_pat),
        E('fblade3', (-17, 14, 7), (-15.4, 27, 8.4), RED, 0, (0, 0, -26), (-16.2, 20, 7.7), blade_pat),
        # --- the great crimson greatsword: blood-red blade with dark edges, taller than the figure, resting on the shoulder with the blade behind the head, long two-handed grip
        E('sw_grip', (9.6, 26.2, 1.7), (16.6, 27.8, 3.3), BLACK_D, 0, (0, 11, 10), (13, 27, 2.5), None, GOLD),
        E('sw_pommel', (16.4, 25.6, 1.1), (18.8, 28.4, 3.9), GOLD, 0, (0, 11, 10), (13, 27, 2.5)),
        E('sw_guard', (7.8, 22.2, 0.6), (9.8, 31.8, 4.4), GOLD, 0, (0, 11, 10), (13, 27, 2.5), None, GOLD_L),
        E('sw_guard_t', (7.8, 31.8, 1.2), (9.4, 35.0, 3.8), GOLD_D, 0, (0, 11, 10), (13, 27, 2.5)),
        E('sw_guard_b', (7.8, 19.0, 1.2), (9.4, 22.2, 3.8), GOLD_D, 0, (0, 11, 10), (13, 27, 2.5)),
        E('sw_gem', (8.4, 26.2, -0.4), (10.4, 27.8, 0.8), RED_L, 0, (0, 11, 10), (13, 27, 2.5)),
        E('sw_blade', (-26, 25.0, 1.5), (7.8, 29.0, 3.5), RED, 0, (0, 11, 10), (13, 27, 2.5), blade_pat),
        E('sw_blade2', (-33, 25.5, 1.6), (-25.8, 28.5, 3.4), RED, 0, (0, 11, 10), (13, 27, 2.5), blade_pat),
        E('sw_blade3', (-38, 26.0, 1.7), (-32.8, 28.0, 3.3), RED, 0, (0, 11, 10), (13, 27, 2.5), blade_pat),
        E('sw_tip', (-41, 26.5, 1.9), (-37.8, 27.5, 3.1), RED_L, 0, (0, 11, 10), (13, 27, 2.5)),
    ]
    m, sheet = build256('crimson_sovereign', skin, x)
    # the sword arm is built from extra cubes (uarm/farm/hand), so the player cubes of that arm are dropped; the open arm is the player arm, swung forward and out
    drop = {'left_arm', 'left_sleeve', 'right_arm', 'right_sleeve'}
    m['elements'] = [e for e in m['elements'] if e['name'] not in drop]; m['outliner'] = [e['uuid'] for e in m['elements']]
    return m, sheet

if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha'); os.makedirs(out, exist_ok=True)
    m, sheet = crimson()
    json.dump(m, open(os.path.join(out, 'crimson_sovereign.bbmodel'), 'w')); sheet.save(os.path.join(out, 'crimson_sovereign_sheet.png'))
    print('wrote', len(m['elements']), 'cubes')

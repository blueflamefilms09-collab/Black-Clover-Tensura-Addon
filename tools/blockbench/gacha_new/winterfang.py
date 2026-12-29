"""Winterfang (UR warrior): humanoid white wolf-warrior. Custom wolf head (muzzle, jaw, ears, mane), fur-trimmed frost-blue plate + leather, bushy tail, two ice-fang blades
(cube version of the Blender prop tools/blender/gacha_winterfang_prop.py). Own element list on a player-sized body, one 256x256 box-UV sheet. Written as .bbmodel by this script (rule 15 fallback).
Run: python3 tools/blockbench/gacha_new/winterfang.py"""
import zlib, base64, io, json, math, os, sys, uuid
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
from gacha_characters import paint_cube, hsh, element
S = 256
FUR, FUR_D, FUR_L, GREY = (232, 238, 250), (160, 180, 214), (252, 254, 255), (122, 138, 170)
NAVY, BLUE, NAVY_D = (22, 36, 84), (36, 66, 140), (14, 24, 58)
PLATE, PLATE_L, STEEL, PLATE_D = (70, 88, 124), (128, 152, 190), (200, 216, 236), (44, 56, 86)
ICE, ICE_L, ICE_D, DARK, LEATH = (110, 224, 255), (226, 250, 255), (40, 120, 230), (22, 26, 40), (58, 50, 66)
PINK = (214, 110, 130)

def fur(seed=0):
    """tuft rows: 3 px tall, brick-offset, one dark gap line under each tuft row, highlight on top"""
    def p(f, i, j, fw, fh):
        r = (j % 3); off = 2 * ((j // 3) % 2)
        if r == 2 and (i + off) % 4 < 2: return FUR_D
        if r == 0 and (i + off) % 4 == 1: return FUR_L
        return FUR_L if hsh(i, j, seed) > .93 else FUR
    return p
def mane(seed=0, ragged=0):
    """vertical strands (4-column cycle), pointed ragged tips on the bottom rows"""
    def p(f, i, j, fw, fh):
        c = (FUR_L, FUR, FUR_D, FUR)[(i + seed) % 4]
        if hsh(i, 0, seed) > .8: c = FUR_L
        if ragged and j >= fh - ragged and f not in ('top', 'bottom') and hsh(i, j, seed + 3) < .75 * (j - (fh - ragged) + 1) / ragged: return 'CUT'
        return c
    return p
def face(f, i, j, fw, fh):
    if f in ('top', 'left', 'right', 'back', 'bottom'): return fur(4)(f, i, j, fw, fh)
    k = min(i, fw - 1 - i)
    if j <= 1 and 3 <= i <= fw - 4: return GREY                 # forehead marking
    if j == 2 and k in (0, 1, 2): return NAVY_D                 # slanted angry brow
    if j == 3 and k in (1, 2): return ICE if k == 1 else ICE_L   # glowing ice-blue eye, bright inner pixel
    if j == 4 and k in (1, 2): return ICE_D if k == 1 else (255, 255, 255)
    if j == 5 and k in (1, 2): return GREY
    if j >= 5 and k == 0: return GREY                           # cheek streaks
    return fur(5)(f, i, j, fw, fh)
def muzzle(f, i, j, fw, fh):
    if f == 'front':
        if j == fh - 1: return DARK if i in (0, fw - 1) else (255, 255, 255)
        if j == fh - 2 and i in (0, fw - 1): return GREY
        return GREY if j == 0 else fur(6)(f, i, j, fw, fh)
    if f == 'top': return GREY if i in (1, 2) else FUR
    if f == 'bottom': return PINK
    return fur(7)(f, i, j, fw, fh)
def jaw(f, i, j, fw, fh):
    if f == 'top': return PINK if (i + j) % 3 else (255, 255, 255)
    if f == 'front' and j == 0: return (255, 255, 255) if i % 2 == 0 else FUR
    return fur(8)(f, i, j, fw, fh)
def ear(f, i, j, fw, fh):
    if f == 'front' and 0 < i < fw - 1 and j > 0: return (100, 140, 220) if j < fh - 1 else FUR_L
    return fur(9)(f, i, j, fw, fh)
def plate(seed=1, rune=False):
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return PLATE_L
        if i == 0 or j == 0 or i == fw - 1 or j == fh - 1:
            return STEEL if (i == 0 or j == 0) else PLATE_D          # lit top/left rim, dark bottom/right trim
        if i in (1, fw - 2) and j in (1, fh - 2) and fw > 3 and fh > 3: return (255, 255, 255)   # rivets
        if rune and f == 'front' and i == fw // 2 and 1 < j < fh - 1: return ICE
        return PLATE_L if j < 3 and hsh(i, j, seed) > .45 else (PLATE if j < fh * .65 else (56, 72, 106))
    return p
def tunic(f, i, j, fw, fh):
    if f == 'front':
        d = abs(i - (fw - 1) / 2)
        if j < 4 and d < 2.6 - j * .5: return FUR_L if (i + j) % 2 else FUR
    return BLUE if (i // 2 + j // 2) % 2 and j % 4 < 2 else NAVY
def tabard(f, i, j, fw, fh):
    if f == 'front':
        if j == 0: return STEEL
        d = abs(i - (fw - 1) / 2)
        if d < 0.8 and j % 3 == 1: return ICE_L                  # rune line down the middle
        if (i + j) % 4 == 0 and 1 < j < fh - 2: return ICE
        if i in (0, fw - 1): return ICE_D
    return BLUE if (i + j) % 5 else (60, 100, 180)
def cape(f, i, j, fw, fh):
    if j > fh - 4 and hsh(i, j, 12) < .28 * (j - fh + 5): return 'CUT'
    fold = (i * 3 + (j // 5)) % 6                                # diagonal-ish folds: 3 tones
    if f in ('front', 'back'):
        if i % 4 == 0: return NAVY_D
        if i % 4 == 1: return (28, 52, 116)
        if i % 4 == 2: return BLUE
        return (70, 110, 190) if j % 6 else (90, 130, 210)
    return BLUE if fold else NAVY
def boot(f, i, j, fw, fh):
    if j == 0: return FUR if f not in ('top', 'bottom') else FUR_L
    if f in ('front',) and j == fh // 2 + 1: return STEEL         # strap
    if f in ('front',) and j == fh // 2 + 1 and i == fw // 2: return ICE
    return plate(11)(f, i, j, fw, fh)
def pants(f, i, j, fw, fh): return NAVY if (i + j // 3) % 4 else NAVY_D
def belt(f, i, j, fw, fh):
    if f == 'front' and abs(i - (fw - 1) / 2) < 1.6: return STEEL if j % 3 == 1 else PLATE
    return LEATH if (i + j) % 3 else (40, 34, 48)
def blade(f, i, j, fw, fh):
    if f in ('front', 'back') and i == fw // 2: return (255, 255, 255)   # bright spine line
    r = hsh(i, j, 17); return ICE_L if r > .78 else (ICE if r > .3 else (90, 200, 250))
def blade_d(f, i, j, fw, fh): return (60, 150, 240) if hsh(i, j, 18) > .3 else ICE_D
def claw(f, i, j, fw, fh): return (255, 255, 255) if j < fh - 1 else STEEL
def solid(c): return lambda f, i, j, fw, fh: c
def crystal(f, i, j, fw, fh): return (255, 255, 255) if (i + j) % 5 == 0 else (ICE_L if (i + j) % 2 == 0 else ICE)
def snow(f, i, j, fw, fh):
    if f == 'top': return (255, 255, 255) if hsh(i, j, 77) > .25 else (214, 232, 252)
    return (200, 220, 245)

E = lambda n, f, t, c, pat=None, trim=None, hang=0, inf=0, rot=None, org=None: (n, f, t, c, pat, trim, hang, inf, rot, org)
parts = []
def add(*a, **k): parts.append(E(*a, **k))
def mir(n, x0, x1, y0, y1, z0, z1, c, pat=None, rot=None, org=None, inf=0):
    """left copy (x0..x1 >= 0) and mirrored right copy"""
    add(n + '_l', (x0, y0, z0), (x1, y1, z1), c, pat, rot=rot, org=org, inf=inf)
    add(n + '_r', (-x1, y0, z0), (-x0, y1, z1), c, pat, rot=None if rot is None else (rot[0], -rot[1], -rot[2]), org=None if org is None else (-org[0], org[1], org[2]), inf=inf)

def seg(n, cx, w, A, phi, L, d, c, pat=None, grow=0, inf=0, zc=0):
    """cube hanging from point A=(y,z) along direction phi (deg, 0 = straight down, + = swings forward (-z), 180 = up); one x-axis rotation about its own centre"""
    ph = math.radians(phi); dy, dz = -math.cos(ph), -math.sin(ph)
    cy, cz = A[0] + dy * L / 2, A[1] + dz * L / 2 + zc
    add(n, (cx - w / 2, cy - L / 2, cz - d / 2), (cx + w / 2, cy + L / 2, cz + d / 2), c, pat, rot=(phi, 0, 0), org=(cx, cy, cz), inf=inf)
    return (A[0] + dy * L, A[1] + dz * L)

# ---------------- proportions: legs ~17.5 long (was 12), shoulders 16 wide (was 21), head 8
H = 21.2
# lunging legs (left forward, right back); each = thigh + shin, drop is equalised by the paws
for sgn, nm, t1, t2 in ((1, 'l', 28, -8), (-1, 'r', -22, 20)):
    hip = (H, 0)
    k = seg('thigh_' + nm, sgn * 2.6, 4.4, hip, t1, 9.5, 4.6, NAVY, pants)
    seg('thigh_fur_' + nm, sgn * 2.6, 5.2, (hip[0] - 0.0, hip[1]), t1, 2.2, 5.4, NAVY_D, pants)  # hip guard
    kn = k
    seg('knee_' + nm, sgn * 2.6, 4.8, (kn[0] + 1.6 * math.cos(math.radians((t1 + t2) / 2)), kn[1] + 1.6 * math.sin(math.radians((t1 + t2) / 2))), (t1 + t2) / 2, 3.4, 5.4, PLATE, plate(2))
    s1 = seg('shin_' + nm, sgn * 2.6, 4.2, kn, t2, 4.8, 4.4, NAVY, pants)
    s2 = seg('boot_' + nm, sgn * 2.6, 4.8, s1, t2, 6.2, 5.0, PLATE, boot)
    seg('boot_fur_' + nm, sgn * 2.6, 5.8, (s1[0] + 0.5 * math.cos(math.radians(t2)), s1[1] + 0.5 * math.sin(math.radians(t2))), t2, 2.4, 6.2, FUR, fur(21 + (sgn > 0)))
    bot = s2
    print(nm, 'leg end y', round(bot[0], 2), 'z', round(bot[1], 2))
    add('paw_' + nm, (sgn * 2.6 - 2.4, 0, bot[1] - 5.2), (sgn * 2.6 + 2.4, 2.2, bot[1] + 1.8), FUR, fur(23))
    add('toeclaw_' + nm, (sgn * 2.6 - 1.4, 0, bot[1] - 6.4), (sgn * 2.6 + 1.4, 1.0, bot[1] - 5.2), STEEL, claw)
    add('paw_fur_' + nm, (sgn * 2.6 - 2.9, 1.2, bot[1] - 1.5), (sgn * 2.6 + 2.9, 3.2, bot[1] + 2.4), FUR_L, fur(24))
UP = []                                    # upper-body cubes, lean pass applies to these
def up(*a, **k): UP.append(E(*a, **k))
# --- torso (hip H .. H+11), 7 wide: darker navy tunic, belt, gem, tabard, cape folds
up('body', (-3.5, H, -2.5), (3.5, H + 11, 2.5), NAVY, tunic)
up('belt', (-4, H - 0.5, -3), (4, H + 2.5, 3), LEATH, belt)
up('buckle', (-1.5, H - 0.2, -3.6), (1.5, H + 2.2, -3), ICE, crystal)
up('tabard', (-2.6, H - 7.5, -3.5), (2.6, H - 0.5, -2.9), BLUE, tabard, None, 2)
up('tabard_l', (2.6, H - 6, -3.1), (4.4, H - 0.5, -2.5), NAVY, cape, None, 0)
up('tabard_r', (-4.4, H - 6, -3.1), (-2.6, H - 0.5, -2.5), NAVY, cape, None, 0)
up('chestplate_l', (0.4, H + 5.5, -3.2), (3.6, H + 10, -2.4), PLATE, plate(4, True))
up('chestplate_r', (-3.6, H + 5.5, -3.2), (-0.4, H + 10, -2.4), PLATE, plate(5, True))
up('pendant', (-1.2, H + 3.4, -3.9), (1.2, H + 5.8, -3.2), ICE, crystal)
up('pendant_tip', (-0.6, H + 2.2, -3.7), (0.6, H + 3.6, -3.2), ICE_L, crystal)
up('cape', (-4.8, H - 4, 2.6), (4.8, H + 11, 3.4), BLUE, cape)
up('cape2', (-5.8, H - 8, 3.4), (5.8, H + 7, 4.2), (60, 100, 185), cape, None, 3)
up('ruff', (-5.2, H + 9.5, -3.6), (5.2, H + 13, 3.6), FUR, mane(32), None, 0, 1)
up('ruff_front', (-3.4, H + 8, -3.8), (3.4, H + 11, -2.6), FUR_L, fur(33), None, 0)
# dorsal ice spikes on the back
for k, (y, h) in enumerate(((H + 7, 7), (H + 2.5, 6), (H - 1.5, 4.5))):
    up('back_spike%d' % k, (-1, y, 3.6), (1, y + h, 5.2), ICE, crystal, None, 0, 0, (-18, 0, 0), (0, y, 4.4))
# --- head (8^3, thrust forward): wolf with open jaw, thin upright ears, dark nose, fangs
HY = H + 11.5; HZ = -1.5
up('head', (-4, HY, HZ - 4), (4, HY + 8, HZ + 4), FUR, face)
up('muzzle', (-2.2, HY + 0.6, HZ - 9.8), (2.2, HY + 4, HZ - 4), FUR, muzzle)
up('nose', (-1.4, HY + 3, HZ - 10.6), (1.4, HY + 4.6, HZ - 9.8), DARK, solid(DARK))
up('nose_hi', (-0.6, HY + 4.3, HZ - 10.4), (0.6, HY + 4.9, HZ - 9.7), (90, 120, 170), solid((90, 120, 170)))
up('jaw', (-1.9, HY - 1.8, HZ - 9.2), (1.9, HY + 0.7, HZ - 3.6), FUR, jaw, None, 0, 0, (-16, 0, 0), (0, HY + 0.6, HZ - 3.6))
up('fang_l', (1.2, HY - 0.2, HZ - 9.6), (2.0, HY + 0.9, HZ - 8.8), (255, 255, 255), solid((255, 255, 255)))
up('fang_r', (-2.0, HY - 0.2, HZ - 9.6), (-1.2, HY + 0.9, HZ - 8.8), (255, 255, 255), solid((255, 255, 255)))
up('tongue', (-0.9, HY - 1.2, HZ - 8.0), (0.9, HY - 0.6, HZ - 5), PINK, solid(PINK))
up('circlet', (-4.4, HY + 6.0, HZ - 4.4), (4.4, HY + 7.2, HZ + 4.4), STEEL, plate(9))
up('gem', (-1, HY + 5.8, HZ - 5), (1, HY + 8, HZ - 4.4), ICE, crystal)
for sg, nm in ((1, 'l'), (-1, 'r')):
    # thin pointed ears (base cube + tip cube), tilted outward, dark-blue back
    up('ear_%s' % nm, (min(sg * 1.2, sg * 3.6), HY + 8, HZ - 0.6), (max(sg * 1.2, sg * 3.6), HY + 12, HZ + 0.6), FUR, ear, None, 0, 0, (0, -sg * 12, 0) if False else (0, 0, -sg * 10), (sg * 2.4, HY + 8, HZ))
    up('ear_tip_%s' % nm, (min(sg * 1.9, sg * 3.2), HY + 11.8, HZ - 0.4), (max(sg * 1.9, sg * 3.2), HY + 14, HZ + 0.4), FUR_L, ear, None, 0, 0, (0, 0, -sg * 14), (sg * 2.5, HY + 11, HZ))
# --- mane: layered around head and streaming outward and back
up('mane_back', (-5, HY - 2, HZ + 3.5), (5, HY + 8.5, HZ + 7), FUR, mane(50, 3))
up('mane_top', (-4.4, HY + 7.4, HZ - 3), (4.4, HY + 9.4, HZ + 5), FUR_L, mane(51))
for sg, nm in ((1, 'l'), (-1, 'r')):
    up('mane_cheek_' + nm, (min(sg * 4, sg * 6.5), HY - 1.5, HZ - 3.5), (max(sg * 4, sg * 6.5), HY + 5.5, HZ + 3.5), FUR, mane(52 + (sg > 0), 3))
    up('mane_cheek2_' + nm, (min(sg * 5.5, sg * 8), HY - 5, HZ - 1), (max(sg * 5.5, sg * 8), HY + 3, HZ + 3.5), FUR_L, mane(58 + (sg > 0), 4), None, 0, 0, (0, 0, -sg * 14), (sg * 6.5, HY + 3, HZ))
    up('mane_wing_' + nm, (min(sg * 4.5, sg * 7), HY + 4, HZ + 1), (max(sg * 4.5, sg * 7), HY + 11, HZ + 5), FUR_L, mane(66 + (sg > 0), 3), None, 0, 0, (0, 0, -sg * 30), (sg * 5, HY + 5, HZ + 3))
up('mane_long', (-5.5, H + 0, HZ + 5.5), (5.5, HY + 3, HZ + 8.5), FUR, mane(54, 6), None, 0, 0, (14, 0, 0), (0, HY + 3, HZ + 6))
up('mane_long2', (-4, H - 5, HZ + 8), (4, HY - 1, HZ + 10.5), FUR_L, mane(55, 6), None, 0, 0, (22, 0, 0), (0, HY - 1, HZ + 8))
up('mane_long3', (-7, H + 2, HZ + 4), (-3, HY + 2, HZ + 6.5), FUR, mane(56, 6), None, 0, 0, (10, 0, 22), (-5, HY + 2, HZ + 5))
up('mane_long4', (3, H + 2, HZ + 4), (7, HY + 2, HZ + 6.5), FUR, mane(57, 6), None, 0, 0, (10, 0, -22), (5, HY + 2, HZ + 5))
# braid hanging from the left cheek, three plaits and a blue bead
for k in range(4):
    up('braid%d' % k, (2.3 + (k % 2) * .3, H + 12 - k * 2.2 + 3, -5.6), (3.9 + (k % 2) * .3, H + 14.4 - k * 2.2 + 3, -4.0), FUR if k % 2 else FUR_D, fur(30 + k))
up('braid_bead', (2.5, H + 3.6, -5.8), (3.9, H + 5, -4.2), ICE_D, crystal)
up('braid_tuft', (2.4, H + 1.6, -5.7), (4.0, H + 3.7, -4.1), FUR_L, mane(35, 2))
# --- tail: big fluffy, swept out and up (seen from every side), plus fur tufts
ty, tz = H - 0.5, 3.4
SEGS = ((7.0, 6.0, -105, 5, 0.0), (8.5, 7.5, -122, 5, 1.2), (9.0, 8.0, -140, 5, 2.4), (7.0, 6.5, -158, 5, 3.2), (4.0, 4.0, -172, 4, 3.6))
cur = (ty, tz)
for k, (w, d, phi, L, tx) in enumerate(SEGS):
    cur = seg('tail%d' % k, tx, w, cur, phi, L + 1, d, FUR if k % 2 == 0 else FUR_L, mane(60 + k, 3) if k > 1 else fur(60 + k), inf=0)
    if k in (1, 2, 3):
        seg('tail_tuft%d_a' % k, tx + w / 2 + .5, 2.2, (cur[0] - 3, cur[1] + 1), phi + 25, 3.8, 2.4, FUR_L, mane(70 + k, 2))
        seg('tail_tuft%d_b' % k, tx - w / 2 - .5, 2.2, (cur[0] - 3, cur[1] + 1), phi - 25, 3.8, 2.4, FUR_D, mane(75 + k, 2))

# --- arms (pivot at the shoulder). left arm drives forward, right arm winds up behind; blades are curved chains of tapering ice cubes
def arm(sg, nm, th_u, th_f, bl_start, bl_step):
    P = (H + 9.5, 0); cx = sg * 5.2
    e = seg('arm_up_' + nm, cx, 3.2, P, th_u, 5.5, 3.4, FUR, fur(40), zc=0)
    seg('shoulder_fur_' + nm, cx, 4.6, (P[0] + 2.5, P[1]), th_u, 3.4, 4.8, FUR_L, mane(43 + (sg > 0), 2))
    seg('elbow_fur_' + nm, cx, 4.2, (e[0] + 0.8 * math.cos(math.radians(th_u)), e[1] + 0.8 * math.sin(math.radians(th_u))), th_u, 2.0, 4.4, FUR, fur(44))
    f = seg('arm_fore_' + nm, cx, 3.2, e, th_f, 5.0, 3.4, FUR, fur(41))
    seg('bracer_' + nm, cx, 4.2, e, th_f, 4.4, 4.4, PLATE, plate(6, True))
    seg('bracer_cuff_' + nm, cx, 4.8, (e[0] + 4.2 * -math.cos(math.radians(th_f)) * -1 - 0, e[1] + 4.2 * math.sin(math.radians(th_f))), th_f, 1.2, 5.0, FUR_L, fur(45))
    h = seg('hand_' + nm, cx, 3.4, f, th_f, 3.2, 3.8, FUR, fur(42))
    seg('claw_' + nm, cx, 2.6, h, th_f, 1.8, 3.2, STEEL, claw)
    # blade: chain of 6 segments from the fist, curving; thin in x, wide in the curve plane, tapering; crystal spikes on the back edge
    cur = h; phi = bl_start
    for i in range(5):
        t = i / 4.0; w = 1.8 - 0.8 * t; d = 4.2 - 3.2 * t; L = 5.4 - 0.8 * t
        bx = cx + sg * (0.4 + 1.5 * i)
        if i == 0:
            seg('guard_' + nm, cx, 2.0, cur, phi, 1.0, 6.4, STEEL, plate(10))
            seg('grip_' + nm, cx, 1.8, cur, phi + 180 if False else phi, 2.0, 2.2, LEATH, belt)
        nxt = seg('blade%d_%s' % (i, nm), bx, w, cur, phi, L, d, ICE if i % 2 == 0 else ICE_L, blade)
        # back-edge crystal spikes angled backwards
        seg('bback%d_%s' % (i, nm), bx, 1.4, (cur[0] + 0.5 * math.cos(math.radians(phi)), cur[1] + 0.5 * math.sin(math.radians(phi)) + (d / 2 + 0.2) * (1 if sg > 0 else 1)), phi + 38, 2.6 + 1.6 * (1 - t), 1.6, ICE, crystal)
        cur = nxt; phi += bl_step
    seg('bladetip_' + nm, bx, 0.8, cur, phi, 3.2, 1.2, ICE_L, solid(ICE_L))
    # pauldron: plate dome with fur trim sitting ON the shoulder + two ice spikes
    up('pauldron_' + nm, (min(sg * 3.0, sg * 8.0), H + 9.2, -3.6), (max(sg * 3.0, sg * 8.0), H + 12.8, 3.6), PLATE, plate(7, True))
    up('pauld_trim_' + nm, (min(sg * 2.8, sg * 8.2), H + 8.4, -3.9), (max(sg * 2.8, sg * 8.2), H + 9.6, 3.9), FUR, fur(46))
    up('pauld_spike_' + nm, (min(sg * 4.8, sg * 6.8), H + 12.8, -1.2), (max(sg * 4.8, sg * 6.8), H + 17, 1.2), ICE, crystal, None, 0, 0, (0, 0, -sg * 22), (sg * 5.8, H + 12.8, 0))
    up('pauld_spike2_' + nm, (min(sg * 3.2, sg * 4.6), H + 12.8, -0.8), (max(sg * 3.2, sg * 4.6), H + 15.6, 0.8), ICE_L, crystal, None, 0, 0, (0, 0, sg * 25), (sg * 3.9, H + 12.8, 0))
arm(1, 'l', 50, 78, 92, 13)
arm(-1, 'r', 25, 52, 62, 14)

# --- floating ice shards + snow base
for k, (x, y, z, h, rx, rz) in enumerate(((-13, 26, -3, 5, 10, 20), (14, 33, 2, 6, -15, -25), (-11, 40, 4, 4.5, 20, 35), (12, 21, -7, 4, 8, -18), (-8, 8, -9, 3.5, 0, 25), (10, 38, -6, 3.5, 25, 15), (0, 49, -3, 3, 0, 45))):
    parts.append(E('shard%d' % k, (x - 1, y, z - 1), (x + 1, y + h, z + 1), ICE if k % 2 == 0 else ICE_L, crystal, None, 0, 0, (rx, 0, rz), (x, y + h / 2, z)))
add('snow_base', (-14, -1.5, -13), (14, 0, 14), (230, 242, 255), snow)
for k, (x, z, w, h) in enumerate(((-12, -9, 4, 2.6), (11, 8, 5, 3), (-10, 10, 4, 2.2), (9, -11, 3, 2), (-3, 12, 3, 1.8))):
    add('snow_mound%d' % k, (x - w / 2, 0, z - w / 2), (x + w / 2, h, z + w / 2), (240, 248, 255), snow)
for k, (x, z, h, rz) in enumerate(((-13, 2, 5, 12), (12, -4, 6, -15), (-6, -12, 4, 8), (7, 12, 4.5, -10), (13, 11, 3.5, 20))):
    add('frost_spike%d' % k, (x - .9, 0, z - .9), (x + .9, h, z + .9), ICE, crystal, rot=(0, 0, rz), org=(x, 0, z))

# lean pass: whole upper body pitches forward about the hip; already-rotated cubes (ears, jaw, spikes...) are only translated
LEAN = 12.0
def _rotp(p):
    a = math.radians(-LEAN); y, z = p[1] - H, p[2]
    return (p[0], H + y * math.cos(a) - z * math.sin(a), y * math.sin(a) + z * math.cos(a))
for n, f, t, c, pat, trim, hang, inf, rot, org in UP:
    if rot is None:
        parts.append(E(n, f, t, c, pat, trim, hang, inf, (-LEAN, 0, 0), (0, H, 0)))
    else:
        ctr = [(f[i] + t[i]) / 2 for i in range(3)]; nc = _rotp(ctr); dv = [nc[i] - ctr[i] for i in range(3)]
        parts.append(E(n, tuple(f[i] + dv[i] for i in range(3)), tuple(t[i] + dv[i] for i in range(3)), c, pat, trim, hang, inf, rot, tuple(org[i] + dv[i] for i in range(3))))


def build(name='winterfang'):
    parts_ = [p for p in parts if p]
    im = Image.new('RGBA', (S, S), (0, 0, 0, 0)); x = y = row = 0; els = []
    for n, f, t, col, pat, trim, hang, inf, rot, org in parts_:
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
    json.dump(model, open(os.path.join(out, 'winterfang.bbmodel'), 'w')); sheet.save(os.path.join(out, 'winterfang_sheet.png'))
    print('wrote winterfang', len(model['elements']), 'cubes')

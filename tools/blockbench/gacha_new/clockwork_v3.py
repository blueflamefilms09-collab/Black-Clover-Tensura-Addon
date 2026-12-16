import re
"""Clockwork Golem (SSSR tank): custom tall blocky brass machine body (NOT a player shape), one 256x256 sheet, box-UV cubes, written as a .bbmodel by this script
(rule-15 fallback, not hand-modelled in the Blockbench app). Reuses element()/paint_cube() from gacha_characters.py.
Run: python3 tools/blockbench/gacha_new/clockwork.py   ->  tools/blockbench/gacha/clockwork.bbmodel + clockwork_sheet.png
Front = -z (camera side). The clock-face shield is on -x (viewer's right in the front view, like the card)."""
import base64, io, json, math, os, sys, uuid
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
import gacha_characters as G
from gacha_characters import element, paint_cube, hsh

S = 320
BRONZE, BRONZE_D, BRASS, GOLD, DARK = (172, 116, 52), (108, 68, 36), (214, 164, 74), (244, 204, 96), (58, 40, 28)
CRIM, CRIM_D, CREAM, STEAM = (168, 30, 42), (112, 20, 32), (236, 222, 184), (238, 242, 248)
AMBER, AMBER_L = (255, 150, 34), (255, 226, 130)

# ------------------------------------------------------------------ patterns (face, i, j, fw, fh) -> colour | 'CUT' | None
def plate(seam=True, rivet=GOLD, line=BRONZE_D):
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return None
        if (i in (1, fw - 2)) and (j in (1, fh - 2)) and fw > 5 and fh > 5: return rivet
        if seam and fh >= 9 and j == fh // 2 and 0 < i < fw - 1: return line
        if hsh(i, j, fw * 7 + fh) < 0.05: return tuple(min(255, int(c * 1.18)) for c in BRONZE)       # scuffs
        return None
    return p

def pipes(col=BRASS):
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return None
        return tuple(int(c * (0.7 if i % 3 == 2 else 1.0)) for c in col)
    return p

def solid(col, edge=None):
    def p(f, i, j, fw, fh):
        if edge and f not in ('top', 'bottom') and (i in (0, fw - 1) or j in (0, fh - 1)): return edge
        return col
    return p

def gear(teeth=8, hole=True, col=BRASS, dark=BRONZE_D, spokes=0):
    """flat cog: front/back faces painted as a toothed disc, everything else cut away"""
    def p(f, i, j, fw, fh):
        if f not in ('front', 'back'): return 'CUT'
        dx, dy = i + 0.5 - fw / 2, j + 0.5 - fh / 2
        r = math.hypot(dx, dy); R = fw / 2
        tooth = (math.cos(math.atan2(dy, dx) * teeth) > 0)
        if r > R - 0.2 or (r > R * 0.78 and not tooth): return 'CUT'
        if spokes and 0.34 * R < r < 0.72 * R and abs(math.sin(math.atan2(dy, dx) * spokes / 2)) > 0.28: return 'CUT'
        if hole and r < R * 0.28: return dark
        return col if (i + j) % 7 else tuple(int(c * 0.88) for c in col)
    return p

def core(f, i, j, fw, fh):
    if f not in ('front', 'back'): return 'CUT'
    dx, dy = i + 0.5 - fw / 2, j + 0.5 - fh / 2; r = math.hypot(dx, dy); R = fw / 2
    if r > R: return 'CUT'
    if r > R * 0.78: return GOLD
    if r > R * 0.7: return BRONZE_D
    t = r / (R * 0.7)
    return tuple(int(AMBER_L[k] * (1 - t) + AMBER[k] * t) for k in range(3))

def eye(f, i, j, fw, fh):
    if f == 'front' and 1 <= j <= fh - 2 and 1 <= i <= fw - 2: return AMBER_L if (j == 1 or j == fh - 2) else AMBER
    return None

def dial(f, i, j, fw, fh):
    """clock face: cream dial, hour ticks, bronze rim ring; round (corners cut); the back is a bronze plate with a cog ring"""
    if f in ('top', 'bottom', 'left', 'right'): return 'CUT'
    dx, dy = i + 0.5 - fw / 2, j + 0.5 - fh / 2; r = math.hypot(dx, dy); R = fw / 2
    if r > R: return 'CUT'
    if f == 'back':
        if r > R * 0.9: return BRASS
        if R * 0.32 < r < R * 0.42 or R * 0.6 < r < R * 0.66: return BRONZE_D
        return BRONZE if (i + j) % 5 else tuple(int(c * 0.9) for c in BRONZE)
    if r > R * 0.93: return BRONZE_D
    if r > R * 0.84: return GOLD if (int((math.atan2(dy, dx) + 3.1416) / 0.2618) % 2) else BRASS      # chased rim, 24 segments
    if r > R * 0.80: return BRONZE_D
    ang = (math.atan2(dy, dx) + 3.1416) / 6.2832 * 12
    near = abs(ang - round(ang))
    if r > R * 0.58 and r < R * 0.78 and near * (6.2832 * r / 12) < 0.9: return DARK            # hour ticks
    if r < R * 0.14: return GOLD
    if r < R * 0.2: return BRONZE_D
    if r > R * 0.78 or (R * 0.4 < r < R * 0.43): return (200, 182, 140)
    return CREAM if hsh(i, j, 3) > 0.06 else (222, 206, 166)

def rim_seg(f, i, j, fw, fh):
    if f in ('top', 'bottom'): return GOLD
    return GOLD if (i + j) % 6 else BRASS

def cloth(trim=GOLD, base=CRIM):
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return base
        if j >= fh - 3 and j < fh - 1 and f in ('front', 'back'): return trim if (i // 2) % 2 == 0 else CRIM_D
        if f in ('front', 'back') and i == fw // 2 and j < fh - 4: return CRIM_D
        return tuple(int(c * (0.92 + 0.08 * math.sin(i * 0.9 + j * 0.2))) for c in base)
    return p

def fist(f, i, j, fw, fh):
    if f in ('front',) and j in (fh // 3, 2 * fh // 3): return BRONZE_D
    if f in ('front',) and i in (fw // 4, fw // 2, 3 * fw // 4) and j < fh // 3: return BRONZE_D
    return None

# ------------------------------------------------------------------ parts: (name, from, to, base, pattern, inflate, rotation, origin, share, alpha)
P = []
def part(n, f, t, col, pat=None, rot=None, org=None, share=None, alpha=None, inf=0):
    P.append(dict(n=n, f=f, t=t, col=col, pat=pat, rot=rot, org=org, share=share, alpha=alpha, inf=inf))

def pair(n, f, t, col, pat=None, **k):
    """x-mirrored pair sharing one UV block (-x copy named n_r, +x copy n_l)"""
    part(n + '_r', f, t, col, pat, share=n, **k)
    part(n + '_l', (-t[0], f[1], f[2]), (-f[0], t[1], t[2]), col, pat, share=n, **k)

STEEL, STEEL_D, SMOKE = (92, 104, 122), (56, 64, 78), (58, 58, 66)
def ring(f, i, j, fw, fh):
    """gold gear-rimmed ring, hollow centre"""
    if f not in ('front', 'back'): return 'CUT'
    dx, dy = i + 0.5 - fw / 2, j + 0.5 - fh / 2; r = math.hypot(dx, dy); R = fw / 2
    if r > R or r < R * 0.66: return 'CUT'
    if r > R * 0.88: return GOLD if (int((math.atan2(dy, dx) + 3.1416) / 0.3927) % 2) else BRASS
    return BRONZE_D if r < R * 0.72 else BRASS
def hot(f, i, j, fw, fh):
    if f not in ('front', 'back'): return 'CUT'
    dx, dy = i + 0.5 - fw / 2, j + 0.5 - fh / 2; r = math.hypot(dx, dy); R = fw / 2
    if r > R: return 'CUT'
    t = r / R
    return (255, 252, 230) if t < 0.35 else ((255, 226, 130) if t < 0.65 else (255, 160, 40))
def knuckle(f, i, j, fw, fh):
    if f in ('top', 'bottom'): return None
    return DARK if (j == 0 or j == fh - 1 or i == 0 or i == fw - 1) else None
def strap(f, i, j, fw, fh):
    return (44, 30, 22) if (i + j) % 4 else (70, 48, 32)
def smoke(f, i, j, fw, fh): return SMOKE if hsh(i, j, 9) > 0.3 else (84, 84, 94)

# legs: thick pillars on plinth feet, steel front panels, pipes up the sides, knee gears
pair('foot', (-17, 0, -10), (-2, 6, 8), BRONZE_D, plate(False))
pair('toe', (-16, 0, -13), (-3, 4, -10), BRASS, solid(BRASS, BRONZE_D))
pair('ankle', (-14, 6, -6), (-5, 9, 6), DARK, pipes(BRONZE_D))
pair('shin', (-15, 9, -6), (-4, 20, 6), BRONZE, plate())
pair('shin_steel', (-14, 10, -7), (-5, 19, -6), STEEL, plate(False, GOLD, STEEL_D))
pair('shin_pipe', (-18, 10, -2), (-15, 22, 2), BRASS, pipes(BRASS))
pair('shin_pipe2', (-6, 10, 6), (-3, 22, 9), DARK, pipes(BRONZE_D))
pair('knee_gear', (-14, 12, -9), (-5, 20, -7), BRASS, gear(8))
pair('knee_guard', (-16, 20, -8), (-3, 23, 7), BRONZE_D, plate(False))
pair('thigh', (-16, 22, -7), (-3, 30, 7), BRONZE, plate())
pair('thigh_pipe', (-19, 20, -2), (-16, 30, 2), BRASS, pipes(BRASS))
pair('thigh_gear', (-13, 22, -9), (-6, 29, -7), BRASS, gear(7))
pair('hip_plate', (-17, 28, -8), (-2, 32, 8), BRONZE_D, plate(False))
part('waist', (-13, 29, -8), (13, 33, 8), DARK, plate(False))
part('abdomen', (-9, 33, -6), (9, 39, 6), DARK, pipes(BRONZE_D))
part('abd_pipe_a', (-7, 33, -8), (-5, 39, -6), BRASS, pipes(BRASS))
part('abd_pipe_b', (5, 33, -8), (7, 39, -6), BRASS, pipes(BRASS))
part('belt_gear', (-5, 28, -12), (5, 38, -10), BRASS, gear(10))
# chest: wide, with a large gear-ringed glowing dome core
part('chest', (-15, 38, -9), (15, 54, 9), BRONZE, plate())
part('chest_low', (-12, 37, -10), (12, 41, -9), BRONZE_D, plate(False))
part('chest_steel_l', (9, 44, -10), (14, 53, -9), STEEL, plate(False, GOLD, STEEL_D))
part('chest_steel_r', (-14, 44, -10), (-9, 53, -9), STEEL, plate(False, GOLD, STEEL_D))
part('core', (-6, 42, -11), (6, 54, -10), AMBER, hot)
part('core_ring', (-8, 40, -12), (8, 56, -11), GOLD, ring)
part('core_bulb', (-3, 45, -12), (3, 51, -11), AMBER_L, hot)
part('chest_gear_l', (9, 52, -11), (15, 58, -9), BRASS, gear(8))
# back: boiler, tall exhaust stacks with smoke, layered halo cogs in depth
part('boiler', (-11, 40, 9), (11, 54, 14), BRONZE_D, plate(False))
part('boiler_band', (-12, 44, 8), (12, 46, 15), STEEL, solid(STEEL, STEEL_D))
for nm, x in (('r', -10), ('l', 5)):
    part('exhaust_' + nm, (x, 54, 10), (x + 5, 68, 15), BRASS, pipes(BRASS))
    part('exh_cap_' + nm, (x - 1, 68, 9), (x + 6, 70, 16), DARK, solid(DARK, BRONZE_D))
    part('exh_smoke_' + nm, (x, 70, 10), (x + 5, 75, 15), SMOKE, smoke, alpha=140)
part('back_cog_a', (-18, 36, 15), (18, 72, 17), BRASS, gear(12, spokes=6))
part('back_cog_b', (-12, 42, 17), (12, 66, 19), BRONZE_D, gear(9, spokes=3))
part('back_cog_c', (-6, 48, 19), (6, 60, 21), GOLD, gear(7))
part('back_cog_d', (8, 30, 14), (18, 40, 16), STEEL, gear(8))
# neck + domed helm
part('neck', (-4, 53, -4), (4, 57, 4), DARK, pipes(BRONZE_D))
part('head', (-6, 57, -6), (6, 67, 6), BRONZE, plate(False))
part('dome', (-5, 67, -5), (5, 70, 5), BRONZE, plate(False))
part('visor', (-5, 61, -7), (5, 64, -6), DARK, eye)
part('visor_glow', (-4, 62, -8), (4, 63, -7), AMBER_L, solid(AMBER_L))
part('crown', (-2, 70, -3), (2, 73, 2), GOLD, solid(GOLD, BRASS))
pair('ear_cog', (-9, 59, -3), (-6, 66, 3), BRASS, gear(6))
part('chin', (-4, 57, -7), (4, 60, -6), BRONZE_D, plate(False))
# shoulders: heavy layered pauldrons with chimney stacks venting dark smoke
pair('pauldron', (-27, 51, -9), (-13, 60, 9), BRONZE, plate())
pair('pauldron_top', (-26, 60, -7), (-14, 63, 7), BRASS, plate(False))
pair('pauld_rim', (-28, 56, -10), (-12, 58, 10), STEEL, solid(STEEL, STEEL_D))
pair('pauld_gear', (-25, 52, -11), (-15, 62, -9), BRASS, gear(8))
pair('vent', (-23, 63, -3), (-18, 70, 2), DARK, pipes(BRASS))
pair('smoke1', (-24, 70, -4), (-17, 74, 3), SMOKE, smoke, alpha=140)
pair('smoke2', (-22, 74, -3), (-19, 78, 2), SMOKE, smoke, alpha=110)
# red sash: diagonal chest band, long hanging tails, offset and flaring, plus a whipping ribbon
part('scarf', (-9, 54, -9), (9, 57, 9), CRIM, cloth(), alpha=None)
part('sash_band', (-3, 29, -10), (3, 63, -9), CRIM, cloth(GOLD), rot=(0, 0, -42), org=(0, 46, -9))
part('sash_front', (-4, 4, -12), (4, 32, -11), CRIM, cloth(GOLD))
part('sash_hip', (8, 8, -12), (14, 31, -11), CRIM_D, cloth(GOLD, CRIM_D), rot=(0, 0, -12), org=(11, 31, -11))
part('sash_tail', (-14, 12, -12), (-8, 31, -11), CRIM, cloth(GOLD), rot=(0, 0, 14), org=(-11, 31, -11))
part('sash_whip', (14, 22, -9), (26, 26, -8), CRIM, cloth(GOLD), rot=(0, 0, -28), org=(14, 24, -8))
part('sash_back', (-7, 8, 14), (7, 36, 15), CRIM, cloth(GOLD))

# arm +x (viewer's left): heavy reaching hand with segmented fingers. Upper arm hangs, forearm+hand rotated about the elbow.
part('uarm_l', (15, 40, -6), (25, 52, 6), BRONZE, plate(), share='uarm')
part('uarm_pipe_l', (25, 40, -2), (27, 52, 2), BRASS, pipes(BRASS), share='uapipe')
part('elbow_l', (15, 37, -7), (25, 40, 7), BRASS, solid(BRASS, BRONZE_D), share='elbow')
part('elbow_gear_l', (26, 36, -4), (30, 41, 4), BRASS, gear(6))
EL = (20, 38, 0)
FR = (-70, 0, 0)
part('farm_l', (15, 26, -6), (25, 38, 6), BRONZE, plate(), rot=FR, org=EL, share='farm')
part('farm_band_l', (14, 28, -7), (26, 31, 7), STEEL, solid(STEEL, STEEL_D), rot=FR, org=EL)
part('farm_pipe_l', (25, 27, -2), (27, 37, 2), GOLD, pipes(GOLD), rot=FR, org=EL, share='fpist')
part('farm_pipe2_l', (13, 27, -2), (15, 37, 2), DARK, pipes(BRONZE_D), rot=FR, org=EL, share='fpist')
part('wrist_l', (15, 25, -7), (25, 27, 7), DARK, solid(DARK, BRONZE_D), rot=FR, org=EL)
part('palm_l', (13, 16, -6), (27, 25, 6), BRONZE_D, fist, rot=FR, org=EL, share='palm')
part('palm_plate_l', (14, 17, -7), (26, 24, -6), BRASS, plate(False), rot=FR, org=EL)
part('fist_l', (12.5, 10, -7), (27.5, 17, 7), BRONZE_D, fist, rot=FR, org=EL, share='palm')       # plain blocky fist (v3: no fingers, owner: plain blocky arms)
part('fist_l_plate', (13.5, 10.5, -8), (26.5, 16.5, -7), BRASS, plate(False), rot=FR, org=EL)
# arm -x (viewer's right): holds the shield
part('uarm_r', (-25, 40, -6), (-15, 52, 6), BRONZE, plate(), share='uarm')
part('uarm_pipe_r', (-27, 40, -2), (-25, 52, 2), BRASS, pipes(BRASS), share='uapipe')
part('elbow_r', (-25, 37, -7), (-15, 40, 7), BRASS, solid(BRASS, BRONZE_D), share='elbow')
part('farm_r', (-25, 26, -6), (-15, 38, 6), BRONZE, plate(), share='farm')
part('farm_band_r', (-26, 28, -7), (-14, 31, 7), STEEL, solid(STEEL, STEEL_D))
part('farm_pipe_r', (-27, 27, -2), (-25, 37, 2), GOLD, pipes(GOLD), share='fpist')
part('fist_r', (-26, 17, -7), (-14, 26, 7), BRONZE_D, fist, share='palm')
# clock-face tower shield (-x), 46 wide (taller than the torso), held out in front of the arm with a deep gold rim, rim cogs, back straps and a grip
SC, SR = (-30, 38), 23
SH_ORG = (SC[0], SC[1], -15)
SH_ROT = None
part('shield_face', (SC[0] - SR, SC[1] - SR, -16), (SC[0] + SR, SC[1] + SR, -14), CREAM, dial, rot=SH_ROT, org=SH_ORG)
for k in range(8):
    a = k * 45
    part('rim%d' % k, (SC[0] - 10, SC[1] + SR - 2, -18), (SC[0] + 10, SC[1] + SR + 3, -12), GOLD, rim_seg, rot=(0, 0, a), org=SH_ORG, share='rim')
for k in range(4):
    a = math.radians(45 + 90 * k)
    cx, cy = SC[0] + (SR + 1) * math.sin(a), SC[1] + (SR + 1) * math.cos(a)
    part('rim_cog%d' % k, (round(cx) - 4, round(cy) - 4, -20), (round(cx) + 4, round(cy) + 4, -18), BRASS, gear(8), share='rimcog')
part('hand_hour', (SC[0] - 1, SC[1] - 1, -19), (SC[0] + 2, SC[1] + 13, -18), GOLD, solid(GOLD, BRASS), rot=(0, 0, 25), org=SH_ORG)
part('hand_min', (SC[0] - 1, SC[1] - 1, -20), (SC[0] + 1, SC[1] + 19, -19), BRASS, solid(BRASS, BRONZE_D), rot=(0, 0, -62), org=SH_ORG)
part('hub', (SC[0] - 3, SC[1] - 3, -21), (SC[0] + 3, SC[1] + 3, -19), GOLD, core, rot=SH_ROT, org=SH_ORG)
part('strap_a', (SC[0] - 12, SC[1] + 6, -12), (SC[0] + 12, SC[1] + 10, -9), DARK, strap)
part('strap_b', (SC[0] - 12, SC[1] - 8, -12), (SC[0] + 12, SC[1] - 4, -9), DARK, strap)
part('shield_grip', (SC[0] + 6, SC[1] - 8, -12), (SC[0] + 10, SC[1] + 10, -7), DARK, strap)
part('grip_bar', (SC[0] + 6, 22, -9), (-16, 27, -6), DARK, plate(False))

# ------------------------------------------------------------------ pack + build
def dims(p):
    return tuple(max(1, int(round(p['t'][i] - p['f'][i]))) for i in range(3))

def build():
    im = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    todo = sorted(range(len(P)), key=lambda k: -(dims(P[k])[1] + dims(P[k])[2]))
    x = y = row = 0; uv = {}; made = {}
    for k in todo:
        p = P[k]; w, h, d = dims(p)
        key = p['share'] or p['n']
        if key in made and made[key][0] == (w, h, d):
            uv[k] = made[key][1]; continue
        sw, sh = 2 * (w + d), d + h
        if x + sw > S: x, y, row = 0, y + row, 0
        if y + sh > S: raise SystemExit('sheet full at %s (%d, %d)' % (p['n'], x, y))
        uv[k] = (x, y); made[key] = ((w, h, d), (x, y))
        paint_cube(im, x, y, w, h, d, p['col'], p['pat'])
        if p['alpha']:
            for yy in range(y, y + sh):
                for xx in range(x, x + sw):
                    r, g, b, a = im.getpixel((xx, yy))
                    if a: im.putpixel((xx, yy), (r, g, b, p['alpha']))
        x += sw; row = max(row, sh)
    els = [element(p['n'], p['f'], p['t'], uv[k], p['inf'], p['rot'], p['org']) for k, p in enumerate(P)]
    buf = io.BytesIO(); im.save(buf, 'PNG')
    model = {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': 'clockwork', 'resolution': {'width': S, 'height': S}, 'elements': els, 'outliner': [e['uuid'] for e in els],
             'textures': [{'path': '', 'name': 'clockwork.png', 'id': '0', 'width': S, 'height': S, 'uv_width': S, 'uv_height': S, 'render_mode': 'default', 'visible': True, 'internal': True, 'saved': False,
                           'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}]}
    return model, im, y + row

if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha'); os.makedirs(out, exist_ok=True)
    model, im, used = build()
    ARM = re.compile(r'^(shin_steel|knee_guard|hip_plate|chest$|chest_low|chest_steel|pauldron|pauld_rim|pauld_gear|vent|smoke|scarf|sash|boiler|exhaust|exh_|back_cog|chin|dome|crown|ear_cog|uarm_pipe|farm_band|farm_pipe|elbow_gear|palm_plate|fist_l_plate|thigh_pipe|shin_pipe|abd_pipe|belt_gear|core_ring|chest_gear)')
    WEP = re.compile(r'^(shield|rim|hand_hour|hand_min|hub|strap|grip_bar)')
    for e in model['elements']:
        e['name'] = ('A_' if ARM.match(e['name']) else 'W_' if WEP.match(e['name']) else 'B_') + e['name']
    model['name'] = 'clockwork_v3'
    json.dump(model, open(os.path.join(out, 'clockwork_v3.bbmodel'), 'w')); im.save(os.path.join(out, 'clockwork_v3_sheet.png'))
    print('wrote clockwork', len(model['elements']), 'cubes; sheet rows used', used, '/', S)

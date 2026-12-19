"""Fenrir (SUR beast): giant icy-white wolf in a snarling lunge, glowing cyan eyes, golden crescent collar, long broken golden chains, huge clawed paws, shaggy ruff and plume tail,
blue aura + lightning + ice shards. FOUR-LEGGED custom cube body (no player cubes), one 256x256 sheet, box UV. The .bbmodel is written by this script (rule-15 fallback), not
hand-modelled in the app. The Blender prop (tools/blender/gacha_fenrir_prop.py) is the matching collar/chain reference.  Run: python3 tools/blockbench/gacha_new/fenrir.py"""
import base64, io, json, math, os, sys, uuid
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); BB = os.path.join(HERE, '..')
sys.path.insert(0, BB)
import gacha_characters as G
hsh, mixc = G.hsh, G.mixc
FUR, FURD, FURL, FURB = (226, 233, 250), (150, 166, 212), (248, 251, 255), (70, 92, 176)
GOLD, GOLDL, GOLDD = (255, 204, 70), (255, 236, 150), (170, 112, 30)
CLAW, CLAWD, DARK, EYE, EYEW, TEETH, MOUTH = (236, 230, 214), (96, 92, 100), (24, 28, 46), (80, 235, 255), (230, 255, 255), (252, 250, 244), (150, 36, 60)
BROW = (88, 104, 168)

def ramp(t):
    """clean light-to-shadow fur gradient, 5 painted steps: white highlight -> fur -> blue-grey -> deep blue shadow"""
    t = round(t * 4) / 4
    stops = [(0.0, FURL), (0.25, FURL), (0.5, FUR), (0.75, FURD), (1.0, FURB)]
    for (a, ca), (b, cb) in zip(stops, stops[1:]):
        if t <= b: return mixc(ca, cb, (t - a) / (b - a))
    return FURB
def fur(base_shift=0.0, vein=False, seed=0):
    def p(f, i, j, fw, fh):
        if f == 'top': return mixc(FURL, FUR, 0.25 + (0.15 if (i + j) % 4 == 0 else 0))
        if f == 'bottom': return mixc(FURD, FURB, 0.7)
        t = j / max(1, fh - 1) * 0.9 + base_shift + {'left': 0.12, 'right': 0.12, 'back': 0.08}.get(f, 0)
        c = ramp(max(0, min(1, t)))
        if i % 3 == 0 and j % 2 == 0: c = mixc(c, FURL, 0.18)                  # soft vertical strand highlight
        if f in ('left', 'right') and i in (0, fw - 1): c = mixc(c, FURB, 0.45)   # blue rim
        if vein and (i * 2 + j) % 9 == 0 and hsh(i, j, seed) > 0.45: c = mixc(c, EYE, 0.8)   # cyan glow veins
        return c
    return p
def tuft(f, i, j, fw, fh):
    t = j / max(1, fh - 1)                       # base shadow -> white tip
    return mixc(FURD, FURL, min(1, t * 1.3 + 0.1)) if f not in ('top',) else FURL
def head_pat(f, i, j, fw, fh):
    if f == 'front':
        if 3 <= j <= 4 and (i < 3 or i >= fw - 3): return EYEW if (j == 3 and i in (1, fw - 2)) else EYE
        if j == 2 and (i < 3 or i >= fw - 3): return BROW
    return fur(0.0)(f, i, j, fw, fh)
def snout_pat(f, i, j, fw, fh):
    if f == 'bottom': return MOUTH
    return fur(0.05)(f, i, j, fw, fh)
def jaw_pat(f, i, j, fw, fh):
    if f == 'top': return MOUTH if 0 < i < fw - 1 and 0 < j < fh - 1 else FURD
    return fur(0.4)(f, i, j, fw, fh)
def solid(c, shade=True):
    return lambda f, i, j, fw, fh: c if not shade else tuple(int(v * {'top': 1.0, 'front': 0.96, 'back': 0.9, 'bottom': 0.6}.get(f, 0.82)) for v in c)
def claw(f, i, j, fw, fh): return CLAWD if j >= fh - 2 else CLAW
def gold(f, i, j, fw, fh):
    if f in ('top',): return GOLDL
    if f == 'bottom': return GOLDD
    t = j / max(1, fh - 1)
    c = GOLDL if (i == 0 or j == 0) else (GOLDD if (i == fw - 1 or j == fh - 1) else GOLD)
    return c
def link(f, i, j, fw, fh):
    if f in ('front', 'back') and fw >= 3 and fh >= 3 and i == fw // 2 and j == fh // 2: return 'CUT'
    if f in ('left', 'right') and fw >= 3 and fh >= 3 and i == fw // 2 and j == fh // 2: return 'CUT'
    return gold(f, i, j, fw, fh)
def gem(f, i, j, fw, fh): return EYEW if (i + j) % 2 else EYE

E = []        # (name, from, to, pattern|('alpha', rgba), rot, origin)
def box(n, f, t, p, rot=None, org=None): E.append((n, tuple(f), tuple(t), p, rot, org))
def rc(n, c, s, p, rot=None):
    """cube by centre + size, rotated about its own centre (rot = (rx, ry, rz) degrees)"""
    box(n, (c[0] - s[0] / 2, c[1] - s[1] / 2, c[2] - s[2] / 2), (c[0] + s[0] / 2, c[1] + s[1] / 2, c[2] + s[2] / 2), p, rot, c)

# ---------------- body: lunge, chest low and forward, haunch raised ----------------
box('chest', (-9, 11, -17), (9, 28, -4), fur(0.0, True, 1)); box('mid', (-7.5, 14, -5), (7.5, 29, 8), fur(0.05, True, 2)); box('haunch', (-9, 15, 6), (9, 32, 20), fur(0.1, True, 3))
box('belly', (-6, 10, -8), (6, 15, 12), fur(0.6)); box('back_slope', (-5, 29, -10), (5, 33, 14), fur(-0.2)); box('shoulder_hump', (-8, 27, -16), (8, 34, -5), fur(-0.15))
# neck + head lowered into the snarl
box('neck', (-6, 18, -22), (6, 31, -11), fur(0.0)); box('neck_low', (-5.5, 13, -21), (5.5, 22, -13), fur(0.25))
box('head', (-5.5, 17, -31), (5.5, 28, -19), head_pat)
box('snout1', (-3.5, 18, -36), (3.5, 24, -31), snout_pat); box('snout2', (-2.5, 19, -40), (2.5, 24, -36), snout_pat); box('nose', (-1.5, 22, -41), (1.5, 25, -40), solid(DARK))
box('mouth_in', (-2.2, 17.4, -39), (2.2, 18.8, -30), solid(MOUTH, False))
box('jaw', (-3, 12.5, -38), (3, 15.5, -28), jaw_pat, (24, 0, 0), (0, 16, -28)); box('jaw_tip', (-2, 12, -41), (2, 15, -38), jaw_pat, (24, 0, 0), (0, 16, -28))
box('tongue', (-1.5, 14.8, -36), (1.5, 15.8, -29), solid((222, 90, 110), False), (24, 0, 0), (0, 16, -28))
for s, x in (('l', 1), ('r', -2)):                       # bared fangs: row of white teeth on the upper and lower jaw
    for k, (z, h) in enumerate([(-39.5, 2.6), (-37.5, 1.8), (-35, 1.4), (-32.5, 1.4)]):
        xa = (1.4 if k > 1 else 1.0) if x > 0 else -(2.4 if k > 1 else 2.0)
        box(f'tooth_u{s}{k}', (xa, 19 - h, z), (xa + 1, 19, z + 1), solid(TEETH, False))
    box(f'tooth_l{s}', ((2 if x > 0 else -3.1), 15.3, -39), ((3.1 if x > 0 else -2), 17.6, -38), solid(TEETH, False), (24, 0, 0), (0, 16, -28))
    box(f'tooth_m{s}', ((2.2 if x > 0 else -3.1), 15.3, -35), ((3.1 if x > 0 else -2.2), 16.8, -34), solid(TEETH, False), (24, 0, 0), (0, 16, -28))
rc('brow_l', (3.5, 28.6, -30.5), (5, 1.5, 1.5), solid(BROW), (0, 0, -22)); rc('brow_r', (-3.5, 28.6, -30.5), (5, 1.5, 1.5), solid(BROW), (0, 0, 22))
rc('eyeglow_l', (4.3, 25.4, -31.2), (2.4, 1.6, 0.6), ('alpha', (120, 240, 255, 150))); rc('eyeglow_r', (-4.3, 25.4, -31.2), (2.4, 1.6, 0.6), ('alpha', (120, 240, 255, 150)))
rc('ear_l', (3.5, 31.5, -22), (3, 6, 2), fur(0.0), (-18, 0, -12)); rc('ear_r', (-3.5, 31.5, -22), (3, 6, 2), fur(0.0), (-18, 0, 12))
rc('earin_l', (3.5, 31.2, -21.1), (1, 4, 1), solid((120, 130, 190)), (-18, 0, -12)); rc('earin_r', (-3.5, 31.2, -21.1), (1, 4, 1), solid((120, 130, 190)), (-18, 0, 12))
# ---------------- great shaggy ruff: layered tufts around neck, chest, shoulders ----------------
for k in range(9):                                          # cheek / neck ruff, both sides, pointing out and back
    for s, sg in (('l', 1), ('r', -1)):
        y = 17 + k * 1.6; z = -19 - (k % 3) * 1.5
        rc(f'ruff_{s}{k}', (sg * (8.5 + (k % 2) * 1.2), y, z), (3, 7 - (k % 3), 3), tuft, (0, 0, -sg * (40 + k * 3)))
for k in range(7):                                          # mane crest along the neck/back, pointing back-up
    rc(f'crest{k}', (0.0 + (k % 2) * 0.8, 31.5 + (k % 3) * 0.8, -12 + k * 3.4), (5, 7, 4), tuft, (-48, 0, 0))
for k in range(6):                                          # chest ruff, hanging down-forward in two rows
    rc(f'chestfur{k}', (-6.5 + k * 2.6, 10.5 + (k % 2) * 1.2, -17.8), (3, 6, 2.4), tuft, (24, 0, 0))
for s, sg in (('l', 1), ('r', -1)):                         # shoulder shags
    rc(f'shoulderfur_{s}0', (sg * 10, 29, -11), (3, 8, 4), tuft, (-34, 0, -sg * 18)); rc(f'shoulderfur_{s}1', (sg * 10.5, 24, -8), (3, 8, 4), tuft, (-28, 0, -sg * 14))
    rc(f'flankfur_{s}0', (sg * 9.6, 24, 4), (2, 8, 5), tuft, (-24, 0, -sg * 12)); rc(f'flankfur_{s}1', (sg * 10, 28, 12), (2, 8, 5), tuft, (-30, 0, -sg * 12))
# ---------------- legs: massive forelegs, huge clawed paws ----------------
for s, sg in (('l', 1), ('r', -1)):
    x0 = 3.5 if sg > 0 else -11.5
    box(f'fleg_up_{s}', (x0, 8, -17), (x0 + 8, 23, -7), fur(0.1, True, 6), (-28, 0, 0), (x0 + 4, 22, -9))
    box(f'fleg_low_{s}', (x0 + 0.5, 3, -25), (x0 + 7.5, 10, -12), fur(0.2), (-8, 0, 0), (x0 + 4, 8, -14))
    box(f'fpaw_{s}', (x0 - 1.5, 0, -33), (x0 + 9.5, 6, -21), fur(0.15, False))
    for k in range(4):                                       # four long curved claws (base + hooked tip)
        cx = x0 - 0.5 + k * 2.7
        box(f'fclaw_{s}{k}', (cx, 0, -37), (cx + 2, 3, -33), claw)
        box(f'fclawt_{s}{k}', (cx + 0.3, -1.4, -39.5), (cx + 1.7, 1.4, -36.5), solid(CLAWD, False), (30, 0, 0), (cx + 1, 0, -37))
    for k in range(3): rc(f'fleg_fringe_{s}{k}', (x0 + (1 if sg < 0 else 7), 12 - k * 2.6, -12 - k * 2), (2, 5, 3), tuft, (-15, 0, 0))
    h0 = 4 if sg > 0 else -12
    box(f'rleg_up_{s}', (h0 + 0.5, 8, 9), (h0 + 7.5, 24, 21), fur(0.1, True, 12), (14, 0, 0), (h0 + 4, 22, 14))
    box(f'rleg_low_{s}', (h0 + 1, 3, 12), (h0 + 7, 11, 20), fur(0.25))
    box(f'rpaw_{s}', (h0 - 0.5, 0, 6), (h0 + 8.5, 4.5, 19), fur(0.15))
    for k in range(3):
        cx = h0 + 0.5 + k * 2.8; box(f'rclaw_{s}{k}', (cx, 0, 2), (cx + 2, 2.4, 6), claw)
        box(f'rclawt_{s}{k}', (cx + 0.3, -0.8, 0), (cx + 1.7, 1.4, 2.5), solid(CLAWD, False), (30, 0, 0), (cx + 1, 0, 2))
    for k in range(4): rc(f'ice_{s}{k}', (sg * (6 + k * 2.2) + (0 if k < 2 else sg * -9), 2.5 + (k % 2) * 2, -30 + (k % 3) * 4), (2, 6 + k % 2 * 2, 2), ('alpha', (170, 235, 255, 200)), (0, 0, sg * (14 + k * 6)))
# ---------------- long plume tail: tapered, curving up into a whip, with fur tufts ----------------
th, p = 10.0, [0.0, 26.0, 20.0]
sizes = [(9, 9), (9, 9), (8.5, 8.5), (7.5, 7.5), (6.5, 6.5), (5.5, 5.5), (4.4, 4.4), (3.2, 3.2)]
for k, (wd, ht) in enumerate(sizes):
    L = 9.5; th += 4 + k * 1.1; r = math.radians(th); c = (0.0, p[1] + math.sin(r) * L / 2, p[2] + math.cos(r) * L / 2)
    rc(f'tail{k}', c, (wd, ht, L), tuft if k > 4 else fur(-0.35, False), (-th, 0, 0))
    for sg in (-1, 1):
        rc(f'tailfur{k}{"l" if sg > 0 else "r"}', (sg * (wd / 2 + 0.8), c[1] - 0.8, c[2] + 0.5), (3, 7, 4), tuft, (-th + 12, 0, -sg * 20))
    p = [0.0, p[1] + math.sin(r) * L, p[2] + math.cos(r) * L]
rc('tail_tip', (0.0, p[1] + 3.5, p[2] + 1.0), (3, 8, 3), tuft, (-100, 0, 0))
# ---------------- gold collar + crescent pendant ----------------
box('collar', (-7, 17.5, -19.5), (7, 30.5, -15.5), gold); box('collar_inner', (-6.4, 29.2, -15.9), (6.4, 30.8, -11.6), solid(GOLDD)); box('collar_rim', (-7.4, 18.5, -17.5), (7.4, 20, -15.8), gold)
for k, x in enumerate((-5, -1.7, 1.7, 5)): box(f'collar_stud{k}', (x - 0.8, 25, -20.4), (x + 0.8, 27, -19.5), solid(GOLDL))
box('pend_ring', (-1, 19.5, -20.3), (1, 21.5, -19.4), link)
box('pend_bar', (-1.2, 12, -20.8), (1.2, 18.5, -19.6), gold); box('pend_horn_l', (1.2, 14, -20.8), (3.2, 18.5, -19.6), gold); box('pend_horn_r', (-3.2, 14, -20.8), (-1.2, 18.5, -19.6), gold)
box('pend_base', (-2.2, 11, -20.8), (2.2, 12.6, -19.6), gold); box('pend_gem', (-0.6, 14.2, -21.2), (0.6, 16.4, -20.7), gem)
# ---------------- chains: continuous links along a path, gold, hollow, from the collar ----------------
def chain(name, pts, step=2.6, skip=()):
    out_i = 0
    segs = list(zip(pts, pts[1:])); i = 0
    for a, b in segs:
        d = [b[k] - a[k] for k in range(3)]; ln = math.sqrt(sum(v * v for v in d)); n = max(1, int(ln / step))
        for q in range(n):
            if i in skip: i += 1; continue
            t = q / n; c = [a[k] + d[k] * t for k in range(3)]
            rc(f'{name}{i}', c, (3, 3.4, 1) if i % 2 == 0 else (1, 3.4, 3), link); i += 1
    return i
chain('chA', [(7.5, 22, -16.5), (9.5, 16, -15), (11.5, 9, -11), (12, 3.5, -6)])              # left: collar down past the shoulder to the ground
chain('chB', [(-7.5, 22, -16.5), (-10, 17, -14), (-12, 11, -10), (-12.5, 5, -4)])             # right
chain('chC', [(7, 28, -14), (11, 33, -7), (12.5, 33, 1), (12, 30, 9), (13, 25, 16), (15, 19, 22)], skip=(9, 10))    # long chain over the shoulder and flank, snapped mid-way
chain('chD', [(-7, 28, -14), (-11.5, 34, -8), (-13, 35.5, 0), (-14, 33, 8)])
chain('chE', [(15, 14, 26), (17, 10, 31), (19, 6, 35), (20, 3, 39)])                           # trailing fragment behind
rc('shackle_l', (8, 7, -15), (8, 3, 8), solid(GOLD), None); rc('shackle_rim_l', (8, 5.3, -15), (8.6, 1, 8.6), gold)
# ---------------- aura, lightning wisps, shards ----------------
AU = ('alpha', (90, 170, 255, 110))
for k, (x, y, z, hh) in enumerate([(-11, 20, -2, 14), (11, 22, 3, 16), (-12, 18, 12, 12), (12, 18, -10, 12), (0, 36, 4, 12), (-5, 34, -8, 10), (6, 34, 12, 10)]):
    rc(f'aura{k}', (x, y + hh / 2, z), (3, hh, 3), AU, (0, 0, (k - 3) * 9))
for k, (x, y, z) in enumerate([(-13, 26, -16), (-14, 30, -13), (-14.5, 33, -9), (13, 26, -15), (14, 30, -12), (14.5, 33, -8), (-9, 36, -2), (-10, 38, 2)]):
    rc(f'bolt{k}', (x, y, z), (1, 3.4, 1), solid(EYE, False), (0, 0, 28 if k % 2 else -28))
assert len(E) < 330, len(E)

class Sheet:
    def __init__(s): s.im = Image.new('RGBA', (256, 256), (0, 0, 0, 0)); s.x = s.y = s.row = 0
    def alloc(s, w, h, d):
        sw, sh = 2 * (w + d), d + h
        if s.x + sw > 256: s.x, s.y, s.row = 0, s.y + s.row, 0
        assert s.y + sh <= 256, 'sheet full'
        u, v = s.x, s.y; s.x += sw; s.row = max(s.row, sh); return u, v

def build():
    sh = Sheet(); els = []
    order = sorted(range(len(E)), key=lambda i: -(2 * (max(1, round(E[i][2][0] - E[i][1][0])) + max(1, round(E[i][2][2] - E[i][1][2]))) * 1))  # wide first: tighter rows
    alloc = {}
    for i in order:
        n, f, t, pat, rot, org = E[i]
        w, h, d = (max(1, int(round(t[k] - f[k]))) for k in (0, 1, 2))
        u, v = sh.alloc(w, h, d); alloc[i] = (u, v, w, h, d)
    for i, (n, f, t, pat, rot, org) in enumerate(E):
        u, v, w, h, d = alloc[i]
        if isinstance(pat, tuple) and pat[0] == 'alpha':
            for y in range(v, v + d + h):
                for x in range(u, u + 2 * (w + d)): sh.im.putpixel((x, y), pat[1])
        else: G.paint_cube(sh.im, u, v, w, h, d, (255, 255, 255), pat, None, 0, 0)
        els.append(G.element(n, f, t, (u, v), 0, rot, org))
    buf = io.BytesIO(); sh.im.save(buf, 'PNG')
    return {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': 'fenrir', 'resolution': {'width': 256, 'height': 256}, 'elements': els, 'outliner': [e['uuid'] for e in els],
            'textures': [{'path': '', 'name': 'fenrir.png', 'id': '0', 'width': 256, 'height': 256, 'uv_width': 256, 'uv_height': 256, 'render_mode': 'default', 'visible': True, 'internal': True, 'saved': False,
                          'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}]}, sh.im

if __name__ == '__main__':
    m, im = build(); out = os.path.join(BB, 'gacha'); os.makedirs(out, exist_ok=True)
    json.dump(m, open(os.path.join(out, 'fenrir.bbmodel'), 'w')); im.save(os.path.join(out, 'fenrir_sheet.png')); print('cubes', len(E))

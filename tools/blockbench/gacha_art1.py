"""LANE ART-1 helpers: posed cube models (body + armour + weapon groups) written as .bbmodel (rule-15 fallback, previewed in the real Blockbench web app).
Part naming: B_* = bare body (always shown), A_* = armour (hidden in the 'without armour' render), W_* = weapon/prop (always shown).
Pose: rot_group(parts, pivot, (rx,ry,rz)) rotates parts about a pivot like a joint; chain several for shoulder -> elbow -> wrist."""
import base64, io, json, math, os, sys, uuid, zlib
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import gacha_characters as G
from gacha_characters import paint_cube, hsh, element

def mat(rx, ry, rz):
    a, b, c = (math.radians(v) for v in (rx, ry, rz)); ca, sa, cb, sb, cc, sc = math.cos(a), math.sin(a), math.cos(b), math.sin(b), math.cos(c), math.sin(c)
    Rx = [[1, 0, 0], [0, ca, -sa], [0, sa, ca]]; Ry = [[cb, 0, sb], [0, 1, 0], [-sb, 0, cb]]; Rz = [[cc, -sc, 0], [sc, cc, 0], [0, 0, 1]]
    return mm(Rz, mm(Ry, Rx))
def mm(A, B): return [[sum(A[i][k] * B[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
def mv(A, v): return [sum(A[i][k] * v[k] for k in range(3)) for i in range(3)]
def euler(R):
    y = -math.asin(max(-1, min(1, R[2][0]))); 
    if abs(R[2][0]) < 0.99999: x = math.atan2(R[2][1], R[2][2]); z = math.atan2(R[1][0], R[0][0])
    else: x = math.atan2(-R[1][2], R[1][1]); z = 0
    return [round(math.degrees(v), 3) for v in (x, y, z)]

def E(n, f, t, c, pat=None, trim=None, hang=0, inf=0, rot=None, org=None): return [n, list(f), list(t), c, pat, trim, hang, inf, rot, org]

def rot_group(parts, pivot, r):
    """Rotate every part about `pivot` by Euler r (degrees, ZYX like Blockbench). Returns new parts."""
    Rg = mat(*r); out = []
    for p in parts:
        n, f, t, c, pat, trim, hang, inf, rot, org = p
        o = list(org) if org else [(f[i] + t[i]) / 2 for i in range(3)]
        Rc = mat(*rot) if rot else mat(0, 0, 0)
        o2 = [pivot[i] + v for i, v in enumerate(mv(Rg, [o[i] - pivot[i] for i in range(3)]))]
        d = [o2[i] - o[i] for i in range(3)]
        out.append([n, [f[i] + d[i] for i in range(3)], [t[i] + d[i] for i in range(3)], c, pat, trim, hang, inf, euler(mm(Rg, Rc)), o2])
    return out

def build(name, parts, S=256, glow=None):
    im = Image.new('RGBA', (S, S), (0, 0, 0, 0)); x = y = row = 0; els = []
    def sz(p): return tuple(max(1, int(round(p[2][i] - p[1][i]))) for i in range(3))
    for p in sorted(parts, key=lambda p: -(sz(p)[1] + sz(p)[2])):
        n, f, t, col, pat, trim, hang, inf, rot, org = p; w, h, d = sz(p); sw, sh = 2 * (w + d), d + h
        if x + sw > S: x, y, row = 0, y + row, 0
        assert y + sh <= S, 'sheet full at ' + n
        paint_cube(im, x, y, w, h, d, col, pat, trim, hang, zlib.crc32(n.encode()) % 97)
        els.append(element(n, f, t, (x, y), inf, rot, org)); x += sw; row = max(row, sh)
    buf = io.BytesIO(); im.save(buf, 'PNG')
    return {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': name, 'resolution': {'width': S, 'height': S}, 'elements': els, 'outliner': [e['uuid'] for e in els],
            'textures': [{'path': '', 'name': name + '.png', 'id': '0', 'width': S, 'height': S, 'uv_width': S, 'uv_height': S, 'render_mode': 'default', 'visible': True, 'internal': True, 'saved': False,
                          'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}]}, im

def save(name, parts, S=256):
    out = os.path.join(HERE, 'gacha'); os.makedirs(out, exist_ok=True)
    model, sheet = build(name, parts, S)
    json.dump(model, open(os.path.join(out, name + '.bbmodel'), 'w')); sheet.save(os.path.join(out, name + '_sheet.png'))
    print('wrote', name, len(model['elements']), 'cubes')

def tr(R): return [[R[j][i] for j in range(3)] for i in range(3)]
def aim(parts, pivot, chain, dirs=(0, 1, 0), target=(0, 1, 0)):
    """Rotate `parts` (built with their axis along `dirs`) about `pivot` so that, AFTER the joint rotations in `chain` (list of Euler tuples, outermost first) are applied, the axis points along world `target`."""
    Rt = mat(0, 0, 0)
    for r in chain: Rt = mm(Rt, mat(*r))
    # desired world rotation taking dirs->target (shortest arc), local = inv(Rt) * Rdes
    import math as m
    a = [dirs[i] for i in range(3)]; b = list(target); n = m.sqrt(sum(v * v for v in b)); b = [v / n for v in b]
    v = [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]]; c = sum(a[i] * b[i] for i in range(3)); k = 1 / (1 + c) if c > -0.999 else 0
    K = [[0, -v[2], v[1]], [v[2], 0, -v[0]], [-v[1], v[0], 0]]; K2 = mm(K, K)
    Rd = [[(1 if i == j else 0) + K[i][j] + K2[i][j] * k for j in range(3)] for i in range(3)]
    return rot_group(parts, pivot, euler(mm(tr(Rt), Rd)))

# ======================================================================= human kit: real Minecraft player skin + player cubes (followers must look human)
SK_UV = {'head': (0, 0, 8, 8, 8), 'hat': (32, 0, 8, 8, 8), 'body': (16, 16, 8, 12, 4), 'ra': (40, 16, 4, 12, 4), 'la': (32, 48, 4, 12, 4), 'rl': (0, 16, 4, 12, 4), 'll': (16, 48, 4, 12, 4)}
def _face_origin(key, face):
    u, v, w, h, d = SK_UV[key]
    return {'right': (u, v + d), 'front': (u + d, v + d), 'left': (u + d + w, v + d), 'back': (u + 2 * d + w, v + d), 'top': (u + d, v), 'bottom': (u + d + w, v)}[face]
def shade(c, k): return tuple(max(0, min(255, int(x * k))) for x in c[:3])
def skin64(skin=(224, 172, 140), shirt=(90, 90, 100), pants=(60, 56, 70), hair=(60, 40, 30), eye=(60, 120, 200), face=None, sleeves=False, boots=None, hat_fn=None):
    """A real 64x64 player skin: flat painted blocks with 1px lit/shadow edges. face(im, ox, oy) may overwrite the 8x8 front face; hat_fn(im) paints the hat layer (hair volume)."""
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    def cube(key, base, pat=None):
        u, v, w, h, d = SK_UV[key]; paint_cube(im, u, v, w, h, d, base, pat)
    cube('head', skin); cube('body', shirt); cube('ra', shirt if sleeves else skin); cube('la', shirt if sleeves else skin); cube('rl', pants); cube('ll', pants)
    if boots:
        for key in ('rl', 'll'):
            u, v, w, h, d = SK_UV[key]
            for f in ('right', 'front', 'left', 'back'):
                x0, y0 = _face_origin(key, f); fw = d if f in ('right', 'left') else w
                for j in range(h - 4, h):
                    for i in range(fw): im.putpixel((x0 + i, y0 + j), shade(boots, 1.0 if j < h - 1 else .7) + (255,))
    # hair on the head: top + back + side rows 0-3
    for f, rows in (('top', 8), ('back', 8), ('right', 4), ('left', 4)):
        x0, y0 = _face_origin('head', f)
        for j in range(rows):
            for i in range(8): im.putpixel((x0 + i, y0 + j), shade(hair, .85 + .3 * hsh(i, j, 3)) + (255,))
    x0, y0 = _face_origin('head', 'front')
    for i in range(8):
        for j in range(2 + (i in (0, 7)) * 2): im.putpixel((x0 + i, y0 + j), shade(hair, .9 + .2 * hsh(i, j, 5)) + (255,))
    # standard face: brow row 2, eyes row 3-4, nose shadow, mouth
    for i in (1, 2, 5, 6): im.putpixel((x0 + i, y0 + 2), shade(hair, .8) + (255,))
    for i, (a, b) in ((1, ((250, 250, 250), eye)), (2, (eye, (20, 20, 30))), (5, ((20, 20, 30), eye)), (6, (eye, (250, 250, 250)))):
        im.putpixel((x0 + i, y0 + 4), b + (255,))
    for i in (1, 2, 5, 6): im.putpixel((x0 + i, y0 + 3), shade(skin, .92) + (255,))
    im.putpixel((x0 + 3, y0 + 5), shade(skin, .86) + (255,)); im.putpixel((x0 + 4, y0 + 5), shade(skin, .86) + (255,))
    for i in (3, 4): im.putpixel((x0 + i, y0 + 6), (150, 70, 70, 255))
    if face: face(im, x0, y0)
    if hat_fn: hat_fn(im)
    return im

def player_parts(skin_im=None, prefix='B_', arms=True):
    """Player cubes (units: 1px = 1 unit, feet at y=0, head top y=32) with fixed UVs into the skin; returns parts for build()."""
    P = []
    spec = [('head', (-4, 24, -4), (4, 32, 4), 0), ('hat', (-4, 24, -4), (4, 32, 4), .5), ('body', (-4, 12, -2), (4, 24, 2), 0), ('ra', (4, 12, -2), (8, 24, 2), 0), ('la', (-8, 12, -2), (-4, 24, 2), 0), ('rl', (0, 0, -2), (4, 12, 2), 0), ('ll', (-4, 0, -2), (0, 12, 2), 0)]
    names = {'ra': 'rarm', 'la': 'larm', 'rl': 'rleg', 'll': 'lleg'}
    for k, f, t, inf in spec:
        P.append(E(prefix + names.get(k, k), f, t, None, ('UV', SK_UV[k][0], SK_UV[k][1]), None, 0, inf, None, None))
    return P

def build2(name, parts, skin_im, S=256):
    """Like build() but parts whose pattern is ('UV', u, v) use the player skin region instead of being painted; skin sits top-left, other cubes are shelf-packed around it."""
    im = Image.new('RGBA', (S, S), (0, 0, 0, 0)); im.paste(skin_im, (0, 0)); x, y, row = 64, 0, 0; els = []
    def sz(p): return tuple(max(1, int(round(p[2][i] - p[1][i]))) for i in range(3))
    fixed = [p for p in parts if isinstance(p[4], tuple) and p[4][0] == 'UV']; free = [p for p in parts if p not in fixed]
    for p in fixed:
        n, f, t, col, pat, trim, hang, inf, rot, org = p; els.append(element(n, f, t, (pat[1], pat[2]), inf, rot, org))
    for p in sorted(free, key=lambda p: -(sz(p)[1] + sz(p)[2])):
        n, f, t, col, pat, trim, hang, inf, rot, org = p; w, h, d = sz(p); sw, sh = 2 * (w + d), d + h
        if x + sw > S: x, y, row = (0 if y + row >= 64 else 64), y + row, 0
        if y < 64 and x < 64: x = 64
        if x + sw > S: x, y, row = 0, y + row, 0
        assert y + sh <= S, 'sheet full at ' + n
        paint_cube(im, x, y, w, h, d, col, pat, trim, hang, zlib.crc32(n.encode()) % 97)
        els.append(element(n, f, t, (x, y), inf, rot, org)); x += sw; row = max(row, sh)
    buf = io.BytesIO(); im.save(buf, 'PNG')
    return {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': name, 'resolution': {'width': S, 'height': S}, 'elements': els, 'outliner': [e['uuid'] for e in els],
            'textures': [{'path': '', 'name': name + '.png', 'id': '0', 'width': S, 'height': S, 'uv_width': S, 'uv_height': S, 'render_mode': 'default', 'visible': True, 'internal': True, 'saved': False,
                          'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}]}, im

def save2(name, parts, skin_im, S=256):
    out = os.path.join(HERE, 'gacha'); os.makedirs(out, exist_ok=True)
    model, sheet = build2(name, parts, skin_im, S)
    json.dump(model, open(os.path.join(out, name + '.bbmodel'), 'w')); sheet.save(os.path.join(out, name + '_sheet.png'))
    print('wrote', name, len(model['elements']), 'cubes')

def point_down(parts, pivot, d):
    """Swing parts hanging straight down from `pivot` so the limb points along world direction d."""
    return aim(parts, pivot, [], (0, -1, 0), d)
def ragged(n, seed=1, hemc=None, cutk=0.55):
    """Pattern: ragged transparent hem over the last n rows (Iron's-Spells style), optional hem colour."""
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom') or j < fh - n: return None
        r = fh - 1 - j
        if hsh(i, j, seed) < cutk * (n - r) / n * (1 if r < n - 1 else 1.0) and r < n - 1: return 'CUT'
        return hemc if hemc and r == n - 1 else None
    return p

def translate(parts, v):
    out = []
    for p in parts:
        n, f, t, c, pat, trim, hang, inf, rot, org = p
        out.append([n, [f[i] + v[i] for i in range(3)], [t[i] + v[i] for i in range(3)], c, pat, trim, hang, inf, rot, ([org[i] + v[i] for i in range(3)] if org else None)])
    return out

def bone_chain(segs, joints, rots):
    """segs[k] = list of parts of segment k (built straight, hanging from joints[k]); rots[k] = Euler of joint k relative to its parent. Returns all parts posed hierarchically."""
    rots = list(rots) + [rots[-1]] * (len(segs) - len(rots))
    allp = [list(s) for s in segs]
    for k in range(len(segs) - 1, -1, -1):
        sub = [p for s in allp[k:] for p in s]
        sub = rot_group(sub, joints[k], rots[k])
        # redistribute
        idx = 0
        for m in range(k, len(segs)):
            allp[m] = sub[idx: idx + len(allp[m])]; idx += len(allp[m])
    return [p for s in allp for p in s]

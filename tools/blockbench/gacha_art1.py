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

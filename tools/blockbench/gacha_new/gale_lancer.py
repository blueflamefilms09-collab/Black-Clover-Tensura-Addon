"""Gale Lancer (SSR warrior, wind spear): leaping pose built from groups (lean, arms, bent legs), own face paint, feathered collar, tapering ponytail/coat-tail chains, 3D diamond spear head with gold fins,
translucent emissive wind ribbons (2nd texture). .bbmodel is written by this script (rule-15 fallback), not hand-modelled in the app.
Run: python3 tools/blockbench/gacha_new/gale_lancer.py"""
import json, os, sys, math, io, base64, uuid
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); BB = os.path.join(HERE, '..')
sys.path.insert(0, BB)
import gacha_characters as G

WHITE, WHITE_D, JADE, JADE_D, GOLD, GOLD_D = (240, 244, 238), (206, 216, 210), (96, 172, 118), (52, 118, 82), (230, 190, 86), (170, 130, 50)
HAIR, HAIR_D, HAIR_L, FUR, GLOVE, SKIN = (170, 206, 178), (112, 162, 134), (214, 236, 214), (250, 251, 248), (34, 34, 42), (246, 222, 204)
BLACK, WIND = (30, 30, 38), (120, 235, 160)
S = 256
V = lambda *a: list(a)
def add(a, b): return [x + y for x, y in zip(a, b)]
def mul(a, k): return [x * k for x in a]
def norm(a): n = math.sqrt(sum(x * x for x in a)) or 1; return [x / n for x in a]
def cross(a, b): return [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]]
def rotm(r):   # Blockbench ZYX: Rz * Ry * Rx
    a, b, c = (math.radians(x) for x in r)
    Rx = [[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]]
    Ry = [[math.cos(b), 0, math.sin(b)], [0, 1, 0], [-math.sin(b), 0, math.cos(b)]]
    Rz = [[math.cos(c), -math.sin(c), 0], [math.sin(c), math.cos(c), 0], [0, 0, 1]]
    mm = lambda A, B: [[sum(A[i][k] * B[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
    return mm(Rz, mm(Ry, Rx))
def mv(M, v): return [sum(M[i][k] * v[k] for k in range(3)) for i in range(3)]
def dirrot(d):   # euler that sends the cube's +y axis onto direction d
    d = norm(d); return (math.degrees(math.asin(max(-1, min(1, d[2])))), 0, math.degrees(math.atan2(-d[0], d[1])))
def fk(p, chain):   # chain: [(origin, rot)] innermost first
    for o, r in chain: p = add(o, mv(rotm(r), [p[i] - o[i] for i in range(3)]))
    return p

def stripe(c):   return lambda f, i, j, fw, fh: c if f in ('front', 'back') and (i == 0 or i == fw - 1) else None
def seams(c, cols): return lambda f, i, j, fw, fh: c if f == 'front' and i in cols else None
def feather(f, i, j, fw, fh): return (214, 232, 218) if j >= fh - 1 or (i == fw // 2 and j > 0) else None
def leafp(f, i, j, fw, fh): return (170, 236, 176) if j == fh // 2 else None
def lined(out, inn):   # coat tail: outer face green, inner face white lining
    return lambda f, i, j, fw, fh: inn if f == 'front' else (out if f == 'back' else None)
def vines(f, i, j, fw, fh): return GOLD if f in ('front', 'back') and (i + j) % 5 == 0 and 0 < i < fw - 1 else None
def strands(base, dk, lt):
    return lambda f, i, j, fw, fh: dk if (i % 3 == 2) else (lt if (i % 3 == 0 and j % 4 == 0) else None)

class Pack:
    def __init__(self, n, res): self.im = Image.new('RGBA', (n, n), (0, 0, 0, 0)); self.n, self.x, self.y, self.row, self.res = n, 0, 0, 0, res
    def alloc(self, w, h, d):
        sw, sh = 2 * (w + d), d + h
        if self.x + sw > self.n: self.x, self.y, self.row = 0, self.y + self.row, 0
        assert self.y + sh <= self.n, 'sheet full'
        u, v = self.x, self.y; self.x += sw; self.row = max(self.row, sh); return u, v
main, fxs = Pack(S, 0), Pack(64, 1)
els, groups = [], {}
def group(name, origin, rot, parent=None):
    g = {'name': name, 'origin': list(origin), 'rotation': list(rot), 'color': 0, 'uuid': str(uuid.uuid4()), 'export': True, 'isOpen': True, 'children': []}
    groups[name] = (g, parent); return g
def put(e, grp): (groups[grp][0]['children'] if grp else top).append(e['uuid'] if isinstance(e, dict) else e)
top = []

def cube(name, c, s, col, pat=None, trim=None, hang=0, rot=None, d=None, grp=None, inf=0, fx=False, alpha=None, uvs=None):
    if d is not None: rot = dirrot(d)
    c, s = list(c), list(s)
    w, h, dd = (max(1, int(round(x))) for x in uvs or s)
    P = fxs if fx else main
    u, v = P.alloc(w, h, dd); G.paint_cube(P.im, u, v, w, h, dd, col, pat, trim, hang)
    if alpha is not None:
        for y in range(v, v + dd + h):
            for x in range(u, u + 2 * (w + dd)):
                px = P.im.getpixel((x, y))
                if px[3]: P.im.putpixel((x, y), px[:3] + (alpha,))
    e = G.element(name, [c[i] - s[i] / 2 for i in range(3)], [c[i] + s[i] / 2 for i in range(3)], (u, v), inf, rot, c)
    if fx:
        for f in e['faces'].values(): f['texture'] = 1
    els.append(e); put(e, grp); return e
def chain(name, pts, ws, ds, col, pat=None, trim=None, hang=0, grp=None, ov=0.6, fx=False, alpha=None, cols=None):
    for i in range(len(pts) - 1):
        a, b = pts[i], pts[i + 1]; dv = [b[k] - a[k] for k in range(3)]; ln = math.sqrt(sum(x * x for x in dv)) + ov
        cube('%s%d' % (name, i), mul(add(a, b), .5), (ws[i], ln, ds[i]), cols[i] if cols else col, pat, trim, hang, d=dv, grp=grp, fx=fx, alpha=alpha)

# ---------------------------------------------------------------- face / head texture
def paint_head(im, u, v):
    P = lambda x, y, c: im.putpixel((x, y), c + (255,))
    for f, (x0, y0) in {'right': (u, v + 8), 'front': (u + 8, v + 8), 'left': (u + 16, v + 8), 'back': (u + 24, v + 8), 'top': (u + 8, v), 'bottom': (u + 16, v)}.items():
        for j in range(8):
            for i in range(8):
                tone = HAIR_D if i % 3 == 2 else (HAIR_L if (i % 3 == 0 and j % 4 == 1) else HAIR)
                P(x0 + i, y0 + j, tone)
    fr = (u + 8, v + 8)
    skin = lambda i, j, c=SKIN: P(fr[0] + i, fr[1] + j, c)
    for j in range(2, 8):
        for i in range(8):
            hair = (j == 2 and i not in (4, 5)) or (j in (3, 4, 5) and i in (0, 7)) or (j == 3 and i in (1, 6)) or (j == 6 and i in (0, 7))
            if not hair: skin(i, j, SKIN if j < 7 or i not in (0, 7) else SKIN)
    for i in (0, 7):
        for j in (6, 7): skin(i, j, SKIN)
    skin(1, 3, HAIR); skin(6, 3, HAIR_D)
    EY, EYD, EW, LASH = (110, 212, 140), (28, 104, 78), (252, 252, 250), (70, 100, 90)
    for ex in (1, 5):
        o = ex if ex == 1 else ex + 1
        skin(ex, 4, EY); skin(ex + 1, 4, EY); skin(o, 4, LASH)
        skin(ex, 5, EY); skin(ex + 1, 5, EY); skin(ex, 6, EYD); skin(ex + 1, 6, EYD)
    skin(1, 5, EW); skin(5, 5, EW)
    skin(3, 7, (214, 122, 124)); skin(4, 7, (214, 122, 124))
    for f, (x0, y0, cols) in {'right': (u, v + 8, range(5, 8)), 'left': (u + 16, v + 8, range(0, 3))}.items():
        for j in range(4, 8):
            for i in cols: P(x0 + i, y0 + j, SKIN)
    for j in range(8):
        for i in range(8): P(u + 16 + i, v + j, SKIN)
hu, hv = main.alloc(8, 8, 8); paint_head(main.im, hu, hv)

# ---------------------------------------------------------------- pose groups
LEAN = group('lean', (0, 12, 0), (-12, 0, 0))
ARM_R = group('arm_r', (-6, 22, 0), (80, 40, 0), 'lean'); FORE_R = group('fore_r', (-6, 18, 0), (60, 0, 0), 'arm_r')
ARM_L = group('arm_l', (6, 22, 0), (95, -38, 0), 'lean'); FORE_L = group('fore_l', (6, 18, 0), (5, 0, 0), 'arm_l')
LEG_F = group('leg_f', (2, 12, 0), (62, 0, -4)); SHIN_F = group('shin_f', (2, 6, 0), (-78, 0, 0), 'leg_f')
LEG_B = group('leg_b', (-2, 12, 0), (-34, 0, 3)); SHIN_B = group('shin_b', (-2, 6, 0), (-58, 0, 0), 'leg_b')
for n in ('lean', 'leg_f', 'leg_b'): top.append(groups[n][0])
for n, (g, par) in groups.items():
    if par: groups[par][0]['children'].append(g)
he = G.element('head', (-4, 24, -4), (4, 32, 4), (hu, hv)); els.append(he); put(he, 'lean')

# ---------------------------------------------------------------- hair: tapering ponytail swept back/sideways, side locks, crown feathers
tail = [(0, 30.5, 4.6), (0.6, 31.2, 8.4), (1.8, 29.4, 12.4), (3.4, 25.8, 15.6), (5.2, 21, 17.4), (7.2, 15.6, 18), (9.4, 10.6, 17.4)]
chain('tail', tail, [3.6, 3.4, 3.0, 2.6, 2.1, 1.6], [3.0, 2.8, 2.4, 2.0, 1.6, 1.2], HAIR, strands(HAIR, HAIR_D, HAIR_L), None, 0, 'lean')
chain('tailb', [(-1, 30, 4.4), (-2.6, 28.6, 8), (-4.4, 25, 11.6), (-6, 20.4, 14), (-7.2, 15.6, 15.4)], [2.4, 2.1, 1.7, 1.2], [2, 1.8, 1.4, 1], HAIR_D, strands(HAIR, HAIR_D, HAIR_L), None, 0, 'lean')
cube('tie', (0, 30.3, 4.6), (4, 2.2, 3.6), GOLD, None, GOLD_D, grp='lean'); cube('tie2', (0.2, 28.6, 5.6), (3.2, 1, 3), GOLD, grp='lean', rot=(-25, 0, 0))
cube('hair_top', (0, 32.4, 0), (8.8, 1.4, 8.8), HAIR, strands(HAIR, HAIR_D, HAIR_L), grp='lean')
for sx in (-1, 1):
    chain('lock%d_' % sx, [(sx * 4.7, 29.5, -1.2), (sx * 5.3, 26.4, -1.0), (sx * 5.6, 23.2, -0.6), (sx * 6.2, 20.4, 0.2)], [1.6, 1.4, 1.0], [1.4, 1.2, 1.0], HAIR, grp='lean')
    chain('feat%d_' % sx, [(sx * 2.4, 32.8, -1), (sx * 5.2, 36.4, 0), (sx * 9.2, 38.4, 1.4)], [2.0, 1.5], [1.0, 0.8], FUR, feather, None, 0, 'lean')
chain('crest', [(0.5, 33, -0.5), (0.6, 37.5, 1.4), (-0.4, 42, 3.8)], [2.4, 1.6], [1.2, 0.9], JADE, leafp, None, 0, 'lean')
cube('circlet', (0, 31.2, 0), (8.8, 1.2, 8.8), GOLD, None, GOLD_D, grp='lean'); cube('gem', (0, 31.2, -4.6), (1.6, 1.6, 0.8), (120, 230, 170), grp='lean')

# ---------------------------------------------------------------- torso, coat, mantle
cube('body', (0, 18, 0), (8, 12, 4), WHITE, seams(GOLD, (1, 6)), GOLD, grp='lean', uvs=(8, 12, 4))
cube('jacket', (0, 18, 0), (8.8, 12.0, 4.8), WHITE_D, vines, None, hang=1, grp='lean', uvs=(9, 12, 5))
cube('lapel_r', (-2.2, 20.6, -2.7), (2.2, 6, 0.8), JADE_D, None, GOLD, grp='lean', rot=(0, 0, -14)); cube('lapel_l', (2.2, 20.6, -2.7), (2.2, 6, 0.8), JADE_D, None, GOLD, grp='lean', rot=(0, 0, 14))
cube('belt', (0, 13.2, 0), (9.2, 2.2, 5.2), BLACK, None, GOLD, grp='lean'); cube('buckle', (0, 13.2, -2.8), (2.4, 2.4, 0.8), GOLD, grp='lean')
cube('sash', (4.6, 10, -2.9), (2.4, 5, 0.8), JADE, stripe(GOLD), GOLD, grp='lean', rot=(0, 0, -6))
# long tapered green/white coat tail streaming back from the right hip + short asymmetric side panel (viewer's left)
chain('ctail', [(-1.5, 13, 2.8), (-2.6, 8.6, 6), (-4.2, 4.4, 9.6), (-6.4, 0.6, 13.2), (-9, -2.6, 16.4)], [7.4, 6.6, 5.4, 3.8], [1.4, 1.4, 1.3, 1.2], JADE, lined(JADE, WHITE), GOLD, 2, 'lean', ov=.8)
chain('cpanel', [(5.6, 13, 0), (6.8, 8, -0.6), (7.8, 2.6, -1.0), (8.6, -2, -1.2)], [4.6, 4.4, 3.8], [4.4, 4.2, 3.6], WHITE, lined(WHITE, JADE), GOLD, 2, 'lean', ov=.8)
for nm, c, s, a in (('skirt_f', (0, 10.6, -3.2), (9, 5, 1.2), (40, 0, 0)), ('skirt_b', (0, 10.6, 3.2), (9, 5, 1.2), (-14, 0, 0)), ('skirt_r', (-4.8, 10.6, 0), (1.2, 5, 5.6), (0, 0, -16)), ('skirt_l', (4.8, 10.6, 0), (1.2, 5, 5.6), (0, 0, 16))):
    cube(nm, c, s, WHITE, stripe(JADE_D), GOLD, 1, grp='lean', rot=a) if False else None
for nm, c, s, rot, org in (('skirt_f', (0, 10.4, -2.9), (8.6, 5, 1.2), (36, 0, 0), (0, 12.8, -2.4)), ('skirt_b', (0, 10.4, 2.9), (8.6, 5, 1.2), (-16, 0, 0), (0, 12.8, 2.4)),
                           ('skirt_r', (-4.6, 10.4, 0), (1.2, 5, 5.4), (0, 0, -18), (-4.4, 12.8, 0)), ('skirt_l', (4.6, 10.4, 0), (1.2, 5, 5.4), (0, 0, 18), (4.4, 12.8, 0))):
    e = cube(nm, c, s, WHITE, stripe(GOLD), GOLD, 1, grp='lean', rot=rot); e['origin'] = list(org)
# feathered collar: small white cubes fanned around the neck + larger mantle ring over the shoulders
for k in range(12):
    a = 2 * math.pi * k / 12; ca, sa = math.cos(a), math.sin(a)
    if sa < -.55: continue   # open V at the front so the face and collar read
    r = (5.4, 3.9); pos = (r[0] * ca, 23.0 + .5 * (k % 2), r[1] * sa)
    cube('collar%d' % k, pos, (2.6, 2.8 + (k % 2), 1.4), FUR, feather, None, grp='lean', d=(ca * .7, 1, sa * .7))
for k in range(10):
    a = 2 * math.pi * (k + .5) / 10; ca, sa = math.cos(a), math.sin(a)
    if sa < -.8: continue
    pos = (7.8 * ca, 22.6 - .4 * (k % 2), 4.8 * sa)
    cube('mantle%d' % k, pos, (3.6, 3.2, 1.8), FUR if k % 2 else WHITE, feather, GOLD if k % 3 == 0 else None, grp='lean', d=(ca * 1.1, 1, sa * 1.1))
chain('scarf', [(3.6, 22.6, -2.6), (6, 21.5, 1.5), (8, 19, 6.5), (9.6, 15.5, 11.5), (10.6, 11.5, 16)], [2.8, 2.6, 2.2, 1.8], [0.8, 0.8, 0.8, 0.8], (150, 210, 130), None, JADE, 1, 'lean')
cube('knot', (0.6, 20.4, -3.2), (2.4, 2.4, 1.4), JADE, None, GOLD, grp='lean')

# ---------------------------------------------------------------- arms (spear arm raised, other arm thrust out)
for side, up, fo, sx in (('r', ARM_R, FORE_R, -1), ('l', ARM_L, FORE_L, 1)):
    cx = sx * 6
    cube('sleeve_' + side, (cx, 20.5, 0), (4.6, 7.4, 4.6), WHITE, None, GOLD, grp=up['name'], uvs=(5, 7, 5))
    cube('pauld_' + side, (cx + sx * .6, 23.8, 0), (5.8, 2.6, 5.8), WHITE, vines, GOLD, grp=up['name'], uvs=(6, 3, 6))
    cube('pauld2_' + side, (cx + sx * 1.0, 25.4, 0), (4.8, 1.6, 4.8), FUR, feather, None, grp=up['name'], rot=(0, 0, sx * -10), uvs=(5, 2, 5))
    cube('arm_' + side, (cx, 15, 0), (3.8, 6, 3.8), WHITE, None, GOLD, grp=fo['name'], uvs=(4, 6, 4))
    cube('glove_' + side, (cx, 12.6, 0), (4.2, 3.2, 4.2), GLOVE, lambda f, i, j, fw, fh: (58, 58, 68) if f == 'front' and i in (1, 2) and j > 0 else None, GOLD, grp=fo['name'], uvs=(4, 3, 4))
    cube('cuff_' + side, (cx, 17.6, 0), (4.8, 1.2, 4.8), GOLD, grp=fo['name'], uvs=(5, 1, 5))
cx = 6
for k in range(4):   # open fingers of the thrust-out hand
    cube('finger%d' % k, (cx - 1.5 + k * 1.0, 10.0, 0), (.9, 2.4, 1.2), GLOVE, grp='fore_l', rot=(0, 0, (k - 1.5) * -10))

# ---------------------------------------------------------------- legs: black shorts, white thigh boots, gold cuffs, thigh straps
for side, lg, sh, sx in (('f', 'leg_f', 'shin_f', 1), ('b', 'leg_b', 'shin_b', -1)):
    cx = sx * 2
    cube('shorts_' + side, (cx, 10.2, 0), (4.6, 3.4, 4.6), BLACK, None, GOLD_D, grp=lg, uvs=(5, 3, 5))
    cube('thigh_' + side, (cx, 7.8, 0), (4.0, 4.4, 4.0), WHITE, vines, None, grp=lg, uvs=(4, 4, 4))
    cube('tstrap_' + side, (cx, 9.0, 0), (4.8, 1.1, 4.8), (66, 52, 44), None, GOLD, grp=lg, uvs=(5, 1, 5)); cube('tbuckle_' + side, (cx, 9.0, -2.6), (1.4, 1.2, .6), GOLD, grp=lg)
    cube('cuff_' + side, (cx, 5.6, 0), (5.4, 1.8, 5.4), WHITE, stripe(GOLD), GOLD, grp=sh, uvs=(5, 2, 5), rot=None)
    cube('shin_' + side, (cx, 2.8, 0), (4.0, 5.0, 4.0), WHITE, vines, None, grp=sh, uvs=(4, 5, 4))
    cube('foot_' + side, (cx, .8, -1.2), (4.2, 1.8, 6.0), WHITE, None, GOLD, grp=sh, uvs=(4, 2, 6)); cube('heel_' + side, (cx, 1.8, 2.0), (3.6, 3.6, 1.6), GOLD_D, grp=sh, uvs=(4, 4, 2))

# ---------------------------------------------------------------- spear: held in the right hand, ~45 degrees, tip up and out
hand = fk([-6, 12.6, 0], [(FORE_R['origin'], FORE_R['rotation']), (ARM_R['origin'], ARM_R['rotation']), (LEAN['origin'], LEAN['rotation'])])
sdir = norm([-.58, .72, -.2]); M = rotm(dirrot(sdir)); ex, ez = mv(M, [1, 0, 0]), mv(M, [0, 0, 1])
at = lambda t: add(hand, mul(sdir, t))
cube('s_shaft', at(6), (1.8, 36, 1.8), JADE_D, None, None, d=sdir, uvs=(2, 36, 2)); cube('s_grip', at(0), (2.6, 12, 2.6), GOLD, stripe(GOLD_D), None, d=sdir, uvs=(3, 12, 3))
cube('s_butt', at(-12.5), (2.6, 3, 2.6), GOLD, d=sdir, uvs=(3, 3, 3)); cube('s_butt2', at(-15), (1.2, 3, 1.2), (236, 252, 240), d=sdir, uvs=(1, 3, 1))
for i, t in enumerate((13.5, 16.5)): cube('s_ring%d' % i, at(t), (3.4, 1.6, 3.4), GOLD, None, GOLD_D, d=sdir, uvs=(3, 2, 3))
cube('s_sock', at(19.5), (3.0, 5, 3.0), GOLD, vines, GOLD_D, d=sdir, uvs=(3, 5, 3))
for k, (t, w, l) in enumerate(((24.5, 5.6, 4.6), (28.6, 6.6, 4.4), (32.4, 5.4, 4.2), (35.6, 3.4, 3.6), (38, 1.6, 2.6))):   # 3D leaf blade: two crossed lozenge stacks
    cube('s_bladeA%d' % k, at(t), (w, l, 1.0), (206, 242, 218), seams((250, 255, 252), (w // 2,)), None, d=sdir, uvs=(w, l, 1))
    cube('s_bladeB%d' % k, at(t), (1.0, l, w), (186, 232, 204), None, None, d=sdir, uvs=(1, l, w))
for sx in (-1, 1):   # gold swept wing-fins at the socket + feather leaf fins
    for k, (off, ang, ln) in enumerate(((2.6, .55, 7), (3.8, .9, 5.5))):
        dv = add(mul(sdir, math.cos(ang)), mul(ex, sx * math.sin(ang)))
        cube('s_fin%d%d' % (sx, k), add(at(21.5 + k * 1.2), mul(norm(dv), ln / 2 + off - 1.5)), (1.8, ln, 0.9), GOLD, stripe(GOLD_D), None, d=dv, uvs=(2, ln, 1))
for k in range(3):   # gold vine tendrils around the shaft
    a = k * 2.1; dv = add(sdir, add(mul(ex, math.cos(a) * .35), mul(ez, math.sin(a) * .35)))
    cube('s_vine%d' % k, add(at(5 + k * 3), add(mul(ex, math.cos(a) * 1.7), mul(ez, math.sin(a) * 1.7))), (.8, 4.5, .8), GOLD, d=dv, uvs=(1, 5, 1))

# ---------------------------------------------------------------- wind: translucent emissive ribbons spiralling the shaft + leaves drifting off the coat
for r in range(3):
    pts = []
    for j in range(13):
        t = -9 + j * 3.2; a = j * 0.95 + r * 2.1; rad = 2.2 + .1 * j
        pts.append(add(at(t), add(mul(ex, math.cos(a) * rad), mul(ez, math.sin(a) * rad))))
    chain('wind%d_' % r, pts, [.9] * 12, [.5] * 12, WIND, None, None, 0, None, ov=1.2, fx=True, alpha=170)
for k in range(9):
    a = k * 2.4; base = [-6 - 5 * math.cos(a) - k * 1.5, 22 - k * 1.8, 8 + 3 * math.sin(a) + k * 1.8]
    cube('leaf%d' % k, base, (2.6, .5, 1.6), (150, 232, 150), leafp, None, rot=(k * 31 % 90, k * 47 % 90, k * 23 % 60), fx=True, alpha=210, uvs=(3, 1, 2))
for k in range(3): cube('gust%d' % k, add(at(-4 + k * 16), mul(ex, 8 + k)), (.8, 7, .8), (200, 252, 210), d=add(sdir, mul(ez, .6)), fx=True, alpha=140, uvs=(1, 7, 1))

def tex(i, P, name, emissive=False):
    buf = io.BytesIO(); P.im.save(buf, 'PNG')
    return {'path': '', 'name': name, 'id': str(i), 'width': P.n, 'height': P.n, 'uv_width': P.n, 'uv_height': P.n, 'render_mode': 'emissive' if emissive else 'default', 'visible': True, 'internal': True, 'saved': False,
            'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}
model = {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': 'gale_lancer', 'resolution': {'width': S, 'height': S}, 'elements': els, 'outliner': top,
         'textures': [tex(0, main, 'gale_lancer.png'), tex(1, fxs, 'gale_lancer_wind.png', True)]}

if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha'); os.makedirs(out, exist_ok=True)
    json.dump(model, open(os.path.join(out, 'gale_lancer.bbmodel'), 'w')); main.im.save(os.path.join(out, 'gale_lancer_sheet.png')); fxs.im.save(os.path.join(out, 'gale_lancer_wind.png'))
    print('wrote', len(els), 'cubes; sheet rows used', main.y + main.row, '/', S, 'fx', fxs.y + fxs.row, '/ 64; hand', [round(x, 1) for x in hand])

"""Dawnbreaker Knight (UR warrior): bright white-and-gold plate, winged bucket helm with dark curls, soft radiant halo, big layered angel wings, flowing sunrise cape with ribbons,
dawnlight greatsword held up at arm's length (+x side), open reaching left hand (-x side), striding legs, emissive glow layer (halo, sun rays, blade glow, lightning).
Player cubes + extra cubes on one 256x256 main sheet (skin top-left 64x64) + a 256x256 emissive fx sheet. .bbmodel is written by this script (rule-15 fallback), not hand-modelled in the app.
Run: python3 tools/blockbench/gacha_new/dawnbreaker.py"""
import json, math, os, sys, io, base64, uuid
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); BB = os.path.join(HERE, '..')
sys.path.insert(0, BB); sys.path.insert(0, os.path.join(BB, '..')); sys.path.insert(0, HERE)
import gacha_characters as G
from cinder_sage import A          # gacha_art loaded without its import-time file writes

WHITE, GOLD, GOLD_D, GOLD_L = (255, 252, 246), (240, 190, 70), (184, 128, 40), (255, 234, 140)
ORANGE, ORANGE_D, ORANGE_L, CREAM, HAIR = (252, 122, 46), (222, 84, 36), (255, 170, 84), (255, 246, 222), (34, 24, 22)
PEACH = (222, 156, 120)
S = 256

# ------------------------------------------------------------------ small vector helpers (Blockbench rotation = Rz*Ry*Rx about the element origin)
add = lambda a, b: [x + y for x, y in zip(a, b)]
sub = lambda a, b: [x - y for x, y in zip(a, b)]
mul = lambda a, k: [x * k for x in a]
lerp = lambda a, b, t: [x + (y - x) * t for x, y in zip(a, b)]
def norm(a): n = math.sqrt(sum(x * x for x in a)) or 1; return [x / n for x in a]
def dirrot(d):   # euler that sends the cube's +y axis onto direction d
    d = norm(d); return (math.degrees(math.asin(max(-1, min(1, d[2])))), 0, math.degrees(math.atan2(-d[0], d[1])))
def rotz(p, o, deg):
    a = math.radians(deg); x, y = p[0] - o[0], p[1] - o[1]
    return [o[0] + x * math.cos(a) - y * math.sin(a), o[1] + x * math.sin(a) + y * math.cos(a), p[2]]

# ------------------------------------------------------------------ painting (warm shading: shadows slide to peach, not grey)
def mixc(a, b, t): return tuple(int(a[i] * (1 - t) + b[i] * t) for i in range(3))
STEP = {'top': 1.2, 'front': 1.0, 'back': 0.92, 'left': 0.84, 'right': 0.84, 'bottom': 0.6}
def shade(c, k):
    if k >= 1: return mixc(c, (255, 248, 222), min(.5, (k - 1) * 1.6))
    return mixc(tuple(int(v * (0.55 + 0.45 * k)) for v in c[:3]), PEACH, (1 - k) * 0.9)
def paint(im, u, v, w, h, d, base, pat=None, trim=None, alpha=None, flat=False):
    faces = {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}
    for f, (x0, y0, fw, fh) in faces.items():
        for j in range(fh):
            for i in range(fw):
                pc = pat(f, i, j, fw, fh) if pat else None
                if pc == 'CUT': im.putpixel((x0 + i, y0 + j), (0, 0, 0, 0)); continue
                c = pc if pc else base; a = 255
                if isinstance(c, tuple) and len(c) == 4: c, a = c[:3], c[3]
                if flat: col = tuple(c[:3])
                else:
                    k = STEP[f]
                    if pc is None and f not in ('top', 'bottom'):
                        if j == fh - 1 or i == fw - 1: k *= .88
                        elif i == 0 or j == 0: k *= 1.08
                    if trim and j == fh - 1 and f not in ('top', 'bottom'): c = trim
                    col = shade(c, k)
                im.putpixel((x0 + i, y0 + j), col + ((alpha if alpha is not None else a),))

class Sheet:
    def __init__(self, n=S): self.im = Image.new('RGBA', (n, n), (0, 0, 0, 0)); self.n, self.x, self.y, self.row = n, 0, 0, 0
    def alloc(self, w, h, d, keep=None):
        sw, sh = 2 * (w + d), d + h
        if self.x + sw > self.n: self.x, self.y, self.row = 0, self.y + self.row, 0
        if keep and self.y < keep and self.x < keep: self.x = keep          # skin lives top-left 64x64
        if self.x + sw > self.n: self.x, self.y, self.row = 0, self.y + self.row, 0
        assert self.y + sh <= self.n, 'sheet full'
        u, v = self.x, self.y; self.x += sw; self.row = max(self.row, sh); return u, v
main, fxs = Sheet(), Sheet()
els = []

def cube(name, c, s, col, pat=None, trim=None, rot=None, origin=None, d=None, inf=0, uvs=None, fx=False, alpha=None, flat=False):
    """centred cube: c centre, s size (x,y,z). d = direction for the +y axis. rot/origin = explicit rotation about origin (default: the centre)."""
    if d is not None: rot = dirrot(d)
    c, s = list(c), list(s)
    w, h, dd = (max(1, int(round(x))) for x in (uvs or s))
    P = fxs if fx else main
    u, v = P.alloc(w, h, dd, 64 if not fx else None)
    paint(P.im, u, v, w, h, dd, col, pat, trim, alpha, flat or fx)
    e = G.element(name, [c[i] - s[i] / 2 for i in range(3)], [c[i] + s[i] / 2 for i in range(3)], (u, v), inf, rot, origin or c)
    if fx:
        for f in e['faces'].values(): f['texture'] = 1
    els.append(e); return e
def seg(name, a, b, wd, dp, col, pat=None, trim=None, ov=0.0, **kw):
    dv = sub(b, a); ln = math.sqrt(sum(x * x for x in dv)) + ov
    kw.setdefault('uvs', (wd, ln, dp))
    return cube(name, lerp(a, b, .5), (wd, ln, dp), col, pat, trim, d=dv, **kw)

# ------------------------------------------------------------------ patterns
def sun(cx, cy, r):
    def p(f, i, j, fw, fh):
        if f != 'front': return None
        dx, dy = i - cx, j - cy; e = math.hypot(dx, dy)
        if e <= 1.3: return GOLD_L
        if 2.2 <= e <= 3.1: return GOLD
        if 3.1 < e <= r and (dx == 0 or dy == 0 or abs(dx) == abs(dy)): return GOLD
        return None
    return p
def edge(c, rows=True):
    return lambda f, i, j, fw, fh: c if f in ('front', 'back') and (i == 0 or i == fw - 1 or (rows and j == 0)) else None
def band(c, row):
    return lambda f, i, j, fw, fh: c if f != 'top' and f != 'bottom' and j == row else None
def combo(*ps):
    def p(f, i, j, fw, fh):
        for q in ps:
            r = q(f, i, j, fw, fh)
            if r: return r
        return None
    return p
def feather(tip, spine):   # +y of the cube points at the feather tip (j=0 is the tip end)
    def p(f, i, j, fw, fh):
        if f not in ('front', 'back'): return None
        if j <= 1: return tip
        if i == fw // 2 and j > 2: return spine
        return None
    return p
def cape_face(outer, lining, gold):
    def p(f, i, j, fw, fh):
        if f == 'front': return gold if (i == 0 or i == fw - 1 or j >= fh - 1) else lining
        if f == 'back': return gold if (j >= fh - 1 or (i + j) % 9 == 0) else (outer if i % 3 else None)
        return None
    return p
def curl(f, i, j, fw, fh): return (74, 50, 40) if (i + 2 * j) % 4 == 0 else None
def cloth_sun(f, i, j, fw, fh):
    if f not in ('front', 'back'): return None
    cx, cy = fw // 2, fh // 3; dx, dy = i - cx, j - cy; e = math.hypot(dx, dy)
    if e <= 2: return GOLD_L
    if 3.5 <= e <= 4.5: return GOLD
    if e <= 9 and (dx == 0 or dy == 0 or abs(dx) == abs(dy)): return GOLD
    if j >= fh - 1 or i == 0 or i == fw - 1: return GOLD_L
    return None
def blade(f, i, j, fw, fh):
    if f not in ('front', 'back'): return None
    if fw // 2 - 1 <= i <= fw // 2: return (255, 255, 252)
    return (255, 236, 150) if i in (0, fw - 1) else None

# ------------------------------------------------------------------ fx painters (emissive sheet): colour + alpha
def radial(r_in, r_out, core, rim, a_core=120):
    def p(f, i, j, fw, fh):
        if f not in ('front', 'back'): return 'CUT'
        dx, dy = i + .5 - fw / 2, j + .5 - fh / 2; e = math.hypot(dx, dy) / (fw / 2)
        if e > 1: return 'CUT'
        if e > r_out: return rim + (255,)
        if e > r_in: return rim + (170,)
        return core + (int(a_core * (1 - e * .75)),)
    return p
def ray(col, amax=230):   # j=0 is the far tip -> fades out toward the tip
    def p(f, i, j, fw, fh):
        if f not in ('front', 'back'): return 'CUT'
        return col + (int(amax * (j / max(1, fh - 1)) ** 1.5),)
    return p
def glowbox(col, amax):
    def p(f, i, j, fw, fh):
        if f not in ('front', 'back'): return 'CUT'
        t = 1 - abs(i + .5 - fw / 2) / (fw / 2); return col + (int(amax * t * t),)
    return p
def solid(col, a=255): return lambda f, i, j, fw, fh: col + (a,)

# ------------------------------------------------------------------ skin (dark skin, hair under the helm)
def dawn_skin():
    pal = (WHITE, GOLD_D, GOLD, HAIR, (110, 70, 40))
    skin = A.skin('ur', 0, out='dawnbreaker', pal=pal, hood=False, acc=GOLD)
    for y in range(skin.height):
        for x in range(skin.width):
            r, g, b, a = skin.getpixel((x, y))
            if a and abs(r - 240) < 30 and abs(g - 214) < 34 and abs(b - 196) < 36:
                k = (r - 200) / 40.0 + 0.55
                skin.putpixel((x, y), (int(150 * k + 20), int(98 * k + 14), int(66 * k + 8), 255))
    return skin

# ------------------------------------------------------------------ pose
SH_R, SH_L = (-6, 22, 0), (6, 22, 0)              # shoulders (R = -x side, the open reaching hand; L = +x side, the sword arm)
DL = norm((0.80, 0.50, -0.28))                    # sword arm: up and out, slightly forward
DR = norm((-0.84, 0.16, -0.52))                   # open arm: out and forward, palm open
HIP_R, HIP_L = (-2, 12, 0), (2, 12, 0)
LEG_R, LEG_L = (16, 0, 4), (-12, 0, -5)           # right (-x) leg strides forward, left leg back and out
HAND_L = add(SH_L, mul(DL, 11.6))                 # fist that holds the sword
HAND_R = add(SH_R, mul(DR, 11.6))
TILT = -9                                         # sword leans outward (top towards +x)

def build():
    skin = dawn_skin(); main.im.paste(skin, (0, 0))
    # ---- head: bucket helm with wing fins, visible face, dark curls
    cube('hair_back', (0, 27, 4.7), (8.6, 7, 2.4), HAIR, curl)
    for s in (-1, 1):
        for k, (y, z, r) in enumerate(((30.4, -1.6, 1.9), (28.8, 0.6, 2.0), (27, 2.2, 2.1), (25.4, 3.6, 2.0))):
            cube('curl%d_%d' % (s, k), (s * 5.0, y, z), (r, r, r), HAIR, curl, rot=(0, 0, 0))
        cube('curl_front%d' % s, (s * 3.0, 31.2, -4.9), (2.4, 1.6, 1.4), HAIR, curl)
    cube('helm_cap', (0, 33.2, 0), (9.6, 3.6, 9.6), WHITE, combo(edge(GOLD, False), band(GOLD, 0)))
    cube('helm_top', (0, 35.4, 0), (7.4, 1.2, 7.4), WHITE, None, GOLD)
    cube('helm_band', (0, 31.4, 0), (9.9, 1.1, 9.9), GOLD, None, GOLD_D)
    cube('helm_gem', (0, 31.5, -5.3), (1.8, 1.8, 0.8), GOLD_L)
    cube('helm_crest', (0, 36.9, -0.2), (1.4, 2.4, 6.4), GOLD, band(GOLD_L, 0))
    for s in (-1, 1):                       # wing fins on the helm, swept back and up
        for k, (a, ln) in enumerate(((52, 7.5), (30, 8.6), (10, 7.2))):
            ar = math.radians(a); dv = [s * math.cos(ar), math.sin(ar), .28]
            root = [s * 4.9, 32.6 - k * 1.5, 1.6 + k * .2]
            seg('hfin%d_%d' % (s, k), root, add(root, mul(norm(dv), ln)), 2.4, .9, WHITE, feather(GOLD, GOLD_L), ov=.4)
    # ---- gorget, cuirass, belt, tabard
    cube('gorget', (0, 23.4, 0), (9.9, 2.4, 5.9), WHITE, None, GOLD)
    cube('cuirass', (0, 18.6, 0), (10, 11, 6), WHITE, combo(sun(5, 5, 5), edge(GOLD, False)), GOLD)
    cube('chest_plate', (0, 21.4, -3.2), (7.6, 4, 0.9), WHITE, band(GOLD, 3), GOLD, uvs=(8, 4, 1))
    cube('belt', (0, 13, 0), (10.4, 2, 6.4), GOLD_D, band(GOLD, 0), GOLD)
    cube('belt_buckle', (0, 13, -3.5), (3.4, 3, 1), GOLD_L, band(GOLD, 0))
    cube('tabard', (0, 6.2, -3.5), (6.6, 12, 0.9), WHITE, combo(sun(3, 4, 3), edge(GOLD)), GOLD, uvs=(7, 12, 1))
    cube('tabard_b', (0, 7, 3.4), (6.6, 10, 0.9), WHITE, edge(GOLD), GOLD, uvs=(7, 10, 1))
    seg('tail_r', (-3.6, 12.6, -2.6), (-6.6, 3, -.6), 3, .8, WHITE, edge(GOLD), GOLD, ov=.4)
    seg('tail_l', (3.6, 12.6, -2.6), (7.4, 3.4, -1.4), 3, .8, WHITE, edge(GOLD), GOLD, ov=.4)
    seg('tasset_r', (-4.8, 13, -1), (-6.2, 6.5, 0), 3.2, 5, WHITE, None, GOLD, ov=.2)
    seg('tasset_l', (4.8, 13, -1), (6.2, 6.5, 0), 3.2, 5, WHITE, None, GOLD, ov=.2)
    # ---- layered pauldrons (3 gold-edged lames each)
    for s, sh in ((-1, SH_R), (1, SH_L)):
        for k, (w, y, h) in enumerate(((7.4, 25.6, 2.2), (8.6, 24.1, 1.8), (9.4, 22.7, 1.6))):
            cube('pauld%d_%d' % (s, k), (s * (5.6 + k * .9), y, 0), (w, h, 7.4 + k * .4), WHITE, combo(edge(GOLD, False), band(GOLD, 0)), GOLD, rot=(0, 0, -s * (12 + k * 8)))
        cube('pauld_gem%d' % s, (s * 7.6, 26.7, -2.7), (1.6, 1.6, 1.0), GOLD_L)
    # ---- right (-x) arm: open reaching hand; left (+x) arm: raised, holds the sword
    for tag, sh, dd in (('r', SH_R, DR), ('l', SH_L, DL)):
        arm = 'right' if tag == 'r' else 'left'
        a = add(sh, mul(dd, 1.4)); m = add(sh, mul(dd, 7)); b = add(sh, mul(dd, 11.6))
        seg('vamb_' + tag, a, m, 5.4, 5.4, WHITE, combo(edge(GOLD, False), band(GOLD, 3)), GOLD, ov=.4)
        seg('gaunt_' + tag, add(sh, mul(dd, 6.6)), add(sh, mul(dd, 11.2)), 5.2, 5.2, GOLD, band(GOLD_L, 1), GOLD_D, ov=.2)
        cube('elbow_' + tag, add(sh, mul(dd, 6.6)), (4.2, 4.2, 4.2), GOLD, None, GOLD_D, rot=dirrot(dd))
    # open hand: palm and four spread fingers + thumb, palm up and slightly forward
    hp = HAND_R; ang = math.degrees(math.atan2(DR[2], -DR[0]))
    cube('palm', add(hp, mul(DR, 1.2)), (3.2, 1.4, 3.6), GOLD, band(GOLD_L, 0), rot=(0, -ang, 0), origin=add(hp, mul(DR, 1.2)))
    for k in range(4):
        sp = (k - 1.5) * 20 + 0; fa = -ang + sp * .55
        base = add(hp, add(mul(DR, 3.0), [0, 0, (k - 1.5) * 0.85]))
        dv = [DR[0] * math.cos(math.radians(sp * .6)) , 0.12, DR[2] + math.sin(math.radians(sp)) * .9]
        seg('finger%d' % k, add(base, [0, 0, 0]), add(base, mul(norm(dv), 3.6 - abs(k - 1.5) * .35)), 1.0, 1.0, GOLD_L, band(GOLD, 0), ov=.2)
    seg('thumb', add(hp, add(mul(DR, 1.6), [0, .4, 1.8])), add(hp, add(mul(DR, 3.4), [0, 1.1, 3.6])), 1.0, 1.0, GOLD_L, ov=.2)
    # ---- legs: greaves, cuisses, knee cops, shin plates, sabatons; all rotate about the hip with the leg
    for s, hip, lr in ((-1, HIP_R, LEG_R), (1, HIP_L, LEG_L)):
        ro, og = tuple(lr), list(hip)
        part = lambda n, c, sz, col, pat=None, trim=None, uvs=None, inf=0: cube(n, add(hip, c), sz, col, pat, trim, rot=ro, origin=og, inf=inf, uvs=uvs)
        x = s * 2                           # leg centre x offset
        part('cuisse%d' % s, (0, -2.6, -0.1), (4.8, 6.2, 5.2), WHITE, edge(GOLD, False), GOLD)
        part('greave%d' % s, (0, -8.0, 0), (4.8, 8, 5.0), WHITE, combo(edge(GOLD, False), band(GOLD, 6)), GOLD)
        part('knee%d' % s, (0, -5.8, -2.9), (4.6, 3.6, 1.8), GOLD, band(GOLD_L, 0), GOLD_D)
        part('shin%d' % s, (0, -8.8, -2.9), (3.6, 6, 1.0), GOLD_D, edge(GOLD), None, uvs=(4, 6, 1))
        part('sabaton%d' % s, (0, -11.4, -1.0), (5, 2.4, 7.2), GOLD, band(GOLD_L, 0), GOLD_D)
        part('toe%d' % s, (0, -11.9, -5.3), (3.8, 1.5, 2.4), GOLD, None, GOLD_D)
        part('boot_cuff%d' % s, (0, -10.0, 0), (5.4, 1.2, 5.6), GOLD, None, GOLD_D, inf=0)
    # ---- wings: three layered tiers of feather cubes behind each shoulder
    tiers = ((8, 84, -8, 25, 17, 5.2, 4.4), (7, 72, 0, 17.5, 12, 5.9, 3.8), (6, 64, 8, 10.5, 8, 6.6, 3.2))
    for s in (-1, 1):
        for ti, (n, a0, a1, ln0, ln1, z, wd) in enumerate(tiers):
            for k in range(n):
                t = k / (n - 1); a = math.radians(a0 + (a1 - a0) * t); L = ln0 + (ln1 - ln0) * math.sin(t * math.pi) if False else ln0 - abs(t - .35) * (ln0 - ln1)
                root = [s * (4.8 + ti * .6), 24.4 - ti * .8, z]
                dv = [s * math.cos(a), math.sin(a), 0]
                tail = WHITE if (k + ti) % 2 == 0 else (250, 244, 236)
                seg('wing%d_%d_%d' % (s, ti, k), root, add(root, mul(norm(dv), L)), wd, .9, tail, feather(GOLD, (255, 226, 190) if ti else GOLD_L), ov=.3)
    # ---- cape: shoulder panel + fanned strips flowing out to the open-hand side + trailing ribbons
    cube('cape_top', (0, 20.4, 3.9), (11, 7, 1.2), ORANGE, cape_face(ORANGE, CREAM, GOLD_L), None)
    n = 9
    for k in range(n):
        t = k / (n - 1); x0 = -5.6 + 11.2 * t; root = [x0, 21.0, 4.3 + .3 * (k % 3)]
        w1, w2 = (1 - t) ** 1.4, t ** 2.2
        end = [x0 * 2.2 - 18 * w1 + 9 * w2, 2.5 + 15.5 * w1 - 1.5 * w2 + 2 * (k % 2), 10.5 + 3 * w1 + 2.2 * (k % 3) * .4]
        p1 = [lerp(root, end, .34)[0], 21 - (21 - end[1]) * .22 + 1.2 * w1, root[2] + (end[2] - root[2]) * .5]
        p2 = [lerp(root, end, .68)[0], 21 - (21 - end[1]) * .60 + 2.2 * w1, root[2] + (end[2] - root[2]) * .86]
        pts = [root, p1, p2, end]
        col = (ORANGE, ORANGE_L, ORANGE, CREAM, ORANGE_D)[k % 5]
        for i in range(3):
            seg('cape%d_%d' % (k, i), pts[i], pts[i + 1], 4.8 - i * .5, .9, col, cape_face(col, CREAM if k % 2 else ORANGE_L, GOLD_L), GOLD_L if i == 2 else None, ov=.8)
    for k, (x0, bend) in enumerate(((-4.5, -12), (1, 4), (5, 9))):   # ribbons that trail off the hem
        rr = [[x0, 14, 5.2], [x0 + bend * .35, 9, 8.4], [x0 + bend * .8, 4.6, 12.0], [x0 + bend * 1.2, 1.8, 15.0], [x0 + bend * 1.4, 4.0, 18.0]]
        for i in range(4): seg('rib%d_%d' % (k, i), rr[i], rr[i + 1], 1.8, .6, CREAM if k != 1 else ORANGE_L, band(GOLD, 0) if i == 3 else None, GOLD if i == 3 else None, ov=.5)
    # ---- dawnlight greatsword held up at arm's length (+x), leaning outward
    H = HAND_L
    def at(y, x=0, z=0): return rotz([H[0] + x, H[1] + y, H[2] + z], H, TILT)
    def sw(n, y, sz, col, pat=None, trim=None, x=0, z=0, fx=False, **kw):
        return cube(n, at(y, x, z), sz, col, pat, trim, rot=(0, 0, TILT), origin=at(y, x, z), fx=fx, **kw)
    sw('sw_grip', -1.4, (1.8, 8.4, 1.8), WHITE, band(GOLD, 1), GOLD, uvs=(2, 8, 2)); [sw('sw_wrap%d' % i, -4.2 + i * 2, (2.3, 0.7, 2.3), GOLD) for i in range(4)]
    sw('sw_pommel', -6.7, (3.4, 3.4, 3.4), GOLD, None, GOLD_D, uvs=(3, 3, 3)); sw('sw_pommel_gem', -6.7, (1.6, 1.6, 3.8), GOLD_L, uvs=(2, 2, 4))
    sw('sw_guard', 3.4, (13, 2, 2.6), GOLD, band(GOLD_L, 0), GOLD_D, uvs=(13, 2, 3))
    for s in (-1, 1):
        cube('sw_wing%d' % s, at(5.3, s * 6.9), (2, 4.2, 1.6), GOLD, band(GOLD_L, 0), GOLD_D, rot=(0, 0, TILT - s * 22), origin=at(5.3, s * 6.9), uvs=(2, 4, 2))
        for k in range(2):
            cube('sw_gf%d_%d' % (s, k), at(2.2 - k * 0.0, s * (2.8 + 2.2 * k), 1.8), (3, 0.8, 1), WHITE, feather(GOLD, GOLD_L), rot=(0, 0, TILT + s * (18 + 14 * k)), origin=at(2.2, s * (2.8 + 2.2 * k), 1.8), uvs=(3, 1, 1)) if False else None
    sw('sw_sun', 3.4, (3.6, 3.6, 1.0), GOLD_L, sun(1, 1, 1), GOLD, z=-1.8, uvs=(4, 4, 1))
    sw('sw_ricasso', 6.5, (3.4, 3.4, 1.6), GOLD, band(GOLD_L, 0), GOLD_D, uvs=(3, 3, 2))
    sw('sw_blade', 15.2, (3.8, 15, 1.2), (255, 248, 218), blade, GOLD_L, uvs=(4, 15, 1))
    sw('sw_blade2', 24.4, (3.4, 4.2, 1.1), (255, 248, 218), blade, None, uvs=(3, 4, 1))
    sw('sw_tip', 27.6, (2.2, 2.4, 1.0), CREAM, None, None, uvs=(2, 2, 1))
    sw('sw_tip2', 29.4, (1.2, 1.4, .9), CREAM, None, None, uvs=(1, 1, 1))
    # ---- emissive layer: blade glow, lightning, halo disc, sun-ray backdrop, chest and gem glow
    sw('fx_blade_glow', 16.5, (8, 28, 3), (255, 226, 130), glowbox((255, 226, 130), 32), None, fx=True, uvs=(9, 28, 3))
    sw('fx_blade_core', 16.5, (4.6, 28, 1.6), (255, 255, 240), glowbox((255, 255, 240), 40), None, fx=True, uvs=(5, 28, 2))
    for k in range(2):   # lightning streaks winding up the blade
        pts = [at(3 + k * 2.4 + j * 5, (-1) ** (j + k) * 2.3, -1.5 + (k - .5) * 1.4) for j in range(6)]
        for i in range(5): seg('fx_zap%d_%d' % (k, i), pts[i], pts[i + 1], .7, .7, (255, 250, 190), solid((255, 250, 190), 235), fx=True, ov=.5)
    hc = [0, 30.4, 8.6]
    cube('fx_halo', hc, (24, 24, .8), (255, 236, 150), radial(.8, .93, (255, 236, 160), (255, 214, 90), 40), None, fx=True, uvs=(24, 24, 1))
    if False: cube('fx_halo_in', add(hc, [0, 0, -.5]), (17, 17, .6), (255, 244, 190), radial(1.1, 1.1, (255, 246, 200), (255, 246, 200), 38), None, fx=True, uvs=(17, 17, 1))
    for k in range(16):   # sun rays behind the figure; the halo rays are short and bright, the backdrop rays long and soft
        a = math.radians(k * 22.5 + 11); long_ = k % 2 == 0
        r0, r1 = 12.4, 12.4 + (9 if long_ else 5)
        p0 = [hc[0] + r0 * math.cos(a), hc[1] + r0 * math.sin(a), hc[2] + .2]; p1 = [hc[0] + r1 * math.cos(a), hc[1] + r1 * math.sin(a), hc[2] + .2]
        seg('fx_hray%d' % k, p0, p1, 1.6 if long_ else 1.1, .5, (255, 220, 100), ray((255, 222, 110), 235), fx=True, uvs=(2, r1 - r0, 1))
    for k in range(10):
        a = math.radians(-8 + k * 20); L = 30 + (k % 3) * 6
        c0 = [4, 25, 12.5]; p1 = [c0[0] + L * math.cos(a), c0[1] + L * math.sin(a), 12.5]
        seg('fx_bray%d' % k, c0, p1, 2.2, .5, (255, 210, 110), ray((255, 214, 120), 85), fx=True, uvs=(2, L, 1))
    cube('fx_chest', [0, 18.8, -3.55], (8, 8, .5), (255, 232, 140), radial(1.1, 1.1, (255, 236, 150), (255, 236, 150), 40), None, fx=True, uvs=(8, 8, 1))
    cube('fx_gem', [0, 31.5, -5.8], (3.4, 3.4, .5), (255, 236, 150), radial(1.1, 1.1, (255, 244, 190), (255, 244, 190), 160), None, fx=True, uvs=(3, 3, 1))
    cube('fx_hand', add(HAND_R, mul(DR, 3)), (6.4, 3.4, 6.4), (255, 232, 150), radial(1.1, 1.1, (255, 236, 160), (255, 236, 160), 70), None, fx=True, uvs=(6, 3, 6)) if False else None

def tex(i, P, name, emissive=False):
    buf = io.BytesIO(); P.im.save(buf, 'PNG')
    return {'path': '', 'name': name, 'id': str(i), 'width': S, 'height': S, 'uv_width': S, 'uv_height': S, 'render_mode': 'emissive' if emissive else 'default', 'visible': True, 'internal': True, 'saved': False,
            'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}

def dawn():
    build()
    pose = {'left_arm': (dirrot([-DL[0], -DL[1], -DL[2]]), SH_L), 'left_sleeve': (dirrot([-DL[0], -DL[1], -DL[2]]), SH_L), 'right_arm': (dirrot([-DR[0], -DR[1], -DR[2]]), SH_R), 'right_sleeve': (dirrot([-DR[0], -DR[1], -DR[2]]), SH_R),
            'right_leg': (LEG_R, HIP_R), 'right_pants': (LEG_R, HIP_R), 'left_leg': (LEG_L, HIP_L), 'left_pants': (LEG_L, HIP_L)}
    pl = [G.element(*p) for p in G.PLAYER]
    for e in pl:
        if e['name'] in pose: e['rotation'], e['origin'] = list(pose[e['name']][0]), list(pose[e['name']][1])
    allel = pl + els
    model = {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': 'dawnbreaker', 'resolution': {'width': S, 'height': S}, 'elements': allel, 'outliner': [e['uuid'] for e in allel],
             'textures': [tex(0, main, 'dawnbreaker.png'), tex(1, fxs, 'dawnbreaker_glow.png', True)]}
    return model, main.im

if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha'); os.makedirs(out, exist_ok=True)
    m, sheet = dawn()
    json.dump(m, open(os.path.join(out, 'dawnbreaker.bbmodel'), 'w')); sheet.save(os.path.join(out, 'dawnbreaker_sheet.png')); fxs.im.save(os.path.join(out, 'dawnbreaker_glow.png'))
    print('wrote', len(m['elements']), 'cubes; main rows', main.y + main.row, 'fx rows', fxs.y + fxs.row)

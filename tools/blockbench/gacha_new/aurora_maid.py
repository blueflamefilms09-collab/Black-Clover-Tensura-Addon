"""Aurora Maid (SSR healer): white+teal long maid dress with frilled apron and lace, long pastel hair blue->pink, white flower headdress, glowing lantern, silver tray with a potion, ribbon-like aurora.
Same format as tools/blockbench/gacha_characters.py tidecaller10 (player cubes + extra cubes on one 256 sheet). Written as .bbmodel by this script (rule-15 fallback, not hand-modelled in the app).
The lantern/tray/potion shape is also modelled in Blender (tools/blender/gacha_aurora_maid_prop.py). Run: python3 tools/blockbench/gacha_new/aurora_maid.py"""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..')); sys.path.insert(0, os.path.join(HERE, '..', '..'))
import cinder_sage as CS            # reuses build256 and the side-effect-free gacha_art loader
from cinder_sage import A, build256
from gacha_characters import hsh

import math
TEAL, TEAL_D, TEAL_L = (34, 112, 110), (20, 74, 82), (60, 160, 150)
WHITE, CREAM, LACE = (244, 242, 248), (226, 220, 232), (252, 250, 255)
GOLD, SILVER, BLACK = (214, 176, 96), (196, 204, 216), (30, 26, 34)
BLUE, PINK = (146, 172, 238), (244, 150, 212)

def lerp(a, b, t): t = max(0, min(1, t)); return tuple(int(a[i] * (1 - t) + b[i] * t) for i in range(3))
def hairgrad(off, total, wave=0.0, cut=0.0, seed=0):
    """blue at the crown -> pink at the tips; (off + j)/total is the height of the pixel inside the whole hair length."""
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return lerp(BLUE, PINK, off / total)
        t = (off + j) / total
        if cut and t > 0.8 and hsh(i, j, seed) < cut * (t - 0.8) * 5: return 'CUT'
        c = lerp(BLUE, PINK, t + 0.08 * ((i + j) % 3 - 1) * 0)
        return tuple(min(255, int(v * (1.1 if (i + j // 2) % 4 == 0 else 1.0))) for v in c)
    return p
def lace_hem(n=2, col=LACE, cut=0.0, seed=0):
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom') or j < fh - n: return None
        if (i % 2 == 1) and j == fh - 1: return 'CUT' if cut else col
        return col
    return p
def vseam(col, step=3, off=1):
    def p(f, i, j, fw, fh):
        return col if f in ('front', 'back') and (i % step == off) and j > 1 else None
    return p
def gold_scroll(col=GOLD):
    def p(f, i, j, fw, fh):
        if f in ('front', 'back') and j >= 1 and ((i + j) % 4 == 0 and (i * 3 + j) % 5 < 2): return col
        return None
    return p
def combo(*ps):
    def p(f, i, j, fw, fh):
        for q in ps:
            r = q(f, i, j, fw, fh)
            if r: return r
        return None
    return p
def glass(col, glow):
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return glow
        return glow if 0 < i < fw - 1 and 0 < j < fh - 1 else col
    return p
def ribbon(c1, c2, cut=0.45, seed=0):
    def p(f, i, j, fw, fh):
        if hsh(i, j, seed) < cut or (i + j) % 3 == 0: return 'CUT'
        return lerp(c1, c2, j / max(1, fh - 1))
    return p

def rotm(r):
    """Blockbench ZYX euler (degrees) -> 3x3 matrix (Rz*Ry*Rx)."""
    x, y, z = (math.radians(v) for v in r)
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    Rx = [[1, 0, 0], [0, cx, -sx], [0, sx, cx]]; Ry = [[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]; Rz = [[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]
    mm = lambda A, B: [[sum(A[i][k] * B[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
    return mm(Rz, mm(Ry, Rx))
def rot_pt(p, r, o):
    m = rotm(r); d = [p[i] - o[i] for i in range(3)]
    return tuple(o[i] + sum(m[i][k] * d[k] for k in range(3)) for i in range(3))

def filigree(col=GOLD):
    """thin gold vine band + curl dots, repeating (not a checkerboard)"""
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom') or j < 1 or j > fh - 3: return None
        a, b = i % 8, j % 7
        if (b == 3 and a in (0, 1, 2, 3, 5)) or (b == 2 and a in (4, 6)) or (b == 4 and a in (4, 6)) or (b == 5 and a == 5) or (b == 1 and a == 2): return col
        return None
    return p
def lace_dots(col=LACE):
    def p(f, i, j, fw, fh):
        return col if f not in ('top', 'bottom') and (i % 3 == 1 and j % 3 == 1) else None
    return p
def petticoat(n=3, seed=3):
    """white lace petticoat: scalloped, ragged bottom rows, bright"""
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return None
        if j >= fh - n:
            if (i % 3 == 1 and j == fh - 1) or (hsh(i, j, seed) < 0.18 and j == fh - 1): return 'CUT'
            return (255, 255, 255) if (i + j) % 2 else (240, 244, 255)
        return None
    return p
def gold_edge(n=1):
    def p(f, i, j, fw, fh):
        return GOLD if f not in ('top', 'bottom') and j >= fh - n else None
    return p
def halo(col, cut=0.5, seed=0):
    """dithered translucent aura cube"""
    def p(f, i, j, fw, fh):
        return col if (i + 2 * j + seed) % 4 == 0 else 'CUT'
    return p

def catmull(pts, n):
    out = []
    P = [pts[0]] + list(pts) + [pts[-1]]
    for s in range(len(pts) - 1):
        a, b, c, d = P[s], P[s + 1], P[s + 2], P[s + 3]
        for k in range(n):
            t = k / n; t2, t3 = t * t, t * t * t
            out.append(tuple(0.5 * ((2 * b[i]) + (-a[i] + c[i]) * t + (2 * a[i] - 5 * b[i] + 4 * c[i] - d[i]) * t2 + (-a[i] + 3 * b[i] - 3 * c[i] + d[i]) * t3) for i in range(3)))
    out.append(pts[-1]); return out
def chain(name, pts, per, width, c1, c2, E, seed=0, seg=3.0, th=0.8, taper=True):
    """continuous curved ribbon: thin flat segments laid along a smooth curve, each tilted to the tangent; colour fades c1 -> c2, ends taper."""
    cur = catmull(pts, per); els = []
    for k in range(len(cur) - 1):
        a, b = cur[k], cur[k + 1]; t = k / max(1, len(cur) - 2)
        d = [b[i] - a[i] for i in range(3)]; L = math.sqrt(sum(v * v for v in d)) or 1; d = [v / L for v in d]
        phi = -math.degrees(math.asin(max(-1, min(1, d[2])))); theta = math.degrees(math.atan2(d[1], d[0]))
        c = tuple((a[i] + b[i]) / 2 for i in range(3)); w = width * (0.45 + 0.55 * math.sin(math.pi * min(1, t * 0.9 + 0.1)) if taper else 1)
        w = max(1.0, w); col = lerp(c1, c2, t)
        sl = max(seg, L * 1.25)
        els.append(E('%s_%d' % (name, k), (c[0] - sl / 2, c[1] - w / 2, c[2] - th / 2), (c[0] + sl / 2, c[1] + w / 2, c[2] + th / 2), col, 0, (0, phi, theta), c,
                     pat=lambda f, i, j, fw, fh, col=col: (255, 255, 255) if (i + j + k) % 5 == 0 else None))
    return els
def sparkle(name, c, s, col, E):
    return [E(name + '_h', (c[0] - s, c[1] - 0.4, c[2] - 0.4), (c[0] + s, c[1] + 0.4, c[2] + 0.4), col, 0),
            E(name + '_v', (c[0] - 0.4, c[1] - s, c[2] - 0.4), (c[0] + 0.4, c[1] + s, c[2] + 0.4), col, 0)]

# arm poses: (rot, pivot at the shoulder). The lantern arm is the +x one (viewer's left, as on the card), the tray arm is -x and raised high.
POSE_L = ((58, 0, 22), (6, 28.5, 0))      # lantern arm: forward and a little out
POSE_R = ((12, 0, -118), (-6, 28.5, 0))     # tray arm: raised high, tray over the head

def aurora_maid():
    pal = (TEAL, TEAL_D, WHITE, BLUE, (226, 120, 190))
    skin = A.skin('ssr', 4, out='aurora_maid_tmp', pal=pal, hood=False, acc=(244, 150, 212))
    # ---- face: gentle soft smile (small coral line), clear eyes with highlight, soft brows
    px = skin.putpixel
    for x in (9, 10, 13, 14): px((x, 11), (118, 132, 188, 255))                        # brows, soft periwinkle
    for x0 in (9, 13):                                                                 # eyes: dark lash row over a bright two-tone iris with a white catch-light
        px((x0, 12), (62, 52, 112, 255)); px((x0 + 1, 12), (62, 52, 112, 255))
        px((x0, 13), (150, 205, 255, 255)); px((x0 + 1, 13), (176, 132, 236, 255))
    px((9, 13), (235, 248, 255, 255)); px((13, 13), (235, 248, 255, 255))
    px((8, 13), (240, 176, 176, 255)); px((15, 13), (240, 176, 176, 255))              # blush
    px((9, 14), (244, 196, 188, 255)); px((14, 14), (244, 196, 188, 255))
    px((11, 14), (236, 170, 168, 255)); px((12, 14), (236, 170, 168, 255)); px((10, 14), (244, 200, 188, 255)); px((13, 14), (244, 200, 188, 255)); px((10, 13), (246, 214, 198, 255)) if False else None
    px((11, 15), (246, 214, 198, 255)); px((12, 15), (246, 214, 198, 255))
    # ---- head hair: pink strands blending in at the ends (sides and back lower rows, side locks)
    for (x0, y0) in ((0, 8), (16, 8), (24, 8)):
        for y in range(y0 + 4, y0 + 8):
            for x in range(x0, x0 + 8):
                c = skin.getpixel((x, y))
                if c[3] and c[2] > 200 and c[0] < 200: px((x, y), lerp(c[:3], PINK, 0.35 + 0.22 * (y - y0 - 4)) + (255,))
    for y in range(11, 16):
        for x in (8, 15):
            c = skin.getpixel((x, y))
            if c[3] and c[2] > 200 and c[0] < 200: px((x, y), lerp(c[:3], PINK, 0.4) + (255,))
    U = 6.0   # whole upper body lifted so the figure is taller and long-legged; skirt/legs/shoes are written in absolute heights (up=False)
    def E(n, f, t, c, inf=0, rot=None, org=None, pat=None, trim=None, hang=0, up=True):
        d = U if up else 0
        f = (f[0], f[1] + d, f[2]); t = (t[0], t[1] + d, t[2])
        if org: org = (org[0], org[1] + d, org[2])
        return (n, f, t, c, pat, trim, hang, inf, rot, org)
    H = 40.0
    HAIR_B = lambda off, cut=0.0, seed=0: hairgrad(off, H, cut=cut, seed=seed)
    SKIN_T = (246, 216, 196)
    ex = []; A_ = ex.append
    # ---- hair: cap + back curtain (kept short enough to leave the waist bow visible) + long streaming strands lifted off the body
    A_(E('hair_cap', (-4.4, 27.5, -4.4), (4.4, 32.6, 4.6), BLUE, 0, pat=HAIR_B(0)))
    A_(E('hair_back_a', (-4.6, 21.5, 3.8), (4.6, 28, 6), BLUE, 0, pat=HAIR_B(6)))
    # long strands streaming out to both sides (lift from the card): blue at the root, pink toward the ends, curling away
    strands = [(1, 24, 14, 22, 0, -24, 6, 11), (1, 22, 10, 24, 0, -42, 12, 31), (1, 20, 7, 26, 0, -56, 14, 33),
               (-1, 24, 12, 22, 0, -26, 8, 41), (-1, 22, 9, 24, 0, -44, 10, 52), (-1, 19, 6, 26, 0, -60, 14, 63)]
    for k, (sd, y0, ln, off, rx, rz, z0, seed) in enumerate(strands):
        x0 = sd * 7.0
        A_(E('str_%d' % k, (x0 - 1.1, y0 - ln, z0 - 1.5), (x0 + 1.1, y0, z0 + 1.5), PINK, 0, (rx + 8 * (k % 3), 0, sd * -rz * 0.5 * -1), (x0, y0, z0), pat=HAIR_B(off, 0.5, seed)))
    A_(E('lock_l', (4.1, 18, -4.2), (5.3, 30, -1.2), BLUE, 0, pat=HAIR_B(2)))
    A_(E('lock_r', (-5.3, 18, -4.2), (-4.1, 30, -1.2), BLUE, 0, pat=HAIR_B(2)))
    A_(E('lock_l_tip', (4.3, 11, -4.0), (5.3, 18.5, -1.6), PINK, 0, (0, 0, -6), (4.8, 18.5, -3), pat=HAIR_B(24, 0.5, 5)))
    A_(E('lock_r_tip', (-5.3, 11, -4.0), (-4.3, 18.5, -1.6), PINK, 0, (0, 0, 6), (-4.8, 18.5, -3), pat=HAIR_B(24, 0.5, 6)))
    # ---- white flower headdress: bright ruffled bonnet band, big lily + leaves, teal ribbon bow with tails on the +x side
    A_(E('bonnet_band', (-4.9, 30.2, -4.9), (4.9, 32.8, 4.9), (255, 255, 255), 0, pat=lace_hem(1, LACE)))
    A_(E('bonnet_frill', (-5.6, 29.4, -5.6), (5.6, 31, 5.6), (255, 255, 255), 0, trim=LACE, pat=lace_hem(2, (255, 255, 255), 0.35, 8)))
    A_(E('bonnet_ruffle', (-5.2, 32.4, -5.2), (5.2, 33.6, 5.2), LACE, 0, pat=lace_hem(1, (255, 255, 255), 0.5, 9)))
    A_(E('bow_loop_a', (5.2, 30.2, -4.4), (9.4, 34, -1.4), TEAL, 0, (0, 0, -22), (5.4, 31, -3), trim=TEAL_D, pat=combo(vseam(TEAL_L, 3, 1))))
    A_(E('bow_loop_b', (5.2, 27.4, -4.4), (9, 31, -1.6), TEAL, 0, (0, 0, 24), (5.4, 30, -3), trim=TEAL_D, pat=combo(vseam(TEAL_L, 3, 1))))
    A_(E('bow_knot', (4.8, 29.8, -3.9), (6.4, 32, -1.9), TEAL_L, 0, trim=TEAL_D))
    A_(E('bow_tail_a', (6, 20, -3.9), (7.8, 29.8, -2.5), TEAL, 0, (0, 0, -8), (6.6, 29.8, -3.2), pat=ribbon(TEAL, TEAL_L, 0.0), trim=TEAL_D))
    A_(E('bow_tail_b', (4.8, 22, -4.1), (6.4, 29.8, -2.9), TEAL, 0, (0, 0, 6), (5.6, 29.8, -3.5), pat=ribbon(TEAL_L, TEAL, 0.0), trim=TEAL_D))
    for k, (dx, dz, rx, rz) in enumerate(((0, 0, 0, 0), (-2.6, 0.8, 0, 24), (2.4, 0.8, 0, -24), (0, 1.8, 38, 0), (0, -1.0, -38, 0))):   # lily: 5 petals around a gold core
        A_(E('lily_p%d' % k, (3.6 + dx, 33.0, -5.6 + dz), (6.2 + dx, 37.2, -3.8 + dz), (255, 255, 255), 0, (rx, 0, rz), (4.9 + dx, 33.2, -4.7 + dz), trim=(236, 232, 246)))
    A_(E('lily_core', (4.3, 33.4, -5.0), (5.5, 35, -4.0), (255, 214, 110), 0))
    A_(E('leaf_a', (6.4, 31.8, -5.4), (8.8, 33.4, -4.2), (70, 160, 110), 0, (0, 0, 28), (6.8, 32, -4.8)))
    A_(E('leaf_b', (1.8, 31.8, -5.4), (4.2, 33.2, -4.2), (70, 160, 110), 0, (0, 0, -28), (4.0, 32, -4.8)))
    # ---- bodice, collar, big teal neck bow, lily cluster, chest chain, apron bib, back sash + big back bow
    A_(E('bodice', (-4.35, 12, -2.35), (4.35, 24, 2.35), TEAL, 0, pat=combo(vseam(TEAL_D, 4, 0), filigree())))
    A_(E('collar', (-3.6, 23.4, -2.9), (3.6, 25.4, 2.9), (255, 255, 255), 0, trim=LACE))
    A_(E('neck_bow_l', (-3.6, 18.4, -3.6), (-0.4, 21.6, -2.4), TEAL, 0, (0, 0, 14), (-0.8, 21.6, -3), trim=TEAL_D, pat=vseam(TEAL_L, 3, 1)))
    A_(E('neck_bow_r', (0.4, 18.4, -3.6), (3.6, 21.6, -2.4), TEAL, 0, (0, 0, -14), (0.8, 21.6, -3), trim=TEAL_D, pat=vseam(TEAL_L, 3, 1)))
    A_(E('neck_knot', (-1.0, 18.8, -3.9), (1.0, 21.2, -2.9), TEAL_L, 0, trim=TEAL_D))
    A_(E('neck_gem', (-0.8, 15.8, -3.7), (0.8, 17.8, -3.0), (110, 240, 210), 0))
    A_(E('bib', (-3.2, 13, -3.2), (3.2, 23.4, -2.6), (255, 255, 255), 0, trim=LACE, pat=combo(filigree(), lace_hem(2, LACE))))
    A_(E('bib_frill', (-3.9, 21.8, -3.7), (3.9, 23.2, -2.7), (255, 255, 255), 0, trim=LACE, pat=lace_hem(1, LACE, 0.4, 12)))
    A_(E('bib_strap_l', (1.8, 22, -3.2), (3.4, 24.6, 1), (255, 255, 255), 0)); A_(E('bib_strap_r', (-3.4, 22, -3.2), (-1.8, 24.6, 1), (255, 255, 255), 0))
    chain_pts = [(-2.6, 21.6), (-2.0, 19.6), (-1.0, 18.4), (0, 18.0), (1.0, 18.4), (2.0, 19.6), (2.6, 21.6)]
    for k, (cx, cy) in enumerate(chain_pts): A_(E('chest_chain_%d' % k, (cx - 0.5, cy - 0.5, -3.9), (cx + 0.5, cy + 0.5, -3.3), GOLD, 0))
    for k, (dx, dz, rz, ry) in enumerate(((0, 0, 70, 0), (-1.0, 0, 20, 0), (1.0, 0, -20, 0))):          # lily cluster on the chest (3 blooms)
        A_(E('chest_lily_%d' % k, (-3.4 + dx * 2 + 1.2, 13.4 - 0.2 * k, -4.8 + dz), (-0.6 + dx * 2 + 1.2, 16.8 - 0.2 * k, -3.6 + dz), (255, 240, 248), 0, (0, 0, rz), (-1.7 + dx * 2 + 1.2, 14.2, -4.0), trim=(236, 232, 246)))
    A_(E('chest_lily_core', (-0.4, 15.0, -4.9), (0.8, 16.2, -4.0), (255, 214, 110), 0))
    A_(E('chest_leaf_a', (-3.6, 13.0, -4.6), (-1.0, 14.4, -3.8), (70, 160, 110), 0, (0, 0, 30), (-1.2, 13.6, -4.2)))
    A_(E('chest_leaf_b', (1.0, 13.0, -4.6), (3.6, 14.4, -3.8), (70, 160, 110), 0, (0, 0, -30), (1.2, 13.6, -4.2)))
    A_(E('sash', (-4.8, 11.4, -3.0), (4.8, 14.4, 3.0), TEAL_D, 0, trim=GOLD, pat=lambda f, i, j, fw, fh: GOLD if f in ('front', 'back') and i in (fw // 2 - 1, fw // 2) and j in (1, 2) else None))
    A_(E('apron_sash', (-4.9, 10.2, -3.2), (4.9, 12.2, 3.2), (255, 255, 255), 0, trim=LACE))
    # back: big teal bow over a white apron-sash bow, long tails over the skirt
    A_(E('back_bow_wl', (0.6, 9.4, 3.4), (8.4, 14.6, 5.0), (255, 255, 255), 0, (0, 0, -24), (1.2, 12, 4.0), trim=LACE))
    A_(E('back_bow_wr', (-8.4, 9.4, 3.4), (-0.6, 14.6, 5.0), (255, 255, 255), 0, (0, 0, 24), (-1.2, 12, 4.0), trim=LACE))
    A_(E('back_bow_l', (0.8, 12.6, 4.6), (9.8, 18.6, 6.6), TEAL_L, 0, (0, 0, -26), (1.4, 14.6, 5.2), trim=TEAL_D, pat=combo(vseam(TEAL, 3, 1), gold_edge(1))))
    A_(E('back_bow_r', (-9.8, 12.6, 4.6), (-0.8, 18.6, 6.6), TEAL_L, 0, (0, 0, 26), (-1.4, 14.6, 5.2), trim=TEAL_D, pat=combo(vseam(TEAL, 3, 1), gold_edge(1))))
    A_(E('back_bow_knot', (-1.8, 13.4, 4.4), (1.8, 17.8, 7.0), TEAL_L, 0, trim=TEAL_D, pat=lambda f, i, j, fw, fh: GOLD if f == 'back' and i == fw // 2 and j == fh // 2 else None))
    A_(E('back_tail_l', (1.0, 12.6, 6.4), (4.6, 21.0, 7.3), TEAL, 0, (0, 0, -9), (2.6, 21.0, 6.8), trim=GOLD, pat=combo(vseam(TEAL_L, 3, 1), gold_edge(1)), up=False))
    A_(E('back_tail_r', (-4.6, 12.6, 6.4), (-1.0, 21.0, 7.3), TEAL, 0, (0, 0, 9), (-2.6, 21.0, 6.8), trim=GOLD, pat=combo(vseam(TEAL_L, 3, 1), gold_edge(1)), up=False))
    # ---- skirt: four teal gold-embroidered tiers widening to a flared hem over a scalloped white petticoat, tall white apron front, teal side flares, long back train
    GE = lambda sd: combo(vseam(TEAL_D, 4, sd), filigree(), gold_edge(1))
    A_(E('skirt_a', (-5.8, 16.6, -4.0), (5.8, 21.2, 4.0), TEAL, 0, pat=GE(1), up=False))
    A_(E('skirt_b', (-7.8, 11.4, -5.4), (7.8, 17.4, 5.4), TEAL, 0, pat=GE(2), up=False))
    A_(E('skirt_c', (-9.6, 7.4, -6.8), (9.6, 12.4, 6.8), TEAL, 0, pat=GE(1), up=False))
    A_(E('skirt_d', (-11.0, 4.6, -7.8), (11.0, 8.6, 7.8), TEAL, 0, pat=GE(2), up=False))
    A_(E('petti_hem', (-11.8, 3.2, -8.6), (11.8, 5.4, 8.6), (255, 255, 255), 0, trim=LACE, pat=petticoat(3, 4), up=False))
    for sd in (1, -1):    # flared side panels so the hem swings wide
        nm = 'l' if sd > 0 else 'r'
        A_(E('flare_' + nm, (10.4 if sd > 0 else -15.0, 4.2, -4.6), (15.0 if sd > 0 else -10.4, 13.0, 4.6), TEAL, 0, (0, 0, -18 * sd), (10.4 * sd, 13.0, 0), pat=combo(filigree(), gold_edge(1)), trim=GOLD, up=False))
        A_(E('flare_pet_' + nm, (11.2 if sd > 0 else -16.0, 3.4, -4.2), (16.0 if sd > 0 else -11.2, 6.2, 4.2), (255, 255, 255), 0, (0, 0, -18 * sd), (11.2 * sd, 13.0, 0), pat=petticoat(2, 7), up=False))
    A_(E('apron_0', (-4.0, 17.0, -4.6), (4.0, 21.0, -4.1), (255, 255, 255), 0, trim=LACE, pat=combo(filigree((226, 192, 120)), lace_hem(1, LACE)), up=False))
    A_(E('apron_1', (-4.8, 11.8, -6.0), (4.8, 17.6, -5.4), (255, 255, 255), 0, trim=LACE, pat=combo(filigree((226, 192, 120)), lace_hem(2, LACE)), up=False))
    A_(E('apron_2', (-5.6, 7.6, -7.4), (5.6, 12.6, -6.8), (255, 255, 255), 0, trim=LACE, pat=combo(filigree((226, 192, 120)), lace_hem(2, LACE)), up=False))
    A_(E('apron_3', (-6.4, 4.8, -8.4), (6.4, 8.8, -7.8), (255, 255, 255), 0, trim=LACE, pat=combo(filigree((226, 192, 120)), lace_hem(2, LACE)), up=False))
    A_(E('apron_frill_a', (-5.4, 16.6, -6.4), (5.4, 18.0, -5.4), (255, 255, 255), 0, trim=LACE, pat=lace_hem(1, LACE, 0.4, 5), up=False))
    A_(E('apron_frill_b', (-6.2, 12.0, -7.8), (6.2, 13.4, -6.6), (255, 255, 255), 0, trim=LACE, pat=lace_hem(1, LACE, 0.5, 6), up=False))
    A_(E('apron_frill_c', (-7.0, 8.2, -8.8), (7.0, 9.6, -7.6), (255, 255, 255), 0, trim=LACE, pat=lace_hem(1, LACE, 0.5, 8), up=False))
    A_(E('apron_bow_l', (-4.0, 17.6, -5.2), (-0.4, 20.2, -4.2), TEAL, 0, (0, 0, 16), (-0.7, 18.6, -4.7), trim=TEAL_D, up=False))
    A_(E('apron_bow_r', (0.4, 17.6, -5.2), (4.0, 20.2, -4.2), TEAL, 0, (0, 0, -16), (0.7, 18.6, -4.7), trim=TEAL_D, up=False))
    A_(E('apron_bow_knot', (-0.9, 17.8, -5.4), (0.9, 19.8, -4.4), TEAL_L, 0, up=False))
    A_(E('train_back', (-8.0, 4.4, 5.8), (8.0, 17.8, 6.8), TEAL_D, 0, (-16, 0, 0), (0, 17.8, 5.0), pat=combo(filigree(), gold_edge(1)), trim=GOLD, up=False))
    # ---- sleeves ride with the arms (posed below); hands, tights, shoes with teal ankle ribbons
    A_(E('sleeve_r', (-8.4, 14, -2.5), (-3.6, 24.4, 2.5), TEAL, 0, pat=combo(filigree(), vseam(TEAL_D, 4, 0))))
    A_(E('sleeve_l', (3.6, 14, -2.5), (8.4, 24.4, 2.5), TEAL, 0, pat=combo(filigree(), vseam(TEAL_D, 4, 0))))
    A_(E('puff_r', (-9.2, 20.2, -3.2), (-3.4, 25, 3.2), TEAL_L, 0, trim=TEAL_D, pat=gold_edge(1))); A_(E('puff_l', (3.4, 20.2, -3.2), (9.2, 25, 3.2), TEAL_L, 0, trim=TEAL_D, pat=gold_edge(1)))
    A_(E('cuff_r', (-8.9, 11.2, -3.0), (-3.1, 14.6, 3.0), (255, 255, 255), 0, pat=lace_hem(2, LACE, 0.3, 4))); A_(E('cuff_l', (3.1, 11.2, -3.0), (8.9, 14.6, 3.0), (255, 255, 255), 0, pat=lace_hem(2, LACE, 0.3, 4)))
    A_(E('hand_r', (-7.6, 8.4, -1.8), (-4.4, 11.6, 1.8), SKIN_T, 0)); A_(E('hand_l', (4.4, 8.4, -1.8), (7.6, 11.6, 1.8), SKIN_T, 0))
    A_(E('tights_r', (-3.8, 2.0, -1.9), (-0.2, 5, 1.9), (255, 255, 255), 0, up=False)); A_(E('tights_l', (0.2, 2.0, -1.9), (3.8, 5, 1.9), (255, 255, 255), 0, up=False))
    for sd, nm in ((-1, 'r'), (1, 'l')):
        x0, x1 = (-3.9, -0.1) if sd < 0 else (0.1, 3.9)
        A_(E('shoe_' + nm, (x0, 0, -4.8), (x1, 2.4, 2.2), BLACK, 0, trim=(70, 60, 80), up=False))
        A_(E('shoe_heel_' + nm, (x0, 0, 1.2), (x1, 3.2, 2.6), BLACK, 0, trim=(70, 60, 80), up=False))
        A_(E('ankle_strap_' + nm, (x0 - 0.2, 2.4, -2.2), (x1 + 0.2, 3.4, 2.2), TEAL, 0, trim=TEAL_D, up=False))
        A_(E('ankle_bow_a_' + nm, ((x0 + x1) / 2 - 1.8, 2.2, -3.2), ((x0 + x1) / 2 - 0.1, 3.8, -2.2), TEAL, 0, (0, 0, 20), ((x0 + x1) / 2, 3, -2.7), up=False))
        A_(E('ankle_bow_b_' + nm, ((x0 + x1) / 2 + 0.1, 2.2, -3.2), ((x0 + x1) / 2 + 1.8, 3.8, -2.2), TEAL, 0, (0, 0, -20), ((x0 + x1) / 2, 3, -2.7), up=False))
    EA = lambda *a, **k: E(*a, up=False, **k)          # world-space pieces (props follow the posed hands)
    # ---- lantern: the +x hand closes around the grip bar; the cage hangs straight down from it
    rot_l, piv_l = POSE_L
    HX, HY, HZ = rot_pt((6.0, 10.0 + U, 0), rot_l, piv_l)        # centre of the hand cube after the arm pose
    LY = HY - 10.4                                              # lantern base height
    ex.append(EA('lantern_grip', (HX - 1.0, HY - 0.6, HZ - 2.6), (HX + 1.0, HY + 0.6, HZ + 2.6), GOLD, 0))            # grip bar, ends stick out front and back of the fist
    ex.append(EA('finger_a', (HX - 1.7, HY - 1.8, HZ - 1.6), (HX + 1.7, HY - 0.5, HZ + 1.6), SKIN_T, 0))              # fingers under the bar
    ex.append(EA('finger_b', (HX - 1.7, HY + 0.5, HZ - 1.6), (HX + 1.7, HY + 1.8, HZ + 1.6), SKIN_T, 0))              # fingers over the bar
    ex.append(EA('thumb', (HX - 2.2, HY - 0.9, HZ - 2.2), (HX - 1.2, HY + 0.9, HZ - 0.4), SKIN_T, 0))
    ex.append(EA('lantern_arch_a', (HX - 0.5, LY + 8.6, HZ - 2.4), (HX + 0.5, HY - 0.6, HZ - 1.6), GOLD, 0)); ex.append(EA('lantern_arch_b', (HX - 0.5, LY + 8.6, HZ + 1.6), (HX + 0.5, HY - 0.6, HZ + 2.4), GOLD, 0))
    ex.append(EA('lantern_cap', (HX - 2.8, LY + 7.2, HZ - 2.8), (HX + 2.8, LY + 8.6, HZ + 2.8), GOLD, 0, trim=(160, 120, 56)))
    ex.append(EA('lantern_glass', (HX - 2.3, LY + 1.4, HZ - 2.3), (HX + 2.3, LY + 7.2, HZ + 2.3), (255, 240, 180), 0, pat=glass((255, 232, 150), (255, 252, 225))))
    ex.append(EA('lantern_halo', (HX - 3.8, LY + 0.4, HZ - 3.8), (HX + 3.8, LY + 8.0, HZ + 3.8), (255, 246, 190), 0, pat=halo((255, 244, 170), 0.6, 1)))
    ex.append(EA('lantern_bars', (HX - 2.7, LY + 1.2, HZ - 2.7), (HX + 2.7, LY + 7.4, HZ + 2.7), GOLD, 0, pat=lambda f, i, j, fw, fh: None if (0 < i < fw - 1 and 0 < j < fh - 1 and f not in ('top', 'bottom') and i % 3 != 0) else GOLD))
    ex.append(EA('lantern_base', (HX - 2.6, LY, HZ - 2.6), (HX + 2.6, LY + 1.4, HZ + 2.6), GOLD, 0, trim=(160, 120, 56)))
    ex.append(EA('lantern_drop', (HX - 0.6, LY - 1.8, HZ - 0.6), (HX + 0.6, LY, HZ + 0.6), GOLD, 0))
    # ---- silver tray raised high on the -x hand, glowing aqua potion on it
    rot_r, piv_r = POSE_R
    TX, TY, TZ = rot_pt((-6.0, 10.0 + U, 0), rot_r, piv_r)
    TY += 1.6
    ex.append(EA('tray_palm', (TX - 1.6, TY - 2.6, TZ - 1.6), (TX + 1.6, TY - 0.2, TZ + 1.6), SKIN_T, 0))
    ex.append(EA('tray', (TX - 5.6, TY - 0.2, TZ - 5.6), (TX + 5.6, TY + 0.9, TZ + 5.6), SILVER, 0, trim=(150, 160, 176), pat=lambda f, i, j, fw, fh: (244, 248, 255) if f == 'top' and (i in (1, fw - 2) or j in (1, fh - 2)) else None))
    ex.append(EA('tray_rim', (TX - 6.0, TY + 0.6, TZ - 6.0), (TX + 6.0, TY + 1.6, TZ + 6.0), (236, 242, 252), 0, pat=lambda f, i, j, fw, fh: 'CUT' if f == 'top' and 0 < i < fw - 1 and 0 < j < fh - 1 else None))
    ex.append(EA('tray_gold', (TX - 6.1, TY + 1.5, TZ - 6.1), (TX + 6.1, TY + 1.9, TZ + 6.1), GOLD, 0, pat=lambda f, i, j, fw, fh: 'CUT' if f == 'top' and 0 < i < fw - 1 and 0 < j < fh - 1 else None))
    ex.append(EA('potion_body', (TX - 1.9, TY + 0.9, TZ - 1.9), (TX + 1.9, TY + 5.4, TZ + 1.9), (120, 255, 214), 0, pat=glass((150, 255, 225), (215, 255, 246))))
    ex.append(EA('potion_neck', (TX - 0.7, TY + 5.4, TZ - 0.7), (TX + 0.7, TY + 7.6, TZ + 0.7), (210, 252, 248), 0))
    ex.append(EA('potion_cork', (TX - 0.9, TY + 7.6, TZ - 0.9), (TX + 0.9, TY + 8.8, TZ + 0.9), (150, 100, 70), 0))
    ex.append(EA('potion_halo', (TX - 3.4, TY + 0.6, TZ - 3.4), (TX + 3.4, TY + 8.4, TZ + 3.4), (170, 255, 236), 0, pat=halo((190, 255, 240), 0.6, 2)))
    # ---- aurora ribbons: continuous curved chains of thin flat segments. Each one starts ON a prop (potion, tray, lantern) or a head/hem anchor, so they read as one magical swirl
    aur = []
    aur += chain('aur_potion', [(TX + 3.5, TY + 8.6, TZ), (TX + 4.5, TY + 6.5, TZ + 4.0), (TX, TY + 4.5, TZ + 5.0), (TX - 4.5, TY + 2.5, TZ), (TX, TY + 1.0, TZ - 4.5), (TX + 4.5, TY + 3.4, TZ - 4.0), (TX + 8, TY + 7, TZ)], 5, 2.0, (130, 255, 236), (200, 160, 255), EA, 1)
    aur += chain('aur_tray', [(TX + 5.6, TY + 0.6, TZ + 2), (TX + 8, TY - 2, TZ + 4), (TX + 6.5, TY - 5.5, TZ + 6), (TX + 9, TY - 9, TZ + 4)], 5, 2.0, (255, 170, 230), (130, 240, 255), EA, 2)
    aur += chain('aur_lantern', [(HX + 4.2, LY + 8.4, HZ), (HX, LY + 6.4, HZ + 4.4), (HX - 4.2, LY + 4.4, HZ), (HX, LY + 2.4, HZ - 4.4), (HX + 4.2, LY + 0.6, HZ), (HX + 7, LY - 2.4, HZ + 3), (HX + 9, LY - 5, HZ + 6)], 5, 2.0, (255, 176, 232), (130, 236, 255), EA, 3)
    aur += chain('aur_hair', [(-6, 36, 3), (-10, 38.4, 0), (-14, 36.4, -3), (-14.6, 32, -5.4), (-12, 28.6, -6)], 5, 2.0, (190, 160, 255), (120, 245, 230), EA, 4)
    aur += chain('aur_skirt', [(-13, 10.5, -5), (-9, 8, -10), (0, 6.6, -11.4), (9, 8, -10), (13.4, 10.5, -5)], 5, 2.0, (150, 224, 255), (255, 172, 236), EA, 5)
    ex += aur
    for k, c in enumerate(((TX + 4, TY + 11, TZ + 2), (TX - 6, TY + 6, TZ + 3), (HX - 5, LY + 9, HZ + 4), (HX + 6, LY + 3, HZ + 4), (-9, 41, -3), (9, 42, 2), (-15, 26, -6), (14, 17, 6), (3, 45, 0), (-7, 6, -11))):
        ex += sparkle('sp%d' % k, c, 1.6 + 0.4 * (k % 3), (255, 226, 120) if k % 2 else (120, 255, 236), EA)
    model, sheet = build256('aurora_maid', skin, ex)
    for e in model['elements'][:11]:
        e['from'][1] += U; e['to'][1] += U
    # pose the player arm cubes (arm + sleeve layer) and the extra sleeve cubes with them
    for e in model['elements']:
        n = e['name']
        if n in ('left_arm', 'left_sleeve', 'sleeve_l', 'puff_l', 'cuff_l', 'hand_l'): e['rotation'] = list(POSE_L[0]); e['origin'] = list(POSE_L[1])
        if n in ('right_arm', 'right_sleeve', 'sleeve_r', 'puff_r', 'cuff_r', 'hand_r'): e['rotation'] = list(POSE_R[0]); e['origin'] = list(POSE_R[1])
    return model, sheet

if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha'); os.makedirs(out, exist_ok=True)
    model, sheet = aurora_maid()
    json.dump(model, open(os.path.join(out, 'aurora_maid.bbmodel'), 'w')); sheet.save(os.path.join(out, 'aurora_maid_sheet.png'))
    print('wrote aurora_maid', len(model['elements']), 'cubes')

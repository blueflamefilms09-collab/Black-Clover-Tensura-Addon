"""War-Doll Seraph (SSSR warrior): porcelain combat doll, ball joints, white-and-gold armour, silver bob, six swept-back layered feathered wings, thin tilted halo with star sparkles, diagonal gold double-blade glaive, dynamic pose.
Player cubes + extra cubes on one 256x256 sheet (skin top-left 64x64). The .bbmodel is written by this script (rule-15 fallback), not hand-modelled in the app.
The glaive / feather forms are also modelled in Blender: tools/blender/gacha_war_doll_prop.py. Run: python3 tools/blockbench/gacha_new/war_doll.py"""
import json, math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); BB = os.path.join(HERE, '..')
sys.path.insert(0, BB); sys.path.insert(0, os.path.join(BB, '..'))
import gacha_characters as G
import gacha_art as A
sys.path.insert(0, HERE)
from cinder_sage import build256

PORC, PORC_D, GOLD, GOLD_D = (240, 240, 245), (198, 204, 220), (236, 190, 84), (170, 128, 52)
NAVY, NAVY_D, HAIR, HAIR_D, SILV, EYE = (52, 56, 140), (34, 36, 96), (236, 240, 250), (176, 186, 212), (214, 222, 238), (110, 160, 230)
E = lambda n, f, t, c, inf=0, rot=None, org=None, pat=None, trim=None, hang=0: (n, f, t, c, pat, trim, hang, inf, rot, org)
SG = 1          # rotation sign: +1 if a positive z rotation leans +y toward +x (checked in the Blockbench render)

def star(f, i, j, fw, fh): return GOLD if f in ('front', 'back') and (i + 2 * j) % 7 == 0 else None
def gline(f, i, j, fw, fh): return GOLD if f in ('front', 'back') and i == fw // 2 else None
def edge(f, i, j, fw, fh): return GOLD if f in ('front', 'back') and (i == 0 or i == fw - 1) else None
def feather(f, i, j, fw, fh):
    if f == 'top': return 'CUT'
    if f in ('left', 'right'): return 'CUT' if j <= 1 else None
    if f == 'bottom': return None
    if j >= fh - 3 and (i == 0 or i == fw - 1): return 'CUT'                      # tapered tip
    if j >= fh - 1 and i != fw // 2: return 'CUT'
    if i == fw // 2: return GOLD                                                    # gold quill
    return (214, 220, 238) if (j // 2 + i) % 2 else None
def tatter(f, i, j, fw, fh): return 'CUT' if j == fh - 1 and (i + (1 if f == 'back' else 0)) % 2 == 0 else (star(f, i, j, fw, fh))


# ---------------------------------------------------------------- 3D helpers: any cube can be moved/rotated as a group (matrix about a pivot), then written back as one euler (Blockbench ZYX = Rz*Ry*Rx)
def Rx(a): a = math.radians(a); c, s = math.cos(a), math.sin(a); return [[1, 0, 0], [0, c, -s], [0, s, c]]
def Ry(a): a = math.radians(a); c, s = math.cos(a), math.sin(a); return [[c, 0, s], [0, 1, 0], [-s, 0, c]]
def Rz(a): a = math.radians(a); c, s = math.cos(a), math.sin(a); return [[c, -s, 0], [s, c, 0], [0, 0, 1]]
def mm(*Ms):
    R = Ms[0]
    for B in Ms[1:]: R = [[sum(R[i][k] * B[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
    return R
def mv(M, v): return [sum(M[i][k] * v[k] for k in range(3)) for i in range(3)]
def euler(M):
    b = -math.asin(max(-1, min(1, M[2][0]))); a = math.atan2(M[2][1], M[2][2]); c = math.atan2(M[1][0], M[0][0])
    return tuple(round(math.degrees(v), 3) for v in (a, b, c))
def rot_of(rot): return mm(Rz(rot[2]), Ry(rot[1]), Rx(rot[0])) if rot else [[1, 0, 0], [0, 1, 0], [0, 0, 1]]

def xf_box(f, t, rot, org, pivot, M):
    """move one cube (from,to,rotation,origin) rigidly by M about pivot -> (from,to,rotation,origin)"""
    cc = [(f[i] + t[i]) / 2 for i in range(3)]; sz = [t[i] - f[i] for i in range(3)]; o = list(org) if org else cc
    R0 = rot_of(rot); ctr = [o[i] + v for i, v in enumerate(mv(R0, [cc[i] - o[i] for i in range(3)]))]
    n = [pivot[i] + v for i, v in enumerate(mv(M, [ctr[i] - pivot[i] for i in range(3)]))]
    return [n[i] - sz[i] / 2 for i in range(3)], [n[i] + sz[i] / 2 for i in range(3)], euler(mm(M, R0)), n

def xf(cubes, pivot, M):
    out = []
    for (n, f, t, c, pat, trim, hang, inf, rot, org) in cubes:
        nf, nt, nr, no = xf_box(f, t, rot, org, pivot, M); out.append((n, tuple(nf), tuple(nt), c, pat, trim, hang, inf, nr, tuple(no)))
    return out

def pose_elements(els, names, pivot, M):
    for e in els:
        if e['name'] in names:
            e['from'], e['to'], e['rotation'], e['origin'] = xf_box(e['from'], e['to'], e.get('rotation'), e.get('origin'), pivot, M)

# ---------------------------------------------------------------- parts
def feather(f, i, j, fw, fh):
    if f == 'top': return 'CUT'
    if f in ('left', 'right'): return 'CUT' if j <= 1 else None
    if f == 'bottom': return None
    if j == 0: return 'CUT' if i != fw // 2 else (250, 244, 214)                     # pointed tip
    if j == 1 and (i == 0 or i == fw - 1): return 'CUT'
    if i == fw // 2: return GOLD                                                    # gold quill
    if j >= fh - 2: return (200, 214, 244)                                          # soft blue root shadow
    return (222, 232, 252) if (j // 3 + i) % 2 else None
def covert(f, i, j, fw, fh):
    if f == 'top': return 'CUT'
    if f in ('left', 'right'): return 'CUT' if j <= 1 else None
    if f == 'bottom': return None
    if j == 0 and i not in (fw // 2, fw // 2 - 1): return 'CUT'
    if i == fw // 2: return GOLD
    return (236, 242, 255) if (j + i) % 3 else None

def wing(n, s, root, angs, lens, W, sweep0, dsweep):
    """one swept-back wing = row of broad primaries + shorter coverts in front (rows staggered in z), a gold strut and a gold ball joint. s=+1 -> +x side."""
    out = []; rx, ry, rz = root
    for k, (a, L) in enumerate(zip(angs, lens)):
        M = mm(Ry(-s * (sweep0 + k * dsweep)), Rz(-s * a))
        out += xf([E('%s_p%d' % (n, k), (rx - W / 2, ry, rz), (rx + W / 2, ry + L, rz + 1), PORC if k % 2 == 0 else (232, 238, 252), 0, None, None, feather)], (rx, ry, rz), M)
        M2 = mm(Ry(-s * (sweep0 + k * dsweep)), Rz(-s * (a + 5)))
        out += xf([E('%s_c%d' % (n, k), (rx - W / 2 + .4, ry + .5, rz - 1), (rx + W / 2 - .4, ry + .5 + L * .55, rz), (246, 248, 255), 0, None, None, covert)], (rx, ry, rz), M2)
    am = angs[len(angs) // 2]
    out += xf([E('%s_strut' % n, (rx - 1, ry, rz + 1), (rx + 1, ry + lens[-1] * .8, rz + 2), GOLD, 0, None, None, None, GOLD_D)], (rx, ry, rz), mm(Ry(-s * sweep0), Rz(-s * am)))
    out.append(E('%s_ball' % n, (rx - 1.8, ry - 1.4, rz - .6), (rx + 1.8, ry + 2.2, rz + 2.6), GOLD, 0, None, None, None, GOLD_D))
    return out

def halo():
    """thin gold ring (12 segments) tilted back behind the head + star sparkles"""
    c = (0, 31.8, 5.8); R = 7.6; n = 12; L = 2 * R * math.sin(math.pi / n) + 1.0; ring = []
    for k in range(n):
        a = 2 * math.pi * k / n; px, py = c[0] + R * math.cos(a), c[1] + R * math.sin(a)
        ring.append(E('halo%d' % k, (px - L / 2, py - .5, c[2]), (px + L / 2, py + .5, c[2] + 1), GOLD if k % 3 else (255, 238, 170), 0, (0, 0, math.degrees(a) + 90), (px, py, c[2] + .5)))
    out = xf(ring, c, Rx(24))
    for i, (sx, sy, sz, w) in enumerate(((9.5, 37, 0, 3), (-10.5, 32, 1, 3), (5.5, 40.5, 4, 3), (-6, 39, 3, 2), (11.5, 28.5, -2, 2))):
        out += [E('spark%dh' % i, (sx - w / 2, sy - .5, sz), (sx + w / 2, sy + .5, sz + 1), (255, 252, 215)), E('spark%dv' % i, (sx - .5, sy - w / 2, sz), (sx + .5, sy + w / 2, sz + 1), (255, 252, 215))]
    return out

def seg(n, P0, P1, w, col, pat=None, trim=None, th=1):
    """flat blade segment from P0 to P1 (local x,y), width w, thickness th, centred on z=0"""
    cx, cy = (P0[0] + P1[0]) / 2, (P0[1] + P1[1]) / 2; L = math.hypot(P1[0] - P0[0], P1[1] - P0[1]); ang = math.degrees(math.atan2(-(P1[0] - P0[0]), P1[1] - P0[1]))
    return E(n, (cx - w / 2, cy - L / 2, -th / 2), (cx + w / 2, cy + L / 2, th / 2), col, 0, (0, 0, ang), (cx, cy, 0), pat, trim)

def glaive(H, theta):
    """glaive held at H, built vertically (butt up, blade head down) then rotated about H by theta -> blade low on the -x side like the card.
    Head = socket + spine + tip + two big curved gold/silver crescents (three stepped segments each) with gold filigree."""
    def fil(f, i, j, fw, fh): return GOLD if f in ('front', 'back') and (i == fw // 2 or (j % 4 == 2 and i % 2 == 0)) else None
    def edge2(f, i, j, fw, fh): return GOLD if f in ('front', 'back') and (i == 0 or i == fw - 1 or (j % 5 == 2 and i == fw // 2)) else None
    SH = (252, 252, 255); parts = [
        E('gl_shaft', (-1, -10, -1), (1, 10, 1), SH, 0, None, None, None, GOLD),
        E('gl_grip', (-1.1, -3, -1.1), (1.1, 4, 1.1), NAVY, 0, None, None, None, GOLD),
        E('gl_ring1', (-1.4, 10, -1.4), (1.4, 11.4, 1.4), GOLD), E('gl_ball', (-1.8, 11.4, -1.8), (1.8, 14.2, 1.8), GOLD, 0, None, None, None, GOLD_D),
        E('gl_socket', (-1.8, -14, -1.8), (1.8, -10, 1.8), GOLD, 0, None, None, None, GOLD_D),
        E('gl_leaf', (-2.2, -28.5, -.6), (2.2, -14, .6), (246, 249, 255), 0, None, None, fil, GOLD),
        E('gl_gem', (-.8, -18, -1.1), (.8, -16.4, -.6), (120, 190, 255)),
        seg('gl_tip', (0, -28), (0, -34), 2.4, (252, 253, 255), None, GOLD, .8),
    ]
    K = .78                                                     # overall glaive scale (about the grip), x/y only
    def sc(p):
        n, f, t, c, pat, trim, hang, inf, rot, org = p
        k3 = lambda v: (v[0] * K, v[1] * K, v[2])
        return (n, k3(f), k3(t), c, pat, trim, hang, inf, rot, k3(org) if org else None)
    for sgn, nm in ((1, 'a'), (-1, 'b')):                       # crescent blades curling out and down toward the tip
        parts += [seg('gl_c1' + nm, (sgn * 1.6, -13.4), (sgn * 5.4, -15.6), 2.6, GOLD, None, GOLD_D),
                  seg('gl_c2' + nm, (sgn * 5.4, -15.2), (sgn * 7.6, -21.5), 3.8, SILV, edge2, GOLD),
                  seg('gl_c3' + nm, (sgn * 7.6, -21.0), (sgn * 5.8, -27.0), 3.4, SILV, edge2, GOLD),
                  seg('gl_c4' + nm, (sgn * 5.8, -26.6), (sgn * 2.6, -31.0), 2.4, (250, 252, 255), None, GOLD, .8),
                  seg('gl_in' + nm, (sgn * 2.6, -17.0), (sgn * 4.0, -24.0), 1.6, GOLD, None, None, .8)]
    parts = [sc(p) for p in parts]
    moved = []
    for (n, f, t, c, pat, trim, hang, inf, rot, org) in parts:
        o = org if org else ((f[0] + t[0]) / 2, (f[1] + t[1]) / 2, (f[2] + t[2]) / 2)
        moved.append((n, tuple(H[i] + f[i] for i in range(3)), tuple(H[i] + t[i] for i in range(3)), c, pat, trim, hang, inf, rot, tuple(H[i] + o[i] for i in range(3))))
    return xf(moved, H, Rz(theta))


def doll():
    pal = (PORC, NAVY, GOLD, HAIR, EYE)
    A.SKIN = (246, 232, 228)
    skin = A.skin('ssr', 1, out='war_doll', pal=pal, hood=False, acc=GOLD)
    # --- face + hair texture (head front): silver bob fringe with side bangs, bigger blue eyes with highlight, soft small mouth, no red blotches
    SK = (248, 232, 226); SK_D = (236, 214, 212); HL, HM, HS = (253, 254, 255), (226, 233, 248), (190, 202, 230)
    fx, fy = 8, 8
    for j in range(8):
        for i in range(8): skin.putpixel((fx + i, fy + j), SK + (255,))
    for j in range(3):
        for i in range(8): skin.putpixel((fx + i, fy + j), (HL if (i + j) % 3 == 0 else HM) + (255,))
    for (i, j) in ((0, 3), (0, 4), (0, 5), (7, 3), (7, 4), (7, 5), (1, 3), (6, 3), (2, 3), (5, 3)): skin.putpixel((fx + i, fy + j), (HS if j == 5 else HM) + (255,))
    for (i, j) in ((3, 3), (4, 3)): skin.putpixel((fx + i, fy + j), SK_D + (255,))
    for i0 in (1, 5):
        skin.putpixel((fx + i0, fy + 4), (84, 96, 168, 255)); skin.putpixel((fx + i0 + 1, fy + 4), (84, 96, 168, 255))
        skin.putpixel((fx + i0, fy + 5), (150, 190, 246, 255)); skin.putpixel((fx + i0 + 1, fy + 5), (110, 160, 230, 255))
    skin.putpixel((fx + 1, fy + 5), (240, 248, 255, 255)); skin.putpixel((fx + 5, fy + 5), (110, 160, 230, 255)); skin.putpixel((fx + 6, fy + 5), (240, 248, 255, 255))
    skin.putpixel((fx + 3, fy + 7), (214, 150, 156, 255)); skin.putpixel((fx + 4, fy + 7), (214, 150, 156, 255))
    for (u0, v0) in ((40, 16), (40, 32), (32, 48), (48, 48), (0, 16), (0, 32), (16, 48), (0, 48)):
        for j in range(16):
            for i in range(16):
                px_ = skin.getpixel((u0 + i, v0 + j))
                if px_[3]: skin.putpixel((u0 + i, v0 + j), (246, 242, 244, 255) if (i + j) % 7 else (236, 232, 240, 255))
    x = []
    # --- wings: three layered pairs (upper / middle / lower), 3 broad primaries + 3 coverts each, swept back and curving
    for s, sn in ((1, 'l'), (-1, 'r')):
        x += wing('wu_' + sn, s, (s * 4.8, 25, 3.4), (36, 51, 66), (14, 15, 13), 5, 26, 7)
        x += wing('wm_' + sn, s, (s * 5.0, 21.5, 3.9), (86, 100, 114), (15, 16, 14), 5, 28, 8)
        x += wing('wl_' + sn, s, (s * 4.6, 18, 4.4), (134, 148, 162), (12, 13, 11), 5, 30, 7)
    # --- halo (thin, tilted back) + sparkles
    x += halo()
    # --- hair: layered silver bob (back, side volume with curl, fringe, side bangs, crown) + gold leaf ornaments
    hs = lambda f, i, j, fw, fh: HL if f in ('front', 'back') and (i * 3 + j) % 5 == 0 else None
    x += [E('hair_back', (-4.8, 23.4, 4), (4.8, 32.6, 5.4), (236, 242, 252), 0, None, None, hs, HM),
          E('hair_crown', (-4.7, 32, -4.7), (4.7, 33.2, 4.7), (240, 245, 255), 0, None, None, hs),
          E('bob_r', (-5.8, 24.6, -3.4), (-4.1, 32, 4.8), (232, 238, 252), 0, None, None, hs, HS),
          E('bob_l', (4.1, 24.6, -3.4), (5.8, 32, 4.8), (232, 238, 252), 0, None, None, hs, HS),
          E('curl_r', (-5.6, 22.8, -2.6), (-3.2, 24.8, 4.4), (226, 234, 250), 0, (0, 0, -20), (-5.6, 24.8, 0), None, HS),
          E('curl_l', (3.2, 22.8, -2.6), (5.6, 24.8, 4.4), (226, 234, 250), 0, (0, 0, 20), (5.6, 24.8, 0), None, HS),
          E('bang_c', (-3.2, 30.2, -4.8), (3.2, 32.6, -4.1), (240, 245, 255), 0, None, None, hs, HM),
          E('bang_r', (-4.9, 26.2, -4.9), (-3.3, 32.2, -4.1), (232, 238, 252), 0, (0, 0, 6), (-4.1, 32, -4.5), hs, HS),
          E('bang_l', (3.3, 26.2, -4.9), (4.9, 32.2, -4.1), (232, 238, 252), 0, (0, 0, -6), (4.1, 32, -4.5), hs, HS),
          E('clip1', (3.6, 31.6, -4.9), (6.0, 35, -4.0), GOLD, 0, (0, 0, 22), (4.6, 31.6, -4.4), None, (255, 232, 150)),
          E('clip2', (4.6, 33.4, -4.7), (6.6, 36.6, -4.0), (255, 226, 130), 0, (0, 0, 52), (4.8, 33.4, -4.3)),
          E('collar', (-3.2, 23.6, -2.8), (3.2, 25.2, 2.8), GOLD, 0, None, None, None, GOLD_D)]
    # --- torso: pearly cuirass with gold centre line, bust plates, blue core, gold waist ball joint
    x += [E('cuirass', (-4.4, 15, -2.5), (4.4, 24, 2.5), PORC, 0, None, None, gline, GOLD),
          E('bust_r', (-3.8, 19.5, -3.3), (-0.2, 22.8, -2.4), PORC, 0, None, None, star, GOLD),
          E('bust_l', (0.2, 19.5, -3.3), (3.8, 22.8, -2.4), PORC, 0, None, None, star, GOLD),
          E('core', (-1, 17, -3.2), (1, 19, -2.6), (120, 190, 255), 0, None, None, None, GOLD),
          E('waist_joint', (-3.6, 12.2, -2.6), (3.6, 15.2, 2.6), GOLD, 0, None, None, None, GOLD_D)]
    # --- skirt: tiered white panels over navy under-layers, gold star pixels, panels flared outward about their waist hinge
    def tier(n, f, t, col, pat, trim, rot, org, hang=0): return E(n, f, t, col, 0, rot, org, pat, trim, hang)
    x += [tier('sk_under_f', (-4.6, 2.2, -4.0), (4.6, 12, -3.2), NAVY, star, GOLD, (10, 0, 0), (0, 12, -3.6), 2),
          tier('sk_under_b', (-6.5, 1.6, 3.0), (6.5, 12, 4.0), NAVY, star, GOLD, (-12, 0, 0), (0, 12, 3.5), 2),
          tier('sk_under_r', (-9.6, 2.4, -2.6), (-5.2, 12, 2.6), NAVY, star, GOLD, (0, 0, -16), (-5.2, 12, 0), 2),
          tier('sk_under_l', (5.2, 2.4, -2.6), (9.6, 12, 2.6), NAVY, star, GOLD, (0, 0, 16), (5.2, 12, 0), 2),
          tier('sk_f_r', (-5.8, 3.4, -4.9), (-0.5, 12.4, -3.9), PORC, tatter, GOLD, (13, 0, -7), (-3, 12.4, -4.4), 3),
          tier('sk_f_l', (0.5, 3.4, -4.9), (5.8, 12.4, -3.9), PORC, tatter, GOLD, (13, 0, 7), (3, 12.4, -4.4), 3),
          tier('sk_s_r', (-9.2, 3.6, -3.0), (-5.0, 12.4, 3.0), PORC, tatter, GOLD, (0, 0, -20), (-5.0, 12.4, 0), 3),
          tier('sk_s_l', (5.0, 3.6, -3.0), (9.2, 12.4, 3.0), PORC, tatter, GOLD, (0, 0, 20), (5.0, 12.4, 0), 3),
          tier('sk_b_r', (-6.2, 2.8, 3.8), (-0.4, 12.4, 4.8), PORC, tatter, GOLD, (-14, 0, -6), (-3, 12.4, 4.3), 3),
          tier('sk_b_l', (0.4, 2.8, 3.8), (6.2, 12.4, 4.8), PORC, tatter, GOLD, (-14, 0, 6), (3, 12.4, 4.3), 3),
          tier('sk_hem_fr', (-5.4, 0.6, -6.6), (-1.2, 4.6, -5.8), PORC, tatter, GOLD, (22, 0, -8), (-3, 4.6, -6.2), 2),
          tier('sk_hem_fl', (1.2, 0.6, -6.6), (5.4, 4.6, -5.8), PORC, tatter, GOLD, (22, 0, 8), (3, 4.6, -6.2), 2),
          tier('sk_hem_sr', (-11.8, 1.4, -2.4), (-8.4, 6.0, 2.4), NAVY, star, GOLD, (0, 0, -26), (-8.4, 6.0, 0), 2),
          tier('sk_hem_sl', (8.4, 1.4, -2.4), (11.8, 6.0, 2.4), NAVY, star, GOLD, (0, 0, 26), (8.4, 6.0, 0), 2)]
    # --- arms: pauldron/shoulder stay, forearm group is posed below. (gold ball joints enlarged)
    for s, sn in ((1, 'l'), (-1, 'r')):
        a, b = (4.0, 8.0) if s == 1 else (-8.0, -4.0)
        x += [E('pauld_' + sn, (min(a, b) - .8, 23, -3.4), (max(a, b) + .8, 26.4, 3.4), PORC, 0, None, None, edge, GOLD),
              E('shoulder_' + sn, (min(a, b) - .6, 20.8, -2.6), (max(a, b) + .6, 23.8, 2.6), GOLD, 0, None, None, None, GOLD_D),
              E('sleeve_' + sn, (a + s * .1, 17.8, -2.4), (b + s * .1, 21, 2.4), PORC, 0, None, None, edge, GOLD),
              E('elbow_' + sn, (a + s * .3 - .5, 15.8, -2.5), (b + s * .3 + .5, 18.4, 2.5), GOLD, 0, None, None, None, GOLD_D),
              E('brace_' + sn, (a + s * .1, 12.6, -2.5), (b + s * .1, 15.8, 2.5), PORC, 0, None, None, gline, GOLD),
              E('hand_' + sn, (a + s * .1, 10.2, -2.1), (b + s * .1, 12.8, 2.1), (250, 238, 236), 0, None, None, None, GOLD)]
    # --- legs: white greaves, big gold ball knees, white boots with gold toe cap (no pedestal block)
    for s, sn in ((1, 'l'), (-1, 'r')):
        a, b = (0.0, 4.0) if s == 1 else (-4.0, 0.0)
        x += [E('thigh_' + sn, (a - .3, 6.8, -2.4), (b + .3, 11.8, 2.4), PORC, 0, None, None, gline, GOLD),
              E('knee_' + sn, (a - .6, 4.2, -2.8), (b + .6, 7.2, 2.6), GOLD, 0, None, None, None, GOLD_D),
              E('greave_' + sn, (a - .35, 1.6, -2.5), (b + .35, 4.6, 2.5), PORC, 0, None, None, edge, GOLD),
              E('boot_' + sn, (a - .4, 0, -2.6), (b + .4, 2, 2.6), PORC, 0, None, None, edge, GOLD),
              E('toe_' + sn, (a - .3, 0, -4.2), (b + .3, 1.4, -2.6), GOLD, 0, None, None, None, GOLD_D)]
    # ---- build, then pose groups
    GRIP = Rx(38) if False else mm(Rx(38), Rz(8))
    H = (7.6, 14.2, -6.7)
    x += glaive(H, -52)
    m, sheet = build256('war_doll', skin, x)
    P_L, P_R = (6, 22.5, 0), (-6, 22.5, 0)
    pose_elements(m['elements'], ('left_arm', 'left_sleeve', 'sleeve_l', 'elbow_l', 'brace_l', 'hand_l'), P_L, GRIP)
    pose_elements(m['elements'], ('right_arm', 'right_sleeve', 'sleeve_r', 'elbow_r', 'brace_r', 'hand_r'), P_R, mm(Rx(50), Rz(-34)))
    pose_elements(m['elements'], ('left_leg', 'left_pants', 'thigh_l', 'knee_l', 'greave_l', 'boot_l', 'toe_l'), (2, 12, 0), mm(Rx(-14), Rz(-4)))
    pose_elements(m['elements'], ('right_leg', 'right_pants', 'thigh_r', 'knee_r', 'greave_r', 'boot_r', 'toe_r'), (-2, 12, 0), mm(Rx(10), Rz(3)))
    # --- pearly brightening of the neutral whites (outside the 64x64 skin), soft blue shadow; gold/navy untouched
    px = sheet.load(); n = sheet.size[0]
    for yy in range(n):
        for xx in range(n):
            if xx < 64 and yy < 64: continue
            r, g, b, al = px[xx, yy]
            if al == 0 or max(r, g, b) - min(r, g, b) > 28: continue
            t = (r + g + b) / 765; L2 = 255 * t ** 0.62; sh = 1 - t
            px[xx, yy] = (int(min(255, L2 * (0.97 - .05 * sh))), int(min(255, L2 * (0.985 - .02 * sh))), int(min(255, L2 * (1.0 + .06 * sh))), al)
    import io, base64
    buf = io.BytesIO(); sheet.save(buf, 'PNG'); m['textures'][0]['source'] = 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()
    return m, sheet

if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha'); os.makedirs(out, exist_ok=True)
    m, sheet = doll()
    json.dump(m, open(os.path.join(out, 'war_doll.bbmodel'), 'w')); sheet.save(os.path.join(out, 'war_doll_sheet.png'))
    print('wrote', len(m['elements']), 'cubes')

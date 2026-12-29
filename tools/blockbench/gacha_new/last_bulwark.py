"""The Last Bulwark (SUR tank): battered warm-steel plate guardian braced in a deep lunge behind a colossal gold-sigil tower shield (gauntlet gripping its edge), raised open left hand,
swept-back winged helm, layered pauldrons, deep-crimson torn cape, long fleur-de-lis tabard, rubble at the feet. Emissive (fullbright) layer on a 2nd texture: sigil ring + cross + halo + sparks, eyes, chest sun, rim lights.
Player cubes (posed) + extra cubes on one 256x256 main sheet (skin top-left 64x64) + a 256x256 glow sheet. .bbmodel is written by this script (rule-15 fallback), not hand-modelled in the app.
The shield's detailed mesh is modelled in Blender (tools/blender/gacha_last_bulwark_prop.py); here it is the matching cube version.
Run: python3 tools/blockbench/gacha_new/last_bulwark.py"""
import json, os, sys, math, io, base64, uuid
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); BB = os.path.join(HERE, '..')
sys.path.insert(0, BB)
import gacha_characters as G

# warm battered steel, deep crimson, gold trim
ST, STD, STL, STW = (142, 138, 146), (88, 84, 96), (200, 194, 196), (120, 112, 112)
CR, CRD, CRL = (128, 22, 34), (80, 14, 24), (160, 34, 44)
GOLD, GOLD_D, GOLD_L, DARK = (226, 176, 62), (156, 112, 40), (255, 226, 130), (30, 28, 38)
BLOOD = (104, 18, 22)
S = 256
H = G.hsh

# ------------------------------------------------------------------ vector helpers
add = lambda a, b: [x + y for x, y in zip(a, b)]
sub = lambda a, b: [x - y for x, y in zip(a, b)]
mul = lambda a, k: [x * k for x in a]
def norm(a): n = math.sqrt(sum(x * x for x in a)) or 1; return [x / n for x in a]
def cross(a, b): return [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]]
def dirrot(d):   # euler that sends a cube's +y axis onto direction d
    d = norm(d); return (math.degrees(math.asin(max(-1, min(1, d[2])))), 0, math.degrees(math.atan2(-d[0], d[1])))
def rotx(p, o, deg):   # rotate point about x axis through o (Blockbench +x turns a hanging limb's foot forward, -z)
    a = math.radians(deg); y, z = p[1] - o[1], p[2] - o[2]
    return [p[0], o[1] + y * math.cos(a) - z * math.sin(a), o[2] + y * math.sin(a) + z * math.cos(a)]

# ------------------------------------------------------------------ texture packing (two sheets)
class Pack:
    def __init__(self, keep=0): self.im = Image.new('RGBA', (S, S), (0, 0, 0, 0)); self.x, self.y, self.row, self.keep = 0, 0, 0, keep
    def alloc(self, w, h, d):
        sw, sh = 2 * (w + d), d + h
        if self.keep and self.y < self.keep and self.x < self.keep: self.x = self.keep
        if self.x + sw > S:
            self.x, self.y, self.row = 0, self.y + self.row, 0
            if self.keep and self.y < self.keep: self.x = self.keep
        assert self.y + sh <= S, 'sheet full at %s' % ((w, h, d),)
        u, v = self.x, self.y; self.x += sw; self.row = max(self.row, sh); return u, v
main, fxs = Pack(64), Pack()
els = []

def paint_fx(im, u, v, w, h, d, pat):   # emissive layer: pat returns (r,g,b,a) or None (transparent); only the front/back faces are drawn
    faces = {'front': (u + d, v + d, w, h), 'back': (u + 2 * d + w, v + d, w, h)}
    for f, (x0, y0, fw, fh) in faces.items():
        for j in range(fh):
            for i in range(fw):
                c = pat(f, i, j, fw, fh)
                if c and c[3] >= 100: im.putpixel((x0 + i, y0 + j), tuple(c[:3]) + (255,))   # emissive mode ignores soft alpha: pixels are lit or absent

def cube(name, c, s, col=ST, pat=None, trim=None, hang=0, rot=None, d=None, org=None, inf=0, fx=False, uvs=None):
    """c = centre, s = size (x, y, z). d = direction the cube's long axis points. rot/org = explicit rotation about org (default the centre)."""
    if d is not None: rot = dirrot(d)
    c, s = list(c), list(s)
    w, h, dd = (max(1, int(round(x))) for x in (uvs or s))
    P = fxs if fx else main
    u, v = P.alloc(w, h, dd)
    if fx: paint_fx(P.im, u, v, w, h, dd, pat)
    else: G.paint_cube(P.im, u, v, w, h, dd, col, pat, trim, hang)
    e = G.element(name, [c[i] - s[i] / 2 for i in range(3)], [c[i] + s[i] / 2 for i in range(3)], (u, v), inf, rot, org or c)
    if fx:
        for f in e['faces'].values(): f['texture'] = 1
    els.append(e); return e
def seg(name, a, b, wd, dp, col=ST, pat=None, trim=None, ov=0.5, **kw):   # a cube from a to b (+ small overlap so joints close)
    dv = sub(b, a); ln = math.sqrt(sum(x * x for x in dv)) + ov
    return cube(name, mul(add(a, b), .5), (wd, ln, dp), col, pat, trim, d=dv, uvs=(wd, ln, dp), **kw)

# ------------------------------------------------------------------ painters
def combo(*ps):
    def p(f, i, j, fw, fh):
        for q in ps:
            r = q(f, i, j, fw, fh)
            if r: return r
        return None
    return p
def worn(f, i, j, fw, fh):          # rivets on the corners, dents, scratches, dried blood
    if f in ('top', 'bottom'): return None
    if (i in (1, fw - 2)) and (j in (1, fh - 2)) and fw > 4 and fh > 4: return STL
    h = H(i, j, fw * 7 + fh)
    if h < 0.08: return STD
    if h > 0.968: return BLOOD
    if h > 0.93 and f == 'front': return STW
    return None
def rim(c=GOLD):                    # gold rim round every side face
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return None
        return c if (i == 0 or j == 0 or i == fw - 1 or j == fh - 1) else None
    return p
def band(c, row):
    return lambda f, i, j, fw, fh: c if f in ('front', 'back', 'left', 'right') and j == row else None
def edge_x(c):                      # gold stripe along the left/right edges of front+back
    return lambda f, i, j, fw, fh: c if f in ('front', 'back') and (i == 0 or i == fw - 1) else None
def tatter(power=1.0, k=0.5, seed=11):   # ragged transparent holes, denser toward the hem
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return None
        t = j / max(1, fh - 1)
        if H(i, j, seed) < k * t ** power: return 'CUT'
        if H(i + 3, j + 5, seed + 1) < 0.05: return BLOOD
        return None
    return p
def edge_cut(seed=4):               # sawtooth hem
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return None
        if j >= fh - 3 and ((i * 3 + seed) % 5) + j >= fh + 1 - (i % 2): return 'CUT'
        return None
    return p

FLEUR = ['...#...', '..###..', '..###..', '#.###.#', '#######', '.#.#.#.', '...#...', '..###..', '...#...']
def fleur(col, cy, faces=('front',)):
    def p(f, i, j, fw, fh):
        if f not in faces: return None
        x, y = i - (fw // 2 - 3), j - cy
        if 0 <= x < 7 and 0 <= y < 9 and FLEUR[y][x] == '#': return col
        return None
    return p

def helm(f, i, j, fw, fh):
    if f == 'front':
        if j == 3 and 1 <= i <= fw - 2: return DARK                        # visor slit (the glow layer lights it)
        if j == 4 and 1 <= i <= fw - 2 and i % 2 == 0: return DARK         # vents
        if j == 5 and i in (fw // 2 - 1, fw // 2): return STD              # nose ridge
        if j >= fh - 2: return GOLD
    if f in ('left', 'right', 'back') and j == 1: return GOLD
    return worn(f, i, j, fw, fh)
def chestp(f, i, j, fw, fh):
    if f == 'front':
        if i == fw // 2 - 1 or i == fw // 2: return STL if j < 8 else None
        if j == fh - 1: return GOLD
    return worn(f, i, j, fw, fh)
def tabard(f, i, j, fw, fh):
    if f == 'front':
        if j == fh - 1 or i == 0 or i == fw - 1: return GOLD
        if j == fh - 2 and i % 2 == 0: return GOLD_D
        r = fleur(GOLD, 3)(f, i, j, fw, fh)
        if r: return r
        r = fleur(GOLD_D, 13)(f, i, j, fw, fh) if fh > 24 else None
        if r: return r
        if (i + j) % 4 == 0 and j > fh - 3: return 'CUT'
    return None
def cape_back(f, i, j, fw, fh):
    if f in ('front', 'back'):
        t = j / max(1, fh - 1)
        if H(i, j, 3) < 0.04 + 0.62 * t ** 2.2 and j > fh // 4: return 'CUT'
        if f == 'back':
            r = fleur(GOLD_D, 6)(f, i, j, fw, fh) if fw >= 9 else None
            if r: return r
            if i in (0, fw - 1) or (i == fw // 2 and 14 < j < fh - 6): return CRD
        if H(i + 7, j + 2, 8) < 0.06: return BLOOD
    return None
def shield_face(f, i, j, fw, fh):
    """tower shield front: steel frame, crimson gate panel with plank lines, gold trim, fleur banners; the glow sheet adds the sigil."""
    if f in ('top', 'bottom', 'left', 'right'): return STD
    if f == 'back': return STW if H(i, j, 21) > 0.07 else STD
    if i < 2 or i >= fw - 2 or j < 2 or j >= fh - 1:
        if i == 2 or i == fw - 3 or j == 2: return GOLD_D
        return STL if (i + j) % 7 else STD
    cx = fw / 2 - 0.5
    if abs(i - cx) < 0.9 and j > 8: return GOLD_D                      # gate seam
    if j % 9 == 0 and j > 5: return CRD                                # planks
    if i % 6 == 0: return CRD
    if H(i, j, 77) < 0.05: return STD                                  # chips
    if H(i, j, 31) > 0.975: return BLOOD
    if j > fh - 9 and (i - cx) ** 2 + (j - (fh - 9)) ** 2 < 36: return CRL if (i + j) % 2 else None   # arched top glow tint
    return None
def merlon(f, i, j, fw, fh): return STL if f in ('top', 'front') and (i == 0 or j == 0) else (GOLD_D if f == 'front' and j == fh - 1 else None)
def rubble(f, i, j, fw, fh): return STD if H(i, j, 5) < 0.2 else (STL if H(i, j, 6) > 0.9 else None)

# glow painters (colour + alpha)
def sigil(f, i, j, fw, fh):
    """radiant ring + long cross + halo + sparks on the shield face; fw x fh is the whole panel."""
    cx, cy = fw / 2 - 0.5, fh * 0.30                      # sigil centre sits low from the top (j grows downward)
    dx, dy = i - cx, j - cy; r = math.hypot(dx, dy)
    if 5.2 < r < 6.4: return (255, 232, 130, 255)          # ring
    if 6.4 <= r < 8.4 and (round(math.degrees(math.atan2(dy, dx)) / 22.5) % 2 == 0) and abs(r - 7.4) < 0.7: return (255, 190, 70, 255)   # 8 radial rays
    if abs(dx) < 0.7 and -1 < dy < fh * 0.58: return (255, 238, 150, 255)           # long vertical blade of the cross
    if abs(dy) < 0.7 and abs(dx) < 6.5: return (255, 238, 150, 255)                 # crossbar
    if abs(dx) < 2.0 and abs(dy - 9) < 0.7: return (255, 214, 100, 255)             # lower guard bar
    if i == 0 or i == fw - 1 or j == 0: return (255, 200, 80, 255)                   # lit rim
    if H(i, j, 71) > 0.99: return (255, 250, 200, 255)                              # sparks
    return None
def rim_light(f, i, j, fw, fh): return (255, 206, 90, 210) if (i == 0 or j == 0 or i == fw - 1 or j == fh - 1) else None
def solid(c, a=255): return lambda f, i, j, fw, fh: tuple(c) + (a,)
def halo(f, i, j, fw, fh):
    cx, cy = fw / 2 - .5, fh / 2 - .5; e = math.hypot(i - cx, j - cy) / (fw / 2)
    return (255, 220, 110, int(150 * (1 - e) ** 1.5)) if e < 1 else None
def medallion(f, i, j, fw, fh):
    cx, cy = fw / 2 - .5, fh / 2 - .5; e = math.hypot(i - cx, j - cy)
    if e < 1.4: return (255, 240, 170, 255)
    if 2.3 < e < 3.4: return (255, 206, 90, 255)
    if (abs(i - cx) < .6 or abs(j - cy) < .6) and e < 4.6: return (255, 206, 90, 230)
    return None

# ------------------------------------------------------------------ pose
DY = -5.0                                           # whole upper body drops: the guardian is braced low behind the shield
Y = lambda y: y + DY
SH_L, SH_R = (6, Y(22), 0), (-6, Y(22), 0)         # shoulders. +x = the open raised hand (viewer's left), -x = the shield arm (viewer's right)
DL = norm((0.66, 0.42, -0.62))                      # left arm: up, out, forward, palm to the viewer
DR = norm((-0.22, -0.46, -0.86))                    # right arm: reaches forward to the shield edge
HIP_R, HIP_L = (-2, Y(12), 0), (2, Y(12), 0)
LEG_R, LEG_L = 56, -58                              # x rotations: front leg forward, back leg kneeling back
HAND_L = add(SH_L, mul(DL, 12)); HAND_R = add(SH_R, mul(DR, 12))

def player():
    skin = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    for (u, v, w, h, d) in ((0, 0, 8, 8, 8), (16, 16, 8, 12, 4), (40, 16, 4, 12, 4), (32, 48, 4, 12, 4), (0, 16, 4, 12, 4), (16, 48, 4, 12, 4)):
        G.paint_cube(skin, u, v, w, h, d, ST, worn)
    main.im.paste(skin, (0, 0))
    pose = {'left_arm': (dirrot([-x for x in DL]), SH_L), 'left_sleeve': (dirrot([-x for x in DL]), SH_L), 'right_arm': (dirrot([-x for x in DR]), SH_R), 'right_sleeve': (dirrot([-x for x in DR]), SH_R),
            'right_leg': ((LEG_R, 0, 0), HIP_R), 'right_pants': ((LEG_R, 0, 0), HIP_R), 'left_leg': ((LEG_L, 0, 0), HIP_L), 'left_pants': ((LEG_L, 0, 0), HIP_L)}
    out = []
    for p in G.PLAYER:
        e = G.element(*p)
        e['from'][1] += DY; e['to'][1] += DY
        if e['name'] in pose: e['rotation'], e['origin'] = list(pose[e['name']][0]), list(pose[e['name']][1])
        out.append(e)
    return out

def build():
    # ---------------- helm: dome, brow, faceplate, swept wing-crest horns merged into the helm, deep-crimson plume angled back off the nape
    cube('helm', (0, Y(28.5), 0), (9.4, 9.4, 9.4), ST, helm, GOLD)
    cube('brow', (0, Y(30.6), -0.2), (10.4, 1.6, 9.8), STD, rim(GOLD_D))
    cube('crest', (0, Y(34), 0), (1.6, 3.2, 9.4), CR, rim(GOLD_D), None)
    cube('crest_fin', (0, Y(35.8), 2.4), (1.2, 2.2, 4.4), CR, None, GOLD, rot=(-24, 0, 0))
    cube('cheek_r', (-4.9, Y(26.6), -1.4), (1.6, 4.4, 6.4), STD, rim(GOLD_D)); cube('cheek_l', (4.9, Y(26.6), -1.4), (1.6, 4.4, 6.4), STD, rim(GOLD_D))
    for s in (-1, 1):   # two swept spikes per side: base buried in the helm, tips raked up and back
        for k, (dz, up, ln) in enumerate(((0.5, 0.55, 5.2), (-2.2, 0.35, 4.2))):
            a = [s * 4.2, Y(30.2 - k * 1.6), dz]; b = add(a, mul(norm([s * 0.55, up, 0.95 + 0.3 * k]), ln))
            seg('horn%d_%d' % (s, k), a, b, 2.4, 1.8, STL, rim(GOLD_D), None, ov=0.2)
            seg('horn_tip%d_%d' % (s, k), b, add(b, mul(norm([s * 0.5, up + 0.1, 1.0]), 3.4)), 1.4, 1.2, STL, None, None, ov=0.2)
    pl = [[0, Y(35.2), 3.2], [0, Y(36.0), 8.0], [0.2, Y(35.2), 13.4], [0.8, Y(33.4), 19.0], [1.6, Y(30.8), 24.0]]
    for i in range(4):
        w = (4.2, 3.6, 2.8, 2.0)[i]; seg('plume%d' % i, pl[i], pl[i + 1], w, 1.6 + (3 - i) * .25, (150, 24, 34) if i % 2 == 0 else CRL, tatter(0.8, 0.28, 20 + i), None, ov=0.7)
    cube('gorget', (0, Y(23.0), -0.4), (9.6, 2.4, 6.6), STD, rim(GOLD_D))
    # ---------------- torso: breastplate, chest sun (glow), belt, tassets
    cube('chest', (0, Y(18.0), 0), (11.6, 11.6, 7.2), ST, chestp, STD)
    cube('chest_ridge', (0, Y(18.4), -3.9), (2.0, 9.0, 1.2), STL, rim(GOLD_D))
    cube('chest_gold', (0, Y(13.6), -3.8), (11.8, 1.4, 1.0), GOLD, None, GOLD_D)
    cube('belt', (0, Y(12.0), 0), (10.2, 2.4, 6.2), (96, 66, 44), band(GOLD, 0), GOLD)
    cube('buckle', (0, Y(12.0), -3.4), (3.0, 2.6, 1.0), GOLD, rim(GOLD_D))
    cube('tabard', (1.2, Y(12) - 6.4, -3.9), (5.0, 12.5, 0.9), CR, tabard, GOLD, rot=(8, 0, 0), org=(1.2, Y(11.4), -3.4), hang=2, uvs=(5, 12, 1))
    cube('tabard2', (1.2, Y(12) - 14.4, -4.9), (4.2, 4.0, 0.8), CRD, tabard, GOLD, rot=(8, 0, 0), org=(1.2, Y(11.4), -3.4), hang=1, uvs=(4, 4, 1))
    cube('tasset_f', (-3.4, Y(9.6), -3.2), (5.4, 5.0, 1.6), ST, combo(rim(GOLD_D), worn), STD, rot=(14, 0, 0), org=(-3.4, Y(11.8), -3.2))
    cube('tasset_r', (-5.0, Y(9.4), 0), (1.8, 5.6, 6.0), ST, combo(rim(GOLD_D), worn), STD, rot=(0, 0, 12), org=(-4.4, Y(11.8), 0))
    cube('tasset_l', (5.0, Y(9.4), 0), (1.8, 5.6, 6.0), ST, combo(rim(GOLD_D), worn), STD, rot=(0, 0, -12), org=(4.4, Y(11.8), 0))
    # ---------------- cape: wide, deep crimson, ragged, swept back and out; big streamer toward the open hand like on the card
    org_c = (0, Y(24), 3.0)
    cube('cape', (0, Y(24) - 13, 3.5), (14, 26, 0.9), CR, cape_back, CRD, rot=(-10, 0, 0), org=org_c, uvs=(14, 26, 1))
    cube('cape_l1', (7.4, Y(24) - 12, 3.5), (8, 23, 0.8), CRD, cape_back, CRD, rot=(-10, 0, 16), org=(4, Y(24), 3.2), uvs=(8, 23, 1))
    cube('cape_r1', (-7.4, Y(24) - 12, 3.5), (8, 23, 0.8), CRD, cape_back, CRD, rot=(-10, 0, -14), org=(-4, Y(24), 3.2), uvs=(8, 23, 1))
    cube('cape_l2', (12.6, Y(24) - 9, 3.0), (8, 18, 0.7), CR, tatter(0.6, 0.75, 33), CRD, rot=(-6, 0, 34), org=(6, Y(24), 3.0), uvs=(8, 18, 1))
    cube('cape_r2', (-12.4, Y(24) - 8, 3.0), (7, 16, 0.7), CR, tatter(0.6, 0.75, 34), CRD, rot=(-6, 0, -30), org=(-6, Y(24), 3.0), uvs=(7, 16, 1))
    cube('cape_stream', (15.0, Y(22) - 2, 3.2), (6, 17, 0.7), CRL, tatter(0.5, 0.7, 36), CRD, rot=(-4, 0, 62), org=(7, Y(22), 3.2), uvs=(6, 17, 1))
    cube('cape_stream2', (14.0, Y(19) - 9, 4.4), (5, 13, 0.6), CR, tatter(0.5, 0.8, 37), CRD, rot=(-14, 0, 42), org=(8, Y(19), 4.0), uvs=(5, 13, 1))
    # ---------------- shoulders: layered rounded plates (three stacked, each smaller, flaring outward) with gold rims
    for s in (-1, 1):
        cube('pauld%d_3' % s, (s * 7.2, Y(25.2), 0), (6.8, 1.8, 7.6), STL, combo(rim(GOLD), worn), GOLD, rot=(0, 0, s * -10), org=(s * 4, Y(25), 0))
        cube('pauld%d_2' % s, (s * 7.8, Y(23.6), 0), (8.0, 2.2, 8.6), ST, combo(rim(GOLD), worn), GOLD, rot=(0, 0, s * -14), org=(s * 4, Y(24), 0))
        cube('pauld%d_1' % s, (s * 8.6, Y(21.8), 0), (8.8, 2.4, 9.2), STD, combo(rim(GOLD_D), worn), GOLD_D, rot=(0, 0, s * -18), org=(s * 4, Y(23), 0))
        cube('pauld%d_dome' % s, (s * 5.4, Y(25.9), 0), (4.0, 1.4, 5.6), STL, rim(GOLD))
    # ---------------- left arm (raised, open hand): couter, vambrace, palm and fanned fingers
    d = DL; side = norm(cross([0, 1, 0], d)); up = norm(cross(d, side))
    P = lambda t, so=0, uo=0: add(add(add(SH_L, mul(d, t)), mul(side, so)), mul(up, uo))
    seg('l_couter', P(5.0), P(7.6), 5.8, 5.8, STL, rim(GOLD), None, ov=0)
    seg('l_vambrace', P(7.2), P(11.6), 6.0, 6.0, STD, combo(rim(GOLD_D), worn), None, ov=0)
    seg('l_palm', P(11.4), P(14.6), 5.6, 2.4, ST, rim(GOLD_D), None, ov=0)
    for k, (so, ang, ln) in enumerate(((-2.0, -26, 4.4), (-0.7, -9, 5.2), (0.7, 9, 5.0), (2.0, 26, 4.0))):
        fd = norm(add(mul(d, math.cos(math.radians(ang))), mul(side, math.sin(math.radians(ang)))))
        a = P(14.2, so); seg('l_f%d' % k, a, add(a, mul(fd, ln)), 1.5, 1.4, ST, rim(GOLD_D), None, ov=0.2)
    a = P(12.4, -3.2); seg('l_thumb', a, add(a, mul(norm(add(mul(d, 0.6), mul(side, -0.8))), 3.2)), 1.5, 1.4, ST, rim(GOLD_D), None, ov=0.2)
    # ---------------- right arm (shield arm): couter, vambrace, big fist wrapped round the shield's inner edge
    d = DR; side = norm(cross([0, 1, 0], d)); up = norm(cross(d, side))
    P = lambda t, so=0, uo=0: add(add(add(SH_R, mul(d, t)), mul(side, so)), mul(up, uo))
    seg('r_couter', P(4.6), P(7.2), 5.8, 5.8, STL, rim(GOLD), None, ov=0)
    seg('r_vambrace', P(7.0), P(11.4), 6.0, 6.0, STD, combo(rim(GOLD_D), worn), None, ov=0)
    seg('r_fist', P(11.2), P(14.8), 6.2, 5.4, ST, combo(rim(GOLD_D), worn), None, ov=0)
    for k in range(4):      # knuckles curl over the edge, on the shield's face
        a = add(HAND_R, [-2.6, 2.6 - k * 1.7, -3.7]); cube('r_knuckle%d' % k, a, (3.0, 1.7, 2.2), STL, rim(GOLD_D), None)
    # ---------------- legs: cuisse, knee cop, greave, sabaton; all swing about the hip with the leg
    for s, hip, lr in ((-1, HIP_R, LEG_R), (1, HIP_L, LEG_L)):
        part = lambda n, c, sz, col, pat=None, trim=None, uvs=None: cube(n, add(hip, c), sz, col, pat, trim, rot=(lr, 0, 0), org=list(hip), uvs=uvs)
        part('cuisse%d' % s, (0, -3.2, -0.1), (4.8, 6.6, 5.4), ST, combo(rim(GOLD_D), worn), STD)
        part('knee%d' % s, (0, -6.6, -3.0), (4.6, 3.8, 2.2), STL, rim(GOLD), STD)
        part('knee_spike%d' % s, (0, -6.6, -4.6), (1.2, 1.2, 1.6), GOLD, None)
        part('greave%d' % s, (0, -9.0, 0), (4.8, 6.0, 5.2), STD, combo(rim(GOLD_D), worn), ST)
        part('boot%d' % s, (0, -11.5, -0.9), (5.2, 2.2, 6.6), ST, combo(rim(GOLD_D), worn), STD)
        part('toe%d' % s, (0, -11.6, -4.7), (4.0, 1.8, 2.4), STD, None)
    # ---------------- the tower shield: slab + tapering arched top + crenellated rim, glued in front of the knight
    CX, ZF, ZB = -18.4, -13.2, -9.6                  # centre x, front plane, back plane
    zc = (ZF + ZB) / 2
    cube('shield', (CX, 17.5, zc), (20, 35, 3.6), CR, shield_face, STD, uvs=(20, 35, 4))
    cube('shield_up1', (CX, 38.0, zc), (17, 6, 3.4), CR, shield_face, STD, uvs=(17, 6, 3))
    cube('shield_up2', (CX, 43.0, zc), (13, 5, 3.2), CR, shield_face, STD, uvs=(13, 5, 3))
    cube('shield_cap', (CX, 46.6, zc), (15, 2.2, 4.2), ST, combo(rim(GOLD), worn), GOLD)
    for k in range(5):
        cube('merlon%d' % k, (CX - 6 + k * 3.0, 49.6, zc), (2.0, 3.8, 3.6), ST, merlon, STD)
    cube('shield_rim_l', (CX + 10.4, 18.5, zc), (1.4, 33, 4.4), STD, combo(rim(GOLD_D), worn), STD)
    cube('shield_rim_r', (CX - 10.4, 18.5, zc), (1.4, 33, 4.4), STD, combo(rim(GOLD_D), worn), STD)
    cube('shield_foot', (CX, 0.9, zc), (21.6, 1.8, 4.6), STD, combo(rim(GOLD_D), worn), STD)
    cube('shield_boss', (CX, 10.5, ZF - 0.8), (4.2, 4.2, 1.6), GOLD, rim(GOLD_D), GOLD_D)
    for s in (-1, 1):     # crimson fleur banners hanging off the arch, like the card
        cube('banner%d' % s, (CX + s * 9.6, 35.0, ZF - 0.5), (3.6, 11, 0.8), CR, combo(tabard), GOLD, uvs=(4, 11, 1), hang=1)
    # ---------------- rubble and chips at the feet
    for k, (x, z, w, h, dd, ry) in enumerate(((-5, -9, 4.4, 2.6, 3.6, 20), (4, -10, 3.6, 1.8, 3.0, -15), (-12, -6, 3.0, 2.0, 3.0, 40), (9, -5, 3.0, 1.6, 2.6, 10), (-1, 7, 4.0, 2.2, 3.0, -25), (7, 4, 2.4, 1.4, 2.4, 30), (-9.5, 2, 2.6, 1.8, 2.6, 15))):
        cube('rock%d' % k, (x, h / 2 - 0.2, z), (w, h, dd), STD, rubble, STW, rot=(0, ry, 0))

    # ---------------- emissive layer: sigil panel on the shield (ring, cross, halo, sparks), rim light, eyes, chest sun, boss, cape-back sun
    cube('fx_sigil', (CX, 22.5, ZF - 0.55), (16, 28, 0.5), None, sigil, fx=True, uvs=(16, 28, 1))
    cube('fx_sigil_arch', (CX, 39.5, ZF - 0.55), (13, 8, 0.5), None, lambda f, i, j, fw, fh: (255, 210, 90, 230) if (i == 0 or i == fw - 1 or j == 0) else None, fx=True, uvs=(13, 8, 1))
    cube('fx_rim_l', (CX + 10.4, 18.5, ZF - 0.2), (0.6, 33, 0.5), None, rim_light, fx=True, uvs=(1, 33, 1))
    cube('fx_rim_r', (CX - 10.4, 18.5, ZF - 0.2), (0.6, 33, 0.5), None, rim_light, fx=True, uvs=(1, 33, 1))
    cube('fx_boss', (CX, 10.5, ZF - 1.65), (4, 4, 0.4), None, medallion, fx=True, uvs=(4, 4, 1))
    cube('fx_eyes', (0, Y(28.3), -4.95), (7.4, 1.4, 0.4), None, lambda f, i, j, fw, fh: (255, 230, 120, 255) if i in (1, 2, fw - 3, fw - 2) else None, fx=True, uvs=(7, 1, 1))
    cube('fx_chest', (0, Y(19.8), -4.55), (5, 5, 0.4), None, medallion, fx=True, uvs=(5, 5, 1))
    cube('fx_belt', (0, Y(12.0), -3.95), (3.2, 2.8, 0.4), None, rim_light, fx=True, uvs=(3, 3, 1))

def tex(i, P, name, emissive=False):
    buf = io.BytesIO(); P.im.save(buf, 'PNG')
    return {'path': '', 'name': name, 'id': str(i), 'width': S, 'height': S, 'uv_width': S, 'uv_height': S, 'render_mode': 'emissive' if emissive else 'default', 'visible': True, 'internal': True, 'saved': False,
            'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}

def bulwark():
    pl = player(); build()
    allel = pl + els
    return {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': 'last_bulwark', 'resolution': {'width': S, 'height': S}, 'elements': allel, 'outliner': [e['uuid'] for e in allel],
            'textures': [tex(0, main, 'last_bulwark.png'), tex(1, fxs, 'last_bulwark_glow.png', True)]}, main.im

if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha'); os.makedirs(out, exist_ok=True)
    m, sheet = bulwark()
    json.dump(m, open(os.path.join(out, 'last_bulwark.bbmodel'), 'w')); sheet.save(os.path.join(out, 'last_bulwark_sheet.png')); fxs.im.save(os.path.join(out, 'last_bulwark_glow.png'))
    print('wrote', len(m['elements']), 'cubes; main rows', main.y + main.row, 'fx rows', fxs.y + fxs.row)

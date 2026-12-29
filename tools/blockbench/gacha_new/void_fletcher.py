"""Void Fletcher (SSSR archer): long-legged, side-stepping archer in a torn black-violet hooded cloak, flowing silver-lavender hair, pointed ears, one glowing violet eye under a side-swept fringe,
open bodice with gold chains, vambraces, gold garters, thigh-high stockings, winged gold boots, tall gold-and-black longbow with a glowing drawn string and a star-tipped arrow, a star halo and floating shards.
Player cubes + extra cubes on one 256x256 sheet (skin top-left 64x64). .bbmodel is WRITTEN BY THIS SCRIPT (rule-15 fallback), not hand-modelled in the Blockbench app.
Run: python3 tools/blockbench/gacha_new/void_fletcher.py"""
import json, math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from cinder_sage import build256, A, combo   # reuse the 256-sheet builder + side-effect-free gacha_art loader (read-only)
from gacha_characters import hsh

BLK, BLK_D, VIO, VIO_D, GOLD, SILV = (30, 22, 44), (16, 12, 26), (122, 56, 205), (84, 34, 150), (232, 188, 96), (226, 228, 244)
GLOW, MAG, LAV, SKINC, PALE = (240, 160, 255), (226, 72, 238), (190, 168, 240), (242, 208, 186), (252, 246, 255)
U = 3                       # head/torso/arms lifted 3 so the legs read long
SG = 1                      # rotation sign for forward-leg / arm swings (checked against the render)
SY = 1                      # rotation sign about Y for the draw-arm segments
E = lambda n, f, t, c, inf=0, rot=None, org=None, pat=None, trim=None, hang=0: (n, f, t, c, pat, trim, hang, inf, rot, org)
def EU(n, f, t, c, inf=0, rot=None, org=None, pat=None, trim=None, hang=0):
    """same as E but lifted by U (upper body)"""
    return E(n, (f[0], f[1] + U, f[2]), (t[0], t[1] + U, t[2]), c, inf, rot, (org[0], org[1] + U, org[2]) if org else None, pat, trim, hang)

def stars(col, p=0.07, seed=3):
    return lambda f, i, j, fw, fh: col if f in ('front', 'back', 'left', 'right') and hsh(i, j, seed) < p else None
def edge(col):   # glowing trim down both sides of a panel
    return lambda f, i, j, fw, fh: col if f in ('front', 'back') and (i == 0 or i == fw - 1) else None
def rag(n=3, cut=0.7, seed=1):   # ragged torn hem: the last n rows are eaten away
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom') or j < fh - n: return None
        r = fh - 1 - j
        return 'CUT' if hsh(i, j, seed) < cut * (n - r) / n else None
    return p
def lined(col_in, seed=2, glow=0.06):   # saturated violet lining on the faces that show the inside, star specks on top
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return None
        if hsh(i, j, seed) < glow: return GLOW
        return col_in if f == 'front' else None
    return p
def grad(c1, c2):   # vertical gradient on front/back faces
    def p(f, i, j, fw, fh):
        if f not in ('front', 'back', 'left', 'right'): return None
        k = j / max(1, fh - 1); return tuple(int(c1[n] * (1 - k) + c2[n] * k) for n in range(3))
    return p
def chain(f, i, j, fw, fh): return GOLD if (i + j) % 2 == 0 else BLK_D
def checker_off(f, i, j, fw, fh): return None

def seg(name, p0, p1, w, h, col, pat=None, trim=None, inf=0):
    """cube whose long (z) axis runs from p0 to p1 in the X-Z plane (constant y), rotated about Y to fit"""
    (x0, z0), (x1, z1), y = p0, p1, h[0]
    L = math.hypot(x1 - x0, z1 - z0) + 0.4; cx, cz = (x0 + x1) / 2, (z0 + z1) / 2
    ang = math.degrees(math.atan2(x1 - x0, -(z1 - z0)))
    return E(name, (cx - w / 2, y, cz - L / 2), (cx + w / 2, h[1], cz + L / 2), col, inf, (0, SY * ang, 0), (cx, y, cz), pat, trim)

def bow_chain(x, y0, offs, th, col, name, trim=None, w=2.2, pat=None, bz=0.0, sgn=1):
    """cubes along a (dy, dz) polyline from the grip centre y0; sgn +1 up, -1 down. Each is rotated about X so segments join into a curve."""
    out = []
    for k in range(len(offs) - 1):
        (d0, z0), (d1, z1) = offs[k], offs[k + 1]
        y_a, y_b = y0 + sgn * d0, y0 + sgn * d1; za, zb = bz + z0, bz + z1
        L = math.hypot(y_b - y_a, zb - za) + 0.8; cy, cz = (y_a + y_b) / 2, (za + zb) / 2; ang = math.degrees(math.atan2(zb - za, y_b - y_a))
        out.append(E('%s%d' % (name, k), (x - w / 2, cy - L / 2, cz - th / 2), (x + w / 2, cy + L / 2, cz + th / 2), col, 0, (ang, 0, 0), (x, cy, cz), pat, trim))
    return out

def fletcher():
    pal = (BLK, BLK_D, GOLD, SILV, (196, 90, 255))
    skin = A.skin('ssr', 2, out='void_fletcher_tmp', pal=pal, hood=False, acc=GOLD)
    # ---- face: crisp violet eye (viewer's right), dark brow, side-swept silver fringe that hides the other eye, hair framing the cheeks
    def P(x, y, c): skin.putpixel((8 + x, 8 + y), tuple(c) + (255,))
    for y in range(8):
        for x in range(8): P(x, y, SKINC)
    for x in range(8):                                 # fringe: sweeps from the viewer's right down across the left eye
        for y in range(3): P(x, y, SILV)
    for x in range(8): P(x, 0, LAV if x % 3 == 0 else SILV)
    for (x, y) in ((0, 3), (1, 3), (2, 3), (1, 4), (2, 4), (0, 4), (0, 5), (1, 5), (0, 6), (0, 7), (7, 3), (7, 4), (7, 5), (6, 3)): P(x, y, SILV if (x + y) % 3 else LAV)
    for (x, y) in ((3, 2), (3, 3)): P(x, y, (196, 200, 224))
    for x in (4, 5, 6): P(x, 3, (62, 32, 96))           # brow
    P(4, 4, (255, 240, 255)); P(5, 4, (214, 96, 255)); P(6, 4, (140, 48, 210))       # eye: white corner, bright iris, deep rim
    P(4, 5, (232, 170, 200)); P(5, 5, (200, 120, 230)); P(3, 5, (226, 186, 164))
    P(3, 6, (214, 168, 150)); P(4, 6, (214, 168, 150)); P(4, 7, (186, 84, 110)); P(3, 7, (186, 84, 110))     # nose / lips
    P(6, 6, (240, 150, 170))                              # blush
    # chest skin for the open bodice (body front is at (20,20) 8x12): a V of bare skin under the collar
    for y, xs in enumerate(((1, 6), (2, 5), (3, 4))): [skin.putpixel((20 + x, 20 + y), SKINC + (255,)) for x in range(xs[0], xs[1] + 1)]
    BX, BZ, BY = 5.0, -11.8, 26.0            # bow centre line (x), grip z, grip y
    offs = [(0, 0), (4, 0.2), (8, 1.2), (12, 3.0), (16, 5.4), (19.5, 8.0)]
    S = (BX - 0.2, 0.5)                            # nock / drawing-hand point (x, z)
    inlay = lambda f, i, j, fw, fh: VIO if (i + j) % 5 == 0 else None
    shards = [(math.radians(a * 45), 17.0 if a % 2 else 20.0) for a in range(8)]
    x = [
        # ---- hair: long layered silver/lavender fall down the back, wind-swept streams, face locks
        EU('hair_back_a', (-4.6, 9, 4.2), (4.6, 33, 5.4), SILV, 0, (3, 0, 0), (0, 33, 4.5), None, LAV, 6),
        EU('hair_back_b', (-3.6, 6, 5.2), (3.6, 26, 6.4), LAV, 0, (7, 0, 0), (0, 30, 5), None, (150, 120, 210), 7),
        EU('hair_back_c', (-1.8, 4, 6.0), (1.4, 18, 7.2), PALE, 0, (11, 0, 4), (0, 24, 6), None, LAV, 7),
        EU('hair_flow_l1', (2, 8, 5), (6, 30, 6.2), SILV, 0, (8, 0, -10), (2.5, 30, 5), None, LAV, 6),
        EU('hair_flow_l2', (4, 8, 6.2), (8.4, 22, 7.4), LAV, 0, (12, 0, -16), (4.5, 24, 6), None, (150, 120, 210), 7),
        EU('hair_flow_l3', (6.6, 6, 7.4), (9.0, 15, 8.4), PALE, 0, (16, 0, -22), (6.5, 17, 7), None, LAV, 6),
        EU('hair_flow_r1', (-6.4, 10, 4.4), (-2, 29, 5.6), LAV, 0, (6, 0, 12), (-2.5, 29, 5), None, (150, 120, 210), 5),
        EU('hair_flow_r2', (-8.6, 8, 5.4), (-5.6, 22, 6.6), SILV, 0, (10, 0, 20), (-5, 22, 6), None, LAV, 6),
        EU('lock_l', (4.4, 16, -4.8), (6.0, 32, -3.0), SILV, 0, (0, 0, -3), (5, 32, -4), None, LAV, 4),
        EU('lock_l2', (6.0, 14, -4.2), (7.2, 25, -2.6), LAV, 0, (0, 0, -8), (6.4, 25, -3.4), None, (150, 120, 210), 4),
        EU('lock_r', (-6.0, 17, -4.8), (-4.4, 32, -3.0), SILV, 0, (0, 0, 3), (-5, 32, -4), None, LAV, 4),
        EU('lock_r2', (-7.4, 15, -4.2), (-6.0, 26, -2.6), PALE, 0, (0, 0, 8), (-6.6, 26, -3.4), None, LAV, 4),
        EU('ear_l', (4.8, 28.6, -0.8), (8.8, 30.6, 1.0), SKINC, 0, (0, 0, 14), (4.8, 29.6, 0), None, (224, 170, 150)),
        EU('ear_r', (-8.8, 28.6, -0.8), (-4.8, 30.6, 1.0), SKINC, 0, (0, 0, -14), (-4.8, 29.6, 0), None, (224, 170, 150)),
        # ---- hood (violet interior, glowing magenta edge, star specks)
        EU('hood_top', (-5.2, 31.8, -5.2), (5.2, 34.0, 5.4), BLK, 0, None, None, stars(GLOW, 0.1, 5), MAG),
        EU('hood_back', (-5.2, 22, 3.4), (5.2, 33.8, 5.8), BLK, 0, None, None, combo(lined(VIO, 6, 0.1), stars(GLOW, 0.08, 6)), MAG, 3),
        EU('hood_l', (4.2, 24, -4.4), (5.6, 32.8, 4.4), BLK, 0, None, None, combo(lined(VIO, 7, 0.1), edge(MAG)), VIO),
        EU('hood_r', (-5.6, 24, -4.4), (-4.2, 32.8, 4.4), BLK, 0, None, None, combo(lined(VIO, 8, 0.1), edge(MAG)), VIO),
        EU('hood_brim', (-5.2, 31.8, -5.7), (5.2, 33.0, -4.4), BLK, 0, (-8, 0, 0), (0, 32, -5), edge(GOLD), GOLD),
        EU('hood_drape', (-3.8, 27, 5.6), (3.8, 33.5, 7.4), BLK, 0, (14, 0, 0), (0, 33, 5.6), combo(lined(VIO, 18, 0.1), edge(MAG)), MAG, 4),
        # ---- cloak: mantle, layered ragged back panels at different angles, floating tatters
        EU('mantle', (-6.4, 21, -3.4), (6.4, 25, 3.9), BLK, 0, None, None, combo(edge(MAG), stars(GOLD, 0.05, 9)), GOLD),
        EU('cape_a', (-6.2, 1, 4.4), (6.2, 25, 5.6), BLK, 0, (4, 0, 0), (0, 25, 4.5), combo(edge(MAG), stars(GLOW, 0.07, 10), rag(4, 0.8, 31)), MAG, 5),
        EU('cape_b', (-7.6, -1, 5.4), (0.4, 20, 6.4), VIO_D, 0, (9, 0, -8), (-3, 22, 5), combo(edge(VIO), stars(GLOW, 0.09, 11), rag(4, 0.85, 32)), MAG, 6),
        EU('cape_c', (0, -2, 5.6), (8.6, 19, 6.6), BLK_D, 0, (12, 0, 10), (3, 22, 5), combo(edge(MAG), stars(VIO, 0.12, 12), rag(5, 0.9, 33)), VIO, 6),
        EU('cloak_side_r', (-10, 5, -3.2), (-4, 24, 3.4), BLK, 0, (0, 0, -12), (-4.4, 24, 0), combo(edge(MAG), stars(GLOW, 0.06, 13), rag(4, 0.8, 36)), VIO, 5),
        EU('cloak_side_l', (4.6, 9, -3), (10, 24, 3), BLK_D, 0, (0, 0, 10), (4.6, 24, 0), combo(edge(VIO), stars(GLOW, 0.06, 37), rag(4, 0.8, 38)), MAG, 5),
        EU('tail_a', (-13.5, 1, 3), (-8.5, 15, 4), VIO_D, 0, (10, 0, -22), (-9, 16, 3.4), combo(stars(GLOW, 0.1, 39), rag(5, 0.9, 40), edge(MAG)), MAG, 6),
        EU('tail_b', (9, 0, 3.4), (14, 14, 4.4), BLK, 0, (14, 0, 26), (9.6, 15, 3.8), combo(stars(VIO, 0.12, 41), rag(5, 0.9, 42), edge(MAG)), MAG, 6),
        # ---- bodice: black corset, gold lacing, open V neckline (the V is cut open over bare skin), gold chains hanging at the waist
        EU('bodice', (-4.4, 14, -2.5), (4.4, 22.5, 2.5), BLK_D, 0, None, None,
           lambda f, i, j, fw, fh: ('CUT' if f == 'front' and j < 3 and (j + 1) <= i <= fw - 2 - j else (GOLD if f == 'front' and j >= 3 and i in (fw // 2 - 1, fw // 2) and j % 2 == 0 else (MAG if f == 'front' and i in (1, fw - 2) and j > 3 else None))), GOLD),
        EU('collar_gold', (-4.6, 22.2, -2.7), (4.6, 23.4, 2.7), GOLD, 0, None, None, lambda f, i, j, fw, fh: BLK_D if f == 'front' and i in (3, fw - 4) else None),
        EU('bust_star', (-1.2, 18.6, -2.9), (1.2, 21, -2.5), GOLD),
        EU('chest_chain', (-3.4, 18.8, -2.9), (3.4, 19.6, -2.6), GOLD, 0, None, None, chain),
        EU('belt', (-4.8, 11.8, -2.9), (4.8, 13.6, 2.9), BLK, 0, None, None, lambda f, i, j, fw, fh: GOLD if f == 'front' and i % 3 == 0 else None, GOLD),
        EU('belt_star', (-1.5, 10.6, -3.3), (1.5, 13.6, -2.9), GOLD),
        EU('chain_c', (-0.4, 1.4, -3.6), (0.4, 11, -3.1), GOLD, 0, (4, 0, 0), (0, 11, -3.2), chain),
        EU('chain_l', (2.2, 3.4, -3.4), (3.0, 11.6, -3.0), GOLD, 0, (0, 0, -7), (2.6, 11.8, -3.2), chain),
        EU('chain_r', (-3.0, 4.4, -3.4), (-2.2, 11.6, -3.0), GOLD, 0, (0, 0, 7), (-2.6, 11.8, -3.2), chain),
        EU('chain_ball_c', (-0.9, 0.2, -3.9), (0.9, 1.8, -2.9), MAG), EU('chain_ball_l', (2.0, 2.4, -3.8), (3.4, 3.8, -2.8), GOLD), EU('chain_ball_r', (-3.4, 3.4, -3.8), (-2.0, 4.8, -2.8), GOLD),
        # ---- skirt: asymmetric layered tattered violet/black panels at different angles, flared hem
        EU('skirt_f1', (-3.8, 1, -3.8), (4.2, 12, -2.8), BLK, 0, (-5, 0, 5), (0, 12, -3), combo(edge(GOLD), stars(GLOW, 0.06, 14), rag(4, 0.8, 50)), MAG, 5),
        EU('skirt_f2', (0.2, -1, -4.8), (7.6, 10, -3.8), VIO, 0, (-9, 0, -14), (3.6, 11, -4), combo(edge(MAG), stars(GLOW, 0.08, 51), rag(5, 0.9, 52)), MAG, 6),
        EU('skirt_f3', (-8, 0, -4.6), (-1.6, 9, -3.6), BLK_D, 0, (-8, 0, 16), (-4, 10, -4), combo(edge(VIO), stars(GLOW, 0.07, 53), rag(5, 0.9, 54)), VIO, 6),
        EU('skirt_l', (3.4, 0, -2.8), (9.4, 11, 2.8), VIO_D, 0, (0, 0, -18), (3.6, 12, 0), combo(stars(GLOW, 0.08, 15), rag(4, 0.9, 55)), MAG, 6),
        EU('skirt_r', (-9.2, 2, -2.8), (-3.4, 11, 2.8), BLK, 0, (0, 0, 20), (-3.6, 12, 0), combo(edge(MAG), rag(4, 0.9, 56)), VIO, 4),
        EU('skirt_b1', (-5, -1, 2.4), (5, 11, 3.4), BLK_D, 0, (10, 0, 0), (0, 12, 2.6), combo(edge(VIO), rag(4, 0.8, 57)), VIO, 5),
        # ---- bow arm (left, pointing forward at the target) with vambrace; right arm bent back to the string
        EU('sleeve_l', (2.5, 15, -2.5), (7.5, 25, 2.5), BLK, 0, None, None, edge(MAG), GOLD),
        EU('bracer_l', (2.3, 15.2, -2.8), (7.7, 21.5, 2.8), BLK_D, 0, None, None, lambda f, i, j, fw, fh: GOLD if j in (1, 3) or (f in ('left', 'right') and i == 2) else (MAG if j == 2 else None), GOLD),
        EU('glove_l', (2.7, 13.2, -2.2), (7.3, 16, 2.2), (46, 32, 70), 0.2, None, None, None, GOLD),
        EU('hand_l', (3.1, 12.4, -1.6), (6.9, 14.4, 1.6), SKINC, 0.1),
        EU('pauldron_l', (-0.4, 24.6, -3.2), (6.8, 28.6, 3.2), GOLD, 0, (0, 0, 12), (3, 25, 0), lambda f, i, j, fw, fh: BLK if (i + j) % 4 == 0 else None, MAG),
        EU('pauldron_r', (-9.4, 24.6, -3.2), (-2.2, 28.6, 3.2), BLK, 0, (0, 0, -12), (-6, 25, 0), combo(stars(GOLD, 0.14, 16), edge(GOLD)), GOLD),
        seg('upper_r', (-6, 0), (-8.4, 1.8), 4.6, (21.2, 26.2), BLK, edge(MAG), GOLD),
        seg('fore_r', (-8.4, 1.8), (S[0] - 0.5, S[1] + 1.0), 4.2, (21.6, 25.8), BLK, None, GOLD),
        seg('bracer_rr', (-1.0, 1.2), (S[0] - 1.0, S[1] + 0.6), 4.8, (21.4, 26.0), BLK_D, lambda f, i, j, fw, fh: GOLD if j in (1, 3) else (MAG if j == 2 else None), GOLD),
        E('hand_r', (S[0] - 1.6, BY - 2.2, S[1] - 1.4), (S[0] + 1.6, BY + 1.0, S[1] + 1.8), SKINC, 0.1),
        E('glove_r', (S[0] - 1.8, BY - 2.0, S[1] - 0.2), (S[0] + 1.8, BY + 1.2, S[1] + 2.4), (46, 32, 70), 0, None, None, None, GOLD),
        # ---- legs: lifted hip, thigh-high stockings with gold garters, winged gold greaves (rotated into a stride below)
        E('thigh_r', (-4.3, 11.6, -2.3), (-0.1, 15.4, 2.3), BLK_D, 0.15, None, None, edge(VIO), VIO),
        E('thigh_l', (0.1, 11.6, -2.3), (4.3, 15.4, 2.3), BLK_D, 0.15, None, None, edge(VIO), VIO),
        E('garter_r', (-4.6, 11.8, -2.6), (-0.1, 13.2, 2.6), GOLD, 0, None, None, lambda f, i, j, fw, fh: BLK_D if f == 'front' and i == fw // 2 else None, GOLD),
        E('garter_l', (0.1, 11.8, -2.6), (4.6, 13.2, 2.6), GOLD, 0, None, None, lambda f, i, j, fw, fh: BLK_D if f == 'front' and i == fw // 2 else None, GOLD),
        E('boot_r', (-4.4, 0, -2.4), (-0.1, 7, 2.5), BLK, 0.4, None, None, edge(VIO), GOLD),
        E('boot_l', (0.1, 0, -2.4), (4.4, 7, 2.5), BLK, 0.4, None, None, edge(VIO), GOLD),
        E('greave_r', (-4.5, 2.6, -2.9), (-0.2, 9.2, -2.2), GOLD, 0, (-7, 0, 0), (-2.3, 3, -2.5), lambda f, i, j, fw, fh: BLK_D if f == 'front' and i == fw // 2 and 1 < j < fh - 1 else None, MAG),
        E('greave_l', (0.2, 2.6, -2.9), (4.5, 9.2, -2.2), GOLD, 0, (-7, 0, 0), (2.3, 3, -2.5), lambda f, i, j, fw, fh: BLK_D if f == 'front' and i == fw // 2 and 1 < j < fh - 1 else None, MAG),
        E('knee_r', (-4.8, 8.2, -2.8), (0, 10.2, 2.8), GOLD), E('knee_l', (0, 8.2, -2.8), (4.8, 10.2, 2.8), GOLD),
        E('toe_r', (-3.8, 0, -5.4), (-0.8, 2.6, -2.2), GOLD, 0, None, None, None, BLK_D), E('toe_l', (0.8, 0, -5.4), (3.8, 2.6, -2.2), GOLD, 0, None, None, None, BLK_D),
        E('toe_tip_r', (-3.0, 0.4, -7.4), (-1.6, 2.0, -5.2), GOLD), E('toe_tip_l', (1.6, 0.4, -7.4), (3.0, 2.0, -5.2), GOLD),
        E('wing_r1', (-8.4, 4, -0.8), (-4.2, 10.6, 0.4), GOLD, 0, (0, 0, -28), (-4.4, 5, -0.2), lambda f, i, j, fw, fh: VIO if j % 2 == 0 and i == 1 else None, MAG),
        E('wing_r2', (-9.2, 3, 0.6), (-4.2, 8, 1.8), BLK, 0, (0, 0, -38), (-4.4, 4, 1.2), edge(GOLD), GOLD),
        E('wing_l1', (4.2, 4, -0.8), (8.4, 10.6, 0.4), GOLD, 0, (0, 0, 28), (4.4, 5, -0.2), lambda f, i, j, fw, fh: VIO if j % 2 == 0 and i == 1 else None, MAG),
        E('wing_l2', (4.2, 3, 0.6), (9.2, 8, 1.8), BLK, 0, (0, 0, 38), (4.4, 4, 1.2), edge(GOLD), GOLD),
        # ---- quiver on the back, belt pouch on the hip (both overlap their straps/belt)
        EU('quiver', (-3.2, 7, 4.6), (0.6, 24, 7.8), (44, 30, 64), 0, (6, 0, -8), (-1.2, 24, 5), lambda f, i, j, fw, fh: GOLD if f in ('front', 'back') and j % 5 == 0 else None, GOLD),
        EU('quiver_strap', (-3.8, 21.8, -3.2), (4.6, 23.4, 4.8), (46, 32, 70), 0, (0, 0, -34), (0, 22.6, 0), edge(GOLD), GOLD),
        EU('quiver_f1', (-3.0, 24, 5.4), (-2.2, 28.4, 6.2), VIO), EU('quiver_f2', (-1.8, 24, 5.4), (-1.0, 29.4, 6.2), MAG), EU('quiver_f3', (-0.6, 24, 5.4), (0.2, 28, 6.2), VIO),
        EU('pouch', (-8.0, 8.6, -1.6), (-4.4, 13.6, 2.2), (60, 40, 90), 0, None, None, lambda f, i, j, fw, fh: GOLD if f == 'front' and j == 1 else None, GOLD),
        EU('pouch_clasp', (-7.0, 11.6, -2.0), (-5.4, 13.0, -1.4), GOLD),
        # ---- longbow: gold limbs with violet inlay, gold ring tips, big star finials, luminous string, star-tipped arrow
        E('bow_grip', (BX - 1.3, BY - 4, BZ - 1.3), (BX + 1.3, BY + 4, BZ + 1.3), BLK_D, 0.1, None, None, lambda f, i, j, fw, fh: GOLD if j % 3 == 0 else None, GOLD),
        E('bow_wrap', (BX - 1.6, BY - 1.4, BZ - 1.6), (BX + 1.6, BY + 1.4, BZ + 1.6), GOLD),
        *bow_chain(BX, BY + 3.5, [(o[0] - 3.5 if o[0] else 0, o[1]) for o in offs], 2.6, GOLD, 'bow_up', VIO_D, 2.6, inlay, BZ, 1),
        *bow_chain(BX, BY - 3.5, [(o[0] - 3.5 if o[0] else 0, o[1]) for o in offs], 2.6, GOLD, 'bow_dn', VIO_D, 2.6, inlay, BZ, -1),
        E('bow_fin_u', (BX - 0.6, BY + 7, BZ - 2.2), (BX + 0.6, BY + 14, BZ + 0.8), BLK, 0, None, None, lambda f, i, j, fw, fh: GOLD if i in (0, fw - 1) or j in (0, fh - 1) else (GLOW if hsh(i, j, 17) < 0.14 else None), GOLD),
        E('bow_fin_d', (BX - 0.6, BY - 14, BZ - 2.2), (BX + 0.6, BY - 7, BZ + 0.8), BLK, 0, None, None, lambda f, i, j, fw, fh: GOLD if i in (0, fw - 1) or j in (0, fh - 1) else (GLOW if hsh(i, j, 18) < 0.14 else None), GOLD),
        E('bow_ring_u', (BX - 1.6, BY + 17.2, BZ + 6.6), (BX + 1.6, BY + 21.2, BZ + 10.6), GOLD, 0, (35, 0, 0), (BX, BY + 19, BZ + 8.6), None, MAG),
        E('bow_ring_d', (BX - 1.6, BY - 21.2, BZ + 6.6), (BX + 1.6, BY - 17.2, BZ + 10.6), GOLD, 0, (-35, 0, 0), (BX, BY - 19, BZ + 8.6), None, MAG),
        E('bow_star_ux', (BX - 0.5, BY + 21.0, BZ + 6.4), (BX + 0.5, BY + 25.5, BZ + 10.0), GLOW, 0, (35, 0, 0), (BX, BY + 21, BZ + 8)),
        E('bow_star_uz', (BX - 2.2, BY + 22.8, BZ + 7.0), (BX + 2.2, BY + 23.8, BZ + 8.2), GLOW),
        E('string_u', (BX - 0.35, BY, BZ + 0.0), (BX + 0.35, BY + 20, BZ + 1.0), GLOW),
        E('string_d', (BX - 0.35, BY - 20, BZ + 0.0), (BX + 0.35, BY, BZ + 1.0), GLOW),
        E('arrow_shaft', (BX - 0.55, BY - 0.2, BZ - 15), (BX + 0.55, BY + 0.9, S[1] + 0.4), (210, 170, 235), 0, None, None, lambda f, i, j, fw, fh: GLOW if (i + j) % 2 == 0 else None, GLOW),
        E('arrow_head', (BX - 1.2, BY - 0.8, BZ - 19), (BX + 1.2, BY + 1.5, BZ - 15), VIO, 0.1, None, None, None, GOLD),
        E('arrow_star_h', (BX - 0.6, BY - 2.6, BZ - 24), (BX + 0.6, BY + 3.6, BZ - 19.2), GLOW),
        E('arrow_star_v', (BX - 2.4, BY - 0.2, BZ - 24), (BX + 2.4, BY + 1.2, BZ - 19.2), GLOW),
        E('arrow_star_core', (BX - 1.0, BY - 0.8, BZ - 22.4), (BX + 1.0, BY + 1.6, BZ - 20.4), GLOW),
        E('arrow_fletch_a', (BX - 0.3, BY - 1.8, S[1] - 3.6), (BX + 0.3, BY + 2.6, S[1] + 0.2), MAG),
        E('arrow_fletch_b', (BX - 2.0, BY + 0.1, S[1] - 3.6), (BX + 2.0, BY + 0.7, S[1] + 0.2), VIO),
        # ---- aura: ring of floating shards behind the figure + glowing star specks
    ]
    for k, (a, r) in enumerate(shards):
        cx, cy, cz = 0, 26 + r * math.sin(a) * 1.2, 12.0 + (k % 3) * 1.2
        px = r * math.cos(a)
        ang = math.degrees(a) + 90
        x.append(E('shard_%d' % k, (px - 0.5, cy - 2.4, cz - 0.4), (px + 0.5, cy + 2.4, cz + 0.4), [VIO, MAG, GOLD][k % 3], 0, (0, 0, -ang), (px, cy, cz), lambda f, i, j, fw, fh: GLOW if j in (0, fh - 1) else None, GLOW))
    for k, (px, py, pz, sz) in enumerate([(-14, 40, -3, 1.4), (13, 44, 2, 1.2), (-17, 18, 3, 1.2), (16, 12, -2, 1.4), (-9, 49, -6, 1), (9, 36, -12, 1), (-12, 8, -9, 1.2), (14, 28, 8, 1), (-6, 3, 12, 1),
                                           (8, 48, 6, 1.2), (-18, 30, -8, 1.2), (19, 22, -9, 1), (0, 52, -4, 1.2), (-4, 44, 9, 1), (4, 6, 10, 1)]):
        x.append(E('spark_%d' % k, (px, py, pz), (px + sz, py + sz, pz + sz), [GLOW, PALE, GOLD, MAG][k % 4], 0, (45, 45, 0), (px + sz / 2, py + sz / 2, pz + sz / 2)))
    m, im = build256('void_fletcher', skin, x)
    # ---- pose: lift head/torso/arms (legs read long), side-stepping stride, bow arm pointing forward, draw arm replaced by the bent-arm cubes above
    keep = []
    for e in m['elements']:
        n = e['name']
        if n in ('right_arm', 'right_sleeve'): continue                         # replaced by upper_r / fore_r
        if n in ('head', 'body', 'jacket', 'left_arm', 'left_sleeve'):
            for k in ('from', 'to'): e[k][1] += U
        if n in ('left_arm', 'left_sleeve'):
            for k in ('from', 'to'): e[k][0] -= 1.0
        keep.append(e)
    m['elements'] = keep
    fwd = ('left_leg', 'left_pants', 'thigh_l', 'garter_l', 'boot_l', 'greave_l', 'knee_l', 'toe_l', 'toe_tip_l', 'wing_l1', 'wing_l2')
    back = ('right_leg', 'right_pants', 'thigh_r', 'garter_r', 'boot_r', 'greave_r', 'knee_r', 'toe_r', 'toe_tip_r', 'wing_r1', 'wing_r2')
    arm = ('left_arm', 'left_sleeve', 'sleeve_l', 'bracer_l', 'glove_l', 'hand_l')
    for e in m['elements']:
        n = e['name']
        if n in fwd: e['rotation'] = [SG * 18, 0, 0]; e['origin'] = [2, 15, 0]
        if n in back: e['rotation'] = [-SG * 15, 0, 0]; e['origin'] = [-2, 15, 0]
        if n in arm: e['rotation'] = [SG * 88, 0, 0]; e['origin'] = [5.0, 25.5, 0]
    m['outliner'] = [e['uuid'] for e in m['elements']]
    return m, im

if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha'); os.makedirs(out, exist_ok=True)
    model, sheet = fletcher()
    json.dump(model, open(os.path.join(out, 'void_fletcher.bbmodel'), 'w')); sheet.save(os.path.join(out, 'void_fletcher_sheet.png'))
    print('wrote void_fletcher', len(model['elements']), 'cubes')

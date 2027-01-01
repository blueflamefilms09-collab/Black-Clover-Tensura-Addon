"""Veil-Dancer Empress (SUR archer): jewelled silver crown with a veil, long black hair with pearls, barefoot, rose bodice and layered translucent silver-and-rose veil skirts, bow of woven light with petals, petal arrow.
Player cubes + extra cubes on one 256x256 sheet (skin top-left 64x64, hand-painted here: face, pale beaded bodice, bare midriff). Archer mid-draw pose: bow arm out, draw arm bent back, legs apart. The .bbmodel is WRITTEN BY THIS SCRIPT (rule-15 fallback), not hand-modelled in the Blockbench app.
The bow shape is also modelled in Blender (tools/blender/gacha_veil_empress_prop.py). Run: python3 tools/blockbench/gacha_new/veil_empress.py"""
import json, math, os, sys
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from cinder_sage import build256, A, combo
from gacha_characters import hsh, paint_cube

ROSE, ROSE_D, PINK, PINK_L = (196, 56, 108), (130, 30, 72), (240, 140, 182), (252, 206, 224)
SIL, SIL_D, WHITE = (212, 218, 232), (160, 168, 192), (246, 246, 252)
BLACK, BLACK_L, PEARL, GOLD = (22, 18, 30), (52, 44, 70), (252, 242, 246), (226, 184, 110)
SKINC = (240, 214, 196)
E = lambda n, f, t, c, inf=0, rot=None, org=None, pat=None, trim=None, hang=0: (n, f, t, c, pat, trim, hang, inf, rot, org)


GREEN, GOLDP, SHEEN = (92, 160, 118), (240, 196, 150), (96, 90, 140)
def sheer(c1, c2, cut=0.45, seed=0, spark=0.05, streak=None, lace=0.0):
    """pale sheer tier: c1 at the top drifting to c2 at the hem, soft pleats, white sparkle beads, optional rose streaks, ragged see-through bottom rows only"""
    def p(f, i, j, fw, fh):
        t = j / max(1, fh - 1)
        if f not in ('top', 'bottom') and t > 0.8 and hsh(i, j, seed) < cut * (t - 0.8) * 4: return 'CUT'
        if lace and f not in ('top', 'bottom') and hsh(i, j, seed + 3) < lace * (0.4 + t): return 'CUT'
        if hsh(i, j, seed + 7) < spark: return WHITE
        if streak and f in ('front', 'back') and (i * 2 + j // 4) % 7 == 0 and t > 0.25: return streak
        c = tuple(int(c1[k] * (1 - t * 0.85) + c2[k] * t * 0.85) for k in range(3))
        return tuple(int(v * 0.94) for v in c) if (i // 2) % 2 else c
    return p
def strands(seed=0, cut=0.0):
    """long wavy hair: dark strands with lighter sheen lines, pearls, ragged ends"""
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return BLACK
        if cut and j > fh * 0.72 and hsh(i, j, seed) < cut * (j / fh - 0.6) * 2.5: return 'CUT'
        if hsh(i, j, seed + 9) < 0.045: return PEARL
        if (i * 3 + j // 4 + seed) % 6 == 0: return SHEEN
        return BLACK_L if (i + j // 3) % 3 == 0 else BLACK
    return p
def beads(col, p=0.12, seed=1):
    return lambda f, i, j, fw, fh: col if f in ('front', 'back') and hsh(i, j, seed) < p else None
def hem(col, n=1):
    return lambda f, i, j, fw, fh: col if f not in ('top', 'bottom') and j >= fh - n else None
def halo(col, keep=0.22, seed=0):
    return lambda f, i, j, fw, fh: col if hsh(i, j, seed) < keep else 'CUT'

def skin_sheet():
    """hand-painted 64x64 player skin: face with eyes/brows/lips/blush, black hair on the head, pale beaded bodice + bare midriff, skin arms with armlet beads, bare legs"""
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    def head(f, i, j, fw, fh):
        if f in ('top', 'back'): return BLACK
        if f == 'bottom': return SKINC
        if f in ('left', 'right'): return BLACK if j < 3 or (j < 5 and (i < 3 if f == 'left' else i > 4)) else SKINC
        if j < 2 or (j == 2 and i in (0, 1, 6, 7)): return BLACK_L if i in (3, 4) and j == 0 else BLACK       # fringe off a centre parting
        if j == 3 and i in (1, 2, 5, 6): return (60, 40, 56)                                                    # brows
        if j == 4 and i in (1, 2, 5, 6): return (36, 28, 52) if i in (2, 5) else (80, 62, 104)                  # dark eyes
        if j == 5 and i in (0, 1, 6, 7): return (250, 176, 190)                                                 # blush
        if j == 6 and i in (3, 4): return (214, 70, 110)                                                        # lips
        return None
    paint_cube(im, 0, 0, 8, 8, 8, SKINC, head)
    def body(f, i, j, fw, fh):
        if f in ('front', 'back'): return (SIL if (i + j) % 5 == 0 else PINK_L) if j < 7 else None
        return SKINC if j > 6 else PINK_L
    paint_cube(im, 16, 16, 8, 12, 4, SKINC, body)
    arm = lambda f, i, j, fw, fh: SIL if j in (3, 4) and (i + j) % 2 == 0 else None
    paint_cube(im, 40, 16, 4, 12, 4, SKINC, arm); paint_cube(im, 32, 48, 4, 12, 4, SKINC, arm)
    paint_cube(im, 0, 16, 4, 12, 4, SKINC); paint_cube(im, 16, 48, 4, 12, 4, SKINC)
    return im

def ring(n, wt, yt, ln, phi, c1, c2, streak, seed, slit=False, back=1.0, lace=0.06):
    """one skirt tier: front / back / left / right plates 2 thick hanging from the waist ring (half-width wt, top yt), flared outward by phi degrees"""
    pl = lambda sd, c: sheer(c1, c2, 0.5, seed + sd, 0.09, streak, lace=lace)
    out = []
    org = lambda x, z: (x, yt, z)
    # sides (swing about Z)
    out += [E('%s_l' % n, (wt, yt - ln, -wt), (wt + 2, yt, wt), c1, 0, (0, 0, phi), org(wt, 0), pat=pl(1, c1), trim=PINK_L), E('%s_r' % n, (-wt - 2, yt - ln, -wt), (-wt, yt, wt), c1, 0, (0, 0, -phi * 1.15), org(-wt, 0), pat=pl(2, c1), trim=PINK_L)]
    # back (tilts backwards, longer)
    out += [E('%s_b' % n, (-wt - 1, yt - ln * back, wt), (wt + 1, yt, wt + 2), c1, 0, (-phi, 0, 0), org(0, wt), pat=pl(3, c1), trim=PINK_L)]
    # front: two halves with a slit between them so the legs show
    if slit:
        out += [E('%s_fl' % n, (1.9, yt - ln * 0.62, -wt - 2), (wt + 1, yt, -wt), c1, 0, (phi * 0.8, 0, phi * 0.6), org(1.9, -wt), pat=pl(4, c1), trim=PINK_L),
                E('%s_fr' % n, (-wt - 1, yt - ln * 0.74, -wt - 2), (-1.9, yt, -wt), c1, 0, (phi * 0.8, 0, -phi * 0.6), org(-1.9, -wt), pat=pl(5, c1), trim=PINK_L)]
    else:
        out += [E('%s_f' % n, (-wt - 1, yt - ln, -wt - 2), (wt + 1, yt, -wt), c1, 0, (phi, 0, 0), org(0, -wt), pat=pl(6, c1), trim=PINK_L)]
    return out

def unit(d):
    L = math.sqrt(sum(v * v for v in d)); return tuple(v / L for v in d)
def rot_to(d):
    """rotation [rx, 0, rz] that turns a cube hanging along -y (pivot at its top) to point along d: tilt forward/back about X, then swing about Z"""
    dx, dy, dz = unit(d)
    return [math.degrees(math.asin(max(-1, min(1, -dz)))), 0, math.degrees(math.atan2(dx, -dy))]
def along(piv, d, t): u = unit(d); return tuple(piv[i] + u[i] * t for i in range(3))
def limb(name, piv, d, t0, t1, w, col, **k):
    """w x (t1-t0) x w cube on the line from piv along d, between t0 and t1 from the pivot"""
    return E(name, (piv[0] - w / 2, piv[1] - t1, piv[2] - w / 2), (piv[0] + w / 2, piv[1] - t0, piv[2] + w / 2), col, k.pop('inf', 0), rot_to(d), piv, **k)
def chain(pts, th, col, name, w=2, pat=None, trim=None, z=0.0, cols=None):
    """a curve of short rotated cubes in the XY plane (side-on profile); pts are (x, y)"""
    out = []
    for k in range(len(pts) - 1):
        (x0, y0), (x1, y1) = pts[k], pts[k + 1]
        L = math.hypot(x1 - x0, y1 - y0) + 0.7; cx, cy = (x0 + x1) / 2, (y0 + y1) / 2; ang = math.degrees(math.atan2(-(x1 - x0), y1 - y0))
        out.append(E('%s%d' % (name, k), (cx - th / 2, cy - L / 2, z - w / 2), (cx + th / 2, cy + L / 2, z + w / 2), cols[k % len(cols)] if cols else col, 0, (0, 0, ang), (cx, cy, z), pat, trim))
    return out

def veil_empress():
    skin = skin_sheet()
    S = -1                                           # bow arm side: -x (the viewer's right, as on the card); draw arm on +x
    sh_b, sh_d = (S * 6, 22.5, 0), (-S * 6, 22.5, 0)
    d_b = (S * 0.84, 0.15, -0.52); hand_b = along(sh_b, d_b, 10.5)          # bow arm out and forward
    HX, HY, HZ = hand_b
    NOCK = (-S * 2.6, HY - 0.2, HZ)                  # drawn string hand: chin height, in front of the face
    d_d = (-S * 0.86, 0.42, 0.28); elbow = along(sh_d, d_d, 10.5)           # draw elbow flung out and up behind the string line
    d_f = tuple(NOCK[i] - elbow[i] for i in range(3)); FL = math.sqrt(sum(v * v for v in d_f))
    BXc = HX + S * 1.2                               # bow grip x
    def curve(sg):                                   # bow limb in (x, y): the tips swing back toward the archer
        return [(BXc - S * 8.2 * t ** 1.7, HY + sg * (3 + 15 * t)) for t in [i / 6 for i in range(7)]]
    up, dn = curve(1), curve(-1); tipU, tipD = up[-1], dn[-1]
    def sx(pts, k, off): x0, y0 = pts[k]; return x0, y0
    th = 2.0
    # arrow: shaft from the nock to past the bow grip; head diamond; fletching at the nock
    AX0, AX1 = NOCK[0], BXc + S * 9
    lo, hi = min(AX0, AX1), max(AX0, AX1)
    x = [
        # ---- hair: long black flowing fall with sheen, volume at the back, parted fringe
        E('hair_cap', (-4.45, 30.4, -4.5), (4.45, 32.6, 4.6), BLACK, 0, pat=lambda f, i, j, fw, fh: (SKINC if f == 'top' and i == fw // 2 or f == 'front' and i == fw // 2 and j < 2 else strands(1)(f, i, j, fw, fh))),
        E('hair_back', (-5, 12, 3.8), (5, 30.4, 6), BLACK, 0, (4, 0, 0), (0, 30, 4), pat=strands(2, 0.45)),
        E('hair_back_l', (1.5, 3, 5.4), (7.4, 28, 7.8), BLACK, 0, (6, 0, -9), (2.5, 28, 6), pat=strands(3, 0.7)),
        E('hair_back_r', (-7.4, 2, 5.4), (-1.5, 27, 7.8), BLACK, 0, (6, 0, 11), (-2.5, 27, 6), pat=strands(4, 0.7)),
        E('hair_back_m', (-2.4, 1, 7), (2.4, 18, 9), BLACK_L, 0, (9, 0, 2), (0, 18, 7), pat=strands(5, 0.8)),
        E('hair_wave_l', (4.4, 8, -1.2), (6.8, 29, 4.2), BLACK, 0, (0, 0, -7), (4.8, 29, 1), pat=strands(6, 0.55)),
        E('hair_wave_r', (-6.8, 7, -1.2), (-4.4, 28, 4.2), BLACK, 0, (0, 0, 8), (-4.8, 28, 1), pat=strands(7, 0.55)),
        E('hair_curl_l', (6.2, 2, -0.6), (9.4, 14, 3.2), BLACK, 0, (0, 0, -16), (6.4, 14, 1), pat=strands(8, 0.8)),
        E('hair_curl_r', (-9.4, 3, -0.6), (-6.2, 15, 3.2), BLACK, 0, (0, 0, 18), (-6.4, 15, 1), pat=strands(9, 0.8)),
        E('lock_l', (4.05, 19, -4.1), (4.9, 31, -1.8), BLACK, 0, pat=strands(10)), E('lock_r', (-4.9, 19, -4.1), (-4.05, 31, -1.8), BLACK, 0, pat=strands(11)),
        E('pearl_strand', (-4.6, 30.0, -4.7), (4.6, 31.0, -4.5), PEARL, 0, pat=lambda f, i, j, fw, fh: PEARL if (i % 2 == 0 and f in ('front', 'top')) else 'CUT'),
        # hair roses and pearls (all sit on the hair)
        E('hair_rose', (-6.2, 28.2, -3.6), (-3.6, 31, -1.2), PINK, 0, trim=ROSE_D), E('hair_rose_in', (-5.5, 28.9, -3.9), (-4.3, 30.3, -2.6), ROSE, 0),
        E('hair_rose_b', (-6.4, 25.4, 0), (-4.6, 27.6, 2), PINK_L, 0, trim=ROSE), E('hair_rose_c', (-6.5, 21, 1), (-4.9, 22.8, 2.6), PINK, 0, trim=ROSE),
        E('hair_leaf', (-7.3, 27.4, -2.8), (-6, 28.6, -1.6), GREEN, 0, (0, 0, 32), (-6.5, 28, -2.2)), E('hair_leaf2', (-7, 23.6, 0.4), (-5.8, 24.8, 1.6), GREEN, 0, (0, 0, 28), (-6.2, 24.2, 1)),
        E('hair_pearl_a', (5.2, 26, -1.2), (6.4, 27.2, 0), PEARL, 0), E('hair_pearl_b', (5.8, 20, 0), (7, 21.2, 1.2), PEARL, 0), E('hair_pearl_c', (-7, 13, 0.4), (-5.8, 14.2, 1.6), PEARL, 0),
        # ---- crown: thin low silver tiara, fine spikes, pink rose at the side
        E('crown_band', (-4.5, 32.4, -4.55), (4.5, 33.3, 4.5), SIL, 0, trim=SIL_D, pat=lambda f, i, j, fw, fh: PEARL if f == 'front' and i % 3 == 1 else None),
        E('crown_spike_c', (-0.5, 33.3, -4.6), (0.5, 36.4, -3.8), SIL, 0, trim=PINK_L),
        E('crown_spike_l1', (-2.2, 33.3, -4.55), (-1.4, 35.4, -3.9), SIL, 0, (0, 0, 8), (-1.8, 33.3, -4.3), trim=PINK_L), E('crown_spike_r1', (1.4, 33.3, -4.55), (2.2, 35.4, -3.9), SIL, 0, (0, 0, -8), (1.8, 33.3, -4.3), trim=PINK_L),
        E('crown_spike_l2', (-3.7, 33.3, -4.5), (-3, 34.8, -3.9), SIL, 0, (0, 0, 16), (-3.3, 33.3, -4.2), trim=PINK_L), E('crown_spike_r2', (3, 33.3, -4.5), (3.7, 34.8, -3.9), SIL, 0, (0, 0, -16), (3.3, 33.3, -4.2), trim=PINK_L),
        E('crown_gem', (-0.6, 32.5, -4.9), (0.6, 33.8, -4.5), ROSE, 0, trim=PINK_L),
        E('crown_rose', (-5.9, 31.8, -3.4), (-4.1, 33.6, -1.6), ROSE, 0, trim=PINK_L), E('crown_rose_in', (-5.5, 32.3, -3.7), (-4.5, 33.3, -2.7), PINK_L, 0),
        # ---- head veil: from the crown down the back and over both arms, pale pink-white
        E('veil_back', (-3, 12, 6.1), (3, 33.2, 7.1), WHITE, 0, (3, 0, 0), (0, 33, 5), pat=sheer(WHITE, PINK_L, 0.5, 5, 0.04, lace=0.4), trim=PINK_L),
        E('veil_back_l', (4.8, 12, 4.4), (10.2, 33, 5.4), WHITE, 0, (2, 0, -10), (4.8, 33, 4.4), pat=sheer(WHITE, PINK_L, 0.55, 6, 0.04, lace=0.3), trim=PINK_L),
        E('veil_back_r', (-10.2, 12, 4.4), (-4.8, 33, 5.4), WHITE, 0, (2, 0, 10), (-4.8, 33, 4.4), pat=sheer(WHITE, PINK_L, 0.55, 7, 0.04, lace=0.3), trim=PINK_L),
        E('veil_over_l', (4.6, 19, 0.6), (6.6, 33, 5), WHITE, 0, (0, 0, -6), (4.8, 33, 2), pat=sheer(WHITE, PINK_L, 0.5, 8, 0.05, lace=0.35), trim=PINK_L), E('veil_over_r', (-6.6, 19, 0.6), (-4.6, 33, 5), WHITE, 0, (0, 0, 6), (-4.8, 33, 2), pat=sheer(WHITE, PINK_L, 0.5, 9, 0.05, lace=0.35), trim=PINK_L),
        # drapes hang from the outstretched arms
        E('drape_b', (S * 10.4 - 5, 11, -3.2), (S * 10.4 + 5, 22, -2.2), WHITE, 0, (0, S * 32, 0), (S * 10.4, 22, -2.7), pat=sheer(WHITE, PINK_L, 0.6, 10, 0.06, lace=0.3), trim=PINK_L),
        E('drape_d', (-S * 10.4 - 4.5, 11, 0.4), (-S * 10.4 + 4.5, 22, 1.4), WHITE, 0, (0, -S * -17, 0), (-S * 10.4, 22, 0.9), pat=sheer(WHITE, PINK_L, 0.6, 11, 0.06, lace=0.3), trim=PINK_L),
        # ---- bodice: pale pink + silver, bare midriff, bust roses, collar, waist chain, hip roses
        E('collar', (-3.3, 23.3, -2.7), (3.3, 24.5, 2.7), SIL, 0, trim=SIL_D, pat=beads(PINK, 0.2, 3)),
        E('bodice', (-4.3, 17.6, -2.35), (4.3, 23.3, 2.35), PINK_L, 0, pat=combo(beads(SIL, 0.18, 4), hem(SIL, 1)), trim=SIL),
        E('bust_l', (0.1, 19.6, -3.1), (4.1, 23.4, -2.35), PINK_L, 0, trim=SIL, pat=beads(PEARL, 0.2, 12)), E('bust_r', (-4.1, 19.6, -3.1), (-0.1, 23.4, -2.35), PINK_L, 0, trim=SIL, pat=beads(PEARL, 0.2, 13)),
        E('bust_gem', (-0.7, 19.9, -3.35), (0.7, 21.4, -2.9), ROSE, 0, trim=PINK_L),
        E('bust_rose_a', (-3.8, 21.6, -3.6), (-1.6, 23.6, -2.8), PINK, 0, trim=ROSE), E('bust_rose_b', (-3.3, 20.8, -3.9), (-2.3, 22, -3.4), ROSE, 0), E('bust_rose_c', (1.4, 22.6, -3.5), (3.4, 24.2, -2.8), PINK_L, 0, trim=ROSE),
        E('chain_belt', (-4.6, 14.4, -2.7), (4.6, 15.4, 2.7), SIL, 0, trim=SIL_D, pat=lambda f, i, j, fw, fh: PEARL if i % 2 == 0 else None), E('waist_gem', (-1, 13.6, -3.3), (1, 15.6, -2.7), ROSE, 0, trim=PINK_L),
        E('chain_a', (-4.3, 10.8, -3.2), (-3.5, 14.6, -2.8), SIL, 0, pat=beads(PEARL, 0.5, 60)), E('chain_b', (3.5, 10.8, -3.2), (4.3, 14.6, -2.8), SIL, 0, pat=beads(PEARL, 0.5, 61)),
        E('hip_rose', (4.6, 13.2, -2.4), (7.2, 16, 0.4), PINK, 0, trim=ROSE_D), E('hip_rose_in', (5.2, 13.8, -2.8), (6.4, 15.2, -1.6), ROSE, 0),
        E('hip_rose_b', (-7, 12.4, -2), (-4.8, 14.8, 0.4), PINK_L, 0, trim=ROSE), E('hip_leaf', (6.2, 11.6, -2.4), (7.8, 12.8, -1.2), GREEN, 0, (0, 0, -30), (6.5, 12.8, -2)),
        E('sash', (2.4, 2, -3.5), (3.8, 14.2, -2.8), ROSE, 0, (0, 0, -8), (3, 14.2, -3.2), pat=beads(PINK_L, 0.12, 9), trim=PINK_L),
        # ---- layered bell skirt (a ring of thin plates per tier, each tier longer and wider): rose underlayer, then pale sheer tiers with rose streaks; front slit open over the legs, longest at the back
        E('under', (-5.4, 9.4, -4.2), (5.4, 15.6, 4.2), ROSE, 0, pat=combo(beads(PINK, 0.1, 14), hem(PINK_L, 1)), trim=PINK),
        *ring('a', 5.4, 15.6, 9.6, 9, ROSE, PINK, PINK_L, 20),
        *ring('b', 6.6, 13.6, 11.6, 17, PINK, PINK_L, ROSE, 40, slit=True, lace=0.14),
        *ring('c', 7.8, 11.6, 11.8, 25, WHITE, PINK_L, ROSE, 60, slit=True, back=1.2, lace=0.3),
        E('sweep_r', (-8.4, 4, -1), (-6.4, 17, 4), WHITE, 0, (0, 0, -52), (-6.4, 17, 1.5), pat=sheer(WHITE, PINK, 0.65, 80, 0.08, ROSE, lace=0.1), trim=PINK_L),
        E('sweep_r2', (-8.4, 2, 0), (-6.4, 13, 5), PINK_L, 0, (6, 0, -68), (-6.4, 13, 2), pat=sheer(PINK_L, PINK, 0.7, 81, 0.08, ROSE, lace=0.1), trim=PINK_L),
        E('sweep_l', (6.4, 5, -1), (8.4, 16, 4), WHITE, 0, (0, 0, 44), (6.4, 16, 1.5), pat=sheer(WHITE, PINK, 0.65, 82, 0.08, ROSE, lace=0.1), trim=PINK_L),
        E('skirt_gem_l', (5.2, 8.6, -5.2), (6.4, 9.8, -4.6), PINK_L, 0, (0, 0, 12), (5.8, 9.2, -4.9)), E('skirt_gem_r', (-6.4, 9.2, -5.2), (-5.2, 10.4, -4.6), PINK_L, 0, (0, 0, -12), (-5.8, 9.8, -4.9)),
        E('skirt_rose_l', (6.4, 5.4, -5.6), (8.4, 7.4, -4.4), ROSE, 0, trim=PINK_L), E('skirt_rose_r', (-8.4, 8.4, -5.8), (-6.4, 10.4, -4.6), PINK, 0, trim=ROSE),
    ]
    # ---- posed arms: the draw forearm, jewellery rings that ride on the arms, the hand on the string
    x += [limb('forearm_d', elbow, d_f, 0, FL - 1.2, 3, SKINC, pat=lambda f, i, j, fw, fh: SIL if j in (fh - 3, fh - 2) and (i + j) % 2 == 0 else None),
          limb('armlet_b', sh_b, d_b, 3.2, 4.6, 4.8, SIL, trim=SIL_D, pat=beads(ROSE, 0.2, 70)), limb('armlet_d', sh_d, d_d, 3.2, 4.6, 4.8, SIL, trim=SIL_D, pat=beads(ROSE, 0.2, 71)),
          limb('bangle_b', sh_b, d_b, 8.4, 10.2, 4.6, SIL, trim=SIL_D, pat=beads(ROSE, 0.2, 72)), limb('bangle_b2', sh_b, d_b, 7.2, 8.0, 4.4, GOLDP),
          limb('bangle_d', elbow, d_f, FL - 3.4, FL - 1.4, 3.8, SIL, trim=SIL_D, pat=beads(ROSE, 0.2, 73)), limb('bangle_d2', sh_d, d_d, 8.4, 9.4, 4.4, SIL, trim=SIL_D, pat=beads(PEARL, 0.2, 74)),
          E('hand_d', (NOCK[0] - 1.6, NOCK[1] - 1.6, NOCK[2] - 1.6), (NOCK[0] + 1.6, NOCK[1] + 1.6, NOCK[2] + 1.6), SKINC, 0.05),
          E('hand_b', (HX - 1.7, HY - 1.7, HZ - 1.7), (HX + 1.7, HY + 1.7, HZ + 1.7), SKINC, 0.05)]
    # ---- legs apart (planted front leg on the bow side, back leg lifted), bare feet, silver anklets
    hips = {'r': (-2, 12, 0), 'l': (2, 12, 0)}
    leg_d = {'r': (-0.22, -0.96, -0.10), 'l': (0.20, -0.86, 0.44)}
    for k, sgn in (('r', -1), ('l', 1)):
        P, D = hips[k], leg_d[k]
        x += [limb('foot_' + k, P, D, 10.4, 12.2, 4.4, SKINC, inf=0.05, pat=lambda f, i, j, fw, fh: PINK if f == 'front' and j == 0 else None),
              limb('anklet_' + k, P, D, 8.2, 9.6, 4.6, SIL, trim=SIL_D, pat=beads(ROSE, 0.22, 80 + sgn)),
              limb('anklet_charm_' + k, P, D, 9.6, 11.0, 1.2, PEARL)]
    # ---- bow of woven light: gold-pink limbs with a glow, rose blossoms and leaves, string from the tips to the nock, tassel
    gp = [PINK, GOLDP, PINK, GOLDP, PINK, GOLDP]
    x += chain(up, 1.8, PINK, 'bow_u', 2.4, beads(WHITE, 0.2, 40), PINK_L, HZ, gp) + chain(dn, 1.8, PINK, 'bow_d', 2.4, beads(WHITE, 0.2, 41), PINK_L, HZ, gp)
    x += chain(up, 3.6, PINK_L, 'glow_u', 3.4, halo(PINK_L, 0.28, 3), None, HZ) + chain(dn, 3.6, PINK_L, 'glow_d', 3.4, halo(PINK_L, 0.28, 4), None, HZ)
    x += chain([tipU, (NOCK[0], NOCK[1] + 0.4)], 0.9, PEARL, 'string_u', 0.9, None, None, HZ) + chain([tipD, (NOCK[0], NOCK[1] - 0.4)], 0.9, PEARL, 'string_d', 0.9, None, None, HZ)
    grip_c = (BXc, HY)
    x += [E('bow_grip', (BXc - 1.3, HY - 4, HZ - 1.5), (BXc + 1.3, HY + 4, HZ + 1.5), ROSE_D, 0.05, trim=GOLD, pat=beads(GOLDP, 0.2, 42)),
          E('bow_rose_u', (up[3][0] - 1.6, up[3][1] - 1.6, HZ - 1.6), (up[3][0] + 1.6, up[3][1] + 1.6, HZ + 1.6), ROSE, 0, trim=PINK_L), E('bow_rose_u_in', (up[3][0] - 0.7, up[3][1] - 0.7, HZ - 2.2), (up[3][0] + 0.7, up[3][1] + 0.7, HZ - 1.4), PINK_L, 0),
          E('bow_rose_d', (dn[2][0] - 1.6, dn[2][1] - 1.6, HZ - 1.6), (dn[2][0] + 1.6, dn[2][1] + 1.6, HZ + 1.6), ROSE, 0, trim=PINK_L),
          E('bow_leaf_1', (up[2][0] + S * 1.4 - 0.6, up[2][1] - 1.2, HZ - 0.4), (up[2][0] + S * 1.4 + 0.6, up[2][1] + 1.4, HZ + 0.4), GREEN, 0, (0, 0, -S * 28), (up[2][0], up[2][1], HZ)),
          E('bow_leaf_2', (up[4][0] + S * 1.4 - 0.6, up[4][1] - 1.2, HZ - 0.4), (up[4][0] + S * 1.4 + 0.6, up[4][1] + 1.4, HZ + 0.4), GREEN, 0, (0, 0, -S * 28), (up[4][0], up[4][1], HZ)),
          E('bow_leaf_3', (dn[3][0] + S * 1.4 - 0.6, dn[3][1] - 1.4, HZ - 0.4), (dn[3][0] + S * 1.4 + 0.6, dn[3][1] + 1.2, HZ + 0.4), GREEN, 0, (0, 0, S * 28), (dn[3][0], dn[3][1], HZ)),
          E('bow_tip_u', (tipU[0] - 0.7, tipU[1] - 0.4, HZ - 1), (tipU[0] + 0.7, tipU[1] + 2.2, HZ + 1), GOLDP, 0, (0, 0, S * -14), (tipU[0], tipU[1], HZ), trim=SIL), E('bow_tip_d', (tipD[0] - 0.7, tipD[1] - 2.2, HZ - 1), (tipD[0] + 0.7, tipD[1] + 0.4, HZ + 1), GOLDP, 0, (0, 0, S * 14), (tipD[0], tipD[1], HZ), trim=SIL),
          E('tassel', (BXc - S * 1.4 - 0.5, HY - 11, HZ - 0.5), (BXc - S * 1.4 + 0.5, HY - 4, HZ + 0.5), ROSE, 0, trim=PINK), E('tassel_end', (BXc - S * 1.4 - 1, HY - 13.2, HZ - 1), (BXc - S * 1.4 + 1, HY - 11, HZ + 1), PINK, 0),
          # arrow laid on the string
          E('arrow_shaft', (lo, NOCK[1] - 0.5, HZ - 0.5), (hi, NOCK[1] + 0.5, HZ + 0.5), PINK_L), E('arrow_glow', (lo + 2, NOCK[1] - 1.4, HZ - 1.4), (hi - 1, NOCK[1] + 1.4, HZ + 1.4), PINK_L, 0, pat=halo(PINK_L, 0.3, 5)),
          E('arrow_head', (AX1 - 2.4 if S < 0 else AX1 - 0.4, NOCK[1] - 1.1, HZ - 1.1), (AX1 + 0.4 if S < 0 else AX1 + 2.4, NOCK[1] + 1.1, HZ + 1.1), PINK, 0, (45, 0, 0), (AX1, NOCK[1], HZ), trim=ROSE),
          E('arrow_fletch_a', (AX0 + (0 if S < 0 else -3), NOCK[1] - 0.2, HZ - 1.6), (AX0 + (3 if S < 0 else 0), NOCK[1] + 0.2, HZ + 1.6), PINK_L, 0, pat=sheer(PINK_L, PINK, 0.4, 50)),
          E('arrow_fletch_b', (AX0 + (0 if S < 0 else -3), NOCK[1] - 1.6, HZ - 0.2), (AX0 + (3 if S < 0 else 0), NOCK[1] + 1.6, HZ + 0.2), PINK, 0, pat=sheer(PINK_L, PINK, 0.4, 51))]
    # ---- petal stream blown off the arrow and the skirt (deliberate, in a curve)
    for k in range(11):
        t = k / 10.0
        px = -S * (4 + 18 * t) + 2 * math.sin(k * 2.1); py = 30 - 22 * t + 2.2 * math.cos(k * 1.7); pz = 9 + 6 * math.sin(k * 0.9) + 4 * t
        x.append(E('petal%d' % k, (px, py, pz), (px + 2.2, py + 0.5, pz + 1.5), PINK if k % 2 else PINK_L, 0, (0, 25 * k, 18), (px, py, pz), pat=sheer(PINK_L, PINK, 0.0, 60 + k, 0.0), trim=ROSE if k % 3 == 0 else None))
    model, im = build256('veil_empress', skin, x)
    pose = {'right_arm': (sh_b, d_b), 'right_sleeve': (sh_b, d_b), 'left_arm': (sh_d, d_d), 'left_sleeve': (sh_d, d_d),
            'right_leg': (hips['r'], leg_d['r']), 'right_pants': (hips['r'], leg_d['r']), 'left_leg': (hips['l'], leg_d['l']), 'left_pants': (hips['l'], leg_d['l'])}
    for el in model['elements']:
        if el['name'] in pose: el['origin'], el['rotation'] = list(pose[el['name']][0]), rot_to(pose[el['name']][1])
    return model, im

if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha'); os.makedirs(out, exist_ok=True)
    model, sheet = veil_empress()
    json.dump(model, open(os.path.join(out, 'veil_empress.bbmodel'), 'w')); sheet.save(os.path.join(out, 'veil_empress_sheet.png'))
    print('wrote veil_empress', len(model['elements']), 'cubes')

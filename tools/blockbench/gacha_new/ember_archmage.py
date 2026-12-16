"""Archmage of Embers (UR mage): sorceress, crimson-and-black robe with high collar and gold trim, crown of floating flame, flame-red hair flowing upward, golden eyes, tan skin, flame phoenix overhead.
Same format as tools/blockbench/gacha_characters.py tidecaller10 (player cubes + extra cubes on one 256x256 sheet, skin top-left 64x64). Written as .bbmodel by this script (rule-15 fallback).
Run: python3 tools/blockbench/gacha_new/ember_archmage.py"""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import cinder_sage as C          # reuses its loader of gacha_art (no side effects) and its pattern helpers
from gacha_characters import hsh
A = C.A; hem, trimstrip, combo = C.hem, C.trimstrip, C.combo
CRIM, CRIM_D, BLACK, GOLD, ORANGE, YEL, FLAME = (176, 28, 36), (110, 16, 28), (28, 20, 26), (232, 184, 76), (250, 120, 30), (255, 214, 90), (236, 66, 28)

def flame(seed, tip_cut=0.6, cols=((200, 40, 28), (244, 110, 30), (255, 214, 90))):
    """feather/flame gradient: red at the tip (row 0, ragged), orange, yellow at the base."""
    def p(f, i, j, fw, fh):
        t = j / max(1, fh - 1)
        if f in ('top', 'bottom'): return cols[0] if f == 'top' else cols[2]
        if t < 0.3 and hsh(i, j, seed) < tip_cut * (1 - t / 0.3): return 'CUT'
        return cols[0] if t < 0.3 else cols[1] if t < 0.65 else cols[2]
    return p
def gold_edge(f, i, j, fw, fh):
    if f in ('top', 'bottom'): return None
    return GOLD if (i == 0 or i == fw - 1 or j == fh - 1) else None
def stripe(col, x):
    return lambda f, i, j, fw, fh: col if f in ('front', 'back') and abs(i - fw * x) < 0.7 else None

import math
def lerp(a, b, t): return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))
RAMP = [(255, 236, 150), (255, 190, 60), (250, 110, 30), (214, 50, 28), (150, 24, 28)]
def ramp(t):
    t = max(0.0, min(0.999, t)) * (len(RAMP) - 1); i = int(t)
    return lerp(RAMP[i], RAMP[i + 1], t - i)
TAN, TAN_D, TAN_L = (178, 118, 72), (146, 94, 58), (200, 138, 88)

def paint_limb(im, x0, y0, w, h, d, col=TAN):
    """re-colour a player-model box region with shaded bronze skin (faces: right,front,left,back around, top/bottom above)."""
    for x in range(x0, x0 + 2 * (w + d)):
        for y in range(y0, y0 + d + h):
            if y < y0 + d and not (d <= x - x0 < d + 2 * w): continue
            k = 1.0 + 0.12 * ((x - x0) % w < 1) - 0.14 * ((x - x0) % w == w - 1) - 0.05 * ((y - y0 - d) / max(1, h))
            im.putpixel((x, y), tuple(int(c * k) for c in col) + (255,))
def clear(im, x0, y0, w, h):
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h): im.putpixel((x, y), (0, 0, 0, 0))

def ember_archmage():
    pal = (CRIM, CRIM_D, GOLD, (255, 96, 30), (255, 200, 40))
    A.SKIN, A.SKIN_D = TAN, TAN_D
    skin = A.skin('ur', 1, out='ember_tmp', pal=pal, hood=False, acc=(255, 160, 50))
    # head: no pink - deep bronze lips, no blush
    for x in range(8, 16):
        for y in range(8, 16):
            r, g, b, al = skin.getpixel((x, y))
            if al and r > 185 and b > 95 and g < 190 and r - g > 40 and b > g * 0.75: skin.putpixel((x, y), (150, 70, 52, 255) if g < 125 else TAN_L + (255,))
    for (x0, y0, w, h, d, nm) in ((40, 16, 4, 12, 4, 'arm'), (32, 48, 4, 12, 4, 'arm'), (0, 16, 4, 12, 4, 'leg'), (16, 48, 4, 12, 4, 'leg')): paint_limb(skin, x0, y0, w, h, d)
    for (x0, y0) in ((40, 32), (48, 48), (0, 32), (0, 48), (16, 32)): clear(skin, x0, y0, 16 if x0 != 16 else 24, 16)
    paint_limb(skin, 16, 16, 8, 12, 4, (118, 22, 30))
    E = lambda n, f, t, c, inf=0, rot=None, org=None, pat=None, trim=None, hang=0: (n, f, t, c, pat, trim, hang, inf, rot, org)
    ex = []
    def chain(n, p0, th0, dth, segs, w0, w1, z, d=1, t0=0.0, t1=1.0, cut=0.55, seed=1, rx=0, mx=1):
        """curved flame feather: a chain of flat cubes, each turned a bit further (th: degrees from up toward +x)."""
        x, y = p0; x *= mx; th = th0 * mx; N = len(segs); dth *= mx
        for i, L in enumerate(segs):
            t = t0 + (t1 - t0) * i / max(1, N - 1); w = max(1, int(round(w0 + (w1 - w0) * i / max(1, N - 1)))); L = int(round(L))
            cols = (ramp(t + 0.32), ramp(t + 0.12), ramp(t - 0.1))
            ex.append(E('%s_%d' % (n, i), (x - w / 2, y, z - d / 2), (x + w / 2, y + L, z + d / 2), ramp(t), 0, (rx, 0, -th), (x, y, z), pat=flame((sum(map(ord, n)) * 7 + i * 13) & 255, cut, cols)))
            x += 0.92 * L * math.sin(math.radians(th)); y += 0.92 * L * math.cos(math.radians(th)); th += dth
        return x, y
    # ---------------- hair: long wavy red mass flowing past the shoulders + front locks + flame strands
    ex.append(E('hair_top', (-4.7, 30, -4.7), (4.7, 34, 4.7), (226, 60, 28), 0, pat=flame(7, 0.25, ((215, 50, 28), (240, 90, 30), (255, 140, 50)))))
    for k, (hx, sway, w) in enumerate(((-4, 6, 4), (-2, -5, 4), (0, 6, 4), (2, -6, 4), (4, 5, 4), (-5.5, 10, 3), (5.5, -10, 3))):
        chain('hair_b%d' % k, (hx, 31), 180 - sway, sway * 0.9, [8, 8, 7, 6], w, 3, 4.2 + (k % 2) * 0.6, 2, 0.55, 0.95, 0.35, 10 + k)
    for sx in (1, -1):
        chain('hair_f%s' % ('l' if sx > 0 else 'r'), (6.0 * sx, 29), 180 - 4 * sx, 4 * sx, [6, 6, 6], 2, 2, -3.4, 2, 0.5, 0.95, 0.4, 20 + sx)
    # ---------------- flame halo behind the head (radial spikes) + gold ring
    HC = (0, 30.5, 4.6)
    for k, a in enumerate(range(-120, 121, 15)):
        R = 8.0; L = 11 if k % 2 == 0 else 7
        px, py = HC[0] + R * math.sin(math.radians(a)), HC[1] + R * math.cos(math.radians(a))
        ex.append(E('halo%d' % k, (px - 1.5, py, HC[2] - 0.5), (px + 1.5, py + L, HC[2] + 0.5), (250, 120, 30), 0, (0, 0, -a), (px, py, HC[2]), pat=flame(300 + k, 0.7, ((230, 56, 26), (255, 130, 36), (255, 205, 80)))))
    for k, a in enumerate(range(-130, 131, 20)):
        px, py = HC[0] + 7.4 * math.sin(math.radians(a)), HC[1] + 7.4 * math.cos(math.radians(a))
        ex.append(E('halo_ring%d' % k, (px - 1.2, py - 0.8, HC[2] - 0.7), (px + 1.2, py + 0.8, HC[2] + 0.7), GOLD, 0, (0, 0, -a), (px, py, HC[2])))
    # crown on the head: gold band + tall flame petals
    ex.append(E('crown_band', (-4.8, 33.6, -4.8), (4.8, 35, 4.8), GOLD, 0, pat=lambda f, i, j, fw, fh: None if f in ('top', 'bottom') else (None if (i + j) % 2 else (255, 230, 150))))
    for k in range(10):
        a = k * 36; x, z = 4.2 * math.sin(math.radians(a)), 4.2 * math.cos(math.radians(a))
        L = 6 + (k % 2) * 4
        ex.append(E('crown%d' % k, (x - 0.8, 35, z - 0.8), (x + 0.8, 35 + L, z + 0.8), (250, 120, 30), 0, (0, 0, 0), (x, 35, z), pat=flame(30 + k, 0.7, ((255, 70, 28), (255, 140, 40), (255, 205, 75)))))
    # ---------------- bare shoulders, black-gold bodice, spiked pauldrons, high collar
    ex += [E('shoulders', (-5.6, 21.2, -2.3), (5.6, 24, 2.3), TAN),
           E('collar_b', (-4.6, 24, 2), (4.6, 33, 3.4), BLACK, 0, (-10, 0, 0), (0, 24, 2.5), pat=gold_edge),
           E('bust', (-4, 16.6, -2.6), (4, 21.8, 2.4), BLACK, 0, pat=combo(stripe(GOLD, 0.5), gold_edge)),
           E('bust_v', (-1.5, 18, -2.9), (1.5, 21.8, -2.5), TAN_L),
           E('corset', (-3.4, 12.5, -2.2), (3.4, 17, 2.1), CRIM, 0, pat=combo(stripe(GOLD, 0.5), gold_edge)),
           E('sash', (-3.8, 11.6, -2.7), (3.8, 13.4, 2.6), GOLD, 0, trim=(160, 110, 40))]
    for s, sx in (('l', 1), ('r', -1)):
        ex.append(E('pauld_' + s, (4 * sx if sx > 0 else -10.4, 23, -3.2), (10.4 if sx > 0 else -4, 26.4, 3.2), BLACK, 0, (0, 0, 16 * sx), (6 * sx, 23.4, 0), pat=gold_edge))
        for k, (bx, th, L) in enumerate(((6.4, 18, 6), (8.4, 38, 7), (10.2, 60, 6))):
            px = bx * sx
            ex.append(E('spike_%s%d' % (s, k), (px - 1.2, 26 + k * 0.2, -1), (px + 1.2, 26 + k * 0.2 + L, 1), BLACK, 0, (0, 0, -th * sx), (px, 26 + k * 0.2, 0), pat=gold_edge))
    # ---------------- raised arms: rotate the player arm boxes and hang wide bell sleeves on them
    ANG = {'l': 120, 'r': -148}
    for s, sx in (('l', 1), ('r', -1)):
        pv = (6 * sx, 22, 0); r = (0, 0, ANG[s])
        a, b = (6 * sx - 3.4, 6 * sx + 3.4) if sx > 0 else (6 * sx - 3.4, 6 * sx + 3.4)
        ex += [E('armlet_' + s, (6 * sx - 2.4, 18, -2.4), (6 * sx + 2.4, 19.6, 2.4), GOLD, 0, r, pv),
               E('bellA_' + s, (6 * sx - 4.4, 12, -4.2), (6 * sx + 4.4, 17.4, 4.2), CRIM, 0, r, pv, pat=combo(stripe(BLACK, 0.5), gold_edge), trim=None),
               E('bellB_' + s, (6 * sx - 7.4, 6.4, -7), (6 * sx + 7.4, 12.4, 7), CRIM, 0, r, pv, pat=combo(lambda f, i, j, fw, fh: BLACK if f == 'bottom' else None, hem(3, 0.5, 40 + sx), stripe(GOLD, 0.5)), trim=GOLD),
               E('hand_' + s, (6 * sx - 1.5, 3, -1.5), (6 * sx + 1.5, 7, 1.5), TAN, 0, r, pv),
               E('fingers_' + s, (6 * sx - 1.5, 1, -0.5), (6 * sx + 1.5, 3.2, 0.5), TAN_L, 0, r, pv)]
    # ---------------- skirt: back train, wide side sweeps, one front panel, black/gold loin, burning hems, open slit on her right
    ex += [E('train', (-6.2, 0, 2.2), (6.2, 22, 3.6), CRIM, 0, (-7, 0, 0), (0, 22, 3), pat=combo(hem(4, 0.5, 21), stripe(BLACK, 0.5)), trim=GOLD),
           E('train2', (-9, 0, 3.4), (9, 15, 4.6), CRIM_D, 0, (-17, 0, 0), (0, 15, 3.6), pat=combo(hem(4, 0.6, 22), stripe(GOLD, 0.5)), trim=GOLD),
           E('hip', (-4.8, 8.6, -3), (4.8, 12.6, 3), CRIM, 0, pat=combo(gold_edge))]
    for s, sx, k in (('l', 1, 0), ('r', -1, 1)):
        ex += [E('side_a' + s, (4 * sx if sx > 0 else -6.4, 0, -3.8), (6.4 if sx > 0 else -4, 13, 3.8), CRIM, 0, (0, 0, 20 * sx), (4.4 * sx, 13, 0), pat=combo(hem(4, 0.5, 23 + k), stripe(GOLD, 0.3 + 0.4 * k)), trim=GOLD),
               E('side_b' + s, (4 * sx if sx > 0 else -6.6, 0, -4.4), (6.6 if sx > 0 else -4, 11, 4.4), CRIM_D, 0, (0, 0, 36 * sx), (4.4 * sx, 12, 0), pat=combo(hem(4, 0.6, 27 + k)), trim=GOLD)]
    ex += [E('front_l', (0.4, 0, -3.8), (5.6, 13, -1.8), CRIM, 0, (0, 0, 9), (2, 13, 0), pat=combo(hem(4, 0.5, 31), stripe(GOLD, 0.15)), trim=GOLD),
           E('front_l2', (2, 0, -4.4), (7, 10, -2.4), CRIM_D, 0, (0, 0, 22), (3, 12, 0), pat=hem(4, 0.6, 32), trim=GOLD),
           E('loin', (-2.2, 3, -3.4), (2.2, 13, -2.8), BLACK, 0, (6, 0, 0), (0, 13, -3), pat=combo(stripe(GOLD, 0.5), gold_edge)),
           E('chain_a', (-4.4, 8, -3.5), (4.4, 9, -3.1), GOLD, 0, pat=lambda f, i, j, fw, fh: None if i % 2 else 'CUT'),
           E('chain_b', (-3.4, 5, -3.9), (3.4, 6, -3.5), GOLD, 0, pat=lambda f, i, j, fw, fh: None if i % 2 else 'CUT')]
    # gold chain lattice on the bare right leg, anklets, sandals, earrings
    for k in range(4):
        for sgn in (1, -1):
            ex.append(E('lat%d_%d' % (k, sgn), (-2.8, 2.4 + k * 2.4, -2.7), (-1.8, 7 + k * 2.4, -1.7), GOLD, 0, (0, 0, 38 * sgn), (-2.3, 4.7 + k * 2.4, -2.2)))
    ex += [E('anklet_r', (-4, 1.6, -2), (0, 3.2, 2), GOLD, 0.45), E('anklet_l', (0, 1.6, -2), (4, 3.2, 2), GOLD, 0.45),
           E('sandal_r', (-4, 0, -2), (0, 1.2, 3), GOLD, 0.2), E('sandal_l', (0, 0, -2), (4, 1.2, 3), GOLD, 0.2),
           E('thigh_r', (-4, 8.5, -2), (0, 9.7, 2), GOLD, 0.5), E('earring_l', (4.1, 25.4, -0.5), (4.9, 27.6, 0.5), GOLD), E('earring_r', (-4.9, 25.4, -0.5), (-4.1, 27.6, 0.5), GOLD)]
    # ---------------- the swooping firebird: head toward the viewer's right, body sweeping across, big curved wings and a tail arcing over her left shoulder
    ZP = 8; M = -1
    def EM(n, f, t, c, inf=0, rot=None, org=None, **kw):
        f2 = (-t[0], f[1], f[2]); t2 = (-f[0], t[1], t[2])
        return E(n, f2, t2, c, inf, None if rot is None else (rot[0], rot[1], -rot[2]), None if org is None else (-org[0], org[1], org[2]), **kw)
    chain('ph_body', (3, 40), 62, 6, [6, 6, 5, 4], 6, 5, ZP, 4, 0.05, 0.2, 0.0, 400, mx=M)
    ex += [EM('ph_head', (20, 49.5, ZP - 2), (24.5, 54, ZP + 2), (255, 220, 110), 0.1), EM('ph_cheek', (20.5, 49.5, ZP - 2.4), (24, 52, ZP - 1.9), (255, 240, 170)),
           EM('ph_eye', (22.6, 52.2, ZP - 2.5), (23.8, 53.4, ZP - 2), (20, 10, 10)), EM('ph_beak_u', (24.5, 51.2, ZP - 1), (28, 53, ZP + 1), GOLD, 0, (0, 0, -8), (24.5, 51.2, ZP)),
           EM('ph_beak_l', (24.5, 49.8, ZP - 0.8), (27, 51.2, ZP + 0.8), (214, 150, 50), 0, (0, 0, 12), (24.5, 50.4, ZP))]
    chain('ph_crest', (21, 54), -35, -14, [5, 5, 4], 2, 1, ZP, 1, 0.35, 0.9, 0.3, 410, mx=M)
    for k in range(5):                                    # big near wing sweeps up and back over her head
        chain('ph_wa%d' % k, (15, 47 + k * 0.6), 30 - k * 17, -8 - k * 0.6, [7, 7, 6, 5], 3, 2, ZP - 2.5 - k * 0.2, 1, 0.1 + k * 0.05, 1.0, 0.6, 420 + k, mx=M)
    for k in range(4):                                    # far wing swoops out and down, behind
        chain('ph_wb%d' % k, (16, 47), 66 + k * 14, 7 + k * 0.5, [7, 6, 6, 5], 3, 2, ZP + 2.5 + k * 0.2, 1, 0.15 + k * 0.05, 1.0, 0.6, 440 + k, mx=M)
    for k in range(5):                                    # tail streamers arc over the opposite shoulder
        chain('ph_t%d' % k, (4, 41), -78 - k * 5, -6, [6, 6, 5, 5], 2, 1, ZP + k * 0.5 - 1, 1, 0.2 + k * 0.05, 1.0, 0.6, 460 + k, mx=M)
    chain('ph_chest', (14, 44), 70, 4, [4, 4], 4, 3, ZP - 3, 2, 0.0, 0.15, 0.0, 470, mx=M)
    # flame trails tying the bird to both raised hands
    for k, (hx, hy, th0, dth, mx_) in enumerate(((-16.6, 39.5, 8, 5, 1), (23.7, 32, -10, -4, 1), (-15.8, 38.5, -6, 8, 1))):
        chain('trail%d' % k, (hx, hy), th0, dth, [5, 5, 5, 4, 4], 2, 1, -1 if k < 2 else 1.5, 1, 0.1, 0.9, 0.5, 500 + k)
    # ---------------- flame wisps streaming off cuffs and hems; embers and lava on the ground
    for k, (x, y, z, th, dth) in enumerate(((-10, 9, -6, -8, -7), (10, 9, -6, 10, 7), (-12, 3, -5, -14, -8), (12, 3, -5, 14, 8), (-14, 15, -5, -20, -9), (14, 15, -5, 20, 9), (0, 5, 8, 6, 6))):
        chain('wisp%d' % k, (x, y), th, dth, [5, 5, 5, 4], 2, 1, z, 1, 0.2, 0.9, 0.5, 600 + k)
    rg = __import__('random').Random(5)
    for k in range(22):
        a = k * 2.399; r = 11 + (k % 5) * 3
        ex.append(E('lava%d' % k, (r * math.cos(a) - 1.5, 0, r * math.sin(a) - 1), (r * math.cos(a) + 1.5, 0.8, r * math.sin(a) + 1), ramp(0.1 + 0.5 * rg.random()), 0, (0, 0, 0)))
    for k in range(20):
        ex.append(E('ember%d' % k, (rg.uniform(-26, 26), rg.uniform(4, 58), rg.uniform(-8, 12)), (0, 0, 0), ramp(rg.random() * 0.4)))
        f = ex[-1][1]; ex[-1] = ex[-1][:2] + ((f[0] + 1, f[1] + 1, f[2] + 1),) + ex[-1][3:]
    model, sheet = C.build256('ember_archmage', skin, ex)
    # shrink the torso boxes for a waist (they sit under the bodice/corset cubes) and swing the player arms up
    for e in model['elements']:
        n = e['name']
        if n in ('body', 'jacket'):
            inf = 0.25 if n == 'jacket' else 0
            e['from'] = [-3.2, 12, -1.8]; e['to'] = [3.2, 24, 1.8]
        if n in ('left_arm', 'left_sleeve'): e['origin'] = [6, 22, 0]; e['rotation'] = [0, 0, ANG['l']]
        if n in ('right_arm', 'right_sleeve'): e['origin'] = [-6, 22, 0]; e['rotation'] = [0, 0, ANG['r']]
    return model, sheet

if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha'); os.makedirs(out, exist_ok=True)
    model, sheet = ember_archmage()
    json.dump(model, open(os.path.join(out, 'ember_archmage.bbmodel'), 'w')); sheet.save(os.path.join(out, 'ember_archmage_sheet.png'))
    print('wrote ember_archmage', len(model['elements']), 'cubes')

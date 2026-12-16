"""Dawnbreaker Knight v3 (ART-1): human knight (player skin: dark skin, dark curls, amber eyes), full white-and-gold plate (Iron's paladin-style layered shells: winged open helm, gorget, sun cuirass, ball pauldrons, tassets, couters, gauntlets, cuisses, poleyns, greaves, sabatons), long orange-white cape, halo + small wings.
Signature pose from the card: standing heroic, SUNBRAND planted point-down in front of him with his right hand on the hilt, left arm thrown out with an open palm. B_ body, A_ armour, W_ weapon.
Run: python3 tools/blockbench/gacha_new/dawnbreaker_v3.py"""
import os, sys, math
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, '..')); sys.path.insert(0, os.path.join(HERE, '..', '..'))
from gacha_art1 import *
from gacha_art1 import _face_origin
import war_doll as WD
WHITE, WHITE_D, GOLD, GOLD_D, ORANGE, ORANGE_L, SKINC, HAIRC = (244, 242, 236), (206, 206, 214), (240, 196, 84), (176, 132, 52), (238, 120, 52), (255, 190, 110), (150, 104, 76), (36, 28, 26)
def face(im, ox, oy):
    for j in range(2, 8):
        for i in range(8): im.putpixel((ox + i, oy + j), SKINC + (255,))
    for i in range(8):
        for j in range(2): im.putpixel((ox + i, oy + j), shade(HAIRC, .9 + .25 * hsh(i, j, 3)) + (255,))
    for i in (0, 7):
        for j in range(2, 4): im.putpixel((ox + i, oy + j), shade(HAIRC, 1.0) + (255,))
    for i in (1, 2, 5, 6): im.putpixel((ox + i, oy + 3), shade(HAIRC, .9) + (255,))                       # brows
    im.putpixel((ox + 1, oy + 4), (250, 250, 250, 255)); im.putpixel((ox + 2, oy + 4), (200, 130, 40, 255)); im.putpixel((ox + 5, oy + 4), (200, 130, 40, 255)); im.putpixel((ox + 6, oy + 4), (250, 250, 250, 255))
    im.putpixel((ox + 3, oy + 5), shade(SKINC, .8) + (255,)); im.putpixel((ox + 4, oy + 5), shade(SKINC, .8) + (255,))
    im.putpixel((ox + 3, oy + 6), (120, 60, 56, 255)); im.putpixel((ox + 4, oy + 6), (120, 60, 56, 255))
def hairhat(im):
    for f, rows in (('top', 8), ('back', 8), ('right', 6), ('left', 6), ('front', 2)):
        x0, y0 = _face_origin('hat', f)
        for j in range(rows):
            for i in range(8):
                if f == 'front' and not (j < 2): continue
                if f in ('left', 'right') and j > 2 and i < 5: continue
                im.putpixel((x0 + i, y0 + j), shade(HAIRC, .85 + .3 * hsh(i, j, 7)) + (255,))
skin = skin64(skin=SKINC, shirt=(60, 50, 56), pants=(60, 50, 56), hair=HAIRC, eye=(200, 130, 40), face=face, hat_fn=hairhat)
def plate(edge=True, motif=False):
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return WHITE
        if edge and (j == 0 or j == fh - 1 or i == 0 or i == fw - 1): return GOLD
        if motif and f == 'front' and abs(i - fw / 2 + .5) + abs(j - fh / 2) < 3: return GOLD
        if f in ('front', 'back') and (i + 2 * j) % 11 == 0: return GOLD_D
        return WHITE if (i + j) % 4 else (232, 230, 226)
    return p
def sun(f, i, j, fw, fh):
    cx, cy = (fw - 1) / 2, (fh - 1) / 2; d = abs(i - cx) + abs(j - cy)
    return (255, 236, 150) if d < 2 else (GOLD if (i == int(cx) or j == int(cy) or abs(i - cx) == abs(j - cy)) else WHITE)
def tasset(f, i, j, fw, fh):
    if j == fh - 1: return GOLD
    if f == 'front' and i in (fw // 2 - 1, fw // 2): return GOLD
    return WHITE if (i + j) % 3 else (232, 230, 226)
def capep(f, i, j, fw, fh):
    r = fh - 1 - j
    if f in ('front', 'back', 'left', 'right') and r < 4 and hsh(i, j, 4) < .4 * (4 - r) / 4: return 'CUT'
    if r == 4: return GOLD
    if f == 'front': return WHITE if (i // 2 + j // 3) % 2 else ORANGE_L
    return ORANGE if (i // 2 + j // 4) % 3 else (226, 100, 44)
def wingp(f, i, j, fw, fh): return GOLD if (i == 0 or j == 0 or i == fw - 1) else (WHITE if (i + j) % 2 else WHITE_D)
def hairp(f, i, j, fw, fh): return shade(HAIRC, .8 + .4 * hsh(i, j, 3))
def goldp(f, i, j, fw, fh): return GOLD if (i + j) % 3 else GOLD_D
def blade(f, i, j, fw, fh):
    if i == 0 or i == fw - 1: return GOLD
    if i == fw // 2 or i == fw // 2 - 1: return (255, 252, 230)
    return (255, 246, 214) if (i + j) % 2 else (252, 236, 180)
def grip(f, i, j, fw, fh): return (96, 60, 40) if j % 3 else GOLD_D
def gem(f, i, j, fw, fh): return (255, 224, 120) if (i + j) % 2 else (255, 170, 60)

BODY = player_parts(); sk = {p[0]: p for p in BODY}
def leg(side, th, sh_):
    cx = 2 * side; s = 'r' if side == 1 else 'l'
    thigh = [E('B_thigh_' + s, (cx - 2, 6, -2), (cx + 2, 12, 2), (60, 50, 56), None), E('A_cuisse_' + s, (cx - 2.8, 6.2, -2.8), (cx + 2.8, 11.8, 2.8), WHITE, plate()), E('A_cuisse_gold_' + s, (cx - 1, 6.2, -3.2), (cx + 1, 11.8, -2.6), GOLD, None)]
    shin = [E('B_shin_' + s, (cx - 1.9, 0, -1.9), (cx + 1.9, 6, 1.9), (60, 50, 56), None), E('A_greave_' + s, (cx - 2.7, 1.4, -2.7), (cx + 2.7, 6.2, 2.7), WHITE, plate()), E('A_greave_gold_' + s, (cx - 1, 1.4, -3.3), (cx + 1, 6.2, -2.7), GOLD, None),
            E('A_sabaton_' + s, (cx - 2.5, 0, -5.6), (cx + 2.5, 1.8, 2), WHITE, plate()), E('A_sabtoe_' + s, (cx - 1.5, 0, -7.2), (cx + 1.5, 1.2, -5.4), GOLD, None),
            E('A_poleyn_' + s, (cx - 2.8, 4.6, -3.8), (cx + 2.8, 7.6, -1.6), WHITE, plate(True, True), None, 0, 0, (30, 0, 0), (cx, 6, -2)), E('A_poleyn_wing_' + s, (cx - .6, 4.8, -5.4), (cx + .6, 8, -3.4), GOLD, goldp, None, 0, 0, (30, 0, 0), (cx, 6, -2))]
    return bone_chain([thigh, shin], [(cx, 12, 0), (cx, 6, 0)], [th, sh_])
R_LEG = leg(1, (-8, 0, 6), (-4, 0, 0)); L_LEG = leg(-1, (10, 0, -8), (-16, 0, 0))
UP = [sk['B_head'], sk['B_hat'], sk['B_body']]
UPA = [E('A_cuirass', (-4.8, 14.5, -3.1), (4.8, 24.4, 3.1), WHITE, plate(True, False)), E('A_sun', (-2.6, 16.4, -3.8), (2.6, 22.4, -3.1), GOLD, sun), E('A_breast_l', (-4.6, 19, -3.6), (-.2, 23.5, -3), WHITE, plate()), E('A_breast_r', (.2, 19, -3.6), (4.6, 23.5, -3), WHITE, plate()),
       E('A_gorget', (-3.6, 24, -3.2), (3.6, 26.4, 3.2), WHITE, plate()), E('A_backplate', (-4.4, 15, 3.1), (4.4, 24, 4.1), WHITE, plate()), E('A_belt', (-4.9, 12.4, -3.3), (4.9, 14.6, 3.3), GOLD, goldp), E('A_buckle', (-1.3, 12.2, -3.9), (1.3, 14.8, -3.4), GOLD_D, sun),
       E('A_tasset_f', (-4.6, 7.6, -3.9), (4.6, 12.6, -2.2), WHITE, tasset), E('A_tasset_l', (-5.8, 8.2, -3.2), (-3.4, 12.6, 3.2), WHITE, tasset), E('A_tasset_r', (3.4, 8.2, -3.2), (5.8, 12.6, 3.2), WHITE, tasset), E('A_tasset_b', (-4.6, 7.6, 2.2), (4.6, 12.6, 3.9), WHITE, tasset),
       E('A_loincloth', (-2.4, 5, -4.4), (2.4, 12, -3.8), ORANGE, capep),
       E('A_helm', (-4.8, 24.2, -4.8), (4.8, 32.9, 4.8), WHITE, lambda f, i, j, fw, fh: ('CUT' if (f == 'front' and 1 <= i <= fw - 2 and 3 <= j <= fh - 2) else ('CUT' if f == 'bottom' else (GOLD if j == 0 or (f == 'front' and j == 2) else (WHITE if (i + j) % 3 else (232, 230, 226)))))),
       E('A_helm_crest', (-.7, 31.5, -4.8), (.7, 35.4, 4.8), GOLD, goldp), E('A_helm_wing_l', (-8.4, 28.6, -1.8), (-4.8, 33, 1.8), WHITE, wingp, None, 0, 0, (0, 0, 20), (-4.8, 29, 0)), E('A_helm_wing_r', (4.8, 28.6, -1.8), (8.4, 33, 1.8), WHITE, wingp, None, 0, 0, (0, 0, -20), (4.8, 29, 0)),
       E('A_helm_wing2_l', (-10.2, 31.4, -1.4), (-7.2, 34.6, 1.4), GOLD, goldp, None, 0, 0, (0, 0, 30), (-7.2, 31, 0)), E('A_helm_wing2_r', (7.2, 31.4, -1.4), (10.2, 34.6, 1.4), GOLD, goldp, None, 0, 0, (0, 0, -30), (7.2, 31, 0)),
       E('A_cheek_l', (-5, 24.4, -4.4), (-3.8, 28.4, -1), WHITE, plate()), E('A_cheek_r', (3.8, 24.4, -4.4), (5, 28.4, -1), WHITE, plate())]
curls = [E('B_curl%d' % k, (-4 + k * 1.3, 31.6, -5.4 + (k % 3) * .2), (-2.8 + k * 1.3, 33.4, -4.0 + (k % 3) * .2), HAIRC, hairp) for k in range(7)]
def arm_armour(side):
    cx = 6 * side; s = 'r' if side == 1 else 'l'
    return [E('A_pauld1_' + s, (cx - 3.9, 23.2, -4.1), (cx + 3.9, 25.8, 4.1), WHITE, plate()), E('A_pauld2_' + s, (cx - 3.3, 25.4, -3.5), (cx + 3.3, 27.6, 3.5), WHITE, plate(), None, 0, 0, (0, 0, -5 * side), (cx, 25.5, 0)),
            E('A_pauld3_' + s, (cx - 2.4, 27, -2.6), (cx + 2.4, 28.6, 2.6), GOLD, goldp), E('A_rerebrace_' + s, (cx - 2.8, 18.4, -2.8), (cx + 2.8, 23.4, 2.8), WHITE, plate()), E('A_couter_' + s, (cx - 3.1, 16.2, -3.1), (cx + 3.1, 18.8, 3.1), GOLD, goldp),
            E('A_vambrace_' + s, (cx - 2.7, 11.2, -2.7), (cx + 2.7, 16.4, 2.7), WHITE, plate()), E('A_gauntlet_' + s, (cx - 2.5, 8.4, -2.5), (cx + 2.5, 11.4, 2.5), WHITE, plate(True))]
SH_R, SH_L = (6, 22, 0), (-6, 22, 0)
H_R = (8.2, 30.5, -9.0)
dR = tuple(H_R[i] - SH_R[i] for i in range(3))
AR = point_down([sk['B_rarm']] + arm_armour(1), SH_R, dR)
dL = (-1.0, 0.2, -0.55)
AL = point_down([sk['B_larm']] + arm_armour(-1), SH_L, dL)
fing = [E('A_fing%d' % k, (-7.8 + k * 1.05, 6.2, -2), (-7.0 + k * 1.05, 8.6, -1), WHITE, plate(False)) for k in range(4)] + [E('A_thumb', (-3.8, 7, -3), (-3, 9.2, -2), WHITE, plate(False), None, 0, 0, (0, 0, 25), (-3.4, 9, -2.5))]
AL += point_down(fing, SH_L, dL)
# SUNBRAND: greatsword planted point-down, hilt in the right hand
SW = [E('W_blade', (-1.6, 0.8, -.5), (1.6, 27, .5), (255, 246, 214), blade), E('W_blade_hi', (-.7, 2, -.9), (.7, 27, .9), (255, 252, 230), blade), E('W_tip', (-.9, -.6, -.4), (.9, 1, .4), (255, 246, 214), blade),
      E('W_guard', (-6.2, 27, -1.2), (6.2, 29.2, 1.2), GOLD, goldp), E('W_guard_wl', (-9.4, 28.2, -.8), (-6, 31.6, .8), GOLD, goldp, None, 0, 0, (0, 0, 18), (-6, 28.4, 0)), E('W_guard_wr', (6, 28.2, -.8), (9.4, 31.6, .8), GOLD, goldp, None, 0, 0, (0, 0, -18), (6, 28.4, 0)),
      E('W_guard_c', (-1.6, 26.4, -1.6), (1.6, 30, 1.6), (255, 236, 150), sun), E('W_gem', (-.9, 28, -2.2), (.9, 29.8, -1.6), (255, 190, 80), gem),
      E('W_grip', (-.8, 29.2, -.8), (.8, 35, .8), (96, 60, 40), grip), E('W_pommel', (-1.6, 35, -1.6), (1.6, 38, 1.6), GOLD, sun), E('W_pommel_t', (-.7, 38, -.7), (.7, 40, .7), GOLD, goldp),
      E('W_ray_a', (-.4, 31, -.3), (.4, 48, .3), (255, 240, 180), blade), E('W_ray_b', (-.3, 6, -.2), (.3, 26, .2), (255, 255, 240), blade)]
SW = translate(SW, (H_R[0], 0, H_R[2]))
# long orange/white cape in the wind (bone chains) + halo + two small wing pairs
def capechain(xo, w0, rots, nm, colset):
    segs = []; joints = []; y = 25
    for k in range(5):
        L = 6.0 - .3 * k; w = w0 + k * .5
        segs.append([E('A_%s%d' % (nm, k), (xo - w, y - L, 3.6), (xo + w, y, 4.6), colset, capep)]); joints.append((xo, y, 3.8)); y -= L
    return bone_chain(segs, joints, rots)
CAPE = capechain(-2.4, 4.6, [(26, 0, -10), (14, 0, -20), (10, 0, -26), (8, 0, -24), (6, 0, -16)], 'capeA', ORANGE) + capechain(3.0, 3.8, [(22, 0, -8), (12, 0, -18), (10, 0, -22), (8, 0, -20), (6, 0, -12)], 'capeB', ORANGE_L)
HAL = []
for k in range(12):
    a = math.radians(k * 30); cx, cy = 0, 33.5; R = 7.5
    HAL.append(E('A_halo%d' % k, (R * math.cos(a) - 1.4, cy + R * math.sin(a) - .5, 6.4), (R * math.cos(a) + 1.4, cy + R * math.sin(a) + .5, 7.4), (255, 236, 150) if k % 3 else GOLD, None, None, 0, 0, (0, 0, math.degrees(a) + 90), (R * math.cos(a), cy + R * math.sin(a), 6.9)))
HAL = rot_group(HAL, (0, 33.5, 6.9), (20, 0, 0))
W = []
for s, sn in ((1, 'r'), (-1, 'l')):
    W += WD.wing('wa_' + sn, s, (s * 3.2, 22.5, 4.0), (40, 60, 80), (9, 10, 9), 4, 24, 8)
    W += WD.wing('wb_' + sn, s, (s * 3.4, 19.5, 4.4), (84, 104, 124), (9, 10, 8), 4, 26, 8)
W = [list(w) for w in W]
for w in W: w[0] = 'A_' + w[0]
upper = UP + curls + UPA + AR + AL + SW + CAPE + HAL + W
whole = rot_group(upper + R_LEG + L_LEG, (0, 0, 0), (0, 0, 0))
SP = [E('W_mote%d' % n, (x, y, z), (x + 1, y + 1, z + 1), (255, 236, 150), goldp, None, 0, 0, (n * 30, n * 40, 12), (x + .5, y + .5, z + .5)) for n, (x, y, z) in enumerate([(-14, 6, -10), (14, 14, 8), (-10, 40, 6), (16, 36, -6), (-18, 24, -2), (10, 46, 2), (4, 2, -14)])]
parts = [list(p) for p in whole] + SP
if __name__ == '__main__': save2('dawnbreaker_v3', parts, skin, 384)

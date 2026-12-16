"""War-Doll Seraph v3 (ART-1): owner kept the WINGS and HALO (reused unchanged from war_doll.py, same builders) and asked for a NEW weapon and NEW armour. Human-proportion porcelain doll (player skin, silver bob, blue eyes), floating mid-air pose from the card: body tilted back, one knee raised, right hand open, left hand on a long glaive.
Armour redone as layered plates: sculpted cuirass + gorget, ball-joint shoulders with three stacked petal pauldrons, tiered faulds + ragged navy skirt with gold stars, ball-joint knees, plated greaves + sabatons, gauntlets, tiara. B_ body, A_ armour, W_ weapon. Run: python3 tools/blockbench/gacha_new/war_doll_v3.py"""
import os, sys, math
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, '..')); sys.path.insert(0, os.path.join(HERE, '..', '..'))
from gacha_art1 import *
from gacha_art1 import _face_origin
import war_doll as WD
PORC, PORC_D, GOLD, GOLD_D, NAVY, NAVY_D, HAIR, SILV = WD.PORC, WD.PORC_D, WD.GOLD, WD.GOLD_D, WD.NAVY, WD.NAVY_D, WD.HAIR, WD.SILV
SKINC = (246, 232, 228)
def face(im, ox, oy):
    for j in range(2, 8):
        for i in range(8): im.putpixel((ox + i, oy + j), SKINC + (255,))
    for j in range(3):
        for i in range(8): im.putpixel((ox + i, oy + j), ((253, 254, 255) if (i + j) % 3 == 0 else (226, 233, 248)) + (255,))
    for i in (0, 7):
        for j in range(3, 6): im.putpixel((ox + i, oy + j), (226, 233, 248, 255))
    im.putpixel((ox + 1, oy + 4), (250, 250, 250, 255)); im.putpixel((ox + 2, oy + 4), (84, 120, 220, 255)); im.putpixel((ox + 5, oy + 4), (84, 120, 220, 255)); im.putpixel((ox + 6, oy + 4), (250, 250, 250, 255))
    im.putpixel((ox + 3, oy + 5), (230, 210, 210, 255)); im.putpixel((ox + 4, oy + 5), (230, 210, 210, 255))
    im.putpixel((ox + 3, oy + 6), (214, 150, 156, 255)); im.putpixel((ox + 4, oy + 6), (214, 150, 156, 255))
def hairhat(im):
    for f, rows in (('top', 8), ('back', 8), ('right', 6), ('left', 6), ('front', 3)):
        x0, y0 = _face_origin('hat', f)
        for j in range(rows):
            for i in range(8):
                if f == 'front' and j >= 3: continue
                if f in ('left', 'right') and j > 3 and i < 6: continue
                im.putpixel((x0 + i, y0 + j), shade(HAIR, .86 + .2 * hsh(i, j, 5)) + (255,))
skin = skin64(skin=SKINC, shirt=(236, 232, 240), pants=(236, 232, 240), hair=HAIR, eye=(84, 120, 220), face=face, hat_fn=hairhat)
def goldstar(f, i, j, fw, fh): return GOLD if f in ('front', 'back') and (i + 2 * j) % 7 == 0 else None
def plate(edge=True):
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return PORC
        if edge and (j == 0 or j == fh - 1 or i == 0 or i == fw - 1): return GOLD
        if f in ('front', 'back') and (i + 2 * j) % 9 == 0: return GOLD
        return PORC if (i + j) % 3 else (232, 238, 252)
    return p
def seam(f, i, j, fw, fh):
    if f == 'front' and i in (fw // 2 - 1, fw // 2): return GOLD
    if f == 'front' and j == fh - 1: return GOLD
    if f in ('front', 'back') and j == 0: return GOLD
    return PORC if (i + j) % 4 else (232, 238, 252)
def skirt(f, i, j, fw, fh):
    r = fh - 1 - j
    if r < 3 and hsh(i, j, 6) < .45: return 'CUT'
    if f in ('front', 'back') and (i + 2 * j) % 8 == 0: return GOLD
    return NAVY if (i // 3 + j // 2) % 2 == 0 else NAVY_D
def tier(f, i, j, fw, fh):
    if j == fh - 1: return GOLD
    if j == 0: return PORC_D
    return PORC if (i + j) % 4 else (232, 238, 252)
def joint(f, i, j, fw, fh): return GOLD if (i + j) % 2 == 0 else GOLD_D
def gem(f, i, j, fw, fh): return (110, 170, 255) if (i + j) % 2 == 0 else (190, 220, 255)
def hairp(f, i, j, fw, fh):
    if f == 'bottom': return 'CUT'
    if j >= fh - 2 and hsh(i, j, 3) < .4: return 'CUT'
    return shade(HAIR, .86 + .2 * hsh(i, j // 2, 4))
def goldp(f, i, j, fw, fh): return GOLD if (i + j) % 3 else GOLD_D
def shaft(f, i, j, fw, fh): return GOLD if j % 6 in (0, 1) else PORC
def blade(f, i, j, fw, fh):
    if f in ('top', 'bottom'): return GOLD
    if i == 0 or i == fw - 1 or j == fh - 1: return GOLD
    if i == fw // 2: return GOLD_D
    return (252, 252, 255) if (i + j) % 2 else PORC

BODY = player_parts(); sk = {p[0]: p for p in BODY}
# ---------- legs with ball-joint knees (thigh + shin bones), plated greaves, sabatons
def leg(side, th, sh_):
    cx = 2 * side; s = 'r' if side == 1 else 'l'
    thigh = [E('B_thigh_' + s, (cx - 2, 6, -2), (cx + 2, 12, 2), SKINC, None), E('A_thighplate_' + s, (cx - 2.7, 6.4, -2.7), (cx + 2.7, 11.6, 2.7), PORC, plate()), E('A_thighband_' + s, (cx - 2.9, 10.4, -2.9), (cx + 2.9, 11.4, 2.9), GOLD)]
    shin = [E('B_shin_' + s, (cx - 1.9, 0, -1.9), (cx + 1.9, 6, 1.9), SKINC, None), E('A_greave_' + s, (cx - 2.6, 1.4, -2.6), (cx + 2.6, 6, 2.6), PORC, plate()), E('A_greavefront_' + s, (cx - 1.4, 1.4, -3.2), (cx + 1.4, 6.2, -2.4), GOLD, None),
            E('A_sabaton_' + s, (cx - 2.4, 0, -5.4), (cx + 2.4, 1.8, 2), PORC, plate()), E('A_sabtoe_' + s, (cx - 1.4, 0, -7.2), (cx + 1.4, 1.2, -5.2), GOLD, None), E('A_spur_' + s, (cx - .5, .4, 1.6), (cx + .5, 3.2, 3), GOLD, None, None, 0, 0, (20, 0, 0), (cx, .4, 1.6)),
            E('A_knee_' + s, (cx - 1.6, 4.6, -3.6), (cx + 1.6, 7.4, -1), GOLD, joint, None, 0, 0, (45, 0, 0), (cx, 6, -2))]
    return bone_chain([thigh, shin], [(cx, 12, 0), (cx, 6, 0)], [th, sh_])
R_LEG = leg(1, (62, 0, 6), (-84, 0, 0)); L_LEG = leg(-1, (-14, 0, -6), (-26, 0, 0))
UP = [sk['B_head'], sk['B_hat'], sk['B_body']]
UPA = [E('A_cuirass', (-4.7, 15, -2.95), (4.7, 24.4, 2.95), PORC, seam), E('A_cuirass_top', (-4.4, 21, -3.3), (4.4, 24.3, 3.3), PORC, plate()), E('A_sternum', (-1, 16, -3.6), (1, 23.5, -3), GOLD, None), E('A_gem', (-1.3, 19.6, -3.9), (1.3, 22, -3.5), (120, 175, 255), gem),
       E('A_gorget', (-3.6, 24, -3), (3.6, 26.2, 3), PORC, plate()), E('A_waist', (-4.5, 12, -2.8), (4.5, 15.4, 2.8), NAVY, goldstar), E('A_belt', (-4.8, 14.4, -3.1), (4.8, 15.6, 3.1), GOLD),
       E('A_fauld1', (-5, 9.2, -3.9), (5, 13, -2.3), PORC, tier), E('A_fauld2', (-5.2, 6.8, -4.3), (5.2, 10, -2.8), PORC, tier), E('A_fauld3', (-4.8, 4.8, -4.6), (4.8, 7.4, -3.4), PORC, tier),
       E('A_skirt_back', (-6, 3, 2.4), (6, 14, 4.2), NAVY, skirt, None, 0, 0, (-14, 0, 0), (0, 14, 3)), E('A_skirt_l', (-6.4, 4, -3), (-3, 13, 3), NAVY, skirt, None, 0, 0, (0, 0, 8), (-5, 13, 0)), E('A_skirt_r', (3, 4, -3), (6.4, 13, 3), NAVY_D, skirt, None, 0, 0, (0, 0, -8), (5, 13, 0)),
       E('A_back_plate', (-4.2, 16, 3), (4.2, 24, 4), PORC, plate()),
       E('A_bob_l', (-4.8, 23.6, -4.4), (-3.6, 30.6, 4.6), HAIR, hairp), E('A_bob_r', (3.6, 23.6, -4.4), (4.8, 30.6, 4.6), HAIR, hairp), E('A_bob_b', (-4.8, 23.6, 3.8), (4.8, 31, 5), HAIR, hairp),
       E('A_tiara', (-4.5, 30.2, -4.6), (4.5, 31.4, 4.6), GOLD, goldp), E('A_tiara_c', (-1.2, 31, -4.8), (1.2, 34, -4.2), GOLD, goldp, None, 0, 0, (0, 0, 0), None), E('A_tiara_gem', (-.7, 31.6, -5.2), (.7, 33, -4.7), (120, 175, 255), gem),
       E('A_tiara_wl', (-5.6, 30.8, -3), (-3.8, 34.5, -1.2), PORC, plate(), None, 0, 0, (0, 0, 24), (-4.5, 31, -2)), E('A_tiara_wr', (3.8, 30.8, -3), (5.6, 34.5, -1.2), PORC, plate(), None, 0, 0, (0, 0, -24), (4.5, 31, -2))]
def arm_armour(side):
    cx = 6 * side; s = 'r' if side == 1 else 'l'
    return [E('A_vam_' + s, (cx - 2.9, 12, -2.9), (cx + 2.9, 17.6, 2.9), PORC, plate()), E('A_elbow_' + s, (cx - 2.2, 17.2, -2.2), (cx + 2.2, 19.6, 2.2), GOLD, joint, None, 0, 0, (0, 0, 45), (cx, 18.4, 0)),
            E('A_upperarm_' + s, (cx - 2.7, 19.6, -2.7), (cx + 2.7, 23.4, 2.7), PORC, plate()), E('A_gaunt_' + s, (cx - 2.4, 8, -2.4), (cx + 2.4, 12.4, 2.4), PORC, plate()),
            E('A_pauld1_' + s, (cx - 3.9, 23.2, -4), (cx + 3.9, 25.6, 4), PORC, plate()), E('A_pauld2_' + s, (cx - 3.4, 24.8, -3.4), (cx + 3.4, 27, 3.4), PORC, plate(), None, 0, 0, (0, 0, -6 * side), (cx, 25, 0)),
            E('A_pauld3_' + s, (cx - 2.6, 26.4, -2.6), (cx + 2.6, 28.4, 2.6), GOLD, goldp), E('A_shoulderjoint_' + s, (cx - 1.8, 21.4, -1.8), (cx + 1.8, 24, 1.8), GOLD, joint, None, 0, 0, (0, 0, 45), (cx, 22.7, 0))]
SH_R, SH_L = (6, 22, 0), (-6, 22, 0)
AR = point_down([sk['B_rarm']] + arm_armour(1), SH_R, (1.0, 0.05, -0.55))
fing = [E('A_fing%d' % k, (7.4 + k * 1.1, -1.2, -1.2), (8.2 + k * 1.1, 2.2, -.2), PORC, plate(False)) for k in range(4)]
fing = [E('A_fing%d' % k, (4.2 + k * 1.05 - .2, 5.2, -1.8), (5.0 + k * 1.05 - .2, 8.4, -.8), PORC, plate(False)) for k in range(4)] + [E('A_thumb', (3.4, 7, -2.8), (4.2, 9.2, -1.8), PORC, plate(False), None, 0, 0, (0, 0, 25), (3.8, 9, -2))]
AR += point_down(fing, SH_R, (1.0, 0.05, -0.55))
dL = (-0.35, -0.55, -0.75)
AL = point_down([sk['B_larm']] + arm_armour(-1) + [E('A_fistfing', (-8.4, 6.5, -2), (-3.6, 9, 2), PORC, plate(False))], SH_L, dL)
HLp = tuple(SH_L[i] + (dL[i] / math.sqrt(sum(v * v for v in dL))) * 12 for i in range(3))
# ---------- NEW WEAPON: Seraph Glaive (long gold-and-porcelain polearm, big crescent glaive blade). Built along +y with the grip at the origin, then aimed.
GL = [E('W_shaft', (-.8, -26, -.8), (.8, 34, .8), PORC, shaft), E('W_grip', (-1.1, -3, -1.1), (1.1, 6, 1.1), NAVY, goldstar, GOLD),
      E('W_collar', (-1.5, 34, -1.5), (1.5, 36.4, 1.5), GOLD, goldp), E('W_butt', (-1.2, -29, -1.2), (1.2, -26, 1.2), GOLD, goldp), E('W_buttspike', (-.5, -33, -.5), (.5, -29, .5), GOLD, goldp),
      E('W_blade1', (-.5, 36.4, -3.2), (.5, 44, 3.2), (250, 252, 255), blade), E('W_blade2', (-.5, 44, -4.4), (.5, 52, 4.4), (250, 252, 255), blade), E('W_blade3', (-.5, 52, -4.0), (.5, 59, 4.0), (250, 252, 255), blade),
      E('W_blade4', (-.5, 59, -2.8), (.5, 64.4, 2.8), (250, 252, 255), blade), E('W_tip', (-.4, 64.4, -1.4), (.4, 68.4, 1.4), GOLD, goldp),
      E('W_cres_u', (-.5, 41, 3.2), (.5, 47, 6), GOLD, goldp, None, 0, 0, (0, 0, 0), None), E('W_cres_l', (-.5, 40, -6), (.5, 46, -3.2), GOLD, goldp),
      E('W_wing_u', (-.5, 33.6, 1.5), (.5, 42, 3.4), PORC, plate(), None, 0, 0, (-26, 0, 0), (0, 36, 1.5)), E('W_wing_d', (-.5, 33.6, -3.4), (.5, 42, -1.5), PORC, plate(), None, 0, 0, (26, 0, 0), (0, 36, -1.5)),
      E('W_ring1', (-1.4, 12, -1.4), (1.4, 13.2, 1.4), GOLD, goldp), E('W_ring2', (-1.4, 24, -1.4), (1.4, 25.2, 1.4), GOLD, goldp), E('W_gem', (-.9, 38.5, -1.2), (.9, 42, 1.2), (120, 175, 255), gem),
      E('W_ribbon', (-.4, 2, -1.2), (.4, 14, -.6), NAVY, skirt, None, 0, 0, (0, 0, 14), (0, 2, -1)) ]
for g in GL:       # shorten the haft by 12 so the whole glaive stays in frame
    if g[0] == 'W_shaft': g[2][1] -= 12
    elif g[1][1] >= 33: g[1][1] -= 12; g[2][1] -= 12; g[9] = ([g[9][0], g[9][1] - 12, g[9][2]] if g[9] else None)
GL = aim(GL, (0, 0, 0), [], (0, 1, 0), (-0.72, -0.62, -0.1))
GL = translate(GL, HLp)
# wings + halo: UNCHANGED builders from war_doll.py (owner: wings perfect, halo good)
W = []
for s, sn in ((1, 'r'), (-1, 'l')):
    W += WD.wing('wu_' + sn, s, (s * 4.8, 25, 3.4), (36, 51, 66), (14, 15, 13), 5, 26, 7)
    W += WD.wing('wm_' + sn, s, (s * 5.0, 21.5, 3.9), (86, 100, 114), (15, 16, 14), 5, 28, 8)
    W += WD.wing('wl_' + sn, s, (s * 4.6, 18, 4.4), (134, 148, 162), (12, 13, 11), 5, 30, 7)
W += WD.halo()
W = [list(w) for w in W]
upper = UP + UPA + AR + AL + GL + W
upper = rot_group(upper, (0, 12, 0), (10, 0, 0))                 # body tilted back, floating
whole = upper + R_LEG + L_LEG
whole = rot_group(whole, (0, 0, 0), (0, 20, 0))                  # a little turn toward the viewer
whole = translate(whole, (0, 7, 0))                              # floating above the ground
SP = [E('W_feat%d' % n, (x, y, z), (x + 1, y + 3, z + .6), PORC, plate(False), None, 0, 0, (n * 30, n * 40, 25), (x + .5, y + 1.5, z + .3)) for n, (x, y, z) in enumerate([(-16, 6, -10), (14, 3, 8), (-20, 26, 8), (18, 28, -8), (-8, 48, 6), (10, 50, -4)])]
parts = [list(p) for p in whole] + SP
if __name__ == '__main__': save2('war_doll_v3', parts, skin, 384)

"""Gale Lancer v3 (ART-1): human (female) lancer, real player skin with green eyes + jade hair, in the card's mid-air leap: torso leaned forward, right knee raised with the shin kicked back, left leg trailing, right hand thrown out open, left hand on the spear that rises diagonally.
Hair redone as layered, hierarchically curved strands (side locks, high ponytail of 6 tapering segments with two streamers, bangs, feather ornament). Boots redone as 3D thigh-high white boots with flared cuff, gold filigree rows, heel and toe.
B_ body, A_ armour, W_ weapon. Run: python3 tools/blockbench/gacha_new/gale_lancer_v3.py"""
import os, sys, math
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, '..'))
from gacha_art1 import *
from gacha_art1 import _face_origin
SKINC, WHITE, WHITE_D, JADE, JADE_D, JADE_L, GOLD, BLACK = (246, 212, 188), (244, 244, 238), (200, 204, 210), (96, 176, 124), (52, 112, 84), (170, 226, 176), (224, 182, 84), (38, 36, 44)
def face(im, ox, oy):
    for i in range(8):
        for j in range(8): pass
    # bright green eyes, 2px wide, with a white catch-light and lash line above
    for i in (1, 2, 5, 6): im.putpixel((ox + i, oy + 3), (60, 80, 70, 255))                 # lashes
    for i, c in ((1, (40, 120, 90)), (2, (110, 220, 150)), (5, (110, 220, 150)), (6, (40, 120, 90))): im.putpixel((ox + i, oy + 4), c + (255,))
    for i in (1, 2, 5, 6): im.putpixel((ox + i, oy + 5), (120, 230, 160, 255) if i in (2, 5) else (70, 160, 120, 255))
    im.putpixel((ox + 2, oy + 4), (250, 255, 250, 255)); im.putpixel((ox + 5, oy + 4), (250, 255, 250, 255))
    for i in (3, 4): im.putpixel((ox + i, oy + 6), (200, 90, 100, 255))
    im.putpixel((ox + 3, oy + 5), (232, 190, 168, 255)); im.putpixel((ox + 1, oy + 6), (240, 160, 160, 255)); im.putpixel((ox + 6, oy + 6), (240, 160, 160, 255))   # blush
    # fringe: jade bangs with a parting and side locks
    for i in range(8):
        for j in range(3):
            if (i, j) in ((3, 2), (4, 2)) or (j == 2 and i in (2, 5)): continue
            im.putpixel((ox + i, oy + j), shade(JADE, .85 + .25 * hsh(i, j, 4)) + (255,))
    for j in range(3, 6):
        for i in (0, 7): im.putpixel((ox + i, oy + j), shade(JADE, .8 + .2 * hsh(i, j, 6)) + (255,))
def hairhat(im):
    for f, rows in (('top', 8), ('back', 8), ('right', 7), ('left', 7), ('front', 3)):
        x0, y0 = _face_origin('hat', f)
        for j in range(rows):
            for i in range(8):
                if f == 'front' and not (j < 3): continue
                if f in ('left', 'right') and j > 3 and i < 6: continue
                im.putpixel((x0 + i, y0 + j), shade(JADE, .8 + .3 * hsh(i, j, 9)) + (255,))
skin = skin64(skin=SKINC, shirt=BLACK, pants=BLACK, hair=JADE, eye=(110, 220, 150), face=face, hat_fn=hairhat, sleeves=False)
def gold_lines(rows=2):
    def p(f, i, j, fw, fh):
        if f in ('front', 'back') and (j % 4 == rows and i % 3 != 1): return GOLD
        return None
    return p
def coat(f, i, j, fw, fh):
    if f == 'front':
        if i in (fw // 2 - 1, fw // 2): return JADE
        if i in (fw // 2 - 2, fw // 2 + 1): return GOLD
        if j == fh - 1: return GOLD
    if f == 'back' and j % 4 == 1 and i % 3 == 0: return GOLD
    return None
def skirt(f, i, j, fw, fh):
    if j == fh - 1: return GOLD
    if f in ('front', 'back') and (i + j) % 5 == 0 and j > 1: return (232, 214, 150)
    return None
def feather(f, i, j, fw, fh):
    if f in ('top', 'bottom'): return WHITE
    return WHITE if (i + j * 2) % 5 else WHITE_D
def strand(base):
    def p(f, i, j, fw, fh):
        k = .85 + .25 * hsh(i, j // 2, 3); return shade(base, k)
    return p
def bootp(f, i, j, fw, fh):
    if f in ('front', 'back') and (i == fw // 2 or i == fw // 2 - 1) and j % 3 == 1: return GOLD
    if f in ('front', 'back') and j % 6 == 4 and i % 2 == 0: return GOLD
    return None
def cuff(f, i, j, fw, fh):
    if f in ('top', 'bottom'): return WHITE_D
    if j == 0 or j == fh - 1: return GOLD
    return GOLD if (i + j) % 4 == 0 else WHITE
def glove(f, i, j, fw, fh): return (60, 58, 66) if (j % 3) else BLACK

BODY = player_parts()
sk = {p[0]: p for p in BODY}
# ---- legs: replace single player legs by thigh + shin free cubes (skin) so the knee bends; black shorts over the thigh
def leg(side, thigh_rot, shin_rot):
    cx = 2 * side; s = 'r' if side == 1 else 'l'; hip = (cx, 12, 0); knee = (cx, 6, 0)
    seg_thigh = [E('B_thigh_' + s, (cx - 2, 6, -2), (cx + 2, 12, 2), SKINC, None), E('A_shorts_' + s, (cx - 2.4, 8, -2.4), (cx + 2.4, 12.2, 2.4), BLACK, None, (80, 80, 90)),
                 E('A_bootthigh_' + s, (cx - 2.6, 5.2, -2.6), (cx + 2.6, 9, 2.6), WHITE, bootp), E('A_bootband_' + s, (cx - 2.9, 8.4, -2.9), (cx + 2.9, 9.6, 2.9), GOLD, None, None, 0, 0.0),
                 E('A_strap_' + s, (cx - 2.8, 10, -2.8), (cx + 2.8, 11.2, 2.8), BLACK, None, GOLD)]
    seg_shin = [E('B_shin_' + s, (cx - 1.9, 0, -1.9), (cx + 1.9, 6, 1.9), SKINC, None),
                E('A_bootcalf_' + s, (cx - 2.5, 2, -2.5), (cx + 2.5, 6.4, 2.5), WHITE, bootp), E('A_bootankle_' + s, (cx - 2.1, 0.8, -2.1), (cx + 2.1, 2.6, 2.1), WHITE_D, None),
                E('A_bootfoot_' + s, (cx - 2.4, 0, -5), (cx + 2.4, 1.8, 2.0), WHITE, bootp), E('A_boottoe_' + s, (cx - 2.1, 0, -6.2), (cx + 2.1, 1.2, -4.8), WHITE_D, None, GOLD),
                E('A_bootheel_' + s, (cx - 2.2, -1.5, .6), (cx + 2.2, 0.4, 2.2), GOLD, None), E('A_bootknee_' + s, (cx - 3.2, 5.2, -3.2), (cx + 3.2, 7.2, 3.2), WHITE, cuff)]
    return bone_chain([seg_thigh, seg_shin], [hip, knee], [thigh_rot, shin_rot])
R_LEG = leg(1, (68, 0, 8), (-108, 0, 0))     # knee raised, shin kicked back
L_LEG = leg(-1, (-38, 0, -10), (-30, 0, 0))   # trailing
UP = [sk['B_head'], sk['B_hat'], sk['B_body']]
UPA = [E('A_coat', (-4.6, 12.4, -2.7), (4.6, 24.3, 2.7), WHITE, coat), E('A_corset', (-4.8, 12, -2.9), (4.8, 15.5, 2.9), BLACK, None, GOLD),
       E('A_buckle', (-1.2, 12.6, -3.2), (1.2, 14.8, -2.8), GOLD), E('A_collar', (-5.4, 23, -3.4), (5.4, 25.8, 3.4), JADE, None, GOLD),
       E('A_skirt_f', (-5, 7.5, -3.8), (5, 13.2, -1.4), WHITE, skirt), E('A_skirt_b', (-5, 7.5, 1.4), (5, 13.2, 3.8), WHITE, skirt), E('A_skirt_l', (-5.6, 8.5, -3), (-3, 13, 3), WHITE, skirt), E('A_skirt_r', (3, 8.5, -3), (5.6, 13, 3), WHITE, skirt),
       E('A_skirt_g', (-5.2, 9.2, -3.9), (5.2, 10, 3.9), JADE_D, None)]
# feather ring collar: 8 angled white feather cubes around the neck + big fluffy pauldrons
for k in range(10):
    a = k * 36 + 18; ar = math.radians(a)
    if -60 < ((a + 180) % 360) - 180 < 60: continue         # open at the front... skip front 120 degrees? keep a V
    UPA.append(E('A_feather%d' % k, (-.7, 23.2, 4.2), (.7, 27.6, 5), WHITE, feather, None, 0, 0, (-18, 0, 0), (0, 24, 0)))
UPA = UPA
# ---- head/hair (hat layer already carries the green volume); extra hair: layered side locks + high ponytail with tapering segments, bangs tips, feathers
HEAD_A = [E('A_circlet', (-4.5, 29.3, -4.6), (4.5, 30.6, 4.6), GOLD, None), E('A_circ_gem', (-.9, 29.6, -5.1), (.9, 31.2, -4.3), JADE_L),
          E('A_bang_l', (-4.5, 26, -4.7), (-3.2, 30, -4.2), JADE, strand(JADE), None, 0, .2, (0, 0, 6), (-4, 30, -4)), E('A_bang_r', (3.2, 26, -4.7), (4.5, 30, -4.2), JADE, strand(JADE), None, 0, .2, (0, 0, -6), (4, 30, -4)),
          E('A_hairband_b', (-4.6, 24.2, 3.9), (4.6, 30, 4.9), JADE, strand(JADE_D))]
def lock(side):
    cx = 4.9 * side; s = 'r' if side == 1 else 'l'
    segs = [[E('A_lockA_' + s, (cx - .9, 25, -3), (cx + .9, 29.5, -1.2), JADE, strand(JADE))], [E('A_lockB_' + s, (cx - .8, 20.5, -3), (cx + .8, 25, -1.2), JADE, strand(JADE_L))], [E('A_lockC_' + s, (cx - .6, 16.5, -3), (cx + .6, 20.5, -1.2), JADE_L, strand(JADE_L))]]
    return bone_chain(segs, [(cx, 29.5, -2), (cx, 25, -2), (cx, 20.5, -2)], [(8, 0, 8 * side), (10, 0, 6 * side), (12, 0, 10 * side)])
def ponytail(zshift, w0, rots, tint, nm):
    wd = [w0, w0 * .95, w0 * .85, w0 * .72, w0 * .55, w0 * .38]; segs = []; joints = []; y = 30
    for k, w in enumerate(wd):
        L = 5.2 - .2 * k; segs.append([E('A_%s%d' % (nm, k), (-w, y - L, 4.4 + zshift), (w, y, 4.4 + zshift + w * 1.1), tint[k % len(tint)], strand(tint[k % len(tint)]))]); joints.append((0, y, 4.8 + zshift)); y -= L
    return bone_chain(segs, joints, rots)
PONY = ponytail(0, 2.5, [(-70, 0, 0), (34, 0, 10), (28, 0, -14), (30, 0, 16), (26, 0, -14), (22, 0, 12)], [JADE, JADE_L], 'pony') + \
       ponytail(1.2, 1.5, [(-62, 0, 26), (38, 0, 12), (30, 0, -12), (30, 0, 14), (28, 0, -10), (24, 0, 10)], [JADE_L, JADE], 'streamA') + \
       ponytail(1.8, 1.4, [(-58, 0, -24), (36, 0, -12), (32, 0, 12), (30, 0, -14), (26, 0, 12), (24, 0, -10)], [JADE, JADE_L], 'streamB') + \
       ponytail(2.4, .9, [(-80, 0, 6), (30, 0, 22), (34, 0, -20), (30, 0, 18), (26, 0, -12)], [JADE_L], 'streamC')
PONY += [E('A_tie', (-2.7, 27.8, 4.0), (2.7, 29.4, 6.4), GOLD, None)]
FEATH = [E('A_hfeather%d' % k, (-.5, 0, -.2), (.5, 7.5, .5), WHITE, feather, None, 0, 0, (-18, 0, 30 - 28 * k), (0, 0, 0)) for k in range(3)]
FEATH = translate(FEATH, (-2.5 + 0, 30, 3.5)) if False else translate(FEATH, (3.8, 29.5, 2.5))
FEATH += [E('A_hleaf', (-.6, 0, -.3), (.6, 4.5, .3), JADE_L, None, None, 0, 0, (10, 0, -50), (0, 0, 0))]
FEATH[-1] = translate([FEATH[-1]], (3.2, 30.5, 3.0))[0]
# ---- arms. right (+x, character's right) thrown out open; left (-x) grips the spear
def arm_parts(side, glove_on=True):
    cx = 6 * side; s = 'r' if side == 1 else 'l'
    a = [sk['B_rarm'] if side == 1 else sk['B_larm'], E('A_sleeve_' + s, (cx - 2.6, 13.6, -2.6), (cx + 2.6, 24, 2.6), WHITE, coat if False else gold_lines(1)),
         E('A_cuff_' + s, (cx - 2.9, 12, -2.9), (cx + 2.9, 15, 2.9), WHITE, cuff), E('A_glove_' + s, (cx - 2.3, 8.5, -2.3), (cx + 2.3, 12.4, 2.3), BLACK, glove),
         E('A_pauldron_' + s, (cx - 3.6, 23, -3.6), (cx + 3.6, 26.4, 3.6), WHITE, feather, None, 0, .2)]
    return a
SPEAR_DIR = (-0.4, 0.86, -0.3)
R_ARM = point_down(arm_parts(1), (6, 22, 0), (1.0, -0.15, -0.75))
L_ARM = point_down(arm_parts(-1), (-6, 22, 0), (-0.45, 0.55, -0.7))      # hand up and forward-left
for p in (sk['B_rarm'], sk['B_larm']): pass
# open fingers on the thrown-out right hand (four small black fingerless-glove cubes + thumb), in the hanging frame then swung with the arm
fing = [E('B_fing%d' % k, (4.2 + k * 1.05 - 0.2, 6.0, -1.8), (5.0 + k * 1.05 - 0.2, 8.6, -.8), SKINC, None) for k in range(4)] + [E('B_thumb', (3.4, 7.2, -2.8), (4.2, 9.2, -1.8), SKINC, None, None, 0, 0, (0, 0, 25), (3.8, 9, -2))]
R_ARM += point_down(fing, (6, 22, 0), (1.0, -0.15, -0.75))
# hand position of the left arm (arm length 12 along its direction), spear passes through it
d = (-0.45, 0.55, -0.7); n = math.sqrt(sum(v * v for v in d)); H = tuple((-6) + 0 + (d[0] / n) * 12 if i == 0 else ((22 + d[1] / n * 12) if i == 1 else d[2] / n * 12) for i in range(3))
jade_m = JADE
SP = [E('W_shaft', (-.9, -14, -.9), (.9, 36, .9), JADE_D, strand(JADE_D)), E('W_grip', (-1.2, -3, -1.2), (1.2, 7, 1.2), WHITE, None, GOLD)] + \
     [E('W_ring%d' % k, (-1.5, y, -1.5), (1.5, y + 1.2, 1.5), GOLD, None) for k, y in enumerate((-8, 12, 26))] + \
     [E('W_butt', (-1.4, -17, -1.4), (1.4, -14, 1.4), GOLD), E('W_buttgem', (-.8, -19, -.8), (.8, -17, .8), JADE_L),
      E('W_socket', (-1.6, 36, -1.6), (1.6, 39, 1.6), GOLD), E('W_bladeA', (-2.4, 39, -.5), (2.4, 46, .5), JADE_L, strand(JADE_L)), E('W_bladeB', (-.5, 39, -2.4), (.5, 46, 2.4), JADE_L, strand(JADE_L)),
      E('W_bladeC', (-1.6, 46, -.4), (1.6, 51, .4), JADE_L, strand(JADE_L)), E('W_bladeD', (-.4, 46, -1.6), (.4, 51, 1.6), JADE_L, strand(JADE_L)), E('W_tip', (-.8, 51, -.3), (.8, 55, .3), WHITE, None),
      E('W_wingL', (-4.4, 37, -.4), (-1.6, 43, .4), GOLD, None, None, 0, 0, (0, 0, 28), (-1.6, 37, 0)), E('W_wingR', (1.6, 37, -.4), (4.4, 43, .4), GOLD, None, None, 0, 0, (0, 0, -28), (1.6, 37, 0)),
      E('W_tassel', (-.5, 6, -1.8), (.5, 14, -1.1), JADE, strand(JADE), None, 0, 0, (0, 0, 10), (0, 6, -1.5))]
SP = aim(SP, (0, 0, 0), [], (0, 1, 0), SPEAR_DIR)
SP = translate(SP, H)
CAPE = [E('A_scarf', (-5.2, 18, 2.7), (5.2, 25, 3.7), JADE, ragged(3, 2, GOLD), None, 0, 0, (-6, 0, 0), (0, 24, 3)), E('A_cape', (-4.4, 4, 3.8), (4.4, 24, 4.6), JADE, ragged(8, 5, GOLD), None, 0, 0, (-22, 0, 0), (0, 24, 3.8))]
CAPE += [E('A_capelining', (-4.2, 6, 3.6), (4.2, 23.6, 3.9), WHITE, ragged(6, 7), None, 0, 0, (-22, 0, 0), (0, 24, 3.8))]
upper = UP + UPA + HEAD_A + PONY + FEATH + R_ARM + L_ARM + SP + CAPE + lock(1) + lock(-1)
upper = rot_group(upper, (0, 12, 0), (-16, 0, 0))
LEAVES = [E('W_leaf%d' % n, (x, y, z), (x + 1.6, y + .4, z + 1.2), JADE_L, strand(JADE_L), None, 0, 0, (n * 40, n * 55, n * 30), (x + .8, y + .2, z + .6)) for n, (x, y, z) in enumerate([(-14, 6, -6), (10, 2, 8), (-8, 28, 12), (14, 24, 6), (-18, 18, -2), (6, 36, -10), (-4, 2, 9), (16, 10, -8), (-10, 40, 4)])]
parts = upper + R_LEG + L_LEG + LEAVES
if __name__ == '__main__': save2('gale_lancer_v3', parts, skin, 384)

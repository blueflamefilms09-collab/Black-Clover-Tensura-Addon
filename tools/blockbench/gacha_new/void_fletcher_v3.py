"""Void Fletcher v3 (ART-1): human elf archer (player skin: violet eyes, white fringe over one eye, pointed ears), hooded black/purple cloak with gold star trim, gold-chain halter dress, thigh boots, bracers, big pauldron. Signature pose from the card: drawing a bow in a lunge, 3/4 view aiming right.
The 'arrow' is a MAGIC EFFECT, not a stick: a void-star flare + rune ring + light streak in front of the bow. Bow is a recurve with curved limbs (hero version in Blender).
B_ body, A_ armour, W_ weapon/effect. Run: python3 tools/blockbench/gacha_new/void_fletcher_v3.py"""
import os, sys, math
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, '..'))
from gacha_art1 import *
from gacha_art1 import _face_origin
BLK, BLK2, PUR, PUR_L, VIO, GOLD, HAIR, SKINC = (24, 20, 34), (40, 30, 56), (112, 52, 176), (176, 96, 244), (214, 150, 255), (226, 184, 96), (228, 224, 242), (242, 224, 230)
def face(im, ox, oy):
    for j in range(2, 8):
        for i in range(8): im.putpixel((ox + i, oy + j), SKINC + (255,))
    for j in range(0, 6): im.putpixel((ox + 0, oy + j), shade(HAIR, .9) + (255,)); im.putpixel((ox + 7, oy + j), shade(HAIR, .85) + (255,))
    for i in range(0, 4): im.putpixel((ox + i, oy + 2), shade(HAIR, .95) + (255,))                    # fringe sweeping over her left eye
    for i in (1, 2): im.putpixel((ox + i, oy + 3), shade(HAIR, .9) + (255,)); im.putpixel((ox + i, oy + 4), shade(HAIR, .8) + (255,))
    im.putpixel((ox + 5, oy + 4), (180, 60, 255, 255)); im.putpixel((ox + 6, oy + 4), (250, 250, 250, 255)); im.putpixel((ox + 5, oy + 3), (60, 40, 90, 255)); im.putpixel((ox + 6, oy + 3), (60, 40, 90, 255))
    im.putpixel((ox + 3, oy + 5), (224, 190, 190, 255)); im.putpixel((ox + 4, oy + 5), (224, 190, 190, 255))
    im.putpixel((ox + 3, oy + 6), (150, 60, 130, 255)); im.putpixel((ox + 4, oy + 6), (150, 60, 130, 255))
def hairhat(im):
    for f, rows in (('top', 8), ('back', 8), ('right', 6), ('left', 6), ('front', 2)):
        x0, y0 = _face_origin('hat', f)
        for j in range(rows):
            for i in range(8):
                if f == 'front' and not (j < 2): continue
                if f in ('left', 'right') and j > 2 and i < 6: continue
                im.putpixel((x0 + i, y0 + j), shade(HAIR, .85 + .2 * hsh(i, j, 5)) + (255,))
skin = skin64(skin=SKINC, shirt=BLK, pants=BLK, hair=HAIR, eye=(180, 60, 255), face=face, hat_fn=hairhat)
def goldline(f, i, j, fw, fh):
    if f in ('front', 'back') and (i + j * 2) % 7 == 0: return GOLD
    return None
def hood(f, i, j, fw, fh):
    if f == 'front':
        if 1 <= i <= fw - 2 and 3 <= j <= fh - 3: return 'CUT'
        if j == 2 and 1 <= i <= fw - 2: return GOLD
    if f in ('left', 'right') and j >= 3 and i >= fw - 3: return 'CUT'
    if f == 'bottom': return 'CUT'
    if (i * 3 + j * 5) % 11 == 0 and f != 'top': return VIO
    return None
def dress(f, i, j, fw, fh):
    if f == 'front':
        if i in (fw // 2 - 1, fw // 2) and j > 2: return GOLD
        if j == 0: return GOLD
        if (i + j) % 6 == 0 and j > 2: return GOLD         # chain lattice
    return None
def skirt(f, i, j, fw, fh):
    r = fh - 1 - j
    if r == 0: return GOLD
    if r < 3 and hsh(i, j, 3) < .35: return 'CUT'
    if f in ('front', 'back') and (i + j) % 6 == 0: return VIO
    return PUR if (i // 2 + j // 2) % 2 == 0 else (84, 40, 140)
def cloakp(f, i, j, fw, fh):
    r = fh - 1 - j
    if f in ('front', 'back', 'left', 'right') and r < 5 and hsh(i, j, 7) < .5 * (5 - r) / 5: return 'CUT'
    if r == 5 or r == 6: return PUR
    if (i * 5 + j * 3) % 13 == 0: return VIO
    return None
def pauld(f, i, j, fw, fh): return GOLD if (j == 0 or i in (0, fw - 1) or j == fh - 1) else (VIO if (i + j) % 5 == 0 else None)
def bootp(f, i, j, fw, fh):
    if f in ('front', 'back') and (i + j) % 4 == 0 and j < fh - 1: return GOLD
    if j == 0: return GOLD
    return None
def tipcut(f, i, j, fw, fh): return None
def starp(f, i, j, fw, fh): return (255, 255, 255) if (i + j) % 2 == 0 else VIO
def beam(f, i, j, fw, fh): return (255, 255, 255) if j % 3 == 0 else VIO
def ring(f, i, j, fw, fh): return VIO if (i + j) % 2 == 0 else (255, 255, 255)
def strand(base):
    def p(f, i, j, fw, fh): return shade(base, .82 + .25 * hsh(i, j // 2, 3))
    return p
def bowp(f, i, j, fw, fh): return GOLD if (i == 0 or (i + j) % 6 == 0) else BLK2

BODY = player_parts(); sk = {p[0]: p for p in BODY}
def leg(side, thigh, shin):
    cx = 2 * side; s = 'r' if side == 1 else 'l'
    th = [E('B_thigh_' + s, (cx - 2, 6, -2), (cx + 2, 12, 2), SKINC, None), E('A_short_' + s, (cx - 2.4, 8.5, -2.4), (cx + 2.4, 12, 2.4), BLK, None, GOLD),
          E('A_bootthigh_' + s, (cx - 2.7, 5, -2.7), (cx + 2.7, 9, 2.7), BLK2, bootp), E('A_garter_' + s, (cx - 2.9, 9.4, -2.9), (cx + 2.9, 10.4, 2.9), GOLD, None)]
    sh = [E('B_shin_' + s, (cx - 1.9, 0, -1.9), (cx + 1.9, 6, 1.9), SKINC, None), E('A_bootcalf_' + s, (cx - 2.5, 1.5, -2.5), (cx + 2.5, 6.2, 2.5), BLK2, bootp),
          E('A_bootfoot_' + s, (cx - 2.3, 0, -5.2), (cx + 2.3, 1.8, 2), BLK, bootp), E('A_boottoe_' + s, (cx - 1.9, 0, -6.4), (cx + 1.9, 1.2, -5), GOLD, None), E('A_bootheel_' + s, (cx - 2, -1.6, .5), (cx + 2, .4, 2), GOLD, None),
          E('A_bootspike_' + s, (cx - .5, 5, -3.4), (cx + .5, 9, -2.6), GOLD, None, None, 0, 0, (-14, 0, 0), (cx, 5, -3))]
    return bone_chain([th, sh], [(cx, 12, 0), (cx, 6, 0)], [thigh, shin])
L_LEG = leg(-1, (46, 0, -6), (-52, 0, 0))     # front leg: knee forward, shin down
R_LEG = leg(1, (-28, 0, 10), (-14, 0, 0))     # back leg
UP = [sk['B_head'], sk['B_hat'], sk['B_body']]
UPA = [E('A_hood', (-4.7, 23.3, -4.7), (4.7, 32.9, 4.7), BLK, hood), E('A_hood_peak', (-3, 30, 3.4), (3, 33.5, 8.5), BLK, tipcut, None, 0, 0, (30, 0, 0), (0, 32, 3.6)), E('A_hood_trim', (-4.9, 31, -4.9), (4.9, 32, 4.9), GOLD),
       E('A_dress', (-4.6, 11.8, -2.7), (4.6, 24.3, 2.7), BLK, dress), E('A_halter', (-3.4, 20, -3), (3.4, 24.6, 3), BLK2, goldline),
       E('A_belt', (-4.8, 11.4, -3), (4.8, 13, 3), GOLD, None, BLK), E('A_skirt_f', (-5, 7.5, -3.8), (4, 12.4, -1.5), PUR, skirt, None, 0, 0, (0, 0, -6), (0, 12, 0)),
       E('A_skirt_b', (-5.5, 6, 1.6), (5.5, 12.4, 4), BLK, skirt), E('A_skirt_s', (-6, 8, -3), (-3.5, 12.4, 3), PUR_L, skirt), E('A_skirt_s2', (3.6, 9, -3), (6, 12.4, 3), BLK2, skirt),
       E('A_cloak', (-6, 4, 3.4), (6, 25, 5), BLK2, cloakp, None, 0, 0, (-18, 0, 0), (0, 25, 3.5)), E('A_cloak2', (-8.4, 2, 3.8), (8.4, 22, 4.4), BLK, cloakp, None, 0, 0, (-26, 0, 0), (0, 25, 3.5)),
       E('A_collar', (-5.2, 23.6, -3.3), (5.2, 26.4, 3.3), BLK, pauld), E('A_pauld_l', (-10, 23.4, -4.2), (-3.8, 28.4, 4.2), BLK2, pauld), E('A_pauld_l2', (-9.2, 28, -3), (-5, 31.2, 3), GOLD, None)]
for k in range(7): UPA.append(E('A_chain%d' % k, (-3 + k * .9 - .3, 21 - 1.4 * abs(k - 3) * .8, -3.3), (-3 + k * .9 + .3, 22.4 - 1.4 * abs(k - 3) * .8, -2.8), GOLD, None))
EARS = [E('B_ear_l', (-5.8, 27.5, -.8), (-3.8, 29.2, .8), SKINC, None, None, 0, 0, (0, 14, 28), (-4.2, 28, 0)), E('B_ear_r', (3.8, 27.5, -.8), (5.8, 29.2, .8), SKINC, None, None, 0, 0, (0, -14, -28), (4.2, 28, 0))]
# long white hair streaming back (4 curved chains) - the card's windswept hair
def hairchain(xo, w0, rots, tint, nm):
    wd = [w0, w0 * .92, w0 * .8, w0 * .66, w0 * .5, w0 * .35]; segs = []; joints = []; y = 29
    for k, w in enumerate(wd):
        L = 5.4 - .2 * k; segs.append([E('A_%s%d' % (nm, k), (xo - w, y - L, 4.2), (xo + w, y, 4.2 + w * 1.1), tint[k % len(tint)], strand(tint[k % len(tint)]))]); joints.append((xo, y, 4.6)); y -= L
    return bone_chain(segs, joints, rots)
HAIRS = hairchain(0, 3.2, [(-58, 0, 0), (22, 0, 8), (18, 0, -10), (18, 0, 12), (16, 0, -12), (14, 0, 10)], [HAIR, (206, 196, 240)], 'hr') + \
        hairchain(-2.2, 1.6, [(-52, 0, -14), (24, 0, -10), (20, 0, 12), (18, 0, -12), (16, 0, 10), (14, 0, -8)], [(206, 196, 240), HAIR], 'hs') + \
        hairchain(2.4, 1.5, [(-50, 0, 16), (22, 0, 10), (18, 0, -12), (18, 0, 14), (14, 0, -10)], [HAIR, (206, 196, 240)], 'ht')
# bow arm (left, -x): straight out to the target; hand holds the grip
SH_L = (-6, 22, 0); dirL = (0.0, 0.08, -1.0)
AL = point_down([sk['B_larm'], E('A_sleeve_l', (-8.6, 12.4, -2.7), (-3.4, 21, 2.7), BLK2, goldline), E('A_cuff_l', (-8.9, 10.6, -2.9), (-3.1, 12.6, 2.9), GOLD, None), E('A_glove_l', (-8.4, 8.6, -2.5), (-3.6, 11, 2.5), BLK, None)], SH_L, dirL)
HL = (-6 + dirL[0] * 12, 22 + dirL[1] * 12, dirL[2] * 12)
# draw arm (right, +x): 2 free bones so the hand reaches the cheek anchor
S_R = (6, 22, 0); H_R = (4.2, 27.2, -5.6)
d = [H_R[i] - S_R[i] for i in range(3)]; dl = math.sqrt(sum(v * v for v in d)); mid = [S_R[i] + d[i] / 2 for i in range(3)]
h = math.sqrt(max(0.1, 36 - (dl / 2) ** 2)); u = [d[i] / dl for i in range(3)]
out = [1, .15, .85]; dot = sum(out[i] * u[i] for i in range(3)); pp = [out[i] - dot * u[i] for i in range(3)]; pn = math.sqrt(sum(v * v for v in pp)); pp = [v / pn for v in pp]
EL = [mid[i] + pp[i] * h for i in range(3)]
def bone_between(a, b, w, name, col, prefix='B_', inf=0, pat=None):
    dv = [b[i] - a[i] for i in range(3)]; L = math.sqrt(sum(v * v for v in dv))
    part = [E(prefix + name, (a[0] - w, a[1] - L, a[2] - w), (a[0] + w, a[1], a[2] + w), col, pat, None, 0, inf)]
    return aim(part, a, [], (0, -1, 0), dv)
AR = bone_between(S_R, EL, 2, 'uparm_r', SKINC) + bone_between(S_R, EL, 2.5, 'sleeve_up_r', BLK2, 'A_', 0, goldline) + bone_between(EL, H_R, 2, 'forearm_r', SKINC) + bone_between(EL, H_R, 2.5, 'bracer_r', BLK2, 'A_', 0, goldline) + \
     [E('B_hand_r', (H_R[0] - 1.8, H_R[1] - 1.8, H_R[2] - 1.8), (H_R[0] + 1.8, H_R[1] + 1.8, H_R[2] + 1.8), SKINC, None), E('A_glove_r', (H_R[0] - 2.1, H_R[1] - 2.1, H_R[2] - 2.1), (H_R[0] + 2.1, H_R[1] + 2.1, H_R[2] + 2.1), BLK, None), E('A_pauld_r', (3.8, 23.4, -4), (10, 27.6, 4), BLK2, pauld)]
# bow: recurve, grip at the left hand, limbs curve toward the archer (+z at the tips); string to the nock at the right hand
def limb(sign, nm):
    segs = []; joints = []; y = 0
    for k in range(6):
        L = 4.1; w = 1.3 - .1 * k
        a, b = (y, y + L) if sign > 0 else (y - L, y)
        segs.append([E('W_%s%d' % (nm, k), (-w * .8, a, -w), (w * .8, b, w), BLK2, bowp)]); joints.append((0, y, 0)); y += sign * L
    return bone_chain(segs, joints, [(sign * 6, 0, 0)] * 6)
BOW = limb(1, 'limbU') + limb(-1, 'limbL') + [E('W_grip', (-1.7, -3.5, -1.8), (1.7, 3.5, 1.8), GOLD, None, BLK), E('W_riser_f', (-1, -6, -2.4), (1, 6, -1.4), GOLD, None)]

BOW = [b for b in BOW]
# tips (gold hooks)
BOW += [E('W_tipU', (-.6, 24.4, 3.2), (.6, 27.6, 4.2), GOLD, None, None, 0, 0, (-34, 0, 0), (0, 24.4, 3.2)), E('W_tipL', (-.6, -27.6, 3.2), (.6, -24.4, 4.2), GOLD, None, None, 0, 0, (34, 0, 0), (0, -24.4, 3.2))]
BOW = translate(BOW, (HL[0], HL[1] + 0.5, HL[2] - 0.5))
# the string: two thin glowing rods from the limb tips to the nock at the drawing hand
def rod(a, b, w, name, col, pat=None):
    dv = [b[i] - a[i] for i in range(3)]; L = math.sqrt(sum(v * v for v in dv))
    return aim([E(name, (a[0] - w, a[1], a[2] - w), (a[0] + w, a[1] + L, a[2] + w), col, pat)], a, [], (0, 1, 0), dv)
tU = (HL[0], HL[1] + 0.5 + 25.8, HL[2] - 0.5 + 3.8); tL = (HL[0], HL[1] + 0.5 - 25.8, HL[2] - 0.5 + 3.8); NOCK = (H_R[0] - 0.6, H_R[1] - 0.3, H_R[2] - 1.0)
STRING = rod(tU, NOCK, .35, 'W_stringU', VIO, beam) + rod(NOCK, tL, .35, 'W_stringL', VIO, beam)
# MAGIC ARROW = effect: void star + rune ring + beam streak ahead of the nock along the aim (-z)
SZ = -22
FX = [E('W_starA', (NOCK[0] - 9, NOCK[1] - .6, SZ - .3), (NOCK[0] + 9, NOCK[1] + .6, SZ + .3), VIO, starp), E('W_starB', (NOCK[0] - .6, NOCK[1] - 9, SZ - .3), (NOCK[0] + .6, NOCK[1] + 9, SZ + .3), VIO, starp),
      E('W_starC', (NOCK[0] - 4.5, NOCK[1] - 4.5, SZ - .3), (NOCK[0] + 4.5, NOCK[1] + 4.5, SZ + .3), (255, 255, 255), starp, None, 0, 0, (0, 0, 45), (NOCK[0], NOCK[1], SZ)),
      E('W_core', (NOCK[0] - 1.6, NOCK[1] - 1.6, SZ - 1.6), (NOCK[0] + 1.6, NOCK[1] + 1.6, SZ + 1.6), (255, 255, 255), starp),
      E('W_beam', (NOCK[0] - .5, NOCK[1] - .5, SZ), (NOCK[0] + .5, NOCK[1] + .5, NOCK[2] - 0.5), VIO, beam), E('W_beam2', (NOCK[0] - 1.4, NOCK[1] - .15, SZ + 2), (NOCK[0] + 1.4, NOCK[1] + .15, NOCK[2] - 3), PUR_L, beam)]
for k in range(12):          # rune ring around the aim axis, a little behind the star
    a = k * 30; ar = math.radians(a); r = 7.5
    FX.append(E('W_ring%d' % k, (NOCK[0] + r * math.cos(ar) - 1, NOCK[1] + r * math.sin(ar) - 1, SZ + 8 - .4), (NOCK[0] + r * math.cos(ar) + 1, NOCK[1] + r * math.sin(ar) + 1, SZ + 8 + .4), VIO if k % 2 else GOLD, ring))
for k in range(5): FX.append(E('W_streak%d' % k, (NOCK[0] + (k - 2) * 2.4 - .25, NOCK[1] + ((k * 7) % 5 - 2) * 1.6, SZ + 12 + k * 3), (NOCK[0] + (k - 2) * 2.4 + .25, NOCK[1] + ((k * 7) % 5 - 2) * 1.6 + .5, SZ + 20 + k * 3), VIO, beam))
upper = UP + UPA + EARS + HAIRS + AL + AR + BOW + STRING + FX
whole = rot_group(upper + L_LEG + R_LEG, (0, 0, 0), (0, 42, 0))
SP = [E('W_spark%d' % n, (x, y, z), (x + 1.2, y + 1.2, z + 1.2), VIO if n % 2 else GOLD, starp, None, 0, 0, (n * 30, n * 40, 12), (x + .6, y + .6, z + .6)) for n, (x, y, z) in enumerate([(-24, 6, -14), (-20, 34, 6), (-34, 22, -22), (6, 44, -10), (14, 8, 18), (-12, 50, 4), (-40, 30, -8)])]
parts = whole + SP
if __name__ == '__main__': save2('void_fletcher_v3', parts, skin, 384)

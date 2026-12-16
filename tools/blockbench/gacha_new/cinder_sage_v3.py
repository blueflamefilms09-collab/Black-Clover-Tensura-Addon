"""Cinder Sage v3 (ART-1): human old sage (player skin, white hair + beard) in an Iron's-Spells-style layered pyromancer coat: hooded charcoal coat with ragged ember hem, crimson mantle + gold-trimmed pauldrons, belt with lantern and book.
Signature pose from the card: standing, right hand leaning on the gnarled ember staff, left arm thrown out with an open palm. B_ = body, A_ = armour, W_ = weapon.
Run: python3 tools/blockbench/gacha_new/cinder_sage_v3.py"""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, '..'))
from gacha_art1 import *
CHAR, CHAR_D, RED, REDD, GOLD, WHITE, GREY = (50, 46, 56), (30, 27, 36), (156, 36, 34), (98, 24, 28), (218, 172, 84), (238, 238, 246), (190, 190, 204)
EMB = [(255, 228, 120), (255, 160, 50), (232, 84, 30), (150, 40, 24)]
def beardface(im, ox, oy):
    for j in range(5, 8):
        for i in range(1, 7):
            if j == 5 and i in (3, 4): continue
            im.putpixel((ox + i, oy + j), (shade(WHITE, .95 - .06 * (j - 5)) + (255,)))
    for i in (3, 4): im.putpixel((ox + i, oy + 6), (150, 70, 70, 255))
    for i in (1, 2, 5, 6): im.putpixel((ox + i, oy + 2), (170, 170, 180, 255))     # grey brow
    for i, c in ((1, (250, 250, 250)), (2, (255, 170, 40)), (5, (255, 170, 40)), (6, (250, 250, 250))): im.putpixel((ox + i, oy + 4), c + (255,))   # amber eyes
def hairhat(im):
    for f, rows in (('top', 8), ('back', 8), ('right', 8), ('left', 8), ('front', 2)):
        x0, y0 = _face_origin('hat', f)
        for j in range(rows):
            for i in range(8):
                if f in ('right', 'left') and j > 3 and i < 5: continue
                if f == 'front' and not (i < 1 or i > 6 or j < 2): continue
                im.putpixel((x0 + i, y0 + j), shade(WHITE, .88 + .18 * hsh(i, j, 7)) + (255,))
from gacha_art1 import _face_origin
skin = skin64(skin=(222, 176, 146), shirt=(86, 50, 58), pants=(40, 36, 46), hair=(236, 236, 244), eye=(255, 170, 40), face=beardface, hat_fn=hairhat, boots=(28, 24, 30))

def hood(f, i, j, fw, fh):
    if f == 'front':
        if 1 <= i <= fw - 2 and 3 <= j <= fh - 3: return 'CUT'
        if j == 2 and 1 <= i <= fw - 2: return GOLD
        if i in (0, fw - 1): return CHAR_D
    if f in ('left', 'right') and j >= 3 and i >= fw - 3: return 'CUT'
    if f == 'bottom': return 'CUT'
    if j == fh - 1: return RED
    return None
def coat_up(f, i, j, fw, fh):
    if f == 'front':
        if i in (fw // 2 - 1, fw // 2): return REDD
        if i in (fw // 2 - 2, fw // 2 + 1): return GOLD
        if j in (fh - 1,) : return GOLD
    if f == 'back' and j % 5 == 2 and hsh(i, j, 2) > .8: return (255, 120, 40)
    return None
def skirt(f, i, j, fw, fh):
    if f == 'front' and i in (fw // 2 - 1, fw // 2): return (84, 70, 112)       # open slit shows the grey-violet inner robe
    if f == 'front' and i in (fw // 2 - 2, fw // 2 + 1): return GOLD
    r = fh - 1 - j
    if f in ('front', 'back', 'left', 'right') and r < 4:
        if r < 2 and hsh(i, j, 4) < .38 * (2 - r) * .8: return 'CUT'
        return EMB[min(3, 3 - r)] if r < 3 else EMB[3]
    if (i * 7 + j * 3) % 17 == 0 and hsh(i, j, 8) > .3 and f in ('front', 'back'): return (255, 120, 40)         # ember cracks
    return None
def sleeve(f, i, j, fw, fh):
    r = fh - 1 - j
    if r == 0: return EMB[1]
    if r == 1: return GOLD
    if r < 3 and hsh(i, j, 9) < .3: return 'CUT'
    return None
def mantle(f, i, j, fw, fh):
    if f == 'bottom': return REDD
    if j == fh - 1: return GOLD
    if j >= fh - 2 and hsh(i, j, 3) < .4: return 'CUT'
    return None
def paul(f, i, j, fw, fh):
    if j == 0 or i in (0, fw - 1): return GOLD
    if f == 'top' and (i + j) % 4 == 0: return (255, 120, 40)
    return None
def white(f, i, j, fw, fh):
    return shade(WHITE, .85 + .2 * hsh(i // 1, j // 2, 3)) if hsh(i, j, 5) > .15 else GREY
def beardp(f, i, j, fw, fh):
    if j >= fh - 2 and hsh(i, j, 3) < .5 and f != 'top': return 'CUT'
    return white(f, i, j, fw, fh)
def wood(f, i, j, fw, fh):
    if hsh(i, j // 3, 11) > .82: return (255, 120, 40)        # glowing cracks
    return shade((46, 36, 40), .85 + .3 * hsh(i, j // 2, 2))
def prong(f, i, j, fw, fh): return EMB[min(3, j * 4 // fh)] if f not in ('top',) else EMB[0]
def book(f, i, j, fw, fh): return GOLD if (i == 0 or j == 0 or i == fw - 1) and f == 'front' else (RED if f != 'left' else (226, 204, 160))
def glow(f, i, j, fw, fh): return EMB[0] if (i + j) % 2 == 0 else EMB[1]

BODY = player_parts()
BODY = [b for b in BODY]
ARM = [E('A_hood', (-4.7, 23.3, -4.7), (4.7, 32.9, 4.7), CHAR, hood), E('A_hood_peak', (-3, 30, 3.4), (3, 33.5, 8.5), CHAR, ragged(2, 3), None, 0, 0, (32, 0, 0), (0, 32, 3.6)),
       E('A_hood_lining', (-3.4, 25, 3.6), (3.4, 32, 5.4), RED),
       E('A_coat_up', (-4.7, 11.6, -2.8), (4.7, 24.3, 2.8), CHAR, coat_up), E('A_skirt', (-5.8, 0.8, -3.6), (5.8, 12.2, 3.6), CHAR, skirt),
       E('A_skirt_back', (-6.4, 0.4, 3.4), (6.4, 12, 5), CHAR_D, skirt), E('A_belt', (-4.9, 11.2, -3), (4.9, 13.4, 3), (80, 54, 40), None, GOLD), E('A_buckle', (-1.2, 11.6, -3.4), (1.2, 13, -3), GOLD),
       E('A_mantle', (-6.8, 21, -3.8), (6.8, 25.3, 3.8), RED, mantle), E('A_collar', (-5.4, 23.8, -3.3), (5.4, 26.4, 3.3), REDD, mantle),
       E('A_cape', (-5.5, 4, 3.9), (5.5, 23, 4.9), RED, ragged(5, 5, EMB[2]), None, 0, 0, (4, 0, 0), (0, 23, 4)),
       E('A_lantern', (-8.2, 10.5, -2.4), (-6.2, 13.8, -0.4), GOLD, glow if False else None), E('A_lantern_core', (-7.9, 10.9, -2.1), (-6.5, 13, -0.7), EMB[1], glow),
       E('A_book', (6.2, 8.5, -1.6), (9.6, 13.5, 1.6), RED, book), E('A_tassel', (4.4, 7, -3.2), (5.4, 11.5, -2.6), RED, ragged(3, 2)),
       E('A_beard', (-2.7, 19.6, -5.2), (2.7, 24.6, -3.9), WHITE, beardp), E('A_beard_tip', (-1.5, 15.8, -5.2), (1.5, 20, -4.2), GREY, beardp),
       E('A_hair_back', (-4.5, 17, 3.8), (4.5, 31.5, 5.0), WHITE, white), E('A_hair_l', (-5.4, 18, -3), (-4.2, 30.5, 3.6), WHITE, white), E('A_hair_r', (4.2, 18, -3), (5.4, 30.5, 3.6), WHITE, white)]
# pauldrons stay on the body (not on the swinging arms) as stiff gold-edged plates
ARM += [E('A_paul_r', (4.1, 23.2, -3.4), (9.2, 26.2, 3.4), CHAR_D, paul), E('A_paul_l', (-9.2, 23.2, -3.4), (-4.1, 26.2, 3.4), CHAR_D, paul)]
def arm_set(side):
    cx = 6 * side
    return [E('A_sleeve_' + ('r' if side == 1 else 'l'), (cx - 3, 9.6, -3), (cx + 3, 23.8, 3), CHAR, sleeve), E('A_cuff_' + ('r' if side == 1 else 'l'), (cx - 2.6, 9.2, -2.6), (cx + 2.6, 11.2, 2.6), GOLD)]
sh_r, sh_l = (6, 23, 0), (-6, 23, 0)
# right (+x) arm: leans toward the staff; hand at (9.5, 14, -7)
d_r = (9.5 - 6, 14 - 23, -7 - 0)
R_ARM = point_down([b for b in BODY if b[0] == 'B_rarm'] + arm_set(1), sh_r, d_r)
# left (-x) arm: thrown out forward-left, palm up (hand ahead of the body)
L_ARM = point_down([b for b in BODY if b[0] == 'B_larm'] + arm_set(-1), sh_l, (-5, -3.5, -11))
fingers = []
tip = (-6 - 5 * 12 / 12.4 * .4, 0, 0)
BODY = [b for b in BODY if b[0] not in ('B_rarm', 'B_larm')]
# open palm: fingers fanned from the hand end, in the arm's frame (hanging) then swung with the arm
hand = [E('B_palm', (-8.1, 8.2, -2.2), (-3.9, 10.8, 2.2), (222, 176, 146), None)] + [E('B_finger%d' % k, (-8 + k * 1.15, 5.6, -1.9 + 0.2 * k), (-7.2 + k * 1.15, 8.3, -0.9 + 0.2 * k), (222, 176, 146)) for k in range(4)] + [E('B_thumb', (-4.2, 6.5, -3.4), (-3.5, 9.2, -1.5), (222, 176, 146), None, None, 0, 0, (0, 0, -20), (-4, 8, -2))]
L_ARM += point_down(hand, sh_l, (-5, -3.5, -11))
# ---- staff in the right hand: gnarled black shaft in three bent segments, knots, crown of 6 forked prongs, ember core
SX, SZ = 9.5, -7.5
STAFF = [E('W_shaft_a', (SX - 1, 0, SZ - 1), (SX + 1, 16, SZ + 1), (46, 36, 40), wood), E('W_shaft_b', (SX - 1.1, 15, SZ - 1.1), (SX + 1.1, 31, SZ + 1.1), (46, 36, 40), wood, None, 0, 0, (0, 0, 4), (SX, 15, SZ)),
         E('W_shaft_c', (SX - 1, 30, SZ - 1), (SX + 1, 42, SZ + 1), (46, 36, 40), wood, None, 0, 0, (0, 0, -5), (SX, 30, SZ)),
         E('W_knot1', (SX - 1.6, 12, SZ - 1.6), (SX + 1.6, 14.5, SZ + 1.6), CHAR_D, wood), E('W_knot2', (SX - 1.6, 28, SZ - 1.6), (SX + 1.6, 30.5, SZ + 1.6), CHAR_D, wood),
         E('W_twig', (SX + 1, 24, SZ - .5), (SX + 4, 25.2, SZ + .5), (46, 36, 40), wood, None, 0, 0, (0, 0, 35), (SX + 1, 24, SZ)),
         E('W_grip', (SX - 1.4, 12.5, SZ - 1.4), (SX + 1.4, 16.5, SZ + 1.4), RED, None, GOLD),
         E('W_ring', (SX - 3.2, 41, SZ - 3.2), (SX + 3.2, 42.6, SZ + 3.2), GOLD), E('W_core', (SX - 2, 42.6, SZ - 2), (SX + 2, 46.6, SZ + 2), EMB[0], glow)]
import math
for k in range(6):
    a = k * 60; ar = math.radians(a)
    STAFF.append(E('W_prong%d' % k, (SX - .7, 42.4, SZ - .7), (SX + .7, 52, SZ + .7), (46, 36, 40), wood, None, 0, 0, (30 * math.sin(ar) * 1, 0, -30 * math.cos(ar)), (SX, 42.4, SZ)))
    STAFF.append(E('W_flame%d' % k, (SX - .9, 51, SZ - .9), (SX + .9, 54.2, SZ + .9), EMB[1], prong, None, 0, 0, (42 * math.sin(ar), 0, -42 * math.cos(ar)), (SX, 42.4, SZ)))
EMBERS = [E('W_ember%d' % n, (x, y, z), (x + 1.3, y + 1.3, z + 1.3), EMB[n % 2], glow, None, 0, 0, (n * 20, n * 33, 10), (x + .6, y + .6, z + .6))
          for n, (x, y, z) in enumerate([(-14, 8, -10), (12, 20, 8), (-12, 30, 6), (16, 38, -9), (-6, 40, -12), (6, 4, 10), (-16, 18, 4), (14, 6, -6)])]
parts = BODY + ARM + R_ARM + L_ARM + STAFF + EMBERS
if __name__ == '__main__': save2('cinder_sage_v3', parts, skin)

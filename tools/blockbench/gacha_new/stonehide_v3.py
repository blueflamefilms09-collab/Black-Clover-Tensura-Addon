"""Stonehide Brute v3 (ART-1): human body (bare skin cubes B_*) + armour (A_*) + weapons (W_*), posed in a guard stance: tower shield planted out to his right (viewer's left, arm visible behind it), stone club raised on his left.
Reuses the painters of stonehide.py. Run: python3 tools/blockbench/gacha_new/stonehide_v3.py -> tools/blockbench/gacha/stonehide_v3.bbmodel"""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, '..'))
from gacha_art1 import E, rot_group, save, mat, mv, aim
import stonehide as H
from stonehide import *  # painters + colours

def skinp(seed): return H.skin(seed)
BODY = []; ARM = []; WEP = []
for side in (1, -1):
    s = 'r' if side == 1 else 'l'
    X = lambda a, b: (min(-a * side, -b * side), max(-a * side, -b * side))
    def box(L, n, x0, x1, y0, y1, z0, z1, *a, **k):
        lo, hi = X(x0, x1); L.append(E(n + '_' + s, (lo, y0, z0), (hi, y1, z1), *a, **k))
    box(BODY, 'B_leg', 0.5, 10.5, 0, 22, -5, 5, SKIN, skinp(2))
    box(ARM, 'A_boot', 0.2, 11, 0, 8, -7, 6, LEATH_D, boot)
    box(ARM, 'A_cuff', 0, 11.2, 7.5, 11.5, -6.5, 6, FUR, fur(2 + side), None, 2)
    box(ARM, 'A_pant', 0.3, 10.7, 11, 22, -5.4, 5.4, PANTS)
    box(ARM, 'A_wrap1', 0.2, 10.8, 12, 14, -5.7, 5.7, (98, 64, 44), wrap); box(ARM, 'A_wrap2', 0.2, 10.8, 16, 18, -5.7, 5.7, (98, 64, 44), wrap)
    box(ARM, 'A_lstrap', 0, 11, 19, 22, -5.9, 5.9, LEATH_D, strap)
    box(ARM, 'A_pouch', 8, 14, 17, 24, -7.6, -5.6, LEATH, pouch)
BODY += [E('B_shorts', (-10.8, 17, -5.8), (10.8, 26, 5.8), (70, 52, 44), H.leather(3, False, (70, 52, 44))), E('B_torso', (-10, 22, -5.5), (10, 48, 5.5), SKIN, skinp(4)), E('B_neck', (-5.5, 48, -5), (5.5, 53, 5), SKIN, skinp(7)),
         E('B_head', (-7, 52, -7), (7, 66, 7), SKIN, head), E('B_hair', (-7, 52, -7), (7, 66, 7), HAIR, hair, None, 0, 0.6), E('B_jaw', (-6, 52, -8.4), (6, 55, -5), SKIN, jaw)]
ARM += [E('A_tabard', (-8, 10, -7.4), (8, 25, -6.4), KILT, tabard), E('A_tabard_side', (-14.5, 11, -4), (-10, 25, 4), (150, 108, 76), tabard, None, 0, 0, (0, 0, 10), (-12, 25, 0)),
        E('A_cape', (-10, 13, 6.4), (10, 40, 7.4), (170, 122, 82), cape), E('A_waist', (-10.5, 26, -5.9), (10.5, 35, 5.9), LEATH, waist),
        E('A_chest', (-13, 35, -6.5), (13, 48, 6.5), LEATH, vest), E('A_belt', (-11.5, 22, -6.4), (11.5, 26, 6.4), LEATH_D, rivets),
        E('A_buckle', (-3, 22.3, -7.4), (3, 25.7, -6.4), BRASS), E('A_beltgem', (-1, 23, -8), (1, 25, -7.2), GLOW, glowrock),
        E('A_stud1', (-9, 22.5, -7.4), (-5, 25.5, -6.4), STONE, chunk(1)), E('A_stud2', (5, 22.5, -7.4), (9, 25.5, -6.4), STONE, chunk(2)),
        E('A_plate_l', (2, 38, 6.5), (11, 46, 8.5), STONE, chunk(14), None, 0, 0, (0, 0, -6), (6, 42, 7)), E('A_plate_r', (-11, 38, 6.5), (-2, 46, 8.5), STONE, chunk(15), None, 0, 0, (0, 0, 6), (-6, 42, 7)),
        E('A_bstrap_a', (-9, 37, 6.9), (-8, 48, 7.7), LEATH_D, strap, None, 0, 0, (0, 0, -34), (0, 42, 7)), E('A_bstrap_b', (8, 37, 6.9), (9, 48, 7.7), LEATH_D, strap, None, 0, 0, (0, 0, 34), (0, 42, 7)),
        E('A_collar', (-15, 46, -8), (15, 50.5, 8), FUR, fur(1), None, 2)]

def arm(side, r1, r2, extra=()):
    """One posed arm: straight-down parts built at x=side*15, forearm group bent about the elbow by r2, whole arm swung about the shoulder by r1. extra = weapon parts built in the straight-down frame (they follow the forearm)."""
    s = 'r' if side == 1 else 'l'; cx = side * 15; ux = (cx - 4.5, cx + 4.5)
    sh = (cx, 44, 0); el = (cx, 33, 0)
    up = [E('B_arm_up_' + s, (ux[0], 33, -4.2), (ux[1], 44, 4.2), SKIN, skinp(8)),
          E('A_arm_up_' + s, (ux[0] - .5, 33, -5), (ux[1] + .5, 42, 5), STONE, stone(side + 1)),
          E('A_pauldron_' + s, (cx - 7, 43, -8), (cx + 7, 49, 8), STONE, stone(3 - side, glow=True)),
          E('A_pauld2_' + s, (cx - 5.5, 40, -7), (cx + 5.5, 43.5, 7), STONE, chunk(5 + side)),
          E('A_furshoulder_' + s, (cx - 6.5, 38.5, -6.3), (cx + 6.5, 41, 6.3), FUR, fur(4 + side), None, 2)]
    fore = [E('B_fore_' + s, (cx - 4, 22, -4), (cx + 4, 33, 4), SKIN, skinp(9)),
            E('A_fore_' + s, (cx - 4.7, 22.5, -4.7), (cx + 4.7, 32.5, 4.7), (168, 146, 124), forearm),
            E('A_bracer_' + s, (cx - 5.1, 25, -5.1), (cx + 5.1, 29, 5.1), LEATH, band),
            E('B_fist_' + s, (cx - 4.2, 15.5, -4.2), (cx + 4.2, 22, 4.2), SKIN, skinp(10)),
            E('A_knuckle_' + s, (cx - 4.8, 15, -4.8), (cx + 4.8, 19, 4.8), STONE, stone(7 + side))] + list(extra)
    fore = rot_group(fore, el, r2)
    return rot_group(up + fore, sh, r1)

# ---- shield arm (his right = +x, viewer's left): abducted, forearm brought forward; slab planted out in front/side
shield_local = lambda cx: [  # built relative to the fist in the straight-down frame: shield stands in front of the fist (-z), grip bar through the fist
    E('W_grip_bar', (cx - 9, 17, -2), (cx + 9, 20.5, 2), LEATH_D, H.strap)]
R_ARM = arm(1, (14, 0, 28), (88, 0, 0), shield_local(15))
# the shield itself is a rigid object: place it separately in the world so it stands upright, tilted a little, in front of the arm
SO = (33, 20, -17); SR = (0, 20, 0)
SHIELD = [E('W_shield', (23, 0, -21), (43, 44, -13), STONE, shield_face, None, 0, 0, SR, SO),
          E('W_shield_cap', (24, 44, -20.5), (35, 47.5, -14.5), STONE, chunk(41), None, 0, 0, SR, SO),
          E('W_shield_cap2', (37, 44, -19.5), (41.5, 47, -15.5), STONE_L, chunk(42), None, 0, 0, SR, SO),
          E('W_shield_rim_t', (22.4, 40, -21.6), (43.6, 43.5, -12.4), BRASS, H.band, None, 0, 0, SR, SO),
          E('W_shield_rim_b', (22.4, 2, -21.6), (43.6, 5.5, -12.4), BRASS, H.band, None, 0, 0, SR, SO),
          E('W_shield_boss', (30, 19, -22.8), (36, 27, -20.8), STONE_D, stone(6, glow=True), None, 0, 0, SR, SO)]
for n, (y0, y1) in enumerate([(10, 13), (22, 25), (33, 36)]): SHIELD.append(E('W_shield_strap%d' % n, (22.2, y0, -21.9), (43.8, y1, -12.1), LEATH_D, strap, None, 0, 0, SR, SO))
# ---- club arm (his left = -x): upper arm out, forearm raised; club in the fist head-up
cl = [E('W_club_handle', (-19.5, 2, -2.5), (-15.5, 40, 1.5), WOOD, wood), E('W_club_wrap', (-19.6, 16, -2.6), (-15.4, 22, 1.6), LEATH_D, wrap),
      E('W_club_pommel', (-19.8, 1, -2.8), (-15.2, 4, 1.8), LEATH_D, boot)]
CLUBHEAD = [E('W_club_core', (-24, 38, -7), (-11, 52, 6), STONE, stone(5)), E('W_knob_a', (-29, 39, -3.5), (-23, 45, 2.5), STONE_L, chunk(21)), E('W_knob_b', (-12, 41, -3.5), (-6, 47, 2.5), STONE, chunk(22)),
            E('W_knob_c', (-22, 51, -3.5), (-14, 57, 3.5), STONE_L, chunk(23)), E('W_knob_d', (-23, 36, -11), (-15, 43, -6), STONE, chunk(24)), E('W_knob_e', (-20, 43, 5.5), (-12, 50, 10.5), STONE, chunk(25)),
            E('W_club_gem', (-20, 44, -9), (-16, 48, -6.5), GLOW, glowrock)]
# club built straight, rotated so its head points up and out; the forearm group carries it
CH = ((-22, 0, -30), (75, 0, 0))
club = aim(cl + CLUBHEAD, (-17.5, 20, 0), [CH[0], CH[1]], (0, 1, 0), (-0.25, 1, -0.1))
L_ARM = arm(-1, CH[0], CH[1], club)
# floating rubble
DEBRIS = []
for n, (x, y, z, r) in enumerate([(-30, 10, -14, 18), (22, 6, 16, 34), (-30, 30, 9, 50), (20, 56, -15, 25), (-18, 62, 12, 60), (6, 3, -18, 40)]):
    DEBRIS.append(E('W_debris%d' % n, (x, y, z), (x + 3, y + 3, z + 3), STONE, chunk(50 + n), None, 0, 0, (r, r * 2, 20), (x + 1.5, y + 1.5, z + 1.5)))
parts = BODY + ARM + R_ARM + L_ARM + SHIELD + DEBRIS
if __name__ == '__main__': save('stonehide_v3', parts, 384)

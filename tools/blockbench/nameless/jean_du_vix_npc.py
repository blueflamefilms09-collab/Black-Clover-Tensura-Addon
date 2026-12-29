"""Jean du Vix (quest NPC for the Nameless island, v2 of the necromancer preview; the first version necromancer_npc.py stays). Built from the owner's reference pictures.
Preview only, not wired into the game (rule 18). nlib.Model cubes, a .bbmodel written by script (rule-15 fallback), rendered in the real web Blockbench.
Run: python3 tools/blockbench/nameless/jean_du_vix_npc.py OUTDIR   then   node tools/blockbench/nameless/shot.js OUTDIR/jobs.json"""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from nlib import Model, hsh, quad_count

SKIN, SKIN_D = (206, 200, 218), (176, 170, 192)
ROBE, ROBE_D, ROBE_L = (34, 38, 70), (20, 22, 44), (54, 60, 104)
GOLD, GOLD_D = (228, 176, 62), (170, 124, 40)
BONE, BONE_D, SOCK = (232, 226, 204), (176, 168, 146), (30, 26, 34)
HAIR, HAIR_D = (158, 178, 218), (116, 136, 182)
EYE, PURPLE, NAIL = (255, 150, 40), (196, 96, 255), (40, 34, 48)
WOOD, WOOD_D = (92, 76, 112), (60, 48, 76)

def cloth(c):
    def f(face, i, j, fw, fh):
        n = hsh(i, j, 5)
        return tuple(max(0, min(255, int(v * (0.84 + 0.3 * n)))) for v in c) if j % 6 else tuple(int(v * 0.78) for v in c)
    return f
def bone_p(face, i, j, fw, fh): return BONE_D if hsh(i, j, 9) > 0.8 else BONE
def skin_p(face, i, j, fw, fh): return SKIN_D if hsh(i, j, 3) > 0.94 else SKIN
def hair_p(face, i, j, fw, fh): return HAIR_D if (i + j * 2) % 5 == 0 else HAIR

def skull(m, name, bone, cx, cy, cz, s=1.0, yaw=0.0, rot=None, org=None):
    """a blocky skull (cranium, jaw, dark eye sockets) centred at cx,cy,cz; facing -z."""
    k = s
    m.cube(name + '_cran', bone, (cx - 2.6 * k, cy, cz - 2.4 * k), (cx + 2.6 * k, cy + 4.2 * k, cz + 2.6 * k), BONE, bone_p, rot=rot, org=org)
    m.cube(name + '_jaw', bone, (cx - 1.9 * k, cy - 1.8 * k, cz - 2.0 * k), (cx + 1.9 * k, cy, cz + 1.6 * k), BONE_D, bone_p, rot=rot, org=org)
    m.cube(name + '_eye_l', bone, (cx + 0.5 * k, cy + 1.3 * k, cz - 2.55 * k), (cx + 2.1 * k, cy + 2.8 * k, cz - 2.35 * k), SOCK, rot=rot, org=org)
    m.cube(name + '_eye_r', bone, (cx - 2.1 * k, cy + 1.3 * k, cz - 2.55 * k), (cx - 0.5 * k, cy + 2.8 * k, cz - 2.35 * k), SOCK, rot=rot, org=org)

def build():
    m = Model('jean_du_vix', 320)
    for n, par, piv in (('body', 'root', (0, 12, 0)), ('head', 'body', (0, 24, 0)), ('arm_l', 'body', (6.5, 22, 0)), ('arm_r', 'body', (-6.5, 22, 0)),
                        ('leg_l', 'root', (2, 12, 0)), ('leg_r', 'root', (-2, 12, 0)), ('staff', 'root', (0, 0, 0))):
        m.bone(n, par, piv)
    m.bones['arm_r']['rot'] = (-40, 0, -22); m.bones['arm_l']['rot'] = (-6, 0, 12)
    # body, legs, boots under a long robe
    m.cube('torso', 'body', (-4, 12, -2), (4, 24, 2), ROBE, cloth(ROBE))
    m.mirror('leg', 'leg_l', 'leg_r', (0, 0, -2), (4, 12, 2), ROBE_D, cloth(ROBE_D))
    m.mirror('boot', 'leg_l', 'leg_r', (-0.2, 0, -2.4), (4.2, 3, 2.6), ROBE_D)
    # robe: flared skirt in panels, long front tabard with gold edges and dark crosses, tattered hem
    m.cube('skirt_back', 'body', (-6, 0.5, 1.4), (6, 14, 4.2), ROBE, cloth(ROBE), trim=GOLD_D, hang=3)
    m.cube('skirt_l', 'body', (0.2, 0.5, -3.8), (6.4, 14, 3.4), ROBE, cloth(ROBE), rot=(0, 0, 4), org=(2, 14, 0), trim=GOLD_D, hang=2)
    m.cube('skirt_r', 'body', (-6.4, 0.5, -3.8), (-0.2, 14, 3.4), ROBE, cloth(ROBE), rot=(0, 0, -4), org=(-2, 14, 0), trim=GOLD_D, hang=2)
    m.cube('tabard', 'body', (-3, 1.5, -3.1), (3, 22.6, -2.2), ROBE_L, cloth(ROBE_L))
    m.cube('tabard_edge_l', 'body', (2.4, 1.5, -3.3), (3.2, 22.6, -2.9), GOLD); m.cube('tabard_edge_r', 'body', (-3.2, 1.5, -3.3), (-2.4, 22.6, -2.9), GOLD)
    for i, y in enumerate((5, 9.5, 14, 18.5)):
        m.cube('cross_v%d' % i, 'body', (-0.4, y, -3.4), (0.4, y + 2.4, -3.1), SOCK); m.cube('cross_h%d' % i, 'body', (-1.1, y + 0.8, -3.4), (1.1, y + 1.5, -3.1), SOCK)
    m.cube('collar', 'body', (-5.2, 22.4, -3), (5.2, 25, 3), ROBE_L, cloth(ROBE_L), trim=GOLD, hang=1)
    m.cube('cape_back', 'body', (-5.6, 4, 2.1), (5.6, 23.6, 3.8), ROBE_D, cloth(ROBE_D), trim=GOLD_D, hang=3)
    # skull pendant on the chest
    skull(m, 'pendant', 'body', 0, 19.6, -3.9, 0.32)
    # wide sleeves with flared cuffs, pale hands with long dark nails
    m.mirror('sleeve', 'arm_l', 'arm_r', (3.8, 11, -2.7), (8.8, 24, 2.7), ROBE, cloth(ROBE))
    m.mirror('cuff', 'arm_l', 'arm_r', (3.4, 9.6, -3.4), (9.2, 13.4, 3.4), ROBE_L, cloth(ROBE_L), trim=GOLD, hang=1)
    m.mirror('hand', 'arm_l', 'arm_r', (4.4, 7.6, -1.5), (7.8, 10.2, 1.5), SKIN, skin_p)
    for s, sx in (('l', 1), ('r', -1)):
        for k, z in enumerate((-1.2, -0.2, 0.8)):
            xa = (4.9 if sx > 0 else -6.9) + k * 0.4 * sx
            m.cube('nail_%s%d' % (s, k), 'arm_' + s, (min(xa, xa + 0.6), 5.4 - k * 0.2, z - 0.25), (max(xa, xa + 0.6), 7.8, z + 0.25), NAIL)
    # skull pauldrons: a big one on his left, a smaller bone-clawed one on his right (as in the art)
    m.cube('pauld_l_base', 'arm_l', (3.6, 23, -3.4), (9.4, 25, 3.4), ROBE_L, cloth(ROBE_L), trim=GOLD, hang=1)
    skull(m, 'pauld_l', 'arm_l', 8.6, 24.6, 0.6, 1.0)
    m.cube('pauld_r_base', 'arm_r', (-9.4, 23, -3.4), (-3.6, 25, 3.4), ROBE_L, cloth(ROBE_L), trim=GOLD, hang=1)
    skull(m, 'pauld_r', 'arm_r', -8.4, 24.6, 0.6, 0.8)
    for i in range(3): m.cube('pauld_r_rib%d' % i, 'arm_r', (-10.4, 22.4 - i * 1.4, -1.4), (-8.4, 23.4 - i * 1.4, 1.4), BONE, bone_p)
    # head: pale skin, pointed ears, a fang grin, glowing orange eyes
    m.cube('head', 'head', (-4, 24, -4), (4, 32, 4), SKIN, skin_p)
    m.cube('eye_l', 'head', (0.8, 27.4, -4.25), (3.2, 29.0, -4.0), EYE, glow=EYE); m.cube('eye_r', 'head', (-3.2, 27.4, -4.25), (-0.8, 29.0, -4.0), EYE, glow=EYE)
    m.cube('mouth', 'head', (-1.8, 25.6, -4.2), (1.8, 26.5, -4.0), SOCK)
    for i, x in enumerate((-2.1, -0.9, 0.5, 1.7)): m.cube('tooth%d' % i, 'head', (x, 26.2, -4.3), (x + 0.6, 26.8, -4.05), BONE)
    m.cube('fang_l', 'head', (1.9, 25.2, -4.35), (2.5, 26.2, -4.1), BONE); m.cube('fang_r', 'head', (-2.5, 25.2, -4.35), (-1.9, 26.2, -4.1), BONE)
    m.cube('ear_l', 'head', (4, 27, -1), (6.6, 28.6, 0.4), SKIN, skin_p, rot=(0, 0, 18), org=(4, 27.5, 0)); m.cube('ear_r', 'head', (-6.6, 27, -1), (-4, 28.6, 0.4), SKIN, skin_p, rot=(0, 0, -18), org=(-4, 27.5, 0))
    # hair: silvery-blue messy locks falling over the eyes and under the hood
    for i, (x, h, z) in enumerate(((-3.8, 3.6, 0), (-2.2, 4.4, 0.4), (-0.6, 3.4, 0), (1.0, 4.6, 0.3), (2.6, 3.6, 0), (3.9, 3.0, 0.2))):
        m.cube('lock%d' % i, 'head', (x - 0.9, 29.7 + (i % 2) * 0.6, -4.7 - z * 0.3), (x + 0.9, 32.2, -3.9), HAIR, hair_p, rot=(0, 0, (i - 2.5) * 5), org=(x, 32.2, -4.3))
    m.cube('hair_back', 'head', (-4.4, 24.6, 3.4), (4.4, 32.4, 4.8), HAIR, hair_p)
    # hood: black with a gold rim round the face and gold crescents on the sides, a pointed peak
    m.cube('hood_back', 'head', (-5.2, 22.6, 3.4), (5.2, 33.4, 6.4), ROBE, cloth(ROBE))
    m.cube('hood_side_l', 'head', (4.2, 24, -4.8), (5.6, 33.4, 4.6), ROBE, cloth(ROBE)); m.cube('hood_side_r', 'head', (-5.6, 24, -4.8), (-4.2, 33.4, 4.6), ROBE, cloth(ROBE))
    m.cube('hood_top', 'head', (-5.6, 32.4, -5.2), (5.6, 34.8, 6.4), ROBE_L, cloth(ROBE_L))
    m.cube('hood_peak', 'head', (-2, 34.8, -2.2), (2, 38.4, 3.2), ROBE_L, cloth(ROBE_L), rot=(-24, 0, 0), org=(0, 34.8, 2.4))
    m.cube('rim_top', 'head', (-4.6, 31.8, -5.5), (4.6, 32.8, -4.8), GOLD); m.cube('rim_l', 'head', (4.2, 24.6, -5.5), (5.0, 32.4, -4.8), GOLD); m.cube('rim_r', 'head', (-5.0, 24.6, -5.5), (-4.2, 32.4, -4.8), GOLD)
    m.cube('crescent_l_a', 'head', (5.7, 28.4, -2.4), (6.1, 31.4, 0.6), GOLD); m.cube('crescent_l_b', 'head', (5.7, 31.0, -1.4), (6.1, 31.8, 2.2), GOLD)
    m.cube('crescent_r_a', 'head', (-6.1, 28.4, -2.4), (-5.7, 31.4, 0.6), GOLD); m.cube('crescent_r_b', 'head', (-6.1, 31.0, -1.4), (-5.7, 31.8, 2.2), GOLD)
    # the staff (his right hand, raised): a dark twisted pole whose head is a clawed cage round a glowing purple crystal
    X, Z = -10.4, -7.0
    m.cube('staff_pole', 'staff', (X - 0.9, 0, Z - 0.9), (X + 0.9, 34, Z + 0.9), WOOD, cloth(WOOD))
    m.cube('staff_twist_a', 'staff', (X - 1.5, 10, Z - 1.5), (X + 1.5, 13, Z + 1.5), WOOD_D); m.cube('staff_twist_b', 'staff', (X - 1.5, 21, Z - 1.5), (X + 1.5, 24, Z + 1.5), WOOD_D)
    m.cube('staff_grip', 'staff', (X - 1.3, 11, Z - 1.3), (X + 1.3, 18, Z + 1.3), (34, 28, 42))
    m.cube('staff_base', 'staff', (X - 2, 33.2, Z - 2), (X + 2, 34.8, Z + 2), WOOD_D)
    for i, (dx, dz) in enumerate(((-2, -2), (2, -2), (-2, 2), (2, 2))):
        m.cube('staff_post%d' % i, 'staff', (X + dx - 0.4, 34.8, Z + dz - 0.4), (X + dx + 0.4, 40.8, Z + dz + 0.4), WOOD_D)
    m.cube('staff_cap', 'staff', (X - 2.4, 40.8, Z - 2.4), (X + 2.4, 42, Z + 2.4), WOOD_D)
    m.cube('staff_crystal', 'staff', (X - 1.6, 35.4, Z - 1.6), (X + 1.6, 40, Z + 1.6), PURPLE, glow=PURPLE)
    import math
    for i in range(5):
        ang = i * 72; cx, cz = X + 2.6 * math.cos(math.radians(ang)), Z + 2.6 * math.sin(math.radians(ang))
        m.cube('staff_claw%d' % i, 'staff', (cx - 0.45, 41.5, cz - 0.45), (cx + 0.45, 46 + (i % 2) * 1.8, cz + 0.45), WOOD, rot=(0, 0, 16 if cx > X else -16), org=(cx, 41.5, cz))
    return m

if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else '.'; os.makedirs(out, exist_ok=True)
    m = build(); mod, im = m.bbmodel('near')
    json.dump(mod, open(os.path.join(out, 'jean_du_vix.bbmodel'), 'w'))
    json.dump([{'file': os.path.join(out, 'jean_du_vix.bbmodel'), 'out': os.path.join(out, 'jean'), 'ty': 22, 'dist': 85, 'w': 760, 'h': 900,
                'views': {'front': [0, 8], 'side': [90, 8], 'back': [180, 8], 'three': [35, 12], 'close': [20, 6]}}], open(os.path.join(out, 'jobs.json'), 'w'))
    print('cubes', len(m.select('near')), 'quads max', quad_count(m.select('near')))

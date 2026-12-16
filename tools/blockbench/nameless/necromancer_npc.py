"""The little necromancer (quest NPC for the Nameless island): a young, small player-model NPC. Preview only, not wired into the game (rule 18: show the owner first).
Made with nlib.Model (a .bbmodel written by script, rule-15 fallback) and rendered in the real web Blockbench with shot.js.
Run: python3 tools/blockbench/nameless/necromancer_npc.py OUTDIR   then   node tools/blockbench/nameless/shot.js OUTDIR/jobs.json"""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from nlib import Model, hsh, quad_count

SKIN, SKIN_D = (226, 196, 170), (190, 160, 138)
CLOAK, CLOAK_D, CLOAK_L = (44, 36, 66), (28, 22, 44), (74, 60, 108)
TRIM, BONE, BONE_D = (150, 214, 170), (226, 220, 198), (170, 162, 140)
HAIR, LEATHER, GREEN_F = (214, 218, 232), (84, 58, 38), (120, 255, 170)
EYE = (120, 255, 170)

def cloth(c):
    def f(face, i, j, fw, fh):
        n = hsh(i, j, 5)
        return tuple(max(0, min(255, int(v * (0.86 + 0.28 * n)))) for v in c) if j % 5 else tuple(int(v * 0.8) for v in c)
    return f
def bone_p(face, i, j, fw, fh): return BONE_D if hsh(i, j, 9) > 0.78 else BONE
def skin_p(face, i, j, fw, fh): return SKIN_D if hsh(i, j, 3) > 0.94 else SKIN

def build():
    m = Model('necromancer', 256)
    for n, par, piv in (('body', 'root', (0, 12, 0)), ('head', 'body', (0, 24, 0)), ('arm_l', 'body', (6, 22, 0)), ('arm_r', 'body', (-6, 22, 0)),
                        ('leg_l', 'root', (2, 12, 0)), ('leg_r', 'root', (-2, 12, 0)), ('staff', 'root', (0, 0, 0))):
        m.bone(n, par, piv)
    m.bones['arm_r']['rot'] = (-40, 0, -20)          # the right hand holds the staff out in front
    # body, head, limbs (player model proportions)
    m.cube('torso', 'body', (-4, 12, -2), (4, 24, 2), CLOAK, cloth(CLOAK))
    m.cube('head', 'head', (-4, 24, -4), (4, 32, 4), SKIN, skin_p)
    m.cube('eye_l', 'head', (1, 27, -4.2), (3, 28.6, -3.9), EYE, glow=EYE); m.cube('eye_r', 'head', (-3, 27, -4.2), (-1, 28.6, -3.9), EYE, glow=EYE)
    m.cube('hair_top', 'head', (-4.3, 31.2, -4.3), (4.3, 32.6, 4.3), HAIR); m.cube('hair_back', 'head', (-4.3, 25, 3.6), (4.3, 32, 4.6), HAIR)
    m.cube('fringe', 'head', (-4.3, 29.4, -4.6), (4.3, 31.4, -4), HAIR)
    m.mirror('arm', 'arm_l', 'arm_r', (4, 12, -2), (8, 24, 2), CLOAK_D, cloth(CLOAK_D))
    m.mirror('hand', 'arm_l', 'arm_r', (4.2, 11, -1.8), (7.8, 13, 1.8), SKIN, skin_p)
    m.mirror('leg', 'leg_l', 'leg_r', (0, 0, -2), (4, 12, 2), CLOAK_D, cloth(CLOAK_D))
    m.mirror('boot', 'leg_l', 'leg_r', (-0.2, 0, -2.4), (4.2, 3.4, 2.4), LEATHER)
    # the cloak: a deep hood, a long flowing back and hem, a green-lit trim
    m.cube('hood_back', 'head', (-4.9, 23, 3.2), (4.9, 33, 5.6), CLOAK, cloth(CLOAK))
    m.cube('hood_side_l', 'head', (4.2, 24, -4.6), (5.4, 33, 4.4), CLOAK, cloth(CLOAK)); m.cube('hood_side_r', 'head', (-5.4, 24, -4.6), (-4.2, 33, 4.4), CLOAK, cloth(CLOAK))
    m.cube('hood_top', 'head', (-5.2, 32.2, -5), (5.2, 34.2, 5.6), CLOAK_L, cloth(CLOAK_L))
    m.cube('hood_brim', 'head', (-5, 30.6, -5.4), (5, 32.4, -4.4), CLOAK_L, cloth(CLOAK_L))
    m.cube('hood_peak', 'head', (-1.6, 34.2, -2), (1.6, 37.2, 2.4), CLOAK_L, cloth(CLOAK_L), rot=(-20, 0, 0), org=(0, 34.2, 2))
    m.cube('cape_back', 'body', (-5, 3, 2.1), (5, 23, 3.4), CLOAK, cloth(CLOAK), trim=TRIM, hang=3)
    m.cube('cape_hem_l', 'body', (0.2, 2, -2.6), (5.2, 14, 2.6), CLOAK, cloth(CLOAK), rot=(0, 0, 5), org=(2, 14, 0), trim=TRIM, hang=2)
    m.cube('cape_hem_r', 'body', (-5.2, 2, -2.6), (-0.2, 14, 2.6), CLOAK, cloth(CLOAK), rot=(0, 0, -5), org=(-2, 14, 0), trim=TRIM, hang=2)
    m.cube('collar', 'body', (-5.2, 22.4, -2.8), (5.2, 24.4, 2.8), CLOAK_L, cloth(CLOAK_L))
    m.cube('belt', 'body', (-4.4, 13, -2.4), (4.4, 15, 2.4), LEATHER)
    m.cube('belt_skull', 'body', (-1.3, 13, -3.2), (1.3, 15.4, -2.4), BONE, bone_p)
    # bone armour: a rib guard on the chest, bone pauldrons with small horns, bracers
    for i in range(3): m.cube('rib%d' % i, 'body', (-3.2, 16.6 + i * 2.2, -2.7), (3.2, 17.6 + i * 2.2, -2.2), BONE, bone_p)
    m.cube('sternum', 'body', (-0.6, 16.4, -2.9), (0.6, 22.2, -2.5), BONE, bone_p)
    m.mirror('pauldron', 'arm_l', 'arm_r', (3.6, 23.2, -2.8), (8.6, 25.2, 2.8), BONE, bone_p)
    m.mirror('horn', 'arm_l', 'arm_r', (6.4, 25.2, -0.6), (7.6, 28.4, 0.6), BONE, bone_p, rot=(0, 0, -18), org=(7, 25.2, 0))
    m.mirror('bracer', 'arm_l', 'arm_r', (3.8, 13.4, -2.4), (8.2, 17.4, 2.4), BONE_D)
    # a hanging charm: a small soul-lantern on the left hip, glowing green
    m.cube('lantern_chain', 'body', (4.2, 11.4, -0.4), (4.8, 14, 0.4), (60, 60, 70))
    m.cube('lantern', 'body', (3.4, 8, -1.8), (6.2, 11.6, 1.8), (60, 60, 70)); m.cube('lantern_flame', 'body', (3.9, 8.6, -1.3), (5.7, 11, 1.3), GREEN_F, glow=GREEN_F)
    # the staff: a gnarled wood pole with a skull on top and a green soul-flame in its teeth
    X, Z = -9.8, -7.2          # the staff stands upright in the right hand, in front of the body
    m.cube('staff_pole', 'staff', (X - 0.8, 0, Z - 0.8), (X + 0.8, 36, Z + 0.8), LEATHER)
    m.cube('staff_ring', 'staff', (X - 1.6, 14.6, Z - 1.6), (X + 1.6, 16, Z + 1.6), TRIM)
    m.cube('staff_grip', 'staff', (X - 1.2, 11, Z - 1.2), (X + 1.2, 18, Z + 1.2), (60, 40, 26))
    m.cube('staff_skull', 'staff', (X - 3, 36, Z - 3), (X + 3, 42, Z + 3), BONE, bone_p)
    m.cube('staff_jaw', 'staff', (X - 2, 34.4, Z - 2.6), (X + 2, 36, Z + 2.2), BONE_D, bone_p)
    m.cube('staff_eye_l', 'staff', (X + 0.6, 39, Z - 3.3), (X + 2.2, 40.4, Z - 3), GREEN_F, glow=GREEN_F); m.cube('staff_eye_r', 'staff', (X - 2.2, 39, Z - 3.3), (X - 0.6, 40.4, Z - 3), GREEN_F, glow=GREEN_F)
    m.cube('staff_flame', 'staff', (X - 1, 42, Z - 1), (X + 1, 46.4, Z + 1), GREEN_F, glow=GREEN_F)
    return m

if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else '.'; os.makedirs(out, exist_ok=True)
    m = build(); mod, im = m.bbmodel('near')
    json.dump(mod, open(os.path.join(out, 'necromancer.bbmodel'), 'w'))
    json.dump([{'file': os.path.join(out, 'necromancer.bbmodel'), 'out': os.path.join(out, 'necromancer'), 'ty': 22, 'dist': 80, 'w': 700, 'h': 900,
                'views': {'front': [0, 8], 'side': [90, 8], 'back': [180, 8], 'three': [35, 14]}}], open(os.path.join(out, 'jobs.json'), 'w'))
    print('cubes', len(m.select('near')), 'quads max', quad_count(m.select('near')))

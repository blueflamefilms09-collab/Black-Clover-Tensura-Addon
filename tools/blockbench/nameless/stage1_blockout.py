"""Nameless, King of the Dead (the Lich, 'Reincarnated as a Sword' S2) - STAGE 1: blockout (shape, size, pivots). NOT wired into the mod.
Skeleton-based body (ribcage, spine, arms) with the robe, hood, crown, hair, chains and sceptre built on it as cubes, Minecraft style.
Writes tools/blockbench/nameless/nameless_blockout.bbmodel (+ a version with the reference player and a black version for the outline test).
Run: python3 tools/blockbench/nameless/stage1_blockout.py"""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from nlib import Model, Image

BONE, CLOTH, CLOTH_D, GOLD, HAIR, CHAIN, SPIKE, VIO, RED = (214, 206, 180), (84, 84, 76), (60, 60, 54), (150, 134, 90), (234, 232, 222), (124, 127, 132), (74, 95, 128), (170, 90, 255), (240, 58, 74)
STEEL = (70, 66, 74)

def skeleton_rig(m):
    """bone tree + pivots, shared by stage 1 and 2 (names are the animation names later)"""
    m.bone('body', 'root', (0, 17, 0)); m.bone('chest', 'body', (0, 17, 0)); m.bone('head', 'chest', (0, 32, 0)); m.bone('jaw', 'head', (0, 34.5, -3))
    m.bone('hair_l', 'head', (5.5, 42, 0)); m.bone('hair_r', 'head', (-5.5, 42, 0))
    m.bone('arm_l', 'chest', (9, 28, 0), (0, 0, 14)); m.bone('arm_r', 'chest', (-9, 28, 0), (0, 0, -14))      # rest pose: arms splayed so the big hands read next to the robe
    m.bone('forearm_l', 'arm_l', (11, 18, 0), (-20, 0, 8)); m.bone('forearm_r', 'arm_r', (-11, 18, 0), (-20, 0, -8))
    m.bone('chain', 'chest', (0, 28, -4.5)); m.bone('staff', 'chest', (-17, 6, -6))
    m.bone('robe_f', 'body', (0, 17, -3.5)); m.bone('robe_b', 'body', (0, 17, 3.5)); m.bone('robe_l', 'body', (6, 17, 0)); m.bone('robe_r', 'body', (-6, 17, 0))
    return m

def build():
    m = skeleton_rig(Model('nameless_blockout'))
    # --- skeleton base
    m.cube('pelvis', 'body', (-3.5, 12, -2), (3.5, 17.5, 2), BONE)
    m.cube('ribcage', 'chest', (-6, 17.5, -3.5), (6, 29.5, 3.5), BONE)
    m.cube('neck', 'head', (-1.5, 29, -1.5), (1.5, 33, 1.5), BONE)
    m.cube('skull', 'head', (-5, 34, -5), (5, 44, 4), BONE)
    m.cube('brow', 'head', (-5.4, 40.5, -5.8), (5.4, 42.2, -4.6), BONE)
    m.cube('jaw', 'jaw', (-3.6, 31, -4.6), (3.6, 34.4, 3), BONE)
    m.cube('eye_l', 'head', (1.2, 37.6, -5.4), (3.6, 39.6, -4.9), RED)
    m.cube('eye_r', 'head', (-3.6, 37.6, -5.4), (-1.2, 39.6, -4.9), RED)
    # --- hood (open at the front) and the crown over it
    m.cube('hood_back', 'head', (-6.4, 31, 3.4), (6.4, 46, 6.4), CLOTH_D)
    m.cube('hood_l', 'head', (5, 31, -4.6), (6.4, 46, 3.4), CLOTH_D); m.cube('hood_r', 'head', (-6.4, 31, -4.6), (-5, 46, 3.4), CLOTH_D)
    m.cube('hood_top', 'head', (-6.4, 44, -4.6), (6.4, 46, 3.4), CLOTH_D)
    for n, f, t in (('crown_f', (-6.4, 46, -6.4), (6.4, 47.2, -5.2)), ('crown_b', (-6.4, 46, 5.2), (6.4, 47.2, 6.4)), ('crown_l', (5.2, 46, -5.2), (6.4, 47.2, 5.2)), ('crown_r', (-6.4, 46, -5.2), (-5.2, 47.2, 5.2))):
        m.cube(n, 'head', f, t, GOLD)
    for i, (x, z, h) in enumerate(((0, -5.8, 4.2), (-3.6, -5.8, 3.2), (3.6, -5.8, 3.2), (-5.8, -2, 3), (5.8, -2, 3), (-5.8, 2.5, 2.6), (5.8, 2.5, 2.6), (0, 5.8, 2.6))):
        m.cube('crown_spike%d' % i, 'head', (x - .7, 47.2, z - .7), (x + .7, 47.2 + h, z + .7), GOLD)
    # --- two thick bunches of cream hair, leaf shaped, ending in points; they float
    m.mirror('hair_up', 'hair_l', 'hair_r', (7.5, 33, -2), (11.1, 43, 2.4), HAIR, rot=(0, 0, -6), org=(6, 42, 0))
    m.mirror('hair_low', 'hair_l', 'hair_r', (8.2, 22, -1.4), (11, 33, 1.8), HAIR, rot=(0, 0, -10), org=(6.4, 33, 0))
    m.mirror('hair_tip', 'hair_l', 'hair_r', (9, 15, -0.8), (10.4, 22, 1.2), HAIR, rot=(0, 0, -14), org=(7.4, 22, 0))
    # --- short cape with two front points
    m.cube('cape_back', 'chest', (-7.5, 19, 3.6), (7.5, 29, 4.8), CLOTH, trim=GOLD)
    m.mirror('cape_front', 'chest', 'chest', (5.6, 19.5, -4.8), (8.6, 29, -3.6), CLOTH, trim=GOLD)
    # --- arms: huge torn sleeve over a bone arm; forearm with wrist spike, big clawed hand
    m.mirror('sleeve', 'arm_l', 'arm_r', (7.4, 16, -4), (14.4, 29, 4), CLOTH)
    m.mirror('pauldron', 'arm_l', 'arm_r', (5.4, 28.4, -3.6), (11, 30.4, 3.6), GOLD)
    m.mirror('forearm', 'forearm_l', 'forearm_r', (9.5, 8, -1.5), (12.5, 19, 1.5), BONE)
    m.mirror('hand', 'forearm_l', 'forearm_r', (8.5, -0.5, -3.4), (13.5, 8.5, 1), BONE)
    m.mirror('spike', 'forearm_l', 'forearm_r', (13.2, 8, -0.7), (14.4, 15.5, 0.5), SPIKE, rot=(0, 0, 22), org=(13.5, 8, 0))
    # --- chains crossing in front of the chest
    m.cube('chain_a', 'chain', (-0.7, 8, -5.5), (0.7, 29, -4.1), CHAIN, rot=(0, 0, 38), org=(0, 19, -4.8))
    m.cube('chain_b', 'chain', (-0.7, 8, -5.5), (0.7, 29, -4.1), CHAIN, rot=(0, 0, -38), org=(0, 19, -4.8))
    # --- robe: strips that fan out into a wide ragged triangle, front / back / sides, uneven lengths (torn)
    fr = [(-12, 15), (-9, 17), (-6, 15), (-3, 17.5), (0, 15.5), (3, 17.5), (6, 15), (9, 17), (12, 15)]
    for i, (x, h) in enumerate(fr):
        m.cube('robe_f%d' % i, 'robe_f', (x - 1.9, 17 - h, -4.3), (x + 1.9, 17, -3.1), CLOTH, rot=(5, 0, x * 2.0), org=(x, 17, -3.7), hang=3)
        m.cube('robe_b%d' % i, 'robe_b', (x - 1.9, 17 - h - 1, 3.1), (x + 1.9, 17, 4.3), CLOTH_D, rot=(-5, 0, x * 2.0), org=(x, 17, 3.7), hang=3)
    for i, (z, h) in enumerate(((-2.5, 16), (0.5, 17.5), (3, 15))):
        m.cube('robe_l%d' % i, 'robe_l', (6.4 - 0.6, 17 - h, z - 1.5), (7.6, 17, z + 1.5), CLOTH, rot=(0, 0, 12), org=(7, 17, z), hang=3)
        m.cube('robe_r%d' % i, 'robe_r', (-7.6, 17 - h, z - 1.5), (-5.8, 17, z + 1.5), CLOTH, rot=(0, 0, -12), org=(-7, 17, z), hang=3)
    # --- sceptre stand-in in the right hand: one pole + head block (final sceptre is built in stage 2)
    m.cube('staff_pole', 'staff', (-18, -2, -7), (-16.8, 40, -5.8), STEEL)
    m.cube('staff_head', 'staff', (-19, 40, -8), (-15.8, 45, -4.8), BONE)
    return m

REF = [('ref_head', (34.5, 22.5, -3.75), (42, 30, 3.75), (150, 150, 150)), ('ref_body', (34.5, 11.25, -1.9), (42, 22.5, 1.9), (110, 110, 140)),
       ('ref_arm_l', (42, 11.25, -1.9), (45.75, 22.5, 1.9), (150, 150, 150)), ('ref_arm_r', (30.75, 11.25, -1.9), (34.5, 22.5, 1.9), (150, 150, 150)),
       ('ref_leg_l', (38.25, 0, -1.9), (42, 11.25, 1.9), (70, 70, 120)), ('ref_leg_r', (34.5, 0, -1.9), (38.25, 11.25, 1.9), (70, 70, 120))]

if __name__ == '__main__':
    m = build(); out = HERE
    mod, im = m.bbmodel('near'); json.dump(mod, open(os.path.join(out, 'nameless_blockout.bbmodel'), 'w'))
    mod2, im2 = m.bbmodel('near', name='nameless_blockout_ref', extra=REF); json.dump(mod2, open(os.path.join(out, '_work_blockout_ref.bbmodel'), 'w'))
    black = Image.new('RGBA', im.size, (0, 0, 0, 0))
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            if im.getpixel((x, y))[3]: black.putpixel((x, y), (0, 0, 0, 255))
    mod3, _ = m.bbmodel('near', tex_im=black, name='nameless_blockout_black'); json.dump(mod3, open(os.path.join(out, '_work_blockout_black.bbmodel'), 'w'))
    print(len(m.parts), 'cubes')

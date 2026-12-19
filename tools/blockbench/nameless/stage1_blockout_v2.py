"""Nameless STAGE 1, version 2 (owner: v1 'ew', keep the crown). Same rig as v1, new shapes: shredded pointed robe and sleeves (stacked tapering strips),
deep peaked hood, real skull (brow, cheek hollows, nose, teeth), ribs, big solid hands (NO fingers, owner rule), heavy skull-horned sceptre, crown kept and upgraded.
Run: python3 tools/blockbench/nameless/stage1_blockout_v2.py  ->  nameless_blockout_v2.bbmodel (+ _work_ files for the renders)"""
import json, os, random, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from nlib import Model, Image
from stage1_blockout import skeleton_rig, BONE, CLOTH, CLOTH_D, GOLD, HAIR, CHAIN, SPIKE, VIO, RED, STEEL, REF
BONE_D, VOID, TRIM = (150, 142, 120), (14, 10, 22), (120, 100, 64)
rnd = random.Random(11)

def shred(m, name, bone, x, y_top, z, length, w, th, lean_x=0, lean_z=0, color=CLOTH, steps=4):
    """one torn strip hanging from (x, y_top, z): `steps` stacked pieces that get narrower, each leaning a bit more, ending in a point"""
    y = y_top; org_x, org_z = x, z
    for i in range(steps):
        seg = length / steps; ww = max(1.4, w * (1 - i * 0.62 / steps)); tt = max(1.0, th * (1 - i * 0.3 / steps))
        m.cube('%s_%d' % (name, i), bone, (x - ww / 2, y - seg, z - tt / 2), (x + ww / 2, y, z + tt / 2), color, rot=(lean_z * (i + 1) / steps, 0, lean_x * (i + 1) / steps), org=(x, y_top, z))
        y -= seg * 0.96

def build():
    m = skeleton_rig(Model('nameless_blockout_v2', 320))
    m.bones['body']['rot'] = (6, 0, 0)                       # floats leaning a little toward you
    m.bones['arm_l']['rot'] = (0, 0, 16); m.bones['arm_r']['rot'] = (0, 0, -16)
    m.bones['forearm_l']['rot'] = (-75, 0, 10); m.bones['forearm_r']['rot'] = (-50, 0, -10)
    # --- spine, pelvis, ribs (real ribcage: sternum + 4 rib bars each side)
    m.cube('pelvis', 'body', (-3.5, 12, -2), (3.5, 17.5, 2), BONE_D)
    m.cube('spine', 'chest', (-1.2, 17.5, 1.2), (1.2, 30, 3.6), BONE)
    m.cube('sternum', 'chest', (-0.9, 19, -3.8), (0.9, 29, -2.6), BONE)
    for i in range(4):
        y = 20 + i * 2.6; w = 6.2 - abs(i - 1.2) * 0.5
        m.cube('rib_l%d' % i, 'chest', (0.6, y, -3.8), (w, y + 1.3, -2.6), BONE); m.cube('rib_r%d' % i, 'chest', (-w, y, -3.8), (-0.6, y + 1.3, -2.6), BONE)
        m.cube('ribside_l%d' % i, 'chest', (w - 1.2, y, -3.8), (w, y + 1.3, 2.6), BONE); m.cube('ribside_r%d' % i, 'chest', (-w, y, -3.8), (-w + 1.2, y + 1.3, 2.6), BONE)
    m.cube('chest_void', 'chest', (-5.2, 18.5, -2.4), (5.2, 29, 2.4), VOID)
    m.cube('collar', 'chest', (-7.5, 28.4, -4), (7.5, 31, 4.2), CLOTH_D, trim=TRIM)
    m.cube('neck', 'head', (-1.6, 29.5, -1.6), (1.6, 33.5, 1.6), BONE)
    # --- skull: cranium, brow ridges (angry), cheek hollows, nose, teeth, jaw
    m.cube('skull', 'head', (-4.6, 34, -4.6), (4.6, 43.5, 4.2), BONE)
    m.cube('skull_top', 'head', (-3.8, 43.5, -3.6), (3.8, 44.6, 3.4), BONE)
    m.cube('brow_l', 'head', (0.4, 40.4, -5.6), (5, 42, -3.8), BONE_D, rot=(0, 0, -16), org=(2.7, 41.2, -4.7)); m.cube('brow_r', 'head', (-5, 40.4, -5.6), (-0.4, 42, -3.8), BONE_D, rot=(0, 0, 16), org=(-2.7, 41.2, -4.7))
    m.cube('socket_l', 'head', (1, 37.4, -5.3), (4.2, 40.4, -4.7), VOID); m.cube('socket_r', 'head', (-4.2, 37.4, -5.3), (-1, 40.4, -4.7), VOID)
    m.cube('eye_l', 'head', (1.6, 38, -5.6), (3.6, 39.6, -5.2), RED); m.cube('eye_r', 'head', (-3.6, 38, -5.6), (-1.6, 39.6, -5.2), RED)
    m.cube('cheek_l', 'head', (3.4, 34.6, -5.2), (4.9, 37.2, -3.4), BONE); m.cube('cheek_r', 'head', (-4.9, 34.6, -5.2), (-3.4, 37.2, -3.4), BONE)
    m.cube('hollow_l', 'head', (2.2, 35.2, -5.0), (3.4, 37.2, -4.7), VOID); m.cube('hollow_r', 'head', (-3.4, 35.2, -5.0), (-2.2, 37.2, -4.7), VOID)
    m.cube('nose', 'head', (-0.8, 36.2, -5.2), (0.8, 37.8, -4.8), VOID)
    m.cube('teeth_up', 'head', (-3, 34.2, -5.1), (3, 35.8, -4.4), (232, 226, 206))
    m.cube('jaw', 'jaw', (-3.4, 31.2, -4.8), (3.4, 34.4, 2.8), BONE_D)
    m.cube('teeth_lo', 'jaw', (-2.8, 33.4, -5.3), (2.8, 34.6, -4.6), (232, 226, 206))
    m.cube('chin', 'jaw', (-1.4, 30.4, -5.0), (1.4, 31.6, -3.8), BONE_D)
    # --- deep peaked hood: stepped cowl that shadows the face, gold-brown edge
    m.cube('hood_back', 'head', (-6.6, 30, 3.2), (6.6, 44, 7), CLOTH_D)
    m.cube('hood_l', 'head', (5.2, 30, -6.8), (6.8, 44.4, 3.4), CLOTH_D); m.cube('hood_r', 'head', (-6.8, 30, -6.8), (-5.2, 44.4, 3.4), CLOTH_D)
    m.cube('hood_top0', 'head', (-6.8, 43.4, -6.8), (6.8, 45.2, 7), CLOTH_D)
    m.cube('hood_top1', 'head', (-5.2, 45.2, -5), (5.2, 46.8, 6), CLOTH_D)
    m.cube('hood_peak', 'head', (-3, 46.8, -1.5), (3, 48.4, 5), CLOTH_D, rot=(-10, 0, 0), org=(0, 46.8, 3))
    m.cube('hood_trim_l', 'head', (5, 30.4, -7.2), (7, 44.6, -6.4), TRIM); m.cube('hood_trim_r', 'head', (-7, 30.4, -7.2), (-5, 44.6, -6.4), TRIM)
    m.cube('hood_trim_t', 'head', (-6.8, 44.6, -7.2), (6.8, 45.6, -6.4), TRIM)
    # --- crown over the hood (owner likes it): thick band, 9 spikes with the front one tallest, forehead point, gems
    for n, f, t in (('crown_f', (-7, 47, -7.6), (7, 48.8, -6.4)), ('crown_b', (-7, 47, 6.4), (7, 48.8, 7.6)), ('crown_l', (6, 47, -6.4), (7.2, 48.8, 6.4)), ('crown_r', (-7.2, 47, -6.4), (-6, 48.8, 6.4))):
        m.cube(n, 'head', f, t, GOLD)
    m.cube('crown_point', 'head', (-0.9, 44.4, -7.8), (0.9, 48, -6.8), GOLD)             # point down the forehead
    for i, (x, z, h) in enumerate(((0, -7, 6.5), (-3.6, -7, 5), (3.6, -7, 5), (-6.6, -4, 4.4), (6.6, -4, 4.4), (-6.6, 0.5, 3.8), (6.6, 0.5, 3.8), (-6.6, 5, 3.4), (6.6, 5, 3.4), (0, 7, 3.6))):
        m.cube('crown_spike%d' % i, 'head', (x - .8, 48.8, z - .8), (x + .8, 48.8 + h, z + .8), GOLD)
    m.cube('crown_gem', 'head', (-0.8, 47.4, -7.9), (0.8, 48.6, -7.6), RED)
    # --- two thick leaf-shaped hair bunches from under the hood, floating out, sharp ends
    for k, (w, h, ox, rz) in enumerate(((3.6, 9, 8.4, -10), (3.2, 8, 9.2, -14), (2.4, 7, 10.2, -18), (1.4, 6, 11.2, -22))):
        y1 = 40 - sum(((9, 8, 7, 6)[j] * .92) for j in range(k))
        m.mirror('hair%d' % k, 'hair_l', 'hair_r', (ox + 1.6 - w / 2, y1 - h, -4), (ox + 1.6 + w / 2, y1, 0), HAIR, rot=(0, 0, rz), org=(7, 40, 0))
    # --- shoulders, huge bell sleeves (cuff shredded), bone arms, BIG SOLID HANDS (no fingers)
    m.mirror('pauldron', 'arm_l', 'arm_r', (6.6, 28.6, -4.4), (12.6, 30.6, 4.4), GOLD)
    m.mirror('pauldron_spike', 'arm_l', 'arm_r', (9.4, 30.6, -1), (10.8, 36.6, 1), GOLD, rot=(0, 0, -12), org=(10, 30.6, 0))
    m.mirror('sleeve_up', 'arm_l', 'arm_r', (7.4, 20, -3.8), (13.4, 29, 3.8), CLOTH)
    m.mirror('sleeve_mid', 'arm_l', 'arm_r', (6.8, 13, -4.6), (14.6, 20.4, 4.6), CLOTH_D)
    m.mirror('sleeve_trim', 'arm_l', 'arm_r', (6.6, 12.4, -4.8), (14.8, 13.6, 4.8), TRIM)
    for i, (dx, ln) in enumerate(((8.4, 8), (11.6, 11), (14, 7))):
        shred(m, 'sl_l%d' % i, 'arm_l', dx, 12.6, (-2.6, 0, 2.6)[i], ln, 4.2, 1.4, lean_x=8 + i * 3, color=CLOTH)
        shred(m, 'sl_r%d' % i, 'arm_r', -dx, 12.6, (-2.6, 0, 2.6)[i], ln, 4.2, 1.4, lean_x=-(8 + i * 3), color=CLOTH)
    m.mirror('forearm', 'forearm_l', 'forearm_r', (9.8, 5, -1.6), (12.8, 19, 1.6), BONE)
    m.mirror('hand', 'forearm_l', 'forearm_r', (8.4, -3, -3.2), (14.2, 6, 2.4), BONE)
    m.mirror('hand_knuckle', 'forearm_l', 'forearm_r', (8.4, -3.6, -3.8), (14.2, -1.4, 3), BONE_D)
    m.mirror('thumb', 'forearm_l', 'forearm_r', (7, 0, -1.6), (8.6, 4.4, 1.4), BONE, rot=(0, 0, 18), org=(8.4, 4, 0))
    m.mirror('spike', 'forearm_l', 'forearm_r', (13, 5.6, -0.8), (14.6, 14.4, 0.8), SPIKE, rot=(0, 0, 20), org=(13.4, 5.6, 0))
    # --- chains crossing the chest, flat links alternating
    for k in range(11):
        t = k / 10.0; x = -7 + 14 * t; y = 29 - 17 * t
        m.cube('chain_a%d' % k, 'chain', (x - .8, y - .6, -5.7 + (k % 2) * .5), (x + .8, y + .6, -4.7 + (k % 2) * .5), CHAIN, rot=(0, 0, -40), org=(x, y, -5))
        m.cube('chain_b%d' % k, 'chain', (-x - .8, y - .6, -6.4 + (k % 2) * .5), (-x + .8, y + .6, -5.4 + (k % 2) * .5), CHAIN, rot=(0, 0, 40), org=(-x, y, -5.4))
    # --- robe: tapering shredded strips all around, uneven, ending in points; he floats (no feet)
    m.cube('robe_core', 'body', (-6.2, 12, -4), (6.2, 18, 4), CLOTH_D)
    m.cube('robe_hip_f', 'robe_f', (-8, 10, -5.4), (8, 17.4, -3.4), CLOTH, trim=TRIM); m.cube('robe_hip_b', 'robe_b', (-8, 10, 3.4), (8, 17.4, 5.4), CLOTH_D)
    m.cube('robe_hip_l', 'robe_l', (6, 10, -4), (8.2, 17.4, 4), CLOTH); m.cube('robe_hip_r', 'robe_r', (-8.2, 10, -4), (-6, 17.4, 4), CLOTH)
    for i in range(7):
        x = -9 + i * 3; ln = 15 + (5 if i % 2 else 0) + rnd.random() * 4
        shred(m, 'rf%d' % i, 'robe_f', x, 11, -4.8, ln, 5.4, 1.6, lean_x=x * 1.8, lean_z=8 + rnd.random() * 4, color=CLOTH if i % 2 else CLOTH_D)
        shred(m, 'rb%d' % i, 'robe_b', x, 11, 4.8, ln + 2, 5.4, 1.6, lean_x=x * 1.8, lean_z=-(8 + rnd.random() * 4), color=CLOTH_D)
    for i in range(3):
        z = -4 + i * 4; ln = 14 + rnd.random() * 6
        shred(m, 'rl%d' % i, 'robe_l', 8.4, 11, z, ln, 4.6, 1.6, lean_x=20, color=CLOTH)
        shred(m, 'rr%d' % i, 'robe_r', -8.4, 11, z, ln, 4.6, 1.6, lean_x=-20, color=CLOTH)
    # --- short cape on the back with two front points
    m.cube('cape_back', 'chest', (-8, 18, 4.2), (8, 30, 5.4), CLOTH, trim=TRIM)
    m.mirror('cape_front', 'chest', 'chest', (7.4, 20, -5.2), (9.4, 29.4, -3.8), CLOTH, trim=TRIM)
    # --- sceptre (right hand): heavy pole, skull head with four horns, hovering violet gem. Own root-level bone so it stays upright when the arm moves.
    m.bones['staff'] = dict(parent='chest', pivot=(-19, 10, -9), rot=(0, 0, 0))
    m.cube('staff_pole', 'staff', (-20.2, -4, -10.2), (-17.8, 44, -7.8), STEEL)
    for i, y in enumerate((8, 20, 32)):
        m.cube('staff_ring%d' % i, 'staff', (-20.8, y, -10.8), (-17.2, y + 1.4, -7.2), GOLD)
    m.cube('staff_skull', 'staff', (-22, 44, -11.6), (-16, 50, -6.4), BONE)
    m.cube('staff_jaw', 'staff', (-21, 42.4, -11), (-17, 44, -7), BONE_D)
    m.cube('staff_eye_l', 'staff', (-19.6, 46, -11.9), (-18.2, 47.4, -11.5), RED); m.cube('staff_eye_r', 'staff', (-21.8, 46, -11.9), (-20.4, 47.4, -11.5), RED)
    for sgn, nm in ((1, 'l'), (-1, 'r')):
        ex = -19 + sgn * 3                                                   # skull side edge
        x0, x1 = (ex, ex + 3.2) if sgn > 0 else (ex - 3.2, ex)
        m.cube('staff_horn_lo_' + nm, 'staff', (x0, 46.4, -10.4), (x1, 48.2, -8.6), BONE)
        ux = ex + sgn * 3.2
        m.cube('staff_horn_up_' + nm, 'staff', (ux - 0.9 - (0.9 if sgn > 0 else 0) + (0.9 if sgn > 0 else 0), 48.2, -10.2), (ux + 0.9, 55.5, -8.6), BONE, rot=(0, 0, -sgn * 10), org=(ux, 48.2, -9.4))
    m.cube('staff_gem', 'staff', (-20.6, 56, -10.6), (-17.4, 60, -7.4), VIO, rot=(0, 45, 0), org=(-19, 58, -9))
    # --- soul flame hovering over the left palm (violet), raised hand
    m.cube('flame_base', 'forearm_l', (9.2, -1, 3), (13, 3, 6.6), VIO)
    m.cube('flame_mid', 'forearm_l', (9.8, 0, 6.6), (12.4, 2.6, 10.4), VIO)
    m.cube('flame_tip', 'forearm_l', (10.4, 0.6, 10.4), (11.8, 2, 14.4), (232, 200, 255))
    return m

if __name__ == '__main__':
    m = build(); out = HERE
    mod, im = m.bbmodel('near'); json.dump(mod, open(os.path.join(out, 'nameless_blockout_v2.bbmodel'), 'w'))
    mod2, im2 = m.bbmodel('near', name='nameless_blockout_v2_ref', extra=REF); json.dump(mod2, open(os.path.join(out, '_work_v2_ref.bbmodel'), 'w'))
    black = Image.new('RGBA', im.size, (0, 0, 0, 0))
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            if im.getpixel((x, y))[3]: black.putpixel((x, y), (0, 0, 0, 255))
    mod3, _ = m.bbmodel('near', tex_im=black, name='nameless_blockout_v2_black'); json.dump(mod3, open(os.path.join(out, '_work_v2_black.bbmodel'), 'w'))
    print(len(m.parts), 'cubes, quads<=', 6 * len(m.parts))

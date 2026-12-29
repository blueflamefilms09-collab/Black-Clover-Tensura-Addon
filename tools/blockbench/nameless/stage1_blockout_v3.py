"""Nameless STAGE 1, version 3 (owner: v2 'epic', but: no black things at the hands, the hand must HOLD the staff, forearms/hands must read as a skeleton,
the fit (armour/robe) redone, crown all the way round, chains in the Minecraft chain look, sceptre in Blender). v1 and v2 stay in the repo (rule 2).
Run: python3 tools/blockbench/nameless/stage1_blockout_v3.py"""
import json, os, random, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from nlib import Model, Image
from stage1_blockout import skeleton_rig, BONE, CLOTH, CLOTH_D, GOLD, HAIR, CHAIN, SPIKE, VIO, RED, STEEL, REF
from stage1_blockout_v2 import shred, BONE_D, VOID, TRIM
TEETH = (232, 226, 206); BELT = (96, 78, 44)
rnd = random.Random(7)

def chain_link(f, i, j, fw, fh):
    """Minecraft-chain look: a grey link with a hole in the middle of the two big faces (our own pixels, not the vanilla texture)"""
    if f in ('front', 'back') and 0 < i < fw - 1 and 0 < j < fh - 1: return 'CUT'
    return (150, 154, 160) if (i + j) % 2 == 0 else (104, 108, 116)

def flame(f, i, j, fw, fh):
    return (238, 214, 255) if (i + j) % 3 == 0 else ((170, 90, 255) if (i + j) % 3 == 1 else (110, 50, 210))

def build(with_pole=True):
    m = skeleton_rig(Model('nameless_blockout_v3', 320))
    m.bones['body']['rot'] = (0, 0, 0)
    m.bones['arm_l']['rot'] = (0, 0, 10); m.bones['arm_r']['rot'] = (0, 0, -6)
    m.bones['forearm_l']['rot'] = (-80, 0, 8); m.bones['forearm_r']['rot'] = (-90, 0, 0)
    # --- skeleton core (as v2)
    m.cube('pelvis', 'body', (-3.5, 12, -2), (3.5, 17.5, 2), BONE_D)
    m.cube('spine', 'chest', (-1.2, 17.5, 1.2), (1.2, 30, 3.6), BONE); m.cube('sternum', 'chest', (-0.9, 19, -3.8), (0.9, 29, -2.6), BONE)
    for i in range(4):
        y = 20 + i * 2.6; w = 6.2 - abs(i - 1.2) * 0.5
        m.cube('rib_l%d' % i, 'chest', (0.6, y, -3.8), (w, y + 1.3, -2.6), BONE); m.cube('rib_r%d' % i, 'chest', (-w, y, -3.8), (-0.6, y + 1.3, -2.6), BONE)
        m.cube('ribside_l%d' % i, 'chest', (w - 1.2, y, -3.8), (w, y + 1.3, 2.6), BONE); m.cube('ribside_r%d' % i, 'chest', (-w, y, -3.8), (-w + 1.2, y + 1.3, 2.6), BONE)
    m.cube('chest_void', 'chest', (-5.2, 18.5, -2.4), (5.2, 29, 2.4), VOID)
    m.cube('collar', 'chest', (-7.5, 28.4, -4), (7.5, 31, 4.2), CLOTH_D, trim=TRIM)
    m.cube('neck', 'head', (-1.6, 29.5, -1.6), (1.6, 33.5, 1.6), BONE)
    # --- skull (as v2)
    m.cube('skull', 'head', (-4.6, 34, -4.6), (4.6, 43.5, 4.2), BONE); m.cube('skull_top', 'head', (-3.8, 43.5, -3.6), (3.8, 44.6, 3.4), BONE)
    m.cube('brow_l', 'head', (0.4, 40.4, -5.6), (5, 42, -3.8), BONE_D, rot=(0, 0, -16), org=(2.7, 41.2, -4.7)); m.cube('brow_r', 'head', (-5, 40.4, -5.6), (-0.4, 42, -3.8), BONE_D, rot=(0, 0, 16), org=(-2.7, 41.2, -4.7))
    m.cube('socket_l', 'head', (1, 37.4, -5.3), (4.2, 40.4, -4.7), VOID); m.cube('socket_r', 'head', (-4.2, 37.4, -5.3), (-1, 40.4, -4.7), VOID)
    m.cube('eye_l', 'head', (1.6, 38, -5.6), (3.6, 39.6, -5.2), RED); m.cube('eye_r', 'head', (-3.6, 38, -5.6), (-1.6, 39.6, -5.2), RED)
    m.cube('cheek_l', 'head', (3.4, 34.6, -5.2), (4.9, 37.2, -3.4), BONE); m.cube('cheek_r', 'head', (-4.9, 34.6, -5.2), (-3.4, 37.2, -3.4), BONE)
    m.cube('hollow_l', 'head', (2.2, 35.2, -5.0), (3.4, 37.2, -4.7), VOID); m.cube('hollow_r', 'head', (-3.4, 35.2, -5.0), (-2.2, 37.2, -4.7), VOID)
    m.cube('nose', 'head', (-0.8, 36.2, -5.2), (0.8, 37.8, -4.8), VOID); m.cube('teeth_up', 'head', (-3, 34.2, -5.1), (3, 35.8, -4.4), TEETH)
    m.cube('jaw', 'jaw', (-3.4, 31.2, -4.8), (3.4, 34.4, 2.8), BONE_D); m.cube('teeth_lo', 'jaw', (-2.8, 33.4, -5.3), (2.8, 34.6, -4.6), TEETH); m.cube('chin', 'jaw', (-1.4, 30.4, -5.0), (1.4, 31.6, -3.8), BONE_D)
    # --- hood: deep cowl, flat stepped top (the crown now sits ON it all the way round)
    m.cube('hood_back', 'head', (-6.6, 30, 3.2), (6.6, 44, 7), CLOTH_D)
    m.cube('hood_l', 'head', (5.2, 30, -6.8), (6.8, 44.4, 3.4), CLOTH_D); m.cube('hood_r', 'head', (-6.8, 30, -6.8), (-5.2, 44.4, 3.4), CLOTH_D)
    m.cube('hood_top0', 'head', (-6.8, 43.4, -6.8), (6.8, 45.4, 7), CLOTH_D)
    m.cube('hood_trim_l', 'head', (5, 30.4, -7.2), (7, 44.6, -6.4), TRIM); m.cube('hood_trim_r', 'head', (-7, 30.4, -7.2), (-5, 44.6, -6.4), TRIM)
    # --- crown: a thick band that closes all round the hood, 16 spikes round it (front tallest), forehead point, gems
    Y0, Y1 = 45.4, 48.2
    m.cube('crown_f', 'head', (-7.6, Y0, -8.2), (7.6, Y1, -6.8), GOLD); m.cube('crown_b', 'head', (-7.6, Y0, 6.8), (7.6, Y1, 8.2), GOLD)
    m.cube('crown_l', 'head', (6.2, Y0, -6.8), (7.6, Y1, 6.8), GOLD); m.cube('crown_r', 'head', (-7.6, Y0, -6.8), (-6.2, Y1, 6.8), GOLD)
    m.cube('crown_rim_f', 'head', (-7.9, Y1, -8.5), (7.9, Y1 + .8, -6.5), TRIM); m.cube('crown_rim_b', 'head', (-7.9, Y1, 6.5), (7.9, Y1 + .8, 8.5), TRIM)
    m.cube('crown_rim_l', 'head', (6.2, Y1, -6.5), (8.2, Y1 + .8, 6.5), TRIM); m.cube('crown_rim_r', 'head', (-8.2, Y1, -6.5), (-6.2, Y1 + .8, 6.5), TRIM)
    m.cube('crown_top', 'head', (-6.3, Y1 - 0.2, -6.3), (6.3, Y1 + .2, 6.3), TRIM)
    m.cube('crown_point', 'head', (-0.9, 43.8, -8.4), (0.9, 47.6, -7.5), GOLD)
    sp = [(0, -7.5, 6.6), (-3.8, -7.5, 5), (3.8, -7.5, 5), (-7, -7.5, 4.2), (7, -7.5, 4.2), (-6.9, -3.5, 4.8), (6.9, -3.5, 4.8), (-6.9, 0, 5.4), (6.9, 0, 5.4),
          (-6.9, 3.5, 4.8), (6.9, 3.5, 4.8), (-7, 7.5, 4.2), (7, 7.5, 4.2), (-3.8, 7.5, 5), (3.8, 7.5, 5), (0, 7.5, 6)]
    for i, (x, z, h) in enumerate(sp):
        m.cube('crown_spike%d' % i, 'head', (x - .9, Y1 + .8, z - .9), (x + .9, Y1 + .8 + h, z + .9), GOLD)
    m.cube('crown_gem', 'head', (-0.9, 46, -8.5), (0.9, 47.6, -8.2), RED)
    m.cube('crown_gem_l', 'head', (-5, 46.2, -8.4), (-3.6, 47.4, -8.1), VIO); m.cube('crown_gem_r', 'head', (3.6, 46.2, -8.4), (5, 47.4, -8.1), VIO)
    # --- hair bunches (owner likes them)
    for k, (w, h, ox, rz) in enumerate(((3.6, 9, 8.4, -10), (3.2, 8, 9.2, -14), (2.4, 7, 10.2, -18), (1.4, 6, 11.2, -22))):
        y1 = 40 - sum(((9, 8, 7, 6)[j] * .92) for j in range(k))
        m.mirror('hair%d' % k, 'hair_l', 'hair_r', (ox + 1.6 - w / 2, y1 - h, -4), (ox + 1.6 + w / 2, y1, 0), HAIR, rot=(0, 0, rz), org=(7, 40, 0))
    # --- FIT: fitted ragged vest over the ribs (open front), gold belt and sash, shoulder mantle, no loose slabs
    m.cube('vest_back', 'chest', (-6.6, 17.6, 3.2), (6.6, 29.4, 4.8), CLOTH_D)
    m.mirror('vest_front', 'chest', 'chest', (3.2, 17.6, -4.8), (6.8, 29, -3.8), CLOTH, trim=TRIM)            # two front flaps, ribs show between them
    for i, ln in enumerate((9, 12)):
        shred(m, 'vest_tail_l%d' % i, 'chest', 5, 18.2, -4.4 - i * .01, ln, 3.2, 1.0, color=CLOTH, steps=3)
        shred(m, 'vest_tail_r%d' % i, 'chest', -5, 18.2, -4.4 - i * .01, ln - 1, 3.2, 1.0, color=CLOTH, steps=3)
    m.cube('belt', 'body', (-6.8, 15.4, -4.6), (6.8, 17.8, 4.6), BELT, trim=GOLD)
    m.cube('belt_buckle', 'body', (-1.6, 15.8, -5.2), (1.6, 17.4, -4.5), GOLD)
    m.cube('sash_front', 'robe_f', (-2.2, 0, -5.4), (2.2, 15.6, -4.2), CLOTH_D, trim=GOLD)                  # centre tabard
    m.cube('sash_back', 'robe_b', (-2.6, 0, 4.2), (2.6, 14.6, 5.4), CLOTH_D, trim=GOLD)
    # --- robe: three stepped skirt tiers (clean cone) each with a torn hem of tapering strips
    m.cube('robe_core', 'body', (-6.4, 7, -4.4), (6.4, 16, 4.4), CLOTH_D)
    for i in range(7):
        x = -9 + i * 3; ln = 16 + (4 if i % 2 else 0) + rnd.random() * 3
        shred(m, 'rf%d' % i, 'robe_f', x, 15.4, -4.8, ln, 5.4, 1.6, lean_x=x * 1.8, lean_z=8 + rnd.random() * 3, color=CLOTH if i % 2 else CLOTH_D)
        shred(m, 'rb%d' % i, 'robe_b', x, 15.4, 4.8, ln + 2, 5.4, 1.6, lean_x=x * 1.8, lean_z=-(8 + rnd.random() * 3), color=CLOTH_D)
    for i in range(3):
        z = -4 + i * 4; ln = 15 + rnd.random() * 5
        shred(m, 'rl%d' % i, 'robe_l', 7.4, 15.4, z, ln, 4.6, 1.6, lean_x=20, color=CLOTH)
        shred(m, 'rr%d' % i, 'robe_r', -7.4, 15.4, z, ln, 4.6, 1.6, lean_x=-20, color=CLOTH)
    # --- cape
    m.cube('cape_back', 'chest', (-8, 18, 4.8), (8, 30, 6), CLOTH, trim=TRIM)
    m.mirror('cape_front', 'chest', 'chest', (7.4, 20, -5.2), (9.4, 29.4, -3.8), CLOTH, trim=TRIM)
    # --- shoulders + sleeves that END AT THE ELBOW (short torn cuffs), bone arms below
    m.mirror('pauldron', 'arm_l', 'arm_r', (6.6, 28.6, -4.4), (12.6, 30.6, 4.4), GOLD)
    m.mirror('pauldron_spike', 'arm_l', 'arm_r', (9.4, 30.6, -1), (10.8, 36.6, 1), GOLD, rot=(0, 0, -12), org=(10, 30.6, 0))
    m.mirror('sleeve', 'arm_l', 'arm_r', (7.4, 19.4, -3.8), (13.4, 29, 3.8), CLOTH)
    m.mirror('cuff', 'arm_l', 'arm_r', (7, 18, -4.4), (13.8, 19.6, 4.4), TRIM)
    for i, (dx, ln) in enumerate(((8, 5.5), (10.4, 7.5), (12.8, 5))):
        shred(m, 'cuffshred_l%d' % i, 'arm_l', dx, 18.2, (-2.4, 0, 2.4)[i], ln, 3.6, 1.3, lean_x=5, color=CLOTH, steps=3)
        shred(m, 'cuffshred_r%d' % i, 'arm_r', -dx, 18.2, (-2.4, 0, 2.4)[i], ln, 3.6, 1.3, lean_x=-5, color=CLOTH, steps=3)
    # skeleton lower arm: elbow knob, two bones (radius + ulna), wrist knob, big SOLID hand (no fingers), wrist spike
    m.mirror('elbow', 'forearm_l', 'forearm_r', (9.8, 16.6, -2), (12.8, 19.2, 2), BONE)
    m.mirror('ulna', 'forearm_l', 'forearm_r', (9.6, 6, -1.8), (10.9, 17, -0.2), BONE)
    m.mirror('radius', 'forearm_l', 'forearm_r', (11.2, 6, 0.2), (12.4, 17, 1.8), BONE_D)
    m.mirror('wrist', 'forearm_l', 'forearm_r', (9.4, 5.2, -2.2), (12.9, 7, 2.2), BONE)
    m.mirror('hand', 'forearm_l', 'forearm_r', (8.6, -3, -3.2), (14, 5.4, 2.4), BONE)
    m.mirror('hand_knuckle', 'forearm_l', 'forearm_r', (8.6, -3.6, -3.8), (14, -1.6, 3), BONE_D)
    m.mirror('thumb', 'forearm_l', 'forearm_r', (7.2, -0.4, -1.6), (8.8, 3.8, 1.4), BONE, rot=(0, 0, 16), org=(8.6, 3.8, 0))
    m.mirror('spike', 'forearm_l', 'forearm_r', (12.6, 6, -0.8), (14.2, 13, 0.8), SPIKE, rot=(0, 0, 20), org=(13, 6, 0))
    # --- chains: Minecraft-chain links (3x4x1 with a hole), alternating turned 90 deg, crossing the chest
    for k in range(6):
        t = k / 5.0; x = -6.4 + 12.8 * t; y = 28.4 - 14.6 * t; z = -5.6 + (-0.4 if k % 2 else 0)
        yr = 90 if k % 2 else 0
        m.cube('chain_a%d' % k, 'chain', (x - 1.5, y - 2, z - .5), (x + 1.5, y + 2, z + .5), CHAIN, pat=chain_link, rot=(0, yr, -42), org=(x, y, z))
        m.cube('chain_b%d' % k, 'chain', (-x - 1.5, y - 2, z - 1.2), (-x + 1.5, y + 2, z - .2), CHAIN, pat=chain_link, rot=(0, yr, 42), org=(-x, y, z - .7))
    # --- soul flame on the left palm (palm up): a real flame, stacked tapering tongues, own violet glow
    m.cube('flame_base', 'forearm_l', (9.2, -1, 2.8), (13.2, 3, 6.4), VIO, pat=flame)
    m.cube('flame_mid', 'forearm_l', (9.6, -0.6, 6.4), (12.8, 2.6, 10.2), VIO, pat=flame)
    m.cube('flame_tip', 'forearm_l', (10.2, 0, 10.2), (12.2, 2, 13.8), VIO, pat=flame, rot=(0, 0, 14), org=(11.2, 1, 10.2))
    m.cube('flame_lick', 'forearm_l', (12.6, 0.2, 6.6), (13.8, 1.8, 10.2), VIO, pat=flame, rot=(0, 0, -20), org=(13.2, 1, 6.6))
    # --- sceptre PLACEHOLDER pole through the right fist (the real sceptre is the Blender mesh, shown on its own); axis = local z of the forearm
    if with_pole:
        m.cube('pole_placeholder', 'forearm_r', (-12.4, 0.2, -24), (-10.2, 2.4, 32), STEEL)
    return m

if __name__ == '__main__':
    m = build(); out = HERE
    mod, im = m.bbmodel('near'); json.dump(mod, open(os.path.join(out, 'nameless_blockout_v3.bbmodel'), 'w'))
    mod2, _ = m.bbmodel('near', name='nameless_blockout_v3_ref', extra=REF); json.dump(mod2, open(os.path.join(out, '_work_v3_ref.bbmodel'), 'w'))
    black = Image.new('RGBA', im.size, (0, 0, 0, 0))
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            if im.getpixel((x, y))[3]: black.putpixel((x, y), (0, 0, 0, 255))
    mod3, _ = m.bbmodel('near', tex_im=black, name='nameless_blockout_v3_black'); json.dump(mod3, open(os.path.join(out, '_work_v3_black.bbmodel'), 'w'))
    print(len(m.parts), 'cubes, quads<=', 6 * len(m.parts))

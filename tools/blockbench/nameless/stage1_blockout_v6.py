"""Nameless STAGE 1, version 6 (owner: hands/arms to fix, armour clipping, gem remade in Blender). v5 was: Nameless STAGE 1, version 5 (owner: crown = v2 crown again, hands cleaner, no crystal stick, the REAL Blender sceptre mesh shown in the hand). v4 was: Nameless STAGE 1, version 4 (owner: "looks good", fix: arms were BACKWARDS (now forward), v2 chains back, flowy cloth, sceptre visibly held + skull face, shrunk to fit). v3 (owner: v2 'epic', but: no black things at the hands, the hand must HOLD the staff, forearms/hands must read as a skeleton,
the fit (armour/robe) redone, crown all the way round, chains in the Minecraft chain look, sceptre in Blender). v1 and v2 stay in the repo (rule 2).
Run: python3 tools/blockbench/nameless/stage1_blockout_v3.py"""
import json, os, random, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from nlib import Model, Image
from stage1_blockout import skeleton_rig, BONE, CLOTH, CLOTH_D, GOLD, HAIR, CHAIN, SPIKE, VIO, RED, STEEL, REF
from stage1_blockout_v2 import shred, BONE_D, VOID, TRIM
import sceptre_spec as SP
TEETH = (232, 226, 206); BELT = (96, 78, 44)
rnd = random.Random(7)

def flow(m, name, bone, x, y_top, z, length, w, th, out=0, back=0, color=CLOTH, steps=5):
    """a flowing cloth strip: `steps` pieces, each leaning more than the last (quadratic), so it curves outward (z-rotation) and trails back (x-rotation), ending in a point"""
    y = y_top
    for i in range(steps):
        seg = length / steps; u = (i + 1) / steps
        ww = max(1.3, w * (1 - 0.65 * i / steps)); tt = max(0.9, th * (1 - 0.3 * i / steps))
        m.cube('%s_%d' % (name, i), bone, (x - ww / 2, y - seg, z - tt / 2), (x + ww / 2, y, z + tt / 2), color, rot=(-back * u * u, 0, out * u * u), org=(x, y_top, z))
        y -= seg * 0.97

def chain_link(f, i, j, fw, fh):
    """Minecraft-chain look: a grey link with a hole in the middle of the two big faces (our own pixels, not the vanilla texture)"""
    if f in ('front', 'back') and 0 < i < fw - 1 and 0 < j < fh - 1: return 'CUT'
    return (150, 154, 160) if (i + j) % 2 == 0 else (104, 108, 116)

def flame(f, i, j, fw, fh):
    return (238, 214, 255) if (i + j) % 3 == 0 else ((170, 90, 255) if (i + j) % 3 == 1 else (110, 50, 210))

def sceptre_mesh(txt, png, k=0.17, grip_y=80, fist=(-11.3, 1.5)):
    """the REAL Blender sceptre (mod mesh .txt + baked skin) as a Blockbench mesh element in bone forearm_r: staff (x, y, z) -> forearm-local (fx + x k, fy + z k, -(y - grip) k): staff up = local -z, staff front -z = local -y"""
    import uuid, base64
    verts, faces, n = {}, {}, 0
    for ln in open(txt):
        p = ln.split()
        if not p or p[0] != 'qn' or p[1] != '0': continue
        f = []; uv = {}
        for q in range(4):
            x, y, z, u, v = map(float, p[2 + q * 8: 7 + q * 8])
            vid = 'v%d' % (n * 4 + q); f.append(vid)
            verts[vid] = [round(fist[0] + x * k, 4), round(fist[1] + z * k, 4), round(-(y - grip_y) * k, 4)]; uv[vid] = [round(u * 4, 3), round(v * 4, 3)]
        faces['f%d' % n] = {'vertices': f, 'uv': uv, 'texture': 1}; n += 1
    el = {'name': 'sceptre_blender_mesh', 'type': 'mesh', 'uuid': str(uuid.uuid4()), 'origin': [0, 0, 0], 'rotation': [0, 0, 0], 'color': 0, 'vertices': verts, 'faces': faces}
    tex = {'path': '', 'name': 'nameless_sceptre.png', 'id': '1', 'width': 512, 'height': 512, 'uv_width': 512, 'uv_height': 512, 'render_mode': 'default', 'visible': True, 'internal': True, 'saved': False,
           'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(open(png, 'rb').read()).decode()}
    return el, tex, n

def attach(mod, el, tex, bone='forearm_r'):
    mod['elements'].append(el); mod['textures'].append(tex)
    def walk(g):
        if isinstance(g, dict):
            if g.get('name') == bone: g['children'].append(el['uuid']); return True
            return any(walk(c) for c in g['children'] if isinstance(c, dict))
        return False
    assert walk(mod['outliner'][0]), bone
    return mod

SCEP = os.environ.get('NAMELESS_SCEPTRE', os.path.join(HERE, 'sceptre_blender_trial'))

def build(with_pole=True):
    m = skeleton_rig(Model('nameless_blockout_v6', 384))
    m.bones['body']['rot'] = (0, 0, 0)
    m.bones['arm_l']['rot'] = (0, 0, 10); m.bones['arm_r']['rot'] = (0, 0, -6)
    m.bones['forearm_l']['rot'] = (94, 0, 4); m.bones['forearm_r']['rot'] = (90, 0, 0)      # POSITIVE x = forearms point FORWARD (-z); v1-v3 had them backwards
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
    # --- hood top + CROWN restored exactly from v2 (owner: 'the one I like best')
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
    for i in range(9):                                                                  # long front/back strips: curved (each step leans more), flaring out, trailing back
        x = -10 + i * 2.5; centre = 1 - abs(x) / 10.0
        ln = 20 + 4 * centre + rnd.random() * 4
        flow(m, 'rf%d' % i, 'robe_f', x, 15.4, -4.8, ln, 5.0, 1.5, out=x * 1.4, back=-6 * centre + 4, color=CLOTH if i % 2 else CLOTH_D)
        flow(m, 'rb%d' % i, 'robe_b', x, 15.4, 4.8, ln + 4, 5.0, 1.5, out=x * 1.4, back=-18 - 8 * centre, color=CLOTH_D)
    for i in range(4):
        z = -5 + i * 3.4; ln = 19 + rnd.random() * 6
        flow(m, 'rl%d' % i, 'robe_l', 7.4, 15.4, z, ln, 4.6, 1.5, out=26, back=-10 - i * 3, color=CLOTH)
        flow(m, 'rr%d' % i, 'robe_r', -7.4, 15.4, z, ln, 4.6, 1.5, out=-26, back=-10 - i * 3, color=CLOTH)
    for sgn, nm in ((1, 'l'), (-1, 'r')):                                               # two long sashes from the belt, trailing
        flow(m, 'sashtail_' + nm, 'robe_f', sgn * 5.5, 16, -5.2, 24, 2.6, 1.0, out=sgn * 10, back=-22, color=CLOTH, steps=6)
    # --- cape
    for i in range(7):
        x = -9 + i * 3; ln = 26 + rnd.random() * 6
        flow(m, 'cape%d' % i, 'chest', x, 30, 5.6, ln, 4.6, 1.2, out=x * 0.9, back=-14 - abs(x), color=CLOTH, steps=6)
    m.cube('cape_yoke', 'chest', (-9, 27.6, 4.4), (9, 30.4, 6.2), CLOTH, trim=TRIM)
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
    # skeleton hands, solid (no fingers): wrist bones, palm + heel, a row of knuckle bones, two-piece thumb
    m.cube('hand_l', 'forearm_l', (9.4, -0.6, -1.3), (13.2, 4.8, 1.3), BONE)
    m.cube('hand_l_heel', 'forearm_l', (9.8, 3.4, -1.7), (12.8, 5.2, 1.7), BONE_D)
    for i in range(4):
        m.cube('hand_l_knuckle%d' % i, 'forearm_l', (9.4 + i * 0.97, -1.2, -1.0), (10.3 + i * 0.97, -0.5, 1.0), BONE)
    m.cube('hand_l_thumb0', 'forearm_l', (8.2, 1.2, -0.9), (9.5, 4.2, 0.9), BONE, rot=(0, 0, 16), org=(9.4, 4.2, 0))
    m.cube('hand_l_thumb1', 'forearm_l', (7.2, -0.6, -0.8), (8.6, 1.6, 0.8), BONE_D, rot=(0, 0, 16), org=(9.4, 4.2, 0))
    m.cube('hand_r', 'forearm_r', (-13.8, -2.4, -2.6), (-8.8, 3.6, 2.6), BONE)                  # fist round the pole
    m.cube('hand_r_heel', 'forearm_r', (-13, 3.2, -2), (-9.6, 5.2, 2), BONE_D)
    for i in range(4):
        m.cube('hand_r_knuckle%d' % i, 'forearm_r', (-13.4, -3.6, -2.4 + i * 1.25), (-9.2, -2.3, -1.3 + i * 1.25), BONE_D)
    m.cube('hand_r_thumb', 'forearm_r', (-9.6, -1.8, -3.4), (-8.2, 3, -2.5), BONE)
    m.mirror('spike', 'forearm_l', 'forearm_r', (13, 5.6, -0.5), (14.1, 10.6, 0.5), SPIKE, rot=(0, 0, 25), org=(13.2, 5.6, 0))
    # --- chains: the v2 look the owner prefers (small flat links crossing the chest)
    for k in range(11):
        t = k / 10.0; x = -7 + 14 * t; y = 29 - 17 * t
        m.cube('chain_a%d' % k, 'chain', (x - .8, y - .6, -5.7 + (k % 2) * .5), (x + .8, y + .6, -4.7 + (k % 2) * .5), CHAIN, rot=(0, 0, -40), org=(x, y, -5))
        m.cube('chain_b%d' % k, 'chain', (-x - .8, y - .6, -6.4 + (k % 2) * .5), (-x + .8, y + .6, -5.4 + (k % 2) * .5), CHAIN, rot=(0, 0, 40), org=(-x, y, -5.4))
    # --- soul wisp floating over the open left palm: one glowing orb with three embers (clean, small)
    m.cube('wisp_core', 'forearm_l', (10.2, -0.8, -6.2), (12.4, 1.4, -4), VIO, pat=flame, rot=(0, 45, 0), org=(11.3, 0.3, -5.1))
    for i, (dx, dy, dz) in enumerate(((-1.6, 0.5, -8.2), (1.8, -0.4, -9), (0.2, 1, -10.6))):
        m.cube('wisp_ember%d' % i, 'forearm_l', (11.3 + dx - .5, 0.3 + dy - .5, dz - .5), (11.3 + dx + .5, 0.3 + dy + .5, dz + .5), (232, 200, 255))
    return m

if __name__ == '__main__':
    m = build(); out = HERE
    el, tex, nq = sceptre_mesh(os.path.join(SCEP, 'nameless_sceptre.txt'), os.path.join(SCEP, 'nameless_sceptre.png'))
    mod, im = m.bbmodel('near'); attach(mod, el, tex); json.dump(mod, open(os.path.join(out, 'nameless_blockout_v6.bbmodel'), 'w'))
    mod2, _ = m.bbmodel('near', name='nameless_blockout_v6_ref', extra=REF); attach(mod2, el, tex); json.dump(mod2, open(os.path.join(out, '_work_v6_ref.bbmodel'), 'w'))
    black = Image.new('RGBA', im.size, (0, 0, 0, 0))
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            if im.getpixel((x, y))[3]: black.putpixel((x, y), (0, 0, 0, 255))
    mod3, _ = m.bbmodel('near', tex_im=black, name='nameless_blockout_v6_black'); json.dump(mod3, open(os.path.join(out, '_work_v6_black.bbmodel'), 'w'))
    print(len(m.parts), 'cubes, quads<=', 6 * len(m.parts))

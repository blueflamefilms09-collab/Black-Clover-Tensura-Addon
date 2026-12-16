"""Nameless, King of the Dead - STAGE 2: finished model. NOT wired into the mod.
Takes the approved v6 shape (stage1_blockout_v6.py), paints the pixel textures (bone, cloth, gold, hair, iron; base / glow / berserk skins on ONE UV layout),
builds the far copy (LOD, few cubes, own small atlas), writes the 6 pose files, counts quads, makes the 64 px test.
Rule 15 fallback: .bbmodel written by script, every render made in the real web Blockbench (shot.js).
Run: python3 tools/blockbench/nameless/stage2_finished.py [outdir]      (writes sources + textures into tools/blockbench/nameless/stage2/ by default)
Worst case in game (drawing only): near model <= 6 quads per cube (cubes counted in the report), far copy ~ 1/8 of that, glow layer redraws the mesh once. No server cost."""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from nlib import Model, Image, hsh, tone, mixc
import stage1_blockout_v6 as V6
from stage1_blockout import skeleton_rig, BONE, CLOTH, CLOTH_D, GOLD, HAIR, CHAIN, SPIKE, VIO, RED, STEEL, REF
from stage1_blockout_v2 import BONE_D, VOID, TRIM
OUT = os.path.join(HERE, 'stage2')

# ------------------------------------------------------------------ pixel painters (pattern(f, i, j, fw, fh) -> colour | None | 'CUT')
def bone_p(base, berserk=False):
    def p(f, i, j, fw, fh):
        n = hsh(i, j, 11); c = base
        if hsh(i // 2, j // 3, 7) > 0.94: return tone(base, 0.62)                      # hairline crack
        if j == 0 and f not in ('top', 'bottom'): return tone(base, 1.12)               # lit edge
        if n > 0.9: return mixc(base, (250, 244, 224), 0.6)                             # chalky speckle
        if n < 0.1: return tone(base, 0.86)
        if j >= fh - 1 and f not in ('top', 'bottom'): return tone(base, 0.84)           # shaded lower edge
        return tone(base, 0.9) if berserk else c
    return p

def cloth_p(base, berserk=False):
    b = tone(base, 0.8) if berserk else base
    def p(f, i, j, fw, fh):
        s = (i + int(hsh(i // 3, 0, 2) * 3)) % 4                                        # long vertical folds
        k = (0.78, 1.0, 1.1, 0.95)[s] * (0.9 + 0.2 * hsh(i, j // 5, 3))
        if hsh(i, j, 5) > 0.965: k *= 0.55                                              # worn dark patch
        if j == 0 and f not in ('top', 'bottom'): k *= 0.8                               # shadow under the fold start
        return tone(b, k)
    return p

def gold_p(base):
    def p(f, i, j, fw, fh):
        n = hsh(i, j, 21)
        if j == 0 and f not in ('top', 'bottom'): return mixc(base, (255, 236, 150), 0.55)   # bright bevel
        if j >= fh - 1 and f not in ('top', 'bottom'): return tone(base, 0.62)
        if n > 0.93: return mixc(base, (255, 240, 170), 0.5)
        if n < 0.08: return tone(base, 0.8)
        return base
    return p

def hair_p(base):
    def p(f, i, j, fw, fh):
        s = (i * 2 + int(hsh(i, 0, 9) * 4)) % 5                                          # strands
        k = (1.0, 0.9, 1.06, 0.84, 0.96)[s] * (1.04 - 0.16 * j / max(1, fh - 1))
        return tone(base, k)
    return p

def iron_p(base, berserk=False):
    def p(f, i, j, fw, fh):
        n = hsh(i, j, 31)
        if berserk: return (255, int(60 + 120 * n), 40) if n > 0.5 else (200, 30, 30)    # red-hot links
        if n > 0.85: return tone(base, 1.25)
        if n < 0.2: return tone(base, 0.72)
        return base
    return p

def leather_p(base):
    def p(f, i, j, fw, fh): return tone(base, 0.8 if (i + j) % 5 == 0 else (1.08 if j == 0 else 1.0))
    return p

PAINT = {BONE: bone_p, BONE_D: bone_p, CLOTH: cloth_p, CLOTH_D: cloth_p, GOLD: gold_p, TRIM: gold_p, HAIR: hair_p, CHAIN: iron_p, STEEL: iron_p, (96, 78, 44): leather_p}

def paint_parts(m, berserk=False):
    for p in m.parts:
        if p['pat'] is not None: continue
        fn = PAINT.get(tuple(p['color']))
        if fn is None: continue
        p['pat'] = fn(p['color'], berserk) if fn in (bone_p, cloth_p, iron_p) else fn(p['color'])
    # glow skin colours: eyes, crown gem, wisp, (berserk) chains
    for p in m.parts:
        n = p['name']
        if n.startswith('eye_') or n == 'crown_gem': p['glow'] = (255, 90, 100) if berserk else (240, 58, 74)
        elif n.startswith('wisp_') or n.startswith('crown_gem_'): p['glow'] = (200, 130, 255)
        elif berserk and n.startswith('chain'): p['glow'] = lambda f, i, j, fw, fh: (255, 60, 40) if hsh(i, j, 33) > 0.3 else (255, 150, 90)
        elif n.startswith('hood_trim') and berserk: p['glow'] = (150, 40, 40)
    return m

# ------------------------------------------------------------------ far copy: the same look in ~50 cubes, own atlas
def build_far():
    m = skeleton_rig(Model('nameless_far', 192))
    m.bones['arm_l']['rot'] = (0, 0, 10); m.bones['arm_r']['rot'] = (0, 0, -6)
    m.bones['forearm_l']['rot'] = (94, 0, 4); m.bones['forearm_r']['rot'] = (90, 0, 0)
    m.cube('torso', 'chest', (-6.6, 17.5, -3.8), (6.6, 29.5, 4), BONE)
    m.cube('rib_front', 'chest', (-5.4, 19, -4.4), (5.4, 28, -3.6), VOID)
    m.cube('sternum', 'chest', (-0.9, 19, -4.8), (0.9, 29, -4.2), BONE)
    for i in range(3): m.cube('rib%d' % i, 'chest', (-5.2, 20.6 + i * 3, -4.8), (5.2, 21.8 + i * 3, -4.2), BONE)
    m.cube('collar', 'chest', (-7.5, 28.4, -4), (7.5, 31, 4.2), CLOTH_D)
    m.cube('skull', 'head', (-4.8, 31.2, -4.8), (4.8, 43.5, 4.4), BONE); m.cube('eye_l', 'head', (1.4, 37.6, -5.4), (3.8, 40, -4.9), RED); m.cube('eye_r', 'head', (-3.8, 37.6, -5.4), (-1.4, 40, -4.9), RED)
    m.cube('teeth', 'head', (-3, 33.4, -5.3), (3, 35.4, -4.9), (232, 226, 206))
    m.cube('hood_back', 'head', (-6.6, 30, 3.2), (6.6, 45.4, 7), CLOTH_D); m.cube('hood_l', 'head', (5.2, 30, -6.8), (6.8, 45.4, 3.4), CLOTH_D); m.cube('hood_r', 'head', (-6.8, 30, -6.8), (-5.2, 45.4, 3.4), CLOTH_D)
    m.cube('hood_top', 'head', (-6.8, 43.4, -6.8), (6.8, 45.8, 7), CLOTH_D)
    m.cube('crown_band', 'head', (-7.6, 46, -8), (7.6, 48.4, 8), GOLD)
    for i, (x, z, h) in enumerate(((0, -7.4, 6.5), (-6.6, -3, 4.4), (6.6, -3, 4.4), (-6.6, 3.5, 4), (6.6, 3.5, 4), (0, 7.4, 4.4))):
        m.cube('crown_sp%d' % i, 'head', (x - .9, 48.4, z - .9), (x + .9, 48.4 + h, z + .9), GOLD)
    m.mirror('hair', 'hair_l', 'hair_r', (8.4, 16, -4), (11.4, 41, 0), HAIR, rot=(0, 0, -12), org=(7, 40, 0))
    m.mirror('pauldron', 'arm_l', 'arm_r', (6.6, 28.6, -4.4), (12.6, 30.6, 4.4), GOLD)
    m.mirror('sleeve', 'arm_l', 'arm_r', (7.4, 18, -3.8), (13.4, 29, 3.8), CLOTH)
    m.mirror('forearm', 'forearm_l', 'forearm_r', (9.6, 5, -1.6), (12.8, 18, 1.6), BONE)
    m.cube('hand_l', 'forearm_l', (9, -3.6, -1.6), (13.6, 5.2, 1.6), BONE); m.cube('hand_r', 'forearm_r', (-13.8, -3, -2.6), (-8.8, 4, 2.6), BONE)
    m.cube('chain_a', 'chain', (-0.8, 12, -5.8), (0.8, 29, -4.8), CHAIN, rot=(0, 0, -40), org=(0, 20, -5.3)); m.cube('chain_b', 'chain', (-0.8, 12, -6.6), (0.8, 29, -5.6), CHAIN, rot=(0, 0, 40), org=(0, 20, -6.1))
    m.cube('belt', 'body', (-6.8, 15.4, -4.6), (6.8, 17.8, 4.6), (96, 78, 44))
    for i in range(5):
        x = -9 + i * 4.5; ln = 19 + (3 if i % 2 else 0)
        m.cube('rf%d' % i, 'robe_f', (x - 2.6, 15.4 - ln, -5.4), (x + 2.6, 15.4, -3.8), CLOTH if i % 2 else CLOTH_D, rot=(6, 0, x * 1.6), org=(x, 15.4, -4.6))
        m.cube('rb%d' % i, 'robe_b', (x - 2.6, 15.4 - ln - 3, 3.8), (x + 2.6, 15.4, 5.4), CLOTH_D, rot=(-16, 0, x * 1.6), org=(x, 15.4, 4.6))
    m.cube('robe_l', 'robe_l', (6.4, -4, -4.6), (8.4, 15.4, 4.6), CLOTH, rot=(0, 0, 24), org=(7.4, 15.4, 0)); m.cube('robe_r', 'robe_r', (-8.4, -4, -4.6), (-6.4, 15.4, 4.6), CLOTH, rot=(0, 0, -24), org=(-7.4, 15.4, 0))
    m.cube('cape', 'chest', (-8.5, 2, 4.8), (8.5, 30, 6), CLOTH, rot=(-12, 0, 0), org=(0, 30, 5))
    return m

# ------------------------------------------------------------------ poses (bone -> rotation deg). +x on arm/forearm = forward, +z on arm_l = outward/up, head +x = tilt back
POSES = {
    'idle':    {},
    'cross':   {'arm_l': (50, 0, -30), 'arm_r': (50, 0, 30), 'forearm_l': (105, 0, -55), 'forearm_r': (105, 0, 55), 'head': (-8, 0, 0)},
    'cast':    {'arm_r': (80, 0, -8), 'forearm_r': (20, 0, 0), 'arm_l': (40, 0, 22), 'forearm_l': (70, 0, 0), 'body': (-6, 0, 0)},
    'summon':  {'arm_l': (0, 0, 135), 'arm_r': (0, 0, -135), 'forearm_l': (25, 0, 8), 'forearm_r': (25, 0, -8), 'head': (14, 0, 0), 'jaw': (18, 0, 0)},
    'fist':    {'body': (-22, 0, 0), 'head': (12, 0, 0), 'arm_r': (95, 0, -4), 'forearm_r': (-5, 0, 0), 'arm_l': (-40, 0, 10), 'forearm_l': (60, 0, 0)},
    'berserk': {'body': (-18, 0, 0), 'head': (-12, 0, 0), 'jaw': (25, 0, 0), 'arm_l': (20, 0, 75), 'arm_r': (20, 0, -75), 'forearm_l': (60, 0, 12), 'forearm_r': (60, 0, -12), 'hair_l': (0, 0, 55), 'hair_r': (0, 0, -55)},
}

def main(out=OUT):
    os.makedirs(out, exist_ok=True)
    near = paint_parts(V6.build()); nberserk = paint_parts(V6.build(), berserk=True); far = paint_parts(build_far())
    el, tex, nq = V6.sceptre_mesh(os.path.join(V6.SCEP, 'nameless_sceptre.txt'), os.path.join(V6.SCEP, 'nameless_sceptre.png'))
    report = {}
    # near model: base / glow / berserk / berserk glow skins share one layout
    parts = near.select('near'); spots = near.layout(parts)
    for name, mm, glow in (('nameless_lich', near, False), ('nameless_lich_glow', near, True), ('nameless_lich_berserk', nberserk, False), ('nameless_lich_berserk_glow', nberserk, True)):
        mm.paint(mm.select('near'), mm.layout(mm.select('near')), glow=glow).save(os.path.join(out, name + '.png'))
    mod, im = near.bbmodel('near', name='nameless_lich'); json.dump(mod, open(os.path.join(out, 'nameless_lich.bbmodel'), 'w'))
    fparts = far.select('far'); far.paint(fparts, far.layout(fparts)).save(os.path.join(out, 'nameless_lich_far.png')); far.paint(fparts, far.layout(fparts), glow=True).save(os.path.join(out, 'nameless_lich_far_glow.png'))
    fmod, fim = far.bbmodel('far', name='nameless_lich_far'); json.dump(fmod, open(os.path.join(out, 'nameless_lich_far.bbmodel'), 'w'))
    report.update(near_cubes=len(parts), near_quads=6 * len(parts), far_cubes=len(fparts), far_quads=6 * len(fparts), sceptre_mesh_quads=nq, atlas=near.size, far_atlas=far.size)
    # pose files (+ sceptre mesh in the right hand); 'berserk' uses the berserk skin
    work = os.path.join(out, '_work'); os.makedirs(work, exist_ok=True)
    jobs = []
    import copy
    for k, pose in POSES.items():
        src = nberserk if k == 'berserk' else near
        pm, pim = src.bbmodel('near', name='nameless_pose_' + k, pose=pose, extra=REF)
        V6.attach(pm, copy.deepcopy(el), copy.deepcopy(tex)); path = os.path.join(work, 'pose_' + k + '.bbmodel'); json.dump(pm, open(path, 'w'))
        jobs.append({'file': path, 'out': os.path.join(work, 'pose_' + k), 'views': {'a': [-30, 14], 'b': [0, 0]}, 'ty': 28, 'dist': 150, 'tx': 14})
    for k, lod, mdl in (('near', 'near', near), ('far', 'far', far)):
        pm, _ = mdl.bbmodel(lod, name='nameless_' + k + '_ref', extra=REF)
        if k == 'near': V6.attach(pm, copy.deepcopy(el), copy.deepcopy(tex))
        path = os.path.join(work, 'view_' + k + '.bbmodel'); json.dump(pm, open(path, 'w'))
        jobs.append({'file': path, 'out': os.path.join(work, 'view_' + k), 'views': {'front': [0, 0], 'side': [90, 0], 'back': [180, 0], 'three': [-35, 16]}, 'ty': 28, 'dist': 150, 'tx': 14})
    json.dump(jobs, open(os.path.join(work, 'jobs.json'), 'w')); json.dump(report, open(os.path.join(out, 'report.json'), 'w'), indent=1)
    print(report)

if __name__ == '__main__':
    main(sys.argv[1] if len(sys.argv) > 1 else OUT)

"""Nameless: writes the art-kit files the generic arc renderer loads (arc_nameless.*) from the approved v6 shape: geometry (Blockbench's own Bedrock export), animations (idle, walk, run, attack, cast,
cast_big, hurt, transform, death, plus 'cross' for the entrance), skin and glow skin. The sceptre is NOT in the body geometry (it is the Blender weapon mesh, drawn in the hand by the weapon renderer).
Rule 15 fallback: the .bbmodel and its animations are written by script; Blockbench (web, headless) does the export so signs and pivots are Blockbench's own.
Run: python3 tools/blockbench/nameless/export_arc.py          (writes into src/main/resources/assets/anime_multiverse/{geo,animations,textures}/entity/arc_nameless*)"""
import json, os, subprocess, sys, uuid
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import stage2_finished as S2
import stage1_blockout_v6 as V6
RES = os.path.join(HERE, '..', '..', '..', 'src', 'main', 'resources', 'assets', 'anime_multiverse')

def groups(mod):
    out = {}
    def walk(g):
        if isinstance(g, dict):
            out[g['name']] = g['uuid']
            for c in g['children']: walk(c)
    walk(mod['outliner'][0]); return out

def clip(model, gid, name, length, loop, tracks):
    """tracks: {bone: [(time, rotation_abs_or_None, position_or_None), ...]}; rotations are ABSOLUTE (like the pose sheet), exported as offsets from the bone's rest rotation"""
    animators = {}
    for bone, keys in tracks.items():
        kfs = []
        rest = model.bones[bone]['rot']
        for t, rot, pos in keys:
            if rot is not None:
                off = [round(rot[i] - rest[i], 3) for i in range(3)]
                kfs.append({'channel': 'rotation', 'data_points': [{'x': off[0], 'y': off[1], 'z': off[2]}], 'uuid': str(uuid.uuid4()), 'time': t, 'color': -1, 'interpolation': 'catmullrom'})
            if pos is not None:
                kfs.append({'channel': 'position', 'data_points': [{'x': pos[0], 'y': pos[1], 'z': pos[2]}], 'uuid': str(uuid.uuid4()), 'time': t, 'color': -1, 'interpolation': 'catmullrom'})
        animators[gid[bone]] = {'name': bone, 'type': 'bone', 'keyframes': kfs}
    return {'uuid': str(uuid.uuid4()), 'name': name, 'loop': loop, 'override': False, 'length': length, 'snapping': 24, 'selected': False, 'anim_time_update': '', 'blend_weight': '', 'start_delay': '', 'loop_delay': '', 'animators': animators}

def clips(m, gid):
    R = lambda b: m.bones[b]['rot']
    z = (0, 0, 0)
    def r(b, dx=0, dy=0, dz=0):
        x, y, zz = R(b); return (x + dx, y + dy, zz + dz)
    C = []
    # idle: weightless float, hair / robe lag, jaw opens a little
    C.append(clip(m, gid, 'idle', 3.2, 'loop', {
        'body': [(0, r('body'), (0, 0, 0)), (1.6, r('body', -2), (0, 1.5, 0)), (3.2, r('body'), (0, 0, 0))],
        'hair_l': [(0, r('hair_l'), None), (1.6, r('hair_l', 0, 0, 7), None), (3.2, r('hair_l'), None)],
        'hair_r': [(0, r('hair_r'), None), (1.6, r('hair_r', 0, 0, -7), None), (3.2, r('hair_r'), None)],
        'jaw': [(0, r('jaw'), None), (1.6, r('jaw', 4), None), (3.2, r('jaw'), None)],
        'robe_b': [(0, r('robe_b'), None), (1.6, r('robe_b', -8), None), (3.2, r('robe_b'), None)],
        'robe_f': [(0, r('robe_f'), None), (1.6, r('robe_f', 3), None), (3.2, r('robe_f'), None)],
        'arm_l': [(0, r('arm_l'), None), (1.6, r('arm_l', 3, 0, 2), None), (3.2, r('arm_l'), None)],
        'forearm_l': [(0, r('forearm_l'), None), (1.6, r('forearm_l', 4), None), (3.2, r('forearm_l'), None)]}))
    glide = lambda name, ln, lean, bob: clip(m, gid, name, ln, 'loop', {
        'body': [(0, r('body', lean), (0, 0, 0)), (ln / 2, r('body', lean - 3), (0, bob, 0)), (ln, r('body', lean), (0, 0, 0))],
        'robe_b': [(0, r('robe_b', -22), None), (ln / 2, r('robe_b', -30), None), (ln, r('robe_b', -22), None)],
        'robe_f': [(0, r('robe_f', -10), None), (ln, r('robe_f', -10), None)],
        'hair_l': [(0, r('hair_l', -20), None), (ln, r('hair_l', -20), None)], 'hair_r': [(0, r('hair_r', -20), None), (ln, r('hair_r', -20), None)],
        'head': [(0, r('head', -lean), None), (ln, r('head', -lean), None)]})
    C.append(glide('walk', 1.6, -10, 1.0)); C.append(glide('run', 0.9, -18, 1.6))
    # attack: Bone Fist with the left hand (the right holds the sceptre): wind up, hit at 0.72 s
    C.append(clip(m, gid, 'attack', 0.9, 'once', {
        'body': [(0, r('body'), None), (0.45, r('body', 14), None), (0.72, r('body', -26), (0, 0, -3)), (0.9, r('body'), (0, 0, 0))],
        'arm_l': [(0, r('arm_l'), None), (0.45, (-50, 0, 10), None), (0.72, (95, 0, 4), None), (0.9, r('arm_l'), None)],
        'forearm_l': [(0, r('forearm_l'), None), (0.45, (60, 0, 8), None), (0.72, (6, 0, 0), None), (0.9, r('forearm_l'), None)],
        'head': [(0, r('head'), None), (0.72, r('head', 10), None), (0.9, r('head'), None)]}))
    # cast: one open hand (the left), the staff stays still
    C.append(clip(m, gid, 'cast', 1.2, 'loop', {
        'arm_l': [(0, r('arm_l'), None), (0.4, (60, 0, 22), None), (0.8, (66, 0, 24), None), (1.2, r('arm_l'), None)],
        'forearm_l': [(0, r('forearm_l'), None), (0.4, (70, 0, 0), None), (0.8, (76, 0, 0), None), (1.2, r('forearm_l'), None)],
        'body': [(0, r('body'), None), (0.6, r('body', -6), None), (1.2, r('body'), None)]}))
    # cast_big: the summon, both arms up and out, head back, jaw open
    C.append(clip(m, gid, 'cast_big', 2.4, 'once', {
        'arm_l': [(0, r('arm_l'), None), (0.8, (0, 0, 135), None), (1.8, (0, 0, 135), None), (2.4, r('arm_l'), None)],
        'arm_r': [(0, r('arm_r'), None), (0.8, (0, 0, -135), None), (1.8, (0, 0, -135), None), (2.4, r('arm_r'), None)],
        'forearm_l': [(0, r('forearm_l'), None), (0.8, (25, 0, 8), None), (1.8, (25, 0, 8), None), (2.4, r('forearm_l'), None)],
        'forearm_r': [(0, r('forearm_r'), None), (0.8, (25, 0, -8), None), (1.8, (25, 0, -8), None), (2.4, r('forearm_r'), None)],
        'head': [(0, r('head'), None), (0.8, r('head', 14), None), (1.8, r('head', 14), None), (2.4, r('head'), None)],
        'jaw': [(0, r('jaw'), None), (0.8, r('jaw', 18), None), (1.8, r('jaw', 18), None), (2.4, r('jaw'), None)]}))
    C.append(clip(m, gid, 'hurt', 0.45, 'once', {
        'body': [(0, r('body'), None), (0.12, r('body', 12), (0, 0, 1.5)), (0.45, r('body'), (0, 0, 0))],
        'head': [(0, r('head'), None), (0.12, r('head', 10), None), (0.45, r('head'), None)]}))
    # transform: the berserk, curl forward then burst out, hair up, jaw open (holds the last pose)
    C.append(clip(m, gid, 'transform', 3.0, 'hold', {
        'body': [(0, r('body'), None), (1.2, (-18, 0, 0), (0, -1, 0)), (3.0, (-18, 0, 0), (0, 0, 0))],
        'head': [(0, r('head'), None), (1.2, (-12, 0, 0), None), (3.0, (-12, 0, 0), None)],
        'jaw': [(0, r('jaw'), None), (1.8, (25, 0, 0), None), (3.0, (25, 0, 0), None)],
        'arm_l': [(0, r('arm_l'), None), (1.2, (40, 0, 10), None), (2.0, (20, 0, 75), None), (3.0, (20, 0, 75), None)],
        'arm_r': [(0, r('arm_r'), None), (1.2, (40, 0, -6), None), (2.0, (20, 0, -75), None), (3.0, (20, 0, -75), None)],
        'forearm_l': [(0, r('forearm_l'), None), (2.0, (60, 0, 12), None), (3.0, (60, 0, 12), None)], 'forearm_r': [(0, r('forearm_r'), None), (2.0, (60, 0, -12), None), (3.0, (60, 0, -12), None)],
        'hair_l': [(0, r('hair_l'), None), (2.0, (0, 0, 55), None), (3.0, (0, 0, 55), None)], 'hair_r': [(0, r('hair_r'), None), (2.0, (0, 0, -55), None), (3.0, (0, 0, -55), None)]}))
    # death: the fall apart: arms drop, the robe sinks, the head bows (holds the last pose)
    C.append(clip(m, gid, 'death', 2.8, 'hold', {
        'body': [(0, r('body'), (0, 0, 0)), (1.4, r('body', -8), (0, -3, 0)), (2.8, r('body', -14), (0, -7, 0))],
        'head': [(0, r('head'), None), (1.4, r('head', -14), None), (2.8, r('head', -26), None)],
        'arm_l': [(0, r('arm_l'), None), (2.0, (0, 0, 4), None), (2.8, (0, 0, 2), None)], 'arm_r': [(0, r('arm_r'), None), (2.0, (0, 0, -4), None), (2.8, (0, 0, -2), None)],
        'forearm_l': [(0, r('forearm_l'), None), (2.0, (10, 0, 0), None), (2.8, (4, 0, 0), None)], 'forearm_r': [(0, r('forearm_r'), None), (2.0, (10, 0, 0), None), (2.8, (4, 0, 0), None)],
        'robe_f': [(0, r('robe_f'), None), (2.8, r('robe_f', 6), None)], 'robe_b': [(0, r('robe_b'), None), (2.8, r('robe_b', -6), None)]}))
    # cross: the entrance, arms crossed over the chest (held)
    C.append(clip(m, gid, 'cross', 2.0, 'hold', {
        'arm_l': [(0, r('arm_l'), None), (1.0, (50, 0, -30), None), (2.0, (50, 0, -30), None)], 'arm_r': [(0, r('arm_r'), None), (1.0, (50, 0, 30), None), (2.0, (50, 0, 30), None)],
        'forearm_l': [(0, r('forearm_l'), None), (1.0, (105, 0, -55), None), (2.0, (105, 0, -55), None)], 'forearm_r': [(0, r('forearm_r'), None), (1.0, (105, 0, 55), None), (2.0, (105, 0, 55), None)],
        'head': [(0, r('head'), None), (1.0, r('head', -8), None), (2.0, r('head', -8), None)]}))
    return C

def main():
    m = S2.paint_parts(V6.build(with_pole=False))
    mod, _ = m.bbmodel('near', name='arc_nameless')
    gid = groups(mod)
    mod['animations'] = clips(m, gid)
    work = os.path.join(HERE, 'stage2', '_work'); os.makedirs(work, exist_ok=True)
    src = os.path.join(work, 'arc_nameless.bbmodel'); json.dump(mod, open(src, 'w'))
    geo = os.path.join(RES, 'geo', 'entity', 'arc_nameless.geo.json'); anim = os.path.join(RES, 'animations', 'entity', 'arc_nameless.animation.json')
    subprocess.check_call(['node', os.path.join(HERE, 'export_arc.js'), src, geo, anim, 'arc_nameless'])
    # the skins: base + glow on the same layout as the geometry
    parts = m.select('near'); spots = m.layout(parts)
    tex = os.path.join(RES, 'textures', 'entity')
    m.paint(parts, spots).save(os.path.join(tex, 'arc_nameless.png')); m.paint(parts, spots, glow=True).save(os.path.join(tex, 'arc_nameless_glow.png'))
    print('written', geo, anim)

if __name__ == '__main__':
    main()

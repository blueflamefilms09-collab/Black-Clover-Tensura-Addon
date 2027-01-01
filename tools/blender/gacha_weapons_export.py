"""Exports the approved Blender weapons (docs/owner/art/weapons/<npc>/weapon.glb) into the mod's weapon mesh format.
Run from the repo root:  python3 tools/blender/gacha_weapons_export.py            (all seven)   or   ... <npc id>
Writes assets/anime_multiverse/weapon_meshes/<item>.txt, textures/entity/weapon/<item>.png (+ _glow.png), textures/item/<item>.png (16x16 icon from weapon_side.png).
Method: the GLB is imported (rest pose), each polygon is triangulated then re-joined to quads, vertices go from Blender (z up, metres) to mesh space (y along the weapon, cm),
the pixel textures of the materials (16x16 each) are packed as 16-pixel tiles of one 128x128 skin, and the UVs are the same box projection the Blender materials used.
Spin animations (orbit rings, stars) are not exported: the mesh is the rest pose. Emissive materials also go to the glow layer."""
import os, sys, math
import bpy, bmesh
import numpy as np
from PIL import Image
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
RES = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'anime_multiverse')
# npc id -> (item id, target length in blocks, grip fraction, place angle)
ITEMS = {
    'ember_archmage': ('emberwake_staff', 1.9, 0.0),
    'winterfang': ('rimefang_dagger', 0.75, 0.0),
    'hollow_star': ('starless_orrery', 1.9, 0.0),
    'last_bulwark': ('bastion_aegis', 1.25, 0.0),
    'crimson_sovereign': ('sanguine_regalia', 1.5, 0.0),
    'veil_empress': ('veilbow', 1.3, 0.0),
    'fenrir': ('brokenbond', 1.4, 0.0),
}
TILE = 16
FLIP_BOW = False      # main's 6.53.1 rest mesh of the Veilbow is NOT turned half a turn; the stages follow that mesh (flip it here, and in main's mesh, only when the owner says the belly faces the wrong way)
# spinning groups: npc -> [(object-name prefixes, degrees per tick, start phase)]. Each becomes an `orbit` group (layer 3, 4 ...) of the mesh turning about the vertical axis through the head (WeaponUpgrade.draw).
SPIN = {
    'ember_archmage': [(('orbit_ring', 'rune'), 2.0, 0.0), (('mote',), -3.0, 0.0)],
    'hollow_star': [(('star',), 2.5, 0.0)],
}
SPIN_CENTRE = {'ember_archmage': 2.62, 'hollow_star': 2.74}      # the head's height (OZ of gacha_weapons_v4.py), Blender metres

def material_tile(m):
    """16x16 RGBA tile of a material, and whether it glows."""
    img = None
    for n in m.node_tree.nodes:
        if n.type == 'TEX_IMAGE' and n.image and n.image.size[0] == 16: img = n.image
    glow = False; col = (0.7, 0.7, 0.7, 1)
    for n in m.node_tree.nodes:
        if n.type == 'BSDF_PRINCIPLED':
            col = tuple(n.inputs['Base Color'].default_value)
            es = n.inputs['Emission Strength'].default_value; ec = n.inputs['Emission Color'].default_value
            if es >= 2.0 and max(ec[:3]) > 0.05: glow = True; col = tuple(ec)
        if n.type == 'EMISSION': glow = True; col = tuple(n.inputs['Color'].default_value)
    if img is not None:
        a = np.array(img.pixels[:], dtype=np.float32).reshape(16, 16, 4)[::-1]
        a = np.clip(a, 0, 1)
        if glow: a = np.ones_like(a) * np.array([*col[:3], 1])
    else:
        a = np.ones((16, 16, 4), np.float32) * np.array([*col[:3], 1])
    srgb = lambda c: np.where(c <= 0.0031308, c * 12.92, 1.055 * np.power(np.maximum(c, 1e-6), 1 / 2.4) - 0.055)
    out = a.copy(); out[..., :3] = srgb(a[..., :3]) if img is None or glow else a[..., :3]
    return (np.clip(out, 0, 1) * 255).astype(np.uint8), glow

def role_of(name):
    """Veilbow part roles for the draw stages: limbs (and what rides them) flex, the string becomes a V, the nock glow follows the string, the rest stays."""
    if name.startswith('string'): return 'string'
    if name.startswith('nock'): return 'nock'
    if name.startswith(('limb', 'tipcap', 'Cone')): return 'limb'
    return 'static'

def split_string(quads, n=12):
    """The string of the rest mesh is one long box; the draw stages need it cut into slices along its length so it can bend into a V (the rest mesh keeps the long quads)."""
    out = []
    for mi, vs, nrm, grp, role in quads:
        if role != 'string':
            out.append((mi, vs, nrm, grp, role)); continue
        a, b, c, d = vs
        if abs(a[2] - b[2]) + abs(d[2] - c[2]) >= abs(b[2] - c[2]) + abs(a[2] - d[2]) and abs(a[2] - b[2]) > 0.05:
            e0, e1 = (a, b), (d, c)                       # long edges a-b and d-c
        elif abs(b[2] - c[2]) > 0.05:
            e0, e1 = (b, c), (a, d)
        else:
            out.append((mi, vs, nrm, grp, role)); continue
        for i in range(n):
            t0, t1 = i / n, (i + 1) / n
            p0, p1 = e0[0] + (e0[1] - e0[0]) * t0, e0[0] + (e0[1] - e0[0]) * t1
            q0, q1 = e1[0] + (e1[1] - e1[0]) * t0, e1[0] + (e1[1] - e1[0]) * t1
            sub = [p0, p1, q1, q0] if e0 == (a, b) else [p0, p1, q1, q0]
            out.append((mi, sub, nrm, grp, role))
    return out

def _mesh_pt(v, xc, yc, zmin, k):
    """Blender point -> mesh space of the Veilbow (the same transform as the quad loop, with the half turn of the bow)."""
    x, y, z = (v[0] - xc) * k, (v[2] - zmin) * k, -(v[1] - yc) * k
    return (-x, y, -z) if FLIP_BOW else (x, y, z)

def bow_rig(quads, xc, yc, zmin, k):
    """Measures the Veilbow: the middle and half length of the limbs (y), which side of the limbs the string is on (the archer's side), and the draw and flex distances."""
    L = [_mesh_pt(v, xc, yc, zmin, k) for _, vs, _, _, r in quads if r == 'limb' for v in vs]
    S = [_mesh_pt(v, xc, yc, zmin, k) for _, vs, _, _, r in quads if r == 'string' for v in vs]
    ys = [p[1] for p in L]; ymid = (min(ys) + max(ys)) / 2; half = (max(ys) - min(ys)) / 2
    lx = sum(p[0] for p in L) / len(L); sx = sum(p[0] for p in S) / len(S)
    sgn = 1.0 if sx > lx else -1.0
    return {'ymid': ymid, 'half': half, 'sgn': sgn, 'draw': 0.30 * 2 * half, 'flex': 0.075 * 2 * half}

def bow_deform(r, p, role, f):
    """One mesh point of a part at pull f (0..1): limbs bend their tips toward the archer, the string becomes a V pulled to the nock, the nock glow rides the string centre."""
    if role == 'static' or role is None: return p
    t = min(1.0, abs(p[1] - r['ymid']) / r['half'])
    bend = r['sgn'] * f * r['flex'] * t ** 1.6
    if role == 'limb': return (p[0] + bend, p[1], p[2])
    pull = r['sgn'] * f * r['draw'] * (1.0 - t)
    if role == 'string': return (p[0] + bend + pull, p[1], p[2])
    return (p[0] + pull, p[1], p[2])                      # nock

def export(npc):
    item, blocks, _ = ITEMS[npc]
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=os.path.join(ROOT, 'docs', 'owner', 'art', 'weapons', npc, 'weapon.glb'))
    dg = bpy.context.evaluated_depsgraph_get()
    mats = []; tiles = []; glows = []
    quads = []   # (matindex, [verts(4) in blender metres], normal)
    obs = [o for o in bpy.data.objects if o.type == 'MESH']
    if npc == 'winterfang':                           # the pair is two daggers side by side: the item is one of them (the follower holds it in both hands)
        obs = [o for o in obs if sum((o.matrix_world @ v.co).x for v in o.data.vertices) / max(1, len(o.data.vertices)) > 0]
    spins = SPIN.get(npc, [])
    for ob in obs:
        grp = next((gi for gi, (pre, _, _) in enumerate(spins) if ob.name.startswith(pre)), None)
        me = bmesh.new(); me.from_mesh(ob.data); me.transform(ob.matrix_world)
        bmesh.ops.triangulate(me, faces=me.faces[:], quad_method='BEAUTY', ngon_method='BEAUTY')
        bmesh.ops.join_triangles(me, faces=me.faces[:], angle_face_threshold=math.radians(1), angle_shape_threshold=math.radians(25))
        for f in me.faces:
            m = ob.data.materials[f.material_index] if ob.data.materials else None
            if m is None: continue
            if m.name not in mats:
                mats.append(m.name); t, g = material_tile(m); tiles.append(t); glows.append(g)
            vs = [v.co.copy() for v in f.verts]
            if len(vs) == 3: vs.append(vs[2].copy())
            elif len(vs) > 4: continue
            quads.append((mats.index(m.name), vs, f.normal.copy(), grp, role_of(ob.name) if npc == 'veil_empress' else None))
        me.free()
    allv = np.array([[v[0], v[1], v[2]] for _, vs, _, _, _ in quads for v in vs])
    zmin, zmax = allv[:, 2].min(), allv[:, 2].max(); xc = (allv[:, 0].min() + allv[:, 0].max()) / 2; yc = (allv[:, 1].min() + allv[:, 1].max()) / 2
    k = 100.0                                         # cm: one Blender metre = 100 units; `place` scales it to blocks
    height = (zmax - zmin) * k
    assert len(tiles) <= 64, 'too many materials'
    skin = np.zeros((128, 128, 4), np.uint8); gskin = np.zeros((128, 128, 4), np.uint8)
    for i, t in enumerate(tiles):
        x, y = (i % 8) * TILE, (i // 8) * TILE
        skin[y:y + TILE, x:x + TILE] = t
        if glows[i]: gskin[y:y + TILE, x:x + TILE] = t
    S = 9.0                                           # texture repeats per Blender metre of the box projection
    def make_lines(pull):
      lines = []
      for mi, vs, n, grp, role in (split_string(quads) if pull else quads):
          pts = [((v[0] - xc) * k, (v[2] - zmin) * k, -(v[1] - yc) * k) for v in vs]      # mesh space: y along the weapon, z toward the viewer
          nn = (n[0], n[2], -n[1])
          if npc == 'veil_empress' and FLIP_BOW:             # a bow belly must face up-left like vanilla's (BowDisplayGuardTest): turn it half a turn about its limb axis
              pts = [(-p[0], p[1], -p[2]) for p in pts]; nn = (-nn[0], nn[1], -nn[2])
          if pull: pts = [bow_pull(p, role, pull) for p in pts]
          ax = max(range(3), key=lambda a: abs((n[0], n[1], n[2])[a]))
          def proj(v):
              return ((v[1], v[2]), (v[0], v[2]), (v[0], v[1]))[ax]
          uv = [proj(v) for v in vs]
          u0 = min(p[0] for p in uv) * S; v0 = min(p[1] for p in uv) * S
          us = [p[0] * S - math.floor(u0) for p in uv]; vv = [p[1] * S - math.floor(v0) for p in uv]
          sc = max(1.0, max(us), max(vv)); tx, ty = (mi % 8) * TILE, (mi // 8) * TILE
          coords = []
          for a, b in zip(us, vv):
              coords.append((tx + 0.5 + min(a / sc, 1) * (TILE - 1), ty + 0.5 + min(b / sc, 1) * (TILE - 1)))
          row = lambda layer: 'q %d ' % layer + ' '.join('%.3f %.3f %.3f %.3f %.3f' % (p[0], p[1], p[2], c[0], c[1]) for p, c in zip(pts, coords)) + ' %.4f %.4f %.4f' % nn
          if grp is not None: lines.append(row(3 + grp)); continue          # a spinning group: its own layer, glow handled by the orbit line
          lines.append(row(0))
          if glows[mi]: lines.append(row(2))
      return lines
    BOW = bow_rig(quads, xc, yc, zmin, k) if npc == 'veil_empress' else None
    def bow_pull(p, role, f): return bow_deform(BOW, p, role, f)
    lines = make_lines(0.0)
    scale = blocks / height
    orbit = []
    if spins:
        cy = (SPIN_CENTRE[npc] - zmin) * k; cx = (0.0 - xc) * k; cz = -(0.0 - yc) * k       # the head sits on the Blender z axis
        for gi, (_, speed, phase) in enumerate(spins):
            orbit.append('orbit %d %.3f %.3f %.3f 0 1 0 %.3f %.3f 1' % (3 + gi, cx, cy, cz, speed, phase))
    head = ['# made in Blender (tools/blender/gacha_weapons_export.py from docs/owner/art/weapons/%s/weapon.glb); %d quads' % (npc, len(quads)),
            'place 0.15000 0.13000 45.000 %.6f 0.000' % scale, 'grip 0.120', 'orient manual', 'glow FFFFFF 0.12 0.6 1.0'] + orbit
    os.makedirs(os.path.join(RES, 'weapon_meshes'), exist_ok=True); os.makedirs(os.path.join(RES, 'textures', 'entity', 'weapon'), exist_ok=True)
    open(os.path.join(RES, 'weapon_meshes', item + '.txt'), 'w', newline='\n').write('\n'.join(head + lines) + '\n')
    if BOW:                                           # the draw stages (client/relics/item/ItemStateVariants picks _pull1.._pull3 by the pull, like every relic bow)
        for suffix, f in (('_pull1', 0.30), ('_pull2', 0.75), ('_pull3', 1.00)):
            open(os.path.join(RES, 'weapon_meshes', item + suffix + '.txt'), 'w', newline='\n').write('\n'.join(head + make_lines(f)) + '\n')
    Image.fromarray(skin).save(os.path.join(RES, 'textures', 'entity', 'weapon', item + '.png'), optimize=True)
    Image.fromarray(gskin).save(os.path.join(RES, 'textures', 'entity', 'weapon', item + '_glow.png'), optimize=True)
    if os.path.exists(os.path.join(RES, 'textures', 'item', item + '.png')): return      # keep the icon made by gacha_weapon_icons.py
    side = Image.open(os.path.join(ROOT, 'docs', 'owner', 'art', 'weapons', npc, 'weapon.png')).convert('RGBA')
    bb = side.getbbox() or (0, 0, side.width, side.height); c = side.crop(bb); s = 14 / max(c.size)
    c = c.resize((max(1, round(c.width * s)), max(1, round(c.height * s))), Image.NEAREST); icon = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); icon.paste(c, ((16 - c.width) // 2, (16 - c.height) // 2), c)
    os.makedirs(os.path.join(RES, 'textures', 'item'), exist_ok=True); icon.save(os.path.join(RES, 'textures', 'item', item + '.png'))
    print(npc, item, 'quads', len(quads), 'materials', len(tiles), 'height_cm %.0f' % height, 'scale %.5f' % scale)

if __name__ == '__main__':
    ids = [a for a in sys.argv[1:] if a in ITEMS] or list(ITEMS)
    for i in ids: export(i)

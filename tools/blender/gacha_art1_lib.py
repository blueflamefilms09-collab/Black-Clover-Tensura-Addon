"""LANE ART-1 shared Blender helpers for the gacha NPC weapons/props (modelled in Blender via bpy, rendered with Cycles, exported as GLB).
Uses bl_lib materials; adds: scene() with a studio look, faceted rocks, bevelled boxes, emissive runes, glow, render()."""
import math, os, sys, random
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
sys.path.insert(0, HERE)
import bpy, bmesh  # noqa: E402
import bl_lib as bl  # noqa: E402
from mathutils import Vector, Euler, Matrix  # noqa: E402

rgb = bl.rgb
def M(name, c, metal=0.0, rough=0.5, emit=None, strength=0.0, **k): return bl.mat(name, rgb(*c) if len(c) == 3 and max(c) > 1 else c, metal, rough, emit=(rgb(*emit) if emit else None), strength=strength, **k)

def scene(bg=(14, 14, 20), key=4.0, rim=(1.0, .75, .5), samples=48, size=(900, 900)):
    sc = bl.reset(samples=samples)
    w = sc.world; w.node_tree.nodes["Background"].inputs["Color"].default_value = (bg[0] / 255, bg[1] / 255, bg[2] / 255, 1); w.node_tree.nodes["Background"].inputs["Strength"].default_value = 0.7
    for n in list(w.node_tree.nodes):
        if n.name not in ("Background", "World Output"): w.node_tree.nodes.remove(n)
    w.node_tree.links.new(w.node_tree.nodes["Background"].outputs[0], w.node_tree.nodes["World Output"].inputs[0])
    def light(kind, loc, rot, e, col=(1, 1, 1), size=3):
        bpy.ops.object.light_add(type=kind, location=loc); o = bpy.context.active_object; o.rotation_euler = [math.radians(a) for a in rot]; o.data.energy = e; o.data.color = col
        if kind == "AREA": o.data.size = size
        return o
    light("AREA", (-4, -6, 6), (55, 0, -30), 380 * key / 4, (1, .93, .85), 5)          # warm key
    light("AREA", (6, 3, 3), (70, 0, 120), 260, rim, 4)                                  # coloured rim
    light("AREA", (0, 6, 4), (120, 0, 180), 160, (.6, .7, 1), 5)                        # cool back fill
    sc.render.resolution_x, sc.render.resolution_y = size; sc.render.film_transparent = False; sc.view_settings.view_transform = "Standard"
    try: sc.cycles.use_denoising = True
    except Exception: pass
    return sc

def sel(ob): bpy.ops.object.select_all(action="DESELECT"); ob.select_set(True); bpy.context.view_layer.objects.active = ob; return ob

def box(name, c, size, mat, rot=(0, 0, 0), bevel=0.03, seg=2):
    bpy.ops.mesh.primitive_cube_add(location=c, rotation=[math.radians(a) for a in rot]); ob = bpy.context.active_object; ob.name = name; ob.scale = [s / 2 for s in size]
    bpy.ops.object.transform_apply(scale=True)
    if bevel: b = ob.modifiers.new("b", "BEVEL"); b.width = bevel; b.segments = seg; b.limit_method = "ANGLE"
    ob.data.materials.append(mat); return ob

def rock(name, c, r, mat, seed=0, sub=2, k=0.25, squash=(1, 1, 1), rot=(0, 0, 0), facets=True):
    """Chiselled stone: an icosphere pushed by voronoi noise, flat shaded (faceted), bevelled."""
    bpy.ops.mesh.primitive_ico_sphere_add(subdivisions=sub, radius=r, location=c, rotation=[math.radians(a) for a in rot]); ob = bpy.context.active_object; ob.name = name; ob.scale = squash
    bpy.ops.object.transform_apply(scale=True)
    t = bpy.data.textures.new(name + "t", "VORONOI"); t.noise_scale = 0.8 + 0.1 * (seed % 5)
    d = ob.modifiers.new("d", "DISPLACE"); d.texture = t; d.strength = r * k; d.mid_level = 0.45; d.texture_coords = "OBJECT"
    ob.data.materials.append(mat)
    if facets: bpy.ops.object.shade_flat()
    return ob

def cyl(name, c, r, h, mat, axis="z", sides=12, rot=(0, 0, 0), bevel=0.02, r2=None):
    bpy.ops.mesh.primitive_cone_add(vertices=sides, radius1=r, radius2=(r if r2 is None else r2), depth=h, location=c, rotation=[math.radians(a) for a in rot]); ob = bpy.context.active_object; ob.name = name
    if bevel: b = ob.modifiers.new("b", "BEVEL"); b.width = bevel; b.segments = 2
    ob.data.materials.append(mat); return ob

def sphere(name, c, r, mat, squash=(1, 1, 1), seg=24):
    bpy.ops.mesh.primitive_uv_sphere_add(radius=r, location=c, segments=seg, ring_count=seg // 2); ob = bpy.context.active_object; ob.name = name; ob.scale = squash; ob.data.materials.append(mat); bpy.ops.object.shade_smooth(); return ob

def torus(name, c, R, r, mat, rot=(0, 0, 0)):
    bpy.ops.mesh.primitive_torus_add(major_radius=R, minor_radius=r, location=c, rotation=[math.radians(a) for a in rot], major_segments=40, minor_segments=10); ob = bpy.context.active_object; ob.name = name; ob.data.materials.append(mat); bpy.ops.object.shade_smooth(); return ob

def poly(name, pts, thick, mat, c=(0, 0, 0), bevel=0.015):
    """Extruded flat polygon in the XZ plane (pts = [(x,z)]), thickness along y."""
    me = bpy.data.meshes.new(name); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob)
    bm = bmesh.new(); vs = [bm.verts.new((x, -thick / 2, z)) for x, z in pts]; f = bm.faces.new(vs); r = bmesh.ops.extrude_face_region(bm, geom=[f]); 
    vv = [e for e in r["geom"] if isinstance(e, bmesh.types.BMVert)]; bmesh.ops.translate(bm, vec=(0, thick, 0), verts=vv); bmesh.ops.recalc_face_normals(bm, faces=bm.faces); bm.to_mesh(me); bm.free()
    ob.location = c; ob.data.materials.append(mat)
    if bevel: b = ob.modifiers.new("b", "BEVEL"); b.width = bevel; b.segments = 2
    return ob

def curve(name, pts, r, mat, taper=True, res=12, c=(0, 0, 0)):
    cu = bpy.data.curves.new(name, "CURVE"); cu.dimensions = "3D"; sp = cu.splines.new("BEZIER"); sp.bezier_points.add(len(pts) - 1)
    for i, p in enumerate(pts): bp = sp.bezier_points[i]; bp.co = p; bp.handle_left_type = bp.handle_right_type = "AUTO"
    cu.bevel_depth = r; cu.bevel_resolution = 4; cu.resolution_u = res; cu.use_fill_caps = True
    ob = bpy.data.objects.new(name, cu); bpy.context.collection.objects.link(ob); ob.data.materials.append(mat); ob.location = c
    if taper:
        t = bpy.data.curves.new(name + "tp", "CURVE"); t.dimensions = "3D"; s2 = t.splines.new("POLY"); s2.points.add(2); s2.points[0].co = (0, 1, 0, 1); s2.points[1].co = (.5, .9, 0, 1); s2.points[2].co = (1, .05, 0, 1)
        tob = bpy.data.objects.new(name + "tpo", t); bpy.context.collection.objects.link(tob); tob.hide_viewport = True; tob.hide_render = True; cu.taper_object = tob
    return ob

def ground(mat=None, size=30, z=0.0):
    bpy.ops.mesh.primitive_plane_add(size=size, location=(0, 0, z)); g = bpy.context.active_object; g.name = "Ground"; g.data.materials.append(mat or M("ground", (30, 28, 34), 0.0, 0.55)); return g

def camera(loc, target, lens=50):
    bpy.ops.object.empty_add(location=target); tgt = bpy.context.active_object
    bpy.ops.object.camera_add(location=loc); cam = bpy.context.active_object; bpy.context.scene.camera = cam; cam.data.lens = lens
    tc = cam.constraints.new("TRACK_TO"); tc.target = tgt; tc.track_axis = "TRACK_NEGATIVE_Z"; tc.up_axis = "UP_Y"; return cam

def render(char_id, name="prop_blender", glb=None, shots=None):
    """Render prop_blender.png (+ extra views `art1_<name>_<k>.png`) to docs/owner/art/npc_designs/<id>/ and export a GLB (the Blender source of truth)."""
    sc = bpy.context.scene; d = os.path.join(ROOT, "docs", "owner", "art", "npc_designs", char_id); os.makedirs(d, exist_ok=True)
    sc.render.filepath = os.path.join(d, name + ".png"); bpy.ops.render.render(write_still=True)
    out = os.path.join(HERE, "out"); os.makedirs(out, exist_ok=True)
    bpy.ops.object.select_all(action="DESELECT")
    for o in bpy.data.objects:
        if o.type == "MESH" and o.name != "Ground" and not o.hide_render: o.select_set(True)
    bpy.ops.export_scene.gltf(filepath=os.path.join(out, glb or ("gacha_%s_art1.glb" % char_id)), use_selection=True, export_apply=True)
    print("OK", sc.render.filepath)

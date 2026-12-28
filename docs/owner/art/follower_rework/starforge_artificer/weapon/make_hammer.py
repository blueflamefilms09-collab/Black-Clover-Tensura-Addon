"""The Starforge Artificer's hammer, "Caged Morning" (PREVIEW, nothing goes into src/): two dark steel blocks joined by a copper cage, a small star floats and turns in it.
Modelled in Blender's Python module (bmesh, bevel):  <python with bpy, numpy, pillow> -B make_hammer.py   -> starforge_hammer.txt / .png / _glow.png / .blend
Mesh helpers, pixel painting and export come from ../../weapons/gear_lower_ranks/source/kit.py (read, not changed); the hammer itself is new. 40 units = 1 block, y = along the haft, x = the way it strikes, fist at y 15."""
import math, os, sys
sys.dont_write_bytecode = True
import bpy
import numpy as np
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "weapons", "gear_lower_ranks", "source"))
from kit import Kit, Mat
ID, GRIP, LIMIT = "starforge_hammer", 15, 1500
COPPER = "3c1a10 6b3216 9c5320 c97a34 eaa552 ffd894"; BRONZE = "2c130d 4c2213 73391a 9a5626 bd7836 dca05a"; STEEL = "0e101b 171a2b 21263b 2d3450 424c70 6b77a0"; FACE = "3d4359 5b637e 7f88a4 a4adc4 c9d0de f2f4f8"; LEATHER = "2c0a10 4a1017 6e1a20 932a2b b8443a"
C = Vector((0, 50, 0))                                    # the middle of the head: the star
def hammer():
    k = Kit(ID); cu, br = Mat(COPPER, "metal", .12, .55), Mat(BRONZE, "metal", .12, .52)
    # ---- haft: open pommel, crossed leather in the fist, dark steel neck with two copper bands
    k.lathe([(-1.2, 1.0), (-1.2, 1.9), (.2, 2.3), (2.6, 2.3), (3.4, 1.8)], cu, "pommel", 8, caps=(True, False)); k.lathe([(-1.3, .1), (-1.25, 1.0)], Mat("0c0808 1a0f0c"), "bore", 8, caps=(False, False))
    k.lathe([(3.2, 2.0), (3.2, 2.75), (4.8, 2.75), (4.8, 2.0)], br, "ring_low", 8, caps=(False, False))
    def laces(P, n): a = np.arctan2(P[:, 2], P[:, 0]) / math.tau; yield (np.abs((P[:, 1] / 5 + a) % 1 - .5) < .10) | (np.abs((P[:, 1] / 5 - a) % 1 - .5) < .10), "d08a48", 0
    k.lathe([(4.6, 1.75), (15, 1.95), (26, 1.75)], Mat(LEATHER, "metal", .1, .5, decal=laces), "grip", 8, density=2)
    k.lathe([(25.8, 1.9), (25.8, 2.7), (27.6, 2.7), (27.6, 1.9)], br, "ring_high", 8, caps=(False, False))
    k.lathe([(27, 1.6), (39, 1.9)], Mat(STEEL, "steel", .1, .55), "neck", 8, caps=(False, False))
    k.lathe([(32.2, 1.8), (32.2, 2.4), (33.6, 2.4), (33.6, 1.8)], cu, "band", 8, caps=(False, False))
    k.lathe([(37.0, 1.9), (38.4, 3.2), (40.0, 4.2)], cu, "throat", 8)
    # ---- the two blocks: chamfered dark steel between copper rims, a pale worn face, one line of light like the card's
    def lines(P, n):
        x, y, z = np.abs(P[:, 0]), np.abs(P[:, 1] - C.y - .5), P[:, 2]; u = np.abs(x - 11.5)
        if abs(n[2]) > .9: yield (u < .5) & (y < 5.4) | (y < .5) & (u < 2.0) | (np.abs(u - y) < .4) & (u < 1.6), "d9782a", .35; yield (u < .5) & (y < 1.4), "ffcf6a", .9
        if abs(n[1]) > .9: yield (np.abs(z - .5) < .5) & (x > 9.5) & (x < 14.2), "d9782a", .35
    def strike(P, n):
        if abs(n[0]) > .9:                                 # the sun sign of the card, struck into the face
            y, z = np.abs(P[:, 1] - C.y), np.abs(P[:, 2]); d = np.maximum(np.maximum(y, z), (y + z) * .72); yield (d > 2.8) & (d < 3.9) | (np.minimum(y, z) < .6) & (d > 3.8) & (d < 6.4) | (d < 1.2), "8a4a26", 0
    def warm(P, n):                                        # the star shines on the inner walls of its cage
        if abs(n[0]) > .9 and n[0] * P[:, 0].mean() < 0: d = np.hypot(P[:, 1] - C.y, P[:, 2]); yield d < 7.4, "b85a1e", .25; yield d < 4.6, "ee8f2c", .45
    for s in (1, -1):
        k.box(C + Vector((s * 11.8, 0, 0)), (6.4, 15.6, 14.6), Mat(STEEL, "steel", .16, .5, decal=lines), "block", bevel=1.5)
        k.box(C + Vector((s * 8.0, 0, 0)), (1.8, 16.8, 15.8), Mat(BRONZE, "metal", .12, .52, decal=warm), "rim_in", bevel=.7)
        k.box(C + Vector((s * 15.6, 0, 0)), (2.0, 17.0, 16.0), cu, "rim_out", bevel=.7)
        k.box(C + Vector((s * 17.4, 0, 0)), (2.6, 14.4, 13.4), Mat(FACE, "metal", .1, .55, decal=strike), "face", bevel=.9)
        for y in (1, -1):
            for z in (1, -1): k.box(C + Vector((s * 15.6, y * 6.4, z * 8.2)), (1.4, 1.4, .8), Mat("eaa552 ffd894 ffe9bc"), "rivet")
    # ---- the cage: four corner bars that bow outwards, a strap across top and bottom, a foot plate on the haft and a keystone on top
    for y in (1, -1):
        for z in (1, -1): k.tube([C + Vector((x, y * (6.3 + b), z * (5.7 + b))) for x, b in ((-8, 0), (-4, 1.3), (4, 1.3), (8, 0))], 1.15, br, "bar", 4)
    for y in (1, -1): k.box(C + Vector((0, y * 8.2, 0)), (3.0, 1.6, 16.4), cu, "strap", bevel=.5)
    k.box(C + Vector((0, -9.4, 0)), (9.0, 2.4, 9.0), cu, "foot", bevel=.8); k.box(C + Vector((0, 9.8, 0)), (6.0, 2.0, 6.0), cu, "keystone", bevel=.7); k.shard(C + Vector((0, 11.2, 0)), 1.6, 2.6, br, "peak")
    # ---- the star: a hot heart with six long and eight short rays. It turns inside the cage and touches nothing
    def heat(P, n):
        r = np.linalg.norm(P - np.array(C), axis=1)
        for lim, c in ((99, "ff7a18"), (5.6, "ffa32c"), (4.4, "ffcf5c"), (3.5, "fff0b8")): yield r < lim, c, 1
    hot = Mat("ffa32c ffcf5c", glow=("ffa32c", 1), decal=heat)
    k.box(C, (4.4, 4.4, 4.4), hot, "heart", bevel=.9, layer=3)
    for d, L, r in [(Vector(v), 6.6, 1.35) for v in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))] + [(Vector((x, y, z)).normalized(), 5.0, .95) for x in (1, -1) for y in (1, -1) for z in (1, -1)]:
        u = d.orthogonal().normalized(); v = d.cross(u); k.loft([[C + d * 1.8 + (u * a + v * b) * r for a, b in ((1, 0), (0, 1), (-1, 0), (0, -1))], [C + d * L + (u * a + v * b) * .05 for a, b in ((1, 0), (0, 1), (-1, 0), (0, -1))]], hot, "ray", layer=3, caps=(False, False))
    k.orbit(3, C, (0, 1, 0), 2.0)
    return k
if __name__ == "__main__":
    k = hammer()
    for i, p in enumerate(k.parts):                        # the editable copy
        if p["mat"].light: continue
        me = bpy.data.meshes.new(p["name"]); p["bm"].to_mesh(me); o = bpy.data.objects.new(f"{p['name']}_{i}", me); m = bpy.data.materials.new(p["name"]); m.diffuse_color = (*(p["mat"].ramp[len(p["mat"].ramp) // 2] / 255) ** 2.2, 1); me.materials.append(m); bpy.context.scene.collection.objects.link(o)
    for o in [o for o in bpy.data.objects if o.name in ("Cube", "Light", "Camera")]: bpy.data.objects.remove(o)
    bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, ID + ".blend"), compress=True)
    d = (GRIP + 1.3) * .025 * math.cos(math.radians(45))                            # the grip lies on the middle of the item, as in the kit's own weapons
    st = k.build(HERE, (.5 - d, .5 - d, 45., .025), GRIP, ("FFFFFF", .08, .45, .8)); assert st["quads"] <= LIMIT, st
    p = os.path.join(HERE, ID + ".txt"); t = open(p).read().replace("weapons/gear_lower_ranks/source)", "starforge_artificer/weapon/make_hammer.py)"); open(p, "w").write(t)

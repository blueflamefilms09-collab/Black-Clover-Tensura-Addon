"""Threaded Needle, second version: a needle you can see from afar, polished steel with a big open eye, two gold collars and the red thread wound round its neck. Modelled in Blender.
  <python with bpy> piercerb_fix2.py <PiercerBModels2.java to write> <magic_kit_piercerb.png, read only>
Helpers and bake are read from piercerb_kit.py, which is not changed; saves piercerb_fix2.blend beside this file."""
import os
HERE = os.path.dirname(os.path.abspath(__file__)); K = open(os.path.join(HERE, "piercerb_kit.py"), encoding="utf8").read(); exec(K[:K.index("# ================================================================== THE HIGHEST PERCH")])
sec = lambda z, a, b: [(a * math.cos(T * (j + .5) / 8), b * math.sin(T * (j + .5) / 8), z) for j in range(8)]
loft([sec(z, a, b) for z, a, b in ((-.62, .10, .15), (-.1, .17, .18), (.9, .165, .165), (1.9, .11, .11), (2.5, .055, .055), (2.95, .002, .002))], "steel", W * 1.25, METAL, axis=((0, 0, -.62), (0, 0, 1), 3.6))
ey = [V(0, .30 * math.sin(a), -1.18 + .68 * math.cos(a)) for a in np.linspace(0, T, 15)]
for a, b in zip(ey, ey[1:]): tube([(a, .10, .085), (b, .10, .085)], "steel", 6, W * 1.25, METAL, caps=(False, False))
for z0 in (-.30, .62): tube([((0, 0, z0 + z), r, r) for z, r in ((-.02, .16), (.04, .225), (.12, .225), (.18, .16))], "gold", 8, W * 1.2, METAL, caps=(False, False))
for i in range(4): tube([((0, 0, -.02 + .13 * i + z), r, r) for z, r in ((0, .175), (.045, .215), (.09, .215), (.13, .175))], "cloth", 8, W * (1.15 if i % 2 else .95), MATTE, caps=(False, False))
done("needle", .25, .75)
T0 = K[K.index("# ------------------------------------------------------------------ into Blender"):]
exec(T0.replace("piercerb_kit.blend", "piercerb_fix2.blend").replace("PiercerBModels", "PiercerBModels2").replace("piercerb_kit.py", "piercerb_fix2.py"))

"""Stooping Talon and Pinned Shadow, second version: the eagle's leg (a white feathered thigh that lies close, gold scales below it) and the arrow (a slim shaft, a barbed iron head, three straight vanes). Modelled in Blender.
  <python with bpy> piercera_fix2.py <PiercerAModels2.java to write> <magic_kit_piercera.png, read only>
Helpers and bake are read from piercera_kit.py, which is not changed; saves piercera_fix2.blend beside this file."""
import os
HERE = os.path.dirname(os.path.abspath(__file__)); K = open(os.path.join(HERE, "piercera_kit.py"), encoding="utf8").read(); exec(K[:K.index("# ------------------------------------------------------------------ 1.")])
# the leg: ankle in the origin, y up. The feathers follow the thigh, so nothing stands off it like straw
limb([(0, -.10, 0), (0, .30, 0), (0, .75, .01), (0, 1.25, 0)], [.30, .24, .23, .27], "scute", 8, 34, turn=.39, under="slate", ends=(False, False), up=(1, 0, 0))
RAD = ((1.05, .26), (1.35, .40), (1.9, .66), (2.6, .92), (3.4, 1.08), (4.2, 1.10), (5.0, 1.00)); rad = lambda y: float(np.interp(y, *zip(*RAD)))
loft([[(math.cos(T * j / 10) * r, y, math.sin(T * j / 10) * r * .92 - .04 * (y - 1)) for j in range(10)] for y, r in RAD], "covw", caps=(True, False), k=22, tint=.02)
for j, (y, l, n, w) in enumerate(((2.0, 1.02, 8, .58), (3.0, 1.35, 9, .80), (4.2, 1.45, 9, .92))):
    for i in range(n):
        a = T * (i + .5 * (j % 2)) / n; d = V(math.cos(a), 0, math.sin(a) * .92); lo = y - l; root = d * (rad(y) + .02) + V(0, y, -.04 * (y - 1)); tip = d * (rad(max(lo, 1.05)) + .09) + V(0, lo, -.04 * (lo - 1))
        feather(root, tip - root, d, l, w, "wfeath", .035, bend=.05, rows=((0, .55), (.6, 1), (1, .28)), tone=(1, 1, 1) if j else (1.0, .95, .84))
done("leg", .45, .55)
# the arrow: its point at 0, y runs up the shaft
limb([(0, .40, 0), (0, 3.05, 0)], [.050, .046], "ivory", 6, 26, ends=(False, False)); limb([(0, 3.02, 0), (0, 3.16, 0)], [.062, .055], "gold", 6, 40, kind=METAL); limb([(0, .46, 0), (0, .60, 0)], [.08, .07], "gold", 6, 40, kind=METAL); limb([(0, 2.02, 0), (0, 2.09, 0)], .064, "red", 6, 40)
for a in (0, T / 4):                                                                          # two crossed blades with barbs
    r = V(math.cos(a), 0, math.sin(a)); t = V(-math.sin(a), 0, math.cos(a))
    for s in (1, -1):
        e = [V(0, 0, 0), r * s * .23 + V(0, .46, 0), r * s * .29 + V(0, .66, 0), r * s * .055 + V(0, .50, 0), V(0, .52, 0)]; hull([e[0], e[1], e[3] + t * .035, e[3] - t * .035, r * s * .02 + V(0, .2, 0) + t * .035, r * s * .02 + V(0, .2, 0) - t * .035], "iron", W * 1.35, METAL, k=40); hull([e[1], e[2], r * s * .12 + V(0, .50, 0) + t * .02, r * s * .12 + V(0, .50, 0) - t * .02, r * s * .16 + V(0, .38, 0) + t * .02, r * s * .16 + V(0, .38, 0) - t * .02], "iron", W * 1.35, METAL, k=40)
x, y0, a_, b_ = AT["wfletch"]
for k in range(3):                                                                            # three vanes that stand straight off the shaft, cut like a shield; seen from both sides
    a = T * k / 3 + .4; r = V(math.cos(a), 0, math.sin(a)); prof = ((2.10, .0), (2.28, .115), (2.55, .165), (2.86, .185), (2.98, .12))
    for (p, h), (q, g) in zip(prof, prof[1:]):
        f = [r * .03 + V(0, p, 0), r * (.045 + h) + V(0, p + h * .45, 0), r * (.045 + g) + V(0, q + g * .45, 0), r * .03 + V(0, q, 0)]; v = lambda y: y0 + b_ - .5 - (b_ - 1) * (y - 2.1) / 1.0; mid = x + a_ / 2 + .6; quad(f, [(mid, v(p)), (mid + (a_ / 2 - 1.2) * h / .185, v(p + h * .45)), (mid + (a_ / 2 - 1.2) * g / .185, v(q + g * .45)), (mid, v(q))], W * (1.2 if k else 1) * (V(1, .30, .26) if k == 0 else 1), LEAF)
done("nail", .1, .95)
exec(K[K.index("bpy.ops.wm.read_factory_settings"):].replace("piercera_kit.blend", "piercera_fix2.blend").replace("PiercerAModels", "PiercerAModels2").replace("The solid things of Heavenpiercer's first ten attacks,", "The leg of Stooping Talon and the arrow of Pinned Shadow, second version,").replace("kit/piercera_kit.py", "kit/piercera_fix2.py"))

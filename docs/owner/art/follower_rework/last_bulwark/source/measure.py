"""quads per tick of one effect, from 6 and from 30 blocks, four sides:  python3 -B source/measure.py effects/x.py ...   Stops if a signature passes 300 or Gate of Judgement 160."""
import os, sys; sys.dont_write_bytecode = True; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sheet; from math import sin, cos; P = sheet.P
for path in sys.argv[1:]:
    m = P.load(path); q = {d: [max(P.build(m, t, d * P.unit((sin(a), .4, cos(a)))).count() for a in (0, 1.6, 3.1, 4.7)) for t in range(m.DURATION + 1)] for d in (6, 30)}; near, far = q[6], q[30]; peak = max(near + far)
    print(os.path.basename(path), "peak near", max(near), "at tick", near.index(max(near)), "| far", max(far), "| mean", round(sum(near) / len(near)), "| last tick", near[-1], "| halo quads", max(len(P.build(m, t, P.V(0, 3, 9)).halos) for t in range(m.DURATION + 1)), flush=True); assert peak <= (160 if "gate" in path else 300) and near[-1] == 0

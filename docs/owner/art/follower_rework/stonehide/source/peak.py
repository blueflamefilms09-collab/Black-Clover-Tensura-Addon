"""the most quads each effect ever draws, over whole ticks and 24 viewpoints (faces turned away are not drawn, so the count depends on where you stand)"""
import glob, os, numpy as np, sheet as S
os.chdir(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
LIMIT = {"avalanche_fall": 300, "fault_line": 160, "monolith_stance": 160}
for p in sorted(glob.glob("effects/*.py")):
    e, n = S.P.load(p), os.path.basename(p)[:-3]; best = max((S.P.build(e, t, np.array((np.sin(a) * r, y, np.cos(a) * r + e.CENTER[2]))).count(), t) for a in np.arange(6) * np.pi / 3 + .3 for r, y in ((4, 1.6), (12, 2), (9, 9), (3, 14)) for t in range(e.DURATION))
    print(n, "peak", best[0], "at tick", best[1], "limit", LIMIT[n]); assert best[0] <= LIMIT[n]

#!/usr/bin/env python3
"""Owner report (7.x): on the Shishou sword the hilt does not meet the blade/guard cleanly. The grip's top disc ends at y 28.3, the guard head starts at y 29.1 and only a thin tang (2.5 x 2.0) shows in the 0.8 gap.
This appends ONE part, a metal collar (an 8-sided prism, 5.2 wide x 3.4 deep, y 27.9 to 29.4), that covers the tang and overlaps the grip disc and the head, so the hilt is joined. Append-only and idempotent (skipped when the
'# part collar' line exists). Run from the repo root: python3 tools/shishou/fix_hilt_collar.py"""
import math
F = "src/main/resources/assets/anime_multiverse/weapon_meshes/shishou.txt"
lines = open(F).read().split("\n")
if any(l.startswith("# part collar") for l in lines):
    raise SystemExit("collar already there")
qn = [l for l in lines if l.startswith("qn")]
g = qn[1367].split()                       # a guard quad: its metal colour pixel
u, v = float(g[5]), float(g[6])
Y0, Y1, RX, RZ, N = 27.9, 29.4, 2.6, 1.7, 8
ring = [(RX * math.cos(2 * math.pi * (i + 0.5) / N), RZ * math.sin(2 * math.pi * (i + 0.5) / N)) for i in range(N)]
out = []
def vert(x, y, z, nx, ny, nz): return f"{x:.3f} {y:.3f} {z:.3f} {u:.3f} {v:.3f} {nx:.4f} {ny:.4f} {nz:.4f}"
for i in range(N):
    (x0, z0), (x1, z1) = ring[i], ring[(i + 1) % N]
    nx, nz = (z1 - z0), -(x1 - x0)         # outward normal of the side face
    l = math.hypot(nx, nz) or 1.0
    nx, nz = nx / l, nz / l
    out.append("qn 0 " + " ".join([vert(x0, Y0, z0, nx, 0, nz), vert(x1, Y0, z1, nx, 0, nz), vert(x1, Y1, z1, nx, 0, nz), vert(x0, Y1, z0, nx, 0, nz)]))
n0 = len(qn)
# caps: the octagon as three quads (0,1,2,3) (3,4,5,6) (6,7,0,3), top facing up and bottom facing down
for y, ny in ((Y1, 1.0), (Y0, -1.0)):
    for idxs in ((0, 1, 2, 3), (3, 4, 5, 6), (6, 7, 0, 3)):
        pts = [ring[k] for k in idxs]
        if ny < 0: pts = pts[::-1]
        out.append("qn 0 " + " ".join(vert(x, y, z, 0, ny, 0) for x, z in pts))
# keep the file's tail comments (part table) after the quads, then add the collar entry
idx = max(i for i, l in enumerate(lines) if l.startswith("qn")) + 1
lines[idx:idx] = out
tail = [i for i, l in enumerate(lines) if l.startswith("# part inlay")][0]
lines.insert(tail + 1, f"# part collar {n0} {len(out)}")
open(F, "w").write("\n".join(lines))
print("added", len(out), "quads")

"""Drops the faces of a remade Djinn piece that lie wholly inside another box of the same piece (nobody can see them): python tools/relics/djinn_trim.py <set dir> ...
Boxes are read back as runs of six body faces. A face goes only when all of a 5 x 5 net of points just outside it is inside one other box."""
import glob, os, sys
import numpy as np


def trim(path):
    lines = open(path).read().split("\n"); rows = [(i, l.split()) for i, l in enumerate(lines) if l.startswith("qn 0 ")]
    Q = [np.array([[float(v) for v in r[2 + k * 8:5 + k * 8]] for k in range(4)]) for _, r in rows]
    solids = []
    for a in range(0, len(Q) - 5):
        P = np.concatenate(Q[a:a + 6]); U = np.unique(P.round(3), axis=0)
        if len(U) != 8: continue
        o = U[0]; d = sorted(((np.linalg.norm(u - o), tuple(u - o)) for u in U[1:]))
        for x in range(1, len(d) - 1):                                         # three edges square to each other from one corner
            e = [np.array(d[0][1]), np.array(d[x][1])]
            if abs(e[0] @ e[1]) > .02 * d[0][0] * d[x][0]: continue
            n = np.cross(*e); third = [np.array(v) for _, v in d if np.linalg.norm(np.cross(np.array(v), n)) < .02 * np.linalg.norm(n) * np.linalg.norm(v)]
            if third: solids.append((a, o, np.array([*e, third[0]]))); break
    dead = set(); g = np.linspace(.02, .98, 5)
    for k, q in enumerate(Q):
        n = np.cross(q[1] - q[0], q[3] - q[0]); L = np.linalg.norm(n)
        if L < 1e-9: continue
        pts = np.array([q[0] + (q[1] - q[0]) * u + (q[3] - q[0]) * v for u in g for v in g])
        for a, o, E in solids:
            if a <= k < a + 6: continue
            inv = np.linalg.inv(E.T)
            if all((((inv @ (pts + s * n / L * .03 - o).T) > .001) & ((inv @ (pts + s * n / L * .03 - o).T) < .999)).all() for s in (1, -1)): dead.add(rows[k][0]); break
    open(path, "w", newline="\n").write("\n".join(l for i, l in enumerate(lines) if i not in dead))
    return len(Q), len(dead)


if __name__ == "__main__":
    for d in sys.argv[1:]:
        t = [trim(f) for f in sorted(glob.glob(os.path.join(d, "*.txt")))]
        print(os.path.basename(d), sum(a for a, _ in t), "body faces,", sum(b for _, b in t), "buried ones dropped")

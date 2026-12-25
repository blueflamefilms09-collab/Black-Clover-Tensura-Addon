"""BEFORE (the file the game draws today) and AFTER (../models): sides, close-ups, edge-on and in the hand of a player figure."""
import os, sys
import numpy as np
import view as V
import audit as A

THREE = {"white_tiger": "vassal_katana__white_tiger_katana", "siderite": "vassal_katana__siderite_katana", "void_origin": "void_origin_katana"}
R = os.path.join(V.OUT, "renders")
SKIN = os.path.join(V.ROOT, "npc_skin_guide/examples/asta.png")


def pair(i):
    mesh, skin, js, _ = A.LIST[i]; n = os.path.join(V.OUT, "models", i)
    return (V.load(mesh), skin, js, "BEFORE"), (V.load(n + ".txt"), n, js, "AFTER (preview)")


def hand(m, skin, js, w, h, yaw=0, dist=5.2, target=None, arm=38, bg=V.DARK, fov=28, bright=.8, pitch=6):
    target = target or ((0.12, 1.0, -.62) if 40 < yaw < 120 else (0.12, 1.0, -.25))
    y, p = np.radians(yaw), np.radians(pitch)
    eye = np.array(target) + dist * np.array([np.sin(y) * np.cos(p), np.sin(p), -np.cos(y) * np.cos(p)])
    s = V.Scene(w, h, eye, target, fov, bg)
    armf = V.figure(s, SKIN, arm=arm, bright=bright)
    V.put(s, m, skin, V.in_hand(m, A.display(js), armf), bright=bright)
    return s.image()


def sheet(k, i):
    rows = []; b, a = pair(i)
    W = 1240
    for m, skin, js, t in (b, a):
        s = V.gl.read_display(A.display(js), "thirdperson_righthand")[2]
        rows.append([V.label(A.side(m, skin, s, W, 230, 2.05), "%s  %s: side, edge down" % (t, i))])
    for m, skin, js, t in (b, a):
        s = V.gl.read_display(A.display(js), "thirdperson_righthand")[2]
        rows.append([V.label(A.side(m, skin, s, W, 110, 2.05, edge_on=True, bg=V.DARK), t + ": seen on the edge, dark")])
    for m, skin, js, t in (b, a):
        ly, P, _, _ = m["quads"]; p = P[ly == 0].reshape(-1, 3); y0, y1 = p[:, 1].min(), p[:, 1].max(); s = V.gl.read_display(A.display(js), "thirdperson_righthand")[2]
        if "AFTER" not in t and "vassal" in i: y0 = m["place"][4] + (0 if "siderite" in i else 13)
        near = lambda f: p[np.abs(p[:, 1] - (y0 + f * (y1 - y0))) < .04 * (y1 - y0)][:, 0]
        mid = lambda f: (y0 + f * (y1 - y0), (near(f).min() + near(f).max()) / 2)
        rows.append([V.label(A.side(m, skin, s, 412, 250, .60, (mid(.17)[0], 0)), t + ": hilt"), V.label(A.side(m, skin, s, 412, 250, .45, mid(.60)), "blade"), V.label(A.side(m, skin, s, 412, 250, .40, mid(.93)), "point")])
    tile = []
    for m, skin, js, t in (b, a):                                             # the guard from the front quarter
        ly, P, _, _ = m["quads"]; k_ = m["place"][3] * V.gl.read_display(A.display(js), "thirdperson_righthand")[2]
        c = np.array([0, m["place"][4] + (49 * (p_ := P[ly == 0][..., 1]).max() / 200 if t != "BEFORE" else 45 if "tiger" in i else 32 if "siderite" in i else 36), 0])
        T = np.array([[0.88, -.47, 0], [.47, .88, 0], [0, 0, 1]])
        s = V.Scene(618, 420, (0.55, 1.35, 0.95), (0, .02, 0), 16, V.DARK)
        V.put(s, m, skin, lambda p, d: p @ T.T if d else ((p - c) * k_) @ T.T)
        tile.append(V.label(s.image(), t + ": the guard, seen from the point"))
    rows.append(tile)
    for (m, skin, js, t) in (b, a):
        rows.append([V.label(hand(m, skin, js, 412, 430, yaw=y), t + ": " + n) for y, n in ((-25, "front"), (75, "side"), (150, "back"))])
    V.grid(rows).save(os.path.join(R, k + "_before_after.png"), optimize=True)


if __name__ == "__main__":
    for k in sys.argv[1:] or THREE: sheet(k, THREE[k])
    rows = []                                                              # the overview: all three, before over after
    for k, i in THREE.items():
        for m, skin, js, t in pair(i):
            s = V.gl.read_display(A.display(js), "thirdperson_righthand")[2]
            rows.append([V.label(A.side(m, skin, s, 1000, 190, 2.05, bg=V.DARK), t + "  " + i), hand(m, skin, js, 210, 209, yaw=-25, fov=31), hand(m, skin, js, 210, 209, yaw=75, fov=31)])
    V.grid(rows).save(os.path.join(R, "overview.png"), optimize=True)

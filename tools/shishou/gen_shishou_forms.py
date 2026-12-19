#!/usr/bin/env python3
"""Shishou's weapon forms, built on the ORIGINAL sword's own parts (owner, 2026-12-19: every form keeps Shishou's hilt and design).
FALLBACK (rule 15): Blender / Blockbench could not run in the session, so this is a Python mesh builder (pure numpy-free), NOT a model made in an app.
Every form copies the original mesh's hilt parts (pommel_grip, tang, guard, ornament, head, gem, collar) unchanged, uses the original skin (copied under the form's id),
and replaces only the blade: greatsword, katana, daggers (two small whole swords), spear (long shaft + leaf head), shield (heater plate carrying the guard/head/gem emblem).
Run: python3 -I tools/shishou/gen_shishou_forms.py"""
import math, os, shutil

R = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "src", "main", "resources", "assets", "anime_multiverse")
SRC = os.path.join(R, "weapon_meshes", "shishou.txt")
PARTS = {"pommel_grip": (0, 1343), "tang": (1343, 24), "guard": (1367, 774), "ornament": (2141, 549), "head": (2690, 682), "gem": (3372, 252), "blade": (3624, 321), "inlay": (3945, 1020), "collar": (4965, 14)}
HILT = ["pommel_grip", "tang", "guard", "ornament", "head", "gem", "collar"]
EMBLEM = ["tang", "guard", "ornament", "head", "gem", "collar"]
FLAT, EDGE, CYAN = (13.4, 52.8), (16.4, 38.1), (35.5, 56.0)        # texels of the original skin: light steel, dark steel edge, cyan inlay

lines = [l.rstrip("\n") for l in open(SRC)]
HEADER = [l for l in lines if l.startswith(("place", "grip", "glow"))]
QN = [l for l in lines if l.startswith("qn")]

def part(name): s, c = PARTS[name]; return QN[s:s + c]

def xform(q, sc=1.0, dx=0.0, dy=0.0, dz=0.0):
    t = q.split(); out = ["qn", t[1]]
    for i in range(4):
        v = [float(x) for x in t[2 + i * 8: 10 + i * 8]]
        out += ["%.3f" % (v[0] * sc + dx), "%.3f" % (v[1] * sc + dy), "%.3f" % (v[2] * sc + dz)] + ["%.3f" % x for x in v[3:]]
    return " ".join(out)

def quad(layer, pts, uv, n):
    s = ["qn", str(layer)]
    for p in pts: s += ["%.3f %.3f %.3f %.3f %.3f %.4f %.4f %.4f" % (p[0], p[1], p[2], uv[0], uv[1], n[0], n[1], n[2])]
    return " ".join(s)

def normal(a, b, c):
    u = [b[i] - a[i] for i in range(3)]; v = [c[i] - a[i] for i in range(3)]
    n = [u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]]
    l = math.sqrt(sum(x * x for x in n)) or 1.0
    return [x / l for x in n]

def outward(pts, centre):
    n = normal(pts[0], pts[1], pts[2])
    mid = [sum(p[i] for p in pts) / 4 for i in range(3)]
    if sum((mid[i] - centre[i]) * n[i] for i in range(3)) < 0: pts = pts[::-1]; n = [-x for x in n]
    return pts, n

def prism(stations, section, out):
    """stations: (y, cx, hw, t); section(hw, t) -> polygon [(x, z)]. Quads between stations; steel texels (flat faces light, edges dark)."""
    polys = [[(cx + x, y, z) for x, z in section(hw, t)] for y, cx, hw, t in stations]
    for i in range(len(polys) - 1):
        a, b = polys[i], polys[i + 1]
        cen = [sum(p[k] for p in a + b) / len(a + b) for k in range(3)]
        for k in range(len(a)):
            pts, n = outward([a[k], a[(k + 1) % len(a)], b[(k + 1) % len(a)], b[k]], cen)
            out.append(quad(0, pts, FLAT if abs(n[2]) > 0.5 else EDGE, n))

def fuller(stations, faceZ, offsets, out, width=0.5):
    """cyan lines on both flat faces (body + glow layers), following the stations."""
    for o in offsets:
        for side in (1, -1):
            for i in range(len(stations) - 1):
                (y0, c0, h0, t0), (y1, c1, h1, t1) = stations[i], stations[i + 1]
                z0, z1 = faceZ(h0, t0, o) * side + 0.04 * side, faceZ(h1, t1, o) * side + 0.04 * side
                if abs(z0) < 0.05 or abs(z1) < 0.05: continue
                x0, x1 = c0 + o * h0, c1 + o * h1
                pts = [(x0 - width, y0, z0), (x0 + width, y0, z0), (x1 + width, y1, z1), (x1 - width, y1, z1)]
                if side < 0: pts = pts[::-1]
                for layer in (0, 2): out.append(quad(layer, pts, CYAN, [0.0, 0.0, float(side)]))

dia = lambda hw, t: [(-hw, 0), (0, t), (hw, 0), (0, -t)]
kat = lambda hw, t: [(-hw, 0), (hw * 0.3, t), (hw, t), (hw, -t), (hw * 0.3, -t)]
oct_ = lambda hw, t: [(hw * math.cos(a * math.pi / 4), hw * math.sin(a * math.pi / 4)) for a in range(8)]

def ramp(y0, y1, n, hw0, hw1, t, tip=3.0, curve=0.0):
    st = []
    for i in range(n + 1):
        f = i / n; y = y0 + (y1 - y0) * f
        st.append((y, curve * f * f, hw0 + (hw1 - hw0) * f, t))
    st.append((y1 + tip, curve * 1.0 + curve * 0.12, 0.05, 0.05))
    return st

def build(name, quads, place_scale=None, ymin=None):
    h = []
    for l in HEADER:
        if l.startswith("place") and place_scale:
            p = l.split(); p[4] = "%.6f" % place_scale; l = " ".join(p)
        h.append(l)
    open(os.path.join(R, "weapon_meshes", name + ".txt"), "w").write("\n".join(["# FALLBACK form of Shishou built from the original hilt by tools/shishou/gen_shishou_forms.py (not made in Blender / Blockbench)"] + h + quads) + "\n")
    w = os.path.join(R, "textures", "entity", "weapon")
    for s in ("", "_glow"): shutil.copyfile(os.path.join(w, "shishou" + s + ".png"), os.path.join(w, name + s + ".png"))
    print(name, len(quads), "quads")

hilt = [q for n in HILT for q in part(n)]
SW = 0.01222

# greatsword: wider, longer, thicker blade, three cyan lines
q = list(hilt); st = ramp(40.3, 150, 8, 10.5, 8.5, 1.5, tip=9)
prism(st, dia, q); fuller(st, lambda hw, t, o: t * (1 - abs(o)), [-0.45, 0, 0.45], q, 0.6)
build("shishou_form_greatsword", q, SW * 0.93)

# katana: curved single edge, one cyan line
q = list(hilt); st = ramp(40.3, 135, 12, 4.4, 3.6, 0.9, tip=7, curve=-9.0)
prism(st, kat, q); fuller(st, lambda hw, t, o: t, [0.35], q, 0.45)
build("shishou_form_katana", q, SW * 0.97)

# daggers: two small whole swords side by side (every part of the original, scaled)
q = []
for dx in (-9.0, 9.0):
    sc = 0.5; bst = ramp(40.3, 100, 5, 6.2, 4.6, 0.9, tip=6)
    sub = []; prism(bst, dia, sub); fuller(bst, lambda hw, t, o: t * (1 - abs(o)), [0], sub, 0.5)
    q += [xform(x, sc, dx) for x in hilt] + [xform(x, sc, dx) for x in sub]
build("shishou_form_daggers", q, SW * 1.7)

# spear: the hilt, a long shaft above the guard and a leaf head with a cyan midrib
q = list(hilt); shaft = [(y, 0.0, 1.5, 1.5) for y in (40.3, 90, 140, 190)]
prism(shaft, oct_, q)
head = [(190, 0, 0.8, 0.8), (200, 0, 4.5, 1.3), (214, 0, 6.5, 1.5), (230, 0, 4.6, 1.2), (246, 0, 0.05, 0.05)]
prism(head, dia, q); fuller(head, lambda hw, t, o: t * (1 - abs(o)), [0], q, 0.6)
build("shishou_form_spear", q, SW * 0.62)

# shield: a heater plate (steel, cyan rim line) carrying the original guard / ornament / head / gem as its emblem
OUT = [(-28, 72), (28, 72), (31, 50), (25, 22), (11, 3), (0, -5), (-11, 3), (-25, 22), (-31, 50)]
q = []; T = 2.2
cx = sum(p[0] for p in OUT) / len(OUT); cy = sum(p[1] for p in OUT) / len(OUT)
for k in range(len(OUT)):
    a, b = OUT[k], OUT[(k + 1) % len(OUT)]
    for z, side in ((T, 1), (-T, -1)):                               # front / back caps as fans of quads to the centre
        pts = [(cx, cy, z), (a[0], a[1], z), (b[0], b[1], z), (cx, cy, z)]
        if side < 0: pts = pts[::-1]
        q.append(quad(0, pts, FLAT, [0, 0, side]))
    pts, n = outward([(a[0], a[1], -T), (b[0], b[1], -T), (b[0], b[1], T), (a[0], a[1], T)], (cx, cy, 0))
    q.append(quad(0, pts, EDGE, n))
    inset = 0.86                                                       # the cyan rim, inset from the edge on both faces
    for side in (1, -1):
        pa, pb = ((cx + (a[0] - cx) * inset, cy + (a[1] - cy) * inset, (T + 0.05) * side), (cx + (b[0] - cx) * inset, cy + (b[1] - cy) * inset, (T + 0.05) * side))
        pts = [pa, pb, (pb[0], pb[1] - 1.2, pb[2]), (pa[0], pa[1] - 1.2, pa[2])]
        if side < 0: pts = pts[::-1]
        for layer in (0, 2): q.append(quad(layer, pts, CYAN, [0, 0, side]))
sc = 0.62
emb = [xform(x, sc, 0.0, 44 - 36 * sc, T + 0.3) for n in EMBLEM for x in part(n)]
build("shishou_form_shield", q + emb, SW * 1.05)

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
GOLD, GOLD2 = (88.4, 13.7), (94.1, 7.3)                          # the guard's gold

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

def quad(layer, pts, uv, n):  # one texel of the original skin per face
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

def prism(stations, section, out, flat=FLAT, edge=EDGE):
    """stations: (y, cx, hw, t); section(hw, t) -> polygon [(x, z)]. Quads between stations; steel texels (flat faces light, edges dark)."""
    polys = [[(cx + x, y, z) for x, z in section(hw, t)] for y, cx, hw, t in stations]
    for i in range(len(polys) - 1):
        a, b = polys[i], polys[i + 1]
        cen = [sum(p[k] for p in a + b) / len(a + b) for k in range(3)]
        for k in range(len(a)):
            pts, n = outward([a[k], a[(k + 1) % len(a)], b[(k + 1) % len(a)], b[k]], cen)
            out.append(quad(0, pts, flat if abs(n[2]) > 0.5 else edge, n))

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
build("shishou_form_greatsword", q, SW * 1.36)

rect = lambda hw, t: [(-hw, -t), (hw, -t), (hw, t), (-hw, t)]

# katana: long, slim, single edge on the -x side, the tip bends toward the spine (+x), a cyan hamon along the edge and a midline groove
q = list(hilt); st = []
n = 14
for i in range(n + 1):
    f = i / n; st.append((40.3 + 112 * f, 16.0 * f ** 2, 3.6 - 0.5 * f, 0.85))
st += [(152 + 2.5, 16.5 + 1.2, 1.6, 0.5), (152 + 6.5, 17.0 + 3.0, 0.05, 0.05)]      # kissaki: the angled point
prism(st, kat, q); fuller(st, lambda hw, t, o: t, [0.25], q, 0.4); fuller(st, lambda hw, t, o: t, [-0.72], q, 0.22)
build("shishou_form_katana", q, SW * 0.9)

# daggers: ONE Shishou hilt with a main dagger blade and two shorter prongs (a sai-style set), not two copies of the sword
q = list(hilt)
main = ramp(40.3, 100, 5, 5.4, 4.2, 0.9, tip=7)
prism(main, dia, q); fuller(main, lambda hw, t, o: t * (1 - abs(o)), [0], q, 0.5)
for side in (-1, 1):
    pr = [(38 + 36 * f, side * (11 + 7 * f ** 2), 2.8 - 0.6 * f, 0.8) for f in (0, 0.25, 0.5, 0.75, 1.0)]
    pr.append((78, side * 18.5, 0.05, 0.05))
    prism(pr, dia, q); fuller(pr, lambda hw, t, o: t * (1 - abs(o)), [0], q, 0.3)
build("shishou_form_daggers", q, SW * 1.45)

# spear: the original grip is the butt, a long shaft, the guard / ornament / head / gem as the socket under a big leaf blade
q = list(part("pommel_grip"))
shaft = [(y, 0.0, 1.6, 1.6) for y in (27.5, 70, 120, 168)]
prism(shaft, oct_, q)
for ry in (60, 100, 140):                                                   # gold bands
    ring = [(ry, 0.0, 2.1, 2.1), (ry + 3.0, 0.0, 2.1, 2.1)]; prism(ring, oct_, q, GOLD, GOLD2)
q += [xform(x, 0.7, 0.0, 168 - 27.7 * 0.7, 0.0) for n in EMBLEM for x in part(n)]
head = [(180, 0, 1.0, 1.0), (190, 0, 5.5, 1.5), (208, 0, 10.0, 2.0), (230, 0, 9.0, 1.9), (252, 0, 4.5, 1.3), (270, 0, 0.05, 0.05)]
prism(head, dia, q); fuller(head, lambda hw, t, o: t * (1 - abs(o)), [0], q, 0.7); fuller(head, lambda hw, t, o: t * (1 - abs(o)), [-0.5, 0.5], q, 0.4)
build("shishou_form_spear", q, SW * 1.02)

# shield: a kite shield. Steel plate, a gold rim, a cyan line inside it, a raised midrib, and the original guard / ornament / head / gem as the large emblem
OUT = [(-28, 80), (0, 84), (28, 80), (31, 50), (24, 22), (10, 0), (0, -9), (-10, 0), (-24, 22), (-31, 50)]
q = []; T = 2.2
cx = sum(p[0] for p in OUT) / len(OUT); cy = sum(p[1] for p in OUT) / len(OUT)
def ring_strip(inner, outer, z, uv, layers=(0,)):
    for k in range(len(OUT)):
        a, b = OUT[k], OUT[(k + 1) % len(OUT)]
        pa = (cx + (a[0] - cx) * outer, cy + (a[1] - cy) * outer); pb = (cx + (b[0] - cx) * outer, cy + (b[1] - cy) * outer)
        ia = (cx + (a[0] - cx) * inner, cy + (a[1] - cy) * inner); ib = (cx + (b[0] - cx) * inner, cy + (b[1] - cy) * inner)
        for side in (1, -1):
            pts = [(pa[0], pa[1], z * side), (pb[0], pb[1], z * side), (ib[0], ib[1], z * side), (ia[0], ia[1], z * side)]
            if side < 0: pts = pts[::-1]
            for layer in layers: q.append(quad(layer, pts, uv, [0, 0, side]))
for k in range(len(OUT)):
    a, b = OUT[k], OUT[(k + 1) % len(OUT)]
    for z, side in ((T, 1), (-T, -1)):
        pts = [(cx, cy, z), (a[0], a[1], z), (b[0], b[1], z), (cx, cy, z)]
        if side < 0: pts = pts[::-1]
        q.append(quad(0, pts, FLAT, [0, 0, side]))
    pts, n = outward([(a[0], a[1], -T), (b[0], b[1], -T), (b[0], b[1], T), (a[0], a[1], T)], (cx, cy, 0))
    q.append(quad(0, pts, GOLD2, n))
ring_strip(0.90, 1.0, T + 0.06, GOLD)                                      # gold rim
ring_strip(0.84, 0.87, T + 0.08, CYAN, (0, 2))                             # cyan line inside it
rib = []; prism([(-6, 0, 1.4, 1.2), (84, 0, 1.4, 1.2)], rect, rib, FLAT, EDGE)
q += [xform(x, 1.0, 0.0, 0.0, T + 0.7) for x in rib]                       # raised midrib
sc = 0.95
q += [xform(x, sc, 0.0, 46 - 36 * sc, T + 1.9) for n in EMBLEM for x in part(n)]
build("shishou_shield", q, SW * 0.95)
_p = os.path.join(R, "weapon_meshes", "shishou_shield.txt")          # a shield mesh is upright (ShieldFrameTest)
_s = open(_p).read().replace(" 44.750 ", " 90.000 ", 1)
open(_p, "w").write(_s)

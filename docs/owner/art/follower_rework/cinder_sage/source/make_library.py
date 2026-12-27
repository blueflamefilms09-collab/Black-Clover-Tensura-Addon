"""What is left of the Cinder Sage's library, floating round him: the last grimoire, its turning leaf and four burning pages. Built and saved in Blender (model/last_library.blend), then read back out of the Blender
meshes into the mod's mesh text (model/last_grimoire.txt, last_leaf.txt, burning_page_1..4.txt), one painted sheet for all of them.   <python with bpy, numpy, pillow> -B make_library.py
Units: 1 = one skin pixel, two painted pixels to it. x = the reader's right, y = up, z = towards the reader. Where each piece hangs and how it moves stands in after.json ("floats")."""
import math, os, sys
import bpy, numpy as np
from PIL import Image
sys.dont_write_bytecode = True; OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "model"); S = 128; V = lambda *a: np.array(a, float)
rgb = lambda h: V(*(int(h[i:i + 2], 16) for i in (0, 2, 4))); R = np.random.default_rng(7)
skin, glow = np.zeros((S, S, 4)), np.zeros((S, S, 4)); pen = [0, 0, 0]; quads = {}
PAPER, PAPER2, INK, RED = "EFDFB4", "DCC694", "4A2A1C", "B4301A"; CHAR, SCORCH, EMBER, HOT = "17100E", "7A4A26", "D8480C", "FFB03A"

def sheet(w, h):
    if pen[0] + w > S: pen[:] = [0, pen[1] + pen[2], 0]
    x, y = pen[:2]; pen[0] += w; pen[2] = max(pen[2], h); assert y + h <= S; return x, y
def put(a, g=None):
    """a picture on the sheet: a = rows of (colour or None), g = {(row, column): (colour, strength)}"""
    h, w = len(a), len(a[0]); x, y = sheet(w, h)
    for j in range(h):
        for i in range(w):
            if a[j][i] is not None: skin[y + j, x + i] = [*(rgb(a[j][i]) if isinstance(a[j][i], str) else a[j][i]), 255]
    for (j, i), (c, k) in (g or {}).items(): glow[y + j, x + i] = [*rgb(c), k]
    return x, y, w, h
def grain(base, w, h, n=.05): return [[np.clip(rgb(base) * (1 + n * R.uniform(-1, 1)), 0, 255) for _ in range(w)] for _ in range(h)]
def quad(part, p, uv, light=False): quads.setdefault(part, []).append(([V(*q) for q in p], uv, light))
def rect(t, u0=0., u1=1., v0=0., v1=1.): x, y, w, h = t; return [(x + w * u, y + h * v) for u, v in ((u0, v0), (u1, v0), (u1, v1), (u0, v1))]      # upper left, upper right, lower right, lower left
def box(part, c, X, Y, Z, front, side, back=None, light=False):
    """a box round c with half edges X, Y, Z (front = +Z)"""
    c, X, Y, Z = V(*c), V(*X), V(*Y), V(*Z)
    for o, a, b, t in ((Z, X, Y, front), (-Z, -X, Y, back or front), (X, -Z, Y, side), (-X, Z, Y, side), (Y, X, -Z, side), (-Y, X, Z, side)): quad(part, [c + o - a + b, c + o + a + b, c + o + a - b, c + o - a - b], rect(t), light)
def strip(part, line, y0, y1, front, back, light=False):
    """a sheet of paper: line = its bent lower edge seen from above, [(x, z), ...], as wide as the picture"""
    d = np.r_[0, np.cumsum([math.dist(a, b) for a, b in zip(line, line[1:])])]; d /= d[-1]
    for (a, b), u, v in zip(zip(line, line[1:]), d, d[1:]):
        p = [(a[0], y1, a[1]), (b[0], y1, b[1]), (b[0], y0, b[1]), (a[0], y0, a[1])]; quad(part, p, rect(front, u, v), light)
        if back: quad(part, [p[1], p[0], p[3], p[2]], rect(back, 1 - v, 1 - u), light)

# ---------------------------------------------------------------- what is written
RUNES = ["#.#|###|.#.", "##.|.#.|.##", "#..|###|..#", ".#.|#.#|###", "###|.#.|#.#", "#.#|.#.|#.#", ".##|##.|.#.", "##.|#.#|##.", "#.#|##.|#..", ".#.|###|#.#", "..#|.##|##.", "###|#..|##."]
FLAME = ["...#...", "..##...", "..###.#", "#.####.", "#######", "##...##", "##.o.##", ".#ooo#.", "..###.."]
SUN = ["...#...", ".#...#.", "..###..", "#.#o#.#", "..###..", ".#...#.", "...#..."]
EYE = ["..###..", ".#...#.", "#..o..#", "#.ooo.#", "#..o..#", ".#...#.", "..###..", "...#...", ".#.#.#."]
def write(a, g, x, y, n, c=INK, k=0):
    for j in range(3):
        for i in range(3):
            if RUNES[n % 12].split("|")[j][i] == "#" and 0 <= y + j < len(a) and 0 <= x + i < len(a[0]):
                a[y + j][x + i] = c
                if k: g[y + j, x + i] = (HOT, k)
def draw(a, g, art, x, y, c, c2, k=0):
    for j, r in enumerate(art):
        for i, ch in enumerate(r):
            if ch != ".":
                a[y + j][x + i] = c if ch == "#" else c2
                if k: g[y + j, x + i] = (HOT if ch == "o" else "E07A1E", k)
def flip(a, g): w = len(a[0]); return [r[::-1] for r in a], {(j, w - 1 - i): v for (j, i), v in g.items()}

# ---------------------------------------------------------------- the grimoire
A, W, Hh = math.radians(16), 6.2, 4.4                      # how far each cover leans to the reader, its width, half its height
def side(s): c, n = V(s * math.cos(A), 0, math.sin(A)), V(-s * math.sin(A), 0, math.cos(A)); return c, n
def leather(w, h, left):
    a = grain("5A2418", w, h, .12); G = "E0A63A"
    for j in range(h):
        for i in range(w):
            if j in (0, h - 1) or i in (0, w - 1): a[j][i] = rgb("37140F")
            if min(j, h - 1 - j) == 2 and 2 <= i < w - 2 or min(i, w - 1 - i) == 2 and 2 <= j < h - 2: a[j][i] = rgb("A8702A")
    draw(a, {}, SUN, w // 2 - 4 + left, h // 2 - 4, G, "FFD77A"); return a
def book():
    w, h = 12, 18; P = "grimoire"; gold, goldside = put(grain("E8B040", 3, 3, .12)), put([["9C6A20", "C58C2C"], ["C58C2C", "9C6A20"]]); inner = put([[("3A1610" if i in (0, w - 1) or j in (0, h - 1) else "6B2C1C") for i in range(w)] for j in range(h)])
    dark = put(grain("37140F", 2, 6, .1)); edge = put([[(PAPER2, "B99A62", "CDB47E")[(i + (j // 3)) % 3] for i in range(12)] for j in range(3)]); edge2 = put([["CDB47E", "B99A62", PAPER2] for _ in range(15)])
    for s in (-1, 1):
        c, n = side(s); X = c * s; box(P, c * (.6 + W / 2) - n * .3, X * W / 2, (0, Hh, 0), n * .3, inner, dark, put(leather(w, h, s > 0)))
        for q in (-1, 1): box(P, c * (.6 + W - .75) + V(0, q * (Hh - .75), 0) - n * .3, X * .95, (0, .95, 0), n * .5, gold, goldside)            # gold corners, front and back
        # what is written: fire on the left leaf, runes on the right one, the outer corner has begun to burn
        pw, ph = 11, 15; a, g = grain(PAPER, pw, ph, .025), {}
        for j in range(ph): a[j][0 if s > 0 else pw - 1] = rgb("B99A62"); a[j][1 if s > 0 else pw - 2] = rgb(PAPER2)
        if s < 0: draw(a, g, FLAME, 1, 1, RED, "E8A020", 70); write(a, g, 0, 11, 1); write(a, g, 4, 11, 4)
        else:
            for r in range(4):
                for k in range(2): write(a, g, 3 + 4 * k, 4 * r, 3 * r + k * 5, RED if (r, k) == (0, 0) else INK)
        t = put(a, g); top = [(.25, .35), (1.3, 1.25), (3.6, 1.35), (5.9, .85)]; pt = lambda u, v, y: c * (.25 + u) + n * v + V(0, y, 0); y1 = 3.8; L = [math.dist(p, q) for p, q in zip(top, top[1:])]; d = np.r_[0, np.cumsum(L)] / sum(L)
        for i in range(3):
            (u, v), (u2, v2) = top[i], top[i + 1]; f = [pt(u, v, y1), pt(u2, v2, y1), pt(u2, v2, -y1), pt(u, v, -y1)]; uv = rect(t, d[i], d[i + 1])
            if s < 0: f = [f[1], f[0], f[3], f[2]]; uv = rect(t, 1 - d[i + 1], 1 - d[i])
            quad(P, f, uv)
            for y in (y1, -y1): quad(P, [pt(u, v, y), pt(u2, v2, y), pt(u2, 0, y), pt(u, 0, y)], rect(edge, i / 3, (i + 1) / 3))
        quad(P, [pt(*top[3], y1), pt(5.9, 0, y1), pt(5.9, 0, -y1), pt(*top[3], -y1)], rect((*edge2,)))
        # one leaf of the fan stands off on each side
        b, gb = grain(PAPER, 10, 15, .03), {}
        if s < 0: draw(b, gb, FLAME, 1, 1, RED, "E8A020", 70)
        else: [write(b, gb, 2 + 4 * (k % 2), 1 + 4 * (k // 2), k + 5, RED if k == 0 else INK) for k in range(4)]
        for r in (11, 13) if s < 0 else (9, 11, 13):
            for i in range(1, 8 - r % 3): b[r][i if s > 0 else 9 - i] = INK if (i * 3 + r) % 5 else rgb(PAPER)
        lift = .1; fan = [(.3, .3), (1.5, 1.4 + lift), (3.6, 1.7 + lift), (5.4, 1.6 + lift)]; q = [pt(u, v, 0) for u, v in fan]; line = [(p[0], p[2]) for p in q][::s]; strip(P, line, -3.7, 3.7, put(b, gb), put(grain(PAPER2, 10, 15, .04)))
    sp = put([["E0A63A" if j in (2, 3, 8, 9, 14, 15) else "4A1C13" for _ in range(3)] for j in range(18)]); box(P, (0, 0, -.45), (.85, 0, 0), (0, Hh, 0), (0, 0, .35), dark, dark, sp)
    rib = put([["C3261E", "8E1712"]] * 7 + [["C3261E", None]]); rp = [(.2, 3.6, 1.35), (.2, -4.0, 1.75), (.5, -5.4, 1.2), (.1, -7.4, 1.0)]                       # the ribbon lies in the fold and hangs out below
    for i in range(3):
        (x, y, z), (x2, y2, z2) = rp[i], rp[i + 1]; p = [(x - .45, y, z), (x + .45, y, z), (x2 + .45, y2, z2), (x2 - .45, y2, z2)]; uv = rect(rib, 0, 1, *((0, .3), (.3, .55), (.55, 1))[i]); quad(P, p, uv)
        if i: quad(P, [p[1], p[0], p[3], p[2]], uv)
    # it burns at the upper outer corner of the written side: three stepped tongues
    c, n = side(1)
    for (u, y, v), (sx, sy), ct in (((5.0, 4.2, .9), (.55, .8), "F0700F"), ((5.75, 4.5, .7), (.5, 1.25), HOT), ((5.9, 3.3, .9), (.45, .6), "F0700F")): fire = put([[ct]], {(0, 0): (ct, 150)}); box(P, c * u + n * v + V(0, y, 0), c * sx, (0, sy, 0), n * sx, fire, fire, light=True)

LEAF = math.radians(90)                                     # the leaf stands half turned at rest and goes 40 degrees to either side
def leaf():
    a, g = grain(PAPER, 11, 15, .03), {}; draw(a, g, SUN, 2, 1, RED, "E8A020", 70)
    for k in range(4): write(a, g, 1 + 4 * (k % 2), 9 + 3 * (k // 2), 2 + 3 * k)
    b = grain(PAPER, 11, 15, .03); gb = {}
    for k in range(6): write(b, gb, 1 + 5 * (k % 2), 1 + 4 * (k // 2), k + 4)
    for q, h in ((a, g), (b, gb)):
        for j in range(15): q[j][10] = rgb(SCORCH) if q is a else q[j][10]; q[j][0] = rgb(SCORCH) if q is b else q[j][0]
    d = [(.3, 0), (2.1, .3), (4.0, .3), (5.8, 0)]; line = [(u * math.cos(LEAF) - v * math.sin(LEAF), u * math.sin(LEAF) + v * math.cos(LEAF)) for u, v in d]; strip("leaf", line, -3.7, 3.7, put(a, g), put(b, gb))

# ---------------------------------------------------------------- the burning pages
def burnt(seed, w, h, eaten, art, at, black=False):
    """eaten(x, y) in 0..1: how much of the sheet is left at a place, below 0 = gone. Rim of embers, then char, then scorched paper"""
    r = np.random.default_rng(seed); n = r.uniform(-1, 1, (h, w)); left = np.array([[eaten((i + .5) / w, (j + .5) / h) * 10 + .6 * n[j, i] for i in range(w)] for j in range(h)]); a, g = grain("3B2820" if black else PAPER, w, h, .1 if black else .035), {}; ink = "E0962E" if black else INK
    k = 0
    for y in range(1, h - 3, 4):
        for x in range(1, w - 2, 4):
            if not (at[0] - 2 <= x < at[0] + len(art[0]) and at[1] - 3 <= y < at[1] + len(art)): write(a, g, x, y, seed + k, ink, 90 if black else 0)
            k += 1
    draw(a, g, art, *at, "F0A030" if black else "C77A12", "FFD060", 170 if black else 120)
    gone = left < 0
    for j in range(h):
        for i in range(w):
            if gone[j, i]: a[j][i] = None; g.pop((j, i), None); continue
            by = any(0 <= j + y < h and 0 <= i + x < w and gone[j + y, i + x] for x, y in ((0, 1), (1, 0), (0, -1), (-1, 0))) or left[j, i] < .9
            if by: hot = r.random() < .35; a[j][i] = "FF9A2A" if hot else EMBER; g[j, i] = (HOT if hot else "F0600C", 235 if hot else 170)
            elif left[j, i] < 2.0: a[j][i] = CHAR; g.pop((j, i), None)
            elif left[j, i] < 2.9 and not black: a[j][i] = rgb(SCORCH) * r.uniform(.85, 1.1)
    m, q = flip(a, g); back = [[None if c is None else c if isinstance(c, str) and c in ("FF9A2A", EMBER, CHAR) else np.clip(rgb("33221B" if black else "D6BE88") * r.uniform(.93, 1.05), 0, 255) for c in row] for row in m]
    for y in range(2, h - 2, 3):                             # the back: plain lines of small script
        for x in range(2, w - 1 - (y * 5) % 4):
            if back[y][x] is not None and not isinstance(back[y][x], str) and (x * 5 + y * 3) % 7: back[y][x] = rgb("B5701F" if black else "8A6238")
    return (a, g), (back, {p: v for p, v in q.items() if isinstance(back[p[0]][p[1]], str)})
def page(k, seed, w, h, eaten, art, at, bend, black=False, sparks=()):
    """bend: the sheet seen from the side, [(y, z), ...] from the top down; the burnt end curls to the reader"""
    P = f"page_{k}"; (a, g), (b, gb) = burnt(seed, w, h, eaten, art, at, black); f, bk = put(a, g), put(b, gb); d = np.r_[0, np.cumsum([math.dist(p, q) for p, q in zip(bend, bend[1:])])]; d /= d[-1]; x = w / 4
    for (p, q), u, v in zip(zip(bend, bend[1:]), d, d[1:]):
        c = [(-x, *p), (x, *p), (x, *q), (-x, *q)]; quad(P, c, rect(f, 0, 1, u, v)); quad(P, [c[1], c[0], c[3], c[2]], rect(bk, 0, 1, u, v))
    for x, y, z, s, ct in sparks: t = put([[ct]], {(0, 0): (ct, 160)}); box(P, (x, y, z), (s, 0, 0), (0, s, 0), (0, 0, s), t, t, light=True)
def pages():
    O, Y = "F0700F", HOT
    page(1, 3, 13, 18, lambda x, y: min(1.25 - 1.05 * y - .5 * x * y, 1.2 * x + .1 + .2 * (1 - y)), FLAME, (3, 1), [(4.4, 1.1), (3.0, .25), (0, 0), (-2.4, .5), (-4.4, 1.9)], sparks=((-1.9, -4.7, 2.2, .35, Y), (1.2, -2.6, 1.7, .45, O), (2.9, -.4, 1.1, .3, Y)))
    page(2, 11, 12, 16, lambda x, y: min(.06 + 1.6 * y + .3 * x, 1.3 - 1.05 * y - .35 * y * (1 - x), .07 + 1.2 * x, 1.27 - 1.2 * x), EYE, (3, 4), [(4.0, 2.0), (2.2, .6), (-.6, 0), (-2.6, .3), (-4.0, 1.2)], True, ((-2.0, 3.6, 1.8, .4, O), (.4, 4.8, 2.4, .3, Y)))
    page(3, 23, 13, 15, lambda x, y: min(1.15 - 1.35 * x * y, 1.22 - 1.15 * x, .04 + 1.3 * x + .9 * (1 - y)), SUN, (4, 1), [(3.7, .2), (1.4, 0), (-1.4, .35), (-3.7, 1.7)], sparks=((2.2, -2.2, 1.3, .4, O), (3.1, -.6, 1.0, .28, Y)))
    page(4, 31, 10, 12, lambda x, y: min(.1 + 1.3 * x + .9 * y, 1.4 - 1.5 * y * x - .4 * y), [".#.", "###", "#o#", ".#."], (5, 3), [(3.0, 1.5), (1.2, .2), (-1, 0), (-3.0, 1.0)], sparks=((-1.9, 2.3, 1.2, .35, Y),))

FILES = {"grimoire": "last_grimoire", "leaf": "last_leaf", **{f"page_{k}": f"burning_page_{k}" for k in range(1, 5)}}
def blender():
    bpy.ops.wm.read_factory_settings(use_empty=True); mats = []
    for nm in ("", "_glow"):
        m = bpy.data.materials.new("library" + nm); m.use_nodes = True; t = m.node_tree.nodes.new("ShaderNodeTexImage"); t.image = bpy.data.images.load(os.path.join(OUT, f"last_library{nm}.png")); t.image.pack(); t.interpolation = "Closest"
        b = m.node_tree.nodes["Principled BSDF"]; m.node_tree.links.new(t.outputs[0], b.inputs["Emission Color" if nm else "Base Color"]); m.node_tree.links.new(t.outputs[1], b.inputs["Alpha"]); b.inputs["Emission Strength"].default_value = float(bool(nm)); mats.append(m)
    for k, (part, F) in enumerate(quads.items()):
        me = bpy.data.meshes.new(part); me.from_pydata([(p[0], -p[2], p[1]) for q in F for p in q[0]], [], [tuple(range(4 * i, 4 * i + 4)) for i in range(len(F))]); uv = me.uv_layers.new(name="uv"); [me.materials.append(m) for m in mats]
        for i, u in enumerate(u for q in F for u in q[1]): uv.data[i].uv = (u[0] / S, 1 - u[1] / S)
        for p, q in zip(me.polygons, F): p.material_index = int(q[2])
        o = bpy.data.objects.new(FILES[part], me); o.location.x = 14 * k; bpy.context.collection.objects.link(o)
    bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.realpath(os.path.join(OUT, "last_library.blend")), compress=True)
def export():
    """every piece as it stands in the .blend: layer 0 = painted, 2 = the light on it"""
    total = 0
    for o in bpy.data.objects:
        me, uv, rows = o.data, o.data.uv_layers["uv"].data, []
        for p in me.polygons:
            v = [me.vertices[me.loops[i].vertex_index].co for i in p.loop_indices]; t = [(uv[i].uv[0] * S, (1 - uv[i].uv[1]) * S) for i in p.loop_indices]; n = p.normal; line = " ".join("%.3f %.3f %.3f %.3f %.3f" % (c[0], c[2], -c[1], *u) for c, u in zip(v, t)) + " %.4f %.4f %.4f" % (n[0], n[2], -n[1])
            rows.append((0, line)); u = np.array(t); a, b = np.floor(u.min(0) + 1e-3).astype(int), np.ceil(u.max(0) - 1e-3).astype(int)
            if glow[a[1]:max(b[1], a[1] + 1), a[0]:max(b[0], a[0] + 1), 3].max() > 25: rows.append((2, line))
        rows.sort(key=lambda r: r[0]); total += len(rows); open(os.path.join(OUT, o.name + ".txt"), "w", newline="\n").write("\n".join([f"# make_library.py, out of last_library.blend (Blender {bpy.app.version_string}); {len(rows)} quads", "glow FFFFFF 0.11 0.45 1.0", *(f"q {l} {s}" for l, s in rows)]) + "\n"); print(o.name, len(rows))
    print("all", total, "sheet rows", pen[1] + pen[2]); assert total <= 420

if __name__ == "__main__":
    book(); leaf(); pages()
    for nm, im in (("", skin), ("_glow", glow)): Image.fromarray(im.round().astype("uint8"), "RGBA").save(os.path.join(OUT, f"last_library{nm}.png"), optimize=True)
    blender(); export()

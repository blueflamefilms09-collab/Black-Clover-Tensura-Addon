"""The solid things of the Dusk Acolyte's magic, modelled in Blender: the great crescent lantern in its parts, three candles, a bell, a note with a lamp for a head, a moth. Paints their sheet and the casting sigil too, bakes the soft
shade of the joints into the corners, saves dusk_kit.blend beside this file and writes DuskAcolyteModels.java. The pattern is v3/magic/models/props.py.
  <python with bpy> make_kit.py <DuskAcolyteModels.java> <folder for magic_kit_dusk_acolyte.png and magic_sign_dusk_acolyte.png>
Blocks. The corners of a face: the lower edge first (0, 1), then the upper one (2, 3), so it can be cut at any height."""
import base64, gzip, math, os, struct, sys
import bpy, numpy as np
from PIL import Image, ImageDraw
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); JAVA, PAINT = sys.argv[1:3]; TS = 256; tau = math.tau; cos, sin = math.cos, math.sin
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); mix = lambda a, b, k: V(a) + (V(b) - V(a)) * k
hexc = lambda h: V(*(int(h[i:i + 2], 16) for i in (1, 3, 5))) / 255
rnd = np.random.RandomState(7)
METAL = ["#5a4c60", "#86747e", "#b09a98", "#d8c2b6", "#f6e8da"]; IRON = ["#1c1836", "#2c2650", "#40386c", "#5a5088", "#7d74ac"]; WAX = ["#a88a94", "#d2b4a6", "#ecd6bc", "#fbeed6", "#fffaea"]
GLASS = ["#7a4668", "#b0644e", "#e08a42", "#f8b45a", "#ffdc94"]; ICE = ["#5f86d8", "#86aef0", "#b4d4fb", "#dcefff", "#ffffff"]; CLOTH = ["#8f90c4", "#abaedb", "#c6c9ec", "#dfe1f7", "#f4f4fd"]; FUR = ["#7a5470", "#b07a62", "#dca872", "#f6d49c", "#fff2d2"]

# ------------------------------------------------------------------ the sheet
img = np.zeros((TS, TS, 4), np.uint8)
def px(x, y, c, a=255): img[y % TS, x % TS] = tuple(int(round(v * 255)) for v in hexc(c)) + (a,)
AT = {"stole": (0, 0, 256, 40), "metal": (0, 44, 64, 16), "iron": (64, 44, 64, 16), "wax": (128, 44, 48, 32), "glass": (176, 44, 48, 32), "ice": (224, 44, 16, 16), "rim": (0, 62, 64, 10), "bell": (64, 62, 64, 14), "fur": (224, 62, 16, 32), "wing": (0, 128, 96, 112), "wick": (244, 44, 4, 8)}
def fill(name, f):
    x, y, w, h = AT[name]
    for j in range(h):
        for i in range(w): px(x + i, y + j, f(i, j, w, h))
L = lambda ramp, k: ramp[max(0, min(4, int(k)))]
grain = rnd.rand(256, 256)
fill("metal", lambda i, j, w, h: L(METAL, (1, 2, 3, 4, 3, 3, 2, 2, 2, 2, 1, 1, 2, 3, 2, 0)[j] + (grain[j, i // 3] > .86) - (grain[j, i // 2 + 90] > .92)))
fill("iron", lambda i, j, w, h: L(IRON, (2, 3, 4, 3, 2, 2, 1, 1, 1, 1, 2, 2, 1, 1, 0, 0)[j] + (grain[j + 20, i // 4] > .85) - (grain[j + 20, i // 3 + 90] > .9)))
fill("rim", lambda i, j, w, h: L(METAL, 4 if j in (0, 8) else 1 if j in (1, 9) else (4 if (i % 8 in (3, 4)) != (j in (3, 6)) and 3 <= j <= 6 and i % 8 in (2, 3, 4, 5) else 2)))      # small stitched diamonds
fill("bell", lambda i, j, w, h: L(METAL, (4, 3, 2, 3, 3, 3, 3, 2, 2, 1, 4, 3, 1, 0)[j] + (i % 16 in (7, 8) and 3 <= j <= 7) - (i % 16 == 6 and 3 <= j <= 7)))
fill("wax", lambda i, j, w, h: L(WAX, 4 - j * 3.4 / h + .5 * sin(i * .9) + (grain[j // 3 + 60, i // 2] > .8) - .9 * (sin(i * .8 + 2) > .75 and j > 5)))
fill("glass", lambda i, j, w, h: L(GLASS, 1.6 + 2.2 * (1 - abs(i / w - .5) * 2) + 1.1 * (((i + j) // 6) % 3 == 0) - .7 * (((i - j) // 5) % 4 == 0) + .3 * grain[j, i]))
fill("ice", lambda i, j, w, h: L(ICE, 1 + (i // 4 + j // 5) % 4)); fill("wick", lambda i, j, w, h: "#241a2c" if j > 2 else "#ff9a48")
fill("fur", lambda i, j, w, h: L(FUR, (2 if (j // 4) % 2 else 3) + (grain[j, i + 40] > .7) - (i in (0, 15)) - (j > 26)))
# the stole: a woven band with a seam on either edge, crescents and evening stars in it, a fringe of threads below (28 pixels of cloth, 12 of fringe)
for i in range(256):
    for j in range(28): px(i, j, L(METAL, 4 if j in (1, 25) else 3 if j in (0, 26) else 2) if j < 2 or 24 < j < 27 else L(CLOTH, 3 - (j in (2, 24)) - (j == 27) + (grain[j, i // 2] > .85) - (grain[j, i // 3 + 70] > .8) - ((i + 2 * j) % 8 == 0)))
    if i % 4 in (1, 2):
        for j in range(4, 7): px(i, j - 1, METAL[2] if j == 4 else CLOTH[1])
    long = 7 + int(4 * abs(sin(i * .39)))
    for j in range(28, 28 + long):
        if i % 3 != 2: px(i, j, METAL[1] if j == 30 else L(CLOTH, 3 - (i % 3) - (j - 28) // 5))
for c in range(0, 256, 32):
    for i in range(-9, 10):
        for j in range(-9, 10):
            d, e = math.hypot(i, j), math.hypot(i - 3.2, j + 1.2)
            if d < 7.4 and e > 5.6: px(c + 9 + i, 15 + j, METAL[1] if d > 6.4 else "#f4b45c" if e > 6.8 else "#ffe2a0")
    for i in range(-5, 6):
        for j in range(-5, 6):
            if abs(i) * abs(j) < 1.2 and abs(i) + abs(j) < 5: px(c + 25 + i, 15 + j, "#5a78d6" if abs(i) + abs(j) > 1 else "#e8f2ff")
# one pair of moth wings, its root on the left: a long front wing over a round hind wing, veins, a dark band along the edge, eye spots
W, H = 96, 112; S = 4; m = Image.new("L", (W * S, H * S), 0); dr = ImageDraw.Draw(m); curve = lambda pts, n=14: [tuple(S * v for v in ((1 - t) ** 3 * V(a) + 3 * t * (1 - t) ** 2 * V(b) + 3 * t * t * (1 - t) * V(c) + t ** 3 * V(d))) for a, b, c, d in pts for t in np.linspace(0, 1, n)]
FORE = curve([((0, 50), (22, 22), (52, 2), (92, 4)), ((92, 4), (97, 16), (84, 26), (86, 42)), ((86, 42), (78, 60), (40, 66), (0, 60))]); HIND = curve([((0, 54), (30, 52), (62, 56), (76, 74)), ((76, 74), (84, 92), (62, 98), (56, 109)), ((56, 109), (36, 112), (12, 92), (0, 62))])
def mask(p): q = Image.new("L", (W * S, H * S), 0); ImageDraw.Draw(q).polygon(p, fill=255); return np.asarray(q.resize((W, H), Image.LANCZOS), float) / 255
def inside(a):          # how many pixels from the edge
    b = a > .5; d = np.zeros(a.shape); k = b.copy()
    for n in range(40): d += k; q = np.pad(k, 1, constant_values=True); k = k & q[2:, 1:-1] & q[:-2, 1:-1] & q[1:-1, 2:] & q[1:-1, :-2]; k[:, 0] = b[:, 0]
    return d
for A, spot, r, root in ((mask(HIND), (50, 82), 11, (0, 58)), (mask(FORE), (61, 30), 9.5, (0, 55))):
    D = inside(A)
    for j in range(H):
        for i in range(W):
            if A[j, i] < .5: continue
            far = math.hypot(i - root[0], (j - root[1])) / 95; a = math.atan2(j - root[1], i + 6); e = D[j, i]; c = mix(hexc("#fff3d2"), hexc("#eebf86"), min(1, far * 1.4)); vein = abs((a * 5.1 / 1.0) % 1 - .5) < .06 + .02 / max(.1, far)
            if vein: c = mix(c, hexc("#c08a78"), .40)
            if .60 < far + .03 * sin(a * 21) < .66: c = mix(c, hexc("#a87a94"), .60)
            if e <= 9: c = mix(c, hexc("#6a4a8c"), .50 if e > 4 else .25)
            if e <= 2: c = hexc("#ffeccb") if (i + j) % 4 else hexc("#c79ad0")
            d = math.hypot(i - spot[0], j - spot[1])
            if d < r: c = hexc("#4a2c5c") if d > r - 2 else hexc("#ffd070") if d > r - 4.4 else hexc("#3a3a88") if d > r - 7 else hexc("#dff0ff")
            if math.hypot(i - spot[0] + 1.4, j - spot[1] + 1.4) < 1.3: c = hexc("#ffffff")
            img[128 + j, i] = tuple(int(255 * v) for v in c) + (255 if e > 1 else 235,)
full = img[..., 3] > 0   # the clear pixels take their neighbours' colour, or smoothing draws a black line round every thread and wing
for _ in range(6):
    n = sum(np.roll(full, d, x).astype(float) for x in (0, 1) for d in (1, -1)); c = sum(np.roll(img[..., :3] * full[..., None].astype(float), d, x) for x in (0, 1) for d in (1, -1)); new = ~full & (n > 0)
    img[..., :3][new] = (c[new] / n[new][:, None]).astype(np.uint8); full = full | new
os.makedirs(PAINT, exist_ok=True); Image.fromarray(img).save(os.path.join(PAINT, "magic_kit_dusk_acolyte.png"), optimize=True)

# ------------------------------------------------------------------ the sigil: an evening window. Outside twelve pointed arches with a flame in each, then the hours of the night as strokes, in the middle three crooks that hold one lantern flame over a horizon
N = 1024; sg = Image.new("L", (N, N), 0); dr = ImageDraw.Draw(sg); C = N / 2; P = lambda r, a: (C + cos(a) * r * C, C + sin(a) * r * C)
line = lambda pts, w: (dr.line(pts, fill=255, width=w, joint="curve"), [dr.ellipse((x - w / 2, y - w / 2, x + w / 2, y + w / 2), fill=255) for x, y in (pts[0], pts[-1])])
def circle(r, w): dr.ellipse((C - r * C, C - r * C, C + r * C, C + r * C), outline=255, width=w)
def dot(r, a, s): x, y = P(r, a); dr.ellipse((x - s, y - s, x + s, y + s), fill=255)
circle(.985, 7); circle(.825, 9); circle(.785, 4); circle(.61, 7); circle(.575, 3)
for k in range(12):
    a = tau * k / 12 - tau / 4; h = tau / 24 * .82                                       # a pointed arch, standing on the inner ring
    for s in (-1, 1): line([P(.825 + .135 * math.sin(q * tau / 4) ** .8, a + s * h * math.cos(q * tau / 4) ** .7) for q in np.linspace(0, 1, 12)], 5)
    line([P(r, a + w) for r, w in ((.85, 0), (.872, .028), (.893, .018), (.925, 0), (.893, -.018), (.872, -.028), (.85, 0))], 4); dot(.955, a + tau / 24, 6)
for k in range(24):                                                                     # the hours: candles that burn down one after the other
    a = tau * k / 24 - tau / 4 + tau / 48; g = .055 + .085 * (1 - (k % 8) / 8); line([P(.645, a), P(.645 + g * .72, a)], 7)
    if k % 8: dot(.645 + g * .72 + .03, a, 6)
    else: line([P(.70 + .05 * cos(q), a + .055 * sin(q)) for q in np.linspace(.5, 5.6, 16)], 5)
for k in range(3):                                                                       # the crooks
    a = tau * k / 3 - tau / 4; o, q = V(cos(a), sin(a)), V(-sin(a), cos(a)); c = o * .36 + q * .125; pts = [o * r for r in np.linspace(.13, .36, 6)] + [c + (o * sin(g) - q * cos(g)) * (.125 - .012 * g) for g in np.linspace(.2, 4.4, 24)]
    pts = [(C + p[0] * C, C + p[1] * C) for p in pts]; line(pts, 13); e = c + o * -.012; dr.ellipse((C + (e[0] - .036) * C, C + (e[1] - .036) * C, C + (e[0] + .036) * C, C + (e[1] + .036) * C), outline=255, width=5)
    for s in (-1, 1): line([(C + p[0] * C, C + p[1] * C) for p in (o * .20, o * .245 + q * .04 * s, o * .275 + q * .045 * s)], 5)
    b = a + tau / 6; line([P(.47, b + g * .40) for g in np.linspace(-1, 1, 14)], 6); line([P(.425, b + g * .30) for g in np.linspace(-1, 1, 14)], 4); dot(.36, b, 8); line([P(.20, b), P(.31, b)], 5)
circle(.115, 6); line([P(.10, tau * .5), P(.10, 0)], 5); dr.pieslice((C - 34, C - 34, C + 34, C + 34), 180, 360, fill=255)
from PIL import ImageFilter
a = np.maximum(np.asarray(sg.resize((TS, TS), Image.LANCZOS), float), .42 * np.asarray(sg.filter(ImageFilter.GaussianBlur(7)).resize((TS, TS), Image.LANCZOS), float)); o = np.full((TS, TS, 4), 255, np.uint8); o[..., 3] = np.clip(a, 0, 255); o[a < 3, 3] = 0
Image.fromarray(o).save(os.path.join(PAINT, "magic_sign_dusk_acolyte.png"), optimize=True)

# ------------------------------------------------------------------ the models
MATTE, SHINE, GEM, GLOW, LEAF = range(5); FINE = 8
Q = []; part = 0; MODELS = {}; FAR = {}
def done(name, far=.4): MODELS[name] = list(Q); FAR[name] = far; Q.clear()
def cell(n, u0=0., v0=0., u1=1., v1=1.): x, y, w, h = AT[n]; X = lambda u: x + .15 + (w - .3) * u; Y = lambda v: y + .15 + (h - .3) * v; return [(X(u0), Y(v1)), (X(u1), Y(v1)), (X(u1), Y(v0)), (X(u0), Y(v0))]
def face(p, uv, col=1., kind=MATTE, out=None):
    """out = roughly which way it looks. The lower edge comes first"""
    p = [V(x) for x in p]; c = [np.ones(3) * V(col)] * 4 if not isinstance(col, list) else [np.ones(3) * V(x) for x in col]; idx = [0, 1, 2, 3]
    if out is not None and np.cross(p[2] - p[0], p[3] - p[1]) @ V(out) < 0: idx = [1, 0, 3, 2]
    low = p[idx[0]][1] + p[idx[1]][1]; high = p[idx[2]][1] + p[idx[3]][1]
    if low > high + 1e-6: idx = [idx[2], idx[3], idx[0], idx[1]]
    Q.append(([p[i] for i in idx], [uv[i] for i in idx], [c[i] for i in idx], part, kind))
def hoop(n, rows, uv, col=1., kind=MATTE, c=(0, 0, 0), turn=.5, inward=False):
    for i, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        for k in range(n):
            a, b = tau * (k + turn) / n, tau * (k + 1 + turn) / n; q = lambda g, r, y: V(c) + V(cos(g) * r, y, sin(g) * r); m_ = (a + b) / 2; s = -1 if inward else 1; dr_, dy = r1 - r0, y1 - y0
            face([q(a, r0, y0), q(b, r0, y0), q(b, r1, y1), q(a, r1, y1)], uv(i, k), col[i] if isinstance(col, list) else col, kind, s * V(cos(m_) * dy, -dr_, sin(m_) * dy) if abs(dy) + abs(dr_) > 1e-9 else None)
def bar(a, b, wide, thick, face_to, uv, col=1., kind=SHINE, w1=None):
    """a flat bar from a to b that lies on something: its top and two sides. face_to = where its top looks"""
    a, b, n = V(a), V(b), unit(V(face_to)); s = unit(np.cross(b - a, n)); w1 = wide if w1 is None else w1; t = n * thick
    face([a - s * wide + t, a + s * wide + t, b + s * w1 + t, b - s * w1 + t], uv, col, kind, n)
    for e in (1, -1): face([a + s * wide * e, a + s * wide * e + t, b + s * w1 * e + t, b + s * w1 * e], uv, V(col) * .8, kind, s * e)
# --- the lantern: a crescent that opens to +x and a little up, as on the staff. 5.8 high, its middle at 3.05
MID = V(0, 3.05, 0); R1, R2, OFF = 2.0, 1.60, V(.78, .20); d = np.linalg.norm(OFF); x_ = (R1 * R1 - R2 * R2 + d * d) / (2 * d); y_ = math.sqrt(R1 * R1 - x_ * x_); u_ = OFF / d; w_ = V(-u_[1], u_[0]); T0, T1 = u_ * x_ + w_ * y_, u_ * x_ - w_ * y_
ang = lambda p: math.atan2(p[1], p[0]) % tau
N_ = 14; A0, A1 = ang(T0), ang(T1); B0, B1 = ang(T0 - OFF), ang(T1 - OFF)
def sec(i):
    f = i / N_; f = f + .035 * sin(tau * f) * 0; a, b = A0 + (A1 - A0) * f, B0 + (B1 - B0) * f; o, n = V(cos(a) * R1, sin(a) * R1), V(OFF[0] + cos(b) * R2, OFF[1] + sin(b) * R2); th = .60 * max(0, sin(math.pi * f)) ** .75
    return MID + V(*o, 0), MID + V(*n, 0), MID + V(*(o * .52 + n * .48), 0), th, unit(V(*o, 0)), unit(V(*(OFF + 0 - n), 0)) if 0 else unit(V(*(n - OFF), 0))
Z = V(0, 0, 1)
for i in range(N_):                                                                      # glass: two sheets on either side, meeting in a ridge
    a, b = sec(i), sec(i + 1)
    for s in (1, -1):
        r0, r1 = a[2] + Z * a[3] * s, b[2] + Z * b[3] * s; hot = lambda q: .80 + .28 * q; uv = cell("glass", (i % 3) / 3, 0, (i % 3 + 1) / 3, 1)
        face([a[0], b[0], r1, r0], uv, [.72, .72, 1.12, 1.12], GEM, Z * s); face([a[1], b[1], r1, r0], uv, [.72, .72, 1.12, 1.12], GEM, Z * s)
done("glass", .3)
def rim(k, wide, deep, sheet, col):
    """a square bar along one edge of the crescent: outside, front, back"""
    for i in range(N_):
        a, b = sec(i), sec(i + 1); P0, P1 = a[k], b[k]; o0, o1 = (a[4], b[4]) if k == 0 else (-a[5], -b[5]); q0, q1 = (max(.22, min(1, 3.2 * sin(math.pi * j / N_))) for j in (i, i + 1)); u = (i % 4) / 4; uv = cell(sheet, u, 0, u + .25, 1); I0, I1 = P0 - o0 * wide * .5 * q0, P1 - o1 * wide * .5 * q1; O0, O1 = P0 + o0 * wide * .5 * q0, P1 + o1 * wide * .5 * q1
        face([O0 - Z * deep * q0, O1 - Z * deep * q1, O1 + Z * deep * q1, O0 + Z * deep * q0], uv, col, SHINE, (o0 + o1))
        for s in (1, -1): face([I0 + Z * deep * q0 * s, I1 + Z * deep * q1 * s, O1 + Z * deep * q1 * s, O0 + Z * deep * q0 * s], uv, col, SHINE, Z * s)
rim(0, .20, .13, "rim", 1.); done("outer")
rim(1, .15, .10, "iron", 1.15); done("inner")
for i in range(1, N_ - 1, 2):                                                             # the lattice: each bar runs from one edge over the ridge to the other
    for s in (1, -1):
        a, b, c = sec(i), sec(i + .8), sec(i + 1.7); lift = Z * s * .015; p, q, r = a[0] + lift, b[2] + Z * b[3] * s + lift, c[1] + lift
        for g, h in ((p, q), (q, r)): bar(g, h, .045, .045, Z * s + (V(0, 0, 0)), cell("iron", .1, .1, .6, .5), 1.1)
        p, q, r = c[0] + lift, b[2] + Z * b[3] * s + lift, a[1] + lift
        for g, h in ((p, q), (q, r)): bar(g, h, .035, .035, Z * s, cell("iron", .1, .1, .6, .5), 1.0)
done("lattice")
uvm = lambda i, k: cell("metal", (k % 4) / 4, 0, (k % 4 + 1) / 4, 1)
TOP = 5.02                                                                                 # the cap and the ring it hangs from
hoop(8, ((.50, TOP - .06), (.42, TOP + .12), (.20, TOP + .20), (.17, TOP + .40), (.30, TOP + .48), (.10, TOP + .66)), uvm, 1., SHINE)
for j in range(8): a, b = tau * j / 8, tau * (j + 1) / 8; q = lambda g, r: V(cos(g) * r, TOP + .84 + sin(g) * r, 0); [face([q(a, .16) + Z * z, q(b, .16) + Z * z, q(b, .25) + Z * z, q(a, .25) + Z * z], cell("metal", .1, .1, .3, .5), 1., SHINE, Z * z) for z in (.05, -.05)]; face([q(a, .25) - Z * .05, q(b, .25) - Z * .05, q(b, .25) + Z * .05, q(a, .25) + Z * .05], cell("metal", .1, 0, .3, .3), 1., SHINE, q((a + b) / 2, 1) - q(0, 0) + V(0, 0, 0) if 0 else V(cos((a + b) / 2), sin((a + b) / 2), 0))
done("cap")
hoop(8, ((.10, .74), (.30, .92), (.40, 1.10)), uvm, 1., SHINE); hoop(8, ((.16, .66), (.10, .74)), uvm, .9, SHINE)
hoop(4, ((.004, 0.), (.16, .36), (.004, .66)), lambda i, k: cell("ice", .25 * k, 0, .25 * k + .25, 1), 1., GEM, turn=0)
done("drop")
# --- candles, 0.95, 1.5 and 2.1 high, 0.17 thick: a dish of champagne metal, wax that has run
def candle(h, seed):
    g = np.random.RandomState(seed); w = lambda i, k: cell("wax", (k % 4) / 4, .55 * i, (k % 4 + 1) / 4, .55 * i + .45)
    hoop(8, ((.24, 0), (.37, .07), (.40, .15)), uvm, 1., SHINE); hoop(8, ((.38, .15), (.20, .09)), uvm, .8, SHINE)
    hoop(8, ((.23, .09), (.18, .2), (.165, h - .04)), lambda i, k: w(1 - i, k), [[.8, .8, .9, .9], [.9, .9, 1., 1.]], MATTE); hoop(8, ((.165, h - .04), (.13, h), (.05, h - .07)), lambda i, k: cell("wax", .3, .0, .5, .1), [1.05, .95], MATTE)
    for j in range(4):
        a = tau * (j + .35 * g.rand()) / 4; o, s = V(cos(a), 0, sin(a)), V(-sin(a), 0, cos(a)); l = (.25 + .45 * g.rand()) * h; b = .055; r = .165
        top, low = V(0, h - .02, 0) + o * r, V(0, h - l, 0) + o * (r + .015)
        for e in (1, -1): face([low + s * b * .2 * e, low + o * .055 + V(0, .03, 0), top + o * .02, top + s * b * e], cell("wax", .1, 0, .2, .7), [.92, 1.05, 1., 1.], MATTE + FINE, o + s * e)
        face([low - s * b * .9 + V(0, .05, 0), low + s * b * .9 + V(0, .05, 0), low + o * .055 + V(0, .06, 0) + s * .01, low + o * .055 + V(0, .06, 0) - s * .01], cell("wax", .1, .1, .2, .3), 1., MATTE + FINE, o)
    for a in (0, tau / 4): s = V(cos(a), 0, sin(a)) * .018; face([V(0, h - .07, 0) - s, V(0, h - .07, 0) + s, V(0, h + .09, 0) + s, V(0, h + .09, 0) - s], cell("wick"), 1., LEAF + FINE)
for n_, h in enumerate((.95, 1.5, 2.1)): candle(h, 3 + n_); done("candle_" + "abc"[n_])
# --- the bell: hangs from y 0.62, its mouth at 0.06
uvb = lambda i, k: cell("bell", (k % 4) / 4, (1, .75, .3, .08)[i] - (.25, .45, .22, .08)[i], (k % 4 + 1) / 4, (1, .75, .3, .08)[i])
hoop(8, ((.27, .07), (.215, .16), (.165, .36), (.07, .47)), uvb, 1.05, SHINE); hoop(8, ((.25, .08), (.06, .42)), lambda i, k: cell("iron", .2, .6, .4, .9), .7, MATTE, inward=True)
hoop(4, ((.035, .47), (.05, .55), (.004, .62)), uvm, 1., SHINE); hoop(4, ((.004, 0), (.055, .06), (.02, .2)), uvm, 1.05, SHINE, turn=0); done("bell", .15)
# --- the note: a little lamp for a head, a stem, two flags
hoop(6, ((.10, -.20), (.235, -.10), (.235, .10), (.10, .20)), lambda i, k: cell("glass", (k % 3) / 3, .33 * i, (k % 3 + 1) / 3, .33 * i + .33), [.9, 1.15, .95], GEM)
hoop(6, ((.004, -.27), (.12, -.18)), uvm, 1., SHINE); hoop(6, ((.13, .18), (.05, .29)), uvm, 1., SHINE)
for k in range(6): a = tau * (k + .5) / 6; o = V(cos(a), 0, sin(a)); bar(o * .238 + V(0, -.11, 0), o * .238 + V(0, .11, 0), .018, .018, o, cell("iron", .1, .1, .5, .5), 1.1, SHINE + FINE)
for o in ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1)): o = V(o); s = unit(np.cross(V(0, 1, 0), o)) * .026; c_ = V(.262, 0, 0) + o * .026; face([c_ - s + V(0, -.02, 0), c_ + s + V(0, -.02, 0), c_ + s + V(0, 1.06, 0), c_ - s + V(0, 1.06, 0)], cell("metal", 0, .1, .2, .6), 1., SHINE, o)
for low in (0, .22):
    F = [V(x, y - low, z) for x, y, z in ((.28, 1.06, 0), (.40, .90, .01), (.52, .76, .03), (.55, .58, .05))]; w = (.13, .11, .08, .01)
    for i in range(3): face([F[i + 1] - V(0, w[i + 1], 0), F[i] - V(0, w[i], 0), F[i] + V(0, .0, 0), F[i + 1] + V(0, .0, 0)], cell("metal", .2 * i, .1, .2 * i + .2, .5), 1.05, LEAF)
done("note", .15)
# --- the moth: one wing (hinge along y, x outward 0 to 1) and a body with feelers
G = lambda u, v: V(u, 1.1667 * (.5 - v) + .02, .10 * sin(math.pi * u * .8) - .04 * u)
for i in range(3):
    for j in range(3): u0, u1, v0, v1 = i / 3, (i + 1) / 3, j / 3, (j + 1) / 3; face([G(u0, v1), G(u1, v1), G(u1, v0), G(u0, v0)], cell("wing", u0, v0, u1, v1), 1., LEAF)
done("wing")
hoop(6, ((.004, -.36), (.075, -.20), (.095, .0), (.10, .12), (.07, .22), (.004, .29)), lambda i, k: cell("fur", (k % 3) / 3, 1 - .2 * (i + 1), (k % 3 + 1) / 3, 1 - .2 * i), 1., MATTE)
for s in (1, -1):
    F = [V(.03 * s, .24, .04), V(.09 * s, .38, .07), V(.19 * s, .49, .07), V(.27 * s, .52, .05)]
    for i in range(3): face([F[i], F[i] + V(.028 * s, -.02, 0), F[i + 1] + V(.028 * s, -.02 - .02 * i, 0), F[i + 1]], cell("fur", .1, .1, .3, .2), 1., LEAF)
done("moth", .1)

# ------------------------------------------------------------------ into Blender, as props.py does: one object each with its unwrapping, the shade of joints baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True)
mat = bpy.data.materials.new("dusk_kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(os.path.join(PAINT, "magic_kit_dusk_acolyte.png"))); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(im.outputs["Alpha"], bs.inputs["Alpha"]); nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), (i + .5) / 48)) for i in range(48)]
for m_, (name, faces) in enumerate(MODELS.items()):
    body = [f for f in faces if f[4] & 7 not in (GLOW, LEAF)] + ([f for f in MODELS["glass"]] if name in ("outer", "inner", "lattice") else []); out = []
    tree = BVHTree.FromPolygons([Vector(p) for f in body for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(body))]) if body else None; far = FAR[name]
    for p, uv, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            if kind & 7 in (GLOW, LEAF): shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); at_ = x + (mid - x) * .12 + n * .012; hit = 0
            for g in golden: h = tree.ray_cast(Vector(at_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, .6, min(1, 1.6 * hit / len(golden))))
        out.append((p, uv, shade, prt, kind))
    MODELS[name] = out
    me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / TS, 1 - f[1][k][1] / TS); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = 0 if m_ < 6 else 2 + 1.4 * (m_ - 5); print(name, len(out), "faces", flush=True)
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "dusk_kit.blend"), compress=True)
def text(faces):
    a = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v * 4096 / TS)) for x in f[1] for v in x)) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in faces); return base64.b64encode(gzip.compress(a, 9, mtime=0)).decode()
o = ["package com.newuniverse.nusmp.vfx.client.follower.magic;", "", "/** The solid things of the Dusk Acolyte's magic, made in Blender by docs/owner/art/follower_rework/dusk_acolyte/kit/make_kit.py. Do not edit by hand. The lantern is one thing in six parts (glass, outer, inner, lattice, cap, drop), 5.9 high, its middle at 3.05. */", "final class DuskAcolyteModels {", "    private DuskAcolyteModels() {}", ""]
for name, faces in MODELS.items(): s = text(faces); o.append(f"    static final Props.Model {name.upper()} = Props.read({len(faces)}, {max(f[3] for f in faces) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
open(JAVA, "w", encoding="utf8").write("\n".join(o) + "\n}\n")

"""The ice wolf, the tusks and the gum of White Hunt, modelled in Blender: meshes with UV, the wolf with one shape key for each of the 8 moments of its gallop.
  <blender python> winter_pack.py <WhiteHuntModels.java>      writes winter_pack.blend beside this file and the same meshes as text for the game
Units of the wolf: blocks; x its left, y up, z forward, the ground at 0. A tusk is 1 high and 1 wide: x along the ring, z into the field."""
import bpy, math, os, sys
import numpy as np
from math import sin, cos, pi, tau, radians as rad
HERE = os.path.dirname(os.path.abspath(__file__)); P = 8; S = 1.72
V = lambda *a: np.array(a, float)
FUR, ICE, VEIN, HEAD, LEG, TAIL, EYE, GUM, TUSK, TUSK2 = range(10); DARK = 10      # tone 0 to 9 = depth to snow, 10 = the night blue of nose and mouth
def box(tile):
    """the part of magic_ice.png a face shows: the left half is two tall strips for the tusks, the right half eight squares"""
    e = 3 / 256
    if tile >= TUSK: u = (tile - TUSK) * .25; return u + e, e, u + .25 - e, 1 - e
    u, v = .5 + .25 * (tile % 2), .25 * (tile // 2); return u + e, v + e, u + .25 - e, v + .25 - e

class Build:
    def __init__(s): s.v, s.tone, s.f = [], [], []
    def p(s, at, tone): s.v.append(V(*at)); s.tone.append(int(max(0, min(DARK, tone)))); return len(s.v) - 1
    def face(s, q, tile, v0=0., v1=1., u0=0., u1=1., mid=None):
        """mid = a point inside the body: the face is wound so that it looks away from it, and the game leaves it out when it looks away from you. None = a sheet, seen from both sides"""
        a, b, c, d = box(tile); U = lambda x: a + (c - a) * x; W = lambda y: b + (d - b) * y
        uv = [(U(u0), W(v0)), (U(u1), W(v0)), (U(u1), W(v1)), (U(u0), W(v1))] if len(q) == 4 else [(U(u0), W(v0)), (U(u1), W(v0)), (U((u0 + u1) / 2), W(v1))]
        if mid is not None:
            p = [s.v[i] for i in q]; n = np.cross(p[2] - p[0], p[-1] - p[1]) if len(q) == 4 else np.cross(p[1] - p[0], p[2] - p[0])
            if n @ (sum(p) / len(p) - mid) < 0: q, uv = [q[0], *q[:0:-1]], [uv[0], *uv[:0:-1]]
        s.f.append((tuple(q), tile, uv, mid is None))

# ---------------------------------------------------------------- the wolf at one moment of the gallop: w = 0 stretched out in the air, pi/2 on the fore legs, pi gathered in the air, 3 pi/2 on the hind legs
def fwd(a): return V(0, sin(rad(a)), cos(rad(a)))
def up(a): return V(0, cos(rad(a)), -sin(rad(a)))
def down(a): return V(0, -cos(rad(a)), sin(rad(a)))                       # a limb's direction: 0 straight down, + forward
X = V(1, 0, 0)
def wolf(w):
    b = Build(); e, s = cos(w), sin(w); marks = {}
    nose_up = -7 * s; bend = 10 - 18 * e; C = V(0, 1.18, .3); A = lambda d: nose_up + 2 * e + bend * d / 1.05      # d = how far behind the chest; gathered: the back is a bow and the hips swing under him
    def back(d): return C - sum(fwd(A(d * (i + .5) / 6)) * d / 6 for i in range(6))
    neck = 15 + nose_up * .3 + 5 * s; N = C + fwd(nose_up) * .30 + up(nose_up) * .06; K = N + fwd(neck) * .55; face = -15 + 3 * s; hd = K
    # rings of five: ridge, flank high, flank low (both sides). (centre, angle, half width, ridge, high, low half width, low), tones
    R = [(back(1.02), A(1.02), .17, .20, .06, .12, .19), (back(.50), A(.50), .18, .21, .06, .12, .15), (back(.02), A(0), .27, .26, .07, .17, .38),
         (N, nose_up + 8, .30, .32, .10, .13, .41), (hd - fwd(face) * .02, face + 8, .235, .22, .09, .15, .21), (hd + fwd(face) * .17, face + 4, .18, .18, .06, .135, .13), (hd + fwd(face) * .34, face, .115, .07, .02, .095, .115), (hd + fwd(face) * .58, face, .08, .045, .01, .07, .07)]
    T = [(9, 6, 1), (9, 6, 0), (9, 7, 1), (9, 7, 1), (9, 8, 3), (9, 9, 5), (9, 8, 5), (9, 7, 5)]; ring = []
    for (c, a, wd, rt, hi, lw, lo), (t0, t1, t2) in zip(R, T): u = up(a); ring.append([b.p(c + u * rt, t0), b.p(c + X * wd + u * hi, t1), b.p(c + X * lw - u * lo, t2), b.p(c - X * lw - u * lo, t2), b.p(c - X * wd + u * hi, t1)])
    for i in range(7):
        for k in range(5):
            q = [ring[i][k], ring[i][(k + 1) % 5], ring[i + 1][(k + 1) % 5], ring[i + 1][k]]
            if i == 6 and k == 2: q = [b.p(b.v[j], DARK) for j in q]             # the roof of the mouth
            t = HEAD if i >= 4 else FUR if k in (0, 4) else VEIN if k in (1, 3) and i in (1, 2) else ICE
            if k in (3, 4): q = [q[1], q[0], q[3], q[2]]                         # both sides carry the same picture, mirrored
            b.face(q, t, mid=(R[i][0] + R[i + 1][0]) / 2)
    for r in (ring[0], ring[7]): b.face([r[1], r[4], r[3], r[2]], ICE if r is ring[0] else HEAD, mid=C); b.face([r[1], r[4], r[0]], FUR if r is ring[0] else HEAD, mid=C)       # both ends are closed, the ridge too
    f, u = fwd(face), up(face); tipn = hd + f * .595; N0, N1, N2, N3, N4, N5 = [b.p(tipn + X * x + u * y + f * z, DARK) for x, y, z in ((.046, .050, 0), (-.046, .050, 0), (-.030, -.022, 0), (.030, -.022, 0), (.036, .064, -.07), (-.036, .064, -.07))]; b.face([N0, N1, N2, N3], LEG, mid=C); b.face([N0, N1, N5, N4], LEG, mid=hd)      # the nose
    for q in (-1, 1): o = hd + f * .53 + X * q * .066 - u * .06; b.face([b.p(o - f * .03, 8), b.p(o + f * .03, 8), b.p(o - u * .115 + f * .005, 9)], EYE, .3, .6)
    # the lower jaw, open while he runs
    j0 = hd + fwd(face) * .19 - up(face) * .13; ja = face - 11 - 5 * s; jt = j0 + fwd(ja) * .33; J = [b.p(j0 + X * .085, 6), b.p(j0 - X * .085, 6), b.p(jt - X * .055, 7), b.p(jt + X * .055, 7), b.p(j0 - up(ja) * .10 + fwd(ja) * .03, 3)]; mj = (j0 + jt) / 2 - up(ja) * .02
    b.face([b.p(b.v[j], DARK) for j in J[:4]], LEG, mid=mj); b.face([J[0], J[4], J[3]], HEAD, mid=mj); b.face([J[1], J[4], J[2]], HEAD, mid=mj); b.face([J[4], J[2], J[3]], ICE, mid=mj)
    for q in (-1, 1): o = jt - fwd(ja) * .035 + X * q * .052; b.face([b.p(o - fwd(ja) * .025, 8), b.p(o + fwd(ja) * .03, 8), b.p(o + up(ja) * .095, 9)], EYE, .3, .6)
    # ears, laid back a little; cheek fur; the mane: blades of ice along the neck and the withers
    for q in (-1, 1):
        o = hd + f * .02 + u * .10 + X * q * .11; tip = b.p(hd - f * .20 + u * .36 + X * q * .20, 9); a0, a1, a2 = b.p(o + f * .10 + u * .02 - X * q * .07, 6), b.p(o + X * q * .095 - u * .05, 4), b.p(o - f * .11 - X * q * .02, 3); b.face([a0, a1, tip], HEAD); b.face([a1, a2, tip], VEIN)
        c0, c1, c2, c3 = [b.v[ring[i][k]] for i, k in ((5, 1 if q > 0 else 4), (6, 1 if q > 0 else 4), (6, 2 if q > 0 else 3), (5, 2 if q > 0 else 3))]; nn = np.cross(c2 - c0, c3 - c1) * q; nn /= np.linalg.norm(nn); nn *= np.sign(nn[0]) * q      # the eye lies on the cheek
        b.face([b.p((c0 * (1 - x) + c1 * x) * (1 - y) + (c3 * (1 - x) + c2 * x) * y + nn * .006, 9) for x, y in ((-.02, .00), (.86, .30), (.70, .50), (.10, .40))], EYE, .6, .9, mid=hd)
        for g, l, h in ((.0, .40, -.05),): c = hd + f * (g - .06) + u * h; b.face([b.p(c + X * q * .20 + u * .11, 8), b.p(c + X * q * .15 - u * .13, 6), b.p(c - f * l + X * q * (.36 - .02 * s) - u * .06, 9)], TAIL)
    for d, l, h in ((-.62, .40, .19), (-.34, .46, .23), (-.02, .40, .18)):
        c, a = (N + fwd(neck) * (-d - .3) if d < -.31 else back(d + .06)), (neck if d < -.31 else A(d)); y = .24 if d < -.31 else .23; r0, r1 = c + up(a) * (y + .02) + fwd(a) * .12, c + up(a) * (y - .02) - fwd(a) * .10; tip = b.p(r1 - fwd(a - 8 + 6 * sin(w - 1 + d)) * l + up(a) * h, 9)
        for q in (-1, 1): b.face([b.p(r0 + X * q * .015, 9), b.p(r1 + X * q * .085 - up(a) * .05, 6), tip], TAIL)
    # the legs: three-edged, a sharp shin in front
    def leg(at, x, joints, sizes, tones):
        """joints: (angle, length) down the limb; sizes: (half width, shin, calf) at every ring"""
        P_, p = [at], at
        for a, l in joints: p = p + down(a) * l; P_.append(p)
        rings = []
        for i, (p, (wd, sh, ca), t) in enumerate(zip(P_, sizes, tones)):
            a = joints[0][0] * .3 if i == 0 else joints[-1][0] if i == len(joints) else (joints[i - 1][0] + joints[i][0]) / 2
            f_ = -up(0) * -sin(rad(a)) + V(0, 0, 1) * cos(rad(a)); f_ = V(0, sin(rad(a)), cos(rad(a))); foot = i == len(joints); g = V(0, 0, 1) * .5 + f_ * .5 if foot else f_
            rings.append([b.p(p + X * x + g * sh, t), b.p(p + X * (x + wd) - f_ * ca, t - 1), b.p(p + X * (x - wd) - f_ * ca, t - 1)])
        for i in range(len(joints)):
            for k in range(3): b.face([rings[i][k], rings[i][(k + 1) % 3], rings[i + 1][(k + 1) % 3], rings[i + 1][k]] if k != 2 else [rings[i][0], rings[i][2], rings[i + 1][2], rings[i + 1][0]], LEG if k != 1 else ICE, i / len(joints), (i + 1) / len(joints), mid=(P_[i] + P_[i + 1]) / 2 + X * x)
        return P_[-1]
    lows = []
    for q in (-1, 1):
        v = w - q * .38; e_, F = cos(v), max(0, -sin(v)) ** 1.3; mix = lambda a, m, c: m + (a - m) * e_ if e_ > 0 else m + (m - c) * e_
        a1, a2 = mix(52, 8, -34) + 22 * F, mix(66, -2, -58) - 78 * F; sh = N + fwd(nose_up) * -.02 - up(nose_up) * .14
        lows.append((leg(sh, q * .155, ((a1, .42), (a2, .37), (a2 + 14 - 50 * F, .13)), ((.10, .19, .18), (.072, .10, .095), (.044, .055, .055), (.058, .12, .04)), (3, 4, 6, 9)), "f"))
        v = w + q * .34; e_, F = cos(v), max(0, sin(v)) ** 1.3
        a1, a2, a3 = mix(-40, 20, 66) + 14 * F, mix(-72, -34, -4) - 34 * F, mix(-58, 2, 44) + 22 * F
        lows.append((leg(back(.86) - up(A(.86)) * .07, q * .135, ((a1, .44), (a2, .40), (a3, .36)), ((.115, .25, .23), (.085, .135, .13), (.044, .055, .065), (.058, .12, .04)), (3, 3, 5, 9)), "h"))
    # the tail streams behind: a brush, thickest in its second third
    p = back(.84) + up(A(1.)) * .05; rings, mids = [], []; lag = [14 * sin(w - .5) - 6, 16 * sin(w - 1.3) + 2, 16 * sin(w - 2.2) + 8]
    for i, (l, wd, hi, lo, t) in enumerate(((.40, .085, .09, .09, 7), (.40, .14, .15, .12, 8), (.52, .11, .11, .14, 9))):
        g = A(1.) * (.9, .5, .35)[i] - lag[i] * (.25, .7, .8)[i];                                  # it begins inside the hips and swings from there
        u = up(g); rings.append([b.p(p + u * hi, t), b.p(p + X * wd - u * lo, t - 3), b.p(p - X * wd - u * lo, t - 3)]); mids.append(p - fwd(g) * l / 2); p = p - fwd(g) * l
    end = b.p(p, 9)
    for i in range(2):
        for k in range(3): b.face([rings[i][k], rings[i][(k + 1) % 3], rings[i + 1][(k + 1) % 3], rings[i + 1][k]] if k != 2 else [rings[i][0], rings[i][2], rings[i + 1][2], rings[i + 1][0]], TAIL, i / 3, (i + 1) / 3, mid=mids[i])
    for k in range(3): b.face([rings[2][k], rings[2][(k + 1) % 3], end], TAIL, .66, 1, mid=mids[2])
    marks["core"] = C + fwd(nose_up) * .10 - up(nose_up) * .06
    low = min(l[0][1] for l in lows); return b, marks, low

def gallop():
    out = [wolf(tau * i / P) for i in range(P)]; low = np.array([o[2] for o in out]); lift = np.array([.045 + .13 * max(0, cos(2 * tau * i / P)) for i in range(P)]) - low; k = np.fft.rfft(lift); k[3:] = 0; lift = np.fft.irfft(k, P)      # the lowest paw touches the ground while he stands on it, and leaves it twice in a stride
    frames = [(np.array(o[0].v) + (0, l, 0)) * S for o, l in zip(out, lift)]; marks = {n: np.array([(o[1][n] + (0, l, 0)) * S for o, l in zip(out, lift)]) for n in out[0][1]}
    return out[0][0], frames, marks

# ---------------------------------------------------------------- tusks. 1 high, 1 = half as wide at the thickest; they lean out first and then curve far into the field
def tusk(rows, tile, lobe=False):
    b = Build(); rings = []
    for y, z, wd, dp, t in rows[:-1]: rings.append([b.p((0, y - .02, z + dp), t), b.p((wd, y + .01, z - .10 * dp), t - 2), b.p((.12 * wd, y, z - dp), t - 3), b.p((-wd, y - .01, z + .05 * dp), t - 2)])      # a keel towards the field, a blunt back
    y, z, *_ , t = rows[-1]; tip = b.p((0, y, z), t); ys = [r[0] for r in rows]
    for i in range(len(rings)):
        for k in range(4):
            q0, q1 = rings[i][k], rings[i][(k + 1) % 4]; u = (k / 2 % 1, k / 2 % 1 + .5)
            if i + 1 < len(rings): b.face([q0, q1, rings[i + 1][(k + 1) % 4], rings[i + 1][k]], tile, 1 - max(0, ys[i]), 1 - ys[i + 1], *u, mid=V(0, (ys[i] + ys[i + 1]) / 2, (rows[i][1] + rows[i + 1][1]) / 2))
            else: b.face([q0, q1, tip], tile, 1 - ys[i], 0, *u, mid=V(0, (ys[i] + ys[i + 1]) / 2, (rows[i][1] + rows[i + 1][1]) / 2))
    return b
CANINE = [(-.08, 0, .80, .85, 9), (.10, -.10, 1., 1., 6), (.34, -.10, .74, .78, 3), (.62, .55, .50, .50, 5), (.84, 1.55, .25, .26, 8), (1., 2.7, 0, 0, 9)]
MOLAR = [(-.10, 0, .85, .80, 9), (.14, -.06, 1.05, .90, 6), (.48, .05, .66, .60, 4), (.78, .42, .30, .30, 7), (1., .95, 0, 0, 9)]
def gum():
    """the ground a tooth has broken open: a jagged collar round its foot, 1 = the way to the next tooth along x; both ends run into the ground"""
    b = Build(); rows = [[(x, y, z, t) for y, z, t in zip((-.1, a, c, -.1), (e, f, -g, -h), (3, 8, 7, 1))] for x, a, c, e, f, g, h in ((-.40, -.04, -.06, .34, .16, .10, .30), (-.13, .62, .34, 1.02, .56, .70, 1.12), (.11, .32, .58, 1.10, .66, .62, .98), (.36, -.06, -.04, .26, .06, .14, .36))]       # a collar on both sides of the tooth
    r = [[b.p(q[:3], q[3]) for q in row] for row in rows]
    for i in range(3):
        for k in range(3): b.face([r[i][k], r[i + 1][k], r[i + 1][k + 1], r[i][k + 1]], GUM, k / 3, (k + 1) / 3, i / 3, (i + 1) / 3, mid=V(0, -.5, 0))
    return b

# ---------------------------------------------------------------- Blender
def mesh(name, b, frames=None, at=(0, 0, 0)):
    vs = frames[0] if frames else np.array(b.v); Z = lambda p: (-p[0], -p[2], p[1])                   # the game's y is up
    me = bpy.data.meshes.new(name); me.from_pydata([Z(p) for p in vs], [], [f[0] for f in b.f]); uv = me.uv_layers.new(name="magic_ice"); i = 0
    for _, _, c, _ in b.f:
        for x, y in c: uv.data[i].uv = (x, 1 - y); i += 1
    col = me.color_attributes.new("tone", "FLOAT_COLOR", "POINT")
    for i, t in enumerate(b.tone): col.data[i].color = (*[a + (c - a) * (t if t < DARK else 0) / 9 for a, c in ((.02, .85), (.12, .96), (.55, 1.))], 1)
    o = bpy.data.objects.new(name, me); o.location = at; bpy.context.scene.collection.objects.link(o); me.materials.append(bpy.data.materials.get("ice"))
    if frames:
        o.shape_key_add(name="Basis"); o.data.shape_keys.use_relative = True
        for k in range(1, len(frames)):
            s = o.shape_key_add(name=f"gallop_{k}")
            for j, p in enumerate(frames[k]): s.data[j].co = Z(p)
        for k in range(1, len(frames)):
            for t in range(len(frames) + 1): s = o.data.shape_keys.key_blocks[k]; s.value = float(t % len(frames) == k); s.keyframe_insert("value", frame=1 + t * 3)
    return o
def write(into):
    L = "".join(chr(c) for c in range(35, 127) if chr(c) not in '\\'); n = len(L)                    # two signs a number, a 1/1200 of a block fine
    num = lambda x: (lambda i: L[i // n] + L[i % n])(int(round(float(x) * 1200)) + n * n // 2); one = lambda i: L[i]
    assert all(abs(np.array(f)).max() * 1200 < n * n // 2 for _, fr in MESHES.values() for f in fr or [])
    def text(s): return "\n            + ".join(f'"{s[i:i + 200]}"' for i in range(0, len(s), 200))
    objs = {}
    for name, (b, fr) in MESHES.items():
        me = bpy.data.objects[name].data; keys = me.shape_keys.key_blocks if me.shape_keys else None; back_ = lambda c: (-c[0], c[2], -c[1])          # read back out of the Blender mesh
        co = [[back_(p.co) for p in k.data] for k in keys] if keys else [[back_(p.co) for p in me.vertices]]
        uvs = me.uv_layers[0].data; faces = []
        for p in me.polygons: ix = list(p.vertices); uv = [uvs[l].uv for l in p.loop_indices]; ix += ix[-1:] * (4 - len(ix)); uv += uv[-1:] * (4 - len(uv)); faces.append((ix, uv, b.f[p.index][1] + 16 * b.f[p.index][3]))
        objs[name] = ("".join(num(x) for f in co for p in f for x in p), "".join(one(t) for t in b.tone), "".join(num(i / 1200) for ix, _, _ in faces for i in ix) , "".join(num(x) for _, uv, _ in faces for q in uv for x in (q[0], 1 - q[1])), "".join(one(t) for *_, t in faces)); print(name, len(me.vertices), "points", len(faces), "faces", sum(map(len, objs[name])), "signs")
    m = lambda n: "".join(num(x) for p in MARKS[n] for x in p)
    src = f'''package com.newuniverse.nusmp.vfx.client.follower.magic;

/** The ice wolf (8 moments of its gallop), the two tusks and the gum of White Hunt. Written by docs/owner/art/follower_rework/v3/magic/models/winter_pack.py out of winter_pack.blend: change it there, not here. */
final class WhiteHuntModels {{
    private static final int BASE = {n};
    /** One mesh: {{@code frames}} times the places of its points, how pale each point is (0-9, 10 = nose and mouth), and for every face four points, their places in the picture and its kind of ice. */
    static final class Shape {{
        final int points, faces, frames;
        final float[] at, uv;
        final int[] face;
        final byte[] tone, kind;
        /** Where its points are now ({{@link WhiteHuntPack}} fills it). Render thread only. */
        final float[] now;
        Shape(String at, String tone, String face, String uv, String kind) {{
            points = tone.length(); faces = kind.length(); this.at = numbers(at); frames = this.at.length / points / 3; this.uv = numbers(uv); now = new float[points * 3];
            float[] f = numbers(face); this.face = new int[f.length];
            for (int i = 0; i < f.length; i++) this.face[i] = Math.round(f[i] * 1200);
            this.tone = signs(tone); this.kind = signs(kind);
        }}
    }}
    private static int sign(char c) {{ return c - 35 - (c > 92 ? 1 : 0); }}
    private static byte[] signs(String s) {{ byte[] o = new byte[s.length()]; for (int i = 0; i < o.length; i++) o[i] = (byte) sign(s.charAt(i)); return o; }}
    static float[] numbers(String s) {{ float[] o = new float[s.length() / 2]; for (int i = 0; i < o.length; i++) o[i] = (sign(s.charAt(i * 2)) * BASE + sign(s.charAt(i * 2 + 1)) - BASE * BASE / 2) / 1200f; return o; }}

    /** The kinds: his eyes (only light), and the ridge the teeth stand in. */
    static final int EYE = {EYE}, GUM_ICE = {GUM};
    /** Added to the kind of a sheet that is seen from both sides; every other face looks outward. */
    static final int SHEET = 16;
''' + "".join(f"    static final Shape {name} = new Shape(\n            " + ",\n            ".join(text(q) for q in objs[name]) + ");\n" for name in objs) + f'''    /** The light in his chest at the same 8 moments. */
    static final float[] CORE = numbers("{m('core')}");

    private WhiteHuntModels() {{}}
}}
'''
    open(into, "w").write(src)

if __name__ == "__main__":
    bpy.ops.wm.read_factory_settings(use_empty=True); mat = bpy.data.materials.new("ice"); mat.use_nodes = True; nt = mat.node_tree; bsdf = next(n for n in nt.nodes if n.type == "BSDF_PRINCIPLED"); c = nt.nodes.new("ShaderNodeVertexColor"); c.layer_name = "tone"; nt.links.new(c.outputs[0], bsdf.inputs["Base Color"])
    b, frames, MARKS = gallop(); MESHES = {"WOLF": (b, frames), "CANINE": (tusk(CANINE, TUSK), None), "MOLAR": (tusk(MOLAR, TUSK2), None), "GUM": (gum(), None)}
    for i, (n, (q, f)) in enumerate(MESHES.items()): mesh(n, q, f, (i * 2.5, 0, 0))
    bpy.context.scene.frame_end = 24; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "winter_pack.blend"), compress=True); write(sys.argv[1])

"""Daemon wings, second design: arm, forearm, thumb claw and four finger bones; the skin between them is stretched and folded by the bones. For the owner's yes, not in the mod yet.
Every pose is five numbers, so the game can move the same bones: raise and sweep of the shoulder, bend of the elbow, turn of the wrist, spread of the fingers."""
import math, os, sys
import numpy as np
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from make_styles import *; from skin_render import faces
SK, BO, CL = ramp("#7a1d2e", 1.35), ramp("#2c2733", 1.35), ramp("#b9ab98", 1.1)
HUM, FORE, FINGERS, WEDGE = 7, 10, (19, 18, 15, 12), 32

def sheet():
    """one texture: 4 finger skins, forearm skin, arm skin, bone strips"""
    img, at, y0 = Image.new("RGBA", (128, 128)), {}, 0
    def skin(n, w, h, inside, edge):
        nonlocal y0
        for x in range(w):
            for y in range(h):
                if not inside(x + .5, y + .5): continue
                e = edge(x + .5, y + .5); l = 3 if e > .8 else 2
                if e < .30: l = 1
                if e < .12: l = 0
                for X in (x, 2 * w - 1 - x): img.putpixel((X, y0 + y), (*SK[l], 255))
        at[n] = (0, y0, w, h); y0 += h
    for i in range(3):
        a, b = FINGERS[i], FINGERS[i + 1]; R = lambda p, a=a, b=b: a + (b - a) * p - 4.2 * math.sin(math.pi * p) ** .8 if 0 <= p <= 1 else 0
        ph = lambda x, y: math.degrees(math.atan2(y, x)) / WEDGE
        skin(f"f{i}", a, math.ceil(a * math.sin(math.radians(WEDGE))) + 1, lambda x, y, R=R, ph=ph: ph(x, y) <= 1 and math.hypot(x, y) <= R(ph(x, y)), lambda x, y, ph=ph: 1 - abs(ph(x, y) - .45) * 1.9)
    low = lambda x: 8 + (FINGERS[3] - 8) * x / FORE - 2.6 * math.sin(math.pi * x / FORE)
    skin("fore", FORE, 12, lambda x, y: y <= low(x), lambda x, y: 1 - abs(x / FORE - .5) * 1.7)
    skin("hum", HUM, 9, lambda x, y: y <= 5 + 3.2 * x / HUM - 1.2 * math.sin(math.pi * x / HUM), lambda x, y: .75 - abs(x / HUM - .5))
    for n, m in (("bone", BO), ("claw", CL)):
        for x in range(64):
            for y in range(6): img.putpixel((x, y0 + y), (*m[min(4, (3 if y in (0, 2) else 1) + (1 if x % 6 == 2 else 0))], 255))
        at[n] = (0, y0, 64, 6); y0 += 6
    return img, at
IMG, AT = sheet(); TEX = np.asarray(IMG)

def rz(t): c, s = math.cos(math.radians(t)), math.sin(math.radians(t)); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1.]])
def ry(t): c, s = math.cos(math.radians(t)), math.sin(math.radians(t)); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])

def wing(raise_, sweep, elbow, wrist, spread):
    """spread 0 = fingers closed on each other, 1 = open. Returns the quads of both wings."""
    out = []; F = np.diag([-1., 1, 1])
    def put(M, o, lo, sz, tex, flat=False):
        for f, (P, U, V, N) in faces(lo, sz, 0).items():
            if flat and f not in ("front", "back"): continue
            x, y, w, h = AT[tex]; lu = (x, y, w, h) if f == "front" else (x + w, y, w, h)
            if not flat: lu = (0, y, max(1, round(np.abs(U).max())), max(1, round(np.abs(V).max())))
            for S in (np.eye(3), F): out.append((S @ (M @ P + o), S @ M @ U, S @ M @ V, S @ M @ N, TEX, lu))
    A = ry(sweep) @ rz(raise_); s0 = np.array([1.2, 20.5, 2.6])
    put(A, s0, (-.5, -1, -1), (HUM + 1, 2, 2), "bone")
    B = A @ rz(elbow); e = s0 + A @ np.array([HUM, 0, 0.])
    put(B, e, (-.5, -.75, -.75), (FORE + .5, 1.5, 1.5), "bone")
    w = e + B @ np.array([FORE, 0, 0.]); C = B @ rz(wrist)
    put(B @ rz(62), w, (0, -.5, -.5), (3, 1, 1), "claw"); put(B, w, (-.9, -1, -1), (1.9, 2, 2), "bone")
    step = 3 + (WEDGE - 3) * spread; k = math.tan(math.radians(step)) / math.tan(math.radians(WEDGE))
    for i, L in enumerate(FINGERS):
        G = C @ rz(-step * i); off = w + G @ np.array([0, 0, .22 * i])
        put(G, off, (0, -.5, -.5), (L * .55, 1, 1), "bone"); put(G, off, (L * .5, -.35, -.35), (L * .42, .7, .7), "bone"); put(G, off, (L * .9, -.4, -.4), (1.8, .8, .8), "claw")
        if i < 3: h = AT[f"f{i}"][3]; put(G @ np.diag([1, k, 1.]), off, (0, -h, .1), (L, h, 0), f"f{i}", True)
    q = .12 + .88 * spread
    put(B @ np.diag([1, q, 1.]), e, (0, -12, .5), (FORE, 12, 0), "fore", True); put(A @ np.diag([1, q, 1.]), s0, (0, -9, .3), (HUM, 9, 0), "hum", True)
    return out

FOLD, OPEN = (-22, -52, 100, -140, .5), (38, -20, -22, 14, 1)
UP, DOWN, GLIDE = (66, -38, -18, 10, .92), (4, 4, -12, 4, 1), (30, -24, -20, 16, 1)
mix = lambda a, b, t: tuple(x + (y - x) * t for x, y in zip(a, b)); ease = lambda t: t * t * (3 - 2 * t)

def flap(t):
    """one beat, t 0..1: a hard pull down (40 %), then a slower lift with the elbow leading and the fingers half closed. Wrist and fingers arrive later than the shoulder."""
    def arm(t): t %= 1; return 1 - ease(t / .4) if t < .4 else ease((t - .4) / .6)
    a, b, c = arm(t), arm(t - .07), arm(t - .14); lift = max(0, math.sin(math.pi * (((t - .4) % 1) / .6))) if (t % 1) > .4 else 0
    v = [DOWN[i] + (UP[i] - DOWN[i]) * (a, a, b, c, c)[i] for i in range(5)]
    v[2] -= 26 * lift; v[3] -= 16 * lift; v[4] -= .20 * lift; return tuple(v), (.9 * math.sin(2 * math.pi * (t - .12)))

def shifted(q, dy): return [(p + np.array([0, dy, 0]), *r) for p, *r in q]
if __name__ == "__main__":
    B = os.path.join(D, "..", "bodies"); body = skin_quads(Image.open(os.path.join(B, "daemon.png")), False) + geo_quads(os.path.join(B, "pmx_daemon.geo.json"), Image.open(os.path.join(B, "pmx_daemon.png")))
    IMG.save(os.path.join(D, "daemon_wings2.png")); V = dict(size=(72, 58), center=(0, 21, 0)); cells = []
    old = wings(0, os.path.join(T, "_w"))
    for n, w in (("BEFORE", old), ("AFTER: open", wing(*OPEN)), ("AFTER: folded (standing)", wing(*FOLD)), ("AFTER: wings up", wing(*UP)), ("AFTER: pulled down", wing(*DOWN)), ("AFTER: glide", wing(*GLIDE))):
        a, b = draw(body + w, 25, 6, 6, **V), draw(body + w, 180, 6, 6, **V); o = Image.new("RGB", (a.width * 2, a.height)); o.paste(a, (0, 0)); o.paste(b, (a.width, 0)); cells.append((n, o))
    grid(cells, 2, os.path.join(D, "sheet_wings2.png"))
    seq = [(mix(FOLD, (-19, -49, 97, -137, .56), math.sin(2 * math.pi * k / 10) * .5 + .5), 0) for k in range(10)]
    seq += [(mix(seq[-1][0], UP, ease(k / 6)), 0) for k in range(1, 7)] + [flap(k / 12) for k in range(36)]
    seq += [(mix(UP, GLIDE, ease(k / 5)), 0) for k in range(1, 6)] + [(mix(GLIDE, OPEN, .25 * math.sin(2 * math.pi * k / 12)), .4 * math.sin(2 * math.pi * k / 12)) for k in range(12)] + [(mix(GLIDE, FOLD, ease(k / 9)), 0) for k in range(1, 10)]
    fr = []
    for p, dy in seq:
        q = shifted(body + wing(*p), dy); a, b = draw(q, 25, 6, 5, **V), draw(q, 180, 6, 5, **V); o = Image.new("RGB", (a.width * 2, a.height)); o.paste(a, (0, 0)); o.paste(b, (a.width, 0)); fr.append(o.quantize(64))
    fr[0].save(os.path.join(D, "daemon_wings2.gif"), save_all=True, append_images=fr[1:], duration=60, loop=0); print(len(fr), "frames")

"""A film of the hanging ball: the arm's path comes from here, the chain from HangMath.java (through a small runner), so the picture shows the game's own maths.
python -B hang_strip.py <model dir> <class path with HangMath and Strip> <strip.png> <film.gif>     run `maces.py <model dir> x.png rems_morning_star --next --hand` first"""
import os, subprocess, sys

OUT, CPATH, STRIP, FILM = sys.argv[1:5]; sys.argv = ["x", OUT, "x"]
from clover_sheet import *
import compare as CP, maces2 as M2
import numpy as np
from concurrent.futures import ProcessPoolExecutor
from PIL import Image, ImageDraw, ImageFont

I = "rems_morning_star"; KEY = [(0, 18), (.5, 18), (.8, 165), (1.0, 165), (1.18, 25), (1.5, 25), (1.8, 18), (3.4, 18)]; FPS = 60
w, _ = M2.R[I](); m = V.load(os.path.join(OUT, I + ".txt")); ly, P, UV, N = m["quads"]; parts = [q[0] for q in w.q]; assert len(parts) == len(P)
a, b = np.array([v for q in w.q for v in q[3]]), P.reshape(-1, 3); f = np.ptp(b[:, 1]) / np.ptp(a[:, 1]); sh = b[0] - a[0] * f; assert np.abs(a * f + sh - b).max() < .05
r = w.rig; piv = [(r["root"] + r["step"] * k) * f + sh for k in range(r["links"] + 1)] + [r["tip"] * f + sh]; bone = np.array([int(p[4:]) if p.startswith("link") else r["links"] if p == "ball" else -1 for p in parts])
arm = lambda t: float(np.interp(t, *zip(*KEY))); ease = lambda t: arm(t)
W, H = 520, 620


def pose(deg, s): return V.in_hand(m, A.display(I), V.figure(s, CP.SKIN, arm=deg, bright=1))


def scene(yaw=100):
    y, p = np.radians(yaw), np.radians(4); at = np.array((.1, 1.2, -.55)); return V.Scene(W, H, at + 6.4 * np.array((np.sin(y) * np.cos(p), np.sin(p), -np.cos(y) * np.cos(p))), at, 28, (.36, .39, .46))


def turn(u, v):
    """The shortest turn from direction u to v."""
    c = np.cross(u, v); d = float(u @ v)
    if d < -.9999: q = np.cross(u, (1, 0, 0) if abs(u[0]) < .9 else (0, 1, 0)); q /= np.linalg.norm(q); return 2 * np.outer(q, q) - np.eye(3)
    k = np.array(((0, -c[2], c[1]), (c[2], 0, -c[0]), (-c[1], c[0], 0))); return np.eye(3) + k + k @ k / (1 + d)


def frame(job):
    t, rel = job; s = scene(); X = pose(arm(t), s); B = X(np.array(piv), False); S_ = B[0] + rel; L = X(P.reshape(-1, 3), False).reshape(P.shape).copy(); Nn = X(N.reshape(-1, 3), True).reshape(N.shape).copy()
    for k in range(len(piv) - 1):
        u, v = B[k + 1] - B[k], S_[k + 1] - S_[k]; R = turn(u / np.linalg.norm(u), v / np.linalg.norm(v)); q = bone == k; L[q] = (L[q] - B[k]) @ R.T + S_[k]; Nn[q] = Nn[q] @ R.T
    V.put(s, dict(m, quads=(ly, L, UV, Nn)), os.path.join(OUT, I)); im = s.image(); return im


if __name__ == "__main__":
    s = V.Scene(8, 8, (0, 1, 3), (0, 1, 0), 28, (0, 0, 0)); T = np.arange(0, KEY[-1][0], 1 / FPS); roots = np.array([pose(arm(t), s)(np.array(piv[:1]), False)[0] for t in T]); B = pose(18, s)(np.array(piv), False); ln = np.linalg.norm(np.diff(B, axis=0), axis=1)
    print("base chain direction (0 -1 0 = straight down):", ((B[-1] - B[0]) / np.linalg.norm(B[-1] - B[0])).round(3), "lengths", ln.round(3))
    txt = "%d %s\n" % (len(ln), " ".join("%.6f" % v for v in ln)) + "\n".join("%.6f %.6f %.6f" % tuple(v) for v in roots)
    got = subprocess.run(["java", "-cp", CPATH, "Strip"], input=txt, capture_output=True, text=True, check=True).stdout.split("\n"); pos = [np.array(l.split(), float).reshape(-1, 3) for l in got if l.strip()]; assert len(pos) == len(T)
    pick = list(range(0, len(T), 3))
    with ProcessPoolExecutor(4) as ex: ims = list(ex.map(frame, [(T[k], pos[k]) for k in pick], chunksize=4))
    ims[0].save(FILM, save_all=True, append_images=ims[1:], duration=50, loop=0)
    show = [(.45, "Standing still"), (.75, "Arm goes up"), (1.0, "Raised"), (1.1, "Swinging down"), (1.25, "Ball swings through"), (1.6, "Swings back"), (3.35, "Hangs again")]
    o = Image.new("RGB", (4 * (W + 8), 2 * (H + 56)), (16, 18, 26)); d = ImageDraw.Draw(o)
    for n, (t, c) in enumerate(show): k = min(range(len(pick)), key=lambda k: abs(T[pick[k]] - t)); x, y = n % 4 * (W + 8), n // 4 * (H + 56); o.paste(ims[k], (x, y)); d.text((x + 10, y + H + 8), c, font=ImageFont.load_default(30), fill="white")
    o.save(STRIP)

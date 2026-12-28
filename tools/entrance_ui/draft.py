#!/usr/bin/env python3
"""First draft of the dungeon's new landmark entrance (idea 5 of docs/owner/dungeon_rework_2_plan.md): blocks in a grid, drawn with a small voxel ray marcher.
A picture for the owner's yes, not game data.   python3 tools/entrance_ui/draft.py <out folder>"""
import sys
import numpy as np
from PIL import Image

N, H, G, C = 150, 112, 44, 75                       # width, height, ground row, centre
rng = np.random.default_rng(7)
PAL = {1: (92, 128, 62), 2: (112, 84, 58), 3: (112, 112, 116), 4: (62, 62, 70), 5: (44, 42, 52), 6: (226, 178, 70), 7: (124, 58, 200), 8: (110, 230, 240), 9: (150, 148, 150),
       10: (70, 48, 32), 11: (58, 98, 48), 12: (40, 26, 66), 13: (190, 120, 255), 14: (86, 82, 94)}
GLOW = {7: .9, 8: 1.0, 13: 1.15}
g = np.zeros((N, H, N), np.uint8)
X, Z = np.meshgrid(np.arange(N) - C, np.arange(N) - C, indexing="ij")
R, A = np.hypot(X, Z), np.arctan2(Z, X) % (2 * np.pi)
Y = np.arange(H)

hill = np.round(2.2 * np.sin(X / 17) * np.cos(Z / 21) + 1.6 * np.sin((X + Z) / 11)).astype(int)
hill = np.where(R < 34, 0, np.where(R < 44, np.round(hill * (R - 34) / 10).astype(int), hill))
for y in range(H):
    g[:, y, :] = np.where(y < G + hill - 3, 3, np.where(y < G + hill, 2, np.where(y == G + hill, 1, 0)))

# the plaza: three rings of paving, sunken steps toward the shaft
pave = rng.random((N, N))
for r0, r1, a, b in ((15, 20, 4, 14), (20, 27, 14, 9), (27, 33, 9, 3)):
    m = (R >= r0) & (R < r1)
    g[:, G, :][m] = np.where(pave[m] < .25, b, a)
g[:, G, :][(R >= 19.5) & (R < 20.5)] = 6
g[:, G, :][(R >= 27) & (R < 33) & (pave > .86)] = 1
for k in range(8):                                     # rune lines from the claws to the shaft
    d = np.abs((A - k * np.pi / 4 + np.pi) % (2 * np.pi) - np.pi) * R
    g[:, G, :][(d < .8) & (R > 15) & (R < 27)] = 8

# the shaft: 15 wide, 34 deep, banded walls, two turns of stairs along them, the gate lying at the bottom
D = 34
for y in range(G - D, G + 1):
    wall = 4 if (G - y) % 9 else 6
    g[:, y, :][(R >= 15) & (R < 18)] = wall
    g[:, y, :][(R >= 15) & (R < 16) & ((A * 8 / np.pi + y * .35) % 2 < .25) & ((G - y) % 9 > 2)] = 13
    g[:, y, :][R < 15] = 0
g[:, G - D, :][R < 15] = 14
g[:, G - D, :][(R >= 7) & (R < 8.2)] = 6
sw = (A * 3 + R * .9) % (2 * np.pi)
g[:, G - D, :][R < 7] = np.where(sw[R < 7] < 2.2, 13, np.where(sw[R < 7] < 4.2, 7, 12))
for turn in range(2):
    top = G - (turn + A / (2 * np.pi)) * (D - 1) / 2
    for y in range(G - D, G + 1):
        s = (R >= 10.5) & (R < 15) & (y <= top) & (y > top - 3)
        g[:, y, :][s] = np.where(R[s] < 11.5, 6 if y % 2 else 5, 14)

# eight claws bending over the shaft, two of them broken
def ball(p, r, mat):
    lo, hi = np.floor(np.array(p) - r).astype(int), np.ceil(np.array(p) + r).astype(int) + 1
    for x in range(*np.clip((lo[0], hi[0]), 0, N)):
        for y in range(*np.clip((lo[1], hi[1]), 0, H)):
            for z in range(*np.clip((lo[2], hi[2]), 0, N)):
                if (x - p[0]) ** 2 + (y - p[1]) ** 2 + (z - p[2]) ** 2 <= r * r: g[x, y, z] = mat(x, y, z)
for k in range(8):
    ang, end = k * np.pi / 4, .42 if k == 6 else .66 if k == 3 else 1.0
    for t in np.arange(0, end, .012):
        rad = 27 + 8 * np.sin(np.pi * min(1, t * 1.15)) - 17 * t ** 2.4
        p = (C + rad * np.cos(ang), G + 46 * t ** .92, C + rad * np.sin(ang))
        size = 3.5 * (1 - t) ** .8 + .8
        ball(p, size, lambda x, y, z, t=t: 6 if t > .93 else (7 if (x * 7 + y * 3 + z * 5) % 23 == 0 else (5 if (x + y // 3 + z) % 4 else 4)))
    for t in (.16, .2, .52, .74):                                     # thin gold rings, one block high
        if t > end: continue
        rad = 27 + 8 * np.sin(np.pi * min(1, t * 1.15)) - 17 * t ** 2.4
        p, size = (C + rad * np.cos(ang), G + 46 * t ** .92, C + rad * np.sin(ang)), 3.5 * (1 - t) ** .8 + 1.5
        for x in range(int(p[0] - 6), int(p[0] + 7)):
            for z in range(int(p[2] - 6), int(p[2] + 7)):
                if (x - p[0]) ** 2 + (z - p[2]) ** 2 <= size * size: g[x, int(p[1]), z] = 6
    for _ in range(0 if end == 1 else 26):                            # its rubble
        q = 34 + rng.random() * 9
        ball((C + q * np.cos(ang + rng.normal(0, .14)), G + 1, C + q * np.sin(ang + rng.normal(0, .14))), .6 + rng.random() * 1.3, lambda x, y, z: 5 if (x + z) % 3 else 4)

# the broken crown floating over it
for y in range(G + 50, G + 62):
    lift = 2.2 * np.sin(A * 1 + .6)
    seg = (A * 12 / (2 * np.pi)) % 1
    part = (A * 12 / (2 * np.pi)).astype(int)
    m = (R >= 14) & (R < 18.5) & (seg > .13) & (part != 9) & (np.abs(y - (G + 55 + lift + (part % 3 - 1) * .7)) < 1.7)
    g[:, y, :][m] = np.where((np.abs(seg[m] - .56) < .13) & (np.abs(y - (G + 55 + lift[m])) < 1.6), 8, np.where(R[m] > 17.4, 6, 5))

for _ in range(46):                                                   # trees, for size
    a, r = rng.random() * 6.28, 46 + rng.random() * 24
    x, z = int(C + r * np.cos(a)), int(C + r * np.sin(a))
    if not (4 < x < N - 4 and 4 < z < N - 4): continue
    y = G + hill[x, z]; h = rng.integers(4, 7)
    ball((x, y + h + 1, z), 2.6, lambda *_: 11)
    g[x, y:y + h, z] = 10
for x, z in ((C + 21, C + 8), (C + 19, C + 10)): g[x, G + 1:G + 3, z] = 9        # two people, two blocks high


def march(o, d, steps, stop=None):
    """First solid cell along each ray: (hit, cell, normal axis, sign, t)."""
    n = len(d)
    o = np.broadcast_to(o, d.shape).astype(float)
    cell = np.floor(o).astype(int)
    step = np.where(d >= 0, 1, -1)
    inv = 1 / np.where(np.abs(d) < 1e-9, 1e-9, d)
    tm = ((cell + (step > 0)) - o) * inv
    td = np.abs(inv)
    hit, axis, tt = np.zeros(n, bool), np.zeros(n, int), np.zeros(n)
    live = np.arange(n)
    for _ in range(steps):
        a = np.argmin(tm[live], 1)
        t = tm[live, a]
        cell[live, a] += step[live, a]
        tm[live, a] += td[live, a]
        axis[live], tt[live] = a, t
        c = cell[live]
        inside = ((c >= 0) & (c < (N, H, N))).all(1)
        v = np.zeros(len(live), np.uint8)
        v[inside] = g[c[inside, 0], c[inside, 1], c[inside, 2]]
        hit[live[v > 0]] = True
        live = live[(v == 0) & (t < 420)]
        if not len(live): break
    return hit, cell, axis, step, tt


def view(name, eye, look, fov, w=1280, h=720):
    eye, look = np.array(eye, float), np.array(look, float)
    f = look - eye; f /= np.linalg.norm(f)
    r = np.cross(f, (0, 1, 0)); r /= np.linalg.norm(r); u = np.cross(r, f)
    px, py = np.meshgrid((np.arange(w) + .5 - w / 2) / (h / 2), -(np.arange(h) + .5 - h / 2) / (h / 2))
    k = np.tan(np.radians(fov / 2))
    d = (f + (px[..., None] * r + py[..., None] * u) * k).reshape(-1, 3)
    d /= np.linalg.norm(d, axis=1)[:, None]
    hit, cell, axis, step, t = march(eye, d, 420)
    up = np.clip(d[:, 1] * 1.6 + .25, 0, 1)[:, None]
    sky = (1 - up) * np.array((238, 150, 118)) + up * np.array((52, 54, 110))
    img = sky.copy()
    i = np.where(hit)[0]
    c, ax = cell[i], axis[i]
    pos = eye + d[i] * t[i, None]
    v = g[c[:, 0], c[:, 1], c[:, 2]]
    col = np.array([PAL.get(q, (255, 0, 255)) for q in range(16)], float)[v]
    nrm = np.zeros((len(i), 3)); nrm[np.arange(len(i)), ax] = -step[i, ax]
    sun = np.array((-.62, .52, .58)); sun /= np.linalg.norm(sun)
    lit = np.clip(nrm @ sun, 0, 1)
    sh, *_ = march(pos + nrm * .01, np.broadcast_to(sun, pos.shape).copy(), 150)
    lit = np.where(sh, 0, lit)
    amb = .42 + .16 * nrm[:, 1]
    deep = np.clip((G - pos[:, 1]) / D, 0, 1) * (np.hypot(pos[:, 0] - C, pos[:, 2] - C) < 18.5)
    q = np.floor(pos * 16 + nrm * .5).astype(int) // 2                                  # pixels of a block's picture, two by two
    tex = ((q[:, 0] * 73856093 ^ q[:, 1] * 19349663 ^ q[:, 2] * 83492791) & 1023) / 1023
    blk = ((c[:, 0] * 91 ^ c[:, 1] * 57 ^ c[:, 2] * 131) & 63) / 63
    fr = pos - np.floor(pos); fr[np.arange(len(i)), ax] = .5
    edge = (np.minimum(fr, 1 - fr).min(1) < .045) & (t[i] < 90)
    base = col * (.84 + .16 * tex + .14 * blk - .16 * edge)[:, None]
    light = amb[:, None] * np.array((.72, .74, 1.0)) * (1 - .55 * deep)[:, None] + lit[:, None] * np.array((1.12, .86, .62)) + deep[:, None] ** 2 * np.array((.62, .32, 1.0)) * .8
    glow = np.array([GLOW.get(q, 0) for q in range(16)])[v][:, None]
    out = base * np.where(glow > 0, glow + .25, light)
    fog = np.clip((t[i] - 90) / 260, 0, .75)[:, None]
    img[i] = out * (1 - fog) + sky[i] * fog
    far = np.where(hit, t, 400.0)                                                        # the light that stands in the shaft
    beam = np.zeros(len(d))
    for s in np.linspace(0, 1, 90):
        p = eye + d * (far * s)[:, None]
        rr = np.hypot(p[:, 0] - C, p[:, 2] - C)
        beam += np.exp(-(rr / 4.2) ** 2) * (p[:, 1] > G - D) * np.clip(1.15 - (p[:, 1] - G) / 150, .2, 1) * far / 90
    img += (1 - np.exp(-beam * .045))[:, None] * np.array((150, 96, 235))
    im = Image.fromarray(np.clip(img, 0, 255).astype(np.uint8).reshape(h, w, 3))
    im.save(f"{sys.argv[1]}/{name}.png")


if __name__ == "__main__":
    import multiprocessing as mp
    shots = [("entrance_1_far", (C - 92, G + 30, C + 104), (C, G + 24, C), 46), ("entrance_2_above", (C - 34, G + 74, C + 42), (C, G - 4, C), 52),
             ("entrance_3_stairs", (C + 12.5, G - 5, C + 3), (C - 8, G - 25, C - 5), 84)]
    with mp.get_context('fork').Pool(3) as pool: pool.starmap(view, shots)

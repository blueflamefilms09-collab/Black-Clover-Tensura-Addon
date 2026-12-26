"""What Stonehide's effects share: his rock ramp, easing, and a turned block. Everything goes through the tool's Fx (= OrderMesh): box, bar, gem, glow."""
from math import sin, cos, pi, tau
import numpy as np
DARK, SHADE, ROCK, PALE, DUST = 0xFF4A3D39, 0xFF7A6A5E, 0xFF9C8A75, 0xFFC4B196, 0xFFE2D3B4
CLAY, RUST, EMBER, HOT, WHITE = 0xFFA8623F, 0xFFC2541C, 0xFFFF8A32, 0xFFFFC060, 0xFFFFF0C8
STONES = (ROCK, SHADE, PALE, ROCK, DARK)     # CLAY is the red band that runs through every big stone, as in the canyon of his card
clamp = lambda x: min(1., max(0., x))
out = lambda x: 1 - (1 - clamp(x)) ** 3            # quick start, soft landing
fall = lambda x: clamp(x) ** 2                     # gravity
rnd = lambda k, s=0: (sin(k * 12.9898 + s * 78.233) * 43758.5453) % 1

def axes(yaw=0., pitch=0., roll=0.):
    """three unit directions: x turned by yaw, then pitched and rolled"""
    a, b, c, d, e, f = cos(yaw), sin(yaw), cos(pitch), sin(pitch), cos(roll), sin(roll)
    Y, X, Z = np.array([[a, 0, b], [0, 1, 0], [-b, 0, a]]), np.array([[1, 0, 0], [0, c, -d], [0, d, c]]), np.array([[e, -f, 0], [f, e, 0], [0, 0, 1]]); return (Y @ X @ Z).T

def block(m, c, half, colour, yaw=0., pitch=0., roll=0., lit=True):
    """a hewn block: at most 3 faces are drawn"""
    if min(half) > .012: x, y, z = axes(yaw, pitch, roll); m.box(c, x * half[0], y * half[1], z * half[2], colour, lit)

def corners(c, half, rot, seed=0, taper=.86, jag=.14):
    """the eight corners of a hewn stone: narrower on top, every corner knocked a little out of place. order: bottom 4 round, top 4 round"""
    x, y, z = axes(*rot); P = []
    for sy in (-1, 1):
        for k, (sx, sz) in enumerate(((-1, -1), (1, -1), (1, 1), (-1, 1))):
            f = (taper if sy > 0 else 1) * (1 - jag * rnd(seed, k + 4 * sy)); P.append(c + x * half[0] * sx * f + y * half[1] * (sy - (jag * 1.6 * rnd(seed + 3, k) if sy > 0 else 0)) + z * half[2] * sz * f)
    return P

def hewn(m, c, half, colour, rot=(0., 0., 0.), seed=0, band=None, taper=.86, jag=.14):
    """a hewn stone, 3 visible faces. band = (from, to) in 0..1 of its height: there the red clay layer runs through the body, cut into the side faces (7 faces, nothing laid on top, so the painter's order holds)"""
    if min(half) < .015: return
    c = np.array(c, float); P = corners(c, half, rot, seed, taper, jag); up = sum(P[4:]) / 4 - sum(P[:4]) / 4
    m.face(P[4:], colour, up); m.face(P[:4], SHADE, -up)
    for k in range(4):
        a, b, d, e = P[k], P[(k + 1) % 4], P[4 + (k + 1) % 4], P[4 + k]; n = np.cross(b - a, e - a); n = n if n @ ((a + b + d + e) / 4 - c) > 0 else -n
        cut = [0, *(min(1, max(0, v)) for v in band), 1] if band else [0, 1]
        for i in range(len(cut) - 1):
            if cut[i + 1] - cut[i] > .02: s, t = cut[i], cut[i + 1]; m.face([a + (e - a) * s, b + (d - b) * s, b + (d - b) * t, a + (e - a) * t], CLAY if i == 1 else colour, n)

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

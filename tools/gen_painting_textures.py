"""Painted pictures of the Painting Magic figures' storms: python tools/gen_painting_textures.py <out folder>. All drawn here from noise, nothing is copied.
magic_storm_painting.png: four bands (fire, ice, wind, water) that repeat along u; colour = cel tones, alpha = in what order it burns away. magic_paint_splash.png: a splat of wet paint (alpha only)."""
import sys, numpy as np
from PIL import Image
OUT = sys.argv[1]; W, H = 512, 128; rs = np.random.default_rng(76)
def lattice(gw, gh, x, y):
    """noise that repeats after gw cells along x"""
    a = rs.random((gh + 3, gw)); y = np.clip(y, 0, gh + 1.99); i, j = np.floor(y).astype(int), np.floor(x).astype(int); fy, fx = y - i, x - j; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); g = lambda p, q: a[p, q % gw]
    return (g(i, j) * (1 - fx) + g(i, j + 1) * fx) * (1 - fy) + (g(i + 1, j) * (1 - fx) + g(i + 1, j + 1) * fx) * fy
Y, X = np.mgrid[0:H, 0:W].astype(float); X /= W; Y = 1 - Y / H          # Y 0 = the foot of the storm
def band(ramp, bold, fine, slope, ragged):
    warp = lattice(4, 4, X * 4, Y * 4) - .5; q = X + slope * Y + warp * .05
    a = lattice(3, 9, q * 3, Y * 9 + warp * 1.2); b = lattice(5, 22, q * 5, Y * 22 + warp * 2); c = lattice(16, 40, q * 16, Y * 40)
    s = Y * 4 - X * 1 + warp * .55 + a * .55; roll = s - np.floor(s)          # the thick rolls that wind upward (they join up over the seam: 2 turns)
    v = .20 + .50 * roll ** 1.3 * bold + .42 * (b - .12) + .22 * (c - .5) * fine; crest = np.clip((roll - .86) / .14, 0, 1) * (b > .34); v = np.where(roll < .10, v * (.55 + 4.5 * roll), v) + crest * .34
    pal = np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in ramp.split()], float); k = np.clip(v, 0, .999) * len(pal); i = np.minimum(k.astype(int), len(pal) - 1); f = np.clip((k - i - .80) / .20, 0, 1)[..., None]
    rgb = pal[i] * (1 - f) + pal[np.minimum(i + 1, len(pal) - 1)] * f
    high = np.clip(.72 + .08 * roll + .34 * lattice(12, 5, (X + slope * Y * .6) * 12, Y * 5) - ragged * (c - .5) * .35, .10, 1)
    return np.dstack([rgb, high * 255])
bands = [band('A01C06 E03A06 FF6A0C FF9A1C FFC83A FFEC80 FFFCE4', 1.0, 1.2, .55, 1), band('1C58B0 2E8CE0 5CBCF8 98DEFF C8F0FF F0FCFF FFFFFF', 1.0, .8, .55, .6),
         band('7C86A0 A2ABC0 C4CCDA DEE4EC F0F4F8 FFFFFF FFFFFF', .95, .7, .40, .8), band('0E3E9A 1868CC 2C9CF0 5CC8FF A0E8FF DCFAFF FFFFFF', .8, 1.5, .75, .7)]
Image.fromarray(np.clip(np.vstack(bands), 0, 255).astype(np.uint8), 'RGBA').save(OUT + '/magic_storm_painting.png', optimize=True)
N = 256; Y, X = np.mgrid[0:N, 0:N] / N * 2 - 1; r = np.hypot(X, Y); a = np.arctan2(Y, X); arm = np.zeros_like(r)
for k in range(17):
    b = k * 2 * np.pi / 17 + rs.uniform(-.13, .13); l = rs.uniform(.60, .94); w = rs.uniform(.045, .10); d = np.abs((a - b + np.pi) % (2 * np.pi) - np.pi) * np.maximum(r, .05); arm = np.maximum(arm, np.clip((w * (1.25 - .75 * r / l) - d) / .05, 0, 1) * (r < l)); cx, cy = np.cos(b) * l, np.sin(b) * l; arm = np.maximum(arm, np.clip((w * .95 - np.hypot(X - cx, Y - cy)) / .04, 0, 1))
body = np.clip((.52 + .05 * np.sin(a * 5) + .04 * np.sin(a * 9 + 1) - r) / .06, 0, 1); high = np.maximum(arm, body) * (.95 - .55 * np.clip(r, 0, 1)) * (.85 + .15 * np.sin(r * 26 + a * 3))
Image.fromarray(np.dstack([np.full((N, N, 3), 255, np.uint8), (np.clip(high, 0, 1) * 255).astype(np.uint8)]), 'RGBA').save(OUT + '/magic_paint_splash.png', optimize=True)
# magic_flow_painting.png: four bands of flowing paint one can see through (earth, sea, gold, the vouivre's violet); alpha = how thick the paint lies
def flow(ramp, thick, soft=1):
    warp = lattice(4, 3, X * 4, Y * 3) - .5; strand = lattice(3, 14, X * 3, Y * 14 + warp * 2.4); fine = lattice(9, 34, X * 9, Y * 34 + warp * 3); q = np.sin(np.pi * Y)
    pal = np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in ramp.split()], float); v = np.clip(.10 + .31 * (1 - soft) + soft * .62 * strand + .34 * (fine - .4) + .16 * q, 0, .999); k = (v * len(pal)).astype(int)
    a = np.clip((strand - thick) / .05, 0, 1) * np.clip(q * 5 - .35, 0, 1) * (.88 + .12 * fine); return np.dstack([pal[k], np.round(a * 6) / 6 * 255])
Image.fromarray(np.clip(np.vstack([flow('2A160B 43240F 5C3518 784822 976233 B98450', .12, .45), flow('0C50A8 1784DC 38B4F6 7CDEFF C8F8FF FFFFFF', .24), flow('B8761A E8A42C FFCB4C FFE68C FFF8D0 FFFFFF', .26), flow('3C1A66 6A349E 9C5CD0 CC94F4 F0D4FF FFFFFF', .24)]), 0, 255).astype(np.uint8), 'RGBA').save(OUT + '/magic_flow_painting.png', optimize=True)

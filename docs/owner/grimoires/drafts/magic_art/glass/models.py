"""Paints the two pictures of the glass: magic_own_draft (what is mirrored in it, a tile) and magic_kit_draft (its cut edges, its thick green side, its splinters)."""
import numpy as np
from PIL import Image
r = np.random.default_rng(7)
N = 128; y, x = np.mgrid[0:N, 0:N]/N
a = np.full((N, N), .10)
def streak(at, w, k, lean=1):        # a slanted light, seamless
    d = ((x+lean*y-at) % 1+.5) % 1-.5
    return k*(np.abs(d) < w)
a = np.maximum(a, .19*(streak(.18, .10, 1) > 0)); a = np.maximum(a, .27*(streak(.20, .055, 1) > 0)); a = np.maximum(a, .92*(streak(.225, .013, 1) > 0))
a = np.maximum(a, .16*(streak(.62, .13, 1) > 0)); a = np.maximum(a, .55*(streak(.55, .010, 1) > 0)); a = np.maximum(a, .24*(streak(.70, .022, 1) > 0))
a[(a < .12) & (np.sin(6.2832*(2*x-y)) > .72)] = .075
for _ in range(9):                    # a few bubbles and scratches in the glass
    X, Y = r.integers(4, N-4, 2); a[Y:Y+2, X:X+2] = .8; a[Y+2, X:X+2] = .06
im = np.zeros((N, N, 4), np.uint8); im[..., :3] = 255; im[..., 3] = (a*255).astype(np.uint8); Image.fromarray(im).save('tex/magic_own_draft.png', optimize=True)
k = np.zeros((N, N, 3), np.uint8)
H = lambda s: np.array([int(s[i:i+2], 16) for i in (0, 2, 4)], float)
ramp = ['0C3A40', '1B6E70', '7FE8DC', 'F4FFFD', 'FFFFFF', 'FFFFFF', 'D8FFF8', '8FEDE2', '4FBDB6', '1F7F80', '125358', '0C3A40']
for i, c in enumerate(ramp):
    col = np.tile(H(c), (N, 1)); chip = r.random(N//4).repeat(4)[:N]; col *= (.86+.14*(chip > .3))[:, None]; k[:, i] = col
def tile(ox, oy, s, cols, big):        # broken glass: flat facets, no noise
    pts = r.random((big, 2))*s; tone = r.integers(0, len(cols), big); yy, xx = np.mgrid[0:s, 0:s]; d = (xx[..., None]-pts[:, 0])**2+(yy[..., None]-pts[:, 1])**2; o = np.argsort(d, -1); n = o[..., 0]
    c = np.array([H(q) for q in cols])[tone[n]]; e = np.sqrt(np.take_along_axis(d, o[..., 1:2], -1)[..., 0])-np.sqrt(np.take_along_axis(d, o[..., :1], -1)[..., 0]); c[e < .9] = c[e < .9]*.5+H('EFFFFB')*.5; k[oy:oy+s, ox:ox+s] = c
for j in range(2):
    for i in range(2): tile(16+16*i, 16*j, 16, ['1C6E6C', '2E9A92', '57C7BC', '14504F', '9AF0E4'], 9)
for i in range(4): tile(48+16*i, 0, 16, ['EAFFFB', 'BDF6EE', '7FDCD2', '4FB3AE', 'FFFFFF'], 7)
im = np.dstack([k, np.full((N, N), 255, np.uint8)]); Image.fromarray(im[:32]).save('tex/_strip.png'); Image.fromarray(im).save('tex/magic_kit_draft.png', optimize=True); import os; os.remove('tex/_strip.png')

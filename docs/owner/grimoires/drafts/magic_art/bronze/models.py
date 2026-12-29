"""Paints the picture of the bronze: tiles of 16 texels (bright cast, engraved bands, scroll ornament, studs, tarnish, scales/feathers, molten, earth). Light tones; the colour comes from the drawing."""
import numpy as np
from PIL import Image
r = np.random.default_rng(13); k = np.full((128, 128, 3), 255, np.uint8)
H = lambda s: np.array([int(s[i:i+2], 16) for i in (0, 2, 4)], float)
def noise(n, lo): a = r.random((n, n)); a = np.kron(a, np.ones((16//n, 16//n))); return lo+(1-lo)*a
def put(i, a, tint='FFFFFF'): k[i//8*16:i//8*16+16, i % 8*16:i % 8*16+16] = np.clip((a if a.ndim == 3 else a[..., None])*H(tint), 0, 255)
y, x = np.mgrid[0:16, 0:16]
a = .84+.10*noise(8, 0)+.04*noise(16, 0); a[2, 2:8] = 1; a[13, 8:14] = .68; put(0, a, 'FFF2DA')
a = .82+.08*noise(8, 0)
for q in (1, 12): a[q] = 1; a[q+1] = .45; a[q+2] = .95
z = (x % 8); a[(y == 6+np.abs(z-4)//1) & (y > 3) & (y < 11)] = .42; a[(y == 7+np.abs(z-4)) & (y < 12) & (y > 4)] = 1
put(1, a, 'FFEFD2')
a = .82+.08*noise(8, 0); d = np.hypot(x-7.5, y-7.5); th = np.arctan2(y-7.5, x-7.5); sp = (d - th*1.05) % 3.2; a[(sp < 1.0) & (d < 7) & (d > 1)] = .48; a[(sp >= 1.0) & (sp < 1.8) & (d < 7)] = 1; a[[0, 15]] = .55; a[:, [0, 15]] = .55; put(2, a, 'FFF0D4')
a = .76+.08*noise(8, 0)
for cy in (2, 10):
    for cx in (2, 10): d = np.hypot(x-cx-1.5, y-cy-1.5); a[d < 2.6] = .9; a[(d < 2.6) & (x+y > cx+cy+4)] = .5; a[d < 1] = 1
put(3, a, 'FFEED0')
a = (.8+.14*noise(16, 0))[..., None]*(H('D0A058')/255); q = noise(4, 0)*.65+noise(16, 0)*.35 > .55; a[q] = (H('5FA882')/255)*(.72+.28*noise(16, 0)[q][:, None]); put(4, a)
a = np.full((16, 16), .62)
for j in range(4):
    for i in range(5): cx, cy = i*4+(j % 2)*2-1, j*4; d = np.hypot(x-cx-2, (y-cy)*1.0); q = (d < 3.2) & (y >= cy) & (y < cy+5); a[q] = .95-.06*(y[q]-cy); a[q & (d > 2.3)] = .5
put(5, a, 'FFF0D6')
v = noise(4, 0)*.6+noise(8, 0)*.4; pal = np.array([H(c) for c in ('C86018', 'F09028', 'FFC040', 'FFF0A0')]); k[0:16, 96:112] = pal[np.clip(((v-.15)/.7*4).astype(int), 0, 3)]
a = .55+.3*noise(8, 0)+.15*noise(16, 0); put(7, a, 'B89A70')
Image.fromarray(np.dstack([k, np.full((128, 128), 255, np.uint8)])).save('tex/magic_kit_draft.png', optimize=True)

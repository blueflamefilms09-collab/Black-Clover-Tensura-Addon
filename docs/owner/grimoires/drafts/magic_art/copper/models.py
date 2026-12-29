"""Paints the picture of the copper: tiles of 16 texels (brushed plate, hammered plate, riveted plate, verdigris, windings, native copper, cut copper, earth, aged plate). Light tones; the colour comes from the drawing."""
import numpy as np
from PIL import Image
r = np.random.default_rng(12); k = np.full((128, 128, 3), 255, np.uint8)
H = lambda s: np.array([int(s[i:i+2], 16) for i in (0, 2, 4)], float)
def noise(n, lo): a = r.random((n, n)); a = np.kron(a, np.ones((16//n, 16//n))); return lo+(1-lo)*a
def put(i, a, tint='FFFFFF'): k[i//8*16:i//8*16+16, i % 8*16:i % 8*16+16] = np.clip((a if a.ndim == 3 else a[..., None])*H(tint), 0, 255)
y, x = np.mgrid[0:16, 0:16]
a = .82+.12*noise(16, 0)[:, :1]+.05*noise(4, 0); a[4, 1:8] = 1; a[12, 7:15] = .68; put(0, a, 'FFF4EA')
a = .72+.12*noise(8, 0)
for cx, cy in ((3, 3), (11, 2), (7, 8), (14, 9), (2, 12), (11, 14)): d = np.hypot(x-cx, y-cy); a[d < 2.6] = .9; a[(d < 2.6) & (x+y > cx+cy+1)] = .64; a[d < 1.2] = 1
put(1, a, 'FFF2E6')
a = .84+.08*noise(8, 0); a[[0, 15]] = .5; a[:, [0, 15]] = .5; a[1, 1:15] = 1; a[1:15, 1] = 1
for cx, cy in ((3, 3), (12, 3), (3, 12), (12, 12)): a[cy:cy+2, cx:cx+2] = 1; a[cy+2, cx:cx+2] = .45; a[cy:cy+2, cx+2] = .55
put(2, a, 'FFF2E6')
pal = np.array([H(c) for c in ('1F5E54', '2F8A76', '58B99A', '9BE0C0')]); v = noise(16, .5)*.55+noise(4, .5)*.45; k[0:16, 48:64] = pal[np.clip(((v-.52)/.42*4).astype(int), 0, 3)]
a = np.where(y % 4 == 0, .42, np.where(y % 4 == 1, 1., np.where(y % 4 == 2, .85, .66)))+.04*noise(16, 0); put(4, a, 'FFF0E0')
a = .58+.18*noise(16, 0)+.18*noise(4, 0); a[r.random((16, 16)) < .05] = .4; a[r.random((16, 16)) < .06] = 1; put(5, a, 'FFECDC')
a = .84+.08*noise(8, 0)
for q in (0, 8): a[q] = 1; a[:, q] = 1; a[q+7] = .52; a[:, q+7] = .52
put(6, a, 'FFF2E6')
a = .55+.3*noise(8, 0)+.15*noise(16, 0); put(7, a, 'B89A78')
a = (.78+.14*noise(16, 0))[..., None]*(H('D88858')/255); q = noise(4, 0)*.6+noise(16, 0)*.4 > .55; a[q] = (H('4FAE92')/255)*(.75+.25*noise(16, 0)[q][:, None]); put(8, a)
Image.fromarray(np.dstack([k, np.full((128, 128), 255, np.uint8)])).save('tex/magic_kit_draft.png', optimize=True)

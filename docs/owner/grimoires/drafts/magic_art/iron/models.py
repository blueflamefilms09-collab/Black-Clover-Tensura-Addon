"""Paints the picture of the iron: 8 tiles of 16 texels (forged plate, hammered plate, riveted plate, rust, leather, cast iron, mail, earth). Light tones; the colour comes from the drawing."""
import numpy as np
from PIL import Image
r = np.random.default_rng(11); k = np.full((128, 128, 3), 255, np.uint8)
H = lambda s: np.array([int(s[i:i+2], 16) for i in (0, 2, 4)], float)
def noise(n, lo): a = r.random((n, n)); a = np.kron(a, np.ones((16//n, 16//n))); return lo+(1-lo)*a
def put(i, a, tint='FFFFFF'): k[i//8*16:i//8*16+16, i % 8*16:i % 8*16+16] = np.clip(a[..., None]*H(tint), 0, 255)
y, x = np.mgrid[0:16, 0:16]
a = .80+.10*noise(16, 0)[:, :1]+.06*noise(4, 0); a[3, 2:9] = 1; a[11, 7:14] = .66; a[12, 7:14] = 1; put(0, a, 'F2F5FA')
a = .74+.12*noise(8, 0)
for cx, cy in ((3, 3), (11, 2), (7, 8), (14, 9), (2, 12), (11, 14)): d = np.hypot(x-cx, y-cy); a[d < 2.6] = .92; a[(d < 2.6) & (x+y > cx+cy+1)] = .68; a[(d < 1.2)] = 1
put(1, a, 'EEF2F8')
a = .82+.08*noise(8, 0); a[[0, 15]] = .5; a[:, [0, 15]] = .5; a[1, 1:15] = 1; a[1:15, 1] = 1
for cx, cy in ((3, 3), (12, 3), (3, 12), (12, 12)): a[cy:cy+2, cx:cx+2] = 1; a[cy+2, cx:cx+2] = .45; a[cy:cy+2, cx+2] = .55
put(2, a, 'EEF2F8')
a = np.stack([noise(16, .55)*.6+noise(4, .5)*.4]*3, -1); pal = np.array([H(c) for c in ('6E2F18', 'A34A22', 'CF6A2C', 'E8964A')]); k[0:16, 48:64] = pal[np.clip(((a[..., 0]-.55)/.42*4).astype(int), 0, 3)]
a = .7+.2*((x+2*y) % 5 < 3); a[:, 7] = .5; put(4, a, 'C08A5C')
a = .62+.14*noise(16, 0)+.1*noise(4, 0); a[r.random((16, 16)) < .06] = .42; a[r.random((16, 16)) < .04] = .95; put(5, a, 'DDE2EA')
a = np.full((16, 16), .28)
for j in range(4):
    for i in range(4): cx, cy = i*4+(j % 2)*2, j*4; d = np.hypot((x-cx-1.5+8) % 16-8, (y-cy-1.5+8) % 16-8); q = (d > .9) & (d < 2.3); a[q] = .82; a[q & (y < cy+1)] = 1
put(6, a, 'E6EBF2')
a = .55+.3*noise(8, 0)+.15*noise(16, 0); put(7, a, 'B08A62')
Image.fromarray(np.dstack([k, np.full((128, 128), 255, np.uint8)])).save('tex/magic_kit_draft.png', optimize=True)

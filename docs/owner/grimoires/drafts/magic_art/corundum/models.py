"""Paints the picture of the corundum: tiles of 16 texels (cut facets, stepped table, star stone, host rock). Light tones; the colour comes from the drawing."""
import numpy as np
from PIL import Image
r = np.random.default_rng(31); k = np.full((128, 128, 3), 255, np.uint8)
H = lambda s: np.array([int(s[i:i+2], 16) for i in (0, 2, 4)], float)
def noise(n, lo): a = r.random((n, n)); a = np.kron(a, np.ones((16//n, 16//n))); return lo+(1-lo)*a
def put(i, a, tint='FFFFFF'): k[i//8*16:i//8*16+16, i % 8*16:i % 8*16+16] = np.clip((a if a.ndim == 3 else a[..., None])*H(tint), 0, 255)
y, x = np.mgrid[0:16, 0:16]
# cut facets: flat triangles of different tone with a bright edge between
a = np.zeros((16, 16)); tri = (x//8) + 2*(y//8) ; d = ((x % 8)+(y % 8)) >= 8
for q in range(4):
    for h in (False, True): m = (tri == q) & (d == h); a[m] = [.62, .98, .80, .70, .90, .66, .72, .88][q*2+h]
a[(x % 8 == 0) | (y % 8 == 0) | ((x % 8)+(y % 8) == 8)] = 1.0; put(0, a*(.96+.04*noise(16, 0)))
a = .70+.0*x; a[(x+y) % 16 < 4] = .98; a[(x+y) % 16 == 8] = .88; a[[0, 15]] = 1; a[:, [0, 15]] = .55; put(1, a)
a = .66+.14*noise(8, 0); th = np.arctan2(y-7.5, x-7.5); d = np.hypot(x-7.5, y-7.5); a[(np.abs(np.sin(3*th)) < .22) & (d > 1)] = .98; a[d < 2] = 1; put(2, a)
a = .55+.25*noise(8, 0)+.2*noise(16, 0); put(3, a, 'D8C0C8')
Image.fromarray(np.dstack([k, np.full((128, 128), 255, np.uint8)])).save('tex/magic_kit_draft.png', optimize=True)

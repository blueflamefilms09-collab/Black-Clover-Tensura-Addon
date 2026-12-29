# four soft flames as a height map (magic_own_draft, 512 x 256, each 128 x 256, root at the bottom): thick = white-hot, thin = deep red, and they burn away along their own lines
import sys, numpy as np; from PIL import Image
g = np.random.default_rng(11); H, W = 256, 128
def noise(sy, sx, h=H, w=W):
    a = g.random((h // sy + 4, w // sx + 4)); y, x = np.mgrid[0:h, 0:w].astype(float); return at(a, y / sy, x / sx)
def at(a, y, x):
    y = np.clip(y, 0, a.shape[0] - 1.001); x = np.clip(x, 0, a.shape[1] - 1.001); i, j = y.astype(int), x.astype(int); u, v = y - i, x - j; u, v = u * u * (3 - 2 * u), v * v * (3 - 2 * v)
    return (a[i, j] * (1 - v) + a[i, j + 1] * v) * (1 - u) + (a[i + 1, j] * (1 - v) + a[i + 1, j + 1] * v) * u
y, x = np.mgrid[0:H, 0:W].astype(float); f = 1 - y / (H - 1); o = np.zeros((H, W * 4, 4), np.uint8) + 255
for k in range(4):
    s = 1 if k % 2 else -1; warp = (noise(46, 40) - .5) * 60 * f ** .8 + (noise(20, 18) - .5) * 26 * f; X = x + warp - s * 26 * f ** 2.2; Y = y + (noise(34, 26) - .5) * 40
    d = np.zeros((H, W))
    for c, w, top in ((64, 46, 1.0), (30, 26, .62 + .09 * k), (98, 26, .80 - .08 * k), (64 + 14 * s, 18, .9)):      # tongues that grow out of one root
        q = np.clip(f / top, 0, 1); d = np.maximum(d, np.clip(1 - np.abs(X - c - 6 * s * q) / (w * (1 - q) ** .62 + .01), 0, 1) * (1 - q) ** .25)
    a = g.random((40, 24)); b = g.random((90, 50)); n = .62 * at(a, Y / 34 + 2, X / 13 + 5) + .38 * at(b, Y / 15 + 2, X / 6 + 8)
    h = d ** .75 * 1.25 - (n * (.35 + .75 * f)) * .95; h = np.clip(h * 1.15, 0, 1) ** 1.15 * .74; h *= np.clip(np.minimum(x, W - 1 - x) / 10, 0, 1) * np.clip(f * 9, 0, 1) * np.clip((1 - f) * 12, 0, 1)
    o[:, k * W:(k + 1) * W, 3] = (h * 255).astype(np.uint8)
Image.fromarray(o).save(sys.argv[1] + '/magic_own_draft.png'); Image.fromarray(o[..., 3]).save(sys.argv[1] + '/../out/flames_look.png')

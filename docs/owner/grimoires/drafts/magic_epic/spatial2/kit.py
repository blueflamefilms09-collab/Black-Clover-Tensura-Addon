"""our own sheet for spatial magic, 512 x 512, pixel painted: grass and plain white to be tinted by the drawing with the colours of the place, the walls of a hole, the dark outside of space"""
import numpy as np
from PIL import Image
g = np.random.default_rng(11); S = 512
A = np.zeros((S, S, 4), np.uint8)
def hx(c): return np.array([c >> 16 & 255, c >> 8 & 255, c & 255], float)
def put(y0, y1, x0, x1, rgb, mask=None):
    c = A[y0:y1, x0:x1]; m = np.ones(rgb.shape[:2], bool) if mask is None else mask; c[m, :3] = np.clip(rgb, 0, 255)[m]; c[m, 3] = 255
def noise(h, w, ky, kx):
    a = g.random((h // ky + 3, w // kx + 3)); y, x = np.mgrid[0:h, 0:w].astype(float); y /= ky; x /= kx; i, j = y.astype(int), x.astype(int); fy, fx = y - i, x - j
    return (a[i, j] * (1 - fy) + a[i + 1, j] * fy) * (1 - fx) + (a[i, j + 1] * (1 - fy) + a[i + 1, j + 1] * fy) * fx
def grain(h, w, base, amp): return base + (np.floor(g.random((h, w)) * 4) / 3 - .5)[..., None] * amp
# 0..128: grass as light and dark only, 16 px a block; beside it plain white
r = np.kron(.80 + .20 * np.floor(g.random((128, 128)) * 5) / 4, np.ones((1, 1))); r *= np.where((np.indices((128, 128)) // 16).sum(0) % 2, 1, .955); put(0, 128, 0, 128, r[..., None] * 255 * np.ones(3)); put(0, 128, 128, 256, np.full((128, 128, 3), 255.))
# 432..512: earth in clean layers, stone, outside of a sheet of space (blocks drawn in ink), its night side
h = 80; r = grain(h, 128, hx(0x6E4E32), 26); r[:10] = grain(10, 128, hx(0x5C9440), 22); r[34:] = grain(46, 128, hx(0x55565C), 20); r[34:37] = hx(0x3A3B42); put(432, 512, 0, 128, r)
yy, xx = np.mgrid[0:h, 0:128]; P = g.random((26, 2)) * [h, 128]; D = np.stack([np.hypot((yy - p[0]), (xx - p[1] + 64) % 128 - 64) for p in P]); o = np.argsort(D, 0); near = np.sort(D, 0); crease = near[1] - near[0] < 1.3; tone = g.random(26)[o[0]]; slope = (xx * .5 + yy) % 9 < 1
for X, base, line, light, amp in ((128, 0xC9C0E0, 0x4A3F70, 0xF7F2FF, .34), (256, 0x1A1438, 0x8F7FD8, 0x4A3E8C, .7)):                      # crumpled paper: facets, bright creases, the lines of the blocks printed on it
    r = hx(base) * (1 - amp / 2 + amp * np.round(tone * 5) / 5)[..., None]; r[slope & (tone < .35)] *= .86; r[crease] = hx(light)
    r[:, ::16] = r[:, ::16] * .35 + hx(line) * .65; r[::16] = r[::16] * .35 + hx(line) * .65; put(432, 512, X, X + 128, r)
# 256..384: old lacquered planks as light and dark only (32 px a plank, chips, nail heads); 384..512: forged iron with rivets, below it chain links seen flat
r = np.kron(noise(16, 128, 5, 2), np.ones((8, 1))) * .30 + .62 + .10 * np.floor(g.random((128, 128)) * 3) / 2; x = np.arange(128); r *= np.array([.92, 1.05, .86, 1.0])[x // 32]; r[:, x % 32 < 2] *= .28; r[:, x % 32 == 2] *= 1.25; r[noise(128, 128, 5, 3) > .80] *= .45; r[8:11, x % 32 == 16] = .2; r[116:119, x % 32 == 16] = .2; put(0, 128, 256, 384, np.clip(r, 0, 1)[..., None] * 255 * np.ones(3))
r = .55 + .30 * noise(64, 128, 4, 4) + .12 * g.random((64, 128)); y, x = np.mgrid[0:64, 0:128]; q = np.hypot(x % 16 - 8, y % 16 - 8); r[q < 3] = 1; r[(q >= 3) & (q < 4.2)] = .25; put(0, 64, 384, 512, np.clip(r, 0, 1)[..., None] * 255 * np.ones(3))
y, x = np.mgrid[0:64, 0:128]; q = np.maximum(np.abs(x % 16 - 7.5) / 7.5, np.abs(y % 16 - 7.5) / 7.5); r = np.where(q < .42, .06, np.where(q > .8, .55, 1.)); put(64, 128, 384, 512, r[..., None] * 255 * np.ones(3))
Image.fromarray(A).save('tex/magic_kit_draft.png')

"""our own picture for lightning, white on clear: 8 brush-written signs (two rows of four, cells of 128), a dry brush stroke (left below, start at the top), a torn ink edge (right below)"""
import numpy as np
from PIL import Image, ImageFilter
g = np.random.default_rng(7); S = 512
out = np.zeros((S, S), np.float32)
def noise(h, w, ky, kx):
    a = g.random((h // ky + 3, w // kx + 3)); y, x = np.mgrid[0:h, 0:w].astype(float); y /= ky; x /= kx; i, j = y.astype(int), x.astype(int); fy, fx = y - i, x - j
    return (a[i, j] * (1 - fy) + a[i + 1, j] * fy) * (1 - fx) + (a[i, j + 1] * (1 - fy) + a[i + 1, j + 1] * fy) * fx
def stroke(im, p, q, w0, w1):
    """one pull of a flat brush: heavy where it is set down, bristles run dry at the end"""
    h, w = im.shape; y, x = np.mgrid[0:h, 0:w].astype(float); p, q = np.array(p, float), np.array(q, float); d = q - p; l = np.hypot(*d); d /= l
    a = (x - p[0]) * d[0] + (y - p[1]) * d[1]; b = -(x - p[0]) * d[1] + (y - p[1]) * d[0]; f = a / l
    br = g.random(64); lane = np.interp(np.clip(b / w0 * 30 + 32, 0, 63), np.arange(64), br); wide = np.where(f < .15, .8 + f * 1.4, 1) * (w0 + (w1 - w0) * np.clip(f, 0, 1)) + (noise(h, w, 7, 7) - .5) * 2.6
    m = np.clip((wide - np.abs(b)) / 1.2, 0, 1) * np.clip((a + 2) / 2, 0, 1) * np.clip((l + 2 - a + lane * 7 - 5) / 2.5, 0, 1) * np.where((lane > .72) & (f > .45 + .4 * (1 - lane)), .12, 1)
    np.maximum(im, m, out=im)
SIGNS = [  # x, y in a cell of 128: hooks and drops of light that hang from one line; side by side they make one closed band of writing
    [((40, 22), (28, 66)), ((28, 64), (52, 60)), ((52, 58), (44, 104)), ((90, 24), (84, 52))],
    [((64, 22), (64, 84)), ((64, 44), (98, 60)), ((36, 40), (34, 58)), ((58, 104), (72, 100))],
    [((92, 22), (62, 54)), ((60, 52), (88, 74)), ((88, 72), (52, 112)), ((30, 36), (28, 50))],
    [((30, 22), (40, 74)), ((40, 72), (92, 58)), ((92, 56), (94, 88)), ((62, 92), (66, 106))],
    [((66, 22), (40, 62)), ((40, 60), (76, 66)), ((76, 64), (56, 116))],
    [((36, 22), (36, 88)), ((88, 22), (70, 50)), ((70, 48), (96, 92)), ((60, 106), (76, 104))],
    [((84, 22), (90, 70)), ((90, 68), (46, 80)), ((46, 78), (48, 48)), ((60, 96), (54, 116))],
    [((52, 22), (74, 48)), ((74, 46), (42, 74)), ((42, 72), (70, 108)), ((98, 40), (100, 62))]]
for k, s in enumerate(SIGNS):
    c = np.zeros((128, 128), np.float32); c[17:25] = np.clip(noise(8, 128, 3, 9) * .5 + .75, 0, 1); c[8:11] = .7 * (noise(3, 128, 3, 21) > .42)
    for p, q in s: stroke(c, p, q, 4.6, 2.2)
    out[k // 4 * 128:k // 4 * 128 + 128, k % 4 * 128:k % 4 * 128 + 128] = c
h = w = 256; y, x = np.mgrid[0:h, 0:w] / 256.; lane = noise(h, w, 90, 3) * .6 + noise(h, w, 300, 7) * .4         # dry stroke: v 0 set down .. 1 torn out
end = .42 + .58 * (lane * 1.5 - .25); side = np.minimum(x, 1 - x); m = np.clip((side - .05 - .05 * noise(h, w, 30, 30)) * 22, 0, 1) * np.clip((end - y) * 9, 0, 1) * np.clip((y - .03 - .04 * noise(h, w, 5, 9)) * 40, 0, 1) * np.where((lane < .36 + .22 * y), .25 * (1 - y), 1)
out[256:, :256] = m
edge = noise(h, w, 60, 5) * .55 + noise(h, w, 200, 13) * .45; m = np.clip((edge * 1.25 - y * 1.05) * 7, 0, 1) * np.where(noise(h, w, 80, 2) < .3 + .3 * y, .35, 1); out[256:, 256:] = m                       # torn edge: full at v 0, teeth towards v 1
im = np.zeros((S, S, 4), np.uint8); im[..., :3] = 255; im[..., 3] = np.array(Image.fromarray((out * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(.45))); Image.fromarray(im).save('tex/magic_own_draft.png')

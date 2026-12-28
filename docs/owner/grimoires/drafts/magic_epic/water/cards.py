"""Torn pieces of water with an inked outline, painted pixel by pixel on the free lower part of the kit sheet; and the water's own see-through sheet. Run: python cards.py"""
import numpy as np
from PIL import Image
g = np.random.default_rng(11)
INK, NAVY, BLUE, SKY, CYAN, FOAM, WHITE = [tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) for h in '030A24 0A2A6E 1660BE 2E9CE8 7CDCFC D4F4FF FFFFFF'.split()]
def nz(h, w, ky, kx):
    a = g.random((int(h / ky) + 3, int(w / kx) + 3)); y, x = np.mgrid[0:h, 0:w].astype(float); y /= ky; x /= kx; i, j = y.astype(int), x.astype(int); fy, fx = y - i, x - j; fy = fy * fy * (3 - 2 * fy); fx = fx * fx * (3 - 2 * fx)
    return (a[i, j] * (1 - fy) + a[i + 1, j] * fy) * (1 - fx) + (a[i, j + 1] * (1 - fy) + a[i + 1, j + 1] * fy) * fx
def ink(mask, tone, thin=False):
    """tone 0..1 to the ramp, a dark line where the mask ends"""
    h, w = mask.shape; ramp = np.array([NAVY, BLUE, SKY, CYAN, FOAM, WHITE]); out = np.zeros((h, w, 4), np.uint8); k = np.clip(tone * 6, 0, 5.99).astype(int); out[..., :3] = ramp[k]; p = np.pad(mask, 1)
    inner = p[:-2, 1:-1] & p[2:, 1:-1] & p[1:-1, :-2] & p[1:-1, 2:]; out[mask & ~inner] = (*INK, 255); out[..., 3] = np.where(mask, 255, 0); return out
def lash(h=160, w=32):
    """a stroke of water: foam at its head (top), body, then it splits into dry strands"""
    y, x = np.mgrid[0:h, 0:w]; v = y / h; c = w / 2 + (nz(h, 1, 34, 1)[:, :1] - .5) * 7 * np.clip(v * 3, 0, 1); prof = np.clip(np.sqrt(np.clip(v / .10, 0, 1)), 0, 1) * (1 - .45 * v)
    L = (nz(h, 1, 7, 1)[:, :1] * .30 + .72) * prof * (w / 2 - 1); Q = (nz(h, 1, 6, 1)[:, :1] * .34 + .68) * prof * (w / 2 - 1); d = x - c; mask = (d > -L) & (d < Q); strand = nz(h, w, 46, 2.6); mask &= strand > np.clip((v - .42) * 1.25, 0, .86); hole = nz(h, w, 20, 3.2); mask &= ~((hole > .80) & (v > .22))
    u = d / np.maximum(1, np.where(d < 0, L, Q)); t = .40 - .34 * u + (nz(h, w, 40, 3) - .5) * .85; t = np.where(nz(h, w, 60, 2) > .77, .9, t); t = np.maximum(t, 1.15 - v * 9 - nz(h, w, 5, 4) * .5); return ink(mask, t)
def drop(h, w, k):
    y, x = np.mgrid[0:h, 0:w]; v = (y + .5) / h; r = np.where(v < .34, np.sqrt(np.clip(1 - ((v - .34) / .33) ** 2, 0, 1)), np.clip(1 - (v - .34) / .64, 0, 1) ** .85) * (w / 2 - .6) * (1 - .12 * (k % 3)); c = w / 2 - .5 + np.sin(v * 3 + k) * .8; d = x - c; mask = np.abs(d) <= r; t = .42 - .5 * d / np.maximum(1, r) - .2 * (v > .5); t = np.where((d < -r * .15) & (d > -r * .55) & (v > .15) & (v < .42), 1, t); return ink(mask, t)
def clump(n=48):
    """a lump of torn water: a few fat fingers that lean the same way out of one ragged foot"""
    y, x = np.mgrid[0:n, 0:n].astype(float); mask = np.zeros((n, n), bool); t = np.full((n, n), .3); lean = g.random() * .5 + .25
    for f in range(5):
        x0 = 9 + f * 6.5 + g.random() * 3; hi = (.45 + .5 * g.random()) * (n - 8); r0 = 4 + 3.5 * g.random(); v = np.clip((n - 6 - y) / hi, 0, 1); c = x0 + lean * 16 * v ** 1.8; r = r0 * (1 - .35 * v) + .8 * np.sin(y * .7 + f); d = x - c; top = np.hypot(d, (n - 6 - y - hi)) < r0 * .95; one = ((np.abs(d) < r) & (n - 6 - y < hi) & (y < n - 6)) | top; tone = .46 - .42 * d / r0 + .5 * np.clip((v - .75) * 4, 0, 1); t = np.where(one, tone, t); mask |= one
    mask &= ~((nz(n, n, 9, 2.4) > .62) & (y > n * .72)); mask &= ~((nz(n, n, 7, 5) > .86)); return ink(mask, t + (nz(n, n, 14, 2.5) - .5) * .5)
def feather(h=128, w=24, k=0):
    """a long feather of running water: dark shaft side, bright lines, a worn white point"""
    y, x = np.mgrid[0:h, 0:w]; v = y / h; prof = np.clip(np.sqrt(np.clip(v / .10, 0, 1)), 0, 1) * np.clip((1 - v) / .30, 0, 1) ** .55; c = w / 2; L = prof * (w / 2 - 1) * (.92 + .08 * nz(h, 1, 5, 1)[:, :1]); Q = prof * (w / 2 - 1) * (.78 + .22 * (nz(h, 1, 4, 1)[:, :1])); d = x - c + .5; mask = (d > -L) & (d < Q)
    notch = ((y + (d * 1.6).astype(int)) % 23 < 2) & (d > 2) & (v > .3); mask &= ~notch; t = .30 - .10 * np.sign(d) + (nz(h, w, 34, 2.6) - .5) * .7 + .55 * np.clip((v - .72) / .28, 0, 1); t = np.where(np.abs(d + 1) < .9, .85, t); t = np.where((np.abs(nz(h, w, 16, 6) - .5) < .035), .82, t); return ink(mask, t)
# ---- the kit sheet: rows 336..511 are free
s = Image.open('out/magic_kit_draft.png').convert('RGBA'); a = np.array(s); used = np.where(a[..., 3].any(1))[0].max(); print('sheet used to row', used); assert used < 336
def put(x, y, im): h, w = im.shape[:2]; a[y:y + h, x:x + w] = im
for k in range(4): put(k * 32, 344, lash())
for k in range(3): put(128 + 24 * k, 344, feather(k=k))
for k in range(3): put(208 + 48 * k, 344, clump())
for k in range(6): put(208 + 16 * k, 400, drop(32, 14, k))
Image.fromarray(a).save('tex/magic_kit_draft.png', optimize=True)
# ---- the see-through sheet: four strips, 64 wide, each runs on along v. Its height says: low = deep water, high = light and foam
N, W = 256, 64
def wrap(k, kx, h=N, w=W):
    a_ = g.random((k, kx)); y, x = np.mgrid[0:h, 0:w].astype(float); fy, fx = y * k / h, x * kx / w; i, j = fy.astype(int), fx.astype(int); u, v = fx - j, fy - i; u = u * u * (3 - 2 * u); v = v * v * (3 - 2 * v); return (a_[i % k, j % kx] * (1 - u) + a_[i % k, (j + 1) % kx] * u) * (1 - v) + (a_[(i + 1) % k, j % kx] * (1 - u) + a_[(i + 1) % k, (j + 1) % kx] * u) * v
def cells(n, sx, sy, warp=9):
    p = g.random((n, 2)) * (W, N); y, x = np.mgrid[0:N, 0:W].astype(float); X = x + (wrap(20, 6) - .5) * warp; Y = y + (wrap(20, 6) - .5) * warp * 2; d = np.stack([np.hypot(((X - q + W / 2) % W - W / 2) * sx, ((Y - r + N / 2) % N - N / 2) * sy) for q, r in p]); d.sort(0); return d[1] - d[0]
y, x = np.mgrid[0:N, 0:W].astype(float); side = np.minimum(x, W - 1 - x)
def bend(f, k, kx, amp):
    dx = ((wrap(k, 3) - .5) * amp).round().astype(int); dy = ((wrap(5, 4) - .5) * amp * 2).round().astype(int); yy, xx = np.mgrid[0:N, 0:W]; return f[(yy + dy) % N, (xx + dx) % W]
n1 = bend(wrap(4, 11) * .62 + wrap(8, 6) * .38, 7, 3, 26); n2 = bend(wrap(5, 15), 9, 3, 30)
flow = .40 + (wrap(8, 4) - .5) * .30; flow = np.where(n1 > .60, .70, flow); flow = np.where(n1 > .70, 1, flow); flow = np.where(np.abs(n2 - .52) < .022, .95, flow); flow = np.where(n1 < .34, .16, flow)      # long bands that run with the stream, bright threads between them, gaps to the dark
st = wrap(6, 26) * .6 + wrap(10, 13) * .4; brush = np.where(st > .62, .98, np.where(st > .50, .74, np.where(st > .36, .52, .26))) - .75 * np.clip(1 - side / (3 + 13 * wrap(28, 1)), 0, 1)
fr = 1.20 - 1.25 * (x / W) + (wrap(30, 5) - .5) * .5 + (wrap(60, 14) - .5) * .34; foam = np.clip(fr, 0, 1); foam = np.where((np.abs(bend(wrap(40, 10), 9, 3, 14) - .5) < .03) & (x > 14), np.minimum(1, foam + .22), foam - .10 * (x > 14))
n3 = bend(wrap(26, 7) * .6 + wrap(44, 12) * .4, 9, 3, 18); lace = np.where(np.abs(n3 - .5) < .022, 1, np.where(np.abs(n3 - .5) < .05, .72, np.where(n3 > .66, .92, np.where(n3 > .5, .42, .2))))
im = np.concatenate([flow, brush, foam, lace], 1); q = np.dstack([np.full((N, 256, 3), 255, np.uint8), (np.clip(im, 0, 1) * 255).astype(np.uint8)]); Image.fromarray(q).save('tex/magic_own_draft.png', optimize=True)
z = Image.new('RGB', (512, 180 + 256), (120, 160, 220)); z.paste(Image.fromarray(a).crop((0, 336, 512, 512)), (0, 0), Image.fromarray(a).crop((0, 336, 512, 512))); z.paste(Image.fromarray((np.clip(im, 0, 1) * 255).astype(np.uint8)), (0, 180)); z.resize((1536, 1308), 0).save('ref/cards.png')

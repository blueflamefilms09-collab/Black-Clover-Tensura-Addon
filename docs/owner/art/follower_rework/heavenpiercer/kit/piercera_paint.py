"""Paints the sheet of the solid things in Heavenpiercer's first ten attacks (magic_kit_piercera.png, 256 x 256, pixel art) and the light brushes (magic_sign_piercera.png, white height maps).
  python3 piercera_paint.py <folder of the pictures>"""
import math, os, sys
import numpy as np
from PIL import Image
AT = {"feath": (0, 0, 40, 128), "wfeath": (40, 0, 32, 96), "lfeath": (72, 0, 32, 96), "sfeath": (104, 0, 32, 96), "quill": (136, 0, 24, 64), "down": (136, 64, 24, 32), "covb": (160, 0, 48, 48), "covw": (208, 0, 48, 48), "covl": (160, 48, 48, 48), "covs": (208, 48, 48, 48),
      "covq": (40, 96, 48, 48), "scute": (88, 96, 32, 64), "slate": (120, 96, 48, 48), "horn": (168, 96, 16, 48), "leather": (184, 96, 48, 48), "strap": (232, 96, 16, 64), "brass": (0, 128, 32, 32), "iron": (0, 160, 32, 32), "gold": (32, 144, 32, 32), "ivory": (64, 144, 16, 64),
      "shadow": (120, 144, 48, 48), "hood": (168, 144, 32, 32), "sod": (200, 144, 32, 32), "beak": (232, 160, 24, 32), "dirt": (32, 176, 32, 32), "eye": (88, 160, 16, 16), "red": (88, 176, 24, 24), "light": (200, 176, 24, 24), "gfeath": (0, 192, 24, 64), "leaf": (232, 192, 24, 32), "wfletch": (24, 208, 24, 48)}
# the brushes of the second picture: plumage for the eagle of wind, a long band of wind, a lens-shaped gleam
BR = {"plume": (0, 0, 128, 128), "wind": (128, 0, 64, 256), "gleam": (192, 0, 64, 256), "breeze": (0, 128, 128, 128)}
def blobs(w, h, size, seed):
    """soft noise 0..1 that repeats"""
    g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
    while s >= 2:
        a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
        o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
    o -= o.min(); return o / o.max()
if __name__ == "__main__":
    P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def put(n, idx, ramp, mask=None):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]; P[y:y + h, x:x + w, 3] = 255 if mask is None else np.where(mask, 255, 0)
    def grid(n): x, y, w, h = AT[n]; yy, xx = np.mgrid[0:h, 0:w]; return yy, xx, w, h
    def feather(n, light, dark, bars, seed, shaft, tip=None, tipat=.16, edge=True):
        """a flight feather, its foot below: slanting barbs, bars that bend up to the shaft, a pale shaft with a dark side. light / dark = ramps of three"""
        yy, xx, w, h = grid(n); m = (w - 1) / 2; s = np.abs(xx - m); v = 1 - yy / (h - 1); g = blobs(w, h, 8, seed); barb = ((yy + (s * .8).astype(int)) % 4); tone = 1 + (g - .5) * 1.6 + (barb == 0) * -.9 + (barb == 2) * .5 + (xx < m) * .4
        bar = (np.sin((yy - s * .55 + 1.6 * (g - .5)) / h * math.tau * bars) > .15) & (v < 1 - tipat * .8) & (v > .05) if bars else np.zeros((h, w), bool); r = [*dark, *light, *(tip or light), *shaft]
        idx = np.where(bar, np.clip(np.round(tone), 0, 2), 3 + np.clip(np.round(tone), 0, 2)); idx = np.where((v > 1 - tipat - .05 * (g - .5)) & (tip is not None), 6 + np.clip(np.round(tone), 0, 2), idx)
        if edge: idx = np.where((s > m - 1), np.where(bar, 0, 3), idx)
        idx = np.where((s < 1.2) & (v < .97), 10, idx); idx = np.where((xx == int(m) + 2) & (v < .95), 9, idx); put(n, idx, r)
        g = np.random.RandomState(seed)                  # splits in the vane, dark
        x, y, *_ = AT[n]
        for k in range(5):
            a, side = g.randint(int(h * .1), int(h * .8)), g.choice((-1, 1))
            for i in range(int(m * .55)): q = int(m + side * (m - i)); p = a + int(i * .8); P[y + p, x + min(w - 1, max(0, q)), :3] = H(dark[0])
    BR3, CR3, AU3 = (0x4A2812, 0x6E3F1A, 0x8E5826), (0xC79A52, 0xE6C27A, 0xF8E2AC), (0xD08C22, 0xF2B83C, 0xFFDE78); SH = (0xA8772E, 0xFFF4D0)
    feather("feath", CR3, BR3, 6, 3, SH, AU3, .14); feather("gfeath", AU3, BR3, 4, 9, SH, (0xF6E6B8, 0xFFF8DC, 0xFFFFFF), .22)
    feather("wfeath", (0xC8D2E4, 0xEAF0FA, 0xFFFFFF), (0xAEBAD2, 0xD0D9EA, 0xE8EEF8), 0, 4, (0xB8A070, 0xFFF0C4), (0xE8B850, 0xF8D684, 0xFFEFC0), .13)
    feather("lfeath", (0xF0C050, 0xFFE08A, 0xFFF4C8), (0xB8701C, 0xD8922C, 0xF0B044), 4, 5, (0xC08020, 0xFFFFF0), (0xFFF0C0, 0xFFFBE8, 0xFFFFFF), .18)
    feather("sfeath", (0x2E7CCB, 0x4CA3E8, 0x86CBFA), (0x173F86, 0x205AA8, 0x2C70C0), 3, 6, (0xB07A24, 0xFFE9A8), (0xDCEBFA, 0xF4FAFF, 0xFFFFFF), .20)
    feather("quill", (0xD9B274, 0xF0D7A0, 0xFFF1CE), (0x6A3216, 0x944C20, 0xB4672E), 4, 7, (0x9C6A2C, 0xFFF6DC), (0xF6ECD0, 0xFFFAEA, 0xFFFFFF), .18)
    feather("wfletch", (0xE4E9F2, 0xF6F8FC, 0xFFFFFF), (0xB8C2D4, 0xCAD2E0, 0xDCE2EC), 3, 8, (0x40444E, 0x70788A), None, .1)
    def scales(n, ramp, size, seed, shaftc=1.2):
        """small feathers in rows, each over the next one: a light rim, a dark middle, a shadow under it"""
        yy, xx, w, h = grid(n); g = np.random.RandomState(seed); idx = np.zeros((h, w)); rows = h // size + 2
        for r in range(rows, -2, -1):
            for c in range(-1, w // size + 2):
                cx = c * size + (r % 2) * size / 2; cy = r * size * .85; t = (g.rand() - .5) * 1.2
                for ox in (0, w, -w):
                    dx, dy = (xx - cx - ox) / (size * .62), (yy - cy) / (size * 1.15); q = dx * dx + np.where(dy > 0, dy * dy, 0) < 1; q &= (dy > -1.1) & (np.abs(dx) < 1)
                    d = np.sqrt(np.clip(dx * dx + np.maximum(dy, 0) ** 2, 0, 1)); idx[q] = np.where(d[q] > .80, 4.6 + t * .4, np.where(np.abs(dx[q]) < .13, 1.2, 2.4 + t + dy[q] * shaftc - np.where(dy[q] < -.2, 1.5, 0)))
        put(n, idx + (blobs(w, h, 8, seed + 1) - .5) * .8, ramp)
    scales("covb", (0x3C200E, 0x5C3414, 0x80501E, 0xAA742C, 0xD6A244, 0xF6D482), 12, 11); scales("covw", (0x8E9CBC, 0xB4C0DA, 0xD2DBEC, 0xE6ECF7, 0xF6F9FE, 0xFFFFFF), 12, 12); scales("covl", (0xB06A1A, 0xD8942C, 0xF2BC48, 0xFFD878, 0xFFECB0, 0xFFFBE6), 8, 13)
    scales("covs", (0x123470, 0x1C509E, 0x2A74C4, 0x4498E2, 0x7CC4F6, 0xD4EEFF), 12, 14); scales("covq", (0x4E2410, 0x7C3E18, 0xA66228, 0xCC9250, 0xEBC68C, 0xFFF0CC), 8, 15)
    yy, xx, w, h = grid("scute"); e = (yy + (np.abs(xx - 15.5) ** 2 / 60)) % 8; put("scute", np.where(e < 1, 0, np.where(e < 2.2, 5, 3.8 - e * .28)) + (blobs(w, h, 8, 16) - .5) * 1.4 - (np.abs(xx - 15.5) > 13) * 1.4, (0x5C3608, 0x94600F, 0xC4871C, 0xE8AE34, 0xFFD25C, 0xFFEFA4))
    scales("slate", (0x171D2A, 0x28324A, 0x3C4A66, 0x566683, 0x7C8DA8, 0xB2C0D4), 8, 17)
    yy, xx, w, h = grid("horn"); put("horn", 1.4 + (xx == 5) * 2.6 + (xx == 6) * 1.6 + (xx == 11) * .8 - (xx > 12) * 1 + (blobs(w, h, 8, 18) - .5) * 1.2 + (yy < 8) * .8, (0x08090E, 0x14161F, 0x262A38, 0x4A5168, 0x9AA6C0))
    RED = (0x3E0A0E, 0x64121A, 0x8E1C26, 0xB42C32, 0xD24A44, 0xEE7C62)
    yy, xx, w, h = grid("leather"); n = 2.5 + (blobs(w, h, 16, 19) - .5) * 1.8 + (blobs(w, h, 4, 20) - .5) * 1.3; put("leather", n, RED); x, y, *_ = AT["leather"]
    for i in range(0, 48, 6): P[y + 3, x + i:x + i + 3, :3] = H(0xF2D692); P[y + 44, x + i:x + i + 3, :3] = H(0xF2D692); P[y + 4, x + i:x + i + 3, :3] = H(0x4A0E12); P[y + 45, x + i:x + i + 3, :3] = H(0x4A0E12)
    for k in range(4):                                   # a tooled feather in gold in each quarter of the band
        cx = 6 + 12 * k
        for i in range(18): b = int(3.2 * math.sin(math.pi * (i + 2) / 21)); P[y + 14 + i, x + cx - b:x + cx + b + 1, :3] = H(0xC98C2C if i % 3 else 0x6A1218); P[y + 14 + i, x + cx, :3] = H(0xFFE59A)
    yy, xx, w, h = grid("strap"); n = 3 + (blobs(w, h, 8, 21) - .5) * 1.8; n = np.where((xx < 1) | (xx > 14), .6, n); n = np.where((xx == 1) | (xx == 14), 4.6, n); put("strap", n, RED); x, y, *_ = AT["strap"]
    for i in range(0, 64, 4): P[y + i:y + i + 2, x + 3, :3] = P[y + i:y + i + 2, x + 12, :3] = H(0xFFE59A)
    def metal(n, ramp, seed, streak=1.): yy, xx, w, h = grid(n); t = 2.6 + (blobs(w, h, 16, seed) - .5) * 2.4 + np.random.RandomState(seed).rand(h, 1) * .9 * streak; t[0] = t[1] = len(ramp) - 1; t[:, 0] = len(ramp) - 2; t[h - 1] = 0; t[h - 2] = 1; put(n, t, ramp)
    metal("brass", (0x5E3A0E, 0x8E5E18, 0xBC8626, 0xE0B040, 0xF8D66C, 0xFFF4BC), 22); metal("iron", (0x14161C, 0x232730, 0x343A46, 0x4C5462, 0x6E7888, 0xA6B2C2), 23); metal("gold", (0x8A5512, 0xBE7F1C, 0xE6AA2E, 0xFFCC4E, 0xFFE68C, 0xFFFBDC), 24)
    yy, xx, w, h = grid("ivory"); n = 3.4 + (blobs(w, h, 8, 25) - .5) * 1.2 - (xx > 11) * 1.4 + (xx < 4) * .8; put("ivory", n, (0x9C6C24, 0xCC9A44, 0xF0CC7C, 0xFFE9B0, 0xFFF8DC, 0xFFFFFF)); x, y, *_ = AT["ivory"]
    for i in range(0, 64, 16): P[y + i:y + i + 2, x:x + 16, :3] = H(0xE0A030); P[y + i + 2, x:x + 16, :3] = H(0x8A5512)
    yy, xx, w, h = grid("shadow"); put("shadow", 1.4 + (blobs(w, h, 16, 26) - .5) * 3 + (blobs(w, h, 4, 27) - .5) * 1.0, (0x05060E, 0x0A0C1A, 0x101428, 0x1A2040, 0x2A3460))
    yy, xx, w, h = grid("hood"); n = 2.4 + (blobs(w, h, 8, 28) - .5) * 1.4; n = np.where((yy % 16 < 2), 5, np.where(((xx + yy) % 8 == 0) | ((xx - yy) % 8 == 0), 4.2, n)); put("hood", n, (0x3A0A12, 0x641420, 0x8E1E2A, 0xB2323A, 0xE8B048, 0xFFE28A))
    n = 2.2 + (blobs(32, 32, 8, 29) - .5) * 2.2; g = np.random.RandomState(30)
    for _ in range(110): a, b = g.randint(32), g.randint(32); n[a, b] += 1.8; n[(a + 1) % 32, b] += .9; n[(a + 2) % 32, b] -= 1
    put("sod", n, (0x24440F, 0x356018, 0x4B8022, 0x66A02E, 0x8AC244, 0xB4E068)); put("dirt", 2.2 + (blobs(32, 32, 8, 31) - .5) * 3.6, (0x2C1B10, 0x432B19, 0x5C3E24, 0x785333, 0x946B45, 0xB08A60))
    yy, xx, w, h = grid("beak"); yy = 31 - yy; put("beak", 4.8 - yy / 13 + (blobs(w, h, 8, 32) - .5) + (xx < 5) * .8 - (yy > 26) * 1.8, (0x2A2622, 0x6A4410, 0xB87A14, 0xE8AA24, 0xFFCF4A, 0xFFEFA0))
    yy, xx, w, h = grid("eye"); d = np.hypot(xx - 7.5, yy - 7.5); put("eye", np.where(d < 3, 0, np.where(d < 6.2, 2 + (yy < 8), 0)), (0x120A08, 0x8A4A0A, 0xF2A41C, 0xFFDC5A)); x, y, *_ = AT["eye"]; P[y + 4:y + 6, x + 5:x + 7, :3] = 255
    put("red", 2.8 + (blobs(24, 24, 8, 33) - .5) * 2.6, RED); put("light", 2.5 + (blobs(24, 24, 8, 34) - .5) * 2, (0xFFD98A, 0xFFE8B0, 0xFFF6DA, 0xFFFFFF))
    yy, xx, w, h = grid("down"); g = np.random.RandomState(35); n = 3 + (blobs(w, h, 4, 36) - .5) * 2.4; put("down", n - yy / 32 * 1.2 + .6, (0xC2CCE0, 0xDCE4F2, 0xEFF4FB, 0xFFFFFF, 0xFFFFFF))
    yy, xx, w, h = grid("leaf"); v = 1 - yy / 31; hw = 10 * np.sin(np.clip(v * .94 + .05, 0, 1) * math.pi) ** .8; s = np.abs(xx - 11.5); put("leaf", np.where(s < 1, 4.4, 2.6 + (xx < 11.5) - ((yy + s.astype(int)) % 5 == 0) * 1.4), (0x3A5A12, 0x567E1C, 0x7AA62A, 0xA2C840, 0xD6E87A), s < hw)
    Image.fromarray(P).save(os.path.join(sys.argv[1], "magic_kit_piercera.png"))
    # ---------------------------------------------------------------- the brushes: how high the light stands, white
    A = np.zeros((256, 256)); smooth = lambda x: np.clip(x, 0, 1) ** 2 * (3 - 2 * np.clip(x, 0, 1))
    yy, xx = np.mgrid[0:128, 0:128]; idx = np.full((128, 128), .28)             # plumage: long soft feathers in rows, bright at their hem
    for r in range(9, -3, -1):
        for c in range(-1, 6):
            cx, cy = c * 25.6 + (r % 2) * 12.8, r * 16.
            for ox in (0, 128, -128):
                dx, dy = (xx - cx - ox) / 15., (yy - cy) / 24.; q = (dx * dx + np.maximum(dy, 0) ** 2 < 1) & (dy > -1.) ; d = np.sqrt(np.clip(dx * dx + np.maximum(dy, 0) ** 2, 0, 1)); val = .30 + .16 * np.clip(dy, 0, 1) + .55 * smooth((d - .66) / .2) * (1 - smooth((d - .9) / .1)) * (dy > -.1) + .30 * np.exp(-(dx / .07) ** 2) * (d < .8); idx[q] = val[q]
    A[:128, :128] = idx * (.86 + .28 * blobs(128, 128, 16, 40))
    yy, xx = np.mgrid[0:256, 0:64]; u = np.abs(xx - 31.5) / 32; n = np.zeros((256, 64)); g = np.random.RandomState(41)          # wind: fine long threads that wander, thick and thin, soft at both sides
    for i in range(11): c0, a, p, wd, st = 7 + 5 * i + g.uniform(-1.5, 1.5), g.uniform(1, 4), g.rand() * 6.28, g.uniform(.6, 1.7), g.uniform(.4, 1); f = g.choice((1, 2)); n = np.maximum(n, st * np.exp(-((xx - c0 - a * np.sin(yy / 256 * math.tau * f + p)) / wd) ** 2) * (.62 + .38 * np.sin(yy / 256 * math.tau * g.choice((1, 2, 3)) + p)))
    A[:, 128:192] = np.clip((n * .85 + .22 * blobs(64, 256, 32, 42)) * smooth((1 - u) * 2.2), 0, 1)
    v = 1 - yy / 255; A[:, 192:256] = np.clip(1.05 - u / np.maximum(.02, .92 * np.sin(np.clip(v, .001, .999) * math.pi) ** .55), 0, 1) ** 1.2          # a slit of light, pointed above and below
    yy, xx = np.mgrid[0:128, 0:128]; b = blobs(128, 128, 32, 43); A[128:, :128] = np.clip(.5 + .5 * np.sin((yy / 128 * 5 + b * 1.5 + np.sin(xx / 128 * math.tau) * .35) * math.tau), 0, 1) ** 2 * .75 + .25 * b
    out = np.full((256, 256, 4), 255, np.uint8); out[..., 3] = np.clip(A * 255, 0, 255).astype(np.uint8); Image.fromarray(out).save(os.path.join(sys.argv[1], "magic_sign_piercera.png"))

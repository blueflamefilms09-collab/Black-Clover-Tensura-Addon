"""Paints the two pictures of the first nine newer attacks of the Sovereign of Hollow Stars: the sheet of the solid things (magic_kit_hollowa.png, 256 x 256, pixel art) and the light brushes (magic_sign_hollowa.png, white on clear).
  python3 hollowa_paint.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image
AT = {"crust": (0, 0, 64, 64), "rock": (64, 0, 64, 64), "plasma": (128, 0, 64, 64), "night": (192, 0, 64, 64), "ice": (0, 64, 48, 48), "bands": (48, 64, 64, 48), "silver": (112, 64, 48, 48), "steel": (160, 64, 32, 48), "wound": (192, 64, 64, 48),
      "disc": (0, 112, 128, 32), "hem": (128, 112, 128, 16), "glow": (128, 128, 32, 16), "void": (160, 128, 16, 16), "scale": (176, 128, 80, 16), "grass": (0, 144, 32, 32), "dirt": (32, 144, 32, 32), "stone": (64, 144, 32, 32), "tuft": (96, 144, 32, 32),
      "sand": (128, 144, 48, 48), "plate": (176, 144, 48, 48), "luna": (0, 176, 128, 80), "gold": (224, 144, 32, 32), "layer": (128, 192, 64, 64), "lining": (192, 192, 64, 64)}
NIGHT = (0x05040C, 0x0C0819, 0x150E2C, 0x221744, 0x352464, 0x52388E, 0x7C58C8); ASH = (0x14111C, 0x221D2C, 0x332D3E, 0x484156, 0x60586F, 0x7E768D, 0xA59EB4); SILVER = (0x282C42, 0x454B64, 0x69718C, 0x929AB2, 0xBAC2D4, 0xDEE4EF, 0xFAFCFF)
VIOLET = (0x35107A, 0x561CB0, 0x7C30E6, 0xA05CFF, 0xC290FF, 0xE2C8FF, 0xFBF2FF); ICE = (0x222E58, 0x3A5086, 0x5E7EB2, 0x88ACD2, 0xB4D4EC, 0xE4F6FF); SAND = (0x22131E, 0x3A2234, 0x573752, 0x785674, 0x9C7E98, 0xC2A8BC); DIRT = (0x3A2416, 0x543722, 0x704C34, 0x8C6446, 0xA87E5C); GRASS = (0x27441A, 0x3C6626, 0x548434, 0x70A446, 0x92C462)
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def put(n, idx, ramp, on=None):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); v = r[np.clip(np.round(np.broadcast_to(idx, (h, w))).astype(int), 0, len(ramp) - 1)]; a = P[y:y + h, x:x + w]; on = np.ones((h, w), bool) if on is None else np.broadcast_to(on, (h, w)); a[on, :3] = v[on]; a[on, 3] = 255
    def blobs(w, h, size, seed, sx=1.):
        """soft noise that repeats at the edges"""
        g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, int(w / s / sx))); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
            o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
        o -= o.min(); return o / o.max()
    def grid(n): x, y, w, h = AT[n]; yy, xx = np.mgrid[0:h, 0:w]; return w, h, xx, yy
    def veins(w, h, cells, seed):
        """how near a pixel is to the border between two cells: cracks"""
        g = np.random.RandomState(seed); p = g.rand(cells, 2) * (w, h); yy, xx = np.mgrid[0:h, 0:w]; xx = xx + 3 * (blobs(w, h, 8, seed + 5) - .5); yy = yy + 3 * (blobs(w, h, 8, seed + 6) - .5)
        d = np.sort(np.stack([np.hypot((xx - a + w / 2) % w - w / 2, (yy - b + h / 2) % h - h / 2) for a, b in p]), 0); return d[1] - d[0]
    def pits(n, ramp, seed, many, big, base):
        w, h, xx, yy = grid(n); g = np.random.RandomState(seed); v = base + (blobs(w, h, 16, seed) - .5) * 2.4 + (g.rand(h, w) - .5) * .7
        for _ in range(many):
            r = g.uniform(1.6, big); a, b = g.rand(2) * (w, h); dx, dy = (xx - a + w / 2) % w - w / 2, (yy - b + h / 2) % h - h / 2; d = np.hypot(dx, dy); v = np.where(d < r, v - 1.2 + .7 * (dx + dy) / r, np.where(d < r + 1.1, v + 1.0 - .7 * (dx + dy) / r, v))
        put(n, v, ramp)
    w, h, xx, yy = grid("crust"); c = veins(w, h, 13, 3); v = 2.6 + (blobs(w, h, 12, 1) - .5) * 2.6 + (np.random.RandomState(2).rand(h, w) - .5) * .8; put("crust", np.where(c < 2.6, v - 1.3, v), ASH); put("crust", 3.6 - c * 1.2, VIOLET, (c < 1.1) & (blobs(w, h, 16, 9) > .42))
    pits("rock", ASH, 11, 16, 5, 4.7); pits("sand", SAND, 21, 9, 5, 3.6); pits("luna", ASH, 41, 30, 9, 4.6)
    w, h, xx, yy = grid("plasma"); q = blobs(w, h, 16, 14); r = np.abs(np.sin(q * 11)); put("plasma", 6.4 - 4.2 * r ** 1.6 - 1.0 * blobs(w, h, 12, 15), VIOLET)
    # night cloth: deep folds with a few stars sewn in
    for n, k, s in (("night", 0., 31), ("lining", 1.6, 33)):
        w, h, xx, yy = grid(n); g = np.random.RandomState(s); v = 1.5 + k + (blobs(w, h, 16, s) - .5) * 2.4 + .7 * np.sin(xx * math.tau / 16 + 3 * blobs(w, h, 32, s + 1)); put(n, v, NIGHT)
        x, y, _, _ = AT[n]
        for i in range(26):
            a, b = g.randint(2, w - 2), g.randint(2, h - 2); P[y + b, x + a, :3] = H((0xE2C8FF, 0xFFFFFF, 0xA05CFF)[i % 3])
            if i % 5 == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)): P[y + b + dy, x + a + dx, :3] = H(0x8E6AD8)
    w, h, xx, yy = grid("ice"); c = veins(w, h, 9, 8); put("ice", 3.0 + (blobs(w, h, 12, 18) - .5) * 2.4 + (c < 1) * 1.8 - (c > 5) * .6, ICE)
    w, h, xx, yy = grid("bands"); g = np.random.RandomState(6); row = yy + 2.5 * np.sin(xx * math.tau / 32) * blobs(w, h, 16, 6); put("bands", 2.4 + 1.5 * np.sin(row * .55) + 1.0 * np.sin(row * 1.31 + 1) + (blobs(w, h, 8, 7) - .5) * 1.0, (0x1C1432, 0x33245A, 0x54408A, 0x7E68B4, 0xAC9AD4, 0xDCD0F2))
    for n, ramp, s, mid in (("silver", SILVER, 3, 4.7), ("steel", SILVER, 15, 1.4), ("gold", (0x4E3216, 0x7E5622, 0xAE7E34, 0xD8AC50, 0xF4D684, 0xFFF4C8), 27, 2.8)):
        w, h, xx, yy = grid(n); g = np.random.RandomState(s); put(n, mid + (blobs(w, h, 12, s) - .5) * 1.8 + (g.rand(h)[:, None] - .5) * .7 + (blobs(w, h, 4, s + 1) > .86) * 1.0 - (blobs(w, h, 6, s + 2) > .88) * 1.0, ramp)
    w, h, xx, yy = grid("wound"); q = blobs(w, h, 12, 51); put("wound", 1.2 + 5.6 * np.abs(np.sin(q * 8)) ** 2.2 + 1.4 * blobs(w, h, 6, 52), VIOLET)
    # the disc: long threads of light, white inside (top), violet, then nearly black outside
    w, h, xx, yy = grid("disc"); g = np.random.RandomState(61); v = 6.6 - yy / h * 5.6 + (blobs(w, h, 24, 62, 1.) - .5) * 1.8 + (g.rand(h)[:, None] - .5) * 2.0 + np.repeat(g.rand(h, w // 16), 16, 1) * 1.0 - .5; put("disc", v, (0x170730, *VIOLET))
    # a hem: silver thread between two rails, little stars
    w, h, xx, yy = grid("hem"); v = 1.4 + (blobs(w, h, 8, 71) - .5) * 1.0; put("hem", v, NIGHT); put("hem", 4 + (xx % 4 == 0), SILVER, (yy == 1) | (yy == 14)); put("hem", 3, VIOLET, (yy == 2) | (yy == 13)); a = np.abs((xx % 16) - 8); b = np.abs(yy - 7.5); put("hem", 6 - a - b * .5, SILVER, (a * b < 1.6) & (a + b < 4.6))
    w, h, xx, yy = grid("glow"); put("glow", 6.4 - np.abs(yy - 7.5) * .45, VIOLET); put("void", 0, (0x05030A,))
    w, h, xx, yy = grid("scale"); put("scale", 3.4 + (blobs(w, h, 8, 72) - .5) * 1.2, SILVER); put("scale", 0, SILVER, (yy > 2) & (yy < np.where(xx % 20 == 0, 13, np.where(xx % 4 == 0, 8, 0)))); put("scale", 6, SILVER, (yy == 0) | (yy == 15))
    w, h, xx, yy = grid("grass"); g = np.random.RandomState(81); put("grass", g.rand(h, w) * 3 + blobs(w, h, 8, 82) * 1.6 - .2, GRASS); w, h, xx, yy = grid("dirt"); put("dirt", g.rand(h, w) * 2 + blobs(w, h, 8, 83) * 2.4, DIRT); put("dirt", 3 + g.rand(h, w) * 1.5, GRASS[:4], yy < 3 + g.randint(0, 4, w)[None, :])
    w, h, xx, yy = grid("stone"); put("stone", 1.8 + blobs(w, h, 8, 84) * 2.6 + g.rand(h, w) * .8, (0x3E3E44, 0x55555C, 0x6C6C74, 0x84848C, 0x9C9CA4, 0xB6B6BC))
    w, h, xx, yy = grid("tuft"); on = np.zeros((h, w), bool); v = np.zeros((h, w))
    for i in range(13):
        x0 = 4 + i * 2 + g.randint(0, 2); top = g.randint(2, 18); lean = (i - 6) * .55 + g.uniform(-2, 2)
        for y in range(top, h): f = 1 - (y - top) / (h - top); x = int(round(x0 + lean * f * f)); q = 2 if f < .55 else 1; x = min(w - q, max(0, x)); on[y, x:x + q] = True; v[y, x:x + q] = 1 + 3.2 * f + (i % 3) * .4
    put("tuft", v, GRASS, on)
    # a plate of the star's crust: dark, with a light rim and a map of small stars
    w, h, xx, yy = grid("plate"); e = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy)); put("plate", 1.8 + (blobs(w, h, 12, 91) - .5) * 1.8, NIGHT); c = veins(w, h, 8, 92); put("plate", 5 - c * 1.4, VIOLET, c < 1.4)
    # inside a broken world: crust, dark mantle, a heart that still glows; rings from the middle
    w, h, xx, yy = grid("layer"); d = np.hypot(xx - 31.5, yy - 31.5) / 32 + (blobs(w, h, 12, 95) - .5) * .10; put("layer", 3.2 + (blobs(w, h, 8, 96) - .5) * 2, ASH); put("layer", 1.6 + (blobs(w, h, 8, 97) - .5) * 2 + (np.abs(d - .76) < .03) * 2, SAND, d < .80); put("layer", 6.6 - d * 9, VIOLET, d < .50); put("layer", 0, NIGHT, (d > .50) & (d < .545))
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_hollowa.png"))
    # ------------------------------------------------ the light brushes, 4 fields of 128: threads of the disc (they run along u and repeat there), a flare that rises and bends, the lens glass, the rays of a corona
    N = 128; S = np.zeros((256, 256)); yy, xx = np.mgrid[0:N, 0:N]
    q = np.repeat(np.random.RandomState(1).rand(N)[:, None], N, 1) * .5 + blobs(N, N, 32, 101) * .35 + blobs(N, N, 8, 103)[:, :] * .15; f = yy / (N - 1); edge = np.clip(f * 9, 0, 1) * np.clip((1 - f) * 2.2, 0, 1); S[0:N, 0:N] = np.clip(q * edge * 1.45, 0, 1)
    f = 1 - yy / (N - 1); mid = 64 + 13 * np.sin(f * 4.4) * f; d = np.abs(xx - mid) / (4 + 44 * np.sin(np.pi * np.clip(f * .82 + .14, 0, 1)) * (1 - .55 * f)); a = np.clip(1 - d, 0, 1) ** 1.15 * (.62 + .55 * blobs(N, N, 16, 105)) * np.clip((1 - f) * 5, 0, 1) * np.clip(f * 14, 0, 1); S[0:N, N:] = np.clip(a * 1.25, 0, 1)
    r = np.hypot(xx - 63.5, yy - 63.5) / 63.5; g = np.arctan2(yy - 63.5, xx - 63.5); a = np.where(r < .97, .10 + .50 * r ** 5, 0) + .5 * np.clip(1 - np.abs(r - .93) / .035, 0, 1) + .34 * np.clip(1 - np.abs(r - .62) / .02, 0, 1) + .5 * np.clip(1 - np.abs(np.sin(g * 4)) * r * 22, 0, 1) * (r < .62) * (r > .12) + .30 * np.clip(1 - np.abs(np.hypot(xx - 44, yy - 40) - 26) / 3, 0, 1) * (xx + yy < 92); S[N:, 0:N] = np.clip(a, 0, 1) * (r < .985)
    k = np.zeros(720); R = np.random.RandomState(5)
    for i in range(34): c = R.randint(720); w_ = R.uniform(4, 16); l = R.uniform(.5, 1); k = np.maximum(k, l * np.exp(-(((np.arange(720) - c + 360) % 720 - 360) / w_) ** 2))
    k = .34 + .66 * k; ang = ((g + np.pi) / math.tau * 720).astype(int) % 720; reach = .50 + .48 * k[ang]; a = np.clip((reach - r) / (reach - .44), 0, 1) ** 1.3 * (r > .36) * (.55 + .45 * k[ang]); S[N:, N:] = np.clip(a * 1.2, 0, 1)
    A = np.zeros((256, 256, 4), np.uint8); A[..., :3] = 255; A[..., 3] = np.round(S * 255); Image.fromarray(A).save(os.path.join(OUT, "magic_sign_hollowa.png"))

"""Paints the two pictures of the Cinder Sage's four newer attacks: the sheet of the solid things (magic_kit_cinder.png, 256 x 256, pixel art; its alpha is a height map: 0 = cut out, the rest is the order in which a thing falls to ash)
and his slow fire (magic_sign_cinder.png, white on clear: strips that repeat downwards: fire that flows, folds of ash, embers that creep; then four frames of a licking flame, 48 x 64, and four single pictures).      python3 -B cinder_paint.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image
AT = {"coal": (0, 0, 64, 64), "lit": (64, 0, 64, 64), "timber": (128, 0, 64, 64), "iron": (192, 0, 64, 32), "rust": (192, 32, 32, 32), "chain": (224, 32, 16, 32), "grate": (240, 32, 16, 32),
      "clay": (0, 64, 64, 64), "leather": (64, 64, 64, 32), "board": (64, 96, 64, 32), "brass": (128, 64, 32, 32), "kettle": (160, 64, 64, 32), "log": (128, 96, 64, 32), "logend": (224, 64, 32, 32), "stone": (192, 96, 32, 32), "ember": (224, 96, 32, 32),
      "ashskin": (0, 128, 64, 64), "beard": (64, 128, 64, 128), "eye": (0, 192, 32, 32), "hole": (32, 192, 16, 16), "plain": (48, 192, 16, 16), "stud": (32, 208, 16, 16), "mouth": (48, 208, 16, 16), "rope": (0, 224, 16, 32), "ash": (16, 224, 32, 32), "print": (128, 128, 32, 48)}
COAL = (0x120C0E, 0x1E1618, 0x2E2426, 0x423536, 0x5E4E4C); HEAT = (0x5A1008, 0x9C220A, 0xD8480C, 0xF77A14, 0xFFB52E, 0xFFE678, 0xFFFBD0); IRON = (0x141518, 0x212429, 0x32363D, 0x484E57, 0x6B727C, 0xA2A9B0); GOLD = (0x4A260A, 0x7E4A14, 0xB57A24, 0xDDA83E, 0xF6D070, 0xFFF2C0)
WOOD = (0x1C100B, 0x2E1B11, 0x46291A, 0x623B24, 0x805234, 0xA3714A); CLAY = (0x3E1A10, 0x64301C, 0x8E4A2C, 0xB46A42, 0xD28E60, 0xEDB88C); HIDE = (0x2A0D0C, 0x4A1814, 0x70281E, 0x98402C, 0xBE6040, 0xDE8C60); ASH = (0x2E2928, 0x4C4442, 0x6E6462, 0x918684, 0xB4A9A5, 0xD6CDC7, 0xF2ECE6); STONE = (0x2C2A2E, 0x454248, 0x625E66, 0x837E86, 0xA8A3A8)
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); P[..., 3] = 255; H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int); G = np.random.RandomState(9)
    def put(n, idx, ramp): x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]
    def view(n): x, y, w, h = AT[n]; return P[y:y + h, x:x + w, :3]
    def high(n): x, y, w, h = AT[n]; return P[y:y + h, x:x + w, 3]
    def grid(n): _, _, w, h = AT[n]; return np.mgrid[0:h, 0:w]
    def noise(w, h, size, seed):
        g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
            o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .55; s //= 2
        o -= o.min(); return o / o.max()
    def blobs(n, size, seed): _, _, w, h = AT[n]; return noise(w, h, size, seed)
    def cells(w, h, n, seed):
        """how far a pixel is from the seam between two chips of coal, and which chip it is on; repeats at the edges"""
        g = np.random.RandomState(seed); c = g.rand(n, 2) * (h, w); yy, xx = np.mgrid[0:h, 0:w]; d = np.stack([np.hypot((yy - a + h / 2) % h - h / 2, (xx - b + w / 2) % w - w / 2) for a, b in c]); o = np.sort(d, 0); return o[1] - o[0], np.argmin(d, 0)
    P[..., 3] = 200 + 55 * (np.kron(G.rand(128, 128), np.ones((2, 2))))
    # coal: chips with their own shade, hot yellow seams between them; the lit one glows from the seams far into the chips
    e, k = cells(64, 64, 17, 3); y, x = grid("coal"); tone = np.random.RandomState(4).rand(17)[k]; put("coal", 1.0 + 2.4 * tone + (blobs("coal", 8, 5) - .5) * 1.4, COAL); w = view("coal"); w[e < 4.2] = H(HEAT[1]); w[e < 3.0] = H(HEAT[2]); w[e < 2.0] = H(HEAT[4]); w[e < 1.0] = H(HEAT[5])
    put("lit", 5.6 - .55 * np.minimum(e, 10) + 1.2 * (blobs("lit", 8, 6) - .5) - .8 * tone, HEAT)
    y, x = grid("ember"); e2, k2 = cells(32, 32, 8, 7); put("ember", 5.2 - .7 * np.minimum(e2, 7), HEAT)
    # charred beam, iron, rust, chain (cut out), the grate's bars
    y, x = grid("timber"); s = noise(64, 64, 32, 8); n = 2.6 + 1.1 * np.sin(x * 1.7 + 6 * s) * .8 + (noise(64, 64, 16, 9) - .5) * 1.8; n[x % 32 == 0] = .2; n[x % 32 == 1] = 4.2; put("timber", n, WOOD); w = view("timber"); m = noise(64, 64, 16, 10) > .72; w[m] = H(WOOD[0])
    y, x = grid("iron"); n = 2.4 + (blobs("iron", 8, 11) - .5) * 1.8; n[(y % 16) < 1] = 4.6; n[(y % 16) == 15] = .4; put("iron", n, IRON); y, x = grid("rust"); put("rust", 1.8 + (blobs("rust", 8, 12) - .5) * 2.6, (0x2A130C, 0x4A2114, 0x70341C, 0x964C28, 0xB66C3C)); y, x = grid("stud"); put("stud", 2.4 + 2.2 * (np.hypot(x - 7.5, y - 7.5) < 4) - 1.6 * (np.hypot(x - 7.5, y - 7.5) > 6.6), IRON)
    y, x = grid("chain"); yy = y % 16; d = np.abs(np.hypot((x - 7.5) / 5.2, (yy - 5.5) / 6.0) - 1); a = d < .30; b = (np.abs(x - 7.5) < 1.9) & (yy > 9); put("chain", 3.0 + 1.4 * (x < 7) - 1.0 * (x > 10), IRON); high("chain")[:] = np.where(a | b, 250, 0)
    y, x = grid("grate"); put("grate", 2.4 + 2.0 * (x % 8 == 1) - 1.6 * (x % 8 > 5) + (blobs("grate", 8, 13) - .5), IRON)
    # the urn: red clay with a black meander and rings from the wheel
    y, x = grid("clay"); n = 2.9 + (blobs("clay", 8, 14) - .5) * 1.0 + .5 * np.sin(y * 1.3); put("clay", n, CLAY); w = view("clay"); dark = H(0x2A1512)
    for a in (17, 18, 44, 45): w[a] = dark
    xx = x % 16; yy = y - 23; me = (yy >= 0) & (yy < 16) & (((yy < 2) & (xx < 13)) | ((xx < 2)) | ((yy > 13)) | ((xx > 10) & (xx < 13) & (yy > 0) & (yy < 10)) | ((yy > 7) & (yy < 10) & (xx > 4) & (xx < 13))); w[me] = dark
    # bellows: soft red leather in pleats with nails, dark board with brass edge and an inlaid flame; brass; the kettle of beaten copper
    y, x = grid("leather"); put("leather", 2.7 + 1.5 * np.sin(y / 32 * math.tau - 1.2) + (blobs("leather", 8, 15) - .5) * 1.3, HIDE); w = view("leather"); nail = (np.hypot(x % 8 - 3.5, y - 2) < 1.8) | (np.hypot(x % 8 - 3.5, y - 29) < 1.8); w[nail] = H(GOLD[4])
    y, x = grid("board"); s = noise(64, 32, 32, 16); n = 3.1 + 1.0 * np.sin(y * 1.5 + 5 * s) * .8 + (noise(64, 32, 8, 17) - .5) * 1.4; put("board", n, WOOD); w = view("board"); edge = np.minimum(np.minimum(x, 63 - x), np.minimum(y, 31 - y)); w[edge < 2] = H(GOLD[3]); w[edge == 2] = H(GOLD[0]); cx = (x - 32) / 13; hh = 6.5 * np.clip(1 - cx, 0, 2) ** .7 * np.clip(1 + cx, 0, 1) ** .5; fl = np.abs(y - 15.5 - 2.0 * np.sin(x * .35)) < hh * .9; w[fl & (np.abs(cx) < 1)] = H(GOLD[3]); fl = np.abs(y - 15.5 - 2.0 * np.sin(x * .35)) < hh * .45; w[fl & (np.abs(cx) < .7)] = H(HEAT[2])
    y, x = grid("brass"); put("brass", np.array([4, 5, 4, 3, 3, 3, 2, 3, 2, 2, 1, 1, 2, 3, 4, 5] * 2)[y] + (blobs("brass", 8, 18) - .5) * 1.2, GOLD)
    y, x = grid("kettle"); put("kettle", 2.9 + (blobs("kettle", 6, 19) - .5) * 2.2 - .05 * (y - 10) - 1.8 * (y > 25), (0x24120E, 0x552416, 0x8A3E20, 0xB9602E, 0xDD8A4C, 0xFFC890)); w = view("kettle"); w[y == 3] = H(GOLD[4]); w[y == 4] = H(GOLD[1])
    y, x = grid("log"); s = noise(64, 32, 16, 20); n = 2.3 + 1.7 * np.sin(y * 1.1 + 4 * s) + (noise(64, 32, 8, 21) - .5) * 1.8; put("log", n, (0x1A0F0B, 0x301C13, 0x4C2F1F, 0x6B4630, 0x8A6246, 0xB08A68)); w = view("log"); g = np.clip((x - 38) / 26, 0, 1) + .8 * (noise(64, 32, 16, 22) - .5); w[g > .22] = H(0x1A1010); w[(g > .46) & (np.sin(y * 1.6 + 7 * s) > .3)] = H(HEAT[2]); w[(g > .62) & (np.sin(y * 1.6 + 7 * s) > .6)] = H(HEAT[4])
    y, x = grid("logend"); d = np.hypot(x - 15.5, y - 15.5); put("logend", 3.6 + 1.1 * np.sin(d * 1.9) - 2.8 * (d > 13.5), WOOD)
    y, x = grid("stone"); put("stone", 2.2 + (blobs("stone", 8, 23) - .5) * 2.6 + .8 * (y < 6), STONE)
    # old skin of ash: soft wrinkles, embers deep in the folds; the beard: long soft strands; a tired eye under its lid
    y, x = grid("ashskin"); put("ashskin", 4.1 + .35 * np.sin(y * .5 + 5 * noise(64, 64, 32, 24)) + (noise(64, 64, 8, 25) - .5) * .9, ASH)
    y, x = grid("beard"); st = noise(64, 128, 32, 27); a = np.sin((x + 5 * np.sin(y * .05 + 6 * st)) * .8); n = 4.4 + .55 * a + .4 * (y < 20); put("beard", n, ASH); w = view("beard"); w[(a < -.985) & (noise(64, 128, 16, 29) > .72)] = H(HEAT[2])
    y, x = grid("eye"); w = view("eye"); put("eye", 4.4 - 1.6 * (y > 20) + (blobs("eye", 8, 30) - .5), ASH); d = np.hypot((x - 15.5) / 13, (y - 18) / 7.5); w[d < 1.12] = H(ASH[0]); w[d < .95] = H(0xFFE9A8); q = np.hypot(x - 15.5, y - 19); w[(q < 6) & (d < .95)] = H(HEAT[3]); w[(q < 3) & (d < .95)] = H(0x2A0C08); lid = y < 14 + .5 * np.abs(x - 15.5) * .5; w[lid & (d < 1.12)] = H(ASH[2]); w[(y == 14) & (d < 1.1)] = H(ASH[0])
    view("hole")[:] = H(0x120A0A); view("plain")[:] = 255; view("mouth")[:] = H(0x3A0E08); y, x = grid("mouth"); view("mouth")[y > 8] = H(HEAT[2])
    y, x = grid("rope"); put("rope", 2.4 + 1.8 * (((x + y * 2) % 8) < 4), (0x3A2716, 0x5E4226, 0x8A6638, 0xB48E54, 0xD8B97E)); y, x = grid("ash"); put("ash", 3.6 + (blobs("ash", 8, 31) - .5) * 2.6, ASH)
    y, x = grid("print"); high("print")[:] = 0; heel = np.hypot((x - 15.5) / 6.2, (y - 38) / 7); ball = np.hypot((x - 15.5) / 8.2, (y - 17) / 12); s = np.minimum(heel, ball); put("print", 6.5 - 5.5 * s, HEAT); view("print")[s > .72] = H(0x2A1210); high("print")[s < 1] = 250
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_cinder.png"))
    # ------------------------------------------------------------------ his fire: a strip of tongues that flows and closes on all sides; ash: wide soft folds; embers: glowing threads that branch; four frames of a licking flame; five single pictures
    S = np.zeros((256, 256)); yy, xx = np.mgrid[0:256, 0:64]; tau = math.tau; u = xx / 64; v = yy / 256
    def at(n, x, y): h, w = n.shape; x, y = np.mod(x, w), np.mod(y, h); a, b = np.floor(x).astype(int), np.floor(y).astype(int); p, q = x - a, y - b; g = lambda i, j: n[(b + i) % h, (a + j) % w]; return (g(0, 0) * (1 - p) + g(0, 1) * p) * (1 - q) + (g(1, 0) * (1 - p) + g(1, 1) * p) * q
    bend = noise(64, 256, 32, 41); long = noise(64, 256, 16, 42); X = xx + 15 * (bend - .5) + 3 * np.sin(tau * v * 2); f1 = at(noise(64, 64, 16, 43), X, yy / 4); f2 = at(noise(64, 128, 8, 49), X + 9 * (long - .5), yy / 2); S[:, 0:64] = np.clip(.10 + .62 * f1 ** 1.3 + .34 * (f2 - .35), .02, .74)
    xx = np.mgrid[0:256, 0:64][1]; u = xx / 63
    f = v * 6 + .9 * np.sin(tau * u + tau * v) * .5 + 1.4 * (noise(64, 256, 64, 43) - .5); l = .5 + .5 * np.cos(tau * f); S[:, 64:128] = np.clip(.24 + .24 * l * (.5 + noise(64, 256, 32, 44)) + .26 * (noise(64, 256, 16, 45) - .5), .08, .60)
    n = noise(64, 256, 64, 46); m = noise(64, 256, 32, 47); r = 1 - np.abs(n - .5) * 13; r2 = 1 - np.abs(m - .55) * 16; e = np.clip(np.maximum(r, r2 * .8), 0, 1) * np.clip(np.sin(math.pi * u) * 3, 0, 1); S[:, 128:160] = (e[:, ::2] + e[:, 1::2]) / 2
    def tongues(W_, H_, frame, L_, seed):
        """a flame of several tongues (foot, height, width, lean), each an S that thins out into a torn tip; painted four times too large"""
        g = np.random.RandomState(seed * 31 + frame); k_ = 4; y, x = np.mgrid[0:H_ * k_, 0:W_ * k_]; X0 = (x + .5) / k_ / W_ * 2 - 1; up = 1 - (y + .5) / k_ / H_; X = X0 + (at(noise(128, 128, 32, seed), X0 * 26 + frame * 37, up * 60 - frame * 31) - .5) * .42 * up; o = np.zeros_like(X)
        for bx, hi, w0, lean in L_:
            bx += g.uniform(-.07, .07); hi *= g.uniform(.86, 1.06); lean += g.uniform(-.16, .16); p = g.uniform(0, 6.28); a = g.uniform(.10, .20); q = up / hi; r = np.clip(q, 0, 1)
            c = bx * (1 - .25 * r) + lean * r ** 1.6 + a * np.sin(p + r * 4.6) * r; w = w0 * np.clip((r + .10) / .30, 0, 1) ** .55 * (1 - r) ** .80 * (1 + .12 * np.sin(p * 2 + r * 9)); z = np.where(q < 1, np.clip(1 - np.abs(X - c) / np.maximum(w, .004), 0, 1) ** 1.05 * (1 - .60 * r ** 1.2), 0); o = np.maximum(o, z) + .30 * np.minimum(o, z)
        n = at(noise(64, 256, 16, seed + 1), X * 22 + frame * 19, up * 70 - frame * 40); o = o * (.72 + .58 * n) - .34 * up ** 1.2 * (1 - n)
        for _ in range(4): cx, cy, r = g.uniform(-.55, .55), g.uniform(.74, .95), g.uniform(.03, .07); o = np.maximum(o, .40 * np.clip(1 - np.hypot((X - cx) / r, (up - cy) / (r * 1.5)), 0, 1) ** .7)
        o = o * np.clip((1 - np.abs(X0)) / .10, 0, 1) * np.clip(up / .20 + .04, 0, 1) * np.clip((1 - up) / .05, 0, 1); return (.70 * np.tanh(1.25 * np.clip(o, 0, 2))).reshape(H_, k_, W_, k_).mean((1, 3))
    WIDE = [(-.42, .62, .30, -.18), (.40, .56, .30, .20), (-.12, .98, .40, .05), (.20, .80, .34, -.10), (-.62, .36, .20, -.12), (.62, .34, .20, .10)]
    for k in range(4): S[k * 64:k * 64 + 64, 160:208] = tongues(48, 64, k, WIDE, 5)
    b = np.zeros((256, 48)); y, x = np.mgrid[0:64, 0:48]
    q = np.arctan2(y - 31.5, x - 23.5); d = np.hypot((x - 23.5) * 1.3, y - 31.5) / (24 + 3.5 * np.sin(q * 3 + .6) + 2.5 * np.sin(q * 5 + 2)); b[0:64] = np.clip((np.clip(1.05 - d, 0, 1) ** .8) * .62 + .62 * (noise(64, 64, 32, 48)[:, 8:56] - .56), 0, .50) * np.clip((31 - np.hypot((x - 23.5) * 1.3, y - 31.5)) / 6, 0, 1)      # a cloudlet of ash, torn at its rim
    y, x = np.mgrid[0:48, 0:48]; b[64:112] = np.clip((1 - np.hypot(x - 23.5, y - 23.5) / 23) * 1.6, 0, 1) ** 1.3                                             # a spark
    y, x = np.mgrid[0:32, 0:48]; q = np.arctan2(y - 15.5, x - 23.5); e = np.hypot((x - 23.5) / 21, (y - 15.5 - 3 * np.sin(x * .12)) / 12) / (1 + .16 * np.sin(q * 3 + 1) + .12 * np.sin(q * 7)); b[112:144] = np.where(e < 1, .5 + .45 * (1 - e) - .15 * ((x * 2 + y) % 13 < 2), 0)      # a flake of ash
    b[144:256] = tongues(48, 112, 1, [(-.10, 1.0, .50, .10), (.34, .70, .34, .22), (-.42, .60, .32, -.26), (.12, .84, .34, -.20)], 8)      # one long lick that tears off
    S[:, 208:256] = b; o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = np.round(S * 255); Image.fromarray(o).save(os.path.join(OUT, "magic_sign_cinder.png"))

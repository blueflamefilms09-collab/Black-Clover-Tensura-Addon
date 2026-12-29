"""Paints the two pictures of the Gale Lancer's four newer attacks: the sheet of the solid things (magic_kit_gale.png, 256 x 256, pixel art; its alpha is a height map: 0 = cut out, the rest is the order in which a thing falls to dust)
and the wind (magic_sign_gale.png, white on clear: four upright strips of 64 x 256 that repeat downwards: a broad band of wind, a torn thin one, dust, and four single pictures).      python3 -B gale_paint.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image
AT = {"back": (0, 0, 32, 32), "belly": (32, 0, 32, 32), "plume": (64, 0, 64, 64), "gold": (128, 0, 32, 32), "wood": (160, 0, 64, 32), "iron": (224, 0, 32, 32),
      "tailf": (0, 32, 16, 64), "throat": (16, 32, 16, 16), "eye": (32, 32, 16, 16), "beak": (48, 32, 16, 16), "hole": (16, 48, 16, 16), "plain": (32, 48, 16, 16), "red": (48, 48, 16, 16),
      "blade": (128, 32, 48, 96), "bark": (176, 32, 32, 64), "twig": (208, 32, 16, 32), "straw": (224, 32, 32, 32), "strawt": (208, 64, 48, 48),
      "scale": (0, 96, 64, 64), "face": (64, 96, 32, 32), "ceye": (96, 96, 32, 32), "fin": (64, 128, 48, 48), "mast": (0, 160, 32, 64), "turf": (32, 176, 32, 32), "grass": (64, 176, 32, 32), "stave": (96, 176, 48, 32), "sod": (32, 208, 32, 16), "edge": (112, 128, 16, 48)}
GREEN = (0x04261C, 0x083F2C, 0x0E5E3D, 0x178455, 0x2FB074, 0x74DDA0, 0xD2FBDD); WHITE = (0x8FA9A0, 0xBCD0C6, 0xDDEBE3, 0xF4FBF6, 0xFFFFFF); GOLD = (0x5A300C, 0x91581A, 0xC98A2A, 0xEDB745, 0xFDDC78, 0xFFF6CC)
WOOD = (0x2E1A10, 0x4A2C1A, 0x6B4326, 0x8C5D36, 0xAC7B4A, 0xCB9E68); IRON = (0x1C2226, 0x30393F, 0x4A565D, 0x6C7A82, 0x9AA8AE, 0xD4DEE0); STRAW = (0x7A5216, 0xA87A22, 0xD0A238, 0xEBC45A, 0xFBE08C, 0xFFF3C0); BARK = (0x12361C, 0x1E5428, 0x2F7A36, 0x4CA048, 0x7CC664, 0xB8E890); DIRT = (0x2C1B12, 0x452B1A, 0x5E3D25, 0x7A5232, 0x967048)
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); P[..., 3] = 255; H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int); G = np.random.RandomState(5)
    def put(n, idx, ramp): x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]
    def view(n): x, y, w, h = AT[n]; return P[y:y + h, x:x + w, :3]
    def high(n): x, y, w, h = AT[n]; return P[y:y + h, x:x + w, 3]
    def grid(n): _, _, w, h = AT[n]; return np.mgrid[0:h, 0:w]
    def noise(w, h, size, seed, wrap=True):
        g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
            o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .55; s //= 2
        o -= o.min(); return o / o.max()
    def blobs(n, size, seed): _, _, w, h = AT[n]; return noise(w, h, size, seed)
    P[..., 3] = 200 + 55 * (np.kron(G.rand(128, 128), np.ones((2, 2))))
    # the swallow: small feathers on the back, a white belly, long flight feathers (root at the top), its two tail streamers, eye, beak
    y, x = grid("back"); r = y // 5; u = (x + 4 * (r % 2)) % 8; d = np.hypot((u - 3.5) / 4, (y % 5 - 0) / 5); put("back", 2.9 - 1.5 * (d > .92) + .9 * (d < .4) + (blobs("back", 8, 1) - .5) * 1.0, GREEN)
    y, x = grid("belly"); put("belly", 3.2 + (blobs("belly", 8, 2) - .5) * 1.0 - 1.0 * ((y % 6 == 5) & (x % 8 > 1)), WHITE)
    y, x = grid("plume"); u = x % 8 - 3.5; tip = np.sqrt(np.clip(1 - (np.abs(u) / 4.2) ** 2, 0, 1)); n = 3.0 - 1.2 * (np.abs(u) > 2.6) + 1.3 * (np.abs(u) < 1) - .035 * y + .7 * (y < 10); put("plume", n, GREEN); high("plume")[y > 62 - 9 * (1 - tip)] = 0; w = view("plume"); w[(y > 50) & (y < 55) & (np.abs(u) < 2.4)] = H(WHITE[3])
    y, x = grid("tailf"); hw = 7.4 - 5.6 * (y / 63) ** .8; d = np.abs(x - 7.5) / hw; put("tailf", 2.8 - 1.3 * (d > .72) + 1.3 * (d < .2) - .012 * y, GREEN); high("tailf")[d > 1] = 0; w = view("tailf"); w[(y > 20) & (y < 27) & (d < .7)] = H(WHITE[3])
    y, x = grid("throat"); put("throat", 3.0 + (blobs("throat", 8, 3) - .5) * 1.6, GOLD); y, x = grid("beak"); put("beak", 1.6 - 1.2 * (y / 15) + (y < 4), IRON); view("hole")[:] = H(0x06140F); view("plain")[:] = 255
    y, x = grid("eye"); d = np.hypot(x - 7.5, y - 7.5); w = view("eye"); w[:] = H(GREEN[1]); w[d < 7] = H(0xFFFFFF); w[d < 5.6] = H(0x0A1512); w[np.hypot(x - 5, y - 5) < 2.1] = H(0xFFFFFF)
    y, x = grid("gold"); put("gold", np.array([4, 5, 5, 4, 4, 3, 3, 3, 3, 2, 3, 2, 2, 2, 1, 2] * 2)[y] + (blobs("gold", 8, 21) - .5) * 1.1, GOLD)
    y, x = grid("red"); put("red", 3 + (blobs("red", 8, 4) - .5) * 1.4 - 1.2 * (y > 13), (0x4A1014, 0x7C1C20, 0xAE2E2C, 0xD24A3C, 0xF07A5C))
    # farm wood: long grain, a knot, dark joints every 16; the staves of a bucket; iron; straw plaited two ways
    y, x = grid("wood"); g = noise(64, 32, 16, 6)[:, :]; s = noise(64, 32, 32, 7); n = 2.6 + 1.3 * np.sin(y * 1.9 + 5 * s) * .6 + (g - .5) * 1.6; n[y % 16 == 0] = .3; n[y % 16 == 1] = 4.4; k = np.hypot((x - 40) / 1.6, y - 8); n[k < 3.4] = 1.2; n[k < 1.6] = .2; put("wood", n, WOOD)
    y, x = grid("stave"); n = 3.1 + (noise(48, 32, 8, 8) - .5) * 1.4; n[x % 8 == 0] = .4; n[x % 8 == 1] = 4.6; put("stave", n, WOOD); w = view("stave")
    for a in (5, 23): m = (y >= a) & (y < a + 4); w[m] = H(IRON[2]); w[y == a] = H(IRON[4]); w[y == a + 3] = H(IRON[0])
    y, x = grid("iron"); put("iron", 2.4 + (blobs("iron", 8, 9) - .5) * 1.8 + 1.6 * (y < 2), IRON)
    for nme in ("straw", "strawt"): y, x = grid(nme); n = 2.6 + 1.2 * (((x // 3 + y // 3) % 2) * 2 - 1) * (((x + y) % 3) - .6) * .7 + (blobs(nme, 8, 10) - .5) * 1.0; put(nme, n, STRAW)
    # a laurel blade: its foot at the bottom, thick midrib, eleven ribs a side, a bright cutting edge
    y, x = grid("blade"); u = (x - 23.5) / 23.5; v = 1 - y / 95; rib = (v * 13 - np.abs(u) * 3.0) % 1; n = 3.0 + .8 * (rib < .5) - 1.5 * (rib > .86) + (blobs("blade", 16, 11) - .5) * .8 + .5 * (u > 0); n[np.abs(u) < .10] = 5.3; n[(np.abs(u) >= .10) & (np.abs(u) < .16)] = 1.2; n[np.abs(u) > .80] = 5.2; n[np.abs(u) > .90] = 6; put("blade", n, GREEN)
    y, x = grid("bark"); put("bark", 2.7 + 1.5 * (np.sin(x * .8 + 3 * noise(32, 64, 16, 12)) > .55) - 1.2 * (np.sin(x * .8 + 3 * noise(32, 64, 16, 12)) < -.8) + (blobs("bark", 8, 13) - .5) - 2.0 * (y % 21 == 0) + 1.2 * (y % 21 == 1), BARK)
    y, x = grid("twig"); hw = 7.2 * np.sin(np.clip(y / 31 * math.pi, .12, 3.05)) ** .8 + .4; d = np.abs(x - 7.5) / hw; put("twig", 3.2 + 1.2 * (d < .16) - 1.2 * (d > .75) + .6 * (((y + np.abs(x - 7.5) * .8) % 5) < 2), BARK); high("twig")[d > 1] = 0
    # the carp of silk: dyed white cloth with big scales that have a dark rim and a light heart, head plate, round eye, rayed fins, a striped mast
    y, x = grid("scale"); r = y // 8; u = (x + 8 * (r % 2)) % 16; d = np.hypot((u - 7.5) / 8.4, (y % 8) / 8.2); n = np.where(d < .96, 3.1 - 1.6 * np.clip(d, 0, 1) ** 2 + 1.0 * (d < .35), .3) + (blobs("scale", 8, 14) - .5) * .6; SILK = (0x5E6A66, 0x9BA8A2, 0xC4CFC9, 0xE4ECE7, 0xFFFFFF); put("scale", n, SILK)
    y, x = grid("face"); put("face", 3.4 + (blobs("face", 8, 15) - .5) * .9 - 1.6 * (np.abs(np.hypot(x - 2, y - 15.5) - 26) < 1.6), SILK)
    y, x = grid("ceye"); d = np.hypot(x - 15.5, y - 15.5); w = view("ceye"); w[:] = H(GOLD[3]); w[d < 14.5] = H(GOLD[1]); w[d < 13.2] = H(0xFFFFFF); w[d < 8.4] = H(0x101820); w[np.hypot(x - 11.5, y - 11.5) < 3] = H(0xFFFFFF); high("ceye")[d > 15.6] = 0
    y, x = grid("fin"); t = y / 47; ray = (x / 48 * 9) % 1; n = 3.1 - 1.7 * (ray < .16) + .5 * (ray > .5) - .9 * (t > .9); put("fin", n, SILK); high("fin")[y > 45 - 7 * np.abs(ray - .5) * 2] = 0
    y, x = grid("mast"); s = ((x + y) // 11) % 2; put("mast", 3.2 + (blobs("mast", 8, 16) - .5) * .8, WHITE); m = np.array([H(c) for c in GREEN])[np.clip(np.round(3.0 + (blobs("mast", 8, 17) - .5) * 1.2).astype(int), 0, 6)]; w = view("mast"); w[s == 1] = m[s == 1]
    y, x = grid("turf"); put("turf", 2.0 + (blobs("turf", 8, 18) - .5) * 3.2, DIRT); y, x = grid("sod"); put("sod", 2.4 + (blobs("sod", 8, 19) - .5) * 3.2, BARK)
    y, x = grid("grass"); w = view("grass"); hi = high("grass"); hi[:] = 0; put("grass", 1.4 + 3.4 * (1 - y / 31) + (x % 3) * .3, BARK)
    for i in range(9): bx = 2 + 3.4 * i; lean = (G.rand() - .5) * 9; top = G.randint(0, 12); k = np.clip((31 - y) / (31 - top), 0, 1); hi[(np.abs(x - bx - lean * k * k) < 1.7 * (1 - k) + .35) & (y >= top)] = 250
    y, x = grid("edge"); put("edge", 5.0 + (blobs("edge", 8, 20) - .5) * 1.2 - .6 * (x > 12), GREEN)
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_gale.png"))
    # ------------------------------------------------------------------ the wind: long lines that swell, part and join again; the right rim of a band is its bright crest
    S = np.zeros((256, 256)); yy, xx = np.mgrid[0:256, 0:64]; tau = math.tau
    def lines(k, seed, bend, thin, body, crest):
        w1 = noise(64, 256, 64, seed); u = xx / 63; v = yy / 256; way = bend * (np.sin(tau * v) + .5 * np.sin(2 * tau * v + 1.3)); f = (u * k + way + .8 * (w1 - .5)); l = .5 + .5 * np.cos(tau * f); l = l ** thin; long_ = .55 + .45 * np.sin(tau * (v * 2 + np.floor(f + .5) * .37)); rim = np.clip(np.minimum(u / .16, 1), 0, 1) * np.clip((1 - u) / .05, 0, 1)
        return np.clip((body + (.62 - body) * l * long_) * rim + crest * np.exp(-((u - .90) / .045) ** 2) * (.7 + .3 * long_), 0, 1)
    S[:, 0:64] = lines(4.5, 31, .35, 2.0, .34, .62); S[:, 64:128] = np.clip(lines(6, 33, .6, 3.5, .0, .25) * np.clip(1.5 - 2.2 * np.abs(xx / 63 - .5), 0, 1) * 1.3, 0, 1)
    n = noise(64, 256, 32, 35); S[:, 128:192] = np.clip((n - .38) * 1.9, 0, 1) * np.clip(np.sin(math.pi * xx / 63) * 1.6, 0, 1)
    b = np.zeros((256, 64)); q = lambda j: np.mgrid[0:64, 0:64]
    y, x = q(0); d = np.hypot(x - 31.5, y - 31.5) / 31; lobe = sum(np.exp(-(((x - cx) ** 2 + (y - cy) ** 2) / (2 * r_ * r_)) ** 1.5) for cx, cy, r_ in ((22, 36, 9), (40, 38, 10), (31, 24, 10), (44, 24, 6), (17, 25, 5))); b[0:64] = np.clip(np.clip(lobe, 0, 1) * (.30 + .36 * noise(64, 64, 16, 36)), 0, .62)      # a cloudlet of dust
    a = np.arctan2(y - 31.5, x - 31.5); r = d; s = (a / tau + 1.9 * r) % 1; b[64:128] = np.clip(np.clip(1.15 - np.abs(s - .5) * 4.2, 0, 1) * np.clip((1 - r) * 5, 0, 1) * np.clip(r * 5, .4, 1), 0, 1)      # a curl
    hw = 14 * np.sin(np.clip(y / 63 * math.pi, 0, math.pi)) ** .9 + .01; e = np.abs(x - 31.5 - 5 * np.sin(y / 63 * 3)) / hw; b[128:192] = np.where(e < 1, .55 + .45 * (e < .15) - .2 * (((y + np.abs(x - 31.5)) % 9) < 1.5), 0)      # a leaf far off
    d = (np.abs(x - 31.5) ** .62 + np.abs(y - 31.5) ** .62) / 31 ** .62; b[192:256] = np.clip((1 - d) * 3, 0, 1); S[:, 192:256] = b                         # a glint
    o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = np.round(S * 255); Image.fromarray(o).save(os.path.join(OUT, "magic_sign_gale.png"))

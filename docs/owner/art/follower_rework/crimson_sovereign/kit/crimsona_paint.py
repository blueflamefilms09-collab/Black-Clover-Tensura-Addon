"""Paints the two pictures of the Crimson Sovereign's nine attacks in CrimsonAMoves: the sheet of the solid things (magic_kit_crimsona.png, 256 x 256, pixel art) and the drawings of his flowing magic (magic_sign_crimsona.png: only the height, in alpha; "band" repeats along u).
  python3 crimsona_paint.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"velvet": (0, 0, 64, 64), "carpet": (64, 0, 64, 64), "steel": (128, 0, 48, 48), "b1": (176, 0, 20, 64), "b2": (196, 0, 20, 64), "b3": (216, 0, 20, 64), "b4": (236, 0, 20, 64),
      "gold": (0, 64, 48, 48), "frieze": (48, 64, 64, 32), "ember": (128, 48, 48, 16), "oak": (112, 64, 48, 48), "seal": (160, 64, 64, 64), "ruby": (224, 64, 32, 32), "leather": (224, 96, 32, 32),
      "wax": (0, 112, 48, 48), "parch": (48, 96, 64, 96), "ermine": (112, 112, 48, 32), "black": (112, 144, 48, 48), "glass": (160, 128, 64, 48), "iron": (224, 128, 32, 48), "feather": (160, 176, 32, 48), "ivory": (192, 176, 16, 32), "dark": (208, 176, 16, 16), "flame": (224, 176, 32, 32),
      "turf": (0, 160, 48, 32), "dirt": (0, 192, 48, 32), "panel": (112, 192, 48, 64), "roll": (48, 192, 64, 64), "cord": (192, 208, 64, 16), "robe": (192, 224, 64, 32), "mask": (0, 224, 48, 32), "white": (208, 192, 16, 16), "tile": (160, 224, 32, 32)}
FX = {"band": (0, 0, 256, 32), "bank1": (0, 32, 96, 48), "bank2": (0, 80, 96, 48), "puff": (96, 32, 64, 64), "sheet": (160, 32, 64, 96), "streak": (224, 32, 32, 96), "mark": (0, 128, 64, 64), "name": (64, 128, 128, 40), "glassy": (64, 168, 64, 64), "wave": (128, 168, 64, 64), "bead": (64, 232, 24, 24), "sky": (192, 128, 64, 64), "bust": (0, 192, 64, 64), "veil": (192, 192, 64, 64)}
RED = (0x1E0208, 0x3E0410, 0x640A1A, 0x8E1022, 0xB81A2C, 0xDC3440, 0xF46A66, 0xFFC0B4); AU = (0x3A1E0A, 0x6A4014, 0xA06C20, 0xD09A36, 0xF0C862, 0xFFEDB4); ST = (0x0C0C12, 0x1A1A22, 0x2C2D38, 0x464856, 0x6C7080, 0x9CA2B2, 0xD4DAE4, 0xFFFFFF)
def noise(w, h, size, seed):
    """soft pixels that repeat at every edge"""
    g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
    while s >= 2:
        a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; i, j = fy.astype(int), fx.astype(int); fy, fx = fy - i, fx - j; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx)
        q = lambda b, c: a[(i + b) % a.shape[0], (j + c) % a.shape[1]]; o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .55; s //= 2
    o -= o.min(); return o / o.max()
grid = lambda w, h: np.mgrid[0:h, 0:w][::-1]
def house(k, C, D, w=1., f=255):
    """the mark of his house: three crossed strokes under a crown with three points, a drop of ruby in the middle"""
    for a in (-52, 52, 0):
        a = math.radians(a); d = (math.sin(a), math.cos(a)); n = (d[1], -d[0]); L = .62 if a else .70; p = [(-d[0] * L + 0, -d[1] * L - .16), (n[0] * .075 * w, n[1] * .075 * w - .16), (d[0] * L, d[1] * L - .16), (-n[0] * .075 * w, -n[1] * .075 * w - .16)]; D.polygon([C(*q) for q in p], fill=f)
    D.polygon([C(*q) for q in ((-.34, .56), (-.42, .92), (-.17, .74), (0, 1.0), (.17, .74), (.42, .92), (.34, .56))], fill=f)
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def put(n, idx, ramp, alpha=None):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]
        P[y:y + h, x:x + w, 3] = (190 + 65 * noise(w, h, 12, len(n) * 7 + w)).astype(np.uint8) if alpha is None else alpha          # uneven, so that a thing that goes away is eaten up in patches
    def dot(n, mask, colour): x, y, w, h = AT[n]; P[y:y + h, x:x + w, :3][mask] = H(colour)
    # ---- velvet: long soft folds, a damask of crowned lilies pressed into it, only a shade darker
    x, y = grid(64, 64); n = 3.4 + .9 * np.sin(x / 64 * math.tau * 4) + (noise(64, 64, 16, 3) - .5) * 1.3; dm = np.zeros((64, 64), bool)
    for cx, cy in ((16, 16), (48, 48), (16, 48), (48, 16)):
        s = 1 if cx == cy else .7; u, v = (x - cx) / s, (y - cy) / s; dm |= (np.abs(u) + np.abs(v) * .5 < 3.4) | (np.hypot(np.abs(u) - 5, v - 1) < 3) & (np.hypot(np.abs(u) - 6.5, v - 2.5) > 2.4) | (np.abs(v - 5) < 1) & (np.abs(u) < 5) | (np.abs(u) < 1.1) & (np.abs(v) < 9)
    n = np.where(dm, n - .9, n); put("velvet", n, RED[1:7])
    # ---- the carpet: u across (gold border left and right), v along; lozenges with a lily, it repeats along v
    x, y = grid(64, 64); d = np.minimum(x, 63 - x); n = 3.5 + (noise(64, 64, 8, 5) - .5) * 1.4 + .35 * (y % 2); u, v = np.abs(x - 31.5), np.abs((y + 32) % 64 - 32); n = np.where(np.abs(u / 20 + v / 32 - 1) < .08, 1.2, n); put("carpet", n, RED[1:7])
    dot("carpet", np.abs(u / 20 + v / 32 - .84) < .045, 0xD09A36); lily = (np.abs(u) + v * .45 < 4) | (np.abs(np.hypot(u - 6, v - 1) - 3.4) < 1.0) & (v < 6) | (np.abs(v - 6) < 1.2) & (u < 6) | (u < 1.3) & (v < 13); dot("carpet", lily, 0xF0C862); v2 = 32 - v; dot("carpet", (np.abs(np.hypot(u - 22, v2) - 4) < 1.1) | (np.hypot(u - 22, v2) < 1.5), 0xD09A36)
    dot("carpet", d < 9, 0x3E0410); dot("carpet", (d >= 1) & (d <= 7), 0xD09A36); dot("carpet", (d == 1) | (d == 7), 0xF0C862); dot("carpet", (d > 2) & (d < 6) & ((x + y) % 8 < 3), 0x8E1022); dot("carpet", (d == 4) & (y % 8 < 4), 0xFFEDB4)
    # ---- black steel, gold lines cut into it
    x, y = grid(48, 48); n = 2.1 + (noise(48, 48, 12, 7) - .5) * 1.7; n[y % 24 == 0] -= 1.4; n[y % 24 == 1] += 1.6; put("steel", n, ST[:6]); dot("steel", (np.abs((x + 3 * np.sin(y / 24 * math.tau)) % 24 - 12) < .9) & (y % 24 > 3), 0xA06C20)
    # ---- four blades, u from edge to edge, v 0 the hilt .. 1 the point: silver with a red channel, damask, black with gold signs, broad with a chain of lozenges
    x, y = grid(20, 64); e = np.minimum(x, 19 - x)
    n = 4.6 + (noise(20, 64, 8, 9) - .5) * 1.2 - .5 * (x > 9); n[e == 0] = 7; n[e == 1] = 6; put("b1", n, ST); dot("b1", (np.abs(x - 9.5) < 3) & (y < 54), 0x3E0410); dot("b1", (np.abs(x - 9.5) < 2) & (y < 53), 0xB81A2C); dot("b1", (np.abs(x - 9.5) < 1) & (y < 52) & (y % 9 < 5), 0xF46A66)
    n = 4 + 1.5 * np.sin(y * .55 + 2.2 * np.sin(x * .5) + 5 * noise(20, 64, 16, 11)); n[e == 0] = 7; n[e == 1] = 5; put("b2", n, ST); dot("b2", (np.abs(x - 9.5) < 1) & (y < 40), 0xD09A36)
    n = 1.6 + (noise(20, 64, 8, 13) - .5) * 1.2; n[e == 0] = 6; n[e == 1] = 4; put("b3", n, ST); g = np.random.RandomState(3)
    for i in range(7): s = [(g.randint(5, 15), 5 + i * 8 + g.randint(0, 6)) for _ in range(4)]; [dot("b3", (np.abs((x - a[0]) * (b[1] - a[1]) - (y - a[1]) * (b[0] - a[0])) < 4) & (x >= min(a[0], b[0])) & (x <= max(a[0], b[0])) & (y >= min(a[1], b[1])) & (y <= max(a[1], b[1])), 0xF0C862) for a, b in zip(s, s[1:])]
    n = 5 + (noise(20, 64, 8, 15) - .5) * 1.2 - .7 * (x > 9); n[e == 0] = 7; n[e == 2] -= 1.8; put("b4", n, ST); q = np.abs(x - 9.5) / 5 + np.abs(y % 14 - 7) / 6.5; dot("b4", (np.abs(q - 1) < .18) & (y < 56), 0xA06C20); dot("b4", (q < .42) & (y < 56), 0xB81A2C)
    x, y = grid(48, 48); n = 3 + (noise(48, 48, 12, 17) - .5) * 1.9; n[y % 16 == 0] -= 1.5; n[y % 16 == 1] += 1.3; put("gold", n, AU)
    # ---- a frieze in gold: lilies between beads, dark ground
    x, y = grid(64, 32); put("frieze", 1 + .6 * (noise(64, 32, 8, 19) > .5), AU); u, v = np.abs(x % 16 - 7.5), y - 15.5; dot("frieze", (u + np.abs(v) * .42 < 3) | (np.abs(np.hypot(u - 4.6, v + 1) - 2.6) < 1) & (v < 3) | (np.abs(v - 4) < 1) & (u < 5) | (u < 1) & (np.abs(v) < 9), 0xF0C862); dot("frieze", (y < 4) | (y > 27), 0xD09A36); dot("frieze", (y == 0) | (y == 28), 0xFFEDB4); dot("frieze", ((y == 2) | (y == 30)) & (x % 4 < 2), 0x6A4014); dot("frieze", (u > 6.6) & (np.abs(v) < 5), 0xB81A2C)
    x, y = grid(48, 16); put("ember", 4.2 + (noise(48, 16, 8, 21) - .5) * 4, (0x8E1022, 0xC02418, 0xE85A20, 0xF89A34, 0xFFD070, 0xFFF4CC))
    x, y = grid(48, 48); n = 2.3 + 1.3 * np.sin(x * .9 + 2 * noise(48, 48, 24, 23) * 3 + .06 * y) * .6 + (noise(48, 48, 8, 25) - .5); n[x % 16 == 0] = 0; put("oak", n, (0x170C06, 0x2A170C, 0x402513, 0x5A361C, 0x774A28))
    # ---- the picture of the seal: his mark raised out of dark wax, a wreath round it
    big = Image.new("L", (512, 512), 0); D = ImageDraw.Draw(big); C = lambda a, b: (256 + a * 190, 256 - b * 190); house(1, C, D, 1.35); [D.ellipse([256 + 222 * math.cos(math.tau * i / 28) - 9, 256 + 222 * math.sin(math.tau * i / 28) - 9, 256 + 222 * math.cos(math.tau * i / 28) + 9, 256 + 222 * math.sin(math.tau * i / 28) + 9], fill=255) for i in range(28)]
    h = np.array(big.filter(ImageFilter.GaussianBlur(5)).resize((64, 64), Image.LANCZOS), float) / 255; gy, gx = np.gradient(np.array(big.filter(ImageFilter.GaussianBlur(7)).resize((64, 64), Image.LANCZOS), float) / 255); n = 2.3 + 1.9 * h - 7 * (gx * .6 + gy) + (noise(64, 64, 16, 27) - .5) * .8; put("seal", n, RED)
    x, y = grid(32, 32); n = 3.6 + 2.2 * (((x + y) % 22) < 3) + (noise(32, 32, 8, 29) - .5) * 2.4 - 1.4 * (((x - y) % 17) < 2); put("ruby", n, RED)
    x, y = grid(32, 32); n = 2 + 1.5 * np.sin((x + y) * .8) + (noise(32, 32, 8, 31) - .5); put("leather", n, (0x0C080C, 0x1A1218, 0x2C1C24, 0x422A32)); dot("leather", (x + y) % 16 == 0, 0xA06C20)
    x, y = grid(48, 48); n = 3.4 + (noise(48, 48, 24, 33) - .5) * 3.2; n[noise(48, 48, 12, 34) > .8] += 1.6; put("wax", n, RED)
    # ---- the decree: old parchment, a gold rim, a drawn crown on top, lines of small writing, room for one name in the middle
    x, y = grid(64, 96); n = 4.2 + (noise(64, 96, 24, 35) - .5) * 2.6; d = np.minimum(np.minimum(x, 63 - x), 99); n[d < 3] -= 1.6; put("parch", n, (0x7A5830, 0x9C7842, 0xBE9A5C, 0xD8BA7C, 0xEAD49C, 0xF8EAC0)); g = np.random.RandomState(5); dot("parch", (d == 4) | (d == 6), 0xA06C20)
    for i, yy in enumerate((30, 34, 38, 62, 66, 70, 74, 78)): a = 12 + g.randint(0, 4); b = 52 - g.randint(0, 9) * (i % 3 == 2); dot("parch", (y == yy) & (x >= a) & (x <= b) & (noise(64, 96, 2, 40 + i) > .22), 0x4A2A1C)
    C = lambda a, b: (x - 31.5) * 0
    cr = (np.abs(y - 21) < 2) & (np.abs(x - 31.5) < 11) | (y > 8) & (y < 21) & (np.minimum.reduce([np.abs(x - c) for c in (21, 31.5, 42)]) < (y - 8) * .34); dot("parch", cr, 0xD09A36); dot("parch", cr & (y % 4 == 1), 0xF0C862); dot("parch", (np.abs(y - 21) < 2) & (x % 7 == 3), 0xB81A2C)
    x, y = grid(48, 32); n = 3.6 + (noise(48, 32, 8, 51) - .5) * 2; put("ermine", n, (0x8E8494, 0xB4AAB4, 0xD6CED2, 0xEEE8E8, 0xFFFFFF))
    for cx, cy in ((8, 8), (24, 8), (40, 8), (16, 22), (32, 22), (0, 22)): dot("ermine", (np.abs((x - cx + 24) % 48 - 24) < 1.6 + (y - cy) * .18) & (y >= cy) & (y < cy + 7), 0x18121A)
    x, y = grid(48, 48); n = 1.8 + 1.1 * np.sin(x / 48 * math.tau * 4) + (noise(48, 48, 12, 53) - .5); put("black", n, (0x08060A, 0x120E14, 0x1E1820, 0x2E2630, 0x443842))
    # ---- his magic: thick ruby glass, dark at the rim, long cuts of light in it
    x, y = grid(64, 48); n = 3.7 + (noise(64, 48, 24, 55) - .5) * 2.4; n[((x * .6 + y) % 26) < 2] += 1.7; n[((x * .6 + y - 3) % 26) < 1] += 1; n[((x - y * .7) % 37) < 2] -= 1.2; put("glass", n, RED)
    x, y = grid(32, 48); n = 1.8 + (noise(32, 48, 8, 57) - .5) * 1.8; n[y % 12 == 0] = 0; put("iron", n, ST[:6]); dot("iron", np.hypot(x % 16 - 8, y % 12 - 6) < 2, 0x9CA2B2); dot("iron", np.hypot(x % 16 - 9, y % 12 - 7) < 1.4, 0x464856)
    x, y = grid(32, 48); n = 2.6 + 1.6 * ((x * (1 if 1 else 1) + 0) * 0) + 1.2 * (((np.abs(x - 15.5) * 1.1 + y) % 5) < 2) + (noise(32, 48, 8, 59) - .5) - .02 * y; put("feather", n, RED[1:6]); dot("feather", np.abs(x - 15.5) < 1, 0xF0C862); dot("feather", y < 9, 0x18121A); dot("feather", (y >= 9) & (y < 11), 0xF0C862)
    fe = (np.abs(x - 15.5) < 15.5 * np.clip(np.sin(np.clip((y + 3) / 50, 0, 1) * math.pi) ** .55, 0, 1)) & ~((((np.abs(x - 15.5) * 1.1 + y) % 13) < 1.4) & (np.abs(x - 15.5) > 9)) | (np.abs(x - 15.5) < 1.2); X, Y, w, h_ = AT["feather"]; P[Y:Y + h_, X:X + w, 3] = np.where(fe, 235, 0)
    x, y = grid(16, 32); put("ivory", 2.6 + (noise(16, 32, 8, 61) - .5) * 2 + .7 * (x < 5), (0xB89C74, 0xD6BE94, 0xEEDDB8, 0xFFF6DC)); put("dark", np.zeros((16, 16)), (0x08030A,)); put("white", np.zeros((16, 16)), (0xFFFFFF,))
    x, y = grid(32, 32); put("flame", 5.6 - np.hypot((x - 15.5) / 9, (y - 22) / 15) * 4.6, (0xC02418, 0xE85A20, 0xF89A34, 0xFFD070, 0xFFF4CC, 0xFFFFFF))
    x, y = grid(48, 32); put("turf", 2 + (noise(48, 32, 8, 63) - .5) * 3.6, (0x2E4A22, 0x3E6028, 0x507632, 0x66903E, 0x86AE54)); put("dirt", 2 + (noise(48, 32, 8, 65) - .5) * 3.4, (0x3A2618, 0x523722, 0x6C4A2E, 0x87603E, 0xA27A52)); dot("dirt", y < 5 + 2 * np.sin(x * 1.3), 0x507632)
    # ---- the armoury: dark red wood panels, lit from below by candles
    x, y = grid(48, 64); n = 1.2 + (noise(48, 64, 12, 67) - .5) * 1.4 + 2.0 * (y / 64) ** 2; n[x % 16 < 1] = 0; n[(x % 16 == 1)] += 1; n[y % 32 < 2] = 0; put("panel", n, (0x180608, 0x32100E, 0x521C14, 0x7A3218, 0xA85424))
    # ---- the end of a rolled carpet: a spiral of red and gold
    x, y = grid(64, 64); r = np.hypot(x - 31.5, y - 31.5); a = np.arctan2(y - 31.5, x - 31.5) / math.tau; s = (r / 5.2 + a) % 1; n = 3.4 + (noise(64, 64, 8, 69) - .5); put("roll", n, RED[1:7]); dot("roll", s < .30, 0x1E0208); dot("roll", (s > .72), 0xD09A36); dot("roll", r < 4, 0xF0C862)
    x, y = grid(64, 16); n = 3.4 + 1.6 * np.sin((x * .8 + y * 1.4) * .8) - np.abs(y - 7.5) * .2; put("cord", n, RED); dot("cord", ((x * .8 + y * 1.4) * .8 % (2 * math.tau)) < 1.5, 0xF0C862)
    x, y = grid(64, 32); n = 3.2 + 1.5 * np.sin(x / 64 * math.tau * 5) + (noise(64, 32, 8, 71) - .5) - y / 32; put("robe", n, RED[:6])
    # ---- the gold of a mask: smooth, engraved scrolls, a red tear drop
    x, y = grid(48, 32); u = np.abs(x - 23.5); n = 3.9 + (noise(48, 32, 12, 73) - .5) * 1.2; put("mask", n, AU); dot("mask", np.abs(np.hypot(u - 15, y - 9) - 6 + 2 * np.sin(np.arctan2(y - 9, u - 15) * 2)) < .8, 0xA06C20); dot("mask", (u < 1.5) & (y < 14) & (y > 5), 0xB81A2C); dot("mask", (np.abs(y - 1) < 1) | (np.abs(y - 30) < 1), 0xFFEDB4); dot("mask", (np.abs(u - 19) < 1.2) & (np.abs(y - 22) < 3), 0xB81A2C)
    x, y = grid(32, 32); n = 1.6 + (noise(32, 32, 8, 75) - .5) * 1.3; n[(x % 16 == 0) | (y % 16 == 0)] = 0; put("tile", n, ST[:6]); dot("tile", (np.abs(x % 16 - 8) + np.abs(y % 16 - 8) < 4), 0xA06C20)
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_crimsona.png"))

    # ------------------------------------------------------------ the flowing things: only a height each. Up to .3 it is see-through, .45 is deep colour, over .65 it turns to light
    F = np.zeros((256, 256)); lay = lambda n, a: F.__setitem__((slice(FX[n][1], FX[n][1] + FX[n][3]), slice(FX[n][0], FX[n][0] + FX[n][2])), np.clip(a, 0, 1)); edge = lambda w, h, k=6.: np.clip(np.minimum.reduce([grid(w, h)[0] + 1, w - grid(w, h)[0], grid(w, h)[1] + 1, h - grid(w, h)[1]]) / k, 0, 1)
    # ruby liquid, thick as molten glass: a see-through rim, a dark edge, a deep body, one broad pale highlight that swells and thins along it
    slow = lambda w, seed: noise(w, 32, 32, seed)[8]
    x, y = grid(256, 32); v = (y - 15.5) / 16; e = 1 - np.abs(v); hl = .12 + .10 * slow(256, 81); lay("band", np.clip(e * 4.2, 0, 1) ** 1.3 * (.36 + .10 * np.clip(e * 1.6 - .3, 0, 1) + .05 * np.sin(x / 256 * math.tau * 3 + v * 2)) + (.18 + .30 * slow(256, 83)) * np.exp(-((v + .34 + .10 * np.sin(x / 256 * math.tau * 2)) / hl) ** 2))
    # ... as a wall of it: v 0 the rolled rim, 1 the foot
    x, y = grid(64, 64); v = y / 63; fl = np.sin(x / 64 * math.tau * 2 + 1.6 * np.sin(v * 4)) * .5 + np.sin(x / 64 * math.tau * 3 + 2 - v * 3) * .35; lay("wave", np.clip(v * 14, 0, 1) * np.clip((1 - v) * 9, 0, 1) * (.42 - .14 * np.exp(-((v - .30) / .09) ** 2) + .06 * fl * np.clip(v * 3 - .6, 0, 1) + (.26 + .10 * np.sin(x / 64 * math.tau + 1)) * np.exp(-((v - .15) / .055) ** 2) + .13 * np.exp(-((v - .62 - .05 * fl) / .10) ** 2)))
    x, y = grid(24, 24); d = np.hypot(x - 11.5, y - 11.5) / 11.8; lay("bead", np.clip((1 - d) * 3.6, 0, 1) * (.34 + .16 * np.clip(1 - d, 0, 1) + .50 * np.exp(-(np.hypot(x - 8, y - 8) / 3.) ** 2) + .10 * np.exp(-(np.hypot(x - 15, y - 16) / 3.5) ** 2)))
    def haze(w, seed):
        """a bank of mist: a soft round body, torn into wisps by noise that is pushed about by other noise, thicker above, never a hard edge"""
        x, y = grid(w, w); c = w / 2 - .5; big, wx, wy, fine = (noise(w, w, k, seed + i) - .5 for i, k in enumerate((w // 3, w // 4, w // 4, w // 8))); i, j = np.clip(y + wy * w * .30, 0, w - 1).astype(int), np.clip(x + wx * w * .30, 0, w - 1).astype(int); f = (big[i, j] + .55 * fine[i, j]); d = np.hypot(x - c, (y - c) * 1.12) / (w * .5) + f * .34
        body = np.clip(1 - d, 0, 1); body = body * body * (3 - 2 * body); o = body * (.50 + .46 * f + .10 * (c - y) / c); return np.array(Image.fromarray((np.clip(o, 0, 1) * 255).astype("uint8")).filter(ImageFilter.GaussianBlur(1.2)), float) / 255 * np.clip((w * .49 - np.hypot(x - c, y - c)) / (w * .10), 0, 1)
    lay("puff", haze(64, 31))
    def bank(n, seed):
        """a long bank of mist, wider than high: its top is torn into wisps, its body lies in layers, every side runs out to nothing"""
        w, h = 96, 48; x, y = grid(w, h); q = lambda a, b, k, sd: noise(w * 2, h * 2, k, sd)[(y * a).astype(int) % (h * 2), (x * b).astype(int) % (w * 2)]; wx = (q(1, 1, 24, seed) - .5) * 14; wy = (q(1, 1, 16, seed + 1) - .5) * 9; X, Y = x + wx, y + wy; f = noise(w * 2, h * 2, 32, seed + 2)[(np.clip(Y, 0, 47) * 2).astype(int), (np.clip(X, 0, 95) * .9).astype(int)]
        top = 12 + 9 * (noise(w, 48, 24, seed + 3)[5] - .5) * 1.6; body = 1 / (1 + np.exp(-(Y - top) / 3.2)); ends = np.clip(1 - ((X - 47.5) / 45) ** 2, 0, 1) ** .7; low = np.clip((46 - y) / 13, 0, 1); a = body * ends * low; o = a * (.42 + .34 * (f - .4)) + .03 * a * np.sin(Y * .55 + X * .06)
        return np.array(Image.fromarray((np.clip(o, 0, 1) * 255).astype("uint8")).filter(ImageFilter.GaussianBlur(.9)), float) / 255 * np.clip(np.minimum.reduce([x, 95 - x, y, 47 - y]) / 5, 0, 1)
    lay("bank1", bank(1, 21)); lay("bank2", bank(2, 57))
    x, y = grid(64, 96); u = np.abs(x - 31.5) / 32; lay("sheet", np.clip((1 - u) * 2.2, 0, 1) ** 1.4 * (.40 + .07 * np.sin(y / 96 * math.tau * 2 + 3 * u) + .30 * np.exp(-(u / .30) ** 2)) * np.clip(y / 40, 0, 1) ** .7)
    x, y = grid(32, 96); u, v = np.abs(x - 15.5) / 16, y / 95; w = np.sin(np.clip(v, 0, 1) * math.pi) ** .7; lay("streak", np.clip((w - u) * 2.4, 0, .62) + .4 * np.clip((w * .35 - u) * 4, 0, 1))
    im = Image.new("L", (512, 512)); D = ImageDraw.Draw(im); house(1, lambda a, b: (256 + a * 236, 262 - b * 236), D, 1.25); lay("mark", np.array(im.filter(ImageFilter.GaussianBlur(3)).resize((64, 64), Image.LANCZOS), float) / 255 * .62)
    # the name on the decree: a broad quill, thick and thin, no letters of any real script
    im = Image.new("L", (1024, 320)); D = ImageDraw.Draw(im); pen = lambda pts, w0: [D.polygon([(px - w0 * .8, py + w0 * .5), (px + w0 * .8, py - w0 * .5), (qx + w0 * .8, qy - w0 * .5), (qx - w0 * .8, qy + w0 * .5)], fill=255) for (px, py), (qx, qy) in zip(pts, pts[1:])]
    t = np.linspace(0, 1, 26); wv = lambda f: [f(q) for q in t]
    pen(wv(lambda q: (60 + 120 * math.sin(q * 5.2), 60 + 210 * q)), 15); pen(wv(lambda q: (70 + 190 * q, 150 - 60 * math.sin(q * 3.1))), 11)
    for i, x0 in enumerate((270, 380, 480, 600, 700)): pen(wv(lambda q: (x0 + 34 * math.sin(q * 6.2 + i), 110 + 130 * q - (60 if i % 2 else 0) * q * (1 - q) * 2)), 12); pen(wv(lambda q: (x0 + 90 * q, 235 - 50 * math.sin(q * 3.14))), 7)
    pen(wv(lambda q: (800 + 130 * math.sin(q * 4.4), 70 + 170 * q)), 14); pen(wv(lambda q: (960 - 820 * q, 285 + 14 * math.sin(q * 9))), 6); lay("name", np.array(im.filter(ImageFilter.GaussianBlur(2)).resize((128, 40), Image.LANCZOS), float) / 255 * .55)
    # ruby glass you can see through: a thin body, brighter facets, light along the edge of the picture
    x, y = grid(64, 64); d = np.minimum.reduce([x, 63 - x, y, 63 - y]); g_ = .22 + .10 * (noise(64, 64, 24, 91) - .5) + .30 * np.exp(-(d / 2.4) ** 2) + .16 * ((x * .7 + y) % 30 < 3) + .10 * ((x * .7 + y - 5) % 30 < 2); lay("glassy", g_)
    # evening sky blown in glass: broad soft bands of cloud, nothing hard
    x, y = grid(64, 64); c = noise(64, 64, 32, 93); lay("sky", .56 + .16 * np.sin(y / 64 * math.tau * 2.2 + 4 * (c - .5) + .5 * np.sin(x / 64 * math.tau)) * (.4 + .6 * c))
    x, y = grid(64, 64); lay("bust", (.34 + .18 * (noise(64, 64, 16, 95) - .3)) + .07 * np.sin(y * .5 + 3 * noise(64, 64, 32, 96)))
    x, y = grid(64, 64); lay("veil", (.24 + .20 * np.abs(np.sin(x / 64 * math.tau * 2.5 + .6 * np.sin(y * .12)))) * edge(64, 64, 9))
    o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = np.round(F * 255); Image.fromarray(o).save(os.path.join(OUT, "magic_sign_crimsona.png"))

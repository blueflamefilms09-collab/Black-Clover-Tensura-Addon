"""Paints the two sheets of the Primordial Dragon's first set of attacks, 256 x 256: magic_kit_dragona.png (scales, horn, bone, wing skin, worn gold, coal, dry hide: pixel art for the solid things) and
magic_sign_dragona.png (the same cells as height maps, so that a model can be drawn as see-through light, and at the bottom the tongues of flame, the smoke and the gust).
  python3 dragona_paint.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image
AT = {"scale": (0, 0, 64, 64), "hide": (64, 0, 64, 64), "wing": (128, 0, 64, 64), "horn": (192, 0, 32, 64), "bone": (224, 0, 32, 64),
      "coal": (0, 64, 48, 48), "belly": (48, 64, 32, 48), "heap": (80, 64, 64, 64), "gold": (144, 64, 32, 48), "mouth": (176, 64, 32, 48), "ember": (208, 64, 48, 48),
      "coin": (0, 112, 32, 32), "back": (32, 112, 32, 32), "band": (144, 112, 64, 16), "eye": (208, 112, 16, 16), "ruby": (224, 112, 16, 16), "emerald": (240, 112, 16, 16), "sapphire": (64, 112, 16, 16), "slit": (64, 128, 16, 16),
      "stone": (0, 144, 48, 48), "earth": (48, 144, 48, 48), "grass": (96, 144, 48, 48), "tooth": (144, 128, 32, 64), "blade": (176, 128, 16, 64), "claw": (192, 128, 32, 64), "small": (224, 128, 32, 64),
      "old": (0, 192, 64, 64)}
BRUSH = {"flame": (64, 192, 64, 64), "flame2": (128, 192, 64, 64), "smoke": (192, 192, 64, 64)}
def blobs(w, h, size, seed):
    g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
    while s >= 2:
        a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
        o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
    o -= o.min(); return o / o.max()
def shards(w, h, n, seed):
    g = np.random.RandomState(seed); p = g.rand(n, 2) * (w, h); yy, xx = np.mgrid[0:h, 0:w]; d = np.stack([np.hypot((xx - a + w / 2) % w - w / 2, (yy - b + h / 2) % h - h / 2) for a, b in p]); s = np.sort(d, 0); return s[1] - s[0], d.argmin(0)
def scales(w, h, sw, sh, seed):
    """rows of round scales that lie over each other like tiles (upper over lower): shade 0..1 inside one, 1 on its lit rim, below 0 in the gap; and a random number for each scale"""
    g = np.random.RandomState(seed); rows, cols = h // sh, w // sw; r = g.rand(rows, cols); v, who = np.full((h, w), -1.), np.zeros((h, w))
    for y in range(h):
        for x in range(w):
            for up in (0, 1):                                            # the scale of the row above hangs over this one
                row = y // sh - 1 + up if up == 0 else y // sh; row = y // sh - (1 - up); a = (x + .5 - (sw / 2 if row % 2 else 0)) % w; c = int(a // sw) % cols; u = (a % sw) / sw * 2 - 1; d = (y - row * sh + .5) / sh; low = 1.55 * math.sqrt(max(0, 1 - abs(u) ** 2.3))
                if d <= low + .02:
                    edge = low - d; v[y, x] = 1. if edge < .24 else .30 + .45 * (d / 1.55) + (.10 if abs(u) < .16 else 0) - .16 * abs(u); v[y, x] = v[y, x] if edge < .24 or abs(u) < .86 else .12; who[y, x] = r[row % rows, c]; break
            else: v[y, x] = -1
    return v, who
def grid(n): x, y, w, h = (AT | BRUSH)[n]; yy, xx = np.mgrid[0:h, 0:w]; return w, h, xx, yy, np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); S = np.zeros((256, 256)); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    HIDE = (0x1A0808, 0x34100C, 0x561C12, 0x7C2C18, 0xA4441F, 0xCC6A2C, 0xF0A04C); HORN = (0x07060A, 0x100E14, 0x1D1920, 0x302931, 0x4B4048, 0x70625F, 0xA8947C); GOLD = (0x3E2206, 0x6E420C, 0x9E6812, 0xCE961E, 0xF0BE3C, 0xFFDF78, 0xFFF8D0)
    BONE = (0x4A3622, 0x786040, 0xA88C62, 0xCCB48A, 0xE6D4AE, 0xF7ECD0, 0xFFFDF2); EMBER = (0x8A1406, 0xC82C08, 0xF25A0E, 0xFF8F1C, 0xFFC440, 0xFFEE9A); WING = (0x250A0C, 0x421012, 0x661A16, 0x8C2A1A, 0xB04424, 0xD6713A); DRY = (0x5E4830, 0x8A6E4A, 0xB4966A, 0xD2B88A, 0xE8D4AA, 0xF8EBCB, 0xFFFBEA)
    COAL = (0x050406, 0x0E0B0D, 0x1B1618, 0x2C2426, 0x43383A, 0x635557); STONE = (0x26211F, 0x3C3531, 0x574D46, 0x756960, 0x968A7E, 0xB8AC9E); EARTH = (0x1C100A, 0x311C11, 0x4A2C1A, 0x664026, 0x825636, 0x9E6F4A); GRASS = (0x1E3A12, 0x2E541A, 0x3F6E24, 0x528A30, 0x6CA840, 0x8CC458)
    OLD = (0x14100C, 0x282018, 0x443626, 0x665036, 0x8C7048, 0xB49862, 0xDCC68C); FLESH = (0x24060A, 0x480E12, 0x74201E, 0xA03C30, 0xC86450); SMALL = (0x4A1408, 0x7C260C, 0xB04214, 0xDC6A20, 0xF89838, 0xFFC868)
    def put(n, idx, ramp, on=None):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); v = r[np.clip(np.round(np.broadcast_to(idx, (h, w))).astype(int), 0, len(ramp) - 1)]; a = P[y:y + h, x:x + w]; on = np.ones((h, w), bool) if on is None else np.broadcast_to(on, (h, w)); a[on, :3] = v[on]; a[..., 3] = 255
    def light(n, v): x, y, w, h = (AT | BRUSH)[n]; S[y:y + h, x:x + w] = np.clip(np.broadcast_to(v, (h, w)), 0, 1)
    def scaly(n, ramp, sw, sh, seed, dark=0., glow=.0, spread=1.6, wear=1.0):
        w, h, xx, yy, e = grid(n); v, who = scales(w, h, sw, sh, seed); i = np.where(v < 0, 0, 1.1 + 2.6 * np.maximum(v, 0) + (who - .5) * spread + (blobs(w, h, 16, seed + 1) - .5) * 1.4 * wear + (v >= 1) * .9 - dark); put(n, i, ramp)
        if glow: heat = blobs(w, h, 20, seed + 2); lit = (v < .2) & (heat > 1 - glow); put(n, 1.2 + 4.2 * (heat - (1 - glow)) / glow, EMBER, lit)
        light(n, np.where(v >= 1, .95, np.where(v < .2, .06, .10 + .16 * np.maximum(v, 0) + .06 * who)))
    # skins of the dragon: warm red-brown scales with embers between them, the ancient one's grey-gold hide, the little one's bright coat, the shed hide dry as paper
    scaly("scale", HIDE, 8, 8, 3, .1, .42, .9, .5); scaly("old", OLD, 16, 12, 9, .0, .30, 1.0, .5); scaly("small", SMALL, 8, 6, 15, -.2, 0, .9, .5)
    w, h, xx, yy, e = grid("hide"); v, who = scales(w, h, 16, 12, 21); i = np.where(v < 0, 1, 2.6 + 1.7 * np.maximum(v, 0) + (who - .5) * 1.1 + (blobs(w, h, 16, 22) - .5) * 1.8 + (v >= 1) * 1.0); put("hide", i, DRY); d, _ = shards(w, h, 6, 23); put("hide", np.where(d < .6, .2, 1.2), DRY, (d < 1.3) & (blobs(w, h, 12, 24) > .5)); light("hide", np.where(v >= 1, .9, np.where(v < .2, .5, .12)))
    w, h, xx, yy, e = grid("belly"); q = yy % 8; put("belly", np.where(q == 0, 5.4, np.where(q == 7, .8, 4.2 - q * .32)) + (blobs(w, h, 8, 31) - .5) * 1.2 - 1.2 * (np.abs(xx - 15.5) > 13), (0x5A2A12, 0x86481E, 0xB4702E, 0xD89A48, 0xF0C070, 0xFFE0A0)); light("belly", np.where(q == 0, .95, .16))
    # wing skin: bones' veins fan out of the upper corner, the light comes through near the rim; holes and a torn lower edge
    w, h, xx, yy, e = grid("wing"); a = np.arctan2(yy + 3, xx + 3); r = np.hypot(xx, yy); vein = np.minimum(np.abs(np.sin(a * 9 + .5 * np.sin(r * .13))), 1); b = blobs(w, h, 20, 41); i = 1.0 + 2.6 * (yy / 63.) ** 1.2 + (b - .5) * 1.8 + (vein < .14) * -1.3 + ((blobs(w, h, 8, 42) - .5) * .9); put("wing", i, WING); br = (np.abs((blobs(w, h, 12, 43) * 6) % 1 - .5) < .05); put("wing", i[br] if False else i - 1, WING, br); light("wing", np.where(vein < .14, .8, .12 + .12 * yy / 63 + .1 * b))
    # horn, bone, teeth, claws: along v from the tip (top) to the root
    w, h, xx, yy, e = grid("horn"); rg = (yy + 1.5 * np.abs(xx - 15.5) / 4) % 7; put("horn", 2.0 + 1.6 * np.exp(-((xx % 16 - 7) / 3.) ** 2) - (rg < 1.3) * 1.3 + (rg > 5.6) * .9 + 1.6 * (1 - yy / 63) ** 2 + (blobs(w, h, 8, 51) - .5), HORN); light("horn", np.where(rg < 1.3, .9, .2))
    w, h, xx, yy, e = grid("bone"); d, _ = shards(w, h, 5, 52); put("bone", 3.9 + (blobs(w, h, 16, 53) - .5) * 2.2 + (blobs(w, h, 4, 54) > .82) * -1.1 - 1.4 * (d < .6) * (blobs(w, h, 12, 55) > .5) + 1. * np.exp(-((xx % 16 - 6) / 3.) ** 2), BONE); light("bone", .55 + .3 * blobs(w, h, 8, 56))
    w, h, xx, yy, e = grid("tooth"); put("tooth", 5.4 - 3.4 * (yy / 63) ** 2 + (xx % 8 == 3) * .5 + (blobs(w, h, 8, 57) - .5) * .9, BONE); light("tooth", .95 - .7 * (yy / 63.))
    w, h, xx, yy, e = grid("claw"); put("claw", 1.7 + 2.6 * np.exp(-((xx % 16 - 5) / 2.2) ** 2) + 1.2 * (yy / 63) + (blobs(w, h, 8, 58) - .5) * .8, HORN); light("claw", .3 + .6 * np.exp(-((xx % 16 - 5) / 2.2) ** 2))
    # treasure: worn gold, a coin with a crowned dragon's head and its other side with a claw, a heap of coins, an engraved band with garnets
    w, h, xx, yy, e = grid("gold"); put("gold", 3.3 + (blobs(w, h, 12, 61) - .5) * 1.8 + 1.5 * np.exp(-((xx % 16 - 5) / 2.) ** 2) - 1.2 * (blobs(w, h, 5, 62) > .84) - (yy % 24 == 23) * 1.2, GOLD); light("gold", .3 + .6 * np.exp(-((xx % 16 - 5) / 2.) ** 2))
    HEAD = ["................", "......x..x..x...", "......xx.x.xx...", "......xxxxxxx...", ".....x......x...", "..xx.xxxxxx..x..", "...xxxxxxxxx.x..", ".....xxxo.xxx...", "...xxxxxxxxxxx..", "..xxxxxxxxxxxx..", "..x.x.x..xxxxx..", "...........xxxx.", "..xxxxxx..xxxxx.", "....xxxxxxxxxxx.", "........xxxxxxx.", "................"]; CLAW = ["................", "...x...x...x....", "...x...x...x....", "...xx..xx..xx...", "....x...x...x...", "....xx..xx..xx..", ".....x...x...x..", ".....xx..xx..xx.", "......xxxxxxxx..", ".......xxxxxxx..", ".......xxxxxx...", "...xx..xxxxxx...", "....xxxxxxxx....", "......xxxxxx....", "................", "................"]
    for n, art in (("coin", HEAD), ("back", CLAW)):
        w, h, xx, yy, e = grid(n); r = np.hypot(xx - 15.5, yy - 15.5); m = np.array([[c == "x" for c in s] for s in art]).repeat(2, 0).repeat(2, 1); m2 = np.roll(np.roll(m, 1, 0), 1, 1); v = np.where(r > 14.6, 2, np.where(r > 12.6, 5.2, np.where(r > 11.6, 1.4, 3.2))) + (blobs(w, h, 8, 63) - .5) * .9; ins = r < 11.4; v = np.where(ins & m2 & ~m, 1.2, v); v = np.where(ins & m, 5.3, v); v = np.where((r > 12.6) & (r < 14.6) & ((np.arctan2(yy - 15.5, xx - 15.5) * 12 / np.pi) % 1 < .25), 3.4, v); put(n, v, GOLD); light(n, np.where(ins & m | (r > 12.6), .95, .3))
    w, h, xx, yy, e = grid("heap"); g = np.random.RandomState(64); put("heap", 1, GOLD); z = np.full((h, w), -1.); zz = np.zeros((h, w))
    for k in range(150):
        cx, cy, rx, ry, tl = g.rand() * w, g.rand() * h, g.uniform(4, 6.5), g.uniform(2.2, 6), g.rand() * math.pi; sh = g.uniform(-.8, .8)
        dx, dy = (xx - cx + w / 2) % w - w / 2, (yy - cy + h / 2) % h - h / 2; a, b = dx * math.cos(tl) + dy * math.sin(tl), -dx * math.sin(tl) + dy * math.cos(tl); r = np.hypot(a / rx, b / ry); ins = r < 1; zz[ins] = np.where(r > .8, np.where(dy > 0, 1.4, 5.8), np.where(r > .62, 2.2, 3.7 - .16 * dy + sh))[ins]
    put("heap", zz, GOLD)
    for k in range(9): a, b = g.randint(2, 60), g.randint(2, 60); c = [(0xC01828, 0xFF7070), (0x108850, 0x80FFB0), (0x1848B0, 0x88C0FF)][k % 3]; P[64 + b:64 + b + 3, 80 + a:80 + a + 3, :3] = H(c[0]); P[64 + b, 80 + a, :3] = H(c[1])
    light("heap", zz / 7)
    w, h, xx, yy, e = grid("band"); v = np.where((yy == 0) | (yy == 15), .6, np.where((yy == 1) | (yy == 14), 5.6, np.where((yy == 2) | (yy == 13), 1.6, 3.2))); u = xx % 16 - 7.5; q = yy - 7.5; v = np.where((np.abs(np.abs(u) - np.abs(q) * .8 - 3.4) < .8) & (np.abs(q) < 5), 5.4, v); put("band", v, GOLD); dd = np.abs(u) + np.abs(q); put("band", 4 - dd * .8 + (u < 0), (0x4A0408, 0x8A0C14, 0xC82020, 0xFF5A3C, 0xFFB090), dd < 3.6); light("band", .7)
    for n, r in (("ruby", (0x4A0408, 0x8E0C16, 0xD02028, 0xFF6A58, 0xFFD0C0)), ("emerald", (0x06361E, 0x0C6638, 0x18A058, 0x60E898, 0xD8FFE8)), ("sapphire", (0x0A1850, 0x143490, 0x2C64D8, 0x7CB0FF, 0xE0F0FF))):
        w, h, xx, yy, e = grid(n); put(n, np.where(e < 1, .4, np.where(e < 4, 1.6 + (yy < xx) * -.6 + (yy + xx < 15) * 1.6, 2.4 + (xx + yy < 13) * 1.4)), r); light(n, .8)
    # eyes: a slit in burning amber; a hollow one
    w, h, xx, yy, e = grid("eye"); a = np.abs(xx - 7.5); put("eye", 4.6 - a * .42 - np.abs(yy - 7.5) * .16, EMBER); put("eye", 0, HORN, a < 1.5 - np.abs(yy - 7.5) * .12); P[116:119, 212:214, :3] = 255; light("eye", 1)
    w, h, xx, yy, e = grid("slit"); put("slit", 3.8 - .12 * np.hypot(xx - 7.5, yy - 7.5) ** 1.5, (0x080404, 0x120806, 0x1E0E08, 0x100806)); light("slit", .1)
    w, h, xx, yy, e = grid("mouth"); put("mouth", 1.6 + (blobs(w, h, 10, 71) - .5) * 1.4 + (yy % 7 == 0) * -.9 + (yy % 7 == 2) * .6, FLESH); light("mouth", .3)
    w, h, xx, yy, e = grid("coal"); d, who = shards(w, h, 11, 72); g = np.random.RandomState(73); v = 1.4 + g.rand(11)[who] * 1.9 + (blobs(w, h, 6, 74) - .5) * 1.4 + (d > 5) * .5; put("coal", v, COAL); heat = blobs(w, h, 16, 75); put("coal", np.where(d < .9, 4.6, np.where(d < 1.7, 3, 1.2)) + heat - .6, EMBER, d < 2.4 + heat); light("coal", np.where(d < 2, 1, .15))
    w, h, xx, yy, e = grid("ember"); b = blobs(w, h, 16, 76); put("ember", 1.2 + 4 * b, EMBER); light("ember", .3 + .7 * b)
    # ground
    w, h, xx, yy, e = grid("stone"); d, who = shards(w, h, 8, 81); g = np.random.RandomState(82); put("stone", np.where(d < 1, .5, 2.2 + g.rand(8)[who] * 1.4 + (blobs(w, h, 6, 83) - .5) * 1.8), STONE); light("stone", .3)
    w, h, xx, yy, e = grid("earth"); put("earth", 2.6 + (blobs(w, h, 8, 84) - .5) * 2.8 - (yy > 34) * .8, EARTH); put("earth", 3 + (yy % 3 == 0), STONE, blobs(w, h, 5, 85) > .82); light("earth", .3)
    w, h, xx, yy, e = grid("grass"); g = np.random.RandomState(86); put("grass", 2.7 + (blobs(w, h, 8, 87) - .5) * 1.6 + (g.rand(h, w) - .5) * 1.5, GRASS); light("grass", .3)
    w, h, xx, yy, e = grid("blade"); put("blade", 1.2 + 3.6 * (1 - yy / 63) + (np.abs(xx - 7.5) < 1) * .9, GRASS); light("blade", .5)
    # tongues of flame (height maps, root at the bottom), a billow of smoke
    for n, seed, bend in (("flame", 91, 1.), ("flame2", 95, -.7)):
        w, h, xx, yy, e = grid(n); y = 1 - yy / 63.; o = np.zeros((h, w))
        for cx, hi, wd, bn in ((32, .97, 15, 4), (19, .62, 10, -5), (46, .72, 10, 6)): f = np.clip(y / hi, 0, 1); half = wd * np.clip((1 - f) ** .75 * (.62 + 1.7 * f * (1 - f)) * 1.25, 0, 2); mid = cx + bend * bn * np.sin(f * 3.4) + 2.2 * np.sin(f * 9 + seed) * f; k = 1 - np.abs(xx - mid) / np.maximum(half, .01); o = np.maximum(o, np.clip(k, 0, 1) ** .7 * (1.05 - .55 * f) * (y < hi))
        o *= .80 + .4 * (blobs(w, h, 12, seed) - .3); o *= np.clip(y * 12 + .1, 0, 1); o *= np.clip(e / 3., 0, 1); light(n, o)
    w, h, xx, yy, e = grid("smoke"); g = np.random.RandomState(97); o = np.zeros((h, w))                       # a billow: round lumps, the middle ones nearest, so that it thins from its rim inward
    for k in range(22): a, d = k * 2.4 + g.uniform(-.5, .5), 20 * (k / 22.) ** .5 * g.uniform(.75, 1.05); r = g.uniform(8, 13) if d > 9 else 14; q = np.hypot(xx - 31.5 - np.cos(a) * d, yy - 31.5 - np.sin(a) * d) / r; o = np.maximum(o, np.sqrt(np.clip(1 - q * q, 0, 1)) * (1.0 - d / 46.))
    for _ in range(2): o = (o + np.roll(o, 1, 0) + np.roll(o, 1, 1) + np.roll(o, -1, 0) + np.roll(o, -1, 1)) / 5
    light("smoke", o * np.clip(e / 5., 0, 1))
    x, y = 0, 144; w, h = 144, 48; yy, xx = np.mgrid[0:h, 0:w]; o = np.zeros((h, w)); g = np.random.RandomState(98)          # a sheet of driven air: long bent threads that swell and thin out; it stands where the pictures of stone and turf lie on the other sheet
    for k in range(15): c = g.uniform(4, 44); a = g.uniform(-10, 100); l = g.uniform(45, 110); t = np.clip((xx - a) / l, 0, 1); m = c + 4 * np.sin(xx * .045 + k); q = np.abs(yy - m) / (g.uniform(2.2, 5.5) * np.sin(np.pi * t) + 1e-3); o = np.maximum(o, np.clip(1 - q, 0, 1) ** .8 * (.55 + .45 * np.sin(np.pi * t)))
    o = np.maximum(o, .72 * np.sin(np.pi * (yy + .5) / h) ** .6 * (.8 + .2 * np.sin(xx * .09 + yy * .3))); S[y:y + h, x:x + w] = np.clip(o * np.clip(np.minimum(yy, h - 1 - yy) / 4., 0, 1), 0, 1)
    P[P[..., 3] == 0] = (60, 40, 30, 255)
    Image.fromarray(P).save(OUT + "/magic_kit_dragona.png"); W = np.full((256, 256, 4), 255, np.uint8); W[..., 3] = np.round(S * 255); Image.fromarray(W).save(OUT + "/magic_sign_dragona.png")

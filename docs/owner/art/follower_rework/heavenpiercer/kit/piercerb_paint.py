"""Paints magic_kit_piercerb.png (256 x 256, pixel art, the solid things of the Heavenpiercer's second eleven attacks: feathers, sky, stained glass, rock, gold, banner) and magic_sign_piercerb.png (the sigil of Hail of Panes, white on clear).
  python3 piercerb_paint.py <folder>"""
import math, sys
import numpy as np
from PIL import Image, ImageDraw
AT = {"sky": (0, 0, 64, 64), "night": (64, 0, 48, 48), "rock": (112, 0, 48, 48), "snow": (160, 0, 32, 32), "gold": (192, 0, 32, 32), "engr": (224, 0, 32, 32), "bark": (160, 32, 32, 32), "leather": (192, 32, 32, 16), "steel": (192, 48, 32, 16), "shell": (224, 32, 32, 32), "rim": (64, 48, 48, 16), "lead": (112, 48, 48, 16),
      "fbar": (0, 64, 16, 64), "fdark": (16, 64, 16, 64), "fgold": (32, 64, 16, 64), "fdawn": (48, 64, 16, 64), "cbar": (64, 64, 16, 32), "cgold": (64, 96, 16, 32), "cdawn": (80, 64, 16, 32), "ccream": (80, 96, 16, 32), "quill": (96, 64, 16, 64),
      "plum": (112, 64, 32, 32), "plumg": (112, 96, 32, 32), "plumd": (144, 64, 32, 32), "plumw": (144, 96, 32, 32), "beak": (176, 64, 24, 24), "foot": (176, 88, 24, 20), "horn": (176, 108, 24, 20), "eye": (200, 64, 16, 16), "eyef": (200, 80, 16, 16), "maw": (200, 96, 16, 16), "straw": (200, 112, 24, 16),
      "banner": (0, 128, 96, 48), "blue": (96, 128, 48, 48), "amber": (144, 128, 48, 48), "yolk": (192, 128, 32, 32), "sun": (224, 128, 32, 32), "window": (0, 176, 80, 80), "white": (80, 176, 48, 48), "edge": (80, 224, 48, 16), "turf": (128, 176, 32, 32), "soil": (160, 176, 32, 32), "cloth": (192, 160, 32, 32), "silver": (224, 160, 32, 32), "glint": (80, 240, 48, 16)}
H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), float)
GOLD = (0x3A2008, 0x6B3F10, 0x9A651C, 0xC6902C, 0xE6B845, 0xFBDC7C, 0xFFF4C4); BROWN = (0x24140A, 0x3E2412, 0x5E3A1C, 0x86572A, 0xB07E40, 0xD6A95E, 0xF0D290); SKY = (0x0F3E9C, 0x1B5CC4, 0x2F80E2, 0x54A4F4, 0x8CCBFF, 0xC8E8FF, 0xFFFFFF)
ROCK = (0x2A2C38, 0x40444F, 0x5A5F6B, 0x777C87, 0x979BA3, 0xB7B9BD); SNOW = (0x8FA9D0, 0xB9CEE8, 0xDCE8F6, 0xF3F8FE, 0xFFFFFF); DAWN = (0x5A1238, 0x9C2140, 0xDC4438, 0xFF7A34, 0xFFB04A, 0xFFDE8C, 0xFFF8DC); NIGHT = (0x070818, 0x0D1030, 0x171A4A, 0x262A6E, 0x3E4298)
AMBER = (0x7A3408, 0xB45C0E, 0xE08A1C, 0xF8B436, 0xFFD66A, 0xFFF0B4); LEAD = (0x14161E, 0x232733, 0x373D4B, 0x545C6C, 0x7C8698); STEEL = (0x2A3040, 0x525C70, 0x8590A4, 0xB6C0CE, 0xE4EAF2, 0xFFFFFF); RED = (0x3E0610, 0x6C0C1A, 0x9C1626, 0xC82634, 0xE84C4C)
def blobs(w, h, size, seed):
    g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
    while s >= 2:
        a = g.rand(max(1, round(h / s)), max(1, round(w / s))); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
        o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .55; s //= 2
    o -= o.min(); return o / o.max()
def clouds(w, h, seed):
    """fair-weather clouds: heaps with a flat, shaded foot. 0 = blue, up to 1 = lit top"""
    g = np.random.RandomState(seed); im = np.zeros((h, w)); yy, xx = np.mgrid[0:h, 0:w]
    for i in range(max(4, w * h // 420)):
        cx, cy, s = g.uniform(0, w), g.uniform(0, h), g.uniform(.6, 1.25)
        for j in range(6):
            x, r = cx + (j - 2.5) * 2.5 * s, (2.0 + 2.8 * math.sin((j + .7) / 6 * math.pi) * g.uniform(.8, 1.1)) * s
            dx = (xx - x + w / 2) % w - w / 2; dy = (yy - cy + r * .35 + h / 2) % h - h / 2; d = np.hypot(dx, dy) / r; on = (d < 1) & ((yy - cy + h / 2) % h - h / 2 < 1.6 * s)
            im = np.where(on, np.maximum(im, np.where(dy < -.1 * r, 1., np.where(dy < .55 * r, .8, .6))), im)
    return im
if __name__ == "__main__":
    P = np.zeros((256, 256, 4)); 
    def grid(n): x, y, w, h = AT[n]; yy, xx = np.mgrid[0:h, 0:w]; return w, h, xx, yy, np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    def put(n, v, ramp, on=None, a=255):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); v = r[np.clip(np.round(np.broadcast_to(v, (h, w))).astype(int), 0, len(ramp) - 1)]; on = np.ones((h, w), bool) if on is None else np.broadcast_to(on, (h, w)); P[y:y + h, x:x + w][on, :3] = v[on]; P[y:y + h, x:x + w][on, 3] = a
    def noisy(n, ramp, mid, s, big=12, amp=2.4, fine=1.2): w, h, *_ = grid(n); put(n, mid + (blobs(w, h, big, s) - .5) * amp + (blobs(w, h, 4, s + 1) - .5) * fine, ramp)
    # ---- the sky with clouds, and glass
    w, h, xx, yy, e = grid("sky"); c = clouds(w, h, 4); put("sky", 1.6 + (blobs(w, h, 24, 2) - .5) * 1.7 + yy / h * .8, SKY); put("sky", 6, SKY, c > .9); put("sky", 5.2, SKY, (c > .7) & (c < .9)); put("sky", 4.2, SKY, (c > .5) & (c < .7))
    for n, ramp, s in (("blue", SKY, 5), ("amber", AMBER, 15), ("white", SNOW, 25)):
        w, h, xx, yy, e = grid(n); c = clouds(w, h, s); L = len(ramp) - 1; put(n, L * .30 + (blobs(w, h, 20, s) - .5) * 2.2, ramp); put(n, L * .95, ramp, c > .9); put(n, L * .75, ramp, (c > .55) & (c < .9)); q = (xx + yy) % 48; put(n, L, ramp, (q == 9) | ((q > 12) & (q < 15))); put(n, 0, LEAD, e < 2); put(n, 3, LEAD, e == 0)
    w, h, xx, yy, e = grid("night"); put("night", 1.2 + (blobs(w, h, 24, 7) - .5) * 3.4, NIGHT); g = np.random.RandomState(5)
    for i in range(46): x, y = g.randint(1, w - 1), g.randint(1, h - 1); P[y, 64 + x, :3] = H((0xFFFFFF, 0xBFD6FF, 0xFFE9B0)[i % 3]) * (1 if i % 4 else .75)
    for x, y in ((9, 12), (33, 30), (38, 8)): P[y, 64 + x - 1:64 + x + 2, :3] = 255; P[y - 1:y + 2, 64 + x, :3] = 255
    # ---- rock, snow, metal, wood
    w, h, xx, yy, e = grid("rock"); v = 2.5 + (blobs(w, h, 14, 11) - .5) * 2.4 + (blobs(w, h, 5, 12) - .5) * 1.4; b = blobs(w, h, 18, 13); crack = np.abs(((yy + 9 * b) % 13) - 6) < .7; v = np.where(crack, .4, np.where(np.roll(crack, 1, 0), v + 1.3, v)); put("rock", v, ROCK)
    noisy("snow", SNOW, 2.7, 21, 14, 2.6, .8); noisy("gold", GOLD, 3.8, 31, 12, 2.4, 1.4); noisy("soil", BROWN, 1.9, 33, 8, 2.4, 2.4); noisy("steel", STEEL, 3.2, 35, 16, 1.6, .6); w, h, xx, yy, e = grid("steel"); put("steel", 5, STEEL, yy == 4); put("steel", 1, STEEL, yy > 12); noisy("silver", STEEL, 3.4, 36, 10, 2.6, 1.); noisy("cloth", RED, 2.7, 37, 12, 1.8, .8); noisy("leather", RED, 1.9, 38, 10, 1.8, 1.2); w, h, xx, yy, e = grid("leather"); put("leather", 4.5, GOLD, ((yy == 2) | (yy == 13)) & (xx % 4 < 2))
    w, h, xx, yy, e = grid("turf"); GREEN = (0x23420F, 0x356318, 0x4C8424, 0x6BA534, 0x95C850); put("turf", 1.9 + (blobs(w, h, 5, 39) - .5) * 4.4 + (xx * 7 + yy * 3) % 5 * .2, GREEN)
    w, h, xx, yy, e = grid("engr"); put("engr", 3.8 + (blobs(w, h, 10, 41) - .5) * 1.6, GOLD); q = np.minimum(np.abs(xx - 15.5), np.abs(yy - 15.5)); d = np.abs(xx - 15.5) + np.abs(yy - 15.5); ln = (np.abs(d - 13) < .9) | (np.abs(d - 7) < .9) | (e == 1); put("engr", 1, GOLD, ln); put("engr", 6, GOLD, np.roll(ln, 1, 0) & ~ln); put("engr", 5.6, GOLD, d < 4)
    w, h, xx, yy, e = grid("bark"); put("bark", 2.6 + np.sin(yy * 1.3 + 7 * blobs(w, h, 14, 43)) * 1.3 + (blobs(w, h, 4, 44) - .5) * 1.6, BROWN)
    w, h, xx, yy, e = grid("straw"); put("straw", 4.4 + np.sin(yy * 2.1 + 5 * blobs(w, h, 10, 46)) * 1.4, BROWN)
    w, h, xx, yy, e = grid("rim"); put("rim", 3.8 + (blobs(w, h, 8, 47) - .5) * 1.2, GOLD); put("rim", 1, GOLD, (yy == 3) | (yy == 12)); put("rim", 6, GOLD, (yy == 0) | (yy == 4)); k = np.abs((xx % 12) - 5.5) + np.abs(yy - 7.5); put("rim", 1.2, GOLD, np.abs(k - 3.6) < .7); put("rim", 6, GOLD, k < 1.6); put("rim", .8, GOLD, yy == 15)
    w, h, xx, yy, e = grid("lead"); put("lead", 2 + (blobs(w, h, 6, 49) - .5) * 1.5, LEAD); put("lead", 4, LEAD, yy == 4); put("lead", 0, LEAD, yy > 13)
    w, h, xx, yy, e = grid("edge"); put("edge", 3.6 + (blobs(w, h, 8, 50) - .5) * 1.6 + (yy < 3) * 2, SKY); put("edge", 5.6, SKY, np.abs(yy - 5) < 1)
    # the shell of the sun egg: pale gold with a sun of rays and speckles; the yolk, the sun
    w, h, xx, yy, e = grid("shell"); put("shell", 4.7 + (blobs(w, h, 12, 51) - .5) * 1.5, GOLD); put("shell", 2.4, GOLD, blobs(w, h, 4, 52) > .82); a, r = np.arctan2(yy - 16, xx - 16), np.hypot(xx - 16, yy - 16); put("shell", 6, GOLD, (r > 6) & (r < 13) & (np.cos(a * 8) > .75)); put("shell", 2.6, GOLD, np.abs(r - 5) < .7)
    FIRE = (0xA82806, 0xE0540A, 0xFF8A16, 0xFFB62E, 0xFFDC5C, 0xFFF6B4); w, h, xx, yy, e = grid("sun"); b = blobs(w, h, 9, 54); put("sun", .4 + 5 * np.abs(np.sin(b * 6.5)) , FIRE); noisy("yolk", FIRE, 3.9, 56, 12, 2.6, .8)
    # ---- feathers: a whole one in each cell, root below, tip above
    def quill_(n, ramp, bars, tip, body, seed, blunt=.86, wide=7.3, edge=None, shaft=None, fan=2.2):
        w, h, xx, yy, e = grid(n); v = 1 - (yy + .5) / h; u = (xx - 7.5); prof = wide * np.minimum(1, .28 + np.clip(v / .22, 0, 1) ** .7 * .72) * np.where(v > blunt, np.sqrt(np.clip(1 - ((v - blunt) / (1 - blunt)) ** 2, 0, 1)), 1); prof = np.where(u < 0, prof * .86, prof); g = np.random.RandomState(seed)
        for i in range(5): at, s = g.uniform(.3, .85), g.choice((-1, 1)); prof = np.where((np.sign(u) == s) & (np.abs(v - at - np.abs(u) * .006) < .012), prof * .55, prof)
        on = np.abs(u) <= prof; s_ = v * bars - np.abs(u) * fan / h * bars * .55; val = body + (blobs(w, h, 5, seed) - .5) * 1.0
        if bars: val = np.where((s_ % 1) < .42, val - 2.3, val)
        val = np.where(v > .80 + np.abs(u) * .004, val + tip, val); barb = ((yy + np.abs(u) * 1.0).astype(int) % 3 == 0); val = val - barb * .45; val = np.where(np.abs(u) > prof - 1.0, val + (edge if edge is not None else -1.0), val); put(n, val, ramp, on)
        sh = (np.abs(u) < .8) & (v < .93); put(n, shaft if shaft is not None else len(ramp) - 1, ramp, sh & on); put(n, 1, ramp, (np.abs(u - 1.0) < .5) & (v < .9) & on)
    quill_("fbar", BROWN, 6.5, -2.4, 4.8, 61); quill_("fdark", BROWN, 5.5, -2., 3.4, 63); quill_("fgold", GOLD, 5, 1.2, 4.2, 65, edge=.8); quill_("fdawn", DAWN, 0, 0, 3, 67, edge=2.4)
    x, y, w, h = AT["fdawn"]; yy, xx = np.mgrid[0:h, 0:w]; v = 1 - yy / h; u = np.abs(xx - 7.5); r = np.array([H(c) for c in DAWN]); val = 5.2 - 4.4 * v ** 1.1 + (u > 5) * 2.0 + (blobs(w, h, 6, 68) - .5) - ((v * 7 - u * .12) % 1 < .3) * .9; keep = u >= .8; P[y:y + h, x:x + w][keep, :3] = r[np.clip(np.round(val), 0, 6).astype(int)][keep]
    quill_("cbar", BROWN, 2.4, 1.4, 4.4, 71, .62, edge=1.2, shaft=5); quill_("cgold", GOLD, 2, 1.6, 4.0, 73, .62, edge=1.2, shaft=5); quill_("cdawn", DAWN, 0, 1.6, 2.6, 75, .62, edge=2.2, shaft=4); quill_("ccream", (0x8A6A3C, 0xB89660, 0xDCC292, 0xF2E2BE, 0xFFF6E0, 0xFFFFFF), 2, 1.4, 3.4, 77, .62, edge=.8, shaft=3)
    quill_("quill", FIRE, 7, 1.5, 3.4, 79, .7, 6.2, edge=1.6)
    for n, ramp, s, base in (("plum", BROWN, 81, 3.6), ("plumg", GOLD, 83, 4.0), ("plumd", DAWN, 85, 3.4), ("plumw", (0xA88850, 0xCDB27E, 0xE8D4A8, 0xF8EBCB, 0xFFF9E8, 0xFFFFFF), 87, 3.0)):      # small overlapping feathers in rows, each with a dark foot and a bright lip
        w, h, xx, yy, e = grid(n); row = yy // 5; fx = (xx + (row % 2) * 4) % 8 - 3.5; fy = yy % 5; lip = fy >= 4 - np.abs(fx) * .75; g = np.random.RandomState(s).rand(8, 5); val = base + (g[row % 8, ((xx + (row % 2) * 4) // 8) % 5] - .5) * 1.4 + fy * .25; val = np.where(np.abs(np.abs(fx) * .75 + fy - 4) < .5, val + 1.6, np.where(np.abs(np.abs(fx) * .75 + fy - 5.2) < .7, val - 2.0, val)); val = np.where((np.abs(fx) < .6) & (fy < 3), val - 1.0, val); put(n, val, ramp)
    w, h, xx, yy, e = grid("beak"); put("beak", 4.8 - yy / h * 1.6 + (blobs(w, h, 6, 91) - .5) * 1.0, GOLD); put("beak", 1.0 + (blobs(w, h, 6, 92) - .5), LEAD, yy > 17); put("beak", 2.6, LEAD, yy == 17)      # yellow at the root, dark horn at the hook
    w, h, xx, yy, e = grid("foot"); put("foot", 4.3 - ((yy % 4) == 3) * 2 - (((xx + yy // 4 * 3) % 6) == 0) * 1.4, GOLD); w, h, xx, yy, e = grid("horn"); put("horn", 1.2 + (xx > 14) * 1.2 + (blobs(w, h, 6, 94) - .5), LEAD)
    for n, R0 in (("eye", 0), ("eyef", 1)):
        w, h, xx, yy, e = grid(n); r = np.hypot(xx - 7.5, yy - 7.5); put(n, .2, LEAD, r < 7.9); put(n, 4.9 - (yy < 6) * 1., GOLD if not R0 else FIRE, r < 6.2); put(n, 5 if R0 else 6, FIRE if R0 else GOLD, (r < 6.2) & (yy > 9)); put(n, 0, LEAD, r < 3.0); put(n, 5, STEEL, (np.abs(xx - 5.5) < 1.1) & (np.abs(yy - 5) < 1.1))
    noisy("maw", (0x3A0610, 0x74121C, 0xB02A30, 0xDC5A50), 1.4, 96, 8, 1.6, .6)
    # ---- the banner: hoist on the left, red and white, a gold sun-eagle, a gold fringe, swallow tails on the right
    w, h, xx, yy, e = grid("banner"); k = 6; im = Image.new("L", (w * k, h * k)); D = ImageDraw.Draw(im); fold = np.sin(xx * .35) * .5 + (blobs(w, h, 12, 97) - .5) * .9; tail = np.abs(yy - 23.5) > (xx - 62) * .72
    put("banner", 2.7 + fold, RED); mid = np.abs(yy - 23.5) < 10.5; put("banner", 3.1 + fold, (0x9C8C84, 0xC6B8AC, 0xE6DCD0, 0xFAF4EA, 0xFFFFFF), mid); put("banner", 4.6, GOLD, np.abs(np.abs(yy - 23.5) - 11) < 1.1)
    cx, cy = 27 * k, 23.5 * k; D.polygon([(cx, cy - 8 * k), (cx + 2.2 * k, cy - 3 * k), (cx + 13 * k, cy - 8 * k), (cx + 12 * k, cy - 3 * k), (cx + 9 * k, cy + 1 * k), (cx + 3 * k, cy + 3 * k), (cx + 4 * k, cy + 9 * k), (cx, cy + 6.5 * k), (cx - 4 * k, cy + 9 * k), (cx - 3 * k, cy + 3 * k), (cx - 9 * k, cy + 1 * k), (cx - 12 * k, cy - 3 * k), (cx - 13 * k, cy - 8 * k), (cx - 2.2 * k, cy - 3 * k)], fill=255)
    m = np.asarray(im.resize((w, h), Image.BOX)) / 255.; put("banner", .8, GOLD, m > .25); put("banner", 3.6 - (yy > 24) * .8, GOLD, m > .7); fr = (np.abs(yy - 23.5) > 21.5) | (np.abs(np.abs(yy - 23.5) - (xx - 62) * .72) < 2.6) & (xx > 60) | (xx > 93); put("banner", 4.2 + (xx + yy) % 3 * .8, GOLD, fr); gone = ~tail | ((xx % 3 == 0) & (np.abs(yy - 23.5) > 22.9)); x, y = AT["banner"][:2]; P[y:y + h, x:x + w][gone, 3] = 0
    # ---- the window of heaven: eight petals and a sun in the middle, glass in blues and gold, lead between
    w, h, xx, yy, e = grid("window"); X, Y = xx - 39.5, yy - 39.5; r, a = np.hypot(X, Y) / 39.5, np.arctan2(Y, X); c = clouds(w, h, 9); b = blobs(w, h, 12, 98)
    put("window", 1.4 + (b - .5) * 2.2, SKY); put("window", 5.8, SKY, c > .9); put("window", 4.6, SKY, (c > .55) & (c < .9)); s = (a / math.tau * 8) % 1; petal = (r > .30) & (r < .64) & (np.abs(s - .5) < .42 * np.sin(np.clip((r - .30) / .34, 0, 1) * math.pi) ** .5); put("window", 2.6 + (b - .5) * 2.6, AMBER, petal); put("window", 2.4 + (b - .5) * 2, RED, (r > .70) & (np.abs(((a / math.tau * 16) % 1) - .5) < .22) & (r < .84)); put("window", 4.4 - r * 6 + (b - .5), AMBER, r < .24)
    ln = (np.abs(r - .27) < .025) | (np.abs(r - .67) < .02) | (r > .955) | ((np.abs(s - .5) > .47) & (r > .27)) | (np.abs(np.abs(s - .5) - .42 * np.sin(np.clip((r - .30) / .34, 0, 1) * math.pi) ** .5) < .05) & (r > .30) & (r < .64); put("window", 1 + (Y + X < 0) * 1.6, LEAD, ln)
    w, h, xx, yy, e = grid("glint"); put("glint", 6, SKY)
    # the clear pixels take their neighbours' colour, or smoothing draws a dark line round every feather
    A = P[..., 3] > 0; C = P[..., :3].copy(); full = A.copy()
    for _ in range(6):
        n = np.zeros(C.shape); k = np.zeros(A.shape)
        for dy, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)): f = np.roll(full, (dy, dx), (0, 1)); n += np.roll(C, (dy, dx), (0, 1)) * f[..., None]; k += f
        new = ~full & (k > 0); C[new] = n[new] / k[new][:, None]; full |= new
    P[..., :3] = C; Image.fromarray(P.clip(0, 255).astype(np.uint8)).save(sys.argv[1] + "/magic_kit_piercerb.png")
    # ---------------------------------------------------------------- the sigil: heaven as a rose window, drawn as a line drawing: outer ring of feathers, a band of arrow notches, an eagle with the sun behind it
    N = 1024; im = Image.new("L", (N, N)); D = ImageDraw.Draw(im); c = N / 2; p = lambda r, a: (c + math.cos(a) * r * c, c + math.sin(a) * r * c); T = math.tau
    def ring(r, w): D.ellipse([c - r * c, c - r * c, c + r * c, c + r * c], outline=255, width=w)
    ring(.985, 8); ring(.955, 4); ring(.82, 6); ring(.79, 4); ring(.605, 7); ring(.575, 4)
    for i in range(24):                                                      # feathers between the outer rings
        a = T * i / 24; P0, P1 = p(.835, a), p(.945, a + .13); D.line([P0, P1], fill=255, width=4); D.line([P0, p(.90, a + .02), P1], fill=255, width=4); D.line([P0, p(.86, a + .11), P1], fill=255, width=4)
    for i in range(16):                                                      # the script: arrows, eyes, chevrons, three strokes
        a = T * i / 16; k = i % 4; q = lambda r, d: p(r, a + d)
        if k == 0: D.line([q(.625, 0), q(.775, 0)], fill=255, width=5); D.line([q(.735, -.05), q(.775, 0), q(.735, .05)], fill=255, width=5); D.line([q(.64, -.04), q(.665, 0), q(.64, .04)], fill=255, width=5)
        elif k == 1: D.line([q(.70, -.11), q(.745, 0), q(.70, .11), q(.655, 0), q(.70, -.11)], fill=255, width=5); x, y = q(.70, 0); D.ellipse([x - 9, y - 9, x + 9, y + 9], fill=255)
        elif k == 2: [D.line([q(.64 + d, -.09), q(.69 + d, 0), q(.64 + d, .09)], fill=255, width=5) for d in (0, .035, .07)]
        else: [D.line([q(.64, d), q(.76 - abs(d) * .5, d)], fill=255, width=5) for d in (-.07, 0, .07)]
    for i in range(32): a = T * i / 32; D.line([p(.44 if i % 2 else .40, a), p(.55, a)], fill=255, width=6 if i % 2 == 0 else 3)
    E = lambda x, y: (c + x * c, c - y * c)
    for s in (1, -1):                                                        # the eagle: wings of five feathers, body, tail, hooked head
        D.line([E(.02 * s, .10), E(.14 * s, .20), E(.30 * s, .27), E(.37 * s, .20)], fill=255, width=9)
        for j in range(5): x = .37 - .065 * j; D.line([E(x * s, .21 + .02 * j - .02 * j * j * .4), E((x + .02 - .012 * j) * s, -.10 + .012 * j), E((x - .045) * s, -.02 + .01 * j)], fill=255, width=6)
        D.line([E(.07 * s, .10), E(.08 * s, -.08), E(.03 * s, -.18)], fill=255, width=6); D.line([E(.03 * s, -.18), E(.10 * s, -.34), E(.0, -.30)], fill=255, width=6)
    D.line([E(-.05, .12), E(-.05, .24), E(.0, .30), E(.07, .28), E(.12, .22), E(.05, .22), E(.05, .12)], fill=255, width=7); x, y = E(.02, .255); D.ellipse([x - 8, y - 8, x + 8, y + 8], fill=255)
    im = im.resize((256, 256), Image.LANCZOS); o = Image.new("RGBA", (256, 256), (255, 255, 255, 0)); o.putalpha(im.point(lambda v: min(255, int(v * 1.5)))); o.save(sys.argv[1] + "/magic_sign_piercerb.png")

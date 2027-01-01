"""Paints the two pictures of the Emberwing Knight's attacks: the sheet of their solid things (magic_kit_emberwing.png, 256 x 256, pixel art) and their casting sigil (magic_sign_emberwing.png, white on clear).
  python3 paint_kit.py <folder of the two pictures>"""
import math, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"feather": (0, 0, 39, 156), "covert": (40, 0, 39, 84), "shaft": (80, 0, 6, 156), "iron": (96, 0, 48, 48), "gold": (96, 48, 48, 48), "wrap": (144, 0, 48, 48), "gem": (144, 48, 32, 32), "steel": (192, 0, 24, 156), "edge": (216, 0, 12, 156), "glass": (96, 96, 48, 48)}
H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
FIRE = [H(c) for c in (0x1C0A10, 0x34101A, 0x5C1420, 0x8C1A1E, 0xB4261C, 0xD23C1C, 0xEC5C1E, 0xFF8426, 0xFFA832, 0xFFC850, 0xFFE28A, 0xFFF4C4)]
def feather(w, h, seed, root=.30, wide=.42):
    """one flame feather, tip up: pale at the quill, red, charred at the end with a burning rim; the barbs run up and out"""
    g = np.random.RandomState(seed); o = np.zeros((h, w, 4), np.uint8); c = (w - 1) / 2; jit = g.randint(-1, 2, (h * 2, 2)); notch = {(int(h * y), s): d for y, s, d in ((.30, 0, 1), (.44, 1, 2), (.58, 0, 2), (.70, 1, 1), (.80, 0, 2), (.87, 1, 2))}; keep = np.zeros((h, w), bool); idx = np.zeros((h, w), int)
    for r in range(h):
        v = (r + .5) / h; half = (root + (1 - root) * math.sin(min(1, v / wide) * math.pi / 2)) * (1 if v < .62 else math.sqrt(max(0, 1 - ((v - .62) / .40) ** 2)) ** .8) * (c + .5)
        for x in range(w):
            d = abs(x - c); s = int(x > c); cut = max([k - abs(r - 1.3 * d + 6 - y) * .9 for (y, z), k in notch.items() if z == s and d > c - 2.2] + [0])
            if d > half - .15 - (cut > .4) or v < .05 and d > .6: continue
            bar = int(r - 1.1 * d) + h // 2; k = v - .045 * d / c * 2 + .035 * jit[bar % (2 * h), s]; keep[r, x] = True
            i = np.interp(k, (0, .04, .10, .17, .26, .36, .47, .58, .69, .79, 1), (10.6, 9.6, 8.5, 7.3, 6.3, 5.3, 4.4, 3.6, 2.5, 1.2, .3)); i += .8 if (bar % 3 == 0 and k < .74) else 0; i -= .9 if d < .6 and v > .2 else 0; idx[r, x] = int(round(max(0, min(11, i))))
    for r in range(h):
        for x in range(w):
            if keep[r, x]:
                rim = any(not (0 <= r + b < h and 0 <= x + a < w and keep[r + b, x + a]) for a, b in ((1, 0), (-1, 0), (0, 1))); v = (r + .5) / h; i = idx[r, x]
                if rim and v > .74: i = 9 if g.rand() < .75 else 7
                elif rim and v > .5 and g.rand() < .3: i += 1
                o[h - 1 - r, x, :3] = FIRE[min(11, i)]; o[h - 1 - r, x, 3] = 255
    for r in range(h):                                                                    # clear pixels take the colour beside them, so that no dark seam shines through
        row = o[r]; on = np.where(row[:, 3] > 0)[0]
        if len(on):
            for x in range(w):
                if row[x, 3] == 0: row[x, :3] = row[on[np.argmin(abs(on - x))], :3]
    return o
if __name__ == "__main__":
    OUT = sys.argv[1].rstrip("/"); R = np.random.RandomState(4); P = np.zeros((256, 256, 4), np.uint8)
    def put(n, a, k=3): a = np.repeat(np.repeat(a, k, 0), k, 1); x, y, w, h = AT[n]; P[y:y + h, x:x + w] = a[:h, :w]
    def ramp(idx, cols): r = np.array([[*H(c), 255] for c in cols], np.uint8); return r[np.clip(idx, 0, len(cols) - 1)]
    put("feather", feather(13, 52, 3)); put("covert", feather(13, 28, 8, .45, .3))
    v = np.linspace(1, 0, 52)[:, None].repeat(2, 1); put("shaft", ramp(np.round(np.interp(v, (0, .3, .6, .85, 1), (5, 4, 3, 1, 0))).astype(int), (0x34101A, 0x7A1C1C, 0xD05020, 0xFF9C34, 0xFFD468, 0xFFF0B8)))
    n = R.randint(1, 3, (16, 16)); n[0] = 4; n[:, 0] = 3; n[-1] = 0; n[5] = 3; n[10, 3:9] = 3; put("iron", ramp(n, (0x120D18, 0x241A2E, 0x352842, 0x4C3A5C, 0x74608A)))
    n = R.randint(1, 3, (16, 16)) + 1; n[0] = 4; n[-1] = 0; n[:, -1] = 1; n[7, 4:12] = 4; put("gold", ramp(n, (0x5A2C16, 0x8F4C1D, 0xC67A2A, 0xEDA945, 0xFFDF94)))
    yy, xx = np.mgrid[0:16, 0:16]; put("wrap", ramp(np.where((xx + yy) % 4 == 0, 0, np.where((xx + yy) % 4 == 1, 3, 1)), (0x120D18, 0x2B2032, 0x3D2E45, 0x7E4A2A)))
    yy, xx = np.mgrid[0:11, 0:11]; put("gem", ramp(np.clip(np.round(4.4 - np.hypot(xx - 3.5, yy - 3) / 1.9), 0, 4).astype(int), (0x9A1C1C, 0xC8321A, 0xF0601E, 0xFF9A34, 0xFFE09A)))
    n = np.zeros((52, 8), int) + 1; n[:, 0] = 3; n[:, 7] = 3; n[:, 3:5] = 2; n[::7, 2:6] = 0; put("steel", ramp(n, (0x1A1424, 0x2E2640, 0x4A4266, 0x7C86C8)))
    n = np.zeros((52, 4), int) + 2; n[:, 1:3] = 3; n[::5, 0] = 1; put("edge", ramp(n, (0x2038C0, 0x2C68F0, 0x50A8FF, 0xC4ECFF)))
    yy, xx = np.mgrid[0:16, 0:16]; put("glass", ramp(np.clip(np.round(4 - np.hypot(xx - 7.5, yy - 10) / 2.6), 0, 4).astype(int), (0xC8501C, 0xE87420, 0xFF9C34, 0xFFC858, 0xFFECA8)))
    Image.fromarray(P).save(OUT + "/magic_kit_emberwing.png")

    # ------------------------------------------------------------------ the sigil: a wheel of flame feathers, a band of falling embers and strokes, two open wings over a sword that points down
    K = 4; S = 256 * K; im = Image.new("L", (S, S)); d = ImageDraw.Draw(im); C = S / 2; TAU = math.tau; lw = lambda x: max(1, int(round(x * K)))
    at = lambda a, r: (C + math.sin(a) * r * C, C - math.cos(a) * r * C)
    def ring(r, w): d.ellipse([C - r * C, C - r * C, C + r * C, C + r * C], outline=255, width=lw(w))
    def path(p, w): d.line(p, fill=255, width=lw(w), joint="curve")
    ring(.985, 1.6); ring(.835, 1.3); ring(.795, 1.0); ring(.605, 1.6)
    for i in range(24):                                                                    # feathers lying round the rim, each one bent over the next
        a = TAU * i / 24; q = [at(a + .30 * f, .85 + .115 * math.sin(f * math.pi * .5)) for f in np.linspace(0, 1, 9)]; path(q, 1.3); q2 = [at(a + .30 * f, .85 + .115 * f ** 2.4) for f in np.linspace(0, 1, 9)]; path(q2, 1.0)
        for f in (.35, .55, .75): path([at(a + .30 * f, .85 + .115 * math.sin(f * math.pi * .5)), at(a + .30 * f + .02, .85 + .115 * f ** 2.4)], .7)
    def ember(a, r, s): x, y = at(a, r); u = (math.sin(a), -math.cos(a)); v = (-u[1], u[0]); p = [(x + (u[0] * h + v[0] * b) * s * C, y + (u[1] * h + v[1] * b) * s * C) for h, b in ((1.3, .1), (.5, .42), (-.2, .62), (-.8, .34), (-.95, 0), (-.8, -.34), (-.2, -.62), (.35, -.30), (1.3, .1))]; return p
    for i in range(12):
        a = TAU * (i + .5) / 12
        if i % 3 == 0: d.polygon(ember(a, .70, .062), fill=255)
        elif i % 3 == 1: path([at(a - .05, .645), at(a - .05, .755), at(a + .02, .72), at(a + .02, .66), at(a + .07, .70)], 1.5); path([at(a - .10, .70), at(a - .05, .735)], 1.2)
        else: path([at(a - .06, .75), at(a, .645), at(a + .06, .75)], 1.5); path([at(a - .035, .70), at(a + .035, .70)], 1.2); d.ellipse([at(a, .768)[0] - 3 * K / 2, at(a, .768)[1] - 3 * K / 2, at(a, .768)[0] + 3 * K / 2, at(a, .768)[1] + 3 * K / 2], fill=255)
        b = TAU * i / 12; path([at(b, .635), at(b, .765)], .9)
    XY = lambda x, y: (C + x * C, C - y * C)
    for s in (1, -1):                                                                     # the wings: seven feathers each, long ones out and down
        root = (.05 * s, .20)
        for i, (ang, l) in enumerate(((62, .50), (78, .53), (94, .53), (110, .50), (126, .44), (142, .37), (158, .29))):
            g = math.radians(ang); ux, uy = math.sin(g) * s, math.cos(g); nx, ny = -uy * s, ux * s; r0 = (root[0] + .015 * i * s, root[1] - .018 * i); up, dn = [], []
            for f in np.linspace(0, 1, 11): b = .050 * math.sin(math.pi * min(1, f * .95 + .05)) ** .7; k = .06 * f * f; up.append(XY(r0[0] + ux * l * f + nx * (b - k), r0[1] + uy * l * f + ny * (b - k))); dn.append(XY(r0[0] + ux * l * f + nx * (-b * .55 - k), r0[1] + uy * l * f + ny * (-b * .55 - k)))
            d.polygon(up + dn[::-1], fill=0); path(up, 1.4); path(dn, 1.2); path([XY(r0[0] + ux * l * f - nx * .06 * f * f, r0[1] + uy * l * f - ny * .06 * f * f) for f in np.linspace(.1, .92, 7)], .8)
    p = [XY(*q) for q in ((0, -.55), (.045, -.40), (.035, .08), (-.035, .08), (-.045, -.40), (0, -.55))]; d.polygon(p, fill=255); path([XY(-.15, .15), XY(-.09, .095), XY(.09, .095), XY(.15, .15)], 2.4); path([XY(0, .1), XY(0, .32)], 2.2); d.polygon(ember(0, .40, .085), fill=255)
    for s in (1, -1):
        for x, y, z in ((.16, -.33, .045), (.27, -.22, .034), (.12, -.47, .030), (.10, .47, .028), (.22, .42, .034)): q = ember(0, 0, z); d.polygon([(a + s * x * C, b - y * C) for a, b in q], fill=255)
    a = np.array(im.resize((256, 256), Image.LANCZOS), float); g = np.array(im.filter(ImageFilter.GaussianBlur(5 * K)).resize((256, 256), Image.LANCZOS), float); a = np.clip(a * 1.05 + g * .38, 0, 255).astype(np.uint8)
    o = np.zeros((256, 256, 4), np.uint8) + 255; o[..., 3] = a; Image.fromarray(o).save(OUT + "/magic_sign_emberwing.png")

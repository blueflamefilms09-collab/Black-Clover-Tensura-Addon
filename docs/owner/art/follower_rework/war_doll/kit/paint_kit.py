"""Paints the two pictures of the War-Doll Seraph's attacks: the sheet of their solid things (magic_kit_doll.png, 256 x 256, pixel art, alpha 0 = cut out) and their casting sigil (magic_sign_doll.png, white on clear, an exact technical drawing).
  python3 -B paint_kit.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"porc": (0, 0, 64, 64), "plate": (64, 0, 64, 64), "gold": (128, 0, 64, 32), "prayer": (128, 32, 64, 16), "rim": (128, 48, 64, 16), "navy": (192, 0, 32, 32), "enamel": (224, 0, 32, 32), "ice": (192, 32, 64, 32),
      "blade": (0, 64, 32, 128), "pipew": (32, 64, 32, 64), "pipeg": (64, 64, 32, 64), "stone": (96, 64, 64, 64), "dstone": (160, 64, 32, 32), "lock": (160, 96, 32, 32), "lancb": (192, 64, 32, 64), "lancg": (224, 64, 32, 64),
      "heart": (32, 128, 64, 64), "chain": (96, 128, 16, 32), "hole": (112, 128, 16, 16), "lip": (112, 144, 16, 16), "quill": (128, 128, 32, 64), "shell": (160, 128, 64, 64), "back": (224, 128, 32, 64), "rose": (0, 192, 64, 64), "panes": (64, 192, 64, 64), "steel": (96, 160, 32, 32), "spring": (128, 192, 32, 32)}
PORC = (0x6F7DAE, 0xA3B0D6, 0xCBD5EC, 0xE8EDF7, 0xF8FAFD, 0xFFFFFF); GOLD = (0x5E360B, 0x99601A, 0xD29428, 0xF3BE46, 0xFFDE7E, 0xFFF5C8); NAVY = (0x0C1236, 0x18225A, 0x26378A, 0x3C54B8, 0x6C88E2, 0xB2C6FF); ICE = (0x0F4FA8, 0x1C7FD8, 0x3CB0F4, 0x7AD6FF, 0xBDEEFF, 0xFFFFFF); STONE = (0x4A4658, 0x716C7C, 0x98929C, 0xB9B2B4, 0xD5CFCB, 0xEEE9E0); LEAD = 0x1B1B30
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); P[..., 3] = 255; H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def view(n): x, y, w, h = AT[n]; return P[y:y + h, x:x + w, :3]
    def high(n): x, y, w, h = AT[n]; return P[y:y + h, x:x + w, 3]
    def put(n, idx, ramp): view(n)[:] = np.array([H(c) for c in ramp])[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]
    def grid(n): _, _, w, h = AT[n]; return np.mgrid[0:h, 0:w]
    def blobs(n, size, seed):
        _, _, w, h = AT[n]; g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
            o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .5; s //= 2
        o -= o.min(); return o / o.max()
    ng = lambda n, y: np.array([5, 4, 4, 3, 3, 3, 3, 2, 3, 2, 2, 2, 2, 1, 2, 1])[y % 16]
    # porcelain: glazed white, soft blue shade to the foot, one thin gold seam
    y, x = grid("porc"); n = 4.3 - 1.1 * (y / 63) + (blobs("porc", 16, 3) - .5) * .9 + .8 * ((x + 2 * y) % 61 < 3); put("porc", n, PORC); w = view("porc")
    seam = (y == 31) | ((x == 40) & (y < 31)) | ((x == 17) & (y > 31)); w[seam] = H(GOLD[3]); w[np.roll(seam, 1, 0) & ~seam & (y > 1)] = H(PORC[1])
    # an armour plate: porcelain field, gold frame, navy inlay, her star
    y, x = grid("plate"); d = np.minimum(np.minimum(x, 63 - x), np.minimum(y, 63 - y)); put("plate", 4.4 - .9 * (y / 63) + (blobs("plate", 16, 5) - .5) * .8, PORC); w = view("plate"); w[d < 5] = H(NAVY[2]); w[d < 1] = H(NAVY[0]); w[(d >= 1) & (d < 4)] = H(GOLD[3]); w[(d == 1)] = H(GOLD[4]); w[d == 3] = H(GOLD[1]); r = np.hypot(x - 31.5, y - 31.5); a = np.arctan2(y - 31.5, x - 31.5); star = r < 9 + 13 * np.abs(np.cos(2 * a)) ** 9; w[star] = H(GOLD[3]); w[(r < 7) & star] = H(NAVY[2]); w[r < 4.6] = H(ICE[3]); w[r < 2] = H(ICE[5]); q = (np.abs(r - 25.5) < .8) & (d > 5); w[q] = H(GOLD[2])
    y, x = grid("gold"); put("gold", ng(0, y) + (blobs("gold", 8, 21) - .5) * 1.1, GOLD)
    # an engraved line of prayer on gold: small upright letters in navy
    y, x = grid("prayer"); put("prayer", np.array([5, 4, 1, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 1, 2, 1])[y], GOLD); w = view("prayer"); g = np.random.RandomState(4)
    for i in range(10):
        X = 2 + i * 6; w[4:12, X] = H(NAVY[1]); k = g.randint(5)
        if k != 1: w[4 + 0:5, X:X + 3] = H(NAVY[1])
        if k in (1, 2): w[8, X:X + 4] = H(NAVY[1]); w[4:9, X + 3] = H(NAVY[1])
        if k in (0, 3): w[7:12, X + 3] = H(NAVY[1]); w[11, X:X + 4] = H(NAVY[1])
        if k == 4: w[8, X:X + 3] = H(NAVY[1]); w[5, X + 3] = H(NAVY[1]); w[10:12, X + 2] = H(NAVY[1])
    y, x = grid("rim"); put("rim", np.array([5, 4, 3, 1, 3, 3, 3, 3, 3, 3, 3, 3, 1, 3, 2, 1])[y], GOLD); w = view("rim"); d = np.hypot(x % 16 - 7.5, y - 7.5); w[d < 4] = H(NAVY[0]); w[d < 3.2] = H(ICE[2]); w[d < 1.7] = H(ICE[4])
    y, x = grid("navy"); put("navy", 2.2 - .9 * (y / 31) + (blobs("navy", 8, 9) - .5) * 1.2, NAVY)
    y, x = grid("enamel"); put("enamel", 2.6 - 1.0 * (y / 31) + (blobs("enamel", 8, 19) - .5) * .8, NAVY); w = view("enamel"); d = np.minimum(np.minimum(x, 31 - x), np.minimum(y, 31 - y)); w[d < 3] = H(GOLD[3]); w[d < 1] = H(GOLD[4]); w[d == 2] = H(GOLD[1]); w[(np.abs(x - 15.5) + np.abs(y - 15.5)) < 6] = H(GOLD[4])
    y, x = grid("ice"); n = np.array((2.6, 1.6, 3.4, 1.2, 3.0, 2.0, 3.7, 1.5))[x // 8] - .8 * (y / 31) + (blobs("ice", 8, 31) - .5) * .8; n[x % 8 == 0] = 4.6; n += 1.6 * ((x + 2 * y) % 29 < 2); put("ice", n, ICE)
    # her long blade: v 0 = the point. A gold back with a ground edge, a porcelain flat with a blue hollow, an ice band, a navy foot; dark outline
    y, x = grid("blade"); n = np.where(x < 7, 0, 4.4 - .02 * (y % 41) + (blobs("blade", 16, 41) - .5) * .8); put("blade", n, PORC); w = view("blade"); g = np.array([1, 4, 5, 4, 3, 2, 1])
    for i in range(7): w[:, i] = H(GOLD[g[i]])
    w[:, 7] = H(PORC[0]); w[10:, 16:19] = H(PORC[2]); w[10:, 16] = H(PORC[1]); w[:, 27:] = H(PORC[5]); w[:, 25:27] = H(PORC[2]); w[:, 31] = H(PORC[1]); w[70:82, 8:] = H(ICE[2]); w[70, 8:] = w[81, 8:] = H(NAVY[2]); w[73:75, 8:] = H(ICE[4]); w[112:, 7:] = H(NAVY[2]); w[112, 7:] = H(GOLD[4]); w[113, 7:] = H(GOLD[2]); w[120:123, 7:] = H(GOLD[3])
    # organ pipes: v 0 = the open top, the mouth near the foot
    for nme, ramp in (("pipew", PORC), ("pipeg", GOLD)):
        y, x = grid(nme); n = np.array([2.6, 3.2, 4, 4.6, 5, 4.4, 3.8, 3.4] * 4)[x % 32] + (blobs(nme, 8, 51) - .5) * .6 - .4 * (y > 44); put(nme, n, ramp); w = view(nme); o = GOLD if nme == "pipew" else NAVY
        for k in (0, 1, 2, 30, 31, 60, 61, 62, 63): w[k] = H(o[(4, 3, 1)[k] if k < 3 else (3, 2)[k % 2]])
    y, x = grid("stone"); r_ = y // 16; off = (r_ % 2) * 11; bx = (x + off) % 32; g = np.random.RandomState(8).rand(4, 4); n = 2.4 + 1.3 * g[r_, ((x + off) // 32) % 4] + (blobs("stone", 16, 61) - .5) * 1.9; n[(y % 16 == 0) | (bx == 0)] = .2; n[(y % 16 == 1) | (bx == 1)] += 1.1; n[(y % 16 == 15)] -= 1.0; put("stone", n, STONE)
    y, x = grid("dstone"); put("dstone", 1.2 + (blobs("dstone", 8, 67) - .5) * 2.0, STONE)
    # a lock plate with its keyhole
    y, x = grid("lock"); d = np.minimum(np.minimum(x, 31 - x), np.minimum(y, 31 - y)); put("lock", 3.4 - 1.2 * (y / 31) + (blobs("lock", 8, 71) - .5) * .8, GOLD); w = view("lock"); w[d == 0] = H(GOLD[0]); w[d == 1] = H(GOLD[5]); w[d == 3] = H(GOLD[1]); k = (np.hypot(x - 15.5, y - 13) < 4.6) | ((np.abs(x - 15.5) < 2 + (y - 13) * .16) & (y > 13) & (y < 25)); w[np.roll(k, 1, 0) | np.roll(k, 1, 1) | np.roll(k, -1, 1)] = H(GOLD[5]); w[k] = H(NAVY[0])
    for cx in (6, 25):
        for cy in (6, 25): q = np.hypot(x - cx, y - cy); w[q < 2.2] = H(GOLD[1]); w[q < 1.3] = H(GOLD[5])
    # stained glass, lead between the panes
    def glass(n, sites, cols, seed, lead=1.1):
        y, x = grid(n); D = np.stack([np.hypot((x - a) * 1.0, (y - b) * .8) for a, b in sites]); o = np.argsort(D, 0); near = np.take_along_axis(D, o[:1], 0)[0]; nxt = np.take_along_axis(D, o[1:2], 0)[0]; C = np.array([H(c) for c in cols]); img = C[o[0] % len(cols)] * (.86 + .34 * blobs(n, 16, seed)[..., None]); img = np.where(((nxt - near) < lead)[..., None], H(LEAD), img); view(n)[:] = np.clip(img, 0, 255)
    B, Y, RO, SK, VI = 0x1F55E8, 0xFFB81C, 0xE83C6C, 0x54C4FF, 0x7A3CE0
    glass("lancb", [(4 + 12 * (k % 3) + 6 * (k // 3 % 2), 4 + 9 * (k // 3)) for k in range(24)], (B, SK, B, Y, RO, B, VI), 81); glass("lancg", [(4 + 12 * (k % 3) + 6 * (k // 3 % 2), 5 + 9 * (k // 3)) for k in range(24)], (Y, RO, Y, 0xFFE070, B, 0xFF8A2A, Y), 83); glass("panes", [(4 + 12 * (k % 6) + 6 * (k // 6 % 2), 4 + 11 * (k // 6)) for k in range(42)], (B, Y, RO, SK, 0xFFE070, VI, B, 0xFF8A2A), 85)
    for nme, core in (("lancb", Y), ("lancg", RO)):                 # a standing figure of wings in the middle of each light
        y, x = grid(nme); w = view(nme); r = np.hypot((x - 15.5), (y - 30) * .55); f = r < 7.5; w[f] = H(LEAD); w[r < 6.6] = H(core); w[r < 3.6] = H(0xFFF6D8)
        d = np.minimum(x, 31 - x); w[d < 2] = H(LEAD)
    y, x = grid("rose"); r = np.hypot(x - 31.5, y - 31.5); a = np.arctan2(y - 31.5, x - 31.5) / math.tau * 12 % 12; k = a.astype(int); f = np.abs(a % 1 - .5); C = np.array([H(c) for c in (B, Y, RO, SK, 0xFFE070, VI)]); w = view("rose"); w[:] = C[k % 6]; w[(r > 20)] = C[(k + 3) % 6][r > 20]; w[(r < 11)] = H(Y); w[:] = np.clip(w * (.86 + .3 * blobs("rose", 16, 87)[..., None]), 0, 255); lead = (f > .5 - .9 / np.maximum(r, 1)) | (np.abs(r - 20) < 1) | (np.abs(r - 11) < 1) | (r > 30.5); w[lead & (r > 6)] = H(LEAD); w[r < 6] = H(0xFFF6D8); w[(r >= 6) & (r < 7)] = H(LEAD)
    # the heart: ice glass with bright veins that branch
    y, x = grid("heart"); n = .1 + 2.0 * blobs("heart", 16, 91) + .7 * (x / 63 - .5); im = Image.new("L", (64, 64)); dr = ImageDraw.Draw(im); g = np.random.RandomState(12)
    def vein(px, py, a, l, w):
        while l > 0:
            qx, qy = px + math.cos(a) * 5, py + math.sin(a) * 5; dr.line((px, py, qx, qy), fill=255, width=w); px, py = qx, qy; a += g.uniform(-.5, .5); l -= 1
            if g.rand() < .3 and w > 1: vein(px, py, a + g.choice((-1, 1)) * .8, l * .6, 1)
    for a0 in range(3): vein(10 + 21 * a0, 0, 1.5 + g.uniform(-.2, .2), 12, 2)
    n[np.array(im) > 0] = 4.6; put("heart", n, ICE)
    y, x = grid("chain"); view("chain")[:] = H(GOLD[1]); A = high("chain"); A[:] = 0; yy = y % 16; r = np.hypot((x - 7.5) * 1.0, (yy - 7.5) * .62); link = (r > 2.9) & (r < 5.6); A[link] = 255; w = view("chain"); w[link & (x < 7)] = H(GOLD[4]); w[link & (x >= 7)] = H(GOLD[2]); bar = (np.abs(x - 7.5) < 1.6) & ((yy < 4) | (yy > 11)); A[bar] = 255; w[bar] = H(GOLD[3])
    view("hole")[:] = H(0x0A0D22); y, x = grid("lip"); view("lip")[:] = H(0x0A0D22); w = view("lip"); w[y > 11] = H(GOLD[4]); w[y > 13] = H(GOLD[2]); w[y < 2] = H(GOLD[1])
    # a sword feather: a porcelain vane either side of a gold quill, slits, an ice tip (v 0 = the tip); its back in periwinkle
    for nme, ramp in (("quill", PORC), ("back", (0x35437E, 0x5B6CAF, 0x8494D2, 0xA6B4E8, 0xC8D2F6, 0xE9EEFF))):
        y, x = grid(nme); d = np.abs(x - 15.5); n = 4.2 - .07 * d - 1.4 * (((y + d * .9).astype(int)) % 8 == 0) + (blobs(nme, 8, 95) - .5) * .6; n[(x < 1) | (x > 30)] = 0; put(nme, n, ramp); w = view(nme); w[(d < 2)] = H(GOLD[3]); w[(x == 14)] = H(GOLD[5]); w[(x == 17)] = H(GOLD[1]); w[(y < 14) & (d >= 2)] = np.array([H(c) for c in ICE])[np.clip(np.round(n + .2).astype(int), 1, 5)][(y < 14) & (d >= 2)] if nme == "quill" else w[(y < 14) & (d >= 2)]; w[(y >= 14) & (y < 16)] = H(NAVY[2])
    # a plate of the shell: porcelain mended with gold, a thick gold hem
    y, x = grid("shell"); d = np.minimum(np.minimum(x, 63 - x), np.minimum(y, 63 - y)); put("shell", 4.6 - 1.0 * (y / 63) + (blobs("shell", 16, 97) - .5) * .9, PORC); im = Image.new("L", (64, 64)); dr = ImageDraw.Draw(im); dr.line((6, 60, 20, 44, 17, 34, 31, 24, 40, 27, 52, 6), fill=255, width=2); dr.line((31, 24, 26, 12, 30, 4), fill=255, width=1); dr.line((20, 44, 38, 48, 58, 40), fill=255, width=1); k = np.array(im) > 0; w = view("shell"); w[np.roll(k, 1, 0)] = H(PORC[1]); w[k] = H(GOLD[3]); w[d < 5] = H(GOLD[3]); w[d == 0] = H(GOLD[1]); w[d == 1] = H(GOLD[5]); w[d == 4] = H(GOLD[1]); w[d == 5] = H(PORC[0])
    y, x = grid("steel"); put("steel", 2.4 + (blobs("steel", 8, 99) - .5) * 1.4 + (y % 8 == 0) * 1.4, (0x2A3050, 0x4A5378, 0x6E7AA2, 0x98A4C6, 0xC4CEE4, 0xF0F4FF))
    y, x = grid("spring"); put("spring", np.array([5, 4, 3, 2, 1, 0, 0, 2])[(y + x // 4) % 8], GOLD)
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_doll.png"))
    # ------------------------------------------------------------------ the sigil: a construction drawing. A double ring with ticks, a ring of prayer numbers, her six wings folded round the core with their arcs of movement
    S = 1024; c = S / 2; im = Image.new("L", (S, S)); d = ImageDraw.Draw(im); U = lambda r, a: (c + math.cos(a) * r * c, c + math.sin(a) * r * c)
    def circ(r, w, a0=0, a1=360): b = r * c; d.arc((c - b, c - b, c + b, c + b), a0, a1, fill=255, width=w)
    ln = lambda *p, w=6: d.line(p, fill=255, width=w, joint="curve")
    circ(.985, 11); circ(.90, 5); circ(.835, 5)
    for i in range(96): a = i * math.tau / 96; ln(U(.90, a), U(.965 if i % 8 == 0 else .93, a), w=8 if i % 8 == 0 else 4)
    for i in range(8):                                           # the eight blades of the halo in the outer band
        a = (i + .5) * math.tau / 8; d.polygon([U(.915, a - .10), U(.968, a - .05), U(.945, a + .13)], fill=255)
    g = np.random.RandomState(3)                                # numbers of a prayer: one to four strokes with a bar or a point
    for i in range(24):
        a = i * math.tau / 24; k = g.randint(1, 5)
        for j in range(k): b = a + (j - (k - 1) / 2) * .030; ln(U(.655, b), U(.765, b), w=7)
        if i % 3 == 0: ln(U(.785, a - .07), U(.785, a + .07), w=7)
        elif i % 3 == 1: x_, y_ = U(.79, a); d.ellipse((x_ - 8, y_ - 8, x_ + 8, y_ + 8), fill=255)
        else: ln(U(.71, a - .055), U(.71, a + .055), w=6)
    circ(.62, 7); circ(.575, 4)
    for s in (1, -1):
        for w_, (a, L) in enumerate(((-62, .50), (-14, .53), (34, .48))):      # three wings a side: an arm, a joint, five blades
            a0 = math.radians(a); rot = lambda r, b: (c + s * math.cos(b) * r * c, c + math.sin(b) * r * c); hub = rot(.21, a0); ln(rot(.10, a0), hub, w=12); d.ellipse((hub[0] - 13, hub[1] - 13, hub[0] + 13, hub[1] + 13), outline=255, width=5)
            for k in range(5):
                b = a0 + math.radians(-19 + 9.5 * k); l = L * (1 - .09 * k); d.polygon([rot(.24, b - .05), rot(l * .8, b - .065), rot(l, b), rot(.24, b + .05)], outline=255, width=5)
            d.arc((c - .555 * c, c - .555 * c, c + .555 * c, c + .555 * c), *(sorted((a - 21, a + 21)) if s > 0 else sorted((180 - a - 21, 180 - a + 21))), fill=255, width=5)
    circ(.10, 8); d.polygon([U(.075, k * math.tau / 4) for k in range(4)], fill=255); ln((c, c - .56 * c), (c, c - .12 * c), w=3); ln((c, c + .12 * c), (c, c + .56 * c), w=3)
    im = im.resize((256, 256), Image.LANCZOS); glow = im.filter(ImageFilter.GaussianBlur(2.2)); a = np.maximum(np.array(im, float), np.array(glow, float) * .5); y, x = np.mgrid[0:256, 0:256]; a[np.hypot(x - 127.5, y - 127.5) > 127.6] = 0
    # the free corners: a soft bead (0 0), a star (220 0), a dust puff (0 220), a long flow of prayer light (220 220)
    def corner(X, Y, f): yy, xx = np.mgrid[0:36, 0:36]; u, v = (xx - 17.5) / 17.5, (yy - 17.5) / 17.5; q = f(u, v) * 255; k = np.hypot(xx + X - 127.5, yy + Y - 127.5) > 128.5; a[Y:Y + 36, X:X + 36] = np.where(k, q, a[Y:Y + 36, X:X + 36])
    corner(0, 0, lambda u, v: np.clip(1.15 - np.hypot(u, v) * 1.25, 0, 1) ** .8); corner(220, 0, lambda u, v: np.clip(1.25 - (np.abs(u) ** .55 + np.abs(v) ** .55), 0, 1) ** .7)
    corner(0, 220, lambda u, v: np.clip(1.1 - np.hypot(u, v) * 1.2 - .25 * np.sin(u * 7 + 2) * np.sin(v * 6), 0, 1)); corner(220, 220, lambda u, v: np.clip(1 - np.abs(u), 0, 1) ** 1.4 * np.clip(1 - np.abs(v), 0, 1))
    Image.fromarray(np.dstack([np.full((256, 256, 3), 255, np.uint8), a.clip(0, 255).astype(np.uint8)])).save(os.path.join(OUT, "magic_sign_doll.png"))

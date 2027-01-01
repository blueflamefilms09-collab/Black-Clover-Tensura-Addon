"""Half-Cold Half-Hot icons: 32x32, 16 frames, all own drawings. usage: python icons.py <out dir>
Every icon plays a small scene, so the whole picture moves and not only sparks."""
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kit import *
ICE, ICL, ICD, ICK = (120, 200, 244), (214, 244, 255), (62, 132, 206), (34, 74, 140)
ORG, YEL, RED, TURQ = (255, 128, 32), (255, 224, 110), (206, 48, 24), (70, 236, 222)
SKIN, SKD, SCAR, WHT, WHD, HRD, HRK = (240, 200, 160), (190, 138, 106), (176, 82, 74), (238, 242, 250), (178, 190, 214), (206, 42, 46), (134, 20, 34)
SUIT, SUD, VEST, BOOT = (42, 66, 128), (24, 38, 82), (176, 184, 200), (232, 236, 242)
N = [("half_cold_half_hot", "Half-Cold Half-Hot"), ("phosphor", "Phosphor"), ("ice_path", "Ice Path"), ("ice_wall", "Ice Wall"), ("frost_grip", "Frost Grip"), ("heaven_piercing", "Heaven-Piercing")]
def ease(x): x = max(0, min(1, x)); return x * x * (3 - 2 * x)
def pop(x): x = max(0, min(1, x)); return 1 - (1 - x) ** 3
def shard(p, x, y, tx, ty, w, k=0):                  # one ice crystal from its foot to its tip: a lit side and a dark side
    dx, dy = tx - x, ty - y; L = hypot(dx, dy) or 1; nx, ny = -dy / L * w / 2, dx / L * w / 2
    if nx > 0: nx, ny = -nx, -ny
    mx, my = x + dx * .62, y + dy * .62
    p.p([(x + nx, y + ny), (mx + nx * .95, my + ny * .95), (tx, ty), (mx - nx * .95, my - ny * .95), (x - nx, y - ny)], mix(ICD, ICK, k))
    p.p([(x + nx, y + ny), (mx + nx * .95, my + ny * .95), (tx, ty), (x + nx * -.1, y + ny * -.1)], mix(ICE, ICK, k)); p.p([(x + nx, y + ny), (mx + nx * .95, my + ny * .95), (tx, ty), (mx + nx * .35, my + ny * .35), (x + nx * .5, y + ny * .5)], mix(ICL, ICK, k))
def tongue(p, x, y, h, w, t, cols=(RED, ORG, YEL)):    # solid flame tongue, three layers
    for c, k in zip(cols, (1, .74, .44)):
        q, g = w * k / 2, h * k; s = sin(tau * t); p.p([(x - q * .7, y), (x - q, y - g * .35), (x - q * .5 + s * .5, y - g * .66), (x + s * 1.3, y - g), (x + q * .7 + s * .4, y - g * .55), (x + q, y - g * .28), (x + q * .7, y)], c)
def cube(p, x, y, s, a=ICE, b=ICL, c=ICD): q = s * .35; p.p([(x - s, y - s), (x + s, y - s), (x + s, y + s), (x - s, y + s)], a); p.p([(x - s, y - s), (x - s + q, y - s - q), (x + s + q, y - s - q), (x + s, y - s)], b); p.p([(x + s, y - s), (x + s + q, y - s - q), (x + s + q, y + s - q), (x + s, y + s)], c)
def chunks(p, seed, n, x0, x1, y0, y1, u, size=1.5, up=5):   # broken ice thrown out, falling under its own weight
    r = random.Random(seed)
    for _ in range(n):
        x, y, vx, vy = r.uniform(x0, x1), r.uniform(y0, y1), r.uniform(-6, 6), -r.uniform(0, up); cube(p, x + vx * u, y + vy * u + 15 * u * u, max(.35, size * r.uniform(.6, 1) * (1 - .5 * u)))
def split_frame(im, a, b, f, big):                    # blue on the ice half, orange on the fire half
    l, r = im.copy(), im.copy(); frame(l, a, f, big); frame(r, b, f, big); l.paste(r.crop((16, 0, 32, 32)), (16, 0)); return l
def split_bg(f): l, r = bg((90, 180, 255), f), bg((255, 110, 40), f); l.paste(r.crop((16, 0, 32, 32)), (16, 0)); return l
# a player head as in the game: 8x8 pixels on the front, the hair side and the top. W/w white hair, R/r red hair, x scar, g grey eye, t turquoise eye
FACE = ["WWwWRRrR", "WwWwRRRr", "wWwWRrRR", "wWSwrxRr", "SoeSStox", "SSSSSSxx", "SSSmmSSS", "sSSSSSSs"]
SIDE = ["RRRR", "RRRR", "RrRr", "RrRr", "rRsr", "rsss", "ssss", "ssss"]
def head(im, x0, y0, blink):
    C = {"W": (226, 232, 244), "w": (164, 178, 208), "R": HRD, "r": HRK, "S": SKIN, "s": SKD, "x": SCAR, "o": (252, 252, 252), "e": (96, 102, 122), "t": (40, 190, 196), "m": (150, 92, 78)}; d = ImageDraw.Draw(im)
    d.polygon([(x0 - 1, y0 - 1), (x0 + 3, y0 - 6), (x0 + 21, y0 - 6), (x0 + 21, y0 + 12), (x0 + 16, y0 + 16), (x0 - 1, y0 + 16)], fill=K)
    for k in range(5): d.line((x0 + k, y0 - 1 - k, x0 + 7 + k, y0 - 1 - k), fill=mix(WHD, WHT, .35 + .4 * (k % 2))); d.line((x0 + 8 + k, y0 - 1 - k, x0 + 15 + k, y0 - 1 - k), fill=mix(HRD, W, .18 + .08 * (k == 2)))
    for i in range(4):
        for r in range(8):
            for q in range(2): im.putpixel((x0 + 16 + i, y0 + r * 2 + q - 1 - i), mix(C[SIDE[r][i]], K, .28) + (255,))
    for r in range(8):
        for i in range(8):
            ch = FACE[r][i]
            if r == 4 and blink and i in (1, 2, 5, 6): ch = "s" if i < 4 else "x"
            d.rectangle((x0 + i * 2, y0 + r * 2, x0 + i * 2 + 1, y0 + r * 2 + 1), fill=C[ch])
def body(p, x, y, lean=0, arm=0, run=0):              # small player: head 5, body 5, legs 4 high; x, y = between the feet
    p.l([(x - 1.2 + lean * .2, y - 4.5), (x - 1.6 - run, y - .6)], SUIT, 2.1); p.l([(x + 1.2 + lean * .2, y - 4.5), (x + 1.8 + run, y - .6)], SUD, 2.1); p.r(x - 2.9 - run, y - 1.4, x - .4 - run, y + .4, BOOT, .2); p.r(x + .6 + run, y - 1.4, x + 3.2 + run, y + .4, BOOT, .2)
    a = lean; p.p([(x - 2.4 + a * .3, y - 4), (x + 2.4 + a * .3, y - 4), (x + 2.6 + a, y - 9.4), (x - 2.4 + a, y - 9.4)], SUIT); p.p([(x - 1.4 + a * .5, y - 5.4), (x + 1.4 + a * .5, y - 5.4), (x + 1.5 + a, y - 9), (x - 1.4 + a, y - 9)], VEST)
    p.l([(x - 2.2 + a, y - 8.6), (x - 5 + a, y - 7 - arm)], SUIT, 1.7); p.l([(x + 2.4 + a, y - 8.6), (x + 5.2 + a, y - 8 - arm)], SUD, 1.7); p.o(x - 5.2 + a, y - 7 - arm, 1, SKIN); p.o(x + 5.5 + a, y - 8 - arm, 1, SKIN)
    a *= 1.3; p.r(x - 2.6 + a, y - 14.6, x + 2.8 + a, y - 9.4, SKIN, .2); p.r(x - 2.6 + a, y - 14.8, x + .1 + a, y - 12.4, WHT); p.r(x + .1 + a, y - 14.8, x + 2.8 + a, y - 12.4, HRD); p.r(x - 2.6 + a, y - 13, x - 1.6 + a, y - 10.8, WHT); p.r(x + 1.6 + a, y - 12, x + 2.4 + a, y - 11, (30, 40, 60))
def draw(n, f):
    t = f / F; s = sin(tau * t); p = Pen(); g = Image.new("RGB", (32, 32)); e = ImageDraw.Draw(g); both = n in ("half_cold_half_hot", "phosphor"); im = split_bg(f) if both else bg((90, 180, 255), f)
    if n == "half_cold_half_hot":                     # ice grows over one side of a player head, fire burns on the other
        for i, (x, h) in enumerate(((19, 7), (23, 10), (26.4, 14))): tongue(p, x, 15 + i * 5, h + 3 * sin(tau * (t * 2 + i * .37)), 6.4, t * 2 + i * .3)
        for i, (x, y, tx, ty, w) in enumerate(((12, 9, 9, 0, 4.4), (8, 11, 3.4, 3.4, 4.4), (7, 17, 1.4, 12, 4))):
            k = .62 + .38 * sin(tau * (t + i * .2)); shard(p, x, y, x + (tx - x) * k, y + (ty - y) * k, w)
        im.alpha_composite(p.small()); head(im, 5, 11, f in (12, 13)); p = Pen(); cy = 27.6
        for i, (x, y, h, w) in enumerate(((5, 25.5, 5, 3.4), (8.4, 28, 4.6, 3.4), (4.6, 17, 3.6, 2.6))):      # crystals creep onto the cheek and draw back
            k = ease(.5 + .75 * sin(tau * (t - i * .08))); (shard(p, x, y, x + 2.6 * k, y - h * k, w) if k > .15 else None)
        for i, (x, y, h, w) in enumerate(((24.6, 26, 11, 4.6), (21.4, 27.6, 7, 3.8), (19, 8, 7, 4.2), (23.4, 7, 6, 4))): tongue(p, x, y, h + 2.2 * sin(tau * (t * 2 + i * .29)), w, t * 2 + i * .41)
        for i in range(4): u = (t * 2 + i * .25) % 1; e.point((round(18 + i * 2.6 + sin(tau * u)), round(20 - 16 * u)), fill=mix(YEL, K, u * .6))
        for i in range(5): u = (t + i * .2) % 1; e.point((round(4 + i * 2.2 + sin(tau * u + i)), round(4 + 23 * u)), fill=mix(ICL, K, .25))
    if n == "phosphor":                               # the heart beats and drives an X of cold fire out over the chest
        b = f % 8; beat = (1, .72, .4, .8, .5, .3, .15, .3)[b]; dy = -.3 if b in (0, 3) else .2
        p.r(3, 8.4 + dy, 8.2, 28, SUD, .3); p.r(23.8, 8.4 + dy, 29, 28, SUD, .3); p.r(8, 7.6 + dy, 24, 28, SUIT, .3); p.p([(8, 7.6 + dy), (12, 7.6 + dy), (12, 28), (8, 28)], mix(SUIT, W, .08)); p.r(13, 4, 19, 8 + dy, SKIN); p.r(13, 6.6 + dy, 19, 8.4 + dy, SKD); im.alpha_composite(p.small()); p = Pen()
        for ly, (kk, ww) in enumerate(((1, 5.6), (.95, 3.7), (.86, 1.9))):
            for sx in (-1, 1):
                col = ((18, 118, 150), TURQ, (206, 255, 250))[ly] if sx < 0 else ((214, 66, 16), ORG, YEL)[ly]
                for sy in (-1, 1):
                    L = (13.4 + 2.2 * beat) * kk; pts = []
                    for q in range(9): u = q / 8; w = ww * (1 - .72 * u) / 2 * (1 + .3 * sin(tau * (t * 2 - u * 1.3) + sy + sx)); wob = .9 * u * sin(tau * (t * 2 - u) + sx * sy); x, y = 16 + sx * L * u * .78 + wob, 16.5 + sy * L * u * .78 + wob * sx; pts.append((x, y, w))
                    p.p([(x - sy * w * .75, y + sx * w * .75) for x, y, w in pts] + [(x + sy * w * .75, y - sx * w * .75) for x, y, w in pts[::-1]], col)
                    for q in range(1, 4): u = q * .27 + .06 * sin(tau * (t * 2 + q * .3)); X, Y = 16 + sx * L * u * .78, 16.5 + sy * L * u * .78; h = (4.4 - q * .5) * kk * (.8 + .35 * sin(tau * (t * 2 + q * .37 + sx * .2))); r = 1.5 * kk; p.p([(X - r, Y + .4), (X + r, Y + .4), (X + sx * .8, Y - h - 1)], col)
        im.alpha_composite(p.small()); p = Pen(); R = 2 + 1.4 * beat; p.o(16, 16.5, R, (255, 255, 255)); im.alpha_composite(p.small(False)); p = Pen(); e.ellipse((16 - R - 2, 16.5 - R - 2, 16 + R + 2, 16.5 + R + 2), fill=tuple(int(60 * beat) for _ in "rgb"))
        if b < 4: q = 5 + b * 3; [e.point((round(16 + cos(a / 14 * tau) * q), round(16.5 + sin(a / 14 * tau) * q)), fill=mix(TURQ if cos(a / 14 * tau) < 0 else ORG, K, b * .2)) for a in range(14)]
    if n == "ice_path":                               # the rider stays in view, the ice races past below and grows in front
        for i in range(4): x = 30 - (i * 9 + f * 9 / 4) % 36; p.r(x, 12 - i % 2 * 3, x + 4.5, 28, (30, 48, 92), .2)       # towers far away
        im.alpha_composite(p.small(False)); p = Pen(); yy = lambda x: 23.6 - .3 * (x - 16) + 1.3 * sin(tau * (x / 32 + t))
        for i in range(-1, 10):
            x = 32 - (i * 4 + f / 2) % 40; h = 5 + (i * 7 % 3) * 1.6
            if x < 27: shard(p, x, yy(x) + 7, x - 1.4, yy(x) + 7 - h + (i % 2), 5, .25)
        p.p([(x, yy(x) - .2) for x in range(2, 28)] + [(x, yy(x) + 3) for x in range(27, 1, -1)], ICE); p.p([(x, yy(x) - .2) for x in range(2, 28)] + [(x, yy(x) + .9) for x in range(27, 1, -1)], ICL)
        for i, (dx, h) in enumerate(((0, 7), (2.4, 4.6), (-2, 5))): k = .6 + .4 * sin(tau * (t * 4 + i * .3)); shard(p, 25.6 + dx * .7, yy(26) + 3, 26.6 + dx, yy(26) + 2 - h * k, 3.4)
        im.alpha_composite(p.small()); p = Pen(); body(p, 14.5, yy(14.5) - .7, 2.4, .8 * sin(tau * t * 2), 1.4)
        for i in range(6): u = (t * 4 + i / 6) % 1; cube(p, 10 - 7 * u, yy(10) - 1 - 6 * u * (1 - u) * (1.5 + i % 3), 1.1 * (1 - .6 * u))
        for i in range(3): x = 28 - (f * 5 + i * 11) % 34; e.line((x, 7 + i * 4, x + 4, 6 + i * 4), fill=(50, 90, 130))
    if n == "ice_wall":                               # he drops low, a thick wall slams up, a fire ball breaks on it and he stays safe behind it
        p.r(3, 26.8, 29, 29, (58, 66, 92)); im.alpha_composite(p.small()); p = Pen(); q = Pen(); hit = f in (8, 9); body(q, 24.6 + (.5 if hit else 0), 27.4, -1.2, 1.4 if f < 12 else 0, .8 if f < 12 else 0); im.alpha_composite(q.small())
        jx = 1 if f == 8 else -.5 if f == 9 else 0
        for r in range(4):
            for c in range(2):
                k = pop((f + 1.2 - c * .7 - r * .8) / 2.2) if f < 13 else 1 - ease((f - 12.2) / 3.6) * .82
                if r and k < .06: continue
                cube(p, 12.6 + c * 4.6 + jx, 28.4 - (r * 4.9 + 4.4) * k + 1.6, 2.3, mix(ICE, ICD, .35 * ((c + r) % 2)), ICL, ICK)
        k = pop((f - 3) / 2) if f < 13 else 0
        if k: [shard(p, x + jx, 9.6, x + jx + o, 9.6 - h * k, 3.6) for x, o, h in ((12, -1.4, 4.4), (15.4, .2, 5.4), (18.6, 1.6, 4))]
        im.alpha_composite(p.small()); p = Pen(); d = ImageDraw.Draw(im)
        if 4 <= f < 8: x = -1 + (f - 4) * 2.7; [p.o(x - j * 1.8, 17 - j * .4, 2.7 - j * .7, c) for j, c in ((2, RED), (1, RED), (0, ORG))]; p.o(x + .5, 16.7, 1.4, YEL)
        if 8 <= f < 13:
            q = f - 8; [d.line(l, fill=W if q < 2 else ICL) for l in ([(11, 17), (14, 15), (15, 12), (18, 11)], [(11, 17), (14, 20), (17, 20), (18, 24)])]
            if q < 4: [tongue(p, 9.4 - q * 1.1 + i % 2, 17.5 + (i - 2) * (1.4 + q * .8), 6 - q, 4 - q * .7, i * .2 + q * .3) for i in range(5)]
            if q < 2: e.ellipse((5 - q, 12 - q, 13 + q, 21 + q), fill=(150, 90, 40))
        if 1 <= f < 5: [p.o(9 + i * 3, 27.4 - f * .6 - i % 2, 1.7 - f * .25, (206, 226, 244)) for i in range(5)]; im.alpha_composite(p.small(False)); p = Pen()
    if n == "frost_grip":                             # a zombie walks in, ice runs up its body, it stands frozen, then the ice bursts
        fz = ease((f - 3) / 4); br = f >= 13; st = sin(tau * f / 4) if f < 4 else 0; GR, GD, SH, PT = [mix(c, (112, 176, 226), .55 * fz) for c in ((104, 164, 88), (66, 112, 60), (40, 140, 150), (70, 62, 140))]
        p.r(3, 26.6, 29, 29, (58, 66, 92)); sh = (.5 if f == 12 else -.5 if f == 11 else 0); x = 16 + sh + (f - 4 if f < 4 else 0)
        p.l([(x - 1.6, 20), (x - 1.8 - st * 1.6, 26)], PT, 3.2); p.l([(x + 1.8, 20), (x + 1.8 + st * 1.6, 26)], mix(PT, K, .3), 3.2); p.r(x - 3.6, 13, x + 3.8, 21, SH, .2); p.r(x + 1.6, 13, x + 3.8, 21, mix(SH, K, .3), .2); im.alpha_composite(p.small()); p = Pen()
        p.r(x - 9.2, 13.2 + st * .5, x - 2, 15.8 + st * .5, GR, .2); p.r(x - 9.2, 15 + st * .5, x - 2, 15.8 + st * .5, GD); p.r(x - 4.4, 4.6, x + 3.6, 13, GR, .2); p.r(x + 3.4, 4.6, x + 5, 12.4, GD); p.r(x - 4.4, 4.6, x + 3.6, 6.6, GD); im.alpha_composite(p.small()); p = Pen(); d = ImageDraw.Draw(im); X = round(x)
        [d.rectangle((X + q, 9, X + q + 1, 9), fill=(20, 26, 30)) for q in (-4, 0)]; d.rectangle((X - 2, 11, X, 11), fill=mix(GD, K, .3))
        if fz > 0 and not br:                         # clear ice: a see-through block with hard bright edges
            top = 27 - 20 * fz; z = Image.new("RGBA", (32, 32)); q = ImageDraw.Draw(z); q.polygon([(6, 28), (6, top + 2), (9, top), (24, top), (25, top + 3), (25, 28)], fill=(110, 196, 250, 120)); im.alpha_composite(z); d.line([(6, 27), (6, top + 2), (9, top), (24, top), (25, top + 3), (25, 27)], fill=ICL); d.line((8, top + 3, 8, 26), fill=(170, 224, 255))
            for i, (a, h) in enumerate(((5.6, 9), (9, 6), (22, 7), (26, 10))): shard(p, a, 28.4, a + (-1.6 if a < 16 else 1.6), 28 - h * pop((f - 3 - i * .3) / 3), 4.4)
            if 7 <= f < 11: k = 6 + (f - 7) * 5; d.line((k, 20, k + 5, 9), fill=W)
        if f in (11, 12): [d.line(l, fill=W) for l in ([(15, 9), (12, 14), (16, 18), (13, 24)], [(16, 18), (21, 15), (23, 19)])]
        if br: chunks(p, 5, 13, 7, 24, 8, 25, (f - 12) / 4, 2.1, 7)
        if f == 13: e.rectangle((7, 7, 25, 27), fill=(40, 60, 74))
    if n == "heaven_piercing":                        # a small hero stamps, a glacier of giant spikes tears up out of the ground
        p.r(3, 26.8, 29, 29, (58, 66, 92)); S = ((11, 14, 14.5, 3.6), (14.6, 20, 9.5, 5), (18.6, 25, 5.6, 6), (22.6, 28, 9, 6), (16.4, 16.6, 17, 4.6), (21, 24.6, 14.4, 5.4), (25.6, 29.4, 16.4, 5), (13, 14.4, 20.6, 3.6), (19, 21.6, 20, 4.4), (24, 26.4, 21.4, 4))
        gone = f >= 13
        for i, (x, tx, ty, w) in enumerate(S):
            k = pop((f - 1.5 - (x - 11) * .22) / 2.2)
            if k > .02 and not gone: shard(p, x, 28.6, x + (tx - x) * k, 28.6 + (ty - 28.6) * k * (1 + (.07 if f == 5 else 0)), w, .16 if i < 4 else 0)
        if gone: chunks(p, 9, 15, 11, 28, 6, 26, (f - 12) / 4.2, 2.3, 4)
        im.alpha_composite(p.small()); p = Pen(); q = Pen(); body(q, 9.6, 34, 1 if f in (1, 2, 3, 4) else 0, 2.2 if f < 2 else -1.4); h = q.im.resize((20 * Z, 20 * Z), Image.LANCZOS); p.im.alpha_composite(h, (int(1.4 * Z), int(6.1 * Z)))
        if 2 <= f < 8: r = random.Random(3); [p.o(10 + i * 3 + r.random() * 2, 27.4 - (f - 2) * (.4 + r.random() * .5), max(.4, 1.9 - (f - 2) * .3), (214, 232, 248)) for i in range(6)]
        if 7 <= f < 12: k = 8 + (f - 7) * 4.6; e.line((k, 26, k + 6, 5), fill=(120, 140, 150)); e.line((k + 1, 26, k + 7, 5), fill=(60, 80, 90))
    im.alpha_composite(p.small()); im = glow(im, g)
    if both: im = split_frame(im, (96, 190, 255), (255, 140, 50), f, True)
    else: frame(im, (110, 200, 255), f)
    return im.convert("RGB")
if __name__ == "__main__":
    OUT = sys.argv[1]; os.makedirs(OUT + "/icons", exist_ok=True); A = {n: [draw(n, f) for f in range(F)] for n, _ in N}; fs = []
    for n, _ in N:
        st = Image.new("RGB", (32, 32 * F)); [st.paste(A[n][f], (0, 32 * f)) for f in range(F)]; st.save(f"{OUT}/icons/{n}_strip.png")
        big = sum(sum(1 for a, b in zip(A[n][f].get_flattened_data(), A[n][(f + 4) % F].get_flattened_data()) if sum(abs(i - j) for i, j in zip(a, b)) > 60) for f in range(F)) / F / 1024; print(f"{n}: {big:.0%} of the picture changes every 4 frames"); assert big > .08, n + " hardly moves"
    for f in range(F):
        s = Image.new("RGB", (780, 568), (16, 19, 34)); d = ImageDraw.Draw(s)
        for i, (n, tx) in enumerate(N): x, y = 50 + i % 3 * 250, 24 + i // 3 * 272; s.paste(A[n][f].resize((192, 192), 0), (x, y)); s.paste(A[n][f], (x + 196, y + 160)); d.text((x + 96, y + 216), tx, font=font(17), fill=W, anchor="mm")
        fs.append(s)
    gif(fs, OUT + "/1_icons.gif"); chk = Image.new("RGB", (1024, 128 * len(N)))
    for r, (n, _) in enumerate(N): [chk.paste(A[n][c * 2 + (c > 5)].resize((128, 128), 0), (c * 128, r * 128)) for c in range(8)]
    chk.save(sys.argv[2])

"""Mock-up of the Split screen and the small HUD. Run: python split_screen.py <minecraft 1.21.1 client jar> <out dir> [hud background frames dir]
The letters and the hotbar are read from your own Minecraft jar at run time; no game file is stored here. 1 unit = 1 icon pixel, shown 2x."""
import sys, io, zipfile, random, os
import numpy as np
from math import sin, cos, pi, tau, hypot
from PIL import Image, ImageDraw, ImageFilter, ImageChops
from kit import mix
def gif(fr, path, ms=90):                          # frames stay small in memory: reduce the colours first, then enlarge
    n = len(fr); pal = Image.new('RGB', (fr[0].width, fr[0].height * 4)); [pal.paste(fr[i * n // 4], (0, i * fr[0].height)) for i in range(4)]; pal = pal.quantize(236, method=0); pp = pal.getpalette()[:236 * 3] + [v for c in KEYS for v in c]; pal = Image.new('P', (1, 1)); pal.putpalette(pp); q = [x.quantize(palette=pal, dither=0) for x in fr]; a = [np.array(x) for x in q]; o = [a[0]] + [np.where(b == c, 255, c).astype("uint8") for b, c in zip(a, a[1:])]; g = []
    for x in o: y = Image.fromarray(x, "P"); y.putpalette(q[0].getpalette()[:765] + [0, 0, 0]); g.append(y.resize((y.width * 2, y.height * 2), 0))
    g[0].save(path, save_all=True, append_images=g[1:], duration=ms, loop=0, disposal=1, transparency=255, optimize=False)
KEYS = ((52, 170, 92), (126, 240, 130), (92, 160, 80), (255, 96, 24), (255, 150, 50), (255, 190, 60), (255, 214, 90), (206, 46, 50), (70, 150, 240), (150, 225, 255), (24, 96, 230), (255, 255, 255), (34, 214, 206), (40, 62, 128), (236, 188, 152), (140, 58, 34), (88, 104, 196), (24, 22, 38), (0, 0, 0))   # small but important colours, always kept
JAR, OUT = sys.argv[1:3]; HUDBG = sys.argv[3] if len(sys.argv) > 3 else None
HERE = os.path.dirname(os.path.abspath(__file__)); IC = HERE + "/../pictures/approved/icons/"; Zp = zipfile.ZipFile(JAR); tex = lambda p: Image.open(io.BytesIO(Zp.read("assets/minecraft/textures/" + p))).convert("RGBA")
W, H = 600, 372; X0, Y0, X1, Y1 = 24, 18, 576, 350; CX = 300
ORG, HOT, BLU, ICY, WH, GR = (255, 150, 50), (255, 96, 24), (70, 150, 240), (150, 225, 255), (255, 255, 255), (176, 176, 190)
# ---- letters
A = tex("font/ascii.png").split()[3]; GL = {}
for i in range(32, 127):
    g = A.crop((i % 16 * 8, i // 16 * 8, i % 16 * 8 + 8, i // 16 * 8 + 8)); b = g.getbbox(); GL[chr(i)] = (g, (b[2] + 1) if b else 4)
tw = lambda s: sum(GL[c][1] for c in s) - 1
def text(im, x, y, s, c, al="l"):
    x = int(x - (tw(s) if al == "r" else tw(s) / 2 if al == "m" else 0)); y = int(y)
    for ch in s:
        g, w = GL[ch]; im.paste(mix(c, (0, 0, 0), .75) if sum(c) > 330 else (206, 220, 234), (x + 1, y + 1), g); im.paste(c, (x, y), g); x += w
def icon(n): s = Image.open(f"{IC}{n}_strip.png").convert("RGBA"); return [s.crop((0, 32 * i, 32, 32 * i + 32)) for i in range(16)]
FIRE = [("flame_stream", "Flame Stream", "Rest 3 s   Heat +5", 0), ("flame_jet", "Flame Jet", "Rest 5 s   Heat +6", 0), ("jet_kindling", "Jet Kindling", "Rest 9 s   Heat +10", 25), ("warmth", "Warmth", "Rest 6 s   Heat +8", 0), ("hell_spider", "Hell Spider", "Rest 14 s   Heat +12", 75)]
ICE = [("ice_path", "Ice Path", "Heat -4   Rest 4 s", 0), ("ice_wall", "Ice Wall", "Heat -8   Rest 6 s", 0), ("frost_grip", "Frost Grip", "Heat -6   Rest 8 s", 0), ("heaven_piercing", "Heaven-Piercing Ice Wall", "Heat -20   Rest 22 s", 25)]
PSUB = {n: f"Rest {k} s   {w}" for n, k, w in (("flame_stream", 3, "also chills"), ("flame_jet", 5, "also chills"), ("jet_kindling", 6, "also chills"), ("warmth", 6, ""), ("hell_spider", 14, "also chills"), ("ice_path", 4, ""), ("ice_wall", 6, ""), ("frost_grip", 8, "also burns"), ("heaven_piercing", 15, "also burns"))}
BOTH = [("pale_blade", 999), ("heatwave", 50), ("aegir", 999)]
TRUE = ["two_bloods", "body_heat", "spiked_boots", "quick_thaw", "cold_fire_body"]
TOG = [("burning_hand", "Burning Hand", 0), ("self_regulate", "Self-Regulate", 25), ("cold_fire_hands", "Cold Fire Hands", 999), ("cold_air", "Cold Air", 50), ("frost_hand", "Frost Hand", 0)]
ICO = {n: icon(n) for n in [a[0] for a in FIRE + ICE + BOTH + TOG] + TRUE}
# ---- the card: coal with glowing cracks on the left, cut ice on the right
yy, xx = np.mgrid[0:H, 0:W]; r = random.Random(5); P = np.array([(r.uniform(X0, X1), r.uniform(Y0, Y1)) for _ in range(150)]); D = np.stack([np.abs(xx - x) * .8 + np.hypot(xx - x, yy - y) * .6 for x, y in P]); ID = D.argmin(0); S = np.sort(D, 0); GAP = (S[1] - S[0]).astype('f4'); del D, S; RV = np.array([r.random() for _ in P])[ID].astype('f4'); PH = np.array([r.random() for _ in P])[ID].astype('f4')
seam = CX + 7 * (np.abs((yy / 26.0) % 2 - 1) * 2 - 1); LEFT = xx < seam; INS = (xx >= X0) & (xx < X1) & (yy >= Y0) & (yy < Y1); EDGE = np.minimum.reduce([xx - X0, X1 - 1 - xx, yy - Y0, Y1 - 1 - yy]); SD = np.abs(xx - seam)
DK, DK2 = (28, 44, 72), (84, 104, 134)               # letters on the snow side
def card(t, ph):                                    # left: black charcoal, right: white snow. Calm: only a few coals glow, slowly
    t = int(t * 16) / 16; f = LEFT[..., None]; e = EDGE
    coal = np.array([30, 28, 31]) * (.78 + .44 * RV[..., None]) - np.clip(1 - GAP / 2.2, 0, 1)[..., None] * 14; gl = np.clip(1 - GAP / 2.4, 0, 1) * (PH > .80) * (.40 + .22 * np.sin(tau * (t + PH * 3))); coal = coal + gl[..., None] * np.array([205, 74, 12])
    snow = np.array([226, 235, 244]) + (RV[..., None] - .5) * 12 - np.clip(1 - GAP / 1.8, 0, 1)[..., None] * np.array([22, 13, 6]); a = np.where(f, coal, snow)
    a = np.where(((e >= 0) & (e < 4))[..., None], np.where(f, [14, 13, 15], [250, 253, 255]), a); a = np.where((e == 4)[..., None], np.where(f, [122, 52, 20], [140, 182, 218]), a); a = np.where((e == 0)[..., None] & ~f, [140, 182, 218], a)
    a = np.where((SD < 10)[..., None] & f, a + (1 - SD / 10)[..., None] * np.array([120, 44, 6]), a); a = np.where((SD < 10)[..., None] & ~f, a - (1 - SD / 10)[..., None] * np.array([90, 36, 6]), a); a = np.where((SD < 1.4)[..., None], [255, 250, 235], a)
    if ph:                                          # the X, softer, beats like a heart
        b = (t * 4) % 1; bt = max(0, 1 - b / .25, .7 * (1 - (b - .28) / .3) if b > .28 else 0); dx = np.abs(xx - CX) / (X1 - CX); dy = np.abs(yy - 178) / 166.; k = np.clip(1 - np.abs(dx - dy) / (.12 + .04 * bt), 0, 1) * (.30 + .22 * bt); k = (np.floor(k * 5) / 5)[..., None]; a = a * (1 - k) + k * np.where(f, [255, 116, 18], [30, 200, 198])
    im = np.zeros((H, W, 4)); im[..., :3] = np.clip(a, 0, 255); im[..., 3] = INS * 255; return Image.fromarray(im.astype("uint8"), "RGBA")
def edge(d):                                        # a snow cap with a few small icicles on the right, rough coal lumps on the left
    r = random.Random(12); x = X0 - 3
    while x < CX - 8: w = r.choice((8, 12, 16)); h = r.choice((2, 3, 5)); d.rectangle((x, Y0 - h, min(x + w, CX - 6), Y0 + 1), fill=(24, 22, 25, 255)); d.line((x, Y0 - h, min(x + w, CX - 6), Y0 - h), fill=(58, 53, 58, 255)); x += w
    x = CX + 8
    while x < X1 + 3: w = r.choice((10, 14, 18)); h = r.choice((4, 6, 7)); q = min(x + w, X1 + 3); d.rectangle((x, Y0 - h, q, Y0 + 3), fill=(250, 253, 255, 255)); d.line((x, Y0 + 3, q, Y0 + 3), fill=(176, 206, 232, 255)); x += w
    for x, l in ((352, 9), (366, 5), (470, 7), (548, 10), (560, 6)): d.polygon([(x - 3, Y1 - 1), (x + 3, Y1 - 1), (x, Y1 + l)], fill=(206, 230, 248, 255), outline=(120, 168, 208, 255))
r = random.Random(3); CUB = [(r.random(), r.random(), r.choice((1, 2, 2, 3)), r.choice((1, 2))) for _ in range(11)]
# ---- your own player, seen from behind like in the game: fire arm left, ice arm right
SK = (236, 188, 152); BU = [SK, (226, 92, 70), (140, 58, 34), (30, 22, 22)]; FZ = [SK, (190, 208, 226), (88, 104, 196), (24, 22, 38)]
def body(im, x, y, heat, t, ph):
    d = ImageDraw.Draw(im); q = lambda a, b, c, e, col: d.rectangle((x + a * 2, y + b * 2, x + c * 2 - 1, y + e * 2 - 1), fill=col + (255,)); shv = (1 if heat < -80 and int(t * 64) % 2 else 0); x += shv
    stage = lambda h: 0 if h < 25 else 1 if h < 60 else 2 if h < 85 * .92 else 3
    hs, cs = stage(heat), stage(-heat); q(4, 0, 8, 8, (206, 46, 50)); q(8, 0, 12, 8, (240, 242, 250)); q(5, 7, 8, 8, (164, 30, 38)); q(8, 7, 11, 8, (196, 204, 222)); q(4, 8, 12, 20, (40, 62, 128)); q(4, 8, 12, 9, (62, 88, 160)); q(4, 18, 12, 19, (190, 160, 84)); q(4, 20, 12, 30, (34, 50, 104)); q(8, 20, 8.5, 30, (20, 32, 72)); q(4, 30, 12, 32, (236, 238, 244))
    q(0, 8, 4, 17, (40, 62, 128)); q(12, 8, 16, 17, (40, 62, 128)); q(0, 17, 4, 20, BU[hs]); q(12, 17, 16, 20, FZ[cs])
    if hs > 1: q(0, 14, 4, 17, mix((40, 62, 128), (24, 16, 18), .8)); q(1, 15, 2, 16, HOT)
    if hs > 2: q(0, 12, 4, 17, (30, 22, 22)); g = int(120 + 100 * sin(t * tau * 8)); [q(a, b, a + 1, b + 1, (255, g, 20)) for a, b in ((0, 13), (2, 14), (1, 16), (3, 18), (1, 19))]
    if cs > 0: q(12, 13, 16, 14, (206, 236, 255)); q(14, 7, 16, 8, ICY)
    if cs > 1: q(12, 11, 16, 14, (150, 210, 245)); q(15, 5, 16, 8, (222, 248, 255)); q(13, 10, 14, 12, (240, 252, 255))
    if cs > 2: q(16, 12, 17, 15, (222, 248, 255)); q(11, 6, 13, 9, (200, 236, 255)); q(12, 17, 16, 18, (88, 104, 196))
    if hs > 0:
        for i in range(2 + 3 * hs): u = (t * 4 + i * .37) % 1; a = x + 2 + (i * 5) % 9; b = y + 30 - u * (14 + 10 * hs); s = 2 if u < .6 else 1; d.rectangle((a, b, a + s, b + s), fill=(255, 190, 60, 255) if u < .4 else HOT + (255,) if u < .75 else (90, 84, 90, 255))
    if cs > 0:
        for i in range(2 + 2 * cs): u = (t * 4 + i * .41) % 1; a = x + 25 + (i * 5) % 11; b = y + 18 + u * 26; d.rectangle((a, b, a + 1, b + 1), fill=(226, 248, 255, 255))
    if ph:
        b = (t * 4) % 1; k = 1 + .25 * max(0, 1 - b / .3)
        for s, up in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
            for i in range(9): e = i * 1.9 * k; w = 3 - i * .22; px, py = x + 16 + s * e, y + 27 + up * e * .9 + sin(tau * 4 * t + i) * .8; d.rectangle((px - w, py - w, px + w, py + w), fill=mix((255, 224, 90) if s < 0 else (190, 255, 246), (255, 84, 10) if s < 0 else (10, 170, 180), i / 8) + (255,))
        d.rectangle((x + 13, y + 24, x + 18, y + 29), fill=WH + (255,))
def tube(im, heat, t, focus=None):
    d = ImageDraw.Draw(im); x0, x1, y0, y1 = CX - 8, CX + 7, 48, 126; d.rounded_rectangle((x0 - 3, y0 - 3, x1 + 3, y1 + 3), 5, fill=(12, 12, 24, 255)); d.rounded_rectangle((x0 - 2, y0 - 2, x1 + 2, y1 + 2), 4, outline=(236, 240, 250, 255))
    for y in range(y0, y1 + 1):
        u = 1 - (y - y0) / (y1 - y0) * 2
        if focus is None: c = mix((255, 244, 230), (255, 92, 10), u) if u > 0 else mix((240, 250, 255), (24, 96, 230), -u); c = c if (0 <= u <= heat / 100) or (heat / 100 <= u <= 0) or abs(u) < .03 else mix(c, (14, 14, 28), .72); c = mix(c, (255, 255, 255), .22 + .16 * sin(tau * t * 4)) if abs(u) < .25 and abs(heat) < 25 else c
        else: c = None
        if c: d.line((x0, y, x1, y), fill=c + (255,))
        else:
            on = (y1 - y) / (y1 - y0) * 100 <= focus
            for x in range(x0, x1 + 1): w = x - CX + 3 * sin(y * .22 - tau * t * 4); cc = (255, 128, 24) if w < -1.2 else (34, 214, 206) if w > 1.2 else (255, 255, 240); d.point((x, y), fill=(cc if on else mix(cc, (14, 14, 28), .8)) + (255,))
    if focus is None:
        for u in (.25, -.25): y = y0 + (1 - u) / 2 * (y1 - y0); d.line((x0 - 6, y, x0 - 3, y), fill=(255, 255, 255, 255)); d.line((x1 + 3, y, x1 + 6, y), fill=(255, 255, 255, 255))
        y = int(y0 + (1 - heat / 100) / 2 * (y1 - y0)); c = ORG if heat > 25 else ICY if heat < -25 else WH
    else: y = int(y1 - focus / 100 * (y1 - y0)); c = WH
    d.polygon([(x0 - 11, y - 5), (x0 - 3, y), (x0 - 11, y + 5)], fill=c + (255,), outline=(10, 10, 20, 255)); d.polygon([(x1 + 11, y - 5), (x1 + 3, y), (x1 + 11, y + 5)], fill=c + (255,), outline=(10, 10, 20, 255))
def lock(im, x, y, c=(214, 216, 226)): d = ImageDraw.Draw(im); d.rectangle((x - 5, y - 1, x + 5, y + 8), fill=(12, 12, 22, 255)); d.arc((x - 4, y - 7, x + 4, y + 3), 180, 360, fill=(12, 12, 22, 255), width=4); d.arc((x - 3, y - 6, x + 3, y + 2), 180, 360, fill=c + (255,), width=2); d.rectangle((x - 4, y, x + 4, y + 7), fill=c + (255,)); d.rectangle((x - 1, y + 2, x, y + 5), fill=(30, 30, 44, 255))
def put(im, n, f, x, y, locked=False, sel=None, hov=False):
    a = ICO[n][f % 16]
    if locked: a = Image.blend(a.convert("L").convert("RGBA"), Image.new("RGBA", a.size, (14, 14, 26, 255)), .62)
    im.paste(a, (x, y)); d = ImageDraw.Draw(im)
    if locked: lock(im, x + 16, y + 14)
    if hov: d.rectangle((x - 1, y - 1, x + 32, y + 32), outline=WH + (255,))
    if sel:
        p = 2 + (f // 4) % 2
        for sx, sy in ((0, 0), (1, 0), (0, 1), (1, 1)): cx, cy = x - p + sx * (31 + 2 * p), y - p + sy * (31 + 2 * p); d.line((cx, cy, cx + (8 if not sx else -8), cy), fill=sel + (255,), width=2); d.line((cx, cy, cx, cy + (8 if not sy else -8)), fill=sel + (255,), width=2)
ez = lambda u: u * u * (3 - 2 * u)
def keys(f, ks):
    for (a, v), (b, w) in zip(ks, ks[1:]):
        if a <= f <= b: k = ez((f - a) / max(1, b - a)); return tuple(p + (q - p) * k for p, q in zip(v, w)) if isinstance(v, tuple) else v + (w - v) * k
def zone(h): return ("EVEN", WH, "Even Temper: both sides 10% stronger, rests 15% shorter.") if abs(h) < 25 else ("WARM", ORG, "Warm: embers start to show on your left arm.") if 25 <= h < 60 else ("COOL", ICY, "Cool: frost starts to show on your right arm.") if -60 < h <= -25 else ("HOT", HOT, "Hot: fire is weaker. Your next ice move is a Rebound, +25%!") if h > 0 else ("COLD", BLU, "Cold: ice is weaker. Your next fire move is a Rebound, +25%!")
def plate(im, box, c): l = Image.new("RGBA", im.size); ImageDraw.Draw(l).rounded_rectangle(box, 3, fill=c); im.alpha_composite(l)
CUR = [(0, 0), (0, 11), (3, 8), (5, 13), (7, 12), (5, 7), (9, 7)]
BGI = None
def screen(f, N, ph):
    global BGI
    t = f / N
    if BGI is None:
        BGI = Image.open(f"{HUDBG}/000.png").convert("RGB").resize((W, 375)).crop((0, 0, W, H)).filter(ImageFilter.GaussianBlur(3)).point(lambda v: int(v * .36)) if HUDBG else Image.new("RGB", (W, H), (16, 24, 22))
    im = BGI.convert("RGBA"); d = ImageDraw.Draw(im); im.alpha_composite(card(t, ph)); d = ImageDraw.Draw(im); edge(d)
    for u, v, s, k in CUB:
        p = (v + t * k) % 1; x = X0 + 10 + u * (CX - X0 - 30) + 3 * sin(tau * (t * 2 + u)); y = Y1 - 10 - p * (Y1 - Y0 - 20); d.rectangle((x, y, x + s, y + s), fill=mix((255, 206, 80), (150, 34, 8), p) + (255,)); x = CX + 16 + u * (X1 - CX - 30) + 3 * sin(tau * (t + v)); y = Y0 + 9 + p * (Y1 - Y0 - 22); d.rectangle((x, y, x + s, y + s), fill=mix((150, 190, 226), (196, 216, 234), p) + (255,))
    mast = 100 if ph else 62; heat = 0 if ph else keys(f, [(0, 6), (6, 6), (20, 82), (28, 82), (44, -82), (52, -82), (63, 6)]); focus = 88 - 26 * t if ph else None
    text(im, 38, 32, "HALF-HOT", (255, 190, 90)); text(im, 38, 43, "your left side", (150, 136, 132)); text(im, 562, 32, "HALF-COLD", (36, 108, 178), "r"); text(im, 562, 43, "your right side", DK2, "r"); plate(im, (CX - 36, 27, CX + 36, 39), (8, 8, 18, 215)); text(im, CX, 29, "PHOSPHOR" if ph else "BODY HEAT", WH, "m")
    if ph: pick = "pale_blade" if f >= 14 else "phosphor"; cur = keys(f, [(0, (420, 190)), (10, (264, 230)), (30, (264, 230)), (44, (338, 230)), (56, (338, 230)), (63, (420, 190))]); hov = "pale_blade" if 9 <= f <= 32 else "aegir" if 42 <= f <= 58 else None
    else: pick = "jet_kindling" if f < 34 else "frost_grip"; cur = keys(f, [(0, (190, 170)), (5, (58, 154)), (22, (58, 154)), (31, (546, 154)), (50, (546, 154)), (63, (190, 170))]); hov = "jet_kindling" if 4 <= f <= 23 else "frost_grip" if 29 <= f <= 52 else None
    for side, L in ((0, FIRE), (1, ICE)):
        for i, (n, nm, sub, op) in enumerate(L):
            y = 58 + i * 38; lk = op > mast; x = 40 if not side else 528; c = ORG if not side else (36, 108, 178); put(im, n, f, x, y, lk, c if n == pick else None, n == hov); tx, al = (82, "l") if not side else (518, "r"); text(im, tx, y + (6 if lk else 12), nm, ((128, 122, 126) if not side else DK2) if lk else c if n == pick else (WH if not side else DK), al)
            if lk: text(im, tx, y + 18, f"Opens at {op}%", (188, 104, 84), al)
    put(im, "two_bloods", f, 528, 214); text(im, 518, 226, f"Always on ({5 if ph else 4})", DK2, "r")
    tube(im, heat, t, focus); z, c, zt = ("FOCUS %d" % focus, WH, "") if ph else zone(heat); plate(im, (CX - 36, 132, CX + 36, 143), (8, 8, 18, 215)); text(im, CX, 134, z if ph else "%s %+d" % (z, heat), c, "m"); body(im, CX - 16, 147, heat, t, ph)
    for i, (n, op) in enumerate(BOTH): put(im, n, f, 246 + i * 38, 214, op > mast and not ph, WH if n == pick else None, n == hov)
    INF = dict(jet_kindling=("Jet Kindling: one punch, a huge burst of fire.  Rest 9 s, heat +10", ORG), frost_grip=("Frost Grip: freezes one foe's feet.  Rest 8 s, heat -6", ICY), pale_blade=("Coldflame's Pale Blade: one big swing hits all in front.  25 focus", WH), aegir=("Great Glacial Aegir: freezes all in a huge dome.  Needs 60 focus", WH)); s_, c2 = INF.get(hov, ("" if ph else zt, (226, 226, 236)))
    if s_: plate(im, (CX - tw(s_) // 2 - 10, 255, CX + tw(s_) // 2 + 10, 271), (12, 12, 20, 232)); text(im, CX, 259, s_, c2, "m")
    for i, (n, nm, op) in enumerate(TOG):
        x = 92 + i * 104; mid = n == "cold_fire_hands"; mid and plate(im, (x - 46, 327, x + 46, 341), (12, 12, 20, 232)); lk = op > mast and not ph; on = (n in ("burning_hand", "frost_hand", "self_regulate")) if not ph else n in ("cold_fire_hands", "cold_air"); put(im, n, f, x - 30, 294, lk); d = ImageDraw.Draw(im); on or lk or d.rectangle((x - 30 + 25, 294 + 25, x - 30 + 29, 294 + 29), fill=(70, 70, 84, 255), outline=(12, 12, 22, 255))
        if not lk: d.rounded_rectangle((x + 8, 304, x + 31, 315), 5, fill=((52, 170, 92) if on else (66, 66, 80)) + (255,), outline=(12, 12, 22, 255)); k = x + 21 if on else x + 9; d.rectangle((k, 305, k + 9, 314), fill=(244, 244, 250, 255)); 
        text(im, x, 330, nm if not lk else "Needs Phosphor", ((150, 146, 152) if x <= CX else DK2) if lk or not on else (WH if x <= CX else DK), "m")
    d = ImageDraw.Draw(im); d.polygon([(cur[0] + a, cur[1] + b) for a, b in CUR], fill=WH + (255,), outline=(0, 0, 0, 255)); return im.convert("RGB")
def hud(f, N):                                      # the small HUD while you play, over an approved 3D move
    t = f / N; im = Image.open(f"{HUDBG}/{f:03d}.png").convert("RGBA"); hb = tex("gui/sprites/hud/hotbar.png"); im.alpha_composite(hb, (320 - 91, 376)); hit = 24; h = -72 if f < hit else keys(min(f, 34), [(hit, -72), (34, -52)]); x, y0, y1 = 56, 312, 388; d = ImageDraw.Draw(im); d.rounded_rectangle((x - 4, y0 - 4, x + 12, y1 + 4), 4, fill=(12, 12, 24, 255), outline=(236, 240, 250, 255))
    for y in range(y0, y1 + 1): u = 1 - (y - y0) / (y1 - y0) * 2; c = mix((255, 244, 230), (255, 92, 10), u) if u > 0 else mix((240, 250, 255), (24, 96, 230), -u); d.line((x, y, x + 8, y), fill=(c if h / 100 <= u <= 0 or abs(u) < .03 else mix(c, (14, 14, 28), .72)) + (255,))
    y = int(y0 + (1 - h / 100) / 2 * (y1 - y0)); d.polygon([(x + 21, y - 5), (x + 13, y), (x + 21, y + 5)], fill=ICY + (255,), outline=(10, 10, 20, 255)); put(im, "jet_kindling", f, 14, 334, False, ORG)
    if f >= hit: text(im, 320, 352, "Rebound! +25%", (255, 214, 90), "m"); text(im, 320, 363, "Jet Kindling: 1 foe burned", WH, "m")
    return im.convert("RGB")
if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    for n, ph in (("8_split_screen", False), ("8_split_phosphor", True)): fr = [screen(f, 64, ph) for f in range(64)]; gif(fr, f"{OUT}/{n}.gif"); [fr[k].resize((W * 2, H * 2), 0).save(f"{OUT}/_{n}_{k}.png") for k in ((14, 24, 48) if not ph else (22, 50))]
    if HUDBG: fr = [hud(f, 48) for f in range(48)]; gif(fr, f"{OUT}/8_hud.gif", 70); fr[30].resize((1280, 800), 0).save(f"{OUT}/_8_hud_30.png")
    print("DONE", {p: os.path.getsize(f"{OUT}/{p}") // 1024 for p in os.listdir(OUT) if p.endswith("gif")})

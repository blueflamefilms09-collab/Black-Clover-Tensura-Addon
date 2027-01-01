# Bakes the look of the Soul Forge screen (kit.py) into textures/gui/soulforge_menu/{wall,base,light,letters}.png and ForgeAtlas.java, the table of where each picture lies. python3 bake.py   (about a minute; Z=2 for a quick look)
from kit import *
from PIL import ImageDraw, ImageFont
from concurrent.futures import ThreadPoolExecutor
OUT = T + "gui/soulforge_menu/"; os.makedirs(OUT, exist_ok=True)
CX, CY, LX, RX = 302, 98, 204, 400; SOCK = (208, 302, 396); ROW = 43
RUN = [[(LX + 20, CY), (CX, CY)], [(CX, CY), (RX - 32, CY)]]; UPS = [[(208, 180), (208, 170), (278, 146), (CX - 12, CY + 22)], [(302, 180), (302, CY + 20)], [(396, 180), (396, 170), (326, 146), (CX + 12, CY + 22)]]
ANVIL = poly([(186, 232), (228, 230), (228, 228), (384, 228), (384, 246), (346, 247), (334, 254), (340, 259), (358, 262), (358, 267), (246, 267), (246, 262), (264, 259), (270, 254), (258, 247), (226, 245), (206, 240)])
rowrim = lambda i: poly([(18, 37 + i * ROW), (24, 31 + i * ROW), (114, 31 + i * ROW), (120, 37 + i * ROW), (120, 63 + i * ROW), (114, 69 + i * ROW), (24, 69 + i * ROW), (18, 63 + i * ROW)])
# ---- the cold forge
s = Forge(); s.plate(poly([(150, 6), (454, 6), (466, 17), (454, 29), (150, 29), (138, 17)]), 5); s.plate(rect(10, 6, 118, 258, 8)); [s.rivet(x, y) for x in (18, 120) for y in (14, 256)]
for i in range(5): d = rowrim(i); s.put(d, 7, 1.4, 1.7, (.2, .18, .26), 1.0, .2); s.put(d + 1.5, 7.6, 1.2, .8, (.095, .088, .135), .6); s.sink(rect(24, 38 + i * ROW, 24, 24, 0), 6, False); s.groove(rect(54, 58.5 + i * ROW, 60, 3.4, 1), 0)
s.put(poly([(150, 58), (174, 38), (430, 38), (454, 58), (454, 150), (436, 164), (168, 164), (150, 150)]), 3, 5, 3, (.085, .072, .115), .5, 1.6)
for r in RUN: s.groove(line(r), 2.6)
for r in UPS: s.groove(line(r), 1.7)
s.plate(ngon(LX, CY, 38, 8, math.pi / 8), 7); s.sink(ngon(LX, CY, 28, 8, math.pi / 8), 5); s.plate(ngon(RX, CY, 46, 12, math.pi / 12), 7); s.sink(disc(RX, CY, 32.5), 5)
for i in range(8): a = i * math.tau / 8; s.rivet(LX + 32.2 * math.cos(a), CY + 32.2 * math.sin(a), 1.3)
gems = [(RX + 38.8 * math.cos(i * math.tau / 12), CY + 38.8 * math.sin(i * math.tau / 12)) for i in range(12)]
for x, y in gems: s.groove(ngon(x, y, 3, 4), 0)
s.put(np.abs(disc(CX, CY, 23)) - 2.6, 8, 1.6, 2.2, BRASS, 1.2, .2); s.put(disc(CX, CY, 17), 9, 9, 6, (.05, .035, .08), .6, 0)
s.plate(rect(150, 172, 304, 50, 6)); [s.rivet(x, y) for x in (158, 446) for y in (180, 214)]
for x in SOCK: s.sink(rect(x - 38, 182, 28, 28, 4), 6)
s.put(ANVIL, 5, 3.4, 4.5, (.17, .155, .23), 1.2, .8); crystal(s, 446, 272, 44, 4); crystal(s, 158, 272, 32, 9); cry = (s.halo, s.core); s.halo = np.zeros_like(s.halo); s.core = s.halo.copy(); s.normals()
cold = s.lit([(150, -60, 170, (.95, .92, 1.15), 210), (446, 240, 40, (.5, .26, .8), 46), (60, 300, 90, (.25, .5, .75), 110), (CX, CY, 34, (.5, .26, .8), 60)]); B = cold.mean(2); TB = tone(B)
sh = np.clip(blur(s.cover, 3.2) * .95, 0, 1) * (1 - s.cover); hole = np.clip(-disc(RX, CY, 31.6) / 1, 0, 1); inner = 1 - hole * (1 - .85 * np.clip(1 + disc(RX, CY, 31.6) / 7, 0, 1) ** 2)
A = (s.cover * inner + sh); C = tone(cold) * (s.cover * (1 - hole))[..., None]; BASE = Image.fromarray((np.dstack([C, A]).clip(0, 1) * 255).round().astype(np.uint8), "RGBA")
# ---- the lights, each alone: how much brighter it makes the cold forge
def element(f, lamps=(), k=1.0):
    q = object.__new__(Forge); q.__dict__.update(s.__dict__); q.halo = np.zeros_like(B); q.core = q.halo.copy(); f(q); g = q.halo + q.core; lum = s.alb.mean(2); re = np.zeros_like(B)
    for x, y, z, p, reach in lamps: df, sp = s.lamp(x, y, z, reach); re += (lum * df + (lum * .75 + .055) * sp) * p * np.clip(1.4 - np.hypot(X - x, Y - y) / (reach * 1.9), 0, 1)
    h = q.halo * .75 + bloom(g) * .55 + re * s.ao * .7; keep = 1 - .85 * hole; return (tone(B + h * k) - TB) * keep, np.clip(q.core * 1.7, 0, 1) ** .75 * .95 * keep * (1 - np.clip(-disc(CX, CY, 17.5), 0, 1))      # the crystal ball lies above the channels
def born(q): r = np.hypot(X - RX, Y - CY); q.halo += np.exp(-np.maximum(r - 40, 0) / 30) * .5 * (r > 32)
def ring(q): [q.melt(ngon(x, y, 3, 4) + 1.5, 1.5, .9) for x, y in gems]
def anvil(q): q.melt(np.abs(ANVIL + .4), .8, .9); q.halo += np.clip(1 - np.abs(Y - 237) / 13, 0, 1) * (ANVIL < -1.5) * (Y < 247) * .10
def row(q): q.melt(np.abs(rowrim(0) + .2), .75, .9); q.halo += (rowrim(0) < -1) * .035
def crys(left): return lambda q: (np.add(q.halo, cry[0] * ((X < 300) == left), out=q.halo), np.add(q.core, cry[1] * ((X < 300) == left), out=q.core))
mid = lambda r: [(x, y, 9, .55, 14) for (x, y) in [((r[0][0] * (1 - t) + r[-1][0] * t), (r[0][1] * (1 - t) + r[-1][1] * t)) for t in (.15, .5, .85)]]
E = {"RUN0": (lambda q: q.melt(line(RUN[0]), 2.4), mid(RUN[0])), "RUN1": (lambda q: q.melt(line(RUN[1]), 2.4), mid(RUN[1])), "UP0": (lambda q: q.melt(line(UPS[0]), 1.5), mid(UPS[0])), "UP1": (lambda q: q.melt(line(UPS[1]), 1.5), mid(UPS[1])),
     "UP2": (lambda q: q.melt(line(UPS[2]), 1.5), mid(UPS[2])), "SOCKET": (lambda q: q.melt(np.abs(rect(SOCK[0] - 39.4, 180.6, 30.8, 30.8, 4)), .7, .8), ()), "GEMS": (ring, [(RX, CY, 40, .5, 40)]), "ANVIL": (anvil, [(306, 237, 30, .8, 40)]),
     "ROW": (row, [(69, 50, 26, .7, 30)]), "BAR": (lambda q: q.melt(rect(54, 58.5, 60, 3.4, 1) + 1.2, 1.2, .65), ()), "CRYSTAL0": (crys(True), [(158, 246, 30, .5, 36)]), "CRYSTAL1": (crys(False), [(446, 240, 40, .8, 46)]), "HEARTH": (lambda q: None, [(CX, CY, 34, 2.2, 60)]), "BORN": (born, [(RX, CY, 40, 2.4, 46)])}
SOFT = {"HEARTH", "BORN"}; P, AT = {}, {}                       # name -> picture; name -> its box in screen units
def cut(n):
    h, c = element(*E[n]); o = []
    for a, k in ((h, 4 if n in SOFT else 2), (c, 1)):
        a = np.clip(a - .012, 0, 1); ys, xs = np.nonzero(a.max(1))[0], np.nonzero(a.max(0))[0]
        if len(xs) == 0: continue
        q = 8; b = [xs[0] // q * q, ys[0] // q * q, min(PW, -(-xs[-1] // q) * q + q), min(PH, -(-ys[-1] // q) * q + q)]
        o.append((L(a[b[1]:b[3], b[0]:b[2]]).resize(((b[2] - b[0]) // k, (b[3] - b[1]) // k), Image.BOX), [float(v / Z) for v in (b[0], b[1], b[2] - b[0], b[3] - b[1])]))
    return n, o
L = lambda a: Image.fromarray((np.clip(a, 0, 1) * 255).round().astype(np.uint8), "L")
with ThreadPoolExecutor(2) as ex:
    for n, o in ex.map(cut, E):
        for k, (im, b) in zip("HC", o): P[f"{n}_{k}"] = im; AT[f"{n}_{k}"] = b
        print(n, [b for _, b in o])
def rad(n): y, x = np.mgrid[0:n, 0:n]; c = (n - 1) / 2; return np.hypot(x - c, y - c) / (n / 2), (x - c) / (n / 2), (y - c) / (n / 2)
r, x, y = rad(128); P["ORB"] = L(np.clip(1 - r, 0, 1) ** 2.2); P["ORB_HARD"] = L(np.clip((1 - r) * 1.6, 0, 1) ** 1.2); P["SPARK"] = L(np.clip(1 - (np.abs(x) ** .5 + np.abs(y) ** .5), 0, 1) ** .8 + np.clip(1 - r * 2.2, 0, 1) ** 2)
P["WHITE"] = Image.new("L", (16, 16), 255); P["LINE"] = L(np.clip(1.6 - np.abs(np.mgrid[0:16, 0:16][0] - 7.5) / 4.2, 0, 1)); q = np.mgrid[0:256, 0:64]; rr = (q[0] + .5) / 256; P["RAY"] = L(np.clip(1.05 - rr, 0, 1) * np.clip(1 - (np.abs(q[1] - 31.5) / 32 / (rr * .85 + .02)) ** 2, 0, 1))
r, x, y = rad(160); nz = np.sqrt(np.clip(1 - r ** 2, 0, 1)); edge = np.clip((1 - r) * 30, 0, 1)
for i in (0, 1): nn = noise(17 + i * 6, 9, 4, 2)[:160, :160]; k = np.clip(np.asarray(Image.fromarray(nn).resize((160, 160))) * 1.7 - .55, 0, 1); P[f"SWIRL{i}"] = L(k * nz * edge * .8)      # the soul inside the core: two of them turn against each other
P["GLASS"] = L((.20 + .55 * (1 - nz) ** 1.3) * edge); P["SHINE"] = L(np.clip(1 - np.hypot(x + .33, y + .36) / .27, 0, 1) ** 1.5 * .9)
bw, bh = 54, 11; g = rect(CX - bw / 2, 100 - bh / 2, bw, bh, 2.4); keep = Forge(); keep.h[:] = 0; keep.put(g, 4, 1.6, 2.4, BRASS, 1.1, .1); keep.put(g + 1.1, 5, 1.6, 1.4, (.20, .07, .42), .9, .1); keep.normals(); o = tone(keep.lit([(250, 20, 120, (1.5, 1.4, 1.7), 200)])); m = np.clip(.5 - g * Z, 0, 1)[..., None]
y0, x0 = int((100 - bh / 2 - 1) * Z), int((CX - bw / 2 - 1) * Z); GIVE = Image.fromarray((np.dstack([o * m, m])[y0:y0 + (bh + 2) * Z, x0:x0 + (bw + 2) * Z] * 255).round().astype(np.uint8), "RGBA")
# ---- letters: LA pictures, white times coverage; the dark edge is its own picture under the whole line
CH = "".join(map(chr, range(33, 127))); GL, F = [], {}
for z in (20, 30, 46, 64):
    f = ImageFont.truetype(HERE + "/fonts/Metamorphous-Regular.ttf", z); st = max(1, round(z * .05)); g = round(z * .2) + st + 1; rows = []
    for c in CH:
        a0, b0, a1, b1 = f.getbbox(c, anchor="ls", stroke_width=st); w, h = a1 - a0 + 2 * g, b1 - b0 + 2 * g; m = Image.new("L", (w, h)); ImageDraw.Draw(m).text((g - a0, g - b0), c, font=f, fill=255, anchor="ls"); e = Image.new("L", (w, h)); ImageDraw.Draw(e).text((g - a0, g - b0), c, font=f, fill=255, stroke_width=st, anchor="ls")
        from PIL import ImageFilter, ImageChops
        e = ImageChops.lighter(e.filter(ImageFilter.GaussianBlur(z * .08)).point(lambda v: min(255, int(v * 1.05))), e.point(lambda v: int(v * .85))); F[(z, c, 0)] = m; F[(z, c, 1)] = e; rows.append((c, w, h, a0 - g, b0 - g, f.getlength(c)))
    GL.append((z, -f.getbbox("H", anchor="ls")[1], f.getlength(" "), rows))
def pack(P, W):                                              # shelves, tallest first
    pos = {}; x = y = sh = 0
    for n, im in sorted(P.items(), key=lambda q: -q[1].height):
        if x + im.width + 2 > W: x = 0; y += sh + 2; sh = 0
        pos[n] = (x, y, im.width, im.height); x += im.width + 2; sh = max(sh, im.height)
    H_ = y + sh; at = Image.new("L", (W, H_)); [at.paste(im, pos[n][:2]) for n, im in P.items()]; return at, pos
def save(im, n): im.save(OUT + n + ".png", optimize=True); open(OUT + n + ".png.mcmeta", "w").write('{\n  "texture": {\n    "blur": true\n  }\n}\n'); print(n, im.size, im.mode, os.path.getsize(OUT + n + ".png") // 1024, "KB")
light, LP = pack(P, 2048); let, TP = pack(F, 1024); save(light, "light"); save(Image.merge("LA", (let, let)), "letters"); full = Image.new("RGBA", (PW, PH + GIVE.height + 2)); full.paste(BASE, (0, 0)); full.paste(GIVE, (0, PH + 2)); save(full, "base")
J = ["package com.newuniverse.nusmp.client.soulforge;", "", "/** Made by tools/soulforge_ui/bake.py, do not edit: where each picture lies in textures/gui/soulforge_menu/. H = the glow (coloured by the game), C = its white-hot middle, AT = where it belongs on the screen (menu units). No game class. */", "final class ForgeAtlas {", "    private ForgeAtlas() {}", "",
     f"    static final int W = {light.width}, H = {light.height}, LW = {let.width}, LH = {let.height}, BW = {full.width}, BH = {full.height};", f"    static final int[] GIVE = {{0, {PH + 2}, {GIVE.width}, {GIVE.height}}};"]
arr = lambda v: "{" + ", ".join(str(round(q)) for q in v) + "}"
J += [f"    static final int[] {n} = {arr(LP[n])};" for n in sorted(LP)] + [f"    static final int[] {n}_AT = {arr(AT[n])};" for n in AT]
J += ["    /** Letters, see client.ui.art.ArtInk.Letters. */", "    static final int[] SIZE = " + arr([g[0] for g in GL]) + ", CAP = " + arr([g[1] for g in GL]) + ", SPACE = " + arr([g[2] * 64 for g in GL]) + ";"]
for i, (z, _, _, rows) in enumerate(GL):
    v = []; [v.extend([*TP[(z, c, 0)][:2], *TP[(z, c, 1)][:2], w, h, l, t, adv * 64]) for c, w, h, l, t, adv in rows]; J.append(f"    private static int[] font{i}() {{ return new int[]{arr(v)}; }}")
J += ["    static final int[][] FONT = {" + ", ".join(f"font{i}()" for i in range(len(GL))) + "};", "}"]
d = HERE + "/../../src/main/java/com/newuniverse/nusmp/client/soulforge/"; os.makedirs(d, exist_ok=True); open(d + "ForgeAtlas.java", "w").write("\n".join(J) + "\n")
# ---- the wall: wider and taller than the menu, so every window shape is filled
import kit
kit.W, kit.H, kit.Z = 640, 360, 2; kit.PW, kit.PH = 1280, 720; Y, X = np.mgrid[0:720, 0:1280].astype(np.float32); kit.X, kit.Y = (X + .5) / 2 - 80, (Y + .5) / 2 - 45
def brick(self):
    h = noise(2, 26, 9, 3) * 1.1; br = np.zeros_like(h)
    for r in range(-2, 12):
        for c in range(-3, 11): br = np.maximum(br, np.clip(-rect(c * 62 + (r % 2) * 31, r * 31, 61, 30, 3) / 2.2, 0, 1))
    self.h = h + br * 2.2; self.alb = np.ones((720, 1280, 3), np.float32) * np.array(STONE) * (.6 + .8 * noise(3, 18, 5, 2))[..., None]; self.spec = np.full((720, 1280), .12, np.float32)
w = object.__new__(Forge); brick(w); w.normals(); im = tone(w.lit([(150, -60, 170, (.95, .92, 1.15), 210), (446, 240, 40, (.8, .4, 1.3), 60), (302, 98, 60, (.7, .35, 1.1), 90), (60, 300, 90, (.25, .5, .75), 110)])); save(Image.fromarray((im * 255).round().astype(np.uint8), "RGB").resize((960, 540), Image.LANCZOS), "wall")

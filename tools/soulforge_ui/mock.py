"""Pictures of the planned Soul Forge screen. python3 mock.py OUT_DIR VANILLA_ITEM_DIR   (vanilla item pictures are only read for the preview, they are not in the repo)
The whole screen is one relief: every shape writes height and material, then two lights and the glowing metal light it. Lettering: Metamorphous (SIL OFL, fonts/OFL.txt)."""
import math, os, random, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont
HERE = os.path.dirname(os.path.abspath(__file__)); T = HERE + "/../../src/main/resources/assets/anime_multiverse/textures/"
OUT, MC = sys.argv[1:3]; Z = int(os.environ.get("Z", 4)); W, H = 480, 270; PW, PH = W * Z, H * Z
Y, X = np.mgrid[0:PH, 0:PW].astype(np.float32); X = (X + .5) / Z; Y = (Y + .5) / Z
def blur(a, r):
    if a.ndim == 3: return np.dstack([blur(a[..., i], r) for i in range(a.shape[2])])
    g = lambda n, f: np.exp(-2 * (math.pi * f(n) * r * Z) ** 2); return np.fft.irfft2(np.fft.rfft2(a) * g(PH, np.fft.fftfreq)[:, None] * g(PW, np.fft.rfftfreq)[None], a.shape).astype(np.float32)
def noise(seed, *cells):
    R = np.random.RandomState(seed); o = 0; k = 1
    for c in cells: o = o + k * np.asarray(Image.fromarray(R.rand(int(H / c) + 3, int(W / c) + 3).astype(np.float32), "F").resize((PW, PH), Image.BICUBIC)); k *= .55
    return (o - o.min()) / (o.max() - o.min())
def rect(x, y, w, h, cut=0):                                 # signed distance, corners cut at 45 degrees
    dx, dy = np.abs(X - x - w / 2) - w / 2, np.abs(Y - y - h / 2) - h / 2; return np.maximum(np.maximum(dx, dy), (dx + dy + cut) * .7071)
def disc(x, y, r): return np.hypot(X - x, Y - y) - r
def ngon(x, y, r, n, turn=0): a = np.arctan2(Y - y, X - x) + turn; k = math.tau / n; return np.hypot(X - x, Y - y) * np.cos((a + k / 2) % k - k / 2) - r * math.cos(math.pi / n)
def poly(p):
    d = np.full(X.shape, 1e9, np.float32); s = np.ones(X.shape, np.float32)
    for (ax, ay), (bx, by) in zip(p, p[1:] + p[:1]):
        ex, ey = bx - ax, by - ay; wx, wy = X - ax, Y - ay; t = np.clip((wx * ex + wy * ey) / (ex * ex + ey * ey), 0, 1); d = np.minimum(d, np.hypot(wx - ex * t, wy - ey * t))
        a, b, c = Y >= ay, Y < by, ex * wy > ey * wx; s = np.where((a & b & c) | (~a & ~b & ~c), -s, s)
    return d * s
def line(pts): return np.minimum.reduce([(lambda ax, ay, bx, by: np.hypot(X - ax - (bx - ax) * (t := np.clip(((X - ax) * (bx - ax) + (Y - ay) * (by - ay)) / ((bx - ax) ** 2 + (by - ay) ** 2 + 1e-6), 0, 1)), Y - ay - (by - ay) * t))(*a, *b) for a, b in zip(pts, pts[1:])])
IRON, BRASS, STONE, HOLLOW = (.115, .108, .150), (.62, .40, .15), (.062, .052, .085), (.028, .020, .048)
class Forge:
    def __init__(s):
        s.h = noise(2, 26, 9, 3) * 1.1; s.alb = np.ones((PH, PW, 3), np.float32) * np.array(STONE) * (.6 + .8 * noise(3, 18, 5, 2))[..., None]; s.spec = np.full((PH, PW), .12, np.float32); s.glow = np.zeros((PH, PW, 3), np.float32)
        br = np.zeros_like(s.h)                               # the wall: big black bricks
        for r in range(9):
            for c in range(-1, 9): d = rect(c * 62 + (r % 2) * 31, r * 31, 61, 30, 3); br = np.maximum(br, np.clip(-d / 2.2, 0, 1))
        s.h += br * 2.2; s.dents = noise(5, 5, 2.4) * .75 + noise(6, 1.1) * .16
    def put(s, d, base, bevel, top, mat, spec=.8, rough=1.0):
        a = np.clip(.5 - d * Z, 0, 1); k = np.clip(-d / bevel, 0, 1); hh = base + top * np.sin(k * math.pi / 2) + s.dents * rough * k
        s.h = s.h * (1 - a) + hh * a; s.alb = s.alb * (1 - a[..., None]) + np.array(mat, np.float32) * a[..., None]; s.spec = s.spec * (1 - a) + spec * a
    def plate(s, d, base=4): s.put(d, base, 2.2, 3, BRASS, 1.1, .35); s.put(d + 2.6, base + 1, 1.2, 1.2, IRON, .85)
    def sink(s, d, base=1.5, rim=True):
        if rim: s.put(d - 1.6, base + 5, 1.2, 1.6, BRASS, 1.1, .2)
        s.put(d, base + 3, 3, -3, HOLLOW, .25, .3)
    def rivet(s, x, y, r=1.9, mat=BRASS): s.put(disc(x, y, r), 8, r, 2.4, mat, 1.2, .1)
    def melt(s, d, w, c, k=1.0):                              # metal that runs in a groove
        core = np.clip(1 - d / w, 0, 1); v = noise(11, 7, 3); t = np.clip(core * 1.5 * (.6 + .7 * v), 0, 1)[..., None]; c = np.array(c, np.float32)
        s.glow += k * (c * t * 1.25 + (t ** 4) * (1 - c * .3) * .8 + c * (np.exp(-np.maximum(d - w, 0) / 4.5) * .20)[..., None])
    def groove(s, d, w): a = np.clip(.5 - (d - w) * Z, 0, 1); s.h -= a * 2.4; s.alb *= (1 - .75 * a)[..., None]
    def light(s, lamps):
        gy, gx = np.gradient(s.h * Z * .55); n = np.dstack([-gx, -gy, np.ones_like(gx)]); n /= np.linalg.norm(n, axis=2, keepdims=True)
        ao = np.clip(1 - np.maximum(blur(s.h, 3.5) - s.h, 0) * .20, .25, 1) * np.clip(1 - np.maximum(blur(s.h, 1.0) - s.h, 0) * .22, .4, 1); o = s.alb * .30
        for x, y, z, c, reach in lamps:
            lx, ly, lz = x - X, y - Y, z - s.h; r = np.sqrt(lx * lx + ly * ly + lz * lz); f = 1 / (1 + (r / reach) ** 2); l = np.dstack([lx / r, ly / r, lz / r]); df = np.clip((n * l).sum(2), 0, 1)
            hv = l + np.array([0, 0, 1]); hv /= np.linalg.norm(hv, axis=2, keepdims=True); sp = np.clip((n * hv).sum(2), 0, 1) ** 26 * s.spec
            o = o + (s.alb * (df * f)[..., None] + (s.alb * .75 + .055) * (sp * f)[..., None] * 1.6) * np.array(c)
        o = o * ao[..., None] + s.glow + blur(np.clip(s.glow - .25, 0, 2), 5) * .55 + blur(np.clip(s.glow - .45, 0, 2), 16) * .5
        o = o / (1 + np.maximum(o - .8, 0) * .8); return Image.fromarray((np.clip(o * 1.06 - .012, 0, 1) ** (1 / 1.5) * 255).astype(np.uint8), "RGB")
def crystal(s, x, y, size, seed, c):
    R = random.Random(seed)
    for i in sorted(range(7), key=lambda i: -abs(i - 3)):
        a = -math.pi / 2 + (i - 3) * .27 + R.uniform(-.08, .08); L = size * (1 - .14 * abs(i - 3)) * R.uniform(.8, 1.1); w = size * R.uniform(.09, .14); ux, uy = math.cos(a), math.sin(a); q = lambda u, v: (x + (i - 3) * size * .10 + ux * u - uy * v, y + uy * u + ux * v)
        for v0, v1, k in ((-w, -.1 * w, .95), (-.1 * w, w, .42)):
            d = poly([q(0, v0), q(L * .8, v0), q(L, (v0 + v1) * .1), q(L * .8, v1), q(0, v1)]); m = np.clip(.5 - d * Z, 0, 1)[..., None]; f = np.clip(((X - x) * ux + (Y - y) * uy) / L, 0, 1)[..., None]
            s.glow = s.glow * (1 - m) + m * (np.array(c) * k * (.10 + .75 * f ** 1.5) + f ** 6 * .30 * k); s.alb = s.alb * (1 - m) + m * .05; s.h = s.h * (1 - m[..., 0]) + m[..., 0] * 7
FT = HERE + "/fonts/Metamorphous-Regular.ttf"
def text(im, x, y, t, size, col, mid=True, room=None, glow=None):
    f = ImageFont.truetype(FT, round(size * Z))
    while room and f.getlength(t) > room * Z: size *= .96; f = ImageFont.truetype(FT, round(size * Z))
    x0 = x * Z - (f.getlength(t) / 2 if mid else 0); m = Image.new("L", im.size); ImageDraw.Draw(m).text((x0, y * Z), t, font=f, fill=255, anchor="ls"); sh = m.filter(ImageFilter.MaxFilter(5)).filter(ImageFilter.GaussianBlur(2.2)).point(lambda v: min(255, int(v * 1.15)))
    im.paste((5, 2, 12), (0, 0), sh)
    if glow: g = m.filter(ImageFilter.GaussianBlur(9)); im.paste(glow, (0, 0), g.point(lambda v: int(v * .75)))
    hi, lo = [tuple(min(255, int(c * k)) for c in col) for k in (1.12, .78)]; k = np.clip((np.arange(PH) - (y * Z - size * Z * .75)) / (size * Z * .85), 0, 1)[:, None, None]; g = np.array(hi) * (1 - k) + np.array(lo) * k
    im.paste(Image.fromarray(np.broadcast_to(g, (PH, PW, 3)).astype(np.uint8), "RGB"), (0, 0), m)
def icon(im, f, x, y, s, k=1.0, shape=None):
    a = Image.open(f).convert("RGBA"); a = a.crop((0, 0, a.width, a.width)); p = round(s * Z); a = a.resize((p, p), Image.NEAREST if p >= a.width else Image.LANCZOS); m = a.getchannel("A")
    if k < 1: a = Image.fromarray((np.asarray(a.convert("L").convert("RGB"), float) * np.array([.62, .5, .95]) * k).astype(np.uint8), "RGB")
    if shape == "round": q = Image.new("L", (p * 2, p * 2)); ImageDraw.Draw(q).ellipse((2, 2, p * 2 - 2, p * 2 - 2), fill=255); m = q.resize((p, p), Image.LANCZOS)
    im.paste(a.convert("RGB"), (round(x * Z - p / 2), round(y * Z - p / 2)), m)
SKILL = lambda n: T + f"skill/{n}.png"
VIO, GOLD, CY, RED, INK, DIM = (.62, .30, 1.0), (1.0, .70, .26), (.30, .80, 1.0), (255, 120, 120), (236, 226, 255), (158, 142, 190)
ROWS = [("new_order", "New Order", "Ready", 1.0), ("summoner", "Summoner", "Not all here yet", 1.0), ("book_maker", "Book Maker", "Mastery 74%", .74), ("argonaut", "Argonaut", "Mastery 31%", .31), ("unlimited_gacha", "Unlimited Gacha", "Mastery 12%", .12)]
CX, CYY, LX, RX = 302, 98, 204, 400
def star(im, x, y, r, c, k=1.0):
    d = np.asarray(im, float) / 255; ax, ay = np.abs(X - x) / r, np.abs(Y - y) / r; v = np.clip(1 - (ax ** .5 + ay ** .5), 0, 1) ** .8 + np.clip(1 - np.hypot(ax, ay) * 2.2, 0, 1) ** 2; im.paste(Image.fromarray((np.clip(d + v[..., None] * np.array(c) * k, 0, 1) * 255).astype(np.uint8), "RGB"))
def screen(state):
    ready = state != "missing"; pick = 0 if ready else 1; hot = VIO if state != "born" else GOLD; base, ult, bn, un, item, iname, need, have = [("new_order", "themis", "New Order", "Themis", "enchanted_book", "Enchanted Book", 1, 1), ("summoner", "lord_of_summons", "Summoner", "Lord of Summons", "ender_eye", "Eye of Ender", 8, 3)][pick]
    s = Forge()
    # title lintel, the board of skills, the shelf of offerings
    s.plate(poly([(150, 6), (454, 6), (466, 17), (454, 29), (150, 29), (138, 17)]), 5)
    s.plate(rect(10, 6, 118, 258, 8)); [s.rivet(x, y) for x in (18, 120) for y in (14, 256)]
    for i in range(5): on = i == pick; d = poly([(18, 37 + i * 43), (24, 31 + i * 43), (114, 31 + i * 43), (120, 37 + i * 43), (120, 63 + i * 43), (114, 69 + i * 43), (24, 69 + i * 43), (18, 63 + i * 43)]); s.put(d, 7, 1.4, 1.7, BRASS if on else (.2, .18, .26), 1.0, .2); s.put(d + 1.5, 7.6, 1.2, .8, (.17, .13, .27) if on else (.085, .08, .115), .6); s.sink(rect(24, 38 + i * 43, 24, 24, 0), 6, False); (s.melt(np.abs(d + .2), .75, hot, .9) if on else None)
    for i, r in enumerate(ROWS):
        y = 58.5 + i * 43; s.groove(rect(54, y, 60, 3.4, 1), 0)
        s.melt(np.maximum(rect(54, y, 60, 3.4, 1), X - 54 - 60 * r[3]) + 1.2, 1.2, CY if r[3] < 1 else hot, .65)
    # the hearth: three moulds joined by a channel
    s.put(poly([(150, 58), (174, 38), (430, 38), (454, 58), (454, 150), (436, 164), (168, 164), (150, 150)]), 3, 5, 3, (.085, .072, .115), .5, 1.6)
    runs = [[(LX, CYY), (CX, CYY)], [(CX, CYY), (RX, CYY)]]; sock = [(208, 196), (302, 196), (396, 196)]; ups = [[(208, 180), (208, 170), (278, 146), (CX - 12, CYY + 22)], [(302, 180), (302, CYY + 20)], [(396, 180), (396, 170), (326, 146), (CX + 12, CYY + 22)]]
    for r in runs + ups: s.groove(line(r), 2.6 if r in runs else 1.7)
    met = [True, ready, ready]; used = state == "born"
    for r, ok in zip(ups, met): (s.melt(line(r), 1.5, hot) if ok else None)
    s.melt(line(runs[0]), 2.4, hot)
    if ready: s.melt(line(runs[1]), 2.4, hot)
    s.plate(ngon(LX, CYY, 38, 8, math.pi / 8), 7); s.sink(ngon(LX, CYY, 28, 8, math.pi / 8), 5); s.plate(ngon(RX, CYY, 46, 12, math.pi / 12), 7); s.sink(disc(RX, CYY, 32.5), 5)
    for i in range(8): a = i * math.tau / 8; s.rivet(LX + 32.2 * math.cos(a), CYY + 32.2 * math.sin(a), 1.3)
    for i in range(12):
        a = i * math.tau / 12; x, y = RX + 38.8 * math.cos(a), CYY + 38.8 * math.sin(a); s.groove(ngon(x, y, 3, 4), 0)
        if ready: s.melt(ngon(x, y, 3, 4) + 1.5, 1.5, hot, .9)
    # the core on its ring
    s.put(np.abs(disc(CX, CYY, 23)) - 2.6, 8, 1.6, 2.2, BRASS, 1.2, .2)
    for i in range(16): a = i * math.tau / 16 + .1; s.melt(disc(CX + 23 * math.cos(a), CYY + 23 * math.sin(a), 0), 1.0, hot, .9)
    r = np.hypot(X - CX, Y - CYY); k = np.clip(1 - r / 16.5, 0, 1) ** .55; a = np.clip(.5 - (r - 16.5) * Z, 0, 1)[..., None]; sw = noise(17, 9, 4, 2); nz = np.sqrt(np.clip(1 - (r / 16.5) ** 2, 0, 1)); hi = np.clip(1 - np.hypot(X - CX + 5.5, Y - CYY + 6) / 4.5, 0, 1) ** 1.5
    ball = np.array(hot) * (.16 + .55 * (1 - nz) ** 1.2 + .75 * np.clip(sw * 1.5 - .45, 0, 1) * nz)[..., None] + ((k ** 5) * (.5 if ready else .12))[..., None] + hi[..., None] * .75; s.glow = s.glow * (1 - a) + a * ball * (1 if ready else .72); s.alb *= 1 - a * .9
    # shelf
    s.plate(rect(150, 172, 304, 50, 6)); [s.rivet(x, y) for x in (158, 446) for y in (180, 214)]
    for (x, y), ok in zip(sock, met):
        s.sink(rect(x - 38, y - 14, 28, 28, 4), 6)
        if ok: s.melt(np.abs(rect(x - 39.4, y - 15.4, 30.8, 30.8, 4)), .7, hot, .8)
    # the anvil that is the button
    av = poly([(186, 232), (228, 230), (228, 228), (384, 228), (384, 246), (346, 247), (334, 254), (340, 259), (358, 262), (358, 267), (246, 267), (246, 262), (264, 259), (270, 254), (258, 247), (226, 245), (206, 240)])
    s.put(av, 5, 3.4, 4.5, (.17, .155, .23), 1.2, .8)
    if ready: s.melt(np.abs(av + .4), .8, hot, .9); s.glow += (np.clip(1 - np.abs(Y - 237) / 13, 0, 1) * (av < -1.5) * (Y < 247))[..., None] * np.array(hot) * .10
    crystal(s, 446, 272, 44, 4, hot); crystal(s, 158, 272, 32, 9, hot)
    if state == "born": s.glow += np.array(GOLD) * (np.exp(-np.hypot(X - RX, Y - CYY) / 44) * .55)[..., None]; an = np.arctan2(Y - CYY, X - RX); ry = np.clip(np.sin(an * 17 + 1.3 * np.sin(an * 5)) - .25, 0, 1); s.glow += np.array((1, .82, .5)) * (ry * np.exp(-np.maximum(np.hypot(X - RX, Y - CYY) - 40, 0) / 60) * (np.hypot(X - RX, Y - CYY) > 44) * .40)[..., None]
    im = s.light([(150, -60, 170, (.95, .92, 1.15), 210), (CX, CYY, 34, tuple(v * (2.6 if ready else 1.5) for v in hot), 60), (RX if state == "born" else 446, CYY if state == "born" else 240, 40, tuple(v * 1.5 for v in hot), 46), (60, 300, 90, (.25, .5, .75), 110)])
    text(im, 302, 21.5, "Soul Forge", 12, (255, 226, 160), glow=(150, 80, 255) if state != "born" else (255, 170, 60)); text(im, 69, 23, "Your Unique Skills", 7.2, (255, 226, 160))
    for i, (f, n, w, m) in enumerate(ROWS): y = i * 43; w, n, f = ("Changed", un, ult) if state == "born" and i == pick else (w, n, f); icon(im, SKILL(f), 36, 50 + y, 24, .8 if m < 1 and i != pick else 1); text(im, 54, 46 + y, n, 6.6, INK if i == pick or m == 1 else DIM, False, 62); text(im, 54, 55 + y, w, 5, (150, 235, 170) if w in ("Ready", "Changed") else (255, 196, 110) if m == 1 else DIM, False, 62)
    icon(im, SKILL(base), LX, CYY, 40 if state != "born" else 40, 1 if state != "born" else .45)
    icon(im, SKILL(ult), RX, CYY, 64, 1 if ready else .30, "round")
    text(im, LX, 148, bn, 8, INK, room=86); text(im, LX, 157, "Unique Skill", 5.2, DIM); text(im, RX, 154, un, 9.5, (255, 214, 130), room=100, glow=(150, 80, 255) if state != "born" else (255, 170, 60)); text(im, RX, 162, "Ultimate Skill", 5.2, DIM)
    if state != "born": text(im, CX, 53, "This skill is ready to change" if ready else "Something is still missing", 6, (190, 170, 255) if ready else (255, 196, 110))
    else: text(im, 290, 53, "The skill has changed", 7, (255, 226, 160), glow=(255, 170, 60))
    for (x, y), ok, (f, n, c, sub) in zip(sock, met, [(SKILL(base), "Mastery", "100%", "full"), (T + "item/genesis_core.png", "Your Soul", "used" if used else "1 / 1" if ready else "0 / 1", "Genesis Core" if ready else "Give 5 hearts"), (f"{MC}/{item}.png", iname, "used" if used else f"{have} / {need}", "offering")]):
        if not used or n == "Mastery": icon(im, f, x - 24, y, 24, 1 if ok else .85)
        text(im, x - 5, y - 5, n, 5.8, INK, False, 50); text(im, x - 5, y + 4, c, 7, (150, 235, 170) if ok else RED, False)
        if not ok and sub.startswith("Give"): q = Image.new("L", im.size); ImageDraw.Draw(q).rounded_rectangle([v * Z for v in (x - 6, y + 6.5, x + 45, y + 15.5)], 8, fill=255); im.paste((92, 48, 160), (0, 0), q); text(im, x + 19.5, y + 13, sub, 5.2, (255, 240, 255), room=46)
        else: text(im, x - 5, y + 12, sub, 5, DIM, False)
    text(im, 310, 242, {"ready": "Forge the Ultimate", "missing": "Not ready yet", "born": "Done"}[state], 9.5 if ready else 8, (255, 240, 214) if ready else (120, 108, 146), glow=(170, 90, 255) if state == "ready" else (255, 170, 60) if ready else None)
    R = random.Random(8)
    for i in range(46 if ready else 16): star(im, R.gauss(CX if state != "born" else RX, 70), R.uniform(30, 250), R.uniform(1.2, 3.6), tuple(min(1, v + .25) for v in hot), R.uniform(.4, 1))
    if state == "born": star(im, RX, CYY - 34, 26, (1, .95, .8), 1); star(im, RX + 30, CYY + 14, 13, (1, .9, .7), .9)
    return im
if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    for n in sys.argv[3:] or ("missing", "ready", "born"): screen(n).save(f"{OUT}/{n}.png")

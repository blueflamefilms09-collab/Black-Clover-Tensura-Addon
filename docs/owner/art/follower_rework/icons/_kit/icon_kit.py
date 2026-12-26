"""Shared icon kit for the 17 gacha follower families. Usage and rules: README.md next to this file.
All drawings are our own. Shapes are painted 8x too big, shrunk by majority vote (so colours stay clean), then outlined.
Self-check + picture of every part:  python icon_kit.py <out.png>"""
from collections import namedtuple
from math import sin, cos, pi, tau, hypot
import json, os, random, sys
import numpy as np
from PIL import Image, ImageChops, ImageDraw, ImageFilter, ImageFont

F, Z, TICKS = 16, 8, 3
K, W = (10, 10, 18), (255, 253, 244)
GOLD, STEEL, BONE = (255, 200, 72), (206, 214, 232), (226, 216, 196)
KINDS = ("Extra", "Passive", "Unique", "Ultimate")
MOVING = ("Unique", "Ultimate")                     # the owner's rule: nothing else moves
REPO = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), *[".."] * 6))
MOD_ICONS = os.path.join(REPO, "src/main/resources/assets/anime_multiverse/textures/skill")


# ---------------------------------------------------------------- colour and timing
def mix(a, b, t):
    t = max(0, min(1, t)); return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))
def lit(c, k=.45): return mix(c, (255, 250, 228), k)      # light side: a little warm
def dim(c, k=.42): return mix(c, (22, 12, 58), k)         # dark side: a little violet, never grey
def ease(u): u = max(0, min(1, u)); return u * u * (3 - 2 * u)
def pop(u): u = max(0, min(1, u)); return 1 - (1 - u) ** 3
def span(f, a, b): return max(0, min(1, (f - a) / (b - a)))   # 0..1 while f goes from a to b


# ---------------------------------------------------------------- the pen
class Pen:
    """Draws in 32x32 units on a big sheet. One Pen = one outlined object; use a new Pen for each thing that must read apart."""
    def __init__(s): s.im = Image.new("RGBA", (32 * Z, 32 * Z)); s.d = ImageDraw.Draw(s.im)
    def poly(s, pts, c): s.d.polygon([(x * Z, y * Z) for x, y in pts], fill=c + (255,))
    def rect(s, x0, y0, x1, y1, c, rad=0): s.d.rounded_rectangle((x0 * Z, y0 * Z, x1 * Z - 1, y1 * Z - 1), rad * Z, fill=c + (255,))
    def oval(s, x, y, r, c, ry=None): ry = ry or r; s.d.ellipse(((x - r) * Z, (y - ry) * Z, (x + r) * Z, (y + ry) * Z), fill=c + (255,))
    def line(s, pts, c, w=1):
        s.d.line([(x * Z, y * Z) for x, y in pts], fill=c + (255,), width=max(1, int(w * Z)), joint="curve")
        for x, y in pts: s.oval(x, y, w / 2, c)
    def cut(s, x, y, r, ry=None): ry = ry or r; s.d.ellipse(((x - r) * Z, (y - ry) * Z, (x + r) * Z, (y + ry) * Z), fill=(0, 0, 0, 0))   # a real hole
    def limb(s, pts, c, w):                               # arm, leg, handle: dark side low, light side high
        s.line(pts, dim(c), w); s.line([(x - w * .12, y - w * .12) for x, y in pts], c, w * .74); s.line([(x - w * .25, y - w * .25) for x, y in pts], lit(c, .3), w * .28)
    def ball(s, x, y, r, c): s.oval(x, y, r, dim(c)); s.oval(x - r * .13, y - r * .15, r * .84, c); s.oval(x - r * .28, y - r * .32, r * .48, lit(c)); s.oval(x - r * .38, y - r * .44, r * .2, W)
    def box(s, x, y, w, h, c, d=2):                       # a block: front, lit top, dark side
        s.rect(x, y, x + w, y + h, c); s.poly([(x, y), (x + d, y - d), (x + w + d, y - d), (x + w, y)], lit(c)); s.poly([(x + w, y), (x + w + d, y - d), (x + w + d, y + h - d), (x + w, y + h)], dim(c))
    def star(s, x, y, r, c, a=0, sq=1, n=5, inner=.44):   # faceted star: every point has a lit and a dark half
        q = [(x + sin(a + i * pi / n) * (r if i % 2 == 0 else r * inner) * sq, y - cos(a + i * pi / n) * (r if i % 2 == 0 else r * inner)) for i in range(2 * n)]
        for i in range(2 * n):
            u, v = q[i], q[(i + 1) % (2 * n)]; m = ((u[0] + v[0]) / 2 - x, (u[1] + v[1]) / 2 - y); L = (-m[0] * .55 - m[1] * .83) / (hypot(*m) or 1); side = .5 if i % 2 == 0 else -.5
            k = L + side; s.poly([(x, y), u, v], lit(c, .72) if k > .85 else lit(c, .35) if k > .25 else c if k > -.4 else dim(c, .34) if k > -.95 else dim(c, .6))


def shrink(big, outline=True):
    a = np.asarray(big, dtype=np.int64).reshape(32, Z, 32, Z, 4).transpose(0, 2, 1, 3, 4).reshape(32, 32, Z * Z, 4)
    on = a[..., 3] > 127; code = np.where(on, a[..., 0] << 16 | a[..., 1] << 8 | a[..., 2], -1)
    votes = ((code[..., None, :] == code[..., :, None]) & on[..., None, :]).sum(-1); best = np.take_along_axis(code, votes.argmax(-1)[..., None], -1)[..., 0]
    m = on.sum(-1) >= Z * Z * .46; out = np.zeros((32, 32, 4), np.uint8)
    if outline:
        p = np.pad(m, 1); out[p[:-2, 1:-1] | p[2:, 1:-1] | p[1:-1, :-2] | p[1:-1, 2:]] = K + (255,)
    for i, sh in enumerate((16, 8, 0)): out[..., i][m] = (best[m] >> sh) & 255
    out[..., 3][m] = 255; return Image.fromarray(out, "RGBA")


def px(im, rows, x, y, col, outline=True):               # exact pixels from a text map
    m = {(i, r): ch for r, row in enumerate(rows) for i, ch in enumerate(row) if ch != "."}; x, y = round(x), round(y)
    def pt(i, r, c):
        if 0 <= x + i < im.width and 0 <= y + r < im.height: im.putpixel((x + i, y + r), c + (255,))
    if outline: [pt(i + a, r + b, K) for i, r in m for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)) if (i + a, r + b) not in m]
    for (i, r), ch in m.items(): pt(i, r, col[ch])


# ---------------------------------------------------------------- scene, background, frames
class Scene:
    """One frame of one icon. color = rim (and sky, unless sky is given: use it when the follower's clothes have the rim's colour). s.im = picture, s.e = draw on the light layer (added at the end, soft edge), s.t = 0..1."""
    def __init__(s, kind, color, f=0, back="plain", floor=None, sky=None):
        assert kind in KINDS, kind
        s.kind, s.color, s.f, s.t = kind, color, f, f / F; s.im = background(sky or color, back, s.t); s.light = Image.new("RGB", (32, 32)); s.e = ImageDraw.Draw(s.light)
        if floor: d = ImageDraw.Draw(s.im); d.rectangle((3, 27, 28, 28), fill=dim(floor, .3)); d.line((3, 26, 28, 26), fill=floor)
    def put(s, pen, outline=True): s.im.alpha_composite(shrink(pen.im, outline)); return Pen()
    def paste(s, layer, dx=0, dy=0, alpha=1.0):
        if alpha < 1: layer = layer.copy(); layer.putalpha(layer.split()[3].point(lambda v: int(v * alpha)))
        q = Image.new("RGBA", (32, 32)); q.paste(layer, (round(dx), round(dy))); s.im.alpha_composite(q)
    def bake(s):                                          # add the light now, so whatever is drawn next stays in front of it and keeps its own colours
        s.im = ImageChops.add(ImageChops.add(s.im.convert("RGB"), s.light), s.light.filter(ImageFilter.GaussianBlur(1.1))).convert("RGBA"); s.light = Image.new("RGB", (32, 32)); s.e = ImageDraw.Draw(s.light)
    def done(s): s.bake(); b = s.im.convert("RGB"); frame(b, s.kind, s.color, s.f); return b


def background(c, style="plain", t=0):
    a, b = mix(c, (24, 28, 62), .66), mix(c, (8, 8, 20), .9); im = Image.new("RGBA", (32, 32)); q = im.load()
    for y in range(32):
        for x in range(32):
            r = hypot(x - 15.5, y - 15) // 2 * 2 / 17
            if style == "rays": r -= .2 * (sin(8 * np.arctan2(y - 15, x - 15.5) + tau * t) > .2)
            q[x, y] = mix(a, b, r) + (255,)
    if style == "stars":
        R = random.Random(7)
        for i in range(15): k = .5 + .5 * sin(tau * (t + i / 15)); q[R.randrange(4, 28), R.randrange(4, 28)] = mix(mix(a, W, .3), W, .55 * k) + (255,)
    return im


def frame(im, kind, c, f=0):
    """Extra/Passive: one plain bevelled rim. Unique: double rim, white studs, a light that runs round. Ultimate: gold rim with claws and gems in the follower's colour."""
    d = ImageDraw.Draw(im); R = lambda i, col: d.rectangle((i, i, 31 - i, 31 - i), outline=col); P = lambda q, col: [d.point(v, fill=col) for v in q]; R(0, K)
    ring = lambda i: [(x, i) for x in range(i, 32 - i)] + [(31 - i, y) for y in range(i + 1, 32 - i)] + [(x, 31 - i) for x in range(30 - i, i - 1, -1)] + [(i, y) for y in range(30 - i, i, -1)]
    corner = lambda i: [(i, i), (31 - i, i), (i, 31 - i), (31 - i, 31 - i)]
    if kind in ("Extra", "Passive"):
        m = mix(c, (150, 156, 172), .35); R(1, m); d.line((1, 1, 30, 1), fill=lit(m, .5)); d.line((1, 1, 1, 30), fill=lit(m, .3)); d.line((1, 30, 30, 30), fill=dim(m)); d.line((30, 2, 30, 30), fill=dim(m)); R(2, K); P(corner(1), K)
        if kind == "Passive": P([(14, 30), (15, 30), (16, 30), (17, 30), (14, 1), (15, 1), (16, 1), (17, 1)], K)
        return
    if kind == "Unique":
        R(1, dim(c, .45)); R(2, c); R(3, mix(c, K, .78)); P(corner(1), W); P([(15, 1), (16, 1), (15, 30), (16, 30), (1, 15), (1, 16), (30, 15), (30, 16)], W); rr, base = ring(2), c
    else:
        g = GOLD; R(1, lit(g, .3)); d.line((1, 30, 30, 30), fill=dim(g, .3)); d.line((30, 1, 30, 30), fill=dim(g, .3)); R(2, mix(g, (150, 70, 20), .45)); R(3, mix(c, K, .55)); rr, base = ring(1), lit(g, .3)
        for sx in (0, 1):
            for sy in (0, 1):
                X = lambda v: 31 - v if sx else v
                Y = lambda v: 31 - v if sy else v
                P([(X(a), Y(b)) for a, b in ((4, 2), (5, 2), (6, 2), (2, 4), (2, 5), (2, 6), (3, 3), (4, 3), (3, 4))], g); P([(X(7), Y(2)), (X(2), Y(7)), (X(4), Y(4)), (X(5), Y(3)), (X(3), Y(5))], K); P([(X(1), Y(1)), (X(2), Y(2))], W)
        k = .5 + .5 * sin(tau * f / F)
        for x, y in ((15, 1), (15, 29), (1, 15), (29, 15)):            # four gems, breathing
            d.rectangle((x - 1, y - 1, x + 2, y + 2), fill=K); d.rectangle((x, y, x + 1, y + 1), fill=mix(c, W, .15 + .3 * k)); d.point((x, y), fill=W); d.point((x + 1, y + 1), fill=dim(c, .3))
    n = len(rr); p = int(f / F * n)
    for j in range(2 if kind == "Ultimate" else 1):
        for q in range(7): x, y = rr[(p + j * n // 2 - q) % n]; d.point((x, y), fill=mix(W, base, q / 7))


# ---------------------------------------------------------------- props (all take a Pen first)
def tongue(p, x, y, h, w, t, cs=((206, 48, 24), (255, 132, 34), (255, 228, 120))):       # solid flame, three layers
    for c, k in zip(cs, (1, .72, .42)):
        q, g, s = w * k / 2, h * k, sin(tau * t); p.poly([(x - q * .7, y), (x - q, y - g * .35), (x - q * .5 + s * .5, y - g * .66), (x + s * 1.3, y - g), (x + q * .7 + s * .4, y - g * .55), (x + q, y - g * .28), (x + q * .7, y)], c)
def shard(p, x, y, tx, ty, w, c=(120, 200, 244)):                 # crystal or spike from foot to tip
    dx, dy = tx - x, ty - y; L = hypot(dx, dy) or 1; nx, ny = -dy / L * w / 2, dx / L * w / 2
    if nx > 0: nx, ny = -nx, -ny
    mx, my = x + dx * .6, y + dy * .6
    p.poly([(x + nx, y + ny), (mx + nx, my + ny), (tx, ty), (mx - nx, my - ny), (x - nx, y - ny)], dim(c)); p.poly([(x + nx, y + ny), (mx + nx, my + ny), (tx, ty), (x, y)], c); p.poly([(x + nx, y + ny), (mx + nx, my + ny), (tx, ty), (mx + nx * .4, my + ny * .4), (x + nx * .5, y + ny * .5)], lit(c, .65))
def slash(p, x, y, r, a0, a1, w, c, core=True):                   # crescent cut round (x, y); angles: 0 = down, pi/2 = right, pi = up; thin at both ends
    for col, k in ((dim(c, .25), 1), (c, .72), (lit(c, .85), .36)) if core else ((c, 1),):
        o, n = [], []
        for i in range(17): u = i / 16; a = a0 + (a1 - a0) * u; h = w * k * sin(pi * u ** .8) ** .8; o.append((x + sin(a) * r, y + cos(a) * r)); n.append((x + sin(a) * (r - h), y + cos(a) * (r - h)))
        p.poly(o + n[::-1], col)
SMALL_STAR = {9: ["....L....", "....LS...", "...LLS...", "LLLLSSSDD", ".LLSSSDD.", "..LSSSD..", "..SSSSD..", ".SSS.DDD.", ".S.....D."], 7: ["...L...", "..LLS..", "LLLSSDD", ".LSSSD.", ".SSSDD.", ".S...D."], 5: ["..L..", "LLSDD", ".SSD.", ".S.D."]}
def small_star(im, x, y, c, size=7):                      # below 10 pixels the pen blurs a star: this one is placed pixel by pixel
    m = SMALL_STAR[size]; px(im, m, x - size / 2, y - len(m) / 2, {"L": lit(c, .7), "S": c, "D": dim(c, .4)})
def cut(p, x, y, a, ln, w, c, bend=2.5):                          # the same cut laid through a point: middle (x, y), direction a, length ln
    dx, dy = sin(a), cos(a)
    for col, k in ((dim(c, .25), 1), (c, .7), (lit(c, .85), .34)):
        o, n = [], []
        for i in range(17): u = i / 16; m = ln * (u - .5); b = bend * (1 - (2 * u - 1) ** 2); h = w * k * sin(pi * u) ** .8; o.append((x + dx * m + dy * b, y + dy * m - dx * b)); n.append((x + dx * m + dy * (b - h), y + dy * m - dx * (b - h)))
        p.poly(o + n[::-1], col)
def beam(p, x0, y0, x1, y1, w, c, t=0):                           # beam with a waving edge and a white heart; flares at the start
    dx, dy = x1 - x0, y1 - y0; L = hypot(dx, dy) or 1; nx, ny = -dy / L, dx / L
    for col, k in ((dim(c, .3), 1), (c, .74), (lit(c, .85), .4)):
        o, n = [], []
        for i in range(17): u = i / 16; h = w * k / 2 * min(1, .45 + u * 3) * (1 + .16 * sin(tau * (t * 2 - u * 2))); o.append((x0 + dx * u + nx * h, y0 + dy * u + ny * h)); n.append((x0 + dx * u - nx * h, y0 + dy * u - ny * h))
        p.poly(o + n[::-1], col); p.oval(x0, y0, w * k * .5, col)
def burst(p, x, y, r, c, n=8, a=0):                               # hit flash: spiky star, three layers
    for col, k in ((dim(c, .15), 1), (lit(c, .3), .72), (W, .45)): p.poly([(x + sin(a + i * pi / n) * r * k * (1 if i % 4 == 0 else .74 if i % 2 == 0 else .42), y - cos(a + i * pi / n) * r * k * (1 if i % 4 == 0 else .74 if i % 2 == 0 else .42)) for i in range(2 * n)], col)
def shield(p, x, y, w, h, c, rim=GOLD, tower=False):              # w, h = half sizes; kite or tower shield
    def shape(k): W2, H = w * k, h * k; return [(x - W2, y - H), (x + W2, y - H), (x + W2, y + H), (x - W2, y + H)] if tower else [(x - W2, y - H), (x, y - H * 1.12), (x + W2, y - H), (x + W2, y + H * .2), (x, y + H), (x - W2, y + H * .2)]
    p.poly(shape(1), rim); k = 1 - 1.1 / w; p.poly(shape(k), c); q = shape(k); p.poly([(x, q[0][1]), (q[1 if tower else 2][0], q[0][1]), (q[1 if tower else 2][0], y + h * k * (1 if tower else .2)), (x, y + h * k)], dim(c, .32)); p.rect(x - w * k, y - h * k, x - w * k + .9, y + h * .15, lit(c, .5))
def moon(p, x, y, r, c, bite=.55):                                # crescent moon; bite 0 = full moon
    p.oval(x, y, r, dim(c, .25)); p.oval(x - r * .07, y - r * .07, r * .9, c); p.oval(x - r * .3, y - r * .3, r * .34, lit(c, .6)); p.oval(x + r * .3, y + r * .34, r * .2, dim(c, .18))
    if bite: p.cut(x + r * bite, y - r * bite * .45, r * .86)
def bolt(p, pts, c, w=1.6): p.line(pts, dim(c, .2), w); p.line(pts, lit(c, .75), w * .5)     # lightning along points
def zigzag(x0, y0, x1, y1, seed, n=5, amp=2): r = random.Random(seed); return [(x0 + (x1 - x0) * i / n + (r.uniform(-amp, amp) if 0 < i < n else 0), y0 + (y1 - y0) * i / n + (r.uniform(-amp, amp) if 0 < i < n else 0)) for i in range(n + 1)]
def ring(p, x, y, r, ry, c, w=1.4, half=None):                    # tilted ring; half "back" first, then the thing inside, then half "front"
    a, b = {None: (0, 1), "front": (0, .5), "back": (.5, 1)}[half]; q = [(x + r * cos(tau * (a + (b - a) * i / 32)), y + ry * sin(tau * (a + (b - a) * i / 32))) for i in range(33)]
    p.line(q, dim(c, .3) if half == "back" else c, w)
    if half != "back": p.line([(u, v - w * .2) for u, v in q[3:-3]], lit(c, .55), w * .4)
def chunks(p, seed, n, x, y, u, c, size=1.5, spread=9, up=8):     # broken pieces thrown out of (x, y), falling; u = 0..1
    r = random.Random(seed)
    for _ in range(n):
        vx, vy, z = r.uniform(-spread, spread), -r.uniform(0, up), max(.5, size * r.uniform(.6, 1) * (1 - .5 * u)); p.box(x + r.uniform(-2, 2) + vx * u - z, y + r.uniform(-3, 3) + vy * u + 14 * u * u - z, 2 * z, 2 * z, c, z * .6)
def dust(p, x, y, u, c=(206, 210, 226), n=5): [p.oval(x + (i - (n - 1) / 2) * (1.6 + 2.4 * u), y - u * (1 + i % 2), 1.7 * (1 - u) + .2, c) for i in range(n) if u < .95]


# ---------------------------------------------------------------- the follower: look
# front hair: fringe, spiky, parted, hood, helm, wolf.  back hair: None, long, ponytail, mane, twin.
# weapon / off (right / left hand) = (kind, main colour, trim colour): sword, greatsword, curved, spear, glaive, trident, staff, bow, club, claws, shield, tower, tray
# worn: any of crown, halo, band, horns, circlet, robe, pads.  emblem: chest colour or None.  cape: colour or None
Look = namedtuple("Look", "skin hair eye top leg trim boot front back cape emblem weapon off worn", defaults=(GOLD, (70, 52, 44), "fringe", None, None, None, None, None, ()))
_LOW = ["HSSSSSSSSSsD", "HSSWBSSSWBsD", ".SSWBSSSWBs.", ".SSSSSSSSSs.", "..SSSMMSSs.."]
HEADS = {
    "fringe": ["..LLHHHHHH..", ".LLHHLLHHHD.", "LLHHDHLLHHHD", "LHHDHHHHDHHD", "HHDHHHDHHDHD", "HDSDHSSDHSDD"] + _LOW,
    "spiky": [".L...L...H..", ".LL.LLH.HHH.", "LLLLHHHHHHDH", "LHLHHHHHHHDD", "HHHDHHDHHHHD", "HDHSDHSDHSDD"] + _LOW,
    "parted": ["..LLHHHHHH..", ".LLHHHDHHHH.", "LLHHHDSHHHHD", "LHHHDSSSHHHD", "LHHDSSSSSHHD", "HHDSSSSSSsHD", "HDSWBSSSWBHD", "HDSWBSSSWBHD", "HDSSSSSSSsHD", "HD.SSMMSs.HD", "H...SSSs...D"],
    "hood": ["....lCCCC...", "..lCCCCCCC..", ".lCCCCCCCCc.", "lCCCccccCCCc", "lCCcHHHHccCc", "lCcHHSSHHscc", "CCcSSSSSSscc", "CCcWBSSSWBcc", "CCcWBSSSWBcc", ".CcSSSSSSsc.", "..cSSMMSsc.."],
    "helm": ["..lCCCCCCc..", ".lCCCTTCCCc.", "lCCCCTTCCCcc", "lCCCCTTCCCcc", "CCCCCTTCCCcc", "CKKKKTTKKKKc", "CKEEKTTKEEKc", "CCKKKTTKKKcc", "CCCCKTTKCCcc", ".CCCKTTKCCc.", "..CCCCCCcc.."],
    "wolf": [".H........H.", "HLH......HHD", "HPLH....HPHD", "HPLLHHHHHPHD", "LLLLHHHHHHDD", "LHDDHHHHDDHD", "LHWBHHHHWBHD", "LLHHLLLLHHDD", "HHLLLKKLLHDD", ".HLLLKKLLLD.", "..LLLKLLLD..", "...LMMMLD..."],
}
def _codes(L, eyes=None, talk=False):
    H, S = L.hair, L.skin; e = eyes or L.eye
    return {"H": H, "L": lit(H, .42), "D": dim(H, .38), "S": S, "s": dim(S, .3), "W": e if eyes else W, "B": W if eyes else e, "M": (110, 24, 40) if talk else mix(S, (150, 50, 60), .55), "P": (232, 150, 160), "K": K, "C": L.top, "l": lit(L.top), "c": dim(L.top), "T": L.trim, "E": eyes or L.eye}
def _rows(L, talk, shut):
    r = [list(v) for v in HEADS[L.front]]; n = len(r)
    if talk and L.front != "helm":
        for i in range(12):
            if r[n - 1][i] in "Ss" and 4 <= i <= 6: r[n - 1][i] = "M"
    eyes = [(i, j) for j in range(n) for i in range(12) if r[j][i] in "WB"]
    if shut:
        low = max(j for _, j in eyes) if eyes else 0
        for i, j in eyes: r[j][i] = "K" if j == low else "H" if L.front == "wolf" else "S"
    if "band" in L.worn:
        j = min(j for _, j in eyes) - 2; r[j] = ["T" if c != "." else c for c in r[j]]
    if "circlet" in L.worn: r[3] = ["T" if c != "." else c for c in r[3]]; r[4][6] = "W"
    return ["".join(v) for v in r]
def _worn(p, L, x, y, k=1):                              # things on the head; x = middle, y = top row
    if "horns" in L.worn: [p.poly([(x + s * 3 * k, y + 2 * k), (x + s * 6.6 * k, y - 3.6 * k), (x + s * 5.8 * k, y + 2.6 * k)], BONE if s < 0 else dim(BONE, .3)) for s in (-1, 1)]
    if "crown" in L.worn: p.poly([(x - 4.4 * k, y + 1.6 * k), (x - 4.8 * k, y - 2.6 * k), (x - 2.2 * k, y - .4 * k), (x, y - 3.4 * k), (x + 2.2 * k, y - .4 * k), (x + 4.8 * k, y - 2.6 * k), (x + 4.4 * k, y + 1.6 * k)], L.trim); p.poly([(x, y - 3.4 * k), (x + 2.2 * k, y - .4 * k), (x + 4.8 * k, y - 2.6 * k), (x + 4.4 * k, y + 1.6 * k), (x, y + 1.6 * k)], dim(L.trim, .25))
    if "halo" in L.worn: ring(p, x, y - 1.6 * k, 5.4 * k, 1.5 * k, L.trim, 1.1 * k)
def lock(p, x, y, ln, up, b, c, t, i=0, sag=0):          # one lock of hair, blown left, its tip waves
    a, d = [], []
    for q in range(9): u = q / 8; X = x - ln * u; Y = y - up * u ** .7 + sag * u * u + 1.4 * u * sin(tau * (t * 2 - u * .5 - i * .21)); h = b * (1 - u) ** .7 + .1; a.append((X, Y - h)); d.append((X, Y + h))
    p.poly(a + d[::-1], c)
def _back_hair(p, L, x, y, t, k=1):                      # x, y = middle of the head
    c, H = L.back, L.hair
    if c == "long": lock(p, x - k, y - k, 6.4 * k, 0, 4 * k, dim(H), t, 0, 9 * k); lock(p, x - 2 * k, y, 7.4 * k, -1 * k, 2.6 * k, H, t, 1, 5 * k); lock(p, x - 2 * k, y - 3 * k, 6.4 * k, 0, 1.6 * k, lit(H, .3), t, 2, 5 * k)
    if c == "ponytail": lock(p, x - 2 * k, y - 5 * k, 9 * k, 3 * k, 2.4 * k, dim(H, .3), t, 0, 7 * k); lock(p, x - 2 * k, y - 5.6 * k, 8 * k, 3 * k, 1.5 * k, H, t, 0, 6 * k); p.oval(x - 4.6 * k, y - 6.4 * k, 1.5 * k, L.trim)
    if c == "mane": [lock(p, x, y - 4.6 * k + i * 2.9 * k, (9.6 - abs(i - 1.5)) * k, (1.6 - i) * k, 2.5 * k, (lit(H, .3), H, dim(H, .2), dim(H, .4))[i], t, i) for i in (3, 2, 1, 0)]
    if c == "twin": [p.poly([(x + s * 5 * k, y - 3 * k), (x + s * 9 * k, y - 2 * k), (x + s * (8.4 + .8 * sin(tau * t)) * k, y + 8 * k), (x + s * 5.6 * k, y + 2 * k)], H if s < 0 else dim(H, .3)) for s in (-1, 1)]


# ---------------------------------------------------------------- weapons. angle: 0 = down, pi/2 = right, pi = up
def weapon(p, spec, x, y, a, k=1):
    kind, c, tr = spec; d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, w=0: (x + (d[0] * v + n[0] * w) * k, y + (d[1] * v + n[1] * w) * k); wood = (120, 78, 46)
    def blade(v0, v1, w, tip): p.poly([at(v0, -w), at(v1, -w), at(v1 + tip, 0), at(v1, w), at(v0, w)], lit(c, .55)); p.poly([at(v0, 0), at(v1 + tip, 0), at(v1, w), at(v0, w)], dim(c, .28))
    if kind in ("sword", "greatsword"):
        g = kind[0] == "g"; blade(1.4, 13.6 if g else 10, 2 if g else 1.25, 3 if g else 2.4); p.line([at(1.4, -3.2 if g else -2.4), at(1.4, 3.2 if g else 2.4)], tr, 1.5 * k); p.line([at(-2.4), at(.6)], wood, 1.4 * k); p.oval(*at(-2.8), 1 * k, tr)
    elif kind == "curved":
        o = [at(1 + 11.5 * i / 10, -1.3 + 5 * (i / 10) ** 2.2) for i in range(11)]; q = [at(1 + 10.6 * i / 10, 1.3 + 3 * (i / 10) ** 2) for i in range(10)]; m = [at(1 + 11 * i / 10, 4 * (i / 10) ** 2.1) for i in range(11)]
        p.poly(o + q[::-1], dim(c, .25)); p.poly(o + m[::-1], lit(c, .6)); p.line([at(1, -2), at(1, 2)], tr, 1.4 * k); p.line([at(-2.2), at(.5)], wood, 1.3 * k)
    elif kind in ("spear", "glaive", "trident"):
        p.limb([at(-7), at(9)], wood if tr == GOLD else tr, 1.3 * k); p.oval(*at(8.6), 1.2 * k, tr)
        if kind == "spear": p.poly([at(8.4), at(10.4, -1.9), at(15), at(10.4, 1.9)], lit(c, .55)); p.poly([at(8.4), at(15), at(10.4, 1.9)], dim(c, .25))
        elif kind == "glaive": p.poly([at(8, -1), at(14, -2.6), at(16.4, -.4), at(12, 2), at(8, 1.4)], lit(c, .5)); p.poly([at(8, 0), at(16.4, -.4), at(12, 2), at(8, 1.4)], dim(c, .25))
        else: p.line([at(9.4, -2.8), at(9.4, 2.8)], tr, 1.3 * k); [p.line([at(9.4, w), at(13.4 if w else 15, w)], lit(c, .4) if w < 1 else c, 1.2 * k) for w in (-2.8, 0, 2.8)]
    elif kind == "staff": p.limb([at(-7), at(9)], tr, 1.4 * k); p.line([at(8, -2.2), at(10.6, -2.6)], tr, 1 * k); p.line([at(8, 2.2), at(10.6, 2.6)], tr, 1 * k); p.line([at(8, -2.2), at(8, 2.2)], tr, 1.2 * k); p.ball(*at(11), 2.3 * k, c)
    elif kind == "bow":                                   # the angle is where the arrow points
        q = [at(2.6 - 5.4 * (i / 8 - 1) ** 2 * (1 if i < 17 else 0), (i - 8) * 1.05) for i in range(17)]; p.line([q[0], at(-3.6), q[-1]], lit(c, .5), .7 * k); p.line(q, dim(c), 1.7 * k); p.line(q[1:-1], c, 1 * k); p.oval(*at(2.6), 1.1 * k, tr); p.oval(*q[0], .8 * k, tr); p.oval(*q[-1], .8 * k, tr)
    elif kind == "club": p.limb([at(-2), at(5)], wood, 1.6 * k); p.poly([at(4, -1.6), at(6, -3), at(11, -3.2), at(12.4, 0), at(11, 3.2), at(6, 3), at(4, 1.6)], c); p.poly([at(4, 0), at(12.4, 0), at(11, 3.2), at(6, 3), at(4, 1.6)], dim(c)); p.line([at(8, -2.9), at(8, 2.9)], tr, 1 * k)
    elif kind == "claws": [p.poly([at(0, w - .7), at(6 - abs(w) * .6, w * 1.5), at(0, w + .7)], lit(c, .5) if w < 1 else c) for w in (-1.7, 0, 1.7)]
    elif kind in ("shield", "tower"): shield(p, x + d[0] * 1.4 * k, y + (-.6 if kind == "tower" else .4) * k, (4.6 if kind == "tower" else 3.8) * k, (6.8 if kind == "tower" else 4.8) * k, c, tr, kind == "tower")
    elif kind == "tray": p.oval(x, y - 1.4 * k, 5.4 * k, dim(c, .3), 1.5 * k); p.oval(x, y - 1.9 * k, 4.8 * k, lit(c, .4), 1 * k); p.ball(x, y - 4.6 * k, 2.4 * k, tr); p.line([(x + 2 * k, y - 4.6 * k), (x + 4 * k, y - 6 * k)], tr, 1 * k)
    else: raise ValueError(kind)


# ---------------------------------------------------------------- the follower: small figure and big head
def figure(L, x, y, t=0, arms=(-.3, .3), legs=(-.2, .2), hold=(None, None), front=(1,), lean=0, talk=False, eyes=None, shut=False, flip=False):
    """Small follower, feet at (x, y), 20 high, head 12 wide, looking right. Returns (layer, hands): paste the layer with scene.paste.
    arms: angle per arm (left, right), or (upper, fore) for a bent elbow; 0 = down, + = to the right, pi = up. legs: the same, small values.
    hold: angle of the thing in the left / right hand (look.off / look.weapon), None = not drawn. front: which arms are drawn over the body.
    eyes: a colour makes the eyes glow. flip: look left (all angles stay as if he looked right)."""
    x = 32 - x if flip else x; im = Image.new("RGBA", (32, 32)); hands = [None, None]; hx, hy = x + lean, y - 14.4; robe = "robe" in L.worn
    def put(p, o=True): im.alpha_composite(shrink(p.im, o))
    p = Pen()
    if L.cape:
        for i in range(3):
            up, dn = [], []
            for q in range(9): u = q / 8; X = hx - 1 - (7.5 + i * .4) * u; Y = y - 8.6 + 6.4 * u * u + 1.1 * u * sin(tau * (t - u * .6)); up.append((X, Y - 1.2 + i * (.6 + 1.7 * u))); dn.append((X, Y + .8 + i * (.6 + 1.7 * u)))
            p.poly(up + dn[::-1], (lit(L.cape, .25), L.cape, dim(L.cape))[i])
        put(p); p = Pen()
    if L.back: _back_hair(p, L, hx, hy, t); put(p)
    def arm(i):
        q = arms[i]; u, v = q if isinstance(q, tuple) else (q, q); c = L.top if i == 0 else mix(L.top, dim(L.top), .35); X, Y = hx * .75 + x * .25 + (-3 if i == 0 else 3), y - 7.9
        e = (X + sin(u) * 2.3, Y + cos(u) * 2.3); h = (e[0] + sin(v) * 2.6, e[1] + cos(v) * 2.6); hands[i] = h; w = (L.off, L.weapon)[i]; w = w if w and hold[i] is not None else None
        if w and w[0] not in ("shield", "tower"): r = Pen(); weapon(r, w, *h, hold[i]); put(r)
        r = Pen(); r.limb([(X, Y), e, (e[0] + sin(v) * 1.5, e[1] + cos(v) * 1.5)], c, 2.5); r.oval(e[0] + sin(v) * 1.5, e[1] + cos(v) * 1.5, 1.2, L.trim); r.oval(*h, 1.35, L.skin if i == 0 else mix(L.skin, dim(L.skin), .3))
        if "pads" in L.worn: r.oval(X, Y - .4, 2, L.trim); r.oval(X - .4, Y - .9, 1, lit(L.trim, .6))
        put(r)
        if w and w[0] in ("shield", "tower"): r = Pen(); weapon(r, w, *h, hold[i]); put(r)
    [arm(i) for i in (0, 1) if i not in front]; p = Pen()
    if robe:
        s = (sin(legs[0]) + sin(legs[1])) * 1.5; w = .5 * sin(tau * t); p.poly([(x - 2.8, y - 5.4), (x + 2.9, y - 5.4), (x + 4.8 + s + w, y + .8), (x - 4.8 + s + w, y + .8)], L.top); p.poly([(x + 1, y - 5.4), (x + 2.9, y - 5.4), (x + 4.8 + s + w, y + .8), (x + 1.8 + s + w, y + .8)], dim(L.top)); p.poly([(x - 4.7 + s + w, y - .4), (x + 4.7 + s + w, y - .4), (x + 4.8 + s + w, y + .8), (x - 4.8 + s + w, y + .8)], L.trim)
    else:
        for i in (1, 0): X = x - 1.5 + 3 * i; q = legs[i]; e = (X + sin(q) * 3.4, y - 4 + cos(q) * 2.8); c = L.leg if i == 0 else dim(L.leg, .3); p.line([(X, y - 4), e], c, 2.6); p.rect(e[0] - 1.5, e[1] - .4, e[0] + 1.9, e[1] + 1.4, L.boot if i == 0 else dim(L.boot, .25), .3)
    a = hx - x; b = [(x - 3.1 + a, y - 9.6), (x + 3.3 + a, y - 9.6), (x + 3.2, y - 4), (x - 3, y - 4)]; p.poly(b, L.top); p.poly([(x + 1.5 + a, y - 9.6), b[1], b[2], (x + 1.4, y - 4)], dim(L.top)); p.poly([b[0], (x - 1.9 + a, y - 9.6), (x - 1.9, y - 4), b[3]], lit(L.top, .3)); p.rect(x - 3, y - 5.4, x + 3.2, y - 4.2, L.trim)
    if L.emblem: p.rect(round(hx) - 1, y - 8.4, round(hx) + 1, y - 6.4, L.emblem)
    put(p); rows = _rows(L, talk, shut); px(im, rows, hx - 6, y - 9 - len(rows), _codes(L, eyes, talk)); p = Pen(); _worn(p, L, hx, y - 20); put(p); [arm(i) for i in (0, 1) if i in front]
    if flip: im = im.transpose(Image.FLIP_LEFT_RIGHT); hands = [(32 - a, b) for a, b in hands]
    return im, hands


def head(L, x, y, t=0, talk=False, eyes=None, shut=False, flip=False, shoulders=True):
    """Big head, 24 wide and 22 high, top left corner at (x, y): the same head at twice the size with smoothed steps, finer eyes, hair and shoulders."""
    im = Image.new("RGBA", (32, 32)); x, y = round(x), round(y); x = 8 - x if flip else x; p = Pen(); _back_hair(p, L, x + 12, y + 12, t, 1.7); im.alpha_composite(shrink(p.im)); p = Pen(); rows = _rows(L, talk, shut); h, w = len(rows), 12; g = lambda i, j: rows[j][i] if 0 <= i < w and 0 <= j < h else "."
    if shoulders: Y = y + 2 * h - 2; p.poly([(x + 5, Y), (x + 19, Y), (x + 27, Y + 4), (x + 28, Y + 10), (x - 4, Y + 10), (x - 3, Y + 4)], L.top); p.poly([(x + 15, Y), (x + 19, Y), (x + 27, Y + 4), (x + 28, Y + 10), (x + 15, Y + 10)], dim(L.top)); p.line([(x + 5, Y + 2), (x + 12, Y + 5), (x + 19, Y + 2)], L.trim, 1.4); im.alpha_composite(shrink(p.im))
    big = [["."] * (2 * w) for _ in range(2 * h)]
    for j in range(h):
        for i in range(w):
            c, u, d, l, r = g(i, j), g(i, j - 1), g(i, j + 1), g(i - 1, j), g(i + 1, j); q = [c] * 4
            if u != d and l != r and c not in "WBKE": q = [l if l == u else c, r if u == r else c, l if l == d else c, r if d == r else c]     # scale2x: diagonals stay clean
            big[2 * j][2 * i:2 * i + 2] = q[:2]; big[2 * j + 1][2 * i:2 * i + 2] = q[2:]
    col = _codes(L, eyes, talk); col["*"] = W; col["b"] = dim(col["B"], .5)
    for j in range(h):
        for i in range(w):
            if g(i, j) == "B" and not eyes:
                if g(i, j - 1) != "B": big[2 * j][2 * i] = "*"
                if g(i, j + 1) != "B": big[2 * j + 1][2 * i + 1] = "b"
                if g(i, j - 1) != "B" and g(i, j - 1) in "SsHLD": [big[2 * j - 1].__setitem__(q, "K") for q in range(2 * i - 2, 2 * i + 2)]
    low = max([j for j in range(h) for i in range(w) if g(i, j) in "WB"], default=0) * 2 + 1; col.update({"1": dim(L.skin, .16), "2": dim(L.hair, .11), "3": lit(L.hair, .14)})
    for r in range(2 * h):                                # hair shadow on the brow, strands, nose
        for i in range(2 * w):
            c = big[r][i]
            if c == "S" and r and big[r - 1][i] in "HLDTcT23": big[r][i] = "1"
            elif c == "H": big[r][i] = "2" if (i + r // 3) % 5 == 0 else "3" if (i + r // 3) % 5 == 2 and r < 8 else c
    if L.front not in ("wolf", "helm"): big[low + 1][13] = big[low + 1][12] = "s"
    px(im, ["".join(v) for v in big], x, y, col); p = Pen(); _worn(p, L, x + 12, y, 1.8); im.alpha_composite(shrink(p.im))
    return im.transpose(Image.FLIP_LEFT_RIGHT) if flip else im


FOE = ["K.........K.", "KK.......KK.", ".GgGGGGGGGg.", ".GGGGGGGGGg.", "GGYYGGGYYGgg", "GGKYGGGKYGgg", "GGGGGGGGGGgg", "GGKYKYKYKGgg", ".GKKKKKKKgg.", "..GGGGGGgg.."]
def foe(x, y, c=(190, 86, 78), rot=0, arms=(1.2, 1.4), hurt=0):   # a horned shade to hit, feet at (x, y), looks left; hurt 0..1 = white flash
    im = Image.new("RGBA", (32, 32)); p = Pen(); [p.line([(x + q, y - 4), (x + q, y)], dim(c, .5), 2.4) for q in (-1.5, 1.6)]; p.poly([(x - 3.4, y - 9), (x + 3.4, y - 9), (x + 2.6, y - 3), (x - 2.6, y - 3)], dim(c, .3)); im.alpha_composite(shrink(p.im))
    px(im, FOE, x - 6, y - 18, {"G": c, "g": dim(c), "K": (44, 18, 34), "Y": (255, 214, 90)}); p = Pen(); [p.limb([(x - 2.4, y - 7.6 + i), (x - 2.4 - sin(a) * 4.2, y - 7.6 + i + cos(a) * 4.2)], c, 1.9) for i, a in enumerate(arms)]; im.alpha_composite(shrink(p.im))
    if rot: im = turn(im, rot, x, y - 8)
    return tint(im, W, hurt) if hurt else im


def tint(layer, c, k=1):                                  # colour a layer (ghost, flash, shadow), alpha stays
    q = Image.blend(layer.convert("RGB"), Image.new("RGB", layer.size, c), k).convert("RGBA"); q.putalpha(layer.split()[3]); return q
def turn(layer, deg, cx, cy): return layer.resize((256, 256), 0).rotate(deg, Image.NEAREST, center=(cx * 8, cy * 8)).resize((32, 32), Image.NEAREST)
def halves(layer, y0, y1):                                # cut a layer along the line from (0, y0) to (31, y1): (upper, lower)
    a = np.asarray(layer).copy(); b = a.copy(); yy, xx = np.mgrid[:32, :32]; m = yy < y0 + (y1 - y0) * xx / 31; a[~m] = 0; b[m] = 0; return Image.fromarray(a, "RGBA"), Image.fromarray(b, "RGBA")


# ---------------------------------------------------------------- export and sheets
def save(out, sid, kind, draw):
    """draw(f) -> 32x32 RGB. Extra / Passive: one still PNG. Unique / Ultimate: 16-frame strip + .mcmeta + gif. Returns the frames."""
    os.makedirs(out, exist_ok=True); fr = [draw(f).convert("RGB") for f in range(F if kind in MOVING else 1)]; path = os.path.join(out, sid + ".png"); assert all(x.size == (32, 32) for x in fr), sid
    strip = Image.new("RGB", (32, 32 * len(fr))); [strip.paste(x, (0, 32 * i)) for i, x in enumerate(fr)]; strip.save(path, optimize=True)
    if kind in MOVING:
        m = moves(fr); assert m > .08, f"{sid} hardly moves ({m:.0%}): move the subject, not only sparks"
        with open(path + ".mcmeta", "w") as h: json.dump({"animation": {"frametime": TICKS}}, h)
        gif([x.resize((256, 256), 0) for x in fr], os.path.join(out, sid + ".gif"))
    return fr
def moves(fr): a = np.stack([np.asarray(x, int) for x in fr])[:, 4:28, 4:28]; return float((np.abs(a - np.roll(a, -4, 0)).sum(-1) > 60).mean())     # part of the inside that changes every 4 frames
def gif(fr, path):
    pal = Image.new("RGB", (fr[0].width, fr[0].height * 4)); [pal.paste(fr[i * len(fr) // 4], (0, i * fr[0].height)) for i in range(4)]; pal = pal.quantize(255, method=0); q = [x.quantize(palette=pal, dither=0) for x in fr]; q[0].save(path, save_all=True, append_images=q[1:], duration=TICKS * 50, loop=0)
def font(s, bold=True):
    for n in ("DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf", "verdanab.ttf" if bold else "verdana.ttf"):
        try: return ImageFont.truetype(n, s)
        except OSError: pass
    return ImageFont.load_default(s)
def first(path): im = Image.open(path).convert("RGBA"); return im.crop((0, 0, im.width, im.width)).resize((32, 32), 0)
def sheet(items, out, title, old=MOD_ICONS, steps=(1, 5, 9, 12)):
    """items: (id, name, kind, one line, frames). Writes <out>.png (BEFORE, AFTER with key steps, real sizes 32 and 16) and, if anything moves, <out>.gif.
    steps: the four frames shown for moving icons; old: folder with the icons in the mod now."""
    H, Wd = 150, 1010; n = max(len(i[4]) for i in items)
    def page(f):
        s = Image.new("RGB", (Wd, 74 + H * len(items)), (20, 22, 32)); d = ImageDraw.Draw(s); d.text((16, 14), title, font=font(20), fill=GOLD); [d.text((x, 54), tx, font=font(12), fill=(150, 156, 180)) for x, tx in ((400, "BEFORE"), (544, "AFTER"))]
        for r, (sid, name, kind, line, fr) in enumerate(items):
            y = 74 + r * H; d.rectangle((8, y, Wd - 8, y + H - 8), fill=(30, 33, 48)); d.text((20, y + 12), name, font=font(17), fill=W); d.text((20, y + 36), kind + (", moves" if len(fr) > 1 else ", still"), font=font(12), fill={"Ultimate": GOLD, "Unique": (150, 210, 255)}.get(kind, (190, 194, 206)))
            row, words = "", line.split(); yy = y + 58
            for w in words + [None]:
                if w is None or d.textlength(row + " " + w, font=font(13, False)) > 350: d.text((20, yy), row.strip(), font=font(13, False), fill=(214, 218, 232)); yy += 18; row = w or ""
                else: row += " " + w
            o = os.path.join(old, sid + ".png"); os.path.exists(o) and s.paste(first(o).convert("RGB").resize((128, 128), 0), (390, y + 7))
            if f is None: q = [fr[i] for i in steps] if len(fr) > 1 else fr; z = 96 if len(q) > 1 else 128; [s.paste(v.resize((z, z), 0), (536 + i * (z + 4), y + 7)) for i, v in enumerate(q)]; now = q[-2] if len(q) > 1 else q[0]
            else: now = fr[f % len(fr)]; s.paste(now.resize((128, 128), 0), (536, y + 7))
            s.paste(now, (946, y + 12)); s.paste(now.resize((16, 16), Image.BOX), (954, y + 56))
        return s
    page(None).save(out + ".png", optimize=True); n > 1 and gif([page(f) for f in range(n)], out + ".gif")


def _demo(out):                                           # self-check: every head, weapon and frame draws; writes one picture
    ws = ["sword", "greatsword", "curved", "spear", "glaive", "trident", "staff", "bow", "club", "claws", "shield", "tower", "tray"]; im = Image.new("RGB", (13 * 100, 500), (16, 18, 28)); d = ImageDraw.Draw(im); cs = [(240, 90, 70), (120, 190, 255), (180, 130, 255), (110, 220, 150), GOLD, (230, 130, 180)]
    put = lambda s, i, r, tx: (im.paste(s.done().resize((96, 96), 0), (i * 100 + 2, r * 125 + 2)), d.text((i * 100 + 50, r * 125 + 108), tx, font=font(11), fill=W, anchor="mm")); H = list(HEADS); B = [None, "long", "ponytail", "mane", "twin", "long"]
    lk = lambda i, w=None: Look((240, 202, 168), cs[(i + 2) % 6], cs[(i + 1) % 6], mix(cs[i % 6], K, .3), (60, 60, 84), GOLD, front=H[i % 6], back=B[i % 6], emblem=W, weapon=w, cape=cs[(i + 3) % 6] if i % 2 else None, worn=(("crown",), ("robe",), ("pads",), ("halo",), ("horns",), ("band",))[i % 6])
    for i, w in enumerate(ws): s = Scene("Extra", cs[i % 6]); l, h = figure(lk(i, (w, STEEL, GOLD)), 11, 28.4, arms=(-.5, 1.5), hold=(None, 2.4 if w not in ("bow", "claws", "tray") else 1.6)); s.paste(l); put(s, i, 0, w)
    for i, n in enumerate(H): s = Scene("Unique", cs[i], i * 2); s.paste(head(lk(i), 4, 5)); put(s, i, 1, n); s = Scene("Ultimate", cs[i], i * 2, "rays"); s.paste(head(lk(i), 4, 5, eyes=cs[i], talk=True, flip=True)); put(s, i + 6, 1, "eyes glow")
    props = {"star": lambda p: p.star(16, 16, 10, (150, 150, 200)), "ball": lambda p: p.ball(16, 16, 9, cs[0]), "box": lambda p: p.box(8, 10, 13, 13, cs[4], 4), "tongue": lambda p: tongue(p, 16, 27, 21, 14, .2), "shard": lambda p: shard(p, 12, 27, 20, 5, 9), "slash": lambda p: slash(p, 11, 16, 14, .4, 2.8, 5, cs[1]), "beam": lambda p: beam(p, 5, 20, 30, 12, 8, cs[1]), "burst": lambda p: burst(p, 16, 16, 12, cs[0]), "shield": lambda p: shield(p, 16, 15, 8, 10, cs[2]), "moon": lambda p: moon(p, 15, 16, 10, (230, 226, 255)), "bolt": lambda p: bolt(p, zigzag(8, 5, 23, 27, 3), GOLD, 3), "ring": lambda p: ring(p, 16, 16, 11, 5, GOLD, 2), "chunks": lambda p: chunks(p, 3, 9, 16, 14, .5, cs[3], 2.2)}
    for i, (n, fn) in enumerate(props.items()): s = Scene("Extra", cs[i % 6]); p = Pen(); fn(p); s.put(p); put(s, i, 2, n)
    for i, k in enumerate(KINDS): put(Scene(k, cs[2], 3, "stars", (110, 100, 140)), i, 3, k)
    s = Scene("Extra", cs[2]); s.paste(foe(16, 28)); put(s, 4, 3, "foe"); im.save(out)
if __name__ == "__main__": _demo(sys.argv[1])

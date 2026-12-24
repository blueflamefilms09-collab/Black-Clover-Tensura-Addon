"""The Black Clover grimoire, third model (owner: "rebuild my grimoires ... the way a grimoire would look, from Black Clover").

Modelled in Blender (bpy 5.x) in the frame of GrimoireBookPlan: units of 1/16 block, front cover +Z, spine at -X, middle (8, 8, 8).
PREVIEW ONLY for now: nothing in the mod reads this. Run from the repo root:
    python -B tools/blender/grimoire_clover.py OUT_DIR [book ...]        # one picture per book, closed / back / open
Every colour is a grey layer times a tint (leather x cover, stamp x metal), as the item colour handler does in the game.
"""
import math
import os
import random
import sys

import bpy
import bmesh
import numpy as np
from mathutils import Matrix, Vector
from PIL import Image, ImageDraw

# cover, metal, emblem, ink/glow, emblem shape, motif, torn
BOOKS = {
    "flame": (0x9C2117, 0xE8B850, 0xFFD36A, 0xC2321A, "clover3", "flame", False),
    "wind_four_leaf": (0x3C5226, 0xE2BE62, 0xFFE07A, 0x2E8A54, "clover4", "wind", False),
    "anti_magic_five_leaf": (0x3E3632, 0x84746A, 0x120E10, 0x8A1420, "clover5", "anti", True),
    "water": (0x4F86CC, 0xDCE4F0, 0xF4F8FF, 0x2A62C0, "clover3", "water", False),
    "dark": (0x4A1A58, 0xC8A050, 0xE8C070, 0x5A1C86, "clover3", "dark", False),
    "bone_spade": (0x3C3C46, 0xAEB4C4, 0xF0F0F6, 0x3A3A48, "spade", "bone", False),
}
X0, X1, Y0, Y1 = 2.7, 13.3, 1.2, 14.8          # a board
ZB, ZF = 6.75, 9.25                            # inside faces of the back and front board
T = 0.42                                       # board thickness
PX = 8                                         # texels per unit on the cover
CW, CH = int((X1 - X0) * PX) + 1, int((Y1 - Y0) * PX)
CX, CY = (X0 + X1) / 2 + 0.1, 8.0              # the emblem
SS = 6                                         # supersampling of the stamps


# ------------------------------------------------------------------ painted layers
class Stamp:
    """A mask drawn in cover units, mirrored left/right (and optionally up/down), reduced to hard texels."""

    def __init__(self, w=CW, h=CH, mid=None):
        self.w, self.h = w, h
        self.im = Image.new("L", (w * SS, h * SS), 0)
        self.d = ImageDraw.Draw(self.im)
        self.mid = mid if mid is not None else (w / 2, h / 2)

    def _each(self, pts, mx, my):
        cx, cy = self.mid
        for sx in ((1, -1) if mx else (1,)):
            for sy in ((1, -1) if my else (1,)):
                yield [((cx + sx * x) * SS, (cy + sy * y) * SS) for x, y in pts]

    def stroke(self, pts, w0, w1=None, mx=True, my=True, v=255):
        """A tapering pen line through pts (texels from the middle, y down)."""
        w1 = w0 if w1 is None else w1
        for q in self._each(pts, mx, my):
            n = len(q) - 1
            for i in range(n):
                (ax, ay), (bx, by) = q[i], q[i + 1]
                steps = max(1, int(math.hypot(bx - ax, by - ay) / 2))
                for s in range(steps + 1):
                    t = (i + s / steps) / n
                    r = (w0 + (w1 - w0) * t) * SS / 2
                    x, y = ax + (bx - ax) * s / steps, ay + (by - ay) * s / steps
                    self.d.ellipse((x - r, y - r, x + r, y + r), fill=v)

    def poly(self, pts, mx=True, my=True, v=255):
        for q in self._each(pts, mx, my):
            self.d.polygon(q, fill=v)

    def tongue(self, pts, w, mx=True, my=True, v=255):
        """A flame: fat near its foot, running out to a point along pts."""
        for q in self._each(pts, mx, my):
            for i in range(len(q) * 8):
                f = i / 8
                a, b = q[min(int(f), len(q) - 1)], q[min(int(f) + 1, len(q) - 1)]
                t, u = f / len(q), f % 1
                r = w * SS * min(1, .55 + t * 2.2) * (1 - t) ** .75
                x, y = a[0] + (b[0] - a[0]) * u, a[1] + (b[1] - a[1]) * u
                self.d.ellipse((x - r, y - r, x + r, y + r), fill=v)

    def dot(self, x, y, r, mx=True, my=True, v=255):
        self.poly([(x + r * math.cos(a * math.pi / 8), y + r * math.sin(a * math.pi / 8)) for a in range(16)], mx, my, v)

    def mask(self):
        a = np.asarray(self.im.resize((self.w, self.h), Image.BOX), float) / 255
        return a > 0.42


def bez(p0, p1, p2, p3, n=18):
    out = []
    for i in range(n + 1):
        t = i / n
        out.append(tuple((1 - t) ** 3 * a + 3 * (1 - t) ** 2 * t * b + 3 * (1 - t) * t * t * c + t ** 3 * d for a, b, c, d in zip(p0, p1, p2, p3)))
    return out


def spiral(x, y, r0, r1, a0, turns, n=40):
    out = []
    for i in range(n + 1):
        t = i / n
        a, r = a0 + turns * 2 * math.pi * t, r0 + (r1 - r0) * t
        out.append((x + r * math.cos(a), y + r * math.sin(a)))
    return out


def motif(s, kind):
    """What the magic stamps above and below the emblem (texels from the emblem, mirrored on both axes)."""
    if kind == "flame":                                    # a crown of solid licks round the emblem, leaning out and curling back
        for x, y, h, w, lean in ((0, -29, 15, 5.2, 0), (10.5, -27, 16, 4.4, 3), (20, -21, 15, 3.8, 5), (28, -12, 13, 3.2, 4)):
            c = bez((x, y), (x + 5 + lean, y - h * .30), (x - 4.5 + lean, y - h * .55), (x + 2.6 + lean * .6, y - h))
            s.tongue(c, w, mx=x > 0)
        s.dot(5.5, -42.5, 1.1); s.dot(18, -42, 1.1); s.dot(33.5, -31, 1.1); s.dot(35, -5, 1.1)
    elif kind == "wind":
        s.stroke(bez((3, -29), (14, -31), (24, -27), (25, -36)) + spiral(20.5, -36, 4.5, 1, 0, -1.25), 2.4, 1.1)
        s.stroke(bez((1, -33), (6, -35), (13, -34), (13, -40)) + spiral(9.5, -40, 3.5, 1, 0, -1.2), 2.2, 1)
        s.stroke(bez((28, -2), (34, -8), (34, -18), (30, -22)) + spiral(31, -25, 3, .8, 1.4, 1.1), 2.2, 1)
        s.poly([(0, -48), (2.6, -44), (0, -37), (-2.6, -44)], mx=False)
    elif kind == "water":                                   # overlapping wave scales, a drop above them
        for y, xs in ((-33.5, (9, 27)), (-26, (0, 18))):
            for x in xs:
                s.poly([(x + 9.4 * math.cos(a), y + 9.4 * math.sin(a)) for a in np.linspace(math.pi, 2 * math.pi, 20)], mx=x > 0, v=0)
                for r in (8, 4.4):
                    s.stroke([(x + r * math.cos(a), y + r * math.sin(a)) for a in np.linspace(math.pi, 2 * math.pi, 24)], 1.35, mx=x > 0)
        s.stroke(bez((31, -3), (36, -8), (28, -12), (32, -19)), 2, 1)
        s.poly(bez((0, -44), (.8, -41), (3.4, -39.5), (2.6, -37)) + bez((2.6, -37), (1.4, -35.6), (-1.4, -35.6), (-2.6, -37)) + bez((-2.6, -37), (-3.4, -39.5), (-.8, -41), (0, -44)), mx=False)
    elif kind == "dark":
        s.poly([(9 * math.cos(a), -37 + 9 * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 40)], mx=False)
        s.poly([(7.6 * math.cos(a), -40 + 7.6 * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 40)], mx=False, v=0)
        s.stroke(bez((8, -28), (18, -30), (15, -40), (24, -41)), 3, .7)
        s.stroke(bez((17, -23), (27, -24), (24, -33), (31, -33)), 2.8, .7)
        s.stroke(bez((25, -13), (34, -14), (31, -23), (36, -25)), 2.6, .7)
        s.stroke(bez((28, 0), (34, -2), (34, -8), (36, -14)), 2.2, .7)
        s.dot(0, -43, 1.5)
    elif kind == "bone":
        for a in range(-60, 61, 20):
            r = math.radians(a - 90)
            f, g = 27, 44 if a == 0 else 39 - abs(a) * .06
            c, n = (math.cos(r), math.sin(r)), (-math.sin(r), math.cos(r))
            s.poly([(c[0] * f + n[0] * 2.6, c[1] * f + n[1] * 2.6), (c[0] * g, c[1] * g), (c[0] * f - n[0] * 2.6, c[1] * f - n[1] * 2.6)], mx=False)
        s.stroke([(29, -6), (35, -12), (32, -20)], 2.4, 1)
        s.stroke([(35, -12), (37, -4)], 1.8, 1)
    elif kind == "anti":
        s.stroke([(-30, -44), (-22, -30), (-25, -22), (-14, -8)], 1.4, .8, False, False)
        s.stroke([(-22, -30), (-13, -33)], 1, .6, False, False)
        s.stroke([(33, 20), (22, 25), (18, 38), (6, 48)], 1.5, .8, False, False)
        s.stroke([(22, 25), (24, 12)], 1.1, .6, False, False)


def border(s, broken=False):
    """The thin stamped line inside the metal frame, stepping in at the corners, with a small knot on each side."""
    w, h = CW / 2 - 9.5, CH / 2 - 9.5
    s.stroke([(0, -h), (w - 13, -h)], 1.1)
    s.stroke([(w, 0), (w, -h + 13)], 1.1)
    if not broken:
        s.poly([(-3.5, -h), (0, -h - 2.2), (3.5, -h), (0, -h + 2.2)])
        s.poly([(w - 2.2, 0), (w, -3.5), (w + 2.2, 0), (w, 3.5)])


def relief(mask, rng, base=.80, noise=.05):
    """A stamped mask as grey metal: lit on its upper left edge, dark on its lower right edge."""
    m = mask
    up = np.zeros_like(m); up[1:] = m[:-1]
    lf = np.zeros_like(m); lf[:, 1:] = m[:, :-1]
    dn = np.zeros_like(m); dn[:-1] = m[1:]
    rt = np.zeros_like(m); rt[:, :-1] = m[:, 1:]
    g = np.full(m.shape, base) + (rng.random(m.shape) - .5) * noise
    g[m & (~up | ~lf)] = 1.0
    g[m & (~dn | ~rt) & up & lf] = .60
    return g


def leather(w, h, rng, worn):
    """Grey leather: blotches in three steps, fine grain, darker towards the edge."""
    def smooth(n):
        a = rng.random((h // n + 2, w // n + 2))
        return np.asarray(Image.fromarray((a * 255).astype("uint8")).resize((w, h), Image.BICUBIC), float) / 255
    v = np.round((smooth(12) * .6 + smooth(5) * .4) * 5) / 5
    g = .80 + (v - .5) * (.34 if worn else .20) + (rng.random((h, w)) - .5) * .07
    y, x = np.mgrid[0:h, 0:w]
    edge = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y))
    g *= np.where(edge < 2, .72, np.where(edge < 5, .88, 1))
    return np.clip(g, 0, 1)


def rgb(h):
    return np.array([(h >> 16) & 255, (h >> 8) & 255, h & 255], float) / 255


def cover_image(book, front):
    cover, metal, _, _, _, kind, torn = BOOKS[book]
    rng = np.random.default_rng(sum(map(ord, book)) + front)
    g = leather(CW, CH, rng, torn)
    off = (CX - (X0 + X1) / 2) * PX
    mid = (CW / 2 + (off if front else -off), CH / 2)
    st = Stamp(mid=mid)
    motif(st, kind)
    bd = Stamp()
    border(bd, torn)
    m = st.mask() | bd.mask()
    y, x = np.mgrid[0:CH, 0:CW]
    r = np.hypot(x + .5 - mid[0], y + .5 - mid[1])
    field = r < (22.5 if front else 15)                                     # the dark round field under the emblem
    m &= ~field
    img = g[..., None] * rgb(cover)
    shade = np.zeros_like(m); shade[1:, 1:] = m[:-1, :-1]
    img[shade & ~m] *= .62                               # the stamp's own shadow on the leather
    if torn:                                             # worn away gilding, cracks as dark lines, grime
        bdm = bd.mask() & (np.asarray(Image.fromarray((rng.random((CH // 7 + 1, CW // 7 + 1)) * 255).astype("uint8")).resize((CW, CH), Image.BICUBIC)) > 120)
        crack = st.mask() & ~field
        img[crack] = rgb(cover) * .22
        lit = np.zeros_like(crack); lit[1:, 1:] = crack[:-1, :-1]
        img[lit & ~crack] = rgb(cover) * 1.25
        img[bdm] = (relief(bdm, rng) * .9)[bdm][:, None] * rgb(metal)
    else:
        img[m] = relief(m, rng)[m][:, None] * rgb(metal)
    img[field] = (g[field] * .50)[:, None] * rgb(cover)
    if not torn:
        a = np.arctan2(y + .5 - mid[1], x + .5 - mid[0])
        rays = field & (front == 1) & (r > 6) & (np.abs((a / (math.pi / 12)) % 1 - .5) < .10)
        img[rays] = rgb(cover) * .78
    return img


def spine_image(book):
    cover, metal, _, _, _, _, torn = BOOKS[book]
    rng = np.random.default_rng(sum(map(ord, book)) + 9)
    w, h = 40, CH
    img = leather(w, h, rng, torn)[..., None] * rgb(cover)
    s = Stamp(w, h)
    for y in (13.6, 40.5):
        s.poly([(0, -y - 7), (3.4, -y), (0, -y + 7), (-3.4, -y)], mx=False)
        s.poly([(0, -y - 3), (1.3, -y), (0, -y + 3), (-1.3, -y)], mx=False, v=0)
        for k in (-9.6, 9.6):
            s.stroke([(-16, -y + k), (16, -y + k)], 1, mx=False)
    m = s.mask()
    if torn:
        m &= rng.random(m.shape) > .45
    img[m] = relief(m, rng)[m][:, None] * rgb(metal)
    return img


def metal_image(tint, rng, dull=False):
    n = 32
    g = .86 + (rng.random((n, n)) - .5) * .10
    g += np.where(rng.random((n, n)) > .93, -.16 if dull else -.08, 0)
    return np.clip(g, 0, 1)[..., None] * rgb(tint)


def mount_image(tint, rng, torn):
    """The corner mount's engraving: a curl along both arms and a leaf in the elbow, cut dark with a lit lip."""
    n = 24
    s = Stamp(n, n, mid=(0, n))
    for f in (lambda x, y: (x, -y), lambda x, y: (y, -x)):
        s.stroke([f(*q) for q in bez((4, 2.4), (10, 2), (15, 2.6), (19, 3.4)) + bez((19, 3.4), (20, 5.4), (17, 5.6), (16, 4.4), 6)], 1, mx=False, my=False)
    s.stroke([(3, -3), (10.5, -10.5)], 1, mx=False, my=False)
    s.dot(11.4, -11.4, 1.9, False, False)
    m = s.mask()
    g = .88 + (rng.random((n, n)) - .5) * (.16 if torn else .07)
    y, x = np.mgrid[0:n, 0:n]
    g[(x < 1) | (y > n - 2)] = 1.0
    lit = np.zeros_like(m); lit[1:, 1:] = m[:-1, :-1]
    g[lit] = 1.0
    g[m] = .52
    return np.clip(g, 0, 1)[..., None] * rgb(tint)


def page_edge(rng, torn):
    g = np.where(np.arange(24) % 3 == 0, .74, np.where(np.arange(24) % 3 == 1, .95, .88))[:, None] * np.ones((24, 24)) + (rng.random((24, 24)) - .5) * .05
    return np.clip(g, 0, 1)[..., None] * (rgb(0xC9B48C) if torn else rgb(0xF3E8CC))


PW, PH = 74, 100


def page_image(book, right):
    """An open page: aged paper, a frame, on the left the emblem of the magic over a circle, on the right the spell in the book's script."""
    _, metal, _, ink, shape, kind, torn = BOOKS[book]
    rng = np.random.default_rng(sum(map(ord, book)) + 40 + right)
    paper = rgb(0xC4AE86) if torn else rgb(0xF6ECD2)
    y, x = np.mgrid[0:PH, 0:PW]
    e = np.minimum(np.minimum(x, PW - 1 - x), np.minimum(y, PH - 1 - y))
    g = .97 + (rng.random((PH, PW)) - .5) * .035
    g *= np.where(e < 1, .82, np.where(e < 3, .91, np.where(e < 6, .96, 1)))
    gut = x if right else PW - 1 - x
    g *= np.where(gut < 3, .72, np.where(gut < 7, .87, 1))
    if torn:
        b = np.asarray(Image.fromarray((rng.random((9, 7)) * 255).astype("uint8")).resize((PW, PH), Image.BICUBIC), float) / 255
        g *= np.where(b > .7, .80, np.where(b > .55, .90, 1))
    img = g[..., None] * paper
    s = Stamp(PW, PH)
    s.stroke([(0, -44), (31, -44), (31, 0)], 1)
    for a, b in ((31, -44),):
        s.poly([(a - 3, b), (a, b - 3), (a + 3, b), (a, b + 3)])
    if not right:
        s.stroke([(21 * math.cos(a), 21 * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 90)], 1.2, mx=False, my=False)
        s.stroke([(17.5 * math.cos(a), 17.5 * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 90)], .9, mx=False, my=False)
        k = {"clover3": 3, "clover4": 4, "clover5": 5}.get(shape, 4)
        for i in range(k * 2):
            a = -math.pi / 2 + math.pi * i / k
            s.stroke([(21 * math.cos(a), 21 * math.sin(a)), (25 * math.cos(a), 25 * math.sin(a))], 1.6, .8, False, False)
        for loop in emblem_loops(shape):
            s.poly([(px * 5.7, -py * 5.7) for px, py in loop], False, False)
        if shape in ("clover4", "clover5"):                # a gap between the leaves
            for i in range(k):
                a = -math.pi / 2 + (i + (0 if k == 4 else .5)) * 2 * math.pi / k
                s.stroke([(0, 0), (15 * math.cos(a), 15 * math.sin(a))], 1.1, 1.6, False, False, 0)
        s.stroke([(-18, 34), (18, 34)], 1.2, mx=False, my=False)
        s.stroke([(-14, -34), (14, -34)], 1.2, mx=False, my=False)
    else:                                                  # letters: small upright strokes of a made-up alphabet, in words
        s.stroke([(-17, -36), (17, -36)], 2, mx=False, my=False)
        rnd = random.Random(sum(map(ord, book)))
        line = -28
        while line < 38:
            px, end = -25, 25 if line < 30 else 2
            while px < end:
                for _ in range(rnd.randint(2, 5)):
                    if px > end:
                        break
                    kind_ = rnd.randrange(4)
                    s.stroke([(px, line - 2), (px, line + 2)], .95, mx=False, my=False)
                    if kind_ in (0, 2):
                        s.stroke([(px, line - 2), (px + 1.4, line - 2)], .95, mx=False, my=False)
                    if kind_ in (1, 2):
                        s.stroke([(px, line + 2), (px + 1.4, line + 2)], .95, mx=False, my=False)
                    if kind_ == 3:
                        s.stroke([(px, line), (px + 1.4, line)], .95, mx=False, my=False)
                    px += 2.9
                px += 2.6
            line += 7
    m = s.mask()
    img[m] = (.75 + .25 * rng.random(m.sum()))[:, None] * rgb(ink)
    return img


# ------------------------------------------------------------------ outlines (units from the emblem)
def leaf(angle, size, n=7):
    """A clover leaf: a heart with its point at the middle, turned by angle (0 = up)."""
    half = bez((0, .12), (.30, .42), (.86, .62), (.80, 1.12), n) + bez((.80, 1.12), (.74, 1.52), (.20, 1.56), (0, 1.22), n)[1:]
    pts = half + [(-x, y) for x, y in reversed(half[1:-1])]
    c, s = math.cos(-angle), math.sin(-angle)
    return [((x * c - y * s) * size, (x * s + y * c) * size) for x, y in pts]


def emblem_loops(shape, n=4):
    if shape == "clover3":
        stem = [(-.16, -.2), (.16, -.2), (.22, -1.35), (.62, -2.3), (.12, -2.3), (-.12, -1.35)]
        return [stem[::-1]] + [[(x, y + .12) for x, y in leaf(a, 1.52, n)] for a in (0, 2 * math.pi / 3.15, -2 * math.pi / 3.15)]
    if shape == "clover4":
        return [leaf(math.pi / 4 + i * math.pi / 2, 1.62, n) for i in range(4)]
    if shape == "clover5":
        return [leaf(i * 2 * math.pi / 5, 1.52, n) for i in range(5)]
    half = bez((0, 2.35), (.35, 1.35), (1.95, .75), (1.95, -.45), n + 3) + bez((1.95, -.45), (1.95, -1.55), (.65, -1.6), (.28, -.75), n + 1)[1:] + [(.42, -1.65), (.95, -2.2)]
    return [(half + [(-x, y) for x, y in reversed(half[1:])])[::-1]]


def board_outline(torn, seed):
    c = .45
    pts = [(X0, Y0), (X1 - c, Y0), (X1, Y0 + c), (X1, Y1 - c), (X1 - c, Y1), (X0, Y1)]
    if not torn:
        return pts
    r = random.Random(seed)
    def rag(a, b, n, inx, iny):
        out = []
        for i in range(n):
            t = (i + r.uniform(.2, .8)) / n
            d = r.choice((0, .08, .22, .55, .12))
            out.append((a[0] + (b[0] - a[0]) * t + inx * d, a[1] + (b[1] - a[1]) * t + iny * d))
        return out
    return ([(X0, Y0)] + rag((X0, Y0), (X1 - 1.6, Y0), 9, 0, 1) + [(X1 - 1.5, Y0 + .1), (X1 - 1.15, Y0 + .75), (X1 - .55, Y0 + .85), (X1 - .1, Y0 + 1.7)]
            + rag((X1, Y0 + 1.8), (X1, Y1 - 1.0), 10, -1, 0) + [(X1 - .2, Y1 - .8), (X1 - .75, Y1 - .55), (X1 - .9, Y1 - .05)]
            + rag((X1 - 1.0, Y1), (X0, Y1), 9, 0, -1) + [(X0, Y1)])


# ------------------------------------------------------------------ Blender
def material(name, img, glow=0.0, rough=.75, metallic=0.0):
    h, w = img.shape[:2]
    im = bpy.data.images.new(name, w, h)
    px = np.ones((h, w, 4), "f4")
    px[..., :3] = np.clip(img[::-1], 0, 1)
    im.pixels.foreach_set(px.ravel())
    im.pack()
    mat = bpy.data.materials.new(name)
    mat.use_nodes = True
    nt = mat.node_tree
    b = nt.nodes["Principled BSDF"]
    t = nt.nodes.new("ShaderNodeTexImage")
    t.image, t.interpolation, t.extension = im, "Closest", "EXTEND" if "cover" in name or "page" in name else "REPEAT"
    nt.links.new(t.outputs[0], b.inputs["Base Color"])
    b.inputs["Roughness"].default_value = rough
    b.inputs["Metallic"].default_value = metallic
    if glow:
        nt.links.new(t.outputs[0], b.inputs["Emission Color"])
        b.inputs["Emission Strength"].default_value = glow
    return mat


class Kit:
    def __init__(self, name):
        self.name, self.bm, self.mats = name, bmesh.new(), []
        self.uv = self.bm.loops.layers.uv.new("uv")

    def slot(self, mat):
        if mat not in self.mats:
            self.mats.append(mat)
        return self.mats.index(mat)

    def solid(self, pts, z0, z1, mat, bevel=0.0, uvf=None, hole=None, dome=None, open_=False):
        """An outline (x, y; counter-clockwise from +Z) extruded from z0 to z1, its z1 rim bevelled; dome = a raised middle point (x, y, z)."""
        bm = bmesh.new()
        up = z1 > z0
        base = [bm.verts.new((x, y, z0)) for x, y in pts]
        if hole:
            inner = [bm.verts.new((x, y, z0)) for x, y in hole]
            n = len(pts)
            for i in range(n):
                j = (i + 1) % n
                bm.faces.new((base[i], base[j], inner[j], inner[i]))
        else:
            bm.faces.new(base)
        r = bmesh.ops.extrude_face_region(bm, geom=bm.faces[:])
        top = [v for v in r["geom"] if isinstance(v, bmesh.types.BMVert)]
        for v in top:
            v.co.z = z1
        if bevel:
            tops = set(top)
            es = [e for e in bm.edges if e.verts[0] in tops and e.verts[1] in tops and any(any(v not in tops for v in f.verts) for f in e.link_faces)]
            bmesh.ops.bevel(bm, geom=es, offset=bevel, segments=1, affect="EDGES", profile=.5)
        if dome:
            f = max(bm.faces, key=lambda f: (f.calc_center_median().z * (1 if up else -1), f.calc_area()))
            c = bmesh.ops.poke(bm, faces=[f])["verts"][0]
            c.co = dome
        bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
        if open_:                                          # what lies on the cover needs no underside
            bmesh.ops.delete(bm, geom=[f for f in bm.faces if all(abs(v.co.z - z0) < 1e-5 for v in f.verts)], context="FACES")
        self.take(bm, mat, uvf)

    def take(self, bm, mat, uvf=None):
        mi = self.slot(mat)
        vm = {v: self.bm.verts.new(v.co) for v in bm.verts}
        for f in bm.faces:
            nf = self.bm.faces.new([vm[v] for v in f.verts])
            nf.material_index = mi
            n = f.normal
            for lp in nf.loops:
                c = lp.vert.co
                lp[self.uv].uv = uvf(c, n) if uvf else ((c.x + c.z) * .25, c.y * .25) if abs(n.y) < .7 else (c.x * .25, c.z * .25)
        bm.free()

    def quads(self):
        """What the game would draw: an n-gon is n - 2 triangles, two to a quad."""
        return math.ceil(sum((len(f.verts) - 2) / 2 for f in self.bm.faces))

    def obj(self, parent=None):
        me = bpy.data.meshes.new(self.name)
        self.bm.to_mesh(me)
        for m in self.mats:
            me.materials.append(m)
        o = bpy.data.objects.new(self.name, me)
        bpy.context.scene.collection.objects.link(o)
        o.parent = parent
        return o


def ring(cx, cy, r, n=20):
    return [(cx + r * math.cos(2 * math.pi * i / n), cy + r * math.sin(2 * math.pi * i / n)) for i in range(n)]


def corner(sx, sy, size, grow):
    """A stamped corner mount: straight outside, inside a curl with a trefoil tip pointing at the emblem."""
    g, L = -grow, size
    p = [(g, g), (L, g), (L + .3, .40), (L * .60, .92), (L * .72, L * .72), (.92, L * .60), (.40, L + .3), (g, L)]
    q = [((X0 + x if sx < 0 else X1 - x), (Y0 + y if sy < 0 else Y1 - y)) for x, y in p]
    return q if sx * sy > 0 else q[::-1]


def uv_mount(sx, sy):
    """The engraved corner: its own small picture, the outer corner at the lower left."""
    return lambda c, n: ((X1 - c.x if sx > 0 else c.x - X0) / 2.9 * .98 + .01, (Y1 - c.y if sy > 0 else c.y - Y0) / 2.9 * .98 + .01)


def cover(kit, mats, book, sign, emblem):
    """One board with its metalwork. sign +1 = its outside looks to +Z, -1 to -Z."""
    torn, shape = BOOKS[book][6], BOOKS[book][4]
    z0 = ZF if sign > 0 else ZB
    z = z0 + sign * T
    cmat = mats["cover" if emblem else "cover_back"]
    def uvc(c, n):
        u = (c.x - X0) / (X1 - X0)
        return (min(.999, max(.001, u if sign > 0 else 1 - u)), min(.999, max(.001, (c.y - Y0) / (Y1 - Y0))))
    kit.solid(board_outline(torn, 5 if sign > 0 else 8), z0, z, cmat, 0 if torn else .10, uvc)
    met = mats["metal"]
    if not torn:
        a, b = .38, .72
        def rect(i):
            return [(X0 + i, Y0 + i), (X1 - i, Y0 + i), (X1 - i, Y1 - i), (X0 + i, Y1 - i)]
        kit.solid(rect(a), z - sign * .02, z + sign * .13, met, 0, open_=True, hole=rect(b))
        for sx in (-1, 1):
            for sy in (-1, 1):
                kit.solid(corner(sx, sy, 2.45, .10 if sx > 0 else -.02), z0 + sign * (.02 if sx > 0 else T - .05), z + sign * .24, mats["mount"], 0, open_=True, uvf=uv_mount(sx, sy))
    else:                                                 # one mount left, bent off the leather
        kit.solid(corner(-1, 1, 2.45, -.05), z - sign * .05, z + sign * .16, mats["mount"], 0, open_=True, uvf=uv_mount(-1, 1))
    r = 2.95
    if emblem:
        if torn:
            full = ring(CX, CY, r, 20)
            inn = ring(CX, CY, r - .28, 20)
            seg = list(range(3, 17))                      # the ring is broken open
            kit.solid([full[i] for i in seg] + [inn[i] for i in reversed(seg)], z - sign * .02, z + sign * .16, met, 0, open_=True)
        else:
            kit.solid(ring(CX, CY, r, 20), z - sign * .02, z + sign * .20, met, 0, open_=True, hole=ring(CX, CY, r - .34, 20))
        for i, loop in enumerate(emblem_loops(shape, 3)):
            pts = [(CX + x, CY + y) for x, y in loop][::-1]
            mx, my = sum(p[0] for p in pts) / len(pts), sum(p[1] for p in pts) / len(pts)
            stem = shape == "clover3" and i == 0
            kit.solid(pts, z - sign * .02, z + sign * .20, mats["emblem"], 0, open_=True, dome=None if stem else (mx, my, z + sign * .46))
    else:
        k = .62
        for loop in emblem_loops(shape, 2):
            pts = [(CX + x * k, CY + y * k) for x, y in loop][::-1]
            kit.solid(pts, z - sign * .02, z + sign * .12, met, 0, open_=True)
        kit.solid(ring(CX, CY, 2.0, 14), z - sign * .02, z + sign * .12, met, 0, open_=True, hole=ring(CX, CY, 1.75, 14))


def spine(kit, mats, torn, flat=False):
    """The round back: a lofted strip with raised bands. flat = the open book, turned to face +Z at the hinge."""
    zm, half, bulge = (ZB + ZF) / 2, (ZF - ZB) / 2 + T, .95
    n = 6
    def prof(grow):
        out = []
        for i in range(n + 1):
            a = math.pi * i / n
            out.append((X0 + .12 - (bulge + grow) * math.sin(a) ** .8, zm - (half + (grow * .6)) * math.cos(a)))
        return out
    def strip(y0, y1, grow, mat, uvs):
        bm = bmesh.new()
        p = prof(grow)
        lo = [bm.verts.new((x, y0, z)) for x, z in p]
        hi = [bm.verts.new((x, y1, z)) for x, z in p]
        for i in range(n):
            bm.faces.new((lo[i], lo[i + 1], hi[i + 1], hi[i]))
        bm.faces.new(lo[::-1]); bm.faces.new(hi)
        bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
        kit.take(bm, mat, uvs)
    strip(Y0, Y1, 0, mats["spine"], lambda c, nn: (min(.999, max(.001, (c.z - (zm - half)) / (2 * half))), min(.999, max(.001, (c.y - Y0) / (Y1 - Y0)))))
    ys = (Y0 + .55, 4.62, 8.0, 11.38, Y1 - .55)
    for i, y in enumerate(ys):
        if torn and i in (1, 4):
            continue
        strip(y - .24, y + .24, .16, mats["metal"], None)


def pages(kit, mats, torn, z0, z1, xa, xb):
    r = random.Random(3)
    n = 5
    for i in range(n):
        a, b = z0 + (z1 - z0) * i / n, z0 + (z1 - z0) * (i + 1) / n
        k = .16 * abs(i - 2) * -1 + .32
        j = (r.uniform(-.35, .3), r.uniform(-.25, .3), r.uniform(-.25, .3)) if torn else (0, 0, 0)
        pts = [(xa, Y0 + .38 + j[1]), (xb - k + j[0], Y0 + .38 + j[1]), (xb - k + j[0], Y1 - .38 - j[2]), (xa, Y1 - .38 - j[2])]
        kit.solid(pts, a, b, mats["edge"], 0, lambda c, nn: (c.y * .125 if abs(nn.x) > .5 else c.x * .125, c.z * 1.1))


def materials(book):
    cov, metal, emb, ink, shape, kind, torn = BOOKS[book]
    rng = np.random.default_rng(7)
    return {
        "cover": material("cover", cover_image(book, 1), rough=.8), "cover_back": material("cover_back", cover_image(book, 0), rough=.8),
        "spine": material("cover_spine", spine_image(book), rough=.8),
        "metal": material("metal", metal_image(metal, rng, torn), rough=.42, metallic=.35),
        "mount": material("cover_mount", mount_image(metal, rng, torn), rough=.42, metallic=.35),
        "emblem": material("emblem", metal_image(emb, rng, torn), rough=.35, metallic=.25, glow=0 if torn else .18),
        "edge": material("edge", page_edge(rng, torn)),
        "pageL": material("pageL", page_image(book, 0), glow=.06), "pageR": material("pageR", page_image(book, 1), glow=.06),
    }


def closed(book, mats):
    k = Kit("closed")
    cover(k, mats, book, 1, True)
    cover(k, mats, book, -1, False)
    spine(k, mats, BOOKS[book][6])
    pages(k, mats, BOOKS[book][6], ZB, ZF, X0 + .1, X1 - .35)
    return k


GAP = (ZF - ZB) / 2


def build_half(book, mats, side):
    """+1 = back cover half (reader's right), -1 = front cover half (reader's left): a board with its page block, in closed-book units."""
    torn = BOOKS[book][6]
    k = Kit("half")
    cover(k, mats, book, -side, side < 0)
    # the page block of this half lies on the board's inside and faces the reader
    zi, up = (ZB, 1) if side > 0 else (ZF, -1)
    n, th = 8, GAP - .06
    rag = random.Random(11 + side)
    px0 = X0 - .62                                         # the paper runs into the gutter, so the two pages meet
    xs = [px0 + (X1 - .4 - px0) * i / n for i in range(n + 1)]
    hs = [zi + up * th * (.10 + .90 * min(1, (i / n) * 3.2) ** .5) - up * .12 * (i / n) for i in range(n + 1)]
    bm = bmesh.new()
    y0, y1 = Y0 + .38, Y1 - .38
    cut = [(rag.choice((0, .1, .3, .05)), rag.choice((0, .1, .25, .4))) if torn else (0, 0) for _ in xs]
    lo = [bm.verts.new((x, y0 + c[0], h)) for x, h, c in zip(xs, hs, cut)]
    hi = [bm.verts.new((x, y1 - c[1], h)) for x, h, c in zip(xs, hs, cut)]
    for i in range(n):
        bm.faces.new((lo[i], lo[i + 1], hi[i + 1], hi[i]) if up > 0 else (lo[i], hi[i], hi[i + 1], lo[i + 1]))
    def uvp(c, nn, side=side):
        u = (c.x - px0) / (X1 - .4 - px0)
        return (min(.999, max(.001, u if side > 0 else 1 - u)), min(.999, max(.001, (c.y - y0) / (y1 - y0))))
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
    k.take(bm, mats["pageR" if side > 0 else "pageL"], uvp)
    b2 = bmesh.new()                                   # the block's three visible edges
    l2 = [b2.verts.new((x, y0 + c[0], h - up * .01)) for x, h, c in zip(xs, hs, cut)]
    h2 = [b2.verts.new((x, y1 - c[1], h - up * .01)) for x, h, c in zip(xs, hs, cut)]
    l0 = [b2.verts.new((x, y0, zi)) for x in xs]
    h0 = [b2.verts.new((x, y1, zi)) for x in xs]
    for i in range(n):
        b2.faces.new((l0[i], l0[i + 1], l2[i + 1], l2[i])); b2.faces.new((h0[i], h2[i], h2[i + 1], h0[i + 1]))
    b2.faces.new((l0[n], h0[n], h2[n], l2[n]))
    bmesh.ops.recalc_face_normals(b2, faces=b2.faces)
    k.take(b2, mats["edge"], lambda c, nn: (c.y * .125 if abs(nn.x) > .5 else c.x * .125, c.z * 1.1))
    return k


def half_matrix(side, deg):
    """Puts a half on its hinge: deg 90 = the closed book, 0 = lying flat, the reader at +Z."""
    zi, a = (ZB if side > 0 else ZF), math.radians(deg)
    m = Matrix.Translation((8 + side * GAP * math.sin(a), 0, 8)) @ Matrix.Rotation(-a if side > 0 else math.pi + a, 4, "Y")
    return m @ Matrix.Translation((-X0 + .1, 0, -zi))


def spine_matrix(deg):
    s = (GAP * math.sin(math.radians(deg)) + T) / (GAP + T)
    return Matrix.Translation((8, 0, 8 - .15)) @ Matrix.Rotation(-math.pi / 2, 4, "Y") @ Matrix.Scale(s, 4, (0, 0, 1)) @ Matrix.Translation((-X0, 0, -8))


def opened(book, mats, deg=24):
    """The open book: (root, [right half, left half, spine], quads)."""
    root = bpy.data.objects.new("open", None)
    bpy.context.scene.collection.objects.link(root)
    kits = [build_half(book, mats, 1), build_half(book, mats, -1), Kit("back")]
    spine(kits[2], mats, BOOKS[book][6])
    objs = [k.obj(root) for k in kits]
    pose(objs, deg)
    return root, objs, sum(k.quads() for k in kits)


def pose(objs, deg):
    objs[0].matrix_local, objs[1].matrix_local, objs[2].matrix_local = half_matrix(1, deg), half_matrix(-1, deg), spine_matrix(deg)


def scene(w, h, samples=24):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    sc = bpy.context.scene
    sc.render.engine = "CYCLES"
    sc.cycles.samples, sc.cycles.use_denoising, sc.cycles.max_bounces = samples, False, 3
    sc.render.resolution_x, sc.render.resolution_y = w, h
    sc.view_settings.view_transform = "Standard"
    sc.world = bpy.data.worlds.new("w")
    sc.world.use_nodes = True
    sc.world.node_tree.nodes["Background"].inputs[0].default_value = (.30, .28, .36, 1)
    sc.world.node_tree.nodes["Background"].inputs[1].default_value = .9
    sc.render.film_transparent = True
    for rot, e, col in (((math.radians(-38), math.radians(-32), 0), 3.4, (1, .95, .86)), ((math.radians(20), math.radians(55), 0), .9, (.6, .7, 1))):
        l = bpy.data.lights.new("s", "SUN")
        l.energy, l.color, l.angle = e, col, .05
        o = bpy.data.objects.new("s", l)
        o.rotation_euler = rot
        sc.collection.objects.link(o)
    cam = bpy.data.cameras.new("c")
    cam.type, cam.ortho_scale = "ORTHO", 68
    o = bpy.data.objects.new("c", cam)
    o.location = (0, 0, 80)
    sc.collection.objects.link(o)
    sc.camera = o
    return sc


def place(root, x, y, rx, ry, rz=0, s=1.0):
    m = Matrix.Translation((x, y, 0)) @ Matrix.Rotation(math.radians(rz), 4, "Z") @ Matrix.Rotation(math.radians(rx), 4, "X") @ Matrix.Rotation(math.radians(ry), 4, "Y") @ Matrix.Scale(s, 4)
    root.matrix_world = m @ Matrix.Translation((-8, -8, -8))


def main(out, books):
    os.makedirs(out, exist_ok=True)
    for b in books:
        sc = scene(1700, 520)
        mats = materials(b)
        k = closed(b, mats)
        q = k.quads()
        o = k.obj()
        place(o, -25, 0, 10, 32)
        o2 = o.copy()
        sc.collection.objects.link(o2)
        place(o2, -9.5, 0, 8, 148)
        root, _, qo = opened(b, mats)
        bpy.context.view_layer.update()
        place(root, 15, 0, -14, 0, 0, .95)
        sc.render.filepath = os.path.join(out, b + ".png")
        bpy.ops.render.render(write_still=True)
        print("BOOK", b, "closed quads", q, "open quads", qo, flush=True)


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2:] or list(BOOKS))

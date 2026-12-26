"""Rune layouts for staffs. Every helper returns a list of Part: quads that move as one rigid piece.

Units are the units of the weapon mesh file. +y runs up the pole, +z faces the viewer; `c` is the point a layout goes round.
    parts = R.ring("water", 5, y=0) + R.spiral("nature", ...)
    R.count(parts)                           # quads, both faces counted
    lines = R.to_mesh(parts, place)          # `orbit` and `q` lines for the weapon's .txt
See README.md for which layout belongs to which element and what they cost."""
import math
from dataclasses import dataclass, field

from alphabets import ELEMENTS
from art import BAND_H, CELL, COLS, MOTE, THREAD

BUDGET = 60


def V(*a): return tuple(float(x) for x in a)
def add(a, b): return (a[0] + b[0], a[1] + b[1], a[2] + b[2])
def mul(a, k): return (a[0] * k, a[1] * k, a[2] * k)
def cross(a, b): return (a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])
def norm(a):
    n = math.sqrt(sum(x * x for x in a)) or 1
    return mul(a, 1 / n)


@dataclass
class Part:
    """`speed` in degrees per tick about `axis` through `pivot` (0 = stands still)."""
    pivot: tuple = (0., 0., 0.)
    axis: tuple = (0., 1., 0.)
    speed: float = 0.
    quads: list = field(default_factory=list)       # (texture, 4 corners: bottom-left, bottom-right, top-right, top-left, (u0, v0, u1, v1) in 0..1)


def cell(k): return (k % COLS / COLS, k // COLS / 3, (k % COLS + 1) / COLS, (k // COLS + 1) / 3)


def quad(part, tex, bl, br, tr, tl, uv, back=True):
    """One picture; `back` adds the far face (the body pass culls), with the runes still reading the right way round."""
    part.quads.append((tex, (bl, br, tr, tl), uv))
    if back: part.quads.append((tex, (br, bl, tl, tr), uv))


def card(part, el, k, c, right, up, size, back=True):
    """One rune (or THREAD / MOTE) centred on `c`. `size` is the height of the drawing itself; the cell has a margin for the halo."""
    h = size * CELL / 16 / 2
    r, u = mul(norm(right), h), mul(norm(up), h)
    quad(part, el + "_glyphs", add(add(c, mul(r, -1)), mul(u, -1)), add(add(c, r), mul(u, -1)), add(add(c, r), u), add(add(c, mul(r, -1)), u), cell(k), back)


def thread(part, el, a, b, width):
    """A thin glowing line from a to b, facing the viewer."""
    d = norm(add(b, mul(a, -1)))
    s = mul(norm(cross((0, 0, 1), d)), width * CELL / 2 / 2)
    quad(part, el + "_glyphs", add(a, mul(s, -1)), add(b, mul(s, -1)), add(b, s), add(a, s), cell(THREAD))


def frame(tilt, yaw):
    """Axes of a circle whose normal leans `tilt` degrees off the pole, toward `yaw`."""
    t, y = math.radians(tilt), math.radians(yaw)
    n = V(math.sin(t) * math.sin(y), math.cos(t), math.sin(t) * math.cos(y))
    a = norm(cross(n, V(0, 0, 1) if abs(n[2]) < .9 else V(1, 0, 0)))
    return n, a, cross(a, n)


def on(c, a, b, r, deg):
    t = math.radians(deg)
    return add(c, add(mul(a, math.cos(t) * r), mul(b, math.sin(t) * r)))


# ------------------------------------------------------------------------------------------------------------ the layouts
def ring(el, r, size, n=10, c=(0, 0, 0), tilt=20, yaw=20, speed=.8, wave=0, waves=2, motes=False):
    """Loose runes standing on a circle, facing out. `wave` lets them rise and fall round the ring."""
    nrm, a, b = frame(tilt, yaw)
    p = Part(c, nrm, speed)
    for i in range(n):
        t = 360 * i / n
        q = add(on(c, a, b, r, t), mul(nrm, wave * math.sin(math.radians(t * waves))))
        side = add(on((0, 0, 0), a, b, 1, t + 90), mul(nrm, wave / r * waves * math.cos(math.radians(t * waves))))
        out = on((0, 0, 0), a, b, 1, t)
        up = cross(out, norm(side))
        up = up if up[1] * nrm[1] >= 0 else mul(up, -1)
        card(p, el, i % 10, q, norm(cross(up, out)), up, size)
        if motes: card(p, el, MOTE, on(c, a, b, r, t + 180 / n), cross(nrm, on((0, 0, 0), a, b, 1, t + 180 / n)), nrm, size * .7)
    return [p]


def ribbon_runes(r, width, sweep=360): return round(math.radians(sweep) * r / (width * CELL / BAND_H))


def hoop(el, r, width, c=(0, 0, 0), tilt=20, yaw=20, speed=.8, segs=20, start=0, sweep=360, runes=10, first=0, lift=0):
    """The ribbon: runes between the element's own borders. sweep < 360 makes a piece of it.
    A rune keeps its shape when runes = 6.28 * r * (sweep / 360) / (width * .75); ribbon_runes() works that out."""
    nrm, a, b = frame(tilt, yaw)
    p, o = Part(c, nrm, speed), add(c, mul(nrm, lift))
    h = mul(nrm, width / 2)
    # the ribbon is laid the way that reads left to right from outside
    s = 1 if sum(x * y for x, y in zip(cross(nrm, a), b)) > 0 else -1
    for i in range(segs):
        t0, t1 = (start + s * sweep * i / segs), (start + s * sweep * (i + 1) / segs)
        q0, q1 = on(o, a, b, r, t0), on(o, a, b, r, t1)
        u0, u1 = (first + runes * i / segs) / 10, (first + runes * (i + 1) / segs) / 10
        base = math.floor(u0 + 1e-6)                       # each quad stays inside one copy of the strip (weapon skins do not tile)
        assert u1 - base <= 1 + 1e-6, "a segment may not cross the end of the strip: pick segs so that 10 runes end on a segment"
        quad(p, el + "_band", add(q0, mul(h, -1)), add(q1, mul(h, -1)), add(q1, h), add(q0, h), (u0 - base, 0, u1 - base, 1))
    return [p]


def spiral(el, r0, r1, y0, y1, turns, n, size, c=(0, 0, 0), speed=.6, phase=0, s1=None, first=0, stem=0):
    """Runes climbing round the pole; r0 to r1 opens or closes it, size to s1 grows or shrinks them. `stem` = pieces of a thread that joins them."""
    p = Part(c, V(0, 1, 0), speed)
    for i in range(n):
        k = i / max(1, n - 1)
        t, r = math.radians(phase + 360 * turns * k), r0 + (r1 - r0) * k
        out = V(math.sin(t), 0, math.cos(t))
        climb = (y1 - y0) / (math.radians(360 * turns) * max(.1, (r0 + r1) / 2))
        right = norm(V(math.cos(t), climb, -math.sin(t)))
        card(p, el, (first + i) % 10, add(c, V(out[0] * r, y0 + (y1 - y0) * k, out[2] * r)), right, cross(out, right), size + ((s1 or size) - size) * k)
    if stem: _helix(p, el + "_glyphs", c, r0 - .15, r1 - .15, y0, y1, turns, stem, 2.4, 2.4, phase, lambda i: cell(THREAD), even=True)
    return [p]


def _helix(p, name, c, r0, r1, y0, y1, turns, segs, w0, w1, phase, uv, even=False):
    """A strip wound round the pole, w0 to w1 wide."""
    def at(k):
        t, r = math.radians(phase + 360 * turns * k), r0 + (r1 - r0) * k
        return add(c, V(math.sin(t) * r, y0 + (y1 - y0) * k, math.cos(t) * r)), V(0, (w0 + (w1 - w0) * k) / 2, 0)
    ks = [0.]                                              # each piece is as long as the strip is wide there, so the runes keep their shape as it opens
    w, r = (lambda k: w0 + (w1 - w0) * k), (lambda k: math.hypot(r0 + (r1 - r0) * k, (y1 - y0) / math.radians(360 * turns)))
    for i in range(segs): ks.append(ks[-1] + (1 if even else w(ks[-1]) / r(ks[-1])))
    for i in range(segs):
        (a, h), (b, g) = at(ks[i] / ks[-1]), at(ks[i + 1] / ks[-1])
        quad(p, name, add(a, mul(h, -1)), add(b, mul(g, -1)), add(b, g), add(a, h), uv(i))


def coil(el, r0, r1, y0, y1, turns, w0, w1, c=(0, 0, 0), speed=.8, phase=0, segs=25, copies=1):
    """The ribbon itself wound round the pole like a peel; `copies` times the 10 runes along its length (segs must divide by it)."""
    p, per = Part(c, V(0, 1, 0), speed), segs // copies
    assert segs % copies == 0
    _helix(p, el + "_band", c, r0, r1, y0, y1, turns, segs, w0, w1, phase, lambda i: (i % per / per, 0, (i % per + 1) / per, 1))
    return [p]


def arc(el, r, a0, a1, n, size, c=(0, 0, 0), line=0, ease=0, order=None):
    """A short arc standing upright behind or above the head, runes with their feet to the centre. Angles from 12 o'clock.
    `ease` makes the middle runes bigger than the ends; `line` > 0 joins them with a thread of that width."""
    p = Part(c)
    pt = lambda t, rr: add(c, V(math.sin(math.radians(t)) * rr, math.cos(math.radians(t)) * rr, 0))
    for i in range(n):
        k = i / max(1, n - 1)
        t = a0 + (a1 - a0) * k
        up = V(math.sin(math.radians(t)), math.cos(math.radians(t)), 0)
        card(p, el, (order or range(10))[i % 10], pt(t, r), V(up[1], -up[0], 0), up, size * (1 + ease * math.sin(math.pi * k)))
    if line:
        for i in range(8): thread(p, el, pt(a0 + (a1 - a0) * i / 8, r - size), pt(a0 + (a1 - a0) * (i + 1) / 8, r - size), line)
    return [p]


def column(el, x, y0, y1, n, size, c=(0, 0, 0), s1=None, sway=0, line=0, first=0):
    """Runes hanging or rising in one line beside the pole; s1 lets them shrink, sway bends the line into an S."""
    p, pts = Part(c), []
    for i in range(n):
        k = i / max(1, n - 1)
        pts.append(add(c, V(x + sway * math.sin(2 * math.pi * k), y0 + (y1 - y0) * k, 0)))
        card(p, el, (first + i) % 10, pts[-1], V(1, 0, 0), V(0, 1, 0), size + ((s1 or size) - size) * k)
    if line:
        for q0, q1 in zip(pts, pts[1:]): thread(p, el, add(q0, V(0, 0, -.05)), add(q1, V(0, 0, -.05)), line)
    return [p]


def broken_orbit(el, r, width, pieces, c=(0, 0, 0), speed=.9, segs=None):
    """Torn pieces of the ribbon, each on its own tilt: pieces = [(start, sweep, tilt, yaw, first rune, runes)]. They turn together."""
    out = Part(c, V(0, 1, 0), speed)
    for start, sweep, tilt, yaw, first, runes in pieces:
        out.quads += hoop(el, r, width, c, tilt, yaw, 0, segs or runes, start, sweep, runes, first)[0].quads
    return [out]


def engraved(el, half, y0, y1, n, size, faces=2, c=(0, 0, 0)):
    """Cut into the pole: runes flush on its flat faces (front, back, then the sides). One quad each, no motion."""
    p = Part(c)
    dirs = [(V(0, 0, 1), V(1, 0, 0)), (V(0, 0, -1), V(-1, 0, 0)), (V(1, 0, 0), V(0, 0, -1)), (V(-1, 0, 0), V(0, 0, 1))][:faces]
    for f, (out, right) in enumerate(dirs):
        for i in range(n):
            card(p, el, (i + f * n) % 10, add(c, add(mul(out, half + .02), V(0, y0 + (y1 - y0) * i / max(1, n - 1), 0))), right, V(0, 1, 0), size, back=False)
    return [p]


def dial(el, r, size, n=10, c=(0, 0, 0), tilt=90, yaw=0, speed=.3, at=.82, plate=True, upright=False):
    """A flat disc: the element's plate with runes between its rims, feet to the centre. tilt 90 = stands facing the viewer, 0 = lies like a halo."""
    nrm, a, b = frame(tilt, yaw)
    if sum(x * y for x, y in zip(cross(a, b), nrm)) < 0: b = mul(b, -1)
    p = Part(c, nrm, speed)
    if plate:
        A, B = mul(a, r), mul(b, r)
        quad(p, el + "_plate", add(c, add(mul(A, -1), mul(B, -1))), add(c, add(A, mul(B, -1))), add(c, add(A, B)), add(c, add(mul(A, -1), B)), (0, 0, 1, 1))
    for i in range(n):
        t = 90 - 360 * i / n
        up = on((0, 0, 0), a, b, 1, t)
        for f in (1, -1):
            q = Part()
            card(q, el, i % 10, add(on(c, a, b, r * at, t), mul(nrm, .06 * f)), mul(cross(up, nrm), f), up, size, back=False)
            p.quads += q.quads
    return [p]


def chart(el, points, size, c=(0, 0, 0), width=.12, speed=0):
    """A constellation: runes on free points (x, y, z), joined by threads in order."""
    p = Part(c, V(0, 1, 0), speed)
    pts = [add(c, V(*q)) for q in points]
    for a, b in zip(pts, pts[1:]):                       # threads stop short of the runes
        d = norm(add(b, mul(a, -1)))
        thread(p, el, add(a, mul(d, size * .75)), add(b, mul(d, -size * .75)), width)
    for i, q in enumerate(pts): card(p, el, i % 10, q, V(1, 0, 0), V(0, 1, 0), size)
    return [p]


# ------------------------------------------------------------------------------------------------------------ out to the mod
def count(parts): return sum(len(p.quads) for p in parts)


def to_mesh(parts, place, first_layer=3):
    """Lines for a weapon mesh file: every part becomes an orbit layer (3 and up); a still part is one with speed 0. That keeps the magic out of
    the layers the game measures for grip, length and size, so the hold does not move.
    `place` = {texture name: (x, y, w, h, skin size)}: where that picture was pasted in the weapon's skin and glow map, in pixels."""
    out, layer = [], first_layer
    for p in parts:
        out.append("orbit %d %.4f %.4f %.4f %.4f %.4f %.4f %.3f 0 1" % (layer, *p.pivot, *p.axis, p.speed))
        for tex, (bl, br, tr, tl), (u0, v0, u1, v1) in p.quads:
            x, y, w, h, s = place[tex]
            U, W = (lambda u: (x + u * w) / s * 128), (lambda v: (y + v * h) / s * 128)
            n = norm(cross(add(br, mul(bl, -1)), add(tl, mul(bl, -1))))
            verts = [(*bl, U(u0), W(v1)), (*br, U(u1), W(v1)), (*tr, U(u1), W(v0)), (*tl, U(u0), W(v0))]
            out.append("q %d %s %.4f %.4f %.4f" % (layer, " ".join("%.4f" % f for q in verts for f in q), *n))
        layer += 1
    return out


# One sample per element, no two the same. The staff builders pick from these ideas, they are not a rule. Pole radius .6, head at y = 0.
SAMPLES = {
    "fire": ("tilted ring, ribbon", lambda: hoop("fire", 6.2, 2.7, tilt=20, yaw=25, runes=20)),
    "water": ("rolling tide ring", lambda: ring("water", 6.4, 2.2, 10, c=(0, -.6, 0), tilt=8, yaw=10, wave=1.3, waves=2, motes=True)),
    "ice": ("snow-crystal dial", lambda: dial("ice", 7.4, 2.2, 6, c=(0, 0, -1.7), speed=.25, at=.80)),
    "storm": ("broken orbit, three torn pieces", lambda: broken_orbit("storm", 6.4, 2.7, [(212, 92, 34, 5, 0, 5), (335, 74, 10, 60, 5, 4), (88, 92, 26, -30, 5, 5)])),
    "wind": ("wound ribbon, opening like a funnel", lambda: coil("wind", 1.6, 6.0, -10.5, 3.0, 2.0, 1.4, 3.2, speed=1.1, segs=30, copies=3, phase=60)),
    "earth": ("engraved in the pole", lambda: engraved("earth", .95, -13.4, -4.6, 5, 1.55, faces=4)),
    "light": ("halo lying above the head", lambda: dial("light", 6.6, 1.5, 8, c=(0, 3.7, 0), tilt=30, yaw=0, speed=.35, at=.83)),
    "dark": ("short arc, closing like an eclipse", lambda: arc("dark", 6.4, -150, 60, 8, 1.5, c=(0, 0, -1), ease=.75, line=.16)),
    "blood": ("drip column", lambda: column("blood", 0, -4.4, -13.6, 5, 2.5, s1=1.2, line=.2, c=(3.1, 0, 0)) + column("blood", 0, -3.6, -8.6, 3, 1.9, s1=1.1, line=.16, c=(-2.9, 0, 0), first=5)),
    "moon": ("phases in a low arc", lambda: arc("moon", 7.7, 112, 248, 7, 2.1, c=(0, 2.2, 1.6), ease=.25, order=[0, 1, 2, 3, 4, 7, 9])),
    "star": ("constellation", lambda: chart("star", [(-6.6, -3.4, 1), (-5.6, 1.6, -1), (-2.4, 5.4, .6), (2.0, 6.6, -.6), (5.4, 3.4, 1), (6.4, -1.6, -1), (3.4, -5.6, .6)], 2.1)),
    "soul": ("double helix, two flights", lambda: spiral("soul", 3.3, 3.3, -13.6, -4.6, .9, 6, 1.9, speed=.5, phase=-60, stem=8) + spiral("soul", 3.3, 3.3, -13.6, -4.6, -.9, 6, 1.9, speed=.5, phase=120, first=5, stem=8)),
    "nature": ("vine climbing the pole", lambda: spiral("nature", 1.5, 6.2, -14, 2.0, 1.75, 9, 1.8, s1=2.5, speed=.35, phase=-40, stem=20)),
    "mind": ("two crossed rings", lambda: hoop("mind", 6.9, 2.0, tilt=58, yaw=65, segs=15, speed=.5, runes=30) + hoop("mind", 5.6, 1.6, tilt=-52, yaw=65, segs=15, runes=30, speed=-.7)),
    "venom": ("serpent line", lambda: column("venom", 0, -14, 6.4, 9, 1.8, s1=2.3, sway=4.0, line=.3, c=(0, 0, -1.2))),
}

if __name__ == "__main__":
    for el, (what, make) in SAMPLES.items():
        parts = make()
        n = count(parts)
        assert el in ELEMENTS and 0 < n <= BUDGET, (el, n)
        place = {f"{el}_{k}": (0, 0, 64, 64, 512) for k in ("glyphs", "band", "plate")}
        for l in to_mesh(parts, place):
            v = l.split()
            assert len(v) == (25 if v[0] == "q" else 11), l       # what WeaponRenderer.parse / WeaponUpgrade.addOrbit read
        for p in parts:
            for _, _, uv in p.quads: assert all(-1e-6 <= u <= 1 + 1e-6 for u in uv), (el, uv)
        print(f"{el:8}{n:4} quads {len(parts)} part(s)  {what}")

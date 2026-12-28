"""Pieces the second looks share (owner, 2026-12-28): limbs of fur or scales in steps, claws, paws, hair. Model space of the limb, y down, the left side; djinn_blocky.Set.mirror makes the right one."""


def ring(B, piece, x0, x1, z0, z1, y, h, mat, lip=.35, lipmat=None):
    """One row of a limb: a band and the wider lip it ends in, so that the rows overlap in steps."""
    B(piece, (x0, y, z0), (x1, y + h, z1), mat)
    B(piece, (x0 - lip, y + h * .55, z0 - lip), (x1 + lip, y + h + .15, z1 + lip), lipmat or mat)


def hand(B, mat, claw, finger=None, long=1.0):
    """A hand of claws below the wrist (y 7.9): four fingers and a thumb."""
    ring(B, "gauntlet_l", -1.4, 3.4, -2.4, 2.4, 7.9, 2.3, mat, .3)
    for k in range(4):
        z = -2.55 + k * 1.32; out = (-14, -5, 5, 14)[k]; at = (2, 10, z + .5)
        B("gauntlet_l", (1.3, 10, z), (3.3, 11.7, z + 1.12), finger or mat, (("x", -out),), at)
        B("gauntlet_l", (1.55, 11.4, z + .12), (3.0, 11.6 + 1.4 * long, z + 1), claw, (("x", -out), ("z", 10)), at)
        B("gauntlet_l", (1.75, 11.4 + 1.4 * long, z + .28), (2.6, 11.4 + 2.8 * long, z + .84), claw, (("x", -out), ("z", 18)), at)
    B("gauntlet_l", (-1.6, 9.2, -3.1), (-.2, 11, -1.8), finger or mat, (("x", -18),))
    B("gauntlet_l", (-1.4, 10.8, -3.5), (-.4, 11 + 1.4 * long, -2.6), claw, (("x", -8),))


def foot(B, mat, claw, toe=None, long=1.0):
    B("greave_l", (-2.5, 10.4, -3.2), (2.5, 12, 2.6), mat)
    for k in range(3):
        x = -2.45 + k * 1.7; t = (14, 0, -14)[k]; at = (x + .75, 11, -3)
        B("greave_l", (x, 10.7, -4.9), (x + 1.5, 12, -3), toe or mat, (("y", t),), at)
        B("greave_l", (x + .25, 11.1, -4.7 - 1.5 * long), (x + 1.25, 12, -4.7), claw, (("y", t),), at)
        B("greave_l", (x + .45, 11.4, -4.5 - 2.4 * long), (x + 1.05, 12, -4.6 - 1.4 * long), claw, (("y", t),), at)


def stone(B, piece, at, r, glow, setting="gold", d=1.0):
    """A stone in a setting, both set on a corner."""
    x, y, z = at
    B(piece, (x - r, y - r, z - d * .5), (x + r, y + r, z + d * .6), setting, (("z", 45),))
    B(piece, (x - r * .6, y - r * .6, z - d), (x + r * .6, y + r * .6, z), glow, (("z", 45),))


def locks(s, mat, long, y=-8.2, wide=4.0, tip=None, n=5, back=5.0):
    """Hair down the back of the head: n locks of three steps, the middle ones the longest."""
    for k in range(n):
        x = (k - (n - 1) / 2) * 2 * wide / (n - 1 or 1); e = 1 - .34 * abs(x) / (wide or 1); ln = long * e + (k * 7 % 3) * .8; z = back + (k % 2) * .35; w = 2.3 * wide / (n - 1 or 1) + .3
        s.limb("helm", [(x, y, z), (x * 1.08, y + ln * .42, z + .9), (x * 1.05, y + ln * .76, z + 1.1), (x * .95, y + ln, z + .7)], [w, w * .85, w * .5], [mat, mat, tip or mat], .45)
    s.box("helm", (-4.4, -8.9, -2.6), (4.4, -7.7, 5.2), mat)


def frame(B, mat, trim, lining=None):
    """The open helm: a cap, a back plate and cheek plates; the face stays free."""
    B("helm", (-4.35, -8.6, -4.35), (4.35, -7.1, 4.4), mat, trim=trim)
    B("helm", (-4.35, -7.2, 4), (4.35, -.5, 4.5), mat, trim=trim)
    for x in (-1, 1):
        a, b = sorted((x * 4, x * 4.45))
        B("helm", (a, -7.2, -1.4), (b, -1.4, 4.2), mat); B("helm", (a, -4.4, -4.3), (b + .05 * x, .2, -2.2), trim)


def mirror(s, *more):
    for p in ("pauldron", "vambrace", "gauntlet", "greave", *more): s.mirror(p + "_l", p + "_r")


def torso(s, mat, trim, under, back=None, side=None):
    """Two breast plates, two rows below them, the flanks and a back plate."""
    B = s.box
    for x in (-1, 1):
        a, b = sorted((x * .1, x * 4.35)); B("chest", (a, .9, -2.8), (b, 5.6, -1.95), mat, (("y", x * 5),), (0, 3, -2.4), trim=trim)
        a, b = sorted((x * .2, x * 3.75))
        for k in range(2): B("chest", (a, 5.9 + k * 1.8, -2.45), (b, 7.5 + k * 1.8, -1.95), under)
        a, b = sorted((x * 3.95, x * 4.35)); B("chest", (a, 1, -2.2), (b, 9, 2.2), side or under)
    B("chest", (-4.35, .4, 1.95), (4.35, 9.4, 2.55), mat, trim=trim, back=back)


def skirt(s, front, side, back, trim, ln=8.6, buckle=None, under=None):
    """A belt with a stone, a cloth in front, one on each hip and two behind."""
    B = s.box; B("belt", (-4.4, 9.3, -2.4), (4.4, 11, 2.4), under or side, trim=trim)
    if buckle: stone(B, "belt", (0, 10.2, -2.9), 1.5, buckle, trim)
    B("belt", (-1.25, 11.4, -2.85), (1.25, 11.4 + ln * .85, -2.4), front, trim=trim)
    for x in (-1, 1):
        for a, b, z0, z1, l, r, m in ((1.4, 4.6, -3, -2.45, ln, (("x", -4), ("z", -x * 5)), side), (4.3, 4.88, -2.6, 2.6, ln * 1.05, (("z", -x * 7),), side), (.08, 4.7, 2.4, 2.95, ln * 1.12, (("x", 6), ("z", -x * 3)), back)):
            a, b = sorted((x * a, x * b)); B("belt", (a, 10.8, z0), (b, 10.8 + l, z1), m, r, (x * 3, 11, 0), trim=trim)


def shoulder(B, mat, trim, n=3, spread=1.0):
    """Plates that lie over one another down the shoulder, each wider than the one above."""
    for k in range(n): B("pauldron_l", (-1.35 + k * 1.1, -3.2 + k * 1.75, -2.65 - (k == 0) * .1), (3.6 + k * .28 * spread, -1.1 + k * 1.75, 2.65 + (k == 0) * .1), mat, (("z", 8 + k * 5 * spread),), (1 + k * .5, -2 + k * 1.6, 0), trim=trim)


def feathers(s, piece, plume, mats, angs, lens, w, at=lambda k: (0, 0, 0), **kw):
    """A row of feathers, each a little further back than the one before."""
    for k, (a, ln) in enumerate(zip(angs, lens)): x, y, z = at(k); plume(s, piece, (x, y, z + (k % 2) * .3), ln, w, a, mats, **kw)

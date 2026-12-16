"""Motifs of the follower-kit icons: one entry per skill id, drawn from its character's card (docs/owner/art/npc_designs/<id>/design.md).
pal = (main, second, accent/glow, dark background). A motif is a list of primitives in 32 px coordinates; the last item of each primitive is the palette index (or an RGB tuple)."""

import math

ICONS = {}


def crescent(cx, cy, r, off, n=14, flip=False):
    """Polygon of a crescent moon: the outer circle of radius r minus a circle shifted by off."""
    pts = []
    for i in range(n + 1):
        a = math.radians(-100 + 200 * i / n)
        pts.append((cx + r * math.cos(a) * (-1 if flip else 1), cy + r * math.sin(a)))
    r2 = r * 0.82
    for i in range(n + 1):
        a = math.radians(100 - 200 * i / n)
        pts.append((cx + off * (-1 if flip else 1) + r2 * math.cos(a) * (-1 if flip else 1), cy + r2 * math.sin(a)))
    return pts


def star(cx, cy, r1, r2, n=4, rot=-90):
    pts = []
    for i in range(n * 2):
        a = math.radians(rot + i * 180 / n)
        r = r1 if i % 2 == 0 else r2
        pts.append((cx + r * math.cos(a), cy + r * math.sin(a)))
    return pts


def gear(cx, cy, r, teeth, depth=2.2):
    pts = []
    for i in range(teeth * 4):
        a = math.radians(i * 360 / (teeth * 4))
        rr = r + depth if i % 4 in (0, 1) else r
        pts.append((cx + rr * math.cos(a), cy + rr * math.sin(a)))
    return pts


def ring(cx, cy, r, w, c=0):
    return ("arc", cx, cy, r, 0, 360, w, c)


def ngon(cx, cy, r, n, rot=0):
    return [(cx + r * math.cos(math.radians(rot + i * 360 / n)), cy + r * math.sin(math.radians(rot + i * 360 / n))) for i in range(n)]


def icon(iid, kind, pal, motif):
    ICONS[iid] = {"kind": kind, "pal": pal, "motif": motif}


# ---------------------------------------------------------------- Stonehide Brute (rust, tan stone, orange runes)
STONE = (0xB89A74, 0x7C6650, 0xFF8A2A, 0x2A1C14)

icon("monolith_stance", "extra", STONE, [
    ("poly", [(9, 6), (23, 6), (25, 11), (24, 25), (16, 28), (8, 25), (7, 11)], 0),      # the carved slab
    ("poly", [(11, 9), (21, 9), (22, 12), (21, 23), (16, 25), (11, 23), (10, 12)], 1),   # inner chiselled panel
    ("rect", 15, 11, 17, 21, 2),                                                          # glowing rune bar
    ("rect", 12, 15, 20, 17, 2),                                                          # rune cross
    ("rect", 6, 27, 26, 29, 1),                                                           # planted ground
])

icon("canyon_heart", "unique", STONE, [
    ("poly", [(16, 27), (6, 15), (6, 10), (10, 6), (14, 7), (16, 10), (18, 7), (22, 6), (26, 10), (26, 15)], 0),   # a heart of rock
    ("poly", [(16, 24), (9, 14), (9, 11), (11, 9), (14, 10), (16, 13), (18, 10), (21, 9), (23, 11), (23, 14)], 1),
    ("poly", [(15, 10), (17, 10), (18, 14), (16, 22), (14, 14)], 2),                      # glowing crack
    ("circle", 16, 16, 2.2, 2),                                                           # ember core
])


# ---------------------------------------------------------------- Moonblade Dancer (silver, violet, gold, navy night)
MOON = (0xD6DAF0, 0x7A58C8, 0xFFD25A, 0x141A38)

icon("eclipse_step", "extra", MOON, [
    ("arc", 14, 16, 8.5, 60, 300, 4.2, 0),                                                # the crescent moon
    ("circle", 22, 10, 3.0, 2),                                                           # the eclipsed sun
    ("line", 5, 27, 27, 7, 1.6, 1),                                                       # the flicker-cut
    ("line", 8, 28, 28, 10, 1.1, 2),
])

icon("phase_dancer", "unique", MOON, [
    ("poly", [(6, 26), (7, 22), (21, 8), (25, 6), (23, 10), (10, 25)], 1),                # the Waning Moonblade (violet)
    ("poly", [(26, 26), (25, 22), (11, 8), (7, 6), (9, 10), (22, 25)], 0),                # the Waxing Moonblade (silver)
    ("poly", crescent(16, 8, 4.5, 1.6), 2),                                               # moon above the cross
    ("circle", 16, 17, 1.8, 2),
    ("circle", 7, 14, 1.1, 0), ("circle", 25, 15, 1.1, 1), ("circle", 12, 5, 0.9, 1),     # petals
])

# ---------------------------------------------------------------- Cinder Sage (ember, ash, yellow fire, soot)
CIND = (0xE0702A, 0x8C8A92, 0xFFD04A, 0x1E1A1C)


def flame(cx, cy, h, w, c):
    return ("poly", [(cx, cy - h), (cx + w * 0.7, cy - h * 0.35), (cx + w, cy + h * 0.2), (cx + w * 0.5, cy + h * 0.7), (cx, cy + h * 0.8), (cx - w * 0.5, cy + h * 0.7), (cx - w, cy + h * 0.2), (cx - w * 0.6, cy - h * 0.3)], c)


icon("smoulder_ward", "extra", CIND, [
    ring(16, 16, 10.5, 2.0, 2), ("circle", 16, 16, 7, 1), flame(16, 15, 7, 4.5, 0), flame(16, 17, 4, 2.4, 2),
])

icon("hearth_keeper", "extra", CIND, [
    ("line", 6, 25, 26, 20, 2.4, 1), ("line", 6, 20, 26, 25, 2.4, 1),                      # logs
    flame(16, 14, 8, 5.5, 0), flame(16, 15, 4.5, 2.8, 2),
])

icon("kindled_wisdom", "unique", CIND, [
    ("line", 8, 28, 20, 9, 2.2, 1),                                                        # the gnarled staff
    ("line", 13, 20, 17, 21, 1.4, 1),
    ("circle", 21, 8, 5.0, 0), flame(21, 7, 6, 3.6, 2),                                    # the floating ember
    ("circle", 7, 9, 1.2, 1), ("circle", 11, 5, 1.0, 1), ("circle", 26, 18, 1.2, 1),       # drifting ash
])

# ---------------------------------------------------------------- Gale Lancer (jade, white, pale gold, deep teal)
GALE = (0x4FD08A, 0xEAF6EE, 0xFFE08A, 0x0F2A2A)

icon("gust_thrust", "extra", GALE, [
    ("line", 5, 27, 24, 8, 1.6, 1),
    ("poly", [(23, 5), (28, 4), (27, 9), (24, 10), (21, 8)], 0),
    ("arc", 14, 20, 8, 200, 330, 1.5, 1), ("arc", 12, 22, 11, 200, 300, 1.2, 2),
])

icon("featherfall_coat", "extra", GALE, [
    ("poly", [(8, 27), (6, 17), (10, 8), (20, 4), (26, 6), (25, 14), (18, 23)], 0),
    ("line", 7, 27, 24, 7, 1.2, 1),
    ("line", 12, 21, 8, 17, 1.0, 1), ("line", 16, 17, 12, 12, 1.0, 1), ("line", 20, 13, 17, 9, 1.0, 1),
])

icon("zephyr_lance", "unique", GALE, [
    ("line", 6, 27, 25, 6, 2.0, 1),
    ("poly", [(24, 3), (29, 2), (28, 8), (25, 9), (22, 7)], 0),
    ("arc", 16, 16, 10, 120, 300, 1.6, 0), ("arc", 16, 16, 6.5, 300, 480, 1.4, 2),
    ("poly", [(5, 12), (8, 9), (9, 12), (6, 14)], 1), ("poly", [(22, 24), (26, 22), (25, 26), (22, 27)], 1),
])

# ---------------------------------------------------------------- Aurora Maid (teal, pink, cream, night indigo)
AUR = (0x4FD6C8, 0xF29BD0, 0xFFF1C2, 0x15163A)

icon("silver_tray_draught", "extra", AUR, [
    ("ellipse", 16, 24, 12, 3.4, 2), ("ellipse", 16, 23, 10, 2.2, 1),
    ("poly", [(13, 22), (13, 15), (11, 12), (14, 8), (18, 8), (21, 12), (19, 15), (19, 22)], 0),
    ("rect", 14, 5, 18, 8, 2), ("poly", [(14, 16), (18, 16), (19, 21), (13, 21)], 1),
])

icon("lanterns_glow", "extra", AUR, [
    ("circle", 16, 17, 11, 0),
    ("rect", 11, 10, 21, 24, 2), ("rect", 13, 12, 19, 22, 1),
    ("rect", 10, 8, 22, 10, 2), ("rect", 10, 24, 22, 26, 2),
    ("arc", 16, 8, 4.5, 180, 360, 1.2, 2),
])

icon("aurora_hospitality", "unique", AUR, [
    ("poly", [(3, 22), (8, 16), (13, 15), (18, 10), (24, 6), (29, 5), (25, 10), (20, 14), (15, 19), (9, 22)], 0),
    ("poly", [(3, 26), (9, 21), (14, 21), (20, 16), (26, 12), (30, 11), (27, 16), (21, 20), (16, 25), (10, 27)], 1),
    ("poly", star(10, 9, 4.5, 1.6), 2), ("poly", star(24, 24, 3.2, 1.2), 2),
])

# ---------------------------------------------------------------- Void Fletcher (violet, magenta, gold, void black)
VOID = (0x9B5CFF, 0xE04BD8, 0xFFD25A, 0x0E0A1E)

icon("dark_star_arrow", "extra", VOID, [
    ("line", 5, 27, 22, 10, 1.8, 0),
    ("poly", star(24, 8, 6.5, 2.4), 2), ("circle", 24, 8, 2.0, 1),
    ("poly", [(5, 27), (4, 22), (8, 24)], 1), ("poly", [(5, 27), (10, 28), (8, 24)], 1),
])

icon("far_seeing_eye", "extra", VOID, [
    ("poly", [(3, 16), (9, 9), (16, 7), (23, 9), (29, 16), (23, 23), (16, 25), (9, 23)], 0),
    ("circle", 16, 16, 5.5, 1), ("circle", 16, 16, 2.4, 2),
    ("line", 16, 3, 16, 6, 1.1, 2), ("line", 6, 6, 8, 8, 1.1, 2), ("line", 26, 6, 24, 8, 1.1, 2),
])

icon("starlit_quiver", "unique", VOID, [
    ("arc", 22, 16, 13, 100, 260, 2.0, 2),                                                 # the bow limb
    ("line", 14, 4, 14, 28, 0.9, 1),                                                       # the light-thread string
    ("line", 5, 16, 22, 16, 1.2, 0), ("poly", [(23, 13), (28, 16), (23, 19)], 1),           # the nocked arrow
    ("poly", star(8, 6, 3, 1.1), 2), ("poly", star(10, 26, 2.6, 1.0), 2), ("poly", star(27, 6, 2.2, 0.8), 1),
])

icon("eternal_constellation", "ultimate", VOID, lambda t: [
    ("line", 6, 24, 12, 10, 1.0, 1), ("line", 12, 10, 21, 7, 1.0, 1), ("line", 21, 7, 26, 18, 1.0, 1), ("line", 26, 18, 16, 16, 1.0, 1), ("line", 16, 16, 6, 24, 1.0, 1),
    ("poly", star(16, 16, 8 + (1.2 if t is not None and int(t * 12) % 4 < 2 else 0), 2.4), 2),
    ("circle", 6, 24, 2.0, 0), ("circle", 12, 10, 2.0, 0), ("circle", 21, 7, 2.0, 0), ("circle", 26, 18, 2.0, 0),
    ("circle", 16, 16, 2.0, 1),
])

# ---------------------------------------------------------------- War-Doll Seraph (pearl, gold, core blue, cathedral navy)
DOLL = (0xF2EEE4, 0xE0B040, 0x5CC8FF, 0x14182E)

icon("halo_blade_orbit", "extra", DOLL, [
    ring(16, 16, 10, 1.6, 0),
    ("poly", [(16, 2), (18, 7), (14, 7)], 1), ("poly", [(30, 16), (25, 18), (25, 14)], 1), ("poly", [(16, 30), (14, 25), (18, 25)], 1), ("poly", [(2, 16), (7, 14), (7, 18)], 1),
    ("circle", 16, 16, 4.0, 0), ("circle", 16, 16, 1.8, 2),
])

icon("wing_lattice", "extra", DOLL, [
    ("poly", [(16, 26), (4, 20), (2, 10), (9, 14)], 0), ("poly", [(16, 26), (9, 14), (11, 4), (16, 14)], 0),
    ("poly", [(16, 26), (28, 20), (30, 10), (23, 14)], 0), ("poly", [(16, 26), (23, 14), (21, 4), (16, 14)], 0),
    ("line", 16, 26, 4, 14, 0.9, 1), ("line", 16, 26, 28, 14, 0.9, 1), ("circle", 16, 24, 2.4, 2),
])

icon("seraphic_arsenal", "unique", DOLL, [
    ring(16, 8, 6, 1.5, 2),
    ("line", 8, 29, 22, 9, 1.6, 0),
    ("poly", [(21, 12), (29, 5), (26, 14), (22, 17)], 1),
    ("circle", 16, 8, 2.0, 2), ("circle", 7, 26, 1.6, 1),
])

icon("seraph_protocol", "ultimate", DOLL, lambda t: [
    ("poly", [(16, 17), (3, 22), (2, 10)], 1), ("poly", [(16, 17), (29, 22), (30, 10)], 1),
    ("poly", [(16, 17), (7, 26), (3, 16)], 0), ("poly", [(16, 17), (25, 26), (29, 16)], 0),
    ("poly", [(16, 17), (12, 4), (20, 4)], 0),
    ring(16, 8, 5.5, 1.4, 1),
    ("circle", 16, 18, 4.0 + (0.9 if t is not None and int(t * 12) % 6 < 3 else 0), 2), ("circle", 16, 18, 2.0, 0),
])

# ---------------------------------------------------------------- Clockwork Golem (brass, bronze, amber core, dark workshop)
CLK = (0xC89B3C, 0x8A5A2A, 0xFFB020, 0x241810)

icon("clockface_bulwark", "extra", CLK, [
    ("circle", 16, 16, 12.5, 1), ("circle", 16, 16, 10.5, 0),
    ("line", 16, 6, 16, 8, 1.2, 1), ("line", 16, 24, 16, 26, 1.2, 1), ("line", 6, 16, 8, 16, 1.2, 1), ("line", 24, 16, 26, 16, 1.2, 1),
    ("line", 16, 16, 16, 9, 1.4, 2), ("line", 16, 16, 22, 19, 1.4, 2), ("circle", 16, 16, 1.8, 1),
])

icon("scalding_steam", "extra", CLK, [
    ("rect", 4, 22, 28, 27, 1), ("rect", 12, 14, 20, 22, 0),
    ("circle", 14, 10, 4.0, (242, 242, 242)), ("circle", 20, 7, 3.4, (220, 220, 220)), ("circle", 18, 12, 3.0, (237, 237, 237)),
    ("circle", 8, 24.5, 1.4, 2), ("circle", 24, 24.5, 1.4, 2),
])

icon("gearwork_fortress", "unique", CLK, [
    ("poly", gear(16, 16, 9, 8), 0), ("circle", 16, 16, 6, 1), ("circle", 16, 16, 3.6, 2),
    ("rect", 14.5, 3, 17.5, 6, 1),
])

icon("clocktower_sovereign", "ultimate", CLK, lambda t: [
    ("poly", [(16, 2), (24, 10), (8, 10)], 1),
    ("rect", 9, 10, 23, 29, 0), ("rect", 5, 27, 27, 30, 1),
    ("circle", 16, 17, 5.5, 3), ("circle", 16, 17, 4.5, (242, 230, 200)),
    ("line", 16, 17, 16 + 3.6 * math.sin(2 * math.pi * (t or 0)), 17 - 3.6 * math.cos(2 * math.pi * (t or 0)), 1.1, 1),
    ("line", 16, 17, 16 + 2.2 * math.sin(2 * math.pi * (t or 0) * 3), 17 - 2.2 * math.cos(2 * math.pi * (t or 0) * 3), 1.1, 2),
])

"""Ember Archmage icons: her proposed new look (rising flame hair, floating flame crown, crimson plume robe, Emberwake Staff, fledgling phoenix). usage: python make_icons.py [id ...]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
RED, ORANGE, YELLOW, WHITE = (212, 38, 26), (255, 124, 30), (255, 216, 84), (255, 250, 214)
ROBE, INK, HAIR, SKIN, RIM, WINE = (172, 30, 50), (44, 26, 40), (216, 74, 28), (214, 160, 122), (255, 190, 62), (196, 24, 44)
# hair parted in the middle with long side locks, gold eyes
HEADS["ember"] = ["...LLHHHH...", "..LLHHHHHH..", ".LLHHHHHHHD.", "LLHHHDHHHHHD", "LHHHDSSDHHHD", "LHHDSSSSDHHD", "HHSWBSSSWBHD", "HDSWBSSSWBHD", "HDSSSSSSSsHD", "HD.SSMMSs.HD", "HD..SSSs..DD"]
EMBER = Look(skin=SKIN, hair=HAIR, eye=(214, 140, 0), top=ROBE, leg=INK, trim=(240, 176, 60), front="ember", worn=("robe",))


# ---------------------------------------------------------------- her things
def wing(p, T, z, w, open_=1.0, ln=11, n=6):              # one wing in local units (out, forward): an arm, then long feathers from the wrist back to the shoulder. z = side, w = lift angle
    S = (1.4, .8); H = (S[0] + 5 * cos(w), S[1] + 5 * sin(w)); fs = []
    for i in range(n): u = i / (n - 1); fs.append((H[0] + (S[0] - H[0]) * u, H[1] + (S[1] - H[1]) * u, w + .3 - (.3 + 1.5 * open_) * u, ln * (1 - .34 * u)))
    for k, cs, wd in ((1, (YELLOW, (255, 178, 44)), 1.25), (.7, (ORANGE, (238, 92, 26)), 1.35), (.4, (RED, RED), 1.5)):
        for i, (bx, by, a, L) in reversed(list(enumerate(fs))):
            d = (cos(a), sin(a)); L *= k; q = [(-wd, -.5), (-wd, L * .6), (0, L), (wd, L * .6), (wd, -.5)]; p.poly([T(z * (bx + d[0] * v - d[1] * o), by + d[1] * v + d[0] * o) for o, v in q], cs[i % 2])
    p.line([T(z * S[0], S[1]), T(z * H[0], H[1])], RED, 2)


def phoenix(s, x, y, k, w, open_, t, call):               # the great bird from the front. w = wing lift (1.2 up, 0 level), open_ 0..1
    T = lambda o, u: (x + k * o, y - k * u); p = Pen()
    for v, c, e in ((-3.6, RED, 7.2), (3.6, RED, 7.2), (0, YELLOW, 10.4), (-1.7, ORANGE, 9.1), (1.7, ORANGE, 9.1)): d = v + .9 * sin(tau * t + v); p.poly([T(-1, -2), T(1, -2), T(d + 1.7, -2.4 - e * .72), T(d, -2.4 - e), T(d - 1.7, -2.4 - e * .72)], c)
    s.put(p)
    for z in (-1, 1): p = Pen(); wing(p, T, z, w, open_, 12); s.put(p)
    p = Pen(); p.poly([T(-2, 3), T(2, 3), T(2.6, .4), T(0, -4.6), T(-2.6, .4)], RED); p.poly([T(-1.1, 2), T(1.1, 2), T(1.2, 0), T(0, -3.4), T(-1.2, 0)], ORANGE)
    p.poly([T(-2.4, 7), T(-2.8, 10.2), T(-1.1, 8.6), T(0, 11), T(1.1, 8.6), T(2.8, 10.2), T(2.4, 7)], YELLOW); p.oval(*T(0, 5.2), 2.6 * k, RED)
    s.put(p); k > .8 and px(s.im, ["RYYR", "KYYK"] + ["KMMK"] * call + ["KOOK", ".KK."], int(x) - 2, int(T(0, 6)[1]) + 1, {"R": RED, "Y": YELLOW, "O": ORANGE, "M": (90, 10, 10), "K": K}, False); [s.im.putpixel((int(x - .5 + 1.5 * z), int(T(0, 6)[1])), WHITE + (255,)) for z in (-1, 1)]


SIDE = (["........Y...", ".......YYY..", ".Y.Y..YOOY..", "..YYY.YOOOY.", ".RRRRKYOOROY", ".RWRRKOOROYY", "YYRRRKOORRY.", "Y.RRRKORRKK.", "..RRRRKKKROO", "..ORRRRRROOY", "...YOOOO.OOY", "....Y.Y...YY"],
        ["............", "............", ".Y.Y........", "..YYY......Y", ".RRRR.....YO", ".RWRRR..RROY", "YYRRRKKKKROO", "Y.RRKOOOOKOY", "..RRKOROOYK.", "..ORRKOROOY.", "...YOKYOOY..", "......YYY..."])
FRONT = (["Y....Y.Y", "YY...YYY", "YOY..RRR", "YOOY.RWR", ".YOOYRRY", ".YOROORY", "..YORRRO", "..YOORRO", "...YOORO", "....Y.RO", ".....ROO", "....RO.Y", "....R.OY", "......Y."],
         [".....Y.Y", ".....YYY", ".....RRR", ".....RWR", "..YYYRRY", ".YOOORRY", "YOORRRRO", "YOROORRO", "YOY.YORO", "YO....RO", "Y....ROO", "....RO.Y", "....R.OY", "......Y."])
def small_bird(s, x, y, rows): px(s.im, rows, x, y, {"R": RED, "O": ORANGE, "Y": YELLOW, "W": WHITE, "K": K})   # the bird of the Covenant, 12 or 15 wide


FLY = ["....YY.YY...........", "....YOY.YY......YY..", ".....YOYYOY...YYRR..", "..YY..YOOYOY..ORRRR.", "...YOYYOOOOYY.RRWRYY", "....YOOYOOROY.RRRRYY", ".....YOOORROOYRRRO..", "......YOORRROORRRO..", ".......YOORRRRRRO...", "........YORRRRRRO...", ".........ORRRRROO...",
       ".......RRRRRRROY....", ".....RROORRROOY.....", "...YRROOYORR.YY.....", "..YROOYY.RO.........", ".YOOYY..RRO.........", "YOYY...RRO..........", "YY....YOY..........."]


def wall(p, q, cs=(RED, ORANGE, YELLOW), k=(1, .72, .42)):   # tongues that melt into one fire: all red first, then all orange, then all yellow
    for c, m in zip(cs, k): [tongue(p, x, y, h * m, w * m, t, (c, c, c)) for x, y, h, w, t in q]


def orb(s, x, y, a, up, down, k=1):       # the Emberwake Staff: black shaft, red grip, blazing orb in a gold ring, a gold wing on each side of it. x, y = hand; a = where the head points (kit angles)
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, w=0: (x + d[0] * v + n[0] * w, y + d[1] * v + n[1] * w); c = at(up + 2 * k); G = (246, 188, 62)
    p = Pen(); p.limb([at(-down), at(up)], (84, 48, 52), 1.7 * k); p.line([at(-1.6), at(1.8)], RED, 1.8 * k); p.line([at(-down), at(-down + .4)], G, 1.7 * k); s.put(p)
    p = Pen()
    for z in (-1, 1): p.poly([at(up - 1.4 * k), at(up - .6 * k, z * 3.6 * k), at(up + 2 * k, z * 5.6 * k), at(up + 6.4 * k, z * 5.4 * k), at(up + 3.6 * k, z * 4 * k), at(up + 2.4 * k, z * 2 * k)], G if z < 0 else dim(G, .12))
    p.oval(*c, 3.4 * k, G); p.oval(*c, 2.5 * k, RED); p.oval(*c, 2 * k, ORANGE); p.oval(*c, 1.3 * k, WHITE); s.put(p)


def crown(s, x, y, k=1, t=0, h=1.0):                      # her floating crown: gold ring, five flames. x, y = middle of the ring
    p = Pen()
    for i, (v, z) in enumerate(((-4.4, 3.4), (4.4, 3.4), (0, 4.6))): tongue(p, x + v * k, y + .4 * k, z * k * h, 3.5 * k, t + i * .3, (RED, ORANGE, YELLOW))
    p.line([(x - 5.4 * k, y), (x - 2 * k, y + .8 * k), (x + 2 * k, y + .8 * k), (x + 5.4 * k, y)], (246, 188, 62), 1.2 * k); s.put(p)


def sleeve(s, x, y, a, k=1):                              # crimson sleeve, gold cuff, open hand; x, y = palm, a = where the arm comes from (0 = right, down is plus)
    d = (cos(a), sin(a)); n = (-d[1], d[0]); at = lambda v, w=0: (x + (d[0] * v + n[0] * w) * k, y + (d[1] * v + n[1] * w) * k); p = Pen()
    p.poly([at(3, -2.6), at(14, -5), at(14, 5), at(3, 2.6)], ROBE); p.poly([at(3, 0), at(14, 0), at(14, 5), at(3, 2.6)], dim(ROBE)); p.poly([at(2.4, -3), at(4.6, -3.4), at(4.6, 3.4), at(2.4, 3)], (246, 188, 62)); s.put(p)
    p = Pen(); p.oval(*at(.4), 2.4 * k, SKIN); [p.line([at(-.6, w * .7), at(-3.4 + abs(w) * .3, w * 1.5)], SKIN if w < 1 else dim(SKIN, .2), 1.3 * k) for w in (-1.6, 0, 1.6)]; s.put(p)


def spark(s, q, c=YELLOW):                                # a few single embers, never a cloud
    for x, y in q: s.im.putpixel((int(x) % 32, int(y) % 32), c + (255,))
def ground(s, y, c):
    p = Pen(); p.poly([(2, y + 1), (8, y), (15, y + .8), (23, y), (30, y + 1), (30, 31), (2, 31)], c); s.put(p)


# ---------------------------------------------------------------- Extra skills, still
def phoenix_dart(f):
    s = Scene("Extra", RIM, 3, sky=WINE); small_bird(s, 7, 5, FLY); sleeve(s, 8.4, 25.4, 2.5, .9); spark(s, ((6, 15), (19, 25), (23, 21), (14, 24)), ORANGE); return s.done()


def cinder_ward(f):
    s = Scene("Extra", RIM, 5, sky=WINE); p = Pen(); p.oval(16, 16, 11.4, (110, 24, 34)); p.cut(16, 16, 10.5); s.put(p, False)
    px(s.im, ["....Y....", "YO.YOY.OY", "GGGGRGGGG", "LHHHHHHHD", "LHHSSSHHD", "LHKKSKKHD", "LHSSSSSHD", "LHSSMSSHD", "LHGSSSGHD", ".RRRRRRr.", "RRRRRRRrr", "RRRRRRRrr", "RRRRRRRrr", "RRRRRRRrr", ".GGGGGGG."], 12, 8, SEAT)
    p = Pen(); p.oval(16.5, 22.4, 3.9, RED); p.oval(16.5, 22.4, 3.3, ORANGE); p.oval(16.5, 22.4, 2.6, YELLOW); p.oval(16.5, 22.4, 1.5, WHITE); s.put(p); [px(s.im, ["S", "S"], x, 22, SEAT) for x in (12, 20)]
    for i in range(12): px(s.im, [".OO.", "OYYO", "OWWO", ".OO."], 14 + 11 * sin(tau * i / 12), 14 - 11 * cos(tau * i / 12), {"O": ORANGE, "Y": YELLOW, "W": WHITE}, i == 6)
    return s.done()


def crown_flare(f):
    s = Scene("Extra", RIM, 4, sky=WINE); C = (16, 16); p = Pen()
    for c, r, b in ((RED, 13.4, 10.6), (ORANGE, 11.8, 10.2), (YELLOW, 10.4, 9.7)): p.oval(*C, b, c); [p.poly([(C[0] + (b - 1) * sin(a - .22), C[1] - (b - 1) * cos(a - .22)), (C[0] + r * sin(a), C[1] - r * cos(a)), (C[0] + (b - 1) * sin(a + .22), C[1] - (b - 1) * cos(a + .22))], c) for i in range(12) for a in (tau * i / 12,)]
    p.oval(*C, 9, WHITE); p.oval(*C, 8.4, (58, 12, 36)); s.put(p)
    px(s.im, ["Y....Y....Y", "YO..YYY..OY", "GYO.YOY.OYG", "GGGGGRGGGGG", ".LHHHHHHHD.", ".LHKKSKKHD.", ".LHYYSYYHD.", ".HSSSSSSSD.", ".HDSSMSSDD.", ".HRGSSSGrD.", "..HRGGGrD.."], 11, 10, SEAT); return s.done()


# ---------------------------------------------------------------- the Unique and the Ultimate
def phoenix_covenant(f):
    """0-6 the phoenix swoops in from the upper right while she lifts her arm; 7-8 brow to brow: the seal catches fire; 9-12 it spreads its wings, her eyes blaze; 13-15 it lets go and circles back up."""
    t = f / F; on = span(f, 6, 7) * (1 - span(f, 13, 15.8)); s = Scene("Unique", (236, 62, 36), f, sky=mix(WINE, (200, 60, 60), .4 * on)); c = mix((150, 96, 60), YELLOW, on)
    p = Pen(); p.oval(16, 15.6, 11.6, c); p.cut(16, 15.6, 10.4); s.put(p, on > .4)
    hit = f in (7, 8); full = 9 <= f <= 12
    a = .7 + 1.5 * ease(span(f, -1, 4)) * (1 - span(f, 13, 16)); y = 28.4 - (1 if f in (9, 11) else 0); look = EMBER._replace(hair=mix(HAIR, (255, 150, 40), on))
    if full: p = Pen(); wall(p, [(5.6, 16, 13 - f % 2, 5, t * 2), (14.6, 16, 12 + f % 2, 5, t * 2 + .5)]); s.put(p)
    body, _ = figure(look, 10, y, t, arms=(-1.2 if full else -.35, (a, a + .3)), eyes=YELLOW if on > .5 else None, shut=hit); s.paste(body); crown(s, 10, y - 21, .85, t * 3, 1 + .25 * on)
    if f < 9: small_bird(s, *((17, 3), (16, 4), (16, 7), (17, 10), (17, 12), (17, 11), (16, 9), (16, 8), (16, 8))[f], SIDE[0 if hit else (f // 2) % 2])
    elif full: small_bird(s, 13, 6 - f % 2, [r + r[-2::-1] for r in FRONT[f % 2]])
    else: small_bird(s, *((15, 6), (16, 3), (16, 2))[f - 13], [r[::-1] for r in SIDE[1 - f % 2]])
    if hit: px(s.im, [".W.", "WWW", ".W."] if f == 7 else ["W"], 15 + (f - 7), 11 + (f - 7), {"W": WHITE}, False)
    return s.done()


MINI = ["..Y.Y..", "..GGG..", ".LHHHD.", ".HWSWD.", ".HSSSD.", "..RKR..", ".RRKRR.", ".S.K.S.", "..RKR..", ".GGGGG."]
def mini(s, x, y, arms_up=False):                         # her in front of the power, 7 x 10: shows how big the bird is
    r = list(MINI)
    if arms_up: r[4] = "SHSSSDS"; r[5] = "RRRKRRR"; r[6] = "..RKR.."; r[7] = "..RKR.."
    X = x - 4; s.im.putpixel((X, y - 1), K + (255,)); px(s.im, ['.Y.', 'YOY', '.G.'] + ['.B.'] * 6, X - 1, y - (13 if arms_up else 9), {'Y': YELLOW, 'O': ORANGE, 'G': (246, 188, 62), 'B': (150, 84, 60)})
    px(s.im, r, x - 3, y - 10, {"R": ROBE, "Y": YELLOW, "G": (246, 188, 62), "L": lit(HAIR), "H": HAIR, "D": dim(HAIR), "S": SKIN, "W": WHITE, "K": INK})


def rise(f):
    """0-2 she stands before low fire, the shape of the phoenix glows in the dark; 3-6 the fire grows and the wings break out; 7-12 the great phoenix fills the sky and beats its wings twice; 13-15 it folds into fire and sinks to ash."""
    t = f / F; u = ease(span(f, 2, 7)); v = ease(span(f, 12.4, 16)); k = u * (1 - v); s = Scene("Ultimate", (240, 60, 30), f, "rays" if k > .8 else "plain", sky=mix((120, 30, 70), (210, 40, 40), k))
    if f in (7, 8): p = Pen(); burst(p, 16, 15, 17 - 3 * (f - 7), ORANGE, 10, .15); s.put(p, False)
    h = 10 + 6 * sin(pi * span(f, 1, 8)) + 8 * sin(pi * span(f, 11.5, 16)); L = [(16 + w, 28, h * z, 8.4, t * 3 + w * .2) for w, z in ((-8, .75), (8, .75), (-3.4, 1), (3.6, .95))]
    if k < .5: g = Scene("Ultimate", RED); g.im = Image.new("RGBA", (32, 32)); phoenix(g, 16, 16.6, 1, 1.15, 1, 0, 0); s.paste(tint(g.im, (66, 16, 44), .62 + .4 * k))   # its shape waits in the dark
    p = Pen(); wall(p, L); s.put(p)
    if k > .12:
        up = (1.15, .75, .1, .6, 1.15, .7)[f - 7] if 7 <= f <= 12 else 1.2
        phoenix(s, 16, 28 - 11.4 * k, .4 + .6 * k, up, .35 + .65 * span(k, .4, .95), t, f in (7, 8, 11))
    if k < .9: p = Pen(); wall(p, [(16 + w, 28.6, h * .55 * z, 7, t * 3 + w) for w, z in ((-8, 1), (-3, .8), (3, .8), (8, 1))]); s.put(p)
    ground(s, 26.6, (92, 66, 84)); mini(s, 16, 29 - (1 if f in (7, 11) else 0), 4 <= f <= 12)
    return s.done()


# ---------------------------------------------------------------- the seven powers on the Covenant wheel, still
def pyre_lance(f):
    s = Scene("Extra", RIM, 3, sky=WINE); A = lambda d, o: (10 + (d + o) * .7071, 22 - (d - o) * .7071)       # along the beam, across it
    def coil(front, ph, c, w0):                           # one ribbon of fire twisting round the beam
        p = Pen(); q = [(u / 40, 3.6 * u / 40 * tau / 2 + ph) for u in range(41)]; h = lambda u: 5 * min(1, (1 - u) * 1.7) * min(1, .3 + u * 4)
        [p.line([A(21 * u, h(u) * sin(w)), A(21 * v, h(v) * sin(x))], c, w0 * (1.2 - .6 * u)) for (u, w), (v, x) in zip(q, q[1:]) if (cos(w) > 0) == front]; s.put(p, False)
    coil(False, 0, RED, 2); coil(False, pi, RED, 2); p = Pen()
    for c, w in ((ORANGE, 2.5), (YELLOW, 1.9), (WHITE, 1.3)): p.poly([A(0, -w * 1.2), A(15, -w * .9), A(23 + w, 0), A(15, w * .9), A(0, w * 1.2)], c)
    s.put(p, False); coil(True, 0, ORANGE, 1.3); coil(True, pi, ORANGE, 1.3); p = Pen(); p.poly([A(0, -.8), A(15, -.7), A(24.4, 0), A(15, .7), A(0, .8)], WHITE); s.put(p, False)
    orb(s, 4.8, 27.2, pi * .75, 5.4, 6, .95); p = Pen(); p.oval(4.8, 27.2, 1.4, SKIN); s.put(p); spark(s, ((8, 9), (25, 19), (14, 6), (20, 25)), WHITE); return s.done()


def rock(s, x, y, r, seed, tx, ty):                       # burning meteor at (x, y), its fire streams to (tx, ty)
    dx, dy = tx - x, ty - y; L = hypot(dx, dy); nx, ny = -dy / L, dx / L; p = Pen()
    for c, w, l in ((RED, 1.3, 1), (ORANGE, 1.02, .8), (YELLOW, .7, .55)): p.poly([(x + nx * r * w, y + ny * r * w), (x + dx * l * .6 + nx * r * w * .8, y + dy * l * .6 + ny * r * w * .8), (x + dx * l * .55 + nx * r * .2, y + dy * l * .55), (x + dx * l, y + dy * l), (x + dx * l * .5 - nx * r * .4, y + dy * l * .5 - ny * r * .4), (x + dx * l * .7 - nx * r * w * .8, y + dy * l * .7 - ny * r * w * .8), (x - nx * r * w, y - ny * r * w)], c); p.oval(x, y, r * w, c)
    s.put(p); p = Pen(); R = random.Random(seed); q = [(x + cos(tau * i / 9) * r * R.uniform(.86, 1.06), y + sin(tau * i / 9) * r * R.uniform(.86, 1.06)) for i in range(9)]; p.poly(q, (74, 46, 58)); p.poly([(x + (a - x) * .8 - r * .14, y + (b - y) * .8 - r * .14) for a, b in q], (116, 78, 84)); s.put(p, r > 3)
    if r > 4: p = Pen(); p.line([(x - r * .7, y - r * .1), (x - r * .1, y + r * .15), (x + r * .2, y - r * .5)], YELLOW, .95); p.line([(x - r * .1, y + r * .15), (x + r * .3, y + r * .8)], ORANGE, .95); p.oval(x - r * .42, y - r * .5, r * .16, (178, 134, 128)); s.put(p, False)


def meteor_rain(f):
    s = Scene("Extra", RIM, 3, sky=WINE); rock(s, 7, 8.6, 1.9, 4, 14, 1); rock(s, 24.4, 17, 2.2, 5, 31, 8.4); ground(s, 25, (104, 50, 52))
    p = Pen(); ring(p, 12.4, 25.8, 9, 2, YELLOW, 1.2); s.put(p, False); p = Pen(); [p.poly([(12.4 + a - 1, 26), (12.4 + a * 1.55, 26 - h), (12.4 + a + 1, 26)], ORANGE) for a, h in ((-5.6, 4), (6, 4.6))]; s.put(p)
    rock(s, 12.6, 18, 5.6, 3, 27, 3); return s.done()


def phoenix_dive(f):
    s = Scene("Extra", RIM, 3, sky=WINE); ground(s, 25, (104, 50, 52)); X, Y = 13, 22.6; d = (.42, -.907); T = lambda v, o: (X + d[0] * v - d[1] * o, Y + d[1] * v + d[0] * o)     # v = back along the fall, o = across
    p = Pen(); [p.poly([T(15, -w * .6), T(15, w * .6), T(27, w), T(27, -w)], c) for c, w in ((RED, 2.4), (ORANGE, 1.3))]; s.put(p, False)
    p = Pen()
    for z in (-1, 1):
        for c, k in ((YELLOW, 1), (ORANGE, .66)): p.poly([T(4, 0), T(6, z * (1.6 + 2.6 * k)), T(12, z * (2 + 4.2 * k)), T(11 + 8 * k, z * (2 + 4.8 * k)), T(11 + 4 * k, z * (1.6 + 2.6 * k)), T(11 + 4.6 * k, z * (1.4 + 1.6 * k)), T(10, 0)], c)
    p.poly([T(3, 2.8), T(8, 2.5), T(18, 0), T(8, -2.5), T(3, -2.8)], (104, 14, 26)); p.poly([T(3, 2.1), T(8, 1.8), T(15, .5), T(15, -.5), T(8, -1.8), T(3, -2.1)], RED); p.oval(*T(3.4, 0), 2.9, RED); p.poly([T(-1.6, .6), T(1.6, 1.9), T(1.6, -1.9)], (255, 226, 110)); s.put(p); e = T(3.8, -1.2); s.im.putpixel((int(e[0]), int(e[1])), WHITE + (255,))
    p = Pen(); [tongue(p, X + z * a, 26.4, h, 3.6, z * .2, (RED, ORANGE, YELLOW)) for z in (-1, 1) for a, h in ((8.4, 6), (5.2, 9))]; s.put(p); p = Pen(); p.oval(X, 26.4, 9.8, YELLOW, 1.9); p.oval(X, 26.4, 7.4, (255, 250, 214), .7); s.put(p); return s.done()


def flame_wall(f):
    s = Scene("Extra", RIM, 3, sky=WINE); p = Pen()
    for c, k in ((RED, 1), (ORANGE, .8), (YELLOW, .6)): p.rect(2, 27 - 12 * k, 30, 27, c); [p.poly([(x - 3, 27 - 10 * k), (x - 2.2 * k, 27 - h * .62 * k), (x + .5, 27 - h * k), (x + 2.2 * k, 27 - h * .6 * k), (x + 3, 27 - 10 * k)], c) for x, h in ((4.4, 18), (8.8, 22), (13, 19), (17.4, 23.4), (21.6, 19.6), (25.6, 22.4), (28.6, 17))]
    p.rect(2, 23, 30, 27, WHITE); s.put(p)
    p = Pen(); p.poly([(11.4, 25), (12, 16), (14, 12), (16.6, 8.6), (19, 12), (21, 16), (21.6, 25)], YELLOW); s.put(p, False)
    px(s.im, ["D...D", "DDDDD", "DWDWD", "DDDDD", ".DDD.", "DDDDD", "D.D.D", "DDDDD", ".DDD.", ".D.D.", ".D.D.", ".D.D."], 14, 13, {"D": (56, 14, 46), "W": WHITE}, False)
    p = Pen(); wall(p, [(x, 27, h, 4.4, x * .17) for x, h in ((5, 6), (9.6, 5), (13.6, 5.4), (18.6, 5), (22.6, 6), (27, 5))], (RED, ORANGE, WHITE)); s.put(p, False)
    p = Pen(); [p.box(x, y, w, 3.2, (86, 62, 78), 1.2) for x, y, w in ((3, 26.4, 5), (9, 27, 4.4), (14.4, 26.4, 5), (20.6, 27, 4), (25.6, 26.4, 5))]; s.put(p); return s.done()


def phoenix_tears(f):
    s = Scene("Extra", RIM, 3, sky=WINE); p = Pen()        # crest, curved neck, head bowed, one golden tear
    [p.poly([(12.4, 5.4), (x, y), (x + a, y + b), (9, 11)], c) for x, y, a, b, c in ((2.8, 10.6, 3, 1.4, ORANGE), (3, 6, 1.6, 2.8, YELLOW), (7, 2.8, .2, 3, ORANGE))]; s.put(p); p = Pen()
    neck = [(11, 10), (7.6, 14), (5.6, 18.6), (6, 23), (9, 30)]; p.line(neck, dim(RED), 6); p.line([(x + 1, y) for x, y in neck], RED, 5); p.oval(13.4, 10.2, 4.8, RED, 4.5); p.poly([(10, 19), (12.4, 23), (13.6, 31), (8, 31), (7, 22)], ORANGE); p.poly([(10.6, 24), (12, 27), (12.4, 31), (9.6, 31)], YELLOW)
    [p.poly([(x, y), (x + 3, y + .6), (x + 1, y + 3)], c) for x, y, c in ((4.6, 15.4, ORANGE), (6, 19, ORANGE), (4, 22, YELLOW), (8, 15, YELLOW))]; s.put(p)
    p = Pen(); p.poly([(18, 7.4), (21, 8), (22.8, 10.2), (22.6, 12.8), (20.8, 11.2), (18, 12)], (255, 200, 60)); p.poly([(18, 10.2), (20.8, 10.4), (20.8, 11.4), (18, 12.4)], (196, 118, 34)); s.put(p)
    px(s.im, [".OOO.", "OOOOO", "KOOWK", ".KKK.", "..W..", "..W..", "..WW.", "...W."], 11, 7, {"O": (255, 160, 70), "K": K, "W": WHITE}, False)
    x, y = 22, 23; s.e.ellipse((16, 16, 28, 28), fill=(60, 36, 8)); s.bake(); p = Pen()
    for c, k in ((dim(YELLOW, .3), 1), (YELLOW, .84)): p.oval(x, y + .6, 4.7 * k, c); p.poly([(x - 4.5 * k, y - .6), (x - 1 * k, y - 6 * k), (x, y - 8.2 * k), (x + 1 * k, y - 6 * k), (x + 4.5 * k, y - .6)], c)
    s.put(p); px(s.im, ["..RR..", "..RR..", "RRRRRR", "RRRRRR", "..RR..", "..RR.."], 19, 20, {"R": RED}, False); s.im.putpixel((19, 21), WHITE + (255,)); spark(s, ((25, 14), (15, 21), (16, 27)), WHITE); return s.done()


IMP = ["K....K", "GGGGGg", "GYGGYg", "GGGGGg", "GKYKYg", ".GGGg.", "GGGGGg", "GGGGGg", ".GGGg.", ".G..g."]
def inferno_chain(f):
    s = Scene("Extra", RIM, 3, sky=WINE); at = ((7, 24), (15, 13), (23, 24)); q = [(1, 30), at[0], (11, 18.4), (12, 19), at[1], (18, 19), (19, 18.4), at[2], (27, 18), (27.6, 18.6), (29.4, 7)]; col = {"G": (188, 104, 146), "g": (120, 56, 100), "K": (36, 14, 34), "Y": WHITE}
    for x, y in at: px(s.im, IMP, x - 3, y - 8, col)
    p = Pen(); [p.line(q, c, w) for c, w in ((RED, 4.6), (ORANGE, 3.2), (YELLOW, 1.7))]; s.put(p)
    for x, y in at: px(s.im, IMP[:5], x - 3, y - 8, col); p = Pen(); burst(p, x, y + .6, 4.4, YELLOW, 4, .785); s.put(p, False)
    return s.done()


SEAT = {"Y": YELLOW, "O": ORANGE, "G": (246, 188, 62), "R": ROBE, "r": dim(ROBE), "l": lit(ROBE, .3), "L": lit(HAIR, .4), "H": HAIR, "D": dim(HAIR), "S": SKIN, "W": WHITE, "E": (255, 206, 40), "K": (70, 20, 24), "M": (170, 80, 66), "I": INK}
def caldera_throne(f):
    s = Scene("Extra", RIM, 3, sky=WINE); B = (104, 86, 102); E = (186, 174, 190); p = Pen()
    p.poly([(5, 19.6), (27, 19.6), (33, 31), (-1, 31)], B); p.poly([(21, 19.6), (27, 19.6), (33, 31), (24, 31)], dim(B)); p.line([(5, 20.4), (1, 28)], E, 1); s.put(p)          # the volcano
    p = Pen(); p.poly([(7, 20), (6.6, 8), (8.6, 3), (10.4, 8), (21.6, 8), (23.4, 3), (25.4, 8), (25, 20)], (92, 74, 96)); p.line([(7.5, 19), (7.2, 8), (8.6, 4.2)], E, 1); p.line([(22, 8), (23.4, 4.2)], E, 1); p.line([(10.6, 8.4), (21.6, 8.4)], E, .9); s.put(p)
    p = Pen(); p.oval(16, 21, 11, E, 2.7); p.oval(16, 21.1, 10.2, RED, 2.2); p.oval(16, 21.2, 9.4, ORANGE, 1.8); p.oval(16, 21.3, 8.2, YELLOW, 1.2); s.put(p)
    px(s.im, ["..Y...Y...Y..", "..YO.YOY.OY..", "..GGGGRGGGG..", "..LHHHHHHHD..", "..LHHSSSHHD..", "..LHKKSKKHD..", "..LHSESESHD..", "..LHSSMSSHD..", "...RGSSSGr...", ".RRRRGGGRrrr.", "SRKRRRGRRrKrS", "SSKllRKllRKSS", "..KlRRKlRrK..", "...RRRKRRr...", "...GGGKGGG..."], 10, 5, SEAT)
    p = Pen(); [p.line(q, c, 1) for q, c in (([(6.5, 23.6), (5.6, 25), (4.6, 28)], ORANGE), ([(10.6, 24), (10.4, 27)], YELLOW), ([(15.5, 24.4), (15.5, 26)], ORANGE), ([(20.5, 24), (21.4, 28)], ORANGE), ([(25.5, 23.6), (26.4, 26)], RED))]; s.put(p, False); return s.done()


WHEEL = "Power on the Phoenix Covenant wheel"
ICONS = [("ember_phoenix_dart", "Phoenix Dart", "Extra", "A small firebird leaves her hand, homes onto two foes and sets them alight.", phoenix_dart),
         ("ember_cinder_ward", "Cinder Ward", "Extra", "A ring of embers circles her: absorption hearts and fire resistance, foes who come close are singed and shoved off.", cinder_ward),
         ("ember_crown_flare", "Crown Flare", "Extra", "Her flame crown bursts outward: everything around her is lit and driven back.", crown_flare),
         ("ember_phoenix_covenant", "Phoenix Covenant", "Unique", "A pact with the phoenix: one toggle wakes eight passives, and seven powers wait on the wheel.", phoenix_covenant),
         ("ember_rise_of_the_great_phoenix", "Rise of the Great Phoenix", "Ultimate", "The phoenix grows to the size of a house: two passives and three great powers.", rise),
         ("ember_pyre_lance", "Pyre Lance", WHEEL, "A white-hot beam along a long line that ignites what it touches.", pyre_lance),
         ("ember_meteor_rain", "Meteor Rain", WHEEL, "Meteors fall over the spot she aims at.", meteor_rain),
         ("ember_phoenix_dive", "Phoenix Dive", WHEEL, "The phoenix streaks down on the target and bursts.", phoenix_dive),
         ("ember_flame_wall", "Flame Wall", WHEEL, "A wall of fire rises and burns whoever stands in it.", flame_wall),
         ("ember_phoenix_tears", "Phoenix Tears", WHEEL, "Golden tears fall on her allies and close their wounds.", phoenix_tears),
         ("ember_inferno_chain", "Inferno Chain", WHEEL, "A curling arc of fire jumps from foe to foe.", inferno_chain),
         ("ember_caldera_throne", "Caldera Throne", WHEEL, "The domain: a lava-lit crater round her. Allies are fire-proof, foes inside burn.", caldera_throne)]
if __name__ == "__main__":
    done = []
    for sid, name, kind, line, fn in ICONS: fr = save(HERE, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(HERE, "sheet"), "Ember Archmage icons (scripted pixel art, preview only)", steps=(2, 5, 8, 12))

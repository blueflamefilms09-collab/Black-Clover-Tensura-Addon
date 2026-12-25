"""Dawnbreaker Knight: all twelve icons in his proposed new look (scripted pixel art, preview only). usage: python make_icons.py [id ...]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
SUN, AMBER, EMBER, CREAM, WHITE, SHADE = (255, 204, 72), (240, 160, 44), (230, 98, 40), (255, 236, 176), (252, 246, 236), (202, 178, 172)
SKIN, HAIR, WRAP, SKY = (150, 94, 68), (44, 30, 36), (75, 47, 44), (170, 84, 40)
COL = {"w": WHITE, "W": W, "d": SHADE, "k": (70, 50, 58), "g": SUN, "G": (255, 240, 170), "a": AMBER, "H": HAIR, "h": (92, 66, 62), "S": (178, 116, 84), "s": SKIN, "D": (112, 66, 52), "E": (255, 184, 40), "e": (255, 250, 236), "m": (96, 44, 44)}
MINI = [".wWkWkWkw.", "wWWkWkWkwd", "ggGGggggaa", "HHhHHhHHHH", "HhSHHSSHHH", "HeESSSeEsH", "HSSSSSSssH", ".hSSmmssH.", "..SSSSs..."]     # slatted helm, gold band, curls, gold eyes
SHUT = [".wWkWkWkw.", "wWWkWkWkwd", "ggGGggggaa", "wWWwwwwwdd", "wWwwwwwwdd", "wkkkkkkkkd", "wWwwwwwwdd", ".wWwgawdd.", "..wwgadd.."]     # the same helm with the visor down
TINY = ["k...k", "rrrLG", "YrYLG", "rrrLG", ".drL."]     # a held foe at the horizon: gold rim on the side of the sun
RED = {"r": (190, 86, 78), "L": (232, 134, 108), "d": (118, 48, 58), "k": (44, 18, 34), "K": K, "Y": (255, 214, 90), "G": SUN, "A": (246, 168, 132)}     # the foe of Judgement and Verdict
FLUNG = ["r..k...k..L", "rr.rrrrL.LL", ".rrYrrYLLL.", "..rrkkrLL..", "...drrrL...", "....rrL....", "....rrL....", "...rr.LL...", "..rr...LL..", "..d.....L.."]     # thrown up: horned head, two arms, two legs
BLIND = ["L...L...", "rrrrrL..", "rrrrrL..", "AAAAAAA.", "dkdkdLA.", "rrrrrLA.", ".dddd.A.", "..dddAA.", ".ddddr..", ".ddddr..", ".dd.dr.."]     # leans away, forearm over the eyes
SHOVED = ["d..d..", "rrrrL.", "YrYrrL", "YrYrrL", "rrrrrL", ".kkrL.", "..drrr", "rrrrrL", "..drrL", "...drr"]
RUNNER = ["..wWkWkw..", ".wWWkWkwd.", ".gGGggggaa", ".wWwwwwwdd", ".wkkkkkkkk", ".wWwwwwwdd", "..wWgwgwd.", "...wwwwd.."]     # the shut helm from the side, one size smaller
SMALL = [".wkwkwk.", "wWkWkWkd", "gGGgggaa", "HhHHhHHH", "HSHSSHSH", "HESSSSEH", "HSSSSSsH", ".hSmmsh.", "..SSs..."]     # the same head two pixels narrower, for the Unique, so the wings have room
KNEEL = ["......wWkWkw.....",
         ".....wWWkWkwd....",
         ".....wWWWkWkwd...",
         ".....gGGgggggaa..",
         ".....HHHHhSSSss..",
         ".....HHHhSSkkks..",
         "......HHHSSSss...",
         "....ggggaSmms....",
         "..OogWWgaKsKaa...",
         "..OogwWwwwwwaa...",
         ".OoooKwwwwwwaa...",
         ".OooowWwddKKKK...",
         ".OoooggggaWWwwg..",
         "OoooowwwdWWwwwgg.",
         "OooooWwwdKKKwwd..",
         "OoooowWwwd..Wwd..",
         "ooooKKwWwwd.Wwd..",
         "ooowwwwwwdd.gggg."]     # side view: one knee down, one forward, head low, both hands out to the hilt
ALLY = [".W.....", ".W.....", ".W.....", ".W.....", "ggg....", ".S.hhh.", ".thhhhh", ".thSSSh", ".tSkSkS", ".ttSSSs", "..ttSt.", "..ttttt", "..tTtTt", "..ttttt", "..kk.kk"]     # one arm up, short sword in the hand


def feather(p, x, y, a, ln, w=3.2, c=WHITE, band=True, tip=True):              # one feather plate: white vane, gold band, sunrise tip; a = direction (0 = down, pi/2 = right, pi = up)
    d = (sin(a), cos(a)); m = (d[1], -d[0]); at = lambda v, h: (x + d[0] * v + m[0] * h, y + d[1] * v + m[1] * h); q = w / 2
    p.poly([at(0, -q * .5), at(ln * .4, -q), at(ln * .82, -q), at(ln, 0), at(ln * .82, q), at(ln * .4, q), at(0, q * .5)], c)
    if tip: p.poly([at(ln * .74, -q), at(ln * .84, -q), at(ln, 0), at(ln * .84, q), at(ln * .74, q)], EMBER)
    if band: p.poly([at(ln * .62, -q), at(ln * .74, -q), at(ln * .74, q), at(ln * .62, q)], SUN)


def wings(s, x, y, k=1, ln=12, flap=0, turn_=0, sides=(-1, 1), n=4):     # k = 0 folded down his back, 1 = spread
    for sd in sides:
        p = Pen()
        for i in range(n): feather(p, x + sd * 1.6, y + (1 - i) * .7, sd * (.25 + (.55 + .5 * i) * k + flap * i / 3) + turn_, ln * (.72 + .1 * i) * (.62 + .38 * k), 3.3, (SHADE, (228, 212, 204), WHITE, W)[min(3, i + 4 - n)])
        s.put(p)


def halo(s, x, y, r=6.6, ray=3, a=0, c=SUN, w=1.4):       # his halo: a gold ring with eight rays, long and short
    p = Pen()
    for i in range(8): q = a + tau * i / 8; R = r + ray * (1 if i % 2 == 0 else .5); p.poly([(x + sin(q - .17) * r, y - cos(q - .17) * r), (x + sin(q) * R, y - cos(q) * R), (x + sin(q + .17) * r, y - cos(q + .17) * r)], CREAM)
    p.oval(x, y, r, dim(c, .25)); p.oval(x - .2, y - .3, r - .3, c); p.cut(x, y, r - w); s.put(p)


def sun(s, x, y, r, rays=16, ln=3, a=0, cols=(EMBER, SUN, W), outline=True):     # a solid sun
    p = Pen()
    for i in range(rays): q = a + tau * i / rays; R = r + ln * (1 if i % 2 == 0 else .55); u = pi / rays * .8; p.poly([(x + sin(q - u) * r * .9, y - cos(q - u) * r * .9), (x + sin(q) * R, y - cos(q) * R), (x + sin(q + u) * r * .9, y - cos(q + u) * r * .9)], cols[i % 2])
    for q, c in zip((1, .84, .56), cols): p.oval(x, y, r * q, c)
    s.put(p, outline)


def sword(s, x, y, a, k=1, glow=False, ln=15):            # the Dawnlight greatsword, gripped at (x, y), pointing along a
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, w=0: (x + (d[0] * v + n[0] * w) * k, y + (d[1] * v + n[1] * w) * k); p = Pen(); e = ln - 3
    p.line([at(-2.6), at(2)], WRAP, 1.5 * k); p.oval(*at(-3), 1.1 * k, SUN)
    p.poly([at(3, -1.8), at(e, -1.9), at(ln, 0), at(e, 1.9), at(3, 1.8)], W if glow else WHITE); p.poly([at(3, .7), at(ln - .6, .2), at(e, 1.9), at(3, 1.8)], SUN if glow else (226, 172, 72)); p.line([at(4, 0), at(e, 0)], CREAM if glow else SUN, .7 * k)
    p.poly([at(1.8, -3.6), at(3.4, -4.2), at(3.2, 0), at(3.4, 4.2), at(1.8, 3.6), at(1.2, 0)], SUN); p.oval(*at(2.4), 1.5 * k, AMBER); p.oval(*at(2.4), .9 * k, W); s.put(p)


def knight(s, x, y, arms=(-.4, .4), legs=(-.15, .15), hold=None, tilt=0, shut=False, eyes=None, cape=1, t=0, k=.85, glow=False, front=False, rows=None):
    """small knight, feet at (x, y), 18 high; arms: 0 = down, + = to the right; hold: sword angle in the right hand; front: sword drawn over him"""
    hx = x + tilt; Y = y; ax = lambda i: x + tilt * .7 + (-3 if i == 0 else 3); hand = lambda i: (ax(i) + sin(arms[i]) * 4.4, Y - 7.4 + cos(arms[i]) * 4.4)
    if cape:
        p = Pen(); w = .7 * sin(tau * t); p.poly([(x - 2.6 + tilt * .7, Y - 9), (x + 2.6 + tilt * .7, Y - 9), (x + 3.4 - cape, y), (x - 4 - cape * 3 + w, y + .2), (x - 4.4 - cape * 1.6, y - 4)], EMBER); p.poly([(x - 2.6 + tilt * .7, Y - 9), (x - 4.4 - cape * 1.6, y - 4), (x - 4 - cape * 3 + w, y + .2), (x - 2.4 - cape * 2 + w, y)], (255, 146, 66)); s.put(p)
    p = Pen()
    for i in (1, 0): X = x - 1.5 + 3 * i; e = (X + sin(legs[i]) * 3.2, y - 3.2 + cos(legs[i]) * 2.8); p.line([(X, y - 3.4), e], (WHITE, SHADE)[i], 2.5); p.rect(e[0] - 1.3, e[1] - .4, e[0] + 1.6, e[1] + 1, (SUN, AMBER)[i])
    q = tilt * .7; p.poly([(x - 3 + q, Y - 9), (x + 3.2 + q, Y - 9), (x + 2.8, Y - 3.6), (x - 2.8, Y - 3.6)], WHITE); p.poly([(x + 1.6 + q, Y - 9), (x + 3.2 + q, Y - 9), (x + 2.8, Y - 3.6), (x + 1.4, Y - 3.6)], SHADE); p.rect(x - 2.9, Y - 5, x + 2.9, Y - 3.9, SUN); p.poly([(x - 1, Y - 4), (x + 1.2, Y - 4), (x + 1, Y - 1.6), (x - .8, Y - 1.6)], EMBER); s.put(p)
    def arm(i): p = Pen(); a = (ax(i), Y - 7.6); h = hand(i); p.limb([a, h], (WHITE, SHADE)[i], 2.2); p.oval(a[0], a[1] - .2, 1.8, SUN); p.oval(a[0] - .1, a[1] - .6, 1.45, W); p.oval(*h, 1.2, AMBER); s.put(p)
    if hold is not None and not front: sword(s, *hand(1), hold, k, glow)
    if hold is None or not front: arm(1)
    c = dict(COL); c.update({"E": eyes, "e": W} if eyes else {}); px(s.im, rows or (SHUT if shut else MINI), hx - len((rows or MINI)[0]) / 2, Y - 18, c); X, V = round(x + q), round(Y - 7.4); d = ImageDraw.Draw(s.im)
    d.line((X - 1, V, X + 1, V), fill=SUN); d.line((X, V - 1, X, V + 1), fill=SUN); d.point((X, V), fill=W); arm(0)
    if hold is not None and front: sword(s, *hand(1), hold, k, glow); arm(1)
    return hand


class Dawn(Scene):                                        # the kit's thin rim in full gold, with the orange inner line of the shipped icons
    def done(s):
        b = super().done()
        if s.kind == "Extra":
            d = ImageDraw.Draw(b); d.rectangle((2, 2, 29, 29), outline=(214, 104, 36))
            for q, c in (((1, 2, 1, 29), SUN), ((2, 1, 29, 1), lit(SUN, .4)), ((2, 30, 29, 30), dim(SUN, .3)), ((30, 2, 30, 29), dim(SUN, .3))): d.line(q, fill=c)
        return b


def S(kind="Extra", f=0, back="plain", floor=None):       # one warm brown dawn sky for the whole family
    s = Dawn(kind, SUN, f, back, floor=None, sky=SKY); q = s.im.load()
    for y in range(32):
        for x in range(32):
            r = hypot(x - 15.5, y - 16) // 2 * 2 / 19; r -= .22 * (back == "rays" and sin(8 * np.arctan2(y - 16, x - 15.5) + tau * s.t) > .2); q[x, y] = mix((134, 62, 34), (44, 20, 24), r) + (255,)
    for i, (x, y) in enumerate(((6, 7), (25, 9), (12, 5), (26, 20), (5, 19))): q[x, y - (0, 1, 1, 0)[f // 4 % 4]] = (214, 140, 62, 255) if i % 2 else (176, 104, 50, 255)     # a few sparks, as before
    if floor: d = ImageDraw.Draw(s.im); d.rectangle((3, 27, 28, 28), fill=dim(floor, .3)); d.line((3, 26, 28, 26), fill=floor)
    return s


def flip(rows): return [r.ljust(max(map(len, rows)), ".")[::-1] for r in rows]
def flash(im): q = tint(im, W); m = Image.fromarray((np.asarray(im)[..., :3].max(-1) > 45).astype("uint8") * 255); return Image.composite(q, im, m)     # solid white hit, the dark outline stays


def rings(s, x, y, r, ry, c=SUN, w=1.3): p = Pen(); ring(p, x, y, r, ry, c, w); s.put(p)


def cleave(f):                                            # the swing is just done: the crescent has left the blade
    s = S(floor=(170, 100, 54)); p = Pen(); slash(p, 9, 18.6, 18.6, .95, 3.75, 9.4, EMBER, False); s.put(p)
    p = Pen(); slash(p, 9, 18.6, 18.1, 1.0, 3.7, 7.6, SUN, False); slash(p, 9, 18.6, 17.9, 1.02, 3.66, 5.4, W, False); s.im.alpha_composite(shrink(p.im, False))
    p = Pen(); chunks(p, 9, 5, 24, 26, .3, (196, 112, 54), 1.5, spread=5); s.put(p)
    knight(s, 9, 27.4, arms=(-.9, 1.25), legs=(-.5, .5), hold=1.3, tilt=1, cape=1, k=.82, front=True); return s.done()


def aegis(f):                                             # four feather plates point out from him on one gold orbit, dark sky between them and his body
    s = S(); cx = 15.5; p = Pen(); p.oval(cx, 13, 7.4, (176, 92, 38)); p.oval(cx, 13, 6.4, AMBER); s.im.alpha_composite(shrink(p.im, False))
    p = Pen(); ring(p, cx, 17, 11.8, 5.4, SUN, 1.3, "back"); s.put(p); knight(s, cx, 27.4, arms=(-.12, .12), cape=0);
    for sd in (-1, 1):
        for y, a, ln in ((12.2, pi - .3, 9), (18, .2, 10)): p = Pen(); feather(p, cx + sd * 8.4, y, sd * a, ln, 3.7, W); s.put(p)
    p = Pen(); ring(p, cx, 17, 11.8, 5.4, SUN, 1.3, "front"); s.put(p)
    return s.done()


def charge(f):                                            # visor down, leaning into the shoulder; one big wing sweeps back; the foe is shoved out of the picture
    s = S(); p = Pen(); p.oval(17, 14, 10.4, (176, 92, 38)); p.oval(17, 14, 9, AMBER); s.im.alpha_composite(shrink(p.im, False))
    p = Pen(); p.line([(10.6, 22.4), (8.4, 25), (5, 26.6)], SHADE, 2.6); p.rect(3.4, 25.4, 6, 28, AMBER); p.line([(12, 22.6), (16, 23.6), (15.4, 26.4)], WHITE, 2.8); p.rect(14, 26, 18, 28, SUN); s.put(p)
    p = Pen(); p.poly([(12.4, 15.4), (19.4, 17), (15.6, 24), (9.4, 23)], WHITE); p.poly([(17, 16.4), (19.4, 17), (15.6, 24), (13, 23.6)], SHADE); p.line([(9.8, 22.2), (15.4, 23.2)], SUN, 1.4); s.put(p)
    for a, ln, c in ((-1.3, 9.4, SHADE), (-1.75, 10.4, WHITE), (-2.2, 12, WHITE), (-2.65, 12.6, W)): p = Pen(); feather(p, 12.6, 16.6, a, ln, 3.8, c, False); s.put(p)
    for y, x0, x1 in ((21.5, 3, 8), (24, 3, 6), (5.5, 21, 27)): p = Pen(); p.line([(x0, y), (x1, y)], CREAM, 1); s.im.alpha_composite(shrink(p.im, False))
    px(s.im, SHOVED, 23, 9, RED); px(s.im, RUNNER, 11, 7, {**COL, "k": (34, 20, 30)})
    p = Pen(); p.oval(18.8, 18.8, 3.9, SUN); p.oval(18.8, 18.6, 2.9, SHADE); p.oval(18.4, 18.1, 2.3, W); s.put(p); p = Pen(); burst(p, 24.6, 20, 4.2, SUN, 8, .3); s.put(p)
    return s.done()


def oath(f):                                              # he kneels, both hands on the planted sword, before half a sun; it climbs; he stands and lifts the sword beside it; the wings open; he kneels again
    up = ease(span(f, 1, 7)) if f < 12 else 1 - ease(span(f, 11, 15)); stand = 5 <= f < 13; blaze = 7 <= f < 12; s = S("Unique", f); s.im = Image.blend(s.im, Image.new("RGBA", (32, 32), (24, 12, 26, 255)), .45); X, V = 13, 30.6 if blaze else 29.4
    c = mix((214, 74, 36), (226, 108, 34), up); x, y = 17 - 4 * up, 23 - 10.2 * up; r = 10.4 - 4.6 * up + (.6 if f == 7 else 0); p = Pen()
    for i in range(5 if up > .6 else 0): q = pi / 4 * (i - 2); p.line([(x + sin(q) * (r + 1.9), y - cos(q) * (r + 1.9)), (x + sin(q) * (r + 3.4), y - cos(q) * (r + 3.4))], c, 2.2)
    p.oval(x, y, r, c); s.im.alpha_composite(shrink(p.im, False))
    p = Pen(); p.poly([(3, 23), (29, 23), (29, 30), (3, 30)], mix((74, 34, 38), (120, 62, 40), up)); s.put(p)
    if stand:
        k = {5: .2, 6: .6, 12: .4}.get(f, 1); fl = (.12, 0, -.12, 0)[(f - 7) % 4] if blaze else 0
        for sd in (-1, 1):
            for a, ln, w, tip in ((1.7, 7, SHADE, False), (2.3, 10, WHITE, False), (2.8, 14.4, W, True)): p = Pen(); feather(p, X + sd * 3, V - 8, sd * (.4 + (a - .4 + fl) * k), ln * (.6 + .4 * k) * (1 if sd < 0 else .8), 4.4, w, False, tip); s.put(p)
        a, h, hx, hy = {5: (.9, .5, 19, 19), 6: (1.7, 2.2, 20.4, 20), 12: (1.7, 2.3, 20.4, 20)}.get(f, (2, pi, 24.5, 20.6)); knight(s, X, V, arms=(-.4, a), cape=.3, t=s.t, rows=SMALL)
        p = Pen(); p.limb([(X + 3.4, V - 7.4), (hx, hy)], WHITE, 2.2); s.put(p); big(s, hx, hy, h, 15); p = Pen(); p.oval(hx, hy, 1.3, AMBER); s.put(p)
        if f in (7, 8): p = Pen(); burst(p, 24.5, 7, 4.2 if f == 7 else 3, SUN, a=.4 * (f - 7)); s.put(p)
    else:
        big(s, 18.5, 17.4, 0, 11.4); px(s.im, KNEEL, 2, 10 - (f == 4), {**COL, "o": EMBER, "O": (255, 146, 66), "K": K}); d = ImageDraw.Draw(s.im); d.rectangle((17, 17, 19, 19), fill=AMBER); d.line((17, 18, 19, 18), fill=SUN)
    return s.done()


def big(s, x, y, a, ln):                                  # the same greatsword with a 4 px blade, for the Unique
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, w=0: (x + d[0] * v + n[0] * w, y + d[1] * v + n[1] * w); p = Pen(); e = ln - 2.4
    p.line([at(-3), at(2)], WRAP, 1.6); p.oval(*at(-3.4), 1.2, SUN); p.poly([at(2, -2), at(e, -2), at(ln, 0), at(e, 2), at(2, 2)], W); p.poly([at(2, 1), at(e, 1), at(ln - .8, .6), at(e, 2), at(2, 2)], SHADE); p.poly([at(1.3, -3.6), at(2.7, -3.6), at(2.7, 3.6), at(1.3, 3.6)], SUN); s.put(p)


def judgement(f):                                         # he points the sword at the sun; the sun drops a sword of light as tall as the sky on the foe; ring, flash; it fades
    s = S("Ultimate", f, "rays" if 5 <= f < 12 else "plain", floor=(170, 100, 54)); X, fx = 8.4, 22; hit = 7 <= f < 13; grow = ease(span(f, 0, 5)) if f < 12 else 1 - ease(span(f, 12, 16))
    if f < 7: s.paste(foe(fx + 1.6, 28, arms=(.6, .8) if f < 3 else (2.4, 2.8)) if f < 6 else flash(foe(fx + 1.6, 28, arms=(2.4, 2.8))))
    elif f < 10: s.paste(flash(foe(fx, 28)) if f == 7 else foe(fx + (f - 7) * 1.5, 28, rot=-12 * (f - 7), c=(120, 50, 48)))
    elif f >= 13: s.paste(foe(fx + 1.6 + 8 * (1 - span(f, 12, 16)), 28, arms=(.6, .8)))
    sun(s, fx, 6, 3 + 2.4 * grow, 16, 1.4 + 2 * grow, a=tau / 8 * f / F, outline=False)
    if 7 < f < 12: v = span(f, 7, 12); p = Pen(); [p.box(fx + sd * (5.6 + 2 * v) - 1.2, 22 - 6 * sin(pi * (.2 + .75 * v)) - 2 * (sd > 0), 1.8, 1.8, (196, 112, 54), .9) for sd in (-1, 1)]; s.put(p)
    if 5 <= f < 13:
        w = {10: .8, 11: .55, 12: .28}.get(f, 1); y1 = {5: 15, 6: 22}.get(f, 31.4); p = Pen()
        p.poly([(fx - 3.6 * w, 7), (fx + 3.6 * w, 7), (fx + 3.6 * w, y1 - 4.6), (fx, y1), (fx - 3.6 * w, y1 - 4.6)], W); p.poly([(fx + 1.2 * w, 7), (fx + 3.6 * w, 7), (fx + 3.6 * w, y1 - 4.6), (fx, y1)], SUN); p.line([(fx, 9), (fx, y1 - 3)], AMBER, 1.1 * w)
        if hit: rings(s, fx, 25, 6 + (f == 7), 2.3, dim(SUN, .1), 1.6); p.d.rectangle((0, 25 * Z, 32 * Z, 32 * Z), fill=(0, 0, 0, 0))     # stands in the ground: cut off at the ring
        s.put(p)
        p = Pen(); q = 6 * w; p.poly([(fx - q, 7), (fx - q * .9, 10.4), (fx, 9.6), (fx + q * .9, 10.4), (fx + q, 7), (fx, 7.8)], SUN); p.oval(fx, 8, 2.5 * w, AMBER); p.oval(fx, 8, 1.5 * w, W); p.line([(fx, 3), (fx, 5.6)], EMBER, 1.6 * w); s.put(p)
    if hit:
        p = Pen(); ring(p, fx, 25, 6 + (f == 7), 2.3, SUN, 1.6, "front"); s.put(p)
        if f == 7: p = Pen(); burst(p, fx, 24, 7.4, SUN, 8); s.put(p)
    s.bake(); a, arm = {0: (2.95, 1.7), 1: (3.05, 2), 13: (1.3, .9), 14: (2, 1.2), 15: (2.6, 1.4)}.get(f, (pi, 2.3) if f < 7 else (None, .2))
    knight(s, X, 28, arms=(-.5, arm), legs=(-.35, .35) if 7 <= f < 14 else (-.12, .12), hold=a, cape=.5 if f < 6 else 1, t=s.t * 2, k=.74, glow=2 <= f < 9, eyes=SUN if 4 <= f < 12 else None, front=True)
    if hit: sword(s, X + 5.4, 20.2, 0, .74, f < 9, 10.4); p = Pen(); p.limb([(X + 3.4, 20.4), (X + 5.2, 20.6)], SHADE, 2); p.oval(X + 5.4, 20.4, 1.2, AMBER); s.put(p)     # his own sword stands point down beside him, clear of the ring
    return s.done()


def lances(f):                                            # three lances of light leave his halo in a fan
    s = S(); sun(s, 15.5, 18.6, 9.4, 16, 2, cols=(dim(AMBER, .35), AMBER, SUN), outline=False); halo(s, 15.5, 18.6, 9, 2.4)
    for a in (-.82, .82, 0):
        d = (sin(a), -cos(a)); n = (-d[1], d[0]); at = lambda v, w=0: (15.5 + d[0] * v + n[0] * w, 19 + d[1] * v + n[1] * w); L = 15.4 if a == 0 else 17; p = Pen(); p.line([at(4), at(L - 6)], EMBER, 1.6); p.line([at(4), at(L - 6)], SUN, .9)
        p.poly([at(L - 8), at(L - 5.4, -2.6), at(L), at(L - 5.4, 2.6)], W); p.poly([at(L - 8), at(L), at(L - 5.4, 2.6)], CREAM); p.line([at(L - 7.6, -1.9), at(L - 7.6, 1.9)], SUN, 1.1); s.put(p)
    knight(s, 15.5, 31.4, arms=(-1.9, 1.9), cape=.5); return s.done()


def smite(f):                                             # a pillar of sunlight comes down and the foe is thrown up inside it
    s = S(floor=(170, 100, 54)); rings(s, 15.5, 26, 11.4, 2.2, SUN, 1.5); p = Pen(); p.rect(8, 3, 24, 26, SUN); p.rect(9, 3, 23, 26, W); p.rect(21, 3, 23, 26, CREAM); p.oval(16, 26, 8, SUN, 1.6); p.oval(16, 25.8, 7, W, 1); s.put(p)
    p = Pen(); ring(p, 15.5, 26, 11.4, 2.2, SUN, 1.5, "front"); s.put(p); px(s.im, FLUNG, 11, 8, RED); p = Pen(); [p.box(x, y, 2, 2, (196, 112, 54), 1) for x, y in ((4.6, 19), (25, 15.6))]; s.put(p); return s.done()


def flare(f):                                             # the halo flashes white all round him; two foes at his feet are blinded
    s = S(); sun(s, 15.5, 14.6, 10.4, 16, 5.4, cols=(SUN, W, W), outline=True); p = Pen(); p.oval(15.5, 14.6, 10.4, SUN); p.oval(15.5, 14.6, 9.2, W); s.im.alpha_composite(shrink(p.im, False))
    knight(s, 15.5, 27.4, arms=(-1.75, 1.75), cape=.2, eyes=SUN)
    px(s.im, BLIND, 3, 17, RED); px(s.im, flip(BLIND), 21, 17, RED)
    return s.done()


def rally(f):                                             # he plants the gold banner; two allies lift their swords under it
    s = S(floor=(150, 92, 50)); p = Pen(); p.limb([(13.8, 5), (13.8, 27)], (150, 98, 56), 1.5); p.ball(13.8, 4.6, 1.5, SUN); s.put(p)
    p = Pen(); p.poly([(15.2, 5), (18, 4.2), (21.6, 5.4), (25.4, 4.4), (25.4, 11.6), (23.6, 10.6), (21.4, 12), (18, 10.8), (15.2, 12)], SUN); p.poly([(15.2, 10), (18, 9), (21.6, 10.2), (25.4, 9.2), (25.4, 11.6), (23.6, 10.6), (21.4, 12), (18, 10.8), (15.2, 12)], EMBER); s.put(p)
    d = ImageDraw.Draw(s.im); d.rectangle((19, 6, 21, 8), fill=W); d.point([(20, 5), (20, 9), (18, 7), (22, 7)], fill=W); d.point((20, 7), fill=AMBER)
    for rows, x, c in ((ALLY, 15, (96, 140, 190)), (flip(ALLY), 22, (120, 160, 96))): px(s.im, rows, x, 13, {**COL, "t": c, "T": lit(c, .5), "K": K, "h": (112, 70, 48) if x > 20 else (72, 48, 52), "S": (232, 182, 146), "s": (196, 140, 112), "k": (40, 26, 40)})
    knight(s, 8, 27.4, arms=(-.7, 1.5), cape=.4); return s.done()


def verdict(f):                                           # one heavy ray hits the foe; the target stays on him and he glows
    s = S(); cx, cy = 15.5, 17; p = Pen()
    for r, c in ((11.8, EMBER), (10.2, (112, 56, 34)), (8.6, SUN), (7.4, (176, 92, 38))): p.oval(cx, cy, r, c)
    s.put(p); q = foe(cx + .5, 30.6, arms=(-.5, .5)); e = tint(q, (255, 236, 150))
    for a in (-1.57, 1.57, 0): p = Pen(); p.line([(cx + sin(a) * 8.4, cy + cos(a) * 8.4), (cx + sin(a) * 12, cy + cos(a) * 12)], (255, 146, 66), 1.6); s.put(p)
    for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)): s.paste(e, a, b)
    s.paste(q); p = Pen(); p.poly([(12.4, 3), (18.6, 3), (17.4, 8), (15.5, 14), (13.6, 8)], SUN); p.poly([(13.8, 3), (17.2, 3), (16.4, 8), (15.5, 12.4), (14.6, 8)], W); p.poly([(11.6, 9.4), (14.4, 10.4), (15.5, 12.8), (16.6, 10.4), (19.4, 9.4), (17.4, 12.8), (15.5, 14.6), (13.6, 12.8)], SUN); s.put(p); return s.done()


def dive(f):                                              # he falls on the point of his sword: wings and trail stream up behind him, one leg tucked; the ground cracks
    s = S(floor=(170, 100, 54)); p = Pen(); ring(p, 11, 26, 7.6, 1.8, SUN, 1.2); s.im.alpha_composite(shrink(p.im, False))
    for x0, y0, x1, y1, w, c in ((17, 14, 23, 2, 8, EMBER), (9.6, 13, 13.4, 3, 2, AMBER), (12.4, 11, 15.6, 2, 2.2, SUN), (15, 12, 18.6, 2, 2, AMBER), (18, 12, 23, 2, 2.6, SUN), (22, 14, 27.4, 3, 1.6, AMBER)): p = Pen(); p.poly([(x0 - w / 2, y0), (x1 - .6, y1), (x1 + .6, y1), (x0 + w / 2, y0)], c); s.im.alpha_composite(shrink(p.im, False))
    for sd in (-1, 1):
        for a, ln, c in ((1.3, 9, SHADE), (1.72, 11.4, WHITE), (2.14, 12.4, W)): p = Pen(); feather(p, 16.5 + sd * 2.6, 18, sd * a + .1, ln, 4, c, False); s.put(p)
    p = Pen(); p.line([(18, 20.6), (22.6, 22), (25, 19.4)], SHADE, 2.6); p.line([(24.4, 20), (25.8, 18.2)], SUN, 3); s.put(p)
    p = Pen(); p.poly([(13, 16.6), (20.4, 17), (19.4, 22), (15.4, 21.4)], WHITE); p.poly([(18.4, 17), (20.4, 17), (19.4, 22), (17.4, 21.8)], SHADE); p.line([(15.4, 21), (19.4, 21.6)], SUN, 1.3); s.put(p)
    sword(s, 13.4, 18.4, -.3, .9, True, 11); p = Pen(); p.limb([(19.4, 18), (16.8, 20), (13.8, 18.8)], SHADE, 2); p.limb([(13.6, 17.4), (12.6, 18.2)], WHITE, 2); p.oval(13.4, 18.4, 1.5, AMBER); s.put(p)
    px(s.im, MINI, 12, 7, COL); d = ImageDraw.Draw(s.im); d.line([(16, 27), (19, 28)], fill=K); d.line([(6, 27), (4, 28)], fill=K); p = Pen(); [p.box(x, y, 1.8, 1.8, (196, 112, 54), .9) for x, y in ((5, 20.6), (21.4, 25))]; s.put(p)
    return s.done()


def daybreak(f):                                          # the domain: a bubble of sunrise over the horizon with him in the middle; the foes at its edge cannot move
    s = S(); cx, cy = 15.5, 20; p = Pen()
    for i in range(7): a = (i - 3) * .42; p.poly([(cx + sin(a - .08) * 13, cy - cos(a - .08) * 13), (cx + sin(a) * 19, cy - cos(a) * 19), (cx + sin(a + .08) * 13, cy - cos(a + .08) * 13)], CREAM)
    s.put(p, False); p = Pen()
    for r, c in ((12.8, EMBER), (10.9, (255, 146, 66)), (8.8, SUN), (6.6, CREAM), (4.4, W)): p.oval(cx, cy, r, c)
    p.rect(0, 20, 32, 32, (120, 62, 40)); s.put(p); d = ImageDraw.Draw(s.im); d.line((3, 20, 28, 20), fill=CREAM); d.line((3, 21, 28, 21), fill=AMBER); d.line((3, 23, 28, 23), fill=(166, 92, 48))
    knight(s, cx, 32.4, arms=(-1.2, 1.2), cape=.3); px(s.im, TINY, 3, 22, RED); px(s.im, flip(TINY), 24, 22, RED); return s.done()


WHEEL = "Active of the Unique"
ICONS = [("dawn_daybreak_cleave", "Daybreak Cleave", "Extra", "He swings the Dawnlight greatsword and a wide crescent of sunlight cuts through a long line of foes.", cleave),
         ("dawn_aegis_of_morning", "Aegis of Morning", "Extra", "Four feather plates of light circle him and soak up blows; foes who press in are dazzled and pushed off.", aegis),
         ("dawn_wingbeat_charge", "Wingbeat Charge", "Extra", "One beat of the wings: he dashes shoulder first through every foe in the way and leaves loose feathers.", charge),
         ("dawn_oath_of_first_light", "Oath of the First Light", "Unique", "Wakes eight passives and seven attacks. He kneels in the dark, the sun rises, he lifts the sword into it and his wings open.", oath),
         ("dawn_dawnlight_judgement", "Dawnlight Judgement", "Ultimate", "The sun answers him. He points his sword up, and a sword of light as tall as the sky falls on the foe.", judgement),
         ("dawn_sunlance_volley", "Sunlance Volley", WHEEL, "Three lances of light leave his halo and each finds a foe.", lances),
         ("dawn_radiant_smite", "Radiant Smite", WHEEL, "A pillar of sunlight falls on the spot he aims at and throws foes into the air.", smite),
         ("dawn_solar_flare", "Solar Flare", WHEEL, "His halo flashes white: foes around him are blinded and driven back.", flare),
         ("dawn_rally_of_dawn", "Rally of Dawn", WHEEL, "A golden banner: he and every ally near him gain Strength.", rally),
         ("dawn_lightbringers_verdict", "Lightbringer's Verdict", WHEEL, "One heavy ray of light that marks its target, so it glows and is easy to find.", verdict),
         ("dawn_morning_star_dive", "Morning Star Dive", WHEEL, "He takes off and crashes down on his sword like a falling star.", dive),
         ("dawn_eternal_daybreak", "Eternal Daybreak", WHEEL, "His domain: a bubble of sunrise. Allies grow stronger, foes inside are slowed and burned.", daybreak)]
if __name__ == "__main__":
    out = os.environ.get("ICON_OUT", HERE); done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, "Extra" if kind == WHEEL else kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Dawnbreaker Knight icons (scripted pixel art, preview only)", steps=(1, 5, 8, 11))

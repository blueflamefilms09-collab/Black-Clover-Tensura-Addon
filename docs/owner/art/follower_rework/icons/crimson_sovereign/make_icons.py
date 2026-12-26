"""Crimson Sovereign icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
import icon_kit
from icon_kit import *
RED, BLOOD, HOT, DEEP, BLACK, GILT = (232, 38, 52), (176, 14, 34), (255, 120, 110), (96, 8, 24), (58, 50, 66), (240, 182, 72)
PAPER = (248, 232, 190)
# his look (shipped and follower_rework/crimson_sovereign/look_after.png): long black hair, red eyes, gold crown with a big red gem, white fur collar, black plate with gold, blood-red cape, greatsword with a red core
icon_kit.HEADS["king"] = ["..LLHHHHHH..", ".LHHHHHHHHD.", "LHHLHHHHLHHD", "LHLHSHHHSHHD", "LHHSSSHSSHHD", "HHDDDSHDDDHD", "HHSWBSSSWBHD", "HDSWBSSSWBHD", "HDSSSSSSSsHD", "HHDSSMMSsHHD", "HHD.SSSs.DHD"]
KING = Look(skin=(250, 224, 206), hair=(72, 44, 54), eye=(236, 24, 44), top=BLACK, leg=(46, 38, 52), trim=GILT, boot=(84, 70, 84), front="king", emblem=RED)
CAPE, FUR, FUR2 = (204, 26, 42), (250, 246, 240), (196, 188, 198)


def scene(kind, f=0, moon=None, floor=(110, 30, 40)):    # deep red night, with a blood moon where one is given: his black hair needs it
    s = Scene(kind, RED, f); q = s.im.load(); mx, my, mr = moon or (16, 15, 0)
    for y in range(32):
        for x in range(32):
            r = hypot(x - 15.5, y - 15) // 2 * 2 / 17; c = mix((78, 8, 22), (14, 4, 14), r); d = hypot(x + .5 - mx, y + .5 - my)
            if d < mr: c = mix((172, 22, 38), (118, 10, 28), (d / mr) ** 2 // .25 * .3)
            elif mr and d < mr + 1: c = mix(c, HOT, .55)
            q[x, y] = c + (255,)
    if floor: d = ImageDraw.Draw(s.im); d.rectangle((3, 27, 28, 28), fill=dim(floor, .4)); d.line((3, 27, 28, 27), fill=floor)
    return s
def finish(s):                                           # the gold of his old rims stays: gilt corners on the crimson frame
    im = s.done(); d = ImageDraw.Draw(im)
    if s.kind != "Ultimate":
        for sx in (0, 1):
            for sy in (0, 1):
                for a, b, c in ((1, 1, lit(GILT, .6)), (2, 1, GILT), (3, 1, GILT), (4, 1, GILT), (1, 2, GILT), (1, 3, GILT), (1, 4, GILT), (2, 2, dim(GILT, .3))): d.point((31 - a if sx else a, 31 - b if sy else b), fill=c)
    return im
def blade(p, x, y, a, ln=13, w=1.6, core=RED, grip=True, glow=0, tip=0):    # his greatsword; (x, y) = the hand, a = where the point goes
    dx, dy = sin(a), cos(a); at = lambda v, u=0: (x + dx * v + dy * u, y + dy * v - dx * u); b = 1.3 if grip else 0; t = ln - (tip or w * 1.7); L, R = (246, 240, 244), (176, 160, 178)
    if glow: L, R = mix(L, HOT, glow * .6), mix(R, RED, glow * .8)
    left = dy * .5 - dx * -.8 < 0                       # light comes from the upper left
    p.poly([at(b, -w), at(t, -w), at(ln), at(b)], L if left else R); p.poly([at(b, w), at(t, w), at(ln), at(b)], R if left else L)
    if core: p.line([at(b), at(t - .4)], core, max(.8, w * .55))
    if grip: p.line([at(-2.6), at(.6)], (96, 34, 44), 1.4); p.line([at(b, -w - 1.7), at(b, w + 1.7)], GILT, 1.4); p.line([at(b - .3, -w - 1.5), at(b - .3, w * .2)], lit(GILT, .6), .5); p.oval(*at(-3), 1, GILT)
GOLDS = {"L": lit(GILT, .55), "G": GILT, "D": dim(GILT, .3), "R": RED, "r": BLOOD, "H": HOT}
def crown(im, x, y, up=0, tall=True):                   # gold band, gold points, one big red gem, a red blade at each side; (x, y) = middle of the band's lower row
    px(im, ["....LG...."] * tall + [".G..LG..D.", "rGG.LG.GDr", "RLGLHRGGDR", "LGGGRRGGDD"], x - 5, y - 3 - tall - up, GOLDS)
def fur(im, x, y, w=8): px(im, ["FFfFFFfFFf"[:w], ".Ff.FF.Ff."[:w]], x - w // 2, y, {"F": FUR, "f": FUR2}, False)
def king(s, x, y, crowned=True, fx=None, **k):  # behind him: cape, then hair down to the shoulders, so the red shows past his back
    if k.get("eyes") is None: k.pop("eyes", None)
    ln = k.get("lean", 0); hx = x + ln; w = .7 * sin(tau * s.t); lay = Image.new("RGBA", (32, 32)); put = lambda p: lay.alpha_composite(shrink(p.im)); p = Pen()
    p.poly([(hx - 3.4, y - 9.6), (hx + 2, y - 9.6), (x + 2.6 + w, y - .4), (x - 7.4 + w, y - .4), (x - 7, y - 6.4)], CAPE); p.poly([(hx - 3.4, y - 9.6), (hx - 2.4, y - 9.6), (x - 4.4 + w, y - .4), (x - 7.4 + w, y - .4), (x - 7, y - 6.4)], lit(CAPE, .28)); p.poly([(x - 7.4 + w, y - 1.4), (x + 2.6 + w, y - 1.4), (x + 2.6 + w, y - .4), (x - 7.4 + w, y - .4)], GILT); put(p)
    p = Pen(); p.poly([(hx - 6, y - 15), (hx + 5.6, y - 15), (hx + 5, y - 8.4), (hx - 4.6, y - 8)], dim(KING.hair, .35)); put(p)
    body, h = figure(KING, x, y, s.t, **k); lay.alpha_composite(body)
    X, Y = round(x + ln * .5), round(y - 7); px(lay, ["Gg......G", "...G..G..", "...G..G.."], X - 5, Y - 1, {"G": GILT, "g": lit(GILT, .5)}, False); fur(lay, round(hx), round(y - 9.4))
    crowned and crown(lay, round(hx), y - 18.4)
    if fx: lay = fx(lay)
    s.paste(lay); return h
def hand(s, x, y): p = Pen(); p.oval(x, y, 1.4, (104, 90, 108)); p.oval(x - .3, y - .4, .7, (170, 154, 172)); s.put(p)
GHOST = ["..r.r.r", "..rrrrr", "..rrrrr", "..rrrrr", "..rrrrr", "..rrrrr", "...rr..", ".rrrr..", ".rrrrrr", ".rrr.rr", ".rrr...", ".rrr...", ".rrrr..", "rrrrrr.", "rrr.rr.", "rr..rr.", "rr...rr", "r......"]   # afterimage: the lunge as one flat silhouette
def drop(im, x, y, big=True): px(im, [".r.", "rRr", "RWR", ".r."] if big else ["r", "R"], x - (1 if big else 0), y - 1, {"r": RED, "R": BLOOD, "W": HOT})


MINI = ["..LHHHHH..", ".LHHHHHHD.", "LHHHHHHHHD", "LHHSHHSHHD", "HHRSSSSRHD", "HDSSSSSSHD", "HD.SMMs.DD"]
def mini(im, x, y, eyes=RED, shut=False):               # small face for the wide scenes: middle x, top y
    px(im, MINI, x - 5, y, {"H": KING.hair, "L": lit(KING.hair, .35), "D": dim(KING.hair, .4), "S": KING.skin, "s": dim(KING.skin, .3), "M": mix(KING.skin, (150, 50, 60), .6), "R": dim(KING.skin, .5) if shut else eyes})
MINI8 = [".LHHHHH.", "LHHHHHHD", "LHSHHSHD", "HRSSSSRD", "HSSSSSSD", "H.SSSS.D"]
CROWN8 = ["..L..G..", "L.LG.G.D", "RLGHRGDR", "LGGRRGDD"]


# ---------------------------------------------------------------- Extra: still
def crimson_edge(f):                                     # the third slash just landed: three red crescents stand in the air, each bigger than the last; the sword is down
    s = scene("Extra", 5, (9, 11, 8.6)); h = king(s, 9.6, 28.4, arms=(.15, 1.0), legs=(-.5, .55), lean=.4)
    for x, y, r, a, w, c in ((13.8, 13.4, 5, 1.15, 2.3, RED), (14.2, 12.6, 8.8, 1, 2.8, RED), (15.2, 12, 12.6, .86, 3.6, RED)):
        p = Pen(); slash(p, x, y, r, pi / 2 - a, pi / 2 + a, w, c); s.put(p)
    p = Pen(); blade(p, h[1][0], h[1][1], 1.42, 13, 1.6); s.put(p); hand(s, *h[1])
    [drop(s.im, *q, False) for q in ((19, 20), (24, 21), (27, 22), (20, 27), (25, 27))]; return finish(s)


def blade_crown(f):                                      # four of the five blades have left the crown and fly out on red trails from their empty sockets; the king's blade stays
    s = scene("Extra", 5, (16, 15, 11), None); Y = 21.6
    for sx in (-1, 1):
        for sock, x, y, a, ln, w in ((3.4, 5, 13.4, .24, 9.6, 1.35), (7.6, 9.3, 17, .42, 7.6, 1.1)):
            X = 16 + sx * x; b = (16 + sx * sock, Y - .2); an = pi - sx * a; dx, dy = cos(an), -sin(an)
            p = Pen(); p.poly([(b[0] - .35, b[1]), (b[0] + .35, b[1]), (X + 1, y + 1), (X - 1, y + 1)], BLOOD); p.line([(b[0] + (X - b[0]) * .35, b[1] + (y - b[1]) * .35), (X, y + 1)], HOT, .9); s.put(p, False)
            p = Pen(); blade(p, X, y, an, ln, w, RED, False); p.line([(X - dx * 2, y - dy * 2), (X + dx * 2, y + dy * 2)], GILT, 1.2); p.oval(X - sin(an) * 1.1, y - cos(an) * 1.1, .7, lit(GILT, .4)); s.put(p)
    p = Pen(); blade(p, 16, Y, pi, 17, 1.6, RED, False); s.put(p)
    p = Pen(); q = [(5.4, Y), (26.6, Y), (25.6, Y + 6), (6.4, Y + 6)]; p.poly(q, GILT); p.poly([(22, Y), (26.6, Y), (25.6, Y + 6), (22, Y + 6)], dim(GILT, .2)); p.poly([(5.4, Y), (26.6, Y), (26.4, Y + 1.3), (5.6, Y + 1.3)], lit(GILT, .65)); p.poly([(6.2, Y + 5), (25.8, Y + 5), (25.6, Y + 6), (6.4, Y + 6)], dim(GILT, .4))
    for x in (9.5, 22.5): p.oval(x, Y + 3.2, 1.5, BLOOD); p.oval(x - .3, Y + 2.9, .8, RED)
    p.poly([(16, Y + .2), (19, Y + 3), (16, Y + 5.8), (13, Y + 3)], BLOOD); p.poly([(16, Y + .2), (17.6, Y + 2), (16, Y + 4), (13, Y + 3)], RED); p.rect(15, Y + 2.2, 16, Y + 3.2, HOT); s.put(p)
    d = ImageDraw.Draw(s.im); [d.rectangle((x, 22, x + 1, 22), fill=(70, 10, 24)) for x in (8, 12, 18, 22)]   # the empty sockets
    return finish(s)


def bloody_decree(f):                                    # the scroll with the condemned foe drawn in blood, sealed with his crown; the quill is still wet
    s = scene("Extra", 5, None, None); [s.e.ellipse((14 - r, 13 - r, 14 + r, 13 + r), fill=(16, 2, 4)) for r in (13, 11, 9)]; s.bake()
    p = Pen(); p.poly([(5.6, 6), (23, 5), (23.6, 24), (6.2, 25)], PAPER); p.poly([(20.6, 5.4), (23, 5), (23.6, 24), (21.2, 24.4)], dim(PAPER, .25)); p.poly([(6, 21), (23.4, 20), (23.6, 24), (6.2, 25)], dim(PAPER, .14))
    for y, c in ((5.4, PAPER), (24.8, dim(PAPER, .12))): p.line([(5, y + .5), (24, y - .5)], dim(c, .35), 2.8); p.line([(5, y), (24, y - 1)], lit(c, .4), 1.5)
    s.put(p); d = ImageDraw.Draw(s.im); [d.line((x0, y, x1, y), fill=(178, 132, 84)) for x0, x1, y in ((8, 20, 8), (8, 14, 21), (8, 12, 23))]
    foe_ = [".r.....r.", "rr.....rr", "rRRRRRRRr", "RRRRRRRRR", "RYYRRRYYR", "RRYRRRYRR", "RRRRRRRRR", ".RYRYRYR.", "..RRRRR.."]
    px(s.im, foe_, 8, 11, {"r": BLOOD, "R": RED, "Y": (255, 236, 170)}, False)
    p = Pen(); p.oval(22.4, 21.8, 6, BLOOD); [p.oval(22.4 + sin(i * .9) * 5.3, 21.8 + cos(i * .9) * 5.3, 1.5, BLOOD) for i in range(7)]; p.oval(22, 21.3, 5, RED); p.oval(22.4, 21.8, 4.3, (138, 10, 28)); s.put(p)
    d = ImageDraw.Draw(s.im); [d.arc((17, 16, 27, 26), a, a + 34, fill=(255, 196, 186)) for a in (20, 80, 140, 200, 260, 320)]   # the thin pale ring round the seal
    px(s.im, ["G..G..G", "G.GGG.G", "GGGGGGG", "GrGrGrG", "ggggggg"], 19, 19, {"G": lit(GILT, .25), "g": dim(GILT, .2), "r": BLOOD}, False)
    p = Pen(); p.poly([(19.8, 13.6), (22.4, 8.4), (27.4, 4), (27.6, 8.6), (24.4, 12.6)], RED); p.poly([(20.6, 13.2), (27.5, 5.6), (27.6, 8.6), (24.4, 12.6)], BLOOD); p.line([(17.6, 16.4), (26.6, 5.4)], HOT, .8); s.put(p)
    return finish(s)


def sanguine_stride(f):                                  # a long low lunge, the greatsword out in front; two flat red ghosts of the same step where he was
    s = scene("Extra", 5, (20, 13, 9.4)); d = ImageDraw.Draw(s.im); hx, hy = 18.2, 18.4
    def runner():
        im = Image.new("RGBA", (32, 32)); put = lambda p: im.alpha_composite(shrink(p.im)); p = Pen()
        p.poly([(14, 14.6), (16, 15), (14.6, 21.4), (11, 21), (11.8, 17.6)], CAPE); p.poly([(14, 14.6), (14.8, 14.8), (12.2, 21.2), (11, 21), (11.8, 17.6)], lit(CAPE, .28)); put(p); p = Pen()
        p.limb([(14.2, 21.4), (11.6, 23.8), (8.8, 27)], (62, 52, 70), 2.3); p.limb([(16, 21.4), (20.4, 22.6), (20.8, 26.6)], (86, 74, 94), 2.5); p.line([(20.6, 27), (22.6, 27)], (110, 94, 114), 1.8); put(p); p = Pen()
        p.poly([(14, 14), (19, 14.8), (17.4, 22.2), (12.8, 21.8)], BLACK); p.poly([(14, 14), (15.6, 14.2), (14.4, 22), (12.8, 21.8)], lit(BLACK, .4)); p.line([(13, 21), (17.4, 21.4)], GILT, 1.3); p.line([(17.4, 16), (16.6, 20)], GILT, 1); put(p)
        px(im, MINI8, 14, 8, {"H": KING.hair, "L": lit(KING.hair, .35), "D": dim(KING.hair, .4), "S": KING.skin, "R": KING.eye}); fur(im, 17, 14, 7); px(im, CROWN8, 14, 6, GOLDS); return im
    [px(s.im, GHOST, x, 9, {'r': c}) for x, c in ((0, (150, 16, 36)), (6, (228, 34, 50)))]
    s.paste(runner()); p = Pen(); blade(p, hx, hy, pi / 2, 11.2, 1.7); s.put(p); p = Pen(); p.limb([(15.8, 17), (hx - .6, hy)], (104, 90, 112), 2.2); s.put(p); hand(s, hx, hy)
    p = Pen(); slash(p, 14.4, 17.6, 14, 1.8, 2.5, 2.4, RED); s.put(p); d.line((3, 5, 9, 5), fill=HOT); d.line((3, 7, 5, 7), fill=HOT); drop(s.im, 26, 23); return finish(s)


# ---------------------------------------------------------------- Unique: 16 frames
def throne_of_swords(f):                                 # he lifts his sword, the fan of the throne springs open; he slams the point down and every blade flares red; then all slide home
    s = scene("Unique", f, (16, 16, 11.6)); cx = 16; hot = {7: 1, 8: 1, 9: .75, 10: .45, 11: .2}.get(f, 0); C = (16, 20.4)
    lift = ease(span(f, 1, 5)) if f < 7 else 0; down = 1 if f in (7, 8) else 0
    if hot > .7: s.e.ellipse((3, 3, 29, 29), outline=mix(K, HOT, hot * .6)); s.bake()
    def fan(i, i0, w, row):
        u = pop(span(f, 1 + i0 * .7, 4 + i0 * .7)) * (1 - ease(span(f, 11.6 + (3 - i0) * .4, 14.6 + (3 - i0) * .4))); a = pi - i * .44; tip = min(16.6, 12.6 / max(.01, abs(sin(a)))) - (1 if row else 0); r0, r1 = 7.4 + 1.9 * u, 9.4 + (tip - 9.4) * (.4 + .6 * u)
        dx, dy = sin(a), cos(a); at = lambda v, q=0: (C[0] + dx * v + dy * q, C[1] + dy * v - dx * q); p = Pen()
        if row: p.poly([at(r0, -w), at(r1 - 1.6, -w), at(r1), at(r1 - 1.6, w), at(r0, w)], mix((128, 98, 114), HOT, hot * .6)); s.put(p, False); return
        L, R = mix((246, 240, 244), HOT, hot * .75), mix((184, 168, 186), RED, hot * .8)
        p.poly([at(r0, -w), at(r1 - 1.9, -w), at(r1), at(r0)], L if dy * -.5 + dx * .8 < 0.35 else R); p.poly([at(r0, w), at(r1 - 1.9, w), at(r1), at(r0)], R if dy * -.5 + dx * .8 < 0.35 else L); p.line([at(r0), at(r1 - 2.2)], RED if hot < .7 else W, .9)
        p.line([at(r0, -w - .5 * (i0 > 1)), at(r0, w + .5 * (i0 > 1))], GILT, 1.1); s.put(p)
    [fan(i, abs(i), 1.1, 1) for i in (-3.5, -2.5, -1.5, -.5, .5, 1.5, 2.5, 3.5)]; [fan(i, abs(i), 1.15, 0) for i in (3, -3, 2, -2, 1, -1, 0)]
    p = Pen(); p.poly([(7.6, 28), (7.6, 16), (10.4, 12.9), (21.6, 12.9), (24.4, 16), (24.4, 28)], GILT); p.poly([(8.8, 28), (8.8, 16.4), (11, 14), (21, 14), (23.2, 16.4), (23.2, 28)], (190, 22, 40)); p.poly([(8.8, 16.4), (11, 14), (12.6, 14), (10, 17), (10, 28), (8.8, 28)], (226, 60, 66)); s.put(p); p = Pen()
    for x, c in ((5.4, (92, 78, 98)), (22.6, (56, 48, 64))): p.rect(x, 24, x + 4, 28, c); p.rect(x, 23, x + 4, 24.4, GILT)
    s.put(p); y = 17 - round(lift) + down
    p = Pen(); p.poly([(12, y + 6), (20, y + 6), (21, 28), (11, 28)], BLACK); p.poly([(12, y + 6), (14, y + 6), (13.6, 28), (11, 28)], lit(BLACK, .35)); p.rect(14, y + 7, 18, 28, GILT); p.rect(15, y + 8, 17, 28, CAPE); s.put(p)
    mini(s.im, cx, y, HOT if hot > .4 else RED, shut=f in (0, 15)); fur(s.im, cx, y + 7, 8); crown(s.im, cx, y + 1, 0, False)
    Y = 20 - round(7 * lift) + down; p = Pen(); p.limb([(19.4, y + 8.4), (23.4, Y + .6)], (104, 90, 112), 2.4); s.put(p)                    # the sword at his side, point down, in his hand
    px(s.im, ["..G..", "..g..", "GGLGG", ".WRS.", ".WRS.", ".WRS.", ".WRS.", ".WRS.", "..W.."][:27 - Y + 2 if down else 9], 21, Y - 1, {"g": (150, 48, 58), "G": GILT, "L": lit(GILT, .6), "W": W, "R": RED, "S": (176, 160, 178)}); px(s.im, ["SS", "Ss"], 23, Y, {"S": (150, 134, 154), "s": (110, 96, 116)}, False)
    if f in (7, 8, 9): u = f - 7; ImageDraw.Draw(s.im).line((18 - u * 3, 27, 27, 27), fill=(W, HOT, RED)[u]); p = Pen(); p.poly([(23 - 4 - u, 27.6), (23 - 2.6 - u, 24.6 + u * .6), (22, 27.6)], HOT); p.poly([(24.6, 27.6), (26.6 + u * .4, 24.6 + u * .6), (28, 27.6)], HOT); s.put(p, False)
    return finish(s)


def crimson_blood_oath(f):                               # he lifts the sword upright and swears: blood climbs the blade from its red heart, the ring closes, the oath burns
    s = scene("Unique", f, (20, 12, 8.4)); up = ease(span(f, 0, 3.4)) * (1 - ease(span(f, 12.6, 16))); fill = span(f, 3, 8) * (1 - span(f, 11, 13.4)); burn = 8 <= f < 11; hop = 1 if f == 8 else 0
    hx, hy = 16.4 + 4.2 * up, 21.4 + .8 * up - hop; a = 1.75 + (pi - 1.75) * up; ru = ease(span(f, 4, 7)) * (1 - ease(span(f, 11.4, 13.6))); cy = 12
    king(s, 9.6, 28.4, arms=(-.35 + .9 * up, 0), front=(), legs=(-.3, .35), eyes=HOT if burn else None, shut=4 <= f < 8, talk=8 <= f < 12)
    if ru > .05:                                         # gold circle, deep red halves, dark middle: one closed ring behind the sword
        r = 1 + 4.7 * ru; p = Pen(); p.oval(hx, cy, r + .7, GILT); p.oval(hx - .3, cy - .4, r, lit(GILT, .5)); p.oval(hx, cy, r - .7, (112, 8, 26)); p.oval(hx, cy, max(.3, r - 3), (56, 4, 16) if f != 8 else (214, 60, 56)); s.put(p)
    p = Pen(); blade(p, hx, hy, a, 18.4 if up > .5 else 14, 1.9, None if f == 8 else (124, 96, 112)); s.put(p)
    dx, dy = sin(a), cos(a); at = lambda v: (hx + dx * v, hy + dy * v)
    if f == 8: p = Pen(); p.poly([(hx - 1.9, hy - 1.6), (hx - 1.9, 6.6), (hx, 3.4), (hx + 1.9, 6.6), (hx + 1.9, hy - 1.6)], W); s.put(p, False)
    elif fill > .02: p = Pen(); e = 1.6 + 13.2 * fill; p.line([at(1.6), at(e)], RED, 1.7 if burn else 1.4); burn and p.line([at(1.6), at(e)], HOT, .8); s.put(p, False)
    p = Pen(); q = at(1.2); p.ball(q[0], q[1], 2.1 + (.6 if burn else .35 * sin(tau * s.t * 2)), RED); s.put(p)                                    # the red heart in the guard
    p = Pen(); p.limb([(13, 20.4), ((13 + hx) / 2, max(20.4, hy) + 1.4), (hx - .4, hy + .6)], (92, 80, 100), 2.4); p.oval(hx - 2, hy + 1.2, 1.2, GILT); s.put(p); hand(s, hx, hy + .4)
    if 10 <= f < 14: drop(s.im, hx + 4, 10 + (f - 10) * 5); f > 10 and drop(s.im, hx - 4, 6 + (f - 10) * 5, False)
    return finish(s)


# ---------------------------------------------------------------- Ultimate: 16 frames
def rain_sword(im, x, tip, ln, back=0, hot=0, sunk=0):   # a sword of the rain, 3 wide, point down: gold pommel and guard, white edge, red core. back = the darker row behind
    c = {"G": GILT, "g": lit(GILT, .6), "W": mix(W, HOT, hot), "R": RED, "S": mix((184, 168, 186), RED, hot)} if not back else {"G": (150, 104, 52), "g": (150, 104, 52), "W": (134, 104, 122), "R": (110, 30, 48), "S": (104, 78, 96)}
    end = [] if sunk else [".RS", ".W."]; rows = [".g.", "GGG"] + ["WRS"] * max(0, ln - 2 - len(end)) + end; px(im, rows, x - 1, tip - len(rows) + 1, c)
def big_crown(s, x, y, r):                       # his crown grown huge: one thick gold band, short points, red gems.
    ry = r * .16; h = 1.6 + r * .15; E = lambda a, dy=0, k=1: (x + sin(a) * r * k, y + cos(a) * ry * k + dy); arc = [-pi / 2 + pi * i / 24 for i in range(25)]; p = Pen()
    for a in (-1.2, -.56, 0, .56, 1.2):
        q = E(a); w = r * .14 + .2; t = .9 + r * (.36 if a else .46); p.poly([(q[0] - w, q[1] + 1), (q[0] - .3, q[1] - t), (q[0] + .3, q[1] - t), (q[0] + w, q[1] + 1)], lit(GILT, .35) if a <= 0 else GILT)
    p.poly([E(a) for a in arc] + [E(a, h) for a in arc[::-1]], GILT); p.poly([E(a) for a in arc] + [E(a, .9) for a in arc[::-1]], lit(GILT, .6)); p.poly([E(a, h - .9) for a in arc] + [E(a, h) for a in arc[::-1]], dim(GILT, .35)); s.put(p); b = Pen(); b.poly([(x - r * .85, y + 1), (x - r * .85, y - r * .16), (x, y - r * .26), (x + r * .85, y - r * .16), (x + r * .85, y + 1), (x, y + ry + .6)], dim(GILT, .55)); s.put(b, False); s.put(p, False)   # behind the points: one unbroken darker arc
    if r > 5: q = E(0, h / 2); px(s.im, ["HR", "RR", "rr"][:2 + (r > 8)], q[0] - 1, q[1] - 1.1, GOLDS, False); [px(s.im, ["R", "r"], E(b, h / 2)[0] - .5, E(b, h / 2)[1] - .6, GOLDS, False) for b in (-.85, .85)]
def ten_thousand_swords_crown(f):                        # the crown lifts off and grows (0-4), swords hang from it (5-6), all fall round him (7-9), stand in the ground (10-12), the crown comes home (13-15)
    s = scene("Ultimate", f, (16, 14, 9)); g = ease(span(f, 1, 4)) * (1 - ease(span(f, 12, 14.6))); hit = f in (9, 10); by = 17 + (f in (9, 10)); R = 4.4 + 5 * g; cy = 14 - 4.2 * g - (1 if f in (1, 14) else 0)
    big = 2 <= f <= 13
    xs = ((5, 0), (9, 1), (22, 1), (26, 0))
    def tip(late): return {5: 18, 6: 20, 7: 21 - late, 8: 25 - late * 2}.get(f, 27)
    if 5 <= f <= 12: [rain_sword(s.im, x, {5: 20, 6: 23, 7: 25}.get(f, 27), {5: 8, 6: 11}.get(f, 12), 1, 0, f > 8) for x in (7, 24)]
    up = ease(span(f, 1, 4)) * (1 - ease(span(f, 6.4, 8.4))); w = sin(tau * s.t) * .6
    p = Pen(); p.poly([(12.6, by + 6), (19.4, by + 6), (22.6 + w, 28), (9.4 + w, 28)], CAPE); p.poly([(18, by + 6), (19.4, by + 6), (22.6 + w, 28), (18.6, 28)], dim(CAPE)); s.put(p)
    p = Pen(); p.poly([(13, by + 6), (19, by + 6), (18.4, 26), (13.6, 26)], BLACK); p.rect(13.4, 25, 18.6, 26, GILT); p.rect(13.6, 26, 15.4, 28, (74, 62, 80)); p.rect(16.6, 26, 18.4, 28, (52, 44, 58)); s.put(p)
    for sx in (-1, 1): a = pi / 2 * (.2 + 1.25 * up); q = (16 + sx * 3.2, by + 7.6); e = (q[0] + sx * sin(a) * 3, q[1] + cos(a) * 3); p = Pen(); p.limb([q, e], (92, 80, 100), 1.9); p.oval(q[0], q[1] - .4, 1, GILT); p.oval(*e, 1, KING.skin); s.put(p)
    px(s.im, MINI8, 12, by, {"H": KING.hair, "L": lit(KING.hair, .35), "D": dim(KING.hair, .4), "S": KING.skin, "R": HOT if 5 <= f < 12 else RED}); fur(s.im, 16, by + 6, 6)
    if big: big_crown(s, 16, cy, R)
    else: px(s.im, CROWN8, 12, by - 2 - {1: 3, 14: 3}.get(f, 0), GOLDS)
    if 5 <= f <= 13:
        for x, late in xs: rain_sword(s.im, x, tip(late), {5: 6, 13: 4}.get(f, 8), 0, .8 if f == 13 else 0, f > 8)
    if hit: ImageDraw.Draw(s.im).line((4, 27, 27, 27), fill=W if f == 9 else HOT)
    if f in (9, 10, 11):
        for x, late in xs: px(s.im, (["Y.....Y", ".Y...Y."], ["y.....y"], ["y.....y"])[f - 9], x - 3, (25, 24, 26)[f - 9], {"Y": (255, 214, 170), "y": (222, 96, 86)}, False)
    return finish(s)


def final_decree(f):                                     # he points, the seal names the foe, one giant sword falls; black rock breaks out; it goes back to light
    s = scene("Ultimate", f, (8, 11, 7)); tx = 21.4; dn = span(f, 4, 6) ** 1.6; hit = f in (6, 7); gone = span(f, 11, 13.8); sh = {6: 1, 7: -1}.get(f, 0)
    seal = pop(span(f, 1, 4)) if f < 8 else 0
    if seal: p = Pen(); ring(p, tx, 26.4, 7 * seal, 1.7 * seal, RED, 1.2); s.put(p, False)
    if f < 6 or f >= 14:                                 # the foe steps in from the dark (14, 15), then is marked: dark body, bright red edge
        lay = foe(tx, 28, (92, 84, 112))
        if 2 <= f < 6:
            q = np.asarray(tint(lay, (24, 14, 30), .62)).copy(); o = np.asarray(lay); q[(o[..., :3] == K).all(-1) & (o[..., 3] > 0)] = RED + (255,); q[(o[..., :3] == (255, 214, 90)).all(-1)] = (255, 236, 150, 255); lay = Image.fromarray(q, "RGBA")
        if f >= 14: lay = tint(lay, (30, 8, 20), .7 if f == 14 else .35)
        s.paste(lay, {14: 4, 15: 2}.get(f, 0))
    if f in (2, 3, 4): px(s.im, [".rRRRr.", "rRRRRRr", "RGRGRGR", "RGGGGGR", "rRRRRRr", ".rRRRr."][:6], tx - 4, 3 + (f == 2) * 1, {"R": RED, "r": BLOOD, "G": lit(GILT, .3)})
    if f >= 6 and gone < 1:                             # black rock, like a broken throne, behind and in front of the blade
        k = (pop(span(f, 5.6, 8)) * (1 - gone))
        for x, h, ln, c in ((-5.4, 9, -1.6, (46, 38, 52)), (5, 10, 1.4, (34, 28, 40)), (-2.8, 7, -.8, (62, 52, 70)), (3, 6.4, .8, (50, 42, 58))): p = Pen(); shard(p, tx + x, 28, tx + x + ln, 28 - h * k, 4.4, c); s.put(p)
    if f >= 5 and gone < 1:
        y = 25.6 - (1 - dn) * 17; p = Pen(); w = 4.6 * (1 - gone); x = tx + sh * .5; L, R = ((250, 244, 246), (186, 166, 184)) if not gone else (HOT, RED); g = y - 19.2
        p.poly([(x - w, g), (x, g), (x, y + 1), (x - w * .6, y - 6)], L); p.poly([(x + w, g), (x, g), (x, y + 1), (x + w * .6, y - 6)], R); p.poly([(x - w * .36, g), (x + w * .36, g), (x + w * .2, y - 6), (x, y - 3), (x - w * .2, y - 6)], RED); p.line([(x - w * .16, g), (x - w * .08, y - 7)], HOT, .7); s.put(p)
        if gone < .8: p = Pen(); G = GILT if not gone else HOT; v = 6 * (1 - gone); p.rect(x - 1.4, g - 5, x + 1.4, g, (120, 30, 46)); p.rect(x - v, g - 1.4, x + v, g + 1, G); p.rect(x - v, g - 1.4, x + v, g - .4, lit(G, .6)); p.oval(x, g - .2, 1.5, RED); s.put(p)
    if f >= 6 and gone < 1:
        for x, h, c in ((-3.2, 4.4, (74, 62, 82)), (0, 3.4, (54, 46, 62)), (3.4, 4, (40, 34, 46))): p = Pen(); shard(p, tx + x, 28.4, tx + x * 1.3, 28.4 - h * k, 4, c); s.put(p)
    if 6 <= f < 11: u = span(f, 5.4, 11); p = Pen(); ring(p, tx, 26.6, 3 + 9 * u, .8 + 1.6 * u, HOT if f < 8 else RED, 1.4 - .6 * u, "front"); s.put(p, False)
    if 6 <= f < 12: p = Pen(); chunks(p, 5, 6, tx, 23, span(f, 5.5, 12), (92, 78, 100), 1.6, 9, 13); s.put(p)
    if f == 6: s.e.rectangle((4, 4, 27, 27), fill=(96, 24, 28)); s.e.ellipse((tx - 9, 18, tx + 9, 30), fill=(120, 80, 70))
    s.bake(); up = ease(span(f, 0, 2.4)) * (1 - ease(span(f, 3.4, 5))); rest = ease(span(f, 11, 13.6)) * (1 - span(f, 13.6, 16))
    king(s, 9.8 - (1 if hit else 0), 28.4, arms=(.5, (1.5 - .8 * rest, 1.45 + .85 * up - .9 * rest)), legs=(-.35, .35) if f < 5 or f > 12 else (-.5, .5), eyes=HOT if 3 <= f < 11 else None, talk=4 <= f < 8)
    return finish(s)


ICONS = [("sovereign_crimson_edge", "Crimson Edge", "Extra", "His greatsword draws three slow red slashes; foes they cut keep bleeding.", crimson_edge),
         ("sovereign_blade_crown", "Blade Crown", "Extra", "Blades leave his crown, and each one flies at a foe in sight.", blade_crown),
         ("sovereign_bloody_decree", "Bloody Decree", "Extra", "He names one foe in blood: it glows red and is hit harder.", bloody_decree),
         ("sovereign_sanguine_stride", "Sanguine Stride", "Extra", "A dash through the ranks in red afterimages; foes he passes bleed.", sanguine_stride),
         ("sovereign_throne_of_swords", "Throne of a Thousand Swords", "Unique", "The throne of swords opens behind him. Wakes eight passives and holds seven attacks.", throne_of_swords),
         ("sovereign_crimson_blood_oath", "Crimson Blood Oath", "Unique", "He swears on his sword and blood fills the blade. Wakes five passives and holds five attacks.", crimson_blood_oath),
         ("sovereign_ten_thousand_swords_crown", "Ten Thousand Swords Crown", "Ultimate", "His crown grows over the field and its swords rain down. Two passives and three huge attacks.", ten_thousand_swords_crown),
         ("sovereign_final_decree", "Sovereign's Final Decree", "Ultimate", "He points, and a single giant sword falls on that spot. Two passives and three huge attacks.", final_decree)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Crimson Sovereign icons (scripted pixel art, preview only)")

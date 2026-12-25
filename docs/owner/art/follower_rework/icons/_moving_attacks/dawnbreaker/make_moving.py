"""Dawnbreaker Knight: the seven attacks of the Unique as moving icons (scripted pixel art, preview only). usage: python make_moving.py [id ...]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [os.path.join(HERE, "..", "..", "dawnbreaker"), os.path.join(HERE, "..", "..", "_kit")]
from make_icons import *; HERE = os.path.dirname(os.path.abspath(__file__))     # again: the import brings its own HERE, the folder of the approved stills
ROCK, GROUND, TARGET = (196, 112, 54), (170, 100, 54), (176, 92, 38)
HEAD = ["k.....k", "rr...rL", "rrrrrrL", "rYrrYrL", "rrrrrrL", ".dkkkd."]     # a foe that flies in: only head and horns
STAND = ["..k...k..", "..rr.rL..", "..rrrrL..", "..rYrYL..", "..rkkrL..", "...rrL...", ".rrrrrLL.", "r..rrL..L", "r..rrL..L", "...rrL...", "..rr.LL..", "..r...L..", "..d...L.."]
SCARED = ["r.k...k.L", "r.rr.rL.L", "r.rYrYL.L", "r.rrrrL.L", ".rrkkrLL.", "..rrrrL..", "...rrL...", "...rrL...", "...rrL...", "..rr.LL..", ".rr...LL.", ".d.....L."]     # looks up, both arms over the head
CURLED = ["k..k.....", "rrrrrrL..", "rYrYrrLL.", "rrrrrrrLL", ".rkkrrrLL", "..rrrddLL", ".LLrrddL.", "..LLLLL.."]     # tumbles down
LYING = ["kk.........L", ".rrrr....rLL", "rrYrrrrrrrL.", "rkkrrrrrrrLL", ".rrr.dddd.dd"]
ADV = ["L...L...", "rrrrrL..", "rYrrYLAA", "rrrrrLA.", "dkdkdLA.", "rrrrrAA.", ".dddd...", "..ddd...", ".ddddr..", ".ddddr..", ".dd.dr.."]     # comes on with a raised claw
ADV2 = ADV[:9] + [".dd.ddr.", "dd...dr."]
BOWED = ["..hhh..", ".hhhhh.", ".hhhhh.", ".hSSSh.", ".kSkSs.", "ggttSt.", ".Wttttt", ".WtTtTt", ".Wttttt", ".Wkk.kk"]     # tired ally: head down, sword down


def M(f, floor=None, back="plain"): return S("Unique", f, back, floor)
def lay(draw): s = S("Unique"); s.im = Image.new("RGBA", (32, 32)); draw(s); return s.im     # one thing on its own layer, to shift or turn it
def flat(s, p): s.im.alpha_composite(shrink(p.im, False))
def rim(s, layer, dx=0, dy=0, c=(255, 236, 150)): e = tint(layer, c); [s.paste(e, dx + a, dy + b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))]; s.paste(layer, dx, dy)     # gold light round a figure
def ground(s, y, c=GROUND):
    if y < 28: d = ImageDraw.Draw(s.im); d.rectangle((3, y + 1, 28, 28), fill=dim(c, .3)); d.line((3, y, 28, y), fill=c)


def lance(s, a, L, dy=0):                                       # one lance of the approved still, its point L away from the knight
    d = (sin(a), -cos(a)); n = (-d[1], d[0]); at = lambda v, w=0: (15.5 + d[0] * v + n[0] * w, 19 + dy + d[1] * v + n[1] * w); b = max(4, L - 14); p = Pen()
    if L - 6 > b: p.line([at(b), at(L - 6)], EMBER, 1.6); p.line([at(b), at(L - 6)], SUN, .9)
    p.poly([at(L - 8), at(L - 5.4, -2.6), at(L), at(L - 5.4, 2.6)], W); p.poly([at(L - 8), at(L), at(L - 5.4, 2.6)], CREAM); p.line([at(L - 7.6, -1.9), at(L - 7.6, 1.9)], SUN, 1.1); s.put(p)


def lances(f):                                            # the lances grow out of the halo; three foes swoop in; the knight throws left, right, up: each lance finds one
    s = M(f); shot = {-.82: 6, .82: 8, 0: 10}; spot = {-.82: (4, 5), .82: (21, 5), 0: (13, 3)}; dy = {4: 1, 5: 4, 12: 3, 13: 2, 14: 1}.get(f, 5 if 5 < f < 12 else 0)     # they duck, so the waiting lances stay in sight under the foes
    sun(s, 15.5, 18.6 + dy, 9.4 - (f in (0, 14, 15)) * .8, 16, 2, a=tau / 8 * f / F, cols=(dim(AMBER, .35), AMBER, SUN), outline=False); halo(s, 15.5, 18.6 + dy, 9, 2.4, a=tau / 4 * f / F)
    for a, h in shot.items():
        x, y = spot[a]; far = 17 if a else 15.4; aim = a
        if f == h: L = far; aim = a * .7
        elif f < h: L = (9, 11, 13.5, far, far)[f] if f < 5 else 14.6 if a else 12.6
        else: L = None
        if 4 < f < h: px(s.im, HEAD, x, y - (3 if f == 5 else 0) + (f % 2 if f > 5 else 0), RED)
        if f == h: px(s.im, HEAD, x, y, {k: mix(c, W, .75) if k in "rLd" else c for k, c in RED.items()})
        if L: lance(s, aim, L, dy)
        if f == h + 1: p = Pen(); burst(p, x + 3, y + 3, 4.6, SUN, 8, .3); s.put(p)
        if f == h + 2: p = Pen(); chunks(p, 5 + h, 5, x + 3, y + 3, .4, RED["r"], 1.5, 6, 4); s.put(p)
    arm, tilt, y = {0: ((-.3, .3), 0, 32), 1: ((-.8, .8), 0, 32.4), 2: ((-1.4, 1.4), 0, 32), 5: ((-1.2, 1.2), 0, 32.4), 6: ((-2.3, .6), -2, 31), 7: ((-1.6, 1), 0, 32), 8: ((-.6, 2.3), 2, 31), 9: ((-1, 1), 0, 31.6), 10: ((-2.5, 2.5), 0, 30), 11: ((-2, 2), 0, 31), 12: ((-1.2, 1.2), 0, 31.6), 13: ((-.7, .7), 0, 32), 14: ((-.3, .3), 0, 32), 15: ((-.3, .3), 0, 32)}.get(f, ((-1.9, 1.9), 0, 31.4))
    knight(s, 15.5, y + dy, arms=arm, tilt=tilt, cape=.5, t=s.t); return s.done()


def smite(f):                                             # the ring marks the foe; it looks up; the pillar slams down; the foe is flung up inside it, tumbles and lands on its belly
    s = M(f, GROUND); w = {5: 6, 6: 8, 11: 6.4, 12: 3.6, 13: 1.4}.get(f, 8 if 6 < f < 11 else 0); foot = {5: 15}.get(f, 26); R = (4, 7, 9.4, 10.6, 11.4, 11.4, 12)[f] if f < 7 else 11.4 if f < 13 else (8, 5, 3)[f - 13]
    glow = (.0, .25, .5, .8, 1)[f] if f < 5 else 1 if f < 12 else (.75, .5, .25, .1)[f - 12]; p = Pen(); glow = max(glow, .1); p.oval(15.5, 2.6, 5 + 5 * glow, EMBER, 1.6 + 2.6 * glow); p.oval(15.5, 2.4, 4 + 4.4 * glow, SUN, 1.4 + 1.9 * glow); p.oval(15.5, 2.2, 2.6 + 4 * glow, W, 1 + 1.4 * glow); s.put(p)     # the sky opens
    rings(s, 15.5, 26, R, min(2.2, R / 4), SUN, 1.5)
    if w:
        p = Pen(); p.rect(16 - w, 3, 16 + w, foot, SUN); p.rect(16 - w + min(1, w * .4), 3, 16 + w - min(1, w * .4), foot, W); w > 3 and p.rect(16 + w - 3, 3, 16 + w - 1, foot, CREAM); p.oval(16, foot, w, SUN, 1.6); p.oval(16, foot - .2, max(.5, w - 1), W, 1); s.put(p)
    p = Pen(); ring(p, 15.5, 26, R, min(2.2, R / 4), SUN, 1.5, "front"); s.put(p)
    if f == 6: p = Pen(); burst(p, 16, 23.6, 9, SUN, 10, .2); s.put(p)
    rows, x, y = {0: (STAND, 11, 13), 1: (STAND, 11, 13), 2: (STAND, 11, 13), 3: (SCARED, 11, 14), 4: (SCARED, 11, 14), 5: (SCARED, 11, 15), 6: (FLUNG, 11, 15), 7: (FLUNG, 11, 11), 8: (FLUNG, 11, 8), 9: (FLUNG, 11, 6), 10: (FLUNG[::-1], 11, 7), 11: (CURLED, 11, 8), 12: (CURLED[::-1], 12, 14), 13: (LYING, 10, 21), 14: (LYING, 10, 21), 15: (CURLED, 11, 17)}[f]
    px(s.im, rows, x, y, RED)
    if 5 < f < 11: v = (f - 6) / 4; p = Pen(); [p.box(x - .8, y, 2, 2, ROCK, 1) for x, y in ((5.6 - v, 24 - 14 * sin(pi * (.12 + .8 * v))), (25 + v, 24 - 17 * sin(pi * (.1 + .8 * v))))]; s.put(p)
    if f == 13: p = Pen(); dust(p, 7, 25.4, .2, (214, 170, 120), 2); dust(p, 25, 25.4, .2, (214, 170, 120), 2); s.put(p)
    return s.done()


def flare(f):                                             # two foes close in; the knight folds their arms over the halo's light; it bursts white; they cover their eyes and are pushed out of the picture
    s = M(f); big_ = (0, 0, .05, .1, .0, .7, 1, 1, .97, .9, .8, .62, .42, .25, .1, .02)[f]; r = 6.8 + 3.6 * big_; hot = 5 <= f < 12; a = tau / 8 * f / F
    if hot: sun(s, 15.5, 14.6, r, 16, 5.4 * big_ + .6, a=a - tau / 8 * 7 / F, cols=(SUN, W, W)); p = Pen(); p.oval(15.5, 14.6, r, SUN); p.oval(15.5, 14.6, r - 1.2, W); flat(s, p)
    else: sun(s, 15.5, 14.6, r, 16, 1.6 + 4 * big_, a=a - tau / 8 * 7 / F, cols=(EMBER, AMBER, SUN))
    gap = (3, 2, 1, 0, 0, 0, 0, 0, 1, 2, 4, 7, 11, 9, 7, 5)[f]; hop = (0, 1, 0, 1, 0, 0, 0, 0, 1, 1, 0, 0, 0, 1, 0, 1)[f]; blind = 5 <= f < 13; rows = BLIND if blind else (ADV, ADV2)[f // 2 % 2]
    body = {4: ((.75, -.75), 28.4), 3: ((.4, -.4), 28), 5: ((-1.2, 1.2), 27), 12: ((-1.3, 1.3), 27.4), 13: ((-.9, .9), 27.4), 14: ((-.5, .5), 27.4)}.get(f, ((-1.75, 1.75) if 5 < f < 12 else (-.3, .3), 27.4)); knight(s, 15.5, body[1], arms=body[0], cape=.2, eyes=SUN if hot else None, shut=f in (3, 4))
    lean = {8: -6, 9: -8, 10: -8, 11: -8}.get(f, 0); L = lay(lambda q: px(q.im, rows, 3, 17, RED)); L = turn(L, -lean, 6, 28) if lean else L; Q = L.transpose(Image.FLIP_LEFT_RIGHT); s.paste(L, -gap, -hop); s.paste(Q, gap, -hop)
    return s.done()


def flagpole(s, lift, op, t):                             # op: 0 = rolled round the pole, 1 = open in the wind
    x, y = 13.8, 4.6 + lift; p = Pen(); p.limb([(x, y), (x, 27 + min(0, lift))], (150, 98, 56), 1.5); p.ball(x, y, 1.5, SUN); s.put(p); n = 6; X = x + 1.4; w = 2.6 + 7.6 * op; wave = lambda i: (1.1 * op) * sin(tau * (t * 3 - i / n * .9)) * (i / n) ** .5; drop = 7 + 4 * (1 - op)
    top = [(X + w * i / n, y + .4 + wave(i) + 1.6 * (1 - op) * i / n) for i in range(n + 1)]; low = [(a, b + drop - (1.4 if i in (2, 4) and op > .7 else 0)) for i, (a, b) in enumerate(top)]; hem = [(a, b + drop - 2.4) for a, b in top]
    p = Pen(); p.poly(top + low[::-1], SUN); p.poly(hem + low[::-1], EMBER); s.put(p)
    if op > .8: cx, cy = 20, round(top[3][1] + 2.6); d = ImageDraw.Draw(s.im); d.rectangle((cx - 1, cy - 1, cx + 1, cy + 1), fill=W); d.point([(cx, cy - 2), (cx, cy + 2), (cx - 2, cy), (cx + 2, cy)], fill=W); d.point((cx, cy), fill=AMBER)


def rally(f):                                             # tired allies; the knight lifts the rolled banner and rams it into the ground; it opens; they jump up, swords high; it is rolled in again
    s = M(f, (150, 92, 50)); lift = (8, 8, 7, 3, 0, 1, 0, 0, 0, 0, 0, 0, 0, 2, 5, 7)[f]; op = (0, 0, 0, .1, .25, .5, .8, 1, 1, 1, 1, 1, 1, .7, .35, .1)[f]; flagpole(s, lift, op, (f - 8) / F)
    if f in (5, 6): p = Pen(); ring(p, 14, 26.4, 5 + 6 * (f - 5), 1.2 + .4 * (f - 5), SUN, 1.3); s.put(p)
    for i, (x, c) in enumerate(((15, (96, 140, 190)), (22, (120, 160, 96)))):
        up = 6 + i <= f < 14 + i; jump = {0: 1, 1: 4, 2: 2}.get(f - 6 - i, (0, 2)[(f + i) % 4 == 1]) if up and f < 13 else 0; rows = ALLY if up else BOWED
        col = {**COL, "t": c, "T": lit(c, .5), "K": K, "h": (112, 70, 48) if x > 20 else (72, 48, 52), "S": (232, 182, 146), "s": (196, 140, 112), "k": (40, 26, 40)}; L = lay(lambda q: px(q.im, flip(rows) if i else rows, x, 13 if up else 19, col))
        s.paste(L, 0, -jump + (f in (0, 1, 2, 3, 15) and not up) * (f // 2 % 2)); 
    y = {3: 27, 4: 25.4, 5: 28.2, 6: 27.8}.get(f, 27.4); arm = {0: .9, 1: .9, 2: 1, 3: 1.7, 4: 2.4, 5: 1.1, 14: 1.2, 15: 1}.get(f, 1.5); free = {4: -.2, 5: -1.4, 6: -1.6}.get(f, -2.5 if f in (9, 10, 11) else -.7)
    knight(s, 8, y, arms=(free, arm), cape=.4, t=s.t); return s.done()


def verdict(f):                                           # a foe strolls; the target closes on it; one heavy ray strikes; it runs left and right, but glows and the target stays on it
    s = M(f); dx = (-2, -1, 0, 0, 0, 0, 0, 0, 0, 3, 5, 2, -3, -5, -4, -3)[f]; tx = (0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 4, 3, -1, -4, -4, -3)[f]; R = {1: 19, 2: 16, 3: 13.4, 14: 14.4, 15: 18.4}.get(f, 11.8); mark = f > 0; lock_ = 4 <= f < 14; cx, cy = 15.5 + tx, 17; hop = (0, 1, 0, 0, 0, 0, -2, 0, 0, 2, 0, 2, 2, 0, 1, 0)[f]
    if mark:
        p = Pen()
        for r, c in ((R, EMBER), (R - 1.6, (112, 56, 34)), (R - 3.2, SUN), (R - 4.4, TARGET)): p.oval(cx, cy, r, c)
        if not lock_: p.cut(cx, cy, R - 4.4)
        s.put(p)
        for q in (-1.57, 1.57, 0, 3.14): a = q + (.4 * (4 - f) if f < 4 else 0); p = Pen(); p.line([(cx + sin(a) * (R - 3.4), cy + cos(a) * (R - 3.4)), (cx + sin(a) * (R + .4), cy + cos(a) * (R + .4))], (255, 146, 66), 1.6); s.put(p)
    arms = {4: (1.6, 1.8), 5: (2.4, 2.6), 6: (1.5, 1.7), 9: (2, .2), 10: (.4, 1.8), 11: (2, .2), 12: (.4, 1.8), 13: (2, .2)}.get(f, (-.5, .5)); q = foe(16, 30.6, arms=arms); right = f in (9, 10)
    if right: q = q.transpose(Image.FLIP_LEFT_RIGHT)
    (rim if 6 <= f < 15 else Scene.paste)(s, q, dx, -hop)
    if 5 <= f < 9:
        k = {5: .8, 8: .5}.get(f, 1); e = {5: -5.4, 6: 2.6}.get(f, 0); X = 15.5; p = Pen(); p.poly([(X - 3.1 * k, 3), (X + 3.1 * k, 3), (X + 1.9 * k, 8 + e), (X, 14 + e), (X - 1.9 * k, 8 + e)], SUN); p.poly([(X - 1.7 * k, 3), (X + 1.7 * k, 3), (X + .9 * k, 8 + e), (X, 12.4 + e), (X - .9 * k, 8 + e)], W)
        if f != 5: p.poly([(X - 3.9, 9.4 + e), (X - 1.1, 10.4 + e), (X, 12.8 + e), (X + 1.1, 10.4 + e), (X + 3.9, 9.4 + e), (X + 1.9, 12.8 + e), (X, 14.6 + e), (X - 1.9, 12.8 + e)], SUN)
        s.put(p)
        if f == 6: p = Pen(); burst(p, X, 14.6, 6.4, SUN, 8, .2); s.put(p)
    return s.done()


FOLD, DOWN, LEVEL, UP = (.35, .5, .7), (.3, .72, 1.16), (1.2, 1.7, 2.15), (1.7, 2.3, 2.75)     # wing poses: angles of the three feathers
def diver(s):                                             # the falling body of the approved still
    for sd in (-1, 1):
        for a, ln, c in ((1.3, 9, SHADE), (1.72, 11.4, WHITE), (2.14, 12.4, W)): p = Pen(); feather(p, 16.5 + sd * 2.6, 18, sd * a + .1, ln, 4, c, False); s.put(p)
    p = Pen(); p.line([(18, 20.6), (22.6, 22), (25, 19.4)], SHADE, 2.6); p.line([(24.4, 20), (25.8, 18.2)], SUN, 3); s.put(p)
    p = Pen(); p.poly([(13, 16.6), (20.4, 17), (19.4, 22), (15.4, 21.4)], WHITE); p.poly([(18.4, 17), (20.4, 17), (19.4, 22), (17.4, 21.8)], SHADE); p.line([(15.4, 21), (19.4, 21.6)], SUN, 1.3); s.put(p)
    sword(s, 13.4, 18.4, -.3, .9, True, 11); p = Pen(); p.limb([(19.4, 18), (16.8, 20), (13.8, 18.8)], SHADE, 2); p.limb([(13.6, 17.4), (12.6, 18.2)], WHITE, 2); p.oval(13.4, 18.4, 1.5, AMBER); s.put(p); px(s.im, MINI, 12, 7, COL)


def trail(s, k=1, dy=0):
    for x0, y0, x1, y1, w, c in ((17, 14, 23, 2, 8, EMBER), (9.6, 13, 13.4, 3, 2, AMBER), (12.4, 11, 15.6, 2, 2.2, SUN), (15, 12, 18.6, 2, 2, AMBER), (18, 12, 23, 2, 2.6, SUN), (22, 14, 27.4, 3, 1.6, AMBER)): p = Pen(); p.poly([(x0 - w / 2 * k, y0 + dy), (x1 - .6, y1), (x1 + .6, y1), (x0 + w / 2 * k, y0 + dy)], c); flat(s, p)


def dive(f):                                              # the knight crouches, takes off, hangs before the sun with open wings, tips over and falls on the sword point; the ground breaks; they stand up
    s = M(f); fy = {3: 26, 4: 29, 5: 40, 6: 40, 7: 40}.get(f, 26)
    if f in (4, 5, 6): r = {4: 5, 5: 11.6, 6: 7}[f]; sun(s, 15.5, {4: 7, 5: 13, 6: 6}[f], r, 16, 2.6, cols=(EMBER, AMBER, SUN), outline=False)
    ground(s, fy)
    if 6 <= f < 11:
        hit = f - 8; R = {8: 7.6, 9: 10, 10: 12}.get(f)
        if R: p = Pen(); ring(p, 12, 26, R, 1.8, SUN, 1.2); flat(s, p)
        trail(s, {6: .7, 10: .4}.get(f, 1), {6: -4, 7: -3}.get(f, 0)); s.paste(lay(diver), {6: 2, 7: 1}.get(f, 0), {6: -3, 7: -2, 9: 1, 10: 1}.get(f, 0))
        if f == 7: p = Pen(); [p.line([(x, y), (x + 1, y - 4)], CREAM, .9) for x, y in ((6, 26), (9, 13), (25, 27))]; flat(s, p)
        if f == 9: p = Pen(); burst(p, 9.4, 25, 5, SUN, 8, .3); s.put(p)
        if hit >= 0: p = Pen(); v = (.35, .5, .75)[hit]; [p.box(x + vx * v, 26 - h * sin(pi * v), 1.9, 1.9, ROCK, .9) for x, vx, h in ((8, -7, 6), (19, 5, 3), (13, 14, 9))]; s.put(p)
    else:
        X = 15.5; y, k, pose, legs, arm, hold = {0: (27.4, .5, FOLD, (-.12, .12), .5, .2), 1: (28.6, .8, LEVEL, (-.8, .8), .4, .5), 2: (29.6, 1, UP, (-1, 1), .4, .7), 3: (25.4, 1, DOWN, (-.1, .1), .2, .2), 4: (24.4, 1, LEVEL, (-.3, .1), .2, .2), 5: (23.6, 1, UP, (-.5, .2), 1.9, 3.0),
                                             11: (29.4, 1, UP, (-.9, .9), .3, 0), 12: (28.4, 1, LEVEL, (-.6, .6), .4, 0), 13: (27.6, .9, DOWN, (-.3, .3), .5, .1), 14: (27.4, .7, FOLD, (-.12, .12), .5, .2), 15: (27.4, .5, FOLD, (-.12, .12), .5, .2)}[f]
        for sd in (-1, 1):
            for a, ln, c in zip(pose, (7, 9.6, 12.6), (SHADE, WHITE, W)): p = Pen(); feather(p, X + sd * 3, y - 8, sd * a, ln * k, 4.4, c, False, c == W); s.put(p)
        if f == 3: p = Pen(); [dust(p, x, fy + .4, .1 + .3 * (f - 3), (226, 180, 124), 3) for x in (8, 23)]; s.put(p)
        knight(s, X, y, arms=(-.5, arm), legs=legs, hold=hold, cape=.3, t=s.t, front=f == 5, glow=f == 5)
    if f in (8, 9, 10, 11, 12): d = ImageDraw.Draw(s.im); [d.line(q, fill=K) for q in (((16, 27), (19, 28)), ((6, 27), (4, 28)), ((22, 27), (24, 27)))[:3 if f > 8 else 2]]
    return s.done()


def daybreak(f):                                          # the knight gathers light and lifts it; it opens into a dome of sunrise; the foes that walked up are held, burn at every pulse and go down; the dome sinks
    s = M(f); cx, cy = 15.5, 20; k = (0, 0, 0, 0, .4, .8, 1, 1, 1, 1, 1, 1, .86, .68, .48, .24)[f]; pulse = {8: .25, 9: .6, 10: 1, 11: .3, 12: .7}.get(f); full = 6 <= f < 12
    if full:
        p = Pen(); o = (0, 0, .6, 1.2, 0, .6)[f - 6]
        for i in range(7): a = (i - 3) * .42; p.poly([(cx + sin(a - .08) * (12 + o), cy - cos(a - .08) * (12 + o)), (cx + sin(a) * (18 + o), cy - cos(a) * (18 + o)), (cx + sin(a + .08) * (12 + o), cy - cos(a + .08) * (12 + o))], CREAM)
        s.put(p, False)
    if k:
        p = Pen(); [p.oval(cx, cy, r * k, c) for r, c in ((12.8, EMBER), (10.9, (255, 146, 66)), (8.8, SUN), (6.6, CREAM), (4.4, W))]
        if pulse and k == 1: r = 5 + 7.4 * pulse; q = [(cx + r * cos(pi * i / 24), cy - r * sin(pi * i / 24)) for i in range(25)]; p.line(q, W, 1.5)
        s.put(p)
    land = mix((70, 36, 36), (120, 62, 40), k); p = Pen(); p.rect(0, 20, 32, 32, land); s.put(p); d = ImageDraw.Draw(s.im); d.line((3, 20, 28, 20), fill=mix((150, 84, 48), CREAM, k)); d.line((3, 21, 28, 21), fill=mix(land, AMBER, k)); w = 13 * k
    if k: d.line((max(3, cx - w), 23, min(28, cx + w), 23), fill=(200, 116, 54))
    y, arm = {0: (32.4, .3), 1: (33, .3), 2: (33.6, .4), 3: (32, 2.5), 4: (31, 2.7), 5: (31.4, 2.1), 6: (31.8, 1.7), 9: (32, 1.5), 12: (32.4, 1), 13: (32.4, .8), 14: (32.4, .5), 15: (32.4, .3)}.get(f, (32.4, 1.2)); knight(s, cx, y, arms=(-arm, arm), cape=.3, t=s.t)
    if f in (1, 2, 3, 4): ox, oy, r = {1: (cx, 26.4, 1.9), 2: (cx, 26.6, 2.8), 3: (cx, 9.4, 3.2), 4: (cx, 8.6, 4.4)}[f]; sun(s, ox, oy, r, 12, 2, a=.3 * f)     # the light, gathered and lifted
    out = (3, 2, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 6, 5)[f]; hop = (0, 1, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, -2, -4, 0, 1)[f]
    for i in (0, 1):
        X = 24 + out if i else 3 - out; px(s.im, flip(TINY) if i else TINY, X, 22 - hop, RED)
        if 8 <= f < 14: p = Pen(); tongue(p, X + 2.6, 22.6 - min(0, hop), 5.4 + (f % 2), 4, f / 4 + i / 2); s.put(p)
    return s.done()


ICONS = [("dawn_sunlance_volley", "Sunlance Volley", "Three lances of light grow out of the halo. The knight throws them left, right and up, and each one finds a foe.", lances, 3),
         ("dawn_radiant_smite", "Radiant Smite", "A ring marks the foe, a pillar of sunlight slams down, and the foe is flung up, tumbles and lands flat.", smite, 8),
         ("dawn_solar_flare", "Solar Flare", "Two foes close in. The halo bursts white; they cover their eyes and are pushed out of the picture.", flare, 7),
         ("dawn_rally_of_dawn", "Rally of Dawn", "The knight rams the banner into the ground, it opens, and two tired allies jump up with their swords high.", rally, 8),
         ("dawn_lightbringers_verdict", "Lightbringer's Verdict", "The target closes on a foe and one heavy ray strikes. It runs, but it glows and the target stays on it.", verdict, 7),
         ("dawn_morning_star_dive", "Morning Star Dive", "The knight takes off, hangs before the sun and falls on the point of the sword. The ground breaks.", dive, 8),
         ("dawn_eternal_daybreak", "Eternal Daybreak", "The knight lifts a ball of light and it opens into a dome of sunrise. Foes inside are held and burn at every pulse.", daybreak, 7)]
if __name__ == "__main__":
    out = os.environ.get("ICON_OUT", HERE); done = []
    for sid, name, line, fn, still in ICONS:
        if sys.argv[1:] and sid not in sys.argv[1:]: continue
        fr = save(out, sid, "Unique", fn); done.append((sid, name, "Unique", line, fr)); print(sid, f"still {still}, {moves(fr):.0%} moves")
    if len(done) == len(ICONS): sheet(done, os.path.join(out, "sheet"), "Dawnbreaker Knight: moving attack icons (scripted pixel art, preview only)", old=os.path.join(HERE, "..", "..", "dawnbreaker"), steps=(1, 5, 8, 11))

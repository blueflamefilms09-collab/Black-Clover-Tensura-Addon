"""Mistwalker Ranger icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
Frame 6 of every moving icon is its still picture."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
import icon_kit
from icon_kit import *
RIM, STRAW, CLOAK, REED, WATER, SILVER, SKIN, NIGHT = (159, 185, 207), (196, 154, 92), (78, 100, 138), (122, 150, 82), (120, 176, 214), (232, 240, 248), (226, 176, 144), (34, 40, 66)
FOG, WOOD = (186, 200, 210), (138, 86, 54)
icon_kit.HEADS["mist"] = ["...DDDDDDD..", "..DHHHHHHD..", ".DHHHHHHHHD.", ".HHHSHHSHHD.", ".HHSSSSSSHD.", ".HSWBSSSWBH.", ".HSWBSSSWBH.", ".HCCCCCCCcH.", ".HlCCCCCCcH.", "..CCCCCCcc..", "...CCCCcc..."]
MIST = Look(skin=SKIN, hair=NIGHT, eye=(50, 110, 210), top=CLOAK, leg=(52, 58, 84), trim=STRAW, boot=(92, 62, 46), front="mist")


def scene(kind, f=0, inner=(84, 106, 116), outer=(26, 36, 50), mid=(16, 13), rain=1):    # a grey-green rainy morning
    s = Scene(kind, RIM, f); q = s.im.load(); r = random.Random(4)
    for y in range(32):
        for x in range(32): q[x, y] = mix(inner, outer, hypot(x + .5 - mid[0], y + .5 - mid[1]) // 2 * 2 / 18) + (255,)
    for _ in range(9 * rain):
        x, y = r.randrange(4, 30), r.randrange(0, 24)
        for k in range(3): X, Y = x - k // 2, 4 + (y + f * 3 + k) % 24; q[X, Y] = mix(q[X, Y][:3], (170, 196, 214), .4) + (255,)
    return s
def finish(s):                                           # a drop of silver between two reed blades in each corner
    im = s.done(); d = ImageDraw.Draw(im)
    for sx in (0, 1):
        for sy in (0, 1): [d.point((31 - a if sx else a, 31 - b if sy else b), fill=c) for a, b, c in ((1, 1, W), (2, 1, SILVER), (1, 2, SILVER), (3, 1, REED), (4, 1, REED), (1, 3, REED), (1, 4, REED), (2, 2, WATER))]
    return im
def hat(s, x, y, w=13, h=8, tilt=0, back=False):         # the wide straw hat: middle of the brim at (x, y), half width w
    a = tilt; P = lambda u, v: (x + u * cos(a) - v * sin(a), y + u * sin(a) + v * cos(a)); p = Pen(); D = dim(STRAW, .5)
    p.poly([P(-w, 0), P(-w * .5, 1.6), P(0, 2.2), P(w * .5, 1.6), P(w, 0), P(w * .5, -h * .5), P(0, -h * .6), P(-w * .5, -h * .5)], (72, 46, 36)); p.poly([P(-w, 0), P(-w * .42, -h * .56), P(-w * .13, -h), P(w * .13, -h), P(w * .42, -h * .56), P(w, 0), P(w * .5, .9), P(0, 1.3), P(-w * .5, .9)], STRAW)
    p.poly([P(w * .1, -h), P(w * .42, -h * .56), P(w, 0), P(w * .5, .9), P(w * .3, 1.1)], dim(STRAW, .28)); p.poly([P(-w * .7, -h * .26), P(-w * .4, -h * .56), P(-w * .12, -h * .95), P(-w * .14, -h * .3)], lit(STRAW, .4))
    for k in (.36, .72): p.line([P(-w * k, -h * (1 - k) * 1.0 + .5), P(0, -h * (1 - k) + 1.6 * k + .5), P(w * k, -h * (1 - k) * 1.0 + .5)], D, .9)
    p.rect(*P(-1.6, -h - 1.2), *[v + o for v, o in zip(P(-1.6, -h - 1.2), (3.2, 1.7))], (214, 206, 190)); s.put(p)
def puffs(p, pts, c=FOG, k=1):                           # one bank of fog: shadow, body, light; nothing hard inside
    [p.oval(x, y, r * k, mix(c, (84, 104, 122), .55), r * k * .66) for x, y, r in pts]; [p.oval(x - .3, y - .9, r * k * .88, c, r * k * .5) for x, y, r in pts]; [p.oval(x - r * .25, y - r * .36, r * k * .5, lit(c, .55), r * k * .2) for x, y, r in pts]
def veil(s, pts, alpha, c=FOG): p = Pen(); puffs(p, pts, c); s.paste(shrink(p.im, False), alpha=alpha)
def ripple(s, x, y, r, c=SILVER, w=1.1, ry=.32): p = Pen(); ring(p, x, y, r, r * ry, c, w); s.put(p, False)
def drop(s, x, y, r, st=0, a=0):                         # a heavy drop that mirrors the sky; st 0..1 stretches it into a bolt along a
    if st < .3:
        p = Pen(); k = 1 + st; p.poly([(x - r * .82, y - r * .3), (x, y - r * 1.9 * k), (x + r * .82, y - r * .3)], WATER); p.oval(x, y + r * .1, r, dim(WATER, .35)); p.oval(x - .3, y - .1, r * .84, WATER); p.oval(x, y + r * .42, r * .62, (92, 130, 120), r * .34); p.oval(x - r * .3, y - r * .34, r * .36, W); s.put(p); return
    dx, dy = sin(a), cos(a); at = lambda v, u=0: (x + (dx * v + dy * u) * r, y + (dy * v - dx * u) * r); p = Pen(); L = 1 + 1.4 * st; p.poly([at(L), at(L - 1.1, .52), at(L - .7, .2), at(-L, .14), at(-L, -.14), at(L - .7, -.2), at(L - 1.1, -.52)], WATER); p.poly([at(L), at(L - 1.1, -.52), at(L - .7, -.1), at(-L * .6, -.1), at(L - .5, .05)], W); s.put(p)
def bolt_(s, x, y, ln=15, k=1):                          # crossbow bolt, point at (x, y), flies right
    p = Pen(); p.line([(x - ln, y), (x - 4 * k, y)], WOOD, 1.6 * k); p.poly([(x, y), (x - 5.6 * k, y - 2.7 * k), (x - 4.2 * k, y)], W); p.poly([(x, y), (x - 5.6 * k, y + 2.7 * k), (x - 4.2 * k, y)], (150, 170, 194)); p.poly([(x - ln + 4, y), (x - ln + 2, y - 2.2 * k), (x - ln - 2, y - 2.2 * k), (x - ln, y)], RIM); p.poly([(x - ln + 4, y), (x - ln + 2, y + 2.2 * k), (x - ln - 2, y + 2.2 * k), (x - ln, y)], CLOAK); s.put(p)


# ---------------------------------------------------------------- Extra: still
def rain_bolt(f):                                        # the crossbow from above at the left edge, its bolt gone off with a thick twisted skin of water behind it
    s = scene("Extra", mid=(20, 14)); Y = 14.6; p = Pen(); p.line([(9.6, 4.6), (6.4, 8), (6, Y), (6.4, 21), (9.6, 24.6)], dim((176, 188, 206), .4), 3); p.line([(9.4, 4.6), (6.2, 8), (5.8, Y), (6.2, 21), (9.4, 24.6)], (196, 208, 224), 1.6); p.rect(0, Y - 2.2, 8.4, Y + 2.2, WOOD); p.rect(0, Y - 2.2, 8.4, Y - 1, lit(WOOD, .4)); p.line([(9.6, 4.6), (10.6, Y), (9.6, 24.6)], SILVER, .8); s.put(p)
    X = lambda u: 10.6 + 13 * u; p = Pen(); up = [(X(i / 24), Y - 5.6 * sin(pi * (.12 + .78 * i / 24)) ** .7) for i in range(25)]; lo = [(X(i / 24), Y + 5.6 * sin(pi * (.12 + .78 * i / 24)) ** .7) for i in range(25)]; p.poly(up + lo[::-1], dim(WATER, .2))
    for i in range(3): a = X(-.04 + i * .34); p.poly([(a, Y + 6), (a + 2, Y + 6), (a + 5, Y - 6), (a + 3, Y - 6)], (196, 234, 252))
    m = Pen(); m.poly(up + lo[::-1], W); p.im.putalpha(ImageChops.multiply(p.im.split()[3], m.im.split()[3])); s.put(p); p = Pen(); p.line([(11, Y), (22, Y)], WOOD, 1.8); p.poly([(28.4, Y), (20.6, Y - 3.8), (22.4, Y)], W); p.poly([(28.4, Y), (20.6, Y + 3.8), (22.4, Y)], (150, 170, 194)); s.put(p)
    for x, y, r in ((13.4, 24.6, 1.6), (19, 26, 1.9), (24, 23.6, 1.3)): p = Pen(); p.poly([(x - r * .7, y), (x, y - r * 2), (x + r * .7, y)], WATER); p.oval(x, y + .2, r, WATER); p.oval(x - .4, y - .2, r * .4, W); s.put(p)
    return finish(s)


# ---------------------------------------------------------------- Unique row: 16 frames
def where_fog_goes(f):                                   # fog rolls past the wide hat; it opens and two quiet eyes look at us over the cloth (3-10), then the fog takes them again
    s = scene("Unique", f, rain=2); o = ease(span(f, .4, 4.4)) * (1 - ease(span(f, 9.6, 14.6))); b = 1 if f in (9, 10, 11, 12) else 0; w = lambda i: .6 * sin(tau * (s.t + i * .17))
    p = Pen(); p.poly([(8, 22), (24, 22), (29, 33), (3, 33)], CLOAK); s.put(p); p = Pen()
    for i, x in enumerate((4, 7.4, 10.8, 21, 24.4, 27.8)): p.poly([(x - 1 + (16 - x) * .3, 21), (x + 2 + (16 - x) * .3, 21), (x + 1.7 + w(i), 30), (x + w(i) - .4, 32), (x - 1.8 + w(i), 29)], (dim(CLOAK, .3), CLOAK, lit(CLOAK, .16))[i % 3])
    s.put(p); p = Pen(); p.rect(8.6, 9, 11, 22.4, NIGHT); p.rect(21, 9, 23.4, 22.4, NIGHT); s.put(p)
    look = f in (6, 7); shut = f == 9; E = "SKKSSSSKKSSs" if shut else None; px(s.im, ["HHHHHHHHHHHh", "HSHHSSSHHSHh", "SKKKSSSSKKKs", E or "SWBBSSSSWBBs" if not look else "SBBWSSSSBBWs", "SKKKSSSSKKKs" if shut else "SWBBSSSSWBBs" if not look else "SBBWSSSSBBWs", "SSSSSSSSSSSs", "cCCCCCCCCCcc", "lCCCCCCCCCcc", "CClCCCCCcccc", ".CCCCCCCCcc."], 10, 11 + b, {"H": NIGHT, "h": dim(NIGHT), "S": SKIN, "s": dim(SKIN, .3), "K": (28, 26, 44), "W": W, "B": (56, 126, 226), "C": (58, 76, 108), "c": (40, 52, 80), "l": (104, 128, 164)})
    px(s.im, [".WW.", "WLSW", "WSDW", ".WW.", ".T..", ".T.."], 20, 21 + b, {"W": SILVER, "L": W, "S": RIM, "D": CLOAK, "T": STRAW}); hat(s, 16, 11 + b, 14, 7)
    for i, (y, r, sp) in enumerate(((26, 6, 1), (18, 6, -1), (13, 5.4, 1))):       # banks: thick when closed, thin and low when open
        a = max(0, 1 - o * (1.15 if i else .55)); u = s.t * sp
        if a > .05: veil(s, [((k * 8 + u * 40) % 40 - 4, y + (0, 1.4, -1, .8, -1.6)[k] + 3 * o * (i == 0), r * (1.15, 1, 1.25, .95, 1.1)[k]) for k in range(5)], min(1, a * 1.1))
    return finish(s)


# ---------------------------------------------------------------- the six attacks of the wheel: 16 frames
def fog_bank(f):                                         # a great bank rolls in from the sides (0-4), only the foe's lost eyes and two dim lights are left in it (5-10), it draws off
    s = scene("Unique", f, (66, 88, 100), rain=0); g = ease(span(f, -1, 4.6)) * (1 - ease(span(f, 11, 15.6))); dx = round(2 * sin(tau * s.t * 2)); im = foe(16 + dx, 27, arms=(1.8, 1.9) if f % 4 < 2 else (1.2, 1.4))
    s.paste(tint(im, (84, 100, 114), .55 * g)); off = 24 * (1 - g); t = s.t * tau
    bank = lambda sx, y0, n, r, ph: [(16 + sx * (2 + i * 4 + off) + 1.4 * sin(t + i + ph), y0 + 2.2 * sin(i * 2.2 + ph) + .8 * cos(t + i), r) for i in range(n)]
    p = Pen(); puffs(p, bank(-1, 21, 5, 6, 0) + bank(1, 23, 5, 6, 2)); s.paste(shrink(p.im), alpha=.92); p = Pen(); puffs(p, bank(-1, 8, 4, 6, 4) + bank(1, 6.4, 4, 6, 1), mix(FOG, (120, 140, 156), .4)); s.paste(shrink(p.im), alpha=.92)
    if g > .5:
        q = shrink(Pen().im); d = ImageDraw.Draw(s.im); [(d.rectangle((16 + dx + x, 11, 16 + dx + x + 2, 13), fill=K), d.rectangle((16 + dx + x, 12, 16 + dx + x + 1, 13) if f % 8 != 5 else (16 + dx + x, 13, 16 + dx + x + 1, 13), fill=(255, 214, 90))) for x in (-5, 2)]
        for x, y, ph in ((7, 22, 0), (25, 18, 2)): X, Y = round(x + 2.4 * sin(t + ph)), round(y + 1.4 * cos(t * 2 + ph)); s.e.ellipse((X - 2, Y - 2, X + 2, Y + 2), fill=(60, 44, 14)); s.e.rectangle((X, Y, X + 1, Y + 1), fill=(120, 96, 50))
    return finish(s)


def curtain_of_rain(f):                                  # a round curtain of rain comes down off the brim (0-3), rings run out on the ground, they stand dry behind it (4-10), it parts and falls (11-14)
    s = scene("Unique", f, (70, 96, 112), (18, 28, 46), rain=0); g = ease(span(f, -1, 3.6)); part = ease(span(f, 10.6, 14.6)); Y = 27; p = Pen(); p.rect(0, 24.6, 32, 32, (58, 82, 94)); s.put(p, False)
    for i in range(3): u = (s.t * 2 + i / 3) % 1; ripple(s, 16, Y - 1, 4 + 11 * u, mix(SILVER, (58, 82, 94), u), 1.1, .26)
    def streaks(back):
        d = ImageDraw.Draw(s.im)
        for i in range(12):
            a = pi * (i + .5) / 12; x = 16 - cos(a) * 11.6; x += (1 if x > 16 else -1) * 7 * part * abs(cos(a)) + (0 if back else .4); y0 = 9.6 - 1.6 * sin(a) * (1 if back else -1); y1 = Y - 1.4 + 2.2 * sin(a) * (-1 if back else 1); y1 = y0 + (y1 - y0) * g; top = y0 + (y1 - y0) * part ** 1.6
            if not back and 5 <= i <= 6: continue            # the gap that shows the face
            for y in range(round(top), round(y1)): k = (y - f * 3 + i * 5) % 8; c = W if k < 2 and not back else (150, 206, 236) if k < 6 else (92, 146, 190); back and k >= 5 or d.point((round(x), y), fill=dim(c, .45) if back else c)
    streaks(True); body, _ = figure(MIST, 16, 28.6, s.t, arms=(-.5, .5), legs=(-.2, .2), shut=f in (8, 9), front=(0, 1)); s.paste(body); p = Pen(); [p.poly([(16 + x, 19), (16 + x + 2.6, 19), (16 + x * 1.25 + 1.8, 27), (16 + x * 1.25 + .4, 27)], c) for x, c in ((-6, dim(CLOAK, .2)), (-3.4, CLOAK), (1.6, CLOAK), (4, dim(CLOAK, .3)))]; s.put(p)
    hat(s, 16, 11, 13, 6.6); streaks(False)
    if g > .9 and part < .5: d = ImageDraw.Draw(s.im); [d.point((x + (f + x) % 2, 27 - (f + x) % 3 % 2), fill=W) for x in (5, 9, 13, 18, 22, 26)]
    return finish(s)


def cattail(p, x, y, h, bend=0, k=1):
    q = [(x + bend * (i / 6) ** 2, y - h * i / 6) for i in range(7)]; p.line(q, dim(REED, .2), 1.3 * k); a, b = q[-2], q[-1]; p.line([(a[0], a[1] + 1.4), b], (112, 62, 40), 3 * k); p.line([(a[0] - .5, a[1] + 1), (b[0] - .5, b[1])], (178, 110, 66), 1.1 * k); p.line([b, (b[0] + bend * .1, b[1] - 2.2)], REED, .9 * k)
def reed_step(f):                                        # a sandalled foot comes down on the water (0-3), rings spread and cattails shoot up on both sides (4-6), bend in the wind of the run (7-10), sink
    s = scene("Unique", f, (96, 120, 124), rain=1); p = Pen(); p.rect(0, 22, 32, 32, (48, 88, 108)); p.rect(0, 22, 32, 23, (150, 190, 204)); s.put(p, False); d = ImageDraw.Draw(s.im); [d.line((x, y, x + 4, y), fill=(86, 134, 152)) for x, y in ((4 + f % 3, 25), (22 - f % 3, 27), (11, 28))]
    g = ease(span(f, 2.6, 5.6)) * (1 - ease(span(f, 11.4, 15.6))); g = max(g, .3); wind = {6: 1, 7: 4, 8: 6, 9: 5, 10: 3, 11: 1.4}.get(f, 0); fy, fx, tilt = ((8, -3, .3), (13, -1, .2), (18, 0, .1), (23, 0, 0), (23.4, 0, 0), (23.4, 0, 0), (23.2, 0, -.05), (21, 2, -.3), (16, 6, -.5), (9, 11, -.6), (0, 17, -.6), (-8, 24, 0), (-14, -10, 0), (-10, -8, .3), (-3, -6, .3), (3, -4, .3))[f]
    if f >= 3:
        for i in range(3):
            u = (f - 3 - i * 1.6) / 8
            if 0 < u < 1: ripple(s, 16, 24.6, 4 + 12 * u, mix(W, (48, 88, 108), u), 1.4)
    if g > .06: p = Pen(); [cattail(p, x, 27, h * g, wind * (.6 + .1 * (i % 3)), k) for i, (x, h, k) in enumerate(((5.6, 20, 1), (25, 21, 1), (9, 13, .8)))]; [p.poly([(x - 1, 27), (x + v * .5 + wind * .3, 27 - h * g * .6), (x + v + wind * .8, 27 - h * g), (x + 1.2, 27)], REED if v < 0 else lit(REED, .3)) for x, v, h in ((7, -3.6, 15), (26.4, 2, 16), (23.4, -2, 13), (4, 2.6, 12))]; s.put(p)
    R = lambda x, y: (15 + fx + x * cos(tilt) + y * sin(tilt), fy - x * sin(tilt) + y * cos(tilt)); p = Pen(); p.poly([R(-4.4, -30), R(3.4, -30), R(2.4, -5), R(-3, -5)], (60, 68, 98)); [p.poly([R(-4 + .1 * i, -7 - i * 4), R(3 - .0 * i, -8.4 - i * 4), R(3, -6.8 - i * 4), R(-4 + .1 * i, -5.4 - i * 4)], STRAW) for i in range(5)]; s.put(p)
    p = Pen(); p.poly([R(-3.6, -5.4), R(2.4, -5.6), R(4.4, -3.2), R(8.4, -2), R(9, 0), R(-4, 0)], SKIN); p.poly([R(-3.8, -1.4), R(9, -1), R(9, 0), R(-4, 0)], dim(SKIN, .25)); p.poly([R(-4.4, -.2), R(9.8, -.2), R(9.8, 1.6), R(-4.4, 1.6)], WOOD); p.line([R(1, -5), R(6, -.4)], (72, 44, 36), 1.3); p.line([R(-2.6, -.4), R(1.6, -4.8)], (72, 44, 36), 1.2); s.put(p)
    if f in (3, 4, 5): p = Pen(); u = (f - 2) / 4; [p.poly([(16 + sx * (7 + 3 * u) - 1, 24), (16 + sx * (10 + 5 * u), 24 - 9 * sin(pi * u)), (16 + sx * (7 + 3 * u) + 1.4, 24)], SILVER) for sx in (-1, 1)]; [p.oval(16 + v * (1 + u), 23 - 9 * sin(pi * u) + abs(v) * .3, 1, W) for v in (-9, 10, 6, -5)]; s.put(p)
    return finish(s)


def three_drops(f):                                      # three heavy drops swell (13-2), tremble and mirror the sky (3-6), stretch into bolts and fly (7-9), a ripple is left standing in the air for each
    s = scene("Unique", f, (90, 112, 128)); spots = ((10.4, 20.4, 6), (22.6, 21, 4.8), (17.6, 9.6, 4.2))
    for i, (x, y, r) in enumerate(spots):
        t0 = 7 + i * .9; u = f - t0
        if u >= 0 and f < 14: p = Pen(); q = min(1, (u + 1) / 3); [p.line([(x + rr * .42 * cos(tau * j / 24), y + rr * sin(tau * j / 24)) for j in range(25)], mix(c, (70, 92, 108), span(f, 10, 14)), 1.4) for rr, c in ((r * (.7 + .7 * q), SILVER), (r * (.3 + .5 * q), WATER))]; s.put(p, False)
        if u < 0: g = min(1, .45 + .1 * f) if f < 6 else 1; j = (.7 if (f + i) % 2 else -.7) if 4 <= f <= 6 else 0; drop(s, x + j, y - (1 - g) * 3, r * g)
        elif u < 4: drop(s, x + 3.4 * u * u + 1.6 * u, y - .3 * u, r * (.95 - .08 * u), min(1, .75 + u * .2), pi / 2)
        if f >= 12: g = (.12, .2, .3, .38)[f - 12]; f >= 13 and drop(s, x, y - (1 - g) * 3, r * g + .6)
    return finish(s)


def heron(f):                                            # a grey heron of mist stands up out of a pool (0-3), looks (4-7), stabs down once (8-9), a crown of water, it opens its wings and dissolves upward (11-14)
    s = scene("Unique", f, (74, 98, 104), (22, 32, 44)); GR, BL, PA = (150, 166, 184), (46, 58, 86), (226, 234, 240); g = (.25, .55, .85, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, .0, .14)[f]; al = {12: .8, 13: .5}.get(f, 1); up = {11: 1, 12: 4, 13: 8}.get(f, 0); dy = 24 * (1 - g) - up
    p = Pen(); p.rect(0, 25, 32, 32, (44, 80, 96)); p.rect(0, 25, 32, 25.8, (140, 180, 194)); s.put(p, False)
    for i in range(2): u = (s.t * 2 + i / 2) % 1; ripple(s, 13, 26.6, 3 + 9 * u, mix(SILVER, (44, 80, 96), u), 1.1, .25)
    lay = Scene("Unique", RIM); lay.im = Image.new("RGBA", (32, 32)); o = lambda pts: [(x, y + dy) for x, y in pts]; wing = f in (10, 11, 12, 13)
    if g:
        p = Pen(); [p.line(o(q), (196, 150, 84) if i else (150, 108, 66), 1.2) for i, q in enumerate(([(11, 19), (12, 22.4), (11, 28)], [(13.6, 19), (14.8, 22.4), (14, 28)]))]; lay.put(p)
        if wing: p = Pen(); k = (0, 1, 1.2, 1.2)[f - 10]; [p.poly(o([(11, 14), (3 - i, 5 + i * 3.4 - 2 * k), (5 + i, 9 + i * 3.4), (11, 18)]), c) for i, c in enumerate((BL, dim(GR, .2), GR))]; [p.poly(o([(14, 13), (20 + 2 * i, 3 + i * 3.4 - 2 * k), (21 + i, 7 + i * 3.4), (15, 17)]), c) for i, c in enumerate((BL, dim(GR, .2), GR))]; lay.put(p)
        neck, hd, ba = {8: ([(15, 14), (18.4, 14), (20.6, 16.6)], (21.4, 18), -.9), 9: ([(15, 14.4), (18.4, 16), (20, 20)], (20.8, 21.4), -1.1), 10: ([(15, 14), (18, 13), (19.4, 15)], (20.6, 15.6), -.7)}.get(f, ([(14.6, 14.4), (18, 13), (17.6, 9.6), (15, 8), (16, 5.4)], (17.6, 5.8), (.12 if f % 8 < 6 else -.15)) if f != 7 else ([(14, 14), (16, 12), (13, 9), (12, 6.4)], (13.6, 5.4), .1))
        p = Pen(); p.poly(o([(5, 21), (8, 14.6), (12.6, 12.4), (16.4, 13.6), (16.4, 17.4), (12.6, 20), (8.4, 20)]), GR); p.poly(o([(4, 22), (8, 16.6), (13.4, 15.6), (13, 18.6), (8.4, 20)]), BL); p.poly(o([(8.4, 14.6), (12.6, 12.6), (16, 13.6), (13, 14.8)]), PA); lay.put(p)
        p = Pen(); p.line(o(neck), dim(PA, .3), 3); p.line(o(neck), PA, 1.8); lay.put(p); p = Pen(); hx, hy = hd[0], hd[1] + dy; c, d_ = cos(ba), -sin(ba); H = lambda u, v: (hx + u * c - v * d_, hy + u * d_ + v * c); p.poly([H(-1, -2), H(-6.4, -2.6), H(-6, -1.4), H(-1, .2)], BL); p.oval(hx, hy, 2.3, PA, 2); p.poly([H(-2, -1.9), H(1.6, -1.6), H(.6, -.4), H(-2, -.6)], BL); p.poly([H(1.4, -1.3), H(10.4, .4), H(1.4, 1.5)], (244, 180, 70)); p.poly([H(1.4, .4), H(10.4, .4), H(1.4, 1.5)], (190, 116, 48)); lay.put(p); X, Y = H(.7, -.4); lay.im.putpixel((max(0, min(31, round(X - .5))), max(0, min(31, round(Y - .5)))), (30, 24, 40, 255))
        m = lay.im.copy()
        if g < 1: ImageDraw.Draw(m).rectangle((0, 26, 31, 31), fill=(0, 0, 0, 0))
        s.paste(tint(m, SILVER, .35) if al < 1 else m, alpha=al)
    if f < 3 or f >= 13: veil(s, [(5 + i * 5, 24 - (i % 2) * 2, 4.4) for i in range(5)], .7)
    if f in (9, 10, 11):
        u = (f - 8) / 4; X = 24.6; p = Pen(); [p.poly([(X + v * (1 + u) - 1.2, 27), (X + v * (1.4 + 1.2 * u), 27 - (11 - abs(v)) * sin(pi * u)), (X + v * (1 + u) + 1.2, 27)], c) for v, c in ((-5, WATER), (-2.4, SILVER), (.4, W), (3, SILVER))]; s.put(p)
    return finish(s)


def fogline_shot(f):                                     # all fog is drawn into one line at eye height (0-4), one silver bolt goes through it (5-7), the line splits open like a cut in the weather and rain falls out of it (7-11), it closes
    s = scene("Unique", f, (40, 56, 74), (16, 24, 38), rain=0); Y = 13.6; g = ease(span(f, -1, 4)); t = tau * s.t; o = ease(span(f, 4.4, 7.4)) * (1 - ease(span(f, 11, 15)))
    th = 9 - 5.4 * g if f < 11 else 3.6 + 5.4 * span(f, 11, 16)
    p = Pen(); puffs(p, [(x + 1.4 * sin(t + x), Y - 4.6 * o - .5 * th * (i % 2) + .4 * cos(t + x * 2), th) for i, x in enumerate(range(0, 34, 4))]); puffs(p, [(x + 1.4 * sin(t + x + 2), Y + 4.6 * o + .5 * th * (i % 2) + .4 * cos(t + x), th) for i, x in enumerate(range(2, 36, 4))], mix(FOG, (120, 146, 164), .35)); s.put(p)
    if o > .15:                                          # the cut: a bright lens-shaped slit, darkness inside, rain out of it
        top = [(1 + 30 * i / 12, Y - 5.4 * o * sin(pi * i / 12) ** .6) for i in range(13)]; bot = [(1 + 30 * i / 12, Y + 5.4 * o * sin(pi * i / 12) ** .6) for i in range(13)]; p = Pen(); p.poly(top + bot[::-1], W); q = lambda e: [(16 + (x - 16) * .93, Y + (y - Y) * .7) for x, y in e]; p.poly(q(top) + q(bot)[::-1], (18, 40, 78)); s.put(p)
        d = ImageDraw.Draw(s.im); r = random.Random(3)
        for i in range(17): x, v = r.randrange(4, 28), r.randrange(24); y = round(Y) + (v + f * 4) % 24; y < Y + 16 * o + 2 and d.line((x, y, x, y + 2), fill=(150, 206, 240) if i % 3 else W)
    if f <= 5:                                           # sight ring at the muzzle
        p = Pen(); R = 8 * (.6 + .4 * g); q = [(9.6 + sin(tau * i / 24) * R, Y - cos(tau * i / 24) * R) for i in range(25)]; p.line(q, SILVER, 1.5); a0 = t * 2
        for i in range(4): a = a0 + tau * i / 4; p.line([(9.6 + sin(a) * R * .72, Y - cos(a) * R * .72), (9.6 + sin(a) * R * 1.3, Y - cos(a) * R * 1.3)], (120, 220, 255), 1.4)
        s.put(p)
    if 1 <= f <= 7:
        x = (0, 13, 14, 14.6, 13, 20, 27.6, 40)[f]; bolt_(s, x, Y, 13, 1.5)
        if f in (5, 6, 7): p = Pen(); p.poly([(0, Y - 1), (x - 11, Y - .8), (x - 11, Y + .8), (0, Y + 1)], (120, 220, 255)); s.put(p)
    return finish(s)


ICONS = [("mistwalker_rain_bolt", "Rain-Soaked Bolt", "Extra", "A crossbow bolt with a thick twisted skin of water behind it.", rain_bolt),
         ("mistwalker_where_the_fog_goes", "Where the Fog Goes", "Unique", "The fog opens on a wide hat and two quiet eyes. Wakes five passives and holds six attacks.", where_fog_goes),
         ("mistwalker_fog_bank", "Fog Bank", "Unique", "Attack. A bank of fog closes round the foe, only its eyes are left.", fog_bank),
         ("mistwalker_curtain_of_rain", "Curtain of Rain", "Unique", "Attack. Rain falls in a round curtain off the brim of their hat.", curtain_of_rain),
         ("mistwalker_reed_step", "Reed Step", "Unique", "Attack. Rings spread under the step and cattails shoot up beside it.", reed_step),
         ("mistwalker_three_drops", "Three Drops", "Unique", "Attack. Three heavy drops tremble, stretch into bolts and fly.", three_drops),
         ("mistwalker_heron_strike", "Heron Strike", "Unique", "Attack. A grey heron of mist stands up, looks, and stabs down once.", heron),
         ("mistwalker_fogline_shot", "Fogline Shot", "Unique", "Attack, the big one. A silver bolt goes through one line of fog and the line splits open.", fogline_shot)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Mistwalker Ranger icons (scripted pixel art, preview only)", steps=(2, 6, 9, 12))

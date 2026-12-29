"""Clockwork Golem icons on the shared kit: Clockface Bulwark, Scalding Steam (Extra, still), Gearwork Fortress (Unique), Clocktower Sovereign (Ultimate). Scripted pixel art, preview only.
usage: python make_icons.py [out dir] [big picture of all frames]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
IRON, BRONZE, BRASS, CREAM = (78, 60, 62), (158, 94, 54), (214, 164, 66), (246, 230, 188)
AMBER, HOT, CRIMSON, TEAL, STEAM = (255, 160, 32), (255, 224, 120), (190, 36, 50), (77, 218, 232), (232, 234, 240)
SKY = (120, 74, 40)


# ---------------------------------------------------------------- metal parts
def cog(p, x, y, r, n, a, c, hub=.74):                    # toothed wheel: teeth lit from the upper left, bevelled face
    for i in range(n):
        q = a + tau * i / n; k = -sin(q) * .55 + cos(q) * .83; w = pi / n * .56; o = .8 * w
        p.poly([(x + sin(q + d) * m, y - cos(q + d) * m) for d, m in ((-w, r * .7), (-o, r), (o, r), (w, r * .7))], lit(c, .5) if k > .5 else c if k > -.3 else dim(c, .4))
    p.oval(x, y, r * hub, dim(c, .35)); p.oval(x - r * .05, y - r * .06, r * hub * .93, lit(c, .5)); p.oval(x + r * .03, y + r * .04, r * hub * .86, c)
def lamp(p, x, y, r, k):                                  # the amber core in its bronze seat; k = 0..1 how hot
    p.oval(x, y, r * 1.45, dim(BRONZE, .45)); p.oval(x - .2, y - .2, r * 1.2, BRONZE); p.oval(x, y, r, mix((206, 104, 20), AMBER, .4 + k)); p.oval(x - r * .12, y - r * .15, r * .72, mix(AMBER, HOT, k)); p.oval(x - r * .3, y - r * .35, r * (.26 + .3 * k), W)
def puff(p, x, y, r, c=STEAM): p.oval(x, y, r, mix(c, (120, 124, 150), .5)); p.oval(x - r * .14, y - r * .18, r * .84, c); p.oval(x - r * .3, y - r * .36, r * .46, W)
def stack(p, x, y, w, h, c=BRASS):                        # chimney: x = middle, y = foot
    p.rect(x - w / 2, y - h, x + w / 2, y, c); p.rect(x - w / 2, y - h, x - w / 2 + w * .24, y, lit(c, .5)); p.rect(x + w * .22, y - h, x + w / 2, y, dim(c, .4))
    p.rect(x - w / 2 - .9, y - h - .3, x + w / 2 + .9, y - h + 1.7, BRONZE); p.rect(x - w / 2 - .9, y - h - .3, x + w * .1, y - h + .7, lit(BRONZE, .45))
def plate(p, x0, y0, x1, y1, c, rad=.8):                  # riveted sheet: lit top and left, dark foot and right
    p.rect(x0, y0, x1, y1, dim(c, .4), rad); p.rect(x0, y0, x1 - 1, y1 - 1, lit(c, .42), rad); p.rect(x0 + 1, y0 + 1, x1 - 1, y1 - 1, c, rad * .5)


HEAD = ["...lBTTBb...", ".lBBBTTBBBb.", "lBBBBTTBBBBb", "YTTTTTTTTTTt", "BKKKKTTKKKKb", "BKEeKTTKEeKb", "BKEEKTTKEEKb", "bBKKKTtKKKbb", ".bBBBTtBBbb."]
def helm(im, x, y, k=1.0, spire=3):                       # his head, 12 x 9, top left corner; k = eye light 0..1
    e = mix((92, 50, 26), AMBER, k); x, y = round(x), round(y)
    if spire: px(im, ["YT"] * (spire - 1) + ["TT"], x + 5, y - spire, {"Y": lit(BRASS, .5), "T": BRASS})
    px(im, HEAD, x, y, {"l": lit(BRONZE, .42), "B": BRONZE, "b": dim(BRONZE, .4), "T": BRASS, "t": dim(BRASS, .35), "Y": lit(BRASS, .6), "K": (30, 20, 24), "E": e, "e": mix(e, W, .7 * k)})
FIST = {"L": lit(BRASS, .5), "T": BRASS, "t": dim(BRASS, .4), "B": BRONZE, "l": lit(BRONZE, .4), "b": dim(BRONZE, .42), "I": IRON, "i": dim(IRON, .4), "K": K}
FIST_SIDE = [".lBBTTL.", "lBBbTTKT", "BBBbTTTt", "BBBbTTKT", "BBbbTttt", ".bbbTTK.", "...btt.."]            # knuckles to the right
FIST_DOWN = [".lBBBb.", "lBBBBbb", "BBBBBbb", "LTTTTtt", "TKTKTKt", ".Tt.tt."]                            # seen from the front, standing on its knuckles


# ---------------------------------------------------------------- Clockface Bulwark
def tick(im, x, y, a, ln, c): ImageDraw.Draw(im).line((x, y, x + round(sin(a) * ln), y - round(cos(a) * ln)), fill=c)      # clock hand, exactly one pixel wide, 0 = twelve
IMP = ["r.....r", "rRRRRRr", "RYKRYKR", "RRRRRRR", ".KYKYK.", "..RRR..", ".rRRRr.", "R.rrr.R", "..r.r.."]                 # the small foe that gets pushed or thrown
IMP_C = {"R": (214, 92, 78), "r": (134, 48, 62), "Y": (255, 222, 96), "K": (44, 18, 34)}
def dial_shield(s, x, y):                                 # his shield: brass clock face in a bronze cog, four lit studs; hands at 12 and 4 as on the shipped icon. x, y = middle pixel
    u, v = x + .5, y + .5; p = Pen(); cog(p, u, v, 7.4, 10, 0, BRONZE, .87); p.oval(u, v, 6.4, BRONZE); p.oval(u - .5, v - .6, 5.8, lit(BRONZE, .4)); s.put(p); p = Pen(); p.oval(u, v, 5.5, dim(BRONZE, .45)); p.oval(u, v, 4.6, BRASS); p.oval(u - .3, v - .4, 4, mix(BRASS, CREAM, .6)); s.put(p, False)
    for a, b in ((0, -5), (5, 0), (0, 5), (-5, 0)): px(s.im, ["W"], x + a, y + b, {"W": W}, False)
    tick(s.im, x, y, 0, 4, (44, 24, 30)); tick(s.im, x, y, tau / 3, 2.4, (44, 24, 30)); px(s.im, ["B"], x, y, {"B": BRONZE}, False)
def bulwark(f):
    s = Scene("Extra", GOLD, 0, sky=(150, 196, 236), floor=(132, 92, 60))
    p = Pen(); plate(p, 6, 14, 20, 27, IRON, 2); s.put(p); helm(s.im, 7, 5, 1, 0)
    dial_shield(s, 15, 21)
    p = Pen(); p.limb([(7.4, 15.6), (6.6, 19), (6.8, 23)], BRONZE, 3.6); p.line([(6.2, 15), (5.4, 19), (5.6, 22)], lit(BRONZE, .6), .9); s.put(p); px(s.im, ["lBBBb", "LTTTt", "LTLTt", "KtKtK"], 5, 23, FIST)       # one limb from shoulder to fist
    px(s.im, IMP, 23, 17, IMP_C)
    q = [(13.05 + 9.75 * (1 if cos(a) > 0 else -1) * abs(cos(a)) ** .62, 28 - 24.4 * sin(a) ** .72) for a in (pi * i / 60 for i in range(61))]        # the absorption shell: one unbroken golden line, ground to ground
    p = Pen(); p.line(q, (255, 196, 60), 1.5); s.put(p, False); p = Pen(); p.line(q[37:48], W, 1.1); s.put(p, False)
    p = Pen(); burst(p, 22.4, 20.4, 2.6, HOT, 8); s.put(p, False)                                                                                  # the shove
    return s.done()


# ---------------------------------------------------------------- Scalding Steam
def steam(f):                                             # the stack over his shoulder pours steam onto a foe that already burns
    s = Scene("Extra", GOLD, 0, sky=(220, 90, 40)); s.im.alpha_composite(foe(23, 32, (214, 84, 60)))
    p = Pen(); [tongue(p, x, 29.4, h, 5.4, q) for x, h, q in ((19, 8, .1), (26.4, 9.4, .6), (22.6, 6.4, .85))]; s.put(p)
    p = Pen(); stack(p, 7.5, 18, 5.6, 9); s.put(p)
    p = Pen(); plate(p, 3, 22, 17, 29.5, BRONZE, 1); s.put(p); helm(s.im, 5, 16, 1, 0); px(s.im, ["YT..........YT", "Tt..........Tt"], 3, 26, {"Y": HOT, "T": BRASS, "t": dim(BRASS, .4)}, False)       # the bronze plate and its two rivets
    p = Pen(); [puff(p, *q) for q in ((25.6, 10.6, 2.8), (21.4, 9, 3.6), (16.4, 7.8, 3.6), (5, 5.8, 2), (19, 5.6, 2.6), (10, 6, 3.7))]; s.put(p)
    return s.done()


# ---------------------------------------------------------------- Gearwork Fortress
#        0    1    2    3    4    5    6    7    8    9   10   11   12   13   14   15
REACH = [0,   0,   0,   0,   0,   0,   4,   9,   9,   8,  6,   3,   0,   0,   0,   0]       # how much of the piston rod is out, in pixels
LEAN  = [0,   0,   0,  -1,  -1,  -1,  -1,  -2,  -2,  -1, -1,   0,   0,   0,   0,   0]       # he braces to the left for the hit, so the punch has room
SPIN  = [0,   .5,  1,   2,   3,   4.5, 6,   7.5, 9,   10, 11,  12,  13,  14,  15,  16]      # clicks of the chest wheel, half a tooth each; 16 = one full turn, so the loop closes
FOE_X = [26,  25,  24,  24,  24,  24, 25,  25, None, None, None, None, None, None, 31, 28]
def wheel(s, x, y, turn, heat):                           # the shipped cog: eight teeth with dark gaps, amber core, small stem on top; one glowing tooth shows the turning
    p = Pen(); p.rect(x - 1.6, y - 8.4, x + 1.6, y - 4, BRONZE); p.rect(x - 1.6, y - 8.4, x + 1.6, y - 7.4, lit(BRONZE, .5)); s.put(p); p = Pen()
    for i in range(8):
        a = turn * pi / 8 + tau * i / 8; k = -sin(a) * .55 + cos(a) * .83; c = AMBER if i == 0 else lit(BRASS, .6) if k > .4 else lit(BRASS, .2) if k > -.3 else dim(BRASS, .25)
        p.poly([(x + sin(a) * m + cos(a) * w, y - cos(a) * m + sin(a) * w) for m, w in ((3, -1.15), (6.3, -1.05), (6.3, 1.05), (3, 1.15))], c)
    p.oval(x, y, 4.7, dim(BRASS, .3)); p.oval(x - .3, y - .3, 4.3, lit(BRASS, .4)); p.oval(x + .2, y + .2, 3.9, BRASS); lamp(p, x, y, 2.1, max(.3, heat)); s.put(p)
    k = int(30 * heat); s.e.ellipse((x - 2, y - 2, x + 1, y + 1), fill=(k, k // 2, 0)); s.bake()
def fortress(f):
    s = Scene("Unique", TEAL, f, sky=(52, 112, 134), floor=(110, 84, 66)); t = LEAN[f]; heat = span(f, 1, 5) if f < 9 else 1 - span(f, 9, 14); X = 11 + t; dy = 1 if f in (3, 4, 5) else 0; n = REACH[f]; Y = 14
    if FOE_X[f]:
        z = foe(FOE_X[f], 28 - 2 * (f == 7), arms=(2.4, 2.6) if f in (4, 5) else (1.2, 1.4))
        if f == 7: h = np.asarray(tint(z, W, .35)).copy(); o = np.asarray(z); keep = (o[..., :3].max(-1) < 70) | (o[..., 1] > 180); h[keep] = o[keep]; z = Image.fromarray(h, "RGBA")       # hurt flash; outline and eyes stay
        s.im.alpha_composite(z)
    if f in (8, 9): px(s.im, IMP if f == 8 else [r[::-1] for r in IMP[::-1]], 20 if f == 8 else 21, 5 if f == 8 else 4, IMP_C)       # the foe, small and whole, tumbles away into the distance
    if f == 10: p = Pen(); p.star(24.5, 7.5, 3, HOT, n=4, inner=.3); s.put(p, False)
    if f in (4, 5, 10, 11): p = Pen(); u = f % 2; puff(p, X + 8 + 2 * u, 7.4 - 1.4 * u, 2.6 - .4 * u); s.put(p)
    p = Pen(); [p.rect(X - t + q, 24, X - t + q + 4, 28.6, dim(IRON, .25), .4) for q in (-5.6, 3.6)]; s.put(p)                       # dark feet
    p = Pen(); plate(p, X - 5.6, 13 + dy, X + 7, 26, dim(IRON, .25), 1.4); s.put(p); p = Pen(); stack(p, X - 5.8, 15 + dy, 2, 6); s.put(p); helm(s.im, X - 5, 4 + dy, .55 + .45 * heat, 0)
    if not n: p = Pen(); p.limb([(X - 5.4, 16 + dy), (X - 5.8, 20 + dy), (X - 5, 24)], BRONZE, 3.2); s.put(p)                         # at rest the arm hangs behind the wheel
    wheel(s, X + 1.5, 22, SPIN[f], heat)
    if n:                                                 # shoulder, ringed iron rod, fist; the rod keeps clear of the visor
        x0 = X - 2; rod = ["l" * n, "I" * n, "i" * n]; rod = ["".join("K" if i % 4 == 2 else c for i, c in enumerate(r)) for r in rod]; px(s.im, rod, x0, Y + 2, {"l": (176, 180, 196), "I": (118, 116, 136), "i": (66, 58, 84), "K": (34, 28, 44)})
        p = Pen(); p.ball(X - 4, Y + 3, 3, BRONZE); s.put(p)
        if f == 7: p = Pen(); burst(p, x0 + n + 7.4, Y + 5, 5.8, AMBER, 8, .2 * f); s.put(p)
        px(s.im, FIST_SIDE, x0 + n, Y, FIST)              # last, so the knuckles stay on top of the flash
    return s.done()


# ---------------------------------------------------------------- Clocktower Sovereign
#        0    1    2    3    4    5    6    7    8    9   10   11   12   13   14   15
RISE  = [0,   0,   0,   0,   0,   .3,  1,   1,   1,   1,  1,   1,   1,   .6,  0,   0]       # the tower stands up on its legs
ARMS  = [0,   0,   0,   0,   0,   0,   .4,  1,   1,   -1, -1,  -1,  -.5, 0,   0,   0]       # 1 = fists raised, -1 = slammed down, 0 = folded away
HOUR  = [6,   7.5, 9,   10.5, 11.5, 12,  12,  12,  12,  12, 12,  12,  12,  1.5, 3,   4.5]     # the long hand; the face fills with light behind it until it strikes twelve
SWAY  = [0,   1,   0,   -1,  1,   0,   0,   0,   0,   0,  0,   0,   0,   0,   0,   -1]      # it rocks on its plinth, and the bell under the roof swings the other way
def sovereign(f):
    r, a = RISE[f], ARMS[f]; jolt = 1 if f == 9 else 0; w = SWAY[f]; X = 15.5 + w; T = 4 + jolt; m = lambda u, v: u + (v - u) * r; awake = span(f, 4, 6) if f < 12 else 1 - span(f, 12, 14); H, B, R = m(9.6, 7), m(7, 5.6), m(5.1, 3.9); foot = round(m(25, 24)); E = T + 7
    s = Scene("Ultimate", AMBER, f, sky=(66, 92, 168)); g = np.asarray(s.im).astype(float); glow = np.clip((np.arange(32) - 12) / 15, 0, 1)[:, None, None] * .62 * awake; g[..., :3] = g[..., :3] * (1 - glow) + np.array((112, 50, 20)) * glow; s.im = Image.fromarray(g.astype(np.uint8), "RGBA")   # deep amber glow from below, navy above
    if 5 <= f < 13:                                       # it strikes twelve: the toll runs out in one thin hoop
        u = (f - 5) / 4 % 1; Q = 6 + 13 * u; k = .75 * (1 - u); s.e.ellipse((X - Q, 16 - Q, X + Q, 16 + Q), outline=(int(190 * k), int(110 * k), int(30 * k))); s.bake()
    p = Pen()
    if r: [(p.rect(X + q, foot - 1, X + q + 4, 27, IRON), p.rect(X + q, foot - 1, X + q + 1.3, 27, lit(IRON, .35))) for q in (-5, 1)]
    s.put(p); p = Pen(); p.rect(5, 26, 26, 29, BRONZE); p.rect(5, 26, 26, 27, lit(BRONZE, .45)); [p.rect(x, 27, x + 1, 28, CREAM) for x in range(7, 25, 2)]; s.put(p)      # the plinth with its white row
    p = Pen(); plate(p, X - B, E, X + B, foot, BRASS, .4); s.put(p)
    p = Pen(); p.poly([(X, T), (X + H, E), (X - H, E)], BRONZE); p.poly([(X, T - 1), (X - H, E), (X - H * .55, E)], lit(BRONZE, .5)); p.poly([(X, T - 1), (X + H, E), (X + H * .35, E)], dim(BRONZE, .4)); p.rect(X - H, E - 1, X + H, E + .6, dim(BRONZE, .2)); p.rect(X - H, E - 1, X, E, lit(BRONZE, .25)); s.put(p)
    if not r: px(s.im, ["..KKK..", ".KKKKK.", "KKKKKKK", "KKKKKKK"], 12 + w, T + 2, {"K": (34, 20, 30)}, False); px(s.im, [".Y.", "YTT", "YTT"], 14 - w, T + 3, {"Y": lit(BRASS, .7), "T": BRASS}, False)       # the bell under the roof
    if awake > 0:                                         # the visor opens under the roof
        c = {"K": (30, 20, 24), "E": mix(BRONZE, AMBER, awake), "e": mix(AMBER, W, awake)}; px(s.im, ["KKKKKKKKKKK"] if awake < .6 else ["KEEEKKKEEEK", "KKeEKKKEeKK", "KKKKKKKKKKK"], 10, E + 1, c, False)
    cy = round(m(19, 19)) + jolt; p = Pen(); u, v = X, cy + .5; p.oval(u, v, R + 1.1, dim(BRONZE, .2)); p.oval(u - .2, v - .2, R + .7, lit(BRONZE, .15)); s.put(p); p = Pen(); p.oval(u, v, R, mix(CREAM, (150, 140, 150), .12) if awake < 1 else W); h = HOUR[f] % 12 or 12
    if awake < 1:                                         # hours already struck glow
        k = Image.new("L", p.im.size); q = [(u * Z, v * Z)] + [((u + sin(tau * h / 12 * i / 24) * 9) * Z, (v - cos(tau * h / 12 * i / 24) * 9) * Z) for i in range(25)]; ImageDraw.Draw(k).polygon(q, fill=255); p.im.paste((255, 206, 74, 255), (0, 0), ImageChops.multiply(k, p.im.split()[3]))
    s.put(p, False); x = 15 + w; ink = (52, 26, 30); tick(s.im, x, cy, h * tau / 12, R - 1.2, ink); px(s.im, ["B"], x, cy, {"B": (190, 92, 30)}, False)
    if f == 9: p = Pen(); [burst(p, x, 24.6, 6, AMBER, 8, .4) for x in (7.5, 23.5)]; s.put(p)
    if a:                                                 # brass arms, one thick limb from shoulder to fist, outside the roof
        fy = {.4: 14, 1: 4, -1: 21, -.5: 19}[a] + jolt
        for g in (-1, 1):
            fx = 4 if g < 0 else 22; mid = fx + 2.5; q = Pen(); pts = [(X + g * 6.4, 14), (mid + g * .3, 13 if a > 0 else 17), (mid, fy + 2.5)]; q.limb(pts, BRASS, 3.2); q.ball(X + g * 6.6, 14, 2, BRONZE); s.put(q)
            rows = [".lLL.", "lLBBb", "lBBBb", "LTTTt", "LtLtL"]; px(s.im, rows if a < 0 else [rows[4], rows[3], rows[1], rows[2], ".BBb."], fx, fy, dict(FIST, l=lit(BRONZE, .75), L=lit(BRASS, .7)))
    if f in (9, 10, 11): [px(s.im, ["LB", "Bb"], x, (24, 22, 23)[f - 9], FIST) for x in (10, 20)]                                      # two stones hop
    return s.done()


ICONS = [("clockface_bulwark", "Clockface Bulwark", "Extra", "He plants the clock-face shield and locks behind it: a thick extra shell, less damage taken, and foes leaning on it are shoved off.", bulwark),
         ("scalding_steam", "Scalding Steam", "Extra", "The boiler vents through the shoulder stack: foes within three blocks are scalded and catch fire.", steam),
         ("gearwork_fortress", "Gearwork Fortress", "Unique", "Wakes the war machine (five passives, six attacks). Here: the chest wheel winds up, then the piston fist fires and knocks the foe out of the picture.", fortress),
         ("clocktower_sovereign", "Clocktower Sovereign", "Ultimate", "The clock strikes twelve, the tower opens its eyes, stands up and brings both fists down. Two passives, three great attacks.", sovereign)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "still")
    sheet(done, os.path.join(out, "sheet"), "Clockwork Golem icons (scripted pixel art, preview only)", steps=(1, 5, 7, 9))
    if len(sys.argv) > 2:
        big = Image.new("RGB", (8 * 196, 5 * 196)); v = [d[4][0] for d in done[:2]]; [big.paste(x.resize((192, 192), 0), (i * 196, 0)) for i, x in enumerate(v)]
        for r, d in enumerate(done[2:]): [big.paste(x.resize((192, 192), 0), (i % 8 * 196, (1 + 2 * r + i // 8) * 196)) for i, x in enumerate(d[4])]
        big.save(sys.argv[2])

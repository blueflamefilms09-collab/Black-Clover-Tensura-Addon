"""Gale Lancer skill icons (scripted pixel art, preview only). usage: python make_icons.py [out dir]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
JADE, MINT, SCARF, SKY, SHAFT = (79, 208, 138), (150, 240, 196), (74, 150, 62), (56, 120, 190), (30, 122, 84)
LANCER = Look(skin=(238, 196, 164), hair=(168, 206, 172), eye=(20, 140, 80), top=(232, 236, 226), leg=(52, 54, 66), trim=GOLD, boot=(226, 228, 218), front="fringe", back="ponytail")


def lance(p, x, y, a, tail, tip, k=1):                    # Zephyr's Sigh: green shaft, gold wings, leaf blade; tip = distance hand to point
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, w=0: (x + d[0] * v + n[0] * w, y + d[1] * v + n[1] * w); b = tip - 8 * k
    p.limb([at(-tail), at(b)], SHAFT, 1.5 * k); p.oval(*at(-tail), .9 * k, GOLD)
    leaf = lambda s: [at(b, .5 * k * s), at(b + 2.4 * k, 2.2 * k * s), at(b + 4.6 * k, 1.8 * k * s), at(tip)]
    p.poly(leaf(1) + leaf(-1)[::-1], JADE); p.poly(leaf(1) + [at(b)], lit(MINT, .75)); p.line([at(b), at(tip - 1.6 * k)], W, .5 * k)
    for s in (-1, 1): p.poly([at(b - 1.4 * k), at(b + 1.4 * k, 2.9 * k * s), at(b + .6 * k)], GOLD if s > 0 else dim(GOLD, .25))
def feather(p, x, y, a, ln, w, tip=JADE):                 # quill at (x, y); lit half, shaded half, jade end, one notch
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, q=0: (x + d[0] * v * ln + n[0] * q * w, y + d[1] * v * ln + n[1] * q * w); prof = ((.12, .2), (.3, .8), (.55, 1), (.78, .85), (.93, .45))
    for s, c in ((1, (250, 252, 242)), (-1, (176, 200, 196))):
        p.poly([at(0)] + [at(v, s * q) for v, q in prof] + [at(1)], c); p.poly([at(.66)] + [at(.72, s * .94)] + [at(v, s * q) for v, q in prof[3:]] + [at(1)], lit(tip, .3) if s > 0 else dim(tip, .2))
    p.line([at(0), at(.74)], (120, 160, 156), .8)
MINI = ["..LLHHH.", ".LLHHHHD", "LHHLHHHD", "TTTTTGTT", "HHDHSDHS", "HSWESSWE", "DSWESSWE", ".SSSMSs."]
def mini(x, y, t=0, arms=(-.4, .4), legs=(-.25, .25), lean=0, up=False, shut=False, talk=False):
    """16 high, head 8 wide, feet at (x, y), looks right: small enough to leave room for the power. Returns (layer, right hand)."""
    im = Image.new("RGBA", (32, 32)); hx = x + lean; put = lambda p: im.alpha_composite(shrink(p.im)); X, Y = round(hx), round(y); p = Pen(); H = LANCER.hair; wh, bk = LANCER.top, LANCER.leg
    if up: p.poly([(X - 2.6, Y - 14), (X - 1.6, Y - 20), (X + 1.8, Y - 24.6), (X + 1.2, Y - 19.6), (X + 1.6, Y - 14)], H); p.poly([(X, Y - 14), (X + .4, Y - 20), (X + 1.8, Y - 24.6), (X + 1.2, Y - 19.6), (X + 1.6, Y - 14)], dim(H, .3)); p.rect(X - 2.4, Y - 17.6, X + 1.8, Y - 16.4, GOLD)
    else: lock(p, X - 2, Y - 14, 9, 2, 1.8, dim(H, .15), t, 0, 5); lock(p, X - 2, Y - 7.4, 9.5, 1, 1.5, SCARF, t, 1)
    p.oval(X - 3.6, Y - 14.4, 1, GOLD); put(p); p = Pen()
    for i in (1, 0): q = legs[i]; u = x - 1.2 + 2.4 * i; e = (u + sin(q) * 2.6, y - 3.4 + cos(q) * 2.4); p.line([(u, y - 3.6), e], bk, 1.8); p.rect(e[0] - 1, e[1] - .3, e[0] + 1.4, e[1] + 1, wh if i == 0 else dim(wh, .3))
    def arm(i): q = arms[i]; u = (x * .3 + hx * .7) + (-2.2 if i == 0 else 2.2); h = (u + sin(q) * 3.8, y - 6.2 + cos(q) * 3.8); p.line([(u, y - 6.2), ((u + h[0]) / 2, (y - 6.2 + h[1]) / 2)], wh if i == 0 else dim(wh, .2), 1.8); p.oval(*h, 1.05, LANCER.skin); return h
    hand = arm(1); p.poly([(hx - 2.4, y - 7.4), (hx + 2.4, y - 7.4), (x + 2.3, y - 3), (x - 2.3, y - 3)], wh); p.poly([(hx + .9, y - 7.4), (hx + 2.4, y - 7.4), (x + 2.3, y - 3), (x + .8, y - 3)], dim(wh, .25)); p.rect(x - 2.4, y - 4.4, x + 2.4, y - 3.2, GOLD); arm(0); put(p)
    rows = [r if not (shut and j in (5, 6)) else ("HSSSSSSS" if j == 5 else "DSKKSSKK") for j, r in enumerate(MINI)]; rows = rows[:7] + [".SSMMSs."] if talk else rows
    px(im, rows, X - 4, Y - 16, {"H": H, "L": lit(H, .5), "D": dim(H, .35), "T": GOLD, "G": (90, 255, 176), "S": LANCER.skin, "s": dim(LANCER.skin, .25), "W": W, "E": (12, 120, 70), "K": (70, 44, 44), "M": (150, 50, 56)}); px(im, ["lSSSSSd"], X - 3, Y - 8, {"S": SCARF, "l": lit(SCARF), "d": dim(SCARF)}, False)
    return im, hand
def grip(s, h, r=1.1): p = Pen(); p.oval(*h, r, LANCER.skin); s.put(p)


def gust_thrust(f):                                       # still: the lunge; the leaf blade of his spear grows into a huge needle of wind and throws the foe back
    s = Scene("Extra", JADE, 5, floor=(60, 130, 120), sky=SKY); a = 2.22; hx, hy = 12.4, 21; d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, w=0: (hx + d[0] * v + n[0] * w, hy + d[1] * v + n[1] * w)
    s.e.polygon([at(0), at(8, 9), at(24, 5), at(24, -5), at(8, -9)], fill=(14, 44, 40)); s.bake()
    for v, w in ((5.4, 8.6), (11, 6.6)):                  # two gale collars sliding along it
        p = Pen(); o = [at(v - 3.4 * (q / 8) ** 2, w * q / 8) for q in range(-8, 9)]; p.poly(o + [at(v - 3.4 * (q / 8) ** 2 - 2 * (1 - abs(q / 8)) - .3, w * q / 8) for q in range(8, -9, -1)], GOLD); s.put(p)
    p = Pen(); shape = ((2.4, .6), (5, 4.6), (8, 5.6), (12, 4.2), (18.8, 0))
    for c, k in ((dim(JADE, .3), 1), (JADE, .8), (lit(MINT, .2), .52)): p.poly([at(v, w * k) for v, w in shape] + [at(v, -w * k) for v, w in shape[::-1]], c)
    p.poly([at(v, w * .8) for v, w in shape] + [at(2.4)], lit(MINT, .35)); p.line([at(3), at(15.6)], W, 1.1)
    for v in (6.2, 9.8): [p.line([at(v, .4 * q), at(v + 2, 3.2 * q * (1 if v < 9 else .8))], W if q > 0 else dim(JADE, .3), .8) for q in (-1, 1)]     # veins: leaf and wind in one
    s.put(p)
    lay, h = mini(9.4, 28.4, .1, arms=(-1.3, 1.5), legs=(-.95, .8), lean=1.2, talk=True); s.paste(lay)
    p = Pen(); p.limb([at(-8), at(3.4)], SHAFT, 1.5); p.oval(*at(-8), .9, GOLD); p.poly([at(1.8), at(4.4, 2.9), at(3.8), at(4.4, -2.9)], GOLD); s.put(p); grip(s, (hx, hy), 1.2); return s.done()


def featherfall(f):                                       # still: his shoulder feathers open wide and catch the air; eyes closed, he sinks past the clouds
    s = Scene("Extra", JADE, 5, sky=SKY); s.e.ellipse((4, 2, 27, 25), fill=(12, 34, 36)); s.bake()
    for x, y, r in ((4, 28, 3.4), (9, 29.4, 2.6), (28, 27.6, 3.4), (23, 29.4, 2.6)): p = Pen(); p.oval(x, y, r, (140, 178, 210), r * .8); p.oval(x - .5, y - .7, r * .75, (222, 238, 242), r * .5); s.put(p, False)
    for q in (-1, 1):
        for a, ln in ((2.68, 15.4), (2.12, 15), (1.56, 12.6)): p = Pen(); feather(p, 16 + 1.6 * q, 20, a * q, ln, 2.7); s.put(p)
    lay, h = mini(16, 28, .1, up=True, arms=(-1.9, 1.9), legs=(-.5, .15), shut=True); s.paste(lay); return s.done()


def steed(s, x, y, t, white=0):                           # a horse of wind; (x, y) = middle of the body; t = gallop phase
    c = mix(JADE, W, white); c2 = dim(c, .36); g = sin(tau * t); far = mix(c2, K, .3)
    p = Pen(); lock(p, x - 6, y - 1.6, 8, 1.6, 1.9, lit(MINT, .4), t, 0, 3); s.put(p); p = Pen()
    def leg(X, a, b, col): e = (X + sin(a) * 3.2, y + 1.4 + cos(a) * 2.6); q = (e[0] + sin(b) * 3, e[1] + cos(b) * 2.4); p.line([(X, y + .8), e, q], col, 1.9); p.oval(*q, 1.1, GOLD)
    leg(x - 3.4, -1.1 * g, -1.4 * g - .2, far); leg(x + 5, 1.1 * g, 1.4 * g - .2, far); s.put(p); p = Pen(); leg(x - 5.2, -1.2 * g + .4, -1.5 * g, c2); leg(x + 3.4, 1.2 * g + .4, 1.5 * g, c2); s.put(p)
    p = Pen(); p.oval(x, y, 7.4, c2, 3.1); p.oval(x - .4, y - .7, 6.8, c, 2.3)
    p.poly([(x + 2.6, y - 1.6), (x + 8, y - 10), (x + 12, y - 8), (x + 7, y + 1.6)], c); p.poly([(x + 9.4, y - 7), (x + 12, y - 8), (x + 7, y + 1.6), (x + 5, y + 1.6)], c2)
    p.poly([(x + 7.4, y - 11), (x + 11.4, y - 12), (x + 17.4, y - 8), (x + 17, y - 4.8), (x + 13.4, y - 5), (x + 9, y - 7.4)], lit(c, .25)); p.poly([(x + 13, y - 7), (x + 17, y - 7.6), (x + 16.4, y - 5.2), (x + 13.4, y - 5)], c2); p.poly([(x + 8, y - 11), (x + 8.4, y - 14.4), (x + 10.8, y - 11.4)], lit(c, .5)); p.rect(round(x + 11), round(y - 9.4), round(x + 11) + 1, round(y - 9.4) + 1, K); s.put(p)
    p = Pen()
    for i in (2, 1, 0): lock(p, x + 8.4 - i * 1.6, y - 10 + i * 2.8, 5.4, 1 - i, 1.5, (W, lit(MINT, .5), MINT)[i], t, i)
    s.put(p)


def leaf(s, x, y, a, r, c): p = Pen(); d = (sin(a) * r, cos(a) * r); n = (d[1] * .5, -d[0] * .5); p.poly([(x - d[0], y - d[1]), (x + n[0], y + n[1]), (x + d[0], y + d[1]), (x - n[0], y - n[1])], c); p.poly([(x - d[0], y - d[1]), (x + n[0], y + n[1]), (x + d[0], y + d[1])], lit(c, .5)); s.put(p)


def zephyr_lance(f):                                      # the wind circles his spear, becomes a steed, one charge throws the foe, the steed breaks into leaves
    s = Scene("Unique", JADE, f, floor=(60, 130, 120), sky=SKY)
    if f < 4 or f >= 13:                                  # on foot, spear upright in its wind ring
        j = (f - 13) % 16; a = j * tau / 6; cx, cy = 17.6, 15.6; r = 9.4 + .3 * j
        for q, c in ((0, MINT), (pi, JADE)):
            pts = [(cx + r * cos(a + q + 2.6 * i / 14), cy + r * sin(a + q + 2.6 * i / 14), i / 14) for i in range(15)]; p = Pen()
            o = [(X - (X - cx) / r * -1.3 * sin(pi * u), Y - (Y - cy) / r * -1.3 * sin(pi * u)) for X, Y, u in pts]; n = [(X - (X - cx) / r * 1.9 * sin(pi * u), Y - (Y - cy) / r * 1.9 * sin(pi * u)) for X, Y, u in pts]
            p.poly(o + n[::-1], c); p.poly([(X, Y) for X, Y, u in pts] + o[::-1], lit(c, .7)); s.put(p)
        lift = 1.2 * sin(pi * j / 6)
        p = Pen(); lance(p, 20, 19 - lift, pi - .12, 8, 14.6, 1.15); s.put(p)
        lay, h = mini(12, 28.4, s.t * 2, arms=(-.5, 1.75), legs=(-.3, .3), talk=j > 3); s.paste(lay);
        if j == 6: s.e.ellipse((9, 4, 30, 27), fill=(10, 34, 26))
        return s.done()
    g = f - 4; dx = (-3, -1.4, -.4, .8, 2.2, 1.6, .8, 0, -.8)[g]; bob = (0, -1, -1, 0, 0, -1, -1, 0, 0)[g]; x, y = 11 + dx, 21.4 + bob
    for i in range(5): X = 30 - ((g * 6 + i * 11) % 36); Y = (6, 25, 10, 27, 17)[i]; s.e.line((X, Y, X + 6, Y), fill=(40, 90, 84))     # ground and air rush past
    s.bake()
    if g in (2, 3): s.paste(foe(29 - 1.6 * (g - 2), 28))
    if g < 7: steed(s, x, y, g / 4 + .1, .8 if g == 0 else 0)
    if g >= 7:
        for i in range(9): q = i * tau / 9 + g; r = 5 + 4.5 * (g - 6); i % 3 < 2 + (g == 7) and leaf(s, 13 + r * cos(q), 20 + .7 * r * sin(q), q + g, 3 - .5 * (g - 7), (JADE, MINT, GOLD)[i % 3])
    lay, h = mini(x - 1.6, y + 1 + max(0, g - 6) * 2, s.t * 2, arms=(-.9, .9), legs=(.2, .7), lean=1, talk=2 < g < 7); s.paste(lay)
    if 4 <= g < 8: v = g - 4; s.paste(foe(24.5, 28, rot=-25 - 50 * v, hurt=.6 if v == 0 else 0), v, (-1, -7, -13, -15)[v])
    hd = (x + 2.4, y - 2.6 + max(0, g - 6) * 2); p = Pen(); lance(p, *hd, 1.62 + .3 * max(0, g - 6), 8, 15 + (1.6 if g in (3, 4) else 0), 1.1); s.put(p); grip(s, hd)
    if g in (4, 5): p = Pen(); burst(p, 26, 18, 6.6 if g == 4 else 4, GOLD if g == 4 else MINT, 6); s.put(p)
    return s.done()


ICONS = [("gust_thrust", "Gust Thrust", "Extra", "One perfect lunge: a narrow gale runs down a line, hurts every foe in it and throws them back.", gust_thrust),
         ("featherfall_coat", "Featherfall Coat", "Extra", "While it is on, his wind feathers catch the air and he floats down gently from any height.", featherfall),
         ("zephyr_lance", "Zephyr Lance", "Unique", "The wind rides with him: speed, high jumps, strength, glowing foes, a slowing draft, and six spear moves.", zephyr_lance)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, len(fr), f"{moves(fr):.0%}" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Gale Lancer icons (scripted pixel art, preview only)", steps=(1, 6, 8, 11))

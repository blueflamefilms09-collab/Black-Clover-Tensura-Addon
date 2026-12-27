"""Eclipse Queen skill icons (preview only, scripted pixel art). usage: python make_icons.py [frames.png]
Shared kit for pen, frames and sheet; the queen, their crown, the black sun, the moons and the dusk sky are drawn here."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
import icon_kit
from icon_kit import *
def gif(fr, path):                                       # the kit's palette loses small areas (the friends' clothes): here every colour of every frame counts once
    cols = sorted({c for x in fr for _, c in x.getcolors(1 << 20)}); im = Image.new("RGB", (len(cols), 1)); im.putdata(cols); pal = im.quantize(255, method=0)
    q = [x.quantize(palette=pal, dither=0) for x in fr]; q[0].save(path, save_all=True, append_images=q[1:], duration=TICKS * 50, loop=0)
icon_kit.gif = gif
FIRE, OLD, CREAM, PALE, INK, CYAN = (255, 146, 36), (232, 176, 62), (255, 236, 168), (248, 242, 236), (12, 9, 16), (128, 212, 220)
SKIN, HAIR, GOWN = (150, 90, 58), (228, 224, 234), (50, 42, 54)
# their look (../../eclipse_queen/look_details.png): white parted hair, deep brown skin, white eyes with a dark lash and a gold lower edge, gold mark on the brow,
# thin gold crown with rays, a crescent each side and a clear crystal, the black sun with a burning rim behind the head, black gown edged in gold
icon_kit.HEADS["queen"] = ["...LLHHHHH..", ".LLHHDDHHHH.", "LLHDSTTSDHHD", "LHDSSTTSSDHD", "LHKKKSSKKKHD", "HHSWWSSWWSHD", "HHSTTSSTTsHD", "HHSSSSSSSsHD", "HHDSSMMSsDHD", "HHD.SSSs.DHD", "HD........HD"]
QUEEN = Look(skin=SKIN, hair=HAIR, eye=W, top=GOWN, leg=GOWN, trim=OLD, front="queen", worn=("robe",))


def scene(kind, f=0, floor=True, day=0, dark=0):         # the sky of a total eclipse: slate above, a burning band all along the horizon
    s = Scene(kind, FIRE, f); q = s.im.load()
    for y in range(32):
        for x in range(32):
            v = (y + abs(x - 15.5) ** 2 / 40) // 2 * 2
            c = mix((24, 36, 54), (58, 78, 98), v / 15) if v < 16 else mix((112, 84, 84), (226, 112, 44), (v - 16) / 9)
            c = mix(c, (10, 14, 26), dark)
            if day: c = mix(c, mix((74, 158, 226), (255, 226, 160), v / 27), day)
            q[x, y] = c + (255,)
    if floor: d = ImageDraw.Draw(s.im); g = mix((44, 32, 38), (120, 150, 84), day); d.rectangle((3, 26, 28, 28), fill=g); d.line((3, 26, 28, 26), fill=mix((106, 62, 44), (190, 210, 120), day))
    return s


def corona(p, x, y, r, t=0, k=1, n=12):                  # uneven fire tongues round a disc; turns by one pattern (3 tongues) per loop, so it closes
    for col, w, h in (((206, 78, 22), 1, 1), (FIRE, .8, .72), (CREAM, .62, .3)):
        p.oval(x, y, r + .9 * h + .3, col)
        for i in range(n):
            a = tau * (i + 3 * t) / n; ln = r + (.5 + (3.6, 1.8, 2.6)[i % 3] * k) * h; b = pi / n * w * .8
            p.poly([(x + sin(a - b) * r, y - cos(a - b) * r), (x + sin(a + .12) * ln, y - cos(a + .12) * ln), (x + sin(a + b) * r, y - cos(a + b) * r)], col)
def black_sun(s, x, y, r, t=0, k=1):
    p = Pen(); corona(p, x, y, r, t, k); p.oval(x, y, r, INK); (s.im if isinstance(s, Scene) else s).alpha_composite(shrink(p.im))


def moon(p, x, y, r, c, a=0, wane=False):               # a moon with its dark half. c = edge of the light: 1 new, 0 half, -1 full; a turns it; the light is on the right, wane puts it on the left
    R = lambda u, v: (x + (u * cos(a) - v * sin(a)) * r, y + (u * sin(a) + v * cos(a)) * r); g = -1 if wane else 1
    p.oval(x, y, r, (76, 66, 84)); p.oval(x + r * .1, y + r * .12, r * .88, (46, 39, 52)); L = Pen(); L.oval(x, y, r, (206, 190, 190)); L.oval(x - r * .08, y - r * .1, r * .9, PALE)
    for u, v, q in ((.5, -.45, .2), (.62, .22, .15), (.2, .55, .22), (-.35, -.35, .2), (-.5, .3, .16)): L.oval(*R(u, v), r * q, (204, 190, 196)); L.oval(*R(u + .04, v + .05), r * q * .6, (226, 214, 214))
    ed = [pi * i / 24 - pi / 2 for i in range(25)]; m = Image.new("L", L.im.size)
    ImageDraw.Draw(m).polygon([(u * Z, v * Z) for u, v in [R(g * cos(h), sin(h)) for h in ed] + [R(g * c * cos(h), sin(h)) for h in ed[::-1]]], fill=255); p.im.paste(L.im, (0, 0), ImageChops.multiply(m, L.im.split()[3]).point(lambda v: 255 if v > 127 else 0))
CROWN = ["....gG..w..Gg....", "c..gG...c...Gg..c", ".G.gG...r...Gg.G.", "..GgG.c.g.c.GgG..", "c..GGg.GgG.gGG..c", ".GG.GGgGgGgGG.GG."]
def crown(im, x, y, rays=0):                             # band, a tall crescent each side, rays between and outside, the clear crystal on top; (x, y) = middle of the band
    p = Pen()
    for a in (-1.35, 1.35):
        if rays > .1: e = (x + sin(a) * (7 + 3.4 * rays), y - 1 - cos(a) * (7 + 3.4 * rays)); p.line([(x + sin(a) * 6, y - 1 - cos(a) * 6), e], OLD, 1); p.oval(*e, .7, CREAM)
    im.alpha_composite(shrink(p.im, False)); px(im, CROWN, x - 8, y - 6, {"g": lit(OLD, .55), "G": OLD, "c": CREAM, "w": W, "r": CYAN}, False)
    px(im, ["ggggGGGGGd", "GGGGGGGddd"], x - 5, y, {"g": lit(OLD, .55), "G": OLD, "d": dim(OLD, .35)})
def queen(s, x, y, sun=6.6, k=1, rays=0, layer=False, **kw):
    lay = Image.new("RGBA", (32, 32)); hx = x + kw.get("lean", 0)
    if sun: black_sun(lay, hx, y - 16.4, sun, s.t, k)
    p = Pen(); w = .8 * sin(tau * s.t); p.poly([(hx - 5, y - 15), (hx + 5, y - 15), (hx + 6.6, y - 7), (hx + 4, y - 5), (hx - 4, y - 5), (hx - 8 + w, y - 5.4), (hx - 6.4, y - 9)], dim(HAIR, .4)); lay.alpha_composite(shrink(p.im))
    body, h = figure(QUEEN, x, y, s.t, **kw); lay.alpha_composite(body); X, Y = round(x), round(y); d = ImageDraw.Draw(lay)
    for i, c in enumerate((OLD, INK, OLD)): Y - 9 + i < 32 and d.line((X - 1, Y - 9 + i, X, Y - 9 + i), fill=c + (255,))      # brooch; then the moon phases down the gown
    for i, c in ((-3, CREAM), (-2, CREAM)): Y + i < 32 and d.line((X - 1, Y + i, X, Y + i), fill=c + (255,))
    crown(lay, round(hx), round(y - 20), rays)
    if layer: return lay, h
    s.paste(lay); return h
FOE8 = ["K.....K", "KgGGGgK", "GGGGGGg", "GYGGYGg", "GGGGGGg", "GKYKYKg", ".GGGgg.", ".gG.Gg."]
def foe8(im, x, y, rows=8, c=(196, 88, 76)): px(im, FOE8[:rows], x - 3, y - rows + 1, {"G": c, "g": dim(c), "K": (52, 20, 34), "Y": (255, 220, 110)})


# ---------------------------------------------------------------- Extra: still
def falling_phase(f):                                    # the half moon comes down on the foe's head, its dark side already cracking; pale and black chips fly
    s = scene("Extra"); x, y, a = 15.2, 14.2, -.62; p = Pen()
    for o, ln, c in ((-5.6, 8, FIRE), (-2.2, 14, CREAM), (1.4, 14, FIRE), (5, 12, CREAM)): q = (x + 3 + o * .8, y - 4 + o * .62); p.line([q, (q[0] + ln * .66, q[1] - ln * .75)], c, 1.5)
    s.put(p, False); foe8(s.im, 9, 27, 6)
    p = Pen(); moon(p, x, y, 8.4, 0, a); s.put(p)
    d = ImageDraw.Draw(s.im); d.line([(14, 15), (12, 15), (12, 17), (10, 17), (10, 19), (9, 19)], fill=FIRE); d.line([(12, 16), (12, 17), (11, 17)], fill=CREAM)
    for u, v, c, z in ((5, 11, (74, 64, 80), 1.6), (5, 17, PALE, 1.6), (23, 23.4, PALE, 2.4), (18, 25.6, (74, 64, 80), 2), (26, 18.4, (74, 64, 80), 1.4)): p = Pen(); p.box(u - z / 2, v - z / 2, z, z, c, .8); s.put(p)
    return s.done()


def shadow_dial(f):                                      # a gold sundial seen from above; the black shadow of its pointer sweeps like a clock hand (grey = where it just was) and holds the foe it reached
    s = scene("Extra", floor=False, dark=.3); x, y, rx, ry = 16, 17, 12, 10.6; E = lambda a, k=1: (x + sin(a) * rx * k, y + cos(a) * ry * k); wedge = lambda a, b: [(x, y)] + [E(a + (b - a) * i / 12, .84) for i in range(13)]
    p = Pen(); p.oval(x, y + 1.2, rx, dim(OLD, .5), ry); p.oval(x, y, rx, OLD, ry); p.oval(x - .5, y - .6, rx - .9, lit(OLD, .45), ry - .9); p.oval(x, y, rx - 1.7, PALE, ry - 1.6)
    p.poly(wedge(-1.3, -.75), (206, 198, 206)); p.poly(wedge(-.75, -.2), (150, 140, 154)); p.poly(wedge(-.2, 1.75), INK); s.put(p)
    for i in (5, 6, 7, 8, 9, 10, 11): a = i * pi / 6 + pi / 6 * .5; px(s.im, ["dd", "dd"], *(v - 1 for v in E(a, .68)), {"d": dim(OLD, .42)}, False)
    p = Pen(); p.poly([(14.2, 18.4), (16, 3.6), (16, 18.4)], CREAM); p.poly([(16, 3.6), (18.2, 18.4), (16, 18.4)], dim(OLD, .2)); s.put(p)   # the pointer: one slim gold blade
    foe8(s.im, 24, 25); return s.done()
def sliver_shield(f):                                    # five bent gold pieces make one sickle on the side the blow comes from; the piece that was hit chips off
    s = scene("Extra"); queen(s, 10.6, 31.4, 7.4, .8, arms=(-.35, 1.3)); cx, cy, r = 11.8, 15.8, 13.2; W5 = lambda a: 5.6 * sin(pi * (a - .22) / 2.7) ** 1.1 + .2
    P = lambda a, k: (cx + sin(a) * (r - W5(a) * k), cy + cos(a) * (r - W5(a) * k)); p = Pen(); A = [.3 + 2.54 * i / 40 for i in range(41)]
    for k, c in ((0, dim(OLD, .3)), (.22, OLD), (.62, CREAM)): p.poly([P(a, k) for a in A] + [P(a, 1) for a in A[::-1]], c)
    for i in (8, 16, 24, 32): p.line([P(A[i], .1), P(A[i], .9)], dim(OLD, .62), .8)
    s.put(p); p = Pen(); burst(p, 25.4, 14.6, 4.6, FIRE, 4); s.put(p, False)
    for u, v in ((26.4, 20.4), (25.4, 7.4)): p = Pen(); p.box(u - .9, v - .5, 1.6, 1.6, OLD, .8); s.put(p)
    return s.done()
def between_two_lights(f):                               # the black disc slides over them like a lid; only one shining eye and a thread of gold are left
    s = scene("Extra", floor=False); p = Pen(); [p.line([(3, v), (3 + n, v)], c, 1) for v, n, c in ((6.5, 6, CREAM), (9.5, 3, FIRE), (24.5, 3, FIRE))]; s.put(p, False)
    s.paste(head(QUEEN, 3, 10)); crown(s.im, 15, 10)
    p = Pen(); x, y, r = 26.4, 16, 11.4; p.oval(x, y, r + 1.5, FIRE); p.oval(x + .3, y, r + .7, CREAM); p.oval(x + 1, y, r - .1, INK); p.oval(x + 1.4, y, r - 3, (66, 44, 26)); p.oval(x + 3.6, y - .8, r - 3.2, INK); s.put(p)   # the faint bronze crescent is on the back of their black sun too
    return s.done()
# ---------------------------------------------------------------- Unique: 16 frames
def court_of_the_black_sun(f):                           # eleven rays stand up as a round court, the black sun comes down as its roof and lights them
    s = scene("Unique", f); hot = {7: 1, 8: .8, 9: .5, 10: .3, 11: .15}.get(f, 0); dn = ease(span(f, 2, 7)) * (1 - ease(span(f, 12, 15.6))); sy = -7 + 18.4 * dn
    def ray(x, top, late, back):                         # pointed like the rays of the crown; a pulse of light climbs them while the court stands
        u = pop(span(f, late, late + 3.4)) * (1 - ease(span(f, 11.6 + (3 - late) * .5, 14.8 + (3 - late) * .3))); y0 = 27 - (27 - top) * (.12 + .88 * u); n = max(3, round(27 - y0)); rows, col = [], {}
        for r in range(n):
            c = dim(OLD, .5) if back else mix(OLD, W, max(hot * .5, .8 * (abs(27 - n + r - (27 - (f - 7) * 4)) < 2.5) * (7 <= f < 12))); a = chr(200 + r * 3); b, e = chr(201 + r * 3), chr(202 + r * 3); col.update({a: lit(c, .55), b: c, e: dim(c, .35)}); rows.append("." + a + "." if r < 2 else a + b + e)
        px(s.im, rows, x - 1, 28 - n, col)
    for x in (12, 20): ray(x, 7, 2, True)
    if sy > -3: black_sun(s, 16, sy, 5.2, s.t, .9 + .5 * hot + .25 * sin(tau * s.t * 2))
    if hot > .4: s.e.polygon([(12, 15), (20, 15), (24, 27), (8, 27)], fill=(90, 60, 24)); s.bake()
    for x, top, l in ((5, 8, 0), (26, 8, 0), (9, 13, 1), (22, 13, 1)): ray(x, top, l, False)
    mini(s, 16, 18 - (1 if 6 <= f < 12 else 0), 5 <= f < 12, ease(span(f, 3, 6)) * (1 - ease(span(f, 11, 14)))); return s.done()
MINI = [".LHHHHHHD.", "LHHSTTSHHD", "LHKKSSKKHD", "LHSWSSWSHD", "HHSSMMSsDD", "HD.SSSs.HD"]
def mini(s, x, y, glow=False, up=0):                     # small queen for the wide scenes: x = middle, y = top of the hair
    p = Pen(); p.poly([(x - 3, y + 6), (x + 3, y + 6), (x + 5, 28), (x - 5, 28)], GOWN); p.rect(x - 5, 27, x + 5, 28, OLD); p.rect(x - 1, y + 7, x + 1, 27, OLD); s.put(p)
    for q in (-1, 1): a = .3 + 2.1 * up; e = (x + q * (3.4 + sin(a) * 3.2), y + 7.6 + cos(a) * 3.2); p = Pen(); p.limb([(x + q * 3.2, y + 7.6), e], GOWN, 1.8); p.oval(*e, 1.1, SKIN); s.put(p)
    px(s.im, MINI, x - 5, y, {"L": W, "H": HAIR, "D": dim(HAIR, .35), "S": SKIN, "s": dim(SKIN), "T": OLD, "K": K, "W": W if glow else (214, 200, 190), "M": (120, 44, 50)}); px(s.im, ["G.G..G.G", "GG.ww.GG", "gGGGGGGd"], x - 4, y - 2, {"G": OLD, "g": lit(OLD), "d": dim(OLD), "w": W})
def keeper_of_the_phases(f):                             # the moon over their open hand goes through all its faces; at the full moon the hand shines
    s = scene("Unique", f, False, 0, .82); u = f / F; c = cos(tau * u) ; full = {7: .6, 8: 1, 9: .6}.get(f, 0); y = 12 - round(1.4 * sin(pi * u))
    if full: s.e.ellipse((16 - 11, y - 11, 16 + 11, y + 11), fill=mix(K, (120, 100, 70), full)); s.bake()
    p = Pen(); moon(p, 16, y, 7.6, c, 0, f > 8); s.put(p); palm(s, full, f); return s.done()
def palm(s, glow, f):
    k = .5 * sin(tau * f / F); c = mix(lit(SKIN, .16), CREAM, glow * .3)
    for q in (((19, 25), (23.4, 23.4), (25.4 - k, 19.4)), ((13, 24.4), (8.6, 23), (6.2 + k, 18.6)), ((14, 25), (10.8, 23.6), (9.6 + k, 20.4))): p = Pen(); p.limb(q, c, 2.5); p.oval((q[0][0] + 2 * q[1][0]) / 3, (q[0][1] + 2 * q[1][1]) / 3, 1.2, OLD); s.put(p)
    p = Pen(); p.oval(16, 24.6, 5, c, 2.6); p.oval(15.4, 24, 3.6, lit(c, .25), 1.2); p.rect(13, 25, 19, 27, c); s.put(p); p = Pen(); p.rect(12, 26.4, 20, 28, OLD); p.rect(12, 26.4, 17, 27.2, CREAM); s.put(p)


# ---------------------------------------------------------------- Ultimate: 16 frames
def hidden_sun_reign(f):                                 # the black sun behind them wakes: it grows, its rim takes fire, the crown's rays stretch and the eyes shine; then it goes back to sleep
    g = ease(span(f, 1, 6)) * (1 - ease(span(f, 11.5, 15.8))); s = scene("Ultimate", f, False, 0, .55 * g); hot = {6: 1, 7: .7, 8: .4}.get(f, 0)
    black_sun(s, 16, 15.4 - .9 * g, 7.4 + 1.8 * g, s.t, .25 + .9 * g + .5 * hot)
    if hot: s.e.ellipse((3, 1, 29, 27), outline=mix(K, (190, 90, 24), hot), width=2); s.bake()
    lay, h = queen(s, 16, 35 - 1.6 * g, 0, 0, g, True, arms=(-.35, .35), shut=f < 3 or f > 13); s.paste(lay); return s.done()


def the_light_returns(f):                                # totality, one bead of light, the diamond ring; the dark moves off and the day comes back to them and their friends
    out = ease(span(f, 5, 9.4)); back = ease(span(f, 12, 16)); day = min(ease(span(f, 4.4, 8)), 1 - ease(span(f, 12.6, 15.8))); s = scene("Ultimate", f, True, day, .5 * (1 - day)); x, y, r = 16, 11.6, 6
    if day > .2:                                         # rays of the returned sun, long and short, turning
        p = Pen(); [p.poly([(x + sin(a - .22) * 7.6, y - cos(a - .22) * 7.6), (x + sin(a) * (7.6 + n * day), y - cos(a) * (7.6 + n * day)), (x + sin(a + .22) * 7.6, y - cos(a + .22) * 7.6)], c) for a, n, c in [(tau * (i + 2 * s.t) / 10, (6, 3.4)[i % 2], (OLD, FIRE)[i % 2]) for i in range(10)]]; s.put(p)
    else: s.e.ellipse((x - 9, y - 9, x + 9, y + 9), fill=(60, 34, 20)); s.bake()
    p = Pen(); p.oval(x, y, r + 1, CREAM if day < .4 else OLD); p.oval(x - .6, y - .6, r - .6, lit(OLD, .6)); q = Pen(); q.oval(x + (-16 * out if f < 11 else 16 * (1 - back)), y + (6 * out if f < 11 else -5 * (1 - back)), r, INK)
    m = Pen(); m.oval(x, y, r, W); p.im.paste(q.im, (0, 0), ImageChops.multiply(q.im.split()[3], m.im.split()[3])); s.put(p)
    b = {1: 1, 2: 2, 3: 4, 4: 6, 5: 8, 6: 5, 7: 2}.get(f, 0); bx, by = 20, 7
    d = ImageDraw.Draw(s.im)                             # the bead: a hard white stone with four long and four short points, set pixel by pixel
    if b:
        for i in range(-b, b + 1): w = 1 if abs(i) < b * .45 else 0; d.line((bx + i, by - w, bx + i, by + w), fill=W if abs(i) < b * .75 else CREAM); d.line((bx - w, by + i, bx + w, by + i), fill=W if abs(i) < b * .75 else CREAM)
        for i in range(-(b // 2), b // 2 + 1): d.point([(bx + i, by + i), (bx + i, by - i)], fill=CREAM if abs(i) > 1 else W)
    friends(s, day, f); return s.done()
def friends(s, day, f):
    up = 7 < f < 13
    for x, c, h in ((7, (86, 150, 210), (120, 74, 46)), (24, (110, 190, 110), (222, 150, 70))):
        d = lambda v: mix((18, 14, 22), v, day); hop = 1 if f in (9, 11) else 0; px(s.im, ["s...s" if up else ".....", ".hhh.", "hsssh", ".sss.", "ccccc", ".ccc.", ".c.c."], x - 2, 21 - hop, {"h": d(h), "s": d((244, 206, 170)), "c": d(c)})
    d = lambda v: mix((18, 14, 22), v, .35 + .65 * day); px(s.im, ["g.w.g", "ggggg", "hsssh", "hsssh", "hkgkh", "kkgkk", "kkgkk"], 14, 21, {"g": d(OLD), "w": W, "h": d(HAIR), "s": d(SKIN), "k": d((60, 50, 66))})
ICONS = [("totality_falling_phase", "Falling Phase", "Extra", "A small moon drops where they aim and bursts.", falling_phase),
         ("totality_shadow_dial", "Shadow Dial", "Extra", "The shadow of a sundial sweeps the ground and pins the feet it crosses.", shadow_dial),
         ("totality_sliver_shield", "Sliver Shield", "Extra", "A thin gold moon curves round them and takes the blows.", sliver_shield),
         ("totality_between_two_lights", "Between Two Lights", "Extra", "They step out of the light and back in somewhere else.", between_two_lights),
         ("totality_court_of_the_black_sun", "Court of the Black Sun", "Unique", "Their court gathers under the black sun. Eight passives and seven spells.", court_of_the_black_sun),
         ("totality_keeper_of_the_phases", "Keeper of the Phases", "Unique", "They keep the five faces of the moon and lend them out. Five passives and five spells.", keeper_of_the_phases),
         ("totality_hidden_sun_reign", "Hidden Sun Reign", "Ultimate", "The sun hides and they reign: the black sun behind them wakes. Two passives and three huge attacks.", hidden_sun_reign),
         ("totality_the_light_returns", "The Light Returns", "Ultimate", "The dark ends with a single bead of light, and the day is given back. Two passives and three huge attacks.", the_light_returns)]
if __name__ == "__main__":
    done = []
    for sid, name, kind, line, fn in ICONS: fr = save(HERE, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(HERE, "sheet"), "Eclipse Queen icons (scripted pixel art, preview only)")
    if len(sys.argv) > 1:                                # every frame large, for checking: the stills in the first row, then two rows of 8 per moving icon
        z = Image.new("RGB", (8 * 200, 9 * 200), (90, 90, 100)); [z.paste(d[4][0].resize((192, 192), 0), (i * 200, 0)) for i, d in enumerate(done[:4])]
        for r, d in enumerate(done[4:]): [z.paste(v.resize((192, 192), 0), (i % 8 * 200, 200 + r * 400 + i // 8 * 200)) for i, v in enumerate(d[4])]
        z.save(sys.argv[1])

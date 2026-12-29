"""Phoenix Vestal icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "abyss_harpooner"))
from sssr_tools import *
RIM, RED, SILK, GILT, PALE, FIRE, EMBER = (226, 92, 62), (190, 40, 44), (246, 240, 228), (232, 170, 60), (255, 240, 170), (255, 150, 44), (196, 48, 30)
HAIR, SKIN, ASH, SOOT, BRONZE = (132, 58, 38), (240, 196, 160), (166, 158, 160), (44, 26, 34), (178, 112, 58)
TEMPLE = (EMBER, (255, 156, 44), (255, 236, 140))       # the calm fire of the temple: vermilion, gold, pale gold
STILL = {"vestal_house_call": 7, "vestal_burnt_offerings": 8, "vestal_temple_censer": 8, "vestal_burning_sleeves": 5, "vestal_eggshell": 9, "vestal_ash_is_only_a_pause": 3, "vestal_ashes_sing_again": 9, "vestal_nest_of_a_thousand_years": 9}
def done(s): return finish(s, GILT)
FACE = ["........GRRG........", "...GG..GGRRGG..GG...", ".hHGRG.GGGGGG.GRGHh.", "hHHGGGhGgGGgGhGGGHHh", "HHHHHHHHHHHHHHHHHHHH", "HHhHHHHHhHHhHHHHhHHd", "GRHHHHSSSSSSSSHHHHGR", "RGHHHSSSSFFSSSSHHHRG", "GRHHSSSSSFFSSSSSHHGR", "rGHHSkkkSSSSkkkSHHGr", "r.HHSWYKSSSSKYWSHH.r", "G.HHSWYKSSSSKYWSHH.G", ".HHHpSSSSssSSSSpHHH.",
        ".HHHsSSSSSSSSSSsHHd.", ".HHHhsSSSMMSSSsHHHd.", "HHHHhRsSSSSSSsRhHHHd", "HHHHRRRGssssGRRRHHHd", "HHhRRRRGGssGGRRRRHHd"]
FC = {"H": HAIR, "h": (182, 88, 52), "d": (84, 34, 32), "S": SKIN, "s": (206, 146, 116), "p": (240, 160, 134), "F": (226, 70, 40), "G": GILT, "g": dim(GILT, .35), "R": (222, 56, 48), "r": (140, 28, 40), "k": (90, 40, 34), "K": (120, 62, 24), "W": W, "Y": (244, 160, 40), "M": (184, 70, 66)}
MINI = ["..G.RG.G..", ".HGGGGGGH.", "HHHHHHHHHH", "HHSSFFSSHH", "HHYSSSSYHH", ".HSSSSSSH.", ".HsSMMSsH.", "HHRGssGRHH"]
SHUT = {"S": SKIN}


def warm(kind, f=0, hi=(150, 62, 52), lo=(50, 18, 36), mid=(16, 16), R=20): return sky(kind, RIM, f, hi, lo, mid, R)
def bowl(p, x, y, w=8, h=6, c=GILT):                     # the golden bowl: lotus leaves round the cup, a ruby in front
    p.poly([(x - w, y), (x + w, y), (x + w * .74, y + h * .7), (x + w * .34, y + h), (x - w * .34, y + h), (x - w * .74, y + h * .7)], c); p.poly([(x + w * .2, y), (x + w, y), (x + w * .74, y + h * .7), (x + w * .34, y + h)], dim(c, .3)); p.rect(x - w - .8, y - 1, x + w + .8, y + 1, PALE, .8); p.rect(x + w * .3, y - 1, x + w + .8, y + 1, c, .8); p.rect(x - w * .44, y + h - .6, x + w * .44, y + h + 1.2, dim(c, .2), .5)
    [p.poly([(x + v * w * .62 - w * .24, y + 1.6), (x + v * w * .62, y + h * .84), (x + v * w * .62 + w * .24, y + 1.6)], lit(c, .5) if v < 1 else c) for v in (-1, 0, 1)]
def wing(p, x, y, v, up, L=10, n=5, cs=TEMPLE):          # one wing of fire: feathers from the shoulder (x, y); v = side, up = -1 (down) .. 1 (high)
    for i in range(n):
        u = i / (n - 1); a = pi / 2 + (1.15 * up + .25) - u * (.95 + .25 * up); r = L * (1 - .42 * u); P = at(x, y, a); q = [P(0), P(r * .6, -1.5), P(r, 0), P(r * .6, 1.5)]; q = [(x + v * (X - x), Y) for X, Y in q]; p.poly(q, (cs[2], lit(cs[1], .3), cs[1], cs[1], cs[0])[min(4, i * 5 // n)])
def flame(p, x, y, h, w, t): tongue(p, x, y, h, w, t, TEMPLE)


# ---------------------------------------------------------------- Extra: still
def little_wings(f):                                     # the small round phoenix pulls at the white sleeve: hurry up
    s = warm("Extra", hi=(206, 96, 74), lo=(86, 28, 48), mid=(20, 14)); p = Pen(); p.poly([(2, 12), (13, 15.4), (15, 18), (13.6, 23), (2, 28)], SILK); p.poly([(2, 20), (14, 20.4), (13.6, 23), (2, 28)], (206, 192, 190)); p.line([(10.6, 15), (11, 24)], RED, 2); p.line([(12.8, 15.4), (13, 23)], GILT, 1.6); s.put(p); p = Pen(); wing(p, 22, 14, -1, 1, 10.4, 4); s.put(p)
    p = Pen(); [band(p, bez((25, 19), (30, 21 + i * 2), (27.6, 27 + i), 8), 2.4 - .5 * i, .9, c) for i, c in enumerate(TEMPLE[:2])]; s.put(p); p = Pen(); p.oval(21.6, 16.6, 6, FIRE); p.oval(21, 16, 5, (255, 190, 70)); p.oval(20, 18.6, 3, PALE); p.poly([(21, 10.6), (20, 5.6), (23, 8.4), (24.6, 5), (25, 10.8)], EMBER); s.put(p); p = Pen(); p.poly([(16.8, 15.4), (12.8, 18.4), (17, 19)], (226, 100, 40)); s.put(p); p = Pen(); wing(p, 24, 16, 1, .7, 7.4, 4); s.put(p)
    d = ImageDraw.Draw(s.im); d.rectangle((18, 13, 19, 14), fill=K); d.point((18, 13), fill=W); [d.line(q, fill=(255, 214, 160)) for q in ((25, 25, 27, 25), (5, 6, 9, 6), (4, 9, 7, 9))]; return done(s)
def never_cold(f):                                       # the bird asleep in its bowl on the warm ash, head under the wing, tail feathers over the rim
    s = warm("Extra", hi=(226, 130, 70), lo=(82, 28, 40), mid=(16, 15), R=17); p = Pen(); [band(p, bez((22, 15), (28.6, 13 + i * 2.6), (26.4 + i * .8, 24 + i), 9), 2.6, 1, c) for i, c in enumerate((EMBER, (255, 156, 44)))]; s.put(p); p = Pen(); p.oval(15.6, 13.6, 8.6, EMBER, 7); p.oval(15.2, 13, 7.8, FIRE, 6.2); p.oval(14, 11.6, 5.6, (255, 200, 84), 3.8); s.put(p)
    p = Pen(); [p.poly([(8 + i * 1.2, 9.6 + i * 2), (21 - i * .4, 10.4 + i * 2.2), (23.4 - i * 1.2, 14.6 + i * 1.6), (10 + i, 13.6 + i * 1.6)], (EMBER, FIRE, (255, 196, 80))[i]) for i in range(3)]; s.put(p); p = Pen(); p.ball(10.4, 13.6, 3.7, (255, 190, 70)); p.poly([(8.8, 10.8), (6.4, 7.6), (10.4, 9.4), (10.8, 6.4), (12.6, 10.6)], EMBER); p.poly([(8, 14.4), (4.6, 16), (8.8, 16.6)], (226, 100, 40)); s.put(p)
    p = Pen(); bowl(p, 16, 19, 10.4, 7); s.put(p); p = Pen(); p.ball(16, 23, 1.7, (240, 60, 50)); s.put(p); d = ImageDraw.Draw(s.im); d.line((8, 14, 10, 14), fill=(120, 40, 24)); dots(s, [(9, 21), (10, 20)], W); [d.line(q, fill=PALE) for q in ((22, 5, 24, 5), (24, 5, 22, 7), (22, 7, 24, 7), (18, 6, 19, 6), (19, 6, 18, 7), (18, 7, 19, 7))]; return done(s)


# ---------------------------------------------------------------- Unique row
def keeps_house(f):                                      # she looks down at the fire she has kept every day; it rises and sinks in the bowl and lights the face; one slow blink
    g = .5 + .5 * sin(tau * s_t(f)); s = warm("Unique", f, mix((130, 48, 48), (214, 110, 60), g), (44, 16, 34), (16, 24), 24); rows = [v.replace("WYKSSSSKYW", "SSSSSSSSSS") if f in (12, 13) and i == 10 else v.replace("WYKSSSSKYW", "kkkSSSSkkk") if f in (12, 13) and i == 11 else v for i, v in enumerate(FACE)]
    px(s.im, rows, 6, 4, FC); q = s.im.load(); [q.__setitem__((x, y), mix(q[x, y][:3], (255, 176, 80), .5 * g * max(0, 1 - hypot(x - 16, y - 24) / 13)) + (255,)) for x in range(4, 28) for y in range(8, 28)]
    p = Pen(); [flame(p, 16 + v * 5.2, 25, 5.4 + 2.4 * sin(tau * (2 * s.t + .2 * i)), 5, s.t * 2 + i * .3) for i, v in enumerate((-1, 1))]; flame(p, 16, 25, 6 + 2 * g, 6.4, s.t * 2); s.put(p); p = Pen(); bowl(p, 16, 24.6, 9.4, 5.4); s.put(p); return done(s)
def s_t(f): return f / F


# ---------------------------------------------------------------- the seven attacks of the wheel
FRIEND = ["....bbbbbb....", "..bbBBBBBBbb..", ".bBBBBBBBBBBb.", ".BBBSSSSSSBBB.", "BBSSSSSSSSSSBB", "BSSKKSSSSKKSSB", "BSSSSSSSSSSSSB", ".SSSSSssSSSSS.", ".sSSKSSSSKSSs.", "..sSSKKKKSSs.."]
def house_call(f):                                       # the bird comes to a friend (0-3), circles low over the head, one long gold feather drops (5), touches (9), and the hurt face smiles; it flies on
    x = (22, 14, 7, 2, 0, 0, 0, 0, 0, 0, 0, -3, -8, -15, -22, 28)[f]; y = (-5, -3, -1, 0, 0, -1, 0, -1, 0, -1, -1, -3, -4, -5, -6, -6)[f]; up = (1, -.4)[f % 2] if f in (0, 1, 2, 3, 11, 12, 13, 14, 15) else (.9, .3, -.3, .3)[f % 4]; heal = 9 <= f <= 14; s = warm("Unique", f, (238, 176, 108) if heal else (176, 96, 80), (112, 48, 58), (16, 22), 22); FR = {"B": (92, 120, 84), "b": (140, 172, 112), "S": (226, 176, 136) if heal else (180, 150, 142), "s": (186, 130, 102), "K": (74, 38, 40)}
    rows = FRIEND if heal else FRIEND[:8] + [".sSSSKKKKSSs.", "..sSKSSSKSSs.."]; px(s.im, [r[:14].ljust(14, ".") for r in rows], 9, 18, FR); p = Pen(); wing(p, 14 + x, 11 + y, -1, up, 11, 5); wing(p, 18 + x, 11 + y, 1, up, 11, 5); s.put(p); p = Pen(); [band(p, bez((16 + x, 13 + y), (16 + v * 4 + x, 15 + y), (16 + v * 5 + x, 18.6 + y), 6), 1.8, .8, EMBER if v else GILT) for v in (-1, 1, 0)]; s.put(p)
    p = Pen(); p.oval(16 + x, 11.6 + y, 3.6, FIRE, 4.4); p.oval(15.6 + x, 12.4 + y, 2, PALE, 2.6); p.ball(16 + x, 6.8 + y, 2.6, (255, 190, 70)); p.poly([(14.6 + x, 5 + y), (13.6 + x, 1.4 + y), (16 + x, 3.6 + y), (18.4 + x, 1.4 + y), (17.6 + x, 5 + y)], EMBER); s.put(p); dots(s, [(15 + x, 7 + y), (17 + x, 7 + y)], K); dots(s, [(16 + x, 8 + y)], EMBER)
    if 5 <= f <= 9: w = (0, 1.6, 0, -1.6, 0)[f - 5]; q = bez((22 + w, 11 + (f - 5) * 2.6), (25 + w, 15 + (f - 5) * 2.4), (22, 19 + (f - 5) * 2), 8); p = Pen(); band(p, q, 1.4, 3.4, GILT); band(p, q, .6, 1.4, PALE); s.put(p)
    if f in (9, 10): glow(s, 16, 22, 7, (90, 70, 30)); dots(s, [(9, 17), (23, 16), (7, 22), (25, 23), (13, 16)], PALE)
    return done(s)
GLYPH = [".XX.XX.", "..XXX..", "XXXXXXX", "...X...", ".X.X.X.", "X..X..X", "...X...", ".XXXXX.", "...X...", "XXXXXXX"]
def offerings(f):                                        # a red strip with gold writing slaps onto the foe's brow (0-3), lights up sign by sign (4-7) and burns from the bottom to the top (8-13)
    y = (-22, -12, -4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, -28)[f]; b = (0,) * 7 + (2, 5, 8.6, 12, 15.6, 19, 22, 24, 0); b = b[f]; w = .8 * sin(tau * s_t(f) * 2) * (f < 3 or f == 15); s = warm("Unique", f, (120, 60, 74), (42, 18, 36)); s.paste(foe(16, 31, (214, 92, 84), arms=(.3, .3) if f < 11 else (2.4, 2.4), hurt=.75 if f == 3 else 0)); B = 27 - b
    if B > 5 and f != 14:
        p = Pen(); L = [(10 + w, 4 + y), (22 + w, 4 + y), (21.6 - w, 14 + y), (22 + w, min(27, B) + y), (10 + w, min(27, B) + y), (9.6 - w, 14 + y)]; p.poly(L, (214, 40, 44)); p.poly([(20 + w, 4 + y), (22 + w, 4 + y), (21.6 - w, 14 + y), (22 + w, min(27, B) + y), (20.4 + w, min(27, B) + y)], dim(RED, .3)); p.rect(10 + w, 4 + y, 22 + w, 5.4 + y, GILT); s.put(p); lit_n = max(0, min(10, (f - 3) * 2.6)); d = ImageDraw.Draw(s.im)
        for j, r in enumerate(GLYPH):
            for i, c in enumerate(r):
                Y = round(7 + j * 1.7 + y); X = round(12.4 + i + w); c == "X" and 3 < Y < min(27, B) - .5 and d.rectangle((X, Y, X, Y + (1 if j in (3, 6, 8) else 0)), fill=(255, 250, 190) if j < lit_n else (255, 176, 60))
        if b: p = Pen(); [flame(p, 10.6 + i * 2.8, B + 2.4, 6.4 + 2 * ((i + f) % 2), 4.2, f / 4 + i * .3) for i in range(5)]; s.put(p)
    if f > 8: dots(s, [(9 + i * 3 + (f % 2), 27 - (i * 5 + f * 3) % 20) for i in range(6)], ASH)
    return done(s)
def censer(f):                                           # a bronze censer on lion feet sets down with a clang (0-3), the phoenix on the lid; red-gold smoke pours out, falls and rolls over the ground
    y = (-24, -13, -4, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, -30)[f]; k = max(0, min(1, (f - 3) / 5)) * (1 if f < 13 else (15 - f) / 3); s = warm("Unique", f, (196, 112, 84), (70, 26, 46), (16, 12), 22); d = ImageDraw.Draw(s.im); d.rectangle((4, 26, 27, 27), fill=(104, 48, 52)); C1, C2 = ((150, 46, 44), (222, 110, 58), (255, 190, 104)), ((186, 70, 48), (246, 150, 74), (255, 220, 150))
    if k: p = Pen(); puffs(p, [(16 + v * (4 + 9 * k * u), 9 + 15 * u * u + sin(tau * (s.t * 2 + u + v * .1)), 2 + 2.6 * u * k) for v in (-1, 1) for u in (.3, .55, .8, 1)], C1); s.put(p)
    p = Pen(); [p.limb([(16 + v * 5, 20 + y), (16 + v * 7.4, 23 + y), (16 + v * 6, 27 + y)], BRONZE, 2.6) for v in (-1, 1)]; p.limb([(16, 20 + y), (16, 26.6 + y)], dim(BRONZE, .3), 2.6); s.put(p); p = Pen(); p.poly([(6.4, 13 + y), (25.6, 13 + y), (24.6, 18.4 + y), (20.6, 22 + y), (11.4, 22 + y), (7.4, 18.4 + y)], BRONZE); p.poly([(19, 13 + y), (25.6, 13 + y), (24.6, 18.4 + y), (20.6, 22 + y), (17, 22 + y)], dim(BRONZE, .32)); p.poly([(7.6, 14 + y), (10.4, 14 + y), (10.8, 18 + y), (12.6, 21 + y), (11.4, 21.4 + y), (8.4, 18.2 + y)], lit(BRONZE, .5)); [p.limb([(16 + v * 9.4, 14 + y), (16 + v * 11.4, 11 + y), (16 + v * 9.6, 8.4 + y)], BRONZE, 1.8) for v in (-1, 1)]; p.rect(5.6, 11.6 + y, 26.4, 14 + y, GILT, .8); p.rect(6, 11.6 + y, 20, 12.6 + y, PALE, .4); s.put(p)
    p = Pen(); p.poly([(8.6, 11.4 + y), (10.6, 7.6 + y), (16, 6 + y), (21.4, 7.6 + y), (23.4, 11.4 + y)], lit(BRONZE, .12)); [p.rect(x, 8.6 + y, x + 2, 10.6 + y, (255, 200, 90) if k > .2 else SOOT) for x in (11, 15, 19)]; s.put(p); p = Pen(); wing(p, 15.6, 5.6 + y, -1, .9, 5.4, 3, (BRONZE, GILT, PALE)); wing(p, 16.4, 5.6 + y, 1, .9, 5.4, 3, (BRONZE, GILT, PALE)); p.ball(16, 4.4 + y, 1.8, GILT); s.put(p); px(s.im, ["K.K", ".K.", "K.K"][:0] or ["G"], 16, 16 + y, {"G": (240, 60, 50)}, False); d = ImageDraw.Draw(s.im); 0 < 17 + y < 24 and d.rectangle((15, 16 + y, 16, 17 + y), fill=(240, 60, 50))
    if k: p = Pen(); puffs(p, [(5 + i * 3.8 + 1.4 * sin(tau * (s.t + i * .3)), 27 - .8 * sin(tau * (s.t * 2 + i * .37)), (1.4 + 2 * k) * (.8 + .2 * (i % 3))) for i in range(7)], C2); s.put(p)
    if f == 3: dots(s, [(5, 24), (3, 22), (27, 24), (26, 21), (7, 25)], PALE)
    return done(s)
def sleeves(f):                                          # she swings the wide white sleeves, first left (0-7), then right (8-15): a broad band of silk flies round her and turns to golden fire on the way
    k = f % 8; v = -1 if f < 8 else 1; s = warm("Unique", f, (150, 62, 66), (48, 18, 42), (16, 14), 20); X = lambda x: 16 + v * (x - 16)
    q = bez((18, 24), (31, 25), (27.4, 13), 12) + bez((27.4, 13), (24, 3), (14, 6.4), 12)[1:] + bez((14, 6.4), (3, 9), (5, 20), 10)[1:]; n = len(q) - 1; a, b = (0, 0, 0, 0, .1, .3, .55, .8)[k], (.12, .4, .7, .95, 1, 1, 1, 1)[k]; p = Pen()
    def ribbon(w0, sh, cs):
        for i in range(int(a * n), int(b * n)):
            u = i / n; w = w0 * min(1, .5 + u * 1.6) * min(1, (b * n - i) / 4 + .25); (x0, y0), (x1, y1) = q[i], q[i + 1]; L = hypot(x1 - x0, y1 - y0) or 1; nx, ny = (y1 - y0) / L, -(x1 - x0) / L; w2 = w * (1 + .16 * sin(i * .9 + f)); c = cs[0] if u < .4 else cs[1] if u < .52 else cs[2] if u < .74 else cs[3]
            p.poly([(X(x0 + nx * (sh - w2)), y0 + ny * (sh - w2)), (X(x1 + nx * (sh - w2)), y1 + ny * (sh - w2)), (X(x1 + nx * (sh + w2)), y1 + ny * (sh + w2)), (X(x0 + nx * (sh + w2)), y0 + ny * (sh + w2))], c)
    ribbon(3.4, 0, (SILK, PALE, FIRE, EMBER)); ribbon(1, -1.7, ((206, 192, 196), GILT, EMBER, (150, 34, 34))); ribbon(1, .9, (W, W, (255, 220, 110), FIRE)); s.put(p)
    if b > .7: x, y = q[int(b * n) - 1]; p = Pen(); [flame(p, X(x + dx), y + 4 + dy, 6, 3.6, f / 4 + dx) for dx, dy in ((-2, 0), (2, 1), (0, 2.4))]; a < .7 and s.put(p, False)
    p = Pen(); w = v * (1, 1.4, 1, .4, 0, -.2, 0, .4)[k]; p.poly([(12.8 + w, 21), (19.2 + w, 21), (21.4, 28), (10.6, 28)], RED); p.poly([(15 + w, 21), (17 + w, 21), (17.8, 28), (14.2, 28)], SILK); p.line([(16 - v * 3 + w, 22), (16 - v * 5.4, 26.4)], SILK, 3); p.line([(16 + v * 2.4 + w, 21.6), (16 + v * 4.6, 23.4)], SILK, 3); s.put(p); px(s.im, MINI, 11 + w, 13, FC); return done(s)
def lifted(f):                                           # large as an eagle, the phoenix holds her by the shoulders; deep wing beats, feet off the ground, gown and tail plumes blow
    a = tau * s_t(f) * 2; up = .55 + .75 * cos(a); y = 1.3 * sin(a); s = warm("Unique", f, (255, 196, 128), (196, 86, 76), (16, 6), 26); d = ImageDraw.Draw(s.im); [d.line((x, Y, x, Y + 3), fill=(255, 232, 186)) for i in range(6) for x, Y in [(5 + i * 4.4, 30 - (i * 11 + f * 5) % 30)] if 4 < Y < 25]
    p = Pen(); wing(p, 13, 9 + y, -1, up, 13, 6); wing(p, 19, 9 + y, 1, up, 13, 6); s.put(p); p = Pen(); [band(p, bez((16 + v * 2, 11 + y), (16 + v * 9, 16 + y), (16 + v * (9 + sin(a + v)), 25 + y), 8), 2, .8, c) for v, c in ((-1, EMBER), (1, EMBER))]; s.put(p); w = sin(a + 1)
    p = Pen(); p.poly([(12.6, 20 + y), (19.4, 20 + y), (21.6 + w, 28 + y), (16 + w * .6, 26.6 + y), (10.6 + w, 28 + y)], RED); p.poly([(15, 20 + y), (17, 20 + y), (17.6 + w, 27 + y), (14.6 + w, 27 + y)], SILK); p.line([(10.8 + w, 27.4 + y), (16 + w * .6, 26 + y), (21.4 + w, 27.4 + y)], GILT, 1.2); [p.poly([(16 + v * 2.6, 19 + y), (16 + v * 6.4, 20 + y), (16 + v * 7.6, 25 + y), (16 + v * 4, 23.6 + y)], SILK if v < 0 else dim(SILK, .2)) for v in (-1, 1)]; s.put(p); px(s.im, MINI, 11, 12 + y, FC)
    p = Pen(); [p.poly([(16 + v * 4.6, 17.6 + y), (16 + v * 7.4, 17 + y), (16 + v * 6.6, 20.8 + y), (16 + v * 5, 21 + y)], GILT) for v in (-1, 1)]; s.put(p); p = Pen(); p.oval(16, 8.4 + y, 4.2, FIRE, 3.6); p.oval(15.6, 9.4 + y, 2.6, PALE, 2); p.ball(16, 4.8 + y, 2.6, (255, 190, 70)); p.poly([(14.4, 3.4 + y), (13.6, y), (16, 1.8 + y), (18.4, y), (17.6, 3.4 + y)], EMBER); s.put(p); dots(s, [(15, 5 + y), (17, 5 + y)], K); return done(s)
def eggshell(f):                                         # an egg as tall as a door closes from the ground up (0-4), light and a small shadow move inside; a crack (9), the top goes off like a hat (11), the shell falls open
    g = (.12, .4, .7, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, .6, .25)[f]; top = (0,) * 11 + (3, 8, 14, 30, 30); top = top[f]; j = (0, .6, 0, -.6)[f % 4] if 7 < f < 11 else 0; s = warm("Unique", f, (238, 150, 84) if 10 < f < 14 else (170, 78, 68), (62, 22, 42), (16, 17), 19); E = Pen(); E.oval(16 + j, 16.4, 9.8, (230, 206, 178), 11.4); E.oval(15.2 + j, 15.8, 8.8, SILK, 10.6); E.oval(13.4 + j, 11.4, 3.6, W, 4.6)
    [E.line([(6 + j + i * 3.4, y0 + (2.4 if i % 2 else 0)) for i in range(7)], c, w) for y0, c, w in ((10.4, RED, 1.6), (20.4, RED, 1.6))]; E.rect(5 + j, 14.8, 27 + j, 16, GILT); E.rect(5 + j, 18.4, 27 + j, 19.4, GILT); [E.ball(9.4 + j + i * 4.4, 17.2, 1.5, RED if i % 2 else GILT) for i in range(4)]; [E.poly([(13.4 + j + v * 3, 25.4), (16 + j + v * 3, 22.8), (18.6 + j + v * 3, 25.4)], GILT) for v in (-1, 0, 1)]; L = shrink(E.im); a = np.asarray(L).copy()
    if g < 1: a[: int(28 - 24 * g)] = 0
    lo = Image.fromarray(a, "RGBA")
    if top or f in (9, 10):
        yy, xx = np.mgrid[:32, :32]; cut_ = yy < 12 + np.where(xx // 2 % 2, 1.6, -.6); u = a.copy(); u[~cut_] = 0; b = a.copy(); b[cut_] = 0; lo = Image.fromarray(b, "RGBA"); hi = Image.fromarray(u, "RGBA")
    if top: p = Pen(); wing(p, 14, 13, -1, .8, 9, 4); wing(p, 18, 13, 1, .8, 9, 4); p.ball(16, 11.4, 3.4, (255, 190, 70)); p.poly([(14, 9.4), (13, 5.4), (16, 7.4), (19, 5.4), (18, 9.4)], EMBER); f < 14 and s.put(p); f < 14 and dots(s, [(15, 11), (17, 11)], K); f < 14 and dots(s, [(16, 12)], EMBER)
    s.paste(lo, 0, 4 * (f == 14)); d = ImageDraw.Draw(s.im)
    if top and top < 28: s.paste(turn(hi, -top * 3, 16, 8), top * .5, -top * .55)
    if f in (9, 10): s.paste(hi); [d.point((x, 11 + (x // 2 % 2) * 2), fill=(120, 50, 40)) for x in range(7, 25 if f == 10 else 16)]
    if 3 <= f <= 8: k = .5 + .5 * sin(tau * f / 5); q = s.im.load(); [q.__setitem__((x, y), mix(q[x, y][:3], (255, 170, 70), .5 * k * max(0, 1 - hypot(x - 16, y - 17) / 9)) + (255,)) for x in range(7, 26) for y in range(6, 28)]
    if g < 1 and f < 3: Y = int(28 - 24 * g); w = 9.8 * max(.2, 1 - ((Y - 16.4) / 11.4) ** 2) ** .5; d.line((16 - w, Y, 16 + w, Y), fill=PALE); glow(s, 16, Y, 3, (60, 40, 10))
    return done(s)
def lanterns(f):                                         # a tall paper lantern fills with light and goes up, the next one follows: the loop never ends; two small ones far away
    s = warm("Unique", f, (72, 54, 112), (24, 18, 54), (16, 26), 26); d = ImageDraw.Draw(s.im); [d.point(v, fill=(214, 200, 240)) for v in ((6, 6), (12, 5), (25, 8), (9, 14))]
    def lamp(x, y, k, i):
        w = .8 * sin(tau * (s.t + i * .3)); b = .5 + .5 * sin(tau * (s.t * 2 + i * .4)); p = Pen(); p.poly([(x - 5 * k + w, y - 8 * k), (x + 5 * k + w, y - 8 * k), (x + 6.6 * k, y - 2 * k), (x + 5 * k, y + 7 * k), (x - 5 * k, y + 7 * k), (x - 6.6 * k, y - 2 * k)], (255, 214, 140)); p.poly([(x + 2 * k + w, y - 8 * k), (x + 5 * k + w, y - 8 * k), (x + 6.6 * k, y - 2 * k), (x + 5 * k, y + 7 * k), (x + 2.6 * k, y + 7 * k), (x + 3.6 * k, y - 2 * k)], (240, 166, 90)); p.oval(x - .6 * k, y + 3 * k, 3.4 * k, mix((255, 236, 170), W, b), 3.8 * k); p.rect(x - 5.4 * k, y + 6 * k, x + 5.4 * k, y + 7.6 * k, RED); k > .6 and p.line([(x - 5 * k + w, y - 8 * k), (x + 5 * k + w, y - 8 * k)], RED, 1.4); s.put(p)
        if k > .6: p = Pen(); band(p, bez((x + 2.6 * k + w, y - 5.4 * k), (x - 5 * k, y - 3 * k), (x - .4 * k, y + 1 * k), 8), 1.6, 2.4, (214, 44, 40)); band(p, bez((x - .4 * k, y + 1 * k), (x + 3 * k, y + 2.4 * k), (x - 2.6 * k, y + 4.6 * k), 6), 2.4, .8, (214, 44, 40)); s.put(p, False); glow(s, x, y + 3 * k, 5, (40, 24, 6))
        p = Pen(); flame(p, x, y + 9.4 * k, 3.4 * k, 3 * k, s.t * 2); s.put(p, False)
    lamp(6.4, 34 - (f * 1.5 + 14) % 40, .42, 1); lamp(26.4, 36 - (f * 1.5 + 34) % 42, .42, 2); u = 1 - 2 * ((f + 2) % 16) / 16; lamp(16 + sin(tau * s.t), 15.4 + 30 * u * abs(u) ** .7, 1.06, 0); return done(s)


# ---------------------------------------------------------------- Ultimate row
def only_a_pause(f):                                     # her face is grey ash, eyes shut (0); a seam of fire climbs over it and she is alive again, eyes of gold (3-10); she smiles, burns down, and it begins again
    y = (27, 24, 20, 15, 10, 5, 0, 0, 0, 0, 0, 8, 14, 20, 25, 28)[f]; s = sky("Ultimate", RIM, f, mix((120, 96, 110), (255, 190, 96), 1 - y / 28), mix((50, 40, 58), (170, 44, 40), 1 - y / 28), (16, 14), 20); live = Image.new("RGBA", (32, 32)); p = Pen(); k = 1 - y / 28
    if k > .3: wing(p, 12, 18, -1, .8, 18 * min(1, k + .1), 6); wing(p, 20, 18, 1, .8, 18 * min(1, k + .1), 6); s.put(p)
    glowing = {**FC, "Y": (255, 236, 120), "K": (255, 200, 60), "W": (255, 250, 214)}; px(live, FACE, 6, 7, glowing); dead = Image.new("RGBA", (32, 32)); px(dead, [r.replace("WYKSSSSKYW", "SSSSSSSSSS") if i == 10 else r.replace("WYKSSSSKYW", "KKKSSSSKKK") if i == 11 else r for i, r in enumerate(FACE)], 6, 7, {k: mix((74, 66, 76), (206, 200, 200), (sum(c) / 765) ** .8) for k, c in FC.items()})
    a, b = np.asarray(live).copy(), np.asarray(dead).copy(); yy, xx = np.mgrid[:32, :32]; e = y + 1.5 * np.sin(xx * 1.1 + f); m = yy >= e if f < 11 else yy < e; m = yy >= e if f < 11 else yy >= e; a[~m] = 0; b[m] = 0; s.paste(Image.fromarray(b, "RGBA")); s.paste(Image.fromarray(a, "RGBA")); q = s.im.load()
    if 2 < y < 27: [q.__setitem__((x, int(e[0, x]) + o), c + (255,)) for x in range(5, 27) for o, c in ((-1, FIRE), (0, PALE), (1, (255, 196, 80))) if 3 < int(e[0, x]) + o < 28]; p = Pen(); [flame(p, 6 + i * 3.4, e[0, 6 + int(i * 3.4)] + .6, 4.4 + (i + f) % 3, 3.4, f / 4 + i * .3) for i in range(7)]; s.put(p, False)
    f > 10 and dots(s, [(5 + i * 3.1, 4 + (i * 7 + (15 - f) * 4) % 18) for i in range(8)], (206, 198, 200)); return done(s)


# ---------------------------------------------------------------- the three attacks of the Ultimate
def sing_again(f):                                       # a heap of ash hums (0-3), out of it the great bird rises (4-8), wings high like the arms of a lyre, singing; it bows and burns down
    g = (0, 0, .08, .2, .45, .7, .9, 1, 1.04, 1.02, 1, 1, .9, .6, .3, .1)[f]; hum = sin(tau * s_t(f) * 4); s = sky("Ultimate", RIM, f, mix((112, 84, 104), (255, 214, 130), g), mix((40, 28, 48), (176, 58, 52), g), (16, 12), 21); d = ImageDraw.Draw(s.im); Y = lambda y: 27 - (27 - y) * g
    if g < .3: [d.arc((16 - r, 23 - r * .8, 16 + r, 23 + r * .8), 180, 360, fill=mix((255, 214, 130), (90, 60, 80), r / 15)) for r in (6 + f % 4 * 2, 11 + f % 4 * 2)]
    else:
        w = .5 * hum
        for v in (-1, 1):
            p = Pen()
            for i, (c, ln) in enumerate(((EMBER, 1), (FIRE, .86), ((255, 196, 80), .7), (PALE, .54))): q = bez((16 + v * 3, Y(18)), (16 + v * (15 - i * 1.6), Y(17 - i)), (16 + v * (8.6 - i * .9 + w), Y(4 + i * 2.2)), 12); band(p, q, 4 - i * .5, 1.4, c); q2 = q[-1]; p.poly([(q2[0] - 1.4, q2[1] + 1), (q2[0] + v * 3.4, q2[1] - 2.6), (q2[0] + 1.4, q2[1] + 1.6)], c)
            s.put(p)
        p = Pen(); [band(p, bez((16, Y(20)), (16 + v * 3, Y(23)), (16 + v * 7, Y(25)), 6), 2, 1, GILT) for v in (-1, 1)]; s.put(p); p = Pen(); p.poly([(16, Y(8)), (20.4, Y(14)), (19.6, Y(21)), (16, Y(26)), (12.4, Y(21)), (11.6, Y(14))], FIRE); p.poly([(16, Y(11)), (18.4, Y(15)), (17.6, Y(20)), (16, Y(23)), (14.4, Y(20)), (13.6, Y(15))], PALE); s.put(p)
        p = Pen(); p.ball(16, Y(8.4), 3.4, (255, 190, 70)); [p.poly([(16 + v * 1.4, Y(6)), (16 + v * 3.6, Y(1.6)), (16 + v * 3, Y(6.6))], EMBER) for v in (-1, 0, 1)]; p.poly([(15, Y(5.4)), (16, Y(.6)), (17, Y(5.4))], RED); s.put(p); dots(s, [(15, Y(8.6)), (17, Y(8.6))], K); dots(s, [(16, Y(10.4))], EMBER); g > .8 and f % 3 < 2 and dots(s, [(16, Y(11.4))], (120, 30, 30))
    p = Pen(); h = 6.4 - 2.4 * min(1, g); p.poly([(4, 28), (8, 28 - h * .6), (12, 28 - h), (17, 28 - h * 1.1), (21, 28 - h * .7), (28, 28)], ASH); p.poly([(4, 28), (8, 28 - h * .6), (12, 28 - h), (14, 28 - h * .9), (10, 28)], (206, 200, 202)); s.put(p); dots(s, [(9 + (i * 5 + f) % 14, 26 - i % 2) for i in range(4)], FIRE if g < .4 else PALE); g > .6 and dots(s, [(5 + (i * 7) % 22, 4 + (i * 9 + f * 3) % 21) for i in range(5)], PALE); return done(s)
def nest(f):                                             # twigs fly in and wind round and round into one great nest (0-5), an ember falls in (6), a tall gentle flame stands in it (8-12), it glows to the end and falls apart
    g = (.1, .3, .55, .8, 1, 1, 1, 1, 1, 1, 1, 1, 1, .8, .5, .25)[f]; h = ((0,) * 7 + (.35, .75, 1, 1.05, 1, .8, .4, .1, 0))[f]; s = sky("Ultimate", RIM, f, mix((176, 156, 200), (255, 208, 140), h), mix((70, 52, 100), (150, 60, 70), h), (16, 10), 22); C = lambda c: mix(c, (255, 120, 40), h * (f > 8) * .35); BR = ((112, 70, 52), (156, 102, 62), (200, 146, 86), (244, 200, 112)); r = random.Random(4); y0 = 18.6
    def ring_(p, half):                                  # short twigs laid round the bowl, the lit ones on top; half 1 = near side
        for i in range(int(84 * g)):
            a, k = r.uniform(0, pi) + (0 if half else pi), r.uniform(0, 1); rx, ry = 9.4 + 3 * sin(k * pi) - 2.2 * k * half, 3.4 + 1.2 * k; y = y0 + (7.4 * k if half else -1.4 * k); d = .2 + r.uniform(0, .16); q = [(16 + rx * cos(a + e), y + ry * sin(a + e) + r.uniform(-.5, .5)) for e in (-d, 0, d)]; p.line(q, C(BR[(0, 1, 1, 2, 2, 3)[i % 6] if k < .6 or not half else (0, 0, 1, 1, 2, 0)[i % 6]]), 1.2)
    p = Pen(); [p.line([(16 + 10 * cos(a), y0 + 3 * sin(a)), (16 + 14.4 * cos(a), y0 + 3 * sin(a) - z)], C(BR[1]), 1.2) for a, z in ((-.2, 3), (pi + .25, 3.4), (-.7, 4.4), (pi + .8, 4))] if g > .7 else None; p.oval(16, y0, 11 * (.5 + .5 * g), C(BR[0]), 4); ring_(p, 0); p.oval(16, y0 + .6, 8, mix((66, 34, 44), (255, 170, 60), h), 2.4); s.put(p)
    if f in (4, 5, 6): p = Pen(); p.ball(16, 6 + (f - 4) * 5, 2.4, FIRE); s.put(p); glow(s, 16, 6 + (f - 4) * 5, 4, (60, 30, 8))
    if h: p = Pen(); t = s.t * 2; [tongue(p, 16 + x, y0 + 1.4, H * h, w, t + i * .27, TEMPLE) for i, (x, H, w) in enumerate(((-2.8, 8.6, 5), (2.8, 8.6, 5), (0, 15.4, 6.6)))]; s.put(p); glow(s, 16, 12, 6 * h, (30, 16, 4))
    p = Pen(); k = .55 + .45 * g; p.poly([(16 + 11.4 * k * cos(a), y0 + 1 + (10.4 if sin(a) > .02 else 0) * sin(a) * k) for a in (pi * i / 16 for i in range(17))], C(BR[0])); p.oval(16, y0 - .4, 7.6, (0, 0, 0), .1); ring_(p, 1); s.put(p)
    if f < 4 or f > 13: p = Pen(); [p.line([(X, Y), (X + 4, Y + (2 if i % 2 else -2))], BR[1 + i % 3], 1.5) for i in range(6) for X, Y in [((i * 9 + f * 5) % 22 + 4, (i * 5 + f * 3) % 10 + 5)]]; s.put(p)
    return done(s)
def tail_feathers(f):                                    # seen from behind: the great bird glides away over us, its seven long plumes with calm eyes of fire sweep down in slow waves
    s = sky("Ultimate", RIM, f, (244, 190, 150), (92, 40, 96), (16, 5), 26); t = s.t; up = .3 + .35 * sin(tau * t); p = Pen(); wing(p, 14.6, 10.6, -1, up, 13, 5); wing(p, 17.4, 10.6, 1, up, 13, 5); s.put(p)
    p = Pen(); E = (70, 14, 40)
    for v, ex, ey in ((-3, 11.4, 15.6), (3, 11.4, 15.6), (-2, 9, 21.4), (2, 9, 21.4), (-1, 5, 25.4), (1, 5, 25.4), (0, 0, 26.6)):
        w = 1.1 * sin(tau * (t + v * .16)); u = (v > 0) - (v < 0); q = bez((16 + v * .4, 10), (16 + u * ex * .5 - w, 10 + (ey - 10) * .3), (16 + u * ex + w, ey + .5 * w), 14); x, y = q[-1]; p.oval(x, y, 2.7, E); band(p, q, 1.6, 3.6, E); band(p, q, .8, 2.2, RED if v % 2 else (250, 168, 50)); p.oval(x, y, 2, (255, 214, 100)); p.oval(x, y + .1, 1, (190, 24, 50))
    s.put(p)
    p = Pen(); p.oval(16, 10.4, 2.8, FIRE, 4); p.oval(16, 11.4, 1.5, (255, 220, 120), 2.4); p.ball(16, 6.4, 2.2, (255, 200, 84)); p.poly([(15, 4.8), (16, 2), (17, 4.8)], RED); s.put(p); return done(s)


ICONS = [
    ("vestal_quick_little_wings", "Quick Little Wings", "Extra", "Passive. The small round phoenix pulls at her white sleeve.", little_wings),
    ("vestal_never_quite_cold", "Never Quite Cold", "Extra", "Passive. The bird asleep in the golden bowl, warm.", never_cold),
    ("vestal_the_fire_that_keeps_house", "The Fire That Keeps House", "Unique", "She watches the fire in the bowl, it lights her face. Wakes five passives and holds seven attacks.", keeps_house),
    ("vestal_house_call", "House Call", "Unique", "Attack. The bird visits a friend and drops one gold feather.", house_call),
    ("vestal_burnt_offerings", "Burnt Offerings", "Unique", "Attack. A red strip with gold writing sticks to a foe and burns from below.", offerings),
    ("vestal_temple_censer", "Temple Censer", "Unique", "Attack. A bronze censer sets down, red-gold smoke rolls over the ground.", censer),
    ("vestal_burning_sleeves", "Burning Sleeves", "Unique", "Attack. She swings the white sleeves, the silk turns to fire.", sleeves),
    ("vestal_lifted_by_the_shoulders", "Lifted by the Shoulders", "Unique", "Attack. Large as an eagle, the phoenix carries her.", lifted),
    ("vestal_eggshell", "Eggshell", "Unique", "Attack. A painted egg closes round them, and hatches.", eggshell),
    ("vestal_sky_lanterns", "Sky Lanterns", "Unique", "Attack. A paper lantern full of warm light goes up.", lanterns),
    ("vestal_ash_is_only_a_pause", "Ash Is Only a Pause", "Ultimate", "Her face is ash; fire climbs over it and she opens golden eyes. Wakes two passives and holds three attacks.", only_a_pause),
    ("vestal_ashes_sing_again", "Ashes Sing Again", "Ultimate", "Attack, the big one. The ash hums, and the great phoenix rises out of it.", sing_again),
    ("vestal_nest_of_a_thousand_years", "Nest of a Thousand Years", "Ultimate", "Attack. Branches weave a nest, one tall flame stands in it.", nest),
    ("vestal_seven_tail_feathers", "Seven Tail Feathers", "Ultimate", "Attack. The great bird glides over, seven plumes of fire sweep down behind it.", tail_feathers),
]
if __name__ == "__main__": run(HERE, ICONS, "Phoenix Vestal")

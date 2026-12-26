"""Stonehide Brute icons on the shared kit: Monolith Stance (Extra, still) and Canyon Heart (Unique, 16 frames). Scripted pixel art, preview only.
usage: python make_icons.py [out dir]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
from icon_kit import _codes
RUST, EMBER, HOT = (217, 128, 58), (255, 128, 36), (255, 214, 112)
CLAY = (168, 92, 54)
R4 = ((74, 61, 57), (111, 96, 87), (156, 138, 116), (196, 176, 144), (232, 216, 182))      # the rock ramp of his new skin
BRUTE = Look(skin=(214, 152, 108), hair=(104, 62, 40), eye=(176, 78, 12), top=(128, 74, 44), leg=(92, 58, 44), trim=R4[2], boot=R4[1])      # only the colours are used: his faces are drawn below
S32 = 32 * Z


def mask(pts): im = Image.new("L", (S32, S32)); ImageDraw.Draw(im).polygon([(x * Z, y * Z) for x, y in pts], fill=255); return np.asarray(im) > 0
def shove(m, d): q = np.pad(m, 16); return np.roll(q, (d, d), (0, 1))[16:-16, 16:-16]
def hewn(m, tone=2, bevel=1.0, cs=R4):                    # one block of stone: lit upper left edge, dark lower right edge, flat face
    b = int(bevel * Z); a = np.zeros((S32, S32, 4), np.uint8); a[m] = cs[tone] + (255,)
    a[m & ~shove(m, -b)] = cs[max(0, tone - 2)] + (255,); a[m & ~shove(m, b)] = cs[min(4, tone + 1)] + (255,); return Image.fromarray(a, "RGBA")
def heart(x, y, r):
    q = [tau * i / 60 for i in range(60)]; return [(x + r * (sin(v) ** 3), y - r * (13 * cos(v) - 5 * cos(2 * v) - 2 * cos(3 * v) - cos(4 * v)) / 15.4) for v in q]
def carved(outer, inner):                                 # the shipped icons' idea: a raised light rim round a sunken darker face
    im = hewn(outer, 3, 1.1); a = np.zeros((S32, S32, 4), np.uint8); b = int(1.1 * Z); a[inner] = R4[1] + (255,)
    a[inner & ~shove(inner, -b)] = R4[2] + (255,); a[inner & ~shove(inner, b)] = R4[0] + (255,); im.alpha_composite(Image.fromarray(a, "RGBA")); return im
def ground(s, awake=0):                                   # warm canyon brown, as on the shipped icons; brighter with rays while the heart is open
    q = s.im.load()
    for y in range(32):
        for x in range(32): r = hypot(x - 17, y - 12) // 2 * 2 / 19 - (.22 * awake if sin(8 * np.arctan2(y - 12, x - 17) + tau * s.t) > .2 else 0); q[x, y] = mix(mix((86, 48, 28), (150, 66, 24), awake), (22, 13, 12), r) + (255,)
def stone(p, im, dx=0, dy=0): q = Image.new("RGBA", p.im.size); q.paste(im, (int(dx * Z), int(dy * Z))); p.im.alpha_composite(q)


WARM = ((58, 38, 32), (108, 74, 54), (150, 106, 74), (190, 146, 104))                       # his own stone (hands, shoulders): darker and browner than the carved slab and heart
SKIN = {**_codes(BRUTE), "L": (158, 100, 62), "b": (52, 26, 20), "G": R4[4], "g": R4[3], "k": R4[0], "F": (236, 212, 168), "f": (170, 132, 92), "x": (140, 50, 40), "T": W, "M": (92, 26, 28)}
def face(s, x, y, f):                                     # his bust, pixel by pixel: heavy brow, scar over the cheek, the stone jaw, the fur collar
    awake, push = 4 <= f < 14, 3 <= f <= 5; c = dict(SKIN)
    if awake: c.update(W=(255, 186, 50), B=W)
    mid = ["HbbbbSbbbbD", "HSSWBSSWBxD", "kkkkSSSSxsD", "GGgkTTTTxs.", "GgRkMMMMSs.", "gRRkSSSSss."] if push else ["HbbbSSSbbbD", "HSSWBSSWBxD", "kkkkSSSSxsD", "GGgkSSSSxs.", "GgRkSMMMSs.", "gRRkSSSSss."]
    px(s.im, [".L..L......", "LLLLHHHH.H.", "LHLHHHHHHDD", "HHDHHDHHDHD"] + mid + ["fFfFfFfFfFf"], x, y, {**c, "R": R4[2]})
def bigfist(s, x, y, hot):                                # uppercut fist: four knuckles, thumb across the front, narrow wrapped wrist, forearm leaning in from the lower right
    rows = ["...LL.LL...", "LLjLRjLRjL.", "LRjRRjRRjr.", "LRjRrjRrjr.", ".LLLLLLrjr.", ".LRRRRRrr..", "...CCCCc...", "...LRRrd...", "....LRRrd..", "....LRRrd..", ".....LRRrd.", ".....LRRrd."]
    px(s.im, rows, x, y, {"L": WARM[3], "R": WARM[2], "r": WARM[1], "d": WARM[0], "j": mix(WARM[0], EMBER, hot), "C": CLAY, "c": dim(CLAY)})


# ---------------------------------------------------------------- Monolith Stance
def rim(im):                                              # the plain Extra rim, but in his full rust orange (the kit greys it)
    d = ImageDraw.Draw(im); lo = mix(RUST, (70, 26, 14), .5); d.rectangle((1, 1, 30, 30), outline=RUST); d.line((1, 30, 30, 30), fill=lo); d.line((30, 2, 30, 30), fill=mix(RUST, lo, .5)); d.line((1, 1, 30, 1), fill=lit(RUST, .38)); [d.point(q, fill=K) for q in ((1, 1), (30, 1), (1, 30), (30, 30))]; return im
def monolith(f):                                          # still, seen from the front: he holds the carved slab by its edges, only brow and eyes show, and the push rolls off its foot on both sides
    s = Scene("Extra", RUST, 0); ground(s); both = lambda rows, x, y, c, o=True: (px(s.im, rows, x, y, c, o), px(s.im, [r[::-1] for r in rows], 32 - x - len(rows[0]), y, c, o)); w = {"L": WARM[2], "R": WARM[1], "r": WARM[0], "j": WARM[0], "F": (214, 168, 120), "C": CLAY, "c": dim(CLAY)}
    px(s.im, [".L..LL..HH..", "LLLLHHHHHHDH", "LHLHHHHHHHDD", "HHHDHHDHHHHD", "HDSDSSSSDSDD", "HbbbbSSbbbbD", "HSWBSSSSBWsD", "HSWBSSSSBWsD"], 10, 3, SKIN)
    im = np.zeros((32, 32), int); X, Y = np.meshgrid(range(32), range(32)); d = np.minimum(np.minimum(X - 8, 23 - X), Y - 12)      # d = steps in from the slab's edge
    im[(d >= 0) & (Y < 27) & (np.minimum(X - 8, 23 - X) + Y - 12 >= 2)] = 1; rows = ["".join("." if not im[y, x] else "4" if d[y, x] == 0 or (d[y, x] == 1 and y == 13 and x in (9, 22)) else "3" if d[y, x] == 1 else "0" if y == 14 or x == 10 else "1" for x in range(8, 24)) for y in range(12, 27)]
    px(s.im, rows, 8, 12, {"4": R4[4], "3": R4[3], "1": (132, 112, 94), "0": (100, 82, 70)})      # the slab: round top corners, one unbroken raised rim, the sunken face
    for i in range(12): h = min(i, 11 - i) + 1; [s.im.putpixel((q, 14 + i), (222, 88, 24, 255)) for q in (16 - h, 15 + h)]      # thin ember diamond, sunken stone inside it
    px(s.im, ["..OO..", "..OO..", "..OO..", "OOhhOO", "OOhhOO", "..OO..", "..OO..", "..OO.."], 13, 16, {"O": (255, 146, 40), "h": (255, 232, 150)}, False)      # the shipped cross
    both([".LL...", "LLRR..", "LRRR..", "LRRr..", "cCCc..", ".LLRFF", ".LRrjj", ".LRRFF", ".rRrjj", "..rRFF"], 3, 12, w); [s.im.putpixel((x, y), R4[3] + (255,)) for x in (9, 22) for y in range(16, 23)]      # shoulder, forearm with its clay wrap, three fingers closed over the rim; the rim's inner line runs on beside them
    both(["..OO", ".OO.", "OO..", ".OO.", "..OO"], 3, 23, {"O": EMBER}, False)      # the push, rolling off the foot
    p = Pen(); p.box(7, 27.4, 18, 2, WARM[1], .6); s.put(p); return rim(s.done())


# ---------------------------------------------------------------- Canyon Heart
HX, HY, HR = 16, 11.7, 7.6
NOTCH = mask([(HX - 2.4, 0), (HX + 2.4, 0), (HX, 9.6)])      # cut the dip a little wider, or the small size closes it
WHOLE = carved(mask(heart(HX, HY, HR)) & ~NOTCH, mask(heart(HX, HY + .2, HR * .6)))
CRACK = [(HX, 2), (HX, 9.4), (HX - .6, 10.6), (HX + .6, 13), (HX - .5, 15), (HX, 16.6), (HX, 22)]
LEFT = mask([(0, 0), (HX, 0)] + CRACK + [(HX, 32), (0, 32)])
#        0    1    2    3    4    5    6    7    8    9   10   11   12   13   14   15
OPEN = [0,   0,   0,   0,   0,  .6, .9,  1,  .95, .95,  1,  .95, .8, .55,   0,   0]
BEAT = [0,   0,   0,   0,   0,   0,  .8, 1.0, .82, .76, 1.0, .82, .6,   0,   0,   0]
SEAM = [.75, .65, .6,  .7,  1,   1,   1,   1,   1,   1,   1,   1,   1,   1,   1,   .9]
FIST = [20,  22,  22,  19,  17,  18,  19,  20,  20,  20,  20,  20,  20,  20,  20,  20]
JOLT = {4: -1, 14: 1}
CHIPS = {6: ((6, 14), (26, 14)), 7: ((6, 15), (26, 15)), 8: ((6, 16), (26, 16)), 14: ((8, 14), (24, 14)), 15: ((7, 15), (25, 15))}


def canyon_heart(f):                                      # his fist knocks on the stone heart: it splits along its rune, the ember inside beats twice, the halves slam shut
    s = Scene("Unique", RUST, f); o, k, hot, j = OPEN[f], BEAT[f], SEAM[f], JOLT.get(f, 0); awake = 4 <= f < 14; ground(s, min(1, o))
    big = WHOLE.copy(); r = Pen(); r.im = big; r.d = ImageDraw.Draw(big); q = CRACK[1:-1]
    if not o:
        r.line(q, mix(R4[0], (150, 58, 16), hot), 2.6); r.line(q, mix(R4[1], EMBER, hot), 1.7); r.line([(HX - 2.4, 12), (HX + 2.4, 12)], mix(R4[1], EMBER, hot), 1.2)      # the shipped rune: a crack with a cross bar
        if hot == 1: r.line(q, HOT if f != 4 else W, 1.1)
        p = Pen(); stone(p, big, 0, j); s.put(p)
    else:
        big = np.asarray(big).copy(); on = big[..., 3] > 0; p = Pen(); p.poly([(HX - 4.6 * o, 8.4), (HX + 4.6 * o, 8.4), (HX + 1.4 * o, 17), (HX - 1.4 * o, 17)], (140, 44, 16))      # the ember-lit gap, one plain colour
        for m, g in ((LEFT, -1), (~LEFT, 1)):
            h = big.copy(); h[on & np.roll(~m, g * int(1.2 * Z), 1) & (np.arange(S32)[:, None] < 15.6 * Z)] = EMBER + (255,); h[~m] = 0       # one hot line along the broken edge
            stone(p, Image.fromarray(h, "RGBA").rotate(-g * 10 * o, Image.NEAREST, center=(HX * Z, (HY + HR) * Z)), g * 1.3 * o, -.7 * o)
        s.put(p)
        if k:
            p = Pen(); R = 5.2 * k
            for c, z in (((190, 48, 22), 1), (EMBER, .82), (HOT, .52)): p.poly(heart(HX - (1 - z) * 1.2, HY - .4 - (1 - z) * 1.4, R * z), c)
            p.oval(HX - R * .42, HY - R * .46, max(.6, R * .15), W); s.put(p)
    if f in (4, 5): px(s.im, ["..O..", ".OWO.", "OWWWO", ".OWO.", "..O.."] if f == 4 else [".O.", "OWO", ".O."], 20 if f == 4 else 22, 13 if f == 4 else 14, {"O": EMBER, "W": W})      # the knock
    p = Pen(); [(p.rect(x - 1, y - 1, x + 1, y + 1, R4[2]), p.rect(x - 1, y - 1, x + 1, y, R4[4])) for x, y in CHIPS.get(f, ())]; s.put(p)      # whole little stones, the same left and right
    face(s, 3, 17 + (f in (1, 2)), f); bigfist(s, 17, FIST[f], 1 if awake else .15); return s.done()


ICONS = [("monolith_stance", "Monolith Stance", "Extra", "He plants the carved monolith shield and braces behind it: a thick guard, less damage taken, and foes beside him are shoved off.", monolith),
         ("canyon_heart", "Canyon Heart", "Unique", "His stone fist wakes the canyon's heart: it splits along its rune, the ember inside beats twice, and the halves slam shut. One toggle, five passives, six actives.", canyon_heart)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "still")
    sheet(done, os.path.join(out, "sheet"), "Stonehide Brute icons (scripted pixel art, preview only)", steps=(2, 4, 7, 14))

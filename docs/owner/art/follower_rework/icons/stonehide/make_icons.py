"""Stonehide Brute icons on the shared kit: Monolith Stance (Extra, still) and Canyon Heart (Unique, 16 frames). Scripted pixel art, preview only.
usage: python make_icons.py [out dir]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
RUST, SKY, EMBER, HOT = (217, 128, 58), (62, 118, 158), (255, 128, 36), (255, 214, 112)
ROCK, CLAY = (156, 138, 116), (168, 92, 54)
R4 = ((74, 61, 57), (111, 96, 87), ROCK, (190, 172, 144), (226, 212, 180))      # the rock ramp of his new skin
BRUTE = Look(skin=(214, 152, 108), hair=(104, 62, 40), eye=(232, 130, 30), top=(128, 74, 44), leg=(92, 58, 44), trim=R4[2], boot=R4[1], front="spiky", worn=("pads",))
S32 = 32 * Z


def mask(pts): im = Image.new("L", (S32, S32)); ImageDraw.Draw(im).polygon([(x * Z, y * Z) for x, y in pts], fill=255); return np.asarray(im) > 0
def shove(m, d): q = np.pad(m, 16); return np.roll(q, (d, d), (0, 1))[16:-16, 16:-16]
def hewn(m, tone=2, bevel=1.0, cs=R4):                    # one block of stone: lit upper left edge, dark lower right edge, flat face
    b = int(bevel * Z); a = np.zeros((S32, S32, 4), np.uint8); a[m] = cs[tone] + (255,)
    a[m & ~shove(m, -b)] = cs[max(0, tone - 2)] + (255,); a[m & ~shove(m, b)] = cs[min(4, tone + 1)] + (255,); return Image.fromarray(a, "RGBA")
def cells(m, seeds):                                      # split a shape into blocks round the seed points
    yy, xx = np.mgrid[:S32, :S32] / Z; k = np.argmin([(xx - x) ** 2 + (yy - y) ** 2 for x, y in seeds], 0); return [m & (k == i) for i in range(len(seeds))]
def stone(p, im, dx=0, dy=0): q = Image.new("RGBA", p.im.size); q.paste(im, (int(dx * Z), int(dy * Z))); p.im.alpha_composite(q)
def heart(x, y, r):
    q = [tau * i / 60 for i in range(60)]; return [(x + r * (sin(v) ** 3), y - r * (13 * cos(v) - 5 * cos(2 * v) - 2 * cos(3 * v) - cos(4 * v)) / 15.4) for v in q]


def brute(x, y, t, fur=True, **k):                        # the kit figure plus what makes him Stonehide: stone jaw, scar, fur collar
    lay, h = figure(BRUTE, x, y, t, **k); X, Y = round(x + k.get("lean", 0) - 6), round(y - 20)
    px(lay, ["R.", "rR", ".r"], X + 1, Y + 8, {"R": R4[3], "r": R4[1]}, False)
    a = np.asarray(lay).copy(); a[(a[..., :3] == lit(BRUTE.hair, .42)).all(-1), :3] = (158, 100, 62); lay = Image.fromarray(a, "RGBA")      # warm light on the hair, not grey
    if fur: px(lay, ["FfFFfFf", ".f.f.f."], X + 3, Y + 11, {"F": (232, 208, 164), "f": (184, 150, 106)}, False)
    return lay, h
FIST_BIG = [".LLjLLjLL.", "LLRjLRjLRd", "LRRjRRjRRd", "LRRdRRdRdd", "LLLLLLdRRd", "LRRRRRrRdd", ".rrrrrrdd."]
FIST_SMALL = [".LLL.", "LRjRd", "LRRRd", "LRjRd", ".rrd."]
def fist(s, x, y, rows, hot=0, dark=0):                   # his stone fist, pixel by pixel; x, y = top left corner; ember glows in the joints
    px(s.im, rows, x, y, {"L": R4[4 - dark], "R": R4[3 - dark], "r": R4[1], "d": R4[0], "j": mix(R4[0], EMBER, hot)})
def forearm(s, x, y):                                     # straight up out of the lower edge, ends under the fist
    p = Pen(); stone(p, hewn(mask([(x + 1.4, y), (x + 8.6, y), (x + 8, 32), (x + 2, 32)]), 1)); p.rect(x + 1.4, y + 1, x + 8.6, y + 2.4, CLAY); s.put(p)


# ---------------------------------------------------------------- Monolith Stance
def monolith(f):                                          # still: the slab is driven into the ground, he leans into it, the blow breaks on its face
    s = Scene("Extra", RUST, 0, floor=CLAY, sky=SKY)
    lay, _ = brute(8.4, 27.6, .1, arms=(1.0, 1.4), legs=(-.75, .15), lean=.6, front=()); s.paste(lay)
    for x, y, z in ((5, 5.4, 2.6), (10.4, 4.6, 1.8)): p = Pen(); stone(p, hewn(mask([(x, y + .5), (x + z * .6, y), (x + z, y + z * .5), (x + z * .8, y + z), (x, y + z)]), 2, .8)); s.put(p)      # his floating stones
    for x, h, w in ((26.6, 8, 5),): p = Pen(); stone(p, hewn(mask([(x - w / 2, 29), (x - w / 2 + .6, 29 - h), (x + w / 2 - .4, 28 - h * .7), (x + w / 2, 29)]), 1)); s.put(p)
    p = Pen(); L, R, T, B = 14, 25, 5, 27.6              # the slab: thick right side, hewn face, clay bands, rune
    p.poly([(R - 2, T + 2), (R + 1.4, T + 1.4), (R + 2.6, T + 4), (R + 2, B), (R - 2, B)], R4[0])
    face = [(L + .6, T + 3), (L + 2.8, T + .6), (L + 5, T + 1), (L + 6.6, T - .6), (R - 2.6, T + .8), (R, T + 3.4), (R + .4, B - 6), (R - .8, B), (L + .8, B), (L - .4, B - 7)]
    stone(p, hewn(mask(face), 2, 1.1))
    for y in (T + 4, B - 4): p.line([(L + 1.4, y + .5), (R - 1, y + .5)], CLAY, 1.1); [p.oval(x, y + .5, .62, GOLD) for x in (L + 1.8, R - 1.4)]
    s.put(p); p = Pen(); cx, cy = 19.8, 15.6
    for c, k in ((R4[0], 5.4), (EMBER, 4.2), (HOT, 2.7), (W, 1.3)): p.poly([(cx, cy - k * 1.25), (cx + k, cy), (cx, cy + k * 1.25), (cx - k, cy)], c)
    s.put(p, False); s.e.polygon([(cx, 11), (cx + 4, cy), (cx, 21), (cx - 4, cy)], fill=(50, 22, 4)); s.bake()
    fist(s, 11, 18, FIST_SMALL, 1)           # his stone fist holds the edge
    p = Pen(); chunks(p, 5, 4, 24, 25, .32, R4[2], 1.3, 9, 9); s.put(p)
    p = Pen(); [p.box(x, y, w, 1.6, R4[2], .8) for x, y, w in ((15, 26.6, 2.2), (19, 27, 3), (23, 26.4, 1.8))]; s.put(p); return s.done()


# ---------------------------------------------------------------- Canyon Heart
HX, HY, HR = 18.4, 12.6, 9.2
SEEDS = [(13.2, 8.6), (23, 7.8), (13.8, 15), (23.4, 14.2), (18.2, 20)]; TONE = (3, 3, 2, 2, 2)      # five plates = the five passives
OUT = [(-5, -3.4), (4.8, -3.6), (-10, 7), (5.4, 1.4), (7.6, 4.4)]
JOINTS = [[(18.4, 7), (17.4, 10), (19.2, 12), (18.2, 14.4), (18.6, 16.6)], [(10.4, 11.6), (14, 11.6), (18.4, 11.4)], [(19, 11.4), (22.6, 11), (26, 11)], [(18.4, 16.6), (15, 18.6)], [(18.4, 16.6), (22.4, 18.4)]]
WHOLE = mask(heart(HX, HY, HR)); PLATES = [hewn(m, t, 1.1) for m, t in zip(cells(WHOLE, SEEDS), TONE)]
#        0    1    2    3    4    5    6    7    8    9   10   11   12   13   14   15
OPEN = [0,   0,   0,   0,   0,  .62, 1,   1.12,1.06, 1.0, 1.1, 1.0, .7,  .34, 0,   0]
BEAT = [.8,  .8,  .8,  .8,  .8,  .92, 1.0, .84, .74, .84, 1.0, .84, .78, .74, .7,  .7]
SEAM = [.35, .25, .2,  .2,  1,   1,   1,   1,   1,   1,   1,   1,   1,   1,   1,   .65]
FIST = [.1,  0,  -.15, .55, 1,   1,   .94, .9,  .92, .9,  .94, .9,  .8,  .6,  .4,  .22]


def canyon_heart(f):                                      # his fist wakes the stone heart: five plates fly off, the ember inside beats twice, the plates close again
    s = Scene("Unique", RUST, f, "rays" if 5 <= f < 13 else "plain", sky=SKY); o, k, hot = OPEN[f], BEAT[f], SEAM[f]; awake = 4 <= f < 14
    jolt = {2: 1, 3: 1, 4: -1, 14: 1}.get(f, 0); p = Pen()
    if o:
        r = HR * k
        for c, q in (((176, 44, 22), 1), (EMBER, .84), (HOT, .56)): p.poly(heart(HX - (1 - q) * 1.4, HY - (1 - q) * 1.6, r * q), c)
        p.oval(HX - r * .42, HY - r * .42, r * .16, W); s.put(p); g = int(70 * (k - .6)); s.e.ellipse((HX - r - 2, HY - r - 1, HX + r + 2, HY + r + 1), fill=(20 + 2 * g, 6 + g // 2, 2)); s.bake()
        for i, (dx, dy) in enumerate(OUT):
            w = .5 * sin(tau * (f / 8 + i / 5)); q = tint_big(PLATES[i], .3 if 5 <= f < 12 else 0); q = q.rotate(o * (26, -24, 34, -30, 40)[i], Image.NEAREST, center=(SEEDS[i][0] * Z, SEEDS[i][1] * Z)) if o > .5 else q
            p = Pen(); stone(p, q, dx * o, dy * o + w * (o > .9)); s.put(p)
    else:
        for q in PLATES: stone(p, q, 0, jolt)
        for j in JOINTS: p.line([(x, y + jolt) for x, y in j], mix(R4[0], EMBER, hot) if hot < .9 else HOT, 1.05)
        s.put(p)
        if hot > .5: s.e.line([(x, y + jolt) for x, y in JOINTS[0]], fill=(90, 40, 8), width=2)
    if f in (4, 5): p = Pen(); burst(p, 20.4, 20.6, 6.6 if f == 4 else 4, EMBER, 8, .2); s.put(p)
    s.bake(); u = FIST[f]; low = 1 if f in (1, 2) else 0
    lay, _ = brute(9.4, 34 + low - (f in (4, 5)), s.t, arms=(-.5, .4), talk=4 <= f < 11, eyes=(255, 176, 50) if awake else None, front=()); s.paste(lay)
    x, y = 15, round(24.4 - 4.4 * u); forearm(s, x, y + 7); fist(s, x, y, FIST_BIG, 1 if awake else .15, 1); return s.done()
def tint_big(im, k): return tint(im, HOT, k * .5) if k else im


ICONS = [("monolith_stance", "Monolith Stance", "Extra", "He drives the monolith shield into the ground and braces behind it: a thick guard, less damage taken, and foes beside him are shoved off.", monolith),
         ("canyon_heart", "Canyon Heart", "Unique", "His stone fist wakes the canyon's heart: five plates (the five passives) open, the ember beats, and they close round it again.", canyon_heart)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "still")
    sheet(done, os.path.join(out, "sheet"), "Stonehide Brute icons (scripted pixel art, preview only)", steps=(2, 4, 7, 12))

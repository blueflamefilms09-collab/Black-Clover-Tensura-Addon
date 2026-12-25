"""Cinder Sage icons: his proposed new look (long grey hair and beard, charcoal robe, crimson half-cloak, Hearthwood Crook). usage: python make_icons.py"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
EMBER, AMBER, WOOD, CRIMSON, PAGE, HAIR = (255, 122, 42), (255, 214, 96), (98, 72, 78), (188, 44, 48), (236, 214, 164), (178, 182, 198)
HEADS["sage"] = ["...LLHHHH...", "..LLHHHHHH..", ".LLHLLHHHHD.", "LLHHLHHHHHHD", "LHHLHHHHLHHD", "LHHDSSSDHHHD", "LHLLLSSLLLHD", "HHSWBSSSWBHD", "HDSSSSSSSsHD", "HDLLLLLLLHDD", "H.LLDMMDHH.D"]
BEARD = ["LLHLLHHD", "LHLLHHHD", ".LHLHHD.", ".LHLHHD.", "..LHHD..", "...HD..."]
# Every scene is drawn mirrored and turned by mirror(): the kit puts the cape on the viewer's left, his half-cloak belongs on his LEFT shoulder and the staff in his RIGHT hand. Rows are reversed first, so the hair keeps its light on the left.
HEADS["sage"] = [r[::-1].replace("BW", "WB") for r in HEADS["sage"]]; BEARD = [r[::-1] for r in BEARD]
def mirror(s): s.im = s.im.transpose(Image.FLIP_LEFT_RIGHT)


SAGE = Look(skin=(226, 176, 140), hair=HAIR, eye=(214, 120, 10), top=(84, 66, 86), leg=(56, 42, 54), trim=EMBER, front="sage", cape=CRIMSON, worn=("robe",))
# the big face: 14 x 19, eyes 3 x 2, the whole pointed beard fits in the frame
FACE = ["...LLHHHHH....", ".LLLHHHHHHHD..", "LHHLHHHHHHHHD.", "LHLLHHDHHLHHHD", "LHLHHDSHHLHHDD", "LLHDSSSSHHSHDD", "LLLLSSSSSLLLLD", "LSLLLLSSLLLLsD",
        "LSWWBSSSWWBSsD", "HSWWBSSSWWBSsD", "HSrSSSSsSSrSsD", "HSSSSSSssSSssD", "H.LLLLLLLLLL.D", "HLLLHLLLLHHHHD", ".LLHDMMMMDHHD.", ".LHHHLLLHHHHD.", "..LHLLHLHHHD..", "...LHLHLHHD...", ".....LHHD....."]
FIST = [".SSS.", "SSSSs", "nnnSs", "SSSSs", "nnnss", ".SSs."]          # fingers closed round an upright shaft


def crook(s, x, y, hy, heat):    # his staff: one long shaft that bends over into an open hook with a small coal in it. x = shaft, y = middle of the hook, hy = hand
    p = Pen(); r = 3.3; c = lit(WOOD, .22); X = x - r; q = [(X + cos(a) * r, y - sin(a) * r) for a in (i / 24 * 4.1 for i in range(25))]
    p.limb([(x, hy + 8), (x, y)], c, 1.9); p.limb(q, c, 1.6); p.line([(x, y + 6.4), (x - 2.4, y + 4.9)], c, 1.1); s.put(p)
    p = Pen(); g = mix((120, 62, 56), EMBER, heat); p.oval(X, y + .1, 1.55, g); p.oval(X - .4, y - .4, .8, mix((196, 84, 44), (255, 244, 170), heat)); s.put(p, False); return X, y


def sage(s, x, y, arms, tail=True, **k):                           # small figure; the tail of hair falls behind his shoulder, the beard lies on top
    p = Pen(); tail and (p.poly([(x - 6, y - 15), (x - 2, y - 15), (x - 3, y - 5), (x - 5, y - 3.4), (x - 6.4, y - 10)], dim(HAIR, .3)), p.poly([(x - 6, y - 15), (x - 3, y - 15), (x - 4.6, y - 6), (x - 6, y - 10)], HAIR)); s.put(p)
    lay, h = figure(k.pop("look", SAGE), x, y, .12, arms=arms, front=(0, 1), **k); s.paste(lay); x += k.get("lean", 0); c = {"L": lit(HAIR, .42), "H": HAIR, "D": dim(HAIR, .38), "M": (120, 40, 44)}
    px(s.im, BEARD, x - 4, y - 9, c); px(s.im, ["HHDMMDLL"], x - 4, y - 10, c, False); return h


def heart(p, x, y, r, c):                                 # shaded heart, r = half width
    def shape(k): return [(x + 16 * sin(i / 32 * tau) ** 3 / 16 * r * k, y - (13 * cos(i / 32 * tau) - 5 * cos(i / 16 * tau) - 2 * cos(i * 3 / 32 * tau) - cos(i / 8 * tau)) / 16 * r * k) for i in range(33)]
    p.poly(shape(1), dim(c)); p.poly([(u - r * .1, v - r * .1) for u, v in shape(.82)], c); p.oval(x - r * .46, y - r * .42, r * .27, W)


def page(s, x, y, burn, flip=False):                      # one page of the burnt library, 5 x 6, two lines of text, one corner on fire; burn 1..4 = how much is alight
    m = [["P"] * 5 for _ in range(6)]; m[1][1:4] = "TTT"; m[3][1:4] = "TTT"; m[0][4] = "p"
    for j in range(6):
        for i in range(5): k = i + (5 - j) - burn; m[j][i] = m[j][i] if k > 0 else "O" if k == 0 else "Y" if k == -1 else "."
    px(s.im, ["".join(r[::-1] if flip else r) for r in m], x, y, {"P": PAGE, "p": lit(PAGE), "T": (138, 84, 52), "O": (255, 122, 30), "Y": (255, 220, 100)})


FLAME = [".r.", ".r.", "ror", "roo", "oyo"]     # the shipped flame, now six small ones that stand on the ring


def smoulder_ward(f):                                     # still: a closed gold ring lies round his feet, small flames stand on it, and a heart of gold (absorption) floats over his palm
    s = Scene("Extra", (255, 176, 60), 5, sky=(96, 60, 150)); cx, cy, rx, ry, gold = 16, 23.4, 11.2, 4.1, (255, 186, 44)
    def flame(x, y): px(s.im, FLAME, x, y - 5, {"r": (214, 56, 22), "o": (255, 128, 34), "y": (255, 236, 130)})
    p = Pen(); p.oval(cx, cy, rx - 1.6, (112, 108, 124), ry - 1); p.oval(cx, cy - .4, rx - 2.2, (150, 146, 160), ry - 1.4); s.put(p)   # the shipped icon's round grey stone, now the hearth he stands on
    whole = Pen(); ring(whole, cx, cy, rx, ry, gold, 1.7); s.put(whole); [flame(*q) for q in ((7, 20), (24, 20))]; s.put(whole, False)
    p = Pen(); p.poly([(20, 14), (22.4, 15), (23, 21.6), (22, 22.6), (19.8, 22)], CRIMSON); p.poly([(21.8, 15), (23, 21.6), (22, 22.4), (21.6, 17)], dim(CRIMSON, .3)); cloak = p
    man = Scene("Extra", gold); man.im = Image.new("RGBA", (32, 32)); sage(man, 14.6, 23.4, (-.1, (1.9, 2.1)), tail=False, look=SAGE._replace(cape=None)); mirror(man); s.paste(man.im); s.put(cloak)   # half-cloak over his left arm
    front = Pen(); ring(front, cx, cy, rx, ry, gold, 1.7, "front"); s.put(front); [flame(*q) for q in ((3, 23), (26, 23), (9, 26), (21, 26))]; s.put(front, False)
    p = Pen(); heart(p, 8, 8.6, 4.3, (255, 196, 40)); s.put(p); return s.done()


def hearth_keeper(f):                                     # still: he warms his hands at the campfire; it gives back a heart
    s = Scene("Extra", EMBER, 5, sky=(60, 84, 170), floor=(92, 74, 96))
    p = Pen(); tongue(p, 22.6, 26, 14.5, 11.5, .1); p.cut(17.6, 19.6, 3.5); s.put(p); sage(s, 10, 28, (1.2, 1.7))
    p = Pen(); p.limb([(17, 28), (27, 25.4)], (104, 92, 98), 2.4); s.put(p); p = Pen(); p.limb([(17.6, 25.4), (27, 28)], (172, 166, 172), 2.4); s.put(p)
    mirror(s); p = Pen(); heart(p, 10, 8.6, 5, (236, 50, 74)); s.put(p); return s.done()


LIFT = (0, 0, -1, -3, -4, -4, 3, 2, 1, 0, 0, 0, 0, 0, 0, 0)      # the crook: slow lift to the rim, one hard drop on frame 6, then back to rest


def kindled_wisdom(f):                                    # the coal is out and he sleeps; he lifts the crook, strikes it down, and fire, eyes and the lost pages wake
    heat = span(f, 5, 6) * (1 - ease(span(f, 12, 15.5))); hit = max(0, 1 - abs(f - 6) / 1.5); up = LIFT[f]; j = 1 if f == 6 else 0; X, Y = 14, 10 + j
    s = Scene("Unique", EMBER, f, sky=mix((70, 86, 150), (255, 96, 30), heat))
    if hit > .3: s.e.ellipse((0, 7, 18, 25), fill=mix((0, 0, 0), (110, 46, 12), hit)); s.bake()
    for i, (u, v) in enumerate(((7, 0), (18, 9), (12, 17), (25, 4))):  # four ash flakes behind him, as in the shipped icon; one slow fall per loop
        y = 3 + (v + f * 22 / 16) % 22; x = 30 - round(u + 1.2 * sin(tau * (f / 16 + i / 4))); p = Pen(); p.rect(x, round(y), x + 2, round(y) + 2, (158, 154, 166)); s.put(p)
    if 8 <= f <= 13:                                      # two pages jump up behind his head, sway in single steps, burn away from the corner
        n = f - 8; b = (1, 1, 2, 2, 3, 4)[n]; page(s, 14 + (0, 0, 1, 1, 0, 0)[n], (5, 4, 4, 5, 5, 4)[n], b); page(s, 22 + (0, 0, 1, 1, 0, 0)[n], (6, 5, 4, 4, 5, 5)[n], b, True)
    p = Pen()                                             # shoulders and the crimson half-cloak on his left
    p.poly([(9, 32), (12, 27 + j), (16, 24 + j), (26, 24 + j), (30, 27 + j), (30, 32)], SAGE.top); p.poly([(22, 23 + j), (26, 23 + j), (30, 26 + j), (30, 32), (23, 32), (21.6, 28 + j)], CRIMSON); p.poly([(26.4, 25 + j), (30, 26 + j), (30, 32), (25.6, 32)], dim(CRIMSON, .3)); s.put(p)
    on = heat > .35; shut = f < 3 or f > 14; half = f in (3, 4, 14); rows = [list(r) for r in FACE]
    if shut or half: rows[8] = [("S" if c in "WB" else c) for c in rows[8]]
    if shut: rows[9] = [("K" if c in "WB" else c) for c in rows[9]]
    skin = mix(SAGE.skin, (255, 200, 130), .2 * heat); hc = mix(HAIR, (255, 206, 160), .2 * heat)
    px(s.im, ["".join(r) for r in rows], X, Y, {"L": lit(hc, .42), "H": hc, "D": dim(hc, .38), "S": skin, "s": dim(skin, .3), "r": dim(skin, .18), "W": (255, 250, 200) if on else W, "B": (255, 118, 0) if on else (190, 100, 10), "K": K, "M": (120, 30, 40)})
    hy = 21.5 + up; c = crook(s, 11, 12 + up, hy, heat)
    p = Pen(); p.limb([(16.4, 29 + j), (14.8, 26 + up * .5), (13.4, hy + 1.6)], lit(SAGE.top, .12), 3.6); p.line([(12.6, hy + 1.6), (14.6, hy + 2.8)], EMBER, .9); s.put(p)
    px(s.im, FIST, 8, round(hy - 3), {"S": skin, "s": dim(skin, .3), "n": dim(skin, .5)})
    if heat > .1 and f != 6: p = Pen(); tongue(p, c[0], c[1] + 1.8, (10.4 + 1.2 * sin(tau * f / 4)) * heat, 4.6 * heat, f / 5); s.put(p)   # narrow, so the hook still shows round it
    if hit > .3: p = Pen(); burst(p, *c, 8 * hit, EMBER, 8, .2); s.put(p)
    return s.done()


ICONS = [("smoulder_ward", "Smoulder Ward", "Extra", "A ring of embers round his feet: absorption hearts and fire resistance, foes at the ring are singed and shoved off.", smoulder_ward),
         ("hearth_keeper", "Hearth Keeper", "Extra", "He tends a fire for everyone near: allies within six blocks slowly regenerate.", hearth_keeper),
         ("kindled_wisdom", "Kindled Wisdom", "Unique", "Centuries of fire, remembered: one toggle wakes five passives, and six fire and ash spells wait on the wheel.", kindled_wisdom)]
if __name__ == "__main__":
    done = []
    for sid, name, kind, line, fn in ICONS: fr = save(HERE, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(HERE, "sheet"), "Cinder Sage icons (scripted pixel art, preview only)", steps=(1, 4, 6, 10))

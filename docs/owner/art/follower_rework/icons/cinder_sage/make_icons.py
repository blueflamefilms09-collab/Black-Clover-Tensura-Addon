"""Cinder Sage icons: his proposed new look (long grey hair and beard, charcoal robe, crimson half-cloak, Hearthwood Crook). usage: python make_icons.py"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
EMBER, AMBER, WOOD, CRIMSON, PAGE, HAIR = (255, 122, 42), (255, 214, 96), (98, 72, 78), (188, 44, 48), (236, 214, 164), (178, 182, 198)
HEADS["sage"] = ["...LLHHHH...", "..LLHHHHHH..", ".LLHLLHHHHD.", "LLHHLHHHHHHD", "LHHLHHHHLHHD", "LHHDSSSDHHHD", "LHLLLSSLLLHD", "HHSWBSSSWBHD", "HDSSSSSSSsHD", "HDLLLLLLLHDD", "H.LLDMMDHH.D"]
BEARD = ["LLHLLHHD", "LHLLHHHD", ".LHLHHD.", ".LHLHHD.", "..LHHD..", "...HD..."]
SAGE = Look(skin=(226, 176, 140), hair=HAIR, eye=(214, 120, 10), top=(84, 66, 86), leg=(56, 42, 54), trim=EMBER, front="sage", cape=CRIMSON, worn=("robe",))
# the big face: 16 x 22, eyes 3 x 2
FACE = ["....LLLHHHH.....", "..LLLHHHHHHHD...", ".LLHHLHHHHHHHD..", "LLHHLLHHDHHHHHD.", "LHHLLHHDHHLHHHDD", "LHHLHHDSHHLHHDHD", "LHLHDSSSSHHSHDHD", "LHLLLSSSSSLLLLHD", "LHSLLLLSSLLLLsHD", "LHSWWBSSSWWBSsHD",
        "HHSWWBSSSWWBSsHD", "HDSrSSSSsSSrSsHD", "HDSSSSSSssSSssDD", "HD.LLLLLLLLLL.HD", "H.LLLHLLLLHHHH.D", "H.LLHDMMMMDHHD.D", "..LHHHLLLHHHHD..", "..LLHLLHLHHHD...", "...LHLLHLHHD....", "...LHHLHHHD.....", "....LHLHHD......", ".....LHHD......."]


def crook(s, x, y, a, up, down, r, heat, size, k=1.7):    # his staff: grown black wood, the hook curls over a broken coal. x, y = hand; heat 0..1
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, w=0: (x + d[0] * v + n[0] * w, y + d[1] * v + n[1] * w); cx, cy = at(up + r)
    p = Pen(); q = [at(up + r - cos(b) * r * m, -sin(b) * r * m) for i in range(25) for b, m in ((i / 24 * 3.9, 1 - .1 * i / 24),)]
    for b, ln in ((1.2, 2.3), (2.6, 2.6), (3.75, 2.4)): p.line([at(up + r - cos(b) * r, -sin(b) * r), at(up + r - cos(b) * (r + ln), -sin(b) * (r + ln))], mix(WOOD, AMBER, .35 + .65 * heat), k * .62)
    p.limb([at(-down), at(up * .4, .4), at(up)], WOOD, k * 1.1); p.line([at(up * .5), at(up + .6, 2.4)], WOOD, k * .7); p.limb(q, WOOD, k); s.put(p)
    p = Pen(); c = mix((92, 58, 60), EMBER, heat); p.oval(cx, cy, size, dim(c)); p.poly([(cx - size * .9, cy), (cx - size * .3, cy - size * .9), (cx + size * .7, cy - size * .5), (cx + size * .2, cy + size * .5)], c)
    if size > 2: p.line([(cx - size * .8, cy + .2), (cx, cy + size * .3), (cx + size * .6, cy - size * .5)], mix((230, 70, 30), (255, 244, 170), heat), .9)
    s.put(p, size > 2); return cx, cy


def sage(s, x, y, arms, tail=True, **k):                           # small figure with his tail of hair and his beard, both on top of the kit's figure
    p = Pen(); tail and (lock(p, x - 2, y - 18, 8, 2.6, 2.6, dim(HAIR, .3), .1, 0, 8), lock(p, x - 2, y - 18.6, 7, 2.6, 1.7, HAIR, .1, 0, 7)); s.put(p)
    lay, h = figure(SAGE, x, y, .12, arms=arms, front=(0, 1), **k); s.paste(lay); x += k.get("lean", 0); c = {"L": lit(HAIR, .42), "H": HAIR, "D": dim(HAIR, .38), "M": (120, 40, 44)}
    px(s.im, BEARD, x - 4, y - 9, c); px(s.im, ["LLDMMDHH"], x - 4, y - 10, c, False); return h


def heart(p, x, y, r, c):                                 # shaded heart, r = half width
    def shape(k): return [(x + 16 * sin(i / 32 * tau) ** 3 / 16 * r * k, y - (13 * cos(i / 32 * tau) - 5 * cos(i / 16 * tau) - 2 * cos(i * 3 / 32 * tau) - cos(i / 8 * tau)) / 16 * r * k) for i in range(33)]
    p.poly(shape(1), dim(c)); p.poly([(u - r * .1, v - r * .1) for u, v in shape(.82)], c); p.oval(x - r * .46, y - r * .42, r * .27, W)


def page(s, x, y, a, k, burn=.4):                         # one page of the burnt library, its lower edge on fire
    p = Pen(); c, d = cos(a), sin(a); q = lambda u, v: (x + (u * c - v * d) * k, y + (u * d + v * c) * k)
    p.poly([q(-2, -2.7), q(2, -2.7), q(2, 2.7), q(-2, 2.7)], PAGE); p.line([q(-1.1, -1.2), q(1, -1.2)], (150, 96, 60), .7 * k); p.line([q(-1.1, .2), q(.4, .2)], (150, 96, 60), .7 * k)
    p.poly([q(-2, 2.7 - 5.4 * burn), q(-.6, 2.4 - 5 * burn), q(.6, 3.2 - 5 * burn), q(2, 2.2 - 5.4 * burn), q(2, 2.7), q(-2, 2.7)], (255, 150, 40)); p.poly([q(-2, 2.7 - 2 * burn), q(2, 2.7 - 2 * burn), q(2, 2.7), q(-2, 2.7)], (150, 34, 26)); s.put(p)


def smoulder_ward(f):                                     # still: a wheel of embers burns round him, and he holds a heart of gold (absorption) inside it
    s = Scene("Extra", (255, 176, 60), 5, sky=(96, 60, 150)); cx, cy, n = 16, 16, 9
    for c, k in (((206, 48, 24), 1), ((255, 132, 34), .72), ((255, 228, 120), .42)):
        p = Pen() if k == 1 else p
        for i in range(n):
            a = tau * i / n; at = lambda b, r: (cx + sin(b) * r, cy - cos(b) * r); w, h = .36 * k, 1 + 5.4 * k; p.poly([at(a - w, 8.6), at(a - w * .7, 9.4 + h * .45), at(a + .16, 9 + h), at(a + w * .75, 9.4 + h * .4), at(a + w, 8.6)], c)
    p.oval(cx, cy, 10, (150, 60, 24)); p.oval(cx, cy, 9.7, AMBER); p.cut(cx, cy, 8.3); s.put(p)
    sage(s, cx, 26, (-.7, .7), tail=False); p = Pen(); heart(p, cx, 23, 5.4, (255, 190, 30)); s.put(p); return s.done()


def hearth_keeper(f):                                     # still: he warms his hands at the campfire; it gives back a heart
    s = Scene("Extra", (240, 92, 70), 5, sky=(60, 84, 170), floor=(92, 74, 96))
    p = Pen(); tongue(p, 22.4, 26, 14.5, 11.5, .1); s.put(p); sage(s, 10, 28, (1.2, 1.7))
    p = Pen(); p.limb([(17, 28), (27, 25.4)], (112, 66, 46), 2.4); s.put(p); p = Pen(); p.limb([(17.6, 25.4), (27, 28)], (164, 104, 64), 2.4); s.put(p)
    p = Pen(); heart(p, 22, 8.6, 5, (236, 50, 74)); s.put(p); return s.done()


def kindled_wisdom(f):                                    # the coal is out and he sleeps; he lifts the crook, strikes it down, and fire, eyes and the lost pages wake
    heat = span(f, 5, 6) * (1 - ease(span(f, 12, 15.5))); up = 3.4 * ease(span(f, 1, 4)) * (1 - span(f, 4, 5)); hit = max(0, 1 - abs(f - 6) / 1.5)
    s = Scene("Unique", EMBER, f, sky=mix((70, 86, 150), (255, 96, 30), heat)); w = tau * (f - 6) / 9; n = 4
    def pages(front):
        out = ease(span(f, 5.5, 8)); burn = .3 + .7 * span(f, 10.5, 14)
        for i in range(n):
            a = w + tau * i / n; k = 1.05 * out * (1 - span(f, 12, 14.6))
            if k > .3 and (sin(a) > .3) == front: page(s, 15 + 10 * cos(a), 16 + 9.4 * sin(a) + 3 * (1 - out), .5 * cos(a), k * (1.1 if front else .9), burn)
    if hit > .3: s.e.ellipse((14, 6, 32, 24), fill=mix((0, 0, 0), (110, 46, 12), hit)); s.bake()
    pages(False); j = 1 if f == 5 else 0; X, Y = 4, 8 + j
    p = Pen(); g = 1.2 * heat                             # shoulders and the crimson half-cloak
    p.poly([(2, 26 + j), (8, 22 + j), (18, 22 + j), (24, 26 + j), (25, 32), (2, 32)], SAGE.top); p.poly([(15, 22 + j), (18, 22 + j), (24, 26 + j), (25, 32), (17, 32)], dim(SAGE.top)); p.poly([(2, 25 + j), (8, 21.6 + j), (9, 27), (6, 32), (2, 32)], CRIMSON); s.put(p)
    on = heat > .35; look = (255, 118, 0) if on else (190, 110, 30); shut = f < 3 or f > 14; half = f in (3, 4, 14)
    rows = [list(r) for r in FACE]
    if shut or half: rows[9] = [("S" if c in "WB" else c) for c in rows[9]]
    if shut: rows[10] = [("K" if c in "WB" else c) for c in rows[10]]
    skin = mix(SAGE.skin, (255, 200, 130), .2 * heat); hc = mix(HAIR, (255, 206, 160), .2 * heat)
    px(s.im, ["".join(r) for r in rows], X, Y, {"L": lit(hc, .42), "H": hc, "D": dim(hc, .38), "S": skin, "s": dim(skin, .3), "r": dim(skin, .18), "W": (255, 250, 200) if on else W, "B": look if on else (190, 100, 10), "K": K, "M": (120, 30, 40)})
    pages(True)
    hx, hy = 23.2, 27 - up
    c = crook(s, hx, hy, pi, 5.4, 9, 4.2, heat, 2.3)
    p = Pen(); p.limb([(18, 31 - up * .4), (22.4, hy + 2)], SAGE.top, 4); p.oval(hx, hy + 1, 2.1, skin); s.put(p)
    if heat > .1 and f != 6: p = Pen(); tongue(p, c[0] - .4, c[1] + 2.6, (13 + 1.8 * sin(tau * f / 4)) * heat, 7.4 * heat, f / 5); s.put(p)
    if hit > .3: p = Pen(); burst(p, *c, 10 * hit, EMBER, 8, .2); s.put(p)
    return s.done()


ICONS = [("smoulder_ward", "Smoulder Ward", "Extra", "A ring of embers round his feet: absorption hearts and fire resistance, foes at the ring are singed and shoved off.", smoulder_ward),
         ("hearth_keeper", "Hearth Keeper", "Extra", "He tends a fire for everyone near: allies within six blocks slowly regenerate.", hearth_keeper),
         ("kindled_wisdom", "Kindled Wisdom", "Unique", "Centuries of fire, remembered: one toggle wakes five passives, and six fire and ash spells wait on the wheel.", kindled_wisdom)]
if __name__ == "__main__":
    done = []
    for sid, name, kind, line, fn in ICONS: fr = save(HERE, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(HERE, "sheet"), "Cinder Sage icons (scripted pixel art, preview only)", steps=(1, 4, 6, 9))

"""Moonblade Dancer skill icons (preview only, scripted pixel art). usage: python make_icons.py
Draws his proposed new look (../../moonblade/look_before_after.png) with the shared kit's pen; the dancer, the moon and the eclipse are drawn here."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
VIOLET, PALE, SUN, SILVER, CYAN = (150, 104, 255), (196, 178, 255), (255, 206, 92), (214, 218, 238), (74, 226, 244)
SKIN, HAIR, SLEEVE, PANTS, RED, CUFF = (226, 170, 128), (128, 88, 176), (74, 74, 190), (62, 62, 164), (222, 48, 60), (246, 240, 228)
FACE = ["..LLHHHH..", ".LLHHHHHD.", "LLHHLHHHHD", "RRRLRRRRRr", "HHLHHDHHHD", "HHSHSSSHHD", "HSWBSSWBHD", "HSWBSSWBHD", "HSSSSSSsHD", "H.SSMMs.HD", "H.......D."]
BACK = ["..LLHHHH..", ".LLHHHHHD.", "LLHHHHHHHD", "LHHHDHHDHD", "RRRRRRRRRr", "LHHHDHHDHD", "LHHDHHHDHD", "LHHDHHHDHD", "HHHDHHDHHD", ".HHDHHDHD.", "..HD..HD.."]


def moonblade(p, x, y, a, gold, out, ln=12.5, wide=1.5):
    """one of his two swords, grip at (x, y), pointing along a. Sharp pale edge on the outside of the curve, night-blue spine inside, little moon in the guard. out = where the edge faces (-1 left, 1 right)."""
    c, tr = (SUN, GOLD) if gold else (VIOLET, SILVER); d, n = (sin(a), cos(a)), (cos(a), -sin(a)); k = -1 if n[0] * out - n[1] * .35 > 0 else 1
    at = lambda v, w=0: (x + d[0] * v + n[0] * w * k, y + d[1] * v + n[1] * w * k); u = [i / 10 for i in range(11)]; h = wide * max(1, ln / 13); row = lambda w0, w1, b: [at(1.5 + (ln - 1.5) * q, w0 + (w1 - w0) * q ** 3 + b * q ** 2) for q in u]
    p.poly(row(-h, 0, 3.2) + row(h, 0, 3.2)[::-1], dim(c, .34)); p.poly(row(-h, 0, 3.2) + row(h * .23, 0, 3.2)[::-1], c); p.poly(row(-h, 0, 3.2) + row(-h * .3, 0, 3.2)[::-1], lit(c, .8))
    p.line([at(-2.4), at(.4)], (70, 58, 130), 1.4); p.line([at(1.2, -2), at(1.2, 2)], tr, 1.4); p.oval(*at(1.2), .8, W)


def dancer(x, y, t, arms=(-.5, .5), hold=(-.6, .6), legs=(-.2, .2), lean=0, back=False, flip=False, shut=False, glow=None, front=(0, 1), tail=0, ln=12.5, edge=(1, 1), reach=5):
    """feet at (x, y), 20 high. arms / hold / legs as in the kit (0 = down, + = right, pi = up). The gold Waxing blade is always in his right hand, the violet Waning in his left. back: seen from behind. tail lifts the ponytail. ln = blade length (0: the blades are the cut that is drawn over him), edge -1 = that blade turned over. reach = arm length."""
    x = 32 - x if flip else x; im = Image.new("RGBA", (32, 32)); hx, top = x + lean, y - 20.4
    put = lambda p: im.alpha_composite(shrink(p.im))
    def pony():
        p = Pen(); lock(p, hx - 1, top + .8, 10 + min(tail, 0), 1.5 + tail, 2.3, dim(HAIR, .3), t, 0, 8 - tail); lock(p, hx - 1, top + .1, 9 + min(tail, 0), 1.5 + tail, 1.4, lit(HAIR, .12), t, 0, 7 - tail); p.oval(hx - 1.4, top + .4, 1.5, RED); put(p)
    def arm(i):
        a = arms[i]; X, Y = x + lean * .7 + (-3 if i == 0 else 3), y - 9.3; at = lambda v: (X + sin(a) * v, Y + cos(a) * v); e, h = at(reach - 2.6), at(reach); c = SLEEVE if i == 0 else dim(SLEEVE, .22); right = (i == 0) != back
        if ln: p = Pen(); moonblade(p, *h, hold[i], right, (2 * i - 1) * edge[i], ln); put(p)
        p = Pen(); p.limb([(X, Y), e], c, 2.8); p.oval(*at(reach - 1.5), 1.35, CUFF); p.oval(*h, 1.25, SKIN)
        if right: p.oval(X, Y - .3, 1.9, SILVER); p.oval(X - .5, Y - .8, .9, W)                                       # one silver shoulder plate
        put(p)
    if not back: pony()
    [arm(i) for i in (0, 1) if i not in front]; p = Pen()
    for i in (1, 0): X = x - 1.8 + 3.6 * i; q = legs[i]; fx, fy = X + sin(q) * 5, y - 6.4 + cos(q) * 5; p.line([(X, y - 5), (fx, fy)], (150, 40, 60), 2); p.rect(fx - 1.3, fy, fx + 1.9, fy + 1.5, GOLD if i == 0 else dim(GOLD, .3), .3)
    put(p); p = Pen(); a, b = sin(legs[0]) * 3.2, sin(legs[1]) * 3.2                                                 # wide trousers, red hem, white sash ends
    p.poly([(x - 2.8, y - 6.6), (x + 2.8, y - 6.6), (x + 4 + b, y - 2), (x + .4 + (a + b) / 2, y - 2.6), (x - 4 + a, y - 2)], PANTS); p.poly([(x + .8, y - 6.6), (x + 2.8, y - 6.6), (x + 4 + b, y - 2), (x + 1.2 + b * .6, y - 2.4)], dim(PANTS)); p.line([(x - 3.6 + a, y - 2.3), (x - .6 + a, y - 2.4)], RED, .9)
    p.poly([(hx - 3, y - 11), (hx + 3, y - 11), (x + 2.8, y - 6.8), (x - 2.8, y - 6.8)], SILVER if not back else (70, 66, 104)); p.poly([(hx + 1.4, y - 11), (hx + 3, y - 11), (x + 2.8, y - 6.8), (x + 1.4, y - 6.8)], dim(SILVER, .4)); p.rect(x - 3, y - 7.2, x + 3, y - 5.9, RED); put(p)
    rows = BACK if back else [r if not shut or i not in (6, 7) else (r.replace("W", "S").replace("B", "S") if i == 6 else r.replace("W", "K").replace("B", "K")) for i, r in enumerate(FACE)]
    px(im, rows, hx - 5, top + .4, {"H": HAIR, "L": lit(HAIR, .36), "D": dim(HAIR, .4), "R": RED, "r": dim(RED), "S": SKIN, "s": dim(SKIN, .25), "W": glow or W, "B": W if glow else (112, 60, 226), "M": (160, 84, 80), "K": K})
    if back: pony()
    [arm(i) for i in (0, 1) if i in front]
    return im.transpose(Image.FLIP_LEFT_RIGHT) if flip else im


def phase_moon(s, x, y, r, f):                            # new at frame 0, full at 8; gold while it waxes, violet while it wanes
    q = tau * f / F; c = mix((236, 236, 250), (214, 204, 255), ease((f - 6) / 4)); p = Pen(); p.oval(x, y, r, dim(c, .16)); p.oval(x - .7, y - .7, r - .9, c); p.oval(x - 3, y - 4, 2.4, lit(c, .7))
    for a, b, k in ((-6, 3, 2), (5, -6, 1.7), (7, 2, 1.3), (-3, 8, 1.4), (-7, -5, 1.2)): p.oval(x + a, y + b, k, dim(c, .15))
    v = [i / 16 * 2 - 1 for i in range(17)]; w = [(max(0, 1 - i * i)) ** .5 * (r + .3) for i in v]; far, k = (-1, cos(q)) if q <= pi else (1, -cos(q))
    p.poly([(x + far * h, y + i * r) for i, h in zip(v, w)] + [(x + k * h, y + i * r) for i, h in list(zip(v, w))[::-1]], (50, 46, 104))
    s.im.alpha_composite(shrink(p.im, False))
    if f in (7, 8, 9): p = Pen(); slash(p, x, y, r + .8, 1.2, 2.6, 1.6, CYAN, False); slash(p, x, y, r + .8, -1.2, -2.6, 1.6, CYAN, False); s.put(p, False)       # cyan edge light at full moon


def dots(s, f):                                           # the old icon's three moon dots, two violet and one silver; the angles leave the hands and blades free at full moon
    for a, c in ((200, VIOLET), (340, SILVER), (142, VIOLET)):
        a = tau * (a / 360 + (f - 7.5) / F); x, y = 16 + max(-10, min(10, 14 * cos(a))), 15 + max(-10, min(9, 13 * sin(a))); px(s.im, ["LC", "Cd"], x - 1, y - 1, {"L": lit(c, .7), "C": c, "d": dim(c, .3)})


def cyan_glint(im, f):                                    # the old icon's cyan: the light that runs round the violet frame (same path as the kit's white one)
    q = [(x, 2) for x in range(2, 30)] + [(29, y) for y in range(3, 30)] + [(x, 29) for x in range(28, 1, -1)] + [(2, y) for y in range(28, 2, -1)]
    for i in range(11): im.putpixel(q[(int(f / F * len(q)) - i) % len(q)], mix(CYAN, PALE, max(0, i - 6) / 5))
    return im


POSES = dict(
    low=dict(arms=(.75, -.75), hold=(1.25, -1.25), edge=(-1, -1), legs=(-.5, .5), shut=True), gold=dict(arms=(-1.7, .7), hold=(-1.9, .9), legs=(-.5, .6), lean=-1), goldend=dict(arms=(-1.1, .9), hold=(-.8, 1.2), legs=(-.5, .5), tail=1),
    turn=dict(arms=(-1.5, 1.5), hold=(-1.6, 1.6), legs=(-.2, .4), tail=3), rear=dict(arms=(-1.5, 1.5), hold=(-1.7, 1.7), legs=(-.3, .3), back=True, tail=4),
    cross=dict(arms=(-2.5, 2.5), hold=(2.21, -2.21), ln=21, edge=(-1, -1), legs=(-.4, .4), tail=-6, reach=8.8), open=dict(arms=(-1.2, 1.2), hold=(-.8, .8), legs=(-.6, .6), glow=(180, 130, 255), tail=4, ln=0), after=dict(arms=(-.9, .9), hold=(-.75, .75), legs=(-.3, .3), tail=2, ln=10),
    vio=dict(arms=(-.7, 1.7), hold=(-.9, 1.9), legs=(-.6, .5), lean=1), vioend=dict(arms=(-.9, 1.1), hold=(-1.2, .8), legs=(-.5, .5), tail=1), close=dict(arms=(-.5, .5), hold=(-.1, .1), legs=(-.4, .4), shut=True))
SEQ = ("low", "low", "gold", "gold", "goldend", "turn", "rear", "cross", "cross", "open", "after", "vio", "vio", "vioend", "close", "low")


def phase_dancer(f):
    """0-1 low under a dark moon, blades crossed; 2-4 the gold blade cuts as the moon waxes; 5-6 he spins; 7-8 full moon, blades crossed before it (the old icon's sign); 9-10 the great crossed cut; 11-13 the violet blade cuts as it wanes; 14-15 lands"""
    pose = SEQ[f]; near = pose == "cross"; s = Scene("Unique", PALE, f, floor=(92, 104, 176), sky=(44, 74, 190)); phase_moon(s, 16, 14.6, 11.4, f); s.bake()
    if f == 10: p = Pen(); slash(p, 16, 14.6, 12.4, 1.1, 2.8, 2.4, SUN); s.put(p)                                       # the cut fades behind him
    dots(s, f); y = 34.6 if near else 27.6 - {4: 1, 5: 2, 6: 3, 9: 2, 10: 2}.get(f, 0); s.paste(dancer(16 + {3: -1, 12: 1}.get(f, 0), y, s.t, **POSES[pose]))
    if f in (5, 6):                                       # both blades as one ring of light round him, gold on his right
        p = Pen(); q = [(16 + 11 * cos(pi * i / 24), y - 6.6 + 4 * sin(pi * i / 24)) for i in range(25)]; k = 14 if f == 5 else 10
        for c, w in zip((VIOLET, SUN) if f == 5 else (SUN, VIOLET), (q[:k + 1], q[k:])): p.line(w, dim(c, .2), 2.6); p.line([(a, b - .5) for a, b in w], lit(c, .65), 1)
        s.put(p)
    if f in (2, 3, 4): u = (f - 2) / 2; p = Pen(); slash(p, 19, 18, 14, -.3 - .5 * u, -2.2 - .7 * u, (5.4, 4.8, 2.4)[f - 2], SUN); s.put(p)
    if f in (11, 12, 13): u = (f - 11) / 2; p = Pen(); slash(p, 13, 18, 14, .3 + .5 * u, 2.2 + .7 * u, (5.4, 4.8, 2.4)[f - 11], VIOLET); s.put(p)
    if near: p = Pen(); burst(p, 16, 11.6, 2.6 if f == 7 else 4, SUN); s.put(p)          # the gold stone where the blades meet
    if f == 9:
        for a, c, b in ((.84, VIOLET, -3), (2.3, SUN, 3)): p = Pen(); cut(p, 16, 19, a, 31, 4.6, c, b); s.put(p)
        p = Pen(); burst(p, 16, 19, 6, SUN); s.put(p)
    return cyan_glint(s.done(), f)


DASH = ["..HHHHH.", ".LLHHHHH", "LLHHHHHD", "RRRRRRRr", "HHLHHHHD", "HHSSWBSW", "HHSSWBSW", ".HSSSSSS", "..sSSSS."]


def dasher(s):
    """He faces right and leans into the dash: right arm (near, gold blade) low in front, left arm (far, violet blade) high in front."""
    a, hr, hl = 2.2, (17, 22), (17.4, 13.8)
    p = Pen(); lock(p, 8.6, 10.6, 5.4, 0, 1.9, HAIR, .1, 0, 3); s.put(p)                                              # ponytail
    p = Pen(); moonblade(p, *hl, a, False, -1, 13, 1.8); s.put(p); p = Pen(); p.limb([(12.6, 19), (15.8, 15.8)], dim(SLEEVE, .1), 2.4); p.oval(*hl, 1.4, SKIN); s.put(p)
    p = Pen(); p.limb([(10.4, 22), (13.2, 25), (15, 26)], PANTS, 3.4); p.rect(13.6, 26, 17.2, 27.6, GOLD, .3)    # one Pen for the whole body, so no black line cuts it: front leg
    p.limb([(9.4, 22), (6.4, 25)], PANTS, 3); p.poly([(5.6, 24.2), (7.2, 26.2), (4.6, 28), (3, 26.6)], dim(GOLD, .25))         # trailing leg
    p.poly([(9.4, 17), (14, 17), (11.8, 22), (7.8, 21)], SILVER); p.poly([(12.4, 17), (14, 17), (11.8, 22), (10.6, 21.6)], dim(SILVER, .4)); p.line([(8.4, 21), (12, 22)], RED, 1.5); s.put(p)
    px(s.im, DASH, 8, 8, {"H": HAIR, "L": lit(HAIR, .36), "D": dim(HAIR, .4), "R": RED, "r": dim(RED), "S": SKIN, "s": dim(SKIN, .25), "W": W, "B": (112, 60, 226)})
    p = Pen(); moonblade(p, *hr, a, True, -1, 13, 1.8); s.put(p); p = Pen(); p.limb([(11, 19), (14.6, 21.4)], SLEEVE, 2.6); p.oval(11, 18.8, 1.7, W); p.oval(*hr, 1.4, SKIN); s.put(p)


def eclipse_step(f):
    """Still. Three big shapes: one eclipse, the dancer leaping out of it, his two parallel blades (the old icon's pair), which cut the moon's silver crescent in two."""
    s = Scene("Extra", SUN, 0, sky=(54, 60, 170)); cx, cy, r = 19, 12.6, 9.2
    p = Pen(); p.oval(cx, cy, r, SUN); p.oval(cx + .2, cy + .2, r - 1.7, (46, 32, 100)); slash(p, cx, cy, r, .7, 3.05, 3.6, SILVER, False); s.put(p)
    for q, c in (([(3, 18.6), (8.8, 14.2), (8.8, 17)], VIOLET), ([(3, 23.4), (8.4, 18.8), (8.2, 21.6)], SUN)): p = Pen(); p.poly(q, c); s.put(p)             # two speed trails
    dasher(s); return s.done()


ICONS = [("eclipse_step", "Eclipse Step", "Extra", "He dashes through the gap between moon and sun, cuts and blinds everything in the path, and comes out faster.", eclipse_step),
         ("phase_dancer", "Phase Dancer", "Unique", "His whole sword dance: he moves with the moon, gold blade while it waxes, violet while it wanes, one great crossed cut at full moon.", phase_dancer)]
if __name__ == "__main__":
    done = []
    for sid, name, kind, line, fn in ICONS: fr = save(HERE, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), "frames", f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(HERE, "sheet"), "Moonblade Dancer icons (scripted pixel art, preview only)", steps=(0, 3, 8, 12))

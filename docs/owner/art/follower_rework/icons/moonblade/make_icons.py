"""Moonblade Dancer skill icons (preview only, scripted pixel art). usage: python make_icons.py
Draws his proposed new look (../../moonblade/look_before_after.png) with the shared kit's pen; the dancer, the moon and the eclipse are drawn here."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
VIOLET, PALE, SUN, SILVER = (150, 104, 255), (196, 178, 255), (255, 206, 92), (214, 218, 238)
SKIN, HAIR, SLEEVE, PANTS, RED, CUFF = (226, 170, 128), (128, 88, 176), (74, 74, 190), (62, 62, 164), (222, 48, 60), (246, 240, 228)
FACE = ["..LLHHHH..", ".LLHHHHHD.", "LLHHLHHHHD", "RRRLRRRRRr", "HHLHHDHHHD", "HHSHSSSHHD", "HSWBSSWBHD", "HSWBSSWBHD", "HSSSSSSsHD", "H.SSMMs.HD", "H.......D."]
BACK = ["..LLHHHH..", ".LLHHHHHD.", "LLHHHHHHHD", "LHHHDHHDHD", "RRRRRRRRRr", "LHHHDHHDHD", "LHHDHHHDHD", "LHHDHHHDHD", "HHHDHHDHHD", ".HHDHHDHD.", "..HD..HD.."]


def dancer(x, y, t, arms=(-.5, .5), hold=(-.6, .6), legs=(-.2, .2), lean=0, back=False, flip=False, shut=False, glow=None, front=(0, 1), tail=0, blades=True):
    """feet at (x, y), 20 high. arms / hold / legs as in the kit (0 = down, + = right, pi = up). back: seen from behind. tail lifts the ponytail."""
    x = 32 - x if flip else x; im = Image.new("RGBA", (32, 32)); hx, top = x + lean, y - 20.4
    put = lambda p: im.alpha_composite(shrink(p.im))
    def pony():
        p = Pen(); lock(p, hx - 1, top + .8, 10, 1.5 + tail, 2.3, dim(HAIR, .3), t, 0, 8 - tail); lock(p, hx - 1, top + .1, 9, 1.5 + tail, 1.4, lit(HAIR, .12), t, 0, 7 - tail); p.oval(hx - 1.4, top + .4, 1.5, RED); put(p)
    def arm(i):
        a = arms[i]; X, Y = x + lean * .7 + (-3 if i == 0 else 3), y - 9.3; e = (X + sin(a) * 2.4, Y + cos(a) * 2.4); h = (X + sin(a) * 5, Y + cos(a) * 5); c = SLEEVE if i == 0 else dim(SLEEVE, .22)
        if blades: p = Pen(); weapon(p, ("curved", VIOLET, SILVER) if i == 0 else ("curved", SUN, GOLD), *h, hold[i], .92); put(p)
        p = Pen(); p.limb([(X, Y), e], c, 2.8); p.oval(X + sin(a) * 3.5, Y + cos(a) * 3.5, 1.35, CUFF); p.oval(*h, 1.25, SKIN)
        if i == 0: p.oval(X, Y - .3, 1.9, SILVER); p.oval(X - .5, Y - .8, .9, W)                                       # one silver shoulder plate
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


def petals(s, items):                                     # two-tone petals, placed by pixel
    for x, y, c in items: px(s.im, [".L", "Cd"] if int(x + y) % 2 else ["L.", "Cd"], x - 1, y - 1, {"L": lit(c, .7), "C": c, "d": dim(c, .3)})


def phase_dancer(f):
    """0-1 low under a dark moon, blades crossed; 2-4 the gold blade cuts right as the moon waxes; 5-6 he spins up; 7-10 full moon, the great crossed cut; 11-12 the violet blade cuts left; 13-15 lands"""
    s = Scene("Unique", PALE, f, floor=(92, 104, 176), sky=(44, 74, 190)); phase_moon(s, 16, 14.6, 11.4, f)
    if 7 <= f <= 9: s.e.ellipse((4, 2, 28, 26), outline=(60, 50, 100), width=1)
    s.bake(); hop = {4: 1, 5: 2, 6: 3, 7: 3, 8: 3, 9: 3, 10: 2, 11: 1}.get(f, 0); y = 27.6 - hop; g = lambda k: dict(
        low=dict(arms=(.75, -.75), hold=(1.9, -2.6), legs=(-.5, .5), shut=True), gold=dict(arms=(-.7, 1.7), hold=(-.9, 1.9), legs=(-.6, .5), lean=1), goldend=dict(arms=(-1.1, 2.3), hold=(-1.5, 2.7), legs=(-.5, .6)),
        left=dict(arms=(-1.3, 1.3), hold=(-1.3, 1.3), legs=(-.2, .5), flip=True, tail=3), rear=dict(arms=(-1.5, 1.5), hold=(-1.9, 1.9), legs=(-.3, .3), back=True, tail=4),
        full=dict(arms=(-2.2, 2.2), hold=(-2.95, 2.3), legs=(-.7, .5), glow=(180, 130, 255), tail=5), vio=dict(arms=(-1.7, .7), hold=(-1.9, .9), legs=(-.5, .6), lean=-1, tail=2), vioend=dict(arms=(-1.1, .9), hold=(-.9, 1.2), legs=(-.5, .5)), close=dict(arms=(-.5, .5), hold=(.1, -.6), legs=(-.4, .4), shut=True))[k]
    seq = ("low", "low", "gold", "gold", "goldend", "left", "rear", "full", "full", "full", "full", "vio", "vio", "vioend", "close", "low"); ang = tau * f / F
    petals(s, [(16 + 10.5 * cos(ang + tau * i / 5), 14.5 + 9.5 * sin(ang + tau * i / 5), ((250, 150, 206), PALE)[i % 2]) for i in range(5)])
    dx = {2: 0, 3: 1, 11: 0, 12: -1}.get(f, 0); s.paste(dancer(16 + dx, y, s.t * 1, **g(seq[f])))
    if f in (5, 6): 
        p = Pen(); q = [(16 + 11 * cos(pi * i / 24), y - 6.6 + 4 * sin(pi * i / 24)) for i in range(25)]; k = 10 if f == 5 else 15             # both blades as one spinning ring
        for c, w in ((SUN, q[:k + 1]), (VIOLET, q[k:])): p.line(w, dim(c, .2), 2.6); p.line([(a, b - .5) for a, b in w], lit(c, .65), 1)
        s.put(p)
    if f in (2, 3, 4): u = (f - 2) / 2; p = Pen(); slash(p, 13, 18, 14, .3 + .5 * u, 2.2 + .7 * u, (5.4, 4.8, 2.4)[f - 2], SUN); s.put(p)
    if f in (11, 12, 13): u = (f - 11) / 2; p = Pen(); slash(p, 19, 18, 14, -.3 - .5 * u, -2.2 - .7 * u, (5.4, 4.8, 2.4)[f - 11], VIOLET); s.put(p)
    if 8 <= f <= 10:
        for i, (a, c) in enumerate(((2.3, SUN), (.84, VIOLET))):
            p = Pen(); cut(p, 16, 20, a, (30, 31, 27)[f - 8], (5, 3.8, 1.8)[f - 8], c, 3 if i else -3); s.put(p)
        if f == 8: p = Pen(); burst(p, 16, 20, 7, PALE); s.put(p)
    return s.done()


def eclipse_step(f):
    """Still. He bursts out of a black sun with both blades, two trails of moon and sun light behind him."""
    s = Scene("Extra", SUN, 0, sky=(54, 60, 170)); cx, cy, r, n = 13.6, 13, 7.8, 12
    q = lambda i, k: (cx + sin(i * pi / n) * (r + (4 if i % 4 == 0 else 2.6 if i % 2 == 0 else .6) * k), cy - cos(i * pi / n) * (r + (4 if i % 4 == 0 else 2.6 if i % 2 == 0 else .6) * k)); p = Pen()
    for c, a in ((SUN, 0), (VIOLET, n)):                  # the sun's fire on the right, the moon's on the left, he is in the gap
        for col, k in ((dim(c, .4), 1), (c, .7), (lit(c, .6), .35)): p.poly([(cx, cy)] + [q(i, k) for i in range(a, a + n + 1)], col)
    p.oval(cx, cy, r, W); p.oval(cx, cy, r - 1.1, (16, 10, 40)); p.oval(cx - 2.6, cy - 3, 3.4, (38, 26, 82)); s.put(p)
    for y0, y1, c in ((21, 21, VIOLET), (26, 25, SUN)): p = Pen(); p.poly([(3, y0), (15, y1 - 1.6), (15, y1 + 1.6), (3, y0 + 1)], c); p.poly([(5, y0 + .3), (15, y1 - 1), (15, y1 + .1)], lit(c, .75)); s.put(p)
    s.paste(dancer(18.6, 30.4, .15, arms=(-.9, 2.3), hold=(-1.5, 2.6), legs=(-.9, .7), lean=1, tail=-1.5)); return s.done()


ICONS = [("eclipse_step", "Eclipse Step", "Extra", "He dashes through the gap between moon and sun, cuts and blinds everything in the path, and comes out faster.", eclipse_step),
         ("phase_dancer", "Phase Dancer", "Unique", "His whole sword dance: he moves with the moon, gold blade while it waxes, violet while it wanes, one great crossed cut at full moon.", phase_dancer)]
if __name__ == "__main__":
    done = []
    for sid, name, kind, line, fn in ICONS: fr = save(HERE, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), "frames", f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(HERE, "sheet"), "Moonblade Dancer icons (scripted pixel art, preview only)", steps=(0, 3, 8, 11))

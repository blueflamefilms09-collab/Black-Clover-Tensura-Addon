"""Void Fletcher icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
import icon_kit
from icon_kit import *
VIOLET, LIT, HOT, VOID, NIGHT = (155, 92, 255), (196, 140, 255), (246, 234, 255), (30, 14, 58), (52, 74, 170)
# her new look: violet hood with a gold edge and gem, silver hair over one eye, the other eye violet
icon_kit.HEADS["fletcher"] = ["...lCCCCC...", ".llCCCCCCCc.", "lCCCTTTTTTc.", "lCCTTTEETTTc", "CCTTLLLHHHTT", "CCTLLLHHHSST", "CcTLLHHHSSST", "CcTLHHHSBWST", "CcTLHHHSBWST", "CcTHHHDSSSsT", ".cTHHDSMMsT."]
HER = Look(skin=(238, 208, 196), hair=(204, 202, 228), eye=(168, 60, 255), top=(98, 62, 178), leg=(48, 38, 84), trim=(240, 186, 82), front="fletcher", cape=(70, 40, 142), emblem=HOT)


def dark_star(p, x, y, r, a=0):                          # her arrow head: four long gold points, four short violet ones, a black heart
    p.star(x, y, r * .74, VIOLET, a + pi / 4, n=4, inner=.55); p.star(x, y, r, GOLD, a, n=4, inner=.36)
    p.oval(x, y, r * .4, HOT); p.oval(x, y, r * .29, VOID)
def bow(p, x, y, a, pull=0, k=1.0, string=True):         # black-gold longbow with a thread of light; a = where it aims; returns the nock
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, w: (x + (d[0] * v + n[0] * w) * k, y + (d[1] * v + n[1] * w) * k); b = 1 + .22 * pull
    q = [at(.8 - 4.6 * b * abs(i / 8 - 1) ** 1.8 + (1.5 if i in (0, 16) else 0), (i - 8) * (1.05 - .05 * pull)) for i in range(17)]; nock = at(-3.8 - 4 * pull, 0)
    if string: p.line([q[1], nock, q[-2]], HOT, .75)
    p.line(q, (150, 92, 34), 2.1 * k); p.line(q[1:-1], GOLD, 1.3 * k); p.line(q[6:11], VOID, 2 * k); p.oval(*q[0], .9 * k, LIT); p.oval(*q[-1], .9 * k, LIT); return nock
def arrow(p, x, y, a, ln, r, w=1.1):                     # nock at (x, y); star head at the far end; returns the head
    h = (x + sin(a) * ln, y + cos(a) * ln); n = (cos(a), -sin(a)); p.line([(x, y), h], LIT, w); p.line([(x, y), h], HOT, w * .45)
    for v in (.4, 2): c = (x + sin(a) * v, y + cos(a) * v); p.line([(c[0] - sin(a) * 1.6 + n[0] * 1.7, c[1] - cos(a) * 1.6 + n[1] * 1.7), c, (c[0] - sin(a) * 1.6 - n[0] * 1.7, c[1] - cos(a) * 1.6 - n[1] * 1.7)], GOLD, .9)
    dark_star(p, *h, r); return h
def hand(s, x, y): p = Pen(); p.oval(x, y, 1.35, HER.skin); s.put(p)


def dark_star_arrow(f):                                  # still: the moment after the shot, the dark star bigger than she is
    s = Scene("Extra", VIOLET, 5, "stars", sky=NIGHT); a = 2.42; hx, hy = 19.6, 12.4; d = (sin(a), cos(a)); n = (d[1], -d[0])
    for w, c in ((5.4, (44, 20, 92)), (3, (70, 36, 120))): s.e.polygon([(hx + n[0] * w, hy + n[1] * w), (hx - d[0] * 25, hy - d[1] * 25), (hx - n[0] * w, hy - n[1] * w)], fill=c)
    s.bake(); lay, h = figure(HER, 9, 35.6, .1, arms=(-1.3, (1.5, 2)), legs=(-.3, .4), talk=True); s.paste(lay)
    p = Pen(); bow(p, 18.2, 25.2, 2.1, 0, .8); s.put(p); hand(s, 18.2, 25.2)
    p = Pen(); p.line([(hx, hy), (hx - d[0] * 7, hy - d[1] * 7)], LIT, 2); p.line([(hx, hy), (hx - d[0] * 7, hy - d[1] * 7)], HOT, .9); dark_star(p, hx, hy, 9.4); s.put(p); return s.done()


def far_seeing_eye(f):                                   # still: close-up of her one open eye; a foe burns in the pupil
    s = Scene("Extra", VIOLET, 5, sky=NIGHT); d = Pen(); skin = HER.skin
    d.rect(3, 3, 29, 29, dim(skin, .3)); d.oval(17, 26, 13, skin, 7); s.put(d, False)
    p = Pen(); x, y = 16.6, 16.8
    p.poly([(4.6, y + .6), (9, y - 5.4), (15, y - 8), (21, y - 7), (26.4, y - .6), (22.6, y + 5), (16.4, y + 7), (10, y + 5)], HOT); s.put(p)
    p = Pen(); p.oval(x, y - .4, 6.7, dim(VIOLET, .4)); p.oval(x, y - .4, 5.9, VIOLET); p.oval(x, y + 1.6, 4.9, LIT, 3.8); s.put(p, False)
    px(s.im, ["R.....R", "RR...RR", "RRRRRRR", "RYRRRYR", "RRRRRRR", ".RKKKR.", "..RRR.."], x - 4, y - 4, {"R": (255, 92, 84), "Y": (255, 236, 130), "K": (70, 10, 40)})
    p = Pen(); p.poly([(3, y + .4), (8.6, y - 6.8), (15, y - 9.8), (21.6, y - 8.8), (29, y - 1.2), (21.4, y - 6.4), (15, y - 7.4), (9.6, y - 4.8)], (58, 34, 96)); s.put(p, False)
    p = Pen(); p.poly([(3, 3), (29, 3), (29, 7.4), (16, 4.4), (3, 9)], HER.top); p.poly([(27, 6), (29, 6), (29, 29), (25.4, 29)], dim(HER.top)); p.line([(25, 28), (27.4, 8), (16, 5), (3, 9)], HER.trim, 1.7); s.put(p)
    p = Pen()
    for x0, x1, w, c in ((2, 5, 5.6, dim(HER.hair, .25)), (5, 9.6, 3.6, HER.hair), (3, 5.4, 2.4, lit(HER.hair, .7))): p.poly([(x0, 7), (x0 + w, 6), (x1 + w * .1, 28), (x0 + .4, 21)], c)
    s.put(p); p = Pen(); p.star(23.4, 12.4, 3, HOT, n=4, inner=.3); s.put(p, False); s.e.ellipse((x - 7, y - 7.4, x + 7, y + 6.6), outline=(60, 24, 110)); return s.done()


FAN = (3.62, 3.3, 2.98, 2.66)                            # directions of the four star-arrows in the quiver
def starlit_quiver(f):                                   # she takes a star out of the quiver on her back, draws, looses; the foe bursts; a new star grows
    s = Scene("Unique", VIOLET, f, "stars", sky=NIGHT); y = 32.6; x = 9.8; shot = f >= 8
    hurt = 1 if f == 10 else 0; fx = 25.4 + (2 * ease(span(f, 10, 13)) if f >= 10 else 0)
    if f < 11: s.paste(foe(fx, 32.6, hurt=hurt), alpha=.5 if f == 0 else 1)
    elif f < 14: up, low = halves(foe(fx - 1.6, 32.6), 28, 18); v = span(f, 10, 14); s.paste(low, 0, 2 * v, 1 - v); s.paste(up, 2 * v, -5 * v, 1 - v)
    q = [1, 1, 1, 1]; q[3] = 1 if f < 2 else ease(span(f, 11, 15)) if f > 11 else 0
    for i, a in enumerate(FAN):                          # the quiver breathes: stars rise one after another
        if q[i] > .1: r = 12.6 + 1.5 * sin(tau * (s.t * 2 - i / 4)); tx, ty = 9.6 + sin(a) * r * 1.05 * q[i], 20.4 + cos(a) * r * q[i]; p = Pen(); p.line([(9.6, 20.4), (tx, ty)], VIOLET, 1.1); s.put(p); small_star(s.im, tx, ty, GOLD if i % 2 == 0 else LIT, 7 if q[i] > .7 else 5)
    p = Pen(); p.poly([(4.4, 11.4), (14.6, 11.4), (13.4, 18), (5.6, 18)], (112, 62, 40)); p.rect(4, 11, 15, 12.4, GOLD); s.put(p)
    pull = ease(span(f, 4, 7)) if not shot else 0; reach = 1 - ease(span(f, 2, 4)); back = span(f, 12, 15); reach = max(reach, back) if f > 11 else reach; kick = 1 - span(f, 8, 11) if shot else 0
    if f < 2 or f > 11: la = (2.9, 2.75) if f < 2 else (1.2 + 1.7 * back, 1.2 + 1.55 * back)
    elif f < 5: la = (2.9 - 1.6 * (f - 1) / 3, 2.7 - 1.1 * (f - 1) / 3)
    else: la = (1.35 - 1.9 * pull, 1.5) if not shot else (-1.2, -1.6 + .8 * span(f, 8, 11))
    lay, h = figure(HER, x - 1 * kick, y, s.t, arms=(la, 1.55), legs=(-.3, .3), lean=-.6 * pull - .8 * kick, eyes=VIOLET if 5 <= f <= 9 else None, front=(1,) if f < 2 or f > 11 else (1, 0), talk=8 <= f < 11); s.paste(lay)
    bx, by = h[1][0] + 1, h[1][1] - .2; p = Pen(); nk = bow(p, bx, by, pi / 2, pull, .86); s.put(p); hand(s, bx, by)
    if 2 <= f < 4: p = Pen(); u = (f - 1) / 3; arrow(p, h[0][0], h[0][1], 2.6 - .9 * u, 9, 4.6); s.put(p); hand(s, *h[0])
    elif 4 <= f < 8: p = Pen(); arrow(p, nk[0], nk[1], pi / 2, 9.4, 5 + .6 * (f % 2)); s.put(p); hand(s, *nk)
    elif f in (8, 9): p = Pen(); X = (21.6, 26)[f - 8]; beam(p, X - 14 + 4 * (f - 8), by, X, by, 3, LIT, s.t); dark_star(p, X, by, 6); s.put(p); s.e.line((14, by, 27, by), fill=(50, 26, 90), width=3)
    elif 10 <= f < 13: p = Pen(); burst(p, 23.4, by, (8.6, 6.4, 3.4)[f - 10], VIOLET, a=.3 * (f - 10)); s.put(p)
    return s.done()


LIMB = [(-cos(i * pi / 6), sin(i * pi / 6)) for i in range(7)]
def eternal_constellation(f):                            # seven stars light up as a bow in the sky; it draws and drops a dark star on the foe
    s = Scene("Ultimate", VIOLET, f, "stars", sky=NIGHT); cx, cy = 17.4, 7.6; pull = ease(span(f, 4, 8)) if f < 9 else 0; out = span(f, 12, 16)
    P = [(cx + a * (9.6 - pull), cy + b * (6.4 + .8 * pull)) for a, b in LIMB]; on = [f + 2.4 > i and out * 7 <= i + .6 for i in range(7)]; nock = (cx, cy - 3.6 * pull); hx, hy = 21.6, 35; land = 21
    if f < 10: s.paste(foe(hx, hy, arms=(1.2, 1.4) if f < 6 else (2.4, 2.6)), alpha=(.35, .7)[f] if f < 2 else 1)
    p = Pen()
    for i in range(6):
        if on[i] and on[i + 1]: p.line([P[i], P[i + 1]], LIT, 1)
    if on[0] and on[6]: p.line([P[0], nock, P[6]], HOT, .8)
    s.put(p)
    for i, (a, b) in enumerate(P):
        if not on[i]: continue
        if i % 3 == 0 or abs(f + 1.4 - i) < 1: small_star(s.im, a, b, GOLD if i % 3 == 0 else LIT, 7)
        else: px(s.im, [".L.", "LWL", ".L."], a - 1, b - 1, {"L": LIT, "W": W})
    if 5 <= f < 9: p = Pen(); g = ease(span(f, 4, 7)); arrow(p, nock[0], nock[1], .12, 5 + 5 * g, 2.6 + 3.4 * g, 1.4); s.put(p)
    elif f == 9: p = Pen(); tongue(p, hx - .4, 21, 16, 9, 0, (dim(VIOLET, .3), VIOLET, HOT)); dark_star(p, hx - .4, 19.4, 7.4, .2); s.put(p)
    elif f >= 10:
        u = span(f, 10, 15); p = Pen()
        if f < 13: burst(p, hx, 22.6, (12.4, 9.6, 6)[f - 10], VIOLET, a=.25 * (f - 10)); s.put(p)
        if f == 10: s.e.rectangle((4, 4, 27, 27), fill=(54, 34, 90))
        for i, a in enumerate((2.0, 2.6, 3.4, 4.1)):
            if f > 10 and u < .9: r = 4 + 11 * pop(u); small_star(s.im, hx + sin(a) * r, 24 + cos(a) * r * .8 + 5 * u * u, GOLD if i % 2 else LIT, 5)
        if f > 11:                                       # night glass stands where the star fell
            p = Pen(); v = 1 - span(f, 13.5, 16.2)
            for q, t, w in ((-4.4, -7, 3.6), (4, 6.6, 3.6), (0, .6, 4.6)): shard(p, hx + q, 29, hx + t, 29 - (12 if q == 0 else 8) * v, w, VIOLET)
            s.put(p)
    s.bake(); kick = 1 - span(f, 9, 12) if f >= 9 else 0; up = .5 * pull
    lay, _ = figure(HER, 8.2, 36 + kick, s.t, arms=(-.5 - up, (1.6, 2.7 + .2 * pull)) if f < 9 else (-.9, (1.7 - .5 * out, 1.4 - .3 * out) if f < 14 else (1.9, 2.4)), eyes=VIOLET if 5 <= f < 12 else None, talk=8 <= f < 12); s.paste(tint(lay, HOT, .3) if f == 10 else lay); return s.done()


ICONS = [("dark_star_arrow", "Dark Star Arrow", "Extra", "She looses an arrow made of a dark star. It pierces everything in a long line and leaves it withering.", dark_star_arrow),
         ("far_seeing_eye", "Far-Seeing Eye", "Extra", "Her one open eye finds foes within sixteen blocks, even through walls; they glow.", far_seeing_eye),
         ("starlit_quiver", "Starlit Quiver", "Unique", "Her quiver is full of stars: she takes one, draws and shoots. Wakes five passives and holds six bow attacks.", starlit_quiver),
         ("eternal_constellation", "Eternal Constellation", "Ultimate", "Seven stars become a bow in the sky and drop a dark star on the foe. Two passives and three huge attacks.", eternal_constellation)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Void Fletcher icons (scripted pixel art, preview only)")

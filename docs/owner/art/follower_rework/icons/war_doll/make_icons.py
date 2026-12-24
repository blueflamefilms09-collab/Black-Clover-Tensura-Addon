"""War-Doll Seraph: four skill icons in her proposed new look (scripted pixel art, preview only). usage: python make_icons.py"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
GILT, CORE, NAVY, PORC, SILVER, SKIN = (250, 200, 84), (92, 196, 255), (48, 62, 146), (236, 240, 252), (196, 206, 232), (252, 226, 212)
SKY, SHADE = (54, 84, 190), (150, 160, 204)
HAIR = {"L": (238, 243, 255), "H": SILVER, "D": (128, 140, 184), "W": W, "S": SKIN, "s": (222, 178, 172), "g": GILT, "B": (34, 104, 224), "b": (130, 214, 255), "K": (52, 58, 104), "M": (196, 110, 116)}
MINI = ["..LLLHH..", ".LWWLHHH.", "LLWLHHHHD", "LLHLHHDHD", "LHSHSHSHD", "LHBSSSBHD", "LHBSSSBHD", "HHSSSSgHD", "HD.SSS.HD", "HD.....DD"]
FACE = ["....LLLLHHHH....", "..LLLWWLHHHHHH..", ".LLLWWLHHHHHHHD.", ".LLWWLLHHHHHHHD.", "LLLWLLHLHHHHHHHD", "LLLLLHHLHHHDHHHD", "LLHDLHHLHHDHHHHD", "LLHSDHSDHHSHDHHD", "LHSSSSSSSSSSSSHD", "LHSKKKSSSSKKKSHD", "LHSWBbSSSSWBbSHD", "LHSWBBSSSSWBBSHD", "LHsSSSSSSSSSSsHD", "LHDSSSSssSSSSDHD", "HHD.SSSMMSSS.DHD", "HHD..sSSSSs..DHD"]


def wing(s, x, y, a, spread, ln, side, n=3, wd=3):      # one mechanical wing: n flat feathers fanned from a gold joint; a = middle direction (0 = down, pi = up), side -1 left / +1 right
    p = Pen()
    for i in range(n):                                    # the last feather is the leading one: longest, with the gold bone
        u = i / (n - 1); q = a + spread * (u - .5); L = ln * (.7 + .3 * u); d = (sin(q) * side, cos(q)); m = (d[1], -d[0]); at = lambda v, w: (x + d[0] * v + m[0] * w, y + d[1] * v + m[1] * w); h = wd / 2
        p.poly([at(0, -h * .5), at(L * .55, -h), at(L * .9, -h * .8), at(L, 0), at(L * .86, h), at(L * .5, h), at(0, h * .5)], (W, SHADE)[i % 2]); p.poly([at(L * .15, 0), at(L * .9, 0), at(L * .86, h), at(L * .5, h)] if side > 0 else [at(L * .15, 0), at(L * .9, 0), at(L * .9, -h), at(L * .5, -h)], ((206, 214, 238), (116, 126, 178))[i % 2])
    p.line([(x, y), at(L * .62, 0)], GILT, 1.3); p.oval(x, y, 1.3, GILT); s.put(p)


def six(s, x, y, k, ln, flap=0, sides=(-1, 1)):           # six wings, k = 0 folded down behind her, 1 = wide open
    for a, m, f in ((.62, .8, .3), (1.5, .95, .6), (2.45, 1.08, 1)):
        for sd in sides: wing(s, x + sd * 1.4, y + (1.5 - a) * .8, .25 + (a - .25) * k + flap * f, .2 + .5 * k, ln * m * (.62 + .38 * k), sd)


def halberd(s, x, y, a, k=.82):                             # her seraph-wing halberd, held at (x, y), pointing along a
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, w=0: (x + (d[0] * v + n[0] * w) * k, y + (d[1] * v + n[1] * w) * k); p = Pen()
    p.limb([at(-6), at(8)], (214, 206, 214), 1.5); p.oval(*at(-6), 1.1, GILT)
    p.poly([at(6.6, -1), at(9, -4), at(13, -3.8), at(18.4, 0), at(12, 2.4), at(8, 1.2)], PORC); p.poly([at(8, 0), at(18.4, 0), at(12, 2.4), at(8, 1.2)], (122, 162, 226)); p.poly([at(9.4, -3.4), at(12.8, -3.2), at(16, -.9), at(12, -1.4)], W)
    p.poly([at(6, -2.8), at(8.4, -1.2), at(8.4, 1.2), at(5.6, 3.6), at(7, .4)], GILT); p.oval(*at(7.4), 1.2, CORE); s.put(p)


def doll(s, x, y, arms=(-.5, .5), legs=(-.12, .12), hold=None, eyes=None, halo=True, t=0, tilt=0):     # small doll, feet at (x, y), 17 high, head 9 wide; arms: 0 = down, + = to the right
    hx = x + tilt; hand = lambda i: (x + tilt * .7 + (-2.4 if i == 0 else 2.6) + sin(arms[i]) * 4.2, y - 6.6 + cos(arms[i]) * 4.2)
    if halo:
        p = Pen(); cx, cy = hx, y - 13.6
        for i in range(7): q = tau * (i - 3) / 9; p.poly([(cx + sin(q - .22) * 5.6, cy - cos(q - .22) * 5.6), (cx + sin(q) * 8.6, cy - cos(q) * 8.6), (cx + sin(q + .22) * 5.6, cy - cos(q + .22) * 5.6)], PORC)
        p.oval(cx, cy, 6.4, GILT); p.cut(cx, cy, 5.1); s.put(p)
    p = Pen()
    for i in (1, 0): X = x - 1.2 + 2.6 * i; e = (X + sin(legs[i]) * 3, y - 3 + cos(legs[i]) * 2.6); p.line([(X, y - 3.2), e], (PORC, SHADE)[i], 2.2); p.rect(e[0] - 1.2, e[1] - .4, e[0] + 1.2, e[1] + .9, (GILT, dim(GILT, .3))[i])
    p.poly([(x - 2.2 + tilt * .7, y - 8), (x + 2.6 + tilt * .7, y - 8), (x + 2.4, y - 5), (x - 2.2, y - 5)], PORC); p.poly([(x - 2.4, y - 4.8), (x + 2.6, y - 4.8), (x + 3.6, y - 2.2), (x - 3.4, y - 2.2)], NAVY); p.rect(x - 2.4, y - 5.2, x + 2.6, y - 4.2, GILT); s.put(p)
    def arm(i): p = Pen(); a = (x + tilt * .7 + (-2.4 if i == 0 else 2.6), y - 6.8); h = hand(i); p.limb([a, h], (PORC, SHADE)[i], 2); p.oval(a[0], a[1] - .1, 1.4, GILT); p.oval(*h, 1.1, SKIN); s.put(p)
    if hold is None: arm(1)
    c = dict(HAIR); c.update({"B": eyes} if eyes else {}); px(s.im, MINI, hx - 4, y - 17.4, c)
    X, Y = round(x + tilt * .7), round(y - 6.6); s.im.putpixel((X, Y), CORE + (255,)); s.im.putpixel((X, Y - 1), (190, 236, 255, 255)); arm(0)
    if hold is not None: halberd(s, *hand(1), hold); arm(1)


def blade(p, x, y, a, ln, w, dark=0):                     # one blade of the halo: gold foot, white edge, blue back
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, q: (x + d[0] * v + n[0] * q, y + d[1] * v + n[1] * q); c = lambda v: dim(v, dark)
    p.poly([at(0, -w), at(ln * .55, -w * .9), at(ln, 0), at(ln * .55, w * .9), at(0, w)], c(W)); p.poly([at(0, 0), at(ln, 0), at(ln * .55, w * .9), at(0, w)], c((136, 168, 226))); p.poly([at(-1, -w), at(ln * .22, -w * 1.1), at(ln * .22, w * 1.1), at(-1, w)], c(GILT))


def halo_blade_orbit(f):                                  # still: the great halo behind her has come loose; its blades lean into the spin and cut outward
    s = Scene("Extra", GILT, sky=SKY); cx, cy = 15.5, 15; p = Pen(); n = 8
    for i in range(n): q = tau * (i + .5) / n; slash(p, cx, cy, 12.6, q - .5, q + .12, 1.6, (120, 176, 240), False)
    s.im.alpha_composite(tint(shrink(p.im, False), (74, 110, 200), .6)); p = Pen(); p.oval(cx, cy, 8.6, dim(GILT, .3)); p.oval(cx - .2, cy - .3, 8.3, GILT); p.oval(cx - .5, cy - .7, 7.6, lit(GILT, .6)); p.cut(cx, cy, 6.9); s.put(p)
    for i in range(n): q = tau * (i + .5) / n; p = Pen(); blade(p, cx + sin(q) * 7.9, cy + cos(q) * 7.9, q + .5, 8.2, 1.75); s.put(p)
    doll(s, cx + .5, 26.8, arms=(-1.9, 1.9), halo=False); return s.done()


def wing_lattice(f):                                      # still: six wings catch the air, she hangs over the clouds
    s = Scene("Extra", GILT, sky=(70, 130, 220)); p = Pen(); [p.oval(x, y, r, c) for x, y, r, c in ((5, 29, 4, (78, 112, 190)), (12, 30.6, 3.6, (78, 112, 190)), (21, 30.6, 3.6, (78, 112, 190)), (28, 29, 4.4, (78, 112, 190)), (4, 31, 4, (140, 172, 226)), (27, 31.4, 4, (140, 172, 226)))]; s.put(p, False)
    six(s, 15.6, 16.6, 1, 14.5); doll(s, 15.6, 25, arms=(-1.1, 1.1), legs=(-.35, .05), halo=False)
    [s.e.line((x, y, x, y + 3), fill=(70, 110, 140)) for x, y in ((10, 23), (21, 22), (24, 25), (7, 24))]; return s.done()


def seraphic_arsenal(f):                                  # guard; the wings snap open and the halberd goes back; one wide sweep; the foe falls in two; she folds up again
    s = Scene("Unique", CORE, f, floor=(110, 126, 190), sky=SKY); X = 10.6
    k = ease(span(f, 1, 4)) if f < 10 else 1 - ease(span(f, 11, 15)); lift = 2.6 * ease(span(f, 2, 4)) * (1 - ease(span(f, 5, 7)))
    ang = 2.75 + 1.7 * ease(span(f, 1, 4)) if f <= 4 else (3.6, 2.4, 1.35, 1.05)[f - 5] if f < 9 else 1.05 + 1.7 * ease(span(f, 10, 15))
    fall = ease(span(f, 7, 11)); gone = 1 - span(f, 10, 13)
    six(s, X - .6, 18.4 - lift, .1 + .9 * k, 15, .12 * sin(tau * s.t * 2) * k)
    fx = 24.2 + 5 * (1 - ease(span(f, -2, 2)))
    if f < 7: s.paste(foe(fx, 27.4, hurt=.9 if f == 6 else 0))
    elif gone > 0: up, low = halves(foe(fx, 27.4), 14, 22); s.paste(low, 1.5 * fall, 0, gone); s.paste(up, 5 * fall, -3 * sin(pi * fall) + 5 * fall, gone)
    elif f == 15: s.paste(foe(fx + 3, 27.4), alpha=.6)
    if 5 <= f < 11:
        v = span(f, 7, 11); p = Pen(); slash(p, X + 1, 18, 14.6 + v, 3.7 - 1.6 * v, max(ang, .75) - .1, 6 * (1 - .85 * v) + .3, GILT); s.put(p)
        if f == 6: p = Pen(); burst(p, 22.5, 15, 6.6, CORE, a=.3); s.put(p); s.bake()
    arm = {5: 2.6, 6: 2, 7: 1.5, 8: 1.2, 9: 1.2, 10: 1.2}.get(f, 1.1 + 1.5 * k)
    doll(s, X + (1.4 if 5 <= f < 10 else 0), 27.2 - lift, arms=(-.4 - .9 * k, arm), legs=(-.12 - .5 * k, .12 + .5 * k), hold=ang, halo=False, tilt=1.2 if 5 <= f < 10 else -.8 * k if f < 5 else 0, eyes=CORE if 3 <= f < 11 else None)
    return s.done()


def seraph_protocol(f):                                   # the doll sleeps; the core lights, a crack of light opens, the eyes blaze; the halo blades fly in and lock; the wings open
    wake = ease(span(f, 2, 6)) * (1 - ease(span(f, 13, 16))); far = 1 - ease(span(f, 1, 7)) if f < 12 else ease(span(f, 12, 16)); lock_ = 7 <= f < 13
    s = Scene("Ultimate", CORE, f, "rays" if lock_ else "plain", sky=(84, 104, 200) if lock_ else SKY); x, y = 16, 7 + 3 * (1 - wake); cx, cy = 15.5, 14.5
    turn_ = tau / 8 * (f - 7) / 6 if lock_ else -.785 * far if f < 12 else .785 * (1 + far)
    if lock_: s.e.ellipse((cx - 11, cy - 11, cx + 11, cy + 11), outline=(110, 80, 24), width=3); s.bake()
    for i in range(8): q = tau * (i + .5) / 8 + turn_; r = 9.4 + 3 * far; p = Pen(); blade(p, cx + sin(q) * r, cy - cos(q) * r, pi - q, 7, 2, .5 * far); s.put(p)
    if lock_: p = Pen(); p.oval(cx, cy, 10.8, dim(GILT, .25)); p.oval(cx - .2, cy - .3, 10.5, GILT); p.oval(cx - .5, cy - .7, 9.8, lit(GILT, .65)); p.cut(cx, cy, 8.9); s.put(p)
    lay = Image.new("RGBA", (32, 32)); p = Pen(); Y = y + 15; p.poly([(9, Y + 1), (23, Y + 1), (27, Y + 5), (27, 32), (5, 32), (5, Y + 5)], PORC); p.poly([(17, Y + 1), (23, Y + 1), (27, Y + 5), (27, 32), (17, 32)], SILVER); p.line([(8, Y + 1.6), (16, Y + 4), (24, Y + 1.6)], GILT, 1.4); lay.alpha_composite(shrink(p.im))
    c = dict(HAIR); rows = list(FACE); lid = lambda r: r.replace("W", "S").replace("B", "S").replace("b", "S")
    if f < 4 or f == 15: rows[9] = rows[9].replace("K", "S"); rows[10] = lid(rows[10]); rows[11] = "LHSKKKSSSSKKKSHD"
    elif f == 4 or f == 14: rows[10] = "LHSKKKSSSSKKKSHD"; rows[9] = rows[9].replace("K", "S")
    if 5 <= f < 14: c.update({"W": W, "B": CORE, "b": W})
    px(lay, rows, x - 8, y, c)
    if wake < 1: lay = tint(lay, (40, 50, 120), .5 * (1 - wake))
    if f == 7: lay = tint(lay, W, .45)
    s.paste(lay); on = 2 <= f < 15
    Y = round(y + 17); d = ImageDraw.Draw(s.im); d.polygon([(15, Y - 2), (18, Y), (15, Y + 2), (12, Y)], fill=K); d.polygon([(15, Y - 1), (17, Y), (15, Y + 1), (13, Y)], fill=CORE if on else (44, 70, 130)); on and d.point((15, Y), fill=W)
    X, Y = x + 3, round(y) + 12                            # the crack in the porcelain under her left eye, it opens as she wakes
    for i, (a, b) in enumerate(((1, 0), (2, 1), (1, 2), (0, 2))):
        if 3 + i * .7 <= f < 15: d.point((X + a, Y + b), fill=(255, 176, 30) if i % 2 else (255, 214, 80))
    if 5 <= f < 14: s.e.rectangle((x - 5, y + 10, x - 3, y + 11), fill=(0, 40, 60)); s.e.rectangle((x + 2, y + 10, x + 4, y + 11), fill=(0, 40, 60))
    return s.done()


ICONS = [("halo_blade_orbit", "Halo Blade Orbit", "Extra", "Her gold halo breaks into blades that spin round her and fling back every foe close by.", halo_blade_orbit),
         ("wing_lattice", "Wing Lattice", "Extra", "Six mechanical wings unfold and catch the air: she glides down gently from any height.", wing_lattice),
         ("seraphic_arsenal", "Seraphic Arsenal", "Unique", "Wakes her war body (five passives, six attacks). Here: the wings snap open and one halberd sweep cuts the foe in two.", seraphic_arsenal),
         ("seraph_protocol", "Seraph Protocol", "Ultimate", "Her last order. The sleeping doll wakes, light leaks from the crack in her face, and the halo blades lock behind her.", seraph_protocol)]
if __name__ == "__main__":
    done = []
    for sid, name, kind, line, fn in ICONS: fr = save(HERE, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), "frames", f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(HERE, "sheet"), "War-Doll Seraph icons (scripted pixel art, preview only)")

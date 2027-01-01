"""War-Doll Seraph: four skill icons in her proposed new look (scripted pixel art, preview only). usage: python make_icons.py"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
GILT, CORE, NAVY, PORC, SILVER, SKIN = (250, 200, 84), (92, 196, 255), (48, 62, 146), (236, 240, 252), (196, 206, 232), (252, 226, 212)
SKY, SHADE = (54, 84, 190), (150, 160, 204)
HAIR = {"L": (238, 243, 255), "H": SILVER, "D": (128, 140, 184), "W": W, "S": SKIN, "s": (222, 178, 172), "g": GILT, "B": (34, 104, 224), "b": (130, 214, 255), "K": (52, 58, 104), "M": (196, 110, 116)}
MINI = ["..LLLHH..", ".LWWLHHH.", "LLWLHHHHD", "LLHLHHDHD", "LHSHSHSHD", "LHBSSSBHD", "LHBSSSBHD", "HHSSSSgHD", "HD.SSS.HD", "HD.....DD"]
FACE = ["....LLLLHHHH....", "..LLLWWLHHHHHH..", ".LLLWWLHHHHHHHD.", ".LLWWLLHHHHHHHD.", "LLLWLLHLHHHHHHHD", "LLLLLHHLHHHDHHHD", "LLHDLHHLHHDHHHHD", "LLHSDHSDHHSHDHHD", "LHSSSSSSSSSSSSHD", "LHSKKKSSSSKKKSHD", "LHSWBbSSSSWBbSHD", "LHSWBBSSSSWBBSHD", "LHsSSSSSSSSSSsHD", "LHDSSSSssSSSSDHD", "HHD.SSSMMSSS.DHD", "HHD..sSSSSs..DHD"]


def feather(p, x, y, a, ln, w, c=W, bone=False):          # one flat feather plate with a blunt tip; a = direction (0 = down, pi/2 = right, pi = up)
    d = (sin(a), cos(a)); m = (d[1], -d[0]); at = lambda v, h: (x + d[0] * v + m[0] * h, y + d[1] * v + m[1] * h); q = w / 2
    p.poly([at(0, -q * .5), at(ln * .5, -q), at(ln * .88, -q * .8), at(ln, 0), at(ln * .88, q * .8), at(ln * .5, q), at(0, q * .5)], c)
    if bone: p.line([(x, y), at(ln * .72, 0)], GILT, 1.5)


FEATHER = ((150, 166, 216), (206, 216, 244), W)


def six(s, x, y, k, ln, flap=0, sides=(-1, 1)):           # six wings (three a side, each three feathers), k = 0 folded down behind her, 1 = wide open
    for sd in sides:
        for a, m, f in ((.66, .78, .3), (1.5, .98, .6), (2.5, 1.04, 1)):
            p = Pen()
            for i in range(3): feather(p, x + sd * 1.6, y + (1.5 - a) * 1.2, sd * (.22 + (a - .22) * k + flap * f + (i - 1) * (.08 + .2 * k)), ln * m * (.62 + .38 * k) * (.74 + .13 * i), 3.4, FEATHER[i], bone=i == 2)
            s.put(p)


def gem(s, x, y): px(s.im, [".l.", "lWc", "ccd", ".d."], x - 1, y - 1, {"l": (190, 236, 255), "W": W, "c": CORE, "d": (40, 120, 210)})     # the blue core on her chest


HAL = .6                                                  # halberd scale: the whole blade stays inside the frame


def halberd(s, x, y, a, k=HAL):                             # her seraph-wing halberd, held at (x, y), pointing along a
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, w=0: (x + (d[0] * v + n[0] * w) * k, y + (d[1] * v + n[1] * w) * k); p = Pen()
    p.limb([at(-6), at(12)], (214, 206, 214), 1.5); p.oval(*at(-6), 1.1, GILT)
    p.poly([at(10.4, -1), at(11.6, -4.5), at(15, -4.3), at(20, 0), at(15, 3), at(11, 1.2)], PORC); p.poly([at(11, 0), at(20, 0), at(15, 3), at(11, 1.2)], (122, 162, 226)); p.poly([at(12.2, -3.9), at(15, -3.7), at(18, -.9), at(14, -1.4)], W)
    p.poly([at(9, -3), at(11.4, -1.2), at(11.4, 1.2), at(9, 3.4), at(10, .4)], GILT); p.oval(*at(10.4), 1.2, CORE); s.put(p)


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


def blade(p, x, y, a, ln, w):                             # one blade of the halo: small gold foot, one white half, one blue half
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, q: (x + d[0] * v + n[0] * q, y + d[1] * v + n[1] * q); m = ln * .42
    p.poly([at(0, -w * .5), at(m, -w), at(ln, 0), at(m, w), at(0, w * .5)], W); p.poly([at(0, 0), at(ln, 0), at(m, w), at(0, w * .5)], (124, 160, 228)); p.poly([at(-1, -w * .5), at(1.2, -w * .62), at(1.2, w * .62), at(-1, w * .5)], GILT)


def halo_blade_orbit(f):                                  # still: the halo has broken into four arcs; from every gap one long blade has come loose and leans into the spin
    s = Scene("Extra", GILT, sky=SKY); cx, cy = 15.5, 15.5; ring_at = lambda r, a: (cx + sin(a) * r, cy + cos(a) * r)
    for i in (1, 2, 3, 0):                                # an arc of the ring with its gold spike; the lowest one passes in front of her feet
        if not i: doll(s, cx, 24.9, arms=(-.3, .3), halo=False); gem(s, 15, 18)
        q = tau * i / 4; p = Pen(); o = 0 if i else 1.3; at = lambda r, a: (cx + sin(a) * r, cy + o + cos(a) * r); arc = lambda r0, r1, w, c: p.poly([at(r0, q - w + w * j / 8) for j in range(17)] + [at(r1, q + w - w * j / 8) for j in range(17)], c)
        p.poly([at(9, q - .27), at(13.6 - o, q + .1), at(9, q + .3)], GILT); p.poly([at(9, q - .27), at(13.6 - o, q + .1), at(9, q)], lit(GILT, .7)); arc(9, 10.4, .47, GILT); arc(8.1, 9.6, .47, W); s.put(p)
    for i in range(4):                                    # the blade; a thin blue trail hangs on its foot
        q = tau * (i + .5) / 4; p = Pen(); p.line([ring_at(10.4 + .3 * j, q - .09 * j) for j in range(5)], (92, 146, 226), 1); blade(p, *ring_at(9.6, q), q + .28, 8.4, 2.7); s.put(p)
    return s.done()


def wing_lattice(f):                                      # still: six wings catch the air, she hangs over the clouds
    s = Scene("Extra", GILT, sky=(70, 130, 220)); p = Pen(); [p.oval(x, y, r, c) for x, y, r, c in ((5, 29.6, 3.6, (78, 112, 190)), (12, 31, 3.4, (78, 112, 190)), (21, 31, 3.4, (78, 112, 190)), (28, 29.4, 4, (78, 112, 190)), (3.6, 31, 3.6, (150, 182, 232)), (27.6, 31.4, 3.8, (150, 182, 232)))]; s.put(p, False)
    six(s, 15.6, 16.4, 1, 15); doll(s, 15.6, 25.4, arms=(-1, 1), legs=(-.35, .05), halo=False)
    gem(s, 16, 18); return s.done()


IMP = ["b......b", "bbGGGGbb", "GKKGGKKg", "GYYGGYYg", "GYYGGYYg", "GKTKTKGg", "ggggggg."]


def imp(x, y):                                            # the foe: small enough to stand clear of her; feet at (x, y), 14 high, 8 wide
    c = (204, 84, 72); im = Image.new("RGBA", (32, 32)); p = Pen(); [p.rect(x + q - 1.1, y - 4, x + q + 1.1, y, dim(c, .45)) for q in (-1.7, 1.7)]; p.rect(x - 3, y - 8, x + 3, y - 3, dim(c, .2)); p.rect(x + 1, y - 8, x + 3, y - 3, dim(c, .4)); im.alpha_composite(shrink(p.im))
    px(im, IMP, x - 4, y - 14, {"G": c, "g": dim(c, .35), "K": (52, 16, 30), "Y": (255, 226, 96), "T": W, "b": BONE}); return im


def seraphic_arsenal(f):                                  # guard; her blue ring climbs the foe, tightens and marks its chest; the wings snap open, the halberd goes up; one gold sweep through the waist; the foe falls in two; she folds up again
    s = Scene("Unique", CORE, f, floor=(110, 126, 190), sky=SKY); X = 9.4
    k = ease(span(f, 1, 4)) if f < 11 else 1 - ease(span(f, 11, 15)); lift = ease(span(f, 2, 4)) * (1 - ease(span(f, 5, 7))); hit = f in (7, 8)
    ang, arm = {4: (3.1, 1.9), 5: (3.2, 2.3), 6: (2.8, 2.2), 7: (1.5, .65), 8: (1.3, .65)}.get(f, (pi, .95))
    six(s, X, 18.4 - lift, .1 + .9 * k, 14.5, (.3 + .08 * sin(tau * s.t * 2)) * k, (-1,))      # only the far side: the right stays free for the halberd and the foe
    fx, fy = 23 + 7 * (1 - ease(span(f, -2, 1))), 27; dx = X; tilt = .6 if hit else -.6 * k if f < 6 else 0; dy = 27.2 - lift
    hand = (dx + tilt * .7 + 2.6 + sin(arm) * 4.2, dy - 6.6 + cos(arm) * 4.2)
    if f in (6, 7, 8):                                    # the sweep: it passes over the foe and ends at the tip of the blade
        cx, cy = 14, 16.2; tx, ty = hand[0] + sin(ang) * 20 * HAL, hand[1] + cos(ang) * 20 * HAL; a0 = np.arctan2(tx - cx, ty - cy); p = Pen()
        slash(p, cx, cy, hypot(tx - cx, ty - cy) + .3, a0, {6: 3.45, 7: 3.6, 8: 2.9}[f], {6: 3.4, 7: 5.4, 8: 3}[f], GILT); s.put(p)
    hoop = {1: (6.2, 26), 2: (5.8, 24.2)}.get(f, (5, 22.4)) if 1 <= f <= 6 else None      # the ring from the old icon, seen flat: it climbs from the ground to the chest, never over the face
    if hoop: p = Pen(); ring(p, fx, hoop[1], hoop[0], 1.9, CORE, 1.2, "back"); s.put(p, False)
    if f < 9: s.paste(imp(fx, fy))
    elif f < 14:                                          # cut in two: a dark gap with one line of light, nothing in front
        up, low = halves(imp(fx, fy), 22, 22); g = {9: 6, 10: 8, 11: 6, 12: 4, 13: 2}[f]; al = {12: .6, 13: .3}.get(f, 1); s.paste(low, 0, 0, al); s.paste(up, 0, -g, al)
        if f < 12: ImageDraw.Draw(s.im).line((19, 21 - g // 2, 26, 21 - g // 2), fill={9: W, 10: lit(GILT, .6), 11: dim(GILT, .3)}[f] + (255,))
    elif f == 15: s.paste(imp(fx + 5, fy), alpha=.8)
    if hoop:
        p = Pen(); ring(p, fx, hoop[1], hoop[0], 1.9, (150, 224, 255), 1.2, "front"); s.put(p, False)
        if f >= 3: gem(s, fx, 23)                         # the core: the mark on its chest
    doll(s, dx, dy, arms=(-.4 - .7 * k, arm), legs=(-.12 - .4 * k, .12 + .4 * k), hold=ang, halo=False, tilt=tilt, eyes=CORE if 3 <= f < 11 else None)
    return s.done()


def seraph_protocol(f):                                   # her wings are shut in front of her like gates; five lamps count up; the gates swing open, the core blazes, the halo locks; then they shut again
    op = ease(span(f, 3, 7)) if f < 11 else 1 - ease(span(f, 11, 15)); lock_ = 6 <= f < 13; cx = 15.5
    s = Scene("Ultimate", CORE, f, "rays" if lock_ else "plain", sky=(84, 104, 200) if lock_ else SKY); y = 7 - (1 if 6 <= f < 13 else 0)
    if lock_:                                             # the halo: it drops in and locks
        up = 1 if f in (6, 12) else 0
        p = Pen(); p.oval(cx, 14.6 + up, 11.2, dim(GILT, .25)); p.oval(cx - .2, 14.3 + up, 10.9, GILT); p.oval(cx - .5, 13.9 + up, 10.2, lit(GILT, .65)); q = -200 + 44 * (f - 6); p.d.pieslice([v * Z for v in (cx - 11, 14.4 + up - 11, cx + 11, 14.4 + up + 11)], q, q + 46, fill=W + (255,)); p.cut(cx, 14.6 + up, 9.4); s.put(p)     # a glint runs along it
    if op > .55:                                          # open: the wings stand up behind her shoulders, gold above, white below
        u = (op - .55) / .45; beat = .13 * sin(tau * (f - 7) / 5) if lock_ else 0
        for sd in (-1, 1):
            p = Pen(); [feather(p, cx + sd * 4.6, 26, sd * (a + beat), ln * (.6 + .4 * u), 3.4, c) for a, ln, c in ((2.42, 14.5, GILT), (2.08, 11.6, W), (1.72, 9, FEATHER[1]))]; s.put(p)
    lay = Image.new("RGBA", (32, 32)); p = Pen(); Y = y + 15; p.poly([(10, Y + 1), (22, Y + 1), (25, Y + 5), (25, 32), (7, 32), (7, Y + 5)], PORC); p.poly([(17, Y + 1), (22, Y + 1), (25, Y + 5), (25, 32), (17, 32)], SILVER); p.line([(9, Y + 1.6), (16, Y + 4), (23, Y + 1.6)], GILT, 1.4); lay.alpha_composite(shrink(p.im))
    c = dict(HAIR); rows = list(FACE); lid = lambda r: r.replace("W", "S").replace("B", "S").replace("b", "S")
    if f < 5 or f >= 14: rows[9] = rows[9].replace("K", "S"); rows[10] = lid(rows[10]); rows[11] = "LHSKKKSSSSKKKSHD"
    elif f == 5 or f == 13: rows[10] = "LHSKKKSSSSKKKSHD"; rows[9] = rows[9].replace("K", "S")
    if f in (5, 13): c.update({"L": W, "H": (222, 230, 252), "S": (255, 236, 226)})
    if 6 <= f < 13: c.update({"W": W, "B": CORE, "b": W})
    px(lay, rows, 8, y, c)
    if op < 1: lay = tint(lay, (64, 104, 224), .4 * (1 - op))      # clean blue shadow, the hair keeps a lit rim
    if f == 6: lay = tint(lay, W, .4)
    s.paste(lay, alpha=min(1, op * 9)); d = ImageDraw.Draw(s.im)
    for i, (a, b) in enumerate(((1, 0), (2, 1), (1, 2), (0, 2))):       # the crack in the porcelain under her left eye
        if 4 <= f < 14: d.point((19 + a, y + 12 + b), fill=(255, 176, 30) if i % 2 else (255, 214, 80))
    if 6 <= f < 13:
        for x in (11, 18): s.e.rectangle((x, y + 10, x + 2, y + 11), fill=(0, 40, 60))
    if op < .8:                                           # the gates: gold wing arms on top, white feathers hanging; they turn on their outer edge
        w = 1 - op
        for sd in (-1, 1):
            X = lambda v: cx + sd * (12.4 - (12.4 - v) * w)                 # v = 0 at the middle, 12.4 at the hinge
            for fan in (((.12, 9.6, FEATHER[0]), (.5, 11, FEATHER[1]), (.9, 14, W), (1.3, 13, FEATHER[1])), ((1.8, 13, dim(GILT, .28)), (2.2, 15, GILT), (2.62, 13.5, lit(GILT, .5)), (3.02, 12, GILT))):
                p = Pen()
                for a, ln, c in fan: at = lambda v, h: (X(max(0, sin(a) * v + cos(a) * h)), 14.6 + cos(a) * v - sin(a) * h); p.poly([at(0, -.8), at(ln * .5, -2.4), at(ln * .86, -2), at(ln, 0), at(ln * .86, 2), at(ln * .5, 2.4), at(0, .8)], c)
                s.put(p)
    beat = op > .1 or f in (1, 3); Y = 15 if op < .1 else 15 + 8.6 * min(1, op * 2.2)       # the core: it holds the gates shut, then sits on her chest
    big = 4.6 if f in (3, 4) else 3.6 if op < .1 else 1.9 + .5 * (f in (8, 10)); p = Pen(); p.oval(cx + .5, Y + .5, big, (28, 104, 196)); p.oval(cx + .3, Y + .2, big - .7, CORE); p.oval(cx, Y - .2, big * .45, W); s.put(p)
    if beat and f not in (5, 13): s.e.ellipse((cx - big - 1, Y - big - 1, cx + big + 1, Y + big + 1), fill=(10, 40, 60)); s.bake(); d = ImageDraw.Draw(s.im)
    n = min(5, f + 1) if f < 13 else 5 - 2 * (f - 12)      # five lamps count up, then go out
    d = ImageDraw.Draw(s.im); d.rectangle((8, 25, 23, 27), fill=K)
    for i in range(5): d.line((9 + 3 * i, 26, 10 + 3 * i, 26), fill=(W if op < 1 else (190, 236, 255)) if i < n else (70, 82, 130))
    return s.done()


ICONS = [("halo_blade_orbit", "Halo Blade Orbit", "Extra", "Her gold halo breaks into blades that spin round her and fling back every foe close by.", halo_blade_orbit),
         ("wing_lattice", "Wing Lattice", "Extra", "Six mechanical wings unfold and catch the air: she glides down gently from any height.", wing_lattice),
         ("seraphic_arsenal", "Seraphic Arsenal", "Unique", "Wakes her war body (five passives, six attacks). Here: her blue ring marks the foe, the wings snap open and one halberd sweep cuts it in two.", seraphic_arsenal),
         ("seraph_protocol", "Seraph Protocol", "Ultimate", "Her last order. Five lamps count up, her shut wings swing open like gates, the core blazes and the halo locks behind her.", seraph_protocol)]
if __name__ == "__main__":
    done = []
    for sid, name, kind, line, fn in ICONS: fr = save(HERE, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), "frames", f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(HERE, "sheet"), "War-Doll Seraph icons (scripted pixel art, preview only)", steps=(2, 5, 7, 10))

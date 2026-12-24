"""Aurora Maid skill icons, preview only, scripted pixel art. usage: python make_icons.py  (writes next to itself)"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
AQUA, PINK, VIO, TEAL, NIGHT, CREAM = (84, 232, 208), (255, 142, 214), (164, 124, 255), (28, 138, 126), (92, 74, 190), (246, 240, 250)
MAID = Look(skin=(250, 214, 188), hair=(134, 164, 246), eye=(122, 50, 170), top=TEAL, leg=(28, 59, 70), trim=GOLD, boot=(28, 59, 70), front="fringe", worn=("robe",))


def maid(x, y, t=0, lean=0, wind=0, **k):
    """The follower in her proposed look: hair running from blue to pink, white frilled headband, lily, apron. Returns (layer, hands)."""
    im = Image.new("RGBA", (32, 32)); p = Pen(); hx, hy = x + lean, y - 14
    for dy, ln, b, c, i in ((1, 8.4, 3.2, dim(PINK, .3), 0), (0, 8, 2.4, PINK, 1), (-1, 5.4, 3.6, MAID.hair, 1), (-3, 5.4, 1.4, lit(MAID.hair, .35), 2)):    # long hair, tips pink
        lock(p, hx - 1.6, hy + dy, ln - wind * .5, 0, b, c, t, i, 9 - dy - wind * 2)
    im.alpha_composite(shrink(p.im)); fig, hands = figure(MAID, x, y, t, lean=lean, **k)
    q = fig.load(); dress = {TEAL, lit(TEAL, .3)}; dark = dim(TEAL)
    for v in range(int(y - 9), min(32, int(y + 1))):      # apron: only over dress pixels, so hands and outline stay
        for u in range(round(x) - 2 - (v > y - 4), round(x) + 3 + (v > y - 4)):
            c = q[u, v][:3] if 0 <= u < 32 else None
            if c in dress: q[u, v] = CREAM + (255,)
            elif c == dark: q[u, v] = (190, 184, 214, 255)
    if y < 30: v = int(y - 2); q[round(x), v] = GOLD + (255,)
    im.alpha_composite(fig); a = round(hx - 6); b = round(y - 9 - 11)
    px(im, ["..KKKKKKKK..", ".K........K."], a, b - 2, {"K": K}, False); px(im, ["..WwWWwWWw..", ".WGWWGWWGWw."], a, b - 1, {"W": W, "w": (196, 192, 226), "G": GOLD}, False)
    H, D, c1, c2 = MAID.hair, dim(MAID.hair, .38), lit(PINK, .1), dim(PINK, .3)
    px(im, ["HD", "HD", "PD", "Pp", "Pp", "p."], a, b + 10, {"H": H, "D": D, "P": c1, "p": c2}); px(im, ["DH", "DH", "pP", ".P"], a + 10, b + 10, {"H": D, "D": D, "P": c1, "p": c2})      # side locks
    px(im, ["W.W", ".G.", "W.W"], a, b + 2, {"W": W, "G": GOLD}, False); return im, hands


def ribbon(p, pts, w, c, edge=VIO):                       # silk band along points: dark edge, colour, one lit thread
    n = len(pts); nrm = []
    for i in range(n): a, b = pts[max(0, i - 1)], pts[min(n - 1, i + 1)]; L = hypot(b[0] - a[0], b[1] - a[1]) or 1; nrm.append((-(b[1] - a[1]) / L, (b[0] - a[0]) / L))
    side = lambda k: [(x + u * k, y + v * k) for (x, y), (u, v) in zip(pts, nrm)]
    for col, a, b in ((edge, -w / 2, w / 2), (c, -w / 2, w * .2), (lit(c, .75), -w * .3, -w * .02)): p.poly(side(a) + side(b)[::-1], col)
def flask(p, x, y, r):                                    # round bottle: aqua glass over a pink draught
    p.rect(x - r * .36, y - r * 1.75, x + r * .36, y - r * .6, AQUA); p.rect(x + r * .1, y - r * 1.75, x + r * .36, y - r * .6, dim(AQUA, .3)); p.rect(x - r * .56, y - r * 1.75, x + r * .56, y - r * 1.42, GOLD); p.rect(x - r * .34, y - r * 2.15, x + r * .34, y - r * 1.75, (214, 150, 96))
    p.oval(x, y, r, dim(AQUA, .35)); p.oval(x - r * .08, y - r * .08, r * .88, AQUA)
    q = [(x + sin(a) * r * .84, y + cos(a) * r * .84) for a in [-1.62 + 3.24 * i / 20 for i in range(21)]]; p.poly(q, PINK); p.poly([(u, v) for u, v in q if u > x + r * .2] + [(x + r * .25, y)], dim(PINK, .25)); p.rect(x - r * .84, y - r * .06, x + r * .8, y + r * .14, lit(PINK, .65))
    p.oval(x - r * .4, y - r * .42, r * .2, W); p.oval(x - r * .42, y + r * .42, r * .13, lit(PINK, .8))
HEART = [".PP.PP.", "PWPPPPd", "PWPPPPd", ".PPPPd.", "..PPd..", "...d..."]
def heart(im, x, y): px(im, HEART, x, y, {"P": (255, 104, 168), "W": W, "d": (186, 48, 128)})


def draught(f):                                           # still: she holds the big silver tray up, the draught glows on it
    s = Scene("Extra", AQUA, 5, "stars", sky=NIGHT); x, y = 20.4, 13.6
    for r, c in ((9.6, (10, 34, 40)), (7.6, (22, 60, 64))): s.e.ellipse((x - r, y - r - 1, x + r, y + r - 1), fill=c)
    s.bake(); p = Pen(); p.oval(x, 22.4, 8.6, dim(STEEL, .45), 2.5); p.oval(x, 21.6, 8.6, GOLD, 2.3); p.oval(x, 21.4, 7.6, STEEL, 1.7); p.oval(x + 1.6, 21.1, 5, W, .8); s.put(p)
    p = Pen(); flask(p, x + .6, y + 2, 5.3); s.put(p); lay, h = maid(9.4, 33, .1, arms=(-.35, (1.2, 1.9)), front=(0,)); s.paste(lay)
    p = Pen(); p.oval(19.5, 24.6, 1.9, MAID.skin); p.rect(17, 25.6, 21.8, 27.4, CREAM); p.poly([(17.4, 27.4), (21.4, 27.4), (20.4, 32), (16, 32)], TEAL); s.put(p); heart(s.im, 5, 5); return s.done()


def lantern(f):                                           # still: she holds the lantern out; the foe lurking behind the wall lights up
    s = Scene("Extra", GOLD, 0, sky=(70, 62, 140)); d = ImageDraw.Draw(s.im)
    for j in range(6):                                    # manor wall
        for i in range(-1, 4): X, Y = 4 + i * 8 + (j % 2) * 4, 4 + j * 4; d.rectangle((X, Y, X + 6, Y + 2), fill=(44, 40, 82)); d.line((X, Y, X + 6, Y), fill=(62, 56, 110))
    x, y = 12, 18.6
    for r, c in ((14, (12, 26, 22)), (10.5, (20, 48, 42)), (7.6, (40, 66, 54))): s.e.ellipse((x - r, y - r, x + r, y + r), fill=c)
    s.bake(); z = tint(foe(22.6, 27.4), (26, 82, 132), .74); a = np.asarray(z)[..., 3] > 0; g = np.pad(a, 1); rim = (g[:-2, 1:-1] | g[2:, 1:-1] | g[1:-1, :-2] | g[1:-1, 2:] | g[:-2, 2:] | g[:-2, :-2]) & ~a       # the glowing outline, as the skill shows it in the game
    q = z.load()
    for (r, c) in np.argwhere(np.abs(np.asarray(foe(22.6, 27.4)).astype(int)[..., :3] - (255, 214, 90)).sum(-1) < 6): q[int(c), int(r)] = (255, 240, 150, 255)
    [q.__setitem__((int(c), int(r)), (190, 255, 240, 255)) for r, c in np.argwhere(rim)]; s.paste(z)
    p = Pen(); p.limb([(2, 1.5), (8.4, 6.2)], TEAL, 5.4); p.line([(6.6, 7.8), (9.6, 4)], GOLD, 1.3); p.line([(7.6, 8.8), (10.8, 4.8)], W, 1.7); s.put(p); p = Pen(); p.oval(x - .6, 7.8, 2.2, MAID.skin); p.oval(x - .2, 8.6, 1.4, dim(MAID.skin, .22)); s.put(p)
    p = Pen(); p.line([(x - 2.4, 13), (x - 2, 10), (x + 2, 10), (x + 2.4, 13)], GOLD, 1.1); p.poly([(x - 5.8, 15.6), (x - 2.6, 12), (x + 2.6, 12), (x + 5.8, 15.6)], GOLD); p.poly([(x + .8, 12), (x + 2.6, 12), (x + 5.8, 15.6), (x + 1.8, 15.6)], dim(GOLD)); p.poly([(x - 5.8, 15.6), (x - 2.6, 12), (x - 1.4, 12), (x - 3.8, 15.6)], lit(GOLD, .6))
    p.rect(x - 4.8, 15.6, x + 4.8, 24, (22, 92, 108)); p.oval(x, 20.4, 3.9, AQUA); tongue(p, x, 24, 8.4, 6.6, .1, ((236, 84, 176), (255, 170, 222), W))
    p.rect(x - 5, 15.6, x - 3.9, 24, lit(GOLD, .4)); p.rect(x + 3.9, 15.6, x + 5, 24, dim(GOLD, .3)); p.rect(x - 6, 24, x + 6, 26.6, GOLD); p.rect(x - 6, 24, x + 6, 24.9, lit(GOLD, .6)); p.rect(x + 2, 25, x + 6, 26.6, dim(GOLD)); s.put(p); return s.done()


IMP = ["K......K", "RK....KR", "RRRRRRRr", "RYKRYKRr", "RYKRYKRr", "RRRRRRrr", "RWKWKRrr", ".RRRRrr.", ".RRRRrr."]
LEGS = (["R...rr..", "K....K.."], [".RR..r..", "..K.K..."], [".R..r...", "........"])
def imp(im, x, y, step, shut=False):                      # small horned raider, middle x, feet y, looks left
    rows = [v.replace("Y", "R").replace("K", "R") if i == 3 and shut else v.replace("Y", "K") if i == 4 and shut else v.replace("W", "R").replace("K", "r") if i == 6 and shut else v for i, v in enumerate(IMP)] + LEGS[step]
    px(im, rows, x - 4, y - 11, {"R": (232, 92, 74), "r": (156, 44, 70), "K": (64, 20, 44), "Y": (255, 224, 96), "W": W})
def aurora(im, t, k):                                     # curtains of light: bright aqua hem, fading up through violet to pink
    q = im.load()
    for x in range(4, 28):
        for i, (base, amp) in enumerate(((11, 2.2), (17, 2.6))):
            hem = base + amp * sin(x * .42 + i * 2.4 + tau * t) + 1.2 * sin(x * .9 - tau * t + i); ray = .72 + .28 * sin(x * 1.9 + i + tau * t * 2)
            for y in range(4, 28):
                u = (hem - y) / 9
                if 0 <= u < 1: c = mix(AQUA, VIO, u * 2) if u < .5 else mix(VIO, PINK, u * 2 - 1); q[x, y] = mix(q[x, y][:3], c, k * ray * (1 - u * u) * (.5 if i else .95)) + (255,)
def coil(x, y, front, k):                                 # two turns of ribbon round the imp
    p = Pen()
    for i, (dy, c) in enumerate(((1.7, PINK), (-1.7, AQUA))[:k]):
        a0 = 0 if front else pi; q = [(x + 6.4 * cos(a), y + dy + 2 * sin(a) - .8 * cos(a)) for a in [a0 + pi * j / 16 for j in range(17)]]; ribbon(p, q, 2.9 if front else 2, c if front else dim(c, .5), VIO if front else dim(VIO, .5))
    return p
def bez(a, b, c, d, u0=0, u1=1): return [tuple((1 - u) ** 3 * a[i] + 3 * u * (1 - u) ** 2 * b[i] + 3 * u * u * (1 - u) * c[i] + u ** 3 * d[i] for i in (0, 1)) for u in [u0 + (u1 - u0) * j / 20 for j in range(21)]]
def hospitality(f):                                       # a raider storms in; her two ribbons lash out, catch it, lift it and rock it to sleep; she curtsies under the aurora
    s = Scene("Unique", AQUA, f, "stars", floor=(76, 84, 150), sky=NIGHT); aurora(s.im, s.t, ease(span(f, 3, 7)) * (1 - ease(span(f, 13, 16))))
    X = (28, 26, 24, 23.4, 24, 22.6, 22.6, 22, 21.4, 22, 22.6, 22.6, 22.6, 22.6, 22.6, 22.6)[f]; Y = (28, 27, 28, 27, 28, 25, 21, 19, 18, 18, 19, 22, 28, 28, 28, 28)[f]; held = 5 <= f <= 11
    dip = f in (12, 13, 14)
    k = dict(arms=((-.5, .3), (.6, 1.4))) if f < 3 else dict(arms=(-.9, (2.2, 2.9)), lean=-1, legs=(-.4, .3)) if f == 3 else dict(arms=(-1.1, (1.6, 1.7 if f < 6 else 2.5)), lean=1 if f < 7 else 0, legs=(-.5, .5), talk=f in (4, 5)) if f < 12 else dict(arms=(-1.1, 1.1), shut=dip)
    lay, h = maid(9.8, 27.8 + dip, s.t, front=(0, 1), **k); hx, hy = h[1]
    if held: s.put(coil(X, Y - 1.4, False, 2 if f > 5 else 1))
    v = Image.new("RGBA", (32, 32)); imp(v, X, Y, 2 if held else f % 2 if f < 5 else 2, f >= 8); f == 5 and (v := tint(v, W, .75)); s.paste(v, alpha=(.7, .25)[f - 14] if f > 13 else 1)
    if held: s.put(coil(X, Y - 1.4, True, 2 if f > 5 else 1))
    s.paste(lay); p, q = Pen(), Pen()
    if f < 3: w = 1.2 * sin(tau * f / 4); ribbon(p, bez((hx, hy), (17, 27), (19, 20 + w), (18.4, 14 + w)), 2.8, AQUA)                       # one ribbon floats at her hand
    elif f == 3: ribbon(q, bez((hx, hy), (14, 6), (20, 3), (25, 7)), 2.8, PINK); ribbon(p, bez((hx, hy), (12, 12), (20, 6), (24, 13)), 3, AQUA)
    elif f == 4: ribbon(q, bez((hx, hy), (13, 5), (24, 3), (26, 15)), 2.8, PINK); ribbon(p, bez((hx, hy), (16, 11), (19, 15), (22, 18)), 3, AQUA)
    elif held: ribbon(p, bez((hx, hy), (15, hy + 4), (15, Y + 4), (X - 5.6, Y + 1)), 2.8, AQUA)
    elif f == 12: ribbon(p, bez((hx, hy), (18, 26), (20, 16), (26, 14)), 2.8, AQUA)
    f in (3, 4) and s.put(q); f < 13 and s.put(p)
    if f < 13: p = Pen(); p.oval(hx, hy, 1.35, MAID.skin); s.put(p)
    if f == 5: p = Pen(); burst(p, X - 1, Y - 8, 6, AQUA, a=.3); s.put(p)
    if f in (9, 10, 11): px(s.im, ["ZZZ", ".Z.", "ZZZ"], (23, 24, 24)[f - 9], (6, 5, 5)[f - 9], {"Z": W})
    if 12 <= f <= 14: heart(s.im, 18, (11, 8, 6)[f - 12])
    return s.done()


ICONS = [("silver_tray_draught", "Silver Tray Draught", "Extra", "She offers the draught on her silver tray: a big heal for her and nearby allies, then Regeneration.", draught),
         ("lanterns_glow", "Lantern's Glow", "Extra", "Her lantern shows what hides: foes within twelve blocks glow, even through walls.", lantern),
         ("aurora_hospitality", "Aurora Hospitality", "Unique", "Wakes five passives and six actives. Her aurora ribbons catch a raider and rock it to sleep; she curtsies.", hospitality)]
if __name__ == "__main__":
    done = []
    for sid, name, kind, line, fn in ICONS: fr = save(HERE, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(HERE, "sheet"), "Aurora Maid icons (scripted pixel art, preview only)", steps=(2, 4, 8, 13))
    if len(sys.argv) > 1:                                 # big check picture: every frame
        o = Image.new("RGB", (4 * 260, 5 * 260 + 40), (120, 120, 130)); q = [d[4][0] for d in done[:2]] + done[2][4]
        [o.paste(v.resize((256, 256), 0), (i % 4 * 260, i // 4 * 260)) for i, v in enumerate(q)]; [o.paste(v, (2 * 260 + i * 0 + 10 + i * 36, 4 * 260 + 8)) for i, v in enumerate(q[:8])]; [o.paste(v.resize((16, 16), Image.BOX), (2 * 260 + 10 + i * 36, 4 * 260 + 60)) for i, v in enumerate(q[:8])]; o.save(sys.argv[1])

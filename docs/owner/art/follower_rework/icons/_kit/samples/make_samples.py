"""Three finished samples made with the shared kit. usage: python make_samples.py [out dir]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.dirname(HERE))
from icon_kit import *
VIOLET, SILVER, PALE, SUN = (150, 104, 255), (222, 224, 246), (196, 178, 255), (255, 214, 104)
SOVEREIGN = Look(skin=(244, 214, 200), hair=(168, 142, 236), eye=(96, 50, 214), top=(62, 48, 136), leg=(40, 32, 88), trim=(255, 224, 130), front="parted", back="long", emblem=(255, 255, 255), worn=("robe", "circlet"))
DANCER = Look(skin=(222, 168, 126), hair=(136, 102, 184), eye=(140, 90, 230), top=(66, 66, 172), leg=(70, 60, 140), trim=(222, 52, 62), boot=(214, 164, 74), front="fringe", back="ponytail", emblem=(236, 232, 255), weapon=("curved", SUN, GOLD), off=("curved", (150, 104, 255), SILVER), worn=("band",))


def dead_star(p, x, y, r, a=0):                           # the family's star: grey facets, violet cracks, a hollow heart
    p.star(x, y, r, (188, 190, 222), a, inner=.5)
    if r > 5:
        for i, k in ((0, .7), (2, .62), (4, .56)): q = a + i * tau / 5 + .1; p.line([(x + sin(q) * r * .3, y - cos(q) * r * .3), (x + sin(q + .16) * r * .5, y - cos(q + .16) * r * .5), (x + sin(q) * r * k, y - cos(q) * r * k)], (92, 58, 190), .9)
        p.oval(x, y, r * .34, VIOLET); p.oval(x, y, r * .22, (14, 6, 34))


def dead_star_bolt(f):                                    # still: she hurls a cracked dead star with a hollow, burning core
    s = Scene("Extra", VIOLET, 5, "stars"); cx, cy = 19, 13; p = Pen()
    q = lambda a, r: (8 + sin(a) * r, 19 + cos(a) * r); u = [i / 14 for i in range(15)]                     # comet tail as light, swung round her
    for c, w in (((34, 20, 74), 1), ((58, 36, 116), .55)): s.e.polygon([q(.1 + 1.8 * v, 15 + 5.4 * w * v) for v in u] + [q(.1 + 1.8 * v, 15 - 5.4 * w * v) for v in u[::-1]], fill=c)
    s.bake()
    s.put(p); p = Pen(); dead_star(p, cx, cy, 11, .06); s.put(p)
    lay, h = figure(SOVEREIGN, 8.6, 35, .1, arms=(-.9, (1.9, 2.4)), legs=(.1, .4), talk=True); s.paste(lay); return s.done()


def phase_dancer(f):                                      # stance; he turns to moonlight and runs through the foe; two crossed cuts; it falls apart behind his back
    s = Scene("Unique", PALE, f, floor=(84, 100, 160), sky=(60, 100, 220)); after = f >= 7; fx = 11 if after else 21.6; fall = ease(span(f, 7, 12)); gone = 1 - span(f, 11, 14)
    p = Pen(); moon(p, 11 if not after else 20, 12, 8, (196, 192, 232), 0); s.im.alpha_composite(tint(shrink(p.im, False), (150, 160, 214), .5))
    run = lambda x, **k: figure(DANCER, x, 27.8, s.t, **k)[0]; dash = dict(arms=(1.0, 1.7), legs=(-.9, .9), lean=2, hold=(1.0, 1.8), front=(0, 1))
    if f < 9: s.paste(foe(fx, 27.6, hurt=.85 if f == 7 else 0), alpha=.55 if f == 0 else 1)
    elif gone > 0: up, low = halves(foe(fx, 27.6), 23, 9); s.paste(low, -fall, 0, gone); s.paste(up, -4 * fall, 5 * fall, gone)
    if f < 4: u = ease(f / 3); s.paste(run(9.6 - .8 * u, arms=(.5 + .4 * u, 1.9 - .3 * u), legs=(-.3 - .3 * u, .3 + .4 * u), lean=.8 * u, hold=(1.0 + .4 * u, 2.7 - .5 * u), front=(0, 1)))
    elif f < 7:
        x = (11.5, 17, 24)[f - 4]
        for i, back in enumerate((10, 5)): s.paste(tint(run(x - back, **dash), ((84, 60, 190), VIOLET)[i], .85), alpha=(.75, 1)[i])
        s.paste(run(x, **dash))
    if after:
        k = span(f, 12, 15); lay = run(21.4 + .8 * (1 - span(f, 7, 9)), arms=(-.5 + .3 * k, 1.5), legs=(-.6 + .3 * k, .6 - .3 * k), lean=.8 * (1 - k), hold=(-.8, 2.5), front=(0, 1), shut=8 <= f < 12); s.paste(tint(lay, VIOLET, .8) if f == 15 else tint(lay, PALE, .6) if f == 7 else lay, alpha=.8 if f == 15 else 1)
    if 7 <= f < 11:
        v = span(f, 8, 11)
        for q, (a, col) in enumerate(((2.3, SUN), (.84, VIOLET))):
            if f >= 7 + q: p = Pen(); cut(p, 12, 16.5, a, 27 * (1 - .2 * v), 4.4 * (1 - .75 * v) + .4, col, 4 if q else -3); s.put(p)
        if f == 8: p = Pen(); burst(p, 12, 16.5, 7, PALE, a=.4); s.put(p); s.e.ellipse((5, 9, 19, 23), fill=(50, 44, 70))
    return s.done()


def hollow_sun(f):                                        # she raises a black sun, it drinks the dead stars, shrinks to a point and bursts
    s = Scene("Ultimate", VIOLET, f, "stars"); cx, cy = 18.6, 12.4; grow = ease(span(f, -1, 6)); fold = ease(span(f, 7, 10)); boom = span(f, 10, 15.5); R = (4.6 + 1.8 * grow) * (1 - .8 * fold); a = tau * f / F / 2; n = 12
    if f < 10:
        p = Pen(); spike = lambda i: (4.6 if i % 4 == 0 else 2.6) * (.45 + .6 * grow) * (1 - fold)
        for col, k in ((dim(VIOLET, .3), 1), (VIOLET, .7), (lit(VIOLET, .45), .3)): p.poly([(cx + sin(a + i * pi / n) * (R + .7 + (spike(i) if i % 2 == 0 else 0) * k), cy - cos(a + i * pi / n) * (R + .7 + (spike(i) if i % 2 == 0 else 0) * k)) for i in range(2 * n)], col)
        p.oval(cx, cy, R + .2, lit(VIOLET, .85)); p.oval(cx, cy, R - .9, (8, 4, 20)); p.oval(cx - R * .34, cy - R * .38, R * .2, (74, 48, 140)); s.put(p)
        for i in range(4):                                # dead stars spiral in
            u = f / 8 + i * .2 - .25; q = tau * (i / 4 + .45 * u) + .9; r = 15 * min(1, 1 - u) ** .7 if u < 1 else 0
            if r > R * .7: small_star(s.im, cx + r * sin(q), cy - r * .85 * cos(q), (255, 214, 110), 9 if u < .3 else 7 if u < .6 else 5)
        s.e.ellipse((cx - R - 2, cy - R - 2, cx + R + 2, cy + R + 2), outline=(44, 26, 90), width=2)
    elif f == 10: p = Pen(); burst(p, cx, cy, 11.6, PALE, 8, .2); s.put(p); s.e.rectangle((4, 4, 27, 27), fill=(70, 50, 120))
    else:
        for k, col, w in ((1, VIOLET, 5), (.93, SUN, 2.6)) if f < 14 else (): p = Pen(); r = (5 + 15 * pop(boom)) * k; q = w * (1.15 - boom); p.oval(cx, cy, r, lit(col, .6)); p.oval(cx, cy, r - q * .35, col); p.cut(cx, cy, r - q); s.put(p)
        for i in range(6): q = tau * i / 6 + .3; r = 3 + 9 * pop(boom); 11 < f < 14 and small_star(s.im, cx + r * sin(q), cy - r * cos(q), (255, 214, 110), 7 if f < 13 else 5)
        if f > 12: p = Pen(); v = (1.4, 2.4, 3.6)[f - 13]; p.oval(cx, cy, v + 1.6, VIOLET); p.oval(cx, cy, v + .9, lit(VIOLET, .85)); p.oval(cx, cy, v, (8, 4, 20)); s.put(p)     # the next sun is born
        if f < 13: p = Pen(); burst(p, cx, cy, 7 - 2.2 * (f - 11), PALE, 8, .2); s.put(p)
    s.bake(); hold = 6 <= f < 10; kick = 1 - span(f, 10, 14) if f >= 10 else 0
    lay, _ = figure(SOVEREIGN, 9.6 + (.5 if hold and f % 2 else 0) - 1.4 * kick, 33 + 1 * fold - 1.4 * kick, s.t, arms=(-.7 - .4 * grow, (1.9 + .5 * grow, 2.5)), talk=9 <= f < 14, eyes=(150, 60, 255) if 5 <= f < 14 else None, front=(0, 1)); s.paste(tint(lay, PALE, .4) if f == 10 else lay); return s.done()


ICONS = [("hollow_dead_star_bolt", "Dead Star Bolt", "Extra", "Sovereign of Hollow Stars. She hurls a cracked dead star; the core is hollow and still burns violet.", dead_star_bolt),
         ("phase_dancer", "Phase Dancer", "Unique", "Moonblade Dancer. He fades, phases through the foe and leaves two crossed moon cuts; it falls apart.", phase_dancer),
         ("hollow_collapse_of_the_hollow_sun", "Collapse of the Hollow Sun", "Ultimate", "Sovereign of Hollow Stars. Her black sun drinks the dead stars, shrinks to a point and bursts.", hollow_sun)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), "frames", f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "samples_sheet"), "Shared icon kit: three samples (scripted pixel art, preview only)")

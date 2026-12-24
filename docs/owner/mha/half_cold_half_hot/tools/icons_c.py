"""Icons, third set: the passives. Toggle passives carry a small green lamp in the corner. usage: python icons_c.py <out dir> <check png>"""
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from icons_b import *
N3 = [("two_bloods", "Two Bloods"), ("body_heat", "Body Heat"), ("spiked_boots", "Spiked Boots"), ("quick_thaw", "Quick Thaw"), ("cold_fire_body", "Cold Fire Body"),
      ("frost_hand", "Frost Hand"), ("burning_hand", "Burning Hand"), ("self_regulate", "Self-Regulate"), ("cold_air", "Cold Air"), ("cold_fire_hands", "Cold Fire Hands")]
TOGGLE = {n for n, _ in N3[5:]}; ICY = {"spiked_boots", "frost_hand", "cold_air"}; LAMP = (110, 255, 130)
def draw3(n, f):
    t = f / F; s = sin(tau * t); p = Pen(); g = Image.new("RGB", (32, 32)); e = ImageDraw.Draw(g); hotside = n == "burning_hand"; both = n not in ICY and not hotside
    im = split_bg(f) if both else bg((255, 110, 40) if hotside else (90, 180, 255), f)
    def put(line=True): nonlocal p; im.alpha_composite(p.small(line)); p = Pen()
    if n == "two_bloods":                             # one heart, half cold and half hot; snow and embers bounce off it
        b = (1, .7, .35, .75, .45, .2, .1, .05)[f % 8]; k = 8.4 + 1.9 * b; P = lambda q, m=1: (16 + 16 * sin(q) ** 3 / 16 * k * m, 15.4 - (13 * cos(q) - 5 * cos(2 * q) - 2 * cos(3 * q) - cos(4 * q)) / 16 * k * m)
        L = [P(-pi * i / 24) for i in range(25)]; R = [P(pi * i / 24) for i in range(25)]; [tongue(p, 21.6 + i * 2.6, 12 + i * 3.4, 9 + 2.5 * sin(tau * (t * 2 + i * .4)), 4.4, t * 2 + i * .4) for i in range(3)]; [shard(p, 10.4 - i * 2.4, 12 + i * 3.4, 8 - i * 2.6, 3.4 + i * 3.6 - b, 4) for i in range(3)]; put(); p.p(L, ICD); p.p(R, RED); p.p([P(-pi * i / 24, .8) for i in range(25)], ICE); p.p([P(pi * i / 24, .8) for i in range(25)], ORG)
        p.p([(16, 9), (12 - b, 8.6), (9.4 - b, 12), (11, 16), (16, 20)], ICL); p.p([(16, 9), (19 + b, 8.6), (21.4 + b, 12), (20, 16), (16, 20)], YEL); put()
        for side in (-1, 1):
            for i in range(3): u = (t * 2 + i / 3) % 1; d = 15 - 6 * u / .5 if u < .5 else 9 + 7 * (u - .5) / .5; y = 9 + i * 7 - (0 if u < .5 else (u - .5) * 8); X = round(16 + side * d); e.rectangle((X, y, X + 1, y + 1), fill=(190, 230, 255) if side < 0 else (255, 160, 50))
    if n == "body_heat":                              # a big glass thermometer, the level races between frost and fire
        v = .5 - .5 * cos(tau * t); c = mix((70, 160, 250), (255, 96, 30), v); w = ease((v - .6) / .4); cc = ease((.4 - v) / .4)
        [shard(p, 12 - i * 1.6, 27 - i * 5, 12 - i * 1.6 - 5 * cc, 24 - i * 5 - 3 * cc, 4) for i in range(4) if cc > .1]; [tongue(p, 20.4 + i * 2.2, 27 - i * 4, (8 + 2 * sin(tau * (t * 3 + i * .3))) * w, 4.6, t * 3 + i * .3) for i in range(4) if w > .1]; put()
        p.r(12.4, 3.4, 19.6, 22, (214, 226, 240), 3); p.o(16, 23.4, 5.4, (214, 226, 240)); p.r(13.8, 4.8, 18.2, 22, (40, 44, 66), 2); top = 20 - 14 * v; p.r(13.8, top, 18.2, 23, c, .4); p.o(16, 23.4, 4, c); p.r(14.2, top, 15.4, 21, mix(c, W, .55)); p.o(14.6, 22, 1.2, mix(c, W, .7)); [p.r(17, y, 19.4, y + .8, (90, 98, 124)) for y in (7, 10.4, 13.8, 17.2)]; put(); e.ellipse((11, 18, 21, 28), fill=tuple(int(i * .22) for i in c))
    if n == "spiked_boots":                           # the boot stamps down, the spikes bite into the ice, chips fly
        dn = f % 8; h = (6, 7, 5, 1.6, 0, 0, 1, 3.6)[dn]; ox = -(f * 4) % 32
        p.p([(1, 24), (31, 24), (31, 31), (1, 31)], ICE); p.r(1, 24, 31, 25.2, ICL); [p.l([(x + ox - 32, 25.6), (x + ox - 35, 31)], ICD, 1.2) for x in range(0, 72, 8)]; put(); y = 22.6 - h
        for x in (9.4, 13, 18, 22): p.p([(x - 1.4, y - .6), (x + 1.4, y - .6), (x, y + 3.6)], (222, 230, 242))
        p.p([(8, y - 17), (17, y - 17), (17.4, y - 7), (24.4, y - 5.4), (26, y - 2), (26, y), (7.4, y), (7.4, y - 5)], BOOT); p.p([(13.6, y - 17), (17, y - 17), (17.4, y - 7), (24.4, y - 5.4), (26, y - 2), (16, y - 2)], (196, 204, 220)); p.r(7, y - 2.2, 26.6, y, (92, 100, 126), .4); p.r(7.6, y - 18.6, 17.4, y - 15.4, SUIT, .5); [p.r(8, y - 13 + i * 3.4, 17.2, y - 11.8 + i * 3.4, (206, 58, 44)) for i in range(2)]; put()
        if dn in (3, 4, 5, 6): u = (dn - 3) / 4; chunks(p, 11, 9, 7, 26, 23, 25, u, 1.7, 13); put()
        if dn in (3, 4): d = ImageDraw.Draw(im); [d.line((x, 25, x + o, 29), fill=W) for x, o in ((9, -3), (13, 1), (18, -1), (22, 3))]
    if n == "quick_thaw":                             # ice closes on his face and bursts; flames catch and go out in steam
        head(im, 7, 11, f in (3, 4, 5)); q = f if f < 8 else f - 8
        if f < 8:
            k = pop((q + .6) / 2.4)
            if q < 5:
                z = Image.new("RGBA", (32, 32)); top = 28 - 25 * k; ImageDraw.Draw(z).polygon([(4, 29), (4, top + 2), (7, top), (27, top), (28, top + 2), (28, 29)], fill=(110, 196, 250, 135)); im.alpha_composite(z); d = ImageDraw.Draw(im); d.line([(4, 28), (4, top + 2), (7, top), (27, top), (28, top + 2), (28, 28)], fill=ICL); [d.line(l, fill=W) for l in ([(16, 5), (13, 12), (18, 18), (14, 27)], [(18, 18), (25, 14)], [(13, 12), (6, 15)]) if q == 4]
            else: chunks(p, 21, 14, 5, 27, 6, 27, (q - 4) / 3.4, 2.3, 8); put()
        elif q < 5: [tongue(p, 6 + i * 4.6, 28 - (i % 2) * 17, ((7 if i % 2 else 11) + 3 * sin(tau * (t * 4 + i * .3))) * min(1, (q + 1) / 2), 5, t * 4 + i * .3) for i in range(5)]; put()
        else: layers(im, [(6 + i * 4 + sin(i * 3), 24 - (i * 7) % 16 - (q - 5) * 3.4, 3 - (q - 5) * .7, ((140, 154, 184), (206, 216, 232), W)) for i in range(6)])
    if n == "cold_fire_body":                         # he stands calm in lava on one side and deep snow on the other, wrapped in cold fire
        it = []
        for i in range(22): u = (i / 22 * 5 + t * 2) % 1; a = i / 22 * 2 - 1; it.append((16 + a * 9.6 * (1 - .55 * u) + sin(u * 6 + i) * .8, 25 - 20 * u * (1 - .4 * abs(a)), 4.6 * (1 - .75 * u), COLD if a < 0 else HOT))
        layers(im, it); body(p, 16, 26.6, 0, -.6 + .3 * s, .4); put(); w = lambda x, o: 25.4 + .9 * sin(x * .7 + tau * t + o)
        p.p([(1, 25)] + [(x, 24.6 + (x % 5 == 0) * -.8) for x in range(2, 17)] + [(16.5, 31), (1, 31)], (236, 244, 252)); p.p([(16, w(16, 0))] + [(x, w(x, 0)) for x in range(17, 32)] + [(31, 31), (16, 31)], (226, 84, 22)); [p.r((19 + i * 5 + f * .5) % 14 + 17, 27 + i % 2 * 1.8, (19 + i * 5 + f * .5) % 14 + 20, 28.2 + i % 2 * 1.8, YEL) for i in range(3)]; put()
        for i in range(4): u = (t + i / 4) % 1; e.point((round(4 + i * 3), round(3 + 21 * u)), fill=(200, 230, 255)); e.point((round(19 + i * 3), round(25 - 16 * u)), fill=mix((255, 180, 70), K, u))
    if n == "frost_hand":                             # a fist in an ice glove hits, and frost bursts out where it lands
        x = (-2, -3, -4, -4, 0, 4, 5, 5, 4.6, 4, 3, 2, 1, 0, -1, -1.6)[f]; j = (f == 6) * .6; p.p([(-9, 13), (5 + x, 12.4 + j), (5 + x, 21.6 + j), (-9, 22.4)], SUIT); p.r(2.6 + x, 11.6 + j, 8.6 + x, 22.4 + j, (150, 158, 176), .8); p.r(8 + x, 11 + j, 17.6 + x, 23 + j, SKD, 2); p.r(8 + x, 11 + j, 16.6 + x, 21.6 + j, SKIN, 2); p.p([(12 + x, 10.4 + j), (18 + x, 10.4 + j), (18.6 + x, 23.4 + j), (12.6 + x, 23.4 + j), (11 + x, 20 + j), (12.6 + x, 17 + j), (10.6 + x, 13.6 + j)], ICD); [p.r(13 + x, 10.8 + i * 3.1 + j, 18.6 + x, 13.3 + i * 3.1 + j, ICE, .7) for i in range(4)]; [p.r(13.4 + x, 10.9 + i * 3.1 + j, 17.4 + x, 11.7 + i * 3.1 + j, ICL) for i in range(4)]; [shard(p, 18 + x, 12.1 + i * 3.1 + j, 22.6 + x, 11 + i * 3.7 + j, 2.6) for i in range(4)]; [shard(p, 13.6 + i * 3 + x, 11 + j, 12.8 + i * 3 + x, 6.6 + i + j, 2.6) for i in range(2)]; put()
        if 5 <= f < 12:
            q = f - 5; k = pop((q + 1) / 3); fd = 1 - ease((q - 3) / 4); [shard(p, 28, 17, 28 + cos(a) * 13 * k * fd, 17 + sin(a) * 13 * k * fd, 4.4) for a in [pi * .56 + i * pi * .88 / 6 for i in range(7)] if fd > .1]; put()
            [e.point((round(27 + cos(a) * (5 + q * 3)), round(17 + sin(a) * (5 + q * 3))), fill=mix(W, K, q / 7)) for a in [i * tau / 12 for i in range(12)]]
            if q < 2: e.ellipse((22, 11, 34, 23), fill=(130, 180, 220))
        for i in range(4): u = (t * 2 + i / 4) % 1; e.point((round(10 + x + i * 2), round(24 + 5 * u)), fill=mix(ICL, K, u))
    if n == "burning_hand":                           # an open hand chops down and leaves a sheet of fire behind it
        u = ease((f - 3) / 4) if f < 10 else 1 - ease((f - 10) / 6); a = -.78 + .86 * u; cx, cy = 3, 22; ca, sa = cos(a), sin(a); Q = lambda l, w: (cx + ca * l - sa * w, cy + sa * l + ca * w); it = []
        if 4 <= f < 11:
            a1 = -.78 + .86 * ease((f - 5.4) / 5)
            for i in range(10): v = i / 9; b = a1 + (a - a1) * v; it += [(cx + cos(b) * r, cy + sin(b) * r, 1 + 2.6 * v, HOT) for r in (13, 18, 23)]
        it += [(Q(l, -2.6)[0] + sin(f + i) * .5, Q(l, -2.6)[1] - 3 * ((t * 4 + i * .27) % 1), 3 * (1 - .7 * ((t * 4 + i * .27) % 1)), HOT) for i, l in enumerate((10, 13, 16, 19, 22, 24))]; layers(im, it)
        p.p([Q(-3, -3.4), Q(7, -3.2), Q(7, 3.4), Q(-3, 3.6)], SUIT); p.p([Q(5.6, -3.8), Q(9, -3.8), Q(9, 3.8), Q(5.6, 3.8)], (150, 158, 176)); sk = mix(SKIN, (255, 170, 80), .35 + .2 * sin(tau * t * 2)); p.p([Q(8.6, -3.4), Q(16, -3.6), Q(16, 3.4), Q(8.6, 3.2)], sk); [p.l([Q(15.4, -2.7 + i * 1.8), Q(23.4 - abs(i - 1.4) * 1.1, -2.7 + i * 1.8)], sk if i % 2 else mix(sk, W, .18), 2) for i in range(4)]; p.l([Q(11, -3), Q(16.4, -5.8)], sk, 2); [p.l([Q(16.4, -1.8 + i * 1.8), Q(22, -1.8 + i * 1.8)], (176, 84, 50), .7) for i in range(3)]; p.l([Q(9.4, 2.9), Q(16, 3)], (255, 236, 150), .9); put()
        layers(im, [(Q(l, 0)[0], Q(l, 0)[1] - 5 * w, 2.5 * (1 - w) + .3, HOT) for i, l in enumerate((21, 23, 24.4, 22)) for w in [(t * 4 + i * .3) % 1]])
        if 7 <= f < 11: r = random.Random(f); [e.point((r.randint(16, 30), r.randint(20, 29)), fill=(255, 190, 70)) for _ in range(9)]
    if n == "self_regulate":                          # two arrows, one cold and one hot, chase each other round him and the colours even out
        v = cos(tau * t); hue = lambda c, h, m: mix(c, h, m); sw = f / 16 * tau
        for k, (cols, o) in enumerate(((((ICD), ICE, ICL), 0), ((RED, ORG, YEL), pi))):
            for c, w, ex in ((cols[0], 4.4, 0), (cols[1], 2.8, .03)):
                pts = [(16 + cos(a) * r, 16 + sin(a) * r) for r, rg in ((11.6 + w / 2, range(13)), (11.6 - w / 2, range(12, -1, -1))) for a in [sw + o + i / 12 * 2.1 for i in rg]]; p.p(pts, c); a = sw + o + 2.1; A = lambda r, d: (16 + cos(a + d) * r, 16 + sin(a + d) * r); p.p([A(11.6 - w * .95, -.03), A(11.6 + w * .95, -.03), A(11.6, .28 + w * .07)], c)
            p.p([(16 + cos(a) * r, 16 + sin(a) * r) for r, rg in ((12.6, range(9)), (11.4, range(8, -1, -1))) for a in [sw + o + .3 + i / 8 * 1.5 for i in rg]], cols[2])
        put(); q = Pen(); body(q, 16, 23.4, 0, -.4, 0); c = q.small(); tint = Image.new("RGBA", (32, 32), ((90, 180, 255) if v > 0 else (255, 110, 40)) + (int(150 * abs(v)),)); c2 = Image.alpha_composite(c, tint); c2.putalpha(c.split()[3]); im.alpha_composite(c2)
    if n == "cold_air":                               # he breathes out, a ring of freezing air rolls over the ground and the foes shiver
        p.r(2, 27, 30, 30, (206, 226, 244)); put(); fz = .5 + .5 * sin(tau * (t - .3)); sh = .6 * (1 if f % 2 else -1) * (fz > .5)
        for sx in (-1, 1):
            q = Pen(); zombie(q, 16, 27.4, 0, -.6); c = q.small(); z = Image.new("RGBA", (32, 32), (130, 190, 240, int(170 * fz))); c2 = Image.alpha_composite(c, z); c2.putalpha(c.split()[3]); c2 = c2 if sx > 0 else c2.transpose(Image.FLIP_LEFT_RIGHT); im.alpha_composite(c2.transform((32, 32), Image.AFFINE, (1, 0, -round(sx * 10.4 + sh), 0, 1, 0)))
        for k in range(2):
            u = (t + k / 2) % 1; r = 3 + 13 * u; [p.o(16 + cos(a) * r, 27.8 + sin(a) * r * .14 - 2.2 * u, 2 * (1 - u) + .5, mix(W, (120, 170, 214), u)) for a in [i * tau / 14 + k for i in range(14)]]; put(False)
        body(p, 16, 28.6, 0, -.8, .6); put()
        for i in range(14): u = (t + i / 14) % 1; a = i * 2.4 + t * tau; e.point((round(16 + cos(a) * (5 + 9 * u)), round(24 - 20 * u)), fill=mix((220, 240, 255), K, u * .5))
    if n == "cold_fire_hands":                        # a cold flame in one hand and a hot one in the other lean in and light up where they touch
        k = .5 - .5 * cos(tau * t); it = []
        for sx, cols in ((-1, COLD), (1, HOT)):
            for i in range(12): u = (i / 12 + t * 2) % 1; it.append((16 + sx * (8.4 - (3 + 5 * k) * u ** 1.3) + sin(u * 7 + i) * .7, 21 - 14 * u, 4.2 * (1 - u) ** .7 + .4, cols))
        layers(im, it); R = 1 + 2.2 * k; [e.line((16, 9, 16 + cos(a) * 9 * k, 9 + sin(a) * 9 * k), fill=tuple(int(110 * k) for _ in "rgb")) for a in [i * tau / 8 + .4 for i in range(8)]]; e.ellipse((16 - R, 9 - R, 16 + R, 9 + R), fill=tuple(int(230 * k) for _ in "rgb"))
        for sx in (-1, 1):
            X = lambda v: 16 + sx * v; sl = SUIT if sx < 0 else SUD; p.p([(X(17), 26), (X(12), 23.8), (X(11), 29), (X(17), 32)], sl); p.p([(X(13.6), 23.2), (X(11.4), 22.6), (X(10.4), 28), (X(12.8), 29)], (150, 158, 176)); p.p([(X(11.6), 22.8), (X(4), 23), (X(3.4), 25.4), (X(6), 27.4), (X(10.8), 27.8)], SKIN); p.p([(X(4.6), 26.4), (X(6), 27.4), (X(10.8), 27.8), (X(10.9), 26.8)], SKD); [p.r(min(X(9.6 - i * 2.3), X(8 - i * 2.3)), 20.4 + abs(i - 1) * .7, max(X(9.6 - i * 2.3), X(8 - i * 2.3)), 24, SKIN, .5) for i in range(4)]; [p.l([(X(7.6 - i * 2.3), 21.6), (X(7.6 - i * 2.3), 25)], (150, 98, 76), .8) for i in range(3)]; p.l([(X(11), 23.6), (X(12.4), 20.8)], SKIN, 1.7)
        put()
    im = glow(im, g)
    if both: im = split_frame(im, (96, 190, 255), FC, f, True)
    else: frame(im, FC if hotside else (110, 200, 255), f)
    if n in TOGGLE: d = ImageDraw.Draw(im); d.rectangle((25, 25, 30, 30), fill=K); d.rectangle((26, 26, 29, 29), fill=LAMP if f % 16 < 12 else mix(LAMP, K, .35)); d.point((26, 26), fill=W)
    return im.convert("RGB")
if __name__ == "__main__":
    OUT = sys.argv[1]; os.makedirs(OUT + "/icons", exist_ok=True); A = {n: [draw3(n, f) for f in range(F)] for n, _ in N3}; fs = []
    for n, _ in N3:
        st = Image.new("RGB", (32, 32 * F)); [st.paste(A[n][f], (0, 32 * f)) for f in range(F)]; st.save(f"{OUT}/icons/{n}_strip.png")
        big = sum(sum(1 for a, b in zip(A[n][f].get_flattened_data(), A[n][(f + 3) % F].get_flattened_data()) if sum(abs(i - j) for i, j in zip(a, b)) > 60) for f in range(F)) / F / 1024; print(f"{n}: {big:.0%} changes"); assert big > .08, n + " hardly moves"
    for f in range(F):
        s = Image.new("RGB", (1270, 640), (16, 19, 34)); d = ImageDraw.Draw(s)
        for r, tx in enumerate(("ALWAYS ON", "TOGGLE ON / OFF")): d.text((50, 22 + r * 310), tx, font=font(18), fill=(150, 160, 190) if r == 0 else LAMP, anchor="lm")
        for i, (n, tx) in enumerate(N3): x, y = 50 + i % 5 * 244, 42 + i // 5 * 310; s.paste(A[n][f].resize((192, 192), 0), (x, y)); s.paste(A[n][f], (x + 196, y + 160)); d.text((x + 96, y + 216), tx, font=font(17), fill=W, anchor="mm")
        fs.append(s)
    gif(fs, OUT + "/4_icons_passives.gif"); chk = Image.new("RGB", (1280, 160 * len(N3)))
    for r, (n, _) in enumerate(N3): [chk.paste(A[n][c * 2].resize((160, 160), 0), (c * 160, r * 160)) for c in range(8)]
    chk.save(sys.argv[2])

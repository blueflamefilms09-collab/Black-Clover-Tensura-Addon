"""Icons, second set: the fire side and the moves that need both sides. usage: python icons_b.py <out dir> <check png>"""
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from icons import *
from icons import split_bg, split_frame
FC = (255, 140, 50); GRY = (58, 52, 66); COLD = ((18, 118, 150), TURQ, (206, 255, 250)); HOT = ((206, 48, 24), (255, 128, 32), (255, 224, 110))
N2 = [("flame_stream", "Flame Stream"), ("flame_jet", "Flame Jet"), ("jet_kindling", "Jet Kindling"), ("warmth", "Warmth"), ("hell_spider", "Hell Spider"), ("heatwave", "Heatwave"), ("pale_blade", "Pale Blade"), ("aegir", "Glacial Aegir")]
def layers(im, items):                                # many round flames that melt into one body: all outer layers first, then the hot middle
    for k, c in ((1, 0), (.72, 1), (.42, 2)):
        q = Pen(); [q.o(x, y + r * (1 - k) * .3, r * k, cols[c]) for x, y, r, cols in items if r > .3]; im.alpha_composite(q.small(k == 1))
def zombie(p, x, y, hot=0, lean=0):                   # small foe, x, y = between the feet
    G, D, S, T = [mix(c, (40, 24, 26), hot) for c in ((104, 164, 88), (66, 112, 60), (40, 140, 150), (70, 62, 140))]
    p.r(x - 2.2, y - 4.5, x + 2.4, y, T); p.r(x - 2.4 + lean * .5, y - 9.6, x + 2.6 + lean * .5, y - 4.4, S); p.r(x - 6 + lean, y - 9.2, x - 1 + lean, y - 7.2, G); p.r(x - 2.8 + lean, y - 15, x + 2.8 + lean, y - 9.4, G); p.r(x - 2.8 + lean, y - 15, x + 2.8 + lean, y - 13.4, D); p.r(x - 2 + lean, y - 12.4, x - .8 + lean, y - 11.4, K); p.r(x + .6 + lean, y - 12.4, x + 1.8 + lean, y - 11.4, K)
def draw2(n, f):
    t = f / F; s = sin(tau * t); p = Pen(); g = Image.new("RGB", (32, 32)); e = ImageDraw.Draw(g); both = n in ("heatwave", "pale_blade", "aegir"); im = split_bg(f) if both else bg((255, 110, 40), f)
    def put(line=True): nonlocal p; im.alpha_composite(p.small(line)); p = Pen()
    ground = lambda: p.r(3, 26.8, 29, 29, GRY)
    if n == "flame_stream":                           # he throws his left hand out, a rolling stream of fire runs over the foe
        ground(); hit = 6 <= f < 14; zombie(p, 24.4 + (1 if hit else 0), 27, .85 * ease((f - 6) / 4) * (1 - ease((f - 13) / 3)), 1.2 if hit else 0); put(); body(p, 8 - (.6 if 3 <= f < 13 else 0), 27.4, -.6 if 3 <= f < 13 else .4, 1.2 if 3 <= f < 13 else 0, .9); put()
        L = 17 * pop((f - 2) / 4); b = 17 * ease((f - 11) / 4); it = []
        for i in range(9):
            u = (i / 9 + t * 3) % 1; x = 13.6 + u * 17
            if b <= x - 13.6 <= L + 1: it.append((x, 18.6 + .6 * u + sin(u * 9 - f) * .8, 1.4 + 2.5 * u ** .8, HOT))
        layers(im, it)
        if 2 <= f < 13: e.ellipse((11, 16, 15, 20), fill=(130, 90, 30))
        for i in range(5): u = (t * 2 + i * .2) % 1; e.point((round(16 + i * 2.6 + u * 3), round(14 - 9 * u)), fill=mix(YEL, K, u))
    if n == "flame_jet":                              # fire kicks out of hand and heel and shoots him up between the towers
        for i in range(5): y = 34 - (i * 9 - f * 45 / 16) % 45; h = 7; p.r(3 if i % 2 else 23, y - h, 9 if i % 2 else 29, y, (92, 44, 34)); [p.r((4.6 if i % 2 else 24.6) + c * 2, y - 5.2, (5.7 if i % 2 else 25.7) + c * 2, y - 3.6, (255, 196, 96)) for c in range(2)]
        put(False); x, y = 16.5 + .6 * s, 19.6 + .7 * sin(tau * t * 2); it = []
        for i in range(8): u = (i / 8 + t * 2) % 1; it.append((x + 3.8 - 1.5 * u + sin(u * 8 + i) * .8, y + 1 + 11 * u, 2.9 * (1 - u) + .7, HOT)); it.append((x - 5.8 - 1.4 * u, y - 5.4 + 9 * u, 2.1 * (1 - u) + .5, HOT)) if i % 2 else None
        layers(im, it); q = Pen(); body(q, 16, 26, 0, -2.4, .4); r = Image.new("RGBA", q.im.size); r.alpha_composite(q.im.rotate(-14, center=(16 * Z, 18 * Z), resample=Image.BICUBIC), (0, 0)); p.im.paste(ImageChops.offset(r, int((x - 16) * Z), int((y - 25) * Z))); put()
        for i in range(4): yy = (i * 9 + f * 4) % 34; e.line((10 + i * 4, yy, 10 + i * 4, yy + 3), fill=(90, 60, 40))
    if n == "jet_kindling":                           # the gauntlet fist heats to white, fire jets out of the elbow, then it bursts on the hit
        ch = ease(f / 6); go = f >= 7; x = (-1.5 * ch if not go else min(9, (f - 6) * 5)) * (1 if f < 13 else 1 - (f - 12) / 3.4); sk = ramp3([SKIN, (255, 150, 50), (255, 226, 130), W], ch if f < 12 else ch * (1 - (f - 11) / 4.5)); j = (f % 2) * .5 if 4 <= f < 7 else 0
        if 3 <= f < 11: it = [(5 + x - u * 9, 17 + sin(i * 2.2 + f) * 2.2, (4.4 if go else 2 + 2 * ch) * (1 - u * .7), HOT) for i in range(6) for u in [(i / 6 + t * 5) % 1]]; layers(im, it)
        p.p([(-2, 13.4), (6 + x, 12.6 + j), (6 + x, 21 + j), (-2, 22)], SUIT); p.r(3.4 + x, 11.6 + j, 10.4 + x, 22.2 + j, (150, 158, 176), .8); p.r(3.4 + x, 18.6 + j, 10.4 + x, 22.2 + j, (98, 104, 126), .8); [p.r(4.8 + x + i * 2.4, 12.6 + j, 5.7 + x + i * 2.4, 21.2 + j, (214, 66, 40)) for i in range(2)]
        p.r(10 + x, 11.2 + j, 18.4 + x, 22.4 + j, mix(sk, (190, 90, 40), .4), 2); p.r(10 + x, 11.2 + j, 17.4 + x, 21 + j, sk, 2); [p.r(15 + x, 11.4 + i * 2.7 + j, 19.4 + x, 13.7 + i * 2.7 + j, sk, 1) for i in range(4)]; [p.r(15 + x, 13.4 + i * 2.7 + j, 19 + x, 14.1 + i * 2.7 + j, mix(sk, (120, 50, 30), .5)) for i in range(3)]; put()
        if 3 <= f < 8: e.ellipse((9 + x, 10, 20 + x, 23), fill=tuple(int(c * ch) for c in (70, 40, 10)))
        if 8 <= f < 14:
            q = f - 8; it = [(25 - q * .3 + cos(a) * (1.5 + q * 1.9), 16.5 + sin(a) * (1.5 + q * 2.1), max(0, 4.6 - q * .75), HOT) for a in [i * tau / 9 + .3 for i in range(9)]]; layers(im, it)
            if q < 3: R = 5.5 - q; e.ellipse((25 - R, 16.5 - R, 25 + R, 16.5 + R), fill=(255, 220, 150)); [e.line((25 + cos(a) * 5, 16.5 + sin(a) * 5, 25 + cos(a) * (9 + q * 3), 16.5 + sin(a) * (9 + q * 3)), fill=(230, 150, 60)) for a in [i * tau / 8 for i in range(8)]]
    if n == "warmth":                                 # a friend stands in ice; the warm hand melts it and the friend is free
        ground(); m = ease((f - 2) / 9) if f < 14 else 1 - ease((f - 13) / 3); X = 23; hop = -1.8 * sin(pi * (f - 11) / 3) if 11 <= f < 14 else 0; cl = lambda c: mix(c, (120, 186, 236), .6 * (1 - m)); y = 27.4 + hop
        p.r(X - 2.4, y - 5, X + 2.4, y, cl((74, 60, 48))); p.r(X - 3, y - 10, X + 3, y - 4.6, cl((86, 170, 74))); p.r(X - 2.8, y - 15.4, X + 2.8, y - 10, cl(SKIN)); p.r(X - 2.8, y - 15.6, X + 2.8, y - 13.6, cl((240, 200, 84))); up = 3 if m > .85 else 0; p.l([(X + 2.6, y - 9), (X + 5, y - 7 - up * 1.6)], cl((86, 170, 74)), 1.6); p.l([(X - 2.6, y - 9), (X - 4.6, y - 7 - up)], cl((86, 170, 74)), 1.6); p.r(X - 1.8, y - 12.8, X - .8, y - 11.6, K); p.r(X + .8, y - 12.8, X + 1.8, y - 11.6, K); put()
        if m < .95: top = 9 + 18 * m; z = Image.new("RGBA", (32, 32)); q = ImageDraw.Draw(z); q.polygon([(17, 28), (17, top + 1), (19, top), (27, top), (28, top + 1), (28, 28)], fill=(110, 196, 250, 130)); im.alpha_composite(z); d = ImageDraw.Draw(im); d.line([(17, 27), (17, top + 1), (19, top), (27, top), (28, top + 1), (28, 27)], fill=ICL); [d.point((17 + (i * 5) % 12, round(top + (f * 2 + i * 4) % max(1, 28 - top))), fill=(120, 200, 255)) for i in range(4)]
        w = sin(pi * min(1, f / 13)); body(p, 8, 27.4, .5, 1, .5); put(); it = [(14 + sin(i * 2 + f) * .5, 18 - u * 5, 2.6 * (1 - u) * (.5 + .5 * w) + .3, HOT) for i in range(4) for u in [(i / 4 + t * 3) % 1]]; layers(im, it)
        for k in range(2): R = ((f + k * 5) % 10) * 1.7 + 2; [e.point((round(14 + cos(a) * R), round(17 + sin(a) * R * .9)), fill=mix((255, 170, 70), K, min(1, R / 18 + 1 - w))) for a in [i / 26 * tau for i in range(26)]]
    if n == "hell_spider":                            # five white-hot threads from the fingertips sweep down and cut an iron block in slices
        a0 = .62 - 1.0 * ease((f - 3) / 6); on = 3 <= f < 13; cutd = f >= 7; sl = ease((f - 7) / 5) * (1 if f < 14 else 1 - (f - 13) / 3); IR, IL, ID = (176, 182, 196), (222, 226, 236), (108, 114, 134)
        for i in range(4): y = 6 + i * 5; o = sl * (2.6 if i % 2 else -1.6); hot = max(0, 1 - abs(f - 8) / 5) if cutd else 0; p.p([(21 + o, y), (28 + o, y - 1.6), (28 + o, y + 3.4), (21 + o, y + 5)], IR if i % 2 else mix(IR, ID, .25)); p.p([(21 + o, y), (28 + o, y - 1.6), (28 + o, y - .4), (21 + o, y + 1.2)], mix(IL, (255, 140, 40), hot)); put(bool(sl > .15) or i == 0)
        tips = [(11.6, 9.6), (13.8, 12.2), (14.6, 15.2), (13.8, 18.2), (9.8, 21.4)]; d = ImageDraw.Draw(im)
        if on:
            for i, (x, y) in enumerate(tips):
                a = a0 * .55 + (i - 2) * .17; L = 24 * pop((f - 2.4) / 1.6); X, Y = x + cos(a) * L, y + sin(a) * L; d.line((x, y, X, Y), fill=(255, 120, 30), width=2 if f % 2 else 1); d.line((x, y, X, Y), fill=(255, 250, 220)); e.line((x, y, X, Y), fill=(150, 70, 20))
        p.r(-1, 12.6, 3.6, 19.6, SUIT); p.r(2, 11.8, 5, 20.2, (150, 158, 176), .5); p.r(4.6, 11.8, 10, 19.8, SKIN, 1.4); p.r(4.6, 17.6, 10, 19.8, SKD, 1)
        for (x, y), (bx, by) in zip(tips, ((8.4, 12.6), (9.4, 13.8), (9.6, 15.6), (9.2, 17.4), (7, 19))): p.l([(bx, by), (x - .8, y)], SKIN, 1.7)
        [p.o(x - .4, y, 1.1, (255, 244, 190) if on or f == 2 else SKIN) for x, y in tips]; put()
        if cutd and f < 12: r = random.Random(f); [e.point((r.randint(18, 28), r.randint(5, 27)), fill=(255, 190, 80)) for _ in range(7)]
    if n == "heatwave":                               # cold air and fire are pressed together between his hands, then it all bursts out
        ground(); put(); c = ease(f / 5); q = f - 6
        if q < 0: [shard(p, 3 + i * 3 + c * 1.6, 28, 2.4 + i * 3.4 + c * 2.4, 20 - i * 3 * (1 if i < 2 else .2) + 3 * c, 4.2) for i in range(3)]; put(); layers(im, [(28.4 - i * 2.6 - c * 2, 24 - i * 1.4 + sin(f + i) * .8, 4.4 - i * .8, HOT) for i in range(3)])
        body(p, 16, 27.4, 0, 0 if q < 0 else 3, .8); put()
        if q < 0:
            for i in range(10): a = i / 10 * tau + f * .5; R = 11 * (1 - c * .8); x, y = 16 + cos(a) * R, 17 + sin(a) * R * .8; e.rectangle((x, y, x + 1, y + 1), fill=(120, 220, 255) if cos(a) < 0 else (255, 150, 50))
            e.ellipse((16 - 2 * c, 17.5 - 2 * c, 16 + 2 * c, 17.5 + 2 * c), fill=(230, 230, 230))
        else:
            R = 2 + 11.5 * pop((q + 1) / 6); fd = max(0, 1 - q / 9.5); it = []
            for ring, sz in ((1, 4.6), (.62, 4.4)):
                for i in range(13): a = i / 13 * tau + ring; x, y = 16 + cos(a) * R * ring * 1.1, 16 + sin(a) * R * ring; it.append((x, y, sz * fd + .2, ((150, 168, 200), (206, 220, 238), W) if (i + q) % 3 == 0 or q > 6 else COLD if cos(a) < 0 else HOT))
            layers(im, it)
            if q < 4: r1 = 8 - q * 1.7; e.ellipse((16 - r1, 16 - r1, 16 + r1, 16 + r1), fill=(255, 255, 255)); [e.line((16, 16, 16 + cos(a) * 20, 16 + sin(a) * 20), fill=mix((200, 220, 230) if cos(a) < 0 else (240, 190, 110), K, q / 4)) for a in [i * tau / 10 + .2 for i in range(10)]]
            if q >= 1: r = random.Random(2); [cube(p, 16 + cos(a) * R * 1.15, 16 + sin(a) * R + q * q * .06, 1.3 * fd + .2) for a in [r.uniform(pi * .6, pi * 1.4) for _ in range(5)]]; put()
    if n == "pale_blade":                             # a rough blade, half ice and half fire, swings round in one huge arc
        u = ease((f - 3) / 5) if f < 12 else 1 - ease((f - 11.5) / 4); a = -2.5 + 2.75 * u; cx, cy = 12.5, 21; L = 20; ca, sa = cos(a), sin(a)
        if 4 <= f < 10:                               # the cold fire it leaves behind
            it = []; a1 = -2.5 + 2.75 * ease((f - 5.4) / 5)
            for i in range(9): v = i / 8; b = a1 + (a - a1) * v; [it.append((cx + cos(b) * R, cy + sin(b) * R, (.6 + 2.2 * v) * (1 if R > 12 else .8), COLD if R > 14.5 else HOT)) for R in (12, 16.6)]
            layers(im, it)
        W2 = lambda l, w: (cx + ca * l - sa * w, cy + sa * l + ca * w); wb = [.5 * sin(i * 2.1 + f) for i in range(6)]
        p.p([W2(3, 0), W2(4, 2.6), W2(9, 3.6 + wb[0]), W2(11, 2.8), W2(14, 4 + wb[1]), W2(17, 2.6), W2(L + 1, 0)], HOT[0]); p.p([W2(3, 0), W2(4, 1.9), W2(10, 2.5 + wb[2]), W2(15, 2.6), W2(L, 0)], HOT[1]); p.p([W2(4, 0), W2(10, 1.4), W2(L - 2, .4)], HOT[2])
        p.p([W2(3, 0), W2(4, -2.6), W2(8, -3.8), W2(9.6, -2.8), W2(14, -4), W2(16, -2.6), W2(L + 1, 0)], ICD); p.p([W2(3, 0), W2(4.4, -1.8), W2(8.4, -2.8), W2(14, -2.8), W2(L + 1, 0)], ICE); p.p([W2(4, 0), W2(8, -1.5), W2(14, -1.4), W2(L, 0)], ICL); put(); d = ImageDraw.Draw(im); d.line((*W2(3, 0), *W2(L, 0)), fill=W); e.line((*W2(9, 0), *W2(L, 0)), fill=(60, 60, 60))
        body(p, 10.6, 28.4, .8 if f > 4 else -.6, 0, 1.4); put()
        if f >= 8 and f < 12: r = random.Random(8); [cube(p, 24 + r.uniform(-3, 4) + (f - 8), 18 + r.uniform(-6, 5) + (f - 8) ** 2 * .4, 1.2 - (f - 8) * .2) for _ in range(6)]; put()
        for i in range(4): v = (t * 2 + i / 4) % 1; x, y = W2(6 + i * 4, 3 + v * 3); e.point((round(x), round(y)), fill=mix(YEL, K, v)) if 0 <= x < 32 else None
    if n == "aegir":                                  # his right fist hits the ground, a dome of cold fire swells and leaves everything in ice
        ground(); put(); q = f - 4; cx, cy = 16, 27; R = 13.5 * pop(q / 5) if q > 0 else 0; done = f >= 13; fd = 1 - ease((f - 12) / 3)
        if 0 < q and not done:
            it = [];
            for i in range(15): a = pi + i / 14 * pi; wob = 1 + .06 * sin(f * 1.4 + i * 2); it.append((cx + cos(a) * R * wob, cy + sin(a) * R * 1.45 * wob, 2.9 + .6 * sin(f + i), COLD if i % 4 else ((150, 190, 226), ICL, W)))
            layers(im, it)
        if q > 1: k = pop((q - 1) / 4) * fd; [shard(p, x, 28.6, x + o * k, 28.6 - h * k, 4) for x, o, h in ((5, -2, 9), (9, -1.4, 6), (23, 1.4, 6), (27, 2, 9)) if k > .05]; put()
        body(p, 16, 28 - (4 * sin(pi * f / 4) if f < 4 else 0), 0 if f < 3 else -1.2, 3.4 if f < 3 else -2.4, 1); put()
        if f in (2, 3): e.ellipse((8, 12, 14, 18), fill=(120, 220, 230))
        if f in (4, 5): e.ellipse((8, 20, 20, 29), fill=(230, 250, 255))
        if done: r = random.Random(4); v = f - 12; [e.rectangle((X, Y, X + 1, Y + 1), fill=mix((255, 170, 60) if i % 3 == 0 else (220, 244, 255), K, v / 4.5)) for i in range(22) for a, d1 in [(r.uniform(pi, tau), r.uniform(.5, 1))] for X, Y in [(round(cx + cos(a) * (12 * d1 + v)), round(cy + sin(a) * (17 * d1 + v) + v * v * .7))]]
    im = glow(im, g)
    if both: im = split_frame(im, (96, 190, 255), FC, f, n != "heatwave")
    else: frame(im, FC, f)
    return im.convert("RGB")
def ramp3(cs, v): v = max(0, min(.999, v)) * (len(cs) - 1); i = int(v); return mix(cs[i], cs[i + 1], v - i)
if __name__ == "__main__":
    OUT = sys.argv[1]; os.makedirs(OUT + "/icons", exist_ok=True); A = {n: [draw2(n, f) for f in range(F)] for n, _ in N2}; fs = []
    for n, _ in N2:
        st = Image.new("RGB", (32, 32 * F)); [st.paste(A[n][f], (0, 32 * f)) for f in range(F)]; st.save(f"{OUT}/icons/{n}_strip.png")
        big = sum(sum(1 for a, b in zip(A[n][f].get_flattened_data(), A[n][(f + 4) % F].get_flattened_data()) if sum(abs(i - j) for i, j in zip(a, b)) > 60) for f in range(F)) / F / 1024; print(f"{n}: {big:.0%} changes"); assert big > .08, n + " hardly moves"
    for f in range(F):
        s = Image.new("RGB", (1030, 568), (16, 19, 34)); d = ImageDraw.Draw(s)
        for i, (n, tx) in enumerate(N2): x, y = 50 + i % 4 * 250, 24 + i // 4 * 272; s.paste(A[n][f].resize((192, 192), 0), (x, y)); s.paste(A[n][f], (x + 196, y + 160)); d.text((x + 96, y + 216), tx, font=font(17), fill=W, anchor="mm")
        fs.append(s)
    gif(fs, OUT + "/3_icons_fire_both.gif"); chk = Image.new("RGB", (1280, 160 * len(N2)))
    for r, (n, _) in enumerate(N2): [chk.paste(A[n][c * 2].resize((160, 160), 0), (c * 160, r * 160)) for c in range(8)]
    chk.save(sys.argv[2])

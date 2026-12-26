"""New Order icons, fourth round: Star and Stripe with a big clear block head does every rule herself. usage: python icons4.py <out dir> <check>
New Order itself is in icons3.py. Themis and the 18 rules are new. Same size: 32x32, 16 frames."""
from icons3 import *
import icons3 as v3
HER = ["..HHHHHHHH..", ".HLLLHHHHHH.", "HHHHHHHHHHHD", "HHDHHSHHDHHD", "HDSSSSSSSSDD", "RRRRRSSRRRRr", "RRWBRRRRWBRr", "SRRRSSSSRRRs", "SSSSSssSSSSs", "SSSSMMMMSSSs", ".SSSSSSSSSs."]
ZOM = [".GGgGGGGgG.", "GGGGGgGGGGg", "GgGGGGGGGGg", "GKKKGGGKKKg", "GKRKGGGKRKg", "GGGGgggGGGg", "GgKKKKKKKGg", "GGKGKGKGKGg", ".GGGGGGGGg."]
FR = [".AAAAAA.", "AAAAAAAa", "ASSSSSSa", "SKSSSKSs", "SSSSSSSs", "SSMMMSSs", ".SSSSSs."]
CO = {"H": HAIR, "L": mix(HAIR, W, .5), "D": HD, "S": SKIN, "s": SKD, "R": MASK, "r": mix(MASK, K, .35), "W": W, "B": (30, 100, 235), "M": (140, 50, 56), "G": (112, 178, 92), "g": (72, 124, 66), "K": (18, 26, 22)}
def px(im, rows, x, y, over=None, talk=False):      # exact pixels with a dark outline
    c = dict(CO); c.update(over or {}); m = {(i, r): ch for r, row in enumerate(rows) for i, ch in enumerate(row) if ch != "."}; x, y = round(x), round(y); pt = lambda i, r, v: 0 <= x + i < 32 and 0 <= y + r < 32 and im.putpixel((x + i, y + r), v + (255,))
    for (i, r) in m:
        for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)): (i + a, r + b) not in m and pt(i + a, r + b, K)
    for (i, r), ch in m.items(): pt(i, r, (116, 22, 36) if talk and rows is HER and r in (8, 9) and 3 < i < 8 else c[ch])
def lock(p, x, y, ln, up, b, c, t, i):
    a, d = [], []
    for q in range(9): u = q / 8; X = x - ln * u; Y = y - up * u ** .7 + 1.5 * u * sin(tau * (t * 2 - u * .5 - i * .21)); h = b * (1 - u) ** .8 + .1; a.append((X, Y - h)); d.append((X, Y + h))
    p.p(a + d[::-1], c)
def star_lady(im, x, y, t, a=(-.3, .3), l=(-.2, .2), talk=False, light=False, big=1.0, front=(0, 1)):   # her: feet at y, 20 high, head 12 wide; a / l = arms and legs, 0 = down, + = to the right
    p = Pen(); cape(p, x + 1, y - 7.4, 10.5 * big, 1.5, 3.4, 9.5 * big, t, 4); lock(p, x - 1, y - 12.5, 9.6, 1, 2.4, HD, t, 0); put(im, p); p = Pen()
    def arm(i):
        sx = -1 if i == 0 else 1; q = a[i]; X, Y = x + sx * 3, y - 7.8; at = lambda v: (X + sin(q) * v, Y + cos(q) * v); r = Pen(); r.l([at(0), at(1.6)], STR if i == 0 else mix(STR, K, .2), 2.5); r.l([at(1.6), at(4)], NAVY, 2.3); r.l([at(2.9), at(4.1)], GOLD, 2.7); r.o(*at(5.4), 1.55, SKIN); put(im, r)
    for i in (1, 0): X = x - 1.5 + 3 * i; q = l[i]; e = (X + sin(q) * 3.4, y - 4 + cos(q) * 2.8); p.l([(X, y - 4), e], NAVY if i == 0 else ND, 2.6); p.r(e[0] - 1.5, e[1] - .2, e[0] + 1.8, e[1] + 1.4, STR, .4)
    p.r(x - 3.2, y - 9.4, x + 3.4, y - 6.2, WH); [p.r(x + v, y - 9.4, x + v + 1.1, y - 6.2, STR) for v in (-2.7, -.4, 1.9)]; p.r(x - 3.2, y - 6.4, x + 3.4, y - 3.8, GOLD); p.r(x + 1.9, y - 6.4, x + 3.4, y - 3.8, GD); put(im, p)
    [arm(i) for i in (0, 1) if i not in front]
    def top(line): q = Pen(); lock(q, x + 1, y - 19, 9.4, 1.4, 1.7, HAIR, t, 1); lock(q, x + 5, y - 19.4, 7.5, 3, 1.5, mix(HAIR, W, .4), t, 2); put(im, q, line)
    top(True); px(im, HER, x - 6, y - 20, {"R": (206, 170, 255), "r": (150, 110, 230), "W": W, "B": W} if light else None, talk)
    top(False); p = Pen(); p.p([(x - 5, y - 10.6), (x - 3, y - 9), (x + 3.4, y - 9), (x + 5.4, y - 10.6), (x + 4.4, y - 7.8), (x - 4, y - 7.8)], NAVY); put(im, p); d = ImageDraw.Draw(im); [d.point((round(x + v), round(y - 9)), fill=W) for v in (-3, 0, 3)]; [arm(i) for i in (0, 1) if i in front]
def zombie(im, x, y, a=(1.3, 1.5), l=(-.2, .2), rot=0, dx=0, dy=0, sq=1):
    z = Image.new("RGBA", (32, 32)); p = Pen()
    for i in (1, 0): X = x - 1.4 + 2.8 * i; p.l([(X, y - 3.4), (X + sin(l[i]) * 3, y - 1 + .3 * cos(l[i]))], (58, 50, 110), 2.4)
    p.r(x - 3, y - 8.6, x + 3, y - 3, (40, 140, 150)); p.l([(x + 2.6, y - 7.6), (x + 2.6 - sin(a[1]) * 4.4, y - 7.6 + cos(a[1]) * 4.4)], (78, 130, 70), 2); put(z, p); px(z, ZOM, x - 5, y - 17); p = Pen(); p.l([(x - 2.6, y - 7.4), (x - 2.6 - sin(a[0]) * 4.4, y - 7.4 + cos(a[0]) * 4.4)], (112, 178, 92), 2.1); put(z, p)
    big = z.resize((128, 128), 0)
    if sq != 1: h = max(1, int(128 * sq)); q = Image.new("RGBA", (128, 128)); q.paste(big.resize((128, h), 0), (0, int(y * 4 - y * 4 * sq))); big = q
    if rot or dx or dy: big = big.rotate(rot, Image.NEAREST, center=(x * 4, (y - 9) * 4), translate=(int(dx * 4), int(dy * 4)))
    im.alpha_composite(big.resize((32, 32), Image.NEAREST) if sq == 1 and not rot else (lambda b: b)(big.resize((32, 32), Image.BOX)))
def fire(p, x, y, r, col, t, dr=0):
    if dr: [p.o(x + dr * i * r * .55, y + .6 * sin(tau * t * 3 + i), r * (1 - .23 * i), mix(col, K, .17 * i)) for i in (3, 2, 1)]
    p.ball(x, y, r, col)
def ringglow(e, x, y, r, c, w=1): e.ellipse((x - r, y - r, x + r, y + r), outline=c, width=w)
def draw(n, f):
    if n == "new_order": return v3.draw(n, f)
    t = f / F; s = sin(tau * t); co = cos(tau * t); c = VIO if n in LAW else TEAL if n in SMALL else GOLD; im = bg(NAVY if c == GOLD else c); g = Image.new("RGB", (32, 32)); e = ImageDraw.Draw(g); p = Pen(); bob = .5 * sin(tau * t * 2)
    lady = lambda x=10, y=28.6, **k: star_lady(im, x, y, t, **k)
    if n == "themis":                               # the owner's pick: her giant of air stands behind her and punches left, then right
        from themis_options import giant; giant(im, e, f, t, s)
    elif n == "body":                               # she throws a great block up and catches it
        u = t; h = 6.5 * 4 * u * (1 - u); k = max(0, 1 - h / 3); y = 29.4; lady(16, y, a=(-2.35 - .2 * (1 - k), 2.35 + .2 * (1 - k)), l=(-.2 - .5 * k, .2 + .5 * k), talk=h > 3, front=()); Y = 6 - h + 1.4 * k; p.box(6.6, Y - 2, 16.4, 6.6, ST, 2.4); p.r(6.6, Y + .4, 23, Y + 1.8, STR); p.star(14.8, Y + 1.2, 2.6, W)
        if k > .5: e.line((4, 11, 6, 13), fill=(120, 90, 30)); e.line((27, 11, 25, 13), fill=(120, 90, 30))
    elif n == "weapon":                             # she swings once; a golden blade follows and strikes by itself
        a0 = lambda k: 2.75 - 1.35 * ease(k / 4); A1 = a0(f - 1) if f < 10 else 1.4 + 1.35 * ease((f - 10) / 5); lady(10, 28.6, a=(-.4, A1), l=(-.4, .4), talk=2 <= f <= 6, front=(0,))
        def blade(an, c1, c2):
            q = Pen(); X, Y = 13, 20.8; d = (sin(an), cos(an)); nn = (d[1], -d[0]); at = lambda v, w: (X + d[0] * v + nn[0] * w, Y + d[1] * v + nn[1] * w); q.p([at(6, -1.7), at(16.6, -1.7), at(19.6, 0), at(16.6, 1.7), at(6, 1.7)], c1); q.p([at(6, 0), at(19.6, 0), at(16.6, 1.7), at(6, 1.7)], c2); q.l([at(6.4, -3), at(6.4, 3)], GOLD, 1.8); q.o(*at(4.8, 0), 1.6, SKIN); put(im, q)
        if 5 <= f <= 12:
            k = f - 5
            for q in range(5, 0, -1): an = a0(max(0, k - q * .5)); e.line((13 + 8 * sin(an), 20.8 + 8 * cos(an), 13 + 18 * sin(an), 20.8 + 18 * cos(an)), fill=mix((190, 130, 40), K, q / 6), width=2)
            blade(a0(k), (255, 214, 90), GD)
        blade(A1, (232, 240, 255), (140, 160, 210))
    elif n == "giant":                              # a giant of air with her own face throws a huge punch
        u = ease((f - 2) / 4) if f < 10 else 1 - ease((f - 10) / 5); q = Image.new("RGBA", (32, 32)); G4 = {"H": mix(AIR, W, .55), "L": W, "D": AIR, "S": (104, 170, 240), "s": (66, 116, 200), "R": (34, 62, 150), "r": (26, 46, 110), "W": W, "B": W, "M": (34, 62, 150)}
        pn = Pen(); lock(pn, 17, 9, 12, 1, 3, AIR, t, 0); pn.r(8, 19, 29, 29, (52, 96, 184), 3); put(im, pn); hd = Image.new("RGBA", (14, 13)); px(hd, HER, 1, 1, G4); im.alpha_composite(hd.resize((21, 19), 0).crop((0, 0, 21, 19)), (9, 3 + round(.8 * s))); pn = Pen(); lock(pn, 22, 5, 14, 1.6, 2.2, mix(AIR, W, .6), t, 1); put(im, pn)
        X, Y, r = 25 - 3.6 * u, 24.4 - 2.6 * u, 2.8 + 3.9 * u; p.r(X - r, Y - r * .86, X + r, Y + r * .86, (66, 116, 200), r * .3); p.r(X - r, Y - r * .86, X + r * .82, Y + r * .66, mix(AIR, W, .25), r * .3); [p.r(X - r + i * r * .47, Y - r * .92, X - r + i * r * .47 + r * .37, Y + r * .05, W, r * .12) for i in range(4)]; put(im, p); p = Pen(); u > .9 and ringglow(e, X, Y, r + 2, (70, 130, 190), 2)
    elif n == "vacuum":                             # she makes a ball without air; blocks and a zombie's head are pulled in
        lady(9.6, a=(-.5, 1.75 + .1 * s), talk=f % 8 < 5); cx, cy = 21, 14
        for k in range(4):
            for i in range(22): u = i / 21; a = tau * (k / 4 + u * .55 + t); r = 8.4 * (1 - u * .72); p.o(cx + r * cos(a), cy + r * sin(a), .5 + 1.5 * (1 - u), mix((W, AIR)[k % 2], AD, u))
        put(im, p); p = Pen()
        for i in range(3): u = (t + i / 3) % 1; a = tau * (i * .33 + u * 1.2) - .6; r = 12 * (1 - u) ** .7; q = 2 * (1 - u) + .5; r > 3.4 and p.box(cx + r * cos(a) - q, cy + r * sin(a) - q, 2 * q, 2 * q, ((150, 104, 62), (96, 170, 80), STR)[i], q * .5)
        put(im, p); p = Pen(); p.o(cx, cy, 4.8 + .5 * s, W); p.o(cx, cy, 4 + .5 * s, (8, 10, 30)); p.o(cx - 1.2, cy - 1.4, 1.2, (80, 110, 200)); ringglow(e, cx, cy, 6, (40, 70, 120), 2)
    elif n == "bind":                               # she pulls the chain and the zombie is tied up tight
        u = ease((f - 1) / 4) if f < 12 else 1 - ease((f - 12) / 4); sh = (.7 if f % 2 else -.7) if 5 <= f < 12 else 0; zombie(im, 23 - 1.4 * u + sh, 28.6, a=(1.4 * (1 - u), 1.4 * (1 - u)), l=(-.3, .3)); lady(9.4 - .4 * u, a=(.9, 1.5 - .4 * u), l=(-.5 * u - .1, .4)); X = 22 + sh
        def chain(x0, y0, x1, y1, v, m):
            for i in range(m):
                w = i / (m - 1)
                if w <= v: a, b = x0 + (x1 - x0) * w, y0 + (y1 - y0) * w; q = Pen(); q.o(a, b, 1.75 if i % 2 == 0 else 1.1, GOLD if i % 2 == 0 else GD); put(im, q)
        chain(14.4, 20 - u, X - 4, 21, min(1, u * 2), 4); v = max(0, u * 2 - 1); chain(X - 5, 19.6, X + 5, 25, v, 5); chain(X - 5, 25.6, X + 5, 19.6, v, 5); u >= 1 and p.star(X, 22.2, 3, W); u >= 1 and e.ellipse((X - 4, 18, X + 4, 26), fill=(50, 40, 14))
    elif n == "volley":                             # she points, and three rockets bend round and hit the same mark
        lady(9.6, a=(-.4, 1.6), talk=f < 6); hit = max(max(0, 1 - abs(f - 6 - i * 3) / 1.6) for i in range(3)); tx, ty = 24.4 + hit, 19; p.o(tx + 1.2, ty, 3.6, SD, 7.4); [p.o(tx, ty, a, col, b) for a, b, col in ((3.4, 7.4, W), (2.5, 5.4, RED), (1.7, 3.4, W), (.9, 1.5, RED))]; put(im, p); p = Pen()
        for i, (P0, P1) in enumerate((((1, 9), (17, -3)), ((9, 27), (20, 30)), ((4, 3), (27, 1)))):
            u = (f + 2 - i * 3) / 8
            if 0 <= u < 1:
                at = lambda v: ((1 - v) ** 2 * P0[0] + 2 * v * (1 - v) * P1[0] + v * v * 23, (1 - v) ** 2 * P0[1] + 2 * v * (1 - v) * P1[1] + v * v * ty); h, b = at(u), at(max(0, u - .05) if u > 0 else -.05); L = hypot(h[0] - b[0], h[1] - b[1]) or 1; dx, dy = (h[0] - b[0]) / L, (h[1] - b[1]) / L; q = Pen(); B = (h[0] - dx * 5, h[1] - dy * 5); q.p([(B[0] - dx * 4, B[1] - dy * 4), (B[0] - dy * 1.6, B[1] + dx * 1.6), (B[0] + dy * 1.6, B[1] - dx * 1.6)], (255, 170, 50)); q.l([B, h], W, 3.2); q.l([(h[0] - dx, h[1] - dy), (h[0] + dx * 1.2, h[1] + dy * 1.2)], STR, 2.8); q.l([(B[0] - dy * 2, B[1] + dx * 2), (B[0] + dy * 2, B[1] - dx * 2)], NAVY, 1.4); put(im, q); e.line([at(max(0, u - w)) for w in (.45, .35, .25)], fill=(110, 90, 80), width=2)
            if 1 <= u < 1.5: R = 1.5 + (u - 1) * 13; ringglow(e, 23, ty, R, mix((255, 190, 80), K, (u - 1) * 2), 2)
    elif n == "catch":                              # a fire ball stops in front of her hand, turns blue and flies back
        lady(9.6, a=(-.5, 1.6), l=(-.4, .4), talk=5 <= f < 11); u = f / 4; x = 33 - 11 * ease(u) if f <= 4 else 22 if f < 10 else 22 + 13 * ((f - 9) / 6) ** 1.5; k = 0 if f < 5 else min(1, (f - 4) / 4); col = mix((255, 104, 36), (60, 150, 255), k); y = 18.6; r = 5.4 + (.6 * sin(tau * f / 3) if 4 < f < 10 else 0); fire(p, x, y, r, col, t, 1 if f < 4 else -1 if f > 10 else 0); put(im, p); p = Pen(); e.ellipse((x - 5, y - 5, x + 5, y + 5), fill=mix(col, K, .82))
        if 4 < f < 10: p.star(x, y, 3.4, W, tau * (f - 5) / 25); ringglow(e, x, y, 6.5 + (f - 5) * .8, (120, 100, 50))
    elif n == "wall":                               # she lifts her hand, a wall of air blocks shoots up and stops the fire
        up = lambda i: ease((f - 1 - i * .7) / 2.6) * (1 - ease((f - 12.4 + i * .3) / 3)); lady(9, a=(-.4, 1.2 + 1.1 * ease((f - 1) / 3) * (1 - ease((f - 12) / 3))), talk=1 <= f < 6); hk = max(0, 1 - abs(f - 8) / 3)
        for i in range(4): Y = 29 - (i + 1) * 5.7 * up(0); q = Pen(); q.box(17.4 + .6 * hk * -1, 29 - 5.6 * (i + 1) * up(i), 5.4, 5.2, mix(mix(AIR, AD, .45 * (i % 2)), W, .6 * hk), 1.9); up(i) > .03 and put(im, q)
        put(im, p); p = Pen()
        if 4 <= f <= 7: fire(p, 38 - (f - 4) * 4, 15, 4, (255, 104, 36), t, 1)
        if 8 <= f <= 12: u = (f - 8) / 4; [p.o(26 + 6 * u * cos(a), 15 + 11 * u * sin(a) + 4 * u * u, 2 * (1 - u * .6), (255, 150, 60)) for a in (-1.3, -.7, 0, .7, 1.3)]; ringglow(e, 25, 15, 2 + 8 * u, mix((200, 220, 255), K, u), 2)
    elif n == "rebel":                              # a thief's hand grabs her star; it burns red and throws the hand away
        lady(9.4, a=(-.5, 1.7), talk=f >= 7 and f < 13); a = ease(f / 6) if f <= 6 else 1 - ease((f - 7) / 2.5); b = max(0, 1 - abs(f - 8) / 4); sx, sy = 19.4, 17; r = 4.4 + 2.4 * b; col = mix(GOLD, (255, 50, 46), b); p.star(sx, sy, r, col, .15 * s); put(im, p); p = Pen(); e.ellipse((sx - r, sy - r, sx + r, sy + r), fill=(int(16 + 110 * b), int(20 * (1 - b)), 6)); x = 30.5 - 8 * a; y = 17 - (5 * b if f > 7 else 0); h = (150, 104, 200); p.l([(x + 3, y), (37, y + 2)], (70, 46, 104), 6); p.r(x, y - 4.4, x + 6, y + 4.4, (96, 62, 140), 1.6); p.r(x, y - 4.4, x + 5.6, y + 3.2, h, 1.6); op = f > 7; [p.l([(x + 1, y - 3.2 + i * 2.2), (x - 3 - op, y - 4.4 + i * 2.8 + (i - 1.5) * op)], h if i % 2 else mix(h, W, .25), 1.7) for i in range(4)]
        if f >= 7: u = (f - 7) / 7; [e.line((sx + cos(q) * (5 + 9 * u), sy + sin(q) * (5 + 9 * u), sx + cos(q) * (9 + 10 * u), sy + sin(q) * (9 + 10 * u)), fill=mix((240, 60, 50), K, u), width=2) for q in [tau * i / 8 for i in range(8)]]
    elif n == "hazard":                             # fire everywhere, and she stands calm in a ball of air
        for i, (x, h) in enumerate(((5, 17), (10.4, 23), (16, 26), (21.6, 23), (27, 17))): flame(p, x, 30, h + 3.5 * sin(tau * (t * 2 + i * .37)), 4, t * 2 + i * .3)
        put(im, p); p = Pen(); R = 10.6 + .5 * s; p.o(16, 18, R, W); p.o(16, 18, R - 1.3, (26, 60, 116)); put(im, p); lady(16.6, 29.6 + bob, a=(-.35, .35), l=(-.1, .1), big=.62); p = Pen(); [flame(p, x, 31, 7 + 2.6 * sin(tau * (t * 2 + i * .29)), 3, t * 2 + i * .4) for i, x in enumerate((5, 10, 22.4, 27))]; put(im, p); p = Pen(); a = int(360 * t); e.arc((5, 7, 27, 29), a, a + 90, fill=(170, 200, 210), width=2)
    elif n == "footing":                            # she runs up in the sky, blocks of air pop up under each step
        for x, y, w in ((7, 6, 6), (22, 9, 5), (14, 13, 4)): X = 2 + (x - f * 26 / 16 * 1) % 26; p.r(X, y, X + w, y + 1.6, (150, 206, 226), .7)
        put(im, p, False); p = Pen()
        for i in range(4): X = 31 - ((i * 10 + f * 10 / 8) % 40); up = ease((29 - X) / 7); dn = ease((X + 1) / 6); p.box(X - 4.2, 25.8 + 6 * (1 - up) + 7 * (1 - dn), 8.4, 4, mix(AD, ICE, .35 + .5 * up * dn), 1.8)
        put(im, p); p = Pen(); q = sin(tau * t * 2); lady(16.4, 25.8 - 1.6 * abs(cos(tau * t * 2)), a=(1.1 * q, -1.1 * q), l=(-1.05 * q, 1.05 * q))
    elif n == "slick":                              # she makes the ground ice; the zombie's feet fly up and it lands flat
        p.p([(4, 26.4), (28, 26.4), (28, 29), (4, 29)], ICE); p.r(4, 28, 28, 29, (90, 170, 220)); X = 4 + (f * 1.5) % 22; p.r(X, 26.8, X + 3, 27.4, W); put(im, p, False); p = Pen(); lady(9, 27.4, a=(-.4, 1 + .5 * ease(f / 3)), talk=f < 5); k = ease((f - 3) / 5) if f < 13 else 1 - ease((f - 13) / 3); wob = sin(f * 1.7) * (1 - k); j = 5.5 * sin(pi * min(1, max(0, (f - 3) / 5))); zombie(im, 23, 27.4, a=(1.4 + wob, 1.4 - wob + 1.2 * k), l=(.5 * wob - .9 * k, -.5 * wob + .9 * k), rot=88 * k * -1, dx=.4 * wob - 2.4 * k, dy=3 * k - j)
        if 8 <= f <= 11: u = (f - 8) / 3; [e.line((x0 + sx * 3 * u, 25, x0 + sx * (2 + 4 * u), 22 - 2 * u), fill=mix((150, 220, 240), K, u), width=2) for x0, sx in ((17, -1), (27, 1))]
    elif n == "shove":                              # rings of hard air burst from her palm and throw the zombie away
        u = ease((f - 4) / 7) if f >= 4 else 0; lady(9 - (1 if 2 <= f <= 5 else 0), a=(-.8, 1.0 + .6 * ease((f - 1) / 2)), l=(-.6, .5), talk=2 <= f < 8); back = ease((f - 13) / 3)
        zombie(im, 23.4, 28.6, a=(1.4 - 3 * u, 1.4 - 3 * u) if f < 13 else (1.4, 1.4), rot=-200 * u if f < 13 else 0, dx=(10 * u) if f < 13 else 10 * (1 - back), dy=-14 * u if f < 13 else 0)
        for i in range(3):
            v = (f - 1.5 - i * 1.6) / 6.5
            if 0 < v < 1: X = 15 + 13 * v; R = 2.6 + 8.4 * v; q = Pen(); q.o(X, 19, R * .5, mix(W, TEAL, v), R); wd = 2.1 * (1 - .45 * v); ImageDraw.Draw(q.im).ellipse(((X - R * .5 + wd) * Z, (19 - R + wd) * Z, (X + R * .5 - wd * .4) * Z, (19 + R - wd) * Z), fill=(0, 0, 0, 0)); put(im, q)
    elif n == "heal_cut":                           # she cuts the great heart; the halves slide apart and close again
        o = ease((f - 5) / 3) if f < 12 else 1 - ease((f - 12) / 4); b = 1 + .1 * max(0, sin(tau * f / 4)) if f < 4 else 1; q = Pen(); hx, hy = 20.6, 14.4
        for dx, cc in ((1, (128, 18, 46)), (0, (236, 46, 74))): q.o(hx - 3.5 + dx, hy - 2 + dx * .6, 4.4 * b, cc); q.o(hx + 3.5 + dx, hy - 2 + dx * .6, 4.4 * b, cc); q.p([(hx - 7.5 * b + dx, hy - .3), (hx + 7.5 * b + dx, hy - .3), (hx + dx, hy + 9 * b)], cc)
        q.o(hx - 4.4, hy - 3.4, 1.7, (255, 190, 194)); L = Image.new("L", q.im.size); ImageDraw.Draw(L).polygon([(0, 0), ((hx + 7) * Z, 0), ((hx - 8) * Z, 30 * Z), (0, 32 * Z)], fill=255); o <= .02 and put(im, q)
        for m, sx in () if o <= .02 else ((L, -1), (ImageChops.invert(L), 1)): h = Pen(); h.im = Image.composite(q.im, Image.new("RGBA", q.im.size), m).transform(q.im.size, Image.AFFINE, (1, 0, -sx * 2.2 * o * Z, 0, 1, -sx * 1.6 * o * Z)); put(im, h)
        lady(8.6, a=(-.5, 2.7 - 2 * ease((f - 1) / 4) if f < 11 else .7 + 2 * ease((f - 11) / 4)), l=(-.4, .5), talk=2 <= f < 8)
        if 3 <= f <= 6: u = (f - 2) / 3; X = lambda v: (29 - 17 * v, 3 + 25 * v); q = Pen(); q.l([X(max(0, u - .7)), X(min(1, u))], W, 2); put(im, q, False); e.line(X(max(0, u - .7)) + X(min(1, u)), fill=(60, 150, 150), width=2)
        if o > .5: [e.rectangle((hx + (i - 1.5) * 3, 19 + (f * 1.4 + i * 3) % 8, hx + (i - 1.5) * 3 + 1, 20 + (f * 1.4 + i * 3) % 8), fill=(220, 50, 74)) for i in range(4)]
    elif n == "world":                              # she stands on top of the turning world and a great ban sign slams onto it
        R0, gx, gy = 13.4, 16, 34; q = Pen(); q.o(gx, gy, R0, (20, 48, 120)); q.o(gx - .5, gy + .6, R0 - 1, (46, 110, 216)); m = Image.new("L", q.im.size); ImageDraw.Draw(m).ellipse([v * Z for v in (gx - R0 + .6, gy - R0 + .6, gx + R0 - .6, gy + R0 - .6)], fill=255); land = Pen()
        for lon, lat, w, h in ((0, -7, 4.4, 2.4), (1.1, -10, 3.4, 1.8), (2.1, -5, 5, 3), (3.3, -9, 4, 2.2), (4.3, -5.6, 4, 2.6), (5.3, -9.4, 3.6, 2)): a = lon + tau * t; z = cos(a); R = (R0 ** 2 - lat * lat) ** .5; z > -.1 and land.o(gx + R * sin(a), gy + lat, max(.3, w * max(.12, z)), (84, 200, 100), h)
        q.im.paste(land.im, (0, 0), ImageChops.multiply(m, land.im.split()[3])); put(im, q); k = ease((f - 4) / 3) if f < 13 else 1 - ease((f - 13) / 3); lady(16, 22.6 + .5 * (4 <= f < 7), a=(-1.2 - 1.2 * k, 1.2 + 1.2 * k), l=(-.35, .35), talk=3 <= f < 9)
        if k > .04: yb = 24.6 - 12 * (1 - k); q = Pen(); r = 5.6; q.o(16.4, yb + .5, r + .3, RD); q.o(16, yb, r, (255, 60, 66)); q.o(16, yb, r - 1.7, W); q.l([(16 - 3.2, yb - 3.2), (16 + 3.2, yb + 3.2)], (255, 60, 66), 1.9); q.im.putalpha(q.im.split()[3].point(lambda v: v if k > .3 else 0)); put(im, q); 6 <= f <= 9 and ringglow(e, 16, 24, 6 + (f - 6) * 2.2, mix((200, 120, 255), K, (f - 6) / 4), 2)
    elif n == "gravity":                            # she swings her arm down and a huge weight flattens the zombie
        dn = ease((f - 1) / 4) if f < 11 else 1 - ease((f - 11) / 4); y = -6 + 28.4 * ((f - 1) / 4) ** 2 if 1 <= f <= 5 else -6 if f < 1 else 22.4 if f < 11 else 22.4 - 28.4 * ease((f - 10) / 5.4); sq = 1 - .72 * max(0, min(1, (y - 9) / 13.4)); jl = 1 if f == 5 else 0; p.r(4, 28.2, 28, 29, (150, 126, 220)); put(im, p, False); p = Pen(); zombie(im, 22.4, 28.4, sq=sq); lady(8.8, 28.4 - jl, a=(-.4, 2.8 - 2 * dn), l=(-.3, .3), talk=2 <= f < 8); p.box(16, y - 11, 11, 10.2, (118, 86, 206), 2.2); p.r(16, y - 3, 27, y - .8, (84, 58, 160)); p.star(21.4, y - 6.4, 3.7, W); p.r(19.6, y - 14.6, 23.6, y - 12.6, GOLD, .6)
        if 5 <= f <= 9: u = (f - 5) / 4; ringglow(e, 21.5, 28, 5 + 9 * u, mix((190, 140, 255), K, u), 2)
    elif n == "sanctuary":                          # she spreads her arms, the dome shuts over her friends and shots bounce off
        o2 = {"A": (74, 48, 34), "a": (50, 32, 24), "S": (180, 124, 86), "s": (130, 88, 62), "M": (110, 60, 50)}; o3 = {"A": (190, 90, 44), "a": (130, 60, 30)}; hop = lambda i: round(1.2 * max(0, sin(tau * (t * 2 + i * .5))))
        lady(16, 29.6, a=(-2.3 - .25 * s, 2.3 + .25 * s), l=(-.2, .2), big=.7, front=())
        for x, o, col, i in ((4, o2, (46, 150, 96), 0), (20, o3, (224, 122, 44), 1)): q = Pen(); q.r(x + 1.2, 25 - hop(i), x + 6.4, 29.6, col, .5); put(im, q); px(im, FR, x, 19 - hop(i), {"A": o["A"], "a": o["a"], **{k: v for k, v in o.items() if k in "SsM"}})
        q = Pen(); q.o(16, 27.6, 13.4, VIO, 22.4); q.o(15.6, 28.2, 12.6, mix(VIO, W, .6), 21.6); h = ImageDraw.Draw(q.im); h.ellipse([v * Z for v in (4.3, 7.1, 27.7, 48)], fill=(0, 0, 0, 0)); h.rectangle((0, 28.4 * Z, 32 * Z, 32 * Z), fill=(0, 0, 0, 0)); put(im, q)
        for i, (vx, x0) in enumerate(((1, 9), (-1, 23))):
            u = ((f + i * 8) % F) / 4.5; X, Y = (x0 - vx * 8 * (1 - u), 9 - 10 * (1 - u)) if u <= 1 else (x0 - vx * 6.4 * (u - 1), 9 - 9 * (u - 1) + 5 * (u - 1) ** 2); q = Pen(); u < 2 and q.ball(X, Y, 2.8, (255, 104, 50)); put(im, q); 1 <= u < 1.7 and ringglow(e, x0, 9, 2.5 + (u - 1) * 9, mix((230, 190, 255), K, (u - 1) / .7), 2)
    else:                                           # refuse: she bats a poison skull away with a round star shield
        sw = ease((f - 3) / 3) if f < 10 else 1 - ease((f - 10) / 5); lady(9, a=(-.5, 1.2 + .5 * sw), l=(-.4, .4), talk=5 <= f < 11); X0 = 16.6 + 2.6 * sw; r = 6.6; wd = r * (.6 + .4 * sw); sh = lambda k, dx: [(X0 + dx + wd * k * a, 19 + r * k * b) for a, b in ((-1, -.95), (0, -1.12), (1, -.95), (.94, .2), (.55, .85), (0, 1.25), (-.55, .85), (-.94, .2))]; p.p(sh(1, 1), GD); p.p(sh(1, 0), GOLD); p.p(sh(.78, 0), (128, 80, 220)); p.star(X0, 18.6, 3.5, W, 0, wd / r); put(im, p); p = Pen()
        X, Y = (34 - 9.6 * (f / 5), 3 + 11 * (f / 5)) if f <= 5 else (24.4 + 9 * ((f - 5) / 9), 14 - 17 * ((f - 5) / 9) + 6 * ((f - 5) / 9) ** 2); sk = ["..GGGGG..", ".GGGGGGG.", "GGGGGGGGg", "GKKGGKKGg", "GKKGGKKGg", "GGGKKGGGg", ".GGGGGGg.", ".GKGKGKg.", "..G.G.G.."]; q = Image.new("RGBA", (32, 32)); px(q, sk, 11, 11, {"G": (140, 240, 90), "g": (84, 160, 56)}); q = q.resize((128, 128), 0).rotate(0 if f <= 5 else -38 * (f - 5), Image.NEAREST, center=(62, 62), translate=(int((X - 15.5) * 4), int((Y - 15.5) * 4))).resize((32, 32), Image.BOX); f < 15 and im.alpha_composite(q); 5 <= f <= 8 and ringglow(e, 23, 15, 3 + (f - 5) * 2.6, mix((220, 190, 255), K, (f - 5) / 4), 2)
    put(im, p); im = glow(im, g); frame(im, c, f, n == "themis"); return im.convert("RGB")
if __name__ == "__main__":
    OUT = sys.argv[1]; os.makedirs(OUT + "/icons", exist_ok=True); A = {n: [draw(n, f) for f in range(F)] for n, _ in N}
    for n, _ in N:
        st = Image.new("RGB", (32, 32 * F)); [st.paste(A[n][f], (0, 32 * f)) for f in range(F)]; st.save(f"{OUT}/icons/{n}_strip.png"); gif([a.resize((256, 256), 0) for a in A[n]], f"{OUT}/icons/{n}.gif")
        far = max(sum(1 for a, b in zip(A[n][0].get_flattened_data(), A[n][f].get_flattened_data()) if sum(abs(x - y) for x, y in zip(a, b)) > 60) for f in range(F)) / 1024; print(f"{n}: {far:.0%}", end="  "); assert far > .12, n + " hardly moves"
    for part, L in (("a", N[1:10]), ("b", N[10:])):
        chk = Image.new("RGB", (8 * 128, len(L) * 128)); [chk.paste(A[n][c * 2].resize((128, 128), 0), (c * 128, r * 128)) for r, (n, _) in enumerate(L) for c in range(8)]; chk.save(f"{sys.argv[2]}_{part}.png")
    fs = []
    for f in range(F):
        s = Image.new("RGB", (1080, 850), (16, 19, 34)); d = ImageDraw.Draw(s)
        for i, (n, tx) in enumerate(N): x, y = 14 + i % 5 * 212, 18 + i // 5 * 208; s.paste(A[n][f].resize((160, 160), 0), (x, y)); s.paste(A[n][f], (x + 166, y + 128)); d.text((x + 80, y + 179), tx, font=font(16), fill=W, anchor="mm")
        fs.append(s)
    gif(fs, OUT + "/1_all_icons.gif")

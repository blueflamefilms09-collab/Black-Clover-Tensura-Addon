"""Three ideas for the Themis icon, pictures only. usage: python themis_options.py <out dir> <check.png>"""
from icons4 import *
import icons4 as v4
GI = {"H": (176, 214, 255), "L": W, "D": (110, 150, 240), "S": (112, 120, 236), "s": (72, 70, 180), "R": (52, 34, 140), "r": (38, 24, 104), "W": W, "B": W, "M": (52, 34, 140)}
def bust(im, x, y, t, talk=False, pal=None, cloth=True):   # her head and collar, x = middle, y = chin
    p = Pen(); cape(p, x + 1, y + 3, 12, .5, 4, 10, t, 4); lock(p, x - 1, y - 5, 9.6, 1, 2.4, HD, t, 0); cloth and put(im, p); px(im, HER, x - 6, y - 11, pal, talk); p = Pen(); h = (pal or {}).get("H", HAIR); lock(p, x + 1, y - 10, 9.4, 1.4, 1.7, h, t, 1); lock(p, x + 5, y - 10.4, 7.5, 3, 1.5, mix(h, W, .4), t, 2); put(im, p); p = Pen()
    if cloth: p.p([(x - 7, y - .6), (x - 4, y + 1.4), (x + 4, y + 1.4), (x + 7, y - .6), (x + 8, y + 7), (x - 8, y + 7)], NAVY); put(im, p); d = ImageDraw.Draw(im); [d.point((round(x + a), round(y + 3 + b)), fill=W) for c in (-4, 0, 4) for a, b in ((c, 0), (c - 1, 0), (c + 1, 0), (c, -1), (c, 1))]
def giant(im, e, f, t, s):                          # her giant of air stands behind her and punches left, right
    p = Pen(); p.r(4, 15, 28, 30, (62, 58, 170), 4); lock(p, 12, 9, 10, 1, 3, GI["D"], t, 0); put(im, p); hd = Image.new("RGBA", (14, 13)); px(hd, HER, 1, 1, GI); im.alpha_composite(hd.resize((22, 18), 0), (5, 3 + round(.7 * s))); p = Pen(); lock(p, 18, 5.5, 13, 1.4, 2, GI["H"], t, 1); lock(p, 24, 5, 10, 2, 1.7, W, t, 2); put(im, p)
    p = Pen(); d = ImageDraw.Draw(im); y = 13 + round(.7 * s); [(d.rectangle((x, y, x + 2, y + 1), fill=W), e.rectangle((x, y, x + 2, y + 1), fill=(60, 80, 130))) for x in (9, 18)]
    bust(im, 16, 28.4 + .4 * s, t, talk=False)
    for i, X0 in ((0, 6.5), (1, 25.5)):
        k = (f - 8 * i) % F; u = ease(k / 3) if k < 4 else 1 - ease((k - 5) / 4); r = 2.8 + 2.6 * u; X, Y = X0 + (1.2 if i == 0 else -1.2) * u, 21 + 2.4 * u; p = Pen(); p.r(X - r, Y - r * .9, X + r, Y + r * .9, GI["S"], r * .35); [p.r(X - r + j * r * .5, Y - r, X - r + j * r * .5 + r * .4, Y, mix(GI["H"], W, .5 * u), r * .15) for j in range(4)]; put(im, p); 3 <= k <= 5 and ringglow(e, X, Y, r + 1 + (k - 3), (90, 90, 190), 2)
def laser(im, e, f, t, s):                          # she holds the great beam in her bare hand and swings it
    u = ease(f / 5) if f < 6 else 1 if f < 8 else 1 - ease((f - 8) / 7); an = 2.75 - 1.5 * u; X, Y = 13 + 5.4 * sin(an), 20.8 + 5.4 * cos(an); star_lady(im, 10, 28.6, t, a=(-.7, an), l=(-.5, .5), talk=f < 7, front=(0,)); d = (sin(an), cos(an))
    if 1 <= f <= 7: [e.line((13, 20.8, 13 + 28 * sin(an + j * .13), 20.8 + 28 * cos(an + j * .13)), fill=mix((90, 40, 160), K, j / 5), width=3) for j in (4, 3, 2, 1)]
    for w, c in ((7.4, (120, 60, 230)), (5.2, (196, 150, 255)), (2.8 + .7 * sin(f * 2.4), W)): p = Pen(); p.l([(X + d[0], Y + d[1]), (X + 34 * d[0], Y + 34 * d[1])], c, w); put(im, p, w > 7)
    for j in range(4): v = (t * 3 + j / 4) % 1; q = (X + d[0] * 26 * v, Y + d[1] * 26 * v); sd = 3.6 if j % 2 else -3.6; e.rectangle((q[0] + d[1] * sd, q[1] - d[0] * sd, q[0] + d[1] * sd + 1, q[1] - d[0] * sd + 1), fill=(190, 150, 255))
    p = Pen(); p.o(X, Y, 2.1, SKIN); put(im, p); ringglow(e, X, Y, 4 + (f % 4), mix((70, 44, 110), K, (f % 4) / 4), 1)
def revolt(im, e, f, t, s):                         # her power itself, made of light, bursts out and breaks the dark hands that grab it
    u = f / 8 if f < 8 else 0; b = max(0, 1 - abs(f - 8.5) / 3.5); p = Pen()
    for i in range(10): a = tau * (i / 10 + t / 10); w = .09 + .1 * b; L = 15 + 4 * b; p.p([(16, 16), (16 + L * cos(a - w), 16 + L * sin(a - w)), (16 + (L + 4) * cos(a), 16 + (L + 4) * sin(a)), (16 + L * cos(a + w), 16 + L * sin(a + w))], mix((255, 190, 70), K, .66 - .3 * b))
    put(im, p, False); PG = {"H": mix(GOLD, W, .2 + .3 * b), "L": W, "D": (255, 176, 60), "S": mix((255, 226, 176), W, .4 * b), "s": (246, 204, 130), "R": (190, 26, 48), "r": (140, 20, 40), "W": W, "B": W, "M": (190, 60, 60)}
    bust(im, 16, 20 + .5 * s, t, talk=6 <= f <= 12, pal=PG)
    for i, (a, ph) in enumerate(((2.55, 0), (.6, 0), (3.7, .5), (-.55, .5))):   # four hands
        k = ease(f / 6) if f < 7 else 1 - ease((f - 7) / 2.2) if f < 11 else 0; k = k * (1 if f < 11 else 0); R = 22 - 9 * k; X, Y = 16 + R * cos(a), 16 + R * .95 * sin(a); dx, dy = -cos(a), -sin(a); q = Pen(); c = (150, 96, 176); q.l([(X - dx * 12, Y - dy * 12), (X, Y)], (96, 56, 124), 4.4); q.o(X, Y, 3.2, c)
        for j in (-1, 0, 1): v = j * (.5 if f < 7 else .8); fx, fy = dx * cos(v) - dy * sin(v), dx * sin(v) + dy * cos(v); q.l([(X + fx * 1.8, Y + fy * 1.8), (X + fx * 5, Y + fy * 5)], mix(c, W, .25), 1.7)
        k > .03 and put(im, q)
    if 8 <= f <= 14:
        v = (f - 7) / 7.5; [v3.pixstar(im, 16 + 17 * v * cos(a), 15 + 15 * v * sin(a), c, v3.STAR7 if v < .7 else v3.STAR5) for a, c in ((-2.5, W), (-.65, GOLD), (.55, W), (2.6, GOLD)) if v > .45]
        f <= 11 and ringglow(e, 16, 16, 8 + (f - 8) * 3, mix((120, 84, 30), K, (f - 8) / 4), 1)
OPT = (("a_giant", giant, "A  Her air giant"), ("b_laser", laser, "B  Holding the laser"), ("c_revolt", revolt, "C  Her power fights back"))
def render(fn, f):
    t = f / F; im = bg(VIO); g = Image.new("RGB", (32, 32)); fn(im, ImageDraw.Draw(g), f, t, sin(tau * t)); im = glow(im, g); frame(im, VIO, f, True); return im.convert("RGB")
if __name__ == "__main__":
    O, chk = sys.argv[1:]; A = {n: [render(fn, f) for f in range(F)] for n, fn, _ in OPT}; c = Image.new("RGB", (1280, 960))
    for r, (n, _, tx) in enumerate(OPT):
        st = Image.new("RGB", (32, 512)); [st.paste(A[n][f], (0, 32 * f)) for f in range(F)]; st.save(f"{O}/{n}_strip.png"); [c.paste(A[n][f].resize((160, 160), 0), (f % 8 * 160, r * 320 + f // 8 * 160)) for f in range(F)]
        lum = [sum(a.convert("L").get_flattened_data()) / 1024 for a in A[n]]; print(n, "biggest brightness step %.1f/255" % max(abs(lum[i] - lum[i - 1]) for i in range(F)))
    c.save(chk); fs = []
    for f in range(F):
        s = Image.new("RGB", (1000, 390), (16, 19, 34)); d = ImageDraw.Draw(s)
        for i, (n, _, tx) in enumerate(OPT): x = 20 + i * 328; s.paste(A[n][f].resize((256, 256), 0), (x, 24)); s.paste(A[n][f], (x + 264, 248)); d.text((x + 128, 320), tx, font=font(17), fill=W, anchor="mm")
        fs.append(s)
    gif(fs, O + "/themis_three_ideas.gif")

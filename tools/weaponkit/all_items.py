"""Big redesign, part 4: things held in the hand, monster cores, boss trophies. PREVIEW ONLY."""
from arms import *
from all_poles import two
from all_swords import twin
R = {}
def add(**k): R.update(k)
def it(seed, L=100):
    def d(f):
        def g(): w = Weapon(seed); r = f(w); return w, r or L
        R[f.__name__] = g; return g
    return d
def plaque(w, y0, y1, wx, d, c, lore=None, seed=1, glow=False, cx=0, ch=1): box(w, y0, y1, wx, d, c, lore, seed, cx, ch, glow)
def bail(w, y, c=GOLDC, r=6): ring(w, 0, y + r, r, c, 1.6, None, 2.4)
def loopchain(w, y, c, wd=26, h=34, link=5): chain(w, [(0, y), (-wd * .8, y + h * .3), (-wd, y + h * .7), (-wd * .4, y + h), (wd * .4, y + h), (wd, y + h * .7), (wd * .8, y + h * .3), (0, y)], c, link)

# ---------------------------------------------------------------- cores: the rank decides the frame, the kind decides the shell
RANK = {"e": ("9A9688", "D8D4C4", "dot"), "d": ("E0CDA8", "FFF4D8", "dot"), "c": ("4AB4E8", "D8F6FF", "drop"), "b": ("2050E0", "8FC8FF", "wave"), "a": ("E8501A", "FFD060", "flame"), "aa": ("5A20C0", "C89AFF", "moon"), "s": ("E8A020", "FFF4A0", "sun"), "ss": ("B00C1C", "FF6A7A", "skull")}
SURF = {"e": ("5E5A50", "8E8A7C", "A8A494", "C8C4B4"), "d": ("B49A74", "D8C4A0", "EADCBC", "FFF6E0"), "c": ("1E7AB8", "3AA8E0", "6CD0F8", "D0F6FF"), "b": ("0A2A90", "1448D0", "2E80F0", "8FD8FF"), "a": ("8A1A08", "D83A0C", "FF8A18", "FFE870"),
        "aa": ("1A0A58", "3A149A", "6A2AE0", "C89AFF"), "s": ("9A5A0C", "D88A14", "F8BC30", "FFF4A0"), "ss": ("2E0208", "6A0612", "B80E20", "FF5A6A")}
CRACK = ([(-19, 6), (-10, 12), (-3, 5), (4, 9)], [(-3, 5), (-5, -6), (3, -13)], [(6, 17), (12, 8), (19, 6)], [(3, -13), (12, -10), (15, -3)])
def core(rank, kind):
    i = list(RANK).index(rank); c, g, m = RANK[rank]
    def f():
        w = Weapon(140 + i); T = 40; magma(w, T, 21, SURF[rank], 11 + i * 3 + len(kind), 230 if i > 1 else 0)
        n = 1 + i // 2
        if kind == "standard":                                            # clean orb in a thin metal hoop, one more hoop every two ranks
            for k in range(n): a = k * math.pi / n; w.blade([(23 * math.cos(t) * math.cos(a) - 6 * math.sin(t) * math.sin(a), T + 23 * math.cos(t) * math.sin(a) + 6 * math.sin(t) * math.cos(a)) for t in np.linspace(0, 2 * math.pi, 15)], con(1.2), edge="", th=1, seg=16, pal=Cn(lt(c, .4), 1), hamon=0, glow=g, z=(-1) ** k * 14, part="hoop")
        elif kind == "beast":                                             # claws hold it, more claws with the rank; hide between them
            [curve(w, [(x_, T + y) for x_, y in p], 1.5, "1C0E0A", "spindle", None, .8, 6, z=z) for p in CRACK for z in (21, -21)]
            cl = 4 + n
            for k in range(cl): a = 2 * math.pi * k / cl - math.pi / 2; curve(w, [(26 * math.cos(a), T + 26 * math.sin(a)), (22 * math.cos(a + .35), T + 22 * math.sin(a + .35)), (13 * math.cos(a + .6), T + 13 * math.sin(a + .6))], 5, "3A2E2A" if i < 6 else "2A1418", "horn", g, 3, 7, z=17); curve(w, [(20 * math.cos(a), T + 20 * math.sin(a)), (32 * math.cos(a + .15), T + 32 * math.sin(a + .15))], 4, BONE, "horn", None, 3, 3)
        else:                                                             # rune bands of gold round it, a crown of pillars at the high ranks
            [w.band(T + y, 5, 2 * math.sqrt(max(1, 441 - (y + 2.5) ** 2)) + 1, M(GOLDC)) for y in ((-2.5,), (-10, 5), (-13, -2.5, 8))[min(2, n - 1)]]; [two(w, x_, T + (0 if n != 2 else 7.5), "rune", g, 1, 250, 22) for x_ in (-10, 0, 10)]
            for k in range(2 * n): a = math.pi * k / n; blade(w, T + 27 * math.sin(a) - 5, T + 27 * math.sin(a) + 5, 2.6, GOLDC, "spindle", x=27 * math.cos(a), glow=g, seg=4, th=2.6)
        about(w, T, 34, 32, m, g, 2 + i, 1.1, .4); return w, 84
    return f
for r_ in RANK:
    for k_ in ("ancient", "beast", "standard"): R["core_%s_%s" % (r_, k_)] = core(r_, k_)

# ---------------------------------------------------------------- trophies: a small block figure of the boss on its own plinth
Y, Kk, Wh = "FFD040", "1A161E", "F4F0E8"
TRO = {                                                                    # figure rows (top first), colours, letters that glow, spark, plinth
 "amphisbaena": ([".gg...gg.", "geg...geg", "ggg...ggg", ".gg...gg.", "..gg.gg..", "..gg.gg..", "...ggg...", "..ggwgg..", ".gggwggg."], {"g": "3AA8C8", "e": "FFE040", "w": "C8F0F4"}, "e", ("drop", "8FF0FF"), "7A3A30"),
 "ban": ["r.......r", "rr.....rr", "rrr...rrr", "rrrrrrrrr", "reerrreer", ".rrwwwrr.", "..wwkww..", "...www..."], "black_goliath": [".kkkkkkk.", "kkkkkkkkk", "keekkkeek", "kkkkkkkkk", "kkoookkkk", "kkkkkkkkk", "kk.kkk.kk", "kk.kkk.kk"],
 "diane": ["ooooooo..", "oGGGGGo..", "oGGGGGo..", "ooooooo..", "...b.....", "...b.pp..", "...bpppp.", "...b.pp..", "...b....."], "escanor": ["y.y.y.y.y", ".yyyyyyy.", "yyoooooyy", ".yokokoy.", "yyoooooyy", ".yyowoyy.", "y.yyyyy.y", "...y.y..."],
 "fana": ["....y....", "...yo....", "..yoo.y..", ".yoroyo..", ".oorroo..", "ooreerooo", "orrrrrroo", ".orrrrro.", "..oooo..."], "gowther": ["h.......h", "hh.....hh", ".hhpppHh.", "..ppppp..", ".pgpppgp.", "..ppppp..", "...pwp...", "...www..."],
 "heath_grice": ["....i....", ".i..i..i.", "..i.i.i..", "...iWi...", "iiiWWWiii", "...iWi...", "..i.i.i..", ".i..i..i.", "....i...."], "king": [".bb...bb.", ".bbbbbbb.", "bbbbbbbbb", "bkbbbbbkb", "bbbwwwbbb", ".bwwkwwb.", ".bbwwwbb.", "..ggggg.."],
 "lotus_whomalt": ["...ss.s..", "..ssss...", ".s.sSss..", "...sSSss.", "..sSSSSs.", ".ssSkSkSs", "..sSSSSs.", "...sSSs.."], "lucifero": ["k.......k", "kk.....kk", ".kk...kk.", "..kkkkk..", ".kvkkkvk.", ".kkkvkkk.", "..kkvkk..", "k.kkkkk.k", "kkkkkkkkk"],
 "mars": ["....c....", "...cCc...", "c..cCc..c", "Cc.cCc.cC", "cCccCccCc", ".cCcCcCc.", "..cCCCc..", ".ggggggg."], "meliodas": ["..r......", ".rrr..rr.", "rkrrr..rr", "rrrrr...r", "..rrrr.rr", "...rrrrr.", ".rr.rrr..", "rr...rr..", ".rrrrr..."],
 "merlin": [".pppppp..", "ppVVVVpp.", "pVVWVVVp.", "pVWVVVVp.", "pVVVVVVp.", "ppVVVVpp.", ".pppppp..", "..gggg...", ".gggggg.."], "minotaur": ["w.......w", "ww.....ww", ".wwbbbww.", "..bbbbb..", ".brbbbrb.", ".bbbbbbb.", "..bnnnb..", "...nyn...", "...bbb..."],
 "morris_libardirt": ["..yyyyy..", ".ywwwwwy.", "ywwkkkwwy", "ywkkrkkwy", "ywwkkkwwy", ".ywwwwwy.", "..yyyyy..", "...n.n...", "..n...n.."], "patolli": ["w.......w", "ww..y..ww", "www.y.www", ".wwyyyww.", "yyyyWyyyy", ".wwyyyww.", "www.y.www", "ww..y..ww", "w.......w"],
 "rades_spirito": ["...bbb...", "..bbbbb..", ".bbkkkbb.", ".bkwkwkb.", ".bkkkkkb.", "bbbkkkbbb", "bb.bbb.bb", "...bbb...", "..b...b.."], "revchi_salik": ["ss.......", "s.ss.....", "ss.ss....", "..ss.ss..", "...ss.s..", ".....sss.", "....ss.ss", ".....ss.s", ".......ss"],
 "rhya": ["..WWWWW..", ".WpppppW.", "WpWWWWWpW", "WpWkpkWpW", "WpWWWWWpW", ".WpppppW.", "..WWWWW..", "...ggg...", "..ggggg.."], "udaeus": [".wwwwwww.", "wwwwwwwww", "wkkwwwkkw", "wkvwwwvkw", "wwwwkwwww", ".wwwwwww.", "..w.w.w..", "..wwwww.."],
 "vanica": ["....r....", "...rrr...", "...rRr...", "..rRrrr..", ".rRrrrrr.", ".rRrrrrr.", ".rrrrrrr.", "..rrrrr..", "k.kkkkk.k"], "vetto": ["o.......o", "oo.ooo.oo", ".ooooooo.", ".okoooko.", ".oooeooo.", ".oowwwoo.", "..wkkkw..", "..kwkwk..", "...www..."]}
TC = {"ban": ({"r": "C8302A", "e": "FF5AA0", "w": Wh, "k": Kk}, "e", ("spark", "8FFFA8"), "2E6A3A"), "black_goliath": ({"k": "2A2630", "e": "FF6A20", "o": "FF8A30"}, "eo", ("flame", "FF8A30"), "5A3A28"), "diane": ({"o": "8A94A8", "G": "E8A020", "b": "7A4A28", "p": "FF9AB8"}, "G", ("star", "FFD060"), "8A6A2A"),
 "escanor": ({"y": "FFC020", "o": "FFE070", "k": "7A3A10", "w": Wh}, "y", ("sun", "FFE060"), "A8781E"), "fana": ({"y": "FFE060", "o": "FF8A20", "r": "E03A18", "e": "FFFFFF"}, "yoe", ("flame", "FF7A20"), "6A2A18"), "gowther": ({"h": "8A6A5A", "H": "8A6A5A", "p": "FF9AD8", "g": "FFE060", "w": Wh}, "g", ("heart", "FFA8E0"), "7A3A6A"),
 "heath_grice": ({"i": "7FE0FF", "W": "FFFFFF"}, "iW", ("snow", "D8F8FF"), "5A7A8A"), "king": ({"b": "6A9A3A", "k": Kk, "w": "E0ECC0", "g": Y}, "", ("leaf", "A8F060"), "3E5A24"), "lotus_whomalt": ({"s": "9A8AB8", "S": "C8B8E0", "k": "4A2A6A"}, "k", ("bubble", "D8C8F0"), "4A4058"), "lucifero": ({"k": "1E1628", "v": "B04AFF"}, "v", ("flame", "A050FF"), "3A2058"),
 "mars": ({"c": "E8D8F4", "C": "C87AF0", "g": "7A6A8A"}, "C", ("shard", "F0D8FF"), "5A5068"), "meliodas": ({"r": "D81E3A", "k": "FFE060"}, "k", ("flame", "FF3A50"), "4A1018"), "merlin": ({"p": "6A2AC0", "V": "C07AFF", "W": "FFFFFF", "g": Y}, "VW", ("rune", "D8A0FF"), "3A2068"), "minotaur": ({"w": BONE, "b": "8A3A20", "r": "FF4020", "n": "B06A4A", "y": Y}, "r", ("drop", "FF5A30"), "5A3020"),
 "morris_libardirt": ({"y": Y, "w": Wh, "k": "3A2A20", "r": "FF5A40", "n": "A08040"}, "r", ("eye", "FFE070"), "7A6030"), "patolli": ({"w": Wh, "y": Y, "W": "FFFFFF"}, "yW", ("cross", "FFF4B0"), "B09848"), "rades_spirito": ({"b": "3A4A8A", "k": "141828", "w": "8FB8FF"}, "w", ("skull", "8FA8F0"), "2A3050"), "revchi_salik": ({"s": "A8C0DC"}, "", ("spark", "BFE0FF"), "5A6A80"),
 "rhya": ({"W": Wh, "p": "E89AE8", "k": "6A2A8A", "g": Y}, "p", ("star", "FFC8F8"), "7A6A3A"), "udaeus": ({"w": "E8E4DC", "k": Kk, "v": "C09AFF"}, "v", ("skull", "E0D0FF"), "6A6470"), "vanica": ({"r": "D0102A", "R": "FF8A98", "k": "2A141A"}, "R", ("drop", "FF2A40"), "4A0E18"), "vetto": ({"o": "E07A20", "k": "3A1E10", "e": "FF3020", "w": Wh}, "e", ("paw", "FFB050"), "6A4020")}
def trophy(n):
    d = TRO[n]; rows, (key, gl, m, base) = (d[0], d[1:]) if isinstance(d, tuple) else (d, TC[n])
    def f():
        w = Weapon(hash_(n) % 999); main = max(key, key=lambda k: sum(r.count(k) for r in rows)); c = key[main]
        w.prism("base", 0, 8, 38, 30, 6, w.metal(8, 20, *M(base)), w.metal(20, 20, *M(base))); w.prism("base", 8, 14, 30, 23, 5, w.metal(6, 20, *M(lt(base, .15))), w.metal(20, 20, *M(lt(base, .15)))); w.band(12, 3, 34, M(GOLDC), d=26); two(w, 0, 4.5, m[0], m[1], .9, 200, 15.5)
        [curve(w, [(s * 15, 12), (s * 24, 24), (s * 23, 40)], 2.8, GOLDC, "horn", None, 3, 8) for s in (1, -1)]; vox(w, rows, key, 17, 5, 13, glow=gl); about(w, 42, 32, 28, m[0], m[1], 7, 1.1, .3); return w, 66
    return f
for t_ in TRO: R["trophy_" + t_] = trophy(t_)

# ---------------------------------------------------------------- charms, books, papers, rings
@it(121)
def amulet_of_the_juggernauts_blindness(w): w.blade([(0, 4), (0, 28), (0, 52)], W("round", 25), edge="", th=4, seg=16, pal=C("8A6A2A"), hamon=0, lore=both(frame("C8A040", 3), spots("5A4418", .12, 3))); [ring(w, 0, 28, r, c, 1.4, c, 1.2, z=z) for r, c in ((18, "D9A93F"), (10, "B07AFF")) for z in (4, -4)]; two(w, 0, 28, "eye", "D0A0FF", 2.2, 240, 5.4); [curve(w, [(-13, 28 + 13 * s), (13, 28 - 13 * s)], 1.8, "4A3A1A", "even", None, 1, 3, z=z) for s in (1, -1) for z in (4.6, -4.6)]; bail(w, 52); loopchain(w, 62, "C8A040"); return 100
@it(122)
def anti_bird_charm(w): vox(w, ["..kk.....", ".kwkk....", "ykkkk....", "..kkkkk..", "..kkKKKk.", "..kkKKKKk", "...kkkkkk", "...y.y..k", "..yy.yy.."], {"k": "2E2C3C", "K": "4A4868", "w": "FFFFFF", "y": "E8A030"}, 12, 6, 16, glow="w"); curve(w, [(-28, 11), (0, 9), (30, 13)], 3, "7A5230", "even", None, 3, 8); [curve(w, [(q, 11), (q + 6, 20)], 3, "6AA83A", "petal", None, 1.2, 4) for q in (-22, 22)]; about(w, 44, 36, 30, "feather", "8A88B0", 4, 1.3); return 70
def lantern(w, c, glow, orbc, h=(16, 56), wd=30):
    a, b = h; w.prism("foot", 0, 8, wd + 8, wd + 8, 7, w.metal(8, 16, *M(c)), w.metal(16, 16, *M(c))); w.prism("foot", 8, a, wd + 2, wd + 2, 6, w.metal(8, 16, *M(c)), w.metal(16, 16, *M(c))); w.prism("roof", b, b + 14, wd + 8, wd + 8, 7, w.metal(14, 16, *M(c)), w.metal(16, 16, *M(c)), w1=10, d1=10); [w.pole(a, b, 4, c, lt(c, .5), dk(c, .5), x=x_) for x_ in (-wd / 2, wd / 2)]; orb(w, (a + b) / 2, wd * .32, orbc); ring(w, 0, b + 24, 10, c, 2, None, 3)
@it(123)
def aurora_lantern(w): lantern(w, "D9A93F", "BFFFE8", "8FF0E0"); [curve(w, [(q, 18), (q * 1.6, 34), (q * .7, 50), (q * 1.9, 72)], 3.6, c, "horn", c, .8, 10, z=z) for q, c, z in ((-9, "6FFFB8", 12), (3, "8AB8FF", 14), (10, "E09AFF", 12))]; about(w, 42, 32, 36, "star", "BFFFF0", 7, 1.1); return 92
def cracks(w, y, r, c="FFFFFF", glow="E0C8FF"):
    """White cracks all round a ball: the borders between scattered points, drawn as short glowing strips on its skin."""
    rng = np.random.default_rng(5); n = 28; g = [np.array((math.cos(i * 2.4) * math.sqrt(1 - q * q), q, math.sin(i * 2.4) * math.sqrt(1 - q * q))) + rng.normal(0, .14, 3) for i, q in ((i, 1 - 2 * (i + .5) / n) for i in range(n))]; g = [v / np.linalg.norm(v) for v in g]
    im = np.zeros((3, 6, 4)); im[..., :3] = rgb(c); im[..., 3] = 255; at = w.alloc(im, glow_of(im, lambda a: a[..., 3] > 0, glow, 250)); R = w.rect(at, 6, 3); cs = {}
    for a in range(n):
        for b in range(a + 1, n):
            for d in range(b + 1, n):
                v = np.cross(g[b] - g[a], g[d] - g[a]); v = v / np.linalg.norm(v); v = v if v @ g[a] > 0 else -v
                if max(v @ q for q in g) <= v @ g[a] + 1e-6:
                    for e in ((a, b), (a, d), (b, d)): cs.setdefault(e, []).append(v)
    for p in cs.values():
        if len(p) != 2: continue
        path = [p[0] + (p[1] - p[0]) * t for t in (0, .33, .67, 1)]; path = [v / np.linalg.norm(v) for v in path]
        for u, v in zip(path, path[1:]):
            s = np.cross(u, v); s = s / max(1e-6, np.linalg.norm(s)) * .05
            q = [np.array((0, y, 0)) + x * r for x in (u + s, v + s, v - s, u - s)]; w.quad("crack", q, R, u, 0); w.quad("crack_glow", [x + u * .1 for x in q], R, u, 2)
@it(124)
def beast_will_core(w): magma(w, 40, 22, ("141018", "221E28", "3A3444", "544C62"), 5); cracks(w, 40, 23.4); [curve(w, [(22 * math.cos(a), 40 + 22 * math.sin(a)), (31 * math.cos(a + .2), 40 + 31 * math.sin(a + .2)), (33 * math.cos(a + .55), 40 + 33 * math.sin(a + .55))], 5.4, "5A5068", "horn", "D8B8FF", 3.4, 7) for a in np.linspace(0, 2 * math.pi, 8)[:-1]]; about(w, 40, 42, 40, "flame", "D0B0FF", 6, 1.2); return 82
def greedg(s):
    def f():
        w = Weapon(126); c = "2A2430"; [w.prism("arm", y, y + 11, a, a * .86, a * .2, face(c, "6A5A78", "0E0A12", y, 11, 20), face(c, "6A5A78", "0E0A12", y + 1, 11, 18), w1=b, d1=b * .86) for y, a, b in ((0, 32, 26), (11, 29, 24), (22, 28, 25), (33, 28, 31))]; w.prism("palm", 44, 70, 33, 27, 4, face(c, "6A5A78", "0E0A12", 7, 26, 33), face(c, "6A5A78", "0E0A12", 8, 26, 27)); two(w, 0, 57, "eye", "FF5AA8", 2.4, 240, 14.1)
        [w.band(y, 3, 32, M("5A2A44"), d=27) for y in (10, 21, 32)]; [(w.pole(70, 80, 6.4, "3A3244", "7A6A8A", "17121C", x=q), curve(w, [(q, 79), (q * 1.1, 92), (q * 1.15 - 3 * s, 106 - abs(q) * .4)], 3.8, "3A3244", "horn", "FF5AA8", 3, 7)) for q in (-12, -4, 4, 12)]; curve(w, [(s * 16, 48), (s * 27, 58), (s * 24, 78)], 4.6, "3A3244", "horn", "FF5AA8", 3, 9); [curve(w, [(s * -15, y), (s * -27, y + 9)], 4, "3A3244", "horn", "FF5AA8", 2.6, 3) for y in (6, 20, 34)]; return w, 108
    return f
R["black_sword_greed_gauntlets"], R["black_sword_greed_gauntlets_left"] = greedg(-1), greedg(1)
@it(128)
def bond_thread(w): vox(w, [".rr...rr.", "rRRr.rrrr", "rRrrrrrrr", "rrrrrrrrr", ".rrrrrrr.", "..rrrrr..", "...rrr...", "....r...."], {"r": "E0203A", "R": "FF9AA8"}, 26, 5, 14, glow="R"); curve(w, [(-24, 72), (-34, 50), (-10, 34), (18, 44), (34, 26), (12, 10), (-12, 14), (-20, 0)], 1.5, "FF5A6A", "even", "FF8A98", 1.2, 26, z=8); [ring(w, q, y, 5, GOLDC, 1.4) for q, y in ((-22, 74), (-20, -2))]; about(w, 46, 36, 30, "heart", "FF9AB0", 5, 1.1); return 76
def book(w, c, trim, pages="E8DCB8", icon=None, ic=None, h=78, wd=54, k=3.4): plaque(w, 2, h, wd, 17, c, None, 5, ch=1); plaque(w, 5, h - 3, wd - 2, 12, pages, bars(dk(pages, .25), 4, 1, False), 6, cx=3); w.band(2, h - 2, 7, M(dk(c, .3)), d=18.4, x=-wd / 2 + 3); [plaque(w, y, y + 9, 9, 18.6, trim, None, 7, cx=x_) for x_ in (wd / 2 - 4, -wd / 2 + 5) for y in (1, h - 8)]; icon and two(w, 0, h / 2, icon, ic, k, 245, 9.4)
@it(129)
def book_of_mispells(w): book(w, "1E5A6A", GOLDC, icon="rune", ic="8FF0FF"); [curve(w, [(q, 76), (q * 1.2, 90)], 3.6, c, "even", None, 1, 4) for q, c in ((-12, "E8DCB8"), (0.1, "5AA84A"), (12, "9A5AD0"))]; [curve(w, [(q, 4), (q * 1.1, 12)], 3, "2A2028", "horn", "FF8A30", 9.4, 4) for q in (-16, 16)]; two(w, 14, 60, "x", "FF6A8A", 1.5, 220, 9.6); about(w, 40, 42, 42, "rune", "8FF0FF", 7, 1.3); return 90
@it(130)
def chronicle_sigil(w): w.blade([(0, 4), (0, 34), (0, 64)], W("round", 30), edge="", th=4, seg=18, pal=C("E8DCC0"), hamon=0, lore=both(frame(GOLDC, 4), draw([(.5, .05), (.5, .95)], "2A4AA8", None, 3))); [plaque(w, 34 + s * 20 - 3, 34 + s * 20 + 3, 18, 10, GOLDC, cx=0) for s in (1, -1)]; two(w, 0, 34, "clover", "FFD850", 3, 240, 5.6); [curve(w, [(q, 22), (q, 46)], 1, "4A3A28", "even", None, 5, 2) for q in (-18, -14, 14, 18)]; [w.gem(34 + 27 * math.sin(a), 6, "4FC860" if i % 2 else "4A8AF0", "FFFFFF", x=27 * math.cos(a)) for i, a in enumerate(np.linspace(.78, 2 * math.pi + .78, 5)[:-1])]; bail(w, 64); chain(w, [(0, 74), (10, 84), (4, 98)], GOLDC, 5); return 88
@it(131)
def circlet_of_quickened_thought(w): ring(w, 0, 32, 26, GOLDC, 3, "FFE890", 7, seg=24); w.gem(58, 13, "4FF0FF", "FFFFFF"); [curve(w, [(s * 4, 58), (s * 16, 66), (s * 26, 60)], 3.4, GOLDC, "horn", "FFE890", 2.6, 8) for s in (1, -1)]; [feathers(w, s * 24, 34, s, "F0F4FF", 4, 26, 6, 70, "D8F8FF", tip="8FE8FF") for s in (1, -1)]; [w.gem(32 + 26 * math.sin(a), 5, "4FF0FF", "FFFFFF", x=26 * math.cos(a)) for a in (-.6, -2.5, -1.57)]; about(w, 34, 14, 14, "spark", "8FF4FF", 4, 1.1); return 72
@it(132)
def communication_magic_device(w): w.prism("base", 0, 9, 36, 36, 8, w.metal(9, 16, *M("4A5A88")), w.metal(16, 16, *M("4A5A88"))); w.band(9, 5, 26, M(GOLDC), d=26); orb(w, 38, 19, "3A8AF0"); [curve(w, [(s * 12, 12), (s * 22, 24), (s * 21, 40)], 3.4, GOLDC, "horn", None, 3, 8) for s in (1, -1)]; [ring(w, 0, 38, r, "8FD8FF", .9, "BFF0FF", .8, a0=a, a1=a + 90) for r in (26, 32) for a in (-45, 135)]; two(w, 0, 38, "note" if 0 else "eye", "D8F8FF", 1.6, 240, 19.4); return 66
def finger(w, c, y=24, r=20, t=4.4, lore=None): w.blade([(r * math.cos(a), y + r * math.sin(a)) for a in np.linspace(-math.pi / 2, 1.5 * math.pi, 25)], con(t), edge="", th=5, seg=24, pal=C(c), hamon=0, lore=lore, glow="FFFFFF" if lore else None, part="ring")
@it(157)
def cultist_sigil_ring(w): finger(w, "B08A30", lore=runes("FF5A4A", step=9)); plaque(w, 42, 48, 24, 20, "7A5A1E", ch=3); w.prism("stone", 48, 57, 21, 18, 5, w.metal(9, 12, "C01E2E", "FF8A8A", "6A0A14"), w.metal(12, 12, "C01E2E", "FF8A8A", "6A0A14"), w1=13, d1=11); two(w, 0, 51, "star", "FFB0A0", 1.3, 245, 9.4); [curve(w, [(s * 11, 44), (s * 17, 52), (s * 13, 62)], 2.8, "B08A30", "horn", None, 2.6, 7) for s in (1, -1)]; about(w, 50, 27, 15, "eye", "FF6A5A", 4, 1); return 64
@it(158, 170)
def devil_bound_sheath(w): w.blade([(0, 24), (0, 90), (0, 158)], W("straight", 9), edge="", th=5, seg=14, pal=C("1E1826"), hamon=0, lore=both(runes("FF5AC8", step=12), frame("4A3A5A", 1)), glow="FF5AC8", part="sheath"); [w.band(q, 6, 22, M("5A4A6A"), d=13) for q in (26, 60, 94, 128)]; coil(w, 32, 150, 11.5, "9A94AC", 4, 1, 1.6); w.gem(97, 13, "FF5AC8", "FFFFFF"); two(w, 0, 97, "eye", "FFC0F0", 1.4, 245, 7.6); [curve(w, [(s * 6, 146), (s * 18, 152), (s * 15, 168)], 4, "3A2A48", "horn", "FF5AC8", 2.8, 9) for s in (1, -1)]; blade(w, 154, 174, 5, "3A2A48", "horn", glow="FF5AC8", th=4, seg=5); chain(w, [(0, 24), (8, 12), (-4, 0), (6, -14)], "9A94AC", 6); about(w, 96, 26, 66, "flame", "FF7AD8", 7, 1.1)
def scroll(w, c, rod, y0=8, y1=80, wd=46, lore=None, glow=None): w.blade([(0, y0), (0, (y0 + y1) / 2), (0, y1)], con(wd / 2), edge="", th=1.4, seg=10, pal=pal(dk(c, .2), c, lt(c, .3), "FFFFFF"), hamon=0, lore=lore, glow=glow, part="paper"); [w.blade([(-wd / 2 - 7, y), (0, y), (wd / 2 + 7, y)], con(4.4), edge="", th=4.4, seg=4, pal=C(rod), hamon=0, part="rod") for y in (y0, y1)]; [w.gem(y, 9, GOLDC, "FFF0B0", x=s * (wd / 2 + 8), glow=False) for y in (y0, y1) for s in (1, -1)]
wr = lambda col, a0=.2, a1=.85: lambda a, g, R: [draw([(x_, .14), (x_, .86 - .2 * (i % 3 == 1))], col, None, 1)(a, g, R) for i, x_ in enumerate(np.linspace(a1, a0, 8))]
@it(159, 92)
def devil_contract(w): scroll(w, "C8AE78", "3A1A20", lore=both(wr("5A3A24", .45, .88), spots("A88A54", .05, 3))); two(w, 0, 27, "star", "FF2A3A", 2.6, 245, 2.4); ring(w, 0, 27, 12, "D01828", 1.2, "FF3A4A", 2.2); [curve(w, [(s * 24, 84), (s * 32, 92), (s * 28, 104)], 4, "3A1A20", "horn", "FF3A4A", 3, 8) for s in (1, -1)]; curve(w, [(8, 20), (10, 6), (7, -8)], 2, "C01828", "horn", "FF4A58", 1.6, 5); about(w, 44, 42, 44, "flame", "FF4A40", 6, 1.2)
@it(160, 84)
def devil_contract_book(w): book(w, "4A0E16", "2A2028", "D8C098", "skull", "FF9A30", k=3.2); [curve(w, [(-14 + s * 0, 0), (-14, 80)], 2.4, "B01828", "even", None, 9.6, 4) for s in (1,)]; [curve(w, [(s * 22, 78), (s * 30, 88), (s * 24, 100)], 4.4, "2A2028", "horn", "FF8A30", 3.4, 8) for s in (1, -1)]; chain(w, [(-26, 56), (0, 60), (28, 54)], "8A8498", 6); about(w, 40, 42, 40, "flame", "FF8A30", 6, 1.2)
@it(161, 56)
def fortune_die(w):
    plaque(w, 4, 50, 46, 46, "D8E0EC", None, 9, ch=5); [two(w, x_, 27 + y, "dot", "3FD8F8", 2.4, 245, 23.6) for x_ in (-12, 12) for y in (-12, 12)]; two(w, 0, 27, "clover", "50E070", 2, 245, 23.6)
    for s in (1, -1): im = ico("dot", "FFB040"); at = w.alloc(im, glow_of(im, lambda a: a[..., 3] > 0, "FFB040", 245)); [w.quad("pip", [np.array((s * 23.6, 27 + y + 4 * j, z + 4 * i)) for i, j in ((-1, 1), (1, 1), (1, -1), (-1, -1))], w.rect(at, 3, 3), np.array((s, 0, 0)), 0) for y, z in ((-12, -12), (0, 0), (12, 12))]
    [plaque(w, y, y + 5, 49, 49, GOLDC, None, 3, ch=5) for y in (3, 46)]; about(w, 27, 38, 34, "star", "FFE070", 6, 1.2)
@it(162, 74)
def gamblers_grimoire_page(w): w.blade([(-2, 4), (0, 36), (3, 70)], lambda u: 25 - 3 * (int(u * 17) % 4 == 1), lambda u: 25 - 3 * (int(u * 13) % 3 == 1), edge="", th=1.2, seg=26, pal=pal("8A744A", "E0D0A0", "F4E8C8", "FFFFFF"), hamon=0, lore=both(frame("B08A40", 2), wr("8A744A", .12, .3)), glow="E8C0FF", part="page"); [ring(w, 0, 42, r, c, 1, c, .8, z=z, seg=6) for r, c in ((18, "C07AF0"), (11, "8AD0FF")) for z in (1.6, -1.6)]; [two(w, x_, y, n, c, 1.6, 245, 2) for x_, y, n, c in ((0, 42, "clover", "B060F0"), (-17, 62, "heart", "E03A50"), (17, 62, "star", "E0A020"), (-17, 12, "shard", "3A8AE0"), (17, 12, "x", "3A3444"))]; about(w, 38, 36, 38, "spark", "E8B0FF", 7, 1.2)
@it(163, 126)
def gauches_hand_mirror(w): hilt(w, "4A3458", "B8C4D8", 6, 44, "E06A8A", "gem"); w.band(44, 7, 13, M("B8C4D8")); w.blade([(0, 50), (0, 86), (0, 122)], W("round", 31), edge="", th=4, seg=20, pal=C("B8C4D8"), hamon=0, lore=frame("7A86A0", 2)); [w.blade([(0, 58), (0, 86), (0, 114)], W("round", 23), edge="", th=1, seg=16, pal=pal("5A98C8", "A8DCF8", "E8FAFF", "FFFFFF"), hamon=0, glow="BFF0FF", z=z, lore=both(draw([(.15, .7), (.55, .15)], "FFFFFF", None, 4), draw([(.4, .85), (.75, .4)], "D8F4FF", None, 2)), part="glass") for z in (4, -4)]; [curve(w, [(33 * math.cos(a), 86 + 38 * math.sin(a)), (40 * math.cos(a), 86 + 46 * math.sin(a))], 4, "D8E0F0", "petal", None, 2, 3) for a in np.linspace(-.9, 4.04, 9)]; two(w, 0, 122, "crown", "E06A8A", 1.8, 160, 4.8); about(w, 86, 46, 44, "shard", "D8F4FF", 6, 1.2)
@it(164, 88)
def glutton_chalice(w):
    w.prism("foot", 0, 6, 34, 34, 8, w.metal(6, 14, *M("6A5A54")), w.metal(14, 14, *M("6A5A54")), w1=20, d1=20); w.pole(6, 36, 7, "6A5A54", "A89888", "3A302C"); coil(w, 4, 40, 6, "C01E3A", 2, 2, 2); n = ((36, 46, 14, 34), (46, 58, 34, 42), (58, 72, 42, 40), (72, 78, 40, 44)); [w.prism("bowl", a, b, x0, x0, x0 * .28, face("7A6A62", "B8A898", "3A302C", a, 12, 30), face("7A6A62", "B8A898", "3A302C", a, 12, 30), w1=x1, d1=x1) for a, b, x0, x1 in n]
    [curve(w, [(q, 77), (q * 1.02, 77 + 9 + abs(q) % 3)], 3, "F4ECD8", "horn", None, 4, 3, z=z) for q in (-18, -9, 0.1, 9, 18) for z in (17, -17)]; two(w, 0, 58, "eye", "FF3A58", 2.6, 245, 21.6); [curve(w, [(s * 20, 46), (s * 28, 60), (s * 20, 72)], 3, "C01E3A", "taper", "FF5A70", 3, 8) for s in (1, -1)]; w.gem(80, 26, "A00E28", "FF6A7A"); about(w, 82, 26, 16, "drop", "FF3050", 5, 1.3)
def cordring(w, y, c, r=22): ring(w, 0, y + r, r, c, 1.8, None, 2, seg=22)
@it(165, 84)
def goblin_ear_ward(w):
    cordring(w, 38, "6A4426"); w.gem(38, 9, "4FD8A0", "FFFFFF")
    for x_, b in ((-21, -9), (0, 0), (21, 9)): curve(w, [(x_ * .5, 38), (x_, 26)], 1.2, "6A4426", "even", None, 1.4, 3); w.blade([(x_, 28), (x_ + b * .2, 14), (x_ + b, -4)], W("petal", 9), edge="", th=2.4, seg=10, pal=C("5A9A3A"), hamon=0, lore=both(draw([(.15, .5), (.8, .5)], "2E5A1E", None, 2), draw([(.3, .3), (.7, .4)], "9AD070", None, 1)), part="ear"); ring(w, x_, 24, 3, GOLDC, 1)
    about(w, 14, 36, 20, "x", "8FE070", 4, 1.1)
@it(166, 60)
def golem_core_belt(w): w.blade([(44 * math.cos(a), 30 + 26 * math.sin(a)) for a in np.linspace(1.2, 2 * math.pi - 1.2 + .7, 21)] if 0 else [(-46, 30), (0, 27), (46, 30)], con(9), edge="", th=3, seg=10, pal=C("7A4A28"), hamon=0, lore=both(frame("4A2A14", 1), bars("C8A060", 12, 2, False)), part="belt"); w.prism("buckle", 10, 46, 38, 14, 6, w.metal(36, 20, *M("7A7E8A")), w.metal(14, 14, *M("7A7E8A"))); ring(w, 0, 28, 13, "4A4E58", 2.4, None, 8); w.gem(28, 18, "FF9A30", "FFF0C0"); two(w, 0, 28, "gear", "FFE0A0", 1.6, 245, 9.8); [w.gem(28 + 14 * b, 5, "B8BCC8", "FFFFFF", x=15 * a, glow=False) for a in (1, -1) for b in (1, -1)]; [plaque(w, 16, 42, 9, 9, "7A7E8A", cx=s * 44) for s in (1, -1)]; about(w, 30, 30, 28, "spark", "FFB050", 5, 1.2)
@it(167, 116)
def grimoire_chain(w):
    for i, y in enumerate((14, 46, 78, 110)):
        if i % 2 == 0: w.blade([(10 * math.cos(a), y + 17 * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 17)], con(4), edge="", th=4, seg=18, pal=C("A8B4C8"), hamon=0, lore=runes("8FC8FF", step=10), glow="8FC8FF")
        else: w.pole(y - 19, y + 19, 7, "A8B4C8", "F0F8FF", "5A6478")
    plaque(w, 34, 58, 26, 16, GOLDC, None, 2, ch=2); two(w, 0, 46, "clover", "7FFF9A", 2, 245, 8.8); about(w, 60, 26, 52, "rune", "9FD0FF", 6, 1.2)
@it(168, 104)
def hand_of_providence(w):
    c = "D0A038"; [w.prism("arm", y, y + 13, a, a * .84, a * .2, face(c, "FFF0B0", "7A5418", y, 13, 20), face(c, "FFF0B0", "7A5418", y + 1, 13, 18), w1=b, d1=b * .84) for y, a, b in ((0, 34, 27), (13, 27, 25), (26, 25, 28))]; [w.band(y, 4, 34, M("F4F0E0"), d=29) for y in (0,)]; w.band(12, 3, 29, M("4FC8F0"), d=25); w.band(38, 6, 32, M("8A4A2A"), d=24); w.prism("palm", 44, 72, 33, 19, 4, face(c, "FFF0B0", "7A5418", 7, 28, 33), face(c, "FFF0B0", "7A5418", 8, 28, 19))
    [curve(w, p, 3, "5AD8FF", "even", "BFF8FF", 10.6, 4) for p in ([(0, 47), (0, 69)], [(-9, 60), (9, 60)])]; [[w.pole(72 + 9 * j, 80 + 9 * j, 7 - j * .4, c, "FFF0B0", "7A5418", x=q) for j in range(3 if abs(q) < 10 else 2)] for q in (-12, -4, 4, 12)]; [w.pole(52, 72, 7, c, "FFF0B0", "7A5418", x=20)]; ring(w, 0, 60, 27, "8FE8FF", 1, "BFF8FF", 1); about(w, 62, 36, 40, "cross", "BFF4FF", 6, 1.2)
@it(169, 92)
def lich_dust_pendant(w): cordring(w, 44, "A8A4B8", 23); w.band(38, 7, 13, M("8A86A0")); w.blade([(0, 40), (0, 20), (0, -4)], W("petal", 14), edge="ab", th=6, seg=12, pal=C("B89AE0"), hamon=2, glow="E8D0FF", aura="7A4AC0", lore=spots("F4E8FF", .16)); [curve(w, [(s * 6, 42), (s * 16, 28), (s * 8, 8)], 2, "D8D0E8", "horn", None, 5, 8) for s in (1, -1)]; two(w, 0, 24, "skull", "FFFFFF", 1.6, 220, 6.6); about(w, 16, 27, 24, "dot", "E0C8FF", 7, 1.3)
@it(170, 84)
def mana_core(w): blade(w, 4, 80, 18, "6A4AF0", "spindle", glow="8FFFF0", aura="4A2AE0", th=14, hamon=2.4, lore=both(fade("3FE0D8", .4), veins("D8FFFF", n_=2))); [w.blade([(27 * math.cos(t), 42 + 8 * math.sin(t) * s) for t in np.linspace(0, 2 * math.pi, 17)], con(1.6), edge="", th=1.4, seg=18, pal=Cn("8FFFF0", 1), hamon=0, glow="BFFFFF", z=s * 10, part="orbit") for s in (1, -1)]; [plaque(w, y, y + 6, 6, 6, c, cx=q) for q, y, c in ((-30, 62, "8FFFF0"), (28, 14, "C89AFF"), (31, 66, "C89AFF"), (-28, 12, "8FFFF0"))]; two(w, 0, 42, "star", "FFFFFF", 2.2, 250, 14.6); about(w, 42, 38, 40, "spark", "A8FFF8", 6, 1.2)
@it(171, 74)
def mana_method_rune_stone(w): w.blade([(0, 0), (0, 36), (0, 72)], W("spindle", 33), edge="", th=8, seg=14, pal=C("6A6674"), hamon=0, lore=both(spots("4A4654", .14, 3), veins("FF8AE8", n_=2)), glow="FF8AE8", part="stone"); [ring(w, 0, 36, 17, "FF9AF0", 1.6, "FFC8F8", 1.4, z=z) for z in (7, -7)]; [curve(w, p, 1.6, "FFC8F8", "even", "FFC8F8", 8.8, 3) for p in ([(0, 20), (0, 52)], [(-16, 36), (16, 36)])]; w.gem(36, 9, "FFB0F4", "FFFFFF"); [two(w, x_, y, "rune", "FFC8F8", 1.2, 245, 7.4) for x_, y in ((-20, 46), (20, 26))]; about(w, 36, 38, 38, "rune", "FF9AF0", 6, 1.3)
@it(172, 64)
def orc_tusk_ring(w): finger(w, "4A4A54", lore=None); [w.gem(24 + 20 * math.sin(a), 6, "8A8E9A", "FFFFFF", x=20 * math.cos(a), glow=False) for a in (-.3, -1.2, -1.95, -2.85)]; w.band(41, 9, 18, M("5A3A28"), d=15); w.blade([(0, 47), (9, 58), (26, 63), (40, 56)], W("horn", 8), edge="", th=5, seg=12, pal=C("E0D4B0"), hamon=0, lore=both(bars("B8A47A", 14, 2, False), spots("C8B88C", .1)), part="tusk"); coil(w, 42, 56, 9, "A03A2A", 1.5, 2, 1.3); return 64
@it(173, 66)
def recovery_salve(w): w.prism("jar", 0, 40, 40, 40, 9, face("5AC878", "D8FFE0", "2A7A48", 3, 40, 40), face("5AC878", "D8FFE0", "2A7A48", 4, 40, 40)); w.prism("neck", 40, 46, 34, 34, 8, w.metal(6, 20, *M("D8E4DC")), w.metal(20, 20, *M("D8E4DC"))); w.prism("lid", 46, 58, 40, 40, 9, w.metal(12, 20, *M("9A6A3A")), w.metal(20, 20, *M("9A6A3A"))); [plaque(w, 8, 32, 26, 42, "F0ECD8", None, 5)]; two(w, 0, 20, "heart", "E03A50", 2.4, 230, 21.6); w.gem(60, 11, "8FFFA8", "FFFFFF"); [curve(w, [(q, 50), (q * 1.7, 60)], 4, "5AB04A", "petal", None, 1.4, 5) for q in (-20, 20)]; about(w, 34, 36, 32, "cross", "A8FFB8", 6, 1.3)
@it(174, 88)
def shroud_of_margins(w):
    for i, (z, k, y1, c) in enumerate(((-5, 32, 84, "2A1E4A"), (0, 27, 74, "3E2C6E"), (5, 21, 62, "5A40A0"))): w.blade([(0, 4 + i * 5), (0, 44), (0, y1)], lambda u, k=k, i=i: k * (1 - .1 * (int(u * 11 + i) % 2)) , edge="", th=1.4, seg=22, pal=C(c), hamon=0, z=z, glow="B08AFF", lore=both(frame("C8C0E0", 2), runes("C8A8FF", "FFFFFF", 12)), part="veil")
    two(w, 0, 36, "eye", "E0D0FF", 2.4, 245, 7.4); w.band(82, 6, 44, M("B8B4CC"), d=14); about(w, 44, 42, 42, "rune", "C0A0FF", 6, 1.2)
@it(175, 84)
def spirit_charm(w): w.blade([(0, 6), (0, 34), (0, 62)], W("petal", 24), edge="", th=8, seg=14, pal=C("38C8F0"), hamon=0, glow="BFFCFF", lore=both(emblem("eye", "FFFFFF", None, .5, .5, 2) if 0 else spots("8FF0FF", .12, 3), mid("E8FFFF", a1=.5)), part="spirit"); [two(w, q, 32, "dot", "10405A", 2, 0, 8.6) for q in (-8, 8)]; [curve(w, [(q, 12), (q * 1.8, 0), (q * 1.1, -14)], 5, "6FE0FF", "horn", "BFFCFF", 2, 8) for q in (-9, 0.1, 9)]; [feathers(w, s * 16, 36, s, "A8F4FF", 3, 24, 10, 60, "E0FFFF") for s in (1, -1)]; w.band(60, 8, 12, M(GOLDC)); bail(w, 66); about(w, 34, 40, 38, "spark", "BFFCFF", 7, 1.2)
@it(176, 92)
def the_dragons_truth(w):
    w.blade([(-6, 6), (0, 46), (-6, 88)], con(8), edge="", th=4, seg=10, pal=C("8A3A24"), hamon=0, lore=both(frame("D9A93F", 1), scales("5A2014")), part="belt"); w.gem(46, 15, GOLDC, "FFF0B0"); two(w, 0, 46, "flame", "FF7A30", 1.6, 245, 8.4)
    w.q = [(p_, l, st_, [np.array((v[1] - 47, 62 - v[0], v[2])) for v in q], uv) for p_, l, st_, q, uv in w.q]             # the belt lies flat, the four fang daggers hang through it
    for i, x_ in enumerate((-33, -13, 13, 33)): w.blade([(x_, 62), (x_, 26), (x_ + (-3 if x_ < 0 else 3), -2)], W("taper", 4.6), edge="a", th=2.6, seg=9, pal=C("E8DCBC"), hamon=1.2, glow="FFB060", lore=draw([(.1, .5), (.7, .5)], "B08A50", None, 1), part="fang"); w.pole(72, 92, 6, "2A1E1A", "6A4A3A", "120A08", x=x_); w.band(70, 4, 11, M(GOLDC), x=x_, d=8); [w.band(q, 2, 7.4, M("C02A20"), x=x_) for q in (77, 84)]; w.gem(94, 7, GOLDC, "FFF0B0", x=x_, glow=False)
    about(w, 40, 48, 40, "flame", "FF8A40", 5, 1.1)
@it(177, 88)
def tide_pearl_amulet(w): cordring(w, 40, "C8D4E4", 23); w.gem(40, 7, "4FD0F0", "FFFFFF"); [w.blade([(0, 6), (24 * math.cos(a), 14 + 26 * math.sin(a))], W("petal", 7), edge="", th=2, seg=6, pal=C("E89A8A" if i % 2 else "FFD0C0"), hamon=0, z=-4, part="shell") for i, a in enumerate(np.linspace(.1, math.pi - .1, 7))]; orb(w, 21, 12, "D8F0FA"); [curve(w, [(s * 20, 14), (s * 32, 20), (s * 30, 32), (s * 23, 30)], 2.6, "3AB0E0", "horn", "9FF0FF", 2, 9) for s in (1, -1)]; about(w, 20, 36, 24, "drop", "9FF0FF", 6, 1.2)
@it(201, 86)
def vassal_book(w): book(w, "2E4658", "8A92A4", icon="paw", ic="6FF4FF", k=3.4); [curve(w, [(26, 14 + i * 9), (38, 12 + i * 11)], 5, "E8E0C8" if i % 2 else "D8CCA8", "even", "6FF4FF", 1, 3, z=(i % 3 - 1) * 3) for i in range(7)]; curve(w, [(-10, 4), (-13, -10), (-9, -24)], 3, "B03A3A", "even", None, 1, 5); [w.band(q, 6, 58, M("5A3A2A"), d=19) for q in (14, 60)]; about(w, 40, 48, 42, "spark", "6FF4FF", 6, 1.3)
@it(202, 92)
def vassal_carriage(w):
    plaque(w, 26, 38, 74, 30, "2A3A78", lambda a, g, R: [emblem("star", "FFE080", None, x_, .5, 1)(a, g, R) for x_ in (.2, .5, .8)], 3, True); w.band(38, 4, 80, M(GOLDC), d=34); w.band(22, 4, 78, M(GOLDC), d=33); [w.pole(42, 70, 3, GOLDC, "FFF0B0", "8A5F1C", x=q) for q in (-32, 32, -11, 11)]; w.prism("roof", 70, 84, 86, 38, 6, face("F0E8D0", "FFFFFF", "B0A078", 5, 14, 60), face("F0E8D0", "FFFFFF", "B0A078", 6, 14, 30), w1=52, d1=20); [curve(w, [(-40 + 16 * i, 71), (-33 + 16 * i, 62)], 6, "2A3A78" if i % 2 else "D9A93F", "petal", None, 17, 3) for i in range(6)]
    for x_ in (-22, 22):
        for z in (17, -17): ring(w, x_, 14, 14, GOLDC, 2.2, None, 2, z=z, seg=14); [curve(w, [(x_ - 13 * math.cos(a), 14 - 13 * math.sin(a)), (x_ + 13 * math.cos(a), 14 + 13 * math.sin(a))], 1.2, "C89038", "even", None, 1.4, 2, z=z) for a in (0, 1.05, 2.1)]
    curve(w, [(38, 30), (54, 28), (62, 38)], 2.6, GOLDC, "taper", None, 3, 6); w.gem(87, 9, "FFD860", "FFFFFF"); two(w, 0, 56, "sun", "FFE890", 2.2, 240, 4); [curve(w, [(-40, 40 - 2 * i), (-54, 34 - 8 * i)], 4, "F0F4FF", "petal", None, 1.4, 5) for i in range(3)]
@it(203, 100)
def vassal_fan(w):
    for i in range(9): a = math.radians(-6 + 192 * i / 8); c = "26306A" if i % 2 else "32408A"; w.blade([(0, 34), (30 * math.cos(a), 34 + 30 * math.sin(a)), (60 * math.cos(a), 34 + 60 * math.sin(a))], pts((0, 2), (.35, 6), (1, 12.4)), edge="", th=1.2, seg=5, pal=C(c), hamon=0, z=(i % 2) * .7, glow="8FF0FF", lore=both(emblem(("petal", "moon", "petal")[i % 3], "FFC8E0" if i % 3 != 1 else "FFF4D0", None, .74, .5, 2), draw([(.94, 0), (.94, 1)], "6FF0FF", None, 2)), part="leaf"); curve(w, [(0, 34), (62 * math.cos(a), 34 + 62 * math.sin(a))], 1.3, GOLDC, "even", None, 2, 3)
    w.gem(34, 13, "4FF0FF", "FFFFFF"); ring(w, 0, 34, 9, GOLDC, 2, None, 3); w.grip(4, 28, 7.5, ("E0A0A0", "B03A4A"), ("2A1418", "8A2030", "E06A7A")); w.band(1, 4, 10, M(GOLDC)); curve(w, [(0, 0), (-6, -12), (1, -26)], 2.4, "C03040", "petal", None, 1, 7); about(w, 60, 66, 46, "petal", "FFB8D8", 7, 1.3)
@it(204, 104)
def vassal_gauntlet(w):
    c = "5A3E3A"; [w.prism("arm", y, y + 14, a, a * .9, a * .24, face(c, "9A7A70", "2A1A18", y, 14, 26), face(c, "9A7A70", "2A1A18", y + 1, 14, 24), w1=b, d1=b * .9) for y, a, b in ((0, 42, 36), (14, 38, 34), (28, 36, 35))]; [w.band(y, 5, 42 - y * .1, M("9AA2B4"), d=37 - y * .1) for y in (0, 13, 27, 41)]; w.prism("fist", 46, 78, 41, 32, 6, face(c, "9A7A70", "2A1A18", 9, 32, 40), face(c, "9A7A70", "2A1A18", 10, 32, 32)); w.gem(62, 15, "FFC040", "FFFFFF"); two(w, 0, 62, "paw", "FFE090", 2.4, 245, 16.6); ring(w, 0, 62, 13, "9AA2B4", 2, "FFD060", 17)
    [w.prism("knuckle", 78, 88, 9, 22, 2, w.metal(10, 9, *M("9AA2B4")), w.metal(9, 9, *M("9AA2B4")), cx=q) for q in (-15, -5, 5, 15)]; [curve(w, [(q, 87), (q, 101)], 4, "D0D8E8", "horn", "FFD060", 4, 3) for q in (-15, -5, 5, 15)]; about(w, 66, 36, 36, "spark", "FFD060", 6, 1.3)
@it(205, 124)
def viola_of_moonlit_spirits(w):
    w.blade([(0, 2), (0, 36), (0, 70)], lambda u: 24 * math.sin(math.pi * min(1, .1 + .86 * u)) ** .5 * (1 - .36 * math.exp(-((u - .55) / .12) ** 2)), edge="", th=7, seg=26, pal=C("3A2434"), hamon=0, glow="BFD0FF", lore=both(spots("4E3446", .1, 3), emblem("moon", "D8E4FF", "FFFFFF", .32, .5, 4), draw([(.1, .08), (.9, .08)], "A8B4D8", None, 1), draw([(.1, .92), (.9, .92)], "A8B4D8", None, 1))); w.pole(66, 108, 7, "1E1420", "5A4660", "0E080F"); [curve(w, [(q, 14), (q * .6, 108)], .5, "E8F0FF", "even", "D8E4FF", .5, 2, z=7) for q in (-3, 0.1, 3)]
    curve(w, [(0, 106), (0, 118), (8, 124), (11, 116), (5, 112)], 3.6, "A8B4D8", "horn", "D8E4FF", 4, 12); [w.gem(110 + q, 4, "E8ECF8", "FFFFFF", x=s * 8, glow=False) for s in (1, -1) for q in (-3, 4)]; curve(w, [(28, 6), (33, 60), (28, 118)], 1.6, "5A4660", "even", None, 2, 10); curve(w, [(25, 10), (25, 114)], .7, "F0F4FF", "even", "D8E4FF", .6, 2); [curve(w, [(q, 74), (q * 1.4, 90), (q, 104), (q * 1.5, 118)], 4, "A8C0F0", "horn", "D8E8FF", .8, 9) for q in (-18, 15)]; about(w, 60, 44, 52, "note", "BFD0FF", 6, 1.3)
@it(206, 92)
def wisp_lantern(w): lantern(w, "4A505C", "9FFFF0", "7FF4E8", wd=28); [curve(w, [(q, 44), (q * 1.4, 54), (q * .4, 62)], 3.6, "BFFFF8", "horn", "BFFFF8", 1.4, 6) for q in (-4, 4)]; [two(w, q, 37, "dot", "0E4A4A", 1.1, 0, 9.4) for q in (-3.4, 3.4)]; [curve(w, [(s * 16, 58), (s * 25, 64), (s * 24, 76)], 3, "4A505C", "horn", None, 2.6, 7) for s in (1, -1)]; about(w, 38, 32, 32, "dot", "9FFFF0", 7, 1.5)
@it(207, 96)
def wraith_cloak(w):
    w.blade([(0, 14), (0, 50), (0, 84)], pts((0, 34), (.5, 29), (.85, 21), (1, 15)), edge="", th=6, seg=14, pal=C("3E2E6E"), hamon=0, lore=both(*[draw([(0, y), (1, .3 + y * .4)], "2A1E50" if i % 2 else "5E4AA0", None, 2) for i, y in enumerate(np.linspace(.08, .92, 8))]), glow="A08AFF", part="cloth"); [curve(w, [(q, 20), (q * 1.05, 4), (q * 1.15 + 2, -12 + abs(q) * .3)], 6.4, "3E2E6E" if i % 2 else "2E2056", "horn", "A08AFF", 3, 6, z=(i % 2) * 2) for i, q in enumerate((-28, -19, -9, 0.1, 9, 19, 28))]
    w.prism("hood", 74, 100, 36, 28, 9, face("3E2E6E", "7A66C0", "1E1440", 4, 26, 36), face("3E2E6E", "7A66C0", "1E1440", 5, 26, 28), w1=18, d1=16); [w.prism("void", 76, 93, 22, 2, .6, w.metal(10, 10, "0A0614", "140E28", "050308"), w.metal(4, 10, "0A0614", "140E28", "050308"), w1=14) for _ in (0,)]; [two(w, q, 85, "dot", "8FF0FF", 1.6, 250, 14.8) for q in (-5, 5)]; w.gem(73, 9, "8FF0FF", "FFFFFF"); w.band(71, 5, 32, M("A8A4C0"), d=17); about(w, 44, 44, 46, "flame", "A08AFF", 6, 1.3)
@it(208, 80)
def written_consent(w): w.blade([(0, 2), (0, 40), (0, 78)], con(27), edge="", th=1.4, seg=8, pal=pal("B0A078", "EADFC0", "FFF8E4", "FFFFFF"), hamon=0, lore=both(frame("C8B88C", 2), wr("4A3A2A", .36, .88), draw([(.24, .2), (.27, .4), (.22, .5), (.27, .75)], "2A3A9A", None, 1)), part="paper"); w.gem(12, 13, "C01E2E", "FF8A8A", x=12); two(w, 12, 12, "cross", "FFC0B0", 1.2, 200, 7); [curve(w, [(12 + q, 10), (12 + q * 2.2, -8)], 3, "A01828", "even", None, 1, 4) for q in (-3, 3)]; [curve(w, [(20, 24), (31, 48), (40, 74)], 4.4, "F4F6FF", "petal", None, 1.4, 9, z=5)]; curve(w, [(20, 24), (15, 15)], 1.2, "2A2A38", "horn", None, 1.2, 3, z=5); two(w, -14, 14, "rune", "8A6AF0", 1.8, 230, 2.4)
@it(209, 100)
def zogratis_hourglass(w):
    [w.prism("cap", a, b, 52, 40, 8, w.metal(8, 24, *M(GOLDC)), w.metal(20, 24, *M(GOLDC))) for a, b in ((0, 10), (90, 100))]; [w.pole(10, 90, 5, GOLDC, "FFF0B0", "8A5F1C", x=q) for q in (-21, 21)]
    for y0, y1, a, b in ((10, 26, 34, 32), (26, 40, 32, 18), (40, 50, 18, 7), (50, 60, 7, 18), (60, 74, 18, 32), (74, 90, 32, 34)): w.prism("glass", y0, y1, a, a * .8, a * .22, face("7AA8C0", "E0F8FF", "4A7890", y0, 14, 24), face("7AA8C0", "E0F8FF", "4A7890", y0, 14, 24), w1=b, d1=b * .8)
    [curve(w, [(0, 84), (0, 64)], 9, "FF5AD0", "horn", "FFB0F0", 14, 4), curve(w, [(0, 62), (0, 30)], 1.2, "FFB0F0", "even", "FFD0F8", 5, 3), curve(w, [(0, 12), (0, 30)], 12, "FF5AD0", "horn", "FFB0F0", 14.4, 4)]; two(w, 0, 50, "skull", "FFD0F0", 1.6, 220, 6); [curve(w, [(s * 24, 94), (s * 34, 100), (s * 31, 114)], 4.4, "3A2A48", "horn", "FF7AD8", 3, 8) for s in (1, -1)]; w.gem(103, 9, "FF7AD8", "FFFFFF"); about(w, 50, 42, 44, "gear", "FF9AE0", 5, 1.3)

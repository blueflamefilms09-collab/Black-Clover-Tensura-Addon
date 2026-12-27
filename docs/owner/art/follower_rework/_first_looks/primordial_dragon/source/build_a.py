"""Version A of the Primordial Dragon: a dragon on two legs on the player model. Writes ../model/primordial_dragon*. PREVIEW ONLY, script-made."""
from dragon_kit import *
from skin_kit import Skin
from heads import paint_head

def skin():
    s = Skin({**M, "h": M["k"], "s": [M["k"][1], M["k"][1], M["k"][2], M["k"][3], M["k"][3]]}); lit = []
    def put(part, face, f, over=False, mirror=True):
        for p in (part, part[:-1] + "l") if part.endswith("_r") else (part,):
            g = {"right": "left", "left": "right"}.get(face, face) if p != part else face; a, b, w, h = s.rect(p, g, over)
            for j in range(h):
                for i in range(w):
                    q = f(i, j, w, h, face)
                    if q: X = i if p == part else w - 1 - i; s.px(p, g, X, j, (q[0], max(0, min(4, q[1]))), over); q[0] == "f" and lit.append((a + X, b + j))
    ALL = ("right", "front", "left", "back", "top", "bottom")
    paint_head(s, "folgen", "#ff9a22", "#ffeb96", M["k"][0], shadow="#ffc84a")          # one of the six fixed heads, in scales
    for f in ALL:
        if f != "front": put("head", f, scales(2 + len(f)))
    put("head", "front", lambda i, j, w, h, f: None if j in (3, 4, 5) and i in (1, 2, 5, 6) else ("k", 0) if j in (3, 4, 5, 6) and i in (0, 3, 4, 7) and j > 3 else scales(1)(i, j, w, h, f))
    for x, y in ((1, 4), (2, 4), (5, 4), (6, 4), (1, 5), (2, 5), (5, 5), (6, 5)): a, b, *_ = s.rect("head", "front"); lit.append((a + x, b + y))
    for x in (1, 6): s.px("head", "front", x, 5, "#fffbe2"); s.px("head", "front", x, 4, "#ffc84a")
    for x in (2, 5): s.px("head", "front", x, 4, "#0f0b18"); s.px("head", "front", x, 5, "#ff9a22")
    ox, oy, *_ = s.rect("head", "front", True); s.img.paste((0, 0, 0, 0), (ox, oy + 3, ox + 8, oy + 8))
    # the body: gold plates in front, black scales round them, a throat that is lit from inside
    for f in ALL: put("body", f, scales(len(f)))
    put("body", "front", lambda i, j, w, h, f: belly(i - 1, j, 6, h, f) if 1 <= i <= 6 else ("k", 0 if j % 3 == 2 else 2))
    for y, r in enumerate(("..2332..", "...33...", "...00...")):
        for x, c in enumerate(r):
            if c != ".": s.px("body", "front", x, y, ("f", int(c))); a, b, *_ = s.rect("body", "front"); lit.append((a + x, b + y))
    for p in ("arm_r", "leg_r"):
        for f in ALL: put(p, f, scales(len(f) + (p == "leg_r")))
    put("arm_r", "bottom", flat("k", 2))
    # overlay: loose scale edges only: back ridge, side plates, thighs, elbows
    put("body", "back", lambda i, j, w, h, f: (("o", 1 + (j // 4 + i) % 4) if j % 4 < 2 else ("g", 3)) if i in (3, 4) and j < 10 else None, True)
    for f in ("right", "left"): put("body", f, lambda i, j, w, h, f: ("g", (3, 2, 1, 0)[i % 4]) if (j + i) % 6 == 5 else ("k", 4) if (j + i) % 6 == 4 else None, True)
    put("body", "front", lambda i, j, w, h, f: ("g", 3 if j % 3 == 0 else 2) if i in (0, 7) and j % 3 < 2 else None, True)
    for f in ("right", "front", "left", "back"):
        put("leg_r", f, lambda i, j, w, h, f: ("g", (4, 3, 2, 1)[i % 4]) if (j + (i + 1) // 2 % 2) == 6 else ("k", 3 + i % 2) if (j + (i + 1) // 2 % 2) == 5 else None, True)
        put("arm_r", f, lambda i, j, w, h, f: ("k", 4 - i % 2) if (j + (i + 1) // 2 % 2) == 5 else None, True)
    g = Image.new("RGBA", (64, 64)); px = s.img.load(); [g.putpixel(q, px[q]) for q in lit]
    s.save(os.path.join(MODEL, "primordial_dragon.png")); g.save(os.path.join(MODEL, "primordial_dragon_glow.png"))

def skull(p):
    def art(i, j, w, h, f):
        if f == "front" and j in (3, 4) and i in (1, 2, w - 3, w - 2): out = i in (1, w - 2); return ("f", 4 if out else 1) if j == 4 else ("f", 2) if out else ("k", 0)
        if f == "front" and j in (2, 3, 4): return "k", 0
        return scales(2)(i, j, w, h, f)
    p.add("x_head", (-4, 24, -4), (8, 8, 7), art)
def head(p):
    """everything on the head, for a head box at y 24 to 32; p.off puts it on the neck of version A or B"""
    # ---- head: long upper jaw with teeth, a gold ridge between the eyes, the jaw hangs open, the first fire sits in the throat
    def snout(first):
        def f(i, j, w, h, f):
            if f == "bottom": return ("r", 1 + (i in (0, w - 1))) if first else ("f", 0) if 0 < i < w - 1 and j < 2 else ("r", 2)          # its roof is lit by the throat
            if f == "top": return ("k", (2, 3, 3, 2)[(i + j) % 4])
            if j == h - 1: return ("c", 4) if i % 2 == (f == "front") or first and f == "front" and i in (0, w - 1) else None
            if first and f == "front" and j == 0 and i in (0, w - 1): return "f", 1                    # nostrils, lit
            return ("k", 0) if j == h - 2 else ("k", 3 - j % 2 - (i % 3 == 2))
        return f
    p.add("x_head", (-3, 22.2, -8), (6, 4, 4), snout(False)); p.add("x_head", (-2, 21.9, -11.6), (4, 4, 4), snout(True), -.05)
    p.seg("x_head", (0, 29.4, -3.6), (0, 26.2, -10.4), 2, 2, lambda i, j, w, h, f: ("g", 3 - (j % 3 == 2) * 2) if f == "front" else ("k", 2), front=(0, 1, 0))          # nose ridge
    p.seg("x_head", (0, 25.8, -10.4), (0, 28.4, -11.5), 1, 2, horn(.4, 1), front=(0, 0, -1))                                      # nose horn
    brow = lambda i, j, w, h, f: ("g", 4 - (j > 0)) if j < 2 else ("k", 4 - j % 2 - (f == "bottom") * 2)
    p.seg("x_head", (-.6, 28.2, -4.6), (-5.4, 31.0, -3.6), 2, 2, brow, front=(0, 0, -1), both=True, inf=-.1)                     # brows: they frown
    def jaw(i, j, w, h, f):                                                             # row 0 = the chin end
        if f == "back": return ("c", 4) if i in (0, w - 1) and j % 2 == 0 else ("r", 0) if j == 0 else ("f", 1) if j > 4 and 0 < i < w - 1 else ("r", 3 if 0 < i < w - 1 else 1)
        if f == "front": return belly(i, j, w, h, f)
        return ("k", 2 - j % 2) if (f == "right") == (i == 1) else ("g", 2)
    p.seg("jaw", (0, 23, -3.8), (0, 17.4, -8.6), 4, 2, jaw, front=(0, -1, -.6))
    p.seg("jaw", (0, 17.6, -8.4), (0, 13.8, -9.4), 1, 1, horn(.2, 1), front=(0, 0, -1))                                          # chin spike
    def flame(i, j, w, h, f):                                                          # three tongues, cut out of the block: hot white heart, orange rim
        if f in ("top", "bottom"): return "f", 3
        if j == 0 and i != 1 or j == 1 and i == 2: return None
        return "f", 4 if i == 1 and j > 1 else 3 if j == h - 1 or i == 1 else 1
    p.add("jaw", (-1.5, 18.8, -8.6), (3, 4, 3), flame, rot=(16, 0, 0), pivot=(0, 19, -7))          # the first fire
    for k, (a, b, w) in enumerate((((-3.9, 25.6, -1.5), (-9.2, 24.6, 4.2), 3), ((-3.9, 28.4, .5), (-9.6, 30.2, 6.4), 3))): p.seg("x_head", a, b, w, 1, blade(seed=k * 2), front=(-.5, .1 + .2 * k, -.6), inf=THIN, both=True)       # cheek blades
    # ---- crown: two great horns that sweep back and out, prongs on the outside; the left one is broken off and still hot
    P = [(-2.8, 30.6, 0), (-5.8, 35.0, 3.8), (-9.2, 37.0, 9.4), (-11.4, 38.0, 15.4), (-11.0, 42.0, 19.6)]
    for k, w in enumerate((3, 3, 2, 1)):
        a, b = P[k], P[k + 1]; art = horn(k / 4, (k + 1) / 4, True)
        if k < 2: p.seg("x_head", a, b, w, w, art, front=(-1, .4, -.4), both=True, back=.8, inf=(.2, -.15)[k])
        elif k == 2:
            p.seg("x_head", a, b, w, w, art, front=(-1, .4, -.4), back=.8, inf=.15)
        else: p.seg("x_head", a, b, w, w, art, front=(-1, .4, -.4), back=.6)
    stump = lambda i, j, w, h, f: ("f", 3) if f == "top" else ("f", 1 + i % 2) if j == 0 else ("f", 0) if (i + j) % 3 == 0 and j < 2 else horn(.5, .6)(i, j, w, h, f)
    m = lambda q: (-q[0], *q[1:]); p.seg("x_head", m(P[2]), (V(m(P[2])) * .5 + V(m(P[3])) * .5), 2, 2, stump, front=(1, .4, -.4), back=.8, inf=.15)
    p.seg("x_head", (-6.6, 35.8, 5.2), (-10.4, 40.2, 5.4), 1, 2, horn(.4, 1), front=(-.3, .3, -1), both=True); p.seg("x_head", (-9.8, 37.6, 11.4), (-13.4, 41.6, 12.6), 1, 1, horn(.5, 1), front=(-.3, .3, -1))
    p.seg("x_head", (-1.7, 31.4, -2.4), (-3.4, 36.6, .6), 2, 2, horn(.2, .9), front=(0, .3, -1), both=True, inf=-.2)                 # the inner crown
    p.seg("x_head", (0, 31.4, -2.8), (0, 38.2, .6), 1, 2, horn(.4, 1, True), front=(0, .4, -1), inf=.1)                                  # the middle spike
    for k, (a, b, w) in enumerate((((0, 31.4, 2), (0, 35.2, 8.4), 4), ((0, 28.2, 3.6), (0, 30.4, 10.4), 4))): p.seg("x_head", a, b, 1, w, blade(side="deep", seed=k * 3), front=(0, 1, -.6), inf=THIN)       # pearl crest
def wings(p, k_=1., wrist=(-12, 35, 9)):
    """both wings from the shoulder point -2.6, 21.2, 2.4; k_ = how much longer they are (build_b.py)"""
    # ---- wings: real fingers with torn skin between them, half open
    S, E, W, *T, L = [V(-2.6, 21.2, 2.4) + (V(q) - (-2.6, 21.2, 2.4)) * k_ for q in ((-2.6, 21.2, 2.4), (-7.4, 27.6, 6.4), wrist, (-29.5, 38.5, 15), (-28.5, 24, 19), (-17.5, 12.5, 16), (-2.2, 11.5, 3.4))]
    bone = lambda i, j, w, h, f: ("g", 3) if j == h - 1 and h > 7 else ("k", 3 - (j % 4 == 3) * 2 - (f in ("back",)))
    p.seg("wing_r", S, E, 3, 3, rim(scales(1), (0,)), front=(-1, 0, -1), both=True); p.seg("wing_r", E, W, 2, 2, rim(scales(2), (0,)), front=(-1, 0, -1), both=True, back=.6, inf=.1)
    for k, t in enumerate(T): p.seg("hand_r", W, t, 1, 1, lambda i, j, w, h, f: ("g", 4 - (j > 1)) if j < 5 else ("k", 4 if j % 5 < 3 else 2), front=(0, 0, -1), both=True, inf=.1 - .1 * (k == 2))
    p.seg("hand_r", W, W + (1.4, 5.4, -2.6), 2, 2, horn(.2, 1), front=(-1, 0, -1), both=True, inf=-.2)                             # the hook at the bend
    p.web("hand_r", W, T[0], T[1], 3, holes=((3.5, 12.5, 1.3),)); p.web("hand_r", W, T[1], T[2], 6, holes=((6.5, 14, 1.2),)); p.web("hand_r", W, T[2], L, 1, dip=.22, holes=((5, 15, 1.4),))
def parts():
    p = Pieces(); H = (0, 24, 0); UP = V(0, 4, -2.5); W = (-14.5, 32.5, 9.5)          # the player's own head box is the neck: the dragon's skull sits UP on it, so the jaw hangs clear of the chest
    for n in ("x_head", "x_body"): p.bone(n, H)
    p.bone("jaw", V(0, 23, -3.5) + UP, "x_head"); p.bone("wing_r", (-2.5, 21.5, 2.6), "x_body", both=True); p.bone("hand_r", W, "wing_r", both=True)
    p.off = UP; skull(p); head(p); p.off = V(0, 0, 0); wings(p, wrist=W)
    p.seg("x_head", (0, 22.8, -3.4), (0, 28.8, -5.2), 6, 3, belly, front=(0, 0, -1))                                               # gold plates up the throat
    p.seg("x_body", (0, 20.6, 1.6), (0, 24.0, 7.4), 1, 4, blade(side="deep", seed=5), front=(0, 1, -.6), inf=THIN); p.seg("x_body", (0, 15.8, 1.6), (0, 18.6, 6.6), 1, 3, blade(side="deep", seed=2), front=(0, 1, -.6), inf=THIN)       # back ridge
    # ---- tail: seven lengths, each on its own bone, so it can run like a whip
    Q = [V(0, 13.2, 1.4), V(0, 10.4, 6.2), V(.6, 7.2, 10.6), V(2.0, 4.9, 15.4), V(4.6, 4.2, 20.2), V(8.0, 5.4, 24.2), V(11.4, 8.6, 27.0)]; par = "x_body"
    def tail(k):
        sc = scales(k)
        def f(i, j, w, h, face): return belly(i, j, w, h, face) if face == "front" else ("g", 3 - i % 2) if j == 0 and face in ("left", "right", "back") else sc(i, j, w, h, face)
        return f
    for k, w in enumerate((5, 4, 4, 3, 3, 2)):
        n = f"tail_{k + 1}"; p.bone(n, Q[k], par); par = n; p.seg(n, Q[k], Q[k + 1], w, w, tail(k), front=(0, -1, -.2), back=.8, inf=.2 if k in (1, 3) else 0)
        if k in (1, 3): up = (Q[k] + Q[k + 1]) / 2 + (0, w / 2, 0); p.seg(n, up, up + (0, 4.6, 3.6), 1, 4, blade(side="deep", seed=k), front=(0, 1, -1), inf=THIN)
    d = unit(Q[6] - Q[5]); p.seg(par, Q[6] - d, Q[6] + d * 7.5, 5, 1, blade(seed=4), front=(0, -.4, 1), inf=THIN); p.save("primordial_dragon_parts")

def armour():
    p = Pieces()
    for n, v in (("armorBody", (0, 24, 0)), ("armorRightArm", (-5, 22, 0)), ("armorLeftArm", (5, 22, 0)), ("armorRightLeg", (-2, 12, 0)), ("armorLeftLeg", (2, 12, 0))): p.bone(n, v)
    A, G, B = "armorRightArm", "armorRightLeg", "armorBody"
    # shoulders: two scale plates over each other and one pearl blade
    p.add(A, (-8.8, 20.6, -2.5), (5, 4, 5), rim(scales(3, 1), (-1,)), .35, (0, 0, 14), (-6, 22, 0), both=True)
    p.seg(A, (-7.4, 24, 0), (-12.6, 28.6, 1.8), 1, 4, blade(side="deep", seed=1), front=(-.6, .6, -1), inf=THIN, both=True)
    # forearm: a thick scale sleeve, a big hand with three claws
    p.add(A, (-8.5, 13.6, -2.5), (5, 4, 5), rim(scales(1), (0,)), .1, both=True)
    for k, x in enumerate((-8.8, -6.5, -4.2)): p.add(A, (x, 7.0 + (k == 2) * .4, -3.2 + .5 * (k != 1)), (1, 6, 3), claw(), .2, (-16, 0, (10, 0, -10)[k]), (x + .5, 12.4, -1.5), both=True)
    # legs: thigh plate, clawed foot
    p.add(G, (-5.2, 7.2, -2.7), (3, 6, 5), rim(scales(4, 1), (-1,)), .1, (0, 0, 9), (-3, 12, 0), both=True)
    p.add(G, (-4.5, 0, -4.4), (5, 3, 7), rim(scales(2), (0,)), 0, both=True)
    toes = lambda i, j, w, h, f: (("g", 4 - (j == 0) if f == "front" else 3) if i % 2 == 0 else None) if f in ("front", "back", "top", "bottom") else ("g", 3)
    p.add(G, (-4.5, 0, -6.4), (5, 2, 2), toes, 0, both=True)
    p.save("primordial_dragon_armour")

if __name__ == "__main__": skin(); parts(); armour()

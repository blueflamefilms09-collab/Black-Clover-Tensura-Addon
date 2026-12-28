"""The black staff while Twilight Healing is cast: three monster shapes to pick from (PREVIEW, nothing goes into the mod).
The book: the staff turns into something horrible and gives off white healing fire. Same staff and grip as today, only the head changes.
python -B tools/weaponkit/greed_monster.py <model dir> <sheet.jpg>"""
import math, os, sys
from staffs import *
import all_run

IID = "black_sword_greed_staff"
P, BLACK_, DEEP, FLESH, TOOTH, FIRE = "FF5AA8", "2A2030", "3A2A40", "7A1A30", "EDE3CC", "F4FAFF"


def white(a, g, R):                                                        # lit all over: a white core fading to pale blue at the rim
    n = len(a)
    for r in range(n):
        k = min(1.0, abs((r + .5) / n * 2 - 1) * 1.25)
        c = [round(u + (v - u) * k) for u, v in zip((255, 255, 255), (105, 175, 255))]
        a[r, :, :3] = c; g[r] = (*c, 225)


def fire(w, x, y, h, k=5.0, z=0):                                           # a white healing flame
    curve(w, [(x, y), (x + h * .16, y + h * .34), (x - h * .12, y + h * .68), (x + h * .06, y + h)], k, FIRE, "flame", FIRE, 1.6, 8, z=z, lore=white, edge="ab")


def fang(w, p, q, r, z=0):
    w.rod(V3(p[0], p[1], z), V3(q[0], q[1], z), r, .15, TOOTH, "steel", "tooth", 4)


def eye(w, x, y, r, z=0):
    w.ball((x, y, z), r, "F4E0EC", "steel", "eye", 110)
    for f in (1, -1):
        w.ball((x, y, z + f * r * .72), r * .55, P, "steel", "iris", 235, rows=4)
        w.rod(V3(x, y - r * .42, z + f * r * 1.34), V3(x, y + r * .42, z + f * r * 1.34), r * .13, r * .13, "200812", "plain", "pupil", 4)


def bud(w, x, y, r, z):
    for f in (1, -1):
        w.ball((x, y, f * z), r, "F4E0EC", "steel", "eye", 0, rows=3); w.rod(V3(x, y - r * .7, f * (z + r)), V3(x, y + r * .7, f * (z + r)), r * .3, r * .3, P, "steel", "iris", 4, 235)


def maw(w):                                                                 # A: the horns split open into one huge mouth round the eye
    w.__class__ = N
    for s in (1, -1):
        jaw = [(s * 3, 150), (s * 30, 160), (s * 44, 190), (s * 36, 224), (s * 12, 244)]
        curve(w, jaw, 8.5, BLACK_, "horn", P, 6, 16)
        curve(w, [(s * 10, 156), (s * 30, 170), (s * 35, 195), (s * 28, 220), (s * 11, 236)], 6.5, FLESH, "horn", None, 7, 12)
        for (x, y), l in zip(((22, 163), (32, 177), (36, 194), (33, 210), (25, 224), (15, 234)), (13, 17, 19, 16, 13, 9)):
            fang(w, (s * x, y), (s * (x - l), y + (3 if y < 196 else -3)), 3.4)
        curve(w, [(s * 32, 166), (s * 46, 162), (s * 54, 150)], 3.6, DEEP, "horn", P, 3, 8)
    eye(w, 0, 196, 10.5)
    w.path([V3(x, y, z) for x, y, z in ((0, 154, 0), (-3, 170, 7), (4, 178, 9), (9, 166, 10), (7, 146, 8), (15, 130, 7))], 5.4, .8, "C0305A", "petal", "tongue", 6)
    fire(w, 0, 208, 52, 7); fire(w, -8, 206, 32, 4.4, 2); fire(w, 9, 208, 36, 4.4, -2)


def brood(w):                                                               # B: a swollen knot of black flesh, many eyes, tendrils wound round the staff
    w.__class__ = N
    w.rod(V3(0, 146), V3(0, 166), 7, 12, BLACK_, "bark", "neck", 8)
    w.ball((0, 180, 0), 21, BLACK_, "bark", "flesh", rows=4, squash=1.15)
    for x, y, r in ((16, 196, 11), (-18, 170, 10), (-9, 201, 9)): w.ball((x, y, 0), r, FLESH, "bark", "lump", rows=3)
    bud(w, 0, 182, 12, 14)
    for f in (1, -1): w.rod(V3(0, 173, f * 27), V3(0, 191, f * 27), 2.2, 2.2, "200812", "plain", "slit", 4)
    for x, y, r in ((-17, 198, 5.6), (19, 170, 6), (-21, 171, 4.6), (13, 207, 4.8)): bud(w, x, y, r, 15 if abs(x) < 14 else 11)
    for q in (((-14, 196), (-32, 214), (-28, 238)), ((14, 202), (30, 222), (46, 226)), ((2, 204), (-2, 226), (8, 246)), ((-20, 178), (-40, 180), (-50, 196)), ((20, 182), (38, 188), (44, 206))):
        curve(w, list(q), 5.4, BLACK_, "horn", None, 5, 7)
    for k in range(3):                                                      # tendrils creeping down, round and round the shaft
        a0 = 2 * math.pi * k / 3
        Q = [V3((14 - 9 * t) * math.cos(a0 + 7 * t), 168 - (44 + 12 * k) * t, (14 - 9 * t) * math.sin(a0 + 7 * t)) for t in np.linspace(0, 1, 11)]
        w.path(Q, 4.2, 1, FLESH, "bark", "tendril", 4)
    fire(w, -29, 228, 26, 4.8); fire(w, 9, 236, 32, 4.8)


def claw(w):                                                                # C: a demon's hand bursts out, the eye set in its palm; a fanged face below bites the staff
    w.__class__ = N
    w.ball((0, 152, 0), 14, BLACK_, "bark", "skull", rows=5, squash=1.05)
    for s in (1, -1):
        for f in (1, -1):
            w.ball((s * 6, 155, f * 11.5), 3.4, P, "steel", "glare", 240, rows=2)
            fang(w, (s * 6.5, 146), (s * 3.4, 129), 2.8, f * 8)
        curve(w, [(s * 11, 154), (s * 34, 160), (s * 40, 182)], 4.8, DEEP, "horn", None, 4, 8)
    w.rod(V3(0, 160), V3(0, 178), 8, 12, BLACK_, "bark", "wrist", 8)
    w.rod(V3(0, 176), V3(0, 212), 15, 21, BLACK_, "bark", "palm", 8)
    for x, lean, h in ((-15, -13, 40), (-5, -4, 54), (5, 4, 56), (15, 13, 44)):          # four fingers, the tips curling back in
        a = V3(x, 208); b = V3(x + lean * .8, 208 + h * .5, 2); c = V3(x + lean, 208 + h * .84, 4); t = V3(x + lean * .55, 208 + h, 8)
        w.path([a, b, c], 6, 3.8, BLACK_, "bark", "finger", 6); w.ball(tuple(b), 5.6, FLESH, "bark", "knuckle", rows=2)
        w.path([c, t, t + V3(-lean * .5, 7, 5)], 3.8, .2, "D8304A", "steel", "nail", 4, 120)
    a, b, c = V3(16, 180), V3(33, 192, 2), V3(41, 214, 4)                                   # the thumb
    w.path([a, b, c], 6.4, 4, BLACK_, "bark", "finger", 6); w.ball(tuple(b), 6, FLESH, "bark", "knuckle", rows=2); w.path([c, V3(40, 224, 8), V3(33, 232, 10)], 4, .2, "D8304A", "steel", "nail", 4, 120)
    bud(w, 0, 194, 10, 17)
    for f in (1, -1): w.rod(V3(0, 186, f * 28), V3(0, 202, f * 28), 1.9, 1.9, "200812", "plain", "slit", 4)
    fire(w, 0, 212, 50, 4.6); fire(w, -10, 212, 30, 3.4, 4); fire(w, 10, 212, 34, 3.4, -4)


FORMS = (("A: the open mouth", maw), ("B: the many eyes", brood), ("C: the demon hand", claw))

if __name__ == "__main__":
    import json
    from PIL import Image, ImageDraw, ImageFont
    out, dst = sys.argv[1:3]
    now = (os.path.join(V.A, "weapon_meshes", IID + ".txt"), os.path.join(V.A, "textures/entity/weapon", IID))
    all_run.mesh_of = lambda i: now                                        # today's staff gives the length, place and grip
    cards = [("Today", V.load(now[0]), now[1])]
    for k, (name, head) in enumerate(FORMS):
        all_run.RS[IID] = st(316, "221A28", "3A2A40", "6A2438", head)
        o = os.path.join(out, "abc"[k]); m, q = all_run.build(IID, o); print(name, q, "quads")
        cards.append((name, m, os.path.join(o, IID)))
    W_, H = 470, 1100
    span = max(np.ptp(m["quads"][1][m["quads"][0] != 2][..., 1]) * m["place"][3] * .7 for _, m, _ in cards) * 1.04   # one scale for all four
    sheet = Image.new("RGB", (len(cards) * W_, H + 46), (24, 26, 36)); d = ImageDraw.Draw(sheet); font = ImageFont.load_default(30)
    for k, (name, m, skin) in enumerate(cards):
        ys = m["quads"][1][m["quads"][0] != 2][..., 1]
        base = cards[0][1]["quads"][1][cards[0][1]["quads"][0] != 2][..., 1].min()                                    # butts on one line
        mid = base + span / (m["place"][3] * .7) / 2
        im = A.side(m, skin, .7, H, W_, span, zoom=(mid, 0), bg=(.16, .18, .25)).rotate(90, expand=True).convert("RGB")
        sheet.paste(im, (k * W_, 46)); d.text((k * W_ + 16, 8), name, fill=(255, 214, 110) if k else (220, 220, 220), font=font)
    sheet.save(dst, quality=92)

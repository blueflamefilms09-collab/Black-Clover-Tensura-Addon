"""The black staff while Twilight Healing is cast: three whole monster staffs to pick from (C is in the mod; A and B stay here).
The book: the staff turns into something horrible. Butt to tip is new; the hand keeps its place; the white fire is left to the game effect.
python -B tools/weaponkit/greed_monster.py <model dir> <sheet.jpg | --install>"""
import math, os, sys
from staffs import *
import all_run

IID = "black_sword_greed_staff"
P, BLACK_, DEEP, FLESH, TOOTH, CLAW = "FF5AA8", "2A2030", "3A2A40", "7A1A30", "EDE3CC", "D8304A"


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


def helix(y0, y1, r, turns, a0=0, n=17):
    return [V3(r * math.cos(a0 + turns * 2 * math.pi * t), y0 + (y1 - y0) * t, r * math.sin(a0 + turns * 2 * math.pi * t)) for t in np.linspace(0, 1, n)]


def grips(w):                                                               # where the hand sits on today's staff
    wrap(w, 45, 75, "4A1C28", 9); wrap(w, 93, 114, "4A1C28", 9)


# ---------------------------------------------------------------- A: a serpent wound round the staff, its mouth the head
def serpent(w):
    shaft(w, [(8, 3, 0), (150, 3.8, 0)], BLACK_, "bark", 6); grips(w)
    body = helix(6, 154, 7.4, 3, n=43)
    w.path(body, 2, 5.4, "5A1830", "bark", "serpent", 5)
    for i in range(2, 41, 3):                                               # bone fins along its back
        out = V3(body[i][0], 0, body[i][2]); out /= np.linalg.norm(out)
        w.rod(body[i] + out * 2, body[i] + out * (7 + i * .12) + V3(0, -6), 1.4 + i * .03, .15, TOOTH, "steel", "fin", 4)
    w.path([V3(x, y) for x, y in ((6, 8), (3, -6), (-8, -14), (-16, -8), (-12, 0))], 4, .3, "5A1830", "bark", "tail", 5)


def maw(w):
    for s in (1, -1):
        curve(w, [(s * 3, 150), (s * 30, 160), (s * 44, 190), (s * 36, 224), (s * 12, 244)], 8.5, BLACK_, "horn", P, 6, 16)
        curve(w, [(s * 10, 156), (s * 30, 170), (s * 35, 195), (s * 28, 220), (s * 11, 236)], 6.5, FLESH, "horn", None, 7, 12)
        for (x, y), l in zip(((22, 163), (32, 177), (36, 194), (33, 210), (25, 224), (15, 234)), (13, 17, 19, 16, 13, 9)):
            fang(w, (s * (x + 1.5), y), (s * (x - l), y + (3 if y < 196 else -3)), 3.6)
        curve(w, [(s * 32, 166), (s * 46, 162), (s * 54, 150)], 3.6, DEEP, "horn", P, 3, 8)
    eye(w, 0, 196, 10.5)
    curve(w, [(0, 170), (7, 154), (2, 138), (13, 124)], 6.5, "C0305A", "horn", None, 3, 12, z=-9)


# ---------------------------------------------------------------- B: a trunk of twisted flesh that opens eyes all the way down
def trunk(w):
    for k, c in enumerate((BLACK_, FLESH, BLACK_)):
        w.path(helix(4, 166, 3.6, 1.6, 2 * math.pi * k / 3, 14), 3, 4.6, c, "bark", "strand", 4)
    grips(w)
    for x, y in ((6, 32), (-7, 84), (6, 134)):
        w.ball((x * .6, y, 0), 6.4, FLESH, "bark", "lump", rows=2); bud(w, x, y, 4.4, 6.6)
    for q in (((-2, 12), (-13, 1), (-21, -13)), ((2, 12), (12, 0), (16, -16)), ((0, 8), (-2, -8), (3, -22))):   # roots
        w.path([V3(x, y) for x, y in q], 3.6, .3, FLESH, "bark", "root", 4)


def brood(w):
    w.ball((0, 180, 0), 21, BLACK_, "bark", "flesh", rows=4, squash=1.15)
    for x, y, r in ((16, 196, 11), (-18, 170, 10), (-9, 201, 9)): w.ball((x, y, 0), r, FLESH, "bark", "lump", rows=3)
    eye(w, 0, 182, 11.5, -16); w.ball((0, 182, 16), 11.5, "F4E0EC", "steel", "eye", 0, rows=3)
    w.rod(V3(0, 175, 28), V3(0, 189, 28), 2.2, 2.2, P, "steel", "iris", 4, 235)
    for x, y, r in ((-17, 198, 5.6), (19, 170, 6)): bud(w, x, y, r, 15 if abs(x) < 14 else 11)
    for q in (((-14, 196), (-32, 214), (-28, 238)), ((14, 202), (30, 222), (46, 226)), ((2, 204), (-2, 226), (8, 246)), ((-20, 178), (-40, 180), (-50, 196)), ((20, 182), (38, 188), (44, 206))):
        curve(w, list(q), 5.4, BLACK_, "horn", None, 5, 6)


# ---------------------------------------------------------------- C: a demon's arm: a spine for a staff, claws at the foot, the hand on top
def spine(w):
    shaft(w, [(8, 2.8, 0), (146, 3.2, 0)], FLESH, "bark", 6); grips(w)
    for i, y in enumerate((12, 26, 79, 118, 132)):                          # vertebrae, in the gaps between the grips
        w.rod(V3(0, y), V3(0, y + 11), 6.4, 4.2, BLACK_, "bark", "bone", 6)
        for s in (1, -1): w.rod(V3(s * 4, y + 6), V3(s * (14 - 3 * ((i + (s > 0)) % 2)), y - 2), 2.4, .15, TOOTH, "steel", "spur", 4)
    w.path(helix(10, 146, 5.8, 2.5, n=23), 1.3, 1.3, "B02848", "plain", "sinew", 4)
    w.rod(V3(0, 143), V3(0, 152), 4, 9, BLACK_, "bark", "forearm", 8)
    for q in ((V3(-3, 12), V3(-13, 2), V3(-9, -16)), (V3(3, 12), V3(13, 2), V3(9, -16)), (V3(0, 10), V3(0, -4, -9), V3(0, -18, -3))):
        w.path(list(q), 3.6, .2, CLAW, "steel", "nail", 4, 120)


def claw(w):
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
        w.path([c, t, t + V3(-lean * .5, 7, 5)], 3.8, .2, CLAW, "steel", "nail", 4, 120)
    a, b, c = V3(16, 180), V3(33, 192, 2), V3(41, 214, 4)                                   # the thumb
    w.path([a, b, c], 6.4, 4, BLACK_, "bark", "finger", 6); w.ball(tuple(b), 6, FLESH, "bark", "knuckle", rows=2); w.path([c, V3(40, 224, 8), V3(33, 232, 10)], 4, .2, CLAW, "steel", "nail", 4, 120)
    eye(w, 0, 194, 10, -14); w.ball((0, 194, 14), 10, "F4E0EC", "steel", "eye", 0, rows=3)      # the full eye in front, a plain one behind
    w.rod(V3(0, 188, 25), V3(0, 200, 25), 2, 2, P, "steel", "iris", 4, 235)


def full(body, head, L=196, turn=False):
    def g():
        w = Weapon(316); w.__class__ = N; body(w); head(w)
        if turn:                                                            # a quarter turn about the staff: held, the drawing's face looks forward
            w.q = [(*q[:3], [np.array((p[2], p[1], -p[0])) for p in q[3]], *q[4:]) for q in w.q]
        return w, L                                                         # a longer L draws the whole staff smaller
    return g


FORMS = (("A: the serpent mouth", full(serpent, maw)), ("B: the many eyes", full(trunk, brood)), ("C: the demon arm", full(spine, claw)))

def install(out):
    """C, the demon arm (owner's pick), written into the mod beside today's staff."""
    import shutil
    cur = os.path.join(V.A, "weapon_meshes", IID + ".txt")
    all_run.mesh_of = lambda i: (cur, os.path.join(V.A, "textures/entity/weapon", IID)); all_run.RS[IID] = full(spine, claw, L=262, turn=True)
    all_run.build(IID, out)
    lines = open(os.path.join(out, IID + ".txt")).read().split("\n")
    lines[0] = "# made by tools/weaponkit/greed_monster.py --install"
    lines.insert(3, next(l for l in open(cur).read().split("\n") if l.startswith("fpgrip ")))
    open(os.path.join(V.A, "weapon_meshes", IID + "_monster.txt"), "w").write("\n".join(lines))
    for n in ("", "_glow"): shutil.copy(os.path.join(out, IID + n + ".png"), os.path.join(V.A, "textures/entity/weapon", IID + "_monster" + n + ".png"))


if __name__ == "__main__":
    from PIL import Image, ImageDraw, ImageFont
    out, dst = sys.argv[1:3]
    if dst == "--install": install(out); sys.exit()
    now = (os.path.join(V.A, "weapon_meshes", IID + ".txt"), os.path.join(V.A, "textures/entity/weapon", IID))
    all_run.mesh_of = lambda i: now                                        # today's staff gives the length, place and grip
    cards = [("Today", V.load(now[0]), now[1])]
    for k, (name, make) in enumerate(FORMS):
        all_run.RS[IID] = make
        o = os.path.join(out, str(k)); m, q = all_run.build(IID, o); print(name, q, "quads")
        cards.append((name, m, os.path.join(o, IID)))
    W_, H = 470, 1100
    ys = [m["quads"][1][m["quads"][0] != 2][..., 1] for _, m, _ in cards]; k_ = cards[0][1]["place"][3] * .7
    base, span = min(y.min() for y in ys), (max(y.max() for y in ys) - min(y.min() for y in ys)) * k_ * 1.04      # one scale for all
    sheet = Image.new("RGB", (len(cards) * W_, H + 46), (24, 26, 36)); d = ImageDraw.Draw(sheet); font = ImageFont.load_default(30)
    for k, (name, m, skin) in enumerate(cards):
        im = A.side(m, skin, .7, H, W_, span, zoom=(base + span / k_ / 2 - .02 * span / k_, 0), bg=(.16, .18, .25)).rotate(90, expand=True).convert("RGB")
        sheet.paste(im, (k * W_, 46)); d.text((k * W_ + 16, 8), name, fill=(255, 214, 110) if k else (220, 220, 220), font=font)
    sheet.save(dst, quality=92)

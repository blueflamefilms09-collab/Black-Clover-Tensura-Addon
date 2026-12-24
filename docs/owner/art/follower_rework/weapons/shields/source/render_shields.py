"""Shield renders, before and after: <python with bpy> render_shields.py audit | view <id> <view | +view (after only)>... | sheets      -> ../renders, ../*.png
The camera, light, figure and hand transforms are the ones of ../../aegis_regalia/source/render.py (Blender Cycles drawing the mod-format mesh files with the game's formula).
Not a screenshot of the game."""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "../../aegis_regalia/source"))
import render as R
import numpy as np
from PIL import Image, ImageDraw, ImageFont
R.MODEL = os.path.join(HERE, "../model")
OUT = os.path.join(HERE, "../renders")
IDS = ["magebane_shield", "legendary_shield", "aegis_of_the_abyss", "celestial_support", "heros_shield", "thunder_shield", "up/calamity_wave_aegis", "hylian_hero_shield",
       "bastion_aegis", "monolith_shield", "timekeepers_bulwark", "shishou_shield", "black_sword_greed_shield"]
FORMS = ["legendary_shield_curse"] + ["legendary_shield__" + f for f in "light_metal_shield soul_eater_shield leaf_shield slime_shield zombie_shield egg_shield needle_shield orange_balloon_shield chimera_viper_shield".split()]
NPC = "last_bulwark"


def load(path):
    M = dict(q=[], orbit={}, glow=(0xFFFFFF, .1, .6, 1), grip=None)
    for line in open(path):
        v = line.split()
        if not v or v[0] == "#": continue
        if v[0] == "place": M["place"] = [float(x) for x in v[1:]]
        elif v[0] == "gripxyz": M["grip"] = [float(x) for x in v[1:]]
        elif v[0] == "orbit": M["orbit"][int(v[1])] = [float(x) for x in v[2:]]
        elif v[0] == "q": M["q"].append((int(v[1]), np.array(v[2:22], float).reshape(4, 5), np.array(v[22:25], float)))
        elif v[0] == "qn":                                                   # one normal a vertex; the picture uses their mean
            a = np.array(v[2:34], float).reshape(4, 8)
            n = a[:, 5:].sum(0)
            M["q"].append((int(v[1]), a[:, :5], n / (np.linalg.norm(n) or 1)))
    return M


R.load = load


def pose(item, new, block, first):
    M = load(R.paths(item, new)[0])
    f = os.path.join(R.A, "models/item", item.split("/")[-1] + ("_blocking" if block else "") + ".json")
    if not os.path.exists(f): f = os.path.join(R.A, "models/item/thunder_shield%s.json" % ("_blocking" if block else ""))
    d = json.load(open(f))["display"][("first" if first else "third") + "person_righthand"]
    return (R.PS.first_person(d, False) if first else R.PS.third_person(d, False, block)) @ R.fit_shield(M, first)


def view(item, new, name, time=9):
    if name in ("front", "side", "three", "back", "noaura", "detail"):
        M = load(R.paths(item, new)[0])
        P = np.concatenate([p[:, :3] for l, p, _ in M["q"] if l < 3])
        lo, hi = P.min(0), P.max(0)
        k = min(1.1 / (hi[0] - lo[0]), 1 / (hi[1] - lo[1]))                   # the size the game fits it to (ShieldFrame)
        q = R.weapon(item, new, R.S(k, k, k) @ R.T(*-(lo + hi) / 2), time=time, aura=name != "noaura")
        if name == "detail": return R.shot(q, R.around(30, 14, 3, (0, .06, 0)), (0, .06, 0), 0, (640, 640), ortho=.62)
        yaw = {"front": 0, "noaura": 0, "side": 90, "three": 35, "back": 180}[name]
        return R.shot(q, R.around(yaw, 10 if name == "three" else 0, 5, (0, 0, 0)), (0, 0, 0), 0, (500, 560), ortho=1.36)
    block, first = "block" in name, name.startswith("first")
    if first: return R.shot(R.weapon(item, new, pose(item, new, block, True), time=time), (0, 0, 0), (0, 0, -1), 70, (800, 450), bg=(.42, .5, .58))
    q = R.figure(NPC, block) + R.weapon(item, new, pose(item, new, block, False), time=time)
    eye = (-1.5, 1.6, 4.7) if block else (-2.6, 1.75, 4.2)
    return R.shot(q, eye, (-.12, 1.0, .1), 31, (560, 680), bg=(.52, .64, .78) if "day" in name else (.17, .18, .23))


def quads(item, new=False):
    n = {}
    for l, _, _ in load(R.paths(item, new)[0])["q"]: n[l] = n.get(l, 0) + 1
    return n


def grid(path, title, tiles, cols):
    """tiles: (label, image)."""
    F, G = ImageFont.load_default(20), ImageFont.load_default(15)
    w, h = max(i.width for _, i in tiles) + 8, max(i.height for _, i in tiles) + 32
    s = Image.new("RGB", (w * cols + 8, 64 + h * -(-len(tiles) // cols)), (12, 12, 18))
    d = ImageDraw.Draw(s)
    d.text((10, 6), title, fill=(255, 236, 190), font=F)
    d.text((10, 34), "Offline Blender render of the mesh files with the game's light formula. Not a game screenshot; nothing new here is in the mod.", fill=(170, 172, 184), font=G)
    for k, (t, i) in enumerate(tiles):
        x, y = 8 + k % cols * w, 64 + k // cols * h
        d.text((x + 4, y + 4), t, fill=(236, 236, 240), font=G)
        s.paste(i, (x, y + 24))
    s.save(path, optimize=True)


def audit():
    half = lambda i: i.resize((i.width * 3 // 5, i.height * 3 // 5), Image.LANCZOS)
    for name, ids in (("audit_current_shields", IDS), ("audit_current_legendary_forms", FORMS)):
        t = []
        for i in ids:
            if name.endswith("shields"):
                t += [("%s (%d quads)" % (i, sum(quads(i).values())), half(view(i, False, "front"))), ("three quarter", half(view(i, False, "three"))), ("raised", half(view(i, False, "hold_block")))]
            else: t += [("%s (%d)" % (i[16:].strip("_"), sum(quads(i).values())), half(view(i, False, "front"))), ("three quarter", half(view(i, False, "three")))]
        grid(os.path.join(HERE, "..", name + ".png"), "Shields in the mod today" if "forms" not in name else "Legendary Shield: its other forms today", t, 6)


NAMES = {"aegis_of_the_abyss": "Aegis of the Abyss", "heros_shield": "Hero's Shield", "thunder_shield": "Thunder Shield"}
VIEWS = [("front", "front"), ("three", "three quarter"), ("side", "side"), ("back", "back"), ("hold_block", "raised"), ("hold", "lowered"), ("first_block", "first person, raised")]


def sheets():
    """One before / after sheet a shield from the single renders, and the overview."""
    pic = lambda i, v, w: Image.open(os.path.join(OUT, "%s_%s_%s.png" % (i, v, w)))
    fit = lambda im, hh: im.resize((im.width * hh // im.height, hh), Image.LANCZOS)
    for i, n in NAMES.items():
        t = [("%s %s" % (w.upper(), lab), fit(pic(i, v, w), 400)) for w in ("before", "after") for v, lab in VIEWS[:6]]
        t += [("%s %s" % (w.upper(), VIEWS[6][1]), fit(pic(i, "first_block", w), 200)) for w in ("before", "after")] + [("AFTER close", fit(pic(i, "detail", "after"), 356)), ("AFTER, glow cards off", fit(pic(i, "noaura", "after"), 400)), ("AFTER, day sky", fit(pic(i, "hold_block_day", "after"), 400))]
        grid(os.path.join(HERE, "..", i + "_before_after.png"), "%s: before %d quads, after %d" % (n, sum(quads(i).values()), sum(quads(i, True).values())), t, 6)
    grid(os.path.join(HERE, "..", "overview_before_after.png"), "The three remade shields", [("%s %s" % (w.upper(), n), fit(pic(i, v, w), 480)) for v in ("front", "hold_block") for i, n in NAMES.items() for w in ("before", "after")], 6)


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    if sys.argv[1] == "audit": audit()
    elif sys.argv[1] == "sheets": sheets()
    elif sys.argv[1] == "view":                                              # view <id> <view> ...   (+view: after only)
        for v in sys.argv[3:]:
            for new in ((True,) if v[0] == "+" else (False, True)):
                view(sys.argv[2], new, v.lstrip("+")).save(os.path.join(OUT, "%s_%s_%s.png" % (sys.argv[2], v.lstrip("+"), "after" if new else "before")))

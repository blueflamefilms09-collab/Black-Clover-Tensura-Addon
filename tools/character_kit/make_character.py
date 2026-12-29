"""The character creator as a command: pick a race, hair, eyes, outfit and wings, get a skin (.png), a picture from four sides and a 3D file (.glb) with joints and clips (Idle, Walk, and Fly with wings).
  python3 make_character.py --list
  python3 make_character.py --name Aria --race elf --hair "Hime cut" --hair-colour "#3a2f58" --eyes "#2c5fa8" --outfit Paladin --out my_characters
  python3 make_character.py --name Vex --race daemon --hair Undercut --outfit "Hex sorcerer" --main "#2b2233" --wings daemon
  python3 make_character.py --all --out ../../characters_3d          every ready character of this kit
Needs: pip install "pillow>=10.1" numpy"""
import argparse, contextlib, io, json, math, os, sys, tempfile
import numpy as np
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, "..", "..")); LOOKS = os.path.join(ROOT, "docs", "previews", "avatar_looks"); TMP = tempfile.mkdtemp(); os.environ.setdefault("AVATAR_TMP", TMP)
sys.path[:0] = [HERE, os.path.join(LOOKS, "styles"), os.path.join(ROOT, "npc_skin_guide", "tools")]
from PIL import Image
import make_styles as S, make_hair2 as H2, make_hair3 as H3, make_hair_sway as SW, make_classes as C1, make_classes2 as C2, make_classes3 as C3, make_classes4 as C4, make_sorcerers as CS, make_armours as A1, make_armours2 as A2, make_wings as DW, make_harpy_wings as HW
from skin_kit import ramp, Armour
from heads import paint_head
from skin_render import skin_quads, geo_quads, turnaround, PARTS
from glb import Model, FPS

F = np.array([1, 1, -1]) / 16
JOINT = {"head": (0, 24, 0), "body": (0, 24, 0), "arm_r": (-5, 22, 0), "arm_l": (5, 22, 0), "leg_r": (-1.9, 12, 0), "leg_l": (1.9, 12, 0)}
BONE = {v: k[2:] for k, v in Armour.KIT.items()} | {"x_" + k: k for k in JOINT}
def corners(q): p, U, V, _, tex, (u, v, w, h) = q; return np.stack([p, p + U, p + U + V, p + V]) * F, [(u, v), (u + w, v), (u + w, v + h), (u, v + h)], tex

# ---------------------------------------------------------------- what there is to pick from
def races():
    """the race table of the three body scripts: skin colours, face and the 3D pieces (ears, horns, tusks, beards)"""
    out = {}
    for f in ("make_bodies.py", "make_bodies2.py", "make_bodies3.py"):
        path = os.path.join(LOOKS, "bodies", f); g = {"__file__": path, "__name__": "kit"}; exec(compile(open(path, encoding="utf8").read().split("\nsheet = []")[0], path, "exec"), g)
        for name, s, boxes, cols in g["LOOKS"]: out[name] = (s, boxes, cols, g["pieces"])
    return out
HAIR = {n: (h, e) for n, h, e, *_ in list(S.HAIRS) + H2.GROUP1 + H3.GROUP2}
OUTFIT = {n: (f, c) for n, f, c in S.OUTFITS if f} | {n: (f, c) for g in (C1.GROUP1, C2.GROUP2, C3.GROUP3, C4.GROUP4) for n, f, c, *_ in g}
OUTFIT |= {n if "sorcerer" in n.lower() else n + " sorcerer": (f, c) for n, f, c, *_ in next(v for k, v in vars(CS).items() if k.isupper() and isinstance(v, list) and v and isinstance(v[0], tuple) and callable(v[0][1]) and v is not C1.GROUP1 and v is not C2.GROUP2)}
ARMOUR = {n: (f, A1.U) for n, f, *_ in A1.SETS + A2.SETS2}
STANDARD = {"human": "Short", "elf": "Soft", "orc": "Short", "ogre": "Spiky", "beastfolk": "Bob", "daemon": "Side-swept", "lizardman": "Layered", "goblin": "Short", "merfolk": "Soft", "harpy": "Layered", "slime": "Bob", "dwarf": "Spiky", "giant": "Spiky", "wight": "Short", "vampire": "Side-swept"}

# ---------------------------------------------------------------- one character
def sway(m, node, deg, period, late=0):
    """idle swing of a hanging piece: 12 seconds, so that every period fits a whole number of times"""
    turns = max(1, round(12 / period)); t = np.arange(0, 12.01, .25); m.clip("Idle", node, t, [np.array(deg) * math.sin(2 * math.pi * (x * turns / 12 - late)) for x in t])
def walk(m, node, deg, late=0, base=0):
    t = np.arange(0, 1.01, .125); m.clip("Walk", node, t, [np.array(deg) * math.sin(2 * math.pi * (x - late)) + np.array((base, 0, 0)) for x in t])
def limbs(m):
    m.node("root")
    for k, p in JOINT.items(): m.node(k, np.array(p) * F, "root" if k in ("body", "leg_r", "leg_l") else "body")
    for k, a in (("leg_r", 34), ("leg_l", -34), ("arm_r", -28), ("arm_l", 28)): walk(m, k, (a, 0, 0))
    sway(m, "arm_r", (0, 0, -1.6), 4); sway(m, "arm_l", (0, 0, 1.6), 4); sway(m, "head", (1.2, 0, 0), 6)
def add(m, node, quads):
    for q in quads: m.quad(node, *corners(q))
def body(m, img, slim=False):
    q = skin_quads(img, slim)
    for i, k in enumerate(PARTS): add(m, k, q[12 * i:12 * i + 12])
def per_box(geo, img):
    """(limb, the box's own data, its six faces)"""
    q = geo_quads(geo, img); bones = json.load(open(geo, encoding="utf8"))["minecraft:geometry"][0]["bones"]; boxes = [(BONE.get(b["name"], "body"), c) for b in bones for c in b.get("cubes", [])]; assert len(q) == 6 * len(boxes)
    return [(limb, c, q[6 * i:6 * i + 6]) for i, (limb, c) in enumerate(boxes)]
def dress(m, boxes, what):
    """a cape or a long cloth (thin, tall, on the back) hangs on a joint of its own, everything else sits still on its limb"""
    n = 0
    for limb, c, quads in boxes:
        w, h, d = c["size"]
        if limb == "body" and d <= 1 and h >= 8 and c["origin"][2] >= 1.5:
            P = np.concatenate([corners(q)[0] for q in quads]); top = P[P[:, 1] > P[:, 1].max() - .08].mean(0); node = m.node(f"{what}_cape_{n}", top, "body"); add(m, node, quads); sway(m, node, (2.5, 0, .8), 4, .06 * n); walk(m, node, (4, 0, 0), .1, 12); n += 1
        else: add(m, limb, quads)
def hair(m, name, boxes):
    """long styles: every strand is a chain of joints, each hinged where the piece above it ends"""
    strands = SW.STYLES.get(name, (0, []))[1]; quads = [b[2] for b in boxes]; moving = {i for s, _ in strands for i in s} | {j for v in SW.RIDES.get(name, {}).values() for j in v}
    for i, b in enumerate(quads):
        if i not in moving: add(m, "head", b)
    for k, (s, how) in enumerate(strands):
        up = "head"
        for i, b in enumerate(SW.chain(quads, name, s)):
            P = np.concatenate([corners(q)[0] for q in b]); up = m.node(f"hair_{k}_{i}", P[P[:, 1] > P[:, 1].max() - .075].mean(0), up); add(m, up, b); sway(m, up, (2, 0, 2.4), 3.5, .1 * k + .12 * i); walk(m, up, (3, 0, 3), .1 * i, (14 if how == "back" else 4) if i == 0 else 3)
def wings(m, kind):
    """one mesh with shapes instead of joints, because the skin between the fingers stretches: 'folded' and twelve moments of one wing beat (clip Fly)"""
    if kind == "daemon": make = lambda p: DW.wing(*p)
    else: img, at = HW.sheet(HW.PINK); tex = np.asarray(img); make = lambda p: HW.wing(*p, tex, at)
    W = DW if kind == "daemon" else HW; node = m.node("wings", np.array((0, 20.5, 2.6)) * F, "body"); base = make(W.OPEN); shapes = [("folded", make(W.FOLD))] + [(f"beat_{k}", make(DW.flap(k / 12)[0])) for k in range(12)]; keep = []
    for i, q in enumerate(base):
        n = len(m.nodes[node]["quads"]); m.quad(node, *corners(q))
        if len(m.nodes[node]["quads"]) > n: keep.append(i)
    m.morphs[node] = [(n, [corners(q[i])[0] for i in keep]) for n, q in shapes]; t = np.arange(13) / 12
    m.clips["Fly"] = [(node, "weights", t, np.array([[0] + [float(j == k % 12) for j in range(12)] for k in range(13)]).ravel())]
    for n in ("Idle", "Walk"): m.clips.setdefault(n, []).append((node, "weights", [0., 1.], np.array([[1.] + [0.] * 12] * 2).ravel()))

def character(name, out, race="human", style=None, hair_colour=None, eyes=None, outfit=None, colours=None, wing=None, hat=True, table={}):
    """writes <name>.glb, <name>_skin.png and <name>.png; returns the picture"""
    if not table: table.update(races())
    rs, boxes, cols, pieces = table[race]; own = style is None and outfit is None; style = style or STANDARD[race]; what = (OUTFIT | ARMOUR).get(outfit); c = list(what[1] if what else ("#3f6a8a", "#d8d6c0", "#d9a93c", "#46382c", "#5a4632"))
    for i, x in enumerate(colours or ()): c[i] = x or c[i]
    skin = rs.mats["s"]; h = hair_colour or "#%02x%02x%02x" % tuple(rs.mats["h"][2]); e = eyes or "#2c5fa8"; look = (e, "#%02x%02x%02x" % tuple(ramp(e)[4])); head, extra = HAIR[style]; q = []; m = Model(name); limbs(m)
    if own and not (hair_colour or eyes): s = rs
    else:
        s = S.base(c, skin, h, head, look, rs.slim and not what); s.mats["u"] = [tuple(int(x * .78) for x in t) for t in s.mats["h"]]; s.mats.setdefault("w", ramp("#e2ddcf", .8)); paint_head(s, head, *look, "#33303c", "#b4b6c6")
        if not what: s.img.paste(rs.img.crop((0, 16, 64, 64)), (0, 16))
    worn = what[0](s) if what else None; extra = None if s is rs else extra
    def piece(a, label):
        stem = os.path.join(TMP, label); a.save(stem, kit=True); b = per_box(stem + ".geo.json", a.img); return b
    covered = False
    if worn:
        b = piece(worn, "outfit")
        if not hat: b = [x for x in b if x[0] != "head"]
        covered = any(l == "head" and max(corners(f)[0][:, 1].max() for f in k) > 32.3 / 16 for l, _, k in b); dress(m, b, "outfit"); q += [f for x in b for f in x[2]]
    if extra:
        b = piece(extra(s), "hair")
        if covered:                                                       # under a hat only the hanging hair is left
            flat = lambda x: (*x[:2], [] if max(corners(f)[0][:, 1].max() for f in x[2]) > 31.5 / 16 else x[2]); b = [flat(x) for x in b]
        if covered and any(not x[2] for x in b): [add(m, "head", x[2]) for x in b]
        else: hair(m, style, b)
        q += [f for x in b for f in x[2]]
    if boxes: b = piece(pieces(s, boxes, cols), "race"); dress(m, b, "race"); q += [f for x in b for f in x[2]]
    body(m, s.img, s.slim); q = skin_quads(s.img, s.slim) + q
    if wing: wings(m, wing); W = DW.wing(*DW.OPEN) if wing == "daemon" else HW.wing(*HW.OPEN, np.asarray(HW.sheet(HW.PINK)[0]), HW.sheet(HW.PINK)[1]); q += W
    return write(m, out, s.img, q, 84 if wing else 34)
def write(m, out, skin, quads, wide=34):
    os.makedirs(out, exist_ok=True); stem = os.path.join(out, m.name.lower().replace(" ", "_").replace("-", "_")); m.save(stem + ".glb"); skin.save(stem + "_skin.png")
    pic = turnaround(quads, 10, size=(wide, 46), center=(0, 19, 0), yaws=(0, 35, 90, 180)).convert("RGB"); pic.save(stem + ".png"); return pic

# ---------------------------------------------------------------- the ready ones
def follower(card, out):
    """one of the sixteen big Gacha characters, with weapon, light and its own moving parts (tools/followers/bake_looks.py knows them)"""
    sys.path.insert(0, os.path.join(ROOT, "tools", "followers")); import bake_looks as B
    k = B.Look(card); m = Model(card); limbs(m); names = []; world = [k.pivot[l] * F for l in B.LIMBS]; MODE = ("solid", "glow", "add")
    for i, g in enumerate(k.groups):
        limb = B.LIMBS[g["limb"]]
        if i < 6: names.append(limb); continue
        n = f"{g['name'] or 'part'}_{i}"; m.node(n, g["pivot"], names[g["parent"]] if g["parent"] is not None and g["parent"] >= 0 else limb); names.append(n)
        if any(g["sway"]): sway(m, n, np.array(g["sway"]) * (-1, 1, 1), g["T"] / FPS, g["late"] / g["T"])
        elif g["speed"]:                                                 # turns for ever: whole turns in twelve seconds
            t = np.arange(0, 12.01, .5); turns = max(1, round(abs(g["speed"]) * 240 / 360)) * np.sign(g["speed"]); ax = np.array(g["axis"], float); ax /= np.linalg.norm(ax)
            a = 2 * np.pi * turns * t / 12; m.clips["Idle"].append((n, "rotation", t, [np.append(ax * np.sin(x / 2), np.cos(x / 2)) for x in a]))
    body(m, Image.open(k.at(k.spec["skin"])), k.slim)
    for mode, _, grp, p, uv, img, _, _ in k.quads: m.quad(names[grp], p * B.FLIP + k.pivot[B.LIMBS[k.groups[grp]["limb"]]] * F, uv, k.images[img][1], MODE[mode])
    os.makedirs(out, exist_ok=True); m.save(os.path.join(out, card + ".glb"))
def painted(name, skin, geo, out, slim=False):
    """a painted skin with its 3D pieces, as two files"""
    m = Model(name); limbs(m); img = Image.open(skin); b = per_box(geo, Image.open(geo.replace(".geo.json", ".png"))); body(m, img, slim); dress(m, b, name); return write(m, out, img, skin_quads(img, slim) + [f for x in b for f in x[2]])
def geo_model(name, geo, tex, out, glow=None):
    """a whole model file with bones of its own (Miren)"""
    g = json.load(open(geo, encoding="utf8"))["minecraft:geometry"][0]["bones"]; img = Image.open(tex); m = Model(name)
    for b in g: m.node(b["name"], np.array(b.get("pivot", (0, 0, 0))) * F, b.get("parent"))
    others = {b["name"] for b in g}
    for b in g:
        add(m, b["name"], geo_quads(geo, img, others - {b["name"]}))
        if glow:
            for q in geo_quads(geo, Image.open(glow), others - {b["name"]}): p, uv, t = corners(q); m.quad(b["name"], p + q[3] * F * .03, uv, t, "glow")
        if b["name"].startswith(("hair", "cape")): sway(m, b["name"], (3, 0, 2), 3.5, .07 * len(b["name"]) + .1 * int(b["name"][-1]))
    q = geo_quads(geo, img); return write(m, out, img, q, 60)
def everything(out):
    say = lambda *a: print(*a, file=sys.stderr, flush=True)
    for r in STANDARD: character(r, os.path.join(out, "races"), race=r, wing={"daemon": "daemon", "harpy": "harpy"}.get(r)); say(r)
    for i, h in enumerate(HAIR): character(h, os.path.join(out, "hair"), style=h, hair_colour=("#6a4630", "#2b2a35", "#d9bb6a", "#c96a9a", "#d8d6de", "#a8402c", "#3a4fa8")[i % 7]); say(h)
    who = {n: (head, hc, iris) for g in (C1.GROUP1, C2.GROUP2, C3.GROUP3, C4.GROUP4) for n, _, _, head, hc, iris in g} | {n: (h, hc, i) for n, _, h, hc, i in A1.SETS + A2.SETS2}; face = {h: n for n, (h, e) in HAIR.items() if not e} | {"asta": "Spiky"}
    for kind, t in (("outfits", OUTFIT), ("armours", ARMOUR)):
        for n in t: head, hc, iris = who.get(n, ("folgen", "#6a4630", "#2c5fa8")); character(n, os.path.join(out, kind), style=face.get(head, "Short"), hair_colour=hc, eyes=iris, outfit=n); say(n)
    sys.path.insert(0, os.path.join(ROOT, "tools", "followers")); import bake_looks as B
    for c in B.L: follower(c, os.path.join(out, "gacha")); say(c)
    X = os.path.join(ROOT, "npc_skin_guide", "examples"); W = os.path.join(LOOKS, "bodies", "tower"); thin = lambda p: Image.open(p).convert("RGBA").getpixel((54, 24))[3] == 0          # slim arms leave the 15th column of the arm empty
    for n, g in (("asta", "pmx_asta_spikes"), ("noelle", "pmx_noelle_tails"), ("charlotte", "pmx_charlotte_armour")): p = os.path.join(X, n + ".png"); painted(n, p, os.path.join(X, g + ".geo.json"), os.path.join(out, "black_clover"), thin(p)); say(n)
    for n in sorted(f[:-4] for f in os.listdir(W) if f.startswith("tower_")): p = os.path.join(W, n + ".png"); painted(n, p, os.path.join(W, f"pmx_{n}.geo.json"), os.path.join(out, "tower"), thin(p)); say(n)
    M = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse"); e = os.path.join(M, "textures", "entity", "summon_miren_new"); geo_model("miren", os.path.join(M, "geo", "entity", "summon_miren_new.geo.json"), e + ".png", os.path.join(out, "miren"), e + "_glowmask.png"); say("miren")

if __name__ == "__main__":
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter); a = ap.add_argument
    a("--list", action="store_true"); a("--all", action="store_true"); a("--name", default="character"); a("--race", default="human", choices=list(STANDARD)); a("--hair", choices=list(HAIR)); a("--hair-colour"); a("--eyes"); a("--outfit", choices=list(OUTFIT | ARMOUR)); a("--no-hat", action="store_true")
    a("--main"); a("--second"); a("--trim"); a("--trousers"); a("--boots"); a("--wings", choices=("daemon", "harpy")); a("--out", default="my_characters"); o = ap.parse_args()
    if o.list:
        for t, d in (("races", STANDARD), ("hair", HAIR), ("outfits", OUTFIT), ("armours", ARMOUR), ("wings", ("daemon", "harpy"))): print(f"{t} ({len(d)}):", ", ".join(d))
    elif o.all: everything(o.out)
    else: character(o.name, o.out, o.race, o.hair, o.hair_colour, o.eyes, o.outfit, (o.main, o.second, o.trim, o.trousers, o.boots), o.wings, not o.no_hat); print("written to", os.path.abspath(o.out))

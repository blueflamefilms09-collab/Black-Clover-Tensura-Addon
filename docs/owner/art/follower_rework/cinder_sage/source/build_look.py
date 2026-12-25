"""Cinder Sage rework, PREVIEW ONLY: skin, hair and robe pieces, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (the rule 15 fallback, not Blockbench, not Blender).
Base = the look that is in the mod today (shipped/): its skin, its cubes and its pixels stay; everything else is added on top. Where a shipped cube had to move, MOVED says so.
Run: python3 -B build_look.py      writes ../model/"""
import json, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
from skin_kit import Armour, face_rects, ramp, hexrgb
from PIL import Image

EMBER = ["#7a2412", "#c2431a", "#ff7a2a", "#ffa63e", "#ffd876"]
HAIR = [hexrgb(c) for c in ("#85818f", "#a9a5b4", "#c9c6d2", "#e4e2ea", "#f8f7fb")]
MATS = {"h": HAIR, "c": ramp("#3a333c", 1.1), "p": ramp("#5a4656", 1.1), "r": ramp("#9c2c30", 1.15), "e": EMBER, "x": ["#5e1c10", "#7a2412", "#96301a", "#b23c1a", "#c2431a"], "g": ramp("#c0913f", 1.1),
        "l": ramp("#6b3f2a", 1.1), "q": ramp("#dcc59a", .8), "t": ramp("#a98a62", .5), "b": ramp("#8f6a34", 1.1), "o": ramp("#7a3a2c", 1.1), "k": ramp("#1f1a20", 1.2)}
SHIP = os.path.join(HERE, "shipped")

def skin():
    """the shipped skin. One change: the burnt sleeve hem on the arm (gold line, overlay hem) sits 2 to 3 pixels higher, so that the hand is bare and can be seen round the staff."""
    s = Image.open(os.path.join(SHIP, "skin.png")).convert("RGBA")
    for x, y in ((40, 16), (32, 48)):                         # base arms: hand rows 10, 11 also fill row 9; the gold line of row 9 goes to row 8
        r = lambda j: s.crop((x, y + 4 + j, x + 16, y + 5 + j)); gold, hand = r(9), r(10); s.paste(gold, (x, y + 12)); s.paste(hand, (x, y + 13))
    for x, y in ((40, 32), (48, 48)): hem = s.crop((x, y + 13, x + 16, y + 16)); s.paste((0, 0, 0, 0), (x, y + 13, x + 16, y + 16)); s.paste(hem, (x, y + 9))
    s.save(os.path.join(OUT, "cinder_sage.png"))

def burn(w, h, base, miss, trim=None):
    """a hanging cloth with a burning hem, in order: cloth, charred row, thin ember line, a few pixels gone. miss[c] = pixels eaten away under column c. The line is dull; one hot pixel at each side of a hole."""
    R = [list(base[i % len(base)] * w)[:w] if len(base[i % len(base)]) == 1 else list(base[i % len(base)]) for i in range(h)]; M = [miss[c % len(miss)] for c in range(w)]
    for c in range(w):
        b = h - 1 - M[c]
        for y in range(b + 1, h): R[y][c] = "."
        R[b][c] = "e" if M[c] and M[c] > min(M[max(0, c - 1)], M[min(w - 1, c + 1)]) else "x"; R[b - 1][c] = "k"
    for y, m in (trim or {}).items(): R[y] = [m] * w
    return ["".join(r) for r in R]
def cloth(w, h, d, base, miss, trim=None): return {"front": burn(w, h, base, miss, trim), "back": burn(w, h, base, miss[::-1], trim), "left": burn(d, h, base, miss[1:] + miss[:1], trim), "right": burn(d, h, base, miss[2:] + miss[:2], trim)}
def taper(w, h, cut):
    R = ["h" * w] * h
    for i in range(min(cut, h - 1)): n = min(w - 1, cut - i); R[h - 1 - i] = "." * (n // 2) + "h" * (w - n) + "." * (n - n // 2)
    return R
def lock(w, h, d, cut=1, top=False): return {"front": taper(w, h, cut), "back": taper(w, h, cut), "left": taper(d, h, min(cut, d - 1)), "right": taper(d, h, min(cut, d - 1))} | ({"top": ["h" * w] * d} if top else {})

GROUPS = {}                                                   # name of a moving group -> bone and cubes; the loader drops unknown bones, so the groups live in a side file
def group(a, name, bone, build): n = len(a.cubes[bone]); build(); GROUPS[name] = {"bone": bone, "cubes": [n, len(a.cubes[bone]) - 1]}

def parts():
    a = Armour(MATS); H = "armorHead"; B = "armorBody"; box = lambda *k, **q: a.box(*k, mirror=False, **q); seed = [0]
    def hair(o, s, art, inf=0, rot=None, piv=None, lo=.4, hi=4.0):
        """a strand: dark at the root, light at the tip, single columns a step up or down (like Miren's)."""
        box(H, o, s, art, inf, rot, piv); c = a.cubes[H][-1]; seed[0] += 1
        for f, (x, y, w, h) in face_rects(*c["uv"], s).items():
            for j in range(h):
                for i in range(w):
                    if a.img.getpixel((x + i, y + j))[3]: n = (i * 7 + seed[0] * 5 + ord(f[0])) % 5; v = (lo + 1 if f == "top" else lo + (hi - lo) * j / max(1, h - 1)) + (-.9, 0, .5, 0, .8)[n]; a.img.putpixel((x + i, y + j), (*HAIR[max(0, min(4, round(v)))], 255))
    # crown: one cap that all roots go into; fringe parted to his left; two uneven locks that start at the temple
    hair([-4, 31.5, -4], [8, 1, 8], {f: ["h" * 8] for f in ("front", "back", "left", "right")} | {"top": ["h" * 8] * 8}, .3, [-5, 0, 0], [0, 32, 4], 1, 2)
    hair([-4.7, 28.9, -5.2], [4, 4, 2], {"front": ["hhhh", "hhhh", "hhh.", "hh.."], "back": ["hhhh"] * 4, "left": ["hh", "hh", "..", ".."], "right": ["hh"] * 4, "top": ["hhhh"] * 2}, .1, [0, 0, 7], [-3, 32, -4.6])
    hair([-1.4, 28.9, -5.6], [3, 5, 3], {"front": ["hhh", "hhh", "hhh", "hhh", ".hh"], "back": ["hhh"] * 5, "left": ["hhh"] * 4 + ["hh."], "right": ["hhh"] * 4 + ["..."], "top": ["hhh"] * 3}, .1, [0, 0, -10], [0, 32, -4.8])
    hair([1.4, 28.1, -5.2], [3, 5, 2], {"front": ["hhh", "hhh", "hhh", ".hh", "..h"], "back": ["hhh"] * 5, "left": ["hh"] * 5, "right": ["hh", "hh", "hh", "..", ".."], "top": ["hhh"] * 2}, .1, [0, 0, -7], [3, 32, -4.6])
    hair([-5.2, 23.6, -4.5], [1, 8, 2], lock(1, 8, 2, 1), .12, [0, 0, -1], [-5, 31, -3]); hair([4.2, 25.4, -4.5], [1, 6, 2], lock(1, 6, 2, 1), .12, [0, 0, 1], [5, 31, -3])
    # beard in three depths, stepped to a point; it ends above the shipped clasp. The top piece is wide and deep: that is the side whiskers
    hair([-4, 22.9, -4.8], [8, 2, 3], {"front": ["hhhhhhhh", ".hhhhhh."], "left": ["hhh", "hh."], "right": ["hhh", ".hh"], "bottom": [".hhhhhh."] * 2 + ["........"]}, .15, lo=2.2, hi=2.6)
    group(a, "beard", H, lambda: (hair([-2.5, 20.7, -5.2], [5, 3, 2], lock(5, 3, 2, 1), .1, [-3, 0, 0], [0, 23, -4.6], 2, 3), hair([-1.5, 18.6, -5.5], [3, 3, 1], lock(3, 3, 1, 2), .1, [-7, 0, 4], [0, 21, -4.8], 2, 4)))
    # the tied tail: crimson cord with a gold ring at the back of the crown, three lengths that fall close to the back, no two alike
    box(H, [-1.5, 28.6, 4.2], [3, 2, 3], {f: ["rrr", "ggg"] for f in ("front", "back", "left", "right")} | {"top": ["rrr"] * 3, "bottom": ["rrr"] * 3}, .2, [-14, 0, 0], [0, 29, 4], seed=12, lift=1)
    group(a, "tail", H, lambda: (hair([-1.4, 18.4, 4.5], [3, 11, 2], lock(3, 11, 2, 2, True), 0, [-2, 0, 2], [0, 29, 5.4]), hair([-2.7, 21.2, 4.4], [2, 8, 1], lock(2, 8, 1, 1, True), .05, [2, 0, 9], [-1, 29, 5]), hair([.7, 16.6, 4.8], [2, 12, 1], lock(2, 12, 1, 1, True), .05, [3, 0, -9], [1, 29, 5])))
    # three torn pages, each two pieces with a curl between them: a whole one just caught, a half one, a last scrap
    n = lambda *r: {"front": list(r), "back": [q[::-1] for q in r], "left": ["q" if q[-1] != "." else "." for q in r], "right": ["q" if q[0] != "." else "." for q in r]}
    def page(p, w, up, lo, r, curl): x, y, z = p; box(B, [x - w / 2, y - .25, z], [w, len(up), 1], n(*up), -.3, r, p, seed=20); box(B, [x - w / 2, y - len(lo) + .25, z], [w, len(lo), 1], n(*lo), -.3, [r[0] + curl, r[1], r[2]], p, seed=21)
    group(a, "pages", B, lambda: (page([14.5, 28, -2], 6, ["qqqqqq", "qttttt", "qqqqqq", "qttttq"], ["qqqqqq", "qtttqk", "qqqqke", "qqkke."], [-12, 20, -9], 38),
                                  page([-15, 29.5, 1], 5, [".qqqq", "tttqq", "qqqqq"], ["ttttk", "kqqke", ".xke."], [10, -28, 14], -42), page([15.5, 14, 5], 4, ["qqqk", "tttk"], ["kqke", ".xe."], [-16, 30, 18], 46)))
    a.save(os.path.join(OUT, "cinder_sage_parts"), kit=True); [g.update(file="cinder_sage_parts", bone=Armour.KIT[g["bone"]]) for g in GROUPS.values()]; return a

# shipped cube (bone, number) -> new bone and how far it goes up. Pixels stay the same.
MOVED = {("armorBody", 2): ("armorRightLeg", 0), ("armorBody", 3): ("armorLeftLeg", 0), ("armorBody", 7): ("armorLeftLeg", 0),            # stoles and gold tag: they now walk with the legs, so no knee comes through
         ("armorRightArm", 0): ("armorRightArm", 4.2), ("armorLeftArm", 0): ("armorLeftArm", 4.2), ("armorRightArm", 1): ("armorRightArm", 5), ("armorLeftArm", 1): ("armorLeftArm", 5)}   # sleeve and cuff hung over the hand
OUTSIDE = {("armorRightLeg", 0), ("armorLeftLeg", 0)}         # the two shin plates: the skirt lies where they were and carries their band

def armour():
    a = Armour(MATS); old = json.load(open(os.path.join(SHIP, "armour.geo.json")))["minecraft:geometry"][0]["bones"]; a.img.paste(Image.open(os.path.join(SHIP, "armour.png")).convert("RGBA"), (0, 0)); a.row = [0, 46, 0]; kept = 0
    for b in old:
        for i, c in enumerate(b.get("cubes", [])):
            if (b["name"], i) in OUTSIDE: continue
            bone, up = MOVED.get((b["name"], i), (b["name"], 0)); a.cubes[bone].append(dict(c, origin=[c["origin"][0], c["origin"][1] + up, c["origin"][2]])); kept += 1
    assert kept == 14, "a shipped cube is missing"
    B, RA, LA, RL, LL = "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg"; one = lambda *k, **q: a.box(*k, mirror=False, **q)
    # robe skirts over the shipped boots: they carry the red and gold band of the shipped shins and boots
    band = {7: "x", 8: "g"}
    for bone, x, sg, ms in ((RL, -4.4, 1, [0, 0, 1, 0, 0, 0, 2, 0]), (LL, .4, -1, [0, 1, 0, 0, 2, 0, 0, 0])):
        inner = burn(5, 11, "p", ms, band); out = burn(5, 11, ["ccccc"], ms[3:] + ms[:3], band)
        one(bone, [x, 1.3, -2.5], [4, 11, 5], {"front": burn(4, 11, ["cccp" if sg > 0 else "pccc"], ms, band), "back": burn(4, 11, "c", ms[::-1], band), "right": out if sg > 0 else inner, "left": inner if sg > 0 else out, "top": ["cccc"] * 5}, .22, [0, 0, 2.5 * sg], [-2 * sg, 12, 0], seed=15 + sg)
    # the train: the shipped back panel with its ember marks stays in the middle, one plum length at each side of it
    group(a, "train_right", B, lambda: one(B, [-4.7, 1.8, 3.4], [3, 9, 1], cloth(3, 9, 1, "p", [1, 0, 0, 2]), 0, [5, 0, 0], [-3, 11, 3.4], seed=8))
    group(a, "train_left", B, lambda: one(B, [2, 1.2, 3.6], [4, 16, 1], cloth(4, 16, 1, "p", [0, 2, 0, 0, 1]), 0, [8, 0, -8], [3, 17, 3.6], seed=9))
    # bell sleeves cut open in front: long behind the arm, short before it, so the shipped striped sleeve and orange cuff are seen inside
    back = burn(5, 8, "c", [0, 0, 1, 0, 0])
    a.box(RA, [-8.4, 14.4, -2.4], [5, 8, 5], {"front": ["ccccc", "xxxxx"] + ["....."] * 6, "back": back, "right": [q[::-1] for q in ["ccccc", "xcccc", ".xccc", "..ccc", "..xcc", "...cc", "...cc", "...xx"]], "left": ["....."] * 5 + ["..pcc", "..xpc", "...xx"], "top": ["ccccc"] * 5}, .42, seed=14)
    # the crimson half-cloak, on his left only: shoulder, side, long back length
    one(LA, [4.4, 20.2, -3], [5, 4, 6], {"front": ["rrrrr"] * 3 + ["ggggg"], "back": ["rrrrr"] * 3 + ["ggggg"], "left": ["rrrrrr"] * 3 + ["gggggg"], "top": ["rrrrr"] * 6}, .3, [0, 0, -7], [5, 24, 0], seed=11)
    group(a, "half_cloak", LA, lambda: (one(LA, [8.7, 12, -2.4], [1, 9, 6], cloth(1, 9, 6, "r", [0]) | {"left": ["rrrrrr"] * 4 + [".rrrrr", ".rrrrr", "..rrrr", "..kkkk", "...xxx"], "right": ["rrrrrr"] * 4 + ["rrrrr.", "rrrrr.", "rrrr..", "kkkk..", "xxx..."]}, .05, [0, 0, 7], [8.8, 21, 0], seed=12),
                                          one(LA, [4.6, 6.6, 3.1], [5, 15, 1], cloth(5, 15, 1, "r", [1, 0, 0, 2, 0, 0]), .05, [9, 0, -5], [6.5, 21, 3.1], seed=13)))
    # the last book, flat on his left hip: spine to the front, cover outward, pages below and behind; a strap from the belt goes round it
    one(LL, [4.8, 4.4, -2.6], [3, 7, 6], {"left": ["goooog", "oooooo", "ooogoo", "oogego", "ooogoo", "oooooo", "goooog"], "right": ["oooooo"] * 7, "front": ["ooo", "bbb", "ooo", "ooo", "ooo", "bbb", "ooo"], "back": ["oqo"] * 7, "top": ["qqo"] * 5 + ["ooo"], "bottom": ["qqo"] * 5 + ["ooo"]}, 0, [0, 0, -3], [4.8, 12, 0], seed=17, lift=1)
    one(LL, [4.8, 4.4, 1.4], [3, 8, 1], {"left": ["k", "k", "k", "g", "g", "k", "k", "k"], "front": ["kkk"] + ["..k"] * 7, "back": ["kkk"] + ["..k"] * 7, "top": ["kkk"], "bottom": ["kkk"]}, .18, [0, 0, -3], [4.8, 12, 0], seed=18, lift=1)
    # the censer hangs from the middle of the front belt, away from the staff: four short chains, cage, a coal behind the bars
    group(a, "censer", RL, lambda: one(RL, [-1.8, 5.4, -5.2], [3, 6, 3], {f: [".b.", ".b.", "bgb", "beb", "beb", "bbb"] for f in ("front", "back", "left", "right")} | {"top": ["...", ".b.", "..."], "bottom": ["bbb"] * 3}, 0, seed=19, lift=1))
    a.save(os.path.join(OUT, "cinder_sage_armour")); [g.setdefault("file", "cinder_sage_armour") for g in GROUPS.values()]; return a

def glow(a, name, first=0, extra=None):
    """the light: only ember texels of the bright steps in the new pieces (sheet rows from `first` on), and the five ember marks down the shipped back panel. The shipped orange trim stays trim."""
    hot = {hexrgb(c) for c in EMBER[1:]}; im = a.img; g = Image.new("RGBA", im.size); n = t = 0
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y)); t += p[3] > 0
            if p[3] and (y >= first and p[:3] in hot or extra and extra[0] <= x < extra[2] and extra[1] <= y < extra[3] and p[0] > 160): g.putpixel((x, y), p); n += 1
    g.save(os.path.join(OUT, name + "_glow.png")); return n, t

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True); skin(); p, q = parts(), armour(); n = [sum(len(c) for c in x.cubes.values()) for x in (p, q)]; g = [glow(p, "cinder_sage_parts"), glow(q, "cinder_sage_armour", 46, (82, 1, 92, 21))]
    json.dump(GROUPS, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); print("cubes", n, sum(n), "glow", [f"{a}/{b}" for a, b in g]); assert sum(n) <= 45, "SSR limit is 45 cubes"

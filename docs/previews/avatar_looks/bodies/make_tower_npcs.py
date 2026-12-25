"""The Tower Wizard and the eight mages of the great Grimoire Tower, for the owner's yes (docs/owner/wizard_tower_pack/13_TOWER_NPCS.md).
Same builder as make_bodies.py; new here are only the outfits and head pieces. Painted by this script, not in Blockbench. `python make_tower_npcs.py game` writes them into the mod."""
import os
D = os.path.dirname(os.path.abspath(__file__))
exec(open(os.path.join(D, "make_bodies.py")).read().split("LOOKS = [")[0])
OUT = os.path.join(D, "tower"); os.makedirs(OUT, exist_ok=True)
FAIR = HUMAN; PALE = ["#a99aa6", "#cbbcc4", "#e6dade", "#f5eef0", "#ffffff"]; OLD = ["#a8705f", "#c99680", "#e3b99f", "#f2d5c0", "#fbe8da"]
TAN = ["#7c4a34", "#9c6446", "#bd8260", "#d39c79", "#e4b697"]; DARK = ["#4a2a22", "#643b2d", "#80503c", "#98654c", "#b07d61"]

def plate(size, m, trim=None, rows=1, skip=()):
    """all faces of a box in one material, with a trim border along the lower edge of its sides."""
    w, h, d = size; side = lambda n: [(m if y < h - rows or not trim else trim) * n for y in range(h)]
    f = {"front": side(w), "back": side(w), "right": side(d), "left": side(d), "top": [m * w] * d, "bottom": [(trim or m) * w] * d}
    return {k: v for k, v in f.items() if k not in skip}

def locks(w, h, m="h", dark="j", seed=0):
    """hanging hair: light and dark strands, a paler band, and a ragged lower edge."""
    row = lambda n, y, k: "".join("." if y >= h - 1 - ((x * 7 + seed + k) % 3) and y > h - 3 and (x + seed + k) % 2 else dark if (x * 5 + seed + k + y // 5) % 4 == 0 else m for x in range(n))
    return {f: [row(n, y, k) for y in range(h)] for k, (f, n) in enumerate((("front", w), ("back", w), ("right", 1), ("left", 1)))} | {"top": [m * w]}

class Outfit(Armour):
    def add(self, bone, o, sz, art, inflate=0, rot=None, pivot=None, both=False, lift=0):
        self.n = getattr(self, "n", 0) + 1; art = art if isinstance(art, dict) else plate(sz, art)
        self.box(bone, o, sz, art, inflate, rot, pivot or o, seed=self.n + 2, mirror=both, lift=lift)
    def twin(self, o, sz, art, inflate=0, rot=(0, 0, 0), pivot=None, bone="armorHead"):
        """a head or body piece on both sides."""
        p = pivot or o; self.add(bone, o, sz, art, inflate, list(rot), list(p))
        self.add(bone, [-o[0] - sz[0], o[1], o[2]], sz, art, inflate, [rot[0], -rot[1], -rot[2]], [-p[0], p[1], p[2]])
    def robe(self, m, trim, slim, length=9, sleeve=5, split=False):
        """a robe that moves with the body: one piece round each leg, a short skirt over the hips, a wide sleeve on each arm."""
        for x, inf in ((-4, .5), (0, .47)): self.add("armorRightLeg" if x < 0 else "armorLeftLeg", [x, 12 - length, -2], [4, length, 4], plate((4, length, 4), m, trim, skip=("top",)), inf); self.add("armorRightLeg" if x < 0 else "armorLeftLeg", [x, 12 - length, -2], [4, 2, 4], plate((4, 2, 4), m, trim, skip=("top",)), inf + .35)
        self.add("armorBody", [-4, 9, -2], [8, 4, 4], plate((8, 4, 4), m, skip=("bottom", "top")), .85)
        w = 3 if slim else 4
        self.add("armorRightArm", [-4 - w, 13, -2], [w, sleeve, 4], plate((w, sleeve, 4), m, trim), .7, both=True)
    def shoulders(self, m, trim, slim, drop=3):
        w = 3 if slim else 4
        self.add("armorRightArm", [-4 - w, 24 - drop, -2], [w, drop, 4], plate((w, drop, 4), m, trim), .75, both=True)
        self.add("armorBody", [-4, 23 - drop, -2], [8, drop + 1, 4], plate((8, drop + 1, 4), m, trim, skip=("top",)), .8)
    def cape(self, m, trim, length=17, wide=10, tilt=8):
        self.add("armorBody", [-wide / 2, 23.5 - length, 2.6], [wide, length, 1], plate((wide, length, 1), m, trim), 0, [tilt, 0, 0], [0, 23.5, 2.6])
    def hair_back(self, length=9, m="h", wide=8):
        self.add("armorHead", [-wide / 2, 25 - length, 3.6], [wide, length, 1], locks(wide, length, m), .1, [7, 0, 0], [0, 25, 3.6])
    def hat(self, m, band, tilt=(8, 0, -8), tip=((10, 0, -16), (24, 0, -30)), brim=14, tall=5, sway=1):
        """a pointed hat that sits ON the hair: the crown goes round the head and the brim cuts through the hair, so no side shows a gap."""
        b = brim // 2
        self.add("armorHead", [-b, 30, -b], [brim, 1, brim], plate((brim, 1, brim), m, band))
        self.add("armorHead", [-4, 30, -4], [8, 3, 8], plate((8, 3, 8), m, band, skip=("bottom",)), 1)
        self.add("armorHead", [-3, 33, -3], [6, tall, 6], m, .2, list(tilt), [0, 33, 0])
        y = 33 + tall - 1; self.add("armorHead", [-2 + sway * .6, y, -1.4], [4, 4, 4], m, .1, list(tip[0]), [0, y, 0])
        self.add("armorHead", [-1 + sway * 1.8, y + 3, -.2], [2, 4, 2], m, .1, list(tip[1]), [sway * .8, y + 3, 1])
    def hood_up(self, m, trim):
        front = [trim * 8, trim + m * 6 + trim, trim + "......" + trim] + [trim + "......" + trim] * 5
        side_r = [m * 7 + trim] * 8; side_l = [trim + m * 7] * 8
        self.add("armorHead", [-4, 24, -4], [8, 8, 8], {"front": front, "back": [m * 8] * 8, "right": side_r, "left": side_l, "top": [m * 8] * 7 + [trim * 8]}, 1)
        self.add("armorHead", [-3, 27, 4.4], [6, 5, 2], m, 0, [18, 0, 0], [0, 30, 4.4]); self.add("armorHead", [-1.5, 25, 5.4], [3, 4, 2], m, 0, [30, 0, 0], [0, 29, 5.4])
    def hood_down(self, m, trim):
        self.add("armorBody", [-4, 21, 1.8], [8, 3, 3], plate((8, 3, 3), m, trim), .3); self.add("armorBody", [-2, 19, 2.6], [4, 3, 2], m, .1)

def person(id, title, race, args, build):
    s = body(race, *args[0], **args[1]); a = Outfit({"s": s.mats["s"], "h": s.mats["h"], "j": [tuple(int(c * .8) for c in q) for q in s.mats["h"]], **{k: ramp(v, 1.0) for k, v in args[2].items()}}, 128)
    build(a, s); return id, title, s, a

def wizard(a, s):
    a.hat("m", "d", brim=18, tall=6, tip=((14, 0, -18), (30, 0, -34)))
    # the beard: wide under the nose, narrowing down to the belt, with a moustache on top; the hair hangs beside and behind it
    a.add("armorHead", [-4, 21, -5], [8, 5, 1], {"front": ["hh....hh", "hhhhhhhh", "hhhsshhh", "hhhhhhhh", "hhhhhhhh"], "right": ["h"] * 5, "left": ["h"] * 5, "bottom": ["h" * 8]}, .1)
    a.add("armorHead", [-3, 16, -5.2], [6, 6, 1], "h", .1, [4, 0, 0], [0, 22, -5]); a.add("armorHead", [-2, 12, -5], [4, 5, 1], "h", 0, [8, 0, 0], [0, 17, -5]); a.add("armorHead", [-1, 9.5, -4.6], [2, 3, 1], "h", 0, [10, 0, 0], [0, 12, -4.6])
    a.twin([.3, 24.6, -5.7], [3, 1, 1], "h", 0, (0, 0, -14), (.3, 25, -5.7))
    a.twin([3.7, 19, -3.4], [1, 9, 3], "h", .1); a.hair_back(11)
    a.robe("m", "d", False, 11, 6); a.shoulders("m", "d", False, 4)
    a.add("armorBody", [-1, 5, -3.3], [2, 7, 1], plate((2, 7, 1), "c", "d"), .1)
    # the green orb in front of the right hand: three crossed blocks read as a ball
    for sz in ((4, 2, 2), (2, 4, 2), (2, 2, 4), (3, 3, 3)): a.add("armorRightArm", [-6 - sz[0] / 2, 13 - sz[1] / 2, -5.4 - sz[2] / 2], list(sz), "o", .05, lift=1)

def mage_a(a, s):   # Water: a calm woman with a wave-trimmed hood on her back and a long braid
    a.robe("m", "a", True, 9, 6); a.shoulders("m", "a", True, 3); a.hood_down("m", "a"); a.cape("m", "a", 16)
    a.hair_back(6); a.add("armorHead", [3, 14, -3.6], [2, 11, 2], {f: (["h" * n, "h" * n, "a" * n] * 4)[:11] for f, n in (("front", 2), ("back", 2), ("right", 2), ("left", 2))} | {"bottom": ["hh", "hh"], "top": ["hh", "hh"]}, .1, [-4, 0, 3], [4, 25, -3])
    a.add("armorHead", [-1, 30, -5.1], [2, 2, 1], "w"); a.add("armorHead", [-4, 30, -4], [8, 1, 8], plate((8, 1, 8), "a", skip=("top", "bottom")), .75)
    a.add("armorBody", [-1, 19, -3.4], [2, 2, 1], "w", .1)

def mage_b(a, s):   # Fire: a broad dwarf, red beard in two braids, scorched leather over a red robe
    a.robe("m", "a", False, 8, 4); a.shoulders("l", "a", False, 3)
    a.add("armorHead", [-4, 21, -5], [8, 5, 1], {"front": ["hh....hh", "hhhhhhhh", "hhhsshhh", "hhhhhhhh", ".hhhhhh."], "right": ["h"] * 5, "left": ["h"] * 5}, .1)
    a.twin([.6, 16, -5], [2, 6, 1], {"front": ["hh", "hh", "hh", "aa", "hh", "hh"], "right": ["h", "h", "h", "a", "h", "h"], "left": ["h", "h", "h", "a", "h", "h"], "back": ["hh"] * 6, "bottom": ["hh"]}, .1, (3, 0, 4), (.6, 22, -5))
    a.add("armorBody", [-3, 7, -3.2], [6, 13, 1], plate((6, 13, 1), "l", "a"), .1)
    for x, y, h, r in ((-3, 31.5, 3, 14), (-1, 32, 4, 0), (1.4, 31.5, 3, -14)): a.add("armorHead", [x, y, -2.5], [2, h, 2], "h", .1, [-10, 0, r], [x + 1, y, -2]); a.add("armorHead", [x, y - .5, .8], [2, h, 2], "h", .1, [-32, 0, r], [x + 1, y, 1])
    a.add("armorHead", [-4, 30, -4], [8, 1, 8], plate((8, 1, 8), "l", skip=("top", "bottom")), .75); a.twin([1, 29.6, -5.4], [2, 2, 1], "g")

def mage_c(a, s):   # Shadow: a pale one under a pointed hood
    a.robe("m", "a", True, 11, 7); a.shoulders("m", "a", True, 4); a.hood_up("m", "a"); a.cape("m", "a", 18, 10)
    a.twin([2.2, 17, -4.8], [2, 8, 1], "h", .05, (3, 0, 0), (2.2, 25, -4.8))
    a.add("armorBody", [-1, 20, -3.4], [2, 2, 1], "g", .1); a.add("armorBody", [-4, 13, -2], [8, 1, 4], plate((8, 1, 4), "a", skip=("top", "bottom")), 1)

def mage_d(a, s):   # Stars: an old elf with a night-blue pointed hat and a star on its tip
    a.hat("m", "a", tilt=(-4, 0, 6), tip=((-8, 0, 16), (-14, 0, 34)), brim=14, tall=5, sway=-1); a.add("armorHead", [-1, 33.4, -5], [2, 2, 1], "a", .1, [0, 0, 45], [0, 34.4, -5], lift=1)
    a.twin([4, 26, -1], [1, 2, 1], "s"); a.twin([5, 27, -.6], [2, 1, 1], "s"); a.twin([7, 28, -.3], [1, 1, 1], "s")
    a.hair_back(13); a.twin([3.6, 17, -3.6], [1, 8, 2], "h", .1)
    a.add("armorHead", [-2, 20, -5], [4, 4, 1], "h", .05); a.add("armorHead", [-1, 17, -5], [2, 3, 1], "h", .05)
    a.robe("m", "a", False, 10, 6); a.shoulders("w", "a", False, 3); a.cape("m", "a", 17)
    for x, y in ((-3, 11), (2, 8), (-1, 14)): a.add("armorBody", [x, y, 3.0 + (23 - y) * .14], [1, 1, 1], "a", 0, lift=1)

def mage_e(a, s):   # Plants: a deer-horned girl in a cloak of leaves
    for o, sz in (([2, 31.5, -1], [1, 3, 1]), ([3, 33.5, -1], [2, 1, 1]), ([4, 34.5, -1], [1, 3, 1]), ([5, 35.5, -1], [2, 1, 1]), ([6, 36.5, -1], [1, 2, 1]), ([1, 33.5, -1], [1, 1, 1])): a.twin(o, sz, "w")
    a.twin([4, 27, -.6], [3, 2, 1], "h", 0, (0, -14, -16), (4, 28, 0))
    a.robe("m", "a", True, 7, 5); a.hair_back(10)
    for i, (y, d) in enumerate(((20, 1.2), (17.4, 1.0))):     # two rows of leaves round the shoulders
        art = {f: ["l" * n, "l" * n, "".join("l" if (x + i) % 2 else "." for x in range(n))] for f, n in (("front", 8), ("back", 8), ("right", 4), ("left", 4))}
        a.add("armorBody", [-4, y, -2], [8, 3, 4], art, d)
    art = {f: ["l" * n, "l" * n, "".join("l" if x % 2 else "." for x in range(n))] for f, n in (("front", 3), ("back", 3), ("right", 4), ("left", 4))} | {"top": ["lll"] * 4}
    a.add("armorRightArm", [-7, 21, -2], [3, 3, 4], art, .9, both=True)
    a.cape("l", "m", 16, 10); a.add("armorHead", [-4.9, 30, -4.6], [2, 2, 1], "f", .1); a.add("armorHead", [-3.2, 31.2, -4.8], [1, 1, 1], "a", .1); a.add("armorBody", [-1, 20, -3.7], [2, 2, 1], "f", 0)

def mage_f(a, s):   # Wind: a traveller with a wide straw hat, a long scarf and a feather
    a.add("armorHead", [-8, 30.4, -8], [16, 1, 16], plate((16, 1, 16), "w", "a")); a.add("armorHead", [-5, 31.2, -5], [10, 1, 10], "w", .2); a.add("armorHead", [-3, 32.2, -3], [6, 2, 6], plate((6, 2, 6), "w", "a"), .2)
    a.add("armorHead", [3.4, 32, 0], [1, 6, 2], "f", 0, [-24, 0, -18], [3.4, 32, 0])
    a.robe("m", "a", False, 6, 5); a.add("armorBody", [-4, 21, -2], [8, 3, 4], plate((8, 3, 4), "f", skip=("bottom",)), 1.1)
    a.add("armorBody", [1, 8, 2.4], [3, 15, 1], plate((3, 15, 1), "f", "a", 2), 0, [14, 0, -8], [2, 23, 2.4]); a.add("armorBody", [-3, 11, 2.5], [3, 12, 1], plate((3, 12, 1), "f", "a", 2), 0, [9, 0, 7], [-2, 23, 2.5])
    a.add("armorBody", [-4, 11, -2], [8, 1, 4], plate((8, 1, 4), "l", skip=("top", "bottom")), 1); a.add("armorBody", [3.6, 9, -1.4], [2, 3, 3], plate((2, 3, 3), "l", "a"), .2)

def mage_g(a, s):   # Sand: a desert scholar with a wound turban, a veil down the back and a gem
    a.add("armorHead", [-4, 29, -4], [8, 2, 8], plate((8, 2, 8), "w", skip=("bottom",)), 1); a.add("armorHead", [-4, 31, -4], [8, 2, 8], "c", .7, [0, 0, 5], [0, 32, 0]); a.add("armorHead", [-3, 33, -3], [6, 1, 6], "w", .5, [0, 0, -4], [0, 33, 0])
    a.add("armorHead", [-1, 30, -5.8], [2, 2, 1], "g", .1, lift=1); a.add("armorHead", [-4, 18, 4.4], [8, 11, 1], plate((8, 11, 1), "w", "a"), .1, [8, 0, 0], [0, 29, 4.4])
    a.add("armorHead", [-3, 21, -4.8], [6, 3, 1], {"front": ["hhhhhh", "hhhhhh", ".hhhh."], "right": ["h"] * 3, "left": ["h"] * 3}, .05)
    a.robe("w", "a", False, 11, 6); a.shoulders("m", "a", False, 3)
    a.add("armorBody", [-4, 11, -2], [8, 2, 4], plate((8, 2, 4), "m", skip=("top", "bottom")), 1.05); a.add("armorBody", [-3.6, 3, -3.5], [3, 9, 1], plate((3, 9, 1), "m", "a", 2), 0)

def mage_h(a, s):   # Lightning: a small goblin in a coat too big, goggles, hair on end
    a.twin([4, 26, -1], [2, 2, 1], "s"); a.twin([6, 27, -.7], [2, 1, 1], "s"); a.twin([8, 28, -.4], [1, 1, 1], "s"); a.add("armorHead", [-.5, 26, -5], [1, 1, 1], "s"); a.add("armorHead", [6, 25.6, -.8], [1, 2, 1], "a")
    for x, z, h, rx, rz in ((-3.6, -3, 4, 16, 22), (-1, -3.2, 5, 18, 4), (1.8, -3, 4, 14, -20), (-3.4, 0, 5, -14, 24), (-1, 0, 6, -8, -4), (1.8, 0, 5, -14, -24), (-2, 2, 4, -36, 12), (.4, 2, 4, -36, -14)): a.add("armorHead", [x, 31.4, z], [2, h, 2], "h", .1, [rx, 0, rz], [x + 1, 31.4, z + 1])
    a.add("armorHead", [-4, 29, -4], [8, 1, 8], plate((8, 1, 8), "l", skip=("top", "bottom")), .8); a.twin([.6, 28.6, -5.8], [3, 2, 1], {"front": ["bbb", "bgb"], "top": ["bbb"], "bottom": ["bbb"], "right": ["b", "b"], "left": ["b", "b"]}, .1)
    a.robe("m", "a", False, 10, 7); a.shoulders("m", "a", False, 3); a.add("armorBody", [-4, 21, -2], [8, 2, 4], plate((8, 2, 4), "a", skip=("bottom",)), 1.2)
    for x, y in ((-2, 17), (-1, 15), (-2, 13)): a.add("armorBody", [x, y, -3.1], [2, 2, 1], "a", -.1, lift=1)

P = [
 person("tower_wizard", "Tower Wizard", "tower_wizard", (("charlotte", OLD, "#dcdad8", ("#4a4a58", "#8a90a0"), "#7d443a", "#cdbd9c", "#5a2c2a", "#5a3a30", "#3a2620", 12, 11), dict(open_front=False), {"m": "#80463b", "d": "#56292a", "c": "#d2c3a2", "o": "#4fe06a"}), wizard),
 person("tower_mage_a", "Mage A: Water", "tower_mage_a", (("noelle", DARK, "#3a5f9a", ("#13506a", "#4fc0d8"), "#2f6f9a", "#dfe9ea", "#e2c46a", "#2a4a66", "#3a2e2a", 11, 9), dict(slim=True), {"m": "#2f719e", "a": "#dfe9ea", "w": "#7fe0ee"}), mage_a),
 person("tower_mage_b", "Mage B: Fire", "tower_mage_b", (("asta", FAIR, "#b8482a", ("#8a3a10", "#f0a030"), "#8e2f2a", "#c9a26a", "#e0a23a", "#4a3228", "#2e211c", 9, 8), {}, {"m": "#93302a", "l": "#5c4030", "a": "#e0a23a", "g": "#ffb648"}), mage_b),
 person("tower_mage_c", "Mage C: Shadow", "tower_mage_c", (("charlotte", PALE, "#4a4560", ("#5a2a86", "#b07ae6"), "#3a2f52", "#26202f", "#9a84c0", "#241e2e", "#17131d", 12, 11), dict(slim=True, open_front=False), {"m": "#3d3158", "a": "#8f7ab8", "g": "#c79bff"}), mage_c),
 person("tower_mage_d", "Mage D: Stars", "tower_mage_d", (("hinata", FAIR, "#c9ccd8", ("#2a3f86", "#7f9cf0"), "#27325e", "#cfd3e2", "#e6c65a", "#232a48", "#1b1f33", 12, 10), {}, {"m": "#2b376a", "w": "#cfd3e2", "a": "#ecca5c"}), mage_d),
 person("tower_mage_e", "Mage E: Plants", "tower_mage_e", (("shizu", FAIR, "#8a5a34", ("#1d5a3c", "#6cc06a"), "#5b7a3a", "#e6dcc0", "#a9c25a", "#5a4632", "#4a3524", 9, 6), dict(slim=True), {"m": "#58783a", "l": "#3f7d3c", "a": "#c9c26a", "w": "#cbb18a", "f": "#e58ab0"}), mage_e),
 person("tower_mage_f", "Mage F: Wind", "tower_mage_f", (("folgen", TAN, "#dfe3d6", ("#1f6a5a", "#69d8b8"), "#7fae9a", "#eef0e4", "#4f8a78", "#6a5a44", "#4a3a2a", 9, 8), {}, {"m": "#7cae98", "a": "#4f8a78", "w": "#d8bf82", "f": "#d9f0e2", "l": "#6e4d33"}), mage_f),
 person("tower_mage_g", "Mage G: Sand", "tower_mage_g", (("folgen", DARK, "#2a2224", ("#7a4a10", "#e6b040"), "#b5622f", "#ead9b2", "#d3a03a", "#8a6a48", "#5a3d28", 11, 10), {}, {"m": "#b8652f", "w": "#ead9b2", "c": "#d9b981", "a": "#d3a03a", "g": "#3fd0b4"}), mage_g),
 person("tower_mage_h", "Mage H: Lightning", "tower_mage_h", (("asta", ramp("#8fb04a"), "#e9d25a", ("#8a5a10", "#ffd23f"), "#4b4a63", "#e0dcd0", "#f0c93a", "#3a3a4a", "#26252e", 11, 10), {}, {"m": "#504f6c", "a": "#f0c93a", "l": "#6b452c", "b": "#a8843a", "g": "#7fe6ff"}), mage_h),
]

SCALE = {"tower_mage_b": .9, "tower_mage_h": .86}     # a dwarf and a goblin are smaller

if __name__ == "__main__":
    tiles = []
    for id, title, s, a in P:
        s.save(os.path.join(OUT, id + ".png")); geo = os.path.join(OUT, "pmx_" + id); a.save(geo, kit=True)
        k = SCALE.get(id, 1); quads = [(q[0] * k, q[1] * k, q[2] * k, *q[3:]) for q in skin_quads(s.img, s.slim) + geo_quads(geo + ".geo.json", a.img)]
        t = turnaround(quads, 11, size=(28, 50), center=(0, 21.5, 0), yaws=(0, 40, 90, 180)).convert("RGB")
        ImageDraw.Draw(t).text((10, 8), title, fill=(255, 225, 130)); tiles.append(t); t.save(os.path.join(OUT, "look_" + id + ".png"))
        print(id, sum(len(c) for c in a.cubes.values()), "boxes")
    for name, part, cols in (("sheet1", tiles[:6], 2), ("sheet2", tiles[6:], 2)):
        w, h = part[0].size; o = Image.new("RGB", (w * cols, h * ((len(part) + cols - 1) // cols)), (58, 62, 72))
        for i, t in enumerate(part): o.paste(t, ((i % cols) * w, (i // cols) * h))
        o.save(os.path.join(OUT, name + ".png"))

    # before and after: the looks that are in the mod today (drawn with their hair and gear by tools/playermodel) beside the new ones
    import json
    from PIL import ImageFont
    ROOT = os.path.join(D, "..", "..", "..", ".."); sys.path.insert(0, os.path.join(ROOT, "tools", "playermodel")); sys.dont_write_bytecode = True
    import preview as old
    LOOKS_DIR = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse", "playermodel"); looks = {}
    for f in ("looks.json", "looks_dungeon.json"): d = json.load(open(os.path.join(LOOKS_DIR, f), encoding="utf8")); looks.update(d.get("looks", d))
    OLD_IDS = ["tower_wizard", "foundry_arcane_academy_honor_student", "foundry_crimson_mage_of_the_burning_tome", "foundry_lantern_hall_warlock", "foundry_lunar_archive_scribe", "foundry_quill_archivist", "foundry_starfall_oracle", "foundry_ember_choir_pyromancer", "dg_druid"]
    font = ImageFont.load_default(22); rows = []
    for (id, title, s, a), o in zip(P, OLD_IDS):
        new = Image.open(os.path.join(OUT, "look_" + id + ".png")); ImageDraw.Draw(new).rectangle((0, 0, 300, 24), fill=(58, 62, 72)); w = 300
        row = Image.new("RGB", (w * 3 + 16 + new.width, new.height), (58, 62, 72))
        for i, yaw in enumerate((0, 90, 180)): row.paste(old.R.render(old.scene_of(dict(looks[o], scale=1.0)), size=(w, new.height), yaw=yaw, pitch=4, center=(0, 2.5, 0), scale=11 * .9375, bg=(58 / 255, 62 / 255, 72 / 255), floor=False).convert("RGB"), (i * w, 0))
        row.paste((20, 22, 28), (w * 3, 0, w * 3 + 16, new.height)); row.paste(new, (w * 3 + 16, 0)); g = ImageDraw.Draw(row)
        g.text((12, 8), "BEFORE", fill=(255, 150, 140), font=font); g.text((w * 3 + 28, 8), "AFTER   " + title, fill=(170, 240, 160), font=font); rows.append(row)
    for name, part in (("before_after_1", rows[:3]), ("before_after_2", rows[3:6]), ("before_after_3", rows[6:])):
        o = Image.new("RGB", (part[0].width, sum(r.height + 8 for r in part)), (20, 22, 28)); y = 0
        for r in part: o.paste(r, (0, y)); y += r.height + 8
        o.save(os.path.join(OUT, name + ".png")); print(name, o.size)

    if "game" in sys.argv:                     # the approved looks into the mod: the wizard as gd_tower_wizard (GuideLooks), the mages under their own ids (TowerFolk)
        A = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse"); table = os.path.join(A, "playermodel", "looks_guide.json"); d = json.load(open(table, encoding="utf8"))
        for id, title, s, a in P:
            new = "gd_tower_wizard" if id == "tower_wizard" else id; m = "pmx_" + new
            s.save(os.path.join(A, "textures", "entity", "playermodel", new + ".png"))
            geo = json.load(open(os.path.join(OUT, "pmx_" + id + ".geo.json"))); geo["minecraft:geometry"][0]["description"]["identifier"] = "geometry." + m
            json.dump(geo, open(os.path.join(A, "geo", "entity", m + ".geo.json"), "w"), separators=(",", ":"))
            tex = Image.open(os.path.join(OUT, "pmx_" + id + ".png")).convert("RGBA"); tex.save(os.path.join(A, "textures", "entity", m + ".png"))
            if id == "tower_wizard":           # only his orb shines
                glow = Image.new("RGBA", tex.size)
                for y in range(tex.height):
                    for x in range(tex.width):
                        r, g, b, al = tex.getpixel((x, y))
                        if al and g > r * 1.4 and g > b * 1.2: glow.putpixel((x, y), (r, g, b, 255))
                glow.save(os.path.join(A, "textures", "entity", m + "_glow.png"))
            d["looks"][new] = {"skin": new, "slim": s.slim, "scale": SCALE.get(id, 1.0), "extras": [{"model": m, "texture": m, "glow": id == "tower_wizard"}]}
        json.dump(d, open(table, "w", encoding="utf8"), indent=1, ensure_ascii=False); open(table, "a").write("\n")

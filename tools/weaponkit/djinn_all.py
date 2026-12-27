"""The weapons of all 36 Djinns, remade: each its own silhouette, nothing round on top. PREVIEW ONLY until the owner says yes.   python -B djinn_all.py <out dir> [ids]   (numpy, pillow; no bpy)
Same length, `place` line and grip point (the origin) as the old djinn_weapon_<id> meshes, at most 1500 quads each."""
from arms import *


class Weapon(Weapon):
    """The same picture is stored once, and every picture goes into the first free spot of the skin: petals and rings no longer fill it up."""
    def alloc(self, a, g=None):
        key = (a.shape, a.tobytes(), None if g is None else g.tobytes())
        seen = self.__dict__.setdefault("seen", {})
        if key in seen: return seen[key]
        used = self.__dict__.setdefault("used", np.zeros((256, 256), int)); h, w = a.shape[:2]
        s = np.pad(used.cumsum(0).cumsum(1), ((1, 0), (1, 0))); h1, w1 = min(256, h + 1), min(256, w + 1)
        free = np.argwhere(s[h1:, w1:] - s[:-h1, w1:] - s[h1:, :-w1] + s[:-h1, :-w1] == 0)
        assert len(free), "atlas full"
        y, x = free[0]; used[y:y + h1, x:x + w1] = 1
        self.skin[y:y + h, x:x + w] = a
        if g is not None: self.glow[y:y + h, x:x + w] = g
        self.y = max(self.y, y + h); seen[key] = (int(x), int(y))
        return seen[key]

    def gem(self, *a, z=0, **k):
        n = len(self.q); super().gem(*a, **k)
        self.q[n:] = [(*q[:3], [v + np.array((0, 0, z)) for v in q[3]], q[4]) for q in self.q[n:]]


def amon():
    """Flame Greatsword: a wide flame-edged blade, molten down the middle, between two ram horns."""
    w = Weapon(21); L = 250
    blade(w, 62, L, 15.5, pal("1C0E0C", "4A2A20", "D8622A", "FFD890"), "flame", glow="FF7A1E", aura="FF3A08", th=3.4, hamon=2.6, mote=("flame", "FF8C28"), n=9, lore=veins("FF9A2E", "FFE0A0", 1, .4))
    curve(w, [(0, 66), (0, 140), (0, 214)], 3.2, "FF9A2E", "spindle", "FFD060", 4.6, 12, part="core")
    for s in (1, -1):
        curve(w, [(s * 4, 58), (s * 17, 63), (s * 29, 57), (s * 31, 45), (s * 22, 39), (s * 17, 46)], 5.2, "A8896C", "horn", None, 4.4, 18, part="horn")
        curve(w, [(s * 9, 64), (s * 15, 80), (s * 13, 98)], 3.6, "FF7A1E", "horn", "FFB43C", 2, 8, part="flare")
    for s in (1, -1): curve(w, [(0, 52), (s * 7, 60), (s * 2, 74)], 5, GOLDC, "petal", None, 7, 6, part="lamp")        # a lamp's mouth, the fire of the blade rises out of it
    hilt(w, "6A1E12", GOLDC, 10, 50, "FF7A1E", "gem", 9, "F0E4D0")
    curve(w, [(0, 4), (-9, -6), (-5, -20), (-12, -32)], 2.6, "F0E4D0", "even", None, .8, 10, part="cloth"); curve(w, [(1, 4), (8, -8), (4, -22)], 2.2, "DC5A2C", "even", None, .8, 9, part="cloth")
    about(w, 150, 23, 74, "spark", "FFB43C", 7, 1.1)
    return w, L + 32, -32


def focalor():
    """Gale Glaive: one long curved blade like a flight feather, loose feathers behind it and gold."""
    w = Weapon(22); L = 270
    haft(w, 178, "1E6458", GOLDC, 5.6, "17544C", grips=((.3, .52),), bands=(.12, .62, .86), end="spike")
    w.blade([(2, 178), (3, 205), (-3, 236), (-20, 268)], pts((0, 7), (.25, 13), (.7, 10), (1, 0)), pts((0, 5), (.3, 6), (.8, 4), (1, 0)), edge="a", th=2.4, seg=20, pal=pal("17544C", "42A792", "CFF6E6", "FFFFFF"), hamon=3, glow="8FF5C8", aura="3CC890",
            motes=7, mote=ico("feather", "A8F4D4"), lore=bars("BFFFE4", 9, 1))
    for i in range(4): curve(w, [(6, 184 + i * 9), (17 - i, 192 + i * 11), (22 - i * 2.4, 206 + i * 14)], 4.2 - i * .4, "CDEEE2", "petal", "8FF5C8", 1.2, 8, z=(i % 2) * .7, part="plume")
    curve(w, [(-3, 182), (-14, 178), (-19, 166), (-12, 160)], 3, GOLDC, "horn", None, 2.4, 10, part="hook")
    curve(w, [(3, 180), (13, 172), (15, 158), (8, 150)], 3, GOLDC, "horn", None, 2.4, 10, part="hook"); w.band(168, 5, 9, M(GOLDC)); w.band(180, 7, 10, M(GOLDC))
    for s, l in ((1, 30), (-1, 22)): curve(w, [(s * 2, 164), (s * 9, 156), (s * 11, 164 - l)], 3, "7CD8BC" if s > 0 else "ECFCF6", "petal", None, .9, 7, part="tassel")
    with turning(w, speed=3.2, at=(0, 214, 0)):                               # the wind itself: thin streams that turn round the blade
        for k in range(3): curve(w, [(26 * math.sin(a + k * 2.1), 188 + a * 13) for a in np.linspace(0, 4.2, 12)], 1.1, "BFFFE4", "spindle", "8FF5C8", .5, 14, z=(k - 1) * 9, part="wind")
    about(w, 214, 27, 34, "feather", "BFFFE4", 5, 1.1)
    return w, L, None


def zagan():
    """Bloom Staff: two living stems grown together, an open flower at the head with a seed of light in it."""
    w = Weapon(23); L = 220
    w.pole(6, 164, 5.4, "644A2C", "B09060", "33220F", part="haft")
    coil(w, 8, 160, 5.6, "7A5C36", 2, 1, 2, None, 0); coil(w, 14, 168, 6.4, "4FA848", 3, 1, 1.2, None, 0)
    curve(w, [(0, 10), (0, -4)], 3.4, "4A3018", "horn", th=3, part="root")
    for s, y, a in ((1, 40, 14), (-1, 66, 16), (1, 118, 15), (-1, 136, 18), (1, 150, 14)): curve(w, [(s * 3, y), (s * a * .6, y + 5), (s * a, y + 14)], 4.4, "4FA848", "petal", "96F070", 1, 4, lore=mid("DCFFA8"), part="leaf")
    for s in (1, -1):                                                          # two branches cradle the bloom
        curve(w, [(s * 2, 156), (s * 17, 166), (s * 27, 186), (s * 23, 206), (s * 13, 216)], 3.6, "76562F", "horn", None, 3.2, 12, part="branch")
        for y, x in ((172, 20), (192, 27), (207, 23)): curve(w, [(s * x, y), (s * (x + 9), y + 4), (s * (x + 13), y + 12)], 3.4, "4FA848", "petal", None, 1, 4, part="leaf")
    for ring_, (n, r, c, k, z) in enumerate(((8, 23, "D05C8E", 6.4, 0), (8, 17, "EE8AB4", 5.2, 1.8), (6, 11, "FCC0D8", 3.8, 3.2))):
        for i in range(n):
            a = 2 * math.pi * (i + ring_ * .5) / n
            for zz in ((z, -z) if z else (0,)): curve(w, [(0, 187), (r * .6 * math.cos(a), 187 + r * .6 * math.sin(a)), (r * math.cos(a), 187 + r * math.sin(a))], k, c, "petal", "FFC0DC" if ring_ == 1 else None, 1.6, 3 - ring_ % 2, z=zz, part="petal", lore=fade("FFF0F6", .5))
    w.orb(187, 5.6, "DCFFA8", "FFFFFF", "7AE060")
    w.grip(74, 104, 7, ("8CD676", "4FA848"), ("2A1C10", "5E4020", "B09060"))
    about(w, 187, 34, 30, "petal", "FFC0DC", 7, 1.1)
    return w, L, None


def zepar():
    """Titan Axe: a huge crescent in a ribbed iron block, two bone horns behind it, a bell on the butt."""
    w = Weapon(24); L = 226
    haft(w, 196, "3A1420", GOLDC, 7.6, "76202A", grips=((.1, .3), (.42, .58)), bands=(.06, .36, .62), end="cap")
    axe(w, 172, 36, 84, pal("2E0810", "8E2430", "F0A090", "FFF0E4"), -1, "crescent", glow="FF5A54", aura="FF2C3C", lore=both(frame("D9A93F", 2), spots("4C0F1A", .1, 3)), mote=("spark", "FF8A7A"), n=6, th=4.2)
    for y, l in ((186, 30), (158, 24)): curve(w, [(4, 172), (l * .7, y), (l, y + (10 if y > 172 else -10))], 6, "DCCDB0", "horn", None, 5, 9, part="horn")
    w.band(152, 40, 17, M("76202A"), d=13); w.band(150, 5, 20, M(GOLDC), d=15); w.band(189, 5, 20, M(GOLDC), d=15)      # a ribbed block holds the blade; the gong is his magic, not a disc on the axe
    for k in range(3): w.band(161 + k * 9, 3, 18.5, M("DCCDB0"), d=14.5)
    curve(w, [(0, 194), (0, 208), (0, 226)], 6, "DCCDB0", "horn", None, 5, 7, part="spike"); w.band(192, 6, 12, M(GOLDC))
    for s in (1, -1): curve(w, [(s * 4, 200), (s * 13, 206), (s * 14, 218)], 3.6, GOLDC, "horn", None, 3, 7, part="crown")
    curve(w, [(4, 60), (12, 50), (9, 36)], 1.2, "CC5654", "even", None, .8, 7, part="cord"); w.gem(32, 8, GOLDC, "FFF0B0", x=9, glow=False)
    with turning(w, axis=(0, 0, 1), speed=2, at=(0, 172, 0)):
        for k in range(3): ring(w, 0, 172, 27 + k * 0, "FF8A7A", 1, "FF5A54", 1, k * 120, k * 120 + 72, z=7, seg=8, part="sound")
    return w, L, None





def baal():
    """Thunder Lance: the blade is a bolt, stepped and bent, out of a dragon's open jaws."""
    w = Weapon(31); L = 300
    haft(w, 196, "1E3A78", GOLDC, 6, "16264C", grips=((.3, .48),), bands=(.1, .56, .8), end="spike")
    for y0, y1, x0, x1, k in ((198, 240, 5, -7, 8.5), (226, 272, 8, -4, 7), (258, 300, 6, 0, 5.2)):      # three strokes of one bolt, each starts beside the end of the last
        w.blade([(x0, y0), ((x0 + x1) / 2, (y0 + y1) / 2), (x1, y1)], pts((0, 1), (.18, k), (.7, k * .8), (1, 0)), pts((0, 1), (.18, k * .8), (.7, k * .7), (1, 0)), edge="ab", th=3.4, seg=12, pal=pal("14264E", "2F63C8", "BFE0FF", "FFFFFF"), hamon=2, glow="6FB4FF", aura="2F6BFF", lore=mid("CFE6FF"), motes=3, mote=ico("bolt", "9CD0FF"))
    for s in (1, -1):
        curve(w, [(s * 4, 184), (s * 15, 194), (s * 18, 212), (s * 11, 226)], 5.4, "2B4C96", "horn", None, 5, 10, lore=scales("16264C"), part="jaw")
        teeth(w, 196, 214, 13 , 3, 7, BONE, -s, .5); curve(w, [(s * 5, 186), (s * 17, 180), (s * 26, 190)], 3.4, GOLDC, "horn", None, 3, 8, part="horn")
        curve(w, [(s * 4, 176), (s * 12, 166), (s * 9, 148)], 4, "2B4C96", "petal", None, 1.6, 7, lore=scales("16264C"), part="fin")
    w.band(180, 8, 13, M(GOLDC), d=11)
    return w, L, -8


def vinea():
    """Tide Trident: three waves of different height, the tallest breaks forward; fins of a sea dragon under them."""
    w = Weapon(32); L = 280
    haft(w, 190, "1F5C96", GOLDC, 5.8, "123A66", grips=((.32, .5),), bands=(.12, .6, .86), end="spike")
    P_ = pal("123A66", "3C98EE", "CFF2FF", "FFFFFF")
    w.blade([(0, 186), (4, 214), (2, 246), (-10, 280)], pts((0, 5), (.4, 9), (.75, 7), (1, 0)), pts((0, 5), (.4, 6), (.75, 4), (1, 0)), edge="ab", th=3, seg=18, pal=P_, hamon=2.4, glow="6FD0FF", aura="1C78E6", lore=draw([(6, 5), (30, 9), (60, 7), (90, 9)], "BFF0FF"), motes=5, mote=ico("drop", "9CE4FF"))
    w.blade([(-3, 190), (-20, 196), (-25, 218), (-19, 238), (-30, 256)], pts((0, 5), (.5, 7), (1, 0)), pts((0, 4), (.5, 4.5), (1, 0)), edge="a", th=2.8, seg=18, pal=P_, hamon=2, glow="6FD0FF", aura="1C78E6")
    w.blade([(3, 190), (17, 194), (22, 210), (15, 226), (21, 240)], pts((0, 4), (.5, 5), (1, 0)), pts((0, 4), (.5, 6), (1, 0)), edge="b", th=2.8, seg=16, pal=P_, hamon=2, glow="6FD0FF", aura="1C78E6")
    for s in (1, -1):
        for i in range(4): curve(w, [(s * 3, 180 - i * 6), (s * (15 - i * 2), 178 - i * 9), (s * (21 - i * 2), 166 - i * 11)], 4.4, "2C78DA" if i % 2 else "7CC8F4", "petal", None, 1.2, 6, z=(i % 2) * .7, lore=bars("BFE8FF", 7, 1, False), part="fin")
    coil(w, 96, 156, 5.2, "8FD8F0", 2.5, 1, 1.3, "6FD0FF"); w.band(184, 6, 12, M(GOLDC))
    curve(w, [(-3, 26), (-12, 18), (-9, 2), (-16, -12)], 3, "7CC8F4", "petal", None, .9, 10, part="ribbon")
    return w, L, -12


def paimon():
    """Twin-Moon Glaive: a waning moon as one long cutting edge, a small rising one on the butt, veils of silk between."""
    w = Weapon(33); L = 290
    haft(w, 214, "DDE8EC", GOLDC, 5.4, "5FA8B0", y0=22, grips=((.38, .56),), bands=(.2, .64, .84), end="none")
    w.blade([(7, 206), (-14, 216), (-26, 240), (-22, 268), (-4, 290)], pts((0, 2), (.45, 13), (1, 0)), pts((0, 3), (.45, 5), (1, 0)), edge="a", th=2.6, seg=22, pal=pal("2F6A74", "8FD6DC", "F0FFFF", "FFFFFF"), hamon=3, glow="AEF4F4", aura="58D0D8", lore=runes("E8FFFF", None, 13), motes=5, mote=ico("moon", "D8FFFF"))
    curve(w, [(2, 208), (10, 226), (6, 246), (-2, 254)], 3.6, GOLDC, "horn", None, 2.6, 10, part="stem"); curve(w, [(9, 224), (20, 232), (24, 246)], 2.8, "F4FAFC", "petal", None, 1.2, 6, part="plume")
    w.blade([(-6, 30), (10, 24), (16, 8), (6, -10)], pts((0, 2), (.5, 4), (1, 0)), pts((0, 3), (.5, 7), (1, 0)), edge="b", th=2.4, seg=14, pal=pal("2F6A74", "8FD6DC", "F0FFFF", "FFFFFF"), hamon=2, glow="AEF4F4", part="low")
    for i, (x, l) in enumerate(((12, 44), (17, 34), (9, 56))): curve(w, [(3, 204), (x, 196), (x + 5, 204 - l * .6), (x - 2, 204 - l)], 3.8, ("BFECEE", "F4FAFC", "EBC4D6")[i], "petal", None, .9, 10, z=(i - 1) * 1.2, part="veil")
    w.band(200, 8, 11, M(GOLDC)); w.band(24, 6, 10, M(GOLDC))
    return w, L, -10


def valefor():
    """Stormheart Daggers: a pair on one grip, a long fang forward and a short one in reverse."""
    w = Weapon(34); L = 170; P_ = pal("1E1038", "5B38A8", "D8C4FF", "FFFFFF")
    w.blade([(0, 78), (-6, 104), (-3, 136), (12, 170)], pts((0, 6), (.35, 13), (.7, 9), (1, 0)), pts((0, 6), (.35, 6), (.7, 4), (1, 0)), edge="a", th=3, seg=18, pal=P_, hamon=2.6, glow="A67CFF", aura="6A38E0", lore=veins("C8A8FF", None, 1, .4), motes=4, mote=ico("bolt", "C8A8FF"))
    w.blade([(0, 32), (7, 12), (4, -14), (-10, -40)], pts((0, 5), (.4, 9), (1, 0)), pts((0, 5), (.4, 5), (1, 0)), edge="a", th=2.8, seg=14, pal=P_, hamon=2.2, glow="A67CFF", aura="6A38E0", part="low")
    w.grip(38, 72, 8.5, ("B8C4DC", "8290B0"), ("1E1038", "3A2270", "6A50B0"))
    for y in (34, 71): w.band(y, 5, 11.5, M(SILV))
    for s, y, d in ((-1, 74, 1), (1, 74, 1), (1, 36, -1), (-1, 36, -1)): curve(w, [(s * 3, y), (s * 15, y + d * 2), (s * 20, y + d * 13)], 3.6, "DCE4F4", "horn", None, 2.6, 7, part="claw")
    for i in range(3): curve(w, [(4, 76), (13 + i * 3, 86 + i * 9), (12 + i * 2, 100 + i * 14)], 3.6, "3A2270", "petal", None, 1.3, 6, z=(i % 2) * .7, part="mane")
    return w, L, -40


def vepar():
    """Wreckwater Anchor: a real ship's anchor, one fluke ground into a blade, a rusted chain down the haft."""
    w = Weapon(35); L = 240
    haft(w, 214, "2F6E74", "9A7A44", 8, "C0A878", grips=((.2, .42),), bands=(.1, .5), end="none")
    w.band(196, 34, 13, M("3C8A90"), d=11)
    w.blade([(2, 222), (-20, 216), (-39, 196), (-46, 168)], pts((0, 8), (.6, 9), (1, 1)), pts((0, 8), (.6, 7), (1, 1)), edge="b", th=6, seg=16, pal=pal("16383E", "3C8A90", "C8F4F0", "FFFFFF"), hamon=2.6, glow="58D8D0", aura="1E9A98", lore=spots("8A5A34", .1, 2), part="arm")
    w.blade([(-2, 222), (20, 216), (38, 198), (43, 176)], con(7), con(7), edge="", th=6, seg=14, pal=pal("16383E", "3C8A90", "9CD8D4", "FFFFFF"), hamon=0, lore=spots("8A5A34", .14, 2), part="arm")
    curve(w, [(-32, 164), (-47, 172), (-60, 190)], 13, "5FB4B4", ((0, .2), (1, 1)) and (lambda u: .25 + 1.1 * u if u < .6 else .91 * (1 - u) / .4), "58D8D0", 5, 12, part="fluke"); curve(w, [(30, 170), (44, 178), (55, 194)], 12, "3C8A90", (lambda u: .25 + 1.1 * u if u < .6 else .91 * (1 - u) / .4), None, 5, 12, lore=spots("8A5A34", .14, 2), part="fluke")
    curve(w, [(0, 226), (0, 240)], 7, "5FB4B4", "horn", None, 6, 4, part="crown")
    w.band(108, 7, 58, M("9A7A44"), d=8); [w.band(105, 13, 8, M("6E5228"), d=10, x=0) for _ in (0,)]
    for s in (1, -1): curve(w, [(s * 27, 104), (s * 27, 119)], 5, "9A7A44", "round", None, 6, 4, part="stock")
    chain(w, [(6, 190), (17, 164), (10, 140), (20, 116), (12, 92), (16, 62), (6, 40)], "A9B4BC", 9)
    for x, y in ((-10, 212), (15, 210), (-31, 200)): w.gem(y, 5, "E8DCC0", "FFFFFF", x=x, z=4, glow=False)
    curve(w, [(-3, 8), (-10, -4), (-4, -16)], 2.6, "4FA08C", "petal", None, .9, 8, part="weed"); w.band(2, 7, 12, M("9A7A44"))
    return w, L, -16


def agares():
    """Riptide Harpoon: one long iron with barbs that only point back, held in a crocodile's snout."""
    w = Weapon(36); L = 290
    haft(w, 190, "3A5A44", "A08C50", 6.4, "22382C", grips=((.28, .48),), bands=(.1, .58), end="spike")
    w.blade([(0, 192), (0, 240), (-3, 268), (0, 290)], pts((0, 5), (.6, 5), (.75, 9), (1, 0)), pts((0, 4), (.6, 4), (.75, 6), (1, 0)), edge="ab", th=3.4, seg=18, pal=pal("16302A", "4E9C80", "D8FFEE", "FFFFFF"), hamon=2, glow="6FF0C0", aura="1E9A70", lore=mid("9CFFDC"), motes=4, mote=ico("wave", "9CFFDC"))
    for y, s, l in ((262, -1, 17), (242, -1, 21), (222, -1, 25), (252, 1, 12)): curve(w, [(s * 2, y), (s * l * .7, y - 7), (s * l, y - 24)], 5.4, "6CC4A4", "horn", "6FF0C0", 2.6, 6, part="barb")
    for s, l in ((-1, 50), (1, 42)):
        curve(w, [(s * 4, 164), (s * 13, 178), (s * 11, 178 + l * .5), (s * 6, 172 + l)], 7, "3E7A58", "taper", None, 6, 11, lore=scales("22482E"), part="snout"); teeth(w, 188, 206, 8, 3, 6, BONE, -s, .3)
    for i in range(6): curve(w, [(4, 160 - i * 17), (12 - i * .6, 156 - i * 17), (15 - i * .8, 164 - i * 17)], 4.4, "4F9468", "horn", None, 2.4, 4, part="scute")
    w.gem(184, 4.4, "FFD23C", "FFF6C0", x=9, z=5); w.gem(184, 4.4, "FFD23C", "FFF6C0", x=9, z=-5); w.band(160, 7, 12, M("A08C50"))
    return w, L, -8


def crocell():
    """Frost Sage Staff: old white wood that split under the ice growing out of it, taller on one side; icicles hang from the break."""
    w = Weapon(37); L = 250
    haft(w, 176, "B8C8D4", "7FB8D8", 6.4, "4C7A9C", grips=((.36, .54),), bands=(.12, .7), end="spike")
    I = pal("3C7CA8", "9CDCF8", "F0FCFF", "FFFFFF")
    for x0, y0, x1, y1, k, z in ((-2, 172, -9, 250, 8.5, 0), (5, 172, 12, 226, 7, 1.4), (-8, 170, -25, 214, 5.6, -1.4), (10, 168, 25, 200, 5, 0), (1, 172, 1, 206, 6, 3.4), (-3, 170, -16, 192, 4, 3)):
        w.blade([(x0, y0), ((x0 * .25 + x1 * .75), y0 * .25 + y1 * .75), (x1, y1)], pts((0, k * .6), (.72, k), (1, 0)), pts((0, k * .6), (.72, k), (1, 0)), edge="ab", th=k * .75, seg=8, pal=I, hamon=1.6, glow="A8ECFF", aura="58BCF0" if k > 6 else None, lore=draw([(4, 3), (24, 8), (40, 4)], "FFFFFF"), z=z, part="ice", motes=3 if k > 8 else 0, mote=ico("snow", "D8F6FF"))
    for s, x, y, l in ((1, 9, 164, 24), (-1, 9, 162, 32), (1, 15, 166, 14), (-1, 15, 165, 18)): curve(w, [(s * x, y), (s * x, y - l)], 2.6, "BFECFF", "horn", "A8ECFF", 2.2, 3, part="icicle")
    for s in (1, -1): curve(w, [(s * 2, 150), (s * 9, 160), (s * 17, 168)], 4, "D4DEE6", "horn", None, 4, 6, part="split")
    coil(w, 20, 80, 5, "9CDCF8", 1.5, 1, 1.6, "A8ECFF", .3)
    return w, L, -8


def vassago():
    """Abyssal Scythe: the lower jaw of something from the deep sea; its teeth are the inner edge, a lure burns behind it."""
    w = Weapon(38); L = 280
    haft(w, 246, "1C2C5C", "7C92C8", 6.6, "0E1636", grips=((.22, .36), (.5, .62)), bands=(.08, .42, .7), end="spike")
    w.blade([(6, 244), (-22, 262), (-56, 258), (-84, 234), (-100, 196)], pts((0, 9), (.35, 13), (.75, 8), (1, 0)), pts((0, 8), (.35, 8), (.75, 5), (1, 0)), edge="a", th=3.4, seg=26, pal=pal("080E26", "24408C", "9CC4FF", "FFFFFF"), hamon=2.8, glow="4C8CFF", aura="1C3CC0", lore=both(scales("142860"), mid("6FB0FF", None, .1, .7)), motes=5, mote=ico("bubble", "8CC0FF"))
    for i in range(6):
        t = i / 5; x = -14 - 62 * t; y = 246 - 4 * t - 26 * t * t; curve(w, [(x, y), (x + 1, y - 9), (x + 5, y - 18 + 5 * t)], 3.2, BONE, "horn", None, 2.4, 4, part="tooth")
    for i in range(4): curve(w, [(-8 - i * 15, 262 + (i in (1, 2)) * 3), (-2 - i * 15, 274 + (i in (1, 2)) * 5), (6 - i * 15, 280 + (i in (1, 2)) * 3)], 5.4, "2F54A8", "horn", None, 1.6, 5, lore=bars("6FB0FF", 6, 1), part="fin")
    curve(w, [(4, 246), (20, 256), (31, 246), (30, 228)], 1.6, "24408C", "even", None, 1.8, 10, part="lure"); spr(w, 30, 222, "drop", "8CF0FF", 1.6, 230, hi="FFFFFF")
    w.band(236, 14, 13, M("3C5CA8"), d=11); chain(w, [(4, 40), (14, 26), (8, 8), (15, -10)], "7C92C8", 7)
    return w, L, -8


def furfur():
    """War Horn: one great curled horn bound in silver, a stag's antlers on it."""
    w = Weapon(39); L = 190
    way_ = [(0, 0), (-3, 34), (0, 70), (12, 104), (32, 132), (58, 152)]
    w.blade(way_, pts((0, 3), (.3, 5.5), (.7, 11), (1, 21)), pts((0, 3), (.3, 5.5), (.7, 11), (1, 21)), edge="", th=9, seg=22, pal=pal("2A1A44", "8A68B8", "E8DCF8", "FFFFFF"), hamon=0, lore=both(bars("6A4A98", 17, 2, False), veins("E0C8FF", None, 1, .3)), part="horn")
    w.blade([(48, 170), (60, 154), (68, 132)], con(4.6), con(4.6), edge="", th=12, seg=8, pal=C(SILV), hamon=0, lore=runes("D8B0FF", None, 9), part="rim")
    w.blade([(56, 166), (63, 153), (68, 138)], con(1.6), con(1.6), edge="", th=8, seg=6, pal=C("E8D0FF"), hamon=0, glow="D8B0FF", part="mouth")
    for (x, y), a in (((-1, 62), 0), ((9, 98), .5), ((-3, 26), -.1)): w.blade([(x - 11 + a * 4, y + a * 9), (x + 11 - a * 4, y - a * 9)], con(2.6), con(2.6), edge="", th=9, seg=2, pal=C(SILV), hamon=0, part="clasp")
    for z in (4, -4):
        curve(w, [(2, 78), (-14, 92), (-20, 114), (-12, 138)], 3.4, BONE, "horn", None, 3, 12, z=z, part="antler")
        for a in ([(-13, 92), (-27, 96), (-35, 108)], [(-19, 110), (-31, 120), (-34, 134)], [(-17, 122), (-6, 128), (-1, 142)]): curve(w, a, 2.4, BONE, "horn", None, 2.4, 6, z=z, part="antler")
    curve(w, [(0, 0), (1, -9)], 3.6, SILV, "even", None, 4, 3, part="mouthpiece"); curve(w, [(-6, 60), (-20, 44), (-16, 26), (-4, 24)], 1.4, "B08CE0", "even", None, .9, 9, part="strap")
    about(w, 158, 0.1, 18, "note", "E8D0FF", 3, 1.2)
    return w, 176, -9


def barbatos():
    """Greenwood Bow: a living branch that was never cut; thorns outside, leaves at the tips, a vine for a string."""
    def more(w, T):
        for u in (1, -1):
            for x, y, dx, dy in ((14, 30, 13, 4), (20, 54, 12, 10), (16, 76, 11, 13)): curve(w, [(x, T + u * y), (x + dx * .7, T + u * (y + dy * .3)), (x + dx, T + u * (y + dy))], 2.6, "5E4426", "horn", None, 2.4, 4, part="thorn")
            for x, y, dx, dy in ((18, 42, 13, 15), (17, 66, 15, 9), (4, 90, 12, 14), (-4, 92, -9, 16), (10, 84, 17, 3)): curve(w, [(x, T + u * y), (x + dx * .5, T + u * (y + dy * .7)), (x + dx, T + u * (y + dy))], 4.6, "4FA848" if y % 4 else "3C8A50", "petal", "7CE070" if y > 80 else None, 1, 5, lore=mid("DCFFA8"), part="leaf")
    w, L = bow(40, [(1, 0), (10, 18), (19, 42), (16, 68), (2, 88), (-10, 97)], "7A5A34", 5.4, None, "A8E890", "3C6A34", "7A5A34", lore=draw([(4, 3), (40, 6), (80, 3)], "4FA848"), th=4.6, extra=more, prof="horn")
    return w, L, None


def gusion():
    """Mirrorwater Rapier: two needle blades, the second the mirror image of the first, and a guard of running water."""
    w = Weapon(41); L = 250; P_ = pal("1C4468", "7CC4EC", "F0FCFF", "FFFFFF")
    blade(w, 52, L, 4.4, P_, "taper", glow="A8E8FF", aura="3CA0E8", lore=mid("E8FCFF"), mote=("drop", "BFF0FF"), n=5, x=-4, th=2.6)
    w.blade([(5, 52), (7, 110), (6, 160), (9, 196)], pts((0, 2.6), (.7, 2.6), (1, 0)), pts((0, 2.6), (.7, 2.6), (1, 0)), edge="ab", th=1.6, seg=14, pal=pal("3C7CA8", "BFECFF", "FFFFFF", "FFFFFF"), hamon=1, glow="BFF0FF", part="mirror")
    for y in (74, 104): w.band(y, 3, 16, M(SILV), d=4)
    for z in (4, -4): curve(w, [(2, 50), (-16, 50), (-25, 38), (-22, 18), (-6, 6)], 3.4, "7CC4EC", "spindle", "A8E8FF", 1.6, 16, z=z, part="guard")
    curve(w, [(-2, 50), (17, 54), (27, 66), (20, 78), (13, 70)], 3.4, "4C9CD0", "horn", "A8E8FF", 2.6, 14, part="guard"); curve(w, [(-6, 52), (-18, 60), (-22, 72)], 3, SILV, "horn", None, 2, 7, part="guard")
    hilt(w, "24507C", SILV, 10, 46, None, "spike", 7.4)
    return w, L, -8


def dantalion():
    """Scholar Staff: an open book rides on it, its pages lift and fly; a quill for a spike."""
    w = Weapon(42); L = 250
    haft(w, 176, "6A5488", GOLDC, 5.8, "3C2C58", grips=((.36, .54),), bands=(.1, .66, .92), end="spike")
    for s in (1, -1):                                                         # each half of the book is a leaf of the cover, a block of pages on it, and one page that lifts
        curl = lambda d, r: [(s * 3, 186 + d), (s * 17, 181 + d + r), (s * 33, 187 + d + r * 1.6), (s * 44, 200 + d + r * 1.4)]
        for d, r, k, th, c in ((0, 0, 3.4, 26, "5A3C94"), (5, 0, 3.2, 22, "E8DCB8"), (10, 1.5, 1.6, 21, "FFF8E4"), (13, 12, .9, 19, "FFFDF2")): curve(w, curl(d, r), k, c, "even", "C8A8FF" if r > 9 else None, th, 9, part="book")
        for z in (13.6, -13.6): w.band(184, 5, 6, M(GOLDC), d=2, x=s * 40) if z > 0 else None
        curve(w, [(s * 44, 196), (s * 47, 206), (s * 42, 212)], 3, GOLDC, "horn", None, 27, 4, part="corner")
    w.band(168, 14, 9, M(GOLDC), d=9); w.band(180, 12, 7, M("5A3C94"), d=27); spr(w, 0, 222, "eye", "B48CFF", 2.2, 220, hi="FFFFFF")
    for x, y, r in ((-24, 234, 8), (8, 246, 7), (27, 238, 6)): curve(w, [(x - r, y - 3), (x, y + 2), (x + r, y - 1)], r * .8, "FFFAEA", "even", "C8A8FF", .8, 3, lore=bars("8A76B0", 4, 1, False), part="loose")
    curve(w, [(4, 168), (16, 190 - 34), (24, 132), (18, 112)], 5, "7C5CB0", "petal", None, 1.2, 9, lore=mid("E8D8FF"), part="quill"); curve(w, [(-4, 168), (-13, 158), (-11, 138)], 2.4, "C03C50", "even", None, .8, 7, part="mark")
    return w, L, -8


def alloces():
    """Lion-Eye Longsword: a straight, heavy blade out of a roaring mane; the eye is cut into the steel, not set on it."""
    w = Weapon(43); L = 250; P_ = pal("5A2A0C", "D07A24", "FFE8B0", "FFFFFF")
    w.blade([(0, 60), (0, 150), (0, 250)], pts((0, 11), (.12, 13), (.16, 9.5), (.84, 11), (1, 0)), pts((0, 11), (.12, 13), (.16, 9.5), (.84, 11), (1, 0)), edge="ab", th=3.4, seg=30, pal=P_, hamon=2.6, glow="FFB040", aura="FF7A10", lore=both(mid("FFD070", None, .3, .86), emblem("eye", "FFD23C", "FFFFFF", .15, .5, 2)), motes=6, mote=ico("spark", "FFC860"))
    for i in range(7):                                                         # the mane, blown back from the blade on both sides
        for s in (1, -1):
            a = math.radians(-38 + i * 19); r = 33 - abs(i - 2) * 3; curve(w, [(s * 4, 56), (s * r * .6 * math.cos(a), 56 + r * .6 * math.sin(a) + 3), (s * r * math.cos(a), 56 + r * math.sin(a))], 5, ("C05A18", "E8923C", "8A3A10")[i % 3], "horn", None, 5 - i * .4, 6, z=(i % 2 - .5) * 2, part="mane")
    for s in (1, -1): curve(w, [(s * 5, 62), (s * 9, 74), (s * 6, 84)], 3, BONE, "horn", None, 3, 5, part="fang")
    hilt(w, "6A2A10", GOLDC, 8, 48, None, "claw", 8.6)
    for i in range(3): curve(w, [(0, 0), (4 * (i - 1), -14), (9 * (i - 1), -26)], 3, "C05A18" if i % 2 else "E8923C", "petal", None, 1.6, 6, part="tail")
    return w, L, -26


def glasya_labolas():
    """Slaughter Fangs: a hound's upper jaw worn on the fist, three saw-backed fangs of different length."""
    w = Weapon(44); L = 200
    for x, y, bx, k, z in ((-15, 190, -14, 8, 0), (2, 200, -9, 8.6, 1), (17, 166, -4, 7, 0)):
        w.blade([(x, 62), (x + 5, 110), (x + bx, y)], pts((0, k), (.5, k), (1, 0)), W("saw", k * .8), edge="a", th=3, seg=24, pal=pal("3A1014", "B8A48C", "FFF4E0", "FFFFFF"), hamon=2, glow="FF4A40", aura="C01820", lore=both(fade("FFF0DC", .4), veins("D8242C", "FF7A6A", 1, .4)), z=z, part="fang")
    box(w, 44, 68, 50, 17, "8A1E24", lore=spots("4C0A10", .16, 2)); box(w, 66, 74, 42, 13, "C8B898")
    for s in (1, -1):
        curve(w, [(s * 22, 60), (s * 34, 70), (s * 31, 94)], 6, "C8B898", "horn", None, 4, 8, part="ear"); w.gem(58, 5, "FF3020", "FFE0A0", x=s * 12, z=8.8)
        curve(w, [(s * 24, 50), (s * 33, 36), (s * 27, 18)], 5, "8A1E24", "horn", None, 4, 8, part="plate")
    w.grip(18, 44, 9, ("C8B898", "A08C70"), ("3A0A10", "6A141C", "9A3038")); w.band(14, 5, 13, M("C8B898"))
    chain(w, [(0, 13), (6, 2), (-2, -12), (5, -26)], "A05048", 7)
    return w, L, -26


def belial():
    """Hollow Throne Blade: the middle of the blade is missing; two halves meet only at the tip, and nothing sits on the throne between them."""
    w = Weapon(45); L = 250; P_ = pal("1A0612", "7A1440", "FFB0D0", "FFFFFF")
    w.blade([(-5, 60), (-13, 110), (-12, 176), (0, 250)], pts((0, 5), (.2, 7), (.75, 6), (1, 0)), pts((0, 3), (.2, 4), (.75, 3.4), (1, 0)), edge="a", th=3.2, seg=22, pal=P_, hamon=2.4, glow="FF6CA8", aura="E01C70", lore=runes("FF9CC4", None, 15), motes=5, mote=ico("shard", "FF9CC4"))
    w.blade([(5, 60), (13, 110), (12, 176), (1, 238)], pts((0, 3), (.2, 4), (.75, 3.4), (1, 0)), pts((0, 5), (.2, 7), (.75, 6), (1, 0)), edge="b", th=3.2, seg=22, pal=P_, hamon=2.4, glow="FF6CA8", aura="E01C70", lore=runes("FF9CC4", None, 15), part="blade2")
    for i in range(4): curve(w, [(0, 84 + i * 30), (0, 104 + i * 30)], 2.4, "FFD8E8", "spindle", "FF6CA8", 2, 3, part="void")
    for x, h in ((0, 0), (11, 26), (-11, 26), (21, 36), (-21, 36)):            # the back of a throne
        if h: curve(w, [(x * .6, 50), (x, 58), (x * 1.12, 52 + h)], 3.6, "2A0C1C", "taper", None, 5, 7, part="throne"); w.gem(52 + h, 4, GOLDC, "FFF0B0", x=x * 1.12, glow=False)
    w.band(50, 7, 46, M(GOLDC), d=9); hilt(w, "4C0E2C", GOLDC, 8, 46, None, "spike", 8.4)
    curve(w, [(3, 6), (12, -6), (7, -22), (14, -36)], 3, "9A1C50", "petal", None, .9, 10, part="ribbon")
    return w, L, -36


# ---------------------------------------------------------------- the seventeen that are the mod's own
def marchosias():
    """Ember Claws: a wolf's paw of black iron, five hooked claws still glowing from the forge."""
    w = Weapon(51); L = 170
    for i, (x, y, l) in enumerate(((-24, 58, 74), (-12, 68, 96), (2, 72, 98), (16, 66, 84))):
        w.blade([(x, y), (x + 3, y + l * .5), (x - 13, y + l)], pts((0, 6.4), (.4, 7), (1, 0)), pts((0, 6.4), (.4, 5), (1, 0)), edge="a", th=4, seg=14, pal=pal("2A1410", "5C2A1C", "FF9A3C", "FFF0B0"), hamon=2.6, glow="FF7A1E", aura="FF4A08", lore=fade("FF7A1E", .35), z=(i % 2) * 1.2, part="claw", motes=2, mote=ico("flame", "FF9A3C"))
    curve(w, [(26, 38), (40, 52), (36, 76)], 6, "5C2A1C", "horn", "FF7A1E", 4, 8, lore=fade("FF9A3C", .4), part="thumb")
    for x, y in ((-24, 52), (-11, 60), (3, 62), (17, 56)): w.gem(y, 14, "3A2A28", "8A6A60", x=x, glow=False)
    box(w, 24, 56, 52, 18, "3A2A28", lore=both(emblem("paw", "FF7A1E", "FFD890", .5, .5, 3), spots("241816", .2, 2)))
    for i in range(7): curve(w, [(-26 + i * 8.6, 28), (-29 + i * 9.6, 14), (-27 + i * 9, -2 - (i % 2) * 7)], 5, ("6A4A3C", "8A6450", "4C342C")[i % 3], "petal", None, 2.4, 6, z=(i % 2 - .5) * 5, part="fur")
    return w, L, -9


def sitri():
    """Dawn Bow: two wings of light opened by a rising sun; the rays run outward, there is no sun disc."""
    def more(w, T):
        for u in (1, -1):
            for i in range(6):
                x, y = ((9, 15), (15, 28), (18, 42), (17, 57), (11, 72), (2, 84))[i]; a = math.radians((8, 20, 34, 48, 62, 76)[i]); l = (34, 33, 30, 26, 21, 16)[i]
                curve(w, [(x, T + u * y), (x + l * .5 * math.cos(a - .1), T + u * (y + l * .5 * math.sin(a - .1))), (x + l * math.cos(a), T + u * (y + l * math.sin(a)))], 4, ("FFE9A8", "FFC64A")[i % 2], "petal", "FFD860", 1.4, 6, z=(i % 2) * .8, lore=fade("FFFFFF", .6), part="ray")
        curve(w, [(8, T), (24, T), (44, T)], 3.4, "FFF6D0", "horn", "FFE9A8", 3, 5, part="ray")
    w, L = bow(52, [(1, 0), (10, 14), (18, 38), (16, 62), (2, 86), (-8, 98)], "E8B040", 4.4, "FFE080", "FFF6C8", "8A4A1C", GOLDC, lore=mid("FFF6D0"), th=3.4, extra=more, prof="taper", mote=("spark", "FFE9A8"))
    return w, L, None


def bifron():
    """Storm Glaive: every blade is there twice, the blow and its echo, at both ends."""
    w = Weapon(53); L = 300
    haft(w, 206, "3C2C78", "A8A0D8", 5.6, "1E163C", y0=72, grips=((.5, .68),), bands=(.4, .9), end="none")
    for f, y in ((1, 202), (-1, 76)):
        Y = lambda d: y + f * d
        for x, z, l, c, gl in ((0, 0, 1, pal("1A1040", "5A3CC8", "D0C4FF", "FFFFFF"), "9C84FF"), (11, 3, .86, pal("5A4CA0", "A89CE8", "F0ECFF", "FFFFFF"), "D0C4FF")):
            P1, P2 = pts((0, 5), (.3, 11), (.75, 8), (1, 0)), pts((0, 4), (.3, 4), (.75, 3), (1, 0)); s = f
            w.blade([(x, Y(0)), (x - s * 2, Y(34 * l)), (x + s * 5, Y(62 * l)), (x - s * 8, Y((98 if f > 0 else 84) * l))], P1, P2, edge="a", th=2.6 if z == 0 else 1.2, seg=18, pal=c, hamon=2.4, glow=gl, aura="5A3CFF" if z == 0 else None, z=z, lore=veins("D0C4FF", None, 1, .5) if z == 0 else None, part="blade%d%d" % (f, z), motes=3 if z == 0 else 0, mote=ico("bolt", "D0C4FF"))
        curve(w, [(-3, Y(2)), (-13, Y(-4)), (-17, Y(-16))], 3.4, "A8A0D8", "horn", None, 2.6, 7, part="hook"); curve(w, [(3, Y(2)), (14, Y(-3)), (22, Y(6))], 3.4, "A8A0D8", "horn", None, 2.6, 7, part="hook")
    return w, L, -8


def bael():
    """Crown Claymore: a king's slab of stone and gold, broken long ago; its own weight holds the pieces in the air."""
    w = Weapon(54); L = 270; P_ = pal("3A3428", "A89468", "FFF0C0", "FFFFFF")
    for i, (y0, y1, x, k0, k1, tilt) in enumerate(((60, 128, 0, 16, 17, 0), (136, 178, 2, 17, 16, 2), (187, 218, -3, 16, 14.5, -3), (228, 270, 1, 13.5, 0, 2))):
        w.blade([(x, y0), (x + tilt, y1)], lambda u, a=k0, b=k1: a + (b - a) * u + (1.8 if int(u * 9) % 3 == 1 else 0) * (b > 0), lambda u, a=k0, b=k1: a + (b - a) * u, edge="ab", th=5.4, seg=9, pal=P_, hamon=3, glow="FFD860", aura="E8A820", lore=both(runes("FFE080", "FFFFFF", 10), draw([(0, 9), (12, 15), (22, 11), (40, 18)], "6A5A38", "FFD860", 1)), part="slab%d" % i)
    for x, y, s in ((-23, 133, 5), (22, 183, 4), (19, 224, 5), (-19, 222, 3.4), (-24, 180, 3)): curve(w, [(x, y - s), (x, y + s)], s * .9, "A89468", "spindle", "FFD860", 4, 3, part="chip")
    w.band(50, 8, 52, M(GOLDC), d=11)
    for i in range(5): x = (i - 2) * 12.5; curve(w, [(x, 56), (x * 1.08, 68), (x * 1.15, 82 - abs(i - 2) * -2)], 4.6, GOLDC, "horn", None, 4.6, 5, z=5.4, part="crown"); curve(w, [(x, 56), (x * 1.15, 80)], 4.6, GOLDC, "horn", None, 4.6, 4, z=-5.4, part="crown")
    hilt(w, "6A1E24", GOLDC, 8, 47, None, "spike", 9.6)
    return w, L, -8


def shax():
    """Dove-Feather Fans: one fan thrown open towards the enemy, the second still closed against it."""
    w = Weapon(55); L = 170
    for i in range(10):
        a = math.radians(172 - i * 13.4); l = 98 - abs(i - 4) * 2.6; cs, sn = math.cos(a), math.sin(a)
        curve(w, [(cs * 10, 56 + sn * 10), (cs * l * .6 + 2, 56 + sn * l * .6), (cs * l, 56 + sn * l)], 11.5, pal("7C88A4", ("F4F6FC", "D8DEEC")[i % 2], "FFFFFF", "FFFFFF"), ((0, 0), (1, 1)) and (lambda u: .16 + .84 * math.sin(min(1, u * 1.12) * 2.5) if u < .97 else .1), "C8D4F8" if i % 2 else None, 1.2, 11, z=i * .55 - 2.5, lore=both(mid("B4C0DC", "8C9CC4", 0, .95), fade("AFC4F0", .72)), part="feather")
        curve(w, [(0, 52), (cs * 50, 56 + sn * 50)], 1.7, SILV, "even", None, 1.8, 3, z=i * .55 - 2, part="rib")
    for i in range(3): curve(w, [(3, 50), (25 + i * 5, 64 + i * 3), (50 + i * 9, 74 + i * 9)], 4, ("F4F6FC", "D8DEEC", "B4C0DC")[i], "petal", None, 1.6, 6, z=6 + i, part="closed")
    w.grip(8, 46, 7.6, ("D8DEEC", "A8B4D0"), ("4C5878", "7484AC", "A8B4D0")); w.band(44, 8, 14, M(SILV), d=11); w.band(4, 5, 10, M(SILV))
    for s, l in ((1, 34), (-1, 24)): curve(w, [(s, 6), (s * 7, -6), (s * 4, 6 - l)], 2.4, "F4F6FC", "petal", None, .9, 8, part="tassel")
    return w, 156, -28


def buer():
    """Wheel Staff: a young fern still rolled up, that is the wheel; the spokes are its leaves, and it opens towards the enemy."""
    w = Weapon(56); L = 250
    haft(w, 150, "6A7A34", "A8C060", 6, "3C4C1C", grips=((.42, .62),), bands=(), end="spike")
    sp = [(2, 146), (12, 172), (14, 200)] + [(-12 + r * math.cos(a), 208 + r * math.sin(a)) for a, r in ((t, 27 - 2.9 * t) for t in np.linspace(.3, 8.2, 24))]
    w.blade(sp, pts((0, 4.6), (.4, 4.4), (1, 2)), pts((0, 4.6), (.4, 4.4), (1, 2)), edge="", th=5, seg=40, pal=pal("2C4C14", "7CB83C", "E0FF9C", "FFFFFF"), hamon=0, glow="B4F060", lore=bars("4C8424", 9, 2, False), part="fern")
    for a in range(9):
        t = -.2 + a * .52; x, y = -12 + 27 * math.cos(t), 208 + 27 * math.sin(t); n = 13 + (a % 2) * 5
        curve(w, [(x, y), (x + n * .55 * math.cos(t - .3), y + n * .55 * math.sin(t - .3)), (x + n * math.cos(t), y + n * math.sin(t))], 4.8, ("5CA83C", "9CD04C")[a % 2], "petal", "C8FF7C" if a % 3 == 0 else None, 1.2, 5, lore=mid("F0FFC0"), part="leaf")
    for s, y in ((1, 30), (-1, 52), (1, 104), (-1, 122), (1, 138)): curve(w, [(s * 3, y), (s * 11, y + 4), (s * 19, y + 15)], 4.6, "5CA83C", "petal", None, 1.2, 5, lore=mid("DCFFA8"), part="leaf")
    coil(w, 10, 146, 5.4, "9CD04C", 3, 1, 1.4); about(w, 208, 30, 22, "leaf", "C8FF7C", 4, 1.1)
    return w, L, -8


def andrealphus():
    """Starfall Lance: a slim cone of night sky, a peacock's tail of stars streaming back from the guard."""
    w = Weapon(57); L = 310; P_ = pal("0C1440", "2C50B8", "BFD8FF", "FFFFFF")
    haft(w, 128, "24388C", GOLDC, 6, "101C50", grips=((.36, .62),), bands=(.14,), end="spike")
    w.blade([(0, 126), (0, 220), (0, 310)], pts((0, 11), (.1, 9), (1, 0)), pts((0, 11), (.1, 9), (1, 0)), edge="ab", th=8, seg=24, pal=P_, hamon=2, glow="8CB8FF", aura="3C6CFF", lore=both(spots("FFF6D0", .05, 1), draw([(10, 4), (50, 9), (100, 7), (150, 8)], "BFD8FF")), motes=7, mote=ico("star", "FFF0B0"))
    for s in (1, -1):
        for i in range(6):
            a = math.radians(-78 + i * 21); l = 72 - i * 7.6; x, y = s * l * math.cos(a), 126 + l * math.sin(a)
            curve(w, [(s * 4, 126), (x * .62, 126 + (y - 126) * .5), (x, y)], 5.4, ("1E6C8C", "2C50B8", "2C9C94")[i % 3], "falchion", None, 1.2, 8, z=(i % 2 - .5) * 1.4, lore=both(mid("FFE9A8", None, 0, .7), emblem("dot", "FFF0B0", "FFFFFF", .8, .5, 2)), part="tail")
    w.band(120, 9, 17, M(GOLDC), d=15)
    return w, L, -8


def kimaris():
    """Dark Steed Lance: a black war lance over a horse's head; its mane is violet fire."""
    w = Weapon(58); L = 310
    haft(w, 116, "2C2234", "9C8CB4", 7, "4C2C5C", grips=((.3, .6),), bands=(.12,), end="cap")
    for i in range(4): blade(w, 150 + i * 38, 194 + i * 40, 11.5 - i * 2.5, pal("120C1C", "4C3C64", "D8C0F4", "FFFFFF"), "tooth" if i < 3 else "horn", glow="B06CFF", aura="6A20C8", edge="ab", th=9 - i * 1.6, seg=9, lore=veins("B06CFF", None, 1, .3), part="cone%d" % i)
    K = pal("0C0812", "3A2C4C", "8C78B0", "FFFFFF")
    w.blade([(2, 112), (-4, 136), (-16, 150), (-34, 138), (-42, 126)], pts((0, 13), (.4, 13), (.65, 11), (1, 5)), pts((0, 13), (.4, 12), (.65, 9), (1, 6)), edge="", th=11, seg=18, pal=K, hamon=0, lore=spots("241A30", .12, 2), part="horse")
    for z in (3, -3): curve(w, [(-3, 154), (0, 166), (-4, 176)], 4, "3A2C4C", "petal", None, 2.6, 5, z=z, part="ear"); w.gem(147, 4.4, "D08CFF", "FFFFFF", x=-19, z=z * 2.2)
    curve(w, [(-28, 151), (-31, 138), (-28, 124)], 2, "9C8CB4", "even", None, 12.6, 5, part="bridle")
    for i in range(6): curve(w, [(8, 152 - i * 8), (24 + i, 158 - i * 9), (32 + i * 2, 148 - i * 10), (46 - i * 2, 156 - i * 13)], 5, ("6A20C8", "A05CF0")[i % 2], "horn", "B06CFF", 2, 8, z=(i % 2 - .5) * 3, lore=fade("E8C8FF", .5), part="mane")
    w.band(106, 8, 16, M("9C8CB4"), d=14)
    return w, L, None


def amdusias():
    """Alicorn Rapier: the horn itself, wound and pearly, over a small lyre whose strings you can see."""
    w = Weapon(59); L = 250
    w.pole(74, 238, 8, "EFE0F4", "FFFFFF", "A884C0", part="horn") if False else None
    w.blade([(0, 70), (0, 160), (0, 250)], pts((0, 7), (1, 0)), pts((0, 7), (1, 0)), edge="", th=7, seg=22, pal=pal("8C68A8", "EFE0F4", "FFFFFF", "FFFFFF"), hamon=0, glow="F0C8FF", aura="C070F0", lore=lambda a, g, R: [(a.__setitem__((r, c), [*rgb("A884C0"), 255]), g.__setitem__((r, c), [*rgb("E8B0FF"), 200])) for r in range(a.shape[0]) for c in range(a.shape[1]) if (c + r * 2) % 13 < 2], motes=6, mote=ico("note", "F0C8FF"))
    for s in (1, -1): curve(w, [(s * 3, 48), (s * 17, 54), (s * 20, 72), (s * 13, 86), (s * 20, 100)], 3.6, GOLDC, "horn", None, 4, 14, part="lyre")
    for x in (-10, -5.5, 5.5, 10): curve(w, [(x, 54), (x, 88)], .8, "FFF6FF", "even", "F0C8FF", .8, 2, part="string")
    w.band(86, 3.4, 30, M(GOLDC), d=4); w.band(46, 6, 14, M(GOLDC)); hilt(w, "7C4C98", GOLDC, 8, 44, None, "wing", 7.4)
    curve(w, [(2, 4), (12, -8), (6, -22), (15, -34)], 3, "D89CE8", "petal", None, .9, 10, part="ribbon")
    return w, L, -34


def decarabia():
    """Star-Shell Pincers: a crab's claw of amber crystal, the great finger in front, the small one behind, teeth between."""
    w = Weapon(60); L = 210; P_ = pal("6A3C10", "E0A040", "FFF0C0", "FFFFFF")
    w.blade([(-4, 66), (-32, 96), (-34, 146), (-6, 210)], pts((0, 9), (.35, 17), (.7, 11), (1, 0)), pts((0, 9), (.35, 9), (.7, 6), (1, 0)), edge="b", th=8, seg=20, pal=P_, hamon=3, glow="FFD060", aura="F09018", lore=both(scales("B87424"), draw([(6, 12), (40, 18), (80, 10)], "FFF6D0")), motes=5, mote=ico("shard", "FFE9A8"))
    w.blade([(6, 66), (28, 88), (32, 120), (12, 164)], pts((0, 7), (.4, 7), (1, 0)), pts((0, 7), (.4, 11), (1, 0)), edge="a", th=6.4, seg=16, pal=P_, hamon=2.6, glow="FFD060", aura="F09018", lore=scales("B87424"), part="finger")
    for x, y, d in ((-25, 104, 1), (-25, 122, 1), (-22, 142, 1), (20, 100, -1), (23, 118, -1)): curve(w, [(x, y), (x + d * 12, y + 5)], 5, "FFF6E0", "horn", "FFE9A8", 3.4, 3, part="tooth")
    for x, y, a in ((-40, 112, 2.6), (-38, 134, 2.3), (-26, 86, 3.3), (38, 104, .3), (24, 78, -.2)): curve(w, [(x, y), (x + 13 * math.cos(a), y + 13 * math.sin(a))], 4, "FFD890", "horn", "FFD060", 4, 3, part="spine")
    box(w, 50, 70, 27, 15, "C88430", lore=bars("8A5418", 7, 2, False)); w.grip(8, 48, 9, ("FFE0A0", "C88430"), ("4C2C10", "8A5418", "C88430")); w.band(4, 6, 13, M(GOLDC)); w.band(46, 6, 13, M(GOLDC))
    return w, L, None


def seere():
    """Swift Wind Sabre: a thin sabre and the two places where it was a moment ago."""
    w = Weapon(61); L = 250
    for i, (al, z, c) in enumerate(((0, 0, pal("3C5048", "B8D4C0", "FFFFFF", "FFFFFF")), (13, 1.6, pal("7CA48C", "D4F0DC", "FFFFFF", "FFFFFF")), (25, -1.6, pal("A8CCB4", "E8FCEC", "FFFFFF", "FFFFFF")))):
        l = 1 - i * .13; w.blade([(al * .25, 56), (al * .6 - 9 * l, 56 + 78 * l), (al * .9 - 6 * l, 56 + 140 * l), (al + 14 * l, 56 + 194 * l)], pts((0, 4), (.5, 6.4 - i * 1.6), (1, 0)), pts((0, 3), (.5, 3 - i * .7), (1, 0)), edge="a", th=2.6 - i * .9, seg=20, pal=c, hamon=2 - i * .5, glow="C8FFDC", aura="7CE8A8" if i == 0 else None, z=z, part="blade%d" % i, lore=draw([(20, 4), (60, 6), (110, 4)], "9CF0BC") if i == 0 else None, motes=5 if i == 0 else 0, mote=ico("feather", "D4FFE4"))
    curve(w, [(3, 54), (-13, 56), (-20, 44), (-17, 24), (-3, 10)], 2.8, "D8C478", "spindle", None, 3, 16, part="guard"); curve(w, [(-2, 54), (12, 52), (22, 60)], 3, "D8C478", "horn", None, 3, 7, part="guard")
    for i in range(3): curve(w, [(4, 50), (17 + i * 5, 44 - i * 5), (32 + i * 3, 46 - i * 12)], 3.8, "E8FCEC", "petal", "C8FFDC", 1.1, 6, z=(i % 2) * .8, part="wing")
    hilt(w, "4C7460", "D8C478", 8, 50, None, "wing", 7.6)
    curve(w, [(1, 2), (9, -10), (18, -14), (30, -26)], 2.6, "B8E4C8", "petal", None, .9, 9, part="ribbon")
    return w, L, -26


def andromalius():
    """Seeker Spear: a pair of scales. The beam crosses under the point, a blade hangs heavy on one arm and light on the other; a snake holds it level."""
    w = Weapon(62); L = 300
    haft(w, 222, "2C2C6C", "C8CCE8", 5.6, "14143C", grips=((.32, .5),), bands=(.12, .6), end="spike")
    w.blade([(0, 222), (0, 262), (0, 300)], pts((0, 4), (.3, 10), (.42, 7), (1, 0)), pts((0, 4), (.3, 10), (.42, 7), (1, 0)), edge="ab", th=3, seg=16, pal=pal("10103C", "4C4CC0", "D8DCFF", "FFFFFF"), hamon=2.2, glow="8C9CFF", aura="3C48F0", lore=mid("D8DCFF"), motes=4, mote=ico("bolt", "BFC8FF"))
    curve(w, [(-46, 208), (-24, 219), (0, 215), (22, 221), (40, 214)], 3, "C8CCE8", "even", None, 4, 16, part="beam")
    for s, x, y, l in ((-1, -45, 208, 24), (1, 39, 214, 14)):
        for d in (-9, 9): curve(w, [(x, y), (x + d, y - l)], .8, "C8CCE8", "even", None, .8, 3, part="cord")
        curve(w, [(x - 15, y - l + 2), (x - 8, y - l - 7), (x + 8, y - l - 7), (x + 15, y - l + 2)], 3.8, "8C9CFF" if s < 0 else "5A5AB8", "spindle", "8C9CFF", 3, 10, part="pan")
    coil(w, 110, 206, 5.6, "7C5CC8", 3, 1, 2.2); curve(w, [(6, 204), (13, 212), (10, 226), (17, 234)], 4.4, "7C5CC8", "falchion", None, 4, 8, lore=scales("3C2C78"), part="snake"); w.gem(232, 3, "FFD23C", "FFFFFF", x=15, z=3); w.gem(232, 3, "FFD23C", "FFFFFF", x=15, z=-3)
    return w, L, -8


def haagenti():
    """Bull Cleaver: a slab of bronze as broad as a door, a bull's horns at its back, liquid gold on its edge."""
    w = Weapon(63); L = 230
    haft(w, 214, "5A3420", GOLDC, 8, "8A3C20", grips=((.08, .34),), bands=(.38, .5), end="cap")
    w.blade([(-22, 96), (-23, 160), (-19, 226)], lambda u: 24 + 5 * u - (9 * max(0, u - .93) / .07), con(21), edge="a", th=5, seg=20, pal=pal("4C2C14", "B87838", "FFE9A8", "FFFFFF"), hamon=5, glow="FFC84A", aura="E89018", lore=both(frame("7A4A20", 3), emblem("x", "7A4A20", "FFD070", .2, .55, 3), draw([(20, 14), (50, 20), (90, 12), (118, 22)], "FFD070")), motes=5, mote=ico("drop", "FFD860"))
    for y in (110, 150, 192): w.band(y, 8, 14, M(GOLDC), d=12)
    for y0, d in ((204, 1), (124, -1)): curve(w, [(4, y0), (20, y0 + d * 2), (33, y0 + d * 10), (35, y0 + d * 28)], 6.4, BONE, "horn", None, 6, 11, lore=bars("A08C60", 9, 1, False), part="horn")
    curve(w, [(3, 186), (17, 178), (20, 160), (13, 146), (3, 140)], 7, "7A4428", "spindle", None, 9, 10, part="brow")
    for z in (4.6, -4.6): w.gem(168, 5, "FFD23C", "FFF6C0", x=14, z=z)
    curve(w, [(3, 8), (12, -2), (8, -18), (14, -30)], 2.4, "8A3C20", "even", None, 1.4, 9, part="tail"); curve(w, [(14, -28), (13, -44)], 5, "3A2014", "petal", None, 2.4, 4, part="tail")
    return w, L, -44


def furcas():
    """Ice-Wind Halberd: a bearded axe of glacier ice frozen onto old steel, an ice pick behind, a frosted spike above."""
    w = Weapon(64); L = 300
    haft(w, 226, "56687C", "A8BCD0", 6.2, "2C3C50", grips=((.26, .4), (.5, .62)), bands=(.12, .44, .7), end="spike")
    axe(w, 214, 34, 50, pal("2C5478", "8CC8E8", "F0FCFF", "FFFFFF"), -1, "beard", glow="A8E4FF", aura="4CA8E8", lore=both(draw([(4, 20), (18, 8), (30, 26)], "FFFFFF"), veins("E8FCFF", None, 2, .3)), mote=("snow", "D8F6FF"), n=5, th=4)
    for x, l in ((-14, 15), (-22, 23), (-31, 17)): curve(w, [(x, 190 - (x < -20) * 8), (x, 190 - (x < -20) * 8 - l)], 3, "CDEFFF", "horn", "A8E4FF", 2.4, 3, part="icicle")
    curve(w, [(3, 218), (20, 222), (33, 214), (40, 198)], 6, "A8BCD0", "horn", None, 4, 11, part="pick")
    w.blade([(0, 232), (0, 262), (0, 300)], pts((0, 4), (.25, 7), (1, 0)), pts((0, 4), (.25, 7), (1, 0)), edge="ab", th=5, seg=12, pal=pal("2C5478", "8CC8E8", "F0FCFF", "FFFFFF"), hamon=2, glow="A8E4FF", part="spike")
    for x, y, a in ((5, 236, .9), (-5, 238, 2.3), (4, 204, -.5)): curve(w, [(x * .4, y), (x + 15 * math.cos(a), y + 15 * math.sin(a))], 4, "BFE8FC", "spindle", "A8E4FF", 4, 4, part="ice")
    w.band(200, 30, 12, M("A8BCD0"), d=10)
    return w, L, -8


def balam():
    """Triple-Flame Trident: three candles of fate, one burnt low, one burning, one still tall; one red thread through them all."""
    w = Weapon(65); L = 290
    haft(w, 186, "6A2C14", "D8A050", 6, "3C140A", grips=((.34, .52),), bands=(.12, .62, .9), end="spike")
    for i, (x, y, c, gl) in enumerate(((-24, 242, "D84A1C", "FF6A28"), (0, 266, "F08A2C", "FFB040"), (23, 290, "FFC85C", "FFE080"))):
        curve(w, [(0, 184), (x * .8, 192 + i), (x, 206 + i * 4)], 4, "D8A050", "even", None, 4, 9, part="arm")
        w.blade([(x, 204 + i * 4), (x + 5, (204 + y) / 2), (x - 3, y - 12), (x + 2, y)], pts((0, 5), (.35, 9 + i * .5), (.7, 5), (1, 0)), pts((0, 5), (.35, 8), (.7, 6), (1, 0)), edge="ab", th=3.4, seg=16, pal=pal("5A1408", c, "FFF0B0", "FFFFFF"), hamon=2.4, glow=gl, aura="FF4A10", lore=mid("FFF6D0", None, .1, .6), part="flame%d" % i, motes=3, mote=ico("flame", gl)); w.band(200 + i * 4, 5, 13, M("D8A050"), d=10, x=x)
    curve(w, [(-34, 214), (-14, 224), (2, 216), (20, 232), (36, 222)], 1.1, "FF2C3C", "even", "FF2C3C", 1, 16, z=5, part="thread"); coil(w, 60, 180, 4.8, "FF2C3C", 4, 1, .9, "FF2C3C")
    curve(w, [(5, 60), (13, 48), (9, 32), (16, 20)], 1, "FF2C3C", "even", "FF2C3C", .8, 8, part="thread")
    return w, L, -8


def camio():
    """Raven Quill Staff: the head is a pen's nib as long as a sword, the shaft a raven's flight feather."""
    w = Weapon(66); L = 280
    haft(w, 200, "20242E", "A8B0C4", 5.4, "0E1016", y0=30, grips=((.3, .46),), bands=(.22, .52), end="none")
    w.blade([(0, 196), (0, 236), (0, 280)], pts((0, 7), (.35, 12), (.55, 8), (1, 0)), pts((0, 7), (.35, 12), (.55, 8), (1, 0)), edge="ab", th=3.4, seg=18, pal=pal("2C3040", "A8B0C4", "FFFFFF", "FFFFFF"), hamon=2, glow="8CA0FF", aura="3C48A8", lore=both(draw([(34, 12), (92, 12)], "10121A", "5A6CFF", 1), emblem("dot", "10121A", "5A6CFF", .36, .5, 2)), motes=4, mote=ico("feather", "5A6484"))
    for i in range(9):
        y = 104 + i * 10.5
        for s in (1, -1): l = (15 + 3.4 * i if i < 6 else 32 - (i - 6) * 5) * (1 if s > 0 else .62); curve(w, [(s * 2, y), (s * l * .6, y + 6), (s * l, y + 19)], 5.4, ("1A1E2A", "2C3448", "3C4668")[i % 3], "petal", None, 1.2, 6, z=(i % 2 - .5) * 1.4, lore=fade("6A7CC0", .6), part="vane")
    curve(w, [(0, 34), (0, 12), (-3, -10)], 3.4, "E8E4D4", "horn", None, 3.4, 6, part="quill"); w.band(190, 9, 14, M("A8B0C4"), d=11)
    return w, L, -10


def murmur():
    """Death Drum Mace: a war drum laid across the haft, struck by its own weight; bone ribs hold the skins."""
    w = Weapon(67); L = 230
    haft(w, 176, "CBBB92", "7C5CA8", 7, "4C2C6C", grips=((.14, .42),), bands=(.08, .5, .7), end="cap")
    box(w, 172, 218, 56, 40, "5A3880", lore=both(spots("3C2458", .14, 3), bars("7C5CA8", 9, 2, False)), ch=7)
    for s in (1, -1):
        box(w, 168, 222, 7, 46, "CBBB92", cx=s * 28, ch=7); box(w, 173, 217, 4, 38, "F4E8CC", lore=spots("D8C8A0", .2, 2), cx=s * 32.6, ch=6)
        for i in range(5): curve(w, [(s * 24, 175 + i * 10), (s * 4, 178 + i * 8.4)], 1.4, "E8DCC0", "even", None, 42, 2, part="lace")
        for y, d in ((222, 1), (168, -1)): curve(w, [(s * 28, y), (s * 33, y + d * 9), (s * 27, y + d * 19)], 5, BONE, "horn", None, 5, 5, part="spike")
    curve(w, [(-7, 218), (0, 236), (0, 236)], 5, BONE, "horn", None, 5, 4, part="spike") if False else None
    for i in range(3): curve(w, [(6, 168), (14 + i * 4, 152 - i * 6), (9 + i * 6, 132 - i * 10)], 3, ("7C5CA8", "CBBB92", "4C2C6C")[i], "petal", None, .9, 8, z=(i - 1) * 2, part="ribbon")
    with turning(w, speed=1.2, at=(0, 195, 0)):
        for k in range(4): a = k * math.pi / 2; cross(w, 46 * math.cos(a), 195 + 22 * math.sin(a), "skull", "C8A0FF", 1.2)
    return w, L, None


ALL = {f.__name__: f for f in (baal, amon, vinea, focalor, zagan, zepar, paimon, valefor, vepar, agares, crocell, vassago, furfur, barbatos, gusion, dantalion, alloces, glasya_labolas, belial, marchosias, sitri, bifron, bael, shax, buer,
                               andrealphus, kimaris, amdusias, decarabia, seere, andromalius, haagenti, furcas, balam, camio, murmur)}


def make(i):
    src = os.path.join(ROOT, "src/main/resources/assets/anime_multiverse/weapon_meshes/djinn_weapon_%s.txt" % i)
    old = V.load(src); ly, P = old["quads"][:2]
    y0, y1 = P[ly == 0][..., 1].min(), P[ly == 0][..., 1].max()
    try:
        w, L, low = ALL[i]()
        n, r = export(w, "djinn_weapon_" + i, sys.argv[1], old, (0, 0, 0), -y0 / (y1 - y0) * L + (low or 0), L)
        return "%s %d quads%s, skin rows %s" % (i, n, "  TOO MANY" if n > 1500 else "", r)
    except Exception as e:
        import traceback; return i + " FAILED " + traceback.format_exc()[-500:]


if __name__ == "__main__":
    from multiprocessing import Pool
    with Pool(4) as p: print("\n".join(p.map(make, sys.argv[2:] or list(ALL), 1)))

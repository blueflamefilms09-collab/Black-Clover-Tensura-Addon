"""The weapons of Amon, Focalor, Zagan and Zepar, remade. PREVIEW ONLY until the owner says yes.   python -B djinn_four.py <out dir>   (numpy, pillow; no bpy)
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


def amon():
    """Flame Greatsword: a wide flame-edged blade, molten down the middle, between two ram horns."""
    w = Weapon(21); L = 250
    blade(w, 62, L, 15.5, pal("1C0E0C", "4A2A20", "D8622A", "FFD890"), "flame", glow="FF7A1E", aura="FF3A08", th=3.4, hamon=2.6, mote=("flame", "FF8C28"), n=9, lore=veins("FF9A2E", "FFE0A0", 1, .4))
    curve(w, [(0, 66), (0, 140), (0, 214)], 3.2, "FF9A2E", "spindle", "FFD060", 4.6, 12, part="core")
    for s in (1, -1):
        curve(w, [(s * 4, 58), (s * 17, 63), (s * 29, 57), (s * 31, 45), (s * 22, 39), (s * 17, 46)], 5.2, "A8896C", "horn", None, 4.4, 18, part="horn")
        curve(w, [(s * 9, 64), (s * 15, 80), (s * 13, 98)], 3.6, "FF7A1E", "horn", "FFB43C", 2, 8, part="flare")
    for k in range(8): a = math.pi * k / 4; curve(w, [(0, 60), (12 * math.cos(a), 60 + 12 * math.sin(a))], 2.6, GOLDC, "horn", None, 7, 3, part="sun")
    w.gem(60, 11, "FF7A1E", "FFF0B0")
    hilt(w, "6A1E12", GOLDC, 10, 50, "FF7A1E", "gem", 9, "F0E4D0")
    curve(w, [(0, 4), (-9, -6), (-5, -20), (-12, -32)], 2.6, "F0E4D0", "even", None, .8, 10, part="cloth"); curve(w, [(1, 4), (8, -8), (4, -22)], 2.2, "DC5A2C", "even", None, .8, 9, part="cloth")
    about(w, 150, 23, 74, "spark", "FFB43C", 7, 1.1)
    return w, L + 32, -32


def focalor():
    """Gale Glaive: one long curved blade like a flight feather, an open ring of wind behind it, loose feathers and gold."""
    w = Weapon(22); L = 270
    haft(w, 178, "1E6458", GOLDC, 5.6, "17544C", grips=((.3, .52),), bands=(.12, .62, .86), end="spike")
    w.blade([(2, 178), (3, 205), (-3, 236), (-20, 268)], pts((0, 7), (.25, 13), (.7, 10), (1, 0)), pts((0, 5), (.3, 6), (.8, 4), (1, 0)), edge="a", th=2.4, seg=20, pal=pal("17544C", "42A792", "CFF6E6", "FFFFFF"), hamon=3, glow="8FF5C8", aura="3CC890",
            motes=7, mote=ico("feather", "A8F4D4"), lore=bars("BFFFE4", 9, 1))
    for i in range(4): curve(w, [(6, 184 + i * 9), (17 - i, 192 + i * 11), (22 - i * 2.4, 206 + i * 14)], 4.2 - i * .4, "CDEEE2", "petal", "8FF5C8", 1.2, 8, z=(i % 2) * .7, part="plume")
    curve(w, [(-3, 182), (-14, 178), (-19, 166), (-12, 160)], 3, GOLDC, "horn", None, 2.4, 10, part="hook")
    ring(w, 0, 176, 13, GOLDC, 1.5, None, 2, 200, 520); w.gem(176, 9, "3CC890", "E8FFF4"); w.band(168, 5, 9, M(GOLDC)); w.band(182, 5, 9, M(GOLDC))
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
    """Titan Axe: a gong for a heart. The round disc sits in the middle of a huge crescent, a bone horn behind it, a bell on the butt."""
    w = Weapon(24); L = 226
    haft(w, 196, "3A1420", GOLDC, 7.6, "76202A", grips=((.1, .3), (.42, .58)), bands=(.06, .36, .62), end="cap")
    axe(w, 172, 36, 84, pal("2E0810", "8E2430", "F0A090", "FFF0E4"), -1, "crescent", glow="FF5A54", aura="FF2C3C", lore=both(frame("D9A93F", 2), spots("4C0F1A", .1, 3)), mote=("spark", "FF8A7A"), n=6, th=4.2)
    for y, l in ((186, 30), (158, 24)): curve(w, [(4, 172), (l * .7, y), (l, y + (10 if y > 172 else -10))], 6, "DCCDB0", "horn", None, 5, 9, part="horn")
    for z in (5.2, -5.2):                                                     # the gong, on both faces
        w.blade([(0, 157), (0, 172), (0, 187)], W("round", 15), edge="", th=1.6, seg=12, pal=C("D9A93F"), hamon=0, z=z, lore=both(frame("8A5F1C", 2)), part="gong")
        ring(w, 0, 172, 15.4, "76202A", 2, None, 2.4, z=z); ring(w, 0, 172, 8.6, "8A5F1C", 1, None, 1.6, z=z * 1.18)
    w.gem(172, 13, "FF4A48", "FFE0D0")
    curve(w, [(0, 194), (0, 208), (0, 226)], 6, "DCCDB0", "horn", None, 5, 7, part="spike"); w.band(192, 6, 12, M(GOLDC))
    for s in (1, -1): curve(w, [(s * 4, 200), (s * 13, 206), (s * 14, 218)], 3.6, GOLDC, "horn", None, 3, 7, part="crown")
    curve(w, [(4, 60), (12, 50), (9, 36)], 1.2, "CC5654", "even", None, .8, 7, part="cord"); w.gem(32, 8, GOLDC, "FFF0B0", x=9, glow=False)
    with turning(w, axis=(0, 0, 1), speed=2, at=(0, 172, 0)):
        for k in range(3): ring(w, 0, 172, 27 + k * 0, "FF8A7A", 1, "FF5A54", 1, k * 120, k * 120 + 72, z=7, seg=8, part="sound")
    return w, L, None


FOUR = {"amon": amon, "focalor": focalor, "zagan": zagan, "zepar": zepar}

if __name__ == "__main__":
    for i, fn in FOUR.items():
        src = os.path.join(ROOT, "src/main/resources/assets/anime_multiverse/weapon_meshes/djinn_weapon_%s.txt" % i)
        rows = [l.split() for l in open(src)]
        P = np.array([[list(map(float, r[2 + k:5 + k])) for k in range(0, 32, 8)] for r in rows if r[0] == "qn"])
        old = dict(quads=(np.array([int(r[1]) for r in rows if r[0] == "qn"]), P, None, None), place=[float(v) for v in next(r for r in rows if r[0] == "place")[1:]])
        y0, y1 = P[old["quads"][0] == 0][..., 1].min(), P[old["quads"][0] == 0][..., 1].max()
        w, L, low = fn()
        n, r = export(w, "djinn_weapon_" + i, sys.argv[1], old, (0, 0, 0), -y0 / (y1 - y0) * L + (low or 0), L)
        print(i, n, "quads, skin rows", r, "length %.1f to %.1f" % (y0, y1))

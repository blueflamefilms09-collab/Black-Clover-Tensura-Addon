"""The seven crossbows, cube-built like Minecraft's own: stock, trigger, bolt rail, bow arms at the front, string to the lock. Every one has its own body.
y = butt -> front, x = across, z = up (the bolt lies on top). Parts "limb", "string" and "bolt" are moved by port_all.ranged for the draw states.
python -B crossbows.py <model dir> <sheet.png>     a look at all seven"""
import math, sys
from arms import *


def skin_(h, n, c, kind, seed):
    """One pixel-painted face, h along the weapon, n across: wood grain, metal with a lit rim, crystal facets, bone, cloth."""
    R = np.random.default_rng(seed); a = np.zeros((h, n, 4)); a[..., 3] = 255; hi, lo = rgb(lt(c, .38)), rgb(dk(c, .42)); b = rgb(c)
    for y in range(h):
        for x in range(n):
            v = b
            if kind == "wood":
                if (x * 5 + seed) % 4 == 0: v = mix(b, lo, .45)
                if (y + x * 7) % 11 == 0: v = mix(b, hi, .35)
                if (y * 3 + x * 5) % 23 == 0: v = mix(b, lo, .8)
            elif kind == "metal":
                v = mix(b, hi, max(0, .5 - (x + y * .35) / max(n, 1) * .5)) if (x + y) % 9 > 2 else mix(b, hi, .55)
            elif kind == "crystal":
                k = (x * 2 + y) // 5 % 3; v = (mix(b, hi, .75), b, mix(b, lo, .5))[k]
            elif kind == "bone":
                v = mix(b, lo, .3) if (y + x // 2) % 6 == 0 else mix(b, hi, .4 * (x % 3 == 0))
            v = mix(v, lo, R.random() * .14)
            if n > 3 and h > 3:
                if x == 0 or y == h - 1: v = mix(v, hi, .55)
                if x == n - 1 or y == 0: v = mix(v, lo, .7)
            a[y, x, :3] = v
    return a


class X(Weapon):
    def beam(self, part, p, q, w0, d, c, kind="wood", z=0.0, w1=None, glow=0, d1=None):
        """A box from p to q (x, y): width w0 -> w1 across, z from z to z + d."""
        w1 = w0 if w1 is None else w1; d1 = d if d1 is None else d1; p, q = np.array(p, float), np.array(q, float); t = q - p; ln = np.linalg.norm(t); t /= ln; s = np.array((t[1], -t[0]))
        zc = z + d / 2; V = lambda o, sx, sz: np.array((*(o + s * sx * (w0 if o is p else w1) / 2), zc + sz * (d if o is p else d1) / 2))
        px = lambda v: max(1, min(60, int(round(v)))); seed = len(self.q)
        for a, b, out, wide in ((lambda o, k: V(o, k, 1), None, (0, 0, 1), max(w0, w1)), (lambda o, k: V(o, -k, -1), None, (0, 0, -1), max(w0, w1)), (lambda o, k: V(o, 1, -k), None, (*s, 0), max(d, d1)), (lambda o, k: V(o, -1, k), None, (*-s, 0), max(d, d1))):
            self.face_([a(p, -1), a(p, 1), a(q, 1), a(q, -1)], px(ln), px(wide), c, kind, out, part, glow, seed)
        for o, k, wd, dd in ((p, -1, w0, d), (q, 1, w1, d1)):
            if min(wd, dd) > .3: self.face_([V(o, -1, -1), V(o, 1, -1), V(o, 1, 1), V(o, -1, 1)], px(dd), px(wd), c, kind, (*(t * k), 0), part, glow, seed)

    def face_(self, P, h, n, c, kind, out, part, glow, seed):
        store = self.__dict__.setdefault("store", {}); k = (h, n, c, kind, seed % 3, glow)
        if k not in store:
            a = skin_(h, n, c, kind, seed % 3); g = None
            if glow: g = a.copy(); g[..., 3] = glow
            store[k] = self.alloc(a, g)
        x, y = store[k]; i = .02; uv = [(x + i, y + h - i), (x + n - i, y + h - i), (x + n - i, y + i), (x + i, y + i)]
        self.quad(part, P, uv, out, 0)
        if glow: self.quad(part + "_glow", [np.array(v) + np.array(out, float) * .06 for v in P], uv, out, 2)

    def cube(self, x, y0, y1, wd, z0, z1, c, kind="wood", part="body", glow=0, w1=None, d1=None): self.beam(part, (x, y0), (x, y1), wd, z1 - z0, c, kind, z0, w1, glow, d1)

    def arm(self, pts, ws, d, c, kind, z=-1.5, glow=0, part="limb", tip=None):
        """Both bow arms, block by block; ws = width at every point."""
        if ws[0] > 2: self.tip_z = z + (len(pts) - 2) * .17 + (d - (len(pts) - 2) * .35) / 2 - .6
        for s in (1, -1):
            for i, (a, b) in enumerate(zip(pts, pts[1:])):
                a_, b_ = np.array(a, float), np.array(b, float); e = (b_ - a_) / np.linalg.norm(b_ - a_) * .7
                last = tip and i == len(pts) - 2
                self.beam(part, (s * a_[0], a_[1]), (s * (b_ + e)[0], (b_ + e)[1]), ws[i], d - i * .35, tip[0] if last else c, tip[1] if last else kind, z + i * .17, ws[i + 1], tip[2] if last else glow)

    def cord(self, tip, nock, c, glow=0, z=1.2, w0=1.1):
        """Tied to the arm tips at their own height, climbing to z on the rail."""
        n = len(self.q); low = min(z, self.tip_z)
        for s in (1, -1): self.beam("string", (s * tip[0], tip[1]), (0, nock), w0, w0, c, "plain", low, glow=glow)
        for q in self.q[n:]:
            for v in q[3]: v[2] += (z - low) * (1 - min(1, abs(v[0]) / tip[0]))

    def shaft(self, y0, y1, c, head, z, glow=0, w0=1.6):
        self.cube(0, y0, y1, w0, z, z + w0, c, "wood", "bolt"); self.cube(0, y1, y1 + 5, 4.2, z - 1.2, z + 2.8, head, "metal", "bolt", glow, 1, 1); self.cube(0, y0, y0 + 6, 4.6, z + .5, z + 1.1, head, "metal", "bolt", glow)

    def hold(self, y0, y1):
        """Where the hand goes, without drawing the corded grip (port_all reads it from Weapon.grip)."""
        n = len(self.q); self.grip(y0, y1, 8, ("808080", "808080"), ("808080",) * 3); del self.q[n:]

    def lock(self, y, c, c2, z=5):
        """Trigger, guard and the nut the string rests on."""
        self.cube(0, y - 2, y + 3, 5, z - 1, z + 2, c, "metal"); self.cube(0, y - 13, y - 11, 1.8, -13, -5, c2, "metal"); self.cube(0, y - 13, y + 1, 2, -13.5, -12, c, "metal"); self.cube(0, y, y + 1.6, 2, -13, -4, c, "metal")


def dawnpiercer():                                                       # the classic crossbow: honey wood, a heavy sun-gold prod with rays, a sun on the lock
    w = X(1); O, D, G, H = "8A5A2C", "5E3A1C", "E2A92E", "FFE27A"
    # a hunter's stock: carved wood that drops in steps to a crescent of gold, smooth leather with gold rings
    for k, (y0, y1, wd, z0, z1) in enumerate(((4, 11, 10.5, -17, 1), (11, 18, 10, -14, 2.5), (18, 26, 9, -10, 3.6))): w.cube(0, y0, y1, wd, z0, z1, D if k % 2 == 0 else O)
    w.cube(0, 0, 4, 11.6, -18, 2, G, "metal"); w.cube(0, -3, 0, 11.6, -18, -13, G, "metal"); w.cube(0, -3, 0, 11.6, -3, 2, G, "metal"); [w.cube(s * 5.3, 7, 15, 1.2, -9, -2, H, "metal", glow=70) for s in (1, -1)]
    w.hold(28, 43); w.cube(0, 26, 44, 8.6, -6.6, 4, "8C2C24", "plain"); [w.cube(0, q, q + 1.8, 9.6, -7.2, 4.6, G, "metal") for q in (26, 34, 42.4)]
    w.cube(0, 44, 92, 10, -5, 4, O); w.cube(0, 46, 90, 3, 4, 5, D); [w.cube(s * 3.6, 46, 92, 2, 4, 6, G, "metal") for s in (1, -1)]
    w.cube(0, 60, 64, 11.4, -5.6, 5.2, G, "metal"); w.cube(0, 84, 97, 15, -6, 5, G, "metal"); w.cube(0, 97, 101, 8, -4, 4, H, "metal", glow=70); w.lock(52, G, D)
    w.arm([(6, 91), (19, 95), (31, 93), (41, 85), (46, 75)], [9, 8.4, 7.4, 6, 4], 6, G, "metal", tip=(H, "metal", 110))
    [w.beam("limb", (s * x, y), (s * (x + 2.4), y + 9), 4, 3, H, "metal", -.5, 1.6, 90) for s in (1, -1) for x, y in ((15, 98),)]
    w.cord((45.5, 76), 55, "FFF2B8", 120); w.shaft(55, 100, "8A6A42", H, 5.4, 90)
    return w, 101


def hyperborean():                                                       # slim slate frame, long recurve arms of ice, a string of blue light
    w = X(2); S_, K, I, E_ = "5C6C84", "37435A", "8CD4F4", "D4F6FF"
    # no stock at all: an open fork of ice and steel, white fur where the hand goes
    [w.beam("body", (s * 2.5, 27), (s * 11, 6), 3.4, 4, S_, "metal", -3) for s in (1, -1)]; w.cube(0, 13, 16, 16, -2.4, .8, "B8C8DC", "metal"); [w.beam("body", (s * 11, 7), (s * 8, -7), 4.4, 5, I, "crystal", -3.4, .8, 110) for s in (1, -1)]; w.cube(0, 16, 25, 3.4, -2, 1.6, I, "crystal", glow=130, w1=1)
    w.hold(28, 43); w.cube(0, 25, 44, 6.4, -4.6, 3.4, K, "metal"); [w.cube(0, q, q + 5, 8.6 + k % 2, -6 - k % 2 * .5, 4.6, "E4EAF2" if k % 2 else "C6D0DE", "bone") for k, q in enumerate((27, 32, 37))]
    w.cube(0, 44, 94, 7, -4, 3.5, S_, "metal"); [w.cube(s * 2.8, 46, 94, 1.4, 3.5, 5, "B8C8DC", "metal") for s in (1, -1)]; w.cube(0, 66, 76, 8.4, -4.8, 4.2, K, "metal"); w.cube(0, 69, 73, 9, -2, 2, I, "crystal", glow=130)
    w.cube(0, 88, 97, 12, -5, 4.4, K, "metal"); w.cube(0, 97, 110, 5, -2.5, 2.5, I, "crystal", glow=110, w1=1.2, d1=1.2); w.lock(52, "B8C8DC", K, 4.2)
    w.arm([(5, 92), (15, 89), (26, 81), (35, 71), (41, 68), (47, 73)], [7, 6.6, 6, 5, 4, 2.4], 5, I, "crystal", glow=60)
    [w.beam("limb", (s * x, y), (s * (x + 5), y + 8), 3.6, 2.6, E_, "crystal", 0, .8, 130) for s in (1, -1) for x, y in ((38, 72),)]
    w.cord((44, 70), 55, "7FD8FF", 230, 1.1, 1.3); w.shaft(55, 96, "B8C8DC", E_, 4.6, 130, 1.3)
    return w, 110


def bianca():                                                            # a dwarven repeater: broad oak and steel, a six-chamber drum, short thick arms, a bayonet
    w = X(3); O, S_, K, B = "7A4C28", "98A2B4", "4C5464", "D09A3A"
    # dwarven ironwork: a riveted pipe, a big D-handle to brace against, a winding crank on the side
    w.cube(0, 0, 5, 26, -4.4, 3, K, "metal"); [w.cube(s * 10.6, 5, 17, 4.6, -4, 2.6, S_, "metal") for s in (1, -1)]; w.cube(0, 1, 4, 14, -5.4, 4, O); w.cube(0, 16, 22, 26, -5.4, 4, K, "metal"); [w.cube(x, 18, 20.4, 2.4, 3.8, 4.9, B, "metal") for x in (-9.6, 0, 9.6)]
    w.hold(26, 40); w.cube(0, 22, 42, 9, -5.6, 4, O); w.cube(0, 22, 25, 11, -6.6, 5, S_, "metal"); w.cube(0, 39, 42, 11, -6.6, 5, S_, "metal"); w.cube(10, 48, 52, 7, -2, 2, K, "metal"); w.cube(13.4, 38, 52, 2.4, -2, 2, S_, "metal"); w.cube(17, 37.4, 41.4, 7, -2.2, 2.2, O)
    w.cube(0, 42, 58, 15, -7, 6, S_, "metal"); [w.cube(s * 5, 44, 47, 2.6, 6, 7, B, "metal") for s in (1, -1)]
    for k in range(6):                                                    # the drum: six chambers round an axle
        a = math.radians(60 * k + 30); x, z = 8.6 * math.cos(a), 8.6 * math.sin(a); w.cube(x, 58, 78, 7.6, z - 3.8, z + 3.8, K if k % 2 else S_, "metal"); w.cube(x, 77.6, 78.6, 3.4, z - 1.7, z + 1.7, "1C2028", "plain")
    w.cube(0, 56.5, 80, 9, -5, 5, K, "metal"); [w.cube(0, q, q + 2.6, 18, -9, 9, B, "metal") for q in (56, 78)]
    w.cube(0, 80, 97, 15, -6, 6, O); [w.cube(x, 80, 101, 3.6, 5, 8.6, S_, "metal") for x in (-4.6, 0, 4.6)]; w.cube(0, 90, 98, 18, -7, 6.4, K, "metal"); [w.cube(s * 6.6, 92.5, 95.5, 3, 6.2, 7.4, B, "metal") for s in (1, -1)]
    w.cube(0, 98, 114, 5, -7, -4, S_, "metal"); w.cube(0, 114, 124, 5, -7, -4, "D4DCE8", "metal", w1=.8, d1=1)
    w.arm([(8, 95), (20, 97), (31, 93), (39, 85)], [10, 9.4, 8, 6], 7, S_, "metal", z=.5, tip=(B, "metal", 0)); w.lock(50, K, B, 6)
    w.cord((38, 86), 60, "D8C8A8", 0, 9.6, 1.5); w.shaft(60, 101, "8A6A42", "D4DCE8", 9.4)
    return w, 124


def thrower():                                                           # an arcane launcher: navy and gold, two rails with force between them, crystal wings
    w = X(4); N, K, G, F = "2C3E68", "1B2744", "D9A93F", "58E8FF"
    # a power cell: one big crystal in a gold cage, the grip a stack of navy discs
    w.cube(0, -7, -2, 17, -8.5, 7, N, "metal"); w.cube(0, -8.4, -7, 11, -5.5, 4, G, "metal"); w.cube(0, 17, 23, 17, -8.5, 7, N, "metal"); [w.cube(s * 7, -2, 17, 2.6, z, z + 2.6, G, "metal") for s in (1, -1) for z in (-7.6, 3.6)]
    w.cube(0, 7.5, 15, 9.5, -5.5, 4, F, "crystal", glow=170, w1=2.4, d1=2.4); w.beam("body", (0, 7.5), (0, 0), 9.5, 9.5, F, "crystal", -5.5, 2.4, 170, 2.4)
    w.hold(26, 42); w.cube(0, 23, 43, 6, -3.8, 2.8, G, "metal"); [w.cube(0, q, q + 2.8, 9.4 - k % 2 * 1.2, -5.6, 4.4, N if k % 2 == 0 else K, "metal") for k, q in enumerate((24.4, 28.2, 32, 35.8, 39.6))]
    w.cube(0, 43, 60, 13, -7, 6, N, "metal"); [w.cube(0, q, q + 2.4, 14.4, -7.8, 6.8, G, "metal") for q in (43, 58)]; w.cube(0, 47, 56, 6, 5.6, 8.6, F, "crystal", glow=200)
    [w.cube(s * 5.6, 60, 104, 4.4, -4, 5, N, "metal") for s in (1, -1)]; [w.cube(s * 5.6, 98, 106, 5.6, -5, 6, G, "metal") for s in (1, -1)]; w.cube(0, 60, 98, 3, -1, 1.6, F, "crystal", glow=170)
    [w.cube(0, q, q + 2, 15, -4.6, 5.6, G, "metal") for q in (72, 84)]
    w.arm([(8, 90), (20, 95), (32, 92), (42, 82)], [9, 8, 6.4, 4], 5.6, G, "metal"); [w.beam("limb", (s * x, y), (s * x2, y2), 6.4, 3.4, F, "crystal", .2, 1.4, 140) for s in (1, -1) for x, y, x2, y2 in ((40, 85, 47, 70),)]
    w.cord((42, 82), 60, F, 230, 2, 1.4); w.lock(52, G, K, 5); w.shaft(60, 104, F, "E0FCFF", 3, 210, 2)
    return w, 106


def swift():                                                             # the reaper's: black frame, arms like two scythe blades swept back, a skull at the muzzle
    w = X(5); K, D, B, R_ = "322C38", "1C1820", "D8CCB4", "FF3546"
    # a spine: vertebrae growing thinner toward a bone hook, no wood anywhere
    for k in range(6): q = 38.5 - k * 5.4; wd = 9.6 - k * .7; w.cube(0, q, q + 3.6, wd, -5 - k * .9, 3.6 - k * 1.1, B, "bone"); w.cube(0, q - 1.8, q, wd * .55, -3.6 - k * .9, 2 - k * 1.1, D, "metal"); [w.beam("body", (s * wd * .45, q + 2), (s * (wd * .5 + 4.4), q - 2.4), 2.4, 2, B, "bone", -1.6 - k, .8) for s in (1, -1) if k > 1]; w.cube(0, q + .8, q + 2.6, 2, 3.4 - k * 1.1, 5.4 - k * 1.1, B, "bone")
    w.hold(28, 43); w.beam("body", (0, 11), (0, 1), 5, 5, "8C8494", "metal", -11, 4, 0, 6); w.beam("body", (0, 3), (0, -8), 3.4, 6, "8C8494", "metal", -14, 1, 0, 1.4); w.cube(0, 5, 9, 5.6, -10, -7, R_, "crystal", glow=200)
    w.cube(0, 44, 88, 8, -5, 4, K, "metal"); w.cube(0, 48, 88, 2.4, 4, 4.8, R_, "plain", glow=190); [w.cube(0, q, q + 3, 10.6, -5.8, 5, B, "bone") for q in (58, 66, 74)]
    w.cube(0, 88, 100, 13, -6, 7, B, "bone"); w.cube(0, 100, 104, 9, -6, 1, B, "bone"); [w.cube(s * 3.3, 93, 97, 3.4, 6.4, 7.3, "1A0A0E", "plain") for s in (1, -1)]; [w.cube(s * 3.3, 94, 96, 1.6, 7.1, 7.8, R_, "plain", glow=230) for s in (1, -1)]; [w.cube(x, 104, 106.5, 1.7, -5, -1, B, "bone") for x in (-3, 0, 3)]
    w.arm([(6, 91), (18, 98), (31, 96), (41, 85), (46, 70), (45, 58)], [7, 8.6, 9, 8, 5.6, 1.4], 4, "8C8494", "metal"); w.arm([(8, 95.5), (18, 102.6), (32, 100.6), (44.5, 87)], [1.4, 1.8, 1.8, 1.4], 4.8, R_, "plain", -1.9, 200)
    w.cord((45, 64), 52, "FF6A74", 220, 1); w.lock(50, B, K, 4.4); w.shaft(52, 98, "4A3A40", R_, 7.2, 200)
    return w, 106


def needler():                                                           # small and nasty: a fat purple body, a fan of needles on top, short thorned arms
    w = X(6); P_, D, L_, V_ = "5A2E94", "34185C", "B4A6D0", "EA9CFF"
    # a wasp: thin waist for the hand, fat ringed abdomen, a glowing stinger
    for k, (y0, y1, wd, z0, z1) in enumerate(((3, 7, 9, -6, 3), (7, 12, 15, -9, 5), (12, 18, 19, -11, 6.4), (18, 23, 15, -9, 5))): w.cube(0, y0, y1, wd, z0, z1, (D, P_)[k % 2], "metal"); w.cube(0, y1 - 1.2, y1, wd + 1, z0 - .5, z1 + .5, L_, "metal")
    w.beam("body", (0, 3), (0, -12), 5, 5, V_, "crystal", -4, .6, 190, .8); w.hold(26, 40); w.cube(0, 23, 41, 7, -5, 3.6, D, "metal"); [w.cube(0, q, q + 2, 8.6, -5.8, 4.4, P_, "metal") for q in (26, 31, 36)]
    w.cube(0, 41, 74, 16, -8, 6, P_, "metal"); w.cube(0, 44, 47, 17.4, -8.8, 6.8, L_, "metal"); w.cube(0, 68, 71, 17.4, -8.8, 6.8, L_, "metal"); [w.cube(s * 8, 50, 65, 1.6, -4, 3, V_, "crystal", glow=170) for s in (1, -1)]
    w.cube(0, 74, 86, 19, -7, 5, D, "metal"); w.cube(0, 47, 66, 9, 6, 9.6, D, "metal")
    [w.beam("body", (x, 60), (x * 1.9, 90), 2.2, 2.2, V_, "crystal", 9.2 if i % 2 else 7.4, .5, 200) for i, x in enumerate((-5, 5))]
    w.arm([(9, 82), (19, 88), (29, 86), (36, 76)], [9, 8, 6, 3], 6, P_, "metal", z=.5); [w.beam("limb", (s * x, y), (s * x2, y2), 4, 3, V_, "crystal", 0, .6, 170) for s in (1, -1) for x, y, x2, y2 in ((32, 84, 41, 92),)]
    w.cord((35.5, 77), 50, V_, 210, 9.8); w.lock(46, L_, D, 6); w.shaft(50, 88, L_, V_, 10, 210, 1.5)
    return w, 101


def warlute():                                                           # a red lute: round body with a sound hole, fretted neck, the bow across the head, a blade for a tail
    w = X(7); R_, D, S_, G = "A6202E", "6A141E", "C4CCDC", "D9A93F"; Z = 5
    for y0, y1, wd in ((14, 18, 20), (18, 23, 30), (23, 45, 38), (45, 51, 32), (51, 56, 23), (56, 60, 15)): w.cube(0, y0, y1, wd, -7, 4, R_ if y1 - y0 > 9 else D if y0 < 16 else R_); w.cube(0, y0 - .4, y1 + .4, wd + 2, 2, 5, S_, "metal")
    for y0, y1, wd in ((18, 23, 27), (23, 45, 35), (45, 51, 29)): w.cube(0, y0, y1, wd, 4.8, 5.5, "C43A44")
    [w.cube(0, a, b, wd, 5.2, 5.9, G if k else "24080C", "metal" if k else "plain") for a, b, wd, k in ((31, 45, 14, 1), (33, 43, 10, 0))]; w.cube(0, 22, 25, 17, 5, 7, G, "metal")
    w.cube(0, 58, 96, 8, -3.4, 4, "5A3420"); [w.cube(0, q, q + 1.4, 8.6, 3.6, 4.8, G, "metal") for q in (66, 73, 80, 87)]; w.cube(0, 94, 108, 13, -5, 5, D); w.cube(0, 104, 108, 14, -5.6, 5.6, G, "metal")
    [w.cube(s * 8.6, q, q + 3, 5, -1.5, 1.5, G, "metal") for s in (1, -1) for q in (96, 101)]; [w.cube(q, 23, 98, .5, 6.6, 7.1, "FFE8C0", "plain", glow=90) for q in (-2.7, -.9, .9, 2.7)]
    w.cube(0, 6, 14, 12, -3, 3, G, "metal"); w.cube(0, -16, 6, 3, -1.4, 1.4, S_, "metal", w1=10, d1=2.8)
    w.arm([(6, 102), (17, 105), (28, 102), (36, 93)], [7, 6.6, 5.4, 3.4], 5, S_, "metal", tip=(G, "metal", 0)); w.cord((35.5, 94), 78, "FFE8C0", 110, 7.4); w.cube(0, 75, 79, 5, 4, 8, G, "metal"); w.shaft(78, 108, "8A6A42", S_, 7.6)
    return w, 124


R = dict(bianca=bianca, bolt_thrower=thrower, crossbow_of_swift_death=swift, dawnpiercer_crossbow=dawnpiercer, hyperborean_crossbow=hyperborean, needler=needler, warlute=warlute)

NAMES = dict(bianca="Bianca", bolt_thrower="Bolt Thrower", crossbow_of_swift_death="Crossbow of Swift Death", dawnpiercer_crossbow="Dawnpiercer Crossbow", hyperborean_crossbow="Hyperborean Crossbow", needler="Needler", warlute="Warlute")


def views(m, k, w, h, which, js):
    """The weapon alone from a few sides, then in the hand (offline drawing, not the game)."""
    import compare as CP
    ly, P, _, _ = m["quads"]; q = P[ly == 0].reshape(-1, 3); c = (q.min(0) + q.max(0)) / 2; f = 1.0 / np.ptp(q[:, 1]); o = []
    for yaw, pitch in which:
        a, b = math.radians(yaw), math.radians(pitch); s = V.Scene(w, h, 3 * np.array((math.sin(a) * math.cos(b), -math.cos(a) * math.cos(b), math.sin(b) + 1e-3)), (0, 0, 0), 20, (.36, .39, .46), up=(0, 1, 0) if pitch == 90 else (0, 0, 1))
        V.put(s, m, k, lambda p, d: p if d else (p - c) * f); o.append(s.image())
    return o + [CP.hand(m, k, js, w, h, yaw=150, dist=3.6, target=(.45, .72, -.35), bg=(.36, .39, .46), bright=1)]


if __name__ == "__main__":
    import all_run
    from PIL import Image, ImageDraw, ImageFont
    out, png = sys.argv[1:3]; all_run.RS.update(R); W_, H_ = 400, 330; F = lambda n: ImageFont.load_default(n); im = Image.new("RGB", (W_ * 5 + 24, 50 + len(R) * (H_ + 54)), (16, 18, 26)); d = ImageDraw.Draw(im)
    for x, t in ((0, "NOW"), (W_ + 24, "NEW: from the top"), (2 * W_ + 24, "NEW: from the back"), (3 * W_ + 24, "NEW: from the side"), (4 * W_ + 24, "NEW: in the hand")): d.text((x + 10, 10), t, font=F(26), fill=(255, 214, 110))
    for n, i in enumerate(R):
        m, quads = all_run.build(i, out); print(i, quads); y = 50 + n * (H_ + 54); now = os.path.join(V.A, "weapon_meshes", i + ".txt"), os.path.join(V.A, "textures/entity/weapon", i)
        cells = [views(V.load(now[0]), now[1], W_, H_, [(0, 90)], i)[0]] + views(m, os.path.join(out, i), W_, H_, [(0, 90), (35, 42), (90, 0)], i)
        for c, a in enumerate(cells): im.paste(a, (c * W_ + (24 if c else 0), y))
        d.text((10, y + H_ + 6), NAMES[i], font=F(32), fill=(255, 255, 255))
    im.save(png)

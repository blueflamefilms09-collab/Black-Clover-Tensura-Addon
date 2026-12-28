"""The everyday shot of the two archers without a bow: the Mistwalker's crossbow and the Abyss Harpooner's harpoon.
  python3 -B throwers.py <card> [out folder]     writes <card>_shoot.fx.gz, the same 60 ticks as archer.py: 0 the shot, 26 to 30 ready again (30 is the same as 0), 34 to 48 back to rest
World and angles as in archer.py. Both weapons are one stiff mesh that turns in the right fist: mesh y = the point, mesh x = up. How they rest is read from source/after.json, so bake again when that file or the look changes."""
import json, math, os, sys
import numpy as np
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import archer as A
from archer import V, P, ART, LIMBS, S, unit, clamp, smooth, mix, rot, slide, lead, near, kicked
R, L, ARM = V(-5, 22, 0), V(5, 22, 0), 9.
UP, FOE = V(0, 1, 0), V(0, 0, 1)
def level(pitch):
    """the weapon's x y z in the world: the point at the foe, `pitch` degrees up, its upper side up"""
    e = math.radians(pitch); y = V(0, math.sin(e), math.cos(e)); return np.stack([V(0, math.cos(e), -math.sin(e)), y, V(1, 0, 0)], 1)
def flight(m, u, start, far, colours, body):
    """light on its way straight at the foe, u ticks after the shot: `body` draws it with its point at z"""
    if not 1 <= u < 7: return
    a, b, c = colours; v = far / 5; z = start + FOE * v * (u - 1); fade = 1 - (u - 1) / 6; tail = lambda n: start + FOE * max(-.6, v * (u - 1) - n)
    body(m, z, fade); m.glow(z, .6, a, .8); m.glow_line(tail(3.2), z, .16 * fade + .04, b, .7 * fade); m.glow_line(tail(2.), z, .06, c, .9 * fade)

class Thrower:
    def __init__(self, card):
        s = json.load(open(os.path.join(ART, card, "source", "after.json"), encoding="utf8")); w = s["weapons"][0]; self.card = card; self.rest = {l: V(*s["pose"].get(l, (0, 0, 0))) for l in LIMBS}
        p = np.array([[float(x) for x in v[i:i + 3]] for v in (l.split() for l in open(os.path.join(ART, card, "source", w["mesh"]))) if v and v[0] in ("q", "qn") and v[1] in "01" for i in ((2, 7, 12, 17) if v[0] == "q" else (2, 10, 18, 26))])
        lo, tall = p[:, 1].min(), np.ptp(p[:, 1]); y = lo + w["grip"] * tall; near_ = p[np.abs(p[:, 1] - y) < .06 * tall]; mid = (near_.min(0) + near_.max(0)) / 2; self.k = w["length"] * 16 / tall; self.mid = V(mid[0], y, mid[2])      # pixels per mesh unit; the mesh point that sits in the middle of the fist
        a, c = math.radians(w["tilt"]), math.radians(w.get("twist", 0)); tip, edge = V(0, math.cos(a), math.sin(a)), V(0, -math.sin(a), math.cos(a)); e = edge * math.cos(c) + np.cross(edge, tip) * math.sin(c); self.seat = np.stack([-e, tip, np.cross(-e, tip)], 1)      # as preview.py puts it in the fist
        self.idle = P.turn(self.rest["arm_r"]) @ self.seat; self.hold = V(*w.get("at", (-5, 13.2, .32))) - R
    def rest_(self): r = self.rest; return dict(right=r["arm_r"], W=self.idle, turn=0., left=r["arm_l"], legs=np.stack([r["leg_r"], r["leg_l"]]), head=r["head"], lift=0.)
    def blend(self, a, b, k): return {n: slide(a[n], b[n], k) if n == "W" else mix(a[n], near(b[n], a[n]) if n in ("left", "right") else b[n], k) for n in a}
    def show(self, q):
        """the limbs, and the turns of the named groups, as bake_fx.py wants them"""
        T = S @ P.turn(q["right"]).T @ q["W"] @ self.seat.T @ S; e = [math.degrees(x) for x in (math.atan2(T[2, 1], T[2, 2]), math.asin(max(-1, min(1, -T[2, 0]))), math.atan2(T[1, 0], T[0, 0]))]
        limbs = {"arm_r": q["right"], "arm_l": q["left"], "head": q["head"], "leg_r": q["legs"][0], "leg_l": q["legs"][1], "body": self.rest["body"]}
        return {**{n: [float(x) for x in v] for n, v in limbs.items()}, "root": (float(q["lift"]),)}, {"weapon": e, "root": (0., float(q["turn"]), 0.)}
    def at(self, t): t = float(t); q = self.pose(0. if t >= 30 else t); return self.blend(q, self.rest_(), smooth((t - 34) / 14)) if t > 34 else q      # no new shot: back to rest
    def shoot(self, t): return self.show(self.at(t))
    def fist(self, q): B = rot(1, q["turn"]); return B @ (R + P.turn(q["right"]) @ self.hold), B @ q["W"]
    def point(self, q, *p): f, W = self.fist(q); return (f + W @ (V(*p) - self.mid) * self.k) / 16 + UP * q["lift"]

class Crossbow(Thrower):
    """shot from the right shoulder; the recoil; the left hand hauls the string back while the body turns with it; up again, the left hand under the fore-end. Both hands are always on it: the turn of the body is found from the reach of the left arm"""
    colours = 0xFFC4E6FB, 0xFF6FA8E0, 0xFFF2FBFF; REST, NUT, RAIL = 33.5, 15.6, 6.8        # mesh units: the string at rest and on the nut, height of the bolt (make_crossbow.py)
    # tick, where the right arm points in the world, pitch, where the left hand is on the weapon (mesh x y z), nod of the head
    SIDE, HEAD = -50., -43.                                                  # they rest side-on, so that the crossbow points ahead (the same two numbers are in _idle/mistwalker.py)
    def rest_(self): return {**super().rest_(), "turn": self.SIDE, "head": V(-4, 0, -self.HEAD), "legs": V((-4, 11, -6), (6, 12, 30)), "lift": -.004}
    AIM = ((.27, .16, 1.), 0., (-8., 27., 0.), 3.)
    KEYS = ((0, *AIM), (4, *AIM), (8, (.10, -.36, 1.), -16., (9., REST, 0.), 14.), (17, (.02, -.30, 1.), -10., (9., NUT, 0.), 16.), (19, (.02, -.30, 1.), -10., (9., NUT, 0.), 14.), (25, *AIM), (30, *AIM))
    def pose(self, t):
        a, b = next((a, b) for a, b in zip(self.KEYS, self.KEYS[1:]) if t <= b[0]); k = smooth((t - a[0]) / (b[0] - a[0])); d, pitch, at, nod = (mix(np.array(x, float), np.array(y, float), k) for x, y in zip(a[1:], b[1:])); kick = kicked(t)
        if a[3][0] * b[3][0] < 0: at = at + V(0, 0, 11 * math.sin(math.pi * k))              # from under the fore-end to the string: round the side
        d = unit(d + UP * .10 * kick); W = level(float(pitch) + 7 * kick)
        def see(turn):
            B = rot(1, turn); f = B @ R + d * math.hypot(*self.hold); r = lead(B.T @ d, -1)
            for _ in range(8): r = r + lead(B.T @ (f - B @ R), -1) - lead(P.turn(r) @ self.hold, -1)      # the fist is not in the line of the shoulder
            h = B.T @ (f + W @ (at - self.mid) * self.k) - L; return r, h
        reach = math.hypot(ARM, 1); turns = np.linspace(-85, 40, 126); far = [np.linalg.norm(see(x)[1]) - reach for x in turns]; hits = [i for i in range(125) if far[i] * far[i + 1] <= 0]; turn = min(turns, key=lambda x: abs(far[int(round(x + 85))]))
        if hits:
            i = min(hits, key=lambda i: abs(turns[i] + 45)); lo, hi = turns[i], turns[i + 1]
            for _ in range(20): m = (lo + hi) / 2; lo, hi = (m, hi) if (np.linalg.norm(see(m)[1]) - reach) * far[i] > 0 else (lo, m)
            turn = lo
        r, h = see(turn); l = lead(h, 1); self.gap = np.linalg.norm(h) - reach
        for _ in range(8): l = l + lead(h, 1) - lead(P.turn((l[0], -l[1], 0)) @ V(1, -ARM, 0), 1)
        return dict(right=r, W=rot(1, turn).T @ W, turn=turn, left=l, legs=V((-9, 7, .3 * turn), (11, 7, -.3 * turn)), head=V(float(nod) - 2 * kick, 0, -turn), lift=0.)
    def light(self, m, t):
        """a flash of drops at the muzzle, the bolt of light on its way, a string of light in the hand that draws, the next bolt on the rail"""
        a, b, c = self.colours; now = self.at(t); at = lambda *p: self.point(now, *p); o = self.point(self.pose(0.), self.RAIL, 57, 0)
        def bolt(m, z, fade): m.bar(z - FOE * .62, z, .02, c, False); m.gem(z + FOE * .06, FOE, .055, .20, c, 0., False)
        flight(m, t, o + FOE * .5, 14., self.colours, bolt)
        if t < 6:
            q = t / 6; m.glow(o, .45 * (1 - q), a, .8 * (1 - q))
            for i in range(8): w = i * math.tau / 8 + .3; s = .06 + .07 * t; m.gem(o + V(math.cos(w) * s, math.sin(w) * s - .012 * t * t, .10 * t), V(math.cos(w), math.sin(w), 1), .016 * (1 - q), .06, b, 0., False)
        if 7 <= t < 20:
            q = smooth((t - 6) / 2) * (1 - smooth((t - 17) / 3)); y = mix(self.REST, self.NUT, smooth((t - 8) / 9)); m.glow(at(6, y, 0), .22 * q, a, .6)
            for s in (1, -1): m.glow_line(at(6, 35.5, 36 * s), at(6, y, 0), .05, c, .9 * q)
        if t == 0 or 18 <= t < 42: q = 1. if t == 0 else smooth((t - 17) / 3) * (1 - smooth((t - 37) / 5)); m.bar(at(self.RAIL, 17, 0), at(self.RAIL, 52, 0), .02 * q, c, False); m.gem(at(self.RAIL, 53, 0), self.fist(now)[1][:, 1], .055 * q, .20 * q, c, 0., False); m.glow(at(self.RAIL, 53, 0), .26 * q, a, .7)

class Harpoon(Thrower):
    """cocked over the right shoulder; the whole body turns into the thrust; then the arm swings round the outside and back up over the shoulder. The harpoon points at the foe all the way"""
    colours = 0xFF46E1BE, 0xFF2FA592, 0xFFF3FFF8
    BACK, THRUST, OUT = V(-.78, .62, -.25), V(.10, .02, 1.), V(-1.5, -.35, .35)           # where the arm points in the world: over the shoulder, at the foe, and what bends the way back outwards
    def pose(self, t):
        hit, go = smooth(t / 2), smooth((t - 6) / 20); back = 1 - go; k = hit * back                              # k = how far the body is in the thrust
        d = self.BACK * (1 - hit) + self.THRUST * hit + UP * .55 * math.sin(math.pi * hit) if t < 6 else self.THRUST * back ** 2 + 2 * self.OUT * back * go + self.BACK * go ** 2
        d = unit(d - UP * .16 * smooth((t - 2) / 4) * back); turn = mix(-42., 40., k); pitch = mix(-4., 0., k) - 5 * smooth((t - 2) / 4) * back; B = rot(1, turn); r = near(lead(B.T @ d, -1), V(110, 0, 0))
        return dict(right=r, W=B.T @ level(pitch), turn=turn, left=mix(V(56, 24, 0), V(-34, 26, 0), k), legs=mix(V((-20, 6, -8), (20, 6, 8)), V((26, 5, 10), (-28, 5, -10)), k), head=V(4, 0, -turn), lift=mix(-.045, -.08, k))
    def light(self, m, t):
        """a ring of water at the point, and a harpoon of light that flies on with a short piece of its chain"""
        a, b, c = self.colours; o = self.point(self.pose(2.), 0, 148, 0)
        def harpoon(m, z, fade):
            m.bar(z - FOE * 1.15, z - FOE * .1, .026, b, False); m.gem(z, FOE, .11, .52, c, 0., False)
            for s in (1, -1): m.bar(z - FOE * .16 + V(.03 * s, 0, 0), z - FOE * .40 + V(.17 * s, 0, 0), .022, a, False)
            for i in range(6): e = z - FOE * (1.24 + .19 * i) - UP * .004 * i * i; m.box(e, V(0, .0025 * i, .07), V(.05, 0, 0) if i % 2 else V(.014, 0, 0), V(0, .014, 0) if i % 2 else V(0, .05, 0), b, False)
        flight(m, t - 1, o, 13., self.colours, harpoon)
        if 2 <= t < 8: q = (t - 2) / 6; m.glow(o, .6 * (1 - q), a, .8 * (1 - q)); m.ring(o - FOE * .1, FOE, .10 + .08 * t, .018 * (1 - q) + .003, a & 0xFFFFFF | int(230 * (1 - q)) << 24, 20, False)

CARDS = {"mistwalker": Crossbow, "abyss_harpooner": Harpoon}
if __name__ == "__main__":
    sys.path[:0] = [os.environ.get("BAKE_FX") or os.path.join(ART, "../../../../tools/followers")]; import types, bake_fx as b
    q = CARDS[sys.argv[1]](sys.argv[1]); name = q.card + "_shoot"; e = types.ModuleType(name); e.DURATION = 60; e.effect = q.light; rows = A.played(q.shoot, 60)
    same = lambda x, y: np.abs(np.concatenate([V(*x[i][n]) - V(*y[i][n]) for i in (0, 1) for n in x[i]])).max() < 1e-6; assert same(rows[0], rows[30]), "tick 30 is not tick 0"      # shot follows shot without a seam
    if isinstance(q, Crossbow): gaps = [abs((q.pose(float(t)), q.gap)[1]) for t in range(31)]; print("the left hand misses the crossbow by at most", round(max(gaps), 2), "px, tick", int(np.argmax(gaps)), "turns", [round(q.pose(float(t))["turn"]) for t in range(0, 31, 2)])
    b.load = lambda p: e; b.E[name] = ("", 0, 0, 0); b.FOLLOWER[name] = lambda e, t: rows[int(t)]; b.OUT = sys.argv[2] if len(sys.argv) > 2 else HERE; b.bake(name)

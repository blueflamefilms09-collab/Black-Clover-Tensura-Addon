"""How the archer followers with a bow hold, aim and shoot their bows. bake_fx.py takes the poses of their moves from here (move), and
  python3 -B archer.py <card> [out folder]     writes <card>_shoot.fx.gz, the shot of the everyday attack (the game starts it when a hit lands)
World: blocks or pixels, follower at 0 0 0, foe along +z, its right hand at -x. "root" turns the whole follower about y (its right shoulder goes towards the foe), the rest are limb angles [forward, outward, twist] of _tool/preview.py.
Three things meet in one point: the middle of the bow, the middle of the fist and the line of the arrow. The arrow line is given (straight at the target), aim() finds the two arms and the turn of the body that belong to it."""
import json, math, os, sys
import numpy as np
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ART = os.path.dirname(HERE); sys.path[:0] = [os.path.join(ART, "_tool")]
import preview as P
V = lambda *a: np.array(a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); clamp = lambda x: max(0., min(1., x)); smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x)); mix = lambda a, b, k: a + (b - a) * k
# spec file, slim arms, degrees the bow leans over when it is aimed, how far the arrow passes beside the middle of the body and above the shoulders (pixels), colours of the shot
CARDS = {"heavenpiercer": ("source/after.json", False, 26, 6.6, 1.6, (0xFFFFD66E, 0xFFFFAA32, 0xFFFFFCE6)),
         "void_fletcher": ("after.json", True, 26, 7.3, 1.6, (0xFFD696FF, 0xFF9650FF, 0xFFFAF0FF)),
         "veil_empress": ("source/after.json", True, 24, 6.4, 1.4, (0xFFFF96C4, 0xFFFF69A5, 0xFFFFF0F6)),
         "thornbow": ("source/after.json", True, 0, 7., 1.5, (0xFFA9D2FF, 0xFF5A9BE8, 0xFFF2F8FF)),
         "nightfall_huntress": ("source/after.json", True, 0, 7.6, 1.4, (0xFFFFE49A, 0xFFD3B264, 0xFFFFFAE4)),
         "ravenshot": ("source/after.json", True, 0, 7.6, 1.4, (0xFFB478FF, 0xFFD8A648, 0xFFF0DCFF))}
STRING, FULL = 8., 30.                                                       # mesh units from the grip to the string: at rest, fully drawn (make_bows.py)
LIMBS = ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body"); S = np.diag((1., -1., -1.))
def rot(ax, d): c, s = math.cos(math.radians(d)), math.sin(math.radians(d)); i, j = [(1, 2), (2, 0), (0, 1)][ax]; R = np.eye(3); R[i, i] = R[j, j] = c; R[i, j], R[j, i] = -s, s; return R
def frame(away, up): x = unit(V(*away)); y = V(*up); y = unit(y - x * (x @ y)); return np.stack([x, y, np.cross(x, y)], 1)
def slide(A, B, k):
    """from one orientation to another the short way"""
    R = A.T @ B; a = math.acos(max(-1, min(1, (np.trace(R) - 1) / 2)))
    if a < 1e-6 or k == 0: return A
    if k == 1: return B
    w = V(R[2, 1] - R[1, 2], R[0, 2] - R[2, 0], R[1, 0] - R[0, 1]) / (2 * math.sin(a)); K = np.array([[0, -w[2], w[1]], [w[2], 0, -w[0]], [-w[1], w[0], 0]]); a *= k; return A @ (np.eye(3) + math.sin(a) * K + (1 - math.cos(a)) * K @ K)
def lead(d, sx):
    """the arm's [forward, outward, 0] that points it along d; sx = -1 right arm, 1 left arm"""
    d = unit(d); return V(math.degrees(math.atan2(d[2], -d[1])), math.degrees(math.asin(max(-1, min(1, sx * d[0])))), 0)
near = lambda a, b: V(a[0] + 360 * round((b[0] - a[0]) / 360), *a[1:])
class Archer:
    def __init__(self, card):
        path, slim, self.cant, self.beside, self.above, self.colours = CARDS[card]; self.card = card; self.tip = 3 if card == "thornbow" else 13; d = os.path.join(ART, card, os.path.dirname(path)); s = json.load(open(os.path.join(ART, card, path), encoding="utf8")); b = s["bow"]
        ys = [float(v[i]) for v in (l.split() for l in open(os.path.join(d, b["mesh"] + ".txt"))) if v and v[0] == "q" and v[1] in "01" for i in (3, 8, 13, 18)]; self.k = b["length"] * 16 / (max(ys) - min(ys))      # pixels per mesh unit
        self.rest = {l: V(*s["pose"].get(l, (0, 0, 0))) for l in LIMBS}; y = 21.5 if slim else 22.; self.R, self.L, self.arm, self.off = V(-5, y, 0), V(5, y, 0), y - 13, V(-.5 if slim else -1, 0, 0); self.idle = frame(b["away"], b["up"]); self.seat = P.turn(self.rest["arm_r"]).T @ self.idle; self.cache = {}
    def fist(self, a): return self.R + P.turn(a) @ (V(0, -self.arm, 0) + self.off)
    def aim(self, f, up=0., cant=None, turn=None):
        """arms and body turn with the string drawn f (0..1) and the arrow pointing `up` degrees above the foe's line; also where the bow, the string hand and the arrow are, in the world"""
        cant = self.cant if cant is None else cant; key = (round(f, 4), round(up, 3), cant, turn)
        if key in self.cache: return self.cache[key]
        e = math.radians(up); d, over = V(0, math.sin(e), math.cos(e)), V(0, math.cos(e), -math.sin(e)); want = (62 + 40 * f if self.card == "thornbow" else 50 + 27 * f) if turn is None else turn; mid = V(0, self.R[1], 0)
        def see(q):
            a = V(q[0], q[1], 0); B = rot(1, q[2]); g = B @ self.fist(a); nock = g - d * mix(STRING, FULL, f) * self.k; h = B.T @ nock - self.L; return a, B, g, nock, h
        def miss(q):
            a, B, g, nock, h = see(q); return V((np.linalg.norm(h) - self.arm - .5) / .06, (q[2] - want) / (2.5 if up <= 0 else 9), (g[0] - self.beside * (.55 + .45 * f)) / mix(1.6, .3, f), ((g - mid) @ over - self.above) / .3)
        if up > 0: near_ = self.aim(f, max(0., up - 8), cant, turn); q = V(near_["arm_r"][0] + 6, near_["arm_r"][1], near_["turn"])      # from the level shot up in steps, so that it stays the same way of standing
        else: q = V(85, 22 + 26 * f, want) if self.card == "thornbow" else V(100, 55 * f - 18, want)      # her tall bow is drawn with the bow arm stretched out to the foe
        for _ in range(60):
            m = miss(q); J = np.stack([(miss(q + h) - m) / .01 for h in np.eye(3) * .01], 1); q = q - np.clip(np.linalg.solve(J.T @ J + 1e-3 * np.eye(3), J.T @ m), -8, 8)
        a, B, g, nock, h = see(q); W = frame(d, V(math.sin(math.radians(cant)), 0, 0) + over * math.cos(math.radians(cant))); r = self.cache[key] = dict(arm_r=a, arm_l=lead(h, 1), turn=q[2], fist=g, nock=nock, reach=np.linalg.norm(h), W=B.T @ W, up=up); return r
    # ------------------------------------------------ ways to stand. Each: bow arm, orientation of the bow in the space of the body, turn of the body, other arm, legs, head
    def rest_(self): r = self.rest; return dict(bow=r["arm_r"], W=self.idle, turn=0., left=r["arm_l"], legs=np.stack([r["leg_r"], r["leg_l"]]), head=r["head"])
    def aim_(self, g=0., up=0., left=None):
        """drawn g, `up` degrees above the foe; left = what the other hand does instead of holding the string"""
        a = self.aim(g, up); o = 5.5 if self.card == "veil_empress" else 10; p = -.35 * (a["turn"] - 82); return dict(bow=a["arm_r"], W=a["W"], turn=a["turn"], left=a["arm_l"] if left is None else V(*left), legs=V((0, o, p + 14), (0, o, 6 - p)), head=V(.55 * up, 0, -min(a["turn"], 89)))
    def open_(self, left=(62, 58, 0)):
        """both arms wide, the bow shown to the side"""
        return dict(bow=V(66, 48, 0), W=frame((-.72, .10, .68), (.34, 1, .16)), turn=0., left=V(*left), legs=V((0, 5, 0), (0, 5, 0)), head=V(6, 0, 0))
    def dash_(self):
        """a long step, both arms trail, the bow behind the hand"""
        return dict(bow=V(-26, 34, 0), W=frame((-.45, -.62, .64), (.05, .72, .70)), turn=0., left=V(-34, 44, 0), legs=V((30, 0, 0), (-30, 0, 0)), head=V(-4, 0, 0))
    def blend(self, a, b, k): return {n: slide(a[n], b[n], k) if n == "W" else mix(a[n], near(b[n], a[n]) if n == "left" else b[n], k) for n in a}
    def show(self, q, f=0., arrow=0., kick=0., hum=0.):
        """the limbs, and the turns of the named groups, as bake_fx.py wants them. kick = the bow jumps up and tips forward in the fist after a shot"""
        bow, turn = q["bow"] + V(3.2 * kick + .35 * hum, -2.5 * kick, 0), q["turn"]; W = rot(1, -turn) @ rot(0, self.tip * kick + .35 * hum) @ rot(1, turn) @ q["W"]
        T = S @ P.turn(bow).T @ W @ self.seat.T @ S; e = [math.degrees(x) for x in (math.atan2(T[2, 1], T[2, 2]), math.asin(max(-1, min(1, -T[2, 0]))), math.atan2(T[1, 0], T[0, 0]))]
        limbs = {"arm_r": bow, "arm_l": q["left"], "head": q["head"] + V(1.5 * kick, 0, 0), "leg_r": q["legs"][0], "leg_l": q["legs"][1], "body": self.rest["body"]}
        return {n: [float(x) for x in v] for n, v in limbs.items()}, {"weapon": e, "root": (0., float(turn), 0.), "draw": (float(f), float(arrow), 0.)}
    # ------------------------------------------------ the shot
    fetch = property(lambda self: {"heavenpiercer": V(168, 26, 0), "void_fletcher": V(196, 14, 0), "veil_empress": V(26, 62, 0), "thornbow": V(-52, 30, 0), "nightfall_huntress": V(150, 48, 0), "ravenshot": V(24, 16, 0)}[self.card])      # where the free hand gets the next arrow: light out of the sky, one of the arrows that float at her shoulder, petals swept up from her side, the quiver low on the back, the ring of the eclipse behind the shoulders; ravenshot: the quiver at the left hip
    def shoot(self, t):
        t = float(t); ease_, lower = smooth((t - 34) / 5), smooth((t - 39) / 9)                                # no new shot: let the string down, then lower the bow
        g = 1 - smooth((t - 4) / 9) if t < 14 else smooth((t - 15.5) / 10.5) * (1 - ease_)                     # how far arms and body stand in the full draw
        q = self.aim_(g); f = 1. if t == 0 else (-.10, .06, -.035, .02, -.01, 0.)[int(t) - 1] if t < 7 else 0. if t < 14 else g
        if t < 14:                                                           # string hand: springs open and back, fetches the next arrow, lays it on
            full = self.aim(1.); back = lead(rot(1, -full["turn"]) @ V(2.5, .6, -9), 1); get = self.fetch; q["left"] = mix(mix(mix(full["arm_l"], near(back, full["arm_l"]), smooth(t / 3)), get, smooth((t - 4) / 5.5)), near(self.aim(0.)["arm_l"], get), smooth((t - 9.5) / 4.5))
        if lower: q = self.blend(q, self.rest_(), lower)
        return self.show(q, f, t == 0 or 13 <= t < 43, kicked(t), math.sin(math.pi * (t - 26) / 4) * (.6 if t < 30 else -.6) if 26 < t < 34 else 0.)
    # ------------------------------------------------ the moves of their kits
    def move(self, name):
        keys, shots, _ = MOVES[name]
        def at(t):
            for a, b in zip(keys, keys[1:]):
                if t <= b[0]: break
            k = clamp((t - a[0]) / (b[0] - a[0])); u = smooth(k); x, y = a[1], b[1]
            q = self.aim_(mix(x[1], y[1], u), mix(x[2], y[2], u)) if x[0] == y[0] == "aim" else self.blend(getattr(self, x[0] + "_")(*x[1:]), getattr(self, y[0] + "_")(*y[1:]), u)
            if x[0] == y[0] == "aim" and (len(x) > 3 or len(y) > 3): on = q["left"]; m = near(V(*x[3]), on) if len(x) > 3 else on; n = near(V(*y[3]), on) if len(y) > 3 else on; q["left"] = mix(m, n, u)
            return self.show(q, mix(a[2], b[2], u), (b[3] if k > .5 else a[3]) if k < 1 else b[3], max(kicked(t - s) if t >= s else 0. for s in shots) if shots else 0.)
        return at
    def fly(self, m, u, up=0., far=14.):
        """an arrow on its way, u ticks after the shot"""
        if not 1 <= u < 7: return
        a, b, c = self.colours; q = self.aim(1., up); e = math.radians(up); d = V(0, math.sin(e), math.cos(e)); o = q["fist"] / 16 + d * 12 * self.k / 16; v = far / 5; z = o + d * (1.4 + v * (u - 1)); fade = 1 - (u - 1) / 6
        m.bar(z - d * .9, z, .022, c, False); m.gem(z + d * .08, d, .06, .18, c, 0., False); m.glow(z, .6, a, .8); m.glow_line(o + d * max(.2, v * (u - 1) - 3.6), z, .18 * fade + .04, b, .75 * fade); m.glow_line(o + d * max(.2, v * (u - 1) - 2.4), z, .07, c, .9 * fade)
    def light(self, m, t):
        """only what the shot itself needs: a flash in the emblem, the arrow on its way (14 blocks in 5 ticks), and a little light where the next one comes from"""
        a, b, c = self.colours; full = self.aim(1.); o = V(full["fist"][0], full["fist"][1], full["fist"][2] + 12 * self.k) / 16; Z = V(0, 0, 1)
        self.fly(m, t)
        if t < 6:
            q = t / 6; m.glow(o, .55 * (1 - q), a, .8 * (1 - q)); m.ring(o + Z * (.05 + .10 * t), Z, .15 + .075 * t, .016 * (1 - q) + .003, a & 0xFFFFFF | int(230 * (1 - q)) << 24, 20, False)
            for i in range(8): w = i * math.tau / 8 + .3; m.gem(o + V(math.cos(w) * (.12 + .09 * t), math.sin(w) * (.12 + .09 * t), .16 * t), V(math.cos(w), math.sin(w), 1), .016 * (1 - q), .05, b, 0., False)
        if 7 <= t < 15:                                                       # the free hand has a new arrow
            limbs, turns = self.shoot(int(t)); r = limbs["arm_l"]; h = rot(1, turns["root"][1]) @ (self.L + P.turn([r[0], -r[1], -r[2]]) @ V(0, -self.arm - .8, 0)) / 16; q = smooth((t - 7) / 3) * (1 - smooth((t - 12) / 3))
            m.glow(h, .38 * q, a, .6)
            for i in range(6): w = i * math.tau / 6 + t * .4; s = .34 * (1 - clamp((t - 7) / 5)) + .03; m.gem(h + V(math.cos(w), .5 * math.sin(w * 2), math.sin(w)) * s, V(0, 1, 0), .015 * q, .05, (b, c)[i % 2], 0., False)

def kicked(u): return smooth(u / 1.6) * (1 - smooth((u - 2.5) / 7)) if 0 <= u < 10 else 0.
FREE = (30, 40, 0)                                                           # the empty string hand after a shot: open, low, away from the body
# move: (keys: tick, way to stand, string drawn, arrow on it), the ticks an arrow leaves, how high an arrow of its own flies that the effect does not draw itself (or None)
MOVES = {
    # the bow goes up as the string is laid on, comes down on the foe while it is drawn, one held breath, the shot; then he follows the torn sky with the bow and lowers it as the tear is sewn shut
    "heavenpiercer_breach_of_heaven": (((0, ("rest",), 0, 0), (5, ("aim", 0, 38), 0, 1), (6, ("aim", 0, 38), 0, 1), (11, ("aim", 1, 0), 1, 1), (14, ("aim", 1, 0), 1, 1), (15, ("aim", 1, 0, (60, 60, 0)), 0, 0), (19, ("aim", .8, 0, FREE), 0, 0), (25, ("aim", 0, 32, FREE), 0, 0), (33, ("aim", 0, 32, FREE), 0, 0), (42, ("rest",), 0, 0), (46, ("rest",), 0, 0)), (14,), None),
    # her arrow is the signal for the eight that hang behind her
    "cosmic_barrage": (((0, ("rest",), 0, 0), (5, ("aim", 0, 0), 0, 1), (11, ("aim", 1, 0), 1, 1), (13, ("aim", 1, 0), 1, 1), (14, ("aim", 1, 0, (60, 60, 0)), 0, 0), (18, ("aim", .9, 0, (74, 62, 0)), 0, 0), (28, ("aim", .9, 0, (74, 62, 0)), 0, 0), (38, ("rest",), 0, 0), (46, ("rest",), 0, 0)), (13,), 0.),
    # she draws together with the great bow of stars and looses with it
    "meteor_constellation": (((0, ("rest",), 0, 0), (8, ("aim", 0, 38), 0, 1), (14, ("aim", 0, 38), 0, 1), (22, ("aim", 1, 38), 1, 1), (24, ("aim", 1, 38), 1, 1), (25, ("aim", 1, 38, (60, 60, 0)), 0, 0), (30, ("aim", .6, 34, FREE), 0, 0), (44, ("aim", .4, 26, FREE), 0, 0), (56, ("rest",), 0, 0), (76, ("rest",), 0, 0)), (24,), 38.),
    # a quick shot, she follows her own arrow and comes out of the night running
    "rift_step": (((0, ("rest",), 0, 0), (3, ("aim", 0, 0), 0, 1), (8, ("aim", 1, 0), 1, 1), (9, ("aim", 1, 0), 1, 1), (10, ("aim", 1, 0, (60, 60, 0)), 0, 0), (14, ("dash",), 0, 0), (17, ("dash",), 0, 0), (24, ("rest",), 0, 0), (27, ("rest",), 0, 0)), (9,), None),
    # one petal arrow into the sky calls the garden; then she opens her arms to it
    "veil_palace_garden": (((0, ("rest",), 0, 0), (4, ("aim", 0, 50), 0, 1), (9, ("aim", 1, 50), 1, 1), (10, ("aim", 1, 50), 1, 1), (11, ("aim", 1, 50, (60, 60, 0)), 0, 0), (18, ("open",), 0, 0), (28, ("open",), 0, 0), (38, ("rest",), 0, 0), (100, ("rest",), 0, 0)), (10,), 50.),
    "veil_petal_arrow_rain": (((0, ("rest",), 0, 0), (5, ("aim", 0, 34), 0, 1), (12, ("aim", 1, 34), 1, 1), (14, ("aim", 1, 34), 1, 1), (15, ("aim", 1, 34, (60, 60, 0)), 0, 0), (20, ("aim", .7, 34, FREE), 0, 0), (30, ("aim", .5, 30, FREE), 0, 0), (42, ("rest",), 0, 0), (84, ("rest",), 0, 0)), (14,), None),
    # no shot: the veils rise with her hands and open with her arms
    "veil_veil_of_light": (((0, ("rest",), 0, 0), (9, ("aim", 0, 50, (150, 24, 0)), 0, 0), (13, ("aim", 0, 50, (150, 24, 0)), 0, 0), (23, ("open",), 0, 0), (52, ("open",), 0, 0), (64, ("rest",), 0, 0), (70, ("rest",), 0, 0)), (), None),
    "veil_veil_step": (((0, ("rest",), 0, 0), (6, ("dash",), 0, 0), (18, ("dash",), 0, 0), (26, ("rest",), 0, 0), (40, ("rest",), 0, 0)), (), None),
}
CARD = {n: "heavenpiercer" if n.startswith("heaven") else "veil_empress" if n.startswith("veil") else "void_fletcher" for n in MOVES}
def ready(name, e):
    """bake_fx.py: the follower's part of a move, tick by tick; the effect gets the flight of the arrow it does not draw itself"""
    q = Archer(CARD[name]); shots, up, old = *MOVES[name][1:], e.effect; rows = played(q.move(name), e.DURATION)
    def with_arrow(m, t): old(m, t); up is not None and q.fly(m, t - shots[0], up, 11 if up else 14)
    e.effect = with_arrow; return rows

def steady(rows):
    """turns of the bow, tick by tick, written the way that stays nearest to the tick before (a turn has two sets of angles)"""
    out = [V(*rows[0])]
    for r in rows[1:]: out.append(min((near3(q, out[-1]) for q in (V(*r), V(r[0] + 180, 180 - r[1], r[2] + 180))), key=lambda q: np.abs(q - out[-1]).max()))
    return out
near3 = lambda q, p: q + 360 * np.round((p - q) / 360)
def played(at, n):
    all_ = [at(float(t)) for t in range(n + 1)]; w = steady([q[1]["weapon"] for q in all_]); return [(l, {**q, "weapon": tuple(e)}) for (l, q), e in zip(all_, w)]

if __name__ == "__main__":
    sys.path[:0] = [os.environ.get("BAKE_FX") or os.path.join(ART, "../../../../tools/followers")]; import types, bake_fx as b
    q = Archer(sys.argv[1]); name = q.card + "_shoot"; e = types.ModuleType(name); e.DURATION = 60; e.effect = q.light; rows = played(q.shoot, 60); b.load = lambda p: e; b.E[name] = ("", 0, 0, 0); b.FOLLOWER[name] = lambda e, t: rows[int(t)]; b.OUT = sys.argv[2] if len(sys.argv) > 2 else HERE; b.bake(name)

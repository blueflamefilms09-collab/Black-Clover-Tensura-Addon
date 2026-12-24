"""The shared tool (../../_tool/preview.py) plus the game's own shield hold. A weapon with "hold": "low" or "block" is put in the hand by the chain of tools/item_preview/preview_shields.py (arm, ItemInHandLayer, the item's
display json, ShieldFrame.fit), so it sits where the mod's shield sits today; the arm pose then moves it.  "ward": false leaves out the rune ring of the weapon lane's shield (mesh layers 3 and 4).
  sheet.py look a.json out.png | effect e.py out.png a.json | swing a.json out.png | pair before.png after.png out.png"""
import json, os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
sys.path.insert(0, os.path.join(P.ROOT, "tools", "item_preview")); import preview_shields as PS
np = P.np; real_init = P.Follower.__init__

def init(self, path):
    s = json.load(open(path, encoding="utf8")); held = [w for w in s.get("weapons", []) if "hold" in w]; tmp = path
    if held:                                                              # the shared loader must not place these
        tmp = path + ".tmp"; json.dump({**s, "weapons": [w for w in s["weapons"] if "hold" not in w]}, open(tmp, "w"))
    try: real_init(self, tmp)
    finally:
        if held: os.remove(tmp)
    base = os.path.dirname(os.path.abspath(path)); at = lambda p: os.path.join(P.ASSETS, p[7:]) if p.startswith("assets:") else os.path.join(base, p)
    for w in held:
        d = json.load(open(os.path.join(P.ASSETS, "models/item", w["item"] + ("_blocking" if w["hold"] == "block" else "") + ".json")))["display"]["thirdperson_righthand"]
        rows = [l.split() for l in open(at(w["mesh"]))]; Q = [(int(v[1]), np.array(v[2:22], float).reshape(4, 5)) if v[0] == "q" else (int(v[1]), np.array(v[2:34], float).reshape(4, 8)[:, :5]) for v in rows if v and v[0] in ("q", "qn")]
        frame = PS.new_frame([(l, q, None) for l, q in Q if l < 3]); rest = PS.WORLD @ PS.T(-5 / 16, 2 / 16, 0) @ PS.RX(-90) @ PS.RY(180) @ PS.T(1 / 16, .125, -.625)
        M = rest @ PS.display(d, False) @ PS.T(-.5, -.5, -.5) @ frame; tex, glow = (np.asarray(P.Image.open(at(w[k])).convert("RGBA"), float) for k in ("tex", "glow")); Q = [q for q in Q if q[0] < 3 or w.get("ward", True)]; self.weapon_quads = len(Q)
        for l, q in Q:
            p = q[:, :3] @ M[:3, :3].T + M[:3, 3]
            for im, mode in ([(tex, "solid")] if l < 2 else [(glow, "add")] if l == 2 else [(tex, "solid"), (glow, "add")]): self.parts.append(("arm_r", p, q[:, 3:5] * im.shape[1] / 128, im, mode))
P.Follower.__init__ = init

STEP = lambda k: {"arm_r": [45 * k, 4, 0], "arm_l": [-45 * k, 4, 0], "leg_r": [-45 * k, 0, 0], "leg_l": [45 * k, 0, 0]}
def shot(f, name, w, h, yaw, pitch, across, center, pose=None): v = P.View(w, h, yaw, pitch, across, center); f.draw(v, pose); return name, v.image()
def swing(spec):
    f = P.Follower(spec); return P.sheet([shot(f, f"{n}, {side}", 390, 480, yaw, 10, 3., (0, 1.1, 0), STEP(k)) for n, k in (("right arm forward", 1), ("right arm back", -1)) for side, yaw in (("front", 30), ("right side", 90), ("behind", 180), ("behind, half left", 215))], 4,
        "Clipping test at 45 degree swings, without the shield", "Walking pose of the game's player model, far end of the swing. Cape and crest are drawn at rest.")
def heads(spec):
    f = P.Follower(spec); return P.sheet([shot(f, f"head turned 45 degrees {n}, {side}", 390, 420, yaw, pitch, 1.9, (0, 1.6, 0), {"head": [0, 0, a]}) for n, a in (("to his right", -45), ("to his left", 45)) for side, yaw, pitch in (("front", 0, 5), ("from above", 0, 55), ("right", 90, 12), ("back", 180, 10))], 4, "Head turned 45 degrees each way: tower, cheek guards, hair", "Without the shield.")
def close(spec, shield):
    f, g = P.Follower(spec), P.Follower(shield); T = [("face, helm and hair", 0, 4, 1.05, (0, 1.88, 0)), ("the same from half left", -38, 8, 1.15, (0, 1.88, 0)), ("helm and crest, left side", -90, 6, 1.5, (0, 1.85, -.2)), ("front slab, key", -20, 4, 1.35, (0, .55, 0))]
    return P.sheet([shot(f, n, 480, 480, y, p, a, c) for n, y, p, a, c in T] + [shot(g, n, 480, 480, y, p, 2.75, (0, 1.17, 0)) for n, y, p in (("left side: key, broken shoulder", -90, 5), ("left side, half front", -50, 10), ("back, half left", -145, 12), ("back, half right", 145, 12))], 4, "Close-ups, and his left side", "Script-made pieces (fallback), shield from the weapon lane.")
def outline(own):
    """black shapes at one scale beside the other two shield tanks (proposals too), each with what he carries; Stonehide comes through his own sheet.py, which puts his club and shield in his hands"""
    here = os.path.join(HERE, "..", ".."); tiles = []; stone = P.load(here + "/stonehide/source/sheet.py")
    for name, f in (("The Last Bulwark", P.Follower(own)), ("Clockwork Golem", P.Follower(here + "/clockwork/source/follower.json")), ("Stonehide Brute", stone.F(here + "/stonehide/source/after.json"))):
        f.parts = [q for q in f.parts if q[4] != "add"]
        for side, yaw in (("front", 0), ("side", 90)):
            v = P.View(290, 380, yaw, 4, 3.0, (0, 1.25, 0)); f.draw(v); v.rgb = np.where(np.isfinite(v.z)[..., None], (0., 0., 0.), (206., 210., 218.)); tiles.append((f"{name}, {side}", v.image()))
    return P.sheet(tiles, 6, "Told apart by shape alone: the three shield tanks (all proposals)", "Same scale, each with his shield.")
def check(spec):
    """which cubes cut into each other: head against the arms' armour for every turn, arms against cape and front cloth, legs against body cloth, for every swing (separating axes, more than 0.15 px deep)"""
    f = P.Follower(spec); q = [p for p in f.parts if p[4] == "solid"]; cubes = [(q[i][0], np.concatenate([x[1] for x in q[i:i + 6]]) * 16) for i in range(0, len(q), 6)][12:]       # the 12 boxes of the skin are left out
    def pose(n, p, r):
        r = list(r); r = [r[0], -r[1], -r[2]] if n.endswith("_l") else r; v = P.V(P.PIVOT[n]) * (1, 1, -1); return (p - v) @ P.turn(r).T + v
    def deep(a, b):
        A = [[P.unit(c[1] - c[0]), P.unit(c[3] - c[0]), P.unit(np.cross(c[1] - c[0], c[3] - c[0]))] for c in (a, b)]; best = 9.
        for x in A[0] + A[1] + [np.cross(u, v) for u in A[0] for v in A[1]]:
            if x @ x > 1e-4: u, v = a @ P.unit(x), b @ P.unit(x); best = min(best, u.max() - v.min(), v.max() - u.min())
        return best
    worst = {}
    def test(A, B, ra, rb, tag):
        for i, (n, a) in enumerate(cubes):
            if n not in A: continue
            a = pose(n, a, ra.get(n, (0, 0, 0)))
            for j, (m, b) in enumerate(cubes):
                if m in B: d = deep(a, pose(m, b, rb.get(m, (0, 0, 0)))); d > .15 and worst.__setitem__((tag, i, j), max(d, worst.get((tag, i, j), 0)))
    for t in range(-45, 46, 15): test({"head"}, {"arm_r", "arm_l"}, {"head": (0, 0, t)}, {}, "head/shoulder")
    body = [i for i, (n, _) in enumerate(cubes) if n == "body"]; capes = body[:7]                 # the parts file comes first: its body cubes are bar, bosses, swags, gathered cloth
    keep = cubes[:]
    cubes = [("cape", c[1]) if i in capes else c for i, c in enumerate(keep)]; P.PIVOT["cape"] = (0, 0, 0)
    for t in range(-45, 46, 9): s = STEP(t / 45); test({"arm_r", "arm_l"}, {"cape", "leg_r", "leg_l"}, s, s, "arm/cloth")
    for (tag, i, j), d in sorted(worst.items(), key=lambda x: -x[1]): print(f"  {tag}: cube {i} {keep[i][0]} centre {keep[i][1].mean(0).round(1)} with {j} {keep[j][0]} {keep[j][1].mean(0).round(1)}: {d:.2f} px")
    print(len(worst), "overlaps")
class Field(P.View):
    """the shared tool's camera, but the ground stays visible at 12-block size: 1-block squares, haze only near the horizon. Whatever is below y = 0 is hidden by it, as terrain does in the game"""
    def __init__(self, w, h, yaw, pitch, across, center, scene):
        super().__init__(w, h, yaw, pitch, across, center, scene); gy, gx = np.mgrid[0:self.h, 0:self.w] + .5; ray = self.f + ((gx - self.w / 2) / self.k)[..., None] * self.right - ((gy - self.h / 2) / self.k)[..., None] * self.up
        down = ray[..., 1] < -1e-3; s = np.where(down, -self.eye[1] / np.where(down, ray[..., 1], -1), 0); hit = self.eye + ray * s[..., None]; tile = (np.floor(hit[..., 0]) + np.floor(hit[..., 2])) % 2; fog = np.clip((s - 45) / 130, 0, 1)[..., None]
        self.rgb = np.where(down[..., None], P.V(scene["ground"]) * (.88 + .16 * tile[..., None]) * (1 - fog) + P.V(scene["sky"][1]) * fog, self.rgb)
def effect(path, spec):
    e, f, tiles = P.load(path), P.Follower(spec), []; peak = max(P.build(e, t, 6 * P.unit((np.sin(a), .4, np.cos(a)))).count() for t in range(e.DURATION + 1) for a in (0, 1.6, 3.1, 4.7))
    for name, scene in (("dusk", P.DUSK), ("daylight", P.DAY)):
        for t in e.MOMENTS: v = Field(520, 440, e.YAW, e.PITCH, e.SIZE, e.CENTER, scene); f.draw(v, e.pose(t)); P.build(e, t, v.eye).draw(v); tiles.append((f"tick {t} of {e.DURATION}, {name}", v.image()))
    return P.sheet(tiles, 3, e.__doc__.strip(), f"Peak {peak} quads of {160 if 'gate' in path else 300}. Squares on the ground are 1 block. Effects have no shadows, here and in the game.")
def gold(spec):
    """share of each colour family in what the front, both sides and the back show"""
    f = P.Follower(spec); f.parts = [q for q in f.parts if q[4] != "add"]; n = np.zeros(5)
    for yaw in (0, 90, 180, 270):
        v = P.View(300, 420, yaw, 5, 2.6, (0, 1.2, 0)); f.draw(v); r, g, b = (v.rgb[np.isfinite(v.z)] / 255).T; hi = np.maximum(np.maximum(r, g), b); lo = np.minimum(np.minimum(r, g), b); sat = (hi - lo) / np.maximum(hi, .01); red = (sat > .45) & (r == hi) & (g < .5 * r); au = (sat > .45) & (r == hi) & ~red; cy = (sat > .45) & (b == hi); moss = (sat > .3) & (g == hi) & ~cy
        n += [au.sum(), red.sum(), cy.sum(), moss.sum(), len(r)]
    au, red, cy, moss = n[:4] / n[4] * 100; print(f"{os.path.basename(spec)}: stone, hair and dark {100 - au - red - cy - moss:.0f}, gold {au:.0f}, crimson {red:.0f}, cyan {cy:.0f}, moss {moss:.0f} %")

if __name__ == "__main__":
    a = sys.argv[1:]
    if a[0] == "look": im = P.look(a[1])
    elif a[0] == "effect": im = effect(a[1], a[3])
    elif a[0] in ("swing", "heads", "outline"): im = globals()[a[0]](a[1])
    elif a[0] == "close": im = close(a[1], a[3])
    elif a[0] == "gold": gold(a[1]); sys.exit()
    elif a[0] == "check": check(a[1]); sys.exit()
    elif a[0] == "pair": x, y = P.Image.open(a[1]), P.Image.open(a[2]); im = P.Image.new("RGB", (max(x.width, y.width), x.height + y.height), (18, 20, 28)); im.paste(x, (0, 0)); im.paste(y, (0, x.height))
    else: sys.exit(__doc__)
    im.save(a[3] if a[0] == "pair" else a[2]); print("wrote", a[3] if a[0] == "pair" else a[2])

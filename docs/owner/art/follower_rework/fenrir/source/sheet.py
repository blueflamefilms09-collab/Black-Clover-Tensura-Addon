"""The shared tool (../../_tool/preview.py) with what Fenrir needs on top. The Brokenbond is placed by the mod's own numbers (item display block, grip rule, vanilla hand layer),
through ../../weapons/veilbow_brokenbond/src_tools/render.py, not by a hand-set angle: so old and new sit where the game puts them.
  sheet.py look a.json out.png | effect e.py out.png a.json | close a.json out.png | swing a.json out.png | hand before.json after.json out.png | pair top.png bottom.png out.png | budget e.py ..."""
import importlib.util, json, math, os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); RW = os.path.join(HERE, "..", ".."); sys.path.insert(0, os.path.join(RW, "_tool"))
import numpy as np, preview as P
from PIL import Image

W = os.path.join(RW, "weapons", "veilbow_brokenbond", "src_tools", "render.py")
def weapon(f, which):
    """adds the Brokenbond to the right arm: body quads as solids, glow quads apart (drawn last, additive, culled as in the game)"""
    s = importlib.util.spec_from_file_location("bb_render", W); r = importlib.util.module_from_spec(s); s.loader.exec_module(r)
    w = r.load("brokenbond", which == "new"); d = os.path.join(r.OUT, "mesh") if which == "new" else os.path.join(P.ASSETS, "textures", "entity", "weapon")
    im = [np.asarray(Image.open(os.path.join(d, "brokenbond" + x + ".png")).convert("RGBA"), float) for x in ("", "_glow")]; f.shine = []; f.weapon_quads = len(w["quads"])
    for ly, p, _ in r.in_hand(w, (0, 0, 0)):                     # the arm hangs straight; the preview's own pose turns it with the hand
        pts = p[:, :3] * (-1, 1, -1); uv = p[:, 3:5]             # that renderer looks along -z, this one along +z
        if ly == 0: f.parts.append(("arm_r", pts, uv, im[0], "solid"))
        elif w["tint"]: f.shine.append((pts, uv, im[1], w["tint"][3]))

class Fenrir(P.Follower):
    def __init__(self, path):
        super().__init__(path); self.shine = []; d = json.load(open(path)); d.get("brokenbond") and weapon(self, d["brokenbond"])
        if d.get("weapons"): self.parts = [(n, p - (1 / 16, 0, 0), *r) if n == "arm_r" and r[1].shape[1] == 256 else (n, p, *r) for n, p, *r in self.parts]      # his fist is centred on x -6, the shared tool holds things at x -5
        if d.get("skin_glow"):                                   # eyes and marks: the skin's own glow mask, drawn like a piece's
            q = P.sr.skin_quads(Image.open(os.path.join(os.path.dirname(os.path.abspath(path)), d["skin_glow"]))); [self.add(list(P.sr.PARTS)[i // 12], None, x) for i, x in enumerate(q)]
    def draw(self, v, pose=None):
        super().draw(v, pose); r = {**self.pose, **(pose or {})}.get("arm_r", (0, 0, 0)); pv = P.V(P.PIVOT["arm_r"]) * (1, 1, -1) / 16; T = P.turn(r).T
        for p, uv, tex, k in self.shine:
            p = (p - pv) @ T + pv; q = v.project(p); a = q[:, 0] * np.roll(q[:, 1], -1) - q[:, 1] * np.roll(q[:, 0], -1)
            if a.sum() < 0: v.quad(p, uv, tex, 1., "add", np.tile((255 * k,) * 3 + (255,), (4, 1)).astype(float))
P.Follower = Fenrir

def views(spec, rows, cols, size, title="", foot="", pose=None):
    f = Fenrir(spec); tiles = []
    for label, yaw, pitch, c, across, *q in rows: v = P.View(*size, yaw, pitch, across, c); f.draw(v, q[0] if q else pose); tiles.append((label, v.image()))
    return P.sheet(tiles, cols, f.name + title, foot or f"{f.cubes} cubes on top of the skin, Brokenbond {f.weapon_quads} quads")
def look(spec): return views(spec, [(n, y, p, (0, 1.12, .05), 3.05) for n, y, p in (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5))], 4, (390, 440))
def close(spec): return views(spec, [("face", 0, 3, (0, 1.65, 0), 1.35), ("face, three-quarter", -40, 8, (0, 1.6, 0), 1.45), ("from his left", -60, 10, (0, 1.2, 0), 2.1), ("mane, chain and tail", 150, 14, (0, 1.05, -.3), 2.4)], 4, (390, 460), ": close")
def swing(spec):
    P_ = lambda k: {"arm_r": [45 * k, 4, 0], "arm_l": [-45 * k, 4, 0], "leg_r": [-45 * k, 0, 0], "leg_l": [45 * k, 0, 0]}
    return views(spec, [(f"{n}, {side}", y, 10, (0, 1.05, -.1), 3.2, P_(k)) for n, k in (("right arm forward, left back", 1), ("left arm forward, right back", -1)) for side, y in (("front", 30), ("right side", 90), ("left side", -90), ("back left", -145))], 4, (390, 420), ": clipping test at 45 degree swings")
def hand(before, after):
    """the right hand, shipped above and proposal below, at the same angles"""
    tiles = []
    for name, spec in (("before", before), ("after", after)):
        f = Fenrir(spec)
        for label, yaw, pitch in (("front", 0, 5), ("front, turned", 30, 5), ("right side", 80, 5), ("from below", 20, -30)): v = P.View(390, 330, yaw, pitch, .95, (-.5, .7, .3)); f.draw(v); tiles.append((f"{name}: {label}", v.image()))
    return P.sheet(tiles, 4, "Fenrir: the right hand and the Brokenbond, before and after", "Same angles. The haft leaves the fist above the middle claw, which starts below it.")

def foe(v, x, z):
    for (cx, cy, cz), h, c in (((0, 1.65, 0), (.25, .25, .25), 104), ((0, 1.12, 0), (.25, .37, .13), 84), ((-.36, 1.12, 0), (.11, .37, .12), 72), ((.36, 1.12, 0), (.11, .37, .12), 72), ((-.13, .37, 0), (.11, .37, .12), 64), ((.13, .37, 0), (.11, .37, .12), 64)):
        for i in range(3):
            for s in (1, -1):
                n = np.eye(3)[i] * s; a, b = np.eye(3)[(i + 1) % 3] * h[(i + 1) % 3], np.eye(3)[(i + 2) % 3] * h[(i + 2) % 3]; m = np.array((cx + x, cy, cz + z)) + n * h[i]; q = np.array([m - a - b, m + a - b, m + a + b, m - a + b])
                v.quad(q, None, None, (.55 + .45 * max(0, n @ P.SUN)) * v.light, colors=np.tile(np.array((c * .95, c, c * 1.1, 255.)), (4, 1)))
def effect(path, spec):
    """P.effect with his own movement, stand-in foes and, if the effect asks for it, a view from above"""
    e, f, tiles = P.load(path), Fenrir(spec), []; q, when = peak(e); top = getattr(e, "ABOVE", None)
    for name, scene in (("dusk", P.DUSK), ("daylight", P.DAY)):
        for t, above in [(t, False) for t in e.MOMENTS] + ([(top, True)] if top else []):
            size, mid = e.near(t) if hasattr(e, "near") else (e.SIZE, e.CENTER); v = P.View(520, 440, 0 if above else e.YAW, 68 if above else 12, 7.5 if above else size, (0, .3, e.L) if above else mid, scene); o = np.array(e.at(t) if hasattr(e, "at") else (0, 0, 0), float); [foe(v, *p) for p in getattr(e, "FOES", ())]
            eye = v.eye; v.eye = eye - o; f.draw(v, e.pose(t)); v.eye = eye; P.build(e, t, eye).draw(v); tiles.append((f"tick {t} of {e.DURATION}, {'from above, ' if above else ''}{name}", v.image()))
    return P.sheet(tiles, len(tiles) // 2, e.__doc__.strip().split("\n")[0], f"Peak {q} quads at tick {when}, counted from 12 sides on every tick; budget 300. Grey figures are stand-in foes.")
count = lambda e, t: max(P.build(e, t, 15 * P.unit((math.sin(a), h, math.cos(a)))).count() for a in [math.tau * k / 6 for k in range(6)] for h in (.12, .7))
def peak(e): q = [count(e, t) for t in range(e.DURATION + 1)]; assert max(q) <= 300, f"{e.__name__}: {max(q)} quads at tick {q.index(max(q))}, over budget"; return max(q), q.index(max(q))
def budget(paths):
    for p in paths: e = P.load(p); print(os.path.basename(p), "peak", *peak(e), "| shown", {t: count(e, t) for t in e.MOMENTS})

if __name__ == "__main__":
    a = sys.argv[1:]
    if a[0] == "budget": budget(a[1:]); sys.exit()
    if a[0] == "effect": im = effect(a[1], a[3]); out = a[2]
    elif a[0] == "hand": im, out = hand(a[1], a[2]), a[3]
    elif a[0] == "pair": x, y = Image.open(a[1]), Image.open(a[2]); im = Image.new("RGB", (max(x.width, y.width), x.height + y.height)); im.paste(x, (0, 0)); im.paste(y, (0, x.height)); out = a[3]
    else: im = {"look": look, "close": close, "swing": swing}[a[0]](a[1]); out = a[2]
    im.save(out); print("wrote", out)

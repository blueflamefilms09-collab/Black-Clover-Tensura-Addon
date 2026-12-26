"""Draws every sheet of this folder with ../_tool/preview.py. OFFLINE RENDERS, not pictures from the game.
python3 -B sheet.py look | details | hands | walk | before_after | blessing | curtain | lash [out.png]
Added to the shared tool: things in the hands hang or lie by their own weight (lantern upright from the fist, tray level on the palm) in every pose, dummies for foes and allies, and one quad count for sheet and text."""
import json, math, os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(D, "..", "_tool")); sys.path.insert(0, D)
import preview as P
from preview import V, np, Image
W = "assets:weapon_meshes/aurora_lantern.txt", "assets:textures/entity/weapon/aurora_lantern.png", "assets:textures/entity/weapon/aurora_lantern_glow.png"
HELD = {  # hand: mesh, texture, glow, length in blocks, share below the grip, grip point in the arm (pixels), turn about the upright
    "lantern": ("arm_r", *W, .58, .9, (-5.5, 13.4, 0), 0), "tray": ("arm_l", "aurora_tray_light.txt", "aurora_tray_light.png", "aurora_tray_light_glow.png", .49, 0, (5.5, 13.8, -2.05), 40)}

class Maid(P.Follower):
    def __init__(self, path):
        super().__init__(path); spec = json.load(open(path)); at = lambda p: os.path.join(P.ASSETS, p[7:]) if p.startswith("assets:") else os.path.join(D, p); self.own, self.items = self.parts, []; self.held_quads = {}
        for k in spec.get("held", []):
            hand, mesh, tex, glow, length, grip, point, spin = HELD[k]; self.parts = []; self.mesh(at(mesh), Image.open(at(tex)).convert("RGBA"), Image.open(at(glow)).convert("RGBA"), length, grip, lambda p: p, "held"); self.items.append((hand, V(point) * (1, 1, -1) / 16, P.turn([0, 0, spin]), self.parts)); self.held_quads[k] = self.weapon_quads
            if k == "lantern": self.bail(point)
        self.hold({})
    def bail(self, point):
        """her carrying loop, as on the card: eight gold bars, its top inside the fist, its foot through the lantern's own small ring. Added here for the preview; not part of the mod's lantern."""
        r = 2.15 / 16; hand, at, spin, quads = self.items[-1]; k = .58 / 10.05; m = P.Fx((0, 0, 0)); face = []; m.face = lambda pts, c, n=None, lit=True: face.append(V(pts))
        for i in range(8): a, b = (V(math.sin(t), math.cos(t) - 1, 0) * r for t in (math.tau * i / 8, math.tau * (i + 1) / 8)); m.bar(a, b, .019, 0)
        drop = -2 * r; low = .9 * .58 - 8.9 * k                                    # the small ring's middle hangs on the foot of the loop
        gold = np.tile(V(220, 174, 85, 255), (2, 2, 1)); quads[:] = [(n, p + V(0, drop + low, 0), *rest) for n, p, *rest in quads] + [("held", p, V([(0, 0), (1, 0), (1, 1), (0, 1)]), gold, "solid") for p in face]; self.held_quads["lantern"] += len(face)
    def hold(self, pose):
        pose = {**self.pose, **(pose or {})}; self.parts = list(self.own)
        for hand, point, spin, quads in self.items:
            r = list(pose.get(hand, (0, 0, 0))); r[1:] = [-v for v in r[1:]] if hand.endswith("_l") else r[1:]; pv = V(P.PIVOT[hand]) * (1, 1, -1) / 16; c = P.turn(r) @ (point - pv) + pv
            self.parts += [("held", p @ spin.T + c, *rest) for _, p, *rest in quads]
    def draw(self, view, pose=None): self.hold(pose); super().draw(view, pose)
    def foot(self):
        q = self.held_quads; s = sum(q.values()); t = f"{self.cubes} cubes on top of the skin"; return t + (f"; in the hands {' + '.join(f'{k} {n}' for k, n in q.items())} = {s} quads; whole follower {72 + 6 * self.cubes + s} quads" if q else "")

VIEWS = (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5))
def row(f, pose=None, across=2.7, size=(390, 520), centre=(0, 1.02, 0), views=VIEWS, tag=""):
    o = []
    for label, yaw, pitch in views: v = P.View(*size, yaw, pitch, across, centre); f.draw(v, pose); o.append((label + tag, v.image()))
    return o
def look(spec, across=2.7): f = Maid(os.path.join(D, spec)); return P.sheet(row(f, across=across), 4, f.name, f.foot())
def stack(*ims):
    o = Image.new("RGB", (max(i.width for i in ims), sum(i.height for i in ims)), (18, 20, 28)); y = 0
    for i in ims: o.paste(i, (0, y)); y += i.height
    return o
def details(): f = Maid(os.path.join(D, "after.json")); big = (("front", 0, 4), ("three-quarter", 35, 10), ("her left, three-quarter", -40, 10), ("right side", 90, 5), ("back", 180, 6)); k = dict(across=2.35, size=(620, 720), centre=(0, 1.1, 0)); t = row(f, views=big, **k); f.own = [p for p in f.own if p[0] != "head"]; f.hold({}); t += row(f, views=(("back of the dress, head and hair left out", 180, 6),), **k); return P.sheet(t, 3, "Aurora Maid (proposal), enlarged", f.foot())
def hands():
    f = Maid(os.path.join(D, "after.json")); t = []
    for hand, name, dy in (("arm_r", "right hand, lantern", -.24), ("arm_l", "left hand, tray", .16)):
        i = [k for k in f.items if k[0] == hand][0]; r = list(f.pose[hand]); r[1:] = [-v for v in r[1:]] if hand == "arm_l" else r[1:]; pv = V(P.PIVOT[hand]) * (1, 1, -1) / 16; c = P.turn(r) @ (i[1] - pv) + pv + V(0, dy, 0)
        for label, yaw, pitch in (("front", 0, 3), ("side", 90 if hand == "arm_r" else -90, 3), ("from below" if hand == "arm_l" else "from above", 30 if hand == "arm_r" else -30, -28 if hand == "arm_l" else 35)): v = P.View(390, 420, yaw, pitch, 1.05, c); f.draw(v); t.append((f"{name}, {label}", v.image()))
    return P.sheet(t, 3, "How the hands hold: the lantern's carrying loop (added for this preview) goes through the fist, the tray lies on the palm", "Grip set by hand in sheet.py; the game needs the same pose and grip.")
def walk():
    f = Maid(os.path.join(D, "after.json")); s = (390, 470); a = row(f, {"arm_r": [45, 30, 0], "arm_l": [80, 52, 0], "leg_r": [-22, 0, 0], "leg_l": [22, 0, 0]}, size=s, tag=", lantern arm 45 forward"); b = row(f, {"arm_r": [-45, 30, 0], "arm_l": [72, 52, 0], "leg_r": [22, 0, 0], "leg_l": [-22, 0, 0]}, size=s, tag=", lantern arm 45 back")
    e = Maid(os.path.join(D, "walk.json")); c = row(e, size=s, tag=", empty hands, arms 45"); return P.sheet(a + b + c, 4, "Walk check: legs 22 degrees, arms 45 degrees; the tray arm stays up while she carries the tray", f.foot())

# ---------------------------------------------------------------- effects
def dummy(view, at, colour, h=1.8):
    """a plain figure that stands for a foe or an ally: solid, so the effect is in front of and behind it."""
    at = V(at)
    for c, s in (((0, .37, 0), (.24, .37, .12)), ((0, 1.1, 0), (.24, .37, .12)), ((-.36, 1.12, 0), (.11, .35, .11)), ((.36, 1.12, 0), (.11, .35, .11)), ((0, 1.72, 0), (.24, .24, .24))):
        c, s = at + V(c), V(s)
        for i in range(3):
            for g in (1, -1):
                n = np.eye(3)[i] * g; u, v = np.eye(3)[(i + 1) % 3] * s, np.eye(3)[(i + 2) % 3] * s; m = c + n * s
                if n @ (view.eye - m) > 0: view.quad(V([m - u - v, m + u - v, m + u + v, m - u + v]), None, None, (.5 + .5 * max(0, n @ P.SUN)) * view.light, colors=np.tile(V(*colour, 255), (4, 1)))
def peak(e):
    """the most quads at any tick from 8 directions and 2 heights: the number the sheet and DESIGN.md both use."""
    n = [max(P.build(e, t, 9 * P.unit((math.sin(a), h, math.cos(a)))).count() for a in np.arange(8) * math.tau / 8 + .2 for h in (.15, .8)) for t in range(e.DURATION + 1)]; assert max(n) <= 300, (max(n), n); return max(n), [n[t] for t in e.MOMENTS]
def effect(name):
    e = P.load(os.path.join(D, name)); f, late = Maid(os.path.join(D, "after.json")), Maid(os.path.join(D, "after_no_lantern.json")); tiles = []; top, at = peak(e)
    for scene, s in (("dusk", P.DUSK), ("daylight", P.DAY)):
        for t in e.MOMENTS:
            v = P.View(520, 440, e.YAW, getattr(e, "PITCH", 12), e.SIZE, e.CENTER, s); [dummy(v, p, c) for p, c in getattr(e, "DUMMIES", ())]; (late if getattr(e, "SENT", lambda t: False)(t) else f).draw(v, e.pose(t)); P.build(e, t, v.eye).draw(v); tiles.append((f"tick {t} of {e.DURATION}, {scene}", v.image()))
    print(name, "peak", top, "moments", at); return P.sheet(tiles, 3, e.__doc__.strip().split("\n")[0], f"Peak {top} quads (limit 300), {' / '.join(map(str, at))} at the three moments, most from any side." + (" Plain figures are stand-ins." if hasattr(e, "DUMMIES") else ""))

SHEETS = {"look": (lambda: look("after.json"), "after.png"), "before": (lambda: look("before.json", 2.7), "before.png"), "details": (details, "look_details.png"), "hands": (hands, "hands_check.png"), "walk": (walk, "walk_check.png"), "before_after": (lambda: stack(look("before.json"), look("after.json")), "before_after.png"),
          "blessing": (lambda: effect("fx_borealis_blessing.py"), "fx_borealis_blessing.png"), "curtain": (lambda: effect("fx_aurora_curtain.py"), "fx_aurora_curtain.png"), "lash": (lambda: effect("fx_ribbon_lash.py"), "fx_ribbon_lash.png")}
if __name__ == "__main__": make, name = SHEETS[sys.argv[1]]; o = sys.argv[2] if len(sys.argv) > 2 else os.path.join(D, name); make().save(o); print("wrote", o)

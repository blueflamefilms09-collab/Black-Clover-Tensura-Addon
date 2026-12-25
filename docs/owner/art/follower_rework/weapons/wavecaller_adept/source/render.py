"""Wavecaller Adept preview sheets. OFFLINE renders with follower_rework/_tool/preview.py (imported, not changed), never the game. Needs pillow + numpy.
  python3 -B render.py look out.png [before|after|both] [pose.json]     details out.png pose.json     python3 -B render.py effect <name> out.png     python3 -B render.py quads
The staff is the APPROVED ../../wavecaller_staff_v2 (its own mesh, skin and glow files, read and never changed), placed by the shipped item's own display entry, Minecraft's held-item transform and the game's grip rule
(tools/weapon_grip/grip_lib.py), so the coral grip sits in the fist where today's staff is held. Faces that look away are dropped for the staff, as in the game; its glow layer is added."""
import json, math, os, sys
import numpy as np
from PIL import Image
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, ".."); sys.path.insert(0, os.path.join(HERE, "..", "..", "..", "_tool"))
import preview as P
ROOT = P.ROOT; sys.path.insert(0, os.path.join(ROOT, "tools", "weapon_grip")); import grip_lib as GL
STAFF = os.path.join(HERE, "..", "..", "wavecaller_staff_v2")
sr, V, A = P.sr, P.V, P.ASSETS
ITEM = json.load(open(os.path.join(A, "models/item/wavecaller_staff.json")))
T = lambda *t: np.block([[np.eye(3), V(t)[:, None]], [np.zeros((1, 3)), np.ones((1, 1))]])
S = lambda *s: np.diag([*(s if len(s) == 3 else s * 3), 1.])
def R(ax, deg):
    c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg)); m = np.eye(4); i, j = [(1, 2), (2, 0), (0, 1)]["xyz".index(ax)]; m[i, i] = m[j, j] = c; m[i, j], m[j, i] = -s, s; return m
def hand():
    """item cube -> the tool's world, right arm hanging: ItemInHandLayer + the item's thirdperson_righthand entry."""
    d = ITEM["display"]["thirdperson_righthand"]; r, t = d["rotation"], V(d["translation"]) / 16
    world = np.array([[1 / 16, 0, 0, 0], [0, -1 / 16, 0, 1.5], [0, 0, -1 / 16, 0], [0, 0, 0, 1]])                 # vanilla model space (y down, front -z, pixels) -> blocks
    return world @ T(-5, 2, 0) @ S(16) @ R("x", -90) @ R("y", 180) @ T(1 / 16, .125, -.625) @ T(*t) @ R("x", r[0]) @ R("y", r[1]) @ R("z", r[2]) @ S(*d["scale"]) @ T(-.5, -.5, -.5)
def boxes(f, elements, tex, glow=()):
    """item-model boxes, turned and held like the shipped staff."""
    M = hand()
    for e in elements:
        o, r = np.array(e["from"], float), e["rotation"]; X = M @ S(1 / 16) @ T(*r["origin"]) @ R(r["axis"], r["angle"]) @ T(*[-c for c in r["origin"]])
        for d, (p, U, W, _) in sr.faces(o, V(e["to"]) - o, 0).items():
            c = np.stack([p, p + U, p + U + W, p + W]); c = (np.c_[c, np.ones(4)] @ X.T)[:, :3]; name = {"front": "north", "back": "south", "right": "west", "left": "east", "top": "up", "bottom": "down"}[d]
            if "rgb" in e: t, uv = np.full((1, 1, 4), [*e["rgb"], 255], float), np.zeros((4, 2))
            else: t = tex; k = tex.shape[1] / 16; u0, v0, u1, v1 = [q * k for q in e["faces"][name]["uv"]]; uv = V([(u0, v0), (u1, v0), (u1, v1), (u0, v1)])
            f.parts.append(("arm_r", c, uv, t, "glow" if e.get("lit") else "solid"))
def staff(f, t=6.):
    """the approved staff v2 in the right hand. Its turning groups stand where they are at tick t. Returns the centre of its orb in the world."""
    orbit, meta = {}, {}; rows = [l.split() for l in open(os.path.join(STAFF, "staff_mesh.txt"))]; tex, glow = (np.asarray(Image.open(os.path.join(STAFF, n)).convert("RGBA"), float) for n in ("staff_skin.png", "staff_skin_glow.png")); f.staff = [0, 0]
    for v in rows:
        if v[0] in ("place", "gripxyz"): meta[v[0]] = [float(x) for x in v[1:]]
        elif v[0] == "orbit": orbit[int(v[1])] = [float(x) for x in v[2:]]
    pl = meta["place"]; d = GL.read_display(ITEM, "thirdperson_righthand"); shift = GL.shift_for(pl, meta["gripxyz"], GL.hand_point(*d, left=False))
    M = hand() @ T(*shift) @ T(pl[0], pl[1], .5) @ R("z", pl[2] - 90) @ S(pl[3]) @ T(0, -pl[4], 0); at = lambda p: (np.c_[p, np.ones(len(p))] @ M.T)[:, :3]
    for v in rows:
        if v[0] != "q": continue
        lay, q = int(v[1]), V([float(x) for x in v[2:22]]).reshape(4, 5); p, uv = q[:, :3], q[:, 3:] / 128
        if lay in orbit: o = orbit[lay]; c, ax, a = V(o[:3]), V(o[3:6]), math.radians(o[6] * t + o[7]); r = p - c; p = c + r * math.cos(a) + np.cross(ax, r) * math.sin(a) + np.outer(r @ ax, ax) * (1 - math.cos(a))
        for im, mode, use in ((tex, "solid", lay != 2), (glow, "add", lay >= 2)):
            if use: f.parts.append(("arm_r", at(p), uv * im.shape[1], im, mode, True))
        f.staff[0] += 1; f.staff[1] += 1 + (lay > 2)
    return at(V([orbit[3][:3]]))[0]

class Look(P.Follower):
    """P.Follower plus three things: cloth that hangs can be posed, staff faces that look away are dropped, pearls get a faint halo."""
    halos = ()
    def geo(self, path, tex, glow):
        G = json.load(open(os.path.join(OUT, "model", "moving_groups.json"))); self.halos = list(self.halos); g = json.load(open(path, encoding="utf8"))["minecraft:geometry"][0]; cube = [(b["name"], i, c) for b in g["bones"] for i, c in enumerate(b.get("cubes", []))]
        for k, (limb, q) in enumerate(super().geo(path, tex, glow)):
            b, i, c = cube[k // 6]; name = next((n for n, m in G.items() if m["bone"] == b and m["cubes"][0] <= i <= m["cubes"][1]), None)
            if k % 6 == 0 and (name == "pearls" and c["size"][0] == 3 or name == "hat_wave" and c["size"] == [2, 2, 2]): self.halos.append((V(c["pivot"]) * (1, 1, -1) / 16, c["size"][0] + 2 * c["inflate"]))
            if name == "tabard" or (name or "").startswith("coat"): P.PIVOT[name] = c["pivot"]; limb = name
            yield limb, q
    def posed(self, pose):
        for x in self.parts:
            r, p = list(pose.get(x[0], (0, 0, 0))), x[1]
            if any(r):
                if x[0].endswith("_l"): r[1], r[2] = -r[1], -r[2]
                pv = V(P.PIVOT[x[0]]) * (1, 1, -1) / 16; p = (p - pv) @ P.turn(r).T + pv
            yield x, p
    def draw(self, view, pose=None):
        pose = {**self.pose, **(pose or {})}; keep = self.parts; self.parts = [x[:5] for x, p in self.posed(pose) if len(x) < 6 or np.cross(p[2] - p[0], p[3] - p[1]) @ (view.eye - p.mean(0)) > 0]
        super().draw(view, pose); self.parts = keep; s = P.GLOW.shape[0]
        for c, d in self.halos: r, u = view.right * d * .085, view.up * d * .085; view.quad(V([c - r - u, c + r - u, c + r + u, c - r + u]), V([(0, s), (s, s), (s, 0), (0, 0)]), P.GLOW, mode="add", colors=np.tile(V(255, 226, 214, 70), (4, 1)))

def before():
    g = json.load(open(os.path.join(A, "gacha_models/wavecaller.json"))); tex = Image.open(os.path.join(A, "textures/entity/gacha/wavecaller.png")).convert("RGBA"); t = np.asarray(tex); f = Look.__new__(Look)
    f.name, f.scale, f.pose, f.parts, f.cubes = "BEFORE: the Wavecaller Adept in the mod today (cube model and staff, both read from the shipped files)", 1, {}, [], 0; key = {"right_arm": "arm_r", "left_arm": "arm_l", "right_leg": "leg_r", "left_leg": "leg_l"}
    for c in g["cubes"]:
        s = V(c["to"]) - V(c["from"]); uv = sr.box_uv(*c["uv"], [int(x) for x in s]); f.cubes += c["name"].startswith("x9"); r = c["rotation"] or (0, 0, 0); rot = sr.rot((-r[0], r[1], -r[2])); o = V(c["origin"])
        for k, (p, U, W, n) in sr.faces(c["from"], s, c["inflate"]).items(): f.add(key.get(c["bone"], c["bone"]), (rot @ (p - o) + o if any(r) else p, rot @ U, rot @ W, n, t, uv[k]))
    boxes(f, ITEM["elements"], np.asarray(Image.open(os.path.join(A, "textures/item/wavecaller_staff.png")).convert("RGBA"), float)); return f
def after():
    f = Look(os.path.join(HERE, "after.json")); orb = staff(f); w = P.load(os.path.join(OUT, "effects", "water.py")); assert np.abs(w.orb((0, 0, 0)) - orb).max() < .02, f"effects/water.py orb() must start at {orb}"; return f

def dummy(f, at):
    """a plain grey stand-in for the foe, for scale only; not part of the effect."""
    for o, s, *_ in sr.PARTS.values():
        for p, U, W, _ in sr.faces(o, s, 0).values(): q = np.stack([p, p + U, p + U + W, p + W]) * (1, 1, 1) / 16; f.parts.append(("target", q + at, np.zeros((4, 2)), np.full((1, 1, 4), [122, 124, 134, 255], float), "solid"))
    return f

VIEWS = ("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5), ("left three-quarter", -40, 10)
W, H = 440, 520
def frame(figures, pose):
    """one camera per view that holds every given figure whole, staff included; the same scale in all five tiles."""
    pts = np.concatenate([p.reshape(-1, 3) for f in figures for _, p in f.posed({**f.pose, **(pose or {})})]); C = [V(0, 1.4, 0) for _ in VIEWS]; across = 3.4
    for _ in range(4):                                                                                       # perspective, so measured in the picture and moved until it is centred
        need = 0
        for i, (_, yaw, pitch) in enumerate(VIEWS): v = P.View(W, H, yaw, pitch, across, C[i]); q = v.project(pts); lo, hi = q[:, :2].min(0), q[:, :2].max(0); mid = (lo + hi) / 2; C[i] = C[i] + (v.right * (mid[0] - v.w / 2) - v.up * (mid[1] - v.h / 2)) / v.w * across; need = max(need, *((hi - lo) / (v.w, v.h)))
        across *= need * 1.07
    return across, C
def sheet(f, pose, cam):
    f.pose = pose or f.pose; tiles = []
    for (label, yaw, pitch), c in zip(VIEWS, cam[1]): v = P.View(W, H, yaw, pitch, cam[0], c); f.draw(v); tiles.append((label, v.image()))
    return P.sheet(tiles, 5, f.name, f"{f.cubes} cubes on top of the skin. Same camera before and after. " + ("" if f.name.startswith("BEFORE") else f"In the hand: the approved Wavecaller Staff v2, {f.staff[1]} quads drawn."))
def details(f, pose):
    f.pose = pose; tiles = []; w = P.load(os.path.join(OUT, "effects", "water.py")); arm = list(pose.get("arm_r", (0, 0, 0))); orb = w.orb(arm)
    for label, yaw, pitch, across, c in (("face", 0, 2, .95, (0, 1.75, 0)), ("hat, front", 0, 4, 1.5, (0, 2.2, 0)), ("hat, right side", 75, 8, 1.5, (0, 2.2, 0)), ("shoulder and hair, from behind", 145, 14, 1.5, (0, 1.5, 0)), ("tabard, belt, sleeve", -35, 6, 1.35, (0, .75, 0)), ("hand and staff head", 62, 8, 2.0, orb * .62 + V(-.38, 1.15, .3) * .38)):
        v = P.View(480, 480, yaw, pitch, across, c); f.draw(v); tiles.append((label, v.image()))
    return P.sheet(tiles, 3, f.name, "Close-ups. The staff is the approved Wavecaller Staff v2.")
def stack(ims): o = Image.new("RGB", (max(i.width for i in ims), sum(i.height for i in ims)), (18, 20, 28)); y = 0; [(o.paste(i, (0, sum(q.height for q in ims[:n])))) for n, i in enumerate(ims)]; return o
CAP = {"wave_lash": 160, "pearl_ward": 160, "tidecallers_dominion": 300}
def ticks(e): return [t for t in range(e.DURATION + 1) if t < 26 or t > e.DURATION - 16 or t % 6 == 0]             # a long quiet middle is sampled, the busy ends are not
def peak(e, sides=8): return max(P.build(e, t, 6 * P.unit((math.sin(a), .35, math.cos(a)))).count() for t in ticks(e) for a in (math.tau * k / sides for k in range(sides)))
def effect(name):
    e = P.load(os.path.join(OUT, "effects", name + ".py")); f = after(); f = dummy(f, e.TARGET) if hasattr(e, "TARGET") else f; tiles = []
    for what, scene in (("dusk", P.DUSK), ("daylight", P.DAY)):
        for i, t in enumerate(e.MOMENTS): v = P.View(620, 500, e.YAW, 14, e.SIZE[i] if isinstance(e.SIZE, tuple) else e.SIZE, e.CENTER, scene); f.draw(v, e.pose(t)); P.build(e, t, v.eye).draw(v); tiles.append((f"tick {t} of {e.DURATION}, {what}", v.image()))
    return P.sheet(tiles, 3, e.__doc__.strip(), f"Peak {peak(e, 4)} quads, budget {CAP[name]}. Staff: the approved v2 (not counted)." + (" The camera is further back in the last picture." if isinstance(e.SIZE, tuple) else "") + (" The grey dummy only shows the scale." if hasattr(e, "TARGET") else ""))

if __name__ == "__main__":
    a = sys.argv[1:]
    if a[0] == "look":
        w = a[2] if len(a) > 2 else "both"; pose = json.load(open(a[3])) if len(a) > 3 else None; two = [before(), after()]; cam = frame(two, pose)
        stack([sheet(f, pose, cam) for f, n in zip(two, ("before", "after")) if w in (n, "both")]).save(a[1])
    elif a[0] == "details": details(after(), json.load(open(a[2]))).save(a[1])
    elif a[0] == "effect": effect(a[1]).save(a[2])
    elif a[0] == "quads":
        bad = 0
        for n, cap in CAP.items(): q = peak(P.load(os.path.join(OUT, "effects", n + ".py"))); bad += q > cap; print(n, q, "of", cap, "OVER" if q > cap else "ok")
        sys.exit(bool(bad))

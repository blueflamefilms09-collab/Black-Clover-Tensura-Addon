"""Every sheet of this folder with the shared preview tool. python3 -B render.py [look] [details] [weapon] [motion] [fx] [gif]     OFFLINE RENDERS, not the game."""
import json, math, os, sys, tempfile, types
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; TOOL = os.path.join(D, "..", "..", "_tool", "preview.py"); src = open(TOOL, encoding="utf8").read()
# the shared tool, untouched on disk. In memory: thinner ground haze for wide shots; and a weapon with "at" (model units, front = +z) stands upright at that place between both palms, instead of along one fist
OLD = "for w in s.get(\"weapons\", []):"; assert src.count("s / 60") == 1 and src.count(OLD) == 1
P = types.ModuleType("preview"); P.__file__ = TOOL; exec(compile(src.replace("s / 60", "s / 200").replace(OLD, "for w in []:"), TOOL, "exec"), P.__dict__)
import numpy as np
from PIL import Image
at = lambda n: os.path.join(D, n); OUT = os.path.join(D, ".."); TMP = tempfile.mkdtemp(dir=os.environ.get("TMPDIR"))
class Grace(P.Follower):
    """the lotus is a two-handed focus: it follows the middle of both palms and stays level"""
    def __init__(self, path, spin=0.):
        super().__init__(path); s = json.load(open(path)); b = os.path.dirname(os.path.abspath(path)); self.lotus = []
        for w in s.get("weapons", []):
            t, g = (np.asarray(Image.open(os.path.join(b, w[k])).convert("RGBA"), float) for k in ("tex", "glow")); rows = [l.split() for l in open(os.path.join(b, w["mesh"])) if l.startswith("q ")]; self.weapon_quads = len(rows); c = np.array(w["at"]) / 16; a = math.radians(spin); R = np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
            for r in rows:
                l, q = int(r[1]), np.array(r[2:22], float).reshape(4, 5); p = q[:, :3] / 40; p = p @ R.T if l > 2 else p
                for im, mode in ((t, "solid"), (g, "add")) if l > 2 else (((t, "solid"),) if l == 0 else ((g, "add"),)): self.lotus.append(("sun" if l > 2 else "lotus", p + c, q[:, 3:5] * im.shape[1] / 128, im, mode))
    @staticmethod
    def palm(pose): a, _, c = pose; p = P.V(-5, 22, 0) / 16; return (P.V(-5.5, 12, 0) / 16 - p) @ P.turn([a, 0, c]).T + p
    def draw(self, view, pose=None):
        r = {**self.pose, **(pose or {})}.get("arm_r", (0, 0, 0)); d = (self.palm(r) - self.palm(self.pose.get("arm_r", (0, 0, 0)))) * (0, 1, 1); keep = self.parts; self.parts = keep + [(n, p + d, *x) for n, p, *x in self.lotus]
        try: super().draw(view, pose)
        finally: self.parts = keep
def variant(fn, name="v"):
    """the proposal with something changed: fn(spec, parts geo, armour geo)"""
    s = json.load(open(at("after.json"))); G = [json.load(open(at(p["geo"]))) for p in s["pieces"]]; s["skin"] = at(s["skin"]); fn(s, *G); t = tempfile.mkdtemp(dir=TMP)
    for p, g, n in zip(s["pieces"], G, "ab"): p.update({k: at(p[k]) for k in ("tex", "glow")}); p["geo"] = os.path.join(t, n + ".geo.json"); json.dump(g, open(p["geo"], "w"))
    for w in s["weapons"]: w.update({k: at(w[k]) for k in ("mesh", "tex", "glow")})
    json.dump(s, open(os.path.join(t, "f.json"), "w")); return os.path.join(t, "f.json")
# idle motion: group -> pivot, degrees [x, y, z], ticks per swing, phase. The same numbers go into DESIGN.md
SWAY = {"wing_r": ((-1.8, 19.5, -3.6), (2, 7, 3), 80, 0), "wing_l": ((1.8, 19.5, -3.6), (2, -7, -3), 80, 0), "hair_fall": ((0, 32, 4), (4, 0, 1.5), 70, 1), "locks_side": ((0, 31, 2), (3, 0, 2), 64, 2), "train": ((0, 11.8, 3), (4, 0, 1), 74, 1.6), "ribbon_r": ((-4.4, 12.4, 1.6), (9, 5, 9), 56, .5), "ribbon_l": ((4.4, 12.4, 1.6), (9, 5, -9), 62, 1.4), "crown": ((0, 29.5, 5), (0, 0, 2.5), 120, 0)}
def moved(t, extra=None, pose=None):
    M = json.load(open(os.path.join(OUT, "model", "moving_groups.json")))
    def fn(s, a, b):
        if pose: s["pose"] = pose
        for g, k in ((a, "parts"), (b, "armour")):
            B = g["minecraft:geometry"][0]["bones"]; names = {"armorHead": ("x_head", "armorHead"), "armorBody": ("x_body", "armorBody")}; add = []
            for n, m in M.items():
                if m["piece"] != k or n not in SWAY: continue
                bone = next(x for x in B if x["name"] in names[m["bone"]] and x.get("cubes")); i, j = m["cubes"]; pv, d, T, ph = SWAY[n]; w = math.sin(math.tau * t / T + ph); e = (extra or {}).get(n, (0, 0, 0))
                add.append({"name": bone["name"] + "_" + n, "parent": bone["name"], "pivot": list(pv), "rotation": [d[q] * w + e[q] for q in range(3)], "cubes": bone["cubes"][i:j + 1]}); bone.setdefault("cut", []).append((i, j))
            for x in B:
                if "cut" in x: x["cubes"] = [c for q, c in enumerate(x["cubes"]) if not any(i <= q <= j for i, j in x["cut"])]; del x["cut"]
            B += add
    return Grace(variant(fn), spin=t * .4 * 5)
def shots(f, L, title, foot, cols=4, size=480):
    tiles = []
    for l, who, yaw, pitch, across, c, *pose in L: v = P.View(size, size, yaw, pitch, across, c); (who or f).draw(v, *pose); tiles.append((l, v.image()))
    return P.sheet(tiles, cols, title, foot)
def stack(ims, n): o = Image.new("RGB", (max(i.width for i in ims), sum(i.height for i in ims)), (18, 20, 28)); y = 0; [(o.paste(i, (0, y)), y := y + i.height) for i in ims]; o.save(os.path.join(OUT, n)); print("wrote", n, o.size, flush=True)
FOUR = (("front", 0, 5), ("three-quarter", 35, 12), ("right side", 90, 5), ("back", 180, 5)); SWING = {"arm_r": [45, 6, 0], "arm_l": [-45, 6, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}
if __name__ == "__main__":
    want = sys.argv[1:] or ["look", "details", "weapon", "motion", "fx", "gif"]; f = Grace(at("after.json")); foot = f"{f.cubes} cubes on top of the skin, lotus {f.weapon_quads} quads."
    if "look" in want: b = P.Follower(at("before.json")); stack([shots(w, [(l, None, y, p, 3.7, (0, 1.42, 0)) for l, y, p in FOUR], w.name, t) for w, t in ((b, "Both rows at the same scale."), (f, foot))], "look_before_after.png")
    if "details" in want:
        bare = Grace(variant(lambda s, a, b: s.update(weapons=[], pose={"arm_r": [8, 5, 0], "arm_l": [0, 5, 0]}))); walk = Grace(variant(lambda s, a, b: s.update(weapons=[], pose=SWING)))
        stack([shots(f, [("face", None, 0, 2, .95, (0, 1.78, 0)), ("face, three-quarter", None, 32, 6, 1.25, (0, 1.85, 0)), ("crown from behind", None, 200, 22, 1.7, (0, 2.0, 0)), ("the lotus in both hands", None, 25, 28, 1.15, (0, 1.2, .4)),
            ("arms down, front", bare, 0, 4, 3.0, (0, 1.4, 0)), ("back", bare, 180, 5, 3.5, (0, 1.42, 0)), ("arms and legs at 45 degrees", walk, 40, 8, 3.2, (0, 1.35, 0)), ("the same from behind", walk, 215, 8, 3.4, (0, 1.35, 0))], "Grace of the First Dawn: details", foot)], "look_details.png")
    if "motion" in want: stack([shots(f, [(f"idle, tick {t}", moved(t), y, 6, 3.6, (0, 1.42, 0)) for t, y in ((0, 0), (20, 0), (60, 0), (20, 180))], "What moves while they stand still", "Angles and periods are in DESIGN.md.")], "motion.png")
    if "weapon" in want:
        n = Grace(at("after.json")); n.parts = []; c = (0, 15.6 / 16 + .17, .45)
        stack([shots(n, [("front", None, 0, 16, .82, c), ("three-quarter, from above", None, 35, 42, .82, c), ("from below", None, 20, -28, .82, c)], "The Dawn Lotus", f"{n.weapon_quads} quads, geometry made with Blender's Python module.", 3, 640),
               shots(f, [("in both hands, front", None, 0, 14, 1.25, (0, 1.2, .4)), ("from their right", None, 90, 6, 1.25, (0, 1.2, .35)), ("from above", None, 20, 50, 1.25, (0, 1.2, .4))], "In the hands", "Palms under the gold cup.", 3, 640)], "weapon.png")
    if "fx" in want or "gif" in want: import fx_sheet; fx_sheet.run(P, Grace, f, OUT, want)

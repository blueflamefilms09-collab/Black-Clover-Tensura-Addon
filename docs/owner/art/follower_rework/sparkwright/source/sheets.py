"""All pictures of this folder with the shared preview tool (offline renders):  python3 -B sheets.py [look] [details] [weapon] [quick out.png]"""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
from PIL import Image
OUT = os.path.join(HERE, ".."); VIEWS = (("front", 0, 5), ("three-quarter, their left", -35, 12), ("right side", 90, 5), ("back", 180, 5)); C = (0, 1.24, .1); FOOT = "Skin, hair and clothes script-made; the gauntlets modelled by script in Blender's Python module."
class F(P.Follower):
    """counts the quads of both hands, and can leave the gauntlets out or show them alone"""
    def __init__(self, path, keep=None):
        self.n = 0; super().__init__(path); w = json.load(open(path)).get("weapons", []); held = sum(l.startswith("q ") for x in w for l in open(os.path.join(HERE, x["mesh"]))); self.held = held; body = len(self.parts) - self.n
        if keep == "body": self.parts = self.parts[:body]
        if keep == "weapon": self.parts = self.parts[body:]
        if keep in ("arm_r", "arm_l"): self.parts = [q for q in self.parts[body:] if q[0] == keep]
    def mesh(self, path, tex, glow, length, grip, place, hand):
        """the shared tool draws the turning groups (layers 3 and up) without their light; tools/followers/bake_looks.py gives them both, so they get both here"""
        b = len(self.parts); super().mesh(path, tex, glow, length, grip, place, hand); L = [int(l.split()[1]) for l in open(path) if l.startswith("q ")]; g = P.np.asarray(glow, float); new = self.parts[b:]; assert len(L) == len(new)
        self.parts += [(n, p, uv, g, "add") for l, (n, p, uv, _, _) in zip(L, new) if l > 2]; self.n += len(self.parts) - b
def tile(f, w, h, yaw, pitch, across, c, pose=None): v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose); return v.image()
def stack(name, *rows): o = Image.new("RGB", (max(r.width for r in rows), sum(r.height for r in rows)), (18, 20, 28)); [o.paste(r, (0, sum(q.height for q in rows[:i]))) for i, r in enumerate(rows)]; o.save(os.path.join(OUT, name)); print(name, o.size)
if __name__ == "__main__":
    want = sys.argv[1:] or ["look", "details", "weapon"]; A = os.path.join(HERE, "after.json"); new = F(A); row = lambda f, foot: P.sheet([(l, tile(f, 520, 600, y, p, 2.75, C)) for l, y, p in VIEWS], 4, f.name, foot)
    foot = f"{new.cubes} cubes on top of the skin (limit 55), gauntlets and spark {new.held} quads (limit 1500).  " + FOOT
    if "quick" in want: row(new, foot).save(want[-1])
    if "look" in want: stack("look_before_after.png", row(F(os.path.join(HERE, "before.json")), "No cubes, no weapon of their own. Same camera and scale below."), row(new, foot))
    S = lambda f, *a: tile(f, 520, 520, *a); bare = F(A, "body"); low = {"arm_r": [0, 5, 0], "arm_l": [0, 5, 0]}; W = {"arm_r": [45, 5, 0], "arm_l": [-45, 5, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {k: [-v[0], v[1], 0] for k, v in W.items()}
    if "details" in want:
        P.sheet([("face", S(new, 0, 0, 1.2, (0, 1.8, 0), low)), ("face, their left: soot and tied tail", S(new, -38, 6, 1.45, (.1, 1.7, 0), low)), ("back: coil towers, mane, coat tails", S(bare, 172, 8, 2.6, (0, 1.24, 0), low)), ("apron, tools and belt", S(bare, 8, 4, 1.35, (0, .92, 0), low)),
                 ("the gloves close round both fists", S(new, 30, 22, 1.35, (-.05, 1.15, .4))), ("right gauntlet from their right", S(new, 78, 6, 1.35, (-.2, 1.2, .35))), ("left gauntlet from their left", S(new, -72, 14, 1.35, (.2, 1.05, .35))), ("the coil on the right hip", S(bare, 112, 8, 1.2, (-.3, .72, .05), low)),
                 ("arms and legs at 45 degrees", S(bare, 40, 8, 2.6, (0, 1.2, 0), W)), ("45 degrees, other way", S(bare, -40, 8, 2.6, (0, 1.2, 0), X)), ("45 degrees, from behind", S(bare, 215, 8, 2.6, (0, 1.2, 0), W)), ("arms hanging, gauntlets on", S(new, 20, 6, 2.6, (0, 1.2, 0), low))], 4, "Sparkwright Apprentice (proposal): close views", "The 45 degree pictures leave the gauntlets off, to show cloth and hair.  " + FOOT).save(os.path.join(OUT, "look_details.png")); print("details")
    if "weapon" in want:
        w = F(A, "weapon"); r, l = F(A, "arm_r"), F(A, "arm_l"); c = (-.02, 1.05, .4); Z = {"arm_r": [0, 0, 0], "arm_l": [0, 0, 0]}
        P.sheet([("front, as held", tile(w, 640, 600, 0, 4, 1.5, c)), ("three-quarter, from above", tile(w, 640, 600, 38, 30, 1.5, c)), ("from their right", tile(w, 640, 600, 90, 4, 1.5, c)),
                 ("right gauntlet alone, outside with the port", tile(r, 640, 600, 45, 6, 1.1, (-.375, .72, .05), Z)), ("left gauntlet alone, the open palm", tile(l, 640, 600, -28, 6, 1.1, (.33, .72, .1), Z)), ("in both hands", tile(new, 640, 600, -26, 10, 1.75, (0, 1.15, .3)))], 3, "The Spark Gauntlets", f"{new.held} quads for both hands and the spark (limit 1500).  Geometry scripted in Blender's Python module (.blend kept), pixels painted by script.").save(os.path.join(OUT, "weapon.png")); print("weapon")

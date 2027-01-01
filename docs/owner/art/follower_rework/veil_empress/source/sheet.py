"""The shared tool (../../_tool/preview.py, unchanged) with what this follower needs on top. OFFLINE RENDERS, not the game.
 - "veilbow": "old" | "new" (+ "stage": "_pull3") in the json: the bow is put in the right hand through the item model's own display values, the grip rule and the bow size of the mod
   (in_hand() of ../../weapons/veilbow_brokenbond/src_tools/render.py), so it sits exactly where the shipped one sits.
 - effect files may have FOES (grey stand-ins) and at(t) (she moves); the ground haze is thinner, because some areas are 24 blocks wide.
  sheet.py look a.json out.png | close | swing | aim | effect e.py out.png a.json | pair top.png bottom.png out.png"""
import importlib.util, json, os, sys, types
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); UP = os.path.join(HERE, "..", "..")
import numpy as np
F = os.path.abspath(os.path.join(UP, "_tool", "preview.py")); src = open(F, encoding="utf8").read(); assert src.count("s / 60") == 1
P = types.ModuleType("preview"); P.__file__ = F; exec(compile(src.replace("s / 60", "s / 260"), F, "exec"), P.__dict__)
spec = importlib.util.spec_from_file_location("bowrender", os.path.join(UP, "weapons", "veilbow_brokenbond", "src_tools", "render.py")); BOW = importlib.util.module_from_spec(spec); spec.loader.exec_module(BOW)

class Empress(P.Follower):
    def __init__(self, path):
        super().__init__(path); s = json.load(open(path)); self.weapon_quads = 0
        if "veilbow" in s: self.bow(s["veilbow"] == "new", s.get("stage", ""))
    def bow(self, new, stage):
        self.body = getattr(self, "body", None) or self.parts; self.parts = list(self.body); w = BOW.load("veilbow", new, stage, 20); d = os.path.join(BOW.OUT, "mesh") if new else os.path.join(P.ASSETS, "textures", "entity", "weapon")
        tex, glow = (np.asarray(P.Image.open(os.path.join(d, "veilbow%s.png" % e)).convert("RGBA"), float) for e in ("", "_glow")); q = BOW.in_hand(w, (0, 0, 0)); self.weapon_quads = len(q)
        for ly, p, _ in q: self.parts.append(("arm_r", p[:, :3] * (-1, 1, -1), p[:, 3:5], glow if ly == 2 else tex, "add" if ly == 2 else "solid"))
P.Follower = Empress

def tiles(f, shots, w=390, h=520, pose=None):
    out = []
    for label, yaw, pitch, across, c in shots: v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose); out.append((label, v.image()))
    return out
def look(a):                                                   # one fixed scale for before and after
    f = P.Follower(a); C = (0, 1.24, 0); return P.sheet(tiles(f, [(n, y, p, 2.35, C) for n, y, p in (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5))]), 4, f.name, f"{f.cubes} cubes on top of the skin, bow {f.weapon_quads} quads")
def close(a):
    f = P.Follower(a); return P.sheet(tiles(f, (("face", 0, 3, 1.25, (0, 1.84, 0)), ("crown and fan", 38, 10, 1.45, (0, 1.9, 0)), ("skirt, open over the right leg", 22, 8, 1.7, (0, .62, 0)), ("bow in hand", 62, 8, 1.7, (-.3, .95, .3)), ("back: hair, veils, bow, train", 160, 12, 2.3, (0, 1.2, 0)), ("from above", 40, 48, 2.2, (0, 1.4, 0)))), 3, f.name + ": close", "")
def swing(a):
    f = P.Follower(a); out = []
    for name, k in (("right arm and left leg 45 forward", 1), ("the other way", -1)): out += tiles(f, [(name, y, 10, 2.9, (0, 1.2, 0)) for y in (30, 90, 150)], h=460, pose={"arm_r": [45 * k, 4, 0], "arm_l": [-45 * k, 4, 0], "leg_r": [-45 * k, 0, 0], "leg_l": [45 * k, 0, 0]})
    return P.sheet(out, 3, "Clipping test at 45 degree swings", "Walking pose of the game's player model, far end of the swing.")
def aim(a):                                                    # full draw: vanilla's bow pose, the third draw stage of the mesh
    f = P.Follower(a); f.bow(True, "_pull3"); p = {"arm_r": [90, 0, 5.7], "arm_l": [90, 0, 28.6]}
    return P.sheet(tiles(f, (("front", 10, 6, 2.9, (0, 1.35, .3)), ("her right side", 80, 6, 2.9, (0, 1.35, .3)), ("from behind, over the shoulder", 150, 22, 2.9, (0, 1.35, .3))), 390, 460, p), 3, f.name + ", drawn", "")
def foe(v, x, z):
    for (cx, cy, cz), h, c in (((0, 1.65, 0), (.25, .25, .25), 104), ((0, 1.12, 0), (.25, .37, .13), 84), ((-.36, 1.12, 0), (.11, .37, .12), 72), ((.36, 1.12, 0), (.11, .37, .12), 72), ((-.13, .37, 0), (.11, .37, .12), 64), ((.13, .37, 0), (.11, .37, .12), 64)):
        for i in range(3):
            for s in (1, -1):
                n = np.eye(3)[i] * s; a, b = np.eye(3)[(i + 1) % 3] * h[(i + 1) % 3], np.eye(3)[(i + 2) % 3] * h[(i + 2) % 3]; m = np.array((cx + x, cy, cz + z)) + n * h[i]
                v.quad(np.array([m - a - b, m + a - b, m + a + b, m - a + b]), None, None, (.55 + .45 * max(0, n @ P.SUN)) * v.light, colors=np.tile(np.array((c * .95, c, c * 1.1, 255.)), (4, 1)))
def effect(e, a):
    m = P.load(e); real = Empress.draw; todo = [t for _ in range(2) for t in m.MOMENTS]
    def draw(self, v, pose=None):
        t = todo.pop(0); o = np.array(m.at(t) if hasattr(m, "at") else (0, 0, 0), float); [foe(v, *q) for q in getattr(m, "FOES", ())]; eye = v.eye; v.eye = eye - o
        if hasattr(m, "stage"): self.bow(True, m.stage(t))
        real(self, v, pose); v.eye = eye
    Empress.draw = draw; im = P.effect(e, a); Empress.draw = real
    if hasattr(m, "INSET"):                                    # she is small on the wide sheets: one close view of the same moment, laid into the lower corner of its tiles
        t, across, c, yaw = m.INSET; f = Empress(a)
        for row, scene in enumerate((P.DUSK, P.DAY)):
            v = P.View(210, 230, yaw, 6, across, c, scene); hasattr(m, "stage") and f.bow(True, m.stage(t)); real(f, v, m.pose(t)); P.build(m, t, v.eye).draw(v); x, y = m.MOMENTS.index(t) * 520 + 520 - 216, 34 + 440 * row + 440 - 236; d = P.ImageDraw.Draw(im); d.rectangle((x - 2, y - 2, x + 211, y + 231), fill=(255, 205, 90)); im.paste(v.image(), (x, y)); d.text((x + 6, y + 5), f"close, tick {t}", (255, 255, 255), P.font(13))
    return im

if __name__ == "__main__":
    a = sys.argv[1:]
    if a[0] == "effect": im, out = effect(a[1], a[3]), a[2]
    elif a[0] == "pair": x, y = P.Image.open(a[1]), P.Image.open(a[2]); im = P.Image.new("RGB", (max(x.width, y.width), x.height + y.height)); im.paste(x, (0, 0)); im.paste(y, (0, x.height)); out = a[3]
    else: im, out = {"look": look, "close": close, "swing": swing, "aim": aim}[a[0]](a[1]), a[2]
    im.save(out); print("wrote", out)

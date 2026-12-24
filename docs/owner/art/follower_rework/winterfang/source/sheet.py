"""The shared tool (../../_tool/preview.py) with what this follower needs on top: close-ups, a swing test, an effect file's at(t) (the follower moves), FOES (grey stand-in figures at (x, z), so a hit has something to hit).
  sheet.py look a.json out.png | effect e.py out.png a.json | close a.json out.png | swing a.json out.png | pair top.png bottom.png out.png"""
import os, sys
sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "_tool"))
import numpy as np, preview as P

def close(spec):
    f = P.Follower(spec); f.parts = [p for p in f.parts if p[4] != "add"]; tiles = []
    for label, yaw, pitch, c, size in (("face", 0, 3, (0, 1.7, 0), 1.15), ("face, three-quarter", 40, 8, (0, 1.68, 0), 1.3), ("from his left", -50, 10, (0, 1.2, 0), 2.1), ("tail and mane", 150, 14, (0, 1.05, -.4), 2.3)):
        v = P.View(390, 460, yaw, pitch, size, c); f.draw(v); tiles.append((label, v.image()))
    return P.sheet(tiles, 4, f.name + ": close", "")
def look(spec):                                                # P.look, but one fixed scale, so before and after can be compared
    f = P.Follower(spec); tiles = []
    for label, yaw, pitch in (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5)): v = P.View(390, 520, yaw, pitch, 2.35, (0, 1.12, -.12)); f.draw(v); tiles.append((label, v.image()))
    return P.sheet(tiles, 4, f.name, f"{f.cubes} cubes on top of the skin, weapon {f.weapon_quads} quads each")
def swing(spec):
    f = P.Follower(spec); tiles = []
    for name, k in (("right arm and left leg 45 forward", 1), ("the other way", -1)):
        for yaw in (30, 90, 150):
            v = P.View(390, 460, yaw, 10, 2.9, (0, 1.05, 0)); f.draw(v, {"arm_r": [45 * k, 4, 0], "arm_l": [-45 * k, 4, 0], "leg_r": [-45 * k, 0, 0], "leg_l": [45 * k, 0, 0]}); tiles.append((name, v.image()))
    return P.sheet(tiles, 3, "Clipping test at 45 degree swings", "Walking pose of the game's player model, far end of the swing.")
def foe(v, x, z):
    for (cx, cy, cz), h, c in (((0, 1.65, 0), (.25, .25, .25), 104), ((0, 1.12, 0), (.25, .37, .13), 84), ((-.36, 1.12, 0), (.11, .37, .12), 72), ((.36, 1.12, 0), (.11, .37, .12), 72), ((-.13, .37, 0), (.11, .37, .12), 64), ((.13, .37, 0), (.11, .37, .12), 64)):
        for i in range(3):
            for s in (1, -1):
                n = np.eye(3)[i] * s; a, b = np.eye(3)[(i + 1) % 3] * h[(i + 1) % 3], np.eye(3)[(i + 2) % 3] * h[(i + 2) % 3]; m = np.array((cx + x, cy, cz + z)) + n * h[i]; q = np.array([m - a - b, m + a - b, m + a + b, m - a + b])
                v.quad(q, None, None, (.55 + .45 * max(0, n @ P.SUN)) * v.light, colors=np.tile(np.array((c * .95, c, c * 1.1, 255.)), (4, 1)))
def effect(path, spec):
    e = P.load(path); real = P.Follower.draw; tick = iter([t for _ in range(2) for t in e.MOMENTS])
    def draw(self, v, pose=None):
        t = next(tick); o = np.array(e.at(t) if hasattr(e, "at") else (0, 0, 0), float); [foe(v, *q) for q in getattr(e, "FOES", ())]; eye = v.eye; v.eye = eye - o; real(self, v, pose); v.eye = eye
    P.Follower.draw = draw; im = P.effect(path, spec); P.Follower.draw = real; return im

if __name__ == "__main__":
    a = sys.argv[1:]
    if a[0] == "effect": im = effect(a[1], a[3]); out = a[2]
    elif a[0] == "pair": x, y = P.Image.open(a[1]), P.Image.open(a[2]); im = P.Image.new("RGB", (max(x.width, y.width), x.height + y.height)); im.paste(x, (0, 0)); im.paste(y, (0, x.height)); out = a[3]
    else: im = {"look": look, "close": close, "swing": swing}[a[0]](a[1]); out = a[2]
    im.save(out); print("wrote", out)

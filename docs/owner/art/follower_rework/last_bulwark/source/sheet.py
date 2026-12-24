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

def swing(spec):
    f = P.Follower(spec); tiles = []; f.parts = [q for q in f.parts if q[4] != "add"]
    for name, k in (("right arm and left leg 45 forward", 1), ("the other way", -1)):
        for yaw in (30, 90, 150): v = P.View(390, 480, yaw, 10, 3., (0, 1.1, 0)); f.draw(v, {"arm_r": [45 * k, 4, 0], "arm_l": [-45 * k, 4, 0], "leg_r": [-45 * k, 0, 0], "leg_l": [45 * k, 0, 0]}); tiles.append((name, v.image()))
    return P.sheet(tiles, 3, "Clipping test at 45 degree swings", "Walking pose of the game's player model, far end of the swing. Cape and plume are drawn at rest.")

if __name__ == "__main__":
    a = sys.argv[1:]
    if a[0] == "look": im = P.look(a[1])
    elif a[0] == "effect": im = P.effect(a[1], a[3])
    elif a[0] == "swing": im = swing(a[1])
    elif a[0] == "pair": x, y = P.Image.open(a[1]), P.Image.open(a[2]); im = P.Image.new("RGB", (max(x.width, y.width), x.height + y.height), (18, 20, 28)); im.paste(x, (0, 0)); im.paste(y, (0, x.height))
    else: sys.exit(__doc__)
    im.save(a[3] if a[0] == "pair" else a[2]); print("wrote", a[3] if a[0] == "pair" else a[2])

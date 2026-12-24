"""The shared preview tool (_tool/preview.py, unchanged) plus what the golem needs: cloths that follow the legs, a wheel, cog and key that turn, and a shield whose GRIP BAR lies in the closed left hand.
  python3 -B sheet.py look|swing|motion|close|hand|shield|before|clear   -> ../renders/*.png (clear = only the overlap check)
  python3 -B sheet.py effect <effect.py>                          -> ../renders/effect_*.png"""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "renders"); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import numpy as np
from PIL import Image
import preview as P
from make_look import Pieces
at = lambda f: os.path.join(HERE, f); AFTER = at("follower.json"); REST = json.load(open(AFTER))["pose"]["arm_l"]
GRIP, SCALE = P.V(-10, 0, -12.2), 1 / 40                             # the middle of the grip bar in the shield's mesh (make_shield.py), and the mesh's scale

# moving bones become limbs of their own, turning about the pivot written in the geo
for n, (_, pv) in Pieces.BONE.items():
    if n.startswith(("turn_", "sway_")): P.PIVOT[n] = tuple(pv)
_limb = P.limb; P.limb = lambda bones, name: name if name in P.PIVOT else _limb(bones, name)

def cloths(pose):
    """each front half goes up with its own leg, the back flap with whichever leg is behind; a little more than the leg, so it lies on the plate instead of in it"""
    r, l = (pose.get(k, (0, 0, 0))[0] for k in ("leg_r", "leg_l")); up = lambda a: a * 1.16 + 4 if a > 0 else 0
    return {"sway_sash_front_r": [up(r), 0, 0], "sway_sash_front_l": [up(l), 0, 0], "sway_sash_back": [-.94 * max(0, -r, -l), 0, 0], **pose}

_draw = P.Follower.draw
P.Follower.draw = lambda self, view, pose=None: _draw(self, view, cloths({**self.pose, **(pose or {})}))

# today's shield keeps the tool's own placement (moved forward so its strap side touches the fist); ours is upright and faces forward in the resting pose, bar in the fist
_mesh = P.Follower.mesh; r = list(REST); r[1], r[2] = -r[1], -r[2]; TURN = P.turn(r); FIST = P.V(6, 13.2, 0) / 16
def mesh(self, path, tex, glow, length, grip, place, hand):
    if "assets" in path: return _mesh(self, path, tex, glow, length, grip, lambda q: place(q + (0, 0, .30)), hand)
    n = 0
    for v in (l.split() for l in open(path)):
        if not v or v[0] != "q": continue
        n += 1; q = P.V([float(x) for x in v[2:22]]).reshape(4, 5); lit = v[1] == "2"; im = np.asarray(glow if lit else tex, float)
        self.parts.append((hand, ((q[:, :3] - GRIP) * SCALE) @ TURN + FIST, q[:, 3:5] * im.shape[1] / 128, im, "add" if lit else "solid"))
    self.weapon_quads = n
P.Follower.mesh = mesh

def bare():
    s = json.load(open(AFTER)); s["weapons"] = []; s["name"] += " bare"; t = at("._bare.json"); json.dump(s, open(t, "w"))
    try: return P.Follower(t)
    finally: os.remove(t)
def shot(f, yaw, pitch, across, c, pose=None, size=(390, 520), scene=None): v = P.View(*size, yaw, pitch, across, c, scene); f.draw(v, pose); return v.image()
def save(im, name): im.save(os.path.join(OUT, name)); print("wrote", name, im.size)
C, W = (.2, 1.42, 0), 2.8

def look():
    f, b = P.Follower(AFTER), bare(); T = [("front", f, 0, 5), ("front, shield off", b, 0, 5), ("three-quarter", f, 35, 14), ("other three-quarter", f, -40, 10), ("right side", f, 90, 5), ("left side", f, -90, 5), ("back", f, 180, 5), ("back three-quarter", f, 145, 14)]
    im = P.sheet([(n, shot(g, y, p, W, C)) for n, g, y, p in T], 4, f.name, f"{f.cubes} cubes on top of the skin (4 of them steam), shield {f.weapon_quads} quads"); save(im, "look_after.png")
    b4 = P.look(at("follower_before.json")); o = Image.new("RGB", (im.width, im.height + b4.height), (18, 20, 28)); o.paste(b4, (0, 0)); o.paste(im, (0, b4.height)); save(o, "look_before_after.png")

# a walking stride at 45 degrees. A held item halves the arm's swing in vanilla (HumanoidModel, ArmPose.ITEM), so the shield arm goes 22 degrees round its rest
STRIDE = {"left leg forward": {"leg_l": [45, 0, 0], "leg_r": [-45, 0, 0], "arm_r": [45, 16, 0], "arm_l": [REST[0] - 22, *REST[1:]]}, "right leg forward": {"leg_l": [-45, 0, 0], "leg_r": [45, 0, 0], "arm_r": [-45, 31, 0], "arm_l": [REST[0] + 22, *REST[1:]]}}
def swing():
    f, b = P.Follower(AFTER), bare(); T = [(f"{n}, {w}{' (shield off)' if g is b else ''}", shot(g, y, 8, 2.9, C, p, (312, 420))) for n, p in STRIDE.items() for g, w, y in ((f, "front", 0), (b, "front", 0), (f, "right", 50), (f, "left", -50), (f, "back", 150))]
    save(P.sheet([(a.replace("leg forward", "leg fwd"), i) for a, i in T], 5, "Clockwork Golem, legs and fist at 45 degrees, WITH the shield (second picture without)", "The shield arm swings 22 degrees, as vanilla does for a held item."), "look_limbs_45.png")

def motion():
    f = P.Follower(AFTER); T = []
    for k, (t, s) in enumerate(((0, 0), (14, 1), (28, -.6))):
        # sheet angles: wheel 11.25 a click, the 8-tooth small cog the other way at the same rate, key the other way
        pose = {"turn_wheel": [0, 11.25 * t / 10 * 1.0, 0], "turn_cog": [0, -11.25 * t / 10, 0], "turn_key": [0, -t * 2, 0], "sway_sash_front_r": [2 + 3 * s, 2 * s, 0], "sway_sash_front_l": [2 - 3 * s, 2 * s, 0], "sway_sash_side": [4 * s, 3 + 2 * s, 0], "sway_sash_back": [-4 - 5 * s, 2 * s, 0]}
        T += [(f"tick {t}, back", shot(f, 155, 12, 1.9, (0, 1.05, 0), pose, (300, 360))), (f"tick {t}, front", shot(f, 25, 5, 1.9, (0, 1.05, 0), pose, (300, 360)))]
    save(P.sheet(T, 6, "Clockwork Golem, idle motion: wheel, small cog, key, cloths", "Three phases of the same loop."), "motion_idle.png")

def close():
    f, b = P.Follower(AFTER), bare()
    save(P.sheet([("face and chest", shot(b, 0, 2, 1.25, (0, 1.62, 0), None, (520, 560))), ("three-quarter", shot(b, 32, 8, 1.25, (0, 1.62, 0), None, (520, 560))), ("piston fist", shot(b, 35, 4, 1.15, (-.62, .8, 0), None, (520, 560))), ("back: wheel, small cog, key", shot(b, 150, 14, 1.25, (0, 1.15, -.4), None, (520, 560)))], 4, "Clockwork Golem, close up (shield off)", ""), "closeup_face_chest.png")

def hand():
    f, o = P.Follower(AFTER), P.Follower(at("shield_before.json")); c = (.62, .95, .3); T = [("behind, above", f, 205, 28, .95, c), ("left side, behind", f, 250, 12, .95, c), ("below, behind", f, 215, -25, .95, c), ("today's shield, tool's hold", o, 215, 22, 1.2, (.55, 1., .3))]
    save(P.sheet([(n, shot(g, y, p, w, q, None, (400, 440))) for n, g, y, p, w, q in T], 4, "Clockwork Golem, the shield in the left hand", "The bar goes through the closed fist, a crimson pad fills the space between forearm and brace."), "hand_closeup.png")

def shield():
    f = P.Follower(AFTER); f.parts = [("body", ((p - FIST) @ TURN.T / SCALE + GRIP) * SCALE, uv, t, m) for h, p, uv, t, m in f.parts[-f.weapon_quads:]]; f.pose = {}
    save(P.sheet([(n, shot(f, y, p, 1.75, (0, -.06, 0), None, (440, 480))) for n, y, p in (("front", 0, 0), ("three-quarter", 38, 12), ("side", 90, 0), ("back", 150, 14))], 4, "Timekeeper's Bulwark, the one design for the golem and for the item", f"{f.weapon_quads} quads. Made with Blender's Python module, pixels painted by script."), "shield_sheet.png")

def before(): save(P.look(at("shield_before.json")), "shield_before.png")

def clear():
    """no cloth, wheel, key or shield point inside a moving body cube, in the resting pose, both strides, and with the wheel and key at every angle"""
    f = P.Follower(AFTER); g = lambda n: json.load(open(at("../model/clockwork_%s.geo.json" % n)))["minecraft:geometry"][0]["bones"]; boxes = [(P.limb({b["name"]: b for b in g("armour") + g("parts")}, b["name"]), c) for n in ("armour", "parts") for b in g(n) for c in b.get("cubes", [])]
    import skin_render as sr; bad = {}
    skin = [("leg_l", dict(origin=[0, 0, -2], size=[4, 12, 4])), ("leg_r", dict(origin=[-4, 0, -2], size=[4, 12, 4])), ("arm_l", dict(origin=[4, 12, -2], size=[4, 12, 4])), ("arm_r", dict(origin=[-8, 12, -2], size=[4, 12, 4])), ("body", dict(origin=[-4, 12, -2], size=[8, 12, 4])), ("head", dict(origin=[-4, 24, -4], size=[8, 8, 8]))]
    def posed(name, pts, pose):
        r = list(pose.get(name, (0, 0, 0))); pv = P.V(P.PIVOT[name]) * (1, 1, -1) / 16
        if name.endswith("_l"): r[1], r[2] = -r[1], -r[2]
        return pts, P.turn(r), pv
    poses = [("rest", {}), ("piston arm raised", {"arm_r": [100, 16, 0]})] + list(STRIDE.items()) + [(f"turn {a}", {"turn_wheel": [0, a, 0], "turn_key": [0, -a, 0]}) for a in range(5, 90, 20)]
    grid = [(i / 4, j / 4) for i in range(5) for j in range(5)]
    for label, pose in poses:
        pose = cloths({**f.pose, **pose}); shield0 = len(f.parts) - f.weapon_quads; cloud = {}
        for i, (name, pts, uv, tex, _m) in enumerate(f.parts):
            key = "shield" if i >= shield0 else name if name.startswith(("sway", "turn")) else None
            if key: pts, R, pv = posed(name, pts, pose); q = P.V([(pts[0] * (1 - a) + pts[1] * a) * (1 - b) + (pts[3] * (1 - a) + pts[2] * a) * b for a, b in grid if tex[tuple(np.clip((((uv[0] * (1 - a) + uv[1] * a) * (1 - b) + (uv[3] * (1 - a) + uv[2] * a) * b) * .999 + uv.mean(0) * .001)[::-1].astype(int), 0, len(tex) - 1))][3] > 25]).reshape(-1, 3); cloud.setdefault((key, name), []).append((q - pv) @ R.T + pv)
        for limb, c in skin + boxes:
            _, R, pv = posed(limb, np.zeros((1, 3)), pose); e = .15; lo, hi = P.V(c["origin"]) + e, P.V(c["origin"]) + P.V(c["size"]) - e
            for (key, name), qs in cloud.items():
                if name == limb and key != "shield" or key == "turn_key" and limb == "turn_wheel" or key == "turn_wheel" and limb in ("turn_cog", "turn_key") or key == "turn_cog" and limb == "turn_wheel": continue     # own cubes; the stem through its hub; the meshed teeth
                q = ((np.concatenate(qs) - pv) @ R + pv) * 16 * (1, 1, -1)
                if c.get("rotation"): q = (q - c["pivot"]) @ sr.rot(c["rotation"]) + c["pivot"]
                n = int(((q > lo) & (q < hi)).all(1).sum())
                if n and not (key == "shield" and limb == "arm_l"): k = (key, limb, tuple(c["origin"])); bad.setdefault(k, {})[label] = n       # the grip belongs in the hand
    for k, v in bad.items(): print("inside:", k, v)
    print("clear" if not bad else f"{len(bad)} overlaps"); return bad

def effect(path): name = os.path.basename(path)[:-3]; save(P.effect(at(name + ".py"), AFTER), f"effect_{name}.png")

if __name__ == "__main__": globals()[sys.argv[1]](*sys.argv[2:])

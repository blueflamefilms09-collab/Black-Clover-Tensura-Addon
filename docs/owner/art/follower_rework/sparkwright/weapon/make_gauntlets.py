"""The Sparkwright's gauntlets and the spark between them. PREVIEW ONLY.   <python with bpy> make_gauntlets.py   -> gauntlet_r / gauntlet_l (.txt + .png + _glow.png, the mod's mesh format, and .blend) and ../source/after.json
Geometry: scripted in Blender's Python module with the weapon lane's kit (../../weapons/gear_lower_ranks/source/kit.py). Pixels: painted by that kit, not by hand.
Both are modelled on the hanging arm: 2 mesh units = 1 body pixel; y runs down the arm to the fingertips, y = 0 is the end of the bare hand, so the glove closes round the fist by itself.
The palms are turned towards the spark: its place between the hands is worked out from the pose below. It belongs to the right gauntlet and turns as two orbit groups (3 the ball, 4 the cage of lightning)."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [os.path.join(HERE, "..", "..", "weapons", "gear_lower_ranks", "source"), os.path.join(HERE, "..", "..", "_tool")]
import bpy, numpy as np
from mathutils import Matrix, Vector
from kit import Kit, Mat, noise
import preview as P
U = 2.                                                                             # mesh units to a body pixel
POSE = {"arm_r": [84, 0, -2], "arm_l": [43, 0, 8], "leg_r": [-4, 2, 0], "leg_l": [6, 2, 0], "head": [0, 0, 0]}
R_BALL = 6.4
V = lambda *a: np.array(a, float)
M = np.stack([V(0, 0, 1), V(0, -1, 0), V(1, 0, 0)], 1)                                 # preview.py's frame for tilt 180: mesh x -> front, y -> down the arm, z -> their left
COPPER, BRASS, IRON, LEATHER = "2e1610 4e2818 76401f a45f2e d08a4a f6c078", "4a2a14 74461c a56c2a cf9540 f0c26a ffe6a4", "1f1a1e 332b2e 4d4243 6c5f5c 94867e", "21130f 38211a 553526 755038"
cop, bra, iro, lea = Mat(COPPER, "metal", .10, .42), Mat(BRASS, "metal", .08, .40), Mat(IRON, "metal", .08, .45), Mat(LEATHER, "calm", 0, .45)
dark = Mat("26140f 42241a 663a24 905636 c07e50", "metal", .10, .40)                      # the browned copper of the fingers
wool = Mat("a7a0b4 c9c3d2 e4e0ea f7f5fa", "stone", .5, .62)

def pv(l): return V(-5 if l == "arm_r" else 5, 22, 0)
def turn(l): a, b, c = POSE[l]; return P.turn([a, b, c] if l == "arm_r" else [a, -b, -c])
def root(l): return V(-6 if l == "arm_r" else 6, 12, 0)                                 # mesh 0 0 0 on the hanging arm, body pixels, front +z
def world(l, p): return turn(l) @ (root(l) + M @ np.asarray(p, float) / U - pv(l)) + pv(l)
def local(l, w): return M.T @ (turn(l).T @ (np.asarray(w, float) - pv(l)) + pv(l) - root(l)) * U
KNUCKLE = 1.5                                                                      # where the palm's middle is along y
def spark():
    """the middle between both palms"""
    return (world("arm_r", (0, KNUCKLE + 2, 0)) + world("arm_l", (0, KNUCKLE + 2, 0))) / 2

def ring_oct(k, y0, y1, r, mat, name, flare=0): k.lathe([(y0, r), (y1, r + flare)], mat, name, 8)

def plate(k, y0, y1, w0, w1, t0, t1, z, mat, name, M4=None, ch=.55, caps=(False, True)):
    """a tapered armour plate with cut corners: width x thickness at each end"""
    def ring(y, w, t):
        w, t = w / 2, t / 2; c = min(ch, w * .6, t * .6); return [Vector((x, y, z + q)) for x, q in ((-w + c, -t), (w - c, -t), (w, -t + c), (w, t - c), (w - c, t), (-w + c, t), (-w, t - c), (-w, -t + c))]
    k.loft([ring(y0, w0, t0), ring(y1, w1, t1)], mat, name, caps)
    if M4 is not None: p = k.parts[-1]; import bmesh; bmesh.ops.transform(p["bm"], matrix=M4, verts=p["bm"].verts[:]); p["F"], p["at"] = np.array(M4.to_3x3()), np.array(M4.translation)

def finger(k, at, spread, curls, lens, w, name, base=None):
    """three armoured links, each hinged on the last; positive curl bends towards the palm (+z). Returns the fingertip."""
    T = (base or Matrix.Identity(4)) @ Matrix.Translation(at) @ Matrix.Rotation(math.radians(spread), 4, "Z")
    for i, (c, L) in enumerate(zip(curls, lens)):
        T = T @ Matrix.Rotation(math.radians(c), 4, "X"); q = w * (1 - .07 * i); last = i == len(lens) - 1
        plate(k, -.55, .75, q * .78, q * .78, q * .8, q * .8, 0, iro, f"{name}_hinge{i}", T, .3, (False, False))
        plate(k, .45, L - .15, q * 1.06, q * (.62 if last else .9), q * 1.12, q * (.6 if last else .96), -.1, dark if i else cop, f"{name}_link{i}", T)
        T = T @ Matrix.Translation((0, L, 0))
    return T.translation

def bolt(k, a, b, r, mat, name, seed, n=4, wild=1.2, layer=0):
    """one jagged spark from a to b, three-sided, thin ends"""
    g = np.random.default_rng(seed); a, b = V(*a), V(*b); d = (b - a) / np.linalg.norm(b - a); u = np.cross(d, V(.3, .5, .8)); u /= np.linalg.norm(u); v = np.cross(d, u); pts = []
    for i in range(n + 1): s = 0 if i in (0, n) else wild; f = (1 if i % 2 else -1) * g.uniform(.5, 1); pts.append(a + (b - a) * i / n + (u * f + v * g.uniform(-1, 1)) * s)
    k.tube(pts, lambda t: r * (1 - .55 * abs(2 * t - 1)), mat, name, 3, layer=layer)

BLUE = Mat("8fc4ff c8e6ff ffffff", "calm", 0, .6, glow=("6fb0ff", .75)); WHITE = Mat("ffe9b8 fff6dc ffffff", "calm", 0, .7, glow=("ffcf80", .8))
def veins(c):
    """the ball: glowing amber with a net of near-white cracks, darker patches between them"""
    C = V(*c)
    def fn(Q, n):
        d = Q - C; d = d / np.linalg.norm(d, axis=1)[:, None]; a = np.arctan2(d[:, 0], d[:, 2]); h = d[:, 1]
        w = lambda s, f: np.abs(np.sin(a * f + 2.2 * np.sin(h * 3.1 + s) + s)); q = np.minimum(w(.4, 1.5), np.minimum(w(2.1, 1.) + .02, np.abs(h - .45 * np.sin(2 * a + 1))))
        yield np.ones(len(Q), bool), "ffa53c", .5; yield q > .5, "f07c22", .35; yield q < .26, "ffd878", .7; yield q < .13, "fffbe6", .95
    return Mat("c9601c f08a2c ffc45c", "calm", 0, .5, decal=fn)

def gauntlet(limb):
    right = limb == "arm_r"; s = 1 if right else -1; k = Kit("gauntlet_" + limb[-1]); O = local(limb, spark()); deg = math.degrees(math.atan2(O[0], O[2])); a = math.radians(-deg); o = V(O[0] * math.cos(a) + O[2] * math.sin(a), O[1], -O[0] * math.sin(a) + O[2] * math.cos(a))    # the spark, seen from a palm that looks along +z
    # ---- forearm: wool roll, riveted copper barrel between two thick rims, a dark waist at the wrist
    ring_oct(k, -14.6, -12.4, 7.6, wool, "wool"); k.lathe([(-15.4, 6.6), (-14.4, 7.2)], wool, "wool_lip", 8)
    ring_oct(k, -12.7, -10.6, 7.9, bra, "rim_top"); ring_oct(k, -10.8, -4.8, 7.1, cop, "barrel", -.7); ring_oct(k, -5.2, -3.6, 7.0, bra, "rim_low"); ring_oct(k, -3.8, -2.0, 6.3, iro, "waist")
    for i in range(4): t = math.radians(45 + 90 * i); k.box((7.35 * math.cos(t), -11.6, 7.35 * math.sin(t)), (1.3, 1.3, 1.3), iro, f"rivet{i}", (0, -45 - 90 * i, 45))
    # the round port on the outside of the forearm, a dark vent with iron bars, and the strap plate beside it
    port = Mat("120d10 1e1619", "calm", 0, .5, local=True, decal=lambda Q, n: iter([(np.floor(Q[:, 0] + 20) % 2 == 0, "6c5f5c", 0)]))
    k.lathe([(0, 3.1), (1.9, 2.7)], bra, "port", 8, (0, -7.8, -6.1), (-90, 0, 0)); k.lathe([(1.7, 2.0), (2.05, 2.0)], port, "port_bars", 8, (0, -7.8, -6.1), (-90, 0, 0))
    for x in (-1, 1): k.box((x * 6.7, -7.9, 0), (1.3, 5.2, 4.2), bra, f"side{x}", (0, 0, x * -5), .4); k.box((x * 7.4, -7.9, 0), (.7, 1.3, 1.3), iro, f"side_bolt{x}", (45, 0, 0))
    # ---- hand: a deep leather glove round the fist, a copper shell over the back of it in two overlapping plates, knuckle bar
    plate(k, -2.8, 2.4, 10.4, 11.0, 10.2, 9.4, .4, lea, "glove", ch=2.4)
    plate(k, -3.0, .7, 10.6, 11.2, 3.2, 3.2, -4.3, cop, "back1", ch=1.2); plate(k, .1, 3.2, 11.9, 12.0, 3.4, 2.8, -4.1, dark, "back2", ch=1.2); plate(k, 2.4, 4.2, 11.9, 11.9, 5.4, 4.6, -1.8, bra, "knuckles", ch=.9)
    k.box((0, -.9, -6.0), (3.0, 3.0, 1.0), bra, "back_boss", (0, 0, 45), .3)
    # ---- fingers bent round the spark, thumb on the inner side
    tips = []
    for i, (x, sp, L) in enumerate(((4.35, -9, 1.), (1.45, -3, 1.1), (-1.45, 3, 1.05), (-4.35, 9, .9))): tips.append(finger(k, (s * x, 4.1, -.6), s * sp, (12 + 3 * i, 24, 26), (4.6 * L, 3.9 * L, 3.5 * L), 2.55, f"finger{i}"))
    T = Matrix.Translation((s * 5.0, -1.2, 1.6)) @ Matrix.Rotation(math.radians(s * -52), 4, "Z") @ Matrix.Rotation(math.radians(48), 4, "X"); tips.append(finger(k, (0, 0, 0), 0, (0, 14, 12), (3.4, 3.8, 3.4), 2.9, "thumb", T))
    # ---- sparks from three fingertips and the palm to the ball
    for i, (t, seed) in enumerate(((tips[0], 3), (tips[2], 8), (tips[4], 5), ((0, 1.5, 4.3), 11))):
        t = V(*t); d = t - o; d /= np.linalg.norm(d); bolt(k, t, o + d * R_BALL * .93, .42, BLUE, f"arc{i}", seed + 20 * right, 3 if i < 3 else 2, .8, 5)
    k.orbit(5, tuple(o), (0, 1, 0), 0)                                             # they stand still, but as a group of their own ("weapon_turn"), so that a move which parts the hands can take them away together with the ball
    if right:                                                                       # ---- the spark itself
        prof = [(R_BALL * math.sin(math.radians(q)), max(.02, R_BALL * math.cos(math.radians(q)))) for q in (-90, -58, -24, 24, 58, 90)]
        k.lathe(prof, veins(o), "ball", 8, tuple(o), caps=(False, False), layer=3); k.orbit(3, tuple(o), (.25, .9, .35), 2.0)
        g = np.random.default_rng(4)
        for j in range(4):
            e = V(*g.normal(size=3)); e /= np.linalg.norm(e); f = np.cross(e, V(0, 1, .2)); f /= np.linalg.norm(f); a0 = g.uniform(0, 6.28); pts = [o + (e * math.cos(a0 + t) + f * math.sin(a0 + t)) * R_BALL * (1.08 + .14 * (i % 2)) for i, t in enumerate(np.linspace(0, 2.3, 6))]; k.tube(pts, lambda t: .46 * (1 - .5 * abs(2 * t - 1)), WHITE if j % 2 else BLUE, f"cage{j}", 3, layer=4)
        k.orbit(4, tuple(o), (-.5, .8, -.2), -3.5)
    k.turn(deg); return k, deg

def place(name, limb):
    """after.json's numbers that put mesh 0 0 0 exactly on root(limb) through preview.py's own mounting"""
    Q = [(int(v[1]), V(*map(float, v[2:22])).reshape(4, 5)) for v in (l.split() for l in open(os.path.join(HERE, name + ".txt"))) if v and v[0] == "q"]; low = [q for l, q in Q if l < 3]; ys = np.concatenate([q[:, 1] for q in low]); lo, h = ys.min(), ys.max() - ys.min(); grip = .22; length = h / U / 16
    mid = np.concatenate([q[:, [0, 2]] for q in low]); near = mid[np.abs(ys - (lo + grip * h)) < .06 * h]; c = (near.min(0) + near.max(0)) / 2; at = root(limb) + M @ V(c[0], lo + grip * h, c[1]) / U
    return {"hand": limb[-1], "mesh": f"../weapon/{name}.txt", "tex": f"../weapon/{name}.png", "glow": f"../weapon/{name}_glow.png", "length": round(length, 6), "grip": round(grip * length, 6), "tilt": 180, "at": [round(float(x), 5) for x in at]}, len(Q)

if __name__ == "__main__":
    W, total = [], 0
    for limb in ("arm_r", "arm_l"):
        k, deg = gauntlet(limb); bpy.ops.wm.read_factory_settings(use_empty=True)
        for p in k.parts: me = bpy.data.meshes.new(p["name"]); p["bm"].to_mesh(me); bpy.context.scene.collection.objects.link(bpy.data.objects.new(p["name"], me))
        bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, k.id + ".blend"))
        k.build(HERE, (.5, .5, 180, 1 / 16 / U), 0, ("FFFFFF", .12, .55, 1.)); w, n = place(k.id, limb); W.append(w); total += n; print(limb, "palm turned", round(deg), "quads", n, "spark at", spark().round(1))
    name = "../model/sparkwright"; json.dump({"name": "AFTER (proposal): Sparkwright Apprentice with the Spark Gauntlets", "skin": name + ".png", "slim": False, "pose": POSE, "pieces": [{"geo": f"{name}_{q}.geo.json", "tex": f"{name}_{q}.png", "glow": f"{name}_{q}_glow.png"} for q in ("parts", "armour")], "weapons": W}, open(os.path.join(HERE, "..", "source", "after.json"), "w"), indent=1)
    print("both hands", total); assert total <= 1500, total

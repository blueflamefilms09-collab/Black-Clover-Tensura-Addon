"""Djinn weapons from the holder's own eyes, offline: python weapon_eyes.py -- <weapon dir> <out dir> <id> ...      (--fit <weapon dir> <id> ... only prints the numbers)
The same maths as the game: vanilla's resting hand, the item's first-person display entry, the grip on a sword's hilt spot (GripMath), and the armoured arm of DjinnFirstPerson.
FIT is where the 17 custom Djinns' weapons get their hold from (port_weapons.py writes it into the item json and the mesh's `fpgrip` line): the tip stays on the screen, the grip lies in the fist."""
import math, os, sys
import numpy as np
import bpy                                                                       # first: mathutils comes with it
from mathutils import Matrix, Vector

HAND, T0, HILT, S0 = Vector((.56, -.52, -.72)), Vector((1.13, 3.2, 1.13)) / 16, Vector((-.25, -.25, 0)), .68                       # vanilla, as in GripMath
TURN, LIFT, TOP, MOST = (0, -72, 62), .09, .50, .42                              # the item's rotation; how far the fist is up the weapon from the hilt spot, blocks; how high the tip may stand (0.70 = the screen's edge); the largest scale
CUSTOM = "marchosias sitri bifron bael shax buer andrealphus kimaris amdusias decarabia seere andromalius haagenti furcas balam camio murmur".split()
OWN = {"sitri": dict(turn=(0, -64, 56), most=.36), "marchosias": dict(turn=None, most=.62), "shax": dict(most=.34)}
FIST, ARM, ARM_K = Vector((-1.0, 9.0, -.6)) / 16, (14, -62, 74), .6                         # DjinnFirstPerson: where the fingers close (the arm's own frame), how the arm is turned (y, x, then about itself), and its size beside a weapon that is drawn small too


def rot(rx, ry, rz): return Matrix.Rotation(math.radians(rx), 3, "X") @ Matrix.Rotation(math.radians(ry), 3, "Y") @ Matrix.Rotation(math.radians(rz), 3, "Z")


def claw():
    """The gauntlet lies along the forearm, the back of the hand up: the same turn as ARM's, written as an item rotation."""
    y = (rot(0, ARM[0], 0) @ rot(ARM[1], 0, 0) @ Vector((0, 1, 0))).normalized(); back = Vector((-.45, .8, .3)); back = (back - y * back.dot(y)).normalized()
    z = -back; x = y.cross(z); mesh = Matrix((x, y, z)).transposed()             # mesh axes -> camera
    q = mesh @ rot(0, 0, 45); s = max(-1, min(1, q[0][2])); b = math.asin(s)      # the cube's axes: the mesh stands 45 degrees over in it (rotateZ(angle - 90))
    return tuple(round(math.degrees(a), 1) for a in (math.atan2(-q[1][2], q[2][2]), b, math.atan2(-q[0][1], q[0][0])))


def read(path):
    head, P = {}, []
    for ln in open(path):
        t = ln.split()
        if t and t[0] in ("place", "gripxyz"): head[t[0]] = [float(c) for c in t[1:]]
        if t and t[0] in ("q", "qn"): n = 8 if t[0] == "qn" else 5; P += [[float(c) for c in t[2 + k * n:5 + k * n]] for k in range(4)]
    return head, np.array(P)


def cube(place, P):
    ox, oy, ang, sc, ymin = place; a = math.radians(ang); u, v = (P[:, 1] - ymin) * sc, P[:, 0] * sc
    return np.stack([ox + u * math.cos(a) + v * math.sin(a), oy + u * math.sin(a) - v * math.cos(a), .5 + P[:, 2] * sc], 1)


def fit(path, i):
    """(rotation, scale, fpgrip y, camera points of anything): the largest size at which the whole weapon above the hand is seen."""
    head, P = read(path); o = OWN.get(i, {}); turn = o.get("turn", TURN) or claw(); q = rot(*turn); m = np.array(q); g = np.array([head["gripxyz"]]); G = cube(head["place"], g)
    d = q @ Vector((math.cos(math.radians(45)), math.sin(math.radians(45)), 0)); lift = .2 if i == "marchosias" else LIFT; at = HAND + T0 + q @ (HILT * S0) + d * lift
    def cam(P, k): return (cube(head["place"], P) - G) @ (m.T * k) + np.array(at)
    def seen(k): c = cam(P, k); z = -c[:, 2]; return z.min() > .17 and (c[:, 1] / z).max() < o.get("top", TOP) and (c[:, 0] / z).min() > -.45
    k = next((k / 1000 for k in range(int(o.get("most", MOST) * 1000), 200, -4) if seen(k / 1000)), .2)
    return head, turn, k, head["gripxyz"][1] - lift / (k * head["place"][3]), cam, at


OLD_TOP = .58                                                                    # how high the tip of an old look (the Classic Looks add-on) may stand


def top(path, turn, k, held):
    """How high a mesh reaches in the view when the point `held` lies at the hand (its `fpgrip`): 0.70 = the screen's edge."""
    head, P = read(path); q = rot(*turn); c = (cube(head["place"], P) - cube(head["place"], np.array([held]))) @ (np.array(q).T * k) + np.array(HAND + T0 + q @ (HILT * S0))
    return (c[:, 1] / -c[:, 2]).max()


if __name__ == "__main__":
    argv = sys.argv[sys.argv.index("--") + 1:]
    if argv[0] == "--fit":
        for i in argv[2:]: _, turn, k, y, _, at = fit(os.path.join(argv[1], f"djinn_weapon_{i}.txt"), i); print("%-12s turn %s scale %.3f fpgrip %.2f fist %s" % (i, turn, k, y, [round(c, 3) for c in at]))
        sys.exit()
    import stage as s
    src, out = argv[0], argv[1]; sys.argv = ["x", "--", src, out]
    import weapon_look as L
    for i in argv[2:]:
        head, turn, k, _, cam, at = fit(os.path.join(src, f"djinn_weapon_{i}.txt"), i); lay = L.quads(i)[1]
        S = s.reset(1120, 630); S.eevee.taa_render_samples = 12; px = lambda c: np.stack([c[:, 0], -c[:, 1], -c[:, 2]], 1) * 16      # camera space (y up, -z ahead) -> the stage's pixels: half a turn about x
        L.draw(i, lay, lambda P: px(cam(P, k)))
        if i != "marchosias":
            A = Matrix.Diagonal((16, -16, -16, 1)) @ Matrix.Translation(at) @ (rot(0, ARM[0], 0) @ rot(ARM[1], 0, 0) @ rot(0, ARM[2], 0)).to_4x4() @ s.S(ARM_K) @ Matrix.Translation(-FIST) @ s.S(1 / 16)
            tx = os.path.join(s.ASSETS, "textures", "entity", "djinn", i + "_b_armor"); body, glow = s.material("b", bpy.data.images.load(tx + ".png")), s.material("g", bpy.data.images.load(tx + "_glow.png"), additive=True)
            for p in ("vambrace_r", "gauntlet_r"):
                for o in s.load_piece("b_" + i, p, body, glow): s.put(o, A, 1, 1, additive=o.name.endswith("_2"))
            s.put(L.box((-3, -2, -2, 1, 10, 2), s.material("skin", rgb=(.42, .23, .14))), A, 1)
        c = bpy.data.objects.new("cam", bpy.data.cameras.new("cam")); bpy.context.scene.collection.objects.link(c); bpy.context.scene.camera = c
        c.data.sensor_fit = "VERTICAL"; c.data.angle = math.radians(70); c.data.clip_start = .05; c.rotation_euler = (math.pi / 2, 0, 0)      # at the eye, looking along Blender's +y
        S.world.node_tree.nodes["Background"].inputs[0].default_value = (.16, .26, .42, 1)
        S.render.filepath = os.path.join(out, i + os.environ.get("TAG", "_c") + ".png"); bpy.ops.render.render(write_still=True)

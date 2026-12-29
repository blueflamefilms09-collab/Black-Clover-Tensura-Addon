"""The Hearthguard Squire's hearth shield and fire-hammer. PREVIEW ONLY.   <python with bpy> -B make_weapons.py   -> this folder (.blend, .txt, .png, _glow.png)
Geometry: scripted in Blender's Python module (bmesh, boolean modifier) with the weapon lane's kit (../../weapons/gear_lower_ranks/source/kit.py, read, not changed). Pixels: painted by that kit.
2 mesh units = 1 model pixel. The middle of the fist is 0 0 0 in both. y = up along the weapon, +z = the front of the shield, -x = the striking face of the hammer."""
import math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "weapons", "gear_lower_ranks", "source"))
import bpy, bmesh, numpy as np
from kit import Kit, Mat, noise
IRON, PALE, RED = "2a2833 45434f 6a6772 94909a c8c1be", "45434f 6a6772 94909a c8c1be ece4d8", "3a1216 561a1b 772722 93382a a8503a"
LEA, WOOD, COPPER = "1f1314 33201c 4e3227 6b4836 8c674c", "2a1a18 40281f 5a392a 755039 936c4e", "5a2a1c 86452a b56a3c dc9a5c f6cf95"
HOT = ("7a2414", "b8401a", "ee7424", "ffa83c", "ffdc7c", "fff4cc")
calm = lambda ramp, base=.5, decal=None, **k: Mat(ramp, "wood", 0, base, decal=decal, **k)      # flat faces, lit edges, dark joints, no speckle
SY = 7.5; BAR = 9.6; SX = -1.5                                        # the fist: 7.5 above the middle of the shield, 9.6 behind its crown, 1.5 towards the body
class Strip(Mat):
    """a narrow turned band: one tone a face, because an edge line on a band of three texels turns into a staircase"""
    def paint(self, P, n, convex, concave, Q, m): return super().paint(P, n, convex + 9, concave + 9, Q, m)
strip = lambda ramp, base=.5: Strip(ramp, "wood", 0, base)
CROWN = 3.6; zf = lambda x: CROWN - abs(x) * .17                       # the face is folded along the middle, like a real heater shield
mirror = lambda h: h + [(-x, y) for x, y in h[::-1] if x > .01]
RIM = mirror([(0, -23), (6.5, -20.5), (12.5, -13.5), (15.6, -3), (16.2, 10), (13.4, 17), (7, 20.6), (0, 22.6)])
ARCH = mirror([(8.6, -15.6), (8.6, -4.6), (7.0, -.8), (4.0, 1.6), (0, 2.6)])

def inset(P, w):
    """the closed outline moved in by w (mitred)"""
    P = [np.array(p, float) for p in P]; out = []
    for i, p in enumerate(P):
        a, b = p - P[i - 1], P[(i + 1) % len(P)] - p; na, nb = (np.array((-v[1], v[0])) / np.hypot(*v) for v in (a, b)); m = (na + nb) / np.linalg.norm(na + nb); out.append(p + m * w / max(.5, m @ na))
    return out
def band(k, P, w, lo, hi, mat, name, edge=.6, z=zf):
    """an iron strap round a closed outline, w wide (minus = outward), its outer upper edge chamfered"""
    A, B, C = inset(P, 0), inset(P, w * edge / abs(w)), inset(P, w); R = [[(*a, z(a[0]) + lo), (*a, z(a[0]) + hi - edge), (*b, z(b[0]) + hi), (*c, z(c[0]) + hi), (*c, z(c[0]) + lo)] for a, b, c in zip(A, B, C)]; k.loft(R + R[:1], mat, name, (False, False))
def shell(k, P, z0, z1, mat, name, inward):
    """an open box with a back wall; inward = seen from the inside"""
    bm = bmesh.new(); V = [[bm.verts.new((x, y, z)) for x, y in P] for z in (z0, z1)]; n = len(P); back = bm.faces.new(V[0]); [bm.faces.new((V[0][i], V[0][(i + 1) % n], V[1][(i + 1) % n], V[1][i])) for i in range(n)]
    k.add(bm, mat, name); bm.normal_update()
    if (back.normal.z > 0) != inward: bmesh.ops.reverse_faces(bm, faces=bm.faces[:])
def cut(body, hole):
    obs = []
    for b in (body, hole): me = bpy.data.meshes.new("t"); b.to_mesh(me); o = bpy.data.objects.new("t", me); bpy.context.scene.collection.objects.link(o); obs.append(o)
    m = obs[0].modifiers.new("cut", "BOOLEAN"); m.object, m.operation, m.solver = obs[1], "DIFFERENCE", "EXACT"; e = obs[0].evaluated_get(bpy.context.evaluated_depsgraph_get()); bm = bmesh.new(); bm.from_mesh(e.to_mesh())
    bmesh.ops.dissolve_limit(bm, angle_limit=.02, verts=bm.verts[:], edges=bm.edges[:]); return bm
def solid(P, z0, z1, fold=False):
    bm = bmesh.new(); V = [[bm.verts.new((x, y, z + (zf(x) if fold else 0))) for x, y in P] for z in (z0, z1)]; n = len(P); [bm.faces.new((V[0][i], V[0][(i + 1) % n], V[1][(i + 1) % n], V[1][i])) for i in range(n)]
    halves = [[i for i in range(n) if P[i][0] * s > -.01] for s in (1, -1)] if fold else [range(n)]
    for f in V: [bm.faces.new([f[i] for i in h]) for h in halves]
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); return bm
def stud(k, x, y, z, mat, name, s=1.7): k.box((x, y, z + .3), (s, s, 1.2), mat, name, (0, 0, 45))

def flame(k, x, z, y, h, w, lean, name):
    """a tongue of fire in five square rings, thick at the root, bent and pointed"""
    def heat(P, n):
        t = (P[:, 1] - y) / h + (noise(P * [1, .5, 1], 1, 5) - .5) * .12
        for lo, c, s in ((-1, 3, .16), (.30, 2, .20), (.62, 1, .22), (.86, 0, .2)): yield t > lo, HOT[c], s
        yield (t < .34) & (np.abs(P[:, 0] - x) < w * .55), HOT[4], .16
    R = [[(x + lean * o + sx * w * r, y + h * t, z + sz * w * r * .8) for sx, sz in ((-1, -1), (1, -1), (1, 1), (-1, 1))] for t, r, o in ((0, .62, 0), (.25, 1, -.35), (.5, .74, .1), (.78, .40, .9), (1, .06, .7))]; k.loft(R, calm(RED, .5, heat), name, (False, False))

def shield():
    k = Kit("hearth_shield"); ir, pale, dark = calm(IRON, .5), calm(PALE, .46), calm(IRON, .3); lea, cop = calm(LEA), calm(COPPER, .5)
    def enamel(P, n):
        front = n[2] > .5; e = np.min([np.abs(np.abs(P[:, 0]) - 0)], 0); yield front & (e < 1), "561a1b", 0
        q = noise(P, .5, 23); yield front & (q > .95), "93382a", 0
        for r_, c in ((13.4, "93382a"), (11.4, "a8503a")): yield front & (np.hypot(P[:, 0], P[:, 1] + 5) < r_), c, 0                                    # the warm light round the mouth of the fire, in two flat steps
    face = cut(solid(RIM, -1.8, 0, True), solid(ARCH, -9, 9)); k.add(face, Mat(RED, "wood", 0, .42, decal=lambda P, n: [*enamel(P, n)] if n[2] > .3 else [(np.ones(len(P), bool), "33201c" if n[2] < -.3 else "2a2833", 0)]), "face")
    band(k, RIM, 2.9, -2.6, 1.2, strip(IRON, .54), "rim")
    for x, y in ((14.4, 3.5), (13.0, -7.4), (13.7, 12.4), (9.6, 17.4), (3.6, 20.1), (3.2, -20.4)):
        for s in (-1, 1): stud(k, s * x, y, zf(x) + 1.0, pale, f"rivet{x * s}{y}", 1.4)
    # ---- the emblem: an iron flame with three tongues on each side of a spear; plates with thickness, laid on the folded face
    spear = mirror([(0, 3.6), (1.2, 4.6), (1.3, 9.5), (3.6, 12.6), (1.7, 13.4), (1.3, 17), (0, 20.2)]); k.prism(spear, CROWN + .2, .75, pale, "spear", .4)
    def lick(C, w):
        """a tongue of flame: a bent line with a full belly and a point"""
        C = [np.array(c, float) for c in C]; n = len(C) - 1; L, R = [], []
        for c, q, i in zip(C, (1, 1, .85, .6, 0), range(n + 1)): t = C[min(n, i + 1)] - C[max(0, i - 1)]; m = np.array((-t[1], t[0])) / np.hypot(*t) * w * q / 2; L.append(tuple(c + m)); R.append(tuple(c - m))
        return R[:-1] + [tuple(C[-1])] + L[:-1][::-1]
    for i, (C, w, m) in enumerate((([(6.6, 1.0), (10.2, 4.0), (11.0, 8.4), (9.0, 11.6), (11.4, 15.4)], 4.0, strip(IRON, .56)), ([(2.4, 3.4), (5.6, 6.4), (6.2, 10.4), (4.2, 13.8), (6.4, 18.4)], 3.6, strip(COPPER, .52)))):
        for s in (-1, 1): q = [(x * s, y) for x, y in lick(C, w)]; k.prism(q[::s], CROWN + .1 + .3 * i, .6, m, f"flame{i}{s}", .35, rot=(0, s * 9.6, 0))
    # ---- the fireplace: a sunk box of brick, an iron arch with a key stone, a sill, a bed of coals, tongues of fire, a grate with spear points
    def brick(P, n):
        u = P[:, 0] if abs(n[2]) > .5 else P[:, 2]; row = np.floor(P[:, 1] / 3); near = P[:, 1] + (noise(np.stack([np.floor((u + 3 * (row % 2)) / 6), row, row * 0], -1), 1, 9) - .5) * 5
        for lo, c, s in ((-99, "c2521e", .22), (-9.5, "96381c", .12), (-5, "6e2a1c", .05), (-1, "4c1f1b", 0)): yield near > lo, c, s
        yield (P[:, 1] % 3 < 1) | ((u + 3 * (row % 2)) % 6 < 1), "3a1614", 0
    shell(k, inset(ARCH, .15), -3.6, 3.4, calm(RED, .4, brick), "brick", True); shell(k, inset(ARCH, -1.1), -4.6, 1.2, dark, "firebox", False)
    band(k, inset(ARCH, -2.6), 2.8, -.8, 2.0, strip(PALE, .54), "arch", z=lambda x: CROWN - 1.2)
    k.box((0, 3.9, CROWN + 1.1), (4.4, 4.2, 2.8), pale, "key stone", bevel=.4); k.box((0, -16.9, CROWN + .7), (21, 3.2, 4.6), ir, "sill", bevel=.5)
    for x in (-8.9, 8.9): stud(k, x, -16.9, CROWN + 3.1, dark, f"sill nail{x}", 1.8)
    def ember(hot):
        def f(P, n):
            q = noise(P, 1, 31)
            if hot: yield q > -1, HOT[1], .22; yield q > .35, HOT[2], .25; yield q > .8, HOT[3], .25
            else: yield q > .74, HOT[1], .22; yield q > .9, HOT[2], .32
        return f
    coal = "17131a 262029 3a3038 54444a 6e5a5c"
    for i, (x, y, z, s) in enumerate(((-6.4, -13.6, .4, 4.2), (-2.2, -13.8, 1.0, 4.0), (2.4, -13.4, .7, 4.4), (6.6, -13.8, .2, 4.0), (-4.4, -11.2, -1.2, 3.8), (.2, -10.8, -.9, 4.0), (4.8, -11.2, -1.4, 3.8))): k.box((x, y, z), (s, s * .9, s), calm(coal, .5, ember(i in (1, 4, 6))), f"coal{i}", (18 * i % 50 - 20, 37 * i % 60, 31 * i % 50 - 25), jitter=.5, seed=i)
    for i, f in enumerate(((-5.6, -1.6, -11.5, 8.5, 1.5, 1.4), (-1.8, -2.0, -10.8, 11.4, 1.9, -1.2), (2.4, -1.4, -11.4, 9.4, 1.6, 1.6), (6.0, -2.0, -11.8, 7.4, 1.3, -1.2))): flame(k, *f, f"fire{i}")
    for i, (x, top) in enumerate(((-6.4, -3.4), (-3.2, -1.6), (0, -.4), (3.2, -1.6), (6.4, -3.4))):
        k.box((x, (top - 15.6) / 2, 3.2), (1.0, top + 15.6, 1.0), dark, f"bar{i}"); k.shard((x, top + .1, 3.2), 1.35, 2.7, ir, f"point{i}")
    k.box((0, -6.4, 3.1), (17, 1.0, .8), dark, "cross bar")
    # ---- the back: a leather pad, a grip bar on two posts (the fist closes round it) and a strap for the forearm
    g = CROWN - BAR
    k.box((SX, SY, g), (10.4, 2.0, 2.0), lea, "grip")
    for x in (-5.2, 5.2): z1 = zf(SX + x) - 1.8; k.box((SX + x, SY, (g - 1.2 + z1) / 2), (1.6, 2.6, z1 - g + 1.2), ir, f"post{x}"); k.box((SX + x, SY, z1 - .3), (3.6, 5.0, 1.0), ir, f"foot{x}")
    k.box((SX, 16.2, .9), (13, 3.0, .9), lea, "back strap"); k.box((SX + 4.6, 16.2, .3), (2.2, 3.8, .9), cop, "buckle"); k.box((0, -6, -4.9), (3, 17, .7), ir, "back rib"); k.box((0, -10, -5.0), (18.6, 2.2, .7), ir, "back band")
    k.move(0, 0, __import__("mathutils").Matrix.Translation((-SX, -SY, -g))); return k, ("FFFFFF", .07, .55, 1.0)

def hammer():
    k = Kit("hearth_hammer"); ir, pale, dark, cop = calm(IRON, .5), calm(PALE, .46), calm(IRON, .32), calm(COPPER, .5); wrap = calm(LEA, .5, lambda P, n: [((P[:, 1] + 50) % 3 < 1, "1f1314", 0)])
    k.lathe([(-9, 1.6), (30, 1.6)], calm(WOOD, .5), "haft", 6, caps=(False, False)); k.lathe([(-6.5, 1.95), (6.5, 1.95)], wrap, "grip", 6, caps=(False, False))
    for y, r, h in ((-7.4, 2.6, 1.1), (7.4, 2.5, .9), (17, 2.4, .9), (22, 2.4, .9)): k.lathe([(-h, r), (h, r)], ir, f"ring{y}", 6, (0, y, 0))
    k.lathe([(-13, 1.2), (-11.6, 2.7), (-9.4, 2.7), (-8.4, 1.8)], strip(IRON, .56), "pommel", 6); k.lathe([(23.4, 2.1), (25.2, 3.4), (29, 3.4), (31, 5.0)], strip(IRON, .5), "socket", 6, caps=(False, False))
    Y, Z = 38., 7.0
    def ring(x, r): c = r * .72; return [(x, Y + a * r / Z * 7.2, b * r / Z * 6.8) for a, b in [(p / r * Z, q / r * Z) for p, q in ((-r, -c), (-r, c), (-c, r), (c, r), (r, c), (r, -c), (c, -r), (-c, -r))]] and [(x, Y + p * 1.03, q * .97) for p, q in ((-r, -c), (-r, c), (-c, r), (c, r), (r, c), (r, -c), (c, -r), (-c, -r))]
    k.loft([ring(x, r) for x, r in ((-8.2, 6.0), (8.2, 6.0))], calm(IRON, .42), "head", (False, False))                                 # the block, and at both ends a collar and a worn striking face
    for s in (-1, 1): k.loft([ring(s * x, r) for x, r in ((7.6, 7.2), (11.4, 7.2))], ir, f"collar{s}"); k.loft([ring(s * x, r) for x, r in ((11.2, 6.2), (13.0, 6.2), (13.8, 5.2))], pale, f"face{s}")
    # on both sides a brick-red enamel panel with a copper flame of three tongues, like the card
    flame_ = [(-1.6, -4.6), (1.6, -4.6), (4.6, -3.0), (5.4, -.2), (4.4, 3.4), (3.4, .8), (2.2, .4), (1.8, 2.6), (.4, 5.0), (-1.4, 2.2), (-1.9, -.2), (-3.0, .6), (-4.6, 2.6), (-5.4, -.6), (-4.6, -3.0)]
    for z in (-1, 1): k.box((0, Y, z * 5.9), (14.4, 10.2, .7), calm(RED, .5), f"panel{z}"); k.prism(flame_, 0, .55, cop, f"flame{z}", .35, at=(0, Y, z * 6.5)); [stud(k, x, Y + y, z * 7.1 - (.6 if z < 0 else 0), pale, f"nail{x}{y}{z}", 1.5) for x in (-9.5, 9.5) for y in (-3.4, 3.4)]
    k.box((0, Y + 6.8, 0), (8.6, 1.8, 8.6), ir, "top plate", bevel=.4); k.lathe([(-.2, 3.0), (2.8, .5)], pale, "top point", 4, (0, Y + 7.6, 0)); k.box((0, Y - 6.6, 0), (9, 1.8, 9), ir, "under plate", bevel=.4)
    return k, ("FFFFFF", .05, .3, .5)

def loose_grate(f):
    """the bars of the grate become a piece of their own (layer 3 with an orbit that stands still = the group "weapon_turn" of the baked look), so a move can take them away while its own grate swings open"""
    dx, dy, dz = SX, SY, CROWN - BAR; out, n = [], 0
    for l in open(f).read().splitlines():
        v = l.split()
        if v[:2] == ["q", "0"]:
            P = np.array([float(a) for a in v[2:22]]).reshape(4, 5)[:, :3] + (dx, dy, dz); x, y, z = P.T
            if z.min() > 1.7 and z.max() < 4.7 and y.min() > -15.8 and (y.max() < 5.2 and any(np.abs(x - b).max() < 1.5 for b in (-6.4, -3.2, 0, 3.2, 6.4)) and np.ptp(y) > .5 or np.abs(y + 6.4).max() < .8 or z.min() > 2.6 and np.ptp(x) < 1.1): l = "q 3" + l[3:]; n += 1
        out.append(l)
    i = next(i for i, l in enumerate(out) if l.startswith("q ")); assert n >= 40, n
    open(f, "w").write("\n".join(out[:i] + ["orbit 3 0 0 0 0 1 0 0 0 1"] + out[i:]) + "\n"); return n

if __name__ == "__main__":
    total = 0
    for fn in (shield, hammer):
        bpy.ops.wm.read_factory_settings(use_empty=True); k, glow = fn(); [bpy.data.objects.remove(o) for o in list(bpy.data.objects)]
        for p in k.parts: me = bpy.data.meshes.new(p["name"]); p["bm"].to_mesh(me); bpy.context.scene.collection.objects.link(bpy.data.objects.new(p["name"], me))
        bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, k.id + ".blend"), compress=True)
        total += k.build(HERE, (.5, .5, 45, 1 / 32), 0, glow)["quads"]; f = os.path.join(HERE, k.id + ".txt"); L = open(f).read().split("\n", 1); open(f, "w").write("# PREVIEW, not in the mod: geometry scripted in the Blender Python module, skin painted by script (hearthguard/weapon/make_weapons.py)\n" + L[1])
    print("both hands:", total, "quads"); assert total <= 1500
    print("bars:", loose_grate(os.path.join(HERE, "hearth_shield.txt")))

"""Djinn weapons as big pictures, offline: python weapon_look.py -- <weapon dir> <out dir> <id> [id ...]
Left the weapon from its flat side, cutting edge left; right in the player's hand, placed by the same maths as the game (tools/weapon_grip/hold_audit.py) and lit like the game."""
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bpy
import numpy as np
import stage as s
from mathutils import Matrix, Vector
sys.path.insert(0, os.path.join(s.ROOT, "tools", "weapon_grip")); argv, sys.argv = sys.argv[sys.argv.index("--") + 1:], ["x"]
import hold_audit as H

src, out, ids = argv[0], argv[1], argv[2:]; TICK, FILM = 0, int(os.environ.get("FILM", 0))     # FILM=n: n pictures of the turning parts, one every 2 ticks
os.makedirs(out, exist_ok=True)


def quads(i):
    lay, head, orb = {0: [], 2: []}, {}, {}
    for ln in open(os.path.join(src, f"djinn_weapon_{i}.txt")):
        t = ln.split()
        if t and t[0] in ("place", "gripxyz"): head[t[0]] = [float(c) for c in t[1:]]
        if t and t[0] == "orbit": orb[t[1]] = [float(c) for c in t[2:]]
        if t and t[0] in ("q", "qn"):
            n = 8 if t[0] == "qn" else 5; f = [float(c) for c in t[2:]]; q = [f[k * n:k * n + 5] for k in range(4)]
            if t[1] in orb:                                                        # a turning part as it stands at TICK (its glow is drawn with it)
                o = orb[t[1]]; M = Matrix.Translation(o[:3]) @ Matrix.Rotation(np.radians(o[7] + o[6] * TICK), 4, Vector(o[3:6])) @ Matrix.Translation([-c for c in o[:3]]); q = [[*(M @ Vector(v[:3])), *v[3:]] for v in q]; lay[2].append(q)
            lay[0 if t[1] in orb else int(t[1])].append(q)
    return head, lay


def draw(i, lay, fn):
    img = lambda n: bpy.data.images.load(os.path.join(src, f"djinn_weapon_{i}{n}.png"))
    for l, m in ((0, s.material("wb", img(""))), (2, s.material("wg", img("_glow"), additive=True, strength=.45))):
        if not lay[l]: continue
        P = fn(np.array([[v[:3] for v in q] for q in lay[l]]).reshape(-1, 3)).reshape(-1, 4, 3)
        o = s.quad_object("w", [[(*p, v[3] / 128, v[4] / 128) for p, v in zip(pq, q)] for pq, q in zip(P, lay[l])], m); s.put(o, Matrix(), 1, additive=l == 2)


def hold(i, head, arm):
    """mesh points -> model space of the player, as ItemInHandLayer does it."""
    d = H.base_json("djinn_weapon_" + i)["display"]["thirdperson_righthand"]; disp = ([0, -90, 135] if i == "marchosias" else d["rotation"], d["translation"], d["scale"][0]); g = np.array([head["gripxyz"]])
    r, t, sc = H.entry(disp, False)
    def fn(P):
        c = (H.to_cube(head["place"], P) - H.to_cube(head["place"], g)) @ (sc * r.T)      # the grip point lies in the hand's origin
        c = c + (.0625, .125, -.625)
        q = np.stack([-c[:, 0], -c[:, 2], -c[:, 1]], 1) * 16                               # Rx(-90) Ry(180)
        return np.array([tuple(arm @ Vector(p)) for p in q])
    return fn


def box(b, mat):
    (x0, y0, z0, x1, y1, z1) = b
    P = lambda *i: [((x0, x1)[i[k]], (y0, y1)[i[k + 1]], (z0, z1)[i[k + 2]], 0, 0) for k in range(0, 12, 3)]
    return s.quad_object("box", [P(0,0,0, 1,0,0, 1,1,0, 0,1,0), P(1,0,1, 0,0,1, 0,1,1, 1,1,1), P(0,0,1, 0,0,0, 0,1,0, 0,1,1), P(1,0,0, 1,0,1, 1,1,1, 1,1,0), P(0,0,1, 1,0,1, 1,0,0, 0,0,0), P(0,1,0, 1,1,0, 1,1,1, 0,1,1)], mat)


for i in ids:
    if FILM:
        part = os.environ.get("PART", "0/1").split("/")
        for k in range(int(part[0]), FILM, int(part[1])):
            TICK = k * 2; head, lay = quads(i); P = np.array([v[1] for q in lay[0] for v in q]); top = P.max(); sc = s.reset(560, 720); sc.eevee.taa_render_samples = 8
            draw(i, lay, lambda p: np.stack([p[:, 0], -(p[:, 1] - (top - 15)), -p[:, 2]], 1)); s.camera(196, 12, 0, 70, 50)
            sc.render.filepath = os.path.join(out, "%s_f%03d.png" % (i, k)); bpy.ops.render.render(write_still=True)
        continue
    head, lay = quads(i)
    # ---- the weapon alone, from its flat side
    sc = s.reset(560, 1150); sc.eevee.taa_render_samples = 12
    P = np.array([[v[:3] for v in q] for q in lay[0]]).reshape(-1, 3); lo, hi = P.min(0), P.max(0); c = (lo + hi) / 2
    f = -1 if i == "marchosias" else 1                                    # a gauntlet shows the back of its hand
    draw(i, lay, lambda p: np.stack([f * (p[:, 0] - c[0]), -(p[:, 1] - c[1]), -f * p[:, 2]], 1))                 # seen with -x on the left
    cam = s.camera(200, 0, 0, -12, 60); cam.data.type = "ORTHO"; cam.data.ortho_scale = max(hi[1] - lo[1], (hi[0] - lo[0]) * 1150 / 560) * 1.06
    sc.render.filepath = os.path.join(out, i + "_a.png"); bpy.ops.render.render(write_still=True)
    # ---- in the hand
    sc = s.reset(1000, 1150); sc.eevee.taa_render_samples = 12
    skin, hair, cloth, eye = (s.material(n, rgb=c) for n, c in (("skin", (.42, .23, .14)), ("hair", (.09, .06, .05)), ("cloth", (.10, .11, .16)), ("eye", (.03, .05, .12))))
    arm = s.T(*s.PIVOT["armR"]) @ s.R("Z", 4) @ s.R("X", -58)
    pose = {k: s.pose(k, 0) for k in s.LIMBS}; pose["armR"] = arm
    for k, b in s.LIMBS.items(): s.put(box(b, skin if k in ("head", "armR", "armL") else cloth), pose[k], 1)
    s.put(box((-4.2, -8.2, -4.2, 4.2, -6, 4.2), hair), pose["head"], 1); s.put(box((-4.2, -8.2, 0, 4.2, -1, 4.2), hair), pose["head"], 1)
    for x in (-3, 1): s.put(box((x, -4.2, -4.1, x + 2, -3.1, -4), eye), pose["head"], 1)
    draw(i, lay, hold(i, head, arm))
    cam = s.camera(150, 14, -3, 62, 62); cam.data.shift_x, cam.data.shift_y = .2, .1
    sc.render.filepath = os.path.join(out, i + "_b.png"); bpy.ops.render.render(write_still=True)

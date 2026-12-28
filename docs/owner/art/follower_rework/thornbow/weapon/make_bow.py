"""The Thornbow Scout's bow, "Briarheart" (PREVIEW, nothing goes into src/). Modelled in Blender 5.3 as a Python module:  <python with bpy, numpy, pillow> -B make_bow.py
Mesh helpers, one flat pixel chart per face, string, arrow and the export are those of ../../_archers/make_bows.py (read, not changed); the branch, vine, thorns, leaves and blossoms are new.
Mesh space: y along the bow, +x = towards the foe, the string is on -x; 0 0 0 = middle of the grip = middle of the fist = line of the arrow.
Output: briarheart.txt (strung), _nock (arrow on the string), _pull1.._pull3, _full (the same as _pull3; the mod's baker asks for _nock and _full), .png, _glow.png, .blend, .glb"""
import importlib.util, math, os, shutil, sys
sys.dont_write_bytecode = True
import bpy  # first: it brings mathutils
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); s_ = importlib.util.spec_from_file_location("make_bows", os.path.join(HERE, "..", "..", "_archers", "make_bows.py")); M = importlib.util.module_from_spec(s_); s_.loader.exec_module(M)
bl, np, K, material, tag, noise, grade, box, leaf = M.bl, M.np, M.K, M.material, M.tag, M.noise, M.grade, M.box, M.leaf
K["AURA"]["frost_"] = (120, 184, 255); M.NOCK = 31.6
bl_smooth = lambda x: max(0., min(1., x)) ** 2 * (3 - 2 * max(0., min(1., x)))

def briarheart():
    def bark_chart(c, r):                                                              # long fibres that follow the branch, a light ridge on the back, dark belly
        P = c["P"]; f = noise(P * [1, .22, 1], 1.0, 4); i = np.where(f > .80, 1, np.where(f < .22, -1, 0)) + np.where(noise(P * [.7, .5, .7], 2, 8) > .86, -1, 0)
        base = 2 + (c["n"].x > .5) - (c["n"].x < -.5); return r[np.clip(base + i, 0, 4)], np.zeros(f.shape)
    bark = material("bark", ("1d1519", "33262a", "4e3c3e", "6d5753", "94806f"), chart=bark_chart)
    vine = material("vine", ("2c1618", "4c2726", "713e35", "9a604c", "c08f70"), lambda P, n, d, s: .9 * (noise(P * [1, .4, 1], 1, 2) > .7), edge=.3, grain=.6)
    thorn_m = material("thorn", ("3a1f20", "6e3d35", "b07c64", "ecd6bc"), chart=M.ramp_chart((.24, .52, .80)))
    def rust(c, r):
        t = c["tt"]; i = np.where(t < .2, 1, np.where(t < .65, 2, 3)); w = t.shape[1]
        if w > 2: i[:, 0] = np.minimum(4, i[:, 0] + 1); i = np.where((np.arange(t.shape[0])[:, None] + np.arange(w)) % 4 == 0, np.maximum(0, i - 1), i)
        return r[i], np.zeros(t.shape)
    red = material("leaf", ("5a171b", "842720", "ac3d2c", "cf5f3e", "ec9163"), chart=rust)
    white = material("petal", ("d88f9c", "f0cfd0", "faefec", "ffffff"), chart=M.ramp_chart((.22, .42, .7))); heart = material("heart", ("a83e58", "e8a04c", "ffd98a"), edge=1.2)
    wrap = material("wrap", ("22161a", "3a2628", "553a38", "74524a", "b9c4d2"), lambda P, n, d, s: np.where((np.floor(P[..., 1] + P[..., 2] + 20) % 5) < 1, 1.6, -.3), edge=0, grain=.5)
    silver = M.metal("silver", ("59637a", "8996ab", "b9c4d2", "e2eaf2", "ffffff")); lit = material("lit", ("7fb6f6", "a9d2ff", "d4eaff", "ffffff", "ffffff"), lambda P, n, d, s: .8 * (d > .9), glow=.55, edge=0)
    ice = material("ice", ("5a9be8", "94c8ff", "cfe8ff", "ffffff"), glow=.6); quill = material("quill", ("5f7fb4", "93b4de", "c6dcf4", "f2f8ff"), chart=M.ramp_chart((.2, .5, .8), glow=.12)); shaft = material("shaft", ("4a3a3c", "7c6a66", "a8968a", "cfc0ae"), lambda P, n, d, s: .7 * (n[1] > .5))

    def thorn(at, d, L, w, bend=.18, role="limb"):
        """a hooked thorn: broad at the foot, bent, needle-sharp"""
        d = Vector(d).normalized(); up_ = Vector((0, 0, 1)) if abs(d.z) < .7 else Vector((0, 1, 0)); a = d.cross(up_).normalized(); b = d.cross(a); at = Vector(at); R = lambda c, q: [c + a * q, c + b * q, c - a * q, c - b * q]
        return tag(grade(bl.loft("thorn", [R(at - d * .8, w), R(at + d * L * .45 + a * L * bend * .25, w * .52), R(at + d * L + a * L * bend, .05)], thorn_m, caps=(False, False), part="thorn"), lambda p: min(1, max(0, (p - at).dot(d) / L))), tuple(d), role)
    def frond(at, d, L, W, tilt=0., m=red, part="leaf"):
        """one bramble leaf: a folded blade with a raised rib"""
        o = leaf(part, L, W, m, part, rows=((0, .25), (.38, 1.0)), ridge=.16, thick=.10, curl=.10); d = Vector(d).normalized(); bl.move(o, rot=(0, tilt, 0)); q = Vector((0, 1, 0)).rotation_difference(d).to_matrix().to_4x4(); o.data.transform(q); o.data.update(); bl.move(o, tuple(at)); return tag(o, tuple(d), "limb")
    def blossom(at, d, r):
        """a wild rose: five round white petals round a gold heart, open towards d"""
        d = Vector(d).normalized(); q = Vector((0, 0, 1)).rotation_difference(d).to_matrix().to_4x4()
        for k in range(5):
            o = leaf("blossom", r, r * .98, white, "blossom", notch=True, rows=((.10, .40), (.60, 1.0)), ridge=.10, thick=.12, curl=.16); bl.move(o, (0, 0, .5), (0, 0, 72 * k)); o.data.transform(q); o.data.update(); bl.move(o, tuple(at)); tag(o, tuple(d.orthogonal()), "limb")
        o = box("heart", (0, 0, 1.0), (r * .42, r * .42, 1.3), heart, rot=(0, 0, 45)); o.data.transform(q); o.data.update(); bl.move(o, tuple(at)); tag(o, tuple(d.orthogonal()), "limb")

    # one even recurve: every piece is built for the upper limb, the lower one is its mirror image about the grip. The limb passes through the end of the string (-8, NOCK) and curls away from the archer behind it
    PATH = [(0, 6.8, 0), (1.9, 10.4, 0), (4.1, 15.0, 0), (4.3, 20.0, 0), (1.5, 25.0, 0), (-3.9, 29.0, 0), (-8.2, 32.0, 0), (-9.7, 35.4, 0), (-8.2, 38.4, 0), (-5.2, 40.0, 0)]
    for s in (1, -1):
        was = set(bpy.data.objects)
        path = bl.smooth_path(PATH, 2); n = len(path) - 1; size = lambda t: 5.2 - 3.7 * t ** .85; knot = lambda t: size(t) * (1 + .09 * math.sin(t * 26 + 1))
        hexa = [(.5, 0), (.27, .48), (-.27, .48), (-.5, 0), (-.27, -.48), (.27, -.48)]; b = bl.sweep("limb", path, hexa, bark, scale=lambda t: (knot(t), knot(t) * .86), part="limb"); K["CURVE"][b.name] = path; tag(b, (0, 1, 0), "limb")
        def at(t): i = min(n - 1, int(t * n)); p = path[i].lerp(path[i + 1], t * n - i); d = (path[min(n, i + 2)] - path[max(0, i - 1)]).normalized(); q = Vector((0, 0, 1)).cross(d).normalized(); return p, d, q * (-1 if q.x < 0 else 1)            # point, direction, the side that looks at the foe
        def ring(t, a): p, d, q = at(t); r = size(t) * .5; return p + (q * math.cos(a) + Vector((0, 0, 1)) * math.sin(a)) * r, (q * math.cos(a) + Vector((0, 0, 1)) * math.sin(a))
        # one younger cane lies along the back of the limb and crosses it once
        v = [ring(t, math.radians(-62 + 300 * bl_smooth((t - .06) / .72))) for t in (.03 + .80 * i / 14 for i in range(15))]; ob = bl.sweep("vine", [p + o * .42 for p, o in v], M.rect(1, 1), vine, scale=lambda t: (1.75 - .85 * t, 1.75 - .85 * t), part="vine"); K["CURVE"][ob.name] = path; tag(ob, (0, 1, 0), "limb")
        for t, a, L in ((.13, 8, 4.8), (.27, -14, 6.0), (.45, 12, 5.6), (.60, -10, 4.8), (.36, 184, 3.6), (.71, 12, 3.8), (.88, 182, 3.2)):
            p, o = ring(t, math.radians(a)); d = at(t)[1]; thorn(p - o * .3, o + d * .42, L, 1.25 - .5 * t, .2)
        thorn(path[-1], path[-1] - path[-2], 3.2, .72, .3)
        # one wild rose on each side of the limb where it is widest, with two leaves under it, and a small one at the end of the string
        for z in (1, -1): p, o = ring(.335, math.radians(66 * z)); blossom(p + o * .5, (o.x, .05, o.z), 4.3)
        for t, a, L, lean in ((.25, 40, 6.4, -.5), (.42, -40, 6.4, .8), (.62, 74, 5.2, .8), (.93, -30, 4.4, .7)): p, o = ring(t, math.radians(a)); frond(p, o + at(t)[1] * lean, L, L * .54, 40 * math.cos(math.radians(a)))
        p, o = ring(.755, math.radians(84)); blossom(p + o * .4, o, 2.7)
        box("nock", (M.STRING + .1, M.NOCK, 0), (3.0, 1.4, 3.0), silver, rot=(0, 0, -36), role="limb")
        box("cuff", (.2, 7.2, 0), (5.2, 1.1, 5.0), silver)
        if s < 0:
            for o in set(bpy.data.objects) - was: role = o["role"] if "role" in o else "limb"; o.name in K["CURVE"] and K["CURVE"].update({o.name: [Vector((q[0], -q[1], q[2])) for q in path]}); M.up(o, -1, role)
    tag(bl.sweep("grip", [Vector((0, y, 0)) for y in (-7.4, 0, 7.4)], M.octa(4.2, 4.2, .28), wrap, part="grip"))
    M.string_and_arrow(lit, ice, quill, "frost_", shaft)
    cfg = M.done("FFFFFF 0.03 0.25 0.45", 2.1); cfg["stages"] = {n: M.pull(f, tip=M.NOCK) for n, f in (("_nock", 0.), ("_pull1", .4), ("_pull2", .75), ("_pull3", 1.), ("_full", 1.))}; return cfg

if __name__ == "__main__":
    W = "briarheart"; K["DESIGNS"][W] = briarheart; K["build"](W)
    for d in ("mesh", "model"):
        for f in os.listdir(os.path.join(M.TMP, d)):
            p = os.path.join(M.TMP, d, f)
            if f.endswith(".txt"): t = open(p).read().replace("_archers/make_bows.py", "thornbow/weapon/make_bow.py"); open(p, "w").write(t)
            shutil.copy(p, HERE)
    shutil.rmtree(M.TMP)

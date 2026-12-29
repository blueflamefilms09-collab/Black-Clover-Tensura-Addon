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
K["AURA"]["frost_"] = (120, 184, 255); M.NOCK = 28.0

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

    # the branch: grown, not turned, so its two limbs differ; both pass through the string's ends (-8, +-28)
    UP = [(0, 7.0, 0), (1.0, 10.2, .3), (5.4, 14.4, .7), (5.6, 19.2, -.3), (1.6, 23.0, -.6), (-4.2, 25.9, 0), (-8.0, 28.4, 0), (-9.2, 32.2, .4), (-6.8, 35.6, .3)]
    LOW = [(0, -7.0, 0), (1.4, -10.0, -.3), (5.4, -14.2, -.5), (3.6, -18.8, .5), (2.2, -22.6, .6), (-3.4, -25.6, 0), (-8.0, -28.2, 0), (-10.6, -31.6, -.3), (-10.4, -35.6, 0)]
    for s, pts in ((1, UP), (-1, LOW)):
        path = bl.smooth_path(pts, 2); n = len(path) - 1; size = lambda t: 4.7 - 3.3 * t ** .9; knot = lambda t: size(t) * (1 + .10 * math.sin(t * 23 + s))
        hexa = [(.5, 0), (.27, .48), (-.27, .48), (-.5, 0), (-.27, -.48), (.27, -.48)]; b = bl.sweep("limb", path, hexa, bark, scale=lambda t: (knot(t), knot(t) * .92), part="limb", twist=lambda t: .7 * t * s); K["CURVE"][b.name] = path; tag(b, (0, 1, 0), "limb")
        def at(t): i = min(n - 1, int(t * n)); p = path[i].lerp(path[i + 1], t * n - i); d = (path[min(n, i + 2)] - path[max(0, i - 1)]).normalized(); q = Vector((0, 0, 1)).cross(d).normalized(); return p, d, q * (-1 if q.x < 0 else 1)            # point, direction, the side that looks at the foe
        def ring(t, a): p, d, q = at(t); r = size(t) * .5; return p + (q * math.cos(a) + Vector((0, 0, 1)) * math.sin(a)) * r, (q * math.cos(a) + Vector((0, 0, 1)) * math.sin(a))
        turns = 2.4; v = [ring(t, math.tau * turns * t * s + (.4 if s > 0 else 2.2)) for t in (.05 + .87 * i / 20 for i in range(21))]; vp = [p + o * .45 for p, o in v]; ob = bl.sweep("vine", vp, M.rect(1, 1), vine, scale=lambda t: (1.75 - .75 * t, 1.75 - .75 * t), part="vine"); K["CURVE"][ob.name] = path; tag(ob, (0, 1, 0), "limb")
        for t, a, L in ((.19, 0, 5.6), (.30, 165, 4.6), (.37, 15, 6.4), (.50, 200, 4.8), (.62, -10, 5.4), (.83, 185, 3.8), (.91, -10, 3.6)) if s > 0 else ((.16, 170, 4.6), (.33, 160, 5.2), (.45, -10, 6.2), (.58, 15, 6.0), (.70, 190, 4.6), (.88, 170, 4.0), (.93, 20, 3.8)):
            p, o = ring(t, math.radians(a)); d = at(t)[1]; thorn(p - o * .3, o + d * .28, L, 1.15 - .45 * t, .2 * s)
        thorn(path[-1], path[-1] - path[-2], 3.6, .75, .3)
        # one loose shoot springs off the back of each limb, arches towards the foe and carries leaves and a rose
        a0, a1 = (.36, .66) if s > 0 else (.10, .42); p0, p1 = at(a0), at(a1); mid = (p0[0] + p1[0]) / 2 + (p0[2] + p1[2]).normalized() * 6.2; shoot = bl.smooth_path([p0[0], p0[0].lerp(mid, .62) + Vector((0, 0, .8)), mid, p1[0].lerp(mid, .55) - Vector((0, 0, .6)), p1[0]], 2)
        tag(bl.sweep("shoot", shoot, M.rect(1, 1), vine, scale=lambda t: (1.35 - .3 * t, 1.35 - .3 * t), part="vine"), (0, 1, 0), "limb")
        q = p0[2]; blossom(mid + Vector((.3, 0, 1.1)), (.35, .12 * s, 1), 3.5); blossom(mid + Vector((.2, -.4 * s, -1.1)), (.45, .1, -1), 3.2)
        for f, d, L in ((4, (.55, .8 * s, 0), 7.0), (6, (.9, -.5 * s, 0), 7.0)): frond(shoot[f - 1], d, L, L * .56)      # flat between the two blossoms, only the tips look out
        for t, a, L in ((.25, 65, 6.6), (.56, 240, 6.0), (.72, 250, 5.4), (.97, 30, 5.2)) if s > 0 else ((.50, 60, 6.0), (.60, 110, 6.0), (.84, 240, 5.4)):
            p, o = ring(t, math.radians(a)); frond(p, o + at(t)[1] * .55, L, L * .56, 40 * math.cos(a))
        t, a = (.80, 75) if s > 0 else (.66, 285); p, o = ring(t, math.radians(a)); blossom(p + o * .4, o, 2.9)
        box("nock", (M.STRING + .1, M.NOCK * s, 0), (3.2, 1.3, 3.2), silver, rot=(0, 0, -30 * s), role="limb")
        box("cuff", (.3, 7.5 * s, 0), (4.9, 1.0, 4.9), silver)
    tag(bl.sweep("grip", [Vector((0, y, 0)) for y in (-7.4, 0, 7.4)], M.octa(4.2, 4.2, .28), wrap, part="grip"))
    M.string_and_arrow(lit, ice, quill, "frost_", shaft)
    cfg = M.done("FFFFFF 0.03 0.25 0.45", 1.6); cfg["stages"] = {"_nock": M.pull(0.), "_pull1": M.pull(.4), "_pull2": M.pull(.75), "_pull3": M.pull(1.), "_full": M.pull(1.)}; return cfg

if __name__ == "__main__":
    W = "briarheart"; K["DESIGNS"][W] = briarheart; K["build"](W)
    for d in ("mesh", "model"):
        for f in os.listdir(os.path.join(M.TMP, d)):
            p = os.path.join(M.TMP, d, f)
            if f.endswith(".txt"): t = open(p).read().replace("_archers/make_bows.py", "thornbow/weapon/make_bow.py"); open(p, "w").write(t)
            shutil.copy(p, HERE)
    shutil.rmtree(M.TMP)

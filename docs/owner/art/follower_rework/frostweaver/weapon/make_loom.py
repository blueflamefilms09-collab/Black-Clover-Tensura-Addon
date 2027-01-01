"""The Frostweaver's loom: a big snowflake with frost threads to the fingers of both hands (PREVIEW, nothing goes into src/). Modelled in Blender 5.3 as a Python module:  python -B make_loom.py  (interpreter with bpy, numpy, pillow)
Mesh helpers, flat pixel charts and export are those of ../../weapons/veilbow_brokenbond/src_tools/build.py (read, not changed); the loom itself is new.
Mesh space: the flake lies in the xy plane, its middle at 0 0 0, +z = away from the follower. Output: snowflake_loom.txt, .png, _glow.png, .blend"""
import math, os, shutil, sys, tempfile
sys.dont_write_bytecode = True
import bpy  # first: it brings mathutils
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.abspath(os.path.join(HERE, "..", "..", "weapons", "veilbow_brokenbond", "src_tools", "build.py")); sys.path.insert(0, os.path.join(HERE, "..", "source"))
from hold import finger
code = open(SRC, encoding="utf8").read()
for a, b in (('{"veilbow": veilbow, "brokenbond": brokenbond}[wid]()', "DESIGNS[wid]()"), ("docs/owner/art/follower_rework/weapons/veilbow_brokenbond/src_tools/build.py", "docs/owner/art/follower_rework/frostweaver/weapon/make_loom.py")): assert a in code; code = code.replace(a, b)
K = {"__name__": "kit", "__file__": SRC, "DESIGNS": {}}; exec(compile(code, SRC, "exec"), K); TMP = K["OUT"] = tempfile.mkdtemp(dir=os.environ.get("TMPDIR")); K["BUDGET"] = 1500
bl, np, material, tag, rect, halo, ORBITS = (K[n] for n in ("bl", "np", "material", "tag", "rect", "halo", "ORBITS"))
K["AURA"]["violet"] = (150, 110, 255)

def loom():
    # cut ice: every facet one clean tone, violet in the shade, white where it faces up or outward; the ridge line stays bright
    def facet(c, r):
        n, t = c["n"], c["d"]; i = np.full(t.shape, 2 + (n.y + .5 * n.x > .12) - (n.y + .5 * n.x < -.35)); i = i + (np.arange(c["h"])[:, None] < .3 * c["h"]) * (c["h"] > 3); return r[np.clip(i, 0, 4)], np.zeros(t.shape)
    ice = material("ice", ("6a5fd8", "8f9ff2", "b4d4ff", "dcf0ff", "ffffff"), chart=facet)
    lit = material("lit", ("6a5fd8", "8f9ff2", "b4d4ff", "dcf0ff", "ffffff"), chart=lambda c, r: (facet(c, r)[0], np.full(c["d"].shape, .22)))
    deep = material("deep", ("4a30b0", "6b4cd8", "9274f0", "bba6ff", "e6dcff"), chart=facet)
    core = material("core", ("cdbcff", "efe8ff", "ffffff"), chart=lambda c, r: (r[np.clip((c["d"] > .6).astype(int) + 1, 0, 2)], np.full(c["d"].shape, .8)))
    thread = material("thread", ("b9aef8", "e2e4ff", "ffffff"), chart=lambda c, r: (r[np.where(np.arange(c["h"])[:, None] % 6 == 0, 2, 1) * np.ones((1, c["w"]), int)], np.full(c["d"].shape, .35)))
    def shard(name, m, a, z, L, w, th, r0=0., root=.35, belly=.45, part=None, **kw):
        """a cut crystal that grows from distance r0 outward, turned a degrees from straight up; it is widest at `belly` and ends in a point"""
        S = [bl.ring(r0 + L * y, bl.lozenge(w / 2 * k, th / 2 * k)) for y, k in ((0, root), (belly, 1.), (1., .04))]; o = bl.loft(name, S, m, caps=(False, False), part=part or name); bl.move(o, (0, 0, z), (0, 0, -a)); return tag(o, (math.sin(math.radians(a)), math.cos(math.radians(a)), 0), **kw)
    at = lambda a, r: Vector((math.sin(math.radians(a)) * r, math.cos(math.radians(a)) * r, 0))
    for k in range(6):
        a = 60 * k; d = at(a, 1)
        shard("ray", ice, a, 0, 23, 3.3, 3.0, 5, .9, .3); shard("tip", lit, a, 0, 14 if k % 3 else 17, 7.6, 3.8, 20, .15, .36)      # a long ray and a big spear crystal at its end: the upright pair is longer, as on the card
        for r, L, w in ((12.5, 9.5, 2.7), (18.5, 7.5, 2.4)):                                                                # two pairs of side needles, like the branches of a real snowflake
            for s in (1, -1): b = shard("branch", ice, 0, 0, L, w, 1.9, 0, .55, .5); bl.move(b, rot=(0, 0, -(a + 58 * s))); tag(bl.move(b, d * r), at(a + 58 * s, 1))
        shard("petal", deep, a + 30, 0, 12.5, 5.4, 2.8, 2.5, .3, .5)                                                              # the inner star between the rays
        for z in (1.9, -1.9): shard("star", core if k % 2 else ice, a, z, 8.2, 3.4, 1.4, .6, .5, .4, orbit=3 if z > 0 else 4)          # two small stars, one on each face, that turn slowly against each other
        # the weaving: two rounds of thread hung from ray to ray, sagging towards the middle
        for r, sag in ((15.5, 2.0), (27., 5.0)):
            p, q = at(a, r), at(a + 60, r); m = (p + q) / 2; m = m * (1 - sag / m.length); tag(bl.sweep("web", [p, (p + m) / 2 * .985, m, (q + m) / 2 * .985, q], rect(.62, .62), thread, part="web", caps=(False, False)), (q - p).normalized())
    ORBITS.append((3, (0, 0, 0), (0, 0, 1), .5, 0.)); ORBITS.append((4, (0, 0, 0), (0, 0, 1), -.5, 0.))
    tag(bl.loft("heart", [bl.ring(y, bl.circle(r, 6)) for y, r in ((-4.4, .1), (0, 3.2), (4.4, .1))], core, part="heart")); bl.move(bpy.data.objects["heart"], rot=(90, 0, 0))
    halo("heart_halo", (0, 0, 0), 15, "violet", .42, planes="z"); halo("heart_glow", (0, 0, 0), 7, "frost", .5, planes="zx")
    # eight threads: one from every finger of the two hands, each to its own knot on the flake
    for hand, goals in (("r", ((-60, 32), (-60, 22), (0, 26), (0, 33))), ("l", ((180, 24), (120, 23), (120, 32), (60, 31)))):
        for i, (a, r) in enumerate(goals):
            p = Vector(finger(hand, i)); q = at(a, r); side = Vector((0, 0, 1)).cross(q - p).normalized(); bend = 1.1 * (i - 1.5) * (1 if hand == "r" else -1)
            m = (p + q) / 2 + side * bend + Vector((0, 0, 1.5)); path = bl.smooth_path([p, m, q], 3); tag(bl.sweep("thread", path, rect(.55, .55), thread, part="thread", caps=(False, False)), (q - p).normalized())
    return dict(height=1.1, place="0.92426 0.92426 225.000", gripxyz=(0., 0., 0.), glow="FFFFFF 0.10 0.50 0.80", stages={}, grip=.5)

if __name__ == "__main__":
    W = "snowflake_loom"; K["DESIGNS"][W] = loom; K["build"](W)
    for d, ends in (("mesh", (".txt", ".png")), ("model", (".blend",))):
        for f in os.listdir(os.path.join(TMP, d)):
            if f.endswith(ends): shutil.copy(os.path.join(TMP, d, f), HERE)
    shutil.rmtree(TMP)

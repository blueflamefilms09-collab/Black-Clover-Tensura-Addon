"""Fathomtooth, the Abyss Harpooner's harpoon (PREVIEW, nothing goes into src/). Modelled in Blender 5.3 as a Python module: python -B make_harpoon.py  (interpreter with bpy, numpy, pillow)
The mesh helpers, the flat pixel charts and the export are the ones of ../../weapons/veilbow_brokenbond/src_tools/build.py (read, not changed); the harpoon itself is new.
Mesh space: y along the shaft, +y = the point, the fist is at 0 0 0. Behind the head sits a brass reel cage with the chain wound on it. _pull1..3 = the shaft is drawn back through the cage before the shot.
Output: abyss_harpoon.txt, _pull1..3.txt, .png, _glow.png, .blend, .glb"""
import math, os, shutil, sys, tempfile
sys.dont_write_bytecode = True
import bpy  # first: it brings mathutils
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.abspath(os.path.join(HERE, "..", "..", "weapons", "veilbow_brokenbond", "src_tools", "build.py")); W = "abyss_harpoon"
code = open(SRC, encoding="utf8").read()
for a, b in (('{"veilbow": veilbow, "brokenbond": brokenbond}[wid]()', "DESIGNS[wid]()"), ("docs/owner/art/follower_rework/weapons/veilbow_brokenbond/src_tools/build.py", "docs/owner/art/follower_rework/abyss_harpooner/weapon/make_harpoon.py")): assert a in code; code = code.replace(a, b)
K = {"__name__": "kit", "__file__": SRC, "DESIGNS": {}}; exec(compile(code, SRC, "exec"), K); TMP = K["OUT"] = tempfile.mkdtemp(dir=os.environ.get("TMPDIR")); K["BUDGET"] = 1500
bl, np, material, tag, box, rect, octa, link, noise, aura_strip = (K[n] for n in ("bl", "np", "material", "tag", "box", "rect", "octa", "link", "noise", "aura_strip"))
K["AURA"]["deep"] = (70, 225, 190)
DOWN = Vector((-.89, -.44, .14)).normalized()               # where "down" is in the mesh while the follower stands idle (printed by ../source/sheets.py): the loose chain hangs that way

def harpoon():
    brass = material("brass", ("4a2c14", "7c4c1c", "b0742a", "d9a344", "f5d583"), lambda P, n, d, s: -.9 * (noise(P, 2.0, 5) > .82), grain=.4)
    iron = material("iron", ("161314", "2a2524", "443c38", "6a5e54", "9c8d7b"), lambda P, n, d, s: .5 * (noise(P * [1, .3, 1], 2, 3) > .8), edge=.5, grain=.5)
    steel = material("chain", ("2a2422", "4a403a", "71645a", "a08f7c", "d6c4a6"), edge=.3, grain=.3)
    wrap = material("wrap", ("1c1111", "2e1b17", "4d2f22", "6e4531", "a98a5e"), lambda P, n, d, s: np.where((np.floor(P[..., 1] + P[..., 0] + 40) % 5) < 1, 1.5, -.4), edge=0, grain=.4)
    wound = material("wound", ("1b1716", "3a322e", "6b5f55", "a3927e", "dccbad"), lambda P, n, d, s: np.where((np.floor(np.arctan2(P[..., 2], P[..., 0]) * 5.2) % 3) < 1, -1.6, .9), edge=.2, grain=.2)       # chain links that lie side by side on the spool
    def crystal(c, r):                                       # sea-green glass: dark spine, pale cutting edge, a few cracks of light
        d, P = c["d"], c["P"]; i = np.where(d < .75, 4, np.where(d < 1.6, 3, 2)); i = np.where((d > 2.0) & (noise(P * [1, .5, 1], 2, 7) > .72), 1, i); i = np.where((d > 2.0) & (noise(P + [0, 0, 5], 1.5, 11) > .9), 5, i); return r[i], np.where(i >= 4, .7, np.where(i == 3, .25, .08))
    glass = material("glass", ("0f3d3f", "17605b", "23877a", "3cb39c", "8eead2", "c4fbe8"), chart=crystal)
    core = material("core", ("0f3437", "17504f", "236f68", "2fa592", "86ecd0"), lambda P, n, d, s: .9 * ((np.floor(P[..., 1]) % 6) == 0), edge=.7, grain=.5)
    # ---- butt: a brass ring to tie a line to, the wrapped grip, a brass collar on both ends of it
    bl.move(link("butt", (0, 0, 0), (0, 1, 0), math.pi / 2, brass, L=9.5, W=8.5, r=1.8), (0, -23.5, 0)); box("butt_cap", (0, -17.4, 0), (5.6, 4.0, 5.6), brass)
    tag(bl.sweep("grip", [Vector((0, y, 0)) for y in (-16, -8, 0, 8, 15)], octa(4.2, 4.2, .28), wrap, part="grip")); tag(bl.lathe("collar", [(3.4, 13.6), (3.9, 14.4), (3.9, 16.2), (3.2, 17.0)], brass, sides=8, part="cage"))
    # ---- the reel cage: two strong rings, four rods with bolts, spokes, and the spool with the wound chain
    def hoop(y0, y1, r, t, name="hoop", n=12):
        R = []
        for k in range(n): a = math.tau * (k + .5) / n; o = Vector((math.cos(a), 0, math.sin(a))); R.append([o * r + Vector((0, y0, 0)), o * r + Vector((0, y1, 0)), o * (r - t) + Vector((0, y1, 0)), o * (r - t) + Vector((0, y0, 0))])
        ob = bl.obj(name, [v for g in R for v in g], [(i * 4 + j, i * 4 + (j + 1) % 4, ((i + 1) % n) * 4 + (j + 1) % 4, ((i + 1) % n) * 4 + j) for i in range(n) for j in range(4)], brass, part="cage"); bl.outward(ob); return tag(ob, (0, 1, 0))
    hoop(17.6, 20.6, 9.6, 1.5); hoop(37.0, 42.5, 10.2, 1.5)
    for k in range(4):
        a = math.pi / 4 + k * math.pi / 2; c, s = math.cos(a), math.sin(a); tag(bl.sweep("rod", [Vector((c * 10.3, y, s * 10.3)) for y in (15.6, 45.0)], rect(1.7, 1.7), brass, part="cage"))
        for y in (15.4, 45.0): box("bolt", (c * 10.3, y, s * 10.3), (2.8, 2.0, 2.8), brass, rot=(0, -math.degrees(a), 0))
        for y in (19.1, 39.6): box("spoke", (c * 5.6, y, s * 5.6), (6.6, 1.6, 1.4), iron, rot=(0, -math.degrees(a), 0), along=(1, 0, 0))
    for i in range(5):                                       # five turns of chain, bulging in the middle
        y = 22.6 + 3.2 * i; r = (6.2, 7.0, 7.3, 7.0, 6.2)[i]; tag(bl.lathe("wound", [(r - 1.0, y - 1.55), (r, y - .8), (r, y + .8), (r - 1.0, y + 1.55)], wound, sides=10, part="wound", caps=(False, False)))
    for y in (20.9, 36.6): tag(bl.lathe("flange", [(6.9, y - .6), (6.9, y + .6)], iron, sides=8, part="cage"))
    # ---- the shot itself (it slides back while it is drawn): shaft with brass bands, head of sea-green glass
    S = dict(role="shot"); tag(bl.sweep("shaft", [Vector((0, y, 0)) for y in (38, 48, 58, 70)], octa(4.4, 4.4, .28), iron, part="shaft"), **S)
    for y in (47.5, 57.0): box("band", (0, y, 0), (5.2, 1.6, 5.2), brass, **S)
    tag(bl.lathe("socket", [(2.6, 63.5), (3.9, 65.0), (3.7, 69.5), (2.4, 71.5)], brass, sides=8, part="shaft"), **S)
    tag(bl.loft("core", [bl.ring(68, rect(5.0, 4.6)), bl.ring(84, rect(5.4, 5.0)), bl.ring(101, rect(4.4, 4.4)), bl.ring(112, rect(1.6, 1.6))], core, part="core"), **S)
    def blade(name, pts, t, m=glass):                        # a flat piece with a raised middle line: two faces a side, sharp all round
        n = len(pts); mid = Vector((sum(p[0] for p in pts) / n, sum(p[1] for p in pts) / n, 0)); V = [(x, y, 0) for x, y in pts] + [tuple(mid + Vector((0, 0, t))), tuple(mid - Vector((0, 0, t)))]
        ob = bl.obj(name, V, [(k, (k + 1) % n, n) for k in range(n)] + [((k + 1) % n, k, n + 1) for k in range(n)], m, part="head"); bl.outward(ob); return tag(ob, **S)
    # the point: a long broad leaf, folded along its middle, with two great barbs swept back
    R = [[Vector(v) for v in ((w, y, 0), (w * .35, y, t), (-w * .35, y, t), (-w, y, 0), (-w * .35, y, -t), (w * .35, y, -t))] for y, w, t in ((96, 3.0, 2.6), (103, 7.6, 2.9), (111, 6.2, 2.5), (121, 3.6, 1.7), (134, .15, .15))]
    tag(bl.loft("point", R, glass, part="head"), **S)
    for s, dy in ((1, 0), (-1, -2.5)):
        blade("barb", [(s * 1.8, 107 + dy), (s * 9.5, 103 + dy), (s * 17.0, 90 + dy), (s * 9.0, 95.5 + dy), (s * 2.0, 96 + dy)], 1.7)
    for s, y, k in ((1, 82, .92), (-1, 77, .92), (1, 71.5, .62), (-1, 88.5, .55)): blade("barb", [(s * 2.0, y + 8 * k), (s * 8.0 * k + s, y + 4.5 * k), (s * 16.0 * k, y - 6.5 * k), (s * 7.6 * k, y - .5 * k), (s * 2.0, y - 1.5)], 1.35)
    for s, y in ((1, 84), (-1, 76)):                          # two smaller ones square to them, so it is a harpoon from every side
        ob = blade("barb", [(2.0, y + 6), (7.0, y + 3), (11.0, y - 5), (5.4, y), (2.0, y - 1)], 1.2); bl.move(ob, rot=(0, 90 * s, 0))
    for y in (66.0,): box("band", (0, y, 0), (5.2, 1.6, 5.2), brass, **S)
    LONG = 14                                                # the head and its socket sit this much further out on the shaft, and the head is a quarter broader
    for o in list(bpy.context.scene.collection.objects):
        if o.get("role") == "shot":
            for v in o.data.vertices:
                if v.co.y > 69.9 or not o.name.startswith(("shaft", "band")) and v.co.y > 60: v.co.y += LONG
                if o.name.startswith(("point", "barb")): v.co.x *= 1.22; v.co.z *= 1.22
    edge = [(3.6, 111), (9.8, 117.5), (8.0, 125), (4.9, 135), (0, 148.5)]
    for s in (1, -1): aura_strip("edge_light", [Vector((s * x * .9, y, 0)) for x, y in edge], [Vector((s * (x + 5.0), y + 2.5, 0)) for x, y in edge], "deep", .38, fade=[.0, .9, 1, 1, .5], role="shot")
    # ---- the loose end: links from the cage, hanging, with a barbed hook of bone-pale iron at the end
    p = Vector((-10.6, 40, 0)); away = Vector((-.55, -.1, 0)); step = 6.0
    for i in range(7):
        f = min(1, i / 3.5); d = (away.normalized() * (1 - f) + DOWN * f).normalized(); q = p + d * step; link("link%d" % i, (p + q) / 2, d, math.radians(20) + (math.pi / 2 if i % 2 else 0), brass if i in (3, 6) else steel, L=8.4, W=5.4, r=1.7, part="chain"); p = q
    side = DOWN.cross(Vector((0, 0, 1))).normalized(); hook = [p, p + DOWN * 5, p + DOWN * 9 + side * 2.5, p + DOWN * 8.5 + side * 6, p + DOWN * 4.5 + side * 7.5]
    tag(bl.sweep("hook", hook, rect(1, 1), steel, scale=lambda t: (2.4 - 1.7 * t, 2.4 - 1.7 * t), part="chain"), tuple(DOWN))
    slide = lambda f: lambda q, role: (q[0], max(q[1] - 30 * f, 16.5), q[2]) if role == "shot" else q
    return dict(height=1.4, place="0.92426 0.92426 225.000", gripxyz=(0., 0., 0.), glow="FFFFFF 0.08 0.45 0.80", stages={"_pull1": slide(.35), "_pull2": slide(.7), "_pull3": slide(1.)}, grip=.2)

if __name__ == "__main__":
    K["DESIGNS"][W] = harpoon; K["build"](W)
    for d in ("mesh", "model"):
        for f in os.listdir(os.path.join(TMP, d)): shutil.copy(os.path.join(TMP, d, f), HERE)
    shutil.rmtree(TMP)

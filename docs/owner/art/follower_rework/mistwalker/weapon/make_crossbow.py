"""The Mistwalker's crossbow, "Quiet Rain" (PREVIEW, nothing goes into src/). Modelled in Blender 5.3 as a Python module: python -B make_crossbow.py  (interpreter with bpy, numpy, pillow)
The mesh helpers, the flat pixel charts and the export are the ones of ../../weapons/veilbow_brokenbond/src_tools/build.py (read, not changed); the crossbow itself is new.
Mesh space: +y = towards the foe, +x = up, z = along the bow. The wrapped wrist of the stock, where the fist closes, is at 0 0 0. Every stage has the same length, so the hold never slides.
Output: mistwalker_crossbow.txt (string at rest, no bolt), _pull1 / _pull2 (string on its way back), _pull3 (cocked, bolt on the rail), _nock / _full (rest and cocked, both with the bolt, quad for quad the same), .png, _glow.png, .blend, .glb"""
import math, os, shutil, sys, tempfile
sys.dont_write_bytecode = True
import bpy  # first: it brings mathutils
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.abspath(os.path.join(HERE, "..", "..", "weapons", "veilbow_brokenbond", "src_tools", "build.py"))
code = open(SRC, encoding="utf8").read()
for a, b in (('{"veilbow": veilbow, "brokenbond": brokenbond}[wid]()', "DESIGNS[wid]()"), ("docs/owner/art/follower_rework/weapons/veilbow_brokenbond/src_tools/build.py", "docs/owner/art/follower_rework/mistwalker/weapon/make_crossbow.py")): assert a in code; code = code.replace(a, b)
K = {"__name__": "kit", "__file__": SRC, "DESIGNS": {}}; exec(compile(code, SRC, "exec"), K); TMP = K["OUT"] = tempfile.mkdtemp(dir=os.environ.get("TMPDIR")); K["BUDGET"] = 1500
bl, np, material, tag, box, noise = (K[n] for n in ("bl", "np", "material", "tag", "box", "noise"))
REST, NUT, TIP = 33.5, 15.6, (4.9, 36.8, 36.6)            # y of the middle of the string at rest / on the nut; where the string is tied (x y z)

def crossbow():
    top = lambda n: .9 * n[0]                            # light comes from +x here
    wood = material("wood", ("1f1512", "33211a", "4a3024", "664431", "835b40", "a37a56"), lambda P, n, d, s: top(n) + 1.5 * (noise(P * [1, .16, 1], 1, 4) - .5) - .4, edge=.7, grain=.3)
    pale = material("pale", ("4a3024", "664431", "835b40", "a37a56", "c19a72"), lambda P, n, d, s: top(n) + 1.2 * (noise(P * [1, .2, 1], 1, 8) - .5), edge=.4, grain=.3)
    steel = material("steel", ("232a3a", "3a4459", "57637c", "7f8ea9", "aebcd2", "dfe8f4"), lambda P, n, d, s: top(n) - .2 + .6 * (noise(P, 3, 2) > .72), edge=1.2, grain=.3)
    # the steel face of the limbs
    def strokes(c, r):
        """two rows of beaten strokes, like falling rain, that run on from piece to piece: its place comes from where the texel sits on the crossbow, not from the single face"""
        h, w = c["d"].shape; i = np.full((h, w), 1); across = np.arange(w)[None]; P = c["P"]; along = np.floor(np.abs(P[..., 2]) if abs(P[0, 0, 2]) > 6 else P[..., 1]); m = (w - 1) / 2
        if w > 2: a, b = (m - 1 + .5) // 1, (m + 1 + .5) // 1; i = np.where(((across == a) & (along % 8 < 4)) | ((across == b) & ((along + 4) % 8 < 4)), 4, 2)
        return r[i], np.zeros((h, w))
    etched = material("etched", ("232a3a", "3a4459", "57637c", "7f8ea9", "aebcd2", "dfe8f4"), chart=strokes)
    dark = material("dark", ("12141d", "1b1f2c", "262c3d"), edge=.4, grain=.3)
    cloth = material("cloth", ("1a2140", "263160", "36447c", "4a5b98"), lambda P, n, d, s: np.where(np.floor(P[..., 1] + P[..., 0] * .5 + P[..., 2] * .5 + 40) % 4 < 1, -1.5, .5) + top(n), edge=0, grain=.3)
    cord = material("cord", ("6b6570", "8d8690", "b1aab0", "cfc8c8"), lambda P, n, d, s: np.where(np.floor(P[..., 1] + P[..., 2] + 60) % 3 < 1, -.7, .5), edge=0, grain=.2)
    rain = material("rain", ("8fc4ee", "c4e6fb", "f2fbff"), glow=.45, edge=.8, grain=0)
    vane = material("vane", ("36447c", "5f72ac", "93a6d2", "cfdcf0"), lambda P, n, d, s: np.where(np.floor(P[..., 1]) % 3 < 1, -1, .4), edge=.6, grain=0)
    Y = (0, 1, 0)
    def ring(y, cx, hx, hz, c=.35): k = c * min(hx, hz); return [Vector((cx + a, y, b)) for a, b in ((hx, -hz + k), (hx, hz - k), (hx - k, hz), (-hx + k, hz), (-hx, hz - k), (-hx, -hz + k), (-hx + k, -hz), (hx - k, -hz))]
    # ---- the stock: butt that drops a little, a narrow wrist for the fist, the long fore-end
    tag(bl.loft("stock", [ring(*r) for r in ((-22, -2.4, 6.0, 3.3), (-15, -1.6, 5.2, 3.3), (-8, -.4, 3.7, 3.0), (7, 0, 3.7, 3.0), (11, -.2, 4.8, 4.0), (30, -.2, 4.6, 4.0), (43, 0, 4.2, 3.7))], wood, part="stock"), Y)
    tag(bl.loft("butt", [ring(*r) for r in ((-23.6, -2.5, 6.3, 3.4), (-21.4, -2.4, 6.5, 3.8))], steel, part="butt"), Y)
    tag(bl.loft("wrap", [ring(y, 0 if y > -5 else -.1, 4.2, 3.6) for y in (-6.4, 0, 6.2)], cloth, part="grip"), Y)
    for y in (-7.0, 6.9): tag(bl.loft("ferrule", [ring(y - .8, -.1, 4.7, 4.1), ring(y + .8, -.1, 4.7, 4.1)], steel, part="ferrule"), Y)
    # ---- lock: steel box with the nut between two cheeks, a rear sight with a drop of rain in it, trigger and guard
    for s in (1, -1):
        box("cheek", (5.6, 11.4, s * 3.0), (4.6, 6.0, 1.8), steel); box("sight", (9.6, 10.6, s * 1.9), (4.6, 1.5, 1.1), steel)
        box("lockplate", (-.2, 17.0, s * 4.1), (5.4, 14.0, .9), etched); box("rail", (5.0, 31.5, s * 2.6), (2.0, 26.0, 1.7), pale)
    box("sight_foot", (7.6, 10.6, 0), (1.0, 2.0, 5.0), steel)
    tag(bl.lathe("nut", [(2.3, -1.9), (2.3, 1.9)], dark, sides=8, origin=(4.4, 14.6, 0), axis="z", part="nut"), Y)
    tag(bl.gem("bead", 1.1, rain, (10.4, 10.6, 0), sides=4, axis="y", depth=.9, part="bead"), Y)
    box("groove", (4.5, 32, 0), (.6, 25, 3.6), dark)
    sq = lambda w, t: [(w / 2, -t / 2), (w / 2, t / 2), (-w / 2, t / 2), (-w / 2, -t / 2)]
    tag(bl.sweep("guard", [Vector(p) for p in ((-4.2, 8.6, 0), (-8.6, 9.4, 0), (-10.0, 12.0, 0), (-9.0, 17.6, 0), (-4.4, 20.6, 0))], sq(1.1, 2.4), steel, part="guard"), Y)
    tag(bl.sweep("trigger", [Vector(p) for p in ((-4.0, 14.6, 0), (-6.4, 13.6, 0), (-8.4, 11.4, 0))], sq(1.3, 1.5), steel, part="trigger"), (1, 0, 0))
    # ---- two steel bands, the head block that carries the bow, cord lashed crosswise over it, the foot stirrup
    for y in (27.5,): tag(bl.loft("band", [ring(y - 1.1, .3, 6.0, 4.7, .3), ring(y + 1.1, .3, 6.0, 4.7, .3)], steel, part="band"), Y)
    tag(bl.loft("block", [ring(*r) for r in ((38.6, .2, 5.4, 4.6, .3), (40.2, .2, 6.2, 5.6, .3), (48.4, .2, 6.0, 5.4, .3), (50.0, .2, 4.6, 4.2, .3))], steel, part="block"), Y)
    for s in (1, -1):
        for e in (1, -1): box("bolt_head", (e * 3.2 + .2, 44.4, s * 5.6), (1.8, 1.8, 1.2), dark)
        tag(bl.sweep("lash", [Vector((x, 44.4 + a * s, z)) for x, a, z in ((6.0, -3.6, -4.6), (6.2, 0, 0), (6.0, 3.6, 4.6))], sq(1.6, .9), cord, up=(1, 0, 0), part="lash"), (0, 0, 1))
    st = [(48.0, 4.4), (51.6, 6.6), (58.6, 7.4), (60.2, 5.8)]; loop = [Vector((0, y, z)) for y, z in st] + [Vector((0, y, -z)) for y, z in st[::-1]]
    tag(bl.sweep("stirrup", loop, sq(1.7, 3.0), steel, up=(1, 0, 0), part="stirrup"), Y)
    # ---- the bow: dark wood with an etched steel face, steel clasps, steel horns with the nock
    line = bl.smooth_path([(.4, 44.6, 4.6), (.9, 46.2, 12.0), (1.9, 45.6, 20.0), (3.1, 42.4, 28.0), (4.2, 38.0, 34.0)], 2); n = len(line) - 1
    def limb_ring(p, q, hx, a, b):
        """a section of the limb: a to b along the bow's own outward direction, hx = half its height"""
        t = (q - p).normalized(); out = Vector((0, t.z, -t.y)).normalized(); up = Vector((1, 0, 0)); return [p + out * a - up * hx, p + out * b - up * hx, p + out * b + up * hx, p + out * a + up * hx]
    for s in (1, -1):
        def flip(ob):
            if s < 0: bl.move(ob, scale=(1, 1, -1)); bl.outward(ob)
            return tag(ob, (0, 0, 1), "limb")
        R = lambda hx, a, b, i0=0, i1=n: [limb_ring(line[i], line[i + 1] if i < n else line[i] * 2 - line[i - 1], hx * (1 - .42 * i / n), a * (1 - .35 * i / n), b * (1 - .35 * i / n)) for i in range(i0, i1 + 1)]
        flip(bl.loft("limb", R(4.2, -2.1, 1.5), wood, part="limb")); flip(bl.loft("face", R(3.1, 1.4, 2.4, 0, n - 1), etched, part="face"))
        for i in (2, 5):
            p, d = line[i], (line[i + 1] - line[i - 1]).normalized() * .9; f = 1 - .42 * i / n; g = 1 - .35 * i / n
            flip(bl.loft("clasp", [limb_ring(p + d * e, p + d * (e + 1), 4.8 * f, -2.8 * g, 3.0 * g) for e in (-1, 1)], steel, part="clasp"))
        horn = [Vector(p) for p in ((4.0, 38.9, 33.0), (4.6, 36.9, 36.4), (5.0, 37.6, 39.0), (5.3, 40.2, 40.4))]
        flip(bl.sweep("horn", horn, sq(1, 1), steel, up=(1, 0, 0), scale=[(3.6, 6.0), (3.0, 4.6), (2.2, 3.4), (.7, 1.6)], part="horn"))
        flip(bl.loft("tie", [[Vector((TIP[0] + a, TIP[1] + e, TIP[2] + b)) for a, b in ((-2.7, -1), (-2.7, 1), (2.7, 1), (2.7, -1))] for e in (-1.9, 1.7)], cord, part="tie"))
        q = [Vector((TIP[0], TIP[1] - 1.2, s * TIP[2])), Vector((7.0, REST, s * 1.2)), Vector((7.0, REST, 0))]
        tag(bl.sweep("string", q, sq(1.2, 1.2), cord, up=(1, 0, 0), part="string"), (0, 0, 1), "string")
    # ---- the bolt, only on a cocked bow: ash shaft, broad steel head, three short vanes. It ends inside the stirrup
    old = set(K["bpy"].data.objects); x = 7.9
    tag(bl.sweep("arrow", [Vector((x, NUT + .8, 0)), Vector((x, 45.5, 0))], sq(1.7, 1.7), pale, part="arrow"), Y, "arrow")
    head = [[Vector((x + a * w, y, b * w * 1.35)) for a, b in ((1, 0), (0, 1), (-1, 0), (0, -1))] for y, w in ((44.0, 1.1), (47.4, 2.6), (57.0, .12))]; tag(bl.loft("arrow_head", head, steel, part="arrow_head"), Y, "arrow")
    for a in (0, 90, -90): v = bl.plate("arrow_vane", [(.7, 17.5), (3.0, 16.6), (3.0, 21.5), (.7, 25.5)], -.3, .3, vane, part="arrow_vane"); bl.move(v, rot=(0, a, 0)); bl.move(v, (x, 0, 0)); tag(v, Y, "arrow")
    for o in set(K["bpy"].data.objects) - old: o["pull_only"] = True
    flex = 5.0
    def pull(f):
        def fn(p, role):
            t = min(1.15, abs(p[2]) / TIP[2])
            if role == "limb": return (p[0], p[1] - f * flex * t ** 1.8, p[2] * (1 - .08 * f * t))
            if role == "string": k = min(1., abs(p[2]) / TIP[2]); return (p[0], p[1] - f * (flex * k + (REST - NUT) * (1 - k)), p[2] * (1 - .08 * f * k))
            return p
        return fn
    return dict(height=1.3, place="0.92426 0.92426 225.000", gripxyz=(0., 0., 0.), glow="FFFFFF 0.05 0.25 0.45", stages={"_pull1": pull(.4), "_pull2": pull(.75), "_pull3": pull(1.), "_nock": pull(0.), "_full": pull(1.)}, grip=.282)

def unloaded(path):
    """the bolt is laid on only when the string sits on the nut: takes its quads (the last ones, layer by layer) out of a stage"""
    L = open(path).read().split("\n"); parts = [l.split() for l in L if l.startswith("# part ")]; gone = {i for p in parts if p[2].startswith("arrow") for i in range(int(p[3]), int(p[3]) + int(p[4]))}; q = [l for l in L if l[:2] == "q "]; head = [l for l in L if l and l[:2] != "q " and not l.startswith("# part ")]; n = 0; new = []
    assert gone
    for p in parts:
        if not p[2].startswith("arrow"): new.append(f"# part {p[2]} {n} {p[4]}"); n += int(p[4])
    open(path, "w", newline="\n").write("\n".join(head + new + [l for i, l in enumerate(q) if i not in gone]) + "\n"); assert n == len(q) - len(gone)

if __name__ == "__main__":
    W = "mistwalker_crossbow"; K["DESIGNS"][W] = crossbow; K["build"](W)
    for s in ("_pull1", "_pull2"): unloaded(os.path.join(TMP, "mesh", W + s + ".txt"))
    for d in ("mesh", "model"):
        for f in os.listdir(os.path.join(TMP, d)): shutil.copy(os.path.join(TMP, d, f), HERE)
    shutil.rmtree(TMP)

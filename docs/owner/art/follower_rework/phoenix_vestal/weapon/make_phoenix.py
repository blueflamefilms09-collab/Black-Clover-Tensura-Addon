"""The Ember Rite, the Phoenix Vestal's living phoenix in its golden fire bowl (PREVIEW, nothing goes into src/). Modelled in Blender 5.3 as a Python module: python -B make_phoenix.py  (bpy, numpy, pillow)
Mesh helpers, flat pixel charts and the export are those of ../../weapons/veilbow_brokenbond/src_tools/build.py (read, not changed); the model itself is new.
Mesh space: 40 units = 1 block, y up, +z = away from the Vestal, x = across; the middle of the bowl's foot is 0 0 0. Output: phoenix_vestal_phoenix.txt, .png, _glow.png, .blend, .glb"""
import math, os, shutil, sys, tempfile
sys.dont_write_bytecode = True
import bpy  # first: it brings mathutils
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.abspath(os.path.join(HERE, "..", "..", "weapons", "veilbow_brokenbond", "src_tools", "build.py"))
code = open(SRC, encoding="utf8").read()
for a, b in (('{"veilbow": veilbow, "brokenbond": brokenbond}[wid]()', "DESIGNS[wid]()"), ("docs/owner/art/follower_rework/weapons/veilbow_brokenbond/src_tools/build.py", "docs/owner/art/follower_rework/phoenix_vestal/weapon/make_phoenix.py")): assert a in code; code = code.replace(a, b)
K = {"__name__": "kit", "__file__": SRC, "DESIGNS": {}}; exec(compile(code, SRC, "exec"), K); TMP = K["OUT"] = tempfile.mkdtemp(dir=os.environ.get("TMPDIR")); K["BUDGET"] = 1500
bl, np, material, tag, box, rect, octa, grade, halo = (K[n] for n in ("bl", "np", "material", "tag", "box", "rect", "octa", "grade", "halo"))
K["AURA"]["fire"] = (255, 176, 70)
TOP = 0

def phoenix():
    FIRE = ("b8381a", "e2601e", "f9902a", "ffbe45", "ffe07a", "fff6c8")
    def plume(shift=0, lit=.30, tip=5):
        """deep orange at the root, gold in the middle, near white at the tip; one quill, a pale leading edge, short barbs"""
        def f(c, r):
            t = c["tt"]; h, w = t.shape; i = np.clip(np.floor(t * 3.6).astype(int) + 1 + shift, 0, 5)
            if w > 2: i[:, 0] += 1; i[:, -1] -= 1; i[:, w // 2] += 1; i[:, 1:w // 2] -= (np.arange(h)[:, None] % 4 == 0)
            i = np.clip(np.where(t > .9, tip, i), 0, 5); return r[i], lit * np.where(t > .55, .45 + .55 * t, 0)
        return f
    long_, short, crest_m = (material(n, r, chart=plume(s, g, k)) for n, r, s, g, k in (("long", FIRE, 0, .34, 5), ("short", ("a8301a", "d2521c", "ee7a24", "ff9c36", "ffb84a", "ffd36c"), 0, 0., 4), ("crest", FIRE, 1, .45, 5)))
    down = material("down", FIRE[1:], lambda P, n, d, s: np.where((np.floor(P[..., 1]) % 3 == 0) & ((np.floor(P[..., 0] + P[..., 2]) + np.floor(P[..., 1] / 3)) % 2 == 0), -1.2, 0) + .05 * (P[..., 1] - 18), glow=.2, edge=.3, grain=.3)
    gold = material("gold", ("7a3c16", "b4661e", "e69a30", "ffc650", "ffe89a"), lambda P, n, d, s: .9 * ((np.floor(P[..., 0] + P[..., 1]) % 6) == 0))
    engraved = material("engraved", ("5e2814", "94501e", "cc802c", "f2b044", "ffdc84"), lambda P, n, d, s: np.where((np.floor(P[..., 1]) + np.floor(P[..., 0] * .8 + P[..., 2] * .8)) % 4 == 0, -1.3, .2), edge=.5, grain=.3)
    pale = material("pale", ("f2a83a", "ffcf5c", "ffe58c", "fff3bc"), glow=.2, edge=.4, grain=.1)
    bone = material("bone", ("8a3a16", "c86a20", "f2a83a", "ffd873"), edge=.5, grain=.2)
    ruby = material("ruby", ("7a0c1e", "b8182c", "ec3a3a", "ff8a70"), glow=.5, edge=0); eye = material("eye", ("5a0a14", "8e1020"), edge=0, grain=0)
    fire = material("fire", FIRE, chart=lambda c, r: (r[np.clip(5 - np.floor(c["tt"] * 4.6).astype(int), 0, 5)], .6 * (1 - .5 * c["tt"])))
    coal = material("coal", ("ffbe45", "ffe07a", "fff6c8"), glow=.8, edge=0)

    def quill(L, W, m, part, lean=.4, th=1.):
        """a feather that grows along +y: broad vane, the point bends to one side like a licking flame"""
        R = [bl.ring(y * L, rect(w * W, t * th), ox=o * W) for y, w, t, o in ((0, .55, 1.1, 0), (.55, 1., .9, .05 * lean), (1., .10, .45, lean))]
        return grade(bl.loft(part, R, m, (False, True), part=part), lambda p: min(1, max(0, p.y / L)))
    def put(ob, s, ang, at, fwd=0., cup=0.):
        """ang = degrees from +y outwards; fwd = degrees the tip comes forward (+z); s = -1 is the mirror image"""
        bl.move(ob, rot=(fwd, 0, 0)); bl.move(ob, rot=(0, cup, -ang)); bl.move(ob, at)
        if s < 0: bl.move(ob, scale=(-1, 1, 1)); bl.outward(ob)
        a = math.radians(ang); return tag(ob, (s * math.sin(a), math.cos(a), 0))
    # ---- the bowl: foot, belly with engraving, gold lip, two scroll handles, a little golden phoenix with a ruby on the front, white-hot coals inside
    prof = ((3.4, 0), (4.6, 0), (4.6, 1.2), (2.8, 2.0), (3.2, 2.8), (7.6, 4.0), (9.6, 6.6), (9.0, 9.2))
    s8 = lambda name, pr, m, caps=(True, False): bl.lathe(name, pr, m, sides=8, part="bowl", caps=caps)
    turned = lambda ob: tag(bl.move(ob, rot=(0, 22.5, 0)))
    turned(s8("foot", prof[:5], gold)); turned(s8("belly", prof[4:], engraved, (False, False)))
    turned(s8("lip", ((9.0, 9.0), (10.6, 9.4), (10.6, 10.8), (8.6, 10.8), (7.8, 8.6)), gold, (False, False))); turned(bl.lathe("coals", ((8.0, 8.5), (8.0, 8.9)), coal, sides=8, part="bowl", caps=(False, True)))
    for s in (1, -1):
        h = [Vector((s * x, y, 0)) for x, y in ((9.2, 7.6), (12.2, 7.4), (14.6, 9.2), (14.6, 12.4), (12.0, 13.6), (10.2, 10.6))]; tag(bl.sweep("handle", h, rect(1.3, 2.0), gold, part="bowl"))
        for i, (L, a) in enumerate(((6.4, 38), (6.0, 62), (5.0, 86))): f = quill(L, 2.3, gold, "crest_gold", -.3); put(f, s, a, (.7, 5.2 - .5 * i, 9.5), 0, 20)
    box("crest_body", (0, 6.2, 9.4), (1.9, 3.6, 1.2), gold); tag(bl.gem("ruby", 1.3, ruby, (0, 5.6, 10.0), sides=6, depth=.5, part="ruby")); box("crest_head", (-.5, 8.6, 9.6), (1.6, 1.3, 1.1), gold)
    # ---- the bird: it has no feet or tail, it rises out of the fire in an S, the head looks to the Vestal's right
    before = set(bpy.context.scene.collection.objects)
    spine = bl.smooth_path([(-.6, 8.6, 0), (-1.4, 11.8, .5), (0, 15.4, 1.3), (2.4, 19.0, 1.4), (2.9, 22.4, 1.4), (1.0, 25.4, 1.6)], 1)
    girth = (2.6, 4.4, 5.4, 4.5, 3.9, 3.6)
    tag(bl.sweep("body", spine, octa(1, 1, .28), down, scale=[(g * 1.35, g * 1.3) for g in girth], part="body"))
    box("skull", (-.4, 26.4, 1.6), (5.4, 4.2, 4.0), pale, rot=(0, 0, 8)); box("brow", (-1.8, 28.0, 1.6), (3.6, .9, 4.6), bone, rot=(0, 0, 14))
    beak = [[Vector((x, y + dy, 1.6 + dz)) for dy, dz in ((-h, -w), (h, -w), (h, w), (-h, w))] for x, y, h, w in ((-2.8, 26.3, 1.5, 1.4), (-5.2, 26.0, 1.1, 1.0), (-6.9, 24.6, .6, .55), (-7.0, 23.4, .15, .2))]; b = bl.loft("beak", beak, bone, part="beak"); bl.outward(b); tag(b, (1, 0, 0))
    for z in (1, -1): box("eye", (-1.7, 27.0, 1.6 + z * 2.05), (1.2, 1.1, .5), eye, rot=(0, 0, 8))
    for i, (L, a, z) in enumerate(((9.5, 84, 1.6), (8.0, 62, 2.4), (8.0, 106, .8), (5.5, 44, 1.6))): put(quill(L, 2.1, crest_m, "crest", .5), 1, a, (1.0, 27.6 - .4 * i, z))
    for i, (y, x) in enumerate(((11.6, -1.4), (13.2, -3.2), (13.0, 0.8), (16.0, -1.6), (15.8, 2.4), (18.6, .8), (19.0, 3.8))): f = quill(5.2, 3.6, short, "breast", .1); bl.move(f, rot=(0, 0, 180)); put(f, 1, 0, (x, y + 3.4, 4.2 - .5 * (i > 4)), -14)
    for o in set(bpy.context.scene.collection.objects) - before:
        if o.name.split('.')[0] in ('skull', 'brow', 'beak', 'eye', 'crest'): bl.move(o, (0, -25, -1.6)); bl.move(o, scale=(1.25, 1.25, 1.25)); bl.move(o, (0, 25, 1.6))      # a head big enough to be read from afar
    # ---- the wings: arm, eight long feathers, five that hang behind the arm, a row of short ones over the roots on both faces
    for s in (1, -1):
        arm = [Vector((x, y, z)) for x, y, z in ((2.2, 16.0, .6), (9.0, 19.6, 2.6), (16.2, 22.4, 4.4), (22.4, 26.0, 6.4), (26.4, 30.0, 8.2))]
        at = lambda t: arm[min(3, int(t * 4))].lerp(arm[min(3, int(t * 4)) + 1], t * 4 - min(3, int(t * 4)))
        tag(bl.sweep("wing", [Vector((s * p.x, p.y, p.z)) for p in arm], octa(1, 1, .25), down, scale=lambda t: (4.6 - 2.4 * t, 3.4 - 1.6 * t), part="wing"), (s, .6, 0))
        for i, (t, L, W, a) in enumerate(((1., 16.5, 4.6, 24), (.95, 18.5, 4.8, 36), (.89, 19.5, 5.0, 48), (.82, 19.5, 5.0, 60), (.74, 18.5, 5.0, 72), (.66, 17.0, 5.0, 84), (.57, 15.5, 5.0, 97), (.48, 13.5, 4.8, 110))): p = at(t); put(quill(L, W, long_, "primary", -.45), s, a, (p.x, p.y, p.z - .5 + (i % 2) * .7), 14)
        for i, (t, L, W, a) in enumerate(((.38, 9.5, 4.6, 120), (.27, 8.0, 4.4, 130), (.16, 7.0, 4.0, 142))): p = at(t); put(quill(L, W, long_, "second", -.4), s, a, (p.x, p.y, p.z + .6 + (i % 2) * .6), 34)
        for z in (1, -1):
            for i, (t, L, W, a) in enumerate(((.94, 9.0, 4.0, 42), (.78, 9.0, 4.2, 64), (.62, 8.5, 4.2, 86), (.46, 8.0, 4.0, 106), (.30, 7.0, 3.8, 126))): p = at(t); put(quill(L, W, short, "covert", -.3), s, a, (p.x, p.y, p.z + z * (1.5 - .3 * t)), 4 if i < 3 else 24)
    for o in set(bpy.context.scene.collection.objects) - before: bl.move(o, (0, -3.0, 0))            # it sits deep in the fire: the head stays under the Vestal's chin
    # ---- the fire in the bowl: eight tongues that walk round the bird (orbit group 3)
    K["ORBITS"].append((3, (0, 9, 0), (0, 1, 0), .9, 0))
    for i in range(8):
        a = math.tau * i / 8; h = (9.5, 5.5, 7.5, 5.0)[i % 4]; w = (2.4, 1.7, 2.1, 1.7)[i % 4]; R = [[Vector((x + o * c, y, z)) for x, z, c in ((-w * k, -w * k * .6, 1), (w * k, -w * k * .6, 1), (w * k, w * k * .6, 1), (-w * k, w * k * .6, 1))] for y, k, o in ((0, .7, 0), (h * .4, 1., .3), (h * .75, .55, 1.6), (h, .08, 3.4))]
        ob = grade(bl.loft("fire", R, fire, part="fire"), lambda p, h=h: min(1, max(0, p.y / h))); bl.move(ob, rot=(9, 0, 0)); bl.move(ob, (0, 9.0, 6.6)); bl.move(ob, rot=(0, math.degrees(a), 0)); tag(ob, orbit=3)
    halo("warmth", (0, 15, 0), 15, "fire", .2, planes="xz")
    ys = [v.co.y for o in bpy.context.scene.collection.objects if not o.get("aura") and not o["orbit"] for v in o.data.vertices]; ya = [v.co.y for o in bpy.context.scene.collection.objects if not o["orbit"] for v in o.data.vertices]
    print("after.json: length", (max(ya) - min(ya)) / 40, "grip share of the bowl's belly", (6.0 - min(ya)) / (max(ya) - min(ya)))
    return dict(height=(max(ys) - min(ys)) / 40, place="0.50000 0.50000 0.000", gripxyz=(0., 6., 0.), glow="FFD890 0.08 0.55 1.0", stages={}, grip=6 / (max(ys) - min(ys)))

if __name__ == "__main__":
    W = "phoenix_vestal_phoenix"; K["DESIGNS"][W] = phoenix; K["build"](W)
    for d in ("mesh", "model"):
        for f in os.listdir(os.path.join(TMP, d)): shutil.copy(os.path.join(TMP, d, f), HERE)
    shutil.rmtree(TMP)

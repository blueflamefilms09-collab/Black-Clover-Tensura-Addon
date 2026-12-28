"""Armour for a Djinn Equip, modelled and baked in Blender: curved plates that follow the limbs, gold rims, engraving, dragon scales, horns, claws.

Everything is modelled at two levels: a light shell the game draws, and fine work (rims, filigree, rivets, scales) that is only baked into the 1024 skin. Kit space per piece: pixels of the player model,
y UP and +z the FRONT (the game's own space is turned back on export). Output: djinn/<set>/<piece>.txt, <id>_<tag>_armor.png and _glow.png, the files DjinnMeshes reads."""
import math
import os
import sys

import bpy
import numpy as np
from mathutils import Matrix, Vector

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import bl_lib as B

FALL = 1.0                                                                      # how far a plate sinks into the dark towards its lower end; less for sets with long hoops, feathers and horns
PLAIN = False                                                                   # the calmer look (owner, 2026-12-28: "not so high def"): flat colours in a few steps, no grime, no engraving; with a 384 skin
SOOT = .3                                                                       # how dark the tarnish is; nearer 1: cleaner metal (the 17 custom Djinns' weapons)
GAP = 200.0                                                                     # pieces stand this far apart while baking, so none shades another


def start(samples=20):
    B.reset(samples)
    nt = bpy.context.scene.world.node_tree
    nt.nodes.clear()
    m = lambda *a: B._math(nt, *a)
    tc, sep, bg, out, ramp = (nt.nodes.new("ShaderNode" + n) for n in ("TexCoord", "SeparateXYZ", "Background", "OutputWorld", "MixRGB"))
    nt.links.new(tc.outputs["Generated"], sep.inputs[0])
    x, y, z = sep.outputs
    sky = m("POWER", m("MULTIPLY_ADD", y, .5, .5), 1.5)                         # light from above, a softer one from front and back, bands that metal can mirror
    band = m("POWER", m("ABSOLUTE", m("SINE", m("MULTIPLY_ADD", y, 5.0, m("MULTIPLY", x, 1.7)))), 5.0)
    fac = m("ADD", m("MULTIPLY_ADD", sky, .85, .015), m("ADD", m("MULTIPLY", m("ABSOLUTE", z), .22), m("MULTIPLY", band, .45)))
    ramp.inputs[1].default_value, ramp.inputs[2].default_value = (.02, .025, .045, 1), (1, .98, .94, 1)
    nt.links.new(B._clamp(nt, fac), ramp.inputs[0]); nt.links.new(ramp.outputs[0], bg.inputs[0]); nt.links.new(bg.outputs[0], out.inputs[0])
    bg.inputs[1].default_value = 1.9


# ================================================================ materials that read the plate's own grid ("pat": pixels along u and v)
def metal(name, color, rough=.34, worn=(236, 226, 200), metallic=1.0, scales=None, dark=.12, bump=.25, ribs=0.0, clean=False):
    """Forged metal: bright worn edges, dirt in the corners, fine hammering. scales=(w, h): overlapping dragon scales of that size. ribs: cross grooves every so many pixels (a horn)."""
    m = bpy.data.materials.new(name); m.use_nodes = True
    nt = m.node_tree; N, L = nt.nodes, nt.links; bs = N["Principled BSDF"]
    f = lambda *a: B._math(nt, *a)
    def mix(fac, a, b, mode="MIX"):
        n = N.new("ShaderNodeMixRGB"); n.blend_type = mode
        for i, v in ((0, fac), (1, a), (2, b)):
            if isinstance(v, (tuple, float, int)): n.inputs[i].default_value = v
            else: L.new(v, n.inputs[i])
        return n.outputs[0]
    base = B.rgb(*color)
    low = tuple(c * dark for c in base[:3]) + (1,)
    co = N.new("ShaderNodeTexCoord").outputs["Object"]
    no = N.new("ShaderNodeTexNoise"); no.inputs["Scale"].default_value = 1.1; no.inputs["Detail"].default_value = 6; L.new(co, no.inputs["Vector"])
    grain = no.outputs[0]
    if PLAIN: worn = tuple(int(c * .45 + w * .55) for c, w in zip(color, worn)); ribs *= 1.6
    height, col = f("MULTIPLY", grain, .06 if PLAIN else .25), base
    if True:
        uv = N.new("ShaderNodeUVMap"); uv.uv_map = "pat"
        sp = N.new("ShaderNodeSeparateXYZ"); L.new(uv.outputs[0], sp.inputs[0]); u, v = sp.outputs[0], sp.outputs[1]
    if scales:
        u, v = f("DIVIDE", u, scales[0]), f("DIVIDE", v, scales[1])
        row, fv = f("FLOOR", v), f("FRACT", v)
        def scale(shift, dy):                                                   # one scale: 1 at its root and middle, 0 at its edge
            px = f("ABSOLUTE", f("SUBTRACT", f("FRACT", f("MULTIPLY_ADD", f("ADD", row, shift), .5, u)), .5))
            py = f("MULTIPLY", f("ADD", fv, dy), .5)
            d = f("ADD", f("POWER", f("MULTIPLY", px, 2.0), 1.7), f("POWER", py, 1.7))
            return f("SUBTRACT", 1.0, d), px
        top, pxt = scale(1.0, 1.0); under, pxu = scale(0.0, 0.0)
        on = f("GREATER_THAN", top, 0.0)
        pick = lambda a, b: f("ADD", f("MULTIPLY", on, a), f("MULTIPLY", f("SUBTRACT", 1.0, on), b))
        edge = B._clamp(nt, pick(top, f("MULTIPLY", under, .8)))
        ridge = pick(f("SUBTRACT", .5, pxt), f("SUBTRACT", .5, pxu))
        height = f("ADD", height, f("ADD", f("MULTIPLY", f("POWER", edge, .4), .75), f("ADD", f("MULTIPLY", on, .5), f("MULTIPLY", ridge, .7))))
        rim = B._clamp(nt, f("MULTIPLY", edge, 6.0))                            # dark under each scale's edge, bright just inside it
        lip = f("MULTIPLY", rim, B._clamp(nt, f("SUBTRACT", 1.0, f("MULTIPLY", edge, 3.2))))
        col = mix(rim, low, mix(f("MULTIPLY", lip, .75), mix(B._clamp(nt, f("MULTIPLY", ridge, 1.5)), tuple(c * .6 for c in base[:3]) + (1,), base), B.rgb(*worn)))
    if ribs:
        w = f("FRACT", f("DIVIDE", f("ADD", v, f("MULTIPLY", grain, .5)), ribs))
        height = f("ADD", height, f("MULTIPLY", f("POWER", w, .5), .8))
        col = mix(B._clamp(nt, f("MULTIPLY", w, 3.0)), low, col)
    if not clean:
        big = N.new("ShaderNodeTexNoise"); big.inputs["Scale"].default_value = .55; big.inputs["Detail"].default_value = 9; big.inputs["Roughness"].default_value = .7; L.new(co, big.inputs["Vector"])
        if not PLAIN: col = mix(B._clamp(nt, f("MULTIPLY_ADD", big.outputs[0], 3.4, -1.5)), col, tuple(c * SOOT for c in base[:3]) + (1,))   # years of soot and tarnish
        fall = f("MULTIPLY", B._clamp(nt, f("MULTIPLY", v, .11)), FALL * (.6 if PLAIN else 1))                              # each plate is lit at its upper edge and sinks into the dark towards the next
        col = mix(fall, col, low)
        ao = N.new("ShaderNodeAmbientOcclusion"); ao.inputs["Distance"].default_value = 1.4; ao.samples = 8
        col = mix(B._clamp(nt, f("MULTIPLY_ADD", ao.outputs["AO"], *((1.5, -.2) if PLAIN else (1.9, -.75)))), low, col)
        geo = N.new("ShaderNodeBevel"); geo.samples = 6; geo.inputs["Radius"].default_value = .22   # an edge is where the rounded normal leaves the true one
        g2 = N.new("ShaderNodeNewGeometry"); dt = N.new("ShaderNodeVectorMath"); dt.operation = "DOT_PRODUCT"
        L.new(geo.outputs[0], dt.inputs[0]); L.new(g2.outputs["Normal"], dt.inputs[1])
        wear = B._clamp(nt, f("MULTIPLY", f("MULTIPLY", f("SUBTRACT", 1.0, dt.outputs["Value"]), 6.0), f("ADD", grain, .25)))
        col = mix(f("MULTIPLY", wear, .8), col, B.rgb(*worn))
    if not isinstance(col, tuple): L.new(col, bs.inputs["Base Color"])
    else: bs.inputs["Base Color"].default_value = col
    bs.inputs["Metallic"].default_value = metallic
    L.new(B._clamp(nt, f("MULTIPLY_ADD", grain, .35, rough - .15)), bs.inputs["Roughness"])
    bv = N.new("ShaderNodeBevel"); bv.samples = 4; bv.inputs["Radius"].default_value = .12
    bp = N.new("ShaderNodeBump"); bp.inputs["Strength"].default_value = 1.0; bp.inputs["Distance"].default_value = bump
    L.new(height, bp.inputs["Height"]); L.new(bv.outputs[0], bp.inputs["Normal"]); L.new(bp.outputs[0], bs.inputs["Normal"])
    return m


def light(name, color, strength=3.0, core=None):
    """A stone or a line that shines by itself (goes to the glow skin too)."""
    m = B.mat(name, B.rgb(*(core or color)), 0.0, .1, B.rgb(*color), strength, bevel=.1)
    return m


# ================================================================ shapes
class Kit:
    def __init__(self): self.pieces, self.at = {}, None

    def piece(self, name):
        self.at = self.pieces.setdefault(name, len(self.pieces)); self.name = name

    def _put(self, name, verts, faces, material, pat=None, detail=False, thick=0.0, up=None):
        off = Vector((self.at * GAP, 0, 0))
        me = bpy.data.meshes.new(name); me.from_pydata([Vector(v) + off for v in verts], [], faces)
        a = me.uv_layers.new(name="UVMap"); b = me.uv_layers.new(name="pat")
        if pat:
            for l in me.loops: b.data[l.index].uv = pat[l.vertex_index]
        me.uv_layers.active = me.uv_layers["UVMap"]
        me.materials.append(material); me.shade_smooth()
        o = bpy.data.objects.new(name, me); bpy.context.scene.collection.objects.link(o)
        o["part"] = self.name
        if detail: o["detail"] = True
        if thick:
            bpy.context.view_layer.objects.active = o
            md = o.modifiers.new("s", "SOLIDIFY"); md.thickness, md.offset, md.use_rim_only, md.use_rim = thick, -1, True, True
            bpy.ops.object.modifier_apply(modifier="s")
        return o

    def shell(self, name, fn, nu, nv, material, thick=.4, detail=False, closed=False):
        """A sheet from fn(u, v) -> point, u and v 0..1; u runs so that the outside is on the left of (u, v). closed: u wraps round."""
        P = [[Vector(fn(i / nu, j / nv)) for i in range(nu + 1)] for j in range(nv + 1)]
        U = [np.concatenate([[0], np.cumsum([(r[i + 1] - r[i]).length for i in range(nu)])]) for r in P]
        W = max(u[-1] for u in U)
        V = [np.concatenate([[0], np.cumsum([(P[j + 1][i] - P[j][i]).length for j in range(nv)])]) for i in range(nu + 1)]
        v, pat = [], []
        for j in range(nv + 1):
            for i in range(nu + 1): v.append(P[j][i]); pat.append((i / nu * W, V[i][j]))
        f = [(j * (nu + 1) + i, (j + 1) * (nu + 1) + i, (j + 1) * (nu + 1) + i + 1, j * (nu + 1) + i + 1) for j in range(nv) for i in range(nu)]
        return self._put(name, v, f, material, pat, detail, thick)

    def tube(self, name, pts, radii, material, sides=6, detail=False, flat=1.0, sub=4, up=(0, 0, 1), cap=True):
        """A round (or flattened) rod through the points: horns, claws, rims, cords. radii: one number or one per point."""
        rr = radii if isinstance(radii, (list, tuple)) else [radii] * len(pts)
        path, rad = [], []
        n = len(pts)
        for i in range(n - 1):                                                  # Catmull-Rom between the points
            p0, p1, p2, p3 = (Vector(pts[max(0, min(n - 1, i + k))]) for k in (-1, 0, 1, 2))
            for s in range(sub):
                t = s / sub
                path.append(.5 * ((2 * p1) + (p2 - p0) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t * t + (3 * p1 - p0 - 3 * p2 + p3) * t ** 3)); rad.append(rr[i] * (1 - t) + rr[i + 1] * t)
        path.append(Vector(pts[-1])); rad.append(rr[-1])
        v, pat, f, dist, ref = [], [], [], 0.0, Vector(up)
        for i, p in enumerate(path):
            d = (path[min(i + 1, len(path) - 1)] - path[max(i - 1, 0)]).normalized()
            if i: dist += (p - path[i - 1]).length
            a = ref - d * ref.dot(d)
            if a.length < 1e-3: a = d.orthogonal()
            a.normalize(); b = d.cross(a)
            for k in range(sides + 1):
                th = k / sides * 2 * math.pi
                v.append(p + a * math.cos(th) * rad[i] * flat + b * math.sin(th) * rad[i]); pat.append((k / sides * 6.28 * max(rr), dist))
        m = sides + 1
        for i in range(len(path) - 1):
            for k in range(sides): f.append((i * m + k, i * m + k + 1, (i + 1) * m + k + 1, (i + 1) * m + k))
        if cap: f += [tuple(range(sides - 1, -1, -1)), tuple((len(path) - 1) * m + k for k in range(sides))]
        return self._put(name, v, f, material, pat, detail)

    def gem(self, at, r, material, normal=(0, 0, 1), long=1.0, setting=None):
        """A cut stone, sitting in a ring of metal."""
        n = Vector(normal).normalized(); a = (Vector((0, 1, 0)) - n * n.y).normalized() if abs(n.y) < .95 else Vector((0, 0, 1)); b = a.cross(n)
        at = Vector(at); v, f = [], []
        for h, q in ((0, 1), (.38, .92), (.62, .55)):
            for k in range(8):
                th = (k + .5) / 8 * 2 * math.pi; v.append(at + n * h * r + (a * math.cos(th) * long + b * math.sin(th)) * q * r)
        for j in range(2):
            for k in range(8): f.append((j * 8 + k, (j + 1) * 8 + k, (j + 1) * 8 + (k + 1) % 8, j * 8 + (k + 1) % 8))
        f += [(16, 23, 22, 17), (17, 22, 21, 18), (18, 21, 20, 19)]
        self._put("gem", v, f, material, detail=r < .45)                     # the small ones live in the skin only
        if setting:
            ring = [at + n * .12 * r + (a * math.cos(k / 10 * 6.2832) * long + b * math.sin(k / 10 * 6.2832)) * r * 1.16 for k in range(11)]
            self.tube("setting", ring, r * .24, setting, 4, sub=1, cap=False, detail=r < .8)

    def plate(self, name, c, hx, hz, a0, a1, top, bot, material, out=lambda u, v: 0.0, nu=8, nv=3, rim=None, rimw=.24, thick=.45, box=.62, engrave=None, em=None):
        """A plate bent round a limb: centre c, half sizes hx and hz, from angle a0 to a1 degrees (0 front, 90 the player's left), its upper and lower edge as functions of u (0..1), pushed out by out(u, v).
        rim: a raised border of that metal. engrave: lines of (u, v) drawn on it in metal em. Returns the point function."""
        g = lambda e, u: e(u) if callable(e) else e
        def at(u, v, lift=0.0):
            a = math.radians(a0 + (a1 - a0) * u); s, k = math.sin(a), math.cos(a); o = out(u, v) + lift
            return Vector((c[0] + (hx + o) * math.copysign(abs(s) ** box, s), g(top, u) + (g(bot, u) - g(top, u)) * v, c[1] + (hz + o) * math.copysign(abs(k) ** box, k)))
        self.shell(name, at, nu, nv, material, thick)
        if rim:
            n = nu * 2
            edge = [at(i / n, 0, .06) for i in range(n + 1)] + [at(1, j / 6, .06) for j in range(1, 7)] + [at(1 - i / n, 1, .06) for i in range(1, n + 1)] + [at(0, 1 - j / 6, .06) for j in range(1, 6)] if abs(a1 - a0) < 355 else None
            for line in ([edge + edge[:1]] if edge else [[at(i / n, w, .06) for i in range(n + 1)] for w in (0, 1)]): self.tube("rim", line, rimw, rim, 6, True, sub=1, cap=False)
        for ln, w in () if PLAIN else engrave or ():
            self.tube("engraving", [at(min(1, max(0, u)), min(1, max(0, v)), .03) for u, v in ln], [w * (.35 + .65 * math.sin(math.pi * (i + .6) / (len(ln) + .2))) for i in range(len(ln))], em or rim, 5, True, sub=3)
        return at


    # ---- shapes that grow: feathers, leaves, tongues of flame, petals, discs (Amon, Focalor, Zagan and Zepar)
    def leaf(self, name, pts, w, material, up=(0, 0, 1), prof=(.4, 1, .85, .03), flat=.2, vein=None, vw=.12, detail=False, sub=1):
        """A lens-shaped blade along pts, w wide to each side, thin along up; vein: a raised rib of that material, in the skin only."""
        rr = [w * float(np.interp(i / (len(pts) - 1), np.linspace(0, 1, len(prof)), prof)) for i in range(len(pts))]
        if flat < .3 and not detail:                                             # thin ones are one folded sheet, seen from both sides
            P = [Vector(p) for p in pts]; o = Vector(up).normalized(); last = len(P) - 1
            def fold(u, v): i = round(v * last); d = (P[min(i + 1, last)] - P[max(i - 1, 0)]).normalized(); b = o.cross(d).normalized(); return P[i] + b * (u * 2 - 1) * rr[i] + b.cross(d) * -(1 - abs(u * 2 - 1)) * rr[i] * flat
            self.shell(name, fold, 2, last, material, 0)
        else: self.tube(name, pts, rr, material, 4, detail, flat, sub, up)
        if vein:
            u = Vector(up).normalized()
            for s in (1, -1): self.tube("vein", [tuple(Vector(p) + u * s * (r * flat + .02)) for p, r in zip(pts, rr)], [vw] * (len(pts) - 1) + [.03], vein, 4, True, sub=2, cap=False)

    def ring(self, name, c, r, tr, material, n=16, sides=6, axis="z", ry=None, detail=False, flat=1.0):
        """A closed hoop about an axis through c; one round a limb (axis y) is only the outside of a band."""
        if axis == "y" and not detail:
            def band(u, v): a = u * 2 * math.pi; q = r + tr * (1.0, -.7)[abs(v - .5) > .4]; return (c[0] + math.sin(a) * q, c[1] + tr * (.5 - v) * 2.2, c[2] + math.cos(a) * q)
            return self.shell(name, band, n, 2, material, 0)
        q = lambda a: {"z": (math.cos(a) * r, math.sin(a) * (ry or r), 0), "y": (math.sin(a) * r, 0, math.cos(a) * (ry or r)), "x": (0, math.cos(a) * r, math.sin(a) * (ry or r))}[axis]
        self.tube(name, [tuple(c[j] + q(i / n * 2 * math.pi)[j] for j in range(3)) for i in range(n + 1)], tr, material, sides, detail, flat, sub=1, up={"z": (0, 0, 1), "y": (0, 1, 0), "x": (1, 0, 0)}[axis], cap=False)

    def disc(self, name, c, r, material, z=lambda v: 0.0, n=16, nv=3, back=False, thick=0.0):
        """A round plate facing the front (or the back), z(v) high at the share v of its radius."""
        s = -1 if back else 1
        self.shell(name, lambda u, v: (c[0] + s * math.sin(u * 2 * math.pi) * r * max(v, .03), c[1] - math.cos(u * 2 * math.pi) * r * max(v, .03), c[2] + s * z(v)), n, nv, material, thick)

    def bloom(self, at, normal, r, mats, heart, n=5, open_=.45, turn=0.0, hr=.3, layers=1):
        """A blossom facing normal: petals, a second row inside, a heart that shines."""
        w = Vector(normal).normalized(); a = w.orthogonal().normalized(); b = w.cross(a); at = Vector(at)
        for q in range(layers):
            k = 1 - .34 * q
            for i in range(n):
                t = turn + (i + .5 * q) / n * 2 * math.pi; d = a * math.cos(t) + b * math.sin(t); h = open_ + .45 * q
                self.leaf("petal", [at + d * r * .12, at + (d * .62 + w * h * .75) * r * k, at + (d * 1.0 + w * h * .85) * r * k], r * k * min(.62, 2.0 / n), mats[q % len(mats)], tuple(w - d * h * .5), (.45, 1, .12), .22)
        self.gem(tuple(at + w * r * .12), r * hr, heart, tuple(w))

    def tuft(self, a, b, w, mat, up, bow=.4, flat=.28, prof=(.7, 1, .03), tip=None):
        """A lock of fur or hair from a to b, bent along up; tip: its last third in another colour (in the skin only)."""
        a, b, u = Vector(a), Vector(b), Vector(up); m = (a + b) / 2 + u * bow
        self.leaf("tuft", [a, m, b], w, mat, tuple(u), prof, flat)
        if tip: self.leaf("tip", [(m + b) / 2, m * .2 + b * .8, b + (b - m) * .03], w * .62, tip, tuple(u), (.6, .5, .04), flat * 2, detail=True)

    def feather(self, a, b, w, mat, up, bow=0.0, tip=None, n=3, quill=None, flat=.2):
        """A feather from a to b, bent along up; tip: its end in another colour."""
        a, b, u = Vector(a), Vector(b), Vector(up).normalized(); p = lambda t: a + (b - a) * t + u * bow * math.sin(math.pi * t)
        self.leaf("feather", [p(i / n) for i in range(n + 1)], w, mat, tuple(u), (.45, .95, 1, .72, .06), flat, quill, .11)
        if tip: self.leaf("tip", [p(.62), p(.82), p(1.03)], w * .8, tip, tuple(u), (.5, .85, .04), flat * 1.7, detail=True)

    def skull(self, material, y0=5.6, lift=.35, a=100):
        """What covers the top and the back of the head: hair, hide or leaves lie on it."""
        self.plate("skullback", (0, 0, 0), 4.12, 4.12, a, 360 - a, 8.0, .6, material, lambda u, v: .15 + lift * math.sin(math.pi * v) ** .7, 8, 3, box=.36)
        self.shell("skulltop", lambda u, v: ((.5 - u) * -8.5, 8.15 + lift * math.sin(math.pi * u) * math.sin(math.pi * min(1, v + .12)), 4.3 - v * 8.6), 4, 4, material, 0)


def back(p, outer=False):
    """A place on the wearer's left, in the space of the body piece, as the game's own wing piece needs it (DjinnArmorLayer.wings at rest: lift 36, sweep 20, bend 62)."""
    q = Matrix.Rotation(math.radians(-36), 3, "Z") @ Matrix.Rotation(math.radians(-20), 3, "Y") @ (Vector(p) - Vector((1.8, -3.0, -2.6)))
    return Matrix.Rotation(math.radians(62), 3, "Z") @ (q - Vector((11, 0, 0))) if outer else q


def scroll(u, v, r, turn, side=1, aspect=1.0, n=13, turns=1.35):
    """A curl of filigree that rolls up at (u, v)."""
    return [(u + side * math.cos(turn + k / (n - 1) * turns * 6.283) * r * (1 - .86 * k / (n - 1)) * aspect, v + math.sin(turn + k / (n - 1) * turns * 6.283) * r * (1 - .86 * k / (n - 1))) for k in range(n)]


# ================================================================ bake and write
def grade(rgb):
    """The last step of the skin: deeper darks, brighter lights, a little less colour; what the flat light of the game would lose."""
    c = rgb / 255.0; l = (c * (.3, .59, .11)).sum(-1, keepdims=True)
    c = l + (c - l) * .9
    k = np.clip(l / .5, 1e-4, None); l2 = np.where(l < .5, .5 * k ** 1.25, 1 - .5 * np.clip(2 - k, 0, 1) ** 1.6)
    return np.clip(c * l2 / np.clip(l, 1e-4, None), 0, 1) * 255


def finish(kit, did, tag, out, skin=1024, bake=2048, budget=4300, weights=None, mirror=("horn", "pauldron", "vambrace", "gauntlet", "greave", "wing_in", "wing_out")):
    """Bakes everything once and writes one file per piece; a piece <name>_l is written mirrored as <name>_r too."""
    mesh, atlas, stats = B.finish("djinn_" + did, skin=skin, bake=bake, write=False, budget=99999, cage=.5, uv_weights=weights, smooth=42)
    from PIL import Image, ImageDraw
    d = os.path.join(out, "djinn", tag + "_" + did); os.makedirs(d, exist_ok=True)
    total, glow = 0, atlas.glow[..., 3]
    px = skin / 128
    for p in mesh.parts:
        off, q = kit.pieces[p.name] * GAP, []
        for idx, uvs, nrm in zip(p.F, p.UV, p.N):
            q.append([(p.V[i][0] - off, -p.V[i][1], -p.V[i][2], *t, nn[0], -nn[1], -nn[2]) for i, t, nn in zip(idx, uvs, nrm)])
        lit = []
        for f in q:
            x0, x1, y0, y1 = (int(fn(c[k] for c in f) * px) for k in (3, 4) for fn in (min, max)); m = Image.new("L", (x1 - x0 + 1, y1 - y0 + 1))
            ImageDraw.Draw(m).polygon([(c[3] * px - x0 - .5, c[4] * px - y0 - .5) for c in f], fill=1, outline=1)      # its own pixels, not its neighbour's on the skin
            w = np.asarray(m)[:glow.shape[0] - y0, :glow.shape[1] - x0]; lit.append(int((glow[y0:y1 + 1, x0:x1 + 1] * w > 60).sum()) >= 4)
        names = [(p.name, 1)] + ([(p.name[:-2] + "_r", -1)] if p.name.endswith("_l") and p.name[:-2] in mirror else [])
        for name, s in names:
            with open(os.path.join(d, name + ".txt"), "w", encoding="utf8", newline="\n") as fh:
                fh.write(f"# {did} {tag} {name}: modelled and baked in Blender (tools/blender/djinn/armour_{did}.py); model space; UV space 128\n")
                for f, l in zip(q, lit):
                    f = f if s > 0 else [(-x, y, z, u, v, -a, b, c) for x, y, z, u, v, a, b, c in (f[1], f[0], f[3], f[2])]
                    row = " ".join(" ".join(f"{c:.3f}" for c in vert) for vert in f)
                    for layer in ((0, 2) if l else (0,)): fh.write(f"qn {layer} {row}\n"); total += 1
    a = atlas.img.copy(); a[..., 3] = 255; lit = atlas.glow[..., 3:4] > 60; a[..., :3] = np.where(lit, a[..., :3], grade(a[..., :3].astype(np.float32)))
    if PLAIN: rgb = a[..., :3].astype(np.float32); lum = rgb.max(2, keepdims=True).clip(1); a[..., :3] = (rgb * np.maximum(np.round(lum / 22) * 22, 14) / lum).clip(0, 255)      # flat steps of light, the hue stays
    for img, n in ((a, ""), (atlas.glow, "_glow")): Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(out, f"{did}_{tag}_armor{n}.png"), optimize=True)
    print(did, total, "quads of", budget, "" if total <= budget else "TOO MANY")

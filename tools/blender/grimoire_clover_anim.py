"""The clover grimoire in motion (preview film, nothing in the mod reads it): it turns, opens, leafs through its pages, raises its circle, shuts. Loops.
    python -B tools/blender/grimoire_clover_anim.py OUT_DIR BOOK [first last]
"""
import math
import os
import random
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import grimoire_clover as g  # noqa: E402
import bpy  # noqa: E402
import numpy as np  # noqa: E402
from mathutils import Matrix  # noqa: E402

FPS, FRAMES, SIZE = 20, 150, 480
OPEN = 22
GLOW = {"flame": (1, .36, .08), "wind_four_leaf": (.25, 1, .55), "anti_magic_five_leaf": (.95, .05, .10), "water": (.22, .60, 1), "dark": (.62, .22, 1), "bone_spade": (.75, .80, 1)}


def ease(t, a, b):
    t = max(0, min(1, (t - a) / (b - a)))
    return t * t * (3 - 2 * t)


def light(name, img, col, strength):
    """A flat glowing picture: img is its opacity."""
    h, w = img.shape
    im = bpy.data.images.new(name, w, h, alpha=True, float_buffer=True)
    im.colorspace_settings.name = "Non-Color"              # before the pixels: changing it later clears them
    px = np.ones((h, w, 4), "f4")
    px[..., :3] = img[::-1, :, None]
    im.pixels.foreach_set(px.ravel())
    m = bpy.data.materials.new(name)
    m.use_nodes = True
    nt = m.node_tree
    nt.nodes.clear()
    out, mix, tr, em, tex, mul = (nt.nodes.new("ShaderNode" + n) for n in ("OutputMaterial", "MixShader", "BsdfTransparent", "Emission", "TexImage", "Math"))
    tex.image, tex.interpolation = im, "Closest" if w < 200 else "Linear"
    mul.operation = "MULTIPLY"
    em.inputs[0].default_value, em.inputs[1].default_value = (*col, 1), strength
    nt.links.new(tex.outputs[0], mul.inputs[0]); nt.links.new(mul.outputs[0], mix.inputs[0])
    nt.links.new(tr.outputs[0], mix.inputs[1]); nt.links.new(em.outputs[0], mix.inputs[2]); nt.links.new(mix.outputs[0], out.inputs[0])
    return m, mul.inputs[1]


def plane(name, mat, verts, faces, uvs):
    me = bpy.data.meshes.new(name)
    me.from_pydata(verts, [], faces)
    lay = me.uv_layers.new()
    for f in me.polygons:
        for li, vi in zip(f.loop_indices, f.vertices):
            lay.data[li].uv = uvs[vi]
    me.materials.append(mat)
    o = bpy.data.objects.new(name, me)
    bpy.context.scene.collection.objects.link(o)
    o.visible_shadow = False
    return o


def square(name, mat):
    return plane(name, mat, [(-1, -1, 0), (1, -1, 0), (1, 1, 0), (-1, 1, 0)], [(0, 1, 2, 3)], [(0, 0), (1, 0), (1, 1), (0, 1)])


def circle_picture(shape):
    """The spell circle: two rings, ticks, small leaves between them, the emblem in the middle."""
    n = 128
    s = g.Stamp(n, n)
    def ring(r, w):
        s.stroke([(r * math.cos(a), r * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 120)], w, mx=False, my=False)
    ring(60, 2); ring(56, 1); ring(42, 1.4); ring(27, 1)
    k = {"clover3": 6, "clover4": 8, "clover5": 10}.get(shape, 8)
    for i in range(k):
        a = 2 * math.pi * i / k - math.pi / 2
        c, d = math.cos(a), math.sin(a)
        s.poly([(49 * c + 4.5 * c, 49 * d + 4.5 * d), (49 * c - 3 * d, 49 * d + 3 * c), (49 * c - 4.5 * c, 49 * d - 4.5 * d), (49 * c + 3 * d, 49 * d - 3 * c)], False, False)
        b = a + math.pi / k
        s.stroke([(42 * math.cos(b), 42 * math.sin(b)), (56 * math.cos(b), 56 * math.sin(b))], 1.1, mx=False, my=False)
        s.stroke([(27 * c, 27 * d), (42 * math.cos(a + 2 * math.pi / k), 42 * math.sin(a + 2 * math.pi / k))], .9, mx=False, my=False)
        s.stroke([(27 * c, 27 * d), (42 * math.cos(a - 2 * math.pi / k), 42 * math.sin(a - 2 * math.pi / k))], .9, mx=False, my=False)
    for loop in g.emblem_loops(shape):
        s.poly([(x * 8, -y * 8) for x, y in loop], False, False)
    if shape in ("clover4", "clover5"):
        q = int(shape[-1])
        for i in range(q):
            a = -math.pi / 2 + (i + (0 if q == 4 else .5)) * 2 * math.pi / q
            s.stroke([(0, 0), (22 * math.cos(a), 22 * math.sin(a))], 1.2, 1.8, False, False, 0)
    return s.mask().astype(float)


class Leaf:
    """A loose page turning from the reader's right to the left, bending as it goes."""
    N = 8

    def __init__(self, i, mats, torn):
        self.w, self.h0, self.h1 = g.X1 - .5 - g.X0, g.Y0 + .5, g.Y1 - .5
        n = self.N
        fs = [(j, j + 1, n + 2 + j, n + 1 + j) for j in range(n)]
        zero = [(0, 0, 0)] * (2 * n + 2)
        self.a = plane("leafA%d" % i, mats["pageR"], zero, fs, [(j / n, 0) for j in range(n + 1)] + [(j / n, 1) for j in range(n + 1)])
        self.b = plane("leafB%d" % i, mats["pageL"], zero, fs, [(1 - j / n, 0) for j in range(n + 1)] + [(1 - j / n, 1) for j in range(n + 1)])

    def set(self, t, root):
        on = 0 < t < 1
        for o, off in ((self.a, .012), (self.b, -.012)):
            o.hide_render = not on
            if not on:
                continue
            o.parent = root
            top = math.radians(OPEN + 8)
            base = top + (math.pi - 2 * top) * t
            x, z, pts = 8.0, 8.0 + .75, []
            for j in range(self.N + 1):
                a = base - math.sin(math.pi * t) * 1.15 * (j / self.N - .15)
                a = min(math.pi - top * .8, max(top * .8, a))
                pts.append((x - math.sin(a) * off, z + math.cos(a) * off))
                x, z = x + math.cos(a) * self.w / self.N, z + math.sin(a) * self.w / self.N
            v = [(p, self.h0, q) for p, q in pts] + [(p, self.h1, q) for p, q in pts]
            o.data.vertices.foreach_set("co", np.array(v, "f4").ravel())
            o.data.update()


def main(out, book, first=0, last=FRAMES):
    os.makedirs(out, exist_ok=True)
    sc = g.scene(SIZE, SIZE, 6)
    sc.camera.data.ortho_scale = 27
    sc.render.use_persistent_data = True
    sc.cycles.transparent_max_bounces = 32
    sc.render.film_transparent = False
    # grain-free light, so few samples do: one hard sun, the soft light is a share of each colour glowing by itself
    sc.cycles.max_bounces = sc.cycles.diffuse_bounces = sc.cycles.glossy_bounces = 0
    for o in [o for o in sc.objects if o.type == "LIGHT"]:
        if o.data.energy < 2:
            bpy.data.objects.remove(o)
        else:
            o.data.angle, o.data.energy = 0, 2.9
    bg = sc.world.node_tree.nodes["Background"]
    bg.inputs[0].default_value, bg.inputs[1].default_value = (.013, .011, .022, 1), 1
    sc.world.cycles.sampling_method = "NONE"
    mats = g.materials(book)
    for m in mats.values():
        b = m.node_tree.nodes["Principled BSDF"]
        tex = b.inputs["Base Color"].links[0].from_socket
        m.node_tree.links.new(tex, b.inputs["Emission Color"])
        b.inputs["Emission Strength"].default_value = .42
        b.inputs["Metallic"].default_value = 0
    root, objs, _ = g.opened(book, mats)
    col, torn = GLOW[book], g.BOOKS[book][6]
    leaves = [Leaf(i, mats, torn) for i in range(6)]
    y, x = np.mgrid[-1:1:256j, -1:1:256j]
    r = np.hypot(x, y)
    halo_m, halo_v = light("halo", np.clip(1 - r, 0, 1) ** 2.2, col, .9)
    halo = square("halo", halo_m)
    cir_m, cir_v = light("circle", circle_picture(g.BOOKS[book][4]), tuple(.10 + .90 * b for b in col), 1.7)
    cir = square("circle", cir_m)
    haze_m, haze_v = light("haze", np.clip(1 - np.abs(r - .72) * 4, 0, 1) ** 2, col, 1)
    haze = square("haze", haze_m)
    rnd = random.Random(5)
    motes = []
    for i in range(34):
        k, w = rnd.uniform(.75, 1.1), rnd.choice((0, 0, .3))
        c = tuple(min(1, a * k + w) for a in col)
        m, v = light("mote%d" % i, np.ones((2, 2)), c if not (torn and i % 2) else (.004, .002, .004), 2.4 if not (torn and i % 2) else 1)
        motes.append((square("mote%d" % i, m), v, rnd.random(), rnd.uniform(0, 6.28), rnd.uniform(5, 10.5), rnd.uniform(.12, .30)))
    for m in bpy.data.materials:
        m.cycles.emission_sampling = "NONE"
    for f in range(first, last):
        t = f / FPS
        o = ease(t, 2.0, 2.75) - ease(t, 6.2, 6.95)
        o = min(1, o)
        over = .10 * math.sin(math.pi * ease(t, 2.6, 3.1))  # it swings a touch too far and settles
        deg = 90 - (90 - OPEN) * (o + over)
        g.pose(objs, deg)
        spin = 360 * ease(t, .1, 1.9)
        yaw = (62 + spin) * (1 - ease(t, 2.0, 2.75)) + (62 * ease(t, 6.2, 6.95)) if t < 6.2 else 62 * ease(t, 6.2, 6.95)
        if t < 2.75 and t >= 2.0:
            yaw = 62 * (1 - ease(t, 2.0, 2.75))
        bob = .55 * math.sin(2 * math.pi * t / (FRAMES / FPS) * 3)
        magic = ease(t, 3.4, 4.2) - ease(t, 5.7, 6.3)
        pulse = 1 + .10 * math.sin(t * 9)
        tilt = 10 + (-16 - 10) * o
        root.matrix_world = Matrix.Translation((0, bob - 1.2 * o, 0)) @ Matrix.Rotation(math.radians(tilt), 4, "X") @ Matrix.Rotation(math.radians(yaw), 4, "Y") @ Matrix.Translation((-8, -8, -8 - 5.3 * (1 - o)))
        for i, lf in enumerate(leaves):
            lf.set((t - 2.75 - i * .13) / .62, root)
        halo.matrix_world = Matrix.Translation((0, bob, -24)) @ Matrix.Scale(15.5 + 1.5 * magic, 4)
        halo_v.default_value = (.16 + .34 * o + .45 * magic) * pulse
        k = magic * (1 + .12 * math.sin(math.pi * ease(t, 3.4, 4.6)))
        lift = Matrix.Translation((0, bob, -20))
        cir.matrix_world = lift @ Matrix.Rotation(math.radians(60 * (t - 3.4)), 4, "Z") @ Matrix.Scale(max(.001, 12.4 * k), 4)
        cir_v.default_value = .92 * magic
        haze.matrix_world = lift @ Matrix.Translation((0, 0, -.5)) @ Matrix.Scale(max(.001, 15.5 * k), 4)
        haze_v.default_value = .30 * magic * pulse
        mo = max(magic, .8 * (ease(t, 2.2, 2.8) - ease(t, 6.0, 6.6)))
        for q, v, ph, an, rad, sz in motes:
            u = (ph + t * 3 / (FRAMES / FPS)) % 1
            a = an + t * 2 * math.pi / (FRAMES / FPS) * 2 + u * 1.5
            rr = rad * (.55 + .6 * u)
            q.matrix_world = Matrix.Translation((rr * math.cos(a), bob - 9 + 21 * u, 8 + rr * math.sin(a))) @ Matrix.Rotation(a, 4, "Z") @ Matrix.Scale(max(.001, sz * math.sin(math.pi * u) * 1.5), 4)
            v.default_value = mo
        sc.render.filepath = os.path.join(out, "%s_%03d.png" % (book, f))
        bpy.ops.render.render(write_still=True)


if __name__ == "__main__":
    a = sys.argv
    main(a[1], a[2], *(map(int, a[3:5])))

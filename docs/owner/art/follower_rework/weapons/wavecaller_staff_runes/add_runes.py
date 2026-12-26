"""Wavecaller Staff, RUNE OPTION (PREVIEW ONLY). Takes the approved staff from ../wavecaller_staff (read only, never written) and adds one
thing: water runes that climb the pole on the staff's own current. Writes staff_mesh.txt, the two skins and staff.blend here.
Run:  python -B add_runes.py          (Blender as a Python module, pillow)"""
import math, os, sys
import bpy
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
APPROVED, RUNES = os.path.join(HERE, "..", "wavecaller_staff"), os.path.join(HERE, "..", "_runes")
sys.path.insert(0, RUNES)
import runes as R  # noqa: E402

LAYER, SPOT, SKIN = 9, (0, 181), 256                  # first free orbit layer; empty corner of the approved skin
PER_UNIT = math.degrees(.42 * 22 / 41) / 2            # half the winding of the approved current: every rune gets its own height and stays readable
SPEED = 2.0                                           # and half its speed (orbit 7 turns 4.0), so the runes rise exactly as fast as the water
PHASE = 40                                            # degrees round the pole at the start
LEAN = .2                                             # share of the climb the runes lean with: 1 lies along the stream, 0 stands straight


def climb(p, y0, y1, r0, r1, s0, s1, order):
    """One flight of runes, growing toward the orb."""
    for i, k in enumerate(order):
        f = i / (len(order) - 1)
        y, r = y0 + (y1 - y0) * f, r0 + (r1 - r0) * f
        t = math.radians(PHASE - PER_UNIT * (y - 64))
        out = R.V(math.sin(t), 0, math.cos(t))
        right = R.norm(R.V(math.cos(t), -LEAN / (math.radians(PER_UNIT) * r), -math.sin(t)))
        R.card(p, "water", k, (out[0] * r, y, out[2] * r), right, R.cross(out, right), s0 + (s1 - s0) * f)



def lit(glow, body):
    """Upright cards get only part of the item light, so the strokes glow stronger; the halo round them is softened, so they stay crisp on the pole."""
    a = glow.getchannel("A")
    glow.putalpha(Image.composite(a.point(lambda v: min(255, round(v * 1.6))), a.point(lambda v: round(v * .55)), body.getchannel("A").point(lambda v: 255 * (v > 25))))
    return glow


def runes():
    p = R.Part((0, 0, 0), (0, 1, 0), SPEED)
    climb(p, 17.5, 37, 5.0, 5.4, 5.4, 5.8, (1, 7, 2, 4))                        # below the hand: drop, rain, spring, whirlpool
    climb(p, 66.5, 98.5, 9.5, 10, 5.8, 6.6, (6, 5, 9, 0, 8))                    # above it: fish, shell, pearl, wave, trident, outside the stream
    return [p]


def check_clear(old, part, y_from=60):
    """Runes above the hand turn round the pole at their own speed, so they clear the staff at every moment only if they stay
    farther out than anything of it at their height. A card is a tangent plane: its centre is its nearest point to the pole."""
    pts = []
    for q in ([float(x) for x in l.split()[2:22]] for l in old.splitlines() if l.startswith("q ")):
        a, b, c, d = (q[i:i + 3] for i in range(0, 20, 5))
        for i in range(9):
            for j in range(9):
                u, v = i / 8, j / 8
                x, y, z = (a[k] * (1 - u) * (1 - v) + b[k] * u * (1 - v) + c[k] * u * v + d[k] * (1 - u) * v for k in range(3))
                pts.append((y, math.hypot(x, z)))
    for _, c, _ in part.quads[::2]:
        ys, r = [v[1] for v in c], math.hypot(sum(v[0] for v in c) / 4, sum(v[2] for v in c) / 4)
        if min(ys) < y_from: continue
        far = max(d for y, d in pts if min(ys) <= y <= max(ys))
        print("rune y %.1f to %.1f, radius %.2f, staff reaches %.2f" % (min(ys), max(ys), r, far))
        assert far < r, "a rune card cuts the staff"


def main():
    parts = runes()
    body, glow = (Image.open(os.path.join(RUNES, "textures", "water_glyphs%s.png" % e)).convert("RGBA") for e in ("", "_glow"))
    for name, g in (("staff_skin", body), ("staff_skin_glow", lit(glow, body))):
        im = Image.open(os.path.join(APPROVED, name + ".png")).convert("RGBA")
        box = SPOT + (SPOT[0] + g.width, SPOT[1] + g.height)
        for other in ("staff_skin", "staff_skin_glow"):
            assert Image.open(os.path.join(APPROVED, other + ".png")).convert("RGBA").crop(box).getchannel("A").getextrema()[1] == 0, "that corner of the skin is in use"
        im.paste(g, SPOT); im.save(os.path.join(HERE, name + ".png"), optimize=True)
    old = open(os.path.join(APPROVED, "staff_mesh.txt")).read()
    assert "orbit %d " % LAYER not in old and R.count(parts) <= R.BUDGET
    check_clear(old, parts[0])
    new = R.to_mesh(parts, {"water_glyphs": SPOT + (g.width, g.height, SKIN)}, LAYER)
    open(os.path.join(HERE, "staff_mesh.txt"), "w").write(old + "\n".join(new) + "\n")

    bpy.ops.wm.open_mainfile(filepath=os.path.join(APPROVED, "staff.blend"))
    qs = [[float(x) for x in l.split()[2:22]] for l in new if l[0] == "q"]
    me = bpy.data.meshes.new("orbit_%d" % LAYER)
    me.from_pydata([q[i:i + 3] for q in qs for i in range(0, 20, 5)], [], [tuple(range(4 * i, 4 * i + 4)) for i in range(len(qs))])
    uv = me.uv_layers.new(name="UVMap")
    for i, (u, v) in enumerate((q[j + 3], q[j + 4]) for q in qs for j in range(0, 20, 5)): uv.data[i].uv = (u / 128, 1 - v / 128)
    ob = bpy.data.objects.new(me.name, me); bpy.context.scene.collection.objects.link(ob); ob.rotation_euler = (math.radians(90), 0, 0)
    me.materials.append(bpy.data.materials["staff_skin"])
    for n in ("staff_skin", "staff_skin_glow"):
        im = next(i for i in bpy.data.images if i.name.split(".")[0] == n)
        im.unpack(method="REMOVE") if im.packed_file else None
        im.filepath = os.path.join(HERE, n + ".png"); im.reload(); im.pack()
    bpy.context.preferences.filepaths.save_version = 0
    bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "staff.blend"), compress=True)
    print("rune quads", R.count(parts), "mesh quads", sum(l.startswith("q ") for l in old.splitlines()) + R.count(parts))


if __name__ == "__main__": main()

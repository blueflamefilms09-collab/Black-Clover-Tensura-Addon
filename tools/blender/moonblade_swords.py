"""The Waning Moonblade and the Waxing Moonblade (the Moonblade Dancer's twin swords), made in Blender like the relic weapons (bl_lib.py).

Run: python tools/blender/moonblade_swords.py [--only waning,waxing] [--trial DIR] [--quick]
--trial DIR writes the meshes, skins and previews into DIR instead of the mod's assets (for looking before it is wired in).

Waning Moonblade (waning_moonblade): a slim blade of dark steel that curves inward like a last-quarter moon, a cold violet light running along its edge, a horned crescent guard, a violet-wrapped grip.
Waxing Moonblade (waxing_moonblade): a broad bright-silver blade that curves outward like a first-quarter moon, a warm gold light along its edge, a sun-disc guard of gold, a brown-wrapped grip.
Colours and shapes are the ones the owner approved in the first preview; only the way they are built changed (Blender mesh + baked skin instead of stacked cubes).
"""
import math
import os
import sys
import tempfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bl_lib as bl  # noqa: E402
from bl_lib import rgb  # noqa: E402
from mathutils import Vector  # noqa: E402

PLACE = {"waning_moonblade": (0.15, 0.13, 45.0, 0.0125, 0.0), "waxing_moonblade": (0.15, 0.13, 45.0, 0.0125, 0.0)}      # 100 cm -> 1.25 blocks, a one-handed shortsword (the Genesis dual blades' place line)
GRIP = 0.12
GLOW = ("FFFFFF", 0.12, 0.5, 1.0)
_TMP = tempfile.mkdtemp(prefix="moonblade_")
LEN = 100.0
Y0 = 24.0                                                                       # where the blade starts (above the guard)


def done(item_id, out):
    hdr = os.path.join(_TMP, item_id + ".txt")
    with open(hdr, "w") as fh:
        fh.write("place %.5f %.5f %.3f %.6f %.3f\n" % PLACE[item_id])
    res = bl.finish(item_id, glow=GLOW, header_from=hdr, **out)
    if out.get("write", True):
        p = os.path.join(out.get("out_mesh") or bl.MESH_DIR, item_id + ".txt")
        lines = [l for l in open(p).read().split("\n") if not l.startswith("grip ")]
        i = next(k for k, l in enumerate(lines) if l.startswith("place "))
        lines.insert(i + 1, "grip %.3f" % GRIP)
        open(p, "w", newline="\n").write("\n".join(lines))
    return res


def blade_path(bend, n=16):
    """The spine of the blade in the xy plane: straight for the first fifth, then a growing curve. bend > 0 curves toward +x."""
    pts = []
    for i in range(n + 1):
        t = i / n
        y = Y0 + (LEN - Y0) * t
        pts.append((bend * max(0.0, t - 0.12) ** 2 * (LEN - Y0) * 0.55, y, 0.0))
    return bl.smooth_path(pts, 3)


def offset(path, w, side):
    """The path moved sideways (in the xy plane) by w(t) * side: the cutting edge."""
    out = []
    for i, p in enumerate(path):
        t = i / max(1, len(path) - 1)
        tan = (path[min(i + 1, len(path) - 1)] - path[max(i - 1, 0)]).normalized()
        nrm = Vector((-tan.y, tan.x, 0.0))
        out.append(p + nrm * (w(t) * side))
    return out


def common(item_id, M, grip_mat, bend, half, thick, edge_side):
    # the blade: a lozenge section with a flat for the fuller, tapering to a point
    w = lambda t: half * (1.0 - 0.8 * t ** 2.4) + 0.15                          # noqa: E731
    path = blade_path(bend)
    bl.sweep("blade", path, bl.lozenge(1.0, 1.0, flat=0.3), M["blade"], scale=lambda t: (w(t), thick * (1.0 - 0.6 * t ** 1.8) + 0.08), part="blade")
    # the glowing edge: a thin strip along the cutting side on both faces, baked into the skin (no quads)
    ep = offset(path, lambda t: w(t) * 0.78, edge_side)
    for s in (1, -1):
        bl.sweep("edge%d" % s, ep[: len(ep) * 9 // 10], [(-0.35, thick * s * 0.96), (0.35, thick * s * 0.96), (0.35, thick * s * 1.06), (-0.35, thick * s * 1.06)], M["glow"],
                 scale=lambda t: (1.0 - 0.6 * t, 1.0), detail=True)
    # a fuller line on each face (dark groove) and three runes
    for s in (1, -1):
        fp = offset(path, lambda t: w(t) * 0.1, 1)
        bl.sweep("fuller%d" % s, fp[2: len(fp) * 7 // 10], [(-0.5, thick * s * 0.9), (0.5, thick * s * 0.9), (0.5, thick * s * 1.05), (-0.5, thick * s * 1.05)], M["groove"], scale=lambda t: (1.0, 1.0), detail=True)
    # grip: wrapped lathe, two rings, pommel with a gem
    bl.lathe("grip", [(2.0, 2.0), (2.25, 7.0), (2.35, 12.0), (2.25, 17.0), (2.0, 21.5)], grip_mat, sides=10, squash=0.9)
    for i, y in enumerate((3.0, 12.0, 20.8)):
        bl.lathe("ring%d" % i, [(2.1, y - 0.8), (2.7, y - 0.5), (2.7, y + 0.5), (2.1, y + 0.8)], M["trim"], sides=10, squash=0.92, part="grip_rings")
    bl.lathe("pommel", [(0.01, -3.0), (2.4, -2.5), (3.8, -0.8), (4.0, 0.8), (3.2, 2.2), (2.0, 2.6)], M["trim"], sides=12)
    g = bl.gem("pommel_gem", 1.6, M["gem"], center=(0, -0.4, 3.6), depth=0.5, crown=0.3, sides=6, axis="z")
    bl.copy(g, "pommel_gem_back", scale=(1, 1, -1))


def waning(out):
    bl.reset()
    M = {"blade": bl.mat("wan_blade", rgb(62, 68, 98), metallic=1.0, rough=0.28, bump="brushed", bstr=0.16, bevel=0.2, groove=rgb(34, 38, 62), gamount=0.55),
         "trim": bl.mat("wan_trim", rgb(176, 170, 214), metallic=1.0, rough=0.26, bump="brushed", bstr=0.1, bevel=0.22),
         "guard": bl.mat("wan_guard", rgb(46, 50, 78), metallic=1.0, rough=0.3, bump="brushed", bstr=0.12, bevel=0.2),
         "gem": bl.mat("wan_gem", rgb(96, 70, 200), metallic=0.3, rough=0.08, emit=rgb(150, 120, 255), strength=0.8, bevel=0.05),
         "glow": bl.mat("wan_glow", rgb(40, 30, 90), rough=0.5, emit=rgb(150, 120, 255), strength=5.0, bevel=0.0),
         "groove": bl.mat("wan_groove", rgb(20, 18, 34), metallic=1.0, rough=0.5, bevel=0.0)}
    wrap = bl.mat("wan_wrap", rgb(46, 34, 82), rough=0.6, bump="cross", bscale=1.0, bstr=0.8, groove=rgb(14, 10, 28), gamount=1.0, bevel=0.0)
    common("waning_moonblade", M, wrap, -0.32, 2.7, 0.75, -1)
    # horned crescent guard: a thin bar with two horns that sweep up and in
    bl.sweep("guard", [(-9.0, 22.5, 0), (-4.5, 22.0, 0), (0, 21.6, 0), (4.5, 22.0, 0), (9.0, 22.5, 0)], bl.rrect(2.6, 2.0, 0.8), M["guard"], scale=lambda t: (1.0 - 0.4 * abs(2 * t - 1), 1.0 - 0.2 * abs(2 * t - 1)), part="guard")
    for nm, sx in (("horn_r", 1), ("horn_l", -1)):
        pts = bl.smooth_path([(sx * 8.5, 22.4, 0), (sx * 11.5, 24.5, 0), (sx * 12.3, 28.5, 0), (sx * 10.6, 32.0, 0)], 3)
        bl.sweep(nm, pts, bl.lozenge(1.0, 1.0, flat=0.3), M["trim"], scale=lambda u: (1.5 * (1 - u) ** 0.8 + 0.2, 1.1 * (1 - u) ** 0.7 + 0.15), part="guard")
    g = bl.gem("gem", 2.0, M["gem"], center=(0, 22.0, 1.3), depth=0.5, crown=0.3, sides=4, axis="z")
    bl.copy(g, "gem_back", scale=(1, 1, -1))
    return done("waning_moonblade", out)


def waxing(out):
    bl.reset()
    M = {"blade": bl.mat("wax_blade", rgb(228, 232, 244), metallic=1.0, rough=0.2, bump="brushed", bstr=0.14, bevel=0.22, groove=rgb(160, 168, 192), gamount=0.5),
         "trim": bl.mat("wax_trim", rgb(240, 196, 92), metallic=1.0, rough=0.24, bump="hammer", bstr=0.06, bevel=0.25),
         "guard": bl.mat("wax_guard", rgb(220, 176, 78), metallic=1.0, rough=0.26, bump="hammer", bstr=0.06, bevel=0.25),
         "gem": bl.mat("wax_gem", rgb(255, 214, 110), metallic=0.3, rough=0.08, emit=rgb(255, 226, 130), strength=0.8, bevel=0.05),
         "glow": bl.mat("wax_glow", rgb(120, 90, 30), rough=0.5, emit=rgb(255, 226, 130), strength=5.0, bevel=0.0),
         "groove": bl.mat("wax_groove", rgb(120, 100, 60), metallic=1.0, rough=0.4, bevel=0.0)}
    wrap = bl.mat("wax_wrap", rgb(96, 66, 40), rough=0.6, bump="cross", bscale=1.0, bstr=0.8, groove=rgb(40, 26, 14), gamount=1.0, bevel=0.0)
    common("waxing_moonblade", M, wrap, 0.28, 4.0, 0.9, 1)
    # sun-disc guard: a gold bar, a ring and a core, eight short rays
    bl.sweep("guard", [(-8.0, 22.5, 0), (-4, 22.2, 0), (0, 22.0, 0), (4, 22.2, 0), (8.0, 22.5, 0)], bl.rrect(2.8, 2.2, 0.9), M["guard"], scale=lambda t: (1.0 - 0.35 * abs(2 * t - 1), 1.0), part="guard")
    bl.lathe("disc", [(3.6, -1.1), (6.6, -1.1), (7.2, 0.0), (6.6, 1.1), (3.6, 1.1)], M["trim"], sides=24, origin=(0, 23.4, 0), axis="z", caps=(False, False), part="guard")
    for k in range(8):
        a = math.radians(45 * k + 22.5)
        pts = [(6.0 * math.cos(a), 23.4 + 6.0 * math.sin(a), 0), (10.4 * math.cos(a), 23.4 + 10.4 * math.sin(a), 0)]
        bl.sweep("ray%d" % k, pts, bl.lozenge(1.0, 1.0, flat=0.3), M["trim"], scale=lambda u: (1.5 * (1 - u) + 0.2, 1.1 * (1 - u) + 0.2), part="guard")
    g = bl.gem("gem", 2.2, M["gem"], center=(0, 23.4, 1.0), depth=0.5, crown=0.3, sides=8, axis="z")
    bl.copy(g, "gem_back", scale=(1, 1, -1))
    return done("waxing_moonblade", out)


BUILDERS = {"waning": waning, "waxing": waxing}


def main(argv):
    only = argv[argv.index("--only") + 1].split(",") if "--only" in argv else None
    trial = argv[argv.index("--trial") + 1] if "--trial" in argv else None
    if "--quick" in argv:
        full = bl.reset
        bl.reset = lambda samples=6: full(samples)
    for name, fn in BUILDERS.items():
        if only and name not in only:
            continue
        out = {}
        if trial:
            os.makedirs(trial, exist_ok=True)
            out = dict(out_mesh=trial, out_skin=trial, preview=os.path.join(trial, name + "_moonblade_preview.png"))
        if "--quick" in argv:
            out["bake"] = 512
        fn(out)


if __name__ == "__main__":
    main(sys.argv[1:])

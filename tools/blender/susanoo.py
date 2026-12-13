"""Susano'o (5.80.0), made in Blender: the user's chakra giant in four stages (the six levels of the anime: 1 rib cage hoops, 2 skeleton, 3 complete (helmeted, armoured), 4 armoured (plates, grid breastplate, skirt), 5 perfect (long nose, brow gem, spiked crown, membrane wings), 6 Indra-like standing samurai with legs and a sword). One entity mesh per stage: entity_meshes/susano_s<stage>(.|_lod.txt), skins in textures/entity/boss_mesh/.
Run (Blender 5.x as a module, docs/heroweapon/blender_pipeline.md):  python3 -B tools/blender/susanoo.py <stage 1-4> [--trial DIR] [--quick]
Model space as bl_entity.py (1 unit = 1/16 block, y up, face +z, left = +x). The giant straddles the user: pelvis at y 30, the user stands between the legs, the ribcage rises above the head.
"""
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bpy  # noqa: E402,I001
from mathutils import Vector  # noqa: E402

import bl_lib as bl  # noqa: E402
import bl_entity as be  # noqa: E402

RIG = {
    "torso": (None, (0.0, 34.0, 0.0)),
    "head": ("torso", (0.0, 94.0, 0.0)),
    "arm_l": ("torso", (22.0, 86.0, 0.0)), "arm_r": ("torso", (-22.0, 86.0, 0.0)),
    "forearm_l": ("arm_l", (30.0, 62.0, 6.0)), "forearm_r": ("arm_r", (-30.0, 62.0, 6.0)),
    "leg_l": (None, (11.0, 30.0, 0.0)), "leg_r": (None, (-11.0, 30.0, 0.0)),
    "wing_l": ("torso", (8.0, 78.0, -12.0)), "wing_r": ("torso", (-8.0, 78.0, -12.0)),
}


def sloft(name, part, rows, mat, n=14, e=2.5, caps=(True, True)):
    rings = []
    for y, w, d, ox, oz in rows:
        pts = []
        for k in range(n):
            a = 2 * math.pi * k / n
            c, s = math.cos(a), math.sin(a)
            pts.append(Vector((ox + w * math.copysign(abs(c) ** (2 / e), c), y, oz + d * math.copysign(abs(s) ** (2 / e), s))))
        rings.append(pts)
    return bl.loft(name, rings, mat, caps, part=part)


def bar(name, part, a, b, r0, r1, mat, sides=6):
    return bl.tube(name, [a, b], 1.0, mat, sides=sides, sub=1, part=part, taper=(r0, r1))


def curve(name, part, pts, r0, r1, mat, sides=6, sub=2):
    return bl.tube(name, pts, 1.0, mat, sides=sides, sub=sub, part=part, taper=(r0, r1))


def mirror_all(part, to):
    for o in [o for o in bpy.context.scene.collection.objects if o.type == "MESH" and o.get("part") == part and o.name.endswith("_l")]:
        c = bl.mirror(o, "x", o.name[:-2] + "_r")
        c["part"] = to


def materials():
    M = {}
    M["bone"] = bl.mat("so_bone", bl.rgb(98, 104, 116), rough=0.55, bump="brushed", bscale=2.0, bstr=0.3, bevel=0.12, groove=bl.rgb(46, 50, 60), gamount=0.5)
    M["armor"] = bl.mat("so_armor", bl.rgb(44, 116, 220), rough=0.35, bump="hammer", bscale=1.0, bstr=0.2, bevel=0.12, groove=bl.rgb(14, 40, 110), gamount=0.55)
    M["lit"] = bl.mat("so_lit", bl.rgb(96, 176, 250), rough=0.3, bevel=0.1)
    M["dark"] = bl.mat("so_dark", bl.rgb(12, 28, 74), rough=0.6, bevel=0.05)
    M["steel"] = bl.mat("so_steel", bl.rgb(170, 214, 250), metallic=0.7, rough=0.25, bevel=0.1)
    M["glow"] = bl.mat("so_glow", bl.rgb(150, 235, 255), rough=0.3, emit=bl.rgb(120, 230, 255), strength=10.0, bevel=0.0)
    M["hair"] = bl.mat("so_hair", bl.rgb(70, 150, 235), rough=0.4, bump="brushed", bscale=2.4, bstr=0.3, bevel=0.1)
    M["wing"] = bl.mat("so_wing", bl.rgb(60, 140, 232), rough=0.4, emit=bl.rgb(40, 120, 220), strength=1.2, bevel=0.0)
    return M


def hoops(M):
    """Level 1: the rib cage of the anime, a stack of broad notched bone hoops standing round the user."""
    for i in range(5):
        y = 6 + i * 13
        w, d = 22 - abs(i - 1.5) * 1.5, 16 - abs(i - 1.5)
        pts = [(w * math.cos(math.radians(t)), y + 1.5 * math.sin(math.radians(t * 3)), d * math.sin(math.radians(t))) for t in range(0, 361, 30)]
        curve("hoop%d" % i, "torso", pts, 2.6, 2.6, M["bone"], sides=5, sub=1)
        for k in range(4):
            a = math.radians(45 + k * 90)
            bar("hoopknob%d_%d" % (i, k), "torso", (w * math.cos(a), y - 3, d * math.sin(a)), (w * math.cos(a), y + 3, d * math.sin(a)), 3.2, 3.2, M["bone"], 5)


def ribcage(M, st):
    if st == 1:
        hoops(M)
        return
    arm = M["bone"] if st < 3 else M["armor"]
    bl.tube("spine", [(0, 34, -9), (0, 58, -11), (0, 84, -9)], lambda t: 2.5 + 0.8 * abs(math.sin(t * math.pi * 9)), M["bone"], sides=6, sub=3, part="torso")
    for i in range(7):
        y = 44 + i * 6
        w = 14 + 5 * math.sin(math.pi * (i + 0.5) / 7)
        d = 11
        pts = [(w * math.sin(math.radians(t)), y - 3 * (1 - math.cos(math.radians(t))), d * math.cos(math.radians(t)) - 2) for t in range(-140, 141, 35)]
        curve("rib%d" % i, "torso", pts, 1.5, 1.5, M["bone"], sides=5, sub=1)
    sloft("sternum", "torso", [(44, 1.6, 1.2, 0, 8.8), (66, 2.2, 1.4, 0, 9.4), (84, 3.0, 1.6, 0, 8.0)], M["bone"], n=6)
    sloft("pelvis", "torso", [(22, 12, 8, 0, 0), (30, 14, 9, 0, 0), (38, 11, 7, 0, 0)], M["bone"] if st < 4 else M["armor"], n=10)
    for s, n in ((1, "_l"), (-1, "_r")):
        bar("clav" + n, "torso", (0, 86, 7), (s * 20, 89, -1), 1.8, 1.4, M["bone"], 5)


def skull(M, st):
    b = M["bone"] if st < 3 else M["armor"]
    sloft("neck", "head", [(84, 3, 3, 0, -2), (94, 3.4, 3.4, 0, -1)], M["bone"], n=8)
    sloft("cranium", "head", [(94, 4, 5, 0, 0), (98, 8, 8.4, 0, 0), (106, 9, 9, 0, -0.4), (112, 7, 7.5, 0, -0.6), (116, 3, 4, 0, -0.6)], M["bone"] if st < 3 else b, n=12)
    sloft("jaw", "head", [(90, 3, 3, 0, 5), (94, 6, 5, 0, 5.4), (98, 7.4, 6.4, 0, 4.4)], M["bone"], n=10)
    for i in range(5):
        bar("tooth%d" % i, "head", (-4 + i * 2, 96, 10.2), (-4 + i * 2, 93, 10.2), 0.7, 0.3, M["steel"], 4)
    for s, n in ((1, "_l"), (-1, "_r")):
        sloft("eye" + n, "head", [(101, 1.4, 0.5, s * 3.6, 8.9), (102.6, 1.7, 0.8, s * 3.6, 9.2), (104, 1.2, 0.5, s * 3.6, 8.9)], M["glow"], n=6)
    mirror_all("head", "head")


def helmet(M, st):
    sloft("kabuto", "head", [(100, 9.6, 9.8, 0, 0), (108, 10, 10, 0, -0.4), (114, 8, 8.6, 0, -0.6), (118, 3.4, 4, 0, -0.6)], M["armor"], n=12)
    sloft("brow", "head", [(105, 8, 1.4, 0, 9.4), (108, 9, 1.8, 0, 9.4)], M["lit"], n=8)
    sloft("mask", "head", [(92, 4, 1.4, 0, 9.4), (99, 6, 1.6, 0, 9.4)], M["lit"], n=8)


def crown(M):
    """The spiked crown of hair/blades of the reference: a fan of tapering spikes over the head, the middle ones tallest."""
    for i in range(-5, 6):
        h = 26 - abs(i) * 2.4
        a = i * 0.20
        curve("spike%d" % i, "head", [(i * 2.0, 112, -1), (i * 3.2, 112 + h * 0.5, -3 - abs(i) * 0.6), (i * 5.2 + math.sin(a) * 4, 112 + h, -5 - abs(i))], 2.2, 0.2, M["hair"], sides=4, sub=1)
    for i in range(11):
        curve("lock%d" % i, "head", [(-10 + i * 2, 108, -8), (-13 + i * 2.6, 96, -17), (-16 + i * 3.2, 80 - i, -22)], 2.0, 0.3, M["hair"], sides=4, sub=2)


def arms(M, st):
    a = M["bone"] if st < 3 else M["armor"]
    bar("upper_l", "arm_l", (22, 86, 0), (30, 62, 6), 6.5, 5.2, M["bone"] if st < 3 else M["armor"], 6)
    bar("fore_l", "forearm_l", (30, 62, 6), (34, 40, 22), 5.2, 4.0, M["bone"] if st < 3 else M["armor"], 6)
    sloft("hand_l", "forearm_l", [(33, 4.4, 4.4, 34, 25), (40, 5.2, 4.6, 34, 24), (45, 3.8, 3.4, 34, 24)], M["bone"] if st < 3 else M["lit"], n=8)
    for j in range(5):
        bar("fing%d_l" % j, "forearm_l", (31.5 + j * 1.3, 34, 25), (31 + j * 1.6, 29, 30), 0.9, 0.2, M["steel"], 4)
    if st >= 4:
        sloft("vamb_l", "forearm_l", [(46, 6.4, 6.4, 32.4, 15), (58, 6, 6, 31.2, 10)], M["lit"], n=8)
        for k in range(4):                                                                                  # the stacked shoulder plates
            sloft("paul%d_l" % k, "arm_l", [(88 + k * 3.4, 13 - k * 1.4, 11 - k, 26, 0), (91 + k * 3.4, 13.6 - k * 1.4, 11.4 - k, 26, 0)], M["armor"] if k % 2 else M["lit"], n=10)
        for k in range(5):
            bar("pspike%d_l" % k, "arm_l", (19 + k * 4, 99, -6 + k * 3), (18 + k * 5, 112 - k, -8 + k * 4), 1.8, 0.2, M["steel"], 4)
    mirror_all("arm_l", "arm_r")
    mirror_all("forearm_l", "forearm_r")


def chest_armor(M):
    """The grid-plated breastplate of the reference: a front plate and a kusazuri skirt of layered lames."""
    sloft("breast", "torso", [(48, 14, 2.4, 0, 12.4), (66, 16, 2.6, 0, 12.6), (82, 13, 2.2, 0, 11.4)], M["armor"], n=10)
    for i in range(3):
        bar("grid%d" % i, "torso", (-14, 54 + i * 10, 14.4), (14, 54 + i * 10, 14.4), 0.7, 0.7, M["dark"], 4)
    for i in range(3):
        bar("gridv%d" % i, "torso", (-7 + i * 7, 48, 14.4), (-7 + i * 7, 80, 14.4), 0.7, 0.7, M["dark"], 4)
    for k in range(6):
        sloft("skirt%d" % k, "torso", [(36 - k * 3.4, 16 + k * 1.8, 11 + k * 1.3, 0, 1), (39 - k * 3.4, 15 + k * 1.8, 10 + k * 1.3, 0, 1)], M["armor"] if k % 2 else M["lit"], n=16)
    for i in range(9):                                                   # the hanging lames of the kusazuri
        x = -14 + i * 3.5
        sloft("lame%d" % i, "torso", [(14, 1.5, 0.5, x, 15.5 + abs(x) * 0.08), (24, 1.7, 0.6, x, 16.2 + abs(x) * 0.08), (34, 1.4, 0.5, x, 12.8 + abs(x) * 0.08)], M["lit"], n=6)


def sword(M):
    bar("blade", "forearm_r", (-33, 42, 24), (-36, 118, 44), 1.6, 0.4, M["steel"], 4)
    sloft("guard", "forearm_r", [(44, 5, 1.2, -33.4, 25), (45.6, 5, 1.2, -33.4, 25)], M["dark"], n=6)
    bar("grip", "forearm_r", (-32.6, 34, 22.6), (-33, 44, 24.6), 1.5, 1.5, M["dark"], 5)


def legs(M, st):
    arm = M["armor"]
    bar("thigh_l", "leg_l", (11, 30, 0), (30, 16, 12), 8.5, 6.5, arm, 6)
    bar("shin_l", "leg_l", (30, 16, 12), (34, 4, 4), 6.5, 4.8, M["lit"], 6)
    sloft("knee_l", "leg_l", [(12, 4.8, 4.8, 30, 15), (20, 5, 5, 30, 14)], M["steel"], n=8)
    sloft("foot_l", "leg_l", [(0, 4, 8, 34, 6), (4, 4.4, 6, 34, 4)], M["armor"], n=8)
    mirror_all("leg_l", "leg_r")


def wing(M):
    """A big membrane wing (the reference's): a thin sheet with a fringed trailing edge, spars along the leading edge, feather ribs fanning out."""
    outline = [(0, 0), (4, 14), (8, 28), (18, 44), (30, 56), (42, 64), (54, 68), (62, 62), (58, 56), (64, 48), (58, 44), (62, 36), (54, 32), (57, 24), (48, 21), (50, 12), (40, 10), (40, 3), (30, 4), (22, 0), (12, 2)]
    sh = bl.plate("wing_l", [(x, y - 4) for x, y in outline], -0.4, 0.4, M["wing"], part="wing_l")
    bl.move(sh, loc=(10, 78, -12), rot=(-22, -14, 0))
    tips = [(30, 56), (42, 64), (54, 68), (62, 62), (64, 48), (62, 36), (57, 24), (50, 12), (40, 3)]
    for i, (tx, ty) in enumerate(tips):                                   # the spars: a long arm bone along the leading edge, then one feather rib to every tip
        bar("spar%d_l" % i, "wing_l", (10 + 0.2 * i, 76, -12), (10 + tx * 0.95, 78 + ty * 0.9 - 4, -12 - ty * 0.36), 1.6 if i < 3 else 1.0, 0.3, M["lit"], 4)
    for i in range(10):                                                  # the fringe of small feathers along the trailing edge
        tx, ty = 14 + i * 5, 3 + abs(math.sin(i * 0.9)) * 4
        bar("feather%d_l" % i, "wing_l", (10 + tx * 0.95, 76 + ty * 0.9, -12 - ty * 0.36), (10 + tx * 0.95 + 1, 70 + ty * 0.9 - 6, -12 - ty * 0.36 - 3), 1.0, 0.2, M["lit"], 4)
    mirror_all("wing_l", "wing_r")


def tengu(M):
    """Level 5, the Perfect Susano'o's face: the long hooked nose with its nostril slits and the gem on the brow."""
    bar("nose", "head", (0, 98, 9), (0, 94, 24), 2.6, 1.2, M["armor"], 6)
    curve("nosetip", "head", [(0, 94, 24), (0, 91, 27), (0, 86, 26)], 1.2, 0.6, M["lit"], sides=5, sub=1)
    sloft("gem", "head", [(107, 1.6, 0.6, 0, 9.8), (111, 2.8, 0.9, 0, 10.0), (115, 1.6, 0.6, 0, 9.8)], M["glow"], n=6)


def build(stage):
    M = materials()
    ribcage(M, stage)
    if stage >= 2:
        skull(M, stage)
        arms(M, stage)
    if stage >= 3:
        helmet(M, stage)
    if stage >= 4:
        chest_armor(M)
    if stage >= 5:
        crown(M)
        tengu(M)
        wing(M)
    if stage >= 6:
        legs(M, stage)
        sword(M)


def main(argv):
    stage = int(argv[0])
    trial = argv[argv.index("--trial") + 1] if "--trial" in argv else None
    quick = "--quick" in argv
    bl.reset(samples=8 if quick else 20)
    build(stage)
    pv = trial or os.path.join(bl.ROOT, "docs", "previews", "susanoo")
    os.makedirs(pv, exist_ok=True)
    previews = {os.path.join(pv, "s%d_%s.png" % (stage, n)): (yaw, None) for n, yaw in (("front", 0), ("three", 35), ("side", 90), ("back", 180))}
    be.finish_entity("susano_s%d" % stage, RIG, glow=("78E6FF", 0.10, 0.5, 1.0), skin=1024 if not quick else 512, bake=2048 if not quick else 512,
                     out_mesh=trial, out_skin=trial, previews=previews, poses={}, cage=0.25)


if __name__ == "__main__":
    main(sys.argv[1:])

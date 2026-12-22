"""Jean du Vix: the Staff of the Dark Master, made in Blender (owner: "make his staff with Blender, way better"; later: skull head, floating crystals, no side thorns, three variants). Minecraft-looking (square-ish low-poly, pixel bake): a gnarled dark
wooden pole with a slight S bend and bone-and-gold rings, a leather-wrapped grip, an iron ferrule, side thorns swept like the manga art, a head that is a big blocky skull (eye sockets with violet sparks) with seven purple soul crystals floating round it (reworked: claws, caged crystal and charm replaced).
Run: <bvenv>/bin/python -B tools/blender/jean_staff.py --trial DIR [--fast]    Worst case in game: one weapon mesh, far under bl_lib.QUAD_BUDGET; drawing cost only."""
import math, os, sys, tempfile
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bl_lib as bl
from bl_lib import rgb

def box(name, x0, y0, z0, x1, y1, z1, material, part=None):
    v = [(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), (x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)]
    f = [(0, 3, 2, 1), (4, 5, 6, 7), (0, 1, 5, 4), (2, 3, 7, 6), (1, 2, 6, 5), (0, 4, 7, 3)]
    return bl.obj(name, v, f, material, part or name)

K = 2.4                                                                  # a big giant skull (owner picked C and asked for it to be much bigger); faces +z, the way the preview and the hand show the staff

def sk(x, y, z):
    return (x * K, 146 + (y - 147) * K, -z * K)

def sbox(name, x0, y0, z0, x1, y1, z1, material, part=None):
    a, b = sk(x0, y0, z0), sk(x1, y1, z1)
    return box(name, min(a[0], b[0]), min(a[1], b[1]), min(a[2], b[2]), max(a[0], b[0]), max(a[1], b[1]), max(a[2], b[2]), material, part)

def build(out):
    bl.reset(12 if "--fast" in sys.argv else 24)
    wood = bl.mat("wood", rgb(70, 52, 82), rough=0.85, bump="grain", bstr=0.45, bevel=0.4)
    wood_d = bl.mat("wood_d", rgb(40, 30, 52), rough=0.9, bump="grain", bstr=0.4, bevel=0.4)
    claw = bl.mat("claw", rgb(26, 22, 36), metallic=0.3, rough=0.5, bevel=0.3)
    iron = bl.mat("iron", rgb(54, 50, 64), metallic=0.6, rough=0.5, bump="brushed", bstr=0.25, bevel=0.5)
    gold = bl.mat("gold", rgb(214, 170, 70), metallic=0.8, rough=0.35, bevel=0.5)
    bone = bl.mat("bone", rgb(226, 220, 196), rough=0.8, bump="grain", bstr=0.3, bevel=0.5)
    leather = bl.mat("leather", rgb(78, 52, 40), rough=0.9, bump="grain", bstr=0.35, bevel=0.4)
    void = bl.mat("void", rgb(10, 8, 18), rough=0.9, bevel=0.0)
    gem = bl.mat("soul_gem", rgb(84, 28, 200), metallic=0.1, rough=0.05, emit=rgb(112, 44, 245), strength=1.0, bevel=0.1)
    core = bl.mat("soul_core", rgb(214, 180, 255), rough=0.1, emit=rgb(230, 200, 255), strength=2.6, bevel=0.0)
    # the pole: y from 0 to 138, a gentle S bend, thicker in the middle
    S = [(0, 0, 0), (0.8, 30, 0.3), (-0.8, 62, -0.3), (0.6, 96, 0.2), (0, 138, 0)]
    bl.tube("pole", S, 1.0, wood, sides=6, sub=4, part="pole", taper=None)
    pole = bl.tube  # (kept for readability)
    bl.tube("pole_r", S, lambda t: 3.0 + 0.7 * math.sin(math.pi * t), wood, sides=6, sub=5, part="pole")
    bl.lathe("ferrule", [(0.0, -10), (2.6, -2), (3.4, 4), (3.4, 12), (2.8, 14)], iron, sides=6, part="ferrule")
    bl.lathe("grip", [(3.6, 52), (4.0, 54), (4.0, 86), (3.6, 88)], leather, sides=6, part="grip")
    for i, y in enumerate((52, 70, 87)):
        bl.lathe("grip_band%d" % i, [(4.1, y - 1.2), (4.5, y - 0.6), (4.5, y + 0.6), (4.1, y + 1.2)], gold, sides=6, part="bands")
    for i, y in enumerate((24, 104)):
        bl.lathe("bone_ring%d" % i, [(3.6, y - 2.5), (4.6, y - 1.5), (4.6, y + 1.5), (3.6, y + 2.5)], bone, sides=6, part="rings")
    # the head (owner: "make the skull the top part and have purple crystals floating around it"): a real blocky skull on the collar, face to -z, crystals floating round it
    bl.lathe("collar", [(3.0, 134), (5.8, 137), (6.2, 141), (5.4, 144), (3.4, 146)], iron, sides=6, part="collar")
    bl.lathe("collar_gold", [(6.3, 140.6), (6.6, 141.6), (6.3, 142.6)], gold, sides=6, part="bands")
    # the skull is the vanilla Minecraft skeleton-skull shape (owner): a plain cube head (22 x 22 x 22), two square eye sockets, a square nose, a mouth line with teeth; face to +z
    F = 1.4                                                                 # bigger than vanilla but the same proportions
    H = 11.0 * F

    def fbox(name, x0, y0, z0, x1, y1, z1, material, part=None):
        return box(name, x0 * F, 147 + (y0 - 147) * F, z0 * F, x1 * F, 147 + (y1 - 147) * F, z1 * F, material, part)
    fbox("skull_head", -11, 147, -11, 11, 169, 11, bone, "skull")
    for i, sx in enumerate((-1, 1)):
        x0, x1 = (-8.4, -2.9) if sx < 0 else (2.9, 8.4)
        fbox("skull_socket%d" % i, x0, 158.0, 11 - 0.4, x1, 163.5, 11 + 0.5, void, "skull")
        cx = (x0 + x1) / 2
        fbox("skull_spark%d" % i, cx - 1.3, 159.3, 11 + 0.45, cx + 1.3, 161.9, 11 + 0.75, core, "skull_spark")
    fbox("skull_nose", -1.4, 154.0, 11 - 0.4, 1.4, 157.0, 11 + 0.5, void, "skull")
    fbox("skull_mouth", -6.4, 148.8, 11 - 0.4, 6.4, 152.0, 11 + 0.5, void, "skull")
    for i in range(4):                                                      # four teeth across the mouth
        x = -5.4 + i * 2.8
        fbox("skull_tooth%d" % i, x, 148.8, 11 + 0.45, x + 1.6, 152.0, 11 + 0.85, bone, "skull")
    fbox("skull_brow_l", -9.2, 164.2, 11 - 0.1, -2.2, 165.4, 11 + 0.35, bone, "skull")
    fbox("skull_brow_r", 2.2, 164.2, 11 - 0.1, 9.2, 165.4, 11 + 0.35, bone, "skull")
    # violet soul crystals floating round the skull (no claws, no cage). Three owner-requested variants: --variant A (scattered), B (a halo ring), C (tiers and a gold crown)
    V = sys.argv[sys.argv.index("--variant") + 1] if "--variant" in sys.argv else "A"
    if V == "B":                                                            # a halo: six crystals on a ring round the head, two tall ones above
        ring = [(math.cos(i * math.pi / 3) * 17, 160 + 2.0 * math.sin(i * 1.7), math.sin(i * math.pi / 3) * 17, 3.4, 2.0) for i in range(6)]
        crystals = ring + [(0, 184, 0, 4.2, 3.2), (0, 193, 0, 2.2, 1.6)]
    elif V == "C":                                                          # tiers: three high, three low, one big in front-left, and a gold crown band on the skull
        crystals = [(14, 182, 6, 3.6, 2.4), (-13, 186, -5, 3.0, 2.0), (2, 192, -12, 2.6, 1.8), (-17, 158, 8, 4.4, 2.8), (18, 150, -5, 3.8, 2.4), (-9, 146, -16, 2.8, 1.8), (20, 168, 12, 2.6, 1.6)]
        fbox("skull_crown", -11.6, 166.4, -11.6, 11.6, 168.6, 11.6, gold, "bands")
    else:
        crystals = [(17, 156, 4, 4.6, 2.4), (-16, 166, 7, 4.0, 2.2), (11, 178, -12, 3.4, 2.0), (-12, 150, -14, 3.0, 1.8), (6, 186, 10, 2.6, 1.6), (-19, 178, -5, 2.4, 1.5), (18, 140, -9, 2.2, 1.4)]
    crystals = [(x * 1.6, 147 + (y - 147) * 1.6, z * 1.6, r * 1.15, d * 1.15) for (x, y, z, r, d) in crystals]
    for i, (x, y, z, r, d) in enumerate(crystals):
        bl.gem("crystal%d" % i, r, gem, center=(x, y, z), depth=d, crown=0.8, sides=6 if i % 2 == 0 else 4, axis="y", part="crystals")
    cx, cy, cz = crystals[0][:3]
    bl.gem("crystal_core", 2.6, core, center=(cx, cy, cz), depth=1.8, crown=0.7, sides=6, axis="y", part="gem_core")
    hdr = os.path.join(tempfile.gettempdir(), "dark_master_staff_header.txt")
    with open(hdr, "w") as fh:
        fh.write("place 0.00000 0.00000 45.000 0.008000 0.000\ngrip 0.400\nglow FFFFFF 0.14 0.45 1.0\n")
    return bl.finish("dark_master_staff", glow=("FFFFFF", 0.14, 0.45, 1.0), header_from=hdr, **out)

if __name__ == "__main__":
    a = sys.argv; trial = a[a.index("--trial") + 1] if "--trial" in a else None
    assert trial, "pass --trial DIR (nothing is written into the mod)"
    os.makedirs(trial, exist_ok=True)
    mesh, atlas, stats = build(dict(out_mesh=trial, out_skin=trial, preview=os.path.join(trial, "dark_master_staff_preview.png")))
    import mesh_lib as ml
    ml.preview(mesh, None, os.path.join(trial, "head_closeup.png"), atlas=atlas, normals="vertex", views=("profile", "edge", "back", "three_quarter"), focus=(134, 200))   # the head only, from four sides
    print(stats)

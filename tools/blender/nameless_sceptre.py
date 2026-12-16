"""Nameless (the Lich): the Hollow Sovereign's Sceptre, made in Blender (owner: staff in Blender). Minecraft-looking: square shaft, blocky skull, stepped horns,
cut gem; baked skin 512. NOT wired (no weapon registered); mesh + skin + preview go to --trial DIR only.
Run: <bvenv>/bin/python -B tools/blender/nameless_sceptre.py --trial DIR [--fast]
Worst case in game: one weapon mesh, far under bl_lib.QUAD_BUDGET; drawing cost only."""
import math, os, sys, tempfile
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bl_lib as bl
from bl_lib import rgb

def box(name, x0, y0, z0, x1, y1, z1, material, part=None):
    v = [(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), (x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)]
    f = [(0, 3, 2, 1), (4, 5, 6, 7), (0, 1, 5, 4), (2, 3, 7, 6), (1, 2, 6, 5), (0, 4, 7, 3)]
    return bl.obj(name, v, f, material, part or name)

def build(out):
    bl.reset(12 if "--fast" in sys.argv else 24)
    iron = bl.mat("iron", rgb(48, 44, 56), metallic=0.6, rough=0.55, bump="brushed", bstr=0.25, bevel=0.5)
    bone = bl.mat("bone", rgb(214, 206, 178), rough=0.8, bump="grain", bstr=0.3, bevel=0.5)
    bone_d = bl.mat("bone_d", rgb(150, 142, 120), rough=0.85, bevel=0.5)
    gold = bl.mat("gold", rgb(176, 148, 80), metallic=0.8, rough=0.4, bevel=0.5)
    void = bl.mat("void", rgb(10, 8, 18), rough=0.9, bevel=0.0)
    red = bl.mat("red", rgb(240, 58, 74), emit=rgb(255, 60, 80), strength=2.2, bevel=0.0)
    vio = bl.mat("violet", rgb(170, 90, 255), metallic=0.2, rough=0.1, emit=rgb(170, 90, 255), strength=1.6, bevel=0.2)
    sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "blockbench", "nameless"))
    import sceptre_spec as sp                                               # one box list shared with the Blockbench preview
    M = dict(iron=iron, bone=bone, bone_d=bone_d, tooth=bone, gold=gold, void=void, red=red, violet=vio)
    for n, part, m, (x0, y0, z0), (x1, y1, z1) in sp.boxes():
        box(n, x0, y0, z0, x1, y1, z1, M[m], part)
    # the gem (owner: remake as a real magical gem): a tall faceted soul crystal (6 sides, long pavilion) with a bright core, three orbiting shards, in a deep violet that stays violet after the bake
    gem = bl.mat("soul_gem", rgb(88, 36, 200), metallic=0.1, rough=0.05, emit=rgb(120, 60, 255), strength=1.1, bevel=0.1)
    core = bl.mat("soul_core", rgb(190, 150, 255), rough=0.1, emit=rgb(215, 180, 255), strength=2.4, bevel=0.0)
    cx, cy, cz = sp.GEM["center"]
    bl.gem("gem", sp.GEM["r"], gem, center=(cx, cy, cz), depth=2.3, crown=0.9, sides=6, axis="y", part="gem")
    bl.gem("gem_core", sp.GEM["r"] * 0.42, core, center=(cx, cy + 1, cz), depth=2.0, crown=0.8, sides=6, axis="y", part="gem_core")
    for i, (x, y, z) in enumerate(((17, cy - 12, 6), (-15, cy + 8, -9), (5, cy + 22, 15))):
        bl.gem("shard%d" % i, 3.6, gem, center=(cx + x, y, cz + z), depth=1.8, crown=0.6, sides=4, axis="y", part="shards")
    hdr = os.path.join(tempfile.gettempdir(), "nameless_sceptre_header.txt")
    with open(hdr, "w") as fh:                                              # place on the sprite, grip share (hand at the bone-wrapped grip), glow pulse
        fh.write("place 0.00000 0.00000 45.000 0.008000 0.000\ngrip 0.310\nglow FFFFFF 0.14 0.45 1.0\n")
    return bl.finish("nameless_sceptre", glow=("FFFFFF", 0.14, 0.45, 1.0), header_from=hdr, **out)

if __name__ == "__main__":
    a = sys.argv; trial = a[a.index("--trial") + 1] if "--trial" in a else None
    assert trial, "pass --trial DIR (nothing is written into the mod)"
    os.makedirs(trial, exist_ok=True)
    mesh, atlas, stats = build(dict(out_mesh=trial, out_skin=trial, preview=os.path.join(trial, "nameless_sceptre_preview.png")))
    print(stats)

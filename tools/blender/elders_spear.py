"""The Elder's Spear (floor 8 of the Floating Island, the Elder Zombie Greater Spearer), made in Blender. Minecraft-looking low poly with a pixel bake: a long dark wooden shaft with rust-red wraps and
bone rings, a broad leaf-shaped black iron blade with a notched edge and a dull red glow in the fuller, a short side barb, a tattered red ribbon, a heavy chain looped round the shaft below the head, and a spiked butt.
Run: <bvenv>/bin/python -B tools/blender/elders_spear.py --trial DIR [--fast]   Worst case in game: one weapon mesh, far under bl_lib.QUAD_BUDGET; drawing cost only."""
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
    wood = bl.mat("wood", rgb(72, 54, 46), rough=0.85, bump="grain", bstr=0.45, bevel=0.4)
    iron = bl.mat("iron", rgb(46, 44, 54), metallic=0.7, rough=0.5, bump="brushed", bstr=0.3, bevel=0.5)
    iron_l = bl.mat("iron_l", rgb(86, 82, 98), metallic=0.7, rough=0.4, bevel=0.5)
    bone = bl.mat("bone", rgb(220, 212, 186), rough=0.8, bevel=0.5)
    rust = bl.mat("rust", rgb(150, 52, 38), rough=0.9, bump="grain", bstr=0.3, bevel=0.3)
    cloth = bl.mat("cloth", rgb(170, 40, 40), rough=0.95, bevel=0.0)
    chain = bl.mat("chain", rgb(78, 74, 86), metallic=0.8, rough=0.5, bevel=0.3)
    glow = bl.mat("glow", rgb(190, 40, 40), emit=rgb(220, 50, 40), strength=1.4, bevel=0.0)
    # the shaft: y 0..150, a slight bend, square-ish low poly
    S = [(0, 0, 0), (0.5, 40, 0.2), (-0.4, 90, -0.2), (0, 150, 0)]
    bl.tube("shaft", S, lambda t: 2.7, wood, sides=6, sub=4, part="shaft")
    for i, y in enumerate((20, 52, 110)):
        bl.lathe("wrap%d" % i, [(2.9, y - 4), (3.4, y - 3), (3.4, y + 3), (2.9, y + 4)], rust, sides=6, part="wraps")
    for i, y in enumerate((34, 132)):
        bl.lathe("ring%d" % i, [(2.9, y - 2), (3.8, y - 1.2), (3.8, y + 1.2), (2.9, y + 2)], bone, sides=6, part="rings")
    bl.lathe("butt", [(0.0, -14), (1.4, -8), (3.0, -2), (3.0, 4)], iron, sides=6, part="butt")
    # the head: a socket, a broad leaf blade (hexagonal section tapering to a point), a fuller with a red glow, a side barb
    bl.lathe("socket", [(2.8, 146), (4.6, 150), (4.8, 158), (3.4, 162)], iron_l, sides=6, part="socket")
    sec = bl.lozenge(7.4, 1.6, flat=4.0)
    rings = [bl.ring(160, sec, 0.55, 1.0), bl.ring(176, sec, 1.0, 1.0), bl.ring(196, sec, 0.95, 0.95), bl.ring(222, sec, 0.5, 0.7), bl.ring(240, sec, 0.05, 0.2)]
    bl.loft("blade", rings, iron, caps=(True, True), part="blade")
    box("fuller", -0.9, 164, -1.9, 0.9, 222, 1.9, glow, "fuller")
    for i, (y, s) in enumerate(((184, 1), (200, -1), (212, 1))):                        # notches (small dark teeth on the edge)
        box("notch%d" % i, s * 6.6 - 1.2, y, -1.0, s * 6.6 + 1.2, y + 3.0, 1.0, iron_l, "notches")
    bl.tube("barb", [(5, 164, 0), (12, 168, 0), (15, 176, 0)], 1.0, iron, sides=4, sub=3, part="barb", taper=(2.0, 0.4))
    # a heavy chain looped round the shaft under the head, hanging down one side (a few links as boxes)
    for i in range(7):
        a = i * 0.9
        box("link%d" % i, 3.6 * math.cos(a) - 1.6, 138 - i * 4.2, 3.6 * math.sin(a) - 1.6, 3.6 * math.cos(a) + 1.6, 140.4 - i * 4.2, 3.6 * math.sin(a) + 1.6, chain, "chain")
    for i in range(4):
        box("hang%d" % i, 8 - 1.6, 112 - i * 5.0, -1.6, 8 + 1.6, 114.4 - i * 5.0, 1.6, chain, "chain")
    # a tattered red ribbon tied below the head
    bl.tube("ribbon", [(3, 150, 0), (10, 140, 3), (14, 128, 5), (12, 114, 8)], 1.0, cloth, sides=4, sub=3, part="ribbon", taper=(1.8, 0.6))
    hdr = os.path.join(tempfile.gettempdir(), "elders_spear_header.txt")
    with open(hdr, "w") as fh:
        fh.write("place 0.00000 0.00000 45.000 0.008000 0.000\ngrip 0.300\nglow FFFFFF 0.14 0.45 1.0\n")
    return bl.finish("elders_spear", glow=("FFFFFF", 0.14, 0.45, 1.0), header_from=hdr, **out)

if __name__ == "__main__":
    a = sys.argv; trial = a[a.index("--trial") + 1] if "--trial" in a else None
    assert trial, "pass --trial DIR (nothing is written into the mod)"
    os.makedirs(trial, exist_ok=True)
    mesh, atlas, stats = build(dict(out_mesh=trial, out_skin=trial, preview=os.path.join(trial, "elders_spear_preview.png")))
    print(stats)

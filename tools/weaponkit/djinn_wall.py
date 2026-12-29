"""All full-size Djinn weapons on one picture, butt down, cutting edge (-x) to the left, the Djinn's name on top.   python -B djinn_wall.py <out.png> [model dir]   (no dir = what the mod has now)"""
import glob, os, sys
from multiprocessing import Pool
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.dont_write_bytecode = True
from arms import V, A, np
from PIL import Image, ImageDraw, ImageFont
ORDER = "baal amon vinea focalor zagan zepar paimon valefor vepar agares crocell vassago furfur barbatos gusion dantalion alloces glasya_labolas belial belial_scythe marchosias sitri bifron bael shax buer andrealphus kimaris amdusias decarabia seere andromalius haagenti furcas balam camio murmur".split()
CW, CH, COLS = 300, 620, 10


def cell(a):
    i, d = a; mesh = os.path.join(d, "djinn_weapon_%s.txt" % i) if d else os.path.join(V.A, "weapon_meshes/djinn_weapon_%s.txt" % i)
    skin = mesh[:-4] if d else os.path.join(V.A, "textures/entity/weapon/djinn_weapon_%s" % i)
    m = V.load(mesh); ly, P, _, _ = m["quads"]; q = P[ly == 0]; span = max(np.ptp(q[..., 1]), np.ptp(q[..., 0]) * CH / CW) * m["place"][3] * .7 * 1.1
    im = A.side(m, skin, .7, CH, CW, span, bg=V.DARK).rotate(90, expand=True).transpose(Image.FLIP_LEFT_RIGHT)      # the camera looks from behind: turned so the edge is on the left
    o = Image.new("RGB", (CW, CH + 34), (14, 15, 23)); o.paste(im, (0, 34))
    ImageDraw.Draw(o).text((10, 6), i.upper().replace("_", "-"), font=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 19), fill=(255, 214, 110)); return o


if __name__ == "__main__":
    d = sys.argv[2] if len(sys.argv) > 2 else None; ids = [i for i in ORDER if not d or os.path.exists(os.path.join(d, "djinn_weapon_%s.txt" % i))]
    with Pool(3) as p: got = p.map(cell, [(i, d) for i in ids])
    rows = (len(got) + COLS - 1) // COLS; W = Image.new("RGB", (COLS * CW, rows * (CH + 34)))
    for k, im in enumerate(got): W.paste(im, (k % COLS * CW, k // COLS * (CH + 34)))
    W.save(sys.argv[1])

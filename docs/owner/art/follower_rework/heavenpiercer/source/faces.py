"""The face variants side by side: python3 -B faces.py  -> ../face_variants.png. Leaves the chosen face in ../model/."""
import build_look as B
from sheets import *
T = []
for k in B.FACES:
    B.skin(k); B.parts(k); f = rest(); T += [(f"{k}{' (chosen)' if k == B.FACE else ''}", tile(f, 480, 480, 0, 3, 1.0, (0, 1.72, 0), {"arm_r": [0, 6, 0]}, False))]
    im = tile(f, 480, 240, 0, 3, 2.6, (0, 1.5, 0), {"arm_r": [0, 6, 0]}, False); T[-1][1].paste(im.resize((160, 80)), (316, 396))
B.skin(); B.parts(); P.sheet(T, 4, "Heavenpiercer: four faces", "Small inset: about the size on the screen.").save(os.path.join(HERE, "..", "face_variants.png"))

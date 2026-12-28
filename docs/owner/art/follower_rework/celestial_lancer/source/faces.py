"""The face variants side by side: python3 -B faces.py <out.png>. Leaves the chosen face in ../model/."""
import sys
out = sys.argv[1]; sys.argv[1:] = ["none"]
import build_look as B
from sheets import *
T = []
for k in B.FACES:
    B.skin(k); f = P.Follower(at("after.json")); im = tile(f, 480, 480, 0, 3, .85, (0, 1.78, 0), {"arm_r": [0, 6, 0]}, False); im.paste(tile(f, 480, 480, 20, 5, 2.6, (0, 1.4, 0), {"arm_r": [0, 6, 0]}, False).resize((160, 160)), (316, 316)); T.append((k + (" (chosen)" if k == B.FACE else ""), im))
B.skin(); P.sheet(T, 4, "Celestial Lancer: faces", "").save(out)

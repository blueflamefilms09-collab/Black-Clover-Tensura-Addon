"""Copies the current emberwake_staff_v2 (another job's work) so these sheets stay stable, and rewrites it for the preview tool, which only knows body and layer 2 (glow):
layers 4 and 5 (runes, halo, sparks: body AND glow in the game) are written twice; the four stand-in fire quads go into the glow picture. Run: python3 -B snapshot.py"""
import os
import numpy as np
from PIL import Image
H = os.path.dirname(os.path.abspath(__file__)); S = os.path.join(H, "..", "..", "..", "weapons", "emberwake_staff_v2", "model"); N = "emberwake_staff"
L = open(f"{S}/{N}.txt").read().splitlines(); g = Image.open(f"{S}/{N}_glow.png").convert("RGBA"); Image.open(f"{S}/{N}.png").save(f"{H}/{N}.png"); k = g.width // 128; a = np.asarray(g)[..., 3]
used = np.zeros((128, 128), bool)
for l in L:                                                    # texels any quad reads
    v = l.split()
    if v[0] == "q": u = np.array(v[2:22], float).reshape(4, 5)[:, 3:]; x0, y0 = np.floor(u.min(0)).astype(int); x1, y1 = np.ceil(u.max(0)).astype(int); used[y0:y1 + 1, x0:x1 + 1] = True
x, y = next((x, y) for y in range(0, 112) for x in range(0, 112) if not used[y:y + 16, x:x + 16].any())
f = Image.open(f"{S}/standin_fire_0.png").convert("RGBA"); f = f.crop((0, 0, f.width, f.width)).resize((16 * k, 16 * k), 0); g.paste(f, (x * k, y * k)); g.save(f"{H}/{N}_glow.png")
out = L + [" ".join(["q", "2"] + l.split()[2:]) for l in L if l.split()[0] == "q" and l.split()[1] in "45"]
for l in open(f"{S}/fire_quads.txt"):
    v = l.split()
    if v[0] == "fire":
        q = [float(t) for t in v[2:22]]
        for i in range(4): q[i * 5 + 3] += x; q[i * 5 + 4] += y
        out.append("q 2 " + " ".join(map(str, q)) + " 0 1 0")
open(f"{H}/{N}.txt", "w").write("\n".join(out) + "\n")
ys = [float(t) for l in L if l[0] == "q" and int(l.split()[1]) < 3 for t in np.array(l.split()[2:22]).reshape(4, 5)[:, 1]]; grip = next(float(l.split()[2]) for l in L if l.startswith("gripxyz")); sc = next(float(l.split()[4]) for l in L if l.startswith("place"))
hi = max(ys + [float(t) for l in out if l.startswith("q 2") for t in np.array(l.split()[2:22]).reshape(4, 5)[:, 1]])
print("length", round((hi - min(ys)) * sc * .8518, 3), "grip", round((grip - min(ys)) / (hi - min(ys)), 4), "quads", sum(l[0] == "q" for l in out))

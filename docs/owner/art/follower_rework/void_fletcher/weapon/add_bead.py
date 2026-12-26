"""Puts the white bead of the shipped Nightfall's Reach back on the string of the four preview meshes (8 quads each). Script-made. Safe to run twice."""
import os; HERE = os.path.dirname(os.path.abspath(__file__)); from PIL import Image
im = Image.open(os.path.join(HERE, "nightfalls_reach.png")).convert("RGBA"); W, H = im.size
def rows(p): return [l for l in open(p).read().split("\n")]
for n in ("", "_pull1", "_pull2", "_pull3"):
    p = os.path.join(HERE, f"nightfalls_reach{n}.txt"); L = rows(p)
    if any(l.startswith("# bead") for l in L): continue
    P = [[float(x) for x in l.split()[2 + 5 * i:7 + 5 * i]] for l in L if l.startswith("q 0 ") for i in range(4)]
    z = min(v[2] for v in P if abs(v[1]) < 4 and abs(v[0]) < .5) + .17                # the string at the nocking point
    u, w = max(((v[3], v[4]) for v in P), key=lambda t: sum(im.getpixel((min(W - 1, int(t[0] * W / 128)), min(H - 1, int(t[1] * H / 128))))[:3]))
    r, out = .85, []
    for a in (1, -1):
        for b in (1, -1):
            for c in (1, -1):
                t = [(a * r, 0, z), (0, b * r * 1.3, z), (0, 0, z + c * r)]; t = t if a * b * c > 0 else [t[1], t[0], t[2]]; t.append(t[2])
                out.append("q 0 " + " ".join(f"{x:.3f} {y:.3f} {q:.3f} {u:.3f} {w:.3f}" for x, y, q in t) + f" {a*.577:.3f} {b*.577:.3f} {c*.577:.3f}")
    open(p, "w").write("\n".join([l for l in L if l] + ["# bead"] + out) + "\n"); print(n or "rest", "bead at z", round(z, 2))

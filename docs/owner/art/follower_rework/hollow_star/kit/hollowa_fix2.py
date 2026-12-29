"""Constellation Snare, second version: the one link its silver chains are made of (from nail to nail, and round the ankles of the foes), modelled in Blender. Drawn many times by HollowAMoves.snare.
  <python with bpy> hollowa_fix2.py <HollowAModels2.java to write> <magic_kit_hollowa.png, read only>
Helpers and bake are read from hollowa_kit.py, which is not changed; saves hollowa_fix2.blend beside this file. Blocks; the link's middle is the origin, it is long along y and flat across z."""
import os
HERE = os.path.dirname(os.path.abspath(__file__)); K = open(os.path.join(HERE, "hollowa_kit.py"), encoding="utf8").read(); exec(K[:K.index("# ================================================================== DEAD STAR BOLT")])
# six bars of three sides each: a ridge outside, two bevels that meet inside; the ends are bent, so the next link hangs in them
ring_ = [(.17, -.21), (.17, .21), (0, .39), (-.17, .21), (-.17, -.21), (0, -.39)]
def sect(i): x, y = ring_[i % 6]; o = unit(V(x, y * .8, 0)); c = V(x, y, 0); return [c + o * .075, c - o * .045 + V(0, 0, .062), c - o * .045 - V(0, 0, .062)]
for i in range(6):
    a, b = sect(i), sect(i + 1); m = sum(a + b) / 6
    for j, tone in ((0, 1.35), (1, .62), (2, 1.35)):
        f = [a[j], b[j], b[(j + 1) % 3], a[(j + 1) % 3]]; f = f if np.cross(f[2] - f[0], f[3] - f[1]) @ (sum(f) / 4 - m) > 0 else f[::-1]; face(f, "silver", W * tone * (1.08 if i in (1, 2) else .96), METAL, 24)
done("chain", .05, .8)
exec(K[K.index("TAIL = TAIL.replace"):].replace("hollowa_kit.blend", "hollowa_fix2.blend").replace("HollowAModels", "HollowAModels2").replace("The solid things of nine newer attacks", "The chain of Constellation Snare, second version,").replace("kit/hollowa_kit.py", "kit/hollowa_fix2.py"))

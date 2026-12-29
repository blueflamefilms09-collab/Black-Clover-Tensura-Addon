"""Where both gauntlets are at every tick of the seven attacks, for the lightning that crawls over them: writes SparkwrightHands.java out of the poses in ../effects.
  python3 -B hands.py <SparkwrightHands.java to write>
Per tick and hand 12 numbers: the place of the glove's mesh zero (the end of the bare hand) and its three axes for one block: x across the fingers, y to the fingertips, z out of the palm (gauntlet() in ../weapon/make_gauntlets.py). 32 mesh units = 1 block."""
import base64, gzip, importlib, math, os, struct, sys
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [os.path.join(HERE, "..", "effects"), os.path.join(HERE, "..", "..", "_tool")]
import preview as P
V = lambda *a: np.array(a, float); M = np.stack([V(0, 0, 1), V(0, -1, 0), V(1, 0, 0)], 1); REST = {"arm_r": (84, 0, -2), "arm_l": (43, 0, 8)}
MOVES = ("test_discharge", "twin_coils", "magnet_trick", "loose_screws", "short_circuit", "spring_boots", "overcharged_orb")
PIVOT = {"arm_r": V(-5, 22, 0), "arm_l": V(5, 22, 0)}; ROOT = {"arm_r": V(-6, 12, 0), "arm_l": V(6, 12, 0)}
def turn(l, p): a, b, c = p; return P.turn([a, b, c] if l == "arm_r" else [a, -b, -c])
def frame(l, pose, lift=0.):
    T = turn(l, pose); return (T @ (ROOT[l] - PIVOT[l]) + PIVOT[l]) / 16 + V(0, lift, 0), T @ M
def spark(): return sum(o + A @ V(0, 3.5, 0) / 32 for o, A in (frame(l, REST[l]) for l in REST)) / 2
def palm(l): o, A = frame(l, REST[l]); q = A.T @ (spark() - o); return math.atan2(q[0], q[2]), q * 32
def glove(l, pose, lift):
    """the axes turned so that z comes out of the palm"""
    o, A = frame(l, pose, lift); d = palm(l)[0]; c, s = math.cos(d), math.sin(d); return o, A @ np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
if __name__ == "__main__":
    for l in REST: d, q = palm(l); print(l, "ball in the glove's own space", (0, round(q[1], 3), round(math.hypot(q[0], q[2]), 3)))
    L = ["package com.newuniverse.nusmp.vfx.client.follower.magic;", "", "/** Where the Sparkwright's gauntlets are at every tick of their attacks. Written by docs/owner/art/follower_rework/sparkwright/kit/hands.py out of the poses, do not change by hand. 24 shorts a tick (thousandths): right, left; each place, x, y, z. */", "final class SparkwrightHands {", "    private SparkwrightHands() {}", ""]
    for n in MOVES:
        e = importlib.import_module(n); rows = []
        for t in range(e.DURATION + 2):
            p = e.pose(float(min(t, e.DURATION))); lift = p.get("root", (0,))[0]
            for l in REST: o, A = glove(l, p[l], lift); rows += [*o, *A.T.ravel()]
        s = base64.b64encode(gzip.compress(struct.pack(f">{len(rows)}h", *(int(round(1000 * x)) for x in rows)), 9, mtime=0)).decode()
        L.append(f"    static final float[] {n.upper()} = read({len(rows)}, " + "\n        + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
    L += ["", "    private static float[] read(int n, String s) {", "        try (var in = new java.io.DataInputStream(new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(java.util.Base64.getDecoder().decode(s))))) {", "            float[] a = new float[n];", "            for (int i = 0; i < n; i++) a[i] = in.readShort() / 1000f;", "            return a;", "        } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }", "    }", "}"]
    open(sys.argv[1], "w", encoding="utf8").write("\n".join(L) + "\n")

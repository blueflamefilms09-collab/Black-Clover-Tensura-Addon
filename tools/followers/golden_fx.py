"""Writes src/test/resources/follower_fx_golden.txt: what the approved python effects draw (faces, their total area, light spots) at two moments from two sides. FollowerFxTest plays the baked files in Java and compares.
python3 -B tools/followers/golden_fx.py   (after bake_fx.py)"""
import importlib.util, math, os, subprocess, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bake_fx as b, numpy as np
OUT = os.path.join(b.ROOT, "src", "test", "resources", "follower_fx_golden.txt")
def one(name):
    path = os.path.join(b.ART, b.E[name][0]); sys.path.insert(0, os.path.dirname(path)); e = b.P.load(path); move = -e.STAND[2] if name == "sovereign_sword_rain" else 0; peak = 0
    if name in b.ARCHERS: sys.path.insert(0, os.path.join(b.ART, "_archers")); import archer; archer.ready(name, e)
    for t in sorted({e.DURATION // 3, e.DURATION * 2 // 3}):
        for eye in ((9., 5., -7.), (-14., 3., 21.)):
            m = b.P.Fx((eye[0], eye[1], eye[2] - move)); e.effect(m, float(t)); area = sum(.5 * np.linalg.norm(np.cross(p[2] - p[0], p[3] - p[1])) for _, p, _ in m.quads); light = sum(c[:, :3].mean() for _, _, c in m.quads) / max(1, len(m.quads))
            print(name, t, *eye, len(m.quads), f"{area:.2f}", f"{light:.1f}", len({id(h[1]) for h in m.halos}))
if __name__ == "__main__":
    if len(sys.argv) > 1: one(sys.argv[1])
    else:
        from concurrent.futures import ThreadPoolExecutor
        names = [n for n in b.E if not os.path.exists(os.path.join(b.ART, "magic", n + ".fx.gz")) and not b.E[n][0].startswith("v3/magic")]      # the flowing magic is drawn by Java: the file holds the movement and what stays solid
        with ThreadPoolExecutor(6) as p: r = list(p.map(lambda n: subprocess.run([sys.executable, "-B", os.path.abspath(__file__), n], capture_output=True, text=True), names))
        for n, x in zip(names, r): assert x.returncode == 0, (n, x.stderr[-800:])
        os.makedirs(os.path.dirname(OUT), exist_ok=True); open(OUT, "w").write("".join(x.stdout for x in r)); print("wrote", OUT, sum(x.stdout.count("\n") for x in r))

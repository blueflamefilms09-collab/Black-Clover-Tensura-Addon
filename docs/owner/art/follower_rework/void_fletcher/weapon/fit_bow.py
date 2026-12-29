"""Takes today's Nightfall's Reach from weapons/gear_lower_ranks/meshes (scripted there with the Blender Python module) and fits it to her: python3 -B weapon/fit_bow.py
Only three things change, no part is added or left out: the bow is rolled about its own long axis (string beside the forearm, not through it), the `place` scale gives 1.2 blocks so that BowSize brings it
to 1.35 in the hand, and the `glow` line is dimmer. The grip point stays 0 0 0."""
import math, os, shutil
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.join(HERE, "..", "..", "weapons", "gear_lower_ranks", "meshes")
ROLL = {"": 42, "_pull1": 28, "_pull2": 14, "_pull3": 0}              # degrees; she turns the bow upright as she draws
HALF, SCALE = 33.665, 1.2 / 67.33
for s, deg in ROLL.items():
    c, n = math.cos(math.radians(deg)), math.sin(math.radians(deg)); r = lambda x, z: (x * c - z * n, x * n + z * c); out = []
    for line in open(os.path.join(SRC, f"nightfalls_reach{s}.txt")):
        v = line.split()
        if v and v[0] == "place": o = .5 + HALF * SCALE * math.sqrt(.5); line = f"place {o:.5f} {o:.5f} 225.000 {SCALE:.6f} {v[5]}\n"
        elif v and v[0] == "glow": line = f"glow {v[1]} 0.05 0.30 0.50\n"                    # colour, speed, lowest, highest (WeaponRenderer); was 0.08 0.62 1.0
        elif v and v[0] == "orbit":
            f = list(map(float, v[2:8])); f[0], f[2] = r(f[0], f[2]); f[3], f[5] = r(f[3], f[5]); line = " ".join(v[:2] + [f"{x:.4f}" for x in f] + v[8:]) + "\n"
        elif v and v[0] == "q":
            f = list(map(float, v[2:]))
            for i in (0, 5, 10, 15, 20): f[i], f[i + 2] = r(f[i], f[i + 2])
            line = " ".join(v[:2] + [f"{x:.3f}" for x in f]) + "\n"
        else: assert not v or v[0] in ("#", "grip", "gripxyz", "orient"), v[:3]
        out.append(line)
    open(os.path.join(HERE, f"nightfalls_reach{s}.txt"), "w").writelines(out)
for t in ("", "_glow"): shutil.copy(os.path.join(SRC, f"nightfalls_reach{t}.png"), HERE)

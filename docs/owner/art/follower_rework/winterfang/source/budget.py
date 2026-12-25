"""Quads per tick of every effect from 12 sides; fails over 300 (the signature budget in ../../STANDARD.md)."""
import math, os, sys
sys.dont_write_bytecode = True; H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(H, "..", "..", "_tool"))
import preview as P
for n in ("white_hunt", "hoarfrost_leap", "maw_bite"):
    e = P.load(os.path.join(H, "..", "effects", n + ".py")); q = [max(P.build(e, t, 15 * P.unit((math.sin(a), h, math.cos(a)))).count() for a in [math.tau * k / 6 for k in range(6)] for h in (.12, .7)) for t in range(e.DURATION + 1)]
    print(n, "peak", max(q), "at tick", q.index(max(q)), "| shown ticks", {t: q[t] for t in e.MOMENTS}, "| last tick", q[-1]); assert max(q) <= 300, "over the signature budget"

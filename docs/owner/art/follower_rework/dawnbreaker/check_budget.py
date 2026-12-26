"""Self-check: the true peak of every effect from 24 places at half-tick steps (the sheet looks from 4). python3 -B check_budget.py [name]"""
import math, os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path[:0] = [D, os.path.join(D, "..", "_tool")]
import preview as P
for n in sys.argv[1:] or ("eternal_daybreak", "aegis_of_morning", "judgement_beam"):
    e = P.load(os.path.join(D, f"fx_{n}.py")); c = P.V(e.CENTER) * (1, 0, 1); eyes = [c + P.V(math.sin(a) * d, h, math.cos(a) * d) for a in [k * math.pi / 3 + .1 for k in range(6)] for h in (1.6, 8) for d in (6, 16)]
    r = [max((m.count(), len(m.halos)) for m in (P.build(e, t / 2, eye) for eye in eyes)) for t in range(e.DURATION * 2 + 1)]
    peak = max(r); print(n, "peak", peak[0], "quads at tick", r.index(peak) / 2, "| at the shown moments", [r[t * 2][0] for t in e.MOMENTS], "| at the end", r[-1][0], "| halos", max(h for _, h in r), flush=True)
    assert peak[0] <= 300 and max(h for _, h in r) <= 4, n

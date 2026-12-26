"""Self-check: the true peak of every effect from 24 places at half-tick steps (the sheet looks from 4). python3 -B check_budget.py [name]"""
import math, os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path[:0] = [D, os.path.join(D, "..", "..", "_tool")]
import preview as P
bad = False
for n, cap in (("orbit_ring_ward", 240), ("hollow_firmament", 300), ("hollow_sun_pull", 300), ("galaxy_rain", 300)):
    if sys.argv[1:] and n not in sys.argv[1:]: continue
    e = P.load(os.path.join(D, n + ".py")); c = P.V(getattr(e, "C", (0, 0, 0))) * (1, 0, 1); eyes = [c + P.V(math.sin(a) * d, h, math.cos(a) * d) for a in [k * math.pi / 3 + .2 for k in range(6)] for h in (1.6, 9) for d in (7, 24)]
    r = [max((m.count(), len(m.halos)) for m in (P.build(e, t / 2, eye) for eye in eyes)) for t in range(e.DURATION * 2 + 1)]; peak = max(r)
    over = "" if peak[0] <= cap else "  OVER " + str(cap)
    print(n, "peak", peak[0], "at tick", r.index(peak) / 2, "| shown", [r[t * 2][0] for t in e.MOMENTS], "| last", r[-1][0], over, flush=True); bad |= bool(over) or max(h for _, h in r) > 4
sys.exit(bad)

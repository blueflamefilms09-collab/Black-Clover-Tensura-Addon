"""Self-check: the true peak of every effect from 24 places at half-tick steps (the sheet looks from 4), and that nothing is left at the last tick. python3 -B check_budget.py [name]"""
import math, os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path[:0] = [D, os.path.join(D, "..", "..", "_tool")]
import preview as P
bad = False
for n, cap in (("palace_garden", 300), ("veil_step", 160), ("petal_arrow_rain", 300), ("veil_of_light", 300)):
    if sys.argv[1:] and n not in sys.argv[1:]: continue
    e = P.load(os.path.join(D, n + ".py")); c = P.V(e.CENTER) * (1, 0, 1); d = e.SIZE * .9; eyes = [c + P.V(math.sin(a) * k, h, math.cos(a) * k) for a in [i * math.pi / 3 + .2 for i in range(6)] for h in (1.6, 12) for k in (d * .6, d * 1.6)]
    r = [max((m.count(), len(m.halos)) for m in (P.build(e, t / 2, eye) for eye in eyes)) for t in range(e.DURATION * 2 + 1)]; peak = max(r); over = peak[0] > cap or max(h for _, h in r) > 4 or r[-1][0] > 12
    print(n, "peak", peak[0], "of", cap, "at tick", r.index(peak) / 2, "| shown", [r[t * 2][0] for t in e.MOMENTS], "| last", r[-1][0], "| halos", max(h for _, h in r), "  FAIL" if over else "", flush=True); bad |= over
sys.exit(bad)

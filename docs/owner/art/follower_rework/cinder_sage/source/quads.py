"""Self-check: true peak of each effect over every tick from eight sides and above. Fails over the budget. Run: python3 -B quads.py"""
import math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool")); import preview as P
for n, limit in (("pyre_of_the_last_library", 300), ("smoulder_ward", 300), ("burning_pages", 160)):
    e = P.load(os.path.join(HERE, "..", "effects", n + ".py")); c = [(P.build(e, t, P.V(e.CENTER) + 12 * P.unit((math.sin(a), h, math.cos(a)))).count(), t) for t in range(e.DURATION + 1) for h in (.25, 1.2) for a in [k * math.tau / 8 for k in range(8)]]
    print(n, "peak %d at tick %d, limit %d" % (*max(c), limit)); assert max(c)[0] <= limit

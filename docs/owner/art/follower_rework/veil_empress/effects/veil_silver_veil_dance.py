"""Silver Veil Dance (dash, 42 ticks, cuts at 8, 12, 15 and 18): a deep court bow with spread sleeves, three light turns on the way, a last long step while the silk sinks down behind her. The magic itself is VeilAMoves.dance"""
from va import *
DURATION = 42
def more(t): p = span(t, 4, 8, 17, 26); return {"hair": (-30 * p, 0, 0), "locks": (0, 0, -14 * p), "veil": (-44 * p, 0, 0), "skirt": (-10 * p, 0, 0), "train": (-16 * p, 0, 0), "belt": (-10 * p, 0, 0), "sleeve": (0, 0, 12 * p)}
T_ = lambda a, l=((8, 3, 0), (-10, 3, 0)): ("twirl", a, l)
keys = ((0, R, 0, 0), (3, ("twirl", 0, ((-20, 6, 0), (16, 6, 0)), (30, 0, 0), 62), 0, 0), (4.5, T_(-20), 0, 0), (8, T_(200), 0, 0), (12, T_(560, ((-10, 3, 0), (14, 3, 0))), 0, 0), (16, T_(880), 0, 0), (20, T_(1080, ((22, 3, 0), (-24, 3, 0))), 0, 0), (26, T_(1080, ((14, 3, 0), (-16, 3, 0))), 0, 0), (36, ("hand", (0, 4, 0), (0, 0, 0), None, 1080), 0, 0), (42, ("hand", (0, 4, 0), (0, 0, 0), None, 1080), 0, 0))
P0, T0 = act("veil_silver_veil_dance", keys, (), DURATION, more, lambda t: -.13 * span(t, 0, 3, 3.4, 6) + .10 * sum(span(t, a, a + 1.6, a + 1.8, a + 3.6) for a in (6, 10.5, 14.5)))
RAMP = lambda t: 1 - smooth((t - 33) / 9)
def turns(t): q = dict(T0(t)); y = q["root"][1]; q["root"] = (0., -20 * smooth((t - 3) / 1.5) + 1100 * smooth((t - 4.2) / 16.5), 0.); return q
def pose(t):
    p = dict(P0(t)); k = smooth((t - 36) / 6); r = Q.show(Q.rest_())[0]
    return p if not k else {n: tuple(A.mix(a, b, k) for a, b in zip(v, r[n])) if n in r else v for n, v in p.items()}
def effect(m, t): pass

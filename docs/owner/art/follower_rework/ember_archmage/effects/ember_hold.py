"""How the Ember Archmage holds her staff in the ten newer attacks: exactly as in the three finished ones (bake_fx.staff, HOLD): the shaft turns in the fist so that it stays upright, and every cast starts and ends at her resting stance. Poses are (limb: forward, outward, twist) keys."""
import bake_fx
REST = {"arm_r": (44, 0, -48), "arm_l": (0, 7, 0), "leg_r": (0, 0, 0), "leg_l": (0, 0, 0), "head": (0, 0, 0), "body": (0, 0, 0), "root": (0,)}
def smooth(x): x = max(0., min(1., x)); return x * x * (3 - 2 * x)
class Cast:
    """keys: (tick, {limb: angles, wrist: shaft angle off the arm}); what a key does not name goes back to rest"""
    def __init__(self, ticks, *keys): self.DURATION = ticks; self.keys = [(0, {}), *keys, (ticks, {})]
    def pose0(self, t):
        for (a, p), (b, q) in zip(self.keys, self.keys[1:]):
            if t <= b:
                k = smooth((t - a) / (b - a)); r = {n: [x + (y - x) * k for x, y in zip(p.get(n, v), q.get(n, v))] for n, v in REST.items()}
                if "wrist" in p or "wrist" in q: r["wrist"] = p.get("wrist", 49) + (q.get("wrist", 49) - p.get("wrist", 49)) * k
                return r
        return {n: list(v) for n, v in REST.items()}
    def pose(self, t): return bake_fx.staff("ember_archmage")(self, t)[0]
    def turns(self, t): return bake_fx.staff("ember_archmage")(self, t)[1]

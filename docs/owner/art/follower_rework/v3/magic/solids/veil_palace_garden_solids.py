"""Palace Garden of Veils without its plates: the six silk-wrapped columns with their crowns stay. The veils, the moon, the roses, the court of lace and the blossoms are PalaceGarden.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cut import cut
cut(globals(), "veil_empress/effects/palace_garden.py", ("# the curtain to the next column", "# the moon"), ("# the moon", "# three great roses"), ("for k in range(3): bloom(", None), ("for k in range(2 if t < 84", None), ("for k in range(6): q = clamp((t - 86", None))
columns = effect                                              # bake_fx.py puts its own function in the place of effect
BREAK, LONG = 79, 13                                          # when the first column breaks, and how long one takes to turn to light (PalaceGarden.blossoms counts the same)
class Glow:
    """m, but everything drawn through it turns from its own shaded colour to light (c 0..1) and then thins out (left 1..0)"""
    def __init__(self, m, c, left, hot=0xFFDCE8): self.m, self.c, self.left, self.hot = m, c, left, hot
    def face(self, pts, colour, n=None, lit=True): k = self.m.tint(colour, n, lit); self.m.face(pts, int(255 * self.left) << 24 | sum(int((k >> q & 255) + ((self.hot >> q & 255) - (k >> q & 255)) * self.c) << q for q in (16, 8, 0)), n, False)
def solids(m, t):
    """up to the break the approved effect; then every column tips over as before, but glows and burns away from the broken end while it falls, and is gone before it lies on the ground"""
    if t < BREAK: return columns(m, t)
    for k in range(N):
        a = tau * (k + .5) / N; q = clamp((t - BREAK - .8 * (k % 3)) / LONG); small = 1 - .7 * clamp((q - .55) / .45); foot = polar((0, 0, 0), a, R); out = (cos(a), 0, sin(a)); w = (-sin(a), 0, cos(a))
        if q >= 1: continue
        glow = Glow(m, .72 * ease(q * 1.5), 1 - clamp((q - .5) / .5) ** 1.5); eaten = clamp((q - .1) / .75); g = q * q; th = 1.55 * g; u = (out[0] * sin(th), cos(th), out[2] * sin(th)); o2 = (out[0] * cos(th), -sin(th), out[2] * cos(th)); B = add(add(foot, out, .9 * g), (0, HB * (1 - g) + .36 * g, 0))
        for n, r, v in (((0, 1, 0), .16, .66 * small), *((x, .66 * small, .66 * small) for x in (out, mul(out, -1), w, mul(w, -1)))):   # the gold foot
            c = add(foot, (0, .16, 0)); x, y = (out, w) if n[1] else (cross(n, (0, 1, 0)), (0, 1, 0)); e = v if n[1] else .16; glow.face([add(add(add(c, n, r), x, v * i), y, e * j) for i, j in ((-1, -1), (1, -1), (1, 1), (-1, 1))], GOLD, n)
        shaft(glow, foot, (0, 1, 0), out, w, 0, .33 + (HB - .33) * (1 - eaten)); eaten < 1 and shaft(glow, add(B, u, -HB), u, o2, w, HB + (H - HB) * eaten, H); crown(glow, add(B, u, H - HB), u, o2, w, t, small)
        for c, x, n in ((add(foot, (0, .33 + (HB - .33) * (1 - eaten), 0)), out, (0, 1, 0)), (add(B, u, (H - HB) * eaten), o2, mul(u, -1))):                  # the burning ends are closed
            if q > 0 and eaten < 1: m.face([add(add(c, x, .36 * i), w, .36 * j) for i, j in ((-1, -1), (1, -1), (1, 1), (-1, 1))], int(255 * glow.left) << 24 | 0xFFE6F0, n, False)
effect = solids

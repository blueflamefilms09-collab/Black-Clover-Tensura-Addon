"""Sword Rain without its hoop: his twelve throne swords stay solid. Each slides out of its own small seal in the sky, waits, shoots down along its own line, stands in the ground, and burns away in the light of the crown when that has landed.
The seal, the crown of light, the trails, the blows and the burst are SwordRain.java, which works out the same places (angle, far, off, SEAT, LEAN, HIGH)."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cut import cut
cut(globals(), "crimson_sovereign/effects/sword_rain.py")            # his pose, his place and the shapes of his sword (regalia.py)
SEAT, LEAN, HIGH, SUNK = 3.75, .36, 10., 1.05
LONG = [5.2 if k % 4 == 0 else 4.6 for k in range(12)]
def place(k):
    a = 1.07 + k * 2.618; r = 6.6 + (k * 5 % 12) * .24 if k % 2 else 1.5 + (k * 5 % 12) * .2
    seat = V(cos(a) * SEAT, HIGH - sin(LEAN) * sin(a) * SEAT, cos(LEAN) * sin(a) * SEAT); land = V(cos(a) * r, 0, sin(a) * r); return seat, land, unit(land - seat), unit((-sin(a), 0, cos(a)))
def part(m, tip, up, side, L, out):
    """the sword as far as it is out of its seal: out = how much of it, from the tip"""
    w = L * .062; k = w * .45; s = side; cut_ = min(out, .16 * L); f = np.cross(up, s)
    prism(m, tip + up * cut_, tip, w * cut_ / (.16 * L), 0, s, k * cut_ / (.16 * L), PALE, PALE)
    if out > .17 * L: e = min(out, .74 * L); prism(m, tip + up * .16 * L, tip + up * e, w, w, s, k, STEEL, PALE); e > .22 * L and inlay(m, tip + up * .19 * L, tip + up * (e - .02 * L), s, w, k, -w * .24, w * .24, VEIN)
    if out > .76 * L:                                       # guard, then as much of the grip as is out, then the pommel (regalia.hilt)
        g = tip + up * .74 * L; n = min(.12 * L, (out - .75 * L) / 2); m.box(g, s * w * 2.6, up * w * .36, f * w * .62, GOLD); m.box(g + up * (.01 * L + n), up * n, s * w * .42, f * w * .42, LEATHER)
        if out > .99 * L: m.box(g + up * L * .265, up * w * .5, s * w * .62, f * w * .62, GOLD)
class Glow:
    """m, but everything drawn through it turns from its own shaded colour to light (c 0..1) and then thins out (left 1..0)"""
    def __init__(self, m, c, left, hot=0xFFDC9C): self.m, self.c, self.left, self.hot = m, c, left, hot
    def face(self, pts, colour, n=None, lit=True): k = self.m.tint(colour, n, lit); self.m.face(pts, int(255 * self.left) << 24 | sum(int((k >> q & 255) + ((self.hot >> q & 255) - (k >> q & 255)) * self.c) << q for q in (16, 8, 0)), n, False)
def spent(m, tip, up, s, L, u):
    """it turns to pale gold light in its full width, then the light thins out: no pieces lie about, no thin sticks are left. The embers are SwordRain.java's"""
    g = Glow(m, .8 * in2(u * 2.2), 1 - in2((u - .38) / .62)); w = L * .062 * (1 - .35 * u); k = w * .45; f = np.cross(up, s); at = tip + up * .74 * L
    prism(g, tip + up * .16 * L, tip, w, 0, s, k, PALE, PALE); prism(g, tip + up * .16 * L, at, w, w, s, k, STEEL, PALE); inlay(g, tip + up * .19 * L, at - up * .02 * L, s, w, k, -w * .24, w * .24, VEIN)
    for c, X, Y, Z, col in ((at, s * w * 2.6, up * w * .36, f * w * .62, GOLD), (at + up * L * .13, up * L * .12, s * w * .42, f * w * .42, LEATHER), (at + up * L * .265, up * w * .5, s * w * .62, f * w * .62, GOLD)):
        for A, B, C in ((X, Y, Z), (Y, Z, X), (Z, X, Y)):
            for q in (1, -1): g.face([c + A * q - B - C, c + A * q + B - C, c + A * q + B + C, c + A * q - B + C], col, A * q)
def solids(m, t):
    for k in range(12):
        seat, land, d, side = place(k); L = LONG[k]; far = np.linalg.norm(land - seat); born, off = 5 + 1.9 * k, 27 + k % 3 * 9 + k // 3 * .9
        if t <= born: continue
        f = in2((t - off) / 9); wait = L * (.70 * out3((t - born) / 8) - .10 * out3((t - off + 5) / 4) * (t < off + 9)); u = clamp((t - 71 - k * 5 % 12 * .5) / 10); tip = wait + (far + SUNK - wait) * f      # how far the tip is along its way
        if u >= 1: continue
        if u > 0: spent(m, land + d * SUNK, -d, side, L, u); continue
        part(m, seat + d * tip, -d, side, L, min(tip, L))
effect = solids

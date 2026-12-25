"""War-Doll Seraph - Wing Dive (movement): six wings snap open, shut to one arrowhead with a closed porcelain prow, and open again as a brake"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from seraph import *
DURATION, MOMENTS = 34, (8, 17, 27)
VIEWS = ((-30, 12, 6.4, (0, 1.7, 0)), (-62, 20, 7.4, (0, 1.2, -.5)), (-30, 12, 6.4, (0, 1.6, -.2))); BACK = (-172, 48, 7.5, (0, 1.4, -.4))
AX = V(0, 1.2, 0)                                             # the axis of the dive
def HIDE(t): return (("wings",) if t < 24 else ()) + (("halo",) if 9 < t < 22 else ())      # the worn parts ARE the big ones; they are back on her when those shed
def pose(t): k = ease((t - 9) / 4) * (1 - ease((t - 21) / 5)); return {"arm_r": [26, mix(4, 0, k), mix(-8, 14, k)], "arm_l": [mix(8, 82, k), mix(8, -14, k), 0], "leg_r": [-22 * k, 0, 0], "leg_l": [-34 * k, 0, 0]}

def effect(m, t):
    # she is the origin and the world runs past her: what stays behind on the 12 block way slides to -z
    snap = ease(t / 6); shut = ease((t - 10) / 4) * (1 - ease((t - 20) / 4)); shed = ease((t - 23) / 11); speed = clamp((t - 10) / 2) * (1 - clamp((t - 20) / 2))
    # 1 the light wings: folding arm, dark joint, three great blade feathers each. Open they are a wall; shut, both sides lie as one clean V behind her shoulders
    for s in (-1, 1):
        for w, (up, y) in enumerate(((46, 1.55), (6, 1.3), (-36, 1.05))):
            late = clamp(snap * 1.5 - w * .2); a = np.radians(up); out = V(s * cos(a), sin(a), -.35); lay = V(s * .62, .1 * (1 - w), -1.); d = unit(mix(out, lay, shut)); root = V(s * mix(.14, .42, shut), mix(y, 1.2 + .13 * (1 - w), shut), mix(-.26, .1 - .32 * w, shut)); hub = root + d * .55 * late
            if shed < .5: m.bar(root, hub, .05 * (1 - shed), PORC); m.gem(hub, (0, 1, 0), .1, .24, 0xFF3B364E, t * .1)
            for k in range(3):
                f = np.radians(up + (20 - 20 * k)); fd = mix(V(s * cos(f), sin(f), -.3), V(s * (.62 - .1 * k), .1 * (1 - w), -1), shut); fall = shed * (.4 + .3 * k)
                feather(m, hub + fd * shed * (.45 + .3 * k) - V(0, 1.1 * heavy(shed) * (.5 + .3 * k), 0), fd + V(0, -.9 * fall, .3 * fall * (k - 1)), mix(V(0, 0, 1), V(-s * .55, 1, 0), shut), (1.95, 1.65, 1.35)[k] * mix(1, .8, shut) * late * (1 - .8 * shed), .28)
    # 2 the prow: four porcelain plates that touch along gold ridges, one closed point; the halberd lies inside along its axis. Later it breaks in four
    p = ease((t - 9) / 3); b = ease((t - 19) / 7)
    if 0 < p and b < 1:
        tip = AX + (0, 0, mix(1.2, 2.75, p)); R = [AX + V(x * .86 * p, y * .92 * p, .42) for x, y in ((1, 0), (0, 1), (-1, 0), (0, -1))]
        for k in range(4):
            i, j = R[k], R[(k + 1) % 4]; o = unit((i + j) / 2 - AX - (0, 0, .42)); go = o * 1.2 * b + V(0, -.8 * heavy(b), .3 * b); n = np.cross(j - i, tip - i); n = n if n @ o > 0 else -n; q = 1 - .7 * b; c = (i + j + tip) / 3; at = lambda v: c + go + (v - c) * q
            m.face([at(i), at(j), at(tip), at(tip)], (PORC, IVORY)[k & 1], n); m.face([at(i), at(j), at(tip), at(tip)], SHADE, -n)
            m.bar(at(i), at(mix(i, tip, .72)), .028 * q, GOLD); m.bar(at(i), at(j), .035 * q, GOLD)
        if b <= 0: m.gem(tip - (0, 0, .28), (0, 0, 1), .17 * p, 1.1 * p, HOT, lit=False); m.glow(tip, .35 * p, 0xFFFFE0A0)
    # 3 the halo blades race round her the other way, on a wide ring behind the shoulders
    if speed > .05:
        for k in range(8): blade(m, (0, 1.2, -.62), (0, 0, 1), -t * .55 + tau * k / 8, 1.3, .5 * speed)
    # 4 feathers stay standing in the cut she leaves, left and right of the lane (1.5 wide); they tip over one after the other
    for k in range(8):
        born = 11.5 + k * 1.1; age = t - born; run = 1.1 * (min(t, 21) - born)
        if 0 < age and run > 0:
            f = ease((age - 7) / 8); s = 1 - 2 * (k & 1)
            if f < 1: feather(m, V(s * .75, .02, -run - .6), V(s * f * 1.4, 1 - .8 * f, -.35), V(s, 0, 0), .85 * ease(age / 2) * (1 - f * .6), .2, gold=0)

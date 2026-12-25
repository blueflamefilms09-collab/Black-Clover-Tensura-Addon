"""War-Doll Seraph - Wing Dive (movement): six wings snap open, shut to an arrowhead round her, and open again as a brake"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from seraph import *
DURATION, MOMENTS = 34, (8, 17, 27)
VIEWS = ((-30, 12, 6.4, (0, 1.7, 0)), (-62, 12, 8.4, (0, 1.3, -1.8)), (-30, 12, 6.4, (0, 1.6, -.2))); BACK = (-150, 18, 7.5, (0, 1.5, -.6))
def pose(t): k = ease((t - 9) / 4) * (1 - ease((t - 21) / 5)); return {"arm_r": [26 - 14 * k, 6, -24 * (1 - k)], "arm_l": [10 - 45 * k, 14, 0], "leg_r": [-22 * k, 0, 0], "leg_l": [-34 * k, 0, 0]}

def effect(m, t):
    # she is the origin and the world runs past her: what stays behind on the 12 block way slides to -z
    snap = ease(t / 6); shut = ease((t - 10) / 4) * (1 - ease((t - 20) / 4)); shed = ease((t - 24) / 10); speed = clamp((t - 11) / 2) * (1 - clamp((t - 19) / 3))
    # 1 the light wings: strut, ball joint, three great feathers each. Open they are a wall, shut they are the arrowhead
    for s in (-1, 1):
        for w, (up, y) in enumerate(((46, 1.75), (6, 1.4), (-36, 1.05))):
            late = clamp(snap * 1.5 - w * .2); a = np.radians(up); out = V(s * cos(a), sin(a), -.35); back = V(s * .42, sin(a) * .42, -1.); d = unit(mix(out, back, shut)); root = V(s * .16, y, mix(-.26, .55, shut)); hub = root + d * .55 * late
            m.bar(root, hub, .05, BRASS)
            if late > .5: m.gem(hub, (0, 1, 0), .11, .26, GOLD, t * .1)
            for k in range(3):
                f = np.radians(up + (20 - 20 * k) * (1 - .75 * shut)); fd = mix(V(s * cos(f), sin(f), -.3), V(s * (.3 + .05 * k), sin(f) * .38, -1), shut); fall = shed * (.4 + .3 * k)
                feather(m, hub + fd * shed * (.5 + .35 * k) - V(0, 1.1 * heavy(shed) * (.5 + .3 * k), 0), fd + V(0, -.9 * fall, .3 * fall * (k - 1)), V(0, 0, 1) if shut < .5 else V(s, 0, .3), (1.75, 1.95, 1.7)[k] * late * (1 - .85 * shed), .3)
    # 2 the prow: four porcelain plates round a white point. It parts the air and later breaks in four
    p = ease((t - 9) / 3); b = ease((t - 19) / 7)
    if 0 < p and b < 1:
        for k in range(4):
            a = tau * k / 4 + pi / 4; o = V(cos(a) * .8, sin(a), 0); d = unit(V(0, 0, 1.) - o * .62); c = V(0, 1.25, 1.35) + o * (.42 + 1.3 * b) + V(0, -.8 * heavy(b), .3 * b); side = unit(np.cross(d, o)); n = np.cross(side, d); q = 1 - .8 * b
            m.box(c, d * .55 * p * q, side * .24 * q, n * .035, PORC); m.box(c + n * .045, d * .5 * p * q, side * .05 * q, n * .03, GOLD)
        if b <= 0: m.gem((0, 1.25, 2.0), (0, 0, 1), .15 * p, .95 * p, HOT, lit=False); m.glow((0, 1.25, 1.9), .4 * p, 0xFFFFE0A0)
    # 3 halo blades race round her the other way, tight as a drill
    for k in range(4):
        if speed > .05: blade(m, (0, 1.25, .75 - .5 * (k & 1)), (0, 0, 1), -t * .55 + tau * k / 4, .92, .5 * speed)
    # 4 feathers stay standing in the cut she leaves, left and right of the lane (1.5 wide); they tip over one after the other
    for k in range(8):
        born = 11.5 + k * 1.1; age = t - born; run = 1.1 * (min(t, 21) - born)
        if 0 < age and run > 0:
            f = ease((age - 7) / 8); s = 1 - 2 * (k & 1)
            if f < 1: feather(m, V(s * .75, .02, -run + .1), V(s * f * 1.4, 1 - .8 * f, -.35), V(s, 0, 0), .85 * ease(age / 2) * (1 - f * .6), .2)

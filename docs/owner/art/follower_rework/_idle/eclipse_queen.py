"""Eclipse Queen: chin high, one foot before the other, the sceptre upright. She lifts the moon on her palm before her face, lets it turn there, lowers it, and then sweeps the sceptre round before her in a slow order, its black sun leaning out."""
import numpy as np
from math import sin, tau
TICKS = 360
REST = (-46., 44., 0.)                                                                                                                      # right arm of the baked look
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def turn(a):
    (cx, cy, cz), (sx, sy, sz) = np.cos(np.radians(a)), np.sin(np.radians(a))
    return np.array([[cz * cy, cz * sy * sx - sz * cx, cz * sy * cx + sz * sx], [sz * cy, sz * sy * sx + cz * cx, sz * sy * cx - cz * sx], [-sy, cy * sx, cy * cx]])
def angles(m): return tuple(np.degrees([np.arctan2(m[2, 1], m[2, 2]), np.arcsin(-m[2, 0]), np.arctan2(m[1, 0], m[0, 0])]))
def idle(t):
    breath = sin(tau * t * 4 / TICKS); late = sin(tau * (t - 12) * 4 / TICKS)
    moon, see = hold(t, 30, 84, 150, 206), hold(t, 40, 90, 158, 210)
    order, turn_to = hold(t, 224, 262, 284, 332), hold(t, 214, 250, 292, 340)
    go = (-7 * order, -30 * order, 0); arm = tuple(np.add(go, (1.2 * late, -1, .8 * breath))); y = REST[1] + go[1]                          # the arm sweeps the sceptre round before her
    lean = turn((0, y, 0)) @ turn((0, 0, -15 * order - .5 * breath)) @ turn((0, -y, 0))                                                     # it leans only sideways to the arm: any other way its shaft would cut the hanging sleeve
    return {"arm_r": arm, "arm_l": (4 + 1.5 * breath - 30 * moon, 7 * moon, -1.2 * late + 4 * moon),
            "head": (-4 + .8 * breath + 9 * see - 3 * turn_to, 3 - 14 * see + 11 * turn_to, -4 * see + 3 * turn_to),
            "body": (.4 * breath, 0, 0), "leg_r": (4, 0, 1), "leg_l": (-7, 0, -2), "lift": -.004,
            "turns": {"weapon": angles(turn(np.add(REST, arm)).T @ lean @ turn(np.add(REST, go))), "moon": (0, 58 * hold(t, 78, 122, 122, 170), 0)}}

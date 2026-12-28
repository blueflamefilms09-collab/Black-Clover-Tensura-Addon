"""Celestial Lancer: light on both feet, a small happy bounce, the lance easy in the fist. They have found a star: the lance goes up and points to it, ear wings wide open. Then somebody they know comes by: head to the side, two quick beats of the ear wings, and a wave."""
import math
import numpy as np
TICKS = 400
REST = (-60., 42., 0.)      # the lance arm as it stands (from the look)
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)      # 0 before a, 1 after b, soft at both ends
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts): return tuple(sum(k * v[i] for k, v in parts) for i in range(3))      # (how much, (x, y, z)), ... added up
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def between(a, b):      # the shortest turn from a to b
    v, c = np.cross(a, b), float(a @ b); k = np.array([[0, -v[2], v[1]], [v[2], 0, -v[0]], [-v[1], v[0], 0]]); return np.eye(3) + k + k @ k / (1 + c)
def way(up, out): u, o = math.radians(up), math.radians(out); return np.array([-math.cos(u) * math.sin(o), -math.sin(u), -math.cos(u) * math.cos(o)])      # where the point looks: degrees up, degrees out to the right
def lance(arm, up, out): return angles(turn(*(r + a for r, a in zip(REST, arm))).T @ between(way(66, 42), way(up, out)) @ turn(*REST))
def idle(t):
    hop = .5 - .5 * math.cos(2 * math.pi * 10 * t / TICKS); soft = wave(t, 10, 6); star = hold(t, 44, 92, 146, 196); eye = hold(t, 34, 74, 150, 200); hello = hold(t, 226, 262, 330, 372); wag = hold(t, 254, 268, 322, 340) * math.sin(2 * math.pi * (t - 256) / 24); tilt = hold(t, 222, 250, 326, 368); beat = hold(t, 232, 240, 241, 250) + hold(t, 250, 258, 259, 268)
    arm = mix((soft, (1.2, 0, 0)), (star, (-49, -20, 0)))
    return {"arm_r": arm, "arm_l": mix((1, (0, 0, -3)), (soft, (.8, 0, -1.5)), (star, (14, 0, -10)), (hello, (-50, -54, -36)), (wag, (0, 0, 11))), "leg_r": mix((1, (0, 3, 2)), (hop, (0, 0, .8)), (star, (3, 0, 0))), "leg_l": mix((1, (0, -3, -2)), (hop, (0, 0, -.8)), (star, (-3, 0, 0))), "lift": .035 * hop,
            "head": mix((soft, (1, 0, 0)), (eye, (-14, 9, 0)), (tilt, (0, -8, -7))), "body": mix((soft, (.5, 0, 0)), (star, (-1.5, 0, 0)), (tilt, (0, 0, -1))),
            "turns": {"weapon": lance(arm, 66 + soft - 5 * star, 42 - 14 * star), "wing": mix((star, (-14, 0, 0)), (beat, (-22, 0, 0)))}}

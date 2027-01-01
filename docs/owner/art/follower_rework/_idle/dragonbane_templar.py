"""Dragonbane Templar: feet wide, chin up, the heavy greatsword low at their side. They heft it once to feel its weight, then set the point on the ground and lay the fist on the chest under the star, head bowed for those who fell.
Then the sword comes up again and the old hunter searches the sky, slowly, from one side to the other."""
import math
import numpy as np
TICKS = 460
REST = (-24.279, 52.318, 18.172)      # the sword arm as it stands (from the look)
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
def sword(arm, up, out): return angles(turn(*(r + a for r, a in zip(REST, arm))).T @ between(turn(*REST) @ np.array([0, 0, -1.]), way(up, out)) @ turn(*REST))
def idle(t):
    b, late = wave(t, 5), wave(t, 5, 10); heft = hold(t, 28, 58, 72, 104); sag = hold(t, 88, 106, 112, 134); down = hold(t, 130, 186, 296, 356); fist = hold(t, 182, 218, 276, 312); bow = hold(t, 192, 230, 270, 316); sky = hold(t, 336, 364, 424, 456); look = hold(t, 350, 376, 384, 412) - hold(t, 384, 412, 420, 450)
    arm = mix((1, (0, 0, 2)), (late * (1 - down), (.8, 0, .6)), (heft, (-15, 0, 3)), (sag, (4, 0, 0)), (down, (4, -12, -2)))
    return {"arm_r": arm, "arm_l": mix((1, (-4, 0, -9)), (late, (.7, 0, -.9)), (heft, (3, 0, -4)), (fist, (-52, 52, 9))), "leg_r": (-4, 3, 7), "leg_l": (3, -4, -7), "lift": .004,
            "head": mix((1, (-3, 0, 0)), (wave(t, 5, 6), (.8, 0, 0)), (heft, (2, 12, 0)), (bow, (19, 3, 0)), (sky, (-12, 0, 0)), (look, (0, 17, 0))), "body": mix((b, (.6, 0, 0)), (bow, (1.4, 0, 0)), (heft, (-1, 0, 0))),
            "turns": {"weapon": sword(arm, 38 + .8 * late * (1 - down) + 9 * heft - 5 * sag - 61 * down, 39 - 12 * down)}}

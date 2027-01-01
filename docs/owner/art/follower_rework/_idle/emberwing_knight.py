"""Emberwing Knight: the sword of fire low and out to their right, the weight on the left leg, the wings of flame breathing with them. They bring the blade across before them like a fire on a cold night and hold the open left hand over it to warm it, eyes in the flames.
Then the blade goes back to their side, they dip, and the wings lift them a hand's width off the ground: three slow beats with the face to the sky, and they come down again as softly as ash."""
import math
import numpy as np
TICKS = 420
REST = (15.97, 28.17, 27.46); TIP = np.array([0, math.cos(math.radians(72)), -math.sin(math.radians(72))])      # the sword arm as it stands, and where the blade goes in its fist (from the look: tilt 108)
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def mix(*parts): return tuple(sum(k * v[i] for k, v in parts) for i in range(3))      # (how much, (x, y, z)), ... added up
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def between(a, b): v, c = np.cross(a, b), float(a @ b); k = np.array([[0, -v[2], v[1]], [v[2], 0, -v[0]], [-v[1], v[0], 0]]); return np.eye(3) + k + k @ k / (1 + c)      # the shortest turn from a to b
def way(up, out): u, o = math.radians(up), math.radians(out); return np.array([-math.cos(u) * math.sin(o), -math.sin(u), -math.cos(u) * math.cos(o)])      # where the point looks: degrees up, degrees out to their right
def sword(arm, up, out): B = turn(*(r + a for r, a in zip(REST, arm))); return angles(between(TIP, B.T @ way(up, out)))
START = turn(*REST) @ TIP; UP, OUT = -math.degrees(math.asin(START[1])), math.degrees(math.atan2(-START[0], -START[2]))      # how the look holds it
def idle(t):
    b, late = (math.sin(math.tau * 5 * (t - l) / TICKS) for l in (0, 9))
    warm, hand = hold(t, 30, 84, 176, 232), hold(t, 66, 104, 162, 198); rub = hold(t, 108, 122, 124, 138) + hold(t, 138, 152, 154, 168)
    dip, up = hold(t, 250, 270, 272, 288), hold(t, 270, 298, 340, 376); land = hold(t, 362, 376, 378, 402); beat = sum(hold(t, a, a + 12, a + 13, a + 28) for a in (270, 298, 326))
    arm = mix((late, (.8, 0, .8)), (warm, (-46, -44, -20)), (up, (4, 0, 8)))
    return {"arm_r": arm, "arm_l": mix((1, (-2, 0, -5)), (late, (.8, 0, -1)), (hand, (-53, 9, 3)), (rub, (-3, -7, 0)), (dip, (-4, 0, 2)), (up, (10, 0, -22)), (beat, (0, 0, 4))), "leg_r": mix((1, (-7, 5, 6)), (up, (15, 0, -2))), "leg_l": mix((1, (3, -3, -2)), (up, (4, 0, 0))),
            "lift": -.004 + .15 * up + .025 * beat * up - .012 * (dip + land), "head": mix((b, (.8, 0, 0)), (warm, (15, -5, 0)), (hand, (2, -3, 4)), (dip, (9, 0, 0)), (up, (-13, 0, 0)), (land, (6, 0, 0)), (1, (0, 0, -2))), "body": mix((b, (.6, 0, 0)), (warm, (1.2, 0, 0)), (up, (-1.5, 0, 0)), (dip, (2, 0, 0)), (land, (1.5, 0, 0))),
            "turns": {"weapon": sword(arm, UP + .8 * late + (-14 - UP) * warm + 4 * up, OUT + (-74 - OUT) * warm), "wing": (3 + 3 * late + 13 * beat, 0, 0), "scarf": (6 * up + 3 * beat, 0, 0)}}

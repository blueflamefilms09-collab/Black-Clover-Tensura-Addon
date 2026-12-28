"""Shadow Ronin: weight on the back foot, the left hand always on the sheath. Without a word they let the drawn blade sink round to the right until it hides low behind them, chin down, and wait there for one long breath; then it comes round again. Later the hand taps the sheath mouth twice, head tilted, listening."""
import math
import numpy as np
TICKS = 440
REST, TIP, BACK = (-13.1, 51., 19.8), np.array((.0402, -.0576, -.9975)), np.array((-.66, .39, .63))      # the sword arm as it rests, where the blade points in the space of that arm, and where it points when it hides (y down, front -z)
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def between(a, b):      # the shortest turn from a to b
    v, c = np.cross(a, b), float(a @ b); k = np.array([[0, -v[2], v[1]], [v[2], 0, -v[0]], [-v[1], v[0], 0]]); return np.eye(3) + k + k @ k / (1 + c)
def blade(arm, hide):   # the turn of the sword in the fist: free at rest, pointing at BACK when it hides
    a = turn(*(r + v for r, v in zip(REST, arm))); now = a @ TIP; back = BACK / np.linalg.norm(BACK); far = math.acos(now @ back); way = (math.sin((1 - hide) * far) * now + math.sin(hide * far) * back) / math.sin(far); return angles(a.T @ between(now, way) @ a)
def idle(t):
    breath, late = (math.sin(math.tau * 5 * (t - l) / TICKS) for l in (0, 10))
    hide, chin = hold(t, 30, 114, 194, 274), hold(t, 50, 100, 200, 250); listen = hold(t, 292, 322, 384, 420); tap = hold(t, 330, 336, 337, 342) + hold(t, 348, 354, 355, 360)
    arm = (1.1 * late + 30 * hide, 54 * hide, 1.2 * breath + 20 * hide + 48 * hide * (1 - hide))
    return {"arm_r": arm, "arm_l": (.5 * late - 5 * tap, 0, -.5 * breath), "leg_r": (5 + 5 * hide, 0, 1), "leg_l": (-4 - 5 * hide, 0, -1),
            "head": (.8 * breath + 9 * chin + 7 * listen, -9 * chin - 10 * listen, -6 * listen), "body": (.5 * breath + 2 * hide, 0, 0),
            "turns": {"weapon": blade(arm, hide), "shadow": (0, -7 * hide, -4 * hide), "tassel": (3 * tap, 0, 0)}}

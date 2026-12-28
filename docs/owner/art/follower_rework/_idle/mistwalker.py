"""Mistwalker Ranger: side-on like a marksman, so that the crossbow points ahead: right fist on the grip, left hand under the fore-end; the head looks back over the left shoulder, chin low under the wide hat. Something moves in the mist: only the head turns, slowly; the breath stops, then body and muzzle come round after the eyes. Nothing. They breathe out, turn back, and let the hat sink over the eyes for a while."""
import gzip, math, os, struct
import numpy as np
TICKS = 440
LOOK = os.path.join(os.environ.get("FOLLOWER_OUT") or os.path.join(os.path.dirname(os.path.abspath(__file__)), *[".."] * 5, "src/main/resources/assets/anime_multiverse"), "follower_look/mistwalker.look.gz")
SIDE, HEAD = -50, -43      # how far the body stands turned to its right, and the head back to its left (the same two numbers are in _archers/throwers.py, Crossbow.rest_)
REST = np.degrees(struct.unpack(">6f", gzip.open(LOOK).read()[2:26])); RIGHT, LEFT = tuple(REST[:3]), tuple(REST[3:])      # the arms at rest, read from the baked look: bake this again whenever the look changes
def ease(t, a, b):      # 0 before a, 1 after b, soft at both ends
    x = max(0., min(1., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def both(up, rest): return tuple(a - b for a, b in zip(angles(turn(-up, 0, 0) @ turn(*rest)), rest))      # raised round the line through both shoulders: so the two hands and the crossbow stay one piece; sideways only the whole body turns
def idle(t):
    still = hold(t, 66, 100, 214, 240); b = wave(t, 6) * (1 - .85 * still); late = wave(t, 6, 8) * (1 - .85 * still)
    hear, follow = hold(t, 50, 96, 226, 290), hold(t, 104, 158, 232, 300); sigh = hold(t, 216, 232, 236, 268); rest = hold(t, 296, 340, 376, 426)
    up = 1.1 * late + 6 * follow - 3 * sigh - 4 * rest
    return {"arm_r": both(up, RIGHT), "arm_l": both(up, LEFT), "head": (4 + .8 * b - 5 * hear + 5 * sigh + 9 * rest, HEAD + 20 * hear - 13 * follow, 3 * hear), "body": (.6 * b + 1.2 * sigh + .8 * rest, 0, 0),
            "leg_r": (4, 6, 11), "leg_l": (-6, -30, -12), "lift": -.004 - .004 * sigh, "turns": {"root": (0, SIDE - 9 * follow, 0), "hat_cord": (4 * hold(t, 226, 246, 252, 290), 0, 0), "cloak": (2 * hold(t, 112, 150, 170, 214), 0, 0)}}

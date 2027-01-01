"""Runebound Scholar: upright, the book steady on the left arm. They bend over the page and write a line, the nib really on the paper; then the quill goes up beside the cheek, they look into the air and think, nod: that is it;
a second line, a full stop, and the rune band stirs as the words take hold."""
import math
import numpy as np
TICKS = 520
RIGHT, LEFT = (-62.8, 27.2, 13.2), (-40.2, -13.2, -15.1); SHOULDER, FIST, NIB = np.array((-.3125, .125, 0)), np.array((-.062, .556, 0)), np.array((-.062, .856, .388))      # from the look, in blocks (y down, front -z): the arm at rest, and in the arm's own space the grip and the nib
HEART = SHOULDER * (-1, 1, 1)      # the left shoulder
PAGE, ALONG, DOWN = np.array((-.13, .318, -.6)), np.array((.947, -.015, .325)), np.array((-.3, -.36, .87))      # a line's beginning on the right-hand page, the way it runs, the way to the next line
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)      # 0 before a, 1 after b, soft at both ends
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts): return tuple(sum(k * v[i] for k, v in parts) for i in range(3))      # (how much, (x, y, z)), ... added up
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def between(a, b): v, c = np.cross(a, b), float(a @ b); k = np.array([[0, -v[2], v[1]], [v[2], 0, -v[0]], [-v[1], v[0], 0]]); return np.eye(3) + k + k @ k / (1 + c)      # the shortest turn from a to b
def held(rest, arm, lean): return angles(turn(*(r + a for r, a in zip(rest, arm))).T @ turn(*lean) @ turn(*rest))      # what the hand holds keeps standing as in the look whatever the arm does, and only leans
def unit(v): return v / np.linalg.norm(v)
def write(nib):
    """the arm and the turn of the quill in the fist that put the nib there; the feather leans back over the right shoulder"""
    long, reach = np.linalg.norm(NIB - FIST), np.linalg.norm(FIST); way = nib - SHOULDER; far = np.linalg.norm(way); e = way / far; k = (far ** 2 + reach ** 2 - long ** 2) / (2 * far)
    up = unit(np.array((0, -1., 0)) + e * e[1]); lean = math.radians(34); fist = k * e + math.sqrt(reach ** 2 - k ** 2) * (math.cos(lean) * up + math.sin(lean) * np.cross(e, up)); w = fist / reach; to = (fist - way) / long; x, y, z = RIGHT
    for _ in range(30):      # Newton: the arm points where the fist has to be
        g = lambda x, y: (turn(x, y, z) @ unit(FIST) - w); J = np.stack([(g(x + .01, y) - g(x - .01, y)) / .02, (g(x, y + .01) - g(x, y - .01)) / .02], 1); d = np.linalg.lstsq(J, -g(x, y), rcond=None)[0]; x, y = x + d[0], y + d[1]
    return (x - RIGHT[0], y - RIGHT[1], 0.), angles(between(unit(FIST - NIB), turn(x, y, z).T @ to))
def idle(t):
    b = wave(t, 5); one, two = hold(t, 40, 82, 150, 184), hold(t, 292, 330, 410, 446); ink = max(one, two); think = hold(t, 166, 206, 262, 306); nod = hold(t, 252, 260, 262, 272) + hold(t, 272, 280, 282, 292)
    run = ease(t, 84, 146) if t < 230 else ease(t, 332, 392); line = 0 if t < 230 else 1; pen = hold(t, 84, 90, 140, 148) + hold(t, 332, 338, 386, 394); stop = hold(t, 394, 399, 400, 405)
    left = (-2 + .7 * b, 0, 0); free = mix((1, (-6, 3, 0)), (b, (1, 0, .8)), (think, (-20, 0, 0))); page = PAGE + (.13 * run) * ALONG + .05 * line * DOWN - np.array((0, .035 + .05 * stop + .012 * pen * math.sin(t * 1.1), 0))
    arm, quill = write(HEART + turn(*(r + a for r, a in zip(LEFT, left))) @ turn(*LEFT).T @ (page - HEART))      # the page goes with the breath of the arm that carries it
    return {"arm_r": mix((ink, arm), (1 - ink, free)), "arm_l": left, "head": mix((wave(t, 5, 9), (.7, 0, 0)), (ink, (11, -1 - 5 * run, 5)), (think, (-11, 12, 5)), (nod, (8, 0, 0)), (hold(t, 412, 438, 462, 500), (-5, 0, 3))),
            "body": (.5 * b * (1 - ink) + .8 * ink - .8 * think, 0, 0), "leg_r": (2, 0, 1), "leg_l": (-4, 0, -1), "lift": -.001,
            "turns": {"weapon": mix((ink, quill), (1 - ink, held(RIGHT, free, (0, 0, -9 - 3 * think)))), "runes": (0, 5 * hold(t, 150, 172, 176, 206) + 7 * hold(t, 404, 428, 434, 480), 0), "globe": (0, 0, 3 * wave(t, 5, 20))}}

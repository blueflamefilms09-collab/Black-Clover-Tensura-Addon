"""What the acts of Amon, Focalor, Zagan and Zepar share. Read by film.py before act_<djinn>.py, in its own names."""
import bmesh
STRIKE = 1e9                                                                     # an act that strikes the ground sets its own
LIFT, LEAN = 25, 14
rnd = random.Random(sum(map(ord, did)))
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
window = lambda t, a, b, i, o: smooth((t - a) / i) * (1 - smooth((t - b) / o))
flying = lambda t: window(t, FLY[0], FLY[1] - 10, 14, 12)
NONE = (s.T(0, 0, 0), 0, 0)


def lift(t): return LIFT * flying(t) + 1.3 * math.sin(t * .17) * flying(t)
def air(t): return s.T(0, 12 - lift(t), 0) @ s.R("X", LEAN * flying(t)) @ s.R("Z", 4 * math.sin(t * .11) * flying(t)) @ s.T(0, -12, 0)


HOLD = 46
def grip(t, arm): return HOLD * window(t, HALF - 6, OFF + 34, 8, 6) * (1 - clamp(abs(arm) / 60))      # the forearm is bent up while it holds the weapon: the shaft crosses the fist instead of running through the arm


def limb_pose(limb, t, arm_r=0., arm_l=0., out_r=0., out_l=0., nod=0.):
    """The limb in the air or on the ground; arm_r / arm_l turn the arms forward and up (degrees), out_* away from the body. In flight the legs trail."""
    e, m = flying(t), air(t) @ s.T(*s.PIVOT[limb])
    if limb == "armR": return m @ s.R("Z", 3 + math.sin(t * .09) * 1.5 + out_r) @ s.R("X", -arm_r - grip(t, arm_r) + math.sin(t * .067) * 2)
    if limb == "armL": return m @ s.R("Z", -3 - math.sin(t * .09) * 1.5 - out_l) @ s.R("X", -arm_l - math.sin(t * .067) * 2)
    if limb == "head": return m @ s.R("X", -nod - LEAN * .7 * e)
    if limb in ("legR", "legL"): return m @ s.R("X", e * ((14 if limb == "legR" else 24) + 3 * math.sin(t * .2)))
    return m


def hand(t, side="armR"): return (pose(side, t) @ s.T(-1 if side == "armR" else 1, 8.8, 0)).translation
def foot(t, side): return (pose(side, t) @ s.T(0, 12, 0)).translation


def solid(items, mat):
    """One mesh from many boxes: [(matrix, box)]."""
    bm = bmesh.new()
    for m, b in items:
        q = boxes("part", [b], mat); q.data.transform(m); bm.from_mesh(q.data); bpy.data.objects.remove(q)
    o = boxes("solid", [(0, 0, 0, 1, 1, 1)], mat); bm.to_mesh(o.data); bm.free()
    return o


def ring(n, r, w, h, gap=.05): return [(s.R("Y", k * 360 / n) @ s.T(0, 0, r), (-r * math.tan(math.pi / n) + gap, -h, -w, r * math.tan(math.pi / n) - gap, h, w)) for k in range(n)]


def wear(t, f, D_on, D_off, arrive, leave, gl):
    """Every armour piece: arrive(p, limb, base, x) while x is 0..1, then its heat cools, leave(p, limb, base, y) while y is 0..1. Both give (matrix, scale, heat, alpha)."""
    for p, (limb, *_r) in s.PLACE.items():
        x, y, base = (t - ON[p]) / D_on, (t - OFF - GO[p]) / D_off, pose(limb, t)
        if x <= 0 or y >= 1: m, k, heat, al = base, 0, 0, 0
        elif y > 0: m, k, heat, al = leave(p, limb, base, y)
        elif x < 1: m, k, heat, al = arrive(p, limb, base, x)
        else: m, k, heat, al = base, 1, clamp(1 - (x - 1) * D_on / 12) ** 2 * COOL + clamp(y * D_off / 6 + 1) * .5 * (t > OFF), 1
        draw(p, m @ s.S(max(k, 1e-4)), f, k > .01, al, heat, gl)


def sparks(n, mats, t0, t1, start, speed, life, fall=.09, size=(.25, .7)):
    """Square sparks: born between t0 and t1 at start(t), thrown by speed(), pulled down by fall (negative rises)."""
    for i in range(n):
        b = t0 + (t1 - t0) * i / n; p0, v, z = Vector(start(b)), Vector(speed()), rnd.uniform(*size)
        def fn(t, b=b, p0=p0, v=v):
            a = t - b
            if not 0 <= a < life: return NONE
            p = p0 + v * a + Vector((0, fall * a * a, 0))
            return s.T(p.x, min(p.y, 23.6), p.z) @ s.R("Y", a * 21) @ s.R("X", a * 13), 1 - (a / life) ** 2, 1.
        FX.append((boxes("spark", [(-z, -z, -z, z, z, z)], mats[i % len(mats)]), fn))

"""How the Sparkwright stands, and the few numbers every pose of theirs starts from. Both gauntlets hold the one spark, so the arms mostly move together (DESIGN.md): `up` lifts both, `gap` parts them (the right one up, the left one down)."""
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
span = lambda t, a, b, c, d: smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))
def back(x):
    """arrives with a little too much swing"""
    x = max(0., min(1., x)) - 1; return 1 + 2.7 * x * x * x + 1.7 * x * x
def stand(up=0., gap=0., r=(0, 0, 0), l=(0, 0, 0), head=(0, 0, 0), body=(0, 0, 0), lr=(0, 0, 0), ll=(0, 0, 0), lift=0.):
    return {"arm_r": [84 + up + gap + r[0], r[1], -2 + r[2]], "arm_l": [43 + up - gap + l[0], l[1], 8 + l[2]], "leg_r": [-4 + lr[0], 2 + lr[1], lr[2]], "leg_l": [6 + ll[0], 2 + ll[1], ll[2]], "head": list(head), "body": list(body), "root": (lift,)}

"""The First Fire (Ultimate, a line of 14 blocks): a broken gold moon gathers behind the dragon, its light goes through the throat, and the breath ends in six fangs that bite"""
from math import sin, cos, pi, tau, sqrt, atan2
DURATION, MOMENTS, SIZE, CENTER, YAW = 84, (20, 45, 66), 19.5, (0, 2.6, 5.9), 56
MOUTH, L, BITE = (0, 1.60, .74), 13.4, 44                      # where the breath starts, its length, the tick in which the fangs close
WHITE, PALE, GOLD, AMBER, FIRE = 0xFFFFFBE2, 0xFFFFE890, 0xFFFCC244, 0xFFE08A22, 0xFFF06A12
CRATER, BLACK, HIDE, PINK, CYAN = 0xFF9A5C18, 0xFF17122A, 0xFF332A4C, 0xFFE08FD2, 0xFF7FE0EA
clamp = lambda x: min(1., max(0., x))
ease = lambda x: 1 - (1 - clamp(x)) ** 3
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
rnd = lambda i, s=0: (sin(i * 127.1 + s * 311.7) * 43758.5453) % 1
add = lambda a, b, k=1.: tuple(p + q * k for p, q in zip(a, b))
mul = lambda v, k: tuple(i * k for i in v)
cross = lambda a, b: (a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])
norm = lambda v: mul(v, 1 / (sqrt(sum(i * i for i in v)) or 1))
def axes(spin, tilt): a, b, c, d = cos(spin), sin(spin), cos(tilt), sin(tilt); return (a, 0, b), (-b * d, c, a * d), (-b * c, -d, a * c)

def moves(t):
    """how far it has drawn breath, how hard it is breathing out, and the kick of the first moment"""
    out = smooth((t - 25) / 2.5) * (1 - smooth((t - 57) / 12)); return smooth((t - 2) / 17) * (1 - smooth((t - 24.5) / 2.5)), out, out * max(0, 1 - max(0, t - 27) / 7)
def pose(t):
    """rears back on one leg's weight with the arms drawn behind it, then throws the head forward, claws wide, and holds against the push. FirstFire.up() follows the same head"""
    k, b, h = moves(t); r = b * sin(t * 1.9); q = 1 - max(k, b)
    return {"arm_r": [30 * q - 46 * k - 30 * b - 14 * h + 1.5 * r, 10 + 20 * k + 34 * b + 8 * h, 0], "arm_l": [10 * q - 46 * k - 34 * b - 14 * h - 1.5 * r, 12 + 20 * k + 38 * b + 8 * h, 0],
            "leg_r": [-5 + 12 * k - 20 * b, 4 + 3 * b, 0], "leg_l": [7 - 14 * k + 20 * b, 4 + 3 * b, 0], "head": [17 * k - 5 * b + .6 * r, 0, 0], "root": [-.05 * b - .02 * k]}
def turns(t):
    """the wings lift and spread while it draws breath, and are beaten down and back by the blast; the jaw opens wide; the tail lashes"""
    k, b, h = moves(t); y, z = -22 * k + 26 * b + 10 * h + 2.5 * sin(t * .8) * b, 24 * k - 16 * b - 12 * h
    m = {"wing_r": (0, y, z), "wing_l": (0, -y, -z), "hand_r": (0, y * .8, z * .5), "hand_l": (0, -y * .8, -z * .5), "jaw": (6 * k + 24 * b + 4 * h, 0, 0)}
    return {**m, **{f"tail_{i + 1}": (-3 * k + 3 * b, (5 + 5 * k + 3 * b) * sin(t * .16 - i * .7), 0) for i in range(6)}}

ROWS = ((4, 1.5), (6, 1.0), (8, 1.6), (8, .7), (8, 1.4), (8, .6), (6, 1.3), (4, .8))          # the moon from bottom to top: width of each row and where the crack crosses it
def moon(m, t):
    """a square moon in eight rows, stepped to a ball from the front and from the side. A crack runs through it from top to bottom with fire inside; its upper right end has broken off and hangs beside it"""
    come, crack = smooth(t / 18), clamp((t - 52) / 26); C = (0, 1.4 + 3.5 * smooth(t / 20), -3.1); A = axes(.08 * sin(t * .05), -.14); u_, v_ = .36, .19; beat = .5 + .5 * sin(t * .35)
    for i in range(16):
        r, side = i // 2, 1 if i % 2 else -1; w, cut = ROWS[r]; gap = .12 + .05 * beat; x0, x1 = (-w / 2, cut - gap) if side < 0 else (cut + gap, w / 2); off = side < 0 and r > 4                     # side < 0 = the right half as you face the dragon's back
        late = smooth(clamp(come * 1.8 - .8 * rnd(i))); go = ease((crack - .25 * rnd(i, 3)) / .75); far = 4.2 * (1 - late)
        p = ((x0 + x1) / 2 * u_ + side * far - (.42 + .10 * r / 7) * off, (r - 3.5) * 2 * v_ + (r - 3.5) * .5 * (1 - late) + .30 * off, 0); q = tuple(C[k] + sum(A[j][k] * p[j] for j in range(3)) for k in range(3)); f = late * (1 - go ** 3)
        q = add(q, (side * (.6 + rnd(i, 1)), .25 * (r - 3) + .5, rnd(i, 6) - .7), 2.4 * go); q = (q[0], max(.2, q[1] - 4.2 * go * go), q[2])
        if f < .06: continue
        B = axes(3 * (1 - late) * (rnd(i, 2) - .5) + 2.4 * go * (rnd(i, 4) - .5) + .08 * sin(t * .05), 2 * go * (rnd(i, 5) - .5) - .14 - .18 * off); hx, hz = (x1 - x0) / 2 * u_ * f, w / 2 * u_ * .86 * f
        m.box(q, mul(B[0], hx), mul(B[1], v_ * f), mul(B[2], hz), (GOLD, 0xFFF0AE36, 0xFFFFD068, AMBER)[(r * 3 + i % 2) % 4] if not off else AMBER)
        if i in (3, 5, 8, 11) and go < .4 and late == 1:                                              # craters: a darker sunk square in front and behind
            for g in (1, -1): n = mul(B[2], g * hz * 1.02); o = add(add(q, n), B[0], (-.35, .2, .1, -.3)[i % 4] * hx); u, v = mul(B[0], .20 + .05 * (i % 3)), mul(B[1], .13); m.face([add(add(o, u, a), v, b) for a, b in ((-1, -1), (1, -1), (1, 1), (-1, 1))], CRATER, n)
    if come > .6 and crack < 1:                                                                       # the fire in the crack: three bright blocks behind the gap
        for k in range(3): r = (1, 3.5, 6)[k]; p = (1.05 * u_, (r - 3.5) * 2 * v_, 0); m.box(tuple(C[j] + sum(A[l][j] * p[l] for l in range(3)) for j in range(3)), mul(A[0], .34 * (1 - crack)), mul(A[1], (.40, .56, .34)[k] * (1 - crack)), mul(A[2], (.80, 1.12, .66)[k] * (1 - crack)), (PALE, WHITE, PALE)[k], False)
        m.glow(C, 3.6 * come * (1 - crack), 0xFFFFB43C, .55)
    return C

def tube(m, a, b, ha, hb, ta, tb, col):
    """one length of the breath: four sides that join the next length exactly, no ends"""
    P = [[(p[0] + cos(q + k * pi / 2) * h, p[1] + sin(q + k * pi / 2) * h, p[2]) for k in range(4)] for p, h, q in ((a, ha, ta), (b, hb, tb))]
    for k in range(4): j = (k + 1) % 4; q = (ta + tb) / 2 + k * pi / 2 + pi / 4; m.face([P[0][k], P[0][j], P[1][j], P[1][k]], col, (cos(q), sin(q), 0), False)

def fang(m, root, d, bend, size, col):
    """a curved tooth of fire: a thick root and a point that leans inwards"""
    e = norm(add(d, bend, .75)); m.gem(add(root, d, size * .30), d, size * .20, size, col, .6, col != WHITE); m.gem(add(add(root, d, size * .58), e, size * .26), e, size * .135, size * .72, PALE, .6, False)

def effect(m, t):
    C = moon(m, t); go = clamp((t - 26) / 11); cut = ease((t - 58) / 14); lane = L * go; front = MOUTH[2] + lane; back = MOUTH[2] + L * cut; way = lambda z: (0, MOUTH[1] - .30 * smooth((z - 3) / 12), z)
    # 1. the moon's light falls into the open mouth in four drops, one after the other
    for k in range(4):
        v = clamp((t - 14 - 2.6 * k) / 9)
        if 0 < v < 1: p = tuple(C[i] + (MOUTH[i] - C[i]) * v ** 1.4 for i in range(3)); p = add(p, (sin(k * 2.2) * 1.5, 1.9, 0), sin(pi * v)); m.gem(p, norm(add(MOUTH, p, -1)), .14, .62, PALE, t * .2, False)
    g = smooth((t - 10) / 14) * (1 - smooth((t - 58) / 6))
    if g > .05: m.gem(MOUTH, (0, 0, 1), .20 * g + .03 * sin(t), .55 * g, WHITE, t * .3, False); m.glow(MOUTH, .8 * g, 0xFFFFA53C, .7)
    if go > 0 and cut < 1:
        # 2. the breath: a thin white heart that twists, and round it see-through cups of fire that run forward and lie over each other like scales
        n = 8; w = lambda z, q: (.17 + .052 * (z - MOUTH[2])) * (1 + .13 * sin(z * 1.7 - t * q)) * (1 - .6 * cut)
        for k in range(n):
            a, b = max(back, MOUTH[2] + lane * k / n), MOUTH[2] + lane * (k + 1) / n
            if b > a: tube(m, way(a), way(b), .62 * w(a, 1.1), .62 * w(b, 1.1), a * .30 - t * .16, b * .30 - t * .16, WHITE if k % 3 else PALE)
        for k in range(-1, n):
            j = k + (t * .22) % 1; q = k - int(t * .22); a, b = max(back, MOUTH[2] + L * j / n), min(front, MOUTH[2] + L * (j + 1.12) / n); f = lambda z: clamp((z - MOUTH[2] - L * j / n) / (L * 1.12 / n))
            if b > a + .05: tube(m, way(a), way(b), w(a, .5) * (.85 + .75 * f(a)), w(b, .5) * (.85 + .75 * f(b)), t * .05 + q * .5, t * .05 + q * .5 + .25, (0xA0F06A12, 0x90FF9A22, 0x8CFFC244)[q % 3])
        # 3. tongues of fire peel off in two spirals, gold and pearl
        for k in range(10):
            z = MOUTH[2] + ((k / 10 * L + t * .42) % L)
            if not back + .5 < z < front - 1: continue
            r = 2.0 * w(z, .8); a = z * .62 + (k % 2) * pi - t * .13; o = (cos(a), sin(a), 0); s = .55 + .05 * z; m.gem(add(way(z), o, r + s * .18), norm(add(mul(o, .55), (0, 0, 1))), s * .17, s * 1.6, (AMBER, GOLD, FIRE, PINK if k % 8 == 3 else CYAN)[k % 4] if k % 4 == 3 else (AMBER, GOLD, FIRE)[k % 3], a, k % 3 != 1)
    # 4. the bite: six fangs open round the head of the breath and close when it arrives; then they fly apart
    if t > 27 and t < 80:
        shut = clamp((t - BITE + 5) / 5) ** 2 * (1 - .25 * smooth((t - BITE - 2) / 8)); gone = ease((t - 58) / 20); size = 2.5 * smooth((t - 27) / 6) * (1 - gone ** 2); c = way(front)
        for k in range(6):
            up = 1 if k < 3 else -1; x = (k % 3 - 1); ang = (.95 - .88 * shut); o = norm((x * .55, up, 0)); d = norm(add(mul(o, sin(ang) - .55 * shut), (0, 0, cos(ang) * .9 + .25))); root = add(add(c, o, 1.55 - .1 * abs(x)), (0, 0, -1.1)); root = add(root, (x * .8, up * .7 + .5, .7), 1.9 * gone); root = (root[0], max(.2, root[1]), root[2])
            if size > .1: fang(m, root, d, mul(o, -1), size * (1 - .12 * abs(x)), GOLD if x else AMBER)
        hit = clamp((t - BITE) / 14)
        if 0 < hit < 1:                                         # what the bite throws up: eight blocks of light and black hide in a crown, not a flat ring
            for k in range(8): a = tau * k / 8 + .2; r = .6 + 3.4 * ease(hit); h = (.34 - .2 * hit) * (1.2 if k % 3 == 0 else .8); m.box((cos(a) * r, .4 + 2.6 * sin(pi * hit ** .8) * (.6 + .5 * rnd(k)), way(front)[2] + 1 + sin(a) * r), *(mul(v, h) for v in axes(a + hit * 4, hit * 3)), (HIDE, GOLD, AMBER)[k % 3], k % 3 != 1)
            m.glow(add(way(front), (0, 0, .8)), 3.2 * sin(pi * hit), 0xFFFFA53C, .7)
    # 5. the lane: black scales stand up from the ground on both sides where the breath has passed, a hot gold edge on each: this is how wide it hits
    for k in range(12):
        z, s = 2.6 + (k // 2) * 2.15, 1 if k % 2 else -1; up = ease((front - z) / 2.2) * (1 - smooth((t - 60 - k * .7) / 9)) if go > 0 else 0
        if up < .05: continue
        ln = s * (.5 - .1 * sin(t * .4 + k)); u = (sin(ln), cos(ln), 0); n = (cos(ln), -sin(ln), 0); h = .62 * up; b = (s * (1.45 + .035 * z), 0, z); m.box(add(b, u, h * .9), mul(n, .09), mul(u, h), (0, 0, .50), (BLACK, HIDE)[k // 2 % 2]); m.box(add(b, u, h * 1.98), mul(n, .11), mul(u, .07), (0, 0, .36), PALE, False)

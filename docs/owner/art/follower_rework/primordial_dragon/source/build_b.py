"""Version B of the Primordial Dragon: the four-legged dragon of the card, one model of its own (no player skin), about as large as a horse. Same head, wings, colours and painters as version A. PREVIEW ONLY, script-made."""
from build_a import *

def body_b():
    p = Pieces(256); p.bone("body", (0, 18, 2))
    side = lambda k, lift=0: (lambda i, j, w, h, f: scales(k, lift, 9)(i, j, w, h, f))
    under = lambda i, j, w, h, f: belly(i, h - 1 - j, w, h, f)
    # trunk: a deep chest and lean hips, gold plates in front and below
    chest = {"*": side(1), "front": lambda i, j, w, h, f: belly(i - 2, j, w - 4, h, f) if 2 <= i < w - 2 else scales(2)(i, j, w, h, f), "bottom": lambda i, j, w, h, f: belly(i - 2, j, w - 4, h, f) if 2 <= i < w - 2 else ("k", 1)}
    p.add("body", (-5.5, 13, -8), (11, 12, 12), chest); p.add("body", (-4.5, 13.6, 3.4), (9, 10, 11), {"*": side(3), "bottom": lambda i, j, w, h, f: belly(i - 2, j, w - 4, h, f) if 2 <= i < w - 2 else ("k", 1)})
    p.seg("body", (0, 14.6, -6.6), (0, 24.6, -9.6), 7, 3, belly, front=(0, 0, -1))                          # keel plate, bends up into the throat
    # ---- neck: three lengths in an S, the head at the end
    N = [V(0, 21.5, -5.5), V(0, 28.2, -10.6), V(0, 35, -12.4), V(0, 40.4, -15.6)]; par = "body"
    neck = lambda k: (lambda i, j, w, h, f: belly(i - 1, j, w - 2, h, f) if f == "front" and 0 < i < w - 1 else scales(k)(i, j, w, h, f))
    for k, w in enumerate((8, 7, 6)):
        n = f"neck_{k + 1}"; p.bone(n, N[k], par); par = n; p.seg(n, N[k], N[k + 1], w, w, neck(k), front=(0, -.5, -1), back=1.4)
        up = (N[k] + N[k + 1]) / 2 + (0, 1, w / 2 - .6)
        for s, a in ((0, 4), (1, 4)) if k < 2 else ((0, 4),): q = up + (0, 3.6 * s - 1.4, .4 * s); p.seg(n, q, q + (0, 4.4 + .4 * k, 5.6 - k), 1, a, blade(side="deep", seed=k + s * 2), front=(0, 1, -.6), inf=THIN)
        if k < 2: p.seg(n, N[k + 1] + (-w / 2, -2.5, 1), N[k + 1] + (-w / 2 - 4.6, -.5, 6), 3, 1, blade(seed=k), front=(-.6, .2, -.6), inf=THIN, both=True)       # side blades of the mane
    O = V(0, 40.2, -16.5) - V(0, 27.4, 1.5); p.off = O; H = V(0, 24, 0) + O; p.bone("x_head", H, par); p.bone("jaw", V(0, 23, -3.5) + O, "x_head")
    skull(p); head(p); p.off = V(0, 0, 0)
    # ---- wings
    p.off = V(-1.6, 3.2, -4.4); base = V(-4.2, 24.4, -2); p.bone("wing_r", base, "body", both=True); p.bone("hand_r", base + (V(-12, 35, 9) - (-2.6, 21.2, 2.4)) * 1.35, "wing_r", both=True); wings(p, 1.35); p.off = V(0, 0, 0)
    # ---- back ridge and tail
    for k, (y, z) in enumerate(((24.6, -1.5), (24.2, 3.5), (23, 8.4))): p.seg("body", (0, y - .6, z), (0, y + 4.6 - .5 * k, z + 4.6), 1, 4, blade(side="deep", seed=k), front=(0, 1, -.8), inf=THIN)
    Q = [V(0, 19.4, 12.5), V(.4, 17.0, 19), V(1.4, 13.6, 25), V(3.4, 10.6, 30.6), V(6.6, 9.4, 36), V(11, 10.4, 40.4), V(15.6, 13.6, 43.4)]; par = "body"
    ring = lambda k: (lambda i, j, w, h, f: belly(i, j, w, h, f) if f == "front" else ("g", 3 - i % 2) if j == 0 and f != "top" else scales(k)(i, j, w, h, f))
    for k, w in enumerate((7, 6, 5, 4, 3, 2)):
        n = f"tail_{k + 1}"; p.bone(n, Q[k], par); par = n; p.seg(n, Q[k], Q[k + 1], w, w, ring(k), front=(0, -1, -.2), back=1.2)
        if k < 4: up = (Q[k] + Q[k + 1]) / 2 + (0, w / 2 - .4, 0); p.seg(n, up, up + (0, 4.6 - .5 * k, 4.4), 1, 4 - k // 2, blade(side="deep", seed=k), front=(0, 1, -1), inf=THIN)
    d = unit(Q[6] - Q[5]); p.seg(par, Q[6] - d, Q[6] + d * 9.5, 7, 1, blade(seed=4), front=(0, -.4, 1), inf=THIN)
    # ---- legs: shoulder, shin, paw and three gold claws; the right front paw steps forward
    def leg(name, hip, knee, foot, w):
        p.bone(name, hip, "body"); m = name + "_low"; p.bone(m, knee, name); hip, knee, foot = V(hip), V(knee), V(foot); s = -1 if hip[0] < 0 else 1
        p.seg(name, hip, knee, w, w + 1, side(2, 1), front=(0, .2, -1), back=2.4); p.seg(m, knee, foot + (0, 1.6, 1), w - 1, w - 1, rim(scales(3), (0, -1)), front=(0, .2, -1), back=1.2)
        p.seg(m, knee + (s * .6, .4, w / 2 - .6), knee + (s * 2.4, 3.2, w / 2 + 4), 1, 3, blade(side="deep", seed=3), front=(0, 1, -1), inf=THIN)
        p.add(m, foot + (-3, 0, -4.6), (6, 3, 7), rim(scales(1, 1), (0,)), )
        for x in (-2.1, 0, 2.1): p.seg(m, foot + (x, 2.3, -4), foot + (x * 1.25, .5, -9.8 - (x == 0) * .9), 2, 2, horn(.1, 1), front=(0, 1, -.4), inf=-.2)
    leg("leg_front_r", (-5.6, 20, -5), (-8.2, 13, -7.4), (-8.4, 0, -12), 5); leg("leg_front_l", (5.6, 20, -4), (8.0, 12, -1.8), (7.8, 0, -4), 5)
    leg("leg_back_r", (-4.6, 19, 9), (-7.0, 11.6, 5.6), (-6.8, 0, 11), 6); leg("leg_back_l", (4.6, 19, 9), (7.0, 11.8, 8.6), (6.8, 0, 15), 6)
    p.save("primordial_dragon_beast")
if __name__ == "__main__": body_b()

# The things themselves; make_kit.py runs this. Numbers are blocks.
# ================================================================== the last dragon: old, long in the neck, dark green, bone tusks and horns like the beast on the shoulder; one horn is broken, one eye has a scar
DENS = 9.
def fin(root, tips, mat="green"):
    """a torn cheek fin: bone rays with skin between them, seen from both sides"""
    root = V(root); tips = [V(t) for t in tips]
    for t in tips: spike(root, t, .085, .02, "bone", FINE, sides=3)
    for a, b in zip(tips, tips[1:]): m = mix(root, (a + b) / 2, .72); quad([root, root, mix(root, a, .94), m], mat, LEAF | FINE); quad([root, root, m, mix(root, b, .94)], mat, LEAF | FINE)
part = 0                                                       # the skull; it hangs at the last joint of the neck
cube((0, .16, .50), (1.36, 1.12, 1.3), "scale", taper=.92, skip="b"); cube((0, .70, .42), (.78, .24, 1.25), "dark", taper=.6, skip="db")
cube((0, .02, 1.80), (1.12, .78, 1.5), "scale", taper=.70, tz=.72, shear=-.06, under="gum", skip="b"); cube((0, .40, 1.72), (.46, .20, 1.45), "dark", rot(8), taper=.6, skip="db"); cube((0, -.06, 2.66), (.80, .52, .36), "scale", taper=.82, plain=True, under="gum", skip="b")
spike((0, .26, 2.45), (0, .82, 2.62), .13, .02, "bone", FINE, sides=4)
for y, z, h in ((.80, .75, .42), (.78, .35, .50), (.72, -.05, .44)): spike((0, y - .1, z), (0, y + h, z - .34), .12, .02, "bone", FINE, sides=4)
cube((-.555, .06, 1.62), (.05, .56, .8), "scale", taper=.9, side="scar", skip="ludfb")
for s in (1, -1):
    cube((s * .20, .19, 2.74), (.20, .14, .26), "dark", plain=True, skip="bd"); cube((s * .30, .02, 2.84), (.12, .10, .06), "mouth", plain=True, skip="bud")
    cube((s * .665, .30, .98), (.10, .50, .66), "mouth", rot(0, s * -6), plain=True, skip="b"); cube((s * .70, .28, 1.00), (.10, .30, .40), "dark", rot(0, s * -6), side="eye", plain=True, skip="bud", kind=GEM)
    cube((s * .60, .66, .92), (.44, .24, 1.30), "dark", rot(10, s * -10, s * -10), taper=.75, skip="b"); cube((s * .74, -.16, .55), (.22, .56, .95), "dark", taper=.7, skip="b")
    for z, l, x in ((2.62, .62, .33), (2.28, .82, .43), (1.92, .56, .49), (1.60, .42, .53)): spike((s * x, -.26, z), (s * (x + .05), -.26 - l, z + .10), .085, .015, "bone", FINE if l < .6 else MATTE, sides=4)
    spike((s * .62, .05, -.0), (s * 1.02, -.10, -.95), .13, .02, "bone", sides=4)
    fin((s * .66, .20, .25), [(s * 1.25, .95, -.75), (s * 1.50, .42, -.95), (s * 1.40, -.12, -.85)])
for s, l in ((1, 1.), (-1, .46)):                              # the horns: the right one ends in an old break
    P = [V(s * .42, .60, .05), V(s * .62, .98, -.55), V(s * .74, 1.22, -1.20), V(s * .72, 1.55, -1.75), V(s * .60, 2.05, -2.05)]; R_ = [.24, .20, .155, .105, .02]
    for i in range(4 if l == 1 else 2): spike(P[i], P[i + 1], R_[i], R_[i + 1], ("bone", "bone", "bone", "bone")[i], sides=5, cap=l < 1 and i == 1)
part = 1                                                       # the lower jaw round its hinge at (0, -.28, .42) of the skull
cube((0, -.14, 1.10), (1.02, .30, 2.2), "scale", taper=.62, tz=.8, top="gum", under="belly", skip="b"); cube((0, .02, 1.0), (.52, .10, 1.9), "gum", taper=.6, skip="bd", plain=True)
for s in (1, -1):
    cube((s * .50, -.05, .30), (.16, .42, .7), "dark", taper=.8, skip="")
    for z, x, l in ((2.12, .24, .52), (1.80, .34, .40), (1.42, .40, .34)): spike((s * x, .0, z), (s * (x + .03), l, z + .08), .07, .015, "bone", FINE, sides=4)
    spike((s * .22, -.28, 1.75), (s * .26, -.62, 1.45), .08, .015, "bone", FINE, sides=3)
spike((0, -.30, 1.95), (0, -.85, 1.70), .10, .015, "bone", FINE, sides=4); spike((0, -.28, 1.35), (0, -.66, 1.05), .08, .015, "bone", FINE, sides=3)
part = 2                                                       # the lids, hung from the upper edge of the eyes: Java draws them out
for s in (1, -1): cube((s * .715, -.17, 1.00), (.10, .34, .46), "dark", rot(0, s * -6), plain=True, skip="bu")
done("head", .9, .55)
part = 0                                                       # one piece of the neck, .8 long, from its joint forward
cube((0, 0, .42), (1.24, 1.12, .98), "scale", taper=.94, skip="fb"); cube((0, -.56, .42), (.80, .16, .94), "belly", taper=.94, skip="fbu"); cube((0, .56, .42), (.60, .16, .9), "dark", taper=.9, skip="fbd"); spike((0, .55, .50), (0, 1.12, .12), .13, .02, "bone", sides=4)
part = 1                                                       # one piece of the tail, .95 long, from its joint backward
cube((0, 0, -.5), (1.2, 1.05, 1.12), "scale", rot(0, 180), taper=.88, skip="fb"); cube((0, -.50, -.5), (.72, .14, 1.05), "belly", rot(0, 180), taper=.88, skip="fbu"); spike((0, .46, -.40), (0, 1.0, -.86), .13, .02, "bone", sides=4)
part = 2                                                       # its end: a leaf of bone and skin
cube((0, 0, -.45), (.34, .30, .95), "scale", rot(0, 180), taper=.5, skip="fb"); spike((0, 0, -.8), (0, .05, -2.1), .10, .015, "bone", sides=4)
for s in (1, -1): spike((s * .1, 0, -.55), (s * .72, .02, -1.35), .08, .015, "bone", sides=3); quad([(s * .1, 0, -.6), (s * .1, 0, -.6), (s * .66, .02, -1.28), (0, .04, -1.75)], "green", LEAF)
done("spine", .8, .7)
DENS = 8.
part = 0                                                       # the trunk: joints at (0,.35,3.0) neck, (0,.1,-3.1) tail, (+-1.15,1.2,1.5) wings, (+-1.35,-.6,1.6) and (+-1.2,-.35,-2.2) legs
cube((0, 0, 1.05), (2.8, 2.7, 2.7), "scale", taper=.90, skip="b"); cube((0, .12, 2.72), (2.1, 2.05, .95), "scale", taper=.70, skip="b"); cube((0, .02, -.95), (2.35, 2.25, 1.9), "scale", rot(0, 180), taper=.94, skip="fb"); cube((0, .06, -2.5), (2.3, 2.1, 1.5), "scale", rot(0, 180), taper=.62, skip="b")
cube((0, -1.30, 1.05), (1.9, .26, 2.9), "belly", taper=.85, skip="bu"); cube((0, -1.08, -.95), (1.6, .24, 1.9), "belly", skip="fbu"); cube((0, 1.32, .9), (1.3, .26, 2.9), "dark", taper=.7, skip="bd"); cube((0, 1.10, -1.5), (1.05, .22, 2.6), "dark", rot(0, 180), taper=.6, skip="bd")
for z, h in ((2.45, .62), (1.75, .85), (1.0, 1.0), (.2, .95), (-.6, .80), (-1.4, .72), (-2.2, .62)): spike((0, 1.2 - .06 * abs(z - 1) * .8, z + .12), (0, 1.35 + h - .05 * abs(z - 1), z - .42), .20, .02, "bone", sides=4)
for s in (1, -1):
    cube((s * 1.42, .55, 1.35), (.95, 1.45, 1.9), "scale", rot(0, 0, s * -8), taper=.86); cube((s * 1.50, 1.18, 1.35), (.95, .34, 1.7), "dark", rot(0, 0, s * -14), taper=.85, skip="d")
    for z in (.15, -.45, -1.05): cube((s * 1.20, -.15, z), (.34, 1.75, .26), "dark", rot(16, 0, s * 6), plain=True, skip="d")
spike((-.75, .9, .1), (-1.35, 2.5, -.55), .10, .09, "oak", sides=4, cap=True); cube((-.93, 1.38, -.10), (.28, .16, .28), "iron", rot(-20, 0, 20), kind=METAL, plain=True)      # the stump of a lance: somebody tried before
done("trunk", 1.4, .5)
DENS = 9.
part = 0; cube((0, -.62, 0), (.80, 1.6, 1.05), "scale", rot(0, 0, 0), skip="u"); cube((.0, -.2, .1), (.92, .9, 1.2), "scale", skip="u")            # upper leg, down from its joint, 1.3 long
part = 1; cube((0, -.55, 0), (.56, 1.35, .62), "scale", skip="u"); cube((0, -.62, -.26), (.40, 1.0, .2), "dark", skip="u", plain=True); spike((0, -.15, -.28), (0, .05, -.85), .11, .02, "bone", sides=4)
part = 2; cube((0, -.14, .30), (.84, .34, 1.0), "scale", taper=.9, skip=""); [spike((x, -.16, .72), (x * 1.25, -.30, 1.32), .13, .02, "bone", sides=4) for x in (-.29, 0, .29)]
done("leg", .8, .6)
part = 0; cube((1.35, 0, 0), (.62, .56, 3.0), "scale", rot(0, 90), taper=.75, skip="b"); cube((1.3, .28, 0), (.36, .16, 2.7), "dark", rot(0, 90), taper=.7, skip="bd", plain=True)      # a wing's upper arm, 2.8 long, to its left
part = 1; cube((1.5, 0, 0), (.44, .42, 3.25), "scale", rot(0, 90), taper=.72, skip="b"); cube((0, 0, 0), (.56, .52, .56), "dark", plain=True); cube((3.05, 0, .05), (.42, .40, .42), "dark", plain=True)      # the forearm, 3.05 long, with the knuckle of the wrist
part = 2; spike((0, 0, 0), (1, 0, 0), .15, .07, "bone", sides=4)            # a finger, one block long: Java stretches it
part = 3; spike((0, 0, .1), (.15, .25, .55), .13, .10, "bone", sides=4); spike((.15, .25, .55), (.05, -.05, 1.0), .10, .015, "bone", sides=4)      # the thumb
done("wing", .6, .75)

# ================================================================== helpers for bent iron and wood
def out(p, away, mat, **k):
    """a face that looks towards `away`"""
    p = [V(x) for x in p]; n = np.cross(p[2] - p[0], p[3] - p[1]); quad(p if n @ V(away) > 0 else p[::-1], mat, k.get("kind", MATTE), k.get("col", W), k.get("plain", False), k.get("dens"), k.get("var", 0))
def sweep(P, hw, hh, axis, mat, inner=None, skip="", ends=True, **k):
    """a band along P: hw = half its width along `axis`, hh = half its thickness (numbers or one per point); inner = the stuff of its inner side; skip of o i + -"""
    P = [V(p) for p in P]; axis = unit(axis); n = len(P); mid = sum(P) / n; hw = [hw] * n if np.isscalar(hw) else hw; hh = [hh] * n if np.isscalar(hh) else hh; R = []
    for i in range(n): d = unit(P[min(i + 1, n - 1)] - P[max(i - 1, 0)]); u = unit(np.cross(axis, d)); u = u if u @ (P[i] - mid) >= 0 else -u; R.append((P[i] + u * hh[i] - axis * hw[i], P[i] + u * hh[i] + axis * hw[i], P[i] - u * hh[i] + axis * hw[i], P[i] - u * hh[i] - axis * hw[i], u))
    for i, (a, b) in enumerate(zip(R, R[1:])):
        for j, (s, w) in enumerate((("o", a[4]), ("+", axis), ("i", -a[4]), ("-", -axis))):
            if s not in skip: q = [a[j], a[(j + 1) % 4], b[(j + 1) % 4], b[j]]; out(q if s in "oi" else [q[1], q[2], q[3], q[0]], w, inner if s == "i" and inner else mat, **k)
    if ends: d = P[0] - P[1]; out(R[0][:4], d, mat, **k); out(R[-1][:4], P[-1] - P[-2], mat, **k)
def disc(c, axis, r, mat, sides=8, **k):
    """a round face"""
    c, a = V(c), unit(axis); x = unit(np.cross(a, V(.2, .9, .3) if abs(a[1]) < .9 else V(1, 0, 0))); y = np.cross(a, x); g = [c + (x * math.cos(T * (i + .5) / sides) + y * math.sin(T * (i + .5) / sides)) * r for i in range(sides)]; [out([g[0], g[j], g[j + 1], g[min(j + 2, sides - 1)]], a, mat, **k) for j in range(1, sides - 1, 2)]
def beam(a, b, w, h, mat, **k):
    """a square timber from a to b"""
    a, b = V(a), V(b); d = unit(b - a); y = math.degrees(math.atan2(d[0], d[2])); x = -math.degrees(math.asin(d[1])); cube((a + b) / 2, (w, h, np.linalg.norm(b - a)), mat, rot(x, y), **k)

# ================================================================== the ballista: oak, bronze, arms of dragon horn. Origin on the ground under its turret; the bed turns round (0, 3.3, .5)
DENS = 6.
part = 0                                                       # the carriage
for s in (1, -1):
    beam((s * 1.15, 1.45, -3.3), (s * 1.15, 1.45, 2.5), .40, .46, "oak"); beam((s * 1.0, 1.6, 1.9), (s * .55, 3.25, .75), .34, .34, "oak", skip="fb"); beam((s * 1.0, 1.6, -.9), (s * .55, 3.25, .35), .34, .34, "oak", skip="fb"); beam((s * 1.1, 1.6, -3.0), (s * .45, 2.75, -2.3), .26, .26, "oak", skip="fb")
    cube((s * 1.15, 1.45, 2.42), (.50, .56, .34), "bronze", kind=METAL); cube((s * .62, 3.18, .55), (.30, .62, .80), "bronze", kind=METAL)
for z, w in ((1.45, 3.4), (-1.75, 3.4)): cube((0, 1.32, z), (w, .30, .30), "iron", kind=METAL)
cube((0, 1.45, 2.1), (2.0, .36, .36), "oak", skip="lr"); cube((0, 1.45, -2.9), (2.0, .36, .36), "oak", skip="lr"); cube((0, 2.72, -2.3), (1.3, .26, .30), "oak")
part = 1                                                       # a wheel round the x axis, radius 1.35
N = 12; ring = [(0, 1.18 * math.cos(T * i / N), 1.18 * math.sin(T * i / N)) for i in range(N + 1)]; sweep(ring, .15, .16, (1, 0, 0), "oak", ends=False)
cube((0, 0, 0), (.62, .46, .46), "bronze", kind=METAL)
for i in range(4): a = T * i / 8; d = V(0, math.cos(a), math.sin(a)) * 1.06; beam(-d, d, .14, .17, "oak", skip="fb", plain=True)
part = 2                                                       # an arm: the horn of a dragon, to their left, tip pointing forward
P = [V(0, 0, 0), V(.85, .02, -.10), V(1.75, .05, .02), V(2.6, .08, .42), V(3.05, .10, .98)]; R_ = [.30, .27, .21, .14, .07]
for i in range(4): spike(P[i], P[i + 1], R_[i], R_[i + 1], "horn" if i else "bronze", sides=6, cap=i == 3)
cube((.80, .02, -.09), (.22, .62, .62), "bronze", kind=METAL)
part = 3                                                       # the winch round the x axis with four handles
spike((-.85, 0, 0), (.85, 0, 0), .26, .26, "rope", sides=8); [spike((s * .85, 0, 0), (s * 1.02, 0, 0), .34, .34, "bronze", sides=8, cap=True, kind=METAL) for s in (1, -1)]
for s in (1, -1): beam((s * 1.10, -.95, 0), (s * 1.10, .95, 0), .12, .12, "oak"); beam((s * 1.10, 0, -.95), (s * 1.10, 0, .95), .12, .12, "oak")
part = 4                                                       # the bolt: a ship's mast with a barbed head; its middle lies in the origin
spike((0, 0, -3.0), (0, 0, 2.4), .15, .21, "oak", sides=6, n=2)
for z in (-1.6, .2, 1.8): spike((0, 0, z), (0, 0, z + .28), .235, .245, "iron", kind=METAL, sides=6)
spike((0, 0, 2.3), (0, 0, 2.75), .30, .36, "iron", kind=METAL, sides=6, cap=True); spike((0, 0, 2.7), (0, 0, 4.1), .34, .02, "iron", kind=METAL, sides=4)
for i in range(4): a = T * (i + .5) / 4; d = V(math.cos(a), math.sin(a), 0); spike(d * .22 + V(0, 0, 3.1), d * .80 + V(0, 0, 2.15), .13, .02, "iron", kind=METAL, sides=4)
for i in range(3):
    a = T * (i + .25) / 3; d = V(math.cos(a), math.sin(a), 0); q = [d * .14 + V(0, 0, -1.7), d * .14 + V(0, 0, -2.95), d * .92 + V(0, 0, -3.35), d * .80 + V(0, 0, -2.45)]; n = np.cross(d, V(0, 0, 1)) * .04; out([x + n for x in q], n, "green"); out([x - n for x in q], -n, "green")
part = 5                                                       # the bed round its pivot: rails, the two rope springs with bronze caps, a dragon's head of bronze under the front
for s in (1, -1):
    beam((s * .34, 0, -3.6), (s * .34, 0, 2.9), .26, .40, "oak"); spike((s * .86, -.72, 1.7), (s * .86, .82, 1.7), .34, .34, "rope", sides=8)
    for y in (-.86, .80): spike((s * .86, y, 1.7), (s * .86, y + .18, 1.7), .46, .46, "bronze", kind=METAL, sides=8, cap=True)
    cube((s * .86, .04, 2.12), (.26, 1.7, .20), "oak")
cube((0, -.12, -.3), (.46, .20, 6.2), "oak", skip="lrd"); cube((0, .95, 1.95), (2.5, .26, .34), "oak"); cube((0, -.95, 1.95), (2.5, .26, .34), "oak")
cube((0, -.05, 3.1), (.78, .62, .7), "bronze", taper=.8, kind=METAL); cube((0, -.10, 3.62), (.52, .40, .5), "bronze", taper=.7, kind=METAL); [spike((s * .28, .25, 3.0), (s * .52, .72, 2.45), .10, .02, "bronze", kind=METAL, sides=4) for s in (1, -1)]
part = 6                                                       # the claw that holds the rope and slides on the bed
cube((0, .02, 0), (.56, .34, .62), "bronze", kind=METAL); [spike((s * .16, .15, .2), (s * .16, .52, .02), .09, .03, "iron", kind=METAL, sides=4) for s in (1, -1)]
part = 7; spike((0, 0, 0), (0, 0, 1), .07, .07, "rope", sides=4, dens=9, turn=.5)      # a rope, one block long: Java stretches it
done("ballista", 1.6, .55)

# ================================================================== one scale of the cloak, as large as a shield: bent both ways, thick, its root above
DENS = 10.
part = 0; X = [-.62, 0, .62]; Y_ = [.70, .05, -.80]; G = lambda x, y, k: V(x * (1 - .10 * (y < -.5)), y, .30 - .52 * abs(x) - .26 * (y - .05) ** 2 + (.05 if k else -.05))
for i in range(2):
    for j in range(2): q = [(X[i], Y_[j + 1]), (X[i + 1], Y_[j + 1]), (X[i + 1], Y_[j]), (X[i], Y_[j])]; quad([G(x, y, 1) for x, y in q], f"scale{i}{j}", MATTE, W, False, None, 0, (14, 16)); quad([G(x, y, 0) for x, y in [q[1], q[0], q[3], q[2]]], f"scale{1 - i}{j}", MATTE, V(.62, .66, .66), False, None, 0, (14, 16))
spike((0, .62, .10), (0, .98, -.16), .13, .04, "bone", sides=4)
done("scale", .8, .8)

# ================================================================== the beast of the shoulder: broad and short like an old dog, tusks, horns rolled like a ram's; half of it is fire
DENS = 14.
part = 0                                                       # the skull at its joint
cube((0, .18, .42), (1.90, 1.40, 1.25), "scale", taper=.90, skip="b"); cube((0, .08, 1.36), (1.60, 1.12, .80), "scale", taper=.88, tz=.82, shear=-.05, under="gum", skip="b"); cube((0, .01, 2.02), (1.40, .88, .66), "scale", taper=.80, tz=.86, shear=-.03, under="gum", skip="b"); cube((0, .02, 2.42), (1.10, .62, .24), "scale", taper=.70, tz=.66, under="gum", skip="b")
cube((0, .70, 1.02), (.62, .34, 1.5), "dark", rot(14), taper=.6, skip="db"); cube((0, .50, 1.95), (.74, .22, .72), "dark", rot(12), taper=.7, skip="db"); [spike((0, y, z), (0, y + h, z - .42), .16, .02, "bone", sides=4) for y, z, h in ((.42, 2.15, .40), (.78, 1.35, .46), (.92, .72, .60), (.88, .10, .66))]
for s in (1, -1):
    cube((s * .36, .30, 2.40), (.30, .24, .26), "dark", rot(0, s * 14), plain=True, skip="bd"); cube((s * .39, .27, 2.52), (.16, .12, .08), "mouth", plain=True, skip="bud"); cube((s * .90, .46, .94), (.14, .50, .60), "mouth", rot(0, s * -10), plain=True, skip="b"); cube((s * .94, .45, .96), (.12, .32, .42), "dark", rot(0, s * -10), side="eye", plain=True, skip="bud", kind=GEM)
    cube((s * .80, .86, .92), (.62, .30, 1.15), "dark", rot(18, s * -8, s * -18), taper=.7, skip="b"); cube((s * .95, -.20, .35), (.34, .80, .95), "dark", taper=.75, skip="b")
    for z, l, x, r in ((2.02, 1.05, .50, .15), (1.62, .56, .66, .10), (1.28, .50, .70, .09), (.98, .40, .74, .08)): spike((s * x, -.36, z), (s * (x + .06), -.36 - l, z + .16), r, .015, "bone", sides=4)
    P = [V(s * .72, .84, .05), V(s * 1.12, 1.12, -.42), V(s * 1.42, .86, -.86), V(s * 1.50, .34, -.78), V(s * 1.46, .16, -.30), V(s * 1.38, .36, .06)]; R_ = [.30, .27, .22, .17, .11, .02]; [spike(P[i], P[i + 1], R_[i], R_[i + 1], "horn", sides=5) for i in range(5)]
    for y, z in ((.62, -.15), (.10, -.25)): spike((s * .92, y, z + .2), (s * 1.42, y + .10, z - .45), .13, .02, "bone", FINE, sides=4)
part = 1                                                       # its jaw round (0, -.42, .30) of the skull, heavier than the skull
cube((0, -.20, .62), (1.62, .52, 1.36), "scale", taper=.94, tz=.92, top="gum", under="belly", skip="b"); cube((0, -.18, 1.72), (1.52, .48, .92), "scale", taper=.66, tz=.70, top="gum", under="belly", skip="b"); [cube((s * .80, .06, .20), (.26, .70, .8), "dark", taper=.8) for s in (1, -1)]
for s in (1, -1):
    for z, x, l, r in ((1.98, .40, .82, .14), (1.62, .60, .46, .09), (1.22, .64, .40, .08), (.86, .66, .32, .07)): spike((s * x, 0, z), (s * (x + .03), l, z + .10), r, .015, "bone", sides=4)
    spike((s * .42, -.40, 1.55), (s * .50, -.86, 1.2), .11, .02, "bone", FINE, sides=4)
part = 2; cube((0, 0, .62), (.62, .12, 1.3), "gum", taper=.8, skip="b"); cube((0, .06, 1.45), (.50, .12, .5), "gum", rot(-24), taper=.6, skip="b")           # the tongue
part = 3; [cube((s * .95, -.18, .98), (.14, .36, .48), "dark", rot(0, s * -10), plain=True, skip="bu") for s in (1, -1)]           # the lids, hung at y .62
part = 4; cube((0, 0, .36), (1.44, 1.26, .86), "scale", taper=.96, skip="fb"); cube((0, -.62, .36), (.98, .18, .82), "belly", skip="fbu"); [spike((s * .34, .58, .50), (s * .48, 1.05, .05), .14, .02, "bone", sides=4) for s in (1, -1)]      # a piece of its neck, .7 long
done("beast", .9, .55)

# ================================================================== the chest: oak and iron, its lid opens to the front like a mouth. Origin on the ground under its middle; the lid turns round (0, 1.42, -.72), the front looks along +z
DENS = 9.
part = 0
cube((0, .86, 0), (2.3, 1.08, 1.44), "oak", top="mouth"); cube((0, .33, 0), (2.42, .20, 1.56), "iron", kind=METAL)
for x in (-.98, 0, .98): cube((x, .86, 0), (.24, 1.12, 1.54), "iron", kind=METAL, skip="d")
for x in (-1.0, 1.0):
    for z in (-.55, .55): cube((x, .13, z), (.34, .26, .40), "bronze", kind=METAL); [spike((x + k * .11, .10, z + .15), (x + k * .15, .02, z + .42), .07, .02, "bone", FINE, sides=3) for k in (-1, 0, 1)]
for s in (1, -1): sweep([(s * 1.24, 1.0, -.22), (s * 1.34, .82, -.2), (s * 1.34, .82, .2), (s * 1.24, 1.0, .22)], .04, .05, (1, 0, 0), "iron", kind=METAL, plain=True)
part = 1                                                       # the lid from its hinge: three boards in an arch, iron bands, teeth of iron under the front edge
A = [(0, .0), (.10, .40), (.46, .66), (.98, .66), (1.34, .40), (1.44, .0)]
sweep([(0, y, z) for z, y in A], 1.15, .06, (1, 0, 0), "oak", inner="mouth", ends=False); [sweep([(x, y * 1.05 + .02, z) for z, y in A], .12, .09, (1, 0, 0), "iron", ends=False, skip="i", kind=METAL) for x in (-.98, 0, .98)]
for s in (1, -1): p = [V(s * 1.12, y, z) for z, y in A]; out([p[0], p[5], p[4], p[1]], (s, 0, 0), "oak"); out([p[1], p[4], p[3], p[2]], (s, 0, 0), "oak"); out([p[0], p[5], p[4], p[1]], (-s, 0, 0), "mouth", plain=True); out([p[1], p[4], p[3], p[2]], (-s, 0, 0), "mouth", plain=True)
for x in (-.80, -.40, .40, .80): spike((x, .05, 1.38), (x, -.30, 1.34), .10, .02, "iron", kind=METAL, sides=4)
part = 2; cube((0, 0, .08), (.66, .74, .18), "bronze", front="lock", kind=METAL); [spike((s * .22, .30, .08), (s * .42, .62, .04), .09, .02, "bronze", kind=METAL, sides=4) for s in (1, -1)]                   # the lock, a dragon's face
part = 3; spike((0, 0, 0), (0, 0, .85), .07, .07, "gold", kind=METAL, sides=6, cap=True); [cube((x, y, .92), (a, b, .10), "gold", kind=METAL, plain=True) for x, y, a, b in ((.22, 0, .12, .5), (-.22, 0, .12, .5), (0, .25, .5, .12), (0, -.25, .5, .12))]; cube((0, -.13, .10), (.08, .26, .10), "gold", kind=METAL, plain=True)      # the key, its bow points to the front
done("chest", .8, .55)

# ================================================================== the trap: a jaw is half a hoop of radius 3.7 round the x axis, standing up in y; Java lays it down. Origin in the middle of the plate
DENS = 7.
part = 0                                                       # a jaw with its nine teeth, which look along +z (inwards when it lies open on its back they look up)
N = 12; R0 = 3.7; H = [(R0 * math.cos(math.pi * i / N), .16 + 1.06 * R0 * math.sin(math.pi * i / N), 0) for i in range(N + 1)]; sweep(H, .27, .20, (0, 0, 1), "iron", kind=METAL)
for i in range(1, 12):
    a = math.pi * i / N; c = V(R0 * .97 * math.cos(a), .16 + 1.06 * R0 * .97 * math.sin(a), .10); l = 1.30 if i % 2 else 1.0; spike(c, c + V(-l * math.cos(a), -l * math.sin(a), 1.0), .30, .02, "iron", kind=METAL, col=V(1.3, 1.3, 1.25), sides=4)
part = 1                                                       # the plate, the long springs left and right, the bolt of the hinge
spike((0, .06, 0), (0, .20, 0), 1.35, 1.25, "iron", kind=METAL, sides=10, cap=True); spike((0, .20, 0), (0, .30, 0), .55, .48, "bronze", kind=METAL, sides=8, cap=True); cube((0, .10, 0), (7.6, .16, .42), "iron", kind=METAL)
for s in (1, -1): cube((s * 3.72, .22, 0), (.46, .46, .56), "bronze", kind=METAL); beam((s * 3.9, .18, 0), (s * 5.3, .20, 0), .62, .10, "iron", kind=METAL); beam((s * 3.9, .42, 0), (s * 5.3, .24, 0), .50, .10, "iron", kind=METAL)
part = 2                                                       # one link of the chain, .62 long, lying flat round the z axis
sweep([(.0, 0, -.31), (.17, 0, -.20), (.17, 0, .20), (0, 0, .31), (-.17, 0, .20), (-.17, 0, -.20), (0, 0, -.31)], .055, .055, (0, 1, 0), "iron", ends=False, plain=True, skip="i", kind=METAL)
part = 3; spike((0, 1.1, 0), (0, -.1, 0), .16, .10, "iron", kind=METAL, sides=6, cap=True); cube((0, 1.12, 0), (.46, .16, .46), "iron", kind=METAL)      # the peg of the chain
done("trap", 1.2, .6)

# ================================================================== a dead knight of the order; the feet are missing on purpose. Origin at the hip, .0 = 1.05 above the ground; four helms
DENS = 11.
part = 0                                                       # trunk with the white tabard
cube((0, .42, 0), (.72, .86, .42), "plate", front="cross", kind=MATTE, skip="d"); cube((0, -.42, .02), (.76, .86, .46), "cloth", front="cross", skip="ub", taper=1.); cube((0, -.02, 0), (.78, .14, .50), "leather", plain=True); cube((0, -.02, .26), (.18, .18, .06), "gold", kind=METAL, plain=True, skip="b")
cube((0, .30, -.26), (.80, 1.7, .10), "green", rot(8)); cube((0, .92, 0), (.36, .16, .34), "plate", plain=True, skip="d")
part = 1; cube((0, .28, 0), (.50, .56, .52), "plate", front="grille", kind=METAL); cube((0, .60, 0), (.44, .10, .46), "gold", kind=METAL, plain=True, skip="d"); spike((0, .62, 0), (0, .86, 0), .20, .03, "plate", kind=METAL, sides=6)      # the great helm with a point
part = 2; cube((0, .26, 0), (.48, .52, .52), "plate", front="grille", kind=METAL); [spike((s * .24, .40, 0), (s * .62, .62, .02), .10, .07, "horn", sides=5) for s in (1, -1)]; [spike((s * .62, .62, .02), (s * .72, 1.02, .08), .07, .01, "horn", sides=5) for s in (1, -1)]      # the horned one
part = 3; cube((0, .24, .02), (.48, .48, .50), "plate", front="grille", kind=METAL, taper=.86); cube((0, .54, -.02), (.40, .18, .46), "plate", kind=METAL, taper=.6, skip="d"); sweep([(0, .56, .28), (0, .82, .16), (0, .92, -.12), (0, .74, -.42), (0, .30, -.52)], .06, .11, (1, 0, 0), "wax", plain=True)      # the one with the red crest
part = 4; cube((0, .25, 0), (.46, .50, .48), "plate", front="grille", kind=METAL); cube((0, .44, 0), (.94, .08, .92), "plate", kind=METAL, plain=True); spike((0, .48, 0), (0, .70, 0), .27, .12, "plate", kind=METAL, sides=6, cap=True)      # the kettle hat
part = 5; cube((.06, -.02, 0), (.40, .30, .44), "plate", kind=METAL, rot=None) if False else cube((.06, -.02, 0), (.40, .30, .44), "plate", kind=METAL); cube((.04, -.38, 0), (.24, .60, .26), "plate", kind=METAL, skip="u"); cube((.04, -.70, .02), (.28, .22, .30), "leather", plain=True)      # their left arm, down from its shoulder; the right one is its mirror
part = 6                                                       # the kite shield; its face looks along +z, its middle in the origin, 1.0 wide, 1.75 high
C = [(-.50, .62), (0, .80), (.50, .62), (.50, .05), (0, -1.0), (-.50, .05)]; g = lambda x, y, z=0: V(x, y, .16 - .5 * abs(x) * .5 + z)
quad([g(-.5, .05), g(0, .05), g(0, .80), g(-.5, .62)], "shieldl", MATTE, W, False, None, 0, (12, 16)); quad([g(0, .05), g(.5, .05), g(.5, .62), g(0, .80)], "shieldr", MATTE, W, False, None, 0, (12, 16)); quad([g(0, -1.0), g(0, -1.0), g(0, .05), g(-.5, .05)], "shielda", MATTE, W, False, None, 0, (12, 20)); quad([g(0, -1.0), g(0, -1.0), g(.5, .05), g(0, .05)], "shieldb", MATTE, W, False, None, 0, (12, 20))
quad([g(.5, .05, -.08), g(-.5, .05, -.08), g(-.5, .62, -.08), g(.5, .62, -.08)], "leather"); quad([g(0, -1.0, -.08), g(0, -1.0, -.08), g(-.5, .05, -.08), g(.5, .05, -.08)], "leather")
for a, b in zip(C, C[1:] + C[:1]): p, q = g(*a, -.03), g(*b, -.03); sweep([p, q], .06, .045, (0, 0, 1), "gold", kind=METAL, plain=True, ends=False, skip="i")
part = 7; cube((0, .72, 0), (.13, 1.36, .05), "plate", kind=METAL, plain=True); cube((0, .02, 0), (.46, .09, .12), "gold", kind=METAL, plain=True); cube((0, -.16, 0), (.08, .30, .08), "leather", plain=True)      # the sword, up from the fist
done("knight", .7, .6)

# ================================================================== the buried one: a vertebra as big as a barrel, 1.15 long along z, the ground side below
DENS = 8.
part = 0
spike((0, 0, -.56), (0, 0, .02), .62, .44, "bone", sides=7, cap=True); spike((0, 0, .02), (0, 0, .56), .44, .60, "bone", sides=7, cap=True)
spike((0, .40, .16), (0, 1.45, -.20), .22, .15, "bone", sides=4, flat=.55); spike((0, 1.45, -.20), (0, 2.05, -.55), .15, .02, "bone", sides=4, flat=.55)
for s in (1, -1): spike((s * .40, .22, .05), (s * 1.05, .42, -.12), .16, .07, "bone", sides=4, cap=True); spike((s * .42, -.12, .10), (s * 1.10, -.28, -.02), .15, .13, "bone", sides=5); spike((s * 1.10, -.28, -.02), (s * 1.32, -.98, -.10), .13, .09, "bone", sides=5, cap=True)
part = 1; spike((0, 0, .45), (0, .03, -.65), .30, .20, "bone", sides=6, cap=True); spike((0, .18, .1), (0, .72, -.40), .13, .02, "bone", sides=4)            # one of the last ones
part = 2; spike((0, 0, .5), (0, .10, -1.5), .22, .02, "bone", sides=5, cap=True, n=1); [spike((s * .1, .02, -.3), (s * .55, .08, -1.05), .09, .02, "bone", sides=4) for s in (1, -1)]            # the tip of the tail
R_ = np.random.default_rng(4); part = 3; hull([unit(R_.normal(size=3)) * (.42 + .16 * R_.random()) * V(1.1, .8, 1) for _ in range(9)], "earth")
part = 4; hull([unit(R_.normal(size=3)) * (.36 + .18 * R_.random()) * V(1, 1.1, .9) for _ in range(8)], "earth"); cube((0, .30, 0), (.42, .12, .44), "green", rot(8, 20, 6), plain=True, skip="d")
done("spineold", .8, .74)

# ================================================================== the barrel: origin in the middle of its floor, 2.1 high, radius .70 below and .90 in the middle. Ten staves; Java sets them round
DENS = 9.
part = 0; N = 10; hs = (0, .52, 1.05, 1.58, 2.1); rs = (.70, .84, .90, .84, .70); h_ = math.tan(math.pi / N)                                                     # one stave, on the +z side
for i in range(4): a, b, r, q = hs[i], hs[i + 1], rs[i], rs[i + 1]; quad([(-r * h_, a, r), (r * h_, a, r), (q * h_, b, q), (-q * h_, b, q)], "oak", var=i, size=(8, 12)); quad([((r - .1) * h_, a, r - .1), (-(r - .1) * h_, a, r - .1), (-(q - .1) * h_, b, q - .1), ((q - .1) * h_, b, q - .1)], "mouth", plain=True)
out([(-.70 * h_, 2.1, .70), (.70 * h_, 2.1, .70), (.60 * h_, 2.1, .60), (-.60 * h_, 2.1, .60)], (0, 1, 0), "oak", plain=True)
part = 1; disc((0, 0, 0), (0, 1, 0), .66, "oak", 10); disc((0, -.02, 0), (0, -1, 0), .66, "oak", 10); cube((.18, .05, .12), (.22, .12, .22), "leather", plain=True, skip="d")        # the lid
part = 2; sweep([(math.sin(T * (i + .5) / 10) / math.cos(math.pi / 10) * 1.0, 0, math.cos(T * (i + .5) / 10) / math.cos(math.pi / 10) * 1.0) for i in range(11)], .085, .035, (0, 1, 0), "iron", ends=False, skip="", kind=METAL, plain=True)    # a hoop of radius 1
part = 3                                                       # the burnt-in mark, over the middle of the front staves
quad([(-.42, .56, .895), (.42, .56, .895), (.42, 1.05, .955), (-.42, 1.05, .955)], "brandb", MATTE, W, False, None, 0, (16, 10)); quad([(-.42, 1.05, .955), (.42, 1.05, .955), (.42, 1.54, .895), (-.42, 1.54, .895)], "brandt", MATTE, W, False, None, 0, (16, 10))
done("barrel", .8, .7)

# ================================================================== the necklace: a tooth as long as an arm with a golden cap (hangs down from its eye), a bead
DENS = 10.
part = 0; P = [V(0, -.16, 0), V(0, -.55, .05), V(0, -.95, .02), V(0, -1.28, -.12), V(0, -1.55, -.36)]; R_ = [.20, .20, .15, .10, .015]
for i in range(4): spike(P[i], P[i + 1], R_[i], R_[i + 1], "bone", sides=6)
spike((0, .02, 0), (0, -.30, .01), .15, .245, "gold", kind=METAL, sides=6, cap=True); spike((0, -.30, .01), (0, -.38, .02), .245, .215, "gold", kind=METAL, sides=6); sweep([(0, .0, .05), (0, .14, .10), (0, .20, 0), (0, .14, -.10), (0, .0, -.05)], .04, .035, (1, 0, 0), "gold", kind=METAL, plain=True, ends=False)
part = 1; spike((0, -.20, 0), (0, -.09, 0), .09, .19, "glass", kind=GEM, sides=6); spike((0, -.09, 0), (0, .09, 0), .19, .19, "glass", kind=GEM, sides=6); spike((0, .09, 0), (0, .20, 0), .19, .09, "glass", kind=GEM, sides=6, cap=True)
part = 2; spike((0, 0, 0), (0, 0, 1), .045, .045, "leather", sides=4, dens=9)
done("string", .7, .75)

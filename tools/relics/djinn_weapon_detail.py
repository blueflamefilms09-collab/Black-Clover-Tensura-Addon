"""djinn_weapon_detail (5.25.0): the detail pass of the 36 Djinn weapons, added AFTER each weapon's own builder (nothing the builders make is removed).

Every weapon (item space: grip at the origin, the haft along +y, units px) is read back from the mesh the builder just made, and then gets, in the Djinn's own
materials: a wrapped grip with a studded hand-guard, a faceted pommel with spikes, a glowing butt gem and two weighted tassels; rune bands (glow rings between
trim rings) down the haft; a crown of spikes and beads at the head's foot; a halo ring with spokes behind the head; two flowing cloth ribbons; a glow gem on the tip.
All of it is placed from what the weapon already has (the haft is found by scanning the mesh), so a bow, a pair of claws or a horn only gets the parts that touch
their own haft. Switch it off with the environment variable DJINN_WEAPON_DETAIL=0 (the tools then write the old weapons).

    install()   wraps djinn_unique_arms.WEAPONS (the first twelve) and djinn36_reg.SETS[name]["weapon"] (the other twenty-four); idempotent.
"""
import math
import os

import numpy as np

import mesh_lib as ml
import djinn_unique as du
import djinn_unique_arms as dua
from djinn_unique import C, S, collar, spike, orb, ring_path, sweep_flat, pf_ribbon, curve, leaf
from djinn_unique_heads import blade3

ON = os.environ.get("DJINN_WEAPON_DETAIL", "1") != "0"
_done = [False]


def scan(k):
    """-> (ymin, ymax, head_y, head_cx, head_cz, haft_r, covered(y)) from the weapon parts built so far."""
    pts = np.array([v for p in k.m.parts if p.name.startswith("weapon__") for v in p.V]) if k.m.parts else np.zeros((0, 3))
    if len(pts) == 0:
        return None
    ymin, ymax = float(pts[:, 1].min()), float(pts[:, 1].max())
    n = int(math.ceil((ymax - ymin) / 2.0)) + 1
    cov = [False] * n
    rad = [0.0] * n
    for x, y, z in pts:
        b = int((y - ymin) // 2.0)
        r = max(abs(x), abs(z))
        rad[b] = max(rad[b], r)
        if abs(x) < 1.8 and abs(z) < 1.8:
            cov[b] = True
    haft = [rad[b] for b in range(n) if cov[b] and ymin + b * 2.0 < 2.0 and rad[b] < 1.8]
    haft_r = max(0.7, min(1.1, float(np.median(haft)) if haft else 0.8))
    head_y = ymin + 0.62 * (ymax - ymin)
    for b in range(n):                                              # the first bin past the hand whose reach is wider than the haft: the foot of the head
        y = ymin + b * 2.0
        if y > ymin + 0.4 * (ymax - ymin) and rad[b] > 2.6:
            head_y = y
            break
    head = pts[pts[:, 1] > head_y]
    cx = float(head[:, 0].mean()) if len(head) else 0.0
    cz = float(head[:, 2].mean()) if len(head) else 0.0
    cx = max(-6.0, min(6.0, cx)) * 0.35
    return ymin, ymax, head_y, cx, cz, haft_r, (lambda y, c=cov, y0=ymin: 0 <= int((y - y0) // 2.0) < len(c) and c[int((y - y0) // 2.0)])


def embellish(k, name):
    s = scan(k)
    if s is None:
        return
    ymin, ymax, hy, cx, cz, rs, covered = s
    trim = k.trim()
    P = lambda nm, mat="plate", layer=0, smooth=40: k.part("weapon", "dtl_" + nm, mat, layer=layer, smooth=smooth)   # noqa: E731
    length = ymax - ymin

    # ---- the grip: studded wraps and a hand-guard just above the hand
    y = ymin + 2.0
    j = 0
    while y < min(4.2, hy - 6.0):
        if covered(y):
            collar(P(f"wrap_{j}", "cloth" if j % 2 == 0 else trim), y, rs + 0.5, 0.9, lip=0.25, sides=S(10), axis="y")
            if j % 2 == 1:
                for a in range(2):
                    t = a * 3.1416 + j
                    du.stud(P(f"wrap_stud_{j}_{a}", trim, smooth=0), (math.cos(t) * (rs + 0.55), y, math.sin(t) * (rs + 0.55)), 0.32, 0.4, (math.cos(t), 0, math.sin(t)))
        y += 1.5
        j += 1
    if covered(5.5) and hy > 12:
        collar(P("hand_guard", trim), 5.4, rs + 1.9, 0.8, lip=0.3, sides=S(12), axis="y")
        for a in range(4):
            t = a * math.pi / 2 + 0.4
            spike(P(f"hand_petal_{a}", "plate"), (math.cos(t) * (rs + 1.6), 5.8, math.sin(t) * (rs + 1.6)), (math.cos(t) * 0.55, 1.0, math.sin(t) * 0.55), 2.4, 0.5, 4)
        dua.w_ring(k, 7.0, rs + 0.7, "dtl_hand_ring", "plate", 0.6)

    # ---- the pommel: a faceted cap, five spikes, a glow gem, two tassels
    if covered(ymin + 1.0):
        ml.lathe(P("pommel_cap", trim), "y", (0, ymin - 0.6, 0), [(-1.0, 0.0), (0.0, rs + 0.9), (1.4, rs + 1.5), (2.6, rs + 0.7)], sides=S(10), caps=(False, False))
        for a in range(4):
            t = a * 1.5708 + 0.3
            spike(P(f"pommel_spike_{a}", trim), (math.cos(t) * (rs + 1.3), ymin + 0.8, math.sin(t) * (rs + 1.3)), (math.cos(t) * 0.9, -0.6, math.sin(t) * 0.9), 2.6, 0.45, 4)
        du.gem(k.part("weapon", "dtl_butt_gem", "crystal", layer=2, smooth=0), (0, ymin - 1.6, 0), 0.8, long=1.1, sides=5, axis="-y")
        for sgn in (-1, 1):
            du.sweep_flat(P(f"tassel_{sgn}", "cloth", smooth=45), [(sgn * 0.9, ymin + 1.0, 0.5), (sgn * 3.4, ymin + 5.0, 0.8), (sgn * 3.0, ymin + 9.0, 0.4), (sgn * 4.0, ymin + 12.0, 0.0)], 1.0, 0.22, pf_ribbon, (0, 0, 1))
            orb(P(f"tassel_bead_{sgn}", trim, smooth=0), (sgn * 2.8, ymin + 12.6, 0.0), 0.6, sides=5)

    # ---- rune bands down the haft between the hand-guard and the head's foot
    y = 10.0
    j = 0
    while y < hy - 5.0 and j < 4:
        if covered(y):
            dua.w_ring(k, y - 0.8, rs + 0.45, f"dtl_band_a{j}", trim, 0.5)
            dua.w_ring(k, y + 0.8, rs + 0.45, f"dtl_band_b{j}", trim, 0.5)
            collar(k.part("weapon", f"dtl_rune_{j}", "crystal", layer=2, smooth=0), y, rs + 0.4, 0.8, lip=0.1, sides=S(8), axis="y")
            for a in range(2):
                t = a * math.pi + j * 0.5
                du.gem(k.part("weapon", f"dtl_rune_gem_{j}_{a}", "crystal", layer=2, smooth=0), (math.cos(t) * (rs + 0.75), y, math.sin(t) * (rs + 0.75)), 0.28, long=1.3, sides=4, axis="y")
        y += 5.5
        j += 1

    # ---- the foot of the head: a crown of spikes and glow beads
    if covered(hy - 1.0) or covered(hy - 3.0):
        yc = hy - 1.5
        collar(P("crown_ring", trim), yc, rs + 2.3, 1.2, lip=0.4, sides=S(12), axis="y")
        collar(P("crown_ring2", "plate"), yc - 1.6, rs + 1.5, 0.8, lip=0.3, sides=S(12), axis="y")
        for a in range(5):
            t = a * 1.2566
            spike(P(f"crown_spike_{a}", trim), (math.cos(t) * (rs + 2.0), yc + 0.4, math.sin(t) * (rs + 2.0)), (math.cos(t) * 0.8, 1.0, math.sin(t) * 0.8), 3.4, 0.6, 4)
            orb(k.part("weapon", f"dtl_crown_bead_{a}", "crystal", layer=2, smooth=0), (math.cos(t) * (rs + 2.6), yc - 0.4, math.sin(t) * (rs + 2.6)), 0.38, sides=4)
        for sgn in (-1, 1):                                          # two long ribbons from the crown
            du.sweep_flat(P(f"ribbon_{sgn}", "cloth", smooth=45), [(sgn * 1.8, yc - 1.0, 0.6), (sgn * 4.2, yc - 7.0, 1.6), (sgn * 3.0, yc - 14.0, 0.9), (sgn * 5.0, yc - 22.0, 0.2)], 1.5, 0.25, pf_ribbon, (0, 0, 1))
        du.gem(k.part("weapon", "dtl_crown_gem", "crystal", layer=2, smooth=0), (0, yc + 0.2, rs + 2.9), 0.8, long=1.2, sides=5, axis="z")

    # ---- the halo behind the head: a glow ring with spokes and a thin trim ring
    hr = max(4.2, min(6.8, (ymax - hy) * 0.14 + 3.0))
    hyc = hy + (ymax - hy) * 0.45
    pr = k.part("weapon", "dtl_halo", "crystal", layer=2, smooth=40)
    du.sweep(pr, ring_path((cx, hyc, cz - 1.6), hr, 0, 360, "xy", 12), C(0.3, S(4)))
    pt = k.part("weapon", "dtl_halo_trim", trim, smooth=40)
    du.sweep(pt, ring_path((cx, hyc, cz - 1.6), hr + 0.9, 20, 340, "xy", 10), C(0.22, S(4)))
    for a in range(6):
        t = a * 1.0472 + 0.2
        spike(k.part("weapon", f"dtl_halo_spoke_{a}", "crystal", layer=2, smooth=0), (cx + math.cos(t) * hr, hyc + math.sin(t) * hr, cz - 1.6), (math.cos(t), math.sin(t), 0.0), 2.4 + (a % 2) * 1.2, 0.34, 4)

    # ---- the tip: a glow gem (not on a bow: its ends are limbs)
    if "SITRI" not in name.upper():
        tipx = float(np.mean([v[0] for p in k.m.parts if p.name.startswith("weapon__") for v in p.V if v[1] > ymax - 1.2]))
        du.gem(k.part("weapon", "dtl_tip_gem", "crystal", layer=2, smooth=0), (tipx, ymax + 1.4, 0), 0.7, long=1.4, sides=5, axis="y")
    sg = SIGNATURES.get(name.upper())
    if sg:
        sg(k, ymin, ymax, hy, rs)
    return length


# ---- 5.25.0: one signature piece for the Djinn whose weapon is on the owner's reference sheet (docs/djinn_weapon_detail.md); they add to the common pass, never replace a part
def _sig_amon(k, ymin, ymax, hy, rs):                     # the black greatsword: a red jewel in the flared guard, the guard sweeping down like a pair of horns
    du.gem(k.part("weapon", "dtl_sig_jewel", "crystal", layer=2, smooth=0), (0, hy - 0.5, 1.9), 1.0, long=1.1, sides=5, axis="z")
    for sgn in (-1, 1):
        sweep_flat(k.part("weapon", f"dtl_sig_horn_{sgn}", "plate", smooth=45), curve([(sgn * 1.6, hy + 0.5, 0.0), (sgn * 5.6, hy + 0.6, 0.0), (sgn * 7.4, hy - 3.0, 0.0)], 5), 1.8, 0.8, pf_ribbon, (0, 0, 1))


def _sig_vinea(k, ymin, ymax, hy, rs):                    # two sea-dragon heads on curved necks on either side of the pearl
    for sgn in (-1, 1):
        path = [(sgn * 1.4, hy - 1.0, 0.0), (sgn * 4.4, hy - 3.6, 0.0), (sgn * 6.4, hy - 1.2, 0.0), (sgn * 7.0, hy + 2.0, 0.0)]
        du.sweep_tube(k.part("weapon", f"dtl_sig_neck_{sgn}", "plate", smooth=40), curve(path, 6), 0.7, 0.35, 5)
        orb(k.part("weapon", f"dtl_sig_head_{sgn}", "plate", smooth=40), (sgn * 7.0, hy + 2.6, 0.0), 1.0, sides=6)
        spike(k.part("weapon", f"dtl_sig_beak_{sgn}", "trim"), (sgn * 7.2, hy + 3.2, 0.0), (sgn * 0.7, 0.5, 0.0), 2.2, 0.5, 4)
        orb(k.part("weapon", f"dtl_sig_eye_{sgn}", "crystal", layer=2, smooth=0), (sgn * 7.6, hy + 2.8, 0.7), 0.3, sides=4)


def _sig_zagan(k, ymin, ymax, hy, rs):                    # a spear at both ends: a gold diamond head with a green jewel at the butt too
    ml.lathe(k.part("weapon", "dtl_sig_butt_head", "trim", smooth=40), "y", (0, ymin - 7.5, 0), [(-1.2, 0.0), (1.6, 1.7), (4.8, 1.7), (7.5, 0.0)], sides=S(8), caps=(False, False))
    du.gem(k.part("weapon", "dtl_sig_butt_jewel", "crystal", layer=2, smooth=0), (0, ymin - 4.0, 1.5), 0.6, long=1.1, sides=5, axis="z")
    collar(k.part("weapon", "dtl_sig_butt_collar", "plate"), ymin + 0.2, rs + 1.2, 0.8, lip=0.3, sides=S(10), axis="y")


def _sig_paimon(k, ymin, ymax, hy, rs):                   # the crest of white feathers fanned behind the head
    cy = hy + (ymax - hy) * 0.35
    for i, a in enumerate((-62, -38, -14, 14, 38, 62)):
        r = math.radians(a)
        L = 11.0 - abs(a) * 0.06
        blade3(k.part("weapon", f"dtl_sig_feather_{i}", "cloth", smooth=45), (0, cy, -1.0), (math.sin(r), math.cos(r), 0.0), (math.sin(r) * 1.25, math.cos(r), 0.0), L, 2.4, 0.4, wdir=(0, 0, 1), n=4)


def _sig_barbatos(k, ymin, ymax, hy, rs):                 # the crossbar with a knot, as on the reference
    for sgn in (-1, 1):
        du.bar(k.part("weapon", f"dtl_sig_bar_{sgn}", "plate"), (sgn * 1.0, hy - 3.0, 0.0), (sgn * 6.6, hy - 3.0, 0.0), 0.9, 0.5, up=(0, 0, 1), taper=0.5)
        spike(k.part("weapon", f"dtl_sig_barspike_{sgn}", "trim"), (sgn * 6.4, hy - 3.0, 0.0), (sgn * 1.0, 0.0, 0.0), 2.0, 0.5, 4)
    ring_pts = ring_path((0, hy - 3.0, 1.6), 1.7, 0, 360, "xy", 8)
    du.sweep(k.part("weapon", "dtl_sig_knot", "trim", smooth=40), ring_pts, C(0.3, S(4)))


SIGNATURES = {"AMON": _sig_amon, "VINEA": _sig_vinea, "ZAGAN": _sig_zagan, "PAIMON": _sig_paimon, "BARBATOS": _sig_barbatos}


def wrap(fn, name):
    def run(k):
        fn(k)
        if ON:
            embellish(k, name)
    run.__wrapped__ = fn
    run.__name__ = getattr(fn, "__name__", "weapon") + "_detailed"
    return run


def install():
    if _done[0]:
        return
    _done[0] = True
    for n in list(dua.WEAPONS):
        dua.WEAPONS[n] = wrap(dua.WEAPONS[n], n)
    import djinn36_reg
    for n, fns in djinn36_reg.SETS.items():
        if "weapon" in fns:
            fns["weapon"] = wrap(fns["weapon"], n)

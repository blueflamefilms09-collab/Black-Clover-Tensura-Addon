"""djinn_weapon_style (5.29.0): the per-Djinn STYLE upgrade of the 36 Djinn weapons. It keeps every original weapon exactly as its builder makes it (shape, size,
grip, head) and ADDS, in the Djinn's own materials, two or three small pieces chosen from that Djinn's lore (table STYLE): scale shingles for the sea Djinn, thunder
veins for the storm ones, frost crystals, flame tongues, feathers, eyes, bells, horns, claws, thorns, chain links, gear teeth. Unlike the withdrawn 5.25.0 pass nothing
is shared between all weapons: no halo, no crown, no ribbons on every one. Off by default: DJINN_WEAPON_STYLE=1 turns it on (the tools then write the styled weapons).

    install()   wraps the weapon builders (djinn_unique_arms.WEAPONS and djinn36_reg.SETS[name]["weapon"]); idempotent.
"""
import math
import os

import mesh_lib as ml
import djinn_unique as du
import djinn_unique_arms as dua
import djinn_weapon_detail as dd
from djinn_unique import C, S, collar, spike, orb, ring_path, sweep_flat, pf_ribbon, curve
from djinn_unique_heads import blade3

ON = os.environ.get("DJINN_WEAPON_STYLE", "0") != "0"
BOLD = 1.7                     # how much bigger than the first draft every added piece is (owner: "go bolder")
_done = [False]


def _p(k, nm, mat="plate", layer=0, smooth=40):
    return k.part("weapon", "sty_" + nm, mat, layer=layer, smooth=smooth)


def _ring_dirs(n, off=0.0):
    return [(math.cos(a * 2 * math.pi / n + off), math.sin(a * 2 * math.pi / n + off)) for a in range(n)]


def scales(k, tag, y0, y1, rs, rows=6, mat="plate"):
    """Overlapping shingles down the haft: each row is a ring of small downward-leaning plates, the rows offset like fish scales."""
    n = 6
    for r in range(rows):
        y = y0 + (y1 - y0) * r / max(1, rows - 1)
        for j, (c, s) in enumerate(_ring_dirs(n, 0.5 * (r % 2))):
            spike(_p(k, f"{tag}_sc{r}_{j}", mat if (r + j) % 2 == 0 else "trim", smooth=0), (c * (rs + 0.1), y, s * (rs + 0.1)), (c * 0.8, -0.55, s * 0.8), 2.3 * BOLD, 0.62 * BOLD, 4)


def waves(k, tag, hy, rs, w=8.0):
    """Two curling wave crests rising either side of the head's foot."""
    for sgn in (-1, 1):
        sweep_flat(_p(k, f"{tag}_wave_{sgn}", "plate"), curve([(sgn * 0.8, hy - 5.0, 0.0), (sgn * w, hy - 2.6, 0.0), (sgn * (w + 1.2), hy + 1.2, 0.0), (sgn * (w - 0.6), hy + 3.2, 0.0)], 5), 2.2, 0.8, pf_ribbon, (0, 0, 1))
        orb(_p(k, f"{tag}_foam_{sgn}", "crystal", layer=2, smooth=0), (sgn * (w - 0.6), hy + 3.8, 0.0), 0.8, sides=8)


def feathers(k, tag, hy, rs=1.0, n=5, mat="cloth", spread=3.4, length=9.0):
    """Feathers hanging from the head's foot."""
    for i in range(n):
        sgn = -1 if i % 2 == 0 else 1
        x = sgn * (1.0 + spread * (i // 2 + 0.5) * 0.7)
        blade3(_p(k, f"{tag}_feather_{i}", mat), (x, hy - 1.0, 0.8), (sgn * 0.35, -1.0, 0.0), (sgn * 0.6, -1.0, 0.0), (length - i * 1.2) * 1.4, 3.2, 0.45, wdir=(1, 0, 0), n=4)


def flames(k, tag, hy, rs, n=5, r0=1.8):
    """Flame tongues: a glowing ring of curled spikes round the head's foot."""
    for j, (c, s) in enumerate(_ring_dirs(n)):
        spike(_p(k, f"{tag}_flame_{j}", "crystal", layer=2, smooth=0), (c * (rs + r0), hy - 0.6, s * (rs + r0)), (c * 0.45, 1.0, s * 0.45), (3.6 + (j % 2) * 1.4) * BOLD, 0.55 * BOLD, 5)


def frost(k, tag, hy, rs, n=8):
    """Frost crystals: long glassy spikes fanned outward from the foot."""
    for j, (c, s) in enumerate(_ring_dirs(n, 0.3)):
        spike(_p(k, f"{tag}_ice_{j}", "crystal", layer=2, smooth=0), (c * (rs + 1.2), hy - 1.4, s * (rs + 1.2)), (c * 0.85, 0.55, s * 0.85), (4.0 + (j % 2) * 1.8) * BOLD, 0.5 * BOLD, 5)


def gear(k, tag, y, rs, teeth=10, R=3.4):
    """A toothed ring (a wheel, a cog) round the haft."""
    collar(_p(k, f"{tag}_gear_hub", "trim"), y, rs + 1.4, 0.8, lip=0.25, sides=S(10), axis="y")
    for j, (c, s) in enumerate(_ring_dirs(teeth)):
        du.stud(_p(k, f"{tag}_gear_t{j}", "plate", smooth=0), (c * (rs + R), y, s * (rs + R)), 0.9, 1.4, (c, 0, s))


def eyes(k, tag, ys, rs, mat="crystal"):
    """Eyes: a glow gem set in a thin trim ring at each height, looking forward."""
    for i, y in enumerate(ys):
        dua.w_ring(k, y, rs + 0.45, f"sty_{tag}_eyering{i}", "trim", 0.5)
        du.gem(_p(k, f"{tag}_eye{i}", mat, layer=2, smooth=0), (0, y, rs + 0.7), 0.9, long=1.7, sides=5, axis="x")


def bolts(k, tag, y0, y1, rs, n=3):
    """Thunder veins: thin glowing zigzag ribbons climbing the haft."""
    for j in range(n):
        a = j * math.pi + 0.8
        c, s = math.cos(a), math.sin(a)
        pts = []
        for i in range(5):
            y = y0 + (y1 - y0) * i / 4
            off = (1.5 if i % 2 else -1.5)
            pts.append((c * (rs + 0.45) - s * off, y, s * (rs + 0.45) + c * off))
        sweep_flat(_p(k, f"{tag}_bolt_{j}", "crystal", layer=2, smooth=0), curve(pts, 5), 0.9, 0.3, pf_ribbon, (c, 0, s))


def bells(k, tag, y, rs, n=6):
    """A collar of hanging bells (or drum studs)."""
    collar(_p(k, f"{tag}_bellring", "trim"), y, rs + 1.1, 0.7, lip=0.25, sides=S(10), axis="y")
    for j, (c, s) in enumerate(_ring_dirs(n, 0.4)):
        spike(_p(k, f"{tag}_bellcord_{j}", "cloth", smooth=0), (c * (rs + 1.2), y - 0.3, s * (rs + 1.2)), (c * 0.2, -1.0, s * 0.2), 3.0, 0.24, 4)
        orb(_p(k, f"{tag}_bell_{j}", "trim", smooth=0), (c * (rs + 1.5), y - 4.0, s * (rs + 1.5)), 1.0, sides=8)


def horns(k, tag, hy, rs, up=True, span=8.0):
    """A pair of curved horns sweeping out of the head's foot."""
    d = 1 if up else -1
    for sgn in (-1, 1):
        sweep_flat(_p(k, f"{tag}_horn_{sgn}", "trim"), curve([(sgn * 1.0, hy - 1.5, 0.0), (sgn * span, hy - 1.0, 0.0), (sgn * (span + 0.6), hy + 2.4 * d, 0.0), (sgn * (span - 1.8), hy + 8.0 * d, 0.0)], 6), 2.4, 0.9, pf_ribbon, (0, 0, 1))


def quillons(k, tag, hy, rs, span=6.5):
    """Sword guard wings: a pair of gilded quillons curving down and out from the guard, each tipped with a bead."""
    for sgn in (-1, 1):
        sweep_flat(_p(k, f"{tag}_quil_{sgn}", "trim"), curve([(sgn * 1.2, hy + 0.4, 0.0), (sgn * span, hy + 0.6, 0.0), (sgn * (span + 1.6), hy - 1.8, 0.0), (sgn * (span + 1.2), hy - 4.6, 0.0)], 6), 2.0, 0.8, pf_ribbon, (0, 0, 1))
        orb(_p(k, f"{tag}_quilbead_{sgn}", "crystal", layer=2, smooth=0), (sgn * (span + 1.2), hy - 5.2, 0.0), 0.8, sides=8)


def claws(k, tag, hy, rs, n=6):
    """Curved talons spreading from the foot."""
    for j in range(n):
        sgn = -1 if j % 2 == 0 else 1
        x = sgn * (1.6 + (j // 2) * 1.6)
        spike(_p(k, f"{tag}_claw_{j}", "trim", smooth=0), (x, hy - 2.0, 0.9), (sgn * 0.9, -0.9, 0.3), 6.0, 0.8, 5)


def thorns(k, tag, y0, y1, rs, n=5):
    """Thorns with a leaf each, spiralling up the haft."""
    for j in range(n):
        y = y0 + (y1 - y0) * j / max(1, n - 1)
        a = j * 2.1
        c, s = math.cos(a), math.sin(a)
        spike(_p(k, f"{tag}_thorn_{j}", "trim", smooth=0), (c * rs, y, s * rs), (c, 0.3, s), 3.6, 0.6, 5)
        spike(_p(k, f"{tag}_leaf_{j}", "cloth", smooth=0), (c * (rs + 0.4), y + 1.2, s * (rs + 0.4)), (c * 1.0, 0.9, s * 1.0), 5.0, 1.4, 5)


def chain(k, tag, y, rs, n=5):
    """Chain links hanging from a collar."""
    collar(_p(k, f"{tag}_chaincol", "trim"), y, rs + 0.9, 0.6, lip=0.2, sides=S(10), axis="y")
    for i in range(n):
        sg = 1 if i % 2 == 0 else -1
        du.sweep(_p(k, f"{tag}_link_{i}", "plate"), ring_path((sg * (rs + 2.2), y - 3.0 - i * 2.8, 0.0), 1.5, 0, 360, "xy", 10), C(0.32, S(6)))



# Djinn -> the pieces that tell its story. head=at the head's foot (hy), haft=down the haft, y=a height from the butt.
STYLE = {
    "BAAL": [("bolts", "haft"), ("eyes", "haft")], "AMON": [("gild", "blade"), ("flames", "head")], "VINEA": [("waves", "head"), ("scales", "haft")],
    "FOCALOR": [("scales", "haft"), ("waves", "head")], "ZAGAN": [("thorns", "haft")], "ZEPAR": [("chain", "haft"), ("gear", "haft")],
    "FURFUR": [("bolts", "haft"), ("bells", "haft")], "MARCHOSIAS": [("claws", "head"), ("flames", "head")], "SITRI": [("flames", "head")],
    "BIFRON": [("chain", "haft"), ("flames", "head")], "PAIMON": [("bells", "haft"), ("feathers", "head")], "VASSAGO": [("chain", "haft"), ("eyes", "haft")],
    "BAEL": [("gild", "blade"), ("quillons", "head"), ("eyes", "haft")], "AGARES": [("scales", "haft"), ("waves", "head")], "VALEFOR": [("claws", "head"), ("flames", "head")],
    "BARBATOS": [("thorns", "haft"), ("feathers", "head")], "GUSION": [("gild", "blade"), ("waves", "head"), ("eyes", "haft")], "VEPAR": [("scales", "haft"), ("waves", "head")],
    "SHAX": [("feathers", "head")], "BUER": [("gear", "haft"), ("thorns", "haft")], "ANDREALPHUS": [("eyes", "haft"), ("feathers", "head")],
    "KIMARIS": [("horns", "head"), ("chain", "haft")], "AMDUSIAS": [("gild", "blade"), ("bells", "haft"), ("quillons", "head")], "BELIAL": [("gild", "blade"), ("flames", "head"), ("quillons", "head")],
    "DECARABIA": [("claws", "head"), ("scales", "haft")], "SEERE": [("gild", "blade"), ("feathers", "head")], "DANTALION": [("eyes", "haft"), ("feathers", "head")],
    "ANDROMALIUS": [("eyes", "haft"), ("bolts", "haft")], "GLASYA_LABOLAS": [("claws", "head"), ("chain", "haft")], "HAAGENTI": [("gild", "blade"), ("gear", "haft"), ("horns", "head")],
    "CROCELL": [("frost", "head")], "FURCAS": [("frost", "head"), ("claws", "head")], "BALAM": [("flames", "head"), ("eyes", "haft")],
    "ALLOCES": [("gild", "blade"), ("flames", "head"), ("quillons", "head")], "CAMIO": [("feathers", "head"), ("claws", "head")], "MURMUR": [("bells", "haft"), ("chain", "haft")],
}


def _round_orb(part, center, r, sides=6):
    """A real sphere (the base orb is a six-sided blob): five bands, up to ten sides."""
    prof = [(-r, 0.0), (-r * 0.8, r * 0.6), (-r * 0.4, r * 0.92), (0, r), (r * 0.4, r * 0.92), (r * 0.8, r * 0.6), (r, 0.0)]
    return ml.lathe(part, "y", center, prof, sides=max(8, min(10, sides + 2)), caps=(False, False))


def _round_spike(part, base, direction, length, r, sides=5):
    """A cone with six to eight sides instead of four or five (the weapons are small and held close to the eye)."""
    d = du.unit(direction)
    return ml.loft(part, d, base, [(0, r, r), (length * 0.55, r * 0.55, r * 0.55), (length, 0.0, 0.0)], C(1.0, 7), caps=(False, False))


orb, spike = _round_orb, _round_spike            # the added pieces use the round versions too


def gild(k, tag, ymin, ymax, hy):
    """A trimmed edge for a blade: a gilded rim down both edges, hugging the blade's real width, and a gilded tip. Nothing of the blade changes."""
    import numpy as np
    pts = np.array([v for p in k.m.parts if p.name.startswith("weapon__") and not p.name.startswith("weapon__sty_") for v in p.V])
    ys = [hy + (ymax - 4.0 - hy) * i / 6 for i in range(7)]
    for sgn in (-1, 1):
        path = []
        for y in ys:
            band = pts[(abs(pts[:, 1] - y) < 1.5)]
            hw = float(np.max(sgn * band[:, 0])) if len(band) else 2.0
            path.append((sgn * max(0.6, abs(hw)) * 1.02, y, 0.0))
        sweep_flat(_p(k, f"{tag}_rim_{sgn}", "trim"), curve(path, 6), 1.0, 0.5, pf_ribbon, (1, 0, 0))
    spike(_p(k, f"{tag}_tipcap", "trim", smooth=0), (0, ymax - 4.5, 0), (0, 1.0, 0), 5.0, 1.1, 5)


_REPL = {"S": lambda n: max(8, int(round(n * 0.9))), "orb": _round_orb, "spike": _round_spike}


class _Round:
    """While a weapon builder runs, every Djinn module that imported S / orb / spike gets the rounder version, then gets its own back."""
    def __enter__(self):
        import sys
        self.saved = []
        for nm, mod in list(sys.modules.items()):
            if mod is None or not (nm.startswith("djinn") or nm == "mesh_lib") or mod is sys.modules[__name__]:
                continue
            for a, new in _REPL.items():
                if a in vars(mod) and callable(vars(mod)[a]):
                    self.saved.append((mod, a, vars(mod)[a]))
                    setattr(mod, a, new)
        return self

    def __exit__(self, *e):
        for mod, a, old in self.saved:
            setattr(mod, a, old)


M = dict(quillons=quillons, gild=gild, scales=scales, waves=waves, feathers=feathers, flames=flames, frost=frost, gear=gear, eyes=eyes, bolts=bolts, bells=bells, horns=horns, claws=claws, thorns=thorns, chain=chain)


def chaikin(poly, it=2):
    """Corner cutting of a closed polygon: the straight, blocky outline turns into a curved one."""
    for _ in range(it):
        out = []
        for i, (x0, y0) in enumerate(poly):
            x1, y1 = poly[(i + 1) % len(poly)]
            out += [(0.75 * x0 + 0.25 * x1, 0.75 * y0 + 0.25 * y1), (0.25 * x0 + 0.75 * x1, 0.25 * y0 + 0.75 * y1)]
        poly = out
    return poly


def _drop(k, *names):
    k.m.parts = [p for p in k.m.parts if p.name not in {"weapon__" + n for n in names}]


def rebuild_blocky(k, name):
    """The two weapons whose heads were flat slabs get a curved, bevelled head of the same size and place (the base part is swapped, not left under it)."""
    n = name.upper()
    if n == "HAAGENTI":
        _drop(k, "blade")
        poly = chaikin([(-1.6, 2.8), (7.8, 2.8), (7.8, 30.0), (4.4, 36.0), (-1.6, 28.0)], 2)
        ml.loft(k.part("weapon", "sty_blade", "plate", smooth=60), "z", (0, 0, -0.7), [(0, 0.9, 0.9), (0.3, 1.0, 1.0), (1.1, 1.0, 1.0), (1.4, 0.9, 0.9)], poly, caps=(True, True))
        ml.loft(k.part("weapon", "sty_blade_core", "trim", smooth=60), "z", (0, 0, -0.9), [(0, 0.55, 0.55), (0.3, 0.6, 0.6), (1.5, 0.6, 0.6), (1.8, 0.55, 0.55)], [(x * 0.62 + 2.2, y * 0.8 + 6.0) for x, y in poly], caps=(True, True))
    elif n == "ZEPAR":
        _drop(k, "bit_l", "bit_r")
        P = [(2.0, 32.5), (2.0, 25.5), (5.5, 22.0), (10.5, 19.5), (12.6, 26.0), (12.2, 32.0), (10.0, 38.5), (5.5, 36.0)]
        sm = chaikin(P, 2)
        for sgn, nm in ((1, "l"), (-1, "r")):
            pts = [(sgn * x, y, 0.0) for x, y in sm]
            du.leaf(k.part("weapon", "sty_bit_" + nm, "plate", smooth=60), pts if sgn > 0 else pts[::-1]) if False else __import__("djinn_parts").leaf(k.part("weapon", "sty_bit_" + nm, "plate", smooth=60), pts if sgn > 0 else pts[::-1])


def style(k, name):
    s = dd.scan(k)
    if s is None or name.upper() not in STYLE:
        return
    rebuild_blocky(k, name)
    ymin, ymax, hy, cx, cz, rs, covered = s
    tag = name[:3].lower()
    y0, y1 = ymin + 7.0, max(ymin + 9.0, hy - 6.0)
    ok = [y for y in (y0 + (y1 - y0) * q / 8 for q in range(9)) if covered(y)]
    for i, (m, where) in enumerate(STYLE[name.upper()]):
        t = f"{tag}{i}"
        f = M[m]
        if where == "haft" and (len(ok) < 6 or y1 - y0 < 12.0):          # no real haft (a dagger pair, a fan, a short blade): the piece would float
            continue
        if m == "gild":
            f(k, t, ymin, ymax, hy)
        elif where == "head":
            f(k, t, hy, rs)
        elif m in ("scales", "bolts", "thorns"):
            f(k, t, y0 + 2 * i, y1, rs)
        elif m == "eyes":
            f(k, t, [y0 + (y1 - y0) * q for q in (0.2, 0.55, 0.9)], rs)
        else:
            f(k, t, y0 + (y1 - y0) * (0.45 + 0.25 * i), rs)


def wrap(fn, name):
    def run(k):
        if ON:
            with _Round():
                fn(k)
                style(k, name)
        else:
            fn(k)
    run.__wrapped__ = fn
    run.__name__ = getattr(fn, "__name__", "weapon") + "_styled"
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

"""Djinn weapons, modelled and baked in Blender with the forged metals of the Djinn armour (armour_kit.py): solid blades with a real cutting edge, turned hafts, bound grips.

Weapon space: y from butt to tip, -x the side that cuts (in the hand -x points away from the bearer, so a swing leads with it), z the flat side. 1 unit is about one pixel of the player.
A weapon keeps the length and the `place` line of the mesh it replaces and states its own grip point."""
import math
import os
import sys

import bpy
import numpy as np
from mathutils import Vector

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import armour_kit as A
import bl_lib as B

MESHES = os.path.join(B.ROOT, "src/main/resources/assets/anime_multiverse/weapon_meshes")
BUDGET = 1500


RUNES = [(((-1, -1), (-1, 1)), ((-1, 1), (1, 0))), (((0, -1), (0, 1)), ((-1, 0), (1, .6))), (((-1, -1), (1, 1)), ((1, -1), (.2, 0))), (((1, -1), (1, 1)), ((1, 0), (-1, 1))), (((-1, 0), (0, 1)), ((0, 1), (1, 0)), ((0, -1), (0, 1))), (((-1, -1), (0, 0)), ((0, 0), (-1, 1)), ((1, -1), (1, 1)))]


def GROOVE():
    return bpy.data.materials.get("groove") or B.mat("groove", B.rgb(26, 26, 34), .3, .7)


def curve(pts, n, raw=False):
    """n + 1 points along the control points (smooth, or straight lines between them when raw), evenly spaced by length."""
    P = [Vector((p[0], p[1], p[2] if len(p) > 2 else 0)) for p in pts]
    if not raw: P = B.smooth_path([tuple(p) for p in P], 12)
    s = np.concatenate([[0], np.cumsum([(b - a).length for a, b in zip(P, P[1:])])])
    return [Vector([float(np.interp(t, s, [p[c] for p in P])) for c in range(3)]) for t in np.linspace(0, s[-1], n + 1)]


def tidy(path, orbits=()):
    """Drops the slivers at a blade's point (no area, so no normal) and gives a corner without a normal its face's one.
    orbits: {part: (at, axis, degrees a tick)}, parts that turn in the game (WeaponRenderer's `orbit` groups: layer 3 and up, their glow is drawn with them)."""
    lines = open(path).read().rstrip("\n").split("\n"); names, runs = {}, []
    for l in lines:
        if l.startswith("# part "): n, i, c = l.split()[2:]; names.update({k: n for k in range(int(i), int(i) + int(c))})
    out, qi, kept = [], -1, 0
    for l in lines:
        if l.startswith("# part "): continue
        v = l.split()
        if v and v[0] == "qn":
            qi += 1; name = names.get(qi, "")
            q = [[float(x) for x in v[2 + k * 8:10 + k * 8]] for k in range(4)]; a, b = ([q[i][k] - q[j][k] for k in range(3)] for i, j in ((2, 0), (3, 1)))
            n = (a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]); m = math.hypot(*n)
            if m < 2e-3: continue
            if name in orbits:
                if v[1] == "2": continue
                v[1] = str(3 + list(orbits).index(name)); l = " ".join(v)
            if any(math.hypot(*c[5:]) < .98 for c in q):
                l = "qn %s " % v[1] + "  ".join(" ".join(v[2 + k * 8:7 + k * 8] + (v[7 + k * 8:10 + k * 8] if math.hypot(*c[5:]) >= .98 else ["%.4f" % (x / m) for x in n])) for k, c in enumerate(q))
            if not runs or runs[-1][0] != name: runs.append([name, kept, 0])
            runs[-1][2] += 1; kept += 1
        out.append(l)
    at = next(i for i, l in enumerate(out) if l.startswith("qn ")); out[at:at] = ["orbit %d %g %g %g %g %g %g %g 0 1" % (3 + i, *o[0], *o[1], o[2]) for i, o in enumerate(orbits.values() if orbits else ())]
    open(path, "w", newline="\n").write("\n".join(out + ["# part %s %d %d" % tuple(r) for r in runs if r[0]]) + "\n")


# How long each weapon looks in the hand, in blocks (a player stands 1.9 tall). Owner, 2026-12-28: "their weapons being ginormous". Only the look: damage and reach live in DjinnWeaponRules.
LEN = dict(baal=1.75, amon=1.95, vinea=1.6, focalor=1.9, zagan=2.1, zepar=1.6, paimon=2.1, valefor=1.25, vepar=1.6, agares=1.9, crocell=1.75, vassago=1.95, furfur=1.4, barbatos=2.2, gusion=1.7, dantalion=1.7, alloces=1.9,
           glasya_labolas=2.1, belial=2.0, marchosias=1.1, sitri=1.9, bifron=2.0, bael=1.9, shax=1.4, buer=1.8, andrealphus=2.1, kimaris=2.1, amdusias=1.7, decarabia=1.4, seere=1.8, andromalius=2.0, haagenti=1.6, furcas=2.0, balam=2.0, camio=1.8, murmur=1.6)


def fit(did, lo, hi): s = LEN[did] / ((hi - lo) * .85); return [.5 - (hi - lo) * s / math.sqrt(8)] * 2 + [45.0, s, lo]      # .85: the third person scale of the item models


class Weapon(A.Kit):
    def __init__(self, samples=10):
        A.start(samples); super().__init__(); self.at = 0; self.name = "body"; self.orbits = {}

    def part(self, name): self.name = name

    def orbit(self, name, at, axis, speed):
        """Everything drawn from here to the next part() turns about axis through at, speed degrees a tick."""
        n = math.hypot(*axis); self.name = name; self.orbits[name] = (at, [c / n for c in axis], speed)

    def mote(self, at, r, mat, long=1.6):
        """A small eight-sided light."""
        x, y, z = at; self.turned([(.02, y - r * long), (r, y), (.02, y + r * long)], mat, 4, x, z, flat=True)

    def ring(self, y, r, wide, mat, n=20, th=.18):
        """A flat hoop lying round the haft."""
        self.solid([[Vector((q * math.cos(a / n * 6.28319), y + h, q * math.sin(a / n * 6.28319))) for q, h in ((r, -th), (r + wide, -th), (r + wide, th), (r, th))] for a in range(n + 1)], [mat], lambda k: 0, caps=(False, False))

    def solid(self, rings, mats, face_mat, caps=(True, True), detail=False, flat=False):
        """Skins rings of points; face_mat(k) picks the material (an index into mats) of the k-th side."""
        n = len(rings[0]); v = [p for r in rings for p in r]; f, mi, pat = [], [], []
        run = np.concatenate([[0], np.cumsum([(b[0] - a[0]).length for a, b in zip(rings, rings[1:])])])
        for i, r in enumerate(rings):
            for k in range(n): pat.append((run[i], (r[k] - r[0]).length * .5))
        for i in range(len(rings) - 1):
            for k in range(n):
                a, b = i * n + k, i * n + (k + 1) % n; f.append((a, b, b + n, a + n)); mi.append(face_mat(k))
        if caps[0]: f.append(tuple(range(n - 1, -1, -1))); mi.append(0)
        if caps[1]: o = (len(rings) - 1) * n; f.append(tuple(range(o, o + n))); mi.append(0)
        o = self._put(self.name, v, f, mats[0], pat, detail); me = o.data
        if sum(me.vertices[p.vertices[0]].co.dot(me.vertices[p.vertices[i]].co.cross(me.vertices[p.vertices[i + 1]].co)) for p in me.polygons for i in range(1, len(p.vertices) - 1)) < 0: me.flip_normals()   # outward, by the volume
        for m in mats[1:]: o.data.materials.append(m)
        for p, m in zip(o.data.polygons, mi): p.material_index = m; p.use_smooth = not flat
        return o

    def blade(self, E, K, th, body, edge, double=False, bev=.32, n=12, raw=False, z=0.0, tip=.14, spine=.75, core=None, back=None, turn=None):
        """A blade between its cutting edge E and its back K (control points, root to point; both end in the same point). double: K cuts too.
        core = (material, f0, f1, u0, u1, style): light let into both faces, between the shares f of the width and u of the length ("line", "runes", "vein" or "bolt"); back: another metal for the back."""
        e, k = curve(E, n, raw), curve(K, n, raw); rings = []
        for i, (a, b) in enumerate(zip(e, k)):
            u = i / n; w = (b - a).length; t = min(th * min(1, ((1 - u) / tip) ** .7 if u > 1 - tip else 1), w * .42) + .02
            at = lambda f, dz: a.lerp(b, f) + Vector((0, 0, z + dz))
            rings.append([at(0, 0), at(bev, t), at(1 - bev, t), at(1, 0), at(1 - bev, -t), at(bev, -t)] if double else [at(0, 0), at(bev, t), at(1, t * spine), at(1, -t * spine), at(bev, -t)])
        side = (lambda q: 0 if q in (1, 4) else 1) if double else (lambda q: 1 if q in (0, 4) else 2 if q == 2 and back else 0)
        ob = self.solid(rings, [body, edge] + ([back] if back else []), side)
        def on(u, f, s, lift=.1):                                                 # a point on one face of the blade
            u = min(.9999, max(0, u)); j = int(u * n); q = u * n - j; a, b = e[j].lerp(e[j + 1], q), k[j].lerp(k[j + 1], q); w = (b - a).length
            t = min(th * min(1, ((1 - u) / tip) ** .7 if u > 1 - tip else 1), w * .42)
            g = f / bev if f < bev else ((1 - f) / bev if double and f > 1 - bev else 1 if double else 1 - (1 - spine) * (f - bev) / (1 - bev))
            return a.lerp(b, f) + Vector((0, 0, z + s * (t * g + lift)))
        if n > 5:                                                                 # the grind line, cut a hair deep where the edge begins
            for s in (1, -1):
                for f in ((bev + .03, 1 - bev - .03) if double else (bev + .03,)): self.tube("grind", [on(i / 24, f, s, .02) for i in range(1, 23)], .13, GROOVE(), 4, True, sub=1, cap=False)
        if core:
            m, f0, f1, u0, u1 = core[:5]; style = core[5] if len(core) > 5 else "line"; L = sum((b - a).length for a, b in zip(e, e[1:])) * (u1 - u0); mid, h = (f0 + f1) / 2, (f1 - f0) / 2
            for s in (1, -1):
                def strip(us, lo, hi):
                    v = [p for u in us for p in (on(u, lo(u), s), on(u, hi(u), s))]
                    self._put("core", v, [(2 * i, 2 * i + 1, 2 * i + 3, 2 * i + 2)[::s] for i in range(len(us) - 1)], m, None, True)
                U = lambda c: [u0 + (u1 - u0) * i / c for i in range(c + 1)]; T = lambda u: (u - u0) / (u1 - u0); ends = lambda u: max(.02, math.sin(math.pi * min(1, max(0, T(u)))) ** .4)
                if style == "line": strip(U(24), lambda u: mid - h * .6 * ends(u), lambda u: mid + h * .6 * ends(u))
                elif style == "bolt":
                    c = max(5, int(L / 3)); zz = lambda u: mid + h * (1.5 if int(round(T(u) * c)) % 2 else -1.5) * .8; strip(U(c), lambda u: zz(u) - h * .55 * ends(u), lambda u: zz(u) + h * .55 * ends(u))
                elif style == "vein":
                    c = 40; wv = lambda u: mid + h * .9 * math.sin(T(u) * L * .55) ; strip(U(c), lambda u: wv(u) - h * (.3 + .35 * abs(math.sin(T(u) * L * .9))) * ends(u), lambda u: wv(u) + h * (.3 + .35 * abs(math.sin(T(u) * L * .9))) * ends(u))
                    for i in range(1, int(L / 3)):
                        ub = u0 + (u1 - u0) * i / int(L / 3); d = 1 if i % 2 else -1; du = 1.6 / L * (u1 - u0); strip([ub, ub + du * .6, ub + du], lambda u: wv(ub) + d * h * 2.4 * (u - ub) / du - h * .16, lambda u: wv(ub) + d * h * 2.4 * (u - ub) / du + h * .16)
                else:                                                             # runes: small angular signs in a row
                    c = max(3, int(L / 2.6)); cell = (u1 - u0) / c
                    for i in range(c):
                        q = u0 + cell * (i + .5); a = cell * .34
                        for (x0, y0), (x1, y1) in RUNES[(i * 5 + len(self.pieces) + int(L)) % len(RUNES)]:
                            self.tube("rune", [on(q + a * y0, mid + h * x0, s, .05), on(q + a * y1, mid + h * x1, s, .05)], .2, m, 4, True, sub=1)
        return ob

    def turned(self, prof, mat, sides=8, x=0.0, z=0.0, squash=1.0, detail=False, flat=False):
        """A turned piece from (radius, y) pairs: hafts, collars, pommels."""
        rings = [[Vector((x + r * math.cos(6.28319 * (k + .5) / sides), y, z + r * squash * math.sin(6.28319 * (k + .5) / sides))) for k in range(sides)] for r, y in prof]
        o = self.solid(rings, [mat], lambda q: 0, detail=detail, flat=flat)
        for l in o.data.loops:
            q = l.vertex_index; o.data.uv_layers["pat"].data[l.index].uv = (q % sides / sides * 6.28 * prof[0][0], (prof[q // sides][1] - prof[0][1]) % 9)
        return o

    def collar(self, y, h, r, mat, sides=8, x=0.0, squash=1.0):
        self.turned([(r * .86, y), (r, y + h * .25), (r, y + h * .75), (r * .86, y + h)], mat, sides, x, squash=squash)

    def grip(self, y0, y1, r, leather, cord, turns=6, sides=8, squash=.85, cross=True):
        turns = max(3, round((y1 - y0) / 2.1))
        """The bound part the hand holds: a core with a raised winding (baked)."""
        self.turned([(r, y0), (r * 1.06, (y0 + y1) / 2), (r, y1)], leather, sides, squash=squash)
        for s in ((1, -1) if cross else (1,)):
            m = turns * 10
            self.tube("cord", [((r * 1.04) * math.cos(s * i / 10 * 6.28319), y0 + (y1 - y0) * i / m, r * 1.04 * squash * math.sin(s * i / 10 * 6.28319)) for i in range(m + 1)], r * .24, cord, 5, True, sub=1, cap=False)

    def spin(self, y0, y1, r, wire, mat, turns, sides=6, phase=0.0, detail=False, step=8, x=0.0, taper=None):
        """Something that climbs round the haft: a vine, a serpent, a cord."""
        m = int(turns * step); self.tube("spin", [(x + r * math.cos(phase + i / step * 6.28319), y0 + (y1 - y0) * i / m, r * math.sin(phase + i / step * 6.28319)) for i in range(m + 1)],
                                         [wire * (taper(i / m) if taper else 1) for i in range(m + 1)], mat, sides, detail, sub=1)

    def leaf(self, base, tip, w, th, mat, rib=None, bow=0.0, n=5, z=0.0, face=0.0):
        """A feather, leaf or petal between two points; face turns it about its own length (degrees)."""
        a, b = Vector((*base, z) if len(base) < 3 else base), Vector((*tip, z) if len(tip) < 3 else tip); d = (b - a).normalized()
        s = d.cross(Vector((0, 0, 1))); s = s.normalized() if s.length > 1e-3 else Vector((1, 0, 0)); q = s.cross(d)
        c, k = math.cos(math.radians(face)), math.sin(math.radians(face)); s, q = s * c + q * k, q * c - s * k
        rings, rb = [], []
        for i in range(n + 1):
            u = i / n; m = a.lerp(b, u) + (s * math.sin(math.pi * u) * bow); h = w * (math.sin(math.pi * min(1, u * .82 + .12)) ** .8 if u < 1 else .02); t = th * (1 - u * .8)
            rings.append([m - s * h, m + q * t, m + s * h, m - q * t]); rb.append((m, t))
        self.solid(rings, [mat], lambda _k: 0)
        if rib:
            for g in (1, -1): self.tube("rib", [m + q * g * (t + .03) for m, t in rb], [w * .16 * (1 - i / n * .8) for i in range(n + 1)], rib, 4, True, sub=1)

    @staticmethod
    def old_length(path):
        ys = [float(v[3 + k * n]) for v in (l.split() for l in open(path)) if v and v[0] in ("q", "qn") for n in ((len(v) - 2) // 4 if v[0] == "qn" else 5,) for k in range(4)]
        return max(ys) - min(ys)

    def done(self, did, out, grip, glow=("FFFFFF", .1, .7, 1.0), skin=512, bake=1024, weights=None):
        """Bakes the skin and writes djinn_weapon_<id>.txt, .png and _glow.png, exactly as long as the mesh it replaces."""
        idn = "djinn_weapon_" + did; old = os.path.join(MESHES.replace("src/main", "src/classic"), "classic_relic", idn + ".txt"); old = old if os.path.exists(old) else os.path.join(MESHES, idn + ".txt")
        place = next([float(c) for c in ln.split()[1:]] for ln in open(old) if ln.startswith("place "))
        mesh, atlas, _ = B.finish(idn, skin=skin, bake=bake, write=False, budget=99999, cage=.35, smooth=24, uv_weights=weights, glow=glow, glow_samples=1)
        lo, hi = mesh.bbox()                                                     # a new length: the same scale, laid in the middle of the item's cube again
        if did in LEN: place = fit(did, lo[1], hi[1])
        elif abs(hi[1] - lo[1] - self.old_length(old)) > 2.5: place[4] = lo[1]; place[0] = place[1] = .5 - (hi[1] - lo[1]) * place[3] / math.sqrt(8)
        else: d = lo[1] - place[4]; place = [place[0] + d * place[3] / math.sqrt(2), place[1] + d * place[3] / math.sqrt(2), place[2], place[3], lo[1]]      # the same spot, named by the mesh's own lowest point
        mesh.place(*place); os.makedirs(out, exist_ok=True); f = os.path.join(out, idn + ".txt")
        mesh.write_txt(f, atlas, normals="vertex", comment="modelled and baked in Blender (tools/blender/djinn/weapons_all.py)")
        tidy(f, self.orbits)
        lines = [ln for ln in open(f).read().split("\n") if not ln.startswith(("grip ", "gripxyz "))]
        lines.insert(2, "gripxyz %.3f %.3f %.3f" % tuple(grip)); open(f, "w", newline="\n").write("\n".join(lines))
        from PIL import Image
        a = atlas.img.copy(); lit = atlas.glow[..., 3:4] > 60; al = a[..., 3:4].copy(); a[..., :3] = np.where(lit, a[..., :3], A.grade(a[..., :3].astype(np.float32))); a[..., 3:4] = al
        for img, n in ((a, ""), (atlas.glow, "_glow")): Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(out, idn + n + ".png"), optimize=True)
        q = sum(ln.startswith("qn ") for ln in lines); lo, hi = mesh.bbox()
        print("%-15s %5d quads  x %.1f..%.1f  y %.1f..%.1f  z %.1f..%.1f %s" % (did, q, lo[0], hi[0], lo[1], hi[1], lo[2], hi[2], "TOO MANY" if q > BUDGET else ""), flush=True)

"""Shared weapon generator in the style of the remade Void Origin katana. PREVIEW: writes only into --out.

One primitive does most of the work: `blade`, a bevelled, pixel-painted strip along any 2D path (sword, spear head, axe bit, scythe, bow limb, ribbon).
Units: 1 = 1 skin pixel. y runs butt -> tip, -x is the cutting edge (the mod's convention). The result is fitted onto the OLD mesh of the same id:
same length, same `place` line, same grip point, so the item sits in the hand where it did.
"""
import math, os, sys
import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
# shortcut: the atlas / prism / plate code still lives with the three katanas; move it here when the generator is accepted.
sys.path.insert(0, os.path.join(ROOT, "docs/owner/art/follower_rework/weapons/katanas/tools"))
sys.dont_write_bytecode = True
from build_katanas import Sword, rgb, mix, sprite, glow_of, is_, AT  # noqa: E402


def smooth(pts, step=1.0):
    """Catmull-Rom through the control points, resampled about every `step` pixels."""
    p = [np.array(v, float) for v in pts]
    p = [2 * p[0] - p[1]] + p + [2 * p[-1] - p[-2]]
    out = []
    for a, b, c, d in zip(p, p[1:], p[2:], p[3:]):
        n = max(1, int(np.linalg.norm(c - b) / step))
        for i in range(n):
            t = i / n
            out.append(0.5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t ** 3))
    out.append(p[-2])
    return np.array(out)


class Weapon(Sword):
    def __init__(self, seed=1):
        super().__init__({"seed": seed})

    # ---------------------------------------------------------------- the one primitive
    def blade(self, path, wa, wb=None, th=1.3, pal=None, edge="a", hamon=2.0, glow=None, seg=14, z=0.0, aura=None, lore=None, motes=0, mote=None, part="blade"):
        """path: control points (x, y). wa / wb(u): width to the edge side (-x on an upward path) and to the back, u = 0..1 along the path.
        edge: "a", "ab" (double edged) or "" (no temper line). pal: dark, body, light, edge."""
        wb = wb or wa
        c = smooth(path)
        t = np.gradient(c, axis=0); t /= np.linalg.norm(t, axis=1)[:, None]
        nrm = np.stack([-t[:, 1], t[:, 0]], 1)                          # side a
        s = np.r_[0, np.cumsum(np.linalg.norm(np.diff(c, axis=0), axis=1))]
        total = s[-1]; n = min(AT - 2, max(2, int(round(total))))
        rows = max(3, int(round(max(wa(i / 40) + wb(i / 40) for i in range(41)))))
        a, g = np.zeros((rows, n, 4)), np.zeros((rows, n, 4)); a[..., 3] = 255
        dark, body, light, lip = [rgb(pal[k]) for k in ("dark", "body", "light", "edge")]
        R = self.rnd
        for col in range(n):
            u = (col + .5) / n; A, B = wa(u), wb(u); W = max(A + B, 1e-6)
            hh = hamon + .8 * math.sin(col * .31) + .4 * math.sin(col * .83 + 1) if hamon else 0
            for r in range(rows):
                d = (r + .5) / rows * W                                  # distance from side a
                ea = d if "a" in edge else 99
                eb = W - d if "b" in edge else 99
                e = min(ea, eb)
                if e < 1: v, ga = lip, 200
                elif e < hh: v, ga = mix(lip, light, .55), 70
                elif hamon and e < hh + 1.1: v, ga = light, 230
                else:
                    near_back = "b" not in edge and d > A
                    v = mix(body, dark, .75 if near_back else .12)
                    if abs(d - A) < .5: v = light                         # the ridge
                    if (col * 7 + r * 13 + col // 5 * 3) % 6 == 0: v = mix(v, dark, .4)
                    if d < 1 or d > W - 1: v = mix(dark, body, .25)
                    ga = 0
                a[r, col, :3] = v
                if glow and ga: g[r, col] = [*rgb(glow), ga]
        if lore: lore(a, g, R)
        at = self.alloc(a, g if glow else None)
        idx = [int(round(i)) for i in np.linspace(0, len(c) - 1, seg + 1)]
        P = lambda i, off, dz: np.array((*(c[i] + nrm[i] * off), z + dz))
        U = lambda i, f: (at[0] + min(n - .02, max(.02, s[i] / total * n)), at[1] + min(rows - .02, max(.02, f * rows)))
        for i, j in zip(idx, idx[1:]):
            A0, A1, B0, B1 = wa(s[i] / total), wa(s[j] / total), wb(s[i] / total), wb(s[j] / total)
            k0, k1 = min(1, (A0 + B0) / 3), min(1, (A1 + B1) / 3)          # the point closes in thickness too
            f0, f1 = A0 / max(A0 + B0, 1e-6), A1 / max(A1 + B1, 1e-6)
            for face in (1, -1):
                for off0, off1, fa, fb, d0, d1 in ((A0, A1, 0.0, None, 0, 0), (-B0, -B1, 1.0, None, 0, 0)):
                    q = [P(i, off0, 0), P(j, off1, 0), P(j, 0, face * th * k1), P(i, 0, face * th * k0)]
                    uv = [U(i, fa), U(j, fa), U(j, f1), U(i, f0)]
                    out = np.array((*(nrm[i] * (1 if off0 > 0 else -1) * .4), face))
                    self.quad(part, q, uv, out, 0, (part, face, off0 > 0))
                    if glow: self.quad(part + "_glow", [p + (0, 0, face * .05) for p in q], uv, out, 2, ("g" + part, face, off0 > 0))
        if aura: self.aura_on(c, nrm, s, wa, wb, edge, glow, aura, z)
        if motes: self.motes_on(c, nrm, s, wa, wb, motes, mote)

    def aura_on(self, c, nrm, s, wa, wb, edge, glow, colour, z, h=7):
        n = min(AT - 2, max(2, int(s[-1])))
        a, g = np.zeros((h, n, 4)), np.zeros((h, n, 4)); col, core = rgb(colour), rgb(glow)
        for x in range(n):
            fade = min(1, x / 8, (n - x) / 8)
            top = 3.6 + 2.2 * math.sin(x * .19) + 1.6 * (x % 11 < 3)
            for r in range(h):
                if r < top:
                    k = 1 - r / top
                    g[r, x] = [*mix(col, core, k * 1.2 - .35), round((24 + 110 * k ** 1.6) * fade)]
        at = self.alloc(a, g)
        idx = [int(round(i)) for i in np.linspace(0, len(c) - 1, 12)]
        for side in [1] * ("a" in edge) + [-1] * ("b" in edge) or [1]:
            for i, j in zip(idx, idx[1:]):
                p, uv = [], []
                for k, o in ((i, 0), (j, 0), (j, 1), (i, 1)):
                    w = (wa if side > 0 else wb)(s[k] / s[-1])
                    p.append(np.array((*(c[k] + nrm[k] * side * (w + 5.5 * o)), z)))
                    uv.append((at[0] + min(n - .02, max(.02, s[k] / s[-1] * n)), at[1] + .02 + (h - .04) * o))
                for o in (1, -1): self.quad("aura", p, uv, (0, 0, o), 2)

    def motes_on(self, c, nrm, s, wa, wb, count, img=None):
        img = img if img is not None else sprite([".c.", "cWc", ".c."], {"c": "8A9BB8", "W": "FFFFFF"})
        at = self.alloc(np.zeros_like(img), img); h, w = img.shape[:2]; R = self.rnd
        for i in range(count):
            k = int((i + .2 + R.random() * .6) / count * (len(c) - 1))
            sd = 1 if i % 2 == 0 else -1
            off = (wa if sd > 0 else wb)(s[k] / s[-1]) + 4 + 4 * R.random()
            m = np.array((*(c[k] + nrm[k] * sd * off), (R.random() - .5) * 6))
            sz = (.7 + .5 * R.random()) * getattr(self, "mote_scale", 1.0)
            for ax in (np.array((1, 0, 0)), np.array((0, 0, 1))):
                p = [m + ax * w / 2 * sz * sx + np.array((0, h / 2 * sz * sy, 0)) for sx, sy in ((-1, 1), (1, 1), (1, -1), (-1, -1))]
                for o in (1, -1): self.quad("motes", p, self.rect(at, w, h), np.cross(ax, (0, 1, 0)) * o, 2)

    # ---------------------------------------------------------------- hilts, poles, fittings
    def grain(self, h, w, base, hi, lo, step=5):
        a = np.zeros((h, w, 4)); a[..., 3] = 255
        for y in range(h):
            for x in range(w):
                v = rgb(base)
                if (x * 3 + y // 4) % 5 == 0: v = rgb(lo)
                if x == 1 or (y + x * 2) % (step * 4) == 0: v = rgb(hi)
                a[y, x, :3] = v
        return a

    def pole(self, y0, y1, w, base, hi, lo, part="pole", x=0.0, x1=None):
        h = max(1, int(y1 - y0))
        self.prism(part, y0, y1, w, w, w * .28, self.grain(h, max(2, int(w)), base, hi, lo), self.grain(4, max(2, int(w)), base, hi, lo), cx=x, cx1=x if x1 is None else x1)

    def band(self, y, h, w, metal, part="band", d=None, x=0.0):
        d = d or w
        self.prism(part, y, y + h, w, d, min(w, d) * .2, self.metal(max(1, int(h)), int(w) + 1, *metal), self.metal(max(2, int(d)), int(w) + 1, *metal), cx=x)

    def gem(self, y, w, col, hi, x=0.0, part="gem", glow=True):
        """A faceted octagonal ball in three slices, lit by its own glow."""
        h = w / 3; tex = self.metal(max(1, int(h)), int(w) + 1, col, hi, col)
        for k, (a, b) in enumerate(((.55, 1), (1, 1), (1, .55))):
            self.prism(part, y + (k - 1.5) * h, y + (k - .5) * h, w * a, w * a, w * a * .25, tex, tex, w1=w * b, d1=w * b, cx=x)
        if glow:
            g = np.zeros((9, 9, 4))
            for j in range(9):
                for i in range(9):
                    r = math.hypot(i - 4, j - 4)
                    if r < 4.6: g[j, i] = [*rgb(col), round(95 * (1 - r / 4.6))]
            at = self.alloc(np.zeros((9, 9, 4)), g); R = w * .85
            for ax in (np.array((1, 0, 0)), np.array((0, 0, 1))):
                p = [np.array((x, y, 0)) + ax * R * sx + np.array((0, R * sy, 0)) for sx, sy in ((-1, 1), (1, 1), (1, -1), (-1, -1))]
                for o in (1, -1): self.quad("halo", p, self.rect(at, 9, 9), np.cross(ax, (0, 1, 0)) * o, 2)

    def orb(self, y, r, col, hi, lo, x=0.0, part="orb"):
        """A round ball of octagonal slices, lit from the top with a soft mottled face."""
        n = 10
        for k in range(n):
            a, b = -math.pi / 2 + math.pi * k / n, -math.pi / 2 + math.pi * (k + 1) / n
            wa, wb = max(1.2, 2 * r * math.cos(a)), max(1.2, 2 * r * math.cos(b))
            t = (k + .5) / n                                              # soft at the bottom, bright on top, a few craters
            v = mix(rgb(lo), rgb(col), t * 2) if t < .5 else mix(rgb(col), rgb(hi), t * 2 - 1)
            tex = np.zeros((3, 12, 4)); tex[..., :3] = v; tex[..., 3] = 255
            if k % 3 == 1: tex[1, (k * 5) % 9:(k * 5) % 9 + 3, :3] = mix(v, rgb(lo), .45)
            gl = tex.copy(); gl[..., 3] = 90                              # the moon gives its own light
            start = len(self.q)
            at = (self.x, self.y)
            self.prism(part, y + r * math.sin(a), y + r * math.sin(b), wa, wa, wa * .29, tex, tex, w1=wb, d1=wb, cx=x)
            ww = self.glow
            for q in self.q[start:]:
                u = np.array(q[4]); x0, y0 = int(u[:, 0].min()), int(u[:, 1].min()); x1, y1 = int(math.ceil(u[:, 0].max())), int(math.ceil(u[:, 1].max()))
                ww[y0:y1, x0:x1] = [*v, 90]
            self.q += [(part + "_glow", 2, None, q[3], q[4]) for q in self.q[start:]]

    def grip(self, y0, y1, w, same, ito):
        """Ray skin under two crossing cords (the katana's tsuka, any length)."""
        H = y1 - y0; d = w * .72
        t = np.zeros((max(1, int(H)), 9, 4)); t[..., 3] = 255
        for y in range(t.shape[0]):
            for x in range(9):
                t[y, x, :3] = rgb(same[0] if (x + y) % 2 == 0 else same[1])
        self.prism("grip", y0, y1, w - .8, d - .8, .8, t, t[:5] if len(t) >= 5 else t)
        r = np.zeros((3, 11, 4)); r[..., 3] = 255
        for x in range(11):
            r[0, x, :3], r[1, x, :3], r[2, x, :3] = rgb(ito[2]), rgb(ito[1] if x % 3 else ito[0]), rgb(ito[0])
        R3 = self.rect(self.alloc(r), 11, 3)
        n = max(3, int(H / 6)); p = H / n; h = p * .55; bx, bz = w / 2 - .3, d / 2 - .3
        for i in range(n):
            for s in (1, -1):
                for k, dirn in enumerate((1, -1)):
                    lift = .75 if (i + k) % 2 else .5
                    ya, yb = y0 + p * i, y0 + p * (i + 1)
                    lo0, lo1 = max(y0, ya - h / 2), min(y1, yb - h / 2)
                    hi0, hi1 = max(y0, ya + h / 2), min(y1, yb + h / 2)
                    x0, x1 = -bx * dirn, bx * dirn
                    self.quad("ito", [(x0, hi0, s * (bz + lift)), (x1, hi1, s * (bz + lift)), (x1, lo1, s * (bz + lift)), (x0, lo0, s * (bz + lift))], R3, (0, 0, s))
        for i in range(n + 1):
            y = y0 + p * i; a, b = max(y0, y - h / 2), min(y1, y + h / 2)
            for s in (1, -1):
                x = s * (bx + .6)
                self.quad("ito", [(x, b, -bz), (x, b, bz), (x, a, bz), (x, a, -bz)], R3, (s, 0, 0))


# ---------------------------------------------------------------- fitting and export
def export(w, idn, out, old, grip, grip_px, L, pulse="0.12 0.45 1.0", length=None):
    """old = view.load(old mesh); grip = its grip point (mesh units). The new weapon takes the old length, `place` and grip point."""
    ly, P, _, _ = old["quads"]
    body = P[ly == 0].reshape(-1, 3)
    f = (length or body[:, 1].max() - body[:, 1].min()) / L              # length: ignore an old tassel that made the old box longer
    shift = np.array((grip[0], grip[1] - grip_px * f, grip[2]))
    os.makedirs(out, exist_ok=True)
    w.glow[w.glow[..., 3] == 0] = 0
    for nm, arr in (("", w.skin), ("_glow", w.glow)):
        Image.fromarray(np.clip(arr, 0, 255).round().astype(np.uint8), "RGBA").save(os.path.join(out, idn + nm + ".png"), optimize=True)
    lines = ["# PREVIEW, not in the mod: tools/weaponkit", "place %.5f %.5f %.3f %.6f %.3f" % tuple(old["place"]), "gripxyz %.3f %.3f %.3f" % tuple(grip),
             "orient manual", "glow FFFFFF " + pulse]
    for part, layer, strip, p, uv in w.q:
        V = [np.array(v) * f + shift for v in p]
        n = np.cross(V[1] - V[0], V[2] - V[0]) + np.cross(V[2] - V[0], V[3] - V[0]); n /= max(np.linalg.norm(n), 1e-9)
        o = ["q", str(layer)] + ["%.3f %.3f %.3f %.3f %.3f" % (*v, u[0] / 2, u[1] / 2) for v, u in zip(V, uv)] + ["%.4f %.4f %.4f" % tuple(n)]
        lines.append(" ".join(o))
    open(os.path.join(out, idn + ".txt"), "w").write("\n".join(lines) + "\n")
    assert len(w.q) <= 1500, "%s over the quad budget: %d" % (idn, len(w.q))
    return len(w.q), int(w.y + w.row)

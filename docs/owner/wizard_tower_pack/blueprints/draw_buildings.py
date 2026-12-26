"""The cameras for make_buildings.py draw. Only pictures, nothing of the build is decided here."""
import make_buildings as B


def main(jar, out, only):
    if "fast" in only:                                                           # small and rough, to try a camera
        only = [o for o in only if o != "fast"]; full = B.render; B.render = lambda *a, **k: full(*a, **{**k, "size": (640, 360), "ss": 1})
    want = lambda n: not only or n in only
    if any(want(n) for n in ("tower_far", "tower_gate", "tower_cut", "tower_shaft", "tower_hall", "tower_star", "tower_wizard", "tower_window", "tower_secret")):
        s = B.tower()
        W = B.world(s, 60, 3, [], 0, road=96, view=((-62, 148, 34), (-34, 110, 30)))
        if want("tower_far"): B.render(W, jar, out + "/tower_far.png", (-62, 27, 150), (10, 60, 0), 60, sun=(-.62, .55, .60), warm=True)
        if want("tower_gate"): B.render(W, jar, out + "/tower_gate.png", (-1, 4.5, 90), (0, 30, 30), 64, sun=(-.62, .62, .50), warm=True)
        if want("tower_cut"): B.render(W, jar, out + "/tower_cut.png", (26, 74, 178), (0, 64, 0), 47, sun=(-.3, .8, .5), cut=lambda w: (w.Z[:, None, :] > 0) & (w.Z[:, None, :] < 90) & (B.np.abs(w.X[:, None, :]) < 57) & (B.np.arange(w.a.shape[1])[None, :, None] + w.o[1] > -3), fill=.55)
        if want("tower_shaft"): B.render(W, jar, out + "/tower_shaft.png", (-7, 8, 17), (2, 34, -10), 78, fill=.3)
        if want("tower_hall"): B.render(W, jar, out + "/tower_hall.png", (0, 11, 19), (0, 17, -20), 72, fill=.4)
        if want("tower_star"): B.render(W, jar, out + "/tower_star.png", (0, 97.5, 21), (0, 107, -20), 80, fill=.5)
        if want("tower_wizard"): B.render(W, jar, out + "/tower_wizard.png", (0, 9.2, 12), (0, 11.5, -20), 66, fill=.4)
        if want("tower_window"): B.render(W, jar, out + "/tower_window.png", (-14, 47, 58), (4, 41, 0), 48, sun=(-.62, .62, .50), warm=True)
        if want("tower_secret"): B.render(W, jar, out + "/tower_secret.png", (2.5, 97.2, -23.4), (-.6, 95.8, -28), 80, fill=.5)
    if any(want(n) for n in ("coliseum_far", "coliseum_in", "coliseum_cut")):
        s = B.coliseum(); r = B.np.random.default_rng(1); ppl = []
        for _ in range(620):
            a = r.uniform(58, 302) if r.random() < .96 else 0; i = int(r.integers(0, 16)); q = B.RF + 2.5 + i; ppl.append((round(q * B.math.sin(B.math.radians(a))), 0, round(-q * B.math.cos(B.math.radians(a)))))
        up = []
        for x, _, z in ppl:
            c = s.a[x - s.o[0], :, z - s.o[2]]; ys = [y for y in range(8, 24) if 0 < c[y - s.o[1] - 1] < 255 and c[y - s.o[1]] == 255]
            if ys: up.append((x, ys[0], z))
        cap = [(round((B.RF + 5) * B.math.sin(B.math.radians((i - 4) * 11.2))), 16, -round((B.RF + 5) * B.math.cos(B.math.radians((i - 4) * 11.2)))) for i in range(9)]; pl = [(-3, 2, 4), (4, 2, -3), (24, 2, 14), (30, 2, 18), (-26, 2, 16), (-20, 2, 20), (2, 2, 30), (-3, 2, 26)]
        W = B.world(s, 60, 5, up + cap + pl + [(x, 0, 76 + i * 4) for i, x in enumerate((-4, 3, -1, 5, 0, -6, 2))], 0, road=74, clear=76, view=((70, 118, 34), (40, 90, 24)))
        if want("coliseum_far"): B.render(W, jar, out + "/coliseum_far.png", (70, 58, 118), (2, 14, 0), 56, sun=(-.55, .70, .52), warm=True)
        if want("coliseum_in"): B.render(W, jar, out + "/coliseum_in.png", (-9, 19.6, 52), (1, 17, -30), 72, sun=(-.55, .70, .52), warm=True)
        if want("coliseum_cut"): B.render(W, jar, out + "/coliseum_cut.png", (0, 40, 120), (0, 14, 0), 50, sun=(-.55, .70, .52), cut=lambda w: (w.Z[:, None, :] > 0) & B.np.ones(w.a.shape, bool))

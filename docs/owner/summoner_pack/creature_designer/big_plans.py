"""Two more body plans for creature_designer.py: 'dragon' (as big as the Ender Dragon) and 'person' (angel, doll, kimono, skeleton, god).
Every box here has its own painter, so colours and scales run on from box to box. Front is -z, x- is the creature's right."""
import math
import numpy as np


def tones(v, col, ramp, n=8):
    return ramp(col, n)[np.clip((v * n).astype(int), 0, n - 1)]


def image(rgb, a=None):
    h, w = rgb.shape[:2]; im = np.full((h, w, 4), 255, np.uint8); im[..., :3] = rgb
    if a is not None: im[..., 3] = np.where(a, 255, 0)
    return im


class Big:
    # ---------- painters: p has face, gx, gy (0..1), X, Y (pixels), W (place in the model), N (direction) ----------
    def scales(s, mat="main", low=0., high=1.):
        """Same scale size and one light from above for the whole dragon."""
        def f(p):
            r = p["Y"] // 4; xx = (p["X"] + r % 2 * 3) % 6; yy = p["Y"] % 4; edge = (np.abs(xx - 2.5) / 3) ** 2 * 3
            v = .46 + .13 * p["N"][1] + .14 * np.clip((p["W"][..., 1] - low) / max(1, high - low) - .5, -.5, .5) + np.where(yy >= 3 - edge * .6, -.1, .03)
            return image(tones(v, s.c[mat], s.ramp))
        return f

    def plates(s, mat="belly", step=5):
        return lambda p: image(tones(.58 + .1 * p["N"][1] - .16 * (p["Y"] % step == step - 1) + .07 * (p["Y"] % step == 0), s.c[mat], s.ramp))

    def plain(s, mat, v0=.55, grad=.12):
        return lambda p: image(tones(v0 + .12 * p["N"][1] + grad * (.5 - p["gy"]), s.c[mat], s.ramp))

    def cloth(s, mat, trim=None, width=2, folds=.07, freq=1.2, top=False, hem=None):
        """Cloth with soft folds. trim = colour of the lower edge (top=True: upper edge too). hem = small pattern above the edge."""
        def f(p):
            q = p["X"] * freq + .8 * np.sin(p["Y"] * .22); v = .56 + .12 * p["N"][1] + folds * np.sin(q) + .06 * (.5 - p["gy"]); h = p["gy"].shape[0]; im = tones(v, s.c[mat], s.ramp)
            if trim and abs(p["N"][1]) < .8:
                k = p["Y"] >= h - width
                if top: k = k | (p["Y"] < width)
                im[k] = tones(v + .05, s.c[trim], s.ramp)[k]
            if hem and abs(p["N"][1]) < .8: k = (p["Y"] > h - 9) & ((p["X"] % 6 - 3) ** 2 + (p["Y"] - h + 5) ** 2 < 2); im[k] = tones(v, s.c[hem], s.ramp)[k]
            return image(im)
        return f

    def hair(s, shine=.22, tip=False):
        def f(p):
            x = p["X"]; t = np.sin(x * 2.3 + np.sin(p["Y"] * .16) * 1.1); v = .5 + .1 * p["N"][1] + .1 * t - .12 * (p["gy"] > .8)
            v = v + .2 * (np.abs(p["gy"] - shine - .04 * ((x // 2) % 3)) < .07) * (abs(p["N"][1]) < .8)
            a = p["Y"] < p["gy"].shape[0] - ((x * 7) % 4) if tip and abs(p["N"][1]) < .8 else None
            return image(tones(v, s.c["hair"], s.ramp), a)
        return f

    def skin(s, kind=""):
        def f(p):
            X, Y = p["X"], p["Y"]; h, w = X.shape; v = .66 + .07 * p["N"][1] + .06 * (.5 - p["gy"]) - .05 * (np.abs(p["gx"] - .5) > .4)
            if kind == "chest" and p["face"] == "front":
                m = w / 2; v = v - .12 * (np.abs(X + .5 - m) < 1) * (Y > 3); v = v - .13 * ((Y == int(h * .34)) & (np.abs(X + .5 - m) > 1) & (np.abs(X + .5 - m) < w * .42))
                for q in (.52, .68, .84): v = v - .11 * ((Y == int(h * q)) & (np.abs(X + .5 - m) < w * .26))
                v = v - .09 * (np.abs(np.abs(X + .5 - m) - w * .28) < .6) * (Y > h * .42)
            if kind == "joint": v = v - .17 * ((Y == 1) | (Y == h - 2))
            return image(tones(v, s.c["skin"], s.ramp))
        return f

    def face_paint(s, mood="calm"):
        """16 x 16 pixels. mood: calm, doll, grin, old."""
        base = s.skin()
        def f(p):
            im = base(p)
            if p["face"] != "front": return im
            h, w = p["X"].shape
            if (w, h) != (16, 16): raise SystemExit(f"{s.id}: the face must be 16 x 16 pixels, not {w} x {h}")
            e, hr, sk = s.ramp(s.c["eye"], 6), s.ramp(s.c.get("brow", s.c["hair"]), 6), s.ramp(s.c["skin"], 8); lash = s.ramp(s.c.get("lash", "#3a2a30"), 6)[1]
            def px(x, y, c):
                for q in (x, 15 - x): im[y, q, :3] = c
            if mood == "grin":
                for x in (2, 3, 4): px(x, 6, hr[1])                                  # short thick brows, narrow eyes
                for x in (2, 3, 4, 5): px(x, 8, lash)
                for x in (2, 3, 4, 5): px(x, 9, e[3] if x in (3, 4) else (245, 240, 240))
                px(3, 9, lash)
                for x in range(5, 11): im[12, x, :3] = (250, 248, 240) if x % 2 else (120, 30, 40); im[13, x, :3] = (120, 30, 40) if x % 2 else (250, 248, 240)
                im[11, [4, 11], :3] = (120, 30, 40); im[12, [4, 11], :3] = (120, 30, 40)
            else:
                big = mood == "doll"; top = 7
                for x in (2, 3, 4, 5): px(x, top, lash)
                px(1 if big else 2, top + 1, lash if big else (250, 248, 248))
                for y in range(top + 1, top + (5 if big else 4)):
                    for x in (2, 3, 4, 5): px(x, y, (250, 248, 248))
                    for x in (3, 4): px(x, y, e[1 + min(3, y - top)])
                    px(5, y, e[2 + min(2, y - top)] if big else (250, 248, 248))
                px(4, top + 2, (20, 18, 30)); im[top + 1, 3, :3] = im[top + 1, 11, :3] = 255
                for x in (2, 3, 4) if not big else (3, 4): px(x, 5, hr[2])
                if mood == "calm": px(5, 6, hr[1])
                if big: px(2, 12, (236, 170, 170)); px(3, 12, (240, 184, 182))
                for x in (7, 8): im[13, x, :3] = (176, 84, 88) if mood != "old" else sk[2]
                im[11, 8, :3] = sk[4]
                if mood == "old":
                    for x, y in ((1, 10), (2, 11), (5, 11), (6, 12)): px(x, y, sk[4])
            return im
        return f

    def bone_paint(s, kind=""):
        def f(p):
            X, Y = p["X"], p["Y"]; v = .58 + .13 * p["N"][1] + .06 * (.5 - p["gy"]) - .07 * (((X * 5 + Y * 3) % 17) == 0) - .2 * (((X * 3 - Y) % 23 == 0) & (Y % 7 < 4)); im = tones(v, s.c["bone"], s.ramp)
            if kind == "skull" and p["face"] == "front":
                ex = np.abs(X - 7.5); im[(ex > 1.6) & (ex < 6) & (Y > 6) & (Y < 11) & ~((ex > 4.6) & (Y == 7))] = (26, 14, 16); im[(ex < 1.2) & (Y > 10) & (Y < 13)] = (34, 18, 20); im[(Y == 14) & (ex < 6)] = (44, 24, 24); im[(Y > 12) & (X % 2 == 0) & (ex < 6)] = (60, 36, 34)
            return image(im)
        return f

    def flame(s):
        def f(p):
            k = p["gy"]; wave = .16 * np.sin(p["X"] * 2.1) + .12; a = (k > wave) | (abs(p["N"][1]) > .8)
            return image(tones(np.clip(.4 + .6 * k, 0, .99), s.c["glow"], s.ramp), a)
        return f

    # ---------- the dragon ----------
    def dragon(s, o):
        """Ender Dragon measures: wing tip to wing tip about 250, nose to tail about 265 (16 = one block).
        One box per body piece. Each wing is two whole skins that share their hinge, so nothing cuts through anything when it flaps."""
        H = 48; S = s.scales("main", 0, 92); dark = s.scales("accent", 0, 92); horn = s.plain("horn", .55, .3); B = s.plates()
        s.bone("body", "root", (0, H, 0))
        for z0, z1, w, h, y in ((-36, -8, 27, 28, H + 1), (-10, 14, 24, 25, H), (12, 36, 21, 22, H)): s.limb("body", (0, y, z0), (0, y, z1), w, h, fn=S)
        for z0, z1, w, y in ((-35, -8, 18, H - 12.4), (-9, 14, 16, H - 11.6), (13, 34, 14, H - 10.2)): s.limb("body", (0, y, z0), (0, y, z1), w, 6, "belly", fn=B)
        s.crest("body", [(0, H + 14.5, -28), (0, H + 14.5, -17), (0, H + 12, -5), (0, H + 12, 7), (0, H + 10.5, 19), (0, H + 10.5, 30)], 9, dark)
        # neck: S-curve, every piece smaller than the one before
        N = [np.array(q, float) for q in ((0, H + 3, -32), (0, H + 10, -43), (0, H + 19, -51), (0, H + 29, -57), (0, H + 38, -64), (0, H + 44, -74))]; par = "body"
        for i in range(5):
            b = s.bone(f"neck{i + 1}", par, N[i]); w = 19 - i * 1.7; d = N[i + 1] - N[i]; u = d / np.linalg.norm(d); up = np.array((0, -u[2], u[1])); s.limb(b, N[i], N[i + 1], w, w, fn=S, ext=2.2)
            s.limb(b, N[i] - up * w * .4, N[i + 1] - up * w * .4, w * .66, w * .34, "belly", fn=B, ext=1.6); m = (N[i] + N[i + 1]) / 2 + up * w * .46; s.crest(b, [m], 8 - i * .5, dark, up - u * .9); par = b
        # head
        C = N[5]; h = s.bone("head", par, C); at = lambda x, y, z: C + (x, y, z)
        s.box(h, at(0, 1, -7), (17, 14, 18), fn=S); s.box(h, at(0, -1.2, -23), (12, 7.6, 17), fn=S); s.box(h, at(0, 3.2, -19), (7, 3.4, 13), fn=S, r=(-9, 0, 0)); s.box(h, at(0, 8.4, -4), (8, 2.6, 11), "accent", fn=dark)
        j = s.bone("jaw", h, at(0, -5.6, -6)); s.box(j, at(0, -7.4, -18), (10.6, 4, 24), fn=S); s.box(j, at(0, -9.1, -17), (8, 1.8, 20), "belly", fn=B)
        for k in (-1, 1):
            s.box(h, at(k * 5.6, 6.6, -13.6), (5.6, 3.2, 8), fn=dark, mat="accent", r=(12, 0, k * -16)); s.box(h, at(k * 8.3, 3, -11.6), (1, 3.2, 4.6), "eye", "eye"); s.box(h, at(k * 3.6, 2.9, -30), (3, 2, 3), fn=S)
            for i, z in enumerate((-30, -26, -22, -18)): s.box(h, at(k * 5.2, -6, z), (1.2, 3.4 if i == 0 else 2.2, 1.6), "horn", fn=horn)
            for z in (-27.8, -23.8, -19.8): s.box(j, at(k * 4.7, -4.7, z), (1.1, 2, 1.4), "horn", fn=horn)
            p = at(k * 6, 7, -1)
            for i, (d, w) in enumerate((((k * 2, 4, 7), 4.4), ((k * 2, 3, 8), 3.4), ((k * 1, 1.5, 8), 2.4), ((0, 1, 6), 1.4))): q = p + np.array(d, float); s.limb(h, p, q, w, w, "horn", fn=horn, ext=.7); p = q
            for i, (y, l) in enumerate(((1, 9), (-4, 7))): s.limb(h, at(k * 8, y, 0), at(k * (8 + l * .55), y + 1 - i * 2, l), 2.4, 1.6, "accent", fn=dark)
        # tail: 11 pieces, hangs down and then runs level above the ground
        P = [np.array((0, H + 1 - 34 * math.sin(min(1, i / 8) * math.pi / 2) ** 1.4 + max(0, i - 8) * 1.5, 33 + i * 11), float) for i in range(12)]; par = "body"
        for i in range(11):
            b = s.bone(f"tail{i + 1}", par, P[i]); w = 17.5 - i * 1.35; s.limb(b, P[i], P[i + 1], w, w, fn=S, ext=1.6); s.limb(b, P[i] - (0, w * .4, 0), P[i + 1] - (0, w * .4, 0), w * .6, w * .3, "belly", fn=B, ext=1)
            s.crest(b, [(P[i] + P[i + 1]) / 2 + (0, w * .46, 0)], 7.5 - i * .42, dark); par = b
        for l, w in ((16, 5), (12, 12), (7, 18)): s.box(par, P[11] + (0, 0, l / 2 + 1), (w, 1.6 + w * .06, l), "accent", fn=dark)
        # legs
        for side, k in (("r", -1), ("l", 1)):
            for nm, z, x, w, kn, an, ft in (("leg_", -23, 12, 10, (16.5, 25, -15), (17, 9, -23), -27), ("legb_", 23, 11, 13, (17, 27, 14), (17.5, 10, 28), 23)):
                b = s.bone(nm + side, "body", (k * x, H - 4, z)); K = (k * kn[0], kn[1], kn[2]); A = (k * an[0], an[1], an[2]); s.limb(b, (k * x, H - 1, z), K, w, w * 1.35, fn=S, ext=2); s.limb(b, K, A, w * .7, w * .8, fn=S, ext=1.6); s.limb(b, A, (A[0], 3.4, ft + 2), w * .6, w * .62, fn=S, ext=1)
                s.box(b, (A[0], 2.7, ft - 3), (w * 1.1, 5.2, 15), fn=S)
                for c in (-1, 0, 1): s.box(b, (A[0] + c * w * .36, 2, ft - 12.4 - (c == 0)), (2.6, 3.4, 6), "horn", fn=horn); s.box(b, (A[0] + c * w * .36, 1, ft - 16.6 - (c == 0)), (1.6, 1.8, 3.4), "horn", fn=horn)
            s.dragon_wing(side, k, np.array((k * 12., H + 11, -20.)), S, horn)

    def crest(s, bone, pts, z, fn, lean=(0, 1, .9)):
        """Back spikes: two steps, leaning backwards."""
        v = np.array(lean, float); v /= np.linalg.norm(v)
        for p in pts: p = np.array(p, float); s.limb(bone, p - v * 1.5, p + v * z * .6, 2.2, z * .75, "accent", fn=fn); s.limb(bone, p + v * z * .5, p + v * z * 1.15, 1.6, z * .42, "accent", fn=fn)

    def dragon_wing(s, side, k, A, S, horn):
        L = 57.; T = 59.; fing = [(T, 6.), (48., 41.), (25., 56.), (0., 60.)]; b1 = s.bone("wing_" + side, "body", A, [0, 0, k * -13]); B = A + (k * L, 0, 0); b2 = s.bone(f"wing_{side}_tip", b1, B, [0, 0, k * 9])
        def skin(a, b, ok, dist):
            """a = outwards, b = backwards, dist = how near the next finger is (0..1)."""
            fold = np.abs(((dist * 3) % 1) - .5) * 2; v = .40 + .2 * np.sin(np.pi * np.clip(dist, 0, 1)) + .05 * fold - .1 * (b < 5); return image(tones(v, s.c["membrane"], s.ramp), ok)
        def inner(p):
            a, b = (p["W0"][..., 0] - A[0]) * k, p["W0"][..., 2] - A[2]; t = np.clip(a / L, 0, 1); return skin(a, b, (b <= 45 + 15 * t - 11 * np.sin(np.pi * t)) & (abs(p["N0"][1]) > .5), t)
        def outer(p):
            a, b = (p["W0"][..., 0] - B[0]) * k, p["W0"][..., 2] - B[2]; g = np.degrees(np.arctan2(b, a)); r = np.hypot(a, b); ok = np.zeros(a.shape, bool); dist = np.zeros(a.shape); G = [math.degrees(math.atan2(y, x)) for x, y in fing]; G[0] = 0; G[3] = 90.5
            for i in range(3):
                t = (g - G[i]) / (G[i + 1] - G[i]); m = (t >= 0) & (t <= 1); R0, R1 = (np.hypot(*fing[j]) for j in (i, i + 1)); w = math.radians(G[i + 1] - G[i]); tt = np.clip(t, 0, 1)
                line = R0 * R1 * math.sin(w) / np.maximum(1e-3, R0 * np.sin(tt * w) + R1 * np.sin((1 - tt) * w)); ok |= m & (r <= line * (1 - .13 * np.sin(np.pi * tt))); dist = np.where(m, t, dist)
            return skin(a, b, ok & (abs(p["N0"][1]) > .5), dist)
        s.box(b1, A + (k * L / 2, 0, 31), (L, .5, 62), "membrane", fn=inner); s.box(b2, B + (k * T / 2, 0, 31), (T, .5, 62), "membrane", fn=outer)
        s.limb(b1, A - (k * 3, 1, 0), A + (k * 16, 0, 0), 10, 10, fn=S); s.limb(b1, A + (k * 14, 0, 0), B, 7, 7, fn=S, ext=.6); s.box(b1, B, (8.4, 8.4, 8.4), fn=S)
        for i, (x, z) in enumerate(fing[:3]): s.limb(b2, B, B + (k * x, 0, z), 3.6 - i * .5, 3.6 - i * .5, fn=S)
        s.limb(b1, B, B + (0, 0, fing[3][1]), 2.4, 2.4, fn=S); s.limb(b1, B + (0, 1, -3), B + (k * 2, 2, -12), 3, 3, "horn", fn=horn); s.limb(b1, B + (k * 2, 2, -11.4), B + (k * 2, -1, -17), 1.8, 1.8, "horn", fn=horn)

    # ---------- people ----------
    def person(s, o):
        """32 units tall like a player. outfit: angel, doll, kimono, skeleton, god."""
        s.bone("body", "root", (0, 12, 0)); s.bone("head", "body", (0, 24, 0)); kind = o["outfit"]
        for q, k in (("r", -1), ("l", 1)):
            b = s.bone("arm_" + q, "body", (k * 4.6, 22.4, 0)); s.bone(f"arm_{q}_low", b, (k * 5.6, 17.6, 0))
            if kind not in ("kimono", "god"): b = s.bone("leg_" + q, "root", (k * 2, 12, 0)); s.bone(f"leg_{q}_low", b, (k * 2, 6.4, 0))
        getattr(s, "wear_" + kind)(o)

    def arms(s, up, low, hand, w=3.3, lw=3., puff=0.):
        for q, k in (("r", -1), ("l", 1)):
            s.limb("arm_" + q, (k * 5.3, 23.7, 0), (k * 5.7, 17.4, 0), w + puff, w + .5 + puff, "skin", fn=up); s.limb(f"arm_{q}_low", (k * 5.7, 18, 0), (k * 5.9, 12.9, -.5), lw, lw + .3, "skin", fn=low); s.box(f"arm_{q}_low", (k * 5.9, 12, -.6), (lw - .4, 2.4, lw), "skin", fn=hand)

    def legs(s, up, low, foot, w=3.8):
        for q, k in (("r", -1), ("l", 1)): s.limb("leg_" + q, (k * 2, 12.6, 0), (k * 2, 5.8, 0), w, w + .2, "skin", fn=up); s.limb(f"leg_{q}_low", (k * 2, 6.6, 0), (k * 2, 1, 0), w - .4, w - .3, "skin", fn=low); s.box(f"leg_{q}_low", (k * 2, 1.1, -.7), (w - .1, 2.2, w + 1.6), "skin", fn=foot)

    def locks(s, rows, parent="head"):
        """Hair strands: (bone or None, from, to, width, depth)."""
        for a, b, w, d in rows: s.limb(parent, a, b, w, d, "hair", fn=s.hair())

    def cap(s, back=8.6, low=0., parent="head"):
        """Hair on the skull: top, back and sides; the face stays free."""
        f = s.hair(.3); s.box(parent, (0, 32.2, .35), (9, 1.8, 8.9), "hair", fn=f); s.box(parent, (0, 33.1, .6), (7, 1.2, 6.8), "hair", fn=f); s.box(parent, (0, 28.2 + low / 2, 4.1), (back, 8.2 - low, 1.6), "hair", fn=f)
        for k in (-1, 1): s.box(parent, (k * 4.25, 28.4 + low / 2, 1.5), (1.1, 7.8 - low, 5.2), "hair", fn=f)

    def chain(s, name, parent, pts, w, d, taper=.12, fn=None):
        """Hanging strand, cape or beard; every piece is its own bone and swings."""
        for i in range(len(pts) - 1): b = s.bone(f"{name}{i + 1}", parent, pts[i]); s.limb(b, pts[i], pts[i + 1], w * (1 - taper * i), d * (1 - taper * i), "hair", fn=fn or s.hair(.3, i == len(pts) - 2), ext=.35); parent = b

    def skirt(s, rings, fn, last=None):
        """Wide skirt: rings (y top, y bottom, width, depth); two crossed boxes each, so it looks round."""
        s.bone("skirt", "body", (0, 13, 0))
        for i, (a, b, w, d) in enumerate(rings):
            f = last if last and i == len(rings) - 1 else fn; s.box("skirt", (0, (a + b) / 2, 0), (w, a - b, d * .72), "main", fn=f); s.box("skirt", (0, (a + b) / 2 - .05, 0), (w * .76, a - b - .16, d), "main", fn=f)

    def wear_angel(s, o):
        sk, gold, white = s.skin(), s.plain("gold", .6, .25), s.cloth("cloth", "gold", 1); s.box("head", (0, 28, 0), (8, 8, 8), "skin", fn=s.face_paint()); s.box("body", (0, 24.2, 0), (3.6, 1.6, 3.4), "skin", fn=sk)
        s.box("body", (0, 20.6, 0), (8.6, 6.6, 4.8), "skin", fn=s.skin("chest")); s.box("body", (0, 15.6, 0), (7.2, 4.8, 4.1), "skin", fn=s.skin("chest")); s.box("body", (0, 12.5, 0), (8, 2.4, 4.6), "cloth", fn=s.cloth("cloth"))
        s.arms(sk, sk, sk, 3.7, 3.3); s.legs(s.cloth("cloth"), s.cloth("cloth", "gold", 2), gold, 4)
        s.box("body", (0, 23.4, 0), (10.4, 1.7, 5.9), "cloth", fn=white); s.box("body", (0, 22.6, -3.1), (2, 2, .9), "glow", r=(0, 0, 45)); s.box("body", (0, 13.6, 0), (8.5, 1.2, 5.1), "gold", fn=gold); s.box("body", (0, 13.6, -2.7), (1.8, 1.8, .8), "glow", r=(0, 0, 45))
        for q, k in (("r", -1), ("l", 1)):
            for i in range(3): s.box("arm_" + q, (k * (5.8 + .12 * i), 23.6 - i * 1.35, 0), (4.7 - .2 * i, 1.7, 5.2 - .2 * i), "cloth", fn=white, r=(0, 0, k * 12))
            s.box("arm_" + q, (k * 5.6, 19, 0), (4.1, .9, 4.6), "gold", fn=gold); s.limb(f"arm_{q}_low", (k * 5.8, 16.4, -.2), (k * 5.9, 13.6, -.4), 3.8, 4.1, "gold", fn=gold); s.box("head", (k * 3.2, 31.1, -4.1), (2.4, .7, .6), "gold", fn=gold)
        s.box("head", (0, 31, -4.3), (1.3, 1.3, .7), "glow", r=(0, 0, 45)); s.bone("skirt", "body", (0, 13, 0))
        for x, z, w, l, a in ((-2.6, -2.7, 3.4, 8.5, 4), (0, -3, 3, 10.5, 5), (2.4, -2.7, 3.4, 7, 4), (-2.3, 2.6, 4.2, 10, -5), (2.3, 2.6, 4.2, 10, -5)): s.limb("skirt", (x, 13.2, z), (x * 1.15, 13.2 - l, z - math.copysign(.9, -z)), w, .7, "cloth", fn=white)
        for k in (-1, 1): s.limb("skirt", (k * 4.3, 13.2, 0), (k * 5.3, 4.2, 0), .7, 4.8, "cloth", fn=white)
        s.cap(8.8, .6); s.locks([((-.6, 33, -3.6), (-3.5, 29.4, -4.9), 2.2, 1.2), ((.4, 33.2, -3.8), (3.2, 30.2, -5), 2.4, 1.2), ((1.8, 33, -3.4), (4.6, 28.8, -4.2), 1.8, 1.3), ((-2.4, 33, -3), (-4.8, 28, -3.8), 1.8, 1.4), ((0, 33.2, -3.4), (-.5, 30.8, -5), 1.5, 1.1),
                                  ((-3.6, 32.6, 1), (-5.6, 30.2, 1.6), 2, 3), ((3.6, 32.6, 1), (5.6, 30.6, 1.6), 2, 3), ((-4.2, 29, 2), (-5.4, 25.6, 2.2), 1.5, 3), ((4.2, 29, 2), (5.4, 25.8, 2.2), 1.5, 3), ((-2, 33.4, 2), (-3.4, 35, 4.4), 2, 2), ((1, 33.6, 1), (3, 35.6, 2.6), 2, 2), ((0, 33.5, 3), (0, 34.4, 6), 2.4, 2),
                                  ((-2.4, 27, 4.6), (-3, 24, 6), 2.4, 1.5), ((0, 27, 4.7), (0, 23.4, 6.2), 2.4, 1.5), ((2.4, 27, 4.6), (3, 24.2, 6), 2.4, 1.5)])
        b = s.bone("halo", "head", (0, 38.5, 1)); P = [(6 * math.cos(math.tau * i / 16), 38.5, 1 + 6 * math.sin(math.tau * i / 16)) for i in range(17)]; [s.limb(b, P[i], P[i + 1], .9, .9, "glow", ext=.12) for i in range(16)]
        for side, k in (("r", -1), ("l", 1)):
            s.bird_wing(side, k, (1.8, 20.5, 3.2), o.get("span", 24), .55, 10, 13)
            for i in range(o.get("pairs", 1) - 1): s.bird_wing(side + str(i + 2), k, (1.6, 18 - i * 3.2, 3.6 + i * .5), o.get("span", 24) * (.86 - .12 * i), (.1, -.35)[i], 8, 11 - i)

    def wear_doll(s, o):
        J = s.skin("joint"); dress = s.cloth("main", freq=.9); s.box("head", (0, 28, 0), (8, 8, 8), "skin", fn=s.face_paint("doll")); s.box("body", (0, 24.1, 0), (2.8, 1.4, 2.8), "skin", fn=J)
        s.box("body", (0, 20.6, 0), (7.2, 5.8, 4.2), fn=dress); s.box("body", (0, 16, 0), (6, 4.4, 3.8), fn=dress); s.box("body", (0, 14, 0), (6.5, 1, 4.3), "dark", fn=s.plain("dark"))
        s.arms(dress, J, J, 3.1, 2.6, .9); s.legs(s.cloth("white", folds=.02), s.cloth("white", folds=.02), s.plain("dark", .5, .3), 3.2)
        for q, k in (("r", -1), ("l", 1)): s.box("arm_" + q, (k * 5.65, 17.7, 0), (3.7, .9, 4.1), "white", fn=s.cloth("white", freq=2.4, folds=.12)); s.box(f"leg_{q}_low", (k * 2, 2.5, -1.4), (2.6, .9, 2.2), "dark", fn=s.plain("dark"))
        s.box("body", (0, 21.2, -2.2), (5.6, 4.2, .7), "white", fn=s.cloth("white", folds=.02)); s.box("body", (0, 23.4, 0), (7.6, 1, 5), "white", fn=s.cloth("white", freq=2.4, folds=.12)); s.box("body", (0, 24.1, 0), (3.4, 1, 3.4), "white", fn=s.plain("white"))
        for i in range(7): x = (i - 3) * 1.15; s.box("body", (x, 18.5 + abs(i - 3) * .62, -2.5), (1.3, 1.5, .8), "white", fn=s.cloth("white", freq=3, folds=.12), r=(0, 0, (i - 3) * -9))
        for k in (-1, 1): s.limb("body", (0, 22.6, -2.9), (k * 2.4, 23, -3), 1.7, .8, "dark", fn=s.plain("dark")); s.limb("body", (k * .3, 22.5, -2.9), (k * 1.1, 19, -3.1), 1, .5, "dark", fn=s.plain("dark"))
        s.box("body", (0, 22.6, -3.1), (1, 1.2, .9), "dark", fn=s.plain("dark", .7)); lace = s.cloth("main", "white", 2, freq=.9)
        s.skirt([(14, 11.6, 7.4, 6), (12, 9.2, 9, 7.8), (9.6, 6.6, 10.8, 9.6), (7, 3.4, 12.4, 11.2)], dress, lace); s.box("skirt", (0, 4.5, 0), (9, 3.8, 7.8), "white", fn=s.cloth("white", freq=2))
        s.cap(8.8); s.locks([((-.2, 33, -3.6), (-3.6, 30.4, -4.7), 2, 1), ((.2, 33, -3.6), (3.6, 30.4, -4.7), 2, 1), ((-3.4, 31, -4.3), (-4.5, 26.5, -4.3), 1.5, 1.2), ((3.4, 31, -4.3), (4.5, 26.5, -4.3), 1.5, 1.2), ((0, 33.2, -3.8), (1, 31, -4.9), .8, .7)])
        for q, k in (("r", -1), ("l", 1)):
            s.chain("hairs_" + q, "head", [(k * 4.3, 27.5, -2.6), (k * 5.1, 23, -3.2), (k * 4.5, 18.8, -3.9), (k * 5.5, 14.8, -4), (k * 4.8, 11.4, -4.6)], 2, 1.7, .1); s.chain("hairw_" + q, "head", [(k * 3.6, 28, 3.6), (k * 5.6, 22.8, 4.6), (k * 5.2, 17.6, 5.8), (k * 6.6, 12.6, 6.4), (k * 6, 8.6, 7.4)], 3.2, 2.2, .1)
            b = s.bone("ribbon_" + q, "head", (k * 4.8, 31.4, 1)); P = np.array((k * 5, 31.6, 1)); s.limb(b, P, P + (k * 1.6, 3.4, .6), 2.4, 1.3, "dark", fn=s.plain("dark")); s.limb(b, P, P + (k * 3.4, -.4, 1), 2.2, 1.3, "dark", fn=s.plain("dark")); s.limb(b, P, P + (k * 1.9, -3.2, .8), 1.4, .7, "white", fn=s.cloth("white")); s.box(b, P, (1.5, 1.5, 1.7), "dark", fn=s.plain("dark", .7))
        s.chain("hairb", "head", [(0, 28, 4.6), (0, 22.4, 5.4), (.4, 16.8, 6.6), (-.3, 11.6, 7.6), (.2, 7.2, 8.6)], 7.4, 2.2, .06)

    def wear_kimono(s, o):
        K, hem = s.cloth("main", freq=.8, folds=.05), s.cloth("main", "accent", 2, .05, .8, hem="accent"); sk = s.skin(); s.box("head", (0, 28, 0), (8, 8, 8), "skin", fn=s.face_paint("grin")); s.box("body", (0, 24.1, 0), (2.8, 1.4, 2.8), "skin", fn=sk)
        s.box("body", (0, 20.4, 0), (7.4, 6.2, 4.3), fn=K); s.box("body", (0, 15.2, 0), (7.6, 4.8, 4.8), "sash", fn=s.cloth("sash", "accent", 1, .03, top=True))
        for k in (-1, 1): s.limb("body", (k * 2.9, 23.7, -2), (k * -1.1, 17.6, -2.5 - .25 * (k > 0)), 1.7, .7, "sash", fn=s.plain("sash", .62)); s.limb("body", (k * 2.6, 23.6, -1.8), (k * -.4, 19.6, -2.2), 1, .7, "accent", fn=s.plain("accent"))
        for k in (-1, 1): s.limb("body", (0, 15.6, -2.9), (k * 4, 16.8, -3.2), 2.8, 1.1, "sash", fn=s.cloth("sash")); s.limb("body", (k * .6, 15, -2.8), (k * 2, 8.8, -4), 1.9, .6, "sash", fn=s.cloth("sash", "accent", 1))
        s.box("body", (0, 15.6, -3.3), (1.8, 2, 1.3), "sash", fn=s.plain("sash", .66)); s.skirt([(13.6, 10, 7.8, 5.6), (10.4, 6.6, 8.2, 6.2), (7, 2.2, 8.9, 7)], K, hem); s.limb("skirt", (-1.6, 13, -3.2), (-.6, 2.4, -3.9), 2, .5, fn=s.cloth("main", "accent", 2, .03))
        s.arms(K, K, sk, 3.6, 3.2)
        for q, k in (("r", -1), ("l", 1)): s.box(f"arm_{q}_low", (k * 6, 13.9, 1.2), (3.5, 7.6, 6.4), fn=hem); s.box("arm_" + q, (k * 5.6, 19.4, .3), (4.1, 5, 4.6), fn=K)
        s.cap(8.8); s.locks([((-.1, 33, -3.7), (-3.7, 30.4, -4.6), 1.8, .8), ((.1, 33, -3.7), (3.7, 30.4, -4.6), 1.8, .8)]); band = s.cloth("sash", folds=.04, freq=.5)
        for z, size in ((-4.6, (9.6, 2, .9)), (4.9, (9.6, 2, .9))): s.box("head", (0, 31.2, z), size, "sash", fn=band)
        for q, k in (("r", -1), ("l", 1)):
            s.box("head", (k * 4.95, 31.2, .15), (.9, 2, 9.6), "sash", fn=band); s.chain("hairs_" + q, "head", [(k * 4.3, 30, -2.8), (k * 4.7, 25.2, -3.1), (k * 4.4, 21, -3.2), (k * 4.7, 17.6, -3.2)], 2.2, 1.9, .06)
            s.box("head", (k * 4.1, 34, -3.2), (1.7, 4.4, 1.7), "wax", fn=s.plain("wax", .68)); s.box("head", (k * 4.1, 36.4, -3.2), (.4, .8, .4), "dark", fn=s.plain("dark"))
            b = s.bone("flame_" + q, "head", (k * 4.1, 36.4, -3.2)); s.box(b, (k * 4.1, 38.6, -3.2), (2.4, 4, 2.4), "glow", fn=s.flame()); s.box(b, (k * 4.1, 40.6, -3), (1.3, 3, 1.3), "glow", fn=s.flame())
        s.chain("hairb", "head", [(0, 28.6, 4.6), (0, 23, 5), (0, 17.8, 5.6), (0, 13.6, 6)], 8, 1.9, .05)

    def wear_skeleton(s, o):
        b, red = s.bone_paint(), s.cloth("cloth", "dark", 2, .1, .9); s.box("head", (0, 28.4, .2), (8, 7.8, 8), "bone", fn=s.bone_paint("skull")); s.bone("jaw", "head", (0, 25, 1)); s.box("jaw", (0, 24.3, -1), (6.4, 1.7, 5.8), "bone", fn=b)
        for k in (-1, 1): s.box("head", (k * 1.9, 28, -3.8), (1.1, 1.1, .5), "glow"); s.horn("head", (k * 3, 31.6, -1), "back", 3, 1.6, 6, k, "bone")
        for i in range(6): s.box("body", (0, 13.4 + i * 1.9, 1), (1.8, 1.5, 1.9), "bone", fn=b)
        for i, w in enumerate((8.2, 8.6, 8, 6.8)):
            y = 22.3 - i * 1.9
            for k in (-1, 1): s.box("body", (k * w / 2, y, 0), (.9, 1, 4.4), "bone", fn=b); s.box("body", (k * w * .29, y - .3, -2.3), (w * .42, 1, .9), "bone", fn=b, r=(0, 0, k * -8)); s.box("body", (k * w * .25, y, 2.1), (w * .48, 1, .9), "bone", fn=b)
        s.box("body", (0, 20, -2.5), (1.4, 6, .9), "bone", fn=b); s.box("body", (0, 19.4, 0), (3, 3.6, 1.6), "glow", fn=s.flame()); s.box("body", (0, 12.6, .2), (7.4, 2, 3.6), "bone", fn=b); s.box("body", (0, 23.6, .4), (10.4, 1.2, 1.8), "bone", fn=b)
        for q, k in (("r", -1), ("l", 1)):
            s.limb("arm_" + q, (k * 5.6, 23.4, 0), (k * 5.8, 17.8, 0), 1.7, 1.7, "bone", fn=b); s.box(f"arm_{q}_low", (k * 5.8, 17.6, 0), (2.4, 2, 2.4), "bone", fn=b)
            for d in (-.75, .75): s.limb(f"arm_{q}_low", (k * 5.8 + d, 17.4, 0), (k * 5.9 + d, 12.8, -.4), .9, 1.1, "bone", fn=b)
            s.box(f"arm_{q}_low", (k * 5.9, 12, -.6), (2.6, 2.4, 2.6), "bone", fn=b); s.limb("leg_" + q, (k * 2.3, 12.4, 0), (k * 2.3, 6.2, 0), 1.8, 1.8, "bone", fn=b); s.box(f"leg_{q}_low", (k * 2.3, 6.2, -.1), (2.6, 2.2, 2.6), "bone", fn=b)
            s.limb(f"leg_{q}_low", (k * 2.3, 6, 0), (k * 2.3, 1, 0), 1.5, 1.5, "bone", fn=b); s.box(f"leg_{q}_low", (k * 2.3, .7, -1), (2.7, 1.4, 4.8), "bone", fn=b)
            s.box("arm_" + q, (k * 6.4, 23.6, .2), (4.8, 2.6, 5.6), "cloth", fn=red, r=(0, 0, k * 14)); f = s.bone("flame_" + q, "arm_" + q, (k * 6.4, 24.6, .4))
            for dx, dz, w, h in ((0, 0, 2.6, 5), (k * 1.5, 1.4, 2, 3.6), (-k * 1.2, -1.2, 1.8, 3.2)): s.box(f, (k * 6.4 + dx, 24.8 + h / 2, .4 + dz), (w, h, w), "glow", fn=s.flame())
        s.box("body", (0, 24, 1.4), (9.4, 2.4, 4.6), "cloth", fn=red)
        for i in range(5): x = (i - 2) * 2.5; l = (17, 20, 21.5, 19.4, 16.4)[i]; s.chain(f"cape{'abcde'[i]}_", "body", [(x, 23.8, 3.1), (x * 1.12, 23.8 - l * .36, 4.2), (x * 1.24, 23.8 - l * .7, 5.6), (x * 1.34, 23.8 - l, 7.4)], 2.75, .7, -.06, red)
        s.bone("flame_head", "head", (0, 32, 1)); [s.box("flame_head", (x, 32 + h / 2, z), (w, h, w), "glow", fn=s.flame()) for x, z, w, h in ((0, 1, 4, 6), (-2.3, .2, 2.4, 4.4), (2.3, .2, 2.4, 4), (0, 3.4, 2.6, 3.6), (0, -1.8, 2.2, 3))]
        for side, k in (("r", -1), ("l", 1)) if o.get("wings") else (): s.bird_wing(side, k, (1.8, 21, 3), o["wings"], .55, 10, 13)
        h = np.array((-5.9, 12, -.6)); v = np.array((-.12, .5, -1)); v /= np.linalg.norm(v); st, low = s.plain("steel", .55, .3), "arm_r_low"; s.limb(low, h - v * 4.6, h + v * 2.6, 1.2, 1.2, "dark", fn=s.plain("dark")); s.limb(low, h + v * 2.4, h + v * 3.6, 6.6, 1.8, "gold", fn=s.plain("gold")); s.limb(low, h + v * 3.4, h + v * 25, 1, 3.8, "steel", fn=st); s.limb(low, h + v * 24.6, h + v * 27.6, .9, 2.2, "steel", fn=st); s.limb(low, h + v * 3.8, h + v * 23, 1.3, .9, "glow")

    def wear_god(s, o):
        R, trim, gold = s.cloth("main", freq=.8, folds=.06), s.cloth("main", "gold", 2, .06, .8), s.plain("gold", .6, .25); sk = s.skin(); s.box("head", (0, 28, 0), (8, 8, 8), "skin", fn=s.face_paint("old")); s.box("body", (0, 20, 0), (8.8, 7.6, 5), fn=R); s.box("body", (0, 14.8, 0), (8.4, 4, 5.2), fn=R); s.box("body", (0, 13.8, 0), (8.9, 1.5, 5.7), "gold", fn=gold)
        s.box("body", (0, 23.6, .2), (9.8, 1.6, 6), "gold", fn=gold); s.box("body", (0, 18.6, -2.8), (3, 9.2, .6), "accent", fn=s.cloth("accent", "gold", 1, .03)); s.skirt([(13.4, 9.4, 9.4, 6.8), (9.8, 5, 10.6, 8), (5.4, .6, 11.8, 9.4)], R, trim); s.limb("skirt", (0, 13.4, -3.6), (0, 2, -5), 3, .6, "accent", fn=s.cloth("accent", "gold", 2, .03))
        s.arms(R, R, sk, 3.9, 3.5)
        for q, k in (("r", -1), ("l", 1)): s.box(f"arm_{q}_low", (k * 6.1, 14.4, .9), (4.2, 6.6, 6.2), fn=trim); s.box("arm_" + q, (k * 5.9, 22.8, 0), (4.8, 2.4, 5.6), fn=trim, r=(0, 0, k * 10))
        s.cap(8.8, .4); s.locks([((k * 3.3, 31.6, -3.8), (k * 4.7, 26, -4.2), 1.6, 1.3) for k in (-1, 1)] + [((k * .4, 33, -3.8), (k * 3.4, 31.6, -4.7), 1.7, .9) for k in (-1, 1)] + [((k * 1.6, 30.5, -4.4), (k * 4.4, 29.4, -5), 1.1, 1) for k in (-1, 1)] + [((k * .3, 26.3, -4.5), (k * 3.6, 25, -4.9), 1.1, 1) for k in (-1, 1)])
        s.chain("beard", "head", [(0, 26, -4.2), (0, 22, -5), (0, 17, -5.2), (0, 12, -5.4), (0, 7.4, -5.8)], 5.6, 1.9, .16); [s.chain("hairw_" + q, "head", [(k * 3.4, 28, 4), (k * 4.6, 22.4, 5), (k * 4.8, 16.6, 6), (k * 5.2, 11.6, 7)], 3, 2, .08) for q, k in (("r", -1), ("l", 1))]
        s.chain("hairb", "head", [(0, 28, 4.6), (0, 22, 5.6), (0, 15.6, 6.6), (0, 9.6, 7.8)], 7.6, 2.2, .05)
        b = s.bone("halo", "body", (0, 27, 8)); P = [(11 * math.cos(math.tau * i / 20), 27 + 11 * math.sin(math.tau * i / 20), 8.6) for i in range(21)]; [s.limb(b, P[i], P[i + 1], 1, 1, "gold", fn=gold, ext=.15) for i in range(20)]
        for i in range(10): a = math.tau * (i + .5) / 10; d = np.array((math.cos(a), math.sin(a), 0)); s.limb(b, np.array((0, 27, 8.6)) + d * 11.4, np.array((0, 27, 8.6)) + d * (14.6 if i % 2 else 16.4), 1.3, .8, "glow")
        # five stone seals, one per sealed body part: hide a bone when the seal is broken
        for i, (x, y, z) in enumerate(((-11, 20, -4), (11, 20, -4), (-9.5, 7, -6), (9.5, 7, -6), (0, 41, 5))):
            q = s.bone(f"seal{i + 1}", "body", (x, y, z)); s.box(q, (x, y, z), (3.6, 4.6, 3.6), "stone", "stone"); s.box(q, (x, y + 2.8, z), (2.6, 1.2, 2.6), "stone", "stone"); s.box(q, (x, y, z - 1.8), (1.3, 2.2, .6), "glow"); s.box(q, (x, y - 2.8, z), (2.6, 1.2, 2.6), "stone", "stone")

    def wear_custom(s, o):
        """Build your own person from parts. options: face (calm, doll, grin, old, none), hair (short, long, braid, none), hood, cape, skirt, armour, horns, hat, wings, weapon (bow, lance, club, book, cards), bare (no shirt)."""
        sk, C, T = s.skin(), s.cloth("cloth"), s.cloth("cloth", "accent", 2); D, M = s.plain("dark"), s.plain("metal" if "metal" in s.c else "dark", .6, .28); bare, arm = o.get("bare"), o.get("armour"); none = o.get("face") == "none"
        s.box("head", (0, 28, 0), (8, 8, 8), "skin", fn=s.plain("dark", .25, .05) if none else s.face_paint(o.get("face", "calm"))); s.box("body", (0, 24.1, 0), (3, 1.4, 3), "skin", fn=sk)
        if none: [s.box("head", (k * 1.9, 28, -4), (1.6, .9, .5), "glow", r=(0, 0, k * 14)) for k in (-1, 1)]
        w = 9.4 if bare else 7.6; top = s.skin("chest") if bare else C; s.box("body", (0, 20.6, 0), (w, 6.2, 4.6), "cloth", fn=top); s.box("body", (0, 15.9, 0), (w - 1.4, 4.6, 4), "cloth", fn=top); s.box("body", (0, 13.6, 0), (w - .6, 1.5, 4.9), "accent", fn=s.plain("accent")); s.box("body", (0, 13.6, -2.6), (1.8, 1.8, .7), "glow", r=(0, 0, 45))
        s.arms(sk if bare else C, sk if bare else C, sk, 4.2 if bare else 3.3, 3.8 if bare else 3); s.legs(s.cloth("pants" if "pants" in s.c else "cloth"), s.cloth("pants" if "pants" in s.c else "cloth"), M if arm else D, 4)
        for q, k in (("r", -1), ("l", 1)):
            if arm:
                for i in range(3): s.box("arm_" + q, (k * (5.9 + .25 * i), 23.8 - i * 1.5, 0), (4.9 - .3 * i, 1.9, 5.6 - .3 * i), "metal", fn=M, r=(0, 0, k * (16 - 4 * i)))
                s.limb(f"arm_{q}_low", (k * 5.8, 16.8, -.2), (k * 5.9, 13.2, -.4), 3.8, 4, "metal", fn=M); s.limb(f"leg_{q}_low", (k * 2, 6.6, -.2), (k * 2, 1.6, -.2), 4, 4.2, "metal", fn=M); s.box(f"leg_{q}_low", (k * 2, 6.7, -2.2), (2.6, 2.4, 1), "accent", fn=s.plain("accent"))
            else: s.box(f"arm_{q}_low", (k * 5.85, 14, -.3), (3.6 + .8 * bool(bare), 2.4, 4 + .6 * bool(bare)), "accent", fn=s.plain("accent"))
        if arm: s.box("body", (0, 20.9, -.2), (8.4, 5.4, 5.4), "metal", fn=M); s.box("body", (0, 21.4, -3), (3.2, 4, 1), "accent", fn=s.plain("accent"), r=(0, 0, 0)); s.box("body", (0, 21.6, -3.5), (1.5, 1.5, .6), "glow", r=(0, 0, 45))
        elif not bare: s.limb("body", (-3, 23.6, -2.2), (2.6, 14.6, -2.7), 1.2, .5, "accent", fn=s.plain("accent"))
        if o.get("skirt"): s.skirt([(13.6, 10.6, 8.2, 6.4), (11, 7.4, 9.6, 8), (7.8, 14 - o["skirt"], 11, 9.4)], C, T)
        else: s.bone("skirt", "body", (0, 13, 0)); [s.limb("skirt", (x, 13.2, z), (x * 1.3, 6.4, z * 1.35), 3.4, .6, "cloth", fn=T) for x, z in ((-2.2, -2.5), (2.2, -2.5), (-2.2, 2.5), (2.2, 2.5))]
        style = o.get("hair", "short")
        if style != "none":
            s.cap(8.8); s.locks([((-.4, 33, -3.6), (-3.2, 29.8, -4.8), 2.2, 1), ((.6, 33, -3.6), (2.2, 30, -4.9), 2, 1), ((2, 33, -3.4), (4.4, 28.6, -4.2), 1.8, 1.2), ((-2.4, 33, -3), (-4.7, 27.4, -3.9), 1.7, 1.3)])
            if style == "short": s.locks([((x, 27, 4.5), (x * 1.3, 23.4, 5.8), 2.4, 1.4) for x in (-2.8, 0, 2.8)] + [((x, 33.2, z), (x * 1.8, 35, z + 2.6), 2, 1.8) for x, z in ((-1.6, 0), (1.4, -.6), (0, 2))])
            if style in ("long", "braid"): [s.chain("hairs_" + q, "head", [(k * 4.3, 28, -2.6), (k * 4.8, 23.6, -3.2), (k * 4.6, 19.6, -3.6)], 1.9, 1.5, .1) for q, k in (("r", -1), ("l", 1))]
            if style == "long": s.chain("hairb", "head", [(0, 28, 4.6), (0, 22.4, 5.4), (0, 17, 6.2), (0, 12, 7.2)], 7.8, 2, .05)
            if style == "braid": s.chain("hairb", "head", [(0, 25, 4.8), (.6, 21.6, 5.8), (-.4, 18.2, 6), (.5, 14.8, 6.6), (-.3, 11.4, 7), (0, 8.4, 7.6)], 3.2, 2.6, .08)
        if o.get("hood"):
            f = s.cloth("cloth", folds=.05); s.box("head", (0, 33, .6), (9.8, 1.8, 9.8), "cloth", fn=f); s.box("head", (0, 28.4, 5.2), (9.4, 9, 1.4), "cloth", fn=f); s.box("head", (0, 32.2, -4.6), (9.6, 2, 1.2), "cloth", fn=T); s.limb("head", (0, 32.6, 4.6), (0, 29.6, 8.4), 5, 3, "cloth", fn=f)
            for k in (-1, 1): s.box("head", (k * 4.7, 28.3, .4), (1.2, 8.8, 9.4), "cloth", fn=f); s.box("head", (k * 4, 28, -4.5), (1.3, 8, 1), "cloth", fn=f)
            s.box("body", (0, 23.4, .2), (10.2, 1.8, 6.2), "cloth", fn=T)
        if o.get("hat"): s.box("head", (0, 33, 0), (13, 1, 13), "cloth", fn=T); s.box("head", (0, 35.2, .2), (8.4, 3.6, 8.4), "cloth", fn=C); s.limb("head", (0, 36.6, .6), (0, 41, 3), 5.4, 5.4, "cloth", fn=C); s.limb("head", (0, 40.6, 2.8), (0, 43, 7), 3, 3, "cloth", fn=C); s.box("head", (0, 34, .2), (8.8, 1.2, 8.8), "accent", fn=s.plain("accent"))
        for k in (-1, 1) if o.get("horns") else (): s.horn("head", (k * 2.4, 32.4, -3), o["horns"], 4, 2, 8, k)
        if o.get("cape"):
            for i in range(4): x = (i - 1.5) * 2.5; s.chain(f"cape{'abcd'[i]}_", "body", [(x, 23.8, 3), (x * 1.15, 17, 4.2), (x * 1.3, 10, 5.4), (x * 1.4, 4 + (i % 2) * 1.6, 6.8)], 2.8, .7, -.06, s.cloth("cape", "accent", 1, .09) if "cape" in s.c else T)
        for side, k in (("r", -1), ("l", 1)) if o.get("wings") else (): s.bird_wing(side, k, (1.8, 20.5, 3.4), o["wings"], .5, 9, 12)
        low = "arm_r_low"; h = np.array((-5.9, 12, -.6)); wp = o.get("weapon")
        if wp == "bow":
            P = [(6.2, y, z) for y, z in ((1.5, 1.5), (4, -1.8), (9, -3.4), (14.6, -3.4), (19.8, -1.8), (22.4, 1.5))]; [s.limb("arm_l_low", P[i], P[i + 1], 1.2, 1.4, "accent", fn=s.plain("accent"), ext=.3) for i in range(5)]; s.limb("arm_l_low", P[0], P[5], .3, .3, "glow"); s.limb("body", (3, 13, 4.4), (-2.6, 23, 4.6), 3, 2.4, "dark", fn=D); [s.limb("body", (-2 - i * .8, 23, 4.6 + i % 2), (-3.2 - i * .8, 26, 4.8 + i % 2), .6, .6, "glow") for i in range(3)]
        if wp in ("lance", "club"):
            v = np.array((-.22, 1, -.2) if wp == "lance" else (-.7, 1, -.45)); v /= np.linalg.norm(v); s.limb(low, h - v * 11, h + v * (14 if wp == "lance" else 6), 1.2, 1.2, "dark", fn=D)
            if wp == "lance": s.limb(low, h + v * 13, h + v * 15, 4.4, 1.6, "accent", fn=s.plain("accent")); s.limb(low, h + v * 14.6, h + v * 21, 2.6, 1, "metal", fn=M); s.limb(low, h + v * 20.6, h + v * 25, 1.4, .8, "metal", fn=M); s.limb(low, h + v * 15, h + v * 22, .7, 1.3, "glow")
            else:
                s.limb(low, h + v * 5, h + v * 12, 3.4, 3.4, "metal", fn=M, round_=True); s.limb(low, h + v * 11, h + v * 21, 4.8, 4.8, "metal", fn=M, round_=True)
                for i in range(10): a = i * 2.4; s.limb(low, h + v * (7 + i * 1.4), h + v * (7.6 + i * 1.4) + np.array((math.cos(a), 0, math.sin(a))) * 3.4, 1, 1, "horn", fn=s.plain("horn"))
        if wp == "book":
            b = s.bone("book", "body", (0, 17, -9)); [s.box(b, (k * 2.9, 17, -9), (5.8, .8, 7.6), "accent", fn=s.plain("accent"), r=(24, 0, k * 14)) for k in (-1, 1)]; [s.box(b, (k * 2.8, 17.8, -9), (5.2, 1, 6.8), "paper", fn=s.plates("paper", 2), r=(24, 0, k * 14)) for k in (-1, 1)]; [s.box(b, (x, 20 + i, -9), (1, 1, .4), "glow", r=(0, 0, 45)) for i, x in enumerate((-1.6, .4, 2))]
        if wp == "cards":
            for i in range(5): a = math.radians(-60 + 30 * i); q = s.bone(f"seal{i + 1}", "body", (math.sin(a) * 11, 19, -6 - math.cos(a) * 4)); p = s.bones[q]["pivot"]; s.box(q, p, (3, 4.4, .4), "paper", fn=s.cloth("paper", "accent", 1, .02, top=True), r=(0, -math.degrees(a), 0)); s.box(q, np.array(p) - (0, 0, .3), (1.2, 1.2, .3), "glow", r=(0, 0, 45))

"""Zepar, sound: the axe is struck on the ground three times like a gong. Each strike sends a ring of sound out and one up his body, and each ring leaves a layer of armour: legs, then body and arms, then head and wings. The gong on his back rings with it.
He is the one of the four with real wings: bat wings, a ring of sound at every beat. Dismissed: one strike, the rings run back in."""
HITS = (FULL + 4, FULL + 17, FULL + 30); STRIKE, HEAT, COOL = HITS[0], (1, .32, .24), .8
layer = (("greave_r", "greave_l", "belt"), ("chest", "gauntlet_l", "gauntlet_r", "vambrace_l", "vambrace_r", "pauldron_l", "pauldron_r"), ("helm", "crest", "horn_l", "horn_r"))
ON = {p: HITS[i] + 1 + k * .7 for i, ps in enumerate(layer) for k, p in enumerate(ps)}; ON["ears"] = 999
WINGS, GONG, LAST = HITS[2] + 6, HITS[2] + 2, OFF + 4
EVERY = (*HITS, BLAST, LAST)
GO = {p: 6 + (2 - i) * 7 + k * .5 for i, ps in enumerate(layer) for k, p in enumerate(ps)}; GO["ears"] = 0
LEAN = 12
def raised(t): return max([window(t, h - 11, h - 3, 7, 3) for h in (*HITS, LAST)] + [window(t, CHARGE, BLAST - 3, 16, 3)])
def jolt(t): return max([clamp(1 - (t - h) / 6) * (t >= h) for h in EVERY])
def pose(limb, t):
    r, e = raised(t), flying(t)
    return limb_pose(limb, t, arm_r=62 * r + 8 * jolt(t) - 26 * e, arm_l=30 * r - 26 * e, out_r=10 * r + 10 * e, out_l=16 * r + 22 * e, nod=-8 * jolt(t) + 5 * r)
def weapon(t): return s.Matrix.Translation(hand(t) + Vector((0, 1.5 * jolt(t), 0))) @ s.R("Y", 140) @ s.R("X", 4 + 14 * flying(t)) @ s.R("Z", 180) @ s.T(0, 3.5, 0)


def new(t, f):
    ringing = max([clamp(1 - (t - h) / 14) * (t >= h) for h in EVERY] + [0])
    gl = .8 + .15 * math.sin(t * .12) + .7 * ringing * abs(math.sin(t * 2.4))
    x, y = (t - HALF) / 9, (t - OFF - 32) / 6
    k = 0 if x <= 0 or y >= 1 else ease(clamp(x)) * (1 - clamp(y) ** 2)
    draw("weapon", weapon(t) @ s.S(max(k, 1e-4)), f, k > .01, 1, max(clamp(1.4 - x) ** 2, ringing * .35, clamp(y + .8)), min(gl, 1.3))
    shiver = lambda amp: s.T(amp * math.sin(t * 7.1), 0, amp * math.cos(t * 6.3))                    # a struck plate trembles
    def arrive(p, limb, base, x): return shiver(.9 * (1 - x)) @ base, 1.5 - .5 * back(x), 1 - x * .3, clamp(x * 4)
    def leave(p, limb, base, y): return shiver(1.1 * y) @ base, 1 + .35 * y, .5 + y * .6, 1 - y ** 2
    wear(t, f, 6, 6, arrive, leave, min(gl, 1.4))
    e, u = flying(t), 1 - clamp((t - OFF - 4) / 7)
    k = back(clamp((t - GONG) / 8)) * u if t > GONG else 0
    draw("backdrop", air(t) @ shiver(.35 * ringing) @ s.T(0, 3, 7.4) @ s.S(max(k, 1e-4)), f, k > .01, 1, ringing * .4 + clamp(1 - (t - GONG) / 10) * .5, min(gl, 1.4))
    k = ease(clamp((t - WINGS + 3) / 9)) * u
    draw("tail", air(t) @ s.T(0, 11, 3) @ s.R("Z", 12 * math.sin(t * .13)) @ s.R("X", 38 + 8 * math.sin(t * .09) + 10 * e) @ s.S(max(k, 1e-4)), f, k > .01, 1, clamp(1 - (t - WINGS) / 10), 1)
    o = back(clamp((t - WINGS) / 12)) * u; q = t * .46
    beat = math.sin(q) * (6 + 24 * e); fold = math.sin(q - .9) * (4 + 20 * e)
    for side, c in ((1, "l"), (-1, "r")):
        m = air(t) @ s.T(side * 1.8, 3, 5.4) @ s.R("Y", -side * (70 - 52 * o)) @ s.R("Z", -side * (-40 + 74 * o + beat)); k = clamp((t - WINGS) / 4) * u; h = clamp(1 - (t - WINGS) / 12) + (1 - u) * .7
        draw("wing_in_" + c, m @ s.S(max(k, 1e-4)), f, k > .01, 1, h, 1); draw("wing_out_" + c, m @ s.T(side * 11, 0, 0) @ s.R("Z", side * (96 - 74 * o - fold)) @ s.S(max(k, 1e-4)), f, k > .01, 1, h, 1)


crimson, coral, white = s.material("crimson", rgb=(1, .07, .1), additive=True, strength=.95), s.material("coral", rgb=(1, .38, .28), additive=True, strength=.9), s.material("white", rgb=(1, .86, .78), additive=True, strength=1.1)
def wave_ring(n, r, w, h):
    """A ring whose bars go up and down like the picture of a sound."""
    return [(m, (b[0], -h * (.35 + .65 * abs(math.sin(i * 1.7) * math.sin(i * .6 + 1))), b[2], b[3], h * (.35 + .65 * abs(math.sin(i * 1.7) * math.sin(i * .6 + 1))), b[5])) for i, (m, b) in enumerate(ring(n, r, w, w, .28))]


def titans_fall():
    """Zepar Fang: a titan's axe made of sound gathers above him, falls when he strikes, and the ground answers in rings as high as he is."""
    drop = lambda t: smooth((t - BLAST + 6) / 6) ** 2
    big, rest = s.load_weapon(did, 2, os.path.join(newdir, "weapons")); bpy.data.objects.remove(rest)
    for o in (big,):
        for mt, k in ((crimson, 1.03), (coral, 1)):
            c = o.copy(); c.data = o.data.copy(); c.data.materials.clear(); c.data.materials.append(mt); c.color = (1, 1, 1, 1); bpy.context.scene.collection.objects.link(c)
            FX.append((c, lambda t, k=k: (s.T(34, -28 + 2 * math.sin(t * .2) * (1 - drop(t)), 12) @ s.R("Z", 150 - 104 * drop(t)), k * (.55 + .45 * ease(clamp((t - CHARGE - 6) / 24))), window(t, CHARGE + 6, BLAST + 1, 20, 9) * .4)))
        bpy.data.objects.remove(o)
    for i in range(6): FX.append((solid(wave_ring(32, 10, .3, 1.2), (white, coral, crimson)[i % 3]), lambda t, i=i: (s.T(0, 20 - 14 * i, 0) @ s.R("Y", (8 if i % 2 else -8) * t), 3.6 - 2.4 * smooth((t - CHARGE - 4 - i * 4) / 14), window(t, CHARGE + 4 + i * 4, CHARGE + 17 + i * 4, 4, 4) * .8)))      # the beat gathers
    for i in range(7): FX.append((solid(wave_ring(56, 10, .3, 2.1 - .18 * i), (white, coral, crimson)[i % 3]), lambda t, i=i: (s.T(0, 22 - 5 * (1 - clamp((t - BLAST - i * 3.4) / 26)), 0) @ s.R("Y", 3 * t), .4 + 7.4 * ease(clamp((t - BLAST - i * 3.4) / 26)), (1 - clamp((t - BLAST - i * 3.4) / 26)) * (.55, .8, .95)[i % 3] * (t > BLAST + i * 3.4))))
    for i in range(16):
        a = i * .4; w = .9 if i % 2 else .55; L = rnd.uniform(26, 58)
        FX.append((boxes("rift", [(5, -.15, -w, L * .6, .15, w), (L * .6, -.12, -w * .5, L, .12, w * .5)], crimson if i % 2 else coral), lambda t, a=a: (s.T(0, 23.8, 0) @ s.R("Y", math.degrees(a)), ease(clamp((t - BLAST) / 6)), window(t, BLAST, BLAST + 26, 1, 14))))
    stone = s.material("stone", rgb=(.11, .1, .12))
    for i in range(34):                                                          # slabs of the ground jump at the blow
        th, r, v, z = rnd.uniform(0, 6.28), rnd.uniform(12, 54), rnd.uniform(1.6, 3.2), rnd.uniform(1, 2.6); b = BLAST + r * .16
        def fn(t, th=th, r=r, v=v, b=b):
            q = t - b; y = v * q - .16 * q * q
            return (s.T(math.cos(th) * r, 24 - y, math.sin(th) * r) @ s.R("Y", th * 57) @ s.R("X", q * 11), 1, 1) if q > 0 and y > 0 else NONE
        o = boxes("slab", [(-z, -z * .5, -z, z, z * .5, z)], stone); o["plain"] = 1; FX.append((o, fn))


def effects():
    summon(white, crimson); titans_fall()
    for j, h in enumerate(HITS):
        for i, mt in enumerate((white, coral, crimson)):                             # out over the ground: three rings, one behind the other, standing up like a voice print
            FX.append((solid(wave_ring(40, 10, .3, 2.4 - i * .4), mt), lambda t, h=h, i=i: (s.T(0, 22.6, 0) @ s.R("Y", 4 * (t - h)), .35 + 3.1 * ease(clamp((t - h - i * 2.2) / 17)), (1 - clamp((t - h - i * 2.2) / 17)) * (.45, .7, .9)[i] * (t >= h + i * 2.2))))
        lo, hi = ((24, 9), (13, -3), (0, -20))[j]                                   # and one up his body, which leaves the layer
        for i, mt in enumerate((white, crimson)):
            FX.append((solid(wave_ring(24, 8.4, .28, 1 + .5 * i), mt), lambda t, h=h, i=i, lo=lo, hi=hi: (s.T(0, lo + (hi - lo) * smooth((t - h - i * 1.5) / 10), 0) @ s.R("Y", -9 * t), 1.15 - .2 * clamp((t - h) / 12), window(t, h + i * 1.5, h + 9 + i, 1.5, 4))))
    for i in range(3):                                                           # dismissed: the rings run inward
        FX.append((solid(wave_ring(40, 10, .3, 2.2 - i * .3), (white, coral, crimson)[i]), lambda t, i=i: (s.T(0, 22.6, 0) @ s.R("Y", -5 * t), 3.2 - 2.9 * smooth((t - LAST - i * 6) / 16), window(t, LAST + i * 6, LAST + 14 + i * 6, 4, 3))))
    for i in range(4):                                                           # the gong's own rings, flat behind him, when it is struck at the end
        FX.append((solid([(s.R("X", 90) @ m, b) for m, b in ring(28, 9, .28, .25, .2)], coral if i % 2 else white), lambda t, i=i: (s.T(0, 3, 9), .8 + 1.9 * ease(clamp((t - GONG - 2 - i * 4) / 15)), (1 - clamp((t - GONG - 2 - i * 4) / 15)) * .8 * (t > GONG + 2 + i * 4))))
    for i in range(6):                                                           # flight: every downbeat pushes a ring of sound under each wing
        side = 1 if i % 2 else -1
        def push(t, i=i, side=side):
            if flying(t) < .35: return NONE
            per = 2 * math.pi / .46; a = ((t + (i // 2) * per / 3 * 0 - per * .25) % per) / per - (i // 2) * .14
            if not 0 < a < 1: return NONE
            p = air(t) @ Vector((side * 19, 6 + 26 * a, 9 + 6 * a))
            return s.T(*p), .35 + .75 * a, (1 - a) * flying(t)
        FX.append((solid(ring(18, 8, .3, .28, .25), (white, coral, crimson)[i // 2]), push))
    for h in HITS: sparks(13, (white, coral), h, h + 1, lambda b: (hand(h).x, 23, hand(h).z), lambda: (rnd.uniform(-1.6, 1.6), rnd.uniform(-2, -.7), rnd.uniform(-1.6, 1.6)), 14, .12, (.2, .5))
    for i in range(10):                                                          # cracks where the axe comes down
        a = i * .63; w = .35 if i % 2 else .5; L = rnd.uniform(5, 11)
        FX.append((boxes("crack", [(0, -.12, -w, L, .12, w)], crimson), lambda t, a=a: (s.T(hand(HITS[0]).x, 23.85, hand(HITS[0]).z) @ s.R("Y", math.degrees(a)), ease(clamp((t - HITS[0]) / 4)), window(t, HITS[0], HITS[2] + 10, 1, 14) * (.45 + .55 * jolt(t)))))

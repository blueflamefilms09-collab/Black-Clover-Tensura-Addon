"""Seven relics made again in Blender after their ORIGINAL looks (owner, 2026-12-26): vassal_book, vassal_fan, vassal_gauntlet, viola_of_moonlit_spirits, wisp_lantern, written_consent, zogratis_hourglass.
python -B relic_redo.py <item> <out dir>      writes <item>.txt / .png / _glow.png there (a preview folder; the port copies them into the mod after the owner's yes)
SIZE: item -> (length in blocks in the hand, point the hand holds (x, y, z), third-person display rotation). Mesh y = up."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.dont_write_bytecode = True
import bl_lib as bl
from bl_lib import rgb
import vassal_a as VA, vassal_b as VB
from vassal_b import box, frame, flat, stroke, ell, dome, glow, prism

SIZE = {"vassal_book": (.62, (-3, 5, 0), (72, 0, 0)), "vassal_fan": (1.05, (0, -8, 0), (72, 0, 0)), "vassal_gauntlet": (0, (0, 0, 0), (0, 0, 0)), "viola_of_moonlit_spirits": (.82, (0, 49, 0), (72, 0, 0)),
        "wisp_lantern": (.55, (0, 47, 0), (72, 0, 0)), "written_consent": (.6, (0, -17, 2.3), (72, 0, 0)), "zogratis_hourglass": (.62, (0, 0, 5), (72, 0, 0))}


def place(path, item):
    """Our own place line: the length in blocks and the point the hand holds."""
    L, g, _ = SIZE[item]; lines = open(path).read().split("\n"); ys = [float(v) for l in lines if l[:2] == "qn" for v in l.split()[3::8]]; k = L / (max(ys) - min(ys)) if L else .011993
    lines = [l for l in lines if not l.startswith(("place", "grip"))]; lines[1:1] = ["place 0.50000 0.10000 90.000 %.6f %.3f" % (k, min(ys)), "gripxyz %.3f %.3f %.3f" % g]
    if item == "zogratis_hourglass": lines = see_through(lines)
    open(path, "w", newline="\n").write("\n".join(lines))


def see_through(lines):
    """Drops the solid copy of the `pane` quads (only their light stays, so the glass is see-through) and rewrites the `# part` index lines."""
    q = [l for l in lines if l[:2] == "qn"]; name = [""] * len(q)
    for l in lines:
        if l.startswith("# part "): _, _, n, f, c = l.split(); name[int(f):int(f) + int(c)] = [n] * int(c)
    keep = [(n, l) for n, l in zip(name, q) if not (n == "pane" and l[3] == "0")]; runs = []
    for i, (n, _) in enumerate(keep):
        if runs and runs[-1][0] == n: runs[-1][2] += 1
        else: runs.append([n, i, 1])
    return [l for l in lines if l and l[:2] != "qn" and not l.startswith("# part")] + [l for _, l in keep] + ["# part %s %d %d" % tuple(r) for r in runs] + [""]


def done(item, out, glw=("FFFFFF", .12, .55, 1.0), **kw):
    bl.finish(item, glow=glw, out_mesh=out, out_skin=out, header_from=os.path.join(bl.MESH_DIR, item + ".txt"), **{"skin": 512, "bake": 1024, "cage": .25, **kw}); place(os.path.join(out, item + ".txt"), item)


def book(out):
    VB.book(dict(out_mesh=out, out_skin=out)); place(os.path.join(out, "vassal_book.txt"), "vassal_book")


def fan(out):
    """The first fan again, but a real folding one: the silver sticks run all the way up between the folds and the spikes round the rim are gone."""
    plate, loft = bl.plate, bl.loft
    def no_teeth(name, *a, **k): return None if name.startswith("fan_tooth") else plate(name, *a, **k)
    def long_ribs(name, rings, *a, **k):
        if name.startswith("fan_rib"):
            c = [sum(r, bl.Vector((0, 0, 0))) / 4 for r in rings]; d = (c[-1] - c[0]).normalized(); far = c[-1] + d * 24.4
            rings = rings[:-1] + [[c[-1] + (p - c[-2]) * .85 for p in rings[-2]], [far + (p - c[-2]) * .7 for p in rings[-2]]]
        return loft(name, rings, *a, **k)
    bl.plate, bl.loft = no_teeth, long_ribs; VA.fan(dict(out_mesh=out, out_skin=out)); place(os.path.join(out, "vassal_fan.txt"), "vassal_fan")


def gauntlet(out):
    """Worn, not held: one unit = 0.184 pixels of the arm (HandWrap). The arm is 21.7 units thick and ends at y = 43.5, so the glove closes round it and the fist sits just past it.
    +x = back of the hand (outward), +z = thumb side (forward)."""
    bl.reset(24)
    lea = bl.mat("lea", rgb(74, 46, 34), rough=.6, bump="leather", bstr=.5, groove=rgb(34, 20, 14), gamount=.6, bevel=.3); st = bl.mat("st", rgb(150, 158, 174), metallic=1, rough=.32, bump="hammer", bstr=.15, bevel=.35)
    dk = bl.mat("dk", rgb(62, 66, 80), metallic=1, rough=.4, bump="hammer", bstr=.18, bevel=.35); bone = bl.mat("bone", rgb(224, 212, 184), rough=.6, bump="grain", bstr=.3, bevel=.4); gold = bl.mat("gold", rgb(226, 172, 74), metallic=1, rough=.28, bevel=.25)
    gem = glow("gem", rgb(250, 140, 30), rgb(255, 150, 30), .8, rough=.1); lit = glow("lit", rgb(255, 170, 60), rgb(255, 160, 40), 1.2)
    def sleeve(n, y0, y1, a, b, m, cap=True): return bl.bevel(bl.loft(n, [bl.ring(y, bl.rrect(w, w, 2.4, 1)) for y, w in ((y0, a), (y1, b))], m, caps=(cap, cap)), .35)
    sleeve("cuff", 0, 4, 15.6, 14.6, bone); sleeve("arm", 3, 34, 13, 12.4, lea)
    for i, (y, w) in enumerate(((5, 14.9), (12, 14.6), (19, 14.2))): sleeve("plate%d" % i, y, y + 6, w, w - .9, dk if i % 2 else st); sleeve("trim%d" % i, y - .4, y + .7, w + .35, w + .35, gold)
    sleeve("strap", 27.2, 31, 13.4, 13.4, lea); box("buckle", (13.2, 26.6, -3), (14.4, 31.6, 3), gold); box("buckle_in", (13.6, 28, -1.6), (14.7, 30.2, 1.6), dk)
    # the hand: palm block, a plate with the stone on its back, four closed fingers in three joints, thumb along the front
    bl.bevel(box("palm", (-13, 33, -13), (13, 47, 13), lea), .8); bl.bevel(prism_x("back", [(34, -11), (34, 11), (44, 12), (48, 9), (48, -9), (44, -12)], 11.6, 15.2, st), .4)
    bl.lathe("bezel", [(6.4, 14.8), (6.4, 16.4), (5.2, 17)], gold, sides=8, origin=(0, 41, 0), axis="x", caps=(True, True)); bl.lathe("stone", [(5, 16.6), (4.4, 18.2), (2.4, 19.2), (.01, 19.4)], gem, sides=8, origin=(0, 41, 0), axis="x", caps=(False, True))
    for k in range(4):
        z = -11.4 + k * 5.8
        bl.bevel(box("knuckle%d" % k, (7.4, 45.6, z), (15, 51.4, z + 5.2), st), .5); bl.bevel(box("finger%d" % k, (-6, 46.6, z + .2), (8, 52, z + 5), dk), .5); bl.bevel(box("tip%d" % k, (-13.4, 38.6, z + .3), (-6.4, 51.2, z + 4.9), st), .5)
        bl.lathe("rivet%d" % k, [(1.3, 14.9), (1.0, 15.8), (.01, 16.1)], gold, sides=6, origin=(0, 48.4, z + 2.6), axis="x", caps=(False, True))
    bl.bevel(box("thumb", (-8, 34, 11.6), (-1, 44, 16), st), .6); bl.bevel(box("thumb2", (-9.6, 42.6, 11.2), (-2.4, 50, 15.2), dk), .6)
    for s in (1, -1): bl.plate("vein%d" % s, [(-5, 8.5), (5, 8.5), (3.6, 9.5), (-3.6, 9.5)], 15.1 if s > 0 else -15.2, 15.2 if s > 0 else -15.1, lit)
    done("vassal_gauntlet", out, budget=2400)


def prism_x(name, yz, x0, x1, m):
    n = len(yz); V = [(x0, y, z) for y, z in yz] + [(x1, y, z) for y, z in yz]
    return bl.obj(name, V, [tuple(range(n)), tuple(range(n, 2 * n))] + [(k, (k + 1) % n, (k + 1) % n + n, k + n) for k in range(n)], m)


def viola(out):
    """A real viola shape: two bouts and a waist, moon-crescent sound holes, black fingerboard, scroll and four pegs, silver inlay; two little moon spirits at its side, the bow behind it."""
    bl.reset(24)
    wood = bl.mat("wood", rgb(78, 40, 58), rough=.32, bump="grain", bstr=.35, groove=rgb(36, 16, 34), gamount=.7, bevel=.2); side = bl.mat("side", rgb(46, 22, 40), rough=.4, bump="grain", bstr=.3, bevel=.2); ebony = bl.mat("ebony", rgb(24, 20, 34), rough=.25, bevel=.15)
    sil = bl.mat("sil", rgb(206, 216, 236), metallic=1, rough=.22, bevel=.12); string = glow("string", rgb(226, 236, 255), rgb(200, 224, 255), .5); moon = glow("moon", rgb(236, 244, 255), rgb(190, 220, 255), 1.1); sp = glow("sp", rgb(150, 210, 255), rgb(120, 200, 255), 1.0); hole = bl.mat("hole", rgb(8, 6, 14), rough=.9, bevel=0); eye = bl.mat("eye", rgb(16, 24, 60), rough=.6, bevel=0)
    half = [(0, 0), (4.5, .3), (8.4, 2.2), (10.4, 6), (10.2, 10.4), (8.2, 13.6), (6.6, 15.6), (6.2, 18.4), (7, 20.4), (8.8, 22.6), (9, 26.4), (7.2, 29.8), (3.6, 31.6), (0, 31.8)]
    o = [(x, y) for x, y in half] + [(-x, y) for x, y in half[-2:0:-1]]; grow = lambda q: [(x * q, 16 + (y - 16) * q) for x, y in o]
    bl.bevel(bl.plate("ribs", grow(.95), -2.4, 2.2, side), .2); bl.bevel(bl.plate("top", o, 2.2, 3.4, wood, part="body"), .35); bl.bevel(bl.plate("back", o, -3.4, -2.4, wood, part="body"), .35)
    for s in (1, -1): VB.ring_line("inlay%d" % s, grow(.86), .34, 3.43 * s, sil)
    for s in (1, -1):                                                          # crescent moons instead of f-holes
        c = [(s * (5 + 2.0 * math.cos(a)), 15 + 3.5 * math.sin(a)) for a in [math.radians(d) for d in range(-100, 101, 20)]] + [(s * (4.7 + .9 * math.cos(a)), 15 + 2.5 * math.sin(a)) for a in [math.radians(d) for d in range(90, -91, -20)]]
        flat("moon_hole%d" % s, c, 3.45, moon)
    flat("star_back", VB.star((0, 16), 5, 2, 8), -3.45, moon)
    bl.bevel(bl.plate("tailpiece", [(-1.4, 1), (1.4, 1), (2.6, 9), (-2.6, 9)], 3.3, 4.6, ebony), .15); bl.bevel(box("bridge", (-3.2, 12.2, 3.3), (3.2, 13.2, 6), sil), .15)
    prism_x("board", [(20.4, 4.2), (54, 3), (54, 1.6), (20.4, 3)], -1.8, 1.8, ebony); bl.bevel(box("neck", (-1.7, 30, -1.6), (1.7, 56, 1.6), side), .3); bl.bevel(box("heel", (-2.2, 29, -2.8), (2.2, 34, 1.6), side), .3)
    bl.bevel(box("pegbox", (-1.9, 54, -1.6), (1.9, 62, 1.8), wood), .3); bl.tube("scroll", [(0, 61, 0), (0, 64.6, -.4), (0, 66.4, 1.8), (0, 64.6, 3.8), (0, 62.8, 2.6), (0, 63.9, 1.6)], 1.7, wood, sides=6, sub=2, taper=(1.8, 1.1))
    for k, y in enumerate((55.6, 57.4, 59.2, 61)): s = 1 if k % 2 else -1; bl.tube("peg%d" % k, [(s * 1.4, y, .2), (s * 4.4, y, .2)], .5, ebony, sides=6, sub=1); bl.bevel(box("pegend%d" % k, (min(s * 4, s * 6), y - 1.1, -.4), (max(s * 4, s * 6), y + 1.1, .8), sil), .2)

    for k in range(4):
        x = -1.35 + .9 * k; bl.tube("string%d" % k, [(x, 8.4, 4.8), (x * 1.1, 12.7, 6.2), (x * .8, 54.4, 3.4)], .17, string, sides=4, sub=1)
    # the bow, laid against the back
    bl.tube("bow_stick", [(9.4, 2, -4.6), (10.6, 26, -4.6), (8.4, 52, -4.6)], .55, wood, sides=6, sub=4); bl.tube("bow_hair", [(12, 3, -4.6), (10, 51.4, -4.6)], .28, string, sides=4, sub=1); bl.bevel(box("frog", (9, 1, -5.4), (12.8, 5, -3.8), ebony), .2)
    # two small moon spirits: round head, pointed tail, two eyes
    for k, (x, y, r, t) in enumerate(((-13.4, 25, 2.7, -1), (13.4, 37, 2.2, 1))):
        bl.lathe("spirit%d" % k, [(.01, -r), (r * .7, -r * .72), (r, 0), (r * .8, r * .6), (r * .45, r * 1.25), (.01, r * 2.1)], sp, sides=8, origin=(x, y, 0))
        for e in (1, -1): box("eye%d%d" % (k, e), (x + e * r * .4 - .28, y - .5, r * .8), (x + e * r * .4 + .28, y + .55, r * 1.02), eye)
    done("viola_of_moonlit_spirits", out, ("CFE6FF", .1, .55, 1.0), budget=2600)


def lantern(out):
    """The old iron cage lantern, bigger and hanging by its ring: six posts, a tiled roof, and a wisp of pale fire with eyes inside."""
    bl.reset(24)
    iron = bl.mat("iron", rgb(74, 78, 92), metallic=.9, rough=.42, bump="hammer", bstr=.3, groove=rgb(26, 28, 36), gamount=.7, bevel=.3); pale = bl.mat("pale", rgb(130, 138, 156), metallic=1, rough=.35, bevel=.25)
    w = glow("wisp", rgb(90, 226, 210), rgb(90, 240, 220), .9); core = glow("core", rgb(226, 255, 250), rgb(220, 255, 250), 1.2); eye = bl.mat("eye", rgb(10, 50, 60), rough=.7, bevel=0)
    H = math.pi / 6
    def hexa(n, prof, m, **k): return bl.bevel(bl.lathe(n, prof, m, sides=6, **k), .25)
    hexa("base", [(10, 0), (10.6, 1), (10.6, 3), (8.6, 4.4)], iron); hexa("foot", [(8, -1.6), (8, 0)], pale); hexa("tray", [(6.4, 4.4), (5.4, 5.8)], pale)
    for k in range(6):
        a = k * math.pi / 3; x, z = 8.6 * math.cos(a), 8.6 * math.sin(a); bl.lathe("post%d" % k, [(.95, 4), (.7, 14), (.95, 26)], iron, sides=4, origin=(x, 0, z)); bl.lathe("knot%d" % k, [(.8, 13.6), (1.5, 14.6), (.8, 15.6)], pale, sides=6, origin=(x, 0, z))
    hexa("eave", [(9.4, 25.6), (11.8, 26.4), (11.8, 27.4)], pale); hexa("roof", [(11.2, 27.4), (7.4, 31.4), (6.6, 31.6), (3.4, 35.6), (2.2, 36)], iron); hexa("cap", [(2.6, 36), (2.6, 37.4), (1.4, 38.6)], pale)
    VB.band("ring", (0, 42.6, 0), 4.6, 4.6, [(-.8, -.8), (.8, -.8), (.8, .8), (-.8, .8)], iron, n=12)
    bl.lathe("wisp", [(.01, 7.4), (3.6, 8.6), (5.2, 11.6), (4.6, 14.6), (2.8, 17.6), (1.7, 20), (.01, 23.6)], w, sides=8); bl.lathe("wisp_curl", [(.01, 15.4), (1.5, 17), (1.0, 18.8), (.01, 21.4)], w, sides=6, origin=(3.2, 0, 0), part="wisp")
    dome("glow_face", 3.2, 1.2, core, (0, 11.4, 4.3), axis="z", sides=8, steps=2)
    for e in (1, -1): box("eye%d" % e, (e * 1.5 - .5, 10.8, 4.8), (e * 1.5 + .5, 12.6, 5.9), eye)
    done("wisp_lantern", out, ("DFFFF8", .1, .5, 1.0))


def consent(out):
    """The old parchment between two rolls: turned wooden rods with gold knobs, a sheet that curves out of the rolls, lines of ink, a signature and the red wax seal on its ribbon."""
    bl.reset(24)
    par = bl.mat("par", rgb(232, 214, 172), rough=.85, bump="leather", bscale=.5, bstr=.3, groove=rgb(186, 156, 104), gamount=.5, bevel=0); roll = bl.mat("roll", rgb(214, 190, 142), rough=.8, bump="brushed_x", bstr=.3, groove=rgb(166, 132, 84), gamount=.5, bevel=.2)
    wood = bl.mat("wood", rgb(96, 54, 30), rough=.5, bump="brushed_x", bstr=.3, bevel=.2); gold = bl.mat("gold", rgb(232, 180, 78), metallic=1, rough=.28, bevel=.2); ink = bl.mat("ink", rgb(40, 26, 40), rough=.9, bevel=0); wax = bl.mat("wax", rgb(196, 26, 40), rough=.35, bevel=.3); wax2 = bl.mat("wax2", rgb(240, 90, 90), rough=.4, bevel=0); rib = bl.mat("rib", rgb(140, 16, 32), rough=.6, bevel=.1)
    Y = [-14.4, -13, -10, 0, 10, 13, 14.4]; Z = [-1.0, .3, .9, 0, .9, .3, -1.0]
    bl.loft("sheet", [[bl.Vector((x, y, z + t)) for x, t in ((-13, -.18), (13, -.18), (13, .18), (-13, .18))] for y, z in zip(Y, Z)], par)
    for s in (1, -1):
        bl.lathe("roll%d" % s, [(2.4, -13.4), (2.4, 13.4)], roll, sides=10, origin=(0, s * 15.6, -.6), axis="x"); bl.lathe("rod%d" % s, [(1.2, -16), (1.2, 16)], wood, sides=8, origin=(0, s * 15.6, -.6), axis="x")
        for e in (1, -1): bl.lathe("knob%d%d" % (s, e), sorted([(1.7, e * 15.4), (2.5, e * 16.6), (2.1, e * 18), (.4, e * 18.8)], key=lambda p: p[1]), gold, sides=8, origin=(0, s * 15.6, -.6), axis="x")
    zz = lambda y: float(np.interp(y, Y, Z))
    bl.text("title", "CONSENT", 3.0, ink, (0, 10.4, zz(10.4) + .24), spacing=1.1)
    for r, y in enumerate((7.4, 5.2, 3, .8, -1.4, -3.6)):
        x = -10.4; k = r * 3
        while x < 9.6 - (r == 5) * 7:
            L = 1.6 + (k * 7 % 5) * .8; stroke("ink%d_%d" % (r, k), (x, y), (min(x + L, 10.4), y), .5, zz(y) + .24, ink); x += L + .9; k += 1
    sig = [(-10, -9), (-8.6, -6.6), (-7.8, -9.4), (-6.4, -7.4), (-5.2, -9), (-3.6, -7.8), (-2, -8.8), (.6, -8)]; [stroke("sig%d" % i, p, q, .4, .95, ink) for i, (p, q) in enumerate(zip(sig, sig[1:]))]; stroke("sigline", (-10.4, -10.4), (1.6, -10.4), .22, .95, ink)
    for s, dx in ((1, 1.6), (2, -1.8)): bl.plate("ribbon%d" % s, [(6.2 + dx - 1.3, -8), (6.2 + dx + 1.3, -8), (6.2 + dx * 1.7 + 1.3, -13.6), (6.2 + dx * 1.7, -12.4), (6.2 + dx * 1.7 - 1.3, -13.6)], 1.1 + .1 * s, 1.5 + .1 * s, rib)
    bl.lathe("seal", [(4.2, .7), (4.4, 1.6), (3.5, 2.4), (3.1, 2.0), (.01, 2.0)], wax, sides=10, origin=(6.4, -7.6, 0), axis="z"); flat("seal_mark", VB.star((6.4, -7.6), 2.4, 1.0, 4), 2.04, wax2)
    done("written_consent", out, cage=.35)


BULB = [(1.1, 0), (1.1, .8), (2.4, 1.8), (2.4, 3.4), (4.4, 4.4), (4.4, 6.4), (6.4, 7.4), (6.4, 9.6), (7.6, 10.6), (7.6, 14)]        # the stepped glass of the first model, half of it


def hourglass(out):
    """The first hourglass: square gold plates, four dark posts, the stepped blue glass, the pink crystal. The glass is a shell with real room inside: `pane` is drawn as light only (see-through),
    `rim` is solid; the sand is its own set of parts (sandA0..9 above the neck, sandB0..9 below, stream) so that the game can lower and raise it and turn the whole thing over."""
    bl.reset(24)
    gold = bl.mat("gold", rgb(240, 186, 72), metallic=1, rough=.28, bump="hammer", bstr=.12, bevel=.3); deep = bl.mat("deep", rgb(150, 96, 30), metallic=1, rough=.4, bevel=.2); wood = bl.mat("wood", rgb(84, 50, 26), rough=.5, bump="grain", bstr=.4, groove=rgb(40, 22, 12), gamount=.7, bevel=.2)
    rim = bl.mat("rim", rgb(168, 210, 240), rough=.15, metallic=.2, bevel=.05); pane = glow("pane", rgb(60, 110, 150), rgb(70, 130, 180), .34); pink = glow("pink", rgb(255, 120, 200), rgb(255, 110, 200), .7, rough=.1); sand = glow("sand", rgb(250, 192, 80), rgb(255, 176, 56), .32, rough=.9); lit = glow("lit", rgb(255, 150, 220), rgb(255, 120, 210), 1.0)
    for s in (1, -1):
        y = lambda a, b: (min(s * a, s * b), max(s * a, s * b))
        for n, a, b, w, m in (("plate", 15.2, 18, 11.4, gold), ("step", 14, 15.2, 9.4, deep), ("lip", 18, 19, 9.6, deep)): p, q = y(a, b); bl.bevel(box("%s%d" % (n, s), (-w, p, -w), (w, q, w), m), .35)
        for i, (x, z) in enumerate(((1, 1), (1, -1), (-1, 1), (-1, -1))): p, q = y(12.6, 14.6); bl.bevel(box("socket%d%d" % (s, i), (x * 9 - 1.9, p, z * 9 - 1.9), (x * 9 + 1.9, q, z * 9 + 1.9), gold), .25)
        for f in range(4):                                                        # a small clover-pink stone in the middle of every plate edge
            a = f * math.pi / 2; c, d = math.cos(a), math.sin(a); g = bl.gem("edge%d%d" % (s, f), 1.0, lit, sides=4, depth=.4, crown=.3); bl.move(g, (0, 0, 11.3)); bl.move(g, (0, s * 16.6, 0), (0, math.degrees(a), 0))
        R = 8
        bl.loft("pane%d" % s, [[bl.Vector((r * math.cos(k * math.pi / 4 + math.pi / 8) * 1.06, s * h, r * math.sin(k * math.pi / 4 + math.pi / 8) * 1.06)) for k in range(R)] for r, h in BULB], pane, caps=(False, False), part="pane")
        for i, (r, h) in enumerate(BULB[1::2]):                                  # solid rings where the glass steps out: its outline stays readable
            VB.band("rim%d%d" % (s, i), (0, s * (h + .5 * (i < 4)), 0), r * 1.08, r * 1.08, [(-.22, -.22), (.22, -.22), (.22, .22), (-.22, .22)], rim, n=8, plane="xz", part="rim")
    for i, (x, z) in enumerate(((1, 1), (1, -1), (-1, 1), (-1, -1))): bl.lathe("post%d" % i, [(1.2, -13), (1.2, -5), (1.7, -2), (1.7, 2), (1.2, 5), (1.2, 13)], wood, sides=6, origin=(x * 9, 0, z * 9)); bl.lathe("ringp%d" % i, [(2.0, -.8), (2.0, .8)], gold, sides=6, origin=(x * 9, 0, z * 9))
    bl.lathe("crystal", [(1.6, 19), (3.0, 20.6), (2.2, 23), (.01, 25)], pink, sides=6)
    rad = lambda h: float(np.interp(h, [b for _, b in BULB], [a for a, _ in BULB])) * .93
    for s, n in ((1, "sandA"), (-1, "sandB")):                                    # ten slices in each bulb
        for k in range(10):
            a, b = .6 + k * 1.24, .6 + (k + 1) * 1.24; p = sorted([(rad(a + .04), s * a), (rad(b - .04), s * b)], key=lambda q: q[1]); bl.lathe("%s%d" % (n, k), p, sand, sides=8)
    bl.lathe("stream", [(.5, -13.6), (.5, 1)], sand, sides=4)
    done("zogratis_hourglass", out, ("FFFFFF", .1, .75, 1.0), budget=2600)


import numpy as np
if __name__ == "__main__":
    os.makedirs(sys.argv[2], exist_ok=True)
    dict(vassal_book=book, vassal_fan=fan, vassal_gauntlet=gauntlet, viola_of_moonlit_spirits=viola, wisp_lantern=lantern, written_consent=consent, zogratis_hourglass=hourglass)[sys.argv[1]](sys.argv[2])

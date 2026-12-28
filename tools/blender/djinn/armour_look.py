"""A Blender-made set (armour_<id>.py) on a player, lit like the game lights it: python armour_look.py -- <djinn> <set dir> <weapon dir> <out dir> [views 0-3] [set tag, b or n]. Offline preview, not the game.
Views: 0 front, 1 back, 2 the head and chest close up, 3 half equip (main arm, brow and weapon only)."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bpy
import stage as s
did, sets, weap, out = sys.argv[sys.argv.index("--") + 1:][:4]
more = sys.argv[sys.argv.index("--") + 5:]
views, tag = [int(c) for c in (more or ["0123"])[0]], more[1] if len(more) > 1 else "b"
sc = s.reset(900, 1100); sc.eevee.taa_render_samples = 16; sc.eevee.use_shadows = False
img = lambda n: bpy.data.images.load(os.path.join(sets, did + n))
body, glow = s.material("b", img(f"_{tag}_armor.png")), s.material("g", img(f"_{tag}_armor_glow.png"), additive=True, strength=.55)
skin = s.material("skin", rgb=(.42, .23, .14)); hair = s.material("hair", rgb=(.05, .1, .32) if did == "baal" else (.07, .045, .035)); cloth = s.material("cloth", rgb=(.06, .06, .085)); eye = s.material("eye", rgb=(.85, .9, 1)); pupil = s.material("pupil", rgb=(.02, .12, .4))


REST = {"valefor": 4, "vepar": 4, "crocell": 0, "furfur": 4, "paimon": 3, "vassago": 6, "agares": 6, "barbatos": 5, "gusion": 0, "belial": 3, "dantalion": 0, "glasya_labolas": 5, "alloces": 4, "marchosias": 4, "sitri": 0, "bifron": 5, "bael": 0, "shax": 2, "buer": 0, "andrealphus": 5, "kimaris": 6, "amdusias": 3, "decarabia": 3, "seere": 4, "andromalius": 5, "haagenti": 4, "furcas": 0, "balam": 5, "camio": 3, "murmur": 3}                      # links of the tail (DjinnLook.Style)


def box(b, mat):
    (x0, y0, z0, x1, y1, z1) = b
    P = lambda *i: [((x0, x1)[i[k]], (y0, y1)[i[k + 1]], (z0, z1)[i[k + 2]], 0, 0) for k in range(0, 12, 3)]
    return s.quad_object("box", [P(0,0,0, 1,0,0, 1,1,0, 0,1,0), P(1,0,1, 0,0,1, 0,1,1, 1,1,1), P(0,0,1, 0,0,0, 0,1,0, 0,1,1), P(1,0,0, 1,0,1, 1,1,1, 1,1,0), P(0,0,1, 1,0,1, 1,0,0, 0,0,0), P(0,1,0, 1,1,0, 1,1,1, 0,1,1)], mat)


def person():
    for limb, b in s.LIMBS.items(): s.put(box(b, skin if limb == "head" else cloth), s.pose(limb, 0), 1)
    h = s.pose("head", 0)
    s.put(box((-4.1, -8.1, -4.1, 4.1, -6, 4.1), hair), h, 1); s.put(box((-4.1, -8.1, -1, 4.1, 0, 4.1), hair), h, 1)
    for x in (-1, 1): s.put(box((min(x, x * 3), -4.2, -4.08, max(x, x * 3), -3, -4), eye), h, 1); s.put(box((min(x, x * 2), -4.2, -4.12, max(x, x * 2), -3, -4), pupil), h, 1)


def add(piece, m):
    for o in s.load_piece(tag + "_" + did, piece, body, glow, sets):
        g = "_2" in o.name[-6:]; s.put(o, m, 1, 1, .9 if g else 1, additive=g)


def wear(half):
    person()
    for p, (limb, *_r) in s.PLACE.items():
        if not os.path.exists(os.path.join(sets, "djinn", tag + "_" + did, p + ".txt")): continue
        if not half or p == "crest" or p.endswith("_r") and limb == "armR": add(p, s.pose(limb, 0))
    hold = s.Matrix.Translation((s.pose("armR", 0) @ s.T(-1, 10.5, -1)).translation) @ s.R("Z", -14) @ s.R("X", 4) @ s.R("Z", 180)
    line = {t[0]: list(map(float, t[1:4 if t[0] == "gripxyz" else 6])) for t in map(str.split, open(os.path.join(weap, "djinn_weapon_%s.txt" % did))) if t and t[0] in ("place", "gripxyz")}
    size = line["place"][3] * 16 * .85 / .9375                                   # as long as the game shows it (item cube, third person scale, player scale)
    for o in s.load_weapon(did, size, weap): s.put(o, hold @ s.Matrix.Translation((0, -line["gripxyz"][1] * size, 0)), 1, additive=o.name.startswith("weapon_2"))
    if half: return
    b = s.pose("body", 0); more = {"amon": [("cloak_a", s.T(0, .6, 3) @ s.R("X", 8)), ("cloak_b", s.T(0, .6, 3) @ s.R("X", 8) @ s.T(0, 11, 0) @ s.R("X", 6))],
        "focalor": [("feather", s.T(q * (3.5 + k * 1.1), 2 - k * .3, 5 + k * .5) @ s.R("Z", q * (126 + k * 8)) @ s.R("Y", q * -14) @ s.T(0, -3, 0) @ s.S(1 - .05 * abs(k - 2))) for q in (1, -1) for k in range(7)],
        "zagan": [("backdrop", s.T(0, 1, 5))], "zepar": [("tail", s.T(0, 11, 3) @ s.R("X", 38))]}.get(did, [])          # the places of the game's own acts (new_look.py); what only passes while he arrives is left out
    if did == "zepar":
        for q, c in ((1, "l"), (-1, "r")): m = s.T(q * 1.8, 3, 2.6) @ s.R("Y", -q * 20) @ s.R("Z", -q * 30); more += [("wing_in_" + c, m), ("wing_out_" + c, m @ s.T(q * 11, 0, 0) @ s.R("Z", q * 22))]
    if did in REST:                                                             # a Djinn without an act of its own: placed as DjinnArmorLayer does (wings, tail, back piece)
        more = [("backdrop", s.T(0, -2, 5.5)), ("mantle", s.T(0, 0, 0)), ("halo", s.T(0, -12.5, 0) @ s.R("X", 180))]
        for q, c in ((1, "l"), (-1, "r")): m = s.T(q * 1.8, 3, 2.6) @ s.R("Y", -q * 20) @ s.R("Z", -q * 36); more += [("wing_in_" + c, m), ("wing_out_" + c, m @ s.T(q * 11, 0, 0) @ s.R("Z", q * 62))]
        more += [("arm2_" + c, s.T(4.2 * q, 6.5, -.8) @ s.R("Z", -22 * q) @ s.R("X", -14)) for q, c in ((1, "l"), (-1, "r"))]
        m = s.T(0, 10.5, 2.2) @ s.R("X", -18)
        for i in range(REST[did]): k = 1 - i * .1; m = m @ s.R("Y", 9 * (-1) ** (i // 2)) @ s.R("X", 5); more.append(("tail_seg", m @ s.S(k))); m = m @ s.T(0, 0, 6 * k)
        more.append(("tail_tip", m @ s.S(.55)))
    for p, m in more:
        if os.path.exists(os.path.join(sets, "djinn", tag + "_" + did, p + ".txt")): add(p, b @ m)
    if did != "baal": return
    m = s.T(0, 10.5, 2.2) @ s.R("X", -18)                                       # the tail as DjinnArmorLayer hangs it, five links
    for i in range(5):
        k = 1 - i * .1; m = m @ s.R("Y", 9 * (-1) ** (i // 2)) @ s.R("X", 5); add("tail_seg", m @ s.S(k)); m = m @ s.T(0, 0, 6 * k)
    add("tail_tip", m @ s.S(.55))


os.makedirs(out, exist_ok=True)
for v in views:
    for o in list(sc.collection.objects): bpy.data.objects.remove(o)
    wear(v == 3)
    k = 1.22
    s.camera(*((118 * k, 14, -2, 24), (128 * k, 20, -4, 180 - 34), (48, 5, 0, 24), (118, 14, -2, 24))[v], lens=(70, 70, 60, 70)[v])
    sc.render.filepath = os.path.join(out, f"{did}_{v}.png"); bpy.ops.render.render(write_still=True)

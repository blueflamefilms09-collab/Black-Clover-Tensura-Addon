"""Ironvine Duelist, new look (PREVIEW, not in the mod): skin, hair, armour, coat, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/
The turned-cube kit (strap, path, save) is the one of ../../heavenpiercer/source/build_look.py (read, not changed). The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* are the moving groups."""
import importlib.util, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model"); _s = importlib.util.spec_from_file_location("hp_kit", os.path.join(HERE, "..", "..", "heavenpiercer", "source", "build_look.py")); hp = importlib.util.module_from_spec(_s); _s.loader.exec_module(hp)
from skin_kit import Skin
from heads import paint_head
hp.OUT = OUT; hp.CRYSTAL, hp.LIGHT = [], ["#fdf6e4"]                     # the only light on the body: the gleam in the ear leaf and on the clasp
M = {"s": ["#4a2a25", "#653b31", "#805041", "#996551", "#b4806a"], "h": ["#10121d", "#191d2c", "#252b3e", "#354057", "#505f7c"], "t": ["#13242f", "#1b3543", "#254858", "#315f70", "#447a8b"], "p": ["#434b5f", "#647087", "#8c98ae", "#b6c1d2", "#e2e9f2"],
     "w": ["#9092aa", "#b3b6ca", "#d2d5e2", "#e9ebf3", "#fbfcff"], "r": ["#3f4059", "#54556f", "#6b6c87", "#83849d", "#9c9db3"], "b": ["#241a20", "#3b2b2d", "#573c3a", "#74544c", "#967465"], "k": ["#12131b", "#1c1f2a", "#2a2e3d", "#3b4154", "#535c74"]}
FLAT = {**dict(zip("01234", ("#2f3646", "#4a566a", "#718097", "#a0afc3", "#dce5ef"))), "V": "#2c3340", "v": "#4c5668", "l": "#8fb3b0", "L": "#cfe4e1", "g": "#4f7a7a", "*": "#fdf6e4",                                   # steel, iron vine, silver-green leaf, gleam
        "D": "#141826", "M": "#20283a", "N": "#2e384f", "S": "#43516e", "a": "#3f4d63", "c": "#64748a", "e": "#8d9cae", "f": "#b7c4cf", "i": "#dfe8ec",                          # hair: black-blue, then through slate to the silver of the long braid
        "q": M["t"][0], "u": M["t"][1], "T": M["t"][2], "U": M["t"][3], "W": M["w"][3], "X": M["w"][1], "Y": M["w"][4], "B": M["b"][1], "C": M["b"][3], "K": M["k"][1], "J": M["k"][3]}
hp.MATS.clear(); hp.MATS.update(M); hp.MATS.update({a: [c] * 5 for a, c in FLAT.items()})
EYE = ("#a35a22", "#f0b25c", "#0e0f18")

# ------------------------------------------------------------------ skin
def skin():
    s = Skin(M, slim=True); paint_head(s, "folgen", *EYE, "#b9a9a6"); F = lambda x, y, c: s.px("head", "front", x, y, c)
    for y in range(8):                                                                 # a clean face; the hair is combed up to the crown braid and parted in the middle
        for x in range(8):
            hair = y == 0 or y == 1 and x not in (3, 4) or y in (2, 3) and x in (0, 7)
            if hair: F(x, y, ("h", (1, 2, 3, 1, 1, 3, 2, 1)[x]))
            elif y not in (3, 4, 5) or x in (0, 3, 4, 7): F(x, y, ("s", 2 if x in (0, 7) or y in (1, 7) else 3))
            s.px("head", "front", x, y, ("h", 2 + (x in (1, 6))) if y == 0 or y == 1 and x not in (3, 4) or y == 2 and x in (0, 1, 6, 7) else None, over=True)
    for x in (1, 2, 5, 6): F(x, 2, ("s", 2)) if x in (1, 6) else F(x, 2, ("s", 3))
    F(0, 3, ("h", 0)); F(7, 3, ("h", 0)); F(3, 6, ("s", 1)); F(4, 6, ("s", 1))                                                        # the lash runs out into the hair: a sharp eye; a small firm mouth
    for f, ear in (("right", 5), ("left", 2)):
        for x in range(8):
            for y in range(8):
                u = x if f == "right" else 7 - x; hair = y < (8, 8, 7, 7, 6, 4, 4, 3)[u]; s.px("head", f, x, y, ("h", (1, 2, 3, 2, 1, 2, 3, 1)[(u + y // 2) % 8]) if hair else ("s", 2 if u > 5 else 1)); s.px("head", f, x, y, ("h", (2, 3, 1, 3)[(u + y // 2) % 4]) if hair and y < 5 and u < 7 and (u + y) % 4 else None, over=True)
        s.px("head", f, ear, 4, ("s", 3)); s.px("head", f, ear, 5, ("s", 2))
    for x in range(8):
        for y in range(8):
            u = min(x, 7 - x); s.px("head", "back", x, y, ("h", 1 + (u + y // 2) % 3 // 1 if y < 7 else 0)); s.px("head", "back", x, y, ("h", 2 + (u + y // 2) % 2) if y < 6 and (u + y) % 3 else None, over=True)
            s.px("head", "top", x, y, ("h", 0 if x in (3, 4) and y > 2 else 1 + (u + y // 3) % 3)); s.px("head", "top", x, y, None, over=True)
    # the coat, dark teal, over a white shirt and pale trousers; plates are cubes, only what lies flat is painted
    T = "tttt|tttwwttt|tttt|tttttttt"; s.strip("body", [T.replace("tttwwttt", "tttssttt")] + [T] * 9 + ["rrrr|rrrrrrrr|rrrr|rrrrrrrr"] * 2, seed=3, folds=.22); s.cap("body", "top", ["tttttttt"] * 3 + ["tttsstt" + "t"]); s.cap("body", "bottom", ["rrrrrrrr"] * 4)
    N = "....|........|....|........"; s.strip("body", ["pppp|ttt..ttt|pppp|pppppppp"] + [N] * 8 + ["bbbb|bbbbbbbb|bbbb|bbbbbbbb"] + [N] * 2, over=True, seed=9)
    A, G, E3 = "tttt|ttt|tttt|ttt", "kkkk|kkk|kkkk|kkk", "....|...|....|..."
    for a in ("arm_r", "arm_l"): s.strip(a, [A] * 8 + [G] * 4, seed=5, folds=.26, mirror=False); s.cap(a, "top", ["ttt"] * 4, mirror=False); s.cap(a, "bottom", ["kkk"] * 4, mirror=False)
    for a in ("arm_r", "arm_l"):
        for f, w in (("front", 3), ("back", 3), ("right", 4), ("left", 4)):
            for x in range(w): s.px(a, f, x, 11, ("k", 2 - x % 2)); s.px(a, f, x, 10, ("k", 3 if x % 2 else 2)); s.px(a, f, x, 9, ("k", 1))
        s.strip(a, [E3] * 4 + [A] + [E3] * 7, over=True, seed=6, lift=1, mirror=False)
    R, K = "rrrr|rrrr|rrrr|rrrr", "kkkk|kkkk|kkkk|kkkk"
    s.strip("leg_r", [R] * 6 + [K] * 6, seed=8, folds=.24); s.cap("leg_r", "top", ["rrrr"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    M0 = "....|....|....|...."; s.strip("leg_r", [M0] * 3 + ["bbbb|bbbb|bbbb|bbbb"] + [M0] * 8, over=True, seed=12, mirror=False); s.px("leg_r", "front", 1, 3, ("p", 4), over=True); s.px("leg_r", "front", 2, 3, ("p", 2), over=True)      # one thigh strap with a buckle, as on the card
    s.strip("leg_l", ["....|....|....|...."] * 11 + ["kkkk|kkkk|kkkk|kkkk"], over=True, seed=13, mirror=False)
    s.save(os.path.join(OUT, "ironvine.png"))

# ------------------------------------------------------------------ art
sheet, four = hp.sheet, hp.four
def lock(e, c, hi, cut=0, flip=False, shine=True):
    """a lock of hair: dark edges, a lighter middle, one short light band, a slanted point"""
    def fn(w, h, d):
        R = [[(c if (0 < x < w - 1 or w < 3 and x == 0) else e) for x in range(w)] for _ in range(h)]
        if shine and h > 3:
            R[1][w // 2] = R[2][w // 2] = hi
        for x in range(w):
            for y in range(h - min(h - 1, round(cut * x / max(1, w - 1))), h): R[y][x] = "."
        return sheet(["".join(r[::-1] if flip else r) for r in R], d, e)
    return fn
def plait(e, c, hi, flip=False):
    """one turn of a braid: a rounded lump, light where it swells, dark in the slanted seam below it"""
    def side(w, h):
        R = [[c] * w for _ in range(h)]; R[-1] = [e] * w; R[-2][w - 1 if flip else 0] = e; R[0][0 if flip else w - 1] = hi
        for x in range(1, w - 1): R[min(1, h - 2)][x] = R[0][x] = hi
        return ["".join(r) for r in R]
    return lambda w, h, d: {"front": side(w, h), "back": side(w, h), "left": side(d, h), "right": side(d, h), "top": [c * w] * d, "bottom": [e * w] * d}
def plate(rows, side=None, back=None, top="3", bottom="0"):
    """a steel plate from its front picture; the sides repeat the outer column unless given"""
    return lambda w, h, d: {"front": rows, "back": back or [r[::-1] for r in rows], "left": side or [r[-1] * d for r in rows], "right": [r[::-1] for r in side] if side else [r[0] * d for r in rows], "top": [top * w] * d, "bottom": [bottom * w] * d}
def coat(w, h, d, miss, vine, edge, top=False, end=False):
    """a length of the coat: teal cloth, silver edge on the open side (edge: l / r / None), a stem with leaves, a hem cut on the slant. Outside = the back picture of the cube"""
    def face(outer):
        R = [[("T", "U", "T", "u", "T", "U")[(x + (y > h // 2)) % 6] if outer else "qu"[x % 2] for x in range(w)] for y in range(h)]
        if outer:
            for x, y, m in vine: 
                if x < w and y < h: R[y][x] = m
        if edge: 
            for y in range(h): R[y][0 if edge == "l" else w - 1] = "2" if y % 4 else "3"
        if end:
            for x in range(w):
                e = h - 1 - miss[x]; R[e][x] = "3" if outer else "1"
                for y in range(e + 1, h): R[y][x] = "."
        return ["".join(r) for r in R]
    o, i = face(True), face(False); return {"front": [r[::-1] for r in i], "back": o, "left": [r[0] * d for r in o], "right": [r[-1] * d for r in o], "top": ["u" * w] * d, "bottom": ["q" * w] * d if not end else None}
STEM = [*((2, y, "g") for y in range(1, 6)), (1, 1, "L"), (3, 2, "L"), (1, 3, "L"), (3, 4, "L")]

def parts():
    P = (0, 24, 0); H = "x_head"; a = hp.Kit({H: (None, P, ""), "sway_earring": (H, (4.6, 26.4, -.4), ""), "sway_braid_1": (H, (2.2, 25.8, 4.2), ""), "sway_braid_2": ("sway_braid_1", (8.0, 20.8, 7.0), ""), "sway_braid_3": ("sway_braid_2", (9.6, 15.0, 7.4), "")})
    # ---- the crown: one thick braid laid over the head from ear to ear, behind the parting
    C = [(-4.9, 26.8, 1.6), (-5.4, 29.6, .9), (-4.6, 32.2, .2), (-2.0, 33.6, -.2), (.9, 33.9, .2), (3.6, 33.2, -.1), (5.3, 31.0, .5), (5.2, 27.6, 1.5)]
    for i in range(7):
        p, q = C[i], C[i + 1]; m = ((p[0] + q[0]) / 2, (p[1] + q[1]) / 2 - 29); a.strap(H, (p[0], p[1], p[2] - .35 * (-1) ** i), (q[0], q[1], q[2] + .35 * (-1) ** i), 4, 2, plait("D", "M", "S" if 1 < i < 5 else "N", i % 2 == 0), (m[0], m[1], .25 * (-1) ** i), over=.8, seed=i)
    # ---- parted fringe: swept off the brow, a long lock beside each cheek, one thin one that never reaches the eye
    for s in (-1, 1):
        a.strap(H, (s * .2, 32.5, -4.3), (s * 3.9, 29.9, -5.0), 3, 1, lock("D", "N", "S", 0, s > 0), (s * .2, .15, -1), seed=11)
        a.strap(H, (s * 4.2, 31.0, -4.4), (s * 5.4, 24.6, -4.6), 2, 1, lock("D", "M", "S", 2, s > 0), (s * .8, 0, -1), seed=12)
    a.strap(H, (-.5, 32.4, -4.7), (-2.6, 29.3, -5.3), 1, 1, lock("N", "N", "S", 0), (0, 0, -1), seed=13)
    # ---- silver leaves pinned to the braid over both ears
    for s in (-1, 1):
        for y, L in ((29.8, 3.6), (27.4, 3.0)): a.strap(H, (s * 5.3, y, -3.4), (s * (5.3 + .5 * L), y + .86 * L, -3.0), 2, 1, lambda w, h, d: sheet([x[::-1] if s < 0 else x for x in ["g.", "lL", "gl", "lL"][:h - 1] + [".L"]], d), (s * .25, .1, -1), over=-.2, seed=20)
    a.one("sway_earring", [4.3, 22.6, -1.2], [1, 4, 2], {"left": ["v.", "lL", "*l", ".l"], "right": [".v", "Ll", "l*", "l."], "front": ["v", "L", "l", "."], "back": [".", "l", "l", "l"]}, 0, seed=22)
    # ---- the long braid falls behind the left shoulder and turns from black to silver
    B = [(2.0, 26.4, 4.4), (5.2, 24.0, 6.0), (8.0, 21.0, 6.9), (9.4, 17.7, 7.2), (9.7, 14.3, 7.4), (9.0, 11.0, 7.9), (7.9, 8.2, 8.5)]; tone = [("D", "M", "N"), ("M", "N", "a"), ("N", "a", "c"), ("a", "c", "e"), ("c", "e", "f"), ("c", "f", "i")]
    for i in range(6): a.strap(f"sway_braid_{1 + i // 2}", (B[i][0] + .3 * (-1) ** i, *B[i][1:]), (B[i + 1][0] - .3 * (-1) ** i, *B[i + 1][1:]), 3 if i < 5 else 2, 3 if i < 4 else 2, plait(*tone[i], i % 2 == 0), (-.3, .1, 1), over=1.2, seed=30 + i)
    a.strap("sway_braid_3", (7.9, 8.8, 8.4), (6.4, 4.4, 9.6), 3, 1, lambda w, h, d: sheet((["vLv", "efe", "fif", "fif", "eif", ".fi", "..i"])[:h], d, "v"), (-.3, .1, 1), over=1.4, seed=38)
    return a.save("ironvine_parts")

def armour():
    P = (0, 24, 0); T = "armorBody"; RL, LL, RA, LA = "armorRightLeg", "armorLeftLeg", "armorRightArm", "armorLeftArm"
    a = hp.Kit({T: (None, P, ""), "sway_strap": (T, (2.4, 12.6, -3.2), ""), RA: (None, (-5, 22, 0), ""), LA: (None, (5, 22, 0), ""), RL: (None, (-2, 12, 0), ""), LL: (None, (2, 12, 0), ""), "sway_coat_r": (RL, (-3.2, 12.6, 1.5), ""), "sway_coat_r_end": ("sway_coat_r", (-5, 6.5, 3), ""), "sway_coat_l": (LL, (3.2, 12.6, 1.5), ""), "sway_coat_l_end": ("sway_coat_l", (5, 6.5, 3), "")})
    # ---- cuirass: two breast plates grown over by iron vine, the white shirt between them; the back is coat with one silver spray
    front = ["TTuuuuTT", "u43uu34u", "32233223", "322gL223", "22g33222", "2gL33222", "g2233222", "33333333"]; back = ["33333333", "TTTLLTTT", "TLTggTLT", "TTLggLTT", "TLTggTLT", "TTLggLTT", "TTTggTTT", "TTTTTTTT"]; side = ["2222", "3uu2", "3uu2", "3uu2", "3uu2", "2uu1", "1111", "0000"]
    a.one(T, [-4, 16, -2], [8, 8, 4], {"front": front, "back": back, "left": side, "right": [r[::-1] for r in side], "top": ["TTTTTTTT"] * 4, "bottom": ["00000000"] * 4}, .6, seed=1)
    lame = ["22222222", "11111111", "22222222", "11111111"]; a.one(T, [-4, 12.4, -2], [8, 4, 4], {"front": lame, "back": ["TTTTTTTT", "1uuuuuu1", "TTTTTTTT", "1uuuuuu1"], "left": ["3uu1", "1uu0", "3uu1", "1uu0"], "right": ["1uu3", "0uu1", "1uu3", "0uu1"]}, .35, seed=2)
    a.strap(T, (0, 15.6, -2.95), (0, 10.2, -3.5), 5, 1, lambda w, h, d: sheet(["33333", "22322", "32323", ".232.", "..3..", ".....", "....."][:h], d, "3"), seed=3)
    # ---- the frilled neckcloth and the high collar
    a.one(T, [-2.5, 20.4, -3.7], [5, 3, 1], sheet(["uuLuu", "XWLWX", "W.X.W"], 1, "u"), .1, [-10, 0, 0], [0, 23, -3.2], seed=4)
    for s in (-1, 1):
        R = ["3333.."[::-1], "UTTT3.", "TTuTT3", "TTTuT3"]; R[0] = "3333.."; o, i = R, [r.replace("T", "X").replace("U", "X").replace("u", "X") for r in R]
        a.one(T, [s * 4.6 - .5, 22.4, -3.4], [1, 4, 6], {"left" if s > 0 else "right": [r[::-1] for r in o] if s > 0 else o, "right" if s > 0 else "left": i if s > 0 else [r[::-1] for r in i], "front": [".", ".", "T", "T"], "back": ["3", "T", "T", "T"], "top": ["3"] * 4 + ["."] * 2}, .05, [0, 0, s * -10], [s * 4.6, 22.4, 0], seed=6)
    # ---- shoulders: two pointed lames on the sword arm, one on the free arm, so that the vine on its sleeve is seen
    def lamed(b, s, x, y, w, h, d, turn, rows, sides, inflate=0, seed=0):
        """a shoulder plate; rows = its front picture on their right arm (outer edge first), sides = its outer face"""
        f = rows if s < 0 else [r[::-1] for r in rows]; bk = [r[::-1] for r in f]; e = "right" if s < 0 else "left"
        a.one(b, [s * x - (w if s < 0 else 0), y, -d / 2], [w, h, d], {"front": f, "back": bk, e: sides, "top": (lambda m: ["3" * w] + [m] * (d - 2) + ["3" * w])("4" + "2" * (w - 1) if s < 0 else "2" * (w - 1) + "4")}, inflate, [0, 0, s * turn], [s * x, y + h, 0], seed=seed)
    top = ["33333", "22gL2", "2g222", "44444"], ["333333", "222gL2", "2gg222", "444444"]; low = ["2222", "1111", "1111", "3333"], ["222222", "111111", "111111", "333333"]        # a mid tone, a dark hollow, a bright rim that runs out in a point
    lamed(RA, -1, 3.6, 22.2, 5, 4, 6, 20, *top, .15, 10); lamed(RA, -1, 4.9, 19.0, 4, 4, 6, 26, *low, .1, 11); lamed(LA, 1, 3.6, 22.2, 5, 4, 6, 20, *top, .1, 13)
    # ---- a gauntlet on the sword arm only; the free arm wears the vine that gave them their name: iron as thick as a finger, twice round the arm from the wrist to the shoulder, with thorns and three leaves
    for s, b in ((-1, RA),):
        x = -7; g3 = ["3.3", "333", "222", "444"]; g4 = ["3..3", "3333", "2222", "4444"]; a.one(b, [x, 13.4, -2], [3, 4, 4], {"front": g3, "back": g3, "left": g4, "right": [r[::-1] for r in g4]}, .5, seed=16)
    W = [(3.9, 12.6, -2.8), (7.8, 14.4, -2.8), (7.8, 16.6, 2.7), (3.9, 18.2, 2.7), (3.9, 18.4, -2.8), (7.8, 20.2, -2.8), (7.8, 22.0, 2.7)]; F = [(0, 0, -1), (1, 0, 0), (0, 0, 1), None, (0, 0, -1), (1, 0, 0)]      # the stretch between arm and body is never seen, so it is not built
    def iron(w, h, d):
        """a stem with a green bloom on the iron: lit on one edge, dark on the other, a knot now and then"""
        R = ["gV" if y % 5 == 4 else "lg" for y in range(h)]; return {"front": R, "back": [r[::-1] for r in R], "left": ["V" * d if y % 5 == 4 else "g" * d for y in range(h)], "right": ["l" * d for y in range(h)], "top": ["lg"] * d, "bottom": ["gV"] * d}
    for k, f in enumerate(F):
        if f: a.strap(LA, W[k], W[k + 1], 2, 2, iron, f, over=.9, seed=60 + k)
    leafy = lambda w, h, d: sheet([".g", "lL", "Ll", "lL"][:h - 1] + ["L."], d); thorn = lambda w, h, d: four(lambda x, y: (["g", "l", "L"] * 2)[:y], w, h, d, "g")
    for p, q, f in (((7.4, 14.8, -3.4), (8.6, 18.2, -4.8), (.3, 0, -1)), ((8.6, 19.8, -1.6), (11.0, 16.6, -2.2), (.6, .4, -1))): a.strap(LA, p, q, 2, 1, leafy, f, over=.4, seed=70)
    for p, q in (((8.4, 15.6, .4), (11.0, 16.4, .4)), ((5.6, 19.2, -3.4), (5.2, 19.8, -5.6))): a.strap(LA, p, q, 1, 1, thorn, (0, 1, .1), over=0, seed=74)
    # ---- belts: one round the waist, one that hangs from its buckle over the left thigh
    a.one(T, [-4, 10.6, -2], [8, 2, 4], {"front": ["BB333BBB", "BC3B3CCB"], "back": ["BBBBBBBB", "CBCCCCBC"], "left": ["BBBB", "BCCB"], "right": ["BBBB", "BCCB"], "top": ["BBBBBBBB"] * 4, "bottom": ["BBBBBBBB"] * 4}, .75, seed=20)
    a.strap("sway_strap", (1.2, 12.0, -3.3), (5.4, 6.6, -3.5), 2, 1, lambda w, h, d: sheet((["CB", "CB", "33", "B3", "33", "CB", "CB", "C."])[:h], d, "B"), (0, 0, -1), seed=21)
    # ---- the coat: open in front, four long tails; each side hangs on its own leg, so nothing cuts through in a stride
    for s, b in ((-1, "sway_coat_r"), (1, "sway_coat_l")):
        X = lambda *v: tuple((s * v[0], *v[1:])); ed = lambda k: None if not k else ("l" if s < 0 else "r") if k == "in" else ("r" if s < 0 else "l"); mir = lambda V, w: V if s < 0 else [(w - 1 - x, y, m) for x, y, m in V]
        a.strap(b, X(2.5, 12.8, 2.8), X(3.3, 6.4, 4.6), 5, 1, lambda w, h, d: coat(w, h, d, None, (), ed("in")), (0, 0, -1), seed=30); a.strap(b + "_end", X(3.3, 6.9, 4.5), X(4.6, 1.2, 7.0), 5, 1, lambda w, h, d: coat(w, h, d, [0, 0, 1, 1, 2] if s < 0 else [2, 1, 1, 0, 0], mir(STEM, 5), ed("in"), end=True), (0, 0, -1), seed=32)
        a.strap(b, X(4.7, 12.8, -.9), X(6.6, 6.4, -1.3), 6, 1, lambda w, h, d: coat(w, h, d, None, (), "r" if s > 0 else "l"), (-s, 0, .55), seed=34); a.strap(b + "_end", X(6.5, 6.9, -1.3), X(9.2, 1.6, -1.6), 6, 1, lambda w, h, d: coat(w, h, d, [0, 0, 1, 1, 2, 2] if s < 0 else [2, 2, 1, 1, 0, 0], mir(STEM, 6), "r" if s > 0 else "l", end=True), (-s, 0, .55), seed=36)
    # ---- boots with a leaf-shaped knee plate
    for s, b in ((-1, RL), (1, LL)):
        f = ["KKKK", "K44K", "2332", "2332", "K22K", "KJJK", "KKKK", "1111"]; e = ["KKKK", "JKKJ", "2222", "KJJK", "KKJK", "KJJK", "KKKK", "1111"]; a.one(b, [-4 if s < 0 else 0, 0, -2], [4, 8, 4], {"front": f, "back": ["KKKK", "KJJK", "JKKJ", "KJJK", "KJJK", "KJJK", "KKKK", "1111"], "left": e, "right": e, "bottom": ["KKKK"] * 4}, .45, seed=40)
    return a.save("ironvine_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = p[0] + q[0]; print("cubes", p[0], "+", q[0], "=", n, " glow", p[1] + q[1], "of", p[2] + q[2], "texels"); assert n <= 55, n

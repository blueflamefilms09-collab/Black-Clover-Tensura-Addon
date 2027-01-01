"""All look and weapon pictures of the Primordial Dragon.  python3 -B make_sheets.py"""
import sheet as S
from PIL import Image
P, HERE, OUT = S.P, S.HERE, S.os.path.join(S.HERE, "..")
D = {k: S.Dragon(S.os.path.join(HERE, k + ".json")) for k in ("before", "a", "b")}; A, B = D["a"], D["b"]
def stack(ims, name):
    o = Image.new("RGB", (max(i.width for i in ims), sum(i.height for i in ims)), (18, 20, 28)); y = 0
    for i in ims: o.paste(i, (0, y)); y += i.height
    o.save(S.os.path.join(OUT, name)); print("wrote", name, o.size)
four = lambda a, c, b=0: [("front", 0, 5, a, c), ("three-quarter", -35 if b else 35, 13, a, c), ("right side", 90, 5, a, (0, c[1], c[2] - .3 * b)), ("back", 180, 8, a, c)]
Z = (470, 470)
stack([P.sheet(S.row(D["before"], four(4.4, (0, 1.42, 0)), Z), 4, D["before"].name, "One shared 64 x 64 skin, no cubes, no weapon of its own."),
       P.sheet(S.row(A, four(4.4, (0, 1.42, 0), 1e-9), Z), 4, "VERSION A: Primordial Dragon on two legs, on the player model, with the greatsword Firstfang", f"{A.cubes} cubes on top of the skin (limit 80), Firstfang {A.weapon_quads} quads. Same scale as above."),
       P.sheet(S.row(B, four(5.9, (0, 1.72, 0), 1), Z), 4, "VERSION B: Primordial Dragon on four legs, a model of their own, about as large as a horse. Claws and fire, no sword", f"{B.cubes} cubes in all, no player skin. Drawn smaller: a block is {4.4 / 5.9:.0%} of its size above.")], "look_before_after.png")
g = lambda k: {"arm_r": [45 * k, 4, 0], "arm_l": [-45 * k, 4, 0], "leg_r": [-45 * k, 0, 0], "leg_l": [45 * k, 0, 0]}
stack([P.sheet(S.row(A, [("A: face", 0, 3, 1.75, (0, 2.0, .2)), ("A: face from their left", -42, 8, 1.95, (0, 1.95, .15)), ("A: back, wings and tail", 150, 16, 3.6, (0, 1.4, -.4)), ("A: right hand on the grip", 8, 14, 1.3, (-.75, .95, .3))], Z), 4, "VERSION A, details", "The eyes, the throat, the nostrils and the broken left horn are on the glow mask."),
       P.sheet(S.row(A, [("right arm forward, left back: front", 25, 8, 3.4, (0, 1.35, 0), g(1)), ("the same: left side", -90, 8, 3.4, (0, 1.35, 0), g(1)), ("left arm forward, right back: front", -25, 8, 3.4, (0, 1.35, 0), g(-1)), ("the same: from behind", 160, 12, 3.4, (0, 1.35, 0), g(-1))], Z), 4, "VERSION A, arms and legs at 45 degrees", "A test for pieces that cut through each other, not an animation."),
       P.sheet(S.row(B, [("B: face", 0, 0, 1.9, (0, 2.5, 1.1)), ("B: from their left", -50, 10, 3.0, (0, 2.0, .7)), ("B: from above and behind", 215, 38, 5.6, (0, 1.4, -.5)), ("B: claws", 30, 12, 1.9, (-.45, .4, .8))], Z), 4, "VERSION B, details", "Head, wings and painters are shared with version A.")], "look_details.png")
W = [(n, y, p, 1.28, (0, 1.07, 0), (w, 880)) for n, y, p, w in (("flat", 0, 0, 470), ("edge", 90, 0, 470), ("three-quarter", 38, 12, 470))]
t = S.held(W, 2.15) + [("in the hand", S.shot(A, -14, 8, 2.35, (-.62, 1.35, .3), (470, 880)))]
P.sheet(t, 4, "Firstfang: the first tooth they ever lost, set in black scale. Modelled in Blender (script), drawn as the game draws a weapon mesh", f"{A.weapon_quads} quads with the glow layer (limit 2000), 2.15 blocks long.").save(S.os.path.join(OUT, "weapon.png")); print("wrote weapon.png")

"""Moonset, the Shadow Ronin's katana (PREVIEW, not in the mod). Built with the owner's katana standard: the class Sword in ../../weapons/katanas/tools/build_katanas.py (imported, not changed).
  <venv with bpy>/bin/python -B make_katana.py   -> moonset.blend / .txt / .png / _glow.png
Its own: blade proportions, steel, temper line, a bigger round guard of dark iron and gold with four grass blades cut through, black wrap over white ray skin, gold fittings, warm light."""
import math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "weapons", "katanas", "tools"))
import numpy as np
import build_katanas as K
K.OUT = HERE; K.W0, K.WK, K.KIS, K.SORI = 8.4, 6.8, 12.0, .027                       # a touch broader than the relic katanas, so that it reads in the hand

GRASS = {(-1, -7), (-2, -6), (-2, -5), (-3, -4), (-3, -3), (2, -6), (3, -5), (3, -4), (4, -3)}              # two bent blades of pampas grass, cut through; the other half is the same turned round
def tsuba():
    n = 21; a = np.zeros((n, n, 4)); inside = lambda i, j: math.hypot(i, j) < 10.4; hole = lambda i, j: (i, j) in GRASS or (-i, -j) in GRASS
    for y in range(n):
        for x in range(n):
            i, j = x - 10, y - 10; nb = [(i + 1, j), (i - 1, j), (i, j + 1), (i, j - 1)]
            if not inside(i, j) or hole(i, j): continue
            c = ("FFE6A0" if j < 0 else "D9A542") if any(not inside(*p) for p in nb) else "C08A34" if any(hole(*p) for p in nb) else "8A5C28" if math.hypot(i, j) > 8.4 else "4A3324" if (i * 3 + j * 5) % 7 == 0 else "33231E"
            a[y, x] = [*K.rgb(c), 255]
    return a, None
leaf = K.sprite([".....gG.", "..gGGWGg", ".gGWGGg.", "gGGGg...", ".gg....."], {"g": "8A5C28", "G": "E3B252", "W": "FFF0BE"})
def lore(a, g, R):                                                                       # one thin groove line under the spine, and the warm shine close to the guard that the card shows
    for c in range(6, 96): a[2, c, :3] = K.rgb("6E6460")
    for c in range(0, 34):
        for r in range(3, 9): g[r, c] = [*K.rgb("FFC860"), max(g[r, c, 3], round(80 * (1 - c / 34)))]
class Moonset(K.Sword):
    def aura(self): pass                                                                 # no flames round the blade: the card has none, only the warm shine on the steel
    def motes(self): pass
SPEC = dict(id="moonset", seed=3, place=(-0.05744, -0.05744, 45.0), blocks=1.95, scale=0.018269, pulse="0.12 0.45 1.0", glow="FFD98A", aura=None,
            steel=dict(mune="7C7470", dark="968C88", ji2="B4ABA6", ridge="FFFFFF", ji="CFC8C2", nioi="FFE9B8", yaki="FBF6EC", edge="FFFFFF"),
            hamon=lambda c, R: 2.4 + .9 * math.sin(c * .23) + .6 * math.sin(c * .61 + 1), lore=lore, flame=None,
            metal=("D9A542", "FFE6A0", "8A5C28"), fit=("B98634", "FFE6A0", "5E3C1E"), same=("F1E9DA", "D2C5B2", "9C8C7C"), ito=("0F0B0F", "221A20", "4A3C42"), tsuba=tsuba, menuki=lambda: (leaf, None), motes=0, mote=K.sprite(["c"], {"c": "FFFFFF"}))
if __name__ == "__main__":
    K.to_blender(Moonset(SPEC).build()); f = os.path.join(HERE, "moonset.txt"); s = open(f).read().split("\n", 1); open(f, "w").write("# PREVIEW, not in the mod: docs/owner/art/follower_rework/shadow_ronin/weapon/make_katana.py (scripted bpy)\n" + s[1])

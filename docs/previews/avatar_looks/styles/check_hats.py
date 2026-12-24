"""Puts the baked hats on the baked hairstyles, the way the game does, and measures that no hat lets the head or the hair through. sheet_hats.png is for looking at."""
import json, os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from make_styles import *
import numpy as np, tempfile
sys.path.insert(0, os.path.join(D, "..", "..", "..", "..", "tools", "npc_redo")); from to_game import convert
A = os.path.join(D, "..", "..", "..", "..", "src", "main", "resources", "assets", "anime_multiverse"); GEO, TEX, SKIN = (os.path.join(A, *p) for p in (("geo", "entity"), ("textures", "entity"), ("textures", "entity", "avatar")))
FIT = dict(paladin="band", assassin="full", berserker="full", wizard="hat", samurai="full", druid="band", archer="hat", ranger="hat", warrior="full", sorcerer="band", ninja="full", thief="hat", cleric="hat", monk="hat", bard="hat", necromancer="full", warlock="band", artificer="band")
def paint(img, main, trim, hair, eyes=("#1f4f8a", "#5b9ad9")):
    pal = [[hexrgb(c) for c in HUMAN], ramp(hair, .95), ramp(main, 1.1), ramp(trim), [tuple(int(v * .78) for v in c) for c in ramp(hair, .95)], [hexrgb(c) for c in eyes], [(241, 180, 160)]]
    a = np.array(img.convert("RGBA")); k = (a[..., 1] == 0) & (a[..., 2] == 255) & (a[..., 0] <= 48) & (a[..., 3] > 0)
    for y, x in zip(*np.nonzero(k)): m, l = divmod(int(a[y, x, 0]), 8); a[y, x, :3] = pal[m][min(l, len(pal[m]) - 1)]
    return Image.fromarray(a)
def baked(stem):
    """The baked file with the preview renderer's signs again (bake_styles writes the game's)."""
    t = os.path.join(tempfile.gettempdir(), f"pmx_avatar_{stem}.geo.json"); convert(os.path.join(GEO, f"pmx_avatar_{stem}.geo.json"), t); return t
def model(stem, names, col):
    f = os.path.join(GEO, f"pmx_avatar_{stem}.geo.json")
    if not os.path.isfile(f): return []
    f = baked(stem); skip = [b["name"] for b in json.load(open(f))["minecraft:geometry"][0]["bones"] if not names(b["name"])]
    return geo_quads(f, paint(Image.open(os.path.join(TEX, f"pmx_avatar_{stem}.png")), *col), skip)
def person(cut, wear, hat, col):
    s = Image.open(os.path.join(SKIN, "human.png")).convert("RGBA")
    if wear: w = paint(Image.open(os.path.join(SKIN, f"wear_{wear}.png")), *col); s.paste(w.crop((0, 16, 64, 64)), (0, 16))
    if cut: s.paste(paint(Image.open(os.path.join(SKIN, f"cut_{cut}.png")), *col).crop((0, 0, 64, 16)), (0, 0))
    q = skin_quads(s, False); fit = FIT.get(hat)
    if wear: q += model("wear_" + wear, lambda n: True, col)
    if hat: q += model("hat_" + hat, lambda n: True, col)
    if cut and fit != "full": n0 = {"hat": "head_hat", "band": "head_band", None: "x_head"}[fit]; q += model("cut_" + cut, lambda n: n == n0, col)
    return q
def leaks(hat):
    """Points of the painted hair's shell (half a pixel round the head) above the hat's edge that no part of the hat covers."""
    from skin_render import rot
    cubes = json.load(open(baked("hat_" + hat)))["minecraft:geometry"][0]["bones"][0]["cubes"]; r = np.linspace(-4.49, 4.49, 19); bad = 0
    pts = [((x, 32.49, z), (0, 1, 0)) for x in r for z in r] + [(p, n) for y in np.linspace(31.2, 32.4, 6) for t in r for p, n in (((t, y, -4.49), (0, 0, -1)), ((t, y, 4.49), (0, 0, 1)), ((-4.49, y, t), (-1, 0, 0)), ((4.49, y, t), (1, 0, 0)))]
    for p, n in pts:
        hit = False
        for k in np.arange(0, 3, .1):                       # walk outwards: a part of the hat has to come
            q = np.array(p) + np.array(n) * k
            for c in cubes:
                v = q
                if c.get("rotation"): pv = np.array(c["pivot"], float); v = rot(c["rotation"]).T @ (q - pv) + pv
                i = c["inflate"] + .02
                if all(c["origin"][a] - i <= v[a] <= c["origin"][a] + c["size"][a] + i for a in range(3)): hit = True; break
            if hit: break
        bad += not hit
    return bad
if __name__ == "__main__":
    for h, f in FIT.items():
        if f != "band": print(h, "uncovered points:", leaks(h))
    V = dict(size=(24, 26), center=(0, 26, 0), yaws=(0, 35, 90, 180)); C = lambda k: [("#4f7a3a", "#d9a93c", "#a8402c"), ("#2f3f8a", "#e0b84a", "#d9bb6a"), ("#8a2f2a", "#d9a93c", "#3a4fa8"), ("#5a2f4a", "#d98a2c", "#d8d6de")][k % 4]
    combos = [("fluffy", "archer"), ("curly", "ranger"), ("high_ponytail", "archer"), ("messy_bun", "wizard"), ("mohawk", "thief"), ("spiky", "ranger"), ("long", "wizard"), ("side_braid", "ranger"), ("twin_tails", "archer"), ("locs", "thief"), ("high_ponytail", "paladin"), ("mohawk", "sorcerer"), ("curly", "druid"), ("wolf_cut", "paladin"), ("spiky", "samurai"), ("curly", "ninja"), ("hime_cut", "wizard"), ("twin_braids", "druid")] + [(c, h) for h in ("cleric", "monk", "bard") for c in ("high_ponytail", "long", "curly", "spiky", "mohawk", "twin_tails")]
    grid([(f"{c} + {h} hat", turnaround(person(c, None, h, C(k)), 9, **V).convert("RGB")) for k, (c, h) in enumerate(combos)], 3, os.path.join(D, "sheet_hats.png"))
    W = dict(size=(28, 46), center=(0, 20, 0), yaws=(0, 35)); mix = [("samurai", "archer"), ("ninja", "warrior"), ("wizard", "assassin"), ("ranger", "ninja"), ("warrior", "wizard"), ("druid", "ranger"), ("paladin", "druid"), ("thief", "samurai"), ("cleric", "bard"), ("monk", "necromancer"), ("bard", "monk"), ("necromancer", "cleric"), ("warlock", "artificer"), ("artificer", "warlock"), ("samurai", "warlock"), ("ranger", "artificer")]
    grid([(f"{o} outfit, {h} hat", turnaround(person("layered", o, h, C(k)), 9, **W).convert("RGB")) for k, (o, h) in enumerate(mix)], 4, os.path.join(D, "sheet_mix.png"))

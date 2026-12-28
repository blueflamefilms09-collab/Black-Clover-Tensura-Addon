"""The dark twin of every Djinn weapon, forged from the light one: python dark_weapons.py <out dir> [id ...]
The same model and the same layout of the skin; the metal turns black with a breath of the Djinn's colour, the trim and the cutting edges turn gold, cloth and scales go deep and dim, and what glows burns in the Djinn's own colour.
Pure recolouring (numpy, Pillow): the light weapon stays the only model there is to look after. Run it again after a light weapon changes.
python dark_weapons.py --port <dir> <icon dir> (needs bpy for weapon_eyes) puts all of them and the icons of weapon_icons.py into the mod: what was there moves to the add-on Classic Looks (src/classic; a copy
already there is the original and stays), the hold is the light weapon's."""
import colorsys, json, os, shutil, sys
import numpy as np
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), *[".."] * 3); A = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse")
ROSTER = {d["id"]: d for d in json.load(open(os.path.join(ROOT, "docs", "djinn_roster_36.json")))}
GOLD = [(0, (38, 20, 8)), (.35, (112, 70, 20)), (.7, (214, 158, 52)), (1, (255, 226, 132))]                       # by brightness


def rgb(c):
    if isinstance(c, str): c = int(c.replace("#", "").replace("0x", ""), 16)
    return np.array([(c >> 16) & 255, (c >> 8) & 255, c & 255], float) / 255


def ramp(v, stops):
    x = [s[0] for s in stops]; return np.stack([np.interp(v, x, [s[1][k] / 255 for s in stops]) for k in range(3)], -1)


def colour(i):
    """The colour the dark weapon burns in: the more colourful of the Djinn's two, bright."""
    d = ROSTER[i.replace("belial_scythe", "belial")]; h, s, v = max((colorsys.rgb_to_hsv(*rgb(d[k])) for k in ("color", "glow")), key=lambda c: c[1]); return h, s, v


def faces(mesh, size):
    """The corners of every quad on the skin, in pixels."""
    for ln in open(mesh):
        t = ln.split()
        if t and t[0] in ("q", "qn"): n = 8 if t[0] == "qn" else 5; f = [float(c) for c in t[2:]]; yield [(f[k * n + 3] / 128 * size[0], f[k * n + 4] / 128 * size[1]) for k in range(4)]


def islands(mesh, size):
    """Where the model really uses the skin (the bake bleeds past it)."""
    im = Image.new("L", size, 0); d = ImageDraw.Draw(im)
    for f in faces(mesh, size): d.polygon(f, fill=255)
    return im


def rims(mesh, size, steel, small=0):
    """The block-built weapons: every steel face is black with a rim of gold one pixel wide, up and left, where djinn_blocky.py lights it. An armour's steel (`small`) has it on top only, and none on faces smaller than that: they would be all rim."""
    e = np.zeros(steel.shape)
    for f in faces(mesh, size):
        (x0, y0), (x1, y1) = (map(round, map(k, zip(*f))) for k in (min, max)); s = steel[y0:y1, x0:x1]
        if s.size and s.mean() > .5 and min(s.shape) >= small: r = np.zeros(s.shape); r[0] = 1; r[:, 0] = small == 0; e[y0:y1, x0:x1] = r * s
    return e


def dark(i, skin, glow, mesh, armour=False):
    p = np.asarray(skin, float) / 255; c, a = p[..., :3], p[..., 3:]; g = np.asarray(glow.convert("RGBA").resize(skin.size, 0), float) / 255
    hi, lo = c.max(-1), c.min(-1); sat = np.where(hi > 0, (hi - lo) / np.maximum(hi, 1e-6), 0); lum = c @ np.array([.3, .59, .11])
    hue = np.zeros(hi.shape); d = np.maximum(hi - lo, 1e-6); r, gg, b = c[..., 0], c[..., 1], c[..., 2]
    hue = np.where(hi == r, ((gg - b) / d) % 6, np.where(hi == gg, (b - r) / d + 2, (r - gg) / d + 4)) * 60
    h, s, _ = colour(i); tint = np.array(colorsys.hsv_to_rgb(h, min(1, s * .8), 1)); fire = np.array(colorsys.hsv_to_rgb(h, max(.62, min(.9, s)) if s > .12 else .12, 1))
    metal = ((.065 if armour else .045) + .25 * lum[..., None] ** 1.5) * (.62 + .38 * tint)                                             # black steel
    cloth = np.clip(c * .34 + (.03 if armour else .02), 0, 1) * (.8 + .2 * tint)                                                      # leather, scales, feathers keep their hue
    gold = ramp(np.clip(lum * 1.05, 0, 1), GOLD)
    gilded = (hue > 24) & (hue < 56) & (sat >= (.68 if armour and i == "crocell" else .38)) & (hi > .22)                                # Crocell's blond hair is no gold
    out = np.where(((sat < .3) | gilded)[..., None], metal, cloth)
    trim = gilded.astype(float); blocky = skin.size[0] < 512
    edge = rims(mesh, skin.size, (sat < .3) & (lum > .52)) if blocky else np.clip((lum - .86) / .1, 0, 1) * (sat < .3)                       # what was gold; the bright cutting edges
    if armour:                                                                   # a whole body of gold is not dark: its plates turn black too and keep the rim
        edge = rims(mesh, skin.size, (sat < .3) & (lum > .52), 4); out = np.where((trim > 0)[..., None], metal, out); gilt = trim; trim = rims(mesh, skin.size, gilt)
    on = np.asarray(islands(mesh, skin.size)) > 0; ft, fe = trim[on].mean(), edge[on].mean()
    if armour and ft > .12: trim = rims(mesh, skin.size, gilt, 3); ft = trim[on].mean()      # a king in gold: only his bigger plates keep a rim, on top
    if not blocky and ft + fe > .24:                                                             # too much gold is not dark: only the smaller of the two stays gold, the other turns to black steel
        if ft < .04 or fe > ft: edge = edge * .12
        else: trim = trim * .12
    if armour and ft + fe < .03: edge = np.maximum(edge, rims(mesh, skin.size, on & (lum > .16), 4)); fe = edge[on].mean()      # fur, bark and bone: hardly any gold of their own, so their bigger plates get the rim
    old = min(1, .13 / max(ft + fe, .01)) if armour else 1                         # where much of it is left it is old, dark gold
    for m, k in ((trim, 1.05 * old), (edge, (.86 if not blocky else .82) * old)): out = out * (1 - m[..., None]) + ramp(np.clip(lum * k, 0, 1), GOLD) * m[..., None]
    print(i, "gold %.2f edges %.2f" % (ft, fe))
    lit = np.clip(g[..., :3].max(-1) * g[..., 3] * 1.3 - .1, 0, 1)[..., None]; burn = fire * .34                       # dark under the light: the game adds the glow on top, and once more where the energy runs
    out = out * (1 - lit) + np.clip(burn, 0, 1) * lit
    e = g.copy(); m = g[..., :3].max(-1, keepdims=True); e[..., :3] = np.clip(m * fire * .72, 0, 1)
    f = lambda x: Image.fromarray((np.clip(x, 0, 1) * 255 + .5).astype(np.uint8), "RGBA"); return f(np.concatenate([out, a], -1)), f(e)


def port(src, icons):
    from weapon_eyes import CUSTOM, LIFT                                         # needs bpy: run with Blender's python
    C = A.replace(os.path.join("src", "main"), os.path.join("src", "classic")); W, T, I, M = "weapon_meshes", os.path.join("textures", "entity", "weapon"), os.path.join("textures", "item"), os.path.join("models", "item")
    gold = json.load(open(os.path.join(ROOT, "tools", "weapon_grip", "grip_golden.json"))); gold = gold.get("meshes", gold)
    def keep(d, f, to):
        now, old = os.path.join(A, d, f), os.path.join(C, d, to, f)
        if os.path.exists(old) or not os.path.exists(now): return
        os.makedirs(os.path.dirname(old), exist_ok=True); shutil.move(now, old)
    for i in sorted([*ROSTER, "belial_scythe"]):
        light, n = "djinn_weapon_" + i, f"djinn_weapon_{i}_dark"; js = json.load(open(os.path.join(A, M, light + ".json"))); k = js["display"]["firstperson_righthand"]["scale"][0]
        if i != "belial_scythe":                                                   # the dark scythe had no model before, only its icon
            for d, f in ((W, n + ".txt"), (T, n + ".png"), (T, n + "_glow.png")): keep(d, f, "classic_relic")
        for d in (W, T):
            for f in os.listdir(os.path.join(A, d, "up")):
                if f.startswith(n): keep(os.path.join(d, "up"), f, "")
        for d, x in ((W, n + ".txt"), (T, n + ".png"), (T, n + "_glow.png")): shutil.copyfile(os.path.join(src, x), os.path.join(A, d, x))
        js["textures"]["particle"] = "anime_multiverse:item/" + n
        with open(os.path.join(A, M, n + ".json"), "w") as o: json.dump(js, o, indent=2); o.write("\n")
        if i in CUSTOM:                                                           # the old look in the new hold: the same fist's height above its own grip
            for key, p in ((n, os.path.join(C, W, "classic_relic", n + ".txt")), ("up/" + n, os.path.join(C, W, "up", n + ".txt"))):
                t = open(p).read().split("\n"); j = next(j for j, ln in enumerate(t) if ln.startswith("place"))
                if not any(ln.startswith("fpgrip") for ln in t): t.insert(j + 1, "fpgrip %g %.2f %g" % (gold[key]["x"], gold[key]["y"] - LIFT / (k * float(t[j].split()[4])), gold[key]["z"])); open(p, "w").write("\n".join(t))
        for x in (light, n):
            keep(I, x + ".png", "classic_relic"); shutil.copyfile(os.path.join(icons, x + ".png"), os.path.join(A, I, x + ".png")); p = os.path.join(C, M, "classic_relic", x + "_icon.json"); os.makedirs(os.path.dirname(p), exist_ok=True)
            with open(p, "w") as o: json.dump({"parent": "minecraft:item/handheld", "textures": {"layer0": "anime_multiverse:item/classic_relic/" + x}}, o, indent=2); o.write("\n")


if __name__ == "__main__":
    if sys.argv[1] == "--port": sys.exit(port(*sys.argv[2:4]))
    dst = sys.argv[1]; os.makedirs(dst, exist_ok=True); W, T = os.path.join(A, "weapon_meshes"), os.path.join(A, "textures", "entity", "weapon")
    for i in sys.argv[2:] or sorted([*ROSTER, "belial_scythe"]):
        n = "djinn_weapon_" + i; x, y = dark(i, Image.open(os.path.join(T, n + ".png")).convert("RGBA"), Image.open(os.path.join(T, n + "_glow.png")), os.path.join(W, n + ".txt"))
        t = open(os.path.join(W, n + ".txt")).read().split("\n"); t[0] = f"# {n}_dark: the light weapon's model with a skin of its own (tools/blender/djinn/dark_weapons.py)"
        open(os.path.join(dst, n + "_dark.txt"), "w").write("\n".join(t)); x.save(os.path.join(dst, n + "_dark.png"), optimize=True); y.save(os.path.join(dst, n + "_dark_glow.png"), optimize=True)

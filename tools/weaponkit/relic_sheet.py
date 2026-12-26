"""Pictures of the Blender relics: python -B relic_sheet.py <model dir> <sheet.png> [ids]      before / new front / angled / side / in hand (hand poses from tools/blender/relic_redo.py)
python -B relic_sheet.py <model dir> <hourglass.gif> hourglass      the sand runs down, the glass flips, the sand runs again"""
from clover import *
import ast, json, compare as CP
from PIL import Image, ImageDraw, ImageFont
HERE = os.path.dirname(os.path.abspath(__file__)); D, OUT, ids = sys.argv[1], sys.argv[2], sys.argv[3:]
SRC = open(os.path.join(HERE, "../blender/relic_redo.py")).read(); SIZE = ast.literal_eval(SRC[SRC.index("SIZE = {") + 7:SRC.index("\n\n\ndef place")]); old = V.gl.read_display; NOW = [None]
V.gl.read_display = lambda js, key: (SIZE[NOW[0]][2], (0, 0, 0), 1.0) if NOW[0] else old(js, key)
def hand(m, k, i, w, h, new=1, yaw=150, dist=4.4, t=(.3, .95, -.35)):
    NOW[0] = i if new else None; im = CP.hand(m, k, i, w, h, yaw=yaw, dist=dist, target=t, arm=18, bg=(.36, .39, .46), bright=1); NOW[0] = None; return im
def before(i):
    c = os.path.join(V.A, "weapon_meshes/classic_relic", i + ".txt"); n = "classic_relic/" + i if os.path.exists(c) else i
    return V.load(os.path.join(V.A, "weapon_meshes", n + ".txt")), os.path.join(V.A, "textures/entity/weapon", n)
def sand(m, names, f):
    """f 0..1 = how much has run from A (top) to B; returns the mesh with the right slices, each bulb's surface slice partly lowered."""
    ly, P, U, N = m["quads"]; P = P.copy(); keep = np.ones(len(ly), bool); lv = 10 * (1 - f)
    for q, n in enumerate(names):
        if n.startswith("sand"):
            k = int(n[5:]); part = lv - k if n[4] == "A" else k + 1 - lv
            if part <= .02: keep[q] = False
            elif part < 1:
                lo = .6 + k * 1.24
                P[q, :, 1] = lo + (P[q, :, 1] - lo) * part if n[4] == "A" else -(lo + 1.24) + (P[q, :, 1] + lo + 1.24) * part
        elif n == "stream":
            if f <= 0 or f >= 1: keep[q] = False
            else: P[q, :, 1] = np.maximum(P[q, :, 1], -(.6 + lv * 1.24) - .2)
    return dict(m, quads=(ly[keep], P[keep], U[keep], N[keep]))
def flip(m, a):
    ly, P, U, N = m["quads"]; c, s = np.cos(a), np.sin(a); R_ = np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]]); return dict(m, quads=(ly, P @ R_.T, U, N @ R_.T))
def names_of(p):
    L = open(p).read().split("\n"); n = [""] * sum(l[:2] == "qn" for l in L)
    for l in L:
        if l.startswith("# part "): _, _, a, f, c = l.split(); n[int(f):int(f) + int(c)] = [a] * int(c)
    return n
if ids == ["hourglass"]:
    i = "zogratis_hourglass"; k = os.path.join(D, i); m = V.load(k + ".txt"); nm = names_of(k + ".txt"); assert len(nm) == len(m["quads"][0]); fr = []; T = []
    steps = [(s / 23, 0) for s in range(24)] + [(1, a / 9 * np.pi) for a in range(1, 10)]
    import view
    # after the flip the full bulb is on top again: drawing it from the start is the same picture except for the crystal, so the second half is the first one turned over
    other = [n.replace("sandA", "sandX").replace("sandB", "sandA").replace("sandX", "sandB") for n in nm]
    def one(j):
        half, (f, a) = divmod(j, len(steps))[0], steps[j % len(steps)]; me = m
        if half: ly, P, U, N = m["quads"]; st = np.array([n == 'stream' for n in nm]); me = dict(m, quads=(ly, np.where(st[:, None, None], P, P * [-1, -1, 1]), U, np.where(st[:, None, None], N, N * [-1, -1, 1])))
        x = flip(sand(me, other if half else nm, f), a); W_, H_ = 340, 480
        # a fixed frame: `turned` fits each pose, so keep its scale with two invisible corner quads
        ly, P, U, N = x["quads"]; e = np.array([[[s * 26, s * 26, 0]] * 4 for s in (1, -1)]) * 1.0; y = dict(x, quads=(np.r_[ly, 0, 0], np.r_[P, e], np.r_[U, U[:2]], np.r_[N, N[:2]]))
        im = Image.new("RGB", (W_ * 2, H_)); im.paste(turned(y, k, W_, H_, 25), (0, 0)); im.paste(hand(x, k, i, W_, H_, dist=2.6, t=(.4, .8, -.5)), (W_, 0)); return im
    from multiprocessing import get_context
    with get_context("fork").Pool(3) as p: fr = p.map(one, range(2 * len(steps)))
    fr[0].save(OUT, save_all=True, append_images=fr[1:], duration=[110 if j % len(steps) < 24 else 70 for j in range(len(fr))], loop=0); fr[12].save(OUT[:-4] + "_a.png"); fr[28].save(OUT[:-4] + "_b.png"); fr[45].save(OUT[:-4] + "_c.png"); sys.exit()
W_, H_ = 400, 500; im = Image.new("RGB", (W_ * 4 + W_ * 2, (H_ + 60) * len(ids)), (16, 18, 26)); d = ImageDraw.Draw(im); lang = json.load(open(os.path.join(V.A, "lang/en_us.json"))); F = ImageFont.load_default
for r, i in enumerate(ids):
    k = os.path.join(D, i); m = V.load(k + ".txt"); b = before(i)
    if i == "zogratis_hourglass": m = sand(m, names_of(k + ".txt"), .45)
    for x, a in enumerate([turned(*b, W_, H_, 25)] + [turned(m, k, W_, H_, q) for q in (0, 40, 180 if i == "vassal_gauntlet" else 100)] + [hand(m, k, i, W_, H_), hand(m, k, i, W_, H_, yaw=70)]): im.paste(a, (x * W_, r * (H_ + 60)))
    for x, s in ((0, "BEFORE"), (1, "NEW"), (4, "NEW, IN HAND")): d.text((x * W_ + 8, r * (H_ + 60) + 6), s, font=F(26), fill=(255, 214, 110))
    d.text((10, r * (H_ + 60) + H_ + 8), lang.get("item.anime_multiverse." + i, i), font=F(36), fill="white")
im.save(OUT)

"""Export and draw the big redesign (all 359 weapons and hand items). PREVIEW ONLY, nothing is written into the mod.
python -B all_run.py <model dir> <sheet.png> [--ids=a,b]     a quick look, NOW next to NEW
python -B all_run.py <model dir> <out dir> --final            the poster (new looks only) and the before / after pages, numbered the same"""
import json, os, sys, traceback
from multiprocessing import get_context
from arms import *
import all_swords, all_poles, all_magic, all_items
RS = {**all_swords.R, **all_poles.R, **all_magic.R, **all_items.R}
classes = json.load(open(os.path.join(V.A, "weapon_classes.json")))["weapons"]
UP = ("handitem", "shield")                                               # shown standing up; the rest lies on its side
ORDER = "longsword shortsword greatsword rapier sabre cleaver dadao dagger battleaxe greataxe handaxe crescent hammer club spear glaive trident scythe coilwhip whip bow crossbow shield staff wand handitem".split()


def mesh_of(i):
    """The look before the redesign: the upgrade, else the copy port_all.py keeps, else (not ported yet) the plain mesh."""
    for m, s in (("weapon_meshes/up", "weapon/up"), ("weapon_meshes/classic_relic", "weapon/classic_relic"), ("weapon_meshes_sz", "weapon"), ("weapon_meshes", "weapon"), ("weapon_meshes_vu", "weapon_vu")):
        p = os.path.join(V.A, m, i + ".txt"); k = os.path.join(V.A, "textures/entity", s, i)
        if os.path.exists(p) and os.path.exists(k + ".png"): return p, k


def show(i, m, skin, w, h, text):
    from PIL import Image
    ly, P, uv, N = m["quads"]; h -= 19; up = classes[i] in UP; a, b = (h, w) if up else (w, h)
    if classes[i] == "shield": m = dict(m, quads=(ly, P * (-1, 1, -1), uv, N * (-1, 1, -1)))       # the front, not the handle
    q = P[ly == 0]; sp = max(np.ptp(q[..., 1]), np.ptp(q[..., 0]) * a / b) * m["place"][3] * .7 * 1.12
    im = A.side(m, skin, .7, a, b, sp, bg=V.DARK); im = im.rotate(90, expand=True) if up else im
    o = Image.new("RGB", (w, h + 19), V.DARK if isinstance(V.DARK, tuple) else (12, 13, 20)); o.paste(im, (0, 19)); return V.label(o, text)


def build(i, out):
    old = V.load(mesh_of(i)[0]); w = Weapon(1); held = []; real = Weapon.grip
    Weapon.grip = lambda self, y0, y1, *a: (held.append((y0, y1)), real(self, y0, y1, *a))[1]
    try: w, L = RS[i]()[:2]
    finally: Weapon.grip = real
    ys = old["quads"][1][old["quads"][0] == 0][..., 1]; grip = V.grip_of(old, classes[i]); px = (grip[1] - ys.min()) / np.ptp(ys) * L
    if held: px = min((min(max(px, a + (b - a) * .3), b - (b - a) * .3) for a, b in held), key=lambda v: abs(v - px))      # the hand stays on the new handle
    n, _ = export(w, i, out, old, grip, px, L); return V.load(os.path.join(out, i + ".txt")), n


def cell(a):
    n, i, out, w, h = a
    try:
        m, q = build(i, out); name = "%d  %s" % (n, i.replace("_", " ")); old = mesh_of(i)
        return i, show(i, V.load(old[0]), old[1], w, h, "NOW"), show(i, m, os.path.join(out, i), w, h, name), q
    except Exception as e: return i, None, "%r %s" % (e, traceback.extract_tb(e.__traceback__)[-1][1:3]), 0


if __name__ == "__main__":
    out, dst = sys.argv[1:3]; pick = [a[6:].split(",") for a in sys.argv if a.startswith("--ids=")]
    todo = sorted(RS, key=lambda i: (ORDER.index(classes[i]), i.startswith("trophy_"), i.startswith("core_"), i)); num = {i: n + 1 for n, i in enumerate(todo)}
    with get_context("fork").Pool(os.cpu_count()) as pool: got = pool.map(cell, [(num[i], i, out, 300, 150) for i in (pick[0] if pick else todo)], 2)
    for i, now, new, _ in got:
        if now is None: print("FAIL", i, new)
    ok = [g for g in got if g[1] is not None]; print(len(ok), "drawn, most quads", max(g[3] for g in ok))
    pages = [ok[k:k + 60] for k in range(0, len(ok), 60)]; sheet = lambda c: V.grid([sum(([a, b] for _, a, b, _ in c[k:k + 3]), []) for k in range(0, len(c), 3)])
    if "--final" in sys.argv:
        os.makedirs(dst, exist_ok=True); V.grid([[g[2] for g in ok[k:k + 12]] for k in range(0, len(ok), 12)]).save(os.path.join(dst, "all_new.jpg"), quality=90)
        for n, c in enumerate(pages): sheet(c).save(os.path.join(dst, "before_after_%d.jpg" % (n + 1)), quality=88)
    else: sheet(ok).save(dst)

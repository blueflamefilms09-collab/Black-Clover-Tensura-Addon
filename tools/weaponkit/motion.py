"""The approved Thunderbolts and Starsplitter (hammers.py) with the moving pieces of their upgraded meshes kept. Run once: it reads the mesh it replaces.
The new hammer's skin is stacked under the old one, so the kept pieces keep their own texture."""
import json, os, sys, tempfile
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.dont_write_bytecode = True
from hammers import *
from PIL import Image

R = V.A


def quads(lines):
    """[(line index, layer, group, [[x,y,z,u,v,...]*4], tail)] for q / qn lines."""
    out, g = [], "-"
    for n, l in enumerate(lines):
        t = l.split()
        if t[:1] == ["g"]: g = t[1]
        if t[:1] not in (["q"], ["qn"]): continue
        step = 8 if t[0] == "qn" else 5
        out.append((n, int(t[1]), g, [[float(x) for x in t[2 + k * step:2 + (k + 1) * step]] for k in range(4)], t[2 + 4 * step:], t[0]))
    return out


def line(layer, verts, tail, kind):
    return " ".join([kind, str(layer)] + ["%.3f %.3f %.3f %.3f %.3f" % tuple(v[:5]) + ("" if len(v) == 5 else " %.4f %.4f %.4f" % tuple(v[5:])) for v in verts] + tail)


def fresh(f, t, parts=None):
    i = f.__name__; old = V.load(os.path.join(R, "weapon_meshes/classic_relic", i + ".txt"))
    grip = V.grip_of(old, "hammer"); y = old["quads"][1][..., 1]; y0, y1 = y.min(), y.max()
    w = f()
    if parts: w.q = [q for q in w.q if q[0] in parts]                      # the far-away mesh: head blocks and haft only, same skin
    export(w, i, t, old, grip, (grip[1] - y0) / (y1 - y0) * 128, 128)
    text = open(os.path.join(t, i + ".txt")).read()
    return text, quads(text.splitlines()), Image.open(os.path.join(t, i + ".png")).convert("RGBA"), Image.open(os.path.join(t, i + "_glow.png")).convert("RGBA")


def atlas(path, new, oh, w):
    old = Image.open(path).convert("RGBA")
    c = Image.new("RGBA", (w, oh + new.height if new else old.height), (0, 0, 0, 0)); c.paste(old, (0, 0))
    if new: c.paste(new, (0, oh))
    return c


def lod_of(f, text, size):
    """text = the merged full mesh: its header, then only the new head and haft."""
    with tempfile.TemporaryDirectory() as t:
        _, new, img, _ = fresh(f, t, ("head", "pole"))
    head = [l for l in text.splitlines() if not l.startswith(("qn ", "q ", "g ", "lod ", "# part "))]
    if "\ng -" in text: head.append("g -")
    return "\n".join(head + body_of(new, img, size)) + "\n"


def body_of(new, img, size):                                             # qn: the upgraded renderers want a normal per corner
    W, H = size
    return [line(layer, [v[:3] + [v[3] * img.width / W, (H - img.height + v[4] / 128 * img.height) / H * 128] + [float(x) for x in tail] for v in vs], [], "qn")
            for _, layer, _, vs, tail, _ in new]


def build(f, mesh, skindir, move):
    i = f.__name__; lines = open(os.path.join(R, mesh)).read().splitlines()
    skin = os.path.join(R, skindir, i)
    W, OH = Image.open(skin + ".png").size
    with tempfile.TemporaryDirectory() as t:
        text, new, img, glow = fresh(f, t)
    H = OH + img.height
    old = quads(lines); kept = move(lines, old, new)                      # {line index: moved verts}
    out = []
    drop = {q[0] for q in old} - set(kept)
    for n, l in enumerate(lines):
        if n in drop: continue
        if n in kept:
            q = next(q for q in old if q[0] == n)
            vs = [v[:4] + [v[4] * OH / H] + v[5:] for v in kept[n]]
            out.append(line(q[1], vs, q[4], q[5]))
        else: out.append(l)
    body = body_of(new, img, (W, H))
    at = next((n for n, l in enumerate(out) if l.startswith("g -")), None)
    at = next(n for n, l in enumerate(out) if l.startswith(("qn ", "q ", "g "))) if at is None else at + 1
    out[at:at] = body
    atlas(skin + ".png", img, OH, W).save(skin + ".png", optimize=True)
    atlas(skin + "_glow.png", glow, OH, W).save(skin + "_glow.png", optimize=True)
    if os.path.exists(skin + "_veins.png"): atlas(skin + "_veins.png", Image.new("RGBA", img.size), OH, W).save(skin + "_veins.png", optimize=True)
    open(os.path.join(R, "weapon_meshes", i + ".txt"), "w").write(text.replace("# PREVIEW, not in the mod: tools/weaponkit", "# made by tools/weaponkit/motion.py"))
    d = os.path.join(R, "textures/entity/weapon", i)                     # the plain (upgrade off) look
    img.save(d + ".png", optimize=True); glow.save(d + "_glow.png", optimize=True)
    return "\n".join(out) + "\n", len(body), len(kept), lod_of(f, "\n".join(out), (W, H))


def centre(vs): y = [v[1] for q in vs for v in q]; return (min(y) + max(y)) / 2


def head_of(new):                                                        # the widest quads are the head
    big = [q[3] for q in new if max(abs(v[0]) for v in q[3]) > 15 and min(v[1] for v in q[3]) > 60]
    return centre(big), max(abs(v[0]) for q in big for v in q)


def move_thunder(lines, old, new):
    parts = {l.split()[2]: (int(l.split()[3]), int(l.split()[4])) for l in lines if l.startswith("# part ")}
    at = lambda *n: {k for p in n for k in range(parts[p][0], sum(parts[p]))}
    cy, _ = head_of(new); dy = cy - centre([old[k][3] for k in at("head")])
    moving = at("up_bolt_0", "up_bolt_1", "up_bolt_2"); still = at("up_chain", "up_charm")
    kept = {}
    for k, (n, layer, g, vs, tail, kind) in enumerate(old):
        if layer >= 3 or k in moving: kept[n] = [[v[0], v[1] + dy] + v[2:] for v in vs]
        elif k in still: kept[n] = vs
    for n, l in enumerate(lines):
        t = l.split()
        if t[:1] == ["orbit"]: t[3] = "%.3f" % (float(t[3]) + dy); lines[n] = " ".join(t)
    return kept


def move_star(lines, old, new):
    cy, half = head_of(new); dy = cy - 157.5; sx = half / 45.2
    kept = {}
    for n, layer, g, vs, tail, kind in old:
        if g == "chain": kept[n] = vs
        elif g == "face_glow" or (g == "-" and layer == 1): kept[n] = [[v[0] * sx, v[1] + dy] + v[2:] for v in vs]     # the light and the void shimmer sit on the striking faces
        elif g != "-": kept[n] = [[v[0], v[1] + dy] + v[2:] for v in vs]
    for n, l in enumerate(lines):
        t = l.split()
        if t[:1] == ["fl"]: t[1] = "%.3f" % (float(t[1]) * sx); t[2] = "%.3f" % (float(t[2]) + dy); lines[n] = " ".join(t)
    move_star.dy = dy
    return kept


def js(i, f):
    p = os.path.join(R, "visual_upgrade", i + ".json"); d = json.load(open(p)); f(d)
    open(p, "w").write(json.dumps(d, indent=1) + "\n")


if __name__ == "__main__":
    text, a, b, lod = build(hammer_of_thunderbolts, "weapon_meshes/up/hammer_of_thunderbolts.txt", "textures/entity/weapon/up", move_thunder)
    for n, x in (("", text), ("_lod", lod)): open(os.path.join(R, "weapon_meshes/up/hammer_of_thunderbolts%s.txt" % n), "w").write(x)
    js("hammer_of_thunderbolts", lambda d: d["lod"].update(skin="up/hammer_of_thunderbolts.png", glow="up/hammer_of_thunderbolts_glow.png"))
    print("thunder: new", a, "kept", b)
    text, a, b, lod = build(starsplitter_hammer, "weapon_meshes_vu/starsplitter_hammer.txt", "textures/entity/weapon_vu", move_star)
    open(os.path.join(R, "weapon_meshes_vu/starsplitter_hammer.txt"), "w").write(text)
    lod = lod.replace("skin starsplitter_hammer_lod", "skin starsplitter_hammer")
    open(os.path.join(R, "weapon_meshes_vu/starsplitter_hammer_lod.txt"), "w").write(lod)
    print("star: lod quads", lod.count("\nqn "))

    def pivots(d):
        for k, g in d["groups"].items():
            if k != "chain" and "pivot" in g: g["pivot"][1] = round(g["pivot"][1] + move_star.dy, 3)
    js("starsplitter_hammer", pivots)
    print("star: new", a, "kept", b, "dy", round(move_star.dy, 2))

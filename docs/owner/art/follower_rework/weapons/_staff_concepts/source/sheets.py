"""concepts_N.png: six staffs each, today's look and the idea side by side.  python sheets.py [N ...]   python sheets.py try id ... (heads only, to the temp folder)"""
import os, sys, tempfile, textwrap
from PIL import Image, ImageDraw
import numpy as np
import kit
from concepts import C, I
from current import F, frame, views
from staffs import STAFFS
W = os.path.join(kit.HERE, "..", "..")
DONE = {  # these three already have an approved or finished design of their own; it is shown, not redrawn
    "emberwake_staff": ("emberwake_staff_v2/model/emberwake_staff.txt", "emberwake_staff_v2/model/emberwake_staff", dict(el="Fire", centre="its blazing orb (kept, owner)", rune="a circle of fire runes round the orb (owner)",
        idea="Kept. Shown: the version 2 preview in ../emberwake_staff_v2.", why="The owner asked to keep the orb and a circle of runes that fit fire.", keeps="everything", new=False)),
    "wavecaller_staff": ("wavecaller_staff_v2/staff_mesh.txt", "wavecaller_staff_v2/staff_skin", dict(el="Water", centre="her water orb in the golden fork (kept, owner)", rune="none: two water streams instead",
        idea="Kept. Shown: the version 2 preview in ../wavecaller_staff_v2.", why="\"Beautiful. Genuinely beautiful.\" Do not redesign.", keeps="everything", new=False)),
    "starless_orrery": ("rimefang_orrery/export/weapon_meshes/starless_orrery.txt", "rimefang_orrery/export/textures/starless_orrery", dict(el="Void", centre="a black star with an eclipse rim on a gold crescent", rune="none: its five gold stars circle it",
        idea="Not redrawn. Shown: the remake that already waits for the owner in ../rimefang_orrery.", why="Its lore names a void sphere ringed in violet with five stars.", keeps="see its own DESIGN.md", new=False)),
}


def scene(i):
    S = kit.Scene(); C[i](S)
    assert S.magic <= R_BUDGET, (i, S.magic)
    return S


R_BUDGET = kit.R.BUDGET


def idea(i, w1, w2, h, ss=2):
    if i in DONE:
        m, s, _ = DONE[i]; return frame(*kit.meshfile(os.path.join(W, m), os.path.join(W, s)), w1, w2, h, ss)
    S, k = scene(i), I[i]; p = np.concatenate([q[0] for q in S.q]); lo, hi = p.min(0), p.max(0)
    return (kit.render(S.q, w1, h, np.array([(lo[0] + hi[0]) / 2, (lo[1] + hi[1]) / 2, 0]), max((hi[1] - lo[1]) * 1.06, (hi[0] - lo[0]) * 1.06 * h / w1), ss=ss, texel=.8), kit.render(S.q, w2, h, np.array([k.get("cx", 0), k.get("cy", .8), 0]), k.get("tall", 25), ss=ss))


def panel(i, name, no):
    PW, PH, H = 1000, 640, 460
    o = Image.new("RGB", (PW, PH), (20, 22, 34)); d = ImageDraw.Draw(o)
    k = DONE[i][2] if i in DONE else I[i]
    a, b = views(i, 90, 220, H - 40); c, e = idea(i, 130, 500, H)
    d.text((14, 8), f"{no}. {name}", font=F(23, 1), fill=(244, 244, 250)); d.text((PW - 14, 14), k["el"], font=F(16, 1), fill=(150, 190, 255), anchor="ra")
    y = 44
    o.paste(a, (14, y + 40)); o.paste(b, (104, y + 40)); o.paste(c, (346, y + 24)); o.paste(e, (476, y + 24))
    d.text((14, y + 12), "TODAY", font=F(15, 1), fill=(160, 164, 182)); d.text((346, y + 2), "IDEA" if k.get("new", 1) else "ALREADY DESIGNED", font=F(15, 1), fill=(255, 214, 120))
    y += H + 30
    for lab, t in (("Centrepiece: ", k["centre"]), ("Runes: ", k["rune"]), ("", k["idea"])):
        for n, l in enumerate(textwrap.wrap(lab + t, 118)):
            d.text((14, y), l, font=F(15, 0), fill=(222, 225, 236) if lab else (168, 173, 192))
            if n == 0 and lab: d.text((14, y), lab, font=F(15, 0), fill=(255, 214, 120))
            y += 20
    d.rectangle((0, 0, PW - 1, PH - 1), outline=(58, 64, 92))
    return o


if __name__ == "__main__":
    if sys.argv[1:2] == ["try"]:
        ids = sys.argv[2:]; cols = 4
        im = Image.new("RGB", (cols * 440, -(-len(ids) // cols) * 400))
        for n, i in enumerate(ids):
            a, b = idea(i, 100, 330, 390, 1); im.paste(a, (n % cols * 440, n // cols * 400)); im.paste(b, (n % cols * 440 + 100, n // cols * 400))
        im.save(os.path.join(os.environ.get("STAFF_TMP") or tempfile.mkdtemp(), "try.png")); sys.exit()
    if sys.argv[1:2] == ["alike"]:                                              # are any two heads the same shape? overlap of the outlines, front view
        M = {}
        for i in C:
            S = scene(i); q = [(p, u, dict(l, kind="solid", col=np.array([255.] * 3), light=1, su=1, sv=1, seed=0)) for p, u, l in S.q if l["kind"] in ("solid", "glass")]
            M[i] = np.asarray(kit.render(q, 110, 125, np.array([I[i].get("cx", 0), .8, 0]), 25, yaw=0, pitch=0, ss=1, bg=np.zeros(3)).convert("L")) > 60
        L = list(M); r = sorted(((M[a] & M[b]).sum() / (M[a] | M[b]).sum(), a, b) for x, a in enumerate(L) for b in L[x + 1:])[::-1]
        for v, a, b in r[:8]: print("%.2f  %s / %s" % (v, a, b))
        assert r[0][0] < .8 and len({I[i]["centre"] for i in C}) == len({I[i]["rune"] for i in C}) == len(C); sys.exit()
    n = -(-len(STAFFS) // 6)
    for s in [int(x) for x in sys.argv[1:]] or range(1, n + 1):
        part = STAFFS[(s - 1) * 6:s * 6]
        im = Image.new("RGB", (2030, 84 + -(-len(part) // 2) * 650), (12, 13, 21)); d = ImageDraw.Draw(im)
        d.text((14, 8), f"Staff concepts, sheet {s} of {n}", font=F(28, 1), fill=(240, 240, 248))
        d.text((14, 48), "Offline concept renders, not the game. Nothing is in the mod. Left: the shipped model. Right: the idea as a quick block model.", font=F(16), fill=(176, 180, 196))
        for k, (i, name) in enumerate(part): im.paste(panel(i, name, (s - 1) * 6 + k + 1), (10 + k % 2 * 1010, 84 + k // 2 * 650)); print(i, flush=True)
        im.save(os.path.join(kit.HERE, "..", f"concepts_{s}.png"), optimize=True)

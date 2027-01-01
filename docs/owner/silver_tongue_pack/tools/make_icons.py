"""Own drawings: a golden scale over a contract (Unique), the same scale under a roof with a crown (Ultimate). Moving: the scale tips, the seal glows. python tools/make_icons.py"""
import json, math, os
from PIL import Image, ImageDraw
S = 8; N = 12; A = "assets/anime_multiverse/textures/skill/"; os.makedirs(A + "anim", exist_ok=True)
def frame(t, ult):
    im = Image.new("RGBA", (32 * S, 32 * S), (0, 0, 0, 0)); d = ImageDraw.Draw(im); w = 2 * math.pi * t / N
    def p(*a): return [v * S for v in a]
    bg, rim = ((34, 12, 44), (214, 168, 64)) if ult else ((44, 14, 18), (176, 130, 52))
    d.rounded_rectangle(p(1, 1, 31, 31), 4 * S, fill=rim); d.rounded_rectangle(p(2, 2, 30, 30), 3 * S, fill=bg)
    g = int(26 + 14 * math.sin(w)); d.ellipse(p(6, 5, 26, 25), fill=tuple(min(255, c + g) for c in bg))
    d.polygon(p(9, 19, 24, 19, 25, 29, 8, 29), fill=(232, 214, 170)); d.line(p(11, 22, 21, 22), fill=(120, 92, 60), width=S); d.line(p(11, 25, 18, 25), fill=(120, 92, 60), width=S)
    r = 2.1 + .35 * math.sin(w); d.ellipse(p(22 - r, 26 - r, 22 + r, 26 + r), fill=(200 + int(40 * math.sin(w)), 34, 40)); d.ellipse(p(21.2, 25.2, 22, 26), fill=(255, 170, 150))
    gold, hi = (236, 190, 72), (255, 236, 160); k = 2.2 * math.sin(w); top = 9
    d.line(p(16, 6, 16, 20), fill=gold, width=int(1.6 * S)); d.line(p(7, top + k, 25, top - k), fill=gold, width=int(1.5 * S)); d.line(p(7, top - .4 + k, 25, top - .4 - k), fill=hi, width=S // 3)
    for x, y in ((7, top + k), (25, top - k)):
        d.line(p(x, y, x - 3, y + 6), fill=hi, width=S // 3); d.line(p(x, y, x + 3, y + 6), fill=hi, width=S // 3); d.pieslice(p(x - 3.6, y + 3, x + 3.6, y + 9), 0, 180, fill=gold)
    if ult: d.polygon(p(11, 7, 11, 3, 13.5, 5, 16, 2.4, 18.5, 5, 21, 3, 21, 7), fill=hi); d.ellipse(p(15.1, 4.4, 16.9, 6.2), fill=(210, 40, 60))
    else: d.ellipse(p(14.4, 4.4, 17.6, 7.6), fill=hi)
    s = (t * 32 / N * 1.5) % 48 - 8; sh = Image.new("RGBA", im.size, (0, 0, 0, 0)); ImageDraw.Draw(sh).polygon(p(s, 2, s + 3, 2, s - 5, 30, s - 8, 30), fill=(255, 255, 255, 34)); m = Image.new("L", im.size, 0); ImageDraw.Draw(m).rounded_rectangle(p(2, 2, 30, 30), 3 * S, fill=255)
    im.paste(Image.alpha_composite(im, sh), (0, 0), m); return im.resize((32, 32), Image.LANCZOS)
F = {}
for n, u in (("silver_tongue", False), ("mephisto", True)):
    f = F[n] = [frame(t, u) for t in range(N)]; f[0].save(A + n + ".png"); st = Image.new("RGBA", (32, 32 * N))
    for i, x in enumerate(f): st.paste(x, (0, 32 * i))
    st.save(A + f"anim/{n}_anim.png"); json.dump({"animation": {"frametime": 3, "interpolate": False}}, open(A + f"anim/{n}_anim.png.mcmeta", "w"), indent=2)
show = []
for t in range(N):
    b = Image.new("RGB", (560, 288), (28, 26, 34))
    for i, f in enumerate(F.values()): x = f[t].resize((256, 256), Image.NEAREST); b.paste(x, (16 + 272 * i, 16), x)
    show.append(b)
show[0].save("images/icons.gif", save_all=True, append_images=show[1:], duration=150, loop=0); show[3].save("images/icons_still.png")

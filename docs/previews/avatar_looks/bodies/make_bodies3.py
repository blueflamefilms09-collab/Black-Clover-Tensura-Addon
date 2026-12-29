"""Painted avatar bodies, group 3 of 3, for the owner's yes. Same builder as group 1. Nothing here is in the mod yet."""
import os
D = os.path.dirname(os.path.abspath(__file__))
exec(open(os.path.join(D, "make_bodies.py")).read().split("LOOKS = [")[0])

LOOKS = [
    ("giant", body("giant", "asta", ramp("#b98a68"), "#4a3020", ("#8a6a10", "#e8c24a"), "#6a5038", "#8a7a5a", "#b9bac6", "#4a3c2a", "#33281c", 6, 2, bare=True),
     [B([4, 26, -1], [1, 2, 1], "s"), B([-3, 23, -4.8], [6, 2, 1], "h", mir=False), B([-2, 22, -4.6], [4, 1, 1], "h", mir=False), B([4.2, 28.5, -4.4], [1, 2, 1], "i")], {"i": "#8a8a94"}),
    ("wight", body("wight", "folgen", ramp("#cfd2c0"), "#7a8a86", ("#1a6a7a", "#5af0e8"), "#2c2f38", "#4a5a52", "#8a8a94", "#23252c", "#17181d", 12, 9, open_front=False),
     [B([-4.5, 32, -4.5], [9, 1, 9], "r", mir=False), B([-4.5, 24, 3.6], [9, 8, 1], "r", mir=False), B([4, 26, -4.5], [1, 6, 8], "r")], {"r": "#3a3f4a"}),
    ("vampire", body("vampire", "charlotte", ramp("#ddd0d4"), "#d8d6de", ("#8a1020", "#ff4050"), "#1f1a26", "#7a1228", "#d9a93c", "#1a1620", "#100d14", 12, 9),
     [B([4, 26, -1], [1, 2, 1], "s"), B([5, 27, -.6], [1, 1, 1], "s"), B([1, 24, 3], [4, 4, 1], "k", r=(0, -20, 0))], {"k": "#7a1228"}),
]

sheet = []
for n, (name, s, boxes, cols) in enumerate(LOOKS, 1):
    s.save(os.path.join(D, name + ".png")); geo = os.path.join(D, "pmx_" + name)
    quads = skin_quads(s.img, s.slim)
    if boxes:
        a = pieces(s, boxes, cols); a.save(geo, kit=True); quads += geo_quads(geo + ".geo.json", a.img)
    t = turnaround(quads, 9, size=(28, 42), center=(0, 19, 0), yaws=(0, 40, 180)).convert("RGB")
    ImageDraw.Draw(t).text((8, 6), f"{n} {name.title()}", fill=(255, 225, 130)); sheet.append(t)
w, h = sheet[0].size; out = Image.new("RGB", (w * 2, h * 2), (58, 62, 72))
for i, t in enumerate(sheet): out.paste(t, ((i % 2) * w, (i // 2) * h))
out.save(os.path.join(D, "group3.png")); print(out.size)

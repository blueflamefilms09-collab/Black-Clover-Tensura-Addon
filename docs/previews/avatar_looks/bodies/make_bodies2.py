"""Painted avatar bodies, group 2 of 3, for the owner's yes. Same builder as group 1. Nothing here is in the mod yet."""
import os
D = os.path.dirname(os.path.abspath(__file__))
exec(open(os.path.join(D, "make_bodies.py")).read().split("LOOKS = [")[0])

LOOKS = [
    ("human", body("human", "asta", HUMAN, "#6a4630", ("#1f4f8a", "#5b9ad9"), "#4a5a6a", "#d8d6c0", "#d9a93c", "#4a4038", "#4a2e1e", 8, 9), [], {}),
    ("goblin", body("goblin", "folgen", ramp("#8fb04a"), "#4a3a2a", ("#8a1020", "#ff4050"), "#8a5a30", "#b9a878", "#c8443c", "#5a4632", "#3a2a20", 6, 3),
     [B([4, 26, -1], [2, 2, 1], "s"), B([6, 27, -.7], [2, 1, 1], "s"), B([8, 28, -.4], [1, 1, 1], "s"), B([-.5, 26, -5], [1, 1, 1], "s", mir=False)], {}),
    ("merfolk", body("merfolk", "noelle", ramp("#7fb8c4"), "#1f7a8a", ("#6d3a78", "#c679bd"), "#2a5a8a", "#bfe0e0", "#d9a93c", "#1f4a5a", "#18343f", 6, 3, slim=True),
     [B([4, 25.5, -1], [1, 4, 1], "f"), B([5, 26.5, -.5], [1, 3, 1], "f"), B([6, 27.5, 0], [1, 2, 1], "f"), B([-.5, 32, -2], [1, 2, 4], "f", mir=False)], {"f": "#3fc0c8"}),
    ("harpy", body("harpy", "hinata", HUMAN, "#c96a9a", ("#8a6a10", "#e8c24a"), "#e8e0d8", "#c96a9a", "#d9a93c", "#d9a93c", "#8a6a10", 7, 10, slim=True),
     [B([-.5, 32, -3], [1, 3, 1], "f", r=(-20, 0, 0), mir=False), B([-.5, 32, -1], [1, 4, 1], "f", r=(-35, 0, 0), mir=False), B([4, 27, 0], [1, 2, 3], "f", r=(20, 20, 0)), B([4, 29, 1], [1, 1, 3], "f", r=(30, 25, 0))], {"f": "#f2e6f0"}),
    ("slime", body("slime", "shizu", ramp("#7fc8e8"), "#5aa8e0", ("#1f4f8a", "#5b9ad9"), "#4a90c8", "#a8dcf0", "#e8f6ff", "#3a78b0", "#2f6090", 9, 8, open_front=False),
     [B([-1, 32, -1], [2, 1, 2], "h", mir=False), B([-.5, 33, -.5], [1, 2, 1], "h", mir=False), B([.5, 34, -.5], [1, 1, 1], "h", mir=False)], {}),
    ("dwarf", body("dwarf", "asta", HUMAN, "#a8402c", ("#1d5a3c", "#54b06a"), "#6a6a74", "#8a5a30", "#d9a93c", "#46382c", "#2e2a26", 8, 9),
     [B([-3, 23, -5], [6, 3, 1], "h", mir=False), B([-2, 20, -4.8], [4, 3, 1], "h", mir=False), B([-1, 18, -4.6], [2, 2, 1], "h", mir=False), B([-2, 21, -5.2], [1, 1, 1], "g", mir=False), B([1, 21, -5.2], [1, 1, 1], "g", mir=False)], {"g": "#d9a93c"}),
]

sheet = []
for n, (name, s, boxes, cols) in enumerate(LOOKS, 1):
    s.save(os.path.join(D, name + ".png")); geo = os.path.join(D, "pmx_" + name)
    quads = skin_quads(s.img, s.slim)
    if boxes:
        a = pieces(s, boxes, cols); a.save(geo, kit=True); quads += geo_quads(geo + ".geo.json", a.img)
    t = turnaround(quads, 9, size=(28, 42), center=(0, 19, 0), yaws=(0, 40, 180)).convert("RGB")
    ImageDraw.Draw(t).text((8, 6), f"{n} {name.title()}", fill=(255, 225, 130)); sheet.append(t)
w, h = sheet[0].size; out = Image.new("RGB", (w * 2, h * 3), (58, 62, 72))
for i, t in enumerate(sheet): out.paste(t, ((i % 2) * w, (i // 2) * h))
out.save(os.path.join(D, "group2.png")); print(out.size)

"""Black Thunder Awakening preview: the skill icon (hand-placed pixel art by script) and three effect pictures on the step 3 model. Preview only.
Run: python tools/fran_race/gen_awakening_preview.py OUT_DIR"""
import random, sys, tempfile
from pathlib import Path
from PIL import Image, ImageDraw
import gen_cat_parts as cat

BLACK, EDGE, HOT, GOLD = (8, 6, 14), (150, 80, 235), (228, 200, 255), (250, 196, 40)

def icon():
    """32 px, full-bleed: a black bolt with a violet edge between two gold cat eyes."""
    im = Image.new("RGB", (32, 32)); d = ImageDraw.Draw(im)
    for y in range(32):
        for x in range(32):
            r = min(1, ((x - 16) ** 2 + (y - 16) ** 2) ** .5 / 20)
            im.putpixel((x, y), tuple(int(a + (b - a) * r) for a, b in zip((104, 66, 160), (22, 14, 40))))
    bolt = [(20, 1), (9, 17), (15, 17), (11, 30), (24, 12), (17, 12), (24, 1)]
    for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1)): d.polygon([(x + dx, y + dy) for x, y in bolt], fill=EDGE)
    d.polygon(bolt, fill=BLACK)
    d.line([(21, 2), (13, 14)], fill=HOT)
    for x in (2, 22):                                                  # two gold cat eyes with slit pupils
        d.polygon([(x, 8), (x + 2, 6), (x + 5, 6), (x + 7, 8), (x + 5, 10), (x + 2, 10)], fill=GOLD, outline=BLACK)
        d.line([(x + 3, 7), (x + 3, 9)], fill=BLACK); d.line([(x + 4, 7), (x + 4, 9)], fill=BLACK)
    return im

def arc(d, a, b, r, w=5, jag=18):
    pts = [a] + [(a[0] + (b[0] - a[0]) * i / 5 + r.uniform(-jag, jag), a[1] + (b[1] - a[1]) * i / 5 + r.uniform(-jag, jag)) for i in range(1, 5)] + [b]
    d.line(pts, fill=EDGE, width=w + 5, joint="curve"); d.line(pts, fill=BLACK, width=w, joint="curve")

def model(yaw, tmp, width=44):
    p = tmp / "g.geo.json"; p.write_text(cat.json.dumps(cat.geo(3)))
    q = cat.sr.skin_quads(cat.skin(3)) + cat.sr.geo_quads(p, cat.texture())
    return cat.sr.draw(q, yaw, 8, 11, size=(width, 44), center=(0, 19, 0), bg=(150, 160, 176))

def effects(tmp):
    r = random.Random(4)
    a = model(20, tmp); d = ImageDraw.Draw(a); w, h = a.size
    for _ in range(8):                                                 # body arcs: short, close to the skin
        x, y = w / 2 + r.uniform(-110, 110), r.uniform(70, h - 80)
        arc(d, (x, y), (x + r.uniform(-70, 70), y + r.uniform(-70, 70)), r, 3, 10)
    b = model(90, tmp); d = ImageDraw.Draw(b)
    for y in (150, 230, 300, 370): arc(d, (20, y), (w / 2 - 70, y), r, 4, 14)     # dash trail behind (the model faces right)
    c = model(90, tmp); d = ImageDraw.Draw(c)
    for k in (-45, 0, 45): arc(d, (w - 150 + k, 170), (w - 60 + k, 340), r, 6, 8)             # three claw cuts in front
    out = Image.new("RGB", (w * 3 + 16, h), (0, 0, 0))
    for i, (im, name) in enumerate(((a, "Awakened: black arcs, tail up, gold eyes"), (b, "Blackbolt Step: dash trail (faces right)"), (c, "Thunder Fang: claw cuts (faces right)"))):
        ImageDraw.Draw(im).text((8, 6), name, fill=(10, 10, 20)); out.paste(im, (i * (w + 8), 0))
    return out

if __name__ == "__main__":
    out = Path(sys.argv[1]); out.mkdir(parents=True, exist_ok=True)
    ic = icon(); ic.save(out / "black_thunder_awakening_icon.png")
    with tempfile.TemporaryDirectory() as t: fx = effects(Path(t))
    sheet = Image.new("RGB", (fx.width, fx.height + 280), (34, 34, 42)); d = ImageDraw.Draw(sheet)
    d.text((16, 8), "Black Thunder Awakening icon: large, then real size on a dark and a light slot", fill=(230, 230, 240))
    sheet.paste(ic.resize((224, 224), Image.NEAREST), (16, 32))
    for i, bg in enumerate(((30, 30, 30), (198, 198, 198))):
        x = 280 + i * 90; d.rectangle([x, 100, x + 71, 171], fill=bg); sheet.paste(ic.resize((64, 64), Image.NEAREST), (x + 4, 104))
    sheet.paste(fx, (0, 280)); sheet.save(out / "black_thunder_awakening_preview.png")

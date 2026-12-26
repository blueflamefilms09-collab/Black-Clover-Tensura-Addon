"""Black Cat ears and tail, six ranks: writes preview geo + texture and renders front / side / back. With --assets it also writes the game files (assets/anime_multiverse/black_cat, textures/entity/black_cat_parts.png).
Run: python tools/fran_race/gen_cat_parts.py OUT_DIR. Script-written cubes (no Blender or Blockbench in the session)."""
import json, random, sys
from pathlib import Path
from PIL import Image, ImageDraw
ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "npc_skin_guide/tools"))
import skin_render as sr

FUR, STRIPE, INNER, GOLD = (30, 27, 38), (86, 74, 112), (122, 72, 100), (250, 196, 40)
THUNDER = (190, 120, 255)
SW = {"fur": (0, FUR), "stripe": (16, STRIPE), "inner": (32, INNER), "gold": (48, GOLD), "thunder": (64, THUNDER)}

def texture():
    im = Image.new("RGBA", (128, 16)); r = random.Random(7)
    for x, col in SW.values():
        for i in range(16):
            for j in range(16):
                d = r.choice((-6, -3, 0, 0, 3, 7)); im.putpixel((x + i, j), tuple(max(0, min(255, c + d)) for c in col) + (255,))
    for x, y in ((80, 0), (81, 0), (84, 0), (85, 0), (80, 1), (81, 1), (84, 1), (85, 1)): im.putpixel((x, y), ((44, 20, 30) if x in (81, 84) else (255, 232, 120) if y == 0 else GOLD) + (255,))   # the gold eyes of ranks 5 and 6 (BlackCatClient): a slit pupil on the inner side
    return im

def cube(o, s, c="fur"):
    x = SW[c][0]; sx, sy, sz = s
    size = {"north": (sx, sy), "south": (sx, sy), "east": (sz, sy), "west": (sz, sy), "up": (sx, sz), "down": (sx, sz)}
    return {"origin": list(o), "size": list(s), "uv": {f: {"uv": [x, 0], "uv_size": [max(1, round(a)), max(1, round(b))]} for f, (a, b) in size.items()}}

def ear(side, step):
    """A small stepped triangle near the side of the head (top of the head is y 32); side -1 right, +1 left."""
    cx = side * 2.6
    rows = [(3.2, 0.7), (2.6, 0.7), (1.8, 0.7), (0.9, 0.6)]
    out, y = [], 32.0
    for i, (w, h) in enumerate(rows):
        x = cx + side * i * 0.16                     # leans outwards
        out.append(cube((x - w / 2, y, -1.6), (w, h, 0.9)))
        if i < 3: out.append(cube((x - (w - 1.1) / 2, y, -1.72), (w - 1.1, h, 0.2), "thunder" if step == 6 else "inner"))
        y += h
    return {"name": "ear_r" if side < 0 else "ear_l", "pivot": [cx, 32, -1], "cubes": out}

def tail(step):
    """A thin chain from the lower back (z+ is behind): it drops, then sweeps up into a hooked tip. Positive angle lifts the far end."""
    t, seg = 1.2 + 0.06 * (step - 1), 2.0
    stripes = {1: (), 2: (8,), 3: (6, 8), 4: (4, 6, 8), 5: (4, 6, 8), 6: (2, 4, 6)}[step]
    bends = [-50, -15, 5, 15, 18, 18, 18, 22, 28, 32]          # each bends from the one before
    bones, z, parent = [], 2.0, None
    for i, a in enumerate(bends):
        cubes = [cube((-t / 2, 13 - t / 2, z - 0.35), (t, t, seg + 0.7), "thunder" if step == 6 and i > 7 else "fur")]
        if i in stripes: cubes.append(cube((-t / 2 - 0.05, 13 - t / 2 - 0.05, z + 0.4), (t + 0.1, t + 0.1, 0.9), "stripe"))
        b = {"name": f"tail{i}", "pivot": [0, 13, z], "rotation": [a, 0, 0], "cubes": cubes}
        if parent: b["parent"] = parent
        bones.append(b); parent = b["name"]; z += seg
    return bones

def geo(step):
    assert 1 <= step <= 6
    return {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": f"geometry.black_cat_{step}", "texture_width": 128, "texture_height": 16},
            "bones": [ear(-1, step), ear(1, step)] + tail(step)}]}

def skin(step):
    """A plain stand-in player so the parts can be judged; the game keeps the player's own skin."""
    im = Image.new("RGBA", (64, 64)); d = ImageDraw.Draw(im)
    def box(u, v, s, col):
        for x, y, w, h in sr.box_uv(u, v, s).values(): d.rectangle([x, y, x + w - 1, y + h - 1], fill=col)
    skin_c, hair, cloth, leg = (232, 190, 160), (44, 40, 54), (110, 118, 134), (66, 70, 84)
    box(0, 0, (8, 8, 8), skin_c); box(16, 16, (8, 12, 4), cloth); box(40, 16, (4, 12, 4), skin_c); box(32, 48, (4, 12, 4), skin_c); box(0, 16, (4, 12, 4), leg); box(16, 48, (4, 12, 4), leg)
    for f, (x, y, w, h) in sr.box_uv(0, 0, (8, 8, 8)).items():
        if f != "bottom": d.rectangle([x, y, x + w - 1, y + (h - 1 if f in ("top", "back") else 2)], fill=hair)
    eye = GOLD if step >= 5 else (70, 80, 110)
    for x in (9, 13): d.rectangle([x, 12, x + 1, 13], fill=eye)
    return im

if __name__ == "__main__":
    out = Path(sys.argv[1]); out.mkdir(parents=True, exist_ok=True); tex = texture(); tex.save(out / "black_cat_parts.png")
    rows = []
    for step, name in enumerate(("1  Black Cat", "2  Shadow Cat", "3  Black Tiger", "4  Storm Tiger", "5  Celestial Tiger", "6  Thunder Sovereign"), 1):
        p = out / f"black_cat_{step}.geo.json"; p.write_text(json.dumps(geo(step), indent=1))
        q = sr.skin_quads(skin(step)) + sr.geo_quads(p, tex)
        ims = [sr.draw(q, y, pitch, 11, size=w, center=(0, 19, 0), bg=(150, 160, 176)) for y, pitch, w in ((0, 4, (24, 42)), (35, 14, (32, 42)), (90, 4, (40, 42)), (180, 4, (24, 42)))]
        row = Image.new("RGB", (sum(i.width for i in ims), ims[0].height)); x = 0
        for i in ims: row.paste(i, (x, 0)); x += i.width
        ImageDraw.Draw(row).text((8, 6), name + "   (front, three-quarter, side, back)", fill=(10, 10, 20)); rows.append(row)
    sheet = Image.new("RGB", (rows[0].width, sum(r.height for r in rows) + 8)); y = 0
    for r in rows: sheet.paste(r, (0, y)); y += r.height + 4
    sheet.save(out / "black_cat_look_preview.png")
    if "--assets" in sys.argv:
        a = ROOT / "src/main/resources/assets/anime_multiverse"; (a / "black_cat").mkdir(exist_ok=True)
        for step in range(1, 7): (a / f"black_cat/black_cat_{step}.geo.json").write_text(json.dumps(geo(step), indent=1) + "\n")
        tex.save(a / "textures/entity/black_cat_parts.png")

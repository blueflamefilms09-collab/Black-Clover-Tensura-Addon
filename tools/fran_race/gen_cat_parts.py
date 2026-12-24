"""Black Cat ears and tail, three steps: writes preview geo + texture and renders front / side / back. With --assets it also writes the game files (assets/anime_multiverse/black_cat, textures/entity/black_cat_parts.png).
Run: python tools/fran_race/gen_cat_parts.py OUT_DIR. Script-written cubes (no Blender or Blockbench in the session)."""
import json, random, sys
from pathlib import Path
from PIL import Image, ImageDraw
ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "npc_skin_guide/tools"))
import skin_render as sr

FUR, STRIPE, INNER, GOLD = (30, 27, 38), (86, 74, 112), (122, 72, 100), (250, 196, 40)
SW = {"fur": (0, FUR), "stripe": (16, STRIPE), "inner": (32, INNER), "gold": (48, GOLD)}

def texture():
    im = Image.new("RGBA", (64, 16)); r = random.Random(7)
    for x, col in SW.values():
        for i in range(16):
            for j in range(16):
                d = r.choice((-6, -3, 0, 0, 3, 7)); im.putpixel((x + i, j), tuple(max(0, min(255, c + d)) for c in col) + (255,))
    return im

def cube(o, s, c="fur"):
    x = SW[c][0]; sx, sy, sz = s
    size = {"north": (sx, sy), "south": (sx, sy), "east": (sz, sy), "west": (sz, sy), "up": (sx, sz), "down": (sx, sz)}
    return {"origin": list(o), "size": list(s), "uv": {f: {"uv": [x, 0], "uv_size": [max(1, round(a)), max(1, round(b))]} for f, (a, b) in size.items()}}

def ear(side, step):
    """A stepped triangle of cubes on the head (top of the head is y 32); side -1 right, +1 left."""
    rows = [(3, 0), (2, 0.5), (1, 1)] if step == 1 else [(4, 0), (3, 0.5), (2, 1), (1, 1.5)]
    w0 = rows[0][0]; cx = side * (3.9 - w0 / 2)
    out = [cube((cx - w / 2 + side * (s - w0 / 2 + w / 2) * 0.6, 32 + i, -2), (w, 1, 1.5)) for i, (w, s) in enumerate(rows)]
    for i, (w, s) in enumerate(rows[:-2]):          # inner ear: a thin plate just in front
        iw = w - 1.4
        out.append(cube((cx - iw / 2 + side * (s - w0 / 2 + w / 2) * 0.6, 32 + i, -2.15), (iw, 1, 0.2), "inner"))
    return {"name": "ear_r" if side < 0 else "ear_l", "pivot": [side * 2, 32, -1], "cubes": out}

def tail(step):
    """A chain of segments from the lower back (z+ is behind); each bends from the one before. Positive angle lifts the far end."""
    thick = 2 if step == 1 else 3
    bends = {1: [-45, -15, 20, 30, 30], 2: [-40, -10, 25, 30, 30, 15], 3: [15, 30, 25, 15, 0, -20]}[step]
    bones, z, parent = [], 2.0, None
    for i, a in enumerate(bends):
        t = thick - (0.5 if i == len(bends) - 1 else 0)
        cubes = [cube((-t / 2, 13 - t / 2, z - 0.3), (t, t, 3.6))]
        if step > 1: cubes.append(cube((-t / 2 - 0.05, 13 - t / 2 - 0.05, z + 1.4), (t + 0.1, t + 0.1, 1.1), "stripe"))
        b = {"name": f"tail{i}", "pivot": [0, 13, z], "rotation": [a, 0, 0], "cubes": cubes}
        if parent: b["parent"] = parent
        bones.append(b); parent = b["name"]; z += 3
    return bones

def geo(step):
    assert step in (1, 2, 3)
    return {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": f"geometry.black_cat_{step}", "texture_width": 64, "texture_height": 16},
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
    eye = GOLD if step == 3 else (70, 80, 110)
    for x in (9, 13): d.rectangle([x, 12, x + 1, 13], fill=eye)
    return im

if __name__ == "__main__":
    out = Path(sys.argv[1]); out.mkdir(parents=True, exist_ok=True); tex = texture(); tex.save(out / "black_cat_parts.png")
    rows = []
    for step, name in enumerate(("1  Black Cat", "2  Black Tiger", "3  Black Celestial Tiger"), 1):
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
        for step in (1, 2, 3): (a / f"black_cat/black_cat_{step}.geo.json").write_text(json.dumps(geo(step), indent=1) + "\n")
        tex.save(a / "textures/entity/black_cat_parts.png")

"""Young Saiyans' monkey tails, one look per tree step, in the Black Cat parts format. Script-written cubes (no Blender or Blockbench in the session).
Run: python tools/saiyan/gen_tail_parts.py  (writes the geo files, the texture and docs/previews/saiyan_tails.png)."""
import json, random, sys
from pathlib import Path
from PIL import Image, ImageDraw
ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "npc_skin_guide/tools"))
import skin_render as sr
A = ROOT / "src/main/resources/assets/anime_multiverse"
# colour columns of the texture (16 px each)
COLS = {"brown": (122, 74, 44), "dark": (74, 46, 36), "gold": (232, 180, 56), "crimson": (150, 34, 40), "royal": (108, 16, 40), "tan": (170, 120, 74)}
NAMES = list(COLS)
# step: main colour, segments, thickness, segment length, the curl of the tip, the tuft (colour, size), rings (colour, every)
TAILS = {
    "saiyan":             ("brown", 12, 1.7, 2.0, 16, None, None),
    "elite_saiyan":       ("dark", 12, 1.4, 2.4, 20, ("brown", 1.9), None),
    "super_saiyan_blood": ("brown", 12, 1.8, 2.1, 18, ("gold", 2.3), None),
    "primal_saiyan":      ("crimson", 12, 2.3, 2.1, 14, ("crimson", 2.8), None),
    "primal_king":        ("royal", 14, 2.4, 2.1, 14, ("crimson", 3.0), ("gold", 4)),
    "half_saiyan":        ("tan", 9, 1.4, 1.7, 22, None, None),
}

def texture():
    im = Image.new("RGBA", (128, 16)); r = random.Random(11)
    for k, name in enumerate(NAMES):
        for i in range(16):
            for j in range(16):
                d = r.choice((-12, -6, 0, 0, 5, 12)); im.putpixel((k * 16 + i, j), tuple(max(0, min(255, c + d)) for c in COLS[name]) + (255,))
    return im

def cube(o, s, c):
    x = NAMES.index(c) * 16; sx, sy, sz = s
    size = {"north": (sx, sy), "south": (sx, sy), "east": (sz, sy), "west": (sz, sy), "up": (sx, sz), "down": (sx, sz)}
    return {"origin": [round(v, 3) for v in o], "size": [round(v, 3) for v in s], "uv": {f: {"uv": [x, 0], "uv_size": [max(1, round(a)), max(1, round(b))]} for f, (a, b) in size.items()}}

def geo(step):
    col, n, t, ln, curl, tuft, rings = TAILS[step]
    bones = []
    z = 2.0
    for i in range(n):
        # out and down from the back, level, then curling up like a monkey's
        angle = -52 if i == 0 else -14 if i == 1 else 4 if i < n // 2 else curl
        thick = t * (1 if i < n - 3 else 0.86)
        cubes = [cube((-thick / 2, 13 - thick / 2, z - 0.35), (thick, thick, ln + 0.7), col)]
        if rings and i % rings[1] == 2: cubes.append(cube((-thick / 2 - 0.2, 13 - thick / 2 - 0.2, z + 0.4), (thick + 0.4, thick + 0.4, 0.8), rings[0]))
        if i == n - 1 and tuft: 
            for k, (w, at, long) in enumerate(((1.0, 0.0, 0.8), (0.72, 0.8, 0.45), (0.4, 1.25, 0.35))):      # a brush that tapers to a point
                w *= tuft[1]; cubes.append(cube((-w / 2, 13 - w / 2, z + ln - 0.4 + at * tuft[1]), (w, w, long * tuft[1]), tuft[0]))
        b = {"name": f"tail{i}", "pivot": [0, 13, round(z, 3)], "rotation": [angle, 0, 0], "cubes": cubes}
        if i: b["parent"] = f"tail{i - 1}"
        bones.append(b); z += ln
    return {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": f"geometry.saiyan_tail.{step}", "texture_width": 128, "texture_height": 16}, "bones": bones}]}

def mannequin():
    im = Image.new("RGBA", (64, 64)); d = ImageDraw.Draw(im)
    for u, v, s, c in ((0, 0, (8, 8, 8), (196, 160, 130)), (16, 16, (8, 12, 4), (226, 116, 36)), (40, 16, (4, 12, 4), (196, 160, 130)), (32, 48, (4, 12, 4), (196, 160, 130)), (0, 16, (4, 12, 4), (44, 68, 150)), (16, 48, (4, 12, 4), (44, 68, 150))):
        for x, y, w, h in sr.box_uv(u, v, s).values(): d.rectangle([x, y, x + w - 1, y + h - 1], fill=c)
    return im

if __name__ == "__main__":
    tex = texture(); tex.save(A / "textures/entity/saiyan_tails.png")
    (A / "saiyan_tail").mkdir(exist_ok=True)
    rows = []
    for step in TAILS:
        p = A / "saiyan_tail" / f"{step}.geo.json"; p.write_text(json.dumps(geo(step), separators=(",", ":")) + "\n")
        q = sr.skin_quads(mannequin(), overlay=False) + sr.geo_quads(p, tex)
        ims = [sr.draw(q, yaw, pitch, 9, size=(44, 40), center=(0, 17, 0), bg=(150, 160, 176)) for yaw, pitch in ((90, 4), (145, 14), (180, 6))]
        row = Image.new("RGBA", (sum(i.width for i in ims), ims[0].height + 16), (34, 36, 44, 255)); x = 0
        for i in ims: row.paste(i, (x, 16)); x += i.width
        ImageDraw.Draw(row).text((6, 3), step.replace("_", " "), fill=(255, 255, 255))
        rows.append(row)
    w, h = rows[0].size
    sheet = Image.new("RGBA", (w * 2, h * 3), (34, 36, 44, 255))
    for k, r in enumerate(rows): sheet.paste(r, (k % 2 * w, k // 2 * h))
    sheet.save(ROOT / "docs/previews/saiyan_tails.png")

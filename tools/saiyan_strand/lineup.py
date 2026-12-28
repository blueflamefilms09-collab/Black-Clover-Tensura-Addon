"""MOCK-UP line-up of the Saiyan forms (5.9.0 strand hair + 5.10.0 aura shell + eye colour + SS4 fur and tail), NOT an in-game screenshot.
Hair: StrandHair.cubes (cubes.json from Dump.java), flat shading, painter's algorithm. Aura: the real saiyan_aura_shell.png frame, tinted with the form's aura colour.
Usage: python tools/saiyan_strand/lineup.py cubes.json out.png   (the form table below mirrors SaiyanLook / SaiyanHair; keep them in step)"""
import json, math, os, sys
from PIL import Image, ImageDraw
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from preview import quads, corners_of, box, rot

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
SHELL = os.path.join(ROOT, "src/main/resources/assets/anime_multiverse/textures/particle/saiyan_aura_shell.png")
# id, name, hair shape, hair tint, eyes, aura colour, auraH (blocks), fur (or None), tail
FORMS = [
    ("base", "Base", "base", 0x1A1418, 0x202020, None, 0, None, False),
    ("kaioken", "Kaio-ken", "base", 0x1A1418, 0xFF4030, 0xE03020, 2.1, None, False),
    ("false_super_saiyan", "False Super Saiyan", "ss", 0xD8C070, 0x80D0C0, 0xE0B040, 2.0, None, False),
    ("super_saiyan", "Super Saiyan", "ss", 0xFFD020, 0x30E8C8, 0xFFD020, 2.3, None, False),
    ("super_saiyan_full_power", "SSJ Full Power", "ss", 0xFFDC38, 0x40F0D0, 0xFFE060, 2.0, None, False),
    ("super_saiyan_2", "Super Saiyan 2", "ss2", 0xFFEA50, 0x40F0D8, 0xFFE840, 2.5, None, False),
    ("super_saiyan_3", "Super Saiyan 3", "ss3", 0xFFB818, 0x40F0D8, 0xFFC820, 2.9, None, False),
    ("super_saiyan_4", "Super Saiyan 4", "ss4", 0x2A1218, 0xFFC020, 0xC02828, 2.4, 0xC02020, True),
    ("super_full_power_super_saiyan_4", "SS4 Full Power", "ss4", 0x2C1016, 0xFFD040, 0xE03838, 2.6, 0xD83030, True),
    ("super_saiyan_4_limit_breaker", "SS4 Limit Breaker", "ss4", 0x301018, 0xFFE060, 0xFF4080, 3.0, 0xFF4468, True),
    ("super_saiyan_god", "Super Saiyan God", "god", 0xE02828, 0xFF3030, 0xFF3030, 2.2, None, False),
    ("super_saiyan_blue", "Super Saiyan Blue", "ss", 0x48B8FF, 0x50C8FF, 0x40B0FF, 2.4, None, False),
    ("perfected_super_saiyan_blue", "Perfected Blue", "ss", 0x68D0FF, 0xB0ECFF, 0x80D8FF, 2.7, None, False),
    ("super_saiyan_blue_kaioken", "Blue Kaio-ken", "ss", 0x58A8FF, 0xFF5068, 0xFF4060, 2.7, None, False),
    ("ultra_instinct_sign", "Ultra Instinct Sign", "ui", 0x23242C, 0xC8D4F0, 0xB0C8FF, 2.4, None, False),
    ("perfected_ultra_instinct", "Perfected UI", "ui", 0xDCE6F8, 0xF0F6FF, 0xE8F0FF, 2.7, None, False),
    ("true_ultra_instinct", "True Ultra Instinct", "ui", 0xF4F8FF, 0xFFFFFF, 0xFFFFFF, 3.0, None, False),
    ("legendary_super_saiyan", "Legendary SSJ", "ss2", 0x90E050, 0xE0FFC0, 0x60E040, 2.8, None, False),
    ("legendary_super_saiyan_full_power", "Legendary Full Power", "ss3", 0xB0F060, 0xFFFFFF, 0x80FF40, 3.0, None, False),
    ("ultra_ego", "Ultra Ego", "god", 0x9030D0, 0xE060FF, 0xA030E0, 2.8, None, False),
    ("ultimate_saiyan", "Ultimate", "base", 0x16121A, 0xE8E8FF, 0xE8E8FF, 2.2, None, False),
    ("beast", "Beast", "ss2", 0xE8ECFF, 0xFF2020, 0xE03070, 3.0, None, False),
]
SKIN, GI, PANTS, BLUE = (214, 168, 128), (232, 112, 28), (36, 56, 140), (36, 56, 140)
CW, CH, SC = 320, 480, 5.6

def rgb(v): return ((v >> 16) & 255, (v >> 8) & 255, v & 255)

def figure(data, f, yaw, pitch):
    fid, name, shape, htint, eyes, aura, auraH, fur, tail = f
    im = Image.new("RGBA", (CW, CH), (24, 26, 36, 255))
    base_y = CH * 0.40
    if aura is not None:
        sheet = Image.open(SHELL).convert("RGBA")
        fr = sheet.crop((0, 0, 96, 192))
        ar, ag, ab = rgb(aura)
        px = fr.load()
        for y in range(fr.height):
            for x in range(fr.width):
                r, g, b, a = px[x, y]
                px[x, y] = (min(255, int(r * ar / 255 * 1.4 + 70)), min(255, int(g * ag / 255 * 1.4 + 70)), min(255, int(b * ab / 255 * 1.4 + 70)), min(255, int(a * 1.15)))
        h = int(auraH / 1.8 * 32 * SC)                       # aura height in blocks -> model units (a player is 1.8 blocks = 32 units) -> pixels
        w = int(h * 96 / 192 * 1.6)
        fr = fr.resize((w, h), Image.LANCZOS)
        foot_y = base_y + 32 * SC - 8 * SC * 0.1
        im.alpha_composite(fr, (int(CW / 2 - w / 2), int(foot_y - h + 6)))
    polys = []
    def add(qs, col, k=1.0):
        for q in qs:
            r = [rot(p, yaw, pitch) for p in q]
            n = ((r[1][0] - r[0][0], r[1][1] - r[0][1], r[1][2] - r[0][2]), (r[3][0] - r[0][0], r[3][1] - r[0][1], r[3][2] - r[0][2]))
            nx = n[0][1] * n[1][2] - n[0][2] * n[1][1]; ny = n[0][2] * n[1][0] - n[0][0] * n[1][2]; nz = n[0][0] * n[1][1] - n[0][1] * n[1][0]
            l = math.sqrt(nx * nx + ny * ny + nz * nz) or 1
            lit = 0.55 + 0.45 * abs((nx * -0.3 + ny * -0.6 + nz * -0.7) / l)
            depth = sum(p[2] for p in r) / 4
            polys.append((depth, [(CW / 2 + p[0] * SC, base_y + (p[1] + 8) * SC) for p in r], tuple(int(max(0, min(255, c * lit * k))) for c in col)))
    add(box(-4, 0, -2, 4, 12, 2), fur and rgb(fur) or GI)                      # torso: gi, or the red fur of the 4th stage
    add(box(-8, 0, -2, -4, 10, 2), fur and rgb(fur) or BLUE, 0.9); add(box(-8, 10, -2, -4, 12, 2), SKIN)
    add(box(4, 0, -2, 8, 10, 2), fur and rgb(fur) or BLUE, 0.9); add(box(4, 10, -2, 8, 12, 2), SKIN)
    add(box(-4, 12, -2, 0, 24, 2), PANTS); add(box(0, 12, -2, 4, 24, 2), PANTS)
    add(box(-4, 24, -2, 0, 26, 2), (30, 30, 40)); add(box(0, 24, -2, 4, 26, 2), (30, 30, 40))
    add(box(-4, -8, -4, 4, 0, 4), SKIN)                                         # head
    ec = rgb(eyes)
    add(box(-3.2, -4.6, -4.2, -0.9, -3.2, -3.9), ec); add(box(0.9, -4.6, -4.2, 3.2, -3.2, -3.9), ec)
    add(box(-3.2, -5.4, -4.2, -0.9, -4.9, -3.9), (30, 24, 24)); add(box(0.9, -5.4, -4.2, 3.2, -4.9, -3.9), (30, 24, 24))   # brows
    if tail:
        for i in range(6):
            t = i / 5.0
            add(box(-1.1, 9 + 2.2 * i * 0.2 - 2 * math.sin(t * 2.4), 2 + 1.7 * i, 1.1, 11 + 2.2 * i * 0.2 - 2 * math.sin(t * 2.4), 3.7 + 1.7 * i), (110, 62, 36))
    for c in data[shape]:
        add(quads(corners_of(c)), rgb(htint))
    polys.sort(key=lambda t: -t[0])
    d = ImageDraw.Draw(im)
    for _, pts, col in polys:
        d.polygon(pts, fill=col + (255,), outline=tuple(int(v * 0.55) for v in col) + (255,))
    d.text((8, 6), name, fill=(235, 235, 245, 255))
    return im

def main(src, out):
    data = json.load(open(src))
    cols = 6
    rows = (len(FORMS) + cols - 1) // cols
    sheet = Image.new("RGBA", (CW * cols, CH * rows + 24), (20, 22, 30, 255))
    for i, f in enumerate(FORMS):
        sheet.paste(figure(data, f, math.radians(-30), math.radians(8)), ((i % cols) * CW, (i // cols) * CH))
    ImageDraw.Draw(sheet).text((8, CH * rows + 8), "MOCK-UP: 5.9.0 strand hair (flat shading) + the real 5.10.0 aura shell tinted per form + eyes, SS4 fur and tail. Not an in-game screenshot (no lighting, no glow bloom, no armour: it is off by default).", fill=(200, 200, 215, 255))
    sheet.convert("RGB").save(out)

if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])

"""Gives a skill icon that has no backdrop the house frame: a dark gradient field, a coloured border, a few star specks, the old icon on top.
Usage: python tools/gen_skill_backdrop.py   (reads textures/skill_old/<id>_nobg.png, writes textures/skill/<id>.png; the original is kept there)."""
import os, random
from PIL import Image

ROOT = os.path.join(os.path.dirname(__file__), '..', 'src/main/resources/assets/anime_multiverse/textures')
# id: (border, field top, field bottom, spark) - same hues as SkillNamePalette's themes
ICONS = {
    'unlimited_gacha': ((0xFF, 0xD5, 0x4A), (0x2A, 0x10, 0x30), (0x0E, 0x06, 0x16), (0xFF, 0x9A, 0xE6)),
    'shinso_system': ((0x5F, 0xE8, 0xFF), (0x0C, 0x24, 0x34), (0x04, 0x0C, 0x16), (0xDF, 0xFB, 0xFF)),
}

def build(i):
    border, top, bot, spark = ICONS[i]
    old = os.path.join(ROOT, 'skill_old', i + '_nobg.png')
    cur = os.path.join(ROOT, 'skill', i + '.png')
    if not os.path.exists(old):
        os.makedirs(os.path.dirname(old), exist_ok=True)
        Image.open(cur).convert('RGBA').save(old)
    icon = Image.open(old).convert('RGBA')
    n = icon.size[0]
    im = Image.new('RGBA', (n, n))
    px = im.load()
    for y in range(n):
        f = y / (n - 1)
        for x in range(n):
            px[x, y] = tuple(int(top[k] * (1 - f) + bot[k] * f) for k in range(3)) + (255,)
    rnd = random.Random(i)
    for _ in range(7):
        px[rnd.randrange(3, n - 3), rnd.randrange(3, n - 3)] = spark + (255,)
    for k in range(n):
        for (x, y) in ((k, 0), (k, n - 1), (0, k), (n - 1, k)):
            px[x, y] = border + (255,)
        for (x, y) in ((k, 1), (k, n - 2), (1, k), (n - 2, k)):
            px[x, y] = tuple(border[c] // 3 + top[c] // 2 for c in range(3)) + (255,)
    im.alpha_composite(icon)
    im.save(cur, optimize=True)

for i in ICONS:
    build(i)

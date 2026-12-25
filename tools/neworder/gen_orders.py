"""The ribbon sheet of New Order (textures/vfx/neworder/orders.png): one row of writing per rule, in the order of OrderRules.Rule, and a plain white row at the end. Needs Pillow; made by us, no outside art."""
from PIL import Image, ImageDraw, ImageFont
from pathlib import Path

ROWS, W, H, S = 32, 1024, 64, 2
TEXT = ["MY BODY IS STRONG", "MY BLADE STRIKES TWICE", "THE AIR IS MY GIANT", "THERE IS NO AIR HERE", "YOU SHALL NOT MOVE", "EVERY SHOT OBEYS ME", "THIS SHOT IS MINE", "THE AIR IS A WALL",
        "NO THIEF MAY HOLD ME", "THIS SHALL NOT HARM ME", "THE AIR IS A FLOOR", "THE GROUND HAS NO GRIP", "THE AIR SHALL PUSH", "YOU SHALL HEAL LESS", "THIS PLACE HAS ONE RULE", "ALL THINGS ARE HEAVY",
        "MY FRIENDS ARE SAFE", "I REFUSE",
        # from 18 on: the words of the other shapes (OrderRules.row)
        "MY BODY IS STEEL", "MY BODY IS WIND", "MY BODY MENDS ITSELF", "NO ONE MAY WARP HERE", "NO ONE MAY CAST HERE", "NO ONE MAY STRIKE HERE",
        "THIS AIR IS POISON", "NO WOUND CLOSES HERE", "EVERY HEALING IS MINE", "THE AIR IS MYSELF"]
FACE = next(f for f in ("C:/Windows/Fonts/georgiab.ttf", "/usr/share/fonts/truetype/liberation/LiberationSerif-Bold.ttf") if Path(f).exists())
font = ImageFont.truetype(FACE, 40 * S)
sheet = Image.new("L", (W * S, H * S * ROWS), 0)
d = ImageDraw.Draw(sheet)
for r, t in enumerate(TEXT):
    y, n = r * H * S, 2
    d.rectangle((0, y, W * S, y + H * S - 1), fill=60)                       # the see-through body of the ribbon
    for i in range(n):
        f = font
        while f.getlength(t) > W * S / n - 60 * S: f = ImageFont.truetype(FACE, f.size - 2)
        d.text(((i + .5) * W * S / n, y + H * S / 2 - 3), t, font=f, fill=255, anchor="mm")
        x = i * W * S / n; d.polygon([(x - 9, y + H), (x, y + H - 9), (x + 9, y + H), (x, y + H + 9)], fill=255)
    d.rectangle((0, y, W * S, y + 5 * S), fill=255); d.rectangle((0, y + (H - 6) * S, W * S, y + H * S - 1), fill=255)
d.rectangle((0, (ROWS - 1) * H * S, W * S, ROWS * H * S), fill=255)
a = sheet.resize((W, H * ROWS), Image.LANCZOS)
out = Path(__file__).resolve().parents[2] / "src/main/resources/assets/anime_multiverse/textures/vfx/neworder/orders.png"
out.parent.mkdir(parents=True, exist_ok=True)
# the body is navy, the writing has the colour of its rule (OrderRules.colour); the last row stays white, the game tints it
PALE, GOLD, TEAL, VIOLET = (143, 200, 255), (255, 199, 74), (95, 224, 220), (185, 140, 255)
GREEN = (140, 235, 130)
RULE = [GOLD, PALE, PALE, PALE, GOLD, GOLD, GOLD, PALE, GOLD] + [TEAL] * 5 + [VIOLET] * 4 + [GOLD, PALE, GREEN] + [VIOLET] * 3 + [GREEN, GOLD, GOLD, PALE]
full = Image.new("RGBA", a.size, (0, 0, 0, 0))
for r in range(ROWS):
    row = a.crop((0, r * H, W, r * H + H))
    c = RULE[r] if r < len(RULE) else (255, 255, 255)
    ch = [row.point(lambda v, lo=lo, hi=hi: round(lo + (hi - lo) * max(0, v - 60) / 195)) for lo, hi in zip((26, 32, 78), c)]
    full.paste(Image.merge("RGBA", (*ch, row.point(lambda v: 0 if v == 0 else min(255, 225 + v // 8)))), (0, r * H))
if "georgia" not in FACE and out.exists(): full.paste(Image.open(out).convert("RGBA").crop((0, 0, W, 18 * H)), (0, 0))   # another machine: the approved rows keep their own lettering
full.save(out, optimize=True)
print(out, a.size, out.stat().st_size)

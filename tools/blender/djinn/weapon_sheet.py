"""The pictures of weapon_look.py on one sheet, the Djinn's name on top: python weapon_sheet.py <look dir> <out.jpg> <columns> <id> [id ...]"""
import os, sys
from PIL import Image, ImageDraw, ImageFont
src, out, cols, ids = sys.argv[1], sys.argv[2], int(sys.argv[3]), sys.argv[4:]
W, H, T = 1000, 760, 60; rows = (len(ids) + cols - 1) // cols; sheet = Image.new("RGB", (cols * W, rows * (H + T)), (14, 15, 23)); font = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 34)
for k, i in enumerate(ids):
    x, y = k % cols * W, k // cols * (H + T); ImageDraw.Draw(sheet).text((x + 18, y + 10), i.upper().replace("_", "-"), font=font, fill=(255, 214, 110))
    a, b = (Image.open(os.path.join(src, i + n + ".png")).convert("RGB").resize(s, Image.LANCZOS) for n, s in (("_a", (370, H)), ("_b", (661, H))))
    sheet.paste(b, (x + 370 - 40, y + T)); sheet.paste(a, (x, y + T)); ImageDraw.Draw(sheet).rectangle((x + W - 4, y, x + W, y + H + T), fill=(14, 15, 23))
sheet.save(out, quality=88)

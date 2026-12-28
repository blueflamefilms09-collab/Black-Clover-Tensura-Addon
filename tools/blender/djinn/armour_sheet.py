"""The owner's sheet of one armour: python armour_sheet.py <djinn> <dir of the new looks> <dir of the old looks> <out.jpg> (pictures of armour_look.py)."""
import sys
from PIL import Image, ImageDraw, ImageFont
did, new, old, out = sys.argv[1:5]
F = lambda n: ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", n)
W = Image.new("RGB", (2700, 90 + 2 * 1145), (17, 18, 22)); d = ImageDraw.Draw(W)
d.text((30, 18), did.upper() + " - player armour, modelled in Blender (preview, not in the mod yet)", font=F(46), fill=(255, 214, 110))
for i, (f, v, t) in enumerate(((old, 0, "NOW (front)"), (old, 1, "NOW (back)"), (new, 3, "NEW: weapon + HALF EQUIP"), (new, 0, "NEW: FULL EQUIP (front)"), (new, 1, "NEW: FULL EQUIP (back)"), (new, 2, "NEW: close up"))):
    x, y = i % 3 * 900, 90 + i // 3 * 1145; d.text((x + 20, y + 6), t, font=F(28), fill=(235, 235, 235)); W.paste(Image.open(f"{f}/{did}_{v}.png").convert("RGB"), (x, y + 45))
W.save(out, quality=88)

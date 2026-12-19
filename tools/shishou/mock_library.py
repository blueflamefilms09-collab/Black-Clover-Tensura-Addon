#!/usr/bin/env python3
"""Mock-up of the redesigned Library shelf (rule 26): 4 books per row, one concept per row, real book spines, letters on some. NOT game output."""
import random, sys
from PIL import Image, ImageDraw, ImageFont
random.seed(7)
W, H = 768, 512
im = Image.new("RGB", (W, H), (14, 20, 34)); d = ImageDraw.Draw(im)
try: f = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 13); fs = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 10); fb = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 16)
except Exception: f = fs = fb = ImageFont.load_default()
d.rectangle([10, 10, W - 11, H - 11], outline=(120, 200, 230), width=2); d.rectangle([14, 14, W - 15, H - 15], outline=(60, 90, 120), width=1)
d.text((24, 20), "LIBRARY", font=fb, fill=(239, 229, 137)); d.text((600, 22), "6 / 64 skills read", font=fs, fill=(140, 165, 196))
rows = [("COMBAT", (255, 138, 122)), ("DEFENCE", (127, 168, 255)), ("MAGIC", (255, 179, 92)), ("SKILLS", (127, 233, 200)),
        ("AUTHORITY", (239, 229, 137)), ("EVOLUTION", (201, 166, 255)), ("FORMS", (120, 220, 245)), ("SPIRIT", (255, 217, 138))]
names = [["EDG", "", "BLD", ""], ["", "BAR", "", "AEG"], ["ASH", "", "FLM", ""], ["THT", "SPC", "", "TKR"], ["STR", "", "LAD", ""], ["EVO", "VOD", "", ""], ["", "KAT", "", "SPR"], ["", "", "SOL", ""]]
y = 46; rh = 54
for r, (label, col) in enumerate(rows):
    top = y + r * rh
    d.text((24, top + 22), label, font=f, fill=col)
    d.line([(150, top + rh - 4), (W - 150, top + rh - 4)], fill=(210, 220, 235), width=3)       # the shelf board
    d.rectangle([150, top + rh - 1, W - 150, top + rh + 1], fill=(40, 52, 78))
    for c in range(4):
        bx = 190 + c * 100; bh = random.randint(38, 46); bw = 30
        shade = [int(v * random.uniform(0.55, 0.85)) for v in col]
        by = top + rh - 4 - bh
        d.rectangle([bx, by, bx + bw, top + rh - 5], fill=tuple(shade), outline=(10, 14, 22))
        d.rectangle([bx, by + 5, bx + bw, by + 8], fill=(230, 215, 130)); d.rectangle([bx, top + rh - 14, bx + bw, top + rh - 11], fill=(230, 215, 130))      # gold bands
        t = names[r][c]
        if t:                                                                                           # a letter / mark on some books only
            d.text((bx + 4, by + 14), t[0], font=fb, fill=(245, 245, 250))
        if (r + c) % 3 == 0: d.ellipse([bx + 11, by - 7, bx + 19, by + 1], fill=(120, 220, 245))        # a gem: read through
        d.text((bx + bw + 8, by + 8), "", font=fs)
    for c in range(4): pass
d.rectangle([660, 46, 750, 470], outline=(60, 90, 120)); d.text((668, 54), "Reading\ndesk", font=f, fill=(239, 229, 137))
d.text((668, 100), "Hover a\nbook for its\ntwo skills.\n\nClick opens\nit. Study\ncosts 2\npoints.", font=fs, fill=(140, 165, 196))
im.save(sys.argv[1] if len(sys.argv) > 1 else "library_mockup.png")

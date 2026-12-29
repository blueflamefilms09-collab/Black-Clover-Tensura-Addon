#!/usr/bin/env python3
"""Mock-up of the System Lady takeover pop-up (rule 26): a full-width panel along the bottom of the screen with her portrait (head + shoulders from her new skin), a halo,
animated-looking accents, her line in a text box, the timer and how to take control back. MOCK-UP, not game output."""
import sys
from PIL import Image, ImageDraw, ImageFont, ImageFilter
SK = "src/main/resources/assets/anime_multiverse/textures/entity/system_lady/skin_v2.png"
W, H = 960, 540
bg = Image.new("RGB", (W, H), (60, 90, 70)); d = ImageDraw.Draw(bg)
for y in range(H): d.line([(0, y), (W, y)], fill=(70 + y // 12, 110 + y // 10, 80 + y // 14))      # a stand-in world
d.rectangle([0, 330, W, H], fill=(55, 95, 60))
f = lambda s, b=False: ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf" % ("-Bold" if b else ""), s)
im = bg.convert("RGBA")
# the panel: full width, 150 high, bottom
ph = 150; top = H - ph - 18
panel = Image.new("RGBA", (W, ph), (8, 16, 38, 235)); pd = ImageDraw.Draw(panel)
for x in range(0, W, 24): pd.line([(x, 0), (x, ph)], fill=(20, 40, 80, 40))                        # faint grid
pd.rectangle([0, 0, W - 1, ph - 1], outline=(120, 200, 230, 255), width=2); pd.rectangle([6, 6, W - 7, ph - 7], outline=(239, 229, 137, 160), width=1)
for i in range(0, W, 48): pd.polygon([(i, 0), (i + 24, 0), (i + 12, 8)], fill=(239, 229, 137, 200))   # gold teeth along the top edge
im.alpha_composite(panel, (0, top))
d = ImageDraw.Draw(im)
# portrait frame (left): head + shoulders of the new skin, 12x scaled
sk = Image.open(SK).convert("RGBA")
head = sk.crop((8, 8, 16, 16)).resize((96, 96), Image.NEAREST); hat = sk.crop((40, 8, 48, 16)).resize((96, 96), Image.NEAREST)
body = sk.crop((20, 20, 28, 24)).resize((96, 48), Image.NEAREST)
fx, fy = 26, top + 20
d.rounded_rectangle([fx - 6, fy - 6, fx + 130, fy + 122], 8, fill=(14, 30, 64, 255), outline=(239, 229, 137, 255), width=2)
glow = Image.new("RGBA", (200, 200), (0, 0, 0, 0)); gd = ImageDraw.Draw(glow); gd.ellipse([20, 20, 180, 180], fill=(120, 220, 245, 90)); glow = glow.filter(ImageFilter.GaussianBlur(14))
im.alpha_composite(glow, (fx - 36, fy - 40))
im.alpha_composite(body, (fx + 12, fy + 74)); im.alpha_composite(head, (fx + 12, fy + 4)); im.alpha_composite(hat, (fx + 12, fy + 4))
d.ellipse([fx + 26, fy - 14, fx + 100, fy + 2], outline=(255, 255, 255, 255), width=3)               # her halo
for s, x0 in ((-1, fx - 4), (1, fx + 128)): d.polygon([(x0, fy + 40), (x0 + s * 40, fy + 10), (x0 + s * 34, fy + 70)], fill=(230, 245, 255, 140))   # wing hints
d.text((fx, fy + 124), "SYSTEM LADY", font=f(12, True), fill=(239, 229, 137))
# text box
tx = 190
d.text((tx, top + 14), "AUTHORITY TRANSFER", font=f(13, True), fill=(120, 220, 245))
d.text((W - 230, top + 14), "She has the controls   24 s", font=f(12), fill=(168, 240, 208))
d.rounded_rectangle([tx, top + 40, W - 28, top + 106], 6, fill=(10, 24, 54, 255), outline=(90, 106, 144, 255))
d.text((tx + 14, top + 50), "\"Requesting authority... Received. Sit back, Master.", font=f(16), fill=(255, 255, 255))
d.text((tx + 14, top + 74), "I have got this. Do try to look dignified while I work.\"", font=f(16), fill=(255, 255, 255))
# authority bar + hint
d.rectangle([tx, top + 118, tx + 300, top + 128], outline=(120, 200, 230), width=1); d.rectangle([tx + 2, top + 120, tx + 210, top + 126], fill=(120, 220, 245))
d.text((tx + 310, top + 116), "31,200", font=f(11), fill=(127, 232, 255))
d.text((W - 340, top + 116), "Hold any movement key for 0.5 s to take control back", font=f(11), fill=(159, 184, 216))
im.convert("RGB").save(sys.argv[1])

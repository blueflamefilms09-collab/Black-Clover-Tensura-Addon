"""Page design v2 for the open revamp grimoire (5.73.0): the same sigil header on BOTH pages, centred above the spell text, ruled script lines under it, a thin ornamental border with corner marks.
    python tools/gen_page_runes2.py -> textures/item/grimoire_book/page_runes2.png (64x64, white on transparent; the book tints it with its trim metal). Hand-coded with Pillow."""
import math, os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

OUT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "anime_multiverse", "textures", "item", "grimoire_book", "page_runes2.png")
N, SS = 64, 4

def main():
    rng = np.random.default_rng(73)
    im = Image.new("L", (N * SS, N * SS), 0); d = ImageDraw.Draw(im)
    w = int(0.8 * SS)
    d.rectangle([3 * SS, 3 * SS, (N - 3) * SS, (N - 3) * SS], outline=150, width=w)                     # border
    for cx, cy in [(3, 3), (N - 3, 3), (3, N - 3), (N - 3, N - 3)]:                                      # corner marks
        d.ellipse([(cx - 2) * SS, (cy - 2) * SS, (cx + 2) * SS, (cy + 2) * SS], outline=230, width=w)
    c, r = (N * SS / 2, 15 * SS), 8 * SS                                                                # sigil header, centred
    d.ellipse([c[0] - r, c[1] - r, c[0] + r, c[1] + r], outline=255, width=int(1.1 * SS))
    d.ellipse([c[0] - r * .55, c[1] - r * .55, c[0] + r * .55, c[1] + r * .55], outline=220, width=w)
    for k in range(6):
        a = k * math.pi / 3
        d.line([(c[0] + math.cos(a) * r * .55, c[1] + math.sin(a) * r * .55), (c[0] + math.cos(a) * r, c[1] + math.sin(a) * r)], fill=230, width=w)
    d.line([(10 * SS, 27 * SS), ((N - 10) * SS, 27 * SS)], fill=200, width=w)                           # rule under the header
    for row in range(5):                                                                                # the spell text lines
        y = (33 + row * 5.5) * SS; x = 9 * SS
        while x < (N - 11) * SS:
            gw = rng.uniform(2.5, 5.0) * SS
            d.line([(x, y + rng.uniform(-1.5, 1.5) * SS), (x + gw, y + rng.uniform(-1.5, 1.5) * SS)], fill=235, width=w)
            x += gw + rng.uniform(1.2, 2.6) * SS
    a = im.resize((N, N), Image.LANCZOS)
    glow = a.filter(ImageFilter.GaussianBlur(1.0))
    alpha = np.clip(np.asarray(a).astype(np.float32) + np.asarray(glow).astype(np.float32) * 0.5, 0, 255).astype(np.uint8)
    Image.fromarray(np.dstack([np.full((N, N), 255, np.uint8)] * 3 + [alpha]), "RGBA").save(OUT)
    print("wrote page_runes2")

if __name__ == "__main__":
    main()

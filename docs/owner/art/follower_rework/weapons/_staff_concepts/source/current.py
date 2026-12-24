"""Every staff as shipped today, on one sheet: python current.py -> ../current_staffs.png"""
import os, sys
from PIL import Image, ImageDraw, ImageFont
import numpy as np
import kit
from staffs import STAFFS
F = lambda s, b=0: ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf" % ("-Bold" if b else ""), s)


def views(i, w1, w2, h, ss=2):
    return frame(*kit.shipped(i), w1, w2, h, ss)


def frame(q, lo, hi, w1, w2, h, ss):
    L = hi[1] - lo[1]; mid = (lo + hi) / 2
    full = kit.render(q, w1, h, mid, max(L * 1.06, (hi[0] - lo[0]) * 1.15 * h / w1), yaw=-24, pitch=8, ss=ss)
    top = np.concatenate([p for p, _, _ in q]); top = top[top[:, 1] > hi[1] - L * .33]
    a, b = top.min(0), top.max(0); m = (a + b) / 2
    span = max((b[1] - a[1]) * 1.12, (b[0] - a[0]) * 1.15 * h / w2, (b[2] - a[2]) * .75 * h / w2)
    return full, kit.render(q, w2, h, m, span, yaw=-24, pitch=8, ss=ss)


if __name__ == "__main__":
    A, B, H, cols = 80, 210, 250, 7
    n = len(STAFFS); rows = -(-n // cols)
    W = cols * (A + B + 10) + 10
    im = Image.new("RGB", (W, 74 + rows * (H + 34)), (12, 13, 21)); d = ImageDraw.Draw(im)
    d.text((14, 8), "Every magic staff and staff-like wand, as shipped today", font=F(28, 1), fill=(240, 240, 248))
    d.text((14, 46), "Offline render of the mod's own mesh files, not the game. Left: whole staff. Right: its head. Number = number in CONCEPTS.md.", font=F(15), fill=(176, 180, 196))
    for k, (i, name) in enumerate(STAFFS):
        x, y = 10 + k % cols * (A + B + 10), 74 + k // cols * (H + 34)
        f, g = views(i, A, B, H, 1 if len(sys.argv) > 1 else 2)
        im.paste(f, (x, y)); im.paste(g, (x + A, y))
        d.text((x + 2, y + H + 5), "%d  %s" % (k + 1, name), font=F(13, 1), fill=(222, 225, 236))
        print(k + 1, i, flush=True)
    im.save(os.path.join(kit.HERE, "..", "current_staffs.png"), optimize=True)

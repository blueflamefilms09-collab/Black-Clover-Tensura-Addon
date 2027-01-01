"""Draws magic_sign_gracea.png (256x256, white on clear): the sigil of the Hour Before Sunrise. Outer band: a double ring with hanging dew and petal scallops; middle band: twenty-four signs of her own, buds, crescents and drops, between dots; heart: a lotus from above over a half-risen sun.   python3 gracea_sigil.py <out.png>"""
import math, sys
from PIL import Image, ImageDraw
Z, C = 1536, 768; im = Image.new("L", (Z, Z), 0); d = ImageDraw.Draw(im); tau = 2 * math.pi
P = lambda r, a: (C + math.cos(a) * r * C, C + math.sin(a) * r * C)
line = lambda pts, w, v=255: (d.line(pts, fill=v, width=w, joint="curve"), [d.ellipse((x - w / 2, y - w / 2, x + w / 2, y + w / 2), fill=v) for x, y in (pts[0], pts[-1])])
ring = lambda r, w, v=255: d.ellipse((C - r * C, C - r * C, C + r * C, C + r * C), outline=v, width=w)
dot = lambda r, a, s, v=255: (lambda p: d.ellipse((p[0] - s, p[1] - s, p[0] + s, p[1] + s), fill=v))(P(r, a))
def petal(r0, r1, a, wide, w, v=255, n=18): [line([P(r0 + (r1 - r0) * i / n, a + s * wide * math.sin(math.pi * (i / n) ** .8)) for i in range(n + 1)], w, v) for s in (1, -1)]
ring(.985, 13); ring(.945, 5); ring(.825, 6)
for k in range(24):
    a = tau * k / 24; line([P(.835 + .085 * math.sin(math.pi * i / 14), a + (i / 14 - .5) * tau / 24) for i in range(15)], 7); dot(.885, a + tau / 48, 9 if k % 2 else 14); k % 6 == 0 and petal(.835, .94, a, .06, 8)
for k in range(24):
    a = tau * (k + .5) / 24
    if k % 4 == 0: petal(.635, .775, a, .055, 8); line([P(.65, a), P(.72, a)], 6)                                      # a bud
    elif k % 4 == 1: line([P(.70 + .055 * math.cos(q), a + .075 * math.sin(q)) for q in [.7 + i * .27 for i in range(19)]], 9)      # a crescent
    elif k % 4 == 2: line([P(.64, a - .05), P(.77, a - .02)], 7); line([P(.64, a + .05), P(.77, a + .02)], 7); dot(.70, a, 9)           # a stem with its seed
    else: d.ellipse((*[x - 24 for x in P(.68, a)], *[x + 24 for x in P(.68, a)]), outline=255, width=8); line([P(.72, a), P(.775, a)], 8)  # a drop
    dot(.70, tau * k / 24, 6)
ring(.60, 5); ring(.585, 9)
for k in range(8): petal(.20, .565, tau * k / 8, .235, 10); petal(.24, .47, tau * k / 8, .11, 5, 190)
for k in range(8): petal(.17, .43, tau * (k + .5) / 8, .26, 9)
ring(.175, 9); ring(.145, 4)
box = (C - .115 * C, C - .10 * C, C + .115 * C, C + .13 * C); d.pieslice(box, 180, 360, fill=255); line([(C - .14 * C, C + .025 * C), (C + .14 * C, C + .025 * C)], 8); line([(C - .09 * C, C + .06 * C), (C + .09 * C, C + .06 * C)], 6)
a = im.resize((256, 256), Image.LANCZOS); o = Image.new("RGBA", (256, 256), (255, 255, 255, 0)); o.putalpha(a.point(lambda v: min(255, int(v * 1.15)))); o.save(sys.argv[1])

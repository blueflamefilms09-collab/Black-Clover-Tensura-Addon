"""Draws magic_sign_treeb.png (256x256, white on clear): the World-Tree Guardian's sigil. Outside a double ring of bark with buds, then a band of year strokes and leaf runes, in the middle a tree seen from above with its roots.
  python3 treeb_sigil.py <out.png>"""
import math, sys
from PIL import Image, ImageDraw
N = 1024; C = N / 2; im = Image.new("L", (N, N)); d = ImageDraw.Draw(im); P = lambda a, r: (C + math.sin(a) * r * C, C - math.cos(a) * r * C); tau = math.tau
def way(pts, w, f=255): d.line([P(*p) for p in pts], fill=f, width=w, joint="curve"); [d.ellipse([x - w / 2, y - w / 2, x + w / 2, y + w / 2], fill=f) for x, y in (P(*p) for p in pts)]
def ring(r, w, wob=0., n=0, f=255): way([(tau * k / 240, r + wob * math.sin(n * tau * k / 240)) for k in range(241)], w, f)
def leaf(a, r, l, wide, f=255): pts = [(a + wide * math.sin(math.pi * k / 10) / max(.1, r + l * k / 10), r + l * k / 10) for k in range(11)]; pts += [(a - wide * math.sin(math.pi * k / 10) / max(.1, r + l * k / 10), r + l * k / 10) for k in range(10, -1, -1)]; d.polygon([P(*p) for p in pts], fill=f); way([(a, r + l * .1), (a, r + l * .85)], 5, 0)
ring(.965, 12, .006, 24); ring(.86, 8, .008, 16); ring(.905, 4)
for k in range(24): a = tau * k / 24; leaf(a, .868, .085, .022) if k % 2 else way([(a, .872), (a, .955)], 9)
# year strokes and leaf runes
for k in range(16):
    a = tau * k / 16
    if k % 2: [way([(a + s * .035, .64 + .02 * j), (a + s * .035, .77 - .02 * j)], 8) for j, s in enumerate((-1, 0, 1))]; way([(a - .07, .705), (a + .07, .705)], 7)
    else: way([(a, .63), (a, .78)], 9); [way([(a, .66 + .045 * j), (a + s * .075, .70 + .045 * j)], 8) for j in range(2) for s in ((1, -1) if k % 4 == 0 else (1 - 2 * j,))]
ring(.61, 8); ring(.795, 5)
# the tree from above: six boughs that fork, rings in the middle, roots between them
for r, w in ((.055, 14), (.105, 7), (.15, 9)): ring(r, w, .004, 5)
for k in range(6):
    a = tau * k / 6; way([(a, .15), (a + .06, .28), (a - .02, .40), (a + .03, .52)], 17)
    for s, r in ((1, .27), (-1, .36)): way([(a, r), (a + s * .16, r + .08), (a + s * .24, r + .16)], 10); leaf(a + s * .25, r + .13, .085, .030)
    leaf(a + .03, .50, .08, .030); b = a + tau / 12; way([(b, .15), (b + .10, .22), (b - .06, .31), (b + .05, .40), (b, .47)], 8); way([(b - .03, .29), (b - .20, .35)], 5)
im = im.resize((256, 256), Image.LANCZOS); o = Image.new("RGBA", (256, 256), (255, 255, 255, 0)); o.putalpha(im); o.save(sys.argv[1])

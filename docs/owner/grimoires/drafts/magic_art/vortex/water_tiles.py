"""Pixel foam for the water, painted into the free part of the kit sheet (the blocks use rows 0..31). Run after models.py: python3 water_tiles.py tex/magic_kit_draft.png"""
import sys, random
from PIL import Image
T = 4                                                             # sheet pixels per foam pixel: 16 foam pixels to a block
FOAM, PALE, TEAL, DEEP = (242, 255, 255), (155, 236, 240), (64, 186, 208), (16, 96, 128)
im = Image.open(sys.argv[1]).convert('RGBA'); g = random.Random(7)
def put(x0, y0, x, y, c):
    for i in range(T):
        for j in range(T): im.putpixel((x0 + x * T + i, y0 + y * T + j), c + (255,) if c else (170, 238, 244, 0))   # see-through pixels keep the water colour, black would bleed in at the edges
# crest (64 x 16, v 64..128): top row first. A broken lip: ragged teeth, holes, loose drops above.
h = 6
for x in range(64):
    h = max(3, min(12, h + g.choice((-2, -1, -1, 0, 0, 1, 1, 2))))
    if g.random() < .05: h = 3
    for y in range(16):
        up = 15 - y; c = None
        if up < h: c = FOAM if up >= h - 2 else (PALE if g.random() < .7 else FOAM) if up >= h - 5 else TEAL if g.random() < .7 else PALE
        if up < h - 3 and g.random() < .03: c = None
        if up >= h + 1 and g.random() < .025: c = FOAM
        put(0, 64, x, y, c)
im.save(sys.argv[1])

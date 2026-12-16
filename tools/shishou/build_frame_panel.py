#!/usr/bin/env python3
"""Owner (6.46.0): the Skills and Evolution System screens keep the Forge frame (outline, feathers, header, halo, inner border) but the inside is empty so the game draws readable cards / a tree.
Writes textures/gui/system/panel/frame.png (768 x 512) from panel/skills.png: the grid area is repainted with a night-sky fill (gradient, faint nebula, deterministic stars). Run from the repo root."""
import numpy as np
from PIL import Image, ImageFilter
R = "src/main/resources/assets/anime_multiverse/textures/gui/system/panel/"
im = Image.open(R + "skills.png").convert("RGBA")
a = np.array(im).astype(np.float32)
X0, X1, Y0, Y1 = 58, 710, 105, 484                       # inside the thin inner border of the skills picture
h, w = Y1 - Y0, X1 - X0
yy, xx = np.mgrid[0:h, 0:w].astype(np.float32)
base = np.zeros((h, w, 3), np.float32)
t = (yy / h)[..., None]
base[:] = (1 - t) * np.array([8, 22, 70]) + t * np.array([4, 10, 40])
rng = np.random.default_rng(26)
band = np.exp(-(((xx / w) - (0.15 + 0.7 * (1 - yy / h))) ** 2) / 0.012)[..., None] * np.array([10, 40, 110])   # a soft diagonal nebula
base += band * 0.55
img = Image.fromarray(np.clip(base, 0, 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(2))
b = np.array(img).astype(np.float32)
for _ in range(170):                                      # stars
    x, y = rng.integers(2, w - 2), rng.integers(2, h - 2)
    v = rng.integers(70, 200)
    b[y, x] += [v * 0.7, v * 0.85, v]
    if v > 160:
        b[y, x - 1] += [30, 40, 60]; b[y, x + 1] += [30, 40, 60]; b[y - 1, x] += [30, 40, 60]; b[y + 1, x] += [30, 40, 60]
a[Y0:Y1, X0:X1, :3] = np.clip(b, 0, 255)
a[Y0:Y1, X0:X1, 3] = 255
Image.fromarray(a.astype(np.uint8)).save(R + "frame.png", optimize=True)
print("frame.png written")

#!/usr/bin/env python3
"""The turning gate at the foot of the dungeon's entrance (textures/entity/hub/gate_swirl.png): three arms of violet light on a dark disc, 224 pixels over 14 blocks like a block's own picture.
python3 tools/entrance_ui/swirl.py"""
import numpy as np
from PIL import Image

N = 224
rng = np.random.default_rng(3)
c = (np.arange(N) + .5) / N * 2 - 1
X, Z = np.meshgrid(c, c)
R, A = np.hypot(X, Z), np.arctan2(Z, X)
grain = np.kron(rng.random((N // 4, N // 4)), np.ones((4, 4))) * .35 + rng.random((N, N)) * .25
wave = np.cos(3 * A + 11 * np.sqrt(R)) * .5 + .5
fine = np.cos(7 * A - 19 * np.sqrt(R) + 1) * .5 + .5
v = np.clip(wave ** 2 * .8 + fine ** 4 * .3 + (grain - .3) * .5, 0, 1)
v = np.maximum(v * (1 - .25 * R), np.clip(1.25 - R * 5.5, 0, 1))
steps = np.array([(20, 8, 44), (44, 16, 92), (86, 34, 160), (136, 66, 220), (186, 122, 255), (226, 190, 255), (255, 244, 255)], float)
i = np.clip(np.round(v * (len(steps) - 1)).astype(int), 0, len(steps) - 1)
alpha = np.where(R > 1, 0, np.where(R > .965, 200, np.clip(110 + 40 * i, 0, 255)))
rim = (R > .94) & (R <= 1)
rgb = steps[i]
rgb[rim] = (206, 160, 255)
stars = (rng.random((N // 2, N // 2)) > .988).repeat(2, 0).repeat(2, 1) & (R < .9)
rgb[stars] = (255, 246, 255)
Image.fromarray(np.dstack([rgb, np.where(stars, 255, alpha)]).astype(np.uint8), "RGBA").save("src/main/resources/assets/anime_multiverse/textures/entity/hub/gate_swirl.png", optimize=True)

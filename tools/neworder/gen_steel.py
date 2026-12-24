"""Body of steel (New Order, Tough): the two pictures of client/neworder/SteelLayer. Patterned, not laid out for one skin, so they fit every player."""
from pathlib import Path
import numpy as np
from PIL import Image

out = Path(__file__).resolve().parents[2] / 'src/main/resources/assets/anime_multiverse/textures/entity/neworder'
out.mkdir(parents=True, exist_ok=True)
rng = np.random.default_rng(7)
y, x = np.mgrid[0:64, 0:64]
# brushed steel: rows of slightly different grey, a few pixels lighter and darker, a plate seam every eight pixels
v = 168 + rng.integers(-10, 11, (64, 1)) + rng.integers(-7, 8, (64, 64)) - 26 * (y % 8 == 7) + 18 * (y % 8 == 0)
Image.fromarray(np.dstack([v * .94, v * .98, v * 1.07, np.full((64, 64), 255)]).clip(0, 255).astype('uint8'), 'RGBA').save(out / 'steel.png')
# the light: one wide and one thin slanted band on black (the pass is additive), it repeats without a seam
d = (x + y) % 64
g = np.where(d < 5, 255, np.where((d < 7) | (d == 63), 130, np.where((d >= 11) & (d < 13), 110, 0)))
Image.fromarray(np.dstack([g * .86, g * .94, g, np.full((64, 64), 255)]).clip(0, 255).astype('uint8'), 'RGBA').save(out / 'steel_glint.png')

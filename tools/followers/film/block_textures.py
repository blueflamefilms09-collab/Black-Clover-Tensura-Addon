"""The three 16x16 pictures of the film's block tree, painted here (no Mojang file): python3 block_textures.py <folder>"""
import sys, numpy as np
from PIL import Image
out = sys.argv[1]; r = np.random.default_rng(11); hx = lambda s: np.array([int(s[i:i + 2], 16) for i in (0, 2, 4)])
def save(n, a): Image.fromarray(a.astype(np.uint8), "RGBA").save(f"{out}/{n}.png")
# bark: long upright plates between dark cracks, every plate with a lit left edge and a few knots
bark = [hx(c) for c in ("3a2a18", "57412a", "6b5233", "7d613d", "8f7149")]; a = np.zeros((16, 16, 4)); a[..., 3] = 255; col = [0, 2, 3, 2, 0, 3, 4, 2, 1, 0, 3, 3, 2, 0, 4, 2]
for x in range(16):
    shift = 0
    for y in range(16):
        c = col[x]
        if r.random() < .22: c = max(1, c - 1) if c else 1
        elif r.random() < .12: c = min(4, c + 1)
        a[y, x, :3] = bark[c]
for x, y, n in ((1, 4, 3), (6, 10, 3), (11, 2, 2), (14, 12, 2), (10, 13, 2)): a[y, x:x + n, :3] = bark[0]; a[(y + 1) % 16, x:x + n, :3] = bark[4]
save("oak_log", a)
# the cut: bark round pale year rings
ring = [hx(c) for c in ("b08d57", "9a7646", "bf9c64")]; a = np.zeros((16, 16, 4)); a[..., 3] = 255
for y in range(16):
    for x in range(16):
        d = int(max(abs(x - 7.5), abs(y - 7.5)) + .5); a[y, x, :3] = bark[1 + (x + y) % 2 * 1] if d >= 8 else ring[(d % 2) if d > 1 else 2] + r.integers(-5, 6)
save("oak_log_top", a)
# leaves: little clumps, light above, dark below, with real holes
green = [hx(c) for c in ("234a18", "3a6b24", "4c8730", "63a23c", "84bd4f")]; a = np.zeros((16, 16, 4)); h = np.full((16, 16), -1)
for _ in range(27):
    x, y, c = r.integers(0, 16), r.integers(0, 16), r.integers(1, 4)
    for dx, dy, k in ((0, 0, 1), (1, 0, 0), (-1, 0, 0), (0, 1, -1), (0, -1, 1), (1, 1, -1)): h[(y + dy) % 16, (x + dx) % 16] = np.clip(c + k, 0, 4)
for y in range(16):
    for x in range(16):
        if h[y, x] < 0 and r.random() < .22: h[y, x] = 0
        if h[y, x] >= 0: a[y, x] = [*green[h[y, x]], 255]
save("oak_leaves", a); print("holes", int((h < 0).sum()), "of 256")

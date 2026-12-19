"""Lane shinso-ui, item 4: the sprite sheet of the System skills' own effects. One 128x128 white-on-transparent sheet (alpha shapes it, the game tints it): four 64x64 sprites,
0 = soft dot, 1 = thin ring, 2 = tapered streak, 3 = four-point flare. Drawn here with numpy/PIL (a script, not an art app). Run from the repo root: python tools/shishou/gen_system_fx.py"""
import os, math
import numpy as np
from PIL import Image
R = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
OUT = os.path.join(R, "src", "main", "resources", "assets", "anime_multiverse", "textures", "vfx", "system")
os.makedirs(OUT, exist_ok=True)
S = 64
yy, xx = np.mgrid[0:S, 0:S].astype(float)
cx = cy = (S - 1) / 2
dx, dy = (xx - cx) / (S / 2), (yy - cy) / (S / 2)
r = np.sqrt(dx * dx + dy * dy)
dot = np.clip(1 - r, 0, 1) ** 1.6
ring = np.exp(-((r - 0.78) / 0.09) ** 2) * (r < 1.0)
streak = np.exp(-(dy / 0.07) ** 2) * np.clip(1 - np.abs(dx), 0, 1) ** 0.8
flare = np.maximum(np.exp(-(dx / 0.06) ** 2) * np.clip(1 - np.abs(dy), 0, 1) ** 1.2, np.exp(-(dy / 0.06) ** 2) * np.clip(1 - np.abs(dx), 0, 1) ** 1.2) + dot * 0.5
sheet = np.zeros((S * 2, S * 2, 4), dtype=np.uint8)
for i, a in enumerate((dot, ring, streak, np.clip(flare, 0, 1))):
    ox, oy = (i % 2) * S, (i // 2) * S
    sheet[oy:oy + S, ox:ox + S, :3] = 255
    sheet[oy:oy + S, ox:ox + S, 3] = np.clip(a * 255, 0, 255).astype(np.uint8)
Image.fromarray(sheet, "RGBA").save(os.path.join(OUT, "fx.png"))
print("wrote", os.path.join(OUT, "fx.png"))

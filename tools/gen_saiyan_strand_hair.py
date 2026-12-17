"""Writes the neutral grey skin of the 5.9.0 strand hair: assets/anime_multiverse/textures/entity/saiyan_strand_hair.png (64x80).
Five horizontal bands of 16 rows, one per cube of a strand (root = darkest, tip = lightest); inside a band the top is lighter and the bottom darker, with a faint streak
pattern, so a strand reads as a lock. The form's colour is multiplied in by the renderer (SaiyanHair.Hair.tint), so the grey must stay neutral (r = g = b).
Run: python tools/gen_saiyan_strand_hair.py"""
import random
from pathlib import Path
from PIL import Image

W, H, BAND = 64, 80, 16
OUT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/anime_multiverse/textures/entity/saiyan_strand_hair.png"

def main():
    rnd = random.Random(590)
    im = Image.new("RGBA", (W, H))
    px = im.load()
    for y in range(H):
        k, row = divmod(y, BAND)
        base = 0.74 + 0.065 * k                                   # root 0.74 .. tip 1.0
        grad = 1.0 - 0.16 * (row / (BAND - 1))                    # lighter at the top of a cube, darker at the bottom
        for x in range(W):
            streak = 0.05 * (((x * 7 + k * 3) % 5) / 4.0 - 0.5)   # faint vertical streaks
            v = max(0.0, min(1.0, base * grad + streak + rnd.uniform(-0.012, 0.012)))
            g = int(round(255 * v))
            px[x, y] = (g, g, g, 255)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    im.save(OUT)
    print("wrote", OUT, im.size)

if __name__ == "__main__":
    main()

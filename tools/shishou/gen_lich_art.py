"""6.8.0: the Dungeon Master Lich texture (64x32, vanilla skeleton layout): bone, a deep purple robe with gold trim, a gold crown, burning violet eyes. PIL script, not a painting app. Run: python3 tools/shishou/gen_lich_art.py"""
import os, random
from PIL import Image
OUT = os.path.join(os.path.dirname(__file__), '..', '..', 'src', 'main', 'resources', 'assets', 'anime_multiverse', 'textures', 'entity', 'dungeon_lich.png')
r = random.Random(3)
BONE, BONE_D = (226, 222, 204, 255), (180, 174, 154, 255)
ROBE, ROBE_D, GOLD, EYE, VOID = (70, 30, 110, 255), (44, 18, 74, 255), (238, 196, 90, 255), (200, 90, 255, 255), (20, 8, 30, 255)
im = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
def f(x, y, w, h, c, n=0):
    for j in range(h):
        for i in range(w):
            k = r.randint(-n, n); im.putpixel((x + i, y + j), tuple(max(0, min(255, c[t] + k)) for t in range(3)) + (255,))
f(0, 0, 32, 16, BONE, 8)                       # head box
f(8, 0, 8, 8, GOLD)                            # crown on the top face
f(8, 8, 8, 8, BONE, 6)                         # face
f(9, 11, 2, 2, VOID); f(13, 11, 2, 2, VOID)    # sockets
f(9, 11, 1, 1, EYE); f(14, 12, 1, 1, EYE)      # violet fire
f(10, 14, 4, 1, BONE_D)                        # teeth
f(8, 8, 8, 1, GOLD)                            # crown band above the brow
f(16, 16, 24, 16, ROBE, 5)                     # body box = the robe
f(20, 20, 8, 12, ROBE, 4); f(23, 20, 2, 12, GOLD)   # front with a gold sash
f(20, 31, 8, 1, GOLD); f(32, 20, 8, 12, ROBE_D, 4)
f(40, 16, 16, 16, ROBE, 5); f(40, 29, 16, 3, BONE_D)    # arms: robe sleeves, bony wrists
f(0, 16, 16, 16, ROBE_D, 4); f(0, 28, 16, 4, BONE_D)    # legs: dark robe, bony feet
os.makedirs(os.path.dirname(OUT), exist_ok=True); im.save(OUT); print('wrote', OUT)

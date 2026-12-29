"""6.20.0 preview: the Moonblade Dancer keeps his ORIGINAL look (the sr_0 skin: grey chest plate, blue sleeves and trousers, red headband); only the hair is redone, the standard Minecraft-skin way:
 - the BASE head layer carries the whole hair (top, back, sides, fringe, brows left clear), so the head is never bald or floating under the outer layer;
 - the OUTER (hat) layer carries the hair mass only where hair has volume (crown, nape, over the ears, fringe tufts) in the SAME colours as the base, with a ragged hem and strand shading, so the two layers read as one head of hair, not a hat;
 - the red headband stays, wrapping over the hair at forehead height.
Writes tools/blockbench/gacha/moonblade_dancer_skin.png and a .bbmodel of the plain player cubes with that skin (for the Blockbench screenshot).  Run: python3 tools/blockbench/gacha_moonblade_hair.py"""
import json, os, random, sys
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import gacha_characters as G
SRC = os.path.join(HERE, '..', '..', 'src', 'main', 'resources', 'assets', 'anime_multiverse', 'textures', 'entity', 'gacha', 'sr_0.png')
BASE = {'top': (8, 0), 'bottom': (16, 0), 'right': (0, 8), 'front': (8, 8), 'left': (16, 8), 'back': (24, 8)}
OVER = {k: (x + 32, y) for k, (x, y) in BASE.items()}
HAIR, HAIR_D, HAIR_L, BAND = (58, 48, 70), (38, 30, 50), (96, 82, 116), (190, 40, 46)
rnd = random.Random(3)
SKIN = Image.open(SRC).convert('RGBA')

def put(im, face, x, y, col, over=False):
    ox, oy = (OVER if over else BASE)[face]
    im.putpixel((ox + x, oy + y), tuple(col) + (255,))

def clear(im, face, over=True):
    ox, oy = (OVER if over else BASE)[face]
    for y in range(8):
        for x in range(8): im.putpixel((ox + x, oy + y), (0, 0, 0, 0))

def strand(x, y, face):
    """Strand shading: vertical streaks, a light streak every third column, darker at the hem."""
    c = HAIR_L if (x * 2 + (3 if face in ('left', 'right') else 0)) % 5 == 0 and y < 5 else HAIR if (x + y // 2) % 3 else HAIR_D
    j = rnd.randint(-5, 5)
    return tuple(max(0, min(255, v + j)) for v in c)

def hair():
    im = SKIN.copy()
    for f in BASE: clear(im, f)                                           # the old floating hat layer goes
    # ---- base layer: hair on the top, back, and the back half of the sides, plus a fringe line; skin shows on the face
    for y in range(8):
        for x in range(8): put(im, 'top', x, y, strand(x, y, 'top'))
    for y in range(7):
        for x in range(8): put(im, 'back', x, y, strand(x, y, 'back'))
    for y in range(8, 8):
        pass
    for x in range(8): put(im, 'back', x, 7, HAIR_D)                          # nape row
    for f, back_cols in (('right', range(0, 5)), ('left', range(3, 8))):    # right face: col 0 = back edge; left face: col 7 = back edge
        for y in range(8):
            for x in back_cols:
                if y <= 3 or x in ((0, 1, 2) if f == 'right' else (5, 6, 7)): put(im, f, x, y, strand(x, y, f))
    for x in range(8): put(im, 'front', x, 0, strand(x, 0, 'front')); put(im, 'front', x, 1, strand(x, 1, 'front'))   # hairline
    # ---- outer layer: volume only (crown, nape, over the ears, fringe tufts), same palette, ragged hem
    for y in range(8):
        for x in range(8): put(im, 'top', x, y, strand(x, y, 'top'), True)
    for y in range(6):
        for x in range(8):
            if y < 5 or x % 2 == 0: put(im, 'back', x, y, strand(x, y, 'back'), True)
    for f, edge in (('right', 0), ('left', 7)):
        for y in range(0, 4):
            for x in range(8):
                back = (x <= 4) if f == 'right' else (x >= 3)
                if y < 2 or back: put(im, f, x, y, strand(x, y, f), True)
        for y in (4, 5):                                                    # sideburn tufts down the back half
            for x in ((0, 1) if f == 'right' else (6, 7)): put(im, f, x, y, strand(x, y, f), True)
    for x in range(8): put(im, 'front', x, 0, strand(x, 0, 'front'), True)    # fringe top row
    for x in range(8): put(im, 'front', x, 1, strand(x, 1, 'front'), True); put(im, 'front', x, 2, strand(x, 2, 'front'), True)
    # headband: ONE red row at row 3 (just above the brows), wrapped round the sides and back over the hair
    for f in ('right', 'left', 'back', 'front'):
        for x in range(8): put(im, f, x, 3, BAND, True)
    # fringe tufts hang OVER the band, uneven, above the eyes (eyes are on row 4); the outer columns are longer side locks
    for x, ln in ((0, 6), (1, 4), (2, 3), (3, 4), (4, 3), (5, 4), (6, 3), (7, 6)):
        for y in range(3, ln): put(im, 'front', x, y, strand(x, y, 'front'), True)
    for f, cols in (('right', (7, 6)), ('left', (0, 1))):                     # the side locks continue on the side faces, front edge
        for x in cols:
            for y in range(3, 6): put(im, f, x, y, strand(x, y, f), True)
    return im

if __name__ == '__main__':
    skin = hair()
    out = os.path.join(HERE, 'gacha'); os.makedirs(out, exist_ok=True)
    skin.save(os.path.join(out, 'moonblade_dancer_skin.png'))
    model, sheet = G.build('moonblade_hair', skin, [])
    hat = G.element('hat', (-4, 24, -4), (4, 32, 4), (32, 0), 0.5); model['elements'].append(hat); model['outliner'].append(hat['uuid'])      # the outer head layer the game draws too
    json.dump(model, open(os.path.join(out, 'moonblade_hair.bbmodel'), 'w')); print('wrote moonblade_hair')

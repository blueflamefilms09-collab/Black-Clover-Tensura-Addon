"""Aurora Maid v3 (ART-1): the owner called v2 'one of the good ones', so the dress/pose/ribbons are kept (built by aurora_maid.py); this pass (a) repaints the face as a plain Minecraft-player face (Steve/Alex style: 2-px eyes white+pupil, 1-px nose shade, 2-px mouth), (b) lantern and potion bottle are modelled in Blender (tools/blender/gacha_aurora_maid_art1.py).
Armour/nude renders hide the dress + accessories (regex in gacha_aurora_maid hide list); the body underneath is the player cubes. Run: python3 tools/blockbench/gacha_new/aurora_maid_v3.py"""
import os, sys, io, json, base64
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, '..'))
import aurora_maid as AM
SKINT = (246, 214, 198)
def face(sheet):
    px = sheet.putpixel; ox, oy = 8, 8
    for j in range(2, 8):
        for i in range(8): px((ox + i, oy + j), SKINT + (255,))
    for i in (0, 7):                                           # side hair framing the face (blue)
        for j in range(2, 6): px((ox + i, oy + j), (146, 172, 238, 255))
    px((ox + 1, oy + 2), (120, 140, 210, 255)); px((ox + 6, oy + 2), (120, 140, 210, 255))   # fringe tips
    for i in (1, 2, 5, 6): px((ox + i, oy + 3), (214, 168, 170, 255))                       # soft lash shadow
    px((ox + 1, oy + 4), (250, 250, 250, 255)); px((ox + 2, oy + 4), (110, 90, 200, 255))   # eyes: white + violet pupil
    px((ox + 5, oy + 4), (110, 90, 200, 255)); px((ox + 6, oy + 4), (250, 250, 250, 255))
    px((ox + 3, oy + 5), (226, 186, 176, 255)); px((ox + 4, oy + 5), (226, 186, 176, 255))   # nose
    px((ox + 3, oy + 6), (200, 100, 110, 255)); px((ox + 4, oy + 6), (200, 100, 110, 255))   # mouth
    px((ox + 1, oy + 6), (244, 176, 176, 255)); px((ox + 6, oy + 6), (244, 176, 176, 255))   # blush
    return sheet
if __name__ == '__main__':
    model, sheet = AM.aurora_maid(); face(sheet)
    buf = io.BytesIO(); sheet.save(buf, 'PNG'); model['textures'][0]['source'] = 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode(); model['name'] = 'aurora_maid_v3'
    out = os.path.join(HERE, '..', 'gacha'); json.dump(model, open(os.path.join(out, 'aurora_maid_v3.bbmodel'), 'w')); sheet.save(os.path.join(out, 'aurora_maid_v3_sheet.png'))
    print('wrote aurora_maid_v3', len(model['elements']), 'cubes')

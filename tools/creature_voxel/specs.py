# (bone, front x0, x1, y0, y1, side x0, x1 [, opts]) in sheet pixels; see build_parts.py
def pair(bone, x0, x1, y0, y1, z0, z1, o={}, cx=384):
    """Mirrored left and right of the front centre line."""
    return [(bone + "_r", x0, x1, y0, y1, z0, z1, o), (bone + "_l", 2 * cx - x1, 2 * cx - x0, y0, y1, z0, z1, o)]

SPECS = {
 "mousey": {"sc": 420, "parent": {"ear_r": "head", "ear_l": "head"}, "parts": [
  ("head", 244, 558, 215, 450, 315, 540, {"srect": (330, 560, 215, 450)}),
  ("head", 270, 532, 378, 455, 540, 596, {"srect": (470, 596, 378, 455), "flatback": True}),
  *pair("ear", 134, 318, 104, 352, 340, 396, {"srect": (270, 470, 104, 352)}),
  ("body", 282, 516, 448, 636, 312, 500),
  *pair("arm", 318, 372, 478, 538, 492, 540, {"srect": (470, 532, 478, 538), "flatback": True}),
  *pair("leg", 300, 376, 622, 662, 372, 484, {"srect": (380, 482, 622, 662)}),
  ("tail1", 500, 556, 578, 616, 232, 312, {"color": (240, 140, 140)}),
  ("tail2", 540, 604, 540, 608, 190, 248, {"color": (240, 140, 140)}),
  ("tail3", 572, 632, 498, 556, 164, 212, {"color": (240, 140, 140)}),
 ]},
 "teddy": {"sc": 390, "parent": {"ear_r": "head", "ear_l": "head"}, "parts": [
  ("head", 290, 546, 94, 290, 300, 512, {"srect": (330, 500, 100, 260)}),
  ("head", 362, 476, 206, 280, 512, 588, {"flatback": True}),
  *pair("ear", 268, 350, 68, 136, 350, 440, {"srect": (355, 440, 68, 136)}),
  ("body", 262, 576, 270, 588, 262, 514, {"srect": (440, 540, 300, 560)}),
  *pair("arm", 150, 290, 228, 432, 274, 462, {"srect": (248, 432, 250, 440)}),
  *pair("arm", 118, 264, 432, 584, 290, 470, {"srect": (262, 440, 432, 584)}),
  *pair("leg", 236, 380, 570, 696, 258, 482, {"srect": (256, 486, 580, 696)}),
  ("tail", 344, 424, 476, 556, 198, 262, {"color": (156, 72, 38)}),
 ]},
 "pion": {"sc": 390, "parent": {"tail2": "tail1", "tail3": "tail2", "tail4": "tail3", "tail5": "tail4", "tail6": "tail5"}, "parts": [
  ("body", 196, 572, 344, 472, 136, 556),
  ("body", 262, 506, 468, 540, 150, 460, {"flatside": True, "color": (30, 44, 44)}),
  ("head", 272, 496, 446, 566, 440, 556, {"srect": (444, 552, 446, 525)}),
  *pair("claw", 44, 214, 420, 508, 560, 750, {"srect": (578, 748, 420, 510)}),
  *pair("claw", 48, 124, 508, 588, 560, 660, {"srect": (578, 660, 508, 588)}),
  *pair("claw", 62, 168, 586, 640, 560, 748, {"srect": (640, 748, 580, 625)}),
  *pair("leg1", 190, 250, 540, 668, 446, 516, {"srect": (442, 520, 572, 668)}),
  *pair("leg2", 250, 326, 552, 668, 344, 414, {"srect": (340, 420, 572, 668)}),
  *pair("leg3", 190, 250, 540, 668, 224, 294, {"srect": (220, 298, 572, 668)}),
  *pair("leg4", 250, 326, 552, 668, 108, 176, {"srect": (103, 180, 572, 668)}),
  ("tail1", 342, 434, 338, 470, 60, 146, {"color": (20, 74, 68)}),
  ("tail2", 332, 444, 244, 344, 44, 160),
  ("tail3", 342, 434, 184, 248, 60, 148, {"color": (20, 74, 68)}),
  ("tail4", 334, 442, 128, 222, 108, 216, {"color": (72, 150, 122)}),
  ("tail5", 340, 436, 102, 180, 200, 290, {"color": (20, 74, 68)}),
  ("tail6", 348, 428, 112, 198, 278, 366),
  ("tail6", 372, 406, 196, 250, 326, 366, {"color": (238, 255, 30), "flatback": True}),
 ]},
}

SPECS_DIR = None

def creature(cx, sc, parts, parent=None):
    """parts: ("2", bone, ...) is a mirrored left and right pair about the creature's own centre line."""
    out = []
    for p in parts:
        out += pair(*p[1:8], p[8] if len(p) > 8 else {}, cx=cx) if p[0] == "2" else [p]
    return {"cx": cx, "sc": sc, "parts": out, "parent": parent or {}}

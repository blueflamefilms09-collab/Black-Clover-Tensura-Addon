"""Paint Minecraft skins and matching armour the way the good Tensura NPCs are painted. Needs: pip install pillow numpy
Idea: you draw a MATERIAL MAP in text (one letter = one material, '.' = empty). The kit turns each letter into a 5-step hue-shifted ramp and shades it with fixed rules
(dark face edges, light centre, contact shadow under every overlap, vertical folds). You then fix single pixels by hand with px(). Never blur, never use noise, never resize."""
import colorsys, json, random
import numpy as np
from PIL import Image

SIZE = {"head": (8, 8, 8), "body": (8, 12, 4), "arm_r": (4, 12, 4), "arm_l": (4, 12, 4), "leg_r": (4, 12, 4), "leg_l": (4, 12, 4)}
BASE = {"head": (0, 0), "body": (16, 16), "arm_r": (40, 16), "arm_l": (32, 48), "leg_r": (0, 16), "leg_l": (16, 48)}
OVER = {"head": (32, 0), "body": (16, 32), "arm_r": (40, 32), "arm_l": (48, 48), "leg_r": (0, 32), "leg_l": (0, 48)}
hexrgb = lambda h: tuple(int(h.lstrip("#")[i:i + 2], 16) for i in (0, 2, 4))

def ramp(mid, contrast=1.0, cool=9, steps=5):
    """5 colours, dark -> light, round a mid colour. Shadows turn toward blue-violet and gain saturation, lights turn toward yellow and lose it (hue shift)."""
    h, s, v = colorsys.rgb_to_hsv(*[c / 255 for c in hexrgb(mid)]); out = []
    for i in range(steps):
        t = (i - steps // 2) / (steps // 2); tgt = (250 if t < 0 else 50) / 360; dh = (tgt - h + .5) % 1 - .5
        hh = (h + max(-1, min(1, dh * 6)) * cool / 360 * abs(t)) % 1; ss = min(1, max(0, s * (1 - .16 * t * contrast) + (.03 if t < 0 else 0))); vv = min(1, max(.04, v * (1 + (.27 if t < 0 else .20) * t * contrast) + .03 * t))
        out.append(tuple(round(c * 255) for c in colorsys.hsv_to_rgb(hh, ss, vv)))
    return out

def face_rects(u, v, s):
    w, h, d = s
    return {"right": (u, v + d, d, h), "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h), "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d)}

def shade(rows, widths, seed=1, folds=.30, hair=False):
    """material rows -> level 0..4 per cell. `widths` are the face widths along the strip (right, front, left, back)."""
    H, W = len(rows), len(rows[0]); rnd = random.Random(seed); L = np.full((H, W), 2.0); x = 0
    for f, w in enumerate(widths):
        for c in range(w):
            e = min(c, w - 1 - c); L[:, x + c] += -.8 if e == 0 and w > 3 else (.35 if e >= w // 2 - 1 else 0)
            y = 0
            while y < H:                                        # a fold / a strand: a vertical run 3-5 px long, one step up or down
                n = rnd.randint(3, 5); r = rnd.random()
                L[y:y + n, x + c] += (-1 if r < folds else (1 if r > 1 - folds * .8 else 0)); y += n
        if f == 3: L[:, x:x + w] -= .25                          # the back is a touch darker
        x += w
    for y in range(H):
        if hair: L[y] += 1.0 if y in (1, 2) else (-.9 if y >= H - 2 else 0)   # one shine band round the crown, dark tips
        else: L[y] += .4 if y < 3 else (-.35 if y > H - 3 else 0)
    for y in range(1, H):
        for c in range(W):
            if rows[y][c] != rows[y - 1][c] and rows[y - 1][c] != ".": L[y, c] -= 1.0     # contact shadow under the material above
    return np.clip(np.round(L), 0, 4).astype(int)

class Skin:
    def __init__(self, mats, slim=False):
        self.slim, self.img = slim, Image.new("RGBA", (64, 64)); self.mats = {k: [hexrgb(c) if isinstance(c, str) else tuple(c) for c in v] if isinstance(v, list) else ramp(v) for k, v in mats.items()}
    def size(self, part): w, h, d = SIZE[part]; return (3, h, d) if self.slim and part.startswith("arm") else (w, h, d)
    def rect(self, part, face, over=False): return face_rects(*(OVER if over else BASE)[part], self.size(part))[face]
    def widths(self, part): w, h, d = self.size(part); return (d, w, d, w)
    def px(self, part, face, x, y, col, over=False):
        """one hand-placed pixel. col = '#rrggbb', None (erase) or (material letter, level 0..4)."""
        a, b, w, h = self.rect(part, face, over); assert 0 <= x < w and 0 <= y < h, (part, face, x, y)
        c = None if col is None else hexrgb(col) if isinstance(col, str) else tuple(self.mats[col[0]][col[1]]); self.img.putpixel((a + x, b + y), (0, 0, 0, 0) if c is None else (*c, 255))
    def strip(self, part, rows, over=False, seed=1, hair="", folds=.30, lift=0, mirror=True):
        """rows = the part unwrapped: right | front | left | back, one string per pixel row ('|' is ignored). Seams line up because it is one drawing. An arm_r / leg_r strip is mirrored to the left limb."""
        rows = [r.replace("|", "").replace(" ", "") for r in rows]; ws = self.widths(part); assert len(rows) == self.size(part)[1] and all(len(r) == sum(ws) for r in rows), (part, [len(r) for r in rows], sum(ws))
        cl, hr = shade(rows, ws, seed, folds), shade(rows, ws, seed, .34, True)
        for p in (part, part[:-1] + "l") if mirror and part.endswith("_r") else (part,):
            x = 0
            for f, w in zip(("right", "front", "left", "back"), ws):
                for y, r in enumerate(rows):
                    for c in range(w):
                        m = r[x + c]
                        if m == ".": continue
                        g, X = (f, c) if p == part else ({"right": "left", "left": "right"}.get(f, f), w - 1 - c)
                        self.px(p, g, X, y, (m, int(np.clip((hr if m in hair else cl)[y, x + c] + lift, 0, 4))), over)
                x += w
    def cap(self, part, face, rows, over=False, lift=0, seed=1, mirror=True):
        """a top or bottom face. rows[0] is the BACK edge, the last row touches the front face."""
        w = len(rows[0]); L = shade(rows, (w,), seed, .25) + lift + (1 if face == "top" else -1)
        for p in (part, part[:-1] + "l") if mirror and part.endswith("_r") else (part,):
            for y, r in enumerate(rows):
                for x, m in enumerate(r):
                    if m != ".": self.px(p, face, x if p == part else w - 1 - x, y, (m, int(np.clip(L[y, x], 0, 4))), over)
    def eyes(self, iris_dark, iris_light, lash, row=4, white="#ffffff", shadow="#a9a6bd"):
        """the Tensura eye: 2 wide x 3 tall with the lash. Row-1 = lash, row = dark iris + grey white, row+1 = light iris + white. No nose, no mouth needed."""
        for a, b in ((1, 2), (6, 5)):
            for x in (a, b): self.px("head", "front", x, row - 1, lash)
            self.px("head", "front", a, row, shadow); self.px("head", "front", b, row, iris_dark); self.px("head", "front", a, row + 1, white); self.px("head", "front", b, row + 1, iris_light)
    def save(self, path): self.img.save(path); return self.img

class Armour:
    """Armour in Hinata's style: a Bedrock geo.json (GeckoLib) whose texture has the SAME pixel size as the skin: 1 texel = 1 model unit."""
    PIV = {"armorHead": ("bipedHead", [0, 24, 0]), "armorBody": ("bipedBody", [0, 24, 0]), "armorRightArm": ("bipedRightArm", [-5, 22, 0]), "armorLeftArm": ("bipedLeftArm", [5, 22, 0]), "armorRightLeg": ("bipedRightLeg", [-2, 12, 0]), "armorLeftLeg": ("bipedLeftLeg", [2, 12, 0]), "armorRightBoot": ("bipedRightLeg", [-2, 12, 0]), "armorLeftBoot": ("bipedLeftLeg", [2, 12, 0]), "skirtRight": ("bipedRightLeg", [-2, 12, 0]), "skirtLeft": ("bipedLeftLeg", [2, 12, 0])}      # skirt*: coat tails that belong to the CHEST item but move with the legs
    def __init__(self, mats, tex=128): self.mats = {k: [hexrgb(c) if isinstance(c, str) else tuple(c) for c in v] if isinstance(v, list) else ramp(v) for k, v in mats.items()}; self.tex, self.img, self.cubes, self.row = tex, Image.new("RGBA", (tex, tex)), {b: [] for b in self.PIV}, [0, 0, 0]
    def box(self, bone, origin, size, art, inflate=0, rot=None, pivot=None, seed=1, mirror=True, lift=0):
        """art: a material letter (solid plate) or {face: rows}; a face that is not given stays EMPTY. An armorRight* box is copied to the left side with a mirrored texture (box UV mirror)."""
        w, h, d = size; W, H = 2 * (w + d), h + d; x, y, r = self.row
        if x + W > self.tex: x, y, r = 0, y + r, 0
        assert y + H <= self.tex, "texture sheet is full"; self.row = [x + W, y, max(r, H)]
        for f, (a, b, fw, fh) in face_rects(x, y, size).items():
            rows = [art * fw] * fh if isinstance(art, str) else art.get(f)
            if not rows or not fw or not fh: continue
            assert len(rows) == fh and all(len(q) == fw for q in rows), (bone, f, (fw, fh), rows); L = shade(rows, (fw,), seed, .16) + lift + (1 if f == "top" else 0)
            for j, q in enumerate(rows):
                for i, m in enumerate(q):
                    if m != ".": self.img.putpixel((a + i, b + j), (*self.mats[m][int(np.clip(L[j, i], 0, 4))], 255))
        c = {"origin": list(origin), "size": list(size), "uv": [x, y], "inflate": inflate}
        if rot: c["rotation"], c["pivot"] = list(rot), list(pivot)
        self.cubes[bone].append(c)
        if mirror and "Right" in bone:
            m = dict(c, origin=[-origin[0] - w, origin[1], origin[2]], mirror=True)
            if rot: m["rotation"], m["pivot"] = [rot[0], -rot[1], -rot[2]], [-pivot[0], pivot[1], pivot[2]]
            self.cubes[bone.replace("Right", "Left")].append(m)
    KIT = {"armorHead": "x_head", "armorBody": "x_body", "armorRightArm": "x_arm_r", "armorLeftArm": "x_arm_l", "armorRightLeg": "x_leg_r", "armorLeftLeg": "x_leg_l", "armorRightBoot": "x_leg_r", "armorLeftBoot": "x_leg_l", "skirtRight": "x_leg_r", "skirtLeft": "x_leg_l"}
    def save(self, stem, kit=False):
        """kit=False: GeckoLib armour bones (a real, wearable item). kit=True: the mod's playermodel "extras" bones (x_head, x_body, ...), for hair and fixed costume parts."""
        bones = []
        for b, (par, pv) in self.PIV.items():
            if kit:
                if not self.cubes[b]: continue
                r = next((q for q in bones if q["name"] == self.KIT[b]), None)
                if r: r["cubes"] += self.cubes[b]
                else: bones.append({"name": self.KIT[b], "pivot": pv, "cubes": list(self.cubes[b])})
                continue
            if b.startswith("skirt") and not self.cubes[b]: continue
            if par not in [q["name"] for q in bones]: bones.append({"name": par, "pivot": pv})
            bones.append({"name": b, "parent": par, "pivot": pv, **({"cubes": self.cubes[b]} if self.cubes[b] else {})})
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + stem.replace("\\", "/").split("/")[-1], "texture_width": self.tex, "texture_height": self.tex, "visible_bounds_width": 3, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]}, "bones": bones}]}, open(stem + ".geo.json", "w"), indent=1); self.img.save(stem + ".png")

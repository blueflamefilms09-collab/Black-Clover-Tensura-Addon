"""An avatar creator outfit as wearable armour, from the outfit's own files: the same cloth, the same 3D parts. python3 -B tools/armour/outfit_armour.py <out folder> [picture.png]
Writes wear_<outfit>.geo.json (bones armorHead, armorBody, armorRightArm ..., armorRightBoot ...: what client/gacha/GachaBodyParts reads, preview signs) and its 128 x 128 picture.
The painted cloth becomes two thin shells round the body; bare skin in the outfit stays a hole, so the wearer's own skin shows there."""
import json, os, re, sys
R = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..")); sys.path[:0] = [os.path.join(R, p) for p in ("npc_skin_guide/tools", "tools/npc_redo")]
from skin_kit import BASE, OVER, face_rects, ramp
from PIL import Image
A = os.path.join(R, "src/main/resources/assets/anime_multiverse")
LOOKS = open(os.path.join(R, "src/main/java/com/newuniverse/nusmp/skill/avatarpath/AvatarLooks.java"), encoding="utf8").read()
NAMES = re.findall(r'"([^"]+)"', re.search(r"OUTFITS = \{(.*?)\};", LOOKS, re.S)[1])
OWN = [[int(c, 16) if c.startswith("0x") else 0 for c in p] for p in re.findall(r"\{(0x\w+|0), (0x\w+|0)\}", re.search(r"OUTFIT_OWN = \{(.*?)\};", LOOKS, re.S)[1])]
BOOT = {"Kimono": 4, "Knight": 6, "Mage robe": 3, "Fighter": 4}                                  # rows of the leg that are the boot, 5 for the others
LIMBS = {"body": ("armorBody", (-4, 12, -2), (0, 24, 0)), "arm_r": ("armorRightArm", (-8, 12, -2), (-5, 22, 0)), "arm_l": ("armorLeftArm", (4, 12, -2), (5, 22, 0)),
         "leg_r": ("armorRightLeg", (-4, 0, -2), (-1.9, 12, 0)), "leg_l": ("armorLeftLeg", (0, 0, -2), (1.9, 12, 0))}
XBONE = {"x_body": "armorBody", "sway_body": "armorBody", "float_body": "armorBody", "x_arm_r": "armorRightArm", "x_arm_l": "armorLeftArm", "x_leg_r": "armorRightLeg", "x_leg_l": "armorLeftLeg", "x_head": "armorHead"}
PIVOT = {v[0]: v[2] for v in LIMBS.values()} | {"armorHead": (0, 24, 0), "armorRightBoot": (-1.9, 12, 0), "armorLeftBoot": (1.9, 12, 0)}


class Sheet:
    """Lays box pictures out on one 128 x 128 sheet, row by row."""
    def __init__(self): self.img, self.x, self.y, self.h, self.at = Image.new("RGBA", (128, 128)), 0, 0, 0, {}
    def add(self, im):
        k = (im.size, im.tobytes())
        if k in self.at: return self.at[k]
        if self.x + im.width > 128: self.x, self.y, self.h = 0, self.y + self.h, 0
        assert self.y + im.height <= 128, "the sheet is full"
        self.img.paste(im, (self.x, self.y)); self.at[k] = [self.x, self.y]; self.x += im.width; self.h = max(self.h, im.height)
        return self.at[k]


def paint(img, main, trim):
    """Key pixels (material * 8 + step, 0, 255) become cloth; skin, hair and eye keys become holes."""
    cloth = {2: ramp("#%06x" % main, 1.1), 3: ramp("#%06x" % trim, 1)}; img = img.convert("RGBA").copy(); p = img.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = p[x, y]
            if a and g == 0 and b == 255 and r <= 48: p[x, y] = (*cloth[r >> 3][min(r & 7, 4)], 255) if r >> 3 in cloth else (0, 0, 0, 0)
    return img


def cut(skin, uv, size, top, rows):
    """The box picture of `rows` rows of a limb, from row `top` on; the end that was cut gets the colour of the row beside it."""
    w, h, d = size; src, dst = face_rects(*uv, size), face_rects(0, 0, (w, rows, d)); o = Image.new("RGBA", (2 * (w + d), rows + d))
    for f in ("right", "front", "left", "back"): x, y, a, _ = src[f]; o.paste(skin.crop((x, y + top, x + a, y + top + rows)), dst[f][:2])
    for f, own in (("top", top == 0), ("bottom", top + rows == h)):
        x, y, a, b = src[f]
        if own: o.paste(skin.crop((x, y, x + a, y + b)), dst[f][:2])
        else: X, Y, a, b = dst[f]; fx, fy, fw, _ = dst["front"]; o.paste(o.crop((fx, fy + (0 if f == "top" else rows - 1), fx + fw, fy + (1 if f == "top" else rows))).resize((a, b)), (X, Y))
    return o


def make(name, boot):
    main, trim = OWN[NAMES.index(name)]; stem = name.lower().replace(" ", "_").replace("-", "_"); sheet, bones = Sheet(), {}
    skin = paint(Image.open(f"{A}/textures/entity/avatar/wear_{stem}.png"), main, trim)
    def cube(bone, o, s, uv, inf, **k): bones.setdefault(bone, []).append({"origin": list(o), "size": list(s), "uv": uv, "inflate": inf} | k)
    for limb, (bone, o, _) in LIMBS.items():
        size = (8 if limb == "body" else 4, 12, 4); parts = [(bone, 0, 12)]
        if "leg" in limb: parts = [(bone, 0, 12 - boot), (bone.replace("Leg", "Boot"), 12 - boot, boot)]
        for b, top, rows in parts:
            for uv, inf in ((BASE[limb], .3), (OVER[limb], .55)):                          # clear of the wearer's own jacket and sleeves (.25)
                im = cut(skin, uv, size, top, rows)
                if im.getextrema()[3][1]: cube(b, (o[0], o[1] + 12 - top - rows, o[2]), (size[0], rows, 4), sheet.add(im), inf + (.03 if "Boot" in b else 0))
    for kind in ("wear", "hat"):
        f = f"{A}/geo/entity/pmx_avatar_{kind}_{stem}.geo.json"
        if not os.path.exists(f): continue
        tex = paint(Image.open(f"{A}/textures/entity/pmx_avatar_{kind}_{stem}.png"), main, trim)
        for b in json.load(open(f))["minecraft:geometry"][0]["bones"]:
            for c in b.get("cubes", []):
                u, v = c["uv"]; w, h, d = (int(q) for q in c["size"]); bone = XBONE[b["name"]]
                if "Leg" in bone and c["origin"][1] + h <= boot + .6: bone = bone.replace("Leg", "Boot")
                q = dict(c, uv=sheet.add(tex.crop((u, v, u + 2 * (w + d), v + h + d))))
                if "rotation" in q: r = q["rotation"]; q["rotation"] = [-r[0], r[1], -r[2]]    # the game's signs -> the preview's
                if "Arm" in bone: q["inflate"] = q.get("inflate", 0) + .15                 # over the sleeves, which stand out a little more than on the avatar
                bones.setdefault(bone, []).append(q)
    geo = {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry.wear_" + stem, "texture_width": 128, "texture_height": 128},
           "bones": [{"name": b, "pivot": list(PIVOT[b]), "cubes": c} for b, c in bones.items()]}]}
    return stem, geo, sheet


def picture(path, sets):
    """Left the outfit in the creator, right the armour on a plain player, front and back."""
    import numpy as np
    from PIL import ImageDraw
    from skin_render import draw, geo_quads, skin_quads
    you = Image.open(os.path.join(R, "docs/previews/avatar_looks/you.png")) if os.path.exists(os.path.join(R, "docs/previews/avatar_looks/you.png")) else None
    from make_player import player
    W, H = 260, 400; o = Image.new("RGB", (3 * (3 * W + 14), (len(sets) + 2) // 3 * (H + 26)), (18, 18, 24)); d = ImageDraw.Draw(o)
    for i, (name, stem, geo, tex) in enumerate(sets):
        main, trim = OWN[NAMES.index(name)]; avatar = player(plain=False); wear = paint(Image.open(f"{A}/textures/entity/avatar/wear_{stem}.png"), main, trim); skin = player(plain=False)
        body = Image.new("RGBA", (64, 64)); body.paste(skin.crop((0, 0, 64, 16)), (0, 0)); body.paste(player(bare=True).crop((0, 16, 64, 64)), (0, 16)); body.alpha_composite(wear)
        q = skin_quads(body)
        for kind in ("wear", "hat"):
            f = f"{A}/geo/entity/pmx_avatar_{kind}_{stem}.geo.json"
            if os.path.exists(f):
                from to_game import convert
                convert(f, path + ".tmp.geo.json"); q += geo_quads(path + ".tmp.geo.json", paint(Image.open(f"{A}/textures/entity/pmx_avatar_{kind}_{stem}.png"), main, trim)); os.remove(path + ".tmp.geo.json")
        a = skin_quads(player()) + geo_quads(geo, tex); x, y = i % 3 * (3 * W + 14), i // 3 * (H + 26)
        for k, (quads, yaw) in enumerate(((q, 30), (a, 30), (a, 205))): o.paste(draw(quads, yaw, 10, 10, (W / 10, H / 10), (0, 16.5, 0)), (x + k * W, y + 24))
        d.text((x + 6, y + 6), f"{name.upper()}    creator  |  ARMOUR on a plain player, front  |  back", fill=(240, 220, 150))
    o.save(path)


if __name__ == "__main__":
    out = sys.argv[1]; os.makedirs(out, exist_ok=True); done = []
    for name in NAMES[1:]:
        stem, geo, sheet = make(name, BOOT.get(name, 5)); f = os.path.join(out, f"wear_{stem}.geo.json"); json.dump(geo, open(f, "w"), separators=(",", ":")); sheet.img.save(f[:-9] + ".png"); done.append((name, stem, f, sheet.img))
        print(name, {b["name"]: len(b["cubes"]) for b in geo["minecraft:geometry"][0]["bones"]}, "sheet rows", sheet.y + sheet.h)
    if len(sys.argv) > 2: sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); picture(sys.argv[2], done)

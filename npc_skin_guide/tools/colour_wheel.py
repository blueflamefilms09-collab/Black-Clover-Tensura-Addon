"""Custom hair and eye colours from a colour wheel, always on one of the approved face/hair templates (heads.py).
  python colour_wheel.py --style shizu --hair 210,60,75 --eyes 45,85,95 --out face.png          new head on a blank skin
  python colour_wheel.py --style noelle --hair "#c03040" --eyes 130,70,80 --on npc.png --out npc2.png   swap the head of a finished 64x64 skin
A colour is  hue,saturation,brightness  (hue 0-360 round the wheel, the others 0-100), a #hex, or a name from NAMED.   --chart writes the wheel picture."""
import argparse, colorsys, math, os, sys
from PIL import Image, ImageDraw
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from skin_kit import Skin, ramp, hexrgb; from heads import HEADS, paint_head
NAMED = {"black": (230, 22, 22), "brown": (22, 50, 42), "chestnut": (14, 62, 55), "blonde": (44, 50, 88), "gold": (46, 72, 92), "orange": (24, 78, 92), "red": (354, 74, 76), "crimson": (350, 82, 58), "pink": (340, 38, 94), "magenta": (310, 60, 80), "purple": (275, 52, 72), "violet": (255, 50, 78), "blue": (218, 66, 82), "sky": (200, 48, 94), "teal": (176, 58, 76), "green": (135, 52, 66), "lime": (85, 62, 82), "silver": (238, 7, 79), "white": (240, 3, 93)}
SKINS = {"pale": ["#c48f86", "#e2b9a6", "#f3dac5", "#fbebd9", "#fff6ea"], "fair": ["#b9806f", "#d9a78c", "#f1cbab", "#fbe0c6", "#fff0dc"], "tan": ["#94583f", "#b97a55", "#d39b70", "#e4b48a", "#f0c9a2"], "dark": ["#4b2a24", "#6b4032", "#885640", "#a06a4e", "#b68062"]}
hx = lambda c: "#%02x%02x%02x" % tuple(c)
def wheel(h, s, v): return hx(round(c * 255) for c in colorsys.hsv_to_rgb(h % 360 / 360, min(100, max(0, s)) / 100, min(100, max(0, v)) / 100))
def colour(t): return t.lower() if t.startswith("#") else wheel(*NAMED[t]) if t in NAMED else wheel(*map(float, t.split(",")))
def hair_ramp(c):
    """5 shades, dark to light. Brightness is kept in 20-92 %: pure black or white hair has no room for shades and turns into a flat blob."""
    h, s, v = colorsys.rgb_to_hsv(*[q / 255 for q in hexrgb(c)]); return ramp(wheel(h * 360, s * 100, min(92, max(20, v * 100))), .95 + .5 * (v < .35))
def eye_colours(c):
    """(dark iris, light iris): same hue, dark on the upper row, light and a little shifted on the lower one."""
    h, s, v = [q * m for q, m in zip(colorsys.rgb_to_hsv(*[q / 255 for q in hexrgb(c)]), (360, 100, 100))]; v = max(v, 62); return wheel(h, min(100, s * 1.1), v * .5), wheel(h + (6 if h < 60 else -6), s * .78, min(100, v * 1.05))
def make(style, hair, eyes, skin="fair", on=None, slim=False):
    H = hair_ramp(colour(hair)); s = Skin({"h": H, "s": SKINS[skin], "k": ramp("#2b2a35", 1.2), "g": ramp("#d9a93c")} if style == "asta" else {"h": H, "s": SKINS[skin]}, slim)
    if on: s.img = Image.open(on).convert("RGBA"); assert s.img.size == (64, 64), "--on needs a 64x64 skin"
    paint_head(s, style, *eye_colours(colour(eyes)), hx(int(q * .62) for q in H[0])); return s

def chart(out):
    from skin_render import skin_quads, draw
    W = Image.new("RGB", (1500, 1290), (30, 32, 40)); d = ImageDraw.Draw(W); cx, cy, R = 300, 320, 235
    for y in range(-R, R + 1):
        for x in range(-R, R + 1):
            r = math.hypot(x, y)
            if r <= R: W.putpixel((cx + x, cy + y), hexrgb(wheel(math.degrees(math.atan2(x, -y)) % 360, r / R * 100, 92)))
    d.text((20, 14), "Colour wheel: angle = hue, distance from the centre = saturation. Then choose the brightness.", fill="white", font_size=20)
    for a in range(0, 360, 30): d.text((cx + (R + 24) * math.sin(math.radians(a)), cy - (R + 24) * math.cos(math.radians(a))), str(a), fill="white", anchor="mm", font_size=18)
    d.text((640, 54), "hair: 5-step ramp", fill="#f0cd6e", font_size=18); d.text((860, 54), "eye: dark / light", fill="#f0cd6e", font_size=18); d.text((1030, 54), "name = hue, saturation, brightness", fill="#f0cd6e", font_size=18)
    for i, (n, hsv) in enumerate(NAMED.items()):
        y = 82 + i * 27
        for k, c in enumerate(hair_ramp(wheel(*hsv))): d.rectangle([640 + k * 40, y, 678 + k * 40, y + 23], fill=tuple(c))
        for k, c in enumerate(eye_colours(wheel(*hsv))): d.rectangle([860 + k * 40, y, 898 + k * 40, y + 23], fill=c)
        d.text((1030, y + 1), f"{n} = {hsv[0]}, {hsv[1]}, {hsv[2]}", fill="white", font_size=18)
    show = [("natural", {"hinata": ("300,14,30", "260,40,60"), "shizu": ("black", "235,15,60"), "folgen": ("blonde", "blue"), "asta": ("silver", "green"), "noelle": ("silver", "magenta"), "charlotte": ("gold", "blue")}), ("custom 1", dict(zip(HEADS, (("red", "gold"), ("sky", "violet"), ("pink", "teal"), ("blue", "orange"), ("teal", "red"), ("crimson", "green"))))), ("custom 2", dict(zip(HEADS, (("violet", "lime"), ("green", "gold"), ("white", "red"), ("black", "crimson"), ("orange", "sky"), ("magenta", "blue")))))]
    for r, (lab, row) in enumerate(show):
        for c, st in enumerate(HEADS):
            hair, eye = row[st]; q = [f for f in skin_quads(make(st, hair, eye).img.crop((0, 0, 64, 16)).convert("RGBA").transform((64, 64), Image.EXTENT, (0, 0, 64, 64)), False)]; x, y = 12 + c * 248, 625 + r * 220
            for k, yaw in enumerate((0, 35)): W.paste(draw(q, yaw, 8, 12, (10, 14), (0, 28, 0)).convert("RGB"), (x + k * 121, y + 24))
            d.text((x + 2, y), f"{st}: {hair} / {eye}", fill="white", font_size=15)
    W.save(out)

if __name__ == "__main__":
    ap = argparse.ArgumentParser(); ap.add_argument("--style", choices=list(HEADS)); ap.add_argument("--hair"); ap.add_argument("--eyes"); ap.add_argument("--skin", default="fair", choices=list(SKINS)); ap.add_argument("--on"); ap.add_argument("--slim", action="store_true"); ap.add_argument("--out", required=True); ap.add_argument("--chart", action="store_true"); a = ap.parse_args()
    if a.chart: chart(a.out)
    else:
        if not (a.style and a.hair and a.eyes): ap.error("--style, --hair and --eyes are needed")
        make(a.style, a.hair, a.eyes, a.skin, a.on, a.slim).save(a.out)

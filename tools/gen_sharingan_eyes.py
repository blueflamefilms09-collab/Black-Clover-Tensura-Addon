"""Draws the Sharingan eye overlays (16x16 each, deep crimson #B81414..#D91E18 with black patterns).
Run: python tools/gen_sharingan_eyes.py -> textures/entity/sharingan/eye_{1,2,3,mk_right,mk_left,mk_both}.png
Hand-coded with Pillow (not a painting app); the layer draws them emissive over the face (client/sharingan)."""
import math, os
from PIL import Image, ImageDraw

OUT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "anime_multiverse", "textures", "entity", "sharingan")
S = 16 * 16                      # supersampled canvas
RED, RED2, BLACK = (200, 24, 24, 255), (217, 30, 24, 255), (14, 4, 6, 255)
C = S / 2

def disc():
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.ellipse([8, 8, S - 8, S - 8], fill=RED)
    d.ellipse([22, 22, S - 22, S - 22], fill=RED2)
    d.ellipse([8, 8, S - 8, S - 8], outline=BLACK, width=10)
    return im, d

def pupil(d, r=22):
    d.ellipse([C - r, C - r, C + r, C + r], fill=BLACK)

def tomoe(d, ang, ring=0.62, size=20):
    x, y = C + math.cos(ang) * S * ring / 2, C + math.sin(ang) * S * ring / 2
    d.ellipse([x - size, y - size, x + size, y + size], fill=BLACK)
    tx, ty = x + math.cos(ang + 1.9) * size * 1.7, y + math.sin(ang + 1.9) * size * 1.7      # the comma's tail
    d.polygon([(x + math.cos(ang + 1.2) * size, y + math.sin(ang + 1.2) * size), (tx, ty), (x + math.cos(ang + 2.6) * size * 0.5, y + math.sin(ang + 2.6) * size * 0.5)], fill=BLACK)

def sharingan(n):
    im, d = disc(); d.ellipse([C - 78, C - 78, C + 78, C + 78], outline=BLACK, width=4); pupil(d)
    for k in range(n): tomoe(d, -math.pi / 2 + k * 2 * math.pi / n)
    return im

def blades(kind):
    im, d = disc(); d.ellipse([C - 100, C - 100, C + 100, C + 100], outline=BLACK, width=6)
    for k in range(3):
        a = -math.pi / 2 + k * 2 * math.pi / 3
        pts = []
        for t in range(0, 21):
            u = t / 20; r = 18 + u * 96
            sweep = (0.75 * u) if kind == "right" else (0.15 * u)        # Obito: curved pinwheel; Kakashi: sharper, straighter
            w = (1 - u) * (0.62 if kind == "right" else 0.5)
            pts.append((C + math.cos(a + sweep + w) * r, C + math.sin(a + sweep + w) * r))
        for t in range(20, -1, -1):
            u = t / 20; r = 18 + u * 96
            sweep = (0.75 * u) if kind == "right" else (0.15 * u)
            pts.append((C + math.cos(a + sweep - (1 - u) * 0.2) * r, C + math.sin(a + sweep - (1 - u) * 0.2) * r))
        d.polygon(pts, fill=BLACK)
    pupil(d, 16)
    return im

def star():
    im, d = disc(); d.ellipse([C - 100, C - 100, C + 100, C + 100], outline=BLACK, width=6)
    pts = []
    for k in range(12):
        a = -math.pi / 2 + k * math.pi / 6; r = 112 if k % 2 == 0 else 52
        pts.append((C + math.cos(a) * r, C + math.sin(a) * r))
    d.polygon(pts, fill=BLACK)
    d.polygon([(C + math.cos(-math.pi / 2 + k * math.pi / 3) * 70, C + math.sin(-math.pi / 2 + k * math.pi / 3) * 70) for k in range(6)], fill=RED2)
    pupil(d, 18)
    return im

os.makedirs(OUT, exist_ok=True)
for name, im in [("eye_1", sharingan(1)), ("eye_2", sharingan(2)), ("eye_3", sharingan(3)), ("eye_mk_right", blades("right")), ("eye_mk_left", blades("left")), ("eye_mk_both", star())]:
    im.resize((16, 16), Image.LANCZOS).save(os.path.join(OUT, name + ".png"))
    print("wrote", name)

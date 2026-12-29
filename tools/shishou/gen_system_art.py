"""6.7.0 art of the Self-Evolution System: the two skill icons (32x32) and the GUI sprites of the System screen and of the System Lady's scene.
Made with PIL (a script, not a painting app; the owner is told so in the hand-over). Custom style inspired by the anime's look: a faceless white angel with feathered wings and a halo,
a rune ring, a wolf-head sigil. Run: python3 tools/shishou/gen_system_art.py"""
import math, os, random
from PIL import Image, ImageDraw, ImageFilter

ROOT = os.path.join(os.path.dirname(__file__), '..', '..', 'src', 'main', 'resources', 'assets', 'anime_multiverse', 'textures')
SS = 4  # supersampling


def save(img, rel):
    p = os.path.join(ROOT, rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    img.save(p)


def glow(img, radius, strength=1.0):
    b = img.filter(ImageFilter.GaussianBlur(radius))
    out = Image.alpha_composite(b, img) if strength >= 1 else Image.blend(b, img, 0.5)
    return out


def feather(d, cx, cy, ang, ln, wd, col):
    """One feather: a leaf shape from (cx,cy) along ang."""
    pts = []
    for i in range(0, 13):
        t = i / 12
        w = math.sin(t * math.pi) * wd
        pts.append((cx + math.cos(ang) * ln * t - math.sin(ang) * w, cy + math.sin(ang) * ln * t + math.cos(ang) * w))
    for i in range(12, -1, -1):
        t = i / 12
        w = math.sin(t * math.pi) * wd
        pts.append((cx + math.cos(ang) * ln * t + math.sin(ang) * w, cy + math.sin(ang) * ln * t - math.cos(ang) * w))
    d.polygon(pts, fill=col)


def wing(d, ox, oy, side, scale):
    rows = [(-0.9, 70, 9), (-0.6, 82, 10), (-0.3, 90, 10), (0.0, 92, 10), (0.3, 84, 9), (0.55, 70, 8), (0.8, 52, 7)]
    for i, (a, ln, wd) in enumerate(rows):
        ang = (math.pi if side < 0 else 0) + side * a * 0.9 - side * 0.15
        shade = 255 - i * 6
        feather(d, ox, oy, ang if side > 0 else math.pi - a * 0.9 + 0.15, ln * scale, wd * scale, (shade, shade, 255, 235))
        for k in range(1, 4):
            feather(d, ox + math.cos(ang) * 6 * k * scale * side, oy + 3 * k * scale, ang if side > 0 else math.pi - a * 0.9 + 0.15, ln * scale * (1 - 0.18 * k), wd * scale * 0.8, (255, 255, 255, 200))


def angel():
    W, H = 160 * SS, 200 * SS
    img = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    cx = W // 2
    # wings
    wing(d, cx + 8 * SS, 86 * SS, 1, SS)
    wing(d, cx - 8 * SS, 86 * SS, -1, SS)
    # robe: a long bell shape
    d.polygon([(cx - 14 * SS, 70 * SS), (cx + 14 * SS, 70 * SS), (cx + 30 * SS, 190 * SS), (cx - 30 * SS, 190 * SS)], fill=(250, 252, 255, 255))
    d.polygon([(cx - 4 * SS, 80 * SS), (cx + 4 * SS, 80 * SS), (cx + 10 * SS, 190 * SS), (cx - 10 * SS, 190 * SS)], fill=(220, 232, 250, 255))
    # arms folded
    d.ellipse([cx - 16 * SS, 90 * SS, cx + 16 * SS, 112 * SS], fill=(244, 248, 255, 255))
    # head: faceless
    d.ellipse([cx - 11 * SS, 48 * SS, cx + 11 * SS, 76 * SS], fill=(255, 255, 255, 255))
    # halo
    d.ellipse([cx - 22 * SS, 28 * SS, cx + 22 * SS, 40 * SS], outline=(255, 236, 160, 255), width=3 * SS)
    img = img.resize((W // SS, H // SS), Image.LANCZOS)
    g = Image.new('RGBA', img.size, (0, 0, 0, 0))
    g.paste((200, 225, 255, 255), mask=img.split()[3])
    img = Image.alpha_composite(g.filter(ImageFilter.GaussianBlur(5)), img)
    return img


def rune_ring():
    S = 256 * SS
    img = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    c = S // 2
    for r, w, a in ((120, 2, 255), (108, 1, 180), (84, 2, 220), (60, 1, 140)):
        d.ellipse([c - r * SS, c - r * SS, c + r * SS, c + r * SS], outline=(90, 206, 234, a), width=w * SS)
    random.seed(7)
    for i in range(48):  # rune ticks between the two outer rings
        a = i / 48 * math.tau
        r0, r1 = 110 * SS, 118 * SS if i % 3 else 121 * SS
        d.line([(c + math.cos(a) * r0, c + math.sin(a) * r0), (c + math.cos(a) * r1, c + math.sin(a) * r1)], fill=(116, 217, 244, 255), width=2 * SS)
    for i in range(6):  # a hexagram
        a0, a1 = i / 6 * math.tau, (i + 2) / 6 * math.tau
        d.line([(c + math.cos(a0) * 84 * SS, c + math.sin(a0) * 84 * SS), (c + math.cos(a1) * 84 * SS, c + math.sin(a1) * 84 * SS)], fill=(239, 229, 137, 220), width=SS)
    img = img.resize((S // SS, S // SS), Image.LANCZOS)
    return glow(img, 3)


def wolf(size=32):
    S = size * SS
    img = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    u = S / 32
    d.polygon([(6 * u, 4 * u), (12 * u, 11 * u), (20 * u, 11 * u), (26 * u, 4 * u), (28 * u, 16 * u), (22 * u, 28 * u), (16 * u, 30 * u), (10 * u, 28 * u), (4 * u, 16 * u)], fill=(116, 217, 244, 255))
    d.polygon([(9 * u, 8 * u), (13 * u, 13 * u), (19 * u, 13 * u), (23 * u, 8 * u), (24 * u, 16 * u), (20 * u, 25 * u), (16 * u, 27 * u), (12 * u, 25 * u), (8 * u, 16 * u)], fill=(14, 28, 60, 255))
    d.ellipse([11 * u, 15 * u, 14.5 * u, 18 * u], fill=(255, 255, 255, 255)); d.ellipse([17.5 * u, 15 * u, 21 * u, 18 * u], fill=(255, 255, 255, 255))
    return glow(img.resize((size, size), Image.LANCZOS), 1.2)


def icon_shinso():
    S = 32 * SS
    img = Image.new('RGBA', (S, S), (8, 20, 48, 255))
    d = ImageDraw.Draw(img)
    for y in range(S):
        t = y / S
        d.line([(0, y), (S, y)], fill=(int(8 + 10 * t), int(24 + 40 * t), int(60 + 70 * t), 255))
    c = S // 2
    d.ellipse([c - 13 * SS, c - 13 * SS, c + 13 * SS, c + 13 * SS], outline=(90, 206, 234, 255), width=SS)
    d.polygon([(c, 3 * SS), (c + 3 * SS, c + 6 * SS), (c, c + 9 * SS), (c - 3 * SS, c + 6 * SS)], fill=(220, 236, 244, 255))   # the blade
    d.line([(c, 5 * SS), (c, c + 7 * SS)], fill=(90, 206, 234, 255), width=SS)
    d.rectangle([c - 6 * SS, c + 8 * SS, c + 6 * SS, c + 10 * SS], fill=(239, 229, 137, 255))
    d.rectangle([c - SS, c + 10 * SS, c + SS, c + 15 * SS], fill=(72, 162, 195, 255))
    for a in (-1, 1):
        d.polygon([(c + a * 3 * SS, c - 4 * SS), (c + a * 12 * SS, c - 9 * SS), (c + a * 11 * SS, c - 2 * SS)], fill=(255, 255, 255, 235))
    return img.resize((32, 32), Image.LANCZOS)


def icon_lady():
    S = 32 * SS
    img = Image.new('RGBA', (S, S), (0, 0, 0, 255))
    d = ImageDraw.Draw(img)
    for y in range(S):
        t = y / S
        d.line([(0, y), (S, y)], fill=(int(30 + 90 * t), int(50 + 110 * t), int(110 + 120 * t), 255))
    c = S // 2
    wing(d, c + SS, 17 * SS, 1, SS * 0.2); wing(d, c - SS, 17 * SS, -1, SS * 0.2)
    d.polygon([(c - 3 * SS, 14 * SS), (c + 3 * SS, 14 * SS), (c + 7 * SS, 31 * SS), (c - 7 * SS, 31 * SS)], fill=(255, 255, 255, 255))
    d.ellipse([c - 3 * SS, 8 * SS, c + 3 * SS, 15 * SS], fill=(255, 255, 255, 255))
    d.ellipse([c - 6 * SS, 4 * SS, c + 6 * SS, 8 * SS], outline=(255, 232, 150, 255), width=SS)
    return img.resize((32, 32), Image.LANCZOS)


if __name__ == '__main__':
    save(icon_shinso(), 'skill/shinso_system.png')
    save(icon_lady(), 'skill/system_lady.png')
    save(angel(), 'gui/system/angel.png')
    save(rune_ring(), 'gui/system/rune_ring.png')
    save(wolf(), 'gui/system/wolf.png')
    print('ok')

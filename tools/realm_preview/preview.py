"""Schematic of the realm portals: NOW (the crossed-plane rift slit) beside NEW (the End-portal-frame ring).
Not a game screenshot: drawn from the geometry numbers of TearGeometry / MegaRiftRenderer and the new frame layout. Run: python tools/realm_preview/preview.py"""
import math, random, sys
from PIL import Image, ImageDraw, ImageFilter

W, H, S = 1500, 900, 74
REALMS = [("Witches' Forest", (0xC2, 0x7B, 0xFF), (0x4F, 0xE0, 0x8A)), ("Hidden Sea Temple", (0x4F, 0xE3, 0xFF), (0x1C, 0x6C, 0xD8))]

def iso(cx, cy, x, y, z, s=S):
    return (cx + (x - z) * s * 0.866, cy + (x + z) * s * 0.5 - y * s)

def jagged(seed):
    rnd = random.Random(seed); pts = []
    for i in range(28):
        a = 2 * math.pi * i / 28
        jag = 0.62 + 0.38 * rnd.random()
        if i & 1: jag = max(0.55, jag * 0.82)
        sy, sx = math.sin(a), math.cos(a)
        st = 1 + 0.28 * abs(sy) ** 6
        pts.append((sx * 0.95 * jag * (1 - 0.25 * abs(sy)), max(0.02, 2.4 + sy * 2.25 * jag * st)))
    return pts

def draw_now(base, cx, cy, accent, sky, seed):
    for deg, alpha in ((30, 150), (120, 150)):
        lay = Image.new("RGBA", base.size, (0, 0, 0, 0)); d = ImageDraw.Draw(lay)
        c, s_ = math.cos(math.radians(deg)), math.sin(math.radians(deg))
        poly = [iso(cx, cy, x * c, y, x * s_) for x, y in jagged(seed)]
        d.polygon(poly, fill=sky + (alpha,)); d.line(poly + [poly[0]], fill=accent + (255,), width=3)
        base.alpha_composite(lay)
    g = Image.new("RGBA", base.size, (0, 0, 0, 0)); gd = ImageDraw.Draw(g)
    mx, my = iso(cx, cy, 0, 2.4, 0)
    for r, a in ((190, 40), (130, 60), (80, 80)): gd.ellipse([mx - r, my - r, mx + r, my + r], fill=accent + (a,))
    base.alpha_composite(g.filter(ImageFilter.GaussianBlur(18)))
    d = ImageDraw.Draw(base); rnd = random.Random(seed + 1)
    for _ in range(10):
        a = rnd.random() * 2 * math.pi; x0, y0 = mx, my; pts = [(x0, y0)]
        for k in range(6): x0 += math.cos(a) * 24 + rnd.uniform(-10, 10); y0 += math.sin(a) * 24 + rnd.uniform(-10, 10); pts.append((x0, y0))
        d.line(pts, fill=accent + (220,), width=2)

def box(d, cx, cy, x, z, h, top, left, right, edge=(0, 0, 0, 90)):
    p = lambda a, b, c: iso(cx, cy, x + a, c, z + b)
    d.polygon([p(0, 0, 0), p(1, 0, 0), p(1, 1, 0), p(0, 1, 0)], fill=(0, 0, 0, 0)) if False else None
    d.polygon([p(0, 1, 0), p(1, 1, 0), p(1, 1, h), p(0, 1, h)], fill=left, outline=edge)      # +z face (left on screen)
    d.polygon([p(1, 0, 0), p(1, 1, 0), p(1, 1, h), p(1, 0, h)], fill=right, outline=edge)     # +x face (right on screen)
    d.polygon([p(0, 0, h), p(1, 0, h), p(1, 1, h), p(0, 1, h)], fill=top, outline=edge)       # top
    return p

def draw_new(base, cx, cy, accent, sky, seed):
    d = ImageDraw.Draw(base, "RGBA")
    cells = [(x, z) for x in range(-2, 3) for z in range(-2, 3) if max(abs(x), abs(z)) == 2 and not (abs(x) == 2 and abs(z) == 2)]
    # the portal surface (3x3 interior, a little below the frame top)
    surf = [iso(cx, cy, -1.5 + a, 0.75, -1.5 + b) for a, b in ((0, 0), (3, 0), (3, 3), (0, 3))]
    d.polygon(surf, fill=(8, 10, 22, 255))
    rnd = random.Random(seed)
    glow = Image.new("RGBA", base.size, (0, 0, 0, 0)); gd = ImageDraw.Draw(glow)
    gd.polygon(surf, fill=sky + (110,)); base.alpha_composite(glow.filter(ImageFilter.GaussianBlur(6))); d = ImageDraw.Draw(base, "RGBA")
    for _ in range(70):
        x, z = rnd.uniform(-1.4, 1.4), rnd.uniform(-1.4, 1.4); px, py = iso(cx, cy, x, 0.78, z); r = rnd.choice((1, 1, 2))
        d.ellipse([px - r, py - r, px + r, py + r], fill=(255, 255, 255, rnd.randint(120, 255)) if rnd.random() < .5 else accent + (230,))
    order = sorted(cells, key=lambda c: c[0] + c[1])
    for (x, z) in order:
        p = box(d, cx, cy, x - 0.5, z - 0.5, 0.8125, (46, 96, 84, 255), (201, 201, 142, 255), (170, 170, 118, 255))
        ex, ey = iso(cx, cy, x, 0.8125, z)                                                       # the Eye: a dark-green bump that glows in the realm colour
        d.ellipse([ex - 14, ey - 7, ex + 14, ey + 7], fill=(30, 60, 50, 255)); d.ellipse([ex - 8, ey - 4, ex + 8, ey + 4], fill=accent + (255,))
    # a light column over the surface
    col = Image.new("RGBA", base.size, (0, 0, 0, 0)); cd = ImageDraw.Draw(col)
    t = iso(cx, cy, 0, 3.2, 0); b = iso(cx, cy, 0, 0.75, 0)
    cd.polygon([(b[0] - 70, b[1]), (b[0] + 70, b[1]), (t[0] + 30, t[1]), (t[0] - 30, t[1])], fill=sky + (60,))
    base.alpha_composite(col.filter(ImageFilter.GaussianBlur(10)))

def main(out):
    img = Image.new("RGBA", (W, H), (22, 30, 22, 255)); d = ImageDraw.Draw(img)
    for gx in range(0, W, 8):
        for gy in range(120, H, 8):
            d.rectangle([gx, gy, gx + 7, gy + 7], fill=(34 + (gx + gy) % 9, 60 + (gx * 3 + gy) % 11, 36 + (gy) % 7, 255))
    d.rectangle([0, 0, W, 110], fill=(14, 16, 22, 255)); d.line([W // 2, 110, W // 2, H], fill=(255, 255, 255, 120), width=2)
    d.text((24, 18), "NOW (5.99): a floating jagged slit drawn as TWO CROSSED planes + a glow quad + strands. Crossed planes interpenetrate and blend on top of each other.", fill=(255, 220, 160, 255))
    d.text((W // 2 + 24, 18), "NEW: an End-portal-frame ring (12 frames with Eyes in the realm colour, 3x3 portal surface, a light column). Looks only.", fill=(160, 255, 200, 255))
    d.text((24, 44), "Schematic made from the renderer's geometry numbers (TearGeometry / MegaRiftRenderer); not a game screenshot. Top: Witches' Forest. Bottom: Hidden Sea Temple.", fill=(200, 200, 200, 255))
    d.text((24, 70), "Server fix (both): natural tears were rolled for every player every 3 min at 35 % with only a 48 block gap; now rarer, fewer at once and far apart.", fill=(200, 200, 200, 255))
    for row, (name, accent, sky) in enumerate(REALMS):
        cy = 330 + row * 400
        d.text((24, cy + 120), name, fill=(255, 255, 255, 255))
        draw_now(img, 380, cy + 80, accent, sky, 11 + row)
        draw_new(img, 1130, cy + 60, accent, sky, 21 + row)
    img.convert("RGB").save(out); print("wrote", out)

if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "docs/previews/realm_portals/now_vs_new.png")

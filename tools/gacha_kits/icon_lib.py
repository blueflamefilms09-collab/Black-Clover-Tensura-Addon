"""Procedural 512px icon masters for the follower kits (lane KIT-B). Offline, PIL only; masters are exported to 32px by .claude/skills/skill-icon/SkillIcons.java."""
import math
from PIL import Image, ImageDraw, ImageFilter

S = 512
C = S // 2

def hexc(h, a=255):
    h = h.lstrip('#'); return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)

def canvas():
    return Image.new('RGBA', (S, S), (0, 0, 0, 0))

def over(base, layer):
    base.alpha_composite(layer)

def glow(base, draw_fn, color, radius=18, strength=1.0):
    g = canvas(); d = ImageDraw.Draw(g); draw_fn(d, color)
    g = g.filter(ImageFilter.GaussianBlur(radius))
    if strength != 1.0:
        a = g.getchannel('A').point(lambda v: min(255, int(v * strength))); g.putalpha(a)
    over(base, g)

def disc(d, x, y, r, fill, outline=None, w=0):
    d.ellipse([x - r, y - r, x + r, y + r], fill=fill, outline=outline, width=w)

def ring(d, x, y, r, w, fill):
    d.ellipse([x - r, y - r, x + r, y + r], outline=fill, width=w)

def poly(d, pts, fill, outline=None):
    d.polygon(pts, fill=fill)
    if outline: d.line(pts + [pts[0]], fill=outline, width=6, joint='curve')

def rays(d, x, y, r0, r1, n, w, fill, rot=0.0):
    for i in range(n):
        a = rot + i * 2 * math.pi / n
        p0 = (x + math.cos(a) * r0, y + math.sin(a) * r0); p1 = (x + math.cos(a) * r1, y + math.sin(a) * r1)
        pa = (p0[0] + math.cos(a + 1.57) * w, p0[1] + math.sin(a + 1.57) * w)
        pb = (p0[0] - math.cos(a + 1.57) * w, p0[1] - math.sin(a + 1.57) * w)
        d.polygon([pa, pb, p1], fill=fill)

def line(d, p0, p1, w, fill):
    d.line([p0, p1], fill=fill, width=w)

def thick_poly_line(d, pts, w, fill):
    d.line(pts, fill=fill, width=w, joint='curve')

def crescent(d, x, y, r, off, fill):
    layer = Image.new('L', (S, S), 0); ld = ImageDraw.Draw(layer)
    ld.ellipse([x - r, y - r, x + r, y + r], fill=255)
    cut = Image.new('L', (S, S), 0); cd = ImageDraw.Draw(cut)
    cd.ellipse([x - r + off, y - r, x + r + off, y + r], fill=255)
    layer = Image.composite(Image.new('L', (S, S), 0), layer, cut)
    return layer

def paste_mask(base, mask, fill):
    col = Image.new('RGBA', (S, S), fill); base.paste(col, (0, 0), mask)

def sword(d, x, y, length, blade, edge, guard, grip, pointing_up=True, bw=26):
    # vertical sword centred on (x, y); tip at top
    top = y - length // 2; bot = y + length // 2
    d.polygon([(x - bw, bot - 90), (x - bw, top + 60), (x, top), (x + bw, top + 60), (x + bw, bot - 90)], fill=blade)
    d.polygon([(x - 6, bot - 90), (x - 6, top + 70), (x, top + 10), (x + 6, top + 70), (x + 6, bot - 90)], fill=edge)
    d.rectangle([x - 70, bot - 96, x + 70, bot - 74], fill=guard)
    d.rectangle([x - 12, bot - 74, x + 12, bot - 10], fill=grip)
    disc(d, x, bot - 4, 18, guard)

def feather_wing(d, x, y, n, length, fill, tip, flip=1, spread=1.0):
    for i in range(n):
        a = math.radians(-70 + i * (90 / max(1, n - 1)) * spread)
        l = length * (1 - 0.06 * i)
        ex = x + flip * math.cos(a) * l; ey = y + math.sin(a) * l
        nx, ny = -math.sin(a) * 24, math.cos(a) * 24
        d.polygon([(x, y), (x + (ex - x) * .5 + nx * flip, y + (ey - y) * .5 + ny), (ex, ey), (x + (ex - x) * .5 - nx * flip, y + (ey - y) * .5 - ny)], fill=fill)
        d.line([(x, y), (ex, ey)], fill=tip, width=5)

def vignette(base, color, r=236, alpha=70):
    g = canvas(); d = ImageDraw.Draw(g); disc(d, C, C, r, color[:3] + (alpha,)); over(base, g.filter(ImageFilter.GaussianBlur(30)))

def finish(img, path):
    img = img.resize((256, 256), Image.LANCZOS); img.save(path)

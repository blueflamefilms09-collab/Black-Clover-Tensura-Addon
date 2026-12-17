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

def flame(d, x, y, h, w, outer, inner, core=None):
    def shape(k):
        hh, ww = h * k, w * k
        return [(x, y - hh), (x + ww * .35, y - hh * .55), (x + ww * .55, y - hh * .15), (x + ww * .4, y + hh * .35), (x, y + hh * .5),
                (x - ww * .4, y + hh * .35), (x - ww * .55, y - hh * .15), (x - ww * .3, y - hh * .5)]
    d.polygon(shape(1), fill=outer); d.polygon(shape(.66), fill=inner)
    if core: d.polygon(shape(.34), fill=core)

def bird(d, x, y, s, body, wing, tip):
    # firebird in profile flying right, wings up
    d.polygon([(x - 90 * s, y + 10 * s), (x - 20 * s, y - 25 * s), (x + 70 * s, y - 20 * s), (x + 110 * s, y - 40 * s), (x + 80 * s, y), (x + 20 * s, y + 35 * s)], fill=body)
    d.polygon([(x - 10 * s, y - 20 * s), (x - 90 * s, y - 150 * s), (x - 40 * s, y - 110 * s), (x - 5 * s, y - 170 * s), (x + 20 * s, y - 110 * s), (x + 60 * s, y - 140 * s), (x + 50 * s, y - 15 * s)], fill=wing)
    for i in range(3): d.polygon([(x - 90 * s, y + 10 * s), (x - 200 * s, y + (20 + i * 40 - 40) * s), (x - 120 * s, y + (30 + i * 20) * s)], fill=tip)
    d.polygon([(x + 110 * s, y - 40 * s), (x + 150 * s, y - 28 * s), (x + 108 * s, y - 24 * s)], fill=tip)
    disc(d, x + 85 * s, y - 28 * s, 5 * s, (20, 10, 10, 255))

def snowflake(d, x, y, r, w, fill):
    for i in range(6):
        a = i * math.pi / 3
        ex, ey = x + math.cos(a) * r, y + math.sin(a) * r
        d.line([(x, y), (ex, ey)], fill=fill, width=w)
        for t in (.55, .8):
            bx, by = x + math.cos(a) * r * t, y + math.sin(a) * r * t
            for sgn in (-1, 1):
                b = a + sgn * 0.8
                d.line([(bx, by), (bx + math.cos(b) * r * .22, by + math.sin(b) * r * .22)], fill=fill, width=max(2, w - 4))

def wolf_head(d, x, y, s, fur, shade, eye, fang=(255, 255, 255, 255), open_jaw=False):
    d.polygon([(x - 90 * s, y - 20 * s), (x - 70 * s, y - 130 * s), (x - 30 * s, y - 60 * s)], fill=fur)
    d.polygon([(x + 90 * s, y - 20 * s), (x + 70 * s, y - 130 * s), (x + 30 * s, y - 60 * s)], fill=fur)
    d.polygon([(x - 95 * s, y - 20 * s), (x - 50 * s, y - 75 * s), (x + 50 * s, y - 75 * s), (x + 95 * s, y - 20 * s), (x + 60 * s, y + 55 * s), (x + 22 * s, y + 110 * s), (x - 22 * s, y + 110 * s), (x - 60 * s, y + 55 * s)], fill=fur)
    d.polygon([(x - 22 * s, y + 30 * s), (x + 22 * s, y + 30 * s), (x + 22 * s, y + 110 * s), (x - 22 * s, y + 110 * s)], fill=shade)
    disc(d, x, y + 108 * s, 16 * s, (20, 24, 40, 255))
    for sx in (-1, 1):
        d.polygon([(x + sx * 28 * s, y - 15 * s), (x + sx * 70 * s, y - 28 * s), (x + sx * 60 * s, y + 2 * s)], fill=eye)
    if open_jaw:
        d.polygon([(x - 30 * s, y + 112 * s), (x + 30 * s, y + 112 * s), (x + 20 * s, y + 175 * s), (x - 20 * s, y + 175 * s)], fill=(150, 40, 60, 255))
    for sx in (-1, 1): d.polygon([(x + sx * 12 * s, y + 100 * s), (x + sx * 26 * s, y + 100 * s), (x + sx * 19 * s, y + 138 * s)], fill=fang)

def shard(d, x, y, h, w, fill, hi):
    d.polygon([(x, y - h), (x + w, y), (x + w * .4, y + h * .8), (x - w * .5, y + h * .5), (x - w, y)], fill=fill)
    d.polygon([(x, y - h), (x + w * .3, y - h * .1), (x - w * .1, y + h * .6), (x - w * .5, y)], fill=hi)

def outline(img, color=(12, 8, 16, 255), px=9):
    a = img.getchannel('A').point(lambda v: 255 if v > 90 else 0)
    big = a.filter(ImageFilter.MaxFilter(px * 2 + 1))
    base = Image.new('RGBA', img.size, (0, 0, 0, 0)); base.paste(Image.new('RGBA', img.size, color), (0, 0), big)
    base.alpha_composite(img); return base

def tile(emblem, inner, outer, border, border2, scale=0.80, stars=True):
    """Framed scene tile like the existing skill icons: dark radial background, emblem with dark outline, coloured double border."""
    bg = Image.new('RGBA', (S, S), outer)
    g = Image.new('RGBA', (S, S), (0, 0, 0, 0)); ImageDraw.Draw(g).ellipse([60, 40, S - 60, S - 80], fill=inner[:3] + (255,))
    bg.alpha_composite(g.filter(ImageFilter.GaussianBlur(70)))
    if stars:
        d = ImageDraw.Draw(bg)
        for (x, y) in ((60, 70), (440, 110), (90, 420), (420, 400), (250, 40), (470, 250)): d.rectangle([x, y, x + 8, y + 8], fill=border[:3] + (150,))
    em = outline(emblem).resize((int(S * scale), int(S * scale)), Image.LANCZOS)
    o = (S - em.width) // 2
    bg.alpha_composite(em, (o, o))
    d = ImageDraw.Draw(bg)
    d.rectangle([0, 0, S - 1, S - 1], outline=border, width=24); d.rectangle([24, 24, S - 25, S - 25], outline=border2, width=12)
    return bg

def finish_tile(emblem, path, inner, outer, border, border2):
    tile(emblem, inner, outer, border, border2).convert('RGB').resize((256, 256), Image.LANCZOS).convert('RGBA').save(path)

def phoenix(d, x, y, s, body, wing, tip, streak):
    """Rising phoenix, wings spread up and out, three curved tail streamers, crest."""
    for sgn in (-1, 1):
        for i in range(6):
            ex, ey = x + sgn * math.sin(math.radians(30 + i * 22)) * (210 - i * 14) * s, y - math.cos(math.radians(30 + i * 22)) * (210 - i * 14) * s * .9 + 40 * s
            mx, my = (x + ex) / 2 + sgn * 14 * s, (y + ey) / 2 - 30 * s
            d.polygon([(x + sgn * 14 * s, y), (mx, my - 16 * s), (ex, ey), (mx - sgn * 4 * s, my + 18 * s)], fill=wing if i % 2 == 0 else tip)
    for dx in (-60, 0, 60):
        pts = [(x, y + 60 * s), (x + dx * .7 * s, y + 130 * s), (x + dx * s * 1.3, y + 200 * s)]
        d.line(pts, fill=streak, width=int(22 * s), joint='curve'); d.line(pts, fill=tip, width=int(9 * s), joint='curve')
    d.polygon([(x - 34 * s, y - 20 * s), (x + 34 * s, y - 20 * s), (x + 28 * s, y + 80 * s), (x, y + 105 * s), (x - 28 * s, y + 80 * s)], fill=body)
    disc(d, x, y - 50 * s, 38 * s, body)
    d.polygon([(x - 8 * s, y - 56 * s), (x + 8 * s, y - 56 * s), (x, y - 20 * s)], fill=(255, 220, 90, 255))
    for i in (-1, 0, 1): d.polygon([(x + i * 14 * s - 7 * s, y - 80 * s), (x + i * 14 * s + 7 * s, y - 80 * s), (x + i * 22 * s, y - 135 * s)], fill=tip)
    disc(d, x - 14 * s, y - 56 * s, 5 * s, (255, 255, 230, 255)); disc(d, x + 14 * s, y - 56 * s, 5 * s, (255, 255, 230, 255))

def polish(em, accent, glow_r=26, glow_a=150):
    """Depth pass for an emblem: coloured glow behind it, vertical light-to-dark shading, top-left rim light and a bottom-right shade edge."""
    a = em.getchannel('A').point(lambda v: 255 if v > 40 else 0)
    g = Image.new('RGBA', em.size, accent[:3] + (0,)); g.putalpha(a.filter(ImageFilter.MaxFilter(15)).filter(ImageFilter.GaussianBlur(glow_r)).point(lambda v: int(v * glow_a / 255)))
    out = Image.new('RGBA', em.size, (0, 0, 0, 0)); out.alpha_composite(g)
    shaded = em.copy(); px = shaded.load(); w, h = em.size
    for y in range(h):
        k = 1.22 - 0.44 * (y / h)
        for x in range(w):
            r, gg, b, al = px[x, y]
            if al: px[x, y] = (min(255, int(r * k)), min(255, int(gg * k)), min(255, int(b * k)), al)
    sm = a.filter(ImageFilter.MinFilter(9))
    top = ImageChops_offset(sm, 5, 5); rim = ImageChops_sub(a, top)                   # edge pixels facing top-left
    rimlayer = Image.new('RGBA', em.size, (255, 255, 255, 0)); rimlayer.putalpha(rim.point(lambda v: int(v * .55)))
    bot = ImageChops_offset(sm, -5, -5); sh = ImageChops_sub(a, bot)
    shlayer = Image.new('RGBA', em.size, (0, 0, 20, 0)); shlayer.putalpha(sh.point(lambda v: int(v * .35)))
    out.alpha_composite(shaded); out.alpha_composite(shlayer); out.alpha_composite(rimlayer)
    return out

def ImageChops_offset(m, dx, dy):
    from PIL import ImageChops
    return ImageChops.offset(m, dx, dy)

def ImageChops_sub(a, b):
    from PIL import ImageChops
    return ImageChops.subtract(a, b)

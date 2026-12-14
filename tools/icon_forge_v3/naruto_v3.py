"""Icon forge v3, 5.81.0: the Sharingan, Mangekyo Sharingan, Kamui and the two hammer skills (Forge Lord, Forge Anvil) as shaded, animated pixel-art icons in the style of the Veldanava medallions
(bevelled parts with specular light, a banded background with rays, a lit rim, a glint and pulse, 32 frames). Writes textures/skill/<id>.png (the still, frame 16) and
textures/skill/extra/<id>_anim.png (+ .mcmeta, 2 ticks per frame), which client/veldanava/AnimatedIcons plays under the still's own path (IconStrip.EXTRA). The previous pictures are copied once to
tools/icon_forge_v3/old_naruto/. Run:  python3 -B tools/icon_forge_v3/naruto_v3.py [--sheet out.png]"""
import json
import math
import os
import shutil
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
sys.path.insert(0, os.path.join(HERE, "..", "skills"))
import grim                                        # noqa: E402,F401  (fixes the import order of tools/gen_skill_icons.py)
import pxr                                         # noqa: E402
import icon3_lib as L                              # noqa: E402
from icon3_lib import blur, circle, line, poly, ring, star, taper  # noqa: E402
from icon3_symbols import pal                      # noqa: E402
from PIL import Image                              # noqa: E402

ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
TEX = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse", "textures", "skill")
OLD = os.path.join(HERE, "old_naruto")
GOLD = dict(outer=(30, 14, 4), light=(255, 232, 130), mid=(226, 160, 44), dark=(150, 84, 14), inner=(40, 20, 6), corner=(255, 250, 210))
ICONS = []


def icon(id_, cls, palette):
    def deco(fn):
        ICONS.append(dict(id=id_, cls=cls, pal=palette, fn=fn))
        return fn
    return deco


def rot(pts, a, cx=50, cy=50):
    c, s = math.cos(math.radians(a)), math.sin(math.radians(a))
    return [(cx + (x - cx) * c - (y - cy) * s, cy + (x - cx) * s + (y - cy) * c) for x, y in pts]


def tomoe(c, cx, cy, ang, size=7.0):
    """One tomoe: a round head with a curled tail (the comma), shaded black with a red rim."""
    c.flat(circle(cx, cy, size), (10, 2, 4), 1.0)
    tail = [(cx, cy - size)]
    for k in range(1, 9):
        a = math.radians(ang + k * 24)
        r = size * (1.0 + 0.55 * k / 8)
        tail.append((cx + r * 1.3 * math.cos(a) * 0.9, cy + r * 1.3 * math.sin(a) * 0.9 - size * 0.4))
    c.flat(taper((cx - size * 0.3, cy - size * 0.2), (cx + size * 1.1 * math.cos(math.radians(ang)), cy + size * 1.1 * math.sin(math.radians(ang))), size * 1.1, 0.6, curve=2.0), (10, 2, 4), 1.0)
    c.dot(cx - size * 0.35, cy - size * 0.35, 1.3, (255, 150, 140), 0.9, glow=False)


@icon("sharingan", "unique", pal((220, 30, 36), (120, 8, 16), (255, 150, 120), (255, 40, 50), (90, 10, 20), (10, 2, 6)))
def _(c):
    # the almond of the eye, the red iris with a bright inner ring, a pupil and three tomoe
    c.part(poly([(4, 50), (22, 30), (50, 22), (78, 30), (96, 50), (78, 70), (50, 78), (22, 70)], round_=4.0), (236, 214, 204), bevel=4.0, spec=0.3)
    c.part(circle(50, 50, 29), (150, 10, 20), bevel=6.0, spec=0.55, grad=((224, 34, 40), (128, 6, 16)))
    c.flat(ring(50, 50, 22.5, 1.6), (255, 120, 110), 0.85)
    c.flat(circle(50, 50, 5.2), (4, 0, 1), 1.0)
    for k in range(3):
        a = math.radians(-90 + k * 120)
        tomoe(c, 50 + 17.5 * math.cos(a), 50 + 17.5 * math.sin(a), -90 + k * 120 + 110, 5.4)
    c.add(blur(ring(50, 50, 29, 3), 3.0), (255, 40, 50), 0.5)
    c.dot(38, 38, 2.4, (255, 235, 230), 0.95, glow=False)


@icon("mangekyo_sharingan", "unique", pal((255, 40, 70), (150, 6, 30), (255, 170, 200), (255, 50, 90), (110, 6, 30), (10, 2, 8)))
def _(c):
    # the red iris with the three-bladed pinwheel (curved blades turning round a pupil)
    c.part(circle(50, 50, 38), (24, 4, 10), bevel=3.0, spec=0.2)
    c.part(circle(50, 50, 34), (150, 8, 28), bevel=6.0, spec=0.55, grad=((240, 40, 70), (120, 6, 24)))
    blade = [(50, 50), (44, 34), (46, 24), (56, 16), (70, 16), (78, 22), (66, 22), (58, 28), (56, 40)]
    for k in range(3):
        c.flat(poly(rot(blade, k * 120), round_=1.8), (8, 1, 3), 1.0)
    c.flat(circle(50, 50, 9.0), (4, 0, 1), 1.0)
    c.flat(ring(50, 50, 30.5, 1.2), (255, 140, 170), 0.8)
    c.add(blur(ring(50, 50, 33, 3), 3.0), (255, 40, 90), 0.5)
    c.dot(36, 36, 2.4, (255, 235, 240), 0.95, glow=False)


@icon("kamui", "ultimate", pal((150, 100, 255), (60, 40, 170), (200, 240, 255), (120, 200, 255), (60, 30, 130), (4, 2, 16)))
def _(c):
    # the spiralling dimension: a violet-and-cyan vortex tearing into a black core, with floating shards
    pts = []
    for i in range(0, 91):
        t = i / 90.0
        a = math.radians(-90 + t * 560)
        r = 6 + 34 * t
        pts.append((50 + r * math.cos(a), 50 + r * math.sin(a)))
    c.part(line(pts, 8.0, False), (116, 80, 236), bevel=3.6, spec=0.5, grad=((200, 150, 255), (70, 50, 190)))
    pts2 = [(50 + (r2 := 6 + 34 * i / 90.0) * math.cos(math.radians(90 + i / 90.0 * 560)), 50 + r2 * math.sin(math.radians(90 + i / 90.0 * 560))) for i in range(0, 91)]
    c.part(line(pts2, 6.0, False), (70, 190, 250), bevel=3.0, spec=0.6)
    c.part(circle(50, 50, 9.0), (4, 0, 14), bevel=2.0, spec=0.2)
    c.add(blur(circle(50, 50, 12), 3.0), (170, 140, 255), 0.9)
    for (x, y, s) in ((18, 22, 4), (82, 30, 3.5), (76, 80, 4), (24, 78, 3)):
        c.part(poly([(x, y - s * 1.6), (x + s, y), (x, y + s * 1.6), (x - s, y)], round_=0.4), (170, 220, 255), bevel=1.4, spec=0.8)
    c.dot(50, 50, 2.0, (255, 255, 255), 1.0, glow=False)


def _anvil(c, y0=0.0, col=(112, 118, 138)):
    c.part(poly([(24, 54 + y0), (78, 54 + y0), (92, 46 + y0), (92, 40 + y0), (20, 40 + y0), (6, 46 + y0), (14, 50 + y0)], round_=2.0), col, bevel=4.2, spec=0.6)
    c.part(poly([(32, 54 + y0), (70, 54 + y0), (64, 66 + y0), (60, 78 + y0), (74, 90 + y0), (26, 90 + y0), (40, 78 + y0), (36, 66 + y0)], round_=2.0), (86, 92, 112), bevel=4.0, spec=0.4)
    c.flat(line([(22, 44 + y0), (84, 44 + y0)], 1.2, False), (200, 208, 226), 0.8)


@icon("forge_anvil", "unique", pal((255, 160, 60), (255, 220, 120), (255, 240, 190), (255, 150, 50), (120, 50, 16), (14, 6, 4)))
def _(c):
    # an anvil in a glow of fire with sparks
    c.add(blur(circle(50, 62, 30), 6.0), (255, 120, 30), 0.65)
    _anvil(c)
    for (x, y, r) in ((30, 28, 2.4), (46, 20, 2.0), (62, 26, 2.6), (74, 16, 1.8), (40, 34, 1.6)):
        c.dot(x, y, r, (255, 220, 120), 1.0)
    c.flat(poly([(34, 56), (66, 56), (62, 60), (38, 60)], round_=0.6), (255, 190, 80), 0.9)


@icon("forge_lord", "ultimate", pal((255, 200, 70), (255, 140, 40), (255, 245, 200), (255, 170, 50), (130, 60, 16), (14, 6, 4)))
def _(c):
    # the war-hammer coming down onto the anvil, a crown of sparks
    c.add(blur(circle(50, 60, 32), 6.0), (255, 130, 30), 0.7)
    _anvil(c, 8.0)
    c.part(taper((82, 14), (48, 62), 4.0, 5.0), (150, 96, 50), bevel=2.0, spec=0.3)
    head = [(24, 22), (70, 6), (78, 22), (32, 38)]
    c.part(poly(head, round_=2.0), (232, 196, 90), bevel=4.4, spec=0.7, grad=((255, 232, 130), (186, 130, 40)))
    c.flat(line([(30, 26), (72, 12)], 1.2, False), (255, 248, 210), 0.9)
    for a in range(-60, 61, 30):
        x, y = 44 + 30 * math.sin(math.radians(a)), 58 - 24 * math.cos(math.radians(a))
        c.dot(x, y, 2.0, (255, 230, 140), 1.0)
    c.add(blur(circle(46, 56, 6), 2.0), (255, 255, 255), 0.9)


def scene(ic):
    c = L.Ctx(ic["pal"])
    ic["fn"](c)
    seed = 2166136261
    for ch in ic["id"]:
        seed = ((seed ^ ord(ch)) * 16777619) & 0xFFFFFFFF
    bg = pxr.make_bg(ic["pal"], seed)
    return pxr.build(c.items, ic["pal"], seed, bg=bg)


def write():
    n = 32
    os.makedirs(os.path.join(TEX, "extra"), exist_ok=True)
    os.makedirs(OLD, exist_ok=True)
    for ic in ICONS:
        sc = scene(ic)
        kw = dict(medallion=GOLD) if ic["cls"] == "ultimate" else {}
        frames = [pxr.to_image(pxr.compose(sc, ic["cls"], i / n, **kw)) for i in range(n)]
        still = TEX + "/" + ic["id"] + ".png"
        old = os.path.join(OLD, ic["id"] + ".png")
        if os.path.exists(still) and not os.path.exists(old):
            shutil.copy(still, old)
        frames[n // 2].save(still, optimize=True)
        strip = Image.new("RGBA", (32, 32 * n), (0, 0, 0, 0))
        for i, f in enumerate(frames):
            strip.paste(f, (0, i * 32))
        strip.save(os.path.join(TEX, "extra", ic["id"] + "_anim.png"), optimize=True)
        with open(os.path.join(TEX, "extra", ic["id"] + "_anim.png.mcmeta"), "w", newline="\n") as f:
            json.dump({"animation": {"frametime": 2}}, f, indent=2)
            f.write("\n")
        print("wrote", ic["id"])
    return ICONS


if __name__ == "__main__":
    write()
    sheet = Image.new("RGBA", (len(ICONS) * 260, 260), (34, 34, 42, 255))
    for k, ic in enumerate(ICONS):
        sheet.alpha_composite(Image.open(TEX + "/" + ic["id"] + ".png").convert("RGBA").resize((256, 256), Image.NEAREST), (k * 260, 2))
    os.makedirs(os.path.join(ROOT, "build", "render_preview"), exist_ok=True)
    sheet.convert("RGB").save(os.path.join(ROOT, "build", "render_preview", "naruto_icons.png"))
